import java.awt.*;
import java.awt.font.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Bedrock Edition 1.26.65, Ore UI (Create New World, window 2560 x 1459): two lines as the game draws them today (screenshot), each followed by the proposal:
 *  Khmer 15% and 30% larger, Noto Sans Khmer Medium, on the Latin baseline.
 *  Args: the original screenshot (not included; evidence/bedrock-1.26.65-km_KH-ore-ui.png is its 1:1 crop at 975, 88),
 *  Content/data/gui/dist/hbui/fonts/Minecraft-Seven-*.otf, Noto Sans Khmer Medium (wght 500 instance of google/fonts ofl/notosanskhmer), output PNG. */
public class OreSize {
    static final int K = 2;

    public static void main(String[] a) throws Exception {
        BufferedImage shot = ImageIO.read(new File(a[0]));
        Font seven = Font.createFont(Font.TRUETYPE_FONT, new File(a[1]));
        Font khmer = Font.createFont(Font.TRUETYPE_FONT, new File(a[2]));
        // Measured: button text 24 px (Latin x-height 12, Khmer base 13); description text ~17 px (Khmer base 10).
        String[] btn = {"បង្កើត ", "Realm", " សាកល្បងឥតគិតថ្លៃ"};
        String[] desc = {"រុករកពិភពអាថ៌កំបាំង ដែលអ្នកសាងសង់ ប្រមូល ផលិត និងប្រយុទ្ធនឹងបិសាច។"};
        Color purple = new Color(115, 69, 229), grey = new Color(72, 73, 74), light = new Color(208, 209, 212);
        BufferedImage b0 = new BufferedImage(556, 46, BufferedImage.TYPE_INT_RGB), d0 = new BufferedImage(780, 34, BufferedImage.TYPE_INT_RGB);
        Graphics2D q = b0.createGraphics(); q.setColor(purple); q.fillRect(0, 0, 556, 46); q.drawImage(shot.getSubimage(362, 535, 556, 40), 0, 0, null); q.dispose();
        q = d0.createGraphics(); q.setColor(grey); q.fillRect(0, 0, 780, 34); q.drawImage(shot.getSubimage(1005, 383, 640, 30), 0, 2, null); q.dispose();
        Object[][] rows = {
            {"A  Today: Khmer base 13 px = 1.08 x Latin x-height (12 px); Latin capital R = 17 px", b0},
            {"B  Khmer 15% larger: base 15 px, Medium weight, Latin baseline", draw(seven, khmer, btn, 24f, 15, 556, 46, 28, purple, Color.WHITE)},
            {"C  Khmer 30% larger: base 17 px = Latin capital R, Medium weight", draw(seven, khmer, btn, 24f, 17, 556, 46, 28, purple, Color.WHITE)},
            {"A  Today: description, Khmer base 10 px", d0},
            {"B  Description 15% larger: base 11.5 px, Medium", draw(seven, khmer, desc, 17f, 11.5, 780, 34, 22, grey, light)},
            {"C  Description 30% larger: base 13 px, Medium", draw(seven, khmer, desc, 17f, 13, 780, 34, 23, grey, light)},
        };
        int cap = 30, w = 780 * K, h = 0;
        for (Object[] r : rows) h += cap + ((BufferedImage) r[1]).getHeight() * K + 8;
        BufferedImage o = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = o.createGraphics();
        g.setColor(new Color(0x1e1e1e)); g.fillRect(0, 0, w, h);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int y = 0;
        for (Object[] r : rows) {
            BufferedImage p = (BufferedImage) r[1];
            g.setColor(new Color(0xdddddd)); g.setFont(new Font("Segoe UI", Font.PLAIN, 18)); g.drawString((String) r[0], 8, y + 21);
            g.drawImage(p, 0, y + cap, p.getWidth() * K, p.getHeight() * K, null);
            y += cap + p.getHeight() * K + 8;
        }
        ImageIO.write(o, "png", new File(a[3]));
    }

    /** Khmer runs in the Khmer font sized so its base letters (0.586 em) are ratio px tall; Latin runs in Minecraft Seven at px. */
    static BufferedImage draw(Font seven, Font khmer, String[] parts, float px, double ratio, int w, int h, float base, Color bg, Color fg) {
        BufferedImage p = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = p.createGraphics();
        g.setColor(bg); g.fillRect(0, 0, w, h);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setColor(fg);
        Font fk = khmer.deriveFont((float) (ratio / 0.586)), fl = seven.deriveFont(px);
        FontRenderContext frc = g.getFontRenderContext();
        TextLayout[] t = new TextLayout[parts.length];
        float total = 0;
        for (int j = 0; j < parts.length; j++) {
            t[j] = new TextLayout(parts[j], parts[j].matches("[ -~]+") ? fl : fk, frc);
            total += t[j].getAdvance();
        }
        float x = parts.length > 1 ? (w - total) / 2 : 6;
        for (TextLayout l : t) { l.draw(g, x, base); x += l.getAdvance(); }
        g.dispose();
        return p;
    }
}
