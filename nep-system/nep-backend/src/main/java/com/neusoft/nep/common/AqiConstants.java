package com.neusoft.nep.common;

public final class AqiConstants {

    public static final int EXCEEDED_AQI_THRESHOLD = 50;

    private AqiConstants() {
    }

    public static boolean isExceeded(int aqi) {
        return aqi > EXCEEDED_AQI_THRESHOLD;
    }
}
