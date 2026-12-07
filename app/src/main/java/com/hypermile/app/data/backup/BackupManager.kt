package com.hypermile.app.data.backup

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.FileProvider
import com.hypermile.app.data.repository.BackupSnapshot
import com.hypermile.app.data.repository.HyperMileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class BackupManager(
    private val context: Context,
    private val repository: HyperMileRepository
) {
    private val timestampFormatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmm")

    fun suggestJsonFileName(): String =
        "hypermile-backup-${LocalDateTime.now().format(timestampFormatter)}.json"

    fun suggestCsvFileName(): String =
        "hypermile-records-${LocalDateTime.now().format(timestampFormatter)}.csv"

    suspend fun writeJsonBackupToUri(uri: Uri): Int = withContext(Dispatchers.IO) {
        val snapshot = repository.getSnapshotForBackup()
        val content = BackupSerializer.encode(snapshot)
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(content.toByteArray(Charsets.UTF_8))
        } ?: error("无法写入目标文件")
        snapshot.records.size
    }

    suspend fun writeCsvToUri(uri: Uri): Int = withContext(Dispatchers.IO) {
        val snapshot = repository.getSnapshotForBackup()
        val csv = CsvExporter.export(snapshot.records, snapshot.vehicles)
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(csv.toByteArray(Charsets.UTF_8))
        } ?: error("无法写入目标 CSV 文件")
        snapshot.records.size
    }

    suspend fun parseJsonBackupFromUri(uri: Uri): BackupSnapshot = withContext(Dispatchers.IO) {
        val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.readBytes().toString(Charsets.UTF_8)
        } ?: error("无法读取备份文件")
        BackupSerializer.decode(raw)
    }

    /**
     * Packages the latest JSON backup into cacheDir/exports and returns a ready-to-launch Intent
     * targeting Google Drive ("Save to Drive") if installed, falling back to Android Share Sheet.
     */
    suspend fun createGoogleDriveUploadIntent(): Intent = withContext(Dispatchers.IO) {
        val snapshot = repository.getSnapshotForBackup()
        val content = BackupSerializer.encode(snapshot)
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        // Clean stale temporary exports to avoid unbounded cache growth
        exportsDir.listFiles()?.forEach { file ->
            if (file.isFile && file.name.startsWith("hypermile-backup-")) {
                file.delete()
            }
        }
        val outFile = File(exportsDir, suggestJsonFileName())
        outFile.writeText(content, Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )

        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, outFile.name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val driveIntent = Intent(baseIntent).setPackage(GOOGLE_DRIVE_PACKAGE)
        val hasGoogleDrive = context.packageManager
            .queryIntentActivities(driveIntent, PackageManager.MATCH_DEFAULT_ONLY)
            .isNotEmpty()

        if (hasGoogleDrive) {
            driveIntent
        } else {
            Intent.createChooser(baseIntent, "上传备份到 Google Drive 或其他应用")
        }
    }

    companion object {
        private const val GOOGLE_DRIVE_PACKAGE = "com.google.android.apps.docs"
    }
}
