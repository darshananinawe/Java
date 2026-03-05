package com.api.remitGuru.web.controller.transferWebServices;

import java.util.ArrayList;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebResult;
import javax.jws.WebService;
import javax.jws.soap.SOAPBinding;

import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;

@SOAPBinding(style = SOAPBinding.Style.RPC)
@WebService (name="TransferService", targetNamespace="http://album.jsonplugin.com/json/")
public class TransferServicesImpl {
	
	@WebMethod (operationName = "TransferRequest")
    public @WebResult(name="responseData") String TransferRequest(
                    @WebParam(name="requestData") String requestData,
                    @WebParam(name="dataFormat") String dataFormat){
			
		Logger.log("requestData :" + requestData + "  dataFormat :" + dataFormat, "TransferServicesImpl.java", "transferServicesImpl", null, Logger.INFO);
		
		String webName		= EnvProperties.getValue("WEB_NAME");
		String ipAddress	= "127.0.0.0";
		
		ArrayList reqData = new ArrayList();
		String responseData = "";

		reqData.add(requestData);
		reqData.add(dataFormat);
		reqData.add(webName);
		reqData.add(ipAddress);
		reqData.add("RG");
		
		try
	 	{
			TransferRequestHandler trh = new TransferRequestHandler();
			responseData = trh.transferRequestHandler(reqData);
	 	}
	 	catch(Exception e)
		{
	 		responseData = "Invalid Request";
	 		Logger.log("Error in transferRequestHandler :" + reqData, "TransferServicesImpl.java", "transferServicesImpl", e, Logger.CRITICAL, (String)reqData.get(4));
		}	
		
		
		/*HashMap requestDataHm	= new HashMap();		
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
					 		
		 			requestDataHm.put(tmpKey, jPacket);
		 		}
		 	}
	 	}
	 	catch(Exception e)
		{
	 		Logger.log("Error in readJSONRequestData :" + jsonPacket, "getTxnRequestHandler.jsp", "readJSONRequestData", e, Logger.CRITICAL);
		}	 	
	 	
	 	
	 	
	 	JSONObject jsonRespPacket	= new JSONObject();
	 	
	 	try
	 	{
		 	jsonRespPacket.put("requestId",(String)requestDataHm.get("requestId"));
			jsonRespPacket.put("responseType",(String)requestDataHm.get("requestType"));
			jsonRespPacket.put("groupId",(String)requestDataHm.get("groupId"));
			jsonRespPacket.put("loginId",(String)requestDataHm.get("loginId"));	
			jsonRespPacket.put("status","S");
			jsonRespPacket.put("key",(String)requestDataHm.get("key")); 
	
			
			jsonRespPacket.put("sessionId","111222333");
			jsonRespPacket.put("firstName","John");
			jsonRespPacket.put("lastName","Smith");
			jsonRespPacket.put("lastLoginTime","Today @ 6:00 PM");
			
			jsonRespPacket.put("responseId",(String)requestDataHm.get("requestId") + "111");
	 	}
	 	catch(Exception e)
		{
	 		Logger.log("Error in createJSONRequestData :" + jsonRespPacket, "getTxnRequestHandler.jsp", "readJSONRequestData", e, Logger.CRITICAL);
		}	 	
	 	
		
        return jsonRespPacket.toString();*/
	 	
	 	Logger.log("responseData :" + responseData + "  dataFormat :" + dataFormat, "TransferServicesImpl.java", "transferServicesImpl", null, Logger.INFO, (String)reqData.get(4));
        
        return responseData;
    }
}



