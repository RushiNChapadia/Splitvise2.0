package com.code4galaxy.splitvise.presentation.view.feature.about

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.code4galaxy.splitvise.R
import androidx.compose.ui.draw.clip

@Composable
fun ContactSupportSheet(onDismiss: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        Text(
            "Contact Support",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        SupportOption(
            icon = painterResource(id = R.drawable.outline_contact_support_24),
            title = "Email Us",
            subtitle = "support@splitbuddy.com"
        )

        SupportOption(
            icon = painterResource(id = R.drawable.outline_privacy_tip_24),
            title = "Chat with Us",
            subtitle = "Get instant help from our team"
        )

        SupportOption(
            icon = painterResource(id = R.drawable.outline_star_24),
            title = "Call Us",
            subtitle = "+1 (555) 123-4567"
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Close", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SupportOption(icon: Painter, title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFE8F5E9))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Icon(
            painter = icon,
            contentDescription = title,
            tint = Color(0xFF00E676),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.size(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(subtitle, color = Color.Gray, fontSize = 13.sp)
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
}


