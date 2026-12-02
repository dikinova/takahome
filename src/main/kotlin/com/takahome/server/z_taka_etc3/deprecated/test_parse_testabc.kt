package com.takahome.server.z_taka_etc3.deprecated

import com.dkn.jvm.ytbtool.parse_map_from_dirlike_name

fun test_parse_testabc() {
    assert(parse_map_from_dirlike_name("abc")["abc"] == null)
    assert(parse_map_from_dirlike_name("abc-def")["abc"] == "def")
    assert(parse_map_from_dirlike_name("abc-def_x-y")["x"] == "y")
    assert(parse_map_from_dirlike_name("abc-def_x-")["x"] == "")
    assert(parse_map_from_dirlike_name("abc-def_x")["x"] == null)
}