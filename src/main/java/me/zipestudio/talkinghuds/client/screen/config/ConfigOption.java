package me.zipestudio.talkinghuds.client.screen.config;

import me.zipestudio.talkinghuds.TalkingHuds;
import me.zipestudio.talkinghuds.config.TalkingHudsConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.function.ObjDoubleConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;

public sealed interface ConfigOption permits ConfigOption.Toggle, ConfigOption.Choice, ConfigOption.Slider {

	String key();

	void reset(TalkingHudsConfig config, TalkingHudsConfig defaults);

	default MutableComponent label() {
		return TalkingHuds.text("config.option." + key() + ".name");
	}

	default MutableComponent tooltip() {
		return TalkingHuds.text("config.option." + key() + ".description");
	}

	record Toggle(String key, Predicate<TalkingHudsConfig> getter, BiConsumer<TalkingHudsConfig, Boolean> setter) implements ConfigOption {

		public boolean get(TalkingHudsConfig config) {
			return getter.test(config);
		}

		public void set(TalkingHudsConfig config, boolean value) {
			setter.accept(config, value);
		}

		@Override
		public void reset(TalkingHudsConfig config, TalkingHudsConfig defaults) {
			set(config, get(defaults));
		}
	}

	record Choice<T>(String key, Supplier<T[]> values, Function<T, Component> text,
	                 Function<TalkingHudsConfig, T> getter, BiConsumer<TalkingHudsConfig, T> setter,
	                 int columns, @Nullable CellIcon<T> icon,
	                 @Nullable Function<TalkingHudsConfig, Component> custom) implements ConfigOption {

		public Choice(String key, Supplier<T[]> values, Function<T, Component> text,
		              Function<TalkingHudsConfig, T> getter, BiConsumer<TalkingHudsConfig, T> setter) {
			this(key, values, text, getter, setter, 1, null, null);
		}

		public Component valueText(TalkingHudsConfig config) {
			Component label = custom == null ? null : custom.apply(config);
			return label != null ? label : text.apply(get(config));
		}

		public T get(TalkingHudsConfig config) {
			return getter.apply(config);
		}

		public void set(TalkingHudsConfig config, T value) {
			setter.accept(config, value);
		}

		@Override
		public void reset(TalkingHudsConfig config, TalkingHudsConfig defaults) {
			set(config, get(defaults));
		}
	}

	interface CellIcon<T> {
		void draw(GuiGraphicsExtractor graphics, T value, int centerX, int centerY, int argb);
	}

	record Slider(String key, double min, double max, double step, DoubleFunction<String> format,
	              ToDoubleFunction<TalkingHudsConfig> getter, ObjDoubleConsumer<TalkingHudsConfig> setter) implements ConfigOption {

		public double get(TalkingHudsConfig config) {
			return getter.applyAsDouble(config);
		}

		public void set(TalkingHudsConfig config, double value) {
			setter.accept(config, snap(value));
		}

		public double snap(double value) {
			double snapped = Math.round(value / step) * step;
			return Math.clamp(snapped, min, max);
		}

		@Override
		public void reset(TalkingHudsConfig config, TalkingHudsConfig defaults) {
			set(config, get(defaults));
		}
	}
}
