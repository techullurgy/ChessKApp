package com.techullurgy.chesskapp.localuitests

import androidx.compose.ui.ComposeUiFlags
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import com.techullurgy.chesskapp.components.AppBackground
import com.techullurgy.chesskapp.core.theme.ProvidedChessKTheme
import com.techullurgy.chesskapp.screens.auth_screen.LoginScreen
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

val LoginScreenCaptureTest by testSuite(
    testConfig = TestConfig.robolectric {
        sdk = 36
    }.run {
        if(testPlatform.environment("local") != null) this else disable()
    }
) {
    robolectricTestSuite<LoginScreenCaptureTestContent>(
        name = "Login Screen Capture Test",
    )
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalRoborazziApi::class)
class LoginScreenCaptureTestContent: RobolectricTestSuiteContent({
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
                        LoginScreen()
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
                filePath = "build/sc/login_screen_${deviceVariant.type}_${deviceVariant.orientation}.png",
                roborazziOptions = RoborazziOptions(
                    taskType = RoborazziTaskType.Record
                )
            )
        }
    }
})