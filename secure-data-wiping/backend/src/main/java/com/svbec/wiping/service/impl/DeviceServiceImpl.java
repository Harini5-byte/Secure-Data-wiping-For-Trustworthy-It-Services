package com.svbec.wiping.service.impl;

import com.svbec.wiping.dto.DeviceDTO;
import com.svbec.wiping.entity.Device;
import com.svbec.wiping.entity.User;
import com.svbec.wiping.exception.BadRequestException;
import com.svbec.wiping.exception.ResourceNotFoundException;
import com.svbec.wiping.repository.DeviceRepository;
import com.svbec.wiping.repository.UserRepository;
import com.svbec.wiping.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;

    @Override
    public DeviceDTO create(DeviceDTO dto, String username) {
        if (deviceRepository.findBySerialNumber(dto.getSerialNumber()).isPresent()) {
            throw new BadRequestException("A device with this serial number is already registered");
        }
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Device device = Device.builder()
                .serialNumber(dto.getSerialNumber())
                .deviceType(dto.getDeviceType())
                .manufacturer(dto.getManufacturer())
                .model(dto.getModel())
                .capacityGb(dto.getCapacityGb())
                .location(dto.getLocation())
                .assetOwner(dto.getAssetOwner())
                .registeredBy(user)
                .build();

        return toDto(deviceRepository.save(device));
    }

    @Override
    public DeviceDTO update(Long id, DeviceDTO dto) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found: " + id));

        device.setDeviceType(dto.getDeviceType());
        device.setManufacturer(dto.getManufacturer());
        device.setModel(dto.getModel());
        device.setCapacityGb(dto.getCapacityGb());
        device.setLocation(dto.getLocation());
        device.setAssetOwner(dto.getAssetOwner());
        if (dto.getStatus() != null) {
            device.setStatus(dto.getStatus());
        }
        return toDto(deviceRepository.save(device));
    }

    @Override
    public void delete(Long id) {
        if (!deviceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Device not found: " + id);
        }
        deviceRepository.deleteById(id);
    }

    @Override
    public DeviceDTO getById(Long id) {
        return deviceRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found: " + id));
    }

    @Override
    public List<DeviceDTO> getAll() {
        return deviceRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public List<DeviceDTO> search(String keyword) {
        return deviceRepository
                .findByDeviceTypeContainingIgnoreCaseOrSerialNumberContainingIgnoreCase(keyword, keyword)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    private DeviceDTO toDto(Device d) {
        return DeviceDTO.builder()
                .id(d.getId())
                .serialNumber(d.getSerialNumber())
                .deviceType(d.getDeviceType())
                .manufacturer(d.getManufacturer())
                .model(d.getModel())
                .capacityGb(d.getCapacityGb())
                .location(d.getLocation())
                .assetOwner(d.getAssetOwner())
                .status(d.getStatus())
                .registeredByUsername(d.getRegisteredBy() != null ? d.getRegisteredBy().getUsername() : null)
                .createdDate(d.getCreatedDate())
                .build();
    }
}
