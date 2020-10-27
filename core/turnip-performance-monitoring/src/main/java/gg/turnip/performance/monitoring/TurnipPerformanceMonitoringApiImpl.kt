package gg.turnip.performance.monitoring

import com.google.firebase.perf.FirebasePerformance
import com.google.firebase.perf.metrics.Trace
import gg.turnip.performance.monitoring.exceptions.TraceNotCreated

class TurnipPerformanceMonitoringApiImpl : TurnipPerformanceMonitoringApi {
    private val map = mutableMapOf<String, Trace>()

    override fun createTrace(traceId: String) {
        val trace = FirebasePerformance.getInstance().newTrace(traceId)
        map[traceId] = trace
    }

    override fun startTrace(traceId: String) {
        map[traceId]?.let {
            it.start()
        } ?: throw TraceNotCreated(traceId)
    }

    override fun stopTrace(traceId: String) {
        map[traceId]?.let {
            it.stop()
        } ?: throw TraceNotCreated(traceId)
    }

    override fun addAttribute(traceId: String, attributeKey: String, attributeValue: String) {
        map[traceId]?.let {
            it.putAttribute(attributeKey, attributeValue)
        } ?: throw TraceNotCreated(traceId)
    }
}