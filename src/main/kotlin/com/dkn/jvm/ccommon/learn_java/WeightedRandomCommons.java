package com.dkn.jvm.ccommon.learn_java;

import org.apache.commons.math3.distribution.EnumeratedDistribution;
import org.apache.commons.math3.util.Pair;

import java.util.Arrays;
import java.util.List;

/*
在 Java 中，根据不同的概率权重随机选择元素有多种实现方式。以下是几种常用的方法：

1. 使用 Apache Commons Math3（推荐）

 */
public class WeightedRandomCommons {
    public static void main(String[] args) {
        List<String> items = Arrays.asList("A", "B", "C", "D");
        List<Double> weights = Arrays.asList(1.0, 2.0, 3.0, 4.0); // 权重比例

        // 创建概率分布
        List<Pair<String, Double>> itemWeights = Arrays.asList(
                new Pair<>("A", 1.0),
                new Pair<>("B", 2.0),
                new Pair<>("C", 3.0),
                new Pair<>("D", 4.0)
        );

        EnumeratedDistribution<String> distribution =
                new EnumeratedDistribution<>(itemWeights);

        // 随机选择
        String selected = distribution.sample();
        System.out.println("Selected: " + selected);

        // 批量选择
        for (int i = 0; i < 10; i++) {
            System.out.println("Selection " + (i + 1) + ": " + distribution.sample());
        }
    }
}