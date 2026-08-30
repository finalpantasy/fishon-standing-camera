package io.github.finalpantasy.fishonstandingcamera.update;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

final class OneShotGateTest {
    @Test
    void startsOnlyOnceForTheLifetimeOfTheGate() {
        OneShotGate gate = new OneShotGate();

        assertTrue(gate.tryStart());
        assertFalse(gate.tryStart());
        assertFalse(gate.tryStart());
    }
}
