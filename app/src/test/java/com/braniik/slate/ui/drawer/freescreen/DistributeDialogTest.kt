package com.braniik.slate.ui.drawer.freescreen

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class DistributeDialogTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun initialState_displaysTitleAndDefaultsToHorizontal() {
        composeTestRule.setContent {
            DistributeDialog(
                title = "Distribute Icons",
                onDismiss = {},
                onApply = {}
            )
        }

        composeTestRule.onNodeWithText("Distribute Icons").assertIsDisplayed()
        composeTestRule.onNodeWithText("distribute centers").assertIsDisplayed()
        composeTestRule.onNodeWithText("horizontally").assertIsSelected()
    }

    @Test
    fun selectVerticallyAndSave_invokesOnApplyWithAxisY() {
        var appliedAxis: Axis? = null

        composeTestRule.setContent {
            DistributeDialog(
                title = "Distribute Icons",
                onDismiss = {},
                onApply = { axis -> appliedAxis = axis }
            )
        }

        // Select the "vertically" segmented button
        composeTestRule.onNodeWithText("vertically").performClick()
        composeTestRule.onNodeWithText("vertically").assertIsSelected()

        // Replace "Save" with whatever label/contentDescription EditDialogShell uses for onSave
        composeTestRule.onNodeWithText("Save", ignoreCase = true).performClick()

        assertEquals(Axis.Y, appliedAxis)
    }

    @Test
    fun dismiss_invokesOnDismiss() {
        var dismissed = false

        composeTestRule.setContent {
            DistributeDialog(
                title = "Distribute Icons",
                onDismiss = { dismissed = true },
                onApply = {}
            )
        }

        composeTestRule.onNodeWithContentDescription("close", ignoreCase = true).performClick()

        assertTrue(dismissed)
    }
}