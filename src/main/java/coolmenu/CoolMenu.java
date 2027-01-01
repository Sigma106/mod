package coolmenu;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class CoolMenu implements ClientModInitializer {
    public static boolean fullbright, outline, proSkill;
    private static boolean addedVision;

    // Fullbright remains singleplayer-only: off on servers and LAN-published worlds.
    public static boolean allowed() {
        Minecraft mc = Minecraft.getInstance();
        return mc.getSingleplayerServer() != null && !mc.getSingleplayerServer().isPublished();
    }

    @Override
    public void onInitializeClient() {
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Open Cool Menu", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) mc.setScreen(new MenuScreen());
            if (mc.player == null || mc.level == null) {
                addedVision = false;
                return;
            }
            if (fullbright && allowed()) {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
                addedVision = true;
            } else if (addedVision) {
                mc.player.removeEffect(MobEffects.NIGHT_VISION);
                addedVision = false;
            }

            // Player lock works in multiplayer too; it never targets mobs.
            if (proSkill && mc.screen == null) aimAtPlayer(mc);
        });
    }

    // Closest visible other player within 20 blocks.
    private static void aimAtPlayer(Minecraft mc) {
        Player best = null;
        double bestDistance = 20 * 20;

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Player target)
                    || target == mc.player
                    || !target.isAlive()
                    || target.isSpectator()) {
                continue;
            }

            double distance = mc.player.distanceToSqr(target);
            if (distance < bestDistance && mc.player.hasLineOfSight(target)) {
                best = target;
                bestDistance = distance;
            }
        }

        if (best != null) {
            mc.player.lookAt(EntityAnchorArgument.Anchor.EYES, best.getEyePosition());
        }
    }
}
