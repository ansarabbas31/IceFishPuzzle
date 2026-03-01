package com.icefishpuzzle.jfdsr.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.icefishpuzzle.jfdsr.R
import com.icefishpuzzle.jfdsr.game.LevelSelectActivity
import com.icefishpuzzle.jfdsr.util.PrefsManager

class MainMenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_menu)

        val btnPlay: Button = findViewById(R.id.btn_play)
        val btnStatistics: Button = findViewById(R.id.btn_statistics)
        val btnPrivacy: Button = findViewById(R.id.btn_privacy)

        btnPlay.setOnClickListener {
            startActivity(Intent(this, LevelSelectActivity::class.java))
        }

        btnStatistics.setOnClickListener {
            startActivity(Intent(this, StatisticsActivity::class.java))
        }

        btnPrivacy.setOnClickListener {
            val prefsManager = PrefsManager(this)
            val privacyAddress = prefsManager.privacyDestination
            if (!privacyAddress.isNullOrEmpty()) {
                val intent = Intent(this, PrivacyActivity::class.java)
                intent.putExtra("destination", privacyAddress)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Privacy policy not available", Toast.LENGTH_SHORT).show()
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
            }
        })
    }
}
