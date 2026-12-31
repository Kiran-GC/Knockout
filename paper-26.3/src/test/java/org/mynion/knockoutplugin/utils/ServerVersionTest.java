package org.mynion.knockoutplugin.utils;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ServerVersionTest {
    @Test
    void recognizesTargetBuilds() {
        assertTrue(ServerVersion.isPaper263("26.3.build.2661-stable"));
        assertTrue(ServerVersion.isPaper263("26.3.build.278-stable"));
        assertTrue(ServerVersion.isPaper263("26.3"));
    }

    @Test
    void rejectsOtherVersions() {
        assertFalse(ServerVersion.isPaper263("26.2.build.100-stable"));
        assertFalse(ServerVersion.isPaper263("26.4.build.1-alpha"));
        assertFalse(ServerVersion.isPaper263("26.30"));
        assertFalse(ServerVersion.isPaper263(null));
    }
}
