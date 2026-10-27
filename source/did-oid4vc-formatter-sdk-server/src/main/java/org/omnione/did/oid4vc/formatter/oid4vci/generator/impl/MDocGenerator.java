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

import org.bouncycastle.util.encoders.Base64;
import org.omnione.did.mdoc.core.oid4vci.CompactSigner;
import org.omnione.did.mdoc.exception.MdocException;
import org.omnione.did.oid4vc.formatter.exception.FormatterErrorCode;
import org.omnione.did.oid4vc.formatter.exception.FormatterException;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.VcFormat;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.VcGenerator;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.dto.IssuerKeyInfo;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.dto.CredentialStatusInfo;
import org.omnione.did.oid4vc.formatter.util.KeyUtil;
import org.omnione.did.mdoc.core.oid4vci.OID4VCIssuer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.*;
import java.util.*;

@VcFormat("mso_mdoc")
public class MDocGenerator implements VcGenerator {
    private static final Logger log = LoggerFactory.getLogger(MDocGenerator.class);

    @Override
    public String generate(Map<String, Object> claims, IssuerKeyInfo keyInfo) throws FormatterException {
        return generateInternal(claims, keyInfo, Map.of());
    }

    @Override
    public String generate(Map<String, Object> claims, IssuerKeyInfo keyInfo,
                           CredentialStatusInfo status) throws FormatterException {
        return generateInternal(claims, keyInfo, Map.of("status", status.asStatusClaim()));
    }

    private String generateInternal(Map<String, Object> claims, IssuerKeyInfo keyInfo,
                                    Map<String, Object> msoExtensions) throws FormatterException {
        try {
            String publicKey = keyInfo.getPublicKey();
            PublicKey publicKeyObject = KeyUtil.getPublicKeyObject(KeyUtil.unCompressPublicKey(Base64.decode(publicKey)));
            Map<String, Object> proofJwk = keyInfo.getProofJwk();
            List<String> x5cChainList = keyInfo.getX5cList();

            org.omnione.did.oid4vc.formatter.oid4vci.generator.CompactSigner commonSigner = keyInfo.getCompactSigner();
            CompactSigner mdocSigner = (k, h) -> {
                try { return commonSigner.sign(k, h); }
                catch (Exception e) { throw new MdocException("Signing failed", e); }
            };

            String issuerKid = keyInfo.getIssuerKid();
            String issuerKeyAlgorithm = keyInfo.getIssuerKeyAlgorithm();
            String credentialSchemaUrl = keyInfo.getCredentialSchemaUrl();
            if (keyInfo.getCompactSigner() != null) {
                System.out.println("mDoc Signer");
                OID4VCIssuer issuer = new OID4VCIssuer(mdocSigner, issuerKid, issuerKeyAlgorithm, "https://opendid-issuer.dev", x5cChainList);

                if (proofJwk != null) {
                    return issuer.issueCredential(credentialSchemaUrl, claims, proofJwk, msoExtensions);
                } else {
                    return issuer.issueCredential(credentialSchemaUrl, claims, publicKeyObject, msoExtensions);
                }
            }
            else if (keyInfo.getPrivateKey() != null) {
                System.out.println("mDoc Private Key");
                PrivateKey issuerPrivateKey = KeyUtil.getPrivateKeyObject(Base64.decode(keyInfo.getPrivateKey()));

                OID4VCIssuer issuer = new OID4VCIssuer(issuerPrivateKey, issuerKid, x5cChainList);
                if (proofJwk != null) {
                    return issuer.issueCredential(credentialSchemaUrl, claims, proofJwk, true, msoExtensions);
                } else {
                    return issuer.issueCredential(credentialSchemaUrl, claims, publicKeyObject, true, msoExtensions);
                }
            } else {
                throw new FormatterException(FormatterErrorCode.ERR_CODE_VC_GENERATE_FAILED, "No signer (CompactSigner or PrivateKey) provided", null);
            }
        } catch (Exception e) {
            log.error("Error in generate: " + e.getMessage(), e);
            throw new FormatterException(FormatterErrorCode.ERR_CODE_VC_GENERATE_FAILED, "Failed to generate mDL credential", e);
        }
    }
}
