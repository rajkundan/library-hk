package com.rlsf.harikaushal.util;

import java.util.*;
import java.util.stream.Collectors;

public class Sgream65 {
    public static boolean isContainVowel(String str){
       // char[] ch=str.toCharArray();
        int count=0;
        for(char ch:str.toCharArray()){
            if(ch=='a'||ch=='e'||ch=='i'||ch=='o'||ch=='u')
                count++;
        }
        if(count!=2)
            return  false;

        return true;
    }
    public static void main(String[] args) {
      //  String str="I am learning stream api in java";
        int[] arr={1,2,3,4,5,6,7,8,9,11,12};
        String input="Hello my name is David Vila";

       // Arrays.stream(str.split(" "))
      //          .collect(Collectors.groupingBy(i->i,Collectors.counting())).forEach((k,v)->System.out.println(k+":"+v));
       // Arrays.stream(str.split(" ")).filter(Sgream65::isContainVowel).forEach(System.out::println);
       // Arrays.stream(str.split(" ")).filter(x->x.replaceAll("[^aeiouAEIOU]","").length()==2).forEach(System.out::println);
       // System.out.println(Arrays.stream(arr).boxed().collect(Collectors.partitioningBy(x -> x % 2 == 0)).values());
      //  Arrays.stream(arr).mapToObj(x->x).sorted(Collections.reverseOrder()).forEach(System.out::print);
      // int sum= Arrays.stream(arr).distinct().sum();
     //   System.out.println(sum);
        Arrays.stream(arr).boxed().collect(Collectors.groupingBy(x->x/10*10)).forEach((k,v)->System.out.println(k+":"+v));
        String result = Arrays.stream(input.split(" "))
                .sorted((a,b)->a.compareToIgnoreCase(b))
                .collect(Collectors.joining(" "));

        System.out.println(result);
    }
}
