package com.rlsf.harikaushal.util;

public class StringBuildAndBuff {
    public static void main(String[] args) {
        StringBuilder sb = new StringBuilder();
        for(int i=0; i<20; i++){
            sb.append(i); // fast
            System.out.println(sb.toString());
        }

// Using StringBuffer in multi-threaded
        StringBuffer sbf = new StringBuffer();
        Runnable task = () -> {
            for(int i=0; i<20; i++){
                sbf.append(i);
                System.out.println(sbf.toString());// thread-safe
            }
        };
        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
       // t2.start();
       // t1.start();
      //  t2.start();
    }
}
