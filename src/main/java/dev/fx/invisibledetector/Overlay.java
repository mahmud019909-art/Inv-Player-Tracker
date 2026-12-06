package dev.fx.invisibledetector;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Locale;

/**
 * Draws the box / name / distance as a 2D HUD overlay by projecting each
 * target's bounding box to screen space. No custom 3D render pipeline, so it
 * stays cheap and is easy to keep working across rendering changes.
 *
 * All GUI draw calls live in this one class.
 */
public final class Overlay {
	private Overlay() {}

	public static void render(GuiGraphicsExtractor g, DeltaTracker deltaTracker) {
		DetectorConfig cfg = DetectorConfig.get();
		Minecraft mc = Minecraft.getInstance();
		if (!cfg.enabled || mc.player == null || mc.level == null) {
			return;
		}
		List<Detector.Target> list = Detector.targets();
		if (list.isEmpty()) {
			return;
		}

		float pt = deltaTracker.getGameTimeDeltaPartialTick(false);
		int sw = mc.getWindow().getGuiScaledWidth();
		int sh = mc.getWindow().getGuiScaledHeight();

		// Camera basis from the local player's view (first-person accurate).
		Vec3 eye = mc.player.getEyePosition(pt);
		double yaw = Math.toRadians(mc.player.getViewYRot(pt));
		double pitch = Math.toRadians(mc.player.getViewXRot(pt));
		double cp = Math.cos(pitch);
		double fx = -Math.sin(yaw) * cp, fy = -Math.sin(pitch), fz = Math.cos(yaw) * cp;
		double rLen = Math.sqrt(fx * fx + fz * fz);
		if (rLen < 1.0E-6) {
			return;
		}
		double rx = -fz / rLen, rz = fx / rLen;                 // right = forward x up
		double ux = -rz * fy, uy = rz * fx - rx * fz, uz = rx * fy; // up = right x forward
		double tanHalf = Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);
		double aspect = (double) sw / sh;

		Font font = mc.font;
		int color = cfg.color();

		for (Detector.Target t : list) {
			AbstractClientPlayer p = t.player();
			Vec3 pos = p.getPosition(pt);
			double hw = p.getBbWidth() / 2.0;
			double height = p.getBbHeight();

			double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
			double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
			boolean visible = true;

			for (int i = 0; i < 8 && visible; i++) {
				double dx = pos.x + ((i & 1) == 0 ? -hw : hw) - eye.x;
				double dy = pos.y + ((i & 2) == 0 ? 0 : height) - eye.y;
				double dz = pos.z + ((i & 4) == 0 ? -hw : hw) - eye.z;
				double depth = dx * fx + dy * fy + dz * fz;
				if (depth <= 0.05) {
					visible = false; // behind the camera
					break;
				}
				double ndcX = (dx * rx + dz * rz) / depth / (tanHalf * aspect);
				double ndcY = (dx * ux + dy * uy + dz * uz) / depth / tanHalf;
				double sx = (ndcX * 0.5 + 0.5) * sw;
				double sy = (0.5 - ndcY * 0.5) * sh;
				minX = Math.min(minX, sx);
				maxX = Math.max(maxX, sx);
				minY = Math.min(minY, sy);
				maxY = Math.max(maxY, sy);
			}
			if (!visible || maxX < 0 || minX > sw || maxY < 0 || minY > sh) {
				continue;
			}

			int x1 = (int) Math.floor(minX), y1 = (int) Math.floor(minY);
			int x2 = (int) Math.ceil(maxX), y2 = (int) Math.ceil(maxY);
			if (x2 - x1 < 4) { x2 = x1 + 4; }
			if (y2 - y1 < 6) { y2 = y1 + 6; }

			if (cfg.outlines) {
				g.outline(x1, y1, x2 - x1, y2 - y1, color);
				g.outline(x1 + 1, y1 + 1, x2 - x1 - 2, y2 - y1 - 2, color);
			}

			int cx = (x1 + x2) / 2;
			if (cfg.names) {
				String name = t.name();
				g.text(font, name, cx - font.width(name) / 2, y1 - font.lineHeight - 2, color, true);
			}
			if (cfg.distance) {
				String d = String.format(Locale.ROOT, "%.1fm", eye.distanceTo(pos));
				g.text(font, d, cx - font.width(d) / 2, y2 + 3, color, true);
			}
		}
	}
}
