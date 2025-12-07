package org.example;

import org.example.operations.LogicalExpression;
import org.example.utils.AdvancedSimplifier;
import org.example.utils.AggressiveSimplifier;
import org.example.utils.ExpressionParser;
import org.example.utils.ExpressionSimplifier;

import java.util.*;

public class LogicSimplifierApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Упроститель логических выражений ===");
        System.out.println("Команды:");
        System.out.println("  'демо' - показать демонстрационные примеры");
        System.out.println("  'выход' или 'exit' - завершить программу");
        System.out.println("\nПоддерживаемые операторы:");
        System.out.println("  ¬ или ! или NOT  - отрицание");
        System.out.println("  ∧ или & или AND  - конъюнкция (И)");
        System.out.println("  ∨ или | или OR   - дизъюнкция (ИЛИ)");
        System.out.println("\nПримеры выражений:");
        System.out.println("  (A ∧ ¬A) ∨ B");
        System.out.println("  ¬(A ∧ B)");
        System.out.println("  (A ∨ B) ∧ (A ∨ ¬B)");
        System.out.println("========================================");

        while (true) {
            System.out.println("\nВведите логическое выражение или команду:");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("выход") || input.equalsIgnoreCase("exit")) {
                break;
            } else if (input.equalsIgnoreCase("демо") || input.equalsIgnoreCase("demo")) {
                runDemoExamples();
                continue;
            } else if (input.isEmpty()) {
                continue;
            }

            processExpression(input);
        }

        scanner.close();
        System.out.println("Программа завершена.");
    }

    private static void processExpression(String input) {
        try {
            // Нормализуем выражение
            String normalized = ExpressionParser.normalizeExpression(input);
            System.out.println("Нормализованное выражение: " + normalized);

            // Парсим выражение
            LogicalExpression expression = ExpressionParser.parse(normalized);
            System.out.println("Парсинг успешен!");

            // Упрощаем выражение
            LogicalExpression simplified = expression.simplify();
            System.out.println("Базовое упрощение: " + simplified);

            // Агрессивное упрощение
            LogicalExpression aggressive = AggressiveSimplifier.aggressiveSimplify(expression);
            System.out.println("Агрессивное упрощение: " + aggressive);

            // Сравниваем
            if (!simplified.toString().equals(aggressive.toString())) {
                System.out.println("✓ Агрессивное упрощение дало лучший результат!");
            }

            // Применяем законы де Моргана
            LogicalExpression withDeMorgan = ExpressionSimplifier.simplifyWithDeMorgan(expression);
            LogicalExpression withDeMorganDeep = AdvancedSimplifier.deepSimplify(withDeMorgan);
            System.out.println("С законами де Моргана: " + withDeMorganDeep);

            // Создаем таблицу истинности
            System.out.println("\nТаблица истинности исходного выражения:");
            printTruthTable(expression);

            System.out.println("\nТаблица истинности упрощенного выражения:");
            printTruthTable(simplified);

            // Проверяем эквивалентность
            boolean equivalent = ExpressionSimplifier.areEquivalent(expression, simplified);
            System.out.println("\nВыражения эквивалентны? " + (equivalent ? "ДА" : "НЕТ"));

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
            System.out.println("Пожалуйста, проверьте правильность выражения!");
            System.out.println("Используйте переменные A-Z, операторы ∧∨¬ и скобки.");
        }
    }

    private static void runDemoExamples() {
        System.out.println("\n=== Демонстрационные примеры ===");

        // Тестовые выражения
        String[] testExpressions = {
                "(A ∧ ¬A) ∧ B",           // должно упроститься до 0
                "(A ∨ ¬A) ∧ B",           // должно упроститься до B
                "¬(A ∧ B)",               // должно стать ¬A ∨ ¬B
                "(A ∧ 1) ∨ (B ∧ 0)",      // должно стать A
                "A ∨ ¬A",                 // должно стать 1
                "¬(¬A)",                  // должно стать A
                "(A ∧ B) ∨ (A ∧ ¬B)",     // должно стать A
                "(A ∨ B) ∧ (A ∨ ¬B)",     // должно стать A
                "¬A ∧ ¬B",                // должно остаться ¬A ∧ ¬B
                "A ∧ (B ∨ ¬B)"            // должно стать A
        };

        String[] descriptions = {
                "Закон противоречия: A ∧ ¬A = 0",
                "Закон исключенного третьего: (A ∨ ¬A) ∧ B = B",
                "Закон де Моргана: ¬(A ∧ B) = ¬A ∨ ¬B",
                "Операции с константами: (A ∧ 1) ∨ (B ∧ 0) = A",
                "Закон исключенного третьего: A ∨ ¬A = 1",
                "Закон двойного отрицания: ¬(¬A) = A",
                "Дистрибутивность: (A ∧ B) ∨ (A ∧ ¬B) = A",
                "Дистрибутивность: (A ∨ B) ∧ (A ∨ ¬B) = A",
                "Выражение уже в простейшей форме",
                "Поглощение: A ∧ (B ∨ ¬B) = A"
        };

        for (int i = 0; i < testExpressions.length; i++) {
            System.out.println("\n" + (i + 1) + ". " + descriptions[i]);
            System.out.println("Исходное: " + testExpressions[i]);

            try {
                LogicalExpression expr = ExpressionParser.parse(testExpressions[i]);
                LogicalExpression simplified = expr.simplify();
                System.out.println("Упрощенное: " + simplified);

                // Проверяем эквивалентность
                boolean equivalent = ExpressionSimplifier.areEquivalent(expr, simplified);
                System.out.println("Эквивалентность: " + (equivalent ? "✓" : "✗"));

            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }

        // Демонстрация работы с разными форматами ввода
        System.out.println("\n=== Демонстрация различных форматов ввода ===");
        String[] differentFormats = {
                "A && !A",          // Программистский стиль
                "A and NOT A",      // Английские слова
                "A ∧ ¬A",           // Математический стиль
                "(A|B)&(!A|C)"      // Смешанный стиль
        };

        for (String format : differentFormats) {
            System.out.println("\nИсходный ввод: " + format);
            String normalized = ExpressionParser.normalizeExpression(format);
            System.out.println("Нормализовано: " + normalized);

            try {
                LogicalExpression expr = ExpressionParser.parse(normalized);
                System.out.println("Упрощенное: " + expr.simplify());
            } catch (Exception e) {
                System.out.println("Ошибка парсинга: " + e.getMessage());
            }
        }

        System.out.println("\n=== Конец демонстрации ===");
    }

    private static void printTruthTable(LogicalExpression expression) {
        Set<Character> variables = expression.getVariables();
        if (variables.isEmpty()) {
            System.out.println("  Выражение не содержит переменных.");
            return;
        }

        // Заголовок таблицы
        for (char var : variables) {
            System.out.print(var + "\t");
        }
        System.out.println("Результат");
        System.out.println("-".repeat(variables.size() * 8 + 10));

        // Генерируем все комбинации
        List<Character> varList = new ArrayList<>(variables);
        Map<Character, Boolean> assignment = new HashMap<>();
        generateTruthTable(expression, varList, 0, assignment);
    }

    private static void generateTruthTable(LogicalExpression expression,
                                           List<Character> vars,
                                           int index,
                                           Map<Character, Boolean> assignment) {
        if (index == vars.size()) {
            // Выводим строку таблицы
            for (char var : vars) {
                System.out.print((assignment.get(var) ? "1" : "0") + "\t");
            }
            boolean result = expression.evaluate(assignment);
            System.out.println(result ? "1" : "0");
            return;
        }

        char var = vars.get(index);

        // Для false
        assignment.put(var, false);
        generateTruthTable(expression, vars, index + 1, assignment);

        // Для true
        assignment.put(var, true);
        generateTruthTable(expression, vars, index + 1, assignment);

        assignment.remove(var);
    }
}