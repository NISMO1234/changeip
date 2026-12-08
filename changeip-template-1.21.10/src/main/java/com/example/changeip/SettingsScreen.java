package com.example.changeip;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private final ChangeIpConfig c = ChangeIpClient.CONFIG;

    public SettingsScreen(Screen parent) {
        super(Component.literal("Change IP Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int colW = 150, gap = 10, h = 20, step = 24;
        int left = width / 2 - colW - gap / 2, right = width / 2 + gap / 2;
        int y = 32;

        // Left column: toggles
        addRenderableWidget(CycleButton.onOffBuilder(c.enabled)
                .create(left, y, colW, h, Component.literal("Show button"), (b, v) -> c.enabled = v));
        addRenderableWidget(CycleButton.onOffBuilder(c.proxyEnabled)
                .create(left, y + step, colW, h, Component.literal("Use proxy"), (b, v) -> c.proxyEnabled = v));
        addRenderableWidget(CycleButton.<Boolean>builder(v -> Component.literal(v ? "Random" : "In order"))
                .withValues(false, true).withInitialValue(c.randomMode)
                .create(left, y + step * 2, colW, h, Component.literal("Mode"), (b, v) -> c.randomMode = v));
        addRenderableWidget(CycleButton.onOffBuilder(c.showTooltip)
                .create(left, y + step * 3, colW, h, Component.literal("Tooltip"), (b, v) -> c.showTooltip = v));

        // Right column: position & size
        addRenderableWidget(CycleButton.<String>builder(Component::literal)
                .withValues("TOP_LEFT", "TOP_CENTER", "TOP_RIGHT").withInitialValue(c.anchor)
                .create(right, y, colW, h, Component.literal("Anchor"), (b, v) -> c.anchor = v));
        addRenderableWidget(new IntSlider(right, y + step, colW, h, "Offset X", -300, 300, c.offsetX, v -> c.offsetX = v));
        addRenderableWidget(new IntSlider(right, y + step * 2, colW, h, "Offset Y", 0, 200, c.offsetY, v -> c.offsetY = v));
        addRenderableWidget(new IntSlider(right, y + step * 3, colW, h, "Width", 40, 200, c.width, v -> c.width = v));

        // Full width: label and proxy list
        int fullW = colW * 2 + gap;
        int y2 = y + step * 4 + 14;
        EditBox label = new EditBox(font, left, y2, fullW, h, Component.literal("Label"));
        label.setMaxLength(32);
        label.setValue(c.label);
        label.setResponder(s -> c.label = s.isBlank() ? "Change IP" : s);
        addRenderableWidget(label);

        EditBox proxies = new EditBox(font, left, y2 + 34, fullW, h, Component.literal("Proxies"));
        proxies.setMaxLength(4000);
        proxies.setValue(String.join(", ", c.proxies));
        proxies.setResponder(s -> {
            List<String> list = new ArrayList<>();
            for (String p : s.split(",")) if (ProxyEntry.parse(p) != null) list.add(p.trim());
            c.proxies = list;
            if (c.index >= list.size()) c.index = -1;
        });
        addRenderableWidget(proxies);

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 - 75, y2 + 64, 150, h).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int left = width / 2 - 155, y2 = 32 + 24 * 4 + 14;
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFFFF);
        g.drawString(font, Component.literal("Button text"), left, y2 - 11, 0xFFA0A0A0);
        g.drawString(font,
                Component.literal("SOCKS5 proxies, comma separated (host:port or host:port:user:pass)"),
                left, y2 + 23, 0xFFA0A0A0);
    }

    @Override
    public void onClose() {
        c.save();
        if (minecraft != null) minecraft.setScreen(parent);
    }

    private static class IntSlider extends AbstractSliderButton {
        private final String name;
        private final int min, max;
        private final IntConsumer setter;

        IntSlider(int x, int y, int w, int h, String name, int min, int max, int val, IntConsumer setter) {
            super(x, y, w, h, Component.empty(), (val - min) / (double) (max - min));
            this.name = name; this.min = min; this.max = max; this.setter = setter;
            updateMessage();
        }

        private int current() { return (int) Math.round(min + value * (max - min)); }

        @Override protected void updateMessage() { setMessage(Component.literal(name + ": " + current())); }

        @Override protected void applyValue() { setter.accept(current()); }
    }
}
