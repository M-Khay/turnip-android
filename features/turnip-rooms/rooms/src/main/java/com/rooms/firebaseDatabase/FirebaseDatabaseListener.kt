package com.rooms.firebaseDatabase

import androidx.lifecycle.LiveData
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

object FirebaseDatabaseListener {

    val database = FirebaseDatabase.getInstance()

    fun <T> listenForChanges(path : String, liveData: LiveData<T>) {
        database.reference.root.child(path).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
            }

            override fun onCancelled(error: DatabaseError) {

            }
        })
    }
}