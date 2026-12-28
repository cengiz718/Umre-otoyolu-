package com.example.audio

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

enum class CarAudioOutputType {
    ANDROID_AUTO_CAR_MODE,
    USB_AUDIO,
    BLUETOOTH,
    WIRED_AUX,
    PHONE_SPEAKER
}

data class CarConnectionState(
    val outputType: CarAudioOutputType,
    val title: String,
    val detail: String,
    val deviceName: String? = null
)

class CarConnectionMonitor(private val context: Context) {

    fun currentState(): CarConnectionState {
        val uiModeManager = context.getSystemService(UiModeManager::class.java)
        val isCarMode = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_CAR
        val audioManager = context.getSystemService(AudioManager::class.java)
        val outputs = audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty()

        val usbDevice = outputs.firstOrNull { device ->
            device.type == AudioDeviceInfo.TYPE_USB_DEVICE ||
                device.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                device.type == AudioDeviceInfo.TYPE_USB_ACCESSORY
        }
        val btDevice = outputs.firstOrNull { device ->
            device.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                device.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                device.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                device.type == AudioDeviceInfo.TYPE_BLE_SPEAKER
        }
        val wiredDevice = outputs.firstOrNull { device ->
            device.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                device.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                device.type == AudioDeviceInfo.TYPE_AUX_LINE
        }

        return when {
            isCarMode -> CarConnectionState(
                outputType = CarAudioOutputType.ANDROID_AUTO_CAR_MODE,
                title = "Android Auto / Araç Modu Bağlı",
                detail = "Kur'an, ilahi ve dualar araç ekranından doğrudan kontrol edilebilir.",
                deviceName = usbDevice?.productName?.toString() ?: btDevice?.productName?.toString()
            )
            usbDevice != null -> CarConnectionState(
                outputType = CarAudioOutputType.USB_AUDIO,
                title = "USB Ses / Kablo Bağlantısı Aktif",
                detail = "Ses çıkışı USB üzerinden araca aktarılıyor. Android Auto destekli teypte simge otomatik görünür.",
                deviceName = usbDevice.productName?.toString()
            )
            btDevice != null -> CarConnectionState(
                outputType = CarAudioOutputType.BLUETOOTH,
                title = "Bluetooth Araç Kiti / Ses Bağlı",
                detail = "Ses kablosuz olarak aktarılıyor; direksiyon tuşlarıyla duraklatıp parça değiştirebilirsiniz.",
                deviceName = btDevice.productName?.toString()
            )
            wiredDevice != null -> CarConnectionState(
                outputType = CarAudioOutputType.WIRED_AUX,
                title = "AUX / Kablolu Çıkış Bağlı",
                detail = "Araç AUX girişi veya kulaklık üzerinden kesintisiz dinleme aktif.",
                deviceName = wiredDevice.productName?.toString()
            )
            else -> CarConnectionState(
                outputType = CarAudioOutputType.PHONE_SPEAKER,
                title = "Telefon Hoparlörü Aktif",
                detail = "USB kablo, kablosuz Android Auto veya Bluetooth bağladığınızda otomatik algılanır."
            )
        }
    }

    fun observeConnectionState(): Flow<CarConnectionState> = callbackFlow {
        val audioManager = context.getSystemService(AudioManager::class.java)
        trySend(currentState())

        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                trySend(currentState())
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                trySend(currentState())
            }
        }

        audioManager?.registerAudioDeviceCallback(callback, Handler(Looper.getMainLooper()))
        awaitClose {
            audioManager?.unregisterAudioDeviceCallback(callback)
        }
    }
}
