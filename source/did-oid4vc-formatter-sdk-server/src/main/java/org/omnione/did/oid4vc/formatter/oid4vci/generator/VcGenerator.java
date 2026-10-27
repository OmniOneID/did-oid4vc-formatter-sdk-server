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

package org.omnione.did.oid4vc.formatter.oid4vci.generator;

import java.util.Map;
import org.omnione.did.oid4vc.formatter.exception.FormatterException;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.dto.IssuerKeyInfo;
import org.omnione.did.oid4vc.formatter.oid4vci.generator.dto.CredentialStatusInfo;

public interface VcGenerator {
    String generate(Map<String, Object> claims, IssuerKeyInfo keyInfo) throws FormatterException;

    default String generate(Map<String, Object> claims, IssuerKeyInfo keyInfo,
                            CredentialStatusInfo status) throws FormatterException {
        throw new FormatterException(
                org.omnione.did.oid4vc.formatter.exception.FormatterErrorCode.ERR_CODE_VC_GENERATE_FAILED,
                "Credential status is not supported by this format", null);
    }
}
