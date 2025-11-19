package com.app.lexio.Activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Html;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.app.lexio.R;
import com.app.lexio.Adapters.IntroAdapter;
import com.app.lexio.models.IntroItem;

import java.util.ArrayList;
import java.util.List;

public class IntroActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private LinearLayout dotsLayout;
    private Button btnNext, btnSkip, btnGetStarted;
    private List<IntroItem> introList;
    private TextView[] dots;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);

        viewPager = findViewById(R.id.viewPager);
        dotsLayout = findViewById(R.id.dotsLayout);
        btnNext = findViewById(R.id.btnNext);
        btnSkip = findViewById(R.id.btnSkip);
        btnGetStarted = findViewById(R.id.btnGetStarted);

        setupSlides();
        addDots(0);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                addDots(position);
                if (position == introList.size() - 1) {
                    btnNext.setVisibility(Button.GONE);
                    btnGetStarted.setVisibility(Button.VISIBLE);
                } else {
                    btnNext.setVisibility(Button.VISIBLE);
                    btnGetStarted.setVisibility(Button.GONE);
                }
            }
        });

        btnNext.setOnClickListener(v -> viewPager.setCurrentItem(viewPager.getCurrentItem() + 1));
        btnSkip.setOnClickListener(v -> openLogin());
        btnGetStarted.setOnClickListener(v -> openLogin());
    }

    private void setupSlides() {
        introList = new ArrayList<>();
        introList.add(new IntroItem(R.drawable.lexiologo, "Welcome to Lexio", "Learn smarter. Grow faster."));
        introList.add(new IntroItem(R.drawable.readingicon, "Listening & Comprehension", "Enhance your understanding of spoken English through interactive audio lessons and dialogues."));
        introList.add(new IntroItem(R.drawable.phonicsicon, "Phonics", "Master letter sounds and pronunciation to build a strong foundation for reading and spelling."));
        introList.add(new IntroItem(R.drawable.phonemesicon, "Phonemes", "Learn how to combine individual sounds to form complete and fluent words."));
        introList.add(new IntroItem(R.drawable.segmentingicon, "Segmenting Skills", "Practice breaking down words into their individual sounds to strengthen spelling and decoding."));
        introList.add(new IntroItem(R.drawable.blendingicon, "Blending Skills", "Learn how to combine individual sounds to form complete and fluent words."));
        introList.add(new IntroItem(R.drawable.progressicon, "Track Progress", "Monitor and celebrate your achievements!"));
        viewPager.setAdapter(new IntroAdapter(introList));
    }

    private void addDots(int position) {
        dots = new TextView[introList.size()];
        dotsLayout.removeAllViews();

        for (int i = 0; i < dots.length; i++) {
            dots[i] = new TextView(this);
            dots[i].setText(Html.fromHtml("&#8226;"));
            dots[i].setTextSize(35);
            dots[i].setTextColor(Color.parseColor("#80FFFFFF"));
            dotsLayout.addView(dots[i]);
        }

        if (dots.length > 0)
            dots[position].setTextColor(Color.parseColor("#FFFFFF"));
    }

    private void openLogin() {
        getSharedPreferences("lexio_prefs", MODE_PRIVATE)
                .edit()
                .putBoolean("introShown", true)
                .apply();
        startActivity(new Intent(IntroActivity.this, MainActivity.class));
        finish();
    }
}
