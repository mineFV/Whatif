# WhatIf — contexte pour Claude Code

Mod Fabric **côté client uniquement** pour Minecraft **26.3**, écrit en **Java 25**.
Commentaires, textes d'interface et messages de commit : **en français**.

## Compiler / lancer

```
./gradlew build        # jar dans build/libs/whatif-<version>.jar (pas le -sources)
./gradlew runClient    # client de test
```

Versions (gradle.properties) : Fabric Loader 0.20.1, Fabric API 0.170.0+26.3, Loom 1.20.2 (Gradle ≥ 9.9),
Mod Menu 21.0.3 (compileOnly). Version du mod : `mod_version` (versionnage sémantique).

## Fonctionnalités

- **Pseudo personnalisé** : remplace le vrai pseudo à l'affichage (mixin sur `Font`). Format maison
  (`NickFormat`) : codes `&`, `&#RRGGBB`, `&s#RRGGBB` (ombre), `<gradient:#..:#..>…</gradient>`.
  Éditeur simple à onglets (`NickScreen`) + mode avancé texte brut (`NickAdvancedScreen`).
- **Dark Screen** : voile noir sur l'écran de jeu (`DarkScreen`, mixin sur `Hud`).
- **HUD musique** : MPRIS via `playerctl` (Linux), `MusicTracker` (thread à part, 1 sondage/s),
  `AlbumArt` (pochette en texture + couleur moyenne), `MusicHud` (rendu), `MusicScreen` (réglages,
  liste noire de lecteurs via `--ignore-player`). Purement visuel : **aucun bouton ni contrôle**.
- **Éditeur de HUD** (`HudEditorScreen`) : glisser à la souris, molette = taille, étiquette au survol.
  Un HUD éditable implémente `HudElement` et s'ajoute à la liste de l'éditeur.
- **Menu** : seule commande `/whatif` (`QolScreen`), aussi ouvert par Mod Menu (`WhatIfModMenu`).
- Config : `config/whatif.json` (`NickConfig`), migration depuis l'ancien `customnick.json`.

Le package Java est encore `fr.mine.customnick` (ancien nom du mod) : ne pas le renommer sans demande.

## Pièges Minecraft 26.3 (déjà rencontrés)

- Minecraft 26.x est **non obfusqué** (noms Mojang, pas de mappings). Beaucoup d'API ont changé par
  rapport à 1.21 / 26.1 : **vérifier les signatures** dans le jar de Loom
  (`.gradle/loom-cache/minecraftMaven/.../minecraft-merged-*-26.3.jar`) plutôt que de deviner.
- Rendu GUI : `GuiGraphicsExtractor`, `extractRenderState`, `extractBackground`,
  `extractWidgetRenderState` (et non plus `render` / `GuiGraphics`).
- Le HUD est dans la classe **`Hud`** (`Hud.extractRenderState(GuiGraphicsExtractor, DeltaTracker)`),
  plus dans `Gui`.
- Écran courant : `mc.gui.screen()`. Changer d'écran : **`mc.gui.setScreen(...)`**.
  **Ne jamais utiliser `Minecraft.setScreenAndShow`** : il force un rendu immédiat → flash noir.
- Ouvrir un écran depuis une commande : le faire au tick suivant (le chat se ferme après la commande).
- Événements souris / clavier : `MouseButtonEvent`, `KeyEvent` (`isLeft()`, `modifiers()`...).
- Depuis 26.3, **GLFW est remplacé par SDL** : plus d'import `org.lwjgl.glfw`, et les codes changent (clic gauche = **1**,
  plus 0). Toujours passer par `InputConstants` (`MOUSE_BUTTON_LEFT`, `KEY_*`) ou `event.hasShiftDown()`.

## Interface (style « verre »)

- Tout passe par `Glass` → `Smooth` : rectangles arrondis **anticrénelés** dessinés en vrais pixels.
  Les coins sont **pré-calculés en textures** (disques / anneaux par rayon) : ne pas revenir à un
  dessin pixel par pixel à chaque image (lag énorme dans les menus).
- Widgets maison : `GlassButton`, `GlassEditBox`, `ValueSlider` (entiers), `DecimalSlider` (dixièmes),
  `ChannelSlider` (RGB), `ColorSwatch`.
- Tous les sliders implémentent `ArrowAdjustable` : les flèches règlent le slider **survolé**
  (pas adapté au slider, Maj = ×10). Un écran avec des sliders appelle
  `ArrowAdjustable.handleHovered(this, event)` dans son `keyPressed`.

## Préférences de l'auteur

- Design moderne, arrondis vraiment lisses (pas d'effet « pixel »), panneaux translucides.
- Pas de fonction « cheat » (Hypixel) : rester legit.
- Pas de dépendance réseau / API externe sans raison.
