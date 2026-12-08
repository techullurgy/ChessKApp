package com.techullurgy.chesskapp.utils

import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.TestFixture
import de.infix.testBalloon.integration.robolectric.robolectric
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.withContext
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext

data class DeviceVariant(
    val type: DeviceType,
    val orientation: DeviceOrientation
)

class DeviceVariantContext @PublishedApi internal constructor(
    val variant: DeviceVariant
) : AbstractCoroutineContextElement(Key) {

    companion object Key : CoroutineContext.Key<DeviceVariantContext>
}

/**
 * Accessor property to read the variant anywhere inside a suspend function/coroutine.
 */
suspend inline fun currentDeviceVariant(): DeviceVariant {
    return currentCoroutineContext()[DeviceVariantContext]?.variant
        ?: error("DeviceVariantContext not found in current coroutineContext.")
}

inline fun <reified ScopeAction> TestFixture.Scope<ScopeAction>.runForAllDeviceVariantsScoped(
    name: String,
    action: ScopeAction
) {
    testSuite(name) {
        DeviceType.entries.forEach { type ->
            testSuite(
                name = "Variant Name: ${type.name}",
                testConfig = TestConfig.robolectric {
                    qualifiers = type.asAndroidQualifier()
                }
            ) {
                val orientations = if(type == DeviceType.DESKTOP) {
                    listOf(DeviceOrientation.LANDSCAPE)
                } else DeviceOrientation.entries

                orientations.forEach { orientation ->
                    val variant = DeviceVariant(type, orientation)

                    val wrappedAction: ScopeAction = when (action) {
                        // Matches suspend P1.(P2) -> Unit
                        is Function3<*, *, *, *> -> {
                            @Suppress("UNCHECKED_CAST")
                            val original = action as suspend (Any?, Any?) -> Unit
                            val wrapper: suspend (Any?, Any?) -> Unit = { p1, p2 ->
                                withContext(DeviceVariantContext(variant)) {
                                    original(p1, p2)
                                }
                            }
                            wrapper as ScopeAction
                        }

                        else -> action
                    }

                    test(
                        name = "Orientation: ${orientation.name}",
                        testConfig = TestConfig.robolectric {
                            qualifiers = orientation.asAndroidQualifier()
                        },
                        fixtureScopedAction = wrappedAction
                    )
                }
            }
        }
    }
}