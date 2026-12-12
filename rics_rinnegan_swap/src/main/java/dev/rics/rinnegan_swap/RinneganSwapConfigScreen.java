package dev.rics.rinnegan_swap;

import java.util.ArrayList;
import java.util.List;
import dev.rics.common_lib.ui.ConfigPanelLayout;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Client-side configuration screen (Mod Menu / keybind). Panel via Ric's Common Lib. */
final class RinneganSwapConfigScreen extends Screen {
    private static final List<String> LABELS = List.of(
        "Maximum swap distance (blocks)",
        "Cost at maximum distance (levels)",
        "Minimum cost (levels)",
        "Cooldown (seconds, 0 = off)",
        "Swap delay (seconds, 0 = now)",
        "Allow swapping players");

    private final Screen parent;
    private ConfigPanelLayout.Metrics metrics;
    private EditBox distanceBox;
    private EditBox costBox;
    private EditBox minBox;
    private EditBox cooldownBox;
    private EditBox delayBox;
    private Button playersButton;
    private boolean allowPlayers;
    private List<FormattedCharSequence> noteLines = List.of();
    private int left;
    private int top;
    private int contentW;

    RinneganSwapConfigScreen(Screen parent) {
        super(Component.literal("Ric's Rinnegan Swap"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int saveW = ConfigPanelLayout.buttonWidth(font, "Save");
        int defW = ConfigPanelLayout.buttonWidth(font, "Defaults");
        int cancelW = ConfigPanelLayout.buttonWidth(font, "Cancel");
        int rowW = ConfigPanelLayout.rowWidth(saveW, defW, cancelW);
        int preferredW = ConfigPanelLayout.fitContentWidth(
            font, LABELS, ConfigPanelLayout.INPUT_WIDTH, 8, ConfigPanelLayout.DEFAULT_CONTENT_WIDTH, rowW);

        String formula = "Cost = max cost x blocks / max distance:";
        String where = remote()
            ? "World settings: only operators can save."
            : "Servers read config/rics_rinnegan_swap.json.";

        int preferredH = 28 + 26 * 6 + 11 + 11 + 11 + 8 + 20;
        metrics = ConfigPanelLayout.layout(width, height, preferredW, preferredH);
        left = metrics.left();
        top = metrics.top();
        contentW = metrics.contentW();

        noteLines = new ArrayList<>();
        noteLines.addAll(ConfigPanelLayout.wrap(font, formula, contentW));
        // sample line added in render from live values
        noteLines.addAll(ConfigPanelLayout.wrap(font, where, contentW));
        preferredH = 28 + 26 * 6 + ConfigPanelLayout.noteHeight(noteLines.size() + 1) + 8 + 20;
        metrics = ConfigPanelLayout.layout(width, height, preferredW, preferredH);
        left = metrics.left();
        top = metrics.top();
        contentW = metrics.contentW();

        int bx = ConfigPanelLayout.inputX(left, contentW);
        distanceBox = field(0, 3, RinneganSwapConfig.maxDistance(), "Maximum distance", bx);
        costBox = field(1, 4, RinneganSwapConfig.maxCost(), "Maximum cost", bx);
        minBox = field(2, 4, RinneganSwapConfig.minCost(), "Minimum cost", bx);
        cooldownBox = field(3, 3, RinneganSwapConfig.cooldownSeconds(), "Cooldown", bx);
        delayBox = field(4, 2, RinneganSwapConfig.playerDelaySeconds(), "Player swap delay", bx);
        allowPlayers = RinneganSwapConfig.allowPlayerSwap();
        playersButton = addRenderableWidget(Button.builder(playersLabel(), b -> {
            allowPlayers = !allowPlayers;
            b.setMessage(playersLabel());
        }).bounds(bx, top + 28 + 26 * 5, ConfigPanelLayout.INPUT_WIDTH, 18).build());

        int noteStart = top + 28 + 26 * 6;
        int buttons = noteStart + ConfigPanelLayout.noteHeight(noteLines.size() + 1) + 6;
        int x = left;
        addRenderableWidget(Button.builder(Component.literal("Save"), b -> save())
            .bounds(x, buttons, saveW, ConfigPanelLayout.BUTTON_HEIGHT).build());
        x += saveW + 10;
        addRenderableWidget(Button.builder(Component.literal("Defaults"), b -> {
            distanceBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_DISTANCE));
            costBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_COST));
            minBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_MIN_COST));
            cooldownBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_COOLDOWN));
            delayBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_PLAYER_DELAY));
            allowPlayers = true;
            playersButton.setMessage(playersLabel());
        }).bounds(x, buttons, defW, ConfigPanelLayout.BUTTON_HEIGHT).build());
        x += defW + 10;
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
            .bounds(x, buttons, cancelW, ConfigPanelLayout.BUTTON_HEIGHT).build());
        setInitialFocus(distanceBox);
    }

    private EditBox field(int row, int maxLength, int value, String name, int bx) {
        var box = new EditBox(font, bx, top + 28 + 26 * row, ConfigPanelLayout.INPUT_WIDTH, 18, Component.literal(name));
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
        return minecraft != null && minecraft.level != null && minecraft.getSingleplayerServer() == null
            && ClientPlayNetworking.canSend(ConfigPacket.TYPE);
    }

    private void save() {
        if (remote()) {
            ClientPlayNetworking.send(new ConfigPacket(distance(), cost(), minCost(), cooldown(), playerDelay(), allowPlayers));
        } else {
            RinneganSwapConfig.set(distance(), cost(), minCost(), cooldown(), playerDelay(), allowPlayers);
            RinneganSwapConfig.save();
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

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractBackground(g, mouseX, mouseY, delta);
        if (metrics != null) ConfigPanelLayout.drawBevelledPanel(g, metrics);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int white = 0xffffffff;
        int grey = 0xff9a9da5;
        g.text(font, "Ric's Rinnegan Swap configuration", left, top, 0xffffdf77, false);
        for (int i = 0; i < LABELS.size(); i++) {
            g.text(font, LABELS.get(i), left, top + 33 + 26 * i, white, false);
        }

        int d = distance();
        int c = cost();
        int m = minCost();
        String samples = sample(d, c, m, 0.25) + "  " + sample(d, c, m, 0.5) + "  " + sample(d, c, m, 1.0);
        String formula = "Cost = max cost x blocks / max distance:";
        String where = remote()
            ? "World settings: only operators can save."
            : "Servers read config/rics_rinnegan_swap.json.";

        int y = top + 28 + 26 * 6;
        g.text(font, formula, left, y, grey, false);
        y += ConfigPanelLayout.NOTE_LINE;
        g.text(font, samples, left + 8, y, 0xffdddddd, false);
        y += ConfigPanelLayout.NOTE_LINE;
        for (FormattedCharSequence line : ConfigPanelLayout.wrap(font, where, contentW)) {
            g.text(font, line, left, y, grey, false);
            y += ConfigPanelLayout.NOTE_LINE;
        }
    }

    /** One sample with units on both numbers, short enough for three on one line. */
    private static String sample(int distance, int cost, int min, double fraction) {
        int blocks = (int) Math.round(distance * fraction);
        return blocks + " bl = " + RinneganSwapConfig.cost(blocks, distance, cost, min) + " lv";
    }
}
