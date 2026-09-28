package com.techullurgy.chesskapp.localuitests

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoboVideoOptions
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.recordScreenRoboVideo
import com.techullurgy.chesskapp.components.AppTextField
import de.infix.testBalloon.framework.core.JUnit4RulesContext
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.disable
import de.infix.testBalloon.framework.core.testPlatform
import de.infix.testBalloon.framework.core.testSuite
import de.infix.testBalloon.integration.robolectric.RobolectricTestSuiteContent
import de.infix.testBalloon.integration.robolectric.robolectric
import de.infix.testBalloon.integration.robolectric.robolectricTestSuite
import org.robolectric.RuntimeEnvironment
import java.io.File

val AppTextFieldAnimationVideoTest by testSuite(
     testConfig = TestConfig.run {
         if(testPlatform.environment("local") != null) this else disable()
     }
) {
    robolectricTestSuite<AppTextFieldAnimationVideoTestContent>(
        name = "Video Test",
        testConfig = TestConfig.robolectric { sdk = 36 }
    )
}

@OptIn(ExperimentalRoborazziApi::class)
class AppTextFieldAnimationVideoTestContent: RobolectricTestSuiteContent({

    testFixture {
        object : JUnit4RulesContext() {
            val composeTestRule = rule(createComposeRule())
        }
    } asContextForEach {
        test("App Text Field Animation Video") {
            lateinit var state: MutableState<Boolean>

            val focusInteraction = FocusInteraction.Focus()

            composeTestRule.setContent {
                state = remember { mutableStateOf(false) }

                val interactionSource = remember { MutableInteractionSource() }

                LaunchedEffect(state.value) {
                    if(state.value) {
                        interactionSource.tryEmit(focusInteraction)
                    } else {
                        interactionSource.tryEmit(FocusInteraction.Unfocus(focusInteraction))
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Yellow),
                    Alignment.Center
                ) {
                    AppTextField(
                        state = rememberTextFieldState("Irsath Kareem"),
                        placeholderText = "Username",
                        interactionSource = interactionSource,
                        modifier = Modifier.fillMaxWidth()
                            .testTag("text")
                    )
                }
            }

            recordScreenRoboVideo(
                composeRule = composeTestRule,
                filePath = "build/scv/v_s.gif",
                videoOptions = RoboVideoOptions(fps = 40),
                roborazziOptions = RoborazziOptions(
                    taskType = RoborazziTaskType.Record
                )
            ) {
                // initial time
                delay(2000)

                state.value = true

                // Animation Spec time
                delay(3000)

                // Delay 2s (Idle time)
                delay(2000)

                state.value = false

                // Animation Spec time
                delay(3000)

                // Settle duration in Video Options (default: 3000)
            }
        }
    }
})