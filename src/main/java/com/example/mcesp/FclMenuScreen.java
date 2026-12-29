package com.example.mcesp;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class FclMenuScreen extends Screen {

    private int colWidth;
    private int startX;
    private int startY;
    private int gapX;

    public FclMenuScreen() {
        super(Text.literal("GeminiCheat"));
    }

    @Override
    protected void init() {
        int cols = 3;
        this.colWidth = Math.min(125, (this.width - 40) / cols);
        this.gapX = 8;
        int totalWidth = cols * colWidth + (cols - 1) * gapX;
        this.startX = (this.width - totalWidth) / 2;
        this.startY = 44;

        int btnH = 20;
        int stepY = 23;

        // --- КОЛОНКА 1: COMBAT ---
        int c1X = startX;
        this.addDrawableChild(ButtonWidget.builder(getToggleText("AimBot", ModConfig.aimBotEnabled), btn -> {
            ModConfig.aimBotEnabled = !ModConfig.aimBotEnabled;
            btn.setMessage(getToggleText("AimBot", ModConfig.aimBotEnabled));
        }).dimensions(c1X, startY + 22, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("TriggerBot", ModConfig.triggerBotEnabled), btn -> {
            ModConfig.triggerBotEnabled = !ModConfig.triggerBotEnabled;
            btn.setMessage(getToggleText("TriggerBot", ModConfig.triggerBotEnabled));
        }).dimensions(c1X, startY + 22 + stepY, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("AutoSprint", ModConfig.autoSprintEnabled), btn -> {
            ModConfig.autoSprintEnabled = !ModConfig.autoSprintEnabled;
            btn.setMessage(getToggleText("AutoSprint", ModConfig.autoSprintEnabled));
        }).dimensions(c1X, startY + 22 + stepY * 2, colWidth, btnH).build());

        // --- КОЛОНКА 2: VISUAL ---
        int c2X = startX + colWidth + gapX;
        this.addDrawableChild(ButtonWidget.builder(getToggleText("ESP", ModConfig.espEnabled), btn -> {
            ModConfig.espEnabled = !ModConfig.espEnabled;
            btn.setMessage(getToggleText("ESP", ModConfig.espEnabled));
        }).dimensions(c2X, startY + 22, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("FullBright", ModConfig.fullBrightEnabled), btn -> {
            ModConfig.fullBrightEnabled = !ModConfig.fullBrightEnabled;
            btn.setMessage(getToggleText("FullBright", ModConfig.fullBrightEnabled));
        }).dimensions(c2X, startY + 22 + stepY, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("HUD", ModConfig.hudEnabled), btn -> {
            ModConfig.hudEnabled = !ModConfig.hudEnabled;
            btn.setMessage(getToggleText("HUD", ModConfig.hudEnabled));
        }).dimensions(c2X, startY + 22 + stepY * 2, colWidth, btnH).build());

        // --- КОЛОНКА 3: SETTINGS ---
        int c3X = startX + (colWidth + gapX) * 2;
        this.addDrawableChild(ButtonWidget.builder(getPlayersText(), btn -> {
            ModConfig.playersOnly = !ModConfig.playersOnly;
            btn.setMessage(getPlayersText());
        }).dimensions(c3X, startY + 22, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getAimRangeText(), btn -> {
            if (ModConfig.aimRange == 4.5) ModConfig.aimRange = 5.5;
            else if (ModConfig.aimRange == 5.5) ModConfig.aimRange = 7.0;
            else ModConfig.aimRange = 4.5;
            btn.setMessage(getAimRangeText());
        }).dimensions(c3X, startY + 22 + stepY, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getEspRangeText(), btn -> {
            if (ModConfig.espRange == 30.0) ModConfig.espRange = 60.0;
            else if (ModConfig.espRange == 60.0) ModConfig.espRange = 120.0;
            else ModConfig.espRange = 30.0;
            btn.setMessage(getEspRangeText());
        }).dimensions(c3X, startY + 22 + stepY * 2, colWidth, btnH).build());

        // Кнопка закрытия снизу
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), btn -> this.close())
                .dimensions(this.width / 2 - 60, startY + 22 + stepY * 3 + 12, 120, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Глубокий тёмный фон экрана
        context.fill(0, 0, this.width, this.height, 0xA607090F);

        // Заголовок GeminiCheat сверху по центру
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§d§lGemini§b§lCheat §8| §71.21.11"), this.width / 2, 18, 0xFFFFFFFF);

        String[] titles = {"Combat", "Visual", "Settings"};
        int panelHeight = 22 + 23 * 3 + 4;

        for (int i = 0; i < 3; i++) {
            int x = startX + i * (colWidth + gapX);
            // Угольно-тёмная карточка колонки
            context.fill(x - 2, startY, x + colWidth + 2, startY + panelHeight, 0xF00D1018);
            // Тёмная шапка с тонкой неоновой полоской снизу
            context.fill(x - 2, startY, x + colWidth + 2, startY + 19, 0xFF141926);
            context.fill(x - 2, startY + 18, x + colWidth + 2, startY + 19, 0xFF6E56CF);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§f§l" + titles[i]), x + colWidth / 2, startY + 5, 0xFFFFFFFF);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private Text getToggleText(String name, boolean state) {
        return Text.literal((state ? "§d• §f" : "§8• §7") + name);
    }

    private Text getPlayersText() {
        return Text.literal(ModConfig.playersOnly ? "§bPlayers Only" : "§eAll Entities");
    }

    private Text getAimRangeText() {
        return Text.literal("Aim: §f" + ModConfig.aimRange + "m");
    }

    private Text getEspRangeText() {
        return Text.literal("ESP: §f" + (int) ModConfig.espRange + "m");
    }
}
