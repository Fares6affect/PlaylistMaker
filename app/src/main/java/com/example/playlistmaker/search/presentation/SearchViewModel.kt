package com.example.playlistmaker.search.presentation

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.playlistmaker.search.domain.api.HistoryInteractor
import com.example.playlistmaker.search.domain.api.TrackInteractor
import com.example.playlistmaker.search.domain.models.SearchScreenState
import com.example.playlistmaker.search.domain.models.Track

class SearchViewModel(
    private val trackInteractor: TrackInteractor,
    private val historyInteractor: HistoryInteractor
): ViewModel() {
    companion object{
        private const val SEARCH_DEBOUNCE_DELAY = 2000L

        fun getFactory(
            trackInteractor: TrackInteractor,
            historyInteractor: HistoryInteractor
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SearchViewModel(trackInteractor,historyInteractor)
            }
        }
    }

    private val screenState = MutableLiveData(
        SearchScreenState(
            history = historyInteractor.getHistory()
        )
    )

    fun observeScreenState(): LiveData<SearchScreenState> = screenState

    private val handler = Handler(Looper.getMainLooper())
    private var currentExpression:String = ""
    private val searchRunnable = Runnable {
        searchTracks(currentExpression)
    }

    fun onExpressionChange(expression:String){
        currentExpression = expression
        handler.removeCallbacks( searchRunnable )
        if(expression.isBlank()){
            screenState.value = screenState.value?.copy(
                tracks = emptyList(),
                isLoading = false,
                isEmpty = false,
                isError = false
            )
            return
        }
        handler.postDelayed(searchRunnable,SEARCH_DEBOUNCE_DELAY)
    }

    fun onSearchRequested(expression: String) {
        currentExpression = expression.trim()
        handler.removeCallbacks(searchRunnable)
        searchTracks(currentExpression)
    }

    private fun searchTracks(expression: String){
        if(expression.isBlank())return
        screenState.value = screenState.value?.copy(
            tracks = emptyList(),
            isLoading = true,
            isEmpty = false,
            isError = false
        )
        trackInteractor.searchTracks(
            expression,
            object : TrackInteractor.TrackComsumer {
                override fun consume(foundTracks: List<Track>) {
                    handler.post{
                        screenState.value = screenState.value?.copy(
                            tracks = foundTracks,
                            isLoading = false,
                            isEmpty = foundTracks.isEmpty(),
                            isError = false
                        )
                    }
                }

                override fun onError() {
                    handler.post {
                        screenState.value = screenState.value?.copy(
                            tracks = emptyList(),
                            isLoading = false,
                            isEmpty = false,
                            isError = true
                        )
                    }
                }
            }
        )
    }

    private fun updateHistory(){
        screenState.value = screenState.value?.copy(
            history = historyInteractor.getHistory()
        )
    }
    fun onTrackClicked(track: Track){
        historyInteractor.addTrack(track)
        updateHistory()
    }

    fun onClearHistoryClicked() {
        historyInteractor.clearHistory()
        updateHistory()
    }
}