package com.svbec.wiping.service;

import com.svbec.wiping.dto.DeviceDTO;

import java.util.List;

public interface DeviceService {
    DeviceDTO create(DeviceDTO dto, String username);
    DeviceDTO update(Long id, DeviceDTO dto);
    void delete(Long id);
    DeviceDTO getById(Long id);
    List<DeviceDTO> getAll();
    List<DeviceDTO> search(String keyword);
}
