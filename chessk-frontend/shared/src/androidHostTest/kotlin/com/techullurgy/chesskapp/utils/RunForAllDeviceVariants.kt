package com.techullurgy.chesskapp.utils

import de.infix.testBalloon.framework.core.Test
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.TestSuiteScope
import de.infix.testBalloon.integration.robolectric.robolectric

@Suppress("NOTHING_TO_INLINE")
inline fun TestSuiteScope.runForAllDeviceVariants(
    name: String,
    noinline action: suspend Test.ExecutionScope.() -> Unit
) {
    testSuite(name) {
        DeviceType.entries.forEach { variant ->
            testSuite(
                name = "Variant Name: ${variant.name}",
                testConfig = TestConfig.robolectric {
                    qualifiers = variant.asAndroidQualifier()
                }
            ) {
                if(variant == DeviceType.DESKTOP) {
                    test(
                        name = "Orientation: Single",
                        action = action
                    )
                } else {
                    DeviceOrientation.entries.forEach { orientation ->
                        test(
                            name = "Orientation: ${orientation.name}",
                            testConfig = TestConfig.robolectric {
                                qualifiers = orientation.asAndroidQualifier()
                            },
                            action = action
                        )
                    }
                }
            }
        }
    }
}
