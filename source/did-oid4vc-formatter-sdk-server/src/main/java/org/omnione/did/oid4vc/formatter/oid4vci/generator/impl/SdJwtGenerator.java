/*
 * Copyright 2026 OmniOne.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.omnione.did.oid4vc.formatter.oid4vci.generator.impl;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.omnione.did.oid4vc.formatter.exception.FormatterErrorCode;
import org.omnione.did.oid4vc.formatter.exception.FormatterException;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.VcGenerator;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.VcFormat;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.dto.IssuerKeyInfo;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.dto.CredentialStatusInfo;
import org.omnione.did.sdjwt.core.oid4vci.CompactSigner;
import org.omnione.did.sdjwt.core.oid4vci.OID4VCIssuer;

@VcFormat("dc+sd-jwt")
public class SdJwtGenerator implements VcGenerator {
    @Override
    public String generate(Map<String, Object> claims, IssuerKeyInfo keyInfo) throws FormatterException {
        return generateInternal(claims, keyInfo, null);
    }

    @Override
    public String generate(Map<String, Object> claims, IssuerKeyInfo keyInfo,
                           CredentialStatusInfo status) throws FormatterException {
        return generateInternal(claims, keyInfo, Map.of("status", status.asStatusClaim()));
    }

    private String generateInternal(Map<String, Object> claims, IssuerKeyInfo keyInfo,
                                    Map<String, Object> issuerSignedClaims)
            throws FormatterException {
        System.out.println("SdJwtGenerator generate");
        try {
            String privateKey = keyInfo.getPrivateKey();
            String publicKey = keyInfo.getPublicKey();
            
            // Extract proofJwk from keyInfo
            Map<String, Object> proofJwk = keyInfo.getProofJwk();

            String issuerKid = keyInfo.getIssuerKid();
            String issuerKeyAlgorithm = keyInfo.getIssuerKeyAlgorithm();
            String credentialSchemaUrl = keyInfo.getCredentialSchemaUrl(); //"urn.eu.pid.1"
            org.omnione.did.oid4vc.formatter.oid4vci.generator.CompactSigner commonSigner = keyInfo.getCompactSigner();

            List<String> x5cChainList = keyInfo.getX5cList();
            if (x5cChainList == null || x5cChainList.isEmpty()) {
                x5cChainList = getX5cHeader();
            }

            // Bridge to SD-JWT specific CompactSigner
            CompactSigner sdjwtSigner = (kid, hash) -> {
                try {
                    return commonSigner.sign(kid, hash);
                } catch (Exception e) {
                    throw new RuntimeException("SD-JWT signing failed", e);
                }
            };

            OID4VCIssuer issuer = new OID4VCIssuer(sdjwtSigner, "assert", issuerKeyAlgorithm, "https://opendid-issuer.dev", x5cChainList);

            if (proofJwk != null) {
                System.out.println("Converting JWK from proof to self-signed x5c for holder binding");
                return issuerSignedClaims == null
                        ? issuer.issueCredential(credentialSchemaUrl, claims, proofJwk)
                        : issuer.issueCredentialWithIssuerSignedClaims(
                                credentialSchemaUrl, claims, issuerSignedClaims, proofJwk);
            } else {
                List<String> holderX5cChain = keyInfo.getHolderX5c();
                if (holderX5cChain == null || holderX5cChain.isEmpty()) {
                    holderX5cChain = getHolderX5cHeader();
                }
                System.out.println("Using default holder.crt for holder binding (cnf)");
                return issuerSignedClaims == null
                        ? issuer.issueCredential(credentialSchemaUrl, claims, holderX5cChain)
                        : issuer.issueCredentialWithIssuerSignedClaims(
                                credentialSchemaUrl, claims, issuerSignedClaims, holderX5cChain);
            }
        } catch (Exception e) {
            throw new FormatterException(FormatterErrorCode.ERR_CODE_VC_GENERATE_FAILED, "Failed to generate SD-JWT credential", e);
        }
    }

    public List<String> getX5cHeader() throws Exception {
        List<String> x5c = new ArrayList<>();
        x5c.add(loadCertBase64("issuer.crt"));
        x5c.add(loadCertBase64("intermediate.crt"));
        return x5c;
    }

    public List<String> getHolderX5cHeader() throws Exception {
        List<String> x5c = new ArrayList<>();
        x5c.add(loadCertBase64("holder.crt"));
        return x5c;
    }

    private String loadCertBase64(String path) throws Exception {
        String pem = new String(Files.readAllBytes(Paths.get(path)));
        return pem.replace("-----BEGIN CERTIFICATE-----", "")
                .replace("-----END CERTIFICATE-----", "")
                .replaceAll("\\s", "");
    }
}
