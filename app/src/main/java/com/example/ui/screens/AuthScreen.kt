package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.platform.attemptAutoSignIn
import com.example.platform.onGoogleSignInClicked
import com.example.ui.components.AnimatedBlobCrewHero
import com.example.ui.theme.AuthSkyTint
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.CozySansFamily
import com.example.ui.theme.ErrorContainerLight
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PlayfulDisplayFamily
import com.example.ui.theme.WarmOffWhite
import com.example.ui.theme.WarmWhite

/**
 * Cheerful, ultra-friendly Auth screen inspired directly by the user's 'moimoi' reference:
 * giant rounded lowercase 'vektor' wordmark + pastel sky-blue blob crew illustration + clean warm sheet.
 */
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthSkyTint)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWide = maxWidth >= 600.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .background(AuthSkyTint)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "vektor",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = PlayfulDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 68.sp,
                            letterSpacing = (-2.4).sp
                        ),
                        color = CharcoalInk
                    )
                    Spacer(Modifier.height(12.dp))
                    AnimatedBlobCrewHero(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(32.dp))
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .background(WarmOffWhite)
                        .verticalScroll(rememberScrollState())
                        .padding(36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 380.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Sign in to get started",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = CozySansFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MutedSlate
                        )
                        FriendlyAuthButtons(
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            onGoogleClick = {
                                errorMessage = null
                                isLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = { isLoading = false; onAuthSuccess() },
                                    onAuthError = { msg -> isLoading = false; errorMessage = msg },
                                    scope = scope,
                                    onAuthCancelled = { isLoading = false }
                                )
                            },
                            onContinueAsGuest = onContinueAsGuest
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Top cheerful pastel sky stage with oversized 'vektor' wordmark + adorable blob crew
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WarmWhite)
                        .padding(top = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "vektor",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = PlayfulDisplayFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 64.sp,
                            lineHeight = 62.sp,
                            letterSpacing = (-2.6).sp
                        ),
                        color = CharcoalInk
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AuthSkyTint)
                    ) {
                        AnimatedBlobCrewHero(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(364.dp)
                        )
                    }
                }

                // Clean cozy off-white sign-in sheet
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(WarmOffWhite)
                        .padding(horizontal = 28.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Sign in to get started",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = CozySansFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        ),
                        color = MutedSlate
                    )

                    FriendlyAuthButtons(
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onGoogleClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = { isLoading = false; onAuthSuccess() },
                                onAuthError = { msg -> isLoading = false; errorMessage = msg },
                                scope = scope,
                                onAuthCancelled = { isLoading = false }
                            )
                        },
                        onContinueAsGuest = onContinueAsGuest
                    )

                    Text(
                        text = stringResource(R.string.guest_mode_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendlyAuthButtons(
    isLoading: Boolean,
    errorMessage: String?,
    onGoogleClick: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AnimatedVisibility(visible = errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ErrorContainerLight)
                    .padding(12.dp)
            ) {
                Text(errorMessage.orEmpty(), style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(50))
                    .background(WarmWhite)
                    .border(1.dp, Color(0xFFE6E4E0), RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = CharcoalInk, strokeWidth = 2.5.dp)
            }
        } else {
            // Pure white rounded pill — matches 'Sign in with Google' in reference
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(50))
                    .background(WarmWhite)
                    .border(1.dp, Color(0xFFE8E6E2), RoundedCornerShape(50))
                    .clickable { onGoogleClick() }
                    .testTag("google_sign_in_button"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "G",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlayfulDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = Color(0xFF4285F4)
                )
                Spacer(Modifier.size(10.dp))
                Text(
                    text = stringResource(R.string.sign_in_google),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = CozySansFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = CharcoalInk
                )
            }
        }

        // Solid dark charcoal pill — matches second button in reference
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(50))
                .background(CharcoalInk)
                .clickable { onContinueAsGuest() }
                .testTag("guest_mode_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.continue_as_guest),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = CozySansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = WarmWhite
            )
        }
    }
}
