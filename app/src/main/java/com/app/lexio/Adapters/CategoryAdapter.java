package com.app.lexio.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.lexio.R;
import com.app.lexio.models.Category;
import com.app.lexio.models.Lesson;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private List<Category> categories;
    private OnLessonClickListener listener;

    // keep your original interface here
    public interface OnLessonClickListener {
        void onLessonClick(Lesson lesson);
    }

    public CategoryAdapter(List<Category> categories, OnLessonClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.tvCategoryName.setText(category.getCategoryName());

        List<Lesson> lessons = category.getLessons() != null ? category.getLessons() : java.util.Collections.emptyList();

        // bridge between CategoryAdapter.OnLessonClickListener → LessonAdapter.OnLessonClickListener
        LessonAdapter lessonAdapter = new LessonAdapter(
                lessons,
                new LessonAdapter.OnLessonClickListener() {
                    @Override
                    public void onLessonClick(Lesson lesson) {
                        if (listener != null) {
                            listener.onLessonClick(lesson); // forward click
                        }
                    }
                }
        );

        holder.recyclerViewLessons.setLayoutManager(
                new LinearLayoutManager(holder.itemView.getContext())
        );
        holder.recyclerViewLessons.setNestedScrollingEnabled(false);
        holder.recyclerViewLessons.setAdapter(lessonAdapter);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName;
        RecyclerView recyclerViewLessons;

        CategoryViewHolder(View view) {
            super(view);
            tvCategoryName = view.findViewById(R.id.tvCategoryName);
            recyclerViewLessons = view.findViewById(R.id.recyclerViewLessons);
        }
    }
}
