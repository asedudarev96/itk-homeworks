package ru.dudarev.jdbc.demo;

import ru.dudarev.jdbc.LibraryMetadataExplorer;
import ru.dudarev.jdbc.config.DatabaseConnection;
import ru.dudarev.jdbc.model.TableRelationshipGraph;
import ru.dudarev.jdbc.model.ValidationIssue;

import java.nio.file.Path;
import java.util.List;

public class LibraryMetadataExplorerDemo {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   LIBRARY METADATA EXPLORER");
        System.out.println("========================================");

        try {
            LibraryMetadataExplorer explorer = new LibraryMetadataExplorer();

            System.out.println("\n1. ТАБЛИЦЫ БАЗЫ ДАННЫХ");
            List<String> tables = explorer.getTableNames();
            tables.forEach(System.out::println);

            System.out.println("\n2. СТРУКТУРА ТАБЛИЦЫ BOOKS");
            explorer.inspectResultSet("SELECT * FROM books LIMIT 1");

            System.out.println("\n3. HTML-ОТЧЁТ");
            Path htmlReport = Path.of("data", "database_report.html");
            explorer.generateHtmlReport(htmlReport);
            System.out.println("HTML-отчёт создан: " + htmlReport.toAbsolutePath());

            System.out.println("\n4. ЭКСПОРТ READERS В CSV");
            Path csvExport = Path.of("data", "readers_metadata_export.csv");
            explorer.exportTableToCsv("readers", csvExport);
            System.out.println("CSV создан: " + csvExport.toAbsolutePath());

            System.out.println("\n5. ПРОВЕРКА КОЛОНОК");
            boolean columnsValid = explorer.validateTableColumns("books",
                    List.of("id", "isbn", "title", "author", "genre"));
            System.out.println("Структура books корректна: " + columnsValid);

            System.out.println("\n6. ПРОВЕРКА ДАННЫХ");
            for (String table : tables) {
                List<ValidationIssue> issues = explorer.validateTableData(table);

                System.out.println("\nТаблица: " + table);

                if (issues.isEmpty()) {
                    System.out.println("Нарушений не обнаружено.");
                } else {
                    issues.forEach(issue ->
                            System.out.printf(
                                    "[%s] %s.%s: %s%n",
                                    issue.issueType(),
                                    issue.tableName(),
                                    issue.columnName(),
                                    issue.description()
                            )
                    );
                }
            }
            System.out.println("\n7. ГРАФ СВЯЗЕЙ");
            TableRelationshipGraph graph = explorer.getTableRelationships();

            System.out.println("Таблицы: " + graph.tables().size());
            graph.tables().forEach(table -> System.out.println("  Таблица: " + table));

            System.out.println("Связи: " + graph.relationships().size());
            graph.relationships().forEach(relationship ->
                    System.out.printf(
                            "  %s.%s -> %s.%s (constraint: %s)%n",
                            relationship.sourceTable(),
                            relationship.sourceColumn(),
                            relationship.targetTable(),
                            relationship.targetColumn(),
                            relationship.constraintName()
                    )
            );

            System.out.println("\n8. СОВМЕСТИМОСТЬ СО СТАРЫМ API");
            explorer.getRelationships().forEach(System.out::println);

            System.out.println("\n========================================");
            System.out.println("   ПРОВЕРКА ЗАВЕРШЕНА");
            System.out.println("========================================");

        } catch (Exception e) {
            System.err.println("Ошибка демонстрации: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.close();
        }
    }
}
