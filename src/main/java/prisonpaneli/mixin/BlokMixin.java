package prisonpaneli.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import prisonpaneli.PrisonPaneli;

/** Sunucunun "bu blok artık hava" bildirimlerini sayar; hiçbir şeyi değiştirmez. */
@Mixin(ClientLevel.class)
abstract class BlokMixin {
    @Inject(method = "setServerVerifiedBlockState", at = @At("HEAD"))
    private void prisonpaneli$say(BlockPos p, BlockState yeni, int f, CallbackInfo ci) {
        if (yeni.isAir() && !((ClientLevel) (Object) this).getBlockState(p).isAir()) PrisonPaneli.blokKirildi();
    }
}
