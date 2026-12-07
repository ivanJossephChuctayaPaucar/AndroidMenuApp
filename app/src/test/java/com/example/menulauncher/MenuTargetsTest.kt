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
    fun allDirectComponentsAreRadioThenTesting() {
        assertEquals(
            MenuTargets.radioInfoComponents + MenuTargets.testingMenuComponents,
            MenuTargets.allDirectComponents()
        )
    }

    @Test
    fun targetsForAliasesSelectExpectedList() {
        assertEquals(MenuTargets.radioInfoComponents, MenuTargets.targetsFor(".RadioInfoAlias"))
        assertEquals(MenuTargets.testingMenuComponents, MenuTargets.targetsFor(".TestingMenuAlias"))
        assertEquals(MenuTargets.allDirectComponents(), MenuTargets.targetsFor(null))
        assertEquals(
            MenuTargets.allDirectComponents(),
            MenuTargets.targetsFor("com.example.menulauncher.MainActivity")
        )
    }

    @Test
    fun targetsAreNonEmptyCompleteAndUnique() {
        val all = MenuTargets.allDirectComponents()
        assertTrue(MenuTargets.radioInfoComponents.isNotEmpty())
        assertTrue(MenuTargets.testingMenuComponents.isNotEmpty())
        assertEquals(all.distinct(), all)
        assertEquals(
            MenuTargets.radioInfoComponents.size + MenuTargets.testingMenuComponents.size,
            all.size
        )
        assertTrue(all.none { (pkg, cls) -> pkg.isBlank() || cls.isBlank() })
    }
}
