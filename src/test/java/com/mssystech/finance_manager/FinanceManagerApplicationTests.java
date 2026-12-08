package com.mssystech.finance_manager;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

@SpringBootTest
class FinanceManagerApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void mainDeveIniciarAplicacao() {

        String[] args = {};

        try (MockedStatic<SpringApplication> springApplication =
                Mockito.mockStatic(SpringApplication.class)) {

            FinanceManagerApplication.main(args);

            springApplication.verify(
                    () -> SpringApplication.run(
                            FinanceManagerApplication.class,
                            args
                    )
            );
        }
    }
}
