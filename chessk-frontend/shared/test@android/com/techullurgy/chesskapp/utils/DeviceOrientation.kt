package com.techullurgy.chesskapp.utils

enum class DeviceOrientation(val orientation: String) {
    PORTRAIT("port"), LANDSCAPE("land");

    fun asAndroidQualifier(): String = "+$orientation"
}