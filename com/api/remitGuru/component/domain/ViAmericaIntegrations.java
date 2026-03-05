package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			ViAmericaIntegrations
*  Methods List:        


    public ArrayList getSenderDetails(String userId, String groupId)
    public int insertViaDetails(ArrayList viaData)
    public int updateViaDetails(ArrayList viaData)
    
*/

public class ViAmericaIntegrations
{	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public ViAmericaIntegrations(){

		repository = new SQLRepository();
	}
	
	public ArrayList getSenderDetails(String userId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		StringBuffer query				= new StringBuffer();
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		query.append(" SELECT									");
		query.append("		a.firstName,						"); //0
		query.append("		a.lastName,							"); //1
		query.append("		b.dob,								"); //2
		query.append("		a.address1,							"); //3
		query.append("		a.address2,							"); //4
		query.append("		a.city,								"); //5
		query.append("		'' cityId,							"); //6
		query.append("		'' stateId,							"); //7
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 
			query.append("		(SELECT ct.isoCountryCode FROM Country ct WHERE ct.countryCode = a.countryCode FETCH FIRST 1 row only),	"); //8
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) 
		    query.append(" (SELECT ct.isoCountryCode FROM Country ct  WHERE ct.countryCode = a.countryCode   LIMIT 1), ");//8
		else		
			query.append("		(SELECT TOP 1 ct.isoCountryCode FROM Country ct WHERE ct.countryCode = a.countryCode),	"); //8
		
		query.append("		b.loginId,							"); //9
		query.append("		'' password,						"); //10
		query.append("		a.mobile,							"); //11 

		query.append("		c.signupDone,						"); //12
		query.append("		c.isViaMobVerified,					"); //13

		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 			
			//query.append("		(SELECT t.id_token FROM txnViaDtls_info t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.expiryTokenDate > localtimestamp  ORDER BY t.updatedDate DESC FETCH FIRST 1 row only) isViaVIA_SIGNIN,								"); //14
			query.append("		(SELECT t.id_token FROM txnViaDtls_info t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.expiryTokenDate > TO_TIMESTAMP(TO_CHAR(LOCALTIMESTAMP AT TIME ZONE 'Asia/Kolkata', 'YYYY-MM-DD HH24:MI:SS'),'YYYY-MM-DD HH24:MI:SS') ORDER BY t.updatedDate DESC FETCH FIRST 1 row only) isViaVIA_SIGNIN,								"); //14
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) 
			    query.append(" (SELECT t.id_token FROM txnViaDtls_info t  WHERE t.groupId = a.groupId AND t.userId = a.userId  AND t.expiryTokenDate > (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Kolkata')  ORDER BY t.updatedDate DESC LIMIT 1) isViaVIA_SIGNIN, ");//14
		else
			query.append("		(SELECT TOP 1 t.id_token FROM txnViaDtls_info t WHERE t.groupId = a.groupId AND t.userId = a.userId AND CONVERT(DATETIME,t.expiryTokenDate) > CONVERT(DATETIME,"+ currentdatetime +") ORDER BY t.updatedDate DESC) isViaVIA_SIGNIN,						"); //14
		
		query.append("		'' , 								"); //15 currentSession
		
		
		query.append("		c.idSenderGlobal,					"); //16
			
		query.append("		a.middleName,						"); //17
			
		query.append("		'',									"); //18
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 
			query.append("		(SELECT t.mfaOptionId FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'VIA_SIGNIN' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.mfaOptionId IS NOT NULL ORDER BY t.updatedDate DESC FETCH FIRST 1 row only) mfaOptionId,	"); //19
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) 
			query.append("		(SELECT t.mfaOptionId FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'VIA_SIGNIN' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.mfaOptionId IS NOT NULL ORDER BY t.updatedDate DESC LIMIT 1) mfaOptionId,	"); //19
		else
			query.append("		(SELECT TOP 1 t.mfaOptionId FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'VIA_SIGNIN' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.mfaOptionId != '' AND t.mfaOptionId IS NOT NULL ORDER BY t.updatedDate DESC) mfaOptionId,	"); //19
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 
			query.append("		(SELECT t.mfaEventID FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'REQUEST_TOKEN_MFA_SIGNIN' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.mfaEventID IS NOT NULL ORDER BY t.updatedDate DESC FETCH FIRST 1 row only) mfaOptionId,	"); //20
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) 
			query.append("		(SELECT t.mfaEventID FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'REQUEST_TOKEN_MFA_SIGNIN' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.mfaEventID IS NOT NULL ORDER BY t.updatedDate DESC LIMIT 1) mfaOptionId,	"); //20
		else
			query.append("		(SELECT TOP 1 t.mfaEventID FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'REQUEST_TOKEN_MFA_SIGNIN' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.mfaEventID != '' AND t.mfaEventID IS NOT NULL ORDER BY t.updatedDate DESC) mfaOptionId,	"); //20
			
		query.append("		c.needKYC,		"); //21
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 
			query.append("		(SELECT t.mfaEventID FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'REQUEST_TOKEN_EMAIL_MFA' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.mfaEventID IS NOT NULL ORDER BY t.updatedDate DESC FETCH FIRST 1 row only) mfaOptionId_EMAIL,	"); //22
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) 
			query.append("		(SELECT t.mfaEventID FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'REQUEST_TOKEN_EMAIL_MFA' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.mfaEventID IS NOT NULL ORDER BY t.updatedDate DESC LIMIT 1) mfaOptionId_EMAIL,	"); //22
		else	
			query.append("		(SELECT TOP 1 t.mfaEventID FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'REQUEST_TOKEN_EMAIL_MFA' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.mfaEventID != '' AND t.mfaEventID IS NOT NULL ORDER BY t.updatedDate DESC) mfaOptionId_EMAIL,	"); //22
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 
			query.append("		(SELECT t.mfaEventID FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'REQUEST_TOKEN_PHONE_MFA' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.mfaEventID IS NOT NULL ORDER BY t.updatedDate DESC FETCH FIRST 1 row only) mfaOptionId_PHONE,	"); //23
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) 
			query.append("		(SELECT t.mfaEventID FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'REQUEST_TOKEN_PHONE_MFA' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.mfaEventID IS NOT NULL ORDER BY t.updatedDate DESC LIMIT 1) mfaOptionId_PHONE,	"); //23
		else	
			query.append("		(SELECT TOP 1 t.mfaEventID FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'REQUEST_TOKEN_PHONE_MFA' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.mfaEventID != '' AND t.mfaEventID IS NOT NULL ORDER BY t.updatedDate DESC) mfaOptionId_PHONE,	"); //23
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 
			query.append("		(SELECT t.viaResponse FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'VIA_JUMIO_INIT' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.expiryTokenDate > TO_TIMESTAMP(TO_CHAR(LOCALTIMESTAMP AT TIME ZONE 'Asia/Kolkata', 'YYYY-MM-DD HH24:MI:SS'),'YYYY-MM-DD HH24:MI:SS')  ORDER BY t.updatedDate DESC FETCH FIRST 1 row only) jumioActiveSession, "); //24
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) 
			query.append("		(SELECT t.viaResponse FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'VIA_JUMIO_INIT' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND t.expiryTokenDate > TO_TIMESTAMP(TO_CHAR(LOCALTIMESTAMP AT TIME ZONE 'Asia/Kolkata', 'YYYY-MM-DD HH24:MI:SS'),'YYYY-MM-DD HH24:MI:SS')  ORDER BY t.updatedDate DESC LIMIT 1) jumioActiveSession, "); //24
		else	
			query.append("		(SELECT TOP 1 t.viaResponse FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'VIA_JUMIO_INIT' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId AND CONVERT(DATETIME,t.expiryTokenDate) > CONVERT(DATETIME,"+ currentdatetime +") ORDER BY t.updatedDate DESC) jumioActiveSession,								"); //24
			
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 	
			query.append("		(SELECT t.stateOrigin FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'SENDER_UPDATE_2' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId ORDER BY t.updatedDate DESC FETCH FIRST 1 row only) stateOrigin "); //25
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) 	
			query.append("		(SELECT t.stateOrigin FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'SENDER_UPDATE_2' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId ORDER BY t.updatedDate DESC LIMIT 1) stateOrigin "); //25
		else	
			query.append("		(SELECT TOP 1 t.stateOrigin FROM txnViaDtls t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.requestType = 'SENDER_UPDATE_2' AND t.viaApiStatus = 'S' AND a.userId = t.userId AND a.groupId = t.groupId ORDER BY t.updatedDate DESC) stateOrigin								"); //25
		query.append("		,b.isMigCustomer					"); //26 
		query.append("		,c.customerStatus					"); //27 
		query.append("		,c.cookieHeader						"); //28
		query.append("		,c.X_Client_Headers					"); //29 
		
		query.append(" FROM										");
		query.append("		Sender a, UserMaster b, txnViaDtls_info c ");
		query.append(" WHERE									");
		query.append("		a.groupId		= ?					");
		query.append(" AND	a.userId		= ?					");
		query.append(" AND	a.userId		= b.userId			");
		query.append(" AND	a.groupId		= b.groupId			");
		query.append(" AND	a.userId		= c.userId			");
		query.append(" AND	a.groupId		= c.groupId			");
				 
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(userId.toUpperCase());
		paramTypes.add(0);

		try
		{			
			recordData = repository.getRepositoryItems(query, params, paramTypes,groupId.toUpperCase());		
				
			if(!(recordData != null && recordData.size() > 1))
			{	
				Logger.log("\n checkViaExist params : " + params + "\n result : " + recordData.size() , "ViAmericaIntegrations.java", "ViAmericaIntegrations", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkViaExist", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params          = null;
			paramTypes      = null;
		}	

		return recordData;
	}
	public ArrayList getReceiverDetails(String userId, String groupId, String nickName)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		StringBuffer query				= new StringBuffer();
		String currentdatetime			= SQLRepository.getCurrentDatetime(groupId);
		
		query.append(" SELECT DISTINCT							");
		query.append("		a.loginId,							"); //0	

		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) 			
			query.append("		(SELECT t.id_token FROM txnViaDtls_info t WHERE t.groupId = a.groupId AND t.userId = a.userId AND t.expiryTokenDate > TO_TIMESTAMP(TO_CHAR(LOCALTIMESTAMP AT TIME ZONE 'Asia/Kolkata', 'YYYY-MM-DD HH24:MI:SS'),'YYYY-MM-DD HH24:MI:SS') ORDER BY t.updatedDate DESC FETCH FIRST 1 row only) isViaVIA_SIGNIN,								"); //1
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		    query.append( " (SELECT t.id_token FROM txnViaDtls_info t  WHERE t.groupId = a.groupId AND t.userId = a.userId   AND t.expiryTokenDate > (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Kolkata')  ORDER BY t.updatedDate DESC LIMIT 1) isViaVIA_SIGNIN, ");
	    else
			query.append("		(SELECT TOP 1 t.id_token FROM txnViaDtls_info t WHERE t.groupId = a.groupId AND t.userId = a.userId AND CONVERT(DATETIME,t.expiryTokenDate) > CONVERT(DATETIME,"+ currentdatetime +") ORDER BY t.updatedDate DESC) isViaVIA_SIGNIN,			"); //1
		
		query.append("		d.idSenderGlobal,		"); //2		
		query.append("		b.viAmericaReceiverId,	"); //3						
		
		query.append("		c.isoCountryCode					"); //4
		query.append(" FROM										");
		query.append("		UserMaster a, Receiver b LEFT JOIN country c on b.countryCode=c.countryCode, txnViaDtls_info d	");
		query.append(" WHERE									");
		query.append("		b.nickName		= ?					");
		query.append(" AND	a.groupId		= ?					");
		query.append(" AND	a.userId		= ?					");
		query.append(" AND	a.userId		= b.userId			");
		query.append(" AND	a.groupId		= b.groupId			");
		query.append(" AND	a.userId		= d.userId			");
		query.append(" AND	a.groupId		= d.groupId			");
			
		params.add(nickName.toUpperCase());
		paramTypes.add(0);	 
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(userId.toUpperCase());
		paramTypes.add(0);

		try
		{			
			recordData = repository.getRepositoryItems(query, params, paramTypes,groupId.toUpperCase());		
				
			if(!(recordData != null && recordData.size() > 1))
			{	
				Logger.log("\n getReceiverDetails params : " + params + "\n result : " + recordData.size() , "ViAmericaIntegrations.java", "ViAmericaIntegrations", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params          = null;
			paramTypes      = null;
		}	

		return recordData;
	}

	public int insertViaDetails(ArrayList viaData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)viaData.get(0));
		
		try
		{			
			insQry.append(" INSERT INTO txnViaDtls (				");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			loginId,						");//2
			insQry.append("			requestType,					");//3
			insQry.append("			viaRequest,						");//4
			insQry.append("			createdBy,						");//5
			insQry.append("			createdUlId,					");//6
			insQry.append("			createdDate  )	VALUES	(		");//7		
			insQry.append("		      ?,?,							");
			insQry.append("		      ?,?,			    			");
			insQry.append("		      ?,?,?,		    			");
			insQry.append("		 " + currentdatetime +" )	");//createdDate 
						
			params.add((String)viaData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)viaData.get(1));
			paramTypes.add(0);
			params.add((String)viaData.get(2));
			paramTypes.add(0);
			params.add((String)viaData.get(3));
			paramTypes.add(0);
			params.add((String)viaData.get(4));
			paramTypes.add(0);
			params.add((String)viaData.get(1));
			paramTypes.add(0);
			params.add((String)viaData.get(5));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)viaData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)viaData.get(0), new String [] { "TXNVIAID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)viaData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)viaData.get(0), new String [] { "txnViaId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)viaData.get(0));
				
				if(insertResult != 1)
					Logger.log("\n insertViaDetails params : " + params + "\n insertResult : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations", null, Logger.INFO, (String)viaData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertViaDetails inner catch", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL,(String)viaData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertViaDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)viaData.get(0));
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return insertResult;
	}

	public int updateViaDetails(ArrayList viaData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)viaData.get(0));
		
		try
		{
			updQry.append(" UPDATE	txnViaDtls  SET		");
			updQry.append("		viaResponse		= ?,	");
			updQry.append("		viaApiStatus	= ?,	");
			updQry.append("		viaUuid			= ?,	");
			updQry.append("		viaSession 		= ?,	");		
			updQry.append("		updatedBy		= ?,	");
			updQry.append("		updatedUlId		= ?,	");
			updQry.append("		viaId_token		= ?,	");			
			updQry.append("		conversionRate	= ?,	");
			updQry.append("		fee				= ?,	");
			updQry.append("		minAmount		= ?,	");
			updQry.append("		maxAmount		= ?,	");			
			updQry.append("		access_token	= ?,	");
			
			if("SIGNUP-ORIGINATORS-2".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "SENDER_UPDATE_2".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "VIA_UPLOAD_ID".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "VIA_NOTES".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "CANCEL_TRANSACTION".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
				updQry.append("		viaApiResMessage= ?,");	
			else
				updQry.append("		refresh_token	= ?,");	
			
			updQry.append("		updatedDate = "+ currentdatetime +"	");
			
			if("VIA_SIGNIN".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)viaData.get(0))))
					updQry.append("	,expiryTokenDate = TO_TIMESTAMP(?, 'YYYY-MM-DD HH24:MI:SSxFF') 	"); 
				else	
					updQry.append("	,expiryTokenDate = ?	");
				
				updQry.append("	,idSenderGlobal	= ?		"); 
				updQry.append("	,cookieHeader	= ?		"); 
				updQry.append("	,mfaOptionId	= ?		"); 
				updQry.append("	,mfaEventID		= ?		"); 
				updQry.append("	,X_Client_Headers = ?	"); 
			}
			
			if("ADD_BENEFICIARY".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "SENDER_UPDATE_2".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "GET_RRS_RULE".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				updQry.append("	,recipientUuid = ?		"); 
				updQry.append("	,nickName		= ?		"); 
				updQry.append("	,idCountry		= ?		"); 
				updQry.append("	,stateOrigin	= ?		"); 
				updQry.append("	,receiverCountryCode	= ?		"); 
			}
						
			if("VIA_PAYOUTS".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				updQry.append("	,payer			= ?		"); 
			}
			
			if("TRANSACTION".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "VIA_NOTES".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "CANCEL_TRANSACTION".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "GET_TRANSACTION_STATUS_ACTIVITY_INDV".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				updQry.append("	,transactionUuid		= ?		"); 
				updQry.append("	,transactionId			= ?		");
				updQry.append("	,folio			= ?		");
				updQry.append("	,rgtn			= ?		");
			}
			
			if("SIGNUP-ORIGINATORS-2".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				updQry.append("	,cookieHeader		= ?		"); 
				updQry.append("	,X_Client_Headers	= ?		"); 
			}
			
			if("REQUEST_TOKEN_MFA_SIGNIN".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "REQUEST_TOKEN_PHONE_MFA".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "REQUEST_TOKEN_EMAIL_MFA".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "SIGNUP-ORIGINATORS-2".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "SEND_TOKEN_MFA".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
				updQry.append("	,mfaEventID		= ?		"); 						

			if("CALCULATE_COSTS".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "PRICE_QUOTE".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				updQry.append("	,payer			= ?		"); 
				updQry.append("	,achAccountId	= ?		"); 
				updQry.append("	,promoCode		= ?		");
			}

			if("CALCULATE_COSTS".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
				updQry.append("	,taxes			= ?		");
			
			if("VIA_JUMIO_INIT".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)viaData.get(0)))) {
				    updQry.append(" ,expiryTokenDate = localtimestamp + INTERVAL '? minute' ");  // Oracle
				} 
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)viaData.get(0)))) {
				    updQry.append(" ,expiryTokenDate = CURRENT_TIMESTAMP + INTERVAL '? minute' "); // PostgreSQL
				} 
				else {
				    updQry.append(" ,expiryTokenDate = DATEADD(MINUTE, ?, GETDATE()) "); // SQL Server
				}
			}
			
			updQry.append(" WHERE						");
			updQry.append("		groupId		= ?			");
			//updQry.append(" AND	userId		= ?			");
			//updQry.append(" AND	loginId		= ?			");
			updQry.append(" AND	txnViaId	= ?			");
			
			params.add((String)viaData.get(6));	//viaResponse
			paramTypes.add(0);
			params.add((String)viaData.get(7));	//viaApiStatus
			paramTypes.add(0);
			params.add((String)viaData.get(8));	//viaUuid
			paramTypes.add(0);
			params.add((String)viaData.get(9));	//viaSession
			paramTypes.add(0);
			params.add((String)viaData.get(1));	//updatedBy
			paramTypes.add(0);
			params.add((String)viaData.get(5));	//updatedUlId
			paramTypes.add(0);
			params.add((String)viaData.get(11));//viaId_token
			paramTypes.add(0);
			params.add((String)viaData.get(12));//conversionRate
			paramTypes.add(0);
			params.add((String)viaData.get(13));//fee
			paramTypes.add(0);
			params.add((String)viaData.get(14));//minAmount
			paramTypes.add(0);
			params.add((String)viaData.get(15));//maxAmount
			paramTypes.add(0);
			params.add((String)viaData.get(16));//access_token
			paramTypes.add(0);
			params.add((String)viaData.get(17));//refresh_token
			paramTypes.add(0);
			
			if("VIA_SIGNIN".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				params.add((String)viaData.get(19));	//expiryTokenDate
				paramTypes.add(0); 
				params.add((String)viaData.get(18));	//idSenderGlobal
				paramTypes.add(0); 
				params.add((String)viaData.get(20));	//cookieHeader
				paramTypes.add(0); 
				params.add((String)viaData.get(21));	//mfaOptionId
				paramTypes.add(0); 
				params.add((String)viaData.get(22));	//eventID
				paramTypes.add(0); 
				params.add((String)viaData.get(23));	//X_Client_Headers
				paramTypes.add(0); 
			}			
			
			if("ADD_BENEFICIARY".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "SENDER_UPDATE_2".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "GET_RRS_RULE".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				params.add((String)viaData.get(18));	//recipientUuid
				paramTypes.add(0); 
				params.add((String)viaData.get(19));	//nickName
				paramTypes.add(0); 
				params.add((String)viaData.get(20));	//idCountry
				paramTypes.add(0); 
				params.add((String)viaData.get(21));	//stateOrigin
				paramTypes.add(0);
				params.add((String)viaData.get(22));	//receiverCountryCode
				paramTypes.add(0);
			}
			
			if("VIA_PAYOUTS".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				params.add((String)viaData.get(18));	//payer
				paramTypes.add(0); 
			}
			
			if("TRANSACTION".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "VIA_NOTES".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "CANCEL_TRANSACTION".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "GET_TRANSACTION_STATUS_ACTIVITY_INDV".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				params.add((String)viaData.get(18));	//transaction_uuid
				paramTypes.add(0); 
				params.add((String)viaData.get(19));	//transactionId
				paramTypes.add(0); 
				params.add((String)viaData.get(20));	//folio
				paramTypes.add(0); 
				params.add((String)viaData.get(21));	//rgtn
				paramTypes.add(0); 
			}
			
			if("SIGNUP-ORIGINATORS-2".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				params.add((String)viaData.get(19));	//cookieHeader
				paramTypes.add(0);
				params.add((String)viaData.get(20));	//X_Client_Headers
				paramTypes.add(0);
			}
			
			if("REQUEST_TOKEN_MFA_SIGNIN".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "REQUEST_TOKEN_PHONE_MFA".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "REQUEST_TOKEN_EMAIL_MFA".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "SIGNUP-ORIGINATORS-2".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "SEND_TOKEN_MFA".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				params.add((String)viaData.get(18));	//eventID
				paramTypes.add(0);
			}

			if("CALCULATE_COSTS".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)) || "PRICE_QUOTE".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{				
				params.add((String)viaData.get(18));	//payer
				paramTypes.add(0); 
				params.add((String)viaData.get(19));	//achAccountId
				paramTypes.add(0); 
				
				if("CALCULATE_COSTS".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
				{
					params.add((String)viaData.get(21));	//promoCode
					paramTypes.add(0);
				}
				
				if("PRICE_QUOTE".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
				{
					params.add((String)viaData.get(20));	//promoCode
					paramTypes.add(0);
				}
			}
			
			if("CALCULATE_COSTS".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				params.add((String)viaData.get(20));	//taxes
				paramTypes.add(0); 
			}
			
			if("VIA_JUMIO_INIT".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				params.add((String)viaData.get(19));	//expiryTokenDate
				paramTypes.add(1); 
			}
			
			params.add((String)viaData.get(0));	//groupId
			paramTypes.add(0);
			/*params.add((String)viaData.get(1));	//userId
			paramTypes.add(0);
			params.add((String)viaData.get(2));	//loginid
			paramTypes.add(0);*/
			params.add((String)viaData.get(10));//txnViaId
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)viaData.get(0));
			
			if(updateResult != 1)
				Logger.log("\n updateViaDetails params : " + params + "\n updateResult : " + updateResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations", null, Logger.INFO, (String)viaData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateViaDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)viaData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return updateResult;
	}

	public HashMap<String, String> getApiPropDetails(String groupId, String apiname) {
		SQLRepository repository		= new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		HashMap<String,String> propMap	= new HashMap<String,String>();
		
		try
		{
			query.append(" SELECT                        			");
			query.append("		b.propName,			 				");//0
			query.append("		b.propVal,			 				");//1
			query.append("		b.isConnProperty,		         	");//2
			query.append("		b.isConstant	         			");//3
			query.append(" FROM							 			");
			query.append("		Integrations a, IntegrationPropDtls b	");
			query.append(" WHERE					     			");
			query.append("		a.groupId = ?	         			");
			query.append("	AND	a.apiName = ?	         			");
			query.append("	AND	a.intgId = b.intgId		         	");
			query.append("	AND	a.isActive = 'Y'	         		");
			query.append("	AND	b.isActive = 'Y'	         		");

			params.add(groupId);
			paramTypes.add(0);
			params.add(apiname.toUpperCase());
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getApiPropDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		RGUtil.decryptRowData(result ,1);
		
		if(null != result && result.size() > 0)
		{
			for(int i=0; i<result.size(); i++)
			{
				String temp[] = (String[]) result.get(i);
				String propName = "", propValue = "";
				propName 	= (temp[0] == null ? "" : temp[0]);
				propValue 	= (temp[1] == null ? "" : temp[1]);
				
				propMap.put(propName, propValue);
			}
		}
		
		return propMap;
	}
	
	public int updateViAmericaReceiverId(ArrayList updData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)updData.get(0));
		
		try
		{
				updQry.append(" UPDATE	Receiver  SET			");
				updQry.append("			viAmericaReceiverId		= ? ,		");//3
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ " ");
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	nickName			= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)updData.get(3)); //viAmericaReceiverId
				paramTypes.add(0);
				params.add((String)updData.get(1)); //updatedBy
				paramTypes.add(0);
				params.add((String)updData.get(0)); //groupId
				paramTypes.add(0);
				params.add((String)updData.get(1)); //userId
				paramTypes.add(0);
				params.add((String)updData.get(2)); //nickName
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)updData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateViAmericaReceiverId", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateViAmericaReceiverId", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}

		return updateResult;
	}
	
	public String getViaAmericaTransactionId(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		String result 					= "";
		StringBuffer selectRecordQry 	= new StringBuffer();	

		if("viaTransactionUuid".equalsIgnoreCase((String)txnData.get(3) == null ? "" : (String)txnData.get(3)))
			selectRecordQry = new StringBuffer("select viaTransactionUuid from transactions where sendGroupId =? and sendUserId = ? and rgtn = ?");
		else if("folio".equalsIgnoreCase((String)txnData.get(3) == null ? "" : (String)txnData.get(3)))
			selectRecordQry = new StringBuffer("select folio from txnViaDtls where groupId = ? and userId = ? and rgtn = ?");
		
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)txnData.get(0));		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = ((String [])recordData.get(0))[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getViaAmericaTransactionId", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL);
			recordData = null;
		}
		finally
		{
			params           = null;
			paramTypes       = null;
			recordData       = null;
			selectRecordQry  = null;
		}
		
		return result;
	}

	public int deleteViaDetails(ArrayList viaData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" DELETE FROM txnViaDtls	"); 
			updQry.append(" WHERE					");
			updQry.append("		requestType	= ?		");
			updQry.append(" AND	userId		= ?		");
			updQry.append(" AND	groupId		= ?		");
			
			if("VIA_SIGNIN".equalsIgnoreCase((String)viaData.get(3)))
				updQry.append(" AND	viaApiStatus = 'S'		");
				
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)viaData.get(3)); //requestType
			paramTypes.add(0);
			params.add((String)viaData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)viaData.get(0)); //groupId
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)viaData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in deleteViaDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)viaData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in deleteViaDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)viaData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}

		return updateResult;
	}

	public String getCookieDetails(String apiName, String userId, String groupId) 
	{
		SQLRepository repository		= new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String cookieHeader = "";
		
		try
		{			
			query.append(" SELECT 			");
			
			if("SQL".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("		TOP 1					");
			
			query.append("		cookieHeader		");//0
			query.append(" FROM						");
			query.append("		txnViaDtls			");
			query.append(" WHERE					");
			query.append("		groupId		= ?		");
			query.append(" AND	userId		= ?		");
			query.append(" AND	requestType = ?		");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append(" AND cookieHeader IS NOT NULL	");
			else
				query.append(" AND	cookieHeader != '' AND cookieHeader IS NOT NULL	");
			
			//query.append(" AND	requestType in ('VIA_SIGNIN','SIGNUP-ORIGINATORS-2')	");
			query.append(" ORDER BY updatedDate DESC	");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("	FETCH First 1 rows only		");
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("	LIMIT 1		");

			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(apiName);
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			if(null != result && result.size() > 0)
			{
				for(int i=0; i<result.size(); i++)
				{
					String temp[]	= (String[]) result.get(i);
					cookieHeader	= (temp[0] == null ? "" : temp[0]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCookieDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return cookieHeader;
	}
	
	public String getClientHeadersDetails(String apiName, String userId, String groupId) 
	{
		SQLRepository repository		= new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String cookieHeader = "";
		
		try
		{			
			query.append(" SELECT 				");
			
			if("SQL".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("		TOP 1					");
			
			query.append("		X_Client_Headers	");//0
			query.append(" FROM						");
			query.append("		txnViaDtls			");
			query.append(" WHERE					");
			query.append("		groupId		= ?		");
			query.append(" AND	userId		= ?		");
			query.append(" AND	requestType = ?		");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append(" AND X_Client_Headers IS NOT NULL	");
			else
				query.append(" AND	X_Client_Headers != '' AND X_Client_Headers IS NOT NULL	");
			
			if("C2R".equals(groupId))
				query.append(" AND	viaApiStatus = 'S'	");
			
			query.append(" ORDER BY updatedDate DESC	");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("	FETCH First 1 rows only		");
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("	LIMIT 1	");

			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(apiName);
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			if(null != result && result.size() > 0)
			{
				for(int i=0; i<result.size(); i++)
				{
					String temp[]	= (String[]) result.get(i);
					cookieHeader	= (temp[0] == null ? "" : temp[0]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCookieDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return cookieHeader;
	}	
	
	public int updateCookieDetails(ArrayList viaData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" UPDATE	txnViaDtls  SET		");
			updQry.append("		cookieHeader	= ?		");	
			
			if(!"".equalsIgnoreCase((String)viaData.get(4) == null ? "" : (String)viaData.get(4)))
				updQry.append("		,X_Client_Headers	= ?		");				
			
			updQry.append(" WHERE						");
			updQry.append("		groupId		= ?			");
			updQry.append(" AND	userId		= ?			");
			
			if("Signin".equalsIgnoreCase((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
				updQry.append(" AND	requestType IN ('VIA_SIGNIN')	");
			else
				updQry.append(" AND	requestType IN ('VIA_SIGNIN','SIGNUP-ORIGINATORS-2')	");

			params.add((String)viaData.get(2));	//cookieHeader
			paramTypes.add(0);	
			
			if(!"".equalsIgnoreCase((String)viaData.get(4) == null ? "" : (String)viaData.get(4)))
			{
				params.add((String)viaData.get(4));	//X_Client_Headers
				paramTypes.add(0);				
			}
			
			params.add((String)viaData.get(0));	//groupId
			paramTypes.add(0);
			params.add((String)viaData.get(1));	//userId
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)viaData.get(0));
			
			if(updateResult != 1)
				Logger.log("\n updateCookieDetails params : " + params + "\n updateResult : " + updateResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations", null, Logger.INFO, (String)viaData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateCookieDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)viaData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return updateResult;
	}

	public int insertViaPagosDetails(ArrayList viaData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)viaData.get(0));
		
		try
		{			
			insQry.append(" INSERT INTO txnViaPagosDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			createdBy,						");//4
			insQry.append("			createdUlId,					");//5
			insQry.append("			createdDate  )	VALUES	(		");//6		
			insQry.append("		      ?,?,							");
			insQry.append("		      ?,?,			    			");
			insQry.append("		      ?,?,			    			");
			insQry.append("		 " + currentdatetime +" )	");//createdDate 
						
			params.add((String)viaData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)viaData.get(1));	//userId
			paramTypes.add(0);
			params.add((String)viaData.get(2));	//requestType
			paramTypes.add(0);
			params.add((String)viaData.get(3));	//apiRequest
			paramTypes.add(0);
			params.add((String)viaData.get(1));	//createdBy
			paramTypes.add(0);
			params.add((String)viaData.get(4));	//createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)viaData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)viaData.get(0), new String [] { "TXNVIAPID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)viaData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)viaData.get(0), new String [] { "txnViaPid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)viaData.get(0));
				
				if(insertResult != 1)
					Logger.log("\n insertViaPagosDetails params : " + params + "\n insertResult : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations", null, Logger.INFO, (String)viaData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertViaPagosDetails inner catch", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL,(String)viaData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertViaPagosDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)viaData.get(0));
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		
		return insertResult;
	}

	public int updateViaPagosDetails(ArrayList viaData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)viaData.get(0));
		
		try
		{
			updQry.append(" UPDATE	txnViaPagosDtls  SET		");
			updQry.append("		apiResponse		= ?,	");
			updQry.append("		apiStatus		= ?,	");
			updQry.append("		apiResMessage	= ?,	");
			
			updQry.append("		updatedDate = "+ currentdatetime +"	");
			
			if("VIAPAGOS_LOGIN".equalsIgnoreCase((String)viaData.get(2) == null ? "" : (String)viaData.get(2)))
			{
				updQry.append("	,token 				= ?		");
				
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)viaData.get(0))))
					updQry.append("	,expiryTokenDate = TO_TIMESTAMP(?, 'YYYY-MM-DD HH24:MI:SSxFF') 	"); 
				else	
					updQry.append("	,expiryTokenDate = ?	");
			}
						
			if(!"".equals((String)viaData.get(11) == null ? "" : (String)viaData.get(11)))
				updQry.append("	,rgtn 				= ?		"); 
			
			if(!"".equals((String)viaData.get(12) == null ? "" : (String)viaData.get(12)))
				updQry.append("	,transactionNumber	= ?		"); 
			
			updQry.append(" WHERE						");
			updQry.append("		groupId		= ?			");
			updQry.append(" AND	txnViaPid	= ?			");
						
			params.add((String)viaData.get(5));	//apiResponse
			paramTypes.add(0);
			params.add((String)viaData.get(6));	//apiStatus
			paramTypes.add(0);
			params.add((String)viaData.get(7));	//apiResMessage
			paramTypes.add(0);
			
			if("VIAPAGOS_LOGIN".equalsIgnoreCase((String)viaData.get(2) == null ? "" : (String)viaData.get(2)))
			{
				params.add((String)viaData.get(8));	//token
				paramTypes.add(0); 
				params.add((String)viaData.get(9));	//expiryTokenDate
				paramTypes.add(0);
			}	
			
			if(!"".equals((String)viaData.get(11) == null ? "" : (String)viaData.get(11)))
			{
				params.add((String)viaData.get(11));	//rgtn
				paramTypes.add(0);
			}
			
			if(!"".equals((String)viaData.get(12) == null ? "" : (String)viaData.get(12)))
			{
				params.add((String)viaData.get(12));	//transactionNumber
				paramTypes.add(0);
			}
			
			params.add((String)viaData.get(0));	//groupId
			paramTypes.add(0);
			params.add((String)viaData.get(10));//txnViaPid
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)viaData.get(0));
			
			if(updateResult != 1)
				Logger.log("\n updateViaPagosDetails params : " + params + "\n updateResult : " + updateResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations", null, Logger.INFO, (String)viaData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateViaPagosDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)viaData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return updateResult;
	}

	public String getViapagosDetails(ArrayList viaData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		StringBuffer query				= new StringBuffer();
		String currentdatetime = SQLRepository.getCurrentDatetime((String)viaData.get(0));
		String activeToken = "";
		
		query.append("	SELECT							");
		
		if("SQL".equals(SQLRepository.getDatabaseType((String)viaData.get(0))))
		{
			query.append("		TOP 1					");
			query.append(" t.token FROM txnViaPagosDtls t WHERE t.groupId = ? AND t.requestType = 'VIAPAGOS_LOGIN' AND t.apiStatus = 'S' AND CONVERT(DATETIME,t.expiryTokenDate) > CONVERT(DATETIME,"+ currentdatetime +") ORDER BY t.updatedDate DESC							");
		}
		else if("ORACLE".equals(SQLRepository.getDatabaseType((String)viaData.get(0)))) {
		    query.append(" t.token FROM txnViaPagosDtls t WHERE t.groupId = ? AND t.requestType = 'VIAPAGOS_LOGIN' AND t.apiStatus = 'S' AND t.expiryTokenDate > LOCALTIMESTAMP ORDER BY t.updatedDate DESC ");
		    query.append(" FETCH FIRST 1 ROWS ONLY ");
		} 
		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)viaData.get(0)))) {
		    query.append(" t.token FROM txnViaPagosDtls t WHERE t.groupId = ? AND t.requestType = 'VIAPAGOS_LOGIN' AND t.apiStatus = 'S' AND t.expiryTokenDate > (CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Kolkata') ORDER BY t.updatedDate DESC ");
		    query.append(" LIMIT 1 ");
		}
				 
		params.add((String)viaData.get(0));
		paramTypes.add(0);

		try
		{			
			recordData = repository.getRepositoryItems(query, params, paramTypes,(String)viaData.get(0));		
				
			if(null != recordData && recordData.size() > 0)
			{	
				activeToken = (String)((String[])recordData.get(0))[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getViapagosDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)viaData.get(0));
		}
		finally
		{
			params          = null;
			paramTypes      = null;
		}	

		return activeToken;
	}

	public int updateViaDetailsInfo(ArrayList viaData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)viaData.get(0));
		
		try
		{
			updQry.append(" UPDATE	txnViaDtls_info  SET		");
			
			if(!"".equals((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
				updQry.append("		needID		= ?,	");
			
			if(!"".equals((String)viaData.get(4) == null ? "" : (String)viaData.get(4)))
				updQry.append("		needKYC		= ?,	");
			
			if(!"".equals((String)viaData.get(5) == null ? "" : (String)viaData.get(5)))
				updQry.append("		idSenderGlobal	= ?,	");
			
			if(!"".equals((String)viaData.get(6) == null ? "" : (String)viaData.get(6)))
				updQry.append("		mfaEventID		= ?,	");
			
			if(!"".equals((String)viaData.get(7) == null ? "" : (String)viaData.get(7)))
				updQry.append("		signupDone		= ?,	");
			
			if(!"".equals((String)viaData.get(8) == null ? "" : (String)viaData.get(8)))
				updQry.append("		id_token		= ?,	");
			
			if(!"".equals((String)viaData.get(9) == null ? "" : (String)viaData.get(9)))
				updQry.append("		access_token		= ?,	");
			
			if(!"".equals((String)viaData.get(10) == null ? "" : (String)viaData.get(10)))
				updQry.append("		refresh_token		= ?,	");
			
			if(!"".equals((String)viaData.get(11) == null ? "" : (String)viaData.get(11)))
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)viaData.get(0))))
					updQry.append("	expiryTokenDate = TO_TIMESTAMP(?, 'YYYY-MM-DD HH24:MI:SSxFF'), 	"); 
				else	
					updQry.append("	expiryTokenDate = ?,	");
			}
			
			if(!"".equals((String)viaData.get(12) == null ? "" : (String)viaData.get(12)))
				updQry.append("		mfaOptionId		= ?,		");
			
			if(!"".equals((String)viaData.get(13) == null ? "" : (String)viaData.get(13)))
				updQry.append("		customerStatus	= ?,		");
			
			if(!"".equals((String)viaData.get(14) == null ? "" : (String)viaData.get(14)))
				updQry.append("		isViaMobVerified	= ?,	");
			
			if( viaData.size() > 14 && !"".equals((String)viaData.get(15) == null ? "" : (String)viaData.get(15)))
				updQry.append("		cookieHeader	= ?,	");
			
			if(viaData.size() > 15 && !"".equals((String)viaData.get(16) == null ? "" : (String)viaData.get(16)))
				updQry.append("		X_Client_Headers	= ?,	");
			
			updQry.append("		updatedBy		= ?,	");
			updQry.append("		updatedUlId		= ?,	");			
			updQry.append("		updatedDate = "+ currentdatetime +"	");
			updQry.append(" WHERE						");
			updQry.append("		groupId		= ?			");
			updQry.append(" AND	userId		= ?			");
			
			if(!"".equals((String)viaData.get(3) == null ? "" : (String)viaData.get(3)))
			{
				params.add((String)viaData.get(3));	//needID
				paramTypes.add(0);
			}
			
			if(!"".equals((String)viaData.get(4) == null ? "" : (String)viaData.get(4)))
			{
				params.add((String)viaData.get(4));	//needKYC
				paramTypes.add(0);
			}
			
			if(!"".equals((String)viaData.get(5) == null ? "" : (String)viaData.get(5)))
			{
				params.add((String)viaData.get(5));	//idSenderGlobal
				paramTypes.add(0);
			}
			
			if(!"".equals((String)viaData.get(6) == null ? "" : (String)viaData.get(6)))
			{
				params.add((String)viaData.get(6));	//mfaEventID
				paramTypes.add(0);
			}
			
			if(!"".equals((String)viaData.get(7) == null ? "" : (String)viaData.get(7)))
			{
				params.add((String)viaData.get(7));	//signupDone
				paramTypes.add(0);
			}
			
			if(!"".equals((String)viaData.get(8) == null ? "" : (String)viaData.get(8)))
			{
				params.add((String)viaData.get(8));	//id_token
				paramTypes.add(0);
			}
			
			if(!"".equals((String)viaData.get(9) == null ? "" : (String)viaData.get(9)))
			{
				params.add((String)viaData.get(9));	//access_token
				paramTypes.add(0);
			}
			
			if(!"".equals((String)viaData.get(10) == null ? "" : (String)viaData.get(10)))
			{
				params.add((String)viaData.get(10));	//refresh_token
				paramTypes.add(0);
			}
			
			if(!"".equals((String)viaData.get(11) == null ? "" : (String)viaData.get(11)))
			{
				params.add((String)viaData.get(11));	//expiryTokenDate
				paramTypes.add(0);
			}
			
			if(!"".equals((String)viaData.get(12) == null ? "" : (String)viaData.get(12)))
			{
				params.add((String)viaData.get(12));	//mfaOptionId
				paramTypes.add(0);
			}
			
			if(!"".equals((String)viaData.get(13) == null ? "" : (String)viaData.get(13)))
			{
				params.add((String)viaData.get(13));	//customerStatus
				paramTypes.add(0);
			}
			
			if(!"".equals((String)viaData.get(14) == null ? "" : (String)viaData.get(14)))
			{
				params.add((String)viaData.get(14));	//isViaMobVerified
				paramTypes.add(0);
			}
			
			if(viaData.size() > 14 && !"".equals((String)viaData.get(15) == null ? "" : (String)viaData.get(15)))
			{
				params.add((String)viaData.get(15));	//cookieHeader
				paramTypes.add(0);
			}
			
			if(viaData.size() > 15 && !"".equals((String)viaData.get(16) == null ? "" : (String)viaData.get(16)))
			{
				params.add((String)viaData.get(16));	//X_Client_Headers
				paramTypes.add(0);
			}
			
			params.add((String)viaData.get(1));	//updatedBy
			paramTypes.add(0);
			params.add((String)viaData.get(2));	//updatedUlId
			paramTypes.add(0);
			
			params.add((String)viaData.get(0));	//groupId
			paramTypes.add(0);
			params.add((String)viaData.get(1));//userId
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)viaData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateViaDetailsInfo", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)viaData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return updateResult;
	}

	public int insertViaDetails_activity(ArrayList viaData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)viaData.get(0));
		
		try
		{			
			insQry.append(" INSERT INTO txnViaDtls_activity (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			request,						");//3
			insQry.append("			createdBy,						");//4
			insQry.append("			createdUlId,					");//5
			insQry.append("			createdDate  )	VALUES	(		");//6		
			insQry.append("		      ?,?,							");
			insQry.append("		      ?,?,			    			");
			insQry.append("		      ?,?,		    				");
			insQry.append("		 " + currentdatetime +" )	");//createdDate 
			
			params.add((String)viaData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)viaData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)viaData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)viaData.get(3)); //request
			paramTypes.add(0);
			params.add((String)viaData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)viaData.get(4)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)viaData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)viaData.get(0), new String [] { "TXNVIAID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)viaData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)viaData.get(0), new String [] { "txnViaId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)viaData.get(0));
				
				if(insertResult != 1)
					Logger.log("\n insertViaDetails params : " + params + "\n insertResult : " + insertResult, "ViAmericaIntegrations.java", "ViAmericaIntegrations", null, Logger.INFO, (String)viaData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertViaDetails inner catch", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL,(String)viaData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertViaDetails", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)viaData.get(0));
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return insertResult;
	}

	public int updateViaDetails_activity(ArrayList viaData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)viaData.get(0));
		
		try
		{
			updQry.append(" UPDATE	txnViaDtls_activity  SET		");
			updQry.append("		response		= ?,	");
			updQry.append("		status			= ?,	");	
			updQry.append("		updatedBy		= ?,	");
			updQry.append("		updatedUlId		= ?,	");
			updQry.append("		updatedDate = "+ currentdatetime +"	");
			
			updQry.append(" WHERE						");
			updQry.append("		groupId		= ?			");
			updQry.append(" AND	txnViaId	= ?			");
			
			params.add((String)viaData.get(5));	//response
			paramTypes.add(0);
			params.add((String)viaData.get(6));	//status
			paramTypes.add(0);
			params.add((String)viaData.get(1));	//updatedBy
			paramTypes.add(0);
			params.add((String)viaData.get(4));	//updatedUlId
			paramTypes.add(0);
						
			params.add((String)viaData.get(0));	//groupId
			paramTypes.add(0);
			params.add((String)viaData.get(7));//txnViaId
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)viaData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateViaDetails_activity", "ViAmericaIntegrations.java", "ViAmericaIntegrations", t, Logger.CRITICAL, (String)viaData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return updateResult;
	}
}
