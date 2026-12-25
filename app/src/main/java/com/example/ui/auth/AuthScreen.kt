package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.theme.JarvisCyan
import com.example.ui.theme.JarvisGold
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisStatusError
import com.example.ui.theme.JarvisTextDim
import com.example.ui.theme.LocalJarvisDarkTheme
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private fun Context?.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

suspend fun attemptAutoSignIn(context: Context): Boolean {
    val activity = context.findActivity() ?: return false
    return try {
        val credentialManager = CredentialManager.create(activity)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(context.getString(R.string.default_web_client_id))
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            Firebase.auth.signInWithCredential(firebaseCredential).await()
            true
        } else {
            false
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: NoCredentialException) {
        Log.i("Auth", "No returning credential found for auto sign-in", e)
        false
    } catch (e: GetCredentialException) {
        Log.w("Auth", "Auto sign-in deferred to interactive button", e)
        false
    } catch (e: Exception) {
        Log.w("Auth", "Auto sign-in failed safely: ${e.message}", e)
        false
    }
}

suspend fun performInteractiveGoogleSignIn(context: Context): Result<Unit> {
    val activity = context.findActivity()
        ?: return Result.failure(IllegalStateException("Unable to locate Activity for Google Sign-In."))
    return try {
        val credentialManager = CredentialManager.create(activity)
        val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(
            context.getString(R.string.default_web_client_id)
        ).build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            Firebase.auth.signInWithCredential(firebaseCredential).await()
            Result.success(Unit)
        } else {
            Result.failure(IllegalStateException("Unexpected credential type received from Google Sign-In."))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "User cancelled credential selection", e)
        Result.failure(e)
    } catch (e: GetCredentialException) {
        Log.e("Auth", "Google Sign-In failed: ${e.errorMessage}", e)
        Result.failure(e)
    } catch (e: Exception) {
        Log.e("Auth", "Firebase Google auth failed: ${e.message}", e)
        Result.failure(e)
    }
}

suspend fun signOutWithCredentialClear(context: Context) {
    withContext(NonCancellable) {
        try {
            val credentialManager = CredentialManager.create(context)
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w("Auth", "Credential state clear skipped: ${e.message}")
        } finally {
            Firebase.auth.signOut()
        }
    }
}

@Composable
fun AuthScreen(
    modifier: Modifier = Modifier,
    attemptSilentSignIn: Boolean = true,
    onSignInButtonClick: (suspend () -> Result<Unit>)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val isDark = LocalJarvisDarkTheme.current
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    if (attemptSilentSignIn) {
        LaunchedEffect(Unit) {
            isLoading = true
            attemptAutoSignIn(context)
            isLoading = false
        }
    }

    var selectedAuthLang by remember { mutableStateOf("en") }

    val loginHeadline = when (selectedAuthLang) {
        "ur", "pa" -> "جاروس کلاؤڈ لاگ ان"
        "hi" -> "जार्विस क्लाउड लॉगिन"
        else -> "Sign in to JARVIS"
    }
    val loginSubtitle = when (selectedAuthLang) {
        "ur" -> "آپ کے تمام پرامپٹس اور چیٹس Firebase کلاؤڈ میں محفوظ رہیں گے — موبائل پر زیادہ سے زیادہ 100 MB کی ہلکی حد کے ساتھ۔"
        "hi" -> "आपके सभी प्रॉम्प्ट और चैट Firebase क्लाउड में सेव रहेंगे — फोन स्टोरेज हमेशा 100 MB से नीचे हल्का रहेगा।"
        "pa" -> "تہاڈے سارے پرامپٹ Firebase کلاؤڈ وچ محفوظ رہن گے — موبائل سٹوریج ہمیشہ 100 MB توں گھٹ۔"
        else -> "All prompts, notes, and memory sync directly to Firebase Cloud so local phone storage stays lightweight under 100 MB."
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF05080C), Color(0xFF0B121A), Color(0xFF060A0E))
                    } else {
                        listOf(cs.background, cs.surface, cs.background)
                    }
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (if (isDark) JarvisCyan else cs.primary).copy(alpha = if (isDark) 0.14f else 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.25f),
                        radius = size.minDimension * 0.72f
                    ),
                    radius = size.minDimension * 0.72f,
                    center = Offset(size.width / 2f, size.height * 0.25f)
                )
            }
            .systemBarsPadding()
            .padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Language selector pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("en" to "EN", "ur" to "اردو", "hi" to "हिंदी", "pa" to "پنجابی").forEach { (code, label) ->
                    val active = selectedAuthLang == code
                    Surface(
                        onClick = { selectedAuthLang = code },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) cs.primaryContainer else cs.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(
                            width = if (active) 0.9.dp else 0.6.dp,
                            color = if (active) cs.primary.copy(alpha = 0.68f) else cs.outlineVariant
                        ),
                        modifier = Modifier.testTag("auth_lang_$code")
                    ) {
                        Text(
                            text = label,
                            color = if (active) cs.onPrimaryContainer else cs.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Attached JARVIS brass & cyan arc-reactor emblem
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                if (isDark) JarvisGold else cs.secondary,
                                if (isDark) JarvisCyan else cs.primary,
                                if (isDark) JarvisGold else cs.secondary
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.jarvis_emblem_core),
                    contentDescription = "JARVIS Core Emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "JARVIS",
                color = if (isDark) JarvisGold else cs.secondary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "CLOUD SYNC  •  LIGHTWEIGHT EDITION",
                color = cs.primary,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.4.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                color = cs.surfaceVariant.copy(alpha = if (isDark) 0.72f else 0.92f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.9.dp, cs.outline.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = loginHeadline,
                        color = cs.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = loginSubtitle,
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 19.sp
                    )

                    AuthFeatureRow(
                        icon = Icons.Default.CloudDone,
                        tint = cs.primary,
                        text = "Prompts & chats saved directly to Firebase Cloud"
                    )
                    AuthFeatureRow(
                        icon = Icons.Default.Storage,
                        tint = if (isDark) JarvisGold else cs.secondary,
                        text = "Lightweight local cap (8 MB cache, under 100 MB total)"
                    )
                    AuthFeatureRow(
                        icon = Icons.Default.Psychology,
                        tint = cs.primary,
                        text = "Private personal memory & rules synced securely"
                    )
                    AuthFeatureRow(
                        icon = Icons.Default.Security,
                        tint = if (isDark) JarvisGold else cs.secondary,
                        text = "Per-user Google Sign-In isolation enforced by rules"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (errorMessage != null) {
                Surface(
                    color = JarvisStatusError.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.9.dp, JarvisStatusError.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = JarvisStatusError,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            Button(
                onClick = {
                    if (!isLoading) {
                        scope.launch {
                            isLoading = true
                            errorMessage = null
                            val res = if (onSignInButtonClick != null) {
                                onSignInButtonClick()
                            } else {
                                performInteractiveGoogleSignIn(context)
                            }
                            isLoading = false
                            res.onFailure { err ->
                                if (err !is GetCredentialCancellationException) {
                                    errorMessage = err.localizedMessage
                                        ?: "Google Sign-In failed. Please try again."
                                }
                            }
                        }
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primary,
                    contentColor = if (isDark) JarvisObsidian else Color.White,
                    disabledContainerColor = cs.primary.copy(alpha = 0.45f),
                    disabledContentColor = if (isDark) JarvisObsidian else Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = if (isDark) JarvisObsidian else Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Signing in…",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sign in with Google",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Secured by Firebase Authentication & Google Credential Manager",
                color = JarvisTextDim,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: ImageVector,
    tint: Color,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 12.5.sp
        )
    }
}
