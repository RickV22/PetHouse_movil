package com.pethouse.app.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.pethouse.app.R
import com.pethouse.app.data.models.Pet
import com.pethouse.app.databinding.ItemPetBinding

class PetAdapter(
    private val pets: List<Pet>,
    private val onClick: (Pet) -> Unit
) : RecyclerView.Adapter<PetAdapter.PetViewHolder>() {

    class PetViewHolder(val binding: ItemPetBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PetViewHolder {
        val b = ItemPetBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PetViewHolder(b)
    }

    override fun onBindViewHolder(holder: PetViewHolder, position: Int) {
        val pet = pets[position]
        holder.binding.apply {
            tvPetName.text = pet.name
            tvPetSpecies.text = pet.species
            
            if (!pet.imageUrl.isNullOrEmpty()) {
                Glide.with(root.context)
                    .load(pet.imageUrl)
                    .circleCrop()
                    .into(ivPet)
            } else {
                ivPet.setImageResource(R.drawable.ic_launcher_background)
            }

            root.setOnClickListener { onClick(pet) }
        }
    }

    override fun getItemCount() = pets.size
}
