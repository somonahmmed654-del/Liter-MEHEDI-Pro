package com.litermehedi.pro

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var cameraManager: CameraManager
    private var cameraId: String? = null
    private var isOn = false
    private var runningMode = ""
    private val handler = Handler(Looper.getMainLooper())
    private var pulseOn = false
    private var pulseCount = 0
    private lateinit var status: TextView
    private lateinit var power: Button

    private val bg = Color.rgb(7, 12, 25)
    private val panel = Color.rgb(17, 27, 48)
    private val cyan = Color.rgb(0, 220, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cameraManager = getSystemService(CAMERA_SERVICE) as CameraManager
        cameraId = cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id)
                .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
        buildUi()
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 10)
        }
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(26, 34, 26, 24)
            setBackgroundColor(bg)
        }
        val brand = TextView(this).apply {
            text = "LITER  MEHEDI"
            textSize = 14f
            letterSpacing = .24f
            setTextColor(cyan)
            gravity = Gravity.CENTER
        }
        root.addView(brand, LinearLayout.LayoutParams(-1, 38))
        val title = TextView(this).apply {
            text = "PRO FLASHLIGHT"
            textSize = 27f
            letterSpacing = .08f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(-1, 54))
        status = TextView(this).apply {
            text = "●  READY"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        root.addView(status, LinearLayout.LayoutParams(-1, 40))

        power = Button(this).apply {
            text = "⚡\nTAP TO TURN ON"
            textSize = 20f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(0, 116, 160))
            setOnClickListener { stopModes(); setTorch(!isOn) }
        }
        val powerParams = LinearLayout.LayoutParams(240, 180)
        powerParams.gravity = Gravity.CENTER
        powerParams.topMargin = 26
        powerParams.bottomMargin = 30
        root.addView(power, powerParams)

        val modeTitle = TextView(this).apply {
            text = "LIGHT MODES"
            textSize = 12f
            letterSpacing = .18f
            setTextColor(cyan)
            gravity = Gravity.CENTER
        }
        root.addView(modeTitle, LinearLayout.LayoutParams(-1, 34))

        val sos = makeButton("SOS MODE") { startSos() }
        val strobe = makeButton("STROBE MODE") { startStrobe() }
        val off = makeButton("STOP / ALL OFF") { stopModes(); setTorch(false) }
        root.addView(sos, buttonParams())
        root.addView(strobe, buttonParams())
        root.addView(off, buttonParams())

        val brightnessLabel = TextView(this).apply {
            text = "SCREEN LIGHT  •  adjustable"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        root.addView(brightnessLabel, LinearLayout.LayoutParams(-1, 38))
        val slider = SeekBar(this).apply {
            max = 100
            progress = 80
            progressTintList = android.content.res.ColorStateList.valueOf(cyan)
            thumbTintList = android.content.res.ColorStateList.valueOf(cyan)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                    if (user) window.attributes = window.attributes.apply {
                        screenBrightness = (0.08f + (p / 100f) * 0.92f)
                    }
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        root.addView(slider, LinearLayout.LayoutParams(-1, 48))
        val foot = TextView(this).apply {
            text = "PREMIUM • SIMPLE • POWERFUL\nFlash intensity depends on your phone hardware."
            textSize = 10f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
        }
        val fp = LinearLayout.LayoutParams(-1, 58)
        fp.topMargin = 14
        root.addView(foot, fp)
        setContentView(root)
    }

    private fun buttonParams() = LinearLayout.LayoutParams(-1, 52).apply {
        topMargin = 7
        bottomMargin = 7
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 14f
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(panel)
        setOnClickListener { action() }
    }

    private fun setTorch(on: Boolean) {
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 10)
            return
        }
        val id = cameraId
        if (id == null) {
            Toast.makeText(this, "এই ফোনে LED flash পাওয়া যায়নি", Toast.LENGTH_LONG).show()
            return
        }
        try {
            cameraManager.setTorchMode(id, on)
            isOn = on
            power.text = if (on) "⚡\nTAP TO TURN OFF" else "⚡\nTAP TO TURN ON"
            power.setBackgroundColor(if (on) Color.rgb(0, 155, 180) else Color.rgb(0, 116, 160))
            status.text = if (on) "●  FLASHLIGHT ON" else "●  READY"
            status.setTextColor(if (on) cyan else Color.LTGRAY)
        } catch (e: Exception) {
            Toast.makeText(this, "Flash চালু করা যায়নি: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    private fun stopModes() {
        handler.removeCallbacksAndMessages(null)
        runningMode = ""
        pulseCount = 0
    }

    private fun startStrobe() {
        if (!hasPermission()) return
        stopModes()
        runningMode = "STROBE"
        pulseOn = false
        status.text = "●  STROBE MODE"
        val task = object : Runnable {
            override fun run() {
                if (runningMode != "STROBE") return
                pulseOn = !pulseOn
                setTorch(pulseOn)
                status.text = "●  STROBE MODE"
                handler.postDelayed(this, 250)
            }
        }
        handler.post(task)
    }

    private fun startSos() {
        if (!hasPermission()) return
        stopModes()
        runningMode = "SOS"
        pulseCount = 0
        status.text = "●  SOS MODE"
        // Morse SOS: three short, three long, three short; repeated with pauses.
        val pattern = longArrayOf(180,180,180,500,500,500,180,180,180,900)
        val states = booleanArrayOf(true,false,true,false,true,false,true,false,true,false)
        val task = object : Runnable {
            override fun run() {
                if (runningMode != "SOS") return
                val index = pulseCount % pattern.size
                setTorch(states[index])
                status.text = "●  SOS MODE"
                handler.postDelayed(this, pattern[index])
                pulseCount++
            }
        }
        handler.post(task)
    }

    private fun hasPermission(): Boolean {
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), 10)
            return false
        }
        if (cameraId == null) {
            Toast.makeText(this, "এই ফোনে LED flash নেই", Toast.LENGTH_LONG).show()
            return false
        }
        return true
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 10 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Camera permission granted", Toast.LENGTH_SHORT).show()
        } else if (requestCode == 10) {
            Toast.makeText(this, "Flashlight চালাতে Camera permission প্রয়োজন", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        stopModes()
        try { cameraId?.let { cameraManager.setTorchMode(it, false) } } catch (_: Exception) {}
        super.onDestroy()
    }
}
