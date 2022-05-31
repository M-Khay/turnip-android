package gg.turnip.android.util

import java.util.concurrent.ConcurrentHashMap

/**
 * Temp map to hold all the modules API instance.
 * Need to replace this with
 * dagger so that we can access module API from other module
 */
object App {
    private val apis: ConcurrentHashMap<Class<*>, Any> = ConcurrentHashMap()

    fun <ApiType>setUpModuleAPI(apiClass: Class<ApiType>, obj: Any) {
        apis.put(apiClass, obj)
    }

    fun <ApiType>getAPI(apiClass: Class<ApiType>): ApiType? {
        return apis[apiClass] as? ApiType
    }
}