package com.example.auraflow

import android.animation.AnimatorInflater
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.example.auraflow.data.SharedPreferencesManager
import com.example.auraflow.fragments.OnboardingOneFragment
import com.example.auraflow.fragments.OnboardingTwoFragment
import com.example.auraflow.fragments.OnboardingThreeFragment

class OnboardingActivity : AppCompatActivity() {

    private lateinit var onboardingViewPager: ViewPager2
    private val totalOnboardingPages = 3
    private var currentPageIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContentView(R.layout.activity_onboarding)
        initializeDataStorage()
        setupOnboardingPages()
    }
    
    private fun initializeDataStorage() {
        SharedPreferencesManager.init(this)
    }

    private fun setupOnboardingPages() {
        onboardingViewPager = findViewById(R.id.viewpager_onboarding)

        val pagerAdapter = OnboardingPagerAdapter(this)
        onboardingViewPager.adapter = pagerAdapter
        
        setupPageTransitions()
        setupPageChangeListener()
    }
    
    private fun setupPageTransitions() {
        onboardingViewPager.setPageTransformer { page, position ->
            when {
                position <= -1 -> {
                    page.alpha = 0f
                    page.translationX = -page.width.toFloat()
                }
                position <= 0 -> {
                    page.alpha = 1f + position
                    page.translationX = position * page.width * -0.5f
                }
                position <= 1 -> {
                    page.alpha = 1f - position
                    page.translationX = position * page.width * -0.5f
                }
                else -> {
                    page.alpha = 0f
                    page.translationX = page.width.toFloat()
                }
            }
        }
    }
    
    private fun setupPageChangeListener() {
        onboardingViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                animatePageIndicators(position)
                currentPageIndex = position
            }
        })
    }
    
    private fun animatePageIndicators(newPosition: Int) {
        val fragment = supportFragmentManager.fragments.getOrNull(currentPageIndex)
        val newFragment = supportFragmentManager.fragments.getOrNull(newPosition)
        
        fragment?.view?.let { currentView ->
            animateIndicatorDots(currentView, currentPageIndex, false)
        }
        
        newFragment?.view?.let { newView ->
            animateIndicatorDots(newView, newPosition, true)
        }
    }
    
    private fun animateIndicatorDots(view: View, pageIndex: Int, isActivating: Boolean) {
        val pageIndicators = view.findViewById<View>(R.id.page_indicators)
        pageIndicators?.let { indicators ->
            val childCount = (indicators as? android.view.ViewGroup)?.childCount ?: 0
            
            for (i in 0 until childCount) {
                val dot = (indicators as android.view.ViewGroup).getChildAt(i)
                val isActiveDot = (i == pageIndex)
                
                if (isActivating && isActiveDot) {
                    val activateAnimation = AnimationUtils.loadAnimation(this, R.anim.page_indicator_activate)
                    dot.startAnimation(activateAnimation)
                } else if (!isActivating && isActiveDot) {
                    val deactivateAnimation = AnimationUtils.loadAnimation(this, R.anim.page_indicator_deactivate)
                    dot.startAnimation(deactivateAnimation)
                }
            }
        }
    }

    fun completeOnboarding() {
        val mainAppIntent = Intent(this, MainAppActivity::class.java)
        startActivity(mainAppIntent)
        
        overridePendingTransition(R.anim.activity_slide_in_right, R.anim.activity_slide_out_left)
        finish()
    }

    fun nextPage() {
        val currentPageIndex = onboardingViewPager.currentItem
        val isNotLastPage = currentPageIndex < (totalOnboardingPages - 1)
        
        if (isNotLastPage) {
            val nextPageIndex = currentPageIndex + 1
            onboardingViewPager.currentItem = nextPageIndex
        }
    }

    private class OnboardingPagerAdapter(activity: OnboardingActivity) : FragmentStateAdapter(activity) {
        
        override fun getItemCount(): Int {
            return 3
        }

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> OnboardingOneFragment()
                1 -> OnboardingTwoFragment()
                2 -> OnboardingThreeFragment()
                else -> OnboardingOneFragment()
            }
        }
    }
}