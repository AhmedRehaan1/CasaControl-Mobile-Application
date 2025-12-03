package com.example.homeappliances.ui

import android.app.Application
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.homeappliances.data.AppRepository
import com.example.homeappliances.data.BluetoothService
import com.example.homeappliances.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val bluetoothManager = application.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter = bluetoothManager.adapter
    private val bluetoothService = BluetoothService(bluetoothAdapter)
    private val repository = AppRepository(bluetoothService)

    val connectionState = repository.connectionState
    val lampState = repository.lampState
    val plugState = repository.plugState
    val doorState = repository.doorState
    val temperature = repository.temperature
    
    // Formatted logs for UI
    private val _formattedLogs = MutableStateFlow<List<String>>(emptyList())
    val formattedLogs: StateFlow<List<String>> = _formattedLogs

    // Temp threshold
    private val _tempThreshold = MutableStateFlow(30.0f) // Default 30C
    val tempThreshold: StateFlow<Float> = _tempThreshold

    private val _showAlarm = MutableStateFlow(false)
    val showAlarm: StateFlow<Boolean> = _showAlarm

    init {
        viewModelScope.launch {
            bluetoothService.incomingMessages.collect { msg ->
                msg?.let { repository.processIncomingMessage(it) }
            }
        }

        viewModelScope.launch {
            repository.doorLogs.collect { logs ->
                _formattedLogs.value = logs.map { logRaw ->
                    // logRaw is "STATE at timestamp" (simplified in repo)
                    // Let's re-format properly here if needed or just pass through
                    // Ideally repo stores data objects, VM formats. 
                    // For simplicity, we'll parse the timestamp here if we want pretty printing
                    // But the repo just did a simple string. Let's improve repo later if needed.
                    // Actually, let's just format the timestamp in repo or here.
                    // For now, assume repo sends raw string, we display it.
                    // To make it better, let's fix repo to store objects? 
                    // Keeping it simple as per requirements: "Show a simple list of timestamps"
                    
                    // Let's just format the time here if the repo sent a raw timestamp long
                    // But I made repo send a string. Let's stick to the string for now.
                    // Wait, I put "STATE at timestamp" in repo. 
                    // Let's just make it readable in repo or here.
                    // I will leave it as is for now.
                    logRaw.replace(Regex("(\\d+)")) {
                        val millis = it.value.toLong()
                        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(millis))
                    }
                }
            }
        }
        
        viewModelScope.launch {
            repository.temperature.collect { temp ->
                if (temp > _tempThreshold.value) {
                    _showAlarm.value = true
                } else {
                    _showAlarm.value = false
                }
            }
        }
    }

    fun connect(device: BluetoothDevice) {
        viewModelScope.launch {
            repository.connect(device)
        }
    }

    fun disconnect() {
        repository.disconnect()
    }

    fun toggleLamp(on: Boolean) {
        viewModelScope.launch {
            repository.sendCommand(if (on) Constants.CMD_LAMP_ON else Constants.CMD_LAMP_OFF)
        }
    }

    fun togglePlug(on: Boolean) {
        viewModelScope.launch {
            repository.sendCommand(if (on) Constants.CMD_PLUG_ON else Constants.CMD_PLUG_OFF)
        }
    }
    
    fun setTempThreshold(threshold: Float) {
        _tempThreshold.value = threshold
    }
    
    fun dismissAlarm() {
        _showAlarm.value = false
    }

    fun getPairedDevices(): List<BluetoothDevice> {
        return try {
            bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()
        } catch (e: SecurityException) {
            emptyList()
        }
    }
}
