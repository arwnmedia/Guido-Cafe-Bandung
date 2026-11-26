package com.example.ui

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.util.Base64
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.R

object ReportExporter {
    private var activePrintWebView: WebView? = null

    fun loadLogoBase64(context: Context): String? {
        return try {
            context.resources.openRawResource(R.drawable.guido_logo).use { stream ->
                Base64.encodeToString(stream.readBytes(), Base64.NO_WRAP)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun printHtmlReport(activity: Activity, dateStr: String, htmlContent: String) {
        val webView = WebView(activity)
        webView.settings.allowFileAccess = false
        webView.settings.javaScriptEnabled = false
        activePrintWebView = webView

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    ?: return
                val jobName = "Laporan Guido Cafe $dateStr"
                val adapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(
                    jobName,
                    adapter,
                    PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
    }

    fun writeDocToUri(context: Context, uri: Uri, htmlContent: String): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                // UTF-8 BOM + HTML content opens cleanly in Word / WPS
                out.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
                out.write(htmlContent.toByteArray(Charsets.UTF_8))
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}
