package rs.edu.raf.rma.core.auth

actual fun currentEpochSeconds(): Long = System.currentTimeMillis() / 1000L
