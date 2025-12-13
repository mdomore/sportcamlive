package com.sportcam.live

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executor
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.effects.OverlayEffect
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.util.Consumer
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.sportcam.live.databinding.ActivityMainBinding
import com.sportcam.live.model.SportType
import com.sportcam.live.ui.ScoreboardViewModel
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel = ScoreboardViewModel()

    private var videoCapture: VideoCapture<Recorder>? = null
    private var recording: Recording? = null
    private var cameraProvider: ProcessCameraProvider? = null
    
    // Cached dimensions for overlay drawing (position is fixed at top-left)
    private var overlayWidth: Int = 0
    private var overlayHeight: Int = 0

    // Settings launcher
    private val settingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val useFrontCamera = data?.getBooleanExtra("useFrontCamera", false) ?: false
            val videoQualityOrdinal = data?.getIntExtra("videoQuality", ScoreboardViewModel.VideoQuality.FHD.ordinal)
                ?: ScoreboardViewModel.VideoQuality.FHD.ordinal
            val videoQuality = ScoreboardViewModel.VideoQuality.values().getOrNull(videoQualityOrdinal)
                ?: ScoreboardViewModel.VideoQuality.FHD
            val resetTimer = data?.getBooleanExtra("resetTimer", false) ?: false

            // Update settings
            viewModel.setUseFrontCamera(useFrontCamera)
            viewModel.setVideoQuality(videoQuality)

            // Reset timer if requested
            if (resetTimer) {
                viewModel.resetTimer()
            }

            // Restart camera with new settings
            restartCamera()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sport = intent.getStringExtra("sport")
        val teamAName = intent.getStringExtra("teamAName")
        val teamBName = intent.getStringExtra("teamBName")
        val teamALogoUri = intent.getStringExtra("teamALogoUri")?.let { Uri.parse(it) }
        val teamBLogoUri = intent.getStringExtra("teamBLogoUri")?.let { Uri.parse(it) }
        val recordLocally = intent.getBooleanExtra("recordLocally", false)
        val streamLive = intent.getBooleanExtra("streamLive", false)

        viewModel.setSport(SportType.values().find { it.displayName == sport } ?: SportType.SOCCER)
        viewModel.setTeamAName(teamAName ?: "Team A")
        viewModel.setTeamBName(teamBName ?: "Team B")
        viewModel.setTeamALogo(teamALogoUri)
        viewModel.setTeamBLogo(teamBLogoUri)
        viewModel.setOutputOptions(recordLocally, streamLive)

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
        }

        setupUI()
        
        // Ensure scoreboard is visible and on top
        binding.scoreboardOverlay.root.visibility = View.VISIBLE
        binding.scoreboardOverlay.root.bringToFront()
        
        // Set initial values immediately (before LiveData observers fire)
        val teamANameValue = teamAName ?: "Team A"
        val teamBNameValue = teamBName ?: "Team B"
        
        // Force layout and measurement before setting text
        binding.scoreboardOverlay.root.post {
            binding.scoreboardOverlay.teamAName.text = teamANameValue
            binding.scoreboardOverlay.teamBName.text = teamBNameValue
            binding.scoreboardOverlay.teamAScore.text = "0"
            binding.scoreboardOverlay.teamBScore.text = "0"
            binding.scoreboardOverlay.timerText.text = "00:00"
            
            // Update control panel labels - full name in portrait, truncate to 10 chars in landscape
            val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            val displayTeamA = if (isLandscape && teamANameValue.length > 10) teamANameValue.substring(0, 10) else teamANameValue
            val displayTeamB = if (isLandscape && teamBNameValue.length > 10) teamBNameValue.substring(0, 10) else teamBNameValue
            binding.controlPanel.teamALabel.text = displayTeamA
            binding.controlPanel.teamBLabel.text = displayTeamB
            
            // Make sure text is visible
            binding.scoreboardOverlay.teamAName.visibility = View.VISIBLE
            binding.scoreboardOverlay.teamBName.visibility = View.VISIBLE
            binding.scoreboardOverlay.teamAScore.visibility = View.VISIBLE
            binding.scoreboardOverlay.teamBScore.visibility = View.VISIBLE
            
            Log.d(TAG, "Scoreboard initialized - Team A: $teamANameValue, Team B: $teamBNameValue")
        }
        
        observeViewModel()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        
        try {
            // Stop recording if active before configuration change
            if (recording != null) {
                stopRecording()
            }
            
            // Unbind camera before recreating views
            cameraProvider?.unbindAll()
            cameraProvider = null
            videoCapture = null
            
            // Reset cached overlay dimensions
            overlayWidth = 0
            overlayHeight = 0
            
            // Recreate binding with new layout
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            // Re-initialize UI
            setupUI()
            
            // Ensure scoreboard is visible and on top
            binding.scoreboardOverlay.root.visibility = View.VISIBLE
            binding.scoreboardOverlay.root.bringToFront()
            
            // Re-initialize scoreboard values
            binding.scoreboardOverlay.root.post {
                val teamANameValue = viewModel.teamAName.value ?: "Team A"
                val teamBNameValue = viewModel.teamBName.value ?: "Team B"
                
                binding.scoreboardOverlay.teamAName.text = teamANameValue
                binding.scoreboardOverlay.teamBName.text = teamBNameValue
                binding.scoreboardOverlay.teamAScore.text = (viewModel.teamAScore.value ?: 0).toString()
                binding.scoreboardOverlay.teamBScore.text = (viewModel.teamBScore.value ?: 0).toString()
                binding.scoreboardOverlay.timerText.text = viewModel.timerText.value ?: "00:00"
                
                // Update control panel labels - truncate to first 4 characters
                val truncatedTeamA = if (teamANameValue.length > 4) teamANameValue.substring(0, 4) else teamANameValue
                val truncatedTeamB = if (teamBNameValue.length > 4) teamBNameValue.substring(0, 4) else teamBNameValue
                binding.controlPanel.teamALabel.text = truncatedTeamA
                binding.controlPanel.teamBLabel.text = truncatedTeamB
                
                // Make sure text is visible
                binding.scoreboardOverlay.teamAName.visibility = View.VISIBLE
                binding.scoreboardOverlay.teamBName.visibility = View.VISIBLE
                binding.scoreboardOverlay.teamAScore.visibility = View.VISIBLE
                binding.scoreboardOverlay.teamBScore.visibility = View.VISIBLE
            }
            
            // Re-observe view model (observers are automatically cleaned up when activity is destroyed)
            observeViewModel()
            
            // Re-start the camera to bind to the new PreviewView with overlay
            if (allPermissionsGranted()) {
                startCamera()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during configuration change", e)
            // If something goes wrong, try to recover
            if (allPermissionsGranted()) {
                startCamera()
            }
        }
    }

    private fun setupUI() {
        binding.controlPanel.teamAIncrement.setOnClickListener { viewModel.incrementTeamA() }
        binding.controlPanel.teamADecrement.setOnClickListener { viewModel.decrementTeamA() }
        binding.controlPanel.teamBIncrement.setOnClickListener { viewModel.incrementTeamB() }
        binding.controlPanel.teamBDecrement.setOnClickListener { viewModel.decrementTeamB() }

        binding.controlPanel.timerStartPause.setOnClickListener { viewModel.toggleTimer() }
        binding.controlPanel.streamButton.setOnClickListener {
            if (recording != null) {
                stopRecording()
            } else {
                startRecording()
            }
        }

        // Settings link (bottom right)
        binding.settingsLink.setOnClickListener {
            openSettings()
        }
        
        // Initialize recording indicator
        updateRecordingIndicator()
    }

    private fun openSettings() {
        val intent = Intent(this, SettingsActivity::class.java).apply {
            putExtra("useFrontCamera", viewModel.useFrontCamera.value ?: false)
            putExtra("videoQuality", viewModel.videoQuality.value?.ordinal ?: ScoreboardViewModel.VideoQuality.FHD.ordinal)
        }
        settingsLauncher.launch(intent)
    }

    private fun restartCamera() {
        if (recording != null) {
            stopRecording()
        }
        cameraProvider?.unbindAll()
        videoCapture = null
        if (allPermissionsGranted()) {
            startCamera()
        }
    }

    private fun updateRecordingIndicator() {
        val isRecording = viewModel.isStreaming.value == true && viewModel.recordLocally.value == true
        val drawableRes = if (isRecording) {
            R.drawable.recording_indicator_square
        } else {
            R.drawable.recording_indicator_dot
        }
        // Use setCompoundDrawablesWithIntrinsicBounds for better compatibility
        binding.controlPanel.streamButton.setCompoundDrawablesWithIntrinsicBounds(
            drawableRes, 0, 0, 0
        )
    }

    private fun startRecording() {
        val videoCapture = this.videoCapture ?: return

        val name = SimpleDateFormat(FILENAME_FORMAT, Locale.US).format(System.currentTimeMillis())
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/SportCamLive")
            }
        }

        val mediaStoreOutputOptions = MediaStoreOutputOptions
            .Builder(contentResolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
            .setContentValues(contentValues)
            .build()

        recording = videoCapture.output
            .prepareRecording(this, mediaStoreOutputOptions)
            .withAudioEnabled()
            .start(ContextCompat.getMainExecutor(this)) { recordEvent ->
                when (recordEvent) {
                    is VideoRecordEvent.Start -> {
                        viewModel.startStream() // To update button state
                    }
                    is VideoRecordEvent.Finalize -> {
                        if (!recordEvent.hasError()) {
                            val msg = "Video saved: ${recordEvent.outputResults.outputUri}"
                            Toast.makeText(baseContext, msg, Toast.LENGTH_SHORT).show()
                            Log.d(TAG, msg)
                        } else {
                            Log.e(TAG, "Video capture ends with error: ${recordEvent.error}")
                        }
                        recording = null
                        viewModel.stopStream()
                    }
                }
            }
    }

    private fun stopRecording() {
        recording?.stop()
        recording = null
    }

    private fun observeViewModel() {
        viewModel.teamAScore.observe(this) { score ->
            binding.scoreboardOverlay.teamAScore.text = score.toString()
            binding.scoreboardOverlay.teamAScore.visibility = View.VISIBLE
            Log.d(TAG, "Team A score updated: $score")
        }
        viewModel.teamBScore.observe(this) { score ->
            binding.scoreboardOverlay.teamBScore.text = score.toString()
            binding.scoreboardOverlay.teamBScore.visibility = View.VISIBLE
            Log.d(TAG, "Team B score updated: $score")
        }
        viewModel.timerText.observe(this) { 
            binding.scoreboardOverlay.timerText.text = it
            binding.scoreboardOverlay.timerText.visibility = View.VISIBLE
        }
        viewModel.isTimerRunning.observe(this) { 
            binding.controlPanel.timerStartPause.text = if (it) "Timer Pause" else "Timer Start" 
        }
        viewModel.teamAName.observe(this) { name ->
            binding.scoreboardOverlay.teamAName.text = name
            binding.scoreboardOverlay.teamAName.visibility = View.VISIBLE
            // Update control panel label - full name in portrait, truncate to 10 chars in landscape
            val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            val displayName = if (isLandscape && name.length > 10) name.substring(0, 10) else name
            binding.controlPanel.teamALabel.text = displayName
            Log.d(TAG, "Team A name updated: $name")
        }
        viewModel.teamBName.observe(this) { name ->
            binding.scoreboardOverlay.teamBName.text = name
            binding.scoreboardOverlay.teamBName.visibility = View.VISIBLE
            // Update control panel label - full name in portrait, truncate to 10 chars in landscape
            val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            val displayName = if (isLandscape && name.length > 10) name.substring(0, 10) else name
            binding.controlPanel.teamBLabel.text = displayName
            Log.d(TAG, "Team B name updated: $name")
        }
        viewModel.teamALogoUri.observe(this) { uri ->
            uri?.let { 
                binding.scoreboardOverlay.teamALogo.setImageURI(it)
            }
        }
        viewModel.teamBLogoUri.observe(this) { uri ->
            uri?.let { 
                binding.scoreboardOverlay.teamBLogo.setImageURI(it)
            }
        }

        viewModel.isStreaming.observe(this) {
            val isRecording = it && viewModel.recordLocally.value == true
            val text = when {
                it && viewModel.recordLocally.value == true && viewModel.streamLive.value == true -> "Stop Recording and Streaming"
                it && viewModel.recordLocally.value == true -> "Stop Record"
                it && viewModel.streamLive.value == true -> "Stop Streaming"
                else -> "Record"
            }
            binding.controlPanel.streamButton.text = text
            
            // Update recording indicator inside the button
            updateRecordingIndicator()
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProviderInstance: ProcessCameraProvider = cameraProviderFuture.get()
            cameraProvider = cameraProviderInstance

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.cameraPreview.surfaceProvider)
                }

            // Get video quality from ViewModel
            val quality = when (viewModel.videoQuality.value) {
                ScoreboardViewModel.VideoQuality.SD -> Quality.SD
                ScoreboardViewModel.VideoQuality.HD -> Quality.HD
                ScoreboardViewModel.VideoQuality.FHD -> Quality.FHD
                ScoreboardViewModel.VideoQuality.UHD -> Quality.UHD
                else -> Quality.FHD
            }
            val qualitySelector = QualitySelector.fromOrderedList(
                listOf(quality),
                androidx.camera.video.FallbackStrategy.lowerQualityOrHigherThan(quality)
            )
            
            val recorder = Recorder.Builder()
                .setQualitySelector(qualitySelector)
                .build()
            val videoCaptureInstance = VideoCapture.withOutput(recorder)
            videoCapture = videoCaptureInstance

            // Create overlay effect for the scoreboard on video recording
            val scoreboardView = binding.scoreboardOverlay.root
            val overlayHandler = Handler(Looper.getMainLooper())
            
            // VIDEO_CAPTURE = 2 (CameraEffect constant value)
            // Create OverlayEffect using Java helper to avoid Kotlin/Java interop issues
            val errorConsumer = Consumer<Throwable> { error ->
                Log.e(TAG, "Overlay effect error", error)
            }
            val overlayEffect = OverlayEffectHelper.create(
                2, // targets: VIDEO_CAPTURE
                1, // queueDepth  
                overlayHandler, // handler
                errorConsumer // errorListener
            )
            
            // Cache the scoreboard size once when camera starts (position is fixed)
            scoreboardView.post {
                // Measure the view to get its dimensions
                scoreboardView.measure(
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                )
                overlayWidth = scoreboardView.measuredWidth
                overlayHeight = scoreboardView.measuredHeight
                
                // If still not measured, use actual width/height
                if (overlayWidth == 0) overlayWidth = scoreboardView.width
                if (overlayHeight == 0) overlayHeight = scoreboardView.height
                
                Log.d(TAG, "Cached overlay size: w=$overlayWidth, h=$overlayHeight")
            }
            
            // Set up drawing listener to composite the scoreboard onto video frames
            overlayEffect.setOnDrawListener { frame ->
                try {
                    val canvas = frame.overlayCanvas
                    if (canvas != null) {
                        // Get current view dimensions - use actual width/height if available
                        var drawWidth = scoreboardView.width
                        var drawHeight = scoreboardView.height
                        
                        // If view not yet measured, use cached dimensions or measure
                        if (drawWidth <= 0 || drawHeight <= 0) {
                            if (overlayWidth > 0 && overlayHeight > 0) {
                                drawWidth = overlayWidth
                                drawHeight = overlayHeight
                            } else {
                                // Measure the view without affecting its layout
                                scoreboardView.measure(
                                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                                )
                                drawWidth = scoreboardView.measuredWidth
                                drawHeight = scoreboardView.measuredHeight
                            }
                        }
                        
                        if (drawWidth > 0 && drawHeight > 0) {
                            // Use the view's current position for drawing
                            // We'll draw it at a fixed position on the video canvas
                            val marginPx = (16 * resources.displayMetrics.density).toInt()
                            
                            // Save canvas state
                            val saveCount = canvas.save()
                            
                            // Translate canvas to the fixed overlay position
                            canvas.translate(marginPx.toFloat(), marginPx.toFloat())
                            
                            // Clip to the scoreboard dimensions to prevent overflow
                            canvas.clipRect(0f, 0f, drawWidth.toFloat(), drawHeight.toFloat())
                            
                            // Draw the view directly to the canvas at the translated position
                            // This avoids needing to layout the view at (0,0)
                            scoreboardView.draw(canvas)
                            
                            // Restore canvas state
                            canvas.restoreToCount(saveCount)
                        }
                    }
                    true
                } catch (e: Exception) {
                    Log.e(TAG, "Error drawing overlay", e)
                    false
                }
            }

            // Create UseCaseGroup with the overlay effect
            val useCaseGroup = UseCaseGroup.Builder()
                .addUseCase(preview)
                .addUseCase(videoCaptureInstance)
                .addEffect(overlayEffect)
                .build()

            // Get camera selection from ViewModel
            val cameraSelector = if (viewModel.useFrontCamera.value == true) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }

            try {
                cameraProviderInstance.unbindAll()
                cameraProviderInstance.bindToLifecycle(this, cameraSelector, useCaseGroup)
            } catch (exc: Exception) {
                Log.e(TAG, "Use case binding failed", exc)
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                startCamera()
            } else {
                Toast.makeText(this, "Permissions not granted", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clean up camera resources
        try {
            if (recording != null) {
                stopRecording()
            }
            cameraProvider?.unbindAll()
            cameraProvider = null
            videoCapture = null
        } catch (e: Exception) {
            Log.e(TAG, "Error cleaning up camera resources", e)
        }
    }

    companion object {
        private const val TAG = "MainActivity"
        private const val FILENAME_FORMAT = "yyyy-MM-dd-HH-mm-ss-SSS"
        private const val REQUEST_CODE_PERMISSIONS = 10
        private val REQUIRED_PERMISSIONS = mutableListOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        ).apply {
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }.toTypedArray()
    }
}
