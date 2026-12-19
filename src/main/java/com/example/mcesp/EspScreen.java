package com.example.mcesp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EspScreen extends Screen {

    public EspScreen() {
        super(Component.literal("Example ESP Menu"));
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int startY = this.height / 2 - 45;
        int btnWidth = 200;
        int btnHeight = 24;
        int gap = 30;

        // Кнопка 1: ESP (Подсветка мобов)
        this.addRenderableWidget(Button.builder(getEspText(), btn -> {
            EspConfig.espEnabled = !EspConfig.espEnabled;
            EspConfig.save();
            btn.setMessage(getEspText());
        }).bounds(centerX - btnWidth / 2, startY, btnWidth, btnHeight).build());

        // Кнопка 2: Tracers (Линии к мобам)
        this.addRenderableWidget(Button.builder(getTracersText(), btn -> {
            EspConfig.tracersEnabled = !EspConfig.tracersEnabled;
            EspConfig.save();
            btn.setMessage(getTracersText());
        }).bounds(centerX - btnWidth / 2, startY + gap, btnWidth, btnHeight).build());

        // Кнопка 3: X-Ray
        this.addRenderableWidget(Button.builder(getXrayText(), btn -> {
            EspConfig.xrayEnabled = !EspConfig.xrayEnabled;
            EspConfig.save();
            EspRenderer.rebuildChunks();
            btn.setMessage(getXrayText());
        }).bounds(centerX - btnWidth / 2, startY + gap * 2, btnWidth, btnHeight).build());

        // Кнопка 4: Закрыть меню
        this.addRenderableWidget(Button.builder(Component.literal("§7Закрыть"), btn -> {
            this.onClose();
        }).bounds(centerX - btnWidth / 2, startY + gap * 3 + 10, btnWidth, btnHeight).build());
    }

    private Component getEspText() {
        return Component.literal("ESP (Подсветка): " + (EspConfig.espEnabled ? "§aВКЛ" : "§cВЫКЛ"));
    }

    private Component getTracersText() {
        return Component.literal("Tracers (Линии): " + (EspConfig.tracersEnabled ? "§aВКЛ" : "§cВЫКЛ"));
    }

    private Component getXrayText() {
        return Component.literal("X-Ray (Руды/Сундуки): " + (EspConfig.xrayEnabled ? "§aВКЛ" : "§cВЫКЛ"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, "§b§lExample ESP — Настройки", this.width / 2, this.height / 2 - 75, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
