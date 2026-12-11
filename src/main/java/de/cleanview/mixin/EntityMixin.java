package de.cleanview.mixin;

import de.cleanview.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    /** Blendet das Feuer-Overlay für den eigenen Spieler aus. */
    @Inject(method = "isOnFire", at = @At("HEAD"), cancellable = true)
    private void cleanview$noFire(CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && (Object) this == mc.player && Config.on("fire")) {
            cir.setReturnValue(false);
        }
    }
}
