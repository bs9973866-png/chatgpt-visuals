package dev.chatgptvisuals.hud;

public final class HudElement {
    private final String id;
    private final String title;
    private float x;
    private float y;
    private float scale = 1.0f;
    private boolean visible = true;

    public HudElement(String id, String title, float x, float y) {
        this.id = id;
        this.title = title;
        this.x = x;
        this.y = y;
    }

    public String id() { return id; }
    public String title() { return title; }
    public float x() { return x; }
    public float y() { return y; }
    public float scale() { return scale; }
    public boolean visible() { return visible; }
    public void position(float x, float y) { this.x = x; this.y = y; }
    public void scale(float scale) { this.scale = Math.max(0.5f, Math.min(2.0f, scale)); }
    public void visible(boolean visible) { this.visible = visible; }
}
