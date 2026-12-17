package ir.mahdi.mahdibags.ui.features.main

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import android.widget.Toast
import ir.mahdi.mahdibags.model.repository.user.UserRepository
import ir.mahdi.mahdibags.ui.theme.BackgroundMain
import ir.mahdi.mahdibags.ui.theme.Blue
import ir.mahdi.mahdibags.util.CATEGORY
import kotlinx.coroutines.delay
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.burnoo.cokoin.navigation.getNavController
import ir.mahdi.mahdibags.model.net.ApiService
import ir.mahdi.mahdibags.ui.theme.AccentNames
import ir.mahdi.mahdibags.ui.theme.AppSettings
import ir.mahdi.mahdibags.util.MyScreens
import dev.burnoo.cokoin.get
import androidx.compose.ui.window.Dialog
import com.google.gson.JsonObject
import kotlinx.coroutines.launch

object Menu {
    var open by mutableStateOf(false)
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun MainScreen() {
    val state = rememberDrawerState(DrawerValue.Closed)
    val navigation = getNavController()
    val context = LocalContext.current
    val userRepository = get<UserRepository>()
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf("") }

    LaunchedEffect(Menu.open) {
        if (Menu.open) {
            state.open()
            Menu.open = false
        }
    }

    fun go(action: () -> Unit) {
        scope.launch { state.close() }
        action()
    }
    fun openSection(section: Section) =
        go { navigation.navigate(MyScreens.ListingScreen.route + "/" + section.route) }

    ModalDrawer(
        drawerState = state,
        gesturesEnabled = state.isOpen,
        drawerShape = RoundedCornerShape(topEnd = 32.dp, bottomEnd = 32.dp),
        drawerBackgroundColor = BackgroundMain,
        drawerContent = {
            val open = state.targetValue == DrawerValue.Open
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                DrawerHeader(userRepository.getUserName() ?: "")

                var index = 0
                fun nextIndex() = index++

                DrawerItem("📦", "Track my orders", true, open, nextIndex()) { go { page = "orders" } }
                DrawerItem("🛒", "My cart", false, open, nextIndex()) { go { navigation.navigate(MyScreens.CartScreen.route) } }
                DrawerItem("❤", "My favorites", false, open, nextIndex()) { openSection(Section.FAVORITES) }

                DrawerLabel("Collections")
                DrawerItem("✨", "Newest", false, open, nextIndex()) { openSection(Section.NEWEST) }
                DrawerItem("🔥", "Best sellers", false, open, nextIndex()) { openSection(Section.BEST_SELLERS) }
                DrawerItem("⭐", "Top rated", false, open, nextIndex()) { openSection(Section.TOP_RATED) }
                DrawerItem("🏷", "Special offers", false, open, nextIndex()) { openSection(Section.OFFERS) }
                DrawerItem("👑", "Premium collection", false, open, nextIndex()) { openSection(Section.PREMIUM) }
                DrawerItem("🕘", "Recently viewed", false, open, nextIndex()) { openSection(Section.RECENT) }
                DrawerItem("🗂", "Categories", false, open, nextIndex()) { go { page = "categories" } }

                DrawerLabel("Account and help")
                DrawerItem("👤", "Profile", false, open, nextIndex()) { go { navigation.navigate(MyScreens.ProfileScreen.route) } }
                DrawerItem("💬", "Chat support", false, open, nextIndex()) { go { page = "chat" } }
                DrawerItem("⚙", "Settings", false, open, nextIndex()) { go { page = "settings" } }
                DrawerItem("ℹ", "About", false, open, nextIndex()) { go { page = "about" } }

                Divider(Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
                DrawerItem("🚪", "Logout", false, open, nextIndex()) {
                    go {
                        userRepository.signOut()
                        Toast.makeText(context, "Hope to see you again :)", Toast.LENGTH_SHORT).show()
                        navigation.navigate(MyScreens.MainScreen.route) {
                            popUpTo(MyScreens.MainScreen.route) { inclusive = true }
                        }
                    }
                }
                Text(
                    "Thank you for shopping with us ❤", Modifier.fillMaxWidth().padding(20.dp),
                    textAlign = TextAlign.Center, fontSize = 12.sp, color = Color.Gray
                )
            }
        }
    ) {
        NewHome()
    }

    if (page == "categories") InfoDialog("Categories", { page = "" }) {
        CATEGORY.forEach {
            Text(
                it.first,
                Modifier.fillMaxWidth()
                    .clickable { page = ""; navigation.navigate(MyScreens.CategoryScreen.route + "/" + it.first) }
                    .padding(vertical = 12.dp)
            )
        }
    }

    if (page == "chat") ChatDialog { page = "" }

    if (page == "orders") OrdersDialog { page = "" }

    if (page == "settings") InfoDialog("Settings", { page = "" }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dark mode", Modifier.weight(1f))
            Switch(checked = AppSettings.dark, onCheckedChange = { AppSettings.dark = it; AppSettings.save(context) })
        }
        Text("Color", Modifier.padding(top = 8.dp))
        AccentNames.forEachIndexed { i, name ->
            Row(
                Modifier.fillMaxWidth().clickable { AppSettings.accent = i; AppSettings.save(context) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = AppSettings.accent == i, onClick = { AppSettings.accent = i; AppSettings.save(context) })
                Text(name)
            }
        }
    }

    if (page == "about") InfoDialog("About", { page = "" }) {
        // write your own name here
        Text("About Us\n" +
                "\n" +
                "Welcome to MAHDI Bag Store!\n" +
                "\n" +
                "MAHDI is an online bag shopping application designed to make your shopping experience simple, convenient, and enjoyable.\n" +
                "\n" +
                "Our goal is to provide a collection of stylish and practical bags for different needs and occasions. You can explore products, view details, and find the right bag for your style.\n" +
                "\n" +
                "We believe shopping should be easy, fast, and accessible to everyone.\n" +
                "\n" +
                "Thank you for choosing MAHDI!")
    }
}

@Composable
private fun DrawerHeader(email: String) {
    Column(Modifier.fillMaxWidth().background(Blue.copy(alpha = 0.12f)).padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(Blue.copy(alpha = 0.25f))
                    .border(2.dp, Blue, CircleShape),
                contentAlignment = Alignment.Center
            ) { Text("👜", fontSize = 28.sp) }
            Column(Modifier.padding(start = 16.dp)) {
                Text("Mahdi Bags", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                Text("Carry Your Style", fontFamily = FontFamily.Cursive, fontSize = 17.sp, color = Blue)
            }
        }
        if (email.isNotEmpty()) {
            Row(Modifier.padding(top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, null, Modifier.size(20.dp), tint = Blue)
                Text(email, Modifier.padding(start = 8.dp), fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun DrawerLabel(text: String) {
    Text(text.uppercase(), Modifier.padding(start = 28.dp, top = 18.dp, bottom = 4.dp), fontSize = 11.sp, letterSpacing = 1.5.sp, color = Color.Gray)
}

// one row of the menu: rounded icon, title, arrow. Rows slide in when the drawer opens.
@Composable
private fun DrawerItem(icon: String, title: String, highlighted: Boolean, drawerOpen: Boolean, order: Int, onClick: () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(drawerOpen) {
        shown = false
        if (drawerOpen) {
            delay(order * 30L)
            shown = true
        }
    }
    val progress by animateFloatAsState(if (shown || !drawerOpen) 1f else 0f)

    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 2.dp)
            .graphicsLayer { alpha = progress; translationX = (1f - progress) * -60f }
            .clip(RoundedCornerShape(18.dp))
            .background(if (highlighted) Blue.copy(alpha = 0.18f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(Blue.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
            Text(icon, fontSize = 18.sp)
        }
        Text(title, Modifier.weight(1f).padding(start = 16.dp), fontSize = 16.sp, fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Normal)
        Icon(Icons.Default.KeyboardArrowRight, null, tint = Color.Gray)
    }
}

@Composable
private fun InfoDialog(title: String, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title) },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), content = content) },
        confirmButton = { TextButton(onClick = onClose) { Text("Close") } }
    )
}

@Composable
private fun OrdersDialog(onClose: () -> Unit) {
    val api = get<ApiService>()
    var lines by remember { mutableStateOf(listOf("Loading...")) }

    LaunchedEffect(Unit) {
        lines = try {
            val orders = api.getOrders().getAsJsonArray("orders")
            orders.map {
                val o = it.asJsonObject
                "Order #${o["orderId"].asString}\nAmount: ${o["amount"].asString}\nStatus: ${o["state"].asString}"
            }.ifEmpty { listOf("No orders yet") }
        } catch (e: Exception) {
            listOf("Could not load orders")
        }
    }

    InfoDialog("My orders", onClose) {
        lines.forEach {
            Text(it, Modifier.padding(vertical = 8.dp))
            Divider()
        }
    }
}

@Composable
private fun ChatDialog(onClose: () -> Unit) {
    val api = get<ApiService>()
    // true = my message, false = bot
    var messages by remember { mutableStateOf(listOf(false to "Hello! I am the shop assistant. How can I help?")) }
    var input by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()

    LaunchedEffect(scroll.maxValue) { scroll.animateScrollTo(scroll.maxValue) }

    fun send() {
        val text = input.trim()
        if (text.isEmpty()) return
        input = ""
        messages = messages + (true to text)
        scope.launch {
            val reply = try {
                val body = JsonObject().apply { addProperty("text", text) }
                api.chat(body)["reply"].asString
            } catch (e: Exception) {
                "I can't reach the server."
            }
            messages = messages + (false to reply)
        }
    }

    Dialog(onDismissRequest = onClose) {
        Surface(shape = MaterialTheme.shapes.medium) {
            Column(Modifier.fillMaxWidth().height(480.dp).padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Chat support", Modifier.weight(1f), style = MaterialTheme.typography.h6)
                    TextButton(onClick = onClose) { Text("Close") }
                }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)) {
                    messages.forEach { (mine, text) ->
                        Box(Modifier.fillMaxWidth(), contentAlignment = if (mine) Alignment.CenterEnd else Alignment.CenterStart) {
                            Surface(
                                color = MaterialTheme.colors.primary.copy(alpha = if (mine) 0.3f else 0.1f),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) { Text(text, Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = input, onValueChange = { input = it },
                        placeholder = { Text("Type a message") },
                        singleLine = true, modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { send() }) { Text("Send") }
                }
            }
        }
    }
}