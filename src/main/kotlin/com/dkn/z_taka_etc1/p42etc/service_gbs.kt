package com.dkn.z_taka_etc1.p42etc

import com.google.inject.Injector


interface IGService {
    val injector: Injector
    val fileservice
        get() :IFilesService {
            return injector.getInstance(IFilesService::class.java)

        }

    val api_service get() = injector.getInstance(IWebApiService::class.java)


}

lateinit var gbs: IGService