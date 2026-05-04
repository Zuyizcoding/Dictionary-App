package com.example.dictionaryapp

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DictionaryDbHelper
    private lateinit var etSearch: EditText
    private lateinit var btnLookup: Button
    private lateinit var layoutExactResult: LinearLayout
    private lateinit var tvExactWord: TextView
    private lateinit var tvExactDefinition: TextView
    private lateinit var listView: ListView
    private lateinit var tvNoResults: LinearLayout
    private lateinit var tvResultLabel: TextView
    private lateinit var wordAdapter: WordAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DictionaryDbHelper(this)

        initViews()
        setupAdapter()
        setupListeners()
    }

    private fun initViews() {
        etSearch = findViewById(R.id.etSearch)
        btnLookup = findViewById(R.id.btnLookup)
        layoutExactResult = findViewById(R.id.layoutExactResult)
        tvExactWord = findViewById(R.id.tvExactWord)
        tvExactDefinition = findViewById(R.id.tvExactDefinition)
        listView = findViewById(R.id.listView)
        tvNoResults = findViewById(R.id.tvNoResults)
        tvResultLabel = findViewById(R.id.tvResultLabel)
    }

    private fun setupAdapter() {
        wordAdapter = WordAdapter(this)
        listView.adapter = wordAdapter
    }

    private fun setupListeners() {
        btnLookup.setOnClickListener { performSearch() }

        // Also trigger search on keyboard "Done" / "Search" action
        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                performSearch()
                true
            } else false
        }
    }

    private fun performSearch() {
        val input = etSearch.text.toString().trim()

        // Edge case: empty input
        if (input.isEmpty()) {
            Toast.makeText(this, "Please enter a word to search", Toast.LENGTH_SHORT).show()
            return
        }

        // Reset UI state
        hideAll()
        wordAdapter.updateData(emptyList())

        // Step 1: Try exact match
        val exactCursor = dbHelper.searchExact(input)
        try {
            if (exactCursor.moveToFirst()) {
                val word = exactCursor.getString(exactCursor.getColumnIndexOrThrow(DictionaryDbHelper.COLUMN_WORD))
                val definition = exactCursor.getString(exactCursor.getColumnIndexOrThrow(DictionaryDbHelper.COLUMN_DEFINITION))
                showExactResult(word, definition)
                return
            }
        } finally {
            exactCursor.close()
        }

        // Step 2: Fall back to substring match
        val likeCursor = dbHelper.searchLike(input)
        try {
            val results = mutableListOf<WordEntry>()
            if (likeCursor.moveToFirst()) {
                do {
                    val word = likeCursor.getString(likeCursor.getColumnIndexOrThrow(DictionaryDbHelper.COLUMN_WORD))
                    val definition = likeCursor.getString(likeCursor.getColumnIndexOrThrow(DictionaryDbHelper.COLUMN_DEFINITION))
                    results.add(WordEntry(word, definition))
                } while (likeCursor.moveToNext())
            }

            if (results.isNotEmpty()) {
                showSubstringResults(results)
            } else {
                showNoResults()
            }
        } finally {
            likeCursor.close()
        }
    }

    private fun hideAll() {
        layoutExactResult.visibility = View.GONE
        listView.visibility = View.GONE
        tvNoResults.visibility = View.GONE
        tvResultLabel.visibility = View.GONE
    }

    private fun showExactResult(word: String, definition: String) {
        tvExactWord.text = word
        tvExactDefinition.text = definition
        layoutExactResult.visibility = View.VISIBLE
        tvResultLabel.text = "Exact Match"
        tvResultLabel.visibility = View.VISIBLE
    }

    private fun showSubstringResults(results: List<WordEntry>) {
        wordAdapter.updateData(results)
        listView.visibility = View.VISIBLE
        tvResultLabel.text = "${results.size} result(s) found for similar words"
        tvResultLabel.visibility = View.VISIBLE
    }

    private fun showNoResults() {
        tvNoResults.visibility = View.VISIBLE
        tvResultLabel.text = "Search Results"
        tvResultLabel.visibility = View.VISIBLE
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}
