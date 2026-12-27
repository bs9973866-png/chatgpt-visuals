package dev.chatgptvisuals.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.chatgptvisuals.ChatGPTVisuals;
import dev.chatgptvisuals.hud.HudElement;
import dev.chatgptvisuals.module.VisualModule;
import dev.chatgptvisuals.module.setting.ModuleSetting;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final String FILE_NAME = "config.json";

    private ConfigManager() {}

    private static Path configPath() {
        return net.minecraft.client.MinecraftClient.getInstance().runDirectory.toPath()
                .resolve("chatgpt-visuals").resolve(FILE_NAME);
    }

    public static void load() {
        Path path = configPath();
        if (!Files.exists(path)) return;

        try {
            JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            JsonObject modules = root.has("modules") ? root.getAsJsonObject("modules") : new JsonObject();
            for (VisualModule module : ChatGPTVisuals.MODULES.all()) {
                if (!modules.has(module.name())) continue;
                JsonObject moduleData = modules.getAsJsonObject(module.name());
                if (moduleData.has("enabled")) module.setEnabled(moduleData.get("enabled").getAsBoolean());
                JsonObject settings = moduleData.has("settings")
                        ? moduleData.getAsJsonObject("settings") : new JsonObject();
                for (ModuleSetting setting : module.settings()) {
                    if (settings.has(setting.name())) setting.read(settings.get(setting.name()));
                }
            }

            JsonObject hud = root.has("hud") ? root.getAsJsonObject("hud") : new JsonObject();
            for (HudElement element : ChatGPTVisuals.HUD.all()) {
                if (!hud.has(element.id())) continue;
                JsonObject data = hud.getAsJsonObject(element.id());
                if (data.has("x") && data.has("y")) {
                    element.position(data.get("x").getAsFloat(), data.get("y").getAsFloat());
                }
                if (data.has("scale")) element.scale(data.get("scale").getAsFloat());
                if (data.has("visible")) element.visible(data.get("visible").getAsBoolean());
            }
        } catch (Exception exception) {
            System.err.println("[ChatGPT Visuals] Could not load config: " + exception.getMessage());
        }
    }

    public static void save() {
        try {
            Path path = configPath();
            Files.createDirectories(path.getParent());
            JsonObject root = new JsonObject();
            JsonObject modules = new JsonObject();

            for (VisualModule module : ChatGPTVisuals.MODULES.all()) {
                JsonObject moduleData = new JsonObject();
                moduleData.addProperty("enabled", module.enabled());
                JsonObject settings = new JsonObject();
                for (ModuleSetting setting : module.settings()) {
                    settings.add(setting.name(), setting.write());
                }
                moduleData.add("settings", settings);
                modules.add(module.name(), moduleData);
            }

            JsonObject hud = new JsonObject();
            for (HudElement element : ChatGPTVisuals.HUD.all()) {
                JsonObject data = new JsonObject();
                data.addProperty("x", element.x());
                data.addProperty("y", element.y());
                data.addProperty("scale", element.scale());
                data.addProperty("visible", element.visible());
                hud.add(element.id(), data);
            }

            root.add("modules", modules);
            root.add("hud", hud);
            Files.writeString(path, root.toString());
        } catch (IOException exception) {
            System.err.println("[ChatGPT Visuals] Could not save config: " + exception.getMessage());
        }
    }
}
