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

package org.omnione.did.oid4vc.formatter.util;

import org.omnione.did.oid4vc.formatter.exception.FormatterErrorCode;
import org.omnione.did.oid4vc.formatter.exception.FormatterException;
import org.omnione.did.sdjwt.crypto.SignedJWT;

import java.security.*;
import java.util.Base64;

public class SignatureUtil {
    public static byte[] convertSignature(byte[] signature) throws FormatterException {
        if (signature == null) {
            throw new FormatterException(FormatterErrorCode.ERR_CODE_GENERAL_NULL_PARAMETER, "Signature cannot be null");
        }

        if (signature.length == 64) {
            return signature;
        } else if (signature.length == 65) {
            byte[] p1363 = new byte[64];
            if (signature[0] == 0x20 || (signature[0] & 0xFF) == 0x1F || (signature[0] >= 0x1B && signature[0] <= 0x22)) {
                System.out.println("Detected 65-byte signature with prefix " + String.format("0x%02X", signature[0]) + " - extracting last 64 bytes");
                System.arraycopy(signature, 1, p1363, 0, 64);
            } else if (signature[64] >= 0x1B && signature[64] <= 0x22) {
                System.out.println("Detected 65-byte signature with suffix " + String.format("0x%02X", signature[64]) + " - extracting first 64 bytes");
                System.arraycopy(signature, 0, p1363, 0, 64);
            } else {
                System.arraycopy(signature, 1, p1363, 0, 64);
            }
            return p1363;
        } else if (signature.length > 65 && signature[0] == 0x30) {
            return convertDERToP1363(signature);
        } else {
            throw new FormatterException(FormatterErrorCode.ERR_CODE_CRYPTO_DECODE_FAILED, "Unsupported signature format. Length: " + signature.length);
        }
    }

    private static byte[] convertDERToP1363(byte[] derSignature) throws FormatterException {
        try {
            int offset = 2;

            if (derSignature[offset++] != 0x02) throw new Exception("Expected Integer for R");
            int rLen = derSignature[offset++];
            byte[] r = new byte[rLen];
            System.arraycopy(derSignature, offset, r, 0, rLen);
            offset += rLen;

            if (derSignature[offset++] != 0x02) throw new Exception("Expected Integer for S");
            int sLen = derSignature[offset++];
            byte[] s = new byte[sLen];
            System.arraycopy(derSignature, offset, s, 0, sLen);
            
            byte[] p1363 = new byte[64];

            copyIntegerTo32Bytes(r, p1363, 0);
            copyIntegerTo32Bytes(s, p1363, 32);
            
            return p1363;
        } catch (Exception e) {
            throw new FormatterException(FormatterErrorCode.ERR_CODE_CRYPTO_DECODE_FAILED, "Failed to convert DER signature to P1363", e);
        }
    }

    private static void copyIntegerTo32Bytes(byte[] src, byte[] dest, int destOffset) {
        int srcLen = src.length;
        int srcStart = 0;
        if (srcLen > 32) {
            srcStart = srcLen - 32;
            srcLen = 32;
        }
        int destStart = destOffset + (32 - srcLen);
        System.arraycopy(src, srcStart, dest, destStart, srcLen);
    }

}
