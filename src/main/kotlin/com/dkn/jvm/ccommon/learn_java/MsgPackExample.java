package com.dkn.jvm.ccommon.learn_java;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.msgpack.jackson.dataformat.MessagePackFactory;

import java.util.ArrayList;

public class MsgPackExample {
    /*
    java msgpack如何对 ArrayList<AtomicLong>进行序列化和反序列化

     */
    public static void main(String[] args) throws Exception {
        ObjectMapper msgpackMapper = new ObjectMapper(new MessagePackFactory());

        User user = new User("Alice", 25);
        ArrayList<User> all = new ArrayList();
        all.add(user);

        // 序列化
        byte[] bytes = msgpackMapper.writeValueAsBytes(all);


        // 反序列化
        ArrayList<User> user2 = (ArrayList<User>) msgpackMapper.readValue(bytes, ArrayList.class);

        System.out.println(user2.get(0).getName()); // Alice
    }
}
