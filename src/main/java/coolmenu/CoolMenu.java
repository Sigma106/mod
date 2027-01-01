package coolmenu;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class CoolMenu implements ClientModInitializer {
    public static boolean fullbright, outline, playerLock, playerAura;
    private static int readyTicks;
    private static boolean addedVision;

    // Singleplayer only: off on servers and on worlds opened to LAN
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
            // Player targeting features are available in multiplayer as well as singleplayer.
            if (playerLock && mc.screen == null) aimAtPlayer(mc);
            if (playerAura && mc.screen == null) auraTick(mc);
        });
    }

    // Other players only. Jumps, waits for a full sword charge, hits while falling (critical).
    // The camera is never touched.
    private static void auraTick(Minecraft mc) {
        var player = mc.player;
        double reach = player.entityInteractionRange();
        Player target = null;
        double best = reach * reach;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof Player other) || other == player || !other.isAlive()) continue;
            double d = e.getBoundingBox().distanceToSqr(player.getEyePosition());
            if (d <= best && player.hasLineOfSight(e)) {
                target = other;
                best = d;
            }
        }
        float charge = player.getAttackStrengthScale(0.0f);
        readyTicks = charge >= 1.0f ? readyTicks + 1 : 0;
        if (target == null) return;

        player.setSprinting(false); // sprinting cancels critical hits
        if (player.onGround()) {
            if (charge >= 0.6f) player.jumpFromGround();
        } else if (readyTicks >= 2 && player.getDeltaMovement().y < 0 && player.fallDistance > 0
                && !player.isInWater() && !player.onClimbable()) {
            mc.gameMode.attack(player, target);
            player.swing(InteractionHand.MAIN_HAND);
            readyTicks = 0;
        }
    }

    // Closest visible other player within 20 blocks
    private static void aimAtPlayer(Minecraft mc) {
        Entity best = null;
        double bestDistance = 20 * 20;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof Player other) || other == mc.player || !other.isAlive()) continue;
            double d = mc.player.distanceToSqr(e);
            if (d < bestDistance && mc.player.hasLineOfSight(e)) {
                best = e;
                bestDistance = d;
            }
        }
        if (best != null) mc.player.lookAt(EntityAnchorArgument.Anchor.EYES, best.getEyePosition());
    }
}
