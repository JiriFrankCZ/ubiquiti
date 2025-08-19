package com.networkdevice.cli.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "network.device")
public class NetworkDeviceProperties {
    
    private boolean initializeDefaultData = true;
    
    private int maxDevicesPerUplink = 100;
    
    private int maxNetworkDepth = 10;
    
    private boolean enableMacNormalization = true;
}