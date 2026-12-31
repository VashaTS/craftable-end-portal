package net.vsh33.craftableendportal.portal;

import java.util.HashMap;
import java.util.Map;

final class PortalDetectorTestSupport {
	private PortalDetectorTestSupport() {
	}

	static PortalDetector.WorldView horizontal(int width, int depth, PortalDetector.Facing facing, int originX, int originY, int originZ) {
		Grid grid = new Grid();
		int maxX = originX + width + 1;
		int maxZ = originZ + depth + 1;
		for (int x = originX; x <= maxX; x++) {
			grid.putFrame(x, originY, originZ, facing);
			grid.putFrame(x, originY, maxZ, facing);
		}
		for (int z = originZ + 1; z < maxZ; z++) {
			grid.putFrame(originX, originY, z, facing);
			grid.putFrame(maxX, originY, z, facing);
		}
		return grid;
	}

	static PortalDetector.WorldView verticalXy(int width, int height, PortalDetector.Facing facing, int originX, int originY, int originZ) {
		Grid grid = new Grid();
		int maxX = originX + width + 1;
		int maxY = originY + height + 1;
		for (int x = originX; x <= maxX; x++) {
			grid.putFrame(x, originY, originZ, facing);
			grid.putFrame(x, maxY, originZ, facing);
		}
		for (int y = originY + 1; y < maxY; y++) {
			grid.putFrame(originX, y, originZ, facing);
			grid.putFrame(maxX, y, originZ, facing);
		}
		return grid;
	}

	private static final class Grid implements PortalDetector.WorldView {
		private final Map<String, Boolean> frames = new HashMap<>();
		private final Map<String, PortalDetector.Facing> facing = new HashMap<>();

		void putFrame(int x, int y, int z, PortalDetector.Facing face) {
			frames.put(key(x, y, z), true);
			facing.put(key(x, y, z), face);
		}

		String key(int x, int y, int z) {
			return x + "," + y + "," + z;
		}

		@Override
		public boolean isFrame(int x, int y, int z) {
			return frames.containsKey(key(x, y, z));
		}

		@Override
		public PortalDetector.Facing facing(int x, int y, int z) {
			return facing.get(key(x, y, z));
		}

		@Override
		public boolean isInteriorFill(int x, int y, int z) {
			return !isFrame(x, y, z);
		}
	}
}
