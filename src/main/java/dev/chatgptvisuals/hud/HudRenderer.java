package dev.chatgptvisuals.hud;

import dev.chatgptvisuals.ChatGPTVisuals;
import dev.chatgptvisuals.module.VisualModule;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class HudRenderer {
    private HudRenderer() {}

    public static void register() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.of("chatgpt_visuals", "visual_hud"),
                HudRenderer::render
        );
    }

    private static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.options.hudHidden) return;

        for (HudElement element : ChatGPTVisuals.HUD.all()) {
            if (!element.visible()) continue;
            String content = contentFor(element, client);
            if (content == null) continue;

            int x = Math.round(element.x());
            int y = Math.round(element.y());
            float scale = element.scale();
            int width = client.textRenderer.getWidth(content) + 16;
            int height = 22;

            context.getMatrices().pushMatrix();
            context.getMatrices().translate(x, y);
            context.getMatrices().scale(scale, scale);
            context.fill(0, 0, width, height, 0xC9101722);
            context.fill(0, 0, 2, height, 0xFF9FC4FF);
            context.fill(2, 0, width, 1, 0xFF34445A);
            context.drawTextWithShadow(client.textRenderer, Text.literal(content), 8, 7, 0xFFF0F4FA);
            context.getMatrices().popMatrix();
        }
    }

    private static String contentFor(HudElement element, MinecraftClient client) {
        return switch (element.id()) {
            case "watermark" -> enabled("Watermark")
                    ? "CHATGPT VISUALS  /  1.0.0" : null;
            case "fps" -> enabled("FPS Counter")
                    ? "FPS  " + client.getCurrentFps() : null;
            case "coordinates" -> enabled("Coordinates")
                    ? String.format(java.util.Locale.ROOT, "XYZ  %.1f  %.1f  %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ()) : null;
            default -> null;
        };
    }

    private static boolean enabled(String name) {
        for (VisualModule module : ChatGPTVisuals.MODULES.all()) {
            if (module.name().equals(name)) return module.enabled();
        }
        return false;
    }
}
