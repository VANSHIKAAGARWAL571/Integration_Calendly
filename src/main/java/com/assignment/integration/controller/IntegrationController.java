package com.assignment.integration.controller;

import com.assignment.integration.entity.ApiConfig;
import com.assignment.integration.repository.ApiConfigRepository;
import com.assignment.integration.service.GenericApiService;
import org.springframework.web.bind.annotation.*;
import com.assignment.integration.entity.TempUser;
import com.assignment.integration.repository.TempUserRepository;
import java.util.List;



@RestController
@RequestMapping("/integrations")
public class IntegrationController {

    private final ApiConfigRepository configRepo;
    private final GenericApiService apiService;
    private final TempUserRepository tempUserRepository;

    public IntegrationController(
            ApiConfigRepository c,
            GenericApiService g,
            TempUserRepository t
    ) {
        this.configRepo = c;
        this.apiService = g;
        this.tempUserRepository = t;
    }

    /**
     * Saves integration configuration.
     *
     * Calendly example:
     * - URL: https://api.calendly.com/users/me
     * - Method: GET
     * - Auth: Bearer token
     *
     * This config is stored in DB and used dynamically at runtime.
     */
    @PostMapping("/config")
    public ApiConfig saveConfig(@RequestBody ApiConfig config) {
        return configRepo.save(config);
    }


    /**
     * Runs the integration using stored configuration.
     *
     * Calendly flow:
     * 1. Fetch config from DB
     * 2. Call Calendly API (/users/me)
     * 3. Parse response (single user or list)
     * 4. Store result in TEMP_USERS table
     */

    @PostMapping("/run/{id}")
    public String run(@PathVariable Long id) {
        ApiConfig config = configRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Integration config not found for id: " + id));
        apiService.fetchUsers(config);
        return "Integration executed";
    }

    /**
     * Returns all users fetched from external systems.
     *
     * For Calendly:
     * - /users/me → one record
     * - organization APIs → multiple records
     */
    @GetMapping("/users")
    public List<TempUser> getUsers() {
        return tempUserRepository.findAll();
    }
}
