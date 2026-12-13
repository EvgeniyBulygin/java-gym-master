package ru.yandex.practicum.gym;

import java.util.*;

public class Timetable {

    private final Map<DayOfWeek, TreeMap<TimeOfDay, HashSet<TrainingSession>>> timetable = new HashMap<>();

    public void addNewTrainingSession(TrainingSession trainingSession) {
        // сохраняем занятие в расписании
        DayOfWeek day = trainingSession.getDayOfWeek();
        TimeOfDay time = trainingSession.getTimeOfDay();

        HashSet<TrainingSession> sessions = timetable
                .computeIfAbsent(day, k -> new TreeMap<>())
                .computeIfAbsent(time, k -> new HashSet<>());

        for (TrainingSession session : sessions) {
            if (session.getGroup().equals(trainingSession.getGroup())
                    || session.getCoach().equals(trainingSession.getCoach())) {
                System.out.println("Некорректный ввод данных.");
                return;
            }
        }

        sessions.add(trainingSession);
        System.out.println("Тренировка добавлена в расписание.");
    }

    public NavigableMap<TimeOfDay, HashSet<TrainingSession>> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        // получаем все тренировки за конкретный день в упорядоченном виде со сложностью О(1)
        NavigableMap<TimeOfDay, HashSet<TrainingSession>> sessions = timetable.get(dayOfWeek);

        if (sessions == null) {
            System.out.println("Сегодня тренировок нет.");
            return Collections.emptyNavigableMap();
        }

        return Collections.unmodifiableNavigableMap(sessions);
    }

    public Set<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        // получаем все тренировки за конкретный день в конкретное время со сложностью О(log(n))
        NavigableMap<TimeOfDay, HashSet<TrainingSession>> sessions = timetable.get(dayOfWeek);

        if (sessions == null) {
            System.out.println("Сегодня тренировок нет.");
            return Collections.emptySet();
        }

        Set<TrainingSession> trainingSessions = sessions.get(timeOfDay);

        if (trainingSessions == null) {
            System.out.println("Сегодня в это время тренировок нет.");
            return Collections.emptySet();
        }

        return Collections.unmodifiableSet(trainingSessions);
    }

    public List<Map.Entry<String, Integer>> getCountByCoaches() {

        Map<String, Integer> coachSessions = new HashMap<>();

        for (TreeMap<TimeOfDay, HashSet<TrainingSession>> sessionGroups : timetable.values()) {
            for (HashSet<TrainingSession> sessions : sessionGroups.values()) {
                for (TrainingSession trainingSession : sessions) {
                    String snm = getString(trainingSession);
                    coachSessions.put(snm, coachSessions.getOrDefault(snm, 0) + 1);
                }
            }
        }

        List<Map.Entry<String, Integer>> sortedList = new ArrayList<>(coachSessions.entrySet());

        sortedList.sort((entry1, entry2) -> {

            int result = Integer.compare(entry2.getValue(), entry1.getValue());

            if (result == 0) {
                return entry1.getKey().compareTo(entry2.getKey());
            }

            return result;
        });

        return sortedList;
    }

    private String getString(TrainingSession trainingSession) {
        Coach coach = trainingSession.getCoach();
        String name = coach.getName();
        String surname = coach.getSurname();
        String middleName = coach.getMiddleName();
        String snm;

        if (middleName == null || middleName.isBlank()) {
            snm = surname + " " + name.charAt(0) + ".";
        } else {
            snm = surname + " " + name.charAt(0) + "." + middleName.charAt(0) + ".";
        }
        return snm;
    }
}
