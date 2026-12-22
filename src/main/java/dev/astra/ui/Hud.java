package dev.astra.ui;

import dev.astra.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import java.util.*;

public class Hud {
    public static final Map<String, int[]> bounds = new LinkedHashMap<>();
    public static final List<Long> clicks = new ArrayList<>();

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        bounds.clear();
        if (mc.player == null) return;
        String nick = Config.get.nick.isBlank() ? mc.getSession().getUsername() : Config.get.nick;
        clicks.removeIf(t -> System.currentTimeMillis() - t > 1000);

        if (Config.on("watermark")) text(c, "watermark", "ASTRA 1.0  " + nick, 4, 4);
        if (Config.on("fps")) text(c, "fps", "FPS " + mc.getCurrentFps(), 4, 22);
        if (Config.on("coords")) text(c, "coords", "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), 4, 40);
        if (Config.on("direction")) text(c, "direction", "Взгляд: " + mc.player.getHorizontalFacing().asString(), 4, 58);
        if (Config.on("cps")) text(c, "cps", "CPS " + clicks.size(), 4, 76);
        if (Config.on("ping") && mc.getNetworkHandler() != null) {
            var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            text(c, "ping", "Ping " + (e == null ? 0 : e.getLatency()) + " ms", 4, 94);
        }
        if (Config.on("keys")) {
            int[] p = place("keys", 4, 116, 58, 52);
            var o = mc.options;
            key(c, "W", p[0] + 20, p[1], 18, o.forwardKey.isPressed());
            key(c, "A", p[0], p[1] + 20, 18, o.leftKey.isPressed());
            key(c, "S", p[0] + 20, p[1] + 20, 18, o.backKey.isPressed());
            key(c, "D", p[0] + 40, p[1] + 20, 18, o.rightKey.isPressed());
            key(c, "___", p[0], p[1] + 40, 58, o.jumpKey.isPressed());
        }
        if (Config.on("armor")) {
            int[] p = place("armor", 4, 176, 76, 18);
            for (int i = 0; i < 4; i++) {
                ItemStack s = mc.player.getInventory().getArmorStack(3 - i);
                c.drawItem(s, p[0] + i * 20, p[1]);
                c.drawStackOverlay(mc.textRenderer, s, p[0] + i * 20, p[1]);
            }
        }
        if (Config.on("crosshair")) {
            int x = c.getScaledWindowWidth() / 2, y = c.getScaledWindowHeight() / 2;
            c.fill(x - 5, y, x - 1, y + 1, Astra.BLUE);
            c.fill(x + 2, y, x + 6, y + 1, Astra.BLUE);
            c.fill(x, y - 5, x + 1, y - 1, Astra.BLUE);
            c.fill(x, y + 2, x + 1, y + 6, Astra.BLUE);
        }
    }

    private static int[] place(String id, int x, int y, int w, int h) {
        int[] p = Config.get.pos.getOrDefault(id, new int[]{x, y});
        bounds.put(id, new int[]{p[0], p[1], w, h});
        return p;
    }

    private static void text(DrawContext c, String id, String s, int x, int y) {
        var tr = MinecraftClient.getInstance().textRenderer;
        int w = tr.getWidth(s) + 12;
        int[] p = place(id, x, y, w, 16);
        c.fill(p[0], p[1], p[0] + w, p[1] + 16, 0xB0000000);
        c.fill(p[0], p[1], p[0] + 2, p[1] + 16, Astra.BLUE);
        c.drawTextWithShadow(tr, s, p[0] + 7, p[1] + 4, 0xFFFFFFFF);
    }

    private static void key(DrawContext c, String s, int x, int y, int w, boolean down) {
        int h = w > 18 ? 12 : 18;
        c.fill(x, y, x + w, y + h, down ? Astra.BLUE : 0xB0000000);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, s, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }
}
