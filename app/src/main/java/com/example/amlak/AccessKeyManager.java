
package com.example.amlak;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.MGF1ParameterSpec;
import java.util.Calendar;

public final class AccessKeyManager {

    private static final String KEY_ALIAS = "amlak_owner_key";

    private AccessKeyManager() {}

    public static boolean createOwnerKey() {
        try {
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);

            if (ks.containsAlias(KEY_ALIAS)) return true;

            Calendar start = Calendar.getInstance();
            Calendar end = Calendar.getInstance();
            end.add(Calendar.YEAR, 20);

            KeyPairGenerator generator = KeyPairGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_RSA, "AndroidKeyStore");

            generator.initialize(
                    new KeyGenParameterSpec.Builder(
                            KEY_ALIAS,
                            KeyProperties.PURPOSE_SIGN |
                                    KeyProperties.PURPOSE_VERIFY)
                            .setKeySize(2048)
                            .setDigests(KeyProperties.DIGEST_SHA256)
                            .setCertificateSubject(
                                    new javax.security.auth.x500.X500Principal(
                                            "CN=Amlak Owner"))
                            .setCertificateSerialNumber(
                                    java.math.BigInteger.ONE)
                            .setCertificateNotBefore(start.getTime())
                            .setCertificateNotAfter(end.getTime())
                            .build());

            generator.generateKeyPair();
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    public static String getPublicKey() {
        try {
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);

            java.security.cert.Certificate cert =
                    ks.getCertificate(KEY_ALIAS);

            if (cert == null) return null;

            return Base64.encodeToString(
                    cert.getPublicKey().getEncoded(),
                    Base64.NO_WRAP);

        } catch (Exception e) {
            return null;
        }
    }

    public static String signPhone(String phone) {
        try {
            KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
            ks.load(null);

            PrivateKey key = (PrivateKey) ks.getKey(KEY_ALIAS, null);
            if (key == null || phone == null) return null;

            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(key);
            signature.update(phone.trim().getBytes("UTF-8"));

            return Base64.encodeToString(
                    signature.sign(), Base64.NO_WRAP);

        } catch (Exception e) {
            return null;
        }
    }

    public static boolean verifyPhone(
            String phone, String code, String publicKey) {

        try {
            java.security.PublicKey key =
                    java.security.KeyFactory.getInstance("RSA")
                    .generatePublic(
                            new java.security.spec.X509EncodedKeySpec(
                                    Base64.decode(publicKey, Base64.DEFAULT)));

            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(key);
            signature.update(phone.trim().getBytes("UTF-8"));

            return signature.verify(Base64.decode(code, Base64.DEFAULT));

        } catch (Exception e) {
            return false;
        }
    }
}
