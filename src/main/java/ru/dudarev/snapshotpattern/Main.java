package ru.dudarev.snapshotpattern;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        SnapShotPattern builder = new SnapShotPattern("Hello");

        System.out.println("=== SnapShotPattern ===");
        System.out.println("Начальная строка: " + builder);
        System.out.println();
        System.out.println("Доступные команды:");
        System.out.println("append текст        - добавить текст");
        System.out.println("appendChar символ   - добавить символ");
        System.out.println("delete начало конец - удалить часть строки");
        System.out.println("undo                - отменить последнее изменение");
        System.out.println("show                - показать строку");
        System.out.println("length              - показать длину");
        System.out.println("exit                - выход");
        System.out.println();

        while (true) {
            System.out.print("> ");

            String input = scanner.nextLine();

            if (input.isBlank()) {
                continue;
            }

            input = input.stripLeading();

            int separator = -1;

            for (int i = 0; i < input.length(); i++) {
                if (Character.isWhitespace(input.charAt(i))) {
                    separator = i;
                    break;
                }
            }

            String command;
            String argument;

            if (separator == -1) {
                command = input;
                argument = "";
            } else {
                command = input.substring(0, separator);
                argument = input.substring(separator).stripLeading();
            }

            try {
                switch (command) {

                    case "append":
                        builder.append(argument);
                        System.out.println("Текст добавлен.");
                        break;

                    case "appendChar":
                        if (argument.length() != 1) {
                            System.out.println("Введите ровно один символ.");
                            break;
                        }

                        builder.append(argument.charAt(0));
                        System.out.println("Символ добавлен.");
                        break;

                    case "delete":
                        String[] numbers = argument.split("\\s+");

                        if (numbers.length != 2) {
                            System.out.println("Формат: delete начало конец");
                            break;
                        }

                        int start = Integer.parseInt(numbers[0]);
                        int end = Integer.parseInt(numbers[1]);

                        builder.delete(start, end);
                        System.out.println("Часть строки удалена.");
                        break;

                    case "undo":
                        if (builder.undo()) {
                            System.out.println("Последнее изменение отменено.");
                        } else {
                            System.out.println("Нет изменений для отмены.");
                        }
                        break;

                    case "show":
                        System.out.println("Текущая строка: \"" + builder + "\"");
                        break;

                    case "length":
                        System.out.println("Длина строки: " + builder.length());
                        break;

                    case "exit":
                        System.out.println("Программа завершена.");
                        return;

                    default:
                        System.out.println("Неизвестная команда.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите корректные числа.");

            } catch (IndexOutOfBoundsException e) {
                System.out.println("Ошибка: некорректные индексы.");
            }
        }
    }
}



class SnapShotPattern {

    private char[] value;
    private int count;

    private final Deque<Snapshot> history = new ArrayDeque<>();

    private static class Snapshot {

        private final char[] value;
        private final int count;

        private Snapshot(char[] value, int count) {
            this.value = value;
            this.count = count;
        }
    }

    public SnapShotPattern(String initial) {
        value = new char[Math.max(16, initial.length())];

        for (int i = 0; i < initial.length(); i++) {
            value[i] = initial.charAt(i);
        }

        count = initial.length();
    }

    private void saveSnapshot() {
        history.push(new Snapshot(value.clone(), count));
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity > value.length) {
            int newCapacity = Math.max(
                    value.length * 2 + 2,
                    minCapacity
            );

            char[] newValue = new char[newCapacity];

            System.arraycopy(
                    value, 0,
                    newValue, 0,
                    count
            );

            value = newValue;
        }
    }

    public SnapShotPattern append(String str) {
        if (str == null) {
            str = "null";
        }

        if (str.isEmpty()) {
            return this;
        }

        saveSnapshot();

        ensureCapacity(count + str.length());

        for (int i = 0; i < str.length(); i++) {
            value[count++] = str.charAt(i);
        }

        return this;
    }

    public SnapShotPattern append(char ch) {
        saveSnapshot();

        ensureCapacity(count + 1);

        value[count++] = ch;

        return this;
    }

    public SnapShotPattern delete(int start, int end) {
        if (start < 0 || end > count || start > end) {
            throw new IndexOutOfBoundsException();
        }

        if (start == end) {
            return this;
        }

        saveSnapshot();

        System.arraycopy(
                value, end,
                value, start,
                count - end
        );

        count -= end - start;

        return this;
    }

    public boolean undo() {
        if (history.isEmpty()) {
            return false;
        }

        Snapshot snapshot = history.pop();

        value = snapshot.value.clone();
        count = snapshot.count;

        return true;
    }

    public int length() {
        return count;
    }

    @Override
    public String toString() {
        return new String(value, 0, count);
    }
}
