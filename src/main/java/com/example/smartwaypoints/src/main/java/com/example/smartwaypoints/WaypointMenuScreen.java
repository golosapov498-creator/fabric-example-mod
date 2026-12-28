package com.example.smartwaypoints;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class WaypointMenuScreen extends Screen {
    protected WaypointMenuScreen() {
        super(Text.literal("Smart Waypoints — Настройки"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2 - 100;
        int startY = this.height / 2 - 40;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Сохранить точку «Дом» здесь"),
                button -> {
                    MinecraftClient client = MinecraftClient.getInstance();
                    if (client.player != null) {
                        SmartWaypointsMod.config.setTarget("Дом", client.player.getBlockPos());
                    }
                    this.close();
                })
                .dimensions(centerX, startY, 200, 20)
                .build()
        );

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Отображение HUD: " + (SmartWaypointsMod.config.hudEnabled ? "ВКЛ" : "ВЫКЛ")),
                button -> {
                    SmartWaypointsMod.config.hudEnabled = !SmartWaypointsMod.config.hudEnabled;
                    SmartWaypointsMod.config.save();
                    button.setMessage(Text.literal("Отображение HUD: " + (SmartWaypointsMod.config.hudEnabled ? "ВКЛ" : "ВЫКЛ")));
                })
                .dimensions(centerX, startY + 26, 200, 20)
                .build()
        );

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Сбросить активную цель"),
                button -> {
                    SmartWaypointsMod.config.setTarget("Нет цели", null);
                    this.close();
                })
                .dimensions(centerX, startY + 52, 200, 20)
                .build()
        );
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 65, 0xFFFFFF);
    }
}
