package com.example.mcesp;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class FclMenuScreen extends Screen {

    public FclMenuScreen() {
        super(Text.literal("MCESP FCL Меню"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 6;
        int btnWidth = 220;
        int btnHeight = 22;
        int gap = 26;

        this.addDrawableChild(ButtonWidget.builder(getEspText(), btn -> {
            ModConfig.espEnabled = !ModConfig.espEnabled;
            btn.setMessage(getEspText());
        }).dimensions(centerX - btnWidth / 2, startY, btnWidth, btnHeight).build());

        this.addDrawableChild(ButtonWidget.builder(getAimText(), btn -> {
            ModConfig.aimBotEnabled = !ModConfig.aimBotEnabled;
            btn.setMessage(getAimText());
        }).dimensions(centerX - btnWidth / 2, startY + gap, btnWidth, btnHeight).build());

        this.addDrawableChild(ButtonWidget.builder(getTriggerText(), btn -> {
            ModConfig.triggerBotEnabled = !ModConfig.triggerBotEnabled;
            btn.setMessage(getTriggerText());
        }).dimensions(centerX - btnWidth / 2, startY + gap * 2, btnWidth, btnHeight).build());

        this.addDrawableChild(ButtonWidget.builder(getTargetText(), btn -> {
            ModConfig.playersOnly = !ModConfig.playersOnly;
            btn.setMessage(getTargetText());
        }).dimensions(centerX - btnWidth / 2, startY + gap * 3, btnWidth, btnHeight).build());

        this.addDrawableChild(ButtonWidget.builder(getHudText(), btn -> {
            ModConfig.hudEnabled = !ModConfig.hudEnabled;
            btn.setMessage(getHudText());
        }).dimensions(centerX - btnWidth / 2, startY + gap * 4, btnWidth, btnHeight).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть меню"), btn -> this.close())
                .dimensions(centerX - btnWidth / 2, startY + gap * 5 + 8, btnWidth, btnHeight).build());
    }

    private Text getEspText() {
        return Text.literal("ESP (Подсветка): " + (ModConfig.espEnabled ? "§aВКЛ" : "§cВЫКЛ"));
    }

    private Text getAimText() {
        return Text.literal("AimBot (Наводка): " + (ModConfig.aimBotEnabled ? "§aВКЛ" : "§cВЫКЛ"));
    }

    private Text getTriggerText() {
        return Text.literal("TriggerBot (Авто-удар): " + (ModConfig.triggerBotEnabled ? "§aВКЛ" : "§cВЫКЛ"));
    }

    private Text getTargetText() {
        return Text.literal("Цели: " + (ModConfig.playersOnly ? "§bТолько игроки" : "§eВсе мобы и игроки"));
    }

    private Text getHudText() {
        return Text.literal("HUD (Список на экране): " + (ModConfig.hudEnabled ? "§aВКЛ" : "§cВЫКЛ"));
    }
}
