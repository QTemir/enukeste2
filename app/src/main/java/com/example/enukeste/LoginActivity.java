package com.example.enukeste;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class LoginActivity extends AppCompatActivity {

    private EditText etIin, etPassword;
    private Button btnLogin;
    private TextView btnGoToRegister;
    private TextView tvRoleTitle;
    private String role = "student";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etIin = findViewById(R.id.et_iin);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        btnGoToRegister = findViewById(R.id.btn_go_to_register);
        tvRoleTitle = findViewById(R.id.tv_role_title);

        // Роль получаем из первой страницы (MainActivity)
        role = getIntent().getStringExtra("role");
        if ("teacher".equals(role)) {
            tvRoleTitle.setText("Вход преподавателя");
        } else {
            tvRoleTitle.setText("Вход студента");
        }

        // Кнопка "Войти"
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String iin = etIin.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (iin.isEmpty() || password.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Введите ИИН и пароль", Toast.LENGTH_SHORT).show();
                    return;
                }

                SharedPreferences prefs = getSharedPreferences("ENUKESTE_PREFS", MODE_PRIVATE);
                String savedIin = prefs.getString(role + "_iin", null);
                String savedPass = prefs.getString(role + "_password", null);

                if (savedIin == null || savedPass == null) {
                    Toast.makeText(LoginActivity.this, "Сначала зарегистрируйтесь", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (iin.equals(savedIin) && password.equals(savedPass)) {
                    // Успешный вход
                    if ("teacher".equals(role)) {
                        startActivity(new Intent(LoginActivity.this, TeacherActivity.class));
                    } else {
                        startActivity(new Intent(LoginActivity.this, StudentActivity.class));
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Неверный ИИН или пароль", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // "Регистрация"
        btnGoToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                intent.putExtra("role", role);
                startActivity(intent);
            }
        });
    }
}
