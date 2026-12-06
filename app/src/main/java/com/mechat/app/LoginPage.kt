package com.mechat.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginPage() {
    val context = LocalContext.current
    var page by remember { mutableStateOf("welcome") }
    var accountTab by remember { mutableStateOf("uid") }
    var userId by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(Color.White)) {
        androidx.compose.foundation.Image(
            painter = painterResource(id = R.drawable.mechat_login_background),
            contentDescription = "MeChat login background",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color.White)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 26.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (page == "welcome") {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://accounts.google.com/signin"))
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, Color.Black),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp)
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            Text(
                                "G",
                                color = Color(0xFF4285F4),
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.CenterStart)
                            )
                            Text(
                                "Google",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = {
                            page = "account"
                            accountTab = "uid"
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, Color.Black),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp)
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            Icon(
                                Icons.Default.PersonOutline,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(23.dp).align(Alignment.CenterStart)
                            )
                            Text(
                                "Account",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                    Spacer(Modifier.height(26.dp))
                    Text(
                        "By continuing, you agree to our Terms of Service and Privacy Policy",
                        color = Color(0xFF6B7280),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )
                } else {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF111827),
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(24.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    page = "welcome"
                                    userId = ""
                                    email = ""
                                    password = ""
                                    showPassword = false
                                }
                        )
                        Row(
                            modifier = Modifier
                                .width(248.dp)
                                .height(42.dp)
                                .clip(RoundedCornerShape(50))
                                .border(1.dp, Color(0xFF4B5563), RoundedCornerShape(50))
                                .background(Color.White)
                                .padding(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LoginTab(
                                text = "UID Login",
                                selected = accountTab == "uid",
                                modifier = Modifier.weight(1f)
                            ) { accountTab = "uid" }
                            LoginTab(
                                text = "Mail Login",
                                selected = accountTab == "mail",
                                modifier = Modifier.weight(1f)
                            ) { accountTab = "mail" }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    LoginInput(
                        label = if (accountTab == "uid") "User ID" else "Email Address",
                        value = if (accountTab == "uid") userId else email,
                        onValueChange = { if (accountTab == "uid") userId = it else email = it },
                        placeholder = if (accountTab == "uid") "Please enter your user ID" else "Please enter the email address",
                        keyboardType = if (accountTab == "uid") KeyboardType.Number else KeyboardType.Email
                    )
                    Spacer(Modifier.height(16.dp))
                    LoginInput(
                        label = "Password",
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "Please enter your password",
                        keyboardType = KeyboardType.Password,
                        password = true,
                        passwordVisible = showPassword,
                        onTogglePassword = { showPassword = !showPassword }
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = { },
                        enabled = (if (accountTab == "uid") userId.isNotBlank() else email.isNotBlank()) && password.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2563EB),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFF2563EB).copy(alpha = 0.5f),
                            disabledContentColor = Color.White
                        )
                    ) {
                        Text("Login", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(22.dp))
                    Text(
                        "Terms of Service  ·  Privacy Policy",
                        color = Color(0xFF6B7280),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            LoginBottomDecoration()
        }
    }
}

@Composable
private fun LoginTab(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(50))
            .background(if (selected) Color(0xFF1A1A1A) else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) Color.White else Color(0xFF111827),
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
private fun LoginInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    password: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null
) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, color = Color(0xFF111827), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(9.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF7F8FA))
                .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(placeholder, color = Color(0xFF9CA3AF), fontSize = 13.sp)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    visualTransformation = if (password && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = Color(0xFF111827),
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (password && onTogglePassword != null) {
                Text(
                    if (passwordVisible) "Hide" else "Show",
                    color = Color(0xFF374151),
                    fontSize = 12.sp,
                    modifier = Modifier.clickable(onClick = onTogglePassword).padding(start = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun LoginBottomDecoration() {
    Canvas(Modifier.fillMaxWidth().height(54.dp)) {
        val wave = Path().apply {
            moveTo(0f, size.height * 0.48f)
            cubicTo(size.width * 0.28f, size.height * 0.05f, size.width * 0.55f, size.height * 0.95f, size.width, size.height * 0.35f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(wave, Color(0xFFEAF3FF), style = Fill)
        drawCircle(Color(0xFF3B82F6), radius = 10.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.67f))
        drawCircle(Color(0xFF93C5FD), radius = 5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width * 0.5f - 3.dp.toPx(), size.height * 0.62f))
    }
}
