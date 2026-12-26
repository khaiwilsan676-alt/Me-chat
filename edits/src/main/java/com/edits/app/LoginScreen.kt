package com.edits.app

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

private val LoginAccent = Color(0xFF4DFF1A)
private val LoginAccentBright = Color(0xFF7BFF00)
private val LoginBackground = Color(0xFF020502)
private val LoginFieldBg = Color(0xCC0A110A)
private val LoginMutedText = Color(0xFFA0A8A0)
private val LogoUrl =
    "https://raw.githubusercontent.com/khaiwilsan676-alt/Me-chat/main/public/file_00000000fa8c91fab0f90c32a7c474f6.png"

/**
 * Standalone Edits sign-in screen.
 *
 * Authentication is intentionally delegated to callbacks so this UI can be
 * connected to Firebase or another auth provider without embedding secrets
 * or pretending a local button press is a successful sign-in.
 */
@Composable
fun LoginScreen(
    onLogin: (email: String, password: String) -> Unit,
    onGoogleLogin: () -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var logoBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(LogoUrl) {
        logoBitmap = withContext(Dispatchers.IO) {
            runCatching {
                URL(LogoUrl).openStream().use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LoginBackground)
    ) {
        NeonFilmBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(26.dp))

            // Top Logo Image from URL
            Box(
                modifier = Modifier.size(152.dp),
                contentAlignment = Alignment.Center
            ) {
                if (logoBitmap != null) {
                    Image(
                        bitmap = logoBitmap!!,
                        contentDescription = "App Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Brand Title (CLIPO)
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                    ) {
                        append("CLIP")
                    }
                    withStyle(
                        SpanStyle(
                            color = LoginAccent,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                    ) {
                        append("O")
                    }
                },
                fontSize = 42.sp,
                letterSpacing = 1.5.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Create . Edit . Inspire",
                color = Color(0xFFD0D8D0),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.8.sp
            )

            Spacer(Modifier.height(34.dp))

            // Email / Username Input
            NeonPillInputField(
                value = email,
                onValueChange = {
                    email = it
                    error = null
                },
                placeholder = "Username or Email",
                leadingIcon = Icons.Default.Person,
                keyboardType = KeyboardType.Email
            )

            Spacer(Modifier.height(16.dp))

            // Password Input
            NeonPillInputField(
                value = password,
                onValueChange = {
                    password = it
                    error = null
                },
                placeholder = "Password",
                leadingIcon = Icons.Default.Lock,
                keyboardType = KeyboardType.Password,
                isPassword = true,
                passwordVisible = passwordVisible,
                onTogglePasswordVisibility = { passwordVisible = !passwordVisible }
            )

            // Subtle Forgot Password (keeps existing callback intact)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, end = 10.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Forgot password?",
                    color = LoginMutedText,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        if (email.isBlank()) error = "Enter your email first."
                        else onForgotPassword(email.trim())
                    }
                )
            }

            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = error.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(18.dp))

            // Neon Green Pill Login Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = LoginAccent,
                        spotColor = LoginAccent
                    )
                    .clip(CircleShape)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                LoginAccentBright,
                                LoginAccent,
                                LoginAccentBright
                            )
                        )
                    )
                    .clickable {
                        when {
                            email.isBlank() -> error = "Enter your email address."
                            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                                error = "Enter a valid email address."
                            password.isBlank() -> error = "Enter your password."
                            else -> {
                                error = null
                                onLogin(email.trim(), password)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Login",
                        color = Color.Black,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Login",
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Divider: or login with
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(Color(0xFF2D382D))
                )
                Text(
                    text = "or login with",
                    color = LoginMutedText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(Color(0xFF2D382D))
                )
            }

            Spacer(Modifier.height(18.dp))

            // Only Google Login Circular Button
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC0C140C))
                    .border(
                        width = 1.dp,
                        color = Color(0xFF2D4A2D),
                        shape = CircleShape
                    )
                    .clickable(onClick = onGoogleLogin),
                contentAlignment = Alignment.Center
            ) {
                GoogleGIcon(modifier = Modifier.size(24.dp))
            }

            Spacer(Modifier.height(26.dp))

            // Don't have an account? Sign Up
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Don't have an account?  ",
                    color = Color(0xFFE0E5E0),
                    fontSize = 14.sp
                )
                Text(
                    text = "Sign Up",
                    color = LoginAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onCreateAccount)
                )
            }

            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(28.dp))

            // Bottom Terms & Privacy Footer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = LoginAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "By continuing, you agree to our",
                        color = LoginMutedText,
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = LoginAccent, fontWeight = FontWeight.Medium)) {
                                append("Terms of Service")
                            }
                            withStyle(SpanStyle(color = LoginMutedText)) {
                                append(" & ")
                            }
                            withStyle(SpanStyle(color = LoginAccent, fontWeight = FontWeight.Medium)) {
                                append("Privacy Policy")
                            }
                        },
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun NeonPillInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(CircleShape)
            .background(LoginFieldBg)
            .border(
                width = 1.2.dp,
                color = LoginAccent.copy(alpha = 0.85f),
                shape = CircleShape
            )
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(14.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = LoginMutedText,
                    fontSize = 15.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 15.sp
                ),
                cursorBrush = SolidColor(LoginAccent),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                visualTransformation = if (isPassword && !passwordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (isPassword && onTogglePasswordVisibility != null) {
            IconButton(
                onClick = onTogglePasswordVisibility,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                    tint = LoginMutedText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun GoogleGIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.20f
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)

        // Blue arc (right-bottom)
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 50f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Green arc (bottom)
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Yellow arc (left)
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 145f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Red arc (top)
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 215f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        // Horizontal blue bar
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.50f, size.height * 0.50f),
            end = Offset(size.width - inset, size.height * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
private fun NeonFilmBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Ambient radial neon glows
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x3839FF14), Color.Transparent),
                center = Offset(w * 0.92f, h * 0.08f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.92f, h * 0.08f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x3039FF14), Color.Transparent),
                center = Offset(w * 0.05f, h * 0.36f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.05f, h * 0.36f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x3439FF14), Color.Transparent),
                center = Offset(w * 0.08f, h * 0.90f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.08f, h * 0.90f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x2239FF14), Color.Transparent),
                center = Offset(w * 0.50f, h * 0.22f),
                radius = w * 0.55f
            ),
            radius = w * 0.55f,
            center = Offset(w * 0.50f, h * 0.22f)
        )

        // Faint play icon on left
        val playPath = Path().apply {
            moveTo(w * 0.09f, h * 0.22f)
            lineTo(w * 0.19f, h * 0.245f)
            lineTo(w * 0.11f, h * 0.285f)
            close()
        }
        drawPath(
            path = playPath,
            color = Color(0x284DFF1A),
            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Subtle timeline bars on right
        val barHeights = listOf(0.025f, 0.04f, 0.02f, 0.05f, 0.03f, 0.045f)
        barHeights.forEachIndexed { index, frac ->
            val bx = w * (0.72f + index * 0.045f)
            val bh = h * frac
            drawRoundRect(
                color = Color(0x244DFF1A),
                topLeft = Offset(bx, h * 0.30f - bh),
                size = Size(w * 0.028f, bh),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        // Top-left diagonal neon filmstrip
        rotate(degrees = -34f, pivot = Offset(w * 0.12f, h * 0.06f)) {
            val stripTop = -h * 0.02f
            val stripLeft = -w * 0.18f
            val stripWidth = w * 0.70f
            val stripHeight = 56.dp.toPx()

            drawRect(
                color = Color(0x6639FF14),
                topLeft = Offset(stripLeft, stripTop),
                size = Size(stripWidth, stripHeight)
            )
            val frameCount = 6
            val frameW = stripWidth / frameCount
            for (i in 0 until frameCount) {
                val fx = stripLeft + i * frameW + 8.dp.toPx()
                drawRoundRect(
                    color = LoginBackground,
                    topLeft = Offset(fx, stripTop + 12.dp.toPx()),
                    size = Size(frameW - 16.dp.toPx(), stripHeight - 24.dp.toPx()),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Sprocket holes top & bottom
                drawRect(
                    color = LoginBackground,
                    topLeft = Offset(fx + 4.dp.toPx(), stripTop + 3.dp.toPx()),
                    size = Size(10.dp.toPx(), 5.dp.toPx())
                )
                drawRect(
                    color = LoginBackground,
                    topLeft = Offset(fx + 4.dp.toPx(), stripTop + stripHeight - 8.dp.toPx()),
                    size = Size(10.dp.toPx(), 5.dp.toPx())
                )
            }
        }

        // Bottom-right diagonal neon filmstrip
        rotate(degrees = -38f, pivot = Offset(w * 0.88f, h * 0.93f)) {
            val stripTop = h * 0.90f
            val stripLeft = w * 0.56f
            val stripWidth = w * 0.65f
            val stripHeight = 54.dp.toPx()

            drawRect(
                color = Color(0x7739FF14),
                topLeft = Offset(stripLeft, stripTop),
                size = Size(stripWidth, stripHeight)
            )
            val frameCount = 6
            val frameW = stripWidth / frameCount
            for (i in 0 until frameCount) {
                val fx = stripLeft + i * frameW + 8.dp.toPx()
                drawRoundRect(
                    color = LoginBackground,
                    topLeft = Offset(fx, stripTop + 12.dp.toPx()),
                    size = Size(frameW - 16.dp.toPx(), stripHeight - 24.dp.toPx()),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRect(
                    color = LoginBackground,
                    topLeft = Offset(fx + 4.dp.toPx(), stripTop + 3.dp.toPx()),
                    size = Size(10.dp.toPx(), 5.dp.toPx())
                )
                drawRect(
                    color = LoginBackground,
                    topLeft = Offset(fx + 4.dp.toPx(), stripTop + stripHeight - 8.dp.toPx()),
                    size = Size(10.dp.toPx(), 5.dp.toPx())
                )
            }
        }
    }
}
