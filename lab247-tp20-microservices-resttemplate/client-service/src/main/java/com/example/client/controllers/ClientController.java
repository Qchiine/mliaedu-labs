package com.example.client.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.client.entities.Client;
import com.example.client.exceptions.ClientIntrouvableException;
import com.example.client.services.ClientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/client")
public class ClientController {

    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    @GetMapping
    public List<Client> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Client findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<Client> save(@RequestBody @Valid Client client) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addClient(client));
    }

    @ExceptionHandler(ClientIntrouvableException.class)
    public ResponseEntity<String> clientIntrouvable(ClientIntrouvableException erreur) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erreur.getMessage());
    }
}