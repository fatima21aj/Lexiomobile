
package com.app.lexio.Activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.app.lexio.R;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.logoImage);
        logo.startAnimation(android.view.animation.AnimationUtils.loadAnimation(this, R.anim.fade_in));

        // Delay 2 seconds before deciding next screen
        new Handler().postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("lexio_prefs", MODE_PRIVATE);
            boolean introShown = prefs.getBoolean("introShown", false);

            if (!introShown) {
                // First time launch → show intro
                startActivity(new Intent(SplashActivity.this, IntroActivity.class));
            } else {
                // Already opened before → go to login
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            }

            finish();
        }, 2000); // 2 seconds
    }
}
