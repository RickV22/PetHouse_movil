package com.pethouse.app.ui.vetia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.pethouse.app.data.models.VetMessage
import com.pethouse.app.data.network.RetrofitClient
import com.pethouse.app.databinding.FragmentVetIaBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class VetIAFragment : Fragment() {

    private var _binding: FragmentVetIaBinding? = null
    private val binding get() = _binding!!

    private val messages = mutableListOf<VetMessage>()
    private lateinit var chatAdapter: ChatAdapter

    // ⚠️ Coloca tu API key de Anthropic aquí
    // En producción úsala desde el backend, no en el cliente
    private val ANTHROPIC_API_KEY = "TU_API_KEY_AQUI"

    private val SYSTEM_PROMPT = """
        Eres un veterinario virtual amigable y profesional llamado 'Dr. Paws'.
        Ayudas a los dueños de mascotas con preguntas sobre salud, comportamiento,
        alimentación y cuidado general de sus mascotas.
        
        IMPORTANTE: Siempre recuerda al usuario que tus consejos son orientativos
        y que ante síntomas graves deben consultar a un veterinario presencial.
        
        Responde siempre en español, de forma clara y cálida.
        Usa emojis ocasionalmente para hacer la conversación más amigable.
    """.trimIndent()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVetIaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupChat()

        // Mensaje de bienvenida
        addMessage("assistant", "¡Hola! 🐾 Soy el Dr. Paws, tu veterinario virtual. " +
                "¿En qué puedo ayudarte hoy con tu mascota?")
    }

    private fun setupChat() {
        chatAdapter = ChatAdapter(messages)
        binding.recyclerChat.apply {
            layoutManager = LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true
            }
            adapter = chatAdapter
        }

        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener

            binding.etMessage.setText("")
            sendMessage(text)
        }
    }

    private fun sendMessage(userText: String) {
        addMessage("user", userText)
        binding.btnSend.isEnabled = false
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = callClaudeAPI(userText)
                addMessage("assistant", response)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnSend.isEnabled = true
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private suspend fun callClaudeAPI(userText: String): String {
        return withContext(Dispatchers.IO) {
            val client = RetrofitClient.httpClient

            // Construir historial de mensajes
            val messagesArray = JSONArray()
            messages.filter { it.role != "system" }.forEach { msg ->
                messagesArray.put(JSONObject().apply {
                    put("role", msg.role)
                    put("content", msg.content)
                })
            }

            val body = JSONObject().apply {
                put("model", "claude-3-5-sonnet-20240620")
                put("max_tokens", 1024)
                put("system", SYSTEM_PROMPT)
                put("messages", messagesArray)
            }

            val request = Request.Builder()
                .url("https://api.anthropic.com/v1/messages")
                .addHeader("x-api-key", ANTHROPIC_API_KEY)
                .addHeader("anthropic-version", "2023-06-01")
                .addHeader("content-type", "application/json")
                .post(body.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: throw Exception("Sin respuesta")

            val json = JSONObject(responseBody)
            json.getJSONArray("content")
                .getJSONObject(0)
                .getString("text")
        }
    }

    private fun addMessage(role: String, content: String) {
        messages.add(VetMessage(role, content))
        chatAdapter.notifyItemInserted(messages.size - 1)
        binding.recyclerChat.scrollToPosition(messages.size - 1)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}