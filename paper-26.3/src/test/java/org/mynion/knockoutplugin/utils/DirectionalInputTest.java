package org.mynion.knockoutplugin.utils;

import org.bukkit.Input;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DirectionalInputTest {
    private record TestInput(boolean isForward, boolean isBackward, boolean isLeft,
                             boolean isRight, boolean isJump, boolean isSneak,
                             boolean isSprint) implements Input {}

    @Test
    void onlyDirectionalKeysPermitGroundMovement() {
        assertFalse(VersionController_v26_3.hasDirectionalInput(
                new TestInput(false, false, false, false, true, true, true)));
        assertTrue(VersionController_v26_3.hasDirectionalInput(
                new TestInput(true, false, false, false, false, false, false)));
        assertTrue(VersionController_v26_3.hasDirectionalInput(
                new TestInput(false, true, false, false, false, false, false)));
        assertTrue(VersionController_v26_3.hasDirectionalInput(
                new TestInput(false, false, true, false, false, false, false)));
        assertTrue(VersionController_v26_3.hasDirectionalInput(
                new TestInput(false, false, false, true, false, false, false)));
    }
}
