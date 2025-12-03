package com.example.homeappliances.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.homeappliances.R
import kotlinx.coroutines.launch

class LogsFragment : Fragment() {

    private val viewModel: MainViewModel by activityViewModels()
    private lateinit var listLogs: ListView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_logs, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        listLogs = view.findViewById(R.id.listLogs)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.formattedLogs.collect { logs ->
                val adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_list_item_1,
                    logs
                )
                listLogs.adapter = adapter
            }
        }
    }
}
