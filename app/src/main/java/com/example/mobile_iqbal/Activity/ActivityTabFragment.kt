
package com.example.mobile_iqbal.Activity

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.mobile_iqbal.Adapter.ActivityModel
import com.example.mobile_iqbal.Adapter.ActivityRecyclerAdapter
import com.example.mobile_iqbal.databinding.FragmentActivityTabBinding

class ActivityTabFragment : Fragment() {

    private var _binding: FragmentActivityTabBinding? = null
    private val binding get() = _binding!!

    private var jenisTab = TAB_JELAJAHI
    private var kategoriAktif = "Semua"

    private var dataTampil = listOf<ActivityModel>()

    // Adapter dibuat satu kali, isinya diperbarui saat data berubah
    private var adapter: ActivityRecyclerAdapter? = null

    companion object {
        private const val ARG_TAB = "jenis_tab"

        const val TAB_JELAJAHI = 0
        const val TAB_FAVORIT = 1
        const val TAB_RIWAYAT = 2

        fun newInstance(jenis: Int): ActivityTabFragment {
            return ActivityTabFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_TAB, jenis)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        jenisTab = arguments?.getInt(ARG_TAB) ?: TAB_JELAJAHI
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentActivityTabBinding.inflate(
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

        // ChipGroup hanya digunakan pada tab Jelajahi
        binding.scrollKategori.visibility =
            if (jenisTab == TAB_JELAJAHI) View.VISIBLE
            else View.GONE

        binding.rvActivity.layoutManager =
            GridLayoutManager(requireContext(), 2)

        // Jumlah data tetap, sehingga RecyclerView dapat dioptimalkan
        binding.rvActivity.setHasFixedSize(true)

        adapter = ActivityRecyclerAdapter(
            requireContext(),
            emptyList(),
            onItemClick = { aktivitas ->
                selesaikanAktivitas(aktivitas)
            },
            onItemLongClick = { aktivitas ->
                ubahFavorit(aktivitas)
            }
        )

        binding.rvActivity.adapter = adapter

        if (jenisTab == TAB_JELAJAHI) {
            aturChipGroup()
        }

        tampilkanData()
    }

    private fun aturChipGroup() {
        binding.chipGroupKategori.setOnCheckedChangeListener {
                _, checkedId ->

            kategoriAktif = when (checkedId) {
                binding.chipSemua.id -> "Semua"
                binding.chipSampah.id -> "Sampah"
                binding.chipEnergi.id -> "Energi"
                binding.chipAir.id -> "Air"
                binding.chipTransportasi.id -> "Transportasi"
                binding.chipKebiasaanHijau.id -> "Kebiasaan Hijau"
                else -> return@setOnCheckedChangeListener
            }

            tampilkanData()
        }

        binding.chipSemua.isChecked = true
    }

    // Menyimpan aktivitas ke riwayat dan menambah poin
    // hanya pada saat aktivitas pertama kali diselesaikan
    private fun selesaikanAktivitas(aktivitas: ActivityModel) {
        val context = requireContext()

        val pertamaKali =
            aktivitas.nama !in ActivityStore.getHistory(context)

        ActivityStore.addHistory(context, aktivitas.nama)

        if (pertamaKali) {
            ActivityStore.tambahPoin(
                context,
                ActivityStore.POIN_PER_AKTIVITAS
            )

            Toast.makeText(
                context,
                "${aktivitas.nama} selesai, " +
                        "+${ActivityStore.POIN_PER_AKTIVITAS} poin",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                context,
                "${aktivitas.nama}: ${aktivitas.deskripsi}",
                Toast.LENGTH_SHORT
            ).show()
        }

        tampilkanData()
    }

    private fun ubahFavorit(aktivitas: ActivityModel) {
        val context = requireContext()

        ActivityStore.toggleFavorite(context, aktivitas.nama)

        val statusFavorit = ActivityStore.isFavorite(
            context,
            aktivitas.nama
        )

        Toast.makeText(
            context,
            if (statusFavorit)
                "${aktivitas.nama} ditambahkan ke favorit"
            else
                "${aktivitas.nama} dihapus dari favorit",
            Toast.LENGTH_SHORT
        ).show()

        tampilkanData()
    }

    private fun ambilData(): List<ActivityModel> {
        val semua = ActivityData.semuaAktivitas
        val context = requireContext()

        return when (jenisTab) {
            TAB_JELAJAHI -> {
                if (kategoriAktif == "Semua") {
                    semua
                } else {
                    semua.filter {
                        it.kategori == kategoriAktif
                    }
                }
            }

            TAB_FAVORIT -> {
                val favorit = ActivityStore.getFavorites(context)

                semua.filter {
                    it.nama in favorit
                }
            }

            TAB_RIWAYAT -> {
                // Urutan mengikuti riwayat, aktivitas terbaru di awal
                ActivityStore.getHistory(context)
                    .mapNotNull { nama ->
                        semua.firstOrNull { it.nama == nama }
                    }
            }

            else -> emptyList()
        }
    }

    private fun tampilkanData() {
        if (_binding == null) return

        dataTampil = ambilData()

        adapter?.updateData(dataTampil)

        binding.txtEmpty.text = pesanKosong()

        binding.txtEmpty.visibility =
            if (dataTampil.isEmpty()) View.VISIBLE
            else View.GONE
    }

    // Pesan kosong disesuaikan dengan tab yang sedang dibuka
    private fun pesanKosong(): String {
        return when (jenisTab) {
            TAB_FAVORIT ->
                "Belum ada favorit.\n" +
                        "Tekan lama sebuah aktivitas untuk menyimpannya."

            TAB_RIWAYAT ->
                "Belum ada riwayat.\n" +
                        "Pilih aktivitas pada tab Jelajahi."

            else -> "Aktivitas tidak ditemukan."
        }
    }

    override fun onResume() {
        super.onResume()

        if (_binding != null) {
            tampilkanData()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()

        binding.rvActivity.adapter = null
        adapter = null
        _binding = null
    }
}
