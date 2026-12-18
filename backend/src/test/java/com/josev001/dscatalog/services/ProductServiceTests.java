package com.josev001.dscatalog.services;

import com.josev001.dscatalog.dto.ProductDTO;
import com.josev001.dscatalog.entities.Product;
import com.josev001.dscatalog.repositories.ProductRepository;
import com.josev001.dscatalog.services.exceptions.ResourceNotFoundException;
import com.josev001.dscatalog.tests.Factory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTests {

    @InjectMocks
    private ProductService service;

    @Mock
    private ProductRepository repository;

    private long existingId;
    private long nonExistingId;
    private long dependentId;
    private PageImpl<Product> page;
    private Product product;

    @BeforeEach
    void setUp() throws Exception {
        existingId = 1L;
        nonExistingId = 2L;
        dependentId = 3L;
        product = Factory.createProduct();
        page = new PageImpl<>(List.of(product));

        Mockito.lenient().when(repository.findAll((Pageable)ArgumentMatchers.any())).thenReturn(page);

        Mockito.lenient().when(repository.save(ArgumentMatchers.any())).thenReturn(product);

        Mockito.lenient().when(repository.findById(existingId)).thenReturn(Optional.of(product));
        Mockito.lenient().when(repository.findById(nonExistingId)).thenReturn(Optional.empty());

        //Importe static do mockito permite chamar os metodos sem ele na frente(Não implementado aqui apenas deixando anotado !)
        Mockito.lenient().doNothing().when(repository).deleteById(existingId);
        Mockito.lenient().doThrow(DataIntegrityViolationException.class).when(repository).deleteById(dependentId);

        Mockito.lenient().when(repository.existsById(existingId)).thenReturn(true);
        Mockito.lenient().when(repository.existsById(nonExistingId)).thenReturn(false);
        Mockito.lenient().when(repository.existsById(dependentId)).thenReturn(true);
    }

    @Test
    public void findAllPagedShouldReturnPage(){

        Pageable pageable = PageRequest.of(0, 10);

        Page<ProductDTO> result = service.findAllPaged(pageable);

        Assertions.assertNotNull(result);
        Mockito.verify(repository, Mockito.times(1)).findAll(pageable);

    }

    @Test
    public void deleteShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {

        Assertions.assertThrows(ResourceNotFoundException.class, () -> {
            service.delete(nonExistingId); //Vai lançar uma exceção, então o teste vai passar.
        });
    }

    @Test
    public void deleteShouldDoNothingWhenIdExist() {

        Assertions.assertDoesNotThrow(() -> {
            service.delete(existingId); //Não vai ter exceção nenhuma se eu chamar o delete com um id que existe, então não vai lançar exceção, então o teste vai passar.
        });

        Mockito.verify(repository, Mockito.times(1)).deleteById(existingId);

    }

    @Test
    public void findByIdProductShouldReturnProductDTOWhenIdExists() {
        Mockito.when(repository.findById(existingId)).thenReturn(Optional.of(product));

        ProductDTO result = service.findById(existingId);

        Assertions.assertNotNull(result);

        Mockito.verify(repository, Mockito.times(1)).findById(existingId);
    }

    @Test
    public void findByIdShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist(){

        Mockito.when(repository.findById(nonExistingId)).thenReturn(Optional.empty());

        Assertions.assertThrows(ResourceNotFoundException.class, () -> {
            service.findById(nonExistingId);
        });

        Mockito.verify(repository, Mockito.times(1)).findById(nonExistingId);

    }

    @Test
    public void updateShouldReturnProductDTOWhenIdExists() {
        Mockito.when(repository.getReferenceById(existingId)).thenReturn(product);

        ProductDTO result = service.update(existingId, new ProductDTO(product));

        Assertions.assertNotNull(result);

        Mockito.verify(repository, Mockito.times(1)).getReferenceById(existingId);

        Mockito.verify(repository, Mockito.times(1)).save(Mockito.any(Product.class));
    }

    @Test
    public void updateShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
        Mockito.when(repository.getReferenceById(nonExistingId)).thenThrow(ResourceNotFoundException.class);

        Assertions.assertThrows(
                ResourceNotFoundException.class,
                () -> service.update(nonExistingId, new ProductDTO(product))
        );

        Mockito.verify(repository, Mockito.times(1)).getReferenceById(nonExistingId);
    }
}
