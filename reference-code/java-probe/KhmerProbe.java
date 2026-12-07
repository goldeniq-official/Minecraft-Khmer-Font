// KhmerProbe.java - proves, with the native libraries Minecraft: Java Edition 26.2 already ships, that:
//   1. HarfBuzz is inside Minecraft's own FreeType native (lwjgl-freetype 3.4.1-mojang-2.15.0.3) and shapes Khmer.
//   2. Minecraft's cmap-only glyph lookup (TrueTypeGlyphProvider) cannot reach the glyphs Khmer needs.
//   3. ICU4J 78.3 (already in Minecraft) finds Khmer line-break opportunities; Minecraft's splitter only breaks at ' '.
// It writes output/khmer-before-after.png and output/shaping-report.md.
//
// Run (after `java Fetch.java`):
//   java -cp "lib/*" KhmerProbe.java [path/to/unifont.zip]
//   (Windows PowerShell: java -cp "lib/*" KhmerProbe.java)
// unifont.zip is Minecraft's own asset (hash ccd5ac4767ce0a9c71d1dd62f2dc25449789b5dd); if it is not given, the probe looks
// in the default .minecraft folder and skips the "vanilla default font" row when it cannot find it.
//
// Author: Chhit Sungchhay (GoldenIQ). Copyright (c) 2026 Chhit Sungchhay. All rights reserved; see LICENSE.md in the repository root. Font: Battambang by Danh Hong, SIL OFL 1.1 (fonts/OFL-Battambang.txt). Other font: -Dfont=path.

import com.ibm.icu.text.BreakIterator;
import com.ibm.icu.util.ULocale;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
import org.lwjgl.BufferUtils;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.Configuration;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FreeType;
import org.lwjgl.util.harfbuzz.HarfBuzz;
import org.lwjgl.util.harfbuzz.hb_glyph_info_t;
import org.lwjgl.util.harfbuzz.hb_glyph_position_t;

public class KhmerProbe {
    static final int PX = 48;                       // pixels per em for the TrueType rows
    static final Path FONT = Path.of(System.getProperty("font", "fonts/Battambang-Regular.ttf"));

    record Sample(String khmer, String english) {}

    static final List<Sample> SAMPLES = List.of(
            new Sample("ភាសាខ្មែរ", "Khmer language (the language's own name)"),
            new Sample("កម្ពុជា", "Cambodia"),
            new Sample("ស្ត្រី", "woman (two stacked subscripts)"),
            new Sample("ក្រុមហ៊ុន", "company (pre-base COENG RO)"),
            new Sample("សួស្តី", "hello"),
            new Sample("លេងម្នាក់ឯង", "Singleplayer"),
            new Sample("ការកំណត់", "Settings"),
            new Sample("ព្រះរាជាណាចក្រកម្ពុជា", "Kingdom of Cambodia"));

    record Shaped(int[] glyphs, int[] clusters, float[] x, float[] y, float advance) {}

    public static void main(String[] args) throws Exception {
        // ---- 1. HarfBuzz from Minecraft's own FreeType native -------------------------------------------------
        // lwjgl-harfbuzz is Java bindings only; pointing it at the "freetype" library makes it bind the hb_* symbols
        // exported by Minecraft's lwjgl-freetype native. No new native library is loaded.
        Configuration.HARFBUZZ_LIBRARY_NAME.set("freetype");
        String hbVersion = HarfBuzz.hb_version_string();

        PointerBuffer pp = BufferUtils.createPointerBuffer(1);
        check(FreeType.FT_Init_FreeType(pp), "FT_Init_FreeType");
        long library = pp.get(0);
        byte[] fontBytes = Files.readAllBytes(FONT);
        ByteBuffer fontMemory = MemoryUtil.memAlloc(fontBytes.length).put(fontBytes).flip();   // like TrueTypeGlyphProvider
        check(FreeType.FT_New_Memory_Face(library, fontMemory, 0, pp), "FT_New_Memory_Face");
        FT_Face face = FT_Face.create(pp.get(0));
        check(FreeType.FT_Set_Pixel_Sizes(face, PX, PX), "FT_Set_Pixel_Sizes");
        long hbFont = HarfBuzz.hb_ft_font_create_referenced(face.address());

        // ---- 2. What Minecraft can reach today: the cmap, walked exactly like TrueTypeGlyphProvider's constructor --
        Set<Integer> cmapGlyphs = new HashSet<>();
        IntBuffer idx = BufferUtils.createIntBuffer(1);
        long cp = FreeType.FT_Get_First_Char(face, idx);
        while (idx.get(0) != 0) {
            cmapGlyphs.add(idx.get(0));
            cp = FreeType.FT_Get_Next_Char(face, cp, idx);
        }
        int totalGlyphs = (int) face.num_glyphs();

        Font awt = Font.createFont(Font.TRUETYPE_FONT, FONT.toFile()).deriveFont((float) PX);
        FontRenderContext frc = new FontRenderContext(null, true, true);
        Map<Integer, String> unifont = loadUnifont(args);
        if (unifont == null) System.out.println("unifont.zip not found: Unifont rows skipped (pass its path as the first argument)");

        StringBuilder md = new StringBuilder();
        md.append("# Shaping report (generated by KhmerProbe.java)\n\n")
          .append("- HarfBuzz version reported by Minecraft 26.2's FreeType native: ").append(hbVersion).append("*\n")
          .append("- Font: ").append(FONT.getFileName()).append(", ").append(totalGlyphs).append(" glyphs, of which ")
          .append(cmapGlyphs.size()).append(" are reachable from the cmap (what Minecraft's TrueTypeGlyphProvider can draw). ")
          .append(totalGlyphs - cmapGlyphs.size()).append(" glyphs are not in the cmap; Minecraft can never draw them. For Khmer fonts these are mostly subscript forms, ligatures and contextual forms that only OpenType GSUB produces (Battambang: 152 of 157, counted with fontTools).\n")
          .append("- Unifont row: ").append(unifont == null ? "skipped (unifont.zip not found)" : "drawn from Minecraft's own unifont.zip, advance = width/2+1 units as UnihexProvider does").append("\n\n");

        int rows = SAMPLES.size() * (unifont == null ? 2 : 3);
        int rowH = 96, labelW = 520, width = 1500;
        BufferedImage img = new BufferedImage(width, 70 + rows * rowH + SAMPLES.size() * 16, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setColor(new Color(0x1E1E1E));
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        Font label = new Font(Font.SANS_SERIF, Font.PLAIN, 18), labelBold = label.deriveFont(Font.BOLD);
        g.setColor(Color.WHITE);
        g.setFont(labelBold.deriveFont(22f));
        g.drawString("Khmer in Minecraft: Java Edition 26.2 - today vs. shaped by the HarfBuzz already inside its FreeType native", 20, 40);

        int y = 70;
        for (Sample s : SAMPLES) {
            int[] cps = s.khmer().codePoints().toArray();
            Shaped shaped = shape(hbFont, s.khmer());
            int gsubOnly = 0;
            for (int gl : shaped.glyphs()) if (!cmapGlyphs.contains(gl)) gsubOnly++;

            md.append("## ").append(s.khmer()).append(" - ").append(s.english()).append("\n\n");
            md.append("- Code points (typed order): `");
            for (int c : cps) md.append(String.format("U+%04X ", c));
            md.append("`\n- Minecraft today (one cmap glyph per code point, pen += advance): ").append(cps.length).append(" glyphs\n");
            md.append("- HarfBuzz: ").append(shaped.glyphs().length).append(" glyphs, ").append(gsubOnly)
              .append(" of them unreachable from the cmap; advance ").append(String.format("%.1f", shaped.advance())).append(" px at ").append(PX).append(" px/em\n\n");
            md.append("| # | glyph id | cluster (char index) | x (px, pen + offset) | y offset (px, up) | in cmap? |\n|---|---|---|---|---|---|\n");
            for (int i = 0; i < shaped.glyphs().length; i++)
                md.append("| ").append(i).append(" | ").append(shaped.glyphs()[i]).append(" | ").append(shaped.clusters()[i])
                  .append(" | ").append(String.format("%.1f", shaped.x()[i])).append(" | ").append(String.format("%.1f", shaped.y()[i]))
                  .append(" | ").append(cmapGlyphs.contains(shaped.glyphs()[i]) ? "yes" : "no (GSUB only)").append(" |\n");
            md.append("\n");

            int baseOff = (int) (rowH * 0.68);
            if (unifont != null) {
                rowLabel(g, label, labelBold, y, "Vanilla default font (Unifont)", s.english());
                drawUnifont(g, unifont, cps, labelW, y + 12);
                y += rowH;
            }
            rowLabel(g, label, labelBold, y, "Vanilla \"ttf\" provider, same font", "one cmap glyph per code point");
            int[] nominal = new int[cps.length];
            float[] nx = new float[cps.length];
            float pen = 0;
            for (int i = 0; i < cps.length; i++) {
                nominal[i] = (int) FreeType.FT_Get_Char_Index(face, cps[i]);
                nx[i] = pen;
                GlyphVector one = awt.createGlyphVector(frc, new int[] {nominal[i]});
                pen += (float) one.getGlyphMetrics(0).getAdvanceX();
            }
            drawGlyphs(g, awt, frc, nominal, nx, new float[cps.length], labelW, y + baseOff, new Color(0xFF8A80));
            y += rowH;
            rowLabel(g, label, labelBold, y, "Shaped by HarfBuzz (Minecraft's native)", gsubOnly + " glyph(s) only reachable via GSUB");
            drawGlyphs(g, awt, frc, shaped.glyphs(), shaped.x(), shaped.y(), labelW, y + baseOff, new Color(0x9CE6A6));
            y += rowH + 16;
        }
        g.dispose();
        Files.createDirectories(Path.of("output"));
        ImageIO.write(img, "png", Path.of("output", "khmer-before-after.png").toFile());

        // ---- 3. Line breaking --------------------------------------------------------------------------------
        String sentence = "ខ្ញុំចូលចិត្តលេងហ្គេមជាមួយមិត្តភក្តិរបស់ខ្ញុំនៅពេលល្ងាច ហើយយើងសាងសង់ផ្ទះធំមួយនៅក្បែរទន្លេ។";
        BreakIterator bi = BreakIterator.getLineInstance(new ULocale("km"));
        bi.setText(sentence);
        List<String> pieces = new ArrayList<>();
        for (int a = bi.first(), b = bi.next(); b != BreakIterator.DONE; a = b, b = bi.next()) pieces.add(sentence.substring(a, b));
        long spaces = sentence.chars().filter(c -> c == ' ').count();
        md.append("## Line breaking\n\nSentence (\"I like playing games with my friends in the evening, and we build a big house near the river.\"):\n\n")
          .append("> ").append(sentence).append("\n\n")
          .append("- Minecraft's `StringSplitter.LineBreakFinder` break opportunities (only `' '` and `'\\n'`): ").append(spaces).append("\n")
          .append("- ICU4J 78.3 `BreakIterator.getLineInstance(km)` (dictionary `khmerdict.dict`, already in Minecraft): ")
          .append(pieces.size() - 1).append("\n\n")
          .append("ICU segments: `").append(String.join(" | ", pieces)).append("`\n");

        Files.writeString(Path.of("output", "shaping-report.md"), md.toString(), StandardCharsets.UTF_8);
        System.out.println("HarfBuzz " + hbVersion + " (from Minecraft's FreeType native)");
        System.out.println("glyphs: " + totalGlyphs + ", reachable via cmap: " + cmapGlyphs.size());
        System.out.println("line breaks: vanilla " + spaces + ", ICU " + (pieces.size() - 1));
        System.out.println("wrote output/khmer-before-after.png and output/shaping-report.md");

        HarfBuzz.hb_font_destroy(hbFont);
        FreeType.FT_Done_Face(face);
        FreeType.FT_Done_FreeType(library);
        MemoryUtil.memFree(fontMemory);
    }

    static Shaped shape(long hbFont, String text) {
        long buf = HarfBuzz.hb_buffer_create();
        try {
            HarfBuzz.hb_buffer_add_utf16(buf, text, 0, -1);
            HarfBuzz.hb_buffer_guess_segment_properties(buf);     // script = Khmer, direction = LTR
            HarfBuzz.hb_shape(hbFont, buf, null);
            int n = HarfBuzz.hb_buffer_get_length(buf);
            hb_glyph_info_t.Buffer info = HarfBuzz.hb_buffer_get_glyph_infos(buf);
            hb_glyph_position_t.Buffer pos = HarfBuzz.hb_buffer_get_glyph_positions(buf);
            int[] glyphs = new int[n], clusters = new int[n];
            float[] x = new float[n], y = new float[n];
            float pen = 0;
            for (int i = 0; i < n; i++) {
                glyphs[i] = info.get(i).codepoint();
                clusters[i] = info.get(i).cluster();
                x[i] = pen + pos.get(i).x_offset() / 64f;            // 26.6 fixed point
                y[i] = pos.get(i).y_offset() / 64f;
                pen += pos.get(i).x_advance() / 64f;
            }
            return new Shaped(glyphs, clusters, x, y, pen);
        } finally {
            HarfBuzz.hb_buffer_destroy(buf);
        }
    }

    static void drawGlyphs(Graphics2D g, Font font, FontRenderContext frc, int[] glyphs, float[] x, float[] y, int x0, int baseline, Color c) {
        GlyphVector gv = font.createGlyphVector(frc, glyphs);
        for (int i = 0; i < glyphs.length; i++) gv.setGlyphPosition(i, new Point2D.Float(x[i], -y[i]));   // HarfBuzz y is up
        g.setColor(c);
        g.drawGlyphVector(gv, x0, baseline);
    }

    static void rowLabel(Graphics2D g, Font plain, Font bold, int y, String title, String sub) {
        g.setColor(new Color(0xEDEDED));
        g.setFont(bold);
        g.drawString(title, 20, y + 40);
        g.setColor(new Color(0xA0A0A0));
        g.setFont(plain);
        g.drawString(sub, 20, y + 64);
    }

    /** Draws code points from Unifont hex the way Minecraft's UnihexProvider sizes them (empty columns trimmed, advance = width/2+1 units). */
    static void drawUnifont(Graphics2D g, Map<Integer, String> hex, int[] cps, int x0, int top) {
        int p = 3, pen = x0;   // one Unifont pixel = 3 image pixels, so a 16 px cell is 48 px tall like the TrueType rows
        g.setColor(new Color(0xFFD54F));
        for (int cp : cps) {
            String h = hex.get(cp);
            if (h == null) continue;
            int w = h.length() == 64 ? 16 : 8;
            int[] rows = new int[16];
            int mask = 0;
            for (int r = 0; r < 16; r++) {
                rows[r] = Integer.parseInt(h.substring(r * w / 4, (r + 1) * w / 4), 16);
                mask |= rows[r] << (32 - w);
            }
            int left = mask == 0 ? 0 : Integer.numberOfLeadingZeros(mask), right = mask == 0 ? w : 32 - Integer.numberOfTrailingZeros(mask) - 1;
            for (int r = 0; r < 16; r++)
                for (int col = left; col <= right; col++)
                    if (((rows[r] << (32 - w)) & (1 << (31 - col))) != 0) g.fillRect(pen + (col - left) * p, top + r * p, p, p);
            pen += ((right - left + 1) + 2) * p;   // (width/2 + 1) GUI units, one unit = 2 Unifont pixels
        }
    }

    static Map<Integer, String> loadUnifont(String[] args) throws Exception {
        Path zip = args.length > 0 ? Path.of(args[0]) : null;
        if (zip == null) {
            String appdata = System.getenv("APPDATA");
            Path home = appdata != null ? Path.of(appdata, ".minecraft") : Path.of(System.getProperty("user.home"), ".minecraft");
            zip = home.resolve(Path.of("assets", "objects", "cc", "ccd5ac4767ce0a9c71d1dd62f2dc25449789b5dd"));
        }
        if (!Files.exists(zip)) return null;
        Map<Integer, String> map = new HashMap<>();
        try (ZipFile z = new ZipFile(zip.toFile())) {
            var e = z.stream().filter(x -> x.getName().endsWith(".hex")).findFirst().orElseThrow();
            for (String line : new String(z.getInputStream(e).readAllBytes(), StandardCharsets.US_ASCII).split("\n")) {
                int colon = line.indexOf(':');
                if (colon <= 0) continue;
                try {
                    int c = Integer.parseInt(line.substring(0, colon), 16);
                    if ((c >= 0x1780 && c <= 0x17FF) || (c >= 0x19E0 && c <= 0x19FF)) map.put(c, line.substring(colon + 1).trim());
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return map;
    }

    static void check(int err, String what) {
        if (err != 0) throw new IllegalStateException(what + " failed: FreeType error " + err);
    }
}
