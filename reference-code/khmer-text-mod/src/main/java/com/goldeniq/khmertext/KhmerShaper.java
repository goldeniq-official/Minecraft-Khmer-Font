package com.goldeniq.khmertext;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.font.TextLayout;
import java.awt.image.BufferedImage;
import java.io.InputStream;

/**
 * Khmer, shaped. Minecraft's text renderer draws one code point after another, so Khmer comes out
 * wrong (a vowel drawn after the consonant it belongs before, COENG + consonant side by side instead
 * of a subscript, no ligatures). This lays a string out with the bundled Kantumruy Pro Medium (SIL OFL 1.1) through
 * Java's text layout (HarfBuzz since JDK 9, JEP 258; it shapes Khmer) and rasterises it white on transparent, to be
 * uploaded once as a texture and tinted when drawn. Only strings with Khmer in them take this path
 * ({@link #needsShaping}); everything else stays on the normal font. No Minecraft imports.
 */
public final class KhmerShaper {
    private KhmerShaper() {}

    private static final String REGULAR = "assets/khmertext/font/kantumruypro-medium.ttf",
            BOLD = REGULAR;   // Minecraft draws bold by drawing the glyph twice
    private static volatile Font regular, bold;
    private static final FontRenderContext FRC = new FontRenderContext(null, true, true);

    /** Khmer (U+1780-17FF) or Khmer Symbols (U+19E0-19FF) anywhere in {@code s}. */
    public static boolean needsShaping(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 0x1780 && c <= 0x17FF) || (c >= 0x19E0 && c <= 0x19FF)) return true;
        }
        return false;
    }

    /** The shaped glyph run of {@code s} at 1 px per em-unit (for measuring and tests). */
    public record Layout(GlyphVector gv, float advance) {
        public int glyphs() { return gv.getNumGlyphs(); }
        public int charIndex(int glyph) { return gv.getGlyphCharIndex(glyph); }
        public float x(int glyph) { return (float) gv.getGlyphPosition(glyph).getX(); }
        public int code(int glyph) { return gv.getGlyphCode(glyph); }
        /** x of the first glyph with this glyph code, NaN when there is none. */
        public float xOfCode(int code) {
            for (int g = 0; g < glyphs(); g++) if (code(g) == code) return x(g);
            return Float.NaN;
        }
        @Override public String toString() {
            StringBuilder b = new StringBuilder("[");
            for (int g = 0; g < glyphs(); g++) b.append(charIndex(g)).append('@').append(Math.round(x(g) * 10) / 10f).append(' ');
            return b.append("adv=").append(advance).append(']').toString();
        }
    }

    /** White glyphs on transparent, {@code width x height} ARGB; the pen starts {@code pad} px in, {@code baseline} rows down. */
    public record Raster(int width, int height, int pad, int baseline, float advance, int[] argb) {}

    public static Layout layout(String s, boolean isBold) {
        Font f = font(isBold).deriveFont(100f);
        char[] chars = s.toCharArray();
        GlyphVector gv = f.layoutGlyphVector(FRC, chars, 0, chars.length, Font.LAYOUT_LEFT_TO_RIGHT);
        return new Layout(gv, (float) gv.getGlyphPosition(gv.getNumGlyphs()).getX() / 100f);
    }

    /** The font's own glyph for one character, unshaped (what vanilla would draw for it). */
    public static int plainGlyph(char c, boolean isBold) {
        return font(isBold).createGlyphVector(FRC, new char[]{c}).getGlyphCode(0);
    }

    /** {@code s}'s width in pixels at {@code emPx} pixels per em. */
    public static float advance(String s, float emPx, boolean isBold) {
        if (s.isEmpty()) return 0;
        return new TextLayout(s, font(isBold).deriveFont(emPx), FRC).getAdvance();
    }

    /** {@code s} drawn at {@code emPx} pixels per em (anti-aliased, white). */
    public static Raster raster(String s, float emPx, boolean isBold) {
        Font f = font(isBold).deriveFont(emPx);
        TextLayout tl = new TextLayout(s.isEmpty() ? " " : s, f, FRC);
        int pad = Math.max(1, Math.round(emPx * 0.1f));
        int ascent = (int) Math.ceil(tl.getAscent()), descent = (int) Math.ceil(tl.getDescent());
        int w = Math.max(1, (int) Math.ceil(tl.getAdvance()) + 2 * pad), h = Math.max(1, ascent + descent + 2 * pad);
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(java.awt.Color.WHITE);
            tl.draw(g, pad, pad + ascent);
        } finally {
            g.dispose();
        }
        int[] px = img.getRGB(0, 0, w, h, null, 0, w);
        for (int i = 0; i < px.length; i++) px[i] = (px[i] & 0xFF000000) == 0 ? 0 : (px[i] & 0xFF000000) | 0xFFFFFF;
        return new Raster(w, h, pad, pad + ascent, tl.getAdvance(), px);
    }

    private static Font font(boolean isBold) {
        Font f = isBold ? bold : regular;
        if (f != null) return f;
        synchronized (KhmerShaper.class) {
            f = isBold ? bold : regular;
            if (f != null) return f;
            try (InputStream in = KhmerShaper.class.getClassLoader().getResourceAsStream(isBold ? BOLD : REGULAR)) {
                f = in == null ? new Font(Font.SANS_SERIF, isBold ? Font.BOLD : Font.PLAIN, 1)
                        : Font.createFont(Font.TRUETYPE_FONT, in);
            } catch (Exception e) {
                f = new Font(Font.SANS_SERIF, isBold ? Font.BOLD : Font.PLAIN, 1);
            }
            if (isBold) bold = f; else regular = f;
            return f;
        }
    }

    /** Load both fonts now (call off the render thread at start, so the first Khmer label reads no file). */
    public static void warm() {
        font(false);
        font(true);
    }
}
