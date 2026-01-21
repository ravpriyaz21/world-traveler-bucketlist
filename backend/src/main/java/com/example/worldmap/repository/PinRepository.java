package com.example.worldmap.repository;

import com.example.worldmap.model.Pin;
import com.example.worldmap.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PinRepository extends JpaRepository<Pin, Long> {

    List<Pin> findByUser(User user);

    @Query("select p.countryCode as countryCode, count(p) as cnt from Pin p group by p.countryCode")
    List<Object[]> aggregateByCountry();
}
