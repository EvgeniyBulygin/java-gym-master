package ru.yandex.practicum.gym;

import java.util.*;

public class Timetable {

    private final Map<DayOfWeek, TreeMap<TimeOfDay, Set<TrainingSession>>> timetable = new HashMap<>();

    public void addNewTrainingSession(TrainingSession trainingSession) {
        // сохраняем занятие в расписании
        DayOfWeek day = trainingSession.getDayOfWeek();
        TimeOfDay time = trainingSession.getTimeOfDay();

        TreeMap<TimeOfDay, Set<TrainingSession>> dayTable =
                timetable.computeIfAbsent(day, k -> new TreeMap<>());
        Set<TrainingSession> sessions = dayTable.get(time);

        if (sessions == null) {
            dayTable.put(time, Set.of(trainingSession));

            System.out.println("Тренировка добавлена в расписание.");
            return;
        }

        boolean conflict = false;
        for (TrainingSession session : sessions) {
            if (session.getGroup().equals(trainingSession.getGroup())
                    || session.getCoach().equals(trainingSession.getCoach())) {
                conflict = true;
                break;
            }
        }

        if (conflict) {
            System.out.println("Некорректный ввод данных.");
            return;
        }

        Set<TrainingSession> newSessions = new HashSet<>(sessions);
        newSessions.add(trainingSession);
        dayTable.put(time, Collections.unmodifiableSet(newSessions));
        System.out.println("Тренировка добавлена в расписание.");
    }

    public NavigableMap<TimeOfDay, Set<TrainingSession>> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        // получаем все тренировки за конкретный день в упорядоченном виде со сложностью О(1)
        NavigableMap<TimeOfDay, Set<TrainingSession>> sessions = timetable.get(dayOfWeek);

        if (sessions == null) {
            System.out.println("Сегодня тренировок нет.");
            return Collections.emptyNavigableMap();
        }

        return Collections.unmodifiableNavigableMap(sessions);
    }

    public Set<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        // получаем все тренировки за конкретный день в конкретное время со сложностью О(log(n))
        NavigableMap<TimeOfDay, Set<TrainingSession>> sessions = timetable.get(dayOfWeek);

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

    public List<Map.Entry<Coach, Integer>> getCountByCoaches() {

        Map<Coach, Integer> coachSessions = new HashMap<>();

        for (TreeMap<TimeOfDay, Set<TrainingSession>> sessionGroups : timetable.values()) {
            for (Set<TrainingSession> sessions : sessionGroups.values()) {
                for (TrainingSession trainingSession : sessions) {
                    Coach coach = trainingSession.getCoach();
                    coachSessions.put(coach, coachSessions.getOrDefault(coach, 0) + 1);
                }
            }
        }

        List<Map.Entry<Coach, Integer>> sortedList = new ArrayList<>(coachSessions.entrySet());

        sortedList.sort((entry1, entry2) -> {

            int result = Integer.compare(entry2.getValue(), entry1.getValue());

            if (result == 0) {
                return entry1.getKey().compareTo(entry2.getKey());
            }

            return result;
        });

        return sortedList;
    }
}
