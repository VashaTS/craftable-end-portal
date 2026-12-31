package net.vsh33.craftableendportal.portal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LavaResetTest {
	@Test
	void lavaSourceInsideActivePortalResets() {
		assertTrue(LavaReset.shouldReset(true, true));
	}

	@Test
	void flowingLavaOrInactivePortalDoesNotReset() {
		assertFalse(LavaReset.shouldReset(false, true));
		assertFalse(LavaReset.shouldReset(true, false));
	}

	@Test
	void validFrameRelightsAndInvalidFrameLeavesLava() {
		assertTrue(LavaReset.shouldRelight(true));
		assertFalse(LavaReset.shouldLeaveLava(true));
		assertFalse(LavaReset.shouldRelight(false));
		assertTrue(LavaReset.shouldLeaveLava(false));
	}
}
