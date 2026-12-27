package dev.chatgptvisuals.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class NumberSetting extends ModuleSetting {
    private final double min;
    private final double max;
    private final double step;
    private double value;

    public NumberSetting(String name, String description, double value, double min, double max, double step) {
        super(name, description);
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = clamp(value);
    }

    public double value() { return value; }
    public void set(double value) { this.value = clamp(value); }
    private double clamp(double value) { return Math.max(min, Math.min(max, value)); }
    @Override public String displayValue() { return String.format(java.util.Locale.ROOT, "%.2f", value); }
    @Override public void cycle() { set(value + step); }
    public void reverse() { set(value - step); }
    @Override public JsonElement write() { return new JsonPrimitive(value); }
    @Override public void read(JsonElement value) {
        if (value != null && value.isJsonPrimitive()) set(value.getAsDouble());
    }
}
