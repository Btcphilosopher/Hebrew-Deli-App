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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DeliViewModel
import com.example.ui.Screen
import com.example.ui.components.DeliButton
import com.example.ui.components.GoldDivider
import com.example.ui.theme.*

@Composable
fun CustomerClubScreen(viewModel: DeliViewModel) {
    val cartItems by viewModel.cartItems.collectAsState()
    val points by viewModel.clubPoints.collectAsState()

    val rewards = listOf(
        Reward("סלט ביצים מתנה", "קבלו קערית סלט ביצים שמיר קלאסי מתנה", 50),
        Reward("בקבוק מיץ רימונים סחוט", "מיץ רימונים טבעי ומרענן סחוט במקום", 80),
        Reward("חלה מתוקה חינם", "חלה קלועה לשבת - מתוקה ועשירה", 100),
        Reward("מארז חמוצי הבית", "צנצנת מלפפונים חמוצים בכבישת חבית ושום", 120),
        Reward("פסטרמה פרוסה (200 גרם)", "חזה הודו מובחר בעישון עצים חם", 180),
        Reward("יין הר ברכה מרלו בוטיק", "בקבוק יין אדום יבש ואיכותי לשולחן החג", 400)
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                com.example.ui.components.DeliTopBar(
                    title = "מועדון בית המעדנייה",
                    onBackClick = { viewModel.navigateTo(Screen.Home) }
                )
            },
            bottomBar = {
                com.example.ui.components.DeliBottomNavigation(
                    currentScreen = Screen.CustomerClub,
                    onNavigate = { viewModel.navigateTo(it) },
                    cartItemCount = cartItems.sumOf { it.quantity }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Loyalty Card (Gold & Navy)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .shadow(8.dp, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(ClassicNavy, ClassicNavyDark)
                                )
                            )
                            .border(1.5.dp, AntiqueGold, RoundedCornerShape(16.dp))
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "בית המעדנייה",
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = AntiqueGold
                                    )
                                    Text(
                                        text = "חבר מועדון זהב VIP",
                                        fontSize = 11.sp,
                                        color = CreamWhite.copy(alpha = 0.7f)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(AntiqueGold.copy(alpha = 0.2f))
                                        .border(1.dp, AntiqueGold, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Stars,
                                        contentDescription = null,
                                        tint = AntiqueGold,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = "יתרת נקודות צבורה:",
                                        fontSize = 12.sp,
                                        color = CreamWhite.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "$points נקודות",
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp,
                                        color = AntiqueGold
                                    )
                                }
                                Text(
                                    text = "מס' מנוי: #889275",
                                    fontSize = 11.sp,
                                    color = CreamWhite.copy(alpha = 0.5f),
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                // Promo Tip
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = OliveGreen.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, OliveGreen.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Filled.Info, contentDescription = null, tint = OliveGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "על כל רכישה במעדנייה צוברים נקודות! כל 10 שקלים מקנים נקודת מועדון אחת למימוש בהזמנות הבאות.",
                                fontSize = 11.sp,
                                color = OliveGreenDark,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                item {
                    GoldDivider(modifier = Modifier.padding(vertical = 4.dp))
                }

                // 2. VIP Coupons & Promos Title
                item {
                    Text(
                        text = "מבצעים וקופונים זמינים",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Active Coupon Codes list
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CouponShowcaseCard(
                            code = "TRADITION10",
                            desc = "10% הנחה על כל תפריט המעדנייה - ללא הגבלת סכום מינימום קנייה.",
                            onClickCopy = { viewModel.applyCoupon("TRADITION10") }
                        )
                        CouponShowcaseCard(
                            code = "WELCOME20",
                            desc = "20 ש''ח מתנה להזמנתכם הראשונה באפליקציה (בקנייה מעל 100 ש''ח).",
                            onClickCopy = { viewModel.applyCoupon("WELCOME20") }
                        )
                    }
                }

                item {
                    GoldDivider(modifier = Modifier.padding(vertical = 4.dp))
                }

                // 3. Rewards Catalogue Title
                item {
                    Text(
                        text = "קטלוג מתנות והטבות",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // List of rewards
                items(rewards) { reward ->
                    RewardListItem(reward = reward, userPoints = points) {
                        if (points >= reward.cost) {
                            viewModel.addPoints(-reward.cost)
                            viewModel.addNotification(
                                "הטבה מומשה בהצלחה!",
                                "מימשת את ההטבה '${reward.name}' עבור ${reward.cost} נקודות. קוד ההטבה נשמר באזור האישי שלך."
                            )
                        }
                    }
                }
            }
        }
    }
}

data class Reward(
    val name: String,
    val desc: String,
    val cost: Int
)

@Composable
fun RewardListItem(
    reward: Reward,
    userPoints: Int,
    onRedeem: () -> Unit
) {
    val canRedeem = userPoints >= reward.cost
    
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reward.name,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = reward.desc,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.Stars, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${reward.cost} נקודות מועדון",
                        fontSize = 11.sp,
                        color = AntiqueGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onRedeem,
                enabled = canRedeem,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (canRedeem) OliveGreen else SoftCream,
                    disabledContainerColor = LightGray
                ),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, if (canRedeem) OliveGreen else Color.Gray.copy(alpha = 0.5f))
            ) {
                Text(
                    text = if (canRedeem) "ממש הטבה" else "אין נקודות",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (canRedeem) Color.White else Color.Gray
                )
            }
        }
    }
}

@Composable
fun CouponShowcaseCard(
    code: String,
    desc: String,
    onClickCopy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, AntiqueGold),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCream)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.ConfirmationNumber, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = code,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = ClassicNavy
                    )
                }
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 4.dp),
                    lineHeight = 15.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onClickCopy,
                colors = ButtonDefaults.buttonColors(containerColor = ClassicNavy),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("הפעל קופון", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
