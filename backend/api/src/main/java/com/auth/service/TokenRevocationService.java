package com.auth.service;

import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenRevocationService {

    private final Set<String> revokedTokenIds = ConcurrentHashMap.newKeySet();

    public void revoke(String jti) {
        if (jti != null) revokedTokenIds.add(jti);
    }

    public boolean isRevoked(String jti) {
        return jti != null && revokedTokenIds.contains(jti);
    }
}
