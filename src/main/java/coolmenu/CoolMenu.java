package coolmenu;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class CoolMenu implements ClientModInitializer {
    public static boolean fullbright, outline, playerLock, playerAura;
    private static boolean addedVision;
    private static boolean auraJumpReleasePending;
    private static boolean auraJumpWasDown;

    // Fullbright is kept local-world-only. Player features can run in multiplayer.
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

            // Restore the jump key after one normal game tick of simulated key-down.
            releaseAuraJumpKey(mc);

            if (mc.player == null || mc.level == null) {
                addedVision = false;
                auraJumpReleasePending = false;
                return;
            }

            if (fullbright && allowed()) {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
                addedVision = true;
            } else if (addedVision) {
                mc.player.removeEffect(MobEffects.NIGHT_VISION);
                addedVision = false;
            }

            if (mc.screen != null || (!playerLock && !playerAura)) return;

            // Both features use the same visible, smooth camera tracking.
            Player target = findTarget(mc, 20.0);
            if (target == null) return;

            rotateCameraToward(mc, target);
            if (playerAura) auraTick(mc, target);
        });
    }

    /** Finds the nearest visible player other than the local player. */
    private static Player findTarget(Minecraft mc, double maxDistance) {
        Player localPlayer = mc.player;
        Player best = null;
        double bestDistance = maxDistance * maxDistance;

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Player other) || other == localPlayer || !other.isAlive()) continue;

            double distance = entity.getBoundingBox().distanceToSqr(localPlayer.getEyePosition());
            if (distance <= bestDistance && localPlayer.hasLineOfSight(entity)) {
                best = other;
                bestDistance = distance;
            }
        }
        return best;
    }

    /**
     * Turns the actual local-player camera toward the target at a fixed, visible rate.
     * This is ordinary camera movement, not an attempt to conceal automated input.
     */
    private static void rotateCameraToward(Minecraft mc, Player target) {
        Player player = mc.player;
        Vec3 lookVector = target.getEyePosition().subtract(player.getEyePosition());
        double horizontalDistance = Math.sqrt(lookVector.x * lookVector.x + lookVector.z * lookVector.z);

        float desiredYaw = (float) (Math.atan2(lookVector.z, lookVector.x) * (180.0 / Math.PI)) - 90.0f;
        float desiredPitch = (float) -(Math.atan2(lookVector.y, horizontalDistance) * (180.0 / Math.PI));

        // Fixed turn rates keep movement smooth and predictable.
        float yaw = approachDegrees(player.getYRot(), desiredYaw, 10.0f);
        float pitch = approach(player.getXRot(), desiredPitch, 8.0f);
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.setYHeadRot(yaw);
    }

    private static float approachDegrees(float current, float target, float maxStep) {
        float difference = wrapDegrees(target - current);
        return current + clamp(difference, -maxStep, maxStep);
    }

    private static float approach(float current, float target, float maxStep) {
        return current + clamp(target - current, -maxStep, maxStep);
    }

    private static float wrapDegrees(float degrees) {
        float wrapped = degrees % 360.0f;
        if (wrapped >= 180.0f) wrapped -= 360.0f;
        if (wrapped < -180.0f) wrapped += 360.0f;
        return wrapped;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Uses the regular Minecraft attack key mapping. Vanilla handles the attack,
     * hit validation, swing animation, and packet; there is no direct attack call.
     */
    private static void auraTick(Minecraft mc, Player target) {
        Player player = mc.player;
        double reach = player.entityInteractionRange();
        double distanceToTarget = target.getBoundingBox().distanceToSqr(player.getEyePosition());
        boolean inReach = distanceToTarget <= reach * reach;
        boolean aimedAtTarget = isCameraAligned(player, target);

        if (!inReach || !aimedAtTarget) return;

        player.setSprinting(false);
        float attackCharge = player.getAttackStrengthScale(0.0f);

        // Press the normal Space binding for one game tick. Vanilla performs the jump.
        if (player.onGround() && attackCharge >= 1.0f && !player.isInWater()
                && !player.isPassenger() && !player.isFallFlying()) {
            pressAuraJumpKey(mc);
            return;
        }

        // Queue a normal left-click only while falling and when the crosshair is on this player.
        // Vanilla's regular attack handling then decides whether the hit is valid.
        if (!player.onGround() && player.getDeltaMovement().y < 0.0
                && player.fallDistance > 0.0f && !player.isInWater() && !player.onClimbable()
                && mc.crosshairPickEntity == target && attackCharge >= 1.0f) {
            KeyMapping.click(mc.options.keyAttack.getDefaultKey());
        }
    }

    private static boolean isCameraAligned(Player player, Player target) {
        Vec3 toTarget = target.getEyePosition().subtract(player.getEyePosition());
        double horizontal = Math.sqrt(toTarget.x * toTarget.x + toTarget.z * toTarget.z);
        float desiredYaw = (float) (Math.atan2(toTarget.z, toTarget.x) * (180.0 / Math.PI)) - 90.0f;
        float desiredPitch = (float) -(Math.atan2(toTarget.y, horizontal) * (180.0 / Math.PI));

        return Math.abs(wrapDegrees(desiredYaw - player.getYRot())) <= 2.0f
                && Math.abs(desiredPitch - player.getXRot()) <= 2.0f;
    }

    private static void pressAuraJumpKey(Minecraft mc) {
        if (auraJumpReleasePending) return;
        auraJumpWasDown = mc.options.keyJump.isDown();
        mc.options.keyJump.setDown(true);
        auraJumpReleasePending = true;
    }

    private static void releaseAuraJumpKey(Minecraft mc) {
        if (!auraJumpReleasePending) return;
        mc.options.keyJump.setDown(auraJumpWasDown);
        auraJumpReleasePending = false;
    }
}
