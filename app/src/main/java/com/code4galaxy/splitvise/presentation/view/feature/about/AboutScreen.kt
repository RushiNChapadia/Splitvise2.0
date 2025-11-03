package com.code4galaxy.splitvise.presentation.view.feature.about

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.code4galaxy.splitvise.R

@Composable
fun AboutScreen(){
    ConstraintLayout(modifier = Modifier.fillMaxSize().padding(24.dp,10.dp)) {
        val (backButtonIconId, aboutTitleId, splitBuddyTitleId, versionTextId, logoId, descriptionTextId, spacerId1, spacerId2, copyRightId, privacyId, termsId, contactSupportId, ratingId) = createRefs()

        // Back Button Icon
        Icon(
            painter = painterResource(id = R.drawable.baseline_arrow_back_24),
            contentDescription = "Close Icon",
            tint = Color.Black,
            modifier = Modifier
                .size(28.dp)
                .constrainAs(backButtonIconId) {
                    top.linkTo(parent.top, margin = 20.dp)
                    start.linkTo(parent.start)
                }
        )

        // Add New Expense Title
        Text(
            "About & Help",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .constrainAs(aboutTitleId) {
                    top.linkTo(parent.top, margin = 20.dp)
                    start.linkTo(backButtonIconId.end, margin = -35.dp)
                    end.linkTo(parent.end)
                },
        )

        Spacer(modifier = Modifier.heightIn(54.dp).constrainAs(spacerId1){
            top.linkTo(aboutTitleId.bottom)
        })

        // App Logo
        Icon(
            painter = painterResource(id = R.drawable.ic_logo),
            contentDescription = "SplitBuddy Icon",
            tint = Color(0xFF00E676),
            modifier = Modifier
                .size(120.dp,120.dp)
                .constrainAs(logoId) {
                    top.linkTo(spacerId1.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end, margin = 20.dp)
                }.clip(RoundedCornerShape(10.dp)).background(
                    color = Color(0xFF00E676).copy(alpha = 0.1f),
                    shape = RoundedCornerShape(50)
        )
            .padding(16.dp)
        )

        Spacer(modifier = Modifier.heightIn(36.dp).constrainAs(spacerId2){
            top.linkTo(logoId.bottom)
        })

        // SplitBuddy Title
        Text(
            "SplitBuddy",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .constrainAs(splitBuddyTitleId) {
                    top.linkTo(spacerId2.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },
            letterSpacing = 1.sp
        )

        // Version Text
        Text(
            "Version 1.0.2",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xC900E676),
            modifier = Modifier
                .constrainAs(versionTextId) {
                    top.linkTo(splitBuddyTitleId.bottom, margin = 5.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },
        )


        // Description Text
        Text(
            "Making it easy to share expenses with \nfriends and family, So you can focus on the \nnmoments that matter.",
            fontSize = 14.sp,
            fontWeight = FontWeight.W300,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .constrainAs(descriptionTextId) {
                    top.linkTo(versionTextId.bottom, margin = 15.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }.clip(RoundedCornerShape(20.dp)).background(Color.White).padding(22.dp),
            )

        // CopyRight SplitBuddy Text
        Text(
            "© 2024 SplitBuddy",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .constrainAs(copyRightId) {
                    bottom.linkTo(parent.bottom, margin = 10.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },
            letterSpacing = 1.sp
        )

        // Terms & Conditions
        AboutItem(
            painterResource(R.drawable.outline_privacy_tip_24),
            title = "Privacy Policy",
            onClick = { /*Action*/ },
            modifier = Modifier.constrainAs(privacyId) {
                top.linkTo(descriptionTextId.bottom, margin = 30.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        AboutItem(
            painterResource(R.drawable.outline_contract_24),
            title = "Terms of Service",
            onClick = { /*Action*/ },
            modifier = Modifier.constrainAs(termsId) {
                top.linkTo(privacyId.bottom, margin = 8.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        // Contact Support Item
        AboutItem(
            painterResource(R.drawable.outline_contact_support_24),
            title = "Contact Support",
            onClick = { /*Action*/ },
            modifier = Modifier.constrainAs(contactSupportId) {
                top.linkTo(termsId.bottom, margin = 8.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        // Rate Split Buddy
        AboutItem(
            painterResource(R.drawable.outline_star_24),
            title = "Rate SplitBuddy",
            onClick = { /*Action*/ },
            modifier = Modifier.constrainAs(ratingId) {
                top.linkTo(contactSupportId.bottom, margin = 8.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )
    }
}

@Composable
fun AboutItem(
    iconPainter: Painter,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier
){
    ConstraintLayout(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        val (iconBg, itemIcon, itemText, chevron) = createRefs()

        // Icon Background
        Spacer(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF00E676).copy(alpha = 0.1f))
                .constrainAs(iconBg) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                }
        )

        // Circle background
        Spacer(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFF00E676).copy(alpha = 0.1f))
                .constrainAs(iconBg) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                }
        )

        // Icon on top of circular bg
        Icon(
            iconPainter,
            contentDescription = title,
            tint = Color(0xFF00E676),
            modifier = Modifier
                .size(22.dp)
                .constrainAs(itemIcon) {
                    top.linkTo(iconBg.top)
                    bottom.linkTo(iconBg.bottom)
                    start.linkTo(iconBg.start)
                    end.linkTo(iconBg.end)
                }
        )

        // Title Text
        Text(
            text = title,
            fontSize = 16.sp,
            color = Color.Black,
            modifier = Modifier.constrainAs(itemText) {
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
                start.linkTo(iconBg.end, margin = 16.dp)
                end.linkTo(chevron.start, margin = 16.dp)
                width = Dimension.fillToConstraints
            },
        )

        // Chevron Icon
        Icon(
            Icons.Default.ChevronRight,
            contentDescription = "Navigate",
            tint = Color.Gray,
            modifier = Modifier
                .size(20.dp)
                .constrainAs(chevron) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    end.linkTo(parent.end)
                }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AboutScreenPrev() {
    AboutScreen()
}