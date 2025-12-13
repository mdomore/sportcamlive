package com.sportcam.live

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.sportcam.live.databinding.ActivitySettingsBinding
import com.sportcam.live.ui.ScoreboardViewModel

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel = ScoreboardViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get current settings from intent
        val useFrontCamera = intent.getBooleanExtra("useFrontCamera", false)
        val videoQualityOrdinal = intent.getIntExtra("videoQuality", ScoreboardViewModel.VideoQuality.FHD.ordinal)
        val videoQuality = ScoreboardViewModel.VideoQuality.values().getOrNull(videoQualityOrdinal) 
            ?: ScoreboardViewModel.VideoQuality.FHD

        // Set initial values
        viewModel.setUseFrontCamera(useFrontCamera)
        viewModel.setVideoQuality(videoQuality)

        setupUI()
    }

    private fun setupUI() {
        // Camera Selection - Set initial state
        val useFront = viewModel.useFrontCamera.value ?: false
        if (useFront) {
            binding.cameraFront.isChecked = true
        } else {
            binding.cameraBack.isChecked = true
        }

        binding.cameraBack.setOnClickListener {
            viewModel.setUseFrontCamera(false)
        }
        binding.cameraFront.setOnClickListener {
            viewModel.setUseFrontCamera(true)
        }

        // Video Quality Spinner with custom adapter for better readability
        val qualityAdapter = object : android.widget.ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            ScoreboardViewModel.VideoQuality.values().map { it.displayName }
        ) {
            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val textView = view.findViewById<android.widget.TextView>(android.R.id.text1)
                textView?.setTextColor(resources.getColor(android.R.color.white, theme))
                return view
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent)
                val textView = view.findViewById<android.widget.TextView>(android.R.id.text1)
                textView?.setTextColor(resources.getColor(android.R.color.white, theme))
                view.setBackgroundColor(resources.getColor(android.R.color.black, theme))
                return view
            }
        }.apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.videoQualitySpinner.adapter = qualityAdapter
        
        // Set initial selection
        val currentQuality = viewModel.videoQuality.value ?: ScoreboardViewModel.VideoQuality.FHD
        binding.videoQualitySpinner.setSelection(
            ScoreboardViewModel.VideoQuality.values().indexOf(currentQuality)
        )

        binding.videoQualitySpinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val selectedQuality = ScoreboardViewModel.VideoQuality.values()[position]
                    viewModel.setVideoQuality(selectedQuality)
                }

                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            }

        // Save button
        binding.saveButton.setOnClickListener {
            saveSettings()
        }

        // Quit button (cancel without saving)
        binding.quitButton.setOnClickListener {
            finish()
        }

        // Timer Reset button
        binding.timerResetButton.setOnClickListener {
            // Pass reset flag back to MainActivity
            val resultIntent = Intent().apply {
                putExtra("resetTimer", true)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }

    private fun saveSettings() {
        val resultIntent = Intent().apply {
            putExtra("useFrontCamera", viewModel.useFrontCamera.value ?: false)
            putExtra("videoQuality", viewModel.videoQuality.value?.ordinal ?: ScoreboardViewModel.VideoQuality.FHD.ordinal)
        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }
}
