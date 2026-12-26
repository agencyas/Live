package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MomentPost
import com.example.ui.UiState
import com.example.ui.components.GradientAvatar
import com.example.ui.components.LevelBadge
import com.example.ui.theme.AmethystSecondary
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DividerPlum
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoomThemeGradients
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MomentsScreen(
    momentsState: UiState<List<MomentPost>>,
    currentUserId: String,
    onCreateMomentClick: () -> Unit,
    onLikeMoment: (String) -> Unit,
    onDeleteMoment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "لحظات المجتمع",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "شارك يومياتك وأخبار حفلاتك القادمة",
                        style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary)
                    )
                }

                IconButton(
                    onClick = onCreateMomentClick,
                    modifier = Modifier.testTag("moments_header_add_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "نشر لحظة", tint = CoralPrimary, modifier = Modifier.size(28.dp))
                }
            }

            when (momentsState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CoralPrimary)
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(momentsState.message, color = TextSecondary)
                    }
                }
                is UiState.Success -> {
                    val posts = momentsState.data
                    if (posts.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = MidnightSurface,
                                shape = RoundedCornerShape(24.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, DividerPlum)
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = AmethystSecondary,
                                        modifier = Modifier.size(46.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("لا توجد لحظات بعد", style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        "كن أول من يشارك لحظة جميلة مع مجتمع نبض لايف!",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = onCreateMomentClick,
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                                    ) {
                                        Text("انشر أول لحظة")
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(posts, key = { it.id }) { post ->
                                MomentCard(
                                    post = post,
                                    isOwner = post.authorId == currentUserId,
                                    onLike = { onLikeMoment(post.id) },
                                    onDelete = { onDeleteMoment(post.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onCreateMomentClick,
            containerColor = CoralPrimary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 96.dp)
                .testTag("create_moment_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "مشاركة لحظة جديدة")
        }
    }
}

@Composable
private fun MomentCard(
    post: MomentPost,
    isOwner: Boolean,
    onLike: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = RoomThemeGradients[post.themeIndex.toInt().coerceIn(0, RoomThemeGradients.lastIndex)]
    val tagLabel = when (post.tag) {
        "LIVE" -> "بث مباشر"
        "PARTY" -> "حفلة صوتية"
        "PK" -> "تحدي PK"
        else -> "يومي"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(colors))
            .border(1.dp, DividerPlum.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GradientAvatar(name = post.authorName, size = 40.dp)
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(post.authorName, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                            LevelBadge(level = post.authorLevel)
                        }
                        Text(tagLabel, color = CoralPrimary, style = MaterialTheme.typography.labelSmall)
                    }
                }

                if (isOwner) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = TextSecondary)
                    }
                }
            }

            Text(
                text = post.caption,
                color = TextPrimary,
                style = MaterialTheme.typography.bodyLarge
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onLike)
                        .testTag("like_moment_${post.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = "إعجاب", tint = CoralPrimary, modifier = Modifier.size(16.dp))
                        Text("${post.likesCount}", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
