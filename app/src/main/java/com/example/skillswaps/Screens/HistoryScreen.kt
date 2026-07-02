package com.example.skillswaps.Screens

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
import com.example.skillswaps.ui.theme.*
import com.example.skillswaps.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavController) {
    val firestoreHelper = remember { FirestoreHelper() }
    var swapUsers by remember { mutableStateOf<List<User>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val ids = firestoreHelper.getSwapDoneList()
            val users = firestoreHelper.getUsersFromIds(ids)
            swapUsers = users
        } catch (_: Exception) { }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Swap History", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        when {
            isLoading -> LoadingStateView(modifier = Modifier.padding(padding))
            swapUsers.isEmpty() -> EmptyStateView(
                title = "No Swap History",
                subtitle = "Your completed skill swaps will appear here",
                iconRes = R.drawable.swap,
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
                        // Summary card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(Dimens.RadiusXl),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(Dimens.SpacingXl),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                HistoryStat(value = "${swapUsers.size}", label = "Total Swaps")
                                HistoryStat(value = "${swapUsers.distinctBy { it.uid }.size}", label = "Partners")
                                HistoryStat(value = "${swapUsers.flatMap { it.skills }.distinct().size}", label = "Skills Learned")
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(Dimens.SpacingSm))
                        Text(
                            "Timeline",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(swapUsers) { user ->
                        HistoryCard(user = user, onClick = {
                            navController.navigate("ChatPage/${user.uid}")
                        })
                    }

                    item { Spacer(Modifier.height(Dimens.SpacingXxxl)) }
                }
            }
        }
    }
}

@Composable
private fun HistoryStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun HistoryCard(user: User, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.RadiusLg),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.SpacingLg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Timeline dot
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(SkillSwapGreen)
            )
            Spacer(Modifier.width(Dimens.SpacingMd))

            // Avatar
            Image(
                painter = rememberAsyncImagePainter(user.imageUrl),
                contentDescription = null,
                modifier = Modifier
                    .size(Dimens.AvatarSizeSm)
                    .clip(CircleShape),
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

            TextButton(onClick = onClick) {
                Text("Chat", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}
