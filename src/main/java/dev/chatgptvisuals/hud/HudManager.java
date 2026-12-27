package dev.chatgptvisuals.hud;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HudManager {
    private final List<HudElement> elements = new ArrayList<>();

    public HudManager() {
        elements.add(new HudElement("watermark", "Watermark", 12, 12));
        elements.add(new HudElement("fps", "FPS Counter", 12, 38));
        elements.add(new HudElement("coordinates", "Coordinates", 12, 62));
    }

    public List<HudElement> all() { return Collections.unmodifiableList(elements); }
}
