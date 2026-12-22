package dev.astra;

import dev.astra.ui.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class Astra implements ClientModInitializer {
    public static final int BLUE = 0xFF3DB8FF;
    public static KeyBinding menu, zoom;
    private boolean wasOnGround = true, gaveVision = false;

    @Override
    public void onInitializeClient() {
        Config.load();
        menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.astra.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.astra"));
        zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.astra.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.astra"));
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!mc.options.hudHidden && !(mc.currentScreen instanceof HudEditor)) Hud.render(ctx);
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && Config.on("hitfx")) {
                for (int i = 0; i < 20; i++) {
                    world.addParticle(ParticleTypes.END_ROD, entity.getX(), entity.getBodyY(0.6), entity.getZ(),
                            (Math.random() - .5) * .3, (Math.random() - .5) * .3, (Math.random() - .5) * .3);
                }
            }
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        DiscordRpc.start();
    }

    private void tick(MinecraftClient mc) {
        if (mc.currentScreen instanceof TitleScreen) mc.setScreen(new MainMenu());
        while (menu.wasPressed()) mc.setScreen(new ModuleScreen(null));
        DiscordRpc.where = mc.world == null ? "В главном меню" : mc.isInSingleplayer() ? "Одиночная игра" : "На сервере";
        if (mc.player == null) { gaveVision = false; return; }

        if (Config.on("fullbright")) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            gaveVision = true;
        } else if (gaveVision) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }
        if (Config.on("sprint") && mc.currentScreen == null) mc.options.sprintKey.setPressed(true);

        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        if (Config.on("trail") && mc.player.getVelocity().horizontalLengthSquared() > .003) {
            mc.world.addParticle(ParticleTypes.END_ROD, x, y + .15, z, 0, 0, 0);
        }
        boolean ground = mc.player.isOnGround();
        if (Config.on("jump") && wasOnGround && !ground && mc.player.getVelocity().y > 0) {
            for (int i = 0; i < 32; i++) {
                double a = Math.PI * 2 * i / 32;
                mc.world.addParticle(ParticleTypes.END_ROD, x, y + .05, z, Math.cos(a) * .12, 0, Math.sin(a) * .12);
            }
        }
        wasOnGround = ground;
    }
}
