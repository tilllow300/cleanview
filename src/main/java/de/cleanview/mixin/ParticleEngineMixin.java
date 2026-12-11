package de.cleanview.mixin;

import de.cleanview.Config;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void cleanview$filter(ParticleOptions options, double x, double y, double z,
                                  double xs, double ys, double zs,
                                  CallbackInfoReturnable<Particle> cir) {
        if (Config.blocksParticle(options.getType())) {
            cir.setReturnValue(null);
        }
    }
}
