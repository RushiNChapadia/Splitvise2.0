package com.code4galaxy.splitvise.notes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class NotesViewModel : ViewModel(){
    private val db = FirebaseDatabase.getInstance().getReference("notes")
    var notes by mutableStateOf(emptyList<Note>())
        private set
    init {
        db.addValueEventListener(object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Note>()
                for (noteSnapshot in snapshot.children){
                    val note = noteSnapshot.getValue(Note::class.java)
                    note?.let { list.add(it) }
                }
                notes = list
            }

            override fun onCancelled(error: DatabaseError) {
            }
        })
    }

    fun addNote(title: String, content: String){
        val id = db.push().key?:return
        val note = Note(id, title, content)
        db.child(id).setValue(note)
    }

    fun updateNote(note: Note){
        db.child(note.id).setValue(note)
    }

    fun deleteNote(note: Note){
        db.child(note.id).removeValue()
    }
}