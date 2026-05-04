package com.example.dictionaryapp

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

data class WordEntry(val word: String, val definition: String)

class WordAdapter(
    context: Context,
    private val items: MutableList<WordEntry> = mutableListOf()
) : ArrayAdapter<WordEntry>(context, 0, items) {

    private class ViewHolder(view: View) {
        val tvWord: TextView = view.findViewById(R.id.tvItemWord)
        val tvDefinition: TextView = view.findViewById(R.id.tvItemDefinition)
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val holder: ViewHolder
        val view: View

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_word, parent, false)
            holder = ViewHolder(view)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val entry = getItem(position)
        entry?.let {
            holder.tvWord.text = it.word
            holder.tvDefinition.text = it.definition
        }

        return view
    }

    fun updateData(newItems: List<WordEntry>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
