package com.dkn.jvm.ccommon.learn_java;

public class User {
    private String name;
    private int age;

    // 默认构造器
    public User() {
    }

    public User(String name, int age) {
        this.name = name;
        this.age = age;
    }

    // getter/setter
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }
}
