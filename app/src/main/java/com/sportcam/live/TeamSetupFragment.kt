package com.sportcam.live

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.sportcam.live.databinding.FragmentTeamSetupBinding

class TeamSetupFragment : Fragment() {

    private var _binding: FragmentTeamSetupBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTeamSetupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sport = arguments?.getString("sport")

        binding.startMatchButton.setOnClickListener {
            val teamAName = binding.teamANameInput.text.toString()
            val teamBName = binding.teamBNameInput.text.toString()

            val intent = Intent(activity, MainActivity::class.java)
            intent.putExtra("sport", sport)
            intent.putExtra("teamAName", teamAName)
            intent.putExtra("teamBName", teamBName)
            startActivity(intent)
            activity?.finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
