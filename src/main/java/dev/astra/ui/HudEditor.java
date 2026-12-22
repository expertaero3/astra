package dev.astra.ui;

import dev.astra.Config;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

public class HudEditor extends AstraScreen {
    private final Screen parent;
    private String drag;
    private int dx, dy;

    public HudEditor(Screen parent) {
        super("Редактор HUD");
        this.parent = parent;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x90000000);
        Hud.render(c);
        for (int[] b : Hud.bounds.values()) c.drawBorder(b[0] - 1, b[1] - 1, b[2] + 2, b[3] + 2, 0xFF3DB8FF);
        String hint = client.world == null ? "Зайдите в мир, чтобы двигать HUD" : "Перетащите элементы мышью. Esc: сохранить";
        c.drawCenteredTextWithShadow(textRenderer, hint, width / 2, height - 30, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        for (var e : Hud.bounds.entrySet()) {
            int[] b = e.getValue();
            if (x >= b[0] && x <= b[0] + b[2] && y >= b[1] && y <= b[1] + b[3]) {
                drag = e.getKey();
                dx = (int) x - b[0];
                dy = (int) y - b[1];
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double ox, double oy) {
        if (drag != null) Config.get.pos.put(drag, new int[]{(int) x - dx, (int) y - dy});
        return drag != null;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        drag = null;
        return true;
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }
}
