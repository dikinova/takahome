package com.dkn.jvm.bcommon.etc;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class DateTimeUtils {
    
    public static LocalDateTime epochMillisToLocalDateTime(long epochMilliseconds) {
        return Instant.ofEpochMilli(epochMilliseconds)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }
    
    public static LocalDateTime epochMillisToLocalDateTime(long epochMilliseconds, ZoneId zoneId) {
        return Instant.ofEpochMilli(epochMilliseconds)
                .atZone(zoneId)
                .toLocalDateTime();
    }
    
    // Usage example
    public static void main(String[] args) {
        long epochMillis = 1704067200123L;
        
        LocalDateTime dateTime1 = epochMillisToLocalDateTime(epochMillis);
        LocalDateTime dateTime2 = epochMillisToLocalDateTime(epochMillis, ZoneId.of("UTC"));
        
        System.out.println("System Default: " + dateTime1);
        System.out.println("UTC: " + dateTime2);

        /*

        System Default: 2024-01-01T08:00:00.123
UTC: 2024-01-01T00:00:00.123
         */
    }
}