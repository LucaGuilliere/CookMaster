package com.example.cookmaster.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cookmaster.R
import com.example.cookmaster.data.Message

class MessagesAdapter(
    private val isClientRole: Boolean,
    private val myClientId: Int?,
    private val myPrestataireId: Int?
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val data = mutableListOf<Message>()

    companion object {
        private const val TYPE_ME = 1
        private const val TYPE_OTHER = 2
    }

    fun submit(list: List<Message>) {
        data.clear()
        data.addAll(list)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        val m = data[position]
        // Heuristique :
        // - si 'sender' dispo (legacy), on l'utilise
        // - sinon, on met tout "OTHER"
        return when {
            m.sender == "client" && isClientRole -> TYPE_ME
            m.sender == "prestataire" && !isClientRole -> TYPE_ME
            else -> TYPE_ME
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_ME) {
            val v = inf.inflate(R.layout.item_message_me, parent, false)
            MeVH(v)
        } else {
            val v = inf.inflate(R.layout.item_message_other, parent, false)
            OtherVH(v)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val m = data[position]
        val time = m.date_message ?: m.date_envoi ?: ""
        if (holder is MeVH) {
            holder.tvMsg.text = m.contenu
            holder.tvTime.text = time.take(16)
        } else if (holder is OtherVH) {
            holder.tvMsg.text = m.contenu
            holder.tvTime.text = time.take(16)
        }
    }

    override fun getItemCount(): Int = data.size

    private class MeVH(v: View) : RecyclerView.ViewHolder(v) {
        val tvMsg: TextView = v.findViewById(R.id.tvMsg)
        val tvTime: TextView = v.findViewById(R.id.tvTime)
    }

    private class OtherVH(v: View) : RecyclerView.ViewHolder(v) {
        val tvMsg: TextView = v.findViewById(R.id.tvMsg)
        val tvTime: TextView = v.findViewById(R.id.tvTime)
    }
}
