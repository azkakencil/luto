package com.example.ui.screens

import android.net.Uri
import com.example.BuildConfig
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppThemeMode
import com.example.data.local.UserPreferences
import com.example.ui.AdminSessionState
import com.example.ui.adaptive.LocalLutWindowInfo
import com.example.ui.strings.AppLanguage
import com.example.ui.strings.LutStrings
import com.example.ui.theme.GlassEffectMode
import com.example.ui.theme.GlassRimGradient
import com.example.ui.theme.GlassRimGradientDark
import com.example.ui.theme.IosDarkGlassTint
import com.example.ui.theme.LabBlue
import com.example.ui.theme.LabBlueDark
import com.example.ui.theme.LabCoral
import com.example.ui.theme.LabInkPrimary
import com.example.ui.theme.LabInkSecondary
import com.example.ui.theme.LabOutline
import com.example.ui.theme.LabViolet
import com.example.ui.theme.LocalIsDarkMode
import com.example.ui.theme.PrimaryLabGradient

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    cacheSizeBytes: Long,
    strings: LutStrings,
    adminSession: AdminSessionState,
    onBack: () -> Unit,
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    onLanguageChange: (AppLanguage) -> Unit,
    onGlassModeChange: (GlassEffectMode) -> Unit,
    onReduceMotionChange: (Boolean) -> Unit,
    onHighQualityChange: (Boolean) -> Unit,
    onExportFolderPicked: (Uri, String) -> Unit,
    onClearCache: () -> Unit,
    onVerifyAdminCode: (String) -> Boolean,
    onClearAdminError: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    showBackButton: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
) {
    if (showBackButton) {
        BackHandler { onBack() }
    }

    val isDark = LocalIsDarkMode.current
    val isId = prefs.language == AppLanguage.ID
    val inkPrimary = if (isDark) Color(0xFFF5F7FC) else LabInkPrimary
    val inkSecondary = if (isDark) Color(0xFF9EA9BF) else LabInkSecondary
    val cardBg = if (isDark) IosDarkGlassTint.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.74f)
    val cardBorder = if (isDark) Color(0x30FFFFFF) else Color(0xA6FFFFFF)
    val rimBrush = if (isDark) GlassRimGradientDark else GlassRimGradient
    val accentBg = if (isDark) LabBlueDark else LabBlue
    val accentFg = Color.White
    val dialogBg = if (isDark) Color(0xF0181C26) else Color(0xF5FFFFFF)

    var showAdminDialog by remember { mutableStateOf(false) }
    var codeInput by remember { mutableStateOf("") }
    var showLicensesDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            onExportFolderPicked(uri, uri.lastPathSegment ?: "Folder Pilihan")
        }
    }

    val windowInfo = LocalLutWindowInfo.current
    val isUltraCompact = windowInfo.widthDp < 340.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header with Admin button at top-right (code: S)
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showBackButton) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = inkPrimary)
                        }
                    }
                    Text(
                        if (showBackButton) strings.settingsTitle else strings.navProfile,
                        style = MaterialTheme.typography.headlineMedium,
                        color = inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    onClick = {
                        if (adminSession.isUnlocked) onOpenAdminPanel()
                        else {
                            onClearAdminError()
                            codeInput = ""
                            showAdminDialog = true
                        }
                    },
                    shape = CircleShape,
                    color = LabViolet.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, LabViolet.copy(alpha = 0.4f)),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("settings_admin_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = LabViolet, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.adminButton, style = MaterialTheme.typography.labelLarge, color = LabViolet, maxLines = 1)
                    }
                }
            }
        }

        // User / Creator Profile Summary Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = cardBg,
                border = BorderStroke(1.dp, rimBrush)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(PrimaryLabGradient, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = adminSession.cloudUserEmail ?: if (isId) "Kreator LutStudio" else "LutStudio Creator",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (adminSession.cloudUserEmail != null) {
                                if (isId) "Akun Google Admin Terhubung" else "Google Admin Connected"
                            } else {
                                "Create. Grade. Transform. · SmartGadget"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Theme Mode (Light / Dark)
        item {
            SettingCard(title = if (isId) "Tema Tampilan" else "Appearance") {
                Surface(
                    shape = CircleShape,
                    color = if (isDark) Color(0x33FFFFFF).copy(alpha = 0.10f) else Color(0x100A0E17),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val lightSelected = prefs.themeMode == AppThemeMode.LIGHT
                        val darkSelected = prefs.themeMode == AppThemeMode.DARK
                        Surface(
                            onClick = { onThemeModeChange(AppThemeMode.LIGHT) },
                            shape = CircleShape,
                            color = if (lightSelected) accentBg else Color.Transparent,
                            border = if (lightSelected) BorderStroke(0.8.dp, Color(0x55FFFFFF)) else null,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_theme_light")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Rounded.LightMode,
                                    contentDescription = null,
                                    tint = if (lightSelected) accentFg else inkPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isId) "Terang" else "Light",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (lightSelected) accentFg else inkPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                        Surface(
                            onClick = { onThemeModeChange(AppThemeMode.DARK) },
                            shape = CircleShape,
                            color = if (darkSelected) accentBg else Color.Transparent,
                            border = if (darkSelected) BorderStroke(0.8.dp, Color(0x55FFFFFF)) else null,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_theme_dark")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Rounded.DarkMode,
                                    contentDescription = null,
                                    tint = if (darkSelected) accentFg else inkPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isId) "Gelap" else "Dark",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (darkSelected) accentFg else inkPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Language
        item {
            SettingCard(title = strings.settingsLanguage) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = prefs.language == AppLanguage.ID,
                        onClick = { onLanguageChange(AppLanguage.ID) },
                        label = { Text("Bahasa Indonesia", maxLines = 1) },
                        shape = CircleShape
                    )
                    FilterChip(
                        selected = prefs.language == AppLanguage.EN,
                        onClick = { onLanguageChange(AppLanguage.EN) },
                        label = { Text("English", maxLines = 1) },
                        shape = CircleShape
                    )
                }
            }
        }

        // Glass Effect
        item {
            SettingCard(title = strings.settingsGlassEffect) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = prefs.glassMode == GlassEffectMode.FULL,
                        onClick = { onGlassModeChange(GlassEffectMode.FULL) },
                        label = { Text(strings.glassFull, maxLines = 1) },
                        shape = CircleShape
                    )
                    FilterChip(
                        selected = prefs.glassMode == GlassEffectMode.LIGHT,
                        onClick = { onGlassModeChange(GlassEffectMode.LIGHT) },
                        label = { Text(strings.glassLight, maxLines = 1) },
                        shape = CircleShape
                    )
                    FilterChip(
                        selected = prefs.glassMode == GlassEffectMode.OFF,
                        onClick = { onGlassModeChange(GlassEffectMode.OFF) },
                        label = { Text(strings.glassOff, maxLines = 1) },
                        shape = CircleShape
                    )
                }
            }
        }

        // Export Folder & Preview Quality & Motion
        item {
            SettingCard(title = strings.settingsExportFolder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(prefs.exportFolderLabel, style = MaterialTheme.typography.bodyMedium, color = inkSecondary, modifier = Modifier.weight(1f))
                    TextButton(onClick = { folderLauncher.launch(null) }) { Text(if (isId) "Ubah" else "Change", color = inkPrimary) }
                }
            }
        }

        item {
            SettingCard(title = strings.settingsPreviewQuality) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = !prefs.highQualityPreview,
                        onClick = { onHighQualityChange(false) },
                        label = { Text(strings.qualityProxy, maxLines = 1) },
                        shape = CircleShape
                    )
                    FilterChip(
                        selected = prefs.highQualityPreview,
                        onClick = { onHighQualityChange(true) },
                        label = { Text(strings.qualityHigh, maxLines = 1) },
                        shape = CircleShape
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        strings.settingsReduceMotion,
                        style = MaterialTheme.typography.titleMedium,
                        color = inkPrimary,
                        modifier = Modifier.weight(1f).padding(end = 12.dp)
                    )
                    Switch(checked = prefs.reduceMotion, onCheckedChange = onReduceMotionChange)
                }
            }
        }

        // Cache + Licenses + Privacy
        item {
            OutlinedButton(
                onClick = onClearCache,
                shape = CircleShape,
                border = BorderStroke(1.dp, accentBg.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
            ) {
                Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = inkPrimary)
                Spacer(Modifier.width(8.dp))
                Text(
                    "${strings.settingsClearCache} (${(cacheSizeBytes / 1024L).coerceAtLeast(0L)} KB)",
                    color = inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        item {
            if (isUltraCompact) {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showLicensesDialog = true },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, accentBg.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(strings.settingsLicenses, color = inkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { showPrivacyDialog = true },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, accentBg.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(strings.settingsPrivacy, color = inkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { showLicensesDialog = true },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, accentBg.copy(alpha = 0.35f)),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text(strings.settingsLicenses, color = inkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { showPrivacyDialog = true },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, accentBg.copy(alpha = 0.35f)),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text(strings.settingsPrivacy, color = inkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { showAboutDialog = true },
                shape = CircleShape,
                border = BorderStroke(1.dp, accentBg.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("settings_about_button")
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = inkPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.settingsAbout, color = inkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
    }

    // Frosted Glass Admin Code Dialog (code: S)
    if (showAdminDialog) {
        AlertDialog(
            onDismissRequest = { showAdminDialog = false },
            containerColor = dialogBg,
            shape = RoundedCornerShape(30.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(PrimaryLabGradient, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
            },
            title = {
                Text(
                    strings.adminCodeTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = inkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isId)
                            "Masukkan kode sesi admin untuk mengelola katalog LUT & publikasi cloud."
                        else "Enter the admin session code to manage the LUT catalog & cloud sync.",
                        style = MaterialTheme.typography.bodySmall,
                        color = inkSecondary
                    )
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { codeInput = it },
                        label = { Text(strings.adminCodeHint) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LabViolet,
                            unfocusedBorderColor = if (isDark) cardBorder else LabOutline,
                            focusedContainerColor = cardBg,
                            unfocusedContainerColor = cardBg,
                            focusedTextColor = inkPrimary,
                            unfocusedTextColor = inkPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_code_input")
                    )
                    if (adminSession.errorText != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LabCoral.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, LabCoral.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = LabCoral, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(adminSession.errorText, style = MaterialTheme.typography.labelMedium, color = LabCoral)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onVerifyAdminCode(codeInput)) {
                            showAdminDialog = false
                            onOpenAdminPanel()
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = accentBg, contentColor = accentFg),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_unlock_confirm_button")
                ) { Text(strings.adminEnter, color = accentFg) }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAdminDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text(strings.cancel, color = inkSecondary) }
            }
        )
    }

    if (showLicensesDialog) {
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            title = { Text(strings.settingsLicenses) },
            text = {
                Text(
                    "Seluruh 28 LUT bawaan LutStudio dibuat secara prosedural orisinal oleh LutStudio Lab (CC0 / bebas distribusi). Font: Space Grotesk & Inter (SIL OFL 1.1). Foto sampel dibuat khusus sebagai aset referensi lokal.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = { TextButton(onClick = { showLicensesDialog = false }) { Text("OK") } }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(strings.settingsPrivacy) },
            text = {
                Text(
                    "Foto dan video Anda diproses 100% di perangkat menggunakan CPU/GPU lokal dan tidak pernah diunggah ke server. Tidak ada pelacakan iklan atau izin penyimpanan penuh. Login Google hanya dipakai opsional oleh admin untuk sinkronisasi katalog cloud.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("OK") } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = dialogBg,
            shape = RoundedCornerShape(30.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(PrimaryLabGradient, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
            },
            title = {
                Text(
                    text = if (isId) "Tentang LutStudio" else "About LutStudio",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = inkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isId)
                            "Pustaka koleksi LUT dan laboratorium warna real-time untuk kreator SmoothCam."
                        else "LUT library and real-time color grading lab for SmoothCam creators.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = inkSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = LabBlue.copy(alpha = if (isDark) 0.16f else 0.08f),
                        border = BorderStroke(1.dp, LabBlue.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isId) "Pembuat" else "Creator",
                                style = MaterialTheme.typography.labelMedium,
                                color = inkSecondary
                            )
                            Text(
                                text = "SmartGadget",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = LabBlue
                            )
                        }
                    }
                    Text(
                        text = "${strings.version} v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelMedium,
                        color = inkSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = accentBg, contentColor = accentFg),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("OK", color = accentFg)
                }
            }
        )
    }
}

@Composable
private fun SettingCard(title: String, content: @Composable () -> Unit) {
    val isDark = LocalIsDarkMode.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = if (isDark) IosDarkGlassTint.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.74f),
        border = BorderStroke(
            width = 1.dp,
            brush = if (isDark) GlassRimGradientDark else GlassRimGradient
        )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (isDark) Color(0xFFF5F7FC) else LabInkPrimary
            )
            content()
        }
    }
}

