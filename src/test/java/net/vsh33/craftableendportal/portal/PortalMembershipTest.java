package net.vsh33.craftableendportal.portal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class PortalMembershipTest {
	@Test
	void horizontalLitPortalIgnoresStrayAndUnlitFrames() {
		Optional<PortalDetector.PortalMatch> lit = PortalDetector.find(
			PortalDetectorTestSupport.horizontal(3, 3, PortalDetector.Facing.UP, 0, 0, 0),
			1,
			0,
			1,
			10
		);
		assertTrue(lit.isPresent());
		PortalDetector.PortalMatch match = lit.get();

		assertTrue(match.isFrame(0, 0, 0));
		assertTrue(match.isFrame(4, 0, 2));
		assertFalse(match.containsInterior(0, 0, 0));

		// Isolated stray frame several blocks away.
		assertFalse(belongs(match, 'Y', 8, 0, 1));
		assertFalse(match.isFrame(8, 0, 1));

		// Second unlit horizontal frame sitting beside the lit portal, sharing no blocks.
		assertFalse(belongs(match, 'Y', 6, 0, 0));
		assertFalse(belongs(match, 'Y', 8, 0, 2));
		assertTrue(belongs(match, 'Y', 0, 0, 2));
	}

	@Test
	void verticalLitPortalIgnoresStrayAndUnlitFrames() {
		Optional<PortalDetector.PortalMatch> lit = PortalDetector.find(
			PortalDetectorTestSupport.verticalXy(3, 3, PortalDetector.Facing.NORTH, 0, 0, 0),
			1,
			1,
			0,
			10
		);
		assertTrue(lit.isPresent());
		PortalDetector.PortalMatch match = lit.get();

		assertTrue(match.isFrame(0, 0, 0));
		assertTrue(match.isFrame(4, 4, 0));
		assertFalse(belongs(match, 'Z', 8, 2, 0));
		assertFalse(belongs(match, 'Z', 6, 0, 0));
		assertFalse(belongs(match, 'Z', 2, 2, 3));
		assertTrue(belongs(match, 'Z', 0, 2, 0));
	}

	private static boolean belongs(PortalDetector.PortalMatch match, char axis, int x, int y, int z) {
		return PortalMembership.isFrameOf(
			match.minX(),
			match.minY(),
			match.minZ(),
			match.maxX(),
			match.maxY(),
			match.maxZ(),
			axis,
			x,
			y,
			z
		);
	}
}
