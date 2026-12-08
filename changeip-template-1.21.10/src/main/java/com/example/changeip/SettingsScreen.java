package com.example.changeip;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private final ChangeIpConfig c = ChangeIpClient.CONFIG;

    public SettingsScreen(Screen parent) {
        super(Text.literal("Change IP Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int colW = 150, gap = 10, h = 20, step = 24;
        int left = width / 2 - colW - gap / 2, right = width / 2 + gap / 2;
        int y = 32;

        // Left column: toggles
        addDrawableChild(CyclingButtonWidget.onOffBuilder(c.enabled)
                .build(left, y, colW, h, Text.literal("Show button"), (b, v) -> c.enabled = v));
        addDrawableChild(CyclingButtonWidget.onOffBuilder(c.proxyEnabled)
                .build(left, y + step, colW, h, Text.literal("Use proxy"), (b, v) -> c.proxyEnabled = v));
        addDrawableChild(CyclingButtonWidget.<Boolean>builder(v -> Text.literal(v ? "Random" : "In order"))
                .values(false, true).initially(c.randomMode)
                .build(left, y + step * 2, colW, h, Text.literal("Mode"), (b, v) -> c.randomMode = v));
        addDrawableChild(CyclingButtonWidget.onOffBuilder(c.showTooltip)
                .build(left, y + step * 3, colW, h, Text.literal("Tooltip"), (b, v) -> c.showTooltip = v));

        // Right column: position & size
        addDrawableChild(CyclingButtonWidget.<String>builder(Text::literal)
                .values("TOP_LEFT", "TOP_CENTER", "TOP_RIGHT").initially(c.anchor)
                .build(right, y, colW, h, Text.literal("Anchor"), (b, v) -> c.anchor = v));
        addDrawableChild(new IntSlider(right, y + step, colW, h, "Offset X", -300, 300, c.offsetX, v -> c.offsetX = v));
        addDrawableChild(new IntSlider(right, y + step * 2, colW, h, "Offset Y", 0, 200, c.offsetY, v -> c.offsetY = v));
        addDrawableChild(new IntSlider(right, y + step * 3, colW, h, "Width", 40, 200, c.width, v -> c.width = v));

        // Full width: label and proxy list
        int fullW = colW * 2 + gap;
        int y2 = y + step * 4 + 14;
        TextFieldWidget label = new TextFieldWidget(textRenderer, left, y2, fullW, h, Text.literal("Label"));
        label.setMaxLength(32);
        label.setText(c.label);
        label.setChangedListener(s -> c.label = s.isBlank() ? "Change IP" : s);
        addDrawableChild(label);

        TextFieldWidget proxies = new TextFieldWidget(textRenderer, left, y2 + 34, fullW, h, Text.literal("Proxies"));
        proxies.setMaxLength(4000);
        proxies.setText(String.join(", ", c.proxies));
        proxies.setChangedListener(s -> {
            List<String> list = new ArrayList<>();
            for (String p : s.split(",")) if (ProxyEntry.parse(p) != null) list.add(p.trim());
            c.proxies = list;
            if (c.index >= list.size()) c.index = -1;
        });
        addDrawableChild(proxies);

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 - 75, y2 + 64, 150, h).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int left = width / 2 - 155, y2 = 32 + 24 * 4 + 14;
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Button text"), left, y2 - 11, 0xFFA0A0A0);
        ctx.drawTextWithShadow(textRenderer,
                Text.literal("SOCKS5 proxies, comma separated (host:port or host:port:user:pass)"),
                left, y2 + 23, 0xFFA0A0A0);
    }

    @Override
    public void close() {
        c.save();
        if (client != null) client.setScreen(parent);
    }

    private static class IntSlider extends SliderWidget {
        private final String name;
        private final int min, max;
        private final IntConsumer setter;

        IntSlider(int x, int y, int w, int h, String name, int min, int max, int val, IntConsumer setter) {
            super(x, y, w, h, Text.empty(), (val - min) / (double) (max - min));
            this.name = name; this.min = min; this.max = max; this.setter = setter;
            updateMessage();
        }

        private int current() { return (int) Math.round(min + value * (max - min)); }

        @Override protected void updateMessage() { setMessage(Text.literal(name + ": " + current())); }

        @Override protected void applyValue() { setter.accept(current()); }
    }
}
