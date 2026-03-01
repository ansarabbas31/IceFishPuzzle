package com.icefishpuzzle.jfdsr.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.icefishpuzzle.jfdsr.R
import com.icefishpuzzle.jfdsr.util.NetworkManager
import com.icefishpuzzle.jfdsr.util.PrefsManager

class LauncherActivity : AppCompatActivity() {

    private lateinit var prefsManager: PrefsManager
    private lateinit var networkManager: NetworkManager
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_launcher)

        prefsManager = PrefsManager(this)
        networkManager = NetworkManager(this)

        if (prefsManager.hasToken()) {
            openContentScreen()
        } else {
            fetchFromServer()
        }
    }

    private fun openContentScreen() {
        val address = prefsManager.contentDestination ?: return openMainMenu()
        val intent = Intent(this, FullscreenContentActivity::class.java)
        intent.putExtra("destination", address)
        startActivity(intent)
        finish()
    }

    private fun openMainMenu() {
        val intent = Intent(this, MainMenuActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun fetchFromServer() {
        networkManager.fetchServerResponse { response ->
            handler.post {
                if (response.hasToken && response.token != null && response.contentAddress != null) {
                    prefsManager.authToken = response.token
                    prefsManager.contentDestination = response.contentAddress
                    openContentScreen()
                } else {
                    if (!response.privacyAddress.isNullOrEmpty()) {
                        prefsManager.privacyDestination = response.privacyAddress
                    }
                    openMainMenu()
                }
            }
        }
    }
}
