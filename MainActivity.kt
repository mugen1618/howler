package com.example.howlerprank

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private lateinit var webView: WebView
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingMessage: String? = null

    inner class AndroidTtsBridge {
        @JavascriptInterface
        fun speak(message: String) {
            runOnUiThread {
                val text = message.take(180).trim()
                if (text.isEmpty()) return@runOnUiThread
                if (ttsReady) {
                    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "howler-message")
                } else {
                    pendingMessage = text
                }
            }
        }

        @JavascriptInterface
        fun stop() { runOnUiThread { tts?.stop() } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        webView = WebView(this)
        setContentView(webView)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        webView.webViewClient = WebViewClient()
        webView.addJavascriptInterface(AndroidTtsBridge(), "AndroidTTS")
        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.forLanguageTag("el-GR"))
            ttsReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
            if (!ttsReady) {
                tts?.setLanguage(Locale.getDefault())
                ttsReady = true
            }
            tts?.setPitch(0.65f)
            tts?.setSpeechRate(0.85f)
            pendingMessage?.let {
                tts?.speak(it, TextToSpeech.QUEUE_FLUSH, null, "howler-message")
                pendingMessage = null
            }
        }
    }

    override fun onDestroy() {
        webView.removeJavascriptInterface("AndroidTTS")
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
