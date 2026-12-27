package dev.chatgptvisuals.module;

import dev.chatgptvisuals.module.setting.BooleanSetting;
import dev.chatgptvisuals.module.setting.NumberSetting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private final List<VisualModule> modules = new ArrayList<>();

    public void register(VisualModule module) { modules.add(module); }
    public List<VisualModule> all() { return Collections.unmodifiableList(modules); }
    public List<VisualModule> byCategory(ModuleCategory category) {
        return modules.stream().filter(module -> module.category() == category).toList();
    }
    public void tick() { modules.stream().filter(VisualModule::enabled).forEach(VisualModule::tick); }

    public void registerDefaults() {
        register(new VisualModule("Watermark", "Client name and version display.", ModuleCategory.HUD) {{
            addSetting(new BooleanSetting("Show version", "Display the client version.", true));
            addSetting(new BooleanSetting("Rounded background", "Use a soft panel behind the text.", true));
            addSetting(new NumberSetting("Opacity", "Background opacity.", 0.82, 0.1, 1.0, 0.05));
        }});
        register(new VisualModule("FPS Counter", "Current frames per second.", ModuleCategory.HUD) {{
            addSetting(new BooleanSetting("Show label", "Display the FPS label.", true));
            addSetting(new BooleanSetting("Background", "Draw a subtle background.", true));
        }});
        register(new VisualModule("Coordinates", "Player position display.", ModuleCategory.HUD) {{
            addSetting(new BooleanSetting("Show direction", "Display cardinal direction.", true));
            addSetting(new BooleanSetting("Show decimals", "Display decimal coordinates.", false));
        }});
        register(new VisualModule("Keystrokes", "Movement and mouse input display.", ModuleCategory.HUD) {{
            addSetting(new BooleanSetting("Show mouse buttons", "Display left and right mouse state.", true));
            addSetting(new NumberSetting("Scale", "Widget scale.", 1.0, 0.5, 1.5, 0.05));
        }});
        register(new VisualModule("Armor", "Equipped armor display.", ModuleCategory.HUD) {{
            addSetting(new BooleanSetting("Durability", "Show item durability.", true));
        }});
        register(new VisualModule("Click GUI", "Interface appearance and behavior.", ModuleCategory.INTERFACE) {{
            addSetting(new BooleanSetting("Blur background", "Dim the world behind the menu.", true));
            addSetting(new NumberSetting("Animation speed", "Menu transition speed.", 0.18, 0.05, 0.4, 0.01));
        }});
        register(new VisualModule("Notifications", "Small animated status messages.", ModuleCategory.INTERFACE) {{
            addSetting(new BooleanSetting("Module notifications", "Notify when modules change state.", true));
            addSetting(new NumberSetting("Duration", "Notification lifetime in seconds.", 3.0, 1.0, 8.0, 0.5));
        }});
        register(new VisualModule("Interface Glow", "Subtle interface accent effects.", ModuleCategory.EFFECTS) {{
            addSetting(new BooleanSetting("Accent glow", "Enable soft accent highlights.", true));
            addSetting(new NumberSetting("Glow intensity", "Strength of the accent effect.", 0.45, 0.0, 1.0, 0.05));
        }});
    }
}
