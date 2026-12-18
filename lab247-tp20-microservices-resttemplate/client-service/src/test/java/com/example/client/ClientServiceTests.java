package com.example.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.client.entities.Client;
import com.example.client.exceptions.ClientIntrouvableException;
import com.example.client.repositories.ClientRepository;
import com.example.client.services.ClientService;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false"
})
@AutoConfigureMockMvc
class ClientServiceTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientService service;

    @Autowired
    private ClientRepository repository;

    @BeforeEach
    void vider() {
        repository.deleteAll();
    }

    @Test
    void post_creeUnClientEtRenvoie201() throws Exception {
        mockMvc.perform(post("/api/client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Ali\",\"age\":30}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Ali"))
                .andExpect(jsonPath("$.id").isNumber());

        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void get_retourneLaListeDesClients() throws Exception {
        service.addClient(new Client(null, "Ali", 30f));
        service.addClient(new Client(null, "Amal", 28f));

        mockMvc.perform(get("/api/client"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getById_retourneLeClient() throws Exception {
        Client cree = service.addClient(new Client(null, "Kamal", 40f));

        mockMvc.perform(get("/api/client/" + cree.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Kamal"))
                .andExpect(jsonPath("$.age").value(40.0));
    }

    @Test
    void getById_renvoie404SiAbsent() throws Exception {
        mockMvc.perform(get("/api/client/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findById_leveUneExceptionSiAbsent() {
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(ClientIntrouvableException.class)
                .hasMessageContaining("999");
    }

    @Test
    void post_refuseUnNomVide() throws Exception {
        mockMvc.perform(post("/api/client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"age\":30}"))
                .andExpect(status().isBadRequest());
    }
}