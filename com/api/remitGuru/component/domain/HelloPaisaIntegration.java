package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class HelloPaisaIntegration {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public HelloPaisaIntegration(){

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
			Logger.log("Error in getApiPropDetails", "TerrapayIntegration.java", "TerrapayIntegration", t, Logger.CRITICAL, groupId);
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
	
	public int insertHelloPaisaGetRate(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO helloPaisaGetRateReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			apiRequest	,					");//2
			insQry.append("			apiStatus	,					");//3
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId ,					");//4
			insQry.append("			apiMethodType,					");//5
			insQry.append("			apiURL )	VALUES	(			");//6
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?)							");//6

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
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "hgrid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertHelloPaisaGetRate inner catch", "HelloPaisaIntegration.java", "HelloPaisaIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertHelloPaisaGetRate", "HelloPaisaIntegration.java", "HelloPaisaIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateHelloPaisaGetRate(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	helloPaisaGetRateReqResDtls SET			");
			updQry.append("			apiResponse					= ? ,		");//3						
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			apiResponseCode				= ? ,		");//5
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//6
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	hgrid						= ? 	    ");//2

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
			params.add((String)exRateData.get(6));//ulid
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
				Logger.log("Error in updateHelloPaisaGetRate", "HelloPaisaIntegration.java", "HelloPaisaIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateHelloPaisaGetRate", "HelloPaisaIntegration.java", "HelloPaisaIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertHelloPaisaCreateQuote(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			if ("GetQuote".equalsIgnoreCase((String)exRateData.get(2)))
			{
				insQry.append(" INSERT INTO helloPaisaCreateQuoteReqResDtls (    ");
			}
			else
			{
				insQry.append(" INSERT INTO helloPaisaConfirmQuoteReqResDtls (    ");
			}
			
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			rgtn,					    	");//3
			insQry.append("			txnRefNum,					    ");//4
			insQry.append("			recvNickName,					");//5
			insQry.append("			recvCountryCode,				");//6
			insQry.append("			recvCurrencyCode,				");//7
			insQry.append("			recvModeCode,					");//8
			insQry.append("			apiRequest	,					");//9
			insQry.append("			apiStatus	,					");//10
			insQry.append("			createdBy,						");//2
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId ,		");
			insQry.append("			apiMethodType,					");//12
			insQry.append("			apiURL )	VALUES	(			");//13
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,			    			");//7
			insQry.append("		      ?,			    			");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,			    			");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");//11
			insQry.append("		      ?,			    			");//12
			insQry.append("		      ?)							");//13

			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(11));
			paramTypes.add(0);
			params.add((String)exRateData.get(12));
			paramTypes.add(0);
			params.add((String)exRateData.get(13));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "hcqid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertHelloPaisaCreateQuote inner catch", "HelloPaisaIntegration.java", "HelloPaisaIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertHelloPaisaCreateQuote", "HelloPaisaIntegration.java", "HelloPaisaIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateHelloPaisaCreateQuote(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			if ("GetQuote".equalsIgnoreCase((String)exRateData.get(2)))
			{
				updQry.append(" UPDATE	helloPaisaCreateQuoteReqResDtls SET			");
			}
			else
			{
				updQry.append(" UPDATE	helloPaisaConfirmQuoteReqResDtls SET		");
			}
			updQry.append("			apiResponse					= ? ,		");//4						
			updQry.append("			apiStatus					= ? ,		");//5
			updQry.append("			responseCode				= ? ,		");//6
			updQry.append("			responseMessage				= ? ,		");//7
			updQry.append("			payoutPartnerRef			= ? ,		");//8
			updQry.append("			dCode						= ? ,		");//9
			updQry.append("			payOutPartnerRefName		= ? ,		");//10
			updQry.append("			payInPartnerRef				= ? ,		");//11
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//12
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	hcqid						= ? 	    ");//3

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			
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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(12));//ulid
			paramTypes.add(0);
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateHelloPaisaCreateQuote", "HelloPaisaIntegration.java", "HelloPaisaIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateHelloPaisaCreateQuote", "HelloPaisaIntegration.java", "HelloPaisaIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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

	public int insertHelloPaisaTransactionStatus(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO helloPaisaTransactionStatusReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			rgtn,					    	");//2
			insQry.append("			txnRefNum,					    ");//3
			insQry.append("			dCode,							");//4
			insQry.append("			bankRoute,						");//5
			insQry.append("			routingCode,					");//6
			insQry.append("			apiRequest	,					");//7
			insQry.append("			apiStatus	,					");//8
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId ,		");//9
			insQry.append("			apiMethodType,					");//10
			insQry.append("			apiURL )	VALUES	(			");//11
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,			    			");//6
			insQry.append("		      ?,			    			");//7
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,			    			");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,			    			");//10
			insQry.append("		      ?)							");//11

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
			params.add((String)exRateData.get(10));
			paramTypes.add(0);
			params.add((String)exRateData.get(11));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "htsid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertHelloPaisaTransactionStatus inner catch", "HelloPaisaIntegration.java", "HelloPaisaIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertHelloPaisaTransactionStatus", "HelloPaisaIntegration.java", "HelloPaisaIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateHelloPaisaTransactionStatus(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	helloPaisaTransactionStatusReqResDtls SET			");
			updQry.append("			apiResponse					= ? ,		");//3						
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5
			updQry.append("			responseMessage				= ? ,		");//6
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//7
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	htsid						= ? 	    ");//2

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
			params.add((String)exRateData.get(7));//ulid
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
				Logger.log("Error in updateHelloPaisaTransactionStatus", "HelloPaisaIntegration.java", "HelloPaisaIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateHelloPaisaTransactionStatus", "HelloPaisaIntegration.java", "HelloPaisaIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertHelloPaisaTransactionDetails(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO HelloPaisaTransactionDetails (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			txnRefNo,						");//3
			insQry.append("			recvModeCode	,				");//4
			insQry.append("			recvNickName	,				");//5
			insQry.append("			statusCode	,					");//6
			insQry.append("			createdBy,						");//01
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//07
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");//07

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
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "rgtn" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertUsiMoneyTransactionDetails inner catch", "usiMoneyIntegration.java", "usiMoneyIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertUsiMoneyTransactionDetails", "usiMoneyIntegration.java", "usiMoneyIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateHelloPaisaCancelTxn(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	HelloPaisaTransactionDetails SET			");
			updQry.append("			iscancelled					= ? ,		");//3
			updQry.append("			statusCode					= ? ,		");//4
			updQry.append("			subStatusCode				= ? ,		");//5
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//6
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
				Logger.log("Error in updateUsiMoneyCancelTxn", "usiMoneyIntegration.java", "usiMoneyIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateUsiMoneyCancelTxn", "usiMoneyIntegration.java", "usiMoneyIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateHelloPaisaConfirmTxnDtls(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
	
		try
		{
		updQry.append(" UPDATE	HelloPaisaTransactionDetails SET		");
		updQry.append("			helloPaisaRefNo				= ? ,		");//3
		updQry.append("			responseCode				= ? ,		");//4
		updQry.append("			responseMessage				= ? ,		");//5
		updQry.append("			isConfirmed					= ? ,		");//6
		updQry.append("			payoutPartnerRef			= ? ,		");//7 
		updQry.append("			dCode						= ? ,		");//8
		updQry.append("			payOutPartnerRefName		= ? ,		");//9
		updQry.append("			payInPartnerRef				= ? ,		");//10
		updQry.append("			dcmTransactionFee			= ? ,		");//11
		updQry.append("			rate						= ? ,		");//12
		updQry.append("			statusCode					= ? ,		");//13
		updQry.append("			subStatusCode				= ? ,		");//14
		updQry.append("			updatedBy					= ? ,		");//1
		updQry.append("			updatedDate					= " + currentdatetime + ",");
		updQry.append("			updatedUlId					= ? 		");//15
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
				Logger.log("Error in update updateUsiMoneyConfirmTxnDtls", "usiMoneyIntegration.java", "usiMoneyIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
		
		}	
		catch(Throwable t)
		{
			Logger.log("Error in update updateUsiMoneyConfirmTxnDtls", "usiMoneyIntegration.java", "usiMoneyIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateHelloPaisai2cDataAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	HelloPaisaTransactionDetails SET			");
			updQry.append("			i2cResponseCode				= ? ,		");//3
			updQry.append("			i2cResponseDesc				= ? ,		");//4
			updQry.append("			i2cTransId					= ? ,		");//5
			updQry.append("			i2cCustomerId				= ? ,		");//6
			updQry.append("			statusCode					= ? ,		");//7
			updQry.append("			substatusCode				= ? ,		");//8
			updQry.append("			isreleased					= ? ,		");//9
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
						
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateHelloPaisai2cDataAndStatusCode", "usiMoneyIntegration.java", "usiMoneyIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateHelloPaisai2cDataAndStatusCode", "usiMoneyIntegration.java", "usiMoneyIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateHelloPaisaBenefitDataAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	HelloPaisaTransactionDetails SET			");
			updQry.append("			benefitPaymentId			= ? ,		");//3
			updQry.append("			benefitResponseCode			= ? ,		");//4
			updQry.append("			benefitResultStatus			= ? ,		");//5
			updQry.append("			callbackResponse			= ? ,		");//6
			updQry.append("			statusCode					= ? ,		");//7
			updQry.append("			substatusCode				= ? ,		");//8
			updQry.append("			isreleased					= ? ,		");//9
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
			updQry.append("			updatedUlId					= ? 		");//10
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
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateHelloPaisaBenefitDataAndStatusCode", "usiMoneyIntegration.java", "usiMoneyIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateHelloPaisaBenefitDataAndStatusCode", "usiMoneyIntegration.java", "usiMoneyIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
