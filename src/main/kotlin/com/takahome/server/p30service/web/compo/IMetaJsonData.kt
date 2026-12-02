package com.takahome.server.p30service.web.compo

import com.dkn.jvm.ytbtool.YtbIdSimple
import com.dkn.jvm.ytbtool.YtbMetaJson
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc
import com.takahome.server.p30service.pgsql.PgSqlRepoIfc.Companion.curr_dsl
import generated.jooq.tables.references.FSCTT

interface IMetaJsonData {

    fun metaJsonOfYvid(yvid: YtbIdSimple): YtbMetaJson?


    companion object{

        val _defualt:IMetaJsonData by lazy {

            object : IMetaJsonData {
                override fun metaJsonOfYvid(yvid: YtbIdSimple): YtbMetaJson? {

                    val pgrepo = PgSqlRepoIfc.curr

                    pgrepo.curr_dsl()
                        .selectFrom(FSCTT)
                    .where(FSCTT.YTBID.eq(yvid.id))


                    return null

                }
            }

        }
    }

}