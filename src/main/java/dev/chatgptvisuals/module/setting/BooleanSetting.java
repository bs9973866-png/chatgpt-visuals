package dev.chatgptvisuals.module.setting;

public final class BooleanSetting extends ModuleSetting {
    private boolean value;

    public BooleanSetting(String name, String description, boolean initial) {
        super(name, description);
        value = initial;
    }

    public boolean value() { return value; }
    public void set(boolean value) { this.value = value; }
    @Override public String displayValue() { return value ? "ON" : "OFF"; }
    @Override public void cycle() { value = !value; }
}
