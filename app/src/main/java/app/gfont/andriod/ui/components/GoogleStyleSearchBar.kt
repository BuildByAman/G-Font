package app.gfont.andriod.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.theme.LocalThemeState

/**
 * Google Fonts M3 Pill Search Bar with an adjacent circular Tune (filter) button.
 * Matches user reference screenshot with polished Light & Dark themes.
 */
@Composable
fun GoogleStyleSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Search fonts...",
    modifier: Modifier = Modifier,
    activeFiltersCount: Int = 0,
    onFilterClick: (() -> Unit)? = null
) {
    val isDark = LocalThemeState.current.isDark.value
    val focusManager = LocalFocusManager.current

    val searchBg = if (isDark) Color(0xFF1E1E24) else Color(0xFFF1F3F4)
    val textPrimary = if (isDark) Color(0xFFF0F0F5) else Color(0xFF202124)
    val textPlaceholder = if (isDark) Color(0xFF8E8E93) else Color(0xFF5F6368)
    val iconColor = if (isDark) Color(0xFFA1A1AA) else Color(0xFF5F6368)
    val activeBadgeColor = Color(0xFF3B82F6)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── Main Search Pill ──────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(searchBg)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = textPlaceholder,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = TextStyle(
                        color = textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    cursorBrush = SolidColor(if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
                )
            }

            if (query.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear",
                        tint = iconColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // ── Separate Circular Filter Button (from user screenshot) ───────────
        if (onFilterClick != null) {
            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if (activeFiltersCount > 0) (if (isDark) Color(0xFF2E323B) else Color(0xFFE2E8F0)) else searchBg)
                    .clickable {
                        focusManager.clearFocus()
                        onFilterClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Filters",
                    tint = if (activeFiltersCount > 0) activeBadgeColor else iconColor,
                    modifier = Modifier.size(20.dp)
                )

                if (activeFiltersCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 9.dp, end = 9.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(activeBadgeColor)
                    )
                }
            }
        }
    }
}
