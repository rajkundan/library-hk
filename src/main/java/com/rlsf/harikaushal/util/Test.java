package com.rlsf.harikaushal.util;

import java.util.*;
//import java.util.concurrent.ExecutorService;
import java.util.concurrent.*;//Executors;

public class Test {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
       // To find all possible combinations of two elements from a list that sum to 10 in Java
        ExecutorService executor= Executors.newFixedThreadPool(4);
//
//        int[] numbers = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
//
//        // Task to print even numbers
//        Callable<String> evenTask = () -> {
//
//            System.out.println("Even Numbers:");
//            for (int n : numbers) {
//                Thread.sleep(2000);
//                if (n % 2 == 0) {
//                    System.out.println(n);
//                }
//            }
//            return  "even completed";
//        };
//
//        // Task to print odd numbers
//        Callable<String> oddTask = () -> {
//            System.out.println("Odd Numbers:");
//            for (int n : numbers) {
//                Thread.sleep(2000);
//                if (n % 2 != 0) {
//                    System.out.println(n);
//                }
//            }
//            return  "oddd completed";
//        };
//       Future future= executor.submit(evenTask);
//        System.out.println(future.get());
//        //future.cancel(true);
//        Future future1=executor.submit(oddTask);
//        System.out.println(future1.get());
////executor.shutdown();
//        CompletableFuture<Integer> future = CompletableFuture.supplyAsync(() -> {
//            return 2;
//        }); 
//        future.thenAccept(r-> System.out.println(r+"hello"));
//        CompletableFuture<Integer> f1 = CompletableFuture.supplyAsync(() -> 10);
//        CompletableFuture<Integer> f2 = CompletableFuture.supplyAsync(() -> 20);
//
//        CompletableFuture<Integer> result = f1.thenCombine(f2, (a, b) -> a + b);
//        System.out.println(result.thenAccept(x-> System.out.println(x)));
        System.out.println("Main thread started");

        CompletableFuture<Integer> future = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(3000); // simulate long async task
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            return 42;
        });

        // Attach a thenAccept callback (non-blocking)
        future.thenAccept(result -> System.out.println("Async Result: " + result));
        future.join();

        System.out.println("Main thread finished");
    }


}
