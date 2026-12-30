package com.example.pirlometro

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.R

object AppLinks {
  const val SALOTTO_DEI_LIBRI_URL =
    "https://sites.google.com/view/ilsalottodeilibri/home-page?authuser=1"
  const val DONATIONS_PAYPAL_URL = "https://www.paypal.com/paypalme/damynisoli"
  const val UPDATES_DRIVE_URL =
    "https://drive.google.com/drive/folders/18Y1GD5MsDlWz9N_p70YRppNXtYsZ0cXh?usp=drive_link"

  fun openExternalUrl(context: Context, rawUrl: String): Boolean {
    val uri = runCatching { Uri.parse(rawUrl) }.getOrNull() ?: return false
    if (uri.scheme != "https" && uri.scheme != "http") return false
    val intent =
      Intent(Intent.ACTION_VIEW, uri).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return runCatching {
        context.startActivity(intent)
        true
      }
      .getOrElse {
        Toast.makeText(context, context.getString(R.string.browser_error), Toast.LENGTH_SHORT).show()
        false
      }
  }
}
