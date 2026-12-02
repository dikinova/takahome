package com.dkn.jvm.ccommon.learn_java;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

public class KryoExample {
    public static void main(String[] args) {
        Kryo kryo = new Kryo();

        // 注册类（可选，但强烈推荐）
        kryo.register(Person.class);

        Person person = new Person("Alice", 25);

        // 序列化为字节数组
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Output output = new Output(baos);
        kryo.writeObject(output, person);
        output.close();

        byte[] bytes = baos.toByteArray();
        System.out.println("Serialized bytes length = " + bytes.length);

        // 反序列化回对象
        Input input = new Input(new ByteArrayInputStream(bytes));
        Person person2 = kryo.readObject(input, Person.class);
        input.close();

        System.out.println("Deserialized object = " + person2);
    }
}
