package com.example.aulascentros.services;

import com.example.aulascentros.entities.Centro;
import com.example.aulascentros.repositories.CentroRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CentroService {

    private final CentroRepository centroRepository;

    public CentroService(CentroRepository centroRepository) {
        this.centroRepository = centroRepository;
    }

    public List<Centro> findAll() {
        return centroRepository.findAll();
    }

    public Optional<Centro> findById(Long id) {
        return centroRepository.findById(id);
    }

    public Centro save(Centro centro) {
        return centroRepository.save(centro);
    }

    public void deleteById(Long id) {
        centroRepository.deleteById(id);
    }
}
