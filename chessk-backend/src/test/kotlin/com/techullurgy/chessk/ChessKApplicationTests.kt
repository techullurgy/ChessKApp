package com.techullurgy.chessk

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import kotlin.test.assertEquals

@SpringBootTest
class ChessKApplicationTests {

	@Test
	fun contextLoads() {
		assertEquals("1", 1.toString())
	}

}
