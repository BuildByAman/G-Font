package app.gfont.andriod.ui.screens.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gfont.andriod.core.theme.ShadcnTheme
import app.gfont.andriod.domain.model.FontItem
import app.gfont.andriod.ui.components.LiquidGlassCard

@Composable
fun FavoritesScreen(
    favoriteFonts: List<FontItem>,
    onFontClick: (FontItem) -> Unit,
    onFavoriteToggle: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Scaffold(
        containerColor = ShadcnTheme.colors.background,
        topBar = {
            Column(modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp)) {
                Text(
                    "Saved Favorites",
                    color = ShadcnTheme.colors.foreground,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Offline accessible • ${favoriteFonts.size} saved fonts",
                    color = ShadcnTheme.colors.mutedForeground,
                    fontSize = 12.sp
                )
            }
        }
    ) { padding ->
        if (favoriteFonts.isEmpty()) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Rounded.FavoriteBorder,
                        contentDescription = null,
                        tint = ShadcnTheme.colors.mutedForeground,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        "No favorites saved yet",
                        color = ShadcnTheme.colors.foreground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Tap the heart icon on any font to save it offline",
                        color = ShadcnTheme.colors.mutedForeground,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 160.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favoriteFonts, key = { it.id }) { font ->
                    LiquidGlassCard(onClick = { onFontClick(font) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    font.family,
                                    color = ShadcnTheme.colors.foreground,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "${font.category.displayName} • ${font.variants.size} styles",
                                    color = ShadcnTheme.colors.mutedForeground,
                                    fontSize = 12.sp
                                )
                            }
                            IconButton(onClick = { onFavoriteToggle?.invoke(font.id) }) {
                                Icon(
                                    Icons.Rounded.Favorite,
                                    contentDescription = "Remove Favorite",
                                    tint = Color.Red
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
