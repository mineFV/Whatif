package fr.mine.customnick;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Éditeur de HUD : glisser un HUD pour le déplacer, molette pour changer sa taille.
 * Une étiquette suit la souris et indique quel HUD est survolé.
 */
public class HudEditorScreen extends Screen {
    private static final int SCALE_STEP = 5;

    private final Screen parent;
    private final List<HudElement> elements = List.of(new MusicHudElement());

    private HudElement dragging = null;
    private double grabOffsetX;
    private double grabOffsetY;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("Éditeur de HUD"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        MusicHud.previewActive = true; // le vrai HUD ne se dessine pas en double sous l'aperçu

        int w = 90;
        this.addRenderableWidget(new GlassButton(this.width / 2 - w / 2, this.height - 28, w, 20,
            Component.literal("Terminé"), btn -> this.onClose(), () -> true));
    }

    @Override
    public boolean isPauseScreen() {
        return false; // le jeu (et la musique) continuent pendant l'édition
    }

    // ------------------------------------------------------------------ géométrie

    /** Rectangle du HUD à l'écran : {gauche, haut, largeur, hauteur}. */
    private float[] bounds(HudElement e) {
        float s = e.scalePercent() / 100f;
        float w = e.width() * s;
        float h = e.height() * s;
        float left = (this.width - w) * e.xPercent() / 100f;
        float top = (this.height - h) * e.yPercent() / 100f;
        return new float[]{left, top, w, h};
    }

    private boolean contains(HudElement e, double mx, double my) {
        float[] b = bounds(e);
        return mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3];
    }

    /** HUD sous la souris (le dernier dessiné, donc celui du dessus). */
    private HudElement elementAt(double mx, double my) {
        for (int i = elements.size() - 1; i >= 0; i--) {
            if (contains(elements.get(i), mx, my)) return elements.get(i);
        }
        return null;
    }

    /** Place le coin haut-gauche du HUD en (left, top), converti en % de l'espace libre. */
    private void moveTo(HudElement e, double left, double top, float w, float h) {
        float freeW = this.width - w;
        float freeH = this.height - h;
        e.setXPercent(freeW > 0 ? (float) (left / freeW * 100.0) : 0f);
        e.setYPercent(freeH > 0 ? (float) (top / freeH * 100.0) : 0f);
    }

    // ------------------------------------------------------------------ souris

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true; // bouton "Terminé"

        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            HudElement e = elementAt(event.x(), event.y());
            if (e != null) {
                float[] b = bounds(e);
                dragging = e;
                grabOffsetX = event.x() - b[0];
                grabOffsetY = event.y() - b[1];
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragging != null) {
            float[] b = bounds(dragging);
            moveTo(dragging, event.x() - grabOffsetX, event.y() - grabOffsetY, b[2], b[3]);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null) {
            dragging = null;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        HudElement e = dragging != null ? dragging : elementAt(mouseX, mouseY);
        if (e == null || scrollY == 0) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);

        // on agrandit / rétrécit autour du centre du HUD, pour qu'il ne "saute" pas
        float[] before = bounds(e);
        float centerX = before[0] + before[2] / 2f;
        float centerY = before[1] + before[3] / 2f;

        e.setScalePercent(e.scalePercent() + (scrollY > 0 ? SCALE_STEP : -SCALE_STEP));

        float s = e.scalePercent() / 100f;
        float w = e.width() * s;
        float h = e.height() * s;
        moveTo(e, centerX - w / 2f, centerY - h / 2f, w, h);
        return true;
    }

    // ------------------------------------------------------------------ rendu

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // sans monde chargé (ouvert depuis Mod Menu sur l'écran titre) : fond vanilla, sinon tout serait noir
        if (this.minecraft.level == null) super.extractBackground(graphics, mouseX, mouseY, partialTick);
        // léger voile sans flou : on voit le jeu derrière
        graphics.fill(0, 0, this.width, this.height, 0x30000000);
        // repères au centre de l'écran
        graphics.fill(this.width / 2, 0, this.width / 2 + 1, this.height, 0x22FFFFFF);
        graphics.fill(0, this.height / 2, this.width, this.height / 2 + 1, 0x22FFFFFF);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        HudElement hovered = dragging != null ? dragging : elementAt(mouseX, mouseY);

        // aperçus + contours
        for (HudElement e : elements) {
            e.drawPreview(graphics);
            float[] b = bounds(e);
            boolean active = e == hovered;
            Smooth.roundedOutline(graphics, b[0] - 2, b[1] - 2, b[2] + 4, b[3] + 4, 8, active ? 1f : 0.75f,
                active ? 0xFF000000 | Glass.ACCENT : 0x55FFFFFF);
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick); // bouton "Terminé"

        // aide en haut
        String help = "Glisser : déplacer   ·   Molette : taille   ·   Échap : terminer";
        int hw = this.font.width(help) + 20;
        Glass.glass(graphics, this.width / 2 - hw / 2, 8, hw, 18, 9, 0xB012161C, 0x40FFFFFF);
        graphics.text(this.font, help, this.width / 2 - this.font.width(help) / 2, 13, 0xFFE6E9EC, false);

        // étiquette du HUD survolé, qui suit la souris
        if (hovered != null) drawLabel(graphics, hovered, mouseX, mouseY, hovered == dragging);
    }

    private void drawLabel(GuiGraphicsExtractor graphics, HudElement e, int mouseX, int mouseY, boolean moving) {
        String name = e.name();
        // pendant un déplacement : position en X et en Y ; sinon : taille et état
        String detail = moving
            ? String.format("X %.1f %%  ·  Y %.1f %%", e.xPercent(), e.yPercent())
            : e.scalePercent() + " %" + (e.enabled() ? "" : " · désactivé");
        int w = this.font.width(name) + 8 + this.font.width(detail) + 16;
        int h = 18;

        int x = mouseX + 12;
        int y = mouseY + 12;
        if (x + w > this.width - 4) x = mouseX - 12 - w; // reste dans l'écran
        if (y + h > this.height - 4) y = mouseY - 12 - h;

        Glass.glass(graphics, x, y, w, h, 9, 0xD012161C, 0x50FFFFFF);
        graphics.text(this.font, name, x + 8, y + 5, 0xFFFFFFFF, false);
        graphics.text(this.font, detail, x + 8 + this.font.width(name) + 8, y + 5, 0xFF8A93A0, false);
    }

    // ------------------------------------------------------------------ fermeture

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        MusicHud.previewActive = false;
        NickConfig.save();
    }
}
