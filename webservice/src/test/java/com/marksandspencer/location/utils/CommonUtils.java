package com.marksandspencer.location.utils;

import org.json.JSONArray;

import java.util.List;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

public class CommonUtils {

    public static String generateJsonList(final int size) {
        List<String> list = generateList(size);
        JSONArray json = new JSONArray(list);
        return json.toString();
    }

    private static List<String> generateList(final int size) {
        return IntStream.range(0, size).mapToObj(Integer::toString).collect(toList());
    }

}
