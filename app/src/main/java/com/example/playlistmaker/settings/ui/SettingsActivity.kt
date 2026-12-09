package com.example.playlistmaker.settings.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.playlistmaker.App
import com.example.playlistmaker.R
import com.example.playlistmaker.creator.Creator
import com.example.playlistmaker.settings.presentation.SettingViewModel
import com.example.playlistmaker.sharing.data.impl.SettingNavigation
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textview.MaterialTextView

class SettingsActivity : AppCompatActivity() {
    private lateinit var viewModel: SettingViewModel
    private lateinit var settingNavigation: SettingNavigation

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        settingNavigation = SettingNavigation(this)
        viewModel = SettingViewModel(Creator.provideSettingInteractor(this))

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val themeSwitcher = findViewById<SwitchMaterial>(R.id.themeSwitcher)
        viewModel.observeNightMode().observe(this){
            themeSwitcher.isChecked = it
        }

        themeSwitcher.setOnCheckedChangeListener { switcher, checked ->
            (applicationContext as App).switchTheme(checked)
            viewModel.changeNightMode(checked)
        }

        findViewById<MaterialTextView>(R.id.share).setOnClickListener {
            settingNavigation.share()
        }

        findViewById<MaterialTextView>(R.id.support).setOnClickListener {
            settingNavigation.support()
        }

        findViewById<MaterialTextView>(R.id.doc).setOnClickListener {
            settingNavigation.doc()
        }
    }
}