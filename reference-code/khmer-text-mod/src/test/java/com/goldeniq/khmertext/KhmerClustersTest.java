package com.goldeniq.khmertext;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Khmer split into syllables (one shaped glyph each) and the codes that stand for them. */
class KhmerClustersTest {
    static List<String> clusters(String s) {
        List<String> out = new ArrayList<>();
        int i = 0;
        while (i < s.length()) {
            int end = KhmerClusters.clusterEnd(s, i);
            out.add(s.substring(i, end));
            i = end;
        }
        return out;
    }

    @Test void syllablesKeepSubscriptsAndVowelsWithTheirBase() {
        assertEquals(List.of("ភា", "សា", "ខ្មែ", "រ"), clusters("ភាសាខ្មែរ"));
        assertEquals(List.of("ស្រុ", "ក"), clusters("ស្រុក"));
        assertEquals(List.of("ក្រុ", "ម", "ហ៊ុ", "ន"), clusters("ក្រុមហ៊ុន"));
        assertEquals(List.of("ក្ក"), clusters("ក្ក"));
        assertEquals(List.of("ា"), clusters("ា"), "a lone vowel sign is its own cluster");
    }

    @Test void oneCodePerClusterStableAndInThePrivateUseArea() {
        int a = KhmerClusters.codeFor("ខ្មែ", 0, 4), b = KhmerClusters.codeFor("xខ្មែx", 1, 5), c = KhmerClusters.codeFor("ស្រុ", 0, 4);
        assertEquals(a, b, "the same cluster always gets the same code");
        assertNotEquals(a, c);
        assertTrue(a >= KhmerClusters.FIRST && a <= KhmerClusters.LAST);
        assertEquals("ខ្មែ", KhmerClusters.cluster(a));
        assertTrue(KhmerClusters.isCode(a));
        assertFalse(KhmerClusters.isCode('A'));
        assertNull(KhmerClusters.cluster('A'));
    }

    @Test void lookingUpAKnownClusterAllocatesNothing() {
        String s = "ភាសាខ្មែរ ស្រុក ក្រុមហ៊ុន";
        var mx = (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
        for (int r = 0; r < 2000; r++) for (int i = 0; i < s.length(); ) { int e = KhmerClusters.clusterEnd(s, i); if (KhmerClusters.isKhmer(s.charAt(i))) KhmerClusters.codeFor(s, i, e); i = e; }
        long before = mx.getCurrentThreadAllocatedBytes();
        for (int r = 0; r < 2000; r++) for (int i = 0; i < s.length(); ) { int e = KhmerClusters.clusterEnd(s, i); if (KhmerClusters.isKhmer(s.charAt(i))) KhmerClusters.codeFor(s, i, e); i = e; }
        assertTrue(mx.getCurrentThreadAllocatedBytes() - before < 4096, "no garbage per lookup");
    }

    @Test void theCursorStepsAWholeSyllable() {
        String s = "ស្រុក abc";   // ស្រុ | ក | ' ' | a | b | c
        assertEquals(4, KhmerClusters.moveCursor(s, 0, 1));
        assertEquals(5, KhmerClusters.moveCursor(s, 4, 1));
        assertEquals(6, KhmerClusters.moveCursor(s, 5, 1));
        assertEquals(9, KhmerClusters.moveCursor(s, 6, 3));
        assertEquals(9, KhmerClusters.moveCursor(s, 9, 1), "stays at the end");
        assertEquals(5, KhmerClusters.moveCursor(s, 6, -1));
        assertEquals(0, KhmerClusters.moveCursor(s, 4, -1), "left over ស្រុ in one step (and backspace removes it whole)");
        assertEquals(0, KhmerClusters.moveCursor(s, 5, -2));
        assertEquals(0, KhmerClusters.moveCursor(s, 0, -1));
        assertEquals(4, KhmerClusters.moveCursor(s, 2, 1), "from inside a syllable: to its end");
        assertEquals(0, KhmerClusters.moveCursor(s, 2, -1), "or its start");
        assertEquals(2, KhmerClusters.moveCursor("ភាសា", 4, -1), "backspace at the end removes សា");
    }

    @Test void withoutKhmerTheCursorMovesByCodePointAsBefore() {
        String s = "ab😀c";   // the emoji is two chars, one code point
        assertEquals(2, KhmerClusters.moveCursor(s, 1, 1));
        assertEquals(4, KhmerClusters.moveCursor(s, 2, 1));
        assertEquals(2, KhmerClusters.moveCursor(s, 4, -1));
        assertEquals(5, KhmerClusters.moveCursor(s, 4, 9));
        assertEquals(0, KhmerClusters.moveCursor(s, 3, -9));
        for (int c = 0; c <= s.length(); c++)
            for (int d = -3; d <= 3; d++) assertEquals(codePoints(s, c, d), KhmerClusters.moveCursor(s, c, d), c + "," + d);
    }

    /** What vanilla's Util.offsetByCodepoints does: code points, clamped. */
    static int codePoints(String s, int c, int d) {
        int i = c;
        if (d > 0) for (int k = 0; k < d && i < s.length(); k++) i += Character.charCount(s.codePointAt(i));
        else for (int k = 0; k < -d && i > 0; k++) i -= Character.charCount(s.codePointBefore(i));
        return i;
    }

    @Test void hostileTextCannotMakeHugeOrEndlessGlyphs() {
        // a "syllable" of a base and 40 signs: no single glyph for it (drawn character by character instead)
        String tower = "ក" + "ំ".repeat(40);
        assertEquals(-1, KhmerClusters.codeFor(tower, 0, tower.length()));
        assertTrue(KhmerClusters.MAX_CLUSTER_CHARS >= 8, "real syllables (base + 2 subscripts + vowel + signs) still fit");
        assertTrue(KhmerClusters.CAPACITY <= 8192, "a flood of made-up syllables stops at a bounded number of glyphs");
    }
}
