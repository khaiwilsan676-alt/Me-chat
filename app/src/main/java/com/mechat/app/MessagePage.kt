package com.mechat.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val MsgPageBackgroundColor = Color(0xFFF2F3F5)
private val MsgTopYellowGreyBlendBrush = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xFFFFDE59),
        0.45f to Color(0xFFFFEB99),
        0.78f to Color(0xFFF7F2DC),
        1.0f to MsgPageBackgroundColor
    )
)

private val MsgYellowAccent = Color(0xFFFFD84D)
private val MsgYellowBorder = Color(0xFFF0B400)
private val MsgDarkText = Color(0xFF181613)
private val MsgSubText = Color(0xFF7A7F88)

private data class OfficialNoticeItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val time: String,
    val unreadCount: Int,
    val iconType: String,
    val bgColors: List<Color>
)

private data class ChatThreadItem(
    val id: String,
    val name: String,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int,
    val isOnline: Boolean,
    val badgeText: String? = null,
    val badgeColor: Color = Color(0xFFF3B83A),
    val avatarUrl: String? = null,
    val avatarColors: List<Color>
)

private data class DirectChatBubble(
    val text: String,
    val time: String,
    val isMe: Boolean
)

@Composable
fun MessagePage() {
    var selectedFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Unread, 2 = Official
    var openedChatId by remember { mutableStateOf<String?>(null) }

    val officialNotices = remember {
        mutableStateListOf(
            OfficialNoticeItem(
                id = "sys_1",
                title = "System Notification",
                subtitle = "Welcome to MeChat! Daily check-in rewards are ready.",
                time = "11:20",
                unreadCount = 2,
                iconType = "bell",
                bgColors = listOf(Color(0xFFFFD84D), Color(0xFFF5A623))
            ),
            OfficialNoticeItem(
                id = "sys_2",
                title = "Activity Center",
                subtitle = "Rich & Charm Weekly Ranking event is live now!",
                time = "09:45",
                unreadCount = 1,
                iconType = "star",
                bgColors = listOf(Color(0xFF56CCF2), Color(0xFF2F80ED))
            ),
            OfficialNoticeItem(
                id = "sys_3",
                title = "MeChat Official",
                subtitle = "Your account security check passed.",
                time = "Yesterday",
                unreadCount = 0,
                iconType = "shield",
                bgColors = listOf(Color(0xFF6BA68A), Color(0xFF2E8B57))
            )
        )
    }

    val chatThreads = remember {
        mutableStateListOf(
            ChatThreadItem(
                id = "chat_1",
                name = "up78khan",
                lastMessage = "Bhai room me aaja jaldi, game start ho raha hai!",
                time = "23:18",
                unreadCount = 3,
                isOnline = true,
                badgeText = "VIP 5",
                badgeColor = Color(0xFFF3B83A),
                avatarColors = listOf(Color(0xFF3E4C59), Color(0xFF1F2933))
            ),
            ChatThreadItem(
                id = "chat_2",
                name = "shreya_Official",
                lastMessage = "Thanks for the gift in the room!",
                time = "22:50",
                unreadCount = 1,
                isOnline = true,
                badgeText = "Charm",
                badgeColor = Color(0xFFEC6EAD),
                avatarColors = listOf(Color(0xFF6A3E52), Color(0xFF2E1A24))
            ),
            ChatThreadItem(
                id = "chat_3",
                name = "SHIVA AGENCY",
                lastMessage = "Agency recharge bonus updated for today.",
                time = "21:15",
                unreadCount = 0,
                isOnline = true,
                badgeText = "Agency",
                badgeColor = Color(0xFF6BA68A),
                avatarColors = listOf(Color(0xFF2B1B17), Color(0xFF8B5E1A))
            ),
            ChatThreadItem(
                id = "chat_4",
                name = "DARK KNIGHT",
                lastMessage = "Kal raat ko party room open karenge.",
                time = "19:40",
                unreadCount = 0,
                isOnline = false,
                badgeText = "Lv.28",
                badgeColor = Color(0xFF5B8DEF),
                avatarColors = listOf(Color(0xFF232526), Color(0xFF414345))
            ),
            ChatThreadItem(
                id = "chat_5",
                name = "Anmol_777",
                lastMessage = "Sent you a lucky packet, check kar!",
                time = "Yesterday",
                unreadCount = 2,
                isOnline = false,
                badgeText = null,
                avatarColors = listOf(Color(0xFF2B4C7E), Color(0xFF162447))
            )
        )
    }

    val activeChat = chatThreads.find { it.id == openedChatId }
    if (activeChat != null) {
        DirectChatDetailScreen(
            thread = activeChat,
            onBack = { openedChatId = null },
            onSendMessage = { newMsg ->
                val idx = chatThreads.indexOfFirst { it.id == activeChat.id }
                if (idx != -1) {
                    chatThreads[idx] = chatThreads[idx].copy(
                        lastMessage = newMsg,
                        time = "Now",
                        unreadCount = 0
                    )
                }
            }
        )
        return
    }

    val totalUnread = officialNotices.sumOf { it.unreadCount } + chatThreads.sumOf { it.unreadCount }
    val filteredNotices = when (selectedFilter) {
        1 -> officialNotices.filter { it.unreadCount > 0 }
        2 -> officialNotices.toList()
        else -> officialNotices.toList()
    }
    val filteredChats = when (selectedFilter) {
        1 -> chatThreads.filter { it.unreadCount > 0 }
        2 -> emptyList()
        else -> chatThreads.toList()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MsgPageBackgroundColor)
    ) {
        // Same top 30dp Yellow mixing smoothly into Grey background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(MsgTopYellowGreyBlendBrush)
                .statusBarsPadding()
                .height(30.dp)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Top Header
            MessageTopHeader(
                unreadTotal = totalUnread,
                onMarkAllRead = {
                    for (i in officialNotices.indices) {
                        officialNotices[i] = officialNotices[i].copy(unreadCount = 0)
                    }
                    for (i in chatThreads.indices) {
                        chatThreads[i] = chatThreads[i].copy(unreadCount = 0)
                    }
                }
            )

            // Main scrollable body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Filter pills (Yellow on select)
                MessageFilterPillsRow(
                    selectedIndex = selectedFilter,
                    unreadCount = totalUnread,
                    onSelect = { selectedFilter = it }
                )

                // Official & System notices card group
                if (filteredNotices.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 2.dp,
                                shape = RoundedCornerShape(14.dp),
                                ambientColor = Color(0x14000000),
                                spotColor = Color(0x14000000)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .border(0.8.dp, Color(0xFFECEEF2), RoundedCornerShape(14.dp))
                    ) {
                        filteredNotices.forEachIndexed { index, notice ->
                            OfficialNoticeRow(
                                notice = notice,
                                onClick = {
                                    val realIndex = officialNotices.indexOfFirst { it.id == notice.id }
                                    if (realIndex != -1) {
                                        officialNotices[realIndex] = officialNotices[realIndex].copy(unreadCount = 0)
                                    }
                                }
                            )
                            if (index < filteredNotices.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 72.dp, end = 14.dp)
                                        .height(0.7.dp)
                                        .background(Color(0xFFF0F1F4))
                                )
                            }
                        }
                    }
                }

                // Direct Messages list
                if (filteredChats.isNotEmpty()) {
                    Text(
                        text = "Chats",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MsgSubText,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filteredChats.forEach { thread ->
                            ChatThreadCard(
                                thread = thread,
                                onClick = {
                                    val realIndex = chatThreads.indexOfFirst { it.id == thread.id }
                                    if (realIndex != -1) {
                                        chatThreads[realIndex] = chatThreads[realIndex].copy(unreadCount = 0)
                                    }
                                    openedChatId = thread.id
                                }
                            )
                        }
                    }
                } else if (filteredNotices.isEmpty()) {
                    // Empty state when Unread filter has no unread messages
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No unread messages",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MsgSubText
                        )
                    }
                }

                // Bottom space so last card scrolls cleanly above floating bottom bar
                Spacer(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .height(104.dp)
                )
            }
        }
    }
}

@Composable
private fun MessageTopHeader(
    unreadTotal: Int,
    onMarkAllRead: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(54.dp)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Message",
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MsgDarkText
            )
            if (unreadTotal > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MsgYellowAccent)
                        .border(1.dp, MsgYellowBorder, RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (unreadTotal > 99) "99+" else unreadTotal.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MsgDarkText
                    )
                }
            }
        }

        // Right corner: Mark all read outline icon
        MarkAllReadOutlineButton(onClick = onMarkAllRead)
    }
}

@Composable
private fun MessageFilterPillsRow(
    selectedIndex: Int,
    unreadCount: Int,
    onSelect: (Int) -> Unit
) {
    val labels = listOf(
        "All",
        if (unreadCount > 0) "Unread ($unreadCount)" else "Unread",
        "Official"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val interactionSource = remember { MutableInteractionSource() }
            val shape = RoundedCornerShape(50)

            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(if (selected) MsgYellowAccent else Color.White)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) MsgYellowBorder else Color(0xFFE6E8EC),
                        shape = shape
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onSelect(index) }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) MsgDarkText else Color(0xFF6B707A),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun OfficialNoticeRow(
    notice: OfficialNoticeItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(notice.bgColors)),
            contentAlignment = Alignment.Center
        ) {
            OfficialVectorIcon(
                type = notice.iconType,
                modifier = Modifier.size(23.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = notice.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MsgDarkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFFF3C4))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "Official",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB37B00)
                    )
                }
            }

            Text(
                text = notice.subtitle,
                fontSize = 13.sp,
                color = MsgSubText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = notice.time,
                fontSize = 11.sp,
                color = Color(0xFF9AA0A8)
            )
            if (notice.unreadCount > 0) {
                UnreadCountBadge(count = notice.unreadCount)
            } else {
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun ChatThreadCard(
    thread: ChatThreadItem,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = shape,
                ambientColor = Color(0x14000000),
                spotColor = Color(0x14000000)
            )
            .clip(shape)
            .background(Color.White)
            .border(0.8.dp, Color(0xFFECEEF2), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar + Online dot
        Box(modifier = Modifier.size(52.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Brush.linearGradient(thread.avatarColors))
                    .border(
                        width = if (thread.isOnline) 1.5.dp else 0.8.dp,
                        color = if (thread.isOnline) MsgYellowAccent else Color(0xFFE5E7EB),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!thread.avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = thread.avatarUrl,
                        contentDescription = thread.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = thread.name.take(2).uppercase(),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            if (thread.isOnline) {
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFF2ECC71))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Name + Badge + Last Message
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = thread.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MsgDarkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!thread.badgeText.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(thread.badgeColor)
                            .padding(horizontal = 6.dp, vertical = 1.5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = thread.badgeText,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }

            Text(
                text = thread.lastMessage,
                fontSize = 13.sp,
                color = MsgSubText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right time + Unread pill
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = thread.time,
                fontSize = 11.sp,
                color = Color(0xFF9AA0A8)
            )
            if (thread.unreadCount > 0) {
                UnreadCountBadge(count = thread.unreadCount)
            } else {
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun UnreadCountBadge(count: Int) {
    Box(
        modifier = Modifier
            .height(18.dp)
            .widthIn(min = 18.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFFF4D4F))
            .padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (count > 99) "99+" else count.toString(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun DirectChatDetailScreen(
    thread: ChatThreadItem,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val messages = remember(thread.id) {
        mutableStateListOf(
            DirectChatBubble(
                text = thread.lastMessage,
                time = thread.time,
                isMe = false
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MsgPageBackgroundColor)
    ) {
        // Same top 30dp Yellow-to-Grey blend
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(MsgTopYellowGreyBlendBrush)
                .statusBarsPadding()
                .height(30.dp)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Chat Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(54.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BackOutlineButton(onClick = onBack)

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(thread.avatarColors)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = thread.name.take(2).uppercase(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = thread.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MsgDarkText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (thread.isOnline) "Online" else "Offline",
                        fontSize = 11.sp,
                        color = if (thread.isOnline) Color(0xFF27AE60) else MsgSubText
                    )
                }
            }

            // Messages List
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                messages.forEach { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isMe) Arrangement.End else Arrangement.Start
                    ) {
                        Column(
                            horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 260.dp)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 14.dp,
                                            topEnd = 14.dp,
                                            bottomStart = if (msg.isMe) 14.dp else 4.dp,
                                            bottomEnd = if (msg.isMe) 4.dp else 14.dp
                                        )
                                    )
                                    .background(if (msg.isMe) MsgYellowAccent else Color.White)
                                    .border(
                                        width = 0.8.dp,
                                        color = if (msg.isMe) MsgYellowBorder else Color(0xFFE8EAEE),
                                        shape = RoundedCornerShape(
                                            topStart = 14.dp,
                                            topEnd = 14.dp,
                                            bottomStart = if (msg.isMe) 14.dp else 4.dp,
                                            bottomEnd = if (msg.isMe) 4.dp else 14.dp
                                        )
                                    )
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    fontSize = 14.sp,
                                    color = MsgDarkText
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = msg.time,
                                fontSize = 10.sp,
                                color = Color(0xFF9AA0A8),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            }

            // Input bar positioned cleanly above Homepage's floating bottom bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 100.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE4E6EB), RoundedCornerShape(50))
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (inputText.isEmpty()) {
                        Text(
                            text = "Type a message...",
                            fontSize = 14.sp,
                            color = Color(0xFF9AA0A8)
                        )
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 14.sp,
                            color = MsgDarkText
                        ),
                        cursorBrush = SolidColor(MsgYellowBorder),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MsgYellowAccent)
                        .border(1.2.dp, MsgYellowBorder, CircleShape)
                        .clickable {
                            val trimmed = inputText.trim()
                            if (trimmed.isNotEmpty()) {
                                messages.add(
                                    DirectChatBubble(
                                        text = trimmed,
                                        time = "Now",
                                        isMe = true
                                    )
                                )
                                onSendMessage(trimmed)
                                inputText = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    SendArrowIcon(modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

@Composable
private fun MarkAllReadOutlineButton(
    onClick: () -> Unit,
    size: Dp = 36.dp
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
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
            val color = Color(0xFF1F1F1F)
            val stroke = w * 0.095f

            // Double check icon
            val check1 = Path().apply {
                moveTo(w * 0.10f, h * 0.54f)
                lineTo(w * 0.30f, h * 0.74f)
                lineTo(w * 0.68f, h * 0.28f)
            }
            val check2 = Path().apply {
                moveTo(w * 0.44f, h * 0.62f)
                lineTo(w * 0.56f, h * 0.74f)
                lineTo(w * 0.92f, h * 0.28f)
            }
            drawPath(
                path = check1,
                color = color,
                style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = check2,
                color = color,
                style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
private fun BackOutlineButton(
    onClick: () -> Unit,
    size: Dp = 36.dp
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .size(size)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            val w = this.size.width
            val h = this.size.height
            val color = Color(0xFF1F1F1F)
            val stroke = w * 0.10f

            val path = Path().apply {
                moveTo(w * 0.65f, h * 0.18f)
                lineTo(w * 0.30f, h * 0.50f)
                lineTo(w * 0.65f, h * 0.82f)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
private fun SendArrowIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.12f, h * 0.16f)
            lineTo(w * 0.92f, h * 0.50f)
            lineTo(w * 0.12f, h * 0.84f)
            lineTo(w * 0.28f, h * 0.50f)
            close()
        }
        drawPath(path = path, color = MsgDarkText)
    }
}

@Composable
private fun OfficialVectorIcon(
    type: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val white = Color.White
        val stroke = w * 0.10f

        when (type) {
            "bell" -> {
                val bellPath = Path().apply {
                    moveTo(w * 0.22f, h * 0.68f)
                    lineTo(w * 0.22f, h * 0.45f)
                    quadraticTo(w * 0.22f, h * 0.18f, w * 0.50f, h * 0.18f)
                    quadraticTo(w * 0.78f, h * 0.18f, w * 0.78f, h * 0.45f)
                    lineTo(w * 0.78f, h * 0.68f)
                    lineTo(w * 0.86f, h * 0.76f)
                    lineTo(w * 0.14f, h * 0.76f)
                    close()
                }
                drawPath(
                    path = bellPath,
                    color = white,
                    style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawCircle(
                    color = white,
                    radius = w * 0.09f,
                    center = Offset(w * 0.50f, h * 0.86f)
                )
            }
            "star" -> {
                val starPath = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    lineTo(w * 0.62f, h * 0.38f)
                    lineTo(w * 0.90f, h * 0.41f)
                    lineTo(w * 0.69f, h * 0.60f)
                    lineTo(w * 0.75f, h * 0.88f)
                    lineTo(w * 0.50f, h * 0.74f)
                    lineTo(w * 0.25f, h * 0.88f)
                    lineTo(w * 0.31f, h * 0.60f)
                    lineTo(w * 0.10f, h * 0.41f)
                    lineTo(w * 0.38f, h * 0.38f)
                    close()
                }
                drawPath(
                    path = starPath,
                    color = white,
                    style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            else -> {
                val shieldPath = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f)
                    lineTo(w * 0.84f, h * 0.26f)
                    lineTo(w * 0.84f, h * 0.52f)
                    quadraticTo(w * 0.84f, h * 0.76f, w * 0.50f, h * 0.88f)
                    quadraticTo(w * 0.16f, h * 0.76f, w * 0.16f, h * 0.52f)
                    lineTo(w * 0.16f, h * 0.26f)
                    close()
                }
                drawPath(
                    path = shieldPath,
                    color = white,
                    style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                val checkPath = Path().apply {
                    moveTo(w * 0.34f, h * 0.51f)
                    lineTo(w * 0.46f, h * 0.63f)
                    lineTo(w * 0.68f, h * 0.40f)
                }
                drawPath(
                    path = checkPath,
                    color = white,
                    style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}
