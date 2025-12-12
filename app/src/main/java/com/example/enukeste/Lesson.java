package com.example.enukeste;// ПОЛНЫЙ ПРИМЕР: ENUkeste - логика Lesson + ScheduleManager + Activity'ы
// Поставь вверху свой пакет, например:
// package com.example.enukeste;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
  РАЗМЕЩЕНИЕ КОДА:
  - Каждую public class Activity помести в свой файл, например:
    MainActivity.java, RoleSelectActivity.java, LoginActivity.java,
    RegisterActivity.java, StudentActivity.java, TeacherActivity.java

  - Модели и менеджер можно оставить в отдельном файле ScheduleManager.java
    или поместить внизу каждого файла как внутренние классы.
*/

/* ===========================
   Модель урока (Lesson)
   =========================== */
class Lesson {
    String day;      // "Понедельник"
    String start;    // "08:00"
    String end;      // "08:50"
    String subject;  // "Управление IT-проектами"
    String type;     // "лек"/"лаб"/"пр"
    String teacher;  // "Иванов И.И."
    String room;     // "1136"
    String group;    // "ИС-23-1"

    public Lesson(String day, String start, String end, String subject,
                  String type, String teacher, String room, String group) {
        this.day = day;
        this.start = start;
        this.end = end;
        this.subject = subject;
        this.type = type;
        this.teacher = teacher;
        this.room = room;
        this.group = group;
    }

    public String timeRange() {
        return start + "–" + end;
    }
}

/* ===========================
   ScheduleManager: хранит все пары
   =========================== */
class ScheduleManager {
    // Все уроки проекта
    private final List<Lesson> lessons = new ArrayList<>();

    // Порядок дней
    static final List<String> DAYS = Arrays.asList(
            "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота"
    );

    // Все слот-времена (можно расширить)
    static final List<String> SLOTS = Arrays.asList(
            "08:00", "09:00", "10:00", "11:00", "12:10", "13:10", "14:10",
            "15:10", "16:10", "17:10", "18:10", "19:10", "20:10"
    );

    public ScheduleManager() {
        initDemoData();
    }

    // Здесь лежит тестовое (демо) наполнение — потом заменим парсером Excel/CSV/PDF
    private void initDemoData() {
        lessons.clear();

        // Пример данных, основанный на твоем фото — добавь все группы/пары аналогично
        lessons.add(new Lesson("Понедельник","08:00","08:50","Управление IT-проектами","лаб","Ахмед Ж.Б.","1136","ИС-23-1"));
        lessons.add(new Lesson("Понедельник","09:00","09:50","Управление IT-проектами","лаб","Ахмед Ж.Б.","1136","ИС-23-1"));
        lessons.add(new Lesson("Понедельник","18:10","19:00","Корпоративные ИС","лек","Сергелеева А.","710","ИС-23-1"));

        lessons.add(new Lesson("Вторник","08:00","08:50","Системы поддержки принятия решений","лек","Ким Б.","210","ИС-23-1"));
        lessons.add(new Lesson("Вторник","10:00","10:50","Компьютерная обработка изображений","лек","Жумабеков С.","415","ИС-22-1"));

        lessons.add(new Lesson("Среда","09:00","09:50","Искусственный интеллект","лек","Турсунов А.","120","ИС-22-1"));
        lessons.add(new Lesson("Среда","11:00","12:00","Информационные системы","пр","Аманов Б.","222","ИС-23-1"));

        lessons.add(new Lesson("Четверг","08:00","08:50","Теория мультирейтинговых систем","лек","Омарова Н.","330","ИС-21-1"));
        lessons.add(new Lesson("Четверг","12:10","13:00","Информационно-поисковые системы","лаб","Ильясова М.","305","ИС-23-1"));

        lessons.add(new Lesson("Пятница","09:00","09:50","Корпоративные ИС","лаб","Сергелеева А.","213","ИС-22-1"));
        lessons.add(new Lesson("Пятница","13:10","14:00","Управление IT-проектами","лек","Ахмед Ж.Б.","1136","ИС-21-1"));

        // Добавляем еще примеры для других групп/аудиторий
        lessons.add(new Lesson("Понедельник","10:00","10:50","Системы поддержки принятия решений","лек","Ким Б.","210","ИС-21-1"));
        lessons.add(new Lesson("Вторник","12:10","13:00","Компьютерная обработка изображений","лаб","Жумабеков С.","415","ИС-23-1"));
        // ... добавляй по аналогии
    }

    // Получить расписание по группе (дни -> список уроков)
    public Map<String, List<Lesson>> getScheduleForGroup(String group) {
        Map<String, List<Lesson>> map = emptyWeekMap();
        for (Lesson l : lessons) {
            if (l.group.equalsIgnoreCase(group)) {
                map.get(l.day).add(l);
            }
        }
        sortLessonsInMap(map);
        return map;
    }

    // Получить расписание по преподавателю
    public Map<String, List<Lesson>> getScheduleForTeacher(String teacher) {
        Map<String, List<Lesson>> map = emptyWeekMap();
        for (Lesson l : lessons) {
            if (l.teacher.equalsIgnoreCase(teacher)) {
                map.get(l.day).add(l);
            }
        }
        sortLessonsInMap(map);
        return map;
    }

    // Возвращает свободные аудитории в день и время (start) — включает аудитории, которые НЕ заняты в этот день/время
    public List<String> getFreeRooms(String day, String startTime) {
        // Собираем список всех аудиторий из данных
        List<String> allRooms = new ArrayList<>();
        for (Lesson l : lessons) {
            if (!allRooms.contains(l.room)) allRooms.add(l.room);
        }
        // Помечаем занятые в этот слот
        List<String> busy = new ArrayList<>();
        for (Lesson l : lessons) {
            if (l.day.equals(day) && l.start.equals(startTime)) busy.add(l.room);
        }
        List<String> free = new ArrayList<>();
        for (String r : allRooms) {
            if (!busy.contains(r)) free.add(r);
        }
        Collections.sort(free);
        return free;
    }

    // Добавить/изменить урок (используется позже для редактирования)
    public void addOrUpdateLesson(Lesson l) {
        // простая логика: если есть идентичный (день, start, room, group) — заменяем
        for (int i=0;i<lessons.size();i++) {
            Lesson ex = lessons.get(i);
            if (ex.day.equals(l.day) && ex.start.equals(l.start) && ex.room.equals(l.room) && ex.group.equals(l.group)) {
                lessons.set(i,l);
                return;
            }
        }
        lessons.add(l);
    }

    // Утилиты
    private Map<String, List<Lesson>> emptyWeekMap() {
        Map<String, List<Lesson>> map = new LinkedHashMap<>();
        for (String d : DAYS) map.put(d, new ArrayList<>());
        return map;
    }

    private void sortLessonsInMap(Map<String, List<Lesson>> map) {
        for (List<Lesson> list : map.values()) {
            list.sort(Comparator.comparing(l -> l.start));
        }
    }

    // Метод загрузки из реального файла: сюда позже подключим парсер Excel/CSV
    public void loadFromExcelOrCsv(/*File file*/) {
        // TODO: реализовать парсер и fill lessons
    }

    // Получить все существующие группы (для автоподстановки)
    public List<String> getAllGroups() {
        List<String> groups = new ArrayList<>();
        for (Lesson l : lessons) if (!groups.contains(l.group)) groups.add(l.group);
        return groups;
    }

    // Получить всех преподавателей
    public List<String> getAllTeachers() {
        List<String> t = new ArrayList<>();
        for (Lesson l : lessons) if (!t.contains(l.teacher)) t.add(l.teacher);
        return t;
    }
}

/* ===========================
   Activity: LoginActivity (ввод ИИН + пароль, ссылка Регистрация)
   ФАЙЛ: LoginActivity.java
   =========================== */


/* ===========================
   Activity: StudentActivity (таблица расписания для группы)
   ФАЙЛ: StudentActivity.java
   =========================== */


/* ===========================
   Activity: TeacherActivity (таблица расписания преподавателя + поиск свободных аудиторий)
   ФАЙЛ: TeacherActivity.java
   =========================== */
