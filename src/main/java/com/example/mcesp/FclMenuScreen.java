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
        this.colWidth = Math.max(80, Math.min(125, (this.width - 40) / cols));
        this.gapX = 8;
        int totalWidth = cols * colWidth + (cols - 1) * gapX;
        this.startX = (this.width - totalWidth) / 2;
        this.startY = 24;

        int btnH = 19;
        int stepY = 21;

        // --- КОЛОНКА 1: БОЕВАЯ ---
        int c1X = startX;
        this.addDrawableChild(ButtonWidget.builder(getToggleText("KillAura", ModConfig.killAuraEnabled), button -> {
            ModConfig.killAuraEnabled = !ModConfig.killAuraEnabled;
            button.setMessage(getToggleText("KillAura", ModConfig.killAuraEnabled));
        }).dimensions(c1X, startY + 20, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("AimBot", ModConfig.aimBotEnabled), button -> {
            ModConfig.aimBotEnabled = !ModConfig.aimBotEnabled;
            button.setMessage(getToggleText("AimBot", ModConfig.aimBotEnabled));
        }).dimensions(c1X, startY + 20 + stepY, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("TriggerBot", ModConfig.triggerBotEnabled), button -> {
            ModConfig.triggerBotEnabled = !ModConfig.triggerBotEnabled;
            button.setMessage(getToggleText("TriggerBot", ModConfig.triggerBotEnabled));
        }).dimensions(c1X, startY + 20 + stepY * 2, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("AutoSprint", ModConfig.autoSprintEnabled), button -> {
            ModConfig.autoSprintEnabled = !ModConfig.autoSprintEnabled;
            button.setMessage(getToggleText("AutoSprint", ModConfig.autoSprintEnabled));
        }).dimensions(c1X, startY + 20 + stepY * 3, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("AutoTotem", ModConfig.autoTotemEnabled), button -> {
            ModConfig.autoTotemEnabled = !ModConfig.autoTotemEnabled;
            button.setMessage(getToggleText("AutoTotem", ModConfig.autoTotemEnabled));
        }).dimensions(c1X, startY + 20 + stepY * 4, colWidth, btnH).build());

        // --- КОЛОНКА 2: ВИЗУАЛ ---
        int c2X = startX + colWidth + gapX;
        this.addDrawableChild(ButtonWidget.builder(getToggleText("ESP", ModConfig.espEnabled), button -> {
            ModConfig.espEnabled = !ModConfig.espEnabled;
            button.setMessage(getToggleText("ESP", ModConfig.espEnabled));
        }).dimensions(c2X, startY + 20, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("Трассеры", ModConfig.tracersEnabled), button -> {
            ModConfig.tracersEnabled = !ModConfig.tracersEnabled;
            button.setMessage(getToggleText("Трассеры", ModConfig.tracersEnabled));
        }).dimensions(c2X, startY + 20 + stepY, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("Рентген", ModConfig.xrayEnabled), button -> {
            ModConfig.xrayEnabled = !ModConfig.xrayEnabled;
            button.setMessage(getToggleText("Рентген", ModConfig.xrayEnabled));
        }).dimensions(c2X, startY + 20 + stepY * 2, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("ChestESP", ModConfig.chestEspEnabled), button -> {
            ModConfig.chestEspEnabled = !ModConfig.chestEspEnabled;
            button.setMessage(getToggleText("ChestESP", ModConfig.chestEspEnabled));
        }).dimensions(c2X, startY + 20 + stepY * 3, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("FullBright", ModConfig.fullBrightEnabled), button -> {
            ModConfig.fullBrightEnabled = !ModConfig.fullBrightEnabled;
            button.setMessage(getToggleText("FullBright", ModConfig.fullBrightEnabled));
        }).dimensions(c2X, startY + 20 + stepY * 4, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("HUD", ModConfig.hudEnabled), button -> {
            ModConfig.hudEnabled = !ModConfig.hudEnabled;
            button.setMessage(getToggleText("HUD", ModConfig.hudEnabled));
        }).dimensions(c2X, startY + 20 + stepY * 5, colWidth, btnH).build());

        // --- КОЛОНКА 3: НАСТРОЙКИ И ДВИЖЕНИЕ ---
        int c3X = startX + (colWidth + gapX) * 2;
        this.addDrawableChild(ButtonWidget.builder(getTargetModeText(), button -> {
            ModConfig.targetMode = (ModConfig.targetMode + 1) % 4;
            button.setMessage(getTargetModeText());
        }).dimensions(c3X, startY + 20, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getAimRangeText(), button -> {
            if (ModConfig.aimRange == 4.5) ModConfig.aimRange = 5.5;
            else if (ModConfig.aimRange == 5.5) ModConfig.aimRange = 7.0;
            else ModConfig.aimRange = 4.5;
            button.setMessage(getAimRangeText());
        }).dimensions(c3X, startY + 20 + stepY, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getEspRangeText(), button -> {
            if (ModConfig.espRange == 30.0) ModConfig.espRange = 60.0;
            else if (ModConfig.espRange == 60.0) ModConfig.espRange = 120.0;
            else ModConfig.espRange = 30.0;
            button.setMessage(getEspRangeText());
        }).dimensions(c3X, startY + 20 + stepY * 2, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("NoFall", ModConfig.noFallEnabled), button -> {
            ModConfig.noFallEnabled = !ModConfig.noFallEnabled;
            button.setMessage(getToggleText("NoFall", ModConfig.noFallEnabled));
        }).dimensions(c3X, startY + 20 + stepY * 3, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("Полет", ModConfig.flightEnabled), button -> {
            ModConfig.flightEnabled = !ModConfig.flightEnabled;
            button.setMessage(getToggleText("Полет", ModConfig.flightEnabled));
        }).dimensions(c3X, startY + 20 + stepY * 4, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("Скорость", ModConfig.speedEnabled), button -> {
            ModConfig.speedEnabled = !ModConfig.speedEnabled;
            button.setMessage(getToggleText("Скорость", ModConfig.speedEnabled));
        }).dimensions(c3X, startY + 20 + stepY * 5, colWidth, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(getToggleText("SafeWalk", ModConfig.safeWalkEnabled), button -> {
            ModConfig.safeWalkEnabled = !ModConfig.safeWalkEnabled;
            button.setMessage(getToggleText("SafeWalk", ModConfig.safeWalkEnabled));
        }).dimensions(c3X, startY + 20 + stepY * 6, colWidth, btnH).build());

        // Кнопка закрытия строго под панелями
        int panelHeight = 20 + 21 * 7 + 3;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> this.close())
                .dimensions(this.width / 2 - 60, startY + panelHeight + 8, 120, 19).build());
    }

    @Override
    public void close() {
        ModConfig.save();
        super.close();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xA607090F);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§d§lGemini§b§lCheat §8| §71.21.11"), this.width / 2, 8, 0xFFFFFF);

        String[] titles = {"Бой", "Визуал", "Разное"};
        int panelHeight = 20 + 21 * 7 + 3;

        for (int i = 0; i < 3; i++) {
            int x = startX + i * (colWidth + gapX);
            context.fill(x - 2, startY, x + colWidth + 2, startY + panelHeight, 0xF00D1018);
            context.fill(x - 2, startY, x + colWidth + 2, startY + 17, 0xFF141926);
            context.fill(x - 2, startY + 16, x + colWidth + 2, startY + 17, 0xFF6E56CF);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§f§l" + titles[i]), x + colWidth / 2, startY + 4, 0xFFFFFF);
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
