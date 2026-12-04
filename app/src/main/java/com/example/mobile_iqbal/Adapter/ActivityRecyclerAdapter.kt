
package com.example.mobile_iqbal.Adapter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mobile_iqbal.databinding.ItemActivityBinding

class ActivityRecyclerAdapter(
    private val context: Context,
    activityList: List<ActivityModel>,
    private val onItemClick: (ActivityModel) -> Unit,
    private val onItemLongClick: (ActivityModel) -> Unit
) : RecyclerView.Adapter<ActivityRecyclerAdapter.ActivityViewHolder>() {

    private val activityList = activityList.toMutableList()

    // Menyimpan gambar yang sudah dibaca agar tidak dibaca berulang kali
    private val cacheGambar = HashMap<String, Bitmap?>()

    inner class ActivityViewHolder(
        val binding: ItemActivityBinding
    ) : RecyclerView.ViewHolder(binding.root)

    // Mengganti isi daftar tanpa membuat adapter baru
    fun updateData(dataBaru: List<ActivityModel>) {
        activityList.clear()
        activityList.addAll(dataBaru)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ActivityViewHolder {

        val binding = ItemActivityBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ActivityViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ActivityViewHolder,
        position: Int
    ) {
        val data = activityList[position]

        with(holder.binding) {
            txtActivityName.text = data.nama
            txtActivityDescription.text = data.deskripsi

            imgActivityIcon.setImageBitmap(
                ambilGambar(data.gambar)
            )

            root.setOnClickListener {
                onItemClick(data)
            }

            root.setOnLongClickListener {
                onItemLongClick(data)
                true
            }
        }
    }

    override fun getItemCount(): Int {
        return activityList.size
    }

    // Membaca gambar dari assets/drawable-activity,
    // jika gagal maka digunakan gambar cadangan
    private fun ambilGambar(fileName: String): Bitmap? {

        if (cacheGambar.containsKey(fileName)) {
            return cacheGambar[fileName]
        }

        val gambar = bacaAsset(fileName)
            ?: bacaAsset("ic_sampah.png")

        cacheGambar[fileName] = gambar

        return gambar
    }

    private fun bacaAsset(fileName: String): Bitmap? {
        return try {
            context.assets
                .open("drawable-activity/$fileName")
                .use {
                    BitmapFactory.decodeStream(it)
                }
        } catch (e: Exception) {
            Log.e(
                "ActivityRecyclerAdapter",
                "Gagal memuat gambar: $fileName",
                e
            )
            null
        }
    }
}
