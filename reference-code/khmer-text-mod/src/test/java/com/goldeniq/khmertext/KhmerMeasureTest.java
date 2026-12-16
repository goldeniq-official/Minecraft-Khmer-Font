package com.goldeniq.khmertext;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Style;
import org.junit.jupiter.api.Test;

/** The characters handed on are the ones that came in, however long the text without a space is. */
class KhmerMeasureTest {
    static final String LONG = "ស្ត្រីខ្មែរ".repeat(90);   // 990 characters, past the 256 held at once several times

    @Test void longTextIsDrawnSyllableBySyllable() {
        StringBuilder out = new StringBuilder();
        List<Integer> at = new ArrayList<>();
        KhmerVisitor v = KhmerVisitor.acquire((i, style, cp) -> {
            assertTrue(KhmerClusters.isCode(cp), "every syllable whole, none cut where the buffer filled up");
            out.append(KhmerClusters.cluster(cp));
            at.add(i);
            return true;
        });
        boolean ok = true;
        for (int i = 0; i < LONG.length(); i++) ok &= v.accept(i, Style.EMPTY, LONG.charAt(i));
        assertTrue(v.finish(ok));
        assertEquals(LONG, out.toString());
        assertEquals(90 * 3, at.size());   // ស្ត្រី ខ្មែ រ
        assertEquals(11 + 6, at.get(4), "with its place in the text");
    }

    @Test void measuringKeepsEveryCharacterInOrder() {
        for (boolean backwards : new boolean[]{false, true}) {
            List<Integer> seen = new ArrayList<>(), expected = new ArrayList<>();
            KhmerMeasure m = KhmerMeasure.acquire((i, style, cp) -> { assertEquals(LONG.charAt(i), cp); return seen.add(i); }, backwards);
            boolean ok = true;
            for (int k = 0; k < LONG.length(); k++) {
                int i = backwards ? LONG.length() - 1 - k : k;
                expected.add(i);
                ok &= m.accept(i, Style.EMPTY, LONG.charAt(i));
            }
            assertTrue(m.finish(ok));
            assertEquals(expected, seen);
        }
    }
}
