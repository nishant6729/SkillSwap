package com.example.skillswaps.Screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.skillswaps.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumScreen(navController: NavController) {
    var selectedPlan by remember { mutableStateOf(1) } // Default to Pro

    val plans = listOf(
        PremiumPlan(
            name = "Free",
            price = "₹0",
            period = "forever",
            features = listOf(
                "5 skill swaps per month",
                "Basic profile",
                "Community access",
                "Standard matching"
            ),
            accentColor = SkillSwapGray500,
            isPopular = false
        ),
        PremiumPlan(
            name = "Pro",
            price = "₹299",
            period = "/month",
            features = listOf(
                "Unlimited skill swaps",
                "AI-powered matching",
                "Priority in search results",
                "Advanced analytics",
                "Profile verification badge",
                "AI Assistant access"
            ),
            accentColor = SkillSwapGold,
            isPopular = true
        ),
        PremiumPlan(
            name = "Enterprise",
            price = "₹999",
            period = "/month",
            features = listOf(
                "Everything in Pro",
                "Team management",
                "Custom skill categories",
                "Dedicated support",
                "API access",
                "White-label options",
                "Bulk user onboarding"
            ),
            accentColor = SkillSwapTeal,
            isPopular = false
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Premium Plans",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(Dimens.PaddingScreen),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLg)
        ) {
            item {
                // Header
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Dimens.SpacingXl)
                ) {
                    Text("⚡", fontSize = 48.sp)
                    Spacer(Modifier.height(Dimens.SpacingSm))
                    Text(
                        "Unlock Your Full Potential",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(Dimens.SpacingSm))
                    Text(
                        "Choose the plan that fits your learning journey",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            items(plans.size) { index ->
                val plan = plans[index]
                val isSelected = selectedPlan == index
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.02f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "cardScale"
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(scale)
                        .animateContentSize()
                        .clickable { selectedPlan = index },
                    shape = RoundedCornerShape(Dimens.RadiusXl),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (isSelected) 8.dp else 2.dp
                    ),
                    border = if (isSelected) {
                        androidx.compose.foundation.BorderStroke(2.dp, plan.accentColor)
                    } else null,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimens.SpacingXl)
                    ) {
                        // Popular badge
                        if (plan.isPopular) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(SkillSwapGold, SkillSwapGoldLight)
                                        ),
                                        shape = RoundedCornerShape(Dimens.RadiusMd)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    "🔥 MOST POPULAR",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(Dimens.SpacingMd))
                        }

                        Text(
                            plan.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(Dimens.SpacingXs))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                plan.price,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = plan.accentColor
                            )
                            Text(
                                plan.period,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(Dimens.SpacingLg))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(Modifier.height(Dimens.SpacingLg))

                        plan.features.forEach { feature ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("✓", color = SkillSwapGreen, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(Dimens.SpacingSm))
                                Text(
                                    feature,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(Modifier.height(Dimens.SpacingXl))

                        Button(
                            onClick = { /* Coming soon */ },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(Dimens.ButtonHeight),
                            shape = RoundedCornerShape(Dimens.RadiusMd),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) plan.accentColor else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text(
                                if (plan.price == "₹0") "Current Plan" else "Upgrade Now",
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(Dimens.SpacingXl))
                Text(
                    "All plans include a 7-day free trial. Cancel anytime.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(Dimens.SpacingXxxl))
            }
        }
    }
}

private data class PremiumPlan(
    val name: String,
    val price: String,
    val period: String,
    val features: List<String>,
    val accentColor: Color,
    val isPopular: Boolean
)
