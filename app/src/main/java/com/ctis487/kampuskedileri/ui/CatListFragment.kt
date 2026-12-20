package com.ctis487.kampuskedileri.ui

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ctis487.kampuskedileri.CampusCatsApp
import com.ctis487.kampuskedileri.R
import com.ctis487.kampuskedileri.data.Cat
import com.ctis487.kampuskedileri.databinding.FragmentCatListBinding
import com.ctis487.kampuskedileri.worker.WorkScheduler
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Kedi listesi: arama, kart listesi, FAB ile kedi ekleme, rehbere geçiş.
 * Gesture: karta sağa kaydır = favori, sola kaydır = sil (Geri al ile).
 */
class CatListFragment : Fragment() {

    private var _binding: FragmentCatListBinding? = null
    private val binding get() = _binding!!

    private val app get() = requireActivity().application as CampusCatsApp
    private val repository get() = app.repository

    private val searchQuery = MutableStateFlow("")
    private lateinit var adapter: CatAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CatAdapter(
            onCatClick = { cat ->
                findNavController().navigate(
                    R.id.action_catList_to_catDetail,
                    bundleOf("catId" to cat.id)
                )
            },
            onFavoriteClick = { cat -> toggleFavorite(cat, showMessage = false) }
        )
        binding.catRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.catRecycler.adapter = adapter
        ItemTouchHelper(createSwipeCallback()).attachToRecyclerView(binding.catRecycler)

        binding.searchInput.doAfterTextChanged { text ->
            searchQuery.value = text?.toString().orEmpty().trim()
        }
        binding.addCatFab.setOnClickListener {
            findNavController().navigate(R.id.action_catList_to_addCat)
        }
        binding.guideButton.setOnClickListener {
            findNavController().navigate(R.id.action_catList_to_careGuide)
        }
        // Sunum/test: başlığa uzun basınca arka plan işlerini elle çalıştır.
        binding.listTitle.setOnLongClickListener {
            showWorkerTestDialog()
            true
        }

        observeCats()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeCats() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                searchQuery
                    .flatMapLatest { query ->
                        if (query.isEmpty()) repository.allCats else repository.searchCats(query)
                    }
                    .collect { cats ->
                        adapter.submitList(cats)
                        showEmptyState(cats.isEmpty())
                    }
            }
        }
    }

    private fun showEmptyState(isEmpty: Boolean) {
        binding.catRecycler.isVisible = !isEmpty
        binding.emptyText.isVisible = isEmpty
        binding.emptyText.setText(
            if (searchQuery.value.isEmpty()) R.string.empty_list else R.string.empty_search
        )
    }

    private fun showWorkerTestDialog() {
        val items = arrayOf(
            getString(R.string.debug_run_reminder),
            getString(R.string.debug_run_reset)
        )
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.debug_work_title)
            .setItems(items) { _, which ->
                if (which == 0) {
                    WorkScheduler.runReminderNow(requireContext())
                } else {
                    WorkScheduler.runResetNow(requireContext())
                }
                Toast.makeText(requireContext(), R.string.debug_work_started, Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    // ---------- Favori / silme ----------

    private fun toggleFavorite(cat: Cat, showMessage: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            repository.setFavorite(cat.id, !cat.isFavorite)
            if (showMessage) {
                val message = if (cat.isFavorite) R.string.favorite_removed else R.string.favorite_added
                Snackbar.make(binding.root, getString(message, cat.name), Snackbar.LENGTH_SHORT)
                    .setAnchorView(binding.addCatFab)
                    .show()
            }
        }
    }

    /** Kediyi (ve gözlemlerini) siler; "Geri al" ile ikisini de geri yükler. */
    private fun deleteWithUndo(cat: Cat) {
        val application = app
        viewLifecycleOwner.lifecycleScope.launch {
            // Silinince gözlemler de silineceği için önce yedeğini al.
            val sightings = repository.sightingsForCat(cat.id).first()
            repository.deleteCat(cat)

            Snackbar.make(binding.root, getString(R.string.cat_deleted, cat.name), Snackbar.LENGTH_LONG)
                .setAnchorView(binding.addCatFab)
                .setAction(R.string.undo) {
                    application.applicationScope.launch {
                        application.repository.addCat(cat)
                        // En eskiden yeniye ekle ki "son görüldüğü yer" en yeni gözlemde kalsın.
                        sightings.reversed().forEach { application.repository.addSighting(it) }
                    }
                }
                .show()
        }
    }

    // ---------- Gesture: sağa kaydır = favori, sola kaydır = sil ----------

    private fun createSwipeCallback() =
        object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return
                val cat = adapter.catAt(position)

                if (direction == ItemTouchHelper.RIGHT) {
                    adapter.notifyItemChanged(position) // kartı yerine geri getir
                    toggleFavorite(cat, showMessage = true)
                } else {
                    deleteWithUndo(cat)
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE && dX != 0f) {
                    drawSwipeBackground(c, recyclerView, viewHolder.itemView, dX)
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }

            private fun drawSwipeBackground(
                c: Canvas,
                recyclerView: RecyclerView,
                itemView: View,
                dX: Float
            ) {
                val context = recyclerView.context
                val density = context.resources.displayMetrics.density
                val radius = 16 * density
                val iconSize = (24 * density).toInt()
                val iconMargin = (20 * density).toInt()
                val swipingRight = dX > 0

                paint.color = ContextCompat.getColor(
                    context,
                    if (swipingRight) R.color.swipe_favorite else R.color.swipe_delete
                )
                val left = if (swipingRight) itemView.left.toFloat() else itemView.right + dX
                val right = if (swipingRight) itemView.left + dX else itemView.right.toFloat()
                c.drawRoundRect(left, itemView.top.toFloat(), right, itemView.bottom.toFloat(), radius, radius, paint)

                if (abs(dX) > iconSize + iconMargin * 2) {
                    val iconRes = if (swipingRight) R.drawable.ic_star else R.drawable.ic_delete
                    val icon = ContextCompat.getDrawable(context, iconRes)?.mutate() ?: return
                    DrawableCompat.setTint(icon, Color.WHITE)
                    val top = itemView.top + (itemView.height - iconSize) / 2
                    val iconLeft =
                        if (swipingRight) itemView.left + iconMargin
                        else itemView.right - iconMargin - iconSize
                    icon.setBounds(iconLeft, top, iconLeft + iconSize, top + iconSize)
                    icon.draw(c)
                }
            }
        }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
