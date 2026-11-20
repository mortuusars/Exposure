package io.github.mortuusars.exposure.mixin.telescope_stand;

import io.github.mortuusars.exposure.client.input.Mouse;
import io.github.mortuusars.exposure.world.entity.stand.TelescopeStand;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @SuppressWarnings("ModifyVariableMayUseName")
    @ModifyVariable(method = "tickFov", at = @At(value = "STORE", ordinal = 0))
    private float changeFovModifier(float f) {
        if (Mouse.getControlledStand() instanceof TelescopeStand) {
            return 0.1f;
        }
        return f;
    }
}
