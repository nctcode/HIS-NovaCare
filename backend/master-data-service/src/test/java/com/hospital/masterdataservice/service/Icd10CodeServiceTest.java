package com.hospital.masterdataservice.service;

import com.hospital.masterdataservice.domain.Icd10Code;
import com.hospital.masterdataservice.exception.ResourceAlreadyExistsException;
import com.hospital.masterdataservice.exception.ResourceNotFoundException;
import com.hospital.masterdataservice.repository.Icd10CodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Icd10CodeService Unit Tests")
class Icd10CodeServiceTest {

    @Mock
    private Icd10CodeRepository repository;

    @InjectMocks
    private Icd10CodeService icd10CodeService;

    private Icd10Code sampleCode;

    @BeforeEach
    void setUp() {
        sampleCode = new Icd10Code();
        sampleCode.setCode("I10");
        sampleCode.setDescription("Bệnh tăng huyết áp vô căn (nguyên phát)");
    }

    @Test
    @DisplayName("create - mã mới - tạo thành công")
    void create_newCode_success() {
        when(repository.findByCode("I10")).thenReturn(Optional.empty());
        when(repository.save(any(Icd10Code.class))).thenReturn(sampleCode);

        Icd10Code result = icd10CodeService.create(sampleCode);

        assertThat(result.getCode()).isEqualTo("I10");
        verify(repository).save(any());
    }

    @Test
    @DisplayName("create - mã trùng - ném ResourceAlreadyExistsException")
    void create_duplicateCode_throwsConflict() {
        when(repository.findByCode("I10")).thenReturn(Optional.of(sampleCode));

        assertThatThrownBy(() -> icd10CodeService.create(sampleCode))
                .isInstanceOf(ResourceAlreadyExistsException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("getById - ID không tồn tại - ném ResourceNotFoundException")
    void getById_notFound_throwsException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> icd10CodeService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
