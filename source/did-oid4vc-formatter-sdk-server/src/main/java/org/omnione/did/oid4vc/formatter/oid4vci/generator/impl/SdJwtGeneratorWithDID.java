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

import java.security.PublicKey;
import java.util.Map;
import org.bouncycastle.util.encoders.Base64;
import org.omnione.did.oid4vc.formatter.exception.FormatterErrorCode;
import org.omnione.did.oid4vc.formatter.exception.FormatterException;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.VcGenerator;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.VcFormat;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.dto.IssuerKeyInfo;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.dto.CredentialStatusInfo;
import org.omnione.did.oid4vc.formatter.util.KeyUtil;
import org.omnione.did.sdjwt.core.oid4vci.CompactSigner;
import org.omnione.did.sdjwt.core.oid4vci.OID4VCIssuer;

@VcFormat("dc+sd-jwt-did")
public class SdJwtGeneratorWithDID implements VcGenerator {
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
        System.out.println("SdJwtGeneratorWithDID generate");
        try {
            String issuerPublicKey = keyInfo.getPublicKey();
            Map<String, Object> proofJwk = keyInfo.getProofJwk();
            String issuerKid = keyInfo.getIssuerKid();
            String issuerKeyAlgorithm = keyInfo.getIssuerKeyAlgorithm();
            String credentialSchemaUrl = keyInfo.getCredentialSchemaUrl(); //"urn.eu.pid.1"

            org.omnione.did.oid4vc.formatter.oid4vci.generator.CompactSigner commonSigner = keyInfo.getCompactSigner();
            PublicKey publicKeyObject = KeyUtil.getPublicKeyObject(proofJwk);

            // Bridge to SD-JWT specific CompactSigner
            CompactSigner sdjwtSigner = (kid, hash) -> {
                try {
                    return commonSigner.sign(kid, hash);
                } catch (Exception e) {
                    throw new RuntimeException("SD-JWT signing failed", e);
                }
            };

            OID4VCIssuer issuer = new OID4VCIssuer(sdjwtSigner, issuerKid, issuerKeyAlgorithm);
            return issuerSignedClaims == null
                    ? issuer.issueCredential(
                            credentialSchemaUrl, claims, publicKeyObject, issuerPublicKey)
                    : issuer.issueCredentialWithIssuerSignedClaims(
                            credentialSchemaUrl, claims, issuerSignedClaims,
                            publicKeyObject, issuerPublicKey);
        } catch (Exception e) {
            throw new FormatterException(FormatterErrorCode.ERR_CODE_VC_GENERATE_FAILED, "Failed to generate SD-JWT credential", e);
        }
    }
}
