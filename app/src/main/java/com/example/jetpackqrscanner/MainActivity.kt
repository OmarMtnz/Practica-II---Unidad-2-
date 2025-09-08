package com.example.jetpackqrscanner

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.jetpackqrscanner.ui.theme.JetPackQRScannerTheme
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import java.util.UUID

class MainActivity : ComponentActivity() {

    private val textResult = mutableStateOf("")

    private val barCodeLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents == null) {
            Toast.makeText(this, "Cancelado", Toast.LENGTH_LONG).show()
        } else {
            textResult.value = result.contents
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showCamera()
        } else {
            Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_LONG).show()
        }
    }

    private fun showCamera() {
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("Escanea el código QR")
            setCameraId(0)
            setBeepEnabled(false)
            setOrientationLocked(false)
        }
        barCodeLauncher.launch(options)
    }

    private fun checkCameraPermission(context: Context) {
        when {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                showCamera()
            }
            shouldShowRequestPermissionRationale(android.Manifest.permission.CAMERA) -> {
                Toast.makeText(this, "Se necesita permiso de cámara", Toast.LENGTH_LONG).show()
            }
            else -> {
                requestPermissionLauncher.launch(android.Manifest.permission.CAMERA)
            }
        }
    }

    /** Genera un bitmap QR a partir de un texto */
    private fun generarQrDesde(texto: String): Bitmap {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(texto, BarcodeFormat.QR_CODE, 512, 512)
        val bmp = Bitmap.createBitmap(512, 512, Bitmap.Config.RGB_565)
        for (x in 0 until 512) {
            for (y in 0 until 512) {
                bmp.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        return bmp
    }

    /** Genera un QR con contenido aleatorio */
    private fun generarQrAleatorio(): Bitmap {
        val textoAleatorio = "QR-" + UUID.randomUUID().toString()
        return generarQrDesde(textoAleatorio)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            JetPackQRScannerTheme {
                var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
                var mensaje by remember { mutableStateOf("") }

                // 🔹 Al iniciar: mostrar un QR predeterminado
                LaunchedEffect(Unit) {
                    val textoPredeterminado = "QR-PREDETERMINADO-1234" // ← cámbialo si quieres
                    qrBitmap = generarQrDesde(textoPredeterminado)
                    mensaje = "Código Predeterminado"
                }

                Scaffold(
                    bottomBar = {
                        BottomAppBar {
                            Button(
                                onClick = {
                                    qrBitmap = generarQrAleatorio()
                                    mensaje = "Código Nuevo Generado"
                                },
                                modifier = Modifier.padding(8.dp)
                            ) {
                                Text("Generar QR aleatorio")
                            }
                        }
                    },
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = { checkCameraPermission(this@MainActivity) }
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.qr_scan),
                                contentDescription = "QR Scanner"
                            )
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Imagen del QR actual
                        qrBitmap?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = "QR generado",
                                modifier = Modifier.size(220.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Mensaje en pantalla
                        Text(
                            text = mensaje,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            }
        }
    }
}

