package com.api.remitGuru.web.controller.transferWebServices;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import org.json.JSONArray;
import org.json.JSONObject;

import com.api.remitGuru.component.util.Logger;

public class TransferRequestJSONParser {
	
	public HashMap readJSONRequestData(ArrayList reqData)
	{
		HashMap requestDataHm	= new HashMap();

		JSONObject jsonPacket =null;

	 	try
	 	{
	 		if(null != reqData && !reqData.isEmpty())
	 		{
	 			if(null != reqData.get(0) && !((String)reqData.get(0)).isEmpty())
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
	 		}
		}
	 	catch(Exception e)
		{
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL, (String)reqData.get(4));
	 		Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}
	
	public static HashMap<String, String> readJSONRequestDataNative(ArrayList<String> reqData) {
		
        HashMap<String, String> requestDataHm = new HashMap<>();

        JSONObject jsonPacket = null;

        try 
        {
            if (reqData != null && !reqData.isEmpty()) 
            {
                String jsonString = reqData.get(0);
                if (jsonString != null && !jsonString.isEmpty()) 
                {
                    jsonPacket = new JSONObject(jsonString);

                    Iterator<String> keys = jsonPacket.keys();
                    while (keys.hasNext()) 
                    {
                        String key = keys.next();
                        Object value = jsonPacket.get(key);

                        String valueStr = "";

                        if (value != null) 
                        {
                            if (value instanceof JSONObject || value instanceof JSONArray) {
                                // Keep nested object/array as JSON string
                                valueStr = value.toString();
                            } 
                            else 
                            {
                                // Handle primitive types (String, numbers, booleans)
                                valueStr = value.toString();
                                // Normalize Unicode and remove extra spaces
                                valueStr = java.text.Normalizer
                                        .normalize(valueStr, java.text.Normalizer.Form.NFKC)
                                        .replaceAll("\\s+", " ")
                                        .trim();
                            }
                        }
                        requestDataHm.put(key, valueStr);
                    }
                }
            }
        } 
        catch (Exception e) 
        {
	 		Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL);
        }
        return requestDataHm;
    }
	
	public String createJsonRequest(Map<String, String> map) 
	{
		JSONObject requestBody 	= new JSONObject();
		
		Iterator<Entry<String, String>> it = map.entrySet().iterator();
		try
		{
			while (it.hasNext()) 
			{
				Map.Entry<String, String> pair = (Map.Entry<String, String>) it.next();
				
				requestBody.put(pair.getKey(),pair.getValue());
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in creating json Iterator : ", "TransferRequestJSONParser.java", "readJSONRequestData", t, Logger.CRITICAL);
		}
		
		Logger.log("created JSON request for JsonRequest : " + requestBody.toString() , "TransferRequestJSONParser.java", "readJSONRequestData", null, Logger.INFO);
		
		return requestBody.toString();
	}
}
