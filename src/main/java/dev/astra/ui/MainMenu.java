package dev.astra.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

public class MainMenu extends AstraScreen {
    private static final Identifier LOGO = Identifier.of("astra", "textures/logo.png");

    public MainMenu() { super("ASTRA CLIENT"); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 10;
        button("Играть", x, y, 200, () -> client.setScreen(new SelectWorldScreen(this)));
        button("Сетевая игра", x, y + 24, 200, () -> client.setScreen(new MultiplayerScreen(this)));
        button("Модули ASTRA", x, y + 48, 200, () -> client.setScreen(new ModuleScreen(this)));
        button("Настройки", x, y + 72, 98, () -> client.setScreen(new OptionsScreen(this, client.options)));
        button("Выход", x + 102, y + 72, 98, () -> client.scheduleStop());
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        int size = Math.max(40, Math.min(110, height / 2 - 30));
        int y = height / 2 - 24 - size - (int) ((1 - anim()) * 20);
        c.drawTexture(RenderLayer::getGuiTextured, LOGO, width / 2 - size / 2, y, 0, 0, size, size, size, size);
        c.drawCenteredTextWithShadow(textRenderer, "ASTRA CLIENT", width / 2, height / 2 - 24, 0xFF3DB8FF);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
