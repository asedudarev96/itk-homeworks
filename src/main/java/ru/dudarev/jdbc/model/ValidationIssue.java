package ru.dudarev.jdbc.model;

public record ValidationIssue(String tableName, String columnName, String issueType, String description) {

}
