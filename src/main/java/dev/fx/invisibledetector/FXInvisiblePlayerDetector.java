package dev.fx.invisibledetector;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FXInvisiblePlayerDetector implements ClientModInitializer {
	public static final String MOD_ID = "fx_invisible_player_detector";
	public static final Logger LOGGER = LoggerFactory.getLogger("FX Invisible Player Detector");

	private static KeyMapping openGuiKey;

	@Override
	public void onInitializeClient() {
		DetectorConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		openGuiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key." + MOD_ID + ".open_gui",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_O,
				category));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (openGuiKey.consumeClick()) {
				if (mc.gui.screen() == null && mc.player != null) {
					mc.gui.setScreen(new DetectorScreen());
				}
			}
			Detector.tick(mc);
		});

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(MOD_ID, "overlay"),
				Overlay::render);

		LOGGER.info("FX Invisible Player Detector loaded");
	}
}
