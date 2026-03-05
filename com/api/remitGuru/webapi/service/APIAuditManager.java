package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import java.util.Map;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.TransferRequestHandlerDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.SQLRepositoryController;
import com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.RemitAPIRequestXSSByPassDTO;
import com.api.remitGuru.webapi.entity.RemitAPIResponseDTO;
import com.fasterxml.jackson.databind.ObjectMapper;

public class APIAuditManager {

	SQLRepositoryController repository;
	
	RGUtil rgUtil = new RGUtil();
	
	public APIAuditManager(){

		repository = new SQLRepositoryController();
	}
	
	public int insertRequestData(ArrayList<String> reqData) {
		
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		
		String requestULID = CurrentThreadRequest.get().get(RequestAttributeTypes.ULID);
		String requestUserID = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);
		String requestGroupID = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
		
		requestULID = requestULID.contentEquals("") ? "0" : requestULID;
		requestUserID = requestUserID.contentEquals("") ? "0" : requestUserID;
		
		String req = "";
		try {			
			req = (String)reqData.get(0);
			
			if (req != null && (req.contains("password") || req.contains("mpin"))) {
				req = getStringWithMaskedPassValue((String)reqData.get(4), req);
			}
		}catch(Exception e) {
			Logger.log("error in writeValueAsString trhDataObj :" + req + "requestedGroupId :"+ (String)reqData.get(4), "getTxnRequestHandler.jsp", "APIAuditManager", null, Logger.INFO, (String)reqData.get(4));
		}
		
		insQry.append(" INSERT INTO TransferRequestAuditTrail	"); 
		insQry.append("    (requestData,		"); 
		insQry.append("    dataFormat,			"); 
		insQry.append("    webName,				"); 
		insQry.append("    ipAddress,			");
		insQry.append("    threadId,			"); 
		insQry.append("    requestUrl,			"); 
		insQry.append("    createdDate)			"); 
		insQry.append(" VALUES					"); 
		insQry.append("    (					"); 
		insQry.append(" 	?,  				"); 
		insQry.append(" 	?,  				"); 
		insQry.append(" 	?,  				"); 
		insQry.append(" 	?,  				"); 
		insQry.append(" 	?,  				"); 
		insQry.append(" 	?,  				"); 
		insQry.append(" 	" + SQLRepository.getCurrentDatetime(requestGroupID) + ")			"); 
	
		params.add(req); //(String)reqData.get(0));//requestData
		paramTypes.add(0);
		params.add((String)reqData.get(1));//dataFormat
		paramTypes.add(0);
		params.add((String)reqData.get(2));//webName
		paramTypes.add(0);
		params.add((String)reqData.get(3));//ipAddress
		paramTypes.add(0);
		params.add(requestGroupID + "-" + requestUserID + "-"+ requestULID + "-" + (Thread.currentThread().getName() +"-"+ Thread.currentThread().getId()).replace("default task-", ""));//threadId 
		paramTypes.add(0);
		params.add((String)reqData.get(5));//requestUrl
		paramTypes.add(0);

		try 
		{
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(4))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(4), new String [] { "REQUESTID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(4))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(4), new String [] { "REQUESTID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(4));			
		}
		catch (Throwable t) 
		{
			insertResult = -1;
			Logger.log("Error in insertRequestData", "getTxnRequestHandler.jsp", "APIAuditManager", t, Logger.CRITICAL, (String)reqData.get(4));			
		}		
		finally
		{
			insQry         = null;
			params         = null;
			paramTypes     = null;	
		}

		return insertResult;
	}
	
	public int insertTransferRequestData(RemitAPIRequestDTO remitAPIReqDTO)
	{                                                
		ArrayList<Object> params          = new ArrayList<Object>();
		ArrayList<Integer> paramTypes     = new ArrayList<Integer>(); 
		StringBuffer insQry	          = new StringBuffer(); 
		int insertResult	          = -1;							  
		
		Logger.log("insertTransferRequestData trhDataObj :" + remitAPIReqDTO.toString() + "requestedGroupId :"+ remitAPIReqDTO.getGroupId(), "getTxnRequestHandler.jsp", "APIAuditManager", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		//JSONObject req = new JSONObject( remitAPIReqDTO );
		
		String req = "";
		ObjectMapper mapper = new ObjectMapper();
		try {			
			req = mapper.writeValueAsString(remitAPIReqDTO);
			
			if (req != null && (req.contains("password") || req.contains("mpin"))) {
				req = getStringWithMaskedPassValue(remitAPIReqDTO.getGroupId(), req);
			}
		}catch(Exception e) {
			Logger.log("error in writeValueAsString trhDataObj :" + remitAPIReqDTO.toString() + "requestedGroupId :"+ remitAPIReqDTO.getGroupId(), "getTxnRequestHandler.jsp", "APIAuditManager", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		}
		
		String requestULID = CurrentThreadRequest.get().get(RequestAttributeTypes.ULID);
		String requestUserID = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);
		String requestGroupID = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
		String requestUrl = CurrentThreadRequest.get().get(RequestAttributeTypes.REQUEST_URL);
		
		if(((requestUrl.endsWith("/country-phone-codes")) || (requestUrl.endsWith("/exchange-rate"))  || (requestUrl.endsWith("/banner-lists")) ||
				(requestUrl.endsWith("/ticker-messages"))))
		{
			Logger.log("skip insertTransferRequestData for request URL :" + requestUrl.toString() + "requestedGroupId :"+ remitAPIReqDTO.getGroupId(), "getTxnRequestHandler.jsp", "APIAuditManager", null, Logger.INFO, remitAPIReqDTO.getGroupId());

			RGUtil rgutil = new RGUtil();
			insertResult = rgutil.generateOtp(6);
			return insertResult;
		}
		
		if((requestUrl.endsWith("/user-doc-upload")) || (requestUrl.endsWith("/verify-user-transunion"))  || (requestUrl.endsWith("verify-user-shuftipro")) ||
				(requestUrl.endsWith("swagger.json")) || (requestUrl.endsWith("user-doc-upload-via"))|| (requestUrl.endsWith("/recv-doc-upload")) || (requestUrl.endsWith("/user-doc-upload-hdfc"))  || (requestUrl.endsWith("/corp-user-doc-upload")) || (requestUrl.endsWith("/invoice-doc-upload")))
    	{
    		req = "document uplaod request body";
    	}
		
		requestULID = requestULID.contentEquals("") ? "0" : requestULID;
		requestUserID = requestUserID.contentEquals("") ? "0" : requestUserID;
	        
		insQry.append("	INSERT INTO TransferRequestDetails(	");  
		insQry.append("	        requestId,			"); 
		insQry.append("	        requestType,		");
		insQry.append("	        sessionId,			"); 
		insQry.append("	        channelId,			");                                           
		insQry.append("	        clientId,			");                                           
		insQry.append("	        dataFormat,			");                                            
		insQry.append("	        groupId,			"); 
		insQry.append("	        userId,				");                                           
		insQry.append("	        webName,			");                                           
		insQry.append("	        ipAddress,			");                                           
		insQry.append("	        requestData,		");                                           
		insQry.append("	        processStatus,		");
		insQry.append("	        threadId,			");
		insQry.append("	        requestUrl,			");
		insQry.append("	        ulId,				");
		insQry.append("	        createdDate)		");                                           
		insQry.append("	    values(					");                                           
		insQry.append("	    ?,						");
		insQry.append("	    ?,						");                                           
		insQry.append("	    ?,						");                                           
		insQry.append("	    ?,						");                                           
		insQry.append("	    ?,						");                                            
		insQry.append("	    ?,						");
		insQry.append("	    ?,						");                                             
		insQry.append("	    ?,						");                                          
		insQry.append("	    ?,						");
		insQry.append("	    ?,						");                                          
		insQry.append("	    ?,						");
		insQry.append("	    ?,						"); 
		insQry.append("	    ?,						"); 
		insQry.append("	    ?,						"); 
		insQry.append("	    ?,						"); 
		
		if("POSTGRE".equals(SQLRepository.getDatabaseType(remitAPIReqDTO.getGroupId())))
		{
			insQry.append("        CURRENT_TIMESTAMP )   ");
		}
		else
		{
			insQry.append("	    " + SQLRepository.getCurrentDatetime(remitAPIReqDTO.getGroupId()) + " ) 	");
		}
		
		params.add(remitAPIReqDTO.getRequestId());
		paramTypes.add(0);
		params.add(remitAPIReqDTO.getRequestType());//requestType 
		paramTypes.add(0);                                                                               
		params.add(remitAPIReqDTO.getSessionId());//sessionId                                                    
		paramTypes.add(0);                                                                               
		params.add(remitAPIReqDTO.getChannelId());//channelId
		paramTypes.add(0);
		params.add(remitAPIReqDTO.getClientId());//clientId                                                    
		paramTypes.add(0);
		params.add("JSON");//remitAPIReqDTO.getDataFormat()                                                
		paramTypes.add(0);
		params.add(remitAPIReqDTO.getGroupId());//groupId  
		paramTypes.add(0); 
		params.add(remitAPIReqDTO.getUserId());//userId                                                      
		paramTypes.add(0);                                                                               
		params.add(EnvProperties.getValue("WEB_NAME"));// remitAPIReqDTO.getWebName()
		paramTypes.add(0);
		params.add(remitAPIReqDTO.getIpAddress());// 
		paramTypes.add(0); 
		params.add(req.toString());//requestData                                            
		paramTypes.add(0); 
		params.add("P");//processStatus
		paramTypes.add(0);
		params.add(requestGroupID + "-" + requestUserID + "-"+ requestULID + "-" + (Thread.currentThread().getName() +"-"+ Thread.currentThread().getId()).replace("default task-", ""));//threadId 
		paramTypes.add(0);
		params.add(requestUrl);// 
		paramTypes.add(0); 
		params.add(requestULID);// ulId
		paramTypes.add(0); 

		try      
		{ 
			if("ORACLE".equals(SQLRepository.getDatabaseType(remitAPIReqDTO.getGroupId())))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, remitAPIReqDTO.getGroupId(), new String [] { "TRDID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(remitAPIReqDTO.getGroupId())))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, remitAPIReqDTO.getGroupId(), new String [] { "TRDID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes,remitAPIReqDTO.getGroupId());
		}                                                                                                
		catch (Throwable t)
		{                                                     
			Logger.log("Error in insertTransferRequestData ", "getTxnRequestHandler.jsp", "APIAuditManager", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			insertResult = -1;
		}		                                                                                         
		finally                                                                                          
		{          
			insQry         = null;                                                                   
			params         = null;                                                            
			paramTypes     = null;	                                                                                                                                  
		} 

		return insertResult;                      
	}
	
	public boolean isRequestIDExists(String groupId, String requestId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> recordData 	= new ArrayList<String[]>();
		boolean result 					= false;

		StringBuffer selectRecordQry = new StringBuffer("SELECT requestId FROM TransferRequestDetails WHERE groupId =  ?  and upper(requestId) = upper( ? ) ");    

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(requestId.toUpperCase());
		paramTypes.add(0);

		try
		{			
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 1)
			{	
				result = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isRequestIDExists", "APIAuditManager.java", "APIAuditManager", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	

		return result;
	}
	
	public int insertTransferResponseData(RemitAPIResponseDTO trhDataObj, String resp)
	{                                                
		ArrayList<Object> params          = new ArrayList<Object>();
		ArrayList<Integer> paramTypes     = new ArrayList<Integer>();  
		StringBuffer insQry				  = new StringBuffer();                                                                                                         
		int insertResult				  = -1;	
		
		Logger.log("insertTransferResponseData trhDataObj :" + trhDataObj.toString(), "getTxnRequestHandler.jsp", "APIAuditManager", null, Logger.INFO, trhDataObj.getGroupId());
		String requestULID = CurrentThreadRequest.get().get(RequestAttributeTypes.ULID);
		String requestUserID = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);
		String requestGroupID = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
		
		requestULID = requestULID.contentEquals("") ? "0" : requestULID;
		requestUserID = requestUserID.contentEquals("") ? "0" : requestUserID;

		insQry.append("	INSERT INTO TransferResponseDetails (   ");      
		insQry.append("			responseType,					");	
		insQry.append("			trdId,							");		
		insQry.append("			requestId,						");	
		insQry.append("			dataFormat,						");	
		insQry.append("			groupId,						");			
		insQry.append("			status,							");		
		insQry.append("			reasonCode,						");	
		insQry.append("			reason,							");		
		insQry.append("			responseData,					");	
		insQry.append("			postStatus,						");	
		insQry.append("			threadId,						");	
		insQry.append("			createdDate            )     	");                
		insQry.append("	    values(								");       
		insQry.append("				 ?,							");
		insQry.append("				 ?,							"); 
		insQry.append("				 ?,							");
		insQry.append("				 ?,							");	
		insQry.append("				 ?,							");     
		insQry.append("				 ?,							");
		insQry.append("				 ?,							");    
		insQry.append("				 ?,							");
		insQry.append("				 ?,							");
		insQry.append("				 ?,							"); 
		insQry.append("				 ?,							"); 
		
		if("POSTGRE".equals(SQLRepository.getDatabaseType(trhDataObj.getGroupId())))
		{
			insQry.append("        CURRENT_TIMESTAMP )   ");
		}
		else
		{
			insQry.append("	    " + SQLRepository.getCurrentDatetime(trhDataObj.getGroupId()) + " ) 	");
		}
		
		params.add(trhDataObj.getResponseType());
		paramTypes.add(0); 											  	
		params.add(trhDataObj.getResponseId());							  	
		paramTypes.add(1);											  	
		params.add(trhDataObj.getRequestId());						  	
		paramTypes.add(0);											  	
		params.add("JSON");						  	
		paramTypes.add(0);											  	
		params.add(trhDataObj.getGroupId());						  	
		paramTypes.add(0);		
		params.add(trhDataObj.getStatus());
		paramTypes.add(0);
		params.add(trhDataObj.getErrorCode());
		paramTypes.add(0);
		params.add(trhDataObj.getErrorMessage());
		paramTypes.add(0);
		
		if(resp.length() > 5000)
			resp=resp.substring(0,4999) + "...";
			
		params.add(resp);
		paramTypes.add(0);
		params.add("P");
		paramTypes.add(0);
		params.add(requestGroupID + "-" + requestUserID + "-"+ requestULID + "-" + (Thread.currentThread().getName() +"-"+ Thread.currentThread().getId()).replace("default task-", ""));//threadId 
		paramTypes.add(0);

		try   
		{  
			//Logger.log("insertTransferResponseData :" + insQry + " params : " + params + " paramTypes : " + paramTypes, "getTxnRequestHandler.jsp", "APIAuditManager", null, Logger.INFO, trhDataObj.getGroupId());
			if("ORACLE".equals(SQLRepository.getDatabaseType(trhDataObj.getGroupId())))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, trhDataObj.getGroupId(), new String [] { "responseId" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(trhDataObj.getGroupId())))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, trhDataObj.getGroupId(), new String [] { "responseId" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes,trhDataObj.getGroupId());
		}
		catch (Throwable t)
		{
			Logger.log("Error in insertTransferResponseData :" + insQry + " params : " + params + " paramTypes : " + paramTypes, "getTxnRequestHandler.jsp", "APIAuditManager", t, Logger.CRITICAL, trhDataObj.getGroupId());                         
		}
		finally                                                                                                                                                     
		{ 
			insQry         = null;
			params         = null;
			paramTypes     = null;
		}

		return insertResult;
	} 
	
	public int updateTransferRequestStatus(String remitRequestId, String groupId, String urlPath)  
	{                                                
		ArrayList<Object> params          = new ArrayList<Object>();
		ArrayList<Integer> paramTypes     = new ArrayList<Integer>(); 
		StringBuffer updateQry			  = new StringBuffer();                              
		int updateResult				  = -1;	
		
		String requestULID = CurrentThreadRequest.get().get(RequestAttributeTypes.ULID);
		String requestUserID = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);

		updateQry.append("	UPDATE TransferRequestDetails 		");
		updateQry.append("	SET		processStatus	= ?,		");	
		
		if(urlPath.endsWith("/login"))
		{
			updateQry.append("		userId	= ?,				");	
			updateQry.append("		ulId	= ?,				");
		}
		
		if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			updateQry.append("        processDate		= CURRENT_TIMESTAMP    ");
		}
		else
		{
			updateQry.append("			processDate		= " + SQLRepository.getCurrentDatetime(groupId) + "	");	
		}
			
		updateQry.append("	WHERE trdId =?						");
		
		params.add("C");
		paramTypes.add(0);
		
		if(urlPath.endsWith("/login"))
		{
			params.add(requestUserID);
			paramTypes.add(0);
			params.add(requestULID);
			paramTypes.add(0);
		}
			
		params.add(remitRequestId);
		paramTypes.add(0);

		try                                                                                              
		{
			if(urlPath.endsWith("/login"))
				updateResult = repository.executeQuery(updateQry, params, paramTypes, groupId);
			else
				updateResult = 1;
		}
		catch (Throwable t)
		{                                                                                                                                                              
			Logger.log("Error in updateTransferRequestStatus :" + updateQry, "getTxnRequestHandler.jsp", "APIAuditManager", t, Logger.CRITICAL, groupId);                         
		}		                                                                                                                                                    
		finally
		{ 
			updateQry      = null;
			params         = null;
			paramTypes     = null;
		}

		return updateResult;   
	}
	
	public int insertTransferRequestSessionDetails(TransferRequestHandlerDataObj trhDataObj)
	{                                                
		ArrayList<Object> params          = new ArrayList<Object>();
		ArrayList<Integer> paramTypes     = new ArrayList<Integer>();  
		StringBuffer insQry				  = new StringBuffer();                                                                                                         
		int insertResult				  = -1;	
		String groupId = trhDataObj.getGroupId();
		try   
		{
			insQry.append("	INSERT INTO TransferRequestSessionDetails (   ");      
			insQry.append("			trdId,							");	
			insQry.append("			ulId,							");	
			insQry.append("			sessionId,						");	
			insQry.append("			groupId,						");		
			insQry.append("			loginId,						");		
			insQry.append("			sessionStatus,					");	
			insQry.append("			createdDate,			    	");                
			insQry.append("			updatedDate)			    	");
			insQry.append("	    values(								");       
			insQry.append("				 ?,							");
			insQry.append("				 ?,							");
			insQry.append("				 ?,							"); 
			insQry.append("				 ?,							"); 
			insQry.append("				 ?,							"); 
			insQry.append("				 ?,							");     
			
			if("POSTGRE".equals(SQLRepository.getDatabaseType(trhDataObj.getGroupId())))
			{
				insQry.append("        CURRENT_TIMESTAMP ,   ");
				insQry.append("        CURRENT_TIMESTAMP )   ");
			}
			else
			{
				insQry.append("				" + SQLRepository.getCurrentDatetime(groupId) + ",					");  
				insQry.append("				" + SQLRepository.getCurrentDatetime(groupId) + " )					");
			}
			 
			
			params.add(trhDataObj.getTrdId());							  	
			paramTypes.add(1);	
			params.add(trhDataObj.getLoginulId());							  	
			paramTypes.add(1);
			params.add(trhDataObj.getSessionId() ==null ? "NA" : trhDataObj.getSessionId());
			paramTypes.add(0);
			params.add(trhDataObj.getGroupId());						  	
			paramTypes.add(0);											  	
			params.add(trhDataObj.getLoginId());//loginId   			  	
			paramTypes.add(0);     
			params.add("A");
			paramTypes.add(0);		

			insertResult = repository.executeQuery(insQry, params, paramTypes,trhDataObj.getGroupId());
		}		
		catch (Exception e)
		{
			Logger.log("Error in insertTransferRequestSessionDetails :" + insQry + " params : " + params + " paramTypes : " + paramTypes, "getTxnRequestHandler.jsp", "APIAuditManager", e, Logger.CRITICAL, trhDataObj.getGroupId());                         
		}
		catch (Throwable t)
		{
			Logger.log("Error in insertTransferRequestSessionDetails :" + insQry + " params : " + params + " paramTypes : " + paramTypes, "getTxnRequestHandler.jsp", "APIAuditManager", t, Logger.CRITICAL, trhDataObj.getGroupId());                         
		}
		finally                                                                                                                                                     
		{ 
			insQry         = null;
			params         = null;
			paramTypes     = null;
		}

		return insertResult;
	}
	
	public int updateTransferRequestSessionDetails(String groupId, String loginId, String sessionId)
	{    
		ArrayList<Object> params	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 		= new StringBuffer();
		int updateResult 		= -1;

		updQry.append(" UPDATE	TransferRequestSessionDetails	");
		
		if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			updQry.append(" SET		updatedDate =CURRENT_TIMESTAMP )   ");
		}
		else
		{
			updQry.append("	SET		updatedDate = " + SQLRepository.getCurrentDatetime(groupId) + "			");
		}
		
		updQry.append(" WHERE									");
		updQry.append("			groupId	= ?						");
		updQry.append("	AND		loginId	= ?						");
		updQry.append("	AND		sessionId = ?					");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(sessionId);
		paramTypes.add(0);

		try
		{
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransferRequestSessionDetails", "APIAuditManager.java", "APIAuditManager", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			updQry	    = null;
			params      = null;
			paramTypes  = null;
		}

		return updateResult;
	}
	
	public int checkNoofLoginAttmpts(String groupId, String loginId, String userAgent)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> recordData 	= new ArrayList<String[]>();
		int noofaAttempts 				= 0;

		StringBuffer selectRecordQry = new StringBuffer("SELECT COUNT(loginid) FROM UserFailLoginAttempts  WHERE " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),loginFailTime,121)", groupId) + " = " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10)," + SQLRepository.getCurrentDatetime(groupId) + " ,121)", groupId) + " AND groupId =  ?   AND loginId =  ?  AND upper(userAgent) =  ? ");    
		
		if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    selectRecordQry = new StringBuffer(
		        "SELECT COUNT(loginid) " +
		        "FROM UserFailLoginAttempts " +
		        "WHERE loginFailTime::date = CURRENT_DATE " +
		        "AND groupId = ? " +
		        "AND loginId = ? " +
		        "AND UPPER(userAgent) = ?"
		    );
		}
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);
		params.add(userAgent.toUpperCase());
		paramTypes.add(0);

		try
		{			
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				String [] data = (String[]) recordData.get(0);	
				noofaAttempts = data[0] == null ? Integer.parseInt("0") : Integer.parseInt(data[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkNoofLoginAttmpts", "APIAuditManager.java", "APIAuditManager", t, Logger.CRITICAL, groupId);
			noofaAttempts = 0;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	

		return noofaAttempts;
	}
	
	public boolean checkISLoggedIn(String groupId, String loginId, String sessionId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> recordData 	= new ArrayList<String[]>();
		boolean isLoggedIn 				= false;
		String sessionStatus			= "I";

		StringBuffer selectRecordQry = new StringBuffer("SELECT sessionStatus, sessionId, groupId,loginId , createdDate FROM TransferRequestSessionDetails WHERE groupId = ? AND loginId = ? AND sessionId = ? AND updatedDate >= DateAdd(MINUTE,-20," + SQLRepository.getCurrentDatetime(groupId) + ") ORDER BY trdId DESC ");  
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			selectRecordQry = new StringBuffer("SELECT sessionStatus, sessionId, groupId,loginId , createdDate FROM TransferRequestSessionDetails WHERE groupId = ? AND loginId = ? AND sessionId = ? AND updatedDate >= (sysdate - interval '20' minute)   ORDER BY trdId DESC ");
		} 
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) 
		{
		    selectRecordQry = new StringBuffer(
		            "SELECT sessionStatus, sessionId, groupId, loginId, createdDate " +
		            "FROM TransferRequestSessionDetails " +
		            "WHERE groupId = ? " +
		            "AND loginId = ? " +
		            "AND sessionId = ? " +
		            "AND updatedDate >= (CURRENT_TIMESTAMP - INTERVAL '20 minutes') " +
		            "ORDER BY trdId DESC"
		        );
		}

			
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);
		params.add(sessionId);
		paramTypes.add(0);

		try
		{			
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				String [] data = (String[]) recordData.get(0);	
				sessionStatus = data[0] == null ? "I" : data[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkNoofLoginAttmpts", "APIAuditManager.java", "APIAuditManager", t, Logger.CRITICAL, groupId);
			isLoggedIn 		= false;
			sessionStatus	= "I";
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	
		
		if(sessionStatus.equals("A"))
		{
			isLoggedIn = true;				
		}

		return isLoggedIn;
	}
	
	public int logoutUser(String sessionId, String groupId , String logindId)
	{     
		SQLRepositoryController repository = new SQLRepositoryController();
		int insertResult		= -1;
		StringBuffer insQry		= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		try
		{
			insQry.append(" UPDATE TransferRequestSessionDetails SET	");
			if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			{
				insQry.append("statusUpdatedDate = CURRENT_TIMESTAMP )   ");
			}
			else
			{
				insQry.append("statusUpdatedDate = " + SQLRepository.getCurrentDatetime(groupId) + ",			");
			}
			insQry.append("		sessionStatus = 'I'						");
			insQry.append(" WHERE										");
			insQry.append("		sessionId 	= ?							");
			insQry.append("	AND	groupId 	= ?							");
			insQry.append("	AND	loginId	 	= ?							");
			
			params.add(sessionId);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(logindId);
			paramTypes.add(0);
			
			try 
			{
				//Logger.log("logoutUser : "+insQry.toString(), "UserInfo.java", "User", null, Logger.INFO);
				insertResult = repository.executeQuery(insQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in logoutUser", "APIAuditManager.java", "APIAuditManager", t, Logger.CRITICAL, groupId);
				insertResult = -1;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in logoutUser", "APIAuditManager.java", "APIAuditManager", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		}
		finally
		{
			params = null;
			paramTypes = null;
			insQry = null;
			repository = null;
		}
		
		return insertResult;
	} 
	
	public String getLoginulId(String sessionId, String groupId, String loginId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> recordData 	= new ArrayList<String[]>();
		String ulId						= "";

		StringBuffer selectRecordQry = new StringBuffer("SELECT ulId FROM TransferRequestSessionDetails WHERE groupId = ? AND loginId = ? AND sessionId = ? ORDER BY trdId DESC ");    
			
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);
		params.add(sessionId);
		paramTypes.add(0);

		try
		{			
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId.toUpperCase());		

			if(recordData != null && recordData.size() > 0)
			{	
				String [] data = (String[]) recordData.get(0);	
				ulId = data[0] == null ? "" : data[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkNoofLoginAttmpts", "APIAuditManager.java", "APIAuditManager", t, Logger.CRITICAL, groupId);
			ulId	= "";
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	

		return ulId;
	}
	
	
	public int updateTransferRequestAuditTrail(RemitAPIResponseDTO trhDataObj, String resp)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			String auditTrailId = CurrentThreadRequest.get().get(RequestAttributeTypes.AUDITTRAIL_ID);
			String groupId = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
			
			if(!auditTrailId.equals("") && !groupId.equals(""))
			{
				updQry.append(" UPDATE	TransferRequestAuditTrail	");
				updQry.append("	SET		status = ?,					");
				updQry.append("			reasonCode = ?,				");
				updQry.append("			reason = ?,					");
				updQry.append("			responseData = ?,			");
				if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				{
					updQry.append("        updatedDate = CURRENT_TIMESTAMP        ");
				}
				else
				{
					updQry.append("			updatedDate = " + SQLRepository.getCurrentDatetime(groupId) + "		");
				}
				updQry.append(" WHERE								");
				updQry.append("			requestId	= ?				");
	
				params.add(trhDataObj.getStatus());//status
				paramTypes.add(0);
				params.add(trhDataObj.getErrorCode());//reasonCode
				paramTypes.add(0);
				params.add(trhDataObj.getErrorMessage());//reason
				paramTypes.add(0);
				
				if(resp.length() > 5000)
					resp=resp.substring(0,4999) + "...";
				
				params.add(resp);//responseData
				paramTypes.add(0);
				params.add(auditTrailId);//auditTrailId
				paramTypes.add(0);
				
				
				try
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling updateTransferRequestAuditTrail()", "APIAuditManager.java", "APIAuditManager", t, Logger.CRITICAL, groupId);
					updateResult = -1;
				}
			}
			else
			{
				Logger.log("Error in storing updateTransferRequestAuditTrail() auditTrailId : " + auditTrailId + " : " + groupId + " : " + trhDataObj.getStatus() + " : " + trhDataObj.getErrorCode() + " : " + trhDataObj.getErrorMessage() + " : " + resp , "APIAuditManager.java", "APIAuditManager", null, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransferRequestAuditTrail()", "APIAuditManager.java", "APIAuditManager", t, Logger.CRITICAL, trhDataObj.getGroupId());
			updateResult = -1;
		}
		finally
		{
			updQry	    = null;
			params      = null;
			paramTypes  = null;	
		}
		return updateResult;
		
	}

	public int insertTransferRequestDataXSSByPass(RemitAPIRequestXSSByPassDTO remitAPIReqDTO)
	{                                                
		ArrayList<Object> params          = new ArrayList<Object>();
		ArrayList<Integer> paramTypes     = new ArrayList<Integer>(); 
		StringBuffer insQry	          = new StringBuffer(); 
		int insertResult	          = -1;							  
		
		Logger.log("insertTransferRequestData trhDataObj :" + remitAPIReqDTO.toString() + "requestedGroupId :"+ remitAPIReqDTO.getGroupId(), "getTxnRequestHandler.jsp", "APIAuditManager", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		
		//JSONObject req = new JSONObject( remitAPIReqDTO );
		
		String req = "";
		ObjectMapper mapper = new ObjectMapper();
		try {			
			req = mapper.writeValueAsString(remitAPIReqDTO);			
		}catch(Exception e) {
			Logger.log("error in writeValueAsString trhDataObj :" + remitAPIReqDTO.toString() + "requestedGroupId :"+ remitAPIReqDTO.getGroupId(), "getTxnRequestHandler.jsp", "APIAuditManager", null, Logger.INFO, remitAPIReqDTO.getGroupId());
		}
		
		String requestULID = CurrentThreadRequest.get().get(RequestAttributeTypes.ULID);
		String requestUserID = CurrentThreadRequest.get().get(RequestAttributeTypes.USERID);
		String requestGroupID = CurrentThreadRequest.get().get(RequestAttributeTypes.GROUPID);
		String requestUrl = CurrentThreadRequest.get().get(RequestAttributeTypes.REQUEST_URL);
		
		requestULID = requestULID.contentEquals("") ? "0" : requestULID;
		requestUserID = requestUserID.contentEquals("") ? "0" : requestUserID;
	        
		insQry.append("	INSERT INTO TransferRequestDetails(	");  
		insQry.append("	        requestId,			"); 
		insQry.append("	        requestType,		");
		insQry.append("	        sessionId,			"); 
		insQry.append("	        channelId,			");                                           
		insQry.append("	        clientId,			");                                           
		insQry.append("	        dataFormat,			");                                            
		insQry.append("	        groupId,			"); 
		insQry.append("	        userId,				");                                           
		insQry.append("	        webName,			");                                           
		insQry.append("	        ipAddress,			");                                           
		insQry.append("	        requestData,		");                                           
		insQry.append("	        processStatus,		");
		insQry.append("	        threadId,			");
		insQry.append("	        requestUrl,			");
		insQry.append("	        ulId,				");
		insQry.append("	        createdDate)		");                                           
		insQry.append("	    values(					");                                           
		insQry.append("	    ?,						");
		insQry.append("	    ?,						");                                           
		insQry.append("	    ?,						");                                           
		insQry.append("	    ?,						");                                           
		insQry.append("	    ?,						");                                            
		insQry.append("	    ?,						");
		insQry.append("	    ?,						");                                             
		insQry.append("	    ?,						");                                          
		insQry.append("	    ?,						");
		insQry.append("	    ?,						");                                          
		insQry.append("	    ?,						");
		insQry.append("	    ?,						"); 
		insQry.append("	    ?,						"); 
		insQry.append("	    ?,						"); 
		insQry.append("	    ?,						"); 
	
		if("POSTGRE".equals(SQLRepository.getDatabaseType(remitAPIReqDTO.getGroupId())))
		{
			insQry.append("        CURRENT_TIMESTAMP )   ");
		}
		else
		{
			insQry.append("	    " + SQLRepository.getCurrentDatetime(remitAPIReqDTO.getGroupId()) + " ) 	");
		}
		   
		params.add(remitAPIReqDTO.getRequestId());
		paramTypes.add(0);
		params.add(remitAPIReqDTO.getRequestType());//requestType 
		paramTypes.add(0);                                                                               
		params.add(remitAPIReqDTO.getSessionId());//sessionId                                                    
		paramTypes.add(0);                                                                               
		params.add(remitAPIReqDTO.getChannelId());//channelId
		paramTypes.add(0);
		params.add(remitAPIReqDTO.getClientId());//clientId                                                    
		paramTypes.add(0);
		params.add("JSON");//remitAPIReqDTO.getDataFormat()                                                
		paramTypes.add(0);
		params.add(remitAPIReqDTO.getGroupId());//groupId  
		paramTypes.add(0); 
		params.add(remitAPIReqDTO.getUserId());//userId                                                      
		paramTypes.add(0);                                                                               
		params.add(EnvProperties.getValue("WEB_NAME"));// remitAPIReqDTO.getWebName()
		paramTypes.add(0);
		params.add(remitAPIReqDTO.getIpAddress());// 
		paramTypes.add(0); 
		params.add(req.toString());//requestData                                            
		paramTypes.add(0); 
		params.add("P");//processStatus
		paramTypes.add(0);
		params.add(requestGroupID + "-" + requestUserID + "-"+ requestULID + "-" + (Thread.currentThread().getName() +"-"+ Thread.currentThread().getId()).replace("default task-", ""));//threadId 
		paramTypes.add(0);
		params.add(requestUrl);// 
		paramTypes.add(0); 
		params.add(requestULID);// ulId
		paramTypes.add(0); 

		try      
		{ 
			if("ORACLE".equals(SQLRepository.getDatabaseType(remitAPIReqDTO.getGroupId())))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, remitAPIReqDTO.getGroupId(), new String [] { "TRDID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(remitAPIReqDTO.getGroupId())))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, remitAPIReqDTO.getGroupId(), new String [] { "TRDID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes,remitAPIReqDTO.getGroupId());
		}                                                                                                
		catch (Throwable t)
		{                                                     
			Logger.log("Error in insertTransferRequestData ", "getTxnRequestHandler.jsp", "APIAuditManager", t, Logger.CRITICAL, remitAPIReqDTO.getGroupId());
			insertResult = -1;
		}		                                                                                         
		finally                                                                                          
		{          
			insQry         = null;                                                                   
			params         = null;                                                            
			paramTypes     = null;	                                                                                                                                  
		} 

		return insertResult;                      
	}

	public static String getStringWithMaskedPassValue(String groupId, String req) {
		// replace password related data
		try {

			ArrayList<String> reqData = new ArrayList<String>();
			reqData.add(req);

			@SuppressWarnings("unchecked")
			Map<String, String> responseHm = new TransferRequestJSONParser().readJSONRequestData(reqData);

			String passValue = "";
					
			if(null != responseHm && responseHm.containsKey("password"))
			{
				passValue = (String) responseHm.get("password"); //mpin   oldmpin  newmpin

				req = req.replace(passValue, "**********");
			}
			
			if(null != responseHm && responseHm.containsKey("oldPassword"))
			{
				passValue = (String) responseHm.get("oldPassword");

				req = req.replace(passValue, "**********");
			}
			
			if(null != responseHm && responseHm.containsKey("newPassword"))
			{
				passValue = (String) responseHm.get("newPassword");

				req = req.replace(passValue, "**********");
			}
			
			if(null != responseHm && responseHm.containsKey("mpin"))
			{
				passValue = (String) responseHm.get("mpin"); //mpin   oldmpin  newmpin

				req = req.replace(passValue, "**********");
			}
			
			if(null != responseHm && responseHm.containsKey("oldMpin"))
			{
				passValue = (String) responseHm.get("oldMpin");

				req = req.replace(passValue, "**********");
			}
			
			if(null != responseHm && responseHm.containsKey("newMpin"))
			{
				passValue = (String) responseHm.get("newMpin");

				req = req.replace(passValue, "**********");
			}

		} catch (Exception e) {
			Logger.log("Error in getStringWithMaskedPassValue ", "getTxnRequestHandler.jsp", "APIAuditManager", e, Logger.CRITICAL, groupId);
		}
		return req;
	}
	
}
