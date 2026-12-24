package com.example.photosorter.db_room

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DbViewModel(application: Application): AndroidViewModel(application){

    private val repository: DbRepository

    init {
        val dao = ProjectDb.getDB(application).getDao()
        repository = DbRepository(dao)
    }

    fun addSettings(section: Int,item: List<ButtonSettings>){
        viewModelScope.launch(Dispatchers.IO) {
            repository.addSettings(section,item)
        }
    }
    fun addSetting(item: ButtonSettings){
        viewModelScope.launch(Dispatchers.IO) {
            repository.addSetting(item)
        }
    }

    suspend fun readSettings(section:Int):List<ButtonSettings>{
        return withContext(Dispatchers.IO){
            repository.readSetting(section)
        }
    }

    fun updateSetting(item: ButtonSettings){
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateSetting(item)
        }
    }
    fun deleteSetting(item: ButtonSettings){
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSetting(item)
        }
    }

}