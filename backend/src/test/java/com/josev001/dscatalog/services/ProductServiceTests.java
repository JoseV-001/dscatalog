package com.josev001.dscatalog.services;

import com.josev001.dscatalog.repositories.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTests {

    @InjectMocks
    private ProductService service;

    @Mock
    private ProductRepository repository;

    private long existingId;
    private long nonExistingId;

    @BeforeEach
    void setUp() throws Exception {
        existingId = 1L;
        nonExistingId = 1000L;

        Mockito.lenient().when(repository.existsById(existingId)).thenReturn(true);
        Mockito.lenient().when(repository.existsById(nonExistingId)).thenReturn(false);
        Mockito.lenient().doNothing().when(repository).deleteById(existingId);
    }

    @Test
    public void deleteShouldDoNothingWhenIdExist() {

        Assertions.assertDoesNotThrow(() -> {
            service.delete(existingId); //Não vai ter exceção nenhuma se eu chamar o delete com um id que existe, então não vai lançar exceção, então o teste vai passar.
        });

        Mockito.verify(repository, Mockito.times(1)).deleteById(existingId);

    }

}
