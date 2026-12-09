package com.trupper.service;

import com.trupper.domain.Client;
import com.trupper.repository.ClientRepository;
import com.trupper.web.Dtos.ClientRequest;
import com.trupper.web.Dtos.ClientResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClientService {

    private final ClientRepository repo;

    public ClientService(ClientRepository repo) {
        this.repo = repo;
    }

    public ClientResponse create(ClientRequest r) {
        Client c = new Client();
        apply(c, r);
        return ClientResponse.of(repo.saveAndFlush(c));
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> findAll() {
        return repo.findAll().stream().map(ClientResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse findById(Long id) {
        return ClientResponse.of(get(id));
    }

    @Transactional(readOnly = true)
    public ClientResponse findByRfc(String rfc) {
        return repo.findByRfc(rfc).map(ClientResponse::of)
                .orElseThrow(() -> new NotFoundException("Client with RFC " + rfc + " not found"));
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> search(String query) {
        String q = query == null ? "" : query.trim();
        return repo.findByNameContainingIgnoreCaseOrRfcContainingIgnoreCase(q, q)
                .stream().map(ClientResponse::of).toList();
    }

    /** Partial update: only non-null arguments are changed. */
    public ClientResponse patch(Long id, String name, String rfc, String rs) {
        Client c = get(id);
        if (name != null) c.setName(name);
        if (rfc != null) c.setRfc(rfc);
        if (rs != null) c.setRs(rs);
        return ClientResponse.of(repo.saveAndFlush(c));
    }

    public ClientResponse update(Long id, ClientRequest r) {
        Client c = get(id);
        apply(c, r);
        return ClientResponse.of(repo.saveAndFlush(c));
    }

    public void delete(Long id) {
        repo.delete(get(id));
        repo.flush(); // surfaces FK violations (client with orders) here
    }

    Client get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Client", id));
    }

    private void apply(Client c, ClientRequest r) {
        c.setName(r.name());
        c.setRfc(r.rfc());
        c.setRs(r.rs());
    }
}
