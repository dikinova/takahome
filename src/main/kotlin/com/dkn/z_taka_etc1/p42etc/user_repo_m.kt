@file:Suppress("RemoveCurlyBracesFromTemplate")

package com.dkn.z_taka_etc1.p42etc

import org.tomlj.Toml
import org.tomlj.TomlParseError
import org.tomlj.TomlParseResult
import java.util.function.Consumer


fun parse_toml(tomlstr: String): TomlParseResult {
    val result: TomlParseResult = Toml.parse(tomlstr)
    result.errors().forEach(Consumer { error: TomlParseError -> System.err.println(error.toString()) })
    assert(result.errors().isEmpty())
    return result
}
