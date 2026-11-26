package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HadithCatalog
import com.example.model.PrayerTimesData
import com.example.model.UiState
import com.example.ui.components.AppShareHelper
import com.example.ui.components.NoorErrorCard
import com.example.ui.components.NoorLoadingCard
import com.example.ui.components.NoorSectionHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.NoorGoldAccent
import com.example.viewmodel.HijriMonthViewState
import com.example.viewmodel.NoorUserState
import java.util.Calendar

@Composable
fun HomeScreen(
    userState: NoorUserState,
    prayerTimesState: UiState<PrayerTimesData>,
    hijriState: HijriMonthViewState,
    onRetryPrayers: () -> Unit,
    onOpenQuran: () -> Unit,
    onResumeReading: (surahNumber: Int) -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenHadith: () -> Unit,
    onOpenPrayerQibla: () -> Unit,
    onOpenTools: (tabIndex: Int) -> Unit,
    onOpenSearch: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dailyHadith = remember {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        HadithCatalog.curatedHadiths[dayOfYear % HadithCatalog.curatedHadiths.size]
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(26.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_noor_banner),
                    contentDescription = "شعار نور الإسلامي",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF062C22).copy(alpha = 0.88f),
                                    Color(0xFF0A4D3C).copy(alpha = 0.60f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "السلام عليكم، ${userState.displayName}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = hijriState.todaySummaryAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFF6E3B4)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .size(44.dp)
                                .clickable(onClick = onOpenSearch)
                                .testTag("home_search_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "بحث موحد",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = userState.effectiveCityName,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                            if (prayerTimesState is UiState.Success) {
                                Text(
                                    text = "الصلاة القادمة: ${prayerTimesState.data.nextPrayerName} (${prayerTimesState.data.remainingText})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFFFE59E),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Guest Sync Prompt Banner
        if (userState.isGuest) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudUpload,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = "أنت تتصفح كزائر. سجّل بحساب Google لمزامنة علاماتك ووردك.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        TextButton(
                            onClick = onSignInClick,
                            modifier = Modifier.testTag("home_guest_signin_btn")
                        ) {
                            Text("تسجيل")
                        }
                    }
                }
            }
        }

        // 2. Prayer Times Strip
        item {
            NoorSectionHeader(
                title = "مواقيت الصلاة اليوم",
                actionText = "التفاصيل والقبلة",
                onActionClick = onOpenPrayerQibla
            )
            Spacer(modifier = Modifier.height(8.dp))
            when (prayerTimesState) {
                is UiState.Loading -> NoorLoadingCard("جارٍ جلب مواقيت الصلاة...")
                is UiState.Error -> NoorErrorCard(
                    message = prayerTimesState.message,
                    onRetry = onRetryPrayers
                )
                is UiState.Success -> {
                    val data = prayerTimesState.data
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(data.prayers) { p ->
                                    val isNext = p.nameAr == data.nextPrayerName
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isNext) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                        },
                                        modifier = Modifier.width(86.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = p.nameAr,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isNext) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = p.timeFormatted,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isNext) {
                                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                },
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${data.sourceLabel} • ${data.methodName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 3. Resume Reading & Daily Wird Row
        item {
            val profile = userState.profile
            val wird = userState.todayWird
            val completedGoals = listOf(
                wird.quranPagesRead > 0,
                wird.morningAdhkarDone,
                wird.eveningAdhkarDone,
                wird.tasbihCountToday >= 33
            ).count { it }
            val progress = completedGoals / 4f

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Resume Quran Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onResumeReading(profile.lastReadSurah.toInt()) }
                        .testTag("home_resume_quran_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "متابعة قراءة القرآن الكريم",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "سورة ${profile.lastReadSurahName} • آية ${profile.lastReadAyah}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Button(onClick = { onResumeReading(profile.lastReadSurah.toInt()) }) {
                            Text("قراءة")
                        }
                    }
                }

                // Daily Wird Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTools(2) }
                        .testTag("home_wird_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الورد اليومي والإنجازات",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = NoorGoldAccent.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "السلسلة: ${profile.currentStreakDays} يوم",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            WirdStatusChip("صفحات: ${wird.quranPagesRead}", wird.quranPagesRead > 0)
                            WirdStatusChip("الصباح", wird.morningAdhkarDone)
                            WirdStatusChip("المساء", wird.eveningAdhkarDone)
                            WirdStatusChip("تسبيح: ${wird.tasbihCountToday}", wird.tasbihCountToday >= 33)
                        }
                    }
                }
            }
        }

        // 4. Quick Access Grid
        item {
            NoorSectionHeader(title = "أقسام التطبيق")
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "القرآن الكريم",
                        subtitle = "114 سورة • تلاوات",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        onClick = onOpenQuran,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_quran")
                    )
                    QuickActionTile(
                        title = "الأذكار اليومية",
                        subtitle = "الصباح والمساء",
                        icon = Icons.Filled.Favorite,
                        onClick = onOpenAdhkar,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_adhkar")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "الأحاديث النبوية",
                        subtitle = "مصنفة وموثقة",
                        icon = Icons.Filled.AutoStories,
                        onClick = onOpenHadith,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_hadith")
                    )
                    QuickActionTile(
                        title = "الصلاة والقبلة",
                        subtitle = "المواقيت والبوصلة",
                        icon = Icons.Filled.Explore,
                        onClick = onOpenPrayerQibla,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_prayer_qibla")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "السبحة الإلكترونية",
                        subtitle = "عدّاد تفاعلي",
                        icon = Icons.Filled.TouchApp,
                        onClick = { onOpenTools(0) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_tasbih")
                    )
                    QuickActionTile(
                        title = "التقويم الهجري",
                        subtitle = "المناسبات الإسلامية",
                        icon = Icons.Filled.CalendarMonth,
                        onClick = { onOpenTools(1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_hijri")
                    )
                }
            }
        }

        // 5. Verified Hadith of the Day
        item {
            NoorSectionHeader(
                title = "حديث اليوم الموثق",
                actionText = "المزيد",
                onActionClick = onOpenHadith
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FormatQuote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = dailyHadith.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = dailyHadith.text,
                        fontFamily = AmiriFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dailyHadith.source,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = dailyHadith.grade,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 6. Share App Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { AppShareHelper.shareNoorApp(context) }
                    .testTag("home_share_app_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = "مشاركة التطبيق",
                                    tint = MaterialTheme.colorScheme.onSecondary
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "شارك تطبيق «نور» مع من تحب",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "الدال على الخير كفاعله",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Button(
                        onClick = { AppShareHelper.shareNoorApp(context) },
                        modifier = Modifier.testTag("home_share_app_button")
                    ) {
                        Text("مشاركة")
                    }
                }
            }
        }
    }
}

@Composable
private fun WirdStatusChip(label: String, done: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(92.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
