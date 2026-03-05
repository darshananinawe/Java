package com.api.remitGuru.webapi.security;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;




public class SignatureAuthentication {
	
	private String secretkey;
	private String moneygramSecretKey;
	
	public SignatureAuthentication() {
		this.secretkey = EnvProperties.getPropertyValue("FOO_SIGNATURE_KEY");
		this.moneygramSecretKey = EnvProperties.getPropertyValue("MONEYGRAM_SECRET_KEY");
		//this.moneygramSecretKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA0Dm7LFleQyaXakYdNOvCv2Irm2ufOcncek0Q4J+MtzmEYvdlfhx5Sm206s2Z5l0/+6YyA3tFljRNCFar3lm96o/S6IFNo0xOsCy+Il7EzQNl4S7kojqnOGfgMgUBC/qxf0S7zkh7y0St8G3OpcjYg7Ff7PAFXmcgjk22F1lUeOqy+zyP2dRJ+NEKZrcHJhbFheB0dPH++e+1foHSfhz+I+Pt9DDaESJasJptZGo0Ww3U+KkPmrDriOLbvpdE4r7MKzeQfGa7SMx4VzhtWFa98/6V6MO29ZjkegejHBZsCekA/1NU0gAQhQnxuYsgdCn/9LogrWqUS8Tl44K2yPYCsQIDAQAB";
		//this.secretkey = "3pcbuo1d83tufvabxz770fhrdn51e221zl6z5c2qjkz2sffhsmlchd00v1sq7anawrih6lt297z1m650ftpqgflxpnjfsusy6n2256usxxbpzr27jqh9nq9fxsihn3sfuzylkzrbkv6kw9ayp8rvexf0wj4foqeb767w2pwbosprhqxvcituadp99o0o44vwl3po8vlb24q7k78g6ahflivybzoshbp3om0kngwc8tk844t9i7rr7xvnlhjg52u";
	}

	public String createSignature(String message,String secretKey,String groupId)
	{
		String hash = "";
		try 
		{
	     Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
	     SecretKeySpec secret_key = new SecretKeySpec(secretKey.getBytes(), "HmacSHA256");
	     sha256_HMAC.init(secret_key);

	     hash = Base64.getEncoder().encodeToString(sha256_HMAC.doFinal(message.getBytes()));
		}
		catch(Throwable t)
		{
			Logger.log("Error in createSignature ", "SignatureAuthentication.java", "SignatureAuthentication", t, Logger.CRITICAL, groupId);					
		}
		return hash;
	}
	
	public boolean matchSignature(String requestHash,String createdHash)
	{
		return requestHash.equals(createdHash);
	}
	
	public boolean verifySignature(String message,String requestHash,String groupId)
	{
		String createdHash = createSignature(message, secretkey, groupId);
		
		return matchSignature(requestHash,createdHash);
	}
	
	
	 /**
    *
    * @param signatureHeader - This is <base64 signature></base64> received in the HTTP Header (Signature with Key s)
    * @param unixTimeInSeconds - This is <timestamp> received in the HTTP Header (Signature with Key t)
    * @param destinationHost - This is the Host name where webhook is hosted (...example.com)
    * @param body - This is payload body received (stringify format of JSON)
    * @return boolean
    */
   public boolean moneygramSignatureVerify(String signatureHeader, long unixTimeInSeconds, String destinationHost, String body,String groupId) {
       try 
       {
           Signature sign = Signature.getInstance("SHA256WithRSA");
           sign.initVerify(loadMoneygramPublicKey(moneygramSecretKey,groupId));

           String plainText = unixTimeInSeconds + "." + destinationHost + "." + body;
           sign.update(plainText.getBytes(StandardCharsets.UTF_8));

           byte[] signatureBytes = Base64.getDecoder().decode(signatureHeader);

           boolean isVerified = sign.verify(signatureBytes);
           return isVerified;
       } 
       catch(Throwable t)
       {
    	  Logger.log("Error in moneygramSignatureVerify ", "SignatureAuthentication.java", "SignatureAuthentication", t, Logger.CRITICAL, groupId);					
       }
      
       return false;
   }

   /**
    *
    * @param publicKeyStr
    * @return RSAPublicKey
    */
   private static RSAPublicKey loadMoneygramPublicKey(String publicKeyStr,String groupId) {
       RSAPublicKey publicKey = null;
       try 
       {
           X509EncodedKeySpec keySpec = new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyStr));
           KeyFactory keyFactory = KeyFactory.getInstance("RSA");
           publicKey =  (RSAPublicKey) keyFactory.generatePublic(keySpec);
       } 
       catch(Throwable t)
       {
    	   Logger.log("Error in loadMoneygramPublicKey ", "SignatureAuthentication.java", "SignatureAuthentication", t, Logger.CRITICAL, groupId);					
       }
       return publicKey;
   }
	
	public static void main(String[] args) {
		
		SignatureAuthentication sa = new SignatureAuthentication();
		/*String requestHash = "F2KIHez2zWqph/b4oY5wHEFc1kqPpb1yeQbDm7FDOSI=";
		String message = "{\"recvCountryCode\":\"IN\",\"recvCurrencyCode\":\"INR\"}";
		
		boolean verifySignature = sa.verifySignature(message, requestHash, "BT");
		
		*/
		
		long unixTimeInSeconds = 1679925945;
        String destinationHost = "f-p-sandbox.snssdk.com";
        String body = "{\"eventId\":\"740708201679925945014500444747\",\"eventDate\":\"2023-03-27T14:05:44.884026\",\"subscriptionId\":\"15efa8b3-bb09-4fe9-a295-55fc323cf3ee\",\"subscriptionType\":\"TRANSACTION_STATUS_EVENT\",\"eventPayload\":{\"transactionId\":\"3009143868\",\"agentPartnerId\":\"74097706\",\"referenceNumber\":\"40196296\",\"transactionSendDate\":\"2023-03-27T14:05:41.007\",\"transactionStatusDate\":\"2023-03-27T14:05:41.007\",\"transactionStatus\":\"SENT\",\"transactionSubStatus\":[]}}";
        String signature = "wGIPt8Wt16Vl9yMGEBO7ByZA8zkJzuUjaE/2G5NDez8SEGDnX5VdxoSqdTN8N6/LaX2jV/9o25fWppJoxBBK6g/SHKFAo/Ib8uOnNYWeyjdrhZ4RVBCmB+IcdKuSXZHWFwtCLZM0R6PitE4HkXJrooe5KY93VzR8migLd7bw4ANAFwhYLBn6JmfnKO78A1hqpsUsq1T28Aph+6mYPx2q4SrfpkKK/YAoZrCpZMR/nzZMYevJhupy4i7B2L5axv94gm6YKZkaTAjCJWtXp2Kkv+UQ4Dpo7I+DkxWObg8dCy1JfzLlh57XswSdyiombhizHI89MgW4j1IWHZ4EZWxc6Q==";

        boolean verifySignature = sa.moneygramSignatureVerify(signature, unixTimeInSeconds, destinationHost, body,"BT");
        
		
	}
	
}
