/*
 * File: CarService.java
 * Purpose: Handles business logic for managing Car entities.
 * Implementation: Implements IService<Car>. Uses FileRepository to persist car data to a JSON file.
 *                 Provides CRUD operations for Car objects.
 */
package com.carrental.service;

import com.carrental.dao.FileRepository;
import com.carrental.model.Car;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CarService implements IService<Car> {
    private final FileRepository<Car> carRepo;

    public CarService() {
        Type carListType = new TypeToken<ArrayList<Car>>() {
        }.getType();
        this.carRepo = new FileRepository<>("cars.json", carListType);
    }

    @Override
    public List<Car> getAll() {
        return carRepo.findAll();
    }

    @Override
    public Optional<Car> getById(String id) {
        return carRepo.findAll().stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    @Override
    public void add(Car item) {
        List<Car> cars = carRepo.findAll();
        cars.add(item);
        carRepo.save(cars);
    }

    @Override
    public void update(Car item) {
        List<Car> cars = carRepo.findAll();
        for (int i = 0; i < cars.size(); i++) {
            if (cars.get(i).getId().equals(item.getId())) {
                cars.set(i, item);
                carRepo.save(cars);
                return;
            }
        }
    }

    @Override
    public void delete(String id) {
        List<Car> cars = carRepo.findAll();
        if (cars.removeIf(c -> c.getId().equals(id))) {
            carRepo.save(cars);
        }
    }
}
