package com.goldeniq.khmertext;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.JNI;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.SharedLibrary;
import org.lwjgl.util.freetype.FT_Bitmap;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_GlyphSlot;
import org.lwjgl.util.freetype.FreeType;

/**
 * Khmer shaped by HarfBuzz and drawn by FreeType, using only libraries Minecraft: Java Edition already ships.
 *
 * <p>The game's FreeType native ({@code lwjgl-freetype}, Mojang's build) also exports the HarfBuzz API. LWJGL's
 * HarfBuzz classes are not shipped with the game, so the dozen functions needed are called by address through
 * LWJGL's own {@link JNI} class: no new library, native or Java.
 *
 * <p>{@link #shape} returns what a text engine needs (glyph ids, clusters, positions). {@link #raster} draws a
 * shaped piece of text into one picture, which is what the mod hands to Minecraft's font atlas. No Minecraft
 * imports: this class and {@link KhmerClusters} and {@link KhmerLines} can be used as they are in another engine.
 *
 * <p>It opens its own FreeType library and face, so it shares no lock with the game's font code. Methods are
 * synchronized because a FreeType face must not be used by two threads at once.
 */
public final class KhmerFont {
    private static final String TTF = "/assets/khmertext/font/kantumruypro-medium.ttf";
    /** Outlines as designed: shaping and drawing must agree on unrounded advances. */
    private static final int LOAD_FLAGS = FreeType.FT_LOAD_NO_HINTING | FreeType.FT_LOAD_NO_BITMAP;
    private static final int HB_DIRECTION_LTR = 4, HB_SCRIPT_KHMER = 'K' << 24 | 'h' << 16 | 'm' << 8 | 'r';
    /** sizeof(hb_glyph_info_t) and sizeof(hb_glyph_position_t): five 32-bit fields each. */
    private static final int HB_STRUCT = 20;

    /** Glyphs in drawing order. Positions are in pixels from the pen, y up; {@code cluster} is a char index. */
    public record Run(int[] glyph, int[] cluster, float[] x, float[] y, float advance) {}

    /** Coverage 0-255, {@code width x height}; its top left pixel is {@code left} right of and {@code top} above the pen. */
    public record Raster(int width, int height, int left, int top, float advance, byte[] alpha) {}

    private final SharedLibrary lib = FreeType.getLibrary();
    private final FT_Face face;
    private final long hbFont, hbBuffer, hbLanguage;
    private final long hbShape = fn("hb_shape"), hbFontChanged = fn("hb_ft_font_changed"), hbClear = fn("hb_buffer_clear_contents"),
            hbAddUtf16 = fn("hb_buffer_add_utf16"), hbSetDirection = fn("hb_buffer_set_direction"), hbSetScript = fn("hb_buffer_set_script"),
            hbSetLanguage = fn("hb_buffer_set_language"), hbLength = fn("hb_buffer_get_length"),
            hbInfos = fn("hb_buffer_get_glyph_infos"), hbPositions = fn("hb_buffer_get_glyph_positions");
    private int px;

    /** @param ttf the font file's bytes; kept in native memory for as long as the game runs */
    public KhmerFont(byte[] ttf) {
        ByteBuffer memory = MemoryUtil.memAlloc(ttf.length).put(ttf).flip();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer p = stack.mallocPointer(1);
            check(FreeType.FT_Init_FreeType(p), "FT_Init_FreeType");
            check(FreeType.FT_New_Memory_Face(p.get(0), memory, 0, p), "FT_New_Memory_Face");
            face = FT_Face.create(p.get(0));
            size(16);
            hbFont = JNI.invokePP(face.address(), fn("hb_ft_font_create_referenced"));
            JNI.invokePV(hbFont, LOAD_FLAGS, fn("hb_ft_font_set_load_flags"));
            hbBuffer = JNI.invokeP(fn("hb_buffer_create"));
            hbLanguage = JNI.invokePP(MemoryUtil.memAddress(stack.ASCII("km")), -1, fn("hb_language_from_string"));
        }
    }

    /** HarfBuzz's version, as the game's FreeType native reports it. */
    public String harfBuzzVersion() { return MemoryUtil.memASCII(JNI.invokeP(fn("hb_version_string"))); }

    /** The font's own glyph for a character before any shaping, 0 if it has none. */
    public synchronized int plainGlyph(int codePoint) { return FreeType.FT_Get_Char_Index(face, codePoint); }

    /** Shapes Khmer text (one script, one font) at {@code emPx} pixels to the em. */
    public synchronized Run shape(CharSequence text, int emPx) {
        size(emPx);
        JNI.invokePV(hbBuffer, hbClear);
        ByteBuffer utf16 = MemoryUtil.memUTF16(text, false);
        try {
            JNI.invokePPV(hbBuffer, MemoryUtil.memAddress(utf16), text.length(), 0, text.length(), hbAddUtf16);
        } finally {
            MemoryUtil.memFree(utf16);
        }
        JNI.invokePV(hbBuffer, HB_DIRECTION_LTR, hbSetDirection);
        JNI.invokePV(hbBuffer, HB_SCRIPT_KHMER, hbSetScript);
        JNI.invokePPV(hbBuffer, hbLanguage, hbSetLanguage);
        JNI.invokePPPV(hbFont, hbBuffer, 0L, 0, hbShape);

        int n = JNI.invokePI(hbBuffer, hbLength);
        long info = JNI.invokePPP(hbBuffer, 0L, hbInfos), pos = JNI.invokePPP(hbBuffer, 0L, hbPositions);
        int[] glyph = new int[n], cluster = new int[n];
        float[] x = new float[n], y = new float[n];
        float pen = 0;
        for (int i = 0; i < n; i++, info += HB_STRUCT, pos += HB_STRUCT) {
            glyph[i] = MemoryUtil.memGetInt(info);
            cluster[i] = MemoryUtil.memGetInt(info + 8);
            x[i] = pen + MemoryUtil.memGetInt(pos + 8) / 64f;
            y[i] = MemoryUtil.memGetInt(pos + 12) / 64f;
            pen += MemoryUtil.memGetInt(pos) / 64f;
        }
        return new Run(glyph, cluster, x, y, pen);
    }

    private record Piece(int left, int top, int width, int height, byte[] alpha) {}

    /** {@code text} shaped and drawn as one picture; width 0 when it has no ink. */
    public synchronized Raster raster(CharSequence text, int emPx) {
        Run run = shape(text, emPx);
        Piece[] pieces = new Piece[run.glyph.length];
        int left = Integer.MAX_VALUE, right = Integer.MIN_VALUE, top = Integer.MIN_VALUE, bottom = Integer.MAX_VALUE;
        for (int i = 0; i < pieces.length; i++) {
            Piece p = pieces[i] = draw(run.glyph[i], run.x[i], run.y[i]);
            if (p.width == 0) continue;
            left = Math.min(left, p.left);
            right = Math.max(right, p.left + p.width);
            top = Math.max(top, p.top);
            bottom = Math.min(bottom, p.top - p.height);
        }
        if (right <= left) return new Raster(0, 0, 0, 0, run.advance, new byte[0]);
        int w = right - left, h = top - bottom;
        byte[] out = new byte[w * h];
        for (Piece p : pieces)
            for (int yy = 0; yy < p.height; yy++)
                for (int xx = 0; xx < p.width; xx++) {
                    int at = (top - p.top + yy) * w + p.left - left + xx, a = out[at] & 255, b = p.alpha[yy * p.width + xx] & 255;
                    out[at] = (byte) (a + b - a * b / 255);
                }
        return new Raster(w, h, left, top, run.advance, out);
    }

    /** One glyph's coverage with its origin at ({@code x}, {@code y}): whole pixels by placing it, the rest by moving the outline. */
    private Piece draw(int glyph, float x, float y) {
        check(FreeType.FT_Load_Glyph(face, glyph, LOAD_FLAGS), "FT_Load_Glyph");
        FT_GlyphSlot slot = face.glyph();
        int px = (int) Math.floor(x), py = (int) Math.floor(y);
        FreeType.FT_Outline_Translate(slot.outline(), Math.round((x - px) * 64), Math.round((y - py) * 64));
        check(FreeType.FT_Render_Glyph(slot, FreeType.FT_RENDER_MODE_NORMAL), "FT_Render_Glyph");
        FT_Bitmap bitmap = slot.bitmap();
        int w = bitmap.width(), h = bitmap.rows(), pitch = bitmap.pitch();
        byte[] alpha = new byte[w * h];
        if (w > 0 && h > 0) {
            ByteBuffer rows = bitmap.buffer(pitch * h);
            for (int r = 0; r < h; r++) rows.get(r * pitch, alpha, r * w, w);
        }
        return new Piece(px + slot.bitmap_left(), py + slot.bitmap_top(), w, h, alpha);
    }

    private void size(int emPx) {
        if (emPx == px) return;
        check(FreeType.FT_Set_Pixel_Sizes(face, emPx, emPx), "FT_Set_Pixel_Sizes");
        if (px != 0) JNI.invokePV(hbFont, hbFontChanged);
        px = emPx;
    }

    private long fn(String name) {
        long address = lib.getFunctionAddress(name);
        if (address == 0) throw new UnsatisfiedLinkError(name + " is not exported by the game's FreeType native");
        return address;
    }

    private static void check(int error, String what) {
        if (error != 0) throw new IllegalStateException(what + " failed with FreeType error " + error);
    }

    // ---- the mod's font ------------------------------------------------------------------------------------------

    /** Opened once, when the first Khmer letter is seen; {@code null} (and the game's own drawing) if that failed. */
    private static final class Bundled {
        static final KhmerFont FONT = open();
        /** Which of U+1780-17FF (from 0) and U+19E0-19FF (from 128) the font has. */
        static final boolean[] HAS = new boolean[160];
        static {
            if (FONT != null) for (int i = 0; i < HAS.length; i++) HAS[i] = FONT.plainGlyph(i < 128 ? 0x1780 + i : 0x19E0 + i - 128) != 0;
        }

        private static KhmerFont open() {
            try (InputStream in = KhmerFont.class.getResourceAsStream(TTF)) {
                if (in == null) throw new IOException(TTF + " is missing");
                return new KhmerFont(in.readAllBytes());
            } catch (Throwable t) {   // a missing native function is an Error, and the game must go on
                KhmerClusters.failed("loading HarfBuzz and the Khmer font", t);
                return null;
            }
        }
    }

    /** The bundled Kantumruy Pro Medium, or null if it could not be opened. */
    public static KhmerFont bundled() { return Bundled.FONT; }

    /** Whether the bundled font has this Khmer character. The few it lacks are left to the game's own fonts. */
    public static boolean has(int c) {
        return c >= 0x1780 && c <= 0x17FF ? Bundled.HAS[c - 0x1780] : c >= 0x19E0 && c <= 0x19FF && Bundled.HAS[c - 0x19E0 + 128];
    }
}
