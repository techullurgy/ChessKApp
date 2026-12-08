package com.techullurgy.chessk.unittests

import com.techullurgy.chessk.common.events.client_to_server.CellSelection
import com.techullurgy.chessk.common.events.client_to_server.PieceMove
import com.techullurgy.chessk.common.events.server_to_client.SelectionResult
import com.techullurgy.chessk.domain.column
import com.techullurgy.chessk.domain.row
import com.techullurgy.chessk.domain.rowAndColumn
import de.infix.testBalloon.framework.core.testSuite
import io.mockk.coVerify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.time.Duration.Companion.seconds

class RoomCTest {

    private val testScope = TestScope()

    @BeforeEach
    fun before() {
        CoroutineScope(StandardTestDispatcher(testScope.testScheduler)).launch {
            println("A")
            delay(0.seconds)
            println("AA")
            delay(3.seconds)
            println("B")
        }
    }

    @Test
    fun test() = testScope.runTest {
        println("Completed")
    }
}

class RoomCTest2 {
    private val scheduler = TestCoroutineScheduler()

    @BeforeEach
    fun before() {
        CoroutineScope(StandardTestDispatcher(scheduler)).launch {
            println("A")
            delay(0.seconds)
            println("AA")
            delay(3.seconds)
            println("B")
        }
    }

    @Test
    fun test() = runTest(StandardTestDispatcher(scheduler)) {
        println("Completed")
    }
}

val j by testSuite {
    testSuite("Other Test") {
        testFixture {
            object {
                val testScope = TestScope()

                init {
                    testScope.launch(StandardTestDispatcher(testScope.testScheduler)) {
                        println("A")
                        delay(2.seconds)
                        println("B")
                    }
                }
            }
        } asContextForEach {
            test("Look") {
                testScope.runTest {
//                    advanceUntilIdle()
                    println("Completed")
                }
            }
        }
    }

    testSuite("Other Test 2") {
        testFixture {
            object {}
        } asContextForEach {
            test("Look") {
                runTest {
                    launch {
                        println("A")
                        delay(2.seconds)
                        println("B")
                    }

                    println("Completed")
                }
            }
        }
    }

    testSuite("Other Test 3") {
        testFixture {
            object {
                val testScope = TestScope()

                init {
                    testScope.launch(StandardTestDispatcher(testScope.testScheduler)) {
                        println("A")
                        delay(0.seconds)
                        println("AA")
                        delay(2.seconds)
                        println("B")
                    }
                }
            }
        } asContextForEach {
            test("Look") {
                with(testScope) {
                    println("Completed")
                    runCurrent()
                    advanceUntilIdle()
                }
            }
        }
    }
}