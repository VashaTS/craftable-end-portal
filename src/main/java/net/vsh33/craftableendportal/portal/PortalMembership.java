package net.vsh33.craftableendportal.portal;

/**
 * Decides whether a broken frame position belongs to a lit portal.
 * Bounds are the outer frame rectangle stored on the portal blocks.
 */
public final class PortalMembership {
	private PortalMembership() {
	}

	public static boolean isFrameOf(
		int minX,
		int minY,
		int minZ,
		int maxX,
		int maxY,
		int maxZ,
		char axis,
		int x,
		int y,
		int z
	) {
		return switch (axis) {
			case 'Y' -> y == minY && onBorder(x, z, minX, maxX, minZ, maxZ);
			case 'Z' -> z == minZ && onBorder(x, y, minX, maxX, minY, maxY);
			case 'X' -> x == minX && onBorder(z, y, minZ, maxZ, minY, maxY);
			default -> false;
		};
	}

	private static boolean onBorder(int a, int b, int minA, int maxA, int minB, int maxB) {
		boolean inside = a >= minA && a <= maxA && b >= minB && b <= maxB;
		boolean edge = a == minA || a == maxA || b == minB || b == maxB;
		return inside && edge;
	}
}
