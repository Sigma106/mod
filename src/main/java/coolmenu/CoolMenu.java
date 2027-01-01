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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;

public class CoolMenu implements ClientModInitializer {
    public static boolean fullbright, outline, proSkill;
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
            if (proSkill && allowed() && mc.screen == null) aimAtMob(mc);
        });
    }

    // Closest visible hostile mob within 20 blocks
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
}
