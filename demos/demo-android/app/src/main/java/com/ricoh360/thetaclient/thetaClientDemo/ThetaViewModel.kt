package com.ricoh360.thetaclient.thetaClientDemo

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ricoh360.thetaclient.ThetaRepository
import com.ricoh360.thetaclient.capture.PhotoCapture
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.io.asInputStream
import timber.log.Timber

/**
 * ViewModel of Theta
 *
 * @param thetaUrl The endpoint of the theta.
 * @param ioDispatcher CoroutineDispatcher for calling Web API.
 */
class ThetaViewModel(
    private val thetaUrl: String = "http://192.168.1.1:80/",
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private lateinit var thetaRepository: ThetaRepository
    private val _thetaInfoState = MutableStateFlow<ThetaRepository.ThetaInfo?>(null)
    val thetaInfoState: StateFlow<ThetaRepository.ThetaInfo?> = _thetaInfoState
    private val _thetaFilesState = MutableStateFlow<ThetaRepository.ThetaFiles?>(null)
    val thetaFilesState: StateFlow<ThetaRepository.ThetaFiles?> = _thetaFilesState

    private val _previewFlow = MutableStateFlow<Bitmap?>(null)
    val previewFlow: StateFlow<Bitmap?> = _previewFlow.asStateFlow()
    private var previewJob: Job? = null

    // true: connected, false: failed to connect, null: connecting
    private val _connectedState = MutableStateFlow<Boolean?>(null)
    val connectedState: StateFlow<Boolean?> = _connectedState.asStateFlow()

    init {
        runBlocking {
            connect()
        }
    }

    /**
     * Connect to THETA, and get its information and files.
     * The result is notified by connectedState.
     */
    suspend fun connect() {
        _connectedState.value = null
        val repository = withContext(ioDispatcher) {
            // Theta configuration is optional.
            val thetaConfig = ThetaRepository.Config()
            thetaConfig.dateTime = "2023:01:01 12:34:56+09:00" // set current time
            thetaConfig.language = ThetaRepository.LanguageEnum.JA
            thetaConfig.shutterVolume = 40 // 0 to 100
            thetaConfig.sleepDelay = ThetaRepository.SleepDelayEnum.SLEEP_DELAY_5M
            thetaConfig.offDelay = ThetaRepository.OffDelayEnum.DISABLE

            // Client mode authentication settings
//            val clientMode = DigestAuth("THETAXX12345678", "12345678")
//            thetaConfig.clientMode = clientMode

            // e.g. fails if the smartphone is not connected to the Wi-Fi of THETA
            runCatching { ThetaRepository.newInstance(thetaUrl, thetaConfig) }
                .onFailure { Timber.e(it) }
                .getOrNull()
            // ThetaRepository.newInstance(thetaUrl) // You can specify just a URL
        }
        if (repository == null) {
            _connectedState.value = false
            return
        }
        thetaRepository = repository
        _connectedState.value = true

        viewModelScope.launch(ioDispatcher) {
            _thetaInfoState.emit(thetaRepository.getThetaInfo())
        }

        viewModelScope.launch(ioDispatcher) {
            _thetaFilesState.emit(
                thetaRepository.listFiles(
                    fileType = ThetaRepository.FileTypeEnum.ALL,
                    entryCount = 100
                )
            )
        }
    }


    fun startPreview() {
        previewJob?.let {
            return
        }
        previewJob = viewModelScope.launch(ioDispatcher) {
            kotlin.runCatching {
                var beforeBitmap: Bitmap? = null
                thetaRepository.getLivePreview()
                    .collect { frame ->
                        ensureActive()
                        frame.asInputStream().use {
                            val options = BitmapFactory.Options()
                            options.inMutable = true
                            val bitmap = BitmapFactory.decodeStream(it, null, options)
                            _previewFlow.emit(bitmap)
                            // Explicitly release the bitmap since it may not be released by the cpu load.
                            viewModelScope.launch(Dispatchers.Main) {
                                beforeBitmap?.let {
                                    if (!it.isRecycled) {
                                        it.recycle()
                                    }
                                }
                                beforeBitmap = bitmap
                            }
                        }
                        frame.close()
                    }
            }.onFailure {
                when (it) {
                    is CancellationException -> Timber.i(it) // Preview coroutine was cancelled. No need to do anything.
                    else -> Timber.e(it)
                }
            }
        }
    }


    @Suppress("BlockingMethodInNonBlockingContext")
    fun startPreviewWithCallback() {
        previewJob?.let {
            return
        }
        previewJob = viewModelScope.launch(ioDispatcher) {
            runCatching {
                thetaRepository.getLivePreview { frame: Pair<ByteArray, Int> ->
                    if (!isActive) {
                        Timber.d("Terminate preview")
                        return@getLivePreview false
                    }
                    frame.first.inputStream().use {
                        _previewFlow.emit(BitmapFactory.decodeStream(it))
                    }
                    return@getLivePreview true
                }
            }.onFailure {
                Timber.e(it)
            }
        }
    }

    fun stopPreview() {
        previewJob?.let {
            it.cancel()
            previewJob = null
        }
    }

    /**
     * Take a photo.
     * @exception ThetaRepository.ThetaRepositoryException
     */
    fun takePhoto(callback: PhotoCapture.TakePictureCallback) {
        stopPreview()
        viewModelScope.launch(ioDispatcher) {
            thetaRepository.getPhotoCaptureBuilder()
                .setExposureProgram(ThetaRepository.ExposureProgramEnum.NORMAL_PROGRAM)
                .setWhiteBalance(ThetaRepository.WhiteBalanceEnum.AUTO)
                .setExposureCompensation(ThetaRepository.ExposureCompensationEnum.ZERO)
                .setIsoAutoHighLimit(ThetaRepository.IsoAutoHighLimitEnum.ISO_800)
                .setFilter(ThetaRepository.FilterEnum.HDR)
                .setExposureDelay(ThetaRepository.ExposureDelayEnum.DELAY_OFF) // self-timer
                .build()
                .takePicture(callback)
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPreview()
    }

}