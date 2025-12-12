package com.example.enukeste;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

/* ===========================
   Activity: Role selection (первая страница)
   ФАЙЛ: RoleSelectActivity.java (или MainActivity)
   =========================== */
public class RoleSelectActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Берём простой layout программно (можно использовать XML)
        // Но здесь оставим краткий XML-путь: activity_role_select.xml
        setContentView(R.layout.activity_role_select);

        Button btnStudent = findViewById(R.id.btn_student);
        Button btnTeacher = findViewById(R.id.btn_teacher);

        btnStudent.setOnClickListener(v -> {
            Intent i = new Intent(RoleSelectActivity.this, LoginActivity.class);
            i.putExtra("role", "student");
            startActivity(i);
        });

        btnTeacher.setOnClickListener(v -> {
            Intent i = new Intent(RoleSelectActivity.this, LoginActivity.class);
            i.putExtra("role", "teacher");
            startActivity(i);
        });
    }
}
