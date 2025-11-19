package com.app.lexio.network;

import com.app.lexio.models.Course;
import com.app.lexio.models.GenericResponse;
import com.app.lexio.models.LessonsResponse;
import com.app.lexio.models.ListeningLessonResponse;
import com.app.lexio.models.LoginResponse;
import com.app.lexio.models.QuizFetchResponse;
import com.app.lexio.models.QuizSubmitResponse;
import com.google.gson.JsonObject;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface ApiInterface {

    @FormUrlEncoded
    @POST("login.php")
    Call<LoginResponse> loginUser(
            @Field("email") String email,
            @Field("password") String password
    );

    @FormUrlEncoded
    @POST("register.php")
    Call<GenericResponse> registerUser(
            @Field("fullname") String fullName,
            @Field("username") String userName,
            @Field("email") String email,
            @Field("password") String password,
            @Field("role") String role
    );

    @GET("courses.php")
    Call<List<Course>> getCourses();

    @GET("lessons.php")
    Call<LessonsResponse> getLessons(@Query("courseId") int courseId);

    /**
     * Get lesson details with media, completion status, etc.
     * Used by: fetchLessonDetails()
     */
    @GET("get_listening_lesson.php")
    Call<ListeningLessonResponse> getListeningLesson(
            @Query("lessonId") int lessonId,
            @Query("userId") int userId
    );


    /**
     * Save practice answer for courses 5, 6, 7
     * Used by: savePractice()
     */
    @FormUrlEncoded
    @POST("save_practice.php")
    Call<GenericResponse> savePractice(
            @Field("lesson_id") int lessonId,
            @Field("answerText") String answerText
    );

    /**
     * Mark lesson as complete (save progress)
     * Used by: markComplete()
     */
    @FormUrlEncoded
    @POST("save_progress.php")
    Call<GenericResponse> saveProgress(
            @Field("userId") int userId,
            @Field("lessonId") int lessonId,
            @Field("progress") String progress
    );


    // ========== QUIZ ENDPOINTS (Course 3) ==========

    /**
     * Get quiz questions for a lesson
     * Used by: loadQuiz()
     */
    @GET("fetch_quiz.php")
    Call<QuizFetchResponse> getReadingQuiz(
            @Query("lessonId") int lessonId
    );

    /**
     * Submit quiz answers and save score
     * Used by: submitQuiz()
     */

    @POST("save_quiz_score.php")
    Call<QuizSubmitResponse> submitReadingQuiz(@Body JsonObject body);


    // ========== FILE UPLOAD ENDPOINTS (Course 4) ==========

    /**
     * Upload assignment file (PDF) for phonics course
     * Used by: uploadFile()
     */
    @Multipart
    @POST("upload_lesson.php")
    Call<GenericResponse> uploadLessonFile(
            @Part("user_id") RequestBody userId,
            @Part("lesson_id") RequestBody lessonId,
            @Part MultipartBody.Part file
    );
}