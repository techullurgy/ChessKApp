package com.techullurgy.chessk.config

import com.techullurgy.chessk.domain.GameServer
import com.techullurgy.chessk.domain.MessageNotifier
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AppConfiguration {
    @Bean(destroyMethod = "")
    fun coroutineDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Bean
    fun gameServer(dispatcher: CoroutineDispatcher, notifier: MessageNotifier) = GameServer(dispatcher, notifier)
}
