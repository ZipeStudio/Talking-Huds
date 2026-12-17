package me.zipestudio.talkinghuds.mixin;

import me.zipestudio.talkinghuds.config.TalkingHudsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "su.plo.voice.client.render.voice.OverlayRenderer", remap = false)
public class PlasmoVoiceIconsMixin {

	@Inject(method = {"renderIcon", "renderEntity", "onRender"}, at = @At("HEAD"), cancellable = true, require = 0, remap = false)
	private void talking_huds$hideOverlay(CallbackInfo ci) {
		TalkingHudsConfig config = TalkingHudsConfig.getInstance();
		if (config.isEnableMod() && config.isUsePlasmoVoice()) {
			ci.cancel();
		}
	}
}
