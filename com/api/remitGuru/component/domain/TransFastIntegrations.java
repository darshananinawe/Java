package com.api.remitGuru.component.domain;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class TransFastIntegrations {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public TransFastIntegrations(){

		repository = new SQLRepository();
	}
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName)
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		HashMap<String,String> propMap = new HashMap<String,String>();
		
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
			params.add(apiName.toUpperCase());
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getApiPropDetails", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, groupId);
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
	
	public int insertTFExchangeRate(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TransFExRateReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			recvCountry,					");//2
			insQry.append("			recvCurrency,					");//3
			insQry.append("			recvAmount,						");//4
			insQry.append("			paymentModeId,					");//5
			insQry.append("			apiRequest,						");//6
			insQry.append("			status,							");//7
			insQry.append("			isActive,						");//8
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9		
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?)							");

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			params.add((String)exRateData.get(7));
			paramTypes.add(0);
			params.add((String)exRateData.get(8)); 
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(9));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "exRateId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTFExchangeRate inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTFExchangeRate", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateTFExchangeRate(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	 TransFExRateReqResDtls 	SET			");
			updQry.append("			apiResponse					= ? ,		");//3							
			updQry.append("			totalsentamount				= ? ,		");//4
			updQry.append("			servicefee					= ? ,		");//5
			updQry.append("			usdservicefee				= ? ,		");//6
			updQry.append("			handlingamount				= ? ,		");//7
			updQry.append("			feerate						= ? ,		");//8
			updQry.append("			formofpaymentid				= ? ,		");//9
			updQry.append("			cashamount					= ? ,		");//10
			updQry.append("			payout						= ? ,		");//11
			updQry.append("			creditamount				= ? ,		");//12
			updQry.append("			productid					= ? ,		");//13
			updQry.append("			sentamount					= ? ,		");//14
			updQry.append("			receiveamount				= ? ,		");//15
			updQry.append("			transactionrate				= ? ,		");//16
			updQry.append("			settlementrate				= ? ,		");//17
			updQry.append("			backendservicesfee			= ? ,		");//18
			updQry.append("			status						= ? ,		");//19
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//20
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	exRateId					= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			params.add((String)exRateData.get(7));
			paramTypes.add(0);
			params.add((String)exRateData.get(8));
			paramTypes.add(0);
			params.add((String)exRateData.get(9));
			paramTypes.add(0);
			params.add((String)exRateData.get(10));
			paramTypes.add(0);
			params.add((String)exRateData.get(11));
			paramTypes.add(0);
			params.add((String)exRateData.get(12));
			paramTypes.add(0);
			params.add((String)exRateData.get(13));
			paramTypes.add(0);
			params.add((String)exRateData.get(14));
			paramTypes.add(0);
			params.add((String)exRateData.get(15));
			paramTypes.add(0);
			params.add((String)exRateData.get(16));
			paramTypes.add(0);
			params.add((String)exRateData.get(17));
			paramTypes.add(0);
			params.add((String)exRateData.get(18));
			paramTypes.add(0);
			params.add((String)exRateData.get(19));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(20));
			paramTypes.add(0);
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateexRateData", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateexRateData", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public String getAuthDetails(String groupId, String apiName)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		HashMap<String,String> propMap = new HashMap<String,String>();
		
		String userName = "", authToken = "", password = "", systemId="", branchId="", modulusString="", publicExponentString="";
		try
		{
			propMap = getApiPropDetails(groupId,apiName);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in TransFast_ExchangeRate getApiPropDetails()  ", "API_TransFastIntegrations.java","TransFastIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("Inside propMap not null : " + propMap , "API_TransFastIntegrations.java","TransFastIntegrations", null, Logger.DEBUG,groupId);
		
		if(null != propMap && propMap.size() > 0)
		{
			userName 		  = propMap.get("userName") == null ? "" : propMap.get("userName");
			password 		  = propMap.get("password") == null ? "" : propMap.get("password");
			systemId 		  = propMap.get("systemId") == null ? "" : propMap.get("systemId");				
			branchId 		  = propMap.get("branchId") == null ? "" : propMap.get("branchId");
			modulusString 	  = propMap.get("modulusString") == null ? "" : propMap.get("modulusString");
			publicExponentString = propMap.get("publicExponentString") == null ? "" : propMap.get("publicExponentString");
		}
		else
		{
			Logger.log("TransFast_ExchangeRate  Api  properties not found  for userId  :", "API_TransFastIntegrations.java","TransFastIntegrations", null, Logger.DEBUG, groupId);
		}
		
		byte[] plainBytes;
		
		try 
		{
			userName = RGUtil.rsaEncryption(modulusString, publicExponentString,userName);
			password = RGUtil.rsaEncryption(modulusString, publicExponentString,password);
			branchId = RGUtil.rsaEncryption(modulusString, publicExponentString,branchId);
				 
			authToken="<Authentication><Id>"+systemId+"</Id><UserName>"+userName+"</UserName><Password>"+password+"</Password><BranchId>"+branchId+"</BranchId></Authentication>";
			
			plainBytes = authToken.getBytes("UTF-8");
			
			authToken = org.apache.commons.codec.binary.Base64.encodeBase64String(plainBytes);
		} 
		catch (UnsupportedEncodingException t) 
		{
			Logger.log("TransFast_ExchangeRate  Api  properties not found  for userId  :", "API_TransFastIntegrations.java","TransFastIntegrations", t, Logger.CRITICAL, groupId);
		}
		
		return authToken;
	}
	
	public int insertTFSenderData(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TransFSenderReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			senderName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			insQry.append("			isActive,						");//5
			insQry.append("			createdBy,						");//1
			insQry.append("			reqType,						");//6
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//7	
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,							");//6	
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?)							");//7

			
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			params.add((String)exRateData.get(7));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "TRSID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "trsId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTFSenderData inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTFSenderData", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateTFSenderData(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{
			updQry.append(" UPDATE	 TransFSenderReqResDtls 	SET			");
			updQry.append("			apiResponse					= ? ,		");//3							
			updQry.append("			senderId					= ? ,		");//4
			updQry.append("			status						= ? ,		");//5
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//6
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	trsId						= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTFSenderData", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTFSenderData", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertTFReleaseTransaction(ArrayList relTxnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)relTxnData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TransFTxnRelReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,							");//1
			insQry.append("			tfPin,							");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			insQry.append("			isActive,						");//5
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//6		
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?	)							");
		
			
			params.add((String)relTxnData.get(0));
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(2));
			paramTypes.add(0);
			params.add((String)relTxnData.get(3));
			paramTypes.add(0);
			params.add((String)relTxnData.get(4));
			paramTypes.add(0);
			params.add((String)relTxnData.get(5));
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(6));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "RLID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "rlId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)relTxnData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTFReleaseTransaction inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)relTxnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTFReleaseTransaction", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)relTxnData.get(0));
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
	
	public int updateTFReleaseTransaction(ArrayList relTxnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)relTxnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TransFTxnRelReqResDtls 	SET			    ");
			updQry.append("			apiResponse					= ? ,		");//2							
			updQry.append("			status						= ? ,		");//3
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rlId    					= ? 	    ");//4

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)relTxnData.get(2));
			paramTypes.add(0);
			params.add((String)relTxnData.get(3));
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(5));
			paramTypes.add(0);
			params.add((String)relTxnData.get(0));
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(4));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)relTxnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTFReleaseTransaction", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)relTxnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTFReleaseTransaction", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)relTxnData.get(0));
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
	
	public int insertTrasnfastGetRate(ArrayList tfgData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)tfgData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TransFGetRateReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			sendCountryCode,				");//1
			insQry.append("			sendCurrencyCode,				");//2
			insQry.append("			recvCountryCode,				");//3
			insQry.append("			recvCurrencyCode,				");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			status,							");//6
			insQry.append("			isActive,						");//7
			insQry.append("			createdBy,						");//8
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9		
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?	)							");
		
			
			params.add((String)tfgData.get(0));
			paramTypes.add(0);
			params.add((String)tfgData.get(1));
			paramTypes.add(0);
			params.add((String)tfgData.get(2));
			paramTypes.add(0);
			params.add((String)tfgData.get(3));
			paramTypes.add(0);
			params.add((String)tfgData.get(4));
			paramTypes.add(0);
			params.add((String)tfgData.get(5));
			paramTypes.add(0);
			params.add((String)tfgData.get(6));
			paramTypes.add(0);
			params.add((String)tfgData.get(7));
			paramTypes.add(0);
			params.add((String)tfgData.get(8));
			paramTypes.add(0);
			params.add((String)tfgData.get(9));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)tfgData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)tfgData.get(0), new String [] { "TFRID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)tfgData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)tfgData.get(0), new String [] { "tfrId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)tfgData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTrasnfastGetRate inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)tfgData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTrasnfastGetRate", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)tfgData.get(0));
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
	
	public int updateTrasnfastGetRate(ArrayList tfgData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)tfgData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TransFGetRateReqResDtls 	SET			    ");
			updQry.append("			apiResponse					= ? ,		");//2							
			updQry.append("			status						= ? ,		");//3
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	tfrId    					= ? 	    ");//4

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)tfgData.get(3));
			paramTypes.add(0);
			params.add((String)tfgData.get(4));
			paramTypes.add(0);
			params.add((String)tfgData.get(1));
			paramTypes.add(0);
			params.add((String)tfgData.get(5));
			paramTypes.add(0);
			params.add((String)tfgData.get(0));
			paramTypes.add(0);
			params.add((String)tfgData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)tfgData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTrasnfastGetRate", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)tfgData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTrasnfastGetRate", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)tfgData.get(0));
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
	
	public int insertTFInvoiceTxn(ArrayList txnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TransFInvReqResDtls (    	");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,							");//1
			insQry.append("			senderId,						");//2
			insQry.append("			recvName,						");//3
			insQry.append("			recvCurrencyIsoCode,			");//4
			insQry.append("			sourceCurrencyIsoCode,			");//5
			insQry.append("			receiveAmount,					");//6
			insQry.append("			reqType,						");//7
			insQry.append("			apiRequest,						");//8
			insQry.append("			status,							");//9
			insQry.append("			txnrefNo,						");//10
			insQry.append("			isActive,						");//11
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//12
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//11
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?	)							");//12
		
			
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			params.add((String)txnData.get(9));
			paramTypes.add(0);
			params.add((String)txnData.get(10));
			paramTypes.add(0);
			params.add((String)txnData.get(11));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(12));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "INVID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "invId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTFInvoiceTxn inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)txnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTFInvoiceTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateTFInvoiceTxn(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TransFInvReqResDtls 	SET			    ");
			updQry.append("			apiResponse					= ? ,		");//3						
			updQry.append("			statusName					= ? ,		");//4							
			updQry.append("			statusId					= ? ,		");//5							
			updQry.append("			TfPin						= ? ,		");//6							
			updQry.append("			status						= ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	invId    					= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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

	public int insertTransfastTransactionDetails(ArrayList txnData) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		ArrayList rgtnExists= new ArrayList();
		
		try
		{
			rgtnExists  = checkRgtnExists((String)txnData.get(0),(String)txnData.get(1),(String)txnData.get(3));
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: rgtnExists " , "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)txnData.get(2));
		}
		
		if (null !=rgtnExists && rgtnExists.size()>0)
		{
			try
			{
				updQry.append(" UPDATE	TransfastTransactionDetails SET		");
				updQry.append("			tfPin = ?							");//5
				updQry.append("			transfastStatus= ?,					");//6
				updQry.append("			transfastStatusDesc= ?,				");//7
				updQry.append("			transactionDate= ?,					");//8
				updQry.append("			updatedBy					= ? ,		");//1
				updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
				updQry.append("			updatedUlId					= ? 		");//10
				updQry.append(" WHERE	groupId						= ? 		");//0
				updQry.append("     AND userId						= ? 		");//1
				updQry.append(" 	AND	rgtn    					= ? 	    ");//3
		
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
					
				params.add((String)txnData.get(5));
				paramTypes.add(0);
				params.add((String)txnData.get(6));
				paramTypes.add(0);	
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(10));
				paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(3));
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateQuote", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
					insertResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateQuote", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				insertResult = -1;
			}
			finally
			{
				updQry     = null;
				params     = null;
				paramTypes = null;
			}	
				
		}
		else
		{
			try
			{		
				insQry.append(" INSERT INTO TransfastTransactionDetails (    	");
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,							");//1
				insQry.append("			senderId,						");//2
				insQry.append("			rgtn,							");//3
				insQry.append("			txnRefNo,						");//4
				insQry.append("			tfPin,							");//5
				insQry.append("			transfastStatus,				");//6
				insQry.append("			transfastStatusDesc,			");//7
				insQry.append("			transactionDate,				");//8
				insQry.append("			isActive,						");//9
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId  )	VALUES	(		");//10
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,			    			");//1
				insQry.append("		      ?,			    			");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
				insQry.append("		      ?,							");//5
				insQry.append("		      ?,							");//6
				insQry.append("		      ?,							");//7
				insQry.append("		      ?,							");//8
				insQry.append("		      ?,							");//9
				insQry.append("		      ?,							");//1
				insQry.append("		 " + currentdatetime +" ,	");
				insQry.append("		      ?	)							");//10
			
				
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(2));
				paramTypes.add(0);
				params.add((String)txnData.get(3));
				paramTypes.add(0);
				params.add((String)txnData.get(4));
				paramTypes.add(0);
				params.add((String)txnData.get(5));
				paramTypes.add(0);
				params.add((String)txnData.get(6));
				paramTypes.add(0);
				params.add((String)txnData.get(7));
				paramTypes.add(0);
				params.add((String)txnData.get(8));
				paramTypes.add(0);
				params.add((String)txnData.get(9));
				paramTypes.add(0);
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(10));
				paramTypes.add(0);
				
				try 
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "TTDID" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "tfPin" });//ttdId
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertTFInvoiceTxn inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)txnData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertTFInvoiceTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				insertResult = -1;
			}
			finally
			{	
				insQry	   = null;
				params     = null;
				paramTypes = null;
			}
		}
		return insertResult;
	}
	
	public int updateTransfastTransactionDetails(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TransfastTransactionDetails SET			");
			updQry.append("			isreleased					= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2
			updQry.append(" 	AND	tfPin    					= ? 	    ");//3

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransfastTransactionDetails", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastTransactionDetails", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList getTransfastTransactionDetails(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT						");
		query.append("		a.txnRefNo,				");
		query.append("		b.statusCode,			");
		query.append("		c.description,			");
		query.append("		b.updatedDate,			");
		query.append("		a.rgtn,					");
		query.append("		a.payModeType1,			");
		query.append("		d.tfPin,				");
		query.append("		d.isreleased,			");
		query.append("		d.statusCode,			");
		query.append("		a.sendUserId,			");
		query.append("		d.benefitResponseCode,	");
		query.append("		d.i2cResponseCode		");
		query.append(" FROM							");
		query.append("		Transactions a,			");
		query.append("		TransactionStatusDetails b,			");
		query.append("		TransfastTransactionDetails d,		");
		query.append("		status c							");
		query.append(" WHERE									");
		query.append("			a.rgtn = b.rgtn					");
		query.append("		AND	a.rgtn = d.rgtn					");
		query.append("		AND	b.rgtn = d.rgtn					");
		query.append("		AND b.statusCode = c.statusCode 	");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND a.rgtn = ?						");
		
		params.add((String)txnData.get(0));
		paramTypes.add(0);
	
		params.add((String)txnData.get(1));
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTransactionDetails", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getTransfastIdTypesList(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT						");
		query.append("		a.groupId,				");
		query.append("		a.countryCode,			");
		query.append("		a.transferType,			");
		query.append("		a.custType,				");
		query.append("		a.id,					");
		query.append("		a.name,					");
		query.append("		a.displayName,			");
		query.append("		a.isActive				");
		query.append(" FROM							");
		query.append("		TransfastIdTypes a		");
		query.append(" WHERE									");
		query.append("		 	a.groupId = ?					");
		query.append("		AND a.countryCode = ?				");
		query.append("		AND a.transferType = ?				");
		query.append("		AND a.custType = ?					");
		query.append("		AND a.isactive = 'Y'				");
		
		params.add((String)txnData.get(0));
		paramTypes.add(0);
	
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		
		params.add((String)txnData.get(3));
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastIdTypesList", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateTransfastStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TransfastTransactionDetails SET			");
			updQry.append("			statusCode					= ? ,		");//4
			updQry.append("			substatusCode				= ? ,		");//5
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//6
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2
			
			if(!"".equals((String)txnData.get(3)))
			{
				updQry.append(" 	AND	tfPin    					= ? 	    ");//3
			}

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			if(!"".equals((String)txnData.get(3)))
			{
				params.add((String)txnData.get(3));
				paramTypes.add(0);
			}
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransfastStatusCode", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastStatusCode", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	
	public int updateTransfasti2cDataAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TransfastTransactionDetails SET			");
			updQry.append("			i2cResponseCode				= ? ,		");//4
			updQry.append("			i2cResponseDesc				= ? ,		");//5
			updQry.append("			i2cTransId					= ? ,		");//6
			updQry.append("			i2cCustomerId				= ? ,		");//7
			updQry.append("			statusCode					= ? ,		");//8
			updQry.append("			substatusCode				= ? ,		");//9
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//10
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2
			
			if(!"".equals((String)txnData.get(3)))
			{
				updQry.append(" 	AND	tfPin    					= ? 	    ");//3
			}

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			params.add((String)txnData.get(9));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(10));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			if(!"".equals((String)txnData.get(3)))
			{
				params.add((String)txnData.get(3));
				paramTypes.add(0);
			}
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransfasti2cDataAndStatusCode", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfasti2cDataAndStatusCode", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateTransfastIftDetails(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TransfastTransactionDetails SET			");
			updQry.append("			i2cResponseCode				= ? ,		");//4
			updQry.append("			i2cResponseDesc				= ? ,		");//5
			updQry.append("			i2cTransId					= ? ,		");//6
			updQry.append("			paymentStatus				= ? ,		");//7
			updQry.append("			statusCode					= ? ,		");//8
			updQry.append("			substatusCode				= ? ,		");//9
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//10
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2
			
			if(!"".equals((String)txnData.get(3)))
			{
				updQry.append(" 	AND	tfPin    					= ? 	    ");//3
			}

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			params.add((String)txnData.get(9));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(10));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			if(!"".equals((String)txnData.get(3)))
			{
				params.add((String)txnData.get(3));
				paramTypes.add(0);
			}
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransfasti2cDataAndStatusCode", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfasti2cDataAndStatusCode", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	
	public int updateTransfastbenefitDataAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TransfastTransactionDetails SET			");
			updQry.append("			benefitPaymentId			= ? ,		");//3
			updQry.append("			benefitResponseCode			= ? ,		");//4
			updQry.append("			benefitResultStatus			= ? ,		");//5
			updQry.append("			callbackResponse			= ? ,		");//6
			updQry.append("			statusCode					= ? ,		");//7
			updQry.append("			substatusCode				= ? ,		");//8
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//9
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(9));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransfastbenefitDataAndStatusCode", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastbenefitDataAndStatusCode", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	
	public int insertTFCancelTransaction(ArrayList relTxnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)relTxnData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TransFTxnRelReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,							");//1
			insQry.append("			tfPin,							");//2
			insQry.append("			reasonId,						");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			status,							");//5
			insQry.append("			isActive,						");//6
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//7		
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?	)							");
		
			
			params.add((String)relTxnData.get(0));
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(2));
			paramTypes.add(0);
			params.add((String)relTxnData.get(3));
			paramTypes.add(0);
			params.add((String)relTxnData.get(4));
			paramTypes.add(0);
			params.add((String)relTxnData.get(5));
			paramTypes.add(0);
			params.add((String)relTxnData.get(6));
			paramTypes.add(0);			
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(7));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "RLID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "rlId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)relTxnData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTFCancelTransaction inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)relTxnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTFCancelTransaction", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)relTxnData.get(0));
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
	
	public int updateTransfastCancelTxn(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TransfastTransactionDetails SET			");
			updQry.append("			iscancelled					= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2
			updQry.append(" 	AND	tfPin    					= ? 	    ");//3

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransfastCancelTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastCancelTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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

	public int insertRateFetchIntegration(ArrayList relTxnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)relTxnData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO RateFetchReqResDtls (       ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,							");//1
			insQry.append("			date,							");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			insQry.append("			isActive,						");//5
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//6	
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?	)							");
		
			
			params.add((String)relTxnData.get(0));
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(2));
			paramTypes.add(0);
			params.add((String)relTxnData.get(3));
			paramTypes.add(0);
			params.add((String)relTxnData.get(4));
			paramTypes.add(0);
			params.add((String)relTxnData.get(5));
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);			
			params.add((String)relTxnData.get(6));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "RFID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "rfId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)relTxnData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertRateFetchIntegration inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)relTxnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertRateFetchIntegration", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)relTxnData.get(0));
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
	
	public int updateRateFetchIntegration(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	RateFetchReqResDtls SET				");
			updQry.append("			forex					= ? ,		");//2
			updQry.append("			buy						= ? ,		");//3
			updQry.append("			sell					= ? ,		");//4
			updQry.append("			apiResponse				= ? ,		");//5
			updQry.append("			status					= ? ,		");//6			
			updQry.append("			updatedBy				= ? ,		");//1
			updQry.append("			updatedDate				= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId				= ? 		");//7
			updQry.append(" WHERE	groupId					= ? 		");//0
			updQry.append("     AND rfId					= ? 		");//1

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateRateFetchIntegration", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateRateFetchIntegration", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList getRateFetchDetails(String groupId,String date)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		query.append(" SELECT						");
		query.append("		 apiresponse			");//0	
		query.append(" FROM	 						");
		query.append("		RateFetchReqResDtls 	");
		query.append(" WHERE					    ");
		query.append("		groupId		= ? 		");
		if("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("	AND	(apiresponse	!= '' and LEN(apiresponse) >5) ");
		} else {
			query.append("	AND	(TRIM (nationality) IS NOT NULL and LEN(apiresponse) >5) ");
		}
		
		params.add(groupId);
		paramTypes.add(0);
		
		if(date != null && !date.equals(""))
		{
			query.append("	AND	date = ?			");	
			
			params.add(date);
			paramTypes.add(0);

		}
		
		query.append("	order by createdDate desc			");	
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRateFetchIntegration", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		
		return result;
	}
	
	public int insertPremonioRate(ArrayList relTxnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)relTxnData.get(0));
		
		try
		{	
			
			int result = checkPremonioRate(relTxnData);
	
			if (result != -9)
			{
				insQry.append(" INSERT INTO PREMONIOEXCHANGERATE (      ");
				insQry.append("			groupId,					    ");//0
				insQry.append("			sendCountry,					");//1
				insQry.append("			sendCurrency,					");//2
				insQry.append("			recvCountry,					");//3
				insQry.append("			recvCurrency,					");//4
				insQry.append("			sourcePartrner,					");//5
				insQry.append("			actualRate,						");//6
				insQry.append("			showrate,						");//7
				insQry.append("			isActive,						");//8
				insQry.append("			createdBy,						");//9
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId  )	VALUES	(		");//10	
				insQry.append("		      ?,							");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		 " + currentdatetime +" ,			");
				insQry.append("		      ?	)							");
			
				
				params.add((String)relTxnData.get(0));
				paramTypes.add(0);
				params.add((String)relTxnData.get(1));
				paramTypes.add(0);
				params.add((String)relTxnData.get(2));
				paramTypes.add(0);
				params.add((String)relTxnData.get(3));
				paramTypes.add(0);
				params.add((String)relTxnData.get(4));
				paramTypes.add(0);
				params.add((String)relTxnData.get(5));
				paramTypes.add(0);
				params.add((String)relTxnData.get(6));
				paramTypes.add(0);
				params.add((String)relTxnData.get(7));
				paramTypes.add(0);
				params.add((String)relTxnData.get(8));
				paramTypes.add(0);
				params.add((String)relTxnData.get(9));
				paramTypes.add(0);			
				params.add((String)relTxnData.get(10));
				paramTypes.add(0);
				
				try 
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "PRID" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "PRID" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)relTxnData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertPremonioRate inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)relTxnData.get(0));
				}
			}
			else	
			{
				updQry.append(" UPDATE	PREMONIOEXCHANGERATE SET			");
				updQry.append("			sourcePartrner			= ? ,		");//5
				updQry.append("			actualRate				= ? ,		");//6
				updQry.append("			showRate				= ? ,		");//7
				updQry.append("			updatedBy				= ? ,		");//9
				updQry.append("			updatedDate				= " + currentdatetime 	+ ",");
				updQry.append("			updatedUlId				= ? 		");//10
				updQry.append(" WHERE	groupId					= ? 		");//0
				updQry.append("     AND sendCountry				= ? 		");//1
				updQry.append("     AND sendCurrency			= ? 		");//2
				updQry.append("     AND recvCountry				= ? 		");//3
				updQry.append("     AND recvCurrency			= ? 		");//4
				updQry.append("     AND isActive				= 'Y' 		");
	
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
					
				params.add((String)relTxnData.get(5));
				paramTypes.add(0);
				params.add((String)relTxnData.get(6));
				paramTypes.add(0);
				params.add((String)relTxnData.get(7));
				paramTypes.add(0);
				params.add((String)relTxnData.get(9));
				paramTypes.add(0);
				params.add((String)relTxnData.get(10));
				paramTypes.add(0);
				params.add((String)relTxnData.get(0));
				paramTypes.add(0);
				params.add((String)relTxnData.get(1));
				paramTypes.add(0);
				params.add((String)relTxnData.get(2));
				paramTypes.add(0);
				params.add((String)relTxnData.get(3));
				paramTypes.add(0);
				params.add((String)relTxnData.get(4));
				paramTypes.add(0);
		
				try 
				{
					insertResult = repository.executeQuery(updQry, params, paramTypes,(String)relTxnData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in insertPremonioRate", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)relTxnData.get(0));
					insertResult = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertPremonioRate", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)relTxnData.get(0));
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
	
	public int checkPremonioRate(ArrayList relTxnData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList recordData 				= new ArrayList();
		int result 						= 1;
		
		query.append(" SELECT						");
		query.append("		 showrate				");//0	
		query.append(" FROM	 						");
		query.append("		PREMONIOEXCHANGERATE 	");
		query.append(" WHERE					    ");
		query.append("		groupId		 = ? 		");
		query.append("	AND	sendCountry	 = ? 		");
		query.append("	AND	sendCurrency = ? 		");
		query.append("	AND	recvCountry	 = ? 		");
		query.append("	AND	recvCurrency = ? 		");
		query.append("	AND	isActive		= 'Y' 	");
		
		query.append("	order by createdDate desc			");	
		
		params.add((String)relTxnData.get(0));
		paramTypes.add(0);
		params.add((String)relTxnData.get(1));
		paramTypes.add(0);
		params.add((String)relTxnData.get(2));
		paramTypes.add(0);
		params.add((String)relTxnData.get(3));
		paramTypes.add(0);
		params.add((String)relTxnData.get(4));
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(query, params, paramTypes,(String)relTxnData.get(0));		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkPremonioRate", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)relTxnData.get(0));
			recordData = null;
		}
		finally
		{	
			recordData 		= null;
			params     		= null;
			paramTypes 		= null;
		}
		
		return result;
	}
	
	public ArrayList getPremonioRateCountryWise(ArrayList relTxnData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList recordData 				= new ArrayList();
		int result 						= 1;
		
		query.append(" SELECT						");
		query.append("		 showrate,				");//0	
		query.append("		 actualRate				");//1
		query.append(" FROM	 						");
		query.append("		PREMONIOEXCHANGERATE 	");
		query.append(" WHERE					    ");
		query.append("		groupId		 = ? 		");
		query.append("	AND	sendCountry	 = ? 		");
		query.append("	AND	sendCurrency = ? 		");
		query.append("	AND	recvCountry	 = ? 		");
		query.append("	AND	recvCurrency = ? 		");
		query.append("	AND	isActive		= 'Y' 	");
		
		query.append("	order by createdDate desc	");	
		
		params.add((String)relTxnData.get(0));
		paramTypes.add(0);
		params.add((String)relTxnData.get(1));
		paramTypes.add(0);
		params.add((String)relTxnData.get(2));
		paramTypes.add(0);
		params.add((String)relTxnData.get(3));
		paramTypes.add(0);
		params.add((String)relTxnData.get(4));
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(query, params, paramTypes,(String)relTxnData.get(0));		
			
		
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkPremonioRate", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)relTxnData.get(0));
			recordData = null;
		}
		finally
		{	
			params     		= null;
			paramTypes 		= null;
		}
		
		return recordData;
	}	

	public int insertI2CDebitFund(ArrayList debitData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)debitData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO I2CReqResDtls (     	  	");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,							");//1
			insQry.append("			referenceId,					");//2
			insQry.append("         amount,                        	");//3
			insQry.append("         rgtn,                        	");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			status,							");//6
			insQry.append("			isActive,						");//7
			insQry.append("			txnType,						");//8
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9	
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("           ?,                            ");
			insQry.append("           ?,                            ");
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?	)							");
		
			params.add((String)debitData.get(0));
			paramTypes.add(0);
			params.add((String)debitData.get(1));
			paramTypes.add(0);
			params.add((String)debitData.get(2));
			paramTypes.add(0);
			params.add((String)debitData.get(3));
			paramTypes.add(0);
			params.add((String)debitData.get(4));
			paramTypes.add(0);
			params.add((String)debitData.get(5));
			paramTypes.add(0);
			params.add((String)debitData.get(6));
			paramTypes.add(0);
			params.add((String)debitData.get(7));
			paramTypes.add(0);
			params.add((String)debitData.get(8));
			paramTypes.add(0);
			params.add((String)debitData.get(1));
			paramTypes.add(0);			
			params.add((String)debitData.get(9));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)debitData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)debitData.get(0), new String [] { "I2CID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)debitData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)debitData.get(0), new String [] { "i2cId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)debitData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertI2CDebitFund inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)debitData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertI2CDebitFund", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)debitData.get(0));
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
	
	public int updateI2CDebitFund(ArrayList debitData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)debitData.get(0));
		
		try
		{
			updQry.append(" UPDATE	I2CReqResDtls SET				");
			updQry.append("			apiResponse			= ? ,		");//3
			updQry.append("			responseCode		= ? ,		");//4
			updQry.append("			responseDesc		= ? ,		");//5
			updQry.append("			status				= ? ,		");//6	
			updQry.append("			i2cTransId			= ? ,		");//7	
			updQry.append("			i2cCustomerId		= ? ,		");//8	
			updQry.append("			updatedBy			= ? ,		");//1
			updQry.append("			updatedDate	= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//9
			updQry.append(" WHERE	groupId				= ? 		");//0
			updQry.append("     AND userId				= ? 		");//1
			updQry.append("     AND i2cId               = ?         ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)debitData.get(3));
			paramTypes.add(0);
			params.add((String)debitData.get(4));
			paramTypes.add(0);
			params.add((String)debitData.get(5));
			paramTypes.add(0);	
			params.add((String)debitData.get(6));
			paramTypes.add(0);
			params.add((String)debitData.get(7));
			paramTypes.add(0);
			params.add((String)debitData.get(8));
			paramTypes.add(0);
			params.add((String)debitData.get(1));
			paramTypes.add(0);
			params.add((String)debitData.get(9));
			paramTypes.add(0);
			params.add((String)debitData.get(0));
			paramTypes.add(0);
			params.add((String)debitData.get(1));
			paramTypes.add(0);
			params.add((String)debitData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)debitData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateI2CDebitFund", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)debitData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateI2CDebitFund", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)debitData.get(0));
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
	
	public int insertBenefitPay(ArrayList txnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO BenefitPayReqResDtls (     	");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,							");//1
			insQry.append("			trackId,						");//2
			insQry.append("         amount,                        	");//3
			insQry.append("         rgtn,                        	");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			status,							");//6
			insQry.append("			isActive,						");//7
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//8	
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("           ?,                            ");
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?	)							");
		
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);			
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "BPAYID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "bpayId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertI2CDebitFund inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)txnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertI2CDebitFund", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateBenefitPay(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	BenefitPayReqResDtls SET		");
			updQry.append("			apiResponse			= ? ,		");//3
			updQry.append("			paymentId			= ? ,		");//4
			updQry.append("			status				= ? ,		");//5			
			updQry.append("			updatedBy			= ? ,		");//1
			updQry.append("			updatedDate	= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//5
			updQry.append(" WHERE	groupId				= ? 		");//0
			updQry.append("     AND userId				= ? 		");//1
			updQry.append("     AND bpayId               = ?         ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateBenefitPay", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateBenefitPay", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateBenefitPayCallback(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	BenefitPayReqResDtls SET		");
			updQry.append("			callbackResponse	= ? ,		");//2
			updQry.append("			responseCode		= ? ,		");//3
			updQry.append("			resultStatus		= ? ,		");//4			
			updQry.append("			updatedDate	= " + currentdatetime 	+ "");
			updQry.append(" WHERE	groupId				= ? 		");//0
			updQry.append("     AND paymentId			= ? 		");//1

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateBenefitPay", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateBenefitPay", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList getPayerIdDtls(String groupId,String recvCountry,String recvCur,String recvmodecode,String mobileWalletName,String procType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT						");
		query.append("		 payerId	,			");//0	
		query.append("		 payerBranchId,			");//1
		query.append("		 mobileWalletName			");//2
		query.append(" FROM	 						");
		query.append("		RecvPayerMap 			");
		query.append(" WHERE					    ");
		query.append("		groupId			= ? 	");
		query.append(" AND	isActive		= 'Y' 	");
		query.append(" AND	recvcountry		= ? 	");
		query.append(" AND	recvcurrecy		= ? 	");
		query.append(" AND	recvModeCode	= ? 	");
		
		params.add(groupId);
		paramTypes.add(0);
		
		params.add(recvCountry);
		paramTypes.add(0);
		
		params.add(recvCur);
		paramTypes.add(0);
		
		params.add(recvmodecode);
		paramTypes.add(0);
		
		if(mobileWalletName != null && !mobileWalletName.equals(""))
		{
			query.append("	AND	mobileWalletName = ?			");	
			
			params.add(mobileWalletName);
			paramTypes.add(0);

		}
		if(procType != null && !procType.equals(""))
		{
			query.append("	AND	procType = ?			");	
			
			params.add(procType);
			paramTypes.add(0);

		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRateFetchIntegration", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		
		return result;
	}
	
	public int updateTransFastStatusRes(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TransFInvReqResDtls 	SET			    ");
			updQry.append("			statusResponse				= ? ,		");//2
			
			if(!"".equals((String)txnData.get(3)))
			{
				updQry.append("			statusId				= ? ,			");//3
				updQry.append("			statusName				= ? ,			");//4
			}
			
			updQry.append("			updatedBy					= '-7', ");//1
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ?		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" AND		TfPin    					= ? 	    ");//1

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			if(!"".equals((String)txnData.get(3)))
			{
				params.add((String)txnData.get(3));
				paramTypes.add(0);
				params.add((String)txnData.get(4));
				paramTypes.add(0);
			}
			
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransFStatus", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransFStatus", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnData.get(0));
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

	public int updateBenefitPayStatusResponse(ArrayList txnData) 
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	BenefitPayReqResDtls SET		");
			updQry.append("			statusApiRequest	= ? ,		");//3
			updQry.append("			statusApiResponse	= ?, 		");//4			
			updQry.append("			updatedDate	= " + currentdatetime 	+ "");
			updQry.append(" WHERE	groupId				= ? 		");//0
			updQry.append("     AND rgtn				= ? 		");//1
			updQry.append("     AND paymentId			= ? 		");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateBenefitPayStatusResponse", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateBenefitPayStatusResponse", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertValidateCustomerNumberData(ArrayList custData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)custData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO validateCustomerReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			mobileNo,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			insQry.append("			isActive,						");//5
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//6	
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?)							");//6

			
			params.add((String)custData.get(0));
			paramTypes.add(0);
			params.add((String)custData.get(1));
			paramTypes.add(0);
			params.add((String)custData.get(2));
			paramTypes.add(0);
			params.add((String)custData.get(3));
			paramTypes.add(0);
			params.add((String)custData.get(4));
			paramTypes.add(0);
			params.add((String)custData.get(5));
			paramTypes.add(0);
			params.add((String)custData.get(1));
			paramTypes.add(0);
			params.add((String)custData.get(6));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)custData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)custData.get(0), new String [] { "TRSID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)custData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)custData.get(0), new String [] { "vdCustId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)custData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertValidateCustomerNumberData inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)custData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertValidateCustomerNumberData", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)custData.get(0));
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
	
	public int updateValidateCustomerNumberData(ArrayList custData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)custData.get(0));
		
		try
		{
			updQry.append(" UPDATE	validateCustomerReqResDtls  SET			");
			updQry.append("			apiResponse					= ? ,		");//4							
			updQry.append("			type						= ? ,		");//5
			updQry.append("			cpr							= ? ,		");//6
			updQry.append("			responseCode				= ? ,		");//7
			updQry.append("			responseMessage				= ? ,		");//8
			updQry.append("			status						= ? ,		");//9
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//10
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	mobileNo					= ? 	    ");//2
			updQry.append(" 	AND	vdCustId					= ? 	    ");//3

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)custData.get(4));
			paramTypes.add(0);
			params.add((String)custData.get(5));
			paramTypes.add(0);
			params.add((String)custData.get(6));
			paramTypes.add(0);
			params.add((String)custData.get(7));
			paramTypes.add(0);
			params.add((String)custData.get(8));
			paramTypes.add(0);
			params.add((String)custData.get(9));
			paramTypes.add(0);
			params.add((String)custData.get(1));
			paramTypes.add(0);
			params.add((String)custData.get(10));
			paramTypes.add(0);
			
			params.add((String)custData.get(0));
			paramTypes.add(0);
			params.add((String)custData.get(1));
			paramTypes.add(0);
			params.add((String)custData.get(2));
			paramTypes.add(0);
			params.add((String)custData.get(3));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)custData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateValidateCustomerNumberData()", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)custData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateValidateCustomerNumberData()", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)custData.get(0));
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
	
	public int insertgetPayInvoice(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO transfastGetPayInvoice (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			tfpin,							");//2
			insQry.append("			apiType,						");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			apiStatus,						");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//7		
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);			
			params.add((String)exRateData.get(7));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tpiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertgetPayInvoice inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertgetPayInvoice", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updategetPayInvoice(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastGetPayInvoice SET			");
			updQry.append("			apiResponse				= ? ,		");//3
			updQry.append("			apiStatus				= ? ,		");//4	
			updQry.append("			txnStatus				= ? ,		");//5
			updQry.append("			updatedBy				= ? ,		");//1
			updQry.append("			updatedDate				= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId				= ? 		");//6
			updQry.append(" WHERE	groupId					= ? 		");//0
			updQry.append("     AND tpiId					= ? 		");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updategetPayInvoice", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updategetPayInvoice", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertDownloadedInvoices(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO transfastDownloadInvoicesReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			modeOfPayment,					");//2
			insQry.append("			includeDownloadedInvoices,		");//3
			insQry.append("			invoicesDownloadLimit,			");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			apiStatus,						");//6
			insQry.append("			downloadType,					");//7
			insQry.append("			recvCountryCode,				");//8
			insQry.append("			paymentName,					");//9
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//10	
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);	
			params.add((String)exRateData.get(7));
			paramTypes.add(0);
			params.add((String)exRateData.get(8));
			paramTypes.add(0);	
			params.add((String)exRateData.get(9));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(10));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tdiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertDownloadedInvoices inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertDownloadedInvoices", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateDownloadedInvoices(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastDownloadInvoicesReqResDtls SET			");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4		
			updQry.append("			noOfDownloadedTransactions	= ? ,		");//5	
			updQry.append("			noOfRemainingTransactions	= ? ,		");//6	
			updQry.append("			updatedBy				= ? ,			");//1
			updQry.append("			updatedDate				= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId				= ? 			");//7
			updQry.append(" WHERE	groupId					= ? 			");//0
			updQry.append("     AND tdiId					= ? 			");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);	
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateDownloadedInvoices", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateDownloadedInvoices", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertCustomercareComplaints(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO transfastCustCareCompReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			tfPin,							");//2
			insQry.append("			description,					");//3
			insQry.append("			complaintCode,					");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			apiStatus,						");//6
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId,					");
			insQry.append("			transferType  )	VALUES	(		");//7	
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");
			insQry.append("		      ?)							");

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);	
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(7));
			paramTypes.add(0);
			params.add((String)exRateData.get(8));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tccId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertDownloadedInvoices inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertDownloadedInvoices", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateCustomercareComplaints(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastCustCareCompReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4		
			updQry.append("			updatedBy				= ? ,			");//1
			updQry.append("			updatedDate				= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId				= ? 			");//5
			updQry.append(" WHERE	groupId					= ? 			");//0
			updQry.append("     AND tccId					= ? 			");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateCustomercareComplaints", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCustomercareComplaints", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertInvoiceStatus(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO transfastInvoiceStatusReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			tfPin,							");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,						");//4
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//5	
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tisId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertInvoiceStatus inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertInvoiceStatus", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateInvoiceStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastInvoiceStatusReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4	
			updQry.append("			invoiceStatus				= ? ,		");//5
			updQry.append("			updatedBy				= ? ,			");//1
			updQry.append("			updatedDate				= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId				= ? 			");//6
			updQry.append(" WHERE	groupId					= ? 			");//0
			updQry.append("     AND tisId					= ? 			");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateInvoiceStatus", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateInvoiceStatus", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertPutPayInvoice(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO transfastPutPayInvoiceReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			tfPin,							");//2
			insQry.append("			recvCurrencyCode,				");//3
			insQry.append("			recvCountryCode,				");//4
			insQry.append("			recvMode,						");//5
			insQry.append("			apiRequest,						");//6
			insQry.append("			apiStatus,						");//7
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//8	
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			params.add((String)exRateData.get(7));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(8));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tpiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertInvoiceStatus inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertInvoiceStatus", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updatePutPayInvoice(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastPutPayInvoiceReqResDtls SET	");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4	
			updQry.append("			updatedBy				= ? ,			");//1
			updQry.append("			updatedDate				= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId				= ? 			");//5
			updQry.append(" WHERE	groupId					= ? 			");//0
			updQry.append("     AND tpiId					= ? 			");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateInvoiceStatus", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateInvoiceStatus", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateTransfastReceiveInvoiceTransactions(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		ArrayList tfpinExists 			= new ArrayList();
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		
		tfpinExists = checkTransfastReceiveTxnExist((String)exRateData.get(0), (String)exRateData.get(1));
		
		if(tfpinExists != null && tfpinExists.size() > 0)
		{
			try
			{	
				
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				
				updQry.append(" UPDATE transfastReceiveInvoiceTransactions SET    ");
				updQry.append(" AgentBranchId  =? ,   			");
				updQry.append(" Status	  =? ,   				");
				updQry.append(" StatusName	 =? ,  				");
				updQry.append(" TransactionDate	 =? ,   		");
				updQry.append(" ReceiveCurrencyIsoCode  =? ,   	");	
				updQry.append(" ReceiveAmount	= ? ,   		");
				updQry.append(" SendAmount  =? ,   				");
				updQry.append(" PayoutBranchId  =? ,  			");
				updQry.append(" ExchangeRate  =? ,   			");//10
				updQry.append(" PaymentModeId 	 =? ,   		");
				updQry.append(" PaymentModeName	 = ? ,   		");
				updQry.append(" AccountNumber  =? ,   			");
				updQry.append(" BankName  =? ,   				"); 	
				updQry.append(" BankBranch  =? ,  	 			");	
				updQry.append(" SenderFullName  =? ,   			");
				updQry.append(" SenderId  =? ,   				");
				updQry.append(" SenderIDNumber  =? ,   			");
				updQry.append(" SenderIDType	  =? ,   		");
				updQry.append(" SenderAddress  =? ,   			");//20
				updQry.append(" SenderIDDateExpiry  =? ,   		");
				updQry.append(" SenderDateofBirth  =? ,   		");
				updQry.append(" SenderCityId  =? ,   			");
				updQry.append(" SenderCityName	  =? ,   		");
				updQry.append(" SenderStateId  =? ,   			");
				updQry.append(" SenderStateName  =? ,  			");
				updQry.append(" SenderCountryIsoCode	  =? , 	");
				updQry.append(" SenderCountryName = ? ,   				");
				updQry.append(" SenderPhoneMobile  =? ,   				");
				updQry.append(" ReceiverFullName  =? ,   				");//30
				updQry.append(" ReceiverCountryIsoCode  =? ,   			");
				updQry.append(" ReceiverCountryName  =? ,   			");
				updQry.append(" ReceiverStateId  =? ,   				");
				updQry.append(" ReceiverStateName  =? ,   				");
				updQry.append(" ReceiverCityId  =? ,  					");
				updQry.append(" ReceiverCityName = ? ,   				");
				updQry.append(" ReceiverAddress	= ? ,   				");
				updQry.append(" ReceiverPhoneMobile  =? ,   			");
				updQry.append(" ReceiverPhoneHome	= ? ,   			");
				updQry.append(" PurposeOfRemittanceId= ? ,   			");//40
				updQry.append(" PurposeOfRemittanceDesc = ? , 			");//41
				updQry.append(" SourceOfFunds = ? ,  					");//42
				updQry.append(" senderIsIndividual = ? ,  				");//43
				updQry.append(" receiverIsIndividual = ? ,  			");//44
				updQry.append(" PayeeBankID = ? ,  						");//45
				updQry.append("	updatedBy = ?,							");//46
				updQry.append("	updatedDate = " + currentdatetime +" ,	");
				updQry.append("	credentialMode = ?,       				");	//47
				updQry.append("	senderNationalityCode = ?,       		");	//48
				updQry.append("	fee = ?,       							");	//49
				updQry.append("	receiverNationalityIsoCode = ?,			");	//50
				updQry.append("	updatedUlId = ?       					");	//51
				updQry.append(" WHERE  									");
				updQry.append(" groupId = ?  AND						");
				updQry.append(" TfPin 	= ?								");
				
				params.add((String)exRateData.get(2));
				paramTypes.add(0);
				params.add((String)exRateData.get(3));
				paramTypes.add(0);
				params.add((String)exRateData.get(4));
				paramTypes.add(0);
				params.add((String)exRateData.get(5));
				paramTypes.add(0);
				params.add((String)exRateData.get(6));
				paramTypes.add(0);	
				params.add((String)exRateData.get(7));
				paramTypes.add(0);
				params.add((String)exRateData.get(8));
				paramTypes.add(0);
				params.add((String)exRateData.get(9));
				paramTypes.add(0);
				params.add((String)exRateData.get(10));
				paramTypes.add(0);
				params.add((String)exRateData.get(11));
				paramTypes.add(0);
				params.add((String)exRateData.get(12));
				paramTypes.add(0);
				
				if("FOL".equals((String)exRateData.get(0)))
				{
					params.add((String)exRateData.get(13));
					paramTypes.add(0);
				}
				else
				{
					params.add(encDec.encryptE((String)exRateData.get(13)));
					paramTypes.add(0);
				}
				
				params.add((String)exRateData.get(14));
				paramTypes.add(0);
				params.add((String)exRateData.get(15));
				paramTypes.add(0);
				
				
				if("FOL".equals((String)exRateData.get(0)))
				{
					params.add((String)exRateData.get(16));
					paramTypes.add(0);
				}
				else
				{
					
					params.add(encDec.encryptE((String)exRateData.get(16)));
					paramTypes.add(0);
					
				}
					
				params.add((String)exRateData.get(17));
				paramTypes.add(0);
				
				if("FOL".equals((String)exRateData.get(0)))
				{
					params.add((String)exRateData.get(18));
					paramTypes.add(0);
				}
				else
				{
					params.add(encDec.encryptE((String)exRateData.get(18)));
					paramTypes.add(0);
				}
				
				params.add((String)exRateData.get(19));
				paramTypes.add(0);
				
				if("FOL".equals((String)exRateData.get(0)))
				{
					params.add((String)exRateData.get(20));
					paramTypes.add(0);
					params.add((String)exRateData.get(21));
					paramTypes.add(0);
					params.add((String)exRateData.get(22));
					paramTypes.add(0);
				}
				else
				{
					params.add(encDec.encryptE((String)exRateData.get(20)));
					paramTypes.add(0);
					params.add(encDec.encryptE((String)exRateData.get(21)));
					paramTypes.add(0);
					params.add(encDec.encryptE((String)exRateData.get(22)));
					paramTypes.add(0);
				}
				
				params.add((String)exRateData.get(23));
				paramTypes.add(0);
				params.add((String)exRateData.get(24));
				paramTypes.add(0);
				params.add((String)exRateData.get(25));
				paramTypes.add(0);
				params.add((String)exRateData.get(26));
				paramTypes.add(0);	
				params.add((String)exRateData.get(27));
				paramTypes.add(0);
				params.add((String)exRateData.get(28));
				paramTypes.add(0);
				
				if("FOL".equals((String)exRateData.get(0)))
				{
					params.add((String)exRateData.get(29));
					paramTypes.add(0);
					params.add((String)exRateData.get(30));
					paramTypes.add(0);
				}
				else
				{
					params.add(encDec.encryptE((String)exRateData.get(29)));
					paramTypes.add(0);
					params.add(encDec.encryptE((String)exRateData.get(30)));
					paramTypes.add(0);
				}
			
				params.add((String)exRateData.get(31));
				paramTypes.add(0);
				params.add((String)exRateData.get(32));
				paramTypes.add(0);
				params.add((String)exRateData.get(33));
				paramTypes.add(0);
				params.add((String)exRateData.get(34));
				paramTypes.add(0);
				params.add((String)exRateData.get(35));
				paramTypes.add(0);
				params.add((String)exRateData.get(36));
				paramTypes.add(0);
				
				if("FOL".equals((String)exRateData.get(0)))
				{
					params.add((String)exRateData.get(37));
					paramTypes.add(0);
					params.add((String)exRateData.get(38));
					paramTypes.add(0);
					params.add((String)exRateData.get(39));
					paramTypes.add(0);
				}
				else
				{
					params.add(encDec.encryptE((String)exRateData.get(37)));
					paramTypes.add(0);
					params.add(encDec.encryptE((String)exRateData.get(38)));
					paramTypes.add(0);
					params.add(encDec.encryptE((String)exRateData.get(39)));
					paramTypes.add(0);
				}
				
				params.add((String)exRateData.get(40));
				paramTypes.add(0);
				params.add((String)exRateData.get(41));
				paramTypes.add(0);
				params.add((String)exRateData.get(42));
				paramTypes.add(0);
				params.add((String)exRateData.get(43));
				paramTypes.add(0);
				params.add((String)exRateData.get(44));
				paramTypes.add(0);
				params.add((String)exRateData.get(45));
				paramTypes.add(0);
				params.add((String)exRateData.get(46));
				paramTypes.add(0);
				params.add((String)exRateData.get(47));
				paramTypes.add(0);
				params.add((String)exRateData.get(48));
				paramTypes.add(0);
				params.add((String)exRateData.get(49));
				paramTypes.add(0);
				params.add((String)exRateData.get(50));
				paramTypes.add(0);
				params.add((String)exRateData.get(51));
				paramTypes.add(0);
				params.add((String)exRateData.get(0));
				paramTypes.add(0);
				params.add((String)exRateData.get(1));
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(updQry, params, paramTypes, (String)exRateData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertDownloadedInvoices inner catch", "TransFastInegrations.java", "updateTransfastReceiveInvoice", t, Logger.CRITICAL,(String)exRateData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertDownloadedInvoices", "TransFastInegrations.java", "updateTransfastReceiveInvoice", t, Logger.CRITICAL, (String)exRateData.get(0));
				insertResult = -1;
			}
			finally
			{	
				insQry	   = null;
				params     = null;
				paramTypes = null;
			}
		}
		else 
		{
			try
			{	
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();

				insQry.append(" INSERT INTO transfastReceiveInvoiceTransactions (    ");
				insQry.append(" groupId  ,   				");
				insQry.append(" TfPin 			,  	 		");
				insQry.append(" AgentBranchId  ,   			");
				insQry.append(" Status	  ,   				");
				insQry.append(" StatusName	 ,  			");
				insQry.append(" TransactionDate	 ,   		");
				insQry.append(" ReceiveCurrencyIsoCode  ,   	");	
				insQry.append(" ReceiveAmount	 ,   		");
				insQry.append(" SendAmount  ,   			");
				insQry.append(" PayoutBranchId  ,  			");
				insQry.append(" ExchangeRate  ,   			");//10
				insQry.append(" PaymentModeId 	 ,   		");
				insQry.append(" PaymentModeName	  ,   		");
				insQry.append(" AccountNumber  ,   			");
				insQry.append(" BankName  ,   				"); 	
				insQry.append(" BankBranch  ,  	 			");	
				insQry.append(" SenderFullName  ,   		");
				insQry.append(" SenderId  ,   				");
				insQry.append(" SenderIDNumber  ,   		");
				insQry.append(" SenderIDType	  ,   		");
				insQry.append(" SenderAddress  ,   			");//20
				insQry.append(" SenderIDDateExpiry  ,   	");
				insQry.append(" SenderDateofBirth  ,   		");
				insQry.append(" SenderCityId  ,   			");
				insQry.append(" SenderCityName	  ,   		");
				insQry.append(" SenderStateId  ,   			");
				insQry.append(" SenderStateName  ,  		");
				insQry.append(" SenderCountryIsoCode	  , ");
				insQry.append(" SenderCountryName  ,   		");
				insQry.append(" SenderPhoneMobile  ,   		");
				insQry.append(" ReceiverFullName  ,   		");//30
				insQry.append(" ReceiverCountryIsoCode  ,   ");
				insQry.append(" ReceiverCountryName  ,   	");
				insQry.append(" ReceiverStateId  ,   		");
				insQry.append(" ReceiverStateName  ,   		");
				insQry.append(" ReceiverCityId  ,  			");
				insQry.append(" ReceiverCityName  ,   		");
				insQry.append(" ReceiverAddress	 ,   		");
				insQry.append(" ReceiverPhoneMobile  ,   	");
				insQry.append(" ReceiverPhoneHome	 ,   	");
				insQry.append(" PurposeOfRemittanceId ,   	");//40
				insQry.append(" PurposeOfRemittanceDesc ,   ");//41
				insQry.append(" SourceOfFunds ,  			");//42
				insQry.append(" senderIsIndividual ,   		");//43
				insQry.append(" receiverIsIndividual ,  	");//44
				insQry.append(" PayeeBankID ,  				");//45
				insQry.append("	createdBy,					");//46
				insQry.append("	credentialMode,				");//47
				insQry.append("	senderNationalityCode,		");//48
				insQry.append("	fee,						");//49
				insQry.append("	receiverNationalityIsoCode,	");//50
				insQry.append("	createdDate,				");
				insQry.append("	createdUlId  )	VALUES	(	");//51
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");//10
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,							");//20
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,			    			");	//30
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");	//40
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,							");
				insQry.append("		      ?,			    			");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");
				insQry.append("		      ?,							");	//46
				insQry.append("		      ?,							");	//47
				insQry.append("		      ?,							");	//48
				insQry.append("		      ?,							");	//49
				insQry.append("		      ?,							");	//50
				insQry.append("		 " + currentdatetime +" ,			");
				insQry.append("		      ?)							"); //51

				params.add((String)exRateData.get(0));
				paramTypes.add(0);
				params.add((String)exRateData.get(1));
				paramTypes.add(0);
				params.add((String)exRateData.get(2));
				paramTypes.add(0);
				params.add((String)exRateData.get(3));
				paramTypes.add(0);
				params.add((String)exRateData.get(4));
				paramTypes.add(0);
				params.add((String)exRateData.get(5));
				paramTypes.add(0);
				params.add((String)exRateData.get(6));
				paramTypes.add(0);	
				params.add((String)exRateData.get(7));
				paramTypes.add(0);
				params.add((String)exRateData.get(8));
				paramTypes.add(0);
				params.add((String)exRateData.get(9));
				paramTypes.add(0);
				params.add((String)exRateData.get(10));
				paramTypes.add(0);
				params.add((String)exRateData.get(11));
				paramTypes.add(0);
				params.add((String)exRateData.get(12));
				paramTypes.add(0);
				
				if("FOL".equals((String)exRateData.get(0)))
				{
					params.add((String)exRateData.get(13));
					paramTypes.add(0);
				}
				else
				{
					params.add(encDec.encryptE((String)exRateData.get(13)));
					paramTypes.add(0);
				}
				
				params.add((String)exRateData.get(14));
				paramTypes.add(0);
				params.add((String)exRateData.get(15));
				paramTypes.add(0);
				
				if("FOL".equals((String)exRateData.get(0)))
				{
					params.add((String)exRateData.get(16));
					paramTypes.add(0);
				}
				else
				{
					params.add(encDec.encryptE((String)exRateData.get(16)));
					paramTypes.add(0);
				};
				
				params.add((String)exRateData.get(17));
				paramTypes.add(0);
				
				if("FOL".equals((String)exRateData.get(0)))
				{
					params.add((String)exRateData.get(18));
					paramTypes.add(0);
				}
				else
				{
					params.add(encDec.encryptE((String)exRateData.get(18)));
					paramTypes.add(0);
				}
				
				params.add((String)exRateData.get(19));
				paramTypes.add(0);
				
				if("FOL".equals((String)exRateData.get(0)))
				{
					params.add((String)exRateData.get(20));
					paramTypes.add(0);
					params.add((String)exRateData.get(21));
					paramTypes.add(0);
					params.add((String)exRateData.get(22));
					paramTypes.add(0);
				}
				else
				{
					params.add(encDec.encryptE((String)exRateData.get(20)));
					paramTypes.add(0);
					params.add(encDec.encryptE((String)exRateData.get(21)));
					paramTypes.add(0);
					params.add(encDec.encryptE((String)exRateData.get(22)));
					paramTypes.add(0);
				}
				
				params.add((String)exRateData.get(23));
				paramTypes.add(0);
				params.add((String)exRateData.get(24));
				paramTypes.add(0);
				params.add((String)exRateData.get(25));
				paramTypes.add(0);
				params.add((String)exRateData.get(26));
				paramTypes.add(0);	
				params.add((String)exRateData.get(27));
				paramTypes.add(0);
				params.add((String)exRateData.get(28));
				paramTypes.add(0);
				
				if("FOL".equals((String)exRateData.get(0)))
				{
					params.add((String)exRateData.get(29));
					paramTypes.add(0);
					params.add((String)exRateData.get(30));
					paramTypes.add(0);
				}
				else
				{
					params.add(encDec.encryptE((String)exRateData.get(29)));
					paramTypes.add(0);
					params.add(encDec.encryptE((String)exRateData.get(30)));
					paramTypes.add(0);
				}
				
				params.add((String)exRateData.get(31));
				paramTypes.add(0);
				params.add((String)exRateData.get(32));
				paramTypes.add(0);
				params.add((String)exRateData.get(33));
				paramTypes.add(0);
				params.add((String)exRateData.get(34));
				paramTypes.add(0);
				params.add((String)exRateData.get(35));
				paramTypes.add(0);
				params.add((String)exRateData.get(36));
				paramTypes.add(0);	
				
				if("FOL".equals((String)exRateData.get(0)))
				{
					params.add((String)exRateData.get(37));
					paramTypes.add(0);
					params.add((String)exRateData.get(38));
					paramTypes.add(0);
					params.add((String)exRateData.get(39));
					paramTypes.add(0);
				}
				else
				{
					params.add(encDec.encryptE((String)exRateData.get(37)));
					paramTypes.add(0);
					params.add(encDec.encryptE((String)exRateData.get(38)));
					paramTypes.add(0);
					params.add(encDec.encryptE((String)exRateData.get(39)));
					paramTypes.add(0);
				}
				
				params.add((String)exRateData.get(40));
				paramTypes.add(0);
				params.add((String)exRateData.get(41));
				paramTypes.add(0);
				params.add((String)exRateData.get(42));
				paramTypes.add(0);
				params.add((String)exRateData.get(43));
				paramTypes.add(0);
				params.add((String)exRateData.get(44));
				paramTypes.add(0);
				params.add((String)exRateData.get(45));
				paramTypes.add(0);
				params.add((String)exRateData.get(46));
				paramTypes.add(0);
				params.add((String)exRateData.get(47));
				paramTypes.add(0);
				params.add((String)exRateData.get(48));
				paramTypes.add(0);
				params.add((String)exRateData.get(49));
				paramTypes.add(0);
				params.add((String)exRateData.get(50));
				paramTypes.add(0);
				params.add((String)exRateData.get(51));
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)exRateData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertDownloadedInvoices inner catch", "TransFastInegrations.java", "updateTransfastReceiveInvoice", t, Logger.CRITICAL,(String)exRateData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertDownloadedInvoices", "TransFastInegrations.java", "updateTransfastReceiveInvoice", t, Logger.CRITICAL, (String)exRateData.get(0));
				insertResult = -1;
			}
			finally
			{	
				insQry	   = null;
				params     = null;
				paramTypes = null;
			}
		}
		return insertResult;
	}
	
	public ArrayList checkTransfastReceiveTxnExist(String groupId,String tfPin) {
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		com.api.remitGuru.component.util.dao.SQLRepository repository	= new com.api.remitGuru.component.util.dao.SQLRepository()	;

		try
		{
			selectQry.append("SELECT TfPin,SenderCountryIsoCode,Status,StatusName,PaymentModeId,PaymentModeName,ReceiverCountryIsoCode,receiverNationalityIsoCode FROM  transfastReceiveInvoiceTransactions where TfPin=? AND groupId= ? ");
			
			params.add(tfPin);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
									
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in checkTransfastReceiveTxnExist execute query", "checkTransfastReceiveTxnExist.java", "checkTransfastReceiveTxnExist", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkTransfastReceiveTxnExist ", "checkTransfastReceiveTxnExist.java", "checkTransfastReceiveTxnExist", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}	
	
	public ArrayList checkTransfastSendTxnExist(String groupId,String tfPin) {
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		com.api.remitGuru.component.util.dao.SQLRepository repository	= new com.api.remitGuru.component.util.dao.SQLRepository()	;

		try
		{
			selectQry.append("SELECT tfPin,sendCountryCode FROM  ExtBankReqTxnDetails where tfPin=? AND groupId= ? ");
			
			params.add(tfPin);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
									
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in checkTransfastSendTxnExist execute query", "checkTransfastSendTxnExist.java", "checkTransfastSendTxnExist", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkTransfastSendTxnExist ", "checkTransfastSendTxnExist.java", "checkTransfastSendTxnExist", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getTransfastSendTxnDetails(ArrayList txnData) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		SQLRepository repository	= new SQLRepository();

		try
		{
			selectQry.append("SELECT tfPin,sendCountryCode,sendCurrencyCode,recvCountryCode,recvCurrencyCode,sendCountry,recvMode,recvType,custType FROM  ExtBankReqTxnDetails where extTxnId=? AND groupId= ? ");
			
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
									
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTransfastSendTxnDetails execute query", "TransfastIntegrations.java", "TransfastIntegrations", t, Logger.CRITICAL,(String)txnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastSendTxnDetails ", "TransfastIntegrations.java", "TransfastIntegrations", t, Logger.CRITICAL,(String)txnData.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public int insertTFBusinessInvoiceTxn(ArrayList txnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TransBusinessInvReqResDtls(	");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,							");//1
			insQry.append("			senderId,						");//2
			insQry.append("			recvName,						");//3
			insQry.append("			paymentModeId,					");//4
			insQry.append("			countryIsoCode,					");//5
			insQry.append("			sourceCurrencyIsoCode,			");//6
			insQry.append("			recvCurrencyIsoCode,			");//7
			insQry.append("			receiveAmount,					");//8
			insQry.append("			bankId,							");//9
			insQry.append("			payerId,						");//10
			insQry.append("			apiRequest,						");//11
			insQry.append("			status,							");//12
			insQry.append("			txnrefNo,						");//13
			insQry.append("			isActive,						");//14
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//12
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//11
			insQry.append("		      ?,							");//12
			insQry.append("		      ?,							");//13
			insQry.append("		      ?,							");//14
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?	)							");//15
		
			
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			params.add((String)txnData.get(9));
			paramTypes.add(0);
			params.add((String)txnData.get(10));
			paramTypes.add(0);
			params.add((String)txnData.get(11));
			paramTypes.add(0);
			params.add((String)txnData.get(12));
			paramTypes.add(0);
			params.add((String)txnData.get(13));
			paramTypes.add(0);
			params.add((String)txnData.get(14));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(15));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "INVID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "invId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTFInvoiceTxn inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)txnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTFInvoiceTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateTFBusinessInvoiceTxn(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TransBusinessInvReqResDtls 	SET		    ");
			updQry.append("			apiResponse					= ? ,		");//3						
			updQry.append("			statusName					= ? ,		");//4							
			updQry.append("			statusId					= ? ,		");//5							
			updQry.append("			TfPin						= ? ,		");//6							
			updQry.append("			status						= ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	invId    					= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateIsAcknowledged(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastReceiveInvoiceTransactions SET		    ");
			updQry.append("			isAcknowledged				= ? ,		");//3						
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//4
			updQry.append(" WHERE	TfPin						= ? 		");//0
			updQry.append(" 	AND	groupId    					= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			
						
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransfastRecvIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransfastRecvIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateIsPayInvoiced(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastReceiveInvoiceTransactions SET	");
			updQry.append("			isPayInvoiced				= ? ,		");//3						
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//4
			updQry.append(" WHERE	TfPin						= ? 		");//0
			updQry.append(" 	AND	groupId    					= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			
						
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransfastRecvIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransfastRecvIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateIsComplaintRaised(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastReceiveInvoiceTransactions SET	");
			updQry.append("			isAComplaintRaised 			= ? ,		");//3	
			updQry.append("			complaintDesc 				= ? ,		");//4	
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	TfPin						= ? 		");//0
			updQry.append(" 	AND	groupId    					= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			
						
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransfastRecvIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransfastRecvIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateTransfastRecvStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	transfastReceiveInvoiceTransactions SET			");
			updQry.append("			Status				= ? ,			");//3
			updQry.append("			StatusName			= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	tfpin    					= ? 	    ");//2
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3));
			paramTypes.add(0);			
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransfastRecvStatus", "TransfastInegrations.java", "TransfastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastRecvStatus", "TransfastInegrations.java", "TransfastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	
	public int updateTransfastSendStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	ExtBankReqTxnDetails SET			");
			updQry.append("			StatusId			= ? ,			");//3
			updQry.append("			StatusName			= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	tfpin    					= ? 	    ");//2
			updQry.append(" 	AND	extTxnId    				= ? 	    ");//2
	
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
					
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);	
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransfastSendStatus", "TransfastInegrations.java", "TransfastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransfastSendStatus", "TransfastInegrations.java", "TransfastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertDeletePayInvoice(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO transfastDeletePayInvoiceReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			tfPin,							");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,						");//4
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//5	
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tdpId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertDeletePayInvoice inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertDeletePayInvoice", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateDeletePayInvoice(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastDeletePayInvoiceReqResDtls SET		");
			updQry.append("			apiResponse				= ? ,				");//3
			updQry.append("			apiStatus				= ? ,				");//4	
			updQry.append("			errorCode				= ? ,				");//5	
			updQry.append("			updatedBy				= ? ,				");//1
			updQry.append("			updatedDate				= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId				= ? 				");//6
			updQry.append(" WHERE	groupId					= ? 				");//0
			updQry.append("     AND tdpId					= ? 				");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateDeletePayInvoice", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateDeletePayInvoice", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertPutInvoiceReceiverDtls(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO transfastRecvInvReceiverDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			tfPin,							");//2
			insQry.append("			idNumber,						");//3
			insQry.append("			idType,							");//4
			insQry.append("			idTypeStringReplacement,		");//5
			insQry.append("			idExpirationDate,				");//6
			insQry.append("			idDateOfIssue,					");//7
			insQry.append("			idIssuedBy,						");//8
			insQry.append("			idPlaceofIssue,					");//9
			insQry.append("			receiverAddress,				");//10
			insQry.append("			receiverOccupationId,			");//
			insQry.append("			remittanceReasonId,				");//
			insQry.append("			receiverCountryIsoCode,			");//
			insQry.append("			receiverStateId,				");//
			insQry.append("			receiverCityId,					");//
			insQry.append("			receiverPhoneMobile,			");//
			insQry.append("			receiverDoB,					");//
			insQry.append("			receiverNationalityIsoCode,		");//
			insQry.append("			receiverGender,					");//
			insQry.append("			receiverRelationToSender,		");//20
			insQry.append("			formOfPaymentId,				");//
			insQry.append("			proofOfAddressCollected,		");//
			insQry.append("			kycVerified ,					");//23
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");	//24
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");//20
			insQry.append("		      ?,			    			");//21
			insQry.append("		      ?,			    			");//22
			insQry.append("		      ?,			    			");//23
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");//22

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			params.add((String)exRateData.get(7));
			paramTypes.add(0);
			params.add((String)exRateData.get(8));
			paramTypes.add(0);
			params.add((String)exRateData.get(9));
			paramTypes.add(0);
			params.add((String)exRateData.get(10));
			paramTypes.add(0);
			params.add((String)exRateData.get(11));
			paramTypes.add(0);
			params.add((String)exRateData.get(12));
			paramTypes.add(0);
			params.add((String)exRateData.get(13));
			paramTypes.add(0);
			params.add((String)exRateData.get(14));
			paramTypes.add(0);
			params.add((String)exRateData.get(15));
			paramTypes.add(0);
			params.add((String)exRateData.get(16));
			paramTypes.add(0);
			params.add((String)exRateData.get(17));
			paramTypes.add(0);
			params.add((String)exRateData.get(18));
			paramTypes.add(0);
			params.add((String)exRateData.get(19));
			paramTypes.add(0);
			params.add((String)exRateData.get(20));
			paramTypes.add(0);
			params.add((String)exRateData.get(21));
			paramTypes.add(0);
			params.add((String)exRateData.get(22));
			paramTypes.add(0);
			params.add((String)exRateData.get(23));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(24));
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertPutInvoiceReceiverDtls inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertPutInvoiceReceiverDtls", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public String getBenefitToken(String groupId, String userId)
	{
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		String benefitToken 					= "";
		
		query.append(" SELECT				  ");
		query.append("		additionalInfo5	  ");
		query.append("	FROM				  ");	
		query.append("		Sender		 	  ");
		query.append("	WHERE				  ");
		query.append("		groupId = ?		  ");
		query.append("	AND	userId 	= ?		  ");

		params.add(groupId.toUpperCase());//0 groupId
		paramTypes.add(0);
		params.add(userId); //1 userId
		paramTypes.add(0);
						
		try
		{
			//Logger.log("getUserId"+query, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params,paramTypes, groupId); 
			if(result != null && result.size()>0)
			{
				String[] userIdData = (String[]) result.get(0);
				benefitToken = userIdData[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBenefitToken", "TransFastInegrations.java", "BenefitToken", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 query         = null;
		}

		return benefitToken;
	}
	
	public int updateBenefitTokenDtls(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE Sender SET    	");
			updQry.append(" additionalInfo5  = ?, 	");
			updQry.append("	updatedBy		 = ?,	");
			updQry.append("	updatedDate = " + currentdatetime +" ,	");
			updQry.append("	updatedUlId = ?       	");
			updQry.append(" WHERE  					");
			updQry.append(" groupId = ?  AND		");
			updQry.append(" userId 	= ?				");
				
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateBenefitTokenDtls", "TransFastInegrations.java", "BenefitToken", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateBenefitTokenDtls", "TransFastInegrations.java", "BenefitToken", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertReceiverId(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO transfastGetReceiverIdReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			sendCountryCode,				");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,						");//4
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//5	
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tgrId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertReceiverId inner catch", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertReceiverId", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateReceiverId(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastGetReceiverIdReqResDtls SET		");
			updQry.append("			apiResponse				= ? ,				");//3
			updQry.append("			apiStatus				= ? ,				");//4	
			updQry.append("			errorCode				= ? ,				");//5	
			updQry.append("			updatedBy				= ? ,				");//1
			updQry.append("			updatedDate				= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId				= ? 				");//6
			updQry.append(" WHERE	groupId					= ? 				");//0
			updQry.append("     AND tgrId					= ? 				");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateReceiverId", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateReceiverId", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertRemittanceId(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO transfastGetRemittancePurposesResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			countryIsoCode,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,						");//4
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//5	
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "trpId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertRemittanceId inner catch", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertRemittanceId", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateRemittanceId(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastGetRemittancePurposesResDtls SET		");
			updQry.append("			apiResponse				= ? ,				");//3
			updQry.append("			apiStatus				= ? ,				");//4	
			updQry.append("			errorCode				= ? ,				");//5	
			updQry.append("			updatedBy				= ? ,				");//1
			updQry.append("			updatedDate				= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId				= ? 				");//6
			updQry.append(" WHERE	groupId					= ? 				");//0
			updQry.append("     AND trpId					= ? 				");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateRemittanceId", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateRemittanceId", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertOccupationId(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO transfastGetRecvOccupationResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			apiRequest,						");//2
			insQry.append("			apiStatus,						");//3
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//4	
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "troId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertOccupationId inner catch", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertOccupationId", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateOccupationId(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastGetRecvOccupationResDtls SET		");
			updQry.append("			apiResponse				= ? ,				");//3
			updQry.append("			apiStatus				= ? ,				");//4	
			updQry.append("			errorCode				= ? ,				");//5	
			updQry.append("			updatedBy				= ? ,				");//1
			updQry.append("			updatedDate				= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId				= ? 				");//6
			updQry.append(" WHERE	groupId					= ? 				");//0
			updQry.append("     AND troId					= ? 				");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateOccupationId", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateOccupationId", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertComplaintCodes(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO transfastGetComplaintCodesResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			apiRequest,						");//2
			insQry.append("			apiStatus,						");//3
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId,					");
			insQry.append("			transferType  )	VALUES	(		");//4	
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");
			insQry.append("		      ?)							");

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tccId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertComplaintCodes inner catch", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertComplaintCodes", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateComplaintCodes(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastGetRecvOccupationResDtls SET		");
			updQry.append("			apiResponse				= ? ,				");//3
			updQry.append("			apiStatus				= ? ,				");//4	
			updQry.append("			errorCode				= ? ,				");//5	
			updQry.append("			updatedBy				= ? ,				");//1
			updQry.append("			updatedDate				= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId				= ? 				");//6
			updQry.append(" WHERE	groupId					= ? 				");//0
			updQry.append("     AND troId					= ? 				");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
	
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateComplaintCodes", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateComplaintCodes", "TransFastInegrations.java", "TransfastCatalogs", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertTFAmendBusinessInvoiceTxn(ArrayList txnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TransAmendBusinessInvReqResDtls(	");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,							");//1
			insQry.append("			senderId,						");//2
			insQry.append("			recvName,						");//3
			insQry.append("			recvCurrencyIsoCode,			");//4
			insQry.append("			sourceCurrencyIsoCode,			");//5
			insQry.append("			TfPin,							");//6
			insQry.append("			apiRequest,						");//8
			insQry.append("			status,							");//9
			insQry.append("			txnrefNo,						");//10
			insQry.append("			isActive,						");//11
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//12
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//11
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?	)							");//12
		
			
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			params.add((String)txnData.get(9));
			paramTypes.add(0);
			params.add((String)txnData.get(10));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(11));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "INVID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "tabId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTFInvoiceTxn inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)txnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTFInvoiceTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateTFAmendBusinessInvoiceTxn(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TransAmendBusinessInvReqResDtls 	SET		    ");
			updQry.append("			apiResponse					= ? ,		");//3						
			updQry.append("			status						= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	tabId    					= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList getDebitTransactionDtls(String groupId,String rgtn)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	
		query.append(" SELECT							");
		query.append("		responseCode,				");
		query.append("		responseMessage	,			");
		query.append("		transactionID	,			");
		query.append("		transactionStatus			");
		query.append(" FROM								");
		query.append("		debitTransactionReqResDtls	");
		query.append("	WHERE rgtn = ?					");
		query.append("	AND responseCode = '00'			");
		query.append("	ORDER BY createdDate DESC 		");
	
		params.add(rgtn); 
		paramTypes.add(0); 
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
	
			//Logger.log(" getDebitTransactionDtls query :"+query + "\n params :" +params+ "\n result :" +result.size(), "TransFastInegrations.java", "TransFastInegrations", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDebitTransactionDtls", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
	
		return result;
	}
	
	public int insertDebitTransaction(ArrayList txnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		ArrayList existData = new ArrayList<>();
		try
		{
			existData = getDebitTransactionDtls((String)txnData.get(0),(String)txnData.get(2));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDebitTransactionDtls", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)txnData.get(0));
		}
		
		if(null != existData && existData.size() > 0)
		{
			insertResult				= -1;	
		}
		else
		{
			try
			{		
				insQry.append(" INSERT INTO debitTransactionReqResDtls( ");
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,							");//1
				insQry.append("			rgtn,							");//2
				insQry.append("			solId,							");//3
				insQry.append("			referenceCode,					");//4
				insQry.append("			processorUserId,				");//5
				insQry.append("			custDebitAcctId,				");//6
				insQry.append("			customerDebitAmount,			");//7
				insQry.append("			apiRequest,						");//8
				insQry.append("			apiStatus,						");//9
				insQry.append("			isActive,						");//10
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId  )	VALUES	(		");//11
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,			    			");//1
				insQry.append("		      ?,			    			");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
				insQry.append("		      ?,							");//5
				insQry.append("		      ?,							");//6
				insQry.append("		      ?,							");//7
				insQry.append("		      ?,							");//8
				insQry.append("		      ?,							");//9
				insQry.append("		      ?,							");//10
				insQry.append("		      ?,							");//1
				insQry.append("		 " + currentdatetime +" ,			");
				insQry.append("		      ?	)							");//11
			
				
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(2));
				paramTypes.add(0);
				params.add((String)txnData.get(3));
				paramTypes.add(0);
				params.add((String)txnData.get(4));
				paramTypes.add(0);
				params.add((String)txnData.get(5));
				paramTypes.add(0);
				params.add((String)txnData.get(6));
				paramTypes.add(0);
				params.add((String)txnData.get(7));
				paramTypes.add(0);
				params.add((String)txnData.get(8));
				paramTypes.add(0);
				params.add((String)txnData.get(9));
				paramTypes.add(0);
				params.add((String)txnData.get(10));
				paramTypes.add(0);
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(11));
				paramTypes.add(0);
				
				try 
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "INVID" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "detId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertDebitTransaction inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)txnData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertDebitTransaction", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				insertResult = -1;
			}
			finally
			{	
				insQry	   = null;
				params     = null;
				paramTypes = null;
			}
		}
		
		return insertResult;
	}
	
	public int updateDebitTransaction(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	debitTransactionReqResDtls 	SET			    ");
			updQry.append("			apiResponse					= ? ,			");//4						
			updQry.append("			apiStatus					= ? ,			");//5							
			updQry.append("			responseCode				= ? ,			");//6
			updQry.append("			responseMessage				= ? ,			");//7	
			updQry.append("			transactionID				= ? ,			");//8
			updQry.append("			transactionStatus			= ? ,			");//9
			updQry.append("			transactionDate				= ? ,			");//10
			updQry.append("			updatedBy					= ? ,			");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 			");//11
			updQry.append(" WHERE	groupId						= ? 			");//0
			updQry.append("     AND userId						= ? 			");//1
			updQry.append(" 	AND	detId    					= ? 	    	");//3

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			params.add((String)txnData.get(8));
			paramTypes.add(0);
			params.add((String)txnData.get(9));
			paramTypes.add(0);	
			params.add((String)txnData.get(10));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(11));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTFInvoiceTxn", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public String getLuluCustDetails(String groupId,String custUserId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String luluCustomerId = "";
	
		query.append(" SELECT						");
		query.append("		lulucustomernumber		");
		query.append(" FROM							");
		query.append("		sender					");
		query.append(" WHERE						");
		query.append("		 groupId = ?			");
		query.append("		AND userid = ?			");
		
		params.add(groupId);
		paramTypes.add(0);
	
		params.add(custUserId);
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			if(null != result && result.size() > 0)
			{
				for(int i=0; i<result.size(); i++)
				{
					String temp[] = (String[]) result.get(i);
					luluCustomerId 	= (temp[0] == null ? "" : temp[0]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransfastTransactionDetails", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return luluCustomerId;
	}
	
	public int insertTransfastGetPayers(ArrayList exRateData)
	{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			StringBuffer updQry				= new StringBuffer();
			int insertResult				= -1;		
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
			
			try
			{		
				insQry.append(" INSERT INTO TransFgetPayersReqResDtls(  ");
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			recvModeCode,					");//2
				insQry.append("			sendCurrencyCode,				");//3
				insQry.append("			recvCountryCode,				");//4
				insQry.append("			recvCurrencyCode,				");//5
				insQry.append("			apiRequest,						");//6
				insQry.append("			apiStatus,						");//7
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId, 					");//8
				insQry.append("			apiMethodType,					");//9
				insQry.append("			apiURL	 )	VALUES	(			");//10
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,			    			");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,							");//4
				insQry.append("		      ?,							");//5
				insQry.append("		      ?,							");//6
				insQry.append("		      ?,			    			");//7
				insQry.append("		      ?,							");//1
				insQry.append("		 " + currentdatetime +" ,			");
				insQry.append("		      ?,							");//8
				insQry.append("		      ?,							");//9
				insQry.append("		      ?)							");//10

				params.add((String)exRateData.get(0));
				paramTypes.add(0);
				params.add((String)exRateData.get(1));
				paramTypes.add(0);
				params.add((String)exRateData.get(2));
				paramTypes.add(0);
				params.add((String)exRateData.get(3));
				paramTypes.add(0);
				params.add((String)exRateData.get(4));
				paramTypes.add(0);
				params.add((String)exRateData.get(5));
				paramTypes.add(0);
				params.add((String)exRateData.get(6));
				paramTypes.add(0);
				params.add((String)exRateData.get(7));
				paramTypes.add(0);
				params.add((String)exRateData.get(1));
				paramTypes.add(0);
				params.add((String)exRateData.get(8));
				paramTypes.add(0);
				params.add((String)exRateData.get(9));
				paramTypes.add(0);
				params.add((String)exRateData.get(10));
				paramTypes.add(0);
								
				try 
				{
					if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
					else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "gpId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertTransfastGetPayers inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)exRateData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertTransfastGetPayers", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	public int updateTransfastGetPayers(ArrayList exRateData)
	{
	      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

			try
			{
				updQry.append(" UPDATE	TransFgetPayersReqResDtls SET			");
				updQry.append("			apiResponse					= ? ,		");//3				
				updQry.append("			apiStatus					= ? ,		");//4
				updQry.append("			errorCode				    = ? ,		");//5
				updQry.append("			errorMessage				= ? ,		");//6
				updQry.append("			updatedBy					= ? ,		");//1
				updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
				updQry.append("			updatedUlId					= ? 		");//7
				updQry.append(" WHERE	groupId						= ? 		");//0
				updQry.append(" 	AND	gpId						= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)exRateData.get(3));
				paramTypes.add(0);
				params.add((String)exRateData.get(4));
				paramTypes.add(0);
				params.add((String)exRateData.get(5));
				paramTypes.add(0);
				params.add((String)exRateData.get(6));
				paramTypes.add(0);
				params.add((String)exRateData.get(1));
				paramTypes.add(0);
				params.add((String)exRateData.get(7));
				paramTypes.add(0);
				params.add((String)exRateData.get(0));
				paramTypes.add(0);
				params.add((String)exRateData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exRateData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateTransfastGetPayers", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
					updateResult = -1;
				}				
				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateTransfastGetPayers", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertOccupation(ArrayList relTxnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)relTxnData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO GetOccupationReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiRequest,						");//2
			insQry.append("			apiStatus,						");//3
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//4		
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,							");//3
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?	)							");//4
		
			params.add((String)relTxnData.get(0));
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(2));	
			paramTypes.add(0);
			params.add((String)relTxnData.get(3));
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(4));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "RLID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "occId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)relTxnData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertOccupation inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)relTxnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertOccupation", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)relTxnData.get(0));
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
	
	public int updateOccupation(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	GetOccupationReqResDtls SET			");
			updQry.append("			apiResponse					= ? ,	");//2				
			updQry.append("			apiStatus					= ? ,	");//3
			updQry.append("			updatedBy					= ? ,	");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 	");//5
			updQry.append(" WHERE	groupId						= ? 	");//0
			updQry.append("     AND occId						= ? 	");//4
			

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateOccupation", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateOccupation", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertTransfastCatalog(ArrayList relTxnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)relTxnData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO transfastCatalogReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,							");//1
			insQry.append("			catalogType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,						");//4
			insQry.append("			apiMethod,						");//5
			insQry.append("			apiUrl,							");//6
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//7		
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,							");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?	)							");//7
		
			params.add((String)relTxnData.get(0));
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(2));	
			paramTypes.add(0);
			params.add((String)relTxnData.get(3));
			paramTypes.add(0);
			params.add((String)relTxnData.get(4));
			paramTypes.add(0);
			params.add((String)relTxnData.get(5));
			paramTypes.add(0);
			params.add((String)relTxnData.get(6));
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(7));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "RLID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "tfId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)relTxnData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in TransfastCatalog inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)relTxnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in TransfastCatalog", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)relTxnData.get(0));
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
	
	public int updateTransfastCatalog(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	transfastCatalogReqResDtls SET			");
			updQry.append("			apiResponse					= ? ,	");//2				
			updQry.append("			apiStatus					= ? ,	");//3
			updQry.append("			updatedBy					= ? ,	");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 	");//5
			updQry.append(" WHERE	groupId						= ? 	");//0
			updQry.append("     AND tfId						= ? 	");//4
			

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateOccupation", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateOccupation", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
  
	
	public int insertSourceOfFunds(ArrayList relTxnData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)relTxnData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO GetSourceOfFundsReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiRequest,						");//2
			insQry.append("			apiStatus,						");//3
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//4		
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?	)							");
		
			
			params.add((String)relTxnData.get(0));
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(2));	
			paramTypes.add(0);
			params.add((String)relTxnData.get(3));	
			paramTypes.add(0);
			params.add((String)relTxnData.get(1));
			paramTypes.add(0);
			params.add((String)relTxnData.get(4));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "RLID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)relTxnData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)relTxnData.get(0), new String [] { "sofId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)relTxnData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertSourceOfFunds inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)relTxnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertSourceOfFunds", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)relTxnData.get(0));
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
	
	public int updateSourceOfFunds(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	GetSourceOfFundsReqResDtls SET			");
			updQry.append("			apiResponse					= ? ,		");//2				
			updQry.append("			apiStatus					= ? ,		");//3
			updQry.append("			updatedBy					= ? ,	 	");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND sofId						= ? 		");//4
			

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			params.add((String)txnData.get(3));
			paramTypes.add(0);	
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateSourceOfFunds", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSourceOfFunds", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList checkRgtnExists(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn					");
		query.append(" FROM							");
		query.append("		TransfastTransactionDetails");
		query.append(" WHERE						");
		query.append("		rgtn = ?				");
		query.append(" AND	userId = ?				");
		query.append(" AND	groupId = ?				");

		params.add(rgtn);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkSwiftxRgtnExists", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	

	public ArrayList getUserDtlsFromTransfastReceiveInvTxn(String groupId,String tfPin) {
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		com.api.remitGuru.component.util.dao.SQLRepository repository	= new com.api.remitGuru.component.util.dao.SQLRepository()	;

		try
		{
			selectQry.append("SELECT SenderFullName,senderNationalityCode,SenderDateofBirth,SenderId,ReceiverFullName,receiverIsIndividual,senderIsIndividual FROM  transfastReceiveInvoiceTransactions where TfPin=? AND groupId= ? ");
			
			params.add(tfPin);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
									
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				
				RGUtil.decryptRowData(result, 0,2,4);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getUserDtlsFromTransfastReceiveInvTxn execute query", "TransFastInegrations.java", "getUserDtlsFromTransfastReceiveInvTxn", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserDtlsFromTransfastReceiveInvTxn ", "TransFastInegrations.java", "getUserDtlsFromTransfastReceiveInvTxn", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}	
	
	
	public int insertTransfastRecvCPTransactionDtls(ArrayList exRateData)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		StringBuffer updQry = new StringBuffer();
		int insertResult = -1;
		
		ArrayList putExistsData = new ArrayList();

		String currentdatetime = SQLRepository.getCurrentDatetime((String) exRateData.get(0));

		putExistsData = checkUserRecvCPTxnExist ((String) exRateData.get(0),(String) exRateData.get(1),(String) exRateData.get(2));
		
		if (putExistsData!=null && putExistsData.size()>0)//update
		{
			try 
			{
				insQry.append(" update transfastRecvCPTransactionDtls  					");
				insQry.append("     SET putInvoiceDateTime = " + currentdatetime 	+ ","); 
				insQry.append("     agencyId = ? ,                						"); // 4
				insQry.append("     branchId = ? ,                						"); // 5
				insQry.append("     agentId = ? ,                						"); // 6
				insQry.append("     updatedBy = ? ,                						"); // 1
				insQry.append("     updatedDate = " + currentdatetime + ",            	");
				insQry.append("     updatedUlId = ?    									"); // 7
				insQry.append("     Where groupId = ?    								"); // 0
				insQry.append("     and userId = ?    									"); // 1
				insQry.append("     and tfpin = ?    									"); // 2
				
				
				params.add((String) exRateData.get(4)); // agencyId
				paramTypes.add(0);
				params.add((String) exRateData.get(5)); // branchId
				paramTypes.add(0);
				params.add((String) exRateData.get(6)); // agentId
				paramTypes.add(0);
				params.add((String) exRateData.get(1)); // updatedBy (same as userId)
				paramTypes.add(0);
				params.add((String) exRateData.get(7)); // updatedUlId
				paramTypes.add(0);
				params.add((String) exRateData.get(0)); // 
				paramTypes.add(0);
				params.add((String) exRateData.get(1)); // 
				paramTypes.add(0);
				params.add((String) exRateData.get(2)); // 
				paramTypes.add(0);

				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)exRateData.get(0));
				} 
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertTransfastRecvCPTransactionDtls inner catch", "TransFastInegrations.java","TransFastInegrations", t, Logger.CRITICAL, (String) exRateData.get(0));
				}
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in insertTransfastRecvCPTransactionDtls", "TransFastInegrations.java", "TransFastInegrations", t,Logger.CRITICAL, (String) exRateData.get(0));
				insertResult = -1;
			} 
			finally 
			{
				insQry = null;
				params = null;
				paramTypes = null;
			}
		}
		else //insert 
		{
			try 
			{
				insQry.append(" INSERT INTO transfastRecvCPTransactionDtls ( ");
				insQry.append("     groupId,                   "); // 0
				insQry.append("     userId,                    "); // 1
				insQry.append("     tfPin,                     "); // 2
				insQry.append("     putInvoiceDateTime,        "); 
				insQry.append("     recvCountryCode,           "); // 3
				insQry.append("     agencyId,                  "); // 4
				insQry.append("     branchId,                  "); // 5
				insQry.append("     agentId,                   "); // 6
				insQry.append("     createdBy,                 "); // 1
				insQry.append("     createdDate,               ");
				insQry.append("     createdUlId ) VALUES (     "); //7
				insQry.append("     ?,                         ");
				insQry.append("     ?,                         ");
				insQry.append("     ?,                         ");
				insQry.append("     " + currentdatetime + ",   ");
				insQry.append("     ?,                         ");
				insQry.append("     ?,                         ");
				insQry.append("     ?,                         ");
				insQry.append("     ?,                         ");
				insQry.append("     ?,                         ");
				insQry.append("     " + currentdatetime + ",   ");
				insQry.append("     ?                          ");
				insQry.append(" )");

				params.add((String) exRateData.get(0)); // groupId
				paramTypes.add(0);
				params.add((String) exRateData.get(1)); // userId
				paramTypes.add(0);
				params.add((String) exRateData.get(2)); // tfPin
				paramTypes.add(0);
				params.add((String) exRateData.get(3)); // recvCountryCode
				paramTypes.add(0);
				params.add((String) exRateData.get(4)); // agencyId
				paramTypes.add(0);
				params.add((String) exRateData.get(5)); // branchId
				paramTypes.add(0);
				params.add((String) exRateData.get(6)); // agentId
				paramTypes.add(0);
				params.add((String) exRateData.get(1)); // createdBy (same as userId)
				paramTypes.add(0);
				params.add((String) exRateData.get(7)); // createdUlId
				paramTypes.add(0);

				try 
				{
					if ("ORACLE".equals(SQLRepository.getDatabaseType((String) exRateData.get(0)))) 
					{
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes,
								(String) exRateData.get(0), new String[] { "EXRATEID" });
					}
					else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String) exRateData.get(0)))) 
					{
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes,
								(String) exRateData.get(0), new String[] { "dtbId" });
					} 
					else 
					{
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) exRateData.get(0));
					}
				} 
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertTransfastRecvCPTransactionDtls inner catch", "TransFastInegrations.java","TransFastInegrations", t, Logger.CRITICAL, (String) exRateData.get(0));
				}
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in insertTransfastRecvCPTransactionDtls", "TransFastInegrations.java", "TransFastInegrations", t,Logger.CRITICAL, (String) exRateData.get(0));
				insertResult = -1;
			} 
			finally 
			{
				insQry = null;
				params = null;
				paramTypes = null;
			}
		}
		return insertResult;
	}
	
	public ArrayList checkUserRecvCPTxnExist(String groupId, String userId, String tfPin) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();
		com.api.remitGuru.component.util.dao.SQLRepository repository = new com.api.remitGuru.component.util.dao.SQLRepository();

		try 
		{
			selectQry.append("SELECT   					");
			selectQry.append("t2.TfPin,  				");//0
			selectQry.append("t2.SenderCountryIsoCode, 	");
			selectQry.append("t2.Status,				");
			selectQry.append("t2.StatusName, 			");
			selectQry.append("t2.PaymentModeId,  		");
			selectQry.append("t2.PaymentModeName, 		");//5
			selectQry.append("t2.ReceiverCountryIsoCode ");
			selectQry.append("FROM 	transfastRecvCPTransactionDtls t1,		");
			selectQry.append(" 		transfastReceiveInvoiceTransactions t2 	");
			selectQry.append("WHERE 						");
			selectQry.append("	  t1.tfPin = t2.tfPin 		");
			selectQry.append("AND t1.groupId = t2.groupId 	");
			selectQry.append("AND t1.groupId = ? 			");
			selectQry.append("AND t1.userId = ?				");
			selectQry.append("AND t1.tfPin = ? 				");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(tfPin);
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in checkUserRecvCPTxnExist execute query", "TransFastInegrations.java","TransFastInegrations", t, Logger.CRITICAL, groupId);
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in checkUserRecvCPTxnExist", "TransFastInegrations.java", "TransFastInegrations", t,Logger.CRITICAL, groupId);
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public int deleteTransfastRecvStatus(ArrayList exRateData)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		StringBuffer updQry = new StringBuffer();
		int insertResult = -1;
		ArrayList tfpinExists = new ArrayList();

		String currentdatetime = SQLRepository.getCurrentDatetime((String) exRateData.get(0));

		tfpinExists = checkUserRecvCPTxnExist((String) exRateData.get(0), (String) exRateData.get(1),(String) exRateData.get(2));

		if (tfpinExists != null && tfpinExists.size() > 0) 
		{
			try {
				
				insQry.append(" DELETE FROM transfastRecvCPTransactionDtls WHERE groupId= ? AND USERID=? AND TfPin=? ");

				params.add((String) exRateData.get(0));
				paramTypes.add(0);
				params.add((String) exRateData.get(1));
				paramTypes.add(0);
				params.add((String) exRateData.get(2));
				paramTypes.add(0);

				try 
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String) exRateData.get(0));
				} 
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in deleteTransfastRecvStatus inner catch", "TransFastInegrations.java","TransFastInegrations", t, Logger.CRITICAL, (String) exRateData.get(0));
				}
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in deleteTransfastRecvStatus", "TransFastIntegrations.java","TransFastIntegrations", t, Logger.CRITICAL, (String) exRateData.get(0));
				insertResult = -1;
			} 
			finally 
			{
				insQry = null;
				params = null;
				paramTypes = null;
			}
		} 
		else 
		{
			Logger.log("TFPIN EXIST -tfpinExists : " + tfpinExists, "TransFastIntegrations.java","TransFastIntegrations", null, Logger.INFO, (String) exRateData.get(0));
		}
		return insertResult;
	}
	
	//update ID in transfastRecvCPTransactionDtls
	
	public int updateCashpickupPutId(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		String currentdatetime = SQLRepository.getCurrentDatetime((String) txnData.get(0));
		
		try
		{
			updQry.append(" update transfastRecvCPTransactionDtls  	SET	");
			updQry.append("		putId			= ? ,					");//3	
			updQry.append("     updatedBy		= ? ,                	");// 1
			updQry.append("     updatedDate = " + currentdatetime + ",  ");
			updQry.append("     updatedUlId 	= ?    					"); // 4
			updQry.append("     Where groupId   = ?    				    "); // 0
			updQry.append("     AND userId      = ?    					"); // 1
			updQry.append("     AND tfpin       = ?    					"); // 2
			
			
			params.add((String) txnData.get(3)); //triId-->putId
			paramTypes.add(0);
			params.add((String) txnData.get(1)); //updatedBy (same as userId)
			paramTypes.add(0);
			params.add((String) txnData.get(4)); // updatedUlId
			paramTypes.add(0);
			params.add((String) txnData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String) txnData.get(1)); //userId
			paramTypes.add(0);
			params.add((String) txnData.get(2)); //TFPIN
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateCashpickupPutId", "TransfastInegrations.java", "TransfastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCashpickupPutId", "TransfastInegrations.java", "TransfastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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

	public int insertMintStatusUpdate(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));

		try
		{
			insQry.append(" INSERT INTO mintStatusUpdateReqResDtls (    	");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiRequest,						");//2
			insQry.append("			apiStatus,						");//3
			insQry.append("			extTxnId,						");//4
			insQry.append("			txnStatus,						");//5
			insQry.append("			statusMessage,					");//6
			insQry.append("			rgtn,							");//7
			insQry.append("			apiMethodType,					");//8
			insQry.append("			apiURL,							");//9
			insQry.append("			isActive,						");
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//10
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      'Y',							");
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?	)							");//10

			params.add((String)txnData.get(0));  // groupId
			paramTypes.add(0);
			params.add((String)txnData.get(1));  // userId
			paramTypes.add(0);
			params.add((String)txnData.get(2));  // apiRequest
			paramTypes.add(0);
			params.add((String)txnData.get(3));  // apiStatus
			paramTypes.add(0);
			params.add((String)txnData.get(4));  // extTxnId
			paramTypes.add(0);
			params.add((String)txnData.get(5));  // txnStatus
			paramTypes.add(0);
			params.add((String)txnData.get(6));  // statusMessage
			paramTypes.add(0);
			params.add((String)txnData.get(7));  // rgtn
			paramTypes.add(0);
			params.add((String)txnData.get(8));  // apiMethodType
			paramTypes.add(0);
			params.add((String)txnData.get(9));  // apiURL
			paramTypes.add(0);
			params.add((String)txnData.get(1));  // createdBy (userId)
			paramTypes.add(0);
			params.add((String)txnData.get(10)); // createdUlId
			paramTypes.add(0);

			try
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "MINTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "mintId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)txnData.get(0));
			}
			catch (Throwable t)
			{
				insertResult = -1;
				Logger.log("Error in insertMintStatusUpdate inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)txnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMintStatusUpdate", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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

	/**
	 * Update Mint Status Update response details
	 * @param txnData ArrayList containing:
	 *   [0] groupId, [1] apiResponse, [2] apiStatus, [3] error,
	 *   [4] errorDescription, [5] updatedBy, [6] updatedUlId, [7] mintId
	 * @return 1 on success or -1 on failure
	 */
	public int updateMintStatusUpdate(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));

		try
		{
			updQry.append(" UPDATE	mintStatusUpdateReqResDtls 		SET			    ");
			updQry.append("			apiResponse					= ? ,		");//1
			updQry.append("			apiStatus					= ? ,		");//2
			updQry.append("			error						= ? ,		");//3
			updQry.append("			errorDescription			= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//5
			updQry.append("			updatedDate					= " + currentdatetime +" ,		");
			updQry.append("			updatedUlId					= ? 		");//6
			updQry.append("	WHERE	mintId						= ? 		");//7

			params.add((String)txnData.get(1));  // apiResponse
			paramTypes.add(0);
			params.add((String)txnData.get(2));  // apiStatus
			paramTypes.add(0);
			params.add((String)txnData.get(3));  // error
			paramTypes.add(0);
			params.add((String)txnData.get(4));  // errorDescription
			paramTypes.add(0);
			params.add((String)txnData.get(5));  // updatedBy
			paramTypes.add(0);
			params.add((String)txnData.get(6));  // updatedUlId
			paramTypes.add(0);
			params.add((String)txnData.get(7));  // mintId
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)txnData.get(0));
			}
			catch (Throwable t)
			{
				updateResult = -1;
				Logger.log("Error in updateMintStatusUpdate inner catch", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL,(String)txnData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateMintStatusUpdate", "TransFastInegrations.java", "TransFastInegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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

}
