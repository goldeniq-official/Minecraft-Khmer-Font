package com.goldeniq.khmertext.gametest;

import com.goldeniq.khmertext.KhmerClusters;
import com.goldeniq.khmertext.KhmerLines;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.BitSet;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.components.Whence;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

/**
 * Runs the real game with the mod and the Khmer language pack: checks measuring, wrapping and editing, and takes a
 * screenshot of each place Khmer is drawn. ./gradlew runClientGameTest
 */
public final class KhmerGameTest implements FabricClientGameTest {
    private static final String WORDS = "ខ្ញុំចូលចិត្តសាងសង់ផ្ទះនៅក្នុងពិភពថ្មីជាមួយមិត្តភក្ដិរបស់ខ្ញុំជារៀងរាល់ថ្ងៃ";

    @Override public void runTest(ClientGameTestContext t) {
        t.runOnClient(KhmerGameTest::checkText);

        language(t, "en_us");
        guiScale(t, 2);
        t.takeScreenshot("en-title");
        t.clickScreenButton("menu.options");
        t.takeScreenshot("en-options");
        t.clickScreenButton("gui.done");

        language(t, "km_kh");
        for (int scale = 1; scale <= 4; scale++) {
            guiScale(t, scale);
            t.takeScreenshot("km-title-scale-" + scale);
        }
        guiScale(t, 3);
        t.clickScreenButton("menu.options");
        t.takeScreenshot("km-options");
        t.clickScreenButton("options.video");
        t.takeScreenshot("km-video-settings");
        t.clickScreenButton("gui.done");
        t.clickScreenButton("gui.done");

        try (TestSingleplayerContext world = t.worldBuilder().create()) {
            var server = world.getServer();
            server.runCommand("gamerule show_advancement_messages false");
            server.runCommand("bossbar add khmertext:test \"ព្រះរាជាណាចក្រកម្ពុជា\"");
            server.runCommand("bossbar set khmertext:test players @a");
            server.runCommand("scoreboard objectives add khmer dummy \"ពិន្ទុក្រុម\"");
            server.runCommand("scoreboard objectives setdisplay sidebar khmer");
            server.runCommand("scoreboard players set ស្ត្រី khmer 12");
            server.runCommand("tellraw @a [{text:\"ភាសាខ្មែរ \",color:\"gold\"},{text:\"ដិតខ្មៅ \",bold:true},{text:\"ទ្រេត \",italic:true},{text:\"គូសក្រោម\",underlined:true},{text:\" ឆូត\",strikethrough:true}]");
            server.runCommand("tellraw @a {text:\"" + WORDS + WORDS + "\"}");
            server.runCommand("tellraw @a {text:\"Minecraft ១២៣ ខ្ញុំចូលចិត្តសាងសង់ផ្ទះ។ \u17F0\u17F1 \u19E0\"}");
            t.waitTicks(10);
            t.getInput().pressKey(InputConstants.KEY_T);
            t.waitTicks(2);
            t.getInput().typeChars("សួស្ដី ក្រុមហ៊ុន");
            t.getInput().pressKey(InputConstants.KEY_LEFT);
            t.waitTicks(2);
            t.takeScreenshot("km-chat");
            t.getInput().pressKey(InputConstants.KEY_ESCAPE);

            server.runCommand("execute as @p at @s run setblock ~ ~ ~2 oak_sign[rotation=8]{front_text:{messages:[\"សូមស្វាគមន៍\",\"ភូមិស្ត្រី\",\"ក្រុមហ៊ុន\",\"កម្ពុជា\"],has_glowing_text:1b,color:\"yellow\"}}");
            server.runCommand("execute as @p at @s run tp @s ~ ~ ~0.6 0 42");
            t.waitTicks(20);
            t.takeScreenshot("km-sign-glowing");

            t.setScreen(() -> new BookViewScreen(new BookViewScreen.BookAccess(List.of(Component.literal(WORDS + "។ " + WORDS + "។")))));
            t.waitTicks(2);
            t.takeScreenshot("km-book");
            t.setScreen(() -> null);
        }
        if (KhmerClusters.hasFailed()) throw new AssertionError("the mod logged a failure");
    }

    /** Measuring, wrapping and editing, on the game's own classes. */
    private static void checkText(Minecraft mc) {
        var splitter = mc.font.getSplitter();
        check(splitter.stringWidth("ខ្មែ") == splitter.stringWidth(Component.literal("ខ្មែ")), "one width for one text");
        check(splitter.stringWidth("ខ្មែ") < splitter.stringWidth("ខ") * 2, "a syllable is measured as it is drawn");

        // every width: no letter lost or added, and each line ends where a word does if any word end fitted
        BitSet words = KhmerLines.breaks(WORDS);
        for (int width = 40; width <= 300; width++) {
            int at = 0;
            StringBuilder all = new StringBuilder();
            for (var line : splitter.splitLines(Component.literal(WORDS), width, Style.EMPTY)) {
                String s = text(line);
                all.append(s);
                at += s.length();
                check(at == WORDS.length() || words.get(at), "at width " + width + " a line ends inside a word: " + s);
                check(splitter.stringWidth(s) <= width, "at width " + width + " a line is too long: " + s);
            }
            check(all.toString().equals(WORDS), "at width " + width + " the lines are not the text: " + all);
            StringBuilder plain = new StringBuilder();
            splitter.splitLines(WORDS, width, Style.EMPTY, false, (style, from, to) -> plain.append(WORDS, from, to));
            check(plain.toString().equals(WORDS), "plain text at width " + width + ": " + plain);
        }
        check(text(splitter.splitLines(Component.literal("one two three"), 30, Style.EMPTY).get(0)).equals("one"), "English still breaks at spaces");

        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) splitter.splitLines(Component.literal(WORDS + WORDS), 150, Style.EMPTY);
        System.out.println("Khmer Text: wrapping " + WORDS.length() * 2 + " letters takes " + (System.nanoTime() - start) / 1_000_000 + " microseconds");

        EditBox line = new EditBox(mc.font, 200, 20, Component.empty());
        line.setValue("កស្ត្រី");
        line.moveCursor(-1, false);
        check(line.getCursorPosition() == 1, "one arrow key, one syllable");
        line.moveCursorToEnd(false);
        line.deleteChars(-1);
        check(line.getValue().equals("ក"), "Backspace removes one syllable");

        MultilineTextField book = new MultilineTextField(mc.font, 114);
        book.setValue("កស្ត្រី");
        book.seekCursor(Whence.RELATIVE, -1);
        check(book.cursor() == 1, "in a book too: " + book.cursor());
        book.seekCursor(Whence.RELATIVE, 1);
        check(book.cursor() == 7, "and back");
        book.deleteText(-1);
        check(book.value().equals("ក"), "Backspace in a book");
        book.setValue("abc");
        book.seekCursor(Whence.RELATIVE, -1);
        check(book.cursor() == 2, "English steps one letter");
    }

    private static String text(FormattedText line) {
        StringBuilder out = new StringBuilder();
        line.visitWithoutResult(part -> { out.append(part); return Optional.empty(); });
        return out.toString();
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }

    private static void language(ClientGameTestContext t, String code) {
        var done = t.computeOnClient(mc -> {
            mc.options.languageCode = code;
            mc.getLanguageManager().setSelected(code);
            return mc.reloadResourcePacks();
        });
        t.waitFor(mc -> done.isDone() && mc.gui.overlay() == null);
        t.waitTicks(5);
    }

    private static void guiScale(ClientGameTestContext t, int scale) {
        t.runOnClient(mc -> { mc.options.guiScale().set(scale); mc.resizeGui(); });
        t.waitTicks(3);
    }
}
