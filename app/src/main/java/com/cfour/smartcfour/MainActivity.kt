package com.cfour.smartcfour

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.net.Socket
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView

    private val qrLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            handleQrData(result.contents)
        } else {
            statusText.text = "QR okuma iptal edildi."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0b0d13"))
            setPadding(60, 60, 60, 60)
        }

        val title = TextView(this).apply {
            text = "SmartCfour Mobile"
            textSize = 28f
            setTextColor(Color.parseColor("#a855f7"))
            gravity = Gravity.CENTER
        }

        statusText = TextView(this).apply {
            text = "PC ekranındaki QR kodu okutarak kablosuz bağlanın."
            textSize = 15f
            setTextColor(Color.parseColor("#e2e8f0"))
            gravity = Gravity.CENTER
            setPadding(0, 40, 0, 60)
        }

        val scanBtn = Button(this).apply {
            text = "QR KOD OKUT VE BALAN"
            setBackgroundColor(Color.parseColor("#7c3aed"))
            setTextColor(Color.WHITE)
            setPadding(40, 30, 40, 30)
            setOnClickListener {
                val options = ScanOptions().apply {
                    setPrompt("PC'deki SmartCfour QR kodunu okutun")
                    setBeepEnabled(true)
                    setOrientationLocked(false)
                }
                qrLauncher.launch(options)
            }
        }

        val wirelessBtn = Button(this).apply {
            text = "Geliştirici / Kablosuz Hata Ayıklama Ayarı"
            setBackgroundColor(Color.parseColor("#1e293b"))
            setTextColor(Color.parseColor("#38bdf8"))
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
            }
        }

        val space = TextView(this).apply { height = 30 }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(scanBtn)
        layout.addView(space)
        layout.addView(wirelessBtn)
        setContentView(layout)
    }

    private fun handleQrData(data: String) {
        val parts = data.split("|")
        if (parts.size >= 3 && parts[0] == "SMARTCFOUR_PAIR") {
            val pcIp = parts[1]
            statusText.text = "PC ($pcIp) ile eşleşiliyor..."
            thread {
                try {
                    val socket = Socket(pcIp, 9876)
                    val response = socket.getInputStream().bufferedReader().readLine()
                    socket.close()
                    runOnUiThread {
                        statusText.text = "Eşleşme Başarılı! ($response)\nEkran PC'ye aktarılıyor..."
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        statusText.text = "Bağlantı Hatası: ${e.message}\nPC ve telefonun aynı Wi-Fi ağında olduğundan emin olun."
                    }
                }
            }
        } else {
            statusText.text = "Geçersiz SmartCfour QR Kodu!"
        }
    }
}
