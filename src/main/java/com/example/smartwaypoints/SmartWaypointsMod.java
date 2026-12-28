package com.example.smartwaypoints;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class SmartWaypointsMod implements ClientModInitializer {
    public static WaypointData config;
    private static boolean wasDead = false;
    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        config = WaypointData.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.smartwaypoints.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                "category.smartwaypoints"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (openMenuKey.wasPressed()) {
                client.setScreen(new WaypointMenuScreen());
            }

            if (client.player.isDead() && !wasDead) {
                config.setTarget("Место смерти", client.player.getBlockPos());
                wasDead = true;
            } else if (!client.player.isDead()) {
                wasDead = false;
            }
        });

        HudRenderCallback.EVENT.register((drawContext, renderTickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!config.hudEnabled || client.player == null || client.options.hudHidden) return;

            BlockPos current = client.player.getBlockPos();
            String coordsText = String.format("XYZ: %d / %d / %d", current.getX(), current.getY(), current.getZ());
            drawContext.drawTextWithShadow(client.textRenderer, Text.literal(coordsText), 10, 10, 0xFFFFFF);

            BlockPos targetPos = config.getTargetPos();
            if (targetPos != null) {
                double dx = (targetPos.getX() + 0.5) - client.player.getX();
                double dz = (targetPos.getZ() + 0.5) - client.player.getZ();
                double distance = Math.sqrt(current.getSquaredDistance(targetPos));

                double targetAngle = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
                double playerYaw = MathHelper.wrapDegrees(client.player.getYaw());
                double relAngle = MathHelper.wrapDegrees(targetAngle - playerYaw);
                String arrow = getDirectionArrow(relAngle);

                String targetText = String.format("%s Цель [%s]: %d м (X:%d Z:%d)",
                        arrow, config.targetName, (int) distance, targetPos.getX(), targetPos.getZ());
                drawContext.drawTextWithShadow(client.textRenderer, Text.literal(targetText), 10, 22, 0x55FF55);
            }
        });
    }

    private static String getDirectionArrow(double angle) {
        if (angle >= -22.5 && angle < 22.5) return "⬆";
        if (angle >= 22.5 && angle < 67.5) return "↗";
        if (angle >= 67.5 && angle < 112.5) return "➡";
        if (angle >= 112.5 && angle < 157.5) return "↘";
        if (angle >= -67.5 && angle < -22.5) return "↖";
        if (angle >= -112.5 && angle < -67.5) return "⬅";
        if (angle >= -157.5 && angle < -112.5) return "↙";
        return "⬇";
    }
}
