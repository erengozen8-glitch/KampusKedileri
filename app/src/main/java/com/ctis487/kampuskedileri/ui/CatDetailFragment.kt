package com.ctis487.kampuskedileri.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.ctis487.kampuskedileri.CampusCatsApp
import com.ctis487.kampuskedileri.R
import com.ctis487.kampuskedileri.data.Cat
import com.ctis487.kampuskedileri.data.Sighting
import com.ctis487.kampuskedileri.databinding.DialogAddSightingBinding
import com.ctis487.kampuskedileri.databinding.FragmentCatDetailBinding
import com.ctis487.kampuskedileri.util.PhotoUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/**
 * Kedi detayı: fotoğraf, huy, renk, son görüldüğü yer, "bugün mama verildi" kutucuğu,
 * favori yıldızı ve tarih başlıklı gözlem günlüğü. Listeden "catId" argümanıyla gelinir.
 */
class CatDetailFragment : Fragment() {

    private var _binding: FragmentCatDetailBinding? = null
    private val binding get() = _binding!!

    private val app get() = requireActivity().application as CampusCatsApp
    private val repository get() = app.repository

    private val catId: Long get() = arguments?.getLong("catId", 0L) ?: 0L

    private var currentCat: Cat? = null
    private lateinit var adapter: SightingAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        adapter = SightingAdapter(onDeleteClick = { sighting -> deleteSighting(sighting) })
        binding.sightingRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.sightingRecycler.adapter = adapter

        // Kutucuğu kullanıcı işaretleyince kaydet (veritabanından gelen güncelleme tetiklemez).
        binding.fedCheckBox.setOnClickListener {
            val checked = binding.fedCheckBox.isChecked
            viewLifecycleOwner.lifecycleScope.launch { repository.setFed(catId, checked) }
        }
        binding.favoriteButton.setOnClickListener {
            val cat = currentCat ?: return@setOnClickListener
            viewLifecycleOwner.lifecycleScope.launch {
                repository.setFavorite(cat.id, !cat.isFavorite)
            }
        }
        binding.addSightingFab.setOnClickListener { showAddSightingDialog() }

        observeData()
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    repository.observeCat(catId).collect { cat ->
                        if (cat == null) {
                            findNavController().navigateUp() // kedi silinmiş
                        } else {
                            currentCat = cat
                            showCat(cat)
                        }
                    }
                }
                launch {
                    repository.sightingsForCat(catId).collect { sightings ->
                        adapter.submitList(buildSightingItems(requireContext(), sightings))
                        binding.emptyLogText.isVisible = sightings.isEmpty()
                        binding.sightingRecycler.isVisible = sightings.isNotEmpty()
                    }
                }
            }
        }
    }

    private fun showCat(cat: Cat) {
        binding.toolbar.title = cat.name
        binding.detailName.text = cat.name
        binding.detailTemperament.text =
            cat.temperament.ifBlank { getString(R.string.no_temperament) }

        binding.detailColor.isVisible = cat.color.isNotBlank()
        binding.detailColor.text = getString(R.string.detail_color_format, cat.color)

        binding.detailLocation.isVisible = cat.lastSeenLocation.isNotBlank()
        binding.detailLocation.text = getString(R.string.last_seen_format, cat.lastSeenLocation)

        binding.fedCheckBox.isChecked = cat.fedToday

        binding.favoriteButton.setImageResource(
            if (cat.isFavorite) R.drawable.ic_star else R.drawable.ic_star_border
        )
        binding.favoriteButton.contentDescription = getString(
            if (cat.isFavorite) R.string.favorite_remove else R.string.favorite_add
        )

        val bitmap = cat.photoPath?.let { PhotoUtils.decodeSampled(it, PHOTO_SIZE) }
        if (bitmap != null) {
            binding.detailPhoto.scaleType = ImageView.ScaleType.CENTER_CROP
            binding.detailPhoto.setImageBitmap(bitmap)
        } else {
            binding.detailPhoto.scaleType = ImageView.ScaleType.CENTER_INSIDE
            binding.detailPhoto.setImageResource(R.drawable.ic_cat_placeholder)
        }
    }

    // ---------- Gözlem ekle / sil ----------

    private fun showAddSightingDialog() {
        val dialogBinding = DialogAddSightingBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.sighting_dialog_title)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.dialog_cancel, null)
            .setPositiveButton(R.string.dialog_add) { _, _ ->
                val note = dialogBinding.noteInput.text?.toString().orEmpty().trim()
                val location = dialogBinding.locationInput.text?.toString().orEmpty().trim()
                saveSighting(note, location)
            }
            .show()
    }

    private fun saveSighting(note: String, location: String) {
        val sighting = Sighting(
            catId = catId,
            note = note.ifBlank { getString(R.string.sighting_default_note) },
            location = location
        )
        viewLifecycleOwner.lifecycleScope.launch {
            repository.addSighting(sighting)
            Toast.makeText(requireContext(), R.string.sighting_added, Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteSighting(sighting: Sighting) {
        val application = app
        viewLifecycleOwner.lifecycleScope.launch {
            repository.deleteSighting(sighting)
            Snackbar.make(binding.root, R.string.sighting_deleted, Snackbar.LENGTH_LONG)
                .setAnchorView(binding.addSightingFab)
                .setAction(R.string.undo) {
                    application.applicationScope.launch {
                        application.repository.restoreSighting(sighting)
                    }
                }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val PHOTO_SIZE = 600
    }
}
