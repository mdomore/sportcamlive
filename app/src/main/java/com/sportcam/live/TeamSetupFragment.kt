package com.sportcam.live

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.sportcam.live.databinding.FragmentTeamSetupBinding

class TeamSetupFragment : Fragment() {

    private var _binding: FragmentTeamSetupBinding? = null
    private val binding get() = _binding!!

    private var teamALogoUri: Uri? = null
    private var teamBLogoUri: Uri? = null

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

        binding.teamALogoButton.setOnClickListener {
            selectImage(TEAM_A_LOGO_REQUEST)
        }

        binding.teamBLogoButton.setOnClickListener {
            selectImage(TEAM_B_LOGO_REQUEST)
        }

        binding.startMatchButton.setOnClickListener {
            val teamAName = binding.teamANameInput.text.toString()
            val teamBName = binding.teamBNameInput.text.toString()

            val bundle = Bundle()
            bundle.putString("sport", sport)
            bundle.putString("teamAName", teamAName)
            bundle.putString("teamBName", teamBName)
            bundle.putString("teamALogoUri", teamALogoUri?.toString())
            bundle.putString("teamBLogoUri", teamBLogoUri?.toString())

            val outputSelectionFragment = OutputSelectionFragment()
            outputSelectionFragment.arguments = bundle

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, outputSelectionFragment)
                .addToBackStack(null)
                .commit()
        }
    }

    private fun selectImage(requestCode: Int) {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        startActivityForResult(intent, requestCode)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                TEAM_A_LOGO_REQUEST -> teamALogoUri = data?.data
                TEAM_B_LOGO_REQUEST -> teamBLogoUri = data?.data
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TEAM_A_LOGO_REQUEST = 1
        private const val TEAM_B_LOGO_REQUEST = 2
    }
}
