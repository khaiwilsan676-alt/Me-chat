package com.mechat.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private const val SEARCH_API = "https://zyora-server-emo9.onrender.com"

private data class MeChatSearchUser(
    val id: String,
    val accountId: String,
    val name: String,
    val country: String,
    val image: String,
    val gender: String = "",
    val isRoom: Boolean = false,
    val locked: Boolean = false
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchPage(onBack: () -> Unit = {}) {
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("User") }
    var results by remember { mutableStateOf<List<MeChatSearchUser>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var hasSearched by remember { mutableStateOf(false) }
    var requestId by remember { mutableIntStateOf(0) }
    val searchHistory = remember { mutableStateListOf<String>() }

    fun addToHistory(value: String) {
        val clean = value.trim()
        if (clean.isBlank()) return
        searchHistory.remove(clean)
        searchHistory.add(0, clean)
    }

    suspend fun performSearch(input: String, token: Int) {
        val q = input.trim()
        if (q.isBlank()) {
            results = emptyList()
            hasSearched = false
            searching = false
            return
        }
        if (token == requestId) {
            searching = true
            hasSearched = true
        }

        val fetched = withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(q, "UTF-8")
                val endpoint = if (tab == "Room") {
                    "$SEARCH_API/api/rooms?search=$encoded&limit=50"
                } else {
                    "$SEARCH_API/api/users?search=$encoded&accountId=$encoded&q=$encoded"
                }
                val connection = URL(endpoint).openConnection() as HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("Cache-Control", "no-cache")
                try {
                    val status = connection.responseCode
                    if (status == HttpURLConnection.HTTP_NOT_FOUND) return@runCatching emptyList<MeChatSearchUser>()
                    if (status !in 200..299) throw java.io.IOException("Search failed: HTTP $status")
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val root = body.trim()
                    val array = if (root.startsWith("[")) JSONArray(root) else {
                        val obj = JSONObject(root)
                        val data = obj.optJSONObject("data")
                        if (tab == "Room") {
                            obj.optJSONArray("rooms") ?: obj.optJSONArray("results") ?: JSONArray()
                        } else {
                            obj.optJSONArray("users") ?: obj.optJSONArray("results")
                                ?: data?.optJSONArray("users") ?: JSONArray().apply {
                                    (obj.optJSONObject("user") ?: data?.optJSONObject("user"))?.let { put(it) }
                                }
                        }
                    }

                    val output = mutableListOf<MeChatSearchUser>()
                    val seen = mutableSetOf<String>()
                    for (index in 0 until array.length()) {
                        val item = array.optJSONObject(index) ?: continue
                        fun value(vararg keys: String): String =
                            keys.asSequence().map { item.optString(it, "").trim() }
                                .firstOrNull { it.isNotBlank() && it != "null" && it != "undefined" }.orEmpty()

                        if (tab == "Room") {
                            val id = value("roomId", "id", "_id", "accountId")
                            val account = value("accountId", "roomId", "id").ifBlank { id }
                            val name = value("roomName", "name").ifBlank { "Room" }
                            if (id.isBlank() || !seen.add(id)) continue
                            if (!id.contains(q, true) && !account.contains(q, true) && !name.contains(q, true)) continue
                            val rawImage = value("dp", "image", "roomDp", "roomImage", "avatarUrl", "profileImage")
                            val image = when {
                                rawImage.isBlank() || rawImage.startsWith("data:image/", true) ->
                                    "$SEARCH_API/api/rooms/image?roomId=${URLEncoder.encode(id, "UTF-8")}"
                                rawImage.startsWith("/") -> "$SEARCH_API$rawImage"
                                else -> rawImage
                            }
                            output.add(MeChatSearchUser(id, account, name, value("countryName", "country", "countryCode"), image, isRoom = true, locked = item.optBoolean("isLocked", false)))
                        } else {
                            val id = value("id", "uid", "appLongId", "_id")
                            val account = value("accountId", "accountNumber", "displayUserNumber", "Account Number").ifBlank { id }
                            if (account.isBlank() || !seen.add(account)) continue
                            output.add(MeChatSearchUser(
                                id.ifBlank { account }, account,
                                value("name", "displayName", "userName").ifBlank { "User" },
                                value("countryName", "country", "countryCode"),
                                value("image", "photo", "photoURL", "photoUrl", "avatar", "avatarUrl", "profileImageUrl", "profileImage", "profile_image"),
                                value("gender")
                            ))
                        }
                    }
                    output
                } finally {
                    connection.disconnect()
                }
            }.getOrDefault(emptyList())
        }

        if (token == requestId) {
            results = fetched
            searching = false
        }
    }

    LaunchedEffect(query, tab) {
        val token = ++requestId
        val current = query.trim()
        if (current.isBlank()) {
            results = emptyList()
            hasSearched = false
            searching = false
            return@LaunchedEffect
        }
        delay(180)
        if (token == requestId) performSearch(current, token)
    }

    Column(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(
                colors = listOf(Color(0xFF2B1A60), Color(0xFF1A113C), Color(0xFF0E0B1C), Color(0xFF0A0812), Color(0xFF090810))
            )
        )
    ) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BasicTextField(
                value = query,
                onValueChange = { query = it.filter(Char::isDigit) },
                modifier = Modifier.weight(1f).height(40.dp).clip(CircleShape).background(Color(0xFF211A32)),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = Color(0xFFF5F2FF)),
                cursorBrush = SolidColor(Color(0xFFE9A8FF)),
                decorationBox = { inner ->
                    Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF8F879F), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) Text("Search user or Room ID", fontSize = 14.sp, color = Color(0xFF9CA3AF))
                            inner()
                        }
                        if (query.isNotEmpty()) {
                            Box(Modifier.size(18.dp).background(Color(0xFF514663), CircleShape).clickable {
                                if (results.isNotEmpty()) addToHistory(query)
                                query = ""
                            }, contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }
            )
            Text("Cancel", Modifier.clickable { onBack() }.padding(vertical = 8.dp), fontSize = 14.sp, color = Color(0xFFD6CFE5))
        }

        if (query.isEmpty()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("History", fontSize = 15.sp, color = Color(0xFF4B5563), fontWeight = FontWeight.Medium)
                if (searchHistory.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        searchHistory.forEach { entry ->
                            Row(
                                Modifier.border(1.dp, Color(0xFF403650), RoundedCornerShape(16.dp))
                                    .background(Color(0xFF171324), RoundedCornerShape(16.dp))
                                    .clickable { query = entry }.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(entry, fontSize = 14.sp, color = Color(0xFF4B5563))
                                Spacer(Modifier.width(8.dp))
                                Box(Modifier.size(16.dp).background(Color(0xFF30283F), CircleShape).clickable { searchHistory.remove(entry) }, contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(10.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            listOf("User", "Room").forEach { label ->
                Column(
                    Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { tab = label }.padding(horizontal = 24.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(label, fontSize = 15.sp, fontWeight = if (tab == label) FontWeight.SemiBold else FontWeight.Normal, color = if (tab == label) Color(0xFFF5F2FF) else Color(0xFF9D95AE))
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.width(if (tab == label) 24.dp else 0.dp).height(2.dp).clip(RoundedCornerShape(2.dp)).background(if (tab == label) Color(0xFFE9A8FF) else Color.Transparent))
                }
            }
        }
        HorizontalDivider(color = Color(0xFF30283F), thickness = 1.dp)

        Box(Modifier.fillMaxSize().background(Color.Transparent).padding(horizontal = 16.dp)) {
            when {
                searching || !hasSearched || results.isEmpty() -> Unit
                tab == "Room" -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 20.dp)
                ) {
                    items(results, key = { it.accountId }) { user ->
                        Column(Modifier.fillMaxWidth().clickable { addToHistory(user.accountId) }) {
                            AsyncImage(
                                model = user.image.ifBlank { "$SEARCH_API/default-avatar.png" },
                                contentDescription = user.name,
                                modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(10.dp)).background(Color(0xFFE5E7EB)),
                                contentScale = ContentScale.Crop
                            )
                            Text(user.name, Modifier.padding(top = 4.dp), fontSize = 14.sp, color = Color(0xFFF5F2FF), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(top = 16.dp, bottom = 20.dp)) {
                    items(results, key = { it.accountId }) { user ->
                        Row(Modifier.fillMaxWidth().clickable { addToHistory(user.accountId) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = user.image.ifBlank { "$SEARCH_API/default-avatar.png" },
                                contentDescription = user.name,
                                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFE5E7EB)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(user.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFF5F2FF), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    if (user.gender.isNotBlank()) Text(user.gender, fontSize = 11.sp, color = Color(0xFFAAA2B9))
                                    if (user.country.isNotBlank()) Text(user.country, fontSize = 11.sp, color = Color(0xFF6B7280))
                                    Text("ID ${user.accountId}", fontSize = 11.sp, color = Color(0xFF9CA3AF))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
