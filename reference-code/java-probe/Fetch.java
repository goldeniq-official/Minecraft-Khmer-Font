// Fetch.java - downloads the exact libraries the probe needs into ./lib and checks every SHA-1.
// Run:  java Fetch.java
// Author: Chhit Sungchhay (GoldenIQ). Copyright (c) 2026 Chhit Sungchhay. All rights reserved; see LICENSE.md in the repository root.
//
// Every file except one comes from libraries.minecraft.net with the SHA-1 that Minecraft: Java Edition 26.2's version
// manifest pins (release 2026-06-16), i.e. the very files the game itself downloads. The one exception is LWJGL's HarfBuzz
// Java bindings (Maven Central): Java classes only, no native code of theirs is used (see README).

import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;

public class Fetch {
    static final String MC = "https://libraries.minecraft.net/";

    public static void main(String[] args) throws Exception {
        String os = System.getProperty("os.name").toLowerCase(), arch = System.getProperty("os.arch").toLowerCase();
        boolean arm = arch.contains("aarch64") || arch.contains("arm64");
        String natives = os.contains("win") ? (arm ? "natives-windows-arm64" : "natives-windows")
                : os.contains("mac") ? (arm ? "natives-macos-arm64" : "natives-macos") : "natives-linux";

        // SHA-1 of each platform's natives, as pinned by the 26.2 manifest
        Map<String, String> ftNatives = Map.of(
                "natives-windows", "c9d78fd1df6e7ff7eff4db0126786755a6a19cd9",
                "natives-windows-arm64", "c97ff519f79011208e5fb8be9bed7743d3b6da51",
                "natives-linux", "0a6df23d807a883883eda82941b7d0dc31813259",
                "natives-macos", "5491169c04d6fd9088d7c0e1efa58820ad26d303",
                "natives-macos-arm64", "8f1c52741cbb1ba5f5a9af7ec122dea7e3f68946");
        Map<String, String> coreNatives = Map.of(
                "natives-windows", "96a217f0428ab73487f114a54179a4f41e851a04",
                "natives-windows-arm64", "d1d3a7052da47ccde2a5fdf3a1bd45d801c3157c",
                "natives-linux", "2734e106bd95db49fe0da8cf8bf7fd96475c436c",
                "natives-macos", "b034fd9a67cb8646c01af7efcefcb93be835542b",
                "natives-macos-arm64", "b4cbdef4818abd714ee66985344c0949fd1cd6d6");

        Map<String, String> files = new LinkedHashMap<>();   // url -> expected SHA-1
        files.put(MC + "com/ibm/icu/icu4j/78.3/icu4j-78.3.jar", "6a851a53bb1f25689fc418dcc8935b0d93580adf");
        files.put(MC + "org/lwjgl/lwjgl/3.4.1/lwjgl-3.4.1-unsafe.jar", "129e06a04f93992cb2a45172435b21fc4b60dd7d");
        files.put(MC + "org/lwjgl/lwjgl/3.4.1/lwjgl-3.4.1-" + natives + ".jar", coreNatives.get(natives));
        files.put(MC + "org/lwjgl/lwjgl-freetype/3.4.1-mojang-2.15.0.3/lwjgl-freetype-3.4.1-mojang-2.15.0.3.jar",
                "adc701da456af7e4efd08385e55428ce986739e8");
        files.put(MC + "org/lwjgl/lwjgl-freetype/3.4.1-mojang-2.15.0.3/lwjgl-freetype-3.4.1-mojang-2.15.0.3-" + natives + ".jar",
                ftNatives.get(natives));
        files.put("https://repo1.maven.org/maven2/org/lwjgl/lwjgl-harfbuzz/3.4.1/lwjgl-harfbuzz-3.4.1.jar",
                "8d6c7765bd311f072bd28f6365d2ffac46a5fb83");

        Path lib = Path.of("lib");
        Files.createDirectories(lib);
        for (var e : files.entrySet()) {
            String url = e.getKey();
            Path out = lib.resolve(url.substring(url.lastIndexOf('/') + 1));
            if (!Files.exists(out)) {
                System.out.println("download " + url);
                try (InputStream in = URI.create(url).toURL().openStream()) {
                    Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
                }
            }
            String sha1 = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(Files.readAllBytes(out)));
            if (!sha1.equals(e.getValue()))
                throw new IllegalStateException(out + ": SHA-1 " + sha1 + " is not the expected " + e.getValue() + " (delete it and retry)");
            System.out.println("ok  " + out.getFileName() + "  sha1=" + sha1);
        }
    }
}
