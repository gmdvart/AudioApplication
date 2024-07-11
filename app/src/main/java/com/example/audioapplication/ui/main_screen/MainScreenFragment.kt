package com.example.audioapplication.ui.main_screen

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.audioapplication.R
import com.example.audioapplication.appComponent
import com.example.audioapplication.databinding.FragmentMainScreenBinding
import com.example.audioapplication.ui.main_screen.components.TrackListViewController
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

class MainScreenFragment : Fragment() {

    private lateinit var binding: FragmentMainScreenBinding

    @Inject
    lateinit var factory: MainScreenViewModel.Factory
    private val viewModel by viewModels<MainScreenViewModel> { factory }

    override fun onAttach(context: Context) {
        context.appComponent.inject(this)
        super.onAttach(context)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMainScreenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.setUpState()
    }

    private fun FragmentMainScreenBinding.setUpState() {
        setUpTrackList()
    }

    private fun FragmentMainScreenBinding.setUpTrackList() {
        val trackListViewController = TrackListViewController(recyclerView) {
            viewModel.onEvent(event = MainScreenEvent.SelectTrack(it))
        }

        viewModel.state.collectLatestState { state ->
            if (state.trackItems.isNotEmpty()) {
                trackListViewController.updateTrackList(state.trackItems)
            }
        }
    }

    private fun <T> Flow<T>.collectLatestState(callback: (T) -> Unit) {
        lifecycleScope.launch {
            collectLatest {
                callback(it)
            }
        }
    }
}