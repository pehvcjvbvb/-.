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
        this.startY = 24;

        int btnH = 19;
        int stepY = 21;

        // --- КОЛОНКА 1: БОЕВАЯ ---
        int c1X = startX;
        this.addDrawableChild(ButtonWidget.builder(getToggleText("KillAura", ModConfig.killAuraEnabled), btn -> {
            ModConfig.killAuraEnabled = !ModConfig.killAuraEnabled;
            btn.setMessage(getToggleText("KillAura", ModConfig.killAuraEnabled));
        }).dimensions(c1X, startY + 20, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("AimBot", ModConfig.aimBotEnabled), btn -> {
            ModConfig.aimBotEnabled = !ModConfig.aimBotEnabled;
            btn.setMessage(getToggleText("AimBot", ModConfig.aimBotEnabled));
        }).dimensions(c1X, startY + 20 + stepY, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("TriggerBot", ModConfig.triggerBotEnabled), btn -> {
            ModConfig.triggerBotEnabled = !ModConfig.triggerBotEnabled;
            btn.setMessage(getToggleText("TriggerBot", ModConfig.triggerBotEnabled));
        }).dimensions(c1X, startY + 20 + stepY * 2, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("AutoSprint", ModConfig.autoSprintEnabled), btn -> {
            ModConfig.autoSprintEnabled = !ModConfig.autoSprintEnabled;
            btn.setMessage(getToggleText("AutoSprint", ModConfig.autoSprintEnabled));
        }).dimensions(c1X, startY + 20 + stepY * 3, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("AutoTotem", ModConfig.autoTotemEnabled), btn -> {
            ModConfig.autoTotemEnabled = !ModConfig.autoTotemEnabled;
            btn.setMessage(getToggleText("AutoTotem", ModConfig.autoTotemEnabled));
        }).dimensions(c1X, startY + 20 + stepY * 4, colWidth, btnH).build());

        // --- КОЛОНКА 2: ВИЗУАЛ ---
        int c2X = startX + colWidth + gapX;
        this.addDrawableChild(ButtonWidget.builder(getToggleText("ESP", ModConfig.espEnabled), btn -> {
            ModConfig.espEnabled = !ModConfig.espEnabled;
            btn.setMessage(getToggleText("ESP", ModConfig.espEnabled));
        }).dimensions(c2X, startY + 20, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("Tracers", ModConfig.tracersEnabled), btn -> {
            ModConfig.tracersEnabled = !ModConfig.tracersEnabled;
            btn.setMessage(getToggleText("Tracers", ModConfig.tracersEnabled));
        }).dimensions(c2X, startY + 20 + stepY, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("X-Ray", ModConfig.xrayEnabled), btn -> {
            ModConfig.xrayEnabled = !ModConfig.xrayEnabled;
            btn.setMessage(getToggleText("X-Ray", ModConfig.xrayEnabled));
        }).dimensions(c2X, startY + 20 + stepY * 2, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("FullBright", ModConfig.fullBrightEnabled), btn -> {
            ModConfig.fullBrightEnabled = !ModConfig.fullBrightEnabled;
            btn.setMessage(getToggleText("FullBright", ModConfig.fullBrightEnabled));
        }).dimensions(c2X, startY + 20 + stepY * 3, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("HUD", ModConfig.hudEnabled), btn -> {
            ModConfig.hudEnabled = !ModConfig.hudEnabled;
            btn.setMessage(getToggleText("HUD", ModConfig.hudEnabled));
        }).dimensions(c2X, startY + 20 + stepY * 4, colWidth, btnH).build());

        // --- КОЛОНКА 3: НАСТРОЙКИ И ДВИЖЕНИЕ ---
        int c3X = startX + (colWidth + gapX) * 2;
        this.addDrawableChild(ButtonWidget.builder(getTargetModeText(), btn -> {
            ModConfig.targetMode = (ModConfig.targetMode + 1) % 4;
            btn.setMessage(getTargetModeText());
        }).dimensions(c3X, startY + 20, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getAimRangeText(), btn -> {
            if (ModConfig.aimRange == 4.5) ModConfig.aimRange = 5.5;
            else if (ModConfig.aimRange == 5.5) ModConfig.aimRange = 7.0;
            else ModConfig.aimRange = 4.5;
            btn.setMessage(getAimRangeText());
        }).dimensions(c3X, startY + 20 + stepY, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getEspRangeText(), btn -> {
            if (ModConfig.espRange == 30.0) ModConfig.espRange = 60.0;
            else if (ModConfig.espRange == 60.0) ModConfig.espRange = 120.0;
            else ModConfig.espRange = 30.0;
            btn.setMessage(getEspRangeText());
        }).dimensions(c3X, startY + 20 + stepY * 2, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("NoFall", ModConfig.noFallEnabled), btn -> {
            ModConfig.noFallEnabled = !ModConfig.noFallEnabled;
            btn.setMessage(getToggleText("NoFall", ModConfig.noFallEnabled));
        }).dimensions(c3X, startY + 20 + stepY * 3, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("Flight", ModConfig.flightEnabled), btn -> {
            ModConfig.flightEnabled = !ModConfig.flightEnabled;
            btn.setMessage(getToggleText("Flight", ModConfig.flightEnabled));
        }).dimensions(c3X, startY + 20 + stepY * 4, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("Speed", ModConfig.speedEnabled), btn -> {
            ModConfig.speedEnabled = !ModConfig.speedEnabled;
            btn.setMessage(getToggleText("Speed", ModConfig.speedEnabled));
        }).dimensions(c3X, startY + 20 + stepY * 5, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("SafeWalk", ModConfig.safeWalkEnabled), btn -> {
            ModConfig.safeWalkEnabled = !ModConfig.safeWalkEnabled;
            btn.setMessage(getToggleText("SafeWalk", ModConfig.safeWalkEnabled));
        }).dimensions(c3X, startY + 20 + stepY * 6, colWidth, btnH).build());

        // Кнопка закрытия
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), btn -> this.close())
            .dimensions(this.width / 2 - 60, startY + 20 + stepY * 7 + 6, 120, 19).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xA607090F);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§d§lGemini§b§lCheat §8| §71.21.11"), this.width / 2, 10, 0xFFFFFF);

        String[] headers = {"Бой", "Визуал", "Разное"};
        int panelHeight = 20 + 21 * 7 + 3;

        for (int i = 0; i < 3; i++) {
            int x = startX + i * (colWidth + gapX);
            context.fill(x - 2, startY, x + colWidth + 2, startY + panelHeight, 0xF00D1018);
            context.fill(x - 2, startY, x + colWidth + 2, startY + 17, 0xFF141926);
            context.fill(x - 2, startY + 16, x + colWidth + 2, startY + 17, 0xFF6E56CF);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§f§l" + headers[i]), x + colWidth / 2, startY + 4, 0xFFFFFF);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private Text getToggleText(String name, boolean state) {
        return Text.literal((state ? "§d● §f" : "§8○ §7") + name);
    }

    private Text getTargetModeText() {
        return switch (ModConfig.targetMode) {
            case 0 -> Text.literal("§bТолько игроки");
            case 1 -> Text.literal("§cВраждебные");
            case 2 -> Text.literal("§aМирные мобы");
            default -> Text.literal("§5Все сущности");
        };
    }

    private Text getAimRangeText() {
        return Text.literal("Цель: §f" + ModConfig.aimRange + "м");
    }

    private Text getEspRangeText() {
        return Text.literal("ESP: §f" + (int) ModConfig.espRange + "м");
    }
}
