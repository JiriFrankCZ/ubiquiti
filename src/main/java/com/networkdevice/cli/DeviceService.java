package com.networkdevice.cli;

import com.networkdevice.cli.config.NetworkDeviceProperties;
import com.networkdevice.cli.exception.DeviceNotFoundException;
import com.networkdevice.cli.exception.DuplicateDeviceException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final NetworkDeviceProperties properties;
    private final Map<String, Device> devices = new HashMap<>();

    @PostConstruct
    public void init() {
        if (properties.isInitializeDefaultData()) {
            initializeDefaultDevices();
        }
    }

    private void initializeDefaultDevices() {
        // Gateway (root)
        registerDevice(DeviceType.GATEWAY, "aa:bb:cc:dd:ee:01", null);

        // Switches connected to gateway
        registerDevice(DeviceType.SWITCH, "aa:bb:cc:dd:ee:02", "aa:bb:cc:dd:ee:01");
        registerDevice(DeviceType.SWITCH, "aa:bb:cc:dd:ee:03", "aa:bb:cc:dd:ee:01");

        // Access points connected to switches
        registerDevice(DeviceType.ACCESS_POINT, "aa:bb:cc:dd:ee:04", "aa:bb:cc:dd:ee:02");
        registerDevice(DeviceType.ACCESS_POINT, "aa:bb:cc:dd:ee:05", "aa:bb:cc:dd:ee:02");
        registerDevice(DeviceType.ACCESS_POINT, "aa:bb:cc:dd:ee:06", "aa:bb:cc:dd:ee:03");
    }

    public void clearAllDevices() {
        devices.clear();
    }

    public void registerDevice(DeviceType deviceType, String macAddress, String uplinkMacAddress) {
        String normalizedMac = normalizeMacAddress(macAddress);
        String normalizedUplinkMac = uplinkMacAddress != null ? normalizeMacAddress(uplinkMacAddress) : null;
        
        validateDeviceDoesNotExist(normalizedMac);
        validateParentExists(normalizedUplinkMac);

        var device = new Device(deviceType, normalizedMac);
        devices.put(normalizedMac, device);

        if (normalizedUplinkMac != null) {
            devices.get(normalizedUplinkMac).addChild(device);
        }
    }

    private void validateDeviceDoesNotExist(String macAddress) {
        if (devices.containsKey(macAddress)) {
            throw new DuplicateDeviceException(macAddress);
        }
    }

    private void validateParentExists(String parentMacAddress) {
        if (parentMacAddress != null && !devices.containsKey(parentMacAddress)) {
            throw new DeviceNotFoundException(parentMacAddress);
        }
    }

    public List<Device> getAllDevices() {
        return devices.values()
                .stream()
                .sorted(Comparator.comparing(device -> device.getDeviceType().getOrder()))
                .toList();
    }

    public Device getDeviceByMac(String macAddress) {
        String normalizedMac = normalizeMacAddress(macAddress);
        return devices.get(normalizedMac);
    }
    
    private String normalizeMacAddress(String mac) {
        if (mac == null || mac.isBlank()) {
            return mac;
        }
        return mac.toLowerCase().replace("-", ":");
    }

    public List<Device> getRootDevices() {
        return devices.values()
                .stream()
                .filter(device -> device.getParent() == null)
                .toList();
    }
}