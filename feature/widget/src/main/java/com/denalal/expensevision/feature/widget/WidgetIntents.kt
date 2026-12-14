package com.denalal.expensevision.feature.widget


import android.content.Context
import android.content.Intent

fun scanIntent(context: Context): Intent {
    val intent = context.packageManager
        .getLaunchIntentForPackage(context.packageName)
        ?: Intent()

    intent.putExtra("open_scan", true)
    intent.addFlags(
        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    )
    return intent
}