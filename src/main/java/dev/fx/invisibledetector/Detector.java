package dev.fx.invisibledetector;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds invisible players among the entities the client ALREADY has loaded.
 * It only reads the invisible flag the server synced to this client; it never
 * requests, guesses or tracks anything the server did not send.
 *
 * Scanning runs every few ticks (not every frame) and the result is cached
 * for the renderer, which keeps the per-frame cost tiny.
 */
public final class Detector {
	public record Target(AbstractClientPlayer player, String name) {}

	private static volatile List<Target> targets = List.of();
	private static int tickCounter = 0;

	private Detector() {}

	public static List<Target> targets() {
		return targets;
	}

	public static void tick(Minecraft mc) {
		DetectorConfig cfg = DetectorConfig.get();
		ClientLevel level = mc.level;
		if (!cfg.enabled || level == null || mc.player == null) {
			targets = List.of();
			tickCounter = 0;
			return;
		}
		if (++tickCounter < cfg.scanIntervalTicks) {
			return;
		}
		tickCounter = 0;

		double maxSq = (double) cfg.maxDistance * cfg.maxDistance;
		List<Target> found = null;
		for (AbstractClientPlayer other : level.players()) {
			if (other == mc.player || other.isRemoved() || other.isSpectator() || !other.isInvisible()) {
				continue;
			}
			if (other.distanceToSqr(mc.player) > maxSq) {
				continue;
			}
			if (cfg.requireLineOfSight && !mc.player.hasLineOfSight(other)) {
				continue;
			}
			if (found == null) {
				found = new ArrayList<>(4);
			}
			found.add(new Target(other, other.getName().getString()));
		}
		targets = found == null ? List.of() : List.copyOf(found);
	}
}
