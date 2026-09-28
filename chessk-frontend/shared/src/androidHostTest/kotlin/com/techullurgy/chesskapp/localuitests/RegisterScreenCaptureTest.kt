package com.techullurgy.chesskapp.localuitests

import androidx.compose.ui.ComposeUiFlags
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.NativeKeyEvent
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performKeyPress
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import com.techullurgy.chesskapp.App
import com.techullurgy.chesskapp.components.AppBackground
import com.techullurgy.chesskapp.core.theme.ProvidedChessKTheme
import com.techullurgy.chesskapp.screens.auth_screen.RegisterScreen
import com.techullurgy.chesskapp.utils.currentDeviceVariant
import com.techullurgy.chesskapp.utils.runForAllDeviceVariantsScoped
import de.infix.testBalloon.framework.core.JUnit4RulesContext
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.disable
import de.infix.testBalloon.framework.core.testPlatform
import de.infix.testBalloon.framework.core.testSuite
import de.infix.testBalloon.integration.robolectric.RobolectricTestSuiteContent
import de.infix.testBalloon.integration.robolectric.robolectric
import de.infix.testBalloon.integration.robolectric.robolectricTestSuite

val RegisterScreenCaptureTest by testSuite(
    testConfig = TestConfig.robolectric {
        sdk = 36
    }.run {
        if(testPlatform.environment("local") != null) this else disable()
    }
) {
    robolectricTestSuite<RegisterScreenCaptureTestContent>(
        name = "Register Screen Capture Test",
    )
}

@OptIn(ExperimentalRoborazziApi::class, ExperimentalComposeUiApi::class)
class RegisterScreenCaptureTestContent: RobolectricTestSuiteContent({
    testFixture {
        object: JUnit4RulesContext() {
            val composeRule = rule(createComposeRule())

            init {
                ComposeUiFlags.isMediaQueryIntegrationEnabled = true
            }
        }
    } asContextForEach {
        runForAllDeviceVariantsScoped("Screen Capture") {
            val deviceVariant = currentDeviceVariant()

            composeRule.setContent {
                ProvidedChessKTheme {
                    AppBackground {
                        RegisterScreen()
                    }
                }
            }

//            composeRule.onNodeWithText("Username")
//                .performClick()
//                .performTextInput("Irsath Kareem")
//
//            composeRule.onNodeWithText("Password")
//                .performClick()
//                .performTextInput("12345678")

            composeRule.onRoot().captureRoboImage(
                filePath = "build/sc/register_screen_${deviceVariant.type}_${deviceVariant.orientation}.png",
                roborazziOptions = RoborazziOptions(
                    taskType = RoborazziTaskType.Record
                )
            )
        }
    }
})