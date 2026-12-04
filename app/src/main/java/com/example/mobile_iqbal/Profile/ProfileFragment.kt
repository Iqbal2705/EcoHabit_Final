
package com.example.mobile_iqbal.Profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.mobile_iqbal.Activity.ActivityStore
import com.example.mobile_iqbal.BaseActivity
import com.example.mobile_iqbal.LoginActivity
import com.example.mobile_iqbal.databinding.FragmentProfileBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(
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

        tampilkanDataProfil()

        // Tombol kembali ke Home
        binding.toolbarProfile.setNavigationOnClickListener {
            (activity as? BaseActivity)?.bukaHome()
        }

        // Menu Informasi Akun
        binding.rowInformasiAkun.setOnClickListener {
            tampilkanInformasiAkun()
        }

        // Menu Statistik Saya
        binding.rowStatistikSaya.setOnClickListener {
            tampilkanStatistikSaya()
        }

        // Menu Pencapaian
        binding.rowPencapaian.setOnClickListener {
            tampilkanPencapaian()
        }

        // Menu Keluar
        binding.rowKeluar.setOnClickListener {
            tampilkanDialogKeluar()
        }
    }

    // Menampilkan data akun yang tersimpan
    private fun tampilkanInformasiAkun() {

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Informasi Akun")
            .setMessage(
                "Nama: ${binding.txtProfileName.text}\n" +
                        "Email: ${binding.txtProfileEmail.text}"
            )
            .setPositiveButton("Tutup", null)
            .show()
    }

    // Menampilkan ringkasan poin dan aktivitas pengguna
    private fun tampilkanStatistikSaya() {

        val context = requireContext()

        MaterialAlertDialogBuilder(context)
            .setTitle("Statistik Saya")
            .setMessage(
                "Total poin: ${ActivityStore.getPoin(context)}\n" +
                        "Level: ${ActivityStore.getLevel(context)}\n" +
                        "Aktivitas dicoba: " +
                        "${ActivityStore.getHistory(context).size}\n" +
                        "Aktivitas favorit: " +
                        "${ActivityStore.getFavorites(context).size}"
            )
            .setPositiveButton("Tutup", null)
            .show()
    }

    // Menampilkan pencapaian berdasarkan poin yang terkumpul
    private fun tampilkanPencapaian() {

        val context = requireContext()

        val poin = ActivityStore.getPoin(context)
        val hariChallenge = ActivityStore.getChallengeHari(context)

        val daftar = StringBuilder()

        daftar.append(
            if (poin >= 10) "✓ Aktivitas pertama selesai\n"
            else "• Selesaikan aktivitas pertama\n"
        )

        daftar.append(
            if (poin >= 100) "✓ Mengumpulkan 100 poin\n"
            else "• Kumpulkan 100 poin\n"
        )

        daftar.append(
            if (hariChallenge >= 7) "✓ Challenge mingguan selesai"
            else "• Selesaikan challenge 7 hari"
        )

        MaterialAlertDialogBuilder(context)
            .setTitle("Pencapaian")
            .setMessage(daftar.toString())
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun tampilkanDataProfil() {

        val sharedPref = requireContext()
            .getSharedPreferences("user_pref", Context.MODE_PRIVATE)

        val username = sharedPref.getString(
            "username",
            "Iqbal Alfayyadh"
        )

        val email = sharedPref.getString(
            "email",
            "iqbal@gmail.com"
        )

        binding.txtProfileName.text = username
        binding.txtProfileEmail.text = email
    }

    override fun onResume() {
        super.onResume()

        if (_binding != null) {
            tampilkanDataProfil()
        }
    }

    private fun tampilkanDialogKeluar() {

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Keluar")
            .setMessage("Apakah kamu yakin ingin keluar dari EcoHabit?")
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton("Ya, Keluar") { _, _ ->

                val sharedPref = requireContext()
                    .getSharedPreferences("user_pref", Context.MODE_PRIVATE)

                // Hanya status login yang dihapus,
                // penanda tutorial tetap disimpan
                sharedPref.edit()
                    .remove("isLogin")
                    .remove("username")
                    .apply()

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
