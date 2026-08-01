package com.example.ui.screens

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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CartItem
import com.example.ui.DeliViewModel
import com.example.ui.Screen
import com.example.ui.components.CategoryIcon
import com.example.ui.components.DeliButton
import com.example.ui.components.GoldDivider
import com.example.ui.theme.*

@Composable
fun CartScreen(viewModel: DeliViewModel) {
    val cartItems by viewModel.cartItems.collectAsState()
    val subtotal by viewModel.cartSubtotal.collectAsState()
    val total by viewModel.cartTotal.collectAsState()
    val coupon by viewModel.appliedCoupon.collectAsState()
    val couponError by viewModel.couponError.collectAsState()

    val orderType by viewModel.orderType.collectAsState()
    val selectedTime by viewModel.selectedTime.collectAsState()
    val orderNotes by viewModel.orderNotes.collectAsState()

    var couponCodeInput by remember { mutableStateOf("") }
    var addressInput by remember { mutableStateOf("") }

    val pickupTimes = listOf(
        "הקדם האפשרי (היום)",
        "היום בין 14:00 ל-16:00",
        "היום בין 18:00 ל-20:00",
        "מחר בבוקר (09:00-11:00)",
        "יום שישי הקרוב (איסוף לשבת)"
    )

    var showTimeDropdown by remember { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                com.example.ui.components.DeliTopBar(
                    title = "סל הקניות שלי",
                    onBackClick = { viewModel.navigateTo(Screen.Home) }
                )
            },
            bottomBar = {
                com.example.ui.components.DeliBottomNavigation(
                    currentScreen = Screen.Cart,
                    onNavigate = { viewModel.navigateTo(it) },
                    cartItemCount = cartItems.sumOf { it.quantity }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            if (cartItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RemoveShoppingCart,
                            contentDescription = null,
                            tint = AntiqueGold,
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "סל הקניות שלך ריק",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "הוסיפו מעדנים ריחניים לחלה של שבת ותבשילים מסורתיים למלא את הסל.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        DeliButton(
                            text = "למעבר לתפריט",
                            onClick = { viewModel.navigateTo(Screen.Search) },
                            icon = Icons.Filled.Storefront
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Cart Items List
                    item {
                        Text(
                            text = "המוצרים שנבחרו (${cartItems.size})",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    items(cartItems) { item ->
                        CartListItem(
                            item = item,
                            onQtyIncrease = { viewModel.updateCartQuantity(item, 1) },
                            onQtyDecrease = { viewModel.updateCartQuantity(item, -1) },
                            onRemove = { viewModel.removeFromCart(item.id) }
                        )
                    }

                    item {
                        GoldDivider(modifier = Modifier.padding(vertical = 8.dp))
                    }

                    // 2. Order Options (Pickup vs Delivery)
                    item {
                        Column {
                            Text(
                                text = "אופן קבלת ההזמנה",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OptionTabButton(
                                    label = "איסוף עצמי מהסניף",
                                    selected = orderType == "איסוף עצמי",
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.setOrderType("איסוף עצמי") }
                                )
                                OptionTabButton(
                                    label = "משלוח עד הבית",
                                    selected = orderType == "משלוח",
                                    modifier = Modifier.weight(1f),
                                    onClick = { viewModel.setOrderType("משלוח") }
                                )
                            }
                        }
                    }

                    // Shipping Details Address or Pickup Branch
                    item {
                        if (orderType == "משלוח") {
                            Column {
                                Text(
                                    text = "כתובת למשלוח:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = addressInput,
                                    onValueChange = { addressInput = it },
                                    placeholder = { Text("רחוב, מספר בית, עיר, קומה, כניסה") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AntiqueGold,
                                        unfocusedBorderColor = AntiqueGold.copy(alpha = 0.5f)
                                    )
                                )
                            }
                        } else {
                            Column {
                                Text(
                                    text = "סניף לאיסוף: סניף הדגל ירושלים",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "רחוב יפו 78, ירושלים (ליד השוק)",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    // Time Picker Dropdown Trigger
                    item {
                        Column {
                            Text(
                                text = "מועד אספקה מבוקש:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box {
                                OutlinedTextField(
                                    value = selectedTime,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = {
                                        IconButton(onClick = { showTimeDropdown = !showTimeDropdown }) {
                                            Icon(imageVector = Icons.Filled.ArrowDropDown, contentDescription = null)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showTimeDropdown = !showTimeDropdown },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AntiqueGold,
                                        unfocusedBorderColor = AntiqueGold.copy(alpha = 0.5f)
                                    )
                                )
                                DropdownMenu(
                                    expanded = showTimeDropdown,
                                    onDismissRequest = { showTimeDropdown = false },
                                    modifier = Modifier.fillMaxWidth(0.9f)
                                ) {
                                    pickupTimes.forEach { timeOption ->
                                        DropdownMenuItem(
                                            text = { Text(timeOption) },
                                            onClick = {
                                                viewModel.setSelectedTime(timeOption)
                                                showTimeDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Discount Coupon System
                    item {
                        Column {
                            Text(
                                text = "קופון הנחה",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = couponCodeInput,
                                    onValueChange = { couponCodeInput = it },
                                    placeholder = { Text("הזינו קוד קופון") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AntiqueGold,
                                        unfocusedBorderColor = AntiqueGold.copy(alpha = 0.5f)
                                    ),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (couponCodeInput.isNotBlank()) {
                                            viewModel.applyCoupon(couponCodeInput)
                                        }
                                    },
                                    modifier = Modifier.height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("החל", color = ClassicNavyDark, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (coupon != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(OliveGreen.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "קופון ${coupon!!.first} מופעל בהצלחה!",
                                        color = OliveGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    IconButton(
                                        onClick = {
                                            viewModel.removeCoupon()
                                            couponCodeInput = ""
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(imageVector = Icons.Filled.Close, contentDescription = "בטל", tint = Color.Red, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            if (couponError != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = couponError!!,
                                    color = Color.Red,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }

                    item {
                        GoldDivider(modifier = Modifier.padding(vertical = 8.dp))
                    }

                    // 4. Summary Details
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SoftCream, RoundedCornerShape(8.dp))
                                .border(1.dp, AntiqueGold.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "סיכום הזמנה",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            SummaryDetailRow(label = "סכום ביניים:", value = "₪ $subtotal")
                            
                            if (coupon != null) {
                                val discountText = if (coupon!!.second <= 1.0) {
                                    "- ₪ ${(subtotal * coupon!!.second)}"
                                } else {
                                    "- ₪ ${coupon!!.second}"
                                }
                                SummaryDetailRow(label = "הנחת קופון (${coupon!!.first}):", value = discountText, isGreen = true)
                            }
                            
                            SummaryDetailRow(label = "דמי משלוח/איסוף:", value = if (orderType == "משלוח") "₪ 20.0" else "חינם")
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(AntiqueGold.copy(alpha = 0.4f)))
                            Spacer(modifier = Modifier.height(8.dp))

                            val finalSum = total + (if (orderType == "משלוח") 20.0 else 0.0)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "סה''כ לתשלום:",
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "₪ $finalSum",
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Checkout CTA button
                    item {
                        DeliButton(
                            text = if (orderType == "משלוח") "בצע הזמנה ומשלוח" else "בצע הזמנה לאיסוף עצמי",
                            onClick = {
                                viewModel.placeOrder(addressInput)
                            },
                            icon = Icons.Filled.CreditCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartListItem(
    item: CartItem,
    onQtyIncrease: () -> Unit,
    onQtyDecrease: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, shape = RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Icon
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(SoftCream),
                contentAlignment = Alignment.Center
            ) {
                CategoryIcon(
                    iconName = when (item.categoryId) {
                        "breads" -> "local_bread"
                        "challahs" -> "bakery_dining"
                        "smoked_fish" -> "set_meal"
                        "meats" -> "dinner_dining"
                        else -> "stars"
                    },
                    tint = AntiqueGold,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details Column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.nameHe,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "משקל: ${item.weightHe}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                if (item.notes.isNotBlank()) {
                    Text(
                        text = "הערה: ${item.notes}",
                        fontSize = 11.sp,
                        color = OliveGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Text(
                    text = "₪ ${item.price} ליח'",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Quantity Editor & Remove Block
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                    Icon(imageVector = Icons.Filled.Delete, contentDescription = "הסר", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
                
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .border(1.dp, AntiqueGold.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .background(SoftCream)
                ) {
                    IconButton(onClick = onQtyDecrease, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Filled.Remove, contentDescription = null, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = item.quantity.toString(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(onClick = onQtyIncrease, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun OptionTabButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else SoftCream)
            .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else AntiqueGold.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SummaryDetailRow(label: String, value: String, isGreen: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (isGreen) OliveGreen else MaterialTheme.colorScheme.primary
        )
    }
}
