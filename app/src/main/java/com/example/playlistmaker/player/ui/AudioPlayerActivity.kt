package com.example.playlistmaker.player.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.Group
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.imageview.ShapeableImageView
import com.example.playlistmaker.R
import com.example.playlistmaker.player.presentation.PlayerViewModel
import com.example.playlistmaker.search.domain.models.Track
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class AudioPlayerActivity: AppCompatActivity() {
    var fLike = false
        private set

    private val track: Track by lazy {
        intent.getParcelableExtra("track")!!
    }
    private val viewModel: PlayerViewModel by viewModel<PlayerViewModel>{
        parametersOf(track)
    }

    private lateinit var playButton: ImageButton
    private lateinit var timerTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_audioplayer)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            viewModel.onPause()
            finish()
        }

        viewModel.observeScreenState().observe(this){
            Glide.with(this).load(it.artworkUrl100)
            .placeholder(R.drawable.album_placeholder)
            .into(findViewById<ShapeableImageView>(R.id.artwork))

            findViewById<TextView>(R.id.trackName).setText(it.trackName)
            findViewById<TextView>(R.id.artistName).setText(it.artistName)
            timerTextView = findViewById<TextView>(R.id.time)
            timerTextView.setText("00:00")
            findViewById<TextView>(R.id.durationValue).setText(it.trackTimeMillis)
            val alb = it.collectionName
            if(alb.isNullOrEmpty())
                findViewById<Group>(R.id.albumGroup).visibility = View.GONE
            else
                findViewById<TextView>(R.id.albumValue).setText(alb)

            val year = it.releaseDate?.substring(0,4)
            if(year.isNullOrEmpty())
                findViewById<Group>(R.id.yearGroup).visibility = View.GONE
            else
                findViewById<TextView>(R.id.yearValue).setText(year)
            findViewById<TextView>(R.id.genreValue).setText(it.primaryGenreName)
            findViewById<TextView>(R.id.countryValue).setText(it.country)
        }

        playButton = findViewById<ImageButton>(R.id.pauseResumeButton)
        playButton.isEnabled=false

        playButton.setOnClickListener {
            viewModel.onPlayButtonClicked()
        }

        val likeButton = findViewById<ImageButton>(R.id.likeButton)
        likeButton.setOnClickListener {
            if(fLike)
                likeButton.setImageResource(R.drawable.ic_nonlike_button_51)
            else
                likeButton.setImageResource(R.drawable.ic_likebutton_51)
            fLike=!fLike
        }

        viewModel.observeProgressTime().observe(this){
            timerTextView.text = it
        }

        viewModel.observePlayerState().observe(this){
            enableButton(it != PlayerViewModel.STATE_DEFAULT)
            changeButtonIcon(it == PlayerViewModel.STATE_PLAYING)
        }
    }

    private fun enableButton(isEnabled: Boolean) {
        playButton.isEnabled = isEnabled
    }

    private fun changeButtonIcon(isPlaying: Boolean) {
        playButton.setImageResource(
            if (isPlaying) R.drawable.ic_pausebutton_100
            else R.drawable.ic_resumebutton_100
        )
    }

    override fun onPause() {
        super.onPause()
        viewModel.onPause()
    }
}