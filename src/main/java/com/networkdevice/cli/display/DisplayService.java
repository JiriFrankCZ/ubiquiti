package com.networkdevice.cli.display;

import com.networkdevice.cli.Device;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DisplayService {

    public String formatDeviceList(List<Device> devices) {
        if (devices.isEmpty()) {
            return "📋 No devices registered";
        }
        
        var sb = new StringBuilder("📋 All devices:\n");
        devices.forEach(device -> 
            sb.append("  ").append(device).append("\n")
        );
        return sb.toString();
    }

    public String formatTopology(List<Device> rootDevices) {
        if (rootDevices.isEmpty()) {
            return "🌐 Network topology:\n  No root devices found";
        }
        
        var sb = new StringBuilder("🌐 Network topology:\n");
        rootDevices.forEach(root -> buildDeviceTreeString(root, sb, 0));
        return sb.toString();
    }

    public String formatTopologyFromDevice(String rootMac, Device rootDevice) {
        if (rootDevice == null) {
            return "🌐 Topology from " + rootMac + ":\n  ❌ Device not found: " + rootMac;
        }
        
        var sb = new StringBuilder("🌐 Topology from " + rootMac + ":\n");
        buildDeviceTreeString(rootDevice, sb, 0);
        return sb.toString();
    }

    private void buildDeviceTreeString(Device device, StringBuilder sb, int level) {
        var indent = "  ".repeat(level + 1);
        var connector = level == 0 ? "└── " : "├── ";
        var deviceInfo = device.getDeviceType().getIcon() + " " + 
                        device.getDeviceType() + " " + 
                        device.getMacAddress();
        
        sb.append(indent).append(connector).append(deviceInfo).append("\n");
        
        device.getChildren().forEach(child -> buildDeviceTreeString(child, sb, level + 1));
    }
}