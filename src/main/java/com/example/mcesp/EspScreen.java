package com.example.mcesp;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EspScreen extends Screen {
    private EditBox searchBox;
    private final List<ModuleItem> modules = new ArrayList<>();

    public EspScreen() {
        super(Component.literal("Wurst Style Menu"));
    }

    @Override
    protected void init() {
        super.init();

        modules.clear();
        modules.add(new ModuleItem("ESP (Подсветка)", () -> EspConfig.espEnabled, () -> {
            EspConfig.espEnabled = !EspConfig.espEnabled;
            EspConfig.save();
        }));
        modules.add(new ModuleItem("Tracers (Линии)", () -> EspConfig.tracersEnabled, () -> {
            EspConfig.tracersEnabled = !EspConfig.tracersEnabled;
            EspConfig.save();
        }));
        modules.add(new ModuleItem("X-Ray (Руды)", () -> EspConfig.xrayEnabled, () -> {
            EspConfig.xrayEnabled = !EspConfig.xrayEnabled;
            EspConfig.save();
            EspRenderer.rebuildChunks();
        }));
        modules.add(new ModuleItem("AimBot (Наводка)", () -> EspConfig.aimBotEnabled, () -> {
            EspConfig.aimBotEnabled = !EspConfig.aimBotEnabled;
            EspConfig.save();
        }));

        int gridWidth = Math.min(this.width - 40, 420);
        int startX = (this.width - gridWidth) / 2;

        this.searchBox = new EditBox(this.font, startX + 55, 28, gridWidth - 55, 16, Component.literal("Search"));
        this.searchBox.setBordered(false);
        this.searchBox.setTextColor(0xFFFFFFFF);
        this.addRenderableWidget(this.searchBox);
        this.setInitialFocus(this.searchBox);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x55000000);

        int gridWidth = Math.min(this.width - 40, 420);
        int startX = (this.width - gridWidth) / 2;

        graphics.drawString(this.font, "Search:", startX, 30, 0xFFFFFFFF, true);
        graphics.fill(startX + 52, 42, startX + gridWidth, 43, 0x80FFFFFF);

        super.render(graphics, mouseX, mouseY, partialTick);

        String query = this.searchBox != null ? this.searchBox.getValue().toLowerCase(Locale.ROOT) : "";
        int cols = 3;
        int gap = 6;
        int cellW = (gridWidth - gap * (cols - 1)) / cols;
        int cellH = 22;
        int startY = 55;

        int index = 0;
        for (ModuleItem item : modules) {
            if (!query.isEmpty() && !item.name.toLowerCase(Locale.ROOT).contains(query)) continue;

            int col = index % cols;
            int row = index / cols;
            int x = startX + col * (cellW + gap);
            int y = startY + row * (cellH + gap);

            boolean active = item.isEnabled.getAsBoolean();
            boolean hovered = mouseX >= x && mouseX <= x + cellW && mouseY >= y && mouseY <= y + cellH;

            int bgColor;
            if (active) {
                bgColor = hovered ? 0xCC00CC00 : 0xAA00AA00;
            } else {
                bgColor = hovered ? 0xAA444444 : 0x88222222;
            }

            graphics.fill(x, y, x + cellW, y + cellH, bgColor);
            graphics.renderOutline(x, y, cellW, cellH, 0xFF000000);

            int arrowX = x + cellW - 14;
            graphics.fill(arrowX, y + 1, arrowX + 1, y + cellH - 1, 0x66000000);
            graphics.drawString(this.font, "v", arrowX + 4, y + 7, 0xFF00FF00, false);

            graphics.drawString(this.font, item.name, x + 6, y + 7, 0xFFFFFFFF, true);
            index++;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int gridWidth = Math.min(this.width - 40, 420);
            int startX = (this.width - gridWidth) / 2;
            String query = this.searchBox != null ? this.searchBox.getValue().toLowerCase(Locale.ROOT) : "";

            int cols = 3;
            int gap = 6;
            int cellW = (gridWidth - gap * (cols - 1)) / cols;
            int cellH = 22;
            int startY = 55;

            int index = 0;
            for (ModuleItem item : modules) {
                if (!query.isEmpty() && !item.name.toLowerCase(Locale.ROOT).contains(query)) continue;

                int col = index % cols;
                int row = index / cols;
                int x = startX + col * (cellW + gap);
                int y = startY + row * (cellH + gap);

                if (mouseX >= x && mouseX <= x + cellW && mouseY >= y && mouseY <= y + cellH) {
                    item.toggle.run();
                    return true;
                }
                index++;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record ModuleItem(String name, java.util.function.BooleanSupplier isEnabled, Runnable toggle) {}
}
