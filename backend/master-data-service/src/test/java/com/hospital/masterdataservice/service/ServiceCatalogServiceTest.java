package com.hospital.masterdataservice.service;

import com.hospital.masterdataservice.domain.ServiceCatalog;
import com.hospital.masterdataservice.exception.ResourceAlreadyExistsException;
import com.hospital.masterdataservice.exception.ResourceNotFoundException;
import com.hospital.masterdataservice.repository.ServiceCatalogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ServiceCatalogService Unit Tests")
class ServiceCatalogServiceTest {

    @Mock
    private ServiceCatalogRepository repository;

    @InjectMocks
    private ServiceCatalogService serviceCatalogService;

    private ServiceCatalog sampleService;

    @BeforeEach
    void setUp() {
        sampleService = new ServiceCatalog();
        sampleService.setId(1L);
        sampleService.setServiceCode("DV001");
        sampleService.setServiceName("Khám lâm sàng");
        sampleService.setPrice(new BigDecimal("150000.00"));
        sampleService.setActive(true);
    }

    @Test
    @DisplayName("getAll - không có query - trả về tất cả dịch vụ")
    void getAll_noQuery_returnsAll() {
        when(repository.findAll()).thenReturn(List.of(sampleService));

        List<ServiceCatalog> result = serviceCatalogService.getAll(null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getServiceCode()).isEqualTo("DV001");
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("getAll - có query - tìm kiếm theo tên/mã")
    void getAll_withQuery_search() {
        when(repository.findByServiceNameContainingIgnoreCaseOrServiceCodeContainingIgnoreCase("Khám", "Khám"))
                .thenReturn(List.of(sampleService));

        List<ServiceCatalog> result = serviceCatalogService.getAll("Khám");

        assertThat(result).hasSize(1);
        verify(repository).findByServiceNameContainingIgnoreCaseOrServiceCodeContainingIgnoreCase(anyString(), anyString());
    }

    @Test
    @DisplayName("getAllActive - trả về tất cả dịch vụ active")
    void getAllActive_returnsActiveOnly() {
        when(repository.findAllByActiveTrue()).thenReturn(List.of(sampleService));

        List<ServiceCatalog> result = serviceCatalogService.getAllActive();

        assertThat(result).hasSize(1);
        verify(repository).findAllByActiveTrue();
    }

    @Test
    @DisplayName("getById - ID tồn tại - trả về dịch vụ")
    void getById_existingId_returnsService() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleService));

        ServiceCatalog result = serviceCatalogService.getById(1L);

        assertThat(result.getServiceCode()).isEqualTo("DV001");
    }

    @Test
    @DisplayName("getById - ID không tồn tại - ném Exception")
    void getById_nonExistingId_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serviceCatalogService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("create - mã mới - thành công")
    void create_newService_success() {
        when(repository.findByServiceCode("DV001")).thenReturn(Optional.empty());
        when(repository.save(any(ServiceCatalog.class))).thenReturn(sampleService);

        ServiceCatalog result = serviceCatalogService.create(sampleService);

        assertThat(result.getServiceCode()).isEqualTo("DV001");
        verify(repository).save(any(ServiceCatalog.class));
    }

    @Test
    @DisplayName("create - trùng mã - ném Exception")
    void create_duplicateCode_throwsConflict() {
        when(repository.findByServiceCode("DV001")).thenReturn(Optional.of(sampleService));

        assertThatThrownBy(() -> serviceCatalogService.create(sampleService))
                .isInstanceOf(ResourceAlreadyExistsException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update - cập nhật thành công")
    void update_success() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleService));
        when(repository.findByServiceCode("DV001")).thenReturn(Optional.of(sampleService));
        when(repository.save(any(ServiceCatalog.class))).thenReturn(sampleService);

        ServiceCatalog details = new ServiceCatalog();
        details.setServiceCode("DV001");
        details.setServiceName("Khám lâm sàng Cập nhật");
        details.setPrice(new BigDecimal("180000.00"));
        details.setActive(true);

        ServiceCatalog result = serviceCatalogService.update(1L, details);

        assertThat(result).isNotNull();
        verify(repository).save(any(ServiceCatalog.class));
    }

    @Test
    @DisplayName("delete - xóa thành công")
    void delete_success() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleService));
        doNothing().when(repository).delete(any(ServiceCatalog.class));

        serviceCatalogService.delete(1L);

        verify(repository).delete(sampleService);
    }
}
