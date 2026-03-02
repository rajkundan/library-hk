package com.rlsf.harikaushal.util;

import java.io.*;

public class Singleton implements Serializable{

    private static volatile Singleton instance;

    private  Singleton(){

    }
    public static Singleton getInstance(){
        if(instance==null){
            synchronized (Singleton.class){
                if(instance==null){
                    instance=new Singleton();
                }
            }
    }

       return  instance;
    }
    protected Object readResolve() {
        return instance;
    }


}
class Main
{
    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Singleton s1 = Singleton.getInstance();

        ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("obj.ser"));
        oos.writeObject(s1);

        ObjectInputStream ois = new ObjectInputStream(new FileInputStream("obj.ser"));
        Singleton s2 = (Singleton) ois.readObject();

        System.out.println(s1 == s2);
    }
}
