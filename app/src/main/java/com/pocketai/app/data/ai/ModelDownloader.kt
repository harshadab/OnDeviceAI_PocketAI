package com.pocketai.app.data.ai

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import java.security.MessageDigest

class ModelDownloader @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val expectedSha256 =
        "03e7da1eb1108b50dffaa9bb52cc7bcbad2eb0c66ca990267f480c1e545d2856"

    suspend fun download(
        onProgress: (Int) -> Unit
    ): File = withContext(Dispatchers.IO) {

        val modelFile = File(
            context.filesDir,
            "Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm"
        )

        val tempFile = File(
            context.filesDir,
            "Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm"
        )

        val modelUrl =
            "https://huggingface.co/litert-community/Qwen3-0.6B/resolve/e6bb3e4a1eb3f663153f0c1c12b735d64be657a7/Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm"

        val connection =
            URL(modelUrl).openConnection() as HttpURLConnection

        try {
            connection.connectTimeout = 30_000
            connection.readTimeout = 60_000
            connection.instanceFollowRedirects = true
            connection.connect()

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                error("Download failed: HTTP ${connection.responseCode}")
            }

            val totalBytes = connection.contentLengthLong
            require(totalBytes > 0) {
                "Unable to determine model file size"
            }

            var downloadedBytes = 0L

            connection.inputStream.use { input ->
                tempFile.outputStream().buffered().use { output ->
                    val buffer = ByteArray(16 * 1024)

                    while (true) {
                        coroutineContext.ensureActive()

                        val bytesRead = input.read(buffer)
                        if (bytesRead == -1) break

                        output.write(buffer, 0, bytesRead)
                        downloadedBytes += bytesRead

                        onProgress(
                            ((downloadedBytes * 100) / totalBytes)
                                .toInt()
                        )
                    }
                }
            }

            require(downloadedBytes == totalBytes) {
                "Downloaded file is incomplete"
            }

            val actualSha256 = calculateSha256(tempFile)

            require(actualSha256.equals(expectedSha256, ignoreCase = true)) {
                "Model checksum verification failed"
            }

            require(tempFile.renameTo(modelFile)) {
                "Unable to save downloaded model"
            }

            modelFile
        } catch (exception: Exception) {
            tempFile.delete()
            throw exception
        } finally {
            connection.disconnect()
        }
    }

    fun isModelDownloaded(): Boolean {
        val modelFile = File(
            context.filesDir,
            "Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm"
        )

        return modelFile.exists() && modelFile.length() > 0
    }

    private fun calculateSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")

        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(8192)

            while (true) {
                val bytesRead = input.read(buffer)
                if (bytesRead == -1) break

                digest.update(buffer, 0, bytesRead)
            }
        }

        return digest.digest().joinToString("") {
            "%02x".format(it)
        }
    }

    fun getModelFile(): File {
        return File(
            context.filesDir,
            "Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm"
        )
    }
}
