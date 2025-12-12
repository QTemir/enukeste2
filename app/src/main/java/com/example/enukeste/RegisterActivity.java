package com.example.enukeste;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class RegisterActivity extends AppCompatActivity {

    private EditText etIin, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvRoleTitle;
    private String role = "student"; // по умолчанию студент

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etIin = findViewById(R.id.et_iin);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        tvRoleTitle = findViewById(R.id.tv_role_title);

        // Получаем роль из LoginActivity
        role = getIntent().getStringExtra("role");
        if ("teacher".equals(role)) {
            tvRoleTitle.setText("Регистрация преподавателя");
        } else {
            tvRoleTitle.setText("Регистрация студента");
        }

        // Кнопка "Зарегистрироваться"
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String iin = etIin.getText().toString().trim();
                String pass = etPassword.getText().toString().trim();
                String confirm = etConfirmPassword.getText().toString().trim();

                if (iin.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (iin.length() != 12) {
                    Toast.makeText(RegisterActivity.this, "ИИН должен быть 12 цифр", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!pass.equals(confirm)) {
                    Toast.makeText(RegisterActivity.this, "Пароли не совпадают", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Сохраняем в SharedPreferences (локально на телефоне)
                SharedPreferences prefs = getSharedPreferences("ENUKESTE_PREFS", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();

                // ключи зависят от роли
                editor.putString(role + "_iin", iin);
                editor.putString(role + "_password", pass);
                editor.apply();

                Toast.makeText(RegisterActivity.this, "Успешная регистрация", Toast.LENGTH_SHORT).show();

                // Закрываем экран регистрации и возвращаемся на Login
                finish();
            }
        });
    }
}
