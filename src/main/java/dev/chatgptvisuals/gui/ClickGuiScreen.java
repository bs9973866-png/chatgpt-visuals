package dev.chatgptvisuals.gui;

import dev.chatgptvisuals.ChatGPTVisuals;
import dev.chatgptvisuals.module.ModuleCategory;
import dev.chatgptvisuals.module.VisualModule;
import dev.chatgptvisuals.module.setting.ModuleSetting;
import dev.chatgptvisuals.module.setting.NumberSetting;
import dev.chatgptvisuals.util.Animation;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.text.StyleSpriteSource;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_W = 690;
    private static final int PANEL_H = 438;
    private final Animation opening = new Animation(0.0f);
    private ModuleCategory category = ModuleCategory.HUD;
    private VisualModule selected;
    private int scroll;
    private TextFieldWidget searchField;

    @Override
    protected void init() {
        int panelWidth = Math.min(PANEL_W, width - 28);
        int left = (width - panelWidth) / 2;
        int top = (height - Math.min(PANEL_H, height - 28)) / 2;
        searchField = new TextFieldWidget(textRenderer, left + panelWidth - 202, top + 17, 176, 22, Text.literal("Search"));
        searchField.setPlaceholder(Text.literal("Search modules..."));
        addDrawableChild(searchField);
    }

    private List<VisualModule> visibleModules() {
        String query = searchField == null ? "" : searchField.getText().trim().toLowerCase(java.util.Locale.ROOT);
        return ChatGPTVisuals.MODULES.byCategory(category).stream()
                .filter(module -> query.isEmpty() || module.name().toLowerCase(java.util.Locale.ROOT).contains(query)
                        || module.description().toLowerCase(java.util.Locale.ROOT).contains(query))
                .toList();
    }

    public ClickGuiScreen() {
        super(Text.literal("ChatGPT Visuals"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        opening.target(1.0f);
        opening.update(0.16f);
        context.fill(0, 0, width, height, 0xB805080D);

        int panelWidth = Math.min(PANEL_W, width - 28);
        int panelHeight = Math.min(PANEL_H, height - 28);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2 + (int) ((1.0f - opening.value()) * 16);

        rounded(context, left, top, left + panelWidth, top + panelHeight, 0xF20C111A);
        rounded(context, left + 1, top + 1, left + panelWidth - 1, top + 62, 0xFF141C28);
        context.fill(left + 1, top + 61, left + panelWidth - 1, top + 62, 0xFF293547);

        context.drawTextWithShadow(textRenderer, ui("CHATGPT VISUALS"), left + 22, top + 16, 0xFFF4F7FC);
        context.drawTextWithShadow(textRenderer, ui("A CLEAN VISUAL EXPERIENCE"), left + 22, top + 34, 0xFF8796AA);
        context.drawTextWithShadow(textRenderer, ui("FABRIC 1.21.11"), left + panelWidth - 350, top + 25, 0xFF9BAAC0);

        int sidebarX = left + 14;
        int sidebarY = top + 78;
        int sidebarW = 132;
        rounded(context, sidebarX, sidebarY, sidebarX + sidebarW, top + panelHeight - 16, 0xFF101722);
        context.drawTextWithShadow(textRenderer, ui("WORKSPACE"), sidebarX + 12, sidebarY + 13, 0xFF69788D);

        int catY = sidebarY + 34;
        for (ModuleCategory item : ModuleCategory.values()) {
            boolean active = item == category;
            rounded(context, sidebarX + 7, catY, sidebarX + sidebarW - 7, catY + 31,
                    active ? 0xFF26364B : 0x00101822);
            if (active) context.fill(sidebarX + 7, catY + 7, sidebarX + 9, catY + 24, 0xFF9FC4FF);
            context.drawTextWithShadow(textRenderer, ui(item.title()), sidebarX + 17, catY + 10,
                    active ? 0xFFF0F5FC : 0xFF9AA8BA);
            catY += 38;
        }

        int mainX = sidebarX + sidebarW + 16;
        int mainW = left + panelWidth - mainX - 16;
        context.drawTextWithShadow(textRenderer, ui(category.title().toUpperCase()), mainX + 2, sidebarY + 9, 0xFFF1F5FB);
        context.drawTextWithShadow(textRenderer, ui("Select a module to inspect its settings."), mainX + 2, sidebarY + 24, 0xFF8290A3);

        int listX = mainX;
        int listY = sidebarY + 48;
        int listW = selected == null ? mainW : Math.max(190, mainW - 190);
        int rowH = 47;
        int index = 0;
        for (VisualModule module : visibleModules()) {
            int y = listY + index * rowH - scroll;
            if (y + 40 > listY && y < top + panelHeight - 12) {
                boolean hovered = mouseX >= listX && mouseX <= listX + listW && mouseY >= y && mouseY <= y + 40;
                rounded(context, listX, y, listX + listW, y + 40,
                        module == selected ? 0xFF202E40 : hovered ? 0xFF1B2635 : 0xFF151E2A);
                context.drawTextWithShadow(textRenderer, ui(module.name()), listX + 12, y + 8, 0xFFEAF0F8);
                context.drawTextWithShadow(textRenderer, ui(module.description()), listX + 12, y + 23, 0xFF8795A8);
                drawToggle(context, listX + listW - 45, y + 12, module.enabled());
            }
            index++;
        }

        if (selected != null && selected.category() == category) {
            int sx = mainX + mainW - 176;
            int sy = listY;
            rounded(context, sx, sy, sx + 176, top + panelHeight - 16, 0xFF111A26);
            context.drawTextWithShadow(textRenderer, ui("SETTINGS"), sx + 12, sy + 12, 0xFF9EBCE2);
            context.drawTextWithShadow(textRenderer, ui(selected.name()), sx + 12, sy + 28, 0xFFEAF0F8);
            int settingY = sy + 53;
            for (ModuleSetting setting : selected.settings()) {
                rounded(context, sx + 8, settingY, sx + 168, settingY + 42, 0xFF1A2533);
                context.drawTextWithShadow(textRenderer, ui(setting.name()), sx + 16, settingY + 7, 0xFFE5EBF4);
                context.drawTextWithShadow(textRenderer, ui(setting.displayValue()), sx + 16, settingY + 23, 0xFF9DBBE0);
                settingY += 48;
            }
            if (selected.settings().isEmpty()) {
                context.drawTextWithShadow(textRenderer, ui("No settings yet"), sx + 12, sy + 60, 0xFF8492A5);
            }
        }

        context.drawTextWithShadow(textRenderer, ui("RIGHT SHIFT  •  CLOSE"), left + 20,
                top + panelHeight - 19, 0xFF77869B);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int panelWidth = Math.min(PANEL_W, width - 28);
        int panelHeight = Math.min(PANEL_H, height - 28);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2 + (int) ((1.0f - opening.value()) * 16);
        int sidebarX = left + 14;
        int sidebarY = top + 78;
        int catY = sidebarY + 34;

        if (click.button() == 0) {
            for (ModuleCategory item : ModuleCategory.values()) {
                if (inside(click, sidebarX + 7, catY, sidebarX + 125, catY + 31)) {
                    category = item;
                    selected = null;
                    scroll = 0;
                    return true;
                }
                catY += 38;
            }

            int mainX = sidebarX + 148;
            int mainW = left + panelWidth - mainX - 16;
            int listX = mainX;
            int listY = sidebarY + 48;
            int listW = selected == null ? mainW : Math.max(190, mainW - 190);
            int index = 0;
            for (VisualModule module : visibleModules()) {
                int y = listY + index * 47 - scroll;
                if (inside(click, listX, y, listX + listW, y + 40)) {
                    if (click.x() >= listX + listW - 52) {
                        module.toggle();
                        dev.chatgptvisuals.config.ConfigManager.save();
                    }
                    selected = module;
                    return true;
                }
                index++;
            }

            if (selected != null) {
                int sx = mainX + mainW - 176;
                int sy = listY + 53;
                for (ModuleSetting setting : selected.settings()) {
                    if (inside(click, sx + 8, sy, sx + 168, sy + 42)) {
                        setting.cycle();
                        dev.chatgptvisuals.config.ConfigManager.save();
                        return true;
                    }
                    sy += 48;
                }
            }
        } else if (click.button() == 1 && selected != null) {
            int mainX = left + 14 + 132 + 16;
            int mainW = left + panelWidth - mainX - 16;
            int sx = mainX + mainW - 176;
            int sy = top + 78 + 48 + 53;
            for (ModuleSetting setting : selected.settings()) {
                if (inside(click, sx + 8, sy, sx + 168, sy + 42)) {
                    if (setting instanceof NumberSetting number) {
                        number.reverse();
                        dev.chatgptvisuals.config.ConfigManager.save();
                    }
                    return true;
                }
                sy += 48;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int count = visibleModules().size();
        int max = Math.max(0, count * 47 - 250);
        scroll = Math.max(0, Math.min(max, scroll - (int) (verticalAmount * 28)));
        return true;
    }

    @Override
    public void close() {
        dev.chatgptvisuals.config.ConfigManager.save();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }

    private static boolean inside(Click click, int x1, int y1, int x2, int y2) {
        return click.x() >= x1 && click.x() <= x2 && click.y() >= y1 && click.y() <= y2;
    }

    private static void drawToggle(DrawContext context, int x, int y, boolean enabled) {
        rounded(context, x, y, x + 32, y + 17, enabled ? 0xFF769FD4 : 0xFF394657);
        int knobX = enabled ? x + 18 : x + 3;
        rounded(context, knobX, y + 3, knobX + 11, y + 14, 0xFFF5F7FA);
    }

    private static Text ui(String value) {
        return Text.literal(value).styled(style -> style.withFont(new StyleSpriteSource.Font(Identifier.of("chatgpt_visuals", "ui"))));
    }

    private static void rounded(DrawContext context, int x1, int y1, int x2, int y2, int color) {
        context.fill(x1 + 4, y1, x2 - 4, y2, color);
        context.fill(x1, y1 + 4, x2, y2 - 4, color);
        context.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, color);
    }
}
