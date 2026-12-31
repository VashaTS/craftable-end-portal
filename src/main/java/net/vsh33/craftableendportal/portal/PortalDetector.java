package net.vsh33.craftableendportal.portal;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Finds crafted End portal frames around an interior position.
 * Independent of Minecraft so unit tests can feed a simple grid.
 *
 * Orientation rules:
 * <ul>
 *   <li>Horizontal portal (ring lies flat): every frame faces UP, or every frame faces DOWN.</li>
 *   <li>Vertical portal in the XY plane (constant Z): every frame faces NORTH or every frame faces SOUTH.</li>
 *   <li>Vertical portal in the ZY plane (constant X): every frame faces EAST or every frame faces WEST.</li>
 * </ul>
 * Corners are required. Interior size is 1..maxSize on each axis of the portal plane.
 */
public final class PortalDetector {
	public enum Facing {
		DOWN, UP, NORTH, SOUTH, WEST, EAST
	}

	public enum Plane {
		HORIZONTAL,
		VERTICAL_XY,
		VERTICAL_ZY
	}

	public interface WorldView {
		boolean isFrame(int x, int y, int z);

		Facing facing(int x, int y, int z);

		boolean isInteriorFill(int x, int y, int z);
	}

	public record PortalMatch(
		Plane plane,
		Facing facing,
		int minX,
		int minY,
		int minZ,
		int maxX,
		int maxY,
		int maxZ,
		int interiorWidth,
		int interiorHeight
	) {
		public boolean containsInterior(int x, int y, int z) {
			return switch (plane) {
				case HORIZONTAL -> y == minY && x > minX && x < maxX && z > minZ && z < maxZ;
				case VERTICAL_XY -> z == minZ && x > minX && x < maxX && y > minY && y < maxY;
				case VERTICAL_ZY -> x == minX && z > minZ && z < maxZ && y > minY && y < maxY;
			};
		}

		public boolean isFrame(int x, int y, int z) {
			boolean[] found = {false};
			forEachFrame((fx, fy, fz) -> {
				if (fx == x && fy == y && fz == z) {
					found[0] = true;
				}
			});
			return found[0];
		}

		public boolean onPlane(int x, int y, int z) {
			return switch (plane) {
				case HORIZONTAL -> y == minY;
				case VERTICAL_XY -> z == minZ;
				case VERTICAL_ZY -> x == minX;
			};
		}

		public List<int[]> interiorPositions() {
			List<int[]> positions = new ArrayList<>();
			forEachInterior((x, y, z) -> positions.add(new int[] {x, y, z}));
			return positions;
		}

		public List<int[]> framePositions() {
			List<int[]> positions = new ArrayList<>();
			forEachFrame((x, y, z) -> positions.add(new int[] {x, y, z}));
			return positions;
		}

		public void forEachInterior(PosConsumer consumer) {
			switch (plane) {
				case HORIZONTAL -> {
					for (int x = minX + 1; x <= maxX - 1; x++) {
						for (int z = minZ + 1; z <= maxZ - 1; z++) {
							consumer.accept(x, minY, z);
						}
					}
				}
				case VERTICAL_XY -> {
					for (int x = minX + 1; x <= maxX - 1; x++) {
						for (int y = minY + 1; y <= maxY - 1; y++) {
							consumer.accept(x, y, minZ);
						}
					}
				}
				case VERTICAL_ZY -> {
					for (int z = minZ + 1; z <= maxZ - 1; z++) {
						for (int y = minY + 1; y <= maxY - 1; y++) {
							consumer.accept(minX, y, z);
						}
					}
				}
			}
		}

		public void forEachFrame(PosConsumer consumer) {
			switch (plane) {
				case HORIZONTAL -> {
					for (int x = minX; x <= maxX; x++) {
						consumer.accept(x, minY, minZ);
						consumer.accept(x, minY, maxZ);
					}
					for (int z = minZ + 1; z <= maxZ - 1; z++) {
						consumer.accept(minX, minY, z);
						consumer.accept(maxX, minY, z);
					}
				}
				case VERTICAL_XY -> {
					for (int x = minX; x <= maxX; x++) {
						consumer.accept(x, minY, minZ);
						consumer.accept(x, maxY, minZ);
					}
					for (int y = minY + 1; y <= maxY - 1; y++) {
						consumer.accept(minX, y, minZ);
						consumer.accept(maxX, y, minZ);
					}
				}
				case VERTICAL_ZY -> {
					for (int z = minZ; z <= maxZ; z++) {
						consumer.accept(minX, minY, z);
						consumer.accept(minX, maxY, z);
					}
					for (int y = minY + 1; y <= maxY - 1; y++) {
						consumer.accept(minX, y, minZ);
						consumer.accept(minX, y, maxZ);
					}
				}
			}
		}
	}

	@FunctionalInterface
	public interface PosConsumer {
		void accept(int x, int y, int z);
	}

	private PortalDetector() {
	}

	public static Optional<PortalMatch> find(WorldView world, int x, int y, int z, int maxSize) {
		Optional<PortalMatch> horizontal = tryPlane(world, x, y, z, Plane.HORIZONTAL, maxSize);
		if (horizontal.isPresent()) {
			return horizontal;
		}
		Optional<PortalMatch> xy = tryPlane(world, x, y, z, Plane.VERTICAL_XY, maxSize);
		if (xy.isPresent()) {
			return xy;
		}
		return tryPlane(world, x, y, z, Plane.VERTICAL_ZY, maxSize);
	}

	private static Optional<PortalMatch> tryPlane(WorldView world, int x, int y, int z, Plane plane, int maxSize) {
		int[] a = axisA(plane);
		int[] b = axisB(plane);
		Integer minA = walk(world, x, y, z, -a[0], -a[1], -a[2], maxSize);
		Integer maxA = walk(world, x, y, z, a[0], a[1], a[2], maxSize);
		Integer minB = walk(world, x, y, z, -b[0], -b[1], -b[2], maxSize);
		Integer maxB = walk(world, x, y, z, b[0], b[1], b[2], maxSize);
		if (minA == null || maxA == null || minB == null || maxB == null) {
			return Optional.empty();
		}

		int interiorA = maxA - minA - 1;
		int interiorB = maxB - minB - 1;
		if (interiorA < 1 || interiorB < 1 || interiorA > maxSize || interiorB > maxSize) {
			return Optional.empty();
		}

		int[] origin = origin(plane, x, y, z);
		int minX;
		int minY;
		int minZ;
		int maxX;
		int maxY;
		int maxZ;
		switch (plane) {
			case HORIZONTAL -> {
				minX = minA;
				maxX = maxA;
				minY = y;
				maxY = y;
				minZ = minB;
				maxZ = maxB;
			}
			case VERTICAL_XY -> {
				minX = minA;
				maxX = maxA;
				minY = minB;
				maxY = maxB;
				minZ = z;
				maxZ = z;
			}
			case VERTICAL_ZY -> {
				minX = x;
				maxX = x;
				minY = minB;
				maxY = maxB;
				minZ = minA;
				maxZ = maxA;
			}
			default -> throw new IllegalStateException();
		}

		PortalMatch match = new PortalMatch(plane, Facing.UP, minX, minY, minZ, maxX, maxY, maxZ, interiorA, interiorB);
		Facing required = null;
		boolean[] facingOk = {true};
		match.forEachFrame((fx, fy, fz) -> {
			if (!world.isFrame(fx, fy, fz)) {
				facingOk[0] = false;
			}
		});
		if (!facingOk[0]) {
			return Optional.empty();
		}

		Facing first = null;
		boolean mixed = false;
		List<int[]> frames = match.framePositions();
		for (int[] frame : frames) {
			Facing facing = world.facing(frame[0], frame[1], frame[2]);
			if (facing == null || !facingAllowed(plane, facing)) {
				return Optional.empty();
			}
			if (first == null) {
				first = facing;
			} else if (facing != first) {
				mixed = true;
			}
		}
		if (mixed || first == null) {
			return Optional.empty();
		}

		boolean[] interiorOk = {true};
		match.forEachInterior((ix, iy, iz) -> {
			if (!world.isInteriorFill(ix, iy, iz)) {
				interiorOk[0] = false;
			}
		});
		if (!interiorOk[0]) {
			return Optional.empty();
		}

		if (!match.containsInterior(x, y, z) && !isFrameOnMatch(match, x, y, z)) {
			return Optional.empty();
		}

		return Optional.of(new PortalMatch(plane, first, minX, minY, minZ, maxX, maxY, maxZ, interiorA, interiorB));
	}

	private static boolean isFrameOnMatch(PortalMatch match, int x, int y, int z) {
		boolean[] found = {false};
		match.forEachFrame((fx, fy, fz) -> {
			if (fx == x && fy == y && fz == z) {
				found[0] = true;
			}
		});
		return found[0];
	}

	private static boolean facingAllowed(Plane plane, Facing facing) {
		return switch (plane) {
			case HORIZONTAL -> facing == Facing.UP || facing == Facing.DOWN;
			case VERTICAL_XY -> facing == Facing.NORTH || facing == Facing.SOUTH;
			case VERTICAL_ZY -> facing == Facing.EAST || facing == Facing.WEST;
		};
	}

	/**
	 * Walks from the interior cell until a frame is found. Returns the frame coordinate on that axis,
	 * or -1 if the ring is incomplete.
	 */
	private static Integer walk(WorldView world, int x, int y, int z, int dx, int dy, int dz, int maxSize) {
		int cx = x;
		int cy = y;
		int cz = z;
		for (int step = 0; step <= maxSize + 1; step++) {
			cx += dx;
			cy += dy;
			cz += dz;
			if (world.isFrame(cx, cy, cz)) {
				return axisValue(cx, cy, cz, dx, dy, dz);
			}
			if (!world.isInteriorFill(cx, cy, cz)) {
				return null;
			}
		}
		return null;
	}

	private static int axisValue(int x, int y, int z, int dx, int dy, int dz) {
		if (dx != 0) {
			return x;
		}
		if (dy != 0) {
			return y;
		}
		return z;
	}

	private static int[] axisA(Plane plane) {
		return switch (plane) {
			case HORIZONTAL, VERTICAL_XY -> new int[] {1, 0, 0};
			case VERTICAL_ZY -> new int[] {0, 0, 1};
		};
	}

	private static int[] axisB(Plane plane) {
		return switch (plane) {
			case HORIZONTAL -> new int[] {0, 0, 1};
			case VERTICAL_XY, VERTICAL_ZY -> new int[] {0, 1, 0};
		};
	}

	private static int[] origin(Plane plane, int x, int y, int z) {
		return new int[] {x, y, z};
	}
}
