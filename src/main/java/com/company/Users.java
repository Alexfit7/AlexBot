package com.company;



import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Users {
    private Map<Long,User> users = new HashMap<>();

    public boolean isUserExist(long id) { //проверка сущ-я пользователя в базе
        return users.containsKey(id);
    }
    public void addWorkout(long id, LocalDateTime dateTime) {
        users.get(id).addWorkout(dateTime);
        saveToFile();
    }
    public boolean isDateTimeAvailable(LocalDateTime localDateTime) {
        if(localDateTime.isBefore(LocalDateTime.now())) {
            return false;
        }
        return users.values().stream()
                .map(User::getWorkouts)
                .flatMap(List::stream)
                .noneMatch(localDateTime::equals);
    }
    public boolean isUserNameSet(long id) { // установлено ли имя проверка
        return users.get(id).isNameSet();
    }

    public void setUserName(long id, String name) {
        users.get(id).setName(name);
        saveToFile();
    }

    public void createUser(long id) {
        users.put(id,new User(id));
        saveToFile();
    }
    public JSONArray toJson() {
        JSONArray jsonArray = new JSONArray();
        users.values().stream()
                .map(User::toJson)
                .forEach(jsonArray::put);
        return  jsonArray;
    }

    private void saveToFile() {
        FileOperations.save("users.json",toJson().toString());
    }
    public void loadFromFile() {
        String json = FileOperations.load("users.json");
        JSONArray array = new JSONArray(json);
        users = IntStream.range(0,array.length())
                .mapToObj(array::getJSONObject)
                .map(User::of)
                .collect(Collectors.toMap(User::getId, Function.identity()));
    }
    public String getUserName(long id) {
        return users.get(id).getName();
    }
    public List<LocalDateTime> getUserWorkouts(long id) {
        return users.get(id).getWorkouts();
    }
    public Stream<LocalDateTime> getAllWorkouts() {
        return users.values().stream()
                .map(User::getWorkouts)
                .flatMap(List::stream)
                .sorted();
    }
    public void removeWorkout(LocalDateTime localDateTime) {
        users.values().forEach(u -> u.removeWorkout(localDateTime));
        saveToFile();
    }
}
