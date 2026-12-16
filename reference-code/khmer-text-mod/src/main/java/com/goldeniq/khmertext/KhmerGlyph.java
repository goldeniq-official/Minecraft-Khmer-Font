package com.goldeniq.khmertext;

import com.mojang.blaze3d.font.GlyphBitmap;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.UnbakedGlyph;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;

/**
 * One Khmer syllable as a Minecraft font glyph ({@link KhmerClusters}): its shaped picture from
 * {@link KhmerFont} (Kantumruy Pro Medium), white with alpha so vanilla tints it with the text colour,
 * shadow and bold included. Made once per font when vanilla first asks for the code (FontSet
 * caches it); sized like the default font: baseline 7 units down, {@value #EM} units to the em.
 * Drawn at the screen's real pixel size, one pixel per GUI-scale step: the font atlas is sampled
 * NEAREST, so a bigger picture shrunk on screen loses strokes. When the GUI scale changes,
 * {@link #guiScaleChanged} has vanilla drop its cached glyphs and ask again.
 */
public final class KhmerGlyph implements UnbakedGlyph, GlyphBitmap {
    static final int EM = 8;
    /** The GUI scale the cached glyphs were drawn for. */
    private static volatile int drawnFor = 0;

    private final KhmerFont.Raster raster;
    private final GlyphInfo metrics;
    private final float oversample;

    private KhmerGlyph(KhmerFont.Raster raster, float oversample) {
        this.raster = raster;
        this.oversample = oversample;
        float advance = raster.advance() / oversample;
        // Bold draws the glyph a second time this far to the right, and the drop shadow is a dark copy this far
        // down and right. Vanilla's 1 unit suits its pixel font but doubles the thin strokes of a smooth one
        // (a blurred second image behind the text); half a unit thickens the bold and keeps the shadow tight.
        this.metrics = new GlyphInfo() {
            @Override public float getAdvance() { return advance; }
            @Override public float getBoldOffset() { return 0.5f; }
            @Override public float getShadowOffset() { return 0.5f; }
        };
    }

    /** The glyph for a syllable code, or null if the code is not one. */
    public static UnbakedGlyph of(int codePoint) {
        String cluster = KhmerClusters.cluster(codePoint);
        if (cluster == null) return null;
        try {
            int scale = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
            drawnFor = scale;
            KhmerFont.Raster raster = KhmerFont.bundled().raster(cluster, EM * scale);
            return raster.width() == 0 ? new EmptyGlyph(raster.advance() / scale) : new KhmerGlyph(raster, scale);
        } catch (Throwable t) {
            KhmerClusters.failed("drawing a Khmer syllable", t);
            return null;   // vanilla draws its missing-glyph box, as it would have
        }
    }

    /**
     * The window's GUI scale is now {@code scale}: if Khmer glyphs were drawn for another one, vanilla's
     * glyph caches are dropped (as when Force Unicode Font is switched) and each syllable is drawn again.
     */
    public static void guiScaleChanged(int scale) {
        int was = drawnFor;
        if (was == 0 || was == scale) return;
        drawnFor = 0;
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.options != null) ((FontManagerHolder) mc).khmertext$fontManager().updateOptions(mc.options);
    }

    /** Minecraft's font manager (MinecraftMixin). */
    public interface FontManagerHolder { FontManager khmertext$fontManager(); }

    @Override public GlyphInfo info() { return metrics; }
    @Override public BakedGlyph bake(UnbakedGlyph.Stitcher baker) { return baker.stitch(metrics, this); }

    @Override public int getPixelWidth() { return raster.width(); }
    @Override public int getPixelHeight() { return raster.height(); }
    /** RGBA white: tinted like the glyphs of the bitmap font. */
    @Override public boolean isColored() { return true; }
    @Override public float getOversample() { return oversample; }
    @Override public float getBearingLeft() { return raster.left() / oversample; }
    @Override public float getBearingTop() { return raster.top() / oversample; }

    @Override
    public void upload(int x, int y, GpuTexture texture) {
        int w = raster.width(), h = raster.height();
        byte[] alpha = raster.alpha();
        try (NativeImage img = new NativeImage(NativeImage.Format.RGBA, w, h, false)) {
            for (int i = 0; i < alpha.length; i++) img.setPixel(i % w, i / w, (alpha[i] & 255) << 24 | 0xFFFFFF);
            img.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), texture, 0, 0, x, y);
        }
    }
}
