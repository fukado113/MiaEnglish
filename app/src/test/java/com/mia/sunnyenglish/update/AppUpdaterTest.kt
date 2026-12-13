package com.mia.sunnyenglish.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdaterTest {

    @Test
    fun `isNewerVersion detects newer semantic or build tag`() {
        assertTrue(AppUpdater.isNewerVersion("v1.0.102", "1.0.101"))
        assertTrue(AppUpdater.isNewerVersion("v1.1.0", "1.0.105"))
        assertFalse(AppUpdater.isNewerVersion("v1.0.101", "1.0.101"))
        assertFalse(AppUpdater.isNewerVersion("v1.0.99", "1.0.101"))
    }
}
