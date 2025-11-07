package com.restservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import com.restservice.model.HsCode;
import com.restservice.repository.HsCodeRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("HsCodeService Unit Test")
class HsCodeServiceTest {
    @Mock
    private HsCodeRepository repo;

    @InjectMocks
    private HsCodeService service;

    private HsCode hsCodeA;
    private HsCode hsCodeB;
    private HsCode hsCodeC;

    @BeforeEach
    void setUp() {
        hsCodeA = new HsCode();
        hsCodeA.setHsCode("111111");
        hsCodeA.setHsSubCode("11");
        hsCodeA.setDescription("hsCodeA Description");

        hsCodeB = new HsCode();
        hsCodeB.setHsCode("222222");
        hsCodeB.setHsSubCode("22");
        hsCodeB.setDescription("hsCodeB Description");

        hsCodeC = new HsCode();
        hsCodeC.setHsCode("111333");
        hsCodeC.setHsSubCode("33");
        hsCodeC.setDescription("hsCodeC Description");
    }

    @Test
    @DisplayName("Should return all HS codes")
    void shouldReturnAllHsCodes() {
        when(repo.findAll()).thenReturn(List.of(hsCodeA, hsCodeB));

        List<HsCode> result = service.getAll();

        assertEquals(2, result.size());
        verify(repo).findAll();
    }

    @Test
    @DisplayName("Should return the HS code when the repo has existing ID")
    void shouldReturnHsCodeWhenIdExists() {
        when(repo.findById("111111")).thenReturn(java.util.Optional.of(hsCodeA));

        HsCode returnedHsCode = service.getById("111111");

        assertNotNull(returnedHsCode);
        assertEquals("hsCodeA Description", returnedHsCode.getDescription());
        assertEquals("111111", returnedHsCode.getHsCode());
        verify(repo).findById("111111");
    }

    @Test
    @DisplayName("Should return null when the HS code does not exist in the repo")
    void shouldReturnNullWhenIdNotFound() {
        when(repo.findById("555555")).thenReturn(java.util.Optional.empty());

        HsCode returnedHsCode = service.getById("555555");

        assertNull(returnedHsCode);
        verify(repo).findById("555555");
    }

    @Test
    @DisplayName("Should save and return HS code")
    void shouldSaveAndReturnHsCode() {
        when(repo.save(hsCodeB)).thenReturn(hsCodeB);

        HsCode returnedHsCode = service.create(hsCodeB);

        assertNotNull(returnedHsCode);
        assertEquals("222222", returnedHsCode.getHsCode());
        assertEquals("hsCodeB Description", returnedHsCode.getDescription());
        verify(repo).save(hsCodeB);
    }

    @Test
    @DisplayName("Should call repo.findByHsCatCodeAndHsHeadCode")
    void shouldFindByCatAndHead() {
        when(repo.findByHsCatCodeAndHsHeadCode("11", "11")).thenReturn(List.of(hsCodeA));

        List<HsCode> returnedHsCode = service.getByHsCatCodeAndHsHeadCode("11", "11");

        assertEquals(1, returnedHsCode.size());
        verify(repo).findByHsCatCodeAndHsHeadCode("11", "11");
    }

    @Test
    @DisplayName("Should search HS codes")
    void shouldSearchTopMatches() {
        when(repo.findByHsCodeContainingIgnoreCase("111", PageRequest.of(0, 5)))
                .thenReturn(List.of(hsCodeA, hsCodeC));

        List<HsCode> result = service.searchTopMatches("111", 5);

        assertEquals(2, result.size());
        verify(repo).findByHsCodeContainingIgnoreCase("111", PageRequest.of(0, 5));
    }
}
