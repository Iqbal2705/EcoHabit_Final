
package com.example.mobile_iqbal

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.mobile_iqbal.databinding.ActivityBaseBinding
import com.example.mobile_iqbal.Home.HomeFragment
import com.example.mobile_iqbal.Activity.ActivityFragment
import com.example.mobile_iqbal.Statistic.StatisticFragment
import com.example.mobile_iqbal.Challenge.ChallengeFragment
import com.example.mobile_iqbal.Profile.ProfileFragment

class BaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBaseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            replaceFragment(HomeFragment(), TAG_HOME)
            binding.bottomNavView.selectedItemId = R.id.nav_home
        }

        binding.bottomNavView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    replaceFragment(HomeFragment(), TAG_HOME)
                    true
                }

                R.id.nav_activity -> {
                    replaceFragment(ActivityFragment(), TAG_ACTIVITY)
                    true
                }

                R.id.nav_statistic -> {
                    replaceFragment(StatisticFragment(), TAG_STATISTIC)
                    true
                }

                R.id.nav_challenge -> {
                    replaceFragment(ChallengeFragment(), TAG_CHALLENGE)
                    true
                }

                R.id.nav_profile -> {
                    replaceFragment(ProfileFragment(), TAG_PROFILE)
                    true
                }

                else -> false
            }
        }

        // Menekan menu yang sedang aktif tidak memuat ulang halaman
        binding.bottomNavView.setOnItemReselectedListener { }
    }

    fun bukaHome() {
        binding.bottomNavView.selectedItemId = R.id.nav_home
    }

    // Menampilkan fragment sesuai menu yang dipilih.
    // Fragment yang sedang tampil tidak dibuat ulang
    private fun replaceFragment(fragment: Fragment, tag: String) {

        val fragmentTampil = supportFragmentManager
            .findFragmentById(R.id.fragment_container)

        if (fragmentTampil != null && fragmentTampil.tag == tag) {
            return
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment, tag)
            .commit()
    }

    companion object {
        private const val TAG_HOME = "home"
        private const val TAG_ACTIVITY = "activity"
        private const val TAG_STATISTIC = "statistic"
        private const val TAG_CHALLENGE = "challenge"
        private const val TAG_PROFILE = "profile"
    }
}
