package com.gamemate.ai

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private val captureRequest = 4101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            layoutDirection = LinearLayout.LAYOUT_DIRECTION_RTL
            setBackgroundColor(0xFF101820.toInt())
        }

        val title = TextView(this).apply {
            text = "GameMate AI"
            textSize = 30f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "رفيقك الصوتي أثناء اللعب\\nالإصدار التجريبي 0.1"
            textSize = 17f
            setTextColor(0xFFB8C7D9.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 28)
        }
        val testButton = makeButton("اختبار الصوت العراقي") {
            if (ttsReady) {
                tts.speak(
                    "هجمة خطيرة! يمررها للأمام... يا سلام على التسديدة!",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "gm_test"
                )
            } else {
                subtitle.text = "الصوت لم يجهز بعد. انتظر قليلاً."
            }
        }
        val startButton = makeButton("السماح بمراقبة شاشة المباراة") {
            val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            startActivityForResult(manager.createScreenCaptureIntent(), captureRequest)
        }
        val stopButton = makeButton("إيقاف مراقبة الشاشة") {
            stopService(Intent(this, ScreenCaptureService::class.java))
            subtitle.text = "تم طلب إيقاف مراقبة الشاشة."
        }
        val note = TextView(this).apply {
            text = "هذه نسخة تأسيسية: تختبر الصوت وتجهز إذن التقاط الشاشة. التعرف الذكي على أحداث eFootball سيضاف في مرحلة لاحقة."
            textSize = 14f
            setTextColor(0xFFFFD27D.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(testButton)
        layout.addView(startButton)
        layout.addView(stopButton)
        layout.addView(note)
        setContentView(layout)
    }

    private fun makeButton(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 16f
            isAllCaps = false
            setOnClickListener { action() }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 9, 0, 9)
            layoutParams = params
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == captureRequest && resultCode == RESULT_OK && data != null) {
            val serviceIntent = Intent(this, ScreenCaptureService::class.java).apply {
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, resultCode)
                putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, data)
            }
            startForegroundService(serviceIntent)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale("ar", "IQ"))
            ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                       result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
