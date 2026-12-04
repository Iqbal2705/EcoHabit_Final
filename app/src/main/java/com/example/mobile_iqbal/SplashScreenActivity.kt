package com.example.mobile_iqbal

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.mobile_iqbal.Tutorial.TutorialActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashScreenActivity : AppCompatActivity() {

    companion object {
        // Lama tampilan splash screen (milidetik)
        private const val DURASI_SPLASH = 2500L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash_screen)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        lifecycleScope.launch {
            delay(DURASI_SPLASH)

            startActivity(Intent(this@SplashScreenActivity, halamanTujuan()))
            finish()
        }
    }

    // Menentukan halaman berikutnya sesuai status pengguna:
    // tutorial hanya ditampilkan pada pemakaian pertama
    private fun halamanTujuan(): Class<*> {

        val sharedPref = getSharedPreferences(
            "user_pref",
            MODE_PRIVATE
        )

        val sudahTutorial = sharedPref.getBoolean(
            "sudahTutorial",
            false
        )

        val isLogin = sharedPref.getBoolean("isLogin", false)

        return when {
            !sudahTutorial -> TutorialActivity::class.java
            isLogin -> BaseActivity::class.java
            else -> LoginActivity::class.java
        }
    }
}
