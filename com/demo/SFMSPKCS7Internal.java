package com.demo;
import sun.security.pkcs.*;
import sun.security.x509.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.X509Certificate;
import java.util.Base64;

public class SFMSPKCS7Internal {

    public static void main(String[] args) throws Exception {

        String data =
                "{4:\r\n"
                + ":20:SRM00050176\r\n"
                + ":21:REMADDWS006\r\n"
                + ":79: WE HAVE PROCESSED CROSS BORDER \r\n"
                + "REMITTANCE FOR CREDIT TO AN ACCOUNT \r\n"
                + "HOLDER OF YOUR BANK.Reference No :SR\r\n"
                + "M00050176 Process Date :06-12-2022Re\r\n"
                + "mitting Bank :EMIRATES BK INTL DUBAI\r\n"
                + "Remitter Name and Address :SEER  KAL\r\n"
                + "E  SDDFFDFRemitting Bank Country :AK\r\n"
                + "Beneficiary Account :623456000Benefi\r\n"
                + "ciary Name :Narayan Ganpat Chavan Re\r\n"
                + "mittance Information :nullTHIS TRANS\r\n"
                + "ACTION IS REPORTED UNDER THE PURPOSE\r\n"
                + " CODE P0103-Advance against Export -\r\n"
                + " P0103Advance against Export - P0103\r\n"
                + "YOU ARE REQUESTED TO CHECK THE TRANS\r\n"
                + "ACTION ANDENSURE ADHERENCE TO AML-RE\r\n"
                + "GULATORY GUIDELINES.WHEREVER THE TRA\r\n"
                + "NSACTION  IS RELATED TO TRADEREMITTA\r\n"
                + "NCE, REQUEST YOU TO COLLECT THE UNDE\r\n"
                + "RLYINGDOCUMENTS,VERIFY COMPLIANCE AN\r\n"
                + "D CARRYOUT NECESSARYREPORTING.IN CAS\r\n"
                + "E THE ORIGINATION OF SUBJECT REMITTA\r\n"
                + "NCE IS FROM A FATF NOTIFIED JURISDIC\r\n"
                + "TION WITH STRATEGIC DEFICIENCIES, TH\r\n"
                + "E NECESSARY TRANSACTIONDUE DILIGENCE\r\n"
                + " SHALL BE UNDERTAKEN BY YOUR  BANKRE\r\n"
                + "GARDS,ICICI BANK LTD-REMITTANCE UNIT\r\n"
                + "-}";

        // Load PKCS12 keystore
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(new FileInputStream("signing.p12"), "password".toCharArray());

        String alias = ks.aliases().nextElement();
        PrivateKey privateKey = (PrivateKey) ks.getKey(alias, "password".toCharArray());
        X509Certificate cert = (X509Certificate) ks.getCertificate(alias);

        byte[] content = data.getBytes(StandardCharsets.UTF_8);

        // Create PKCS7 signature
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(content);
        byte[] signed = signature.sign();

        AlgorithmId digestAlgorithm = AlgorithmId.get("SHA-256");
        AlgorithmId signAlgorithm = AlgorithmId.get("RSA");

        SignerInfo signerInfo = new SignerInfo(
                new X500Name(cert.getIssuerX500Principal().getName()),
                cert.getSerialNumber(),
                digestAlgorithm,
                signAlgorithm,
                signed
        );

        PKCS7 pkcs7 = new PKCS7(
                new AlgorithmId[]{digestAlgorithm},
                new ContentInfo(ContentInfo.DATA_OID, null), // detached
                new X509Certificate[]{cert},
                new SignerInfo[]{signerInfo}
        );

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        pkcs7.encodeSignedData(baos);
        byte[] pkcs7Bytes = baos.toByteArray();

        // Base64 formatting (64 bytes per line)
        String base64 = Base64.getEncoder().encodeToString(pkcs7Bytes);
        String formatted = wrap64(base64);

        System.out.println("-----BEGIN PKCS7-----\n" +
                formatted +
                "\n-----END PKCS7-----");
    }

    private static String wrap64(String data) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < data.length(); i += 64) {
            sb.append(data, i, Math.min(i + 64, data.length())).append("\n");
        }
        return sb.toString().trim();
    }
}
