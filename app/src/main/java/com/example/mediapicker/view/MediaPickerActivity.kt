package com.example.mediapicker.view

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mediapicker.R
import com.example.mediapicker.model.MediaItem
import com.example.mediapicker.model.MediaType
import com.example.mediapicker.viewmodel.MediaPickerViewModel
import com.example.mediapicker.viewmodel.MediaUiState
import com.google.android.material.tabs.TabLayout

class MediaPickerActivity : AppCompatActivity() {

    private val viewModel: MediaPickerViewModel by viewModels()

    private lateinit var tabLayout:   TabLayout
    private lateinit var recycler:    RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty:     TextView
    private lateinit var btnNext:     Button
    private lateinit var tvSelected:  TextView

    private val adapter = MediaAdapter(
        onItemClick = { item -> viewModel.toggleSelection(item) },
        isSelected  = { item -> viewModel.isSelected(item) }
    )

    // Permission launcher
    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.all { it }) loadCurrentTab()
        else Toast.makeText(this, "Storage permission required", Toast.LENGTH_LONG).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_media_picker)

        tabLayout   = findViewById(R.id.tab_layout)
        recycler    = findViewById(R.id.rv_media)
        progressBar = findViewById(R.id.progress_bar)
        tvEmpty     = findViewById(R.id.tv_empty)
        btnNext     = findViewById(R.id.btn_next)
        tvSelected  = findViewById(R.id.tv_selected_count)

        recycler.layoutManager = GridLayoutManager(this, 3)
        recycler.adapter        = adapter

        setupTabs()
        observeViewModel()

        btnNext.setOnClickListener {
            val selected = viewModel.selectedItems.value.orEmpty()
            if (selected.isEmpty()) {
                Toast.makeText(this, "Select at least one item", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val uriStrings = ArrayList(selected.map { it.uri.toString() })
            val types      = ArrayList(selected.map { it.type.name })
            startActivity(
                Intent(this, PreviewActivity::class.java).apply {
                    putStringArrayListExtra(PreviewActivity.EXTRA_URIS,  uriStrings)
                    putStringArrayListExtra(PreviewActivity.EXTRA_TYPES, types)
                }
            )
        }

        checkAndRequestPermissions()
    }

    private fun setupTabs() {
        tabLayout.addTab(tabLayout.newTab().setText("Images"))
        tabLayout.addTab(tabLayout.newTab().setText("Videos"))
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                viewModel.switchTab(if (tab.position == 0) MediaType.IMAGE else MediaType.VIDEO)
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(this) { state ->
            when (state) {
                is MediaUiState.Idle    -> Unit
                is MediaUiState.Loading -> showLoading()
                is MediaUiState.Success -> showItems(state.items)
                is MediaUiState.Error   -> showError(state.message)
            }
        }

        viewModel.selectedItems.observe(this) { selected ->
            // Refresh adapter so selection overlays update
            adapter.notifyDataSetChanged()
            val count = selected.size
            tvSelected.text = if (count > 0) "$count selected" else ""
            btnNext.isEnabled = count > 0
        }
    }

    private fun showLoading() {
        progressBar.visibility = View.VISIBLE
        recycler.visibility    = View.GONE
        tvEmpty.visibility     = View.GONE
    }

    private fun showItems(items: List<MediaItem>) {
        progressBar.visibility = View.GONE
        if (items.isEmpty()) {
            recycler.visibility = View.GONE
            tvEmpty.visibility  = View.VISIBLE
        } else {
            tvEmpty.visibility  = View.GONE
            recycler.visibility = View.VISIBLE
            adapter.submitList(items)
        }
    }

    private fun showError(msg: String) {
        progressBar.visibility = View.GONE
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }

    private fun loadCurrentTab() = viewModel.loadImages()

    private fun checkAndRequestPermissions() {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
        else
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)

        val missing = perms.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isEmpty()) loadCurrentTab()
        else permLauncher.launch(missing.toTypedArray())
    }
}
