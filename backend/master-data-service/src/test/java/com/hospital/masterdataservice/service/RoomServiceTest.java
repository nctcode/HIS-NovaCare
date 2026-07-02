package com.hospital.masterdataservice.service;

import com.hospital.masterdataservice.domain.Department;
import com.hospital.masterdataservice.domain.Room;
import com.hospital.masterdataservice.exception.ResourceAlreadyExistsException;
import com.hospital.masterdataservice.exception.ResourceNotFoundException;
import com.hospital.masterdataservice.repository.DepartmentRepository;
import com.hospital.masterdataservice.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoomService Unit Tests")
class RoomServiceTest {

    @Mock
    private RoomRepository repository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private RoomService roomService;

    private Room sampleRoom;
    private Department sampleDepartment;

    @BeforeEach
    void setUp() {
        sampleDepartment = new Department();
        sampleDepartment.setId(1L);
        sampleDepartment.setCode("KNT");
        sampleDepartment.setName("Khoa Nội");

        sampleRoom = new Room();
        sampleRoom.setId(10L);
        sampleRoom.setRoomCode("P101");
        sampleRoom.setRoomName("Phòng Khám Nội 1");
        sampleRoom.setFloor("Tầng 1");
        sampleRoom.setActive(true);
        sampleRoom.setDepartment(sampleDepartment);
    }

    @Test
    @DisplayName("getAll - không có query - trả về tất cả phòng")
    void getAll_noQuery_returnsAll() {
        when(repository.findAll()).thenReturn(List.of(sampleRoom));

        List<Room> result = roomService.getAll(null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRoomCode()).isEqualTo("P101");
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("getAll - có query - tìm kiếm theo tên/mã")
    void getAll_withQuery_search() {
        when(repository.findByRoomNameContainingIgnoreCaseOrRoomCodeContainingIgnoreCase("P101", "P101"))
                .thenReturn(List.of(sampleRoom));

        List<Room> result = roomService.getAll("P101");

        assertThat(result).hasSize(1);
        verify(repository).findByRoomNameContainingIgnoreCaseOrRoomCodeContainingIgnoreCase(anyString(), anyString());
    }

    @Test
    @DisplayName("getAllActive - trả về tất cả phòng active")
    void getAllActive_returnsActiveOnly() {
        when(repository.findAllByActiveTrue()).thenReturn(List.of(sampleRoom));

        List<Room> result = roomService.getAllActive();

        assertThat(result).hasSize(1);
        verify(repository).findAllByActiveTrue();
    }

    @Test
    @DisplayName("getById - ID tồn tại - trả về phòng")
    void getById_existingId_returnsRoom() {
        when(repository.findById(10L)).thenReturn(Optional.of(sampleRoom));

        Room result = roomService.getById(10L);

        assertThat(result.getRoomCode()).isEqualTo("P101");
    }

    @Test
    @DisplayName("getById - ID không tồn tại - ném Exception")
    void getById_nonExistingId_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> roomService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("create - mã phòng mới - thành công")
    void create_newRoom_success() {
        when(repository.findByRoomCode("P101")).thenReturn(Optional.empty());
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(sampleDepartment));
        when(repository.save(any(Room.class))).thenReturn(sampleRoom);

        Room result = roomService.create(sampleRoom);

        assertThat(result.getRoomCode()).isEqualTo("P101");
        verify(repository).save(any(Room.class));
    }

    @Test
    @DisplayName("create - trùng mã phòng - ném Exception")
    void create_duplicateRoomCode_throwsConflict() {
        when(repository.findByRoomCode("P101")).thenReturn(Optional.of(sampleRoom));

        assertThatThrownBy(() -> roomService.create(sampleRoom))
                .isInstanceOf(ResourceAlreadyExistsException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update - cập nhật thành công")
    void update_success() {
        when(repository.findById(10L)).thenReturn(Optional.of(sampleRoom));
        when(repository.findByRoomCode("P101")).thenReturn(Optional.of(sampleRoom));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(sampleDepartment));
        when(repository.save(any(Room.class))).thenReturn(sampleRoom);

        Room details = new Room();
        details.setRoomCode("P101");
        details.setRoomName("Phòng Khám Nội 1 Cập nhật");
        details.setFloor("Tầng 2");
        details.setActive(true);
        details.setDepartment(sampleDepartment);

        Room result = roomService.update(10L, details);

        assertThat(result).isNotNull();
        verify(repository).save(any(Room.class));
    }

    @Test
    @DisplayName("delete - xóa thành công")
    void delete_success() {
        when(repository.findById(10L)).thenReturn(Optional.of(sampleRoom));
        doNothing().when(repository).delete(any(Room.class));

        roomService.delete(10L);

        verify(repository).delete(sampleRoom);
    }
}
