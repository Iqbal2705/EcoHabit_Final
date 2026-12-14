
package com.example.mobile_iqbal.Home

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mobile_iqbal.Activity.ActivityStore
import com.example.mobile_iqbal.DetailActivity
import com.example.mobile_iqbal.LoginActivity
import com.example.mobile_iqbal.R
import com.example.mobile_iqbal.databinding.FragmentHomeBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.mobile_iqbal.EcoJournal.EcoJournalActivity
import com.example.mobile_iqbal.ReminderReceiver

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // Gambar checklist disiapkan sekali lalu dipakai berulang
    private var gambarSelesai: Bitmap? = null
    private var gambarBelumSelesai: Bitmap? = null

    companion object {
        // Kode checklist yang disimpan pada ActivityStore
        private const val CHECK_TUMBLER = "tumbler"
        private const val CHECK_LAMPU = "lampu"
        private const val CHECK_SAMPAH = "sampah"
    }

    // Memuat gambar dari assets/drawable-main
    private fun loadMainAsset(fileName: String): Bitmap? {
        return try {
            requireContext().assets
                .open("drawable-main/$fileName")
                .use { inputStream ->
                    BitmapFactory.decodeStream(inputStream)
                }
        } catch (e: Exception) {
            Log.e("HomeFragment", "Gagal memuat gambar: $fileName", e)
            null
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireContext().getSharedPreferences(
            "user_pref",
            Context.MODE_PRIVATE
        )

        val username = sharedPref.getString("username", "Iqbal")
        binding.txtGreeting.text = "Halo, $username! 🌿"

        // Memuat ikon aktivitas dari assets/drawable-main
        binding.imgTumbler.setImageBitmap(
            loadMainAsset("tumbler.png")
        )

        binding.imgLampu.setImageBitmap(
            loadMainAsset("light.png")
        )

        binding.imgRecycle.setImageBitmap(
            loadMainAsset("recycle.png")
        )

        // Memuat ikon checklist dari assets/drawable-main
        gambarSelesai = loadMainAsset("checkbox.png")
        gambarBelumSelesai = loadMainAsset("unchecked.png")

        // Menu notifikasi dan logout
        binding.toolbarMain.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_notification -> {
                    tampilkanNotifikasi()
                    true
                }

                R.id.action_logout -> {
                    tampilkanDialogLogout()
                    true
                }

                else -> false
            }
        }

        // Seluruh kartu aktivitas dapat ditekan,
        // tidak hanya ikon checklist-nya
        binding.cardTumbler.setOnClickListener {
            ubahChecklist(CHECK_TUMBLER)
        }

        binding.cardLampu.setOnClickListener {
            ubahChecklist(CHECK_LAMPU)
        }

        binding.cardSampah.setOnClickListener {
            ubahChecklist(CHECK_SAMPAH)
        }

        binding.checkTumbler.setOnClickListener {
            ubahChecklist(CHECK_TUMBLER)
        }

        binding.checkLampu.setOnClickListener {
            ubahChecklist(CHECK_LAMPU)
        }

        binding.checkSampah.setOnClickListener {
            ubahChecklist(CHECK_SAMPAH)
        }

        // Membuka DetailActivity dari kartu Challenge
        binding.cardChallenge.setOnClickListener {
            startActivity(
                Intent(
                    requireContext(),
                    DetailActivity::class.java
                )
            )
        }

        // Membuka halaman Jurnal Hijau
        binding.cardEcoJournal.setOnClickListener {
            startActivity(
                Intent(
                    requireContext(),
                    EcoJournalActivity::class.java
                )
            )
        }
    }

    override fun onResume() {
        super.onResume()

        if (_binding != null) {
            tampilkanChecklist()
            tampilkanLevel()
        }
    }

    // Menyimpan status checklist agar tidak hilang
    // saat berpindah halaman
    private fun ubahChecklist(kode: String) {
        val selesai = ActivityStore.toggleChecklist(
            requireContext(),
            kode
        )

        tampilkanChecklist()
        tampilkanLevel()

        Toast.makeText(
            requireContext(),
            if (selesai)
                "Aktivitas selesai, " +
                        "+${ActivityStore.POIN_PER_AKTIVITAS} poin"
            else
                "Aktivitas dibatalkan, " +
                        "-${ActivityStore.POIN_PER_AKTIVITAS} poin",
            Toast.LENGTH_SHORT
        ).show()
    }

    // Menampilkan status checklist hari ini
    private fun tampilkanChecklist() {
        aturIkonChecklist(binding.checkTumbler, CHECK_TUMBLER)
        aturIkonChecklist(binding.checkLampu, CHECK_LAMPU)
        aturIkonChecklist(binding.checkSampah, CHECK_SAMPAH)

        binding.txtProgressHarian.text =
            "${ActivityStore.jumlahChecklistSelesai(requireContext())}/3 selesai"
    }

    private fun aturIkonChecklist(
        gambar: ImageView,
        kode: String
    ) {
        val selesai = ActivityStore.isChecklistSelesai(
            requireContext(),
            kode
        )

        gambar.setImageBitmap(
            if (selesai) gambarSelesai else gambarBelumSelesai
        )
    }

    // Menampilkan level dan poin yang sudah dikumpulkan
    private fun tampilkanLevel() {
        val context = requireContext()

        val level = ActivityStore.getLevel(context)
        val poinLevel = ActivityStore.getPoinLevel(context)

        binding.txtLevel.text = "🌿 Level $level"
        binding.txtLevelTitle.text = sebutanLevel(level)

        binding.progressLevel.max = ActivityStore.POIN_PER_LEVEL
        binding.progressLevel.progress = poinLevel

        binding.txtXp.text =
            "$poinLevel / ${ActivityStore.POIN_PER_LEVEL} XP"
    }

    // Sebutan pengguna berdasarkan level yang dicapai
    private fun sebutanLevel(level: Int): String {
        return when {
            level <= 1 -> "Pemula Hijau"
            level == 2 -> "Sahabat Lingkungan"
            level == 3 -> "Pecinta Lingkungan"
            level == 4 -> "Penjaga Bumi"
            else -> "Pahlawan Bumi"
        }
    }

    // Notifikasi sederhana berisi sisa aktivitas hari ini
    private fun tampilkanNotifikasi() {
        val selesai = ActivityStore.jumlahChecklistSelesai(
            requireContext()
        )

        val pesan = if (selesai >= 3) {
            "Semua aktivitas hari ini sudah selesai. Hebat!"
        } else {
            "Masih ada ${3 - selesai} aktivitas hari ini."
        }

        Toast.makeText(
            requireContext(),
            pesan,
            Toast.LENGTH_SHORT
        ).show()
    }

    // Dialog Logout
    private fun tampilkanDialogLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Apakah kamu yakin ingin keluar?")
            .setNegativeButton("Tidak") { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton("Ya") { _, _ ->
                val sharedPref = requireContext().getSharedPreferences(
                    "user_pref",
                    Context.MODE_PRIVATE
                )

                // Hanya status login yang dihapus,
                // penanda tutorial tetap disimpan
                sharedPref.edit()
                    .remove("isLogin")
                    .remove("username")
                    .apply()

                ReminderReceiver.batalkan(requireContext())

                val intent = Intent(
                    requireContext(),
                    LoginActivity::class.java
                )

                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
                requireActivity().finish()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
