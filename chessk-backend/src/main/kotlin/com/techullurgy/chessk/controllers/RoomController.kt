package com.techullurgy.chessk.controllers

import com.techullurgy.chessk.common.requests.CreateRoomRequest
import com.techullurgy.chessk.common.requests.JoinRoomRequest
import com.techullurgy.chessk.common.responses.JoinRoomResponse
import com.techullurgy.chessk.domain.GameServer
import com.techullurgy.chessk.services.UserService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.security.Principal

@RestController
class RoomController(
    private val gameServer: GameServer,
    private val userService: UserService,
) {
    @PostMapping("/rooms/create")
    fun createRoom(@RequestBody request: CreateRoomRequest, principal: Principal) {
        val clientId = principal.name

        val user = userService.getUserById(clientId) ?: throw Exception("User not found")

        gameServer.createRoom(
            name = request.name,
            description = request.description,
            createdBy = user
        )
    }

    @PostMapping("/rooms/join")
    fun joinRoom(@RequestBody request: JoinRoomRequest, principal: Principal): ResponseEntity<JoinRoomResponse> {
        val clientId = principal.name

        val user = userService.getUserById(clientId) ?: throw Exception("User not found")

        val assignedColor = gameServer.joinRoom(
            roomId = request.roomId,
            user = user,
            preferredColor = request.preferredColor
        )

        return if(assignedColor == null) {
            throw Exception("Cannot join to the Room")
        } else {
            ResponseEntity.ok(
                JoinRoomResponse(
                    roomId = request.roomId,
                    assignedColor = assignedColor
                )
            )
        }
    }
}