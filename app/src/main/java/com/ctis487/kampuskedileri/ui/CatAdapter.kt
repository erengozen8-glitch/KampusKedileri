package com.ctis487.kampuskedileri.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ctis487.kampuskedileri.R
import com.ctis487.kampuskedileri.data.Cat
import com.ctis487.kampuskedileri.databinding.ItemCatBinding
import com.ctis487.kampuskedileri.util.PhotoUtils

/** Kedi kartı listesi (RecyclerView layout #1: item_cat.xml). */
class CatAdapter(
    private val onCatClick: (Cat) -> Unit,
    private val onFavoriteClick: (Cat) -> Unit
) : ListAdapter<Cat, CatAdapter.CatViewHolder>(DIFF) {

    inner class CatViewHolder(private val binding: ItemCatBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(cat: Cat) {
            val context = binding.root.context

            binding.catName.text = cat.name
            binding.catTemperament.text =
                cat.temperament.ifBlank { context.getString(R.string.no_temperament) }

            binding.catLocation.isVisible = cat.lastSeenLocation.isNotBlank()
            binding.catLocation.text =
                context.getString(R.string.last_seen_format, cat.lastSeenLocation)

            binding.fedLabel.isVisible = cat.fedToday

            binding.favoriteButton.setImageResource(
                if (cat.isFavorite) R.drawable.ic_star else R.drawable.ic_star_border
            )
            binding.favoriteButton.contentDescription = context.getString(
                if (cat.isFavorite) R.string.favorite_remove else R.string.favorite_add
            )

            val bitmap = cat.photoPath?.let { PhotoUtils.decodeSampled(it, THUMB_SIZE) }
            if (bitmap != null) {
                binding.catPhoto.scaleType = ImageView.ScaleType.CENTER_CROP
                binding.catPhoto.setImageBitmap(bitmap)
            } else {
                binding.catPhoto.scaleType = ImageView.ScaleType.CENTER_INSIDE
                binding.catPhoto.setImageResource(R.drawable.ic_cat_placeholder)
            }

            binding.root.setOnClickListener { onCatClick(cat) }
            binding.favoriteButton.setOnClickListener { onFavoriteClick(cat) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CatViewHolder {
        val binding = ItemCatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CatViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /** Kaydırma (gesture) için: pozisyondaki kediyi döndürür. */
    fun catAt(position: Int): Cat = getItem(position)

    companion object {
        private const val THUMB_SIZE = 300

        private val DIFF = object : DiffUtil.ItemCallback<Cat>() {
            override fun areItemsTheSame(oldItem: Cat, newItem: Cat) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Cat, newItem: Cat) = oldItem == newItem
        }
    }
}
