package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Product
import com.example.ui.DeliViewModel
import com.example.ui.Screen
import com.example.ui.components.CategoryIcon
import com.example.ui.theme.*

@Composable
fun SearchScreen(viewModel: DeliViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filteredProducts by viewModel.filteredProducts.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    
    val selectedCategory by viewModel.selectedFilterCategory.collectAsState()
    val selectedKosher by viewModel.selectedFilterKosher.collectAsState()
    val selectedMaxPrice by viewModel.selectedMaxPrice.collectAsState()

    var showFilters by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                com.example.ui.components.DeliTopBar(
                    title = "תפריט ומעדנים",
                    onBackClick = { viewModel.navigateTo(Screen.Home) }
                )
            },
            bottomBar = {
                com.example.ui.components.DeliBottomNavigation(
                    currentScreen = Screen.Search,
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
                // 1. Search Bar & Filter Toggle Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Search, contentDescription = "חיפוש")
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(imageVector = Icons.Filled.Clear, contentDescription = "נקה")
                                }
                            }
                        },
                        placeholder = { Text("חפשו לחם, פסטרמה, גבינה...") },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AntiqueGold,
                            unfocusedBorderColor = AntiqueGold.copy(alpha = 0.5f)
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Filters toggle
                    IconButton(
                        onClick = { showFilters = !showFilters },
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (showFilters || selectedCategory != null || selectedKosher != null)
                                    AntiqueGold.copy(alpha = 0.2f)
                                else SoftCream
                            )
                            .border(1.dp, AntiqueGold.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = "מסננים",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // 2. Expandable Filter Drawer/Box
                if (showFilters) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp)
                            .shadow(2.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.4f)),
                        colors = CardDefaults.cardColors(containerColor = SoftCream)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "סינון לפי כשרות:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                KosherChip(
                                    label = "העדה החרדית",
                                    selected = selectedKosher == "העדה החרדית",
                                    onClick = {
                                        viewModel.setFilterKosher(
                                            if (selectedKosher == "העדה החרדית") null else "העדה החרדית"
                                        )
                                    }
                                )
                                KosherChip(
                                    label = "מהדרין",
                                    selected = selectedKosher == "מהדרין",
                                    onClick = {
                                        viewModel.setFilterKosher(
                                            if (selectedKosher == "מהדרין") null else "מהדרין"
                                        )
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "מחיר מקסימלי: ₪ ${selectedMaxPrice.toInt()}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Slider(
                                value = selectedMaxPrice,
                                onValueChange = { viewModel.setMaxPrice(it) },
                                valueRange = 10f..120f,
                                steps = 11,
                                colors = SliderDefaults.colors(
                                    thumbColor = AntiqueGold,
                                    activeTrackColor = AntiqueGold,
                                    inactiveTrackColor = AntiqueGold.copy(alpha = 0.24f)
                                )
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            TextButton(
                                onClick = { viewModel.clearFilters() },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("אפס את כל המסננים", color = Color.Red, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // 3. Category selector strip
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        CategoryChip(
                            label = "הכל",
                            selected = selectedCategory == null,
                            onClick = { viewModel.setFilterCategory(null) }
                        )
                    }
                    items(viewModel.categories) { cat ->
                        CategoryChip(
                            label = cat.nameHe,
                            selected = selectedCategory == cat.id,
                            onClick = { viewModel.setFilterCategory(cat.id) }
                        )
                    }
                }

                // 4. Products grid
                if (filteredProducts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SearchOff,
                                contentDescription = null,
                                tint = AntiqueGold,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "לא נמצאו מוצרים תואמים",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "נסו לשנות את מילות החיפוש או לאפס את המסננים.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredProducts) { product ->
                            ProductGridItem(product = product) {
                                viewModel.navigateTo(Screen.ProductDetail(product.id))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else SoftCream)
            .border(
                1.dp,
                if (selected) MaterialTheme.colorScheme.primary else AntiqueGold.copy(alpha = 0.5f),
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Color.White else MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun KosherChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) OliveGreen else Color.White)
            .border(1.dp, if (selected) OliveGreen else AntiqueGold, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = if (selected) Color.White else OliveGreen,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ProductGridItem(
    product: Product,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .shadow(2.dp, shape = RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(SoftCream),
                contentAlignment = Alignment.Center
            ) {
                CategoryIcon(
                    iconName = when (product.categoryId) {
                        "breads" -> "local_bread"
                        "challahs" -> "bakery_dining"
                        "smoked_fish" -> "set_meal"
                        "meats" -> "dinner_dining"
                        "wine" -> "wine_bar"
                        else -> "stars"
                    },
                    tint = AntiqueGold,
                    modifier = Modifier.size(36.dp)
                )
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = product.nameHe,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = product.kosherHe,
                    fontSize = 9.sp,
                    color = OliveGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "₪ ${product.price}",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = product.weightHe,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
