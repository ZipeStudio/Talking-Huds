package me.zipestudio.talkinghuds.client.screen.config;

import me.zipestudio.talkinghuds.TalkingHuds;
import me.zipestudio.talkinghuds.client.render.Draw;
import me.zipestudio.talkinghuds.client.screen.config.ConfigOption.Choice;
import me.zipestudio.talkinghuds.client.screen.config.ConfigOption.Slider;
import me.zipestudio.talkinghuds.client.screen.config.ConfigOption.Toggle;
import me.zipestudio.talkinghuds.config.TalkingHudsConfig;
import me.zipestudio.talkinghuds.config.option.AccentColor;
import me.zipestudio.talkinghuds.config.option.DisplayMode;
import me.zipestudio.talkinghuds.config.option.HudAnchor;
import me.zipestudio.talkinghuds.config.option.SpeakingAnimation;
import me.zipestudio.talkinghuds.utils.EnumWithText;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class ConfigOptions {

	public static final Toggle ENABLE_MOD =
			new Toggle("enable_mod", TalkingHudsConfig::isEnableMod, TalkingHudsConfig::setEnableMod);
	public static final Toggle PLASMO_VOICE =
			new Toggle("plasmo_voice", TalkingHudsConfig::isUsePlasmoVoice, TalkingHudsConfig::setUsePlasmoVoice);
	public static final Toggle SIMPLE_VOICE_CHAT =
			new Toggle("simple_voice_chat", TalkingHudsConfig::isUseSimpleVoiceChat, TalkingHudsConfig::setUseSimpleVoiceChat);

	public static final Choice<DisplayMode> DISPLAY_MODE = new Choice<>("display_mode", DisplayMode::selectable,
			EnumWithText::getText, TalkingHudsConfig::getDisplayMode, TalkingHudsConfig::setDisplayMode);
	public static final Choice<HudAnchor> POSITION = new Choice<>("position", HudAnchor::values,
			EnumWithText::getText, TalkingHudsConfig::getHudAnchor, (config, anchor) -> {
				config.setHudAnchor(anchor);
				config.setOffsetX(0);
				config.setOffsetY(0);
			}, 3, ConfigOptions::drawPosition,
			config -> config.getOffsetX() != 0 || config.getOffsetY() != 0 ? TalkingHuds.text("config.position.custom") : null);
	public static final Slider HEAD_SIZE = new Slider("head_size", TalkingHudsConfig.HEAD_SIZE_MIN, TalkingHudsConfig.HEAD_SIZE_MAX, 1,
			value -> (int) value + " px", TalkingHudsConfig::getHeadSize, (config, value) -> config.setHeadSize((int) value));
	public static final Slider MAX_SHOWN = new Slider("max_shown", TalkingHudsConfig.MAX_TALKERS_MIN, TalkingHudsConfig.MAX_TALKERS_MAX, 1,
			value -> String.valueOf((int) value), TalkingHudsConfig::getMaxTalkers, (config, value) -> config.setMaxTalkers((int) value));

	public static final Toggle SHOW_SELF =
			new Toggle("show_self", TalkingHudsConfig::isShowSelf, TalkingHudsConfig::setShowSelf);
	public static final Toggle SHOW_NAMES =
			new Toggle("show_names", TalkingHudsConfig::isShowNames, TalkingHudsConfig::setShowNames);
	public static final Slider NAME_LENGTH = new Slider("name_length", TalkingHudsConfig.NAME_LENGTH_MIN, TalkingHudsConfig.NAME_LENGTH_MAX, 1,
			value -> String.valueOf((int) value), TalkingHudsConfig::getNameLength, (config, value) -> config.setNameLength((int) value));
	public static final Slider FADE = new Slider("fade_time", TalkingHudsConfig.FADE_MIN, TalkingHudsConfig.FADE_MAX, 0.1,
			value -> String.format("%.1f s", value), TalkingHudsConfig::getFadeSeconds, TalkingHudsConfig::setFadeSeconds);

	public static final Choice<SpeakingAnimation> ANIMATION = new Choice<>("animation", SpeakingAnimation::values,
			EnumWithText::getText, TalkingHudsConfig::getSpeakingAnimation, TalkingHudsConfig::setSpeakingAnimation);
	public static final Toggle HIGHLIGHT =
			new Toggle("highlight", TalkingHudsConfig::isHighlight, TalkingHudsConfig::setHighlight);
	public static final Choice<AccentColor> COLOR = new Choice<>("color", AccentColor::values,
			EnumWithText::getText, TalkingHudsConfig::getAccentColor, TalkingHudsConfig::setAccentColor);
	public static final Slider BACKGROUND = new Slider("background", 0, 100, 5,
			value -> (int) value + "%", TalkingHudsConfig::getBackgroundOpacity, (config, value) -> config.setBackgroundOpacity((int) value));

	private ConfigOptions() {
	}

	private static final int SCREEN_ICON_WIDTH = 15;
	private static final int SCREEN_ICON_HEIGHT = 10;
	private static final int MARKER_WIDTH = 5;
	private static final int MARKER_HEIGHT = 2;

	private static void drawPosition(GuiGraphicsExtractor graphics, HudAnchor anchor, int centerX, int centerY, int argb) {
		int left = centerX - SCREEN_ICON_WIDTH / 2;
		int top = centerY - SCREEN_ICON_HEIGHT / 2;
		Draw.frame(graphics, left, top, left + SCREEN_ICON_WIDTH, top + SCREEN_ICON_HEIGHT, 1, Draw.fade(argb, 0.6f));
		int innerWidth = SCREEN_ICON_WIDTH - 4 - MARKER_WIDTH;
		int innerHeight = SCREEN_ICON_HEIGHT - 4 - MARKER_HEIGHT;
		int markerLeft = left + 2 + innerWidth * anchor.column() / 2;
		int markerTop = top + 2 + innerHeight * anchor.row() / 2;
		graphics.fill(markerLeft, markerTop, markerLeft + MARKER_WIDTH, markerTop + MARKER_HEIGHT, argb);
	}
}
