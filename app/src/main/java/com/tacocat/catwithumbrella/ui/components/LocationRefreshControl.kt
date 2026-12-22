package com.tacocat.catwithumbrella.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.tacocat.catwithumbrella.R
import com.tacocat.catwithumbrella.ui.theme.CatTheme
import com.tacocat.catwithumbrella.ui.theme.SecondaryTextColor

@Composable
fun LocationRefreshControl(
    label: String,
    isRefreshing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val refreshDescription = stringResource(R.string.refresh_location, label)
    Row(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, color = SecondaryTextColor)
        Spacer(modifier = Modifier.width(6.dp))
        LocationRefreshButton(
            contentDescription = refreshDescription,
            isRefreshing = isRefreshing,
            enabled = enabled,
            onClick = onClick,
        )
    }
}

@PreviewLightDark
@Composable
private fun LocationRefreshControlPreview() {
    CatTheme { LocationRefreshControl("Amsterdam", isRefreshing = false, onClick = {}) }
}

@PreviewLightDark
@Composable
private fun RefreshingControlPreview() {
    CatTheme { LocationRefreshControl("Amsterdam", isRefreshing = true, onClick = {}) }
}
