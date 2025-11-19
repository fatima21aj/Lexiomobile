package com.app.lexio.Activities;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.app.lexio.R;
import com.app.lexio.Adapters.CourseAdapter;
import com.app.lexio.models.Course;
import com.app.lexio.network.ApiClient;
import com.app.lexio.network.ApiInterface;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.ResponseBody;
import org.json.JSONObject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Child extends AppCompatActivity {

    private TextView usernameText;
    private ImageView profileImage;
    private RecyclerView coursesRecyclerView;
    private CourseAdapter courseAdapter;
    private MaterialButton logoutBtn, accessibilityBtn;
    private FloatingActionButton parentModeFab;

    private List<Course> courseList = new ArrayList<>();
    private String userName;
    private int userId;

    // For image upload
    private Uri selectedImageUri;
    private Bitmap selectedImageBitmap;
    private AlertDialog uploadDialog;

    // Activity result launcher for image picker
    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    try {
                        selectedImageBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                        showUploadDialog();
                    } catch (IOException e) {
                        Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child);

        // Get user info from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("LexioPrefs", MODE_PRIVATE);
        userName = prefs.getString("UserName", "Student");
        userId = prefs.getInt("UserId", 0);

        initializeViews();
        setupRecyclerView();
        setupClickListeners();
        loadCourses();

    }

    private void initializeViews() {
        usernameText = findViewById(R.id.usernameText);
        profileImage = findViewById(R.id.profileImage);
        coursesRecyclerView = findViewById(R.id.coursesRecyclerView);
        logoutBtn = findViewById(R.id.logoutBtn);
        accessibilityBtn = findViewById(R.id.accessibilityBtn);
        parentModeFab = findViewById(R.id.parentModeFab);

        // Set username (first name only)
        String firstName = userName.split(" ")[0];
        usernameText.setText(firstName);
    }

    private void setupRecyclerView() {
        coursesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        courseAdapter = new CourseAdapter(courseList, this::onCourseClick);
        coursesRecyclerView.setAdapter(courseAdapter);
    }

    private void setupClickListeners() {
        logoutBtn.setOnClickListener(v -> logout());

        accessibilityBtn.setOnClickListener(v -> {
            // TODO: Implement accessibility menu
            Toast.makeText(this, "Accessibility options", Toast.LENGTH_SHORT).show();
        });

        parentModeFab.setOnClickListener(v -> {
            // Navigate to parent activity
            startActivity(new Intent(Child.this, Parent.class));
        });

        profileImage.setOnClickListener(v -> {
            // Open image picker
            pickImageLauncher.launch("image/*");
        });
    }

    private void showUploadDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialogue_upload_photo, null);
        builder.setView(dialogView);

        ImageView previewImage = dialogView.findViewById(R.id.previewImage);
        MaterialButton choosePhotoBtn = dialogView.findViewById(R.id.choosePhotoBtn);
        MaterialButton uploadBtn = dialogView.findViewById(R.id.uploadBtn);
        MaterialButton cancelBtn = dialogView.findViewById(R.id.cancelBtn);

        // Show selected image
        if (selectedImageBitmap != null) {
            previewImage.setImageBitmap(selectedImageBitmap);
            uploadBtn.setEnabled(true);
        }

        choosePhotoBtn.setOnClickListener(v -> {
            if (uploadDialog != null) {
                uploadDialog.dismiss();
            }
            pickImageLauncher.launch("image/*");
        });

        uploadBtn.setOnClickListener(v -> {

        });

        cancelBtn.setOnClickListener(v -> {
            if (uploadDialog != null) {
                uploadDialog.dismiss();
            }
        });

        uploadDialog = builder.create();
        uploadDialog.show();
    }


    private void loadCourses() {
        // Define course colors
        int[] courseColors = {
                Color.parseColor("#3B82F6"), // Blue - Reading
                Color.parseColor("#8B5CF6"), // Purple - Writing
                Color.parseColor("#14B8A6"), // Teal - Listening
                Color.parseColor("#F97316"), // Orange - Speaking
                Color.parseColor("#EC4899"), // Pink - Recognition
                Color.parseColor("#22C55E")  // Green - Comprehension
        };

        int[] courseIcons = {
                R.drawable.ic_book,       // Reading
                R.drawable.ic_pen,        // Writing
                R.drawable.ic_headphones, // Listening
                R.drawable.ic_mic,        // Speaking
                R.drawable.ic_eye,        // Recognition
                R.drawable.ic_brain       // Comprehension
        };

        ApiInterface api = ApiClient.getClient().create(ApiInterface.class);
        Call<List<Course>> call = api.getCourses();

        call.enqueue(new Callback<List<Course>>() {
            @Override
            public void onResponse(Call<List<Course>> call, Response<List<Course>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    courseList.clear();
                    List<Course> courses = response.body();

                    // Assign colors and icons to courses
                    for (int i = 0; i < courses.size(); i++) {
                        Course course = courses.get(i);
                        course.setColor(courseColors[i % courseColors.length]);
                        course.setIconResId(courseIcons[i % courseIcons.length]);
                        courseList.add(course);
                    }

                    courseAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(Child.this, "Failed to load courses", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Course>> call, Throwable t) {
                Toast.makeText(Child.this, "Connection error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onCourseClick(Course course) {
        // Navigate to course detail or lesson activity
        Intent intent = new Intent(Child.this, LessonsActivity.class);
        intent.putExtra("courseId", course.getCourseId());
        intent.putExtra("courseName", course.getCourseName());
        startActivity(intent);
    }

    private void logout() {
        SharedPreferences prefs = getSharedPreferences("LexioPrefs", MODE_PRIVATE);
        prefs.edit().clear().apply();

        Intent intent = new Intent(Child.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}