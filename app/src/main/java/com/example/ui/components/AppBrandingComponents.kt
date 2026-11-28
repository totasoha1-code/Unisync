package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppStrings
import com.example.data.LocalizationData
import com.example.ui.theme.BrandIconBlue
import com.example.ui.theme.BrandIconNavy
import com.example.ui.theme.BrandIconPurple
import java.io.File

@Composable
fun UniSyncAppBadgeIcon(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(BrandIconNavy, BrandIconBlue, BrandIconPurple)
                )
            )
            .border(1.2.dp, BrandIconPurple.copy(alpha = 0.65f), shape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_unisync_logo),
            contentDescription = "UniSync Logo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

private val PersonalDevHexagonShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.50f, 0f)
    lineTo(w * 0.94f, h * 0.25f)
    lineTo(w * 0.94f, h * 0.75f)
    lineTo(w * 0.50f, h)
    lineTo(w * 0.06f, h * 0.75f)
    lineTo(w * 0.06f, h * 0.25f)
    close()
}

@Composable
fun PersonalDevSupportBadge(
    size: Dp = 30.dp,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .let { mod ->
                if (contentDescription != null) {
                    mod.semantics { this.contentDescription = contentDescription }
                } else mod
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(PersonalDevHexagonShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0F766E),
                            Color(0xFFD97706),
                            Color(0xFFEA580C)
                        )
                    )
                )
                .border(1.2.dp, Color(0xFFFDE68A), PersonalDevHexagonShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Build,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.50f)
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 1.dp, y = (-1).dp)
                .size(size * 0.36f)
                .clip(CircleShape)
                .background(Color(0xFF111827))
                .border(1.dp, Color(0xFFFBBF24), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color(0xFFFBBF24),
                modifier = Modifier.size(size * 0.22f)
            )
        }
    }
}

@Composable
fun UserAvatarChip(
    profilePhotoUri: String,
    size: Dp = 42.dp,
    showCameraBadge: Boolean = false,
    testTag: String = "single_account_profile_button",
    onClick: () -> Unit
) {
    val containerSize = if (size > 48.dp) size + 8.dp else 48.dp
    val imageModel: Any? = remember(profilePhotoUri) {
        when {
            profilePhotoUri.isBlank() -> null
            profilePhotoUri.startsWith("/") -> File(profilePhotoUri)
            else -> profilePhotoUri
        }
    }
    Box(
        modifier = Modifier
            .size(containerSize)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .size(size)
                .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            if (imageModel != null) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = "Account & Settings",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Account & Settings",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(size * 0.54f)
                    )
                }
            }
        }
        if (showCameraBadge) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "Change profile photo",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CompactUtilityBar(
    languageCode: String,
    onLanguageSelected: (String) -> Unit,
    strings: AppStrings,
    onOpenSupport: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var langExpanded by remember { mutableStateOf(false) }
    val currentLang = remember(languageCode) {
        LocalizationData.languages.firstOrNull { it.code == languageCode } ?: LocalizationData.languages.first()
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onOpenSupport != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenSupport)
                    .testTag("auth_support_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SupportAgent,
                        contentDescription = strings.navSupport,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.navSupport,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            Spacer(Modifier.width(1.dp))
        }

        Box {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { langExpanded = true }
                    .testTag("language_selector_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = strings.language,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = currentLang.nativeName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }

            DropdownMenu(
                expanded = langExpanded,
                onDismissRequest = { langExpanded = false }
            ) {
                LocalizationData.languages.forEach { lang ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${lang.nativeName} (${lang.englishName})",
                                fontWeight = if (lang.code == languageCode) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            langExpanded = false
                            onLanguageSelected(lang.code)
                        }
                    )
                }
            }
        }
    }
}

private const val UNISYNC_WEB_APP_URL = "https://ais-pre-isbbqeadd355xkolrmypce-742946530069.europe-west1.run.app"

private data class PlatformDownloadOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val guide: String,
    val icon: ImageVector
)

@Composable
fun PlatformDownloadsDialog(
    strings: AppStrings? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copiedNotice by remember { mutableStateOf<String?>(null) }

    val platforms = remember(strings) {
        listOf(
            PlatformDownloadOption(
                id = "ios",
                title = strings?.iosPlatformTitle ?: "App Store (iOS / iPadOS)",
                subtitle = if (strings?.isArabic == true) "آيفون وآيباد · Safari أضف للشاشة الرئيسية" else "iPhone & iPad · Safari Add to Home Screen",
                guide = if (strings?.isArabic == true) "افتح UniSync في Safari ثم اضغط مشاركة ← إضافة إلى الشاشة الرئيسية." else "Open UniSync in Safari on iPhone/iPad → tap Share → Add to Home Screen.",
                icon = Icons.Default.PhoneIphone
            ),
            PlatformDownloadOption(
                id = "android",
                title = strings?.androidPlatformTitle ?: "Android (Native App & PWA)",
                subtitle = if (strings?.isArabic == true) "تطبيق أندرويد وتطبيق ويب متكامل PWA" else "Native Android App & Progressive Web App",
                guide = if (strings?.isArabic == true) "يعمل مباشرة على أندرويد أو عبر المتصفح كتطبيق ويب PWA." else "Running natively on Android or installable directly via browser PWA.",
                icon = Icons.Default.Android
            ),
            PlatformDownloadOption(
                id = "windows",
                title = strings?.windowsPlatformTitle ?: "Windows",
                subtitle = if (strings?.isArabic == true) "تطبيق سطح المكتب لويندوز 10 / 11" else "Windows 10 / 11 Desktop App",
                guide = if (strings?.isArabic == true) "افتح UniSync في Edge أو Chrome ثم اختر تثبيت التطبيق من شريط العنوان." else "Open UniSync in Microsoft Edge or Chrome on Windows → click Install App in the address bar.",
                icon = Icons.Default.DesktopWindows
            ),
            PlatformDownloadOption(
                id = "macos",
                title = strings?.macosPlatformTitle ?: "macOS",
                subtitle = if (strings?.isArabic == true) "تطبيق سطح المكتب لـ Mac" else "Mac Desktop & Safari Dock App",
                guide = if (strings?.isArabic == true) "افتح UniSync في Safari (ملف ← إضافة إلى Dock) لتشغيله كتطبيق مستقل." else "Open UniSync in Safari (File → Add to Dock) or Chrome on macOS to run as a standalone desktop app.",
                icon = Icons.Default.LaptopMac
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (strings?.isArabic == true) "تطبيقات UniSync" else "UniSync Apps", style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                platforms.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("download_platform_${item.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(item.icon, contentDescription = item.title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(item.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                            Text(
                                text = item.guide,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(UNISYNC_WEB_APP_URL))
                                        copiedNotice = "${strings?.copiedLabel ?: "Copied"}: ${item.title}"
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings?.copyLinkLabel ?: "Copy Link", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                                TextButton(
                                    onClick = {
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(UNISYNC_WEB_APP_URL))
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            clipboard.setText(AnnotatedString(UNISYNC_WEB_APP_URL))
                                            copiedNotice = strings?.copiedLabel ?: "Link copied"
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.OpenInBrowser, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings?.openLabel ?: "Open", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                if (!copiedNotice.isNullOrBlank()) {
                    Text(
                        text = copiedNotice.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text(strings?.closeLabel ?: "Close") }
        }
    )
}

@Composable
fun WorkspaceTopHeader(
    title: String,
    subtitle: String,
    isOnline: Boolean,
    darkMode: Boolean,
    toggleThemeDescription: String = "Toggle theme",
    onToggleDarkMode: () -> Unit,
    personalDevSupportDescription: String = "Personal Developer Support",
    onOpenPersonalDevSupport: (() -> Unit)? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UniSyncAppBadgeIcon(size = 38.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                if (isOnline) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (onOpenPersonalDevSupport != null) {
                IconButton(
                    onClick = onOpenPersonalDevSupport,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("personal_dev_support_header_button")
                ) {
                    PersonalDevSupportBadge(
                        size = 28.dp,
                        contentDescription = personalDevSupportDescription
                    )
                }
            }

            IconButton(
                onClick = onToggleDarkMode,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("header_dark_mode_button")
            ) {
                Icon(
                    imageVector = if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = toggleThemeDescription,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
