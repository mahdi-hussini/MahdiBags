package ir.mahdi.mahdibags.ui.features.product

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import dev.burnoo.cokoin.navigation.getNavController
import dev.burnoo.cokoin.navigation.getNavViewModel
import ir.mahdi.mahdibags.ui.features.main.Favorites
import ir.mahdi.mahdibags.ui.features.main.RecentlyViewed
import ir.mahdi.mahdibags.util.MyScreens
import ir.mahdi.mahdibags.util.NetworkChecker
import ir.mahdi.mahdibags.util.stylePrice

private val Coral = Color(0xFFF68B66)
private val Peach = Color(0xFFFFE4DC)

@Composable
fun LuxProductScreen(productId: String) {
    val context = LocalContext.current
    val navigation = getNavController()
    val viewModel = getNavViewModel<ProductViewModel>()

    var quantity by remember { mutableStateOf(1) }
    var color by remember { mutableStateOf(0) }
    var expanded by remember { mutableStateOf(false) }
    var comment by remember { mutableStateOf("") }

    LaunchedEffect(productId) {
        Favorites.load(context)
        RecentlyViewed.load(context)
        RecentlyViewed.add(context, productId)
        viewModel.loadData(productId, NetworkChecker(context).isInternetConnected)
    }

    val product = viewModel.thisProduct.value
    fun toast(text: String) = Toast.makeText(context, text, Toast.LENGTH_SHORT).show()

    // adds the items one after another
    fun addToCart(left: Int) {
        viewModel.addProductToCart(productId) { message ->
            if (left > 1 && message == "Product Added to Cart") addToCart(left - 1) else toast(message)
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navigation.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) }
            Text(
                "DETAILS", Modifier.weight(1f).wrapContentWidth(),
                fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 20.sp
            )
            IconButton(onClick = { Favorites.toggle(context, productId) }) {
                Icon(
                    if (productId in Favorites.ids) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    null, tint = if (productId in Favorites.ids) Coral else LocalContentColor.current
                )
            }
        }

        Box(
            Modifier.padding(top = 12.dp).fillMaxWidth().height(360.dp)
                .clip(RoundedCornerShape(24.dp)).background(Peach)
        ) {
            AsyncImage(
                model = product.imgUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop, // fills the whole card without stretching
                modifier = Modifier.fillMaxSize()
            )
        }

        Text(
            product.name.uppercase(), Modifier.padding(top = 20.dp),
            fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 22.sp
        )
        Text(
            product.category + "  •  " + product.soldItem + " sold",
            color = Coral, fontSize = 13.sp,
            modifier = Modifier.clickable {
                navigation.navigate(MyScreens.CategoryScreen.route + "/" + product.category)
            }
        )
        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            (1..5).forEach { star ->
                Icon(
                    Icons.Default.Star,
                    contentDescription = "Rate $star",
                    tint = if (star <= Math.round(product.rating)) Coral else Color.LightGray,
                    modifier = Modifier.size(28.dp).clickable {
                        viewModel.rateProduct(productId, star) { toast(it) }
                    }
                )
            }
            Text(
                if (product.ratingCount > 0) "  ${product.rating} (${product.ratingCount})" else "  Tap a star to rate",
                color = Color.Gray, fontSize = 13.sp
            )
        }
        Text(
            product.detailText, Modifier.padding(top = 8.dp), color = Color.Gray,
            maxLines = if (expanded) Int.MAX_VALUE else 2, overflow = TextOverflow.Ellipsis
        )
        Text(
            if (expanded) "Show less" else "Read more..", color = Coral,
            modifier = Modifier.clickable { expanded = !expanded }
        )

        Row(Modifier.padding(top = 16.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Colors", fontWeight = FontWeight.Bold)
                Row(Modifier.padding(top = 8.dp)) {
                    listOf(0xFFBCA294, 0xFF33415C, 0xFF4C6488, 0xFF642732).forEachIndexed { i, value ->
                        Box(
                            Modifier.padding(end = 8.dp).size(32.dp)
                                .border(2.dp, if (color == i) Coral else Color.Transparent, CircleShape)
                                .padding(4.dp).clip(CircleShape).background(Color(value))
                                .clickable { color = i }
                        )
                    }
                }
            }
            Column {
                Text("QTY", fontWeight = FontWeight.Bold)
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    QtyButton("−", Color(0x22888888)) { if (quantity > 1) quantity-- }
                    Text("$quantity", Modifier.padding(horizontal = 14.dp))
                    QtyButton("+", Coral) { if (quantity < 10) quantity++ }
                }
            }
        }

        Row(Modifier.padding(top = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                if (product.discount > 0) {
                    Text(
                        stylePrice(product.oldPrice) + "   -${product.discount}%", color = Color.Gray, fontSize = 13.sp,
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                    )
                }
                Text(
                    stylePrice(product.price),
                    fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 20.sp
                )
            }
            Button(
                onClick = { if (NetworkChecker(context).isInternetConnected) addToCart(quantity) else toast("No internet") },
                enabled = !viewModel.isAddingProduct.value,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = Color.Black, contentColor = Color.White),
                modifier = Modifier.height(48.dp)
            ) {
                Text(if (viewModel.isAddingProduct.value) "Adding..." else "Add to cart")
            }
        }

        Divider(Modifier.padding(vertical = 24.dp))
        Text("Comments", fontWeight = FontWeight.Bold)
        viewModel.comments.value.forEach {
            Card(
                Modifier.fillMaxWidth().padding(top = 8.dp), elevation = 0.dp,
                border = BorderStroke(1.dp, Color(0x33888888)), shape = RoundedCornerShape(14.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(it.userEmail, fontSize = 12.sp, color = Color.Gray)
                    Text(it.text)
                }
            }
        }
        OutlinedTextField(
            value = comment, onValueChange = { comment = it },
            placeholder = { Text("Write a comment") },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            trailingIcon = {
                IconButton(onClick = {
                    if (comment.isNotBlank()) {
                        viewModel.addNewComment(productId, comment) { toast(it) }
                        comment = ""
                    }
                }) { Icon(Icons.Default.Send, null) }
            }
        )
    }
}

@Composable
private fun QtyButton(label: String, background: Color, onClick: () -> Unit) {
    Box(
        Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(background).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(label, fontSize = 18.sp) }
}