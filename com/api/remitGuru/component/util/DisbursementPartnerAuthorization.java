package com.api.remitGuru.component.util;
import java.io.FileInputStream;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeMap;
import java.util.zip.Adler32;
import java.util.TimeZone;
import java.util.Locale;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.xml.parsers.DocumentBuilder;
//import org.springframework.web.util.UriUtils;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.DigestUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import java.text.SimpleDateFormat;
import java.util.Date;
public class DisbursementPartnerAuthorization {

    // HMAC SHA256 Algorithm
    private static final String HMAC_SHA256 = "HmacSHA256";

    // Generate Nonce (Random string)
    public static String generateNonce() {
        byte[] nonce = new byte[16];
       
        new SecureRandom().nextBytes(nonce);
        return org.apache.commons.codec.binary.Base64.encodeBase64String(nonce);
    }

    // Get current UNIX timestamp
    public static long getUnixTimestamp() {
        return System.currentTimeMillis() / 1000L;
    }
    
    public String getCurrentDate() {
	    SimpleDateFormat df = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
	    df.setTimeZone(TimeZone.getTimeZone("GMT"));
	    return df.format(new Date());
  }
    
    public String generateSignature(String method, String relativeUrl, String dateHeader, String hmacSecret, String keyId) throws Exception {
		String stringToSign = "(request-target): " + method.toLowerCase() + " " + relativeUrl + "\n" + "date: " + dateHeader;
		Mac mac = Mac.getInstance("HmacSHA256");
		SecretKeySpec secretKey = new SecretKeySpec(hmacSecret.getBytes("UTF-8"), "HmacSHA256");
		mac.init(secretKey);
		byte[] rawHmac = mac.doFinal(stringToSign.getBytes("UTF-8"));
		String base64 = Base64.getEncoder().encodeToString(rawHmac);
		// URL encode if API demands (Postman example you used URLencoding)
		String urlEncoded = URLEncoder.encode(base64, "UTF-8");
		return "Signature keyId=\"" + keyId + "\",algorithm=\"hmac-sha256\",headers=\"(request-target) date\",signature=\"" + urlEncoded + "\"";
  }
    
    // Generate Base64 encoded HMAC signature
    public static String generateSignature(String appId, String apiKey, String method, String requestUri, String nonce, String requestBody) throws Exception {
        long timestamp = getUnixTimestamp();

        // Hash the body using MD5 and encode as Base64
        String requestPayloadHash = "";
        if (requestBody != null && !requestBody.isEmpty()) {
            byte[] md5Hash = DigestUtils.md5(requestBody.getBytes(StandardCharsets.UTF_8));
            requestPayloadHash = org.apache.commons.codec.binary.Base64.encodeBase64String(md5Hash);
        }

        // Encode the URI
        //String encodedUri = UriUtils.encodePath(requestUri.toLowerCase(), StandardCharsets.UTF_8.name());	//changed from orignal yash
        String encodedUri = URLEncoder.encode(requestUri.toLowerCase(), StandardCharsets.UTF_8.name());
        

        // Build the raw signature string (no delimiters)
        String signatureRawData = appId + method.toUpperCase() + encodedUri + timestamp + nonce + requestPayloadHash;

        // Create HMAC with SHA256
        Mac mac = Mac.getInstance(HMAC_SHA256);
        SecretKeySpec secretKey = new SecretKeySpec(apiKey.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
        mac.init(secretKey);

        // Sign the raw signature data and encode in Base64
        byte[] hmacData = mac.doFinal(signatureRawData.getBytes(StandardCharsets.UTF_8));
        String signature = org.apache.commons.codec.binary.Base64.encodeBase64String(hmacData);

        return signature;
    }

    // Example to build the Authorization header value
    public static String buildAuthorizationHeader(String appId, String signature, String nonce, long timestamp) {
        return "hmacauth " + appId + ":" + signature + ":" + nonce + ":" + timestamp;
    }
   
    //Tranglo partner integration START
	public static String buildAuthorizationHeaderTranglo(String uid, String pwd, String rspSign) {
		return "GLOREMIT " + uid + ":" + pwd + ":" + rspSign;
	}
 public static String generateRspSignForGetRatesTranglo(String uid,String currFrom , String currTO, String secretKey) {
	 String concatenatedString = uid + currFrom + currTO;
	 concatenatedString += secretKey;
	 return generateMD5HashTranglo(concatenatedString);
 }

	  public static String generateRspSignForCheckTransactionStatus(String uid, String transId, String secretKey) {
			 String concatenatedString = uid + transId;
			 concatenatedString += secretKey;
			 return generateMD5HashTranglo(concatenatedString);
		 }

	public static String generateRspSignForFundTransferTranglo(String uid, String transId, String trxValue, String sCurr,
			String sIdNum, String sFirstName, String sLastName, String bCurrency, String bIdNum, String bFirstName,
			String bLastName, String bAccType, String bAccNum, String bIssuerCode, String secretKey) {
		String concatenatedString = uid + transId + trxValue + sCurr + sIdNum + sFirstName + sLastName + bCurrency
				+ bIdNum + bFirstName + bLastName + bAccType + bAccNum + bIssuerCode;
		concatenatedString += secretKey;
		return generateMD5HashTranglo(concatenatedString);
	}
	  public static String generateRspSignForTransactionCancelTranglo(String uid,String sample1 , String transId, String secretKey) {
			 String concatenatedString = uid +sample1+ transId;
			 concatenatedString += secretKey;
			 return generateMD5HashTranglo(concatenatedString);
	}

	public static String generateRspSignForValidationTranglo(String uid, String transId, String sIdNum, String bAccType,
			String bAccNum, String bIssuerCode, String secretKey) {
		String concatenatedString = uid + transId + sIdNum + bAccType + bAccNum + bIssuerCode;
		concatenatedString += secretKey;
		return generateMD5HashTranglo(concatenatedString);
	}

	public static String generateRspSignForCheckTransactionStatusTranglo(String uid, String transId, String secretKey) {
		String concatenatedString = uid + transId;
		concatenatedString += secretKey;
		return generateMD5HashTranglo(concatenatedString);
	}

	// Utility method to generate MD5 hash
	private static String generateMD5HashTranglo(String input) {
		try {
			MessageDigest md = MessageDigest.getInstance("MD5");
			byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
			StringBuilder hexString = new StringBuilder();
			for (byte b : hashBytes) {
				String hex = Integer.toHexString(0xff & b);
				if (hex.length() == 1)
					hexString.append('0');
				hexString.append(hex);
			}
			return hexString.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("Error generating MD5 hash", e);
		}
	}
    //Tranglo partner integration END
	
	// DFCC Start
	public String createAuthorizationHeadersDFCC(String userName, String password) {
		// Encode username and password for Basic Authentication
		String auth = userName + ":" + password;
		String encodedAuth = java.util.Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
		return "Basic " + encodedAuth;
	}
	// DFCC End
	
	//SIB Start

	public static String clientencryptSIB(String inputString, String secretKey, String clientId) {
		byte[] encrypted = null;
		try {
			secretKey = secretKey.substring(0, 16);
			clientId = clientId.substring(0, 32);
			IvParameterSpec ivParameterSpec = new IvParameterSpec(secretKey.getBytes("UTF-8"));
			SecretKeySpec secretKeySpec = new SecretKeySpec(clientId.getBytes("UTF-8"), "AES");
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");

			cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);
			encrypted = cipher.doFinal(inputString.getBytes());
			// return Base64.encodeBase64String(encrypted);
			// System.out.println(Base64.encodeBase64String(encrypted));
			return new String(Hex.encodeHex(encrypted));
		} catch (Exception e) {
			Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
		}
		return new String(Hex.encodeHex(encrypted));
	}

	public static String clientdecryptSIB(String inputString, String secretKey, String clientId) {
		byte[] decryptedBytes = null;
		try {
			secretKey = secretKey.substring(0, 16);
			clientId = clientId.substring(0, 32);
			IvParameterSpec ivParameterSpec = new IvParameterSpec(secretKey.getBytes("UTF-8"));
			SecretKeySpec secretKeySpec = new SecretKeySpec(clientId.getBytes("UTF-8"), "AES");
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");

			cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);
			// byte[] decryptedBytes =
			// cipher.doFinal(Base64.decodeBase64(encrypted));
			decryptedBytes = cipher.doFinal(Hex.decodeHex(inputString.toCharArray()));
		} catch (Exception e) {
			Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
		}
		return new String(decryptedBytes);
	}

	// Helper method to generate GlobalTranID
	public String generateGlobalTranIDSIB() {
		String consumerName = "CNSM"; // Replace with your consumer name
		String julianDate = String.format("%03d", java.time.LocalDate.now().getDayOfYear());
		String randomAlphaNumeric = java.util.UUID.randomUUID().toString().substring(0, 9);
		return consumerName + java.time.LocalDate.now().getYear() + julianDate + randomAlphaNumeric;
	}

	//SIB End
	
	public static String generateSignatureForCiti(Map<String, String> sortedParams,String apiPassword) throws NoSuchAlgorithmException {
		StringBuilder dataToHash = new StringBuilder();
		List<String> requestKeys = new ArrayList<>(sortedParams.values());

		// Iterate over the keys in sorted order (you can customize this if needed)
		for (String key : requestKeys) {

			// Append the value of the selected key to dataToHash
			dataToHash.append(key);
		}

		dataToHash.append(apiPassword);
		// Generate SHA-256 hash
		Logger.log("\n CITI  1427 Error data to hash in generate signature " + dataToHash, "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", null, Logger.INFO);
		MessageDigest digest = MessageDigest.getInstance("SHA-256");
		 byte[] hashBytes = digest.digest(dataToHash.toString().getBytes(StandardCharsets.UTF_8));
		//byte[] hashBytes = new byte[0];
		try {
			hashBytes = digest.digest(dataToHash.toString().getBytes("UTF-8"));
			} catch (UnsupportedEncodingException e) {
				Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
				throw new RuntimeException("UTF-8 encoding is not supported", e);
			}

		// Convert the hash to hexadecimal format
		StringBuilder hashHex = new StringBuilder();
		for (byte b : hashBytes) {
			String hex = Integer.toHexString(0xff & b);
			if (hex.length() == 1) {
				hashHex.append('0');
			}
			hashHex.append(hex);
		}
		return hashHex.toString();
	}
	
	public HashMap<String, String> parseIMPSResponse(String xmlString, String groupId) {
	    HashMap<String, String> values = new HashMap<>();
	    try {
	        DocumentBuilder xml = convertStringToDocument(xmlString, groupId);
	        if (xml == null) {
	            return values; // Return empty map if parsing fails
	        }

	        // Get the SOAP Body
	        NodeList bodyList = ((Document) xml).getElementsByTagNameNS("http://schemas.xmlsoap.org/soap/envelope/", "Body");
	        
	       
	        if (bodyList.getLength() == 0) {
	            System.err.println("SOAP Body not found in the response");
	            return values;
	        }
	        Node body = bodyList.item(0);

	        // Look for SendTransactionResponse, GetEchoResponse, Authorized_ConfirmedResponse, QueryTXNStatusResponse, CancelTransactionResponse, GetCurrentBalanceResponse, or AccountValidationV2Response
	        NodeList responseList = body.getChildNodes();
	        for (int i = 0; i < responseList.getLength(); i++) {
	            Node child = responseList.item(i);
	            if (child.getNodeType() == Node.ELEMENT_NODE) {
	                // Check for SendTransactionResponse
	                if (child.getLocalName().equals("SendTransactionResponse") && 
	                    "ClientWebService".equals(child.getNamespaceURI())) {
	                    NodeList resultList = child.getChildNodes();
	                    for (int j = 0; j < resultList.getLength(); j++) {
	                        Node resultNode = resultList.item(j);
	                        if (resultNode.getNodeType() == Node.ELEMENT_NODE && resultNode.getLocalName().equals("SendTransactionResult") &&
	                            "ClientWebService".equals(resultNode.getNamespaceURI())) {
	                            // Extract fields from SendTransactionResult node
	                            NodeList fields = resultNode.getChildNodes();
	                            for (int k = 0; k < fields.getLength(); k++) {
	                                Node field = fields.item(k);
	                                if (field.getNodeType() == Node.ELEMENT_NODE) {
	                                    String fieldName = field.getLocalName();
	                                    String fieldValue = field.getTextContent().trim();
	                                    values.put(fieldName, fieldValue);
	                                }
	                            }
	                        }
	                    }
	                }

	                // Check for GetEchoResponse
	                if (child.getLocalName().equals("GetEchoResponse") && 
	                    "ClientWebService".equals(child.getNamespaceURI())) {
	                    NodeList resultList = child.getChildNodes();
	                    for (int j = 0; j < resultList.getLength(); j++) {
	                        Node resultNode = resultList.item(j);
	                        if (resultNode.getNodeType() == Node.ELEMENT_NODE && resultNode.getLocalName().equals("GetEchoResult") &&
	                            "ClientWebService".equals(resultNode.getNamespaceURI())) {
	                            // Extract fields from GetEchoResult node
	                            NodeList fields = resultNode.getChildNodes();
	                            for (int k = 0; k < fields.getLength(); k++) {
	                                Node field = fields.item(k);
	                                if (field.getNodeType() == Node.ELEMENT_NODE) {
	                                    String fieldName = field.getLocalName();
	                                    String fieldValue = field.getTextContent().trim();
	                                    values.put(fieldName, fieldValue);
	                                }
	                            }
	                        }
	                    }
	                }

	                // Check for Authorized_ConfirmedResponse
	                if (child.getLocalName().equals("Authorized_ConfirmedResponse") && 
	                    "ClientWebService".equals(child.getNamespaceURI())) {
	                    NodeList resultList = child.getChildNodes();
	                    for (int j = 0; j < resultList.getLength(); j++) {
	                        Node resultNode = resultList.item(j);
	                        if (resultNode.getNodeType() == Node.ELEMENT_NODE && resultNode.getLocalName().equals("Authorized_ConfirmedResult") &&
	                            "ClientWebService".equals(resultNode.getNamespaceURI())) {
	                            // Extract fields from Authorized_ConfirmedResult node
	                            NodeList fields = resultNode.getChildNodes();
	                            for (int k = 0; k < fields.getLength(); k++) {
	                                Node field = fields.item(k);
	                                if (field.getNodeType() == Node.ELEMENT_NODE) {
	                                    String fieldName = field.getLocalName();
	                                    String fieldValue = field.getTextContent().trim();
	                                    values.put(fieldName, fieldValue);
	                                }
	                            }
	                        }
	                    }
	                }

	                // Check for QueryTXNStatusResponse
	                if (child.getLocalName().equals("QueryTXNStatusResponse") && 
	                    "ClientWebService".equals(child.getNamespaceURI())) {
	                    NodeList resultList = child.getChildNodes();
	                    for (int j = 0; j < resultList.getLength(); j++) {
	                        Node resultNode = resultList.item(j);
	                        if (resultNode.getNodeType() == Node.ELEMENT_NODE && resultNode.getLocalName().equals("QueryTXNStatusResult") &&
	                            "ClientWebService".equals(resultNode.getNamespaceURI())) {
	                            // Extract fields from QueryTXNStatusResult node
	                            NodeList fields = resultNode.getChildNodes();
	                            for (int k = 0; k < fields.getLength(); k++) {
	                                Node field = fields.item(k);
	                                if (field.getNodeType() == Node.ELEMENT_NODE) {
	                                    String fieldName = field.getLocalName();
	                                    String fieldValue = field.getTextContent().trim();
	                                    values.put(fieldName, fieldValue);
	                                }
	                            }
	                        }
	                    }
	                }

	                // Check for CancelTransactionResponse
	                if (child.getLocalName().equals("CancelTransactionResponse") && 
	                    "ClientWebService".equals(child.getNamespaceURI())) {
	                    NodeList resultList = child.getChildNodes();
	                    for (int j = 0; j < resultList.getLength(); j++) {
	                        Node resultNode = resultList.item(j);
	                        if (resultNode.getNodeType() == Node.ELEMENT_NODE && resultNode.getLocalName().equals("CancelTransactionResult") &&
	                            "ClientWebService".equals(resultNode.getNamespaceURI())) {
	                            // Extract fields from CancelTransactionResult node
	                            NodeList fields = resultNode.getChildNodes();
	                            for (int k = 0; k < fields.getLength(); k++) {
	                                Node field = fields.item(k);
	                                if (field.getNodeType() == Node.ELEMENT_NODE) {
	                                    String fieldName = field.getLocalName();
	                                    String fieldValue = field.getTextContent().trim();
	                                    values.put(fieldName, fieldValue);
	                                }
	                            }
	                        }
	                    }
	                }

	                // Check for GetCurrentBalanceResponse
	                if (child.getLocalName().equals("GetCurrentBalanceResponse") && 
	                    "ClientWebService".equals(child.getNamespaceURI())) {
	                    NodeList resultList = child.getChildNodes();
	                    for (int j = 0; j < resultList.getLength(); j++) {
	                        Node resultNode = resultList.item(j);
	                        if (resultNode.getNodeType() == Node.ELEMENT_NODE && resultNode.getLocalName().equals("GetCurrentBalanceResult") &&
	                            "ClientWebService".equals(resultNode.getNamespaceURI())) {
	                            // Extract fields from GetCurrentBalanceResult node
	                            NodeList fields = resultNode.getChildNodes();
	                            for (int k = 0; k < fields.getLength(); k++) {
	                                Node field = fields.item(k);
	                                if (field.getNodeType() == Node.ELEMENT_NODE) {
	                                    String fieldName = field.getLocalName();
	                                    String fieldValue = field.getTextContent().trim();
	                                    values.put(fieldName, fieldValue);
	                                }
	                            }
	                        }
	                    }
	                }

	                // Check for AccountValidationV2Response
	                if (child.getLocalName().equals("AccountValidationV2Response") && 
	                    "ClientWebService".equals(child.getNamespaceURI())) {
	                    NodeList resultList = child.getChildNodes();
	                    for (int j = 0; j < resultList.getLength(); j++) {
	                        Node resultNode = resultList.item(j);
	                        if (resultNode.getNodeType() == Node.ELEMENT_NODE && resultNode.getLocalName().equals("AccountValidationV2Result") &&
	                            "ClientWebService".equals(resultNode.getNamespaceURI())) {
	                            // Extract fields from AccountValidationV2Result node
	                            NodeList fields = resultNode.getChildNodes();
	                            for (int k = 0; k < fields.getLength(); k++) {
	                                Node field = fields.item(k);
	                                if (field.getNodeType() == Node.ELEMENT_NODE) {
	                                    String fieldName = field.getLocalName();
	                                    String fieldValue = field.getTextContent().trim();
	                                    values.put(fieldName, fieldValue);
	                                }
	                            }
	                        }
	                    }
	                }
	            }
	        }
	    } catch (Exception e) {
	        System.err.println("Error parsing IMPS response for groupId " + groupId + ": " + e.getMessage());
	        Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL,groupId);
	    }
	    return values;
	}

	public HashMap<String, String> parseIMPSResponse(String xmlString, String groupId, String resultNodeName) 
	{
		HashMap<String, String> values = new HashMap<>();
		try {
			Document xml = convertStringToDocumentDtl(xmlString, groupId);
			if (xml == null) {
				return values; // Return empty map if parsing fails
			}

			// Get the SOAP Body
			NodeList bodyList = xml.getElementsByTagNameNS("http://schemas.xmlsoap.org/soap/envelope/", "Body");
			if (bodyList.getLength() == 0) {
				System.err.println("SOAP Body not found in the response");
				return values;
			}
			Node body = bodyList.item(0);

			// Iterate over the child nodes of the SOAP Body
			NodeList responseList = body.getChildNodes();
			for (int i = 0; i < responseList.getLength(); i++) {
				Node child = responseList.item(i);
				if (child.getNodeType() == Node.ELEMENT_NODE) {
					String namespaceURI = child.getNamespaceURI(); // Get namespace dynamically
					NodeList resultList = child.getChildNodes();

					// Check for the specific result node dynamically
					for (int j = 0; j < resultList.getLength(); j++) {
						Node resultNode = resultList.item(j);
						if (resultNode.getNodeType() == Node.ELEMENT_NODE && resultNode.getLocalName().equals(resultNodeName) &&
							namespaceURI.equals(resultNode.getNamespaceURI())) {
							
							// Extract fields from the result node
							NodeList fields = resultNode.getChildNodes();
							for (int k = 0; k < fields.getLength(); k++) {
								Node field = fields.item(k);
								if (field.getNodeType() == Node.ELEMENT_NODE) {
									String fieldName = field.getLocalName();
									String fieldValue = field.getTextContent().trim();
									values.put(fieldName, fieldValue);
								}
							}
							return values; // Return values once the desired node is processed
						}
					}
				}
			}
		} catch (Exception e) {
			System.err.println("Error parsing IMPS response for groupId " + groupId + ": " + e.getMessage());
			Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL,groupId);
		}
		return values;
	}
	
	public static DocumentBuilder convertStringToDocument(String xmlString, String groupId) {
	    try {
	        // Initialize DocumentBuilderFactory
	        //DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
	        DocumentBuilderFactory factory = RGUtil.getDocumentBuilderFactory();
	        factory.setNamespaceAware(true);  // Important to enable namespace awareness
	        factory.setIgnoringElementContentWhitespace(true);
	        
	        // Create DocumentBuilder
	        DocumentBuilder builder = factory.newDocumentBuilder();
	        
	        // Parse the XML string into a Document
	        InputSource inputSource = new InputSource(new StringReader(xmlString));
	        return (DocumentBuilder) builder.parse(inputSource);
	    } catch (Exception e) {
	        System.err.println("Error parsing XML for groupId " + groupId + ": " + e.getMessage());
	        Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL,groupId);
	        return null; // Return null or throw a custom exception based on your requirements
	    }
	}


	public HashMap<String, String> parseIMPSResponseKori(String xmlString, String groupId) {
		HashMap<String, String> values = new HashMap<>();
		try {
			Document xml = convertStringToDocumentDtl(xmlString, groupId);
			if (xml == null) {
				return values; // Return empty map if parsing fails
			}

			// Get all <response> nodes
			NodeList responseNodes = xml.getElementsByTagName("response");
			for (int i = 0; i < responseNodes.getLength(); i++) {
				Node responseNode = responseNodes.item(i);
				String responsePrefix = "response_" + (i + 1) + "_"; // Prefix for each response

				// Extract fields from the <response> node
				NodeList fields = responseNode.getChildNodes();
				for (int j = 0; j < fields.getLength(); j++) {
					Node field = fields.item(j);
					if (field.getNodeType() == Node.ELEMENT_NODE) {
						String fieldName = field.getNodeName();
						String fieldValue = field.getTextContent().trim();

						// Handle nested <result> node
						if (fieldName.equals("result")) {
							NodeList resultFields = field.getChildNodes();
							for (int k = 0; k < resultFields.getLength(); k++) {
								Node resultField = resultFields.item(k);
								if (resultField.getNodeType() == Node.ELEMENT_NODE) {
									String resultFieldName = responsePrefix + "result_" + resultField.getNodeName();
									String resultFieldValue = resultField.getTextContent().trim();

									// Handle nested <errors> inside <result>
									if (resultField.getNodeName().equals("errors")) {
										NodeList errorFields = resultField.getChildNodes();
										for (int l = 0; l < errorFields.getLength(); l++) {
											Node errorField = errorFields.item(l);
											if (errorField.getNodeType() == Node.ELEMENT_NODE) {
												String errorFieldName = resultFieldName + "_error_" + (l + 1);
												String errorFieldValue = errorField.getTextContent().trim();
												values.put(errorFieldName, errorFieldValue);
											}
										}
									} else {
										values.put(resultFieldName, resultFieldValue);
									}
								}
							}
						} else {
							values.put(responsePrefix + fieldName, fieldValue);
						}
					}
				}
			}
		} catch (Exception e) {
			System.err.println("Error parsing IMPS response for groupId " + groupId + ": " + e.getMessage());
			Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL,groupId);
		}
		return values;
	}
	

	public static Document convertStringToDocumentDtl(String xmlString, String groupId) 
	{
		try {
			// Initialize DocumentBuilderFactory
			//DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			DocumentBuilderFactory factory = RGUtil.getDocumentBuilderFactory();
			factory.setNamespaceAware(true);  // Important to enable namespace awareness
			factory.setIgnoringElementContentWhitespace(true);
			
			// Create DocumentBuilder
			DocumentBuilder builder = factory.newDocumentBuilder();
			
			// Parse the XML string into a Document
			InputSource inputSource = new InputSource(new StringReader(xmlString));
			return builder.parse(inputSource);
		} catch (Exception e) {
			System.err.println("Error parsing XML for groupId " + groupId + ": " + e.getMessage());
			Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL,groupId);
			return null; // Return null or throw a custom exception based on your requirements
		}
	}
	
	public String generateCombinationBSI(String[] fields) {
		StringBuilder combination = new StringBuilder();
		for (String field : fields) {
			combination.append(field != null ? field : "");
			Logger.log("111 combination :  " + combination, "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", null, Logger.INFO);
		}
		return combination.toString();
	}
	
	public String hashingAlgoForBSI(String input) throws NoSuchAlgorithmException {
		MessageDigest digest = MessageDigest.getInstance("SHA-256");
		byte[] hash = digest.digest(input.getBytes());
		StringBuilder hexString = new StringBuilder();
		for (byte b : hash) {
			hexString.append(String.format("%02x", b));
		}
		return hexString.toString();
	}

	public static String capitalizeWordsMoneyMatch(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }
        String[] words = input.trim().toLowerCase().split("\\s+");
        StringJoiner formattedString = new StringJoiner(" ");
        for (String word : words) {
            if (!word.isEmpty()) {
                formattedString.add(Character.toUpperCase(word.charAt(0)) + word.substring(1));
            }
        }
        return formattedString.toString();
    }

	 public HashMap<String, String> parseIMPSResponseShift(String xmlString, String groupId) {
	    HashMap<String, String> values = new HashMap<>();
	    try {
			if(xmlString != null && !"".equals(xmlString))
			{
				Document xml = convertStringToDocumentShift(xmlString, groupId);
				if (xml == null) {
					return values; // Return empty map if parsing fails
				}

				// Get the <return> node
				NodeList returnNodes = xml.getElementsByTagName("return");
				if (returnNodes.getLength() > 0) {
					Node returnNode = returnNodes.item(0);
					processNodeShift(returnNode, values, ""); // Process the <return> node and its children
				}
			}
	    } catch (Exception e) {
	        System.err.println("Error parsing IMPS response for groupId " + groupId + ": " + e.getMessage());
	        Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL,groupId);
	    }
	    return values;
	}

	
	public void processNodeShift(Node node, HashMap<String, String> values, String parentKey) {
	    NodeList childNodes = node.getChildNodes();
	    for (int i = 0; i < childNodes.getLength(); i++) {
	        Node child = childNodes.item(i);
	        if (child.getNodeType() == Node.ELEMENT_NODE) {
	            // Get the full name of the node (with the namespace)
	            String nodeName = child.getNodeName();
	            String localName = child.getLocalName();  // This is the element name without the namespace
	            String key = parentKey.isEmpty() ? localName : parentKey + "_" + localName;

	            // Log the node being processed for debugging
	           // System.out.println("Processing node: " + nodeName + ", LocalName: " + localName + ", Key: " + key);

	            if (child.hasChildNodes() && child.getChildNodes().getLength() > 1) {
	                // Recursively process nested nodes
	                processNodeShift(child, values, key);
	            } else {
	                // Extract value for leaf nodes
	                String value = child.getTextContent().trim();
	                values.put(key, value);
	                // Log the value being added
	              //  System.out.println("Adding value for key: " + key + " = " + value);
	            }
	        }
	    }
	}

	
	public static Document convertStringToDocumentShift(String xmlString, String groupId) {
	    try {
	       // DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
	        DocumentBuilderFactory factory = RGUtil.getDocumentBuilderFactory();
	        factory.setNamespaceAware(true); // Enable namespace awareness
	        factory.setIgnoringElementContentWhitespace(true);
	        
	        DocumentBuilder builder = factory.newDocumentBuilder();
	        InputSource inputSource = new InputSource(new StringReader(xmlString));
	        return builder.parse(inputSource);
	    } catch (Exception e) {
	        //System.err.println("Error parsing XML for groupId " + groupId + ": " + e.getMessage());
	        Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL,groupId);
	        return null; // Return null or throw a custom exception based on your requirements
	    }
	}


	public static String generateMD5HashShift(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(input.getBytes());

            // Convert the byte array into a hexadecimal string
            StringBuilder hexString = new StringBuilder();
            for (byte b : messageDigest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 Algorithm not found", e);
        }
    }

    public HashMap<String, String> parseIMPSResponseUPT(String xmlString) {
        HashMap<String, String> values = new HashMap<>();
        try {
            Document xml = convertStringToDocumentUPT(xmlString);
            if (xml == null) {
                return values; // Return empty map if parsing fails
            }

            // Get the SOAP Body
            NodeList bodyList = xml.getElementsByTagNameNS("http://schemas.xmlsoap.org/soap/envelope/", "Body");
            if (bodyList.getLength() == 0) {
                System.err.println("SOAP Body not found in the response");
                return values;
            }

            Node body = bodyList.item(0);

            // Recursively parse the body
            traverseNodesUPT(body, "", values);

        } catch (Exception e) {
            Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
        }
        return values;
    }

    public static void traverseNodesUPT(Node node, String parentKey, HashMap<String, String> values) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            Element element = (Element) node;
            String nodeName = element.getLocalName(); // Get local name (ignoring namespace)

            // Build the key using parent key
            String key = parentKey.isEmpty() ? nodeName : parentKey + "." + nodeName;

            // Check if the node has child elements
            NodeList children = node.getChildNodes();
            boolean hasChildElements = false;
            StringBuilder textContent = new StringBuilder();

            for (int i = 0; i < children.getLength(); i++) {
                Node child = children.item(i);
                if (child.getNodeType() == Node.ELEMENT_NODE) {
                    hasChildElements = true;
                    traverseNodesUPT(child, key, values); // Recursive call
                } else if (child.getNodeType() == Node.TEXT_NODE) {
                    textContent.append(child.getTextContent().trim());
                }
            }

            // If no child elements, store the text content
            if (!hasChildElements) {
                values.put(key, textContent.toString());
            }
        }
    }

    public static Document convertStringToDocumentUPT(String xmlString) {
        try {
            // Initialize DocumentBuilderFactory
            //DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilderFactory factory = RGUtil.getDocumentBuilderFactory();
            
            factory.setNamespaceAware(true); // Enable namespace awareness
            factory.setIgnoringElementContentWhitespace(true);

            // Create DocumentBuilder
            DocumentBuilder builder = factory.newDocumentBuilder();

            // Parse the XML string into a Document
            InputSource inputSource = new InputSource(new StringReader(xmlString));
            return builder.parse(inputSource);
        } catch (Exception e) {
            Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
            return null;
        }
    }
    
    
	public static String generateApiAuthToken(String apiKey, String apiSecret) {
        try {
            //System.out.println("Starting authentication");

            // Get the current date-time in the format YYYYMMDD_HHMMSS
            String date = getCurrentDateTime();

            // Generate the HMAC-SHA512 signature
            String sig = generateHmacSha512(date, apiSecret);

            // Convert the signature to binary
            byte[] sigBinary = hexStringToByteArray(sig);

            // Encode to Base64
            String sigBase64 = Base64.getEncoder().encodeToString(sigBinary);

            // Create the authInfo
            String authInfo = Base64.getEncoder()
                    .encodeToString((apiKey + ":" + date + ":" + sigBase64).getBytes(StandardCharsets.UTF_8));

            return authInfo;

        } catch (Exception e) {
            // Log the error
            System.err.println("Error generating API authentication token: " + e.getMessage());
            Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
            return null; // Return null if something goes wrong
        }
    }

    private static String getCurrentDateTime() {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").withZone(ZoneOffset.UTC); // Force UTC time zone
            return formatter.format(Instant.now());
        } catch (Exception e) {
            // Log the error
            System.err.println("Error getting current date and time: " + e.getMessage());
            Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
            return null;
        }
    }

    private static String generateHmacSha512(String data, String key) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            // Log the error
            System.err.println("Error generating HMAC-SHA512 signature: " + e.getMessage());
            Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
            return null;
        }
    }

    // Helper method to convert byte array to hexadecimal string
    private static String bytesToHex(byte[] bytes) {
        try {
            StringBuilder hexString = new StringBuilder();
            for (byte b : bytes) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (Exception e) {
            // Log the error
            System.err.println("Error converting bytes to hex: " + e.getMessage());
            Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
            return null;
        }
    }

    // Helper method to convert hex string to byte array
    private static byte[] hexStringToByteArray(String hex) {
        try {
            int length = hex.length();
            byte[] bytes = new byte[length / 2];
            for (int i = 0; i < length; i += 2) {
                bytes[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4) + Character.digit(hex.charAt(i + 1), 16));
            }
            return bytes;
        } catch (Exception e) {
            // Log the error
            System.err.println("Error converting hex to byte array: " + e.getMessage());
            Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
            return null;
        }
    }

    public static String getFormattedDateToMMddyyyy(String inputDate) {
    	String formattedDate_MMddyyyy = "";
    	SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd"); // Correct input format
    	SimpleDateFormat outputFormat = new SimpleDateFormat("MMddyyyy");  // Desired output format

    	try {
        	if (inputDate == null || inputDate.trim().isEmpty()) {
            		System.out.println("Error: Input date is null or empty.");
            		return "";
        }

        Date date = inputFormat.parse(inputDate);
        formattedDate_MMddyyyy = outputFormat.format(date);  // Converts to MMddyyyy format

    } catch (Exception e) {
        System.out.println("Date Format Error: " + e.getMessage());
    }

    // System.out.println("Final formatted date: " + formattedDate_MMddyyyy);
    return formattedDate_MMddyyyy;
    }

    public String generateAuthDigest(Map<String, String> params, String rrn, String stan, String sharedKey) {
        try {

            // Step 1: Sort parameters alphabetically using TreeMap
            Map<String, String> sortedParams = new TreeMap<>(params);
            
            // Step 2: Concatenate values in sorted order
            StringBuilder inputString = new StringBuilder();
            for (String key : sortedParams.keySet()) {
                inputString.append(sortedParams.get(key));
            }

			
            // Step 3: Append rrn, stan, and sharedKey
            inputString.append(rrn).append(stan).append(sharedKey);

            // Step 4: Compute SHA-256 hash
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(inputString.toString().getBytes(StandardCharsets.UTF_8));
            
            // Step 5: Encode hash in Base64
            return Base64.getEncoder().encodeToString(hash);
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating AuthDigest", e);
        }
    }
    
    public String createPasswordNEC(String password) {
		String encodedPassword = "";
        	if (password != null) {
            		encodedPassword = Base64.getEncoder().encodeToString(password.getBytes(StandardCharsets.US_ASCII));
        	}
        	return encodedPassword;
    	}
    
    public HashMap<String, String> parseIMPSResponseNEC(String xmlString) {
        HashMap<String, String> values = new HashMap<>();
        try {
            Document xml = convertStringToDocumentNEC(xmlString);
            if (xml == null) {
                return values; // Return empty map if parsing fails
            }

            // Get the SOAP Body
            NodeList bodyList = xml.getElementsByTagNameNS("http://schemas.xmlsoap.org/soap/envelope/", "Body");
            if (bodyList.getLength() == 0) {
                System.err.println("SOAP Body not found in the response");
                return values;
            }

            Node body = bodyList.item(0);

            // Recursively parse the body
            traverseNodesUPT(body, "", values);

        } catch (Exception e) {
            Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
        }
        return values;
    }
    
    public static Document convertStringToDocumentNEC(String xmlString) {
        try {
            // Initialize DocumentBuilderFactory
           // DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilderFactory factory = RGUtil.getDocumentBuilderFactory();
            factory.setNamespaceAware(true); // Enable namespace awareness
            factory.setIgnoringElementContentWhitespace(true);

            // Create DocumentBuilder
            DocumentBuilder builder = factory.newDocumentBuilder();

            // Parse the XML string into a Document
            InputSource inputSource = new InputSource(new StringReader(xmlString));
            return builder.parse(inputSource);
        } catch (Exception e) {
            Logger.log("Error in parsing :", "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", e, Logger.CRITICAL);
            return null;
        }
    }

    public static String setCBGParams(HashMap<String, String> paramsMap,String baseUrl){
	    StringBuilder queryString = new StringBuilder();
            for (HashMap.Entry<String, String> entry : paramsMap.entrySet()) {
            	if (queryString.length() > 0) {
                	queryString.append("&");
            	}
            	queryString.append(entry.getKey()).append("=").append(entry.getValue());
            }
            String fullUrl = baseUrl + "?" + queryString.toString();
	    return fullUrl;
    }
    
 // BillingAcctEncrypted Method In AES Form
    public String billingAcctEncrypted(String rawBillingAcct, String aesSecretKeyBase64,String groupId ) {
    	String encoded = "";
         try {
               // decode the Base64 key
               byte[] keyBytes = Base64.getDecoder().decode(aesSecretKeyBase64);
               SecretKeySpec aesKeySpec = new SecretKeySpec(keyBytes, "AES");
               // choose transformation; e.g., AES/ECB/PKCS5Padding
               Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
               cipher.init(Cipher.ENCRYPT_MODE, aesKeySpec);
               byte[] encryptedBytes = cipher.doFinal(rawBillingAcct.getBytes("UTF-8"));
               encoded = Base64.getEncoder().encodeToString(encryptedBytes);
              //String BillingAcctEncrypted = encoded; // Encrypted Billing Account
            }
        catch (Throwable t) {
            Logger.log("\n Error in BillingAcctEncrypted"  , "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", t, Logger.CRITICAL, groupId);
        }
        return encoded;
    }

    //Generate Remittance Creation Signature Method
    public String generateRemittanceCreationSignature(String remittanceRefNumber,String clientTerminalSeqId,String senderName,String beneficiaryName,String billingAcct,String billTypeCode,String amt,String curCode,String acctId,String secureAcctKey,String secretKey,String groupId)
    {
    	String signature = "";  

          try {
               String stringToSign = remittanceRefNumber.trim()
                                    + clientTerminalSeqId.trim()
                                    + senderName.trim()
                                    + beneficiaryName.trim()
                                    + billingAcct.trim()
                                    + billTypeCode.trim()
                                    + amt.trim()
                                    + curCode.trim()
                                    + acctId.trim()
                                    + secureAcctKey.trim()
                                    + secretKey;
              MessageDigest digest = MessageDigest.getInstance("SHA-256");
              byte[] hashBytes = digest.digest(stringToSign.getBytes(StandardCharsets.UTF_8));
              signature = Base64.getEncoder().encodeToString(hashBytes);
         } 
         catch (Throwable t) {
              Logger.log("\n Error in Signature" , "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", t, Logger.CRITICAL, groupId);
         }
    return signature;
  }
   
  //Payment Inquery Signature
    public String generatePaymentInquerySignature(String clientTerminalSeqId,String accountId,String accountType,String secretKey,String groupId)
    {
    	String signature = "";  

          try {
        	  String stringToSign = clientTerminalSeqId.trim() + 
                   	accountId.trim() +
                  	accountType.trim() +
                   	secretKey;
              MessageDigest digest = MessageDigest.getInstance("SHA-256");
              byte[] hashBytes = digest.digest(stringToSign.getBytes(StandardCharsets.UTF_8));
              signature = Base64.getEncoder().encodeToString(hashBytes);
         } 
         catch (Throwable t) {
              Logger.log("\n Error in Signature" , "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", t, Logger.CRITICAL, groupId);
         }
    return signature;
  }
    
 // Helper function to calculate SHA1 hash
    public String sha1Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] messageDigest = md.digest(input.getBytes());
            BigInteger no = new BigInteger(1, messageDigest);
            String hashText = no.toString(16);
            while (hashText.length() < 40) {
                hashText = "0" + hashText;
            }
            return hashText.toUpperCase();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
	
	 // Function to generate PasswordHash
    public String generatePasswordHash(String password, String recordUniqueId) {
        String firstHash = sha1Hex(password);              // SHA1(password)
        String concatenated = firstHash + recordUniqueId; // SHA1(password) + RecordUniqueId
        return sha1Hex(concatenated);                     // Final SHA1
    }
    
  //RBl generateTokenAndTimestamp Method - Bhoomika
    public Map<String, String> generateTokenAndTimestamp(String partnerUserId,String corpId,String checksumKey) {
        Map<String, String> result = new HashMap<>();
        long timeStamp = System.currentTimeMillis() / 1000;
        String timeStampStr = String.valueOf(timeStamp);
        String data = partnerUserId + corpId + timeStampStr + checksumKey;
        Adler32 adler = new Adler32();
            adler.update(data.getBytes(StandardCharsets.UTF_8));
    		String token = String.valueOf(adler.getValue());


        result.put("TimeStamp", timeStampStr);
        result.put("Token", token);
        return result;

    }
    
  //RBl loadPrivateKey Method - Bhoomika
    private static java.security.PrivateKey loadPrivateKey(String filePath) throws Exception {

        java.io.Reader reader = null;
        org.bouncycastle.openssl.PEMParser pemParser = null;

        try {
            reader = new java.io.BufferedReader(
                        new java.io.FileReader(filePath)
                     );

            pemParser = new org.bouncycastle.openssl.PEMParser(reader);

            Object pemObject = pemParser.readObject();
            if (pemObject == null) {
                throw new IllegalArgumentException("Invalid PEM file");
            }

            org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter converter =
                new org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter()
                    .setProvider("BC");

            if (pemObject instanceof org.bouncycastle.openssl.PEMKeyPair) {
                java.security.KeyPair kp =
                    converter.getKeyPair(
                        (org.bouncycastle.openssl.PEMKeyPair) pemObject
                    );
                return kp.getPrivate();
            }

            if (pemObject instanceof org.bouncycastle.asn1.pkcs.PrivateKeyInfo) {
                return converter.getPrivateKey(
                    (org.bouncycastle.asn1.pkcs.PrivateKeyInfo) pemObject
                );
            }

            throw new IllegalArgumentException(
                "Unsupported key format: " + pemObject.getClass()
            );

        } finally {
            try {
                if (pemParser != null) pemParser.close();
            } catch (Exception ignored) {}

            try {
                if (reader != null) reader.close();
            } catch (Exception ignored) {}
        }
    }

    //RBl generateSignature Method - Bhoomika	
    public static String generateSignature(String jsonRequest, String filePath,String groupId)throws Exception {

            PrivateKey privateKey = loadPrivateKey(filePath);

            Signature signature = Signature.getInstance("MD5withRSA");
            signature.initSign(privateKey);
            signature.update(jsonRequest.getBytes(StandardCharsets.UTF_8));

            byte[] signedBytes = signature.sign();
            return Base64.getEncoder().encodeToString(signedBytes);
        }

    //RBl encrypt Method - Bhoomika	
    public static String encrypt(String jsonRequest, String base64Key, String base64IV) throws Exception {
    	
            // Decode Base64 Key and IV
            byte[] keyBytes = Base64.getDecoder().decode(base64Key);
            byte[] ivBytes = Base64.getDecoder().decode(base64IV);

            // Validate AES key length
            if (!(keyBytes.length == 16 || keyBytes.length == 24 || keyBytes.length == 32)) {
                throw new IllegalArgumentException(
                        "Invalid AES key length: " + keyBytes.length + " bytes. Must be 16, 24, or 32 bytes.");
            }
    		
            // Validate IV length
            if (ivBytes.length != 16) {
                throw new IllegalArgumentException(
                        "Invalid IV length: " + ivBytes.length + " bytes. AES-CBC requires 16 bytes.");
            }
    		
            // Create AES key and IV specs
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
    		
            // Initialize Cipher
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
    		
            // Encrypt
            byte[] encrypted = cipher.doFinal(jsonRequest.getBytes(StandardCharsets.UTF_8));
    		
            // Return Base64 string
            return Base64.getEncoder().encodeToString(encrypted);
        }

    //RBl configureSSL Method - Bhoomika	
    // ==================== SSL CONFIGURATION ====================
    public static void configureSSL(String groupId,String passwordForCerti,String filePathForSSL) throws Exception {
    	
       // String p12Path = "/jbossapp/jboss-eap-7.1/Qaone/deployments/Qaone.war/secure/admin/t/remit.pfx";
        String certPath = EnvProperties.getValue("CERTIFICATE_PATH", groupId) == null ? "" : EnvProperties.getValue("CERTIFICATE_PATH", groupId);
        String password = passwordForCerti; // Replace with your actual P12 password
        filePathForSSL= certPath+filePathForSSL;

        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (FileInputStream fis = new FileInputStream(filePathForSSL)) {
            keyStore.load(fis, password.toCharArray());
        }

        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(keyStore, password.toCharArray());

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(kmf.getKeyManagers(), null, new SecureRandom());

        HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
    }
    //generate sessionID 
    public String generateSessionID(String transactionDate,
                                String agentCode,
                                String agentRefNo,
                                String payoutCurrencyCode,
                                String payoutAmount,
                                String secretKey,
                                String groupId) {
String sessionId="";
    try {
        // Step 1: TreeMap for sorting
	        Map<String, String> parameters = new TreeMap<>();
	        parameters.put("TransactionDate", transactionDate);
	        parameters.put("AgentCode", agentCode);
	        parameters.put("AgentRefNo", agentRefNo);
	        parameters.put("PayoutCurrencyCode", payoutCurrencyCode);
	        parameters.put("PayoutAmount", payoutAmount);

	        // Step 2: Build ordered string
	        StringBuilder orderedString = new StringBuilder();
	        orderedString.append(secretKey);

	        for (String key : parameters.keySet()) {
	            orderedString.append(parameters.get(key));
	        }

	        System.out.println("Ordered String = " + orderedString);
	        System.out.println("Length = " + orderedString.length());

	        // Step 3: SHA-256 hash
	         sessionId = DigestUtils.sha256Hex(orderedString.toString());
        return sessionId;

    }  catch (Throwable t) {
        Logger.log("\n Error in sessionId" , "DisbursementPartnerAuthorization.java", "DisbursementPartnerAuthorization", t, Logger.CRITICAL, groupId);
    	return "";
    }
}
     
}
