package coolmenu;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Component.literal("Cool Menu"));
    }

    @Override
    protected void init() {
        toggle(0, "Fullbright", () -> CoolMenu.fullbright, () -> CoolMenu.fullbright = !CoolMenu.fullbright);
        toggle(1, "Player Outline", () -> CoolMenu.outline, () -> CoolMenu.outline = !CoolMenu.outline);
        toggle(2, "Camera Lock (players)", () -> CoolMenu.proSkill, () -> CoolMenu.proSkill = !CoolMenu.proSkill);
    }

    private void toggle(int row, String name, java.util.function.BooleanSupplier on, Runnable flip) {
        addRenderableWidget(Button.builder(label(name, on.getAsBoolean()), button -> {
            flip.run();
            button.setMessage(label(name, on.getAsBoolean()));
        }).bounds(width / 2 - 100, height / 2 - 36 + row * 24, 200, 20).build());
    }

    private static Component label(String name, boolean on) {
        return Component.literal(name + ": " + (on ? "ON" : "OFF"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
