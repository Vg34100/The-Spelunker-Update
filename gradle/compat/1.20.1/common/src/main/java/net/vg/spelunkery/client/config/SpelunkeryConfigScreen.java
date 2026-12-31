package net.vg.spelunkery.client.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.vg.spelunkery.config.ConfigSpec;
import net.vg.spelunkery.config.SpelunkeryConfig;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Settings screen in the vanilla options style: a page of category buttons, and one page of vanilla
 * buttons and sliders per category. Done saves, Cancel drops the edits.
 */
public class SpelunkeryConfigScreen extends OptionsSubScreen {
    public enum Page {
        MAIN, WORLD, CAVE_LIFE, FOUNDRY
    }

    private final Page page;
    private final Map<ConfigSpec.Key<?>, Object> edits = new LinkedHashMap<>();
    private Button done;
    private OptionsList list;

    public SpelunkeryConfigScreen(Screen parent) {
        this(parent, Page.MAIN);
    }

    public SpelunkeryConfigScreen(Screen parent, Page page) {
        super(parent, Minecraft.getInstance().options, Component.translatable("spelunkery.config.title." + page.name().toLowerCase(java.util.Locale.ROOT)));
        this.page = page;
    }

    // 1.20.1: no layout-based OptionsSubScreen yet; same widgets placed by hand.
    @Override
    protected void init() {
        list = new OptionsList(minecraft, width, height, 32, height - 32, 25);
        if (page == Page.MAIN) {
            List<AbstractWidget> buttons = new ArrayList<>();
            buttons.add(pageButton(Page.WORLD));
            buttons.add(pageButton(Page.CAVE_LIFE));
            buttons.add(pageButton(Page.FOUNDRY));
            for (int index = 0; index < buttons.size(); index++) {
                AbstractWidget button = buttons.get(index);
                button.setX(width / 2 - 155 + (index % 2) * 160);
                button.setY(45 + (index / 2) * 25);
                addRenderableWidget(button);
            }
        } else {
            list.addSmall(options().toArray(new OptionInstance<?>[0]));
            addWidget(list);
        }
        boolean editable = page != Page.MAIN;
        done = addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - (editable ? 155 : 100), height - 27, editable ? 150 : 200, 20).build());
        if (editable) {
            addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> cancel()).bounds(width / 2 + 5, height - 27, 150, 20).build());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (page == Page.MAIN) {
            renderBackground(graphics);
            graphics.drawCenteredString(font, title, width / 2, 15, 0xFFFFFF);
            super.render(graphics, mouseX, mouseY, delta);
        } else {
            basicListRender(graphics, list, mouseX, mouseY, delta);
        }
    }

    private Button pageButton(Page target) {
        return Button.builder(Component.translatable("spelunkery.config.title." + target.name().toLowerCase(java.util.Locale.ROOT)),
                button -> SpelunkeryScreens.open(new SpelunkeryConfigScreen(this, target))).width(150).build();
    }

    private List<OptionInstance<?>> options() {
        List<OptionInstance<?>> options = new ArrayList<>();
        switch (page) {
            case WORLD -> {
                options.add(bool(SpelunkeryConfig.BIOME_CRYSTAL_CAVERNS));
                options.add(bool(SpelunkeryConfig.BIOME_MARBLE_CAVES));
                options.add(bool(SpelunkeryConfig.BIOME_MAGMA_VAULTS));
                options.add(bool(SpelunkeryConfig.BIOME_FUNGAL_GROTTOS));
                for (ConfigSpec.Key<Double> rate : SpelunkeryConfig.rateKeys().values()) {
                    options.add(rate(rate));
                }
            }
            case CAVE_LIFE -> {
                options.add(bool(SpelunkeryConfig.CAVE_LIFE_SPAWNING));
                options.add(integer(SpelunkeryConfig.CAVE_LIFE_CAP, 0, 64, 1));
                options.add(integer(SpelunkeryConfig.CAVE_LIFE_INTERVAL, 1, 120, 20));
                options.add(percent(SpelunkeryConfig.BAT_WING_CHANCE));
                options.add(integer(SpelunkeryConfig.DANGER_SENSE_RADIUS, 4, 64, 1));
            }
            case FOUNDRY -> {
                options.add(decimal(SpelunkeryConfig.FOUNDRY_SPEED, 1, 100, 0.1D));
                options.add(decimal(SpelunkeryConfig.FOUNDRY_LAVA_COST, 0, 16, 0.25D));
                options.add(bool(SpelunkeryConfig.ORE_BONUS_XP));
                options.add(bool(SpelunkeryConfig.ARCHAEOLOGY));
                options.add(bool(SpelunkeryConfig.FOUNDRY_ORE_DOUBLING));
                options.add(bool(SpelunkeryConfig.VILLAGER_TRADES));
            }
            default -> {
            }
        }
        return options;
    }

    private static String label(ConfigSpec.Key<?> key) {
        return "spelunkery.config." + key.name();
    }

    @SuppressWarnings("unchecked")
    private <T> T current(ConfigSpec.Key<T> key) {
        return edits.containsKey(key) ? (T) edits.get(key) : SpelunkeryConfig.get(key);
    }

    private <T> Consumer<T> edit(ConfigSpec.Key<T> key) {
        return value -> edits.put(key, value);
    }

    private OptionInstance<Boolean> bool(ConfigSpec.Key<Boolean> key) {
        return OptionInstance.createBoolean(label(key), OptionInstance.cachedConstantTooltip(Component.translatable(label(key) + ".tooltip")),
                current(key), value -> edits.put(key, value));
    }

    /** An integer setting as a vanilla slider; {@code step} scales the slider position into the value. */
    private OptionInstance<Integer> integer(ConfigSpec.Key<Integer> key, int min, int max, int step) {
        Consumer<Integer> set = edit(key);
        return new OptionInstance<>(label(key), OptionInstance.cachedConstantTooltip(Component.translatable(label(key) + ".tooltip")),
                (caption, position) -> Options.genericValueLabel(caption, Component.literal(Integer.toString(position * step))),
                new OptionInstance.IntRange(min, max), Math.max(min, Math.min(max, current(key) / step)), position -> set.accept(position * step));
    }

    private OptionInstance<Integer> decimal(ConfigSpec.Key<Double> key, int min, int max, double step) {
        Consumer<Double> set = edit(key);
        return new OptionInstance<>(label(key), OptionInstance.cachedConstantTooltip(Component.translatable(label(key) + ".tooltip")),
                (caption, position) -> Options.genericValueLabel(caption, Component.literal(format(position * step) + "x")),
                new OptionInstance.IntRange(min, max), Math.max(min, Math.min(max, (int) Math.round(current(key) / step))),
                position -> set.accept(Math.round(position * step * 100.0D) / 100.0D));
    }

    /** World generation rates: 0% turns the feature off. */
    private OptionInstance<Integer> rate(ConfigSpec.Key<Double> key) {
        Consumer<Double> set = edit(key);
        return new OptionInstance<>(label(key), OptionInstance.cachedConstantTooltip(Component.translatable(label(key) + ".tooltip")),
                (caption, position) -> Options.genericValueLabel(caption, position == 0 ? CommonComponents.OPTION_OFF : Component.literal(position * 5 + "%")),
                new OptionInstance.IntRange(0, 80), Math.max(0, Math.min(80, (int) Math.round(current(key) * 20.0D))),
                position -> set.accept(position / 20.0D));
    }

    private OptionInstance<Integer> percent(ConfigSpec.Key<Double> key) {
        Consumer<Double> set = edit(key);
        return new OptionInstance<>(label(key), OptionInstance.cachedConstantTooltip(Component.translatable(label(key) + ".tooltip")),
                (caption, position) -> Options.genericValueLabel(caption, Component.literal(position + "%")),
                new OptionInstance.IntRange(0, 100), (int) Math.round(current(key) * 100.0D), position -> set.accept(position / 100.0D));
    }

    private static String format(double value) {
        String text = String.format(java.util.Locale.ROOT, "%.2f", value);
        return text.replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    @Override
    public void onClose() {
        if (!edits.isEmpty()) {
            try {
                SpelunkeryConfig.save(edits);
            } catch (IOException | RuntimeException failure) {
                SpelunkeryConfig.LOGGER.error("Could not save Spelunkery settings", failure);
                if (done != null) {
                    done.setMessage(Component.translatable("spelunkery.config.save_failed"));
                }
                return;
            }
        }
        super.onClose();
    }

    private void cancel() {
        edits.clear();
        super.onClose();
    }
}
