
package com.restaurante.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.restaurante.api.dto.PedidoRequest;
import com.restaurante.api.entity.DetallePedido;
import com.restaurante.api.entity.Pedido;
import com.restaurante.api.repository.DetallePedidoRepository;
import com.restaurante.api.repository.PedidoRepository;
import com.restaurante.api.service.PedidoService;

import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

  
private final PedidoRepository pedidoRepository;
private final DetallePedidoRepository detallePedidoRepository;

private final PedidoService pedidoService;



public PedidoController(
        PedidoRepository pedidoRepository,
        DetallePedidoRepository detallePedidoRepository,
        PedidoService pedidoService) {

    this.pedidoRepository = pedidoRepository;
    this.detallePedidoRepository = detallePedidoRepository;
    this.pedidoService = pedidoService;
}


    // Consultar todos los pedidos
    @GetMapping
    public List<Pedido> obtenerPedidos() {
        return pedidoRepository.findAll();
    }

    // Consultar un pedido por su ID
    @GetMapping("/{id}")
    public Pedido obtenerPedidoPorId(@PathVariable Integer id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Pedido no encontrado"
                        )
                );
    }

@GetMapping("/{id}/detalles")
public List<DetallePedido> obtenerDetallesPedido(
        @PathVariable Integer id) {

    if (!pedidoRepository.existsById(id)) {
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Pedido no encontrado"
        );
    }

    return detallePedidoRepository.findByIdPedido(id);
}

@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public Pedido registrarPedido(@Valid @RequestBody PedidoRequest datos) {
    return pedidoService.registrarPedido(datos);
}

@PatchMapping("/{id}/estado")
public Pedido cambiarEstado(
        @PathVariable Integer id,
        @RequestParam String estado) {

    return pedidoService.cambiarEstado(id, estado);
}


}
