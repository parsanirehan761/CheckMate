package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.ui.components.AnnotationNote
import com.example.ui.components.CheckMateLogo
import com.example.ui.components.GridBackground
import com.example.ui.components.PaperPanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.SketchArrow
import com.example.ui.components.SketchButton
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchDivider
import com.example.ui.components.SketchOutlinedButton
import com.example.ui.theme.TaskoraTextStyles
import com.example.ui.theme.TaskoraTheme

@Composable
fun LandingAuthScreen(
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var revealed by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        revealed = true
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    val startGoogleSignIn: () -> Unit = {
        errorMessage = null
        isLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isLoading = false
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isLoading = false
                errorMessage = msg
            },
            scope = scope,
            onAuthCancelled = {
                isLoading = false
            }
        )
    }

    GridBackground(showMajorCrosshairs = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 680.dp)) {
                // Navigation Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CheckMateLogo(size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "CHECKMATE",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TaskoraTheme.colors.inkPrimary
                            )
                            Text(
                                text = "STRATEGY × WORKFLOW",
                                style = TaskoraTextStyles.TechnicalTag,
                                color = TaskoraTheme.colors.inkSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleDarkMode,
                        modifier = Modifier.testTag("landing_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "Toggle Light or Dark mode",
                            tint = TaskoraTheme.colors.inkPrimary
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Hero Headline
                AnimatedVisibility(
                    visible = revealed,
                    enter = fadeIn() + slideInVertically { it / 5 }
                ) {
                    Column {
                        Surface(
                            color = TaskoraTheme.colors.accentBlueSoft,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, TaskoraTheme.colors.accentBlue.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "PLAN BETTER. WORK SMARTER. ACHIEVE MORE.",
                                style = TaskoraTextStyles.TechnicalTag,
                                color = TaskoraTheme.colors.accentBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Your Ideas Deserve\na Better System.",
                            style = MaterialTheme.typography.displayLarge,
                            color = TaskoraTheme.colors.inkPrimary
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Turn scattered thoughts into organized plans. Manage tasks, projects, goals, and your daily workflow in one calm designer-notebook workspace.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TaskoraTheme.colors.inkSecondary
                        )
                        Spacer(Modifier.height(10.dp))
                        AnnotationNote(
                            text = "crafted like graph paper, synced like cloud SaaS →",
                            color = TaskoraTheme.colors.accentOrange
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Primary Auth Action Card
                SketchCard(
                    modifier = Modifier.fillMaxWidth(),
                    showCornerTicks = true,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "OPEN YOUR WORKSPACE",
                            style = TaskoraTextStyles.TechnicalTag,
                            color = TaskoraTheme.colors.accentBlue
                        )
                        Text(
                            text = "Sign in with Google to save and sync your tasks, projects, habits, and focus sessions securely.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TaskoraTheme.colors.inkSecondary
                        )
                        if (errorMessage != null) {
                            Surface(
                                color = TaskoraTheme.colors.accentRedSoft,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, TaskoraTheme.colors.accentRed.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = TaskoraTheme.colors.accentRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = errorMessage!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TaskoraTheme.colors.accentRed
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SketchButton(
                                text = if (isLoading) "Signing in..." else "Start Organizing with Google",
                                onClick = startGoogleSignIn,
                                enabled = !isLoading,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("google_sign_in_button"),
                                leadingIcon = {
                                    if (isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Hand-Drawn Wireframe Hero Illustration
                SketchCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(8.dp),
                    showCornerTicks = true
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_sketch),
                            contentDescription = "Hand-drawn wireframe productivity workspace illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "FIG. 01 — BLUEPRINT OVERVIEW",
                                style = TaskoraTextStyles.TechnicalTag,
                                color = TaskoraTheme.colors.inkSecondary
                            )
                            Text(
                                text = "live sync enabled",
                                style = TaskoraTextStyles.HandwrittenNote.copy(fontSize = androidx.compose.ui.unit.TextUnit(16f, androidx.compose.ui.unit.TextUnitType.Sp)),
                                color = TaskoraTheme.colors.accentGreen
                            )
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))
                SketchDivider()
                Spacer(Modifier.height(24.dp))

                // Core Capabilities Grid
                SectionHeader(
                    indexLabel = "01 / CAPABILITIES",
                    title = "Every workflow on one sheet",
                    annotation = "zero clutter"
                )
                Spacer(Modifier.height(14.dp))

                val features = listOf(
                    Triple("Multi-View Tasks", "List, Kanban, Calendar, Timeline & Table views.", Icons.Outlined.AutoAwesomeMosaic),
                    Triple("Focus Pomodoro", "Drafting hourglass timer with session tracking.", Icons.Outlined.Timer),
                    Triple("Habits & Goals", "Daily streaks and measurable milestone trackers.", Icons.Outlined.TrendingUp),
                    Triple("Calendar & Planner", "Time-block days and map upcoming deadlines.", Icons.Outlined.CalendarMonth),
                    Triple("Team Workspaces", "Role-based boards, invites & live activity feed.", Icons.Outlined.Groups),
                    Triple("Live Analytics", "Completion curves, priority splits & velocity.", Icons.Outlined.CheckBox)
                )

                features.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { (title, desc, icon) ->
                            PaperPanel(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = TaskoraTheme.colors.accentBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TaskoraTheme.colors.inkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TaskoraTheme.colors.inkSecondary,
                                        maxLines = 3
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                Spacer(Modifier.height(16.dp))

                // How It Works
                SectionHeader(indexLabel = "02 / HOW IT WORKS", title = "From sketch to shipped")
                Spacer(Modifier.height(12.dp))
                SketchCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StepBadge("01", "Capture", "Inbox ideas", Modifier.weight(1f))
                        SketchArrow(modifier = Modifier.width(24.dp))
                        StepBadge("02", "Draft", "Plan & prioritize", Modifier.weight(1f))
                        SketchArrow(modifier = Modifier.width(24.dp))
                        StepBadge("03", "Ship", "Focus & review", Modifier.weight(1f))
                    }
                }

                Spacer(Modifier.height(22.dp))

                // Pricing Preview
                SectionHeader(
                    indexLabel = "03 / PLANS",
                    title = "Simple studio pricing",
                    annotation = "demo preview"
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SketchCard(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("SOLO", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.inkSecondary)
                            Text("Free", style = MaterialTheme.typography.headlineMedium, color = TaskoraTheme.colors.inkPrimary)
                            Text("Personal tasks, habits, focus timer & cloud sync.", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                        }
                    }
                    SketchCard(
                        modifier = Modifier.weight(1f),
                        containerColor = TaskoraTheme.colors.accentBlueSoft,
                        borderColor = TaskoraTheme.colors.accentBlue,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("STUDIO", style = TaskoraTextStyles.TechnicalTag, color = TaskoraTheme.colors.accentBlue)
                            Text("$9/mo", style = MaterialTheme.typography.headlineMedium, color = TaskoraTheme.colors.inkPrimary)
                            Text("Shared workspaces, roles, timeline & analytics.", style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                SketchOutlinedButton(
                    text = "Sign in to open CheckMate",
                    onClick = startGoogleSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("footer_sign_in_button"),
                    leadingIcon = {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                )

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "CHECKMATE · Plan Better. Work Smarter. Achieve More.",
                    style = TaskoraTextStyles.TechnicalTag,
                    color = TaskoraTheme.colors.inkSecondary,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun StepBadge(number: String, title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = TaskoraTheme.colors.accentOrangeSoft,
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.dp, TaskoraTheme.colors.accentOrange.copy(alpha = 0.6f))
        ) {
            Text(
                text = number,
                style = TaskoraTextStyles.TechnicalTag,
                color = TaskoraTheme.colors.accentOrange,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = TaskoraTheme.colors.inkPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TaskoraTheme.colors.inkSecondary, maxLines = 1)
    }
}
