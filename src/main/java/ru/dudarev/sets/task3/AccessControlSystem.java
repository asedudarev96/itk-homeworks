package ru.dudarev.sets.task3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class AccessControlSystem {

    enum Role {
        ADMIN,
        EDITOR,
        VIEWER,
        GUEST,
        MODERATOR
    }

    static class User {

        private final String username;
        private final Set<Role> roles = new HashSet<>();

        public User(String username) {
            if (username == null || username.isBlank()) {
                throw new IllegalArgumentException(
                        "Username не должен быть пустым"
                );
            }

            this.username = username.trim();
        }

        public String getUsername() {
            return username;
        }

        public boolean addRole(Role role) {
            if (role == null) {
                return false;
            }

            return roles.add(role);
        }

        public boolean removeRole(Role role) {
            if (role == null) {
                return false;
            }

            return roles.remove(role);
        }

        public boolean hasRole(Role role) {
            if (role == null) {
                return false;
            }

            return roles.contains(role);
        }

        public Set<Role> getRoles() {
            return Collections.unmodifiableSet(roles);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }

            if (!(obj instanceof User)) {
                return false;
            }

            User other = (User) obj;

            return username.equals(other.username);
        }

        @Override
        public int hashCode() {
            return username.hashCode();
        }

        @Override
        public String toString() {
            return "Пользователь: " + username + ", роли: " + roles;
        }
    }

    static class Resource {

        private final String name;
        private final EnumSet<Role> allowedRoles;

        public Resource(String name, Role... roles) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException(
                        "Название ресурса не должно быть пустым"
                );
            }

            if (roles == null) {
                throw new IllegalArgumentException("Список ролей не должен быть null");
            }

            this.name = name.trim();
            this.allowedRoles = EnumSet.noneOf(Role.class);

            for (Role role : roles) {
                if (role == null) {
                    throw new IllegalArgumentException("Роль не должна быть null");
                }

                this.allowedRoles.add(role);
            }
        }

        public String getName() {
            return name;
        }

        public Set<Role> getAllowedRoles() {
            return Collections.unmodifiableSet(allowedRoles);
        }

        public boolean canAccess(User user) {
            if (user == null) {
                return false;
            }

            for (Role role : user.getRoles()) {
                if (allowedRoles.contains(role)) {
                    return true;
                }
            }

            return false;
        }

        @Override
        public String toString() {
            return "Ресурс: " + name + ", разрешенные роли: " + allowedRoles;
        }
    }

    static class AuditLog {

        private final LinkedHashSet<String> recentActions;
        private final int maxSize;

        public AuditLog(int maxSize) {
            if (maxSize <= 0) {
                throw new IllegalArgumentException("Размер журнала должен быть больше нуля");
            }

            this.maxSize = maxSize;
            this.recentActions = new LinkedHashSet<>();
        }

        public boolean logAction(String action) {
            if (action == null || action.isBlank()) {
                return false;
            }

            String normalizedAction = action.trim();

            recentActions.remove(normalizedAction);

            recentActions.add(normalizedAction);

            while (recentActions.size() > maxSize) {
                Iterator<String> iterator = recentActions.iterator();

                if (iterator.hasNext()) {
                    iterator.next();
                    iterator.remove();
                }
            }

            return true;
        }

        public List<String> getRecentActions() {
            return new ArrayList<>(recentActions);
        }

        public int getMaxSize() {
            return maxSize;
        }

        public boolean isEmpty() {
            return recentActions.isEmpty();
        }

        public void clear() {
            recentActions.clear();
        }

        @Override
        public String toString() {
            return recentActions.toString();
        }
    }

    static class SystemReport {

        private final TreeSet<User> usersByActivity;
        private final Set<String> allPermissions;

        public SystemReport() {
            this.usersByActivity = new TreeSet<>(Comparator.comparing(User::getUsername));
            this.allPermissions = new HashSet<>();
        }

        public boolean addUser(User user) {
            if (user == null) {
                return false;
            }

            return usersByActivity.add(user);
        }

        public boolean addPermission(String permission) {
            if (permission == null || permission.isBlank()) {
                return false;
            }

            return allPermissions.add(permission.trim());
        }

        public List<User> getUsersAlphabetically() {
            return new ArrayList<>(usersByActivity);
        }

        public List<User> getUsersByRole(Role role) {
            List<User> result = new ArrayList<>();

            if (role == null) {
                return result;
            }

            for (User user : usersByActivity) {
                if (user.hasRole(role)) {
                    result.add(user);
                }
            }

            return result;
        }

        public Map<Role, Integer> getRoleStatistics() {
            Map<Role, Integer> statistics = new EnumMap<>(Role.class);

            for (Role role : Role.values()) {
                statistics.put(role, 0);
            }

            for (User user : usersByActivity) {
                for (Role role : user.getRoles()) {
                    statistics.put(role, statistics.get(role) + 1);
                }
            }

            return statistics;
        }

        public Set<String> getAllPermissions() {
            return Collections.unmodifiableSet(allPermissions);
        }

        public int getUserCount() {
            return usersByActivity.size();
        }

        public int getPermissionCount() {
            return allPermissions.size();
        }

        public void printReport() {
            System.out.println("Пользователи в алфавитном порядке:");

            for (User user : usersByActivity) {
                System.out.println(user);
            }

            System.out.println("\nСтатистика ролей:");

            for (Map.Entry<Role, Integer> entry : getRoleStatistics().entrySet()) {

                System.out.println(entry.getKey() + ": " + entry.getValue());
            }

            System.out.println("\nВсе разрешения:");

            for (String permission : allPermissions) {
                System.out.println(permission);
            }
        }
    }

    private static void demonstrateHashSet() {

        System.out.println("\n=== Демонстрация HashSet ===");

        Set<String> permissions = new HashSet<>();

        permissions.add("READ");
        permissions.add("WRITE");
        permissions.add("DELETE");
        permissions.add("READ");

        System.out.println("Разрешения: " + permissions);
        System.out.println("Количество: " + permissions.size());

        System.out.println("Содержит READ: " + permissions.contains("READ"));

        permissions.remove("DELETE");

        System.out.println("После удаления DELETE: " + permissions);
    }

    private static void demonstrateEnumSet() {

        System.out.println("\n=== Демонстрация EnumSet ===");

        EnumSet<Role> roles = EnumSet.of(
                Role.ADMIN,
                Role.EDITOR,
                Role.MODERATOR
        );

        System.out.println("Роли: " + roles);

        roles.add(Role.VIEWER);

        System.out.println("После добавления VIEWER: " + roles);

        roles.remove(Role.EDITOR);

        System.out.println("После удаления EDITOR: " + roles);

        EnumSet<Role> allRoles = EnumSet.allOf(Role.class);

        System.out.println("Все возможные роли: " + allRoles);

        EnumSet<Role> noRoles = EnumSet.noneOf(Role.class);

        System.out.println("Пустой набор ролей: " + noRoles);
    }

    private static void demonstrateLinkedHashSet() {

        System.out.println("\n=== Демонстрация LinkedHashSet ===");

        Set<String> actions = new LinkedHashSet<>();

        actions.add("LOGIN");
        actions.add("OPEN_FILE");
        actions.add("EDIT_FILE");
        actions.add("LOGOUT");

        System.out.println("Действия: " + actions);

        actions.add("LOGIN");

        System.out.println("После повторного добавления LOGIN: " + actions);
    }

    private static void demonstrateTreeSet() {

        System.out.println("\n=== Демонстрация TreeSet ===");

        Set<String> usernames = new TreeSet<>();

        usernames.add("charlie");
        usernames.add("alice");
        usernames.add("david");
        usernames.add("bob");

        System.out.println("Пользователи по алфавиту: " + usernames);

        System.out.println("Содержит alice: " + usernames.contains("alice"));

        usernames.remove("charlie");

        System.out.println("После удаления charlie: " + usernames);
    }

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("     СИСТЕМА УПРАВЛЕНИЯ ДОСТУПОМ");
        System.out.println("========================================");

        System.out.println("\n1. СОЗДАНИЕ ПОЛЬЗОВАТЕЛЕЙ");

        User admin = new User("admin");
        admin.addRole(Role.ADMIN);
        admin.addRole(Role.EDITOR);

        User editor = new User("editor");
        editor.addRole(Role.EDITOR);

        User viewer = new User("viewer");
        viewer.addRole(Role.VIEWER);

        User moderator = new User("moderator");
        moderator.addRole(Role.MODERATOR);

        User guest = new User("guest");
        guest.addRole(Role.GUEST);

        System.out.println("Администратор: " + admin);
        System.out.println("Редактор: " + editor);
        System.out.println("Наблюдатель: " + viewer);
        System.out.println("Модератор: " + moderator);
        System.out.println("Гость: " + guest);

        System.out.println("\nПроверка удаления роли:");

        admin.removeRole(Role.EDITOR);

        System.out.println("Роли администратора после удаления EDITOR: " + admin.getRoles());

        System.out.println("Есть ли у администратора роль ADMIN: " + admin.hasRole(Role.ADMIN));

        System.out.println("Есть ли у администратора роль EDITOR: " + admin.hasRole(Role.EDITOR));

        System.out.println("\n2. СОЗДАНИЕ РЕСУРСОВ");

        Resource secretFile = new Resource("secret.txt", Role.ADMIN);

        Resource publicFile = new Resource("public.txt", Role.ADMIN, Role.EDITOR, Role.VIEWER, Role.GUEST);

        Resource moderationPanel = new Resource("moderation-panel", Role.ADMIN, Role.MODERATOR);

        Resource restrictedFile = new Resource("restricted.txt");

        System.out.println(secretFile);
        System.out.println(publicFile);
        System.out.println(moderationPanel);
        System.out.println(restrictedFile);

        System.out.println("\nПолучение информации о ресурсе:");

        System.out.println("Название ресурса: " + secretFile.getName());

        System.out.println("Разрешенные роли: " + secretFile.getAllowedRoles());

        System.out.println("\n3. ПРОВЕРКА ДОСТУПА");

        System.out.println("Доступ администратора к secret.txt: " + secretFile.canAccess(admin));

        System.out.println("Доступ редактора к secret.txt: " + secretFile.canAccess(editor));

        System.out.println("Доступ наблюдателя к public.txt: " + publicFile.canAccess(viewer));

        System.out.println("Доступ гостя к public.txt: " + publicFile.canAccess(guest));

        System.out.println("Доступ модератора к moderation-panel: " + moderationPanel.canAccess(moderator));

        System.out.println("Доступ редактора к moderation-panel: " + moderationPanel.canAccess(editor));

        System.out.println("Доступ администратора к restricted.txt: " + restrictedFile.canAccess(admin));

        System.out.println("Доступ null-пользователя к public.txt: " + publicFile.canAccess(null));

        System.out.println("\n4. ЖУРНАЛ ДЕЙСТВИЙ (AUDIT LOG)");

        AuditLog auditLog = new AuditLog(5);

        System.out.println("Максимальный размер журнала: " + auditLog.getMaxSize());

        System.out.println("Журнал пуст: " + auditLog.isEmpty());

        System.out.println("\nДобавление семи действий:");

        for (int i = 1; i <= 7; i++) {
            auditLog.logAction("Action " + i);
            System.out.println(auditLog.getRecentActions());
        }

        System.out.println("\nПовторная запись Action 5:");

        auditLog.logAction("Action 5");

        System.out.println("Журнал после повторной записи: " + auditLog.getRecentActions());

        System.out.println("\nДобавление Action 8:");

        auditLog.logAction("Action 8");

        System.out.println("Журнал после добавления Action 8: " + auditLog.getRecentActions());

        System.out.println("\nТекущее состояние журнала:");

        System.out.println(auditLog);

        System.out.println("Журнал пуст: " + auditLog.isEmpty());

        System.out.println("\n5. СИСТЕМНЫЕ ОТЧЕТЫ");

        SystemReport report = new SystemReport();

        report.addUser(admin);
        report.addUser(editor);
        report.addUser(viewer);
        report.addUser(moderator);
        report.addUser(guest);

        report.addPermission("READ");
        report.addPermission("WRITE");
        report.addPermission("DELETE");
        report.addPermission("ADMIN");
        report.addPermission("MODERATE");

        System.out.println("\nКоличество пользователей: " + report.getUserCount());

        System.out.println("Количество разрешений: " + report.getPermissionCount());

        System.out.println("Все разрешения: " + report.getAllPermissions());

        System.out.println("\nПользователи в алфавитном порядке:");

        for (User user : report.getUsersAlphabetically()) {
            System.out.println(user);
        }

        System.out.println("\nПользователи с ролью ADMIN:");

        for (User user : report.getUsersByRole(Role.ADMIN)) {
            System.out.println(user);
        }

        System.out.println("\nПользователи с ролью EDITOR:");

        for (User user : report.getUsersByRole(Role.EDITOR)) {
            System.out.println(user);
        }

        System.out.println("\nПользователи с ролью VIEWER:");

        for (User user : report.getUsersByRole(Role.VIEWER)) {
            System.out.println(user);
        }

        System.out.println("\nСтатистика ролей:");

        System.out.println(report.getRoleStatistics());

        System.out.println("\nПолный системный отчет:");

        report.printReport();

        System.out.println("\n6. ПРОВЕРКА EQUALS() И HASHCODE()");

        User sameAdmin = new User("admin");
        sameAdmin.addRole(Role.ADMIN);

        System.out.println("Первый пользователь: " + admin);
        System.out.println("Второй пользователь: " + sameAdmin);

        System.out.println("admin.equals(sameAdmin): " + admin.equals(sameAdmin));

        System.out.println("Хеш-код admin: " + admin.hashCode());

        System.out.println("Хеш-код sameAdmin: " + sameAdmin.hashCode());

        Set<User> users = new HashSet<>();

        users.add(admin);
        users.add(sameAdmin);

        System.out.println("\nДобавление двух одинаковых пользователей в HashSet:");

        System.out.println("Количество пользователей в HashSet: " + users.size());

        System.out.println("Содержимое HashSet: " + users);

        System.out.println("\n7. ДЕМОНСТРАЦИЯ РЕАЛИЗАЦИЙ SET");

        demonstrateHashSet();

        demonstrateEnumSet();

        demonstrateLinkedHashSet();

        demonstrateTreeSet();

        System.out.println("\n8. ПРОВЕРКА ГРАНИЧНЫХ СЛУЧАЕВ");

        System.out.println("\nПроверка повторного добавления роли:");

        boolean firstAdd = viewer.addRole(Role.ADMIN);
        boolean secondAdd = viewer.addRole(Role.ADMIN);

        System.out.println("Первое добавление ADMIN: " + firstAdd);
        System.out.println("Повторное добавление ADMIN: " + secondAdd);

        System.out.println("Роли пользователя после добавления: " + viewer.getRoles());

        System.out.println("Первое добавление VIEWER: " + firstAdd);
        System.out.println("Повторное добавление VIEWER: " + secondAdd);

        System.out.println("\nПроверка удаления отсутствующей роли:");

        boolean removeResult = viewer.removeRole(Role.EDITOR);

        System.out.println("Удаление отсутствующей роли EDITOR: " + removeResult);

        System.out.println("\nПроверка доступа к ресурсу без разрешенных ролей:");

        System.out.println("Доступ гостя: " + restrictedFile.canAccess(guest));

        System.out.println("\nПроверка отсутствия пользователя:");

        System.out.println("Пользователь null: " + secretFile.canAccess(null));

        System.out.println("\nПроверка повторного добавления пользователя в отчет:");

        report.addUser(admin);

        System.out.println("Количество пользователей после повторного добавления: " + report.getUserCount());

        System.out.println("\n9. ОЧИСТКА ЖУРНАЛА ДЕЙСТВИЙ");

        System.out.println("Журнал до очистки: " + auditLog.getRecentActions());

        auditLog.clear();

        System.out.println("Журнал после очистки: " + auditLog.getRecentActions());

        System.out.println("Журнал пуст: " + auditLog.isEmpty());

        System.out.println("\n========================================");
        System.out.println("                 ИТОГ");
        System.out.println("========================================");

        System.out.println("В системе использованы:");

        System.out.println("HashSet - хранение уникальных ролей пользователей " + "и проверка уникальности пользователей.");

        System.out.println("EnumSet - хранение разрешенных ролей ресурсов.");

        System.out.println("LinkedHashSet - хранение действий в порядке их добавления " + "и реализация ограничения размера журнала.");

        System.out.println("TreeSet - хранение пользователей в алфавитном порядке.");

        System.out.println("\nОсновные сложности операций:");

        System.out.println("HashSet: добавление, удаление и поиск — O(1) в среднем.");

        System.out.println("EnumSet: основные операции выполняются за O(1).");

        System.out.println("LinkedHashSet: добавление, удаление и поиск — O(1) в среднем.");

        System.out.println("TreeSet: добавление, удаление и поиск — O(log n).");

        System.out.println("\nРабота системы управления доступом завершена.");
    }
}

