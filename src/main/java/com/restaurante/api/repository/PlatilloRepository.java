
package com.restaurante.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.restaurante.api.entity.Platillo;

public interface PlatilloRepository
        extends JpaRepository<Platillo, Integer> {

}
