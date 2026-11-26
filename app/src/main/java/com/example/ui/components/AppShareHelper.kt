package com.example.ui.components

import android.content.Context
import android.content.Intent

object AppShareHelper {
    fun shareNoorApp(context: Context) {
        val shareText = buildString {
            append("أنصحك بتجربة تطبيق «نور» الديني الإسلامي المتكامل:\n")
            append("• القرآن الكريم كاملًا مع تلاوات قرّاء متعددين\n")
            append("• الأذكار اليومية والأحاديث النبوية الموثقة\n")
            append("• مواقيت الصلاة، اتجاه القبلة، السبحة الإلكترونية، والتقويم الهجري\n\n")
            append("صاحب فكرة التطبيق: محمد صابر محمد\n")
            append("https://play.google.com/store/apps/details?id=${context.packageName}")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "تطبيق نور الإسلامي")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(sendIntent, "مشاركة تطبيق نور"))
    }
}
