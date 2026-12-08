package com.goldeniq.khmertext.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.goldeniq.khmertext.KhmerClusters;
import com.goldeniq.khmertext.KhmerGlyph;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.UnbakedGlyph;
import net.minecraft.client.gui.font.FontSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** a Khmer syllable code (KhmerClusters) is answered with that syllable's shaped glyph, in every font. */
@Mixin(FontSet.class)
public abstract class FontSetMixin {
    @WrapOperation(method = "computeGlyphInfo(I)Lnet/minecraft/client/gui/font/FontSet$SelectedGlyphs;",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/font/GlyphProvider;getGlyph(I)Lcom/mojang/blaze3d/font/UnbakedGlyph;"))
    private UnbakedGlyph khmertext$khmerSyllable(GlyphProvider font, int codePoint, Operation<UnbakedGlyph> original) {
        UnbakedGlyph g = original.call(font, codePoint);
        return g == null && codePoint >= KhmerClusters.FIRST && KhmerClusters.isCode(codePoint) ? KhmerGlyph.of(codePoint) : g;
    }
}
