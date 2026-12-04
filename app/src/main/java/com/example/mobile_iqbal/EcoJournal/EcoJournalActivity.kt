
package com.example.mobile_iqbal.EcoJournal

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobile_iqbal.data.model.EcoGoal
import com.example.mobile_iqbal.data.model.EcoLog
import com.example.mobile_iqbal.data.remote.RetrofitClient
import com.example.mobile_iqbal.databinding.ActivityEcoJournalBinding
import kotlinx.coroutines.launch

class EcoJournalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEcoJournalBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEcoJournalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadGoals()
        loadLogs()

        binding.btnSaveGoal.setOnClickListener {
            saveGoal()
        }

        binding.btnSaveLog.setOnClickListener {
            saveLog()
        }
    }

    private fun loadGoals() {
        binding.tvGoals.text = "Memuat data target..."

        lifecycleScope.launch {
            try {
                val goals = RetrofitClient.api.getEcoGoals()

                binding.tvGoals.text = if (goals.isEmpty()) {
                    "Belum ada target."
                } else {
                    goals.joinToString("\n\n") { goal ->
                        "ID: ${goal.id}\n" +
                                "Target: ${goal.title}\n" +
                                "Kategori: ${goal.category}\n" +
                                "Deskripsi: ${goal.description}\n" +
                                "Durasi: ${goal.targetDays} hari"
                    }
                }
            } catch (e: Exception) {
                binding.tvGoals.text =
                    "Gagal mengambil data target.\nPeriksa koneksi internet."
            }
        }
    }

    private fun loadLogs() {
        binding.tvLogs.text = "Memuat data aktivitas..."

        lifecycleScope.launch {
            try {
                val logs = RetrofitClient.api.getEcoLogs()

                binding.tvLogs.text = if (logs.isEmpty()) {
                    "Belum ada aktivitas."
                } else {
                    logs.joinToString("\n\n") { log ->
                        "Aktivitas: ${log.activity}\n" +
                                "ID Target: ${log.goalId}\n" +
                                "Tanggal: ${log.activityDate}\n" +
                                "Status: ${log.status}"
                    }
                }
            } catch (e: Exception) {
                binding.tvLogs.text =
                    "Gagal mengambil data aktivitas.\nPeriksa koneksi internet."
            }
        }
    }

    private fun saveGoal() {
        val title = binding.etGoalTitle.text.toString().trim()
        val description = binding.etGoalDescription.text.toString().trim()
        val category = binding.etGoalCategory.text.toString().trim()
        val days = binding.etTargetDays.text.toString().toIntOrNull()

        if (title.isBlank() || description.isBlank() ||
            category.isBlank() || days == null || days <= 0
        ) {
            Toast.makeText(
                this,
                "Lengkapi semua data target!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        binding.btnSaveGoal.isEnabled = false

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.addEcoGoal(
                    EcoGoal(
                        title = title,
                        description = description,
                        category = category,
                        targetDays = days
                    )
                )

                if (response.isSuccessful) {
                    Toast.makeText(
                        this@EcoJournalActivity,
                        "Target berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    binding.etGoalTitle.text?.clear()
                    binding.etGoalDescription.text?.clear()
                    binding.etGoalCategory.text?.clear()
                    binding.etTargetDays.text?.clear()

                    loadGoals()
                } else {
                    Toast.makeText(
                        this@EcoJournalActivity,
                        "Gagal menyimpan target: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@EcoJournalActivity,
                    "Koneksi gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.btnSaveGoal.isEnabled = true
            }
        }
    }

    private fun saveLog() {
        val goalId = binding.etLogGoalId.text.toString().toIntOrNull()
        val activity = binding.etActivity.text.toString().trim()
        val date = binding.etActivityDate.text.toString().trim()
        val status = binding.etActivityStatus.text.toString().trim()

        if (goalId == null || activity.isBlank() ||
            date.isBlank() || status.isBlank()
        ) {
            Toast.makeText(
                this,
                "Lengkapi semua data aktivitas!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (!tanggalValid(date)) {
            Toast.makeText(
                this,
                "Format tanggal harus yyyy-MM-dd, contoh 2025-12-04",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        binding.btnSaveLog.isEnabled = false

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.addEcoLog(
                    EcoLog(
                        goalId = goalId,
                        activity = activity,
                        activityDate = date,
                        status = status
                    )
                )

                if (response.isSuccessful) {
                    Toast.makeText(
                        this@EcoJournalActivity,
                        "Aktivitas berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    binding.etLogGoalId.text?.clear()
                    binding.etActivity.text?.clear()
                    binding.etActivityDate.text?.clear()
                    binding.etActivityStatus.text?.clear()

                    loadLogs()
                } else {
                    Toast.makeText(
                        this@EcoJournalActivity,
                        "Gagal menyimpan aktivitas: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@EcoJournalActivity,
                    "Koneksi gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.btnSaveLog.isEnabled = true
            }
        }
    }

    // Memeriksa format tanggal agar sesuai dengan database (yyyy-MM-dd)
    private fun tanggalValid(tanggal: String): Boolean {
        return Regex("\\d{4}-\\d{2}-\\d{2}").matches(tanggal)
    }
}
