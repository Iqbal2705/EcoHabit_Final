
package com.example.mobile_iqbal.Activity

import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.mobile_iqbal.BaseActivity
import com.example.mobile_iqbal.R
import com.example.mobile_iqbal.databinding.FragmentActivityBinding
import com.google.android.material.tabs.TabLayoutMediator
import com.google.android.material.shape.MaterialShapeDrawable
import com.google.android.material.shape.ShapeAppearanceModel

class ActivityFragment : Fragment() {

    private var _binding: FragmentActivityBinding? = null
    private val binding get() = _binding!!

    private var tabLayoutMediator: TabLayoutMediator? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentActivityBinding.inflate(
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

        // Tombol kembali ke Home
        binding.toolbarActivity.setNavigationOnClickListener {
            (activity as? BaseActivity)?.bukaHome()
        }

        // Latar TabLayout dibuat melengkung
        val bentuk = ShapeAppearanceModel.builder()
            .setAllCornerSizes(
                12f * resources.displayMetrics.density
            )
            .build()

        binding.tabLayoutActivity.background =
            MaterialShapeDrawable(bentuk).apply {
                setTint(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.tutorial_green
                    )
                )
            }

        // Membuat adapter ViewPager2
        val tabsAdapter = ActivityTabsAdapter(
            requireActivity()
        )

        binding.viewPagerActivity.adapter = tabsAdapter

        // Menghubungkan TabLayout dan ViewPager2
        tabLayoutMediator = TabLayoutMediator(
            binding.tabLayoutActivity,
            binding.viewPagerActivity
        ) { tab, position ->

            when (position) {
                0 -> tab.text = "Jelajahi"
                1 -> tab.text = "Favorit"
                2 -> tab.text = "Riwayat"
                3 -> tab.text = "Catatan"
            }

        }.also {
            it.attach()
        }
    }

    override fun onDestroyView() {

        // Melepaskan hubungan TabLayout dan ViewPager2
        tabLayoutMediator?.detach()
        tabLayoutMediator = null

        // Membersihkan binding
        _binding = null

        super.onDestroyView()
    }

    // Memuat ikon tab dari assets/drawable-activity
    private fun loadTabIcon(fileName: String): Drawable? {
        return try {

            val bitmap = requireContext().assets
                .open("drawable-activity/$fileName")
                .use {
                    BitmapFactory.decodeStream(it)
                }

            BitmapDrawable(resources, bitmap).apply {
                val ukuran = (
                        24 * resources.displayMetrics.density
                        ).toInt()

                setBounds(0, 0, ukuran, ukuran)
            }

        } catch (e: Exception) {

            Log.e(
                "ActivityFragment",
                "Gagal memuat ikon: $fileName",
                e
            )

            null
        }
    }
}
