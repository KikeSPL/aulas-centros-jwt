package com.example.aulascentros.controllers;

import com.example.aulascentros.entities.Aula;
import com.example.aulascentros.entities.Centro;
import com.example.aulascentros.services.AulaService;
import com.example.aulascentros.services.CentroService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;


import java.util.List;

@RestController
@RequestMapping("/api/centros")
public class CentroController {

    public final CentroService centroService;
    private final AulaService aulaService;

    public CentroController(CentroService centroService, AulaService aulaService) {
        this.centroService = centroService;
        this.aulaService = aulaService;
    }

    // Endpoint para listar todos los centros
    @GetMapping
    public List<Centro> getAllCentros() {
        return centroService.findAll();
    }

    // Endpoint para buscar un centro por su ID
    @GetMapping("/{id}")
    public ResponseEntity<Centro> getCentroById(@PathVariable Long id) {
        return centroService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Endpoint para crear un centro
    @PostMapping
    public ResponseEntity<Centro> createCentro(@RequestBody Centro centro) {
        Centro saved = centroService.save(centro);
        return ResponseEntity.ok(saved);
    }

    // Endpoint para actualizar un centro
    @PutMapping("/{id}")
    public ResponseEntity<Centro> updateCentro(@PathVariable Long id, @RequestBody Centro centro) {
        return centroService.findById(id)
                .map(existing -> {
                    existing.setNombre(centro.getNombre());
                    existing.setLocalidad(centro.getLocalidad());

                    Centro updated = centroService.save(existing);
                    return ResponseEntity.ok(updated);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Endpoint para borrar un centro (sin borrar sus aulas)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCentro(@PathVariable Long id) {

        var centroOpt = centroService.findById(id);

        // Si el centro no existe → 404
        if (centroOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Centro centro = centroOpt.get();

        // Antes de borrar el centro, desasociamos sus aulas
        if (centro.getAulas() != null) {
            centro.getAulas().forEach(aula -> {
                aula.setCentro(null);   // Aula queda huérfana
                aulaService.save(aula); // Guardamos la desasociación
            });
        }

        // Ahora sí, borramos el centro
        centroService.deleteById(id);

        return ResponseEntity.noContent().build(); // 204
    }



    // Añadir un aula a un centro
    @PostMapping("/{idCentro}/aulas/{idAula}")
    public ResponseEntity<?> addAulaToCentro(
            @PathVariable Long idCentro,
            @PathVariable Long idAula) {

        var centro = centroService.findById(idCentro);
        var aula = aulaService.findById(idAula);

        // Si centro no existe → 404
        if (centro.isEmpty()) {
            return ResponseEntity.status(404).body("Error: El centro no existe.");
        }

        // Si aula no existe → 404
        if (aula.isEmpty()) {
            return ResponseEntity.status(404).body("Error: El aula no existe.");
        }

        // Asignación
        Aula a = aula.get();
        Centro c = centro.get();

        a.setCentro(c);           // el aula ahora pertenece al centro
        aulaService.save(a);      // guardamos el cambio

        return ResponseEntity.ok("Aula asignada correctamente.");
    }

    // Endpoint para quitar un aula de un centro
    @DeleteMapping("/{idCentro}/aulas/{idAula}")
    public ResponseEntity<?> removeAulaFromCentro(
            @PathVariable Long idCentro,
            @PathVariable Long idAula) {

        // Buscamos el centro por ID
        var centroOpt = centroService.findById(idCentro);

        // Buscamos el aula por ID
        var aulaOpt = aulaService.findById(idAula);

        // Si el centro no existe → 404 Not Found
        if (centroOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Error: El centro no existe.");
        }

        // Si el aula no existe → 404 Not Found
        if (aulaOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Error: El aula no existe.");
        }

        var aula = aulaOpt.get();

        // Si el aula no está asociada a este centro → 409 Conflict
        if (aula.getCentro() == null || !aula.getCentro().getId().equals(idCentro)) {
            return ResponseEntity.status(409).body("Error: El aula no pertenece a este centro.");
        }

        // Desasociamos el aula del centro (dejamos centro = null)
        aula.setCentro(null);
        aulaService.save(aula);

        return ResponseEntity.ok("Aula quitada correctamente del centro.");
    }






}
