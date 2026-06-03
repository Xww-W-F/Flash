package com.flashcampus.common.utils;

/**
 * 距离计算工具类
 */
public class DistanceUtil {

    private DistanceUtil() {}

    /** 地球半径（千米） */
    private static final double EARTH_RADIUS = 6371.0;

    /**
     * 计算两点之间的距离（千米）
     * 使用Haversine公式
     *
     * @param lat1 纬度1
     * @param lng1 经度1
     * @param lat2 纬度2
     * @param lng2 经度2
     * @return 距离（千米）
     */
    public static double calculate(double lat1, double lng1, double lat2, double lng2) {
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(radLat1) * Math.cos(radLat2)
                * Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }

    /**
     * 计算两点之间的距离（米）
     */
    public static double calculateInMeters(double lat1, double lng1, double lat2, double lng2) {
        return calculate(lat1, lng1, lat2, lng2) * 1000;
    }

    /**
     * 判断是否在指定范围内
     *
     * @param lat1     纬度1
     * @param lng1     经度1
     * @param lat2     纬度2
     * @param lng2     经度2
     * @param rangeKm  范围（千米）
     * @return 是否在范围内
     */
    public static boolean isInRange(double lat1, double lng1, double lat2, double lng2, double rangeKm) {
        return calculate(lat1, lng1, lat2, lng2) <= rangeKm;
    }

    /**
     * 格式化距离显示
     *
     * @param km 距离（千米）
     * @return 格式化后的距离字符串
     */
    public static String formatDistance(double km) {
        if (km < 1) {
            return String.format("%.0f米", km * 1000);
        } else {
            return String.format("%.1f公里", km);
        }
    }
}
