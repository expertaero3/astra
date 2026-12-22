package dev.astra;

import com.google.gson.JsonObject;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import java.io.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Discord Rich Presence через локальный канал Discord (только Windows). */
public class DiscordRpc {
    public static volatile String where = "В главном меню";
    private static final long START = System.currentTimeMillis() / 1000;
    private static RandomAccessFile pipe;

    public static void start() {
        Thread t = new Thread(() -> {
            while (true) {
                try {
                    if (Config.on("discord") && !Config.get.discordAppId.isBlank()) {
                        if (pipe == null) connect();
                        send(1, activity(true));
                    } else if (pipe != null) {
                        send(1, activity(false));
                    }
                } catch (Exception e) { close(); }
                try { Thread.sleep(15000); } catch (InterruptedException e) { return; }
            }
        }, "astra-discord");
        t.setDaemon(true);
        t.start();
    }

    private static void connect() throws IOException {
        for (int i = 0; i < 10 && pipe == null; i++) {
            try { pipe = new RandomAccessFile("\\\\.\\pipe\\discord-ipc-" + i, "rw"); }
            catch (FileNotFoundException ignored) { }
        }
        if (pipe == null) throw new IOException("Discord не запущен");
        JsonObject hello = new JsonObject();
        hello.addProperty("v", 1);
        hello.addProperty("client_id", Config.get.discordAppId.trim());
        send(0, hello);
    }

    private static JsonObject activity(boolean show) {
        JsonObject args = new JsonObject();
        args.addProperty("pid", ProcessHandle.current().pid());
        if (show) {
            String nick = Config.get.nick.isBlank() ? MinecraftClient.getInstance().getSession().getUsername() : Config.get.nick;
            JsonObject a = new JsonObject(), time = new JsonObject(), img = new JsonObject();
            a.addProperty("details", "Играет в ASTRA CLIENT 1.0");
            a.addProperty("state", nick + " | " + SharedConstants.getGameVersion().getName() + " | " + where);
            time.addProperty("start", START);
            img.addProperty("large_image", "logo");
            img.addProperty("large_text", "ASTRA CLIENT");
            a.add("timestamps", time);
            a.add("assets", img);
            args.add("activity", a);
        }
        JsonObject msg = new JsonObject();
        msg.addProperty("cmd", "SET_ACTIVITY");
        msg.add("args", args);
        msg.addProperty("nonce", UUID.randomUUID().toString());
        return msg;
    }

    private static void send(int op, JsonObject json) throws IOException {
        byte[] data = json.toString().getBytes(StandardCharsets.UTF_8);
        ByteBuffer out = ByteBuffer.allocate(8 + data.length).order(ByteOrder.LITTLE_ENDIAN);
        out.putInt(op).putInt(data.length).put(data);
        pipe.write(out.array());
        byte[] head = new byte[8];
        pipe.readFully(head);
        ByteBuffer in = ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN);
        int code = in.getInt();
        pipe.readFully(new byte[in.getInt()]);
        if (code == 2) throw new IOException("Discord закрыл соединение");
    }

    private static void close() {
        try { if (pipe != null) pipe.close(); } catch (IOException ignored) { }
        pipe = null;
    }
}
