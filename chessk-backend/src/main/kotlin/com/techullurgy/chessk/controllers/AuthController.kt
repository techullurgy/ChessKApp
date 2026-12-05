package com.techullurgy.chessk.controllers

import com.techullurgy.chessk.common.requests.LoginRequest
import com.techullurgy.chessk.common.requests.RegisterRequest
import com.techullurgy.chessk.common.responses.AuthResponse
import com.techullurgy.chessk.services.AuthException
import com.techullurgy.chessk.services.AuthService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController


@RestController
class AuthController(private val authService: AuthService) {
    @PostMapping("/auth/register")
    fun register(@RequestBody request: RegisterRequest): AuthResponse =
        authService.register(request.username, request.password, request.avatar)

    @PostMapping("/auth/login")
    fun login(@RequestBody request: LoginRequest): AuthResponse =
        authService.login(request.username, request.password)

    @ExceptionHandler(AuthException::class)
    fun onAuthException(e: AuthException): ResponseEntity<String> = ResponseEntity
        .status(
            when (e.reason) {
                AuthException.Reason.INVALID_INPUT -> HttpStatus.BAD_REQUEST
                AuthException.Reason.USERNAME_TAKEN -> HttpStatus.CONFLICT
                AuthException.Reason.BAD_CREDENTIALS -> HttpStatus.UNAUTHORIZED
            }
        )
        .body(e.message)
}
