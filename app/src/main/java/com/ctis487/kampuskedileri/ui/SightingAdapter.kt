package com.ctis487.kampuskedileri.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ctis487.kampuskedileri.R
import com.ctis487.kampuskedileri.data.Sighting
import com.ctis487.kampuskedileri.databinding.ItemSightingBinding
import com.ctis487.kampuskedileri.databinding.ItemSightingHeaderBinding
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Gözlem günlüğündeki bir satır: ya tarih başlığı ya da gözlem. */
sealed class SightingListItem {
    data class Header(val epochDay: Long, val label: String) : SightingListItem()
    data class Row(val sighting: Sighting) : SightingListItem()
}

/** Gözlemleri (yeniden eskiye) günlere göre gruplayıp başlık + satır listesine çevirir. */
fun buildSightingItems(context: Context, sightings: List<Sighting>): List<SightingListItem> {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)

    val items = mutableListOf<SightingListItem>()
    var lastDay: LocalDate? = null
    for (sighting in sightings) {
        val day = Instant.ofEpochMilli(sighting.timestamp).atZone(zone).toLocalDate()
        if (day != lastDay) {
            val label = when (day) {
                today -> context.getString(R.string.today)
                today.minusDays(1) -> context.getString(R.string.yesterday)
                else -> day.format(dateFormatter)
            }
            items.add(SightingListItem.Header(day.toEpochDay(), label))
            lastDay = day
        }
        items.add(SightingListItem.Row(sighting))
    }
    return items
}

/**
 * Gözlem günlüğü: RecyclerView'da iki farklı layout.
 * Tür 1: item_sighting_header.xml (tarih başlığı), tür 2: item_sighting.xml (gözlem satırı).
 */
class SightingAdapter(
    private val onDeleteClick: (Sighting) -> Unit
) : ListAdapter<SightingListItem, RecyclerView.ViewHolder>(DIFF) {

    private val timeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withZone(ZoneId.systemDefault())

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is SightingListItem.Header -> TYPE_HEADER
        is SightingListItem.Row -> TYPE_ROW
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(ItemSightingHeaderBinding.inflate(inflater, parent, false))
        } else {
            RowViewHolder(ItemSightingBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is SightingListItem.Header -> (holder as HeaderViewHolder).bind(item)
            is SightingListItem.Row -> (holder as RowViewHolder).bind(item.sighting)
        }
    }

    private class HeaderViewHolder(private val binding: ItemSightingHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SightingListItem.Header) {
            binding.dateText.text = item.label
        }
    }

    private inner class RowViewHolder(private val binding: ItemSightingBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(sighting: Sighting) {
            val context = binding.root.context
            binding.noteText.text = sighting.note
            binding.locationText.isVisible = sighting.location.isNotBlank()
            binding.locationText.text =
                context.getString(R.string.sighting_location_format, sighting.location)
            binding.timeText.text = timeFormatter.format(Instant.ofEpochMilli(sighting.timestamp))
            binding.deleteButton.setOnClickListener { onDeleteClick(sighting) }
        }
    }

    companion object {
        private const val TYPE_HEADER = 1
        private const val TYPE_ROW = 2

        private val DIFF = object : DiffUtil.ItemCallback<SightingListItem>() {
            override fun areItemsTheSame(old: SightingListItem, new: SightingListItem): Boolean =
                when {
                    old is SightingListItem.Header && new is SightingListItem.Header ->
                        old.epochDay == new.epochDay
                    old is SightingListItem.Row && new is SightingListItem.Row ->
                        old.sighting.id == new.sighting.id
                    else -> false
                }

            override fun areContentsTheSame(old: SightingListItem, new: SightingListItem) = old == new
        }
    }
}
