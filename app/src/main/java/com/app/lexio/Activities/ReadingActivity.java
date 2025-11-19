package com.app.lexio.Activities;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.lexio.R;
import com.app.lexio.models.GenericResponse;
import com.app.lexio.models.ListeningLesson;
import com.app.lexio.models.ListeningLessonResponse;
import com.app.lexio.models.ListeningMedia;
import com.app.lexio.models.ListeningProgress;
import com.app.lexio.models.ListeningQuizStatus;
import com.app.lexio.models.QuizFetchResponse;
import com.app.lexio.models.QuizQuestion;
import com.app.lexio.models.QuizSubmitResponse;
import com.app.lexio.network.ApiClient;
import com.app.lexio.network.ApiInterface;
import com.bumptech.glide.Glide;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReadingActivity extends AppCompatActivity {

    public static final String EXTRA_LESSON_ID = "lessonId";

    private TextView tvTitle, tvDescription, tvProgressPercent, tvQuizStatus;
    private ProgressBar progressLoading, progressLesson;
    private WebView webViewPdf;
    private LinearLayout audioContainer;
    private Button btnPlayPause, btnOpenPdfExternal, btnStartQuiz, btnSaveProgress;
    private SeekBar seekBarAudio;
    private TextView tvCurrentTime, tvTotalTime;
    private RecyclerView recyclerImages;

    // QUIZ UI
    private LinearLayout quizContainer;
    private LinearLayout quizQuestionsContainer;
    private Button btnSubmitQuiz;

    private int lessonId;
    private int userId;

    private MediaPlayer mediaPlayer;
    private Handler handler = new Handler();
    private Runnable progressUpdater;
    private boolean isAudioPrepared = false;
    private boolean quizTaken = false;

    private String pdfUrl;
    private String audioUrl;

    private ApiInterface api;
    private List<QuizQuestion> quizQuestions = new ArrayList<>();

    // -----------------------------------------------------------
    //                     ACTIVITY LIFECYCLE
    // -----------------------------------------------------------

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reading);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Listening & Comprehension");
        }

        lessonId = getIntent().getIntExtra(EXTRA_LESSON_ID, 0);
        if (lessonId == 0) {
            Toast.makeText(this, "Invalid lesson", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = getUserIdFromPrefs();
        if (userId == 0) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        api = ApiClient.getClient().create(ApiInterface.class);

        initViews();
        loadLessonFromApi();
    }

    private int getUserIdFromPrefs() {
        return getSharedPreferences("LexioPrefs", Context.MODE_PRIVATE)
                .getInt("UserId", 0);
    }

    // -----------------------------------------------------------
    //                         INIT UI
    // -----------------------------------------------------------

    private void initViews() {
        tvTitle = findViewById(R.id.tvLessonTitle);
        tvDescription = findViewById(R.id.tvLessonDescription);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        tvQuizStatus = findViewById(R.id.tvQuizStatus);

        progressLoading = findViewById(R.id.progressLoading);
        progressLesson = findViewById(R.id.progressLesson);

        webViewPdf = findViewById(R.id.webViewPdf);
        audioContainer = findViewById(R.id.audioContainer);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnOpenPdfExternal = findViewById(R.id.btnOpenPdfExternal);
        btnStartQuiz = findViewById(R.id.btnStartQuiz);
        btnSaveProgress = findViewById(R.id.btnSaveProgress);

        seekBarAudio = findViewById(R.id.seekBarAudio);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvTotalTime = findViewById(R.id.tvTotalTime);

        recyclerImages = findViewById(R.id.recyclerImages);
        recyclerImages.setLayoutManager(new LinearLayoutManager(this));

        // Quiz views
        quizContainer = findViewById(R.id.quizContainer);
        quizQuestionsContainer = findViewById(R.id.quizQuestionsContainer);
        btnSubmitQuiz = findViewById(R.id.btnSubmitQuiz);

        // initial states
        audioContainer.setVisibility(View.GONE);
        btnPlayPause.setEnabled(false);
        seekBarAudio.setEnabled(false);

        if (quizContainer != null) quizContainer.setVisibility(View.GONE);
        if (btnStartQuiz != null) btnStartQuiz.setVisibility(View.GONE);
        if (quizQuestionsContainer != null) quizQuestionsContainer.setVisibility(View.GONE);
        if (btnSubmitQuiz != null) btnSubmitQuiz.setVisibility(View.GONE);

        btnSaveProgress.setEnabled(false);   // only after quiz

        btnPlayPause.setOnClickListener(v -> onPlayPauseClicked());
        btnOpenPdfExternal.setOnClickListener(v -> openPdfExternal());

        if (btnStartQuiz != null) {
            btnStartQuiz.setOnClickListener(v -> loadQuizFromApi());
        }

        if (btnSubmitQuiz != null) {
            btnSubmitQuiz.setOnClickListener(v -> submitQuiz());
        }

        btnSaveProgress.setOnClickListener(v -> saveProgressToServer());
    }

    private void showLoading(boolean show) {
        progressLoading.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    // -----------------------------------------------------------
    //                     LOAD LESSON FROM API
    // -----------------------------------------------------------

    private void loadLessonFromApi() {
        showLoading(true);

        api.getListeningLesson(lessonId, userId).enqueue(new Callback<ListeningLessonResponse>() {
            @Override
            public void onResponse(Call<ListeningLessonResponse> call, Response<ListeningLessonResponse> response) {
                showLoading(false);

                if (!response.isSuccessful() || response.body() == null || !response.body().isSuccess()) {
                    Toast.makeText(ReadingActivity.this, "Failed to load lesson", Toast.LENGTH_SHORT).show();
                    return;
                }

                bindLessonToUi(response.body());
            }

            @Override
            public void onFailure(Call<ListeningLessonResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(ReadingActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // -----------------------------------------------------------
    //                     BIND DATA TO UI
    // -----------------------------------------------------------

    private void bindLessonToUi(ListeningLessonResponse data) {

        ListeningLesson lesson = data.getLesson();
        ListeningMedia media = data.getMedia();
        ListeningProgress progress = data.getProgress();
        ListeningQuizStatus quiz = data.getQuiz();

        if (lesson != null) {
            tvTitle.setText(lesson.getLessonTitle());
            tvDescription.setText(
                    lesson.getLessonDescription() != null ? lesson.getLessonDescription()
                            : "Explore this lesson with audio and PDF."
            );
        }

        int percent = 0;
        if (progress != null) {
            percent = progress.getProgressPercentage();
            tvProgressPercent.setText(percent + "% Complete");
            progressLesson.setProgress(percent);
        }

        // Quiz status from DB/web
        if (quiz != null && quiz.isTaken()) {
            quizTaken = true;
            tvQuizStatus.setText("Quiz Completed • Score: " + quiz.getScore() + "/" + quiz.getScore());
            if (quizContainer != null) quizContainer.setVisibility(View.VISIBLE);
            if (btnStartQuiz != null) btnStartQuiz.setVisibility(View.GONE);
            if (btnSubmitQuiz != null) btnSubmitQuiz.setVisibility(View.GONE);
            btnSaveProgress.setEnabled(true);
            // also ensure progress 100
            progressLesson.setProgress(100);
            tvProgressPercent.setText("100% Complete");
        } else {
            quizTaken = false;
            tvQuizStatus.setText("Quiz locked. Listen to the audio first.");
            btnSaveProgress.setEnabled(false);
        }

        // Media
        if (media != null) {
            pdfUrl = media.getPdfs() != null && !media.getPdfs().isEmpty() ? media.getPdfs().get(0) : null;
            audioUrl = media.getAudios() != null && !media.getAudios().isEmpty() ? media.getAudios().get(0) : null;

            setupPdfViewer(pdfUrl);
            setupAudioPlayer(audioUrl);
            setupImagesList(media.getImages());
        }
    }

    // -----------------------------------------------------------
    //                         PDF VIEWER (FIXED)
    // -----------------------------------------------------------

    private void setupPdfViewer(String url) {

        if (url == null || url.isEmpty()) {
            webViewPdf.setVisibility(View.GONE);
            btnOpenPdfExternal.setVisibility(View.GONE);
            return;
        }

        webViewPdf.setVisibility(View.VISIBLE);
        btnOpenPdfExternal.setVisibility(View.VISIBLE);

        // Clear cache and history first
        webViewPdf.clearCache(true);
        webViewPdf.clearHistory();

        // Configure WebView settings properly
        WebSettings settings = webViewPdf.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setSupportZoom(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setDatabaseEnabled(true);          // for internal DB caching
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setSupportZoom(true);


        // Handle page loading
        webViewPdf.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                // PDF is loading
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // PDF loaded successfully
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                // Try Google Docs viewer as fallback


            }
        });

        // Load PDF with best viewer
        // ⭐ FINAL CORRECT WAY: Load local PDF.js viewer
        try {
            String pdfViewerUrl = "http://192.168.1.13/fypp/pdfjs/web/viewer.html?file=" + Uri.encode(url);
            webViewPdf.loadUrl(pdfViewerUrl);
        } catch (Exception e) {
            webViewPdf.setVisibility(View.GONE);
            Toast.makeText(this, "PDF viewer unavailable. Use external button.", Toast.LENGTH_SHORT).show();
        }


    }

    private void openPdfExternal() {
        if (pdfUrl == null || pdfUrl.isEmpty()) {
            Toast.makeText(this, "PDF URL not available", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(Uri.parse(pdfUrl), "application/pdf");
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);

        try {
            startActivity(intent);
        } catch (Exception e) {
            // If no PDF app available, open in browser
            try {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(pdfUrl));
                startActivity(browserIntent);
            } catch (Exception ex) {
                Toast.makeText(this, "No app found to open PDF", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // -----------------------------------------------------------
    //                         AUDIO PLAYER (FIXED)
    // -----------------------------------------------------------

    private void setupAudioPlayer(String url) {

        if (url == null || url.isEmpty()) {
            audioContainer.setVisibility(View.GONE);
            return;
        }

        audioContainer.setVisibility(View.VISIBLE);

        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(url);
            mediaPlayer.setOnPreparedListener(mp -> {
                isAudioPrepared = true;

                btnPlayPause.setEnabled(true);
                seekBarAudio.setEnabled(true);

                int duration = mp.getDuration();
                seekBarAudio.setMax(duration);
                tvTotalTime.setText(formatMillis(duration));

                // Start the progress updater
                startAudioProgressUpdater(duration);
            });

            // SPEED BUTTONS
            Button btnSpeed05 = findViewById(R.id.btnSpeed05);
            Button btnSpeed1  = findViewById(R.id.btnSpeed1);
            Button btnSpeed15 = findViewById(R.id.btnSpeed15);
            Button btnSpeed2  = findViewById(R.id.btnSpeed2);

            if (btnSpeed05 != null) {
                btnSpeed05.setOnClickListener(v -> {
                    if (isAudioPrepared && mediaPlayer != null) {
                        try {
                            mediaPlayer.setPlaybackParams(
                                    mediaPlayer.getPlaybackParams().setSpeed(0.5f)
                            );
                            Toast.makeText(ReadingActivity.this, "Speed: 0.5x", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            Toast.makeText(ReadingActivity.this, "Speed control not supported", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }

            if (btnSpeed1 != null) {
                btnSpeed1.setOnClickListener(v -> {
                    if (isAudioPrepared && mediaPlayer != null) {
                        try {
                            mediaPlayer.setPlaybackParams(
                                    mediaPlayer.getPlaybackParams().setSpeed(1.0f)
                            );
                            Toast.makeText(ReadingActivity.this, "Speed: 1x", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            Toast.makeText(ReadingActivity.this, "Speed control not supported", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }

            if (btnSpeed15 != null) {
                btnSpeed15.setOnClickListener(v -> {
                    if (isAudioPrepared && mediaPlayer != null) {
                        try {
                            mediaPlayer.setPlaybackParams(
                                    mediaPlayer.getPlaybackParams().setSpeed(1.5f)
                            );
                            Toast.makeText(ReadingActivity.this, "Speed: 1.5x", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            Toast.makeText(ReadingActivity.this, "Speed control not supported", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }

            if (btnSpeed2 != null) {
                btnSpeed2.setOnClickListener(v -> {
                    if (isAudioPrepared && mediaPlayer != null) {
                        try {
                            mediaPlayer.setPlaybackParams(
                                    mediaPlayer.getPlaybackParams().setSpeed(2.0f)
                            );
                            Toast.makeText(ReadingActivity.this, "Speed: 2x", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) {
                            Toast.makeText(ReadingActivity.this, "Speed control not supported", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }

            mediaPlayer.setOnCompletionListener(mp -> {
                btnPlayPause.setText("Play");
                seekBarAudio.setProgress(seekBarAudio.getMax());

                // When audio is finished -> progress 100 and unlock quiz
                progressLesson.setProgress(100);
                tvProgressPercent.setText("100% Complete");

                if (!quizTaken) {
                    if (quizContainer != null) quizContainer.setVisibility(View.VISIBLE);
                    if (btnStartQuiz != null) btnStartQuiz.setVisibility(View.VISIBLE);
                    tvQuizStatus.setText("Quiz available. Tap 'Start Quiz'.");
                    btnSaveProgress.setEnabled(false); // must do quiz first
                }
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(ReadingActivity.this, "Audio playback error", Toast.LENGTH_SHORT).show();
                audioContainer.setVisibility(View.GONE);
                return true;
            });

            mediaPlayer.prepareAsync();

        } catch (IOException e) {
            audioContainer.setVisibility(View.GONE);
            Toast.makeText(this, "Failed to load audio", Toast.LENGTH_SHORT).show();
        }

        seekBarAudio.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && isAudioPrepared && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                    tvCurrentTime.setText(formatMillis(progress));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void onPlayPauseClicked() {
        if (!isAudioPrepared || mediaPlayer == null) return;

        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            btnPlayPause.setText("Play");
        } else {
            mediaPlayer.start();
            btnPlayPause.setText("Pause");
        }
    }

    private void startAudioProgressUpdater(int duration) {
        progressUpdater = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && isAudioPrepared) {
                    try {
                        int current = mediaPlayer.getCurrentPosition();

                        // Update seekbar
                        seekBarAudio.setProgress(current);

                        // Update current time display
                        tvCurrentTime.setText(formatMillis(current));

                        // Update progress bar and percentage only if quiz not taken
                        if (duration > 0 && !quizTaken) {
                            int percent = (int) (current * 100f / duration);
                            progressLesson.setProgress(percent);
                            tvProgressPercent.setText(percent + "% Complete");
                        }

                        // Continue updating
                        handler.postDelayed(this, 500);
                    } catch (Exception e) {
                        // MediaPlayer might be released
                    }
                }
            }
        };
        handler.post(progressUpdater);
    }

    private String formatMillis(int ms) {
        int total = ms / 1000;
        return (total / 60) + ":" + String.format("%02d", total % 60);
    }

    // -----------------------------------------------------------
    //                         IMAGES LIST
    // -----------------------------------------------------------

    private void setupImagesList(List<String> images) {
        if (images == null || images.isEmpty()) {
            recyclerImages.setVisibility(View.GONE);
            return;
        }
        recyclerImages.setVisibility(View.VISIBLE);
        recyclerImages.setAdapter(new ImagesAdapter(this, images));
    }

    // -----------------------------------------------------------
    //                      SAVE PROGRESS (FIXED)
    // -----------------------------------------------------------

    private void saveProgressToServer() {

        if (!quizTaken) {
            Toast.makeText(this, "⚠️ Please complete the quiz first before saving progress!", Toast.LENGTH_LONG).show();

            // Also show in the quiz status
            if (tvQuizStatus != null) {
                tvQuizStatus.setText("⚠️ Complete the quiz to save progress!");
            }
            return;
        }

        String progressValue = String.valueOf(progressLesson.getProgress());

        api.saveProgress(userId, lessonId, progressValue).enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(ReadingActivity.this, "Failed to save progress", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (response.body().isSuccess()) {
                    Toast.makeText(ReadingActivity.this, "✓ Progress Saved Successfully!", Toast.LENGTH_SHORT).show();
                    progressLesson.setProgress(100);
                    tvProgressPercent.setText("100% Complete");
                    btnSaveProgress.setEnabled(false);
                } else {
                    Toast.makeText(ReadingActivity.this, "Could not save progress", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Toast.makeText(ReadingActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // -----------------------------------------------------------
    //                      QUIZ: LOAD + DISPLAY
    // -----------------------------------------------------------

    private void loadQuizFromApi() {
        if (quizTaken) {
            Toast.makeText(this, "You already completed this quiz.", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        api.getReadingQuiz(lessonId).enqueue(new Callback<QuizFetchResponse>() {
            @Override
            public void onResponse(Call<QuizFetchResponse> call, Response<QuizFetchResponse> response) {
                showLoading(false);

                if (!response.isSuccessful() || response.body() == null || !response.body().isSuccess()) {
                    Toast.makeText(ReadingActivity.this,
                            response.body() != null && response.body().getMessage() != null
                                    ? response.body().getMessage()
                                    : "Failed to load quiz",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                quizQuestions = response.body().getQuestions();
                if (quizQuestions == null || quizQuestions.isEmpty()) {
                    Toast.makeText(ReadingActivity.this, "No quiz found for this lesson", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (quizContainer != null) quizContainer.setVisibility(View.VISIBLE);
                if (quizQuestionsContainer != null) quizQuestionsContainer.setVisibility(View.VISIBLE);
                if (btnSubmitQuiz != null) btnSubmitQuiz.setVisibility(View.VISIBLE);
                if (btnStartQuiz != null) btnStartQuiz.setVisibility(View.GONE);

                renderQuizQuestions();
            }

            @Override
            public void onFailure(Call<QuizFetchResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(ReadingActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderQuizQuestions() {
        if (quizQuestionsContainer == null) return;

        quizQuestionsContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < quizQuestions.size(); i++) {
            QuizQuestion q = quizQuestions.get(i);

            View item = inflater.inflate(R.layout.item_quiz_question, quizQuestionsContainer, false);

            TextView tvQuestion = item.findViewById(R.id.tvQuestion);
            RadioGroup radioGroup = item.findViewById(R.id.radioGroupOptions);
            RadioButton rbA = item.findViewById(R.id.rbOptionA);
            RadioButton rbB = item.findViewById(R.id.rbOptionB);
            RadioButton rbC = item.findViewById(R.id.rbOptionC);

            tvQuestion.setText("Q" + (i + 1) + ". " + q.getText());

            if (q.getOptions() != null) {
                rbA.setText("A) " + q.getOptions().getA());
                rbB.setText("B) " + q.getOptions().getB());
                rbC.setText("C) " + q.getOptions().getC());
            }

            radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
                if (checkedId == R.id.rbOptionA) {
                    q.setSelectedOption("A");
                } else if (checkedId == R.id.rbOptionB) {
                    q.setSelectedOption("B");
                } else if (checkedId == R.id.rbOptionC) {
                    q.setSelectedOption("C");
                }
            });

            quizQuestionsContainer.addView(item);
        }
    }

    // -----------------------------------------------------------
    //                      QUIZ: SUBMIT
    // -----------------------------------------------------------

    private void submitQuiz() {
        if (quizQuestions == null || quizQuestions.isEmpty()) {
            Toast.makeText(this, "No quiz loaded", Toast.LENGTH_SHORT).show();
            return;
        }

        // ensure all answered
        for (QuizQuestion q : quizQuestions) {
            if (q.getSelectedOption() == null || q.getSelectedOption().isEmpty()) {
                Toast.makeText(this, "Please answer all questions", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        JsonObject body = new JsonObject();
        body.addProperty("userId", userId);
        body.addProperty("lessonId", lessonId);

        JsonObject answersJson = new JsonObject();
        for (QuizQuestion q : quizQuestions) {
            answersJson.addProperty(String.valueOf(q.getId()), q.getSelectedOption());
        }
        body.add("answers", answersJson);

        showLoading(true);

        api.submitReadingQuiz(body).enqueue(new Callback<QuizSubmitResponse>() {
            @Override
            public void onResponse(Call<QuizSubmitResponse> call, Response<QuizSubmitResponse> response) {
                showLoading(false);

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(ReadingActivity.this, "Failed to submit quiz", Toast.LENGTH_SHORT).show();
                    return;
                }

                QuizSubmitResponse res = response.body();

                if (!res.isSuccess()) {
                    if (res.isAlreadyTaken()) {
                        quizTaken = true;
                        tvQuizStatus.setText("Quiz was already completed.");
                        if (btnStartQuiz != null) btnStartQuiz.setVisibility(View.GONE);
                        if (btnSubmitQuiz != null) btnSubmitQuiz.setVisibility(View.GONE);
                        if (quizQuestionsContainer != null) quizQuestionsContainer.setVisibility(View.GONE);
                        btnSaveProgress.setEnabled(true);
                        return;
                    }
                    Toast.makeText(ReadingActivity.this,
                            res.getMessage() != null ? res.getMessage() : "Error saving quiz",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                // SUCCESS
                quizTaken = true;
                int score = res.getScore();
                int total = res.getTotal();

                tvQuizStatus.setText("Quiz Completed • Score: " + score + "/" + total);
                Toast.makeText(ReadingActivity.this,
                        "Quiz submitted! Score: " + score + "/" + total,
                        Toast.LENGTH_LONG).show();

                if (btnStartQuiz != null) btnStartQuiz.setVisibility(View.GONE);
                if (btnSubmitQuiz != null) btnSubmitQuiz.setVisibility(View.GONE);
                if (quizQuestionsContainer != null) quizQuestionsContainer.setVisibility(View.GONE);
                btnSaveProgress.setEnabled(true);

                progressLesson.setProgress(100);
                tvProgressPercent.setText("100% Complete");
            }

            @Override
            public void onFailure(Call<QuizSubmitResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(ReadingActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // -----------------------------------------------------------
    //                     CLEANUP
    // -----------------------------------------------------------

    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            btnPlayPause.setText("Play");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Stop all handler callbacks
        if (handler != null && progressUpdater != null) {
            handler.removeCallbacks(progressUpdater);
        }
        handler.removeCallbacksAndMessages(null);

        // Release media player
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.reset();
                mediaPlayer.release();
            } catch (Exception e) {
                // Already released
            }
            mediaPlayer = null;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // -----------------------------------------------------------
    //                     IMAGES ADAPTER
    // -----------------------------------------------------------

    private static class ImagesAdapter extends RecyclerView.Adapter<ImagesAdapter.ImageViewHolder> {

        private final Context context;
        private final List<String> urls;

        ImagesAdapter(Context context, List<String> urls) {
            this.context = context;
            this.urls = urls;
        }

        @NonNull
        @Override
        public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ImageView iv = new ImageView(context);
            iv.setAdjustViewBounds(true);

            int padding = (int) (8 * context.getResources().getDisplayMetrics().density);
            iv.setPadding(padding, padding, padding, padding);

            return new ImageViewHolder(iv);
        }

        @Override
        public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
            Glide.with(context)
                    .load(urls.get(position))
                    .placeholder(R.drawable.ic_image_placeholder)
                    .into(holder.imageView);
        }

        @Override
        public int getItemCount() {
            return urls.size();
        }

        static class ImageViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;

            ImageViewHolder(@NonNull ImageView itemView) {
                super(itemView);
                this.imageView = itemView;
            }
        }
    }
}