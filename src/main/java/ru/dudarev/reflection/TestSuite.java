package ru.dudarev.reflection;

import ru.dudarev.reflection.annotation.MyTest;

public class TestSuite {

    @MyTest(description = "Проверка сложения")
    public void testAddition() {
        int result = 2 + 3;
        if (result != 5) {
            throw new AssertionError("Неверный результат сложения");
        }
    }

    @MyTest(description = "Проверка деления")
    public void testDivision() {
        int result = 10 / 2;
        if (result != 5) {
            throw new AssertionError("Неверный результат деления");
        }
    }

    @MyTest(description = "Демонстрация обработки исключения")
    public void testException() {
        throw new RuntimeException("Тестовая ошибка");
    }

    public void regularMethod() {
        System.out.println("Этот метод не должен запускаться");
    }
}
