package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.Screen
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    onNotificationClick: (() -> Unit)? = null,
    notificationCount: Int = 0
) {
    // Force RTL for Hebrew
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(
            tonalElevation = 4.dp,
            border = BorderStroke(width = 1.dp, color = AntiqueGold.copy(alpha = 0.5f)),
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.shadow(4.dp)
        ) {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary,
                    actionIconContentColor = MaterialTheme.colorScheme.primary
                ),
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = title,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .width(60.dp)
                                .height(1.5.dp)
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color.Transparent, AntiqueGold, Color.Transparent)
                                    )
                                )
                        )
                    }
                },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ArrowForward,
                                contentDescription = "חזור",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                actions = {
                    if (onNotificationClick != null) {
                        BadgedBox(
                            badge = {
                                if (notificationCount > 0) {
                                    Badge(
                                        containerColor = AntiqueGold,
                                        contentColor = ClassicNavyDark
                                    ) {
                                        Text(notificationCount.toString(), fontWeight = FontWeight.Bold)
                                    }
                                }
                            },
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clickable { onNotificationClick() }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "התראות",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun DeliBottomNavigation(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    cartItemCount: Int = 0
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.navigationBars)
                .shadow(12.dp, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .border(
                    BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                )
        ) {
            val items = listOf(
                NavigationItem("הבית", Icons.Filled.Home, Icons.Outlined.Home, Screen.Home),
                NavigationItem("חיפוש", Icons.Filled.Search, Icons.Outlined.Search, Screen.Search),
                NavigationItem("סל קניות", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart, Screen.Cart, cartItemCount),
                NavigationItem("המועדון", Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard, Screen.CustomerClub),
                NavigationItem("סניפים", Icons.Filled.Store, Icons.Outlined.Store, Screen.Branches),
                NavigationItem("אזור אישי", Icons.Filled.Person, Icons.Outlined.Person, Screen.Profile)
            )

            items.forEach { item ->
                val selected = when (item.screen) {
                    is Screen.Home -> currentScreen is Screen.Home
                    is Screen.Search -> currentScreen is Screen.Search
                    is Screen.Cart -> currentScreen is Screen.Cart
                    is Screen.CustomerClub -> currentScreen is Screen.CustomerClub
                    is Screen.Branches -> currentScreen is Screen.Branches
                    is Screen.Profile -> currentScreen is Screen.Profile
                    else -> false
                }

                NavigationBarItem(
                    selected = selected,
                    onClick = { onNavigate(item.screen) },
                    icon = {
                        Box {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            if (item.badgeCount > 0) {
                                Badge(
                                    containerColor = AntiqueGold,
                                    contentColor = ClassicNavyDark,
                                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 10.dp, y = (-8).dp)
                                ) {
                                    Text(item.badgeCount.toString(), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    },
                    label = {
                        Text(
                            text = item.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = AntiqueGold.copy(alpha = 0.2f)
                    )
                )
            }
        }
    }
}

private data class NavigationItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val screen: Screen,
    val badgeCount: Int = 0
)

@Composable
fun GoldDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.5.dp)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, AntiqueGold, Color.Transparent)
                )
            )
    )
}

@Composable
fun DeliButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, AntiqueGold),
        modifier = modifier
            .height(50.dp)
            .shadow(2.dp, shape = RoundedCornerShape(8.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CategoryIcon(iconName: String, tint: Color, modifier: Modifier = Modifier) {
    val imageVector = when (iconName) {
        "local_bread" -> Icons.Filled.BreakfastDining
        "bakery_dining" -> Icons.Filled.BakeryDining
        "cheese" -> Icons.Filled.Category
        "set_meal" -> Icons.Filled.SetMeal
        "restaurant_menu" -> Icons.Filled.RestaurantMenu
        "waves" -> Icons.Filled.Waves
        "dinner_dining" -> Icons.Filled.DinnerDining
        "cookie" -> Icons.Filled.Cookie
        "cake" -> Icons.Filled.Cake
        "icecream" -> Icons.Filled.Icecream
        "wine_bar" -> Icons.Filled.WineBar
        "local_drink" -> Icons.Filled.LocalDrink
        "featured_play_list" -> Icons.Filled.FeaturedPlayList
        "stars" -> Icons.Filled.Stars
        else -> Icons.Filled.Storefront
    }
    Icon(imageVector = imageVector, contentDescription = null, tint = tint, modifier = modifier)
}
