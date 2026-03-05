package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;


public class WiseIntegrations implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public WiseIntegrations(){

		repository = new SQLRepository();
	}
	
	public String getUserRefreshToken(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		String result 					= "";

		StringBuffer selectRecordQry = new StringBuffer("select wiserefreshtoken from sender where groupId=? and  userId=?");

		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = ((String [])recordData.get(0))[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserRefreshToken", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, groupId);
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
	
	public String getUserWiseProfile(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		String result 					= "";

		StringBuffer selectRecordQry = new StringBuffer("select wiseprofileid,additionalInfo1 from sender where groupId=? and  userId=?");

		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = ((String [])recordData.get(0))[0] == null ? "" : ((String [])recordData.get(0))[0];
				
				if("".equals(result == null ? "" : result) && "SCB".equalsIgnoreCase(groupId))
					result = ((String [])recordData.get(0))[1] == null ? "" : ((String [])recordData.get(0))[1];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserWiseProfile", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, groupId);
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
	
	public String getWiseTransactionId(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		String result 					= "";

		StringBuffer selectRecordQry = new StringBuffer("select wisetransactiondid from transactions where sendGroupId =? and sendUserId = ? and rgtn = ?");

		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);
		
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = ((String [])recordData.get(0))[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getWiseTransactionId", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, groupId);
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
	
	public String getWiseReceiverId(String groupId, String userId,String nickName)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		String result 					= "";

		StringBuffer selectRecordQry = new StringBuffer("select wisereceiverid from Receiver a where groupId=? and userId=? and nickName=?");

		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);
		
		params.add(nickName);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = ((String [])recordData.get(0))[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getWiseReceiverId", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, groupId);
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
	
	public HashMap<String,String> getApiPropDetails(String groupId, String apiName)
	{
		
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
			Logger.log("Error in getApiPropDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, groupId);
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
	
	public int insertTxnWiseDetails(ArrayList insData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
	
		try
		{		
			insQry.append(" INSERT INTO txnWiseDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			loginId,						");//2
			insQry.append("			rgtn,							");//3
			insQry.append("			requestType,					");//4
			insQry.append("			wiseRequest,					");//5
			insQry.append("			sourceAmount,					");//6
			insQry.append("			createdBy,						");//7
			insQry.append("			createdDate 					");
			insQry.append("	) VALUES (	");	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//loginId 2
			insQry.append("		      ?,			    			");//rgtn 3
			insQry.append("		      ?,			    			");//requestType 4
			insQry.append("		      ?,							");//wiseRequest  5
			insQry.append("		      ?,							");//sourceAmount 6
			insQry.append("		      ?,							");//createdBy 7
			insQry.append("		 GETDATE() )	");//createdDate 
		
		
			
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //loginId
			paramTypes.add(0);
			params.add((String)insData.get(3)); //rgtn
			paramTypes.add(0);
			params.add((String)insData.get(4)); //requestType
			paramTypes.add(0);
			params.add((String)insData.get(5)); //wiseRequest
			paramTypes.add(0);
			params.add((String)insData.get(6)); //sourceAmount
			paramTypes.add(0);
			params.add((String)insData.get(1)); //createdBy
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "TXNWISEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "txnWiseId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTxnWiseDetails inner catch", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTxnWiseDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	public int updateTxnWiseDetails(ArrayList updData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		String apiName=(String)updData.get(6);
		
		try
		{
				updQry.append(" UPDATE	txnWiseDtls  SET			");
				
				if("WISEAPI_GENERATE_ACCESS_TOKEN".equals(apiName) || "WISEAPI_CLIENT_TOKEN".equals(apiName) || "WISEAPI_GET_USER_TOKEN".equals(apiName)  || "WISEAPI_GET_EXISTING_USER_TOKEN".equals(apiName))	
					updQry.append("			access_token		= ? ,		");//3
				else if("WISEAPI_CREATE_RECEPIENT".equals(apiName) || "WISEAPI_GET_RECEPIENT_INDV".equals(apiName))	
					updQry.append("			receiverId 			= ? ,		");//3	
				else if("WISEAPI_CREATE_QUOTE".equals(apiName) || "WISEAPI_UPDATE_QUOTE".equals(apiName))	
					updQry.append("			quotesId			= ? ,		");//3	
				else if("WISEAPI_CREATE_TRANSFER".equals(apiName) || "WISEAPI_CANCEL_TRANSACTION".equals(apiName)  || "WISEAPI_GET_TRANSACTION_STATUS".equals(apiName))	
					updQry.append("			transactionId		= ? ,		");//3
				else if("WISEAPI_CREATE_USER".equals(apiName))	
					updQry.append("			createuserid 		= ? ,		");//3
				else if("WISEAPI_CREATE_USER_PROFILE".equals(apiName))	
			    	updQry.append("			profileId   		= ? ,		");//3
				else if("WISEAPI_CREATE_CLAIM_ACCOUNT".equals(apiName))	
			    	updQry.append("			claimAccountCode  	= ? ,		");//3
				else if("WISEAPI_CREATE_USER_PROFILE_ADDRESS".equals(apiName))	
			    	updQry.append("			addressId  	= ? ,				");//3
				else
			    	updQry.append("			profileId		  	= ? ,		");//3
			    
				updQry.append("			wiseResponse			= ? ,		");//2
				
				if("WISEAPI_GET_USER_TOKEN".equals(apiName) || "WISEAPI_GET_EXISTING_USER_TOKEN".equals(apiName))	
					updQry.append("			refresh_token 		= ? ,		");//4
				else
					updQry.append("			wiseApiResStatus	= ? ,		");//4
				
				if("WISEAPI_CREATE_TRANSFER".equals(apiName))
					updQry.append("			quotesId 		= ? ,			");//5
				
				if("WISEAPI_CREATE_QUOTE".equals(apiName) || "WISEAPI_REVERSE_CREATE_QUOTE".equals(apiName) || "WISEAPI_GET_DELIVERY_ESTIMATE".equals(apiName))
				{	
					updQry.append("			estimatedDelivery	= ? ,		");//6
					updQry.append("			formattedEstimatedDelivery	= ? ,		");//6
				}
				
				if("WISEAPI_CREATE_RECEPIENT".equals(apiName))	
					updQry.append("			nickName	= ? ,		");//6
				
				updQry.append("			updatedBy			= ? ,		");//5
				updQry.append("			conversionRate		= ? ,		");//6
				updQry.append("			fee					= ? ,		");//7
				updQry.append("			updatedDate			= GETDATE() ");
				updQry.append(" WHERE	groupId				= ? 		");//0
				
				/*if("WISEAPI_CLIENT_TOKEN".equals(apiName) || "WISEAPI_CREATE_USER".equals(apiName) || "WISEAPI_GET_USER_TOKEN".equals(apiName) || "WISEAPI_CREATE_USER_PROFILE".equals(apiName)  || "WISEAPI_CREATE_USER_PROFILE_ADDRESS".equals(apiName) || "WISEAPI_CREATE_CLAIM_ACCOUNT".equals(apiName) || "WISEAPI_CREATE_IDENTIFICATION_DOCUMENT".equals(apiName))
					updQry.append(" 	AND	loginId			= ? 	    ");//5
				else
					updQry.append(" 	AND	userId			= ? 	    ");//5*/
				
				updQry.append(" 	AND	txnWiseId			= ? 	    ");//1

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)updData.get(3)); //quotesId or createuserid or receverid or access_token
				paramTypes.add(0);
				params.add((String)updData.get(2)); //wiseResponse
				paramTypes.add(0);
				params.add((String)updData.get(4)); //status or referesh_token
				paramTypes.add(0);
				
				if("WISEAPI_CREATE_TRANSFER".equals(apiName))
				{
					params.add((String)updData.get(9)); //quotesId
					paramTypes.add(0);
				}
				
				if("WISEAPI_CREATE_QUOTE".equals(apiName) || "WISEAPI_REVERSE_CREATE_QUOTE".equals(apiName) || "WISEAPI_GET_DELIVERY_ESTIMATE".equals(apiName))
				{
					params.add((String)updData.get(9)); //estimatedDelivery
					paramTypes.add(0);
					params.add((String)updData.get(10)); //formattedEstimatedDelivery
					paramTypes.add(0);
				}
				
				if("WISEAPI_CREATE_RECEPIENT".equals(apiName))
				{
					params.add((String)updData.get(9)); //nickName
					paramTypes.add(0);
				}
				
				params.add((String)updData.get(5)); //updatedBy
				paramTypes.add(0);
				params.add((String)updData.get(7)); //conversionRate
				paramTypes.add(0);
				params.add((String)updData.get(8)); //fee
				paramTypes.add(0);
				params.add((String)updData.get(0)); //groupId
				paramTypes.add(0);
				//params.add((String)updData.get(5)); //userId
				//paramTypes.add(0);
				params.add((String)updData.get(1)); //txnWiseId
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)updData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateTxnWiseDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnWiseDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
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
	
	public int updateSenderProfileId(ArrayList updData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)updData.get(0));
		
		try
		{
			if("kyc".equalsIgnoreCase((String)updData.get(3) == null ? "" : (String)updData.get(3)))
			{
				updQry.append(" UPDATE	sender  SET					");
				updQry.append("			additionalInfo1	= ?			");//2
				updQry.append(" WHERE	groupId			= ? 		");//0
				updQry.append(" 	AND	userId			= ? 	    ");//1

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)updData.get(2)); //wiseprofileid
				paramTypes.add(0);
				params.add((String)updData.get(0)); //groupId
				paramTypes.add(0);
				params.add((String)updData.get(1)); //userId
				paramTypes.add(0);
			}
			else if("refreshToken".equalsIgnoreCase((String)updData.get(3) == null ? "" : (String)updData.get(3)))
			{
				updQry.append(" UPDATE	sender  SET					");
				updQry.append("			wiserefreshtoken= ?			");//2
				updQry.append(" WHERE	groupId			= ? 		");//0
				updQry.append(" 	AND	userId			= ? 	    ");//1

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)updData.get(2)); //wiserefreshtoken
				paramTypes.add(0);
				params.add((String)updData.get(0)); //groupId
				paramTypes.add(0);
				params.add((String)updData.get(1)); //userId
				paramTypes.add(0);
			}
			else if("wiseAccessToken".equalsIgnoreCase((String)updData.get(3) == null ? "" : (String)updData.get(3)))
			{
				updQry.append(" UPDATE	sender  SET					");
				updQry.append("			wiseAccessToken= ?			");//2
				updQry.append(" WHERE	groupId			= ? 		");//0
				updQry.append(" 	AND	userId			= ? 	    ");//1

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)updData.get(2)); //wiserefreshtoken
				paramTypes.add(0);
				params.add((String)updData.get(0)); //groupId
				paramTypes.add(0);
				params.add((String)updData.get(1)); //userId
				paramTypes.add(0);
			}
			else
			{
				updQry.append(" UPDATE	sender  SET			");
				updQry.append("			wiseprofileid		= ? ,		");//2
				updQry.append("			wiserefreshtoken	= ? ,		");//3			
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ " ");
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)updData.get(2)); //wiseprofileid
				paramTypes.add(0);
				params.add((String)updData.get(3)); //wiserefreshtoken
				paramTypes.add(0);	
				params.add((String)updData.get(1)); //updatedBy
				paramTypes.add(0);
				params.add((String)updData.get(0)); //groupId
				paramTypes.add(0);
				params.add((String)updData.get(1)); //userId
				paramTypes.add(0);
			}
		
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)updData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateSenderProfileId", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSenderProfileId", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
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
	
	public int updateSenderRegistrationCode(ArrayList updData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = repository.getCurrentDatetime((String)updData.get(0));
		
		try
		{
				updQry.append(" UPDATE	sender  SET			");
				updQry.append("			ifrRegistrationCode	= ? ,		");//2
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ " ");
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	(ifrRegistrationCode is null or ifrRegistrationCode='')      ");
				

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)updData.get(2)); //ifrRegistrationCode
				paramTypes.add(0);
				params.add((String)updData.get(1)); //updatedBy
				paramTypes.add(0);
				params.add((String)updData.get(0)); //groupId
				paramTypes.add(0);
				params.add((String)updData.get(1)); //userId
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)updData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateSenderRegistrationCode", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSenderRegistrationCode", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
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
	
	public int updateReceiverWiseId(ArrayList updData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)updData.get(0));
		
		try
		{
				updQry.append(" UPDATE	Receiver  SET			");
				updQry.append("			wisereceiverid		= ? ,		");//3
				updQry.append("			wiseUpdateRequired	= ? ,		");//4
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ " ");
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	nickName			= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)updData.get(3)); //wisereceiverid
				paramTypes.add(0);
				params.add(updData.size() > 4 ? (String) updData.get(4) : "N"); // wiseUpdateRequired
				paramTypes.add(0);
				params.add((String)updData.get(1)); //updatedBy
				paramTypes.add(0);
				params.add((String)updData.get(0)); //groupId
				paramTypes.add(0);
				params.add((String)updData.get(1)); //userId
				paramTypes.add(0);
				params.add(((String)updData.get(2)).toUpperCase()); //nickName
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)updData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateReceiverWiseId", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateReceiverWiseId", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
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
	
	public int updateWiseTransactionId(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		try
		{
				updQry.append(" UPDATE	Transactions  SET			");
				updQry.append("			wisetransactiondid	= ?, 		");//3
				updQry.append("			quoteDetails	= ?, 			");//5
				 
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					updQry.append("			EXPDELIVERYDATE_TZ	= TO_UTC_TIMESTAMP_TZ(?) ,		"); // 6
				else
					updQry.append("			EXPDELIVERYDATE_TZ	= CONVERT(DATETIME, ? ,120),	"); // 6
				
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					updQry.append("			BOOKINGDATE_TZ		= TO_TIMESTAMP_TZ(?, 'yyyy-MM-dd HH24:MI:SS') ,	"); // 4
				else
					updQry.append("			BOOKINGDATE_TZ		= CONVERT(DATETIME, ? ,120),	"); // 4
				
				updQry.append("			partnerRefData	= ? 			");//7
				
				updQry.append(" WHERE	sendgroupId			= ? 		");//0
				updQry.append(" 	AND	senduserId			= ? 	    ");//1
				updQry.append(" 	AND	rgtn				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)txnData.get(3)); //wisetransactiondid
				paramTypes.add(0);
				params.add((String)txnData.get(5)); //quoteDetails
				paramTypes.add(0);
				params.add((String)txnData.get(6)); //estimatedDelivery
				paramTypes.add(0);
				params.add((String)txnData.get(4)); //wise created date
				paramTypes.add(0);
				params.add((String)txnData.get(7)); //FormattedestimatedDelivery
				paramTypes.add(0);
				params.add((String)txnData.get(0)); //sendgroupId
				paramTypes.add(0);
				params.add((String)txnData.get(1)); //senduserId
				paramTypes.add(0);
				params.add((String)txnData.get(2)); //rgtn
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateWiseTransactionId", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)txnData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateWiseTransactionId", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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

	public ArrayList getWiseDetails(String groupId, String userId) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{					
			query.append(" SELECT                        			");
			query.append("		b.loginId,			 				");//0
			query.append("		a.wiseprofileid,		 			");//1
			query.append("		a.additionalInfo1,	 				");//2
			query.append("		a.ifrRegistrationCode,	 			");//3
			query.append("		a.countryCode	 					");//4
			query.append(" FROM							 			");
			query.append("		Sender a, UserMaster b 				");
			query.append(" WHERE					     			");
			query.append("		a.groupId		= ?	    			");
			query.append("	AND	a.userId		= ?	    			");
			query.append("	AND	a.groupId		= b.groupId		    ");
			query.append("	AND	a.userId		= b.userId	        ");

			params.add(groupId.toUpperCase());
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getWiseDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	
	public int updateTransactionStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		try
		{
			updQry.append(" UPDATE transactionstatusdetails 	");
			updQry.append("		set statusCode=?,				");	//0
			updQry.append("		subStatusCode=?,				");	//1
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
				updQry.append(" updatedDate=localtimestamp,		");//2
			else 
				updQry.append(" updatedDate=GETDATE(),			");	//2
			
			updQry.append("		updatedBy='-7'				");	//3
			updQry.append("		where rgtn=?					");	//4
			
			if("AU".equals((String)txnData.get(0)))
				updQry.append("	AND statusCode != ?			");	//4
			

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)txnData.get(1)); //statusCode
				paramTypes.add(0);
				params.add((String)txnData.get(2)); //substatusCode
				paramTypes.add(0);
				params.add((String)txnData.get(3)); //rgtn
				paramTypes.add(0);
				
				if("AU".equals((String)txnData.get(0)))
				{
					params.add((String)txnData.get(1)); //statusCode
					paramTypes.add(0);
				}
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateTransactionStatus", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)txnData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateTransactionStatusAU(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		boolean statusFlag = getSuccessStatus(txnData);
		
		try
		{
			updQry.append(" UPDATE transactionstatusdetails set 	");
			
			if(statusFlag)
			{
				updQry.append("		 statusCode= '203',				");	//0
			}
			else
			{
				updQry.append("		 statusCode=?,				");	//0
			}
			updQry.append("		subStatusCode=?,				");	//1
						
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
				updQry.append(" updatedDate=localtimestamp,		");//2
			else 
				updQry.append(" updatedDate=GETDATE(),			");	//2
			
			updQry.append("		updatedBy='SYSTEM_DAEMON'				");	//3
			updQry.append("		where rgtn=?					");	//4
			
			if(statusFlag)
			{
				updQry.append("	AND statusCode IN ('190','192','107')	");
			}	
			else if(((String)txnData.get(1)).equals("107"))
			{
				updQry.append("	AND statusCode IN ('190','192')	");
			}	
			else if(((String)txnData.get(1)).equals("190"))
			{
				updQry.append("	AND statusCode IN ('190','192')	");
			}
			else if(((String)txnData.get(1)).equals("301"))	
			{
				
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0)))) {
				    updQry.append(" AND localtimestamp > updatedDate + INTERVAL '5' HOUR "); // Oracle
				} 
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0)))) {
				    updQry.append(" AND CURRENT_TIMESTAMP > updatedDate + INTERVAL '5 HOUR' "); // PostgreSQL
				} 
				else {
				    updQry.append(" AND GETDATE() > DATEADD(HOUR, 5, updatedDate) "); // SQL Server
				}

				
				updQry.append("	AND statusCode IN ('190','192','107')		");
			}
			
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				if(!statusFlag)
				{
					params.add((String)txnData.get(1)); //statusCode
					paramTypes.add(0);
				}
				
				params.add((String)txnData.get(2)); //substatusCode
				paramTypes.add(0);
				params.add((String)txnData.get(3)); //rgtn
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
					Logger.log(" statusFlag : " + statusFlag + "\n updateTransactionStatusAU updQry : "+updQry+ "\n params : "+params + "\n updateResult : " + updateResult, "WiseIntegrations.java", "WiseIntegrations", null, Logger.INFO, (String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateTransactionStatusAU", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)txnData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatusAU", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int closeDocumentUploadRequest(ArrayList updTxnData) 
	{
		ArrayList<Object> params	  = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry		  = new StringBuffer();
		ArrayList result 			  = new ArrayList();
		int updateResult = -1;
		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)updTxnData.get(0));
		
			try
			{		
				updQry.append(" UPDATE txnExtraInfo SET			");
				updQry.append("		isTaskDoneFlag	= 'F',	"); // isTaskDoneFlag 
				updQry.append("		updatedBy		= ?,	"); // updatedBy 
				updQry.append("		updatedDate		= " + currentdatetime + " ");
				updQry.append(" WHERE 						"); 
				updQry.append("		groupId			= ?		"); 
				updQry.append(" AND	rgtn			= ?	 	"); 
				updQry.append(" AND	isTaskDoneFlag='N'		"); 
				
				params.add((String)updTxnData.get(4));		// updatedBy (createdBy)
				paramTypes.add(0);
				params.add((String)updTxnData.get(0));		// groupId
				paramTypes.add(0);
				params.add((String)updTxnData.get(3));		// rgtn 
				paramTypes.add(0);
				
				Logger.log("closeDocumentUploadRequest update query"+updQry+" params " +params, "WiseIntegrations.java", "txnUploadExtraDocAU2Action", null, Logger.INFO);

				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)updTxnData.get(0));
			
			}
			catch(Throwable t)
			{
				Logger.log("Error in closeDocumentUploadRequest update", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)updTxnData.get(0));
				updateResult = -1;
			}
			finally 
			{
				params = null;
				paramTypes = null;
				updQry=null;
			}

		return updateResult;
	}
	
	public int updateTransactionStatusOEQ(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		boolean statusFlag = getSuccessStatus(txnData);
		
		try
		{
			updQry.append(" UPDATE transactionstatusdetails set 	");
			
			if(statusFlag)
			{
				updQry.append("		 statusCode= '203',				");	//0
			}
			else
			{
				updQry.append("		 statusCode=?,				");	//0
			}
			updQry.append("		subStatusCode=?,				");	//1
						
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
				updQry.append(" updatedDate=localtimestamp,		");//2
			else 
				updQry.append(" updatedDate=GETDATE(),			");	//2
			
			updQry.append("		updatedBy='SYSTEM_DAEMON'				");	//3
			updQry.append("		where rgtn=?					");	//4
			
			if(statusFlag)
			{
				updQry.append("	AND statusCode IN ('190','192','107')	");
			}	
			else if(((String)txnData.get(1)).equals("107"))
			{
				updQry.append("	AND statusCode IN ('190','192')	");
			}	
			else if(((String)txnData.get(1)).equals("190"))
			{
				updQry.append("	AND statusCode IN ('190','192')	");
			}
			else if(((String)txnData.get(1)).equals("301"))	
			{
				
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0)))) {
				    updQry.append(" AND localtimestamp > updatedDate + INTERVAL '5' HOUR "); // Oracle
				} 
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0)))) {
				    updQry.append(" AND CURRENT_TIMESTAMP > updatedDate + INTERVAL '5 HOUR' "); // PostgreSQL
				} 
				else {
				    updQry.append(" AND GETDATE() > DATEADD(HOUR, 5, updatedDate) "); // SQL Server
				}
				
				updQry.append("	AND statusCode IN ('190','192','107')		");
			}
			
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				if(!statusFlag)
				{
					params.add((String)txnData.get(1)); //statusCode
					paramTypes.add(0);
				}
				
				params.add((String)txnData.get(2)); //substatusCode
				paramTypes.add(0);
				params.add((String)txnData.get(3)); //rgtn
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
					Logger.log(" statusFlag : " + statusFlag + "\n updateTransactionStatusAU updQry : "+updQry+ "\n params : "+params + "\n updateResult : " + updateResult, "WiseIntegrations.java", "WiseIntegrations", null, Logger.INFO, (String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateTransactionStatusAU", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)txnData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatusAU", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public boolean getSuccessStatus(ArrayList statusdata) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		boolean statusData = false;
		
		try
		{					
			query.append(" SELECT                        			");
			query.append("		a.rgtn,			 					");//0
			query.append("		a.statusCode			 			");//1
			query.append(" FROM							 			");
			query.append("		TransactionStatusDetails a 			");
			query.append(" WHERE					     			");
			query.append("		a.rgtn			= ?	    			");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)statusdata.get(0)))) {
			    query.append(" AND a.updatedDate + INTERVAL '5' HOUR < localtimestamp "); // Oracle
			} 
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)statusdata.get(0)))) {
			    query.append(" AND a.updatedDate + INTERVAL '5 HOUR' < CURRENT_TIMESTAMP "); // PostgreSQL
			} 
			else {
			    query.append(" AND GETDATE() > DATEADD(HOUR, 5, a.updatedDate) "); // SQL Server
			}

			
			query.append("	AND a.statusCode = '107'		    		");

			params.add((String)statusdata.get(3)); //rgtn
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, (String)statusdata.get(0));
			Logger.log(" getSuccessStatus updQry : "+query+ "\n params : "+params + "\n result : " + result.size(), "WiseIntegrations.java", "WiseIntegrations", null, Logger.INFO, (String)statusdata.get(0));

			
			if(result != null && result.size() > 0)
			{
				statusData = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSuccessStatus", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)statusdata.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return statusData;
	}
	
	public int updateTransactionViAmericaDetails(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		try
		{
			updQry.append(" UPDATE transactions 			");
			updQry.append("		set viaTransactionUuid=?,	");	//0
			updQry.append("		viaTransactionId=?,			");	//1
			updQry.append("		viaFolioId=?				");	//2
			updQry.append("		where rgtn=?				");	//4
			

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)txnData.get(1)); //viaTransactionUuid
				paramTypes.add(0);
				params.add((String)txnData.get(2)); //viaTransactionId
				paramTypes.add(0);
				params.add((String)txnData.get(3)); //viaFolioId
				paramTypes.add(0);
				params.add((String)txnData.get(4)); //rgtn
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateTransactionViAmericaDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)txnData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionViAmericaDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public String getUserAccessToken(String groupId, String userId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		ArrayList recordData = new ArrayList();
		String result = "";
		StringBuffer selectRecordQry = null;
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			selectRecordQry = new StringBuffer("select wiseAccessToken from sender where groupId=? and  userId=? AND  localtimestamp < (wiseAccessTokenValidTill - interval '300' second)");  
		//StringBuffer selectRecordQry = new StringBuffer("select wiseAccessToken from sender where groupId=? and  userId=? AND  localtimestamp between wiseAccessTokenValidTill and (wiseAccessTokenValidTill + interval '300' second)");
		}
		else
		{
			selectRecordQry = new StringBuffer("select wiseAccessToken from sender where groupId=? and userId=? AND GETDATE() < DATEADD(SECOND, -300, wiseAccessTokenValidTill)"); 
		}
		
		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);

		try {
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);

			if (recordData != null && recordData.size() > 0) {
				result = ((String[]) recordData.get(0))[0];
			}
		} catch (Throwable t) {
			Logger.log("Error in getUserAccessToken", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, groupId);
			recordData = null;
		} finally {
			params = null;
			paramTypes = null;
			recordData = null;
			selectRecordQry = null;
		}

		return result;
	}
	
	public int updateSenderAccessToken(ArrayList updData) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = repository.getCurrentDatetime((String) updData.get(0));

		try {
			// consider token valid before 10 mins
			updQry.append(" UPDATE	sender  SET						");
			updQry.append("			wiseAccessToken		= ? ,		");// 2
//			updQry.append("			wiseAccessTokenValidTill = (sysdate + ?/86400),	");// 3 -- adding seconds to timestamp
						
			if(!"".equals(((String) updData.get(0) == null ? "" : (String) updData.get(0)).trim()) && !(((String) updData.get(0) == null ? "" : (String) updData.get(0)).trim().matches("\\d+")))  //if the value is not integer
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)updData.get(0))))
					updQry.append(" wiseAccessTokenValidTill = TO_CHAR(FROM_TZ(CAST(? AS TIMESTAMP),'UTC') AT TIME ZONE 'Asia/Kolkata','YYYY-MM-DD HH24:MI:SS.FF3'), ");					
				else
					updQry.append(" wiseAccessTokenValidTill = FORMAT(CAST(? AS datetimeoffset) AT TIME ZONE 'UTC' AT TIME ZONE 'India Standard Time', 'yyyy-MM-dd HH:mm:ss.fff'), ");		    
			}
			else
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)updData.get(0)))) {
				    updQry.append(" wiseAccessTokenValidTill = (localtimestamp + INTERVAL '")
				          .append((String) updData.get(3))
				          .append("' SECOND), ");
				} 
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)updData.get(0)))) {
				    updQry.append(" wiseAccessTokenValidTill = (CURRENT_TIMESTAMP + INTERVAL '")
				          .append((String) updData.get(3))
				          .append(" SECOND'), ");
				} 			 
				else 
				{
					updQry.append(" wiseAccessTokenValidTill = DATEADD(SECOND, ")
					.append(Integer.parseInt((String) updData.get(3)))
					.append(", GETDATE()), ");
				}
			}
			
			updQry.append("			updatedBy			= ? ,		");// 1
			updQry.append("			updatedDate			= " + currentdatetime + " ");
			updQry.append(" WHERE	groupId				= ? 		");// 0
			updQry.append(" 	AND	userId				= ? 	    ");// 1

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add((String) updData.get(2)); // wiseAccessToken
			paramTypes.add(0);
			
			if(!"".equals(((String) updData.get(0) == null ? "" : (String) updData.get(0)).trim()) && !(((String) updData.get(0) == null ? "" : (String) updData.get(0)).trim().matches("\\d+"))) 
			{
				params.add((String) updData.get(3)); // wiseAccessTokenValidTill
				paramTypes.add(0);
			}
			
			params.add((String) updData.get(1)); // updatedBy
			paramTypes.add(0);
			params.add((String) updData.get(0)); // groupId
			paramTypes.add(0);
			params.add((String) updData.get(1)); // userId
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) updData.get(0));
			} catch (Throwable t) {
				Logger.log("Error in updateSenderAccessToken inner", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String) updData.get(0));
				updateResult = -1;
			}

		} catch (Throwable t) {
			Logger.log("Error in updateSenderAccessToken outer", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String) updData.get(0));
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}
	
	public int updateSenderWiseAddressId(ArrayList updData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)updData.get(0));
		
		try
		{
				updQry.append(" UPDATE	sender  SET			");
				updQry.append("			wiseAddressId		= ? ,		");//2
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ " ");
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)updData.get(2)); //wiseprofileid
				paramTypes.add(0);
				params.add((String)updData.get(1)); //updatedBy
				paramTypes.add(0);
				params.add((String)updData.get(0)); //groupId
				paramTypes.add(0);
				params.add((String)updData.get(1)); //userId
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)updData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateSenderWiseAddressId", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSenderWiseAddressId", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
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
	
	public ArrayList getWiseReceiverIdList(String groupId, String userId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		try {
			query.append("SELECT WISERECEIVERID FROM RECEIVER WHERE groupId= ? AND userId = ?");

			params.add(groupId.toString());
			paramTypes.add(0);
			params.add(userId.toString());
			paramTypes.add(0);

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getWiseReceiverIdList", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, groupId);
		}
		return result;
	}
	
	public int syncSenderProfileDetails(ArrayList updData) {

		ArrayList<String> quries = new ArrayList<>();
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();

		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) updData.get(0));

		try {
			updQry.append(" UPDATE	SENDER  SET						");
			if (updData.get(7) != null && !"".equals((String) updData.get(7))) {
				updQry.append("			firstName = ? ,				");// 7
			}
			if (updData.get(8) != null && !"".equals((String) updData.get(8))) {
				updQry.append("			lastName	= ? ,			");// 8
			}
			if (updData.get(9) != null && !"".equals((String) updData.get(9))) {
				updQry.append("			occupation	= ? ,			");// 9
			}
			if (updData.get(10) != null && !"".equals((String) updData.get(10))) {
				updQry.append("			city		= ? ,			");// 10
			}
			if (updData.get(11) != null && !"".equals((String) updData.get(11))) {
				updQry.append("			zip			= ? ,			");// 11
			}
			if (updData.get(12) != null && !"".equals((String) updData.get(12))) {
				updQry.append("			state		= ? ,			");// 12
			}
			if (updData.get(13) != null && !"".equals((String) updData.get(13))) {
				updQry.append("			address1		= ? ,		");// 13
			}
			if (updData.get(14) != null && !"".equals((String) updData.get(14))) {
				updQry.append("			mobile		= ? ,			");// 14
			}

			updQry.append("			updatedBy			= ? ,		");// 1
			updQry.append("			updatedDate			=" + currentdatetime + " ");
			updQry.append(" WHERE	groupId				= ? 		");// 0
			updQry.append(" AND		userId				= ? 	    ");// 1

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();

			if (updData.get(7) != null && !"".equals((String) updData.get(7))) {
				params.add(encDec.encryptDE((String) updData.get(7)));
				paramTypes.add(0);// 7
			}
			if (updData.get(8) != null && !"".equals((String) updData.get(8))) {
				params.add(encDec.encryptDE((String) updData.get(8)));
				paramTypes.add(0);// 8
			}
			if (updData.get(9) != null && !"".equals((String) updData.get(9))) {
				params.add((String) updData.get(9));
				paramTypes.add(0);// 9
			}
			if (updData.get(10) != null && !"".equals((String) updData.get(10))) {
				params.add((String) updData.get(10));
				paramTypes.add(0);// 10
			}
			if (updData.get(11) != null && !"".equals((String) updData.get(11))) {
				params.add((String) updData.get(11));
				paramTypes.add(0);// 11
			}
			if (updData.get(12) != null && !"".equals((String) updData.get(12))) {
				params.add((String) updData.get(12));
				paramTypes.add(0);// 12
			}
			if (updData.get(13) != null && !"".equals((String) updData.get(13))) {
				params.add(encDec.encryptDE((String) updData.get(13)));
				paramTypes.add(0);// 13
			}
			if (updData.get(14) != null && !"".equals((String) updData.get(14))) {
				params.add(encDec.encryptDE((String) updData.get(14)));
				paramTypes.add(0);// 14
			}

			params.add((String) updData.get(1)); // updatedBy
			paramTypes.add(0);
			params.add((String) updData.get(0)); // groupId
			paramTypes.add(0);
			params.add((String) updData.get(1)); // userId
			paramTypes.add(0);

			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			if (updData.get(7) != null || updData.get(8) != null || updData.get(14) != null || updData.get(15) != null) {

				updQry = new StringBuffer();
				updQry.append(" UPDATE	UserMaster  SET			");
				if (updData.get(7) != null) {
					updQry.append("			firstName = ? ,				");// 7
				}
				if (updData.get(8) != null) {
					updQry.append("			lastName	= ? ,			");// 8
				}
				if (updData.get(14) != null) {
					updQry.append("			mobile		= ? ,			");// 14
				}
				if (updData.get(15) != null) {
					updQry.append("			dob			= ? ,			");// 15
				}
				updQry.append("		updatedBy	= ?,			");
				updQry.append("		updatedUlId	= ?,			");
				updQry.append("		updatedDate	= " + currentdatetime + "		");
				updQry.append(" WHERE							");
				updQry.append("			groupId	= ?				");
				updQry.append(" AND		userId	= ?				");
				updQry.append(" AND isDeleted = 'N'				");

				params = new ArrayList<>();
				paramTypes = new ArrayList<>();
				if (updData.get(7) != null) {
					params.add(encDec.encryptDE((String) updData.get(7)));
					paramTypes.add(0);// 7
				}
				if (updData.get(8) != null) {
					params.add(encDec.encryptDE((String) updData.get(8)));
					paramTypes.add(0);// 8
				}
				if (updData.get(14) != null) {
					params.add(encDec.encryptDE((String) updData.get(14)));
					paramTypes.add(0);// 14
				}
				if (updData.get(15) != null) {
					params.add(encDec.encryptDE((String) updData.get(15)));
					paramTypes.add(0);// 15
				}

				params.add((String) updData.get(1));
				paramTypes.add(0);// updatedBy
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add(((String) updData.get(0)).toUpperCase());
				paramTypes.add(0);
				params.add((String) updData.get(1));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);
				quries.add(updQry.toString());

			}

			updateResult = repository.executeBatch(quries, paramsList, paramTypesList, ((String) updData.get(0)).toUpperCase());

		} catch (Throwable t) {
			Logger.log("Error in syncSenderProfileDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String) updData.get(0));
			updateResult = -1;
		}

		return updateResult;
	}
	
	public int updateWiseExistingUserStatus(ArrayList updData) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) updData.get(0));

		try {
			updQry.append(" UPDATE	sender  SET						");
			updQry.append("			wiseExistingUser	= ? ,		");// 2
			updQry.append("			updatedBy			= ? ,		");// 1
			updQry.append("			updatedDate			=" + currentdatetime + " ");
			updQry.append(" WHERE	groupId				= ? 		");// 0
			updQry.append(" 	AND	userId				= ? 	    ");// 1
			updQry.append(" 	AND	wiseExistingUser IS NULL 	    ");

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add((String) updData.get(3)); // wiseExistingUser
			paramTypes.add(0);
			params.add((String) updData.get(1)); // updatedBy
			paramTypes.add(0);
			params.add((String) updData.get(0)); // groupId
			paramTypes.add(0);
			params.add((String) updData.get(1)); // userId
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) updData.get(0));
			} catch (Throwable t) {
				Logger.log("Error in updateWiseExistingUserStatus", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String) updData.get(0));
				updateResult = -1;
			}

		} catch (Throwable t) {
			Logger.log("Error in updateWiseExistingUserStatus", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String) updData.get(0));
			updateResult = -1;
		}

		return updateResult;
	}
	
	public String getWiseExistingUserStatus(String groupId, String userId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		ArrayList recordData = new ArrayList();
		String result = "";

		StringBuffer selectRecordQry = new StringBuffer("select wiseExistingUser from sender where groupId=? and  userId=?");
		
		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);

		try {
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);

			if (recordData != null && recordData.size() > 0) {
				result = ((String[]) recordData.get(0))[0];
			}
		} catch (Throwable t) {
			Logger.log("Error in getUserAccessToken", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, groupId);
			recordData = null;
		} finally {
			params = null;
			paramTypes = null;
			recordData = null;
			selectRecordQry = null;
		}

		return result;
	}
	
	public String getRgtnForWiseTransactionId(String groupId, String userId, String wiseTxnId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		ArrayList recordData = new ArrayList();
		String result = "";

		StringBuffer selectRecordQry = new StringBuffer("select rgtn from transactions where sendGroupId =? and sendUserId = ? and wisetransactiondid = ?");

		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);

		params.add(wiseTxnId);
		paramTypes.add(0);

		try {
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);

			if (recordData != null && recordData.size() > 0) {
				result = ((String[]) recordData.get(0))[0];
			}
		} catch (Throwable t) {
			Logger.log("Error in getRgtnForWiseTransactionId", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, groupId);
			recordData = null;
		}

		return result;
	}

	public int insertWebhookDetails(ArrayList<String> insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO wiseWebhookDetails (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			webhookName,					");//3
			insQry.append("			request,						");//4
			insQry.append("			createdUlId,					");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdDate 					");//7
			insQry.append("	) VALUES (								");	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//webhookName 3
			insQry.append("		      ?,			    			");//request 4
			insQry.append("		      ?,							");//createdUlId  5
			insQry.append("		      ?,							");//createdBy 6
			insQry.append("		 " + currentdatetime +" )			");//createdDate 7
			
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)insData.get(4)); //webhookName
			paramTypes.add(0);
			params.add((String)insData.get(3)); //request
			paramTypes.add(0);
			params.add((String)insData.get(5)); //createdUlId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //createdBy
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "WID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "wid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertWebhookDetails inner catch", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertWebhookDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int updateWebhookDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
			updQry.append(" UPDATE wiseWebhookDetails SET	");
			updQry.append("		response	= ?,			");	//0
			updQry.append("		status		= ?,			");	//1
			updQry.append("		whId		= ?,			");	//2
			updQry.append("		updatedBy	= ?,			");	//3
			updQry.append("		updatedUlId = ?,			");	//4
			updQry.append("		updatedDate = " + currentdatetime +" "); //5
			updQry.append("	where wid = ?					");
			
			params.add((String)insData.get(7)); //response
			paramTypes.add(0);
			params.add((String)insData.get(8)); //status
			paramTypes.add(0);
			params.add((String)insData.get(9)); //whId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //updatedBy
			paramTypes.add(0);
			params.add((String)insData.get(5)); //updatedUlId
			paramTypes.add(0);
			params.add((String)insData.get(6)); //wid
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateWebhookDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateWebhookDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int insertWiseWebhookKycReview(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO wiseWebhookKycReview (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			rgtn,							");//3
			insQry.append("			request,						");//4
			insQry.append("			createdUlId,					");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdDate 					");//7
			insQry.append("	) VALUES (								");	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//rgtn 3
			insQry.append("		      ?,			    			");//request 4
			insQry.append("		      ?,							");//createdUlId  5
			insQry.append("		      ?,							");//createdBy 6
			insQry.append("		 " + currentdatetime +" )			");//createdDate 7
					
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)insData.get(4)); //rgtn
			paramTypes.add(0);
			params.add((String)insData.get(3)); //request
			paramTypes.add(0);
			params.add((String)insData.get(5)); //createdUlId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //createdBy
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "WID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "wid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertWebhookDetails inner catch", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertWebhookDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int updateWiseWebhookKycReview(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
			updQry.append(" UPDATE wiseWebhookKycReview SET	");
			updQry.append("		response	= ?,			");	//0
			updQry.append("		status		= ?,			");	//1
			updQry.append("		apiStatus	= ?,			");	//2
			updQry.append("		updatedBy	= ?,			");	//3
			updQry.append("		updatedUlId = ?,			");	//4
			updQry.append("		reviewId 	= ?,			");	//5
			updQry.append("		kycReviewCheckId 	= ?,	");	//6			
			updQry.append("		subscription_id 	= ?,	");	//6			
			updQry.append("		updatedDate = " + currentdatetime +" "); //7
			updQry.append("	where wid = ?					");
			
			params.add((String)insData.get(7)); //response
			paramTypes.add(0);
			params.add((String)insData.get(8)); //status
			paramTypes.add(0);
			params.add((String)insData.get(10)); //apiStatus
			paramTypes.add(0);
			params.add((String)insData.get(1)); //updatedBy
			paramTypes.add(0);
			params.add((String)insData.get(5)); //updatedUlId
			paramTypes.add(0);
			params.add((String)insData.get(9)); //reviewId
			paramTypes.add(0);
			params.add((String)insData.get(11)); //kycReviewCheckId
			paramTypes.add(0);
			params.add((String)insData.get(12)); //subscription_id
			paramTypes.add(0);
			params.add((String)insData.get(6)); //wid
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateWebhookDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateWebhookDetails", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public ArrayList getWebhookKycReviewDtls(ArrayList userData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();

		StringBuffer selectRecordQry = new StringBuffer("select reviewId from wiseWebhookKycReview where groupId = ? and userId = ? and rgtn = ?");
				
		params.add((String)userData.get(0)); //groupId
		paramTypes.add(0);
		params.add((String)userData.get(1)); //userId
		paramTypes.add(0);
		params.add((String)userData.get(2)); //rgtn
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)userData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getWebhookKycReviewDtls", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)userData.get(0));
			recordData = null;
		}
		finally
		{
			params           = null;
			paramTypes       = null;
			selectRecordQry  = null;
		}
		
		return recordData;
	}

	public ArrayList getWiseWebhookKycReview(ArrayList userData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry 	= null;
		
		if("wiseWebhookKycReview".equalsIgnoreCase(((String)userData.get(2) == null ? "" : (String)userData.get(2))))
			selectRecordQry = new StringBuffer("select groupId,userId,rgtn from wiseWebhookKycReview where groupId = ? and kycReviewCheckId = ? order by createddate desc");
		else if("userId".equalsIgnoreCase(((String)userData.get(2) == null ? "" : (String)userData.get(2))))		
			selectRecordQry = new StringBuffer("WITH CTE AS( SELECT a.groupId, a.userId, a.rgtn, a.requestType, a.apiStatus, a.reviewId,b.rateExpirationTime, a.updatedDate, a.kycReviewCheckId, b.wisetransactiondid,b.sendCountryCode,b.sendCurrencyCode,b.conversionRate,c.statusCode, RN = ROW_NUMBER()OVER(PARTITION BY a.groupId, a.userId, a.rgtn order by a.updatedDate desc) from wiseWebhookKycReview a left join Transactions b on a.groupId = b.sendGroupId and a.userid = b.sendUserId and a.rgtn = b.rgtn , TransactionStatusDetails c where a.groupId = ? and a.rgtn=c.rgtn and a.userId = ? and c.statusCode IN('101','152') and a.requesttype in('WEBHOOK_KYC_REVIEWS','KYC_REVIEW_CHECK','GET_KYC_REVIEW_ID') and a.Status='S' ) Select groupId, userId, rgtn,requestType, apiStatus, reviewId, updatedDate, kycReviewCheckId, wisetransactiondid,sendCountryCode,sendCurrencyCode,rateExpirationTime, conversionRate,statusCode FROM CTE WHERE RN = 1");		
		else if("sender".equalsIgnoreCase(((String)userData.get(2) == null ? "" : (String)userData.get(2))))
			selectRecordQry = new StringBuffer("select b.loginId,a.additionalInfo1,a.ifrRegistrationCode,a.address1,a.state,a.city,a.zip from Sender a, UserMaster b where a.groupId=b.groupId and a.userId=b.userId and a.groupId = ? and a.userId = ?");
		else if("webhookData".equalsIgnoreCase(((String)userData.get(2) == null ? "" : (String)userData.get(2))))
			selectRecordQry = new StringBuffer("select top 1 a.kycReviewCheckId,a.apiStatus ,b.additionalInfo1,b.ifrRegistrationCode, c.loginId, d.kycCount from wiseWebhookKycReview a, Sender b, UserMaster c, SenderKYCDetails d where a.userId=b.userId and a.groupid=b.groupId and a.userid=c.userId and a.groupid=c.groupId and d.userId=b.userId and d.groupid=b.groupId and a.groupId = ? and a.userid = ? and a.requestType in('WEBHOOK_KYC_REVIEWS') and a.status = 'S' and a.rgtn = ? order by a.createddate desc "); //= 'WEBHOOK_KYC_REVIEWS'
		else if("kycNoResponse".equalsIgnoreCase(((String)userData.get(2) == null ? "" : (String)userData.get(2))))
			selectRecordQry = new StringBuffer("select a.sendGroupId,a.sendUserId,a.rgtn,b.loginId,c.ifrRegistrationCode,d.statusCode,a.wisetransactiondid,d.workflowpage from Transactions a, UserMaster b, Sender c, TransactionStatusDetails d where a.sendGroupId = ? and  a.sendUserId = ? and a.sendUserId=b.userId and a.sendUserId = c.userId and a.sendGroupId = c.groupId and a.rgtn=d.rgtn and a.wisetransactiondid is not null and a.wisetransactiondid != '' and d.statusCode not in('301','203','302','304','307') order by a.bookingDate desc"); // and (d.workflowpage is  null or d.workflowpage = '')
		else
			selectRecordQry = new StringBuffer("select a.sendGroupId,a.sendUserId,a.rgtn,b.loginId,c.ifrRegistrationCode,d.statusCode from Transactions a, UserMaster b, Sender c, TransactionStatusDetails d where a.sendGroupId=? and a.wisetransactiondid = ? and a.sendUserId=b.userId and a.sendUserId = c.userId and a.sendGroupId = c.groupId and a.rgtn=d.rgtn order by a.bookingDate desc");
		 
		params.add((String)userData.get(0)); //groupId
		paramTypes.add(0);
		params.add((String)userData.get(1)); //kycReviewCheckId / wisetransactiondid
		paramTypes.add(0);
		
		if("webhookData".equalsIgnoreCase(((String)userData.get(2) == null ? "" : (String)userData.get(2))))
		{
			params.add((String)userData.get(3)); //rgtn
			paramTypes.add(0);
		}
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)userData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getWiseWebhookKycReview", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)userData.get(0));
			recordData = null;
		}
		finally
		{
			params           = null;
			paramTypes       = null;
			selectRecordQry  = null;
		}
		
		return recordData;
	}

	public int insertWiseWebhookTransferState(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO wiseWebhookTransferState (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			rgtn,							");//3
			insQry.append("			request,						");//4
			insQry.append("			createdUlId,					");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			response,						");//7
			insQry.append("			status,							");//8
			insQry.append("			apiStatus,						");//9
			insQry.append("			accountId,						");//10
			insQry.append("			subscription_id,				");//11
			insQry.append("			createdDate 					");//11
			insQry.append("	) VALUES (								");	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//rgtn 3
			insQry.append("		      ?,			    			");//request 4
			insQry.append("		      ?,							");//createdUlId  5
			insQry.append("		      ?,							");//createdBy 6
			insQry.append("		      ?,							");//response 7
			insQry.append("		      ?,							");//status 8
			insQry.append("		      ?,							");//apiStatus 9
			insQry.append("		      ?,							");//accountId 10
			insQry.append("		      ?,							");//subscription_id 11
			insQry.append("		 " + currentdatetime +" )			");//createdDate 12
					
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)insData.get(4)); //rgtn
			paramTypes.add(0);
			params.add((String)insData.get(3)); //request
			paramTypes.add(0);
			params.add((String)insData.get(5)); //createdUlId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)insData.get(6)); //response
			paramTypes.add(0);
			params.add((String)insData.get(7)); //status
			paramTypes.add(0);
			params.add((String)insData.get(8)); //apiStatus
			paramTypes.add(0);
			params.add((String)insData.get(9)); //accountId
			paramTypes.add(0);
			params.add((String)insData.get(10)); //subscription_id
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "WID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "wid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertWiseWebhookTransferState inner catch", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertWiseWebhookTransferState", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int insertWiseWebhookTransferSuspension(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO wiseWebhookTransferSuspension (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			rgtn,							");//3
			insQry.append("			request,						");//4
			insQry.append("			createdUlId,					");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			response,						");//7
			insQry.append("			status,							");//8
			insQry.append("			rate,							");//9
			insQry.append("			accountId,						");//10
			insQry.append("			subscription_id,				");//11
			insQry.append("			expired_rate,					");//12
			insQry.append("			expired_at,						");//13
			insQry.append("			createdDate 					");//14
			insQry.append("	) VALUES (								");	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//rgtn 3
			insQry.append("		      ?,			    			");//request 4
			insQry.append("		      ?,							");//createdUlId  5
			insQry.append("		      ?,							");//createdBy 6
			insQry.append("		      ?,							");//response 7
			insQry.append("		      ?,							");//status 8
			insQry.append("		      ?,							");//rate 9
			insQry.append("		      ?,							");//accountId 10
			insQry.append("		      ?,							");//subscription_id 11
			insQry.append("		      ?,							");//expired_rate 12
			insQry.append("		      ?,							");//expired_at 13
			insQry.append("		 " + currentdatetime +" )			");//createdDate 14
					
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)insData.get(4)); //rgtn
			paramTypes.add(0);
			params.add((String)insData.get(3)); //request
			paramTypes.add(0);
			params.add((String)insData.get(5)); //createdUlId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)insData.get(6)); //response
			paramTypes.add(0);
			params.add((String)insData.get(7)); //status
			paramTypes.add(0);
			params.add((String)insData.get(8)); //rate
			paramTypes.add(0);
			params.add((String)insData.get(9)); //accountId
			paramTypes.add(0);
			params.add((String)insData.get(10)); //subscription_id
			paramTypes.add(0);
			params.add((String)insData.get(11)); //expired_rate
			paramTypes.add(0);
			params.add((String)insData.get(12)); //expired_at
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "WID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "wid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertWiseWebhookTransferSuspension inner catch", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertWiseWebhookTransferSuspension", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int insertwebhookTransferSuspension(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{				
			insQry.append(" INSERT INTO wiseWebhookTransferSuspension (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			rgtn,							");//3
			insQry.append("			request,						");//4
			insQry.append("			createdUlId,					");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdDate 					");//7
			insQry.append("	) VALUES (								");	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//rgtn 3
			insQry.append("		      ?,			    			");//request 4
			insQry.append("		      ?,							");//createdUlId  5
			insQry.append("		      ?,							");//createdBy 6
			insQry.append("		 " + currentdatetime +" )			");//createdDate 7
				
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)insData.get(4)); //rgtn
			paramTypes.add(0);
			params.add((String)insData.get(3)); //request
			paramTypes.add(0);
			params.add((String)insData.get(5)); //createdUlId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //createdBy
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "WID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "wid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertwebhookTransferSuspension inner catch", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertwebhookTransferSuspension", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int updatewebhookTransferSuspension(ArrayList<String> insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
			updQry.append(" UPDATE wiseWebhookTransferSuspension SET	");
			updQry.append("		response	= ?,			");	//0
			updQry.append("		status		= ?,			");	//1
			updQry.append("		apiStatus	= ?,			");	//2
			updQry.append("		updatedBy	= ?,			");	//3
			updQry.append("		updatedUlId = ?,			");	//4
			updQry.append("		rate 		= ?,			");	//5
			updQry.append("		expired_rate = ?,			");	//6			
			updQry.append("		expired_at 	= ?,			");	//6			
			updQry.append("		updatedDate = " + currentdatetime +" "); //7
			updQry.append("	where wid = ?					");
			
			params.add((String)insData.get(7)); //response
			paramTypes.add(0);
			params.add((String)insData.get(8)); //status
			paramTypes.add(0);
			params.add((String)insData.get(9)); //apiStatus
			paramTypes.add(0);
			params.add((String)insData.get(1)); //updatedBy
			paramTypes.add(0);
			params.add((String)insData.get(5)); //updatedUlId
			paramTypes.add(0);
			params.add((String)insData.get(10)); //rate
			paramTypes.add(0);
			params.add((String)insData.get(11)); //expired_rate
			paramTypes.add(0);
			params.add((String)insData.get(12)); //expired_at
			paramTypes.add(0);
			params.add((String)insData.get(6)); //wid
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updatewebhookTransferSuspension", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updatewebhookTransferSuspension", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int insertwiseWebhookTransferPayoutFailure(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO wiseWebhookTransferPayoutFailure (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			rgtn,							");//3
			insQry.append("			request,						");//4
			insQry.append("			createdUlId,					");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			response,						");//7			
			insQry.append("			status,							");//8
			insQry.append("			failure_reason_code,			");//9
			insQry.append("			failure_description,			");//10
			insQry.append("			occurred_at,					");//11
			insQry.append("			subscription_id,				");//12
			insQry.append("			createdDate 					");//13
			insQry.append("	) VALUES (								");	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//rgtn 3
			insQry.append("		      ?,			    			");//request 4
			insQry.append("		      ?,							");//createdUlId  5
			insQry.append("		      ?,							");//createdBy 6
			insQry.append("		      ?,							");//response 7
			insQry.append("		      ?,							");//status 8
			insQry.append("		      ?,							");//failure_reason_code 9
			insQry.append("		      ?,							");//failure_description 10
			insQry.append("		      ?,							");//occurred_at 11
			insQry.append("		      ?,							");//subscription_id 12
			insQry.append("		 " + currentdatetime +" )			");//createdDate 13
					
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)insData.get(4)); //rgtn
			paramTypes.add(0);
			params.add((String)insData.get(3)); //request
			paramTypes.add(0);
			params.add((String)insData.get(5)); //createdUlId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)insData.get(6)); //response
			paramTypes.add(0);
			params.add((String)insData.get(7)); //status
			paramTypes.add(0);
			params.add((String)insData.get(8)); //failure_reason_code
			paramTypes.add(0);
			params.add((String)insData.get(9)); //failure_description
			paramTypes.add(0);
			params.add((String)insData.get(10)); //occurred_at
			paramTypes.add(0);
			params.add((String)insData.get(11)); //subscription_id
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "WID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "wid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertwiseWebhookTransferPayoutFailure inner catch", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertwiseWebhookTransferPayoutFailure", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int updateWiseInvoiceData(ArrayList insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
			updQry.append(" UPDATE wiseWebhookTransferState SET	");
			
			updQry.append("		processorName		= ?,			");	//0
			updQry.append("		deliveryMode		= ?,			");	//1
			updQry.append("		bankingPartnerReference	= ?,		");	//2
			updQry.append("		bankingPartnerName	= ?,			");	//3
			updQry.append("		mt103 				= ?,			");	//4		
			updQry.append("		updatedBy 			= ?,			");	//4		
			updQry.append("		updatedDate = " + currentdatetime +" "); //7
			updQry.append("	where wid = ?							");
			
			params.add((String)insData.get(2)); //processorName
			paramTypes.add(0);
			params.add((String)insData.get(3)); //deliveryMode
			paramTypes.add(0);
			params.add((String)insData.get(4)); //bankingPartnerReference
			paramTypes.add(0);
			params.add((String)insData.get(5)); //bankingPartnerName
			paramTypes.add(0);
			params.add((String)insData.get(6)); //mt103
			paramTypes.add(0);
			params.add((String)insData.get(7)); //updatedBy
			paramTypes.add(0);
			params.add((String)insData.get(1)); //wid
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateWiseInvoiceData", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateWiseInvoiceData", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int insertTxnStatusQueueWiseWebhook(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
			insQry.append(" INSERT INTO txnStatusQueueWiseWebhook (		");
			insQry.append("			groupId,						");//0
			insQry.append("			rgtn,							");//1
			insQry.append("			status,							");//2
			insQry.append("			currentStatus,					");//3
			insQry.append("			previousStatus,					");//4
			insQry.append("			isActive,						");//5
			insQry.append("			response,						");//6
			insQry.append("			occurred_at,					");//7
			insQry.append("			sent_at,						");//8
			insQry.append("			createdBy,						");//9
			insQry.append("			createdUlId, 					");//10
			insQry.append("			previousStateCode, 				");//11
			insQry.append("			createdDate 					");//12
			insQry.append("	) VALUES (								");	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//rgtn	 1
			insQry.append("		      ?,			    			");//status 2
			insQry.append("		      ?,			    			");//currentStatus 3
			insQry.append("		      ?,			    			");//previousStatus 4
			insQry.append("		      ?,							");//isActive  5
			insQry.append("		      ?,							");//response 6
			insQry.append("		      ?,							");//occurred_at 7
			insQry.append("		      ?,							");//sent_at 8
			insQry.append("		      ?,							");//createdBy 9
			insQry.append("		      ?,							");//createdUlId 10
			insQry.append("		      ?,							");//previousStateCode 11
			insQry.append("		 " + currentdatetime +" )			");//createdDate 12
					
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //rgtn
			paramTypes.add(0);
			params.add((String)insData.get(2)); //status
			paramTypes.add(0);
			params.add((String)insData.get(3)); //currentStatus
			paramTypes.add(0);
			params.add((String)insData.get(4)); //previousStatus
			paramTypes.add(0);
			params.add((String)insData.get(5)); //isActive
			paramTypes.add(0);
			params.add((String)insData.get(6)); //response
			paramTypes.add(0);
			params.add((String)insData.get(7)); //occurred_at
			paramTypes.add(0);
			params.add((String)insData.get(8)); //sent_at
			paramTypes.add(0);
			params.add((String)insData.get(9)); //createdBy
			paramTypes.add(0);
			params.add((String)insData.get(10)); //createdUlId
			paramTypes.add(0);
			params.add((String)insData.get(11)); //previousStateCode
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "WHID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "whId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTxnStatusQueueWiseWebhook inner catch", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTxnStatusQueueWiseWebhook", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public ArrayList getTxnStatusQueueWiseWebhook(ArrayList<String> insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String resultString 			= "";
		
		try
		{
			query.append(" SELECT                        			");
			query.append("		whId,			 					");//0
			query.append("		response			 				");//1
			query.append(" FROM							 			");
			query.append("		txnStatusQueueWiseWebhook			");
			query.append(" WHERE					     			");
			query.append("		groupId = ?	         				");
			query.append(" AND	rgtn 	= ?	         				");
			query.append(" AND	isActive = 'Y'	         			");
			query.append(" AND	upper(previousStateCode) = ?	    ");

			params.add((String)insData.get(0));
			paramTypes.add(0);
			params.add((String)insData.get(1));
			paramTypes.add(0);
			params.add((String)insData.get(2));
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, (String)insData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnStatusQueueWiseWebhook", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL,  (String)insData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}

	public int updateTxnStatusQueueWiseWebhook(ArrayList<String> insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
			updQry.append(" UPDATE txnStatusQueueWiseWebhook SET	");			
			updQry.append("		isActive		= 'N',				");	//0	
			updQry.append("		updatedBy 		= ?,				");	//1	
			updQry.append("		updatedDate = " + currentdatetime +" "); //2
			updQry.append("	where whId = ?							");
			
			params.add((String)insData.get(2)); //updatedBy
			paramTypes.add(0);
			params.add((String)insData.get(1)); //wid
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnStatusQueueWiseWebhook", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnStatusQueueWiseWebhook", "WiseIntegrations.java", "WiseIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
