package com.example.playlistmaker

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.playlistmaker.domain.Creator
import com.example.playlistmaker.domain.api.SettingInteractor
import com.example.playlistmaker.ui.settings.SettingNavigation
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textview.MaterialTextView

class SettingsActivity : AppCompatActivity() {
    private lateinit var settingInteractor: SettingInteractor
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

        settingInteractor = Creator.provideSettingInteractor(this)
        settingNavigation = SettingNavigation(this)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val themeSwitcher = findViewById<SwitchMaterial>(R.id.themeSwitcher)
        themeSwitcher.isChecked = settingInteractor.isNightMode()
        themeSwitcher.setOnCheckedChangeListener { switcher, checked ->
            (applicationContext as App).switchTheme(checked)
            settingInteractor.setNightMode(checked)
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