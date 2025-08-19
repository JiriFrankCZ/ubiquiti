package com.networkdevice.cli;

import com.networkdevice.cli.display.DisplayService;
import com.networkdevice.cli.exception.DeviceNotFoundException;
import com.networkdevice.cli.exception.DuplicateDeviceException;
import com.networkdevice.cli.validation.MacAddress;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.shell.command.annotation.Command;
import org.springframework.shell.command.annotation.Option;
import org.springframework.stereotype.Component;
import jakarta.validation.constraints.NotBlank;

@Command
@RequiredArgsConstructor
public class DeviceCommands {

    private final DeviceService deviceService;
    private final DisplayService displayService;

    @Command(command = "register-device", description = "Register a network device to the deployment")
    public String registerDevice(
            @Option(description = "Device type (GATEWAY, SWITCH, ACCESS_POINT)", required = true) @NotNull DeviceType type,
            @Option(description = "MAC address of the device (e.g. aa:bb:cc:dd:ee:ff)", required = true) @NotBlank @MacAddress String mac,
            @Option(description = "MAC address of uplink device (optional)", defaultValue = "") @MacAddress String uplink) {
        
        var uplinkMac = uplink.isBlank() ? null : uplink;
        deviceService.registerDevice(type, mac, uplinkMac);
        
        return "✓ Device registered: " + type.getIcon() + " " + type + " " + mac;
    }

    @Command(command = "list-devices", description = "List all registered devices sorted by type")
    public String listDevices() {
        var devices = deviceService.getAllDevices();
        return displayService.formatDeviceList(devices);
    }

    @Command(command = "find-device", description = "Find device by MAC address")
    public String findDevice(@Option(description = "MAC address to search for", required = true) @NotBlank @MacAddress String mac) {
        var device = deviceService.getDeviceByMac(mac);
        return device != null 
                ? "✓ Found: " + device
                : "❌ Device not found: " + mac;
    }

    @Command(command = "show-topology", description = "Show complete network topology as tree structure")
    public String showTopology() {
        var roots = deviceService.getRootDevices();
        return displayService.formatTopology(roots);
    }

    @Command(command = "show-topology-from", description = "Show network topology starting from specific device")
    public String showTopologyFrom(@Option(description = "MAC address of root device", required = true) @NotBlank @MacAddress String mac) {
        var device = deviceService.getDeviceByMac(mac);
        return displayService.formatTopologyFromDevice(mac, device);
    }

    @Command(command = "clear", description = "Clear all registered devices")
    public String clearDevices() {
        deviceService.clearAllDevices();
        return "🗑️ All devices cleared";
    }
}