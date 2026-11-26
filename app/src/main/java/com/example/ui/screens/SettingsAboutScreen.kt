package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.model.NoorColorPalette
import com.example.model.NoorFontScale
import com.example.model.NoorThemeMode
import com.example.ui.auth.AuthHelper
import com.example.ui.components.AppShareHelper
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.NoorGoldAccent
import com.example.viewmodel.NoorUserState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAboutScreen(
    userState: NoorUserState,
    onBack: () -> Unit,
    onUpdateSettings: (
        themeMode: NoorThemeMode,
        colorPalette: NoorColorPalette,
        fontScale: NoorFontScale,
        notifications: Boolean,
        methodId: Int,
        reciterId: String
    ) -> Unit,
    onClearLocalCache: () -> Unit,
    onSignedInSuccess: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var authBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val profile = userState.profile
    val currentTheme = userState.themeMode
    val currentPalette = userState.colorPalette
    val currentFontScale = userState.fontScale

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الإعدادات وعن التطبيق") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { AppShareHelper.shareNoorApp(context) },
                        modifier = Modifier.testTag("settings_topbar_share_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "مشاركة التطبيق")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Account & Sync Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Filled.AccountCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (userState.isGuest) "وضع التصفح كزائر" else userState.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (userState.isGuest) {
                                        "بياناتك محفوظة محليًا على الجهاز فقط"
                                    } else {
                                        "متصل بحساب Google • المزامنة السحابية مفعّلة"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (authError != null) {
                            Text(
                                text = authError ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (userState.isGuest) {
                            Button(
                                onClick = {
                                    authBusy = true
                                    authError = null
                                    AuthHelper.onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            authBusy = false
                                            onSignedInSuccess()
                                        },
                                        onAuthError = { msg ->
                                            authBusy = false
                                            authError = msg
                                        },
                                        onAuthCancelled = { authBusy = false },
                                        scope = scope
                                    )
                                },
                                enabled = !authBusy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_google_signin_btn")
                            ) {
                                Text(stringResource(R.string.sign_in_with_google))
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    AuthHelper.signOut(credentialManager, scope, onSignedOut)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_sign_out_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.sign_out))
                            }
                        }
                    }
                }
            }

            // 2. Appearance & Colors Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.ColorLens, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("المظهر والألوان", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        Text("الوضع (فاتح / داكن)", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(NoorThemeMode.entries) { mode ->
                                FilterChip(
                                    selected = currentTheme == mode,
                                    onClick = {
                                        onUpdateSettings(
                                            mode,
                                            currentPalette,
                                            currentFontScale,
                                            profile.prayerNotificationsEnabled,
                                            profile.prayerMethodId.toInt(),
                                            profile.preferredReciterId
                                        )
                                    },
                                    label = { Text(mode.labelAr) }
                                )
                            }
                        }

                        Text("لوحة الألوان", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(NoorColorPalette.entries) { palette ->
                                FilterChip(
                                    selected = currentPalette == palette,
                                    onClick = {
                                        onUpdateSettings(
                                            currentTheme,
                                            palette,
                                            currentFontScale,
                                            profile.prayerNotificationsEnabled,
                                            profile.prayerMethodId.toInt(),
                                            profile.preferredReciterId
                                        )
                                    },
                                    label = { Text(palette.labelAr) }
                                )
                            }
                        }
                    }
                }
            }

            // 3. Font Size Card with Live Preview
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.FormatSize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("حجم الخط العربي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(NoorFontScale.entries) { scaleOption ->
                                FilterChip(
                                    selected = currentFontScale == scaleOption,
                                    onClick = {
                                        onUpdateSettings(
                                            currentTheme,
                                            currentPalette,
                                            scaleOption,
                                            profile.prayerNotificationsEnabled,
                                            profile.prayerMethodId.toInt(),
                                            profile.preferredReciterId
                                        )
                                    },
                                    label = { Text(scaleOption.labelAr) }
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾",
                                fontFamily = AmiriFontFamily,
                                fontSize = (22f * currentFontScale.scaleFactor).sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            )
                        }
                    }
                }
            }

            // 4. Notifications & Privacy Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("التنبيهات والخصوصية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Text("تنبيهات مواقيت الصلاة", style = MaterialTheme.typography.bodyLarge)
                            }
                            Switch(
                                checked = profile.prayerNotificationsEnabled,
                                onCheckedChange = { enabled ->
                                    onUpdateSettings(
                                        currentTheme,
                                        currentPalette,
                                        currentFontScale,
                                        enabled,
                                        profile.prayerMethodId.toInt(),
                                        profile.preferredReciterId
                                    )
                                }
                            )
                        }

                        Text(
                            text = "نحترم خصوصيتك: تُطلب أذونات الموقع أو الإشعارات فقط عند تفعيلها، ولا تُشارك بياناتك الشخصية مع أي جهة خارجية.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedButton(
                            onClick = onClearLocalCache,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مسح البيانات المحلية المؤقتة")
                        }
                    }
                }
            }

            // 5. About the App («عن التطبيق» — محمد صابر محمد)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_app_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_noor_icon_art),
                            contentDescription = "شعار تطبيق نور",
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = stringResource(R.string.about_app_title),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "تطبيق نور الديني الإسلامي — الإصدار 1.0",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = NoorGoldAccent.copy(alpha = 0.22f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${stringResource(R.string.creator_label)}: ${stringResource(R.string.creator_name)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))

                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Filled.Verified,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "المصادر المعتمدة:\n" +
                                    "• القرآن الكريم: نص الرسم العثماني (مجمع الملك فهد / AlQuran Cloud) مع تلاوات قرّاء معتمدين.\n" +
                                    "• الأحاديث النبوية: صحيح البخاري، صحيح مسلم، والأربعون النووية مع بيان المصدر والدرجة.\n" +
                                    "• الأذكار اليومية: حصن المسلم.\n" +
                                    "• مواقيت الصلاة والتقويم: AlAdhan API وتقويم أم القرى.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Button(
                            onClick = { AppShareHelper.shareNoorApp(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("about_share_app_button")
                        ) {
                            Icon(
                                Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("مشاركة تطبيق نور")
                        }
                    }
                }
            }
        }
    }
}
