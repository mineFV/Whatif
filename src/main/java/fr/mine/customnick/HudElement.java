package fr.mine.customnick;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Un élément de HUD déplaçable et redimensionnable dans l'éditeur de HUD.
 * Pour rendre un nouveau HUD éditable : implémenter cette interface et l'ajouter
 * à la liste de {@link HudEditorScreen}.
 *
 * Position : en % de l'espace libre de l'écran (0 = bord gauche/haut, 100 = bord droit/bas),
 * ce qui garde le HUD au même endroit quelle que soit la résolution.
 */
public interface HudElement {
    /** Nom affiché au survol, ex : "Lecteur musique". */
    String name();

    /** Taille à 100 %, en pixels d'interface. */
    int width();

    int height();

    float xPercent();

    void setXPercent(float value);

    float yPercent();

    void setYPercent(float value);

    int scalePercent();

    void setScalePercent(int value);

    /** Taille minimale et maximale autorisées (en %). */
    default int minScale() {
        return 50;
    }

    default int maxScale() {
        return 200;
    }

    /** Le HUD est-il activé ? (affiché quand même dans l'éditeur, pour pouvoir le placer). */
    default boolean enabled() {
        return true;
    }

    /** Dessine un aperçu du HUD à sa position actuelle. */
    void drawPreview(GuiGraphicsExtractor g);
}
