package ir.mahdi.mahdibags.ui.features.main

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.burnoo.cokoin.get
import dev.burnoo.cokoin.navigation.getNavController
import ir.mahdi.mahdibags.model.data.Product
import ir.mahdi.mahdibags.model.repository.cart.CartRepository
import ir.mahdi.mahdibags.model.repository.product.ProductRepository
import ir.mahdi.mahdibags.ui.theme.BackgroundMain
import ir.mahdi.mahdibags.util.MyScreens
import ir.mahdi.mahdibags.util.NetworkChecker
import kotlinx.coroutines.launch

// "See All" page: shows every product of one Section
@Composable
fun ListingScreen(type: String) {
    val section = Section.from(type)
    val context = LocalContext.current
    val navigation = getNavController()
    val productRepository = get<ProductRepository>()
    val cartRepository = get<CartRepository>()
    val scope = rememberCoroutineScope()

    var products by remember { mutableStateOf(listOf<Product>()) }
    var loading by remember { mutableStateOf(true) }
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(if (visible) 1f else 0f)

    LaunchedEffect(Unit) {
        visible = true
        Favorites.load(context)
        RecentlyViewed.load(context)
        products = try {
            productRepository.getAllProducts(NetworkChecker(context).isInternetConnected)
        } catch (e: Exception) {
            listOf()
        }
        loading = false
    }

    val items = section.select(products)

    Column(Modifier.fillMaxSize().background(BackgroundMain).graphicsLayer { this.alpha = alpha }) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navigation.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) }
            Text(section.title, Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text("${items.size}", Modifier.padding(end = 16.dp), color = Color.Gray)
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())

        if (!loading && items.isEmpty()) {
            Text(section.empty, Modifier.fillMaxWidth().padding(32.dp), color = Color.Gray)
        }

        LazyColumn(contentPadding = PaddingValues(16.dp)) {
            items(items.chunked(2)) { pair ->
                Row(Modifier.padding(bottom = 12.dp)) {
                    pair.forEach { product ->
                        ShopCard(
                            product,
                            { navigation.navigate(MyScreens.ProductScreen.route + "/" + product.productId) }
                        ) {
                            scope.launch {
                                val ok = try { cartRepository.addToCart(product.productId) } catch (e: Exception) { false }
                                Toast.makeText(context, if (ok) "Added to cart" else "Could not add to cart", Toast.LENGTH_SHORT).show()
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                    }
                }
            }
        }
    }
}
