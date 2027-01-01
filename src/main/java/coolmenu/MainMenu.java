package coolmenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MainMenu extends Screen {
    private static final String[] ITEMS = {"Singleplayer", "Multiplayer", "Options...", "Client Mods", "Quit Game"};

    public MainMenu() {
        super(Component.literal("Main Menu"));
    }

    private int top() { return height / 2 - 60; }

    private boolean over(int i, double mx, double my) {
        int y = top() + i * 26;
        return mx >= 30 && mx < 190 && my >= y && my < y + 22;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xFF03040C, 0xFF14204A);
        // aurora waves
        double time = System.currentTimeMillis() / 2500.0;
        for (int x = 0; x < width; x += 2) {
            int y = (int) (height * 0.3 + Math.sin(x / 60.0 + time) * 18);
            g.fillGradient(x, y - 45, x + 2, y, 0x006644AA, 0x7055DD99);
            g.fillGradient(x, y, x + 2, y + 8, 0x7055DD99, 0x0055DD99);
            int hill = (int) (height * 0.75 + Math.sin(x / 37.0) * 14 + Math.sin(x / 11.0) * 4);
            g.fill(x, hill, x + 2, height, 0xFF050814);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        for (int i = 0; i < ITEMS.length; i++) {
            int y = top() + i * 26;
            boolean hover = over(i, mouseX, mouseY);
            g.fill(30, y, 190, y + 22, hover ? 0xB0803050 : 0x90080A14);
            g.renderOutline(30, y, 160, 22, 0x50FFFFFF);
            g.drawString(font, ITEMS[i], 42, y + 7, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (int i = 0; i < ITEMS.length; i++) {
            if (!over(i, event.x(), event.y())) continue;
            switch (i) {
                case 0 -> minecraft.setScreen(new SelectWorldScreen(this));
                case 1 -> minecraft.setScreen(new JoinMultiplayerScreen(this));
                case 2 -> minecraft.setScreen(new OptionsScreen(this, minecraft.options));
                case 3 -> minecraft.setScreen(new MenuScreen());
                default -> minecraft.stop();
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
