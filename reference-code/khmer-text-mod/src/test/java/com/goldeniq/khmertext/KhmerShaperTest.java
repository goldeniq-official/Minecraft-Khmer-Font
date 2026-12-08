package com.goldeniq.khmertext;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Khmer drawn shaped. The shaper lays out with the bundled Kantumruy Pro through Java's text
 * layout (HarfBuzz), so a vowel typed after its consonant is placed before it, COENG + consonant
 * becomes a subscript, and ligatures form; vanilla draws code point after code point (see
 * KhmerShapingSpikeTest).
 */
class KhmerShaperTest {
    /** x of the first glyph made from char index {@code i}. */
    static float xOf(KhmerShaper.Layout l, int charIndex) {
        for (int g = 0; g < l.glyphs(); g++) if (l.charIndex(g) == charIndex) return l.x(g);
        return Float.NaN;
    }

    @Test void onlyKhmerTakesTheShapedPath() {
        assertTrue(KhmerShaper.needsShaping("ភាសាខ្មែរ"));
        assertTrue(KhmerShaper.needsShaping("Minecraft ខ្មែរ"));
        assertFalse(KhmerShaper.needsShaping("Minecraft 26.2"));
        assertFalse(KhmerShaper.needsShaping(""));
        assertFalse(KhmerShaper.needsShaping(null));
    }

    @Test void preBaseVowelIsDrawnBeforeItsConsonant() {
        // ភាសាខ្មែរ: ខ ្ ម ែ រ ; ែ is typed after ខ្ម but drawn left of ខ
        KhmerShaper.Layout l = KhmerShaper.layout("ភាសាខ្មែរ", false);
        float ae = l.xOfCode(KhmerShaper.plainGlyph('ែ', false)), kha = l.xOfCode(KhmerShaper.plainGlyph('ខ', false));
        assertTrue(ae < kha, "ែ before ខ: " + l);
        assertTrue(Float.isNaN(l.xOfCode(KhmerShaper.plainGlyph('ម', false))),
                "the ម after COENG is drawn as its subscript form, never as a plain ម: " + l);
    }

    @Test void coengRoIsDrawnBeforeItsBase() {
        // ស្រុក / ក្រុមហ៊ុន: the subscript ro (្រ) sits left of its base consonant
        for (String[] w : new String[][]{{"ស្រុក", "ស"}, {"ក្រុមហ៊ុន", "ក"}}) {
            for (boolean bold : new boolean[]{false, true}) {
                KhmerShaper.Layout l = KhmerShaper.layout(w[0], bold);
                float base = l.xOfCode(KhmerShaper.plainGlyph(w[1].charAt(0), bold));
                assertTrue(base > 0, "something (the subscript ro) is drawn before the base in " + w[0] + ": " + l);
                assertNotEquals(KhmerShaper.plainGlyph(w[1].charAt(0), bold), l.code(0), w[0] + " starts with the ro, not the base");
            }
        }
    }

    @Test void coengConsonantBecomesASubscriptNotASideBySideGlyph() {
        // ក្ក: vanilla draws three glyphs side by side; shaped, the second ក is a subscript under the first
        KhmerShaper.Layout l = KhmerShaper.layout("ក្ក", false);
        float advance = l.advance(), single = KhmerShaper.layout("ក", false).advance();
        assertTrue(advance < single * 1.5f, "one column wide (" + advance + " vs one ក " + single + ")");
    }

    @Test void rasterIsWhiteWithAlphaAndHasInk() {
        KhmerShaper.Raster r = KhmerShaper.raster("ភាសាខ្មែរ", 30f, false);
        assertTrue(r.width() > 0 && r.height() > 0);
        assertEquals(r.width() * r.height(), r.argb().length);
        boolean ink = false;
        for (int p : r.argb()) {
            if ((p >>> 24) != 0) { ink = true; assertEquals(0xFFFFFF, p & 0xFFFFFF, "white, tinted when drawn"); }
        }
        assertTrue(ink);
        assertTrue(r.baseline() > 0 && r.baseline() < r.height());
    }
}
