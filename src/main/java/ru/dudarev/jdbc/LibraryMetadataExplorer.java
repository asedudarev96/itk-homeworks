package ru.dudarev.jdbc;

import ru.dudarev.jdbc.config.DatabaseConnection;
import ru.dudarev.jdbc.model.TableRelationshipGraph;
import ru.dudarev.jdbc.model.ValidationIssue;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LibraryMetadataExplorer {

    private static final String SCHEMA = "public";


    public String generateDatabaseReport() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return buildHtmlReport(connection);
        }
    }

    public void generateHtmlReport(Path outputPath)
            throws SQLException, IOException {

        if (outputPath == null) {
            throw new IllegalArgumentException("Путь к HTML-отчёту не должен быть null");
        }

        String html = generateDatabaseReport();

        Path absolutePath = outputPath.toAbsolutePath();
        Files.createDirectories(absolutePath.getParent());

        Files.writeString(absolutePath, html, StandardCharsets.UTF_8);
    }

    private String buildHtmlReport(Connection connection) throws SQLException {

        DatabaseMetaData metadata = connection.getMetaData();
        StringBuilder html = new StringBuilder();

        html.append("""
                <!DOCTYPE html>
                <html lang="ru">
                <head>
                    <meta charset="UTF-8">
                    <title>Database Structure Report</title>
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            margin: 30px;
                            background: #f5f5f5;
                        }
                        h1, h2 { color: #263238; }
                        table {
                            border-collapse: collapse;
                            width: 100%;
                            margin-bottom: 30px;
                            background: white;
                        }
                        th, td {
                            border: 1px solid #ccc;
                            padding: 8px;
                            text-align: left;
                        }
                        th { background: #37474f; color: white; }
                        tr:nth-child(even) { background: #eeeeee; }
                        code { color: #1565c0; }
                    </style>
                </head>
                <body>
                <h1>Отчёт о структуре базы данных</h1>
                """);

        html.append("<p>База данных: ").append(escapeHtml(connection.getCatalog())).append("</p>");

        html.append("<p>СУБД: ").append(escapeHtml(metadata.getDatabaseProductName())).append(" ")
                .append(escapeHtml(metadata.getDatabaseProductVersion())).append("</p>");

        for (String tableName : getTableNames(metadata)) {
            html.append("<h2>Таблица: ").append(escapeHtml(tableName)).append("</h2>");

            html.append("""
                    <table>
                    <tr>
                        <th>Столбец</th>
                        <th>Тип данных</th>
                        <th>Размер</th>
                        <th>Nullable</th>
                        <th>Default</th>
                    </tr>
                    """);

            try (ResultSet columns = metadata.getColumns(connection.getCatalog(), SCHEMA, tableName, null)) {
                while (columns.next()) {
                    html.append("<tr>")
                            .append("<td>")
                            .append(escapeHtml(
                                    columns.getString("COLUMN_NAME")
                            ))
                            .append("</td>")
                            .append("<td>")
                            .append(escapeHtml(
                                    columns.getString("TYPE_NAME")
                            ))
                            .append("</td>")
                            .append("<td>")
                            .append(columns.getInt("COLUMN_SIZE"))
                            .append("</td>")
                            .append("<td>")
                            .append(escapeHtml(
                                    columns.getString("IS_NULLABLE")
                            ))
                            .append("</td>")
                            .append("<td>")
                            .append(escapeHtml(
                                    columns.getString("COLUMN_DEF")
                            ))
                            .append("</td>")
                            .append("</tr>");
                }
            }

            html.append("</table>");
            html.append("<h3>Внешние ключи</h3><ul>");

            try (ResultSet foreignKeys = metadata.getImportedKeys(connection.getCatalog(), SCHEMA, tableName)) {
                while (foreignKeys.next()) {
                    html.append("<li>")
                            .append(escapeHtml(foreignKeys.getString("FKCOLUMN_NAME")))
                            .append(" → ")
                            .append(escapeHtml(foreignKeys.getString("PKTABLE_NAME")))
                            .append(".")
                            .append(escapeHtml(foreignKeys.getString("PKCOLUMN_NAME")))
                            .append("</li>");
                }
            }

            html.append("</ul>");
        }

        html.append("</body></html>");

        return html.toString();
    }


    public List<String> getTableNames() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return getTableNames(connection.getMetaData());
        }
    }

    private List<String> getTableNames(DatabaseMetaData metadata) throws SQLException {

        List<String> tables = new ArrayList<>();

        try (ResultSet resultSet = metadata.getTables(null, SCHEMA, "%", new String[]{"TABLE"})) {
            while (resultSet.next()) {
                tables.add(resultSet.getString("TABLE_NAME"));
            }
        }

        return tables;
    }

    public List<String> inspectResultSet(String sql) throws SQLException {

        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("SQL-запрос не должен быть пустым");
        }

        List<String> result = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            ResultSetMetaData metadata = resultSet.getMetaData();

            for (int i = 1; i <= metadata.getColumnCount(); i++) {
                result.add(
                        "Столбец: " + metadata.getColumnName(i)
                                + ", тип: " + metadata.getColumnTypeName(i)
                                + ", размер: " + metadata.getColumnDisplaySize(i)
                                + ", nullable: " + metadata.isNullable(i)
                );
            }
        }

        return result;
    }

    public long exportTableToCsv(String tableName, Path outputPath) throws SQLException, IOException {

        validateTableName(tableName);

        if (outputPath == null) {
            throw new IllegalArgumentException("Путь к CSV-файлу не должен быть null");
        }

        long exported = 0;

        String sql = "SELECT * FROM "
                + quoteIdentifier(SCHEMA)
                + "."
                + quoteIdentifier(tableName);

        Path absolutePath = outputPath.toAbsolutePath();
        Files.createDirectories(absolutePath.getParent());

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement(ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);
             BufferedWriter writer = Files.newBufferedWriter(absolutePath, StandardCharsets.UTF_8)) {

            if (!tableExists(connection.getMetaData(), tableName)) {
                throw new IllegalArgumentException("Таблица не найдена: " + tableName);
            }

            statement.setFetchSize(500);

            try (ResultSet resultSet = statement.executeQuery(sql)) {
                ResultSetMetaData metadata = resultSet.getMetaData();
                int columnCount = metadata.getColumnCount();

                for (int i = 1; i <= columnCount; i++) {
                    if (i > 1) {
                        writer.write(",");
                    }

                    writer.write(escapeCsv(
                            metadata.getColumnLabel(i)
                    ));
                }

                writer.newLine();

                while (resultSet.next()) {
                    for (int i = 1; i <= columnCount; i++) {
                        if (i > 1) {
                            writer.write(",");
                        }

                        writer.write(escapeCsv(
                                resultSet.getString(i)
                        ));
                    }

                    writer.newLine();
                    exported++;
                }
            }
        }

        return exported;
    }


    public boolean validateTableColumns(String tableName, List<String> requiredColumns) throws SQLException {

        validateTableName(tableName);

        if (requiredColumns == null) {
            throw new IllegalArgumentException("Список обязательных столбцов не должен быть null");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();

            List<String> actualColumns = new ArrayList<>();

            try (ResultSet columns = metadata.getColumns(connection.getCatalog(), SCHEMA, tableName, null)) {
                while (columns.next()) {
                    actualColumns.add(columns.getString("COLUMN_NAME").toLowerCase(Locale.ROOT));
                }
            }

            return actualColumns.containsAll(
                    requiredColumns.stream().map(name -> name.toLowerCase(Locale.ROOT)).toList());
        }
    }


    public List<ValidationIssue> validateTableData(String tableName) throws SQLException {

        validateTableName(tableName);

        List<ValidationIssue> issues = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();

            if (!tableExists(metadata, tableName)) {
                throw new IllegalArgumentException("Таблица не найдена: " + tableName);
            }

            validateNotNullColumns(
                    connection,
                    metadata,
                    tableName,
                    issues
            );

            validateStringLengths(
                    connection,
                    metadata,
                    tableName,
                    issues
            );

            validateCheckConstraints(
                    connection,
                    tableName,
                    issues
            );

            validateForeignKeys(
                    connection,
                    metadata,
                    tableName,
                    issues
            );
        }

        return issues;
    }

    private void validateNotNullColumns(
            Connection connection,
            DatabaseMetaData metadata,
            String tableName,
            List<ValidationIssue> issues
    ) throws SQLException {

        try (ResultSet columns = metadata.getColumns(connection.getCatalog(), SCHEMA, tableName, null)) {
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME");
                String nullable = columns.getString("IS_NULLABLE");

                if ("NO".equalsIgnoreCase(nullable)) {
                    String sql = "SELECT COUNT(*) FROM "
                            + qualifiedTable(tableName)
                            + " WHERE "
                            + quoteIdentifier(columnName)
                            + " IS NULL";

                    long invalidRows = countRows(connection, sql);

                    if (invalidRows > 0) {
                        issues.add(new ValidationIssue(
                                tableName,
                                columnName,
                                "NOT_NULL",
                                "Обнаружено NULL-значений: " + invalidRows
                        ));
                    }
                }
            }
        }
    }
    private void validateStringLengths(
            Connection connection,
            DatabaseMetaData metadata,
            String tableName,
            List<ValidationIssue> issues
    ) throws SQLException {

        try (ResultSet columns = metadata.getColumns(connection.getCatalog(), SCHEMA, tableName, null)) {
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME");
                int dataType = columns.getInt("DATA_TYPE");
                int columnSize = columns.getInt("COLUMN_SIZE");

                if (dataType != Types.VARCHAR && dataType != Types.CHAR && dataType != Types.NVARCHAR
                        && dataType != Types.NCHAR) {
                    continue;
                }

                if (columnSize <= 0) {
                    continue;
                }

                String sql = "SELECT COUNT(*) FROM "
                        + qualifiedTable(tableName)
                        + " WHERE "
                        + quoteIdentifier(columnName)
                        + " IS NOT NULL AND char_length("
                        + quoteIdentifier(columnName)
                        + ") > ?";

                long invalidRows;

                try (PreparedStatement statement = connection.prepareStatement(sql)) {

                    statement.setInt(1, columnSize);

                    try (ResultSet resultSet = statement.executeQuery()) {
                        resultSet.next();
                        invalidRows = resultSet.getLong(1);
                    }
                }

                if (invalidRows > 0) {
                    issues.add(new ValidationIssue(tableName, columnName, "MAX_LENGTH",
                            "Превышена максимальная длина " + columnSize + ". Нарушений: " + invalidRows));
                }
            }
        }
    }

    private void validateCheckConstraints(Connection connection, String tableName, List<ValidationIssue> issues)
            throws SQLException {

        String constraintsSql = """
                SELECT
                    conname,
                    pg_get_expr(conbin, conrelid) AS expression
                FROM pg_constraint
                WHERE conrelid = ?::regclass
                  AND contype = 'c'
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(constraintsSql)) {

            statement.setString(
                    1,
                    SCHEMA + "." + tableName
            );

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String constraintName = resultSet.getString("conname");

                    String expression = resultSet.getString("expression");

                    if (expression == null || expression.isBlank()) {
                        continue;
                    }

                    String sql = "SELECT COUNT(*) FROM "
                            + qualifiedTable(tableName)
                            + " WHERE ("
                            + expression
                            + ") IS FALSE";

                    long invalidRows = countRows(connection, sql);

                    if (invalidRows > 0) {
                        issues.add(new ValidationIssue(
                                tableName,
                                constraintName,
                                "CHECK",
                                "Нарушение CHECK-ограничения. "
                                        + "Нарушений: " + invalidRows
                                        + ". Условие: " + expression
                        ));
                    }
                }
            }
        }
    }

    private void validateForeignKeys(
            Connection connection,
            DatabaseMetaData metadata,
            String tableName,
            List<ValidationIssue> issues
    ) throws SQLException {

        Map<String, List<ForeignKeyColumn>> foreignKeys = new LinkedHashMap<>();

        try (ResultSet resultSet = metadata.getImportedKeys(connection.getCatalog(), SCHEMA, tableName)) {
            while (resultSet.next()) {
                String constraintName = resultSet.getString("FK_NAME");
                String primaryTable = resultSet.getString("PKTABLE_NAME");
                String foreignColumn = resultSet.getString("FKCOLUMN_NAME");
                String primaryColumn = resultSet.getString("PKCOLUMN_NAME");
                int keySequence = resultSet.getInt("KEY_SEQ");

                String key = constraintName != null ? constraintName : primaryTable + "_" + foreignColumn;

                foreignKeys.computeIfAbsent(key, ignored -> new ArrayList<>()).add(new ForeignKeyColumn(
                        foreignColumn,
                        primaryTable,
                        primaryColumn,
                        keySequence
                ));
            }
        }

        for (Map.Entry<String, List<ForeignKeyColumn>> entry : foreignKeys.entrySet()) {

            List<ForeignKeyColumn> columns = entry.getValue();

            columns.sort(Comparator.comparingInt(ForeignKeyColumn::keySequence));

            ForeignKeyColumn first = columns.get(0);
            String primaryTable = first.primaryTable();

            StringBuilder conditions = new StringBuilder();
            StringBuilder notNullConditions = new StringBuilder();

            for (int i = 0; i < columns.size(); i++) {
                ForeignKeyColumn column = columns.get(i);

                if (i > 0) {
                    conditions.append(" AND ");
                    notNullConditions.append(" AND ");
                }

                conditions.append("target.")
                        .append(quoteIdentifier(column.primaryColumn()))
                        .append(" = source.")
                        .append(quoteIdentifier(column.foreignColumn()));

                notNullConditions.append("source.")
                        .append(quoteIdentifier(column.foreignColumn()))
                        .append(" IS NOT NULL");
            }

            String sql = "SELECT COUNT(*) FROM "
                    + qualifiedTable(tableName)
                    + " source WHERE "
                    + notNullConditions
                    + " AND NOT EXISTS (SELECT 1 FROM "
                    + qualifiedTable(primaryTable)
                    + " target WHERE "
                    + conditions
                    + ")";

            long invalidRows = countRows(connection, sql);

            if (invalidRows > 0) {
                issues.add(new ValidationIssue(
                        tableName,
                        entry.getKey(),
                        "FOREIGN_KEY",
                        "Нарушение внешнего ключа на таблицу "
                                + primaryTable
                                + ". Несвязанных записей: "
                                + invalidRows
                ));
            }
        }
    }

    private record ForeignKeyColumn(
            String foreignColumn,
            String primaryTable,
            String primaryColumn,
            int keySequence
    ) {
    }


    public TableRelationshipGraph getTableRelationships() throws SQLException {

        List<String> tables;
        List<TableRelationshipGraph.Relationship> relationships = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();

            tables = getTableNames(metadata);

            for (String table : tables) {
                try (ResultSet foreignKeys = metadata.getImportedKeys(connection.getCatalog(), SCHEMA, table)) {
                    while (foreignKeys.next()) {
                        relationships.add(
                                new TableRelationshipGraph.Relationship(
                                        foreignKeys.getString("FKTABLE_NAME"),
                                        foreignKeys.getString("FKCOLUMN_NAME"),
                                        foreignKeys.getString("PKTABLE_NAME"),
                                        foreignKeys.getString("PKCOLUMN_NAME"),
                                        foreignKeys.getString("FK_NAME")
                                )
                        );
                    }
                }
            }
        }

        return new TableRelationshipGraph(
                tables,
                relationships
        );
    }

    public List<String> getRelationships() throws SQLException {
        TableRelationshipGraph graph = getTableRelationships();

        return graph.relationships()
                .stream()
                .map(relationship ->
                        relationship.sourceTable()
                                + "."
                                + relationship.sourceColumn()
                                + " -> "
                                + relationship.targetTable()
                                + "."
                                + relationship.targetColumn()
                )
                .toList();
    }


    private long countRows(Connection connection, String sql) throws SQLException {

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            resultSet.next();
            return resultSet.getLong(1);
        }
    }

    private boolean tableExists(DatabaseMetaData metadata, String tableName) throws SQLException {

        try (ResultSet resultSet = metadata.getTables(null, SCHEMA, tableName, new String[]{"TABLE"})) {
            return resultSet.next();
        }
    }

    private String qualifiedTable(String tableName) {
        return quoteIdentifier(SCHEMA) + "." + quoteIdentifier(tableName);
    }

    private String quoteIdentifier(String identifier) {
        return "\"" + identifier.replace("\"", "\"\"") + "\"";
    }

    private void validateTableName(String tableName) {
        if (tableName == null || !tableName.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            throw new IllegalArgumentException("Недопустимое имя таблицы: " + tableName);
        }
    }


    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
