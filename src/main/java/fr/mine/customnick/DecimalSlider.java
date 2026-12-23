package fr.mine.customnick;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

/**
 * Slider arrondi pour une valeur décimale (affichée au dixième).
 * Souris : cliquer / glisser. Clavier : il suffit de survoler le slider (ou de cliquer dessus),
 * puis flèches gauche/bas = -pas, droite/haut = +pas ; avec Maj, pas x 10.
 */
public class DecimalSlider extends AbstractWidget implements ArrowAdjustable {
    private final String name;
    private final double min;
    private final double max;
    private final double step;
    private final String unit;
    private final DoubleSupplier getter;
    private final DoubleConsumer setter;

    public DecimalSlider(int x, int y, int w, int h, String name, double min, double max, double step, String unit,
                         DoubleSupplier getter, DoubleConsumer setter) {
        super(x, y, w, h, Component.literal(name));
        this.name = name;
        this.min = min;
        this.max = max;
        this.step = step;
        this.unit = unit;
        this.getter = getter;
        this.setter = setter;
    }

    private double value() {
        return Math.max(min, Math.min(max, getter.getAsDouble()));
    }

    /** Arrondit au pas (0,1 -> au dixième) et borne entre min et max. */
    private void set(double v) {
        double snapped = Math.round(v / step) * step;
        setter.accept(Math.max(min, Math.min(max, snapped)));
    }

    private void setFromMouse(double mouseX) {
        double t = (mouseX - (getX() + 3)) / (double) (getWidth() - 6);
        t = Math.max(0.0, Math.min(1.0, t));
        set(min + t * (max - min));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int x = getX();
        int y = getY();
        int w = getWidth();
        int h = getHeight();
        double r = (value() - min) / (max - min);

        Glass.fillRounded(graphics, x, y, w, h, 6, 0x26FFFFFF);

        int fillW = (int) Math.round(w * r);
        if (fillW > 0) Glass.fillRounded(graphics, x, y, Math.max(fillW, 8), h, 6, 0x90000000 | Glass.ACCENT);

        // contour bleu quand le slider répond aux flèches (survolé ou sélectionné)
        int border = (isFocused() || isHovered()) ? 0xDDA9D4FF : 0x3CFFFFFF;
        Glass.outlineRounded(graphics, x, y, w, h, 6, border);

        int kx = x + (int) Math.round((w - 6) * r);
        Glass.fillRounded(graphics, kx, y + 1, 6, h - 2, 3, 0xF2FFFFFF);

        Font font = Minecraft.getInstance().font;
        int ty = y + (h - font.lineHeight) / 2 + 1;
        graphics.text(font, name, x + 8, ty, 0xFFFFFFFF, true);
        String val = String.format("%.1f", value()) + unit;
        graphics.text(font, val, x + w - 8 - font.width(val), ty, 0xFFFFFFFF, true);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        setFromMouse(event.x());
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
        setFromMouse(event.x());
    }

    @Override
    public boolean adjustWithArrows(KeyEvent event) {
        int dir = ArrowAdjustable.direction(event);
        if (dir == 0) return false;
        set(value() + dir * step * ArrowAdjustable.multiplier(event));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return adjustWithArrows(event) || super.keyPressed(event);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
