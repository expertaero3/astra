package dev.astra.ui;

import dev.astra.Config;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.SkinOptionsScreen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ModuleScreen extends AstraScreen {
    private static final String[][] MODULES = {
            {"watermark", "Водяной знак"}, {"fps", "Счётчик FPS"}, {"coords", "Координаты"}, {"direction", "Направление"},
            {"cps", "CPS"}, {"ping", "Пинг"}, {"keys", "Клавиши"}, {"armor", "Броня"},
            {"crosshair", "Прицел"}, {"fullbright", "Fullbright"}, {"hitfx", "Эффект удара"}, {"trail", "След"},
            {"jump", "Круг прыжка"}, {"time", "Своё время суток"}, {"sprint", "Авто-спринт"}, {"discord", "Статус Discord"}};
    private final Screen parent;

    public ModuleScreen(Screen parent) {
        super("Модули");
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = width / 2 - 154;
        for (int i = 0; i < MODULES.length; i++) {
            String id = MODULES[i][0], name = MODULES[i][1];
            button(label(id, name), left + (i % 3) * 104, 24 + (i / 3) * 22, 100, () -> {
                if (!Config.get.enabled.remove(id)) Config.get.enabled.add(id);
                Config.save();
                clearAndInit();
            });
        }
        int y = 24 + 6 * 22 + 4;
        button("Редактор HUD", left, y, 100, () -> client.setScreen(new HudEditor(this)));
        button("Графика", left + 104, y, 100, () -> client.setScreen(new VideoOptionsScreen(this, client, client.options)));
        button("Скин", left + 208, y, 100, () -> client.setScreen(new SkinOptionsScreen(this, client.options)));
        button("Буст FPS", left, y + 22, 100, () -> {
            client.options.getEntityShadows().setValue(false);
            client.options.getViewDistance().setValue(8);
            client.options.getEnableVsync().setValue(false);
            client.options.getMaxFps().setValue(260);
            client.options.write();
        });
        button("Время: " + Config.get.time, left + 104, y + 22, 100, () -> {
            Config.get.time = (Config.get.time + 6000) % 24000;
            Config.save();
            clearAndInit();
        });
        button("Готово", left + 208, y + 22, 100, this::close);
        TextFieldWidget nick = new TextFieldWidget(textRenderer, left, y + 46, 308, 18, Text.literal("Ник"));
        nick.setPlaceholder(Text.literal("Ник для HUD и Discord"));
        nick.setMaxLength(16);
        nick.setText(Config.get.nick);
        nick.setChangedListener(s -> Config.get.nick = s);
        addDrawableChild(nick);
    }

    private static String label(String id, String name) { return (Config.on(id) ? "§b● " : "§8○ ") + name; }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, "ASTRA CLIENT", width / 2, 9, 0xFF3DB8FF);
    }

    @Override
    public void close() {
        Config.save();
        client.setScreen(parent);
    }
}
