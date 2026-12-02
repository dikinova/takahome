package com.dkn.jvm.ccommon.learn_java;

//import com.github.houbb.opencc4j.OpenCC;

import com.github.houbb.opencc4j.util.ZhConverterUtil;

public class OpenCCExampleZqd {

    public static String traditionalToSimplified(String a) {
        String result = ZhConverterUtil.toSimple(a);
        return result;
    }


    public static void main(String[] args) {

        String original = "生命不息，奮鬥不止";
        String result = ZhConverterUtil.toSimple(original);
//        Assert.assertEquals("生命不息，奋斗不止", result);

    }
}
