package dev.hadi892.gta9pdiagnostic

import androidx.activity.ComponentActivity
import android.os.Build
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private lateinit var report: String

    private val saveReport = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        if (uri != null) contentResolver.openOutputStream(uri)?.use {
            it.write(report.toByteArray(Charsets.UTF_8))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val kernel = System.getProperty("os.version") ?: "unknown"
        val soc = if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL else "not exposed"
        val expectedModel = Build.MODEL == "SM-X216B"
        val expectedSoc = soc.contains("SM6375", ignoreCase = true) ||
            soc.contains("Snapdragon 695", ignoreCase = true)
        val expectedKernel = kernel.startsWith("6.1.128")
        val expectedBuild = Build.DISPLAY.contains("X216BXXSCEZEB", ignoreCase = true)
        val checks = listOf(
            "Model SM-X216B" to expectedModel,
            "SoC SM6375 / Snapdragon 695" to expectedSoc,
            "Kernel 6.1.128" to expectedKernel,
            "Build X216BXXSCEZEB" to expectedBuild
        )

        report = buildString {
            appendLine("Galaxy Tab A9+ 5G diagnostic report")
            appendLine("Generated: " + SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US).format(Date()))
            appendLine("Manufacturer: ${Build.MANUFACTURER}")
            appendLine("Model: ${Build.MODEL}")
            appendLine("Device: ${Build.DEVICE}")
            appendLine("SoC: $soc")
            appendLine("Kernel release: $kernel")
            appendLine("Build display: ${Build.DISPLAY}")
            appendLine("Fingerprint: ${Build.FINGERPRINT}")
            appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
            appendLine("Security patch: ${Build.VERSION.SECURITY_PATCH}")
            appendLine("ABIs: ${Build.SUPPORTED_ABIS.joinToString()}")
            appendLine()
            checks.forEach { (name, ok) -> appendLine("${if (ok) "MATCH" else "MISMATCH"}: $name") }
            appendLine()
            appendLine("KernelSU support: NOT VERIFIED")
            appendLine("CVE-2026-43499 status: NOT VERIFIED")
            appendLine("No exploit, root command, payload download, or kernel modification is included.")
        }

        val title = TextView(this).apply {
            text = "Galaxy Tab A9+ 5G\nDevice Diagnostic"
            textSize = 23f
            setPadding(24, 24, 24, 12)
        }
        val details = TextView(this).apply {
            textSize = 16f
            setPadding(24, 12, 24, 24)
            text = report + "\n\nCompatibility result: " +
                if (checks.all { it.second }) "DEVICE IDENTIFIERS MATCH" else "IDENTIFIER MISMATCH"
        }
        val save = Button(this).apply {
            text = "Save diagnostic report"
            setOnClickListener { saveReport.launch("gta9p-diagnostic-report.txt") }
        }
        val share = Button(this).apply {
            text = "Share report"
            setOnClickListener {
                startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, report)
                }, "Share diagnostic report"))
            }
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(title)
            addView(details)
            addView(save)
            addView(share)
        }
        setContentView(ScrollView(this).apply { addView(column) })
    }
}
