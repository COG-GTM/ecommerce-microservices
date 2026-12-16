package com.ibatulanand.inventoryservice;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class InventoryServiceApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void main_runsSpringApplication() {
        try (MockedStatic<SpringApplication> mocked = Mockito.mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(InventoryServiceApplication.class, new String[]{}))
                    .thenReturn(null);
            InventoryServiceApplication.main(new String[]{});
            mocked.verify(() -> SpringApplication.run(InventoryServiceApplication.class, new String[]{}));
        }
    }

}
