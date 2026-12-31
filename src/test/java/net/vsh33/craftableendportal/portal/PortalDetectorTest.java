package net.vsh33.craftableendportal.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PortalDetectorTest {
	@ParameterizedTest
	@ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10})
	void horizontalSizes(int size) {
		Grid grid = Grid.horizontal(size, size, PortalDetector.Facing.UP);
		Optional<PortalDetector.PortalMatch> match = PortalDetector.find(grid, 1, 0, 1, 10);
		assertTrue(match.isPresent());
		assertEquals(PortalDetector.Plane.HORIZONTAL, match.get().plane());
		assertEquals(size, match.get().interiorWidth());
		assertEquals(size, match.get().interiorHeight());
	}

	@ParameterizedTest
	@ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10})
	void verticalXySizes(int size) {
		Grid grid = Grid.verticalXy(size, size, PortalDetector.Facing.NORTH);
		Optional<PortalDetector.PortalMatch> match = PortalDetector.find(grid, 1, 1, 0, 10);
		assertTrue(match.isPresent());
		assertEquals(PortalDetector.Plane.VERTICAL_XY, match.get().plane());
		assertEquals(size, match.get().interiorWidth());
		assertEquals(size, match.get().interiorHeight());
	}

	@ParameterizedTest
	@ValueSource(ints = {1, 5, 10})
	void verticalZySizes(int size) {
		Grid grid = Grid.verticalZy(size, size, PortalDetector.Facing.EAST);
		Optional<PortalDetector.PortalMatch> match = PortalDetector.find(grid, 0, 1, 1, 10);
		assertTrue(match.isPresent());
		assertEquals(PortalDetector.Plane.VERTICAL_ZY, match.get().plane());
	}

	@Test
	void mixedFacingsRejected() {
		Grid grid = Grid.horizontal(3, 3, PortalDetector.Facing.UP);
		grid.facing.put(grid.key(0, 0, 0), PortalDetector.Facing.DOWN);
		assertTrue(PortalDetector.find(grid, 1, 0, 1, 10).isEmpty());
	}

	@Test
	void missingCornerRejected() {
		Grid grid = Grid.horizontal(2, 2, PortalDetector.Facing.UP);
		grid.frames.remove(grid.key(0, 0, 0));
		assertTrue(PortalDetector.find(grid, 1, 0, 1, 10).isEmpty());
	}

	@Test
	void wrongFacingForHorizontalRejected() {
		Grid grid = Grid.horizontal(2, 2, PortalDetector.Facing.NORTH);
		assertTrue(PortalDetector.find(grid, 1, 0, 1, 10).isEmpty());
	}

	@Test
	void largerThanMaxRejected() {
		Grid grid = Grid.horizontal(4, 4, PortalDetector.Facing.DOWN);
		assertTrue(PortalDetector.find(grid, 1, 0, 1, 3).isEmpty());
		assertTrue(PortalDetector.find(grid, 1, 0, 1, 4).isPresent());
	}

	private static final class Grid implements PortalDetector.WorldView {
		private final Map<String, Boolean> frames = new HashMap<>();
		private final Map<String, PortalDetector.Facing> facing = new HashMap<>();

		static Grid horizontal(int width, int depth, PortalDetector.Facing facing) {
			Grid grid = new Grid();
			int maxX = width + 1;
			int maxZ = depth + 1;
			for (int x = 0; x <= maxX; x++) {
				grid.putFrame(x, 0, 0, facing);
				grid.putFrame(x, 0, maxZ, facing);
			}
			for (int z = 1; z < maxZ; z++) {
				grid.putFrame(0, 0, z, facing);
				grid.putFrame(maxX, 0, z, facing);
			}
			return grid;
		}

		static Grid verticalXy(int width, int height, PortalDetector.Facing facing) {
			Grid grid = new Grid();
			int maxX = width + 1;
			int maxY = height + 1;
			for (int x = 0; x <= maxX; x++) {
				grid.putFrame(x, 0, 0, facing);
				grid.putFrame(x, maxY, 0, facing);
			}
			for (int y = 1; y < maxY; y++) {
				grid.putFrame(0, y, 0, facing);
				grid.putFrame(maxX, y, 0, facing);
			}
			return grid;
		}

		static Grid verticalZy(int depth, int height, PortalDetector.Facing facing) {
			Grid grid = new Grid();
			int maxZ = depth + 1;
			int maxY = height + 1;
			for (int z = 0; z <= maxZ; z++) {
				grid.putFrame(0, 0, z, facing);
				grid.putFrame(0, maxY, z, facing);
			}
			for (int y = 1; y < maxY; y++) {
				grid.putFrame(0, y, 0, facing);
				grid.putFrame(0, y, maxZ, facing);
			}
			return grid;
		}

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
