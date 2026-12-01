package com.example.qpiqueapp.ui.ventas

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.NavHostFragment
import com.example.qpiqueapp.R
import com.example.qpiqueapp.databinding.FragmentEscanearCodigoBinding
import com.example.qpiqueapp.ui.productos.CarritoViewModel
import com.example.qpiqueapp.util.CodigoBarras
import com.google.common.util.concurrent.ListenableFuture
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class EscanearCodigoFragment : Fragment() {

    private var _binding: FragmentEscanearCodigoBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: EscanearCodigoViewModel
    private lateinit var carritoVM: CarritoViewModel

    private var cameraProviderFuture: ListenableFuture<ProcessCameraProvider>? = null
    private var cameraExecutor: ExecutorService? = null
    private val procesando = AtomicBoolean(false)
    private var ultimoCodigoEscaneado: String? = null

    private val solicitarPermisoCamara =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) {
                iniciarCamara()
            } else {
                Toast.makeText(requireContext(), R.string.permiso_camara_requerido, Toast.LENGTH_LONG).show()
                NavHostFragment.findNavController(this).popBackStack()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEscanearCodigoBinding.inflate(inflater, container, false)
        vm = ViewModelProvider(this)[EscanearCodigoViewModel::class.java]
        carritoVM = ViewModelProvider(requireActivity())[CarritoViewModel::class.java]

        observarViewModel()

        if (tienePermisoCamara()) {
            iniciarCamara()
        } else {
            solicitarPermisoCamara.launch(Manifest.permission.CAMERA)
        }

        return binding.root
    }

    private fun observarViewModel() {
        vm.loading.observe(viewLifecycleOwner) { cargando ->
            binding.progressEscaneo.visibility = if (cargando == true) View.VISIBLE else View.GONE
        }

        vm.producto.observe(viewLifecycleOwner) { producto ->
            if (producto == null) return@observe
            procesando.set(false)
            carritoVM.agregarProducto(producto)
            Toast.makeText(
                requireContext(),
                getString(R.string.producto_agregado),
                Toast.LENGTH_SHORT
            ).show()
            NavHostFragment.findNavController(this).popBackStack()
            vm.consumirProducto()
        }

        vm.error.observe(viewLifecycleOwner) { msg ->
            if (msg.isNullOrBlank()) return@observe
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            vm.consumirError()
            binding.previewView.postDelayed({
                procesando.set(false)
                ultimoCodigoEscaneado = null
            }, 1500)
        }
    }

    private fun tienePermisoCamara(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun iniciarCamara() {
        cameraExecutor = Executors.newSingleThreadExecutor()
        cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture?.addListener({
            try {
                val cameraProvider = cameraProviderFuture?.get() ?: return@addListener
                vincularCamara(cameraProvider)
            } catch (e: Exception) {
                Log.e("ESCANEO", "Error iniciando cámara", e)
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun vincularCamara(cameraProvider: ProcessCameraProvider) {
        val preview = Preview.Builder().build().also {
            it.surfaceProvider = binding.previewView.surfaceProvider
        }

        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_CODE_128)
            .build()
        val scanner = BarcodeScanning.getClient(options)
        val executor = cameraExecutor ?: return

        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()

        analysis.setAnalyzer(executor) { imageProxy ->
            procesarImagen(scanner, imageProxy)
        }

        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                viewLifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                analysis
            )
        } catch (e: Exception) {
            Log.e("ESCANEO", "No se pudo vincular la cámara", e)
        }
    }

    private fun procesarImagen(
        scanner: com.google.mlkit.vision.barcode.BarcodeScanner,
        imageProxy: ImageProxy
    ) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                val valor = barcodes.firstOrNull()?.rawValue?.trim().orEmpty()
                if (valor.isNotEmpty()) {
                    manejarCodigo(valor)
                }
            }
            .addOnFailureListener { e ->
                Log.e("ESCANEO", "Error leyendo código", e)
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    private fun manejarCodigo(valor: String) {
        if (!procesando.compareAndSet(false, true)) return
        if (valor == ultimoCodigoEscaneado) {
            procesando.set(false)
            return
        }
        ultimoCodigoEscaneado = valor

        val productoId = CodigoBarras.idDesdeCodigo(valor)
        if (productoId == null) {
            procesando.set(false)
            ultimoCodigoEscaneado = null
            binding.previewView.post {
                Toast.makeText(requireContext(), R.string.codigo_barras_no_reconocido, Toast.LENGTH_SHORT).show()
            }
            return
        }

        binding.previewView.post {
            vm.buscarProductoPorCodigo(productoId)
        }
    }

    override fun onDestroyView() {
        cameraProviderFuture?.get()?.unbindAll()
        cameraExecutor?.shutdown()
        cameraExecutor = null
        super.onDestroyView()
        _binding = null
    }
}
