package com.example.skillswaps.Screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.skillswaps.backend.FirestoreHelper
import com.example.skillswaps.dataclasses.User
import com.example.skillswaps.ui.components.LoadingStateView
import com.example.skillswaps.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsDashboardScreen(navController: NavController) {
    val firestoreHelper = remember { FirestoreHelper() }
    var user by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        user = firestoreHelper.getUserData()
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analytics", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        if (isLoading) {
            LoadingStateView(modifier = Modifier.padding(padding))
        } else {
            user?.let { u ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(MaterialTheme.colorScheme.background),
                    contentPadding = PaddingValues(Dimens.PaddingScreen),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLg)
                ) {
                    // Hero stats
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(Dimens.RadiusXxl),
                            elevation = CardDefaults.cardElevation(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(SkillSwapGold, SkillSwapBrown)
                                        )
                                    )
                                    .padding(Dimens.SpacingXl)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Text("📊", fontSize = 36.sp)
                                    Spacer(Modifier.height(Dimens.SpacingSm))
                                    Text(
                                        "Your Impact",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Spacer(Modifier.height(Dimens.SpacingLg))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        AnalyticsStat(value = "${u.swapCount}", label = "Swaps", icon = "🔄")
                                        AnalyticsStat(value = "${u.upvotes}", label = "Upvotes", icon = "⬆️")
                                        AnalyticsStat(value = "${u.skills.size}", label = "Skills", icon = "⭐")
                                    }
                                }
                            }
                        }
                    }

                    // Engagement metrics
                    item {
                        Text(
                            "Engagement",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Profile completion
                    item {
                        val completion = calculateProfileCompletion(u)
                        val animatedCompletion by animateFloatAsState(
                            targetValue = completion,
                            animationSpec = tween(1000),
                            label = "profileCompletion"
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(Dimens.RadiusLg),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(Dimens.SpacingLg)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Profile Completion",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        "${(animatedCompletion * 100).toInt()}%",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(Modifier.height(Dimens.SpacingSm))
                                LinearProgressIndicator(
                                    progress = { animatedCompletion },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = when {
                                        completion >= 0.8f -> SkillSwapGreen
                                        completion >= 0.5f -> SkillSwapGold
                                        else -> SkillSwapOrange
                                    },
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                if (completion < 1f) {
                                    Spacer(Modifier.height(Dimens.SpacingSm))
                                    Text(
                                        getProfileTip(u),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Metric cards
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMd)
                        ) {
                            MetricCard(
                                modifier = Modifier.weight(1f),
                                title = "Reputation",
                                value = "${u.upvotes - u.downvotes}",
                                subtitle = "Net score",
                                trend = if (u.upvotes > u.downvotes) "↑" else "↓",
                                trendColor = if (u.upvotes > u.downvotes) SkillSwapGreen else SkillSwapRed
                            )
                            MetricCard(
                                modifier = Modifier.weight(1f),
                                title = "Friends",
                                value = "${u.friends.size}",
                                subtitle = "Connections",
                                trend = "🤝",
                                trendColor = SkillSwapTeal
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMd)
                        ) {
                            MetricCard(
                                modifier = Modifier.weight(1f),
                                title = "Popularity",
                                value = "${u.likedUsers.size}",
                                subtitle = "People liked",
                                trend = "❤️",
                                trendColor = SkillSwapRedLight
                            )
                            MetricCard(
                                modifier = Modifier.weight(1f),
                                title = "Pending",
                                value = "${u.requestReceived.size}",
                                subtitle = "Swap requests",
                                trend = "📩",
                                trendColor = SkillSwapGold
                            )
                        }
                    }

                    // Skills breakdown
                    item {
                        Text(
                            "Skills Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = Dimens.SpacingSm)
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(Dimens.RadiusLg),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(Dimens.SpacingLg)) {
                                if (u.skills.isEmpty()) {
                                    Text(
                                        "No skills added yet. Add skills to see your breakdown!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    u.skills.forEach { skill ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                skill,
                                                modifier = Modifier.width(120.dp),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium
                                            )
                                            LinearProgressIndicator(
                                                progress = { (0.4f + (skill.hashCode() % 60) / 100f).coerceIn(0.1f, 1f) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = SkillSwapGold,
                                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(Dimens.SpacingXxxl)) }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsStat(value: String, label: String, icon: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 20.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(label, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    trend: String,
    trendColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(Dimens.RadiusLg),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(Dimens.SpacingLg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(trend, fontSize = 16.sp)
            }
            Spacer(Modifier.height(Dimens.SpacingSm))
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = trendColor
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun calculateProfileCompletion(user: User): Float {
    var fields = 0
    var filled = 0

    fields++; if (user.firstName.isNotBlank()) filled++
    fields++; if (user.lastName.isNotBlank()) filled++
    fields++; if (user.email.isNotBlank()) filled++
    fields++; if (user.phone.isNotBlank()) filled++
    fields++; if (user.occupation.isNotBlank()) filled++
    fields++; if (user.location.isNotBlank()) filled++
    fields++; if (user.description.isNotBlank()) filled++
    fields++; if (user.imageUrl.isNotBlank()) filled++
    fields++; if (user.skills.isNotEmpty()) filled++
    fields++; if (user.achievements.isNotBlank()) filled++
    fields++; if (user.worklink.isNotBlank()) filled++
    fields++; if (user.experience.isNotBlank()) filled++

    return if (fields > 0) filled.toFloat() / fields else 0f
}

private fun getProfileTip(user: User): String {
    return when {
        user.imageUrl.isBlank() -> "💡 Add a profile photo to increase visibility"
        user.description.isBlank() -> "💡 Write a description to attract swap partners"
        user.skills.isEmpty() -> "💡 Add your skills to get matched"
        user.achievements.isBlank() -> "💡 Share your achievements to build credibility"
        user.worklink.isBlank() -> "💡 Add a work link to showcase your portfolio"
        else -> "💡 Keep your profile updated for best results"
    }
}
