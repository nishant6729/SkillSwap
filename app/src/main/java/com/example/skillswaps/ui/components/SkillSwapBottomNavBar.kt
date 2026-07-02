package com.example.skillswaps.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.skillswaps.R
import com.example.skillswaps.ui.theme.Dimens
import com.example.skillswaps.ui.theme.SkillSwapGold
import com.example.skillswaps.ui.theme.SkillSwapGoldLight

/**
 * Single reusable bottom navigation bar used across all main screens.
 * Replaces 4+ duplicated implementations throughout the codebase.
 */
@Composable
fun SkillSwapBottomNavBar(
    currentRoute: String,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        BottomNavItem("home", R.drawable.home, "Home"),
        BottomNavItem("likedUser", R.drawable.star, "Liked"),
        BottomNavItem("SwapDonePage", R.drawable.swap, "Swaps"),
        BottomNavItem("requestPage", R.drawable.user, "Requests")
    )

    BottomAppBar(
        modifier = modifier.background(MaterialTheme.colorScheme.primary),
        containerColor = MaterialTheme.colorScheme.primary
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.BottomBarHeight)
                .background(MaterialTheme.colorScheme.primary),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEach { item ->
                val isSelected = currentRoute == item.route
                IconButton(
                    onClick = {
                        if (!isSelected) {
                            navController.navigate(item.route) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = if (isSelected) SkillSwapGoldLight else Color.Transparent
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dimens.RadiusMd))
                        .size(Dimens.BottomNavIconSize)
                ) {
                    Icon(
                        painter = painterResource(item.iconRes),
                        contentDescription = item.label,
                        tint = Color.White,
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }
        }
    }
}

private data class BottomNavItem(
    val route: String,
    val iconRes: Int,
    val label: String
)
