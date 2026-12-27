package dev.chatgptvisuals.hud;

import dev.chatgptvisuals.util.Animation;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class HudEditorScreen extends Screen {
    public static final HudManager HUD = new HudManager();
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
        opening.update(0.2f);
        context.fill(0, 0, width, height, 0xAA05080D);
        context.drawTextWithShadow(textRenderer, Text.literal("HUD EDITOR"), 18, 18, 0xFFF2F5FA);
        context.drawTextWithShadow(textRenderer, Text.literal("Drag elements to move  •  Right click to select"), 18, 34, 0xFF9AA8BB);

        int grid = 32;
        for (int x = 0; x < width; x += grid) context.fill(x, 0, x + 1, height, 0x182E3B50);
        for (int y = 0; y < height; y += grid) context.fill(0, y, width, y + 1, 0x182E3B50);

        for (HudElement element : HUD.all()) {
            if (!element.visible()) continue;
            int x = (int) element.x();
            int y = (int) element.y();
            int w = Math.round(100 * element.scale());
            int h = Math.round(22 * element.scale());
            boolean active = element == selected;
            context.fill(x, y, x + w, y + h, active ? 0xCC253B56 : 0xAA111A27);
            context.fill(x, y, x + w, y + 1, active ? 0xFF9BC3FF : 0xFF52647B);
            context.drawTextWithShadow(textRenderer, Text.literal(element.title()), x + 7, y + 7, 0xFFF1F5FB);
        }

        context.drawTextWithShadow(textRenderer, Text.literal("ESC  •  BACK"), 18, height - 24, 0xFF8D9AAF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            for (HudElement element : HUD.all()) {
                int x = (int) element.x();
                int y = (int) element.y();
                int w = Math.round(100 * element.scale());
                int h = Math.round(22 * element.scale());
                if (click.x() >= x && click.x() <= x + w && click.y() >= y && click.y() <= y + h) {
                    selected = element;
                    dragging = true;
                    dragOffsetX = click.x() - x;
                    dragOffsetY = click.y() - y;
                    return true;
                }
            }
        } else if (click.button() == 1) {
            for (HudElement element : HUD.all()) {
                int x = (int) element.x();
                int y = (int) element.y();
                if (click.x() >= x && click.x() <= x + 110 && click.y() >= y && click.y() <= y + 28) {
                    selected = element;
                    element.visible(!element.visible());
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (dragging && selected != null) {
            selected.position((float) (click.x() - dragOffsetX), (float) (click.y() - dragOffsetY));
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = false;
        return super.mouseReleased(click);
    }

    @Override
    public boolean shouldPause() { return false; }
}
