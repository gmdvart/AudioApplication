package com.example.audioapplication.ui

import android.Manifest
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.example.audioapplication.R
import com.example.audioapplication.databinding.ActivityMainBinding
import com.example.audioapplication.ui.main_screen.MainScreenFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var activityResultLauncher: ActivityResultLauncher<Array<String>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        activityResultLauncher =
            registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
                if (permissions[Manifest.permission.WAKE_LOCK] == true
                    && permissions[Manifest.permission.READ_MEDIA_AUDIO] == true
                ) {
                    setUpFragment()
                } else {
                    binding.showPermissionsRequiredScreen()
                }
            }
        activityResultLauncher.launch(
            arrayOf(
                Manifest.permission.WAKE_LOCK,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_AUDIO else ""
            )
        )

    }

    private fun setUpFragment() {
        supportFragmentManager.beginTransaction().apply {
            add(R.id.fragmentContainerView, MainScreenFragment())
            commit()
        }
    }

    private fun ActivityMainBinding.showPermissionsRequiredScreen() {
        permissionsAreRequiredTextView.visibility = View.VISIBLE
    }
}