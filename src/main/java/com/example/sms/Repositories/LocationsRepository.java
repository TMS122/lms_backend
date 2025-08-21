package com.example.sms.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.sms.Models.Locations;

public interface LocationsRepository extends JpaRepository<Locations, Integer> {

}
