package com.mechat.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MessagePageBackground = Color(0xFFF2F3F5)
private val MessageTopYellowBlendBrush = Brush.horizontalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xFFC5F7DB),
        0.48f to Color(0xFFF3F8F6),
        1.0f to Color(0xFFE7CCFF)
    )
)
private val MessageTopYellowBlendBrushFade = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color.Transparent,
        0.45f to MessagePageBackground.copy(alpha = 0.28f),
        0.78f to MessagePageBackground.copy(alpha = 0.78f),
        1.0f to MessagePageBackground
    )
)

private data class OfficialConversation(
    val name: String,
    val preview: String,
    val isTeam: Boolean
)

@Composable
fun MessagePage(
    onSearchClick: (() -> Unit)? = null
) {
    var selectedConversation by remember { mutableStateOf<OfficialConversation?>(null) }
    var showSearch by remember { mutableStateOf(false) }

    val conversations = remember {
        listOf(
            OfficialConversation("MeChat Team", "Welcome to MeChat!", true)
        )
    }

    if (showSearch) {
        SearchPage(onBack = { showSearch = false })
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MessagePageBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(MessageTopYellowBlendBrush)
                .background(MessageTopYellowBlendBrushFade)
                .statusBarsPadding()
                .height(60.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            if (selectedConversation == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 12.dp)
                ) {
                    Text(
                        text = "Message",
                        modifier = Modifier.align(Alignment.Center),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF202124)
                    )
                    MessageSearchOutlineIconButton(
                        onClick = {
                            if (onSearchClick != null) {
                                onSearchClick()
                            } else {
                                showSearch = true
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 14.dp)
                    )
                }

                conversations.forEachIndexed { index, conversation ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedConversation = conversation }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(54.dp),
                            shape = CircleShape,
                            color = Color.White,
                            shadowElevation = 1.dp
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.mechat_launcher),
                                contentDescription = "MeChat logo",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = conversation.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF202124),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.size(4.dp))
                            Text(
                                text = conversation.preview,
                                fontSize = 13.sp,
                                color = Color(0xFF888888),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (index != conversations.lastIndex) {
                        Divider(
                            modifier = Modifier.padding(start = 82.dp),
                            color = Color(0xFFECECEF),
                            thickness = 0.7.dp
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.clickable { selectedConversation = null },
                        tint = Color(0xFF202124)
                    )
                    Text(
                        text = selectedConversation!!.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF202124)
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageSearchOutlineIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val w = this.size.width
            val h = this.size.height
            val iconColor = Color(0xFF1F1F1F)
            val stroke = w * 0.095f

            drawCircle(
                color = iconColor,
                radius = w * 0.30f,
                center = Offset(w * 0.44f, h * 0.44f),
                style = Stroke(width = stroke)
            )
            drawLine(
                color = iconColor,
                start = Offset(w * 0.66f, h * 0.66f),
                end = Offset(w * 0.87f, h * 0.87f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}
