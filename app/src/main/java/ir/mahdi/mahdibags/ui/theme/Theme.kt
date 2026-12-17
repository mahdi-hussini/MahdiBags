package ir.mahdi.mahdibags.ui.theme

import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun MainAppTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { AppSettings.load(context) }

    val colors = if (AppSettings.dark)
        darkColors(primary = Blue, secondary = Blue, background = BackgroundMain, surface = BackgroundMain)
    else
        lightColors(primary = Blue, secondary = Blue, background = BackgroundMain, surface = BackgroundMain)

    MaterialTheme(colors = colors, typography = Typography, shapes = Shapes) {
        Surface(color = colors.background, content = content)
    }

    val systemUi = rememberSystemUiController()
    val background = BackgroundMain
    SideEffect { systemUi.setStatusBarColor(background) }
}
