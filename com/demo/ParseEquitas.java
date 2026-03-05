package com.demo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;


public class ParseEquitas {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		String res = "{\r\n" + 
				"		    \"fetchAccountBalanceDetailsResponse\": {\r\n" + 
				"		        \"msgHdr\": {\r\n" + 
				"		            \"result\": \"OK\"\r\n" + 
				"		        },\r\n" + 
				"		        \"msgBdy\": {\r\n" + 
				"		            \"accountTitle\": \"COD ACCT TITLE 100047880734\",\r\n" + 
				"		            \"productCode\": \"1027 - SelfE Half KYC\",\r\n" + 
				"		            \"branchCode\": \"20006 - RAJOURI GARDEN\",\r\n" + 
				"		            \"accountCcy\": \"INR\",\r\n" + 
				"		            \"minAvgBalance\": 0.0,\r\n" + 
				"		            \"averageBalanceDetails\": [\r\n" + 
				"		                {\r\n" + 
				"		                    \"month\": \"August\",\r\n" + 
				"		                    \"avgMonthlyBalance\": 8.0,\r\n" + 
				"		                    \"avgQuaterlyBalance\": 8.0\r\n" + 
				"		                },\r\n" + 
				"		                {\r\n" + 
				"		                    \"month\": \"March\",\r\n" + 
				"		                    \"avgMonthlyBalance\": 8.0,\r\n" + 
				"		                    \"avgQuaterlyBalance\": 8.0\r\n" + 
				"		                },\r\n" + 
				"		                {\r\n" + 
				"		                    \"month\": \"February\",\r\n" + 
				"		                    \"avgMonthlyBalance\": 8.0,\r\n" + 
				"		                    \"avgQuaterlyBalance\": 0.0\r\n" + 
				"		                },\r\n" + 
				"		                {\r\n" + 
				"		                    \"month\": \"January\",\r\n" + 
				"		                    \"avgMonthlyBalance\": 8.0,\r\n" + 
				"		                    \"avgQuaterlyBalance\": 0.0\r\n" + 
				"		                },\r\n" + 
				"		                {\r\n" + 
				"		                    \"month\": \"December\",\r\n" + 
				"		                    \"avgMonthlyBalance\": 8.0,\r\n" + 
				"		                    \"avgQuaterlyBalance\": 7.73\r\n" + 
				"		                },\r\n" + 
				"		                {\r\n" + 
				"		                    \"month\": \"November\",\r\n" + 
				"		                    \"avgMonthlyBalance\": 8.0,\r\n" + 
				"		                    \"avgQuaterlyBalance\": 0.0\r\n" + 
				"		                },\r\n" + 
				"		                {\r\n" + 
				"		                    \"month\": \"October\",\r\n" + 
				"		                    \"avgMonthlyBalance\": 7.19,\r\n" + 
				"		                    \"avgQuaterlyBalance\": 0.0\r\n" + 
				"		                },\r\n" + 
				"		                {\r\n" + 
				"		                    \"month\": \"September\",\r\n" + 
				"		                    \"avgMonthlyBalance\": 7.0,\r\n" + 
				"		                    \"avgQuaterlyBalance\": 7.0\r\n" + 
				"		                },\r\n" + 
				"		                {\r\n" + 
				"		                    \"month\": \"August\",\r\n" + 
				"		                    \"avgMonthlyBalance\": 7.0,\r\n" + 
				"		                    \"avgQuaterlyBalance\": 0.0\r\n" + 
				"		                },\r\n" + 
				"		                {\r\n" + 
				"		                    \"month\": \"July\",\r\n" + 
				"		                    \"avgMonthlyBalance\": 7.0,\r\n" + 
				"		                    \"avgQuaterlyBalance\": 0.0\r\n" + 
				"		                },\r\n" + 
				"		                {\r\n" + 
				"		                    \"month\": \"June\",\r\n" + 
				"		                    \"avgMonthlyBalance\": 7.0,\r\n" + 
				"		                    \"avgQuaterlyBalance\": 7.0\r\n" + 
				"		                },\r\n" + 
				"		                {\r\n" + 
				"		                    \"month\": \"May\",\r\n" + 
				"		                    \"avgMonthlyBalance\": 7.0,\r\n" + 
				"		                    \"avgQuaterlyBalance\": 0.0\r\n" + 
				"		                }\r\n" + 
				"		            ]\r\n" + 
				"		        }\r\n" + 
				"		    }\r\n" + 
				"		}";
		
		long l1 = 0;
		
		HashMap<String,String> respResult =new HashMap<String,String>();
		HashMap<String, String> resultHM = new HashMap<String, String>();
		
		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(res);
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
		resultHM = trjsonp.readJSONRequestData(reqData);
		
		try 
		{
			reqData = new ArrayList<String>();
			reqData.add(resultHM.get("fetchAccountBalanceDetailsResponse"));
			Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);

			reqData = new ArrayList<String>();
			reqData.add(responseHmNew.get("msgHdr"));
			Map<String,String> responseHmNew1 = trjsonp.readJSONRequestData(reqData);	
			respResult.putAll(responseHmNew1);
			
			reqData = new ArrayList<String>();
			reqData.add(responseHmNew.get("msgBdy"));
			Map<String,String> responseHmNew2 = trjsonp.readJSONRequestData(reqData);
			
			JSONArray ary = new JSONArray(responseHmNew2.get("averageBalanceDetails"));
			
			JSONObject jsonobject = null;
			
			/* GET CURRENT MONTH */
			LocalDate currentdate = LocalDate.now();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM");
			String monthNameCurr = currentdate.format(formatter);
			
			for(int i=0; i < ary.length(); i++) 
			{
				jsonobject = ary.getJSONObject(i);
				
				String test  = String.valueOf(jsonobject.get("month")) == null ? "" : String.valueOf(jsonobject.get("month"));
				
				if (monthNameCurr.equalsIgnoreCase(test)) 
				{
					reqData = new ArrayList<String>();
					reqData.add(jsonobject.toString());
					Map<String,String> responseHmNew3 = trjsonp.readJSONRequestData(reqData);
					respResult.putAll(responseHmNew3);
					break;  // Breaks the loop when the target string is found
				}
			}
			
			long l2 = System.currentTimeMillis();
			long l3 = l2-l1;
			System.out.println("l1 :"+l1);
			System.out.println("l2 :"+l2);
			System.out.println("l3 :"+l3);
			
		} 
		catch (Exception e) 
		{
			e.printStackTrace();
			//Logger.log("Error in reading response " + res + "\napi : " + api.toString(), "API_Integrations.java", logname, null, Logger.DEBUG,groupId);	
		}
		
		//Logger.log("fetchAdhar Integration parse Response resultHM : " + resultHM , "API_Integrations.java", logname, null, Logger.DEBUG,groupId);
				
	}

}
