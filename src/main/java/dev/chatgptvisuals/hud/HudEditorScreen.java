package dev.chatgptvisuals.hud;

import dev.chatgptvisuals.ChatGPTVisuals;
import dev.chatgptvisuals.util.Animation;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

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

        int panelW = Math.min(650, width - 32);
        int panelH = Math.min(390, height - 32);
        int left = (width - panelW) / 2;
        int top = (height - panelH) / 2 + (int) ((1.0f - opening.value()) * 14);
        context.fill(left, top, left + panelW, top + panelH, 0xE90D141E);
        context.fill(left, top, left + panelW, top + 48, 0xFF172231);
        context.drawTextWithShadow(textRenderer, ui("HUD EDITOR"), left + 16, top + 12, 0xFFF1F5FB);
        context.drawTextWithShadow(textRenderer, ui("Drag to move  •  Right click to show / hide  •  Scroll to resize"),
                left + 16, top + 29, 0xFF91A0B4);

        int previewL = left + 14;
        int previewT = top + 60;
        int previewR = left + panelW - 190;
        int previewB = top + panelH - 14;
        context.fill(previewL, previewT, previewR, previewB, 0xFF0A1018);
        for (int x = previewL; x < previewR; x += 24) context.fill(x, previewT, x + 1, previewB, 0x182E3B50);
        for (int y = previewT; y < previewB; y += 24) context.fill(previewL, y, previewR, y + 1, 0x182E3B50);

        for (HudElement element : ChatGPTVisuals.HUD.all()) {
            if (!element.visible()) continue;
            int x = previewL + Math.round(element.x());
            int y = previewT + Math.round(element.y());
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

        int sideX = previewR + 12;
        context.fill(sideX, previewT, left + panelW - 14, previewB, 0xFF111B28);
        context.drawTextWithShadow(textRenderer, ui("ELEMENTS"), sideX + 10, previewT + 12, 0xFF9EBCE2);
        int rowY = previewT + 32;
        for (HudElement element : ChatGPTVisuals.HUD.all()) {
            context.fill(sideX + 7, rowY, left + panelW - 21, rowY + 29, 0xFF1A2635);
            context.drawTextWithShadow(textRenderer, ui(element.title()), sideX + 14, rowY + 10,
                    element.visible() ? 0xFFEAF0F8 : 0xFF68778B);
            context.drawTextWithShadow(textRenderer, ui(element.visible() ? "ON" : "OFF"),
                    left + panelW - 48, rowY + 10, element.visible() ? 0xFF9FC4FF : 0xFF718096);
            rowY += 35;
        }

        if (selected != null) {
            context.drawTextWithShadow(textRenderer, ui("SCALE  " + String.format(java.util.Locale.ROOT, "%.2f", selected.scale())),
                    sideX + 10, previewB - 34, 0xFF9EBCE2);
            context.drawTextWithShadow(textRenderer, ui("POSITION  " + (int) selected.x() + " / " + (int) selected.y()),
                    sideX + 10, previewB - 19, 0xFF8796AA);
        }
        context.drawTextWithShadow(textRenderer, ui("ESC  •  BACK"), left + 16, top + panelH - 19, 0xFF8796AA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int panelW = Math.min(650, width - 32);
        int panelH = Math.min(390, height - 32);
        int left = (width - panelW) / 2;
        int top = (height - panelH) / 2 + (int) ((1.0f - opening.value()) * 14);
        int previewL = left + 14;
        int previewT = top + 60;
        int previewR = left + panelW - 190;

        if (click.button() == 0) {
            for (HudElement element : ChatGPTVisuals.HUD.all()) {
                int x = previewL + Math.round(element.x());
                int y = previewT + Math.round(element.y());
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
            int rowY = previewT + 32;
            for (HudElement element : ChatGPTVisuals.HUD.all()) {
                if (inside(click, previewR + 7, rowY, left + panelW - 21, rowY + 29)) {
                    selected = element;
                    return true;
                }
                rowY += 35;
            }
        } else if (click.button() == 1) {
            for (HudElement element : ChatGPTVisuals.HUD.all()) {
                int x = previewL + Math.round(element.x());
                int y = previewT + Math.round(element.y());
                if (inside(click, x, y, x + 140, y + 32)) {
                    selected = element;
                    element.visible(!element.visible());
                    dev.chatgptvisuals.config.ConfigManager.save();
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (dragging && selected != null) {
            int previewL = (width - Math.min(650, width - 32)) / 2 + 14;
            int previewT = (height - Math.min(390, height - 32)) / 2 + 60;
            selected.position(
                    Math.max(0, (float) (click.x() - dragOffsetX - previewL)),
                    Math.max(0, (float) (click.y() - dragOffsetY - previewT))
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
        return Text.literal(value).styled(style -> style.withFont(Identifier.of("chatgpt_visuals", "ui")));
    }
}
