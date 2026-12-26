package com.tidyhome.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.model.PageIndicatorStyle
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily

@Composable
fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    theme: LauncherTheme,
    modifier: Modifier = Modifier,
) {
    if (theme.pageLayout.indicatorStyle == PageIndicatorStyle.HIDDEN) return

    val activeColor = theme.colors.indicatorActiveHex.toComposeColor()
    val inactiveColor = theme.colors.indicatorInactiveHex.toComposeColor()

    Row(
        modifier = modifier.padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (theme.pageLayout.indicatorStyle) {
            PageIndicatorStyle.DOTS -> {
                repeat(pageCount.coerceAtLeast(1)) { index ->
                    val selected = index == currentPage
                    val color by animateColorAsState(if (selected) activeColor else inactiveColor, label = "dotColor")
                    val width by animateDpAsState(if (selected) 18.dp else 7.dp, label = "dotWidth")
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }
            PageIndicatorStyle.BAR -> {
                repeat(pageCount.coerceAtLeast(1)) { index ->
                    val selected = index == currentPage
                    val color by animateColorAsState(if (selected) activeColor else inactiveColor.copy(alpha = 0.45f), label = "barColor")
                    Box(
                        modifier = Modifier
                            .width(if (selected) 24.dp else 12.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(color),
                    )
                }
            }
            PageIndicatorStyle.NUMBERS -> {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(inactiveColor.copy(alpha = 0.25f))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "${currentPage + 1} / ${pageCount.coerceAtLeast(1)}",
                        color = activeColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = theme.typography.fontFamily.toComposeFontFamily(),
                    )
                }
            }
            PageIndicatorStyle.HIDDEN -> Unit
        }
    }
}
