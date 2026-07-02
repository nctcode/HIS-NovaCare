package com.hospital.masterdataservice.service;

import com.hospital.masterdataservice.domain.Specialty;
import com.hospital.masterdataservice.exception.ResourceAlreadyExistsException;
import com.hospital.masterdataservice.exception.ResourceNotFoundException;
import com.hospital.masterdataservice.repository.SpecialtyRepository;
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
@DisplayName("SpecialtyService Unit Tests")
class SpecialtyServiceTest {

    @Mock
    private SpecialtyRepository repository;

    @InjectMocks
    private SpecialtyService specialtyService;

    private Specialty sampleSpecialty;

    @BeforeEach
    void setUp() {
        sampleSpecialty = new Specialty();
        sampleSpecialty.setId(1L);
        sampleSpecialty.setCode("CKN");
        sampleSpecialty.setName("Chuyên khoa Nội");
    }

    @Test
    @DisplayName("getAll - không có query - trả về tất cả chuyên khoa")
    void getAll_noQuery_returnsAll() {
        when(repository.findAll()).thenReturn(List.of(sampleSpecialty));

        List<Specialty> result = specialtyService.getAll(null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCode()).isEqualTo("CKN");
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("getAll - có query - tìm kiếm theo tên/mã")
    void getAll_withQuery_search() {
        when(repository.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase("Nội", "Nội"))
                .thenReturn(List.of(sampleSpecialty));

        List<Specialty> result = specialtyService.getAll("Nội");

        assertThat(result).hasSize(1);
        verify(repository).findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(anyString(), anyString());
    }

    @Test
    @DisplayName("getById - ID tồn tại - trả về chuyên khoa")
    void getById_existingId_returnsSpecialty() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleSpecialty));

        Specialty result = specialtyService.getById(1L);

        assertThat(result.getCode()).isEqualTo("CKN");
    }

    @Test
    @DisplayName("getById - ID không tồn tại - ném Exception")
    void getById_nonExistingId_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> specialtyService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("create - mã mới - thành công")
    void create_newSpecialty_success() {
        when(repository.findByCode("CKN")).thenReturn(Optional.empty());
        when(repository.save(any(Specialty.class))).thenReturn(sampleSpecialty);

        Specialty result = specialtyService.create(sampleSpecialty);

        assertThat(result.getCode()).isEqualTo("CKN");
        verify(repository).save(any(Specialty.class));
    }

    @Test
    @DisplayName("create - trùng mã - ném Exception")
    void create_duplicateCode_throwsConflict() {
        when(repository.findByCode("CKN")).thenReturn(Optional.of(sampleSpecialty));

        assertThatThrownBy(() -> specialtyService.create(sampleSpecialty))
                .isInstanceOf(ResourceAlreadyExistsException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update - cập nhật thành công")
    void update_success() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleSpecialty));
        when(repository.findByCode("CKN")).thenReturn(Optional.of(sampleSpecialty));
        when(repository.save(any(Specialty.class))).thenReturn(sampleSpecialty);

        Specialty details = new Specialty();
        details.setCode("CKN");
        details.setName("Chuyên khoa Nội Cập nhật");

        Specialty result = specialtyService.update(1L, details);

        assertThat(result).isNotNull();
        verify(repository).save(any(Specialty.class));
    }

    @Test
    @DisplayName("delete - xóa thành công")
    void delete_success() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleSpecialty));
        doNothing().when(repository).delete(any(Specialty.class));

        specialtyService.delete(1L);

        verify(repository).delete(sampleSpecialty);
    }
}
