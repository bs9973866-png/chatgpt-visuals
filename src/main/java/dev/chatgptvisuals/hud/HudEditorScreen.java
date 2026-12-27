package dev.chatgptvisuals.hud;

import dev.chatgptvisuals.ChatGPTVisuals;
import dev.chatgptvisuals.util.Animation;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.text.StyleSpriteSource;

public final class HudEditorScreen extends Screen {
    private final Animation opening = new Animation(0.0f);
    private HudElement selected;
    private boolean dragging;
    private double dragOffsetX;
    private double dragOffsetY;

    public HudEditorScreen() {
        super(Text.literal("ChatGPT Visuals - HUD Editor"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        opening.target(1.0f);
        opening.update(0.18f);
        context.fill(0, 0, width, height, 0xB805080D);

        for (int x = 0; x < width; x += 28) context.fill(x, 0, x + 1, height, 0x182E3B50);
        for (int y = 0; y < height; y += 28) context.fill(0, y, width, y + 1, 0x182E3B50);

        context.fill(14, 14, Math.min(width - 194, 350), 58, 0xD4101722);
        context.drawTextWithShadow(textRenderer, ui("HUD EDITOR"), 26, 23, 0xFFF1F5FB);
        context.drawTextWithShadow(textRenderer, ui("Drag elements to move  •  Right click to show / hide"),
                26, 40, 0xFF91A0B4);

        for (HudElement element : ChatGPTVisuals.HUD.all()) {
            if (!element.visible()) continue;
            int x = 14 + Math.round(element.x());
            int y = 60 + Math.round(element.y());
            int w = Math.round(126 * element.scale());
            int h = Math.round(24 * element.scale());
            boolean active = element == selected;
            context.fill(x, y, x + w, y + h, active ? 0xFF263A53 : 0xCC151F2C);
            context.fill(x, y, x + w, y + 1, active ? 0xFFB5D2F8 : 0xFF566A83);
            context.drawTextWithShadow(textRenderer, ui(element.title()), x + 8, y + 8, 0xFFF1F5FB);
            if (active) {
                context.fill(x - 2, y - 2, x + w + 2, y, 0xFFB5D2F8);
                context.fill(x - 2, y + h, x + w + 2, y + h + 2, 0xFFB5D2F8);
            }
        }

        int sideX = width - 178;
        int sideBottom = height - 14;
        context.fill(sideX, 14, width - 14, sideBottom, 0xEE111B28);
        context.drawTextWithShadow(textRenderer, ui("ELEMENTS"), sideX + 12, 27, 0xFF9EBCE2);
        context.drawTextWithShadow(textRenderer, ui("Select an element"), sideX + 12, 43, 0xFF8796AA);

        int rowY = 66;
        for (HudElement element : ChatGPTVisuals.HUD.all()) {
            context.fill(sideX + 8, rowY, width - 22, rowY + 30,
                    element == selected ? 0xFF26364B : 0xFF1A2635);
            context.drawTextWithShadow(textRenderer, ui(element.title()), sideX + 15, rowY + 10,
                    element.visible() ? 0xFFEAF0F8 : 0xFF68778B);
            context.drawTextWithShadow(textRenderer, ui(element.visible() ? "ON" : "OFF"),
                    width - 53, rowY + 10, element.visible() ? 0xFF9FC4FF : 0xFF718096);
            rowY += 36;
        }

        if (selected != null) {
            context.drawTextWithShadow(textRenderer, ui("SCALE  " + String.format(java.util.Locale.ROOT, "%.2f", selected.scale())),
                    sideX + 12, sideBottom - 37, 0xFF9EBCE2);
            context.drawTextWithShadow(textRenderer, ui("POSITION  " + (int) selected.x() + " / " + (int) selected.y()),
                    sideX + 12, sideBottom - 21, 0xFF8796AA);
        }
        context.drawTextWithShadow(textRenderer, ui("ESC  •  BACK"), 18, height - 24, 0xFF8796AA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            for (HudElement element : ChatGPTVisuals.HUD.all()) {
                int x = 14 + Math.round(element.x());
                int y = 60 + Math.round(element.y());
                int w = Math.round(126 * element.scale());
                int h = Math.round(24 * element.scale());
                if (element.visible() && inside(click, x, y, x + w, y + h)) {
                    selected = element;
                    dragging = true;
                    dragOffsetX = click.x() - x;
                    dragOffsetY = click.y() - y;
                    return true;
                }
            }

            int rowY = 66;
            for (HudElement element : ChatGPTVisuals.HUD.all()) {
                if (inside(click, width - 170, rowY, width - 22, rowY + 30)) {
                    selected = element;
                    return true;
                }
                rowY += 36;
            }
        } else if (click.button() == 1) {
            int rowY = 66;
            for (HudElement element : ChatGPTVisuals.HUD.all()) {
                if (inside(click, width - 170, rowY, width - 22, rowY + 30)) {
                    selected = element;
                    element.visible(!element.visible());
                    dev.chatgptvisuals.config.ConfigManager.save();
                    return true;
                }
                rowY += 36;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (dragging && selected != null) {
            selected.position(
                    Math.max(0, (float) (click.x() - dragOffsetX - 14)),
                    Math.max(0, (float) (click.y() - dragOffsetY - 60))
            );
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = false;
        dev.chatgptvisuals.config.ConfigManager.save();
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (selected != null) {
            selected.scale(selected.scale() + (verticalAmount > 0 ? 0.05f : -0.05f));
            dev.chatgptvisuals.config.ConfigManager.save();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void close() {
        dev.chatgptvisuals.config.ConfigManager.save();
        super.close();
    }

    @Override public boolean shouldPause() { return false; }

    private static boolean inside(Click click, int x1, int y1, int x2, int y2) {
        return click.x() >= x1 && click.x() <= x2 && click.y() >= y1 && click.y() <= y2;
    }

    private static Text ui(String value) {
        return Text.literal(value).styled(style -> style.withFont(new StyleSpriteSource.Font(Identifier.of("chatgpt_visuals", "ui"))));
    }
}
