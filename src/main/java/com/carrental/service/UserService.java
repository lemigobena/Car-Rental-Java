/*
 * File: UserService.java
 * Purpose: Handles business logic for User management, covering both Admins and Customers.
 * Implementation: Implements IService<User>. Manages two separate repositories (admins.json and customers.json).
 *                 Handles user authentication and seeds default admin accounts if missing.
 */
package com.carrental.service;

import com.carrental.dao.FileRepository;
import com.carrental.model.Admin;
import com.carrental.model.Customer;
import com.carrental.model.User;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserService implements IService<User> {
    private final FileRepository<Admin> adminRepo;
    private final FileRepository<Customer> customerRepo;

    public UserService() {
        Type adminListType = new TypeToken<ArrayList<Admin>>() {
        }.getType();
        Type customerListType = new TypeToken<ArrayList<Customer>>() {
        }.getType();

        this.adminRepo = new FileRepository<>("admins.json", adminListType);
        this.customerRepo = new FileRepository<>("customers.json", customerListType);

        // Seed default admin and super admin
        List<Admin> admins = adminRepo.findAll();
        boolean changed = false;

        if (admins.stream().noneMatch(a -> a.getUsername().equals("admin"))) {
            admins.add(new Admin("admin-1", "admin", "admin", "Company"));
            changed = true;
        }

        if (admins.stream().noneMatch(a -> a.getUsername().equals("superadmin"))) {
            admins.add(new Admin("super-admin-1", "superadmin", "superadmin", "SUPER_ADMIN", "Company"));
            changed = true;
        }

        if (changed) {
            adminRepo.save(admins);
        }
    }

    public User authenticate(String username, String password) {
        Optional<Admin> admin = adminRepo.findAll().stream()
                .filter(u -> u.getUsername().equals(username) && u.validatePassword(password))
                .findFirst();
        if (admin.isPresent())
            return admin.get();

        Optional<Customer> customer = customerRepo.findAll().stream()
                .filter(u -> u.getUsername().equals(username) && u.validatePassword(password))
                .findFirst();
        return customer.orElse(null);
    }

    @Override
    public List<User> getAll() {
        List<User> users = new ArrayList<>();
        users.addAll(adminRepo.findAll());
        users.addAll(customerRepo.findAll());
        return users;
    }

    @Override
    public Optional<User> getById(String id) {
        Optional<Admin> admin = adminRepo.findAll().stream().filter(u -> u.getId().equals(id)).findFirst();
        if (admin.isPresent())
            return Optional.of(admin.get());

        Optional<Customer> customer = customerRepo.findAll().stream().filter(u -> u.getId().equals(id)).findFirst();
        return customer.map(c -> (User) c);
    }

    @Override
    public void add(User item) {
        if (item instanceof Admin) {
            List<Admin> admins = adminRepo.findAll();
            admins.add((Admin) item);
            adminRepo.save(admins);
        } else if (item instanceof Customer) {
            List<Customer> customers = customerRepo.findAll();
            customers.add((Customer) item);
            customerRepo.save(customers);
        }
    }

    @Override
    public void update(User item) {
        if (item instanceof Admin) {
            List<Admin> admins = adminRepo.findAll();
            for (int i = 0; i < admins.size(); i++) {
                if (admins.get(i).getId().equals(item.getId())) {
                    admins.set(i, (Admin) item);
                    adminRepo.save(admins);
                    return;
                }
            }
        } else if (item instanceof Customer) {
            List<Customer> customers = customerRepo.findAll();
            for (int i = 0; i < customers.size(); i++) {
                if (customers.get(i).getId().equals(item.getId())) {
                    customers.set(i, (Customer) item);
                    customerRepo.save(customers);
                    return;
                }
            }
        }
    }

    @Override
    public void delete(String id) {
        List<Admin> admins = adminRepo.findAll();
        if (admins.removeIf(u -> u.getId().equals(id))) {
            adminRepo.save(admins);
            return;
        }

        List<Customer> customers = customerRepo.findAll();
        if (customers.removeIf(u -> u.getId().equals(id))) {
            customerRepo.save(customers);
        }
    }
}
