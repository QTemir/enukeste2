package com.example.enukeste;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ScheduleActivity — универсальная активити для отображения расписания
 * в виде таблицы и для поиска свободных аудиторий.
 *
 * Запуск:
 * Intent i = new Intent(context, ScheduleActivity.class);
 * i.putExtra("role", "student"); // или "teacher"
 * i.putExtra("group", "ИС-23-1"); // опционально
 * i.putExtra("teacherName", "Ахмед Ж.Б."); // опционально
 *
 * Макет: activity_schedule.xml (ниже)
 */
public class ScheduleActivity extends AppCompatActivity {

    private TableLayout tableSchedule;
    private Button btnFindFreeRooms;

    // Временные слоты (можно настраивать)
    private final List<String> timeSlots = Arrays.asList(
            "08:00–08:50",
            "09:00–09:50",
            "10:00–10:50",
            "11:00–12:00",
            "12:10–13:00",
            "13:10–14:00",
            "14:10–15:00",
            "15:10–16:00",
            "16:10–17:00",
            "17:10–18:00",
            "18:10–19:00",
            "19:10–20:00",
            "20:10–21:00"
    );

    // Дни недели в нужном порядке (Пн - Сб)
    private final List<String> weekDays = Arrays.asList(
            "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота"
    );

    // Модель расписания: день -> список уроков (Lesson)
    private Map<String, List<Lesson>> fullSchedule = new LinkedHashMap<>();

    // Список известных аудиторий (для примера)
    private List<String> allRooms = Arrays.asList("1136","213","210","415","120","222","330","305","710");

    // выбранные фильтры (пришли из intent)
    private String role;
    private String group;
    private String teacherName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        tableSchedule = findViewById(R.id.tableSchedule);
        btnFindFreeRooms = findViewById(R.id.btnFindFreeRooms);

        // Получаем параметры запуска (role, group, teacherName)
        Intent i = getIntent();
        role = i.getStringExtra("role");
        group = i.getStringExtra("group");
        teacherName = i.getStringExtra("teacherName");

        if (role == null) role = "student";

        // 1) Инициализируем расписание (для всех групп/преподавателей)
        //    В реальном проекте сюда подгружаем парсером Excel/CSV или из Firebase.
        initExampleFullSchedule();

        // 2) Автозаполнение таблицы (фильтруем по role: если student - показываем по группе,
        //    если teacher - по преподавателю; если фильтра нет, показываем всё)
        populateTableForView();

        // 3) Кнопка "Показать свободные аудитории" — для демонстрации логики
        btnFindFreeRooms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Пример: показать свободные аудитории в Понедельник для первого слота
                String day = "Понедельник";
                String slot = timeSlots.get(0); // "08:00–08:50"

                List<String> free = findFreeRooms(day, slot);

                String msg;
                if (free.isEmpty()) {
                    msg = "Свободных аудиторий нет в " + day + " " + slot;
                } else {
                    msg = "Свободные аудитории в " + day + " " + slot + ": " + String.join(", ", free);
                }
                Toast t = Toast.makeText(ScheduleActivity.this, msg, Toast.LENGTH_LONG);
                t.setGravity(Gravity.CENTER,0,0);
                t.show();
            }
        });
    }

    // ========== Инициализация примера полной базы расписания ==========
    // Здесь можно заменить чтением Excel/CSV или загрузкой из Firebase
    private void initExampleFullSchedule() {
        fullSchedule.clear();

        // Для каждой даты добавляем пустой список
        for (String day : weekDays) {
            fullSchedule.put(day, new ArrayList<Lesson>());
        }

        // Пример: добавляем пары (для нескольких групп/преподавателей)
        // Понедельник
        fullSchedule.get("Понедельник").add(new Lesson("08:00–08:50", "ИС-23-1", "Управление IT-проектами", "лаб", "Ахмед Ж.Б.", "1136"));
        fullSchedule.get("Понедельник").add(new Lesson("09:00–09:50", "ИС-23-1", "Управление IT-проектами", "лаб", "Ахмед Ж.Б.", "1136"));
        fullSchedule.get("Понедельник").add(new Lesson("14:10–15:00", "ИС-22-2", "Корпоративные ИС", "лек", "Сидоров С.В.", "213"));

        // Вторник
        fullSchedule.get("Вторник").add(new Lesson("08:00–08:50", "ИС-23-1", "Системы поддержки принятия решений", "лек", "Петров А.Н.", "210"));
        fullSchedule.get("Вторник").add(new Lesson("10:00–10:50", "ИС-22-2", "Компьютерная обработка изображений", "лек", "Ли К.", "415"));

        // Среда
        fullSchedule.get("Среда").add(new Lesson("09:00–09:50", "ИС-23-1", "Искусственный интеллект", "лек", "Ахмед Ж.Б.", "120"));
        fullSchedule.get("Среда").add(new Lesson("11:00–12:00", "ИС-20-1", "Информационные системы", "пр", "Ким Ю.", "222"));

        // Четверг
        fullSchedule.get("Четверг").add(new Lesson("08:00–08:50", "ИС-21-1", "Теория мультирейтинговых систем", "лек", "Иванова И.И.", "330"));
        fullSchedule.get("Четверг").add(new Lesson("12:10–13:00", "ИС-23-1", "Информационно-поисковые системы", "лаб", "Петров А.Н.", "305"));

        // Пятница
        fullSchedule.get("Пятница").add(new Lesson("09:00–09:50", "ИС-23-1", "Корпоративные ИС", "лаб", "Сидоров С.В.", "213"));
        fullSchedule.get("Пятница").add(new Lesson("13:10–14:00", "ИС-22-2", "Управление IT-проектами", "лек", "Ахмед Ж.Б.", "1136"));

        // Суббота — пусто (нет пар)
        // fullSchedule.get("Суббота") остаётся пустым
    }

    // ========== Построение таблицы для текущего просмотра (студент/преподаватель) ==========
    private void populateTableForView() {
        // Очищаем таблицу и добавляем шапку
        tableSchedule.removeAllViews();

        // Шапка: первая строка с названиями столбцов
        TableRow header = new TableRow(this);
        header.setPadding(8,8,8,8);

        TextView thDay = makeHeaderText("День");
        TextView thTime = makeHeaderText("Время");
        TextView thGroup = makeHeaderText("Группа");
        TextView thSubject = makeHeaderText("Дисциплина");
        TextView thRoom = makeHeaderText("Ауд.");

        header.addView(thDay);
        header.addView(thTime);
        header.addView(thGroup);
        header.addView(thSubject);
        header.addView(thRoom);

        tableSchedule.addView(header);

        // Для каждого дня — добавляем строки
        for (String day : weekDays) {
            List<Lesson> lessons = fullSchedule.get(day);
            if (lessons == null || lessons.isEmpty()) {
                // Если в дне нет пар — добавляем строку "Нет занятий"
                TableRow row = new TableRow(this);
                TextView tvDay = makeCellText(day + ":");
                tvDay.setPadding(8,16,8,16);
                row.addView(tvDay);

                TextView tvNo = makeCellText("Нет занятий");
                TableRow.LayoutParams lp = new TableRow.LayoutParams();
                lp.span = 4;
                tvNo.setLayoutParams(lp);
                row.addView(tvNo);

                tableSchedule.addView(row);
                continue;
            }

            // Если есть пары — добавляем одну строку на каждую пару
            for (Lesson lesson : lessons) {
                // Фильтрация: если роль = student, показываем только пары для этой группы (если group задан)
                if ("student".equals(role) && group != null && !group.isEmpty()) {
                    if (!lesson.group.equalsIgnoreCase(group)) continue;
                }
                // Фильтрация: если роль = teacher, показываем только пары этого препода (если teacherName задан)
                if ("teacher".equals(role) && teacherName != null && !teacherName.isEmpty()) {
                    if (!lesson.teacher.equalsIgnoreCase(teacherName)) continue;
                }

                TableRow row = new TableRow(this);
                row.setPadding(6,6,6,6);

                TextView cDay = makeCellText(day);
                TextView cTime = makeCellText(lesson.time);
                TextView cGroup = makeCellText(lesson.group);
                TextView cSubject = makeCellText(lesson.subject + " (" + lesson.type + ")");
                TextView cRoom = makeCellText(lesson.room);

                row.addView(cDay);
                row.addView(cTime);
                row.addView(cGroup);
                row.addView(cSubject);
                row.addView(cRoom);

                tableSchedule.addView(row);
            }
        }
    }

    // Вспомогательные фабрики TextView
    private TextView makeHeaderText(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(14f);
        tv.setPadding(12,12,12,12);
        tv.setGravity(Gravity.CENTER);
        tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
        return tv;
    }

    private TextView makeCellText(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(13f);
        tv.setPadding(8,8,8,8);
        return tv;
    }

    // ========== Логика: поиск свободных аудиторий ==========
    // Возвращает список аудиторий, которые НЕ используются в данном day/slot в fullSchedule
    private List<String> findFreeRooms(String day, String slotTime) {
        List<String> used = new ArrayList<>();

        List<Lesson> lessons = fullSchedule.get(day);
        if (lessons != null) {
            for (Lesson l : lessons) {
                if (l.time.equals(slotTime)) {
                    used.add(l.room);
                }
            }
        }

        List<String> free = new ArrayList<>();
        for (String r : allRooms) {
            if (!used.contains(r)) free.add(r);
        }
        return free;
    }

    // Модель урока
    private static class Lesson {
        String time;     // "08:00–08:50"
        String group;    // "ИС-23-1"
        String subject;  // "Управление IT-проектами"
        String type;     // "лек/лаб/пр"
        String teacher;  // "Ахмед Ж.Б."
        String room;     // "1136"

        Lesson(String time, String group, String subject, String type, String teacher, String room) {
            this.time = time;
            this.group = group;
            this.subject = subject;
            this.type = type;
            this.teacher = teacher;
            this.room = room;
        }
    }
}
