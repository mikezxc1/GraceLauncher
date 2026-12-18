package com.galaxyrio.gracelauncher

import com.galaxyrio.gracelauncher.data.AppListMode
import com.galaxyrio.gracelauncher.data.ListAppearance
import org.junit.Assert.assertEquals
import org.junit.Test

class AppListModeTest {
    @Test fun unsetIsTheDefaultAndBehavesSeparatelyAtRuntime() {
        val appearance = ListAppearance()
        assertEquals(AppListMode.Unset, appearance.appListMode)
        assertEquals(AppListMode.Separate, appearance.effectiveAppListMode)
    }

    @Test fun effectiveModeOnlyTreatsMergedAsMerged() {
        assertEquals(AppListMode.Separate, ListAppearance(appListMode = AppListMode.Separate).effectiveAppListMode)
        assertEquals(AppListMode.Merged, ListAppearance(appListMode = AppListMode.Merged).effectiveAppListMode)
    }
}
