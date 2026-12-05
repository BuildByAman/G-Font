package app.gfont.andriod.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import app.gfont.andriod.R
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.theme.*

@Composable
fun DynamicIslandBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    sampleText: String,
    onSampleTextChange: (String) -> Unit,
    totalFontsCount: Int = 1946,
    modifier: Modifier = Modifier
) {
    val themeState = LocalThemeState.current
    val isDark = themeState.isDark.value
    var isExpanded by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf("search") }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .padding(top = 10.dp, bottom = 4.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 240.dp, max = 540.dp)
                .shadow(
                    elevation = if (isExpanded) 24.dp else 10.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = if (isDark) Color.Black else Color(0x30000000),
                    spotColor = if (isDark) Color(0x60FFFFFF) else Color(0x40000000)
                )
                .clip(RoundedCornerShape(32.dp))
                .background(if (isDark) Color(0xFF000000) else ShadcnWhite)
                .animateContentSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Header Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { isExpanded = !isExpanded },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = if (isDark) R.drawable.ic_gfont_white else R.drawable.ic_gfont_black),
                        contentDescription = "G Logo",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (searchQuery.isNotEmpty()) "Search: $searchQuery" else "G-Font • $totalFontsCount Families",
                        color = if (isDark) ShadcnWhite else ShadcnBlack,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // One-Tap White/Black Theme Switcher
                    IconButton(
                        onClick = { themeState.toggleTheme() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle White/Black Theme",
                            tint = if (isDark) ShadcnWhite else ShadcnBlack,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = { isExpanded = !isExpanded },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = if (isDark) ShadcnWhite.copy(alpha = 0.8f) else ShadcnBlack.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isDark) ShadcnZinc900 else ShadcnZinc100)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (activeTab == "search") (if (isDark) ShadcnWhite else ShadcnBlack) else Color.Transparent)
                            .clickable { activeTab = "search" }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = if (activeTab == "search") (if (isDark) ShadcnBlack else ShadcnWhite) else Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Find Font",
                                color = if (activeTab == "search") (if (isDark) ShadcnBlack else ShadcnWhite) else Color.Gray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (activeTab == "sample") (if (isDark) ShadcnWhite else ShadcnBlack) else Color.Transparent)
                            .clickable { activeTab = "sample" }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.TextFields,
                                contentDescription = null,
                                tint = if (activeTab == "sample") (if (isDark) ShadcnBlack else ShadcnWhite) else Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Live Text",
                                color = if (activeTab == "sample") (if (isDark) ShadcnBlack else ShadcnWhite) else Color.Gray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (activeTab == "search") {
                    TextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Search by name (e.g. Roboto, Outfit)...", color = ShadcnZinc500, fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = if (isDark) ShadcnZinc900 else ShadcnZinc50,
                            unfocusedContainerColor = if (isDark) ShadcnZinc900 else ShadcnZinc50,
                            focusedTextColor = if (isDark) ShadcnWhite else ShadcnBlack,
                            unfocusedTextColor = if (isDark) ShadcnWhite else ShadcnBlack,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
                } else {
                    TextField(
                        value = sampleText,
                        onValueChange = onSampleTextChange,
                        placeholder = { Text("Type custom sentence...", color = ShadcnZinc500, fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 2,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = if (isDark) ShadcnZinc900 else ShadcnZinc50,
                            unfocusedContainerColor = if (isDark) ShadcnZinc900 else ShadcnZinc50,
                            focusedTextColor = if (isDark) ShadcnWhite else ShadcnBlack,
                            unfocusedTextColor = if (isDark) ShadcnWhite else ShadcnBlack,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        }
    }
}
