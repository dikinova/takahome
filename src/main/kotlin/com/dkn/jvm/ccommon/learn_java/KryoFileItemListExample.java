package com.dkn.jvm.ccommon.learn_java;

import com.dkn.jvm.bcommon.file.scan.SimpleFileItemJava;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

import java.io.*;
import java.util.ArrayList;

public class KryoFileItemListExample {
    public static void main(String[] args) {
        Kryo kryo = new Kryo();

        // 注册类型（可选，但推荐。注册顺序和ID要保持一致）
        kryo.register(ArrayList.class);
        kryo.register(Person.class);

        // 创建原始对象
        ArrayList<Person> list = new ArrayList<>();
        list.add(new Person("abc", 111));
        list.add(new Person("bbb", 222));
        list.add(new Person("ccc", 333));

        // 序列化
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Output output = new Output(baos);
        kryo.writeObject(output, list);
        output.close();

        byte[] bytes = baos.toByteArray();
        System.out.println("Serialized byte size: " + bytes.length);

        // 反序列化
        Input input = new Input(new ByteArrayInputStream(bytes));
        ArrayList<Person> restored = kryo.readObject(input, ArrayList.class);
        input.close();

        // 验证结果
        for (Person a : restored) {
            System.out.println("Restored value = " + a.name);
        }
    }

    public static void tofile(ArrayList<SimpleFileItemJava> vfis, OutputStream tf) throws Exception {
        Kryo kryo = new Kryo();
        // 注册类型（可选，但推荐。注册顺序和ID要保持一致）
        kryo.register(ArrayList.class);
        kryo.register(SimpleFileItemJava.class);
        kryo.register(byte[].class);
        kryo.register(File.class, new KryoFileSerializer());


        OutputStream baos = tf;// new FileOutputStream(tf);
        Output output = new Output(baos);
        kryo.writeObject(output, vfis);
        output.close();
        baos.close();
    }

    public static ArrayList<SimpleFileItemJava> fromfile(File tf) throws Exception {
        Kryo kryo = new Kryo();
        // 注册类型（可选，但推荐。注册顺序和ID要保持一致）
        kryo.register(ArrayList.class);
        kryo.register(SimpleFileItemJava.class);
        kryo.register(byte[].class);
        kryo.register(File.class, new KryoFileSerializer());


        // 反序列化
        Input input = new Input(new FileInputStream(tf));
        ArrayList<SimpleFileItemJava> restored = kryo.readObject(input, ArrayList.class);
        input.close();

        return restored;
    }
}
