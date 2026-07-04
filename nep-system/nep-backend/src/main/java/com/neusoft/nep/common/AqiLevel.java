package com.neusoft.nep.common;

public enum AqiLevel {
    EXCELLENT(1, "一级", "优", 0, 50),
    GOOD(2, "二级", "良", 51, 100),
    LIGHT_POLLUTION(3, "三级", "轻度污染", 101, 150),
    MODERATE_POLLUTION(4, "四级", "中度污染", 151, 200),
    HEAVY_POLLUTION(5, "五级", "重度污染", 201, 300),
    SEVERE_POLLUTION(6, "六级", "严重污染", 301, Integer.MAX_VALUE);

    private final int code;
    private final String levelName;
    private final String label;
    private final int minAqi;
    private final int maxAqi;

    AqiLevel(int code, String levelName, String label, int minAqi, int maxAqi) {
        this.code = code;
        this.levelName = levelName;
        this.label = label;
        this.minAqi = minAqi;
        this.maxAqi = maxAqi;
    }

    public int getCode() {
        return code;
    }

    public String getLevelName() {
        return levelName;
    }

    public String getLabel() {
        return label;
    }

    public int getMinAqi() {
        return minAqi;
    }

    public int getMaxAqi() {
        return maxAqi;
    }

    public boolean isExceeded() {
        return code > EXCELLENT.code;
    }

    public static AqiLevel fromAqi(int aqi) {
        for (AqiLevel level : values()) {
            if (aqi >= level.minAqi && aqi <= level.maxAqi) {
                return level;
            }
        }
        return SEVERE_POLLUTION;
    }
}
