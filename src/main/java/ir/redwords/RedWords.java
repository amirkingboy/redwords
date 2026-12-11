package ir.redwords;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class RedWords implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WordList.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Open Red Words", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "Red Words"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) client.setScreen(new WordScreen());
        });
    }
}
