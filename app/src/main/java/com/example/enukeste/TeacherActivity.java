package com.example.enukeste;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class TeacherActivity extends AppCompatActivity {

    private TableLayout tableTeacherSchedule;
    private TextView tvTeacherInfo;
    private TextView tvTeacherHint;

    // Модель одной пары (строки в таблице)
    static class Lesson {
        String day;      // Пн, Вт, Ср...
        String time;     // 08:00–08:50
        String group;    // ИС-23-1
        String subject;  // Управление IT-проектами
        String room;     // 1136

        Lesson(String day, String time, String group, String subject, String room) {
            this.day = day;
            this.time = time;
            this.group = group;
            this.subject = subject;
            this.room = room;
        }
    }

    private List<Lesson> lessons = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher);

        tableTeacherSchedule = findViewById(R.id.tableTeacherSchedule);
        tvTeacherInfo = findViewById(R.id.tvTeacherInfo);
        tvTeacherHint = findViewById(R.id.tvTeacherHint);

        // Можно сразу красиво подписать, например:
        tvTeacherInfo.setText("Кафедра: Информационные системы\nПреподаватель: Ахмед Ж.Б.");

        // 1) Заполняем список занятий (пока вручную – имитация авто-заполнения)
        initLessons();

        // 2) Добавляем строки в таблицу
        fillTable();
    }

    // Здесь ты будешь в будущем подгружать данные из Firebase или файла
    private void initLessons() {
        lessons.clear();

        // ПОНЕДЕЛЬНИК
        lessons.add(new Lesson(
                "Пн",
                "08:00–08:50",
                "ИС-23-1",
                "Управление IT-проектами (лаб.)",
                "1136"
        ));
        lessons.add(new Lesson(
                "Пн",
                "09:00–09:50",
                "ИС-23-2",
                "Корпоративные информационные системы (лек.)",
                "213"
        ));

        // ВТОРНИК
        lessons.add(new Lesson(
                "Вт",
                "10:00–10:50",
                "ИС-22-1",
                "Системы поддержки принятия решений",
                "210"
        ));

        // СРЕДА
        lessons.add(new Lesson(
                "Ср",
                "11:00–12:00",
                "ИС-21-1",
                "Искусственный интеллект",
                "120"
        ));

        // ЧЕТВЕРГ
        lessons.add(new Lesson(
                "Чт",
                "12:10–13:00",
                "ИС-23-1",
                "Информационно-поисковые системы",
                "305"
        ));

        // ПЯТНИЦА
        lessons.add(new Lesson(
                "Пт",
                "13:10–14:00",
                "ИС-22-2",
                "Компьютерная обработка изображений",
                "415"
        ));

        // СУББОТА – нет занятий (просто не добавляем Lesson с "Сб")
        // Если хочешь – можно добавить отдельную строку ниже в fillTable()
    }

    private void fillTable() {
        // Оставляем первую строку (шапка), всё остальное очищаем
        int childCount = tableTeacherSchedule.getChildCount();
        if (childCount > 1) {
            tableTeacherSchedule.removeViews(1, childCount - 1);
        }

        // Для каждой пары добавляем новую строку
        for (Lesson lesson : lessons) {
            TableRow row = new TableRow(this);
            row.setPadding(8, 8, 8, 8);

            // День
            TextView tvDay = createCell(lesson.day);
            // Время
            TextView tvTime = createCell(lesson.time);
            // Группа
            TextView tvGroup = createCell(lesson.group);
            // Дисциплина
            TextView tvSubject = createCell(lesson.subject);
            // Аудитория
            TextView tvRoom = createCell(lesson.room);

            row.addView(tvDay);
            row.addView(tvTime);
            row.addView(tvGroup);
            row.addView(tvSubject);
            row.addView(tvRoom);

            tableTeacherSchedule.addView(row);
        }

        // Добавим подпись про субботу
        TextView tvSat = new TextView(this);
        tvSat.setText("\nСуббота: нет занятий");
        tvSat.setTextSize(14f);
        tvSat.setTextColor(0xFF666666);
        tvSat.setGravity(Gravity.START);
        tableTeacherSchedule.addView(tvSat);
    }

    private TextView createCell(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(14f);
        tv.setPadding(4, 0, 4, 0);
        return tv;
    }
}
