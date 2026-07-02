package com.example.skillswaps.Screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.skillswaps.backend.FirestoreHelper
import com.example.skillswaps.dataclasses.User
import com.example.skillswaps.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeTableScreen(navController: NavController) {
    val firestoreHelper = remember { FirestoreHelper() }
    val scope = rememberCoroutineScope()
    var user by remember { mutableStateOf<User?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val timeSlots = listOf("Morning\n9-12", "Afternoon\n12-5", "Evening\n5-9")
    val selectedSlots = remember { mutableStateListOf<String>() }

    LaunchedEffect(Unit) {
        user = firestoreHelper.getUserData()
        user?.availability?.forEach { slot ->
            if (slot !in selectedSlots) selectedSlots.add(slot)
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("My Schedule", fontWeight = FontWeight.Bold, color = Color.White)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(Dimens.PaddingScreen)
            ) {
                item {
                    Text(
                        "📅 Weekly Availability",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(vertical = Dimens.SpacingLg)
                    )
                    Text(
                        "Tap on time slots to mark your availability for skill swap sessions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = Dimens.SpacingLg)
                    )
                }

                // Calendar grid
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(Dimens.RadiusXl),
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(Dimens.SpacingMd)) {
                            // Header row
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Box(modifier = Modifier.weight(1f))
                                daysOfWeek.forEach { day ->
                                    Text(
                                        day,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(Modifier.height(Dimens.SpacingSm))

                            timeSlots.forEach { timeSlot ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        timeSlot,
                                        modifier = Modifier.weight(1f),
                                        fontSize = 10.sp,
                                        lineHeight = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    daysOfWeek.forEach { day ->
                                        val slotKey = "$day-${timeSlot.replace("\n", " ")}"
                                        val isActive = slotKey in selectedSlots

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .padding(2.dp)
                                                .clip(RoundedCornerShape(Dimens.RadiusSm))
                                                .background(
                                                    if (isActive) SkillSwapGreen.copy(alpha = 0.8f)
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                                )
                                                .clickable {
                                                    if (isActive) selectedSlots.remove(slotKey)
                                                    else selectedSlots.add(slotKey)
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isActive) {
                                                Text("✓", fontSize = 12.sp, color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(Dimens.SpacingXl)) }

                // Quick availability
                item {
                    Text(
                        "Quick Set Availability",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = Dimens.SpacingSm)
                    )
                }
                val quickSlots = listOf("Morning", "Afternoon", "Evening", "Weekend")
                items(quickSlots) { slot ->
                    val isChosen = slot in selectedSlots
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                if (isChosen) selectedSlots.remove(slot)
                                else selectedSlots.add(slot)
                            },
                        shape = RoundedCornerShape(Dimens.RadiusLg),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isChosen) SkillSwapGreen.copy(alpha = 0.15f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = if (isChosen) {
                            androidx.compose.foundation.BorderStroke(2.dp, SkillSwapGreen)
                        } else {
                            androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Dimens.SpacingLg),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                slot,
                                fontWeight = FontWeight.Medium,
                                color = if (isChosen) SkillSwapGreen else MaterialTheme.colorScheme.onSurface
                            )
                            if (isChosen) {
                                Text("✓ Available", color = SkillSwapGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Save button
                item {
                    Spacer(Modifier.height(Dimens.SpacingXl))
                    Button(
                        onClick = {
                            scope.launch {
                                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
                                firestoreHelper.updateField(
                                    collection = "data",
                                    docId = uid,
                                    field = "availability",
                                    value = selectedSlots.toList()
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimens.ButtonHeight),
                        shape = RoundedCornerShape(Dimens.RadiusMd),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Save Schedule", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(Modifier.height(Dimens.SpacingXxxl))
                }
            }
        }
    }
}
