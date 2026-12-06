package dev.fx.invisibledetector;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/** Settings screen opened with the O key. Press Esc or Done to save and close. */
public class DetectorScreen extends Screen {
	private static final int W = 220, H = 20, STEP = 24;

	public DetectorScreen() {
		super(Component.literal("FX Invisible Player Detector"));
	}

	@Override
	protected void init() {
		DetectorConfig cfg = DetectorConfig.get();
		int x = this.width / 2 - W / 2;
		int top = Math.max(28, this.height / 2 - 100);

		int titleW = this.font.width(this.title);
		addRenderableWidget(new StringWidget(this.width / 2 - titleW / 2, top - 16, titleW, 9, this.title, this.font));

		int row = 0;
		row(x, top, row++, () -> onOff("Detection", cfg.enabled), () -> cfg.enabled = !cfg.enabled);
		row(x, top, row++, () -> onOff("Player Outlines", cfg.outlines), () -> cfg.outlines = !cfg.outlines);
		row(x, top, row++, () -> onOff("Player Names", cfg.names), () -> cfg.names = !cfg.names);
		row(x, top, row++, () -> onOff("Distance Display", cfg.distance), () -> cfg.distance = !cfg.distance);
		row(x, top, row++, () -> Component.literal("Outline Color: " + cfg.colorName()), cfg::cycleColor);
		row(x, top, row++, () -> Component.literal("Max Distance: " + cfg.maxDistance + " blocks"), cfg::cycleDistance);
		row(x, top, row++, () -> onOff("Require Line of Sight", cfg.requireLineOfSight),
				() -> cfg.requireLineOfSight = !cfg.requireLineOfSight);

		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(x, top + row * STEP + 6, W, H).build());
	}

	private void row(int x, int top, int row, Supplier<Component> label, Runnable action) {
		addRenderableWidget(Button.builder(label.get(), b -> {
			action.run();
			b.setMessage(label.get());
		}).bounds(x, top + row * STEP, W, H).build());
	}

	private static Component onOff(String name, boolean value) {
		return Component.literal(name + ": " + (value ? "ON" : "OFF"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		DetectorConfig.save();
		super.onClose();
	}
}
