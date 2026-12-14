package com.example.mobile_iqbal

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.mobile_iqbal.Activity.ActivityStore
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {

    companion object {
        private const val CHANNEL_ID = "ecohabit_reminder"
        private const val NOTIF_ID = 1001
        private const val REQUEST_CODE = 2001
        private const val TOTAL_AKTIVITAS = 3

        // Jarak antar pengingat dalam menit (360 = setiap 6 jam).
        // Untuk uji coba, ubah sementara jadi 2 lalu kembalikan ke 360.
        private const val INTERVAL_MENIT = 360

        // Jam tenang: tidak ada notifikasi dari jam 21:00 sampai 06:59
        private const val JAM_MULAI_TENANG = 21
        private const val JAM_SELESAI_TENANG = 7

        // Dipanggil otomatis saat aplikasi dibuka (tanpa mengatur jam manual)
        fun jadwalkan(context: Context) {
            val alarmManager =
                context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            val waktuBerikutnya =
                System.currentTimeMillis() + INTERVAL_MENIT * 60_000L

            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                waktuBerikutnya,
                buatPendingIntent(context)
            )
        }

        // Menghentikan pengingat (dipakai saat logout)
        fun batalkan(context: Context) {
            val alarmManager =
                context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(buatPendingIntent(context))
        }

        private fun buatPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, ReminderReceiver::class.java)
            return PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun buatChannel(context: Context) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pengingat EcoHabit",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Pengingat aktivitas ramah lingkungan harian"
            }
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        private fun jamTenang(): Boolean {
            val jam = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            return jam >= JAM_MULAI_TENANG || jam < JAM_SELESAI_TENANG
        }
    }

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("EcoReminder", "Receiver terpanggil")

        // 1. Jika belum login, berhenti
        val sudahLogin = context
            .getSharedPreferences("user_pref", Context.MODE_PRIVATE)
            .getBoolean("isLogin", false)
        if (!sudahLogin) {
            Log.d("EcoReminder", "Berhenti: belum login")
            return
        }

        // 2. Jadwalkan pengingat berikutnya
        jadwalkan(context)

        // 3. Jam tenang
        if (jamTenang()) {
            Log.d("EcoReminder", "Berhenti: jam tenang")
            return
        }

        // 4. Semua aktivitas sudah selesai
        val selesai = ActivityStore.jumlahChecklistSelesai(context)
        if (selesai >= TOTAL_AKTIVITAS) {
            Log.d("EcoReminder", "Berhenti: checklist sudah lengkap ($selesai)")
            return
        }

        // 5. Izin notifikasi (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.d("EcoReminder", "Berhenti: izin notifikasi belum diberikan")
            return
        }

        buatChannel(context)

        val sisa = TOTAL_AKTIVITAS - selesai

        val bukaAplikasi = PendingIntent.getActivity(
            context,
            0,
            Intent(context, SplashScreenActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        val notifikasi = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.bell)
            .setContentTitle("Tanamanmu menunggu 🌱")
            .setContentText("Kamu belum menyelesaikan $sisa aktivitas hari ini. Yuk rawat tanamanmu!")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Kamu belum menyelesaikan $sisa aktivitas hari ini. Yuk rawat tanamanmu dan kumpulkan Eco Points!")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(bukaAplikasi)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIF_ID, notifikasi)
        Log.d("EcoReminder", "Notifikasi ditampilkan")
    }
}