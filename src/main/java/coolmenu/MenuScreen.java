package coolmenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final String[] TITLES = {"Combat", "Render"};
    private static final String[][] MODULES = {
            {"Mob Aura", "Mob Lock", "Player Aura", "Player Lock"},
            {"Fullbright", "Mob ESP", "Player ESP"}
    };
    private static final int W = 124, H = 18;

    public MenuScreen() {
        super(Component.literal("Nightfall"));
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
                if (name.equals("Mob ESP")) {
                    g.drawString(font, CoolMenu.COLOR_NAMES[CoolMenu.color], x + W - 40, y + 5,
                            0xFF000000 | CoolMenu.COLORS[CoolMenu.color]);
                }
                if (name.equals("Player ESP")) {
                    g.drawString(font, CoolMenu.COLOR_NAMES[CoolMenu.playerColor], x + W - 40, y + 5,
                            0xFF000000 | CoolMenu.COLORS[CoolMenu.playerColor]);
                }
                if (name.equals("Mob Aura")) {
                    g.drawString(font, CoolMenu.crits ? "crit" : "fast", x + W - 27, y + 5, 0xFF913DE2);
                }
                if (name.equals("Player Aura")) {
                    g.drawString(font, CoolMenu.playerCrits ? "crit" : "fast", x + W - 27, y + 5, 0xFF913DE2);
                }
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
                    String name = MODULES[c][i];
                    if (event.button() != 1) flip(name); // left click toggles
                    else if (name.equals("Mob ESP")) CoolMenu.color = (CoolMenu.color + 1) % CoolMenu.COLORS.length;
                    else if (name.equals("Player ESP")) CoolMenu.playerColor = (CoolMenu.playerColor + 1) % CoolMenu.COLORS.length;
                    else if (name.equals("Mob Aura")) CoolMenu.crits = !CoolMenu.crits;
                    else if (name.equals("Player Aura")) CoolMenu.playerCrits = !CoolMenu.playerCrits;
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static boolean on(String name) {
        return switch (name) {
            case "Mob Aura" -> CoolMenu.mobAura;
            case "Mob Lock" -> CoolMenu.proSkill;
            case "Player Aura" -> CoolMenu.playerAura;
            case "Player Lock" -> CoolMenu.playerLock;
            case "Fullbright" -> CoolMenu.fullbright;
            case "Mob ESP" -> CoolMenu.outline;
            case "Player ESP" -> CoolMenu.playerOutline;
            default -> false;
        };
    }

    private static void flip(String name) {
        switch (name) {
            case "Mob Aura" -> CoolMenu.mobAura = !CoolMenu.mobAura;
            case "Mob Lock" -> CoolMenu.proSkill = !CoolMenu.proSkill;
            case "Player Aura" -> CoolMenu.playerAura = !CoolMenu.playerAura;
            case "Player Lock" -> CoolMenu.playerLock = !CoolMenu.playerLock;
            case "Fullbright" -> CoolMenu.fullbright = !CoolMenu.fullbright;
            case "Mob ESP" -> CoolMenu.outline = !CoolMenu.outline;
            case "Player ESP" -> CoolMenu.playerOutline = !CoolMenu.playerOutline;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
