package com.carplatform.carexportplatform;

import com.carplatform.carexportplatform.entity.Car;
import com.carplatform.carexportplatform.repository.CarRepository;
import com.carplatform.carexportplatform.service.CarService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;


import org.springframework.context.annotation.Import;

import com.carplatform.carexportplatform.entity.User;
import com.carplatform.carexportplatform.enums.UserRole;
import com.carplatform.carexportplatform.repository.UserRepository;
import com.carplatform.carexportplatform.service.JwtService;

import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@Import(TestProtectedController.class)
@AutoConfigureMockMvc
@SpringBootTest(properties = {
        "app.jwt.secret=VGhpc0lzQVN1aXRhYmxlVGVzdFNlY3JldEtleUZvckpXVDEyMzQ1Njc=",
        "app.jwt.expiration=86400000"
})
class CarExportPlatformApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private CarService carService;

    @Test
    void contextLoads() {
    }

    @Test
    void protectedEndpointShouldReturn401WithoutToken() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/test/protected"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointShouldReturn200WithValidToken() throws Exception {

        User user = new User(
                "test@example.com",
                "password123",
                "Test",
                "User"
        );

        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(java.util.Optional.of(user));

        String token = jwtService.generateToken("test@example.com");

        mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/test/protected")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().isOk())
                .andExpect(content().string("Access granted test@example.com"));
    }

    @Test
    void protectedEndpointShouldReturn401WithInvalidToken() throws Exception {

        mockMvc.perform(
                        MockMvcRequestBuilders.get("/api/test/protected")
                                .header("Authorization", "Bearer invalid.token.here")
                )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void buyerShouldNotAccessAdminEndpoint() throws Exception {
        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        mockMvc.perform(get("/api/admin/test")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminShouldAccessAdminEndpoint() throws Exception {
        User user = new User(
                "admin@example.com",
                "password123",
                "Admin",
                "User"
        );
        user.setRole(UserRole.ADMIN);

        when(userRepository.findByEmail("admin@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("admin@example.com");

        mockMvc.perform(get("/api/admin/test")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void managerShouldAccessManagerEndpoint() throws Exception {
        User user = new User(
                "manager@example.com",
                "password123",
                "Manager",
                "User"
        );
        user.setRole(UserRole.MANAGER);

        when(userRepository.findByEmail("manager@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("manager@example.com");

        mockMvc.perform(get("/api/manager/test")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void managerShouldNotAccessAdminEndpoint() throws Exception {
        User user = new User(
                "manager@example.com",
                "password123",
                "Manager",
                "User"
        );
        user.setRole(UserRole.MANAGER);

        when(userRepository.findByEmail("manager@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("manager@example.com");

        mockMvc.perform(get("/api/admin/test")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void carRepositoryShouldBeEmpty() {
        assertNotNull(carRepository);
    }

    @Test
    void shouldSaveAndFindCar() {
        Car car = new Car(
                "Hyundai",
                "Sonata",
                2022,
                45000,
                new BigDecimal("18500000.00")
        );

        Car savedCar = carRepository.save(car);

        assertNotNull(savedCar.getId());

        Optional<Car> foundCar = carRepository.findById(savedCar.getId());

        assertTrue(foundCar.isPresent());
        assertEquals("Hyundai", foundCar.get().getBrand());
        assertEquals("Sonata", foundCar.get().getModel());
    }

    @Test
    void carServiceShouldSaveCar() {
        Car car = new Car(
                "Kia",
                "K5",
                2023,
                30000,
                new BigDecimal("22000000.00")
        );

        Car savedCar = carService.saveCar(car);

        assertNotNull(savedCar.getId());
        assertEquals("Kia", savedCar.getBrand());
        assertEquals("K5", savedCar.getModel());
    }

    @Test
    void carServiceShouldFindCarById() {
        Car car = new Car(
                "Toyota",
                "Camry",
                2024,
                15000,
                new BigDecimal("27000000.00")
        );

        Car savedCar = carService.saveCar(car);

        Optional<Car> foundCar = carService.getCarById(savedCar.getId());

        assertTrue(foundCar.isPresent());
        assertEquals("Toyota", foundCar.get().getBrand());
        assertEquals("Camry", foundCar.get().getModel());
    }

    @Test
    void carServiceShouldReturnAllCars() {
        Car car1 = new Car(
                "BMW",
                "530i",
                2022,
                25000,
                new BigDecimal("35000000.00")
        );

        Car car2 = new Car(
                "Mercedes-Benz",
                "E300",
                2023,
                18000,
                new BigDecimal("42000000.00")
        );

        carService.saveCar(car1);
        carService.saveCar(car2);

        List<Car> cars = carService.getAllCars();

        assertNotNull(cars);
        assertTrue(cars.size() >= 2);
    }

    @Test
    void carServiceShouldDeleteCar() {
        Car car = new Car(
                "Honda",
                "Accord",
                2022,
                20000,
                new BigDecimal("24000000.00")
        );

        Car savedCar = carService.saveCar(car);

        carService.deleteCar(savedCar.getId());

        Optional<Car> deletedCar = carService.getCarById(savedCar.getId());

        assertTrue(deletedCar.isEmpty());
    }

    @Test
    void carServiceShouldUpdateCar() {
        Car car = new Car(
                "Hyundai",
                "Sonata",
                2022,
                45000,
                new BigDecimal("18500000.00")
        );

        Car savedCar = carService.saveCar(car);

        Car updatedCar = new Car(
                "Hyundai",
                "Grandeur",
                2024,
                10000,
                new BigDecimal("32000000.00")
        );

        Car result = carService.updateCar(savedCar.getId(), updatedCar);

        assertEquals(savedCar.getId(), result.getId());
        assertEquals("Grandeur", result.getModel());
        assertEquals(2024, result.getProductionYear());
        assertEquals(10000, result.getMileageKm());
        assertEquals(new BigDecimal("32000000.00"), result.getPrice());
    }

    @Test
    void shouldCreateCarThroughController() throws Exception {

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        String requestBody = """
            {
                "brand": "Kia",
                "model": "K5",
                "productionYear": 2023,
                "mileageKm": 30000,
                "price": 22000000.00
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/cars")
                        .header("Authorization", "Bearer " + token)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.id").exists())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.brand").value("Kia"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.model").value("K5"));
    }

    @Test
    void shouldGetAllCarsThroughController() throws Exception {

        Car car = new Car(
                "Hyundai",
                "Sonata",
                2022,
                40000,
                new BigDecimal("18000000.00")
        );

        carRepository.save(car);

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        mockMvc.perform(MockMvcRequestBuilders.get("/api/cars")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$").isArray())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$[0].brand").exists());
    }

    @Test
    void shouldGetCarByIdThroughController() throws Exception {

        Car car = new Car(
                "Kia",
                "K5",
                2023,
                30000,
                new BigDecimal("22000000.00")
        );

        Car savedCar = carRepository.save(car);

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        mockMvc.perform(MockMvcRequestBuilders.get("/api/cars/" + savedCar.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.brand").value("Kia"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.model").value("K5"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.productionYear").value(2023));
    }

    @Test
    void shouldUpdateCarThroughController() throws Exception {

        Car car = new Car(
                "Kia",
                "K5",
                2022,
                40000,
                new BigDecimal("18000000.00")
        );

        Car savedCar = carRepository.save(car);

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        String requestBody = """
            {
                "brand": "Hyundai",
                "model": "Sonata",
                "productionYear": 2024,
                "mileageKm": 15000,
                "price": 25000000.00
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.put("/api/cars/" + savedCar.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.brand").value("Hyundai"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.model").value("Sonata"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.productionYear").value(2024))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.mileageKm").value(15000));
    }

    @Test
    void shouldDeleteCarThroughController() throws Exception {

        Car car = new Car(
                "BMW",
                "320i",
                2021,
                50000,
                new BigDecimal("30000000.00")
        );

        Car savedCar = carRepository.save(car);

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/cars/" + savedCar.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        assertTrue(carRepository.findById(savedCar.getId()).isEmpty());
    }

    @Test
    void shouldReturn404WhenCarDoesNotExist() throws Exception {

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        mockMvc.perform(MockMvcRequestBuilders.get("/api/cars/999999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistingCar() throws Exception {

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        String requestBody = """
            {
                "brand": "BMW",
                "model": "320i",
                "productionYear": 2022,
                "mileageKm": 50000,
                "price": 30000000.00
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.put("/api/cars/999999")
                        .header("Authorization", "Bearer " + token)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenDeletingNonExistingCar() throws Exception {

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/cars/999999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenCreatingCarWithBlankBrand() throws Exception {

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        String requestBody = """
            {
                "brand": "",
                "model": "K5",
                "productionYear": 2023,
                "mileageKm": 30000,
                "price": 22000000.00
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/cars")
                .header("Authorization", "Bearer " + token)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

    }

    @Test
    void shouldReturn400WhenCreatingCarWithWhitespaceBrand() throws Exception {

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        String requestBody = """
            {
                "brand": "   ",
                "model": "K5",
                "productionYear": 2023,
                "mileageKm": 30000,
                "price": 22000000.00
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/cars")
                        .header("Authorization", "Bearer " + token)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

    }

    @Test
    void shouldReturn400WhenCreatingCarWithNegativeMileage() throws Exception {

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        String requestBody = """
            {
                "brand": "Kia",
                "model": "K5",
                "productionYear": 2023,
                "mileageKm": -1,
                "price": 22000000.00
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/cars")
                        .header("Authorization", "Bearer " + token)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

    }

    @Test
    void shouldReturn400WhenCreatingCarWithInvalidProductionYear() throws Exception {

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        String requestBody = """
            {
                "brand": "Kia",
                "model": "K5",
                "productionYear": 1899,
                "mileageKm": 30000,
                "price": 22000000.00
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/cars")
                        .header("Authorization", "Bearer " + token)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

    }

    @Test
    void shouldReturn400WhenCreatingCarWithNegativePrice() throws Exception {

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        String requestBody = """
            {
                "brand": "Kia",
                "model": "K5",
                "productionYear": 2023,
                "mileageKm": 30000,
                "price": -1.00
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/cars")
                        .header("Authorization", "Bearer " + token)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

    }

    @Test
    void shouldReturn400WhenUpdatingCarWithNegativePrice() throws Exception {

        Car car = new Car(
                "Kia",
                "K5",
                2023,
                30000,
                new BigDecimal("22000000.00")
        );

        Car savedCar = carRepository.save(car);

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        String requestBody = """
            {
                "brand": "Kia",
                "model": "K5",
                "productionYear": 2023,
                "mileageKm": 30000,
                "price": -1.00
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.put("/api/cars/" + savedCar.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

    }

    @Test
    void shouldReturn400WhenCreatingCarWithNullPrice() throws Exception {

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        String requestBody = """
            {
                "brand": "Kia",
                "model": "K5",
                "productionYear": 2023,
                "mileageKm": 30000,
                "price": null
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/cars")
                        .header("Authorization", "Bearer " + token)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenCreatingCarWithNullBrand() throws Exception {

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        String requestBody = """
            {
                "brand": null,
                "model": "K5",
                "productionYear": 2023,
                "mileageKm": 30000,
                "price": 22000000.00
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/cars")
                        .header("Authorization", "Bearer " + token)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenCreatingCarWithBlankModel() throws Exception {

        User user = new User(
                "buyer@example.com",
                "password123",
                "Buyer",
                "User"
        );
        user.setRole(UserRole.BUYER);

        when(userRepository.findByEmail("buyer@example.com"))
                .thenReturn(Optional.of(user));

        String token = jwtService.generateToken("buyer@example.com");

        String requestBody = """
            {
                "brand": "Kia",
                "model": "   ",
                "productionYear": 2023,
                "mileageKm": 30000,
                "price": 22000000.00
            }
            """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/cars")
                        .header("Authorization", "Bearer " + token)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }
}
