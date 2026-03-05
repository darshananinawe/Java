package com.demo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;


public class ParseAURes {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		HashMap<String, String> parsedResponse = new HashMap<String, String>();
		String res = "{\r\n" + 
				"    \"TransactionStatus\": {\r\n" + 
				"        \"ResponseCode\": \"0\",\r\n" + 
				"        \"ResponseMessage\": \"Success\",\r\n" + 
				"        \"ExtendedErrorDetails\": {\r\n" + 
				"            \"messages\": {\r\n" + 
				"                \"code\": \"0\",\r\n" + 
				"                \"message\": \"7387283341 : APP-HFTTEST-1698309456119-543-DC0101 : Success\"\r\n" + 
				"            }\r\n" + 
				"        }\r\n" + 
				"    }\r\n" + 
				"}";
		
		try 
		{
			parsedResponse = parsesendSMSResponse(res,"SEND_SMS");
			
		} 
		catch (Throwable t) 
		{
			t.printStackTrace();
		}
		

	}
	
	private static HashMap<String, String> parsesendSMSResponse(String res, String groupId)
	{
		HashMap<String, String> respMap = new HashMap<String, String>();
		
		try
		{
			if(!"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				Map tempRespMap = new HashMap();
				Map tempRespMap1 = new HashMap();
				Map tempRespMap2 = new HashMap();
				Map tempRespMap3 = new HashMap();
				Map tempRespMap4 = new HashMap();
				ArrayList reqData = new ArrayList();
				reqData.add(res);
				
				try
				{
				
				tempRespMap = trjsonp.readJSONRequestData(reqData); 
				
				String res1 =  (String) tempRespMap.get("TransactionStatus");
				reqData = new ArrayList();
				reqData.add(res1);
				tempRespMap2 = trjsonp.readJSONRequestData(reqData);
				
				String res2 =  (String) tempRespMap2.get("ExtendedErrorDetails");
				reqData = new ArrayList();
				reqData.add(res2);
				tempRespMap3 = trjsonp.readJSONRequestData(reqData);
				
				String res3 =  (String) tempRespMap3.get("messages");
				reqData = new ArrayList();
				reqData.add(res3);
				tempRespMap4 = trjsonp.readJSONRequestData(reqData);
				
				System.out.println("code :"+tempRespMap4.get("code"));
				System.out.println("messages :"+tempRespMap.get("TransactionStatus"));
				System.out.println("ExtendedErrorDetails :"+tempRespMap.get("ExtendedErrorDetails"));
				System.out.println("messages :"+tempRespMap.get("messages"));
			}catch (Exception e) {
				e.printStackTrace();
				// TODO: handle exception
			}
				
				
				
				respMap.put("vdata", (String)tempRespMap.get("messages"));
				respMap.put("status_code", (String)tempRespMap.get("status_code"));
				respMap.put("status", (String)tempRespMap.get("status"));
				respMap.put("message", (String)tempRespMap.get("message"));
				
				JSONArray vdataArry = new JSONArray();
				try 
				{
					vdataArry = respMap.get("vdata") != null ? new JSONArray(respMap.get("vdata").toString()) : new JSONArray();
				}
				catch(Throwable t) 
				{
					//Logger.log("Error while initializing array data response For groupId :" + groupId+": and vdata :"+respMap.get("vdata"), "API_Integrations.java", "API_Integrations", t, Logger.CRITICAL, groupId);
				}
				
				if(vdataArry.length() > 0)
				{
					for(int inneri=0; inneri < vdataArry.length() ; inneri++)
					{
						ArrayList vdataTemp = new ArrayList();
						try 
						{
							vdataTemp.add(vdataArry.get(inneri).toString());
						}
						catch(Throwable t) 
						{
							//Logger.log("Error while parsing generated token array response", "API_Integrations.java", "API_Integrations", t, Logger.CRITICAL, groupId);
						}	
						
						Map tempRespToken	= trjsonp.readJSONRequestData(vdataTemp);	
						respMap.put("mercury_ticket_id", (String)tempRespToken.get("mercury_ticket_id"));
						respMap.put("enquiry_status_code", (String)tempRespMap.get("enquiry_status_code"));
						respMap.put("enquiry_message", (String)tempRespMap.get("enquiry_message"));
						respMap.put("enquiry_status", (String)tempRespMap.get("enquiry_status"));
						respMap.putAll(tempRespToken);
					}
				}
			}
			else
			{
				//Logger.log("Blank Response For groupId :" + groupId+": and response :"+res+":", "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			//Logger.log("Error in parseCredenceDealInquiryResponse", "API_Integrations.java", "API_Integrations", t, Logger.CRITICAL, groupId);
		}
		
		//Logger.log("ResponseMap :" + respMap+":", "API_Integrations.java", "API_Integrations", null, Logger.INFO, groupId);
		
		return respMap;
	}

}
