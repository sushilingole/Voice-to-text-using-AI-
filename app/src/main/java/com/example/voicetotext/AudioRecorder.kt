package com.example.voicetotext

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.io.IOException

class AudioRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null

    fun start(outputFile: File) {
        try {
            startRecording(outputFile, MediaRecorder.AudioSource.UNPROCESSED)
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to MIC if UNPROCESSED is not supported
            try {
                startRecording(outputFile, MediaRecorder.AudioSource.MIC)
            } catch (e2: Exception) {
                e2.printStackTrace()
            }
        }
    }

    private fun startRecording(outputFile: File, audioSource: Int) {
        createRecorder().apply {
            setAudioSource(audioSource)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(192000) // High quality for music
            setAudioSamplingRate(44100)
            setOutputFile(outputFile.absolutePath)
            prepare()
            start()
        }
    }

    fun stop() {
        recorder?.apply {
            try {
                stop()
            } catch (e: IllegalStateException) {
                // Called before start completed or not initialized
                e.printStackTrace()
            } catch (e: RuntimeException) {
                // RuntimeException is thrown if no valid audio/video data has been received
                e.printStackTrace()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            reset()
            release()
        }
        recorder = null
    }

    private fun createRecorder(): MediaRecorder {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.also { recorder = it }
    }
}
