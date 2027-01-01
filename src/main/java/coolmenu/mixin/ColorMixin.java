package coolmenu.mixin;

import coolmenu.CoolMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class ColorMixin {
    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void coolmenu$color(CallbackInfoReturnable<Integer> cir) {
        if (!CoolMenu.allowed()) return;
        Entity entity = (Entity) (Object) this;
        if (CoolMenu.outline && entity instanceof Mob) {
            cir.setReturnValue(CoolMenu.COLORS[CoolMenu.color]);
        } else if (CoolMenu.playerOutline && entity instanceof Player
                && entity != Minecraft.getInstance().player) {
            cir.setReturnValue(CoolMenu.COLORS[CoolMenu.playerColor]);
        }
    }
}
