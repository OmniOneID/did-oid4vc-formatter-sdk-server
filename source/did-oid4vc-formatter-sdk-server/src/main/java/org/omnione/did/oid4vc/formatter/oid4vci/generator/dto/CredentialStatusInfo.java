/*
 * Copyright 2026 OmniOne.
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package org.omnione.did.oid4vc.formatter.oid4vci.generator.dto;

import java.util.Map;

/** Issuer-signed status list reference used during credential generation. */
public record CredentialStatusInfo(String uri, long index) {

    public CredentialStatusInfo {
        if (uri == null || uri.isBlank()) {
            throw new IllegalArgumentException("Credential status URI cannot be null or blank");
        }
        if (index < 0) {
            throw new IllegalArgumentException("Credential status index cannot be negative");
        }
    }

    public Map<String, Object> asStatusClaim() {
        return Map.of("status_list", Map.of("uri", uri, "idx", index));
    }
}
