/*
 * File: RentalService.java
 * Purpose: Handles business logic for managing Rental transactions.
 * Implementation: Implements IService<Rental>. Uses FileRepository to persist rental data to "rentals.json".
 *                 Includes additional logic for filtering rentals by customer.
 */
package com.carrental.service;

import com.carrental.dao.FileRepository;
import com.carrental.model.Rental;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class RentalService implements IService<Rental> {
    private final FileRepository<Rental> rentalRepo;

    public RentalService() {
        Type rentalListType = new TypeToken<ArrayList<Rental>>() {
        }.getType();
        this.rentalRepo = new FileRepository<>("rentals.json", rentalListType);
    }

    @Override
    public List<Rental> getAll() {
        return rentalRepo.findAll();
    }

    @Override
    public Optional<Rental> getById(String id) {
        return rentalRepo.findAll().stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public List<Rental> getRentalsByCustomer(String customerId) {
        return getAll().stream()
                .filter(r -> r.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    @Override
    public void add(Rental item) {
        List<Rental> rentals = rentalRepo.findAll();
        rentals.add(item);
        rentalRepo.save(rentals);
    }

    @Override
    public void update(Rental item) {
        List<Rental> rentals = rentalRepo.findAll();
        for (int i = 0; i < rentals.size(); i++) {
            if (rentals.get(i).getId().equals(item.getId())) {
                rentals.set(i, item);
                rentalRepo.save(rentals);
                return;
            }
        }
    }

    @Override
    public void delete(String id) {
        List<Rental> rentals = rentalRepo.findAll();
        if (rentals.removeIf(r -> r.getId().equals(id))) {
            rentalRepo.save(rentals);
        }
    }
}
