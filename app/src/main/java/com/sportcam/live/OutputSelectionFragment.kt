package com.sportcam.live

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.sportcam.live.databinding.FragmentOutputSelectionBinding

class OutputSelectionFragment : Fragment() {

    private var _binding: FragmentOutputSelectionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOutputSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sport = arguments?.getString("sport")
        val teamAName = arguments?.getString("teamAName")
        val teamBName = arguments?.getString("teamBName")
        val teamALogoUri = arguments?.getString("teamALogoUri")
        val teamBLogoUri = arguments?.getString("teamBLogoUri")

        binding.startMatchButton.setOnClickListener {
            val recordLocally = binding.recordLocallyCheckbox.isChecked
            val streamLive = binding.streamLiveCheckbox.isChecked

            val intent = Intent(activity, MainActivity::class.java)
            intent.putExtra("sport", sport)
            intent.putExtra("teamAName", teamAName)
            intent.putExtra("teamBName", teamBName)
            intent.putExtra("teamALogoUri", teamALogoUri)
            intent.putExtra("teamBLogoUri", teamBLogoUri)
            intent.putExtra("recordLocally", recordLocally)
            intent.putExtra("streamLive", streamLive)
            startActivity(intent)
            activity?.finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
