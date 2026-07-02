package com.hospital.masterdataservice.service;

import com.hospital.masterdataservice.domain.Department;
import com.hospital.masterdataservice.exception.ResourceAlreadyExistsException;
import com.hospital.masterdataservice.exception.ResourceNotFoundException;
import com.hospital.masterdataservice.repository.DepartmentRepository;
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
@DisplayName("DepartmentService Unit Tests")
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository repository;

    @InjectMocks
    private DepartmentService departmentService;

    private Department sampleDepartment;

    @BeforeEach
    void setUp() {
        sampleDepartment = new Department();
        sampleDepartment.setCode("KNT");
        sampleDepartment.setName("Khoa Nội tổng quát");
        sampleDepartment.setDescription("Khoa nội tổng quát đa khoa");
        sampleDepartment.setActive(true);
    }

    @Test
    @DisplayName("getAll - không có query - trả về tất cả khoa")
    void getAll_noQuery_returnsAll() {
        when(repository.findAll()).thenReturn(List.of(sampleDepartment));

        List<Department> result = departmentService.getAll(null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCode()).isEqualTo("KNT");
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("getAll - có query - tìm kiếm theo tên/mã")
    void getAll_withQuery_searchByNameOrCode() {
        when(repository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase("nội", "nội"))
                .thenReturn(List.of(sampleDepartment));

        List<Department> result = departmentService.getAll("nội");

        assertThat(result).hasSize(1);
        verify(repository, times(1))
                .findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(anyString(), anyString());
    }

    @Test
    @DisplayName("getById - ID tồn tại - trả về khoa")
    void getById_existingId_returnsDepartment() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleDepartment));

        Department result = departmentService.getById(1L);

        assertThat(result.getCode()).isEqualTo("KNT");
    }

    @Test
    @DisplayName("getById - ID không tồn tại - ném ResourceNotFoundException")
    void getById_nonExistingId_throwsNotFoundException() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.getById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("create - mã khoa mới - tạo thành công")
    void create_newCode_success() {
        when(repository.findByCode("KNT")).thenReturn(Optional.empty());
        when(repository.save(any(Department.class))).thenReturn(sampleDepartment);

        Department result = departmentService.create(sampleDepartment);

        assertThat(result.getCode()).isEqualTo("KNT");
        verify(repository, times(1)).save(any(Department.class));
    }

    @Test
    @DisplayName("create - mã khoa trùng - ném ResourceAlreadyExistsException")
    void create_duplicateCode_throwsConflictException() {
        when(repository.findByCode("KNT")).thenReturn(Optional.of(sampleDepartment));

        assertThatThrownBy(() -> departmentService.create(sampleDepartment))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessageContaining("KNT");

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update - cập nhật thành công")
    void update_existingDepartment_success() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleDepartment));
        when(repository.findByCode("KNT")).thenReturn(Optional.of(sampleDepartment));
        when(repository.save(any(Department.class))).thenReturn(sampleDepartment);

        Department updated = new Department();
        updated.setCode("KNT");
        updated.setName("Khoa Nội tổng quát - Cập nhật");
        updated.setActive(true);

        Department result = departmentService.update(1L, updated);

        assertThat(result).isNotNull();
        verify(repository, times(1)).save(any(Department.class));
    }

    @Test
    @DisplayName("delete - ID tồn tại - xóa thành công")
    void delete_existingId_success() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleDepartment));
        doNothing().when(repository).delete(any(Department.class));

        departmentService.delete(1L);

        verify(repository, times(1)).delete(sampleDepartment);
    }
}
