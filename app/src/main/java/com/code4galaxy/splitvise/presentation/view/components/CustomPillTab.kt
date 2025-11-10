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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.code4galaxy.splitvise.presentation.view.theme.SelectedTabColor
import com.code4galaxy.splitvise.presentation.view.theme.UnselectedTabColor
import com.code4galaxy.splitvise.presentation.view.theme.UnselectedTextColor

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
            .clip(RoundedCornerShape(50.dp))
            .background(if (selected) SelectedTabColor else UnselectedTabColor)
            .padding(2.dp),
        selected = selected,
        onClick = onClick,
        text = {
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) Color.Black else UnselectedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Visible,  // Add this line
                softWrap = false  // Add this line to prevent wrapping
            )
        }
    )
}