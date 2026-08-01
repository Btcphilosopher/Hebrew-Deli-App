package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DeliOrder
import com.example.data.FavoriteItem
import com.example.ui.DeliViewModel
import com.example.ui.Screen
import com.example.ui.components.CategoryIcon
import com.example.ui.components.DeliButton
import com.example.ui.components.GoldDivider
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(viewModel: DeliViewModel) {
    val context = LocalContext.current
    val cartItems by viewModel.cartItems.collectAsState()
    val favorites by viewModel.favoriteItems.collectAsState()
    val orders by viewModel.orderHistory.collectAsState()
    val points by viewModel.clubPoints.collectAsState()

    var activeTab by remember { mutableStateOf("history") } // "history" or "favorites" or "settings"

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                com.example.ui.components.DeliTopBar(
                    title = "החשבון שלי",
                    onBackClick = { viewModel.navigateTo(Screen.Home) }
                )
            },
            bottomBar = {
                com.example.ui.components.DeliBottomNavigation(
                    currentScreen = Screen.Profile,
                    onNavigate = { viewModel.navigateTo(it) },
                    cartItemCount = cartItems.sumOf { it.quantity }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // 1. Profile Avatar Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SoftCream)
                        .border(1.dp, AntiqueGold.copy(alpha = 0.3f))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "יש", // ישראל ישראלי
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            fontFamily = FontFamily.Serif
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "ישראל ישראלי",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "חבר זהב | yisrael@beitdeli.co.il",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .border(1.dp, AntiqueGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Stars, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "יתרת נקודות מועדון: $points",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // 2. Tab Selectors
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .border(1.dp, AntiqueGold.copy(alpha = 0.2f))
                ) {
                    ProfileTabButton(
                        label = "היסטוריית הזמנות",
                        selected = activeTab == "history",
                        modifier = Modifier.weight(1.0f),
                        onClick = { activeTab = "history" }
                    )
                    ProfileTabButton(
                        label = "המועדפים שלי",
                        selected = activeTab == "favorites",
                        modifier = Modifier.weight(1.0f),
                        onClick = { activeTab = "favorites" }
                    )
                    ProfileTabButton(
                        label = "הגדרות וחשבון",
                        selected = activeTab == "settings",
                        modifier = Modifier.weight(1.0f),
                        onClick = { activeTab = "settings" }
                    )
                }

                // 3. Tab Contents
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (activeTab) {
                        "history" -> {
                            if (orders.isEmpty()) {
                                EmptyProfileState(
                                    icon = Icons.Filled.History,
                                    title = "אין הזמנות קודמות",
                                    desc = "ההזמנות שתבצעו באפליקציה יופיעו כאן למעקב מהיר ושחזור נוח."
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(orders) { order ->
                                        OrderHistoryItem(order = order)
                                    }
                                }
                            }
                        }

                        "favorites" -> {
                            if (favorites.isEmpty()) {
                                EmptyProfileState(
                                    icon = Icons.Filled.FavoriteBorder,
                                    title = "אין מוצרים במועדפים",
                                    desc = "סמנו מוצרים בלב בעמוד המוצר כדי לשמור אותם כאן לרכישה מהירה בשניות."
                                )
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(favorites) { fav ->
                                        FavoriteListItem(fav = fav, onDetailClick = {
                                            viewModel.navigateTo(Screen.ProductDetail(fav.id))
                                        }, onRemove = {
                                            val p = viewModel.products.find { it.id == fav.id }
                                            if (p != null) {
                                                viewModel.toggleFavorite(p)
                                            }
                                        })
                                    }
                                }
                            }
                        }

                        "settings" -> {
                            SettingsTabContent {
                                Toast.makeText(context, "פעולה נשמרה בהצלחה", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileTabButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            if (selected) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(2.dp)
                        .background(AntiqueGold)
                )
            }
        }
    }
}

@Composable
fun OrderHistoryItem(order: DeliOrder) {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val dateString = formatter.format(Date(order.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "הזמנה מס' #${1000 + order.orderId}",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                
                // Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(OliveGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = order.status,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = OliveGreenDark
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "תאריך: $dateString",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = "סוג הזמנה: ${order.orderType} | שעה: ${order.selectedTime}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(AntiqueGold.copy(alpha = 0.15f)))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "מוצרים: ${order.itemsSummary}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "סה''כ שולם:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "₪ ${order.totalPrice}",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun FavoriteListItem(
    fav: FavoriteItem,
    onDetailClick: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDetailClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(SoftCream),
                    contentAlignment = Alignment.Center
                ) {
                    CategoryIcon(
                        iconName = when (fav.categoryId) {
                            "breads" -> "local_bread"
                            "challahs" -> "bakery_dining"
                            "smoked_fish" -> "set_meal"
                            else -> "stars"
                        },
                        tint = AntiqueGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = fav.nameHe,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "₪ ${fav.price}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            IconButton(onClick = onRemove) {
                Icon(imageVector = Icons.Filled.Favorite, contentDescription = "הסר", tint = Color.Red)
            }
        }
    }
}

@Composable
fun EmptyProfileState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AntiqueGold.copy(alpha = 0.7f),
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = desc,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun SettingsTabContent(onSave: () -> Unit) {
    var notificationEnabled by remember { mutableStateOf(true) }
    var locationEnabled by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "הגדרות יישומון",
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.primary
        )

        // Notification Switch Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SoftCream, RoundedCornerShape(8.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "קבלת התראות דחיפה", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(text = "מבצעים שבועיים, סטטוס הזמנה וחגים", fontSize = 11.sp, color = Color.Gray)
            }
            Switch(
                checked = notificationEnabled,
                onCheckedChange = { notificationEnabled = it },
                colors = SwitchDefaults.colors(checkedThumbColor = AntiqueGold, checkedTrackColor = MaterialTheme.colorScheme.primary)
            )
        }

        // Location Switch Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SoftCream, RoundedCornerShape(8.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "שירותי מיקום לסניף קרוב", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(text = "הצגת הסניף הכי קרוב אלייך אוטומטית", fontSize = 11.sp, color = Color.Gray)
            }
            Switch(
                checked = locationEnabled,
                onCheckedChange = { locationEnabled = it },
                colors = SwitchDefaults.colors(checkedThumbColor = AntiqueGold, checkedTrackColor = MaterialTheme.colorScheme.primary)
            )
        }

        // Billing Details Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "אמצעי תשלום שמור",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.CreditCard, contentDescription = null, tint = AntiqueGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "כרטיס ויזה מסתיים ב-4492 (שמור)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        DeliButton(
            text = "שמור שינויים",
            onClick = onSave,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
