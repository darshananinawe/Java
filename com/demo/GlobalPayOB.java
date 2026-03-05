package com.demo;


import java.math.BigInteger;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GlobalPayOB {
	
	public static void main(String[] args) {
		String formattedTimeStamp ="20260119073656";
		String s = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\r\n"
				+ "<request type=\"auth\" timestamp=\""+formattedTimeStamp+"\">\r\n"
				+ "    <merchantid>dev497759531582282081</merchantid>\r\n"
				+ "    <account>internet</account>\r\n"
				+ "    <channel>ECOM</channel>\r\n"
				+ "    <orderid>UK1W1550013</orderid>\r\n"
				+ "    <foreignretailer flag=\"false\"/>\r\n"
				+ "    <amount currency=\"EUR\">100</amount>\r\n"
				+ "    <card>\r\n"
				+ "        <number>4263970000005262</number>\r\n"
				+ "        <expdate>0425</expdate>\r\n"
				+ "        <chname>James Mason</chname>\r\n"
				+ "        <type>VISA</type>\r\n"
				+ "        <cvn>\r\n"
				+ "            <number>123</number>\r\n"
				+ "            <presind>1</presind>\r\n"
				+ "        </cvn>\r\n"
				+ "    </card>\r\n"
				+ "    <autosettle flag=\"1\"/>\r\n"
				+ "    <sha1hash>2003b30da3c191c0af750b16b0725541fa10683f</sha1hash>\r\n"
				+ "</request>";
		String strFinalHashValue = "",strFinalPaymentHashValue = "",  merchantId = "", currency = "", orderId = "", amount = "";
		try
		{
			StringBuffer sb = new StringBuffer();
			LocalDateTime now = LocalDateTime.now(); 
			//DateTimeFormatter format = DateTimeFormatter.ofPattern("YYYYMMddHHMMSS");//YYYYMMDDHHMMSS//  YYYYMMddHHMMSS
			DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");//YYYYMMDDHHMMSS//  YYYYMMddHHMMSS
			formattedTimeStamp = now.format(format); 
			//formattedTimeStamp ="20240927131342";
			System.out.println("formattedTimeStamp:"+formattedTimeStamp);
			
			//formattedTimeStamp = "20240806174941";
			
			//merchantId = "dev497759531582282081";//dev497759531582282081//canada
			merchantId = "icicibankukplcnew";//UK dev337674357500184411
			//merchantId = "icicibankukplcnew";//"47003651"; // For Live Pointing
			//merchantId = "icicibankukplcnew"; // For Live UK Pointing
			//merchantId = "icicibank"; // For Live Canada Pointing
			//String orderId = "N6qsk4kYRZihmPrTXWYS6g";//N6qsk4kYRZihmPrTXWYS6g
			orderId = "UK3W1740967";//"123451713";//"12345141";//"12345122";12345143
			//orderId = "CADW18101600";//"123451713";//"12345141";//"12345122";12345143
			amount = "100";//"1999";
			currency = "GBP";//"GBP";//"CAD";//"EUR";//"EUR";
			//currency = "CAD";//"GBP";//"CAD";//"EUR";//"EUR";
			//String sharedSecret = "kxUMcrSwmR";//kxUMcrSwmR/new-kxUMcrSwmR // for canada
			String sharedSecret = "stY8u3xV6g"; // For UK GYJmmtEj2H
			//String sharedSecret = "stY8u3xV6g"; // For Live UK Pointing	
			//String sharedSecret = "FnFRVvCKqx"; // For Live Canada Pointing
			//String sharedSecret = "stY8u3xV6g";
			//String url = "https://pay.sandbox.realexpayments.com/pay";//UAT
			//String url = "https://hpp.realexpayments.com/pay";
			String sortCode = "";//"300081";
			String accountNumber = "";//"76330924";
			String iban = "";//"123456789101112";
			
			
			
			//Step 1 Concatenate the string 
			String step1Hash = formattedTimeStamp + "." + merchantId + "." + orderId + "." +  amount + "." + currency + "." + sortCode + "." + accountNumber + "." + iban;
			//String step1Hash = formattedTimeStamp + "." + merchantId + "." + orderId + "." +  amount + "." + currency + "." + sortCode + "." + accountNumber;
			//System.out.println("\n Before SHA value is :" + step1Hash);
			
			// Step 2: Generate Hash Value
			step1Hash = generateSHA512HashValue(step1Hash);
			//System.out.println("\n Step1 SHA Hash value is :" + step1Hash);
			
		    // Step 3: Append shared secret value in the generated hash
			sb.append(step1Hash);
			sb.append(".");
			sb.append(sharedSecret);
			//System.out.println("\n After adding the Shared Secret :" + sb.toString());
			
		    //Step 4 : Again Generate the new Hash Value
			strFinalHashValue = generateSHA512HashValue(sb.toString());
			
			System.out.println("\n Final SHA1 value is :" + strFinalHashValue);
			
			String obTransId = "rMmwU3j4cqiQFBqSGU";
			String startDateandTimeStamp = "";
			String endDateandTimeStamp = "";
			String returnPii = "false";
			
			//formattedTimeStamp = "20241003162748";
			obTransId = "rMmwU3j4cqiQFBqSGU";
			try
			{
				strFinalPaymentHashValue = generatePaymentHashing(formattedTimeStamp, merchantId,"",  obTransId, startDateandTimeStamp, endDateandTimeStamp, returnPii, sharedSecret);
				
				System.out.println("\n strFinalPaymentHashValue :"+strFinalPaymentHashValue);
			}
			catch(Exception ex)
			{
				ex.printStackTrace();
			}
		
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
	}
	
	public static String generateSHA1HashValue(String inputValue)
	{
		String sha1 = "";
		
		// With the java libraries
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-1");
	        digest.reset();
	        digest.update(inputValue.getBytes("utf8"));
	        sha1 = String.format("%040x", new BigInteger(1, digest.digest()));
		} catch (Exception e){
			e.printStackTrace();
		}

		// With Apache commons
		sha1 = org.apache.commons.codec.digest.DigestUtils.sha1Hex( inputValue );
		
		//return sha1.toUpperCase();
		return sha1;
	}
	
	public static String generateSHA512HashValue(String inputValue)
   	{
    	System.out.println("Inside generateSHA512HashValue Method");
   		String sha1 = "";
   		
   		// With the java libraries
   		try {
   			MessageDigest digest = MessageDigest.getInstance("SHA-512");
   	        digest.reset();
   	        digest.update(inputValue.getBytes("utf8"));
   	        sha1 = String.format("%040x", new BigInteger(1, digest.digest()));
   		} catch (Exception e){
   			e.printStackTrace();
   		}

   		// With Apache commons
   		sha1 = org.apache.commons.codec.digest.DigestUtils.sha512Hex( inputValue );
   		
   		//return sha1.toUpperCase();
   		return sha1;
   	}
	
	public static String generatePaymentHashing(String formattedTimeStamp,String merchantId,String accountId, String obTransId,String startDateandTimeStamp,String endDateandTimeStamp, String returnPii, String sharedSecret)
	{
		String strFinalHash = "";
		StringBuffer sb = new StringBuffer();
		
		try
		{
			//Step 1 Concatenate the string 
			String step1Hash = formattedTimeStamp + "." + merchantId + "." + accountId + "." +  obTransId + "." + startDateandTimeStamp + "." + endDateandTimeStamp + "." + returnPii;			
			
			////timestamp.merchantId.accountId.obTransId.startDateAndTimeStamp.endDateAndTimeStamp.returnPii
			//System.out.println("\n Before SHA value is :" + step1Hash);
			
			// Step 2: Generate Hash Value
			step1Hash = generateSHA512HashValue(step1Hash);
			System.out.println("sharedSecret :" + sharedSecret);
			
		    // Step 3: Append shared secret value in the generated hash
			sb.append(step1Hash);
			sb.append(".");
			sb.append(sharedSecret);
			//System.out.println("\n After adding the Shared Secret :" + sb.toString());
			
		    //Step 4 : Again Generate the new Hash Value
			strFinalHash = generateSHA512HashValue(sb.toString());
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		
		return strFinalHash;				
				
	}

}

