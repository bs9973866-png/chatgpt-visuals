package dev.chatgptvisuals.module;

public abstract class VisualModule {
    private final String name;
    private final String description;
    private boolean enabled;

    protected VisualModule(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public final String name() { return name; }
    public final String description() { return description; }
    public final boolean enabled() { return enabled; }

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
