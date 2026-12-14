package com.mechat.app

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog

private val SettingsInk = Color(0xFF0F172A)
private val SettingsBody = Color(0xFF1E293B)
private val SettingsMuted = Color(0xFF94A3B8)
private val SettingsDivider = Color(0xFFF1F5F9)
private val PageBackgroundGrey = Color(0xFFF5F5F5) 
private val LogoutRed = Color(0xFFE53935)
private val DeleteOrangeIcon = Color(0xFFF05133)
// GradientBlue is kept just in case you need it later, but removed from Delete Account UI
private val GradientBlue = Color(0xFF0055FF) 

@Composable
fun SettingsPage(
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {},
    languageCode: String = "en"
) {
    val settingsContext = LocalContext.current
    var showAbout by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var showDeleteAccount by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }

    // Dialog logic - Center Popup
    if (showDeleteConfirmDialog) {
        Dialog(onDismissRequest = { showDeleteConfirmDialog = false }) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Account Delete",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Are you sure? Do you want to delete your account Permanent",
                        fontSize = 15.sp,
                        color = Color(0xFF4B5563),
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Cancel Button (Grey)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .background(Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
                                .clickable { showDeleteConfirmDialog = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Cancel", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4B5563))
                        }
                        
                        // Confirm Button (Red)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .background(LogoutRed, RoundedCornerShape(8.dp))
                                .clickable { 
                                    showDeleteConfirmDialog = false
                                    // Add logic for account deletion here
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Confirm", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    if (showLogoutConfirmDialog) {
        Dialog(onDismissRequest = { showLogoutConfirmDialog = false }) {
            Card(
                shape = RoundedCornerShape(6.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Logout", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Are you sure? do you want to logout your Account",
                        fontSize = 15.sp, color = Color(0xFF4B5563),
                        textAlign = TextAlign.Center, lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(24.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.weight(1f).height(44.dp)
                                .background(Color(0xFFE5E7EB), RoundedCornerShape(6.dp))
                                .clickable { showLogoutConfirmDialog = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Cancel", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4B5563))
                        }
                        Box(
                            Modifier.weight(1f).height(44.dp)
                                .background(LogoutRed, RoundedCornerShape(6.dp))
                                .clickable {
                                    showLogoutConfirmDialog = false
                                    onLogout()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Confirm", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Privacy Policy
    if (showPrivacyPolicy) {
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
                Box(Modifier.size(32.dp).clickable { showPrivacyPolicy = false }, contentAlignment = Alignment.Center) {
                    androidx.compose.foundation.Canvas(Modifier.size(24.dp)) {
                        val stroke = 2.4.dp.toPx()
                        drawLine(SettingsInk, androidx.compose.ui.geometry.Offset(size.width * 0.86f, size.height / 2), androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height / 2), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        drawLine(SettingsInk, androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height / 2), androidx.compose.ui.geometry.Offset(size.width * 0.45f, size.height * 0.20f), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        drawLine(SettingsInk, androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height / 2), androidx.compose.ui.geometry.Offset(size.width * 0.45f, size.height * 0.80f), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    }
                }
                Text("Privacy Policy", color = Color(0xFF111827), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 12.dp))
            }
            Text("MeChat Privacy Policy", color = Color(0xFF111827), fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Last updated: December 14, 2026", color = Color(0xFF6B7280), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp, bottom = 22.dp))
            SettingsPrivacySection("Introduction", "This Privacy Policy explains how MeChat (\u201cMeChat\u201d, \u201cwe\u201d, or \u201cus\u201d) handles information when you use the MeChat mobile application and related services (collectively, the \u201cServices\u201d). We aim to respect your privacy and handle information responsibly. By using the Services, you acknowledge this Policy. If you do not agree, please stop using the Services.")
            SettingsPrivacySection("Who Can Use MeChat", "MeChat is intended for adults who are at least 18 years old or the age of majority in their place of residence, whichever is higher. Do not use the Services if you are under the applicable age.")
            SettingsPrivacySection("1. Information You Provide", "Depending on the features you use, you may provide account or sign-in details, a profile name, profile photo, age or date of birth, gender, contact details, messages, images, other content you choose to share, and information you send to customer support. Please do not share passwords, payment card security codes, or other sensitive information in public areas.")
            SettingsPrivacySection("2. Information From Your Use of the Services", "When the relevant features are available and used, we may process app and device information such as app version, device model, operating system, language, network information, diagnostic data, and app activity. We may also process service activity such as sign-in events, interactions, content you submit, and the date and duration of use. The information actually processed depends on the features enabled in the version of MeChat you use.")
            SettingsPrivacySection("3. Device Permissions and Location", "MeChat may request permissions such as camera, microphone, photos or files only when a feature needs them. You can allow or deny a permission through your device settings; denying it may make the related feature unavailable. We do not state that precise GPS location is collected by this Policy. If a future feature requires location access, the app should explain the purpose and request permission before access.")
            SettingsPrivacySection("4. How We Use Information", "Information may be used to provide and maintain the Services, support account access, display profiles and content, enable communication features, respond to support requests, troubleshoot errors, improve app performance, protect users and the Services, prevent fraud or misuse, and comply with applicable law. We do not sell your personal information.")
            SettingsPrivacySection("5. Sharing of Information", "We may share information with service providers that help operate the Services (such as hosting, analytics, authentication, or customer-support providers), where needed to provide the requested feature. We may also disclose information when required by law, to respond to valid legal requests, to protect users or the public, or in connection with a merger, restructuring, or transfer of the Services. Service providers should use information only to provide their contracted services.")
            SettingsPrivacySection("6. Data Storage and International Transfers", "Information may be stored or processed in locations where MeChat or its service providers operate. Privacy protections may differ between countries. Where required by applicable law, we will use appropriate safeguards for cross-border transfers.")
            SettingsPrivacySection("7. Data Retention and Account Deletion", "We keep information for only as long as reasonably necessary for the purposes described in this Policy, unless a longer period is required or permitted by law. You may request access, correction, or deletion of your information, or ask about account deletion, by contacting us at Contact@MeChat.com. Some information may be retained where necessary for legal, security, dispute-resolution, or fraud-prevention purposes.")
            SettingsPrivacySection("8. Security", "We use reasonable technical and organizational measures designed to protect information. No method of storage or transmission is completely secure, and we cannot guarantee absolute security. You are responsible for keeping your sign-in credentials confidential and for using the Services carefully.")
            SettingsPrivacySection("9. Your Privacy Choices and Rights", "Depending on your location and applicable law, you may have rights to request access to, correction of, deletion of, or a copy of your personal information, and to object to or restrict certain processing. You may also withdraw a permission through your device settings. Contact us to submit a privacy request. We may need to verify your identity before responding.")
            SettingsPrivacySection("10. Cookies and Similar Technologies", "If MeChat provides web pages or embedded web content, those pages may use cookies or similar technologies needed for operation, security, or analytics. You can manage cookies through your browser settings where available.")
            SettingsPrivacySection("11. Children’s Privacy and Safety", "MeChat is not intended for children or anyone below the applicable age of majority. We do not knowingly seek to collect personal information from children. If you believe a child has provided information to MeChat, contact us at Contact@MeChat.com so we can review the request and take appropriate action. We prohibit using the Services to exploit, groom, threaten, or otherwise harm minors.")
            SettingsPrivacySection("12. Third-Party Services", "The Services may contain links to or integrations with third-party services. Those services are governed by their own privacy policies, and we are not responsible for their privacy practices. Please review their policies before providing information.")
            SettingsPrivacySection("13. Changes to This Policy", "We may update this Policy as the Services or legal requirements change. We will revise the ‘Last updated’ date and, where required, provide additional notice. Your continued use of the Services after an updated Policy takes effect means you acknowledge the revised Policy.")
            SettingsPrivacySection("14. Contact Us", "For questions about this Privacy Policy or to make a privacy request, contact us at Contact@MeChat.com.")
            Spacer(Modifier.height(30.dp))
        }
        return
    }

    // Delete Account Page Logic
    if (showDeleteAccount) {
        Box(
            Modifier
                .fillMaxSize()
                // Pura grey karr diya, blue gradient hata diya
                .background(PageBackgroundGrey)
        ) {
            Column(Modifier.fillMaxSize()) {
                SettingsSubHeader("Delete Account") { showDeleteAccount = false }
                
                // White Info Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Warning Icon
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(DeleteOrangeIcon, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Are you sure you want to\ndelete this account (" + (settingsContext.getSharedPreferences("hurry_auth", Context.MODE_PRIVATE).getString("name", "User") ?: "User") + " ID: " + (settingsContext.getSharedPreferences("hurry_auth", Context.MODE_PRIVATE).getString("accountId", null)?.takeIf { it.isNotBlank() } ?: settingsContext.getSharedPreferences("hurry_auth", Context.MODE_PRIVATE).getString("uid", "").orEmpty()) + ")?",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            textAlign = TextAlign.Center,
                            lineHeight = 26.sp
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // List items
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DeleteAccountListItem("1. All account-related information, including friends, followers, and chat records, will be permanently deleted.")
                            DeleteAccountListItem("2. Your rank, account balance, and all personal data will be cleared.")
                            DeleteAccountListItem("3. Once deleted, the account cannot be recovered, and you will no longer be able to log in.")
                            DeleteAccountListItem("4. The account deletion process takes 7 days, during which you can request recovery.")
                        }
                    }
                }
            }
            
            // Bottom Action Buttons
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cancel Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .clickable { showDeleteAccount = false },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Cancel", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF6B7280))
                }
                
                // Delete Button (Opens Dialog)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .background(LogoutRed, RoundedCornerShape(8.dp))
                        .clickable { showDeleteConfirmDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Delete", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.White)
                }
            }
        }
        return
    }

    // About Page Logic
    if (showAbout) {
        Column(Modifier.fillMaxSize().background(Color.White)) {
            SettingsSubHeader("About Us") { showAbout = false }
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                Text(
                    "About Us",
                    modifier = Modifier.fillMaxWidth().padding(bottom = 28.dp),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black,
                    textAlign = TextAlign.Center,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    "Welcome to Zyora — a place to connect, make friends, and share good moments. Join lively voice rooms, meet people with similar interests, chat together, express yourself, and enjoy a welcoming social community wherever you are.",
                    fontSize = 15.sp, lineHeight = 25.sp, color = Color(0xFF333333), letterSpacing = 0.2.sp
                )
                Spacer(Modifier.height(24.dp))
                Text("Discover what you can enjoy on Zyora:", fontSize = 15.sp, lineHeight = 25.sp, color = Color(0xFF333333))
                Spacer(Modifier.height(12.dp))
                Text("• Voice Chat", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF333333))
                Text("Join voice rooms, talk with friends in real time, and enjoy conversations with people from different places.", fontSize = 15.sp, lineHeight = 25.sp, color = Color(0xFF333333))
                Spacer(Modifier.height(16.dp))
                Text("• Rooms & Community", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF333333))
                Text("Explore rooms for different interests, join group conversations, and be part of shared moments and online parties.", fontSize = 15.sp, lineHeight = 25.sp, color = Color(0xFF333333))
                Spacer(Modifier.height(16.dp))
                Text("• Gifts & Expression", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF333333))
                Text("Send virtual gifts, celebrate your friends, and make your time together more memorable.", fontSize = 15.sp, lineHeight = 25.sp, color = Color(0xFF333333))
            }
        }
        return
    }

    // Main Settings Page
    Column(Modifier.fillMaxSize().background(PageBackgroundGrey)) { 
        
        // Top Section
        Column(Modifier.fillMaxWidth().background(Color.White)) {
            // Header
            Row(
                Modifier.fillMaxWidth().statusBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(40.dp).clickable { onBack() }.padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Canvas(Modifier.size(24.dp)) {
                        val stroke = 2.4.dp.toPx()
                        drawLine(SettingsInk, androidx.compose.ui.geometry.Offset(size.width * 0.86f, size.height / 2), androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height / 2), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        drawLine(SettingsInk, androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height / 2), androidx.compose.ui.geometry.Offset(size.width * 0.45f, size.height * 0.20f), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        drawLine(SettingsInk, androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height / 2), androidx.compose.ui.geometry.Offset(size.width * 0.45f, size.height * 0.80f), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    }
                }
                Text(
                    text = "Setting",
                    modifier = Modifier.weight(1f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SettingsInk,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.width(40.dp))
            }

            SettingsDividerLine()
            
            // Options - Underscores removed, direct string used
            SettingsNavigationRow("Privacy Policy") { showPrivacyPolicy = true }
            SettingsDividerLine()
            SettingsNavigationRow("About Us") { showAbout = true }
            SettingsDividerLine()
            SettingsNavigationRow("Delete Account") { showDeleteAccount = true }
        }

        Spacer(Modifier.height(16.dp))

        // Logout Section
        Box(
            Modifier
                .fillMaxWidth()
                .background(Color.White)
                .clickable { showLogoutConfirmDialog = true }
                .padding(vertical = 18.dp), 
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Log Out", 
                fontSize = 16.sp, 
                fontWeight = FontWeight.Medium, 
                color = LogoutRed 
            )
        }
    }
}

@Composable
private fun SettingsPrivacySection(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
        Text(title, color = Color(0xFF111827), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(body, color = Color(0xFF374151), fontSize = 14.sp, lineHeight = 22.sp)
    }
}

@Composable
private fun DeleteAccountListItem(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        color = Color(0xFF4B5563),
        lineHeight = 20.sp,
        textAlign = TextAlign.Start,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun SettingsSubHeader(title: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(32.dp).clickable { onBack() }, contentAlignment = Alignment.Center) {
            androidx.compose.foundation.Canvas(Modifier.size(24.dp)) {
                val stroke = 2.4.dp.toPx()
                drawLine(SettingsInk, androidx.compose.ui.geometry.Offset(size.width * 0.86f, size.height / 2), androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height / 2), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(SettingsInk, androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height / 2), androidx.compose.ui.geometry.Offset(size.width * 0.45f, size.height * 0.20f), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(SettingsInk, androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height / 2), androidx.compose.ui.geometry.Offset(size.width * 0.45f, size.height * 0.80f), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = SettingsInk)
        }
        Spacer(Modifier.width(32.dp))
    }
}

@Composable
private fun SettingsNavigationRow(title: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, Modifier.weight(1f), fontSize = 16.sp, color = SettingsBody)
        androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
            val stroke = 1.8.dp.toPx()
            drawLine(SettingsMuted, androidx.compose.ui.geometry.Offset(size.width * 0.38f, size.height * 0.2f), androidx.compose.ui.geometry.Offset(size.width * 0.68f, size.height * 0.5f), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(SettingsMuted, androidx.compose.ui.geometry.Offset(size.width * 0.68f, size.height * 0.5f), androidx.compose.ui.geometry.Offset(size.width * 0.38f, size.height * 0.8f), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}

@Composable
private fun SettingsDividerLine() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(SettingsDivider))
}
