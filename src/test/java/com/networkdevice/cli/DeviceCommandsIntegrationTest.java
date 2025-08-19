package com.networkdevice.cli;

import com.networkdevice.cli.exception.DeviceNotFoundException;
import com.networkdevice.cli.exception.DuplicateDeviceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static com.networkdevice.cli.TestConstants.MacAddresses.ACCESS_POINT_MAC;
import static com.networkdevice.cli.TestConstants.MacAddresses.GATEWAY_MAC;
import static com.networkdevice.cli.TestConstants.MacAddresses.NONEXISTENT_MAC;
import static com.networkdevice.cli.TestConstants.MacAddresses.SWITCH_MAC;
import static com.networkdevice.cli.TestConstants.Messages.ALL_DEVICES_CLEARED;
import static com.networkdevice.cli.TestConstants.Messages.DEVICE_FOUND;
import static com.networkdevice.cli.TestConstants.Messages.DEVICE_NOT_FOUND;
import static com.networkdevice.cli.TestConstants.Messages.DEVICE_REGISTERED;
import static com.networkdevice.cli.TestConstants.Messages.NO_DEVICES_REGISTERED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.shell.interactive.enabled=false",
                "spring.shell.noninteractive.enabled=false"
        }
)
class DeviceCommandsIntegrationTest {

    @Autowired
    private DeviceCommands deviceCommands;

    @Autowired
    private DeviceService deviceService;

    @BeforeEach
    void setUp() {
        deviceService.clearAllDevices();
    }

    @Nested
    class DeviceRegistration {

        @Test
        void shouldRegisterDeviceSuccessfully() {
            var result = deviceCommands.registerDevice(DeviceType.GATEWAY, GATEWAY_MAC, "");

            assertThat(result)
                    .contains(DEVICE_REGISTERED)
                    .contains("GATEWAY")
                    .contains(GATEWAY_MAC);

            var device = deviceService.getDeviceByMac(GATEWAY_MAC);

            assertThat(device)
                    .isNotNull()
                    .extracting(Device::getDeviceType, Device::getMacAddress)
                    .containsExactly(DeviceType.GATEWAY, GATEWAY_MAC);
        }

        @Test
        void shouldRegisterDeviceWithUplink() {
            var gatewayResult = deviceCommands.registerDevice(DeviceType.GATEWAY, GATEWAY_MAC, "");
            var switchResult = deviceCommands.registerDevice(DeviceType.SWITCH, SWITCH_MAC, GATEWAY_MAC);

            assertThat(gatewayResult)
                    .contains(DEVICE_REGISTERED)
                    .contains("GATEWAY");

            assertThat(switchResult)
                    .contains(DEVICE_REGISTERED)
                    .contains("SWITCH");

            var switchDevice = deviceService.getDeviceByMac(SWITCH_MAC);
            var gatewayDevice = deviceService.getDeviceByMac(GATEWAY_MAC);

            assertThat(switchDevice)
                    .isNotNull()
                    .extracting(Device::getDeviceType, Device::getMacAddress)
                    .containsExactly(DeviceType.SWITCH, SWITCH_MAC);

            assertThat(switchDevice.getParent()).isEqualTo(gatewayDevice);
            assertThat(gatewayDevice.getChildren()).contains(switchDevice);
        }

        @Test
        void shouldFailWhenRegisteringDuplicateDevice() {
            deviceCommands.registerDevice(DeviceType.GATEWAY, GATEWAY_MAC, "");

            assertThatThrownBy(() -> deviceCommands.registerDevice(DeviceType.SWITCH, GATEWAY_MAC, ""))
                    .isInstanceOf(DuplicateDeviceException.class)
                    .hasMessageContaining("already exists")
                    .hasMessageContaining(GATEWAY_MAC);
        }

        @Test
        void shouldFailWhenUplinkNotFound() {
            assertThatThrownBy(() -> deviceCommands.registerDevice(DeviceType.SWITCH, SWITCH_MAC, NONEXISTENT_MAC))
                    .isInstanceOf(DeviceNotFoundException.class)
                    .hasMessageContaining("not found")
                    .hasMessageContaining(NONEXISTENT_MAC);
        }
    }

    @Nested
    class DeviceListing {

        @Test
        void shouldListDevicesWhenEmpty() {
            var result = deviceCommands.listDevices();
            assertThat(result).contains(NO_DEVICES_REGISTERED);
        }

        @Test
        void shouldListRegisteredDevices() {
            deviceCommands.registerDevice(DeviceType.GATEWAY, GATEWAY_MAC, "");
            deviceCommands.registerDevice(DeviceType.SWITCH, SWITCH_MAC, GATEWAY_MAC);

            var result = deviceCommands.listDevices();

            assertThat(result)
                    .contains("GATEWAY")
                    .contains("SWITCH")
                    .contains(GATEWAY_MAC)
                    .contains(SWITCH_MAC);

            var devices = deviceService.getAllDevices();

            assertThat(devices)
                    .hasSize(2)
                    .extracting(Device::getDeviceType, Device::getMacAddress)
                    .containsExactly(
                            tuple(DeviceType.GATEWAY, GATEWAY_MAC),
                            tuple(DeviceType.SWITCH, SWITCH_MAC)
                    );
        }
    }

    @Nested
    class DeviceSearch {

        @Test
        void shouldFindExistingDevice() {
            deviceCommands.registerDevice(DeviceType.GATEWAY, GATEWAY_MAC, "");

            var result = deviceCommands.findDevice(GATEWAY_MAC);

            assertThat(result)
                    .contains(DEVICE_FOUND)
                    .contains("GATEWAY")
                    .contains(GATEWAY_MAC);

            var device = deviceService.getDeviceByMac(GATEWAY_MAC);

            assertThat(device)
                    .isNotNull()
                    .extracting(Device::getDeviceType, Device::getMacAddress)
                    .containsExactly(DeviceType.GATEWAY, GATEWAY_MAC);
        }

        @Test
        void shouldNotFindNonExistentDevice() {
            var result = deviceCommands.findDevice(NONEXISTENT_MAC);

            assertThat(result)
                    .contains(DEVICE_NOT_FOUND)
                    .contains(NONEXISTENT_MAC);
        }
    }

    @Nested
    class TopologyDisplay {

        @Test
        void shouldShowTopology() {
            deviceCommands.registerDevice(DeviceType.GATEWAY, GATEWAY_MAC, "");
            deviceCommands.registerDevice(DeviceType.SWITCH, SWITCH_MAC, GATEWAY_MAC);

            var result = deviceCommands.showTopology();

            assertThat(result)
                    .contains("GATEWAY")
                    .contains("SWITCH")
                    .contains(GATEWAY_MAC)
                    .contains(SWITCH_MAC);

            var rootDevices = deviceService.getRootDevices();
            assertThat(rootDevices).hasSize(1);

            var gatewayDevice = rootDevices.get(0);
            assertThat(gatewayDevice)
                    .extracting(Device::getDeviceType, Device::getMacAddress)
                    .containsExactly(DeviceType.GATEWAY, GATEWAY_MAC);

            assertThat(gatewayDevice.getChildren())
                    .hasSize(1)
                    .first()
                    .extracting(Device::getDeviceType, Device::getMacAddress)
                    .containsExactly(DeviceType.SWITCH, SWITCH_MAC);
        }

        @Test
        void shouldShowTopologyFromSpecificDevice() {
            deviceCommands.registerDevice(DeviceType.GATEWAY, GATEWAY_MAC, "");

            var result = deviceCommands.showTopologyFrom(GATEWAY_MAC);

            assertThat(result)
                    .contains("GATEWAY")
                    .contains(GATEWAY_MAC);

            var device = deviceService.getDeviceByMac(GATEWAY_MAC);

            assertThat(device)
                    .isNotNull()
                    .extracting(Device::getDeviceType, Device::getMacAddress)
                    .containsExactly(DeviceType.GATEWAY, GATEWAY_MAC);

            assertThat(device.getChildren()).isEmpty();
        }
    }

    @Nested
    class DeviceManagement {

        @Test
        void shouldClearAllDevices() {
            deviceCommands.registerDevice(DeviceType.GATEWAY, GATEWAY_MAC, "");
            assertThat(deviceService.getAllDevices()).hasSize(1);

            var result = deviceCommands.clearDevices();

            assertThat(result).contains(ALL_DEVICES_CLEARED);
            assertThat(deviceService.getAllDevices()).isEmpty();
        }

        @Test
        void shouldAcceptValidMacAddress() {
            deviceCommands.registerDevice(DeviceType.GATEWAY, GATEWAY_MAC, "");

            var device = deviceService.getDeviceByMac(GATEWAY_MAC);

            assertThat(device)
                    .isNotNull()
                    .extracting(Device::getMacAddress)
                    .isEqualTo(GATEWAY_MAC);
        }

        @Test
        void shouldRegisterMultipleDeviceTypes() {
            deviceCommands.registerDevice(DeviceType.GATEWAY, GATEWAY_MAC, "");
            deviceCommands.registerDevice(DeviceType.SWITCH, SWITCH_MAC, GATEWAY_MAC);
            deviceCommands.registerDevice(DeviceType.ACCESS_POINT, ACCESS_POINT_MAC, SWITCH_MAC);

            var devices = deviceService.getAllDevices();
            assertThat(devices)
                    .hasSize(3)
                    .extracting(Device::getDeviceType, Device::getMacAddress)
                    .containsExactly(
                            tuple(DeviceType.GATEWAY, GATEWAY_MAC),
                            tuple(DeviceType.SWITCH, SWITCH_MAC),
                            tuple(DeviceType.ACCESS_POINT, ACCESS_POINT_MAC)
                    );
        }
    }

}