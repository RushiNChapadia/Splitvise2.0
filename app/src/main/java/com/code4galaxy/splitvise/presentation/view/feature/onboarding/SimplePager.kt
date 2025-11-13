package com.code4galaxy.splitvise.presentation.view.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

@Composable
fun SimplePagerDemo(modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = {
        10
    })
    HorizontalPager(state = pagerState, modifier = modifier.fillMaxSize().background(Color.Red)) { page ->
        // Our page content
        Text(
            text = "Page: $page",
            fontSize = 50.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }

    VerticalPager (state = pagerState, modifier = modifier.fillMaxSize().background(Color.Red)) { page ->
        // Our page content
        Text(
            text = "Page: $page",
            fontSize = 50.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
private fun SimplePagerDemoPrev() {
    SimplePagerDemo()
}
