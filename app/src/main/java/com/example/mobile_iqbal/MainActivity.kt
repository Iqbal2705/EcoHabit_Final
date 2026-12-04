
package com.example.mobile_iqbal

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mobile_iqbal.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Memuat gambar dari assets/drawable-main
    private fun loadMainAsset(fileName: String): Bitmap? {
        return try {
            assets.open("drawable-main/$fileName").use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Gagal memuat gambar: $fileName", e)
            null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Mengecek status login
        val sharedPref = getSharedPreferences(
            "user_pref",
            MODE_PRIVATE
        )

        val isLogin = sharedPref.getBoolean("isLogin", false)

        // Jika belum login, kembali ke LoginActivity
        if (!isLogin) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Mengatur system bar
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        // Mengambil data pengguna
        val nama = intent.getStringExtra("nama")
        val umur = intent.getIntExtra("umur", 0)
        val username = sharedPref.getString("username", "Iqbal")

        Log.w("Hasil", "Nama: $nama, Umur: $umur")
        Log.d("MainActivity", "Username: $username")

        // Menampilkan sapaan pengguna
        binding.txtGreeting.text = "Halo, $username! 🌿"

        // Tombol kembali pada Toolbar
        binding.toolbarMain.setNavigationOnClickListener {
            finish()
        }

        // Menu Toolbar
        binding.toolbarMain.setOnMenuItemClickListener { item ->
            when (item.itemId) {

                R.id.action_notification -> {
                    Toast.makeText(
                        this,
                        "Belum ada notifikasi baru",
                        Toast.LENGTH_SHORT
                    ).show()
                    true
                }

                R.id.action_logout -> {
                    tampilkanDialogLogout()
                    true
                }

                else -> false
            }
        }

        // Memuat ikon checklist dari assets
        val gambarSelesai = loadMainAsset("checkbox.png")
        val gambarBelumSelesai = loadMainAsset("unchecked.png")

        // Tampilan awal checklist
        binding.checkTumbler.setImageBitmap(gambarBelumSelesai)
        binding.checkLampu.setImageBitmap(gambarBelumSelesai)
        binding.checkSampah.setImageBitmap(gambarBelumSelesai)

        // Checklist tumbler
        binding.checkTumbler.setOnClickListener {
            val selesai = it.tag != true
            it.tag = selesai

            binding.checkTumbler.setImageBitmap(
                if (selesai) gambarSelesai else gambarBelumSelesai
            )
        }

        // Checklist lampu
        binding.checkLampu.setOnClickListener {
            val selesai = it.tag != true
            it.tag = selesai

            binding.checkLampu.setImageBitmap(
                if (selesai) gambarSelesai else gambarBelumSelesai
            )
        }

        // Checklist pilah sampah
        binding.checkSampah.setOnClickListener {
            val selesai = it.tag != true
            it.tag = selesai

            binding.checkSampah.setImageBitmap(
                if (selesai) gambarSelesai else gambarBelumSelesai
            )
        }

        // Membuka DetailActivity dari kartu Challenge
        binding.cardChallenge.setOnClickListener {
            startActivity(
                Intent(
                    this@MainActivity,
                    DetailActivity::class.java
                )
            )
        }
    }

    // Dialog Logout
    private fun tampilkanDialogLogout() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Logout")
            .setMessage("Apakah kamu yakin ingin keluar?")
            .setNegativeButton("Tidak") { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton("Ya") { _, _ ->

                val sharedPref = getSharedPreferences(
                    "user_pref",
                    MODE_PRIVATE
                )

                // Hanya status login yang dihapus,
                // penanda tutorial tetap disimpan
                sharedPref.edit()
                    .remove("isLogin")
                    .remove("username")
                    .apply()

                val intent = Intent(
                    this@MainActivity,
                    LoginActivity::class.java
                )

                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
                finish()
            }
            .show()
    }
}
