package com.example.turnip_media_creator.view

import android.view.View

interface OnItemClickListenerWithMultipleData<T,R> {
    /**
     * Called when a view has been clicked.
     *
     * @param view The view that was clicked.
     * @param position The position that was clicked.
     * @param data The data that was clicked.
     * @param additionalData any additional data you want to send alongwith
     */
    fun onItemClick(view: View?, position: Int, data: T,additionalData:R?,additionalDataPosition: Int)
}