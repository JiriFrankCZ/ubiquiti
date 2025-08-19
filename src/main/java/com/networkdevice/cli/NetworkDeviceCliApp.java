package com.networkdevice.cli;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.shell.command.annotation.CommandScan;

@CommandScan
@SpringBootApplication
public class NetworkDeviceCliApp {
    public static void main(String[] args) {
        SpringApplication.run(NetworkDeviceCliApp.class, args);
    }
}