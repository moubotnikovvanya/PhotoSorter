package com.example.photosorter.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.documentfile.provider.DocumentFile
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.photosorter.databinding.ItemImageShowcaseBinding

class AdapterViewPage(private var images:MutableList<DocumentFile>):
    RecyclerView.Adapter<AdapterViewPage.ImageViewHolder>() {

    class ImageViewHolder(val binding: ItemImageShowcaseBinding):RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val binding = ItemImageShowcaseBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ImageViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return images.size
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val image = images[position]
        holder.binding.imageView.load(image.uri){
            crossfade(true)
        }
    }

    fun getFileAt(position: Int): DocumentFile? {
        return images.getOrNull(position)
    }

    fun addAt(position: Int,file:DocumentFile){
        val safePosition = position.coerceIn(0, images.size)
        images.add(safePosition, file)
        notifyItemInserted(safePosition)
        notifyItemRangeChanged(safePosition, images.size)
    }
    fun removeAt(position: Int) {
        if (position !in images.indices) return
        images.removeAt(position)
        notifyItemRemoved(position) // Сообщаем ViewPager2, что страница удалена
        notifyItemRangeChanged(position, images.size) // Обновляем индексы оставшихся страниц
    }
}