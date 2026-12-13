package ru.dudarev.jdbc.model;

import java.util.List;

public record TableRelationshipGraph(List<String> tables, List<Relationship> relationships) {

    public TableRelationshipGraph {
        tables = List.copyOf(tables);
        relationships = List.copyOf(relationships);
    }

    public record Relationship(String sourceTable, String sourceColumn, String targetTable,
                               String targetColumn, String constraintName) {

    }
}
