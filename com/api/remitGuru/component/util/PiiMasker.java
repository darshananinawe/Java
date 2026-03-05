package com.api.remitGuru.component.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PiiMasker {
	
	/*DATE_OF_BIRTH
	PAN_NO & Aadhar No / Aadhar Reference Key
	EMAIL ID
	MOBILENO
	ACCOUNT NUMBER
	
	Gender
	NAME (First Name, Middle Name, Last Name) - Sender, Receiver, Father/Mother/Spouse Name, Relationship etc.
	ADDRESS*/



    // Regex patterns for detecting additional PII
    private static final String EMAIL_PATTERN = "\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b";
    //private static final String PHONE_PATTERN = "\\+?\\d{1,4}[-.\\s]?\\(?\\d{1,3}\\)?[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,9}";
    private static final String SSN_PATTERN = "\\d{3}-\\d{2}-\\d{4}";
    //private static final String DOB_PATTERN = "\\b(0[1-9]|1[0-9]|2[0-9]|3[01])[-/.](0[1-9]|1[0-2])[-/.](19|20)\\d\\d\\b"; // DD/MM/YYYY
    private static final String DOB_PATTERN = "\\d{4}\\-(0?[1-9]|1[012])\\-(0?[1-9]|[12][0-9]|3[01])*"; // yyyy-mm-dd

    private static final String PAN_PATTERN = "[A-Z]{5}[0-9]{4}[A-Z]{1}";
    
    private static final String MOB_PATTERN = "\\d{2,3}-\\d{8,10}";
    
    private static final String PASSWORD_PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$)(?=.*[0-9]).{9,}$";// "(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9\\s])."; //"^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$";
    
    private static final String AADHAR_PATTERN = "\\d{12}"; //"\\d{4}\\s?\\d{4}\\s?\\d{4}";
    private static final String GENDER_PATTERN = "(?:M|F|O)"; // Simplified example
    private static final String NAME_PATTERN = "[A-Z][a-z]+(?:\\s[A-Z][a-z]+)*"; // Matches names (simple version)
    private static final String ADDRESS_PATTERN = "\\d+\\s[A-Za-z]+(?:\\s[A-Za-z]+)*,\\s[A-Za-z]+,\\s[A-Za-z]+\\s[0-9]+";
    private static final String ACCOUNT_PATTERN = "\\b\\d{10,13}\\b|\\b\\d{15,22}\\b";// "\\b\\d{11,22}\\b";// "\\b\\d{11,22}^(\\d{14})\\b";//  "\\b\\d{11,22}\\b^(\\d{10}|\\d{14})$";// "^(?!10$|14$)";//"^(\\d{10}|\\d{14})$"; //"\\d{11,20}";  // Typically 10-12 digits long (for example)

    // Method to mask PII information in log messages
    public static String maskPiiInLog(String logMessage) {
    	
    	try
    	{
	        // Mask email addresses
	        logMessage = maskPattern(logMessage, EMAIL_PATTERN, "{EMAIL}");
	        
	        logMessage = maskPattern(logMessage, MOB_PATTERN, "{MOBILE}");
	        
	        // Mask Date of Birth
	        logMessage = maskPattern(logMessage, DOB_PATTERN, "{DOB}");
	
	        // Mask PAN number
	        logMessage = maskPattern(logMessage, PAN_PATTERN, "{PAN}");
	
	        // Mask Account number
	        logMessage = maskPattern(logMessage, ACCOUNT_PATTERN, "{ACCOUNT_NUMBER}");
	        
	        // Mask phone numbers
	        //logMessage = maskPattern(logMessage, PHONE_PATTERN, "+1-555-***-****");
	
	        // Mask SSN
	        //logMessage = maskPattern(logMessage, SSN_PATTERN, "***-**-****");
	        
	        // Mask Aadhar number
	        //logMessage = maskPattern(logMessage, AADHAR_PATTERN, "{AADHAR}");
	
	        //mask password
	       // logMessage = maskPattern(logMessage, PASSWORD_PATTERN, "********");
	
	        // Mask Gender
	        //logMessage = maskPattern(logMessage, GENDER_PATTERN, "*");
	
	        // Mask Name (first, middle, last)
	        //logMessage = maskPattern(logMessage, NAME_PATTERN, "*****");
	
	        // Mask Address
	       // logMessage = maskPattern(logMessage, ADDRESS_PATTERN, "REDACTED ADDRESS");       
	
	        // Mask Name (first, middle, last)
	        //logMessage = MaskWordNextCharecters(logMessage,"Name");	        
	        logMessage = MaskWordNextCharecters(logMessage,"password");
	        logMessage = MaskWordNextCharecters(logMessage,"mpin");
	        logMessage = MaskWordNextCharecters(logMessage,"name");
	        logMessage = MaskWordNextCharecters(logMessage,"otp");
    	}
    	catch(Exception e)
    	{
    		System.out.println("Log masking error : " + e); 
    	}
        
        return logMessage;
    }

    // Helper method to apply a mask to the matched pattern in a log message
    private static String maskPattern(String logMessage, String pattern, String mask) {
        Pattern regexPattern = Pattern.compile(pattern);
        Matcher matcher = regexPattern.matcher(logMessage);
       // data.append("\"(\\\\w{1})(\\\\w{1})\"");
       // matcher.appendReplacement(data, "$1*").rep;
        // return matcher.replaceAll(mask);
        
        while (matcher.find()) {
            String data = matcher.group();
            String maskeddata = data.replaceAll("(\\w{1})(\\w{1})", "$1*"); // Mask middle part
            logMessage = logMessage.replace(data, maskeddata);
        }
        
        return logMessage;
        
    }
    
    private static String MaskWordNextCharecters(String logMessage,String word) {
    	
    	StringBuilder result = new StringBuilder(logMessage);
    	/*if (logMessage.contains(word)) 
    	{
            int startIndex = logMessage.indexOf(word) + word.length(); // Find the end of the name "Java"
            
            // Ensure we don't go beyond the string length
            int endIndex = Math.min(startIndex + 10, logMessage.length());
            
            // Replace the next 10 characters with '*'
         
            for (int i = startIndex; i < endIndex; i++) 
            {
                result.setCharAt(i, '*');
            }
    	}*/
    	 int startIndex = 0;
          while ((startIndex = logMessage.toLowerCase().indexOf(word, startIndex)) != -1) {
              // We found the name "Java", now replace the next 10 characters
              int endIndex = Math.min(startIndex + word.length() + 15, result.length());
              
              // Replace the next 10 characters with '*'
              for (int i = startIndex + word.length(); i < endIndex; i++) {
            	  
            	 String comma = result.substring(i, Math.min(i+2, result.length()));
            	 
            	 if(comma.contains(","))
            		 break;
            	 
            	result.setCharAt(i, '*');
              }
              
              // Move startIndex forward to the next occurrence of "Java"
              startIndex += word.length();
          }
        return result.toString();
    }

    public static void main(String[] args) {
        // Example log message with PII
        String logMessage = "User John Doe with email john.doe@example.com, mobile +1-555-123-4567, DOB 12/12/1985, PAN No. ABCDE1234F, Aadhar 1234 5678 9012, Gender Male, Address 1234 Main St, City, State 12345, Account Number 123456789012.";

      /*  logMessage = "{\r\n"
        		+ "    \"requestId\": \"1562\",\r\n"
        		+ "    \"requestType\": \"SIGNUP\",\r\n"
        		+ "    \"channelId\": \"WEB\",\r\n"
        		+ "    \"clientId\": \"IUS\",\r\n"
        		+ "    \"groupId\": \"IUS\",\r\n"
        		+ "    \"sessionId\": \"5RC0BY7ckyCV9JL0_xgg_HCkwMmUQUSsvzjYPzRk\",\r\n"
        		+ "    \"ipAddress\": \"127.0.0.1\",\r\n"
        		+ "    \"sendCountry\": \"US\",\r\n"
        		+ "    \"firstName\": \"PRATHIMA\",\r\n"
        		+ "    \"middleName\": \"\",\r\n"
        		+ "    \"lastName\": \"RAJENDRA\",\r\n"
        		+ "     \"emailId\": \"PRATHIMA.R1@yopmail.COM\",\r\n"
        		+ "    \"loginId\": \"PRATHIMA.R1@yopmail.COM\",\r\n"
        		+ "	\"dob\": \"1991-11-22\",\r\n"
        		+ "    \"mobilePhoneCode\": \"1\",\r\n"
        		+ "    \"mobileNo\": \"6124260114\",\r\n"
        		+ "    \"password\": \"Password@1\",\r\n"
        		+ "    \"passwordType\": \"PASSWORD\",\r\n"
        		+ "	\"ssn\" : \"\",\r\n"
        		+ "    \"recvCountry\": \"IN\",\r\n"
        		+ "    \"marketingRef\": \"website~google\",\r\n"
        		+ "    \"custType\": \"INDIVIDUAL\",\r\n"
        		+ "    \"periodicUpdate\": \"Y\",\r\n"
        		+ "    \"marketingCommunication\": \"~EMAIL~SMS~SOCIAL_MEDIA~CALL~\",\r\n"
        		+ "    \"leadId\": \"137125\",\r\n"
        		+ "    \"address\" : \"123 street newyork united states\",\r\n"
        		+ "	\"userId\" : \"6715155869\",\r\n"
        		+ "	\"accountNo\" : \"101566545\",\r\n"
        		+ "	\"rgtn\" : \"67151558690001\",\r\n"
        		+ "	\"txnRefNo\" : \"IUS67151558690001\"\r\n"
        		+ "	\"newNO\" : \"671515586900011\"\r\n"
        		+ "}";*/
        // Mask PII in the log message
        
        logMessage = "27 Jan 25 04:47:00:0216 CONF (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] ViewTransactionStatus getURl() :https://uat-connect.terrapay.com:21211/eig/gsma/transactions/:\r\n"
        		+ "27 Jan 25 04:47:00:0216 CONF (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] ViewTransactionStatus- getRequestBody() :TPEO000001394242:\r\n"
        		+ "27 Jan 25 04:47:00:0672 INFO (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] res :{\r\n"
        		+ "		  \"serverCorrelationId\" : \"TPEO000001394242\",\r\n"
        		+ "		  \"clientCorrelationId\" : \"6715155869000\",\r\n"
        		+ "		  \"error\" : {\r\n"
        		+ "		    \"errorCategory\" : \"businessRule\",\r\n"
        		+ "		    \"errorCode\" : \"3002\",\r\n"
        		+ "		    \"errorDescription\" : \"Beneficiary Validation failed\",\r\n"
        		+ "		    \"errorDateTime\" : \"2025-01-27 04:47:00 GMT 67151558690001\"\r\n"
        		+ "		  }\r\n"
        		+ "		}\r\n"
        		+ "		\r\n"
        		+ "27 Jan 25 04:47:00:0673 INFO (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] ViewTransactionStatus parsedResponse : {clientCorrelationId=BT41581515540009, error={\"errorDescription\":\"Beneficiary Validation failed\",\"errorCategory\":\"businessRule\",\"errorDateTime\":\"2025-01-27 04:47:00 GMT\",\"errorCode\":\"3002\"}, serverCorrelationId=TPEO000001394242}\r\n"
        		+ "27 Jan 25 04:47:00:0673 INFO (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] ViewTransactionStatus parsed Response ErrorBlock : {\"errorDescription\":\"Beneficiary Validation failed\",\"errorCategory\":\"businessRule\",\"errorDateTime\":\"2025-01-27 04:47:00 GMT\",\"errorCode\":\"3002\"}\r\n"
        		+ "27 Jan 25 04:47:00:0673 INFO (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] ViewTransactionStatus parsedResponse ErrorBlock : {errorDescription=Beneficiary Validation failed, errorCategory=businessRule, errorDateTime=2025-01-27 04:47:00 GMT, errorCode=3002}\r\n"
        		+ "27 Jan 25 04:47:00:0695 INFO (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] ViewTransactionStatus Response Update Result :1\r\n"
        		+ "27 Jan 25 04:47:00:0731 CONF (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] ViewTransactionStatus getURl() :https://uat-connect.terrapay.com:21211/eig/gsma/transactions/:\r\n"
        		+ "27 Jan 25 04:47:00:0731 CONF (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] ViewTransactionStatus- getRequestBody() :rahuls@gamil.com:\r\n"
        		+ "27 Jan 25 04:47:01:0153 INFO (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] res :{\r\n"
        		+ "		  \"amount\" : \"270.000000\",\r\n"
        		+ "		  \"currency\" : \"USD\",\r\n"
        		+ "		  \"type\" : \"WALLET\",\r\n"
        		+ "		  \"requestDate\" : \"2024-08-29 08:06:05.359\",\r\n"
        		+ "		  \"requestingOrganisationTransactionReference\" : \"BT41581515540013\",\r\n"
        		+ "		  \"debitParty\" : [ {\r\n"
        		+ "		    \"key\" : \"msisdn\",\r\n"
        		+ "		    \"value\" : \"+97389990465\"\r\n"
        		+ "		  } ],\r\n"
        		+ "		  \"creditParty\" : [ {\r\n"
        		+ "		    \"key\" : \"msisdn\",\r\n"
        		+ "		    \"value\" : \"+263772326397\"\r\n"
        		+ " 		\"value\" : \"+263-772326397\"\r\n"
        		+ "		  } ],\r\n"
        		+ "		  \"transactionStatus\" : \"3050:Remit Acknowledged.\",\r\n"
        		+ "		  \"transactionReference\" : \"TPEO000001394850 and 671515586900011\"\r\n"
        		+ "		}\r\n"
        		+ "		\r\n"
        		+ "27 Jan 25 04:47:01:0154 INFO (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] ViewTransactionStatus parsedResponse : {amount=270.000000, debitParty=[{\"value\":\"+97389990465\",\"key\":\"msisdn\"}], transactionStatus=3050:Remit Acknowledged., password=Password@1,transactionReference=TPEO000001394850, requestDate=2024-08-29 08:06:05.359, currency=USD, requestingOrganisationTransactionReference=BT41581515540013, type=WALLET, creditParty=[{\"value\":\"+263772326397\",\"key\":\"msisdn\"}]}\r\n"
        		+ "27 Jan 25 04:47:01:0188 INFO (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] ViewTransactionStatus Response Update Result :1\r\n"
        		+ "27 Jan 25 04:47:01:0222 CONF (BT-0-0-JobScheduler_Worker-1-173-) [TerrapayIntegrations.java] ViewTransactionStatus getURl() :https://uat-connect.terrapay.com:21211/eig/gsma/transactions/:"
        		+ "sql : SELECT a.activityId, a.activityName, a.activityURL, c.roleId FROM activity_mst a, workset_activity_map b, role_workset_map c, userMaster d WHERE a.activityId = b.activityId AND b.worksetId = c.worksetId AND ((c.roleId = d.roleId) OR (c.roleId = (SELECT e.roleId FROM User_Roles e WHERE e.groupId = ? AND e.userId = ? AND e.roleId = ?))) AND c.roleId = ? AND d.userId = ? AND b.groupId = ? AND c.groupId = ? AND a.activityId = ? AND a.isActive = 'Y' \r\n"
        		+ "		params  : [IUS, 7*2*1*5*3*, 1073, 1073, 7*2*1*5*3*, IUS, IUS, 2594]";
        
        
        logMessage = 	 "sql : SELECT a.activityId, a.activityName,a.groupName, a.activityURL, c.roleId,c.roleName FROM activity_mst a, workset_activity_map b, role_workset_map c, userMaster d WHERE a.activityId = b.activityId AND b.worksetId = c.worksetId AND ((c.roleId = d.roleId) OR (c.roleId = (SELECT e.roleId FROM User_Roles e WHERE e.groupId = ? AND e.userId = ? AND e.roleId = ?))) AND c.roleId = ? AND d.userId = ? AND b.groupId = ? AND c.groupId = ? AND a.activityId = ? AND a.isActive = 'Y' \r\n"
        		+ "		params  : [IUS, 7*2*1*5*3*, 1073, 1073, 7*2*1*5*3*, IUS, IUS, 2594]";
        String maskedLog = maskPiiInLog(logMessage);

        // Output the masked log message
        System.out.println(maskedLog);
    }
}