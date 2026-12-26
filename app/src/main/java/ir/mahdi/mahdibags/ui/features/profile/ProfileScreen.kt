package ir.mahdi.mahdibags.ui.features.profile

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import dev.burnoo.cokoin.navigation.getNavController
import dev.burnoo.cokoin.navigation.getNavViewModel
import ir.mahdi.mahdibags.R
import ir.mahdi.mahdibags.ui.features.product.MainTextField
import ir.mahdi.mahdibags.ui.theme.AppSettings
import ir.mahdi.mahdibags.ui.theme.Shapes
import ir.mahdi.mahdibags.util.MyScreens
import ir.mahdi.mahdibags.util.styleTime

// ---------- Colors (they follow the dark mode setting) ----------
private val Gold = Color(0xFFB8862B)
private val ScreenBg: Color get() = if (AppSettings.dark) Color(0xFF141210) else Color(0xFFFCF5EE)
private val CardBg: Color get() = if (AppSettings.dark) Color(0xFF221F1C) else Color(0xFFFFFAF5)
private val IconCircle: Color get() = if (AppSettings.dark) Color(0xFF3A3128) else Color(0xFFF3E4D3)
private val TextDark: Color get() = if (AppSettings.dark) Color(0xFFF5EFE6) else Color(0xFF1F1B16)
private val TextGray: Color get() = if (AppSettings.dark) Color(0xFFB8AEA3) else Color(0xFF6B625A)
private val HeaderStart: Color get() = if (AppSettings.dark) Color(0xFF2E2620) else Color(0xFFFFF6EC)
private val HeaderEnd: Color get() = if (AppSettings.dark) Color(0xFF1E1A17) else Color(0xFFF6E3CE)
private val AvatarBg: Color get() = if (AppSettings.dark) Color(0xFF3A3632) else Color(0xFFEDEDED)
private val WaveBack: Color get() = if (AppSettings.dark) Color(0xFF1C1814) else Color(0xFFF7E9DA)
private val WaveFront: Color get() = if (AppSettings.dark) Color(0xFF25201B) else Color(0xFFF1DCC6)

@Composable
fun ProfileScreen() {

    val context = LocalContext.current
    val navigation = getNavController()
    val viewModel = getNavViewModel<ProfileViewModel>()

    // Load once, not on every recomposition
    LaunchedEffect(Unit) { viewModel.loadUserData() }

    val email = viewModel.email.value
    // TODO: replace with a real name field from your ViewModel when you have one
    val userName = email.substringBefore("@").replaceFirstChar { it.uppercase() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {

        // decorative waves behind everything
        BottomWaves(modifier = Modifier.align(Alignment.BottomCenter))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {

            ProfileToolbar(
                onBackClicked = { navigation.popBackStack() },
                onEditClicked = { viewModel.showLocationDialog.value = true }
            )

            ProfileHeaderCard(
                name = userName,
                email = email,
                onEditClicked = { viewModel.showLocationDialog.value = true }
            )

            Spacer(modifier = Modifier.height(20.dp))

            ProfileInfoCard(
                icon = Icons.Default.Email,
                title = "Email Address",
                value = email,
                onClick = null
            )
            ProfileInfoCard(
                icon = Icons.Default.LocationOn,
                title = "Address",
                value = viewModel.address.value,
                onClick = { viewModel.showLocationDialog.value = true }
            )
            ProfileInfoCard(
                icon = Icons.Default.Home,
                title = "Postal Code",
                value = viewModel.postalCode.value,
                onClick = { viewModel.showLocationDialog.value = true }
            )
            ProfileInfoCard(
                icon = Icons.Default.DateRange,
                title = "Login Time",
                value = styleTime(viewModel.loginTime.value.toLongOrNull() ?: 0L),
                onClick = null
            )

            Spacer(modifier = Modifier.height(24.dp))

            SignOutButton {
                Toast.makeText(context, "Hope to see you again :)", Toast.LENGTH_SHORT).show()
                viewModel.signOut()

                navigation.navigate(MyScreens.MainScreen.route) {
                    popUpTo(MyScreens.MainScreen.route) { inclusive = true }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            ThankYouFooter()
        }

        if (viewModel.showLocationDialog.value) {
            AddUserLocationDataDialog(
                showSaveLocation = false,
                onDismiss = { viewModel.showLocationDialog.value = false },
                onSubmitClicked = { address, postalCode, _ ->
                    viewModel.setUserLocation(address, postalCode)
                    // read the saved values again, so the new address is shown at once
                    viewModel.loadUserData()
                }
            )
        }
    }
}

// ---------- Toolbar ----------
@Composable
fun ProfileToolbar(
    onBackClicked: () -> Unit,
    onEditClicked: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        IconButton(onClick = onBackClicked) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = TextDark
            )
        }

        Text(
            text = "My Profile",
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(IconCircle)
                .clickable { onEditClicked() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit",
                tint = TextDark,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ---------- Header card ----------
@Composable
fun ProfileHeaderCard(
    name: String,
    email: String,
    onEditClicked: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(230.dp),
        shape = RoundedCornerShape(28.dp),
        elevation = 6.dp,
        backgroundColor = CardBg
    ) {
        Box(
            modifier = Modifier.background(
                Brush.linearGradient(listOf(HeaderStart, HeaderEnd))
            )
        ) {

            // Character illustration (res/drawable/img)
            Image(
                painter = painterResource(id = R.drawable.img),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomEnd,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .fillMaxWidth(0.52f)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 20.dp, top = 12.dp, bottom = 16.dp)
                    .fillMaxWidth(0.62f),
                verticalArrangement = Arrangement.Center
            ) {

                // Avatar + crown
                Box {
                    Box(
                        modifier = Modifier
                            .padding(top = 14.dp)
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(AvatarBg)
                            .border(2.dp, Gold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = TextDark,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                    Text(
                        text = "👑",
                        fontSize = 20.sp,
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = email,
                    fontSize = 13.sp,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onEditClicked,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Gold),
                    colors = ButtonDefaults.outlinedButtonColors(
                        backgroundColor = Color.Transparent,
                        contentColor = Gold
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Edit Profile", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

// ---------- Info rows ----------
@Composable
fun ProfileInfoCard(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: (() -> Unit)?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        shape = RoundedCornerShape(22.dp),
        elevation = 2.dp,
        backgroundColor = CardBg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(IconCircle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextDark,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )
                Text(
                    text = value,
                    fontSize = 15.sp,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = TextDark
            )
        }
    }
}

// ---------- Sign out ----------
@Composable
fun SignOutButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = Gold,
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.elevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(58.dp)
    ) {
        Icon(
            imageVector = Icons.Default.ExitToApp,
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = "Sign Out", fontSize = 20.sp, fontWeight = FontWeight.Medium)
    }
}

// ---------- Footer ----------
@Composable
fun ThankYouFooter() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(Gold.copy(alpha = 0.6f))
            )
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = null,
                tint = Gold,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .size(40.dp)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(Gold.copy(alpha = 0.6f))
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Thank you for being with us ❤️",
            fontSize = 15.sp,
            letterSpacing = 1.sp,
            color = TextGray
        )
    }
}

// ---------- Decorative waves ----------
@Composable
fun BottomWaves(modifier: Modifier = Modifier) {
    // read the colors here, so the canvas redraws when the mode changes
    val back = WaveBack
    val front = WaveFront

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp)
    ) {
        val w = size.width
        val h = size.height

        val backPath = Path().apply {
            moveTo(0f, h * 0.30f)
            cubicTo(w * 0.30f, h * 0.85f, w * 0.65f, h * 0.05f, w, h * 0.35f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backPath, back)

        val frontPath = Path().apply {
            moveTo(0f, h * 0.65f)
            cubicTo(w * 0.35f, h * 1.05f, w * 0.70f, h * 0.45f, w, h * 0.75f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(frontPath, front)
    }
}

// ---------- Location dialog ----------
@Composable
fun AddUserLocationDataDialog(
    showSaveLocation: Boolean,
    onDismiss: () -> Unit,
    onSubmitClicked: (String, String, Boolean) -> Unit
) {

    val context = LocalContext.current
    val checkedState = remember { mutableStateOf(true) }
    val userAddress = remember { mutableStateOf("") }
    val userPostalCode = remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {

        Card(
            elevation = 8.dp,
            shape = Shapes.medium,
            backgroundColor = CardBg,
            contentColor = TextDark
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Add Location Data",
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )

                MainTextField(userAddress.value, "your address...") {
                    userAddress.value = it
                }

                MainTextField(userPostalCode.value, "your postal code...") {
                    userPostalCode.value = it
                }

                if (showSaveLocation) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checkedState.value,
                            onCheckedChange = { checkedState.value = it },
                        )
                        Text(text = "Save To Profile")
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = "Cancel", color = TextGray)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(onClick = {
                        if (userAddress.value.isNotBlank() && userPostalCode.value.isNotBlank()) {
                            onSubmitClicked(
                                userAddress.value,
                                userPostalCode.value,
                                checkedState.value
                            )
                            onDismiss.invoke()
                        } else {
                            Toast.makeText(context, "please write first...", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }) {
                        Text(text = "Ok", color = Gold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}