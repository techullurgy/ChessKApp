package com.techullurgy.chesskapp

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsChannel
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours

class SharedLogicAndroidHostTest {

    @Test
    fun example() {
        assertEquals(3, 1 + 2)
    }


    @Test
    fun downloadImages() = runTest(timeout = 1.hours) {
        val client = HttpClient(CIO)

        val destinationFolder = "build/images"

        client.use { client ->
            val jobs = (1..35).map {
                launch {
                    val response = client.get("https://cdn.jsdelivr.net/gh/alohe/avatars/png/memo_$it.png")

                    if(response.status.value in 200..299) {
                        val channel = response.bodyAsChannel()

                        val file = File("$destinationFolder/memo_$it.png").apply {
                            parentFile?.mkdirs()
                            createNewFile()
                        }

                        file.outputStream().use { os ->
                            channel.toInputStream().copyTo(os)
                        }

                        println("Downloaded: memo_$it.png to ${file.absolutePath}")
                    } else {
                        println("Download Failed for memo_$it.png")
                    }
                }
            }

            jobs.joinAll()
        }
    }
}