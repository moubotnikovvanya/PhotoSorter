package com.example.photosorter.db_room

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DbViewModel(application: Application): AndroidViewModel(application){

    private val repository: DbRepository

    init {
        val dao = ProjectDb.getDB(application).getDao()
        repository = DbRepository(dao)
    }

    fun addSettings(item: List<ButtonSettings>){
        viewModelScope.launch(Dispatchers.IO) {
            repository.addSettings(item)
        }
    }

    fun readSettings():List<ButtonSettings>{
        return repository.readSetting()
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