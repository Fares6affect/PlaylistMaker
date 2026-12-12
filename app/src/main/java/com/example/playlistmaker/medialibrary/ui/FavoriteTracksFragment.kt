package com.example.playlistmaker.medialibrary.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.playlistmaker.medialibrary.presentation.FavoriteTracksViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import com.example.playlistmaker.databinding.FragmentFavoritetracksBinding

class FavoriteTracksFragment: Fragment() {

    companion object{
        fun newInstance() = FavoriteTracksFragment().apply {

        }
    }

    private val favoriteTracksViewModel: FavoriteTracksViewModel by viewModel {
        parametersOf()
    }

    private lateinit var binding: FragmentFavoritetracksBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentFavoritetracksBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }
}