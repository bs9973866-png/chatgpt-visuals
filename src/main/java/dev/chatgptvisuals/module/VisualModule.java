package dev.chatgptvisuals.module;

import dev.chatgptvisuals.module.setting.ModuleSetting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class VisualModule {
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final List<ModuleSetting> settings = new ArrayList<>();
    private boolean enabled;

    protected VisualModule(String name, String description, ModuleCategory category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public final String name() { return name; }
    public final String description() { return description; }
    public final ModuleCategory category() { return category; }
    public final boolean enabled() { return enabled; }
    public final List<ModuleSetting> settings() { return Collections.unmodifiableList(settings); }

    protected final <T extends ModuleSetting> T addSetting(T setting) {
        settings.add(setting);
        return setting;
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable(); else onDisable();
    }

    public final void toggle() { setEnabled(!enabled); }
    public void tick() {}
    protected void onEnable() {}
    protected void onDisable() {}
}
