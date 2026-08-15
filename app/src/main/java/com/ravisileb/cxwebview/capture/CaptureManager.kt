package com.ravisileb.cxwebview.capture

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CaptureManager(
    private val activity: Activity,
    private val projectionLauncher: ActivityResultLauncher<Intent>
) {
    private val mediaProjectionManager =
        activity.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var isRecording = false

    fun requestProjection() {
        val intent = mediaProjectionManager.createScreenCaptureIntent()
        projectionLauncher.launch(intent)
    }

    fun handleProjectionResult(result: ActivityResult) {
        if (result.resultCode != Activity.RESULT_OK) {
            Log.w(TAG, "Projection denied by user")
            return
        }
        val data = result.data ?: run {
            Log.w(TAG, "Projection data missing")
            return
        }
        mediaProjection = mediaProjectionManager.getMediaProjection(result.resultCode, data)
        Log.d(TAG, "Projection granted")
    }

    fun takeScreenshot() {
        val projection = mediaProjection ?: run {
            requestProjection()
            return
        }
        val metrics = activity.resources.displayMetrics
        val width = metrics.widthPixels
        val height = metrics.heightPixels
        val density = metrics.densityDpi

        val reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        virtualDisplay = projection.createVirtualDisplay(
            "cxwebview-shot",
            width,
            height,
            density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            null
        )

        val image = reader.acquireLatestImage()
        if (image != null) {
            try {
                val bitmap = imageToBitmap(image)
                saveBitmap(bitmap)
            } finally {
                image.close()
            }
        }

        virtualDisplay?.release()
        virtualDisplay = null
        reader.surface.release()
        reader.setOnImageAvailableListener(null, null)
    }

    fun startRecording(): Boolean {
        val projection = mediaProjection ?: run {
            requestProjection()
            return false
        }
        if (isRecording) return false

        val metrics = activity.resources.displayMetrics
        val width = metrics.widthPixels
        val height = metrics.heightPixels
        val density = metrics.densityDpi

        val outputUri = saveRecordingPlaceholderUri()
        val recorder = MediaRecorder()
        recorder.setAudioSource(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder.AudioSource.MIC else MediaRecorder.AudioSource.MIC)
        recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE)
        recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        recorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        recorder.setVideoEncodingBitRate(8_000_000)
        recorder.setVideoFrameRate(30)
        recorder.setVideoSize(width, height)
        recorder.setOutputFile(outputUri)
        recorder.prepare()

        val surface = recorder.surface
        virtualDisplay = projection.createVirtualDisplay(
            "cxwebview-record",
            width,
            height,
            density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            surface,
            null,
            null
        )
        recorder.start()
        isRecording = true
        Log.d(TAG, "Recording started")
        return true
    }

    fun stopRecording() {
        if (!isRecording) return
        try {
            virtualDisplay?.release()
            virtualDisplay = null
        } finally {
            isRecording = false
        }
        Log.d(TAG, "Recording stopped")
    }

    private fun imageToBitmap(image: Image): Bitmap {
        val planes = image.planes
        val buffer = planes[0].buffer
        val pixelStride = planes[0].pixelStride
        val rowStride = planes[0].rowStride
        val rowPadding = rowStride - pixelStride * image.width
        val bitmap = Bitmap.createBitmap(
            image.width + (rowPadding / pixelStride),
            image.height,
            Bitmap.Config.ARGB_8888
        )
        bitmap.copyPixelsFromBuffer(buffer)
        return Bitmap.createScaledBitmap(bitmap, image.width, image.height, false)
    }

    private fun saveBitmap(bitmap: Bitmap) {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val filename = "cxwebview_${timestamp}.png"
        val values = android.content.ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CXWebView")
        }

        val uri = activity.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        uri ?: return
        activity.contentResolver.openOutputStream(uri)?.use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
    }

    private fun saveRecordingPlaceholderUri(): String {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val filename = "cxwebview_${timestamp}.mp4"
        val values = android.content.ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, filename)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/CXWebView")
        }
        val uri = activity.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
        return uri?.toString() ?: ""
    }

    companion object {
        private const val TAG = "CaptureManager"
    }
}
