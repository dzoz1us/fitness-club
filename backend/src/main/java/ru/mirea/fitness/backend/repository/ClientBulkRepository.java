package ru.mirea.fitness.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.mirea.fitness.backend.entity.Client;

import java.util.Collection;

public interface ClientBulkRepository extends JpaRepository<Client, Long> {

    @Modifying
    @Query("""
            UPDATE Client c
            SET c.archived = true
            WHERE c.id IN :clientIds
              AND c.archived = false
            """)
    int archiveClients(@Param("clientIds") Collection<Long> clientIds);

    @Modifying
    @Query("""
            UPDATE Client c
            SET c.archived = false
            WHERE c.id IN :clientIds
              AND c.archived = true
            """)
    int restoreClients(@Param("clientIds") Collection<Long> clientIds);
}