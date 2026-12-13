package ru.dudarev.sets.task1;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

enum Privilege {
    READ,
    WRITE,
    DELETE,
    ADMIN
}

class User {

    private final String username;
    private final String email;
    private final int age;

    private final HashSet<Privilege> privileges = new HashSet<>();
    private final List<String> actionHistory = new ArrayList<>();
    private final List<String> notifications = new ArrayList<>();

    public User(String username, String email, int age) {
        this.username = username;
        this.email = email;
        this.age = age;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public int getAge() {
        return age;
    }

    public HashSet<Privilege> getPrivileges() {
        return new HashSet<>(privileges);
    }

    public List<String> getActionHistory() {
        return new ArrayList<>(actionHistory);
    }

    public List<String> getNotifications() {
        return new ArrayList<>(notifications);
    }

    public boolean addPrivilege(Privilege privilege) {
        return privilege != null && privileges.add(privilege);
    }

    public boolean removePrivilege(Privilege privilege) {
        return privilege != null && privileges.remove(privilege);
    }

    public void addHistory(String action) {
        if (action != null && !action.isBlank()) {
            actionHistory.add(LocalDateTime.now() + " — " + action);
        }
    }

    public void addNotification(String notification) {
        if (notification != null && !notification.isBlank()) {
            notifications.add(notification);
        }
    }

    public void clearNotifications() {
        notifications.clear();
    }

    public User copy() {
        User copy = new User(username, email, age);

        copy.privileges.addAll(privileges);
        copy.actionHistory.addAll(actionHistory);
        copy.notifications.addAll(notifications);

        return copy;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof User)) {
            return false;
        }

        User user = (User) obj;

        return username != null && user.username != null && username.equalsIgnoreCase(user.username);
    }

    @Override
    public int hashCode() {
        return username == null ? 0 : username.toLowerCase(Locale.ROOT).hashCode();
    }

    @Override
    public String toString() {
        return String.format("Пользователь: %s (%s), возраст: %d", username, email, age);
    }
}

class UserGroup {

    private final String groupName;
    private final HashSet<User> members = new HashSet<>();

    public UserGroup(String groupName) {
        this.groupName = groupName;
    }

    public String getGroupName() {
        return groupName;
    }

    public HashSet<User> getMembers() {
        return new HashSet<>(members);
    }

    Set<User> membersView() {
        return Collections.unmodifiableSet(members);
    }

    boolean addMember(User user) {
        return user != null && members.add(user);
    }

    boolean removeMember(User user) {
        return user != null && members.remove(user);
    }

    void clearMembers() {
        members.clear();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof UserGroup)) {
            return false;
        }

        UserGroup group = (UserGroup) obj;

        return groupName.equalsIgnoreCase(group.groupName);
    }

    @Override
    public int hashCode() {
        return groupName.toLowerCase(Locale.ROOT).hashCode();
    }

    @Override
    public String toString() {
        return String.format("Группа: %s, участников: %d", groupName, members.size());
    }
}

public class UserManagementSystem {

    private final HashSet<User> allUsers = new HashSet<>();
    private final HashSet<UserGroup> allGroups = new HashSet<>();

    private final HashMap<String, User> usersByUsername = new HashMap<>();
    private final HashMap<String, User> usersByEmail = new HashMap<>();

    public static class Backup {

        private final HashSet<User> users = new HashSet<>();

        private final HashMap<String, HashSet<String>> groupMembers =
                new HashMap<>();

        private Backup() {
        }
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    private boolean isValidUser(User user) {
        return user != null && user.getUsername() != null && !user.getUsername().isBlank()
                && isValidEmail(user.getEmail())
                && user.getAge() >= 0;
    }

    private UserGroup findGroup(String groupName) {
        if (groupName == null || groupName.isBlank()) {
            return null;
        }

        String normalizedName = normalize(groupName);

        for (UserGroup group : allGroups) {
            if (normalize(group.getGroupName()).equals(normalizedName)) {
                return group;
            }
        }

        return null;
    }

    public boolean addUser(User user) {
        if (!isValidUser(user)) {
            return false;
        }

        String username = normalize(user.getUsername());
        String email = normalize(user.getEmail());

        if (usersByUsername.containsKey(username) || usersByEmail.containsKey(email)) {
            return false;
        }

        if (!allUsers.add(user)) {
            return false;
        }

        usersByUsername.put(username, user);
        usersByEmail.put(email, user);

        user.addHistory("Пользователь добавлен в систему");

        return true;
    }

    public boolean removeUser(User user) {
        if (user == null || user.getUsername() == null || user.getUsername().isBlank()) {
            return false;
        }

        User existingUser = usersByUsername.get(normalize(user.getUsername()));

        if (existingUser == null || !allUsers.remove(existingUser)) {
            return false;
        }

        usersByUsername.remove(normalize(existingUser.getUsername()));
        usersByEmail.remove(normalize(existingUser.getEmail()));

        for (UserGroup group : allGroups) {
            group.removeMember(existingUser);
        }

        return true;
    }

    public boolean containsUser(User user) {
        if (user == null || user.getUsername() == null || user.getUsername().isBlank()) {
            return false;
        }

        return usersByUsername.containsKey(normalize(user.getUsername()));
    }

    public User findUserByUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }

        return usersByUsername.get(normalize(username));
    }

    public User findUserByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }

        return usersByEmail.get(normalize(email));
    }

    public boolean createGroup(String groupName) {
        if (groupName == null || groupName.isBlank()) {
            return false;
        }

        return allGroups.add(new UserGroup(groupName.trim()));
    }

    public boolean addUserToGroup(User user, String groupName) {
        if (user == null || !containsUser(user)) {
            return false;
        }

        UserGroup group = findGroup(groupName);

        if (group == null) {
            return false;
        }

        User existingUser = findUserByUsername(user.getUsername());

        if (!group.addMember(existingUser)) {
            return false;
        }

        existingUser.addHistory("Добавлен в группу " + group.getGroupName());

        existingUser.addNotification("Вы добавлены в группу " + group.getGroupName());

        return true;
    }

    public boolean removeUserFromGroup(User user, String groupName) {
        if (user == null || user.getUsername() == null || user.getUsername().isBlank()) {
            return false;
        }

        UserGroup group = findGroup(groupName);

        if (group == null) {
            return false;
        }

        User existingUser = findUserByUsername(user.getUsername());

        if (existingUser == null || !group.removeMember(existingUser)) {
            return false;
        }

        existingUser.addHistory("Удален из группы " + group.getGroupName());

        existingUser.addNotification("Вы удалены из группы " + group.getGroupName());

        return true;
    }

    public HashSet<User> getUsersInMultipleGroups() {
        HashMap<User, Integer> groupCounts = new HashMap<>();

        for (UserGroup group : allGroups) {
            for (User user : group.membersView()) {
                groupCounts.merge(user, 1, Integer::sum);
            }
        }

        HashSet<User> result = new HashSet<>();

        for (Map.Entry<User, Integer> entry : groupCounts.entrySet()) {
            if (entry.getValue() > 1) {
                result.add(entry.getKey());
            }
        }

        return result;
    }

    public HashSet<User> getUsersWithoutGroups() {
        HashSet<User> result = new HashSet<>(allUsers);

        for (UserGroup group : allGroups) {
            result.removeAll(group.membersView());
        }

        return result;
    }

    public HashSet<User> getCommonUsers(String group1, String group2) {
        UserGroup first = findGroup(group1);
        UserGroup second = findGroup(group2);

        if (first == null || second == null) {
            return new HashSet<>();
        }

        HashSet<User> result = new HashSet<>(first.membersView());

        result.retainAll(second.membersView());

        return result;
    }

    public String getSystemStatistics() {
        int totalUsers = allUsers.size();
        int totalGroups = allGroups.size();

        double averageAge = allUsers.stream()
                .mapToInt(User::getAge)
                .average()
                .orElse(0.0);

        return String.format(
                "Статистика системы:%n"
                        + "Всего пользователей: %d%n"
                        + "Всего групп: %d%n"
                        + "Средний возраст: %.2f",
                totalUsers,
                totalGroups,
                averageAge
        );
    }

    public List<UserGroup> getMostPopularGroups(int count) {
        List<UserGroup> result = new ArrayList<>();

        if (count <= 0) {
            return result;
        }

        List<UserGroup> sortedGroups = new ArrayList<>(allGroups);

        sortedGroups.sort(
                Comparator.comparingInt(
                                (UserGroup group) -> group.membersView().size()
                        ).reversed()
                        .thenComparing(UserGroup::getGroupName)
        );

        for (int i = 0; i < Math.min(count, sortedGroups.size()); i++) {
            result.add(sortedGroups.get(i));
        }

        return result;
    }

    public HashSet<User> getUsersByAgeRange(
            int minAge,
            int maxAge
    ) {
        HashSet<User> result = new HashSet<>();

        if (minAge < 0 || minAge > maxAge) {
            return result;
        }

        for (User user : allUsers) {
            if (user.getAge() >= minAge && user.getAge() <= maxAge) {
                result.add(user);
            }
        }

        return result;
    }

    public int importUsers(HashSet<User> usersToImport) {
        if (usersToImport == null) {
            return 0;
        }

        int addedCount = 0;

        for (User user : usersToImport) {
            if (addUser(user)) {
                addedCount++;
            }
        }

        return addedCount;
    }

    public HashSet<User> exportGroupUsers(String groupName) {
        UserGroup group = findGroup(groupName);

        if (group == null) {
            return new HashSet<>();
        }

        return new HashSet<>(group.membersView());
    }

    public boolean mergeGroups(String group1, String group2, String newGroupName) {
        UserGroup first = findGroup(group1);
        UserGroup second = findGroup(group2);

        if (first == null || second == null || newGroupName == null || newGroupName.isBlank()
                || findGroup(newGroupName) != null) {
            return false;
        }

        UserGroup newGroup = new UserGroup(newGroupName.trim());

        newGroup.membersView().forEach(newGroup::addMember);

        for (User user : first.membersView()) {
            newGroup.addMember(user);
        }

        for (User user : second.membersView()) {
            newGroup.addMember(user);
        }

        boolean created = allGroups.add(newGroup);

        if (created) {
            for (User user : newGroup.membersView()) {
                user.addHistory("Добавлен в новую группу " + newGroupName);
            }
        }

        return created;
    }

    public boolean validateSystemIntegrity() {
        if (allUsers.size() != usersByUsername.size() || allUsers.size() != usersByEmail.size()) {
            return false;
        }

        for (User user : allUsers) {
            if (!isValidUser(user)) {
                return false;
            }

            if (usersByUsername.get(normalize(user.getUsername())) != user) {
                return false;
            }

            if (usersByEmail.get(normalize(user.getEmail())) != user) {
                return false;
            }
        }

        for (UserGroup group : allGroups) {
            if (group == null || group.getGroupName() == null || group.getGroupName().isBlank()) {
                return false;
            }

            for (User user : group.membersView()) {
                if (!allUsers.contains(user)) {
                    return false;
                }
            }
        }

        return true;
    }

    public HashSet<User> findDuplicateUsers() {
        HashSet<User> duplicates = new HashSet<>();

        HashMap<String, User> usernames = new HashMap<>();
        HashMap<String, User> emails = new HashMap<>();

        for (User user : allUsers) {
            User previousUsername = usernames.putIfAbsent(normalize(user.getUsername()), user);

            User previousEmail = emails.putIfAbsent(normalize(user.getEmail()), user);

            if (previousUsername != null) {
                duplicates.add(previousUsername);
                duplicates.add(user);
            }

            if (previousEmail != null) {
                duplicates.add(previousEmail);
                duplicates.add(user);
            }
        }

        return duplicates;
    }

    public int cleanupInvalidData() {
        HashSet<User> invalidUsers = new HashSet<>();

        for (User user : allUsers) {
            if (!isValidUser(user)) {
                invalidUsers.add(user);
            }
        }

        for (User user : invalidUsers) {
            removeUser(user);
        }

        return invalidUsers.size();
    }

    public boolean grantPrivilege(
            String username,
            Privilege privilege
    ) {
        User user = findUserByUsername(username);

        if (user == null || privilege == null) {
            return false;
        }

        if (!user.addPrivilege(privilege)) {
            return false;
        }

        user.addHistory("Получена привилегия " + privilege);

        user.addNotification("Вам выдана привилегия " + privilege);

        return true;
    }

    public boolean revokePrivilege(String username, Privilege privilege) {
        User user = findUserByUsername(username);

        if (user == null || !user.removePrivilege(privilege)) {
            return false;
        }

        user.addHistory("Отозвана привилегия " + privilege);

        user.addNotification("У вас отозвана привилегия " + privilege);

        return true;
    }

    public List<String> getUserHistory(String username) {
        User user = findUserByUsername(username);

        if (user == null) {
            return new ArrayList<>();
        }

        return user.getActionHistory();
    }

    public HashSet<User> searchUsers(String usernamePart, String emailPart, int minAge, int maxAge) {
        HashSet<User> result = new HashSet<>();

        if (minAge < 0 || minAge > maxAge) {
            return result;
        }

        String usernameFilter = usernamePart == null ? "" : normalize(usernamePart);

        String emailFilter = emailPart == null ? "" : normalize(emailPart);

        for (User user : allUsers) {
            boolean usernameMatches = normalize(user.getUsername()).contains(usernameFilter);

            boolean emailMatches = normalize(user.getEmail()).contains(emailFilter);

            boolean ageMatches = user.getAge() >= minAge && user.getAge() <= maxAge;

            if (usernameMatches && emailMatches && ageMatches) {
                result.add(user);
            }
        }

        return result;
    }

    public boolean sendNotification(String username, String message) {
        User user = findUserByUsername(username);

        if (user == null || message == null || message.isBlank()) {
            return false;
        }

        user.addNotification(message);
        user.addHistory("Получено уведомление: " + message);

        return true;
    }

    public List<String> getNotifications(String username) {
        User user = findUserByUsername(username);

        if (user == null) {
            return new ArrayList<>();
        }

        return user.getNotifications();
    }

    public boolean clearNotifications(String username) {
        User user = findUserByUsername(username);

        if (user == null) {
            return false;
        }

        user.clearNotifications();
        user.addHistory("Уведомления очищены");

        return true;
    }

    public Backup createBackup() {
        Backup backup = new Backup();

        for (User user : allUsers) {
            backup.users.add(user.copy());
        }

        for (UserGroup group : allGroups) {
            HashSet<String> usernames = new HashSet<>();

            for (User user : group.membersView()) {
                usernames.add(user.getUsername());
            }

            backup.groupMembers.put(group.getGroupName(), usernames);
        }

        return backup;
    }

    public boolean restoreBackup(Backup backup) {
        if (backup == null) {
            return false;
        }

        HashSet<User> restoredUsers = new HashSet<>();

        HashMap<String, User> restoredByUsername = new HashMap<>();
        HashMap<String, User> restoredByEmail = new HashMap<>();

        for (User user : backup.users) {
            if (!isValidUser(user)) {
                return false;
            }

            String username = normalize(user.getUsername());
            String email = normalize(user.getEmail());

            if (restoredByUsername.containsKey(username) || restoredByEmail.containsKey(email)) {
                return false;
            }

            User restoredUser = user.copy();

            restoredUsers.add(restoredUser);
            restoredByUsername.put(username, restoredUser);
            restoredByEmail.put(email, restoredUser);
        }

        HashSet<UserGroup> restoredGroups = new HashSet<>();

        for (Map.Entry<String, HashSet<String>> entry : backup.groupMembers.entrySet()) {

            String groupName = entry.getKey();

            if (groupName == null || groupName.isBlank()) {
                return false;
            }

            UserGroup group = new UserGroup(groupName);

            for (String username : entry.getValue()) {
                if (username == null) {
                    return false;
                }

                User user = restoredByUsername.get(normalize(username));

                if (user == null) {
                    return false;
                }

                group.addMember(user);
            }

            if (!restoredGroups.add(group)) {
                return false;
            }
        }

        allUsers.clear();
        allUsers.addAll(restoredUsers);

        allGroups.clear();
        allGroups.addAll(restoredGroups);

        usersByUsername.clear();
        usersByUsername.putAll(restoredByUsername);

        usersByEmail.clear();
        usersByEmail.putAll(restoredByEmail);

        return validateSystemIntegrity();
    }

    public void demonstrateHashSetOperations() {
        System.out.println("\n=== Демонстрация HashSet ===");

        System.out.println("Количество пользователей: " + allUsers.size());

        System.out.println("Множество пустое: " + allUsers.isEmpty());

        System.out.println("\nПроверка contains:");

        System.out.println("Содержит alice: " + containsUser(findUserByUsername("alice")));

        System.out.println("\nОбход через Iterator:");

        Iterator<User> iterator = allUsers.iterator();

        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }

        System.out.println("\nПреобразование в массив:");

        Object[] usersArray = allUsers.toArray();

        for (Object user : usersArray) {
            System.out.println(user);
        }

        System.out.println("\nДемонстрация addAll:");

        HashSet<User> copy = new HashSet<>();
        copy.addAll(allUsers);

        System.out.println("Копия содержит пользователей: " + copy.size());

        System.out.println("\nДемонстрация removeAll:");

        HashSet<User> difference = new HashSet<>(allUsers);

        HashSet<User> anotherSet = new HashSet<>();

        User alice = findUserByUsername("alice");
        User bob = findUserByUsername("bob");

        if (alice != null) {
            anotherSet.add(alice);
        }

        if (bob != null) {
            anotherSet.add(bob);
        }

        difference.removeAll(anotherSet);

        System.out.println("Количество пользователей после удаления: " + difference.size());

        System.out.println("\nДемонстрация retainAll:");

        HashSet<User> intersection = new HashSet<>(allUsers);

        intersection.retainAll(anotherSet);

        System.out.println("Пересечение множеств: " + intersection.size());

        System.out.println("\nДемонстрация clear:");

        HashSet<User> temporary = new HashSet<>(allUsers);

        temporary.clear();

        System.out.println("После очистки множество пустое: " + temporary.isEmpty());
    }

    public void demonstrateBoundaryCases() {
        System.out.println("\n=== Проверка граничных случаев ===");

        System.out.println("Пользователь null: " + addUser(null));

        System.out.println("Пустой username: " + addUser(new User("", "test@example.com", 20)));

        System.out.println("Некорректный email: " + addUser(new User("test", "invalid-email", 20)));

        System.out.println("Отрицательный возраст: " + addUser(new User("test", "test@example.com", -1)));

        System.out.println("Повторная группа developers: " + createGroup("developers"));

        System.out.println("Добавление в несуществующую группу: " + addUserToGroup(findUserByUsername
                ("alice"), "unknown"));

        System.out.println(
                "Удаление отсутствующего пользователя: "
                        + removeUser(
                        new User(
                                "unknown",
                                "unknown@example.com",
                                20
                        )
                )
        );

        System.out.println("Повторная привилегия READ: " + grantPrivilege("alice", Privilege.READ));

        System.out.println("Отзыв отсутствующей привилегии ADMIN: " + revokePrivilege("bob", Privilege.ADMIN));

        System.out.println("Поиск с некорректным возрастным диапазоном: "
                        + searchUsers("", "", 40, 20).size()
        );
    }

    public static void main(String[] args) {

        UserManagementSystem system = new UserManagementSystem();

        User alice = new User("alice", "alice@example.com", 25);
        User bob = new User("bob", "bob@example.com", 30);
        User charlie = new User("charlie", "charlie@example.com", 35);
        User david = new User("david", "david@example.com", 22);

        System.out.println("=== 1. Добавление пользователей ===");

        System.out.println(system.addUser(alice));
        System.out.println(system.addUser(bob));
        System.out.println(system.addUser(charlie));
        System.out.println(system.addUser(david));

        System.out.println(
                "Дубликат username: "
                        + system.addUser(
                        new User(
                                "Alice",
                                "another@example.com",
                                28
                        )
                )
        );

        System.out.println(
                "Дубликат email: "
                        + system.addUser(
                        new User(
                                "another",
                                "alice@example.com",
                                28
                        )
                )
        );

        System.out.println("\n=== 2. Создание групп ===");

        system.createGroup("developers");
        system.createGroup("managers");
        system.createGroup("testers");

        system.addUserToGroup(alice, "developers");
        system.addUserToGroup(bob, "developers");
        system.addUserToGroup(charlie, "developers");

        system.addUserToGroup(alice, "managers");
        system.addUserToGroup(david, "managers");

        system.addUserToGroup(charlie, "testers");

        System.out.println("\n=== 3. Операции с множествами ===");

        System.out.println("В нескольких группах:");

        system.getUsersInMultipleGroups().forEach(System.out::println);

        System.out.println("\nБез групп:");

        system.getUsersWithoutGroups().forEach(System.out::println);

        System.out.println("\nОбщие пользователи developers и managers:");

        system.getCommonUsers("developers", "managers").forEach(System.out::println);

        System.out.println("\n=== 4. Статистика ===");

        System.out.println(system.getSystemStatistics());

        System.out.println("\nПопулярные группы:");

        system.getMostPopularGroups(2).forEach(System.out::println);

        System.out.println("\nПользователи от 25 до 35 лет:");

        system.getUsersByAgeRange(25, 35).forEach(System.out::println);

        System.out.println("\n=== 5. Импорт и экспорт ===");

        HashSet<User> importedUsers = new HashSet<>();

        importedUsers.add(new User("elena", "elena@example.com", 27));
        importedUsers.add(new User("frank", "frank@example.com", 32));
        importedUsers.add(alice);

        System.out.println("Импортировано: " + system.importUsers(importedUsers));

        System.out.println("Экспорт developers:");

        system.exportGroupUsers("developers").forEach(System.out::println);

        System.out.println(
                "Объединение групп: "
                        + system.mergeGroups(
                        "developers",
                        "managers",
                        "combined"
                )
        );

        System.out.println("\n=== 6. Проверка целостности ===");

        System.out.println(system.validateSystemIntegrity());

        System.out.println("Дубликаты: " + system.findDuplicateUsers().size());

        System.out.println("Удалено некорректных пользователей: " + system.cleanupInvalidData());

        System.out.println("Целостность после очистки: " + system.validateSystemIntegrity());

        System.out.println("\n=== 7. Привилегии ===");

        system.grantPrivilege("alice", Privilege.READ);
        system.grantPrivilege("alice", Privilege.WRITE);
        system.grantPrivilege("alice", Privilege.ADMIN);

        System.out.println("Привилегии alice: " + system.findUserByUsername("alice").getPrivileges());

        system.revokePrivilege("alice", Privilege.ADMIN);

        System.out.println("После отзыва ADMIN: " + system.findUserByUsername("alice").getPrivileges());

        System.out.println("\n=== 8. Поиск пользователей ===");

        System.out.println("Поиск по части username и возрасту:");

        system.searchUsers("a", "", 20, 30).forEach(System.out::println);

        System.out.println("Поиск по email:");

        System.out.println(system.findUserByEmail("alice@example.com"));

        System.out.println("\n=== 9. История и уведомления ===");

        system.sendNotification("alice", "Добро пожаловать!");

        System.out.println("История alice:");

        system.getUserHistory("alice").forEach(System.out::println);

        System.out.println("\nУведомления alice:");

        system.getNotifications("alice").forEach(System.out::println);

        System.out.println("\nОчистка уведомлений alice:");

        System.out.println("Успешно: " + system.clearNotifications("alice"));

        System.out.println("Уведомления после очистки:");

        system.getNotifications("alice").forEach(System.out::println);

        System.out.println("\n=== 10. Резервное копирование ===");

        Backup backup = system.createBackup();

        System.out.println("Резервная копия создана");

        System.out.println("Количество пользователей до удаления: " + system.allUsers.size());

        system.removeUser(alice);

        System.out.println("Количество пользователей после удаления Alice: " + system.allUsers.size());

        System.out.println("Восстановление: " + system.restoreBackup(backup));

        System.out.println("Количество пользователей после восстановления: " + system.allUsers.size());

        System.out.println("Alice восстановлена: " + (system.findUserByUsername("alice") != null));

        System.out.println("Целостность после восстановления: " + system.validateSystemIntegrity());

        System.out.println("\n=== 11. Демонстрация методов HashSet ===");

        system.demonstrateHashSetOperations();

        System.out.println("\n=== 12. Удаление пользователя ===");

        System.out.println("Удаление bob: " + system.removeUser(bob));

        System.out.println("Целостность после удаления: " + system.validateSystemIntegrity());

        system.demonstrateBoundaryCases();

        System.out.println("\n=== Итоговая статистика ===");

        System.out.println(system.getSystemStatistics());
    }
}
