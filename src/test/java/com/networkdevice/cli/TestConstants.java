package com.networkdevice.cli;

import lombok.experimental.UtilityClass;

@UtilityClass
public final class TestConstants {
    
    public static final class MacAddresses {
        public static final String GATEWAY_MAC = "aa:bb:cc:dd:ee:01";
        public static final String SWITCH_MAC = "aa:bb:cc:dd:ee:02";
        public static final String SWITCH_MAC_2 = "aa:bb:cc:dd:ee:03";
        public static final String ACCESS_POINT_MAC = "aa:bb:cc:dd:ee:04";
        public static final String NONEXISTENT_MAC = "nonexistent";
    }
    
    public static final class Messages {
        public static final String DEVICE_REGISTERED = "✓ Device registered";
        public static final String DEVICE_FOUND = "✓ Found";
        public static final String DEVICE_NOT_FOUND = "❌ Device not found";
        public static final String ALL_DEVICES_CLEARED = "🗑️ All devices cleared";
        public static final String NO_DEVICES_REGISTERED = "No devices registered";
        public static final String ERROR_PREFIX = "❌ ";
    }
}