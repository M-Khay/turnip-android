package com.rooms.service.event

import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.subjects.BehaviorSubject


object RoomRxBus {

    private val publisher = BehaviorSubject.create<Any>()

    fun publish(event: Any) {
        publisher.onNext(event)
    }

    // Using ofType we filter only events that match that class type
    fun <T> listen(eventType: Class<T>): Observable<T> = publisher.ofType(eventType)

    fun getLatestValue() : Any {
        return publisher.value?: ""
    }
}