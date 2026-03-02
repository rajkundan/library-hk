package com.rlsf.harikaushal.util;

import java.util.Arrays;

public class ExtractInteger {
    public static void main(String[] args) {
        String[] arr={"abc","cdb","123","435","xyz"};
        Arrays.stream(arr).filter(x->x.matches("[0-9]+")).forEach(System.out::println);
    }
}
