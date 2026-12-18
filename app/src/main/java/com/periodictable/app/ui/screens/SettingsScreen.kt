package com.periodictable.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.ViewQuilt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.periodictable.app.data.PlatformStrings
import com.periodictable.app.data.SettingsStrings
import com.periodictable.app.model.LanguageOption
import com.periodictable.app.model.NavPosition
import com.periodictable.app.model.ScientificMetadata
import com.periodictable.app.model.StartupDestination
import com.periodictable.app.model.UiStrings
import com.periodictable.app.ui.auth.GoogleSignInButton
import com.periodictable.app.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    isDark: Boolean,
    currentLanguage: LanguageOption,
    startupDestination: StartupDestination,
    navPosition: NavPosition,
    ui: UiStrings,
    settingsUi: SettingsStrings,
    platformUi: PlatformStrings,
    scientificMetadata: ScientificMetadata,
    signedInDisplayName: String?,
    signedInEmail: String?,
    isAuthBusy: Boolean,
    authError: String?,
    syncError: String?,
    onGoogleSignIn: () -> Unit,
    onGoogleSignOut: () -> Unit,
    onBack: () -> Unit,
    onSelectDarkTheme: (Boolean) -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onSelectStartupDestination: (StartupDestination) -> Unit,
    onSelectNavPosition: (NavPosition) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = ui.close,
                        )
                    }
                },
                title = {
                    Text(
                        text = settingsUi.settingsTitle,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // 0. Account & Cloud Sync
                SettingsSectionBlock(
                    icon = if (signedInDisplayName != null) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                    title = platformUi.accountSyncSection,
                    subtitle = platformUi.accountSyncSubtitle,
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (signedInDisplayName != null) {
                                Text(
                                    text = signedInDisplayName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (!signedInEmail.isNullOrBlank()) {
                                    Text(
                                        text = signedInEmail,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = platformUi.syncStatusConnected,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (!syncError.isNullOrBlank()) {
                                    Text(
                                        text = syncError,
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                                OutlinedButton(
                                    onClick = onGoogleSignOut,
                                    enabled = !isAuthBusy,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("google_sign_out_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                                    Text(platformUi.signOut)
                                }
                            } else {
                                Text(
                                    text = platformUi.syncStatusOffline,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (!authError.isNullOrBlank()) {
                                    Text(
                                        text = authError,
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                                GoogleSignInButton(
                                    label = platformUi.signInWithGoogle,
                                    isLoading = isAuthBusy,
                                    onClick = onGoogleSignIn,
                                )
                            }
                        }
                    }
                }

                // 1. Appearance (Light / Dark)
                SettingsSectionBlock(
                    icon = Icons.Filled.Palette,
                    title = settingsUi.appearanceSection,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ThemeOptionCard(
                            label = ui.lightMode,
                            icon = Icons.Filled.LightMode,
                            selected = !isDark,
                            onClick = { onSelectDarkTheme(false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_theme_light"),
                        )
                        ThemeOptionCard(
                            label = ui.darkMode,
                            icon = Icons.Filled.DarkMode,
                            selected = isDark,
                            onClick = { onSelectDarkTheme(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_theme_dark"),
                        )
                    }
                }

                // 2. Language
                SettingsSectionBlock(
                    icon = Icons.Filled.Language,
                    title = settingsUi.languageSection,
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenLanguagePicker)
                            .testTag("settings_language_picker"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        text = currentLanguage.shortCode,
                                        fontSize = 12.sp,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                                Text(
                                    text = currentLanguage.nativeName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // 3. Startup Screen
                SettingsSectionBlock(
                    icon = Icons.Filled.PlayCircleOutline,
                    title = settingsUi.startupSection,
                    subtitle = settingsUi.startupSubtitle,
                ) {
                    val startupOptions = listOf(
                        Triple(StartupDestination.TABLE, ui.tableView, Icons.Filled.TableChart),
                        Triple(StartupDestination.CARDS, ui.gridView, Icons.Filled.GridView),
                        Triple(StartupDestination.TRENDS, platformUi.navTrends, Icons.Filled.TrendingUp),
                        Triple(StartupDestination.COMPARE, ui.compareView, Icons.AutoMirrored.Filled.CompareArrows),
                        Triple(StartupDestination.LEARN, platformUi.navLearn, Icons.Filled.School),
                        Triple(StartupDestination.LAST_OPENED, settingsUi.continueLastLabel, Icons.Filled.History),
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            startupOptions.forEachIndexed { idx, (dest, label, icon) ->
                                if (idx > 0) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                                }
                                val isSelected = startupDestination == dest
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clickable { onSelectStartupDestination(dest) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                        .testTag("settings_startup_${dest.name.lowercase()}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = label,
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (dest == StartupDestination.LAST_OPENED) {
                                            Text(
                                                text = settingsUi.continueLastHint,
                                                fontSize = 11.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = null,
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Navigation Bar Position
                SettingsSectionBlock(
                    icon = Icons.Filled.ViewQuilt,
                    title = settingsUi.navPositionSection,
                    subtitle = settingsUi.navPositionSubtitle,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            NavPositionCard(
                                position = NavPosition.TOP,
                                label = settingsUi.posTop,
                                selected = navPosition == NavPosition.TOP,
                                onClick = { onSelectNavPosition(NavPosition.TOP) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_nav_top"),
                            )
                            NavPositionCard(
                                position = NavPosition.BOTTOM,
                                label = settingsUi.posBottom,
                                selected = navPosition == NavPosition.BOTTOM,
                                onClick = { onSelectNavPosition(NavPosition.BOTTOM) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_nav_bottom"),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            NavPositionCard(
                                position = NavPosition.RIGHT,
                                label = settingsUi.posRight,
                                selected = navPosition == NavPosition.RIGHT,
                                onClick = { onSelectNavPosition(NavPosition.RIGHT) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_nav_right"),
                            )
                            NavPositionCard(
                                position = NavPosition.LEFT,
                                label = settingsUi.posLeft,
                                selected = navPosition == NavPosition.LEFT,
                                onClick = { onSelectNavPosition(NavPosition.LEFT) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_nav_left"),
                            )
                        }
                    }
                }

                // 5. Scientific Data Integrity & Sources
                if (scientificMetadata.sources.isNotEmpty()) {
                    SettingsSectionBlock(
                        icon = Icons.Filled.VerifiedUser,
                        title = platformUi.dataSourcesTitle,
                        subtitle = scientificMetadata.standardConditions,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                scientificMetadata.sources.forEach { src ->
                                    Text(
                                        text = "• ${src.name} (${src.id}): ${src.scope}",
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionBlock(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        content()
    }
}

@Composable
private fun ThemeOptionCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun NavPositionCard(
    position: NavPosition,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NavPositionMiniPreview(position = position, selected = selected)
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun NavPositionMiniPreview(
    position: NavPosition,
    selected: Boolean,
) {
    val barColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    }
    val frameBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    val frameBorder = if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .size(width = 34.dp, height = 38.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(frameBg)
                .border(1.dp, frameBorder, RoundedCornerShape(6.dp))
                .padding(3.dp),
        ) {
            when (position) {
                NavPosition.TOP -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .align(Alignment.TopCenter)
                            .clip(RoundedCornerShape(3.dp))
                            .background(barColor)
                    )
                }
                NavPosition.BOTTOM -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .align(Alignment.BottomCenter)
                            .clip(RoundedCornerShape(3.dp))
                            .background(barColor)
                    )
                }
                NavPosition.LEFT -> {
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .fillMaxHeight()
                            .align(Alignment.CenterStart)
                            .clip(RoundedCornerShape(3.dp))
                            .background(barColor)
                    )
                }
                NavPosition.RIGHT -> {
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .fillMaxHeight()
                            .align(Alignment.CenterEnd)
                            .clip(RoundedCornerShape(3.dp))
                            .background(barColor)
                    )
                }
            }
        }
    }
}
