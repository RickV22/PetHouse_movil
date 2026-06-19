package com.pethouse.app.ui.vetia

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pethouse.app.data.models.VetMessage
import com.pethouse.app.databinding.ItemMessageUserBinding
import com.pethouse.app.databinding.ItemMessageBotBinding

class ChatAdapter(
    private val messages: List<VetMessage>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val TYPE_USER = 0
        const val TYPE_BOT  = 1
    }

    override fun getItemViewType(position: Int) =
        if (messages[position].role == "user") TYPE_USER else TYPE_BOT

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_USER) {
            val b = ItemMessageUserBinding.inflate(
                LayoutInflater.from(parent.context), parent, false)
            UserViewHolder(b)
        } else {
            val b = ItemMessageBotBinding.inflate(
                LayoutInflater.from(parent.context), parent, false)
            BotViewHolder(b)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position]
        when (holder) {
            is UserViewHolder -> holder.bind(msg)
            is BotViewHolder  -> holder.bind(msg)
        }
    }

    override fun getItemCount() = messages.size

    class UserViewHolder(private val b: ItemMessageUserBinding) :
        RecyclerView.ViewHolder(b.root) {
        fun bind(msg: VetMessage) { b.tvMessage.text = msg.content }
    }

    class BotViewHolder(private val b: ItemMessageBotBinding) :
        RecyclerView.ViewHolder(b.root) {
        fun bind(msg: VetMessage) { b.tvMessage.text = msg.content }
    }
}