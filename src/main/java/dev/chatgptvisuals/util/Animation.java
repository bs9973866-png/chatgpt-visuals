package dev.chatgptvisuals.util;

public final class Animation {
    private float value;
    private float target;

    public Animation(float initial) {
        value = initial;
        target = initial;
    }

    public void target(float target) { this.target = Math.max(0.0f, Math.min(1.0f, target)); }
    public float value() { return value; }

    public void update(float speed) {
        value += (target - value) * Math.max(0.0f, Math.min(1.0f, speed));
        if (Math.abs(target - value) < 0.001f) value = target;
    }

    public static float easeOutCubic(float t) {
        float inverse = 1.0f - Math.max(0.0f, Math.min(1.0f, t));
        return 1.0f - inverse * inverse * inverse;
    }
}
