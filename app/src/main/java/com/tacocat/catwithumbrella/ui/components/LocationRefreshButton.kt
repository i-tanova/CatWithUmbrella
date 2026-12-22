package com.tacocat.catwithumbrella.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.tacocat.catwithumbrella.R
import com.tacocat.catwithumbrella.ui.theme.CatTheme
import com.tacocat.catwithumbrella.ui.theme.SecondaryTextColor

@Composable
fun LocationRefreshButton(
    contentDescription: String,
    isRefreshing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled && !isRefreshing,
        modifier = modifier.semantics {
            this.contentDescription = contentDescription
        },
    ) {
        if (isRefreshing) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = SecondaryTextColor,
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.ic_refresh),
                contentDescription = null,
                tint = SecondaryTextColor,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun LocationRefreshButtonPreview() {
    CatTheme { LocationRefreshButton("Refresh", isRefreshing = false, onClick = {}) }
}

@PreviewLightDark
@Composable
private fun RefreshingButtonPreview() {
    CatTheme { LocationRefreshButton("Refresh", isRefreshing = true, onClick = {}) }
}
