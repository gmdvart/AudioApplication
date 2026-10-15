package com.example.audioapplication.presentation.main

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.audioapplication.appComponent
import com.example.audioapplication.databinding.ActivityMainBinding
import com.example.audioapplication.presentation.adapter.TrackListItemAdapter
import com.example.audioapplication.presentation.util.collectLatestState
import javax.inject.Inject

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var activityResultLauncher: ActivityResultLauncher<Array<String>>

    private val viewModel: MainActivityViewModel by viewModels { factory }
    @Inject
    lateinit var factory: MainActivityViewModel.Factory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        handleEdgeToEdge()

        activityResultLauncher =
            registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
                if (permissions[Manifest.permission.WAKE_LOCK] == true
                    && permissions[Manifest.permission.READ_MEDIA_AUDIO] == true
                ) {
                    applicationContext.appComponent.inject(this)
                    binding.collectTracks()
                } else {
                    binding.permissionsAreRequiredTextView.visibility = View.VISIBLE
                }
            }
        activityResultLauncher.launch(
            arrayOf(
                Manifest.permission.WAKE_LOCK,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_AUDIO else ""
            )
        )
    }

    private fun handleEdgeToEdge() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val topBar = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.updatePadding(
                left = topBar.left,
                right = topBar.right,
                top = topBar.top,
                bottom = topBar.bottom
            )

            WindowInsetsCompat.CONSUMED
        }
    }

    private fun ActivityMainBinding.collectTracks() {
        val adapter = TrackListItemAdapter { position, trackItem -> viewModel.selectTrack(position) }
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this@MainActivity)

        collectLatestState(viewModel.trackItems) { trackItems ->
            adapter.submitList(trackItems)
        }
    }

    companion object {
        const val TAG = "MainActivity"
    }
}