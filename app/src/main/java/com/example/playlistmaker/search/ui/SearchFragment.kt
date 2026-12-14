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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import androidx.core.content.ContextCompat.getSystemService
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.FragmentSearchBinding
import com.example.playlistmaker.databinding.FragmentSettingBinding
import com.example.playlistmaker.player.ui.AudioPlayerFragment
import com.example.playlistmaker.search.domain.models.Track
import com.example.playlistmaker.search.presentation.SearchViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class SearchFragment : Fragment() {

    private val viewModel: SearchViewModel by viewModel()
    private lateinit var binding: FragmentSearchBinding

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

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSearchBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        placeholderError = binding.placeholderError
        placeholderEmpty = binding.placeholderEmpty

        editTextLine = binding.editTextLine
        val clearButton = binding.clearButton
        editTextLine.setText(editTextInfo)

        historyBlock = binding.historyBlock

        trackAdapter = TrackAdapter(
            emptyList(),
            ::clickDebounce,
            {track ->
                viewModel.onTrackClicked(track)
                findNavController().navigate(
                    R.id.audioPlayerFragment,
                    AudioPlayerFragment.createArgs(track)
                )
            }
        )
        val historyList = binding.historyList
        historyList.layoutManager = LinearLayoutManager(requireContext())
        historyList.adapter = trackAdapter

        searchAdapter = TrackAdapter(
            emptyList(),
            ::clickDebounce,
            {track ->
                viewModel.onTrackClicked(track)
                findNavController().navigate(
                    R.id.audioPlayerFragment,
                    AudioPlayerFragment.createArgs(track)
                )
            }
        )
        recycler = binding.tracksList
        recycler.layoutManager = LinearLayoutManager(requireContext())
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
            val inputMethodManager = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            inputMethodManager?.hideSoftInputFromWindow(editTextLine.windowToken, 0)
        }

        val refreshButton = binding.refreshButton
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

        val searchClearButton = binding.searchClearButton
        searchClearButton.setOnClickListener {
            viewModel.onClearHistoryClicked()
        }
        editTextLine.setOnFocusChangeListener { view, hasFocus ->
            updateHistoryBlockVis()
        }

        progressBar = binding.progressBar

        viewModel.observeScreenState().observe(viewLifecycleOwner){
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
}