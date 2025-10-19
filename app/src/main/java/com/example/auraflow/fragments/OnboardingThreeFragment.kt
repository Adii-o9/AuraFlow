package com.example.auraflow.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.auraflow.OnboardingActivity
import com.example.auraflow.R
import com.google.android.material.button.MaterialButton

class OnboardingThreeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_onboarding_three, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val getStartedButton = view.findViewById<MaterialButton>(R.id.btn_get_started)
        getStartedButton.setOnClickListener {
            (activity as? OnboardingActivity)?.completeOnboarding()
        }
    }
}
