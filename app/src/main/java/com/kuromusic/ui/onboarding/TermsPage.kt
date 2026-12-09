package com.kuromusic.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kuromusic.R
import kotlinx.coroutines.flow.first

private val TermsCard = Color(0xFF0C0714)
private val TermsAccent = Color(0xFF9B5CFF)

/** The terms page used inside the welcome flow. */
@Composable
internal fun TermsPage(onAgree: () -> Unit) {
    TermsContent(onAgree = onAgree)
}

/**
 * The same page as a blocking gate, for installs that completed the welcome
 * before the terms existed or that have an older accepted version.
 */
@Composable
internal fun TermsGate(onAccept: () -> Unit) {
    BackHandler { }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0612), Color(0xFF07040C), Color(0xFF12071F)),
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(TermsAccent.copy(alpha = 0.22f), Color.Transparent),
                        radius = 1100f,
                    ),
                ),
        )
        TermsContent(
            onAgree = onAccept,
            modifier = Modifier.systemBarsPadding(),
        )
    }
}

@Composable
private fun TermsContent(
    onAgree: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()
    val read = rememberReadToEnd(scroll)
    var agreed by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 520.dp)
            .padding(horizontal = 24.dp)
            .padding(top = 14.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(R.drawable.kuromusic_estrella),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth(0.46f)
                .height(96.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.terms_title),
            color = Color.White,
            fontSize = 30.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.8).sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(TermsCard),
        ) {
            Text(
                text = stringResource(R.string.terms_body),
                color = Color.White.copy(alpha = 0.76f),
                fontSize = 14.sp,
                lineHeight = 21.sp,
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .padding(horizontal = 22.dp)
                    .padding(top = 22.dp, bottom = 150.dp),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.5f to TermsCard.copy(alpha = 0.92f),
                            1f to TermsCard,
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(top = 12.dp, bottom = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedVisibility(
                    visible = read,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                    exit = fadeOut(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .toggleable(
                                value = agreed,
                                onValueChange = { agreed = it },
                                role = Role.Checkbox,
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = agreed,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(
                                checkedColor = TermsAccent,
                                uncheckedColor = Color.White.copy(alpha = 0.55f),
                                checkmarkColor = Color.White,
                            ),
                        )
                        Text(
                            text = stringResource(R.string.terms_accept),
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onAgree,
                    enabled = read && agreed,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black,
                        disabledContainerColor = Color.White.copy(alpha = 0.12f),
                        disabledContentColor = Color.White.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (read) R.string.terms_continue else R.string.terms_read_first,
                        ),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/**
 * True once the body was scrolled to its end, and stays true if the reader
 * scrolls back up to reread. A page short enough not to scroll counts as read.
 */
@Composable
private fun rememberReadToEnd(scroll: ScrollState): Boolean {
    var read by rememberSaveable { mutableStateOf(false) }
    val slack = with(LocalDensity.current) { 24.dp.roundToPx() }
    LaunchedEffect(scroll) {
        if (read) return@LaunchedEffect
        snapshotFlow {
            scroll.maxValue != Int.MAX_VALUE && scroll.value >= scroll.maxValue - slack
        }.first { it }
        read = true
    }
    return read
}
