package com.goldeniq.khmertext;

import com.ibm.icu.text.BreakIterator;
import com.ibm.icu.util.ULocale;
import java.util.BitSet;

/**
 * Where a line of Khmer may break. Khmer has no spaces between words, so the words come from the Khmer dictionary
 * in ICU4J, which the game already ships. No Minecraft imports.
 */
public final class KhmerLines {
    private KhmerLines() {}

    /** An ICU iterator holds state, so each thread has its own. */
    private static final ThreadLocal<BreakIterator> LINES = ThreadLocal.withInitial(() -> BreakIterator.getLineInstance(new ULocale("km")));

    /** Bit i is set when a line may end before {@code text[i]}; never at 0, never inside a syllable. */
    public static BitSet breaks(CharSequence text) {
        BitSet out = new BitSet(text.length());
        BreakIterator it = LINES.get();
        it.setText(text.toString());
        int syllable = 0;
        for (int b = it.next(); b != BreakIterator.DONE && b < text.length(); b = it.next()) {
            while (syllable < b) syllable = KhmerClusters.clusterEnd(text, syllable);
            if (syllable == b) out.set(b);
        }
        return out;
    }
}
