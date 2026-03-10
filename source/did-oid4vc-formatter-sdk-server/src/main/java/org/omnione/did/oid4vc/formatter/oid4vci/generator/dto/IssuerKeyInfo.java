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

package org.omnione.did.oid4vc.formatter.oid4vci.generator.dto;

import lombok.Getter;
import lombok.Setter;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.CompactSigner;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class IssuerKeyInfo {
    private CompactSigner compactSigner;
    private String privateKey;
    private String publicKey;
    private String issuerKid;
    private List<String> x5cList;
    private List<String> holderX5c;
    private String issuerKeyAlgorithm;
    private String credentialSchemaUrl;
    private Map<String, Object> proofJwk;
}
