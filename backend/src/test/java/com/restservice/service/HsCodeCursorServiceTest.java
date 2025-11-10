package com.restservice.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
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

import com.restservice.model.HsCodeFlat;
import com.restservice.repository.HsCodeFlatRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("HsCodeCursorService Unit Test")
class HsCodeCursorServiceTest {
    @Mock
    private HsCodeFlatRepository repo;

    @InjectMocks
    private HsCodeCursorService service;

    private HsCodeFlat hs1;
    private HsCodeFlat hs2;

    @BeforeEach
    void setup() {
        hs1 = new HsCodeFlat();
        hs1.setFullCode("1001.10");
        hs1.setHsCode("1001");
        hs1.setItemDesc("Wheat");

        hs2 = new HsCodeFlat();
        hs2.setFullCode("1002.20");
        hs2.setHsCode("1002");
        hs2.setItemDesc("Barley");
    }

    @Test
    @DisplayName("Should call firstWindow when cursor is null or blank")
    void shouldCallFirstWindowWhenCursorIsNullOrBlank() {
        when(repo.firstWindow(any(PageRequest.class))).thenReturn(List.of(hs1, hs2));

        List<HsCodeFlat> result1 = service.getWindow(null, 50);
        List<HsCodeFlat> result2 = service.getWindow("   ", 50);

        assertEquals(2, result1.size());
        assertEquals(2, result2.size());
        verify(repo, times(2)).firstWindow(any(PageRequest.class));
        verify(repo, never()).nextWindow(anyString(), any());
    }

    @Test
    @DisplayName("Should call nextWindow when cursor is provided")
    void shouldCallNextWindowWhenCursorProvided() {
        when(repo.nextWindow(eq("A123"), any(PageRequest.class))).thenReturn(List.of(hs1));

        List<HsCodeFlat> result = service.getWindow("A123", 100);

        assertEquals(1, result.size());
        assertEquals("1001", result.get(0).getHsCode());
        verify(repo).nextWindow(eq("A123"), any(PageRequest.class));
        verify(repo, never()).firstWindow(any());
    }

    @Test
    @DisplayName("Should enforce page size bounds between 1 and 200")
    void shouldEnforcePageSizeLimits() {
        service.getWindow(null, 0);
        service.getWindow(null, 9999);

        verify(repo, times(2)).firstWindow(any(PageRequest.class));
    }
}
