package com.inventory.pos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Unit entity represents measurement units (e.g., "piece", "kg", "liter", "box", "carton")
 * Each product has exactly one base unit, and may have multiple packaging units.
 */
@Entity
@Table(name = "units")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Unit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    public Unit(String name) {
        this.name = name;
    }
}
