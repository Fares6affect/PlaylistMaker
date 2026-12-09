package com.example.playlistmaker

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.activity.OnBackPressedCallback
import com.example.playlistmaker.search.domain.models.Track

val TRACK_NAME = "trackName"
val ARTIST_NAME = "artistName"
val TRACK_TIME_MILLIS = "trackTimeMillis"
val ARTWORK_URL = "artworkUrl100"
val COLLECTION_NAME = "collectionName"
val RELEASE_DATE = "releaseDate"
val PRIMARY_GENRE_NAME = "primaryGenreName"
val COUNTRY = "country"
val PREVIEW_URL = "previewUrl"
class AudioPlayerActivity: AppCompatActivity() {

    var fPause = false
        private set

    var fLike = false
        private set

    private var handler = Handler(Looper.getMainLooper())
    private lateinit var track: Track
    private lateinit var pauseResumeButton: ImageButton
    private lateinit var time: TextView

    private var mediaPlayer = MediaPlayer()
    companion object {
        private const val STATE_DEFAULT = 0
        private const val STATE_PREPARED = 1
        private const val STATE_PLAYING = 2
        private const val STATE_PAUSED = 3

        private const val UPDATE_TIME_DEBOUNCE_DELAY = 500L
    }
    private var playerState = STATE_DEFAULT
    private fun preparePlayer(){
        val previewUrl = track.previewUrl

        if (previewUrl.isNullOrBlank()) {
            pauseResumeButton.isEnabled = false
            return
        }
        try {
            mediaPlayer.setDataSource(previewUrl)
        mediaPlayer.setOnPreparedListener {
            pauseResumeButton.isEnabled = true
            playerState = STATE_PREPARED
        }
        mediaPlayer.setOnCompletionListener {
            playerState = STATE_PREPARED
            pauseResumeButton.setImageResource(R.drawable.ic_resumebutton_100)
            time.setText(dateFormat.format(0L))
        }
        mediaPlayer.prepareAsync()
        }catch(e: Exception){
            pauseResumeButton.isEnabled=false
        }
    }
    private val timeRunnable = object : Runnable {
        override fun run() {
            if (playerState == STATE_PLAYING) {
                time.setText(dateFormat.format(mediaPlayer.currentPosition.toLong()))
                handler.postDelayed(this, UPDATE_TIME_DEBOUNCE_DELAY)
            }
        }
    }
    private fun startPlayer() {
        mediaPlayer.start()
        pauseResumeButton.setImageResource(R.drawable.ic_pausebutton_100)
        playerState = STATE_PLAYING
        handler.post(
            timeRunnable
        )
    }
    private fun pausePlayer() {
        mediaPlayer.pause()
        pauseResumeButton.setImageResource(R.drawable.ic_resumebutton_100)
        playerState = STATE_PAUSED
        handler.removeCallbacks(timeRunnable)
    }
    private fun stopPlayer() {
        handler.removeCallbacks(timeRunnable)
        mediaPlayer.stop()
        mediaPlayer.reset()
        playerState = STATE_DEFAULT
        time.text = dateFormat.format(0L)
        pauseResumeButton.setImageResource(R.drawable.ic_resumebutton_100)
    }
    private fun playbackControl() {
        when(playerState) {
            STATE_PLAYING -> {
                pausePlayer()
            }
            STATE_PREPARED, STATE_PAUSED -> {
                startPlayer()
            }
        }
    }

    private val dateFormat by lazy { SimpleDateFormat("mm:ss", Locale.getDefault()) }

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
            stopPlayer()
            finish()
        }

        track = intent.getParcelableExtra<Track>("track")!!

        Glide.with(this).load(track?.artworkUrl100?.replaceAfterLast('/',"512x512bb.jpg")
        ).placeholder(R.drawable.album_placeholder).into(findViewById<ShapeableImageView>(R.id.artwork))

        findViewById<TextView>(R.id.trackName).setText(track?.trackName)

        findViewById<TextView>(R.id.artistName).setText(track?.artistName)

        time = findViewById<TextView>(R.id.time)
        time.setText(dateFormat.format(0L))

        findViewById<TextView>(R.id.durationValue).setText(dateFormat.format(track?.trackTimeMillis?:0L))

        val alb = track?.collectionName
        if(alb.isNullOrEmpty())
            findViewById<Group>(R.id.albumGroup).visibility = View.GONE
        else
            findViewById<TextView>(R.id.albumValue).setText(alb)

        val year = track?.releaseDate?.substring(0,4)
        if(year.isNullOrEmpty())
            findViewById<Group>(R.id.yearGroup).visibility = View.GONE
        else
            findViewById<TextView>(R.id.yearValue).setText(year)

        findViewById<TextView>(R.id.genreValue).setText(track?.primaryGenreName)

        findViewById<TextView>(R.id.countryValue).setText(track?.country)

        pauseResumeButton = findViewById<ImageButton>(R.id.pauseResumeButton)
        pauseResumeButton.setOnClickListener {
            playbackControl()
        }
        pauseResumeButton.isEnabled=false

        val likeButton = findViewById<ImageButton>(R.id.likeButton)
        likeButton.setOnClickListener {
            if(fLike)
                likeButton.setImageResource(R.drawable.ic_nonlike_button_51)
            else
                likeButton.setImageResource(R.drawable.ic_likebutton_51)
            fLike=!fLike
        }
        preparePlayer()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                stopPlayer()
                finish()
            }
        })
    }

    override fun onPause() {
        super.onPause()
        if (playerState == STATE_PLAYING) {
            pausePlayer()
        }
    }
}