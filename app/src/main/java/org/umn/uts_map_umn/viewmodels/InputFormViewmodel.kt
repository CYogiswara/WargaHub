package org.umn.uts_map_umn.viewmodels

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class InputFormViewmodel: ViewModel(){
    // Form States - Tersimpan aman dari rotasi layar
    var title by mutableStateOf("")
    var location by mutableStateOf("")
    var description by mutableStateOf("")
    var selectedTags by mutableStateOf(listOf("Traffic"))

    // UI States
    var isLoading by mutableStateOf(false)

    // Handler untuk menambah/menghapus Tag
    fun toggleTag(tag: String) {
        selectedTags = if (selectedTags.contains(tag)) {
            selectedTags - tag
        } else {
            selectedTags + tag
        }
    }
}