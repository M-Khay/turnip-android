package gg.turnip.performance.monitoring

interface TurnipPerformanceMonitoringApi {

    companion object {
        const val STREAM_TRACE: String = "stream_trace"
    }

    fun createTrace(traceId: String)

    fun startTrace(traceId: String)

    fun stopTrace(traceId: String)

    fun addAttribute(traceId: String, attributeKey: String, attributeValue: String)

}