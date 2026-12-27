package dev.chatgptvisuals.gui;

import dev.chatgptvisuals.ChatGPTVisuals;
import dev.chatgptvisuals.module.VisualModule;
import dev.chatgptvisuals.util.Animation;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class ClickGuiScreen extends Screen {
    private final Animation opening = new Animation(0.0f);
    private int scroll;

    public ClickGuiScreen() {
        super(Text.literal("ChatGPT Visuals"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        opening.target(1.0f);
        opening.update(0.18f);
        context.fill(0, 0, width, height, 0x9905080D);

        int panelWidth = Math.min(560, width - 36);
        int panelHeight = Math.min(390, height - 36);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;
        int slide = (int) ((1.0f - opening.value()) * 18);
        top += slide;

        rounded(context, left, top, left + panelWidth, top + panelHeight, 0xF20D1119);
        rounded(context, left + 1, top + 1, left + panelWidth - 1, top + 54, 0xFF151C28);
        context.fill(left + 16, top + 53, left + panelWidth - 16, top + 54, 0xFF303B4B);

        context.drawTextWithShadow(textRenderer, Text.literal("CHATGPT VISUALS"), left + 20, top + 18, 0xFFF2F5FA);
        context.drawTextWithShadow(textRenderer, Text.literal("VISUAL CLIENT  /  1.0.0"), left + 20, top + 34, 0xFF8D9AAF);

        int listTop = top + 70;
        int rowHeight = 43;
        int index = 0;
        for (VisualModule module : ChatGPTVisuals.MODULES.all()) {
            int y = listTop + index * rowHeight - scroll;
            if (y > top + 58 && y < top + panelHeight - 12) {
                boolean hovered = mouseX >= left + 16 && mouseX <= left + panelWidth - 16
                        && mouseY >= y && mouseY <= y + 36;
                rounded(context, left + 16, y, left + panelWidth - 16, y + 36,
                        hovered ? 0xFF202B3A : 0xFF171E29);
                context.drawTextWithShadow(textRenderer, Text.literal(module.name()), left + 28, y + 7, 0xFFE8EDF5);
                context.drawTextWithShadow(textRenderer, Text.literal(module.description()), left + 28, y + 21, 0xFF8491A4);
                int toggleColor = module.enabled() ? 0xFF8DB7FF : 0xFF485365;
                rounded(context, left + panelWidth - 62, y + 10, left + panelWidth - 34, y + 26, toggleColor);
                context.fill(left + panelWidth - (module.enabled() ? 43 : 59), y + 12,
                        left + panelWidth - (module.enabled() ? 37 : 53), y + 24, 0xFFFFFFFF);
            }
            index++;
        }

        context.drawTextWithShadow(textRenderer, Text.literal("RIGHT SHIFT  •  CLOSE"), left + 20,
                top + panelHeight - 19, 0xFF77869B);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int panelWidth = Math.min(560, width - 36);
        int panelHeight = Math.min(390, height - 36);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2 + (int) ((1.0f - opening.value()) * 18);
        int index = 0;
        for (VisualModule module : ChatGPTVisuals.MODULES.all()) {
            int y = top + 70 + index * 43 - scroll;
            if (click.x() >= left + 16 && click.x() <= left + panelWidth - 16
                    && click.y() >= y && click.y() <= y + 36 && click.button() == 0) {
                module.toggle();
                return true;
            }
            index++;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int max = Math.max(0, ChatGPTVisuals.MODULES.all().size() * 43 - 280);
        scroll = Math.max(0, Math.min(max, scroll - (int) (verticalAmount * 28)));
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }

    private static void rounded(DrawContext context, int x1, int y1, int x2, int y2, int color) {
        context.fill(x1 + 3, y1, x2 - 3, y2, color);
        context.fill(x1, y1 + 3, x2, y2 - 3, color);
        context.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, color);
    }
}
