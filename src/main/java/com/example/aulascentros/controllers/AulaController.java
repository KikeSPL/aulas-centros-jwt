package com.example.aulascentros.controllers;

import com.example.aulascentros.entities.Aula;
import com.example.aulascentros.services.AulaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aulas")
public class AulaController {

    private final AulaService aulaService;

    public AulaController(AulaService aulaService) {
        this.aulaService = aulaService;
    }

    // Endpoint para listar todas las aulas
    @GetMapping
    public List<Aula> getAllAulas() {
        return aulaService.findAll();
    }

    // Endpoint para obtener un aula por ID
    @GetMapping("/{id}")
    public ResponseEntity<Aula> getAulaById(@PathVariable Long id) {
        return aulaService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Endpoint para crear un aula
    @PostMapping
    public ResponseEntity<Aula> createAula(@RequestBody Aula aula) {
        // Evitamos que el cliente asigne centro desde este endpoint
        aula.setCentro(null);

        Aula saved = aulaService.save(aula);
        return ResponseEntity.ok(saved);
    }


    // Endpoint para actualizar un aula
    @PutMapping("/{id}")
    public ResponseEntity<Aula> updateAula(
            @PathVariable Long id,
            @RequestBody Aula aula) {

        return aulaService.findById(id)
                .map(existing -> {
                    // Actualizamos los datos editables
                    existing.setNumeroAula(aula.getNumeroAula());
                    existing.setEsAulaOrdenadores(aula.getEsAulaOrdenadores());
                    existing.setComentarios(aula.getComentarios());

                    // No actualizamos el centro aquí
                    Aula updated = aulaService.save(existing);
                    return ResponseEntity.ok(updated);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    // Endpoint para borrar un aula
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAula(@PathVariable Long id) {
        return aulaService.findById(id)
                .map(existing -> {
                    aulaService.deleteById(id);
                    return ResponseEntity.noContent().build(); // 204
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
