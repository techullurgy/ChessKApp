package com.techullurgy.chesskapp.core.data.store

/** Minimal synchronous string storage a platform entry point can provide so the login survives restarts. */
interface KeyValueStorage {
    fun get(key: String): String?
    fun put(key: String, value: String?)
}
