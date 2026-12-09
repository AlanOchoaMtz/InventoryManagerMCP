package com.trupper.web;

import com.trupper.service.ClientService;
import com.trupper.web.Dtos.ClientRequest;
import com.trupper.web.Dtos.ClientResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ClientResponse create(@Valid @RequestBody ClientRequest r) { return service.create(r); }

    @GetMapping
    List<ClientResponse> list() { return service.findAll(); }

    @GetMapping("/{id}")
    ClientResponse get(@PathVariable Long id) { return service.findById(id); }

    @PutMapping("/{id}")
    ClientResponse update(@PathVariable Long id, @Valid @RequestBody ClientRequest r) { return service.update(id, r); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) { service.delete(id); }
}
