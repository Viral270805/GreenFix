package com.example.greenfix

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class WasteScannerActivity : AppCompatActivity() {

    private lateinit var detectedObject: TextView
    private lateinit var binType: TextView
    private lateinit var previewView: PreviewView
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var scanBtn: Button

    private val client = OkHttpClient()
    private val groqApiKey = "gsk_W1d9xt835j7Tz8g5RTe8WGdyb3FYaIb7JUVAP35SkjzCSfZV0DxXgsk_W1d9xt835j7Tz8g5RTe8WGdyb3FYaIb7JUVAP35SkjzCSfZV0DxX" // Replace with your actual Groq API key

    private var latestBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_waste_scanner)

        detectedObject = findViewById(R.id.detectedObject)
        binType = findViewById(R.id.binType)
        previewView = findViewById(R.id.previewView)
        scanBtn = findViewById(R.id.scanBtn)

        cameraExecutor = Executors.newSingleThreadExecutor()

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 10)
        }

        scanBtn.setOnClickListener {
            if (latestBitmap != null) {
                analyzeWithGroq(latestBitmap!!)
            } else {
                Toast.makeText(this, "Camera not ready.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor) { imageProxy ->
                        latestBitmap = imageProxy.toBitmap().rotate(imageProxy.imageInfo.rotationDegrees.toFloat())
                        imageProxy.close()
                    }
                }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalysis)
            } catch (e: Exception) {
                Log.e("GreenFix", "Camera init failed", e)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun analyzeWithGroq(bitmap: Bitmap) {
        scanBtn.isEnabled = false
        detectedObject.text = "Groq AI is Identifying..."
        binType.text = "Processing image..."

        val base64Image = encodeImage(bitmap)

        MainScope().launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    performGroqVisionRequest(base64Image)
                }
                parseGroqResult(result)
            } catch (e: Exception) {
                Log.e("GreenFix", "Groq AI Error", e)
                detectedObject.text = "Error identifying item"
                binType.text = "Check connection or API limit"
            } finally {
                scanBtn.isEnabled = true
            }
        }
    }

    private fun performGroqVisionRequest(base64Image: String): String {
        val prompt = "What is this object? Which waste bin should it go in: Blue (Recycle), Green (Compost), or Red (General)? Answer in 2 lines: Object: [name] \\n Bin: [Color]"
        
        val jsonBody = JsonObject().apply {
            addProperty("model", "llama-3.2-11b-vision-preview")
            val messages = com.google.gson.JsonArray()
            val message = JsonObject().apply {
                addProperty("role", "user")
                val contents = com.google.gson.JsonArray()
                
                contents.add(JsonObject().apply {
                    addProperty("type", "text")
                    addProperty("text", prompt)
                })
                
                contents.add(JsonObject().apply {
                    addProperty("type", "image_url")
                    val imageUrl = JsonObject()
                    imageUrl.addProperty("url", "data:image/jpeg;base64,$base64Image")
                    add("image_url", imageUrl)
                })
                
                add("content", contents)
            }
            messages.add(message)
            add("messages", messages)
        }

        val requestBody = Gson().toJson(jsonBody).toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("https://api.groq.com/openai/v1/chat/completions")
            .addHeader("Authorization", "Bearer $groqApiKey")
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: "Unknown error"
                Log.e("GreenFix", "Groq Error Response: $errorBody")
                throw IOException("Unexpected code $response: $errorBody")
            }
            
            val responseBody = response.body?.string() ?: ""
            val jsonResponse = Gson().fromJson(responseBody, JsonObject::class.java)
            return jsonResponse.getAsJsonArray("choices")
                .get(0).asJsonObject
                .getAsJsonObject("message")
                .get("content").asString
        }
    }

    private fun parseGroqResult(result: String) {
        val lines = result.split("\n")
        detectedObject.text = lines.getOrNull(0)?.trim() ?: result
        binType.text = lines.getOrNull(1)?.trim() ?: ""
    }

    private fun encodeImage(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        // Resize image if it's too large for the API
        val scaledBitmap = if (bitmap.width > 800 || bitmap.height > 800) {
            val scale = 800f / Math.max(bitmap.width, bitmap.height)
            Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
        } else {
            bitmap
        }
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    private fun Bitmap.rotate(degrees: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
    }

    private fun allPermissionsGranted() = ContextCompat.checkSelfPermission(
        this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
