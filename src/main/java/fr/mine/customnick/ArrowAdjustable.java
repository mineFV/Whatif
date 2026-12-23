package fr.mine.customnick;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

/**
 * Widget réglable avec les flèches du clavier (sliders).
 * Il suffit de survoler le widget : pas besoin de cliquer dessus.
 * Flèche gauche/bas = -1 pas, droite/haut = +1 pas, Maj = pas x 10.
 * Chaque slider choisit son pas (1 pour les entiers, 0,1 pour les décimaux...).
 */
public interface ArrowAdjustable {
    /** Applique une flèche ; renvoie true si la touche a été utilisée. */
    boolean adjustWithArrows(KeyEvent event);

    /** Fourni par AbstractWidget. */
    boolean isHovered();

    /** -1, +1, ou 0 si ce n'est pas une flèche. */
    static int direction(KeyEvent event) {
        if (event.isLeft() || event.isDown()) return -1;
        if (event.isRight() || event.isUp()) return 1;
        return 0;
    }

    /** x10 si Maj est enfoncée. */
    static int multiplier(KeyEvent event) {
        return event.hasShiftDown() ? 10 : 1;
    }

    /**
     * À appeler depuis le keyPressed d'un écran : les flèches pilotent le slider survolé.
     * Sauf si un champ de texte est en cours d'édition (les flèches y déplacent le curseur).
     */
    static boolean handleHovered(Screen screen, KeyEvent event) {
        if (direction(event) == 0) return false;
        if (screen.getFocused() instanceof EditBox box && box.isFocused()) return false;
        for (GuiEventListener child : screen.children()) {
            if (child instanceof ArrowAdjustable adjustable && adjustable.isHovered()) {
                return adjustable.adjustWithArrows(event);
            }
        }
        return false;
    }
}
