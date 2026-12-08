import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * How tall Khmer text is in each font, for docs/06 §7. Collects every distinct Khmer word (a run of
 * U+1780–17FF without spaces) from a translation file, lays each out with Java's text layout (which
 * shapes Khmer) at 100 px, and prints the ink extent above and below the baseline, per word, as
 * percentiles in ems. "Base" is the ink height of the consonant ក alone.
 *
 * java -Dstdout.encoding=UTF-8 LineFit.java ../../translations/java/km_kh.json fonts/Battambang-Regular.ttf fonts/compare-only/KantumruyPro-Regular.ttf
 */
public class LineFit {
    public static void main(String[] args) throws Exception {
        Matcher m = Pattern.compile("[\\u1780-\\u17FF]+").matcher(Files.readString(Path.of(args[0])));
        Set<String> words = new TreeSet<>();
        while (m.find()) words.add(m.group());
        FontRenderContext frc = new FontRenderContext(null, true, true);
        System.out.println(words.size() + " distinct Khmer words in " + Path.of(args[0]).getFileName());
        System.out.println("font | above p50 / p95 / max | below p50 / p95 / max | base (em)");
        for (int i = 1; i < args.length; i++) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, new File(args[i])).deriveFont(100f);
            List<Double> above = new ArrayList<>(), below = new ArrayList<>();
            for (String w : words) {
                Rectangle2D r = new TextLayout(w, font, frc).getBounds();
                above.add(-r.getY() / 100);
                below.add((r.getY() + r.getHeight()) / 100);
            }
            Collections.sort(above);
            Collections.sort(below);
            double base = new TextLayout("ក", font, frc).getBounds().getHeight() / 100;
            System.out.printf("%s | %.3f / %.3f / %.3f | %.3f / %.3f / %.3f | %.3f%n", Path.of(args[i]).getFileName(),
                    pct(above, 50), pct(above, 95), above.get(above.size() - 1),
                    pct(below, 50), pct(below, 95), below.get(below.size() - 1), base);
        }
    }

    private static double pct(List<Double> sorted, int p) { return sorted.get(sorted.size() * p / 100); }
}
