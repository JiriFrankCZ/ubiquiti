package com.networkdevice.cli;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@RequiredArgsConstructor
public class Device {
    private final DeviceType deviceType;
    private final String macAddress;
    
    @Setter(AccessLevel.PRIVATE)
    private Device parent;

    private final Set<Device> children = new HashSet<>();

    public void addChild(Device child) {
        children.add(child);
        child.setParent(this);
    }

    @Override
    public String toString() {
        return deviceType.getIcon() + " " + deviceType + " " + macAddress;
    }
}