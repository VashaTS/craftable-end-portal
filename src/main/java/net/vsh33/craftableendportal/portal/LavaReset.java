package net.vsh33.craftableendportal.portal;

/**
 * Rules for resetting an active crafted portal with lava.
 * A lava source inside an active portal deactivates it, then relights it
 * with the default End spawn destination if the frame is still valid.
 */
public final class LavaReset {
	private LavaReset() {
	}

	public static boolean shouldReset(boolean lavaSource, boolean insideActivePortal) {
		return lavaSource && insideActivePortal;
	}

	public static boolean shouldRelight(boolean frameStillValid) {
		return frameStillValid;
	}

	public static boolean shouldLeaveLava(boolean frameStillValid) {
		return !frameStillValid;
	}
}
