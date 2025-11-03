package com.code4galaxy.splitvise.presentation.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomPillTab(
    selected: Boolean,
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier
) {
    Tab(
        modifier = modifier
            .clip(RoundedCornerShape(TabTheme.cornerRadius))
            .background(if (selected) TabTheme.selectedColor else Color.Transparent)
            .padding(2.dp),
        selected = selected,
        onClick = onClick,
        text = {
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) TabTheme.textColor else TabTheme.unselectedTextColor
            )
        }
    )
}


object TabTheme {
    val backgroundColor = Color(0xFFE8E8E8)
    val selectedColor = Color.White
    val textColor = Color(0xFF007AFF)
    val unselectedTextColor = Color.Gray
    val cornerRadius = 50.dp
    val tabHeight = 40.dp
}