package gg.turnip.performance.monitoring.exceptions

import java.lang.RuntimeException

class TraceNotCreated(val name: String) : RuntimeException("Trace $name not created yet.")