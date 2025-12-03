package com.example.homeappliances.ui

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.homeappliances.R
import com.example.homeappliances.data.BluetoothService
import com.example.homeappliances.utils.Constants
import com.google.android.material.switchmaterial.SwitchMaterial
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var tvConnectionStatus: TextView
    private lateinit var btnConnect: Button
    private lateinit var switchLamp: SwitchMaterial
    private lateinit var switchPlug: SwitchMaterial
    private lateinit var tvDoorStatus: TextView
    private lateinit var tvTemp: TextView
    private lateinit var btnSetThreshold: Button
    private lateinit var btnLogs: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvConnectionStatus = view.findViewById(R.id.tvConnectionStatus)
        btnConnect = view.findViewById(R.id.btnConnect)
        switchLamp = view.findViewById(R.id.switchLamp)
        switchPlug = view.findViewById(R.id.switchPlug)
        tvDoorStatus = view.findViewById(R.id.tvDoorStatus)
        tvTemp = view.findViewById(R.id.tvTemp)
        btnSetThreshold = view.findViewById(R.id.btnSetThreshold)
        btnLogs = view.findViewById(R.id.btnLogs)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        btnConnect.setOnClickListener {
            // If connected, maybe disconnect? Or go back to connection screen?
            // For now, let's just go back to connection screen to choose another device
            (activity as? MainActivity)?.showFragment(ConnectionFragment())
        }

        switchLamp.setOnCheckedChangeListener { _, isChecked ->
            viewModel.toggleLamp(isChecked)
        }

        switchPlug.setOnCheckedChangeListener { _, isChecked ->
            viewModel.togglePlug(isChecked)
        }

        btnSetThreshold.setOnClickListener {
            showThresholdDialog()
        }

        btnLogs.setOnClickListener {
            (activity as? MainActivity)?.showFragment(LogsFragment())
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.connectionState.collect { state ->
                when (state) {
                    is BluetoothService.ConnectionState.Connected -> {
                        tvConnectionStatus.text = getString(R.string.status_connected, state.deviceName)
                        btnConnect.text = "Disconnect"
                        btnConnect.setOnClickListener { viewModel.disconnect() }
                    }
                    is BluetoothService.ConnectionState.Disconnected -> {
                        tvConnectionStatus.text = getString(R.string.status_disconnected)
                        btnConnect.text = getString(R.string.btn_connect)
                        btnConnect.setOnClickListener { (activity as? MainActivity)?.showFragment(ConnectionFragment()) }
                    }
                    is BluetoothService.ConnectionState.Connecting -> {
                        tvConnectionStatus.text = getString(R.string.status_connecting)
                    }
                    is BluetoothService.ConnectionState.Error -> {
                        tvConnectionStatus.text = state.message
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.lampState.collect { isOn ->
                if (switchLamp.isChecked != isOn) {
                    switchLamp.isChecked = isOn
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.plugState.collect { isOn ->
                if (switchPlug.isChecked != isOn) {
                    switchPlug.isChecked = isOn
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.doorState.collect { state ->
                tvDoorStatus.text = state
                if (state == Constants.DOOR_OPEN) {
                    tvDoorStatus.setTextColor(resources.getColor(R.color.status_warning, null))
                } else {
                    tvDoorStatus.setTextColor(resources.getColor(R.color.status_ok, null))
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.temperature.collect { temp ->
                tvTemp.text = String.format("%.1f °C", temp)
            }
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.showAlarm.collect { show ->
                if (show) {
                    showAlarmDialog()
                }
            }
        }
    }

    private fun showThresholdDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(R.string.dialog_title_threshold)

        val input = EditText(requireContext())
        input.inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        input.hint = getString(R.string.hint_threshold)
        input.setText(viewModel.tempThreshold.value.toString())
        builder.setView(input)

        builder.setPositiveButton(R.string.btn_save) { _, _ ->
            val value = input.text.toString().toFloatOrNull()
            if (value != null) {
                viewModel.setTempThreshold(value)
            }
        }
        builder.setNegativeButton(R.string.btn_cancel) { dialog, _ -> dialog.cancel() }

        builder.show()
    }
    
    private var alarmDialog: AlertDialog? = null
    
    private fun showAlarmDialog() {
        if (alarmDialog?.isShowing == true) return
        
        alarmDialog = AlertDialog.Builder(requireContext())
            .setTitle(R.string.msg_alarm)
            .setMessage(getString(R.string.msg_alarm_desc, viewModel.tempThreshold.value.toString()))
            .setPositiveButton(R.string.btn_dismiss) { _, _ -> 
                viewModel.dismissAlarm()
            }
            .setCancelable(false)
            .show()
    }
}
