package com.techullurgy.chessk.services

import com.techullurgy.chessk.common.models.UserShared
import com.techullurgy.chessk.common.responses.AuthResponse
import org.springframework.stereotype.Service
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class AuthException(val reason: Reason, message: String) : RuntimeException(message) {
    enum class Reason { INVALID_INPUT, USERNAME_TAKEN, BAD_CREDENTIALS }
}

/** In-memory accounts + opaque bearer tokens. State is lost on restart, like the rest of the backend. */
@Service
class AuthService(private val userService: UserService) {
    private class Account(val user: UserShared, val salt: ByteArray, val hash: ByteArray)

    private val accounts = ConcurrentHashMap<String, Account>() // lowercase username -> account
    private val tokens = ConcurrentHashMap<String, String>() // token -> userId
    private val random = SecureRandom()

    fun register(username: String, password: String, avatar: String): AuthResponse {
        val name = username.trim()
        if (name.length !in 3..20 || !name.all { it.isLetterOrDigit() || it == '_' }) {
            throw AuthException(AuthException.Reason.INVALID_INPUT, "Username must be 3-20 letters, digits or _")
        }
        if (password.length < 6) {
            throw AuthException(AuthException.Reason.INVALID_INPUT, "Password must be at least 6 characters")
        }
        val salt = ByteArray(16).also(random::nextBytes)
        val user = UserShared(userId = UUID.randomUUID().toString(), displayName = name, avatarUrl = avatar)
        if (accounts.putIfAbsent(name.lowercase(), Account(user, salt, hash(password, salt))) != null) {
            throw AuthException(AuthException.Reason.USERNAME_TAKEN, "Username already taken")
        }
        userService.save(user)
        return AuthResponse(issueToken(user.userId), user)
    }

    fun login(username: String, password: String): AuthResponse {
        val account = accounts[username.trim().lowercase()]
        if (account == null || !MessageDigest.isEqual(account.hash, hash(password, account.salt))) {
            throw AuthException(AuthException.Reason.BAD_CREDENTIALS, "Invalid username or password")
        }
        return AuthResponse(issueToken(account.user.userId), account.user)
    }

    /** Returns the user id the token belongs to, or null. */
    fun authenticate(token: String): String? = tokens[token]

    private fun issueToken(userId: String): String {
        val token = ByteArray(32).also(random::nextBytes).let { Base64.getUrlEncoder().withoutPadding().encodeToString(it) }
        tokens[token] = userId
        return token
    }

    private fun hash(password: String, salt: ByteArray): ByteArray =
        MessageDigest.getInstance("SHA-256").run {
            update(salt)
            digest(password.toByteArray(Charsets.UTF_8))
        }
}
