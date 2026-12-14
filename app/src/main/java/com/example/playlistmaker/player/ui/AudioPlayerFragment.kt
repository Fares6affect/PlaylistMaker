package com.example.playlistmaker.player.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.constraintlayout.widget.Group
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.imageview.ShapeableImageView
import com.example.playlistmaker.R
import com.example.playlistmaker.databinding.FragmentAudioplayerBinding
import com.example.playlistmaker.player.presentation.PlayerViewModel
import com.example.playlistmaker.search.domain.models.Track
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class AudioPlayerFragment: Fragment() {

    companion object{
        const val ARGS_TRACK = "track"

        fun createArgs(track: Track): Bundle = bundleOf(ARGS_TRACK to track)
    }

    var fLike = false
        private set

    private val track: Track by lazy {
        requireArguments().getParcelable<Track>(ARGS_TRACK)!!
    }

    private val viewModel: PlayerViewModel by viewModel<PlayerViewModel>{
        parametersOf(track)
    }
    private lateinit var binding: FragmentAudioplayerBinding

    private lateinit var playButton: ImageButton
    private lateinit var timerTextView: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAudioplayerBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeScreenState().observe(viewLifecycleOwner){
            Glide.with(this).load(it.artworkUrl100)
                .placeholder(R.drawable.album_placeholder)
                .into(binding.artwork)

            binding.trackName.setText(it.trackName)
            binding.artistName.setText(it.artistName)
            timerTextView = binding.time
            timerTextView.setText("00:00")
            binding.durationValue.setText(it.trackTimeMillis)
            val alb = it.collectionName
            if(alb.isNullOrEmpty())
                binding.albumGroup.visibility = View.GONE
            else
                binding.albumValue.setText(alb)

            val year = it.releaseDate?.substring(0,4)
            if(year.isNullOrEmpty())
                binding.yearGroup.visibility = View.GONE
            else
                binding.yearValue.setText(year)
            binding.genreValue.setText(it.primaryGenreName)
            binding.countryValue.setText(it.country)
        }

        playButton = binding.pauseResumeButton
        playButton.isEnabled=false

        playButton.setOnClickListener {
            viewModel.onPlayButtonClicked()
        }

        val likeButton = binding.likeButton
        likeButton.setOnClickListener {
            if(fLike)
                likeButton.setImageResource(R.drawable.ic_nonlike_button_51)
            else
                likeButton.setImageResource(R.drawable.ic_likebutton_51)
            fLike=!fLike
        }

        viewModel.observeProgressTime().observe(viewLifecycleOwner){
            timerTextView.text = it
        }

        viewModel.observePlayerState().observe(viewLifecycleOwner){
            enableButton(it != PlayerViewModel.STATE_DEFAULT)
            changeButtonIcon(it == PlayerViewModel.STATE_PLAYING)
        }

        binding.toolbar.setOnClickListener {
            findNavController().navigateUp()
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