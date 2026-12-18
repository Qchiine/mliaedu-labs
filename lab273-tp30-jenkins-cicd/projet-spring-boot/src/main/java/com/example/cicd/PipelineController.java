package com.example.cicd;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PipelineController {

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of(
                "service", "ci-cd-demo",
                "statut", "operationnel",
                "pipeline", "Jenkins"
        );
    }

    @GetMapping("/etapes")
    public List<String> etapes() {
        return List.of("Git Clone", "Build", "Docker Build", "Deploy", "Smoke Test");
    }
}
