package ir.mahdi.mahdibags.ui.features.main

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import dev.burnoo.cokoin.get
import dev.burnoo.cokoin.navigation.getNavController
import dev.burnoo.cokoin.navigation.getNavViewModel
import ir.mahdi.mahdibags.model.data.Ads
import ir.mahdi.mahdibags.model.data.Product
import ir.mahdi.mahdibags.model.repository.cart.CartRepository
import ir.mahdi.mahdibags.ui.theme.BackgroundMain
import ir.mahdi.mahdibags.ui.theme.Blue
import ir.mahdi.mahdibags.util.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.core.parameter.parametersOf

@Composable
fun NewHome() {
    val context = LocalContext.current
    val online = NetworkChecker(context).isInternetConnected
    val viewModel = getNavViewModel<MainViewModel>(parameters = { parametersOf(online) })
    val navigation = getNavController()
    val cart = get<CartRepository>()
    val scope = rememberCoroutineScope()

    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(0) }            // 0 none, 1 cheapest, 2 expensive
    var onlyFavorites by remember { mutableStateOf(false) }
    var showCategories by remember { mutableStateOf(false) }

    fun toast(text: String) = Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
    fun openProduct(id: String) = navigation.navigate(MyScreens.ProductScreen.route + "/" + id)
    fun openCategory(name: String) = navigation.navigate(MyScreens.CategoryScreen.route + "/" + name)
    fun openSection(section: Section) = navigation.navigate(MyScreens.ListingScreen.route + "/" + section.route)
    fun openCart() = navigation.navigate(MyScreens.CartScreen.route)
    fun addToCart(product: Product) {
        scope.launch {
            val ok = try { cart.addToCart(product.productId) } catch (e: Exception) { false }
            toast(if (ok) "Added to cart" else "Could not add to cart")
            viewModel.loadBadgeNumber()
        }
    }

    LaunchedEffect(Unit) {
        Favorites.load(context)
        RecentlyViewed.load(context)
        if (online) {
            viewModel.loadBadgeNumber()
            if (viewModel.getPaymentStatus() == PAYMENT_PENDING) viewModel.getCheckoutData()
        }
    }

    Column(Modifier.fillMaxSize().background(BackgroundMain)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (viewModel.showProgressBar.value) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Blue)

            // top bar with logo
            Row(Modifier.padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { Menu.open = true }) { Icon(Icons.Default.Menu, null) }
                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                    Text("Mahdi Bags 👜", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                    Text("— Carry Your Style —", fontFamily = FontFamily.Cursive, fontSize = 14.sp, color = Blue)
                }
                CartIcon(viewModel.badgeNumber.value) { openCart() }
                IconButton(onClick = { navigation.navigate(MyScreens.ProfileScreen.route) }) { Icon(Icons.Default.Person, null) }
            }

            Banner(viewModel.dataAds.value) { openProduct(it) }

            CategoryBar(CATEGORY) { openCategory(it) }

            // search and filters
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search for bags...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
            )
            Row(Modifier.padding(horizontal = 16.dp)) {
                Chip(listOf("⇅  Sort by price", "⇅  Cheapest first", "⇅  Expensive first")[sort], sort != 0) { sort = (sort + 1) % 3 }
                Spacer(Modifier.width(12.dp))
                Chip("♡  Favorites", onlyFavorites) { onlyFavorites = !onlyFavorites }
            }

            val products = viewModel.dataProducts.value
            if (query.isBlank() && sort == 0 && !onlyFavorites) {
                listOf(Section.NEWEST, Section.BEST_SELLERS, Section.TOP_RATED, Section.OFFERS, Section.PREMIUM, Section.RECENT).forEach { section ->
                    val items = section.select(products)
                    SectionTitle(section.title, "See All →") { openSection(section) }
                    if (items.isEmpty()) {
                        Text(section.empty, Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = Color.Gray, fontSize = 13.sp)
                    } else {
                        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp)) {
                            items(items.take(10)) {
                                ShopCard(it, { openProduct(it.productId) }) { addToCart(it) }
                                Spacer(Modifier.width(16.dp))
                            }
                        }
                    }
                }
            } else {
                var result = products.filter {
                    it.name.contains(query.trim(), ignoreCase = true) && (!onlyFavorites || it.productId in Favorites.ids)
                }
                if (sort == 1) result = result.sortedBy { it.price.toLongOrNull() ?: 0L }
                if (sort == 2) result = result.sortedByDescending { it.price.toLongOrNull() ?: 0L }

                SectionTitle("Results", "Back") { query = ""; sort = 0; onlyFavorites = false }
                if (result.isEmpty()) Text("Nothing found", Modifier.padding(24.dp))
                result.chunked(2).forEach { pair ->
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        pair.forEach {
                            ShopCard(it, { openProduct(it.productId) }) { addToCart(it) }
                            Spacer(Modifier.width(16.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        // bottom bar
//        Surface(elevation = 12.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
//            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceAround) {
//                BottomItem("Home", Icons.Default.Home, !onlyFavorites) {
//                    query = ""; sort = 0; onlyFavorites = false
//                }
//                BottomItem("Categories", Icons.Default.List, false) { showCategories = true }
//                BottomItem("Favorites", Icons.Default.FavoriteBorder, false) { openSection(Section.FAVORITES) }
//                BottomItem("Cart", Icons.Default.ShoppingCart, false) { openCart() }
//                BottomItem("Profile", Icons.Default.Person, false) { navigation.navigate(MyScreens.ProfileScreen.route) }
//            }
//        }
    }

    if (showCategories) AlertDialog(
        onDismissRequest = { showCategories = false },
        title = { Text("Categories") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                CATEGORY.forEach {
                    Text(it.first, Modifier.fillMaxWidth().clickable { showCategories = false; openCategory(it.first) }.padding(12.dp))
                }
            }
        },
        confirmButton = { TextButton(onClick = { showCategories = false }) { Text("Close") } }
    )

    if (viewModel.showPaymentResultDialog.value) {
        PaymentResultDialog(viewModel.checkoutData.value) {
            viewModel.showPaymentResultDialog.value = false
            viewModel.setPaymentStatus(NO_PAYMENT)
        }
    }
}

@Composable
private fun Banner(ads: List<Ads>, onClick: (String) -> Unit) {
    if (ads.isEmpty()) return
    var index by remember(ads) { mutableStateOf(0) }
    LaunchedEffect(ads) {
        while (true) {
            delay(4000)
            index = (index + 1) % ads.size
        }
    }
    val ad = ads[index % ads.size]

    Box(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(200.dp)
            .clip(RoundedCornerShape(22.dp)).clickable { onClick(ad.productId) }
    ) {
        AsyncImage(model = ad.imageURL, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        // light layer on the left so the text is readable
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xFFF3E1CC), Color(0xCCF3E1CC), Color.Transparent))))
        Column(Modifier.align(Alignment.CenterStart).padding(start = 24.dp)) {
            Text("NEW COLLECTION", color = Color(0xFF9A7428), fontSize = 12.sp, letterSpacing = 2.sp)
            Text("Premium\nBags", color = Color(0xFF1C1713), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 32.sp)
            Text("Style • Quality • Elegance", color = Color(0xFF1C1713), fontSize = 12.sp)

        }
        Row(Modifier.align(Alignment.BottomStart).padding(start = 24.dp, bottom = 10.dp)) {
            repeat(ads.size) {
                Box(Modifier.padding(end = 6.dp).size(8.dp).clip(CircleShape).background(if (it == index) Blue else Color.White))
            }
        }
    }
}

@Composable
internal fun ShopCard(product: Product, onClick: () -> Unit, onAdd: () -> Unit) {
    val width = ((LocalConfiguration.current.screenWidthDp - 48) / 2).dp
    Card(Modifier.width(width).padding(bottom = 6.dp).clickable(onClick = onClick), elevation = 4.dp, shape = RoundedCornerShape(18.dp)) {
        Column {
            Box {
                AsyncImage(
                    model = product.imgUrl, contentDescription = null, contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(width)
                )
                Box(Modifier.width(width)) { ProductBadges(product) }
            }
            Column(Modifier.padding(10.dp)) {
                Text(product.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (product.discount > 0) {
                    Text(
                        stylePrice(product.oldPrice), fontSize = 11.sp, color = Color.Gray, maxLines = 1,
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                    )
                }
                Text(stylePrice(product.price), fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                if (product.ratingCount > 0) {
                    Text("★ ${product.rating} (${product.ratingCount})", fontSize = 12.sp, color = Blue)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("👜 ${product.soldItem} Sold", Modifier.weight(1f), fontSize = 12.sp, color = Color.Gray)
                    Box(
                        Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Blue).clickable(onClick = onAdd),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.ShoppingCart, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                }
            }
        }
    }
}

@Composable
internal fun SectionTitle(title: String, action: String, onAction: () -> Unit) {
    Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(22.dp).clip(RoundedCornerShape(50)).background(Blue))
        Text(title, Modifier.weight(1f).padding(start = 10.dp), fontWeight = FontWeight.Bold, fontSize = 19.sp)
        TextButton(onClick = onAction) { Text(action, color = Blue) }
    }
}

@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text, fontSize = 14.sp,
        modifier = Modifier.clip(RoundedCornerShape(50))
            .background(if (selected) Blue.copy(alpha = 0.25f) else Color.Transparent)
            .border(1.dp, Blue.copy(alpha = 0.4f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    )
}

@Composable
private fun CartIcon(count: Int, onClick: () -> Unit) {
    Box {
        IconButton(onClick = onClick) { Icon(Icons.Default.ShoppingCart, null) }
        if (count > 0) Box(
            Modifier.align(Alignment.TopEnd).size(18.dp).clip(CircleShape).background(Color(0xFFC62828)),
            contentAlignment = Alignment.Center
        ) { Text("$count", color = Color.White, fontSize = 10.sp) }
    }
}

@Composable
private fun BottomItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) Blue else MaterialTheme.colors.onSurface.copy(alpha = 0.7f)
    Column(Modifier.clickable(onClick = onClick).padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = color)
        Text(label, color = color, fontSize = 11.sp)
    }
}
