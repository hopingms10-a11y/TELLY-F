package dev.wrench.telly;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class TellyMod implements ClientModInitializer {
    private final TellyBridge bridge = new TellyBridge();
    private KeyMapping toggleKey;

    private void toggle(Minecraft mc) {
        TellyConfig.enabled = !TellyConfig.enabled;
        if (!TellyConfig.enabled) bridge.release(mc);
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("telly " + (TellyConfig.enabled ? "on" : "off")), true);
        }
    }

    @Override
    public void onInitializeClient() {
        // Category and Identifier names are unverified against 1.21.11, see README.
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("telly", "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.telly.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));

        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            while (toggleKey.consumeClick()) toggle(mc);
            bridge.startTick(mc);
        });
        ClientTickEvents.END_CLIENT_TICK.register(bridge::endTick);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("telly")
                .executes(ctx -> {
                    toggle(ctx.getSource().getClient());
                    return 1;
                })
                .then(ClientCommandManager.literal("speed")
                    .then(ClientCommandManager.argument("degPerTick", FloatArgumentType.floatArg(1.0f, 180.0f))
                        .executes(ctx -> {
                            TellyConfig.rotationSpeed = FloatArgumentType.getFloat(ctx, "degPerTick");
                            ctx.getSource().sendFeedback(Component.literal("rotation speed " + TellyConfig.rotationSpeed));
                            return 1;
                        })))
                .then(ClientCommandManager.literal("tolerance")
                    .then(ClientCommandManager.argument("deg", FloatArgumentType.floatArg(0.1f, 45.0f))
                        .executes(ctx -> {
                            TellyConfig.tolerance = FloatArgumentType.getFloat(ctx, "deg");
                            ctx.getSource().sendFeedback(Component.literal("tolerance " + TellyConfig.tolerance));
                            return 1;
                        })))
                .then(ClientCommandManager.literal("airdelay")
                    .then(ClientCommandManager.argument("ticks", IntegerArgumentType.integer(0, 10))
                        .executes(ctx -> {
                            TellyConfig.airDelayTicks = IntegerArgumentType.getInteger(ctx, "ticks");
                            ctx.getSource().sendFeedback(Component.literal("air delay " + TellyConfig.airDelayTicks));
                            return 1;
                        })))));
    }
}
