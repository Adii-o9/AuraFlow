package com.example.auraflow

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity


class SplashActivity : AppCompatActivity() {


    private val splashDisplayTime = 3000L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        

        setContentView(R.layout.activity_splash)


        hideActionBar()


        startMainActivityAfterDelay()
    }
    

    private fun hideActionBar() {
        supportActionBar?.hide()
    }
    

    private fun startMainActivityAfterDelay() {
        val mainHandler = Handler(Looper.getMainLooper())
        
        mainHandler.postDelayed({
            navigateToMainActivity()
        }, splashDisplayTime)
    }
    
    // Navigate to the main activity
    private fun navigateToMainActivity() {
        val mainActivityIntent = Intent(this, MainActivity::class.java)
        startActivity(mainActivityIntent)
        

        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        

        finish()
    }
}
