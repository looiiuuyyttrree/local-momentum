package example.localmomentum;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public final class LocalMomentumClient implements ClientModInitializer {
    private static final double MAX_MULTIPLIER = 1000.0;
    private static final double INCREASE_PER_TICK = 0.01;

    private KeyMapping toggleKey;
    private boolean active = false;
    private double multiplier = 1.0;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.local_momentum.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                KeyMapping.Category.MISC
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(Minecraft client) {
        // Run only when this client hosts an integrated single-player world.
        if (client.getSingleplayerServer() == null || client.player == null) {
            active = false;
            multiplier = 1.0;
            return;
        }

        while (toggleKey.consumeClick()) {
            active = !active;
            multiplier = 1.0;
        }

        if (!active) {
            return;
        }

        double nextMultiplier =
            Math.min(MAX_MULTIPLIER, multiplier + INCREASE_PER_TICK);
        double scale = nextMultiplier / multiplier;
        multiplier = nextMultiplier;

        Vec3 velocity = client.player.getDeltaMovement();
        client.player.setDeltaMovement(
            velocity.x * scale,
            velocity.y,
            velocity.z * scale
        );
    }
}
