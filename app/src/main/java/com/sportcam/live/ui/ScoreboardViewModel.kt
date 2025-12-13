package com.sportcam.live.ui

import android.net.Uri
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.sportcam.live.model.SportType

class ScoreboardViewModel : ViewModel() {

    // Sport
    private val _sport = MutableLiveData(SportType.SOCCER)
    val sport: LiveData<SportType> = _sport

    // Score
    private val _teamAScore = MutableLiveData(0)
    val teamAScore: LiveData<Int> = _teamAScore

    private val _teamBScore = MutableLiveData(0)
    val teamBScore: LiveData<Int> = _teamBScore

    // Team Names
    private val _teamAName = MutableLiveData("Team A")
    val teamAName: LiveData<String> = _teamAName

    private val _teamBName = MutableLiveData("Team B")
    val teamBName: LiveData<String> = _teamBName

    // Team Logos
    private val _teamALogoUri = MutableLiveData<Uri?>()
    val teamALogoUri: LiveData<Uri?> = _teamALogoUri

    private val _teamBLogoUri = MutableLiveData<Uri?>()
    val teamBLogoUri: LiveData<Uri?> = _teamBLogoUri

    // Timer
    private var countDownTimer: CountDownTimer? = null
    private var countUpHandler: Handler? = null
    private var countUpRunnable: Runnable? = null
    private val _timerText = MutableLiveData("00:00")
    val timerText: LiveData<String> = _timerText
    private val _isTimerRunning = MutableLiveData(false)
    val isTimerRunning: LiveData<Boolean> = _isTimerRunning
    private var timeRemaining: Long = 0

    // Output
    private val _recordLocally = MutableLiveData(false)
    val recordLocally: LiveData<Boolean> = _recordLocally

    private val _streamLive = MutableLiveData(false)
    val streamLive: LiveData<Boolean> = _streamLive

    // Streaming
    private val _isStreaming = MutableLiveData(false)
    val isStreaming: LiveData<Boolean> = _isStreaming

    // Camera settings
    private val _useFrontCamera = MutableLiveData(false)
    val useFrontCamera: LiveData<Boolean> = _useFrontCamera

    // Video quality settings
    enum class VideoQuality(val displayName: String) {
        SD("SD (480p)"),
        HD("HD (720p)"),
        FHD("FHD (1080p)"),
        UHD("UHD (4K)")
    }
    
    private val _videoQuality = MutableLiveData(VideoQuality.FHD)
    val videoQuality: LiveData<VideoQuality> = _videoQuality

    fun setUseFrontCamera(useFront: Boolean) {
        _useFrontCamera.value = useFront
    }

    fun setVideoQuality(quality: VideoQuality) {
        _videoQuality.value = quality
    }

    fun setSport(sport: SportType) {
        pauseTimer()
        _sport.value = sport
        if (sport == SportType.SOCCER) {
            timeRemaining = 0 // Start from 00:00 for soccer
        } else {
        timeRemaining = sport.timerDuration
        }
        updateTimerText()
    }

    fun setTeamAName(name: String) {
        _teamAName.value = name
    }

    fun setTeamBName(name: String) {
        _teamBName.value = name
    }

    fun setTeamALogo(uri: Uri?) {
        _teamALogoUri.value = uri
    }

    fun setTeamBLogo(uri: Uri?) {
        _teamBLogoUri.value = uri
    }

    fun setOutputOptions(record: Boolean, stream: Boolean) {
        _recordLocally.value = record
        _streamLive.value = stream
    }

    fun incrementTeamA() {
        _teamAScore.value = (_teamAScore.value ?: 0) + 1
    }

    fun decrementTeamA() {
        if ((_teamAScore.value ?: 0) > 0) {
            _teamAScore.value = (_teamAScore.value ?: 0) - 1
        }
    }

    fun incrementTeamB() {
        _teamBScore.value = (_teamBScore.value ?: 0) + 1
    }

    fun decrementTeamB() {
        if ((_teamBScore.value ?: 0) > 0) {
            _teamBScore.value = (_teamBScore.value ?: 0) - 1
        }
    }

    fun toggleTimer() {
        if (_isTimerRunning.value == true) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    fun resetTimer() {
        pauseTimer()
        val currentSport = _sport.value
        if (currentSport == SportType.SOCCER) {
            timeRemaining = 0 // Reset to 00:00 for soccer
        } else {
            timeRemaining = currentSport?.timerDuration ?: 0
        }
        updateTimerText()
    }

    private fun startTimer() {
        _isTimerRunning.value = true
        val currentSport = _sport.value
        
        if (currentSport == SportType.SOCCER) {
            // Count up timer for soccer
            countUpHandler = Handler(Looper.getMainLooper())
            countUpRunnable = object : Runnable {
                override fun run() {
                    if (_isTimerRunning.value == true) {
                        timeRemaining += 1000 // Increment by 1 second
                        updateTimerText()
                        countUpHandler?.postDelayed(this, 1000)
                    }
                }
            }
            countUpHandler?.post(countUpRunnable!!)
        } else {
            // Count down timer for other sports
            countDownTimer = object : CountDownTimer(timeRemaining, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeRemaining = millisUntilFinished
                updateTimerText()
            }

            override fun onFinish() {
                _isTimerRunning.value = false
                // Handle timer finish (e.g., end of period)
            }
        }.start()
        }
    }

    private fun pauseTimer() {
        _isTimerRunning.value = false
        countDownTimer?.cancel()
        countDownTimer = null
        countUpRunnable?.let { countUpHandler?.removeCallbacks(it) }
        countUpRunnable = null
        countUpHandler = null
    }

    private fun updateTimerText() {
        val minutes = (timeRemaining / 1000) / 60
        val seconds = (timeRemaining / 1000) % 60
        _timerText.value = String.format("%02d:%02d", minutes, seconds)
    }

    fun startStream() {
        _isStreaming.value = true
    }

    fun stopStream() {
        _isStreaming.value = false
    }

    override fun onCleared() {
        super.onCleared()
        pauseTimer()
    }
}
