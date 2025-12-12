package com.sportcam.live

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.sportcam.live.databinding.FragmentSportSelectionBinding

class SportSelectionFragment : Fragment() {

    private var _binding: FragmentSportSelectionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSportSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.soccerButton.setOnClickListener {
            navigateToTeamSetup("Soccer")
        }

        binding.horseballButton.setOnClickListener {
            navigateToTeamSetup("Horseball")
        }
    }

    private fun navigateToTeamSetup(sport: String) {
        val bundle = Bundle()
        bundle.putString("sport", sport)
        val teamSetupFragment = TeamSetupFragment()
        teamSetupFragment.arguments = bundle

        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, teamSetupFragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
