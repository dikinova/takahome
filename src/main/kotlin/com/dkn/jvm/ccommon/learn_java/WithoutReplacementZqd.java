package com.dkn.jvm.ccommon.learn_java;

import org.apache.commons.math3.distribution.EnumeratedDistribution;
import org.apache.commons.math3.util.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WithoutReplacementZqd {
    public static List<String> shuffle_weighted_zqd(List<Pair<String, Double>> data) {
        /*
        这是有权重的无放回随机抽样。符合要求。
         */
        // 初始权重
        Map<String, Double> initialWeights = new HashMap<>();

        for (var e : data) {
            initialWeights.put(e.getFirst(), e.getSecond());

        }

//        initialWeights.put("A", 1.0);
//        initialWeights.put("B", 2.0);
//        initialWeights.put("C", 3.0);
//        initialWeights.put("D", 4.0);
//        initialWeights.put("E", 5.0);

        // 模拟无放回选择
        List<String> selectedItems = new ArrayList<>();
        Map<String, Double> currentWeights = new HashMap<>(initialWeights);

        int selections = data.size(); // 选择3个不同的元素

        for (int i = 0; i < selections; i++) {
            if (currentWeights.isEmpty()) break;

            // 创建当前权重分布
            List<Pair<String, Double>> currentPairs = new ArrayList<>();
            for (Map.Entry<String, Double> entry : currentWeights.entrySet()) {
                currentPairs.add(new Pair<>(entry.getKey(), entry.getValue()));
            }

            EnumeratedDistribution<String> currentDistribution =
                    new EnumeratedDistribution<>(currentPairs);

            // 选择一个元素
            String selected = currentDistribution.sample();
            selectedItems.add(selected);

            // 移除已选择的元素
            currentWeights.remove(selected);
        }

//        System.out.println("无放回选择结果: " + selectedItems);

        return selectedItems;
    }
}