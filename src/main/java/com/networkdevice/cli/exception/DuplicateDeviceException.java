package com.networkdevice.cli.exception;

public class DuplicateDeviceException extends RuntimeException {
    public DuplicateDeviceException(String macAddress) {
        super("Device with MAC address '%s' already exists in the network. Please use a different MAC address or remove the existing device first.".formatted(macAddress));
    }
}