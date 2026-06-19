package com.pethouse.app.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.gson.Gson
import com.pethouse.app.R
import com.pethouse.app.data.network.RetrofitClient
import com.pethouse.app.databinding.FragmentMyPetsBinding
import com.pethouse.app.ui.carnet.CarnetFragment
import com.pethouse.app.utils.SessionManager
import kotlinx.coroutines.launch

class MyPetsFragment : Fragment() {

    private var _binding: FragmentMyPetsBinding? = null
    private val binding get() = _binding!!
    private lateinit var session: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyPetsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())
        setupRecyclerView()
        fetchPets()
    }

    private fun setupRecyclerView() {
        binding.rvPets.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun fetchPets() {
        binding.progressBar.visibility = View.VISIBLE
        val userId = session.getUserId()

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getPets()
                if (response.isSuccessful && response.body() != null) {
                    // Filtrar mascotas que pertenecen al usuario actual (como publicador, dueño o adoptante)
                    val allPets = response.body()!!
                    val myPets = allPets.filter { 
                        it.publisherId == userId || it.userId == userId || it.adoptanteId == userId 
                    }
                    
                    if (myPets.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        binding.rvPets.adapter = PetAdapter(myPets) { pet ->
                            goToCarnet(pet)
                        }
                    }
                } else {
                    Toast.makeText(requireContext(), "Error al obtener mascotas", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de conexión: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun goToCarnet(pet: com.pethouse.app.data.models.Pet) {
        val carnetFragment = CarnetFragment()
        val bundle = Bundle()
        bundle.putString("petJson", Gson().toJson(pet))
        carnetFragment.arguments = bundle

        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, carnetFragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
