package coolmenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final String[] TITLES = {"Combat", "Render"};
    private static final String[][] MODULES = {{"Player Aura", "Player Lock"}, {"Fullbright", "Player Outline"}};
    private static final int W = 110, H = 18;

    public MenuScreen() {
        super(Component.literal("Cool Menu"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        for (int c = 0; c < TITLES.length; c++) {
            int x = 20 + c * (W + 10), y = 20;
            g.fill(x, y, x + W, y + H, 0xFF913DE2);
            g.drawCenteredString(font, TITLES[c], x + W / 2, y + 5, 0xFFFFFFFF);
            for (String name : MODULES[c]) {
                y += H;
                boolean hover = mouseX >= x && mouseX < x + W && mouseY >= y && mouseY < y + H;
                g.fill(x, y, x + W, y + H, hover ? 0xF0303030 : 0xE0141414);
                if (on(name)) g.fill(x, y, x + 2, y + H, 0xFF913DE2);
                g.drawString(font, name, x + 7, y + 5, on(name) ? 0xFFFFFFFF : 0xFF909090);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int c = 0; c < TITLES.length; c++) {
            int x = 20 + c * (W + 10);
            for (int i = 0; i < MODULES[c].length; i++) {
                int y = 20 + (i + 1) * H;
                if (event.x() >= x && event.x() < x + W && event.y() >= y && event.y() < y + H) {
                    flip(MODULES[c][i]);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static boolean on(String name) {
        return switch (name) {
            case "Player Aura" -> CoolMenu.playerAura;
            case "Player Lock" -> CoolMenu.playerLock;
            case "Fullbright" -> CoolMenu.fullbright;
            default -> CoolMenu.outline;
        };
    }

    private static void flip(String name) {
        switch (name) {
            case "Player Aura" -> CoolMenu.playerAura = !CoolMenu.playerAura;
            case "Player Lock" -> CoolMenu.playerLock = !CoolMenu.playerLock;
            case "Fullbright" -> CoolMenu.fullbright = !CoolMenu.fullbright;
            default -> CoolMenu.outline = !CoolMenu.outline;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
