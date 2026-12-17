package ir.mahdi.mahdibags.ui.features.main


import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.mahdi.mahdibags.model.data.Ads
import ir.mahdi.mahdibags.model.data.Product
import ir.mahdi.mahdibags.util.TAGS

// Favorite product ids, saved on the phone
object Favorites {
    var ids by mutableStateOf(setOf<String>())

    fun load(context: Context) {
        ids = context.getSharedPreferences("favorites", 0).getStringSet("ids", null)?.toSet() ?: setOf()
    }

    fun toggle(context: Context, id: String) {
        ids = if (id in ids) ids - id else ids + id
        context.getSharedPreferences("favorites", 0).edit().putStringSet("ids", ids).apply()
    }
}

// ids of the last opened products, newest first
object RecentlyViewed {
    var ids by mutableStateOf(listOf<String>())

    fun load(context: Context) {
        ids = context.getSharedPreferences("recent", 0).getString("ids", "")!!.split(",").filter { it.isNotEmpty() }
    }

    fun add(context: Context, id: String) {
        ids = (listOf(id) + ids.filter { it != id }).take(20)
        context.getSharedPreferences("recent", 0).edit().putString("ids", ids.joinToString(",")).apply()
    }
}

@Composable
fun StoreHome(products: List<Product>, ads: List<Ads>, onProductClicked: (String) -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { Favorites.load(context) }

    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(0) } // 0 none, 1 cheapest, 2 most expensive
    var onlyFavorites by remember { mutableStateOf(false) }

    Column {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)) {



            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )

            Row {
                OutlinedButton(onClick = { sort = (sort + 1) % 3 }, shape = RoundedCornerShape(50)) {
                    Text(listOf("Sort by price", "Cheapest first", "Expensive first")[sort])
                }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { onlyFavorites = !onlyFavorites }, shape = RoundedCornerShape(50)) {
                    Text(if (onlyFavorites) "Show all" else "❤ Favorites")
                }
            }
        }

        if (query.isBlank() && sort == 0 && !onlyFavorites) {
            ProductSubjectList(TAGS, products, ads, onProductClicked)
        } else {
            var result = products.filter {
                it.name.contains(query.trim(), ignoreCase = true) && (!onlyFavorites || it.productId in Favorites.ids)
            }
            if (sort == 1) result = result.sortedBy { it.price.toLongOrNull() ?: 0L }
            if (sort == 2) result = result.sortedByDescending { it.price.toLongOrNull() ?: 0L }

            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (result.isEmpty()) Text("Nothing found", Modifier.padding(32.dp))
                result.forEach {
                    Spacer(Modifier.height(16.dp))
                    ProductItem(it, onProductClicked)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// discount label and heart button on top of the product photo
@Composable
fun ProductBadges(product: Product) {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth().padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (product.discount > 0) {
            Text(
                "-${product.discount}%",
                color = Color.White,
                fontSize = 12.sp,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFC62828))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = { Favorites.toggle(context, product.productId) }) {
            val liked = product.productId in Favorites.ids
            Icon(
                if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                null,
                tint = if (liked) Color.Red else Color.Gray
            )
        }
    }
}
