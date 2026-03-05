package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.FircoTrust;
import com.api.remitGuru.component.util.FircosoftIndiaContinuityWrite;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class Integrations implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public Integrations(){

		repository = new SQLRepository();
	}
	
	public int insertIMPSData(ArrayList impsData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)impsData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnIMPSReqRespDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			nickName,						");//2
			insQry.append("			rgtn,							");//3
			insQry.append("			accountNo,						");//4
			insQry.append("			ifscCode,						");//5
			insQry.append("			amount,							");//6
			insQry.append("			requestType,					");//7
			insQry.append("			tranRefNo,						");//8
			insQry.append("			retailerCode,					");//9
			insQry.append("			apiRequest,						");//10
			insQry.append("			status,							");//11
			insQry.append("			isActive,						");//12
			insQry.append("			createdBy,						");//13
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//14		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//nickName 2
			insQry.append("		      ?,			    			");//rgtn 3
			insQry.append("		      ?,			    			");//accountNo	 4
			insQry.append("		      ?,							");//ifscCode	 5
			insQry.append("		      ?,							");//amount     6
			insQry.append("		      ?,							");//requestType	 7
			insQry.append("		      ?,							");//tranRefNo	 8
			insQry.append("		      ?,							");//retailerCode	 9
			insQry.append("		      ?,							");//apiRequest	 10
			insQry.append("		      ?,							");//status	 11
			insQry.append("		      ?,							");//isActive	 12
			insQry.append("		      ?,							");//createdBy	 13
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?)							");//createdUlId 14
		
			
			params.add((String)impsData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)impsData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)impsData.get(2)); //nickName
			paramTypes.add(0);
			params.add((String)impsData.get(3)); //rgtn
			paramTypes.add(0);
			params.add((String)impsData.get(4)); //accountNo
			paramTypes.add(0);
			params.add((String)impsData.get(5)); //ifscCode
			paramTypes.add(0);
			params.add((String)impsData.get(6)); //amount
			paramTypes.add(0);
			params.add((String)impsData.get(7)); //requestType
			paramTypes.add(0);
			params.add((String)impsData.get(8)); //tranRefNo
			paramTypes.add(0);
			params.add((String)impsData.get(9)); //retailerCode
			paramTypes.add(0);
			params.add((String)impsData.get(10)); //apiRequest
			paramTypes.add(0);
			params.add((String)impsData.get(11)); //status
			paramTypes.add(0);
			params.add((String)impsData.get(12)); //iaActive
			paramTypes.add(0);
			params.add((String)impsData.get(13)); //createdBy
			paramTypes.add(0);
			params.add((String)impsData.get(14)); //createdUlId
			paramTypes.add(0);
		
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)impsData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)impsData.get(0), new String [] { "IMPSID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)impsData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)impsData.get(0), new String [] { "impsId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)impsData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertIMPSData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)impsData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertIMPSData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	
	public int updateIMPSData(ArrayList impsData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)impsData.get(0));
		
		try
		{
				updQry.append(" UPDATE	TxnIMPSReqRespDtls  SET			");
				updQry.append("			apiResponse			= ? ,		");//3							
				updQry.append("			actCode				= ? ,		");//4
				updQry.append("			responseText		= ? ,		");//5
				updQry.append("			beneName			= ? ,		");//6
				updQry.append("			validationSummary	= ? ,		");//7
				updQry.append("			bankRRN				= ? ,		");//8
				updQry.append("			status				= ? ,		");//9
				updQry.append("			isActive			= ? ,		");//10
				updQry.append("			updatedBy			= ? ,		");//11
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//12
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	impsId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)impsData.get(3));
				paramTypes.add(0);
				params.add((String)impsData.get(4));
				paramTypes.add(0);
				params.add((String)impsData.get(5));
				paramTypes.add(0);
				params.add((String)impsData.get(6));
				paramTypes.add(0);
				params.add((String)impsData.get(7));
				paramTypes.add(0);
				params.add((String)impsData.get(8));
				paramTypes.add(0);
				params.add((String)impsData.get(9));
				paramTypes.add(0);
				params.add((String)impsData.get(10));
				paramTypes.add(0);
				params.add((String)impsData.get(11));
				paramTypes.add(0);
				params.add((String)impsData.get(12));
				paramTypes.add(0);
				params.add((String)impsData.get(0));
				paramTypes.add(0);
				params.add((String)impsData.get(1));
				paramTypes.add(0);
				params.add((String)impsData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)impsData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateIMPSData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateIMPSData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	
	public int insertCDCIData(ArrayList cdciData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnCDCIReqResDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			nickName,						");//2
			insQry.append("			rgtn,							");//3
			insQry.append("			requestType,					");//4
			insQry.append("			accountNo,						");//5
			insQry.append("			processingCode,					");//6
			insQry.append("			amount,							");//7
			insQry.append("			systemTraceAuditNumber,			");//8
			insQry.append("			functionCode,					");//9
			insQry.append("			acquiringInstitutionCode,		");//10
			insQry.append("			tranCurrencyCode,				");//11
			insQry.append("			bankId,							");//12
			insQry.append("			branchCode,						");//13
			insQry.append("			deliveryChannelId,				");//14
			insQry.append("			apiRequest,						");//15
			insQry.append("			status,							");//16
			insQry.append("			isActive,						");//17
			insQry.append("			createdBy,						");//18
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//19		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//nickName 2
			insQry.append("		      ?,			    			");//rgtn 3
			insQry.append("		      ?,			    			");//requestType	 4
			insQry.append("		      ?,							");//accountNo	 5
			insQry.append("		      ?,							");//processingCode     6
			insQry.append("		      ?,							");//amount	 7
			insQry.append("		      ?,							");//systemTraceAuditNumber	 8
			insQry.append("		      ?,							");//functionCode	 9
			insQry.append("		      ?,							");//acquiringInstitutionCode	 10
			insQry.append("		      ?,							");//tranCurrencyCode	 11
			insQry.append("		      ?,							");//bankId	 12
			insQry.append("		      ?,							");//branchCode	 13
			insQry.append("		      ?,							");//deliveryChannelId	 14
			insQry.append("		      ?,							");//apiRequest	 15
			insQry.append("		      ?,							");//status	 16
			insQry.append("		      ?,							");//isActive	 17
			insQry.append("		      ?,							");//createdBy	 18
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?)							");//createdUlId 19
		
			
			params.add((String)cdciData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)cdciData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)cdciData.get(2)); //nickName
			paramTypes.add(0);
			params.add((String)cdciData.get(3)); //rgtn
			paramTypes.add(0);
			params.add((String)cdciData.get(4)); //requestType
			paramTypes.add(0);
			params.add((String)cdciData.get(5)); //accountNo
			paramTypes.add(0);
			params.add((String)cdciData.get(6)); //processingCode
			paramTypes.add(0);
			params.add((String)cdciData.get(7)); //amount
			paramTypes.add(0);
			params.add((String)cdciData.get(8)); //systemTraceAuditNumber
			paramTypes.add(0);
			params.add((String)cdciData.get(9)); //functionCode
			paramTypes.add(0);
			params.add((String)cdciData.get(10)); //acquiringInstitutionCode
			paramTypes.add(0);
			params.add((String)cdciData.get(11)); //tranCurrencyCode
			paramTypes.add(0);
			params.add((String)cdciData.get(12)); //bankId
			paramTypes.add(0);
			params.add((String)cdciData.get(13)); //branchCode
			paramTypes.add(0);
			params.add((String)cdciData.get(14)); //deliveryChannelId
			paramTypes.add(0);
			params.add((String)cdciData.get(15)); //apiRequest
			paramTypes.add(0);
			params.add((String)cdciData.get(16)); //status
			paramTypes.add(0);
			params.add((String)cdciData.get(17)); //isActive
			paramTypes.add(0);
			params.add((String)cdciData.get(18)); //createdBy
			paramTypes.add(0);
			params.add((String)cdciData.get(19)); //createdUlId
			paramTypes.add(0);
		
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "CDCIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "CDCIID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)cdciData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCDCIData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)cdciData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCDCIData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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
	
	public int updateCDCIData(ArrayList cdciData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{
				updQry.append(" UPDATE	TxnCDCIReqResDtls SET			");
				updQry.append("			apiRequest			= ? ,		");//17
				updQry.append("			apiResponse			= ? ,		");//3							
				updQry.append("			responseCode		= ? ,		");//4
				updQry.append("			balances			= ? ,		");//5
				updQry.append("			reservedPvtUse		= ? ,		");//6
				updQry.append("			customerId			= ? ,		");//7
				updQry.append("			customerName		= ? ,		");//8
				updQry.append("			accountName			= ? ,		");//9
				updQry.append("			schemeCode			= ? ,		");//10
				updQry.append("			accType				= ? ,		");//11
				updQry.append("			accStatus			= ? ,		");//12
				updQry.append("			status				= ? ,		");//13
				updQry.append("			isActive			= ? ,		");//14
				updQry.append("			updatedBy			= ? ,		");//15
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");//16
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	cdciId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)cdciData.get(17));
				paramTypes.add(0);
				params.add((String)cdciData.get(3));
				paramTypes.add(0);
				params.add((String)cdciData.get(4));
				paramTypes.add(0);
				params.add((String)cdciData.get(5));
				paramTypes.add(0);
				params.add((String)cdciData.get(6));
				paramTypes.add(0);
				params.add((String)cdciData.get(7));
				paramTypes.add(0);
				params.add((String)cdciData.get(8));
				paramTypes.add(0);
				params.add((String)cdciData.get(9));
				paramTypes.add(0);
				params.add((String)cdciData.get(10));
				paramTypes.add(0);
				params.add((String)cdciData.get(11));
				paramTypes.add(0);
				params.add((String)cdciData.get(12));
				paramTypes.add(0);
				params.add((String)cdciData.get(13));
				paramTypes.add(0);
				params.add((String)cdciData.get(14));
				paramTypes.add(0);
				params.add((String)cdciData.get(15));
				paramTypes.add(0);
				params.add((String)cdciData.get(16));
				paramTypes.add(0);
				params.add((String)cdciData.get(0));
				paramTypes.add(0);
				params.add((String)cdciData.get(1));
				paramTypes.add(0);
				params.add((String)cdciData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)cdciData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateCDCIData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCDCIData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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
	
	public int checkJumioNetverifyDataExists(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT transactionReference, noofAttempt FROM TxnJumioNetverifyDtls WHERE groupId = ? AND userId =  ? ORDER BY createdDate DESC ");

		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = Integer.parseInt("" + ((String [])recordData.get(0))[1]) + 1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkJumioNetverifyDataExists", "Integrations.java", "Integrations", t, Logger.CRITICAL);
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

	public int insertNetverifyInitiateData(ArrayList jumioNetverifyInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;	
		int result 						= -1;

		try
		{		
			//result = checkJumioNetverifyDataExists(((String)jumioNetverifyInfo.get(0)),((String)jumioNetverifyInfo.get(1)));

			if (result == -1)
			{
				insQry.append(" INSERT INTO TxnJumioNetverifyDtls(	");
				insQry.append("		groupId,						");//0
				insQry.append("		userId,							");//1
				insQry.append("		loginId,						");//2
				insQry.append("		apiRequest,						");//3		
				insQry.append("		noofAttempt,					");//4
				insQry.append("		createdBy,						");//5				
				insQry.append("		createdUlId,					");//6	
				insQry.append("		updatedBy,						");//7
				insQry.append("		updatedUlId,					");//8
				insQry.append("		createdDate,					");//9
				insQry.append("		updatedDate,					");//10	
				insQry.append("		transactionReference	)		");//11
				insQry.append("		VALUES (						");
				insQry.append("		?,?,?,?,?,?,?,?,?,GETDATE(),GETDATE(),?) ");

				params.add(((String)jumioNetverifyInfo.get(0))); //groupId
				paramTypes.add(0);
				params.add(((String)jumioNetverifyInfo.get(1))); //userId
				paramTypes.add(0);
				params.add(((String)jumioNetverifyInfo.get(2))); //loginId
				paramTypes.add(0);
				params.add(((String)jumioNetverifyInfo.get(3))); //apiRequest
				paramTypes.add(0);
				params.add("1"); //noofAttempt
				paramTypes.add(0);
				params.add(((String)jumioNetverifyInfo.get(1))); //createdBy
				paramTypes.add(0);
				params.add(((String)jumioNetverifyInfo.get(4))); //createdUlId
				paramTypes.add(0);
				params.add(((String)jumioNetverifyInfo.get(1))); //updatedBy
				paramTypes.add(0);
				params.add(((String)jumioNetverifyInfo.get(4))); //updatedUlId
				paramTypes.add(0);
				params.add(((String)jumioNetverifyInfo.get(5))); //transactionReference
				paramTypes.add(0);
				
				try
				{
					Logger.log("insQry: "+insQry +" params: "+params, "Integrations.java", "Integrations", null, Logger.INFO);
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)jumioNetverifyInfo.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)jumioNetverifyInfo.get(0), new String [] { "TJNID" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)jumioNetverifyInfo.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)jumioNetverifyInfo.get(0), new String [] { "TJNID" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, ((String)jumioNetverifyInfo.get(0)));
				}
				catch (Throwable t)
				{
					Logger.log("Error in insertNetverifyInitiateData", "Integrations.java", "Integrations", t, Logger.CRITICAL);
					insertResult = -1;
				}		
			}
			else
			{
				updQry.append(" UPDATE	TxnJumioNetverifyDtls  SET	");
				updQry.append("		apiRequest		= ?,	");
				updQry.append("		noofAttempt 	= noofAttempt + 1,	");
				updQry.append("		createdBy		= ?,	");
				updQry.append("		createdUlId		= ?,	");
				updQry.append("		createdDate		= GETDATE(),	");
				updQry.append("		updatedDate		= GETDATE()		");			
				updQry.append(" WHERE	userId				= ?		");				
				updQry.append(" AND		groupId				= ?		");
				
				
				params.add((String)jumioNetverifyInfo.get(3)); //apiRequest
				paramTypes.add(0);
				params.add(((String)jumioNetverifyInfo.get(1))); //userId
				paramTypes.add(0);
				params.add(((String)jumioNetverifyInfo.get(4))); //createdUlId
				paramTypes.add(0);
				
				params.add(((String)jumioNetverifyInfo.get(1))); //userId
				paramTypes.add(0);
				params.add(((String)jumioNetverifyInfo.get(0))); //groupId
				paramTypes.add(0);				
				
				insertResult = repository.executeQuery(updQry,params, paramTypes, ((String)jumioNetverifyInfo.get(0)));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertNetverifyInitiateData", "Integrations.java", "Integrations", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		
		/*if(insertResult != -1 && result == -1)
			insertResult = 1;
		else if(insertResult != -1 && result != -1)
			insertResult = result;*/
		
		return insertResult;
	}	

	public int updateNetVerifyInitiateResponse(ArrayList jumioData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)jumioData.get(0));
		
		try
		{				
			updQry.append(" UPDATE	TxnJumioNetverifyDtls  SET	");
			updQry.append("		response			= ?,	"); 
			updQry.append("		requestTimeStamp	= ?,	");//2
			updQry.append("		redirectUrl			= ?,	");//3
			updQry.append("		transactionReference= ?,	");//4
			updQry.append("		transactionStatus	= ?,	");  
			updQry.append("		errorCode			= ?, 	");	
			updQry.append("		errorDesc			= ?, 	");
			
			updQry.append("		status				= ?, 	");
			updQry.append("		errors				= ?, 	");
			
			updQry.append("		updatedBy			= ?,	");
			updQry.append("		updatedUlId			= ?		");
			updQry.append(" WHERE	userId			= ?		");				
			updQry.append(" AND	groupId				= ?		");
			updQry.append(" AND	tjnId				= ?		");
	
			params.add((String)jumioData.get(3));//response
			paramTypes.add(0);
			params.add((String)jumioData.get(4));//requestTimeStamp
			paramTypes.add(0);
			params.add((String)jumioData.get(5));//redirectUrl
			paramTypes.add(0);
			params.add((String)jumioData.get(6));//transactionReference
			paramTypes.add(0);
			params.add((String)jumioData.get(7));//transactionStatus
			paramTypes.add(0);
			params.add((String)jumioData.get(8));//errorCode
			paramTypes.add(0);
			params.add((String)jumioData.get(9));//errorDesc
			paramTypes.add(0);
			params.add((String)jumioData.get(10));//status
			paramTypes.add(0);
			params.add((String)jumioData.get(11));//errors
			paramTypes.add(0);
			
			params.add((String)jumioData.get(12));//updatedBy
			paramTypes.add(0);
			params.add((String)jumioData.get(13));//updatedUlId
			paramTypes.add(0);			

			params.add(((String)jumioData.get(1))); //userId
			paramTypes.add(0);
			params.add(((String)jumioData.get(0))); //groupId
			paramTypes.add(0);
			params.add(((String)jumioData.get(2))); //tjnId
			paramTypes.add(0);
	
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)jumioData.get(0));					
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateNetVerifyResponse", "Integrations.java", "Integrations", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry      = null;
			params      = null;
			paramTypes  = null;
		}
		
		return updateResult;
	}

	public int addExperianRequestData(ArrayList<String> expData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)expData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO ExperianReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,						");//4
			insQry.append("			createdBy,						");//5
			insQry.append("			createdDate,					");//6
			insQry.append("			createdUlId  					");//7		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,							");//requestType 
			insQry.append("		      ?,							");//apiRequest	 2
			insQry.append("		      ?,							");//apiStatus	 
			insQry.append("		      ?,							");//createdBy	 3
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?		)						");//createdUlId 4
			
			params.add((String)expData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)expData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)expData.get(5)); //requestType
			paramTypes.add(0);
			params.add((String)expData.get(2)); //apiRequest
			paramTypes.add(0);
			params.add("P"); //apiStatus
			paramTypes.add(0);
			params.add((String)expData.get(3)); //createdBy
			paramTypes.add(0);
			params.add((String)expData.get(4)); //createdUlId
			paramTypes.add(0);
		
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)expData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)expData.get(0), new String [] { "EXPID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)expData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)expData.get(0), new String [] { "EXPID" });			
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)expData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in addExperianRequestData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)expData.get(0));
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
	
	public int updateExperianResponseData(ArrayList expData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)expData.get(0));
		
		try
		{			
			updQry.append(" UPDATE	ExperianReqResDtls  SET			");
			updQry.append("			apiResponse			= ? ,		");//3							
			updQry.append("			apiStatus			= ? ,		");//4
			updQry.append("			apiResult			= ? ,		");//5
			
			updQry.append("			experianReferencNo			= ? ,		");
			updQry.append("			experianAuthenticationIndex	= ? ,		");
			updQry.append("			experianHrpCount			= ? ,		");
			updQry.append("			experianPepSanctionCount	= ? ,		");
			updQry.append("			errorDesc			= ? ,		");
			updQry.append("			errorCode			= ? ,		");
			
			updQry.append("			updatedBy			= ? ,		");//6
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//7
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	userId				= ? 	    ");//1
			updQry.append(" 	AND	expId				= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)expData.get(3));//apiResponse
			paramTypes.add(0);
			params.add("S");//apiStatus
			paramTypes.add(0);
			params.add((String)expData.get(5));// AuthenticationDecision
			paramTypes.add(0);
			
			params.add((String)expData.get(4));// experianReferencNo
			paramTypes.add(0);
			params.add((String)expData.get(10));// experianAuthenticationIndex
			paramTypes.add(0);
			params.add((String)expData.get(6));// experianHrpCount
			paramTypes.add(0);
			params.add((String)expData.get(9));// experianPepSanctionCount
			paramTypes.add(0);
			params.add((String)expData.get(11));// errorDesc
			paramTypes.add(0);
			params.add((String)expData.get(12));// errorCode
			paramTypes.add(0);
			
			params.add((String)expData.get(7));//updatedBy
			paramTypes.add(0);
			params.add((String)expData.get(8));//updatedUlId
			paramTypes.add(0);
			
			params.add((String)expData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)expData.get(1));//userId
			paramTypes.add(0);
			params.add((String)expData.get(2));//expId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)expData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateExperianResponseData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)expData.get(0));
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
	
	public int addExperianResultData(ArrayList experianData)
	{    
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		StringBuffer insQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)experianData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO ExperianReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiResponse,					");//4	
			insQry.append("			apiStatus,						");//5
			insQry.append("			apiResult,						");//6
			insQry.append("			createdBy,						");//7
			insQry.append("			createdDate,					");//8
			insQry.append("			createdUlId , 					");//9			
			insQry.append("			updatedBy,						");//10
			insQry.append("			updatedDate,					");//11
			insQry.append("			updatedUlId						");//12
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,							");//requestType 2
			insQry.append("		      ?,							");//apiRequest	 3
			insQry.append("		      ?,							");//apiResponse 4
			insQry.append("		      ?,							");//apiStatus	5
			insQry.append("		      ?,							");//apiResult 6
			insQry.append("		      ?,							");//createdBy	7
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 8
			insQry.append("		      ?	,							");//createdUlId 9
			insQry.append("		      ?,							");//updatedBy	 10
			insQry.append("		 " + currentdatetime +" ,	");//updatedDate 11
			insQry.append("		      ?		)						");//updatedUlId 12
		
			params.add((String)experianData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)experianData.get(1)); //userId
			paramTypes.add(0);
			params.add("IdentityCheck"); //requestType
			paramTypes.add(0);
			params.add((String)experianData.get(2)); //apiRequest
			paramTypes.add(0);
			params.add((String)experianData.get(5));//apiResponse
			paramTypes.add(0);
			params.add("S"); //apiStatus
			paramTypes.add(0);
			params.add((String)experianData.get(7));// AuthenticationIndex
			paramTypes.add(0);
			params.add((String)experianData.get(3)); //createdBy
			paramTypes.add(0);
			params.add((String)experianData.get(4)); //createdUlId
			paramTypes.add(0);
			params.add((String)experianData.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)experianData.get(4));//updatedUlId
			paramTypes.add(0);
			
			quries.add(insQry.toString());
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();			
			
			updQry		= new StringBuffer();						

			updQry.append(" UPDATE SenderKYCDetails SET		");
			updQry.append("		experianReferencNo	= ?	,	");
			updQry.append("		experianStatus		= ?	,	");
			updQry.append("		experianNextAction	= ?	,	");
			updQry.append("		experianReason		= ?	,	");
			updQry.append("		experianAuthenticationIndex	= ?	,	");
			updQry.append("		experianHrpCount	= ?	,	");	
			updQry.append("		experianPepSanctionCount	= ?	,	");
			updQry.append("		pepStatus			= ?	,			");
			updQry.append("		experianAuthIndexScore = ?	,	");
			updQry.append("		experianUpdatedDate	= GETDATE(), ");
			updQry.append("		experianUpdatedBy	= '-7'	,	");
			updQry.append("		experianUpdatedUlId	= '-33'		");  
			updQry.append(" WHERE	groupId 		= ?	 	");
			updQry.append(" AND		userId	 		= ?		"); 
			
			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();	

			params.add((String)experianData.get(6));//experianReferencNo
			paramTypes.add(0);
			params.add((String)experianData.get(10));//experianStatus
			paramTypes.add(0);
			params.add((String)experianData.get(11));//nextAction
			paramTypes.add(0);			
			params.add((String)experianData.get(12));//experianReason
			paramTypes.add(0);			
			params.add((String)experianData.get(7));//experianAuthenticationIndex
			paramTypes.add(0);
			params.add((String)experianData.get(8));//experianHrpCount
			paramTypes.add(0);
			params.add((String)experianData.get(9));//pepSanctionCount
			paramTypes.add(0);
			params.add((String)experianData.get(13));//pepStatus
			paramTypes.add(0);
			params.add((String)experianData.get(14));//experianAuthIndexScore
			paramTypes.add(0);
													
			params.add((String)experianData.get(0));//group Id
			paramTypes.add(0);			
			params.add((String)experianData.get(1));//UserId
			paramTypes.add(0);

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updateResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)experianData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in addExperianResultData", "GroupCustomerRiskLimit.java", "GroupCustomerRiskLimit", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry      = null;
			params      = null;
			paramTypes  = null;
		}
		
		return updateResult;
	}
	
	public int insertTUData(ArrayList tuData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)tuData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnTransUnionDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiRequest,						");//2
			insQry.append("			apiResponse,					");//3
			insQry.append("			createdBy,						");//4
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiRequest 2
			insQry.append("		      ?,			    			");//apiResponse 3
			insQry.append("		      ?,			    			");//createdBy 3			
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?)							");//createdUlId
			
			params.add((String)tuData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)tuData.get(1)); //userId
			paramTypes.add(0);			
			params.add((String)tuData.get(2)); //apiRequest
			paramTypes.add(0);
			params.add((String)tuData.get(5)); //apiResponse
			paramTypes.add(0);
			params.add((String)tuData.get(3)); //createdBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); //createdUlId
			paramTypes.add(0);		
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)tuData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)tuData.get(0), new String [] { "TUID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)tuData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)tuData.get(0), new String [] { "TUID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)tuData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTUData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)tuData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTUData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)tuData.get(0));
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
	
	public int updateTUData(ArrayList tuData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)tuData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TxnTransUnionDtls  SET			");
			
			if(((String)tuData.get(14)).equals("VERIFICATION"))
			{
				updQry.append("			apiResponse			= ? ,		");//3	
			}
			
			if(((String)tuData.get(14)).equals("ANSWERDETAILS"))
			{
				updQry.append("			examResponse		= ? ,		");//--
				updQry.append("			examRequest			= ? ,		");//--	
			}		
			else if(((String)tuData.get(14)).equals("ANSWERDETAILS2"))
			{
				updQry.append("			examResponse2		= ? ,		");//--
				updQry.append("			examRequest2		= ? ,		");//--	
			}
			
			updQry.append("			tuReferenceId		= ? ,		");//4		
			//updQry.append("			tuStatus			= ? ,		");//3			
			//updQry.append("			tuNextAction		= ? ,		");//3			
			//updQry.append("			tuReason			= ? ,		");//3			
			updQry.append("			tu_eBVS				= ? ,		");//5			
			updQry.append("			tu_HRFA				= ? ,		");//6				
			updQry.append("			tu_HRFACode			= ? ,		");//7		
			updQry.append("			tu_Category			= ? ,		");//8			
			updQry.append("			tu_IDMatch			= ? ,		");//9			
			updQry.append("			tu_AuthQuestion		= ? ,		");//10	
			updQry.append("			amlBureau			= ? ,		");//14	
			updQry.append("			updatedBy			= ? ,		");//11
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			=? 			");//12
			updQry.append(" WHERE	groupId				= ? 		");//0
			updQry.append(" AND		userId				= ? 	    ");//1
			updQry.append(" AND		tuId				= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();	
			
			if(((String)tuData.get(14)).equals("VERIFICATION"))
			{
				params.add((String)tuData.get(3));
				paramTypes.add(0);				
			}			
			else if(((String)tuData.get(14)).equals("ANSWERDETAILS"))
			{
				params.add((String)tuData.get(3));
				paramTypes.add(0);		
				params.add((String)tuData.get(13));
				paramTypes.add(0);				
			}
			else if(((String)tuData.get(14)).equals("ANSWERDETAILS2"))
			{
				params.add((String)tuData.get(3));
				paramTypes.add(0);		
				params.add((String)tuData.get(13));
				paramTypes.add(0);				
			}			
			
			params.add((String)tuData.get(4));
			paramTypes.add(0);
			params.add((String)tuData.get(5));
			paramTypes.add(0);
			params.add((String)tuData.get(6));
			paramTypes.add(0);
			params.add((String)tuData.get(7));
			paramTypes.add(0);
			params.add((String)tuData.get(8));
			paramTypes.add(0);
			params.add((String)tuData.get(9));
			paramTypes.add(0);
			params.add((String)tuData.get(10));
			paramTypes.add(0);
			params.add((String)tuData.get(15));
			paramTypes.add(0);
			params.add((String)tuData.get(11));
			paramTypes.add(0);
			params.add((String)tuData.get(12));
			paramTypes.add(0);
			params.add((String)tuData.get(0));
			paramTypes.add(0);
			params.add((String)tuData.get(1));
			paramTypes.add(0);
			params.add((String)tuData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)tuData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTUData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)tuData.get(0));
				updateResult = -1;
			}			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTUData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)tuData.get(0));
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
	
	public int insertEotpData(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnEotpReqResDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			mobileNo,						");//2
			insQry.append("			emailId,						");//3
			insQry.append("			channel,						");//4
			insQry.append("			applicationName,				");//5
			insQry.append("			field1,							");//6
			insQry.append("			field2,							");//7
			insQry.append("			field3,							");//8
			insQry.append("			amount,							");//9
			insQry.append("			transactionCode,				");//10
			insQry.append("			validity,						");//11
			insQry.append("			action,							");//12
			insQry.append("			deliveryMode,					");//13
			insQry.append("			deliveryAddress,				");//14
			insQry.append("			apiRequest,						");//15
			insQry.append("			actCode,						");//16
			insQry.append("			otp,							");//17
			insQry.append("			status,							");//18
			insQry.append("			isActive,						");//19
			insQry.append("			createdBy,						");//20
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  					");//21		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,							");//mobileNo 2
			insQry.append("		      ?,							");//emailId	 3
			insQry.append("		      ?,							");//channel	 4
			insQry.append("		      ?,							");//applicationName	 5
			insQry.append("		      ?,							");//field1	 6
			insQry.append("		      ?,							");//field2	 7
			insQry.append("		      ?,							");//field3	 8
			insQry.append("		      ?,							");//amount	 9
			insQry.append("		      ?,							");//transactionCode 10
			insQry.append("		      ?,							");//validity	 11
			insQry.append("		      ?,							");//action	 112
			insQry.append("		      ?,							");//deliveryMode	 13
			insQry.append("		      ?,							");//deliveryAddress	 14
			insQry.append("		      ?,							");//apiRequest	 15
			insQry.append("		      ?,							");//actCode	 16
			insQry.append("		      ?,							");//otp	 17
			insQry.append("		      ?,							");//status	 18
			insQry.append("		      ?,							");//isActive	 19
			insQry.append("		      ?,							");//createdBy	 20
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?		)						");//createdUlId 21
		
			
			params.add((String)reqData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)reqData.get(2)); //mobileNo
			paramTypes.add(0);
			params.add((String)reqData.get(3)); //emailId
			paramTypes.add(0);
			params.add((String)reqData.get(4)); //channel
			paramTypes.add(0);
			params.add((String)reqData.get(5)); //applicationName
			paramTypes.add(0);
			params.add((String)reqData.get(6)); //field18
			paramTypes.add(0);
			params.add((String)reqData.get(7)); //field2
			paramTypes.add(0);
			params.add((String)reqData.get(8)); //field3
			paramTypes.add(0);
			params.add((String)reqData.get(9)); //amount
			paramTypes.add(0);
			params.add((String)reqData.get(10)); //transactionCode
			paramTypes.add(0);
			params.add((String)reqData.get(11)); //validity
			paramTypes.add(0);
			params.add((String)reqData.get(12)); //action
			paramTypes.add(0);
			params.add((String)reqData.get(13)); //deliveryMode
			paramTypes.add(0);
			params.add((String)reqData.get(14)); //deliveryAddress
			paramTypes.add(0);
			params.add((String)reqData.get(15)); //apiRequest
			paramTypes.add(0);
			params.add((String)reqData.get(16)); //actCode
			paramTypes.add(0);
			params.add((String)reqData.get(17)); //otp
			paramTypes.add(0);
			params.add((String)reqData.get(18)); //status
			paramTypes.add(0);
			params.add((String)reqData.get(19)); //isActive
			paramTypes.add(0);
			params.add((String)reqData.get(20)); //createdBy
			paramTypes.add(0);
			params.add((String)reqData.get(21)); //createdUlId
			paramTypes.add(0);
		
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "EOTPID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "EOTPID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertEotpData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateEotpData(ArrayList resData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)resData.get(0));
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();	
			
			updQry.append(" UPDATE	TxnEotpReqResDtls  SET			");
			updQry.append("			apiResponse			= ? ,		");//2							
			updQry.append("			otp					= ? ,		");//3
			updQry.append("			actCode				= ? ,		");//4
			updQry.append("			status				= ? ,		");//5
			updQry.append("			isActive			= ? ,		");//6
			updQry.append("			updatedBy			= ? ,		");//7
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//8
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	eotpId				= ? 	    ");//1

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			/*String input = (String)resData.get(2); //apiResponse
			input = input.replaceAll("(<OTP>)" + ".*" + "(</OTP>)",
		              ( "<OTP>*******<OTP>"));*/

			params.add((String)resData.get(2));//apiResponse
			paramTypes.add(0);
			params.add(encDec.encryptE((String)resData.get(3)));//otp
			paramTypes.add(0);
			params.add((String)resData.get(4));//actCode
			paramTypes.add(0);
			params.add((String)resData.get(5));//status
			paramTypes.add(0);
			params.add((String)resData.get(6));//isActive
			paramTypes.add(0);
			params.add((String)resData.get(7));//updatedBy
			paramTypes.add(0);
			params.add((String)resData.get(8));//updatedUlId
			paramTypes.add(0);
		
			params.add((String)resData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)resData.get(1));//eotpId
			paramTypes.add(0);
			
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)resData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateEotpData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)resData.get(0));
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
	
	public ArrayList getEOtpDetails(String groupId, String eotpId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT									");
		query.append("			groupId,						");//0
		query.append("			userId,							");//1
		query.append("			mobileNo,						");//2
		query.append("			emailId,						");//3
		query.append("			channel,						");//4
		query.append("			applicationName,				");//5
		query.append("			field1,							");//6
		query.append("			field2,							");//7
		query.append("			field3,							");//8
		query.append("			amount,							");//9
		query.append("			transactionCode,				");//10
		query.append("			validity,						");//11
		query.append("			action,							");//12
		query.append("			deliveryMode,					");//13
		query.append("			deliveryAddress,				");//14
		query.append("			apiRequest,						");//15
		query.append("			actCode,						");//16
		query.append("			otp,							");//17
		query.append("			status,							");//18
		query.append("			isActive,						");//19
		query.append("			createdBy,						");//20
		query.append("			createdDate,					");
		query.append("			createdUlId  					");//21		
		query.append(" FROM										");
		query.append("		TxnEotpReqResDtls					");
		query.append(" WHERE					  				");
		query.append("		groupId = ?							");
		query.append(" AND	eotpId = ?							");	
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(eotpId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getUserDetails"+query, "RGUser.java", "User", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEOtpDetails", "Integerations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		RGUtil.decryptRowData(result ,17);

		return result;
	}
	
	public int addGenesysRequestData(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO genesysReqResDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,						");//4
			insQry.append("			createdBy,						");//5
			insQry.append("			createdDate,					");//6
			insQry.append("			createdUlId  					");//7		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,							");//requestType 2
			insQry.append("		      ?,							");//apiRequest	 3
			insQry.append("		      ?,							");//apiStatus	 4
			insQry.append("		      ?,							");//createdBy	 5
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?		)						");//createdUlId 7
		
			
			params.add((String)reqData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)reqData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)reqData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)reqData.get(4)); //apiStatus
			paramTypes.add(0);
			params.add((String)reqData.get(5)); //createdBy
			paramTypes.add(0);
			params.add((String)reqData.get(6)); //createdUlId
			paramTypes.add(0);
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "GENSYSID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "GENSYSID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in addGenesysRequestData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateGenesysResponseData(ArrayList resData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)resData.get(0));
		
		try
		{
			updQry.append(" UPDATE	genesysReqResDtls  SET			");
			updQry.append("			apiResponse			= ? ,		");//3							
			updQry.append("			apiStatus			= ? ,		");//4
			updQry.append("			apiResult			= ? ,		");//5
			updQry.append("			apiResultCode		= ? ,		");//6
			updQry.append("			updatedBy			= ? ,		");//7
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//8
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	userId				= ? 	    ");//1
			updQry.append(" 	AND	genSysId			= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)resData.get(3));//apiResponse
			paramTypes.add(0);
			params.add((String)resData.get(4));//apiStatus
			paramTypes.add(0);
			params.add((String)resData.get(5));//apiResult
			paramTypes.add(0);
			params.add((String)resData.get(6));//apiResultCode
			paramTypes.add(0);
			params.add((String)resData.get(7));//updatedBy
			paramTypes.add(0);
			params.add((String)resData.get(8));//updatedUlId
			paramTypes.add(0);
			
			params.add((String)resData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)resData.get(1));//userId
			paramTypes.add(0);
			params.add((String)resData.get(2));//expId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)resData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateGenesysResponseData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)resData.get(0));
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
	
	public int insertShuftiProData(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnShuftiProReqResDtls (	");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			reference,						");//2
			insQry.append("			callbackUrl,					");//3
			insQry.append("			redirectUrl,					");//4
			insQry.append("			emailId,						");//5
			insQry.append("			country,						");//6
			insQry.append("			verficationMode,				");//7
			insQry.append("			language,						");//8
			insQry.append("			apiRequest,						");//9
			insQry.append("			verifyType,						");//10
			insQry.append("			status,							");//11
			insQry.append("			isActive,						");//12
			insQry.append("			createdBy,						");//13
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId,  					");//14		
			insQry.append("			docType1,						");//15
			insQry.append("			docCountryCode1,				");//16
			insQry.append("			docProvince1,					");//17
			insQry.append("			docType2,						");//18
			insQry.append("			docCountryCode2,				");//19
			insQry.append("			docProvince2					");//20
			insQry.append("		)	VALUES	(						");//3	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,							");//reference 2
			insQry.append("		      ?,							");//callbackUrl	 3
			insQry.append("		      ?,							");//redirectUrl	 4
			insQry.append("		      ?,							");//emailId	 5
			insQry.append("		      ?,							");//country	 6
			insQry.append("		      ?,							");//verficationMode	 7
			insQry.append("		      ?,							");//language	 8
			insQry.append("		      ?,							");//apiRequest	 9
			insQry.append("		      ?,							");//verifyType	 10
			insQry.append("		      ?,							");//status	 11
			insQry.append("		      ?,							");//isActive	 12
			insQry.append("		      ?,							");//createdBy	 13
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?,							");//createdUlId	 14
			insQry.append("		      ?,							");//docType1	 15
			insQry.append("		      ?,							");//docCountryCode1	 16
			insQry.append("		      ?,							");//docProvince1	 17
			insQry.append("		      ?,							");//docType2	 18
			insQry.append("		      ?,							");//docCountryCode2	 19
			insQry.append("		      ?		)						");//docProvince2 20
		
			
			params.add((String)reqData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)reqData.get(2)); //reference
			paramTypes.add(0);
			params.add((String)reqData.get(3)); //callbackUrl
			paramTypes.add(0);
			params.add((String)reqData.get(4)); //redirectUrl
			paramTypes.add(0);
			params.add((String)reqData.get(5)); //emailId
			paramTypes.add(0);
			params.add((String)reqData.get(6)); //country
			paramTypes.add(0);
			params.add((String)reqData.get(7)); //verficationMode
			paramTypes.add(0);
			params.add((String)reqData.get(8)); //language
			paramTypes.add(0);
			params.add((String)reqData.get(9)); //apiRequest
			paramTypes.add(0);
			params.add((String)reqData.get(10)); //verfiyType
			paramTypes.add(0);
			params.add((String)reqData.get(11)); //status
			paramTypes.add(0);
			params.add((String)reqData.get(12)); //isActive
			paramTypes.add(0);
			params.add((String)reqData.get(13)); //createdBy
			paramTypes.add(0);
			params.add((String)reqData.get(14)); //createdUlId
			paramTypes.add(0);
			params.add((String)reqData.get(15)); //docType1
			paramTypes.add(0);
			params.add((String)reqData.get(16)); //docCountryCode1
			paramTypes.add(0);
			params.add((String)reqData.get(17)); //docProvince1
			paramTypes.add(0);
			params.add((String)reqData.get(18)); //docType2
			paramTypes.add(0);
			params.add((String)reqData.get(19)); //docCountryCode2
			paramTypes.add(0);
			params.add((String)reqData.get(20)); //docProvince2
			paramTypes.add(0);
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "SPID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "SPID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertShuftiProData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateShuftiProData(ArrayList resData)
	{	      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)resData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TxnShuftiProReqResDtls  SET		");
			updQry.append("			apiResponse			= ? ,		");//2							
			updQry.append("			event				= ? ,		");//3
			updQry.append("			verficationUrl		= ? ,		");//4
			updQry.append("			errorMsg			= ? ,		");//5
			updQry.append("			declinedCodes		= ? ,		");//6
			updQry.append("			declinedReasons		= ? ,		");//7
			updQry.append("			status				= ? ,		");//8
			updQry.append("			isActive			= ? ,		");//9
			updQry.append("			updatedBy			= ? ,		");//10
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//11
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	spId				= ? 	    ");//1


			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)resData.get(2));//apiResponse
			paramTypes.add(0);
			params.add((String)resData.get(3));//event
			paramTypes.add(0);
			params.add((String)resData.get(4));//verficationUrl
			paramTypes.add(0);
			params.add((String)resData.get(5));//errorMsg
			paramTypes.add(0);
			params.add((String)resData.get(6));//declinedCodes
			paramTypes.add(0);
			params.add((String)resData.get(7));//declinedReasons
			paramTypes.add(0);
			params.add((String)resData.get(8));//status
			paramTypes.add(0);
			params.add((String)resData.get(9));//isActive
			paramTypes.add(0);
			params.add((String)resData.get(10));//updatedBy
			paramTypes.add(0);
			params.add((String)resData.get(11));//updatedUlId
			paramTypes.add(0);
			
			params.add((String)resData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)resData.get(1));//userId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)resData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateShuftiProData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)resData.get(0));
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
	
	public int updateShuftiProDataFromReferenceId(ArrayList resData)
	{	      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)resData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TxnShuftiProReqResDtls  SET		");
			
			if(!"".equals((String)resData.get(2)))
			{
				updQry.append("			callbackResponse			= ? ,		");//2	
				updQry.append("			callBackUpdatedDate			=" + currentdatetime 	+",");//2	
			}
			if(!"".equals((String)resData.get(3)))
			{
				updQry.append("			apiResponse			= ? ,		");//3	
			}
			
			updQry.append("			event				= ? ,		");//4
			
			if(!"".equals((String)resData.get(5)))
			{
				updQry.append("			verficationUrl			= ? ,		");//5	
			}
			
			if(!"".equals((String)resData.get(6)))
			{
				updQry.append("			errorMsg			= ? ,		");//6	
			}
			
			if(!"".equals((String)resData.get(7)))
			{
				updQry.append("			declinedCodes			= ? ,		");//7	
			}
			
			if(!"".equals((String)resData.get(8)))
			{
				updQry.append("			declinedReasons			= ? ,		");//8	
			}
			
			if(!"".equals((String)resData.get(9)))
			{
				updQry.append("			statusResponse			= ? ,		");//9
			}
			
			if(!"".equals((String)resData.get(10)))
			{
				updQry.append("			basicResponse			= ? ,		");//10
			}
			
			if(!"".equals((String)resData.get(11)))
			{
				updQry.append("			failReason			= ? ,		");//11
			}
			
			updQry.append("			status				= ? ,		");//12
			updQry.append("			isActive			= ? ,		");//13
			updQry.append("			updatedBy			= ? ,		");//14
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//15
			
			
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	reference			= ? 	    ");//1


			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			if(!"".equals((String)resData.get(2)))
			{
				params.add((String)resData.get(2));//callbackResponse
				paramTypes.add(0);
			
			}
			if(!"".equals((String)resData.get(3)))
			{
				params.add((String)resData.get(3));//apiResponse
				paramTypes.add(0);
			}
			
			params.add((String)resData.get(4));//event
			paramTypes.add(0);
			
			if(!"".equals((String)resData.get(5)))
			{
				params.add((String)resData.get(5));//verficationUrl
				paramTypes.add(0);
			}
			
			if(!"".equals((String)resData.get(6)))
			{
				params.add((String)resData.get(6));//errorMsg
				paramTypes.add(0);
			}
			
			if(!"".equals((String)resData.get(7)))
			{
				params.add((String)resData.get(7));//declinedCodes
				paramTypes.add(0);
			}
			
			if(!"".equals((String)resData.get(8)))
			{
				params.add((String)resData.get(8));//declinedReasons
				paramTypes.add(0);
			}
			
			if(!"".equals((String)resData.get(9)))
			{
				params.add((String)resData.get(9));//status Response
				paramTypes.add(0);
			}
			
			if(!"".equals((String)resData.get(10)))
			{
				params.add((String)resData.get(10));//status Response
				paramTypes.add(0);
			}
			
			if(!"".equals((String)resData.get(11)))
			{
				params.add((String)resData.get(11));//status Response
				paramTypes.add(0);
			}
			
			params.add((String)resData.get(12));//status
			paramTypes.add(0);
			params.add((String)resData.get(13));//isActive
			paramTypes.add(0);
			params.add((String)resData.get(14));//updatedBy
			paramTypes.add(0);
			params.add((String)resData.get(15));//updatedUlId
			paramTypes.add(0);
			
			params.add((String)resData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)resData.get(1));//refernceId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)resData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateShuftiProData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)resData.get(0));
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
	
	public int checkShuftiProDataExists(String groupId, String userId, String reference)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT reference, noofAttempt FROM TxnShuftiProReqResDtls WHERE groupId = ? AND userId =  ?  AND  reference = ?");

		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);

		params.add(reference);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);		
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = Integer.parseInt("" + ((String [])recordData.get(0))[1]) + 1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkShuftiProDataExists", "Integrations.java", "Integrations", t, Logger.CRITICAL);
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
		
	public int insertOrUpdateShuftiProData(ArrayList shuftiProData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;	
		int result 						= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)shuftiProData.get(0));
		
		try
		{		
			result = checkShuftiProDataExists(((String)shuftiProData.get(0)),((String)shuftiProData.get(1)),((String)shuftiProData.get(2)));

			if (result == -1)
			{
				insQry.append(" INSERT INTO TxnShuftiProReqResDtls(	");
				insQry.append("		groupId,						");//0
				insQry.append("		userId,							");//1
				insQry.append("		reference,						");//2
				insQry.append("		verifyType,						");//3
				insQry.append("		emailId,						");//4
				insQry.append("		country,						");//5
				insQry.append("		apiRequest,						");//6
				insQry.append("		apiResponse,					");//7
				insQry.append("		event,							");//8
				insQry.append("		verficationUrl,					");//9
				insQry.append("		errorMsg,						");//10
				insQry.append("		declinedCodes,					");//11
				insQry.append("		declinedReasons,				");//12
				insQry.append("		status,							");//13
				insQry.append("		isActive,						");//14
				insQry.append("		docType1,						");//15
				insQry.append("		docCountryCode1,				");//16
				insQry.append("		docProvince1,					");//17
				insQry.append("		docType2,						");//18
				insQry.append("		docCountryCode2,				");//19
				insQry.append("		docProvince2,					");//20
				insQry.append("		docType3,						");//21
				insQry.append("		docCountryCode3,				");//22
				insQry.append("		docProvince3,					");//23
				insQry.append("		docType4,						");//24
				insQry.append("		docCountryCode4,				");//25
				insQry.append("		docProvince4,					");//26
				insQry.append("		docType5,						");//27
				insQry.append("		docCountryCode5,				");//28
				insQry.append("		docProvince5,					");//29
				insQry.append("		createdBy,						");//30
				insQry.append("		createdUlId,					");//31
				insQry.append("		createdDate		)				");
				insQry.append("		VALUES (						");
				insQry.append("		?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,  ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?, "+ currentdatetime + " )");

				params.add(((String)shuftiProData.get(0))); //groupId
				paramTypes.add(0);
				params.add(((String)shuftiProData.get(1))); //userId
				paramTypes.add(0);
				params.add(((String)shuftiProData.get(2))); //reference
				paramTypes.add(0);
				params.add(((String)shuftiProData.get(3))); //verifyType
				paramTypes.add(0);
				params.add(((String)shuftiProData.get(4))); //email
				paramTypes.add(0);
				params.add((String)shuftiProData.get(5)); //country
				paramTypes.add(0);
				params.add((String)shuftiProData.get(6)); //apiRequest
				paramTypes.add(0);
				params.add((String)shuftiProData.get(7)); //apiResponse
				paramTypes.add(0);
				params.add((String)shuftiProData.get(8)); //event
				paramTypes.add(0);
				params.add((String)shuftiProData.get(9)); //verficationUrl
				paramTypes.add(0);
				params.add((String)shuftiProData.get(10)); //errorMsg
				paramTypes.add(0);
				params.add((String)shuftiProData.get(11)); //declinedCodes
				paramTypes.add(0);
				params.add((String)shuftiProData.get(12)); //declinedReasons
				paramTypes.add(0);	
				params.add((String)shuftiProData.get(13)); //status
				paramTypes.add(0);
				params.add((String)shuftiProData.get(14)); //isActive
				paramTypes.add(0);
				params.add((String)shuftiProData.get(17));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(18));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(19));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(20));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(21));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(22));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(23));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(24));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(25)); 
				paramTypes.add(0);
				params.add((String)shuftiProData.get(26));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(27));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(28));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(29));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(30)); 
				paramTypes.add(0);
				params.add((String)shuftiProData.get(31)); 
				paramTypes.add(0);
				params.add((String)shuftiProData.get(15)); //createdBy
				paramTypes.add(0);
				params.add((String)shuftiProData.get(16)); //createdUlId
				paramTypes.add(0);

				Logger.log("insQry: "+insQry +" params: "+params, "Integrations.java", "Integrations", null, Logger.INFO);
				
				try
				{
					insertResult = repository.executeQuery(insQry, params, paramTypes, ((String)shuftiProData.get(0)));
				}
				catch (Throwable t)
				{
					Logger.log("Error in insertOrUpdateShuftiProData", "Integrations.java", "Integrations", t, Logger.CRITICAL);
					insertResult = -1;
				}		
			}
			else
			{
				updQry.append(" UPDATE	TxnShuftiProReqResDtls  SET		");
				updQry.append("			apiRequest			= ? ,		");//6							
				updQry.append("			apiResponse			= ? ,		");//7							
				updQry.append("			event				= ? ,		");//8
				updQry.append("			verficationUrl		= ? ,		");//9
				updQry.append("			errorMsg			= ? ,		");//10
				updQry.append("			declinedCodes		= ? ,		");//11
				updQry.append("			declinedReasons		= ? ,		");//12
				updQry.append("		noofAttempt 	= noofAttempt + 1,	");
				updQry.append("			status				= ? ,		");//13
				updQry.append("			isActive			= ? ,		");//14
				updQry.append("			docType1			= ? ,		");//17
				updQry.append("			docCountryCode1		= ? ,		");//18
				updQry.append("			docProvince1		= ? ,		");//19
				updQry.append("			docType2			= ? ,		");//20
				updQry.append("			docCountryCode2		= ? ,		");//21
				updQry.append("			docProvince2		= ? ,		");//22
				updQry.append("			docType3			= ? ,		");//23
				updQry.append("			docCountryCode3		= ? ,		");//24
				updQry.append("			docProvince3		= ? ,		");//25
				updQry.append("			docType4			= ? ,		");//26
				updQry.append("			docCountryCode4		= ? ,		");//27
				updQry.append("			docProvince4		= ? ,		");//28
				updQry.append("			docType5			= ? ,		");//29
				updQry.append("			docCountryCode5		= ? ,		");//30
				updQry.append("			docProvince5		= ? ,		");//31
				updQry.append("			updatedBy			= ? ,		");//15
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");//16
				updQry.append(" WHERE									");
				updQry.append(" 		groupId				= ? 	    ");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	reference			= ? 	    ");//2
				
				params.add((String)shuftiProData.get(6)); //apiRequest
				paramTypes.add(0);
				params.add((String)shuftiProData.get(7)); //apiResponse
				paramTypes.add(0);
				params.add((String)shuftiProData.get(8)); //event
				paramTypes.add(0);
				params.add((String)shuftiProData.get(9)); //verficationUrl
				paramTypes.add(0);
				params.add((String)shuftiProData.get(10)); //errorMsg
				paramTypes.add(0);
				params.add((String)shuftiProData.get(11)); //declinedCodes
				paramTypes.add(0);
				params.add((String)shuftiProData.get(12)); //declinedReasons
				paramTypes.add(0);	
				params.add((String)shuftiProData.get(13)); //status
				paramTypes.add(0);
				params.add((String)shuftiProData.get(14)); //isActive
				paramTypes.add(0);
				params.add((String)shuftiProData.get(17));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(18));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(19));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(20));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(21));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(22));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(23));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(24));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(25)); 
				paramTypes.add(0);
				params.add((String)shuftiProData.get(26));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(27));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(28));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(29));
				paramTypes.add(0);
				params.add((String)shuftiProData.get(30)); 
				paramTypes.add(0);
				params.add((String)shuftiProData.get(31)); 
				paramTypes.add(0);
				params.add((String)shuftiProData.get(15)); //createdBy
				paramTypes.add(0);
				params.add((String)shuftiProData.get(16)); //createdUlId
				paramTypes.add(0);
				params.add(((String)shuftiProData.get(0))); //groupId
				paramTypes.add(0);
				params.add(((String)shuftiProData.get(1))); //userId
				paramTypes.add(0);
				params.add(((String)shuftiProData.get(2))); //reference
				paramTypes.add(0);
				
				insertResult = repository.executeQuery(updQry,params, paramTypes, ((String)shuftiProData.get(0)));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertOrUpdateShuftiProData", "Integrations.java", "Integrations", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		
		if(insertResult != -1 && result == -1)
			insertResult = 1;
		else if(insertResult != -1 && result != -1)
			insertResult = result;
		
		return insertResult;
	}
	
	public int updateShuftiProKYCDetails(ArrayList resData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{				
			updQry.append(" UPDATE SenderKYCDetails SET		");		
			updQry.append("		shuftiProReferenceId	= ?	,	");
			updQry.append("		ShuftiProStatus			= ?	,	");			
			updQry.append("		branchKYCApplicable		= ?	,	");
			updQry.append("		canadaPostApplicable	= ?	,	");			
			updQry.append("		shuftiProUpdatedDate	= GETDATE()	,	");
			updQry.append("		shufiProUpdatedBy		= '-7'	,		");
			updQry.append("		shuftiProUpdatedUlId	= '-33'			");  
			updQry.append(" WHERE	groupId 		= ?	 	");
			updQry.append(" AND		userId	 		IN (	");
			updQry.append(" SELECT userId FROM 	TxnShuftiProReqResDtls WHERE  ");
			updQry.append(" 	reference = ?		"); 
			updQry.append(" )	");
	
			params.add((String)resData.get(1));//reference Id
			paramTypes.add(0);
			params.add((String)resData.get(2));//status
			paramTypes.add(0);
			params.add((String)resData.get(3));//branchKYCApplicable
			paramTypes.add(0);
			params.add((String)resData.get(4));//canadaPostApplicable
			paramTypes.add(0);
			params.add((String)resData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)resData.get(1));//reference Id
			paramTypes.add(0);
	
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)resData.get(0));					
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateShuftiProKYCDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)resData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry      = null;
			params      = null;
			paramTypes  = null;
		}
		
		return updateResult;
	}
	
	public int updateShuftiProKYCCount(ArrayList resData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{				
			updQry.append("UPDATE	SenderKYCDetails SET			");
			updQry.append("		kycCount			= kycCount+1,	");
			updQry.append("		kycCountUpdatedBy	= ?,			");
			updQry.append("		kycCountUpdatedDate	= GETDATE() 	");
			updQry.append(" WHERE	groupId	= ?						");
			updQry.append(" AND		userId	= ?						");
	
			params.add((String)resData.get(1));//userId
			paramTypes.add(0);
			params.add((String)resData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)resData.get(1));//userId
			paramTypes.add(0);
	
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)resData.get(0));					
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateShuftiProKYCCount", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)resData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry      = null;
			params      = null;
			paramTypes  = null;
		}
		
		return updateResult;
	}
	
	public String getApiSimulatorResponse(String groupId, String apiName)
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		String simApiResp = "";
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		try
		{
			query.append(" SELECT                        			");
			query.append("		a.groupId,			 				");//0
			query.append("		a.simId,			 				");//1
			query.append("		b.simResponse,		         		");//2
			query.append("		b.simResponseType	         		");//3
			query.append(" FROM							 			");
			query.append("		APISimulator a, APISimulatorDtls b	");
			query.append(" WHERE					     			");
			query.append("		a.groupId = ?	         			");
			query.append("	AND	a.apiName = ?	         			");
			query.append("	AND	a.isActive = 'Y'	         		");
			query.append("	AND	a.groupId = b.groupId	         	");
			query.append("	AND	a.simId = b.simId	         		");
			query.append("	AND	b.isActive = 'Y'	         		");

			params.add(groupId);
			paramTypes.add(0);
			params.add(apiName.toUpperCase());
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getApiSimulatorResponse", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		if(null != result && result.size() > 0)
		{
			simApiResp = (String)((String[])result.get(0))[2];
			//responseType = ((String)((String[])result.get(0))[3]);
		}
		
		return simApiResp;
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
			Logger.log("Error in getApiPropDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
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
	
	public int addRIBRequestData(ArrayList<String> expData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)expData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO RIBReqResDtls (				");
			insQry.append("			groupId,						");//0
			insQry.append("			ribUserId,						");//1
			insQry.append("			ribToken,						");//2
			insQry.append("			ribChannelId,					");//3
			insQry.append("			mtoiuserid,						");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			apiStatus,						");//6
			insQry.append("			createdBy,						");//7
			insQry.append("			createdDate,					");//8
			insQry.append("			createdUlId  					");//9		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//ribUserId	 1
			insQry.append("		      ?,			    			");//ribToken	 2
			insQry.append("		      ?,			    			");//ribChannelId	 3
			insQry.append("		      ?,			    			");//mtoiuserid	 4
			insQry.append("		      ?,							");//apiRequest	 5
			insQry.append("		      ?,							");//apiStatus	 6
			insQry.append("		      ?,							");//createdBy	 7
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 8
			insQry.append("		      ?		)						");//createdUlId 9
			
			params.add((String)expData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)expData.get(1)); //ribUserId
			paramTypes.add(0);
			params.add((String)expData.get(2)); //ribToken
			paramTypes.add(0);
			params.add((String)expData.get(3)); //ribChannelId
			paramTypes.add(0);
			params.add((String)expData.get(4)); //mtoiuserid
			paramTypes.add(0);
			params.add((String)expData.get(5)); //apiRequest
			paramTypes.add(0);
			params.add("P"); //apiStatus
			paramTypes.add(0);
			params.add((String)expData.get(6)); //createdBy
			paramTypes.add(0);
			params.add((String)expData.get(7)); //createdUlId
			paramTypes.add(0);
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)expData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)expData.get(0), new String [] { "RIBINTGID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)expData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)expData.get(0), new String [] { "RIBINTGID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)expData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in addRIBRequestData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)expData.get(0));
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
	
	public int updateRIBResponseData(ArrayList expData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)expData.get(0));
		
		try
		{
			updQry.append(" UPDATE	RIBReqResDtls  SET				");
			updQry.append("			apiResponse			= ? ,		");//3							
			updQry.append("			apiStatus			= ? ,		");	
			updQry.append("			custID				= ? ,		");//5
			updQry.append("			name				= ? ,		");//6
			updQry.append("			dtobirth			= ? ,		");//7
			updQry.append("			accountNumber		= ? ,		");//8
			updQry.append("			email				= ? ,		");//9
			updQry.append("			updatedBy			= ? ,		");
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//10
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	ribIntgId			= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)expData.get(3));//apiResponse
			paramTypes.add(0);
			params.add("S");//apiStatus
			paramTypes.add(0);	
			params.add((String)expData.get(5));//custID
			paramTypes.add(0);
			params.add((String)expData.get(6));//name
			paramTypes.add(0);
			params.add((String)expData.get(7));//dtobirth
			paramTypes.add(0);
			params.add((String)expData.get(8));//accountNumber
			paramTypes.add(0);
			params.add((String)expData.get(9));//email
			paramTypes.add(0);
			params.add("-7");//updatedBy
			paramTypes.add(0);
			params.add((String)expData.get(10));//updatedUlId
			paramTypes.add(0);
			params.add((String)expData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)expData.get(2));//ribIntgId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)expData.get(0));
			
			Logger.log(" updateRIBResponseData : updQry: "+updQry +"\nparams: "+params, "Integrations.java", "Integrations", null, Logger.INFO, (String)expData.get(0));

		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateRIBResponseData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)expData.get(0));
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

	public int addCarRequestData(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO carReqResDtls (				");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,						");//4
			insQry.append("			createdBy,						");//5
			insQry.append("			createdDate,					");//6
			insQry.append("			createdUlId  					");//7		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,							");//requestType 2
			insQry.append("		      ?,							");//apiRequest	 3
			insQry.append("		      ?,							");//apiStatus	 4
			insQry.append("		      ?,							");//createdBy	 5
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?		)						");//createdUlId 7
		
			
			params.add((String)reqData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)reqData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)reqData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)reqData.get(4)); //apiStatus
			paramTypes.add(0);
			params.add((String)reqData.get(5)); //createdBy
			paramTypes.add(0);
			params.add((String)reqData.get(6)); //createdUlId
			paramTypes.add(0);
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "CARSYSID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in addCarRequestData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateCarResponseData(ArrayList resData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)resData.get(0));
		
		try
		{
			updQry.append(" UPDATE	carReqResDtls  SET				");
			updQry.append("			apiResponse			= ? ,		");//3							
			updQry.append("			apiStatus			= ? ,		");//4
			updQry.append("			apiResult			= ? ,		");//5
			updQry.append("			apiResultCode		= ? ,		");//6
			updQry.append("			updatedBy			= ? ,		");//7
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//8
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	userId				= ? 	    ");//1
			updQry.append(" 	AND	carSysId			= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)resData.get(3));//apiResponse
			paramTypes.add(0);
			params.add((String)resData.get(4));//apiStatus
			paramTypes.add(0);
			params.add((String)resData.get(5));//apiResult
			paramTypes.add(0);
			params.add((String)resData.get(6));//apiResultCode
			paramTypes.add(0);
			params.add((String)resData.get(7));//updatedBy
			paramTypes.add(0);
			params.add((String)resData.get(8));//updatedUlId
			paramTypes.add(0);
			
			params.add((String)resData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)resData.get(1));//userId
			paramTypes.add(0);
			params.add((String)resData.get(2));//carSysId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)resData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCarResponseData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)resData.get(0));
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
	
	public int insertFIData(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnFiReqResDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestUUID,					");//2
			insQry.append("			accountNo,						");//3
			insQry.append("			nickName,						");//4
			insQry.append("			messageDateTime,				");//5
			insQry.append("			apiRequest,						");//6
			insQry.append("			status,							");//7
			insQry.append("			isActive,						");//8
			insQry.append("			createdBy,						");//9
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  					");//9		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,							");//requestUUID 2
			insQry.append("		      ?,							");//accountNo	 3
			insQry.append("		      ?,							");//nickName	 3
			insQry.append("		      ?,							");//messageDateTime	 4
			insQry.append("		      ?,							");//apiRequest	 5
			insQry.append("		      ?,							");//status	 6
			insQry.append("		      ?,							");//isActive	 7
			insQry.append("		      ?,							");//createdBy	 8
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?		)						");//createdUlId 9
		
			
			params.add((String)reqData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)reqData.get(2)); //requestUUID
			paramTypes.add(0);
			params.add((String)reqData.get(3)); //accountNo
			paramTypes.add(0);
			params.add((String)reqData.get(10)); //nickname
			paramTypes.add(0);
			params.add((String)reqData.get(4)); //messageDateTime
			paramTypes.add(0);
			params.add((String)reqData.get(5)); //apiRequest
			paramTypes.add(0);
			params.add((String)reqData.get(6)); //status
			paramTypes.add(0);
			params.add((String)reqData.get(7)); //isActive
			paramTypes.add(0);
			params.add((String)reqData.get(8)); //createdBy
			paramTypes.add(0);
			params.add((String)reqData.get(9)); //createdUlId
			paramTypes.add(0);
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "FIID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertFIData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateFIData(ArrayList resData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)resData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TxnFiReqResDtls  SET			");
			updQry.append("			apiResponse			= ? ,		");//2							
			updQry.append("			custId				= ? ,		");//3
			updQry.append("			dob					= ? ,		");//4 
			updQry.append("			actCode				= ? ,		");//4 
			updQry.append("			status				= ? ,		");//5
			updQry.append("			isActive			= ? ,		");//6
			updQry.append("			updatedBy			= ? ,		");//7
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//8
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	fiId				= ? 	    ");//1

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)resData.get(2));//apiResponse
			paramTypes.add(0);
			params.add((String)resData.get(3));//custId
			paramTypes.add(0);
			params.add((String)resData.get(4));//dob
			paramTypes.add(0);
			params.add((String)resData.get(5));//actCode
			paramTypes.add(0);
			params.add((String)resData.get(6));//status
			paramTypes.add(0);
			params.add((String)resData.get(7));//isActive
			paramTypes.add(0);
			params.add((String)resData.get(8));//updatedBy
			paramTypes.add(0);
			params.add((String)resData.get(9));//updatedUlId
			paramTypes.add(0);
			params.add((String)resData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)resData.get(1));//fiId
			paramTypes.add(0);
			
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)resData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFIData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)resData.get(0));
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
	
	public int insertRIBLoginData(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO RIBLoginReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			ribLoginId,						");//1
			insQry.append("			apiRequest,						");//2
			insQry.append("			apiStatus,						");//3
			insQry.append("			isActive,						");//4
			insQry.append("			createdBy,						");//5
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  					");//6		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//ribLoginId	 1
			insQry.append("		      ?,							");//apiRequest 2
			insQry.append("		      ?,							");//apiStatus	 3
			insQry.append("		      ?,							");//isActive	 4
			insQry.append("		      ?,							");//createdBy	 5
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?		)						");//createdUlId 6
		
			
			params.add((String)reqData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); //ribLoginId
			paramTypes.add(0);
			params.add((String)reqData.get(2)); //apiRequest
			paramTypes.add(0);
			params.add((String)reqData.get(3)); //apiStatus
			paramTypes.add(0);
			params.add((String)reqData.get(4)); //isActive
			paramTypes.add(0);
			params.add((String)reqData.get(5)); //createdBy
			paramTypes.add(0);
			params.add((String)reqData.get(6)); //createdUlId
			paramTypes.add(0);
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "RIBLID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "RIBLID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertRIBLoginData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateRIBLoginData(ArrayList resData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)resData.get(0));
		
		try
		{
			updQry.append(" UPDATE	RIBLoginReqResDtls  SET			");
			updQry.append("			apiResponse			= ? ,		");//2							
			updQry.append("			messageCode			= ? ,		");//3
			updQry.append("			ribSessionId		= ? ,		");//4
			updQry.append("			ribUserId			= ? ,		");//5
			updQry.append("			apiStatus			= ? ,		");//6
			updQry.append("			isActive			= ? ,		");//7
			updQry.append("			updatedBy			= ? ,		");//8
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//9
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	riblId				= ? 	    ");//1

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)resData.get(2));//apiResponse
			paramTypes.add(0);
			params.add((String)resData.get(3));//messageCode
			paramTypes.add(0);
			params.add((String)resData.get(4));//ribSessionId
			paramTypes.add(0);
			params.add((String)resData.get(5));//ribUserId
			paramTypes.add(0);
			params.add((String)resData.get(6));//apiStatus
			paramTypes.add(0);
			params.add((String)resData.get(7));//isActive
			paramTypes.add(0);
			params.add((String)resData.get(8));//updatedBy
			paramTypes.add(0);
			params.add((String)resData.get(9));//updatedUlId
			paramTypes.add(0);
		
			params.add((String)resData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)resData.get(1));//riblId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)resData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateRIBLoginData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)resData.get(0));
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
	
	
	public int insertRIBsessionData(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO RIBSessionReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			riblId,							");//1
			insQry.append("			ribUserId,						");//2
			insQry.append("			ribsessionId,					");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			apiStatus,						");//5
			insQry.append("			isActive,						");//6
			insQry.append("			createdBy,						");//7
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  					");//8		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//riblId	 1
			insQry.append("		      ?,			    			");//ribUserId	 2
			insQry.append("		      ?,			    			");//ribsessionId	 3
			insQry.append("		      ?,							");//apiRequest 4
			insQry.append("		      ?,							");//apiStatus	 5
			insQry.append("		      ?,							");//isActive	 6
			insQry.append("		      ?,							");//createdBy	 7
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?		)						");//createdUlId 8
		
			
			params.add((String)reqData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); //riblId
			paramTypes.add(0);
			params.add((String)reqData.get(2)); //ribUserId
			paramTypes.add(0);
			params.add((String)reqData.get(3)); //ribsessionId
			paramTypes.add(0);
			params.add((String)reqData.get(4)); //apiRequest
			paramTypes.add(0);
			params.add((String)reqData.get(5)); //apiStatus
			paramTypes.add(0);
			params.add((String)reqData.get(6)); //isActive
			paramTypes.add(0);
			params.add((String)reqData.get(7)); //createdBy
			paramTypes.add(0);
			params.add((String)reqData.get(8)); //createdUlId
			paramTypes.add(0);
		
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "RIBSID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "RIBSID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertRIBsessionData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateRIBSessionData(ArrayList resData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)resData.get(0));
		
		try
		{
			updQry.append(" UPDATE	RIBSessionReqResDtls  SET			");
			updQry.append("			apiResponse			= ? ,		");//2							
			updQry.append("			name				= ? ,		");//3
			updQry.append("			dtobirth			= ? ,		");//4
			updQry.append("			mobile				= ? ,		");//5
			updQry.append("			phone				= ? ,		");//6
			updQry.append("			email				= ? ,		");//7
			updQry.append("			address1			= ? ,		");//8
			updQry.append("			address2			= ? ,		");//9
			updQry.append("			state				= ? ,		");//10
			updQry.append("			city				= ? ,		");//11
			updQry.append("			country				= ? ,		");//12
			updQry.append("			zip					= ? ,		");//13
			updQry.append("			channelid			= ? ,		");//14
			updQry.append("			accountNumber		= ? ,		");//15
			updQry.append("			custId				= ? ,		");//16
			updQry.append("			resRibUserId		= ? ,		");//17
			updQry.append("			apiStatus			= ? ,		");//18
			updQry.append("			isActive			= ? ,		");//19
			updQry.append("			updatedBy			= ? ,		");//20
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//21
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	ribsId				= ? 	    ");//1

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)resData.get(2));//apiResponse
			paramTypes.add(0);
			params.add((String)resData.get(3));//name
			paramTypes.add(0);
			params.add((String)resData.get(4));//dtobirth
			paramTypes.add(0);
			params.add((String)resData.get(5));//mobile
			paramTypes.add(0);
			params.add((String)resData.get(6));//phone
			paramTypes.add(0);
			params.add((String)resData.get(7));//email
			paramTypes.add(0);
			params.add((String)resData.get(8));//address1
			paramTypes.add(0);
			params.add((String)resData.get(9));//address2
			paramTypes.add(0);
			params.add((String)resData.get(10));//state
			paramTypes.add(0);
			params.add((String)resData.get(11));//city
			paramTypes.add(0);
			params.add((String)resData.get(12));//country
			paramTypes.add(0);
			params.add((String)resData.get(13));//zip
			paramTypes.add(0);
			params.add((String)resData.get(14));//channelid
			paramTypes.add(0);
			params.add((String)resData.get(15));//accountNumber
			paramTypes.add(0);
			params.add((String)resData.get(16));//custId
			paramTypes.add(0);
			params.add((String)resData.get(17));//resRibUserId
			paramTypes.add(0);
			params.add((String)resData.get(18));//apiStatus
			paramTypes.add(0);
			params.add((String)resData.get(19));//isActive
			paramTypes.add(0);
			params.add((String)resData.get(20));//updatedBy
			paramTypes.add(0);
			params.add((String)resData.get(21));//updatedUlId
			paramTypes.add(0);
		
			params.add((String)resData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)resData.get(1));//ribsId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)resData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateRIBSessionData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)resData.get(0));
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
	
	public int insertFircoSoftData(ArrayList fircoData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)fircoData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO FircoSoftReqRespDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			trn,							");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			insQry.append("			isActive,						");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdUlId,					");//7
			insQry.append("			reqForType,						");//8
			insQry.append("			eventName,						");//9
			insQry.append("			nickName,						");//10
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,							");//10
			insQry.append("		 " + currentdatetime +" )	");//createdDate
		
			
			params.add((String)fircoData.get(0)); 
			paramTypes.add(0);
			params.add((String)fircoData.get(1)); 
			paramTypes.add(0);
			params.add((String)fircoData.get(2)); 
			paramTypes.add(0);
			params.add((String)fircoData.get(3)); 
			paramTypes.add(0);
			params.add((String)fircoData.get(4)); 
			paramTypes.add(0);
			params.add((String)fircoData.get(5)); 
			paramTypes.add(0);
			params.add((String)fircoData.get(6)); 
			paramTypes.add(0);
			params.add((String)fircoData.get(7)); 
			paramTypes.add(0);
			params.add((String)fircoData.get(8)); 
			paramTypes.add(0);
			params.add((String)fircoData.get(9)); 
			paramTypes.add(0);
			params.add((String)fircoData.get(10)); 
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)fircoData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)fircoData.get(0), new String [] { "FRCSID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)fircoData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)fircoData.get(0), new String [] { "FRCSID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)fircoData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertFercoSoftData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)fircoData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertFercoSoftData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(0));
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
	
	public int updateFircoSoftData(ArrayList fircoData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)fircoData.get(0));
		
		try
		{
				updQry.append(" UPDATE	FircoSoftReqRespDtls  SET		");
				updQry.append("			apiResponse			= ? ,		");//3
				updQry.append("			status				= ? ,		");//4
				updQry.append("			trn					= ? ,		");//5
				updQry.append("			isActive			= ? ,		");//6
				updQry.append("			updatedBy			= ? ,		");//7
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ?, 		");//8
				updQry.append("			apiRequest			= ? 		");//9
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	frcsId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)fircoData.get(3));
				paramTypes.add(0);
				params.add((String)fircoData.get(4));
				paramTypes.add(0);
				params.add((String)fircoData.get(5));
				paramTypes.add(0);
				params.add((String)fircoData.get(6));
				paramTypes.add(0);
				params.add((String)fircoData.get(7));
				paramTypes.add(0);
				params.add((String)fircoData.get(8));
				paramTypes.add(0);
				params.add((String)fircoData.get(9));
				paramTypes.add(0);
				params.add((String)fircoData.get(0));
				paramTypes.add(0);
				params.add((String)fircoData.get(1));
				paramTypes.add(0);
				params.add((String)fircoData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)fircoData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateFercoSoftData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFercoSoftData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(0));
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

	public int insertGenTicketDtls(ArrayList ticketData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ticketData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO txnGenerateTicketAPIReqResDtls (	");
			insQry.append("			groupId,				");
			insQry.append("			userId,					");
			insQry.append("			apiRequest,				");
			insQry.append("			isActive,				");
			insQry.append("			apiStatus,				");
			insQry.append("			createdBy,				");
			insQry.append("			createdUlId, 			");
			insQry.append("			createdDate	) VALUES (	");
			insQry.append("		      ?,					");
			insQry.append("		      ?,			    	");
			insQry.append("		      ?,			    	");
			insQry.append("		      ?,			    	");
			insQry.append("		      ?,			    	");
			insQry.append("		      ?,			    	");
			insQry.append("		      ?,			    	");
			insQry.append("	" + currentdatetime +" )	");//createdDate
			
			params.add((String)ticketData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)ticketData.get(4)); //userId
			paramTypes.add(0);
			params.add((String)ticketData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)ticketData.get(2)); //isActive
			paramTypes.add(0);
			params.add((String)ticketData.get(1)); //apiStatus
			paramTypes.add(0);
			params.add((String)ticketData.get(4)); //createdBy
			paramTypes.add(0);
			params.add((String)ticketData.get(5)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)ticketData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)ticketData.get(0), new String [] { "GENTICKID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)ticketData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)ticketData.get(0), new String [] { "GENTICKID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)ticketData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertGenTicketDtls inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)ticketData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGenTicketDtls", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ticketData.get(0));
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

	public int updateGenTicketDtls(ArrayList ticketData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ticketData.get(0));
		
		try
		{	
			updQry.append("	UPDATE txnGenerateTicketAPIReqResDtls SET	");
			updQry.append("		apiResponse		= ?,	");
			updQry.append("		ticketId		= ?,	");
			updQry.append("		message			= ?,	");
			updQry.append("		apiStatus		= ?,	");
			updQry.append("		isActive		= ?,	");
			updQry.append("		updatedDate		=" + currentdatetime 	+ ",");
			updQry.append("		updatedUlId		= ?,	");
			updQry.append("		updatedBy		= ?		");
			updQry.append(" WHERE						");
			updQry.append("		groupId			= ?	 	");
			updQry.append("	AND	genTickId		= ?		");
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)ticketData.get(3)); //response
			paramTypes.add(0);
			params.add((String)ticketData.get(6)); //ticket_id
			paramTypes.add(0);
			params.add((String)ticketData.get(7)); //message
			paramTypes.add(0);
			params.add((String)ticketData.get(4)); //apiStatus
			paramTypes.add(0);
			params.add((String)ticketData.get(5)); //isActive
			paramTypes.add(0);
			params.add((String)ticketData.get(8)); //updatedUlId
			paramTypes.add(0);
			params.add((String)ticketData.get(1)); //updatedBy
			paramTypes.add(0);
			params.add((String)ticketData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)ticketData.get(2)); //genTickId
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)ticketData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateGenTicketDtls", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ticketData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateGenTicketDtls", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ticketData.get(0));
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

	public int insertCredenceRateData(ArrayList credRateData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)credRateData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO TxnCredenceRateReqResDtls (	");
			insQry.append("			groupId,				"); //0
			insQry.append("			userId,					"); //1
			insQry.append("			apiStatus,				");
			insQry.append("			apiRequest,				");
			insQry.append("			requestId,				");
			insQry.append("			sendCurrencyCode,			");
			insQry.append("			recvCurrencyCode,		"); //6
			insQry.append("			buySell,				");
			insQry.append("			fcAmt,					");
			insQry.append("			isActive,				");
			insQry.append("			createdBy,				");
			insQry.append("			createdUlId,			");
			insQry.append("			createdDate	) VALUES (	"); //13
			insQry.append("		      ?,					");//groupId
			insQry.append("		      ?,			    	");//userId
			insQry.append("		      ?,			    	");//apiStatus
			insQry.append("		      ?,			    	");//apiRequest
			insQry.append("		      ?,			    	");//requestId
			insQry.append("		      ?,			    	");//sendCurrencyCode
			insQry.append("		      ?,			    	");//recvCurrencyCode
			insQry.append("		      ?,			    	");//buySell
			insQry.append("		      ?,			    	");//fcAmt
			insQry.append("		      ?,			    	");//isActive
			insQry.append("		      ?,			    	");//createdBy
			insQry.append("		      ?,			    	");//createdUlId
			insQry.append("	" + currentdatetime +" )	");//createdDate 
			
			params.add((String)credRateData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)credRateData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)credRateData.get(2)); //apiStatus
			paramTypes.add(0);
			params.add((String)credRateData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)credRateData.get(4)); //requestId
			paramTypes.add(0);
			params.add((String)credRateData.get(5)); //sendCurrencyCode
			paramTypes.add(0);
			params.add((String)credRateData.get(6)); //recvCurrencyCode
			paramTypes.add(0);
			params.add((String)credRateData.get(7)); //buySell
			paramTypes.add(0);
			params.add((String)credRateData.get(8)); //fc_amt
			paramTypes.add(0);
			params.add((String)credRateData.get(9)); //isActive
			paramTypes.add(0);
			params.add((String)credRateData.get(10)); //createdBy
			paramTypes.add(0);
			params.add((String)credRateData.get(11)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)credRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)credRateData.get(0), new String [] { "CREDRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)credRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)credRateData.get(0), new String [] { "CREDRATEID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)credRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCredenceRateData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)credRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCredenceRateData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)credRateData.get(0));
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

	public int updateCredenceRateData(ArrayList credRateData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)credRateData.get(0));
		
		try
		{	
			updQry.append("	UPDATE TxnCredenceRateReqResDtls SET	");
			updQry.append("		apiResponse		= ?,	");
			updQry.append("		tokenNo			= ?,	");
			updQry.append("		tokenValidity	= ?,	");
			updQry.append("		rate			= ?,	");
			updQry.append("		fcAmt			= ?,	");
			updQry.append("		fcTotalAmt		= ?,	");
			updQry.append("		maturityDate	= ?,	");
			updQry.append("		message			= ?,	");
			updQry.append("		apiStatus		= ?,	");
			updQry.append("		isActive		= ?,	");
			updQry.append("		tenor			= ?,	");
			updQry.append("		updatedDate		=" + currentdatetime 	+ ",");
			updQry.append("		updatedUlId		= ?,	");
			updQry.append("		updatedBy		= ?,	");
			updQry.append("		apiRequest		= ?		");
			updQry.append(" WHERE						");
			updQry.append("		groupId			= ?	 	");
			updQry.append("	AND	credRateId		= ?		");

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)credRateData.get(2)); //apiResponse
			paramTypes.add(0);
			params.add((String)credRateData.get(3)); //token no
			paramTypes.add(0);
			params.add((String)credRateData.get(4)); //tokenValidaity
			paramTypes.add(0);
			params.add((String)credRateData.get(5)); //rate
			paramTypes.add(0);
			params.add((String)credRateData.get(6)); //fc_amt
			paramTypes.add(0);
			params.add((String)credRateData.get(7)); //fcTotalAmt
			paramTypes.add(0);
			params.add((String)credRateData.get(8)); //maturity_date
			paramTypes.add(0);
			params.add((String)credRateData.get(9)); //message
			paramTypes.add(0);
			params.add((String)credRateData.get(10)); //apiStatus
			paramTypes.add(0);
			params.add((String)credRateData.get(11)); //isActive
			paramTypes.add(0);
			params.add((String)credRateData.get(12)); //tenor
			paramTypes.add(0);
			params.add((String)credRateData.get(13)); //updatedUlId
			paramTypes.add(0);
			params.add((String)credRateData.get(14)); //updatedBy
			paramTypes.add(0);
			params.add((String)credRateData.get(15)); //apiReq
			paramTypes.add(0);
			params.add((String)credRateData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)credRateData.get(1)); //credRateId
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)credRateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateCredenceRateData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)credRateData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCredenceRateData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)credRateData.get(0));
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
	
	public int insertCredenceDealData(ArrayList credDealData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)credDealData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO TxnCredenceDealReqResDtls (	");
			insQry.append("			groupId,				"); //0
			insQry.append("			userId,					"); //1
			insQry.append("			apiStatus,				");
			insQry.append("			apiRequest,				");
			insQry.append("			requestId,				");
			insQry.append("			sendCurrencyCode,		");
			insQry.append("			recvCurrencyCode,		"); //6
			insQry.append("			fcAmt,					");
			insQry.append("			isActive,				");
			insQry.append("			createdBy,				");
			insQry.append("			createdUlId,			");
			insQry.append("			siFlag,					");
			insQry.append("			interimFlag,			");
			insQry.append("			ticketId,				");
			insQry.append("			tokenNo,				");
			insQry.append("			apiName,				");
			insQry.append("			createdDate	) VALUES (	"); //14
			insQry.append("		      ?,					");//groupId
			insQry.append("		      ?,			    	");//userId
			insQry.append("		      ?,			    	");//apiStatus
			insQry.append("		      ?,			    	");//apiRequest
			insQry.append("		      ?,			    	");//requestId
			insQry.append("		      ?,			    	");//sendCurrencyCode
			insQry.append("		      ?,			    	");//recvCurrencyCode
			insQry.append("		      ?,			    	");//fcAmt
			insQry.append("		      ?,			    	");//isActive
			insQry.append("		      ?,			    	");//createdBy
			insQry.append("		      ?,			    	");//createdUlId
			insQry.append("		      ?,			    	");//siFlag
			insQry.append("		      ?,			    	");//interimFlag
			insQry.append("		      ?,			    	");//ticketId
			insQry.append("		      ?,			    	");//tokenNo
			insQry.append("		      ?,			    	");//apiName
			insQry.append("	" + currentdatetime +" )	");//createdDate 
			
			params.add((String)credDealData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)credDealData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)credDealData.get(2)); //apiStatus
			paramTypes.add(0);
			params.add((String)credDealData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)credDealData.get(4)); //requestId
			paramTypes.add(0);
			params.add((String)credDealData.get(5)); //sendCurrencyCode
			paramTypes.add(0);
			params.add((String)credDealData.get(6)); //recvCurrencyCode
			paramTypes.add(0);
			params.add((String)credDealData.get(7)); //fc_amt
			paramTypes.add(0);
			params.add((String)credDealData.get(8)); //isActive
			paramTypes.add(0);
			params.add((String)credDealData.get(9)); //createdBy
			paramTypes.add(0);
			params.add((String)credDealData.get(10)); //createdUlId
			paramTypes.add(0);
			params.add((String)credDealData.get(11)); //siFlag
			paramTypes.add(0);
			params.add((String)credDealData.get(12)); //interimFlag
			paramTypes.add(0);
			params.add((String)credDealData.get(13)); //ticketId
			paramTypes.add(0);
			params.add((String)credDealData.get(14)); //tokenNo
			paramTypes.add(0);
			params.add((String)credDealData.get(15)); //apiName
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)credDealData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)credDealData.get(0), new String [] { "CREDDEALID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)credDealData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)credDealData.get(0), new String [] { "CREDDEALID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)credDealData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCredenceDealData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)credDealData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCredenceDealData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)credDealData.get(0));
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
	
	public int updateCredenceDealData(ArrayList credDealData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)credDealData.get(0));
		
		try
		{	
			updQry.append("	UPDATE TxnCredenceDealReqResDtls SET	");
			updQry.append("		apiResponse		= ?,	");
			updQry.append("		trans_no		= ?,	");
			updQry.append("		rate			= ?,	");
			updQry.append("		fcAmt			= ?,	");
			updQry.append("		fcTotalAmt		= ?,	");
			updQry.append("		maturityDate	= ?,	");
			updQry.append("		message			= ?,	");
			updQry.append("		apiStatus		= ?,	");
			updQry.append("		isActive		= ?,	");
			updQry.append("		tenor			= ?,	");
			updQry.append("		updatedDate		=" + currentdatetime 	+ ",");
			updQry.append("		updatedUlId		= ?,	");
			updQry.append("		updatedBy		= ?,	");
			updQry.append("		apiRequest		= ?,	");
			updQry.append("		requestId		= ?		");
			updQry.append(" WHERE						");
			updQry.append("		groupId			= ?	 	");
			updQry.append("	AND	credDealId		= ?		");

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)credDealData.get(2)); //apiResponse
			paramTypes.add(0);
			params.add((String)credDealData.get(3)); //trans_no
			paramTypes.add(0);
			params.add((String)credDealData.get(4)); //rate
			paramTypes.add(0);
			params.add((String)credDealData.get(5)); //fc_amt
			paramTypes.add(0);
			params.add((String)credDealData.get(6)); //fcTotalAmt
			paramTypes.add(0);
			params.add((String)credDealData.get(7)); //maturity_date
			paramTypes.add(0);
			params.add((String)credDealData.get(8)); //message
			paramTypes.add(0);
			params.add((String)credDealData.get(9)); //apiStatus
			paramTypes.add(0);
			params.add((String)credDealData.get(10)); //isActive
			paramTypes.add(0);
			params.add((String)credDealData.get(11)); //tenor
			paramTypes.add(0);
			params.add((String)credDealData.get(12)); //updatedUlId
			paramTypes.add(0);
			params.add((String)credDealData.get(13)); //updatedBy
			paramTypes.add(0);
			params.add((String)credDealData.get(14)); //apiReq
			paramTypes.add(0);
			params.add((String)credDealData.get(15)); //requestId
			paramTypes.add(0);
			params.add((String)credDealData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)credDealData.get(1)); //credRateId
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)credDealData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateCredenceDealData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)credDealData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCredenceDealData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)credDealData.get(0));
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
	
	public int insertCredenceRateTrackerData(ArrayList credRateData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)credRateData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO CredenceRateTracker (	");
			insQry.append("			groupId,					");//0
			insQry.append("			sendCountryCode,			");//1
			insQry.append("			sendCurrencyCode,			");//2
			insQry.append("			recvCountryCode,			");//3 
			insQry.append("			recvCurrencyCode,			");//4
			insQry.append("			interimCntCode,				");//5
			insQry.append("			interimCurCode,				");//6
			insQry.append("			conversionRate,				");//7
			insQry.append("			conversionRate_S,			");//8
			insQry.append("			conversionRate_I,			");//9
			insQry.append("			rateEventFlag,				");//10
			
			insQry.append("			liveRateFlag_S,				");//11
			insQry.append("			liveRateFlag_I,				");//12
			
			insQry.append("			createdDate	) VALUES (		"); //
			insQry.append("		      ?,						");//groupId
			insQry.append("		      ?,			    		");//sendCountryCode
			insQry.append("		      ?,			    		");//sendCurrencyCode
			insQry.append("		      ?,			    		");//recvCountryCode
			insQry.append("		      ?,			    		");//recvCurrencyCode
			insQry.append("		      ?,			    		");//interimCntCode
			insQry.append("		      ?,			    		");//interimCurCode
			insQry.append("		      ?,			    		");//conversionRate
			insQry.append("		      ?,			    		");//conversionRate_S
			insQry.append("		      ?,			    		");//conversionRate_I
			insQry.append("		      ?,			    		");//rateEventFlag
			
			insQry.append("		      ?,			    		");//liveRateFlag_S
			insQry.append("		      ?,			    		");//liveRateFlag_I
			
			insQry.append("	" + currentdatetime +" )	");//createdDate 
			
			params.add((String)credRateData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)credRateData.get(1)); //sendCountryCode
			paramTypes.add(0);
			params.add((String)credRateData.get(2)); //sendCurrencyCode
			paramTypes.add(0);
			params.add((String)credRateData.get(3)); //recvCountryCode
			paramTypes.add(0);
			params.add((String)credRateData.get(4)); //recvCurrencyCode
			paramTypes.add(0);
			params.add((String)credRateData.get(5)); //interimCntCode
			paramTypes.add(0);
			params.add((String)credRateData.get(6)); //interimCurCode
			paramTypes.add(0);
			params.add((String)credRateData.get(7)); //conversionRate
			paramTypes.add(0);
			params.add((String)credRateData.get(8)); //conversionRate_S
			paramTypes.add(0);
			params.add((String)credRateData.get(9)); //conversionRate_I
			paramTypes.add(0);
			params.add((String)credRateData.get(10)); //rateEventFlag
			paramTypes.add(0);
			
			params.add((String)credRateData.get(11)); //liveRateFlag_S
			paramTypes.add(0);
			params.add((String)credRateData.get(12)); //liveRateFlag_I
			paramTypes.add(0);
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)credRateData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)credRateData.get(0), new String [] { "CRTID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)credRateData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)credRateData.get(0), new String [] { "CRTID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)credRateData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCredenceRateTrackerData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)credRateData.get(0));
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

	public ArrayList getCredenceRateData(ArrayList crtData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		if("ORACLE".equals(SQLRepository.getDatabaseType((String)crtData.get(0))) || "POSTGRE".equals(SQLRepository.getDatabaseType((String)crtData.get(0))) )
			query.append(" SELECT						");
		else
			query.append(" SELECT TOP 1					");
		query.append(" 		a.conversionRate,			");
		query.append(" 		a.conversionRate_S,			");
		query.append(" 		a.conversionRate_I,			");
		query.append(" 		a.rateEventFlag 			");
		//query.append(" 		a.currencyCode 				");
		query.append(" FROM 							");
		query.append(" 		CredenceRateTracker a 		");
		query.append(" WHERE 							");
		query.append(" 		a.groupId = ?				");
		query.append(" AND	a.sendCountryCode = ?		");
		query.append(" AND	a.sendCurrencyCode = ?		");
		query.append(" AND	a.recvCountryCode = ?		");
		query.append(" AND	a.recvCurrencyCode = ?		");
		query.append(" AND	a.rateEventFlag = ?			");
		query.append(" ORDER BY a.createdDate DESC 		");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)crtData.get(0))))
			query.append("  FETCH FIRST 1 rows only   	");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)crtData.get(0))))
			query.append("  LIMIT 1  	");

		params.add((String)crtData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)crtData.get(1));//sendCountryCode
		paramTypes.add(0);
		params.add((String)crtData.get(2));//sendCurrencyCode
		paramTypes.add(0);
		params.add((String)crtData.get(3));//recvCountryCode
		paramTypes.add(0);
		params.add((String)crtData.get(4));//recvCurrencyCode
		paramTypes.add(0);
		params.add((String)crtData.get(5));//rateEventFlag
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)crtData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCredenceRateData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)crtData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getCredenceLiveRateData(ArrayList crtData)
	{
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		if("ORACLE".equals(SQLRepository.getDatabaseType((String)crtData.get(0))) || "POSTGRE".equals(SQLRepository.getDatabaseType((String)crtData.get(0))) )
			query.append(" SELECT						");
		else
			query.append(" SELECT TOP 1					");
		query.append("		'Live Rate' 'type',				");
		query.append("		a.conversionRate_S,				");
		
		
		//query.append("		a.conversionRate_I,			");
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)crtData.get(0))) || "POSTGRE".equals(SQLRepository.getDatabaseType((String)crtData.get(0))) )
			query.append(" (SELECT						");
		else
			query.append(" (SELECT TOP 1					");
		query.append("		a1.conversionRate_I				");	
		query.append(" FROM									");	
		query.append("		CredenceRateTracker a1			");
		query.append(" WHERE								");
		query.append("		a1.groupId = ?					");
		query.append(" AND	a1.sendCountryCode = ?			");
		query.append(" AND	a1.sendCurrencyCode = ?			");
		query.append(" AND	a1.recvCountryCode = ?			");
		query.append(" AND	a1.recvCurrencyCode = ?			");

		query.append(" AND	((a1.liveRateFlag_I = 'Y' AND	a1.rateEventFlag = ?) OR a1.rateEventFlag  ='M')			");
		query.append(" ORDER BY a1.createdDate DESC) conversionRate_I,		");		
		
		query.append("		a.conversionRate				");
		query.append(" FROM									");
		query.append("		CredenceRateTracker a			");
		query.append(" WHERE								");
		query.append("		a.groupId = ?					");
		query.append(" AND	a.sendCountryCode = ?			");
		query.append(" AND	a.sendCurrencyCode = ?			");
		query.append(" AND	a.recvCountryCode = ?			");
		query.append(" AND	a.recvCurrencyCode = ?			");

		query.append(" AND	((a.liveRateFlag_S = 'Y'  AND	a.rateEventFlag = ?	) OR a.rateEventFlag  ='M' )			");
		//query.append(" AND	a.liveRateFlag_I = 'Y'			");

		query.append(" ORDER BY createdDate DESC			");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)crtData.get(0))))
			query.append("  FETCH FIRST 1 rows only   	");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)crtData.get(0))))
			query.append("  LIMIT 1  	");
		
		params.add((String)crtData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)crtData.get(1));//sendCountryCode
		paramTypes.add(0);
		params.add((String)crtData.get(2));//sendCurrencyCode
		paramTypes.add(0);
		params.add((String)crtData.get(3));//recvCountryCode
		paramTypes.add(0);
		params.add((String)crtData.get(4));//recvCurrencyCode
		paramTypes.add(0);
		params.add((String)crtData.get(5));//rateEventFlag
		paramTypes.add(0);	
		
		params.add((String)crtData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)crtData.get(1));//sendCountryCode
		paramTypes.add(0);
		params.add((String)crtData.get(2));//sendCurrencyCode
		paramTypes.add(0);
		params.add((String)crtData.get(3));//recvCountryCode
		paramTypes.add(0);
		params.add((String)crtData.get(4));//recvCurrencyCode
		paramTypes.add(0);
		params.add((String)crtData.get(5));//rateEventFlag
		paramTypes.add(0);
		
		try
		{
			Logger.log("getCredenceLiveRateData query :"+query+": params :"+params+":", "baseRateReport.jsp", "baseRateReport", null, Logger.INFO, (String)crtData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)crtData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCredenceLiveRateData", "baseRateReport.jsp", "baseRateReport", t, Logger.CRITICAL, (String)crtData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int insertGlobalPayData(ArrayList txnData)
	{
		
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			insQry.append(" INSERT INTO  GlobalPayReqResDtls ( 	");
			insQry.append("		groupId,						");//0	
			insQry.append("		userId,							");//1                           
			insQry.append("		rgtn,							");//2	                           
			insQry.append("		merchant_id,					");//3	
			insQry.append("		timestamp,						");//4	
			insQry.append("		order_id,						");//5	
			insQry.append("		account,						");//6	
			insQry.append("		amount,							");//7	
			insQry.append("		currency,						");//8	
			insQry.append("		auto_settle_flag,				");//9	
			insQry.append("		comment1,						");//10	
			insQry.append("		hpp_version,					");//11	
			insQry.append("		hpp_channel,					");//12
			insQry.append("		hpp_lang,						");//13
			insQry.append("		hpp_customer_email,				");//14
			insQry.append("		hpp_customer_mobile,			");//15
			insQry.append("		hpp_billing_street1,			");//16
			insQry.append("		hpp_billing_street2,			");//17
			insQry.append("		hpp_billing_street3,			");//18
			insQry.append("		hpp_billing_city,				");//19	
			insQry.append("		hpp_billing_postalcode,			");//20	
			insQry.append("		hpp_billing_country,			");//21
			insQry.append("		hpp_shipping_street1,			");//22
			insQry.append("		hpp_shipping_street2,			");//23	
			insQry.append("		hpp_shipping_street3,			");//24
			insQry.append("		hpp_shipping_city,				");//25
			insQry.append("		hpp_shipping_state,				");//26
			insQry.append("		hpp_shipping_postalcode,		");//27
			insQry.append("		hpp_shipping_country,			");//28
			insQry.append("		hpp_add_match_indicator,		");//29
			insQry.append("		hpp_chal_req_indicator,			");//30		
			insQry.append("		billing_code,					");//31
			insQry.append("		billing_co,						");//32
			insQry.append("		shipping_code,					");//33
			insQry.append("		shipping_co,					");//34
			insQry.append("		cust_num,						");//35
			insQry.append("		var_ref,						");//36
			insQry.append("		prod_id,						");//37
			insQry.append("		merchant_response_url,			");//38
			insQry.append("		custom_field_name,				");//39
			insQry.append("		sha1hash,						");//40
			insQry.append("		apiRequest,						");//41
			insQry.append("		status,							");//42
			insQry.append("		createdBy,						");
			insQry.append("		createdUlId,					");//43
			insQry.append("		createdDate)					");
			insQry.append("		VALUES	(						");
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							");
			insQry.append("			?,  						");
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							");
			insQry.append("			?,  						");
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							");
			insQry.append("			?,  						");
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							");
			insQry.append("			?,  						");
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							");
			insQry.append("			?,  						");
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							");
			insQry.append("			?,  						");
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							");
			insQry.append("			?,  						");
			insQry.append("			?,  						");
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							"); 
			insQry.append("			?,							");
			insQry.append("			?,  						");
			insQry.append("			?,  						");
			insQry.append("			?,  						");
			insQry.append("			?,  						");
			insQry.append("			?,  						");
			insQry.append("	 " + currentdatetime + ") ");

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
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
			params.add(encDec.encryptE(((String)txnData.get(14)).toUpperCase()));
			paramTypes.add(0);
			params.add(encDec.encryptE((String)txnData.get(15)));
			paramTypes.add(0);
			params.add(encDec.encryptE((String)txnData.get(16)));
			paramTypes.add(0);
			params.add(encDec.encryptE((String)txnData.get(17)));
			paramTypes.add(0);
			params.add((String)txnData.get(18));
			paramTypes.add(0);
			params.add((String)txnData.get(19));
			paramTypes.add(0);
			params.add((String)txnData.get(20));
			paramTypes.add(0);
			params.add((String)txnData.get(21));
			paramTypes.add(0);
			params.add(encDec.encryptE((String)txnData.get(22)));
			paramTypes.add(0);
			params.add(encDec.encryptE((String)txnData.get(23)));
			paramTypes.add(0);
			params.add((String)txnData.get(24));
			paramTypes.add(0);
			params.add((String)txnData.get(25));
			paramTypes.add(0);
			params.add((String)txnData.get(26));
			paramTypes.add(0);
			params.add((String)txnData.get(27));
			paramTypes.add(0);
			params.add((String)txnData.get(28));
			paramTypes.add(0);
			params.add((String)txnData.get(29));
			paramTypes.add(0);
			params.add((String)txnData.get(30));
			paramTypes.add(0);
			params.add((String)txnData.get(31));
			paramTypes.add(0);
			params.add((String)txnData.get(32));
			paramTypes.add(0);
			params.add((String)txnData.get(33));
			paramTypes.add(0);
			params.add((String)txnData.get(34));
			paramTypes.add(0);
			params.add((String)txnData.get(35));
			paramTypes.add(0);
			params.add((String)txnData.get(36));
			paramTypes.add(0);
			params.add((String)txnData.get(37));
			paramTypes.add(0);
			params.add((String)txnData.get(38));
			paramTypes.add(0);
			params.add((String)txnData.get(39));
			paramTypes.add(0);
			params.add((String)txnData.get(40));
			paramTypes.add(0);
			params.add((String)txnData.get(41));
			paramTypes.add(0);
			params.add((String)txnData.get(42));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(43));
			paramTypes.add(0);

			try 
			{
				//Logger.log("TransactionReconciliation Maker Final Queries : "+ insQry +  "  \n  params : "  + params , "TransactionQueries.java", "TransactionQueries", null, Logger.INFO);
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "GPID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "GPID" });
				else
					insertResult = repository.retrieveIdentity(insQry,params,paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertGlobalPayData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnData.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGlobalPayData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateGlobalPayResponse(ArrayList txnData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{	
			updQry.append("	UPDATE GlobalPayReqResDtls SET	");
			updQry.append("		srd				= ?,		");
			updQry.append("		custom_field_name	= ?,	");
			updQry.append("		pasRef			= ?,		");
			updQry.append("		message			= ?,		");
			updQry.append("		avsPostcodeResult	= ?,	");
			updQry.append("		expDate			= ?,		");
			updQry.append("		amount			= ?,		");
			updQry.append("		timestamp		= ?,		");
			updQry.append("		pas_Uuid		= ?,		");
			updQry.append("		testParam		= ?,		");
			updQry.append("		authCode		= ?,		");
			updQry.append("		cardDigits		= ?,		");
			updQry.append("		avsAddressResult = ?,		");
			updQry.append("		cardName		= ?,		");
			updQry.append("		batchId			= ?,		");
			updQry.append("		sha1hash		= ?,		");
			updQry.append("		hppFraudFilterResult = ?,	");
			updQry.append("		cardType		= ?,		");
			updQry.append("		account			= ?,		");
			updQry.append("		merchant_id		= ?,		");
			updQry.append("		order_id		= ?,		");
			updQry.append("		shipping_co		= ?,		");
			updQry.append("		shipping_code	= ?,		");
			updQry.append("		channel			= ?,		");
			updQry.append("		comment1		= ?,		");
			updQry.append("		status			= ?,		");
			updQry.append("		apiResponse		= ?,		");
			updQry.append("		eci				= ?,		");
			updQry.append("		respResult		= ?,		");
			updQry.append("		txnErrMsg		= ?,		");
			updQry.append("		failReason		= ?,		");
			updQry.append("		updatedDate		=" + currentdatetime 	+ ",");
			updQry.append("		updatedUlId		= ?,		");
			updQry.append("		updatedBy		= ?			");
			updQry.append(" WHERE							");
			updQry.append("		groupId			= ?	 		");
			updQry.append("	AND	gpId			= ?			");
			updQry.append("	AND	rgtn			= ?			");

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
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
			params.add((String)txnData.get(15)); 
			paramTypes.add(0);
			params.add((String)txnData.get(16)); 
			paramTypes.add(0);
			params.add((String)txnData.get(17)); 
			paramTypes.add(0);
			params.add((String)txnData.get(18)); 
			paramTypes.add(0);
			params.add((String)txnData.get(19)); 
			paramTypes.add(0);
			params.add((String)txnData.get(20)); 
			paramTypes.add(0);
			params.add((String)txnData.get(21)); 
			paramTypes.add(0);
			params.add((String)txnData.get(22)); 
			paramTypes.add(0);
			params.add((String)txnData.get(23)); 
			paramTypes.add(0);
			params.add((String)txnData.get(24)); 
			paramTypes.add(0);
			params.add((String)txnData.get(25)); 
			paramTypes.add(0);
			params.add((String)txnData.get(26)); 
			paramTypes.add(0);
			params.add((String)txnData.get(27)); 
			paramTypes.add(0);
			params.add((String)txnData.get(28));
			paramTypes.add(0);
			params.add((String)txnData.get(29));
			paramTypes.add(0);
			params.add((String)txnData.get(30));
			paramTypes.add(0);
			params.add((String)txnData.get(31));
			paramTypes.add(0);
			params.add((String)txnData.get(32));
			paramTypes.add(0);
			params.add((String)txnData.get(33));
			paramTypes.add(0);
			params.add((String)txnData.get(34));
			paramTypes.add(0);
			params.add((String)txnData.get(35));
			paramTypes.add(0);
			params.add((String)txnData.get(4)); //updatedUlId
			paramTypes.add(0);
			params.add((String)txnData.get(0)); //updatedBy
			paramTypes.add(0);
			params.add((String)txnData.get(1)); //groupId
			paramTypes.add(0);
			params.add((String)txnData.get(2)); //gpId
			paramTypes.add(0);
			params.add((String)txnData.get(3)); //rgtn
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateGlobalPayResponse", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnData.get(1));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateGlobalPayResponse", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnData.get(1));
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
	
	public int insertICoreDedupeData(ArrayList iCoreData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO ICoreDedupeReqRespDtls (	");
			insQry.append("			groupId,						");//0
			insQry.append("			reqType,						");//1
			insQry.append("			name,							");//2
			insQry.append("			dob,							");//3
			insQry.append("			emailId,						");//4
			insQry.append("			mobileNo,						");//5
			insQry.append("			apiRequest,						");//6
			insQry.append("			status,							");//7
			insQry.append("			isActive,						");//8
			insQry.append("			createdBy,						");
			insQry.append("			createdUlId,					");//9
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
			insQry.append("		      '-7',							");
			insQry.append("		      ?,							");//9
			insQry.append("		 " + currentdatetime +" )	");
		
			
			params.add((String)iCoreData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)iCoreData.get(1)); //reqType
			paramTypes.add(0);
			params.add((String)iCoreData.get(2)); //name
			paramTypes.add(0);
			params.add((String)iCoreData.get(3)); //dob
			paramTypes.add(0);
			params.add((String)iCoreData.get(4)); //emailId
			paramTypes.add(0);
			params.add((String)iCoreData.get(5)); //mobileNo
			paramTypes.add(0);
			params.add((String)iCoreData.get(6)); //apireq
			paramTypes.add(0);
			params.add((String)iCoreData.get(7)); //status
			paramTypes.add(0);
			params.add((String)iCoreData.get(8)); //isactive
			paramTypes.add(0);
			params.add((String)iCoreData.get(9)); //credtedUlid
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)iCoreData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)iCoreData.get(0), new String [] { "ICDID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)iCoreData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)iCoreData.get(0), new String [] { "ICDID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)iCoreData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertFercoSoftData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)iCoreData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertFercoSoftData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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
	
	public int updateICoreDedupeData(ArrayList iCoreData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
		
		try
		{
				updQry.append(" UPDATE	ICoreDedupeReqRespDtls  SET		");
				updQry.append("			apiResponse			= ? ,		");//2
				updQry.append("			resEmailId			= ? ,		");//3
				updQry.append("			resMobileNo			= ? ,		");//4
				updQry.append("			custId1				= ? ,		");//5
				updQry.append("			custId2				= ? ,		");//6
				updQry.append("			custId3				= ? ,		");//7
				updQry.append("			status				= ? ,		");//8
				updQry.append("			updatedBy			= '-7' ,	");
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");//9
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	icdId				= ? 	    ");//1

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)iCoreData.get(2));
				paramTypes.add(0);
				params.add((String)iCoreData.get(3));
				paramTypes.add(0);
				params.add((String)iCoreData.get(4));
				paramTypes.add(0);
				params.add((String)iCoreData.get(5));
				paramTypes.add(0);
				params.add((String)iCoreData.get(6));
				paramTypes.add(0);
				params.add((String)iCoreData.get(7));
				paramTypes.add(0);
				params.add((String)iCoreData.get(8));
				paramTypes.add(0);
				params.add((String)iCoreData.get(9));
				paramTypes.add(0);
				params.add((String)iCoreData.get(0));
				paramTypes.add(0);
				params.add((String)iCoreData.get(1));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)iCoreData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateICoreDedupeData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateICoreDedupeData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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
	
	public int insertCDCIDisbData(ArrayList cdciData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO CDCIDisbReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			txnAmt,							");//3
			insQry.append("			accountNo,						");//4
			insQry.append("			destAccNo,						");//5
			insQry.append("			systemTraceAuditNumber,			");//6
			insQry.append("			apiRequest,						");//7
			insQry.append("			status,							");//8
			insQry.append("			isActive,						");//9
			insQry.append("			createdBy,						");//10
			insQry.append("			createdUlId,					");//11
			insQry.append("			createdDate  )	VALUES	(		");	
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
			insQry.append("		 " + currentdatetime +" )	");//createdDate
		
			
			params.add((String)cdciData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)cdciData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)cdciData.get(2)); //rgtn
			paramTypes.add(0);
			params.add((String)cdciData.get(3)); //txnAmt
			paramTypes.add(0);
			params.add((String)cdciData.get(4)); //accountNo
			paramTypes.add(0);
			params.add((String)cdciData.get(5)); //destAccNo
			paramTypes.add(0);
			params.add((String)cdciData.get(6)); //systemTraceAuditNumber
			paramTypes.add(0);
			params.add((String)cdciData.get(7)); //apiRequest
			paramTypes.add(0);
			params.add((String)cdciData.get(8)); //status
			paramTypes.add(0);
			params.add((String)cdciData.get(9)); //isActive
			paramTypes.add(0);
			params.add((String)cdciData.get(10)); //createdBy
			paramTypes.add(0);
			params.add((String)cdciData.get(11)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "CDDSID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "CDDSID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)cdciData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCDCIDisbData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)cdciData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCDCIDisbData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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
	
	public int updateCDCIDisbData(ArrayList cdciData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{
			updQry.append(" UPDATE	CDCIDisbReqResDtls SET			");
			updQry.append("			apiResponse			= ? ,		");//3							
			updQry.append("			responseCode		= ? ,		");//4
			updQry.append("			availBalance		= ? ,		");//5
			updQry.append("			floatBalance		= ? ,		");//6
			updQry.append("			usrDefBalance		= ? ,		");//7
			updQry.append("			balCurrencyCode		= ? ,		");//8
			updQry.append("			status				= ? ,		");//9
			updQry.append("			updatedBy			= ? ,		");//10
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ?, 		");//11
			updQry.append("			apiRequest			= ?, 		");//12			
			updQry.append("			procCode			= ?, 		");//13
			updQry.append("			authNum				= ?, 		");//14
			updQry.append("			localTxnDtTime		= ?, 		");//15
			updQry.append("			captureDt			= ?, 		");//16
			updQry.append("			funcCode			= ?, 		");//17
			updQry.append("			acqInstIdenCode		= ?, 		");//18
			updQry.append("			extendedPAN			= ?, 		");//19
			updQry.append("			conversationRate	= ?, 		");//20
			updQry.append("			charges				= ?, 		");//21
			updQry.append("			deliveryChannelCtrlID= ?, 		");//22
			updQry.append("			addnDataPvt125		= ? ,		");//23
			updQry.append("			messageType			= ? 		");//24
			updQry.append(" WHERE	groupId				= ? 		");//0
			updQry.append(" 	AND	userId				= ? 	    ");//1
			updQry.append(" 	AND	cddsId				= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)cdciData.get(3));//apiResponse
			paramTypes.add(0);
			params.add((String)cdciData.get(4));//responseCode
			paramTypes.add(0);
			params.add((String)cdciData.get(5));//availBalance
			paramTypes.add(0);
			params.add((String)cdciData.get(6));//floatBalance
			paramTypes.add(0);
			params.add((String)cdciData.get(7));//usrDefBalance
			paramTypes.add(0);
			params.add((String)cdciData.get(8));//balCurrencyCode
			paramTypes.add(0);
			params.add((String)cdciData.get(9));//status
			paramTypes.add(0);
			params.add((String)cdciData.get(10));//updatedBy
			paramTypes.add(0);
			params.add((String)cdciData.get(11));//updatedUlId
			paramTypes.add(0);
			params.add((String)cdciData.get(12));//apiRequest
			paramTypes.add(0);
			
			params.add((String)cdciData.get(13));//procCode
			paramTypes.add(0);
			params.add((String)cdciData.get(14));//authNum
			paramTypes.add(0);
			params.add((String)cdciData.get(15));//localTxnDtTime
			paramTypes.add(0);
			params.add((String)cdciData.get(16));//captureDt
			paramTypes.add(0);
			params.add((String)cdciData.get(17));//funcCode
			paramTypes.add(0);
			params.add((String)cdciData.get(18));//acqInstIdenCode
			paramTypes.add(0);
			params.add((String)cdciData.get(19));//extendedPAN
			paramTypes.add(0);
			params.add((String)cdciData.get(20));//conversationRate
			paramTypes.add(0);
			params.add((String)cdciData.get(21));//charges
			paramTypes.add(0);
			params.add((String)cdciData.get(22));//deliveryChannelCtrlID
			paramTypes.add(0);
			params.add((String)cdciData.get(23));//addnDataPvt125
			paramTypes.add(0);
			params.add((String)cdciData.get(24));//messageType
			paramTypes.add(0);
			
			params.add((String)cdciData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)cdciData.get(1));//userId
			paramTypes.add(0);
			params.add((String)cdciData.get(2));//cddsId
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)cdciData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateCDCIDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCDCIDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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
	
	public int insertIMPSDisbData(ArrayList impsData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)impsData.get(0));
		
		try
		{				
			insQry.append(" INSERT INTO IMPSDisbReqRespDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			accountNo,						");//3
			insQry.append("			ifscCode,						");//4
			insQry.append("			amount,							");//5
			insQry.append("			apiRequest,						");//6
			insQry.append("			status,							");//7
			insQry.append("			isActive,						");//8
			insQry.append("			createdBy,						");//1
			insQry.append("			createdUlId,					");//9

			insQry.append("			channelCode,					");//10
			insQry.append("			channelId,						");//11
			insQry.append("			productCode,					");//12
			insQry.append("			intermediaryBank,				");//13
			insQry.append("			passCode,						");//14
			insQry.append("			beneAcno,						");//15			
			insQry.append("			nriSysTranRefNo,				");//16
			insQry.append("			originatorAccNo,				");//17	
			insQry.append("			purpose,						");//18	
			insQry.append("			remarks,						");//19			
			insQry.append("			localTxnDtTime,					");//20

			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		      ?,							");//groupId 
			insQry.append("		      ?,			    			");//userId	 
			insQry.append("		      ?,			    			");//rgtn 
			insQry.append("		      ?,			    			");//accountNo	 
			insQry.append("		      ?,							");//ifscCode	 
			insQry.append("		      ?,							");//amount    
			insQry.append("		      ?,							");//apiRequest	 
			insQry.append("		      ?,							");//status	 
			insQry.append("		      ?,							");//isActive	 
			insQry.append("		      ?,							");//createdBy	 
			insQry.append("		      ?,							");//createdUlId
			
			insQry.append("			  ?,							");//channelCode
			insQry.append("			  ?,							");//channelId
			insQry.append("			  ?,							");//productCode
			insQry.append("			  ?,							");//intermediaryBank
			insQry.append("			  ?,							");//passCode
			insQry.append("		 	  ?,							");//beneAcno
			insQry.append("			  ?,							");//nriSysTranRefNo
			insQry.append("			  ?,							");//originatorAccNo
			insQry.append("			  ?,							");//purpose
			insQry.append("			  ?,							");//remarks
			insQry.append("			  ?,							");//localTxnDtTime
			insQry.append("		 " + currentdatetime +" )	");//createdDate
			
			params.add((String)impsData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)impsData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)impsData.get(2)); //rgtn
			paramTypes.add(0);
			params.add((String)impsData.get(3)); //accountNo
			paramTypes.add(0);
			params.add((String)impsData.get(4)); //ifscCode
			paramTypes.add(0);
			params.add((String)impsData.get(5)); //amount
			paramTypes.add(0);
			params.add((String)impsData.get(6)); //apiRequest
			paramTypes.add(0);
			params.add((String)impsData.get(7)); //status
			paramTypes.add(0);
			params.add((String)impsData.get(8)); //isActive
			paramTypes.add(0);
			params.add((String)impsData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)impsData.get(9)); //createdUlId
			paramTypes.add(0);
			
			params.add((String)impsData.get(10)); //channelCode
			paramTypes.add(0);
			params.add((String)impsData.get(11)); //channelId
			paramTypes.add(0);
			params.add((String)impsData.get(12)); //productCode
			paramTypes.add(0);
			params.add((String)impsData.get(13)); //intermediaryBank
			paramTypes.add(0);
			params.add((String)impsData.get(14)); //passCode
			paramTypes.add(0);
			params.add((String)impsData.get(15)); //beneAcno
			paramTypes.add(0);
			params.add((String)impsData.get(16)); //nriSysTranRefNo
			paramTypes.add(0);
			params.add((String)impsData.get(17)); //originatorAccNo
			paramTypes.add(0);
			params.add((String)impsData.get(18)); //purpose
			paramTypes.add(0);
			params.add((String)impsData.get(19)); //remarks
			paramTypes.add(0);
			params.add((String)impsData.get(20)); //localTxnDtTime
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)impsData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)impsData.get(0), new String [] { "IMDSID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)impsData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)impsData.get(0), new String [] { "IMDSID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)impsData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertIMPSDisbData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)impsData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertIMPSDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	
	public int updateIMPSDisbData(ArrayList impsData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)impsData.get(0));
		
		try
		{
				updQry.append(" UPDATE	IMPSDisbReqRespDtls  SET		");
				updQry.append("			apiResponse			= ? ,		");//3							
				updQry.append("			actCode				= ? ,		");//4
				updQry.append("			responseText		= ? ,		");//5
				updQry.append("			bankRRN				= ? ,		");//6
				updQry.append("			beneName			= ? ,		");//7
				updQry.append("			tranRefNo			= ? ,		");//8
				updQry.append("			status				= ? ,		");//9
				updQry.append("			isActive			= ? ,		");//10
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ?, 		");//11
				updQry.append("			apiRequest			= ? 		");//12
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	imdsId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)impsData.get(3));
				paramTypes.add(0);
				params.add((String)impsData.get(4));
				paramTypes.add(0);
				params.add((String)impsData.get(5));
				paramTypes.add(0);
				params.add((String)impsData.get(6));
				paramTypes.add(0);
				params.add((String)impsData.get(7));
				paramTypes.add(0);
				params.add((String)impsData.get(8));
				paramTypes.add(0);
				params.add((String)impsData.get(9));
				paramTypes.add(0);
				params.add((String)impsData.get(10));
				paramTypes.add(0);
				params.add((String)impsData.get(1));
				paramTypes.add(0);
				params.add((String)impsData.get(11));
				paramTypes.add(0);
				params.add((String)impsData.get(12));
				paramTypes.add(0);
				
				params.add((String)impsData.get(0));
				paramTypes.add(0);
				params.add((String)impsData.get(1));
				paramTypes.add(0);
				params.add((String)impsData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)impsData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateIMPSDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateIMPSDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	
	public int insertFircoSoftKYCData(ArrayList fircoData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)fircoData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO TxnFircoReqRespDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			firstName,						");//2
			insQry.append("			lastName,						");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			status,							");//5
			insQry.append("			isActive,						");//6
			insQry.append("			createdBy,						");//7
			insQry.append("			createdUlId,					");//8
			insQry.append("			reqForType,						");//9
			insQry.append("			eventName,						");//10
			insQry.append("			reqType,						");//11
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		      ?,							");//0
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
			insQry.append("		 " + currentdatetime +" )	");//createdDate
		
			
			params.add((String)fircoData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)fircoData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)fircoData.get(2)); //rgtn
			paramTypes.add(0);
			params.add((String)fircoData.get(3)); //firstName
			paramTypes.add(0);
			params.add((String)fircoData.get(4)); //lastname
			paramTypes.add(0);
			params.add((String)fircoData.get(5)); //apireq
			paramTypes.add(0);
			params.add((String)fircoData.get(6)); //status
			paramTypes.add(0);
			params.add((String)fircoData.get(7)); //isactive
			paramTypes.add(0);
			params.add((String)fircoData.get(8)); //createdBy
			paramTypes.add(0);
			params.add((String)fircoData.get(9)); //credtedUlid
			paramTypes.add(0);
			params.add((String)fircoData.get(10)); //reqForFlag
			paramTypes.add(0);
			params.add((String)fircoData.get(11)); //eventName
			paramTypes.add(0);
			params.add((String)fircoData.get(12)); //reqType
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)fircoData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)fircoData.get(0), new String [] { "FRCSID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)fircoData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)fircoData.get(0), new String [] { "FRCSID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)fircoData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertFircoSoftKYCData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)fircoData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertFircoSoftKYCData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(0));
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
	
	public int updateFircoSoftKYCData(ArrayList fircoData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)fircoData.get(0));
		String groupId = (String) fircoData.get(0);
		
		try
		{
				updQry.append(" UPDATE	TxnFircoReqRespDtls  SET		");
				updQry.append("			apiResponse			= ? ,		");//3
				updQry.append("			status				= ? ,		");//4
				updQry.append("			isActive			= ? ,		");//5
				updQry.append("			updatedBy			= ? ,		");//6
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ?,		");//7
				updQry.append("			apiRequest			= ?,		");//8
				updQry.append("			reqType				= ? 		");//9
				updQry.append(" WHERE	groupId				= ? 		");//0
				//updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	frcsId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)fircoData.get(3));
				paramTypes.add(0);
				params.add((String)fircoData.get(4));
				paramTypes.add(0);
				params.add((String)fircoData.get(5));
				paramTypes.add(0);
				params.add((String)fircoData.get(6));
				paramTypes.add(0);
				params.add((String)fircoData.get(7));
				paramTypes.add(0);
				params.add((String)fircoData.get(8));
				paramTypes.add(0);
				params.add((String)fircoData.get(9));
				paramTypes.add(0);
				params.add((String)fircoData.get(0));
				paramTypes.add(0);
				//params.add((String)fircoData.get(1));
				//paramTypes.add(0);
				params.add((String)fircoData.get(2));
				paramTypes.add(0);
				
				try 
				{
					Logger.log("updateFircoSoftKYCData updQry :"+updQry+": param :"+params+":", "Integrations.java", "Integrations", null, Logger.INFO, (String)fircoData.get(0));
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)fircoData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateFircoSoftKYCData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFircoSoftKYCData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(0));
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
	
	public int insertCDCIBalInqData(ArrayList cdciData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO CDCIBlncInqReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			txnAmt,							");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			insQry.append("			isActive,						");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdUlId,					");//7
			insQry.append("			accountType,					");//8
			insQry.append("			accountNo,						");//9
			insQry.append("			createdDate  )	VALUES	(		");	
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
			insQry.append("		 " + currentdatetime +" )	");//createdDate
		
			
			params.add((String)cdciData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)cdciData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)cdciData.get(2)); //txnAmt
			paramTypes.add(0);
			params.add((String)cdciData.get(3)); //REQ
			paramTypes.add(0);
			params.add((String)cdciData.get(4)); //Status
			paramTypes.add(0);
			params.add((String)cdciData.get(5)); //isactive
			paramTypes.add(0);
			params.add((String)cdciData.get(6)); //createdBy
			paramTypes.add(0);
			params.add((String)cdciData.get(7)); //createdUlid
			paramTypes.add(0);
			params.add((String)cdciData.get(8)); //accountType
			paramTypes.add(0);
			params.add((String)cdciData.get(9)); //accountNo
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "CDINQID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "CDINQID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)cdciData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCDCIDisbData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)cdciData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCDCIDisbData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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
	
	public int updateCDCIBalInqData(ArrayList cdciData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{
				updQry.append(" UPDATE	CDCIBlncInqReqResDtls SET		");
				updQry.append("			apiResponse			= ? ,		");//3							
				updQry.append("			responseCode		= ? ,		");//4
				updQry.append("			ledgerBalance		= ? ,		");//5
				updQry.append("			availBalance		= ? ,		");//6
				updQry.append("			fundsInClearing		= ? ,		");//7
				updQry.append("			fFDBalance			= ? ,		");//8
				updQry.append("			userDefinedBalance	= ? ,		");//9
				updQry.append("			currency			= ? ,		");//10
				updQry.append("			status				= ? ,		");//11
				updQry.append("			updatedBy			= ? ,		");//12
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ?, 		");//13
				updQry.append("			apiRequest			= ?, 		");//14
				updQry.append("			systemTraceAuditNumber= ? 		");//15
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	cdInqId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)cdciData.get(3));
				paramTypes.add(0);
				params.add((String)cdciData.get(4));
				paramTypes.add(0);
				params.add((String)cdciData.get(5));
				paramTypes.add(0);
				params.add((String)cdciData.get(6));
				paramTypes.add(0);
				params.add((String)cdciData.get(7));
				paramTypes.add(0);
				params.add((String)cdciData.get(8));
				paramTypes.add(0);
				params.add((String)cdciData.get(9));
				paramTypes.add(0);
				params.add((String)cdciData.get(10));
				paramTypes.add(0);
				params.add((String)cdciData.get(11));
				paramTypes.add(0);
				params.add((String)cdciData.get(12));
				paramTypes.add(0);
				params.add((String)cdciData.get(13));
				paramTypes.add(0);
				params.add((String)cdciData.get(14));
				paramTypes.add(0);
				params.add((String)cdciData.get(2));
				paramTypes.add(0);
				params.add((String)cdciData.get(0));
				paramTypes.add(0);
				params.add((String)cdciData.get(1));
				paramTypes.add(0);
				params.add((String)cdciData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)cdciData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateCDCIDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCDCIDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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
	
	public int insertGlobalPayRefundData(ArrayList globalPayRefundData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)globalPayRefundData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO GlobalPayRefundReqResDtls (		");
			insQry.append("			groupId,						");
			insQry.append("			userId,							");
			insQry.append("			gpId,							");
			insQry.append("			rgtn,							");
			insQry.append("			merchant_id,					");
			insQry.append("			timestamp,						");
			insQry.append("			order_id,						");
			insQry.append("			account,						");
			insQry.append("			amount,							");
			insQry.append("			currency,						");
			insQry.append("			parseRef,						");
			insQry.append("			authCode,						");
			insQry.append("			strRefundSHA1Hash,				");
			insQry.append("			strSHA1HashVal,					");
			insQry.append("			apiRequest,						");
			insQry.append("			roleId,							");
			insQry.append("			sharedSecret,					");
			insQry.append("			rebatePassword,					");
			insQry.append("			status,							");
			insQry.append("			createdBy,						");
			insQry.append("			createdUlId,					");
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		    ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,");
			insQry.append("		 " + currentdatetime +" )	");//createdDate
		
			
			params.add((String)globalPayRefundData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(2)); //gpId
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(3)); //rgtn
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(4)); //merchant_id
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(5)); //timestamp
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(6)); //order_id
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(7)); //account
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(8)); //amount
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(9)); //currency
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(10)); //parseRef
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(11)); //authCode
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(12)); //strRefundSHA1Hash
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(13)); //strSHA1HashVal
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(14)); //apiRequest
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(15)); //roleId
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(16)); //sharedSecret
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(17)); //rebatePassword
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(18)); //status
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(19)); //createdBy
			paramTypes.add(0);
			params.add((String)globalPayRefundData.get(20)); //createdUlid
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)globalPayRefundData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)globalPayRefundData.get(0), new String [] { "GPRID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)globalPayRefundData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)globalPayRefundData.get(0), new String [] { "GPRID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)globalPayRefundData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertGlobalPayRefundData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)globalPayRefundData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGlobalPayRefundData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)globalPayRefundData.get(0));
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
	
	public int updateGlobalPayRefundData(ArrayList globalPayRefundData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)globalPayRefundData.get(0));
		
		try
		{
				updQry.append(" UPDATE	GlobalPayRefundReqResDtls SET		");
				updQry.append("			apiResponse			= ? ,		");						
				updQry.append("			status				= ? ,		");
				updQry.append("			updatedBy			= ? ,		");
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");
				updQry.append(" WHERE	groupId				= ? 		");
				updQry.append(" 	AND	userId				= ? 	    ");
				updQry.append(" 	AND	gprId				= ? 	    ");

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)globalPayRefundData.get(3));
				paramTypes.add(0);
				params.add((String)globalPayRefundData.get(4));
				paramTypes.add(0);
				params.add((String)globalPayRefundData.get(5));
				paramTypes.add(0);
				params.add((String)globalPayRefundData.get(6));
				paramTypes.add(0);
				params.add((String)globalPayRefundData.get(0));
				paramTypes.add(0);
				params.add((String)globalPayRefundData.get(1));
				paramTypes.add(0);
				params.add((String)globalPayRefundData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)globalPayRefundData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateGlobalPayRefundData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)globalPayRefundData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateGlobalPayRefundData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)globalPayRefundData.get(0));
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
	
	public int updateNetVerifyDeleteResponse(ArrayList jumioData)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{				
			updQry.append(" UPDATE	TxnJumioNetverifyDtls  SET	");
			updQry.append("		delApiRequest			= ?,	"); 
			updQry.append("		delApiResponse			= ?,	"); 
			updQry.append("		isDocDeleted			= ?,	"); 
			updQry.append("		updatedBy				= ?,	");
			updQry.append("		updatedUlId				= ?		");
			updQry.append(" WHERE	transactionReference= ?		");				
			updQry.append(" AND		groupId				= ?		");
	
			params.add((String)jumioData.get(3));//delApiRequest
			paramTypes.add(0);
			params.add((String)jumioData.get(4));//delApiResponse
			paramTypes.add(0);
			params.add((String)jumioData.get(5));//isDocDeleted
			paramTypes.add(0);
			params.add((String)jumioData.get(1));//updatedBy
			paramTypes.add(0);
			params.add((String)jumioData.get(6));//updatedUlId
			paramTypes.add(0);			
			params.add(((String)jumioData.get(2))); //transactionReference
			paramTypes.add(0);
			params.add(((String)jumioData.get(0))); //groupId
			paramTypes.add(0);
	
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)jumioData.get(0));					
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateNetVerifyDeleteResponse", "Integrations.java", "Integrations", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry      = null;
			params      = null;
			paramTypes  = null;
		}
		
		return updateResult;
	}
	
	public int updateShuftiProDeleteResponse(ArrayList resData)
	{	      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)resData.get(0));
		
		try
		{
			updQry.append(" UPDATE	TxnShuftiProReqResDtls  SET		");
			updQry.append("			isDocDeleted		= ? ,		");//2
			updQry.append("			delapiResponse		= ? ,		");//4	
			updQry.append("			updatedBy			= ? ,		");//1
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//5
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	reference			= ? 	    ");//2


			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)resData.get(3));//isDocDeleted
			paramTypes.add(0);
			params.add((String)resData.get(4));//apiResponse
			paramTypes.add(0);
			params.add((String)resData.get(1));//updatedBy
			paramTypes.add(0);
			params.add((String)resData.get(5));//updatedUlId
			paramTypes.add(0);
			params.add((String)resData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)resData.get(2));//refernceId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)resData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateShuftiProData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)resData.get(0));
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
	
	public int updateICoreDateInquiryIntegration(ArrayList iCoreData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
		
		try
		{
				updQry.append(" UPDATE	ICoreReqRespDtls  SET			");
				updQry.append("			apiResponse			= ? ,		");//2
				updQry.append("			successFlag			= ? ,		");//3
				updQry.append("			kycFlag				= ? ,		");//4
				updQry.append("			kycDate				= ? ,		");//5
				updQry.append("			suspendFlg			= ? ,		");//6
				updQry.append("			status				= ? ,		");//7
				//updQry.append("			apiStatus			= ? ,		");//8				
				updQry.append("			updatedBy			= ? ,		");//
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");//9
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	icoreId				= ? 	    ");//1
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)iCoreData.get(2));
				paramTypes.add(0);
				params.add((String)iCoreData.get(3));
				paramTypes.add(0);
				params.add((String)iCoreData.get(4));
				paramTypes.add(0);
				params.add((String)iCoreData.get(5));
				paramTypes.add(0);
				params.add((String)iCoreData.get(6));
				paramTypes.add(0);
				params.add((String)iCoreData.get(7));
				paramTypes.add(0);
				params.add((String)iCoreData.get(8));
				paramTypes.add(0);
				params.add((String)iCoreData.get(9));
				paramTypes.add(0);
				params.add((String)iCoreData.get(0));
				paramTypes.add(0);
				params.add((String)iCoreData.get(1));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)iCoreData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateICoreDateInquiryIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateICoreDateInquiryIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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
	
	public int insertCDCITransactionData(ArrayList cdciData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO CDCITransactionReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			txnAmt,							");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			insQry.append("			isActive,						");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdUlId,					");//7
			
			insQry.append("			conversationRate,				");//8
			insQry.append("			accNum,							");//9
			insQry.append("			destAccNum,						");//10
			insQry.append("			rgtn,							");//11
			insQry.append("			extendedPAN,					");//12
			insQry.append("			acqInstIdenCode,				");//13
			insQry.append("			charges,						");//14
			
			insQry.append("			createdDate  )	VALUES	(		");	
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
			insQry.append("		      ?,							");//15
			insQry.append("		 " + currentdatetime +" )	");//createdDate
		
			
			params.add((String)cdciData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)cdciData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)cdciData.get(2)); //txnAmt
			paramTypes.add(0);
			params.add((String)cdciData.get(3)); //REQ
			paramTypes.add(0);
			params.add((String)cdciData.get(4)); //Status
			paramTypes.add(0);
			params.add((String)cdciData.get(5)); //isactive
			paramTypes.add(0);
			params.add((String)cdciData.get(6)); //createdBy
			paramTypes.add(0);
			params.add((String)cdciData.get(7)); //createdUlid
			paramTypes.add(0);
			
			params.add((String)cdciData.get(8)); //convRate
			paramTypes.add(0);
			params.add((String)cdciData.get(9)); //AccNum
			paramTypes.add(0);
			params.add((String)cdciData.get(10)); //DestAccNum
			paramTypes.add(0);
			params.add((String)cdciData.get(11)); //rgtn
			paramTypes.add(0);
			params.add((String)cdciData.get(12)); //extendedPAN
			paramTypes.add(0);
			params.add((String)cdciData.get(13)); //acqInstIdenCode
			paramTypes.add(0);
			params.add((String)cdciData.get(14)); //Charges
			paramTypes.add(0);
			params.add((String)cdciData.get(15)); //authNum
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "CDCITXNID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "CDCITXNID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)cdciData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCDCITransactionData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)cdciData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCDCITransactionData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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
	
	public int updateCDCITransactionData(ArrayList cdciData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{
				updQry.append(" UPDATE	CDCITransactionReqResDtls SET		");
				updQry.append("			apiResponse			= ? ,		");//3							
				updQry.append("			responseCode		= ? ,		");//4
				updQry.append("			actCode				= ? ,		");//5
				updQry.append("			ledgerBalance		= ? ,		");//6
				updQry.append("			availBalance		= ? ,		");//7
				updQry.append("			floatBal			= ? ,		");//8
				updQry.append("			fFDBalance			= ? ,		");//9
				updQry.append("			userDefinedBalance	= ? ,		");//10
				updQry.append("			currency			= ? ,		");//11
				updQry.append("			addnDataPvt125		= ? ,		");//12
				updQry.append("			status				= ? ,		");//13
				updQry.append("			systemTraceAuditNumber	= ? ,	");//14
				updQry.append("			updatedBy			= ? ,		");//15
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ?, 		");//16
				updQry.append("			procCode 			= ? 		");//17
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	cdciTxnId			= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)cdciData.get(3));
				paramTypes.add(0);
				params.add((String)cdciData.get(4));
				paramTypes.add(0);
				params.add((String)cdciData.get(5));
				paramTypes.add(0);
				params.add((String)cdciData.get(6));
				paramTypes.add(0);
				params.add((String)cdciData.get(7));
				paramTypes.add(0);
				params.add((String)cdciData.get(8));
				paramTypes.add(0);
				params.add((String)cdciData.get(9));
				paramTypes.add(0);
				params.add((String)cdciData.get(10));
				paramTypes.add(0);
				params.add((String)cdciData.get(11));
				paramTypes.add(0);
				params.add((String)cdciData.get(12));
				paramTypes.add(0);
				params.add((String)cdciData.get(13));
				paramTypes.add(0);
				params.add((String)cdciData.get(14));
				paramTypes.add(0);
				params.add((String)cdciData.get(15));
				paramTypes.add(0);
				params.add((String)cdciData.get(16));
				paramTypes.add(0);
				params.add((String)cdciData.get(17));
				paramTypes.add(0);
				params.add((String)cdciData.get(0));
				paramTypes.add(0);
				params.add((String)cdciData.get(1));
				paramTypes.add(0);
				params.add((String)cdciData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)cdciData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateCDCIDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCDCIDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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

	public int updateICoreDateUpdIntegration(ArrayList iCoreData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
		
		try
		{
				updQry.append(" UPDATE	ICoreReqRespDtls  SET		");
				updQry.append("			apiResponse			= ? ,		");//2
				updQry.append("			kycMsg				= ? ,		");//3
				updQry.append("			isKYCUpdated		= ? ,		");//4
				updQry.append("			status				= ? ,		");//5
				updQry.append("			updatedBy			= '-7' ,	");//
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");//6
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	icoreId				= ? 	    ");//1

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)iCoreData.get(2));
				paramTypes.add(0);
				params.add((String)iCoreData.get(3));
				paramTypes.add(0);
				params.add((String)iCoreData.get(4));
				paramTypes.add(0);
				params.add((String)iCoreData.get(5));
				paramTypes.add(0);
				params.add((String)iCoreData.get(6));
				paramTypes.add(0);
				params.add((String)iCoreData.get(0));
				paramTypes.add(0);
				params.add((String)iCoreData.get(1));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)iCoreData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateICoreDateUpdIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateICoreDateUpdIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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
	
	public int updateFircoTrustCallbackData(ArrayList fircoData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)fircoData.get(6));
		
		try
		{
				updQry.append(" UPDATE	FircoSoftReqRespDtls  SET		");
				updQry.append("			callbackResponse	= ? ,		");//3
				updQry.append("			resMessage			= ? ,		");//3
				updQry.append("			resMessageStatus	= ? ,		");//3
				updQry.append("			KYCStatus			= ? ,		");//3
				updQry.append("			updatedBy			= ? ,		");//7
				updQry.append("			updatedDate			= " + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//8
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	trn					= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)fircoData.get(0));
				paramTypes.add(0);
				params.add((String)fircoData.get(1));
				paramTypes.add(0);
				params.add((String)fircoData.get(2));
				paramTypes.add(0);
				params.add((String)fircoData.get(3));
				paramTypes.add(0);
				params.add((String)fircoData.get(4));
				paramTypes.add(0);
				params.add((String)fircoData.get(5));
				paramTypes.add(0);
				params.add((String)fircoData.get(6));
				paramTypes.add(0);
				params.add((String)fircoData.get(7));
				paramTypes.add(0);
				params.add((String)fircoData.get(8));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)fircoData.get(6));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateFircoTrustCallbackData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(6));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFircoTrustCallbackData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(6));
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

	public ArrayList getCDCIDisbData(ArrayList inquiryData)
	{
		String groupId = inquiryData.get(0) == null ? "" : (String) inquiryData.get(0);
		String rgtn = inquiryData.get(1) == null ? "" : (String) inquiryData.get(1);
//		txnRefno = inquiryData.get(2) == null ? "" : inquiryData.get(2);
//		mandateType = inquiryData.get(3) == null ? "" : inquiryData.get(3);
//		attemptCnt = inquiryData.get(4) == null ? "" : inquiryData.get(4);
		
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRE".equals(SQLRepository.getDatabaseType(groupId)) ) {
			query.append(" SELECT						");
		} else {
			query.append(" SELECT TOP 1					");
		}		
		query.append("			cddsId,					");//0
		query.append("			groupId,				");//1
		query.append("			userId,					");//2
		query.append("			rgtn,					");//3
		query.append("			txnAmt,					");//4
		query.append("			accountNo,				");//5
		query.append("			destAccNo,				");//6
		query.append("			status,					");//7
		query.append("			procCode,				");//8
		query.append("			authNum,				");//9
		query.append("			localTxnDtTime,			");//10
		query.append("			captureDt,				");//11
		query.append("			funcCode,				");//12
		query.append("			acqInstIdenCode,		");//13
		query.append("			extendedPAN,			");//14
		query.append("			conversationRate,		");//15
		query.append("			charges,				");//16
		query.append("			deliveryChannelCtrlID,	");//17
		query.append("			addnDataPvt125,  		");//18
		query.append("			messageType,  			");//19
		query.append("			apiRequest  			");//20
		query.append(" FROM								");
		query.append("		CDCIDisbReqResDtls			");
		query.append(" WHERE					  		");
		query.append("		groupId = ?					");
		query.append(" AND	rgtn = ?					");	
		query.append(" ORDER BY	cddsId DESC				");	
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("  FETCH FIRST 1 rows only  	");
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("  LIMIT 1 	");
		}
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCDCIDisbData", "Integerations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
 
		return result;
	}

	public int insertCDCIFundTransferStatusInquiry(ArrayList cdciData)
	{     
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		

		String groupId = (String) cdciData.get(0);
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try
		{		
			insQry.append(" INSERT INTO CDCIDisbStatusCheckReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			status,							");//3
			insQry.append("			isActive,						");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdUlId,					");//7
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		    ?, ?, ?, ?, ?, ?, ?, ?, 		");
			insQry.append("		 " + currentdatetime +" )	");//createdDate		
			
			params.add(groupId); //groupId
			paramTypes.add(0);
			params.add(cdciData.get(1)); //userId
			paramTypes.add(0);
			params.add(cdciData.get(2)); //rgtn
			paramTypes.add(0);
			params.add(cdciData.get(3)); //status
			paramTypes.add(0);
			params.add(cdciData.get(4)); //isActive
			paramTypes.add(0);
			params.add(cdciData.get(5)); //apiRequest
			paramTypes.add(0);
			params.add(cdciData.get(6)); //createdBy
			paramTypes.add(0);
			params.add(cdciData.get(7)); //createdUlId
			paramTypes.add(0);
			 
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String [] { "CDCISTATUSID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, groupId, new String [] { "CDCISTATUSID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCDCIFundTransferStatusInquiry inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCDCIFundTransferStatusInquiry outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		}
		
		return insertResult;
	}
	
	public int updateCDCIFundTransferStatusInquiry(ArrayList cdciData)
	{      
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String groupId = (String) cdciData.get(0);
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
				updQry.append(" UPDATE	CDCIDisbStatusCheckReqResDtls SET		");
				updQry.append("			apiResponse			= ? ,		");//3							
				updQry.append("			responseCode		= ? ,		");//4
				updQry.append("			actCode				= ? ,		");//5
				updQry.append("			status				= ? ,		");//6
				updQry.append("			systemTraceAuditNumber	= ? ,	");//7
				updQry.append("			updatedBy			= ? ,		");//8
				updQry.append("			updatedUlId			= ?, 		");//9
				updQry.append("			updatedDate			=" + currentdatetime);
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	cdciStatusId		= ? 	    ");//2

				params		= new ArrayList<>();
				paramTypes	= new ArrayList<>();

				params.add(cdciData.get(3));
				paramTypes.add(0);
				params.add(cdciData.get(4));
				paramTypes.add(0);
				params.add(cdciData.get(5));
				paramTypes.add(0);
				params.add(cdciData.get(6));
				paramTypes.add(0);
				params.add(cdciData.get(7));
				paramTypes.add(0);
				params.add(cdciData.get(8));
				paramTypes.add(0);
				params.add(cdciData.get(9));
				paramTypes.add(0);
				
				params.add(groupId);
				paramTypes.add(0);
				params.add(cdciData.get(1));
				paramTypes.add(0);
				params.add(cdciData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateCDCIFundTransferStatusInquiry", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCDCIFundTransferStatusInquiry", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}

		return updateResult;
	}
	
	public ArrayList getIMPSDisbData(ArrayList inquiryData)
	{
		String groupId = inquiryData.get(0) == null ? "" : (String) inquiryData.get(0);
		String rgtn = inquiryData.get(1) == null ? "" : (String) inquiryData.get(1);
//		txnRefno = inquiryData.get(2) == null ? "" : inquiryData.get(2);
//		mandateType = inquiryData.get(3) == null ? "" : inquiryData.get(3);
//		attemptCnt = inquiryData.get(4) == null ? "" : inquiryData.get(4);
		
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append(" SELECT						");
		} else {
			query.append(" SELECT TOP 1					");
		}
		query.append("			imdsId,					");//0
		query.append("			groupId,				");//1
		query.append("			userId,					");//3
		query.append("			rgtn,					");//4
		query.append("			requestType,			");//5
		query.append("			accountNo,				");//6
		query.append("			amount,					");//7
		query.append("			tranRefNo,				");//8
		query.append("			procCode,				");//9
		query.append("			deliveryChannelCtrlID,	");//10
		query.append("			localTxnDtTime,			");//11
		query.append("			stan,					");//12
		query.append("			remiMobileno,			");//13
		query.append("			remAcno					");//14
		query.append(" FROM								");
		query.append("		IMPSDisbReqRespDtls			");
		query.append(" WHERE					  		");
		query.append("		groupId = ?					");
		query.append(" AND	rgtn = ?					");	
		query.append(" ORDER BY	imdsId DESC				");	
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("  FETCH FIRST 1 rows only  	");
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("  LIMIT 1  	");
		}
		
		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIMPSDisbData", "Integerations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}

		return result;
	}

	public int insertIMPSFundTransferStatusInquiry(ArrayList impsData)
	{     
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		

		String groupId = (String) impsData.get(0);
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try
		{	
			insQry.append(" INSERT INTO IMPSDisbStatusCheckReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			stan,							");//3
			insQry.append("			status,							");//4
			insQry.append("			isActive,						");//5
			insQry.append("			apiRequest,						");//6
			insQry.append("			createdBy,						");//7
			insQry.append("			createdUlId,					");//8
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		    ?, ?, ?, ?, ?, ?, ?, ?, ?,	");
			insQry.append("		 " + currentdatetime +" )	");//createdDate		
			
			params.add(groupId); //groupId
			paramTypes.add(0);
			params.add(impsData.get(1)); //userId
			paramTypes.add(0);
			params.add(impsData.get(2)); //rgtn
			paramTypes.add(0);
			params.add(impsData.get(3)); //stan
			paramTypes.add(0);
			params.add(impsData.get(4)); //status
			paramTypes.add(0);
			params.add(impsData.get(5)); //isActive
			paramTypes.add(0);
			params.add(impsData.get(6)); //apiRequest
			paramTypes.add(0);
			params.add(impsData.get(7)); //createdBy
			paramTypes.add(0);
			params.add(impsData.get(8)); //createdUlId
			paramTypes.add(0);
			 
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String [] { "IMPSSTATUSID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes,groupId, new String [] { "IMPSSTATUSID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertIMPSFundTransferStatusInquiry inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertIMPSFundTransferStatusInquiry outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		}
		
		return insertResult;
	}
	
	public int updateIMPSFundTransferStatusInquiry(ArrayList impsData)
	{      
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		String groupId = (String) impsData.get(0);
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		try
		{
				updQry.append(" UPDATE	IMPSDisbStatusCheckReqResDtls SET		");
				updQry.append("			apiResponse			= ? ,		");//3							
				updQry.append("			responseCode		= ? ,		");//4
				updQry.append("			actCode				= ? ,		");//5
				updQry.append("			actCodeDesc			= ? ,		");//6
				updQry.append("			status				= ? ,		");//7
				updQry.append("			systemTraceAuditNumber	= ? ,	");//8
				updQry.append("			updatedBy			= ? ,		");//9
				updQry.append("			updatedUlId			= ?, 		");//10
				updQry.append("			updatedDate			= " + currentdatetime);
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	impsStatusId		= ? 	    ");//2

				params		= new ArrayList<>();
				paramTypes	= new ArrayList<>();

				params.add(impsData.get(3));
				paramTypes.add(0);
				params.add(impsData.get(4));
				paramTypes.add(0);
				params.add(impsData.get(5));
				paramTypes.add(0);
				params.add(impsData.get(6));
				paramTypes.add(0);
				params.add(impsData.get(7));
				paramTypes.add(0);
				params.add(impsData.get(8));
				paramTypes.add(0);
				params.add(impsData.get(9));
				paramTypes.add(0);
				params.add(impsData.get(10));
				paramTypes.add(0);
				
				params.add(groupId);
				paramTypes.add(0);
				params.add(impsData.get(1));
				paramTypes.add(0);
				params.add(impsData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateIMPSFundTransferStatusInquiry", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateIMPSFundTransferStatusInquiry", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}

		return updateResult;
	}
	
	public int insertCDCITxnData(ArrayList cdciData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO CDCIIntTransactionReqResDtls (");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			txnAmt,							");//3
			insQry.append("			accNum,							");//4
			insQry.append("			destAccNum,						");//5
			insQry.append("			authNum,						");//6
			insQry.append("			apiRequest,						");//7
			insQry.append("			LocalTxnDtTime,					");//8
			insQry.append("			status,							");//9
			insQry.append("			isActive,						");//10
			insQry.append("			reqType,						");//11
			insQry.append("			createdBy,						");//12
			insQry.append("			createdUlId,					");//13
			insQry.append("			createdDate  )	VALUES	(		");	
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
			insQry.append("		      ?,							");//12
			insQry.append("		 " + currentdatetime +" )	");//createdDate
		
			
			params.add((String)cdciData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)cdciData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)cdciData.get(2)); //txnAmt
			paramTypes.add(0);
			params.add((String)cdciData.get(3)); //REQ
			paramTypes.add(0);
			params.add((String)cdciData.get(4)); //Status
			paramTypes.add(0);
			params.add((String)cdciData.get(5)); //isactive
			paramTypes.add(0);
			params.add((String)cdciData.get(6)); //createdBy
			paramTypes.add(0);
			params.add((String)cdciData.get(7)); //createdUlid
			paramTypes.add(0);
			params.add((String)cdciData.get(8)); //convRate
			paramTypes.add(0);
			params.add((String)cdciData.get(9)); //AccNum
			paramTypes.add(0);
			params.add((String)cdciData.get(10)); //DestAccNum
			paramTypes.add(0);
			params.add((String)cdciData.get(13)); //reqtype
			paramTypes.add(0);
			params.add((String)cdciData.get(11)); //rgtn
			paramTypes.add(0);
			params.add((String)cdciData.get(12)); //convRate
			paramTypes.add(0);
			
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "CDCIINTTXNID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "CDCIINTTXNID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)cdciData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCDCITxnData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)cdciData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCDCITxnData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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
	
	public int updateCDCITxnData(ArrayList cdciData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{
				updQry.append(" UPDATE	CDCIIntTransactionReqResDtls SET");
				updQry.append("			apiResponse			= ? ,		");//3
				updQry.append("			responseCode		= ? ,		");//4
				updQry.append("			availBalance		= ? ,		");//5
				updQry.append("			ledgerBalance		= ? ,		");//6
				updQry.append("			floatBal			= ? ,		");//7
				updQry.append("			userDefinedBalance	= ? ,		");//8
				updQry.append("			currency			= ? ,		");//9
				updQry.append("			addnDataPvt125		= ? ,		");//10
				updQry.append("			status				= ? ,		");//11
				updQry.append("			updatedBy			= ? ,		");//12
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ?, 		");//13
				updQry.append("			apiRequest			= ? 		");//14
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	cdciIntTxnId		= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)cdciData.get(3));
				paramTypes.add(0);
				params.add((String)cdciData.get(4));
				paramTypes.add(0);
				params.add((String)cdciData.get(5));
				paramTypes.add(0);
				params.add((String)cdciData.get(6));
				paramTypes.add(0);
				params.add((String)cdciData.get(7));
				paramTypes.add(0);
				params.add((String)cdciData.get(8));
				paramTypes.add(0);
				params.add((String)cdciData.get(9));
				paramTypes.add(0);
				params.add((String)cdciData.get(10));
				paramTypes.add(0);
				params.add((String)cdciData.get(11));
				paramTypes.add(0);
				params.add((String)cdciData.get(12));
				paramTypes.add(0);
				params.add((String)cdciData.get(13));
				paramTypes.add(0);
				params.add((String)cdciData.get(14));
				paramTypes.add(0);
				params.add((String)cdciData.get(0));
				paramTypes.add(0);
				params.add((String)cdciData.get(1));
				paramTypes.add(0);
				params.add((String)cdciData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)cdciData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateCDCITxnData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCDCITxnData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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
	
	
	public int insertNeftIntegrationDisbData(ArrayList neftData)
	{     
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)neftData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO NEFTDisbReqRespDtls			");
			insQry.append("            (groupId                     ");
			insQry.append("            ,userId                      ");
			insQry.append("            ,rgtn                        ");
			insQry.append("            ,currentDate                 ");
			insQry.append("            ,transRefNo                  ");
			insQry.append("            ,numberOfTrans               ");
			insQry.append("            ,sumOfAmt                    ");
			insQry.append("            ,valueOfRemt                 ");
			insQry.append("            ,senderBranchIFSC            ");
			insQry.append("            ,senderAccountType           ");
			insQry.append("            ,senderAccountNumber         ");
			insQry.append("            ,senderCustActName           ");
			insQry.append("            ,senderMobileNumber          ");
			insQry.append("            ,remitterName                ");
			insQry.append("            ,beneIFSC                    ");
			insQry.append("            ,beneAccountType             ");
			insQry.append("            ,beneAccountNumber           ");
			insQry.append("            ,beneAccountName             ");
			insQry.append("            ,beneAddress                 ");
			insQry.append("            ,remittanceInfo              ");
			insQry.append("            ,status                      ");
			insQry.append("            ,isActive                    ");
			insQry.append("            ,systemTraceAuditNumber      ");
			insQry.append("            ,apiRequest                  ");
			insQry.append("            ,createdBy                   ");
			insQry.append("            ,createdDate                 ");
			insQry.append("            ,createdUlId                 ");
			insQry.append("            ,neftUTR                 	");
			insQry.append("            )                            ");
			insQry.append("      VALUES (?                    		");//groupId - 0
			insQry.append("            ,?                      		");//userId
			insQry.append("            ,?                      		");//rgtn
			insQry.append("            ,?               			");//currentDate
			insQry.append("            ,?                  			");//transRefNo
			insQry.append("            ,?               			");//numberOfTrans
			insQry.append("            ,?                    		");//sumOfAmt
			insQry.append("            ,?                 			");//valueOfRemt
			insQry.append("            ,?            				");//senderBranchIFSC
			insQry.append("            ,?           				");//senderAccountType
			insQry.append("            ,?         					");//senderAccountNumber
			insQry.append("            ,?          				 	");//senderCustActName
			insQry.append("            ,?          					");//senderMobileNumber
			insQry.append("            ,?                			");//remitterName
			insQry.append("            ,?                    		");//beneIFSC
			insQry.append("            ,?             				");//beneAccountType
			insQry.append("            ,?           				");//beneAccountNumber
			insQry.append("            ,?             				");//beneAccountName
			insQry.append("            ,?                 			");//beneAddress
			insQry.append("            ,?              				");//remittanceInfo
			insQry.append("            ,?                      		");//status
			insQry.append("            ,?                    		");//isActive
			insQry.append("            ,?      						");//systemTraceAuditNumber
			insQry.append("            ,?                  			");//apiRequest
			insQry.append("            ,?                   		");//createdBy
			insQry.append("            ," + currentdatetime);//createdDate
			insQry.append("            ,?                   		");// createdUlId
			insQry.append("            ,? )               			");// neftUTR  - 25
		
			params.add(neftData.get(0)); // groupId
			paramTypes.add(0);
			params.add(neftData.get(1)); // userId
			paramTypes.add(0);
			params.add(neftData.get(2)); // rgtn
			paramTypes.add(0);
			params.add(neftData.get(3));
			paramTypes.add(0);
			params.add(neftData.get(4));
			paramTypes.add(0);
			params.add(neftData.get(5));
			paramTypes.add(0);
			params.add(neftData.get(6));
			paramTypes.add(0);
			params.add(neftData.get(7));
			paramTypes.add(0);
			params.add(neftData.get(8));
			paramTypes.add(0);
			params.add(neftData.get(9));
			paramTypes.add(0);
			params.add(neftData.get(10));
			paramTypes.add(0);
			params.add(neftData.get(11));
			paramTypes.add(0);
			params.add(neftData.get(12));
			paramTypes.add(0);
			params.add(neftData.get(13));
			paramTypes.add(0);
			params.add(neftData.get(14));
			paramTypes.add(0);
			params.add(neftData.get(15));
			paramTypes.add(0);
			params.add(neftData.get(16));
			paramTypes.add(0);
			params.add(neftData.get(17));
			paramTypes.add(0);
			params.add(neftData.get(18));
			paramTypes.add(0);
			params.add(neftData.get(19));
			paramTypes.add(0);
			params.add(neftData.get(20));
			paramTypes.add(0);
			params.add(neftData.get(21));
			paramTypes.add(0);
			params.add(neftData.get(22));
			paramTypes.add(0);
			params.add(neftData.get(23));
			paramTypes.add(0);
			params.add(neftData.get(24));
			paramTypes.add(0);
			params.add(neftData.get(25));
			paramTypes.add(0);
			params.add(neftData.get(26));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)neftData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)neftData.get(0), new String [] { "NEFTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)neftData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)neftData.get(0), new String [] { "NEFTID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) neftData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertNeftIntegrationDisbData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)neftData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertNeftIntegrationDisbData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)neftData.get(0));
			insertResult = -1;
		}
		return insertResult;
	}
	
	public int updateNeftIntegrationDisbData(ArrayList neftData)
	{      
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)neftData.get(0));
		
		try
		{ 
			updQry.append(" UPDATE NEFTDisbReqRespDtls SET 		");
			updQry.append("			statusSymbol = ?						");						
			updQry.append("			,statusCode = ?							");
			updQry.append("			,dateTime = ?							");
			updQry.append("			,reason = ?								");
			updQry.append("			,uniqueRefNo = ?						");
			updQry.append("			,status = ?								");
			updQry.append("			,ackStatus = ?							");
			updQry.append("			,apiResponse = ?						");
			updQry.append("			,apiRequest = ?						");
			updQry.append("			,transRefNo = ?						");
			updQry.append("			,updatedBy = ?							");
			updQry.append("			,updatedDate =" + currentdatetime);
			updQry.append("			,updatedUlId = ? 						");
			updQry.append(" WHERE	neftId = ?								");
			 

			params		= new ArrayList<>();
			paramTypes	= new ArrayList<>();

			params.add(neftData.get(3));//statusSymbol
			paramTypes.add(0);
			params.add(neftData.get(4));//statusCode
			paramTypes.add(0);
			params.add(neftData.get(5));//dateTime
			paramTypes.add(0);
			params.add(neftData.get(6));//reason
			paramTypes.add(0);
			params.add(neftData.get(7));//uniqueRefNo
			paramTypes.add(0);
			params.add(neftData.get(8));//status
			paramTypes.add(0);
			params.add(neftData.get(9));//ackStatus
			paramTypes.add(0);
			params.add(neftData.get(10));//apiResponse
			paramTypes.add(0);
			params.add(neftData.get(11));//apiResponse
			paramTypes.add(0);
			params.add(neftData.get(12));//transRefNo
			paramTypes.add(0);
			params.add(neftData.get(13));//updatedBy
			paramTypes.add(0);
			params.add(neftData.get(14));//updatedUlId
			paramTypes.add(0);
			params.add(neftData.get(2));//neftId
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)neftData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateNeftIntegrationDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)neftData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateNeftIntegrationDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)neftData.get(0));
			updateResult = -1;
		}
		
		return updateResult;
	}

	public int updateNeftIntegrationResponseData(ArrayList neftData)
	{      
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)neftData.get(0));
		
		try
		{ 
			updQry.append(" UPDATE NEFTDisbReqRespDtls SET 		");
			updQry.append("			statusSymbol = ?						");						
			updQry.append("			,statusCode = ?							");
			updQry.append("			,dateTime = ?							");
			updQry.append("			,reason = ?								");
			updQry.append("			,uniqueRefNo = ?						");
			updQry.append("			,apiResponse = ?						");
			updQry.append("			,status = ?								");
			updQry.append("			,updatedDate =" + currentdatetime);
			updQry.append("			,updatedUlId = ? 						");
			updQry.append(" WHERE	groupId = ?								");
			updQry.append(" AND 	neftUTR = ?							    ");
			 

			params		= new ArrayList<>();
			paramTypes	= new ArrayList<>();

			params.add(neftData.get(1));//statusSymbol
			paramTypes.add(0);
			params.add(neftData.get(2));//statusCode
			paramTypes.add(0);
			params.add(neftData.get(3));//dateTime
			paramTypes.add(0);
			params.add(neftData.get(4));//reason
			paramTypes.add(0);
			params.add(neftData.get(5));//uniqueRefNo
			paramTypes.add(0);
			params.add(neftData.get(6));//apiResponse
			paramTypes.add(0);
			params.add(neftData.get(7));//status
			paramTypes.add(0);
			params.add(neftData.get(8));//updatedUlId
			paramTypes.add(0);
			params.add(neftData.get(0));//groupId
			paramTypes.add(0);
			params.add(neftData.get(5));//transRefNo
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)neftData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateNeftIntegrationDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)neftData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateNeftIntegrationDisbData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)neftData.get(0));
			updateResult = -1;
		}
		
		return updateResult;
	}

	public int insertCDCIAccTypeData(ArrayList cdciData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO CDCIAccTypeReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			nickName,						");//2
			insQry.append("			rgtn,							");//3
			insQry.append("			requestType,					");//4
			insQry.append("			accountNo,						");//5
			insQry.append("			processingCode,					");//6
			insQry.append("			amount,							");//7
			insQry.append("			systemTraceAuditNumber,			");//8
			insQry.append("			functionCode,					");//9
			insQry.append("			acquiringInstitutionCode,		");//10
			insQry.append("			tranCurrencyCode,				");//11
			insQry.append("			bankId,							");//12
			insQry.append("			branchCode,						");//13
			insQry.append("			deliveryChannelId,				");//14
			insQry.append("			apiRequest,						");//15
			insQry.append("			status,							");//16
			insQry.append("			isActive,						");//17
			insQry.append("			createdBy,						");//18
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//19		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//nickName 2
			insQry.append("		      ?,			    			");//rgtn 3
			insQry.append("		      ?,			    			");//requestType	 4
			insQry.append("		      ?,							");//accountNo	 5
			insQry.append("		      ?,							");//processingCode     6
			insQry.append("		      ?,							");//amount	 7
			insQry.append("		      ?,							");//systemTraceAuditNumber	 8
			insQry.append("		      ?,							");//functionCode	 9
			insQry.append("		      ?,							");//acquiringInstitutionCode	 10
			insQry.append("		      ?,							");//tranCurrencyCode	 11
			insQry.append("		      ?,							");//bankId	 12
			insQry.append("		      ?,							");//branchCode	 13
			insQry.append("		      ?,							");//deliveryChannelId	 14
			insQry.append("		      ?,							");//apiRequest	 15
			insQry.append("		      ?,							");//status	 16
			insQry.append("		      ?,							");//isActive	 17
			insQry.append("		      ?,							");//createdBy	 18
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?)							");//createdUlId 19
		
			
			params.add((String)cdciData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)cdciData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)cdciData.get(2)); //nickName
			paramTypes.add(0);
			params.add((String)cdciData.get(3)); //rgtn
			paramTypes.add(0);
			params.add((String)cdciData.get(4)); //requestType
			paramTypes.add(0);
			params.add((String)cdciData.get(5)); //accountNo
			paramTypes.add(0);
			params.add((String)cdciData.get(6)); //processingCode
			paramTypes.add(0);
			params.add((String)cdciData.get(7)); //amount
			paramTypes.add(0);
			params.add((String)cdciData.get(8)); //systemTraceAuditNumber
			paramTypes.add(0);
			params.add((String)cdciData.get(9)); //functionCode
			paramTypes.add(0);
			params.add((String)cdciData.get(10)); //acquiringInstitutionCode
			paramTypes.add(0);
			params.add((String)cdciData.get(11)); //tranCurrencyCode
			paramTypes.add(0);
			params.add((String)cdciData.get(12)); //bankId
			paramTypes.add(0);
			params.add((String)cdciData.get(13)); //branchCode
			paramTypes.add(0);
			params.add((String)cdciData.get(14)); //deliveryChannelId
			paramTypes.add(0);
			params.add((String)cdciData.get(15)); //apiRequest
			paramTypes.add(0);
			params.add((String)cdciData.get(16)); //status
			paramTypes.add(0);
			params.add((String)cdciData.get(17)); //isActive
			paramTypes.add(0);
			params.add((String)cdciData.get(18)); //createdBy
			paramTypes.add(0);
			params.add((String)cdciData.get(19)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "CDACCID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "CDACCID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)cdciData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCDCIAccTypeData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)cdciData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCDCIAccTypeData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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
	
	public int updateCDCIAccTypeData(ArrayList cdciData)
	{
    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{
				updQry.append(" UPDATE	CDCIAccTypeReqResDtls SET		");
				updQry.append("			apiRequest			= ? ,		");//17
				updQry.append("			apiResponse			= ? ,		");//3							
				updQry.append("			responseCode		= ? ,		");//4
				updQry.append("			balances			= ? ,		");//5
				updQry.append("			reservedPvtUse		= ? ,		");//6
				updQry.append("			customerId			= ? ,		");//7
				updQry.append("			customerName		= ? ,		");//8
				updQry.append("			accountName			= ? ,		");//9
				updQry.append("			schemeCode			= ? ,		");//10
				updQry.append("			accType				= ? ,		");//11
				updQry.append("			accStatus			= ? ,		");//12
				updQry.append("			status				= ? ,		");//13
				updQry.append("			isActive			= ? ,		");//14
				updQry.append("			updatedBy			= ? ,		");//15
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");//16
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	cdaccId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)cdciData.get(17));
				paramTypes.add(0);
				params.add((String)cdciData.get(3));
				paramTypes.add(0);
				params.add((String)cdciData.get(4));
				paramTypes.add(0);
				params.add((String)cdciData.get(5));
				paramTypes.add(0);
				params.add((String)cdciData.get(6));
				paramTypes.add(0);
				params.add((String)cdciData.get(7));
				paramTypes.add(0);
				params.add((String)cdciData.get(8));
				paramTypes.add(0);
				params.add((String)cdciData.get(9));
				paramTypes.add(0);
				params.add((String)cdciData.get(10));
				paramTypes.add(0);
				params.add((String)cdciData.get(11));
				paramTypes.add(0);
				params.add((String)cdciData.get(12));
				paramTypes.add(0);
				params.add((String)cdciData.get(13));
				paramTypes.add(0);
				params.add((String)cdciData.get(14));
				paramTypes.add(0);
				params.add((String)cdciData.get(15));
				paramTypes.add(0);
				params.add((String)cdciData.get(15));
				paramTypes.add(0);
				params.add((String)cdciData.get(0));
				paramTypes.add(0);
				params.add((String)cdciData.get(1));
				paramTypes.add(0);
				params.add((String)cdciData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)cdciData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateCDCIAccTypeData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCDCIAccTypeData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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
	
	public int updateFircoSoftDeamonData(ArrayList fircoData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)fircoData.get(0));
		
		try
		{
			updQry.append(" UPDATE	FircoSoftReqRespDtls  SET		");
			updQry.append("			apiRequest			= ? ,		");//2
			updQry.append("			apiResponse			= ? ,		");//3
			updQry.append("			status				= ? ,		");//4
			updQry.append("			updatedBy			= ? ,		");//1
			updQry.append("			updatedDate			= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			=? 			");//5
			updQry.append(" WHERE	groupId				= ? 		");//0
			updQry.append(" 	AND	userId				= ? 	    ");//1
			updQry.append(" 	AND	trn					= ? 	    ");//6

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)fircoData.get(2));
			paramTypes.add(0);
			params.add((String)fircoData.get(3));
			paramTypes.add(0);
			params.add((String)fircoData.get(4));
			paramTypes.add(0);
			params.add((String)fircoData.get(1));
			paramTypes.add(0);
			params.add((String)fircoData.get(5));
			paramTypes.add(0);
			params.add((String)fircoData.get(0));
			paramTypes.add(0);
			params.add((String)fircoData.get(1));
			paramTypes.add(0);
			params.add((String)fircoData.get(6));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)fircoData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateFircoSoftDeamonData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFircoSoftDeamonData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(0));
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
	
	public int addRIBLeadData(ArrayList ribLeadData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ribLeadData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO RIBLeadData (			");
			insQry.append("			groupId,						");//0
			insQry.append("			ribUserId,						");//1
			insQry.append("			m2iUserId,					");//2
			insQry.append("			channelId,					");//3
			insQry.append("			token,						");//4
			insQry.append("			isActive,						");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  					");//7	
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//ribUserId	 1
			insQry.append("		      ?,							");//m2iUserId 2
			insQry.append("		      ?,							");//channelId	 3
			insQry.append("		      ?,							");//token	 4
			insQry.append("		      ?,							");//isActive	 4
			insQry.append("		      ?,							");//createdBy	 5
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?		)						");//createdUlId 7
		
			
			params.add((String)ribLeadData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)ribLeadData.get(1)); //ribUserId
			paramTypes.add(0);
			params.add((String)ribLeadData.get(2)); //m2iUserId
			paramTypes.add(0);
			params.add((String)ribLeadData.get(3)); //channelId
			paramTypes.add(0);
			params.add((String)ribLeadData.get(4)); //token
			paramTypes.add(0);
			params.add((String)ribLeadData.get(5)); //isActive
			paramTypes.add(0);
			params.add((String)ribLeadData.get(6)); //createdBy
			paramTypes.add(0);
			params.add((String)ribLeadData.get(7)); //createdUlId
			paramTypes.add(0);
		
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)ribLeadData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)ribLeadData.get(0), new String [] { "LEADID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)ribLeadData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)ribLeadData.get(0), new String [] { "LEADID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)ribLeadData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in addRIBLeadData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ribLeadData.get(0));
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
	
	public int updateRIBLeadData(ArrayList ribLeadData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ribLeadData.get(0));
		
		try
		{
			updQry.append(" UPDATE	RIBLeadData  SET		");
			updQry.append("			redirectUrl			= ? ,		");//2
			updQry.append("			isActive			= ? ,		");//3
			updQry.append("			updatedBy			= ? ,		");//4
			updQry.append("			updatedDate			= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			=? 			");//5
			updQry.append(" WHERE	groupId				= ? 		");//0
			updQry.append(" 	AND	leadId				= ? 	    ");//1

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)ribLeadData.get(2));
			paramTypes.add(0);
			params.add((String)ribLeadData.get(3));
			paramTypes.add(0);
			params.add((String)ribLeadData.get(4));
			paramTypes.add(0);
			params.add((String)ribLeadData.get(5));
			paramTypes.add(0);
			params.add((String)ribLeadData.get(0));
			paramTypes.add(0);
			params.add((String)ribLeadData.get(1));
			paramTypes.add(0);
			
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)ribLeadData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateRIBLeadData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ribLeadData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateRIBLeadData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ribLeadData.get(0));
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

	public ArrayList getRibLeadData(String groupId, String leadId) 
	{
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		ArrayList result 				= new ArrayList();
		
		StringBuffer query 				= new StringBuffer();
		
		query.append(" SELECT							");
		query.append("			groupId,				");//0
		query.append("			leadId,					");//1
		query.append("			ribUserId,				");//2
		query.append("			m2iUserId,				");//3
		query.append("			channelId,				");//4
		query.append("			token,					");//5
		query.append("			redirecturl				");//6
	
		query.append(" FROM								");
		query.append("		RIBLeadData					");
		query.append(" WHERE					  		");
		query.append("		groupId = ?					");
		query.append(" AND	leadId = ?					");	

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(leadId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRibLeadData", "Integerations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}

		return result;
	}
	
	public ArrayList getRIBReqResDtls(String groupId, String leadId) 
	{
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		ArrayList result 				= new ArrayList();
		
		StringBuffer query 				= new StringBuffer();
		
		query.append(" SELECT							");
		query.append("			apiResponse,			");//0
		query.append("			name,					");//1
		query.append("			dtobirth,				");//2
		query.append("			accountNumber,			");//3
		query.append("			email					");//4
		query.append(" FROM								");
		query.append("		RIBReqResDtls				");
		query.append(" WHERE					  		");
		query.append("		groupId = ?					");
		query.append(" AND	ribIntgId = ?				");	

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(leadId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRIBSessionReqResDtls", "Integerations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}

		return result;
	}
	
	public ArrayList getRIBSessionReqResDtls(String groupId, String leadId) 
	{
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		ArrayList result 				= new ArrayList();
		
		StringBuffer query 				= new StringBuffer();
		
		query.append(" SELECT							");
		query.append("			apiResponse,			");//0
		query.append("			name,					");//1
		query.append("			dtobirth,				");//2
		query.append("			accountNumber,			");//3
		query.append("			email					");//4
		query.append(" FROM								");
		query.append("		RIBSessionReqResDtls		");
		query.append(" WHERE					  		");
		query.append("		groupId = ?					");
		query.append(" AND	ribsId = ?					");	

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(leadId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRIBSessionReqResDtls", "Integerations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}

		return result;
	}
	
	public ArrayList getRgtnFromNEFT(String groupId, String transRefNo) 
	{
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT							");
		query.append("			a.rgtn	,				");
		query.append("			b.amtArrivedDate	,	");
		query.append("			c.sendModeCode	,		");
		query.append("			c.programCode	,		");
		query.append("			c.sendUserId			");
		query.append(" FROM								");
		query.append("		NEFTDisbReqRespDtls	a,		");
		query.append("		TransactionStatusDetails b,	");
		query.append("		Transactions	c			");
		query.append(" WHERE					  		");
		query.append("		a.groupId    = ?			");
		query.append(" AND	a.neftUTR    = ?			");	
		query.append(" AND	a.rgtn = c.rgtn				");	
		query.append(" AND	b.rgtn = c.rgtn				");	
		query.append(" AND	b.recordStatus = 'A'		");	

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(transRefNo);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtnFromNEFT", "Integerations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}

		return result;
	}
	
	public int insertICoreIntegration(ArrayList iCoreData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO ICoreReqRespDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			custId,							");//2
			insQry.append("			reqType,						");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			status,							");//5
			insQry.append("			isActive,						");//6
			insQry.append("			createdBy,						");
			insQry.append("			createdUlId,					");//7
			
			if(!"".equals((String)iCoreData.get(8)))
				insQry.append("			kycFlag,						");//8
			
			if(!"".equals((String)iCoreData.get(9)))
				insQry.append("			kycDate,						");//9
			
			if(!"".equals((String)iCoreData.get(10)))
				insQry.append("			firstName,						");//10
			
			if(!"".equals((String)iCoreData.get(11)))
				insQry.append("			lastName,						");//12
			
			if(!"".equals((String)iCoreData.get(12)))
				insQry.append("			dob,							");//13
			
			if(!"".equals((String)iCoreData.get(13)))
				insQry.append("			mobile,							");//14
			
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,			    			");//6
			insQry.append("		      ?,			    			");//
			insQry.append("		      ?,							");//7
			
			if(!"".equals((String)iCoreData.get(8)))
				insQry.append("		      ?,							");//8
			if(!"".equals((String)iCoreData.get(9)))
				insQry.append("		      ?,							");//9
			if(!"".equals((String)iCoreData.get(10)))
				insQry.append("		      ?,							");//8
			if(!"".equals((String)iCoreData.get(11)))
				insQry.append("		      ?,							");//9
			if(!"".equals((String)iCoreData.get(12)))
				insQry.append("		      ?,							");//8
			if(!"".equals((String)iCoreData.get(13)))
				insQry.append("		      ?,							");//9
			
			insQry.append("		 " + currentdatetime +" )	");
		
			params.add((String)iCoreData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)iCoreData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)iCoreData.get(2)); //custId
			paramTypes.add(0);
			params.add((String)iCoreData.get(3)); //reqType
			paramTypes.add(0);
			params.add((String)iCoreData.get(4)); //apiRequest
			paramTypes.add(0);
			params.add((String)iCoreData.get(5)); //status
			paramTypes.add(0);
			params.add((String)iCoreData.get(6)); //isActive
			paramTypes.add(0);
			params.add((String)iCoreData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)iCoreData.get(7)); //credtedUlid
			paramTypes.add(0);

			if(!"".equals((String)iCoreData.get(8)))
			{
				params.add((String)iCoreData.get(8)); 
				paramTypes.add(0);
			}
			if(!"".equals((String)iCoreData.get(9)))
			{
				params.add((String)iCoreData.get(9));
				paramTypes.add(0);
			}
			if(!"".equals((String)iCoreData.get(10)))
			{
				params.add((String)iCoreData.get(10)); 
				paramTypes.add(0);
			}
			if(!"".equals((String)iCoreData.get(11)))
			{
				params.add((String)iCoreData.get(11));
				paramTypes.add(0);
			}
			if(!"".equals((String)iCoreData.get(12)))
			{
				params.add((String)iCoreData.get(12)); 
				paramTypes.add(0);
			}
			if(!"".equals((String)iCoreData.get(13)))
			{
				params.add((String)iCoreData.get(13));
				paramTypes.add(0);
			}
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)iCoreData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)iCoreData.get(0), new String [] { "ICOREID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)iCoreData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)iCoreData.get(0), new String [] { "ICOREID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)iCoreData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertICoreIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)iCoreData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertICoreIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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
	
	public int updateICoreProfileInquiryIntegration(ArrayList iCoreData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
		
		try
		{
				updQry.append(" UPDATE	ICoreReqRespDtls  SET			");
				updQry.append("			apiResponse			= ? ,		");//2
				updQry.append("			mobile				= ? ,		");//3
				updQry.append("			email				= ? ,		");//4
				updQry.append("			homePh				= ? ,		");//5
				updQry.append("			salutation			= ? ,		");//6
				updQry.append("			firstName			= ? ,		");//7
				updQry.append("			lastName			= ? ,		");//8
				updQry.append("			citizenship			= ? ,		");//9
				updQry.append("			address1			= ? ,		");//10
				updQry.append("			address2			= ? ,		");//11
				updQry.append("			city				= ? ,		");//12
				updQry.append("			state				= ? ,		");//13
				updQry.append("			cntry				= ? ,		");//14
				updQry.append("			pin					= ? ,		");//15
				updQry.append("			commaddress1		= ? ,		");//16
				updQry.append("			commaddress2		= ? ,		");//17
				updQry.append("			commcity			= ? ,		");//18
				updQry.append("			commstate			= ? ,		");//19
				updQry.append("			commcntry			= ? ,		");//20
				updQry.append("			commpin				= ? ,		");//21
				updQry.append("			status				= ? ,		");//22
				updQry.append("			resStatus			= ? ,		");//23
				updQry.append("			updatedBy			= ? ,		");//24
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");//25
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	icoreId				= ? 	    ");//1	

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)iCoreData.get(2));
				paramTypes.add(0);
				params.add((String)iCoreData.get(3));
				paramTypes.add(0);
				params.add((String)iCoreData.get(4));
				paramTypes.add(0);
				params.add((String)iCoreData.get(5));
				paramTypes.add(0);
				params.add((String)iCoreData.get(6));
				paramTypes.add(0);
				params.add((String)iCoreData.get(7));
				paramTypes.add(0);
				params.add((String)iCoreData.get(8));
				paramTypes.add(0);
				params.add((String)iCoreData.get(9));
				paramTypes.add(0);
				params.add((String)iCoreData.get(10));
				paramTypes.add(0);
				params.add((String)iCoreData.get(11));
				paramTypes.add(0);
				params.add((String)iCoreData.get(12));
				paramTypes.add(0);
				params.add((String)iCoreData.get(13));
				paramTypes.add(0);
				params.add((String)iCoreData.get(14));
				paramTypes.add(0);
				params.add((String)iCoreData.get(15));
				paramTypes.add(0);
				params.add((String)iCoreData.get(16));
				paramTypes.add(0);
				params.add((String)iCoreData.get(17));
				paramTypes.add(0);
				params.add((String)iCoreData.get(18));
				paramTypes.add(0);
				params.add((String)iCoreData.get(19));
				paramTypes.add(0);
				params.add((String)iCoreData.get(20));
				paramTypes.add(0);
				params.add((String)iCoreData.get(21));
				paramTypes.add(0);
				params.add((String)iCoreData.get(22));
				paramTypes.add(0);
				params.add((String)iCoreData.get(23));
				paramTypes.add(0);
				params.add((String)iCoreData.get(24));
				paramTypes.add(0);
				params.add((String)iCoreData.get(25));
				paramTypes.add(0);
				params.add((String)iCoreData.get(0));
				paramTypes.add(0);
				params.add((String)iCoreData.get(1));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)iCoreData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateICoreProfileInquiryIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateICoreProfileInquiryIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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
	
	public int updateICoreCustomerAccountInquiryIntegration(ArrayList iCoreData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
		try
		{
			updQry.append(" UPDATE	ICoreReqRespDtls  SET			");
			updQry.append("			apiResponse			= ? ,		");//2
			updQry.append("			accountNumbers		= ? ,		");//3
			updQry.append("			PvtDataField125		= ? ,		");//4
			updQry.append("			PvtDataField126 	= ? ,		");//5				
			updQry.append("			status				= ? ,		");//6
			updQry.append("			resStatus			= ? ,		");//7
			updQry.append("			updatedBy			= ? ,		");//8
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ?, 		");//9
			updQry.append("			apiRequest			= ? 		");//10
			updQry.append(" WHERE	groupId				= ? 		");//0
			updQry.append(" 	AND	icoreId				= ? 	    ");//1	

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)iCoreData.get(2));
			paramTypes.add(0);
			params.add((String)iCoreData.get(3));
			paramTypes.add(0);
			params.add((String)iCoreData.get(4));
			paramTypes.add(0);
			params.add((String)iCoreData.get(5));
			paramTypes.add(0);
			params.add((String)iCoreData.get(6));
			paramTypes.add(0);
			params.add((String)iCoreData.get(7));
			paramTypes.add(0);
			params.add((String)iCoreData.get(8));
			paramTypes.add(0);
			params.add((String)iCoreData.get(9));
			paramTypes.add(0);
			params.add((String)iCoreData.get(10));
			paramTypes.add(0);
			params.add((String)iCoreData.get(0));
			paramTypes.add(0);
			params.add((String)iCoreData.get(1));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)iCoreData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in  inner updateICoreCustomerAccountInquiryIntegration catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateICoreCustomerAccountInquiryIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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
	
	public int updateICoreDNCFlagInquiryIntegration(ArrayList iCoreData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
		try
		{
				updQry.append(" UPDATE	ICoreReqRespDtls  SET			");
				updQry.append("			apiResponse			= ? ,		");//2
				updQry.append("			successFlag			= ? ,		");//3
				updQry.append("			dncflg				= ? ,		");//4
				updQry.append("			elecMat				= ? ,		");//5				
				updQry.append("			status				= ? ,		");//6
				updQry.append("			resStatus			= ? ,		");//7
				updQry.append("			updatedBy			= ? ,		");//8
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");//9
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	icoreId				= ? 	    ");//1	

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)iCoreData.get(2));
				paramTypes.add(0);
				params.add((String)iCoreData.get(3));
				paramTypes.add(0);
				params.add((String)iCoreData.get(4));
				paramTypes.add(0);
				params.add((String)iCoreData.get(5));
				paramTypes.add(0);
				params.add((String)iCoreData.get(6));
				paramTypes.add(0);
				params.add((String)iCoreData.get(7));
				paramTypes.add(0);
				params.add((String)iCoreData.get(8));
				paramTypes.add(0);
				params.add((String)iCoreData.get(9));
				paramTypes.add(0);
				params.add((String)iCoreData.get(0));
				paramTypes.add(0);
				params.add((String)iCoreData.get(1));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)iCoreData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in  inner updateICoreDNCFlagInquiryIntegration catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateICoreDNCFlagInquiryIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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

	public int updateICoreKycInquiryIntegration(ArrayList iCoreData)
	{      
	 	ArrayList<Object> params		= new ArrayList<Object>();
	 	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	 	StringBuffer updQry 			= new StringBuffer();
	 	int updateResult 				= -1;
	 	String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
	 	
	 	try
	 	{
	 			updQry.append(" UPDATE	ICoreReqRespDtls  SET			");
	 			updQry.append("			apiResponse			= ? ,		");//2
	 			updQry.append("			mobile				= ? ,		");//3
	 			updQry.append("			email				= ? ,		");//4
	 			updQry.append("			homePh				= ? ,		");//5
	 			updQry.append("			address1			= ? ,		");//6
	 			updQry.append("			address2			= ? ,		");//7
	 			updQry.append("			city				= ? ,		");//8
	 			updQry.append("			state				= ? ,		");//9
	 			updQry.append("			cntry				= ? ,		");//10
	 			updQry.append("			pin					= ? ,		");//11
	 			updQry.append("			commaddress1		= ? ,		");//12
	 			updQry.append("			commaddress2		= ? ,		");//13
	 			updQry.append("			commcity			= ? ,		");//14
	 			updQry.append("			commstate			= ? ,		");//15
	 			updQry.append("			commcntry			= ? ,		");//16
	 			updQry.append("			commpin				= ? ,		");//17
	 			updQry.append("			status				= ? ,		");//18
	 			updQry.append("			updatedBy			= ? ,		");//19
	 			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
	 			updQry.append("			updatedUlId			= ? 		");//20
	 			updQry.append(" WHERE	groupId				= ? 		");//0
	 			updQry.append(" 	AND	icoreId				= ? 	    ");//1	

	 			params		= new ArrayList<Object>();
	 			paramTypes	= new ArrayList<Integer>();

	 			params.add((String)iCoreData.get(2));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(3));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(4));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(5));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(6));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(7));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(8));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(9));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(10));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(11));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(12));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(13));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(14));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(15));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(16));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(17));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(18));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(19));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(20));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(0));
	 			paramTypes.add(0);
	 			params.add((String)iCoreData.get(1));
	 			paramTypes.add(0);
	 			
	 			try 
	 			{
	 				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)iCoreData.get(0));
	 			}
	 			catch (Throwable t) 
	 			{
	 				Logger.log("Error in updateICoreKycInquiryIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
	 				updateResult = -1;
	 			}				
	 		
	 	}	
	 	catch(Throwable t)
	 	{
	 		Logger.log("Error in updateICoreKycInquiryIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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
	
	public int updateICorePhoneNumInquiryIntegration(ArrayList iCoreData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
		
		try
		{
				updQry.append(" UPDATE	ICoreReqRespDtls  SET			");
				updQry.append("			apiResponse			= ? ,		");//2
				updQry.append("			successFlag			= ? ,		");//3
				updQry.append("			mobNum				= ? ,		");//4
				updQry.append("			homeNum				= ? ,		");//5
				updQry.append("			workNum				= ? ,		");//6
				updQry.append("			commNum				= ? ,		");//7
				updQry.append("			status				= ? ,		");//8
				updQry.append("			resStatus			= ? ,		");//9
				updQry.append("			updatedBy			= ? ,		");//10
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");//11
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	icoreId				= ? 	    ");//1	

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)iCoreData.get(2));
				paramTypes.add(0);
				params.add((String)iCoreData.get(3));
				paramTypes.add(0);
				params.add((String)iCoreData.get(4));
				paramTypes.add(0);
				params.add((String)iCoreData.get(5));
				paramTypes.add(0);
				params.add((String)iCoreData.get(6));
				paramTypes.add(0);
				params.add((String)iCoreData.get(7));
				paramTypes.add(0);
				params.add((String)iCoreData.get(8));
				paramTypes.add(0);
				params.add((String)iCoreData.get(9));
				paramTypes.add(0);
				params.add((String)iCoreData.get(10));
				paramTypes.add(0);
				params.add((String)iCoreData.get(11));
				paramTypes.add(0);
				params.add((String)iCoreData.get(0));
				paramTypes.add(0);
				params.add((String)iCoreData.get(1));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)iCoreData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateICorePhoneNumInquiryIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateICorePhoneNumInquiryIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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
		
	public int updateIcoreCIFIntegration(ArrayList iCoreData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
		try
		{
				updQry.append(" UPDATE	ICoreReqRespDtls  SET			");
				updQry.append("			apiResponse			= ? ,		");//2
				updQry.append("			successMsg			= ? ,		");//3
				updQry.append("			custId				= ? ,		");//4
				updQry.append("			status				= ? ,		");//5
				updQry.append("			resStatus			= ? ,		");//6
				updQry.append("			updatedBy			= ? ,		");//7
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ?, 		");//8
				updQry.append("			errorMsg			= ?, 		");//9
				updQry.append("			isCiffReq			= ? 		");//10
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	icoreId				= ? 	    ");//1	

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)iCoreData.get(2));
				paramTypes.add(0);
				params.add((String)iCoreData.get(3));
				paramTypes.add(0);
				params.add((String)iCoreData.get(4));
				paramTypes.add(0);
				params.add((String)iCoreData.get(5));
				paramTypes.add(0);
				params.add((String)iCoreData.get(6));
				paramTypes.add(0);
				params.add((String)iCoreData.get(7));
				paramTypes.add(0);
				params.add((String)iCoreData.get(8));
				paramTypes.add(0);
				params.add((String)iCoreData.get(9));
				paramTypes.add(0);
				params.add((String)iCoreData.get(10));
				paramTypes.add(0);
				params.add((String)iCoreData.get(0));
				paramTypes.add(0);
				params.add((String)iCoreData.get(1));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)iCoreData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateIcoreCIFIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateIcoreCIFIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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
	
	public int updateICoreDNCFlagUpdIntegration(ArrayList iCoreData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
		try
		{
				updQry.append(" UPDATE	ICoreReqRespDtls  SET			");
				updQry.append("			apiResponse			= ? ,		");//2
				updQry.append("			successFlag			= ? ,		");//3
				updQry.append("			successMsg			= ? ,		");//4
				updQry.append("			status				= ? ,		");//5
				updQry.append("			resStatus			= ? ,	    ");//6
				updQry.append("			updatedBy			= ? ,		");//7
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");//8
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	icoreId				= ? 	    ");//1	

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)iCoreData.get(2));
				paramTypes.add(0);
				params.add((String)iCoreData.get(3));
				paramTypes.add(0);
				params.add((String)iCoreData.get(4));
				paramTypes.add(0);
				params.add((String)iCoreData.get(5));
				paramTypes.add(0);
				params.add((String)iCoreData.get(6));
				paramTypes.add(0);
				params.add((String)iCoreData.get(7));
				paramTypes.add(0);
				params.add((String)iCoreData.get(8));
				paramTypes.add(0);
				params.add((String)iCoreData.get(0));
				paramTypes.add(0);
				params.add((String)iCoreData.get(1));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)iCoreData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateICoreKycInquiryIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateICoreKycInquiryIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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
	
	public int insertCDCIStmntData(ArrayList cdciData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO StmtReqResDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			accNo,							");//2
			insQry.append("			txnAmt,							");//2
			insQry.append("			stan,							");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			status,							");//5
			insQry.append("			isActive,						");//6
			insQry.append("			createdBy,						");//7
			insQry.append("			createdUlId,					");//8
			insQry.append("			createdDate  )	VALUES	(		");	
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
			insQry.append("		 " + currentdatetime +" )	");//createdDate
		
			
			params.add((String)cdciData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)cdciData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)cdciData.get(2)); //rgtn 
			paramTypes.add(0);
			params.add((String)cdciData.get(3)); //txnAmt
			paramTypes.add(0);
			params.add((String)cdciData.get(4)); //authNum 
			paramTypes.add(0);
			params.add((String)cdciData.get(5)); //Req
			paramTypes.add(0);
			params.add((String)cdciData.get(6)); //status
			paramTypes.add(0);
			params.add((String)cdciData.get(7)); //isActive
			paramTypes.add(0);
			params.add((String)cdciData.get(8)); //createdBy (userId)
			paramTypes.add(0);
			params.add((String)cdciData.get(9)); //createdUlId
			paramTypes.add(0);
			
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "STMTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "STMTID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)cdciData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCDCIStmntData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)cdciData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCDCIStmntData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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

	public int updateCDCIStmntData(ArrayList cdciData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{
				updQry.append(" UPDATE	StmtReqResDtls SET				");
				updQry.append("			apiResponse			= ? ,		");//3
				updQry.append("			actCode				= ? ,		");//4
				updQry.append("			pvtDataField125		= ? ,		");//5
				updQry.append("			pvtDataField126		= ? ,		");//6
				updQry.append("			pvtDataField127		= ? ,		");//7
				updQry.append("			status				= ? ,		");//8
				updQry.append("			updatedBy			= ? ,		");//9
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ?, 		");//10
				updQry.append("			apiRequest			= ? 		");//11
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	stmtId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)cdciData.get(3));
				paramTypes.add(0);
				params.add((String)cdciData.get(4));
				paramTypes.add(0);
				params.add((String)cdciData.get(5));
				paramTypes.add(0);
				params.add((String)cdciData.get(6));
				paramTypes.add(0);
				params.add((String)cdciData.get(7));
				paramTypes.add(0);
				params.add((String)cdciData.get(8));
				paramTypes.add(0);
				params.add((String)cdciData.get(9));
				paramTypes.add(0);
				params.add((String)cdciData.get(10));
				paramTypes.add(0);
				params.add((String)cdciData.get(11));
				paramTypes.add(0);
				params.add((String)cdciData.get(0));
				paramTypes.add(0);
				params.add((String)cdciData.get(1));
				paramTypes.add(0);
				params.add((String)cdciData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)cdciData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateCDCIStmntData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCDCIStmntData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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

	public int addRIBInterLeadData(ArrayList ribInterLeadData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ribInterLeadData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO RIBInterLeadData (			");
			insQry.append("			groupId,						");//0
			insQry.append("			homeUrl,						");//1
			insQry.append("			verifyUrl,						");//2
			insQry.append("			custId,							");//3
			insQry.append("			channelId,						");//4
			insQry.append("			messageType,					");//5
			insQry.append("			procCode,						");//6
			insQry.append("			isActive,						");//7
			insQry.append("			createdBy,						");//8
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  					");//7	
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//homeUrl	 1
			insQry.append("		      ?,							");//verifyUrl 2
			insQry.append("		      ?,							");//custId	 3
			insQry.append("		      ?,							");//channelId	 4
			insQry.append("		      ?,							");//messageType	 5
			insQry.append("		      ?,							");//procCode	 6
			insQry.append("		      ?,							");//isActive	 7
			insQry.append("		      ?,							");//createdBy	 8
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?		)						");//createdUlId 9
		
			
			params.add((String)ribInterLeadData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(1)); //homeUrl
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(2)); //verifyUrl
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(3)); //custId
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(4)); //channelId
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(5)); //messageType
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(6)); //procCode
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(7)); //isActive
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(8)); //createdBy
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(9)); //createdUlId
			paramTypes.add(0);
		
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)ribInterLeadData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)ribInterLeadData.get(0), new String [] { "LEADID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)ribInterLeadData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)ribInterLeadData.get(0), new String [] { "LEADID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)ribInterLeadData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in addRIBInterLeadData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ribInterLeadData.get(0));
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

	public int updateRIBInterLeadData(ArrayList ribInterLeadData) {
	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ribInterLeadData.get(0));
		
		try
		{
			updQry.append(" UPDATE	RIBInterLeadData  SET			");
			updQry.append("			redirectUrl			= ? ,		");//2
			updQry.append("			isActive			= ? ,		");//3
			updQry.append("			updatedBy			= ? ,		");//4
			updQry.append("			updatedDate			= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			=? 			");//5
			updQry.append(" WHERE	groupId				= ? 		");//0
			updQry.append(" 	AND	leadId				= ? 	    ");//1

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)ribInterLeadData.get(2));
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(3));
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(4));
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(5));
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(0));
			paramTypes.add(0);
			params.add((String)ribInterLeadData.get(1));
			paramTypes.add(0);
			
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)ribInterLeadData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateRIBInterLeadData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ribInterLeadData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateRIBInterLeadData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ribInterLeadData.get(0));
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

	public ArrayList getRibInterLeadData(String groupId, String leadId) {
		
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		ArrayList result 				= new ArrayList();
		
		StringBuffer query 				= new StringBuffer();
		
		query.append(" SELECT							");
		query.append("			groupId,				");//0
		query.append("			leadId,					");//1
		query.append("			homeUrl,				");//2
		query.append("			verifyUrl,				");//3
		query.append("			custId,					");//4
		query.append("			channelId,				");//5
		query.append("			redirecturl				");//6
	
		query.append(" FROM								");
		query.append("		RIBInterLeadData					");
		query.append(" WHERE					  		");
		query.append("		groupId = ?					");
		query.append(" AND	leadId = ?					");	

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(leadId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRibInterLeadData", "Integerations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}

		return result;
	}
	
	public String sendToFircoTrust(String groupId,String trn,String preFircoStatus) 
	{
		
		FircoTrust fircoTrust = new FircoTrust();
		String result = "";

		try
		{
			result = fircoTrust.sendToFircoTrust(groupId,trn,preFircoStatus);
		} 
		catch (Throwable t) 
		{
			Logger.log("ERROR: Could Not Get callFircoTrustIntegration() : ", "Integerations.java", "Integrations", t, Logger.CRITICAL);
		}

		return result;
	}
	
	public int insertRIBInterLoginReqResData(ArrayList<String> ribData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ribData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO RIBInterLoginReqResData (	");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			authenticate,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,						");//
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");//
			insQry.append("			createdUlId  					");//4		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//authenticate 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,			    			");//status	
			insQry.append("		      ?,							");//createdBy	 1
			insQry.append("		 " + currentdatetime +" ,	");// 
			insQry.append("		      ?		)						");//createdUlId 4
			
			params.add((String)ribData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)ribData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)ribData.get(2)); //authenticate
			paramTypes.add(0);
			params.add((String)ribData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add("P"); //apiStatus
			paramTypes.add(0);
			params.add((String)ribData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)ribData.get(4)); //createdUlId
			paramTypes.add(0);
		
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)ribData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)ribData.get(0), new String [] { "RIBLGID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)ribData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)ribData.get(0), new String [] { "RIBLGID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)ribData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertRIBInterLoginReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ribData.get(0));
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
	
	public int updateRIBInterLoginReqResData(ArrayList ribData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ribData.get(0));
		
		try
		{
			updQry.append(" UPDATE	RIBInterLoginReqResData  SET	");
			updQry.append("			apiResponse			= ? ,		");//3							
			updQry.append("			apiStatus			= ? ,		");	
			updQry.append("			status				= ? ,		");//4	
			updQry.append("			ErrorCode			= ? ,		");//5
			updQry.append("			ErrorCodeDesc		= ? ,		");//6
			updQry.append("			updatedBy			= ? ,		");//
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//7
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	userId				= ? 	    ");//1
			updQry.append(" 	AND	ribLgId				= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)ribData.get(3));//apiResponse
			paramTypes.add(0);
			params.add("S");//apiStatus
			paramTypes.add(0);
			params.add((String)ribData.get(4));//status
			paramTypes.add(0);			
			params.add((String)ribData.get(5));//ErrorCode
			paramTypes.add(0);
			params.add((String)ribData.get(6));//ErrorCodeDesc
			paramTypes.add(0);
			params.add("-7");//updatedBy
			paramTypes.add(0);
			params.add((String)ribData.get(7));//updatedUlId
			paramTypes.add(0);
			params.add((String)ribData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)ribData.get(1));//userId
			paramTypes.add(0);
			params.add((String)ribData.get(2));//ribLgId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)ribData.get(0));
			
			Logger.log(" updateRIBResponseData : updQry: "+updQry +"\nparams: "+params, "Integrations.java", "Integrations", null, Logger.INFO, (String)ribData.get(0));

		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateRIBResponseData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ribData.get(0));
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
	
	public int updateNameMatchIMPSData(ArrayList impsData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)impsData.get(0));
		
		try
		{
				updQry.append(" UPDATE	TxnIMPSReqRespDtls  SET			");
				updQry.append("			enteredBeneName		= ? ,		");//3							
				updQry.append("			grpMatchPercentage	= ? ,		");//4
				updQry.append("			calMatchPercentage	= ? ,		");//5
				updQry.append("			errorMessage		= ? ,		");//6
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? ,		");//7
				updQry.append("			matchedName			= ? 		");//8
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	impsId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)impsData.get(3));
				paramTypes.add(0);
				params.add((String)impsData.get(4));
				paramTypes.add(0);
				params.add((String)impsData.get(5));
				paramTypes.add(0);
				params.add((String)impsData.get(6));
				paramTypes.add(0);
				params.add((String)impsData.get(1));
				paramTypes.add(0);
				params.add((String)impsData.get(7));
				paramTypes.add(0);
				params.add((String)impsData.get(8));
				paramTypes.add(0);
				params.add((String)impsData.get(0));
				paramTypes.add(0);
				params.add((String)impsData.get(1));
				paramTypes.add(0);
				params.add((String)impsData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)impsData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateNameMatchIMPSData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateNameMatchIMPSData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	
	public int updateNameMatchCDCIData(ArrayList cdciData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{
				updQry.append(" UPDATE	TxnCDCIReqResDtls SET			");
				updQry.append("			enteredBeneName		= ? ,		");//3
				updQry.append("			grpMatchPercentage	= ? ,		");//4						
				updQry.append("			calMatchPercentage	= ? ,		");//5
				updQry.append("			errorMessage		= ? ,		");//6
				updQry.append("			updatedBy			= ? ,		");
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? ,		");//7
				updQry.append("			matchedName			= ? 		");//8
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	cdciId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)cdciData.get(3));
				paramTypes.add(0);
				params.add((String)cdciData.get(4));
				paramTypes.add(0);
				params.add((String)cdciData.get(5));
				paramTypes.add(0);
				params.add((String)cdciData.get(6));
				paramTypes.add(0);
				params.add((String)cdciData.get(1));
				paramTypes.add(0);
				params.add((String)cdciData.get(7));
				paramTypes.add(0);
				params.add((String)cdciData.get(8));
				paramTypes.add(0);
				params.add((String)cdciData.get(0));
				paramTypes.add(0);
				params.add((String)cdciData.get(1));
				paramTypes.add(0);
				params.add((String)cdciData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)cdciData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateNameMatchCDCIData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateNameMatchCDCIData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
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
	
	public int insertIMPSData2(ArrayList impsData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)impsData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnIMPSReqRespDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			nickName,						");//2
			insQry.append("			accountNo,						");//3
			insQry.append("			ifscCode,						");//4
			insQry.append("			amount,							");//5
			insQry.append("			tranRefNo,						");//6
			insQry.append("			apiRequest,						");//7
			insQry.append("			status,							");//8
			insQry.append("			isActive,						");//9
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//10		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//nickName 2
			insQry.append("		      ?,			    			");//accountNo	 3
			insQry.append("		      ?,							");//ifscCode	 4
			insQry.append("		      ?,							");//amount     5
			insQry.append("		      ?,							");//tranRefNo	 6
			insQry.append("		      ?,							");//apiRequest	 7
			insQry.append("		      ?,							");//status	 8
			insQry.append("		      ?,							");//isActive	 9
			insQry.append("		      ?,							");//createdBy	 1
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?)							");//createdUlId 10
		
			
			params.add((String)impsData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)impsData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)impsData.get(2)); //nickName
			paramTypes.add(0);
			params.add((String)impsData.get(3)); //accountNo
			paramTypes.add(0);
			params.add((String)impsData.get(4)); //ifscCode
			paramTypes.add(0);
			params.add((String)impsData.get(5)); //amount
			paramTypes.add(0);
			params.add((String)impsData.get(6)); //tranRefNo
			paramTypes.add(0);
			params.add((String)impsData.get(7)); //apiRequest
			paramTypes.add(0);
			params.add((String)impsData.get(8)); //status
			paramTypes.add(0);
			params.add((String)impsData.get(9)); //isActive
			paramTypes.add(0);
			params.add((String)impsData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)impsData.get(10)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)impsData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)impsData.get(0), new String [] { "IMPSID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)impsData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)impsData.get(0), new String [] { "IMPSID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)impsData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertIMPSData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)impsData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertIMPSData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	
	public int insertMCBPaymentData(ArrayList paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnMCBPaymentReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			if(paymentData.get(2).toString().equals("PAYMENT_TRANS_ID"))
			{
				insQry.append("			notification_id,			");//5
			}
			else
			{
				insQry.append("			transaction_reference,			");//5
			}
			insQry.append("			payment_type,					");//6			
			insQry.append("			createdBy,						");//7
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//status	 4
			insQry.append("		      ?,							");//transaction_reference     5
			insQry.append("		      ?,							");//payment_type	 6
			insQry.append("		      ?,							");//createdBy	 7
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?)							");//createdUlId 9
		
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //status
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //transaction_reference
			paramTypes.add(0);
			params.add((String)paymentData.get(6)); //payment_type
			paramTypes.add(0);			
			params.add((String)paymentData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "PAYID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "PAYID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBPaymentData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)paymentData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBPaymentData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int insertMCBData(ArrayList quoteData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)quoteData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnMCBAPIReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2			
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			if(quoteData.get(2).toString().equals("QUOTE"))
			{
				insQry.append("			transaction_reference,			");//5
				insQry.append("			payment_type,					");//6
			}
			else if(quoteData.get(2).toString().equals("QUOTE_CONFIRMATION") || quoteData.get(2).toString().equals("QUOTE_CANCELLATION"))
			{
				insQry.append("			transaction_reference,			");//5
				insQry.append("			proposal_id,					");//6
			}
			else if(quoteData.get(2).toString().equals("CARD_RATE_PULL"))
			{
				insQry.append("			card_rate_id,				");//5
				insQry.append("			account_type,				");//6
			}
			insQry.append("			createdBy,						");//7
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2			
			insQry.append("		      ?,							");//apiRequest	 3
			insQry.append("		      ?,							");//status	 4
			if(quoteData.get(2).toString().equals("QUOTE")|| quoteData.get(2).toString().equals("QUOTE_CONFIRMATION") || quoteData.get(2).toString().equals("QUOTE_CANCELLATION"))
			{
				insQry.append("		      ?,							");//transaction_reference	 5
				insQry.append("		      ?,							");//payment_type or proposal_id	 6
			}
			else if(quoteData.get(2).toString().equals("CARD_RATE_PULL"))
			{
				insQry.append("		      ?,							");//card_rate_id	 5
				insQry.append("		      ?,							");//account_type	 6
			}
			insQry.append("		      ?,							");//createdBy	 7
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 9
		
			
			params.add((String)quoteData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)quoteData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)quoteData.get(2)); //apiName
			paramTypes.add(0);			
			params.add((String)quoteData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)quoteData.get(4)); //status
			paramTypes.add(0);
			
			if(quoteData.get(2).toString().equals("QUOTE") || quoteData.get(2).toString().equals("QUOTE_CONFIRMATION") || quoteData.get(2).toString().equals("QUOTE_CANCELLATION"))
			{
				params.add((String)quoteData.get(5)); //transaction_reference
				paramTypes.add(0);
				params.add((String)quoteData.get(6)); //payment_type
				paramTypes.add(0);
			}
			else if(quoteData.get(2).toString().equals("CARD_RATE_PULL"))
			{
				params.add((String)quoteData.get(5)); //card_rate_id
				paramTypes.add(0);
				params.add((String)quoteData.get(6)); //account_type
				paramTypes.add(0);
			}
			params.add((String)quoteData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)quoteData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)quoteData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)quoteData.get(0), new String [] { "APIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)quoteData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)quoteData.get(0), new String [] { "APIID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)quoteData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBQuoteData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)quoteData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBQuoteData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)quoteData.get(0));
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
	
	public int insertMCBCardRatePullData(ArrayList cardRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cardRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnMCBCardRatePullAPIReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			apiName,						");//1
			insQry.append("			apiRequest,						");//2
			insQry.append("			status,							");//3			
			insQry.append("			createdBy,						");//4
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//apiName 1			
			insQry.append("		      ?,							");//apiRequest 2
			insQry.append("		      ?,							");//status	 3
			insQry.append("		      ?,							");//createdBy	 4
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId
		
			
			params.add((String)cardRateData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)cardRateData.get(1)); //apiName
			paramTypes.add(0);			
			params.add((String)cardRateData.get(2)); //apiRequest
			paramTypes.add(0);
			params.add((String)cardRateData.get(3)); //status
			paramTypes.add(0);
			params.add((String)cardRateData.get(4)); //createdBy
			paramTypes.add(0);
			params.add((String)cardRateData.get(5)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)cardRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)cardRateData.get(0), new String [] { "APIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)cardRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)cardRateData.get(0), new String [] { "APIID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)cardRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBCardRatePullData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)cardRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBCardRatePullData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cardRateData.get(0));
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
	
	public int updateMCBCardRatePullAPIData(ArrayList cardRatePullData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cardRatePullData.get(0));
		
		try
		{
				updQry.append(" UPDATE	TxnMCBCardRatePullAPIReqResDtls  SET		");
				updQry.append("			apiResponse			= ? ,		");//2							
				updQry.append("			actCode				= ? ,		");//3
				updQry.append("			status				= ? ,		");//4							
				updQry.append("			updatedBy			= ? ,		");//5
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//6
				updQry.append(" WHERE	groupId				= ? 		");//0				
				updQry.append(" 	AND	apiId				= ? 	    ");//1

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)cardRatePullData.get(2));//apiResponse
				paramTypes.add(0);
				params.add((String)cardRatePullData.get(3)); //actCode
				paramTypes.add(0);				
				params.add((String)cardRatePullData.get(4)); //status
				paramTypes.add(0);							
				params.add((String)cardRatePullData.get(5));//updatedBy
				paramTypes.add(0);
				params.add((String)cardRatePullData.get(6));//updatedUlId
				paramTypes.add(0);
				params.add((String)cardRatePullData.get(0));//groupId
				paramTypes.add(0);				
				params.add((String)cardRatePullData.get(1));//apiId
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)cardRatePullData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBCardRatePullAPIData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cardRatePullData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBCardRatePullAPIData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cardRatePullData.get(0));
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
	
	public int insertMCBBalanceCheckData(ArrayList paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnMCBBalanceCheckReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			insQry.append("			accountId,						");//5			
			insQry.append("			createdBy,						");//6
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//8	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//status	 4
			insQry.append("		      ?,							");//accountId     5
			insQry.append("		      ?,							");//createdBy	 6
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?)							");//createdUlId 8
		
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //status
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //accountId
			paramTypes.add(0);						
			params.add((String)paymentData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "balId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "balId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBBalanceCheckData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)paymentData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBBalanceCheckData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateMCBAPIData(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	TxnMCBAPIReqResDtls  SET		");
				updQry.append("			apiResponse			= ? ,		");//4							
				updQry.append("			actCode				= ? ,		");//5
				if(mcbData.get(2).toString().equalsIgnoreCase("QUOTE") || mcbData.get(2).toString().equals("QUOTE_CONFIRMATION") || mcbData.get(2).toString().equals("QUOTE_CANCELLATION"))
				{
					updQry.append("			proposal_id			= ? ,		");//6				
					updQry.append("			quote_fx_rate		= ? ,		");//7
					updQry.append("			quote_expiration_date	= ? ,	");//8
				}
				else if(mcbData.get(2).toString().equalsIgnoreCase("CARD_RATE_PULL"))
				{
					updQry.append("			card_rate_valid_from = ? ,		");//6				
					updQry.append("			card_rate_valid_to	= ? ,		");//7
					updQry.append("			bid_rate	= ? ,				");//8
					updQry.append("			card_rate_id= ? ,				");//9
				}
				
				updQry.append("			status				= ? ,		");//9							
				updQry.append("			updatedBy			= ? ,		");
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	apiId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)mcbData.get(4));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(5)); //actCode
				paramTypes.add(0);
				if(mcbData.get(2).toString().equalsIgnoreCase("QUOTE") || mcbData.get(2).toString().equals("QUOTE_CONFIRMATION") || mcbData.get(2).toString().equals("QUOTE_CANCELLATION"))
				{
					params.add((String)mcbData.get(6));//proposal_id
					paramTypes.add(0);
					params.add((String)mcbData.get(7));//quote_fx_rate
					paramTypes.add(0);
					params.add((String)mcbData.get(8));//quote_expiration_date
					paramTypes.add(0);
					params.add((String)mcbData.get(9));//status
					paramTypes.add(0);	
				}
				else if(mcbData.get(2).toString().equalsIgnoreCase("CARD_RATE_PULL"))
				{
					params.add((String)mcbData.get(6));//card_rate_valid_from
					paramTypes.add(0);
					params.add((String)mcbData.get(7));//card_rate_valid_to
					paramTypes.add(0);
					params.add((String)mcbData.get(8));//bid_rate
					paramTypes.add(0);
					params.add((String)mcbData.get(9));//card_rate_id
					paramTypes.add(0);	
					params.add((String)mcbData.get(10));//status
					paramTypes.add(0);	
				}
										
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(3));//apiId
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBAPIData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBAPIData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int updateMCBPaymentData(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	TxnMCBPaymentReqResDtls  SET		");
				updQry.append("			apiResponse			= ? ,		");//4							
				updQry.append("			actCode				= ? ,		");//5
				updQry.append("			proposal_id			= ? ,		");//6
				if(!mcbData.get(2).toString().equals("MCB_PAYMENT_TRANS_ID"))
				{
					updQry.append("			transaction_reference		= ? ,		");//7
				}
				else
				{
					updQry.append("			notification_id		= ? ,		");//7
				}
				updQry.append("			fx_rate				= ? ,		");//8
				updQry.append("			fees_currency 		= ? ,		");//9				
				updQry.append("			fees_amount			= ? ,		");//10
				updQry.append("			charged_currency	= ? ,		");//11
				updQry.append("			charged_amount		= ? ,		");//12
				updQry.append("			credited_currency	= ? ,		");//13
				updQry.append("			credited_amount		= ? ,		");//14
				updQry.append("			principal_currency	= ? ,		");//15
				updQry.append("			principal_amount	= ? ,		");//16
				updQry.append("			payment_currency	= ? ,		");//17
				updQry.append("			payment_amount		= ? ,		");//18			
				updQry.append("			status				= ? ,		");//19
				updQry.append("			status_timestamp	= ? ,		");//20
				updQry.append("			status_pending_stage= ? ,		");//21
				updQry.append("			settlement_currency	= ? ,		");//22
				updQry.append("			settlement_amount	= ? ,		");//23
				updQry.append("			payment_origination_country	= ?, ");//24
				updQry.append("			sender_account_uri	= ? ,		");//25
				updQry.append("			recipient_account_uri	= ? ,	");//26
				updQry.append("			send_processed_date_time= ? ,	");//27
				updQry.append("			data_field_name	= ? ,			");//28
				updQry.append("			data_field_value	= ? ,		");//29
				updQry.append("			respStatus	= ? ,				");//32
				updQry.append("			failReasonCode	= ? ,			");//33
				updQry.append("			failReasonDesc	= ? ,			");//34
				updQry.append("			apiRequest	= ? ,				");//35
				updQry.append("			updatedBy			= ? ,		");
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	payId				= ? 	    ");//3

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)mcbData.get(4));//apiResponse
				paramTypes.add(0);
				
				params.add((String)mcbData.get(5)); //actCode
				paramTypes.add(0);
				
				params.add((String)mcbData.get(6));//proposal_id
				paramTypes.add(0);
				
				params.add((String)mcbData.get(7));//payment_id
				paramTypes.add(0);
				
				params.add((String)mcbData.get(8));//fx_rate
				paramTypes.add(0);
			
				params.add((String)mcbData.get(9));//fees_currency
				paramTypes.add(0);
				
				params.add((String)mcbData.get(10));//fees_amount
				paramTypes.add(0);
				
				params.add((String)mcbData.get(11));//charged_currency
				paramTypes.add(0);
				
				params.add((String)mcbData.get(12));//charged_amount
				paramTypes.add(0);
				
				params.add((String)mcbData.get(13));//credited_currency
				paramTypes.add(0);
				
				params.add((String)mcbData.get(14));//credited_amount
				paramTypes.add(0);
				
				params.add((String)mcbData.get(15));//principal_currency
				paramTypes.add(0);
				
				params.add((String)mcbData.get(16));//principal_amount
				paramTypes.add(0);
				
				params.add((String)mcbData.get(17));//payment_currency
				paramTypes.add(0);
				
				params.add((String)mcbData.get(18));//payment_amount
				paramTypes.add(0);	
				
				params.add((String)mcbData.get(19));//status
				paramTypes.add(0);
				
				params.add((String)mcbData.get(20));//status_timestamp
				paramTypes.add(0);
				
				params.add((String)mcbData.get(21));//status_pending_stage
				paramTypes.add(0);
				
				params.add((String)mcbData.get(22));//settlement_currency
				paramTypes.add(0);
				
				params.add((String)mcbData.get(23));//settlement_amount
				paramTypes.add(0);
				
				params.add((String)mcbData.get(24));//payment_origination_country
				paramTypes.add(0);
				
				params.add((String)mcbData.get(25));//sender_account_uri
				paramTypes.add(0);
				
				params.add((String)mcbData.get(26));//recipient_account_uri
				paramTypes.add(0);
				
				params.add((String)mcbData.get(27));//send_processed_date_time
				paramTypes.add(0);
				
				params.add((String)mcbData.get(28));//data_field_name
				paramTypes.add(0);
				
				params.add((String)mcbData.get(29));//data_field_value
				paramTypes.add(0);
				
				params.add((String)mcbData.get(32));//resp Status
				paramTypes.add(0);
				
				params.add((String)mcbData.get(33));//reasonCode
				paramTypes.add(0);
				
				params.add((String)mcbData.get(34));//reasonDesc
				paramTypes.add(0);
				
				params.add((String)mcbData.get(35));//reasonDesc
				paramTypes.add(0);
				
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				
				params.add((String)mcbData.get(3));//payId
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBPaymentData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBPaymentData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int updateMCBPaymentTransStatus(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	TransactionStatusDetails  SET		");
				updQry.append("		statusCode			= ?,				");
				updQry.append("		authorizedBy		= ? ,				");
				updQry.append("		authorizedDate		= " + currentdatetime + ",  ");
				updQry.append("		recordStatus		= 'A' 				");
				updQry.append("	WHERE 										");
				updQry.append("		rgtn				= ?					");

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)mcbData.get(31));//statusTo
				paramTypes.add(0);
				params.add("-7");
				paramTypes.add(0);
				params.add((String)mcbData.get(30));//rgtn
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBPaymentTransStatus", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBPaymentTransStatus", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int updateMCBBalanceCheckData(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	TxnMCBBalanceCheckReqResDtls  SET		");
				updQry.append("			apiResponse			= ? ,		");//4
				updQry.append("			status				= ? ,		");//5
				updQry.append("			accountState		= ? ,		");//6
				updQry.append("			availableBalance_Amount	= ? ,	");//7
				updQry.append("			availableBalance_Currency	= ? ,");//8
				updQry.append("			thresholdAmount		= ? ,		");//9		
				updQry.append("			threshold_Currency	= ? ,		");//10				
				updQry.append("			updatedBy			= ? ,		");
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	balId				= ? 	    ");//3

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)mcbData.get(4));//apiResponse //4
				paramTypes.add(0);
				
				params.add((String)mcbData.get(5)); //status //5
				paramTypes.add(0);
				
				params.add((String)mcbData.get(6)); //accountState //6
				paramTypes.add(0);
				
				params.add((String)mcbData.get(7));//availableBalance_Amount //7
				paramTypes.add(0);
				
				params.add((String)mcbData.get(8));//availableBalance_Currency //8
				paramTypes.add(0);
				
				params.add((String)mcbData.get(9));//thresholdAmount //9
				paramTypes.add(0);
			
				params.add((String)mcbData.get(10));//thresholdAmount_currency //10
				paramTypes.add(0);
				
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				
				params.add((String)mcbData.get(3));//balId
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBBalanceCheckData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBBalanceCheckData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int insertAccountInfo(ArrayList impsData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)impsData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO RecvAccountReqResp (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			nickName,						");//2
			insQry.append("			accountNo,						");//3
			insQry.append("			ifscCode,						");//4
			insQry.append("			amount,							");//5
			insQry.append("			apiRequest,						");//6
			insQry.append("			status,							");//7
			insQry.append("			isActive,						");//8
			insQry.append("			createdBy,						");//9
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId,					");//10
			insQry.append("			apiType  )	VALUES	(		");//11		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//nickName 2
			insQry.append("		      ?,			    			");//accountNo	 3
			insQry.append("		      ?,							");//ifscCode	 4
			insQry.append("		      ?,							");//amount     5
			insQry.append("		      ?,							");//apiRequest	 6
			insQry.append("		      ?,							");//status	 7
			insQry.append("		      ?,							");//isActive	 8
			insQry.append("		      ?,							");//createdBy	 9
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?,							");//createdUlId 10
			insQry.append("		      ?)							");//apiType 11
		
			
			params.add((String)impsData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)impsData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)impsData.get(2)); //nickName
			paramTypes.add(0);
			params.add((String)impsData.get(3)); //accountNo
			paramTypes.add(0);
			params.add((String)impsData.get(4)); //ifscCode
			paramTypes.add(0);
			params.add((String)impsData.get(5)); //amount
			paramTypes.add(0);
			params.add((String)impsData.get(6)); //apiRequest
			paramTypes.add(0);
			params.add((String)impsData.get(7)); //status
			paramTypes.add(0);
			params.add((String)impsData.get(8)); //isActive
			paramTypes.add(0);
			params.add((String)impsData.get(9)); //createdBy
			paramTypes.add(0);
			params.add((String)impsData.get(10)); //createdUlId
			paramTypes.add(0);
			params.add((String)impsData.get(11)); //apType
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)impsData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)impsData.get(0), new String [] { "KCBACCTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)impsData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)impsData.get(0), new String [] { "KCBACCTID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)impsData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in RecvAccountReqResp inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)impsData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in RecvAccountReqResp", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	
	public int insertGmtComplinceCheck(ArrayList impsData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)impsData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO GMTComplianceCheck (		");
			insQry.append("			groupId,						");//0
			insQry.append("			rgtn,							");//1
			insQry.append("			request,						");//7
			insQry.append("			createdDate  )	VALUES	(		");//10		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//rgtn	 1
			insQry.append("		      ?,			    			");//request 2
			insQry.append("		 " + currentdatetime +" )	");//createdDate 
				
			params.add((String)impsData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)impsData.get(1)); //rgtn
			paramTypes.add(0);
			params.add((String)impsData.get(2)); //request
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)impsData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)impsData.get(0), new String [] { "GMTCOMPID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)impsData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)impsData.get(0), new String [] { "GMTCOMPID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)impsData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertGmtComplinceCheck inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)impsData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGmtComplinceCheck", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	
	public int updateAccountInfo(ArrayList impsData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)impsData.get(0));
		
		try
		{
				updQry.append(" UPDATE	RecvAccountReqResp  SET			");
				updQry.append("			apiResponse			= ? ,		");//3
				updQry.append("			customerID			= ? ,		");//4							
				updQry.append("			kcbbeneName			= ? ,		");//5
				updQry.append("			status				= ? ,		");//6
				updQry.append("			isActive			= ? ,		");//7
				updQry.append("			updatedBy			= ? ,		");//8
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//9
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	kcbAcctId			= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)impsData.get(3));
				paramTypes.add(0);
				params.add((String)impsData.get(4));
				paramTypes.add(0);
				params.add((String)impsData.get(5));
				paramTypes.add(0);
				params.add((String)impsData.get(6));
				paramTypes.add(0);
				params.add((String)impsData.get(7));
				paramTypes.add(0);
				params.add((String)impsData.get(8));
				paramTypes.add(0);
				params.add((String)impsData.get(9));
				paramTypes.add(0);
				params.add((String)impsData.get(0));
				paramTypes.add(0);
				params.add((String)impsData.get(1));
				paramTypes.add(0);
				params.add((String)impsData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)impsData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in RecvAccountReqResp", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in RecvAccountReqResp", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	
	public int updateGmtComplinceCheck(ArrayList impsData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
				updQry.append(" UPDATE	GMTComplianceCheck  SET			");
				updQry.append("			gmtSenderId			= ? ,		");//3
				updQry.append("			gmtReceiverId		= ? ,		");//4							
				updQry.append("			gmtErrorCode		= ? ,		");//5
				updQry.append("			gmtStatus			= ? ,		");//6
				updQry.append("			gmtPassword			= ? ,		");//7
				updQry.append("			gmtReceipt			= ? ,		");//8
				updQry.append("			gmtMessage			= ? ,		");//9
				updQry.append("			gmtValid			= ? ,		");//10
				updQry.append("			response			= ? 		");//11
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	GmtCompId		= ? 	    ");//1
				updQry.append(" 	AND	rgtn				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)impsData.get(3));
				paramTypes.add(0);
				params.add((String)impsData.get(4));
				paramTypes.add(0);
				params.add((String)impsData.get(5));
				paramTypes.add(0);
				params.add((String)impsData.get(6));
				paramTypes.add(0);
				params.add((String)impsData.get(7));
				paramTypes.add(0);
				params.add((String)impsData.get(8));
				paramTypes.add(0);
				params.add((String)impsData.get(9));
				paramTypes.add(0);
				params.add((String)impsData.get(10));
				paramTypes.add(0);
				params.add((String)impsData.get(11));
				paramTypes.add(0);
				params.add((String)impsData.get(0));
				paramTypes.add(0);
				params.add((String)impsData.get(1));
				paramTypes.add(0);
				params.add((String)impsData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)impsData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in GMTComplianceCheck", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in GMTComplianceCheck", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	public int updateIMPSData2(ArrayList impsData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)impsData.get(0));
		
		try
		{
				updQry.append(" UPDATE	TxnIMPSReqRespDtls  SET			");
				updQry.append("			apiResponse			= ? ,		");//3							
				updQry.append("			actCode				= ? ,		");//4
				updQry.append("			responseText		= ? ,		");//5
				updQry.append("			beneName			= ? ,		");//6
				updQry.append("			status				= ? ,		");//7
				updQry.append("			isActive			= ? ,		");//8
				updQry.append("			apiRequest			= ? ,		");//9				
				updQry.append("			bankRRN				= ? ,		");//9				
				updQry.append("			tranRefNo			= ? ,		");//9				
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//10
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	impsId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)impsData.get(3));
				paramTypes.add(0);
				params.add((String)impsData.get(4));
				paramTypes.add(0);
				params.add((String)impsData.get(5));
				paramTypes.add(0);
				params.add((String)impsData.get(6));
				paramTypes.add(0);
				params.add((String)impsData.get(7));
				paramTypes.add(0);
				params.add((String)impsData.get(8));
				paramTypes.add(0);
				params.add((String)impsData.get(10));
				paramTypes.add(0);
				params.add((String)impsData.get(11));
				paramTypes.add(0);
				params.add((String)impsData.get(12));
				paramTypes.add(0);
				params.add((String)impsData.get(1));
				paramTypes.add(0);
				params.add((String)impsData.get(9));
				paramTypes.add(0);
				params.add((String)impsData.get(0));
				paramTypes.add(0);
				params.add((String)impsData.get(1));
				paramTypes.add(0);
				params.add((String)impsData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)impsData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateIMPSData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateIMPSData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	
	public int insertIMPSDisbData2(ArrayList impsData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)impsData.get(0));
		
		try
		{				
			insQry.append(" INSERT INTO IMPSDisbReqRespDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			accountNo,						");//3
			insQry.append("			ifscCode,						");//4
			insQry.append("			amount,							");//5
			insQry.append("			remAcno,						");//6
			insQry.append("			apiRequest,						");//7
			insQry.append("			status,							");//8
			insQry.append("			isActive,						");//9
			insQry.append("			createdBy,						");//1
			insQry.append("			createdUlId,					");//10
			insQry.append("			requestType,					");//11
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		      ?,							");//groupId 
			insQry.append("		      ?,			    			");//userId	 
			insQry.append("		      ?,			    			");//rgtn 
			insQry.append("		      ?,			    			");//accountNo	 
			insQry.append("		      ?,							");//ifscCode	 
			insQry.append("		      ?,							");//amount 
			insQry.append("			  ?,							");//remAcno
			insQry.append("		      ?,							");//apiRequest	 
			insQry.append("		      ?,							");//status	 
			insQry.append("		      ?,							");//isActive	 
			insQry.append("		      ?,							");//createdBy	 
			insQry.append("		      ?,							");//createdUlId
			insQry.append("		      ?,							");//requestType
			insQry.append("		 " + currentdatetime +" )	");//createdDate
			

			params.add((String)impsData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)impsData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)impsData.get(2)); //rgtn
			paramTypes.add(0);
			params.add((String)impsData.get(3)); //accountNo
			paramTypes.add(0);
			params.add((String)impsData.get(4)); //ifscCode
			paramTypes.add(0);
			params.add((String)impsData.get(5)); //amount
			paramTypes.add(0);
			params.add((String)impsData.get(6)); //remAcno
			paramTypes.add(0);
			params.add((String)impsData.get(7)); //apiRequest
			paramTypes.add(0);
			params.add((String)impsData.get(8)); //isActive
			paramTypes.add(0);
			params.add((String)impsData.get(9)); //status
			paramTypes.add(0);
			params.add((String)impsData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)impsData.get(10)); //createdUlId
			paramTypes.add(0);
			params.add((String)impsData.get(11)); //requestType
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)impsData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)impsData.get(0), new String [] { "IMDSID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)impsData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)impsData.get(0), new String [] { "IMDSID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)impsData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertIMPSDisb2Data inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)impsData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertIMPSDisb2Data", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	
	public int updateIMPSDisbData2(ArrayList impsData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)impsData.get(0));
		
		try
		{
				updQry.append(" UPDATE	IMPSDisbReqRespDtls  SET		");
				updQry.append("			apiResponse			= ? ,		");//3							
				updQry.append("			actCode				= ? ,		");//4
				updQry.append("			responseText		= ? ,		");//5
				updQry.append("			beneName			= ? ,		");//6
				updQry.append("			tranRefNo			= ? ,		");//7
				updQry.append("			status				= ? ,		");//8
				updQry.append("			isActive			= ? ,		");//9
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ?, 		");//10
				updQry.append("			apiRequest			= ?, 		");//11
				updQry.append("			bankRRN				= ?, 		");//12		
				updQry.append("			errrDesc			= ? 		");//13
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	imdsId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)impsData.get(3));
				paramTypes.add(0);
				params.add((String)impsData.get(4));
				paramTypes.add(0);
				params.add((String)impsData.get(5));
				paramTypes.add(0);
				params.add((String)impsData.get(6));
				paramTypes.add(0);
				params.add((String)impsData.get(7));
				paramTypes.add(0);
				params.add((String)impsData.get(8));
				paramTypes.add(0);
				params.add((String)impsData.get(9));
				paramTypes.add(0);
				params.add((String)impsData.get(1));
				paramTypes.add(0);
				params.add((String)impsData.get(10));
				paramTypes.add(0);
				params.add((String)impsData.get(11));
				paramTypes.add(0);
				params.add((String)impsData.get(12));
				paramTypes.add(0);
				params.add((String)impsData.get(13));
				paramTypes.add(0);
				params.add((String)impsData.get(0));
				paramTypes.add(0);
				params.add((String)impsData.get(1));
				paramTypes.add(0);
				params.add((String)impsData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)impsData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateIMPSDisbData2", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateIMPSDisbData2", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)impsData.get(0));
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
	
	public ArrayList getEOTPData(String groupId,String otpType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		query.append(" SELECT						");
		query.append("		 transactionCode,		");//0
		query.append("		 applicationName		");//1	
		query.append(" FROM	 						");
		query.append("		eotpCodeMap 			");
		query.append(" WHERE					    ");
		query.append("		otpType		= ? 		");
		query.append("	AND	groupId 	=	?		");
		
		params.add(otpType);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getEOTPData", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		
		return result;
	}
	
	public String getGroupCountryWiseMandte(String groupId, String mandateCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String vostroAcc				= "";
		
		query.append(" SELECT					");
		query.append("		groupId,			");
		query.append("		countryCode,	    ");
		query.append("		mandateCode,		");
		query.append("		accountNo			");
		query.append(" FROM						");
		query.append("		GroupCountryMandate ");
		query.append(" WHERE 					");
		query.append("	   groupId = ?	    	");
		query.append(" AND isActive = 'Y'	    ");
		query.append(" AND mandateCode = ?	    ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(mandateCode);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryWiseMandte","Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		if(null != result && result.size() >0)
		{
			String temp[] = (String [])result.get(0);
			vostroAcc	= temp[3];
		}
		
		return vostroAcc;
	}
	
	public int getJumioUserCount(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		int count 	= 0;
		
		query.append(" SELECT				 	 	");
		query.append("		count(tjnId)			");
		query.append("	FROM				  		");	
		query.append("		TxnJumioNetverifyDtls	");
		query.append("	WHERE				  		");
		query.append("		groupId = ?		  		");
		query.append("	AND	userId = ?		  		");
		query.append("	AND	idScanStatus in ('SUCCESS','ERROR')		  		");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
			
			if(result != null && result.size()>0)
			{
				String[] userData = (String[]) result.get(0);
				count =  Integer.parseInt(userData[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getJumioUserCount", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		return count;
	}
	
	public int getShuftiUserCount(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		int count 	= 0;

		query.append(" SELECT				 	 	");
		query.append("		kycCount				");
		query.append("	FROM				  		");	
		query.append("		SenderKYCDetails		");
		query.append("	WHERE				  		");
		query.append("		groupId = ?		  		");
		query.append("	AND	userId = ?		  		");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
			
			if(result != null && result.size()>0)
			{
				String[] userData = (String[]) result.get(0);
				count =  Integer.parseInt(userData[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getShuftiUserCount", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		return count;
	}
	
	public int getTUUserCount(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		int count 	= 0;
		
		query.append(" SELECT				 	 	");
		query.append("		count(tuId)				");
		query.append("	FROM				  		");	
		query.append("		TxnTransUnionDtls		");
		query.append("	WHERE				  		");
		query.append("		groupId = ?		  		");
		query.append("	AND	userId = ?		  		");
		query.append("	AND	tu_AuthQuestion in ('ERROR')	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
			
			if(result != null && result.size()>0)
			{
				String[] userData = (String[]) result.get(0);
				count =  Integer.parseInt(userData[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTUUserCount", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		return count;
	}
	
	public ArrayList getGlobalPayDetail(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT						");
		query.append("		 txnErrMsg				");//0	
		query.append(" FROM	 						");
		query.append("		GlobalPayReqResDtls 	");
		query.append(" WHERE					    ");
		query.append("		rgtn		= ? 		");
		query.append("	AND	userId		= ? 		");
		query.append(" order  by updatedDate desc	");
		
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGlobalPayDetail", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		
		return result;
	}
	
	public ArrayList getCDCIMatchedName(ArrayList cdciData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT						");
		query.append("		 matchedName			");//0	
		query.append(" FROM	 						");
		query.append("		TxnCDCIReqResDtls 		");
		query.append(" WHERE					    ");
		query.append("		userId		= ? 		");
		query.append(" AND	nickName	= ? 		");
		query.append(" AND	status 		= 'S' 		");
		query.append(" order  by createddate desc	");
		
		params.add((String)cdciData.get(1));
		paramTypes.add(0);
		params.add((String)cdciData.get(2));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)cdciData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCDCIMatchedName", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)cdciData.get(0));
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		
		return result;
	}
	
	public int insertE2FAData(ArrayList data)
	{     
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer insQry				= new StringBuffer();
		// StringBuffer updQry			= new StringBuffer();
		int insertResult				= -1;		
	
		try
		{		
			insQry.append(" INSERT INTO E2FAReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			systemTraceAuditNumber,			");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			insQry.append("			operation,						");//5
			insQry.append("			otpType,						");//8
			insQry.append("			mobileNo,						");//9
			insQry.append("			createdBy,						");//6
			insQry.append("			createdUlId,					");//7
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7			
			insQry.append("		 " + Constants.currentdatetime +" )	");//createdDate
		
			params.add(data.get(0)); //groupId
			paramTypes.add(0);
			params.add(data.get(1)); //userId
			paramTypes.add(0);
			params.add(data.get(2)); //systemTraceAuditNumber
			paramTypes.add(0);
			params.add(data.get(3)); //apiRequest
			paramTypes.add(0);
			params.add(data.get(4)); //status
			paramTypes.add(0);
			params.add(data.get(5)); //operation
			paramTypes.add(0);
			params.add(data.get(8)); //otpType
			paramTypes.add(0);
			params.add(data.get(9)); //mobileNo
			paramTypes.add(0);
			params.add(data.get(6)); //createdBy
			paramTypes.add(0);
			params.add(data.get(7)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)data.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)data.get(0), new String [] { "ID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)data.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)data.get(0), new String [] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)data.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertE2FAData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)data.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertE2FAData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)data.get(0));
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
	
	public int updateE2FAData(ArrayList data)
	{      
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String userId = (String) data.get(1);
		try
		{
			updQry.append(" UPDATE	E2FAReqResDtls SET			");
			updQry.append("			apiResponse			= ? ,		");//3							
			updQry.append("			status				= ? ,		");//4
			updQry.append("			updatedBy			= ? ,		");//5
			updQry.append("			updatedDate			=" + Constants.currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ?, 		");//6
			updQry.append("			apiRequest			= ?,		");//7		
			updQry.append("			txnId				= ?			");//8		
			updQry.append(" WHERE	groupId				= ? 		");//0
			
			if(userId!=null && !userId.isEmpty()) {
				updQry.append(" 	AND	userId				= ? 	");//1
			}
			
			updQry.append(" 	AND	id					= ? 	    ");//2

			params		= new ArrayList<>();
			paramTypes	= new ArrayList<>();

			params.add(data.get(3));//apiResponse
			paramTypes.add(0);
			params.add(data.get(4));//status
			paramTypes.add(0);
			params.add(data.get(5));//updatedBy
			paramTypes.add(0);
			params.add(data.get(6));//updatedUlId
			paramTypes.add(0);
			params.add(data.get(7));//apiRequest
			paramTypes.add(0);
			params.add(data.get(8));//txnId
			paramTypes.add(0);
			
			params.add(data.get(0));//groupId
			paramTypes.add(0);
			
			if(userId!=null && !userId.isEmpty()) {
				params.add(data.get(1));//userId
				paramTypes.add(0);
			}
			
			params.add(data.get(2));//table id
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)data.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateE2FAData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)data.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateE2FAData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)data.get(0));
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
	
	public ArrayList getE2FAData(ArrayList data)
	{      
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer query 			= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		try
		{
			query.append(" SELECT	* FROM  E2FAReqResDtls 		  	");
			query.append(" WHERE	groupId				= ? 		");//0
			query.append(" 	AND	userId				= ? 	    ");//1
			query.append(" 	AND	txnId				= ? 	    ");//2
			
			params		= new ArrayList<>();
			paramTypes	= new ArrayList<>();

			params.add(data.get(0));//groupId
			paramTypes.add(0);
			params.add(data.get(1));//userId
			paramTypes.add(0);
			params.add(data.get(2));//txnId
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(query, params, paramTypes, (String)data.get(0)); 
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getE2FAData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)data.get(0));
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in getE2FAData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)data.get(0));
		}
		
		return result;
	}
	
	public ArrayList getBankCode(ArrayList recvDtsl)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT						");
		query.append("		 a.bankCode				");//0	
		query.append(" FROM	 						");
		query.append("		GroupBanks 	a, bank b 	");
		query.append(" WHERE					    ");
		query.append(" a.bankid=b.bankid	 		");
		query.append(" AND	a.groupId		= ? 	");
		query.append(" AND	a.countryCode	= ? 	");
		query.append(" AND	b.bankName 		= ? 	");
		
		
		params.add((String)recvDtsl.get(0)); //Groupid
		paramTypes.add(0);
		params.add((String)recvDtsl.get(1)); //countryCode
		paramTypes.add(0);
		params.add((String)recvDtsl.get(2)); // bankid
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)recvDtsl.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCDCIMatchedName", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)recvDtsl.get(0));
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		
		return result;
	}

	public int insertSSOData(ArrayList ssoData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
				
		try
		{		
			insQry.append(" INSERT INTO SSOMaster (					");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			ssoRequest,						");//3			
			insQry.append("			createdBy,						");//4
			insQry.append("			createdUlId,					");//5
			insQry.append("			createdDate  )	VALUES	(		");//6
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		 " + Constants.currentdatetime +" )	");//createdDate
		
			params.add(ssoData.get(0)); //groupId
			paramTypes.add(0);
			params.add(ssoData.get(1)); //userId
			paramTypes.add(0);
			params.add(ssoData.get(2)); //requestType
			paramTypes.add(0);
			params.add(ssoData.get(3)); //ssoRequest
			paramTypes.add(0);
			params.add(ssoData.get(4)); //createdBy
			paramTypes.add(0);
			params.add(ssoData.get(5)); //createdUlId
			paramTypes.add(0);		
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)ssoData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)ssoData.get(0), new String [] { "ssoId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)ssoData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)ssoData.get(0), new String [] { "ssoId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)ssoData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertSSOData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)ssoData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertSSOData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ssoData.get(0));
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

	public int updateSSOData(ArrayList ssoData) 
	{
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	SSOMaster SET					");
			updQry.append("			ssoResponse			= ? ,		");
			updQry.append("			status				= ? ,		");
			updQry.append("			statusDesc			= ? ,		");
			updQry.append("			customerType		= ? ,		");
			updQry.append("			CIF					= ? ,		");
			updQry.append("			fullName			= ? ,		");
			updQry.append("			emailId				= ? ,		");
			updQry.append("			accountNumber		= ? ,		");
			updQry.append("			beneBank			= ? ,		");
			updQry.append("			schemeCode			= ? ,		");
			updQry.append("			address				= ? ,		");
			updQry.append("			city				= ? ,		");
			updQry.append("			state				= ? ,		");
			updQry.append("			country				= ? ,		");
			updQry.append("			postalCode			= ? ,		");
			updQry.append("			mobileCountryCode	= ? ,		");
			updQry.append("			mobileNumber		= ? ,		");			
			updQry.append("			loginId				= ? ,		");			
			updQry.append("			updatedBy			= ? ,		");
			updQry.append("			updatedDate			=" + Constants.currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");	
			
			if(!"".equals(ssoData.get(24)))
			{
				updQry.append("		,sessionId			= ? 		");	
			}
			
			if(!"".equals(ssoData.get(25)))
			{
				updQry.append("		,merchantId			= ? 		");	
			}
			
			if(!"".equals(ssoData.get(26)))
			{
				updQry.append("		,backRedirectUrl	= ? 		");	
			}
			
			if(!"".equals(ssoData.get(27)))
			{
				updQry.append("		,sessionValidateUrl	= ? 		");	
			}
			
			updQry.append(" WHERE	groupId				= ? 		");
			updQry.append(" 	AND	userId				= ? 	    ");
			updQry.append(" 	AND	ssoId				= ? 	    ");

			params		= new ArrayList<>();
			paramTypes	= new ArrayList<>();

			params.add(ssoData.get(6));//ssoResponse
			paramTypes.add(0);
			params.add(ssoData.get(7));//status
			paramTypes.add(0);
			params.add(ssoData.get(8));//statusDesc
			paramTypes.add(0);
			params.add(ssoData.get(9));//customerType
			paramTypes.add(0);
			params.add(ssoData.get(10));//CIF
			paramTypes.add(0);
			params.add(ssoData.get(11));//fullName
			paramTypes.add(0);
			params.add(ssoData.get(12));//emailId
			paramTypes.add(0);
			params.add(ssoData.get(13));//accountNumber
			paramTypes.add(0);
			params.add(ssoData.get(14));//beneBank
			paramTypes.add(0);
			params.add(ssoData.get(15));//schemeCode
			paramTypes.add(0);
			params.add(ssoData.get(16));//address
			paramTypes.add(0);
			params.add(ssoData.get(17));//city
			paramTypes.add(0);
			params.add(ssoData.get(18));//state
			paramTypes.add(0);
			params.add(ssoData.get(19));//country
			paramTypes.add(0);
			params.add(ssoData.get(20));//postalCode
			paramTypes.add(0);
			params.add(ssoData.get(21));//mobileCountryCode
			paramTypes.add(0);
			params.add(ssoData.get(22));//mobileNumber
			paramTypes.add(0);
			params.add(ssoData.get(12));//loginId
			paramTypes.add(0);
			params.add(ssoData.get(12));//updatedBy
			paramTypes.add(0);
			params.add(ssoData.get(5));//updatedUlId
			paramTypes.add(0);
			
			if(!"".equals(ssoData.get(24)))
			{
				params.add(ssoData.get(24)); //sessionId
				paramTypes.add(0);
			}
			
			if(!"".equals(ssoData.get(25)))
			{
				params.add(ssoData.get(25)); //merchantId
				paramTypes.add(0);
			}
			
			if(!"".equals(ssoData.get(26)))
			{
				params.add(ssoData.get(26)); //backRedirectUrl
				paramTypes.add(0);
			}
			
			if(!"".equals(ssoData.get(27)))
			{
				params.add(ssoData.get(27)); //sessionValidateUrl
				paramTypes.add(0);
			}
			
			params.add(ssoData.get(0));//groupId
			paramTypes.add(0);
			params.add(ssoData.get(1));//userId
			paramTypes.add(0);
			params.add(ssoData.get(23));//ssoId
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)ssoData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateSSOData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ssoData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSSOData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ssoData.get(0));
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

	public int insertCRMData(ArrayList crmData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
				
		try
		{	
			insQry.append(" INSERT INTO crmLeadMaster (				");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			loginId,						");//2
			insQry.append("			requestType,					");//3
			insQry.append("			request,						");//4			
			insQry.append("			response,						");//5			
			insQry.append("			status,							");//6			
			insQry.append("			isSuccess,						");//7			
			insQry.append("			message,						");//8			
			insQry.append("			itemKey,						");//9			
			insQry.append("			createdBy,						");//10
			insQry.append("			createdUlId,					");//11
			insQry.append("			customerName,					");//12
			insQry.append("			mobilePhone,					");//13
			insQry.append("			countryCode,					");//14
			insQry.append("			createdDate  )	VALUES	(		");//15
			insQry.append("		      ?,?,?,?,?,?,?,				");
			insQry.append("		      ?,?,?,?,?,?,?,?,			    ");
			insQry.append("		 " + Constants.currentdatetime +" )	");//createdDate
		
			params.add(crmData.get(0)); //groupId
			paramTypes.add(0);
			params.add(crmData.get(1)); //userId
			paramTypes.add(0);
			params.add(crmData.get(2)); //loginId
			paramTypes.add(0);
			params.add(crmData.get(3)); //requestType
			paramTypes.add(0);
			params.add(crmData.get(4)); //request
			paramTypes.add(0);
			params.add(crmData.get(5)); //response
			paramTypes.add(0);
			params.add(crmData.get(6)); //status
			paramTypes.add(0);
			params.add(crmData.get(9)); //isSuccess
			paramTypes.add(0);
			params.add(crmData.get(8)); //message
			paramTypes.add(0);
			params.add(crmData.get(7)); //itemKey
			paramTypes.add(0);			
			params.add(crmData.get(10)); //createdBy
			paramTypes.add(0);
			params.add(crmData.get(11)); //createdUlId
			paramTypes.add(0);		
			params.add(crmData.get(12)); //customerName
			paramTypes.add(0);		
			params.add(crmData.get(13)); //mobilePhone
			paramTypes.add(0);		
			params.add(crmData.get(14)); //countryCode
			paramTypes.add(0);	
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)crmData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)crmData.get(0), new String [] { "clId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)crmData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)crmData.get(0), new String [] { "clId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)crmData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCRMData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)crmData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCRMData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)crmData.get(0));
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
	
	public int insertiblAccountdtls(ArrayList iblAccountDtls) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
				
		try
		{		
			insQry.append(" INSERT INTO iblAccountEnquiry (					");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			accountNo,						");//2
			insQry.append("			iblRequest,						");//3			
			insQry.append("			createdBy,						");//4
			insQry.append("			createdUlId,					");//5
			insQry.append("			createdDate  )	VALUES	(		");//6
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		 " + Constants.currentdatetime +" )	");//createdDate
		
			params.add(iblAccountDtls.get(0)); //groupId
			paramTypes.add(0);
			params.add(iblAccountDtls.get(1)); //userId
			paramTypes.add(0);
			params.add(iblAccountDtls.get(2)); //accountNo
			paramTypes.add(0);
			params.add(iblAccountDtls.get(3)); //iblRequest
			paramTypes.add(0);
			params.add(iblAccountDtls.get(4)); //createdBy
			paramTypes.add(0);
			params.add(iblAccountDtls.get(5)); //createdUlId
			paramTypes.add(0);		
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)iblAccountDtls.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)iblAccountDtls.get(0), new String [] { "IBLACCTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)iblAccountDtls.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)iblAccountDtls.get(0), new String [] { "IBLACCTID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)iblAccountDtls.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertiblAccountdtls inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)iblAccountDtls.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertiblAccountdtls", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iblAccountDtls.get(0));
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

	public int updateiblAccountdtls(ArrayList iblAccountDtls) 
	{
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	iblAccountEnquiry SET			");
			updQry.append("			iblResponse			= ? ,		");
			updQry.append("			iblAcctStatus		= ? ,		");
			updQry.append("			iblAcctName			= ? ,		");
			updQry.append("			updatedBy			= ? ,		");
			updQry.append("			updatedDate			=" + Constants.currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");	
			updQry.append(" WHERE	groupId				= ? 		");
			updQry.append(" 	AND	userId				= ? 	    ");
			updQry.append(" 	AND	iblAcctId			= ? 	    ");

			params		= new ArrayList<>();
			paramTypes	= new ArrayList<>();

			params.add(iblAccountDtls.get(2));//iblResponse
			paramTypes.add(0);
			params.add(iblAccountDtls.get(3));//iblAccountStatus
			paramTypes.add(0);
			params.add(iblAccountDtls.get(4));//iblAcctName
			paramTypes.add(0);
			params.add(iblAccountDtls.get(5));//updatedBy
			paramTypes.add(0);
			params.add(iblAccountDtls.get(6));//updatedUlId
			paramTypes.add(0);
			params.add(iblAccountDtls.get(0));//groupId
			paramTypes.add(0);
			params.add(iblAccountDtls.get(1));//userId
			paramTypes.add(0);
			params.add(iblAccountDtls.get(7));//iblAccountId
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)iblAccountDtls.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateiblAccountdtls", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iblAccountDtls.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateiblAccountdtls", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iblAccountDtls.get(0));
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
	
	public int getFIBENEUserCount(String groupId, String userId, String nickName)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		int count 	= 0;

		query.append(" SELECT				 	 	");
		query.append("		count(fiId)				");
		query.append("	FROM				  		");	
		query.append("		TxnFiReqResDtls			");
		query.append("	WHERE				  		");
		query.append("		groupId = ?		  		");
		query.append("	AND	userId = ?		  		");
		query.append("	AND	nickName = ?		  	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(nickName);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
			
			if(result != null && result.size()>0)
			{
				String[] userData = (String[]) result.get(0);
				count =  Integer.parseInt(userData[0]);
				
				if(count == 0)
				{
					count = 1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFIBENEUserCount", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		return count;
	}

	public int insertAxiomData(ArrayList data)
	{     
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer insQry				= new StringBuffer();
		// StringBuffer updQry			= new StringBuffer();
		int insertResult				= -1;		
	
		try
		{		
			insQry.append(" INSERT INTO AxiomReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			systemTraceAuditNumber,			");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			insQry.append("			operation,						");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdUlId,					");//7
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		 " + Constants.currentdatetime +" )	");//createdDate
		
			params.add(data.get(0)); //groupId
			paramTypes.add(0);
			params.add(data.get(1)); //userId
			paramTypes.add(0);
			params.add(data.get(2)); //systemTraceAuditNumber
			paramTypes.add(0);
			params.add(data.get(3)); //apiRequest
			paramTypes.add(0);
			params.add(data.get(4)); //status
			paramTypes.add(0);
			params.add(data.get(5)); //operation
			paramTypes.add(0);
			params.add(data.get(6)); //createdBy
			paramTypes.add(0);
			params.add(data.get(7)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)data.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)data.get(0), new String [] { "ID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)data.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)data.get(0), new String [] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)data.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertE2FAData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)data.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertE2FAData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)data.get(0));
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
	
	public int updateAxiomData(ArrayList data)
	{      
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	AxiomReqResDtls SET			");
			updQry.append("			apiResponse			= ? ,		");//3							
			updQry.append("			status				= ? ,		");//4
			updQry.append("			updatedBy			= ? ,		");//5
			updQry.append("			updatedDate			=" + Constants.currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ?, 		");//6
			updQry.append("			apiRequest			= ?,		");//7		
			updQry.append("			responsecode		= ?,		");//8	
			updQry.append("			message				= ?			");//9	
			updQry.append(" WHERE	groupId				= ? 		");//0
			updQry.append(" 	AND	userId				= ? 	    ");//1
			updQry.append(" 	AND	id					= ? 	    ");//2

			params		= new ArrayList<>();
			paramTypes	= new ArrayList<>();

			params.add(data.get(3));//apiResponse
			paramTypes.add(0);
			params.add(data.get(4));//status
			paramTypes.add(0);
			params.add(data.get(5));//updatedBy
			paramTypes.add(0);
			params.add(data.get(6));//updatedUlId
			paramTypes.add(0);
			params.add(data.get(7));//apiRequest
			paramTypes.add(0);
			params.add(data.get(8));//responsecode
			paramTypes.add(0);
			params.add(data.get(9));//message
			paramTypes.add(0);
			
			params.add(data.get(0));//groupId
			paramTypes.add(0);
			params.add(data.get(1));//userId
			paramTypes.add(0);
			params.add(data.get(2));//table id
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)data.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateE2FAData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)data.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateE2FAData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)data.get(0));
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

	public int insertCrnAccDetails(ArrayList data) 
	{
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer insQry				= new StringBuffer();
		// StringBuffer updQry			= new StringBuffer();
		int insertResult				= -1;		
	
		try
		{		
			insQry.append(" INSERT INTO crnAccApiDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			requestType,					");//1
			insQry.append("			apiRequest,						");//2
			insQry.append("			createdBy,						");//3
			insQry.append("			createdUlId,					");//4
			
			if("KOTAK_ACC_ENQUIRY".equals((String)data.get(2) == null ? "" : (String)data.get(2)))
				insQry.append("			acctNumber,					");//5
			else
				insQry.append("			CRN,						");//5
			
			if(!"".equals((String)data.get(5) == null ? "" : (String)data.get(5)))
				insQry.append("			userId,						");//6	
			
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			
			if(!"".equals((String)data.get(5) == null ? "" : (String)data.get(5)))
				insQry.append("		      ?,			    		");//6
			
			insQry.append("		 " + Constants.currentdatetime +" )	");//createdDate
		
			params.add((String)data.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)data.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)data.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)data.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)data.get(4)); //createdUlId
			paramTypes.add(0);
			params.add((String)data.get(1)); //CRN
			paramTypes.add(0);
			
			if(!"".equals((String)data.get(5) == null ? "" : (String)data.get(5)))
			{
				params.add((String)data.get(5)); //userId
				paramTypes.add(0);
			}
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)data.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)data.get(0), new String [] { "crnaccid" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)data.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)data.get(0), new String [] { "crnaccid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)data.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCrnAccDetails inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)data.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCrnAccDetails outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)data.get(0));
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

	public int updateCrnAccDetails(ArrayList data) 
	{
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE crnAccApiDtls SET				");
			updQry.append("			apiResponse			= ?,		");//3							
			updQry.append("			apiStatus			= ?,		");//4
			updQry.append("			updatedBy			= ?,		");//5
			updQry.append("			updatedDate			=" + Constants.currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//6
			
			if("CRN_DETAILS".equalsIgnoreCase((String)data.get(2) == null ? "" : (String)data.get(2)))
			{
				updQry.append("		,APAC				= ? 		");
				updQry.append("		,CUSTOMER_NAME		= ? 		");
				updQry.append("		,SCHEME_CODE		= ? 		");
				updQry.append("		,SCHEME_TYPE		= ? 		");
				updQry.append("		,MOBILE_NO			= ? 		");
				updQry.append("		,acctNumber			= ? 		");
				updQry.append("		,accountStatus		= ? 		");
			}
			
			if("KOTAK_ACC_ENQUIRY".equalsIgnoreCase((String)data.get(2) == null ? "" : (String)data.get(2)))
			{
				updQry.append("		,message			= ? 		");
				updQry.append("		,accountStatus		= ? 		");
			}
			
			updQry.append(" WHERE	groupId				= ? 		");//0
			updQry.append(" AND		crnAccId			= ? 	    ");//2

			params		= new ArrayList<>();
			paramTypes	= new ArrayList<>();
			
			params.add((String)data.get(7));//apiResponse
			paramTypes.add(0);
			params.add((String)data.get(8));//status
			paramTypes.add(0);
			params.add((String)data.get(1));//updatedBy
			paramTypes.add(0);
			params.add((String)data.get(4));//updatedUlId
			paramTypes.add(0);
						
			if("CRN_DETAILS".equalsIgnoreCase((String)data.get(2) == null ? "" : (String)data.get(2)))
			{
				params.add((String)data.get(12));	//APAC
				paramTypes.add(0);
				params.add((String)data.get(9));	//CUSTOMER_NAME
				paramTypes.add(0);
				params.add((String)data.get(11));	//SCHEME_CODE
				paramTypes.add(0);
				params.add((String)data.get(10));	//SCHEME_TYPE
				paramTypes.add(0);
				params.add((String)data.get(13));	//PREF_MOBILE_NO
				paramTypes.add(0);
				params.add((String)data.get(14));	//acctNumber
				paramTypes.add(0);
				params.add((String)data.get(15));	//accountStatus
				paramTypes.add(0);
			}
			
			if("KOTAK_ACC_ENQUIRY".equalsIgnoreCase((String)data.get(2) == null ? "" : (String)data.get(2)))
			{
				params.add((String)data.get(9));	//message
				paramTypes.add(0);
				params.add((String)data.get(14));	//accountStatus
				paramTypes.add(0);
			}
					
			params.add((String)data.get(0));//groupId
			paramTypes.add(0);
			params.add((String)data.get(6));//crnAccId
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)data.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateCrnAccDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)data.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCrnAccDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)data.get(0));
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
	
	public int insertSMSTCPIntegration(ArrayList smsData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)smsData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO SMSTcpReqResDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			smsTo,							");//1
			insQry.append("			apiRequest,						");//2
			insQry.append("			status,							");//3
			insQry.append("			sendFlag,						");//4
			insQry.append("			createdBy,						");//5
			insQry.append("			createdUlId,					");//6
			
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,			    			");//6
			
			
			insQry.append("		 " + currentdatetime +" )	");
		
			params.add((String)smsData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)smsData.get(1)); //smsTo
			paramTypes.add(0);
			params.add((String)smsData.get(2)); //apiRequest
			paramTypes.add(0);
			params.add((String)smsData.get(3)); //status
			paramTypes.add(0);
			params.add((String)smsData.get(4)); //sendFlag
			paramTypes.add(0);
			params.add((String)smsData.get(5)); //createdBy
			paramTypes.add(0);
			params.add((String)smsData.get(6)); //credtedUlid
			paramTypes.add(0);		
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)smsData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)smsData.get(0), new String [] { "SMSTCPID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)smsData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)smsData.get(0), new String [] { "smsTcpId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)smsData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertSMSTCPIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)smsData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertSMSTCPIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)smsData.get(0));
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
	
	public int updateSMSTCPIntegration(ArrayList smsData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)smsData.get(0));
		
		try
		{
				updQry.append(" UPDATE	SMSTcpReqResDtls  SET			");
				updQry.append("			apiResponse			= ? ,		");//2				
				updQry.append("			sendFlag			= ? ,		");//3
				updQry.append("			status				= ? ,		");//4
				updQry.append("			updatedBy			= ? ,		");//5
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");//6
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	smsTcpId			= ? 	    ");//1

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)smsData.get(2));
				paramTypes.add(0);
				params.add((String)smsData.get(3));
				paramTypes.add(0);
				params.add((String)smsData.get(4));
				paramTypes.add(0);
				params.add((String)smsData.get(5));
				paramTypes.add(0);
				params.add((String)smsData.get(6));
				paramTypes.add(0);
				params.add((String)smsData.get(0));
				paramTypes.add(0);
				params.add((String)smsData.get(1));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)smsData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateSMSTCPIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)smsData.get(0));
					updateResult = -1;
				}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSMSTCPIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)smsData.get(0));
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

	public ArrayList checkShuftiProData(String groupId, String reference)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();

		StringBuffer selectRecordQry = new StringBuffer();
		
		if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			 selectRecordQry = new StringBuffer("SELECT event FROM TxnShuftiProReqResDtls WHERE groupId = ? AND reference = ? AND event IN ('verification.accepted') AND callBackUpdatedDate > (CURRENT_TIMESTAMP - INTERVAL '5 minutes')");
		}else {
			 selectRecordQry = new StringBuffer("SELECT event FROM TxnShuftiProReqResDtls WHERE groupId = ? AND  reference = ? AND event IN ('verification.accepted') AND callBackUpdatedDate > DateADD(mi, -5, CURRENT_TIMESTAMP) ");

		}

		params.add(groupId);
		paramTypes.add(0);
		params.add(reference);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkShuftiProDataExists", "Integrations.java", "Integrations", t, Logger.CRITICAL);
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
	
	public String getTimzoneDate(String groupId, String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String Date_tz					= "";
		
		query.append(" SELECT FORMAT((select GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? ),'yyyy-MM-dd')+'T00:00:00.000' ");
		
		//time zone wise date update
		ArrayList countryInfo = new ArrayList();
		Country countryCntrl = new Country();
		String timeZone_tz = "India Standard Time";
		
		try
		{
			countryInfo = countryCntrl.getCountryDetails(countryCode,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "RecoProcessing.java", "RecoProcessing", t, Logger.CRITICAL, (String)groupId);
		}
		
		if(countryInfo != null && countryInfo.size() > 0)
		{
			String [] temp	= (String [])countryInfo.get(0);			 
			timeZone_tz		= (temp[9] == null) ? "India Standard Time" : temp[9];
			String timeZone_tz_temp = timeZone_tz;
			
			CurrentThreadRequest.set(attributes -> { 
				attributes.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz_temp);
			});
		}
		
		if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
			timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
		
		params.add(timeZone_tz);
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryWiseMandte","Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		if(null != result && result.size() >0)
		{
			String temp[] = (String [])result.get(0);
			Date_tz	= temp[0];
		}
		
		return Date_tz;
	}
	
	public int getExperianUserCount(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		int count 	= 0;
		
		query.append(" SELECT				 	 	");
		query.append("		count(expId)			");
		query.append("	FROM				  		");	
		query.append("		ExperianReqResDtls		");
		query.append("	WHERE				  		");
		query.append("		groupId = ?		  		");
		query.append("	AND	userId = ?		  		");
		query.append("	AND	requestType in ('USER_INITIATE')		  		");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
			
			if(result != null && result.size()>0)
			{
				String[] userData = (String[]) result.get(0);
				count =  Integer.parseInt(userData[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getExperianUserCount", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		return count;
	}
	
	public ArrayList getCDCIIntData(String groupId, String rgtn , String reqType)
	{
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

	
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" SELECT LocalTxnDtTime FROM CDCIIntTransactionReqResDtls ");
		} else {
		    query.append(" SELECT TOP 1 LocalTxnDtTime FROM CDCIIntTransactionReqResDtls ");
		}

		query.append(" WHERE rgtn = ? AND groupid = ? AND reqType = ? ");
		query.append(" ORDER BY createdDate DESC ");

		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" FETCH FIRST 1 ROWS ONLY ");
		} else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" LIMIT 1 ");
		}
		
		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(reqType);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCDCIIntData", "Integerations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
 
		return result;
	}
	
	public ArrayList checkShuftiKYCUpdate(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		
		String callBackHr =  (EnvProperties.getPropertyValue("SHUFTI_CALLBACK_HOUR") == null || "".equals(EnvProperties.getPropertyValue("SHUFTI_CALLBACK_HOUR"))) ? "24" : EnvProperties.getPropertyValue("SHUFTI_CALLBACK_HOUR");

		StringBuffer selectRecordQry = new StringBuffer("SELECT ShuftiProStatus FROM SenderKYCDetails WHERE userid = ? AND datediff(hour,shuftiProUpdatedDate,GETDATE()) < "+callBackHr+" AND ShuftiProStatus ='SUCCESS' ");

		params.add(userId);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkShuftiKYCUpdate", "Integrations.java", "Integrations", t, Logger.CRITICAL);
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
	
	public ArrayList checkShufticallBackDate(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();

		String callBackHr =  (EnvProperties.getPropertyValue("SHUFTI_CALLBACK_HOUR") == null || "".equals(EnvProperties.getPropertyValue("SHUFTI_CALLBACK_HOUR"))) ? "24" : EnvProperties.getPropertyValue("SHUFTI_CALLBACK_HOUR");

		StringBuffer selectRecordQry = new StringBuffer("SELECT ShuftiProStatus FROM SenderKYCDetails WHERE userid = ? AND datediff(hour,shuftiProUpdatedDate,GETDATE()) > "+callBackHr+" AND ShuftiProStatus ='SUCCESS'  ");

		params.add(userId);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkShufticallBackDate", "Integrations.java", "Integrations", t, Logger.CRITICAL);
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
	
	public int insertIcoreCIFIntegration(ArrayList iCoreData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)iCoreData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO ICoreReqRespDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			custId,							");//2
			insQry.append("			reqType,						");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			status,							");//5
			insQry.append("			isActive,						");//6
			insQry.append("			createdBy,						");
			insQry.append("			createdUlId,					");//7
			
			if(!"".equals((String)iCoreData.get(8)))
				insQry.append("			kycFlag,						");//8
			
			if(!"".equals((String)iCoreData.get(9)))
				insQry.append("			kycDate,						");//9
			
			if(!"".equals((String)iCoreData.get(10)))
				insQry.append("			firstName,						");//10
			
			if(!"".equals((String)iCoreData.get(11)))
				insQry.append("			lastName,						");//12
			
			if(!"".equals((String)iCoreData.get(12)))
				insQry.append("			dob,							");//13
			
			if(!"".equals((String)iCoreData.get(13)))
				insQry.append("			mobile,							");//14
			if(!"".equals((String)iCoreData.get(14)))
				insQry.append("			isCiffReq,						");//15
			
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,			    			");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,			    			");//6
			insQry.append("		      ?,			    			");//
			insQry.append("		      ?,							");//7
			
			if(!"".equals((String)iCoreData.get(8)))
				insQry.append("		      ?,							");//8
			if(!"".equals((String)iCoreData.get(9)))
				insQry.append("		      ?,							");//9
			if(!"".equals((String)iCoreData.get(10)))
				insQry.append("		      ?,							");//8
			if(!"".equals((String)iCoreData.get(11)))
				insQry.append("		      ?,							");//9
			if(!"".equals((String)iCoreData.get(12)))
				insQry.append("		      ?,							");//8
			if(!"".equals((String)iCoreData.get(13)))
				insQry.append("		      ?,							");//9
			if(!"".equals((String)iCoreData.get(14)))
				insQry.append("		      ?,							");//9
			
			insQry.append("		 " + currentdatetime +" )	");
		
			params.add((String)iCoreData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)iCoreData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)iCoreData.get(2)); //custId
			paramTypes.add(0);
			params.add((String)iCoreData.get(3)); //reqType
			paramTypes.add(0);
			params.add((String)iCoreData.get(4)); //apiRequest
			paramTypes.add(0);
			params.add((String)iCoreData.get(5)); //status
			paramTypes.add(0);
			params.add((String)iCoreData.get(6)); //isActive
			paramTypes.add(0);
			params.add((String)iCoreData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)iCoreData.get(7)); //credtedUlid
			paramTypes.add(0);

			if(!"".equals((String)iCoreData.get(8)))
			{
				params.add((String)iCoreData.get(8)); 
				paramTypes.add(0);
			}
			if(!"".equals((String)iCoreData.get(9)))
			{
				params.add((String)iCoreData.get(9));
				paramTypes.add(0);
			}
			if(!"".equals((String)iCoreData.get(10)))
			{
				params.add((String)iCoreData.get(10)); 
				paramTypes.add(0);
			}
			if(!"".equals((String)iCoreData.get(11)))
			{
				params.add((String)iCoreData.get(11));
				paramTypes.add(0);
			}
			if(!"".equals((String)iCoreData.get(12)))
			{
				params.add((String)iCoreData.get(12)); 
				paramTypes.add(0);
			}
			if(!"".equals((String)iCoreData.get(13)))
			{
				params.add((String)iCoreData.get(13));
				paramTypes.add(0);
			}
			if(!"".equals((String)iCoreData.get(14)))
			{
				params.add((String)iCoreData.get(14));
				paramTypes.add(0);
			}
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)iCoreData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)iCoreData.get(0), new String [] { "ICOREID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)iCoreData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)iCoreData.get(0), new String [] { "ICOREID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)iCoreData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertIcoreCIFIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)iCoreData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertIcoreCIFIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)iCoreData.get(0));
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
	
	public ArrayList getCiffRequestFlag(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String isCiffReq				= "";
		
		query.append(" SELECT					");
		query.append("		isCiffReq			");
		query.append(" FROM						");
		query.append("		ICoreReqRespDtls	");
		query.append(" WHERE 					");
		query.append("	   groupId = ?	    	");
		query.append(" AND userId = ?		    ");
		query.append(" AND isCiffReq = 'Y'	    ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCiffRequestFlag","Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		
		return result;
	}

	public int insertAUBankApiDetails(ArrayList<String> insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO txnAUBankApiDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			createdBy,						");//4
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//5	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//createdBy	 4
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 5
			
			String userId1 = insData.get(1) == null ? "" : (String)insData.get(1);
			
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add(userId1); //(String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)insData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(4)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "TXNID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "TXNID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertAUBankApiDetails inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertAUBankApiDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int updateAUBankApiDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
				updQry.append(" UPDATE txnAUBankApiDtls  SET		");
				updQry.append("			apiResponse		= ? ,		");//1							
				updQry.append("			apiStatus		= ? ,		");//2
				updQry.append("			accessToken		= ? ,		");//3
				updQry.append("			expires_in		= ? ,		");//4
				updQry.append("			updatedBy		= ? ,		");//5
				updQry.append("			updatedDate		= " + currentdatetime + ",");
				updQry.append("			updatedUlId		= ?, 		");//6
				updQry.append("			txnRefNo		= ?, 		");//7
				updQry.append("			rgtn			= ?, 		");//8
				updQry.append("			customerId		= ? 		");//9
				updQry.append(" WHERE	txnId			= ? 		");//10

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)insData.get(6));
				paramTypes.add(0);
				params.add((String)insData.get(7));
				paramTypes.add(0);
				params.add((String)insData.get(8));
				paramTypes.add(0);
				params.add((String)insData.get(9));
				paramTypes.add(0);
				params.add((String)insData.get(1));
				paramTypes.add(0);
				params.add((String)insData.get(4));
				paramTypes.add(0);
				params.add((String)insData.get(10)); //txnRefNo
				paramTypes.add(0);
				params.add((String)insData.get(11)); //rgtn
				paramTypes.add(0);
				params.add((String)insData.get(12)); //customerId
				paramTypes.add(0);
				params.add((String)insData.get(5));	//txnId
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateAUBankApiDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)insData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateAUBankApiDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	public int insertWizzApiDetails(ArrayList<String> exRateData) {
	    ArrayList<Object> params = new ArrayList<>();
	    ArrayList<Integer> paramTypes = new ArrayList<>();
	    StringBuffer insQry = new StringBuffer();
	    int insertResult = -1;		
	    Logger.log("inside insertWizzApiDetails before currentdatetime fetch  ",  "Integrations.java",  "insertWizzApiDetails", null,  Logger.CRITICAL,   (exRateData == null ? "exRateData=null" : exRateData.toString()));
	    
	    String currentdatetime = null;
	    try {
	        if (exRateData == null || exRateData.isEmpty() || exRateData.get(0) == null) {
	            Logger.log("groupId is null or missing; cannot fetch currentdatetime", "Integrations.java", "insertWizzApiDetails", null, Logger.CRITICAL, "NULL_GROUPID");
	        } else {
	        	 currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
	        }
	    } catch (Throwable tt) {
	        Logger.log("Exception while fetching currentdatetime", "Integrations.java", "insertWizzApiDetails",  tt, Logger.CRITICAL,
	            (exRateData == null ? "null" : exRateData.get(0))
	        );
	    }
	    try {		
	    	Logger.log(" INSERT INTO wizzFinancialAPIReqRes started",  "Integrations.java",  "insertWizzApiDetails", null,  Logger.CRITICAL,  exRateData.get(0));
	    	
	        insQry.append(" INSERT INTO wizzFinancialAPIReqRes (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			createdBy,						");//4
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//5	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//createdBy	 4
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 5
			
            String userId1 = exRateData.get(1) == null ? "" : (String)exRateData.get(1);
			
			params.add((String)exRateData.get(0));  //groupId
			paramTypes.add(0);
			params.add(userId1);                    //(String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)exRateData.get(2));  //requestType
			paramTypes.add(0);
			params.add((String)exRateData.get(3));  //apiRequest
			paramTypes.add(0);
			params.add((String)exRateData.get(1));  //userId
			paramTypes.add(0);
			params.add((String)exRateData.get(4));  //createdUlId
			paramTypes.add(0);

	        Logger.log("params filling done ",  "Integrations.java", "insertWizzApiDetails", null,  Logger.CRITICAL,  params.toString());

	        if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType(exRateData.get(0)))) {
	            insertResult = repository.retrieveIdentityOracle(
	                insQry, params, paramTypes, exRateData.get(0), new String[] { "WIZZID" }
	            );
	        } 
	        else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
	        {
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "wizzId" });
	        }else {
	        	 Logger.log("before insert in db",  "Integrations.java", "insertWizzApiDetails", null,  Logger.CRITICAL,  insQry.toString());
	            insertResult = repository.retrieveIdentity(insQry, params, paramTypes, exRateData.get(0));
	            Logger.log("before insert in db:"+insertResult,  "Integrations.java", "insertWizzApiDetails", null,  Logger.CRITICAL,  insQry.toString());
	        }

	    } catch (Throwable t) {
	        insertResult = -1;
	        Logger.log("Error in insertWizzApiDetails2", "Integrations.java", "insertWizzApiDetails", t, Logger.CRITICAL, exRateData.get(0));
	    } finally {
	        insQry = null;
	        params = null;
	        paramTypes = null;
	    }
	    return insertResult;
	}
	
	public int updateWizzApiDetails(ArrayList<String> exRateData) {
	    ArrayList<Object> params = new ArrayList<>();
	    ArrayList<Integer> paramTypes = new ArrayList<>();
	    StringBuffer updQry = new StringBuffer();
	    int updateResult = -1;
	    String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime(exRateData.get(0));

	    try {
	    	Logger.log("updateWizzApiDetails() started",   "Integrations.java",  "updateWizzApiDetails",  null, Logger.CRITICAL, exRateData.get(0));
	    	
	        updQry.append("UPDATE wizzFinancialAPIReqRes SET ");
	        updQry.append("apiResponse = ?, ");
	        updQry.append("status = ?, ");
	        updQry.append("updatedDate = ").append(currentdatetime).append(" ");
	        updQry.append("WHERE wizzId = ? AND groupId = ?");

	        params.add(exRateData.get(2)); // apiResponse
	        paramTypes.add(0);
	        params.add(exRateData.get(3)); // status
	        paramTypes.add(0);
	        params.add(exRateData.get(1)); // wizzId
	        paramTypes.add(0);
	        params.add(exRateData.get(0)); // groupId
	        paramTypes.add(0);

	        Logger.log("Update query prepared: " + updQry.toString(),  "Integrations.java",  "updateWizzApiDetails",  null, Logger.CRITICAL, exRateData.get(0));
	        Logger.log("Params: " + params.toString(),  "Integrations.java",  "updateWizzApiDetails",  null, Logger.CRITICAL, exRateData.get(0));
	        
	        updateResult = repository.executeQuery(updQry, params, paramTypes, exRateData.get(0));
	        
	        Logger.log("Update executed successfully. Rows affected: " + updateResult,   "Integrations.java",  "updateWizzApiDetails",  null, Logger.CRITICAL, exRateData.get(0));

	    } catch (Throwable t) {
	        Logger.log("Error in updateWizzApiDetails", "Integrations.java",  "updateWizzApiDetails",    t, Logger.CRITICAL, exRateData.get(0));
	        updateResult = -1;
	    } finally {
	        updQry = null;
	        params = null;
	        paramTypes = null;
	    }
	    Logger.log("updateWizzApiDetails() ended with result: " + updateResult,  "Integrations.java",  "updateWizzApiDetails",  null, Logger.CRITICAL, exRateData.get(0));
	    return updateResult;
	}
	
	public int insertHelloPaisaApiDetails(ArrayList<String> exRateData) {
	    ArrayList<Object> params = new ArrayList<>();
	    ArrayList<Integer> paramTypes = new ArrayList<>();
	    StringBuffer insQry = new StringBuffer();
	    int insertResult = -1;		
	    Logger.log("inside insertHelloPaisaApiDetails before currentdatetime fetch  ",  "Integrations.java",  "insertHelloPaisaApiDetails", null,  Logger.CRITICAL,   (exRateData == null ? "exRateData=null" : exRateData.toString()));
	    
	    String currentdatetime = null;
	    try {
	        if (exRateData == null || exRateData.isEmpty() || exRateData.get(0) == null) {
	            Logger.log("groupId is null or missing; cannot fetch currentdatetime", "Integrations.java", "insertHelloPaisaApiDetails", null, Logger.CRITICAL, "NULL_GROUPID");
	        } else {
	        	 currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
	        }
	    } catch (Throwable tt) {
	        Logger.log("Exception while fetching currentdatetime", "Integrations.java", "insertHelloPaisaApiDetails",  tt, Logger.CRITICAL,
	            (exRateData == null ? "null" : exRateData.get(0))
	        );
	    }
	    try {		
	    	Logger.log(" INSERT INTO helloPaisaAPIReqRes started",  "Integrations.java",  "insertHelloPaisaApiDetails", null,  Logger.CRITICAL,  exRateData.get(0));
	    	
	    	insQry.append("INSERT INTO helloPaisaAPIReqRes ( ");
	    	insQry.append("    groupId, ");
	    	insQry.append("    userId, ");
	    	insQry.append("    requestType, ");
	    	insQry.append("    apiURL, ");
	    	insQry.append("    apiRequest, ");
	    	insQry.append("    createdBy, ");
	    	insQry.append("    createdDate, ");
	    	insQry.append("    createdUlId ");
	    	insQry.append(") VALUES ( ");
	    	insQry.append("    ?, ?, ?, ?, ?, ?, " + currentdatetime + ", ? ");
	    	insQry.append(")");
			
            String userId1 = exRateData.get(1) == null ? "" : (String)exRateData.get(1);
			
            params.add(exRateData.get(0));  // groupId
            paramTypes.add(0);
            params.add(exRateData.get(1));  // userId
            paramTypes.add(0);
            params.add(exRateData.get(2));  // requestType
            paramTypes.add(0);
            params.add(exRateData.get(3));  // apiURL
            paramTypes.add(0);
            params.add(exRateData.get(4));  // apiRequest
            paramTypes.add(0);
            params.add(exRateData.get(1));  // createdBy  (userId)
            paramTypes.add(0);
            // createdDate is inserted directly in query
            params.add(exRateData.get(5));  // createdUlId
            paramTypes.add(0);

	        Logger.log("params filling done ",  "Integrations.java", "insertHelloPaisaApiDetails", null,  Logger.CRITICAL,  params.toString());

	        if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType(exRateData.get(0)))) {
	            insertResult = repository.retrieveIdentityOracle(
	                insQry, params, paramTypes, exRateData.get(0), new String[] { "EXRATEID" }
	            );
	        } else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0)))) {
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "helloPaisaId" });
	        }
	        else {
	        	 Logger.log("before insert in db",  "Integrations.java", "insertHelloPaisaApiDetails", null,  Logger.CRITICAL,  insQry.toString());
	            insertResult = repository.retrieveIdentity(insQry, params, paramTypes, exRateData.get(0));
	            Logger.log("before insert in db:"+insertResult,  "Integrations.java", "insertHelloPaisaApiDetails", null,  Logger.CRITICAL,  insQry.toString());
	        }

	    } catch (Throwable t) {
	        insertResult = -1;
	        Logger.log("Error in insertWizzApiDetails2", "Integrations.java", "insertHelloPaisaApiDetails", t, Logger.CRITICAL, exRateData.get(0));
	    } finally {
	        insQry = null;
	        params = null;
	        paramTypes = null;
	    }
	    return insertResult;
	}
	
	public int updateHelloPaisaApiDetails(ArrayList<String> exRateData) {
	    ArrayList<Object> params = new ArrayList<>();
	    ArrayList<Integer> paramTypes = new ArrayList<>();
	    StringBuffer updQry = new StringBuffer();
	    int updateResult = -1;
	    String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime(exRateData.get(0));

	    try {
	    	Logger.log("updateHelloPaisaApiDetails() started",   "Integrations.java",  "updateHelloPaisaApiDetails",  null, Logger.CRITICAL, exRateData.get(0));
	    	
	        updQry.append("UPDATE helloPaisaAPIReqRes SET ");
	        updQry.append("apiResponse = ?, ");
	        updQry.append("status = ?, ");
	        updQry.append("updatedDate = ").append(currentdatetime).append(" ");
	        updQry.append("WHERE helloPaisaId = ? AND groupId = ?");

	        params.add(exRateData.get(2)); // apiResponse
	        paramTypes.add(0);
	        params.add(exRateData.get(3)); // status
	        paramTypes.add(0);
	        params.add(exRateData.get(1)); // wizzId
	        paramTypes.add(0);
	        params.add(exRateData.get(0)); // groupId
	        paramTypes.add(0);

	        Logger.log("Update query prepared: " + updQry.toString(),  "Integrations.java",  "updateHelloPaisaApiDetails",  null, Logger.CRITICAL, exRateData.get(0));
	        Logger.log("Params: " + params.toString(),  "Integrations.java",  "updateHelloPaisaApiDetails",  null, Logger.CRITICAL, exRateData.get(0));
	        
	        updateResult = repository.executeQuery(updQry, params, paramTypes, exRateData.get(0));
	        
	        Logger.log("Update executed successfully. Rows affected: " + updateResult,   "Integrations.java",  "updateHelloPaisaApiDetails",  null, Logger.CRITICAL, exRateData.get(0));

	    } catch (Throwable t) {
	        Logger.log("Error in updateHelloPaisaApiDetails", "Integrations.java",  "updateHelloPaisaApiDetails",    t, Logger.CRITICAL, exRateData.get(0));
	        updateResult = -1;
	    } finally {
	        updQry = null;
	        params = null;
	        paramTypes = null;
	    }
	    Logger.log("updateHelloPaisaApiDetails() ended with result: " + updateResult,  "Integrations.java",  "updateHelloPaisaApiDetails",  null, Logger.CRITICAL, exRateData.get(0));
	    return updateResult;
	}
	
	public int insertAccessTokenInDB(ArrayList<String> data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);
		String currentdatetime = null;
	    try {
	        if (data == null || data.isEmpty() || data.get(0) == null) {
	            Logger.log("groupId is null or missing; cannot fetch currentdatetime", "Integrations.java", "insertAccessTokenInDB", null, Logger.CRITICAL, "NULL_GROUPID");
	        } else {
	        	 currentdatetime = SQLRepository.getCurrentDatetime((String)data.get(0));
	        }
	    } catch (Throwable tt) {
	        Logger.log("Exception while fetching currentdatetime",  "Integrations.java", "insertAccessTokenInDB",  tt,  Logger.CRITICAL,
	            (data == null ? "null" : data.get(0))
	        );
	    }
		Logger.log("inside insertAccessTokenInDB:", "Integrations.java", "insertAccessTokenInDB", null, Logger.CRITICAL, groupId);
		try {
			insQry.append(" INSERT INTO APIAccessTokens (			");
			insQry.append("			groupId,						");// 0
			insQry.append("			apiName,						");// 1
			insQry.append("			accessToken,					");// 2
			insQry.append("			accessTokenValidTill,			");// 3
			insQry.append("			createdBy,						");// 4
			insQry.append("			createdUlId,					");// 5
			insQry.append("			createdDate  )	VALUES	(		");
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,			    			");// 1
			insQry.append("		      ?,			    			");// 2
			if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
				insQry.append("	(localtimestamp  + interval '").append(data.get(3)).append("' second) ,	");// 3 -- adding seconds to timestamp = accessTokenValidTill
			}
			else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			    insQry.append(" (CURRENT_TIMESTAMP + INTERVAL '").append(data.get(3)).append(" second') , "); //3  // accessTokenValidTill
			}else {
				insQry.append("	DATEADD(second, ").append((String) data.get(3)).append(", GETDATE()) ,	");// 3 -- adding seconds to timestamp = accessTokenValidTill
			}
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		 " + currentdatetime + " )	        ");// createdDate

			params.add(data.get(0)); // groupId
			paramTypes.add(0);
			params.add(data.get(1)); // apiName
			paramTypes.add(0);
			params.add(data.get(2)); // accessToken
			paramTypes.add(0);
			params.add(data.get(4)); // createdBy
			paramTypes.add(0);
			params.add(data.get(5)); // createdUlId
			paramTypes.add(0);

			try {
				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "ID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, groupId, new String [] { "ID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
				Logger.log("after save token in db:"+insertResult,  "Integrations.java", "insertAccessTokenInDB", null, Logger.CRITICAL, groupId);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertAccessTokenInDB", "Integrations.java",  "insertAccessTokenInDB",    t, Logger.CRITICAL, groupId);		
				}
		} catch (Throwable t) {
			Logger.log("Error in insertAccessTokenInDB", "Integrations.java",  "insertAccessTokenInDB",    t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}
	
	public String getAccessTokenFromDB(String groupId, String apiName) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		String result = "";
		StringBuffer selectRecordQry = new StringBuffer();

		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			selectRecordQry.append("select accessToken from APIAccessTokens where groupId=? and apiName=? AND localtimestamp < (accessTokenValidTill - interval '200' second)");
		}else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			selectRecordQry.append("select accessToken from APIAccessTokens where groupId=? and apiName=? AND CURRENT_TIMESTAMP < (accessTokenValidTill - INTERVAL '200 second')");
	     } 
		else {
			selectRecordQry.append("select accessToken from APIAccessTokens where groupId=? and apiName=? AND GETDATE() < DATEADD(second, -200, accessTokenValidTill)");
		}

		params.add(groupId);
		paramTypes.add(0);
		params.add(apiName);
		paramTypes.add(0);

		try {
			ArrayList<String[]> recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			Logger.log("after fetch token:"+recordData, "Integrations.java", "insertAccessTokenInDB", null, Logger.CRITICAL, groupId);
			if (recordData != null && !recordData.isEmpty()) {
				result = ((String[]) recordData.get(0))[0];
				Logger.log("return fetch token:"+result, "Integrations.java", "insertAccessTokenInDB", null, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in getAccessTokenFromDB",  "Integrations.java",  "getAccessTokenFromDB", t, Logger.CRITICAL, groupId);
		}

		return result;
	}

	public int addOBPMDTxnDetails(ArrayList dataList) 
	{
		ArrayList<Object> params 		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes 	= new ArrayList<Integer>();
		StringBuffer insQry 			= new StringBuffer();
		int insertResult 				= -1;
		
		try
		{
			insQry.append(" INSERT INTO txnOBPMStatusDtls(  ");
			insQry.append("		groupId,					"); // 0
			insQry.append("		userId,						"); // 1
			insQry.append("		loginId,					"); // 2
			insQry.append("		txnRefNo,					"); // 3
			insQry.append("		ReferenceNoCHR,				"); // 4
			insQry.append("		BranchCHR,					"); // 5
			insQry.append("		SourceCodeCHR,				"); // 6
			insQry.append("		HostCodeCHR,				"); // 7
			insQry.append("		UserIdCHR,					"); // 8
			insQry.append("		MakerDtTmCHR,				"); // 9
			insQry.append("		AuthIdCHR,					"); // 10
			insQry.append("		SourceReferenceCHR,			"); // 11
			insQry.append("		UserReferenceCHR,			"); // 12
			insQry.append("		NetworkCodeCHR,				"); // 13
			insQry.append("		PaymentTypeCHR,				"); // 14
			insQry.append("		PaymentTxnTypeCHR,			"); // 15
			insQry.append("		TransferTypeCHR,			"); // 16
			insQry.append("		ChannelCHR,					"); // 17
			insQry.append("		CustomerCHR,				"); // 18
			insQry.append("		QueueCodeCHR,				"); // 19
			insQry.append("		StatusCHR,					"); // 20
			insQry.append("		EndToEndIdCI,				"); // 21
			insQry.append("		InstructionDtCI,			"); // 22
			insQry.append("		CrValDtCI,					"); // 23
			insQry.append("		DrValDtCI,					"); // 24
			insQry.append("		ActvnDtCI,					"); // 25
			insQry.append("		OrigValDateCI,				"); // 26
			insQry.append("		ServiceLevelCdCI,			"); // 27
			insQry.append("		BankOperCdCI,				"); // 28
			insQry.append("		isGPICI,					"); // 29
			insQry.append("		Nm1CI,						"); // 30
			insQry.append("		AdrLine1CI,					"); // 31
			insQry.append("		NmDBTRAccCI,				"); // 32
			insQry.append("		OtherIdCI,					"); // 33
			insQry.append("		CcyCI,						"); // 34
			insQry.append("		AccountCtryCI,				"); // 35
			insQry.append("		OtherId2CI,					"); // 36
			insQry.append("		Ccy2CI,						"); // 37
			insQry.append("		TrnRefnoACC,				"); // 38
			insQry.append("		EventSrnoACC,				"); // 39
			insQry.append("		AmtTagACC,					"); // 40
			insQry.append("		AcCcyACC,					"); // 41
			insQry.append("		AcAmtACC,					"); // 42
			insQry.append("		FcyAmtACC,					"); // 43
			insQry.append("		AcBranchACC,				"); // 44
			insQry.append("		AcNoACC,					"); // 45
			insQry.append("		DrCrIndicatorACC,			"); // 46
			insQry.append("		LcyAmtACC,					"); // 47
			insQry.append("		TrnCodeACC,					"); // 48
			insQry.append("		IsReversalACC,				"); // 49
			insQry.append("		createdBy,					"); // 50
			insQry.append("		txnStatus,					"); // 51
			insQry.append("		gpiUetr,					"); // 52
			insQry.append("		createdDate)				");
			insQry.append("	VALUES (		            	"); 
			insQry.append(" ?, ?, ?, ?, ? , ?, ?, ?, ?, ? , ?, ?, ?, ?, ? , ?, ?, ?, ?, ? , ?, ?, ?, ?, ? , ?, ?, ?, ?, ? , ?, ?, ?, ?, ? , ?, ?, ?, ?, ? , ?, ?, ?, ?, ? , ?, ?, ?, ?, ? , ?, ?, ?,  GETDATE() ) ");
			
			params.add((String)dataList.get(0));
			paramTypes.add(0);
			params.add((String)dataList.get(1));
			paramTypes.add(0);
			params.add((String)dataList.get(2));
			paramTypes.add(0);
			params.add((String)dataList.get(3));
			paramTypes.add(0);
			params.add((String)dataList.get(4));
			paramTypes.add(0);
			params.add((String)dataList.get(5));
			paramTypes.add(0);
			params.add((String)dataList.get(6));
			paramTypes.add(0);
			params.add((String)dataList.get(7));
			paramTypes.add(0);
			params.add((String)dataList.get(8));
			paramTypes.add(0);
			params.add((String)dataList.get(9));
			paramTypes.add(0);
			params.add((String)dataList.get(10));
			paramTypes.add(0);
			params.add((String)dataList.get(11));
			paramTypes.add(0);
			params.add((String)dataList.get(12));
			paramTypes.add(0);
			params.add((String)dataList.get(13));
			paramTypes.add(0);
			params.add((String)dataList.get(14));
			paramTypes.add(0);
			params.add((String)dataList.get(15));
			paramTypes.add(0);
			params.add((String)dataList.get(16));
			paramTypes.add(0);
			params.add((String)dataList.get(17));
			paramTypes.add(0);
			params.add((String)dataList.get(18));
			paramTypes.add(0);
			params.add((String)dataList.get(19));
			paramTypes.add(0);
			params.add((String)dataList.get(20));
			paramTypes.add(0);
			params.add((String)dataList.get(21));
			paramTypes.add(0);
			params.add((String)dataList.get(22));
			paramTypes.add(0);
			params.add((String)dataList.get(23));
			paramTypes.add(0);
			params.add((String)dataList.get(24));
			paramTypes.add(0);
			params.add((String)dataList.get(25));
			paramTypes.add(0);
			params.add((String)dataList.get(26));
			paramTypes.add(0);
			params.add((String)dataList.get(27));
			paramTypes.add(0);
			params.add((String)dataList.get(28));
			paramTypes.add(0);
			params.add((String)dataList.get(29));
			paramTypes.add(0);
			params.add((String)dataList.get(30));
			paramTypes.add(0);
			params.add((String)dataList.get(31));
			paramTypes.add(0);
			params.add((String)dataList.get(32));
			paramTypes.add(0);
			params.add((String)dataList.get(33));
			paramTypes.add(0);
			params.add((String)dataList.get(34));
			paramTypes.add(0);
			params.add((String)dataList.get(35));
			paramTypes.add(0);
			params.add((String)dataList.get(36));
			paramTypes.add(0);
			params.add((String)dataList.get(37));
			paramTypes.add(0);
			params.add((String)dataList.get(38));
			paramTypes.add(0);
			params.add((String)dataList.get(39));
			paramTypes.add(0);
			params.add((String)dataList.get(40));
			paramTypes.add(0);
			params.add((String)dataList.get(41));
			paramTypes.add(0);
			params.add((String)dataList.get(42));
			paramTypes.add(0);
			params.add((String)dataList.get(43));
			paramTypes.add(0);
			params.add((String)dataList.get(44));
			paramTypes.add(0);
			params.add((String)dataList.get(45));
			paramTypes.add(0);
			params.add((String)dataList.get(46));
			paramTypes.add(0);
			params.add((String)dataList.get(47));
			paramTypes.add(0);
			params.add((String)dataList.get(48));
			paramTypes.add(0);
			params.add((String)dataList.get(49));
			paramTypes.add(0);
			params.add((String)dataList.get(50));
			paramTypes.add(0);
			params.add((String)dataList.get(51));
			paramTypes.add(0);
			params.add((String)dataList.get(52));
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)dataList.get(0));
				
				Logger.log(" addOBPMDTxnDetails insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "Integrations.java", "Integrations", null, Logger.INFO, (String)dataList.get(0));			
			}
			catch(Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in addOBPMDTxnDetails execute query : "+t, "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)dataList.get(0));
			}
		}
		catch(Throwable t)
		{
			insertResult = -1;
			Logger.log("Error in addOBPMDTxnDetails Outer catch execute query : "+t, "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)dataList.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;
		}

		return insertResult;
	}
	
	public int deleteAccessTokenData(ArrayList<String> txnData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" DELETE FROM txnAUBankApiDtls	"); 
			updQry.append(" WHERE					");
			updQry.append("		groupId	= ?			");
			updQry.append("	AND	requestType	= ?		");
				
			params.add((String)txnData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)txnData.get(1)); //requestType
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in deleteAccessTokenData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in deleteAccessTokenData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertIcoreCIFAdd(String userId, String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{		
			insQry.append(" INSERT INTO IcoreCIFAdd (				");
			insQry.append("			userId,							");//0
			insQry.append("			createdDate  )	VALUES	(		");//1
			insQry.append("		      ?,			    			");//userId	 0
			insQry.append("		 " + currentdatetime +" )			");//createdDate
			
			params.add(userId); //userId
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertIcoreCIFAdd inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertIcoreCIFAdd", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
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
	
	public ArrayList checkCiffRequestExist(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		String isCiffReq				= "";
		
		int cifIdealTime =  Integer.parseInt((EnvProperties.getPropertyValue("CIF_IDEAL_TIME") == null || "".equals(EnvProperties.getPropertyValue("CIF_IDEAL_TIME"))) ? "0" : EnvProperties.getPropertyValue("CIF_IDEAL_TIME"));
		
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRE".equals(SQLRepository.getDatabaseType(groupId)) ) {
			query.append(" SELECT						");
		} else {
			query.append(" SELECT TOP 1					");
		}
		query.append("		userId,				");
		query.append("		createdDate	,		");
		query.append("		DATEDIFF(SECOND, createdDate, GETDATE()) ");
		query.append(" FROM						");
		query.append("		IcoreCIFAdd			");
		query.append(" WHERE 					");
		query.append("	   userId  = ?	    	");
		query.append(" and DATEDIFF(SECOND, createdDate, GETDATE()) < "+cifIdealTime+" ");
		query.append(" order by createdDate desc");
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("  FETCH FIRST 1 rows only  	");
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("  LIMIT 1 	");
		}

		params.add(userId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCiffRequestExist", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public int insertWTRIntegration(ArrayList wtrData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)wtrData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO WTRReqRespDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			accountId,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			status,							");//4
			insQry.append("			isActive,						");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//7	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//accountId 2
			insQry.append("		      ?,							");//apiRequest	 3
			insQry.append("		      ?,							");//status	 4
			insQry.append("		      ?,							");//isActive	 5
			insQry.append("		      ?,							");//createdBy	6
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 7
		
			
			params.add((String)wtrData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)wtrData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)wtrData.get(2)); //accountId
			paramTypes.add(0);
			params.add((String)wtrData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)wtrData.get(4)); //status
			paramTypes.add(0);
			params.add((String)wtrData.get(5)); //isActive
			paramTypes.add(0);
			params.add((String)wtrData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)wtrData.get(6)); //createdUlId
			paramTypes.add(0);
			
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)wtrData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)wtrData.get(0), new String [] { "WTRID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)wtrData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)wtrData.get(0), new String [] { "WTRID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)wtrData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertWTRIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)wtrData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertWTRIntegration", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)wtrData.get(0));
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
	
	
	public int updateWTRIntegration(ArrayList wtrData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)wtrData.get(0));
		
		try
		{
				updQry.append(" UPDATE	WTRReqRespDtls  SET				");
				updQry.append("			actCode				= ? ,		");//2
				updQry.append("			apiResponse			= ? ,		");//3
				updQry.append("			freezeCode			= ? ,		");//4
				updQry.append("			freezeReasonCode	= ? ,		");//5
				updQry.append("			freezeReasonCode2	= ? ,		");//6
				updQry.append("			freezeReasonCode3	= ? ,		");//7
				updQry.append("			freezeReasonCode4	= ? ,		");//8
				updQry.append("			freezeReasonCode5	= ? ,		");//9
				updQry.append("			status				= ? ,		");//10				
				updQry.append("			updatedBy			= '-7' ,	");
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");//11
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	wtrId				= ? 	    ");//1
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)wtrData.get(2));
				paramTypes.add(0);
				params.add((String)wtrData.get(3));
				paramTypes.add(0);
				params.add((String)wtrData.get(4));
				paramTypes.add(0);
				params.add((String)wtrData.get(5));
				paramTypes.add(0);
				params.add((String)wtrData.get(6));
				paramTypes.add(0);
				params.add((String)wtrData.get(7));
				paramTypes.add(0);
				params.add((String)wtrData.get(8));
				paramTypes.add(0);
				params.add((String)wtrData.get(9));
				paramTypes.add(0);
				params.add((String)wtrData.get(10));
				paramTypes.add(0);
				params.add((String)wtrData.get(11));
				paramTypes.add(0);
				params.add((String)wtrData.get(0));
				paramTypes.add(0);
				params.add((String)wtrData.get(1));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)wtrData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateWTRIntegration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)wtrData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateWTRIntegration outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)wtrData.get(0));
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
	
	public ArrayList getSSOMasterData(ArrayList ssoData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT				");
		query.append("		 ssoResponse	");//0	
		query.append(" FROM					");
		query.append("		SSOMaster		");
		query.append(" WHERE				");
		query.append("		ssoId = ?		");
		
		
		params.add((String)ssoData.get(1)); //Groupid
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)ssoData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSSOMasterData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)ssoData.get(0));
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		
		return result;
	}

	public int insertCrossPayDetails(ArrayList intgData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)intgData.get(0));
		
		try
		{			
			insQry.append(" INSERT INTO txnCrossPayDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			createdBy,						");//5
			insQry.append("			createdUlId,					");//6
			insQry.append("			createdDate  )	VALUES	(		");//7		
			insQry.append("		      ?,?,							");
			insQry.append("		      ?,?,			    			");
			insQry.append("		      ?,?,		    				");
			insQry.append("		 " + currentdatetime +" )			");//createdDate 
						
			params.add((String)intgData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)intgData.get(1));
			paramTypes.add(0);
			params.add((String)intgData.get(2));
			paramTypes.add(0);
			params.add((String)intgData.get(3));
			paramTypes.add(0);
			params.add((String)intgData.get(1));
			paramTypes.add(0);
			params.add((String)intgData.get(4));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)intgData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)intgData.get(0), new String [] { "TXNCPAYID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)intgData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)intgData.get(0), new String [] { "TXNCPAYID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)intgData.get(0));
				
				if(insertResult != 1)
					Logger.log("\n insertCrossPayDetails params : " + params + "\n insertResult : " + insertResult, "Integrations.java", "Integrations", null, Logger.INFO, (String)intgData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCrossPayDetails inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)intgData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCrossPayDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)intgData.get(0));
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

	public int updateCrossPayDetails(ArrayList intgData)
	{
		ArrayList<String> quries = new ArrayList<>();
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)intgData.get(0));
		
		try
		{
			updQry = new StringBuffer();
			
			updQry.append(" UPDATE	txnCrossPayDtls  SET		");
			updQry.append("		apiResponse		= ?,	");
			updQry.append("		apiStatus		= ?,	");	
			updQry.append("		updatedBy		= ?,	");
			updQry.append("		updatedUlId		= ?,	");
			
			if("CREATE_TRANSACTION".equalsIgnoreCase((String)intgData.get(2) == null ? "" : (String)intgData.get(2)) || "TRANSACTION_ENQUIRY".equalsIgnoreCase((String)intgData.get(2) == null ? "" : (String)intgData.get(2)) || "TRANSACTION_AUTHORIZED".equalsIgnoreCase((String)intgData.get(2) == null ? "" : (String)intgData.get(2)))
			{
				updQry.append("		rgtn			= ?,	");
				updQry.append("		apiResMessage	= ?,	");
				updQry.append("		transactionRefNumber= ?,");
				updQry.append("		rate		= ?,		");
				updQry.append("		commission	= ?,		");
			}
			
			updQry.append("		updatedDate = "+ currentdatetime +"	");			
			updQry.append(" WHERE						");
			updQry.append("		groupId		= ?			");
			updQry.append(" AND	txnCPayid	= ?			");
			
			params = new ArrayList<>();
			paramTypes = new ArrayList<>();
			
			params.add((String)intgData.get(5));	//apiResponse
			paramTypes.add(0);
			params.add((String)intgData.get(6));	//apiStatus
			paramTypes.add(0);
			params.add((String)intgData.get(1));	//updatedBy
			paramTypes.add(0);
			params.add((String)intgData.get(4));	//updatedUlId
			paramTypes.add(0);
			
			if("CREATE_TRANSACTION".equalsIgnoreCase((String)intgData.get(2) == null ? "" : (String)intgData.get(2)) || "TRANSACTION_ENQUIRY".equalsIgnoreCase((String)intgData.get(2) == null ? "" : (String)intgData.get(2)) || "TRANSACTION_AUTHORIZED".equalsIgnoreCase((String)intgData.get(2) == null ? "" : (String)intgData.get(2)))
			{
				params.add((String)intgData.get(8));	//rgtn
				paramTypes.add(0);
				params.add((String)intgData.get(9));	//apiResMessage
				paramTypes.add(0);
				params.add((String)intgData.get(10));	//transactionRefNumber
				paramTypes.add(0);
				params.add((String)intgData.get(11));	//rate
				paramTypes.add(0);
				params.add((String)intgData.get(12));	//commission
				paramTypes.add(0);
			}
			
			params.add((String)intgData.get(0));	//groupId
			paramTypes.add(0);
			params.add((String)intgData.get(7));	//txnCPayid
			paramTypes.add(0);

			quries.add(updQry.toString());
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			if("CREATE_TRANSACTION".equalsIgnoreCase((String)intgData.get(2) == null ? "" : (String)intgData.get(2)) && !"".equals((String)intgData.get(10) == null ? "" : (String)intgData.get(10)))
			{
				updQry = new StringBuffer();
				
				updQry.append(" UPDATE	Transactions  SET		");
				updQry.append("		partnerTransactionId = ?	");						
				updQry.append(" WHERE						");
				updQry.append("		sendGroupId	= ?			");
				updQry.append(" AND	rgtn	= ?				");
				
				params = new ArrayList<>();
				paramTypes = new ArrayList<>();

				params.add((String)intgData.get(10));	//crossPayTransactionId
				paramTypes.add(0);
				params.add((String)intgData.get(0));	//grousendGroupIdpId
				paramTypes.add(0);
				params.add((String)intgData.get(8));	//rgtn
				paramTypes.add(0);

				quries.add(updQry.toString());
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}
			
			updateResult = repository.executeBatch(quries, paramsList, paramTypesList, ((String) intgData.get(0)).toUpperCase());
			
			if(updateResult != 1)
				Logger.log("\n updateCrossPayDetails params : " + params + "\n updateResult : " + updateResult, "Integrations.java", "Integrations", null, Logger.INFO, (String)intgData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateCrossPayDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)intgData.get(0));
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
	
	public int insertCARInterationReqResData(ArrayList<String> carData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)carData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO carReqResDtls (				");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiRequest,						");//2
			insQry.append("			apiStatus,						");//
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");//
			insQry.append("			createdUlId  					");//3		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiRequest	 2
			insQry.append("		      ?,			    			");//status	
			insQry.append("		      ?,							");//createdBy	 1
			insQry.append("		 " + currentdatetime +" ,	");// 
			insQry.append("		      ?		)						");//createdUlId 3
			
			params.add((String)carData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)carData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)carData.get(2)); //apiRequest
			paramTypes.add(0);
			params.add("P"); //apiStatus
			paramTypes.add(0);
			params.add((String)carData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)carData.get(3)); //createdUlId
			paramTypes.add(0);
		
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)carData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)carData.get(0), new String [] { "CARSYSID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)carData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)carData.get(0), new String [] { "CARSYSID" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)carData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCARIntegrationReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)carData.get(0));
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
	
	public int updateCARIntegrationReqResData(ArrayList carData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)carData.get(0));
		
		try
		{
			updQry.append(" UPDATE	carReqResDtls  SET				");
			updQry.append("			apiResponse			= ? ,		");//3							
			updQry.append("			apiStatus			= ? ,		");//4		
			updQry.append("			actCode				= ? ,		");//5
			updQry.append("			updatedBy			= '-7' ,	");
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= '-33' 	");
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	userId				= ? 	    ");//1
			updQry.append(" 	AND	carSysId			= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)carData.get(3));//apiResponse
			paramTypes.add(0);
			params.add((String)carData.get(4));//apiStatus
			paramTypes.add(0);	
			params.add((String)carData.get(5));//actCode
			paramTypes.add(0);
			params.add((String)carData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)carData.get(1));//userId
			paramTypes.add(0);
			params.add((String)carData.get(2));//carSysId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)carData.get(0));
			
			Logger.log(" updateCARIntegrationReqResData : updQry: "+updQry +"\nparams: "+params, "Integrations.java", "Integrations", null, Logger.INFO, (String)carData.get(0));

		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCARIntegrationReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)carData.get(0));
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
	
	public int insertNTBAUBankApiDetails(ArrayList<String> insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO txnNTBAUBankApiDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			createdBy,						");//4
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//5	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//createdBy	 4
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 5
			
			String userId1 = insData.get(1) == null ? "" : (String)insData.get(1);
			
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add(userId1); //(String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)insData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(4)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "TXNID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "TXNID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertNTBAUBankApiDetails inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertNTBAUBankApiDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int updateNTBAUBankApiDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();	
				
			updQry.append(" UPDATE txnNTBAUBankApiDtls  SET		");
			updQry.append("			apiResponse		= ? ,		");//1							
			updQry.append("			apiStatus		= ? ,		");//2
			updQry.append("			accessToken		= ? ,		");//3
			updQry.append("			expires_in		= ? ,		");//4
			updQry.append("			updatedBy		= ? ,		");//5
			updQry.append("			updatedDate		= " + currentdatetime + ",");
			updQry.append("			updatedUlId		= ?, 		");//6
			updQry.append("			txnRefNo		= ?, 		");//7
			updQry.append("			rgtn			= ?, 		");//8
			updQry.append("			customerId		= ?, 		");//9
			updQry.append("			txn				= ?, 		");//10
			updQry.append("			code			= ?, 		");//11
			updQry.append("			ret				= ?, 		");//12
			updQry.append("			stan			= ?,		");//13
			updQry.append("			client_ref_number	= ?, 	");//14
			updQry.append("			aadharNumber	= ?, 		");//15
			updQry.append("			panNumber		= ?,		");//16
			updQry.append("			message			= ?,		");//17			
			updQry.append("			uid_token		= ? 		");//18
			
			if("AADHAR_VERIFY_OTP".equalsIgnoreCase((String)insData.get(2) == null ? "" : (String)insData.get(2)))
			{
				updQry.append("			,gender			= ?,		");//19
				updQry.append("			dob				= ?,		");//20
				updQry.append("			name			= ?,		");//21
				updQry.append("			address			= ?			");//22
			}
			
			if("VERIFY_PAN".equalsIgnoreCase((String)insData.get(2) == null ? "" : (String)insData.get(2)))
			{
				updQry.append("			,gender			= ?,		");//19
				updQry.append("			dob				= ?,		");//20
				updQry.append("			name			= ?,		");//21
				updQry.append("			panStatus		= ?,		");//22
				updQry.append("			SeedingStatus	= ?,		");//23
				updQry.append("			nameStatus		= ?			");//24
			}
					
			updQry.append(" WHERE	txnId			= ? 		");//10

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)insData.get(6));
			paramTypes.add(0);
			params.add((String)insData.get(7));
			paramTypes.add(0);
			params.add((String)insData.get(8));
			paramTypes.add(0);
			params.add((String)insData.get(9));
			paramTypes.add(0);
			params.add((String)insData.get(1));
			paramTypes.add(0);
			params.add((String)insData.get(4));
			paramTypes.add(0);
			params.add((String)insData.get(10)); //txnRefNo
			paramTypes.add(0);
			params.add((String)insData.get(11)); //rgtn
			paramTypes.add(0);
			params.add((String)insData.get(12)); //customerId
			paramTypes.add(0);
			params.add((String)insData.get(13)); //txn
			paramTypes.add(0);
			params.add((String)insData.get(14)); //code
			paramTypes.add(0);
			params.add((String)insData.get(15)); //ret
			paramTypes.add(0);
			params.add((String)insData.get(16)); //stan
			paramTypes.add(0);
			params.add((String)insData.get(17)); //client_ref_number
			paramTypes.add(0);
			params.add(encDec.encryptE(((String)insData.get(18) == null ? "" : (String)insData.get(18)).trim().toUpperCase())); //aadharNumber
			paramTypes.add(0);
			params.add(encDec.encryptE(((String)insData.get(19) == null ? "" : (String)insData.get(19)).trim().toUpperCase())); //panNumber
			paramTypes.add(0);
			params.add((String)insData.get(20)); //message
			paramTypes.add(0);
			params.add((String)insData.get(21)); //uid_token
			paramTypes.add(0);
			
			if("AADHAR_VERIFY_OTP".equalsIgnoreCase((String)insData.get(2) == null ? "" : (String)insData.get(2)))
			{
				params.add((String)insData.get(22)); //gender
				paramTypes.add(0);
				params.add(encDec.encryptE((String)insData.get(23) == null ? "" : (String)insData.get(23))); //dob
				paramTypes.add(0);
				params.add(encDec.encryptE((String)insData.get(24) == null ? "" : (String)insData.get(24))); //name
				paramTypes.add(0);
				params.add((String)insData.get(25)); //address
				paramTypes.add(0);
			}

			if("VERIFY_PAN".equalsIgnoreCase((String)insData.get(2) == null ? "" : (String)insData.get(2)))
			{
				params.add((String)insData.get(22)); //gender
				paramTypes.add(0);
				params.add((String)insData.get(23) == null ? "" : (String)insData.get(23)); //dob
				paramTypes.add(0);
				params.add(encDec.encryptE((String)insData.get(24) == null ? "" : (String)insData.get(24))); //name
				paramTypes.add(0);
				params.add((String)insData.get(25)); //panStatus
				paramTypes.add(0);
				params.add((String)insData.get(26)); //SeedingStatus
				paramTypes.add(0);
				params.add((String)insData.get(27)); //nameStatus
				paramTypes.add(0);
			}
			
			params.add((String)insData.get(5));	//txnId
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateNTBAUBankApiDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)insData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateNTBAUBankApiDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public ArrayList getNTBIntegrationDtls(ArrayList<String> userData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			if("adharDetail".equalsIgnoreCase((String)userData.get(1) == null ? "" : (String)userData.get(1)) || "customerDetail".equalsIgnoreCase((String)userData.get(1) == null ? "" : (String)userData.get(1)) || "userId".equalsIgnoreCase((String)userData.get(1) == null ? "" : (String)userData.get(1)))
			{
				query.append("	SELECT	DISTINCT											");					
				query.append("			 a.gender,				                            ");//0
				query.append("			 b.salutation,			                            ");//1
				query.append("			 a.firstName,			                            ");//2
				query.append("			 a.middleName,			                            ");//3 
				query.append("			 a.lastName,			                            ");//4
				query.append("			 a.dob,			                                    ");//5
				query.append("			 b.placeOfBirth,		                            ");//6
				query.append("			 cc.countryCode,		                            ");//7
				query.append("			 nc.countryCode, 		                            ");//8
				query.append("			 b.mothersMaidenName,		                        ");//9 
				query.append("			 oc.occupationCode	,			                    ");//10
				query.append("			 b.telNo,			                                ");//11
				query.append("			 b.homePhoneNo,			                            ");//12
				query.append("			 b.mobile,				                            ");//13
				query.append("			 b.emailId,			                                ");//14
				query.append("			 b.commAddress1,		                            ");//15
				query.append("			 b.commAddress2,		                            ");//16
				query.append("			 b.commCity,			                            ");//17
				query.append("			 b.commState,			                            ");//18
				query.append("			 cmc.countryCode,		                            ");//19
				query.append("			 b.commZip,				                            ");//20
				query.append("			 b.address1,			                            ");//21
				query.append("			 b.address2,			                            ");//22
				query.append("			 b.city,			                                ");//23
				query.append("			 b.state,			                                ");//24
				query.append("			 b.countryCode,			                            ");//25
				query.append("			 b.zip,					                            ");//26
				query.append("			 b.passportNo,			                            ");//27
				query.append("		UPPER(b.passportIssuePlace),	                        ");//28
				query.append("	 		b.passportExpiryDt,                 					 ");//29
				query.append("			 b.primaryIdCode,		                            ");//30
				query.append("			 b.primaryIdNo,			                            ");//31
				query.append("	 		b.primaryIssueDate,                  			 ");//32
				query.append("	 	b.primaryExpiryDate,                 				 ");//33
				query.append("	 UPPER(b.primaryIssueCountry),	                            ");//34
				query.append("			 b.secIdCode,			                            ");//35
				query.append("			 b.secIdNo,				                            ");//36
				query.append("	 		b.secIssueDate,	                    ");//37
				query.append("	 		b.secExpiryDate,                     ");//38
				query.append("	 UPPER(b.secIssueCountry),	                                ");//39
				query.append("			 st.stateCode1,										");//40
				query.append("			 ct.citycode1,                                      ");//41
				query.append("			 e.riskScore,			                            ");//42
				query.append("			 a.registrationDate,	                            ");//43
				query.append("			 b.passportIssueDate,         ");//44
				query.append("			 b.companyName,			                            ");//45
				query.append("			 a.cif,					                            ");//46
				query.append("			 b.additionalInfo1	,	                            ");//47
				query.append("			 b.uniqueIdentifierType,                            ");//48
				query.append("			 b.uniqueIdentifierValue,                           ");//49
				query.append("			 e.kycStatus,			                            ");//50
				query.append("			 e.kycMakerDate	,		                            ");//51
				query.append("			 a.userId,			                           		");//52
				query.append("			 a.loginId,			                            	");//53
				query.append("			 b.parentName,			                            ");//54
				query.append("			 b.additionalInfo4,			                        ");//55
				query.append("			 b.parentIdNumber,			                        ");//56
				query.append("			 b.parentIdType,			                        ");//57
				query.append("			 b.additionalInfo5,			                        ");//58
				query.append("			 b.designation,			                            ");//59			
				query.append("			 b.sourceOfFund	,		                       	    ");//60		
				query.append("			 b.income,			                           		");//61			
				query.append("			 b.education,			                           	");//62		
				query.append("			 b.occupation,			                           	");//63	
				query.append("			 b.additionalInfo2,			                        ");//64			
				
				if ("ORACLE".equals(SQLRepository.getDatabaseType((String)userData.get(0)))) {
				    query.append(" (SELECT nt.encAadharPhoto FROM ntbTrackerDtls nt WHERE TO_CHAR(b.additionalInfo3) = TO_CHAR(nt.ntbId) FETCH FIRST 1 ROWS ONLY) "); // Oracle
				} 
				else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String)userData.get(0)))) {
				    query.append(" (SELECT nt.encAadharPhoto FROM ntbTrackerDtls nt WHERE b.additionalInfo3 = CAST(nt.ntbId AS VARCHAR) LIMIT 1) "); // PostgreSQL
				} 
				else {
				    query.append(" (SELECT TOP 1 nt.encAadharPhoto FROM ntbTrackerDtls nt WHERE b.additionalInfo3 = CAST(nt.ntbId AS VARCHAR)) "); // SQL Server
				}
				
				query.append("			, b.business			                       	    ");//66	
				query.append("	 FROM	 													");
				query.append("			UserMaster a,										");
				query.append("			Sender b											");
				
				if ("ORACLE".equals(SQLRepository.getDatabaseType((String)userData.get(0))) && "AU".equals((String)userData.get(0) == null ? "" : (String)userData.get(0))) 
				{
					query.append("	LEFT JOIN Country cc ON TO_CHAR(b.citizenship) = TO_CHAR(cc.countryCode)		");
					query.append("	LEFT JOIN Country nc ON TO_CHAR(b.nationality) = TO_CHAR(nc.countryCode)  		");
					query.append("	LEFT JOIN Country cmc ON TO_CHAR(b.commCountryCode) = TO_CHAR(cmc.countryCode) 	");
					query.append("	LEFT JOIN Country cb ON TO_CHAR(b.placeOfBirth) = TO_CHAR(cb.countryCode)		");
					query.append("	LEFT JOIN Occupation oc ON TO_CHAR(b.occupation) = TO_CHAR(oc.occId)			");
					query.append("	LEFT JOIN State st ON TO_CHAR(b.state) = TO_CHAR(st.state) and st.countryCode=b.countryCode	");
					query.append("	LEFT JOIN City ct ON TO_CHAR(b.city) = TO_CHAR(ct.city) and TO_CHAR(ct.countryCode) = TO_CHAR(b.countryCode) ,   ");
				}
				else
				{
					query.append("			LEFT JOIN  	Country cc ON  b.citizenship = cc.countryCode						");
					query.append("			LEFT JOIN 	Country nc ON  b.nationality = nc.countryCode 	                    ");
					query.append("			LEFT JOIN 	Country cmc ON  b.commCountryCode = cmc.countryCode                 ");
					query.append("			LEFT JOIN 	Country cb ON  b.placeOfBirth = cb.countryCode 		                ");
					query.append("			LEFT JOIN 	Occupation 	oc ON b.occupation = oc.occId 		                    ");
					query.append("			LEFT JOIN 	State 	st ON b.state = st.state and st.countryCode=b.countryCode	");
					query.append("			LEFT JOIN 	City 	ct ON b.city = ct.city and ct.countryCode=b.countryCode ,   ");
				}
				
				query.append("			Country c,											");
				query.append("			SenderKYCDetails e		                            ");
				query.append("	 WHERE					                                    ");
				query.append("			a.groupId	= b.groupId                             ");
				query.append("		AND a.userId	= b.userId 	                            ");
				query.append("		AND e.groupId	= b.groupId                             ");
				query.append("		AND e.userId	= b.userId                              ");
				query.append("		AND e.userId	= a.userId                              ");
				query.append("		AND e.groupId	= a.groupId 		                    ");
				query.append("		AND	b.countryCode = c.countryCode                       ");
				query.append("		AND	a.groupId =	?		                           		");
				
				if("adharDetail".equalsIgnoreCase((String)userData.get(1) == null ? "" : (String)userData.get(1)))
					query.append("		AND	b.additionalInfo1 = ?	               			");
				
				if("customerDetail".equalsIgnoreCase((String)userData.get(1) == null ? "" : (String)userData.get(1)))
					query.append("		AND	b.additionalInfo3 = ?	               			");
				
				if("userId".equalsIgnoreCase((String)userData.get(1) == null ? "" : (String)userData.get(1)))
					query.append("		AND	b.userId = ?	               					");
				
				query.append("	  AND a.isDeleted = 'N'	                                    ");
				
				params.add((String)userData.get(0)); //groupId
				paramTypes.add(0);
				params.add((String)userData.get(2)); //additionalInfo2 / aadhar insert token / customerTrackerid
				paramTypes.add(0);
			}
			else
			{
				query.append(" SELECT				");
				query.append("		 txn,			");//0	
				query.append("		 code,			");//1
				query.append("		 ret,			");//2	
				query.append("		 stan,			");//3	
				query.append("		 client_ref_number,	");//4	
				query.append("		 aadharNumber,	");//5
				query.append("		 panNumber,		");//6	
				query.append("		 dob,			");//7	
				query.append("		 name,			");//8	
				query.append("		 gender,		");//9	
				query.append("		 address,		");//10	
				query.append("		 uid_token		");//11	
				query.append(" FROM					");
				query.append("		txnNTBAUBankApiDtls		");
				query.append(" WHERE				");
				
				if(null != (String)userData.get(1) && !"".equals((String)userData.get(1)))
				{
					query.append("		txnid = ?		");		
					
					params.add((String)userData.get(1)); //txnid
					paramTypes.add(0);
				}
				
				if(null != (String)userData.get(2) && !"".equals((String)userData.get(2)))
				{
					
					if(null != (String)userData.get(1) && !"".equals((String)userData.get(1)))
						query.append("		AND									");		
						
					query.append("		requestType = 'AADHAR_VERIFY_OTP'		");		
					query.append(" AND	aadharNumber = ?						");		
					
					params.add(encDec.encryptE(((String)userData.get(2) == null ? "" : (String)userData.get(2)).trim().toUpperCase())); //aadharNumber
					paramTypes.add(0);
				}
				
				query.append(" order by createddate desc				");
			}
			
			try
			{
				result = repository.getRepositoryItems(query, params, paramTypes,(String)userData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in getNTBIntegrationDtls", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)userData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getNTBIntegrationDtls outer", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)userData.get(0));
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		
		RGUtil.decryptRowData(result, 5,6,7,8);
		
		return result;
	}

	public int insertRazorpayApiDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO razorPayApiDtls (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			createdBy,						");//4
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//5	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//createdBy	 4
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 5
			
			String userId1 = insData.get(1) == null ? "" : (String)insData.get(1);
			
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add(userId1); //(String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)insData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(4)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "TXNID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "TXNID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertRazorpayApiDetails inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertRazorpayApiDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	public int updateRazorpayApiDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();	
				
			updQry.append(" UPDATE razorPayApiDtls  SET			");
			updQry.append("			apiResponse		= ? ,		");//1							
			updQry.append("			apiStatus		= ? ,		");//2							
			updQry.append("			rgtn			= ?,		");									
			updQry.append("			txnRefNo		= ?,		");	
			updQry.append("			message			= ?,		");	
			updQry.append("			apiId			= ?			");								
			updQry.append(" WHERE	txnId			= ? 		");

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)insData.get(6)); //apiResponse
			paramTypes.add(0);
			params.add((String)insData.get(7)); //apiStaus
			paramTypes.add(0);
			params.add((String)insData.get(8)); //rgtn
			paramTypes.add(0);
			params.add((String)insData.get(9)); //txnRefNo
			paramTypes.add(0);
			params.add((String)insData.get(10)); //message
			paramTypes.add(0);
			params.add((String)insData.get(11)); //apiId
			paramTypes.add(0);
						
			params.add((String)insData.get(5));	//txnId
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateRazorpayApiDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)insData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateRazorpayApiDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	public int insertOpenBankingReqResData(ArrayList<String> paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO OpenBankingReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			txnRefNo,						");//3
			insQry.append("			order_id,						");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			status,							");//5
			insQry.append("			createdBy,						");//
			insQry.append("			createdDate,					");//
			insQry.append("			createdUlId  					");//6		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//rgtn	 2
			insQry.append("		      ?,			    			");//txnRefNo	 3
			insQry.append("		      ?,			    			");//order_id	 3
			insQry.append("		      ?,							");//apiRequest	 4
			insQry.append("		      ?,							");//status	 5
			insQry.append("		      '-7',							");//createdBy
			insQry.append("		 " + currentdatetime +" ,	");// 
			insQry.append("		      ?		)						");//createdUlId 6
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //rgtn
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //txnRefNo
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //order_id
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //status
			paramTypes.add(0);
			params.add((String)paymentData.get(6)); //createdUlId
			paramTypes.add(0);
		
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "obtId" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "obtId" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertOpenBankingReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateOpenBankingReqResData(ArrayList paymentData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{
			updQry.append(" UPDATE	OpenBankingReqResDtls  SET	");
			updQry.append("			apiResponse			= ? ,		");//3								
			updQry.append("			status				= ? ,		");//4
			updQry.append("			ob_trans_id			= ? ,		");//5
			updQry.append("			updatedBy			= '-7' ,	");
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//6
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	userId				= ? 	    ");//1
			updQry.append(" 	AND	obtId				= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)paymentData.get(3));//apiResponse
			paramTypes.add(0);
			params.add((String)paymentData.get(4));//status
			paramTypes.add(0);
			params.add((String)paymentData.get(5));//ob_trans_id
			paramTypes.add(0);
			params.add((String)paymentData.get(6));//updatedUlId
			paramTypes.add(0);
			params.add((String)paymentData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1));//userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2));//obtId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)paymentData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateOpenBankingReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int insertOpenBankingStatusReqResData(ArrayList<String> paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO OpenBankingStatusReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			txnRefNo,						");//3
			insQry.append("			ob_trans_id,					");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			status,							");//6
			insQry.append("			apiStatus,						");//7
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");//
			insQry.append("			createdUlId  					");//8		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//rgtn	 2
			insQry.append("		      ?,			    			");//txnRefNo	3
			insQry.append("		      ?,			    			");//ob_trans_id	4
			insQry.append("		      ?,			    			");//apiRequest	5
			insQry.append("		      ?,							");//status	 6
			insQry.append("		      ?,							");//apiStatus	 7
			insQry.append("		      '-7',							");//createdBy	 1
			insQry.append("		 " + currentdatetime +" ,			");// 
			insQry.append("		      ?		)						");//createdUlId 8
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //rgtn
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //txnRefNo
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //ob_trans_id
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //status
			paramTypes.add(0);
			params.add((String)paymentData.get(6)); //apiStatus
			paramTypes.add(0);
			params.add((String)paymentData.get(7)); //createdUlId
			paramTypes.add(0);
		
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "obsId" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "obsId" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertOpenBankingStatusReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateOpenBankingStatusReqResData(ArrayList paymentData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{
			updQry.append(" UPDATE	OpenBankingStatusReqResDtls  SET	");
			updQry.append("			apiResponse			= ? ,		");//3								
			updQry.append("			status				= ? ,		");//4
			updQry.append("			apiStatus			= ? ,		");//5
			updQry.append("			updatedBy			= '-7' ,	");
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ?, 		");//6
			updQry.append("			txnErrMsg			= ? 		");//7
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	userId				= ? 	    ");//1
			updQry.append(" 	AND	obsId				= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)paymentData.get(3));//apiResponse
			paramTypes.add(0);
			params.add((String)paymentData.get(4));//status
			paramTypes.add(0);
			params.add((String)paymentData.get(5));//apiStatus
			paramTypes.add(0);
			params.add((String)paymentData.get(6));//updatedUlId
			paramTypes.add(0);
			params.add((String)paymentData.get(7));//txnErrMsg
			paramTypes.add(0);
			params.add((String)paymentData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1));//userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2));//obsId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)paymentData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateOpenBankingStatusReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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

	public int insertUserMfaDetails(ArrayList apiData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)apiData.get(0));
		
		try
		{
			insQry.append(" INSERT INTO userMfaDetails (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			mfaType,						");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			createdBy,						");//5
			insQry.append("			createdDate,					");//
			insQry.append("			createdUlId  					");//6		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");// groupId 0
			insQry.append("		      ?,			    			");// userId 1
			insQry.append("		      ?,			    			");// apiName 2
			insQry.append("		      ?,			    			");// mfaType 3
			insQry.append("		      ?,			    			");// apiRequest 4
			insQry.append("		      ?,			    			");// createdBy 5
			insQry.append("		 " + currentdatetime +" ,			");// 
			insQry.append("		      ?		)						");//createdUlId 6
			
			params.add((String)apiData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)apiData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)apiData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)apiData.get(3)); //mfatype
			paramTypes.add(0);
			params.add((String)apiData.get(4)); //apiRequest
			paramTypes.add(0);
			params.add((String)apiData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)apiData.get(5)); //createdUlId
			paramTypes.add(0);
		
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)apiData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)apiData.get(0), new String [] { "umfaid" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)apiData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)apiData.get(0), new String [] { "umfaid" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)apiData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertUserMfaDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)apiData.get(0));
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

	public int updateUserMfaDetails(ArrayList apiData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)apiData.get(0));
		
		try
		{
			updQry.append(" UPDATE	userMfaDetails  SET	");
			updQry.append("			apiResponse			= ? ,		");//3								
			updQry.append("			status				= ? ,		");//4
			updQry.append("			notif_uuid			= ? ,		");//5
			updQry.append("			tokenExpiresIn		= ? ,		");//5
			updQry.append("			apiResMessage		= ? ,		");//5			
			updQry.append("			updatedBy			= ? ,		");
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//6
			
			if("CHECK_NOTIFICATION_STATUS".equalsIgnoreCase((String)apiData.get(2) == null ? "" : (String)apiData.get(2)))
			{
				updQry.append("		,notifAttemptedType		= ?		");//7
				updQry.append("		,notifAttemptedCount	= '1' 	");//8	
			}
			
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	umfaid				= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)apiData.get(6));//apiResponse
			paramTypes.add(0);
			params.add((String)apiData.get(7));//status
			paramTypes.add(0);
			params.add((String)apiData.get(9));//notif_uuid
			paramTypes.add(0);
			params.add((String)apiData.get(10));//tokenExpiresIn
			paramTypes.add(0);
			params.add((String)apiData.get(11));//apiResMessage
			paramTypes.add(0);
			params.add((String)apiData.get(1));//updatedBy
			paramTypes.add(0);
			params.add((String)apiData.get(5));//updatedUlId
			paramTypes.add(0);
			
			if("CHECK_NOTIFICATION_STATUS".equalsIgnoreCase((String)apiData.get(2) == null ? "" : (String)apiData.get(2)))
			{
				params.add((String)apiData.get(12));//notifAttemptedCount
				paramTypes.add(0);
			}
			
			params.add((String)apiData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)apiData.get(8));//umfaid
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)apiData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateUserMfaDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)apiData.get(0));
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

	public String selectUserMfaDetails(ArrayList apiData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		String mfaData = "";
		
		query.append(" SELECT TOP "+((String)apiData.get(3) == null ? "3" : (String)apiData.get(3))+" ");
		query.append("		notifAttemptedType					");//0
		query.append(" FROM										");
		query.append("		userMfaDetails						");
		query.append(" WHERE					  				");
		query.append("		userid = ?							");
		query.append(" AND	apiname = 'CHECK_NOTIFICATION_STATUS'	");	
		query.append(" AND	status = 'S' 						");	
		query.append(" AND	apiResMessage = 'UPDATED'			");	
		query.append(" AND	updateddate >= DATEADD(MINUTE,"+((String)apiData.get(2) == null ? "-15" : (String)apiData.get(2))+",GETDATE()) ");	
		query.append(" order by updateddate desc				");	

		params.add((String)apiData.get(1)); //userid
		paramTypes.add(0);	

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)apiData.get(0));
			
			int count = 0;
			
			if(result != null && result.size()>0)
			{
				for(int i=0;i<result.size();i++)
				{
					String [] temp = (String [])result.get(i);	
										
					if("Disapproved".equalsIgnoreCase((temp[0] == null ? "" : temp[0]).trim()))
						++count;
					else
					{
						count = 0;
						break;
					}
				}				
			}
			
			if(count > 0 && count >= Integer.valueOf(((String)apiData.get(3) == null ? "3" : (String)apiData.get(3))))
			{
				mfaData = "Block";
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in selectUserMfaDetails", "Integerations.java", "Integrations", t, Logger.CRITICAL, (String)apiData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return mfaData;
	}

	public int updateMfaUserBlockDetails(ArrayList mfaData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{	
			updQry.append(" UPDATE	UserMaster  SET	");
			updQry.append("			APP_MFA_pending		= DATEADD(MINUTE,"+((String)mfaData.get(4) == null ? "15" : (String)mfaData.get(4))+",GETDATE())		");			
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	userId				= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)mfaData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)mfaData.get(1));//userId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)mfaData.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMfaUserBlockDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mfaData.get(0));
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
	
	public ArrayList getOpenBankingDetail(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))) || "POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))) )
			query.append(" SELECT						");
		else
			query.append(" SELECT TOP 1					");
		
		query.append("		 txnErrMsg				");//0	
		query.append(" FROM	 						");
		query.append("		OpenBankingStatusReqResDtls ");
		query.append(" WHERE					    ");
		query.append("		rgtn		= ? 		");
		query.append("	AND	userId		= ? 		");
		query.append(" order  by updatedDate desc	");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
			query.append("  FETCH FIRST 1 rows only   	");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
			query.append("  LIMIT 1  	");
		
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGlobalPayDetail", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		
		return result;
	}

	public int insertNpciDetails(ArrayList intData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)intData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO npciApiDtls (				");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2          
			insQry.append("			request,						");//4
			insQry.append("			createdBy,						");//5
			insQry.append("			createdDate,					");//6
			insQry.append("			createdUlId  )	VALUES	(		");//7
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//request	 4
			insQry.append("		      ?,							");//createdBy	 5
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 6 
			insQry.append("		      ?)							");//createdUlId 7
				
			params.add((String)intData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)intData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)intData.get(3)); //requestType
			paramTypes.add(0);
			params.add((String)intData.get(4)); //request
			paramTypes.add(0);
			params.add((String)intData.get(2)); //createdBy
			paramTypes.add(0);
			params.add((String)intData.get(5)); //createdUlId
			paramTypes.add(0);		
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)intData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)intData.get(0), new String [] { "NPCIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)intData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)intData.get(0), new String [] { "NPCIID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)intData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertNpciDetails inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)intData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertNpciDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)intData.get(0));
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

	public int updateNpciDetails(ArrayList intData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)intData.get(0));
		
		try
		{
			if("callback".equalsIgnoreCase((String)intData.get(10) == null ? "" : (String)intData.get(10)))
			{
				updQry.append(" UPDATE	npciApiDtls  SET		");
				updQry.append("			callbackResponse	= ? ,		");							
				updQry.append("			callbackResult		= ? ,		");
				updQry.append("			callBackMessage		= ? ,		");
				updQry.append("			callBackMsgid		= ? ,		");
				updQry.append("			updatedDate	=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId	= ?,		");
				updQry.append("			beneName	= ?, 		");
				updQry.append("			errCode		= ? 		");
				updQry.append(" WHERE	txnid		= ? 		");

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)intData.get(6)); //callbackResponse
				paramTypes.add(0);
				params.add((String)intData.get(7)); //callbackResult
				paramTypes.add(0);
				params.add((String)intData.get(8)); //callBackMessage
				paramTypes.add(0);
				params.add((String)intData.get(11)); //callBackMsgid
				paramTypes.add(0);
				params.add((String)intData.get(5)); //updatedUlId
				paramTypes.add(0);
				params.add((String)intData.get(12)); //beneName
				paramTypes.add(0);
				params.add((String)intData.get(13)); //errCode
				paramTypes.add(0);
				params.add((String)intData.get(9)); //txnId
				paramTypes.add(0);
			}
			else
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();	
				
				updQry.append(" UPDATE	npciApiDtls  SET		");
				updQry.append("			response	= ? ,		");							
				updQry.append("			status		= ? ,		");
				updQry.append("			message		= ? ,		");
				updQry.append("			txnId		= ? ,		");
				updQry.append("			updatedBy	= ? ,		");
				updQry.append("			updatedDate	=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId	= ?, 		");
				updQry.append("			accountNo	= ?, 		");
				updQry.append("			ifscCode	= ? 		");
				updQry.append(" WHERE	npciId		= ? 		");

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)intData.get(6)); //response
				paramTypes.add(0);
				params.add((String)intData.get(7)); //status
				paramTypes.add(0);
				params.add((String)intData.get(8)); //message
				paramTypes.add(0);
				params.add((String)intData.get(9)); //txnId
				paramTypes.add(0);
				params.add((String)intData.get(2)); //updatedBy
				paramTypes.add(0);
				params.add((String)intData.get(5)); //updatedUlId
				paramTypes.add(0);
				params.add(encDec.encryptE((String)intData.get(11))); //accountNo
				paramTypes.add(0);
				params.add((String)intData.get(12)); //ifscCode
				paramTypes.add(0);
				params.add((String)intData.get(10)); //npciId
				paramTypes.add(0);
			}
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)intData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateNpciDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)intData.get(0));
				updateResult = -1;
			}
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateNpciDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)intData.get(0));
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

	public ArrayList getNpciData(ArrayList npciData) 
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		try
		{
			query.append(" SELECT                   ");
			query.append("		callbackResponse,	");//0
			query.append("		callbackResult,		");//1
			query.append("		callBackMessage,	");//2
			query.append("		callBackMsgid,		");//3
			query.append("		beneName,			");//4
			query.append("		errCode				");//5
			query.append(" FROM						");
			query.append("		npciApiDtls			");
			query.append(" WHERE					");
			query.append("		groupId = ?		");
			query.append(" AND	txnId = ?			");

			params.add((String)npciData.get(0));
			paramTypes.add(0);
			params.add((String)npciData.get(1));
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query,params, paramTypes, (String)npciData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getApiSimulatorResponse", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)npciData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	
	public ArrayList getTotalTransactionAmount(ArrayList recvData) 
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		try
		{
			query.append(" SELECT                                       ");		
			query.append("      COUNT(a.rgtn) AS 'Transaction Count',	");// 0
			query.append("      SUM(a.sendAmount) AS 'Transaction Sum Amt' ");// 1
			query.append(" FROM                                          ");
			query.append("    Transactions a, TransactionStatusDetails b ");
			query.append(" WHERE							 ");
			query.append("     a.rgtn	= b.rgtn             ");
			query.append(" AND a.recvNickName = ?            ");
			query.append(" AND a.sendUserId = ?              ");
			query.append(" AND a.sendgroupId = ?			 ");
			query.append(" AND b.statusCode IN ('203','204') ");
										
			params.add((String)recvData.get(2));										
			paramTypes.add(0);
			params.add((String)recvData.get(1));										
			paramTypes.add(0);
			params.add((String)recvData.get(0));										
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query,params, paramTypes, (String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTotalTransactionAmount", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)recvData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}

	public ArrayList getIntegrationRepostData(String groupId) 
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		try
		{	
			query.append(" SELECT          			         ");		
			query.append("      frequency,					 ");// 0
			query.append("      interval 					 ");// 1
			query.append(" FROM                              ");
			query.append("    IntegrationRepost 			 ");
			query.append(" WHERE							 ");
			query.append("     groupId = ?           		 ");
			query.append(" AND recordstatus = 'A'            ");
										
			params.add(groupId);										
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getIntegrationRepostData", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	public int insertFircoSoftIndiaKYCData(ArrayList fircoData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)fircoData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO TxnFircoReqRespDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			txnRefNo,						");//3
			insQry.append("			firstName,						");//4
			insQry.append("			lastName,						");//5
			insQry.append("			apiRequest,						");//6
			insQry.append("			status,							");//7
			insQry.append("			isActive,						");//8
			insQry.append("			createdBy,						");//9
			insQry.append("			createdUlId,					");//10
			insQry.append("			reqForType,						");//11
			insQry.append("			eventName,						");//12
			insQry.append("			reqType,						");
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//11
			insQry.append("		      ?,							");//12
			insQry.append("		      'IN',							");
			insQry.append("		 " + currentdatetime +" )	");//createdDate
		
			
			params.add((String)fircoData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)fircoData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)fircoData.get(2)); //rgtn
			paramTypes.add(0);
			params.add((String)fircoData.get(3)); //txnRefNo
			paramTypes.add(0);
			params.add((String)fircoData.get(4)); //firstName
			paramTypes.add(0);
			params.add((String)fircoData.get(5)); //lastname
			paramTypes.add(0);
			params.add((String)fircoData.get(6)); //apireq
			paramTypes.add(0);
			params.add((String)fircoData.get(7)); //status
			paramTypes.add(0);
			params.add((String)fircoData.get(8)); //isactive
			paramTypes.add(0);
			params.add((String)fircoData.get(9)); //createdBy
			paramTypes.add(0);
			params.add((String)fircoData.get(10)); //credtedUlid
			paramTypes.add(0);
			params.add((String)fircoData.get(11)); //reqForFlag
			paramTypes.add(0);
			params.add((String)fircoData.get(12)); //eventName
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)fircoData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)fircoData.get(0), new String [] { "FRCSID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)fircoData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)fircoData.get(0), new String [] { "FRCSID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)fircoData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertFircoSoftIndiaKYCData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)fircoData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertFircoSoftIndiaKYCData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(0));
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
	
	public int updateFircoSoftIndiaKYCData(ArrayList fircoData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)fircoData.get(0));
		
		try
		{
				updQry.append(" UPDATE	TxnFircoReqRespDtls  SET		");
				updQry.append("			apiResponse			= ? ,		");//3
				updQry.append("			status				= ? ,		");//4
				updQry.append("			isActive			= ? ,		");//5
				updQry.append("			updatedBy			= ? ,		");//6
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ?,		");//7
				updQry.append("			apiRequest			= ? ,		");//8
				updQry.append("			reqType				= 'IN' 		");//9
				updQry.append(" WHERE	groupId				= ? 		");//0
				//updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	frcsId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)fircoData.get(3));
				paramTypes.add(0);
				params.add((String)fircoData.get(4));
				paramTypes.add(0);
				params.add((String)fircoData.get(5));
				paramTypes.add(0);
				params.add((String)fircoData.get(6));
				paramTypes.add(0);
				params.add((String)fircoData.get(7));
				paramTypes.add(0);
				params.add((String)fircoData.get(8));
				paramTypes.add(0);
				params.add((String)fircoData.get(0));
				paramTypes.add(0);
				//params.add((String)fircoData.get(1));
				//paramTypes.add(0);
				params.add((String)fircoData.get(2));
				paramTypes.add(0);
				
				try 
				{
					Logger.log("updateFircoSoftIndiaKYCData updQry :"+updQry+": param :"+params+":", "Integrations.java", "Integrations", null, Logger.INFO, (String)fircoData.get(0));
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)fircoData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateFircoSoftIndiaKYCData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFircoSoftIndiaKYCData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)fircoData.get(0));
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
	
	public int fetchRazorPayPaymentId(ArrayList<String> razorPayPaymentReq) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{	
			updQry.append(" UPDATE	Transactions  SET				");
			updQry.append("			BANKREFNO = ?					");			
			updQry.append(" WHERE									");
			updQry.append(" 		sendGroupId				= ? 	");//0
			updQry.append(" 	AND	PARTNERTRANSACTIONID	= ? 	");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)razorPayPaymentReq.get(1));//BANKREFNO
			paramTypes.add(0);
			params.add((String)razorPayPaymentReq.get(0));//sendGroupId
			paramTypes.add(0);
			params.add((String)razorPayPaymentReq.get(2));//PARTNERTRANSACTIONID
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)razorPayPaymentReq.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in fetchRazorPayPaymentId", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)razorPayPaymentReq.get(0));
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
	
	public int insertGenesysEncDecReq(ArrayList exRateData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer insQry             = new StringBuffer();
		int insertResult                = -1;        
		String currentdatetime = SQLRepository.getCurrentDatetime((String)exRateData.get(0));
	
		try
		{        
		    insQry.append(" INSERT INTO GenesysEncDecInsertReqResDtls(  ");
		    insQry.append("            groupId,                     ");//0
		    insQry.append("            userId,                      ");//1
		    insQry.append("            requestId,                   ");//2
		    insQry.append("            hyd_lead_id,                 ");//3
		    insQry.append("            plainRequest,                ");//4
		    insQry.append("            applicationStage,            ");//9
		    insQry.append("            apiRequest,                  ");//5
		    insQry.append("            createdBy,                   ");//1
		    insQry.append("            createdDate,                 ");
		    insQry.append("            createdUlId,                	");//6
		    insQry.append("            apiMethodType,               ");//7
		    insQry.append("            apiURL ,            			");//8
		    
		    insQry.append("            txnRefNo,                     ");//10
		    insQry.append("            emailId,                      ");//11
		    insQry.append("            gender,                   	 ");//12
		    insQry.append("            firstName,                	 ");//13
		    insQry.append("            lastName,                	 ");//14
		    insQry.append("            dateOfBirth,                  ");//15
		    insQry.append("            mobileNumber,                 ");//16
		    insQry.append("            KYC_STATUS,                   ");//17
		    insQry.append("            KYC_REMARKS,                  ");//18
		    insQry.append("            beneAdded,                	 ");//19
		    insQry.append("            amountInGBP,                  ");//20
		    insQry.append("            profileCompleted,             ");//21
		    insQry.append("            migratedFlag,                 ");//22
		    insQry.append("            riskRating  ) VALUES (        ");//23
		    insQry.append("              ?,                        	");//0
		    insQry.append("              ?,                        	");//1
		    insQry.append("              ?,                        	");//2
		    insQry.append("              ?,                        	");//3
		    insQry.append("              ?,                        	");//4
		    insQry.append("              ?,                        	");//9
		    insQry.append("              ?,                        	");//5
		    insQry.append("              ?,                        	");//1
		    insQry.append("          " + currentdatetime + " ,    	");
		    insQry.append("              ?,                        	");//6
		    insQry.append("              ?,                        	");//7
		    insQry.append("              ?,                        	");//8
		    insQry.append("              ?,                        	");//10
		    insQry.append("              ?,                        	");//11
		    insQry.append("              ?,                        	");//12
		    insQry.append("              ?,                        	");//13
		    insQry.append("              ?,                        	");//14
		    insQry.append("              ?,                        	");//15
		    insQry.append("              ?,                        	");//16
		    insQry.append("              ?,                        	");//17
		    insQry.append("              ?,                        	");//18
		    insQry.append("              ?,                        	");//19
		    insQry.append("              ?,                        	");//20
		    insQry.append("              ?,                        	");//21
		    insQry.append("              ?,                        	");//22
		    insQry.append("              ?)                        	");//23
		    
	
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
		    params.add((String)exRateData.get(9));
		    paramTypes.add(0);
		    params.add((String)exRateData.get(5));
		    paramTypes.add(0);
		    params.add((String)exRateData.get(1));
		    paramTypes.add(0);
		    params.add((String)exRateData.get(6));
		    paramTypes.add(0);
		    params.add((String)exRateData.get(7));
		    paramTypes.add(0);
		    params.add((String)exRateData.get(8));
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
		
		    
		    try 
		    {
		        if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
		            insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "GEDID" });
		        else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "gedId" });
				else
		            insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
		    }
		    catch (Throwable t) 
		    {
		        insertResult = -1;
		        Logger.log("Error in insertGenesysEncDecReq inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)exRateData.get(0));
		    }
		}
		catch(Throwable t)
		{
		    Logger.log("Error in insertGenesysEncDecReq", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)exRateData.get(0));
		    insertResult = -1;
		}
		finally
		{    
		    insQry       = null;
		    params       = null;
		    paramTypes   = null;
		}
		return insertResult;
	}
	
	public int updateGenesysEncDecResp(ArrayList exRateData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	GenesysEncDecInsertReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3				
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			decryptedResp				= ? ,		");//5					
			updQry.append("			responseMessage				= ? ,		");//6
			updQry.append("			errorMessage				= ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	gedId						= ? 	    ");//2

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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(8));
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
				Logger.log("Error in updateGenesysEncDecResp", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateGenesysEncDecResp", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	

	public int insertSwiftGPITxnDetails(ArrayList insData) {     
    ArrayList<Object> params = new ArrayList<Object>();
    ArrayList<Integer> paramTypes = new ArrayList<Integer>();
    StringBuffer insQry = new StringBuffer();
    int insertResult = -1;        

    try {        
        insQry.append(" INSERT INTO swiftGPITxnDtls ( ");
        insQry.append("     groupId, ");                // 0
        insQry.append("     userId, ");                 // 1
        insQry.append("     loginId, ");                // 2
        insQry.append("     rgtn, ");                   // 3
        insQry.append("     requestType, ");            // 4
        insQry.append("     auRequest, ");              // 5
        insQry.append("     sourceAmount, ");           // 6
        insQry.append("     createdBy, ");              // 7
        insQry.append("     createdDate, ");            // handled by GETDATE()
        insQry.append("     accessToken, ");            // 8
        insQry.append("     auResponse, ");             // 9
        insQry.append("     error, ");                  // 10
        insQry.append("     auApiResStatus, ");         // 11
        insQry.append("     updatedBy, ");              // 12
        insQry.append("     conversionRate, ");         // 13
        insQry.append("     fee, ");                    // 14
        insQry.append("     updatedDate, ");            // 15 (nullable)
        insQry.append("     refreshToken, ");           // 16
        insQry.append("     grantType, ");              // 17
        insQry.append("     assertion, ");              // 18
        insQry.append("     scope, ");                  // 19
        insQry.append("     requestBody, ");            // 20
        insQry.append("     statusCode, ");             // 21
        insQry.append("     errorMessage ");            // 22
        insQry.append(" ) VALUES ( ");    
        insQry.append("     ?, ?, ?, ?, ?, ?, ?, ?, GETDATE(), ");  // 0-7 + createdDate
        insQry.append("     ?, ?, ?, ?, ?, ?, ?, ");                // 8-14
        insQry.append("     GETDATE(), ");                           // updatedDate
        insQry.append("     ?, ?, ?, ?, ?, ?, ? ");                 // 16-22
        insQry.append(" ) ");
        
        // Add parameters in order
        params.add((String)insData.get(0));  // groupId
        paramTypes.add(0);
        params.add((String)insData.get(1));  // userId
        paramTypes.add(0);
        params.add((String)insData.get(2));  // loginId
        paramTypes.add(0);
        params.add((String)insData.get(3));  // rgtn
        paramTypes.add(0);
        params.add((String)insData.get(4));  // requestType
        paramTypes.add(0);
        params.add((String)insData.get(5));  // auRequest
        paramTypes.add(0);
        params.add((String)insData.get(6));  // sourceAmount
        paramTypes.add(0);
        params.add((String)insData.get(7));  // createdBy
        paramTypes.add(0);
        // createdDate handled by GETDATE()
        params.add((String)insData.get(8));  // accessToken
        paramTypes.add(0);
        params.add((String)insData.get(9));  // auResponse
        paramTypes.add(0);
        params.add((String)insData.get(10)); // error
        paramTypes.add(0);
        params.add((String)insData.get(11)); // auApiResStatus
        paramTypes.add(0);
        params.add((String)insData.get(12)); // updatedBy
        paramTypes.add(0);
        params.add((String)insData.get(13)); // conversionRate
        paramTypes.add(0);
        params.add((String)insData.get(14)); // fee
        paramTypes.add(0);
        // updatedDate handled by GETDATE()
        params.add((String)insData.get(15)); // refreshToken
        paramTypes.add(0);
        params.add((String)insData.get(16)); // grantType
        paramTypes.add(0);
        params.add((String)insData.get(17)); // assertion
        paramTypes.add(0);
        params.add((String)insData.get(18)); // scope
        paramTypes.add(0);
        params.add((String)insData.get(19)); // requestBody
        paramTypes.add(0);
        params.add((String)insData.get(20)); // statusCode
        paramTypes.add(0);
        params.add((String)insData.get(21)); // errorMessage
        paramTypes.add(0);
        
        try {
            if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
                insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "TXNID" });
            else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "TXNID" });
			else
                insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
        } catch (Throwable t) {
            insertResult = -1;
            Logger.log("Error in insertSwiftGPITxnDetails inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)insData.get(0));
        }
    } catch(Throwable t) {
        Logger.log("Error in insertSwiftGPITxnDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)insData.get(0));
        insertResult = -1;
    } finally {    
        insQry = null;
        params = null;
        paramTypes = null;
    }
    return insertResult;
}

	
	public int updateSwiftGPITxnDetails(ArrayList updData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
				
		try
		{
			updQry.append(" UPDATE  swiftGPITxnDtls  SET            ");
	        updQry.append("         accessToken     = ? ,       "); // updData[2]
	        updQry.append("         auResponse      = ? ,       "); // updData[3]
	        updQry.append("         error           = ? ,       "); // updData[4]
	        updQry.append("         auApiResStatus  = ? ,       "); // updData[5]
	        updQry.append("         updatedBy       = ? ,       "); // updData[6]
	        updQry.append("         refreshToken    = ? ,       "); // updData[7] 
	        updQry.append("         updatedDate     = GETDATE() ");
	        updQry.append(" WHERE   groupId         = ?         "); // updData[0]
	        updQry.append("     AND txnId           = ?         "); // updData[1]

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)updData.get(2)); 
				paramTypes.add(0);
				params.add((String)updData.get(3)); 
				paramTypes.add(0);
				params.add((String)updData.get(4)); 
				paramTypes.add(0);
				params.add((String)updData.get(5)); 
				paramTypes.add(0);
				params.add((String)updData.get(6)); 
				paramTypes.add(0);
				params.add((String)updData.get(7)); 
				paramTypes.add(0);
				params.add((String)updData.get(0)); 
				paramTypes.add(0);
				params.add((String)updData.get(1)); 
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)updData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateTxnWiseDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)updData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnWiseDetails", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)updData.get(0));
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
	
	public String getSwiftGPIRefreshToken(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		String result 					= "";

		StringBuffer selectRecordQry;
		 
		 selectRecordQry = new StringBuffer("select refreshtoken from swiftGPITxnDtls where groupId=? and  userId=?");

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
			Logger.log("Error in getSwiftGPIRefreshToken", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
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
	
	public String getUserRefreshToken(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		String result 					= "";

		StringBuffer selectRecordQry = new StringBuffer("select auRefreshToken from swiftGPIToken where groupId=? and  userId=?");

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
			Logger.log("Error in getUserRefreshToken", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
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
	
	public String getUserAccessToken(String groupId, String userId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		ArrayList recordData = new ArrayList();
		String result = "";
		StringBuffer selectRecordQry = null;
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			selectRecordQry = new StringBuffer("select auAccessToken from swiftGPIToken where groupId=? and  userId=? AND  localtimestamp < (auAccessTokenValidTill - interval '300' second)");  
		//StringBuffer selectRecordQry = new StringBuffer("select auAccessToken from swiftGPIToken where groupId=? and  userId=? AND  localtimestamp between auAccessTokenValidTill and (auAccessTokenValidTill + interval '300' second)");
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
		    selectRecordQry = new StringBuffer("select auAccessToken from swiftGPIToken where groupId=? and userId=? AND CURRENT_TIMESTAMP < (auAccessTokenValidTill - INTERVAL '300 second')" );
		}
		else
		{
			selectRecordQry = new StringBuffer("select auAccessToken from swiftGPIToken where groupId=? and userId=? AND GETDATE() < DATEADD(SECOND, -300, auAccessTokenValidTill)"); 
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
			Logger.log("Error in getUserAccessToken", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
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

    try {
    	updQry.append(" UPDATE swiftGPIToken SET ");
    	updQry.append("     auAccessToken = ?, ");                // index 2

    	if ("ORACLE".equals(SQLRepository.getDatabaseType((String) updData.get(0)))) {
    	    updQry.append("     auAccessTokenValidTill = (localtimestamp + INTERVAL '");
    	    updQry.append((String) updData.get(3));  // seconds
    	    updQry.append("' SECOND), ");
    	}
    	else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String) updData.get(0)))) {
    	    updQry.append("     auAccessTokenValidTill = (CURRENT_TIMESTAMP + INTERVAL '");
    	    updQry.append((String) updData.get(3));
    	    updQry.append(" second'), ");
    	}
    	else {
    	    updQry.append("     auAccessTokenValidTill = DATEADD(SECOND, ");
    	    updQry.append(Integer.parseInt((String) updData.get(3)));
    	    updQry.append(", GETDATE()), ");
    	}

    	updQry.append("     auRefreshToken = ?, ");               // index 4

    	if ("ORACLE".equals(SQLRepository.getDatabaseType((String) updData.get(0)))) {
    	    updQry.append("     auRefreshTokenValidTill = (localtimestamp + INTERVAL '");
    	    updQry.append((String) updData.get(5));  // seconds
    	    updQry.append("' SECOND), ");
    	}
    	else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String) updData.get(0)))) {
    	    updQry.append("     auRefreshTokenValidTill = (CURRENT_TIMESTAMP + INTERVAL '");
    	    updQry.append((String) updData.get(5));
    	    updQry.append(" second'), ");
    	}
    	else {
    	    updQry.append("     auRefreshTokenValidTill = DATEADD(SECOND, ");
    	    updQry.append(Integer.parseInt((String) updData.get(5)));
    	    updQry.append(", GETDATE()), ");
    	}

    	updQry.append("     updatedBy = ?, ");

    	if ("ORACLE".equals(SQLRepository.getDatabaseType((String) updData.get(0)))) {
    	    updQry.append("     updatedDate = localtimestamp ");
    	}
    	else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String) updData.get(0)))) {
    	    updQry.append("     updatedDate = CURRENT_TIMESTAMP ");
    	}
    	else {
    	    updQry.append("     updatedDate = GETDATE() ");
    	}

    	updQry.append(" WHERE groupId = ? ");
    	updQry.append("   AND userId = ? ");


        params.add((String) updData.get(2));  // auAccessToken
        paramTypes.add(0);
        
       
        params.add((String) updData.get(4));  // auRefreshToken
        paramTypes.add(0);
        
       
        params.add((String) updData.get(1));  // updatedBy
        paramTypes.add(0);
        params.add((String) updData.get(0));  // groupId (WHERE)
        paramTypes.add(0);
        params.add((String) updData.get(1));  // userId (WHERE)
        paramTypes.add(0);

	        try {
	            updateResult = repository.executeQuery(updQry, params, paramTypes, (String) updData.get(0));
	        } catch (Throwable t) {
	            Logger.log("Error in updateSenderAccessToken inner catch", "Integrations.java", "updateSenderAccessToken", t, Logger.CRITICAL, (String) updData.get(0));
	            updateResult = -1;
	        }
	    } catch (Throwable t) {
	        Logger.log("Error in updateSenderAccessToken outer catch", "Integrations.java", "updateSenderAccessToken", t, Logger.CRITICAL, (String) updData.get(0));
	        updateResult = -1;
	    } finally {
	        updQry = null;
	        params = null;
	        paramTypes = null;
	    }

		return updateResult;
	}
	public int insertSenderAccessToken(ArrayList insData) {
    ArrayList<Object> params = new ArrayList<Object>();
    ArrayList<Integer> paramTypes = new ArrayList<Integer>();
    StringBuffer insQry = new StringBuffer();
    int insertResult = -1;

	    try {
	        insQry.append(" INSERT INTO swiftGPIToken ( ");
	        insQry.append("     groupId, ");                           // 0
	        insQry.append("     userId, ");                            // 1
	        insQry.append("     loginId, ");                           // 2 
	        insQry.append("     rgtn, ");                              // 3 
	        insQry.append("     auAccessToken, ");                     // 4
	        insQry.append("     auAccessTokenValidTill, ");            // 5 - calculated
	        insQry.append("     auRefreshToken, ");                    // 6
	        insQry.append("     auRefreshTokenValidTill, ");           // 7 - calculated
	        insQry.append("     updatedBy, ");                         // 8
	        insQry.append("     createdDate, ");                       // handled by GETDATE()
	        insQry.append("     updatedDate ");                        // handled by GETDATE()
	        insQry.append(" ) VALUES ( ");
	        insQry.append("     ?, ?, ?, ?, ?, ");                    // groupId, userId, loginId, rgtn, auAccessToken (0-4)
	        
	        if ("ORACLE".equals(SQLRepository.getDatabaseType((String) insData.get(0)))) {
	            insQry.append("     (localtimestamp + INTERVAL '");
	            insQry.append((String) insData.get(5));                // expires_in seconds
	            insQry.append("' SECOND), ");
	        }
	        else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String) insData.get(0)))) {
	            insQry.append("     (CURRENT_TIMESTAMP + INTERVAL '");
	            insQry.append((String) insData.get(5));
	            insQry.append(" second'), ");
	        }
	        else {
	            insQry.append("     DATEADD(SECOND, ");
	            insQry.append(Integer.parseInt((String) insData.get(5)));
	            insQry.append(", GETDATE()), ");
	        }

	        insQry.append("     ?, ");                                // auRefreshToken (6)

	   
	        if ("ORACLE".equals(SQLRepository.getDatabaseType((String) insData.get(0)))) {
	            insQry.append("     (localtimestamp + INTERVAL '");
	            insQry.append((String) insData.get(7));                // refresh_token_expires_in seconds
	            insQry.append("' SECOND), ");
	        }
	        else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String) insData.get(0)))) {
	            insQry.append("     (CURRENT_TIMESTAMP + INTERVAL '");
	            insQry.append((String) insData.get(7));
	            insQry.append(" second'), ");
	        }
	        else {
	            insQry.append("     DATEADD(SECOND, ");
	            insQry.append(Integer.parseInt((String) insData.get(7)));
	            insQry.append(", GETDATE()), ");
	        }

	    
	        if ("ORACLE".equals(SQLRepository.getDatabaseType((String) insData.get(0)))) {
	            insQry.append("     ?, localtimestamp, localtimestamp ");
	        }
	        else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String) insData.get(0)))) {
	            insQry.append("     ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP ");
	        }
	        else {
	            insQry.append("     ?, GETDATE(), GETDATE() ");
	        }

	        insQry.append(" ) ");


	        params.add((String)insData.get(0));  // groupId (0)
	        paramTypes.add(0);
	        params.add((String)insData.get(1));  // userId (1)
	        paramTypes.add(0);
	        params.add((String)insData.get(2));  // loginId (2) 
	        paramTypes.add(0);
	        params.add((String)insData.get(3));  // rgtn (3) 
	        paramTypes.add(0);
	        params.add((String)insData.get(4));  // auAccessToken (4)
	        paramTypes.add(0);
	                
	        params.add((String)insData.get(6));  // auRefreshToken (6)
	        paramTypes.add(0);
	    
	        
	        params.add((String)insData.get(1));  // updatedBy (userId)
	        paramTypes.add(0);

        try {
            if ("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
                insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String[] { "TXNID" });
            else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "TXNID" });
			else
                insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
        } catch (Throwable t) {
            insertResult = -1;
            Logger.log("Error in insertSenderAccessToken inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)insData.get(0));
        }
    } catch (Throwable t) {
        Logger.log("Error in insertSenderAccessToken", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)insData.get(0));
        insertResult = -1;
    } finally {
        insQry = null;
        params = null;
        paramTypes = null;
    }
    return insertResult;
}
	
	public boolean doesTokenExist(String groupId, String userId)
{
    ArrayList<Object> params       = new ArrayList<Object>();
    ArrayList<Integer> paramTypes  = new ArrayList<Integer>();
    ArrayList recordData           = new ArrayList();
    boolean tokenExists            = false;

    StringBuffer selectRecordQry;
    
    try
    {
        selectRecordQry = new StringBuffer("SELECT COUNT(*) as cnt FROM swiftGPIToken WHERE groupId = ? AND userId = ?");
        
        params.add(groupId);
        paramTypes.add(0);
        
        params.add(userId);
        paramTypes.add(0);
        
        
        recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
        
        if (recordData != null && recordData.size() > 0)
        {
            String countStr = ((String[])recordData.get(0))[0];
            int count = Integer.parseInt(countStr);
            tokenExists = (count > 0);  
        }
    }
    catch (Throwable t)
    {
        Logger.log("Error in doesTokenExist", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
        tokenExists = false;  // Default to false on error
    }
    finally
    {
        params           = null;
        paramTypes       = null;
        recordData       = null;
        selectRecordQry  = null;
    }
    
    return tokenExists;
}
	


	public String sendToFircoIndia(String groupId, String rgtn)
	{

		FircosoftIndiaContinuityWrite fircosoftIndiaCW = new FircosoftIndiaContinuityWrite();
		ArrayList rgtnKycList = new ArrayList();
		HashMap<String, String> rgtnKycStatusMap = new HashMap<String, String>();
		String sendType = "POST",apiResponse="";
		try 
		{
			rgtnKycList = fircosoftIndiaCW.getRgtnListForKYC(groupId, rgtn, "POST");
		} 
		catch (Throwable t) 
		{
			Logger.log("Error while calling getTransactionDtl for groupId :" + groupId + ":","Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
		}

		if (null != rgtnKycList && rgtnKycList.size() > 0)
		{
			com.api.remitGuru.component.util.Integrations integrations = new com.api.remitGuru.component.util.Integrations();
			try 
			{
				for (int i = 0; i < rgtnKycList.size(); i++) 
				{
					String temp[] = (String[]) rgtnKycList.get(i);

					String statusCode = "", userId = "";
					String  apiStatus = "", toStatusCode = "";

					rgtn = temp[1] == null ? "" : temp[1];
					statusCode = temp[2] == null ? "" : temp[2];
					userId = temp[31] == null ? "" : temp[31];

					rgtnKycStatusMap.put(rgtn, statusCode);

					Logger.log("Started send to FircoSoftIndia_Continuity for grpId:" + groupId + ": rgtn :" + rgtn + ": statusCode :" + statusCode + ":"+"userId :" + userId +":","Integrations.jsp", "Integrations", null,Logger.INFO, groupId);
					try 
					{
						apiResponse = integrations.FircosoftIndiaContinutyIntegration(temp, "R"); // intgCntrl.

						Logger.log("INSIDE send to FircoSoftIndia_Continuity for grpId:" + groupId + ": rgtn :" + rgtn+ ": statusCode :" + statusCode + ":"+"userId :" + userId +":","Integrations.jsp", "Integrations", null,Logger.INFO, groupId);

						if (null != apiResponse && !"".equals(apiResponse))
						{
							if ("SUCCESS".equals(apiResponse)) 
							{

								if ("PRE".equals(sendType)) 
								{
									apiStatus = "S";
									toStatusCode = "140";
								} else {
									apiStatus = "S";
									toStatusCode = "160";
								}
							} else {
								apiStatus = "F";
							}
						} 
						else 
						{
							apiStatus = "F";
						}
					} 
					catch (Throwable t)
					{
						Logger.log("ERROR: Could Not Get FircosoftIndiaContinutyIntegration() : ","Integrations.jsp", "Integrations", t,Logger.CRITICAL);
					}
					rgtnKycStatusMap.put(rgtn, apiStatus + " ~  " + toStatusCode);

					int txnStatusUpdResult = -1;

					if (!"".equals(toStatusCode)) 
					{
						try 
						{
							ArrayList txnInfo = new ArrayList();
							txnInfo.add(groupId);
							txnInfo.add(rgtn);
							txnInfo.add(toStatusCode);
							txnInfo.add("-7");
							txnInfo.add("-33");
							txnInfo.add(statusCode);// from statusCode

							txnStatusUpdResult = fircosoftIndiaCW.updateTransactionStatus(txnInfo);
						}
						catch (Throwable t) 
						{
							Logger.log("Error while updating deal utilization txn status for rgtn :" + rgtn + ":","Integrations.java", "Integrations", t,Logger.CRITICAL);
						}
						Logger.log("Transaction Status update result for rgtn :" + rgtn + ": groupId :" + groupId+ ": txnStatusUpdResult :" + txnStatusUpdResult + ":","Integrations.java", "Integrations", null,Logger.INFO);
					} else
						Logger.logEvent(groupId, userId, "", rgtn, statusCode, "Processing",
								"Next Step: Firco Continuty post failed");

					rgtnKycStatusMap.put(rgtn, apiStatus + " ~  " + toStatusCode + " ~ " + txnStatusUpdResult);
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Error while sending data for risk clearance to Fircosoft for groupId :" + groupId + ":","Integrations.jsp", "Integrations", t,Logger.CRITICAL, groupId);
			}
		}

		return apiResponse;
	}
	
	public int insertBranchLocatorTxnDetails(ArrayList insData) {
	    ArrayList<Object> params = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	    StringBuffer insQry = new StringBuffer();
	    int insertResult = -1;

	    try {
	        insQry.append(" INSERT INTO txnAUBankApiDtls ( ");
	        insQry.append("     groupId, ");              // 0
	        insQry.append("     userId, ");               // 1
	        insQry.append("     requestType, ");          // 2
	        insQry.append("     apiRequest, ");          // 3	       
	        insQry.append("     createdBy, ");            // 4
	        insQry.append("     createdDate ");           // handled by GETDATE()
	        insQry.append(" ) VALUES ( ");
	        insQry.append("     ?, ?, ?, ?, ?, ");     // All 6 parameters
	        
	        if ("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0)))) {
	            insQry.append("     localtimestamp ");
	        } else {
	            insQry.append("     GETDATE() ");
	        }
	        
	        insQry.append(" ) ");

	        // Add parameters
	        params.add((String)insData.get(0));  // groupid
	        paramTypes.add(0);
	        params.add((String)insData.get(1));  // userid
	        paramTypes.add(0);
	        params.add((String)insData.get(2));  // requesttype
	        paramTypes.add(0);
	        params.add((String)insData.get(3));  // apiRequest
	        paramTypes.add(0);
	        params.add((String)insData.get(4));  // createdby
	        paramTypes.add(0);

	        try {
	            if ("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
	                insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String[] { "txnId" });
	            else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "txnId" });
				else
	                insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
	                
	            Logger.log("Branch Locator transaction inserted successfully - txnId: " + insertResult, "IntegrationsController.java", "insertBranchLocatorTxnDetails", null, Logger.INFO, (String)insData.get(0));
	                
	        } catch (Throwable t) {
	            insertResult = -1;
	            Logger.log("Error in insertBranchLocatorTxnDetails inner catch", "IntegrationsController.java", "insertBranchLocatorTxnDetails", t, Logger.CRITICAL, (String)insData.get(0));
	        }
	    } catch (Throwable t) {
	        Logger.log("Error in insertBranchLocatorTxnDetails", "IntegrationsController.java", "insertBranchLocatorTxnDetails", t, Logger.CRITICAL, (String)insData.get(0));
	        insertResult = -1;
	    } finally {
	        insQry = null;
	        params = null;
	        paramTypes = null;
	    }
	    return insertResult;
	}
	
	public int updateBranchLocatorTxnDetails(ArrayList updData) {
	    ArrayList<Object> params = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes = new ArrayList<Integer>();
	    StringBuffer updQry = new StringBuffer();
	    int updateResult = -1;

	    try {
	        updQry.append(" UPDATE txnAUBankApiDtls SET ");
	        updQry.append("     apiResponse = ?, ");           // 2
	        updQry.append("     apiStatus = ?, ");         // 3
	               
	        if ("ORACLE".equals(SQLRepository.getDatabaseType((String)updData.get(0)))) {
	            updQry.append("     updatedDate = localtimestamp ");
	        } else {
	            updQry.append("     updatedDate = GETDATE() ");
	        }
	        
	        updQry.append(" WHERE groupId = ? ");               // 0
	        updQry.append(" AND txnId = ? ");                   // 1

	        // Add parameters in order
	        params.add((String)updData.get(2));  // apiResponse
	        paramTypes.add(0);
	        params.add((String)updData.get(3));  // apiStatus
	        paramTypes.add(0);        
	        params.add((String)updData.get(0));  // WHERE group_id
	        paramTypes.add(0);
	        params.add((String)updData.get(1));  // WHERE txn_id
	        paramTypes.add(0);

	        try {
	            updateResult = repository.executeQuery(updQry, params, paramTypes, (String)updData.get(0));
	            
	            Logger.log("Branch Locator transaction updated successfully - txnId: " + updData.get(1) + ", rows: " + updateResult, "IntegrationsController.java", "updateBranchLocatorTxnDetails", null, Logger.INFO, (String)updData.get(0));
	                
	        } catch (Throwable t) {
	            updateResult = -1;
	            Logger.log("Error in updateBranchLocatorTxnDetails inner catch", "IntegrationsController.java", "updateBranchLocatorTxnDetails", t, Logger.CRITICAL, (String)updData.get(0));
	        }
	    } catch (Throwable t) {
	        Logger.log("Error in updateBranchLocatorTxnDetails", "IntegrationsController.java", "updateBranchLocatorTxnDetails", t, Logger.CRITICAL, (String)updData.get(0));
	        updateResult = -1;
	    } finally {
	        updQry = null;
	        params = null;
	        paramTypes = null;
	    }
	    return updateResult;
	}
	
	public int insertMCBIbanAccountValidation(ArrayList paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO mcbIbanAccValidatonReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			accountType,					");//4	
			insQry.append("			accountValue,					");//5	
			insQry.append("			apiMethodType,					");// 6
			insQry.append("			apiURL,							");// 7
			insQry.append("			createdBy,						");//8
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//accountType 4
			insQry.append("		      ?,							");//accountValue 5
			insQry.append("		      ?,							");//apiMethodtype 6
			insQry.append("		      ?,							");//apiurl      7
			insQry.append("		      ?,							");//createdBy	8
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?)							");//createdUlId 9
		
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //accountType 4
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //accountValue 5
			paramTypes.add(0);		
			params.add((String)paymentData.get(6)); //apiMethodtype 6
			paramTypes.add(0);	
			params.add((String)paymentData.get(7)); //apiurl      7
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "APIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "apiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBIbanAccountValidation inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)paymentData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBIbanAccountValidation", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateMCBIbanAccountValidation(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	mcbIbanAccValidatonReqResDtls  SET		 ");
				updQry.append("			apiResponse			= ? ,		     ");//3							
				updQry.append("			apiStatus				= ? ,		 ");//4
				updQry.append("			errorDescription				= ? ,");//5		
				updQry.append("			errorCode				= ? ,		 ");//6	
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//1
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	apiId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				
				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//errordescription
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//errorcode
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//apiIdB
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBIbanAccountValidation", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBIbanAccountValidation", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int insertMCBCancelPayment(ArrayList paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO mcbCancelPaymentReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			paymentId,					     ");//4		
			insQry.append("			apiMethodType,					");// 5
			insQry.append("			apiURL,							");// 6
			insQry.append("			createdBy,						");//7
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//8	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//paymentId 4
			insQry.append("		      ?,							");//apiMethodType 5
			insQry.append("		      ?,							");//apiURL 6
			insQry.append("		      ?,							");//createdBy   7
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?)							");//createdUlId 8
		
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //paymentId
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //apiMethod
			paramTypes.add(0);		
			params.add((String)paymentData.get(6)); //apiURL
			paramTypes.add(0);	
			params.add((String)paymentData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "APIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "apiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBCancelPayment inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)paymentData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBCancelPayment", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateMCBCancelPayment(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	mcbCancelPaymentReqResDtls  SET		 ");
				updQry.append("			apiResponse			    = ? ,		     ");//3							
				updQry.append("			apiStatus				= ? ,		 ");//4
				updQry.append("			errorDescription	= ? ,             ");//5		
				updQry.append("			errorCode				= ? ,		 ");//6	
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//1
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	apiId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				
				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//errordescription
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//errorcode
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//apiIdB
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBCancelPayment", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBCancelPayment", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int insertMCBEndPointGuide(ArrayList paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO mcbEndPointGuideReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			paymentType,			     	 ");//4	
			insQry.append("			recvCountry,			        ");//5
			insQry.append("			recvCurrency,				     ");//6	
			insQry.append("			recvPayInstr,				     ");//7	
			insQry.append("			apiMethodType,					");// 8
			insQry.append("			apiURL,							");// 9
			insQry.append("			createdBy,						");//10
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//11
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//paymentType 4
			insQry.append("		      ?,							");//recvCountry 5
			insQry.append("		      ?,							");//recvCurrency 6
			insQry.append("		      ?,							");//destPayInstr 7
			insQry.append("		      ?,							");//apiMethodType 8
			insQry.append("		      ?,							");//apiURL 9
			insQry.append("		      ?,							");//createdBy   10
			insQry.append("		 " + currentdatetime +" ,	");//createdDate 
			insQry.append("		      ?)							");//createdUlId 11
		
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //paymentType
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //recvCountry
			paramTypes.add(0);		
			params.add((String)paymentData.get(6)); //recvCurrency
			paramTypes.add(0);	
			params.add((String)paymentData.get(7)); //destPayInstr
			paramTypes.add(0);
			params.add((String)paymentData.get(8)); //apiMethodType
			paramTypes.add(0);
			params.add((String)paymentData.get(9)); //apiURL
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "APIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "apiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBEndPointGuide inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)paymentData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBEndPointGuide", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateMCBEndPointGuide(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	mcbEndPointGuideReqResDtls  SET		 ");
				updQry.append("			apiResponse			    = ? ,		     ");//3							
				updQry.append("			apiStatus				= ? ,		 ");//4
				updQry.append("			errorDescription	= ? ,             ");//5		
				updQry.append("			errorCode				= ? ,		 ");//6	
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//1
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	apiId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//errordescription
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//errorcode
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//apiIdB
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBEndPointGuide", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBEndPointGuide", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int insertMCBIbanGeneration(ArrayList paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO mcbIbanGenerationReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,					    ");//4
			insQry.append("			accountUriType,					");//5		
			insQry.append("			accountUriValue,				");//6
			insQry.append("			country,						");//7
			insQry.append("			branchCode,						");//8
			insQry.append("			accountNo,						");//9
			insQry.append("			apiMethodType,					");//10
			insQry.append("			apiURL,							");//11
			insQry.append("			createdBy,						");//12
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//13	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//status	 4
			insQry.append("		      ?,							");//accountUriType 5
			insQry.append("		      ?,							");//accountUriValue 6
			insQry.append("		      ?,							");//country 7
			insQry.append("		      ?,							");//branchCode 8
			insQry.append("		      ?,							");//accountNo 9
			insQry.append("		      ?,							");//apiMethodtype 10
			insQry.append("		      ?,							");//apiurl      11
			insQry.append("		      ?,							");//createdBy	12
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 13
		
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //status
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //accountUriType
			paramTypes.add(0);		
			params.add((String)paymentData.get(6)); //accountUriValue
			paramTypes.add(0);	
			params.add((String)paymentData.get(7)); //country
			paramTypes.add(0);
			params.add((String)paymentData.get(8)); //branchCode
			paramTypes.add(0);
			params.add((String)paymentData.get(9)); //accountNo
			paramTypes.add(0);
			params.add((String)paymentData.get(10)); //apiMethodtype
			paramTypes.add(0);
			params.add((String)paymentData.get(11)); //apiurl
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "APIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "apiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBIbanGeneration inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)paymentData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBIbanGeneration", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateMCBIbanGeneration(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	mcbIbanGenerationReqResDtls  SET		 ");
				updQry.append("			apiResponse			= ? ,		     ");//3							
				updQry.append("			apiStatus				= ? ,		 ");//4
				updQry.append("			errorDescription				= ? ,");//5		
				updQry.append("			errorCode				= ? ,		 ");//6	
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//1
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	apiId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				
				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//errordescription
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//errorcode
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//apiIdB
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBIbanGeneration", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBIbanGeneration", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int insertMCBAccountStatusVerify(ArrayList paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO mcbAccountVerifyReqResDtls ( ");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,					    ");//4
			insQry.append("			requestType,					");//5
			insQry.append("			accountUriType,					");//6		
			insQry.append("			accountUriValue,				");//7
			insQry.append("			fullName,						");//8
			insQry.append("			bicUriValue,					");//9
			insQry.append("			bicUriType,						");//10
			insQry.append("			apiMethodType,					");//11
			insQry.append("			apiURL,							");//12
			insQry.append("			createdBy,						");//13
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//14	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//status	 4
			insQry.append("		      ?,							");//requestType	 5
			insQry.append("		      ?,							");//accountUriType 6
			insQry.append("		      ?,							");//accountUriValue 7
			insQry.append("		      ?,							");//firstName 8
			insQry.append("		      ?,							");//bicUriValue 9
			insQry.append("		      ?,							");//bicUriType      10
			insQry.append("		      ?,							");//apiMethodType	11
			insQry.append("		      ?,							");//apiURL      12
			insQry.append("		      ?,							");//createdBy	13
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 14
		
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //status
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //requestType
			paramTypes.add(0);		
			params.add((String)paymentData.get(6)); //accountUriType
			paramTypes.add(0);	
			params.add((String)paymentData.get(7)); //accountUriValue
			paramTypes.add(0);
			params.add((String)paymentData.get(8)); //firstName
			paramTypes.add(0);
			params.add((String)paymentData.get(9)); //bicUriValue
			paramTypes.add(0);
			params.add((String)paymentData.get(10)); //bicUriType
			paramTypes.add(0);
			params.add((String)paymentData.get(11)); //apiMethodType
			paramTypes.add(0);
			params.add((String)paymentData.get(12)); //apiURL
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "APIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "apiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBAccountStatusVerify inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)paymentData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBAccountStatusVerify", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateMCBAccountStatusVerify(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	mcbAccountVerifyReqResDtls  SET		 ");
				updQry.append("			apiResponse			= ? ,		     ");//3							
				updQry.append("			apiStatus			= ? ,		     ");//4
				updQry.append("			errorDescription	= ? ,            ");//5		
				updQry.append("			errorCode				= ? ,		 ");//6	
				updQry.append("			updatedBy			= ? ,		     ");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//1
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	apiId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				
				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//errordescription
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//errorcode
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//apiIdB
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBAccountStatusVerify", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBAccountStatusVerify", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int insertMCBCardEligibility(ArrayList paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO mcbCardEligibilityReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,					    ");//4
			insQry.append("			requestType,					");//5
			insQry.append("			accountUriType,					");//6		
			insQry.append("			accountUriValue,				");//7
			insQry.append("			apiMethodType,					");//8
			insQry.append("			apiURL,							");//9
			insQry.append("			createdBy,						");//10
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//11	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//status	 4
			insQry.append("		      ?,							");//requestType	5
			insQry.append("		      ?,							");//accountUriType 6
			insQry.append("		      ?,							");//accountUriValue 7
			insQry.append("		      ?,							");//apiMethodtype 8
			insQry.append("		      ?,							");//apiurl      9
			insQry.append("		      ?,							");//createdBy	10
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 11
		
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //status
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //requestType
			paramTypes.add(0);
			params.add((String)paymentData.get(6)); //accountUriType
			paramTypes.add(0);		
			params.add((String)paymentData.get(7)); //accountUriValue
			paramTypes.add(0);	
			params.add((String)paymentData.get(8)); //apiMethodtype
			paramTypes.add(0);
			params.add((String)paymentData.get(9)); //apiurl
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "APIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "apiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBCardEligibility inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)paymentData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBCardEligibility", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateMCBCardEligibility(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	mcbCardEligibilityReqResDtls  SET		 ");
				updQry.append("			apiResponse			= ? ,		     ");//3							
				updQry.append("			apiStatus				= ? ,		 ");//4
				updQry.append("			errorDescription				= ? ,");//5		
				updQry.append("			errorCode				= ? ,		 ");//6	
				updQry.append("			updatedBy			= ? ,		");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//1
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	apiId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				
				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//errordescription
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//errorcode
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//apiIdB
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBCardEligibility", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBCardEligibility", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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

	
	public int insertFlinksAuthorizeApiReqResData(ArrayList<String> authorizeData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)authorizeData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO FlinksAuthorizeApiReqRes (	");
			insQry.append("			groupId,						");//0
			insQry.append("			apiRequest,						");//1
			insQry.append("			apiStatus,						");//2		
			insQry.append("			createdBy,						");//3
			insQry.append("			createdDate,					");//4
			insQry.append("			createdUlId  					");//5
			insQry.append("		)	VALUES	(						");		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//apiRequest	1
			insQry.append("		      ?,			    			");//apiStatus	2			
			insQry.append("		      ?,							");//createdBy	 3
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 4 
			insQry.append("		      ?		)						");//createdUlId 5
			
			params.add((String)authorizeData.get(0)); //groupId
			paramTypes.add(0);			
			params.add((String)authorizeData.get(2)); //apiRequestBody
			paramTypes.add(0);
			params.add((String)authorizeData.get(1)); //apiStatus
			paramTypes.add(0);
			params.add((String)authorizeData.get(3)); //userId
			paramTypes.add(0);
			params.add((String)authorizeData.get(4)); //createdUlId
			paramTypes.add(0);
		
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)authorizeData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)authorizeData.get(0), new String [] { "flAuId" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)authorizeData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertFlinksAuthorizeApiReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)authorizeData.get(0));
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

	public int updateFlinksAuthorizeApiReqResData(ArrayList<String> authorizeData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
				
		try
		{			
			updQry.append(" UPDATE  FlinksAuthorizeApiReqRes  SET           	 ");
	        updQry.append("         access_token    = ? ,       				 ");    
	        updQry.append("         apiStatus  		= ? ,      					 "); 
	        updQry.append("         apiResponse  	= ? ,      					 "); 
	        updQry.append("         updatedBy       = ? ,       				 "); 
	        updQry.append("         updatedDate     = GETDATE(), 				 ");
	        updQry.append("         updatedUlId     = ? 				 		 ");
	        updQry.append(" WHERE   groupId         = ?	      				 	 "); 
	        updQry.append("     AND flAuId          = ?         				 "); 

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				params.add((String)authorizeData.get(5)); // access_token
				paramTypes.add(0);				
				params.add((String)authorizeData.get(4)); // status
				paramTypes.add(0);
				params.add((String)authorizeData.get(3)); // res
				paramTypes.add(0);
				params.add((String)authorizeData.get(1)); // userId
				paramTypes.add(0);
				params.add((String)authorizeData.get(6)); // updatedUlId
				paramTypes.add(0);
				params.add((String)authorizeData.get(0)); // groupId
				paramTypes.add(0);
				params.add((String)authorizeData.get(2)); // insertResult
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)authorizeData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateFlinksAuthorizeApiReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)authorizeData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFlinksAuthorizeApiReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)authorizeData.get(0));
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

	public int insertFlinksReqResData(ArrayList<String> sessionDtls)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)sessionDtls.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO FlinksSessionApiReqResDtls (		");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			referenceId,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,						");//4
			insQry.append("			createdBy,						");
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId 					");//5		
			insQry.append("		)	VALUES	(						");//		
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//referenceId2
			insQry.append("		      ?,			    			");//3apiRequest
			insQry.append("		      ?,			    			");//4apiStatus
			insQry.append("		      '-7',							");//createdBy
			insQry.append("		 " + currentdatetime +" ,			");//createdDate
			insQry.append("		      ?				)				");//createdUlId5

			params.add((String)sessionDtls.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)sessionDtls.get(1)); //userId
			paramTypes.add(0);
			params.add((String)sessionDtls.get(2)); //referenceId
			paramTypes.add(0);
			params.add((String)sessionDtls.get(3)); 
			paramTypes.add(0);
			params.add((String)sessionDtls.get(4)); 
			paramTypes.add(0);
			params.add((String)sessionDtls.get(5));//ulID 
			paramTypes.add(0);
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)sessionDtls.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)sessionDtls.get(0), new String [] { "flId" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)sessionDtls.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertFlinksReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)sessionDtls.get(0));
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
	
	public int updateFlinksReqResData(ArrayList sessionDtls)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)sessionDtls.get(0));
		
		try
		{
			updQry.append(" UPDATE	FlinksSessionApiReqResDtls  SET	");
			updQry.append("			apiResponse			= ? ,		");//3
			updQry.append("			apiStatus			= ? ,		");//4
			updQry.append("			sessionId			= ? ,		");//5
			updQry.append("			referenceId			= ? ,		");//6
			updQry.append("			updatedBy			= '-7' ,	");
			updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
			updQry.append("			updatedUlId			= ? 		");//7
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	userId				= ? 	    ");//1
			updQry.append(" 	AND	flId				= ? 		");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)sessionDtls.get(3));//apiResponse
			paramTypes.add(0);
			params.add((String)sessionDtls.get(4));//apiStatus
			paramTypes.add(0);
			params.add((String)sessionDtls.get(5));//sessionId
			paramTypes.add(0);
			params.add((String)sessionDtls.get(6));//referenceId
			paramTypes.add(0);
			params.add((String)sessionDtls.get(7));//updatedUlId
			paramTypes.add(0);
			params.add((String)sessionDtls.get(0));//groupId
			paramTypes.add(0);
			params.add((String)sessionDtls.get(1));//userId
			paramTypes.add(0);
			params.add((String)sessionDtls.get(2));//flId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)sessionDtls.get(0));
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFlinksReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)sessionDtls.get(0));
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
	
	public int updateFlinksSessionStatusReqResData(ArrayList<String> tranStatusData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		try
		{
			updQry.append(" UPDATE  FlinksSessionApiReqResDtls  SET   ");
			updQry.append("         GetSessionApiResponse  	= ? ,   "); //3
			updQry.append("         sessionapiStatus 		= ? ,   "); //4
	        updQry.append("         sessionId				= ? ,   "); //5
	        updQry.append("         referenceId      		= ? ,   "); //6
	        updQry.append("         sessionStatus      	 	= ? ,   ");//7
	        updQry.append("         sessionStatusDetails	 = ? ,  ");//8
	        updQry.append("         updatedBy       = ? ,       	"); 
	        updQry.append("         updatedDate     = GETDATE(), 	");
	        updQry.append("         updatedUlId     = ? 			");//9
	        updQry.append(" WHERE   groupId         = ?	      	 	");//0 
	        updQry.append(" AND 	userId          = ?         	");//1
	        updQry.append(" AND 	flId          = ?         		");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)tranStatusData.get(3)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(4)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(5)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(6)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(7)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(8)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(1)); //updatedBy
				paramTypes.add(0);
				params.add((String)tranStatusData.get(9));//ulId 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(0)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(1)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(2)); 
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)tranStatusData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateFlinksSessionStatusReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)tranStatusData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFlinksSessionStatusReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)tranStatusData.get(0));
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
	
	public int updateFlinksSessionResponse(ArrayList<String> txnData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		try
		{
			updQry.append(" UPDATE  FlinksSessionApiReqResDtls  SET  ");
	        updQry.append("         sessionId				= ? ,    "); //3
	        updQry.append("         referenceId      		= ? ,    "); //4
	        updQry.append("         sessionStatus      		= ? ,    ");//5
	        updQry.append("         sessionStatusDetails 	= ? ,    ");//6
	        updQry.append("         GetSessionApiResponse  	= ? ,    "); //7
	        updQry.append("         rgtn  					= ? ,    "); //8
	        updQry.append("         updatedBy       = ? ,       	 ");
	        updQry.append("         updatedDate     = GETDATE(),     ");
	        updQry.append("         updatedUlId     = ? 			 ");//9
	        updQry.append(" WHERE   groupId         = ?	      		 ");//0 
	        updQry.append(" AND 	userId          = ?              ");//1
	        updQry.append(" AND 	flId            = ?         	 ");//2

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
					Logger.log("Error in updateFlinksSessionResponse", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFlinksSessionResponse", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnData.get(0));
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

	public boolean ssoTokenExist(String groupId, String userId, String token)
	{
	    ArrayList<Object> params       = new ArrayList<Object>();
	    ArrayList<Integer> paramTypes  = new ArrayList<Integer>();
	    ArrayList recordData           = new ArrayList();
	    boolean tokenExists            = false;
	
	    StringBuffer selectRecordQry;
	    
	    try
	    {
	        selectRecordQry = new StringBuffer("SELECT token FROM AUTokenDetails WHERE groupId = ? AND userId = ? AND token = ? and status='A'");
	        
	        params.add(groupId);
	        paramTypes.add(0);
	        
	        params.add(userId);
	        paramTypes.add(0);
	        
	        params.add(token);
	        paramTypes.add(0);
	        
	        
	        recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
	        
	        if (recordData != null && recordData.size() > 0)
	        {
	            tokenExists = true;  
	        }
	    }
	    catch (Throwable t)
	    {
	        Logger.log("Error in ssoTokenExist", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
	        tokenExists = false;  // Default to false on error
	    }
	    finally
	    {
	        params           = null;
	        paramTypes       = null;
	        recordData       = null;
	        selectRecordQry  = null;
	    }
	    
	    return tokenExists;
	}
	
	public int updateStatus(String groupId, String userId) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		try
		{
			updQry.append(" UPDATE  AUTokenDetails  SET       	 ");
	        updQry.append("         status				= 'C' ,       				 "); 
	        updQry.append("         updatedDate     = GETDATE() 				 		 ");
	        updQry.append(" WHERE   groupId         = ?	      				 	 		 "); 
	        updQry.append("     AND userId          = ?         				 		 ");
	        updQry.append("     AND status          = 'A'         				 		 ");

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add(groupId); 
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateStatus", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateStatus", "Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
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
	
	public int insertGlobalPayCardData(ArrayList txnata)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnata.get(0));
		
		try
		{		
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();	
			
			insQry.append(" INSERT INTO GlobalPayCardReqResDtls (	");
			insQry.append("			groupId,						");
			insQry.append("			userId,							");
			insQry.append("			rgtn,							");
			insQry.append("			order_id,						");
			insQry.append("			currency,						");
			insQry.append("			amount,							");
			insQry.append("			cardNo,							");
			insQry.append("			expiryDate,						");
			insQry.append("			cardHolderName,					");
			insQry.append("			cardType,						");
			insQry.append("			apiRequest,						");
			insQry.append("			createdBy,						");
			insQry.append("			createdUlId,					");
			insQry.append("			createdDate  )	VALUES	(		");	
			insQry.append("		    ?,?,?,?,?,?,?,?,?,?,?,?,?,");
			insQry.append("		 " + currentdatetime +" )	");//createdDate
			
			params.add((String)txnata.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)txnata.get(1)); //userId
			paramTypes.add(0);
			params.add((String)txnata.get(2)); //rgtn
			paramTypes.add(0);
			params.add((String)txnata.get(3)); //order_id
			paramTypes.add(0);
			params.add((String)txnata.get(4)); //currency
			paramTypes.add(0);
			params.add((String)txnata.get(5)); //amount
			paramTypes.add(0);
			params.add(((String)txnata.get(6)).replaceAll(".","*")); //cardNo
			paramTypes.add(0);
			params.add((String)txnata.get(7)); //expiryDate
			paramTypes.add(0);
			params.add(((String)txnata.get(8)).replaceAll(".","*")); //cardHolderName
			paramTypes.add(0);
			params.add((String)txnata.get(9)); //cardType
			paramTypes.add(0);
			params.add((String)txnata.get(10)); //reqbody
			paramTypes.add(0);
			params.add((String)txnata.get(1)); //userid
			paramTypes.add(0);
			params.add((String)txnata.get(11)); //ulId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnata.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)txnata.get(0), new String [] { "GPRID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnata.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)txnata.get(0), new String [] { "GPRID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)txnata.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertGlobalPayRefundData inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)txnata.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGlobalPayRefundData outer catch", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnata.get(0));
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
	
	public int updateGlobalPayCardData(ArrayList txnata)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnata.get(0));
		
		try
		{
				updQry.append(" UPDATE	GlobalPayCardReqResDtls SET		");
				updQry.append("			apiResponse			= ? ,		");						
				updQry.append("			status				= ? ,		");
				updQry.append("			updatedBy			= ? ,		");
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			= ? 		");
				updQry.append(" WHERE	groupId				= ? 		");
				updQry.append(" 	AND	userId				= ? 	    ");
				updQry.append(" 	AND	gpId				= ? 	    ");

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)txnata.get(3));
				paramTypes.add(0);
				params.add((String)txnata.get(4));
				paramTypes.add(0);
				params.add((String)txnata.get(5));
				paramTypes.add(0);
				params.add((String)txnata.get(6));
				paramTypes.add(0);
				params.add((String)txnata.get(0));
				paramTypes.add(0);
				params.add((String)txnata.get(1));
				paramTypes.add(0);
				params.add((String)txnata.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnata.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateGlobalPayRefundData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnata.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateGlobalPayRefundData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)txnata.get(0));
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
	
	public int insertMCBRfiDownloadDoc(ArrayList paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO mcbRfiDownloadDocReqResDtls ( ");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,					    ");//4
			insQry.append("			documentId,						");//5
			insQry.append("			apiMethodType,					");//6
			insQry.append("			apiURL,							");//7
			insQry.append("			createdBy,						");//8
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//status	 4
			insQry.append("		      ?,							");//documentId	 5
			insQry.append("		      ?,							");//apiMethodType	6
			insQry.append("		      ?,							");//apiURL      7
			insQry.append("		      ?,							");//createdBy	8
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 9
		
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //status
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //documentId
			paramTypes.add(0);		
			params.add((String)paymentData.get(6)); //apiMethodType
			paramTypes.add(0);
			params.add((String)paymentData.get(7)); //apiURL
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "APIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "apiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBRfiDownloadDoc inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)paymentData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBRfiDownloadDoc", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateMCBRfiDownloadDoc(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	mcbRfiDownloadDocReqResDtls  SET		 ");
				updQry.append("			apiResponse			= ? ,		     ");//3							
				updQry.append("			apiStatus			= ? ,		     ");//4
				updQry.append("			errorDescription	= ? ,            ");//5		
				updQry.append("			errorCode				= ? ,		 ");//6	
				updQry.append("			referenceId				= ? ,		 ");//7	
				updQry.append("			updatedBy			= ? ,		     ");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//1
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	apiId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				
				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//errordescription
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//errorcode
				paramTypes.add(0);
				params.add((String)mcbData.get(7));//referenceId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//apiIdB
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBRfiDownloadDoc", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBRfiDownloadDoc", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int insertMCBRfiUploadDoc(ArrayList paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO mcbRfiUploadDocReqResDtls ( ");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,					    ");//4
			insQry.append("			fileName,						");//5
			insQry.append("			apiMethodType,					");//6
			insQry.append("			apiURL,							");//7
			insQry.append("			createdBy,						");//8
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//status	 4
			insQry.append("		      ?,							");//fileName	 5
			insQry.append("		      ?,							");//apiMethodType	6
			insQry.append("		      ?,							");//apiURL      7
			insQry.append("		      ?,							");//createdBy	8
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 9
		
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //status
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //fileName
			paramTypes.add(0);
			params.add((String)paymentData.get(6)); //apiMethodType
			paramTypes.add(0);
			params.add((String)paymentData.get(7)); //apiURL
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "APIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "apiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBRfiUploadDoc inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)paymentData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBRfiUploadDoc", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateMCBRfiUploadDoc(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	mcbRfiUploadDocReqResDtls  SET		 ");
				updQry.append("			apiResponse			= ? ,		     ");//3							
				updQry.append("			apiStatus			= ? ,		     ");//4
				updQry.append("			errorDescription	= ? ,            ");//5		
				updQry.append("			errorCode				= ? ,		 ");//6	
				updQry.append("			documentId				= ? ,		 ");//7
				updQry.append("			referenceId				= ? ,		 ");//8	
				updQry.append("			updatedBy			= ? ,		     ");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//1
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	apiId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				
				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//errordescription
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//errorcode
				paramTypes.add(0);
				params.add((String)mcbData.get(7));//documentId
				paramTypes.add(0);
				params.add((String)mcbData.get(8));//referenceId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//apiIdB
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBRfiUploadDoc", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBRfiUploadDoc", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int insertMCBRfiRetrieveRequest(ArrayList paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO mcbRfiRetrieveRequestReqResDtls ( ");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,					    ");//4
			insQry.append("			requestId,						");//5
			insQry.append("			apiMethodType,					");//6
			insQry.append("			apiURL,							");//7
			insQry.append("			createdBy,						");//8
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//status	 4
			insQry.append("		      ?,							");//requestId	 5
			insQry.append("		      ?,							");//apiMethodType	6
			insQry.append("		      ?,							");//apiURL      7
			insQry.append("		      ?,							");//createdBy	8
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 9
		
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //status
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //reqId
			paramTypes.add(0);
			params.add((String)paymentData.get(6)); //apiMethodType
			paramTypes.add(0);
			params.add((String)paymentData.get(7)); //apiURL
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "APIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "apiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBRfiRetrieveRequest inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)paymentData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBRfiRetrieveRequest", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateMCBRfiRetrieveRequest(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	mcbRfiRetrieveRequestReqResDtls  SET	 ");
				updQry.append("			apiResponse			= ? ,		     ");//3							
				updQry.append("			apiStatus			= ? ,		     ");//4
				updQry.append("			errorDescription	= ? ,            ");//5	
				updQry.append("			requestStatus			= ? ,		 ");//6
				updQry.append("			requestInstruction		= ? ,		 ");//7	
				updQry.append("			updatedBy			= ? ,		     ");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//1
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	apiId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				
				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//errordescription
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//requestStatus
				paramTypes.add(0);
				params.add((String)mcbData.get(7));//requestInstruction
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//apiIdB
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBRfiRetrieveRequest", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBRfiRetrieveRequest", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int insertMCBRfiUpdateRequest(ArrayList paymentData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)paymentData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO mcbRfiUpdateRequestReqResDtls ( ");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,					    ");//4
			insQry.append("			fullName,						");//5
			insQry.append("			apiMethodType,					");//6
			insQry.append("			apiURL,							");//7
			insQry.append("			createdBy,						");//8
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiName 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//status	 4
			insQry.append("		      ?,							");//requestId	 5
			insQry.append("		      ?,							");//apiMethodType	6
			insQry.append("		      ?,							");//apiURL      7
			insQry.append("		      ?,							");//createdBy	8
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 9
		
			
			params.add((String)paymentData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)paymentData.get(2)); //apiName
			paramTypes.add(0);
			params.add((String)paymentData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)paymentData.get(4)); //status
			paramTypes.add(0);
			params.add((String)paymentData.get(5)); //fullName
			paramTypes.add(0);
			params.add((String)paymentData.get(6)); //apiMethodType
			paramTypes.add(0);
			params.add((String)paymentData.get(7)); //apiURL
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdBy
			paramTypes.add(0);
			params.add((String)paymentData.get(1)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "APIID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)paymentData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)paymentData.get(0), new String [] { "apiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)paymentData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMCBRfiUpdateRequest inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)paymentData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMCBRfiUpdateRequest", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)paymentData.get(0));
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
	
	public int updateMCBRfiUpdateRequest(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
				updQry.append(" UPDATE	mcbRfiUpdateRequestReqResDtls  SET	 ");
				updQry.append("			apiResponse			= ? ,		     ");//3							
				updQry.append("			apiStatus			= ? ,		     ");//4
				updQry.append("			errorDescription	= ? ,            ");//5		
				updQry.append("			errorCode				= ? ,		 ");//6	
				updQry.append("			updatedBy			= ? ,		     ");//1
				updQry.append("			updatedDate			=" + currentdatetime 	+ ",");
				updQry.append("			updatedUlId			=? 			");//1
				updQry.append(" WHERE	groupId				= ? 		");//0
				updQry.append(" 	AND	userId				= ? 	    ");//1
				updQry.append(" 	AND	apiId				= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				
				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//errordescription
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//errorcode
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//apiIdB
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateMCBRfiUpdateRequest", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMCBRfiUpdateRequest", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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


	  public int saveVerificationToken(ArrayList userData) {
        ArrayList<Object> params = new ArrayList<Object>();
        ArrayList<Integer> paramTypes = new ArrayList<Integer>();
        StringBuffer insQry = new StringBuffer();
        int insertResult = -1;
        
        String custName      = (String) userData.get(0);
        String mobileNumber  = (String) userData.get(1);
        String groupId       = (String) userData.get(2);
        String count         = (String) userData.get(3);
        String expiryMinutes = (String) userData.get(4);
        String securityCode  = (String) userData.get(5);
        
        Logger.log("Inside saveVerificationToken for mobile: " + mobileNumber, "MobileVerificationQuery.java", "saveVerificationToken", null, Logger.INFO, groupId);
        
        try {
            insQry.append(" INSERT INTO mobile_verification_tokens ( ");
            insQry.append("     cust_name, ");                // 1
            insQry.append("     mobile_number, ");            // 2
            insQry.append("     group_id, ");                 // 3
            insQry.append("     count, ");                    // 4
        	insQry.append("     security_code, ");
        	insQry.append("     attempt_count, ");
            insQry.append("     status, ");                   // 'PENDING'
            insQry.append("     expires_at, ");               // calculated
            insQry.append("     created_at ");                // handled by DB
            insQry.append(" ) VALUES ( ");
        	insQry.append("     ?, ?, ?, ?, ?, 0, 'PENDING', ");
            
            // Handle expires_at based on database type
            if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
                insQry.append("     (localtimestamp + INTERVAL '");
                insQry.append(expiryMinutes);
                insQry.append("' MINUTE), ");
            }
            else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
                insQry.append("     (CURRENT_TIMESTAMP + INTERVAL '");
                insQry.append(expiryMinutes);
                insQry.append(" minute'), ");
            }
            else {
                insQry.append("     DATEADD(MINUTE, ");
                insQry.append(Integer.parseInt(expiryMinutes));
                insQry.append(", GETDATE()), ");
            }
            
            // Handle created_at based on database type
            if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
                insQry.append("     localtimestamp ");
            }
            else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
                insQry.append("     CURRENT_TIMESTAMP ");
            }
            else {
                insQry.append("     GETDATE() ");
            }
            
            insQry.append(" ) ");
            
            // Add parameters
            params.add(custName);           // 1
            paramTypes.add(0);
            params.add(mobileNumber);       // 2
            paramTypes.add(0);
            params.add(groupId);            // 3
            paramTypes.add(0);
            params.add(count); // 4
            paramTypes.add(0);
            params.add(securityCode);  // 4
            paramTypes.add(0);
            
            Logger.log("saveVerificationToken query: " + insQry.toString(), "MobileVerificationQuery.java", "saveVerificationToken", null, Logger.INFO, groupId);
            
            try {
                // Use retrieveIdentityOracle for ORACLE, retrieveIdentity for SQL Server
                if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
                    insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "id" });
                else
                    insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
                    
                Logger.log("Token saved successfully with ID: " + insertResult, "MobileVerificationQuery.java", "saveVerificationToken", null, Logger.INFO, groupId);
                    
            } catch (Throwable t) {
                insertResult = -1;
                Logger.log("Error in saveVerificationToken inner catch", "MobileVerificationQuery.java", "saveVerificationToken", t, Logger.CRITICAL, groupId);
            }
            
        } catch (Throwable t) {
            Logger.log("Error in saveVerificationToken", "MobileVerificationQuery.java", "saveVerificationToken", t, Logger.CRITICAL, groupId);
            insertResult = -1;
        } finally {
            insQry = null;
            params = null;
            paramTypes = null;
        }
        
        return insertResult;
    }
    
        
        
        
            
            
            
            // Use getRepositoryItems for SELECT
            
            
        
    
    public ArrayList getLatestTokenByMobile(ArrayList userData) {
        ArrayList<Object> params = new ArrayList<Object>();
        ArrayList<Integer> paramTypes = new ArrayList<Integer>();
        ArrayList result = new ArrayList();
        StringBuffer query = new StringBuffer();
        
        String mobileNumber = (String) userData.get(0);
        String groupId = (String) userData.get(1);
        
        Logger.log("Inside getLatestTokenByMobile for mobile: " + mobileNumber, "MobileVerificationQuery.java", "getLatestTokenByMobile", null, Logger.INFO, groupId);
        
        try {
            query.append(" SELECT  ");
            query.append("        cust_name, ");
            query.append("        mobile_number, ");
            query.append("        group_id, ");
            query.append("        status, ");
            query.append("        created_at, ");
            query.append("        expires_at, ");
            query.append("        verified_at, ");
            query.append("        security_code, ");
            query.append("        attempt_count ");
            query.append(" FROM   mobile_verification_tokens ");
            query.append(" WHERE  mobile_number = ? ");
            query.append(" ORDER  BY created_at DESC ");
            
            if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
                query.append(" FETCH FIRST 1 ROWS ONLY ");
            else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
                query.append(" LIMIT 1 ");
            else
                query.append(" OFFSET 0 ROWS FETCH NEXT 1 ROWS ONLY ");
            
            params.add(mobileNumber);
            paramTypes.add(0);
            
            Logger.log("getLatestTokenByMobile query: " + query.toString(), "MobileVerificationQuery.java", "getLatestTokenByMobile", null, Logger.INFO, groupId);
            
            // Use getRepositoryItems for SELECT
            result = repository.getRepositoryItems(query, params, paramTypes, groupId);
            
            Logger.log("DB Result: " + result, "MobileVerificationQuery.java", "getLatestTokenByMobile", null, Logger.INFO, groupId);
            
        } catch (Throwable t) {
            Logger.log("Error in getLatestTokenByMobile", "MobileVerificationQuery.java", "getLatestTokenByMobile", t, Logger.CRITICAL, groupId);
        } finally {
            query = null;
            params = null;
            paramTypes = null;
        }
        
        return result;
    }
    
    public int updateTokenStatus(ArrayList userData) {
        ArrayList<Object> params = new ArrayList<Object>();
        ArrayList<Integer> paramTypes = new ArrayList<Integer>();
        int updateResult = -1;
        StringBuffer updQry = new StringBuffer();
        
        String mobileNumber = (String) userData.get(0);
        String status = (String) userData.get(1);
        String groupId = (String) userData.get(2);
        
        Logger.log("Inside updateTokenStatus for mobile: " + mobileNumber + " to status: " + status, "MobileVerificationQuery.java", "updateTokenStatus", null, Logger.INFO, groupId);
        
        try {
            updQry.append(" UPDATE mobile_verification_tokens ");
            updQry.append(" SET    status = ?, ");
            updQry.append("        verified_at = ");
            
            if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
                updQry.append(" localtimestamp ");
            }
            else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
                updQry.append(" CURRENT_TIMESTAMP ");
            }
            else {
                updQry.append(" GETDATE() ");
            }
            
            updQry.append(" WHERE  mobile_number = ? ");
            updQry.append(" AND    group_id      = ? ");
            updQry.append(" AND    status        = 'PENDING' ");
            params.add(status);
            paramTypes.add(0);
            params.add(mobileNumber);
            paramTypes.add(0);
            params.add(groupId);
            paramTypes.add(0);
            
            Logger.log("updateTokenStatus query: " + updQry.toString(), "MobileVerificationQuery.java", "updateTokenStatus", null, Logger.INFO, groupId);
            
            try {
                // Use executeQuery for UPDATE
                updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
                
                Logger.log("Token status updated successfully. Rows affected: " + updateResult, "MobileVerificationQuery.java", "updateTokenStatus", null, Logger.INFO, groupId);
                    
            } catch (Throwable t) {
                updateResult = -1;
                Logger.log("Error in updateTokenStatus inner catch", "MobileVerificationQuery.java", "updateTokenStatus", t, Logger.CRITICAL, groupId);
            }
            
        } catch (Throwable t) {
            Logger.log("Error in updateTokenStatus", "MobileVerificationQuery.java", "updateTokenStatus", t, Logger.CRITICAL, groupId);
            updateResult = -1;
        } finally {
            updQry = null;
            params = null;
            paramTypes = null;
        }
        
        return updateResult;
    }
    
    public int updateAttemptCount(ArrayList userData) {
        ArrayList<Object>  params     = new ArrayList<Object>();
        ArrayList<Integer> paramTypes = new ArrayList<Integer>();
        int updateResult = -1;
        StringBuffer updQry = new StringBuffer();
        String mobileNumber = (String) userData.get(0);
        String groupId      = (String) userData.get(1);
        Logger.log("Inside updateAttemptCount for mobile: " + mobileNumber,"MobileVerificationQuery.java", "updateAttemptCount", null, Logger.INFO, groupId);
        try {
            updQry.append(" UPDATE mobile_verification_tokens ");
            updQry.append(" SET    attempt_count = attempt_count + 1 ");
            updQry.append(" WHERE  mobile_number = ? ");
            updQry.append(" AND    group_id      = ? ");
            updQry.append(" AND    status        = 'PENDING' ");
            params.add(mobileNumber);
            paramTypes.add(0);
            params.add(groupId);
            paramTypes.add(0);
            Logger.log("updateAttemptCount query: " + updQry.toString(),"MobileVerificationQuery.java", "updateAttemptCount", null, Logger.INFO, groupId);
            try {
                updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
                Logger.log("updateAttemptCount rows affected: " + updateResult,"MobileVerificationQuery.java", "updateAttemptCount", null, Logger.INFO, groupId);
            } 
            catch (Throwable t) {
                updateResult = -1;
                Logger.log("Error in updateAttemptCount inner catch","MobileVerificationQuery.java", "updateAttemptCount", t, Logger.CRITICAL, groupId);
            }
        } catch (Throwable t) {
            Logger.log("Error in updateAttemptCount","MobileVerificationQuery.java", "updateAttemptCount", t, Logger.CRITICAL, groupId);
            updateResult = -1;
        } 
        finally {
            updQry     = null;
            params     = null;
            paramTypes = null;
        }
        return updateResult;
    }
    public ArrayList getFlinksSessionData(String groupId, String referenceId)
    {
        ArrayList<Object> params      = new ArrayList<Object>();
        ArrayList<Integer> paramTypes = new ArrayList<Integer>();
        StringBuffer selQry            = new StringBuffer();
        ArrayList result			= new ArrayList();
        String flId  = "";

        try
        {
            selQry.append(" SELECT 				");
            selQry.append("  flId, 				");
            selQry.append("  sessionId ,	 	");
            selQry.append("  referenceId, 		");
            selQry.append("  rgtn 	 		 	");
            selQry.append(" FROM FlinksSessionApiReqResDtls ");
            selQry.append(" WHERE groupId = ? ");
            selQry.append(" AND referenceId = ? ");
            
            params.add(groupId);
            paramTypes.add(0);
            params.add(referenceId);
            paramTypes.add(0);

            try
            {
                result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
                
            }
            catch (Throwable t)
            {
                Logger.log("Error in getFlinksSessionData","Integrations.java", "Integrations",t, Logger.CRITICAL, groupId);  
            }
        }
        catch (Throwable t)
        {
            Logger.log("Error in getFlinksSessionData","Integrations.java", "Integrations", t, Logger.CRITICAL, groupId);
        }
        finally
        {
            selQry     = null;
            params     = null;
            paramTypes = null;
        }

        return result;
    }

	public int updateFlinksStatusDtlsReqResData(ArrayList<String> tranStatusData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		try
		{
			updQry.append(" UPDATE  FlinksSessionApiReqResDtls  SET   ");
			updQry.append("         getStatusDtlsResponse  	= ? ,   "); //3
			updQry.append("         getStatusDtlsApiStatus 	= ? ,   "); //4
	        updQry.append("         sessionId				= ? ,   "); //5
	        updQry.append("         referenceId      		= ? ,   "); //6
	        updQry.append("         getStatusDtlsStatus     = ? ,   ");//7
	        updQry.append("         updatedBy       = ? ,       	"); 
	        updQry.append("         updatedDate     = GETDATE(), 	");
	        updQry.append("         updatedUlId     = ? 			");//9
	        updQry.append(" WHERE   groupId         = ?	      	 	");//0 
	        updQry.append(" AND 	userId          = ?         	");//1
	        updQry.append(" AND 	flId          = ?         		");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)tranStatusData.get(3)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(4)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(5)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(6)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(7)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(1)); //updatedBy
				paramTypes.add(0);
				params.add((String)tranStatusData.get(8));//ulId 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(0)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(1)); 
				paramTypes.add(0);
				params.add((String)tranStatusData.get(2)); 
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)tranStatusData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateFlinksStatusDtlsReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)tranStatusData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateFlinksStatusDtlsReqResData", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)tranStatusData.get(0));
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
