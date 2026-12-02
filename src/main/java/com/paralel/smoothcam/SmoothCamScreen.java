package com.paralel.smoothcam;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SmoothCamScreen extends Screen {
    private final Screen parent;

    public SmoothCamScreen(Screen parent) {
        super(Component.literal("Hassasiyet & Titreme Onleyici Ayarlari"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 55;

        this.addRenderableWidget(Button.builder(
                getToggleText(),
                button -> {
                    ModConfig.antiJitterEnabled = !ModConfig.antiJitterEnabled;
                    button.setMessage(getToggleText());
                    ModConfig.save();
                }
        ).bounds(centerX - 110, startY, 220, 20).build());

        this.addRenderableWidget(new AbstractSliderButton(
                centerX - 110, startY + 28, 220, 20,
                Component.literal("Titreme Filtresi: %" + (int) (ModConfig.smoothingStrength * 100)),
                (ModConfig.smoothingStrength - 0.05) / 0.85
        ) {
            @Override
            protected void updateMessage() {
                int percent = (int) Math.round(ModConfig.smoothingStrength * 100);
                this.setMessage(Component.literal("Titreme Filtresi: %" + percent));
            }

            @Override
            protected void applyValue() {
                ModConfig.smoothingStrength = 0.05 + (this.value * 0.85);
                ModConfig.save();
            }
        });

        this.addRenderableWidget(new AbstractSliderButton(
                centerX - 110, startY + 56, 220, 20,
                Component.literal(String.format("Ozel Hassasiyet: %.2fx", ModConfig.customSensitivity)),
                (ModConfig.customSensitivity - 0.1) / 2.9
        ) {
            @Override
            protected void updateMessage() {
                this.setMessage(Component.literal(String.format("Ozel Hassasiyet: %.2fx", ModConfig.customSensitivity)));
            }

            @Override
            protected void applyValue() {
                ModConfig.customSensitivity = 0.1 + (this.value * 2.9);
                ModConfig.save();
            }
        });

        this.addRenderableWidget(Button.builder(
                Component.literal("Tamam"),
                button -> this.onClose()
        ).bounds(centerX - 110, startY + 92, 220, 20).build());
    }

    private Component getToggleText() {
        return Component.literal("Ekran Titremesi Onleme: " + (ModConfig.antiJitterEnabled ? "§aACIK" : "§cKAPALI"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 80, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        ModConfig.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
