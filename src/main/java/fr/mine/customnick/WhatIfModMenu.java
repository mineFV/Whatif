package fr.mine.customnick;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/**
 * Intégration Mod Menu : le bouton "Configurer" de WhatIf dans la liste des mods
 * ouvre le menu principal (le même que /whatif). Fermer le menu ramène à Mod Menu.
 *
 * Cette classe n'est chargée que par Mod Menu (entrypoint "modmenu") :
 * sans Mod Menu installé, elle n'est jamais utilisée.
 */
public class WhatIfModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return QolScreen::new;
    }
}
