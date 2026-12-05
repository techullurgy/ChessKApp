package com.techullurgy.chessk.services

import com.techullurgy.chessk.common.models.UserShared
import org.springframework.stereotype.Service
import java.util.concurrent.ConcurrentHashMap

@Service
class UserService {
    private val users = ConcurrentHashMap<String, UserShared>()

    fun save(user: UserShared): UserShared {
        users[user.userId] = user
        return user
    }

    fun getUserById(userId: String): UserShared? = users[userId]
}
