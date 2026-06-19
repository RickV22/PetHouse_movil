package com.pethouse.app.ui.carnet

import android.graphics.Bitmap
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import com.pethouse.app.data.models.Pet
import com.pethouse.app.databinding.FragmentCarnetBinding
import com.bumptech.glide.Glide
import java.text.SimpleDateFormat
import java.util.*

class CarnetFragment : Fragment() {

    private var _binding: FragmentCarnetBinding? = null
    private val binding get() = _binding!!

    private var pet: Pet? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // El pet llega como argumento desde PetDetailFragment
        arguments?.let {
            val petJson = it.getString("petJson")
            if (petJson != null) {
                pet = com.google.gson.Gson().fromJson(petJson, Pet::class.java)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCarnetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        pet?.let { setupCarnet(it) }
    }

    private fun setupCarnet(pet: Pet) {
        // Datos básicos
        binding.tvPetName.text    = pet.name
        binding.tvSpecies.text    = "Especie: ${pet.species}"
        binding.tvRace.text       = "Raza: ${pet.race ?: "Desconocida"}"
        binding.tvGender.text     = "Género: ${pet.gender ?: "No especificado"}"
        binding.tvPetId.text      = "ID: #${pet.id}"

        // Calcular edad desde birth_date
        if (pet.birthDate != null) {
            try {
                val sdf  = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                val born = sdf.parse(pet.birthDate)
                val now  = Date()
                val months = ((now.time - born!!.time) / (1000L * 60 * 60 * 24 * 30)).toInt()
                binding.tvAge.text = "Edad: $months meses"
            } catch (e: Exception) {
                binding.tvAge.text = "Edad: No disponible"
            }
        }

        // Foto de la mascota
        if (!pet.imageUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(pet.imageUrl)
                .centerCrop()
                .into(binding.ivPet)
        }

        // Generar QR con info de la mascota
        generateQR(pet)
    }

    private fun generateQR(pet: Pet) {
        try {
            val qrContent = """
                PetHouse - Carnet Digital
                ID: ${pet.id}
                Nombre: ${pet.name}
                Especie: ${pet.species}
                Raza: ${pet.race ?: "N/A"}
                Género: ${pet.gender ?: "N/A"}
            """.trimIndent()

            val encoder = BarcodeEncoder()
            val bitmap: Bitmap = encoder.encodeBitmap(
                qrContent,
                BarcodeFormat.QR_CODE,
                400, 400
            )
            binding.ivQr.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}