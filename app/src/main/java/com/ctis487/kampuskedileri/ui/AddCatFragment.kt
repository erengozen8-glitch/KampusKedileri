package com.ctis487.kampuskedileri.ui

import android.content.ActivityNotFoundException
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.ctis487.kampuskedileri.CampusCatsApp
import com.ctis487.kampuskedileri.R
import com.ctis487.kampuskedileri.data.Cat
import com.ctis487.kampuskedileri.data.Sighting
import com.ctis487.kampuskedileri.databinding.FragmentAddCatBinding
import com.ctis487.kampuskedileri.util.MeowPlayer
import com.ctis487.kampuskedileri.util.PhotoUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Yeni kedi ekleme: fotoğraf (kamera/galeri), isim, huy, renk, görüldüğü yer. */
class AddCatFragment : Fragment() {

    private var _binding: FragmentAddCatBinding? = null
    private val binding get() = _binding!!

    private val repository get() =
        (requireActivity().application as CampusCatsApp).repository

    private var photoPath: String? = null
    private var pendingCapture: File? = null
    private var saved = false

    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val file = pendingCapture
            pendingCapture = null
            if (file != null) {
                if (success) importPhoto(Uri.fromFile(file), deleteAfter = file) else file.delete()
            }
        }

    private val pickPhoto =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) importPhoto(uri, deleteAfter = null)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        photoPath = savedInstanceState?.getString(KEY_PHOTO)
        pendingCapture = savedInstanceState?.getString(KEY_PENDING)?.let { File(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddCatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.takePhotoButton.setOnClickListener { launchCamera() }
        binding.pickPhotoButton.setOnClickListener {
            pickPhoto.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        binding.nameInput.doAfterTextChanged { binding.nameLayout.error = null }
        binding.saveButton.setOnClickListener { saveCat() }

        photoPath?.let { showPhoto(it) }
    }

    // ---------- Fotoğraf ----------

    private fun launchCamera() {
        val context = requireContext()
        val file = PhotoUtils.newCaptureFile(context)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        pendingCapture = file
        try {
            takePicture.launch(uri)
        } catch (e: ActivityNotFoundException) {
            pendingCapture = null
            file.delete()
            Toast.makeText(context, R.string.camera_missing, Toast.LENGTH_SHORT).show()
        }
    }

    /** Seçilen/çekilen görseli arka planda küçültüp kaydeder, önizlemede gösterir. */
    private fun importPhoto(source: Uri, deleteAfter: File?) {
        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            val path = withContext(Dispatchers.IO) {
                PhotoUtils.saveScaled(appContext, source).also { deleteAfter?.delete() }
            }
            if (path == null) {
                Toast.makeText(appContext, R.string.photo_error, Toast.LENGTH_SHORT).show()
                return@launch
            }
            photoPath?.let { File(it).delete() } // önceki seçilen fotoğrafı temizle
            photoPath = path
            showPhoto(path)
        }
    }

    private fun showPhoto(path: String) {
        val bitmap = PhotoUtils.decodeSampled(path, PREVIEW_SIZE)
        if (bitmap != null) {
            binding.photoPreview.scaleType = ImageView.ScaleType.CENTER_CROP
            binding.photoPreview.setImageBitmap(bitmap)
        }
    }

    // ---------- Kaydet ----------

    private fun saveCat() {
        val name = binding.nameInput.text?.toString().orEmpty().trim()
        if (name.isEmpty()) {
            binding.nameLayout.error = getString(R.string.name_required)
            return
        }
        val temperament = binding.temperamentInput.text?.toString().orEmpty().trim()
        val color = binding.colorInput.text?.toString().orEmpty().trim()
        val location = binding.locationInput.text?.toString().orEmpty().trim()

        binding.saveButton.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            val catId = repository.addCat(
                Cat(
                    name = name,
                    photoPath = photoPath,
                    temperament = temperament,
                    color = color,
                    lastSeenLocation = location
                )
            )
            if (location.isNotEmpty()) {
                // İlk gözlem: gözlem günlüğünde de görünsün.
                repository.addSighting(
                    Sighting(
                        catId = catId,
                        note = getString(R.string.first_sighting_note),
                        location = location
                    )
                )
            }
            saved = true
            MeowPlayer.play(requireContext())
            Toast.makeText(requireContext(), getString(R.string.cat_added, name), Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_PHOTO, photoPath)
        outState.putString(KEY_PENDING, pendingCapture?.absolutePath)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onDestroy() {
        super.onDestroy()
        // Kaydetmeden çıkıldıysa yetim fotoğraf dosyasını sil (ekran dönmesi hariç).
        if (!saved && activity?.isChangingConfigurations != true) {
            photoPath?.let { File(it).delete() }
        }
    }

    companion object {
        private const val KEY_PHOTO = "photo_path"
        private const val KEY_PENDING = "pending_capture"
        private const val PREVIEW_SIZE = 800
    }
}
