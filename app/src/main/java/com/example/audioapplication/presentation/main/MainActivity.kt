package com.example.audioapplication.presentation.main

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.audioapplication.R
import com.example.audioapplication.appComponent
import com.example.audioapplication.databinding.ActivityMainBinding
import com.example.audioapplication.presentation.adapter.TrackListItemAdapter
import com.example.audioapplication.presentation.main.controller.CollapsedPlayerController
import com.example.audioapplication.presentation.main.controller.ExpandedPlayerController
import com.example.audioapplication.presentation.main.controller.PlayerSheetController
import com.example.audioapplication.presentation.util.collectLatestState
import com.google.android.material.bottomsheet.BottomSheetBehavior
import javax.inject.Inject

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var activityResultLauncher: ActivityResultLauncher<Array<String>>

    private val viewModel: MainActivityViewModel by viewModels { factory }
    @Inject
    lateinit var factory: MainActivityViewModel.Factory

    private lateinit var playerSheetController: PlayerSheetController
    private lateinit var collapsedPlayerController: CollapsedPlayerController
    private lateinit var expandedPlayerController: ExpandedPlayerController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        activityResultLauncher =
            registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
                if (permissions[Manifest.permission.WAKE_LOCK] == true
                    && permissions[Manifest.permission.READ_MEDIA_AUDIO] == true
                ) {
                    applicationContext.appComponent.inject(this)

                    val bottomSheetBehavior = binding.setUpPlayerSheet()
                    playerSheetController = PlayerSheetController(
                        bottomSheetBehavior,
                        binding.recyclerView,
                        resources.getDimensionPixelSize(R.dimen.collapsed_player_height)
                    )
                    collapsedPlayerController = CollapsedPlayerController(
                        binding.collapsedPlayer.viewPager,
                        viewModel::playPause,
                        viewModel::skipToNext,
                        viewModel::skipToPrevious,
                    )
                    expandedPlayerController = ExpandedPlayerController(
                        binding.expandedPlayer,
                        viewModel::playPause,
                        viewModel::skipToNext,
                        viewModel::skipToPrevious,
                        viewModel::seekTo
                    )

                    binding.handleEdgeToEdge()
                    binding.collectPlaybackInfo()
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

    private fun ActivityMainBinding.handleEdgeToEdge() {
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            playerSheetController.onBottomInsetChanged(bars.bottom)
            libraryContainer.updatePadding(top = bars.top)
            expandedPlayer.root.updatePadding(top = bars.top, bottom = bars.bottom)

            insets
        }
    }

    /**
     * Setups the player sheet animation along with its expand and collapsed states.
     *
     * @return BottomSheetBehavior<*> - needed to set up insets in edge-to-edge configuration
     * **/
    private fun ActivityMainBinding.setUpPlayerSheet(): BottomSheetBehavior<*> {
        val bottomSheetBehavior = BottomSheetBehavior.from<FrameLayout>(playerSheet).apply {
            // This flag allows to fully hide FrameLayout under the screen
            isGestureInsetBottomIgnored = true
        }

        val collapsedPlayer = collapsedPlayer.root
        val expandedPlayer = expandedPlayer.root

        fun applyAlpha(value: Float) {
            collapsedPlayer.alpha = (1 - value/0.3f).coerceIn(0f, 1f)
            expandedPlayer.alpha = value/0.6f.coerceIn(0f, 1f)
        }

        bottomSheetBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, state: Int) { }

            override fun onSlide(bottomSheet: View, progress: Float) { applyAlpha(progress) }
        })

        if (bottomSheetBehavior.state == BottomSheetBehavior.STATE_COLLAPSED) applyAlpha(0f)
        else applyAlpha(1f)

        return bottomSheetBehavior
    }

    private fun ActivityMainBinding.collectTracks() {
        // Setting up tracks inside list
        val adapter = TrackListItemAdapter { position, trackItem -> viewModel.selectTrack(position) }
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this@MainActivity)

        collectLatestState(viewModel.trackItems) { trackItems ->
            adapter.submitList(trackItems)
            collapsedPlayerController.submitTracks(trackItems)
        }
    }

    private fun ActivityMainBinding.collectPlaybackInfo() {
        collectLatestState(viewModel.playbackInfoItem) { playbackInfoItem ->
            playbackInfoItem?.let {
                playerSheetController.onTrackSelectionChanged(it.trackItem != null)
                collapsedPlayerController.updatePlaybackInfo(it)
                expandedPlayerController.updatePlaybackInfo(it)
            }
        }
    }

    companion object {
        const val TAG = "MainActivity"
    }
}