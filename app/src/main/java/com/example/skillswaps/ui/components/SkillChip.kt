package com.example.skillswaps.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.skillswaps.ui.theme.Dimens

/**
 * Reusable skill chip used for displaying skill tags across the app.
 */
@Composable
fun SkillChip(
    text: String,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier,
    selectedBorderColor: Color = MaterialTheme.colorScheme.secondary,
    unselectedBorderColor: Color = MaterialTheme.colorScheme.outline
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
        color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) selectedBorderColor else unselectedBorderColor,
                shape = RoundedCornerShape(Dimens.RadiusLg)
            )
            .background(
                if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(Dimens.RadiusLg)
            )
            .padding(horizontal = Dimens.PaddingCard, vertical = Dimens.SpacingSm)
    )
}
