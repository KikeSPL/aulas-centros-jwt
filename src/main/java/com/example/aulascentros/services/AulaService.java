package com.example.aulascentros.services;

import com.example.aulascentros.entities.Aula;
import com.example.aulascentros.repositories.AulaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AulaService {

    private final AulaRepository aulaRepository;

    public AulaService(AulaRepository aulaRepository) {
        this.aulaRepository = aulaRepository;
    }

    public List<Aula> findAll() {
        return aulaRepository.findAll();
    }

    public Optional<Aula> findById(Long id) {
        return aulaRepository.findById(id);
    }

    public Aula save(Aula aula) {
        return aulaRepository.save(aula);
    }

    public void deleteById(Long id) {
        aulaRepository.deleteById(id);
    }
}
