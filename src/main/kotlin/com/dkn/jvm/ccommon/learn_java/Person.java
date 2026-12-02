package com.dkn.jvm.ccommon.learn_java;

import java.io.Serializable;

public class Person implements Serializable {
    public String name;
    private int age;

    // 必须要有无参构造函数（Kryo反序列化需要）
    public Person() {
    }

    public Person(String name, int age) {
        this.name = name;
        this.age = age;
    }

    @Override
    public String toString() {
        return "Person{name='" + name + "', age=" + age + "}";
    }
}
