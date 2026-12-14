package ru.yandex.practicum.gym;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.*;

public class TimetableTest {

    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        //Проверить, что за понедельник вернулось одно занятие
        Assertions.assertEquals(1, timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY).size());

        //Проверить, что за вторник не вернулось занятий
        Assertions.assertEquals(0, timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY).size());
    }

    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        Timetable timetable = new Timetable();

        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);
        TrainingSession thursdayAdultTrainingSession = new TrainingSession(groupAdult, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(20, 0));

        timetable.addNewTrainingSession(thursdayAdultTrainingSession);

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        TrainingSession mondayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession thursdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.THURSDAY, new TimeOfDay(13, 0));
        TrainingSession saturdayChildTrainingSession = new TrainingSession(groupChild, coach,
                DayOfWeek.SATURDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(mondayChildTrainingSession);
        timetable.addNewTrainingSession(thursdayChildTrainingSession);
        timetable.addNewTrainingSession(saturdayChildTrainingSession);

        // Проверить, что за понедельник вернулось одно занятие
        Assertions.assertEquals(1, timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY).size());

        // Проверить, что за четверг вернулось два занятия в правильном порядке: сначала в 13:00, потом в 20:00
        NavigableMap<TimeOfDay, Set<TrainingSession>> sessions =
                timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY);

        Assertions.assertEquals(2, sessions.size());
        Assertions.assertEquals(13, sessions.firstKey().getHours());
        Assertions.assertEquals(20, sessions.lastKey().getHours());

        // Проверить, что за вторник не вернулось занятий
        Assertions.assertEquals(0, timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY).size());
    }

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
        TrainingSession singleTrainingSession = new TrainingSession(group, coach,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        //Проверить, что за понедельник в 13:00 вернулось одно занятие
        Assertions.assertEquals(1,
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.MONDAY,
                        singleTrainingSession.getTimeOfDay()).size()
        );

        //Проверить, что за понедельник в 14:00 не вернулось занятий
        TimeOfDay tod = new TimeOfDay(14, 0);
        Assertions.assertEquals(0, timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, tod).size());
    }

    @Test
    void testGetTrainingSessionsForDayAndTimeMultipleSessions() {
        Timetable timetable = new Timetable();

        TimeOfDay tod = new TimeOfDay(13, 0);

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);

        Coach coachChild = new Coach("Васильев", "Николай", "Сергеевич");
        Coach coachAdult = new Coach("Васильев", "Иван", "Петрович");

        TrainingSession firstTrainingSession = new TrainingSession(groupChild, coachChild,
                DayOfWeek.MONDAY, tod);
        TrainingSession secondTrainingSession = new TrainingSession(groupAdult, coachAdult,
                DayOfWeek.MONDAY, tod);

        timetable.addNewTrainingSession(firstTrainingSession);
        timetable.addNewTrainingSession(secondTrainingSession);

        // Проверяем, что занятия с разными группами и разными преподавателями могут проходить в одно и то же время
        Assertions.assertEquals(2, timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, tod).size());
    }

    @Test
    void testCantBeAddSessionWhenSameGroupInSameDayAndTime() {
        Timetable timetable = new Timetable();

        TimeOfDay tod = new TimeOfDay(13, 0);

        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);

        Coach coachChild = new Coach("Васильев", "Николай", "Сергеевич");
        Coach coachAdult = new Coach("Васильев", "Иван", "Петрович");

        TrainingSession trainingSessionWithSameGroup1 = new TrainingSession(groupAdult, coachChild,
                DayOfWeek.MONDAY, tod);
        TrainingSession trainingSessionWithSameGroup2 = new TrainingSession(groupAdult, coachAdult,
                DayOfWeek.MONDAY, tod);

        timetable.addNewTrainingSession(trainingSessionWithSameGroup1);
        timetable.addNewTrainingSession(trainingSessionWithSameGroup2);

        /* Проверяем, что занятий с одинаковыми группами в одно время быть не может.
        То есть, например, Группа №1 не может существовать в нескольких экземплярах
        в один и тот же день в одно и то же время */
        Assertions.assertEquals(1, timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, tod).size());
    }

    @Test
    void testCantBeAddSessionWhenSameCoachInSameDayAndTime() {
        Timetable timetable = new Timetable();

        TimeOfDay tod = new TimeOfDay(13, 0);

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);

        Coach coachChild = new Coach("Васильев", "Николай", "Сергеевич");

        TrainingSession trainingSessionWithSameCoach1 = new TrainingSession(groupChild, coachChild,
                DayOfWeek.MONDAY, tod);
        TrainingSession trainingSessionWithSameCoach2 = new TrainingSession(groupAdult, coachChild,
                DayOfWeek.MONDAY, tod);

        timetable.addNewTrainingSession(trainingSessionWithSameCoach1);
        timetable.addNewTrainingSession(trainingSessionWithSameCoach2);

        /* Проверяем, что занятий с одинаковыми преподавателями в одно время быть не может.
        То есть, например, Васильев Н.С. не может вести урок в понедельник в 13:00
        сразу и у Группы №1, и у Группы №2 */
        Assertions.assertEquals(1, timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, tod).size());
    }

    @Test
    void testCantBeAddSessionWhenSameGroupAndCoachInSameDayAndTime() {
        Timetable timetable = new Timetable();

        TimeOfDay tod = new TimeOfDay(13, 0);

        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);
        Coach coachAdult = new Coach("Васильев", "Иван", "Петрович");

        TrainingSession trainingSessionWithSameGroupAndCoach1 = new TrainingSession(groupAdult, coachAdult,
                DayOfWeek.MONDAY, tod);
        TrainingSession trainingSessionWithSameGroupAndCoach2 = new TrainingSession(groupAdult, coachAdult,
                DayOfWeek.MONDAY, tod);

        timetable.addNewTrainingSession(trainingSessionWithSameGroupAndCoach1);
        timetable.addNewTrainingSession(trainingSessionWithSameGroupAndCoach2);

        // Проверяем, что в одно время не может существовать одной и той же группы с одним и тем же преподавателем
        Assertions.assertEquals(1, timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, tod).size());
    }

    @Test
    void testGetSortedListFromCountByCoaches() {
        Timetable timetable = new Timetable();

        Coach coachChild = new Coach("Васильев", "Николай", "Сергеевич");
        Coach coachAdult = new Coach("Васильев", "Иван", "Петрович");

        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);
        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);

        TrainingSession thursdayAdultTrainingSession1 = new TrainingSession(groupAdult, coachAdult,
                DayOfWeek.THURSDAY, new TimeOfDay(20, 0));
        TrainingSession mondayChildTrainingSession = new TrainingSession(groupChild, coachChild,
                DayOfWeek.MONDAY, new TimeOfDay(13, 0));
        TrainingSession thursdayChildTrainingSession2 = new TrainingSession(groupChild, coachChild,
                DayOfWeek.THURSDAY, new TimeOfDay(13, 0));
        TrainingSession saturdayChildTrainingSession = new TrainingSession(groupChild, coachChild,
                DayOfWeek.SATURDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(thursdayAdultTrainingSession1);
        timetable.addNewTrainingSession(mondayChildTrainingSession);
        timetable.addNewTrainingSession(thursdayChildTrainingSession2);
        timetable.addNewTrainingSession(saturdayChildTrainingSession);

        int firstCoachCount = timetable.getCountByCoaches().getFirst().getValue();
        int secondCoachCount = timetable.getCountByCoaches().getLast().getValue();

        Assertions.assertEquals(3, firstCoachCount);
        Assertions.assertEquals(1, secondCoachCount);
    }

    @Test
    void testGetCountByCoachesSortAlphabeticallyWhenCountsAreEqual() {
        Timetable timetable = new Timetable();

        Coach coach1 = new Coach("Васильев", "Николай", "Сергеевич");
        Coach coach2 = new Coach("Васильев", "Иван", "Петрович");

        Group group = new Group("Акробатика", Age.CHILD, 60);

        timetable.addNewTrainingSession(new TrainingSession(
                group, coach1, DayOfWeek.MONDAY, new TimeOfDay(10, 0)));

        timetable.addNewTrainingSession(new TrainingSession(
                group, coach2, DayOfWeek.TUESDAY, new TimeOfDay(10, 0)));

        List<Map.Entry<Coach, Integer>> result = timetable.getCountByCoaches();

        Assertions.assertEquals("Васильев Иван Петрович", result.get(0).getKey().toString());
        Assertions.assertEquals("Васильев Николай Сергеевич", result.get(1).getKey().toString());
    }

    @Test
    void testGetCountByCoachesWithoutMiddleName() {
        Timetable timetable = new Timetable();

        Coach coach1 = new Coach("Иванов", "Пётр", null);
        Coach coach2 = new Coach("Иванов", "Иван", " ");
        Group group = new Group("Акробатика", Age.CHILD, 60);

        TrainingSession session1 = new TrainingSession(
                group, coach1, DayOfWeek.MONDAY, new TimeOfDay(10, 0));
        TrainingSession session2 = new TrainingSession(
                group, coach2, DayOfWeek.TUESDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(session1);
        timetable.addNewTrainingSession(session2);

        List<Map.Entry<Coach, Integer>> result = timetable.getCountByCoaches();

        Assertions.assertEquals("Иванов Иван", result.getFirst().getKey().toString());
        Assertions.assertEquals("Иванов Пётр", result.getLast().getKey().toString());
    }

    @Test
    void testGetCountByCoachesWithSameFullName() {
        Timetable timetable = new Timetable();

        Coach coach1 = new Coach("Иванов", "Пётр", "Алексеевич");
        Coach coach2 = new Coach("Иванов", "Пётр", "Алексеевич");
        Group group = new Group("Акробатика", Age.CHILD, 60);

        TrainingSession session1 = new TrainingSession(
                group, coach1, DayOfWeek.MONDAY, new TimeOfDay(10, 0));
        TrainingSession session2 = new TrainingSession(
                group, coach2, DayOfWeek.TUESDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(session1);
        timetable.addNewTrainingSession(session2);

        List<Map.Entry<Coach, Integer>> result = timetable.getCountByCoaches();

        int coachCount = timetable.getCountByCoaches().getFirst().getValue();

        // Проверяем, что 2 преподавателя с одинаковыми инициалами не могут существовать
        Assertions.assertEquals(2, coachCount);
        Assertions.assertEquals(1, result.size());
    }
}
