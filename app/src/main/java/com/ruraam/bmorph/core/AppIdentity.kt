package com.ruraam.bmorph.core

/**
 * Identity constants that are independent of the Android runtime and can be asserted in
 * local unit tests. Build-time values remain in Gradle and BuildConfig.
 */
object AppIdentity {
    const val APPLICATION_ID = "com.ruraam.bmorph"
    const val MIN_SDK = 31
    const val TARGET_SDK = 37
    const val PHASE = 0
    const val LICENSE = "GPL-3.0-only"
}
