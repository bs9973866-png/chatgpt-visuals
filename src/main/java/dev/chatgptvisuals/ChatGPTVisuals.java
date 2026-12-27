package dev.chatgptvisuals;

import dev.chatgptvisuals.config.ConfigManager;
import dev.chatgptvisuals.gui.ClickGuiScreen;
import dev.chatgptvisuals.hud.HudEditorScreen;
import dev.chatgptvisuals.hud.HudManager;
import dev.chatgptvisuals.hud.HudRenderer;
import dev.chatgptvisuals.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class ChatGPTVisuals implements ClientModInitializer {
    public static final String NAME = "ChatGPT Visuals";
    public static final ModuleManager MODULES = new ModuleManager();
    public static final HudManager HUD = new HudManager();

    private static KeyBinding clickGuiKey;
    private static KeyBinding hudEditorKey;

    @Override
    public void onInitializeClient() {
        MODULES.registerDefaults();
        ConfigManager.load();
        HudRenderer.register();

        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.chatgpt_visuals.click_gui", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC
        ));
        hudEditorKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.chatgpt_visuals.hud_editor", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_CONTROL, KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (clickGuiKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            while (hudEditorKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new HudEditorScreen());
            }
            MODULES.tick();
        });
    }
}
