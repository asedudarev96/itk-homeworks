package ru.dudarev.strings;

public class ExpressionParser {

    public static double calculate(String expression) {

        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("Выражение не может быть пустым");
        }

        String[] parts = expression.trim().split("\\s+");

        if (parts.length != 3) {
            throw new IllegalArgumentException("Выражение должно содержать два операнда и один оператор");
        }

        int firstNumber;
        int secondNumber;

        try {
            firstNumber = Integer.parseInt(parts[0]);
            secondNumber = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Операнды должны быть целыми числами");
        }

        switch (parts[1]) {
            case "+":
                return firstNumber + secondNumber;

            case "-":
                return firstNumber - secondNumber;

            case "*":
                return firstNumber * secondNumber;

            case "/":
                if (secondNumber == 0) {
                    throw new ArithmeticException("Деление на ноль");
                }
                return (double) firstNumber / secondNumber;

            default:
                throw new IllegalArgumentException("Недопустимый оператор: " + parts[1]);
        }
    }

    public static void main(String[] args) {

        String[] expressions = {
                "15 + 27",
                "10 * 5",
                "100 / 20",
                "15 - 7",
                "15 +",
                "a + 2",
                "10 ** 2"
        };

        for (String expression : expressions) {
            try {
                double result = calculate(expression);
                System.out.println(expression + " = " + result);

            } catch (IllegalArgumentException | ArithmeticException e) {
                System.out.println(expression + " -> Ошибка: " + e.getMessage());
            }
        }
    }
}
