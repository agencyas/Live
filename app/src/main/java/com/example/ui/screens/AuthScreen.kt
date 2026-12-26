package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.LocalAccessStore
import com.example.auth.LocalPreviewSession
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.ui.theme.BrandGradient
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.DividerPlum
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuthScreen(
    localStore: LocalAccessStore,
    onGoogleAuthSuccess: () -> Unit,
    onLocalPreviewSuccess: (LocalPreviewSession) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val hasExistingLocalId = remember { localStore.hasCredentials() }
    var useCreateMode by remember { mutableStateOf(!hasExistingLocalId) }
    var idInput by remember { mutableStateOf(localStore.getSavedUserId()) }
    var displayNameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var isGoogleLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Attempt silent Google sign-in once on startup when no local preview is active
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = onGoogleAuthSuccess,
            onUnauthenticated = { /* Keep interactive login screen visible */ }
        )
    }

    val pulse = rememberInfiniteTransition(label = "emblem_pulse")
    val emblemScale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_auth_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.45f),
                            ObsidianBg.copy(alpha = 0.78f),
                            ObsidianBg.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Brand Logo Header
            Box(
                modifier = Modifier
                    .size(82.dp)
                    .scale(emblemScale)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, BrandGradient, RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_nabd_launcher_art),
                    contentDescription = "شعار نبض لايف",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "نبض لايف",
                style = MaterialTheme.typography.displaySmall.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = "سجّل الدخول عبر رقم الآيدي (ID) وكلمة المرور للمشاهدة، أو عبر Google للمزامنة السحابية",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 18.dp).widthIn(max = 420.dp)
            )

            // ID & Password Card
            Surface(
                color = MidnightSurface.copy(alpha = 0.92f),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DividerPlum),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Toggle between Sign In and Create ID + Password
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(ElevatedPlum)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ModeTabChip(
                            label = "دخول بالآيدي",
                            selected = !useCreateMode,
                            modifier = Modifier.weight(1f).testTag("auth_mode_login_tab"),
                            onClick = {
                                errorMessage = null
                                useCreateMode = false
                            }
                        )
                        ModeTabChip(
                            label = "تعيين كلمة مرور",
                            selected = useCreateMode,
                            modifier = Modifier.weight(1f).testTag("auth_mode_create_tab"),
                            onClick = {
                                errorMessage = null
                                useCreateMode = true
                            }
                        )
                    }

                    AnimatedContent(targetState = useCreateMode, label = "auth_form_mode") { creating ->
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (creating) {
                                    "أنشئ رقم ID وكلمة مرور خاصة بك على هذا الجهاز للدخول ومشاهدة التطبيق مباشرة:"
                                } else {
                                    "أدخل رقم الـ ID وكلمة المرور المحفوظة على هذا الجهاز للدخول:"
                                },
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            OutlinedTextField(
                                value = idInput,
                                onValueChange = { if (it.length <= 32) idInput = it },
                                label = { Text("رقم الآيدي (ID)", color = TextSecondary) },
                                placeholder = { Text("مثال: 10045 أو abeer_1", color = TextSecondary.copy(alpha = 0.6f)) },
                                leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, tint = CoralPrimary) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = authFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("auth_id_input")
                            )

                            if (creating) {
                                OutlinedTextField(
                                    value = displayNameInput,
                                    onValueChange = { if (it.length <= 50) displayNameInput = it },
                                    label = { Text("الاسم المعروض (اختياري)", color = TextSecondary) },
                                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = GoldCoin) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = authFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("auth_display_name_input")
                                )
                            }

                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = { if (it.length <= 64) passwordInput = it },
                                label = { Text("كلمة المرور", color = TextSecondary) },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = CoralPrimary) },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (passwordVisible) "إخفاء كلمة المرور" else "إظهار كلمة المرور",
                                            tint = TextSecondary
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = authFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                            )

                            if (creating) {
                                OutlinedTextField(
                                    value = confirmPasswordInput,
                                    onValueChange = { if (it.length <= 64) confirmPasswordInput = it },
                                    label = { Text("تأكيد كلمة المرور", color = TextSecondary) },
                                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = TextSecondary) },
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = authFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("auth_confirm_password_input")
                                )
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Surface(
                            color = LiveCrimson.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, LiveCrimson.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                color = TextPrimary,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            errorMessage = null
                            if (useCreateMode) {
                                if (passwordInput != confirmPasswordInput) {
                                    errorMessage = "كلمتا المرور غير متطابقتين"
                                    return@Button
                                }
                                localStore.registerCredentials(idInput, passwordInput, displayNameInput)
                                    .onSuccess { session -> onLocalPreviewSuccess(session) }
                                    .onFailure { err -> errorMessage = err.message ?: "تعذر حفظ بيانات الدخول" }
                            } else {
                                localStore.verifyAndSignIn(idInput, passwordInput)
                                    .onSuccess { session -> onLocalPreviewSuccess(session) }
                                    .onFailure { err -> errorMessage = err.message ?: "فشل التحقق من بيانات الدخول" }
                            }
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoralPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("id_password_submit_button")
                    ) {
                        Text(
                            text = if (useCreateMode) "حفظ والدخول لمشاهدة التطبيق" else "دخول للمشاهدة",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (!useCreateMode && !hasExistingLocalId) {
                        TextButton(
                            onClick = {
                                errorMessage = null
                                useCreateMode = true
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("ليس لديك آيدي بعد؟ أنشئ كلمة مرورك الآن", color = GoldCoin)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Divider Text
            Text(
                text = "أو للمزامنة السحابية والغرف المباشرة مع الآخرين",
                color = TextSecondary,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Google Sign-In Option (Required for Cloud Firestore sync)
            OutlinedButton(
                onClick = {
                    errorMessage = null
                    isGoogleLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = {
                            isGoogleLoading = false
                            onGoogleAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isGoogleLoading = false
                            errorMessage = msg
                        },
                        onAuthCancelled = {
                            isGoogleLoading = false
                        }
                    )
                },
                enabled = !isGoogleLoading,
                shape = RoundedCornerShape(50),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .height(50.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isGoogleLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Login,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "تسجيل الدخول بحساب Google",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "كلمة المرور تُحفظ محلياً بتشفير SHA-256 على جهازك فقط • تطبيق ترفيهي (+18)",
                color = GoldCoin.copy(alpha = 0.78f),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ModeTabChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .then(if (selected) Modifier.background(CoralPrimary) else Modifier)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else TextSecondary,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        )
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CoralPrimary,
    unfocusedBorderColor = DividerPlum,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = ElevatedPlum,
    unfocusedContainerColor = ElevatedPlum
)
