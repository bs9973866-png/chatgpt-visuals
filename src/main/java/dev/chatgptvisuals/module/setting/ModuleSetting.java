package dev.chatgptvisuals.module.setting;

import com.google.gson.JsonElement;

public abstract class ModuleSetting {
    private final String name;
    private final String description;

    protected ModuleSetting(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String name() { return name; }
    public String description() { return description; }
    public abstract String displayValue();
    public abstract void cycle();
    public abstract JsonElement write();
    public abstract void read(JsonElement value);
}
