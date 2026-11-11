
package com.restaurante.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurante.api.entity.Pedido;

public interface PedidoRepository
        extends JpaRepository<Pedido, Integer> {

}
