package com.app.lexio.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.app.lexio.R;
import com.app.lexio.Adapters.CategoryAdapter;
import com.app.lexio.models.Category;
import com.app.lexio.network.ApiInterface;
import com.app.lexio.network.ApiClient;
import com.app.lexio.models.Lesson;
import com.app.lexio.models.LessonsData;
import com.app.lexio.models.LessonsResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;

public class LessonsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvCourseName, tvCourseDescription, tvTotalLessons;

    private int courseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lessons);

        // Get course ID from intent
        courseId = getIntent().getIntExtra("courseId", 0);

        if (courseId == 0) {
            Toast.makeText(this, "Invalid course", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadLessons();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewLessons);
        progressBar = findViewById(R.id.progressBar);
        tvCourseName = findViewById(R.id.tvCourseName);
        tvCourseDescription = findViewById(R.id.tvCourseDescription);
        tvTotalLessons = findViewById(R.id.tvTotalLessons);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void loadLessons() {
        showLoading(true);

        ApiInterface apiService = ApiClient.getClient().create(ApiInterface.class);
        apiService.getLessons(courseId).enqueue(new Callback<LessonsResponse>() {
            @Override
            public void onResponse(Call<LessonsResponse> call, Response<LessonsResponse> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    LessonsData data = response.body().getData();
                    if (data != null) {
                        displayLessons(data);
                    }
                } else {
                    Toast.makeText(LessonsActivity.this,
                            "Failed to load lessons", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LessonsResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(LessonsActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayLessons(LessonsData data) {
        tvCourseName.setText(data.getCourseName());
        tvCourseDescription.setText(data.getCourseDescription());
        tvTotalLessons.setText("Total Lessons: " + data.getTotalLessons());



        if (data.isHasCategories() && data.getCategories() != null) {
            // Display with categories (Reading course)
            CategoryAdapter adapter = new CategoryAdapter(data.getCategories(),
                    new CategoryAdapter.OnLessonClickListener() {
                        @Override
                        public void onLessonClick(Lesson lesson) {
                            openLesson(lesson);
                        }
                    });
            recyclerView.setAdapter(adapter);
        } else if (data.getLessons() != null) {
        // Categorize dynamically
        Map<String, List<Lesson>> groupedLessons = groupLessonsByTitleRules(
                data.getCourseName(), data.getLessons());

        List<Category> autoCategories = new ArrayList<>();
        for (Map.Entry<String, List<Lesson>> entry : groupedLessons.entrySet()) {
            Category cat = new Category();
            cat.setCategoryName(entry.getKey());
            cat.setLessons(entry.getValue());
            autoCategories.add(cat);
        }

        CategoryAdapter adapter = new CategoryAdapter(autoCategories,
                new CategoryAdapter.OnLessonClickListener() {
                    @Override
                    public void onLessonClick(Lesson lesson) {
                        openLesson(lesson);
                    }
                });
        recyclerView.setAdapter(adapter);
    }

}

    private void openLesson(Lesson lesson) {

        Intent intent;

        switch (courseId) {

            case 1: // Listening and Comprehension
                intent = new Intent(this, ReadingActivity.class);
                break;

            case 4: // Phonics
                intent = new Intent(this, PhonicsActivity.class);
                break;

            case 5: // Blending Skills
                intent = new Intent(this, BlendingSkillsActivity.class);
                break;

            case 6: // Phonemes
                intent = new Intent(this, PhonemesActivity.class);
                break;

            case 7: // Segmenting Words
                intent = new Intent(this, SegmentingActivity.class);
                break;

            default:
                // fallback if new/unknown course
                intent = new Intent(this,Child.class);
                break;
        }

        intent.putExtra("lessonId", lesson.getLessonId());
        intent.putExtra("courseId", courseId);
        intent.putExtra("lessonTitle", lesson.getLessonTitle());

        startActivity(intent);
    }



    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    private Map<String, List<Lesson>> groupLessonsByTitleRules(String courseName, List<Lesson> lessons) {
        Map<String, List<Lesson>> grouped = new LinkedHashMap<>();

        for (Lesson lesson : lessons) {
            String title = lesson.getLessonTitle().trim();
            String categoryName = "Other";

            if (courseName.equalsIgnoreCase("Phonemes")) {
                // after word "Phonemes" take next 4 words
                categoryName = extractWordsAfter(title, "Phonemes", 2);

            } else if (courseName.equalsIgnoreCase("Phonics")) {
                // after word "Phonics" take next 3 words
                categoryName = extractWordsAfter(title, "Phonics", 3);

            } else if (courseName.toLowerCase().startsWith("blending")) {
                if (title.toLowerCase().contains("word chain"))
                    categoryName = "Word Chain";
                else if (title.toLowerCase().contains("consonant cluster"))
                    categoryName = "Consonant Clusters";
                else categoryName = "General";




            } else if (courseName.toLowerCase().startsWith("segmenting")) {
                // any Segmenting course (even "Segmenting Words" etc.)
                categoryName = "All Lessons";
            }
            // Add to map
            if (!grouped.containsKey(categoryName)) {
                grouped.put(categoryName, new ArrayList<>());
            }
            grouped.get(categoryName).add(lesson);
        }

        return grouped;
    }

    // helper: extract X words after keyword
    private String extractWordsAfter(String title, String keyword, int wordCount) {
        String[] parts = title.split("\\s+");
        int idx = -1;
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equalsIgnoreCase(keyword)) {
                idx = i;
                break;
            }
        }
        if (idx == -1 || idx + wordCount >= parts.length) return "General";

        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= wordCount && idx + i < parts.length; i++) {
            String word = parts[idx + i];
            if (word.equalsIgnoreCase("Lesson")) break; // stop at "Lesson"
            sb.append(word).append(" ");
        }
        return sb.toString().trim();
    }

}
