package com.example.turnip_media_creator.view

public interface ItemClickListener<T> {
    fun onItemClick(data : T, index : Int)

    fun removeItem(data: T, index: Int)
}