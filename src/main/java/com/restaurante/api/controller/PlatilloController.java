
package com.restaurante.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.restaurante.api.entity.Platillo;
import com.restaurante.api.repository.PlatilloRepository;

@RestController
@RequestMapping("/api/platillos")
public class PlatilloController {

    private final PlatilloRepository platilloRepository;

    public PlatilloController(
            PlatilloRepository platilloRepository) {
        this.platilloRepository = platilloRepository;
    }

    // Consultar todos los platillos
    @GetMapping
    public List<Platillo> obtenerPlatillos() {
        return platilloRepository.findAll();
    }

    // Registrar un nuevo platillo
    @PostMapping
    public Platillo registrarPlatillo(@RequestBody Platillo platillo) {
        platillo.setIdPlatillo(null);
        return platilloRepository.save(platillo);
    }

@PutMapping("/{id}")
public Platillo actualizarPlatillo(
        @PathVariable Integer id,
        @RequestBody Platillo datos) {

    Platillo platillo = platilloRepository.findById(id)
            .orElseThrow(() ->
                    new org.springframework.web.server.ResponseStatusException(
                            org.springframework.http.HttpStatus.NOT_FOUND,
                            "Platillo no encontrado"
                    )
            );

    platillo.setNombre(datos.getNombre());
    platillo.setPrecio(datos.getPrecio());
    platillo.setDisponible(datos.getDisponible());
    platillo.setIdMenu(datos.getIdMenu());
    platillo.setIdCategoria(datos.getIdCategoria());

    return platilloRepository.save(platillo);
}

@PatchMapping("/{id}/disponibilidad")
public Platillo cambiarDisponibilidad(
        @PathVariable Integer id,
        @RequestParam Boolean disponible) {

    Platillo platillo = platilloRepository.findById(id)
            .orElseThrow(() ->
                    new org.springframework.web.server.ResponseStatusException(
                            org.springframework.http.HttpStatus.NOT_FOUND,
                            "Platillo no encontrado"
                    )
            );

    platillo.setDisponible(disponible);

    return platilloRepository.save(platillo);
}

@GetMapping("/{id}")
public Platillo obtenerPlatilloPorId(
        @PathVariable Integer id) {

    return platilloRepository.findById(id)
            .orElseThrow(() ->
                    new org.springframework.web.server.ResponseStatusException(
                            org.springframework.http.HttpStatus.NOT_FOUND,
                            "Platillo no encontrado"
                    )
            );
}

}
