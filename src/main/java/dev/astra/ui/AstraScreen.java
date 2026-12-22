package dev.astra.ui;

import dev.astra.Astra;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Общий тёмный фон и кнопки. */
public abstract class AstraScreen extends Screen {
    protected final long opened = System.currentTimeMillis();

    protected AstraScreen(String title) { super(Text.literal(title)); }

    protected ButtonWidget button(String label, int x, int y, int w, Runnable action) {
        return addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(x, y, w, 20).build());
    }

    /** 0..1 с плавным торможением. */
    protected float anim() {
        float t = Math.min(1f, (System.currentTimeMillis() - opened) / 350f);
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0xE6000000);
        c.fill(0, height - 2, (int) (width * anim()), height, Astra.BLUE);
    }
}
