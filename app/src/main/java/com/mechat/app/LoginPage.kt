package com.mechat.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

private const val CANCEL_PILL_MESSAGE = "Login Cancel by user"

@Composable
fun LoginPage(
    onGoogleClick: () -> Unit,
    isLoading: Boolean = false
) {
    var page by remember { mutableStateOf("welcome") }
    var accountTab by remember { mutableStateOf("uid") }
    var userId by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }

    var pendingLoginAction by remember { mutableStateOf<String?>(null) }
    var localLoading by remember { mutableStateOf(false) }
    var showCancelPill by remember { mutableStateOf(false) }
    var cancelPillNonce by remember { mutableIntStateOf(0) }

    fun triggerCancelPill() {
        cancelPillNonce++
    }

    LaunchedEffect(cancelPillNonce) {
        if (cancelPillNonce > 0) {
            showCancelPill = true
            delay(3000L)
            showCancelPill = false
        }
    }

    LaunchedEffect(localLoading) {
        if (localLoading) {
            delay(2500L)
            localLoading = false
        }
    }

    val showingLoader = isLoading || localLoading

    if (showPrivacyPolicy) {
        MeChatLoginPrivacyPolicyScreen(onBack = { showPrivacyPolicy = false })
        return
    }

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
                            if (!showingLoader) {
                                pendingLoginAction = "google"
                            }
                        },
                        enabled = !showingLoader,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.2.dp, Color.Black),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black,
                            disabledContainerColor = Color.White,
                            disabledContentColor = Color.Black
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp)
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            GoogleLoginIcon(
                                modifier = Modifier
                                    .size(23.dp)
                                    .align(Alignment.CenterStart)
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
                        border = BorderStroke(1.2.dp, Color.Black),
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
                    LoginPolicyLink(
                        text = "By continuing, you agree to our Terms of Service and Privacy Policy",
                        policyLabel = "Privacy Policy",
                        onPrivacyClick = { showPrivacyPolicy = true },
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
                        onClick = {
                            if (!showingLoader) {
                                pendingLoginAction = "account"
                            }
                        },
                        enabled = !showingLoader && (if (accountTab == "uid") userId.isNotBlank() else email.isNotBlank()) && password.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF6D00),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFFFF6D00).copy(alpha = 0.5f),
                            disabledContentColor = Color.White
                        )
                    ) {
                        Text("Login", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(22.dp))
                    LoginPolicyLink(
                        text = "Terms of Service  ·  Privacy Policy",
                        policyLabel = "Privacy Policy",
                        onPrivacyClick = { showPrivacyPolicy = true }
                    )
                }
            }
            LoginBottomDecoration()
        }

        if (pendingLoginAction != null) {
            WelcomeAgreementDialog(
                onAgree = {
                    val action = pendingLoginAction
                    pendingLoginAction = null
                    localLoading = true
                    if (action == "google") {
                        onGoogleClick()
                    }
                },
                onDisagree = {
                    pendingLoginAction = null
                    triggerCancelPill()
                }
            )
        }

        if (showingLoader) {
            OrangeDotsLoadingOverlay()
        }

        AnimatedVisibility(
            visible = showCancelPill,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 26.dp)
        ) {
            Box(
                modifier = Modifier
                    .wrapContentWidth()
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.70f))
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = CANCEL_PILL_MESSAGE,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun WelcomeAgreementDialog(
    onAgree: () -> Unit,
    onDisagree: () -> Unit
) {
    Dialog(
        onDismissRequest = onDisagree,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .widthIn(max = 330.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome to MeChat",
                color = Color(0xFF111827),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = buildAnnotatedString {
                    append("By clicking 'Agree', you confirm that you are 18 years of age or older and that you have carefully read and agree to all terms of the ")
                    withStyle(
                        SpanStyle(
                            color = Color(0xFFFF6D00),
                            fontWeight = FontWeight.Medium,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append("User Agreement")
                    }
                    append(" and ")
                    withStyle(
                        SpanStyle(
                            color = Color(0xFFFF6D00),
                            fontWeight = FontWeight.Medium,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append("Privacy Policy")
                    }
                },
                color = Color(0xFF1F2937),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(26.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFFF5500),
                                Color(0xFFFF7E00),
                                Color(0xFFFFB000)
                            )
                        )
                    )
                    .clickable { onAgree() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Agree",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "Disagree",
                color = Color(0xFF9CA3AF),
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onDisagree() }
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun OrangeDotsLoadingOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "orangeDotsLoader")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orangeDotsWave"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {},
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(148.dp)
                .height(112.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (index in 0..2) {
                    val phase = ((progress - index * 0.22f) % 1f + 1f) % 1f
                    val wave = (kotlin.math.sin(phase * 2.0 * kotlin.math.PI).toFloat() + 1f) * 0.5f
                    val dotScale = 0.42f + 0.68f * wave
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .graphicsLayer {
                                scaleX = dotScale
                                scaleY = dotScale
                            }
                            .background(Color(0xFFFF7A00), CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun GoogleLoginIcon(modifier: Modifier = Modifier) {
    val googleIcon = remember {
        ImageVector.Builder(
            name = "Google",
            defaultWidth = 48.dp,
            defaultHeight = 48.dp,
            viewportWidth = 48f,
            viewportHeight = 48f
        ).path(fill = SolidColor(Color(0xFF4285F4))) {
            moveTo(43.6f, 24.5f)
            curveToRelative(0f, -1.6f, -0.1f, -3.1f, -0.4f, -4.5f)
            horizontalLineTo(24f)
            verticalLineToRelative(8.5f)
            horizontalLineToRelative(11f)
            arcToRelative(9.4f, 9.4f, 0f, false, true, -4.1f, 6.2f)
            verticalLineToRelative(5.5f)
            horizontalLineToRelative(6.7f)
            curveToRelative(3.9f, -3.6f, 6f, -9f, 6f, -15.7f)
            close()
        }.path(fill = SolidColor(Color(0xFF34A853))) {
            moveTo(24f, 44f)
            curveToRelative(5.5f, 0f, 10.1f, -1.8f, 13.5f, -4.8f)
            lineToRelative(-6.7f, -5.5f)
            curveToRelative(-1.8f, 1.2f, -4f, 2f, -6.8f, 2f)
            curveToRelative(-5.2f, 0f, -9.6f, -3.5f, -11.2f, -8.2f)
            horizontalLineTo(5.9f)
            verticalLineToRelative(5.7f)
            arcTo(20f, 20f, 0f, false, false, 24f, 44f)
            close()
        }.path(fill = SolidColor(Color(0xFFFBBC05))) {
            moveTo(12.8f, 27.5f)
            arcToRelative(12f, 12f, 0f, false, true, 0f, -7f)
            verticalLineTo(14.8f)
            horizontalLineTo(5.9f)
            arcToRelative(20f, 20f, 0f, false, false, 0f, 18.4f)
            close()
        }.path(fill = SolidColor(Color(0xFFEA4335))) {
            moveTo(24f, 12.3f)
            curveToRelative(3f, 0f, 5.7f, 1f, 7.8f, 3.1f)
            lineToRelative(5.9f, -5.9f)
            curveTo(34.1f, 6.2f, 29.5f, 4f, 24f, 4f)
            arcTo(20f, 20f, 0f, false, false, 5.9f, 14.8f)
            lineToRelative(6.9f, 5.7f)
            curveToRelative(1.6f, -4.7f, 6f, -8.2f, 11.2f, -8.2f)
            close()
        }.build()
    }
    Icon(
        imageVector = googleIcon,
        contentDescription = "Google Logo",
        modifier = modifier,
        tint = Color.Unspecified
    )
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
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp + navBottom)
    ) {
        val w = size.width
        val waveH = 96.dp.toPx()
        val totalH = size.height

        // Top glossy golden-orange outer wave silhouette
        val topWavePath = Path().apply {
            moveTo(0f, waveH * 0.40f)
            cubicTo(
                w * 0.14f, waveH * 0.08f,
                w * 0.34f, waveH * 0.28f,
                w * 0.54f, waveH * 0.30f
            )
            cubicTo(
                w * 0.72f, waveH * 0.32f,
                w * 0.85f, waveH * 0.08f,
                w, waveH * 0.02f
            )
            lineTo(w, totalH)
            lineTo(0f, totalH)
            close()
        }

        val topRimPath = Path().apply {
            moveTo(0f, waveH * 0.40f)
            cubicTo(
                w * 0.14f, waveH * 0.08f,
                w * 0.34f, waveH * 0.28f,
                w * 0.54f, waveH * 0.30f
            )
            cubicTo(
                w * 0.72f, waveH * 0.32f,
                w * 0.85f, waveH * 0.08f,
                w, waveH * 0.02f
            )
        }

        // Rich amber-orange base fill
        drawPath(
            path = topWavePath,
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFFFFB703),
                    0.32f to Color(0xFFFF8800),
                    0.70f to Color(0xFFFF6200),
                    1.0f to Color(0xFFE64A00)
                ),
                startY = 0f,
                endY = totalH
            )
        )

        // Luminous warm gold highlight along top wave edge
        drawPath(
            path = topRimPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFFFFE599),
                    Color(0xFFFFB703),
                    Color(0xFFFFD166),
                    Color(0xFFFFF1B8)
                )
            ),
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        )

        // Middle sweeping glossy amber-orange wave ribbon
        val midWavePath = Path().apply {
            moveTo(0f, waveH * 0.50f)
            cubicTo(
                w * 0.16f, waveH * 0.36f,
                w * 0.36f, waveH * 0.78f,
                w * 0.58f, waveH * 0.76f
            )
            cubicTo(
                w * 0.78f, waveH * 0.74f,
                w * 0.86f, waveH * 0.28f,
                w, waveH * 0.22f
            )
            lineTo(w, totalH)
            lineTo(0f, totalH)
            close()
        }

        drawPath(
            path = midWavePath,
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFFFFD07B).copy(alpha = 0.88f),
                    0.32f to Color(0xFFFF8C00).copy(alpha = 0.90f),
                    0.72f to Color(0xFFFF5E00),
                    1.0f to Color(0xFFFF7A00)
                ),
                start = Offset(0f, waveH * 0.25f),
                end = Offset(w, totalH)
            )
        )

        // Smooth bright cream-gold ridge line along the sweeping right wave
        val midRimPath = Path().apply {
            moveTo(0f, waveH * 0.50f)
            cubicTo(
                w * 0.16f, waveH * 0.36f,
                w * 0.36f, waveH * 0.78f,
                w * 0.58f, waveH * 0.76f
            )
            cubicTo(
                w * 0.78f, waveH * 0.74f,
                w * 0.86f, waveH * 0.28f,
                w, waveH * 0.22f
            )
        }

        drawPath(
            path = midRimPath,
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFFFFE7B3).copy(alpha = 0.75f),
                    0.35f to Color(0xFFFFC966).copy(alpha = 0.45f),
                    0.70f to Color(0xFFFFDF91).copy(alpha = 0.85f),
                    1.0f to Color(0xFFFFF0C2)
                )
            ),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Lower-left rich orange wave with bright golden light flare
        val lowerWavePath = Path().apply {
            moveTo(0f, waveH * 0.96f)
            cubicTo(
                w * 0.15f, waveH * 0.58f,
                w * 0.34f, waveH * 0.74f,
                w * 0.62f, waveH * 0.84f
            )
            cubicTo(
                w * 0.82f, waveH * 0.90f,
                w * 0.92f, waveH * 0.44f,
                w, waveH * 0.36f
            )
            lineTo(w, totalH)
            lineTo(0f, totalH)
            close()
        }

        drawPath(
            path = lowerWavePath,
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFFFF9500),
                    0.45f to Color(0xFFFF6A00),
                    1.0f to Color(0xFFE04800)
                ),
                startY = waveH * 0.40f,
                endY = totalH
            )
        )

        // Bright curved light-flare streak on the lower-left ridge
        val flareStreakPath = Path().apply {
            moveTo(0f, waveH * 0.96f)
            quadraticTo(
                w * 0.16f, waveH * 0.56f,
                w * 0.48f, waveH * 0.80f
            )
        }
        drawPath(
            path = flareStreakPath,
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.16f to Color(0xFFFFE066).copy(alpha = 0.80f),
                    0.26f to Color.White.copy(alpha = 0.95f),
                    0.50f to Color(0xFFFFC145).copy(alpha = 0.45f),
                    1.0f to Color.Transparent
                ),
                startX = 0f,
                endX = w * 0.52f
            ),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Soft glowing lens flare on the left crest
        val flareCenter = Offset(w * 0.125f, waveH * 0.76f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.92f),
                    Color(0xFFFFE066).copy(alpha = 0.55f),
                    Color.Transparent
                ),
                center = flareCenter,
                radius = 15.dp.toPx()
            ),
            radius = 15.dp.toPx(),
            center = flareCenter
        )
    }
}


@Composable
private fun LoginPolicyLink(
    text: String,
    policyLabel: String,
    onPrivacyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val annotated = remember(text, policyLabel) {
        buildAnnotatedString {
            val start = text.indexOf(policyLabel)
            if (start < 0) {
                append(text)
            } else {
                append(text.substring(0, start))
                pushStringAnnotation(tag = "privacy_policy", annotation = "open")
                withStyle(SpanStyle(color = Color(0xFFFF6D00), textDecoration = TextDecoration.Underline)) {
                    append(policyLabel)
                }
                pop()
            }
        }
    }
    ClickableText(
        text = annotated,
        modifier = modifier,
        style = androidx.compose.ui.text.TextStyle(
            color = Color(0xFF6B7280),
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        ),
        onClick = { offset ->
            if (annotated.getStringAnnotations("privacy_policy", offset, offset).isNotEmpty()) {
                onPrivacyClick()
            }
        }
    )
}

@Composable
private fun MeChatLoginPrivacyPolicyScreen(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(top = 12.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = Color(0xFF111827),
                modifier = Modifier.size(28.dp).clickable { onBack() }
            )
            Text(
                "Privacy Policy",
                color = Color(0xFF111827),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
        Text("MeChat Privacy Policy", color = Color(0xFF111827), fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Last updated: December 14, 2026", color = Color(0xFF6B7280), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp, bottom = 22.dp))
        LoginPrivacySection("Introduction", "This Privacy Policy explains how MeChat (\u201cMeChat\u201d, \u201cwe\u201d, or \u201cus\u201d) handles information when you use the MeChat mobile application and related services (collectively, the \u201cServices\u201d). We aim to respect your privacy and handle information responsibly. By using the Services, you acknowledge this Policy. If you do not agree, please stop using the Services.")
        LoginPrivacySection("Who Can Use MeChat", "MeChat is intended for adults who are at least 18 years old or the age of majority in their place of residence, whichever is higher. Do not use the Services if you are under the applicable age.")
        LoginPrivacySection("1. Information You Provide", "Depending on the features you use, you may provide account or sign-in details, a profile name, profile photo, age or date of birth, gender, contact details, messages, images, other content you choose to share, and information you send to customer support. Please do not share passwords, payment card security codes, or other sensitive information in public areas.")
        LoginPrivacySection("2. Information From Your Use of the Services", "When the relevant features are available and used, we may process app and device information such as app version, device model, operating system, language, network information, diagnostic data, and app activity. We may also process service activity such as sign-in events, interactions, content you submit, and the date and duration of use. The information actually processed depends on the features enabled in the version of MeChat you use.")
        LoginPrivacySection("3. Device Permissions and Location", "MeChat may request permissions such as camera, microphone, photos or files only when a feature needs them. You can allow or deny a permission through your device settings; denying it may make the related feature unavailable. We do not state that precise GPS location is collected by this Policy. If a future feature requires location access, the app should explain the purpose and request permission before access.")
        LoginPrivacySection("4. How We Use Information", "Information may be used to provide and maintain the Services, support account access, display profiles and content, enable communication features, respond to support requests, troubleshoot errors, improve app performance, protect users and the Services, prevent fraud or misuse, and comply with applicable law. We do not sell your personal information.")
        LoginPrivacySection("5. Sharing of Information", "We may share information with service providers that help operate the Services (such as hosting, analytics, authentication, or customer-support providers), where needed to provide the requested feature. We may also disclose information when required by law, to respond to valid legal requests, to protect users or the public, or in connection with a merger, restructuring, or transfer of the Services. Service providers should use information only to provide their contracted services.")
        LoginPrivacySection("6. Data Storage and International Transfers", "Information may be stored or processed in locations where MeChat or its service providers operate. Privacy protections may differ between countries. Where required by applicable law, we will use appropriate safeguards for cross-border transfers.")
        LoginPrivacySection("7. Data Retention and Account Deletion", "We keep information for only as long as reasonably necessary for the purposes described in this Policy, unless a longer period is required or permitted by law. You may request access, correction, or deletion of your information, or ask about account deletion, by contacting us at Contact@MeChat.com. Some information may be retained where necessary for legal, security, dispute-resolution, or fraud-prevention purposes.")
        LoginPrivacySection("8. Security", "We use reasonable technical and organizational measures designed to protect information. No method of storage or transmission is completely secure, and we cannot guarantee absolute security. You are responsible for keeping your sign-in credentials confidential and for using the Services carefully.")
        LoginPrivacySection("9. Your Privacy Choices and Rights", "Depending on your location and applicable law, you may have rights to request access to, correction of, deletion of, or a copy of your personal information, and to object to or restrict certain processing. You may also withdraw a permission through your device settings. Contact us to submit a privacy request. We may need to verify your identity before responding.")
        LoginPrivacySection("10. Cookies and Similar Technologies", "If MeChat provides web pages or embedded web content, those pages may use cookies or similar technologies needed for operation, security, or analytics. You can manage cookies through your browser settings where available.")
        LoginPrivacySection("11. Children’s Privacy and Safety", "MeChat is not intended for children or anyone below the applicable age of majority. We do not knowingly seek to collect personal information from children. If you believe a child has provided information to MeChat, contact us at Contact@MeChat.com so we can review the request and take appropriate action. We prohibit using the Services to exploit, groom, threaten, or otherwise harm minors.")
        LoginPrivacySection("12. Third-Party Services", "The Services may contain links to or integrations with third-party services. Those services are governed by their own privacy policies, and we are not responsible for their privacy practices. Please review their policies before providing information.")
        LoginPrivacySection("13. Changes to This Policy", "We may update this Policy as the Services or legal requirements change. We will revise the ‘Last updated’ date and, where required, provide additional notice. Your continued use of the Services after an updated Policy takes effect means you acknowledge the revised Policy.")
        LoginPrivacySection("14. Contact Us", "For questions about this Privacy Policy or to make a privacy request, contact us at Contact@MeChat.com.")
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun LoginPrivacySection(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
        Text(title, color = Color(0xFF111827), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(body, color = Color(0xFF374151), fontSize = 14.sp, lineHeight = 22.sp)
    }
}
    val showingLoader = isLoading || localLoading

    if (showPrivacyPolicy) {
        MeChatLoginPrivacyPolicyScreen(onBack = { showPrivacyPolicy = false })
        return
    }

