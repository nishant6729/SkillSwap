package com.example.skillswaps.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.skillswaps.backend.FirestoreHelper
import com.example.skillswaps.dataclasses.User
import com.example.skillswaps.ui.components.LoadingStateView
import com.example.skillswaps.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalCoachingScreen(navController: NavController) {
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
                title = { Text("Personal Coaching", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        if (isLoading) {
            LoadingStateView(modifier = Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(Dimens.PaddingScreen),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLg)
            ) {
                // Header
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Dimens.SpacingLg),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎯", fontSize = 48.sp)
                        Spacer(Modifier.height(Dimens.SpacingSm))
                        Text(
                            "Your Growth Path",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(Dimens.SpacingXs))
                        Text(
                            "AI-powered insights to accelerate your learning journey",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Coaching cards
                val coachingItems = listOf(
                    CoachingCard(
                        emoji = "📊",
                        title = "Skill Gap Analysis",
                        description = "Discover which skills are trending and how to position yourself for the best swaps.",
                        actionText = "Analyze My Skills",
                        route = "aiAssistant"
                    ),
                    CoachingCard(
                        emoji = "🎓",
                        title = "Learning Paths",
                        description = "Get personalized learning roadmaps based on your current skills and goals.",
                        actionText = "Get Recommendations",
                        route = "aiAssistant"
                    ),
                    CoachingCard(
                        emoji = "✍️",
                        title = "Profile Optimizer",
                        description = "Let AI craft a compelling profile description that attracts more swap partners.",
                        actionText = "Optimize Profile",
                        route = "aiAssistant"
                    ),
                    CoachingCard(
                        emoji = "🤝",
                        title = "Swap Strategy",
                        description = "Learn the best practices for successful skill exchanges and building lasting connections.",
                        actionText = "Get Tips",
                        route = "aiAssistant"
                    ),
                    CoachingCard(
                        emoji = "📈",
                        title = "Progress Tracker",
                        description = "Track your growth over time and celebrate your milestones.",
                        actionText = "View Progress",
                        route = "History"
                    )
                )

                items(coachingItems) { card ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Dimens.RadiusXl),
                        elevation = CardDefaults.cardElevation(3.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Dimens.SpacingXl)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(card.emoji, fontSize = 32.sp)
                                Spacer(Modifier.width(Dimens.SpacingMd))
                                Text(
                                    card.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(Dimens.SpacingMd))
                            Text(
                                card.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 22.sp
                            )
                            Spacer(Modifier.height(Dimens.SpacingLg))
                            Button(
                                onClick = { navController.navigate(card.route) },
                                shape = RoundedCornerShape(Dimens.RadiusMd),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    card.actionText,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Quick tip
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Dimens.RadiusXl),
                        colors = CardDefaults.cardColors(
                            containerColor = SkillSwapTeal.copy(alpha = 0.1f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Dimens.SpacingXl)
                        ) {
                            Text(
                                "💡 Quick Tip",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = SkillSwapTeal
                            )
                            Spacer(Modifier.height(Dimens.SpacingSm))
                            Text(
                                "Users with detailed profiles and diverse skills get 3x more swap requests. Make sure your profile is complete!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(Dimens.SpacingXxxl))
                }
            }
        }
    }
}

private data class CoachingCard(
    val emoji: String,
    val title: String,
    val description: String,
    val actionText: String,
    val route: String
)
