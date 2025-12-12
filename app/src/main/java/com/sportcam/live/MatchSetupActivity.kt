package com.sportcam.live

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MatchSetupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_match_setup)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SportSelectionFragment())
                .commit()
        }
    }
}
