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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Branch
import com.example.ui.DeliViewModel
import com.example.ui.Screen
import com.example.ui.components.DeliButton
import com.example.ui.components.GoldDivider
import com.example.ui.theme.*

@Composable
fun BranchesScreen(viewModel: DeliViewModel) {
    val context = LocalContext.current
    val cartItems by viewModel.cartItems.collectAsState()
    
    // Interactive selected branch for "Map Details" view
    var selectedBranchId by remember { mutableStateOf("b_jlm") }
    val activeBranch = viewModel.branches.find { it.id == selectedBranchId } ?: viewModel.branches.first()

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                com.example.ui.components.DeliTopBar(
                    title = "הסניפים שלנו",
                    onBackClick = { viewModel.navigateTo(Screen.Home) }
                )
            },
            bottomBar = {
                com.example.ui.components.DeliBottomNavigation(
                    currentScreen = Screen.Branches,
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
                // 1. Mock Map Representation (A beautiful visual card displaying coordinates, address, and interactive pins)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(JerusalemStoneLight, SoftCream)
                            )
                        )
                        .border(BorderStroke(1.dp, AntiqueGold)),
                    contentAlignment = Alignment.Center
                ) {
                    // Decorative Abstract map canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Drawing some simple roads and location pin symbols
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(12.dp))
                            .border(1.dp, AntiqueGold, RoundedCornerShape(12.dp))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.LocationOn, contentDescription = null, tint = Color.Red, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = activeBranch.nameHe,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeBranch.addressHe,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "קו רוחב: ${activeBranch.latitude} | קו אורך: ${activeBranch.longitude}",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // 2. Selectable Branch Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SoftCream)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    viewModel.branches.forEach { branch ->
                        val isSelected = branch.id == selectedBranchId
                        Button(
                            onClick = { selectedBranchId = branch.id },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                                contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.primary
                            ),
                            border = BorderStroke(1.dp, AntiqueGold)
                        ) {
                            Text(branch.cityHe, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }

                // 3. Info Scroll Block for selected branch
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = activeBranch.nameHe,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeBranch.descriptionHe,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            lineHeight = 18.sp
                        )
                    }

                    item {
                        GoldDivider()
                    }

                    // Opening Hours
                    item {
                        BranchInfoBlock(
                            title = "שעות פתיחה ופעילות:",
                            icon = Icons.Filled.AccessTime,
                            content = activeBranch.hoursHe
                        )
                    }

                    // Contact
                    item {
                        BranchInfoBlock(
                            title = "טלפון ליצירת קשר:",
                            icon = Icons.Filled.Phone,
                            content = activeBranch.phone,
                            actionText = "חייג כעת",
                            onActionClick = {
                                Toast.makeText(context, "מחייג אל ${activeBranch.phone}...", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    // Parking
                    item {
                        BranchInfoBlock(
                            title = "הסדרי חניה:",
                            icon = Icons.Filled.LocalParking,
                            content = activeBranch.parkingHe
                        )
                    }

                    // Accessibility
                    item {
                        BranchInfoBlock(
                            title = "נגישות והתאמות:",
                            icon = Icons.Filled.Accessible,
                            content = activeBranch.accessibilityHe
                        )
                    }

                    // Quick Nav buttons
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DeliButton(
                                text = "ניווט לסניף (Waze)",
                                onClick = {
                                    Toast.makeText(context, "פותח ניווט Waze אל ${activeBranch.addressHe}...", Toast.LENGTH_SHORT).show()
                                },
                                icon = Icons.Filled.Navigation,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BranchInfoBlock(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AntiqueGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = content,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 17.sp,
                modifier = Modifier.padding(start = 28.dp)
            )
            
            if (actionText != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onActionClick,
                    modifier = Modifier.padding(start = 20.dp)
                ) {
                    Text(actionText, fontWeight = FontWeight.Bold, color = AntiqueGold, fontSize = 12.sp)
                }
            }
        }
    }
}
