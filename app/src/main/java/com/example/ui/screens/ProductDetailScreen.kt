package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Product
import com.example.ui.DeliViewModel
import com.example.ui.components.CategoryIcon
import com.example.ui.components.DeliButton
import com.example.ui.components.GoldDivider
import com.example.ui.theme.*

@Composable
fun ProductDetailScreen(productId: String, viewModel: DeliViewModel) {
    val product = viewModel.products.find { it.id == productId } ?: return
    val favorites by viewModel.favoriteItems.collectAsState()
    val isFavorite = favorites.any { it.id == product.id }
    
    var quantity by remember { mutableStateOf(1) }
    var userNotes by remember { mutableStateOf("") }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                com.example.ui.components.DeliTopBar(
                    title = product.nameHe,
                    onBackClick = { viewModel.navigateBack() }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                // 1. Hero Product Display
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(SoftCream, JerusalemStoneLight)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CategoryIcon(
                            iconName = when (product.categoryId) {
                                "breads" -> "local_bread"
                                "challahs" -> "bakery_dining"
                                "cheeses" -> "cheese"
                                "smoked_fish" -> "set_meal"
                                "meats" -> "dinner_dining"
                                "wine" -> "wine_bar"
                                else -> "stars"
                            },
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(70.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = product.weightHe,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Floating Favorite Button
                    IconButton(
                        onClick = { viewModel.toggleFavorite(product) },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .shadow(2.dp, CircleShape)
                            .border(1.dp, AntiqueGold.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "מועדפים",
                            tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // 2. Product Name and Price
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = product.nameHe,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "₪ ${product.price}",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = product.descriptionHe,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    GoldDivider()
                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Info Fields (Kosher, Ingredients, Nutrition)
                    InfoRow(title = "כשרות:", value = product.kosherHe, isGold = true)
                    InfoRow(title = "רכיבים:", value = product.ingredientsHe)
                    InfoRow(title = "מידע תזונתי:", value = product.nutritionHe)
                    InfoRow(title = "משקל מוערך:", value = product.weightHe)

                    Spacer(modifier = Modifier.height(16.dp))
                    GoldDivider()
                    Spacer(modifier = Modifier.height(16.dp))

                    // 4. Notes input field
                    Text(
                        text = "הערות מיוחדות להכנה (לדוגמה: לפרוס דק מאוד):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    OutlinedTextField(
                        value = userNotes,
                        onValueChange = { userNotes = it },
                        placeholder = { Text("רשום הערות כאן...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AntiqueGold,
                            unfocusedBorderColor = AntiqueGold.copy(alpha = 0.5f)
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // 5. Quantity and Add to Cart Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Quantity selector
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .border(1.dp, AntiqueGold, RoundedCornerShape(8.dp))
                                .background(SoftCream, RoundedCornerShape(8.dp))
                                .padding(horizontal = 4.dp)
                        ) {
                            IconButton(
                                onClick = { if (quantity > 1) quantity-- },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = "הפחת",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = quantity.toString(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            IconButton(
                                onClick = { quantity++ },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "הוסף",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Add to cart button
                        DeliButton(
                            text = "הוסף לסל",
                            onClick = {
                                viewModel.addToCart(product, quantity, userNotes)
                                viewModel.navigateBack()
                            },
                            icon = Icons.Filled.ShoppingCart,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

@Composable
fun InfoRow(title: String, value: String, isGold: Boolean = false) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = if (isGold) AntiqueGold else OliveGreen,
                modifier = Modifier
                    .size(16.dp)
                    .offset(y = 2.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = value,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}
