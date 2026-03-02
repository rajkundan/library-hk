package com.rlsf.harikaushal.util;

import java.util.Arrays;

public class Permute {

    private static void swap(int[] arr,int i,int j){
        int temp=arr[i];
        arr[i]=arr[j];
        arr[j]=temp;
    }
    public static void permute1(int[] arr){
        backtrack(arr,0);
    }

    private static void backtrack(int[] arr,int index) {
        if(index==arr.length){
            System.out.println(Arrays.toString(arr));
            return;
        }
        for(int i=index;i<arr.length;i++){
            swap(arr,index,i);
            backtrack(arr,index+1);
            swap(arr,index,i);
        }
    }

    public static void main(String[] args) {
        int[] arr={1,2,3};
        permute1(arr);

    }
}
