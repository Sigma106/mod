package coolmenu.mixin;

import coolmenu.CoolMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class GlowMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void coolmenu$glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        // Other players only, never mobs or the local player.
        if (CoolMenu.outline && entity instanceof Player player
                && player != Minecraft.getInstance().player) cir.setReturnValue(true);
    }
}
