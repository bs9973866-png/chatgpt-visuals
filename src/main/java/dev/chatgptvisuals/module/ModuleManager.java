package dev.chatgptvisuals.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private final List<VisualModule> modules = new ArrayList<>();

    public void register(VisualModule module) { modules.add(module); }
    public List<VisualModule> all() { return Collections.unmodifiableList(modules); }
    public void tick() { modules.stream().filter(VisualModule::enabled).forEach(VisualModule::tick); }

    public void registerDefaults() {
        register(new VisualModule("Watermark", "Displays the client name and version.") {});
        register(new VisualModule("FPS", "Shows the current frame rate.") {});
        register(new VisualModule("Coordinates", "Displays your current position.") {});
        register(new VisualModule("Keystrokes", "Shows movement and mouse input.") {});
        register(new VisualModule("Armor", "Displays equipped armor.") {});
    }
}
