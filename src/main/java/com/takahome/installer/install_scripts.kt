package com.takahome.installer

object install_scripts {

    val step100_script_build_image: String
        get() {

            return InstallAppIfc.curr.fishFileStep100.readText()


        }


    val step120_script_start_container: String
        get() {

            return InstallAppIfc.curr.fishFileStep120.readText()


        }

}