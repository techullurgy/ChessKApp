package com.techullurgy.chesskapp

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.Composable
import com.techullurgy.chessk.common.events.server_to_client.GameCompletion
import com.techullurgy.chessk.common.events.server_to_client.SelectionResult
import com.techullurgy.chessk.common.events.server_to_client.TimerUpdate
import com.techullurgy.chessk.common.models.*
import com.techullurgy.chesskapp.components.SplashScreen
import com.techullurgy.chesskapp.core.utils.DeviceConfigurationType
import com.techullurgy.chesskapp.screens.auth_screen.LoginScreen
import com.techullurgy.chesskapp.screens.auth_screen.LoginViewModel
import com.techullurgy.chesskapp.screens.auth_screen.RegisterScreen
import com.techullurgy.chesskapp.screens.auth_screen.RegisterViewModel
import com.techullurgy.chesskapp.screens.game_screen.GameScreen
import com.techullurgy.chesskapp.screens.game_screen.GameViewModel
import com.techullurgy.chesskapp.screens.start_screen.StartScreen
import com.techullurgy.chesskapp.support.*
import dev.mokkery.mock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/**
 * Renders every screen in light and dark to PNG files for visual review. Opt-in: set CHESSK_SHOTS_DIR to an output folder.
 */
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class, ExperimentalComposeUiApi::class)
class ScreenshotsTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private val out = System.getenv("CHESSK_SHOTS_DIR")?.let(::File)

    private fun shoot(name: String, device: DeviceConfigurationType = DeviceConfigurationType.PhonePortrait, content: @Composable (dark: Boolean) -> Unit, prepare: (SkikoComposeUiTest) -> Unit = {}) {
        val dir = out ?: return
        dir.mkdirs()
        val size = when (device) {
            DeviceConfigurationType.PhonePortrait -> Size(393f, 852f)
            DeviceConfigurationType.PhoneLandscape -> Size(852f, 393f)
            DeviceConfigurationType.TabletPortrait -> Size(768f, 1024f)
            DeviceConfigurationType.TabletLandscape -> Size(1180f, 820f)
            else -> Size(1280f, 800f)
        }
        for (dark in listOf(true, false)) {
            runSkikoComposeUiTest(size = Size(size.width * 2, size.height * 2), density = Density(2f)) {
                setContent { UiHost(device, dark) { content(dark) } }
                mainClock.autoAdvance = false
                mainClock.advanceTimeBy(1500)
                prepare(this)
                mainClock.advanceTimeBy(1500)
                val img = onRoot().captureToImage().toAwtImage()
                ImageIO.write(img, "png", File(dir, "$name-${if (dark) "dark" else "light"}.png"))
            }
        }
    }

    @Test fun login() { val vm = LoginViewModel(mock()); shoot("login", content = { LoginScreen(viewModel = vm) }) }
    @Test fun register() { val vm = RegisterViewModel(mock()); shoot("register", content = { RegisterScreen(viewModel = vm) }) }
    @Test fun start() = shoot("start", content = { StartScreen(userName = "alice") })
    @Test fun startDesktop() = shoot("start-desktop", DeviceConfigurationType.Desktop, content = { StartScreen() })
    @Test fun splash() = shoot("splash", content = { SplashScreen(holdMillis = 100000) })

    private fun game(name: String, device: DeviceConfigurationType, events: suspend (FakeGameServer) -> Unit) {
        val server = FakeGameServer()
        val vm = GameViewModel("ROOM01", { "tok" }, { server.connection })
        runBlocking { events(server) }
        shoot(name, device, content = { GameScreen("ROOM01", viewModel = vm) })
    }

    @Test fun gameWaiting() = game("game-waiting", DeviceConfigurationType.PhonePortrait) {
        it.emit(gameStarted(White, users = listOf(MemberShared(alice, White))), ongoing())
    }

    private suspend fun midGame(s: FakeGameServer) {
        val board = startingBoard().toMutableList().also { it[sq("e4")] = it[sq("e2")]; it[sq("e2")] = null; it[sq("d5")] = it[sq("d7")]; it[sq("d7")] = null }
        s.emit(
            gameStarted(White), ongoing(board, turn = White, lastMove = MoveShared(sq("d7"), sq("d5")), cut = listOf(Queen(Black), Pawn(Black)), whiteLead = 10),
            TimerUpdate("ROOM01", 512, 487),
            SelectionResult("ROOM01", listOf(MoveShared(sq("e4"), sq("e5")), MoveShared(sq("e4"), sq("d5"))), sq("e4")),
        )
    }

    @Test fun gamePhone() = game("game-phone", DeviceConfigurationType.PhonePortrait, ::midGame)
    @Test fun gamePhoneLandscape() = game("game-phone-landscape", DeviceConfigurationType.PhoneLandscape, ::midGame)
    @Test fun gameTablet() = game("game-tablet", DeviceConfigurationType.TabletPortrait, ::midGame)
    @Test fun gameDesktop() = game("game-desktop", DeviceConfigurationType.Desktop, ::midGame)
    @Test fun gameOver() = game("game-over", DeviceConfigurationType.PhonePortrait) {
        it.emit(gameStarted(White), completed(GameCompletion.WON, White), TimerUpdate("ROOM01", 300, 120))
    }
}
