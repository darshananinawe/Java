/*
 * @(#)TransferRequestProcessor.java	22-Nov-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;


import java.io.Serializable;
import java.util.ArrayList;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.TransferRequestHandlerDataObj;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			TransferRequestProcessor

*  Class Description:	This class use to manage TransferRequestProcessor details.

*  Methods List:     
*  
*   public int insertRequestData(ArrayList reqData);
	
	public boolean isRequestIDExists(String groupId, String requestId);
	
	public int insertTransferRequestData(TransferRequestHandlerDataObj trhDataObj);
	
	public int insertTransferResponseData(TransferRequestHandlerDataObj trhDataObj);
	
	public int updateTransferRequestStatus(TransferRequestHandlerDataObj trhDataObj);
	
	public int insertTransferRequestSessionDetails(TransferRequestHandlerDataObj trhDataObj);
	
	public int updateTransferRequestSessionDetails(String groupId, String loginId, String sessionId);
	
	public int checkNoofLoginAttmpts(String groupId, String loginId, String userAgent);
	
	public boolean checkISLoggedIn(String groupId, String loginId, String sessionId);
	
	public int logoutUser(String sessionId, String groupId , String logindId);
	
	public String getLoginulId(String sessionId, String groupId, String loginId);
	
	public ArrayList getSMSAccountDtlsByCountry(ArrayList userData);
	
	public int addTransferUser(ArrayList remitSMSData)
	
	public ArrayList getSMSAccountDtlsById(ArrayList userData);
	
	public ArrayList getSMSTransferUserList(String smsRemitUsrId, String groupId);
	
	public int addSMSTransferRegisteredUser(ArrayList userMobData);
	
	public int modifySMSTransferRegisteredUser(ArrayList smsUsrData);
	
	public int modifySMSTransferUsers(ArrayList smsData);
	
	public int updateTransferRequestAuditTrail(	ArrayList auditRequestResponseData);
	
	public ArrayList getNotifications(ArrayList notfList);
	
	public int addNotificationData(ArrayList lstNotificationList);
	
	public ArrayList getNotificationsList(ArrayList arData);
	
	public int updateNotificationData(ArrayList lstNotificationList);
	
	public ArrayList getNotificationData(ArrayList arData);
 					
*  Method Description:	

*  List of JSPs associated with this class:	 

*  Version:				1.00, 22-Nov-2012

*  Author:				Avenues
*/

public class TransferRequestProcessor implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public TransferRequestProcessor(){

		repository = new SQLRepository();
	}
	
	public int insertRequestData(ArrayList reqData) {
		
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(4));

		insQry.append(" INSERT INTO TransferRequestAuditTrail	"); 
		insQry.append("    (requestData,		"); 
		insQry.append("    dataFormat,			"); 
		insQry.append("    webName,				"); 
		insQry.append("    ipAddress,			"); 
		insQry.append("    createdDate)			"); 
		insQry.append(" VALUES					"); 
		insQry.append("    (					"); 
		insQry.append(" 	?,  				"); 
		insQry.append(" 	?,  				"); 
		insQry.append(" 	?,  				"); 
		insQry.append(" 	?,  				"); 
		insQry.append(" 	" + currentdatetime + ")			"); 
	
		params.add((String)reqData.get(0));//requestData
		paramTypes.add(0);
		params.add((String)reqData.get(1));//dataFormat
		paramTypes.add(0);
		params.add((String)reqData.get(2));//webName
		paramTypes.add(0);
		params.add((String)reqData.get(3));//ipAddress
		paramTypes.add(0);

		try 
		{
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(4))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(4), new String [] { "REQUESTID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(4))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(4), new String [] { "requestId" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(4));			
		}
		catch (Throwable t) 
		{
			insertResult = -1;
			Logger.log("Error in insertRequestData", "TransferRequestProcessor.jsp", "TransferRequestProcessor", t, Logger.CRITICAL,(String)reqData.get(4));			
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
		ArrayList recordData 			= new ArrayList();
		boolean result 					= false;

		StringBuffer selectRecordQry = new StringBuffer("SELECT requestId FROM TransferRequestDetails WHERE groupId =  ?  and upper(requestId) = upper( ? ) ");    

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(requestId.toUpperCase());
		paramTypes.add(0);

		try
		{			
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId.toUpperCase());		

			if(recordData != null && recordData.size() > 1)
			{	
				result = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isRequestIDExists", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, groupId);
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
	
	public int insertTransferRequestData(TransferRequestHandlerDataObj trhDataObj)
	{                                                
		ArrayList<Object> params          = new ArrayList<Object>();
		ArrayList<Integer> paramTypes     = new ArrayList<Integer>(); 
		StringBuffer insQry	          = new StringBuffer(); 
		int insertResult	          = -1;						
		String currentdatetime = SQLRepository.getCurrentDatetime(trhDataObj.getGroupId());
		
		Logger.log("insertTransferRequestData trhDataObj :" + trhDataObj.toString(), "TransferRequestProcessor.jsp", "TransferRequestProcessor", null, Logger.INFO, trhDataObj.getGroupId());
		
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
		insQry.append("	    " + currentdatetime + " ) 			");   
		
		params.add(trhDataObj.getRequestId());
		paramTypes.add(0);
		params.add(trhDataObj.getRequestType());//requestType 
		paramTypes.add(0);                                                                               
		params.add(trhDataObj.getSessionId());//sessionId                                                    
		paramTypes.add(0);                                                                               
		params.add(trhDataObj.getChannelId());//channelId
		paramTypes.add(0);
		params.add(trhDataObj.getClientId());//clientId                                                    
		paramTypes.add(0);
		params.add(trhDataObj.getDataFormat());//dataFormat                                                
		paramTypes.add(0);
		params.add(trhDataObj.getGroupId());//groupId  
		paramTypes.add(0); 
		params.add(trhDataObj.getLoginId());//loginId                                                      
		paramTypes.add(0);                                                                               
		params.add(trhDataObj.getWebName());// 
		paramTypes.add(0);
		params.add(trhDataObj.getIpAddress());// 
		paramTypes.add(0); 
		params.add(trhDataObj.getRequestData().length() > 1000 ? trhDataObj.getRequestData().substring(0,1000) : trhDataObj.getRequestData());//requestData                                            
		paramTypes.add(0); 
		params.add("P");//processStatus
		paramTypes.add(0);
		
		try      
		{ 
			if(trhDataObj.getRequestData().length() > 1000)
				Logger.log("RequestData is greater than 1000  RequestData : " + trhDataObj.getRequestData() + "\ninsQry : " + insQry + "\nparams : " + params, "TransferRequestProcessor.java", "TransferRequestProcessor", null, Logger.WARNING, trhDataObj.getGroupId());

			if("ORACLE".equals(SQLRepository.getDatabaseType(trhDataObj.getGroupId())))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes,trhDataObj.getGroupId(), new String [] { "TRDID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(trhDataObj.getGroupId())))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes,trhDataObj.getGroupId(), new String [] { "trdId" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes,trhDataObj.getGroupId());
		}                                                                                                
		catch (Throwable t)
		{                                                     
			Logger.log("Error in insertTransferRequestData ", "TransferRequestProcessor.jsp", "TransferRequestProcessor", t, Logger.CRITICAL, trhDataObj.getGroupId());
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
	
	public int insertTransferResponseData(TransferRequestHandlerDataObj trhDataObj)
	{                                                
		ArrayList<Object> params          = new ArrayList<Object>();
		ArrayList<Integer> paramTypes     = new ArrayList<Integer>();  
		StringBuffer insQry				  = new StringBuffer();                                                                                                         
		int insertResult				  = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime(trhDataObj.getGroupId());
		
		Logger.log("insertTransferResponseData trhDataObj :" + trhDataObj.toString(), "TransferRequestProcessor.jsp", "TransferRequestProcessor", null, Logger.INFO,trhDataObj.getGroupId());
		
		insQry.append("	INSERT INTO TransferResponseDetails (   ");      
		insQry.append("			responseType,					");	
		insQry.append("			trdId,							");		
		insQry.append("			requestId,						");	
		insQry.append("			dataFormat,						");	
		insQry.append("			groupId,						");		
		//insQry.append("			loginId,						");		
		//insQry.append("			userId,							");		
		//insQry.append("			sessionId,						");	
		insQry.append("			status,							");		
		insQry.append("			reasonCode,						");	
		insQry.append("			reason,							");		
		insQry.append("			responseData,					");	
		insQry.append("			postStatus,						");	
		insQry.append("			createdDate            )     	");                
		insQry.append("	    values(								");       
		insQry.append("				 ?,							");
		insQry.append("				 ?,							"); 
		insQry.append("				 ?,							"); 
		insQry.append("				 ?,							"); 
		//insQry.append("				 ?,							");      
		//insQry.append("				 ?,							");
		//insQry.append("				 ?,							");       
		insQry.append("				 ?,							");     
		insQry.append("				 ?,							");
		insQry.append("				 ?,							");    
		insQry.append("				 ?,							");
		insQry.append("				 ?,							"); 
		insQry.append("				 ?,							"); 
		insQry.append("				" + currentdatetime + " )					");   
		
		params.add(trhDataObj.getResponseType());
		paramTypes.add(0); 											  	
		params.add(trhDataObj.getTrdId());							  	
		paramTypes.add(1);											  	
		params.add(trhDataObj.getRequestId());						  	
		paramTypes.add(0);											  	
		params.add(trhDataObj.getDataFormat());						  	
		paramTypes.add(0);											  	
		params.add(trhDataObj.getGroupId());						  	
		paramTypes.add(0);											  	
		/*params.add(trhDataObj.getUserId());//loginId   			  	
		paramTypes.add(0);      									  	
		params.add(trhDataObj.getUserId() ==null ? "0" : trhDataObj.getUserId());			  	
		paramTypes.add(0);
		params.add(trhDataObj.getSessionId() ==null ? "NA" : trhDataObj.getSessionId());
		paramTypes.add(0);*/
		params.add(trhDataObj.getStatus());
		paramTypes.add(0);
		params.add(trhDataObj.getReasonCode());
		paramTypes.add(0);
		params.add(trhDataObj.getReason());
		paramTypes.add(0);
		params.add(trhDataObj.getResponseData() ==null ? "" : trhDataObj.getResponseData());
		paramTypes.add(0);
		params.add("P");
		paramTypes.add(0);

		try   
		{  
			Logger.log("insertTransferResponseData :" + insQry + " params : " + params + " paramTypes : " + paramTypes, "TransferRequestProcessor.java", "TransferRequestProcessor", null, Logger.INFO, trhDataObj.getGroupId());
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(trhDataObj.getGroupId())))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes,trhDataObj.getGroupId(), new String [] { "RESPONSEID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(trhDataObj.getGroupId())))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes,trhDataObj.getGroupId(), new String [] { "responseId" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes,trhDataObj.getGroupId());
		}
		catch (Throwable t)
		{
			Logger.log("Error in insertTransferResponseData :" + insQry + " params : " + params + " paramTypes : " + paramTypes, "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, trhDataObj.getGroupId());                         
		}
		finally                                                                                                                                                     
		{ 
			insQry         = null;
			params         = null;
			paramTypes     = null;
		}

		return insertResult;
	} 
	
	public int updateTransferRequestStatus(TransferRequestHandlerDataObj trhDataObj)  
	{                                                
		ArrayList<Object> params          = new ArrayList<Object>();
		ArrayList<Integer> paramTypes     = new ArrayList<Integer>(); 
		StringBuffer updateQry			  = new StringBuffer();                              
		int updateResult				  = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime(trhDataObj.getGroupId());

		updateQry.append("	UPDATE TransferRequestDetails 		");
		updateQry.append("	SET		processStatus	= ?,		");		
		updateQry.append("			processDate		= " + currentdatetime + "	");		
		updateQry.append("	WHERE trdId =?						");
		
		params.add("C");
		paramTypes.add(0);
		params.add(trhDataObj.getTrdId());
		paramTypes.add(0);

		try                                                                                              
		{
			//updateResult = repository.executeQuery(updateQry, params, paramTypes, trhDataObj.getGroupId()); //commented for slowness
			updateResult = 1;
		}
		catch (Throwable t)
		{                                                                                                                                                              
			Logger.log("Error in updateTransferRequestStatus :" + updateQry, "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, trhDataObj.getGroupId());                         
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
		String currentdatetime = SQLRepository.getCurrentDatetime(trhDataObj.getGroupId());
		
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
			insQry.append("				" + currentdatetime + ",					");  
			insQry.append("				" + currentdatetime + " )					"); 
			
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
			Logger.log("Error in insertTransferRequestSessionDetails :" + insQry + " params : " + params + " paramTypes : " + paramTypes, "TransferRequestProcessor.java", "TransferRequestProcessor", e, Logger.CRITICAL, trhDataObj.getGroupId());                         
		}
		catch (Throwable t)
		{
			Logger.log("Error in insertTransferRequestSessionDetails :" + insQry + " params : " + params + " paramTypes : " + paramTypes, "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, trhDataObj.getGroupId());                         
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
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		updQry.append(" UPDATE	TransferRequestSessionDetails	");
		updQry.append("	SET		updatedDate = " + currentdatetime + "			");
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
			Logger.log("Error in updateTransferRequestSessionDetails", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, groupId);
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
		ArrayList recordData 			= new ArrayList();
		int noofaAttempts 				= 0;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		StringBuffer selectRecordQry = new StringBuffer("SELECT COUNT(loginid) FROM UserFailLoginAttempts  WHERE " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10),loginFailTime,121)",groupId) + " = " + rgUtil.convertDateFormat("CONVERT(VARCHAR(10)," + currentdatetime + " ,121)",groupId) + " AND groupId =  ?   AND loginId =  ?  AND upper(userAgent) = upper( ? )");    
			
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(loginId.toUpperCase());
		paramTypes.add(0);
		params.add(userAgent.toUpperCase());
		paramTypes.add(0);

		try
		{			
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId.toUpperCase());		

			if(recordData != null && recordData.size() > 0)
			{	
				String [] data = (String[]) recordData.get(0);	
				noofaAttempts = data[0] == null ? Integer.parseInt("0") : Integer.parseInt(data[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkNoofLoginAttmpts", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, groupId);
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
		ArrayList recordData 			= new ArrayList();
		boolean isLoggedIn 				= false;
		String sessionStatus			= "I";
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		StringBuffer selectRecordQry = new StringBuffer("SELECT sessionStatus, sessionId, groupId,loginId , createdDate FROM TransferRequestSessionDetails WHERE groupId = ? AND loginId = ? AND sessionId = ? AND updatedDate >= DateAdd(MINUTE,-20," + currentdatetime + ") ORDER BY trdId DESC ");    
			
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
			Logger.log("Error in checkNoofLoginAttmpts", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, groupId);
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
		SQLRepository repository = new SQLRepository();
		int insertResult		= -1;
		StringBuffer insQry		= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			insQry.append(" UPDATE TransferRequestSessionDetails SET	");
			insQry.append("		statusUpdatedDate = " + currentdatetime + ",			");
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
				Logger.log("Error in logoutUser", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, groupId);
				insertResult = -1;
			}			
		}
		catch(Throwable t)
		{
			Logger.log("Error in logoutUser", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, groupId);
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
		ArrayList recordData 			= new ArrayList();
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
			Logger.log("Error in checkNoofLoginAttmpts", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, groupId);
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
	
	public ArrayList getSMSRemitUserDetails(ArrayList userDetails)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						");
		query.append("		a.smsRemitUsrId, 		");//0
		query.append("		a.groupId, 				");//1
		query.append("		a.userId, 				");//2
		query.append("		a.loginId, 				");//3
		query.append("		a.achAccId, 			");//4
		query.append("		a.achAccId, 			");//5
		query.append("		a.createdBy,			");//6
		query.append("		a.createdDate,			");//7
		query.append("		a.updatedBy,			");//8
		query.append("		a.updatedDate,			");//9
		query.append("		a.sendCountryCode,		");//10	
		query.append("		a.channelId				");//11
		query.append(" FROM							");
		query.append("		SMSTransferRegisteredUsers a 				");
		query.append(" WHERE						");
		query.append("		groupId = ?				");
		query.append(" AND	mobile = ?				");
		query.append(" AND	status = ?				");

		if(!((String)userDetails.get(3)).equals(""))
		{
			query.append(" AND	channelId = ?				");
		}
		
		params.add(((String)userDetails.get(0)).toUpperCase());
		paramTypes.add(0);
		params.add((String)userDetails.get(1));
		paramTypes.add(0);
		params.add((String)userDetails.get(2));
		paramTypes.add(0);

		if(!((String)userDetails.get(3)).equals(""))
		{
			params.add((String)userDetails.get(3));
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getSMSRemitUserDetails"+query + " \n  params : " + params, "TransferRequestProcessor.java", "TransferRequestProcessor", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, (String)userDetails.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSMSRemitUserDetails", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)userDetails.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public boolean isSMSTransferReqPending(ArrayList userDetails)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		boolean result 					= false;

		StringBuffer selectRecordQry = new StringBuffer("SELECT smsRemitTxnId FROM SMSTransferRequestDtls WHERE groupId =  ?  and mobile = ? AND status = 'P' AND channelId = ? ");    

		params.add(((String)userDetails.get(0)).toUpperCase());
		paramTypes.add(0);
		params.add((String)userDetails.get(1));
		paramTypes.add(0);
		params.add((String)userDetails.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("isSMSTransferReqPending : "+selectRecordQry.toString(), "TransferRequestProcessor.java", "TransferRequestProcessor", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)userDetails.get(0));		

			if(recordData != null && recordData.size() > 0)
			{	
				result = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in isSMSTransferReqPending", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)userDetails.get(0));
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
	
	public int updateSMSTransferRequestDtlsStatus(ArrayList transferReqDtls)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();
		int updateResult							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)transferReqDtls.get(0));
		
		updQry.append(" UPDATE SMSTransferRequestDtls SET	 ");
		updQry.append("		status			= ?, 			 ");
		updQry.append("		updatedBy		= ?, 			 ");
		updQry.append("		updatedDate		= " + currentdatetime + "		 ");
		updQry.append("	WHERE 								 ");
		updQry.append("		groupId	= ?						 ");		
		updQry.append("		AND mobile	= ?					 ");
		updQry.append("		AND status	= ?					 ");
		updQry.append("		AND channelId = ?				 ");
		
		params.add((String)transferReqDtls.get(4));//toStatus
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(1));//loginId
		paramTypes.add(0);	
		params.add((String)transferReqDtls.get(0));//groupId
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(2));//mobile
		paramTypes.add(0);	
		params.add((String)transferReqDtls.get(3));//fromStatus
		paramTypes.add(0);	
		params.add((String)transferReqDtls.get(5));//channelId
		paramTypes.add(0);	
	
		try 
		{			
			updateResult = repository.executeQuery(updQry, params, paramTypes,(String)transferReqDtls.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateSMSTransferRequestDtlsStatus", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)transferReqDtls.get(0));
			updateResult = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updQry         = null;
		}	

		return updateResult;
	}
	

	public int updateSMSTransferRequestDtlsStatusById(String smsRemitTxnId,String status,String loginId,String groupId)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();
		int updateResult							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		updQry.append(" UPDATE SMSTransferRequestDtls SET	 ");
		updQry.append("		status			= ?, 			 ");
		updQry.append("		updatedBy		= ?, 			 ");
		updQry.append("		updatedDate		= " + currentdatetime + "		 ");
		updQry.append("	WHERE 								 ");
		updQry.append("		smsRemitTxnId	= ?				 ");		
		updQry.append("		AND groupId		= ?				 ");		
	
		
		params.add(status);//toStatus
		paramTypes.add(0);
		params.add(loginId);//loginId
		paramTypes.add(0);	
		params.add(smsRemitTxnId);//txnId
		paramTypes.add(0);
		params.add(groupId);//groupId
		paramTypes.add(0);
		
		try 
		{			
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateSMSTransferRequestDtlsStatusById", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL,groupId);
			updateResult = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updQry         = null;
		}	

		return updateResult;
	}

	public int updateSMSTransferRequestDtlsRGTN(String smsRemitTxnId,String rgtn,String loginId,String groupId)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();
		int updateResult							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		updQry.append(" UPDATE SMSTransferRequestDtls SET	 ");
		updQry.append("		rgtn			= ?, 			 ");
		updQry.append("		updatedBy		= ?, 			 ");
		updQry.append("		updatedDate		= " + currentdatetime + "		 ");
		updQry.append("	WHERE 								 ");
		updQry.append("		smsRemitTxnId	= ?				 ");
		updQry.append("		AND groupId		= ?				 ");
	
		
		params.add(rgtn);//rgtn
		paramTypes.add(0);
		params.add(loginId);//loginId
		paramTypes.add(0);	
		params.add(smsRemitTxnId);//txnId
		paramTypes.add(0);
		params.add(groupId);//groupId
		paramTypes.add(0);
		
		
		try 
		{			
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateSMSTransferRequestDtlsRGTN", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updQry         = null;
		}	

		return updateResult;
	}

	public int updateSMSTransferRequestDtlsErrCode(String smsRemitTxnId,String errorCode,String loginId,String groupId)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();
		int updateResult							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		String[] errorCodeArr						= new String[3];
		if(errorCode!= null)
			errorCodeArr = errorCode.split("\\|");
		
		Logger.log("errorCode : " + errorCode + "\nerrorCodeArr : " + (errorCodeArr.length > 0 ? errorCodeArr[0] : "-") + " " + (errorCodeArr.length > 1 ? errorCodeArr[1] : "-") + " " + (errorCodeArr.length > 2 ? errorCodeArr[2] : "-"), "TransferRequestProcessor.java", "TransferRequestProcessor", null, Logger.INFO, groupId);
				
		updQry.append(" UPDATE SMSTransferRequestDtls SET	 ");
		updQry.append("		errorCode		= ?, 			 ");
		updQry.append("		errorMsg		= ?, 			 ");
		updQry.append("		errorDesc		= ?, 			 ");
		updQry.append("		updatedBy		= ?, 			 ");
		updQry.append("		updatedDate		= " + currentdatetime + "		 ");
		updQry.append("	WHERE 								 ");
		updQry.append("		smsRemitTxnId	= ?				 ");
		updQry.append("		AND groupId		= ?				 ");
	
		
		params.add(errorCodeArr.length > 0 ? errorCodeArr[0] : errorCode);//errorCode
		paramTypes.add(0);
		params.add(errorCodeArr.length > 1 ? errorCodeArr[1] : errorCode);//errorMsg
		paramTypes.add(0);
		params.add(errorCodeArr.length > 2 ? errorCodeArr[2] : errorCode);//errorDesc
		paramTypes.add(0);
		params.add(loginId);//loginId
		paramTypes.add(0);	
		params.add(smsRemitTxnId);//txnId
		paramTypes.add(0);
		params.add(groupId);//groupId
		paramTypes.add(0);
		
		
		try 
		{			
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateSMSTransferRequestDtlsErrCode", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updQry         = null;
		}	

		return updateResult;
	}

	public int addSMSTransferRequestDtls(ArrayList transferReqDtls)
	{     
		StringBuffer insQry		        = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)transferReqDtls.get(1));
		
		insQry.append(" INSERT INTO SMSTransferRequestDtls (	");
		insQry.append(" smsRemitUsrId							");
		insQry.append(",groupId									");
		insQry.append(",userId									");
		insQry.append(",loginId									");
		insQry.append(",mobile									");
		insQry.append(",achAccId								");
		insQry.append(",sendAmount								");
		insQry.append(",currencyCode							");
		insQry.append(",recvNickName							");
		insQry.append(",status									");
		insQry.append(",rgtn									");
		insQry.append(",errorCode								");
		insQry.append(",errorMsg								");
		insQry.append(",errorDesc								");
		insQry.append(",createdBy								");
		insQry.append(",createdDate,channelId) VALUES (			");
		insQry.append("		? , ? , ? , ? , ? , ? ,				");
		insQry.append("		? , ? , ? , ? , ? , ? ,				");
		insQry.append("		? , ? , ? , " + currentdatetime + ",?)			");


		params.add((String)transferReqDtls.get(0)); //smsRemitUsrId
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(1)); //groupId
		paramTypes.add(0);	
		params.add((String)transferReqDtls.get(2)); //userId
		paramTypes.add(0);	
		params.add((String)transferReqDtls.get(2)); //userId
		paramTypes.add(0);	
		params.add((String)transferReqDtls.get(4)); //mobile
		paramTypes.add(0);	
		params.add((String)transferReqDtls.get(5)); //achAccId
		paramTypes.add(0);	
		params.add((String)transferReqDtls.get(6)); //sendAmount
		paramTypes.add(0);	
		params.add(((String)transferReqDtls.get(7)).toUpperCase()); //currencyCode
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(8)); //recvNickName
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(9)); //status
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(10)); //rgtn
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(11)); //errorCode
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(12)); //errorMsg
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(13)); //errorDesc
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(3)); //createdBy
		paramTypes.add(0);
		params.add((String)transferReqDtls.get(14)); //channelId
		paramTypes.add(0);

		try 
		{
			//Logger.log("addSMSTransferRequestDtls : "+insQry.toString(), "TransferRequestProcessor.java", "TransferRequestProcessor", null, Logger.INFO);
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)transferReqDtls.get(1))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)transferReqDtls.get(1), new String [] { "SMSREMITTXNID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)transferReqDtls.get(1))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)transferReqDtls.get(1), new String [] { "smsRemitTxnId" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)transferReqDtls.get(1));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in addSMSTransferRequestDtls java", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL,(String)transferReqDtls.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry 		= null;
			params 		= null;
			paramTypes 	= null;					
		}
		return insertResult;
	}
	
	public ArrayList getSMSTransferRequestDtls(ArrayList userDetails)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		String groupId = (String)userDetails.get(0);

		query.append(" SELECT										");
		query.append(" 	requestId,									");
		query.append(" 	'0' smsRemitUsrId,							");
		query.append(" 	'-' groupId,								");	
		query.append(" 	'0' userId,'-' loginId, '-' mobile,'-' loginId,'0' achAccId,'0' sendAmount,'' currencyCode,		");
		query.append(" 	SUBSTRING((SUBSTRING(requestData, charindex('\"smsMessage\":\"', requestData) +14 , LEN(requestData))), 0 , charindex('\"', (SUBSTRING(requestData, charindex('\"smsMessage\":\"', requestData) +14 , LEN(requestData))))) recvNickName,		");
		query.append(" 	status, null rgtn,							");
		query.append(" 	reasonCode ,reason,'-' errorDesc,'-' createdBy,				");
		query.append(" 	" + rgUtil.convertDateFormat("CONVERT(VARCHAR,createdDate,100)",groupId) + " createdDate,'-' updatedBy,	");
		query.append(" 	" + rgUtil.convertDateFormat("CONVERT(VARCHAR,updatedDate,100)",groupId) + ",							");
		query.append("	createdDate cDate							");//20	
		query.append(" FROM															");	
		query.append(" 	TransferRequestAuditTrail									");	
		query.append(" WHERE														");
		query.append(" 	status = 'F'												");
		query.append(" AND requestData LIKE '%\"requestType\":\"SMSTRANSFER\"%'			");
		query.append(" AND requestData LIKE '%\"channelId\":\""+ (((String)userDetails.get(5))==null?"SMS":(String)userDetails.get(5)) +"\"%'					");	
		query.append(" AND requestData LIKE '%\"clientId\":\"RG\"%'						");
		query.append(" AND requestData LIKE '%\"groupId\":\"RG\"%'						");
		query.append(" AND requestData LIKE ?											");
		query.append(" AND dataFormat ='JSON'											");
		query.append(" UNION															");	

		query.append(" SELECT						");
		query.append("		smsRemitTxnId, 			");//0
		query.append("		smsRemitUsrId, 			");//1
		query.append("		groupId, 				");//2
		query.append("		userId, 				");//3
		query.append("		loginId,	 			");//4
		query.append("		mobile,		 			");//5
		query.append("		loginId,	 			");//6
		query.append("		achAccId,	 			");//7
		query.append("		sendAmount,	 			");//8
		query.append("		currencyCode,	 		");//9
		query.append("		recvNickName,	 		");//10
		query.append("		status,	 				");//11
		query.append("		rgtn,	 				");//12
		query.append("		errorCode,	 			");//13
		query.append("		errorMsg,	 			");//14
		query.append("		errorDesc,	 			");//15
		query.append("		createdBy,				");//16
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,createdDate,100)",groupId) + ",");//17
		query.append("		updatedBy,				");//18
		query.append("		updatedDate,			");//19	
		query.append("		createdDate	cDate		");//20	
		query.append(" FROM							");
		query.append("		SMSTransferRequestDtls	");
		query.append(" WHERE						");
		query.append("		groupId = ?				");
		query.append(" AND	mobile = ?				");		
		
		params.add("%\"smsMobile\":\"" + (String)userDetails.get(1) + "\"%");
		paramTypes.add(0);
		params.add(((String)userDetails.get(0)).toUpperCase());
		paramTypes.add(0);
		params.add((String)userDetails.get(1));
		paramTypes.add(0);

		if((String)userDetails.get(2)!=null && !((String)userDetails.get(2)).equals(""))
		{
			query.append(" AND	status = ?				");
			params.add((String)userDetails.get(2));
			paramTypes.add(0);
		}
		
		if(!((String)userDetails.get(3)).equals("") && !((String)userDetails.get(4)).equals(""))
		{
			query.append(" AND createdDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " AND " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "");
			params.add((String)userDetails.get(3));
			paramTypes.add(0);
			params.add((String)userDetails.get(4));
			paramTypes.add(0);
		}
		
		if((String)userDetails.get(5)!=null && !((String)userDetails.get(5)).equals(""))
		{
			query.append(" AND	channelId = ?			");
			params.add((String)userDetails.get(5));
			paramTypes.add(0);
		}
		
		query.append(" ORDER BY	cDate desc		");

		try
		{
			//Logger.log("getSMSTransferRequestDtls"+query + " \n  params : " + params, "TransferRequestProcessor.java", "TransferRequestProcessor", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,((String)userDetails.get(0)).toUpperCase());
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSMSTransferRequestDtls", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)userDetails.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getSMSAccountDtlsByCountry(ArrayList userData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT							");
		query.append(" 		a.smsRemitUsrId,			");//0
		query.append(" 		a.mobile,					");//1
		query.append(" 		a.status,					");//2
		query.append(" 		a.achAccId,					");//3
		query.append(" 		a.createdBy,				");//4
		query.append(" 		b.accountHolder,			");//5
		query.append(" 		b.bankName,					");//6
		query.append(" 		'*****' + substring(routingNumber,LEN(routingNumber) -3 ,4) routingNumber,			");//7
		query.append(" 		LEFT(REPLICATE('*', LEN(substring(b.accountNo,0 ,LEN(b.accountNo)-3))), LEN(substring(b.accountNo,0 ,LEN(b.accountNo)-3)))+substring(b.accountNo,LEN(b.accountNo) -3 ,5) accountNo,	");//8
		query.append(" 		b.accountType,				");//9
		query.append(" 		a.sendCountryCode,			");//10
		query.append(" 		a.channelId					");//11
		query.append(" FROM								");
		query.append(" 		SMSTransferUsers a LEFT JOIN ACHAccount b ON a.groupId	= b.groupId AND a.userId = b.userId AND a.achAccId = b.achAccId		");
		query.append(" WHERE							");
		query.append("		a.groupId	= ?				");
		query.append(" AND	a.userId	= ?				");
		//query.append(" AND	a.loginId	= ?				");
		
		if(!((String)userData.get(3)).equals(""))
		{
			query.append(" AND	a.sendCountryCode	= ?		");
		}

		if(!((String)userData.get(4)).equals(""))
		{
			query.append(" AND	a.channelId	= ?				");
		}
		
		query.append(" ORDER BY							");
		query.append("		a.smsRemitUsrId desc		");

		params.add((String)userData.get(0));
		paramTypes.add(0);
		params.add((String)userData.get(1));
		paramTypes.add(0);
		//params.add((String)userData.get(2));
		//paramTypes.add(0);

		if(!((String)userData.get(3)).equals(""))
		{
			params.add((String)userData.get(3));
			paramTypes.add(0);
		}

		if(!((String)userData.get(4)).equals(""))
		{
			params.add((String)userData.get(4));
			paramTypes.add(0);
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)userData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSMSAccountDtlsByCountry", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)userData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		return result;
	}
	
	public int addTransferUser(ArrayList remitSMSData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)remitSMSData.get(0));
		
		try
		{
			insQry.append(" INSERT INTO	SMSTransferUsers (			");
			insQry.append("		groupId,							");//0
			insQry.append("		userId,								");//1
			insQry.append("		loginId,							");//2
			insQry.append("		mobile,								");//3
			insQry.append("		status,								");//4
			insQry.append("		achAccId,							");//5
			insQry.append("		createdBy,							");//6
			insQry.append("		createdDate,						");//7
			insQry.append("		sendCountryCode,					");//8
			insQry.append("		channelId	 ) VALUES (				");//9
			insQry.append("		 ?,?,?,?,?,?,?," + currentdatetime + ",?,?)		");	
			
			params.add((String)remitSMSData.get(0));
			paramTypes.add(0);
			params.add((String)remitSMSData.get(1)); 
			paramTypes.add(0);
			params.add((String)remitSMSData.get(1)); 
			paramTypes.add(0);
			params.add((String)remitSMSData.get(3));
			paramTypes.add(0);
			params.add((String)remitSMSData.get(4));
			paramTypes.add(0);
			params.add((String)remitSMSData.get(5));
			paramTypes.add(0);
			params.add((String)remitSMSData.get(6));
			paramTypes.add(0);
			params.add((String)remitSMSData.get(7));
			paramTypes.add(0);
			params.add((String)remitSMSData.get(8));
			paramTypes.add(0);
			
			try 
			{				
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)remitSMSData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)remitSMSData.get(0), new String [] { "SMSREMITUSRID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)remitSMSData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)remitSMSData.get(0), new String [] { "smsRemitUsrId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)remitSMSData.get(0));
				
				if (insertResult != -1)
				{
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)remitSMSData.get(0));
					eh.setUserId((String)remitSMSData.get(1));
					eh.setEventName(Constants.SMSREMITREG_MAIL);
					eh.raiseEvent();
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addTransferUser inner", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)remitSMSData.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addTransferUser outer", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)remitSMSData.get(0));
			insertResult = -1;
		}
		finally
		{
			insQry      = null;
			params      = null;
			paramTypes  = null;			
		}
		
		return insertResult;
	}
	
	public ArrayList getSMSAccountDtlsById(ArrayList userData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT							");
		query.append(" 		a.smsRemitUsrId,			");//0
		query.append(" 		a.mobile,					");//1
		query.append(" 		a.status,					");//2
		query.append(" 		a.achAccId,					");//3
		query.append(" 		a.createdBy,				");//4
		query.append(" 		b.accountHolder,			");//5
		query.append(" 		b.bankName,					");//6
		query.append(" 		'*****' + substring(routingNumber,LEN(routingNumber) -3 ,4) routingNumber,			");//7
		query.append(" 		LEFT(REPLICATE('*', LEN(substring(b.accountNo,0 ,LEN(b.accountNo)-3))), LEN(substring(b.accountNo,0 ,LEN(b.accountNo)-3)))+substring(b.accountNo,LEN(b.accountNo) -3 ,5) accountNo,	");//8
		query.append(" 		b.accountType,				");//9
		query.append(" 		a.sendCountryCode,			");//10
		query.append(" 		a.channelId					");//11
		query.append(" FROM								");
		query.append(" 		SMSTransferUsers a LEFT JOIN ACHAccount b ON a.groupId	= b.groupId AND	a.userId	= b.userId AND	a.achAccId	= b.achAccId ");
		query.append(" WHERE							");
		query.append("		a.groupId	= ?				");
		query.append(" AND	a.userId	= ?				");
		//query.append(" AND	a.loginId	= ?				");
		query.append(" AND	a.smsRemitUsrId	= ?			");

		params.add((String)userData.get(0));
		paramTypes.add(0);
		params.add((String)userData.get(1));
		paramTypes.add(0);
		//params.add((String)userData.get(2));
		//paramTypes.add(0);
		params.add((String)userData.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)userData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSMSAccountDtlsById", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)userData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		return result;
	}
	
	public ArrayList getSMSTransferUserList(String smsRemitUsrId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT							");
		query.append(" 		groupId,					");//0
		query.append(" 		userId,						");//1
		query.append(" 		loginId,					");//2
		query.append(" 		mobile,						");//3
		query.append(" 		status,						");//4
		query.append(" 		achAccId,					");//5
		query.append(" 		sms_id,						");//6
		query.append(" 		createdBy,					");//7
		query.append(" 		createdDate,				");//8
		query.append(" 		updatedBy,					");//9
		query.append(" 		updatedDate,				");//10
		query.append(" 		sendCountryCode,			");//11
		query.append(" 		channelId					");//12
		query.append(" FROM								");
		query.append(" 		SMSTransferUsers a			");
		query.append(" WHERE							");
		query.append("		smsRemitUsrId	= ?			");
		query.append(" AND	groupId 		= ?			");

		params.add(smsRemitUsrId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSMSTransferUserList", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		return result;
	}
	
	public int addSMSTransferRegisteredUser(ArrayList userMobData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer qry		        = new StringBuffer();
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList			= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList	= new ArrayList<ArrayList<Integer>>();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)userMobData.get(0));

		try
		{
			qry.append(" INSERT INTO SMSTransferRegisteredUsers(	");
			qry.append("		smsRemitUsrId,						");//0
			qry.append("		groupId,							");//1
			qry.append("		userId,								");//2
			qry.append("		loginId,							");//3
			qry.append("		mobile,								");//4
			qry.append("		status,								");//5
			qry.append("		achAccId,							");//6
			qry.append("		sms_id,								");//7
			qry.append("		createdBy,							");//8
			qry.append("		createdDate,						");//9
			qry.append("		sendCountryCode,					");//10
			qry.append("		channelId ) VALUES (				");//11
			qry.append("		?,?,?,?,?,?,?,?,?," + currentdatetime + ",?,?)	");	

			params.add((String)userMobData.get(8)); 
			paramTypes.add(0);
			params.add((String)userMobData.get(0));
			paramTypes.add(0);
			params.add((String)userMobData.get(1)); 
			paramTypes.add(0);
			params.add((String)userMobData.get(1)); 
			paramTypes.add(0);
			params.add((String)userMobData.get(3));
			paramTypes.add(0);
			params.add((String)userMobData.get(4));
			paramTypes.add(0);
			params.add((String)userMobData.get(5));
			paramTypes.add(0);
			params.add((String)userMobData.get(6));
			paramTypes.add(0);
			params.add((String)userMobData.get(7));
			paramTypes.add(0);
			params.add((String)userMobData.get(9));
			paramTypes.add(0);
			params.add((String)userMobData.get(10));
			paramTypes.add(0);

			quries.add(qry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			qry			= new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			qry.append(" UPDATE										");
			qry.append("		SMSTransferUsers					");
			qry.append(" SET										");
			qry.append("		status = ?,							");
			qry.append("		updatedBy = ?,						");
			qry.append("		updatedDate = " + currentdatetime + "				");
			qry.append(" WHERE										");
			qry.append("		smsRemitUsrId = ?					");
			qry.append(" AND	groupId = ?							");

			params.add((String)userMobData.get(4));
			paramTypes.add(0);
			params.add((String)userMobData.get(7));
			paramTypes.add(0);
			params.add((String)userMobData.get(8)); 
			paramTypes.add(0);
			params.add((String)userMobData.get(0)); 
			paramTypes.add(0);

			quries.add(qry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)userMobData.get(0));
				
				if (insertResult != -1)
				{
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)userMobData.get(0));
					eh.setUserId((String)userMobData.get(1));
					eh.setEventName(Constants.SMSREMITVERIF_MAIL);
					eh.raiseEvent();
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addSMSTransferRegisteredUser inner", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)userMobData.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addSMSTransferRegisteredUser outer", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)userMobData.get(0));
			insertResult = -1;
		}
		finally
		{
			qry      = null;
			params      = null;
			paramTypes  = null;
			quries		= null;
			paramsList		= null;
			paramTypesList	= null;
		}
		
		return insertResult;
	}
	
	public int modifySMSTransferRegisteredUser(ArrayList smsUsrData)
	{
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer updQry								= new StringBuffer();
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList			= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList	= new ArrayList<ArrayList<Integer>>();
		int updateResult								= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)smsUsrData.get(3));
		
		try
		{	
			updQry.append(" UPDATE	SMSTransferRegisteredUsers  ");
			updQry.append("	SET		status = ?,					");
			updQry.append("			updatedBy = ?,				");
			updQry.append("			updatedDate = " + currentdatetime + "		");
			updQry.append(" WHERE								");
			updQry.append("			smsRemitUsrId	= ?			");

			params.add((String)smsUsrData.get(0));
			paramTypes.add(0);
			params.add((String)smsUsrData.get(1));
			paramTypes.add(0);
			params.add((String)smsUsrData.get(2));
			paramTypes.add(0);

			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			updQry		= new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			updQry.append(" UPDATE	SMSTransferUsers			");
			updQry.append("	SET		status = ?,					");
			updQry.append("			updatedBy = ?,				");
			updQry.append("			updatedDate = " + currentdatetime + "		");
			updQry.append(" WHERE								");
			updQry.append("			smsRemitUsrId	= ?			");

			params.add((String)smsUsrData.get(0));
			paramTypes.add(0);
			params.add((String)smsUsrData.get(1));
			paramTypes.add(0);
			params.add((String)smsUsrData.get(2));
			paramTypes.add(0);

			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
		
			try
			{
				updateResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)smsUsrData.get(3));
				
				if(updateResult != -1 && ((String)smsUsrData.get(0)).equals("D"))
				{
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)smsUsrData.get(3));
					eh.setLoginId((String)smsUsrData.get(1));
					eh.setEventName(Constants.SMSREMITDEACTIVATE_MAIL);
					eh.raiseEvent();
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in modifySMSTransferRegisteredUser", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)smsUsrData.get(3));
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifySMSTransferRegisteredUser2", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)smsUsrData.get(3));
			updateResult = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			updQry 		= null;			
		}

		return updateResult;
	}
	
	public int modifySMSTransferUsers(ArrayList smsData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)smsData.get(3));

		try
		{
			updQry.append(" UPDATE	SMSTransferUsers			");
			updQry.append("	SET		status = ?,					");
			updQry.append("			updatedBy = ?,				");
			updQry.append("			updatedDate = " + currentdatetime + "		");
			updQry.append(" WHERE								");
			updQry.append("			smsRemitUsrId	= ?			");

			params.add((String)smsData.get(0));
			paramTypes.add(0);
			params.add((String)smsData.get(1));
			paramTypes.add(0);
			params.add((String)smsData.get(2));
			paramTypes.add(0);
			
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)smsData.get(3));
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling modifySMSTransferUsers()", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)smsData.get(3));
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifySMSTransferUsers()", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)smsData.get(3));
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
	
	public int updateTransferRequestAuditTrail(	ArrayList auditRequestResponseData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)auditRequestResponseData.get(5));

		try
		{
			updQry.append(" UPDATE	TransferRequestAuditTrail	");
			updQry.append("	SET		status = ?,					");
			updQry.append("			reasonCode = ?,				");
			updQry.append("			reason = ?,					");
			updQry.append("			responseData = ?,			");
			updQry.append("			updatedDate = " + currentdatetime + "		");
			updQry.append(" WHERE								");
			updQry.append("			requestId	= ?				");

			params.add((String)auditRequestResponseData.get(1));//status
			paramTypes.add(0);
			params.add((String)auditRequestResponseData.get(2));//reasonCode
			paramTypes.add(0);
			params.add((String)auditRequestResponseData.get(3));//reason
			paramTypes.add(0);
			params.add((String)auditRequestResponseData.get(4));//responseData
			paramTypes.add(0);
			params.add((String)auditRequestResponseData.get(0));//requestId
			paramTypes.add(0);
			
			
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)auditRequestResponseData.get(5));
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling updateTransferRequestAuditTrail()", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)auditRequestResponseData.get(5));
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransferRequestAuditTrail()", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)auditRequestResponseData.get(5));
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
	
	public ArrayList getNotifications(ArrayList notfList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT							");
		query.append(" 		notfId,						");//0
		query.append(" 		groupId,					");//1
		query.append(" 		shortMessage,				");//2
		query.append(" 		message,					");//3
		query.append(" 		notificationType,			");//4
		query.append(" 		subNotification,			");//5
		query.append(" 		isActive,					");//6
		query.append(" 		createdBy,					");//7
		query.append(" 		createdDate,				");//8
		query.append(" 		updatedBy,					");//9
		query.append(" 		updatedDate					");//10
		query.append(" FROM								");
		query.append(" 		Notifications 				");
		query.append(" WHERE							");
		query.append("		groupId	= ?					");
		query.append(" AND	notificationType	= ?		");
		
		if(!((String)notfList.get(2)).equals(""))
			query.append(" AND	subNotification		= ?		");
		
		query.append(" AND	isActive 			= ?			");

		query.append(" ORDER BY	displayOrder, 				");
		query.append(" 			createdDate					");
		
		params.add((String)notfList.get(0));
		paramTypes.add(0);
		params.add((String)notfList.get(1));
		paramTypes.add(0);
		
		if(!((String)notfList.get(2)).equals(""))
		{
			params.add((String)notfList.get(2));
			paramTypes.add(0);
		}
		
		params.add((String)notfList.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)notfList.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getNotifications", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)notfList.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		return result;
	}
	
	public ArrayList getNotificationsList(ArrayList arData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();		
		StringBuffer selectRecordQry	= new StringBuffer();
		ArrayList recordData			= new ArrayList();
		String groupId  = (String)arData.get(0);

		try
		{
			selectRecordQry.append(" SELECT								");
			selectRecordQry.append("		notfId ,					");
			selectRecordQry.append("		groupId ,					");
			selectRecordQry.append("		shortmessage ,				");
			selectRecordQry.append("		message ,					");			
			selectRecordQry.append("		notificationType , 			");			
			selectRecordQry.append("		subnotification	,			");			
			selectRecordQry.append("		isactive ,					");	
			selectRecordQry.append("		createdBy ,					");			
			selectRecordQry.append("		createdDate,				");			
			selectRecordQry.append("		updatedBy ,					");			
			selectRecordQry.append("		updatedDate,				");			
			selectRecordQry.append("		displayOrder				");			
			selectRecordQry.append(" FROM	Notifications	 			");
			selectRecordQry.append(" WHERE		 						");
			selectRecordQry.append("		groupId = ?			 		");
			selectRecordQry.append(" AND	isActive = ?		 		");	
			
			if(!((String)arData.get(2)).equals("") && !((String)arData.get(3)).equals(""))
			{
				selectRecordQry.append(" AND	createdDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
			}
			
			if(!((String)arData.get(4)).equals(""))
			{
				selectRecordQry.append(" AND notificationType = ?		");	
			}

			selectRecordQry.append(" ORDER BY displayOrder				");				
			
			params.add((String)arData.get(0));
			paramTypes.add(0);

			params.add((String)arData.get(1));
			paramTypes.add(0);		
			
			if(!((String)arData.get(2)).equals("") && !((String)arData.get(3)).equals(""))
			{
				params.add((String)arData.get(2));
				paramTypes.add(0);	

				params.add((String)arData.get(3));
				paramTypes.add(0);	
			}

			if(!((String)arData.get(4)).equals(""))
			{
				params.add((String)arData.get(4));
				paramTypes.add(0);
			}

			try 
			{
				recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,(String)arData.get(0));					
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getNotificationsList Method", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)arData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getNotificationsList Method", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)arData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectRecordQry  = null;
		}
		
		return recordData;
	}
	
	public int updateNotificationData(ArrayList lstNotificationList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updateQry		        = new StringBuffer();
		int insertResult		            = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)lstNotificationList.get(8));
		
		try
		{
			updateQry.append(" UPDATE Notifications SET				");
			updateQry.append("		shortMessage = ?,				");
			updateQry.append("		message = ?,					");
			updateQry.append("		notificationType = ?,			");
			updateQry.append("		subnotification = ?,			");
			updateQry.append("		isActive = ?,					");
			updateQry.append("		updatedBy = ?,					");
			updateQry.append("		displayOrder = ?,				");
			updateQry.append("		upDatedDate = " + currentdatetime + "			");
			updateQry.append(" WHERE notfId = ?						"); 
			updateQry.append(" AND   groupId = ?					");
			
			params.add((String)lstNotificationList.get(0));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(1));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(2));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(3));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(4));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(5));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(6));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(7));
			paramTypes.add(0);
		
			params.add((String)lstNotificationList.get(8));
			paramTypes.add(0);


			try 
			{				
				insertResult = repository.executeQuery(updateQry, params, paramTypes,(String)lstNotificationList.get(8));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateNotificationData", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)lstNotificationList.get(8));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateNotificationData", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)lstNotificationList.get(8));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updateQry     = null;
		}
		
		return insertResult;
	}
	
	public ArrayList getNotificationData(ArrayList arData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();		
		StringBuffer selectRecordQry	= new StringBuffer();
		ArrayList recordData			= new ArrayList();

		try
		{
			selectRecordQry.append(" SELECT								");
			selectRecordQry.append("		notfId ,					");//0
			selectRecordQry.append("		groupId ,					");
			selectRecordQry.append("		shortmessage ,				");
			selectRecordQry.append("		message ,					");			
			selectRecordQry.append("		notificationType , 			");			
			selectRecordQry.append("		subnotification	,			");			
			selectRecordQry.append("		isactive, 					");			
			selectRecordQry.append("		displayOrder 				");	//7		
			selectRecordQry.append(" FROM	Notifications	 			");
			selectRecordQry.append(" WHERE		 						");
			selectRecordQry.append("		notfId = ?			 		");
			selectRecordQry.append(" AND	groupId = ?			 		");
			
			params.add((String)arData.get(0));
			paramTypes.add(0);	
			
			params.add((String)arData.get(1));
			paramTypes.add(0);	
			
			try 
			{				
				recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,(String)arData.get(1));					
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getNotificationData Method", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)arData.get(1));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getNotificationData", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)arData.get(1));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectRecordQry     = null;
		}
		
		return recordData;
	}
	
	public int addNotificationData(ArrayList lstNotificationList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList isExistBlackListedData		= new ArrayList();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		            = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)lstNotificationList.get(0));

		try
		{
			insQry.append(" INSERT INTO NOTIFICATIONS (				");
			insQry.append("		groupId,							");
			insQry.append("		shortMessage,						");
			insQry.append("		message,							");
			insQry.append("		notificationType,					");
			insQry.append("		subNotification,					");
			insQry.append("		isActive,							");
			insQry.append("		createdBy,							");
			insQry.append("		createdDate,						");
			insQry.append("		updatedBy,							");
			insQry.append("		upDatedDate,						");
			insQry.append("		displayOrder) VALUES (				");
			insQry.append("		? , 								");
			insQry.append("		? , 								");
			insQry.append("		? , 								");
			insQry.append("		? , 								");
			insQry.append("		? , 								");
			insQry.append("		? , 								");
			insQry.append("		? , 								");
			insQry.append("		" + currentdatetime + ", 							");
			insQry.append("		? , 								");
			insQry.append("		" + currentdatetime + ",	 						");
			insQry.append("		? )			 						");

			params.add((String)lstNotificationList.get(0));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(1));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(2));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(3));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(4));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(5));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(6));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(7));
			paramTypes.add(0);

			params.add((String)lstNotificationList.get(8));
			paramTypes.add(0);

			try 
			{
				//Logger.log("addCountry : "+insQry.toString(), "addCountry.java", "addCountry", null, Logger.INFO);
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)lstNotificationList.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addNotificationData", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)lstNotificationList.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addNotificationData", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)lstNotificationList.get(0));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		return insertResult;
	}
	
	
	public ArrayList getAPIAuthData(ArrayList arData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();		
		StringBuffer selectRecordQry	= new StringBuffer();
		ArrayList recordData			= new ArrayList();

		try
		{
			selectRecordQry.append(" SELECT								");
			selectRecordQry.append("		auth ,	     				");
			selectRecordQry.append("		groupId ,					");
			selectRecordQry.append("		createdDate ,				");
			selectRecordQry.append("		isActive, 					");			
			selectRecordQry.append("		assignedto   				");						
			selectRecordQry.append(" FROM	APIAUTH	 					");
			selectRecordQry.append(" WHERE		 						");
			selectRecordQry.append("		isActive = 'Y'		 		");
			selectRecordQry.append(" AND	groupId = ?			 		");
			selectRecordQry.append(" AND	auth = ?			 		");
			
			params.add((String)arData.get(0));
			paramTypes.add(0);	
			params.add((String)arData.get(1));
			paramTypes.add(0);	

			try 
			{				
				recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,(String)arData.get(0));					
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getAPIAuthData Method", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)arData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAPIAuthData", "TransferRequestProcessor.java", "TransferRequestProcessor", t, Logger.CRITICAL, (String)arData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectRecordQry     = null;
		}
		
		return recordData;
	}
	
}
