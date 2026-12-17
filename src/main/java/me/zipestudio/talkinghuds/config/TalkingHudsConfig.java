package me.zipestudio.talkinghuds.config;

import lombok.*;
import me.zipestudio.talkinghuds.TalkingHuds;
import me.zipestudio.talkinghuds.config.option.AccentColor;
import me.zipestudio.talkinghuds.config.option.DisplayMode;
import me.zipestudio.talkinghuds.config.option.HudAnchor;
import me.zipestudio.talkinghuds.config.option.SpeakingAnimation;
import me.zipestudio.talkinghuds.utils.CodecUtils;
import me.zipestudio.talkinghuds.utils.ConfigUtils;
import net.minecraft.util.Mth;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import static me.zipestudio.talkinghuds.utils.CodecUtils.option;

@Getter
@Setter
@AllArgsConstructor
public class TalkingHudsConfig {

	public static final int HEAD_SIZE_MIN = 8;
	public static final int HEAD_SIZE_MAX = 32;
	public static final double FADE_MIN = 0.0;
	public static final double FADE_MAX = 5.0;
	public static final int MAX_TALKERS_MIN = 1;
	public static final int MAX_TALKERS_MAX = 12;
	public static final int OFFSET_LIMIT = 10000;
	public static final int NAME_LENGTH_MIN = 3;
	public static final int NAME_LENGTH_MAX = 16;

	public static final Codec<TalkingHudsConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			option("enableMod", true, Codec.BOOL, TalkingHudsConfig::isEnableMod),
			option("usePlasmoVoice", true, Codec.BOOL, TalkingHudsConfig::isUsePlasmoVoice),
			option("useSimpleVoiceChat", true, Codec.BOOL, TalkingHudsConfig::isUseSimpleVoiceChat),
			option("displayMode", DisplayMode.HEADS_ROW, DisplayMode.CODEC, TalkingHudsConfig::getDisplayMode),
			option("hudAnchor", HudAnchor.TOP_LEFT, HudAnchor.CODEC, TalkingHudsConfig::getHudAnchor),
			option("offset", List.of(0, 0), Codec.INT.listOf(), config -> List.of(config.getOffsetX(), config.getOffsetY())),
			option("headSize", 10, Codec.INT, TalkingHudsConfig::getHeadSize),
			option("speakingAnimation", SpeakingAnimation.PULSE, SpeakingAnimation.CODEC, TalkingHudsConfig::getSpeakingAnimation),
			option("highlight", true, Codec.BOOL, TalkingHudsConfig::isHighlight),
			option("accentColor", AccentColor.PLAYER, AccentColor.CODEC, TalkingHudsConfig::getAccentColor),
			option("showNames", false, Codec.BOOL, TalkingHudsConfig::isShowNames),
			option("nameLength", NAME_LENGTH_MAX, Codec.INT, TalkingHudsConfig::getNameLength),
			option("showSelf", false, Codec.BOOL, TalkingHudsConfig::isShowSelf),
			option("maxTalkers", 4, Codec.INT, TalkingHudsConfig::getMaxTalkers),
			option("backgroundOpacity", 50, Codec.INT, TalkingHudsConfig::getBackgroundOpacity),
			option("fadeSeconds", 1.2, Codec.DOUBLE, TalkingHudsConfig::getFadeSeconds)
	).apply(instance, (enableMod, usePlasmoVoice, useSimpleVoiceChat, displayMode, hudAnchor, offset, headSize,
			speakingAnimation, highlight, accentColor, showNames, nameLength, showSelf, maxTalkers, backgroundOpacity, fadeSeconds) ->
			new TalkingHudsConfig(enableMod, usePlasmoVoice, useSimpleVoiceChat, displayMode, hudAnchor,
					offset.isEmpty() ? 0 : offset.get(0), offset.size() < 2 ? 0 : offset.get(1), headSize, speakingAnimation,
					highlight, accentColor, showNames, nameLength, showSelf, maxTalkers, backgroundOpacity, fadeSeconds)));

	private static final Logger LOGGER = LoggerFactory.getLogger(TalkingHuds.MOD_NAME + "/Config");

	private static TalkingHudsConfig INSTANCE;

	private boolean enableMod;
	private boolean usePlasmoVoice;
	private boolean useSimpleVoiceChat;
	private DisplayMode displayMode;
	private HudAnchor hudAnchor;
	private int offsetX;
	private int offsetY;
	private int headSize;
	private SpeakingAnimation speakingAnimation;
	private boolean highlight;
	private AccentColor accentColor;
	private boolean showNames;
	private int nameLength;
	private boolean showSelf;
	private int maxTalkers;
	private int backgroundOpacity;
	private double fadeSeconds;

	private TalkingHudsConfig() { throw new IllegalArgumentException(); }

	public static TalkingHudsConfig getInstance() {
		return INSTANCE == null ? reload() : INSTANCE;
	}

	public static TalkingHudsConfig reload() {
		return INSTANCE = TalkingHudsConfig.read();
	}

	public static TalkingHudsConfig getNewInstance() {
		return CodecUtils.parseNewInstanceHacky(CODEC);
	}

	private static TalkingHudsConfig read() {
		return ConfigUtils.readConfig(CODEC, configFile(), LOGGER).clamp();
	}

	public void saveAsync() {
		CompletableFuture.runAsync(this::save);
	}

	public void save() {
		ConfigUtils.saveConfig(this, CODEC, configFile(), LOGGER);
	}

	public TalkingHudsConfig clamp() {
		//? if <1.21.6 {
		/*if (this.displayMode == DisplayMode.LOCATOR_BAR) {
			this.displayMode = DisplayMode.HEADS_ROW;
		}
		*///?}
		this.headSize = Math.clamp(this.headSize, HEAD_SIZE_MIN, HEAD_SIZE_MAX);
		this.nameLength = Math.clamp(this.nameLength, NAME_LENGTH_MIN, NAME_LENGTH_MAX);
		this.maxTalkers = Math.clamp(this.maxTalkers, MAX_TALKERS_MIN, MAX_TALKERS_MAX);
		this.backgroundOpacity = Math.clamp(this.backgroundOpacity, 0, 100);
		this.fadeSeconds = Math.clamp(this.fadeSeconds, FADE_MIN, FADE_MAX);
		this.offsetX = Math.clamp(this.offsetX, -OFFSET_LIMIT, OFFSET_LIMIT);
		this.offsetY = Math.clamp(this.offsetY, -OFFSET_LIMIT, OFFSET_LIMIT);
		return this;
	}

	public void setHudAnchor(HudAnchor hudAnchor) {
		if (this.hudAnchor != hudAnchor) {
			this.offsetX = 0;
			this.offsetY = 0;
		}
		this.hudAnchor = hudAnchor;
	}

	public long getFadeMs() {
		return (long) (this.fadeSeconds * 1000.0);
	}

	private static File configFile() {
		return getConfigDir().resolve(TalkingHuds.MOD_ID + ".json5").toFile();
	}

	//? if fabric {
	public static Path getConfigDir() {
		return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir();
	}
	//?} else if neoforge {
	/*public static Path getConfigDir() {
		return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
	}
	*///?} elif forge {
	/*public static Path getConfigDir() {
		return net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get();
	}
	*///?}

}
