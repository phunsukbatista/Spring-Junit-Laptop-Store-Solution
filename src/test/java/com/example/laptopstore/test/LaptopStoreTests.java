package com.example.laptopstore.test;

import com.example.laptopstore.controller.LaptopController;
import com.example.laptopstore.dto.LaptopDTO;
import com.example.laptopstore.entity.Laptop;
import com.example.laptopstore.exception.ResourceNotFoundException;
import com.example.laptopstore.repo.LaptopRepository;
import com.example.laptopstore.service.LaptopService;
import com.example.laptopstore.service.impl.LaptopServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class LaptopStoreTests {

    @Mock
    private LaptopService laptopService;

    @InjectMocks
    private LaptopController laptopController;

    @Mock
    private LaptopRepository laptopRepository;

    @InjectMocks
    private LaptopServiceImpl laptopServiceImpl;

    private LaptopDTO laptopDTO;
    private Laptop laptop;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);

        laptopDTO = new LaptopDTO();
        laptopDTO.setId(1L);
        laptopDTO.setName("XPS");
        laptopDTO.setPrice(999.99);
        laptopDTO.setBrand("Dell");
        laptopDTO.setStorage("512GB");
        laptopDTO.setRam("16GB");
        laptopDTO.setProcessor("Intel i7");

        laptop = new Laptop();
        laptop.setId(1L);
        laptop.setName("XPS");
        laptop.setPrice(999.99);
        laptop.setBrand("Dell");
        laptop.setStorage("512GB");
        laptop.setRam("16GB");
        laptop.setProcessor("Intel i7");
    }

    // ------------------ Controller Tests ------------------

    @Test
    void testCreateLaptopController() {
        when(laptopService.createLaptop(any())).thenReturn(laptopDTO);
        ResponseEntity<LaptopDTO> response = laptopController.createLaptop(laptopDTO);
        assertEquals(201, response.getStatusCodeValue());
    }

    @Test
    void testGetLaptopByIdController() {
        when(laptopService.getLaptopById(1L)).thenReturn(laptopDTO);
        ResponseEntity<LaptopDTO> response = laptopController.getLaptopById(1L);
        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    void testGetAllLaptopsController() {
        when(laptopService.getAllLaptops()).thenReturn(List.of(laptopDTO));
        ResponseEntity<List<LaptopDTO>> response = laptopController.getAllLaptops();
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void testUpdateLaptopController() {
        when(laptopService.updateLaptop(eq(1L), any())).thenReturn(laptopDTO);
        ResponseEntity<LaptopDTO> response = laptopController.updateLaptop(1L, laptopDTO);
        assertEquals(200, response.getStatusCodeValue());
    }

    @Test
    void testDeleteLaptopController() {
        when(laptopService.deleteLaptop(1L)).thenReturn(true);
        ResponseEntity<Void> response = laptopController.deleteLaptop(1L);
        assertEquals(204, response.getStatusCodeValue());
    }

    @Test
    void testSearchLaptopsController() {
        when(laptopService.searchLaptops("XPS", 999.99, "Dell")).thenReturn(List.of(laptopDTO));
        ResponseEntity<List<LaptopDTO>> response = laptopController.searchLaptops("XPS", 999.99, "Dell");
        assertEquals(200, response.getStatusCodeValue());
    }

    // ------------------ Service Tests ------------------

    @Test
    void testGetAllLaptopsService() {
        when(laptopRepository.findAll()).thenReturn(List.of(laptop));
        List<LaptopDTO> result = laptopServiceImpl.getAllLaptops();
        assertEquals(1, result.size());
    }

    @Test
    void testGetLaptopByIdSuccess() {
        when(laptopRepository.findById(1L)).thenReturn(Optional.of(laptop));
        LaptopDTO result = laptopServiceImpl.getLaptopById(1L);
        assertEquals("XPS", result.getName());
    }

    @Test
    void testGetLaptopByIdNotFound() {
        when(laptopRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> laptopServiceImpl.getLaptopById(1L));
    }

    @Test
    void testCreateLaptopService() {
        when(laptopRepository.save(any())).thenReturn(laptop);
        LaptopDTO result = laptopServiceImpl.createLaptop(laptopDTO);
        assertEquals("XPS", result.getName());
    }

    @Test
    void testUpdateLaptopSuccess() {
        when(laptopRepository.findById(1L)).thenReturn(Optional.of(laptop));
        when(laptopRepository.save(any())).thenReturn(laptop);
        LaptopDTO result = laptopServiceImpl.updateLaptop(1L, laptopDTO);
        assertEquals("XPS", result.getName());
    }

    @Test
    void testUpdateLaptopNotFound() {
        when(laptopRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> laptopServiceImpl.updateLaptop(1L, laptopDTO));
    }

    @Test
    void testDeleteLaptopSuccess() {
        when(laptopRepository.existsById(1L)).thenReturn(true);
        boolean result = laptopServiceImpl.deleteLaptop(1L);
        assertTrue(result);
        verify(laptopRepository).deleteById(1L);
    }

    @Test
    void testDeleteLaptopNotFound() {
        when(laptopRepository.existsById(1L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> laptopServiceImpl.deleteLaptop(1L));
    }

    @Test
    void testSearchLaptopsByName() {
        when(laptopRepository.findByName("XPS")).thenReturn(List.of(laptop));
        List<LaptopDTO> result = laptopServiceImpl.searchLaptopsByName("XPS");
        assertEquals(1, result.size());
    }

    @Test
    void testSearchLaptopsByPrice() {
        when(laptopRepository.findByPrice(999.99)).thenReturn(List.of(laptop));
        List<LaptopDTO> result = laptopServiceImpl.searchLaptopsByPrice(999.99);
        assertEquals(1, result.size());
    }

    @Test
    void testSearchLaptopsByBrand() {
        when(laptopRepository.findByBrand("Dell")).thenReturn(List.of(laptop));
        List<LaptopDTO> result = laptopServiceImpl.searchLaptopsByBrand("Dell");
        assertEquals(1, result.size());
    }

    @Test
    void testSearchLaptopsCombined() {
        when(laptopRepository.findByNameOrPriceOrBrand("XPS", 999.99, "Dell")).thenReturn(List.of(laptop));
        List<LaptopDTO> result = laptopServiceImpl.searchLaptops("XPS", 999.99, "Dell");
        assertEquals(1, result.size());
    }
}
