package io.github.mortuusars.exposure.neoforge.mixin;

import io.github.mortuusars.exposure.client.viewfinder.ViewfinderInterface;
import net.neoforged.neoforge.client.extensions.IKeyMappingExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IKeyMappingExtension.class)
public interface KeyMappingExtensionNeoForgeMixin {
    @Inject(method = "isConflictContextAndModifierActive", at = @At("HEAD"), cancellable = true)
    private void modify(CallbackInfoReturnable<Boolean> cir) {
        //TODO: Test, don't remember what that was for
        if (ViewfinderInterface.getCurrent() instanceof ViewfinderInterface viewfinder &&
            viewfinder.getControlsScreen() != null) {
            cir.setReturnValue(true);
        }

//        if (CameraClient.viewfinder() != null
//                && CameraClient.viewfinder().controlsScreen().map(screen -> screen == Minecrft.get().screen).orElse(false)) {
//        }
    }
}