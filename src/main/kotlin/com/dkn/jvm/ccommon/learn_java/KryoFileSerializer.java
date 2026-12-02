package com.dkn.jvm.ccommon.learn_java;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

import java.io.File;

public class KryoFileSerializer extends Serializer<File> {
    @Override
    public void write(Kryo kryo, Output output, File file) {
        output.writeString(file.getPath());
    }

    @Override
    public File read(Kryo kryo, Input input, Class<? extends File> type) {
        return new File(input.readString());
    }
}