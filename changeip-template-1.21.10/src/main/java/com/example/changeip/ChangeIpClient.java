package com.example.changeip;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class ChangeIpClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("changeip");
    public static ChangeIpConfig CONFIG;

    @Override
    public void onInitializeClient() {
        CONFIG = ChangeIpConfig.load();
    }

    /** Called by MultiplayerScreenMixin when the server list screen is built. */
    public static List<Button> createButtons(Screen screen, int sw, int sh) {
        if (CONFIG == null || !CONFIG.enabled) return List.of();

        int w = Math.max(40, CONFIG.width), h = 20, gear = 20;
        int total = w + 2 + gear;
        int base = switch (CONFIG.anchor) {
            case "TOP_LEFT" -> CONFIG.offsetX;
            case "TOP_CENTER" -> (sw - total) / 2 + CONFIG.offsetX;
            default -> sw - total - CONFIG.offsetX;
        };
        int x = Math.max(0, Math.min(sw - total, base));
        int y = Math.max(0, Math.min(sh - h, CONFIG.offsetY));

        Button change = Button.builder(Component.literal(CONFIG.label), b -> {
            changeIp();
            updateTooltip(b);
        }).bounds(x, y, w, h).build();
        updateTooltip(change);

        Button settings = Button.builder(Component.literal("\u2699"),
                b -> Minecraft.getInstance().setScreen(new SettingsScreen(screen)))
                .bounds(x + w + 2, y, gear, h).build();

        return List.of(change, settings);
    }

    private static void updateTooltip(Button b) {
        if (!CONFIG.showTooltip) { b.setTooltip(null); return; }
        ProxyEntry cur = activeProxy();
        b.setTooltip(Tooltip.create(Component.literal(cur == null ? "Direct connection" : "Proxy: " + cur)));
    }

    /** Proxy the mixin should use for new connections, or null for direct. */
    public static ProxyEntry activeProxy() {
        if (CONFIG == null || !CONFIG.proxyEnabled) return null;
        return CONFIG.current();
    }

    private static void changeIp() {
        int n = CONFIG.proxies.size();
        if (n == 0) {
            toast("No proxies", "Add some in the \u2699 settings");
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
        toast("IP changed", p == null ? "Invalid proxy entry" : "Now using " + p);
    }

    private static void toast(String title, String desc) {
        SystemToast.addOrUpdate(Minecraft.getInstance().getToastManager(),
                SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
                Component.literal(title), Component.literal(desc));
    }
}
