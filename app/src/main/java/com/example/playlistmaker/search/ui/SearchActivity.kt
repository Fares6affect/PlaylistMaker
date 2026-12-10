package com.example.playlistmaker.search.ui

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import androidx.lifecycle.ViewModelProvider
import com.example.playlistmaker.R
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.search.domain.models.Track
import com.example.playlistmaker.search.presentation.SearchViewModel
import com.example.playlistmaker.ui.search.TrackAdapter

class SearchActivity : AppCompatActivity() {

    private lateinit var viewModel: SearchViewModel


    private lateinit var recycler: RecyclerView

    private lateinit var placeholderError: LinearLayout
    private lateinit var placeholderEmpty: LinearLayout
    private lateinit var trackAdapter: TrackAdapter
    private lateinit var searchAdapter: TrackAdapter
    private lateinit var historyBlock: LinearLayout
    private lateinit var editTextLine: EditText
    var editTextInfo:String?=""
    private val handler = Handler(Looper.getMainLooper());
    private lateinit var progressBar: ProgressBar
    private var isClickAllowed = true
    private var currentHistory: List<Track> = emptyList()

    companion object{
        const val EDIT_TEXT_INFO="EDIT_TEXT_INFO"
        private const val CLICK_DEBOUNCE_DELAY = 1000L
    }

    private fun clickDebounce() : Boolean {
        val current = isClickAllowed
        if (isClickAllowed) {
            isClickAllowed = false
            handler.postDelayed({ isClickAllowed = true }, CLICK_DEBOUNCE_DELAY)
        }
        return current
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_search)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this, SearchViewModel.getFactory(
            Creator.provideTrackInteractor(),
            Creator.provideHistoryInteractor(this)
        )).get(SearchViewModel::class.java)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        placeholderError = findViewById<LinearLayout>(R.id.placeholderError)
        placeholderEmpty = findViewById<LinearLayout>(R.id.placeholderEmpty)

        editTextLine = findViewById<EditText>(R.id.EditTextLine)
        val clearButton = findViewById<ImageView>(R.id.clearButton)
        editTextLine.setText(editTextInfo)

        historyBlock = findViewById<LinearLayout>(R.id.historyBlock)

        trackAdapter = TrackAdapter(
            emptyList(),
            ::clickDebounce,
            {track ->
            viewModel.onTrackClicked(track)
            }
        )
        val historyList = findViewById<RecyclerView>(R.id.historyList)
        historyList.layoutManager = LinearLayoutManager(this)
        historyList.adapter = trackAdapter

        searchAdapter = TrackAdapter(
            emptyList(),
            ::clickDebounce,
            {track ->
                viewModel.onTrackClicked(track)
            }
        )
        recycler = findViewById<RecyclerView>(R.id.tracksList)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter=searchAdapter


        val textWatcherOnLineSearch = object : TextWatcher{
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                editTextInfo = s?.toString()?:""
                clearButton.visibility = clearButtonVisibility(s)
                updateHistoryBlockVis()
                viewModel.onExpressionChange(s?.toString()?.trim().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {
            }
        }

        editTextLine.addTextChangedListener(textWatcherOnLineSearch)

        clearButton.setOnClickListener {
            editTextLine.setText("")
            val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            inputMethodManager?.hideSoftInputFromWindow(editTextLine.windowToken, 0)
        }

        val refreshButton = findViewById<Button>(R.id.refreshButton)
        refreshButton.setOnClickListener {
            viewModel.onSearchRequested(editTextLine.text.toString().trim())
        }

        editTextLine.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                viewModel.onSearchRequested(
                    editTextLine.text.toString()
                )
                true
            }
            else
                false
        }

        val searchClearButton = findViewById<Button>(R.id.searchClearButton)
        searchClearButton.setOnClickListener {
            viewModel.onClearHistoryClicked()
        }
        editTextLine.setOnFocusChangeListener { view, hasFocus ->
            updateHistoryBlockVis()
        }

        progressBar = findViewById<ProgressBar>(R.id.progressBar)

        viewModel.observeScreenState().observe(this){
            currentHistory = it.history
            trackAdapter.setTracks(it.history)
            searchAdapter.setTracks(it.tracks)

            recycler.visibility = if(it.tracks.isNotEmpty()) View.VISIBLE else View.GONE
            progressBar.visibility = if(it.isLoading) View.VISIBLE else View.GONE
            placeholderEmpty.visibility = if(it.isEmpty) View.VISIBLE else View.GONE
            placeholderError.visibility = if(it.isError) View.VISIBLE else View.GONE
            updateHistoryBlockVis()
        }

    }
    private fun clearButtonVisibility(s: CharSequence?): Int {
        return if (s.isNullOrEmpty()) {
            View.GONE
        } else {
            View.VISIBLE
        }
    }

    private fun updateHistoryBlockVis() {
        historyBlock.visibility =
            if (
                editTextLine.hasFocus() &&
                editTextLine.text.isEmpty() &&
                currentHistory.isNotEmpty()
            ) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(EDIT_TEXT_INFO,editTextInfo)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        editTextInfo = savedInstanceState.getString(EDIT_TEXT_INFO)
    }
}