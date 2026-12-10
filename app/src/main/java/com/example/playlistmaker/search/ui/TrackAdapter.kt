package com.example.playlistmaker.ui.search

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.playlistmaker.R
import com.example.playlistmaker.player.ui.AudioPlayerActivity
import com.example.playlistmaker.search.domain.models.Track
import java.text.SimpleDateFormat
import java.util.Locale

class TrackAdapter(
    private var tracks: List<Track>,
    private val clickDebounce: () -> Boolean,
    private val clickTrack: (Track) -> Unit
): RecyclerView.Adapter<TrackViewHolder>() {

    private val dateFormat by lazy { SimpleDateFormat("mm:ss", Locale.getDefault()) }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.track_view,parent,false)
        return TrackViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        holder.bind(tracks[position])
        holder.itemView.setOnClickListener {
            if(clickDebounce()) {
                val track = tracks[position]
                clickTrack(track)
                val context = holder.itemView.context
                val intent = Intent(context, AudioPlayerActivity::class.java)
                intent.putExtra("track", track)
                context.startActivity(intent)
            }
        }
    }

    override fun getItemCount(): Int = tracks.size

    fun setTracks(newTracks: List<Track>){
        tracks = newTracks
        notifyDataSetChanged()
    }

}