package com.example.aulascentros.entities;


import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "aulas")
public class Aula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer numeroAula;
    private Boolean esAulaOrdenadores;
    private String comentarios;
    private LocalDate fechaAlta;
    private LocalDate fechaModificacion;

    @ManyToOne
    @JoinColumn(name = "centro_id")
    @JsonBackReference
    private Centro centro;


    @PrePersist
    protected void onCreate() {
        this.fechaAlta = LocalDate.now();
        this.fechaModificacion = LocalDate.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.fechaModificacion = LocalDate.now();
    }



}
