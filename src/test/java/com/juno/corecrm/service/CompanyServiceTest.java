package com.juno.corecrm.service;

import com.juno.corecrm.domain.entity.Company;
import com.juno.corecrm.dto.company.CompanyRequestDTO;
import com.juno.corecrm.dto.company.CompanyResponseDTO;
import com.juno.corecrm.exception.ResourceNotFoundException;
import com.juno.corecrm.repository.CompanyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CompanyServiceTest {

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private CompanyService companyService;

    @Test
    void createsCompanyAndReturnsResponse() {
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> {
            Company saved = inv.getArgument(0);
            saved.setIdCompany(1L);
            return saved;
        });

        CompanyRequestDTO request = new CompanyRequestDTO("Pessoa Exemplo", "Empresa Exemplo", "contato@example.com", "0000000000");
        CompanyResponseDTO result = companyService.createCompany(request);
        assertEquals("Empresa Exemplo", result.companyName());
        assertEquals("Pessoa Exemplo", result.clientName());
        assertEquals("0000000000", result.phone());
        assertEquals("contato@example.com", result.email());
        assertTrue(result.activeCompany());
        verify(companyRepository).save(any(Company.class));
    }

    @Test
    void throwsNotFoundWhenCompanyIdDoesNotExist() {

        when(companyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> companyService.findCompanyById(99L));

        verify(companyRepository).findById(99L);

    }

    @Test
    void returnsEmptyListWhenCompanyNameDoesNotMatch() {
        when(companyRepository.findByCompanyNameContainingIgnoreCase("Teste")).thenReturn(List.of());
        List<CompanyResponseDTO> result = companyService.findByCompanyName("Teste");

        assertTrue(result.isEmpty());

        verify(companyRepository).findByCompanyNameContainingIgnoreCase("Teste");
    }

    @Test
    void deactivatesCompanyWithoutDeletingIt() {
        Company company = new Company();
        company.setIdCompany(1L);
        company.setActive(true);
        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.save(company)).thenReturn(company);

        CompanyResponseDTO result = companyService.deactivateCompany(1L);

        assertFalse(result.activeCompany());
        verify(companyRepository).save(company);
    }

    @Test
    void listsCompaniesReturnedAsActive() {
        Company activeCompany = new Company();
        activeCompany.setIdCompany(1L);
        activeCompany.setCompanyName("Acme");
        activeCompany.setActive(true);
        when(companyRepository.findAllByActiveTrue()).thenReturn(List.of(activeCompany));

        List<CompanyResponseDTO> result = companyService.findActiveCompanies();

        assertEquals(1, result.size());
        assertEquals("Acme", result.get(0).companyName());
        assertTrue(result.get(0).activeCompany());
        verify(companyRepository).findAllByActiveTrue();
    }
    @Test
    void findsCompaniesByClientName() {

        Company company = new Company();
        company.setIdCompany(1L);
        company.setClientName("Pessoa Exemplo");
        company.setCompanyName("Empresa Exemplo");
        company.setPhone("0000000000");
        company.setEmail("contato@example.com");


        when(companyRepository.findByClientNameContainingIgnoreCase("Pessoa Exemplo")).thenReturn(List.of(company));
        List<CompanyResponseDTO> result = companyService.findCompanyByClientName("Pessoa Exemplo");
        assertEquals(1, result.size());
        assertEquals("Pessoa Exemplo", result.get(0).clientName());
        assertEquals("Empresa Exemplo", result.get(0).companyName());
        assertEquals("contato@example.com", result.get(0).email());
        assertEquals("0000000000", result.get(0).phone());

        verify(companyRepository).findByClientNameContainingIgnoreCase("Pessoa Exemplo");

    }

}
