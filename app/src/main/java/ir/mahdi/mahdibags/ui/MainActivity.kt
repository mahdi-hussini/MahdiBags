package ir.mahdi.mahdibags.ui

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.burnoo.cokoin.Koin
import dev.burnoo.cokoin.get
import dev.burnoo.cokoin.navigation.KoinNavHost
import ir.mahdi.mahdibags.di.myModules
import ir.mahdi.mahdibags.model.repository.TokenInMemory
import ir.mahdi.mahdibags.model.repository.user.UserRepository
import ir.mahdi.mahdibags.ui.features.IntroScreen
import ir.mahdi.mahdibags.ui.features.cart.CategoryScreen
import ir.mahdi.mahdibags.ui.features.category.CartScreen
import ir.mahdi.mahdibags.ui.features.main.MainScreen
import ir.mahdi.mahdibags.ui.features.product.LuxProductScreen
import ir.mahdi.mahdibags.ui.features.product.ProductScreen
import ir.mahdi.mahdibags.ui.features.profile.ProfileScreen
import ir.mahdi.mahdibags.ui.features.signIn.SignInScreen
import ir.mahdi.mahdibags.ui.features.signUp.SignUpScreen
import ir.mahdi.mahdibags.ui.theme.BackgroundMain
import ir.mahdi.mahdibags.ui.theme.MainAppTheme
import ir.mahdi.mahdibags.util.KEY_CATEGORY_ARG
import ir.mahdi.mahdibags.util.KEY_PRODUCT_ARG
import ir.mahdi.mahdibags.util.MyScreens
import org.koin.android.ext.koin.androidContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.layoutDirection = View.LAYOUT_DIRECTION_LTR
        setContent {

            Koin(appDeclaration = {
                androidContext(this@MainActivity)
                modules(myModules)
            }) {
                MainAppTheme {
                    Surface(color = BackgroundMain, modifier = Modifier.fillMaxSize()) {

                        val userRepository :UserRepository = get()
                        userRepository.loadToken()

                        MahdiBagsUi()

                    }
                }
            }

        }

    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    MainAppTheme {
        Surface(
            color = BackgroundMain,
            modifier = Modifier.fillMaxSize()
        ) {
            MahdiBagsUi()
        }
    }
}

@Composable
fun MahdiBagsUi() {
    val navController = rememberNavController()
    KoinNavHost(navController = navController, startDestination = MyScreens.MainScreen.route) {

        composable(MyScreens.MainScreen.route) {

            if(TokenInMemory.token != null) {
                MainScreen()
            } else {
                IntroScreen()
            }

        }

        composable(
            route = MyScreens.ProductScreen.route + "/" + "{$KEY_PRODUCT_ARG}",
            arguments = listOf(navArgument(KEY_PRODUCT_ARG) {
                type = NavType.StringType
            })
        ) {

            LuxProductScreen(it.arguments!!.getString(KEY_PRODUCT_ARG, "null"))

        }

        composable(
            route = MyScreens.CategoryScreen.route + "/" + "{$KEY_CATEGORY_ARG}",
            arguments = listOf(navArgument(KEY_CATEGORY_ARG) {
                type = NavType.StringType
            })
        ) {
            CategoryScreen(it.arguments!!.getString(KEY_CATEGORY_ARG, "null"))
        }

        composable(
            route = MyScreens.ListingScreen.route + "/{type}",
            arguments = listOf(navArgument("type") { type = NavType.StringType })
        ) {
            ir.mahdi.mahdibags.ui.features.main.ListingScreen(it.arguments!!.getString("type", "newest"))
        }
        composable(MyScreens.ProfileScreen.route) {
            ProfileScreen()
        }

        composable(MyScreens.CartScreen.route) {
            CartScreen()
        }

        composable(MyScreens.SignUpScreen.route) {
            SignUpScreen()
        }

        composable(MyScreens.SignInScreen.route) {
            SignInScreen()
        }

    }

}
