package com.networkdevice.cli.exception;

public class DeviceNotFoundException extends RuntimeException {
    public DeviceNotFoundException(String macAddress) {
        super("Uplink device with MAC address '%s' was not found in the network. Please register the uplink device first or check the MAC address format.".formatted(macAddress));
    }
}