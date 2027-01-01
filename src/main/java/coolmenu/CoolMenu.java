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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

public class CoolMenu implements ClientModInitializer {
    public static boolean fullbright, outline, playerOutline, proSkill, mobAura;
    public static boolean playerLock, playerAura;

    private static int mobReadyTicks;
    private static int playerReadyTicks;

    public static boolean crits = true;
    public static boolean playerCrits = true;
    public static int color = 0;
    public static int playerColor = 2;
    public static final int[] COLORS = {0x55FF99, 0xFF5577, 0x55AAFF, 0xFFDD55, 0xFFFFFF};
    public static final String[] COLOR_NAMES = {"Green", "Red", "Blue", "Yellow", "White"};
    private static boolean addedVision;

    // Keep all combat/ESP modules restricted to a private, non-LAN singleplayer world.
    public static boolean allowed() {
        Minecraft mc = Minecraft.getInstance();
        return mc.getSingleplayerServer() != null && !mc.getSingleplayerServer().isPublished();
    }

    @Override
    public void onInitializeClient() {
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Open Nightfall", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen) mc.setScreen(new MainMenu());
            while (key.consumeClick()) mc.setScreen(new MenuScreen());
            if (mc.player == null || mc.level == null) {
                addedVision = false;
                mobReadyTicks = 0;
                playerReadyTicks = 0;
                return;
            }
            if (fullbright && allowed()) {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
                addedVision = true;
            } else if (addedVision) {
                mc.player.removeEffect(MobEffects.NIGHT_VISION);
                addedVision = false;
            }

            if (mc.screen == null && allowed()) {
                if (proSkill) aimAtMob(mc);
                if (playerLock) aimAtPlayer(mc);
                if (mobAura) auraTick(mc);
                if (playerAura) playerAuraTick(mc);
            }
        });
    }

    // Hostile mobs only. Jumps, waits for a full sword charge, hits while falling (critical).
    private static void auraTick(Minecraft mc) {
        var player = mc.player;
        double reach = player.entityInteractionRange();
        LivingEntity target = null;
        double best = reach * reach;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof Enemy) || !(e instanceof LivingEntity living) || !living.isAlive()) continue;
            double d = e.getBoundingBox().distanceToSqr(player.getEyePosition());
            if (d <= best && player.hasLineOfSight(e)) {
                target = living;
                best = d;
            }
        }
        float charge = player.getAttackStrengthScale(0.0f);
        mobReadyTicks = charge >= 1.0f ? mobReadyTicks + 1 : 0;
        if (target == null) return;

        player.setSprinting(false);
        if (!crits) {
            if (mobReadyTicks >= 2) {
                mc.gameMode.attack(player, target);
                player.swing(InteractionHand.MAIN_HAND);
                mobReadyTicks = 0;
            }
        } else if (player.onGround()) {
            if (charge >= 0.6f) player.jumpFromGround();
        } else if (mobReadyTicks >= 2 && player.getDeltaMovement().y < 0 && player.fallDistance > 0
                && !player.isInWater() && !player.onClimbable()) {
            mc.gameMode.attack(player, target);
            player.swing(InteractionHand.MAIN_HAND);
            mobReadyTicks = 0;
        }
    }

    // Player-only copy of Mob Aura. The local player is never selected as a target.
    private static void playerAuraTick(Minecraft mc) {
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
        playerReadyTicks = charge >= 1.0f ? playerReadyTicks + 1 : 0;
        if (target == null) return;

        player.setSprinting(false);
        if (!playerCrits) {
            if (playerReadyTicks >= 2) {
                mc.gameMode.attack(player, target);
                player.swing(InteractionHand.MAIN_HAND);
                playerReadyTicks = 0;
            }
        } else if (player.onGround()) {
            if (charge >= 0.6f) player.jumpFromGround();
        } else if (playerReadyTicks >= 2 && player.getDeltaMovement().y < 0 && player.fallDistance > 0
                && !player.isInWater() && !player.onClimbable()) {
            mc.gameMode.attack(player, target);
            player.swing(InteractionHand.MAIN_HAND);
            playerReadyTicks = 0;
        }
    }

    // Closest visible hostile mob within 20 blocks.
    private static void aimAtMob(Minecraft mc) {
        Entity best = null;
        double bestDistance = 20 * 20;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof Enemy) || !(e instanceof LivingEntity living) || !living.isAlive()) continue;
            double d = mc.player.distanceToSqr(e);
            if (d < bestDistance && mc.player.hasLineOfSight(e)) {
                best = e;
                bestDistance = d;
            }
        }
        if (best != null) mc.player.lookAt(EntityAnchorArgument.Anchor.EYES, best.getEyePosition());
    }

    // Closest visible other player within 20 blocks.
    private static void aimAtPlayer(Minecraft mc) {
        Player best = null;
        double bestDistance = 20 * 20;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof Player other) || other == mc.player || !other.isAlive()) continue;
            double d = mc.player.distanceToSqr(e);
            if (d < bestDistance && mc.player.hasLineOfSight(e)) {
                best = other;
                bestDistance = d;
            }
        }
        if (best != null) mc.player.lookAt(EntityAnchorArgument.Anchor.EYES, best.getEyePosition());
    }
}
