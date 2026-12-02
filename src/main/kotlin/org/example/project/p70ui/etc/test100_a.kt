package org.example.project.p70ui.etc


fun test100() {

    fun faaa(): Int {
        var a = 1
        a?.takeIf { it != 0 }
            ?.let { return a }
            ?: return 0
    }

    assert(faaa() == 1)

    val ma = (0..10).map { it to it + 1 }.toMap()
    assert(0 in ma)

//    AT3.never()

}