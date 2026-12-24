package com.example.photosorter.db_room

class DbRepository(private val dao: DaoDb) {

    suspend fun addSettings(section: Int,settings:List<ButtonSettings>){
        dao.addSettings(section,settings)
    }
    suspend fun addSetting(setting:ButtonSettings){
        dao.addSetting(setting)
    }
    fun readSetting(section:Int):List<ButtonSettings>{
        return dao.readSettings(section)
    }
    suspend fun updateSetting(settings:ButtonSettings){
        dao.updateSetting(settings)
    }
    suspend fun deleteSetting(settings:ButtonSettings){
        dao.deleteSetting(settings)
    }

}