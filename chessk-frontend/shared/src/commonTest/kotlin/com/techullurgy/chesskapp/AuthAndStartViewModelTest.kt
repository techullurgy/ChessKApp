package com.techullurgy.chesskapp

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import com.techullurgy.chessk.common.models.GameRoomShared
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.models.UserShared
import com.techullurgy.chessk.common.responses.AuthResponse
import com.techullurgy.chessk.common.responses.JoinRoomResponse
import com.techullurgy.chesskapp.core.data.AppGraph
import com.techullurgy.chesskapp.core.data.remote.ApiException
import com.techullurgy.chesskapp.core.data.remote.ChessKApi
import com.techullurgy.chesskapp.screens.auth_screen.LoginViewModel
import com.techullurgy.chesskapp.screens.auth_screen.RegisterAction
import com.techullurgy.chesskapp.screens.auth_screen.RegisterViewModel
import com.techullurgy.chesskapp.screens.start_screen.StartViewModel
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import dev.mokkery.verify.VerifyMode.Companion.not
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.*
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class AuthAndStartViewModelTest {
    private val user = UserShared("u1", "alice", "memo_1")
    private val auth = AuthResponse("tok-1", user)

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun signedOut() = AppGraph.signOut()

    // ---- login ----

    @Test
    fun loginRejectsEmptyFieldsWithoutCallingTheServer() = runTest {
        signedOut()
        val api = mock<ChessKApi>()
        val vm = LoginViewModel(api)
        vm.login()
        assertEquals("Enter your username and password.", vm.state.value.error)
        verifySuspend(not) { api.login(any(), any()) }
    }

    @Test
    fun successfulLoginStoresTheSession() = runTest {
        signedOut()
        val api = mock<ChessKApi> { everySuspend { login("alice", "secret1") } returns Result.success(auth) }
        val vm = LoginViewModel(api)
        vm.username.setTextAndPlaceCursorAtEnd("  alice ")
        vm.password.setTextAndPlaceCursorAtEnd("secret1")
        vm.login()

        assertTrue(vm.state.value.isLoggedIn)
        assertFalse(vm.state.value.isBusy)
        assertNull(vm.state.value.error)
        assertEquals("tok-1", AppGraph.token())
        assertEquals(user, AppGraph.currentUser.value)
    }

    @Test
    fun failedLoginShowsTheServersMessage() = runTest {
        signedOut()
        val api = mock<ChessKApi> {
            everySuspend { login(any(), any()) } returns Result.failure(ApiException("Invalid username or password", status = 401))
        }
        val vm = LoginViewModel(api)
        vm.username.setTextAndPlaceCursorAtEnd("alice")
        vm.password.setTextAndPlaceCursorAtEnd("wrong")
        vm.login()

        assertEquals("Invalid username or password", vm.state.value.error)
        assertFalse(vm.state.value.isLoggedIn)
        assertFalse(vm.state.value.isBusy)
        assertNull(AppGraph.token())
    }

    // ---- register ----

    @Test
    fun registerValidatesBeforeCallingTheServer() = runTest {
        signedOut()
        val api = mock<ChessKApi>()
        val vm = RegisterViewModel(api)

        vm.state.value.username.setTextAndPlaceCursorAtEnd("a!")
        vm.state.value.password.setTextAndPlaceCursorAtEnd("secret1")
        vm.uiAction(RegisterAction.UiAction.OnRegistrationTriggered)
        assertEquals("Username must be 3-20 letters, digits or _.", vm.state.value.error)

        vm.state.value.username.setTextAndPlaceCursorAtEnd("alice")
        vm.state.value.password.setTextAndPlaceCursorAtEnd("123")
        vm.uiAction(RegisterAction.UiAction.OnRegistrationTriggered)
        assertEquals("Password must be at least 6 characters.", vm.state.value.error)

        verifySuspend(not) { api.register(any(), any(), any()) }
    }

    @Test
    fun registerSendsTheChosenAvatarAndSignsIn() = runTest {
        signedOut()
        val api = mock<ChessKApi> { everySuspend { register("alice", "secret1", "memo_4") } returns Result.success(auth) }
        val vm = RegisterViewModel(api)
        vm.uiAction(RegisterAction.UiAction.OnAvatarChanged("memo_4"))
        vm.state.value.username.setTextAndPlaceCursorAtEnd("alice")
        vm.state.value.password.setTextAndPlaceCursorAtEnd("secret1")
        vm.uiAction(RegisterAction.UiAction.OnRegistrationTriggered)

        assertTrue(vm.state.value.isRegistered)
        assertEquals("tok-1", AppGraph.token())
    }

    @Test
    fun registerShowsDuplicateUsernameError() = runTest {
        signedOut()
        val api = mock<ChessKApi> {
            everySuspend { register(any(), any(), any()) } returns Result.failure(ApiException("Username already taken", status = 409))
        }
        val vm = RegisterViewModel(api)
        vm.state.value.username.setTextAndPlaceCursorAtEnd("alice")
        vm.state.value.password.setTextAndPlaceCursorAtEnd("secret1")
        vm.uiAction(RegisterAction.UiAction.OnRegistrationTriggered)
        assertEquals("Username already taken", vm.state.value.error)
        assertFalse(vm.state.value.isRegistered)
    }

    // ---- start screen ----

    private fun room(code: String) =
        GameRoomShared(code, "r", "", emptyList(), user, Instant.fromEpochSeconds(0), true)

    @Test
    fun creatingARoomCreatesThenJoinsIt() = runTest {
        AppGraph.onAuthenticated(auth)
        val api = mock<ChessKApi> {
            everySuspend { createRoom("tok-1", 5) } returns Result.success(room("ABC123"))
            everySuspend { joinRoom("tok-1", "ABC123", any()) } returns Result.success(JoinRoomResponse("ABC123", PieceColorShared.White))
        }
        val vm = StartViewModel(api)
        var ready: String? = null
        vm.createRoom(5, onNeedLogin = { fail("logged in") }, onReady = { ready = it })

        assertEquals("ABC123", ready)
        assertFalse(vm.state.value.isBusy)
        verifySuspend { api.createRoom("tok-1", 5) }
    }

    @Test
    fun joiningUsesTheCodeAndReportsServerErrors() = runTest {
        AppGraph.onAuthenticated(auth)
        val api = mock<ChessKApi> {
            everySuspend { joinRoom("tok-1", "NOPE00", any()) } returns Result.failure(ApiException("Room not found", status = 404))
            everySuspend { joinRoom("tok-1", "ROOM01", any()) } returns Result.success(JoinRoomResponse("ROOM01", PieceColorShared.Black))
        }
        val vm = StartViewModel(api)
        var ready: String? = null
        vm.joinRoom("NOPE00", { fail() }, { ready = it })
        assertNull(ready)
        assertEquals("Room not found", vm.state.value.error)

        vm.joinRoom("ROOM01", { fail() }, { ready = it })
        assertEquals("ROOM01", ready)
        assertNull(vm.state.value.error)
    }

    @Test
    fun withoutALoginTheUserIsSentToLogIn() = runTest {
        signedOut()
        val api = mock<ChessKApi>()
        val vm = StartViewModel(api)
        var needLogin = false
        vm.joinRoom("ROOM01", { needLogin = true }, { fail() })
        assertTrue(needLogin)
        assertEquals("Log in or create an account to play.", vm.state.value.error)
        verifySuspend(not) { api.joinRoom(any(), any(), any()) }
    }

    @Test
    fun anExpiredTokenSignsOutAndAsksForLogin() = runTest {
        AppGraph.onAuthenticated(auth)
        val api = mock<ChessKApi> {
            everySuspend { joinRoom(any(), any(), any()) } returns Result.failure(ApiException("Unauthorized", status = 401))
        }
        val vm = StartViewModel(api)
        var needLogin = false
        vm.joinRoom("ROOM01", { needLogin = true }, { fail() })
        assertTrue(needLogin)
        assertNull(AppGraph.token())
        assertEquals("Your session expired. Please log in again.", vm.state.value.error)
    }
}
