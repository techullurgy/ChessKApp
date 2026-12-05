package com.techullurgy.chessk.config

import com.techullurgy.chessk.services.AuthService
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletRequestWrapper
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.security.Principal

/**
 * Authenticates REST and websocket-handshake requests from a bearer token and exposes the user id as the
 * request [Principal]. Browsers cannot set headers on websockets, so `?token=` is accepted as well.
 */
@Component
class TokenAuthFilter(private val authService: AuthService) : OncePerRequestFilter() {
    override fun shouldNotFilter(request: HttpServletRequest): Boolean =
        request.method == "OPTIONS" || request.requestURI.startsWith("/auth/") || request.requestURI == "/error"

    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
        val token = request.getHeader("Authorization")?.removePrefix("Bearer ")?.trim()?.takeIf { it.isNotEmpty() }
            ?: request.getParameter("token")
        val userId = token?.let(authService::authenticate)
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid token")
            return
        }
        val principal = Principal { userId }
        chain.doFilter(object : HttpServletRequestWrapper(request) {
            override fun getUserPrincipal(): Principal = principal
        }, response)
    }
}
