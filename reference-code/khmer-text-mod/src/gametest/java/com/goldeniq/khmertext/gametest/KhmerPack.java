package com.goldeniq.khmertext.gametest;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

/** Turns on the repository's own Khmer language pack for the in-game test. */
public final class KhmerPack implements ClientModInitializer {
    @Override public void onInitializeClient() {
        if (!ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath("khmertext-gametest", "khmer"),
                FabricLoader.getInstance().getModContainer("khmertext-gametest").orElseThrow(), PackActivationType.ALWAYS_ENABLED))
            throw new IllegalStateException("the Khmer language pack did not load");
    }
}
