package com.industry.assistant.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.IOException
import java.util.UUID

class VoiceService(private val context: Context) {
    
    private var mediaRecorder: MediaRecorder? = null
    private var audioFile: File? = null
    
    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording

    private val _transcriptionText = MutableStateFlow("")
    val transcriptionText: StateFlow<String> = _transcriptionText

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun hasAudioPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    suspend fun startRecording(): Boolean {
        if (!hasAudioPermission()) {
            _errorMessage.value = "需要录音权限"
            return false
        }

        try {
            audioFile = File(context.externalCacheDir, "recording_${UUID.randomUUID()}.m4a")
            
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(audioFile?.absolutePath)
                prepare()
                start()
            }
            
            _isRecording.value = true
            _errorMessage.value = null
            return true
        } catch (e: IOException) {
            _errorMessage.value = "录音启动失败: ${e.message}"
            return false
        }
    }

    suspend fun stopRecording(): File? {
        return try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            _isRecording.value = false
            audioFile
        } catch (e: Exception) {
            _errorMessage.value = "录音停止失败: ${e.message}"
            null
        }
    }

    fun simulateTranscription(audioFile: File?): String {
        _transcriptionText.value = "语音识别功能需要阿里云语音识别SDK，此处为模拟文本"
        return _transcriptionText.value
    }

    fun clearTranscription() {
        _transcriptionText.value = ""
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
