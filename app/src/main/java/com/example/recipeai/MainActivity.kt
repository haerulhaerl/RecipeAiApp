package com.example.recipeai

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.recipeai.ui.theme.RecipeAIAppTheme

class MainActivity : ComponentActivity() {

    // Launcher didaftarkan sebagai property class, BUKAN di dalam Composable.
    // Ini WAJIB dipanggil sebelum activity mencapai status STARTED,
    // jadi harus di sini (level class), bukan di dalam setContent.
    private lateinit var requestPermissionLauncher: ActivityResultLauncher<String>

    // Callback sementara untuk menghubungkan hasil izin ke state di Compose
    private var onPermissionResult: ((Boolean) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Daftarkan SEKALI saja di sini
        requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            onPermissionResult?.invoke(isGranted)
        }

        setContent {
            var hasCameraPermission by remember {
                mutableStateOf(
                    ContextCompat.checkSelfPermission(
                        this, Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                )
            }

            // Hubungkan callback ke state Compose
            onPermissionResult = { isGranted -> hasCameraPermission = isGranted }

            // LaunchedEffect(Unit) memastikan kode di dalamnya hanya jalan SEKALI
            // saat pertama kali muncul, bukan berulang setiap recomposition.
            LaunchedEffect(Unit) {
                if (!hasCameraPermission) {
                    requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }

            RecipeAIAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (hasCameraPermission) {
                            CameraScreen()
                        } else {
                            Text("Aplikasi butuh izin kamera untuk mendeteksi bahan makanan")
                        }
                    }
                }
            }
        }
    }
}