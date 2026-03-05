 package com.demo;

import java.util.Iterator;

import org.json.JSONException;
import org.json.JSONObject;

public class SampleJava {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		String callbackResponse = "{\r\n" + 
				"    \"reference\": \"fc405f1f-613a-49bf-ba43-7f361c4b5fd4\",\r\n" + 
				"    \"event\": \"verification.accepted\",\r\n" + 
				"    \"country\": \"IN\",\r\n" + 
				"    \"proofs\": {\r\n" + 
				"        \"face\": {\r\n" + 
				"            \"proof\": \"https://api.shuftipro.com/storage/3Z3aGSdN9pK0bg8udNosRFE5YcLlOYJHbn4yPc6DFPWz4xITncWfbTqAI47dT8Pl/face/proof.jpeg?access_token=a7c9b22dcd4f3a2ea624a42d4485548f9066f758\"\r\n" + 
				"        },\r\n" + 
				"        \"document\": {\r\n" + 
				"            \"proof\": \"https://api.shuftipro.com/storage/3Z3aGSdN9pK0bg8udNosRFE5YcLlOYJHbn4yPc6DFPWz4xITncWfbTqAI47dT8Pl/document/proof.jpeg?access_token=a7c9b22dcd4f3a2ea624a42d4485548f9066f758\"\r\n" + 
				"        }\r\n" + 
				"    },\r\n" + 
				"    \"verification_data\": {\r\n" + 
				"        \"document\": {\r\n" + 
				"            \"document_number\": \"MH1320100034570\",\r\n" + 
				"            \"issue_date\": \"2010-09-15\",\r\n" + 
				"            \"expiry_date\": \"2030-09-14\",\r\n" + 
				"            \"dob\": \"1991-05-09\",\r\n" + 
				"            \"name\": {\r\n" + 
				"                \"first_name\": \"Rahul\",\r\n" + 
				"                \"last_name\": \"Injamuri\"\r\n" + 
				"            },\r\n" + 
				"            \"face_match_confidence\": 63,\r\n" + 
				"            \"selected_type\": [\r\n" + 
				"                \"driving_license\"\r\n" + 
				"            ],\r\n" + 
				"            \"supported_types\": [\r\n" + 
				"                \"driving_license\"\r\n" + 
				"            ]\r\n" + 
				"        }\r\n" + 
				"    },\r\n" + 
				"    \"verification_result\": {\r\n" + 
				"        \"document\": {\r\n" + 
				"            \"document\": 1,\r\n" + 
				"            \"face_on_document_matched\": 1,\r\n" + 
				"            \"document_country\": 1,\r\n" + 
				"            \"selected_type\": 1,\r\n" + 
				"            \"name\": 1,\r\n" + 
				"            \"dob\": 1,\r\n" + 
				"            \"document_number\": 1,\r\n" + 
				"            \"expiry_date\": 1,\r\n" + 
				"            \"issue_date\": 1,\r\n" + 
				"            \"document_visibility\": 1,\r\n" + 
				"            \"document_must_not_be_expired\": 1,\r\n" + 
				"            \"document_proof\": null\r\n" + 
				"        },\r\n" + 
				"        \"face\": 1\r\n" + 
				"    },\r\n" + 
				"    \"info\": {\r\n" + 
				"        \"agent\": {\r\n" + 
				"            \"is_desktop\": false,\r\n" + 
				"            \"is_phone\": true,\r\n" + 
				"            \"useragent\": \"Mozilla/5.0 (Linux; Android 11; SAMSUNG SM-M317F) AppleWebKit/537.36 (KHTML, like Gecko) SamsungBrowser/13.0 Chrome/83.0.4103.106 Mobile Safari/537.36\",\r\n" + 
				"            \"device_name\": \"SM-M317F\",\r\n" + 
				"            \"browser_name\": \"\",\r\n" + 
				"            \"platform_name\": \"Android 11\"\r\n" + 
				"        },\r\n" + 
				"        \"geolocation\": {}\r\n" + 
				"    }\r\n" + 
				"}";
		
		JSONObject jsonObject;
		String path = "", docType = "";
		try {
			jsonObject = new JSONObject(callbackResponse);
			JSONObject jsonChildObject1 = (JSONObject)jsonObject.get("proofs");
			Iterator iterator1  = jsonChildObject1.keys();
			String key1 = null;
			while(iterator1.hasNext())
			{
				key1 = (String)iterator1.next();
				
				if(key1.equals("face") || key1.equals("document"))
				{
					JSONObject jsonChildObject2 = (JSONObject)jsonChildObject1.get(key1);
						
						path =	(String)jsonChildObject2.get("proof");
						
						String strImageName = "" , strJumioScanId = "";
						
						if(null!= path && !"".equals(path))
						{
							String[] temp  = path.split("/");
							String temp2   = temp[6] == null ? "" : temp[6];
							strImageName   = temp2.split("\\?")[0];
							strJumioScanId = temp2.split("\\?")[1];
							
							System.out.println("path : "+path +" strImageName :"+strImageName +" strJumioScanId :"+strJumioScanId);
							
							
						}
						
					
				}
			}
			
			System.out.println("docType :"+docType);
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
        
			//System.out.println("mEntry.getKey() : "+mEntry.getKey()+ "mEntry.getValue() : "+mEntry.getValue() );
		//Logger.log("mEntry.getKey() : "+mEntry.getKey()+ "mEntry.getValue() : "+mEntry.getValue() , "shuftipro_Test.jsp", "shuftipro_Test", null, Logger.INFO);

	}

}
