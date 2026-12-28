package com.beanie.tts.tts

import android.content.res.AssetManager
import com.beanie.tts.diagnostics.TtsDiagnostics
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.min

class PiperSynthesizer(
    private val assets: AssetManager,
    private val filesDir: File
) : Synthesizer {
    private data class ModelFiles(
        val model: String,
        val tokens: String
    )

    private val modelFiles = mapOf(
        "en_female" to ModelFiles(
            model = "$ASSET_DIR/en_US-amy-medium.onnx",
            tokens = "$ASSET_DIR/amy-tokens.txt"
        ),
        "en_male" to ModelFiles(
            model = "$ASSET_DIR/en_US-joe-medium.onnx",
            tokens = "$ASSET_DIR/joe-tokens.txt"
        )
    )

    private val stopRequested = AtomicBoolean(false)
    private var loadedVoiceId: String? = null
    private var tts: OfflineTts? = null

    override val language: String = "en"
    override val isReady: Boolean = true
    override var sampleRate: Int = DEFAULT_SAMPLE_RATE
        private set

    override fun load(voice: Voice): Boolean {
        val files = modelFiles[voice.id] ?: return false
        stopRequested.set(false)
        if (loadedVoiceId != voice.id) {
            val modelSize = assetSize(files.model, uncompressed = true)
            check(modelSize > 0) { "Voice model is empty: ${files.model}" }
            val tokensSize = assetSize(files.tokens)
            check(tokensSize > 0) { "Voice tokens are empty: ${files.tokens}" }
            TtsDiagnostics.info("Model file found: yes, path=${files.model}, size=$modelSize bytes")
            TtsDiagnostics.info("Token file found: yes, path=${files.tokens}, size=$tokensSize bytes")
            val espeakDataDir = prepareEspeakData()

            val previous = tts
            tts = null
            loadedVoiceId = null
            previous?.release()
            val vits = OfflineTtsVitsModelConfig(
                model = files.model,
                tokens = files.tokens,
                dataDir = espeakDataDir.absolutePath
            )
            val config = OfflineTtsConfig(
                model = OfflineTtsModelConfig(vits = vits, numThreads = 2),
                maxNumSentences = 1
            )
            TtsDiagnostics.info("Initializing sherpa-onnx and loading voice ${voice.id}")
            TtsDiagnostics.info(
                "Loading sherpa-onnx JNI library for ${android.os.Build.SUPPORTED_ABIS.firstOrNull()}"
            )
            val engine = try {
                OfflineTts(assets, config)
            } catch (e: LinkageError) {
                TtsDiagnostics.error(null, "Could not load sherpa-onnx native library", e)
                throw e
            }
            val engineSampleRate = engine.sampleRate()
            if (engineSampleRate <= 0 || engine.numSpeakers() <= 0) {
                engine.release()
                error("Piper voice ${voice.id} failed to load from app assets")
            }
            tts = engine
            loadedVoiceId = voice.id
            sampleRate = engineSampleRate
            TtsDiagnostics.info(
                "Model loaded OK: voice=${voice.id}, sampleRate=$sampleRate, speakers=${engine.numSpeakers()}"
            )
        }
        return true
    }

    override fun synthesize(text: String, rate: Float, pitch: Float): ShortArray {
        val engine = checkNotNull(tts) { "No Piper voice model has been loaded" }
        TtsDiagnostics.info("Synthesis started: voice=$loadedVoiceId, chars=${text.length}")
        val audio = engine.generateWithCallback(
            text = text,
            sid = 0,
            speed = rate.coerceIn(0.5f, 2.0f)
        ) {
            if (stopRequested.get()) 0 else 1
        }
        if (stopRequested.get()) return ShortArray(0)
        check(text.isBlank() || audio.samples.isNotEmpty()) {
            "Synthesis returned no audio for voice $loadedVoiceId"
        }
        check(text.isBlank() || audio.sampleRate == sampleRate) {
            "Piper sample-rate mismatch: model=$sampleRate generated=${audio.sampleRate}"
        }

        val samples = shiftPitch(audio.samples, pitch.coerceIn(0.5f, 2.0f))
        val pcm = ShortArray(samples.size) { index ->
            (samples[index].coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        TtsDiagnostics.info("Samples generated: ${pcm.size}, sampleRate=$sampleRate")
        return pcm
    }

    override fun stop() {
        stopRequested.set(true)
    }

    override fun shutdown() {
        stop()
        tts?.release()
        tts = null
        loadedVoiceId = null
    }

    private fun shiftPitch(samples: FloatArray, pitch: Float): FloatArray {
        if (abs(pitch - 1f) < 0.001f || samples.isEmpty()) return samples
        val outputSize = (samples.size / pitch).toInt().coerceAtLeast(1)
        return FloatArray(outputSize) { index ->
            val sourcePosition = index * pitch
            val left = sourcePosition.toInt().coerceAtMost(samples.lastIndex)
            val right = min(left + 1, samples.lastIndex)
            val fraction = sourcePosition - left
            samples[left] * (1f - fraction) + samples[right] * fraction
        }
    }

    private fun assetSize(path: String, uncompressed: Boolean = false): Long {
        return try {
            if (uncompressed) {
                assets.openFd(path).use { it.length }
            } else {
                assets.open(path).use { input ->
                    val buffer = ByteArray(COPY_BUFFER_SIZE)
                    var size = 0L
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        size += count
                    }
                    size
                }
            }
        } catch (e: Exception) {
            TtsDiagnostics.error(
                null,
                if (uncompressed) "Required asset is missing or not packaged uncompressed: $path"
                else "Required asset is missing: $path",
                e
            )
            throw IllegalStateException("Cannot open required voice asset: $path", e)
        }
    }

    private fun prepareEspeakData(): File = synchronized(ESPEAK_LOCK) {
        val parent = File(filesDir, "beanie-tts/piper")
        val destination = File(parent, "espeak-ng-data")
        val readyMarker = File(parent, ".espeak-ng-data-ready")
        check(parent.isDirectory || parent.mkdirs()) { "Cannot create app voice-data directory: $parent" }

        if (readyMarker.isFile && readyMarker.readText() == ESPEAK_VERSION &&
            hasRequiredEspeakFiles(destination)
        ) {
            TtsDiagnostics.info("eSpeak data ready: ${destination.absolutePath} (reusing extracted files)")
            return@synchronized destination
        }

        readyMarker.delete()
        TtsDiagnostics.info("Extracting bundled eSpeak data to ${destination.absolutePath}")
        val copied = copyAssetTree("$ASSET_DIR/espeak-ng-data", destination)
        check(hasRequiredEspeakFiles(destination)) {
            "Bundled eSpeak data is incomplete at ${destination.absolutePath}"
        }
        readyMarker.writeText(ESPEAK_VERSION)
        check(readyMarker.isFile) { "Cannot mark extracted eSpeak data as ready: $readyMarker" }
        TtsDiagnostics.info(
            "eSpeak data extracted: ${copied.first} files, ${copied.second} bytes at ${destination.absolutePath}"
        )
        destination
    }

    private fun copyAssetTree(assetPath: String, destination: File): Pair<Int, Long> {
        val children = assets.list(assetPath)
        if (!children.isNullOrEmpty()) {
            check(destination.exists() || destination.mkdirs()) {
                "Cannot create eSpeak data directory: $destination"
            }
            var fileCount = 0
            var byteCount = 0L
            for (child in children) {
                val copied = copyAssetTree("$assetPath/$child", File(destination, child))
                fileCount += copied.first
                byteCount += copied.second
            }
            return fileCount to byteCount
        }

        val parent = destination.parentFile
        check(parent != null && (parent.isDirectory || parent.mkdirs())) {
            "Cannot create parent directory for eSpeak asset: $destination"
        }
        var byteCount = 0L
        assets.open(assetPath).use { input ->
            FileOutputStream(destination).use { output ->
                val buffer = ByteArray(COPY_BUFFER_SIZE)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    output.write(buffer, 0, count)
                    byteCount += count
                }
            }
        }
        check(byteCount > 0) { "Bundled eSpeak asset is empty: $assetPath" }
        return 1 to byteCount
    }

    private fun hasRequiredEspeakFiles(directory: File): Boolean =
        directory.isDirectory &&
            listOf("phondata", "phonindex", "en_dict").all { name ->
                val file = File(directory, name)
                file.isFile && file.length() > 0
            }

    private companion object {
        const val ASSET_DIR = "voices/piper"
        const val DEFAULT_SAMPLE_RATE = 22050
        const val COPY_BUFFER_SIZE = 16 * 1024
        const val ESPEAK_VERSION = "1"
        val ESPEAK_LOCK = Any()
    }
}
