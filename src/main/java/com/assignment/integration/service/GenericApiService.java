package com.assignment.integration.service;

import com.assignment.integration.entity.ApiConfig;
import com.assignment.integration.entity.TempUser;
import com.assignment.integration.repository.TempUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class GenericApiService {

    private static final Logger log = LoggerFactory.getLogger(GenericApiService.class);

    private final RestTemplate restTemplate = new RestTemplate();
    private final TempUserRepository tempUserRepository;

    public GenericApiService(TempUserRepository repo) {
        this.tempUserRepository = repo;
    }

    public void fetchUsers(ApiConfig config) {

        log.info("Calling external API: {}", config.getUrl());

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(config.getAuthToken());
        headers.set("Accept", "application/json");

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                config.getUrl(),
                HttpMethod.valueOf(config.getHttpMethod()),
                entity,
                Map.class
        );

        Map body = response.getBody();
        if (body == null) {
            throw new RuntimeException("Empty response from API");
        }

        // ✅ CASE 1: collection list
        if (body.containsKey("collection")) {
            List<Map<String, Object>> collection =
                    (List<Map<String, Object>>) body.get("collection");

            for (Map<String, Object> item : collection) {
                if (item.containsKey("user")) {
                    saveUser((Map<String, Object>) item.get("user"));
                } else {
                    saveUser(item);
                }
            }
            log.info("Saved {} users from collection", collection.size());
            return;
        }

        // ✅ CASE 2: Calendly /users/me → resource object
        if (body.containsKey("resource")) {
            saveUser((Map<String, Object>) body.get("resource"));
            log.info("Saved single Calendly user");
            return;
        }

        throw new RuntimeException("Unsupported response structure from external API");
    }

    private void saveUser(Map<String, Object> userMap) {
        TempUser user = new TempUser();
        user.setExternalId((String) userMap.get("uri"));
        user.setName((String) userMap.get("name"));
        user.setEmail((String) userMap.get("email"));
        tempUserRepository.save(user);
    }
}


