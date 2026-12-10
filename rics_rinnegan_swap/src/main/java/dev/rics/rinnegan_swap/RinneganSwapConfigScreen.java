package dev.rics.rinnegan_swap;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Client-side configuration screen opened from Mod Menu. */
final class RinneganSwapConfigScreen extends Screen {
    private static final int PANEL_WIDTH = 260;

    private final Screen parent;
    private EditBox distanceBox;
    private EditBox costBox;
    private EditBox cooldownBox;
    private int left;

    RinneganSwapConfigScreen(Screen parent) {
        super(Component.literal("Ric's Rinnegan Swap"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - PANEL_WIDTH) / 2;
        int top = Math.max(8, (height - 216) / 2);

        distanceBox = new EditBox(font, left + PANEL_WIDTH - 70, top + 28, 70, 18, Component.literal("Maximum distance"));
        distanceBox.setMaxLength(3);
        digitsOnly(distanceBox);
        distanceBox.setValue(Integer.toString(RinneganSwapConfig.maxDistance()));
        addRenderableWidget(distanceBox);

        costBox = new EditBox(font, left + PANEL_WIDTH - 70, top + 54, 70, 18, Component.literal("Maximum cost"));
        costBox.setMaxLength(4);
        digitsOnly(costBox);
        costBox.setValue(Integer.toString(RinneganSwapConfig.maxCost()));
        addRenderableWidget(costBox);

        cooldownBox = new EditBox(font, left + PANEL_WIDTH - 70, top + 80, 70, 18, Component.literal("Cooldown"));
        cooldownBox.setMaxLength(3);
        digitsOnly(cooldownBox);
        cooldownBox.setValue(Integer.toString(RinneganSwapConfig.cooldownSeconds()));
        addRenderableWidget(cooldownBox);

        int buttons = top + 194;
        addRenderableWidget(Button.builder(Component.literal("Save"), b -> save())
            .bounds(left, buttons, 80, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Defaults"), b -> {
            distanceBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_DISTANCE));
            costBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_COST));
            cooldownBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_COOLDOWN));
        }).bounds(left + 90, buttons, 80, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
            .bounds(left + 180, buttons, 80, 20).build());
        setInitialFocus(distanceBox);
    }

    private static void digitsOnly(EditBox box) {
        box.setResponder(text -> {
            String digits = text.replaceAll("\\D", "");
            if (!digits.equals(text)) box.setValue(digits);
        });
    }

    private static int parse(EditBox box, int fallback) {
        try {
            return Integer.parseInt(box.getValue());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private int distance() {
        return Math.clamp(parse(distanceBox, RinneganSwapConfig.maxDistance()),
            RinneganSwapConfig.MIN_DISTANCE, RinneganSwapConfig.MAX_DISTANCE);
    }

    private int cost() {
        return Math.clamp(parse(costBox, RinneganSwapConfig.maxCost()),
            RinneganSwapConfig.MIN_COST, RinneganSwapConfig.MAX_COST);
    }

    private int cooldown() {
        return Math.clamp(parse(cooldownBox, RinneganSwapConfig.cooldownSeconds()), 0, RinneganSwapConfig.MAX_COOLDOWN);
    }

    private void save() {
        RinneganSwapConfig.set(distance(), cost(), cooldown());
        RinneganSwapConfig.save();
        // In singleplayer (or an open-to-LAN world) the integrated server shares this JVM, so apply it now.
        var server = minecraft.getSingleplayerServer();
        if (server != null) server.execute(() -> RinneganSwap.applyConfig(server));
        onClose();
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Dark bevelled panel behind the widgets so the text stays readable over any background. */
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractBackground(g, mouseX, mouseY, delta);
        int top = Math.max(8, (height - 216) / 2);
        int x = left - 10;
        int y = top - 8;
        int w = PANEL_WIDTH + 20;
        int h = 226;
        g.fill(x, y, x + w, y + h, 0xff000000);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xff3c3c44);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xff1c1c21);
        g.fill(x + w - 3, y + 2, x + w - 2, y + h - 2, 0xff101013);
        g.fill(x + 2, y + h - 3, x + w - 2, y + h - 2, 0xff101013);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int top = Math.max(8, (height - 216) / 2);
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.text(font, "Ric's Rinnegan Swap configuration", left, top, 0xffffdf77, false);
        g.text(font, "Maximum swap distance (blocks)", left, top + 33, 0xffffffff, false);
        g.text(font, "Cost at maximum distance (levels)", left, top + 59, 0xffffffff, false);
        g.text(font, "Cooldown (seconds, 0 = off)", left, top + 85, 0xffffffff, false);

        int d = distance();
        int c = cost();
        int grey = 0xff9a9da5;
        g.text(font, "Cost scales with the straight-line distance.", left, top + 106, grey, false);
        g.text(font, "Rounded down, from " + RinneganSwapConfig.MIN_COST + " levels up to the max cost.", left, top + 117, grey, false);
        g.text(font, "Examples with these values:", left, top + 131, 0xffffffff, false);
        g.text(font, sample(d, c, 0.25), left + 8, top + 142, 0xffdddddd, false);
        g.text(font, sample(d, c, 0.5), left + 8, top + 153, 0xffdddddd, false);
        g.text(font, sample(d, c, 1.0), left + 8, top + 164, 0xffdddddd, false);
        g.text(font, "Servers read config/rics_rinnegan_swap.json.", left, top + 178, grey, false);
    }

    private static String sample(int distance, int cost, double fraction) {
        int blocks = (int) Math.round(distance * fraction);
        return blocks + " blocks = " + RinneganSwapConfig.cost(blocks, distance, cost) + " lvl";
    }
}
