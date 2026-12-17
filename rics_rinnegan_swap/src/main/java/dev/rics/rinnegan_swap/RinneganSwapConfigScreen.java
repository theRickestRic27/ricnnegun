package dev.rics.rinnegan_swap;

import java.util.ArrayList;
import java.util.List;
import dev.rics.common_lib.ui.ConfigActionRow;
import dev.rics.common_lib.ui.ConfigPanelLayout;
import dev.rics.common_lib.ui.DigitEditBox;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Client-side configuration screen (Mod Menu / keybind). Panel via Ric's Common Lib 1.1+. */
final class RinneganSwapConfigScreen extends Screen {
    private static final List<String> LABEL_KEYS = List.of(
        "gui.rics_rinnegan_swap.config.distance",
        "gui.rics_rinnegan_swap.config.cost",
        "gui.rics_rinnegan_swap.config.min_cost",
        "gui.rics_rinnegan_swap.config.cooldown",
        "gui.rics_rinnegan_swap.config.delay",
        "gui.rics_rinnegan_swap.config.players");
    private List<String> labels = List.of();

    private final Screen parent;
    private ConfigPanelLayout.Metrics metrics;
    private DigitEditBox distanceBox;
    private DigitEditBox costBox;
    private DigitEditBox minBox;
    private DigitEditBox cooldownBox;
    private DigitEditBox delayBox;
    private Button playersButton;
    private boolean allowPlayers;
    private List<FormattedCharSequence> noteLines = List.of();
    private int left;
    private int top;
    private int contentW;

    RinneganSwapConfigScreen(Screen parent) {
        super(Component.translatable("gui.rics_rinnegan_swap.config.screen"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        labels = new ArrayList<>(LABEL_KEYS.size());
        for (String key : LABEL_KEYS) labels.add(Component.translatable(key).getString());
        int rowW = ConfigActionRow.rowWidth(font);
        int preferredW = ConfigPanelLayout.fitContentWidth(
            font, labels, ConfigPanelLayout.INPUT_WIDTH, 8, ConfigPanelLayout.DEFAULT_CONTENT_WIDTH, rowW);

        String formula = Component.translatable("gui.rics_rinnegan_swap.config.formula").getString();
        String where = Component.translatable(remote()
            ? "gui.rics_rinnegan_swap.config.note.world"
            : "gui.rics_rinnegan_swap.config.note.file").getString();

        int preferredH = 28 + 26 * 6 + 11 + 11 + 11 + 8 + 20;
        metrics = ConfigPanelLayout.layout(width, height, preferredW, preferredH);
        left = metrics.left();
        top = metrics.top();
        contentW = metrics.contentW();

        noteLines = new ArrayList<>();
        noteLines.addAll(ConfigPanelLayout.wrap(font, formula, contentW));
        noteLines.addAll(ConfigPanelLayout.wrap(font, where, contentW));
        preferredH = 28 + 26 * 6 + ConfigPanelLayout.noteHeight(noteLines.size() + 1) + 8 + 20;
        metrics = ConfigPanelLayout.layout(width, height, preferredW, preferredH);
        left = metrics.left();
        top = metrics.top();
        contentW = metrics.contentW();

        int bx = ConfigPanelLayout.inputX(left, contentW);
        distanceBox = field(0, 3, RinneganSwapConfig.maxDistance(), "gui.rics_rinnegan_swap.config.field.distance", bx);
        costBox = field(1, 4, RinneganSwapConfig.maxCost(), "gui.rics_rinnegan_swap.config.field.cost", bx);
        minBox = field(2, 4, RinneganSwapConfig.minCost(), "gui.rics_rinnegan_swap.config.field.min_cost", bx);
        cooldownBox = field(3, 3, RinneganSwapConfig.cooldownSeconds(), "gui.rics_rinnegan_swap.config.field.cooldown", bx);
        delayBox = field(4, 2, RinneganSwapConfig.playerDelaySeconds(), "gui.rics_rinnegan_swap.config.field.delay", bx);
        allowPlayers = RinneganSwapConfig.allowPlayerSwap();
        playersButton = addRenderableWidget(ConfigActionRow.onOffToggle(
            bx, top + 28 + 26 * 5,
            () -> allowPlayers,
            v -> allowPlayers = v));

        int noteStart = top + 28 + 26 * 6;
        int buttons = noteStart + ConfigPanelLayout.noteHeight(noteLines.size() + 1) + 6;
        ConfigActionRow.add(
            this::addRenderableWidget,
            font,
            left,
            buttons,
            this::save,
            this::defaults,
            this::onClose);
        setInitialFocus(distanceBox);
    }

    private DigitEditBox field(int row, int maxLength, int value, String name, int bx) {
        DigitEditBox box = DigitEditBox.create(
            font, bx, top + 28 + 26 * row, maxLength, value, Component.translatable(name));
        addRenderableWidget(box);
        return box;
    }

    private void defaults() {
        distanceBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_DISTANCE));
        costBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_COST));
        minBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_MIN_COST));
        cooldownBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_COOLDOWN));
        delayBox.setValue(Integer.toString(RinneganSwapConfig.DEFAULT_PLAYER_DELAY));
        allowPlayers = true;
        playersButton.setMessage(ConfigActionRow.onOffLabel(true));
    }

    private int distance() {
        return distanceBox.parseClamped(
            RinneganSwapConfig.maxDistance(),
            RinneganSwapConfig.MIN_DISTANCE,
            RinneganSwapConfig.MAX_DISTANCE);
    }

    private int cost() {
        return costBox.parseClamped(
            RinneganSwapConfig.maxCost(),
            RinneganSwapConfig.LOWEST_COST,
            RinneganSwapConfig.MAX_COST);
    }

    private int minCost() {
        return minBox.parseClamped(RinneganSwapConfig.minCost(), RinneganSwapConfig.LOWEST_COST, cost());
    }

    private int cooldown() {
        return cooldownBox.parseClamped(RinneganSwapConfig.cooldownSeconds(), 0, RinneganSwapConfig.MAX_COOLDOWN);
    }

    private int playerDelay() {
        return delayBox.parseClamped(
            RinneganSwapConfig.playerDelaySeconds(), 0, RinneganSwapConfig.MAX_PLAYER_DELAY);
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
        g.text(font, Component.translatable("gui.rics_rinnegan_swap.config.heading").getString(),
            left, top, 0xffffdf77, false);
        for (int i = 0; i < labels.size(); i++) {
            g.text(font, labels.get(i), left, top + 33 + 26 * i, white, false);
        }

        int d = distance();
        int c = cost();
        int m = minCost();
        String samples = sample(d, c, m, 0.25) + "  " + sample(d, c, m, 0.5) + "  " + sample(d, c, m, 1.0);
        String formula = Component.translatable("gui.rics_rinnegan_swap.config.formula").getString();
        String where = Component.translatable(remote()
            ? "gui.rics_rinnegan_swap.config.note.world"
            : "gui.rics_rinnegan_swap.config.note.file").getString();

        int y = top + 28 + 26 * 6;
        for (FormattedCharSequence line : ConfigPanelLayout.wrap(font, formula, contentW)) {
            g.text(font, line, left, y, grey, false);
            y += ConfigPanelLayout.NOTE_LINE;
        }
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
        return Component.translatable("gui.rics_rinnegan_swap.config.sample",
            blocks, RinneganSwapConfig.cost(blocks, distance, cost, min)).getString();
    }
}
