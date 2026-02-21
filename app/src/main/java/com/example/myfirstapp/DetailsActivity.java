package com.example.myfirstapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class DetailsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private Task currentTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        dbHelper = new DatabaseHelper(this);
        int taskId = getIntent().getIntExtra("TASK_ID", -1);

        // Загрузка задачи
        try {
            currentTask = findTaskById(taskId);
            if (currentTask != null) {
                TextView tvTaskTitle = findViewById(R.id.tvTaskTitle);
                TextView tvTaskDesc = findViewById(R.id.tvTaskDesc);
                TextView tvTaskId = findViewById(R.id.tvTaskId);

                tvTaskTitle.setText(currentTask.getTitle());
                tvTaskDesc.setText(currentTask.getDescription());
                tvTaskId.setText("ID: #" + currentTask.getId());
            } else {
                Toast.makeText(this, "❌ Задача не найдена!", Toast.LENGTH_LONG).show();
                finish();
            }
        } catch (Exception e) {
            Toast.makeText(this, "💥 Ошибка загрузки: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }

        // Кнопка Удалить
        Button btnDeleteTask = findViewById(R.id.btnDeleteTask);
        btnDeleteTask.setOnClickListener(v -> {
            try {
                if (dbHelper.deleteTask(currentTask.getId())) {
                    Toast.makeText(this, "🗑️ Задача удалена!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(this, "❌ Ошибка удаления!", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "💥 Ошибка БД: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Кнопка Редактировать
        Button btnEditTask = findViewById(R.id.btnEditTask);
        btnEditTask.setOnClickListener(v -> {
            // TODO: Создать диалог редактирования
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
            builder.setTitle("✏️ Редактировать задачу");

            // Создаем поля ввода
            android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
            layout.setOrientation(android.widget.LinearLayout.VERTICAL);
            layout.setPadding(50, 20, 50, 20);

            final android.widget.EditText titleInput = new android.widget.EditText(this);
            titleInput.setText(currentTask.getTitle());
            titleInput.setHint("Название");
            layout.addView(titleInput);

            final android.widget.EditText descInput = new android.widget.EditText(this);
            descInput.setText(currentTask.getDescription());
            descInput.setHint("Описание");
            layout.addView(descInput);

            builder.setView(layout);

            builder.setPositiveButton("Сохранить", (dialog, which) -> {
                String newTitle = titleInput.getText().toString().trim();
                String newDesc = descInput.getText().toString().trim();

                if (newTitle.isEmpty() || newDesc.isEmpty()) {
                    Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                    return;
                }

                currentTask.setTitle(newTitle);
                currentTask.setDescription(newDesc);

                if (dbHelper.updateTask(currentTask)) {
                    Toast.makeText(this, "✅ Задача обновлена!", Toast.LENGTH_SHORT).show();
                    // Обновляем отображение
                    TextView tvTaskTitle = findViewById(R.id.tvTaskTitle);
                    TextView tvTaskDesc = findViewById(R.id.tvTaskDesc);
                    tvTaskTitle.setText(newTitle);
                    tvTaskDesc.setText(newDesc);
                    setResult(RESULT_OK);
                } else {
                    Toast.makeText(this, "❌ Ошибка обновления", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Отмена", null);
            builder.show();
        });
    }

    private Task findTaskById(int id) {
        List<Task> allTasks = dbHelper.getAllTasks();
        for (Task task : allTasks) {
            if (task.getId() == id) {
                return task;
            }
        }
        return null;
    }
}