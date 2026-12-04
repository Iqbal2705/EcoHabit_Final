package com.example.mobile_iqbal.Challenge

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mobile_iqbal.Activity.ActivityStore
import com.example.mobile_iqbal.BaseActivity
import com.example.mobile_iqbal.databinding.FragmentChallengeBinding

class ChallengeFragment : Fragment() {

    private var _binding: FragmentChallengeBinding? = null
    private val binding get() = _binding!!

    companion object {
        // Lama challenge berjalan (sesuai target mingguan)
        private const val TARGET_HARI = 7
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChallengeBinding.inflate(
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

        binding.toolbarChallenge.setNavigationOnClickListener {
            (activity as? BaseActivity)?.bukaHome()
        }

        binding.btnSelesaikanChallenge.setOnClickListener {
            selesaikanChallenge()
        }

        tampilkanProgress()
    }

    override fun onResume() {
        super.onResume()

        // Progress dibaca ulang karena statusnya berganti setiap hari
        if (_binding != null) {
            tampilkanProgress()
        }
    }

    private fun selesaikanChallenge() {
        val context = requireContext()

        if (ActivityStore.isChallengeSelesaiHariIni(context)) {
            Toast.makeText(
                context,
                "Challenge hari ini sudah selesai.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val hari = ActivityStore.selesaikanChallenge(
            context,
            TARGET_HARI
        )

        // Menyelesaikan challenge juga menambah poin
        ActivityStore.tambahPoin(
            context,
            ActivityStore.POIN_PER_AKTIVITAS
        )

        tampilkanProgress()

        Toast.makeText(
            context,
            if (hari >= TARGET_HARI)
                "Challenge mingguan selesai. Luar biasa!"
            else
                "Challenge hari ini berhasil diselesaikan!",
            Toast.LENGTH_SHORT
        ).show()
    }

    // Menampilkan progress challenge yang tersimpan
    private fun tampilkanProgress() {
        val context = requireContext()

        val jumlahHari = ActivityStore.getChallengeHari(context)
        val selesaiHariIni =
            ActivityStore.isChallengeSelesaiHariIni(context)

        binding.progressChallenge.max = TARGET_HARI
        binding.progressChallenge.progress = jumlahHari

        binding.txtTargetChallenge.text =
            "$jumlahHari dari $TARGET_HARI Hari"

        // Tombol dinonaktifkan hanya pada hari yang sudah selesai
        if (selesaiHariIni) {
            binding.btnSelesaikanChallenge.text = "✓  Sudah Diselesaikan"
            binding.btnSelesaikanChallenge.isEnabled = false
            binding.btnSelesaikanChallenge.alpha = 0.7f
        } else {
            binding.btnSelesaikanChallenge.text =
                "✓  Tandai Sebagai Selesai"
            binding.btnSelesaikanChallenge.isEnabled = true
            binding.btnSelesaikanChallenge.alpha = 1f
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
