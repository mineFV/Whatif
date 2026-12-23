package fr.mine.customnick;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Le HUD "musique en cours", vu par l'éditeur de HUD. */
public final class MusicHudElement implements HudElement {
    @Override
    public String name() {
        return "Lecteur musique";
    }

    @Override
    public int width() {
        return MusicHud.W;
    }

    @Override
    public int height() {
        return MusicHud.H;
    }

    @Override
    public float xPercent() {
        return NickConfig.musicHudX;
    }

    @Override
    public void setXPercent(float value) {
        NickConfig.musicHudX = Math.max(0f, Math.min(100f, value));
    }

    @Override
    public float yPercent() {
        return NickConfig.musicHudY;
    }

    @Override
    public void setYPercent(float value) {
        NickConfig.musicHudY = Math.max(0f, Math.min(100f, value));
    }

    @Override
    public int scalePercent() {
        return NickConfig.musicHudScale;
    }

    @Override
    public void setScalePercent(int value) {
        NickConfig.musicHudScale = Math.max(minScale(), Math.min(maxScale(), value));
    }

    @Override
    public boolean enabled() {
        return NickConfig.musicHudEnabled;
    }

    @Override
    public void drawPreview(GuiGraphicsExtractor g) {
        MusicHud.draw(g, MusicHud.previewTrack(), NickConfig.musicHudX, NickConfig.musicHudY, NickConfig.musicHudScale);
    }
}
