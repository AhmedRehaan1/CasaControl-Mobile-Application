package com.example.homeappliances.ui

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.homeappliances.R
import com.example.homeappliances.data.BluetoothService
import kotlinx.coroutines.launch

class ConnectionFragment : Fragment() {

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var listDevices: ListView
    private lateinit var tvNoDevices: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_connection, container, false)
    }

    @SuppressLint("MissingPermission")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        listDevices = view.findViewById(R.id.listDevices)
        tvNoDevices = view.findViewById(R.id.tvNoDevices)

        val devices = viewModel.getPairedDevices()
        if (devices.isEmpty()) {
            tvNoDevices.visibility = View.VISIBLE
            listDevices.visibility = View.GONE
        } else {
            tvNoDevices.visibility = View.GONE
            listDevices.visibility = View.VISIBLE
            
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_list_item_1,
                devices.map { "${it.name}\n${it.address}" }
            )
            listDevices.adapter = adapter
            
            listDevices.setOnItemClickListener { _, _, position, _ ->
                val device = devices[position]
                connectToDevice(device)
            }
        }
        
        // Observe connection state to navigate
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.connectionState.collect { state ->
                if (state is BluetoothService.ConnectionState.Connected) {
                    (activity as? MainActivity)?.navigateToDashboard()
                } else if (state is BluetoothService.ConnectionState.Error) {
                    Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun connectToDevice(device: BluetoothDevice) {
        Toast.makeText(context, "Connecting to ${device.name}...", Toast.LENGTH_SHORT).show()
        viewModel.connect(device)
    }
}
