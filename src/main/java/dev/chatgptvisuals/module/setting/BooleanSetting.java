package dev.chatgptvisuals.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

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
    @Override public JsonElement write() { return new JsonPrimitive(value); }
    @Override public void read(JsonElement value) {
        if (value != null && value.isJsonPrimitive()) this.value = value.getAsBoolean();
    }
}
