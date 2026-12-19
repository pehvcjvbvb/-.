package com.example.mcesp;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class EspScreen extends Screen
{
    private static final Minecraft MC = Minecraft.getInstance();
    private static final int COLUMNS = 3;
    private static final int BTN_H = 34;
    private static final int SLIDER_H = 26;
    private static final int GAP_X = 10;
    private static final int GAP_Y = 8;

    private EditBox searchBox;
    private final List<Module> modules = new ArrayList<>();

    private double scrollOffset = 0;
    private double maxScroll = 0;

    private Module draggingSlider = null;
    private int draggingSliderIndex = -1;
    private boolean draggingScrollbar = false;
    private double scrollDragStartY = 0;
    private double scrollDragStartOffset = 0;

    private int gridStartX = 0;
    private int btnW = 210;
    private int gridTop = 0;
    private int gridBottom = 0;

    private String status = "[ESP] Ready";

    private record Slot(Module module, int x, int y, int w, int h) {}
    private final List<Slot> visibleSlots = new ArrayList<>();
    private int scrollbarX, scrollbarY, scrollbarW = 14, scrollbarH;

    public EspScreen()
    {
        super(Component.literal("ESP"));
        initModules();
    }

    private void initModules()
    {
        modules.clear();

        modules.add(new Module("ESP",
                () -> EspConfig.espEnabled,
                v -> EspConfig.espEnabled = v)
                .slider("Range", 16f, 256f,
                        () -> EspConfig.espRange,
                        v -> EspConfig.espRange = v));

        modules.add(new Module("Tracers",
                () -> EspConfig.tracersEnabled,
                v -> EspConfig.tracersEnabled = v)
                .slider("Range", 16f, 512f,
                        () -> EspConfig.tracerRange,
                        v -> EspConfig.tracerRange = v));

        modules.add(new Module("X-Ray",
                () -> EspConfig.xrayEnabled,
                v -> EspConfig.xrayEnabled = v));
    }

    @Override
    protected void init()
    {
        super.init();

        searchBox = new EditBox(this.font, 0, 0, 240, 18, Component.literal("Search"));
        searchBox.setMaxLength(64);
        searchBox.setBordered(true);
        searchBox.setX((this.width - 240) / 2);
        searchBox.setY(86);
        this.addRenderableWidget(searchBox);

        btnW = Math.min(220, (this.width - 140) / COLUMNS - GAP_X);
        int totalW = COLUMNS * btnW + (COLUMNS - 1) * GAP_X;
        gridStartX = (this.width - totalW) / 2;

        gridTop = 118;
        gridBottom = this.height - 34;

        scrollbarX = this.width - 46;
        scrollbarY = gridTop;
        scrollbarH = Math.max(60, gridBottom - gridTop);

        scrollOffset = 0;
    }

    // Чтобы на PojavLauncher клавиатура не выскакивала сразу при открытии меню
    @Override
    protected void setInitialFocus(Component component)
    {
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick)
    {
        this.renderBackground(gg, mouseX, mouseY, partialTick);
        gg.fillGradient(0, 0, this.width, this.height, 0x44203060, 0x66506090);

        // Шапка
        gg.fill(4, 4, 86, 28, 0xFFD35400);
        gg.drawString(this.font, "ESP", 18, 12, 0xFF000000, false);
        gg.drawString(this.font, "v1.0 MC1.20.1", 92, 12, 0xFFFFFFFF, true);

        // Активные модули слева
        int ay = 34;
        for (Module m : modules)
        {
            if (m.isEnabled())
            {
                gg.drawString(this.font, m.name, 6, ay, 0xFFFFFFFF, true);
                ay += 10;
            }
        }

        // Подпись поиска
        String searchLabel = "Search:";
        int slw = this.font.width(searchLabel);
        gg.drawString(this.font, searchLabel, (this.width - slw) / 2, 74, 0xFFFFFFFF, true);

        drawGrid(gg, mouseX, mouseY);
        drawScrollbar(gg);

        super.render(gg, mouseX, mouseY, partialTick);

        // Статус внизу
        String[] parts = status.split(" ", 2);
        int sx = 4;
        int sy = this.height - 14;
        if (parts.length == 2)
        {
            gg.drawString(this.font, parts[0], sx, sy, 0xFFFFAA00, true);
            sx += this.font.width(parts[0]) + 4;
            gg.drawString(this.font, parts[1], sx, sy, 0xFFFFFFFF, true);
        }
        else
        {
            gg.drawString(this.font, status, sx, sy, 0xFFFFFFFF, true);
        }
    }

    private void drawGrid(GuiGraphics gg, int mouseX, int mouseY)
    {
        visibleSlots.clear();

        String query = searchBox != null ? searchBox.getValue().toLowerCase(Locale.ROOT) : "";
        List<Module> filtered = new ArrayList<>();
        for (Module m : modules)
            if (query.isEmpty() || m.name.toLowerCase(Locale.ROOT).contains(query))
                filtered.add(m);

        int totalHeight = 0;
        for (int i = 0; i < filtered.size(); i += COLUMNS)
        {
            int rowMax = BTN_H;
            for (int c = 0; c < COLUMNS && i + c < filtered.size(); c++)
            {
                Module m = filtered.get(i + c);
                if (m.expanded) rowMax = Math.max(rowMax, BTN_H + expandHeight(m));
            }
            totalHeight += rowMax + GAP_Y;
        }

        int visibleHeight = gridBottom - gridTop;
        maxScroll = Math.max(0, totalHeight - visibleHeight);
        if (scrollOffset > maxScroll) scrollOffset = maxScroll;
        if (scrollOffset < 0) scrollOffset = 0;

        int y = gridTop - (int) scrollOffset;
        for (int i = 0; i < filtered.size(); i += COLUMNS)
        {
            int rowMax = BTN_H;
            for (int c = 0; c < COLUMNS && i + c < filtered.size(); c++)
            {
                Module m = filtered.get(i + c);
                if (m.expanded) rowMax = Math.max(rowMax, BTN_H + expandHeight(m));
            }

            for (int c = 0; c < COLUMNS && i + c < filtered.size(); c++)
            {
                Module m = filtered.get(i + c);
                int x = gridStartX + c * (btnW + GAP_X);
                if (y + rowMax >= gridTop && y <= gridBottom)
                {
                    drawModule(gg, m, x, y, btnW, mouseX, mouseY);
                    visibleSlots.add(new Slot(m, x, y, btnW, rowMax));
                }
            }
            y += rowMax + GAP_Y;
        }
    }

    private static int expandHeight(Module m)
    {
        if (m.sliders.isEmpty()) return 0;
        return 8 + m.sliders.size() * SLIDER_H;
    }

    private void drawModule(GuiGraphics gg, Module m, int x, int y, int w, int mouseX, int mouseY)
    {
        boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + BTN_H;

        int bg = m.isEnabled() ? 0xCC3DDC3D : (hover ? 0xAA666677 : 0x88484858);
        int border = 0xFF1E1E28;

        gg.fill(x, y, x + w, y + BTN_H, bg);
        gg.renderOutline(x, y, w, BTN_H, border);

        int arrowX = x + w - 22;
        gg.fill(arrowX, y + 1, arrowX + 1, y + BTN_H - 1, border);

        int textColor = m.isEnabled() ? 0xFFFFFFFF : 0xFFE8E8F0;
        gg.drawString(this.font, m.name, x + 8, y + (BTN_H - 8) / 2, textColor, true);

        String arrow = m.expanded ? "▲" : "▼";
        int aw = this.font.width(arrow);
        int arrowColor = m.isEnabled() ? 0xFF00AA00 : 0xFF3DDC3D;
        gg.drawString(this.font, arrow, arrowX + (22 - aw) / 2, y + (BTN_H - 8) / 2, arrowColor, true);

        if (m.expanded && !m.sliders.isEmpty())
        {
            int ey = y + BTN_H;
            int totalH = expandHeight(m);
            gg.fill(x, ey, x + w, ey + totalH, 0xAA20202A);
            gg.renderOutline(x, ey, w, totalH, border);

            for (int i = 0; i < m.sliders.size(); i++)
            {
                Slider s = m.sliders.get(i);
                int sy = ey + 8 + i * SLIDER_H;

                float val = s.get.get();
                String label = s.name + ": " + formatVal(val);
                gg.drawString(this.font, label, x + 8, sy, 0xFFDDDDDD, false);

                int trackX = x + 8;
                int trackW = w - 16;
                int trackY = sy + 16;
                gg.fill(trackX, trackY, trackX + trackW, trackY + 4, 0xFF101018);
                float frac = (val - s.min) / (s.max - s.min);
                int fillW = (int) (trackW * frac);
                gg.fill(trackX, trackY, trackX + fillW, trackY + 4, 0xFF3DDC3D);
                int handleX = trackX + fillW - 2;
                gg.fill(handleX, trackY - 2, handleX + 4, trackY + 6, 0xFFFFFFFF);
            }
        }
    }

    private static String formatVal(float v)
    {
        if (Math.abs(v - Math.round(v)) < 0.05f) return String.valueOf(Math.round(v));
        return String.format(Locale.ROOT, "%.1f", v);
    }

    private void drawScrollbar(GuiGraphics gg)
    {
        if (maxScroll <= 0) return;

        gg.fill(scrollbarX, scrollbarY, scrollbarX + scrollbarW, scrollbarY + scrollbarH, 0x66101018);
        gg.renderOutline(scrollbarX, scrollbarY, scrollbarW, scrollbarH, 0xFF1E1E28);

        int thumbH = Math.max(28, (int) ((double) scrollbarH * (scrollbarH / (scrollbarH + maxScroll))));
        int thumbY = scrollbarY + (int) ((double) (scrollbarH - thumbH) * (scrollOffset / maxScroll));

        gg.fill(scrollbarX + 2, thumbY + 2, scrollbarX + scrollbarW - 2, thumbY + thumbH - 2, 0xAA3A3A48);
        int cx = scrollbarX + scrollbarW / 2;
        for (int i = -1; i <= 1; i++)
            gg.fill(cx - 3, thumbY + thumbH / 2 + i * 4 - 1, cx + 3, thumbY + thumbH / 2 + i * 4, 0xFF202028);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button)
    {
        if (maxScroll > 0 && mx >= scrollbarX && mx < scrollbarX + scrollbarW
                && my >= scrollbarY && my < scrollbarY + scrollbarH)
        {
            draggingScrollbar = true;
            scrollDragStartY = my;
            scrollDragStartOffset = scrollOffset;
            return true;
        }

        for (Slot s : visibleSlots)
        {
            Module m = s.module;

            if (m.expanded && !m.sliders.isEmpty())
            {
                int ey = s.y + BTN_H;
                for (int i = 0; i < m.sliders.size(); i++)
                {
                    int sy = ey + 8 + i * SLIDER_H;
                    if (mx >= s.x && mx < s.x + s.w && my >= sy && my < sy + SLIDER_H)
                    {
                        Slider sl = m.sliders.get(i);
                        int trackX = s.x + 8;
                        int trackW = s.w - 16;
                        float frac = (float) Math.max(0, Math.min(1, (mx - trackX) / (double) trackW));
                        float val = sl.min + (sl.max - sl.min) * frac;
                        sl.set.accept(val);
                        EspConfig.save();
                        draggingSlider = m;
                        draggingSliderIndex = i;
                        return true;
                    }
                }
            }

            if (mx >= s.x && mx < s.x + s.w && my >= s.y && my < s.y + BTN_H)
            {
                int arrowX = s.x + s.w - 22;
                if (mx >= arrowX)
                {
                    if (!m.sliders.isEmpty())
                    {
                        m.expanded = !m.expanded;
                        if (m.expanded) status = "[ESP] " + m.name + " settings";
                    }
                }
                else
                {
                    boolean newVal = !m.isEnabled();
                    m.setEnabled(newVal);
                    EspConfig.save();
                    status = "[ESP] " + m.name + (newVal ? " ON" : " OFF");
                    if (m.name.equals("X-Ray"))
                        EspRenderer.rebuildChunks();
                }
                return true;
            }
        }

        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy)
    {
        if (draggingSlider != null && draggingSliderIndex >= 0)
        {
            for (Slot s : visibleSlots)
            {
                if (s.module == draggingSlider)
                {
                    Slider sl = draggingSlider.sliders.get(draggingSliderIndex);
                    int trackX = s.x + 8;
                    int trackW = s.w - 16;
                    float frac = (float) Math.max(0, Math.min(1, (mx - trackX) / (double) trackW));
                    float val = sl.min + (sl.max - sl.min) * frac;
                    sl.set.accept(val);
                    return true;
                }
            }
        }

        if (draggingScrollbar && maxScroll > 0)
        {
            double deltaY = my - scrollDragStartY;
            double scale = maxScroll / Math.max(1, scrollbarH - 28);
            scrollOffset = Math.max(0, Math.min(maxScroll, scrollDragStartOffset + deltaY * scale));
            return true;
        }

        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button)
    {
        draggingSlider = null;
        draggingSliderIndex = -1;
        draggingScrollbar = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta)
    {
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - delta * 24));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE)
        {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private static class Module
    {
        final String name;
        final Supplier<Boolean> getter;
        final Consumer<Boolean> setter;
        boolean expanded = false;
        final List<Slider> sliders = new ArrayList<>();

        Module(String name, Supplier<Boolean> getter, Consumer<Boolean> setter)
        {
            this.name = name;
            this.getter = getter;
            this.setter = setter;
        }

        Module slider(String sname, float min, float max, Supplier<Float> get, Consumer<Float> set)
        {
            sliders.add(new Slider(sname, min, max, get, set));
            return this;
        }

        boolean isEnabled() { return getter.get(); }
        void setEnabled(boolean v) { setter.accept(v); }
    }

    private static class Slider
    {
        final String name;
        final float min, max;
        final Supplier<Float> get;
        final Consumer<Float> set;

        Slider(String name, float min, float max, Supplier<Float> get, Consumer<Float> set)
        {
            this.name = name;
            this.min = min;
            this.max = max;
            this.get = get;
            this.set = set;
        }
    }
}
