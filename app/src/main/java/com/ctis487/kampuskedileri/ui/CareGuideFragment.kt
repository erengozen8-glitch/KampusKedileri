package com.ctis487.kampuskedileri.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ctis487.kampuskedileri.databinding.FragmentCareGuideBinding
import com.ctis487.kampuskedileri.network.RetrofitClient
import kotlinx.coroutines.launch

/**
 * Bakım rehberi: Retrofit ile internetten JSON çeker, RecyclerView'da gösterir.
 * Üç durum: yükleniyor (Lottie animasyonu), başarılı (liste), hata (tekrar dene butonu).
 */
class CareGuideFragment : Fragment() {

    private var _binding: FragmentCareGuideBinding? = null
    private val binding get() = _binding!!

    private val adapter = CareGuideAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCareGuideBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.guideRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.guideRecycler.adapter = adapter
        binding.retryButton.setOnClickListener { loadGuide() }
        loadGuide()
    }

    private fun loadGuide() {
        showState(loading = true, error = false, list = false)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val items = RetrofitClient.api.getCareGuide()
                adapter.submitList(items)
                showState(loading = false, error = false, list = true)
            } catch (e: Exception) {
                // İnternet yok, sunucu hatası veya JSON bozuk: hepsi aynı hata ekranına düşer.
                showState(loading = false, error = true, list = false)
            }
        }
    }

    private fun showState(loading: Boolean, error: Boolean, list: Boolean) {
        val b = _binding ?: return
        b.loadingGroup.visibility = if (loading) View.VISIBLE else View.GONE
        b.errorGroup.visibility = if (error) View.VISIBLE else View.GONE
        b.guideRecycler.visibility = if (list) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
