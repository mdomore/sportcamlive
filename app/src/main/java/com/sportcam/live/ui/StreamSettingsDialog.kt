package com.sportcam.live.ui

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.DialogFragment
import com.sportcam.live.R
import com.sportcam.live.databinding.DialogStreamSettingsBinding
import com.sportcam.live.streaming.StreamType
import com.sportcam.live.streaming.model.StreamConfig

class StreamSettingsDialog : DialogFragment() {

    private var _binding: DialogStreamSettingsBinding? = null
    private val binding get() = _binding!!

    var onStreamStart: ((StreamConfig) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogStreamSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val streamTypes = StreamType.values().map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, streamTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.streamTypeSpinner.adapter = adapter

        binding.streamTypeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateInputFields(StreamType.values()[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.startButton.setOnClickListener {
            val selectedType = StreamType.values()[binding.streamTypeSpinner.selectedItemPosition]
            val streamKey = binding.streamKeyEditText.text.toString()
            val url = binding.urlEditText.text.toString()

            if (streamKey.isBlank() && selectedType == StreamType.RTMP && url.isBlank()) {
                binding.streamKeyEditText.error = "Stream key or URL required"
                return@setOnClickListener
            }

            val config = StreamConfig(
                type = selectedType,
                url = url,
                streamKey = streamKey
            )

            onStreamStart?.invoke(config)
            dismiss()
        }

        binding.cancelButton.setOnClickListener {
            dismiss()
        }

        updateInputFields(StreamType.RTMP)
    }

    private fun updateInputFields(type: StreamType) {
        when (type) {
            StreamType.YOUTUBE -> {
                binding.urlEditText.visibility = View.GONE
                binding.urlLabel.visibility = View.GONE
                binding.streamKeyLabel.text = "Stream Key"
                binding.streamKeyEditText.hint = "Enter YouTube stream key"
            }
            StreamType.FACEBOOK -> {
                binding.urlEditText.visibility = View.GONE
                binding.urlLabel.visibility = View.GONE
                binding.streamKeyLabel.text = "Stream Key"
                binding.streamKeyEditText.hint = "Enter Facebook stream key"
            }
            StreamType.RTMP -> {
                binding.urlEditText.visibility = View.VISIBLE
                binding.urlLabel.visibility = View.VISIBLE
                binding.streamKeyLabel.text = "Stream Key (optional)"
                binding.streamKeyEditText.hint = "Enter stream key"
                binding.urlEditText.hint = "rtmp://server:port/app"
            }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

