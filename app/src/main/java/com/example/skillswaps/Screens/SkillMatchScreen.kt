package com.example.skillswaps.Screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.skillswaps.backend.FirestoreHelper
import com.example.skillswaps.dataclasses.User
import com.example.skillswaps.ui.components.EmptyStateView
import com.example.skillswaps.ui.components.LoadingStateView
import com.example.skillswaps.ui.components.SkillChip
import com.example.skillswaps.ui.theme.*
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillMatchScreen(navController: NavController) {
    val firestoreHelper = remember { FirestoreHelper() }
    var currentUser by remember { mutableStateOf<User?>(null) }
    var matchedUsers by remember { mutableStateOf<List<Pair<User, Int>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val me = firestoreHelper.getUserData()
            currentUser = me
            if (me != null) {
                val result = firestoreHelper.getUsersPage(50L, null)
                val allUsers: List<User> = result.first
                val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                val mySkills: Set<String> = me.skills.map { it.lowercase() }.toHashSet()

                // Calculate match score based on complementary skills
                val scored = mutableListOf<Pair<User, Int>>()
                for (user in allUsers) {
                    if (user.uid == myUid) continue
                    val theirSkills: Set<String> = user.skills.map { it.lowercase() }.toHashSet()
                    val commonSkills = mySkills.intersect(theirSkills).size
                    val complementary = theirSkills.minus(mySkills).size
                    val score = (complementary * 15 + commonSkills * 5 + user.upvotes * 2)
                        .coerceAtMost(100)
                    scored.add(Pair(user, score))
                }
                matchedUsers = scored
                    .sortedByDescending { pair -> pair.second }
                    .take(20)
            }
        } catch (_: Exception) { }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Skill Matches", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        when {
            isLoading -> LoadingStateView(message = "Finding your best matches...", modifier = Modifier.padding(padding))
            matchedUsers.isEmpty() -> EmptyStateView(
                title = "No Matches Found",
                subtitle = "Add more skills to your profile to get better matches!",
                modifier = Modifier.padding(padding)
            )
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(MaterialTheme.colorScheme.background),
                    contentPadding = PaddingValues(Dimens.PaddingScreen),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpacingMd)
                ) {
                    item {
                        // Best match highlight
                        val bestMatch = matchedUsers.firstOrNull()
                        if (bestMatch != null) {
                            BestMatchCard(
                                user = bestMatch.first,
                                score = bestMatch.second,
                                navController = navController
                            )
                        }
                    }

                    item {
                        Text(
                            "All Matches",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = Dimens.SpacingSm)
                        )
                    }

                    items(matchedUsers.drop(1)) { (user, score) ->
                        MatchCard(user = user, score = score, navController = navController)
                    }

                    item { Spacer(Modifier.height(Dimens.SpacingXxxl)) }
                }
            }
        }
    }
}

@Composable
private fun BestMatchCard(user: User, score: Int, navController: NavController) {
    val animatedScore by animateFloatAsState(
        targetValue = score.toFloat(),
        animationSpec = tween(1200),
        label = "scoreAnim"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.RadiusXxl),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(SkillSwapGold, SkillSwapTeal)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.SpacingXl),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🏆 Best Match", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(Dimens.SpacingSm))
                Image(
                    painter = rememberAsyncImagePainter(user.imageUrl),
                    contentDescription = null,
                    modifier = Modifier.size(72.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.height(Dimens.SpacingSm))
                Text(
                    "${user.firstName} ${user.lastName}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(user.occupation, color = Color.White.copy(0.8f), fontSize = 13.sp)
                Spacer(Modifier.height(Dimens.SpacingMd))

                // Score circle
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { animatedScore / 100f },
                        modifier = Modifier.size(60.dp),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        strokeWidth = 5.dp
                    )
                    Text(
                        "${animatedScore.toInt()}%",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
                Spacer(Modifier.height(Dimens.SpacingMd))
                Button(
                    onClick = { navController.navigate("detailsPage/${user.uid}") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(Dimens.RadiusMd)
                ) {
                    Text("View Profile", color = SkillSwapBrown, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MatchCard(user: User, score: Int, navController: NavController) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.RadiusLg),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        onClick = { navController.navigate("detailsPage/${user.uid}") }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.SpacingLg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberAsyncImagePainter(user.imageUrl),
                contentDescription = null,
                modifier = Modifier.size(50.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(Dimens.SpacingMd))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${user.firstName} ${user.lastName}",
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    user.skills.take(3).joinToString(", "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // Match percentage
            Box(
                modifier = Modifier
                    .background(
                        when {
                            score >= 70 -> SkillSwapGreen.copy(alpha = 0.15f)
                            score >= 40 -> SkillSwapGold.copy(alpha = 0.15f)
                            else -> SkillSwapGray200
                        },
                        shape = RoundedCornerShape(Dimens.RadiusMd)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    "${score}%",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = when {
                        score >= 70 -> SkillSwapGreen
                        score >= 40 -> SkillSwapGold
                        else -> SkillSwapGray600
                    }
                )
            }
        }
    }
}
