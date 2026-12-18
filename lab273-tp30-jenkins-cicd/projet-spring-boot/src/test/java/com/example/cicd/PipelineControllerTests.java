package com.example.cicd;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PipelineControllerTests {

    @Autowired
    private PipelineController controller;

    @Test
    void leStatutEstOperationnel() {
        assertThat(controller.status()).containsEntry("statut", "operationnel");
    }

    @Test
    void lePipelineExposeCinqEtapes() {
        assertThat(controller.etapes()).hasSize(5).startsWith("Git Clone");
    }
}
