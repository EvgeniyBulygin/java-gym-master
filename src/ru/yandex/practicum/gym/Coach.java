package ru.yandex.practicum.gym;

import java.util.Objects;

public class Coach implements Comparable<Coach> {

    //фамилия
    private final String surname;
    //имя
    private final String name;
    //отчество
    private final String middleName;

    public Coach(String surname, String name, String middleName) {
        this.surname = surname;
        this.name = name;
        this.middleName = middleName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Coach coach = (Coach) o;
        return Objects.equals(surname, coach.surname) && Objects.equals(name, coach.name) && Objects.equals(middleName, coach.middleName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(surname, name, middleName);
    }

    public String getSurname() {
        return surname;
    }

    public String getName() {
        return name;
    }

    public String getMiddleName() {
        return middleName;
    }

    @Override
    public String toString() {
        return surname + " " + name + (middleName == null || middleName.isBlank() ? "" : " " + middleName);
    }

    @Override
    public int compareTo(Coach c) {
        int result = this.getSurname().compareTo(c.getSurname());

        if (result == 0) {
            result = this.getName().compareTo(c.getName());
        }

        if (result == 0) {
            if (this.getMiddleName() == null && c.getMiddleName() == null) {
                return 0;
            } else if (this.getMiddleName() == null) {
                return -1;
            } else if (c.getMiddleName() == null) {
                return 1;
            }

            result = this.getMiddleName().compareTo(c.getMiddleName());
        }

        return result;
    }
}
