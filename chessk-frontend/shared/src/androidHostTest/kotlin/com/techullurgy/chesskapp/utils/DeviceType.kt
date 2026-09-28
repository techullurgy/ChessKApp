package com.techullurgy.chesskapp.utils


enum class DeviceType(val width: Int, val height: Int) {

    PHONE(411, 891),
    FOLDABLE(673, 841),
    TABLET(800, 1280),
    DESKTOP(1920, 1080);

    fun asAndroidQualifier(): String = "+w${width}dp-h${height}dp"
}