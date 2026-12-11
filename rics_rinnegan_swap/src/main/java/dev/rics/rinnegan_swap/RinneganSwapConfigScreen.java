package dev.rics.rinnegan_swap;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Client-side configuration screen opened from Mod Menu (layout from mod-config-screen-style.mdc). */
final class RinneganSwapConfigScreen extends Screen {
    private static final int PANEL_WIDTH = 260;
    private static final int CONTENT_HEIGHT = 241;

    private final Screen parent;
    private EditBox distanceBox;
    private EditBox costBox;
    private EditBox minBox;
    private EditBox cooldownBox;
    private EditBox delayBox;
    private Button playersButton;
    private boolean allowPlayers;
    private int left;
    private int top;

    RinneganSwapConfigScreen(Screen parent) {
        super(Component.literal("Ric's Rinnegan Swap"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - PANEL_WIDTH) / 2;
        top = Math.max(8, (height - CONTENT_HEIGHT) / 2);

        distanceBox = field(0, 3, RinneganSwapConfig.maxDistance(), "Maximum distance");
        costBox = field(1, 4, RinneganSwapConfig.maxCost(), "Maximum cost");
        minBox = field(2, 4, RinneganSwapConfig.minCost(), "Minimum cost");
        cooldownBox = field(3, 3, RinneganSwapConfig.cooldownSeconds(), "Cooldown");
        delayBox = field(4, 2, RinneganSwapConfig.playerDelaySeconds(), "Player swap delay");
        allowPlayers = RinneganSwapConfig.allowPlayerSwap();
        playersButton = addRenderableWidget(Button.builder(playersLabel(), b -> {
            allowPlayers = !allowPlayers;
            b.setMessage(playersLabel());
        }).bounds(left + PANEL_WIDTH - 70, top + 28 + 26 * 5, 70, 18).build());

        int buttons = top + 219;
        addRenderableWidget(Button.builder(Component.literal("Save"), b -> save())
            .bounds(left, buttons, 80, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Defaults"), b -> {
            distanceBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_DISTANCE));
            costBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_COST));
            minBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_MIN_COST));
            cooldownBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_COOLDOWN));
            delayBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_PLAYER_DELAY));
            allowPlayers = true;
            playersButton.setMessage(playersLabel());
        }).bounds(left + 90, buttons, 80, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
            .bounds(left + 180, buttons, 80, 20).build());
        setInitialFocus(distanceBox);
    }

    private EditBox field(int row, int maxLength, int value, String name) {
        var box = new EditBox(font, left + PANEL_WIDTH - 70, top + 28 + 26 * row, 70, 18, Component.literal(name));
        box.setMaxLength(maxLength);
        box.setResponder(text -> {
            String digits = text.replaceAll("\\D", "");
            if (!digits.equals(text)) box.setValue(digits);
        });
        box.setValue(Integer.toString(value));
        addRenderableWidget(box);
        return box;
    }

    private Component playersLabel() {
        return Component.literal(allowPlayers ? "On" : "Off");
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
            RinneganSwapConfig.LOWEST_COST, RinneganSwapConfig.MAX_COST);
    }

    private int minCost() {
        return Math.clamp(parse(minBox, RinneganSwapConfig.minCost()), RinneganSwapConfig.LOWEST_COST, cost());
    }

    private int cooldown() {
        return Math.clamp(parse(cooldownBox, RinneganSwapConfig.cooldownSeconds()), 0, RinneganSwapConfig.MAX_COOLDOWN);
    }

    private int playerDelay() {
        return Math.clamp(parse(delayBox, RinneganSwapConfig.playerDelaySeconds()), 0, RinneganSwapConfig.MAX_PLAYER_DELAY);
    }

    /** In a multiplayer world the values belong to the world: an operator's Save is sent to it. */
    private boolean remote() {
        return minecraft.level != null && minecraft.getSingleplayerServer() == null
            && ClientPlayNetworking.canSend(ConfigPacket.TYPE);
    }

    private void save() {
        if (remote()) {
            ClientPlayNetworking.send(new ConfigPacket(distance(), cost(), minCost(), cooldown(), playerDelay(), allowPlayers));
        } else {
            RinneganSwapConfig.set(distance(), cost(), minCost(), cooldown(), playerDelay(), allowPlayers);
            RinneganSwapConfig.save();
            // In singleplayer (or an open-to-LAN world) the integrated server shares this JVM, so apply it now.
            var server = minecraft.getSingleplayerServer();
            if (server != null) server.execute(() -> RinneganSwap.applyConfig(server));
        }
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
        int x = left - 10;
        int y = top - 8;
        int w = PANEL_WIDTH + 20;
        int h = CONTENT_HEIGHT + 10;
        g.fill(x, y, x + w, y + h, 0xff000000);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xff3c3c44);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xff1c1c21);
        g.fill(x + w - 3, y + 2, x + w - 2, y + h - 2, 0xff101013);
        g.fill(x + 2, y + h - 3, x + w - 2, y + h - 2, 0xff101013);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int white = 0xffffffff;
        int grey = 0xff9a9da5;
        g.text(font, "Ric's Rinnegan Swap configuration", left, top, 0xffffdf77, false);
        g.text(font, "Maximum swap distance (blocks)", left, top + 33, white, false);
        g.text(font, "Cost at maximum distance (levels)", left, top + 59, white, false);
        g.text(font, "Minimum cost (levels)", left, top + 85, white, false);
        g.text(font, "Cooldown (seconds, 0 = off)", left, top + 111, white, false);
        g.text(font, "Swap delay (seconds, 0 = now)", left, top + 137, white, false);
        g.text(font, "Allow swapping players", left, top + 163, white, false);

        int d = distance();
        int c = cost();
        int m = minCost();
        g.text(font, "Cost = max cost x blocks / max distance:", left, top + 182, grey, false);
        g.text(font, sample(d, c, m, 0.25) + "  " + sample(d, c, m, 0.5) + "  " + sample(d, c, m, 1.0),
            left + 8, top + 193, 0xffdddddd, false);
        g.text(font, remote()
            ? "World settings: only operators can save."
            : "Servers read config/rics_rinnegan_swap.json.", left, top + 205, grey, false);
    }

    /** One sample with units on both numbers, short enough for three on one 260 px line. */
    private static String sample(int distance, int cost, int min, double fraction) {
        int blocks = (int) Math.round(distance * fraction);
        return blocks + " bl = " + RinneganSwapConfig.cost(blocks, distance, cost, min) + " lv";
    }
}
