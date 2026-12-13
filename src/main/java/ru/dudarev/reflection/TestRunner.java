package ru.dudarev.reflection;

import ru.dudarev.reflection.annotation.MyTest;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;

public class TestRunner {

    public static void main(String[] args) {
        TestSuite testSuite = new TestSuite();

        Method[] methods = TestSuite.class.getDeclaredMethods();

        Arrays.sort(methods, Comparator.comparing(Method::getName));

        for (Method method : methods) {
            if (method.isAnnotationPresent(MyTest.class)) {
                MyTest annotation = method.getAnnotation(MyTest.class);

                System.out.println("\nЗапуск метода: " + method.getName());

                if (!annotation.description().isEmpty()) {
                    System.out.println("Описание: " + annotation.description());
                }

                try {
                    method.invoke(testSuite);
                    System.out.println("Результат: OK");
                } catch (InvocationTargetException e) {
                    Throwable cause = e.getCause();
                    System.out.println("Метод " + method.getName() + " завершился с ошибкой: " + cause.getMessage());
                } catch (ReflectiveOperationException e) {
                    System.out.println("Не удалось вызвать метод " + method.getName() + ": " + e.getMessage());
                }
            }
        }
    }
}
