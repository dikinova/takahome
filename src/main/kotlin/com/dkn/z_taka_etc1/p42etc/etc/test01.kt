package com.dkn.z_taka_etc1.p42etc.etc


class CA {

    var _id: Long = 0

    @Synchronized
    fun update(n: Long) {
        _id = n
    }

    val id get() = _id


}

/*
kotlin代码。对于CA类的某个实例ca，在多线程应用中, 如果线程ta调用update更新id字段之后，另外一个线程tb调用ca.id属性,能否获得新的数值？
 */