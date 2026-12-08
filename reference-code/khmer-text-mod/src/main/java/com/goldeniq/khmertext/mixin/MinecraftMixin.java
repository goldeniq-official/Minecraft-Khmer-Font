package com.goldeniq.khmertext.mixin;

import com.goldeniq.khmertext.KhmerGlyph;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.font.FontManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Lets {@link KhmerGlyph#guiScaleChanged} reach the font manager. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin implements KhmerGlyph.FontManagerHolder {
    @Shadow @Final private FontManager fontManager;

    @Override public FontManager khmertext$fontManager() { return fontManager; }
}
