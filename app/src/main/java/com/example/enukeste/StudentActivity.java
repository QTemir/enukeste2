package com.example.enukeste;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StudentActivity extends AppCompatActivity {

    private TableLayout tableStudentSchedule;

    // Храним расписание: День -> Список пар (объект Lesson)
    private Map<String, List<Lesson>> schedule = new LinkedHashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);

        tableStudentSchedule = findViewById(R.id.tableStudentSchedule);

        initSchedule();   // Создаём расписание
        fillTable();      // Выводим его в таблицу
    }

    // -----------------------------
    // Модель "Пары" для таблицы
    // -----------------------------
    private static class Lesson {
        String time;
        String subject;
        String room;

        Lesson(String time, String subject, String room) {
            this.time = time;
            this.subject = subject;
            this.room = room;
        }
    }

    // -----------------------------
    // Создаём расписание студента
    // -----------------------------
    private void initSchedule() {
        schedule.clear();

        // ПОНЕДЕЛЬНИК
        List<Lesson> mon = new ArrayList<>();
        mon.add(new Lesson("08:00–08:50", "Управление IT-проектами (лаб)", "1136"));
        mon.add(new Lesson("09:00–09:50", "Управление IT-проектами (лаб)", "1136"));
        mon.add(new Lesson("18:10–19:00", "Корпоративные ИС (лек)", "710"));
        schedule.put("Пн", mon);

        // ВТОРНИК
        List<Lesson> tue = new ArrayList<>();
        tue.add(new Lesson("08:00–08:50", "Системы поддержки решений (лек)", "210"));
        tue.add(new Lesson("10:00–10:50", "Комп. обработка изображений (лек)", "415"));
        schedule.put("Вт", tue);

        // СРЕДА
        List<Lesson> wed = new ArrayList<>();
        wed.add(new Lesson("09:00–09:50", "Искусственный интеллект", "120"));
        wed.add(new Lesson("11:00–12:00", "Инф. системы", "222"));
        schedule.put("Ср", wed);

        // ЧЕТВЕРГ
        List<Lesson> thu = new ArrayList<>();
        thu.add(new Lesson("08:00–08:50", "Теория мультирейтинговых систем", "330"));
        thu.add(new Lesson("12:10–13:00", "Инф.-поисковые системы", "305"));
        schedule.put("Чт", thu);

        // ПЯТНИЦА
        List<Lesson> fri = new ArrayList<>();
        fri.add(new Lesson("09:00–09:50", "Корпоративные ИС (лаб)", "213"));
        fri.add(new Lesson("13:10–14:00", "Управление IT-проектами (лек)", "1136"));
        schedule.put("Пт", fri);

        // СУББОТА
        schedule.put("Сб", new ArrayList<>());   // пусто
    }

    // -----------------------------
    // Заполняем таблицу строками
    // -----------------------------
    private void fillTable() {

        // начинаем заполнять строки ниже шапки (шапка в XML)
        for (Map.Entry<String, List<Lesson>> entry : schedule.entrySet()) {
            String day = entry.getKey();
            List<Lesson> lessons = entry.getValue();

            if (lessons.isEmpty()) {
                // СУББОТА — НЕТ ЗАНЯТИЙ
                TableRow row = createRow();
                row.addView(createCell(day));
                row.addView(createCell("-"));
                row.addView(createCell("Нет занятий"));
                row.addView(createCell("-"));
                row.addView(createCell("-"));
                tableStudentSchedule.addView(row);
            } else {
                for (Lesson lesson : lessons) {
                    TableRow row = createRow();
                    row.addView(createCell(day));
                    row.addView(createCell(lesson.time));
                    row.addView(createCell(lesson.subject));
                    row.addView(createCell("Ахмед Ж.Б."));  // Можно позже менять по базе
                    row.addView(createCell(lesson.room));
                    tableStudentSchedule.addView(row);
                }
            }
        }
    }

    // Создаём строку таблицы
    private TableRow createRow() {
        TableRow row = new TableRow(this);
        TableLayout.LayoutParams lp = new TableLayout.LayoutParams(
                TableLayout.LayoutParams.MATCH_PARENT,
                TableLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMargins(0, 4, 0, 4);
        row.setLayoutParams(lp);
        row.setPadding(8, 8, 8, 8);
        return row;
    }

    // Создаём ячейку таблицы
    private TextView createCell(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(14f);
        tv.setPadding(4, 0, 4, 0);
        tv.setGravity(Gravity.START);
        return tv;
    }
}
