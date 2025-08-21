package com.example.sms.Services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.sms.Models.Locations;
import com.example.sms.Repositories.LocationsRepository;

@Service
public class LocationsService {

    @Autowired
    private LocationsRepository locationsRepository;

    // Get all locations
    public List<Locations> getAllLocations() {
        return locationsRepository.findAll();
    }

    // Get location by ID
    public Optional<Locations> getLocationById(Integer id) {
        return locationsRepository.findById(id);
    }

    // Add new location
    public Locations addLocation(Locations location) {
        return locationsRepository.save(location);
    }

    // Update existing location
    public Locations updateLocation(Integer id, Locations updatedLocation) {
        return locationsRepository.findById(id)
            .map(existingLocation -> {
                if (updatedLocation.getLocationName() != null) {
                    existingLocation.setLocationName(updatedLocation.getLocationName());
                }
                return locationsRepository.save(existingLocation);
            })
            .orElse(null);
    }

    // Delete location
    public boolean deleteLocation(Integer id) {
        if (locationsRepository.existsById(id)) {
            locationsRepository.deleteById(id);
            return true;
        }
        return false;
    }
}