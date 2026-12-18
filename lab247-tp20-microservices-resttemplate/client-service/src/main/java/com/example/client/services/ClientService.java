package com.example.client.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.client.entities.Client;
import com.example.client.exceptions.ClientIntrouvableException;
import com.example.client.repositories.ClientRepository;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Client findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant est obligatoire.");
        }
        return clientRepository.findById(id)
                .orElseThrow(() -> new ClientIntrouvableException(id));
    }

    public Client addClient(Client client) {
        client.setId(null);
        return clientRepository.save(client);
    }
}