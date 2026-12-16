package com.goldeniq.khmertext;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Khmer shaped and drawn by the HarfBuzz and FreeType inside the game's own native library, on this machine's system. */
class KhmerFontTest {
    static final KhmerFont FONT = KhmerFont.bundled();

    static int plain(char c) { return FONT.plainGlyph(c); }

    static int indexOf(KhmerFont.Run r, int glyph) {
        for (int i = 0; i < r.glyph().length; i++) if (r.glyph()[i] == glyph) return i;
        return -1;
    }

    @Test void theGamesOwnNativeHasHarfBuzz() {
        assertNotNull(FONT, "hb_* functions are exported by lwjgl-freetype");
        System.out.println("HarfBuzz " + FONT.harfBuzzVersion() + " in the game's FreeType native on "
                + System.getProperty("os.name") + " " + System.getProperty("os.arch"));
        assertTrue(FONT.harfBuzzVersion().matches("\\d+\\.\\d+\\.\\d+"));
    }

    @Test void preBaseVowelIsDrawnBeforeItsConsonant() {
        // ខ្មែ: ែ is typed last but drawn first, and the ម after COENG is a subscript, never a plain ម
        KhmerFont.Run r = FONT.shape("ខ្មែ", 100);
        int ae = indexOf(r, plain('ែ')), kha = indexOf(r, plain('ខ'));
        assertTrue(ae >= 0 && ae < kha, "ែ before ខ");
        assertEquals(-1, indexOf(r, plain('ម')));
    }

    @Test void coengRoIsDrawnBeforeItsBase() {
        for (String w : List.of("ស្រុ", "ក្រុ")) {
            KhmerFont.Run r = FONT.shape(w, 100);
            assertTrue(indexOf(r, plain(w.charAt(0))) > 0, "the subscript ro comes first in " + w);
        }
    }

    @Test void coengConsonantBecomesASubscript() {
        // ក្ក: the game alone draws three glyphs side by side; shaped, the second ក is under the first
        assertTrue(FONT.shape("ក្ក", 100).advance() < FONT.shape("ក", 100).advance() * 1.2f);
    }

    @Test void theSameTextAtTwiceTheSizeIsTwiceAsWide() {
        float one = FONT.shape("ព្រះរាជាណាចក្រកម្ពុជា", 16).advance(), two = FONT.shape("ព្រះរាជាណាចក្រកម្ពុជា", 32).advance();
        assertEquals(two, one * 2, 0.5f, "advances are not rounded to pixels, and a size change reaches HarfBuzz");
    }

    @Test void thePictureHasInkAboveAndBelowTheBaseline() {
        KhmerFont.Raster r = FONT.raster("ស្ត្រី", 48);   // two subscripts below, a vowel above
        assertEquals(r.width() * r.height(), r.alpha().length);
        assertTrue(r.top() > 30 && r.top() - r.height() < -8, "from " + r.top() + " down to " + (r.top() - r.height()));
        int max = 0;
        for (byte b : r.alpha()) max = Math.max(max, b & 255);
        assertEquals(255, max);
    }

    @Test void charactersTheFontLacksAreLeftToTheGame() {
        assertTrue(KhmerFont.has('ក') && KhmerFont.has(0x17D2));
        assertFalse(KhmerFont.has(0x17F0), "Lek Attak numeral");
        assertFalse(KhmerFont.has(0x19E0), "lunar date symbol");
        assertEquals(-1, KhmerClusters.codeFor("៰", 0, 1), "no empty box: the game's Unifont draws it");
    }

    @Test void hostileTextShapesWithoutFailing() {
        Random random = new Random(17);
        for (int i = 0; i < 20_000; i++) {
            StringBuilder s = new StringBuilder();
            for (int n = 1 + random.nextInt(KhmerClusters.MAX_CLUSTER_CHARS); n > 0; n--)
                s.append(random.nextInt(8) == 0 ? (char) (0x200B + random.nextInt(3)) : (char) (0x1780 + random.nextInt(128)));
            KhmerFont.Raster r = FONT.raster(s, 8 + 8 * random.nextInt(4));
            assertTrue(r.width() <= 2048 && r.height() <= 256, "bounded picture: " + r.width() + "x" + r.height());
        }
    }

    @Test void linesBreakBetweenWords() {
        String s = "ខ្ញុំចូលចិត្តសាងសង់ផ្ទះនៅក្នុងពិភពថ្មី";
        List<String> words = new ArrayList<>();
        int from = 0;
        for (int b = KhmerLines.breaks(s).nextSetBit(0); b >= 0; b = KhmerLines.breaks(s).nextSetBit(b + 1)) { words.add(s.substring(from, b)); from = b; }
        words.add(s.substring(from));
        assertEquals(s, String.join("", words));
        assertTrue(words.containsAll(List.of("ខ្ញុំ", "ចូលចិត្ត", "ពិភព", "ថ្មី")), words.toString());
        assertTrue(KhmerLines.breaks("ស្ត្រី").isEmpty(), "never inside a syllable");
    }
}
