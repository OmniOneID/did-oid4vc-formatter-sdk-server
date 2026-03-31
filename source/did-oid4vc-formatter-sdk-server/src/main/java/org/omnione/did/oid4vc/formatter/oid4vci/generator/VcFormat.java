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

import org.springframework.stereotype.Component;
import java.lang.annotation.*;

/**
 * Annotation to specify the verifiable credential format supported by a VcGenerator.
 * Classes annotated with this will be automatically detected and registered as ProtocolIssuers.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface VcFormat {
    /**
     * The format string (e.g., "dc+sd-jwt", "mso-mdoc").
     */
    String value();
}
