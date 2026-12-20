package com.ctis487.kampuskedileri.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ctis487.kampuskedileri.databinding.ItemCareGuideBinding
import com.ctis487.kampuskedileri.network.CareGuideItem

/** İnternetten gelen bakım rehberi maddelerini gösterir. */
class CareGuideAdapter : ListAdapter<CareGuideItem, CareGuideAdapter.ViewHolder>(Diff) {

    class ViewHolder(val binding: ItemCareGuideBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemCareGuideBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.guideCategory.text = item.category
        holder.binding.guideTitle.text = item.title
        holder.binding.guideDescription.text = item.description
    }

    private object Diff : DiffUtil.ItemCallback<CareGuideItem>() {
        override fun areItemsTheSame(a: CareGuideItem, b: CareGuideItem) = a.id == b.id
        override fun areContentsTheSame(a: CareGuideItem, b: CareGuideItem) = a == b
    }
}
