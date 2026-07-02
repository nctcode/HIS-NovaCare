package com.hospital.masterdataservice.service;

import com.hospital.masterdataservice.domain.Department;
import com.hospital.masterdataservice.domain.Room;
import com.hospital.masterdataservice.exception.ResourceAlreadyExistsException;
import com.hospital.masterdataservice.exception.ResourceNotFoundException;
import com.hospital.masterdataservice.repository.DepartmentRepository;
import com.hospital.masterdataservice.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository repository;
    private final DepartmentRepository departmentRepository;

    @Transactional(readOnly = true)
    public List<Room> getAll(String query) {
        if (query != null && !query.trim().isEmpty()) {
            return repository.findByRoomNameContainingIgnoreCaseOrRoomCodeContainingIgnoreCase(query, query);
        }
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Room> getAllActive() {
        return repository.findAllByActiveTrue();
    }

    @Transactional(readOnly = true)
    public Room getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng với ID: " + id));
    }

    @Transactional
    public Room create(Room room) {
        if (repository.findByRoomCode(room.getRoomCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("Mã phòng đã tồn tại: " + room.getRoomCode());
        }
        if (room.getDepartment() != null && room.getDepartment().getId() != null) {
            Department dept = departmentRepository.findById(room.getDepartment().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khoa với ID: " + room.getDepartment().getId()));
            room.setDepartment(dept);
        }
        return repository.save(room);
    }

    @Transactional
    public Room update(Long id, Room details) {
        Room existing = getById(id);

        if (!existing.getRoomCode().equals(details.getRoomCode()) && repository.findByRoomCode(details.getRoomCode()).isPresent()) {
            throw new ResourceAlreadyExistsException("Mã phòng đã tồn tại: " + details.getRoomCode());
        }

        existing.setRoomCode(details.getRoomCode());
        existing.setRoomName(details.getRoomName());
        existing.setFloor(details.getFloor());
        existing.setActive(details.getActive());

        if (details.getDepartment() != null && details.getDepartment().getId() != null) {
            Department dept = departmentRepository.findById(details.getDepartment().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khoa với ID: " + details.getDepartment().getId()));
            existing.setDepartment(dept);
        } else {
            existing.setDepartment(null);
        }

        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Room room = getById(id);
        repository.delete(room);
    }
}
