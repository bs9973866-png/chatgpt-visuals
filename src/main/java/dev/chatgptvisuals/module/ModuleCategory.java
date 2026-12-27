package dev.chatgptvisuals.module;

public enum ModuleCategory {
    HUD("HUD"),
    INTERFACE("Interface"),
    EFFECTS("Effects");

    private final String title;
    ModuleCategory(String title) { this.title = title; }
    public String title() { return title; }
}
