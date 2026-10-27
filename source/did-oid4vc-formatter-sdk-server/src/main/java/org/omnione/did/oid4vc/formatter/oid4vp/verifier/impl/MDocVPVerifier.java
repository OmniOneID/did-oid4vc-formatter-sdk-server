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

package org.omnione.did.oid4vc.formatter.oid4vp.verifier.impl;

import java.security.MessageDigest;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.omnione.did.mdoc.core.oid4vp.MDocParser;
import org.omnione.did.mdoc.core.oid4vp.MDocVerifier;
import org.omnione.did.mdoc.core.oid4vp.MDocVerifier.MDocClaimsSet;
import org.omnione.did.mdoc.exception.MdocException;
import org.omnione.did.oid4vc.formatter.exception.FormatterErrorCode;
import org.omnione.did.oid4vc.formatter.exception.FormatterException;
import org.omnione.did.oid4vc.formatter.oid4vp.verifier.VPTokenVerifier;
import org.omnione.did.oid4vc.formatter.oid4vp.verifier.dto.IdentifierResult;
import org.omnione.did.oid4vc.formatter.oid4vp.verifier.dto.VerificationConfig;
import org.springframework.stereotype.Component;

/**
 * VPTokenVerifier implementation for ISO 18013-5 mso_mdoc (mdoc/mDL) credentials.
 * Delegates core verification and parsing to SDK classes from did-mso-mdoc-sdk-server.
 */
@Slf4j
@Component
public class MDocVPVerifier implements VPTokenVerifier {

  public static final String FORMAT_TYPE = "mso_mdoc";

  @Override
  public boolean supports(String credential) {
    if (credential == null || credential.trim().isEmpty()) {
      return false;
    }

    try {
      byte[] decoded = MDocParser.decodeBase64(credential.trim());
      if (decoded == null || decoded.length < 2) {
        return false;
      }

      return MDocParser.isDeviceResponse(decoded);
    } catch (Exception e) {
      log.debug("Not an mdoc credential: {}", e.getMessage());
      return false;
    }
  }

  @Override
  public String getFormat() {
    return FORMAT_TYPE;
  }

  @Override
  public boolean verifyVerifiablePresentation(String credential, VerificationConfig config)
      throws FormatterException {
    log.info("mso_mdoc verifyVerifiablePresentation called - delegating to x5c-based verification");
    throw new FormatterException(FormatterErrorCode.ERR_CODE_VP_VERIFICATION_FAILED,
        "mso_mdoc requires x5c-based verification via validateSignatureWithX5c()");
  }

  @Override
  public IdentifierResult extractIssuerIdentifier(String credential) throws FormatterException {
    if (credential == null || credential.trim().isEmpty()) {
      throw new FormatterException(FormatterErrorCode.ERR_CODE_VP_TOKEN_NULL,
          "Credential cannot be null or empty");
    }

    // DID-native mso_mdoc: kid in IssuerAuth unprotected header (COSE label 4) takes precedence.
    String didKid = MDocParser.extractIssuerKid(credential);
    if (didKid != null && !didKid.isBlank()) {
      return new IdentifierResult(IdentifierResult.Type.MSO_MDOC_KID, didKid);
    }

    try {
      List<byte[]> x5chain = MDocParser.extractX5Chain(credential);

      if (x5chain == null || x5chain.isEmpty()) {
        log.warn("No x5chain found in IssuerAuth");
        return null;
      }

      byte[] certBytes = x5chain.get(0);
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] thumbprint = digest.digest(certBytes);
      String thumbprintB64url = Base64.getUrlEncoder().withoutPadding().encodeToString(thumbprint);

      return new IdentifierResult(IdentifierResult.Type.MSO_MDOC_X5C, thumbprintB64url);
    } catch (MdocException e) {
      throw new FormatterException(FormatterErrorCode.ERR_CODE_VP_TOKEN_PARSE_FAILED,
          "Failed to extract issuer identifier from mdoc: " + e.getMessage(), e);
    } catch (Exception e) {
      log.error("Failed to extract issuer identifier from mdoc: {}", e.getMessage());
      throw new FormatterException(FormatterErrorCode.ERR_CODE_VP_TOKEN_PARSE_FAILED,
          "Failed to extract issuer identifier from mdoc: " + e.getMessage(), e);
    }
  }

  @Override
  public IdentifierResult extractHolderIdentifier(String credential) throws FormatterException {
    if (credential == null || credential.trim().isEmpty()) {
      throw new FormatterException(FormatterErrorCode.ERR_CODE_VP_TOKEN_NULL,
          "Credential cannot be null or empty");
    }

    try {
      byte[] coseKeyBytes = MDocParser.extractDeviceKeyBytes(credential);

      if (coseKeyBytes == null) {
        log.debug("No deviceKey in MSO");
        return null;
      }
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] thumbprint = digest.digest(coseKeyBytes);
      String thumbprintB64url = Base64.getUrlEncoder().withoutPadding().encodeToString(thumbprint);

      return new IdentifierResult(IdentifierResult.Type.MSO_MDOC_X5C, thumbprintB64url);
    } catch (MdocException e) {
      throw new FormatterException(FormatterErrorCode.ERR_CODE_VP_TOKEN_PARSE_FAILED,
          "Failed to extract holder identifier from mdoc: " + e.getMessage(), e);
    } catch (Exception e) {
      log.error("Failed to extract holder identifier from mdoc: {}", e.getMessage());
      throw new FormatterException(FormatterErrorCode.ERR_CODE_VP_TOKEN_PARSE_FAILED,
          "Failed to extract holder identifier from mdoc: " + e.getMessage(), e);
    }
  }

  @Override
  public boolean validatePresentationBinding(String credential, String expectedClientId,
      String expectedNonce) {
    log.warn("mdoc validatePresentationBinding called without responseUri - "
        + "SessionTranscript cannot be fully constructed. Delegating with responseUri=null.");
    return validatePresentationBinding(credential, expectedClientId, expectedNonce, null);
  }

  public boolean validatePresentationBinding(String credential, String expectedClientId,
      String expectedNonce, String responseUri) {
    return validatePresentationBinding(credential, expectedClientId, expectedNonce, responseUri, null);
  }

  /**
   * Validates DeviceAuth against the OID4VP session transcript.
   *
   * @param jwkThumbprint SHA-256 JWK Thumbprint (RFC 7638) of the Verifier's public response
   *                      encryption key when the Authorization Response is encrypted
   *                      (e.g. {@code direct_post.jwt}); {@code null} for a plaintext response.
   *                      The wallet folds this value into OpenID4VPHandoverInfo, so a mismatch
   *                      here fails DeviceAuth even though the credential is untampered.
   */
  public boolean validatePresentationBinding(String credential, String expectedClientId,
      String expectedNonce, String responseUri, byte[] jwkThumbprint) {
    if (responseUri == null) {
      log.warn("responseUri is null - cannot construct OID4VP SessionTranscript for DeviceAuth verification");
      return true;
    }

    try {
      String didKid = MDocParser.extractIssuerKid(credential);
      if (didKid != null && !didKid.isBlank()) {
        // DID-native (kid-based) mso_mdoc carries no x5chain; the IssuerAuth is verified separately
        // via the DID-resolved issuer key (see validateSignature). Here verify ONLY DeviceAuth,
        // which uses the pure deviceKey from the MSO (never X.509).
        new MDocVerifier()
            .requireDeviceAuth(true)
            .verifyDeviceAuthOnly(credential, expectedClientId, expectedNonce, responseUri,
                jwkThumbprint);
        return true;
      }
      new MDocVerifier()
          .requireDeviceAuth(true)
          .verify(credential, expectedClientId, expectedNonce, responseUri, jwkThumbprint);
      return true;
    } catch (MdocException e) {
      log.error("mdoc DeviceAuth verification failed: {}", e.getMessage());
      return false;
    }
  }

  @Override
  public boolean validateSignature(String credential, String issuerPublicKey,
      String holderPublicKey) throws FormatterException {
    if (issuerPublicKey == null || issuerPublicKey.isBlank()) {
      throw new FormatterException(FormatterErrorCode.ERR_CODE_VP_VERIFICATION_FAILED,
          "DID-resolved issuer public key required for kid-based mso_mdoc");
    }
    try {
      MDocClaimsSet claims = new MDocVerifier().verifyWithIssuerPublicKey(credential, issuerPublicKey);
      log.info("DID-native mdoc verification successful: {}", claims);
      return true;
    } catch (MdocException e) {
      throw new FormatterException(FormatterErrorCode.ERR_CODE_VP_VERIFICATION_FAILED,
          "mdoc kid-based signature validation failed: " + e.getMessage(), e);
    }
  }

  @Override
  public boolean validateSignatureWithX5c(String credential, List<X509Certificate> trustedRoots)
      throws FormatterException {
    try {
      MDocClaimsSet claimsSet = MDocVerifier.verifyWithX5c(credential, trustedRoots);
      log.info("mdoc verification successful: {}", claimsSet);
      return true;
    } catch (MdocException e) {
      throw new FormatterException(FormatterErrorCode.ERR_CODE_VP_VERIFICATION_FAILED,
          "mdoc X.509 signature validation failed: " + e.getMessage(), e);
    }
  }

  @Override
  public String extractBoundClientId(String credential) {
    return null;
  }

  @Override
  public String extractBoundNonce(String credential) {
    return null;
  }
}
