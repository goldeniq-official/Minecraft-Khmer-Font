import java.awt.*;
import java.awt.font.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Bedrock Edition 1.26.65, Ore UI (Create New World, window 2560 x 1459): a button and a description line as the game draws
 *  them today (rows A), then with Khmer 15 % (B) and 30 % (C) larger in Noto Sans Khmer Medium, on the Latin baseline.
 *  Every row's text is centred on its ink in the same panel (the game's own button, cut from the screenshot, or a flat
 *  description panel), placed at the output's 2x scale so the centre is exact. Rows A keep the game's pixels, moved as one block.
 *  Args: the original screenshot (not included; evidence/bedrock-1.26.65-km_KH-ore-ui.png is its 1:1 crop at 975, 88),
 *  Content/data/gui/dist/hbui/fonts/Minecraft-Seven-*.otf, Noto Sans Khmer Medium (wght 500 instance of google/fonts
 *  ofl/notosanskhmer), output PNG. */
public class OreSize {
    static final int K = 2, W = 700, PAD = 12, CAP = 16;
    static final Color PURPLE = new Color(115, 69, 229), GREY = new Color(72, 73, 74), LIGHT = new Color(208, 209, 212);
    static final Rectangle BUTTON = new Rectangle(360, 523, 562, 72);     // the whole button: dark rim, light top edge, face, depth
    static final Rectangle FACE = new Rectangle(6, 6, 550, 54);           // its flat purple face (366-915, 529-582), inside BUTTON
    static final Rectangle BTN_TEXT = new Rectangle(470, 536, 340, 44);   // today's button text, on the face
    static final Rectangle DESC_TEXT = new Rectangle(1005, 383, 660, 30); // today's description line, on grey
    static final Dimension DESC = new Dimension(680, 40);

    public static void main(String[] a) throws Exception {
        BufferedImage shot = ImageIO.read(new File(a[0]));
        Font seven = Font.createFont(Font.TRUETYPE_FONT, new File(a[1]));
        Font khmer = Font.createFont(Font.TRUETYPE_FONT, new File(a[2]));
        String[] btn = {"បង្កើត ", "Realm", " សាកល្បងឥតគិតថ្លៃ"};
        String[] desc = {"រុករកពិភពអាថ៌កំបាំង ដែលអ្នកសាងសង់ ប្រមូល ផលិត និងប្រយុទ្ធនឹងបិសាច។"};
        // Measured today: button text 24 px (Latin x-height 12, capital 17, Khmer base 13); description Khmer base 10.
        Object[][] rows = {
            {"A  Today: Khmer base 13 px = 1.08 × Latin x-height (12 px); Latin capital R = 17 px", button(shot, sub(shot, BTN_TEXT))},
            {"B  Khmer 15 % larger: base 15 px, Medium weight, Latin baseline", button(shot, text(seven, khmer, btn, 24f, 15, PURPLE, Color.WHITE))},
            {"C  Khmer 30 % larger: base 17 px = Latin capital R, Medium weight", button(shot, text(seven, khmer, btn, 24f, 17, PURPLE, Color.WHITE))},
            {"A  Today: description, Khmer base 10 px", flat(sub(shot, DESC_TEXT))},
            {"B  Description 15 % larger: base 11.5 px, Medium", flat(text(seven, khmer, desc, 17f, 11.5, GREY, LIGHT))},
            {"C  Description 30 % larger: base 13 px, Medium", flat(text(seven, khmer, desc, 17f, 13, GREY, LIGHT))},
        };
        int h = PAD;
        for (Object[] r : rows) h += CAP + 8 + ((BufferedImage) r[1]).getHeight() + PAD;
        BufferedImage o = new BufferedImage(W * K, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = o.createGraphics();
        g.setColor(new Color(0x1e1e1e)); g.fillRect(0, 0, o.getWidth(), h);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        FontMetrics fm = g.getFontMetrics();
        int y = PAD;
        for (Object[] r : rows) {
            BufferedImage p = (BufferedImage) r[1];
            String cap = (String) r[0];
            g.setColor(new Color(0xdddddd));
            g.drawString(cap, (o.getWidth() - fm.stringWidth(cap)) / 2, y + fm.getAscent());
            y += CAP + 8;
            g.drawImage(p, (o.getWidth() - p.getWidth()) / 2, y, null);
            y += p.getHeight() + PAD;
        }
        ImageIO.write(o, "png", new File(a[3]));
    }

    static BufferedImage sub(BufferedImage s, Rectangle r) {
        BufferedImage c = new BufferedImage(r.width, r.height, BufferedImage.TYPE_INT_RGB);
        c.getGraphics().drawImage(s.getSubimage(r.x, r.y, r.width, r.height), 0, 0, null);
        return c;
    }

    /** The game's button with its face cleared, and the text's ink centred on the face. */
    static BufferedImage button(BufferedImage shot, BufferedImage text) {
        BufferedImage b = sub(shot, BUTTON);
        Graphics2D g = b.createGraphics();
        g.setColor(PURPLE); g.fill(FACE);
        return centre(b, text, PURPLE, FACE);
    }

    static BufferedImage flat(BufferedImage text) {
        BufferedImage p = new BufferedImage(DESC.width, DESC.height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = p.createGraphics();
        g.setColor(GREY); g.fillRect(0, 0, DESC.width, DESC.height);
        return centre(p, text, GREY, new Rectangle(DESC));
    }

    /** The panel enlarged K times (nearest-neighbour), with the part of text that differs from bg (its ink box) drawn
     *  K times larger and centred on area. At K = 2 an odd leftover splits into whole output pixels, so the centre is exact. */
    static BufferedImage centre(BufferedImage panel, BufferedImage text, Color bg, Rectangle area) {
        int x0 = text.getWidth(), y0 = text.getHeight(), x1 = -1, y1 = -1;
        for (int y = 0; y < text.getHeight(); y++)
            for (int x = 0; x < text.getWidth(); x++) {
                Color c = new Color(text.getRGB(x, y));
                if (Math.abs(c.getRed() - bg.getRed()) + Math.abs(c.getGreen() - bg.getGreen()) + Math.abs(c.getBlue() - bg.getBlue()) > 24) {
                    x0 = Math.min(x0, x); x1 = Math.max(x1, x); y0 = Math.min(y0, y); y1 = Math.max(y1, y);
                }
            }
        int w = x1 - x0 + 1, h = y1 - y0 + 1;
        if (w > area.width || h > area.height) throw new IllegalStateException("text " + w + "x" + h + " does not fit " + area);
        BufferedImage o = new BufferedImage(panel.getWidth() * K, panel.getHeight() * K, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = o.createGraphics();
        g.drawImage(panel, 0, 0, o.getWidth(), o.getHeight(), null);
        g.drawImage(text.getSubimage(x0, y0, w, h), area.x * K + (area.width - w) * K / 2, area.y * K + (area.height - h) * K / 2, w * K, h * K, null);
        g.dispose();
        return o;
    }

    /** Khmer runs in the Khmer font sized so its base letters (0.586 em) are khBase px tall; Latin runs in Minecraft Seven at px. */
    static BufferedImage text(Font seven, Font khmer, String[] parts, float px, double khBase, Color bg, Color fg) {
        BufferedImage p = new BufferedImage(900, 80, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = p.createGraphics();
        g.setColor(bg); g.fillRect(0, 0, p.getWidth(), p.getHeight());
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setColor(fg);
        Font fk = khmer.deriveFont((float) (khBase / 0.586)), fl = seven.deriveFont(px);
        FontRenderContext frc = g.getFontRenderContext();
        float x = 10;
        for (String s : parts) {
            TextLayout l = new TextLayout(s, s.matches("[ -~]+") ? fl : fk, frc);
            l.draw(g, x, 50);                       // one baseline for every run
            x += l.getAdvance();
        }
        g.dispose();
        return p;
    }
}
