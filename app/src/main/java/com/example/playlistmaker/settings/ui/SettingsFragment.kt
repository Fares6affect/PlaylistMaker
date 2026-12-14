package com.example.playlistmaker.settings.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.playlistmaker.App
import com.example.playlistmaker.databinding.FragmentSettingBinding
import com.example.playlistmaker.settings.presentation.SettingViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class SettingsFragment : Fragment() {
    private val viewModel: SettingViewModel by viewModel()
    private lateinit var binding: FragmentSettingBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSettingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val themeSwitcher = binding.themeSwitcher
        viewModel.observeNightMode().observe(viewLifecycleOwner){
            themeSwitcher.isChecked = it
        }

        themeSwitcher.setOnCheckedChangeListener { switcher, checked ->
            (requireContext().applicationContext as App).switchTheme(checked)
            viewModel.changeNightMode(checked)
        }

        binding.share .setOnClickListener {
            viewModel.onShareClicked()
        }

        binding.support.setOnClickListener {
            viewModel.onSupportClicked()
        }

        binding.doc.setOnClickListener {
            viewModel.onDocClicked()
        }
    }
}