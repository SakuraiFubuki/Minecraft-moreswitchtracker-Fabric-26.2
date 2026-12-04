package com.heishandashu.moreswitches.client.mixin;

import com.heishandashu.moreswitches.quiet.QuietRules;
import net.minecraft.server.packs.repository.PackCompatibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
    targets = {"net.minecraft.client.gui.screens.packs.PackSelectionModel$EntryBase"}
)
public class MixinPackSelectionEntry {
    @Inject(
        method = {"getCompatibility"},
        at = {@At("HEAD")},
        cancellable = true,
        require = 1
    )
    private void moreswitches$reportCompatible(CallbackInfoReturnable<PackCompatibility> cir) {
        if (QuietRules.skipResourcePackWarning()) {
            cir.setReturnValue(PackCompatibility.COMPATIBLE);
        }
    }
}
