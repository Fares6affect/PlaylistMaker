package com.example.playlistmaker

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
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
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import android.content.res.Configuration
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.gson.Gson


val PLAYLIST_MAKER_HISTORY = "playlist_maker_history"
val HISTORY_SEARCH = "history_search"
class SearchActivity : AppCompatActivity() {

    private val iTunesUrl = "https://itunes.apple.com"
    private val retrofit = Retrofit.Builder().baseUrl(iTunesUrl).addConverterFactory(
        GsonConverterFactory.create()).build()
    private val iTunesService = retrofit.create(ITunesApi::class.java)
    private lateinit var recycler: RecyclerView

    private lateinit var placeholderError: LinearLayout
    private lateinit var placeholderEmpty: LinearLayout
    private lateinit var searchHistory: SearchHistory
    private lateinit var historyAdapter: TrackAdapter
    private lateinit var searchAdapter: TrackAdapter
    private lateinit var historyBlock: LinearLayout
    private lateinit var editTextLine: EditText
    private  var lastQuery:String =""
    var editTextInfo:String?=""

    companion object{
        const val EDIT_TEXT_INFO="EDIT_TEXT_INFO"
        private const val SEARCH_DEBOUNCE_DELAY = 2000L
        private const val CLICK_DEBOUNCE_DELAY = 1000L
    }

    private val handler = Handler(Looper.getMainLooper());
    private val searchRunnable = Runnable { searchData(editTextLine.text.toString().trim()) }
    private fun searchDebounce() {
        handler.removeCallbacks(searchRunnable)
        handler.postDelayed(searchRunnable, SEARCH_DEBOUNCE_DELAY)
    }
    private lateinit var progressBar: ProgressBar
    private var isClickAllowed = true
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

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val sharedPrefHistory = getSharedPreferences(PLAYLIST_MAKER_HISTORY,MODE_PRIVATE)
        searchHistory = SearchHistory(sharedPrefHistory)

        placeholderError = findViewById<LinearLayout>(R.id.placeholderError)
        placeholderEmpty = findViewById<LinearLayout>(R.id.placeholderEmpty)

        editTextLine = findViewById<EditText>(R.id.EditTextLine)
        val clearButton = findViewById<ImageView>(R.id.clearButton)
        editTextLine.setText(editTextInfo)

        historyBlock = findViewById<LinearLayout>(R.id.historyBlock)

        val historyList = findViewById<RecyclerView>(R.id.historyList)
        historyList.layoutManager = LinearLayoutManager(this)
        historyAdapter = TrackAdapter(searchHistory.read().toList(),
            ::clickDebounce,
            {track ->
            searchHistory.add(track)
            historyAdapter.setTracks(searchHistory.read().toList())
            updateHistoryBlockVis()
        })
        historyList.adapter = historyAdapter

        val textWatcherOnLineSearch = object : TextWatcher{
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                editTextInfo = s?.toString()?:""
                clearButton.visibility = clearButtonVisibility(s)
                updateHistoryBlockVis()
                searchDebounce()
            }
            override fun afterTextChanged(s: Editable?) {
            }
        }

        editTextLine.addTextChangedListener(textWatcherOnLineSearch)

        clearButton.setOnClickListener {
            editTextLine.setText("")
            val editTextLine = findViewById<EditText>(R.id.EditTextLine)
            val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            inputMethodManager?.hideSoftInputFromWindow(editTextLine.windowToken, 0)
            progressBar.visibility = View.GONE
            recycler.visibility = View.GONE
            placeholderEmpty.visibility = View.GONE
            placeholderError.visibility = View.GONE
        }

        val refreshButton = findViewById<Button>(R.id.refreshButton)
        refreshButton.setOnClickListener {
            searchData(lastQuery)
        }

        recycler = findViewById<RecyclerView>(R.id.tracksList)
        recycler.layoutManager = LinearLayoutManager(this)

        editTextLine.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                lastQuery = editTextLine.text.toString().trim()
                searchData(lastQuery)
                true
            }
            else
                false
        }

        val searchClearButton = findViewById<Button>(R.id.searchClearButton)
        searchClearButton.setOnClickListener {
            searchHistory.clear()
            historyAdapter.setTracks(emptyList())
            updateHistoryBlockVis()
        }
        editTextLine.setOnFocusChangeListener { view, hasFocus ->
            updateHistoryBlockVis()
        }

        progressBar = findViewById<ProgressBar>(R.id.progressBar)
    }
    private fun clearButtonVisibility(s: CharSequence?): Int {
        return if (s.isNullOrEmpty()) {
            View.GONE
        } else {
            View.VISIBLE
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

    fun searchData(query: String){
        if(query.isNotEmpty()) {
            progressBar.visibility=View.VISIBLE
            recycler.visibility = View.GONE
            placeholderEmpty.visibility = View.GONE
            placeholderError.visibility = View.GONE
            iTunesService.search(query).enqueue(object : Callback<TrackResponse> {
                override fun onResponse(
                    call: Call<TrackResponse?>,
                    response: Response<TrackResponse?>
                ) {
                    progressBar.visibility = View.GONE
                    if (response.isSuccessful)
                        if (response.body()?.results?.isNotEmpty() == true) {
                            searchAdapter =
                                TrackAdapter(response.body()?.results ?: emptyList(),
                                    ::clickDebounce,
                                    { track ->
                                    searchHistory.add(track)
                                    historyAdapter.setTracks(searchHistory.read().toList())
                                    searchAdapter.notifyDataSetChanged()
                                })
                            recycler.adapter = searchAdapter
                            recycler.visibility = View.VISIBLE
                            placeholderEmpty.visibility = View.GONE
                            placeholderError.visibility = View.GONE
                        } else {
                            recycler.visibility = View.GONE
                            placeholderEmpty.visibility = View.VISIBLE
                            placeholderError.visibility = View.GONE
                        }
                    else {
                        recycler.visibility = View.GONE
                        placeholderEmpty.visibility = View.GONE
                        placeholderError.visibility = View.VISIBLE
                    }
                }

                override fun onFailure(call: Call<TrackResponse?>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    recycler.visibility = View.GONE
                    placeholderEmpty.visibility = View.GONE
                    placeholderError.visibility = View.VISIBLE
                }
            }
            )
        }
    }
    fun updateHistoryBlockVis(){
        historyBlock.visibility = if(editTextLine.hasFocus()
            && editTextLine.text?.isEmpty()==true
            && searchHistory.read().isNotEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(searchRunnable)
    }
}