package com.example.media

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.StatFs
import com.example.model.DeviceSpecs
import java.io.File
import java.util.Locale

object DeviceSpecsInspector {

    fun inspect(context: Context): DeviceSpecs {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRamMb = memInfo.totalMem / (1024L * 1024L)
        val availableRamMb = memInfo.availMem / (1024L * 1024L)

        val dir: File = context.filesDir
        val statFs = StatFs(dir.absolutePath)
        val blockSize = statFs.blockSizeLong
        val totalStorageMb = (statFs.blockCountLong * blockSize) / (1024L * 1024L)
        val freeStorageMb = (statFs.availableBlocksLong * blockSize) / (1024L * 1024L)

        val label = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
        val abis = Build.SUPPORTED_ABIS.joinToString(", ")

        return DeviceSpecs(
            totalRamMb = totalRamMb,
            availableRamMb = availableRamMb,
            isLowRamDevice = memInfo.lowMemory || totalRamMb <= 4200L,
            totalStorageMb = totalStorageMb,
            freeStorageMb = freeStorageMb,
            deviceLabel = label,
            supportedAbis = abis,
        )
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }
}
