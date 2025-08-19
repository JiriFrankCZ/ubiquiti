package com.networkdevice.cli;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DeviceType {
    GATEWAY(1, "🌐"),
    SWITCH(2, "🔀"),
    ACCESS_POINT(3, "📡");

    private final int order;
    private final String icon;
}