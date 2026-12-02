package com.dkn.jvm.ccommon.learn

import com.dkn.z_taka_etc1.p42etc.book.RandomNormalDisCfg
import org.apache.commons.math3.distribution.NormalDistribution

object RandomExample {
    @JvmStatic
    fun main(args: Array<String>) {
        val dist = NormalDistribution(1.5, 0.2) // 均值=1.5, 方差=0.2
        var value: Double
        do {
            value = dist.sample()
        } while (value < 1.0 || value > 2.0) // 截断到 [1,2]
        println(value)
    }

    fun random_double(mean: Double, sigma: Double, trim_min: Double, trim_max: Double): Double {
        val dist = NormalDistribution(mean, sigma) // 均值=1.5, 方差=0.2
        var value: Double
        do {
            value = dist.sample()
        } while (value !in trim_min..trim_max) // 截断到 [1,2]
        return value
    }

    fun random_double(cfg: RandomNormalDisCfg): Double {
        return random_double(
            mean = cfg.mean, sigma = cfg.sigma, trim_min = cfg.trim_min,
            trim_max = cfg.trim_max
        )
    }
}