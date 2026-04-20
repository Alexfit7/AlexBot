package com.company;


import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class User {
    private String name;
    private long id;
    private List<LocalDateTime> workouts = new ArrayList<>();

    public User(long id) {
        this.id = id;
    }

    private User(String name, long id, List<LocalDateTime> workouts) {
        this.name = name;
        this.id = id;
        this.workouts = workouts;
    }

    public boolean isNameSet() {
        return name != null;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void addWorkout(LocalDateTime dateTime) {
        workouts.add(dateTime);
    }
    public void removeWorkout(LocalDateTime localDateTime) {
        workouts.remove(localDateTime);
    }

    public JSONObject toJson() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("name", name);
        jsonObject.put("id", id);
        JSONArray objects = new JSONArray();
        workouts.stream()
                .map(String::valueOf)
                .forEach(objects::put);
        jsonObject.put("workouts", objects);
        return jsonObject;
    }

    public static User of(JSONObject object) { // считывает из файла данные для нашего бота
        String name = object.has("name") ? object.getString("name") : null;
        long id = object.getLong("id");
        JSONArray array = object.getJSONArray("workouts");
        List<LocalDateTime> collect = IntStream.range(0, array.length())
                .mapToObj(array::getString)
                .map(LocalDateTime::parse)
                .collect(Collectors.toList());
        return new User(name, id, collect);
    }

    public String getName() {
        return name;
    }

    public long getId() {
        return id;
    }

    public List<LocalDateTime> getWorkouts() {
        return workouts;
    }
}
