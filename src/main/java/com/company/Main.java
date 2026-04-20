package com.company;

import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.CallbackQuery;
import com.pengrad.telegrambot.model.Update;

import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) {
        TelegramBot telegramBot = new TelegramBot("8795786192:AAHO2HyzpXnGXPocraAWEq5Z2f6QavYEDQo");
        Bot bot = new Bot(telegramBot);
        telegramBot.setUpdatesListener(new UpdatesListener() { // ОБРАБОТЧИК СОБЫТИЙ
            @Override
            public int process(List<Update> list) { // МОЖЕТ БЫТЬ МНОЖЕСТВО СОБЫТИЙ ПОЭТОМУ LIST
                try {
                    list.forEach(bot::process);
                } catch (Exception e) {
                    FileOperations.saveLog(e.getMessage());
                }
                return CONFIRMED_UPDATES_ALL;// ВСЕ СОБЫТИЯ ОБРАБОТАНЫ !
            }
        });
//        List<Integer>  list = Arrays.asList(3,5,7,6,4,1,1,3,5);
//        Set<Integer> set = new TreeSet<>(list);
//        // [1, 3, 4, 5, 6, 7]
//        // [1, 3, 4, 5, 6, 7]
//        System.out.println(set);
//        List<String> list = Arrays.asList("java", "spring", "java", "docker", "spring", "java");
//        Map<String, Integer> map = new HashMap<>();
//        for (String word : list) {
//            if (map.containsKey(word)) {
//                map.put(word, map.get(word) + 1);
//            } else {
//                map.put(word, 1);
//            }
//        }
//        System.out.println(map);

//        List<String> list1 = Arrays.asList("apple", "banana", "apple", "orange", "banana", "apple");
//        Map<String, Integer> integerMap = new HashMap<>();
//        for (String word : list1) {
//            if (integerMap.containsKey(word)) {
//                integerMap.put(word, integerMap.get(word) + 1);
//            } else {
//                integerMap.put(word,1);
//            }
//        }
//
//        for (String map : integerMap.keySet()) {
//            if(integerMap.get(map) > 1){
//                System.out.println(map + " повторяется " + integerMap.get(map));
//            }
//        }
//        List<String> list = Arrays.asList(
//                "java", "java", "python", "java", "python", "c++"
//        );
//        Map<String, Integer> map = new HashMap<>();
//        for (String word : list) {
//                map.put(word, map.getOrDefault(word,0) + 1);
//
//        }
//        String word = null;
//        int count = 0;
//        for (Map.Entry<String, Integer> max : map.entrySet()) {
//            if (max.getValue() > count) {
//                count = max.getValue();
//                word = max.getKey();
//            }
//        }
//        System.out.println(word + " повторяется " + count);
//        List<String> dates = List.of("2024-01-01", "2024-02-10");
//        String[] array = dates.stream()
//                .map(String::valueOf)
//                .toArray(String[]::new);
//
//        List<List<Integer>> list = List.of(
//                List.of(1, 2),
//                List.of(3, 4)
//        );
//
//        List<Integer> list1 = list.stream()
//                .flatMap(Collection::stream)
//                .toList();
//
//        List<String[]> list3 = List.of(
//                new String[]{"A", "B"},
//                new String[]{"C", "D"},
//                new String[]{"E", "F"});
//        List<String> list2 = list3.stream()
//                .flatMap(Arrays::stream)
//                .toList();
//
//        List<Double> list12 = List.of(1.5, 2.7, 3.9);
//        List<String> list4 = list12.stream()
//                .map(String::valueOf)
//                .toList();
//        System.out.println(list4);
//
//        List<String> words = List.of("aa", "b", "ab", "a");
//
//        List<String> list5 = words.stream()
//                .sorted(Comparator.comparing(String::length).thenComparing(String::compareTo))
//                .toList();
//
//        System.out.println(list5);
//
//        List<String> wordsValue = List.of("one", "two", "three", "four");
//        Map<Integer, List<String>> collect = wordsValue.stream()
//                .collect(Collectors.groupingBy(String::length));
//
//        for (Map.Entry<Integer,List<String>> entry : collect.entrySet()){
//            System.out.println(entry);
//        }
//        List<String> words4 = List.of("a", "bb", "c", "dd");
//
//        Map<Integer, List<String>> collect1 = words.stream()
//                .collect(Collectors.groupingBy(String::length));
//    }
//}


//       String text = "Мне 25 лет";
//       Pattern pattern = Pattern.compile("\\d");
//       Matcher matcher = pattern.matcher(text);
//       while (matcher.find()) { System.out.println(matcher.group()); }
//        FileOperations.save("Test.txt","Hello World");
//        System.out.println(FileOperations.load("Test.txt"));
//        FileOperations.saveList("Test1.txt",List.of("Привет", "Hello world", "Alex"));
//        System.out.println(FileOperations.loadList("Test1.txt"));
//        FileOperations.addLine("Test.txt","Test");
    }
}
