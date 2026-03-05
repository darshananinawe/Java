package com.demo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ParseCarResponse {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		String actCode="",memSeqno="",memIdnum="";
		String res = "{\"MessageType\":\"1210\",\"ProcCode\":\"MDM003\",\"ActCode\":\"000\",\"createPersonResponse\":{\"Person\":{\"caudRecno\":\"2633110\",\"maudRecno\":\"2633110\",\"memSeqno\":\"37\",\"memStat\":\"A\",\"memVerno\":\"0\",\"personId\":{\"memIdnum\":\"10000001030\",\"srcCode\":\"CUST\"}}}}";
		HashMap<String,String> respResult =new HashMap<String,String>();
		Map<String, String> resultHM = new HashMap<String, String>();
		
		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(res);
		
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
		try 
		{
			resultHM = trjsonp.readJSONRequestData(reqData);	
			
			reqData = new ArrayList<String>();
			reqData.add(resultHM.get("createPersonResponse"));
			Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);	
			resultHM.putAll(responseHmNew);
			
			reqData = new ArrayList<String>();
			reqData.add(resultHM.get("Person"));
			Map<String,String> responseHmNew1 = trjsonp.readJSONRequestData(reqData);	
			resultHM.putAll(responseHmNew1);
			
			reqData = new ArrayList<String>();
			reqData.add(resultHM.get("personId"));
			Map<String,String> responseHmNew2 = trjsonp.readJSONRequestData(reqData);	
			resultHM.putAll(responseHmNew2);
		} 
		catch (Exception e) 
		{
			e.printStackTrace();
		}
		
		System.out.println("resultHM :"+resultHM);
		
		//System.out.println("resultHM :"+resultHM.get("createPersonResponse"));
		//System.out.println("memSeqno :"+resultHM.get("memSeqno"));
		//System.out.println("resultHM :"+resultHM.get("createPersonResponse"));
		
		if(null != resultHM && resultHM.size() > 0)
		{
			actCode  = resultHM.get("ActCode") == null ? "" : resultHM.get("ActCode");
			memSeqno = resultHM.get("memSeqno") == null ? "" : resultHM.get("memSeqno");
			memIdnum = resultHM.get("memIdnum") == null ? "" : resultHM.get("memIdnum");
		}
		
		System.out.println("actCode :"+actCode);
		System.out.println("memSeqno :"+memSeqno);
		System.out.println("memIdnum :"+memIdnum);
	}
	
	private static Map<String, String> parseTUResponse(String jsonString ,String groupId)
	{
		com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		

		ArrayList<String> reqData = new ArrayList<String>();
		reqData.add(jsonString);
		Map<String,String> responseHm = trjsonp.readJSONRequestData(reqData);	
		
		if(null != responseHm && responseHm.size() > 0)
		{
			
			try 
			{
				reqData = new ArrayList<String>();
				reqData.add(responseHm.get("createPersonResponse"));
				Map<String,String> responseHmNew = trjsonp.readJSONRequestData(reqData);	
				responseHm.putAll(responseHmNew);
				
				reqData = new ArrayList<String>();
				reqData.add(responseHm.get("Person"));
				Map<String,String> responseHmNew1 = trjsonp.readJSONRequestData(reqData);	
				responseHm.putAll(responseHmNew1);
				
				reqData = new ArrayList<String>();
				reqData.add(responseHm.get("personId"));
				Map<String,String> responseHmNew2 = trjsonp.readJSONRequestData(reqData);	
				responseHm.putAll(responseHmNew2);
			}
			catch (Exception t) 
			{
				t.printStackTrace();
			}
		}	
		
		return responseHm;
	}

}
