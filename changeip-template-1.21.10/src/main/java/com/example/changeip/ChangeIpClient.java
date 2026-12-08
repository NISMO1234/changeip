package com.example.changeip;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadLocalRandom;

public class ChangeIpClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("changeip");
    public static ChangeIpConfig CONFIG;

    @Override
    public void onInitializeClient() {
        CONFIG = ChangeIpConfig.load();

        // Only the multiplayer (server list) screen gets the buttons; nothing is added in-game.
        ScreenEvents.AFTER_INIT.register((client, screen, sw, sh) -> {
            if (!(screen instanceof MultiplayerScreen) || !CONFIG.enabled) return;

            int w = Math.max(40, CONFIG.width), h = 20, gear = 20;
            int total = w + 2 + gear;
            int base = switch (CONFIG.anchor) {
                case "TOP_LEFT" -> CONFIG.offsetX;
                case "TOP_CENTER" -> (sw - total) / 2 + CONFIG.offsetX;
                default -> sw - total - CONFIG.offsetX;
            };
            int x = Math.max(0, Math.min(sw - total, base));
            int y = Math.max(0, Math.min(sh - h, CONFIG.offsetY));

            ButtonWidget change = ButtonWidget.builder(Text.literal(CONFIG.label), b -> changeIp(client))
                    .dimensions(x, y, w, h).build();
            if (CONFIG.showTooltip) {
                ProxyEntry cur = activeProxy();
                change.setTooltip(Tooltip.of(Text.literal(cur == null ? "Direct connection" : "Proxy: " + cur)));
            }
            ButtonWidget settings = ButtonWidget.builder(Text.literal("\u2699"),
                    b -> client.setScreen(new SettingsScreen(screen)))
                    .dimensions(x + w + 2, y, gear, h).build();

            Screens.getButtons(screen).add(change);
            Screens.getButtons(screen).add(settings);
        });
    }

    /** Proxy the mixin should use for new connections, or null for direct. */
    public static ProxyEntry activeProxy() {
        if (CONFIG == null || !CONFIG.proxyEnabled) return null;
        return CONFIG.current();
    }

    private static void changeIp(MinecraftClient client) {
        int n = CONFIG.proxies.size();
        if (n == 0) {
            toast(client, "No proxies", "Add some in the \u2699 settings");
            return;
        }
        if (CONFIG.randomMode && n > 1) {
            int next;
            do { next = ThreadLocalRandom.current().nextInt(n); } while (next == CONFIG.index);
            CONFIG.index = next;
        } else {
            CONFIG.index = (CONFIG.index + 1) % n;
        }
        CONFIG.save();
        ProxyEntry p = CONFIG.current();
        toast(client, "IP changed", p == null ? "Invalid proxy entry" : "Now using " + p);
        client.setScreen(client.currentScreen); // re-init so the tooltip updates
    }

    private static void toast(MinecraftClient client, String title, String desc) {
        SystemToast.show(client.getToastManager(), SystemToast.Type.PERIODIC_NOTIFICATION,
                Text.literal(title), Text.literal(desc));
    }
}
