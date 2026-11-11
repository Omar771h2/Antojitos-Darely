
package com.restaurante.api.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.restaurante.api.dto.DetallePedidoRequest;
import com.restaurante.api.dto.PedidoRequest;
import com.restaurante.api.entity.DetallePedido;
import com.restaurante.api.entity.Pedido;
import com.restaurante.api.entity.Platillo;
import com.restaurante.api.repository.DetallePedidoRepository;
import com.restaurante.api.repository.PedidoRepository;
import com.restaurante.api.repository.PlatilloRepository;

@Service
public class PedidoService {

 
private final PlatilloRepository platilloRepository;
private final PedidoRepository pedidoRepository;
private final DetallePedidoRepository detallePedidoRepository;

public PedidoService(
        PlatilloRepository platilloRepository,
        PedidoRepository pedidoRepository,
        DetallePedidoRepository detallePedidoRepository) {

    this.platilloRepository = platilloRepository;
    this.pedidoRepository = pedidoRepository;
    this.detallePedidoRepository = detallePedidoRepository;
}


    public BigDecimal calcularSubtotal(
            Integer idPlatillo,
            Integer cantidad) {

        if (cantidad == null || cantidad < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cantidad debe ser mayor que cero"
            );
        }

        Platillo platillo = platilloRepository.findById(idPlatillo)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Platillo no encontrado"
                        )
                );

        if (!Boolean.TRUE.equals(platillo.getDisponible())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El platillo no esta disponible"
            );
        }

        return platillo.getPrecio()
                .multiply(BigDecimal.valueOf(cantidad));
    }

@Transactional
public Pedido registrarPedido(PedidoRequest datos) {

    if (datos == null || datos.getDetalles() == null
            || datos.getDetalles().isEmpty()) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El pedido debe tener al menos un platillo"
        );
    }

    BigDecimal total = BigDecimal.ZERO;
    java.util.List<DetallePedido> detalles =
            new java.util.ArrayList<>();

    for (DetallePedidoRequest item : datos.getDetalles()) {

        if (item == null || item.getIdPlatillo() == null
                || item.getCantidad() == null
                || item.getCantidad() < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Los datos del platillo son invalidos"
            );
        }

        Platillo platillo = platilloRepository
                .findById(item.getIdPlatillo())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Platillo no encontrado"
                        )
                );

        if (!Boolean.TRUE.equals(platillo.getDisponible())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El platillo no esta disponible"
            );
        }

        if (platillo.getPrecio() == null
                || platillo.getPrecio().signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El precio del platillo es invalido"
            );
        }

        BigDecimal precio = platillo.getPrecio();
        BigDecimal subtotal = precio.multiply(
                BigDecimal.valueOf(item.getCantidad())
        );

        DetallePedido detalle = new DetallePedido();
        detalle.setIdPlatillo(item.getIdPlatillo());
        detalle.setCantidad(item.getCantidad());
        detalle.setPrecioUnitario(precio);
        detalle.setSubTotal(subtotal);
        detalle.setObservaciones(item.getObservaciones());

        detalles.add(detalle);
        total = total.add(subtotal);
    }

    Pedido pedido = new Pedido();
    pedido.setFechaPedido(LocalDate.now());
    pedido.setHoraPedido(LocalTime.now());
    pedido.setEstado("Pendiente");
    pedido.setIdCliente(datos.getIdCliente());
    pedido.setIdEmpleado(datos.getIdEmpleado());
    pedido.setIdMesa(datos.getIdMesa());
    pedido.setTotal(total);

    Pedido guardado = pedidoRepository.save(pedido);

    for (DetallePedido detalle : detalles) {
        detalle.setIdPedido(guardado.getIdPedido());
        detallePedidoRepository.save(detalle);
    }

    return guardado;
}

@Transactional
public Pedido cambiarEstado(Integer idPedido, String nuevoEstado) {

    Pedido pedido = pedidoRepository.findById(idPedido)
            .orElseThrow(() ->
                    new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Pedido no encontrado"
                    )
            );

    if (!"Pendiente".equals(nuevoEstado)
            && !"Completado".equals(nuevoEstado)) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Estado no valido"
        );
    }

    pedido.setEstado(nuevoEstado);

    return pedidoRepository.save(pedido);
}


}
