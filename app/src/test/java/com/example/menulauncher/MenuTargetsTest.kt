package com.example.menulauncher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuTargetsTest {
    @Test
    fun radioInfoPrimaryTargetIsFirst() {
        assertEquals(
            "com.android.phone" to "com.android.phone.settings.RadioInfo",
            MenuTargets.radioInfoComponents.first()
        )
    }

    @Test
    fun allDirectComponentsIncludeBothRadioInfoAndTestingMenu() {
        val all = MenuTargets.allDirectComponents()
        assertTrue(all.containsAll(MenuTargets.radioInfoComponents))
        assertTrue(all.containsAll(MenuTargets.testingMenuComponents))
    }
}
