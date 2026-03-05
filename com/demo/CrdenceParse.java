package com.demo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

public class CrdenceParse {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		String res = "{\"head\":{\"status\":\"SUCCESS\",\"statuscode\":\"200\",\"statusMsg\":\"OK\",\"correlationid\":\"8356899851028705\"},\"body\":{\"authtoken\":\"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VyaWQiOiJDMzcyOTM1NyIsInNvdXJjZSI6IkMzNzI5MzU3IiwiYXV0aHVzZXJpZCI6IkMzNzI5MzU3IiwiaWF0IjoxNzE2MDMzOTU0LCJleHAiOjE3MTYwMzc1NTR9.RU24h0szU8hxtbAEFwTHnJXztRT-mBA2bgRE4T687Fg\"}}",
				groupId = "IUK";
		
		ArrayList<String> reqData = new ArrayList<String>();
		
		reqData.add(res);
		
		Map<String,String> resultHM = readJSONRequestDataArr(reqData);
		
		System.out.println("resultHM :"+resultHM.get("body"));
		
		String body = resultHM.get("body");
		
		reqData = new ArrayList<String>();
		
		reqData.add(body);
		
		Map<String,String> resultHM1 = readJSONRequestDataArr(reqData);
		
		System.out.println("resultHM1 :"+resultHM1.get("authtoken"));
//		System.out.println("respMap 1:"+respMap.get("status"));
//		System.out.println("respMap 2:"+respMap.get("enquiry_status"));
//		System.out.println("respMap 3:"+respMap.get("status_code"));

	}
	
	public static HashMap readJSONRequestDataArr(ArrayList reqData)
	{
		HashMap requestDataHm	= new HashMap();

		JSONObject jsonPacket =null;

	 	try
	 	{
	 		jsonPacket = new JSONObject((String)reqData.get(0));
	 		 	
			if(jsonPacket != null)
			{		
				java.util.Iterator itr = jsonPacket.keys();
				
				while(itr.hasNext())
				{
					String tmpKey = (String)itr.next();
					String jPacket= (String) jsonPacket.get(tmpKey).toString();
							
					requestDataHm.put(tmpKey, jPacket.replaceAll("\\s+", " ").trim());
				}
			}			
		}
	 	catch(Exception e)
		{
	 		e.printStackTrace();
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL, (String)reqData.get(4));
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}
	
	public static HashMap readJSONRequestData(String res)
	{
		HashMap requestDataHm	= new HashMap();
		
	 	try
	 	{
	 		JSONArray ary = new JSONArray(res);
	 		
			for (int i = 0; i < ary.length(); i++) 
			{
			    JSONObject jsonobject = ary.getJSONObject(i);
			    
			    requestDataHm.put("forex"+i, jsonobject.getString("forex"));
			    requestDataHm.put("competitor"+i, jsonobject.getString("competitor"));
			    requestDataHm.put("date"+i, jsonobject.getString("date"));
			    requestDataHm.put("buy"+i, jsonobject.getDouble("buy"));
			    requestDataHm.put("sell"+i, jsonobject.getDouble("sell"));
			   
			}			
		}
	 	catch(Exception e)
		{
	 		e.printStackTrace();
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL, (String)reqData.get(4));
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}
	
}
