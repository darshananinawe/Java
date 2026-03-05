package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class MoneygramIntegration {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public MoneygramIntegration(){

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
	
	public ArrayList getFeelookupDetails(String groupId, String userId,String mgiSessionId)
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{
			query.append(" SELECT                   		");
			query.append("			recvAmount,				");//0
			query.append("			exRate,					");//1
			query.append("			sendAmount,				");//2
			query.append("			totalSendFees,			");//3
			query.append("			totalSendTaxes,			");//4
			query.append("			totalAmountToCollect,	");//5
			query.append("			mgiTxnSesId,			");//6
			query.append("			curIndicator,			");//7
			query.append("			receiveAgentID			");//8
			query.append(" FROM							 			");
			query.append("		MoneygramFeeLookupReqResDtls		");
			query.append(" WHERE					     			");
			query.append("		groupId = 	?	         			");
			query.append("	AND	userId = 	?	         			");
			query.append("	AND	mgiTxnSesId = ?		         		");
		
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(mgiSessionId);
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFeelookupDetails", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	
	public int insertMoneygramFeeLookupDtls(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO MoneygramFeeLookupReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			nickName,						");//2
			insQry.append("			sendCountry		,				");//3
			insQry.append("			entAmtCur		,				");//4
			insQry.append("			receiveCountry	,				");//5
			insQry.append("			receiveCurrency	,				");//6
			insQry.append("			entAmount		,				");//7
			insQry.append("			recvModeCode	,				");//8
			insQry.append("			apiRequest		,				");//9
			insQry.append("			apiStatus,						");//10
			insQry.append("			createdBy,						");//01
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//1
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,			    			");//7
			insQry.append("		      ?,			    			");//8
			insQry.append("		      ?,			    			");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//01
			insQry.append("		 " + currentdatetime +" ,			");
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
			params.add((String)exRateData.get(9));
			paramTypes.add(0);
			params.add((String)exRateData.get(10));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(11));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "MFLID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "mflId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMoneygramFeeLookupDtls inner catch", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMoneygramFeeLookupDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateMoneygramFeeLookupDtls(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	 MoneygramFeeLookupReqResDtls 	SET			");
			updQry.append("			apiResponse					= ? ,		");//3						
			updQry.append("			apiStatus					= ? 	,	");//4
			updQry.append("			recvAmount					= ? ,		");//5
			updQry.append("			exRate						= ? ,		");//6
			updQry.append("			sendAmount					= ? ,		");//7
			updQry.append("			totalSendFees				= ? ,		");//8
			updQry.append("			totalSendTaxes				= ? ,		");//9
			updQry.append("			totalAmountToCollect		= ? ,		");//10
			updQry.append("			mgiTxnSesId					= ? ,		");//11
			updQry.append("			curIndicator				= ? ,		");//12
			updQry.append("			receiveAgentID				= ? ,		");//13
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//14
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	mflId						= ? 	    ");//2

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
			params.add((String)exRateData.get(13));//receiveAgentID
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(14));//ulid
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
				Logger.log("Error in updateAccountStatus", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateAccountStatus", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertMoneygramGFFPDtls(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO MoneygramGFFPReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			nickName,						");//2
			insQry.append("			sendCountry		,				");//3
			insQry.append("			entAmtCur		,				");//4
			insQry.append("			receiveCountry	,				");//5
			insQry.append("			receiveCurrency	,				");//6
			insQry.append("			entAmount		,				");//7
			insQry.append("			recvModeCode	,				");//8
			insQry.append("			apiRequest		,				");//9
			insQry.append("			apiStatus,						");//10
			insQry.append("			mgiTxnSesId,					");//11
			insQry.append("			receiveAgentID,					");//12
			insQry.append("			createdBy,						");//01
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//1
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,			    			");//7
			insQry.append("		      ?,			    			");//8
			insQry.append("		      ?,			    			");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//11
			insQry.append("		      ?,							");//12
			insQry.append("		      ?,							");//01
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");//13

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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(13));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "MFLID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "mgfId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMoneygramGFFPDtls inner catch", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMoneygramGFFPDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateMoneygramGFFPDtls(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	MoneygramGFFPReqResDtls 	SET			");
			updQry.append("			apiResponse					= ? ,		");//3						
			updQry.append("			apiStatus					= ? 	,	");//4
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	mgfId						= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));//ulid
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
				Logger.log("Error in updateMoneygramGFFPDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMoneygramGFFPDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertMoneygramSendValidationDtls(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO MoneygramSendValidationReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			nickName,						");//2
			insQry.append("			rgtn			,				");//3
			insQry.append("			sendCountry		,				");//4
			insQry.append("			entAmtCur		,				");//5
			insQry.append("			receiveCountry	,				");//6
			insQry.append("			receiveCurrency	,				");//7
			insQry.append("			entAmount		,				");//8
			insQry.append("			recvModeCode	,				");//9
			insQry.append("			apiRequest		,				");//10
			insQry.append("			apiStatus,						");//11
			insQry.append("			mgiTxnSesId,					");//12
			insQry.append("			receiveAgentID,					");//13
			insQry.append("			createdBy,						");//01
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//1
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,			    			");//7
			insQry.append("		      ?,			    			");//8
			insQry.append("		      ?,			    			");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//11
			insQry.append("		      ?,							");//12
			insQry.append("		      ?,							");//13
			insQry.append("		      ?,							");//01
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");//14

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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(14));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "MSVID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "msvId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMoneygramGFFPDtls inner catch", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMoneygramGFFPDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateMoneygramSendValidationDtls(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	MoneygramSendValidationReqResDtls 	SET			");
			updQry.append("			apiResponse					= ? ,		");//3						
			updQry.append("			apiStatus					= ? 	,	");//4
			updQry.append("			recvAmount					= ? ,		");//5
			updQry.append("			exRate						= ? ,		");//6
			updQry.append("			sendAmount					= ? ,		");//7
			updQry.append("			totalSendFees				= ? ,		");//8
			updQry.append("			totalAmountToCollect		= ? ,		");//9
			updQry.append("			curIndicator				= ? ,		");//10
			updQry.append("			readyToCommit				= ? ,		");//11
			updQry.append("			receiveFee					= ? ,		");//12
			updQry.append("			receiveFeeTax				= ? ,		");//13
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//12
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	msvId						= ? 	    ");//2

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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(14));//ulid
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
				Logger.log("Error in updateAccountStatus", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateAccountStatus", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertMoneygramCommitTransactionDtls(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	 MoneygramSendValidationReqResDtls 	SET			");
			updQry.append("			commitReq					= ? ,		");//3						
			updQry.append("			commitApiStatus				= ? 	,	");//4
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//6
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	mgiTxnSesId					= ? 	    ");//5
			//updQry.append(" 	AND	rgtn						= ? 	    ");//2
			updQry.append(" 	AND	userId						= ? 	    ");//1
			

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			//params.add((String)exRateData.get(2));
			//paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertMoneygramCommitTransactionDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in insertMoneygramCommitTransactionDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateMoneygramCommitTransactionDtls(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE  MoneygramSendValidationReqResDtls 	SET		");
			updQry.append("			commitRes					= ? ,			");//3						
			updQry.append("			commitApiStatus				= ? ,			");//4
			updQry.append("			moneygramRefNo				= ? ,			");//5
			updQry.append("			updatedBy					= ?,			");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 			");//7
			updQry.append(" WHERE	groupId						= ? 			");//0
			updQry.append(" 	AND	mgiTxnSesId					= ? 	   	 	");//6
			updQry.append(" 	AND	userId						= ? 	   		");//1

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
			params.add((String)exRateData.get(7));
			paramTypes.add(0);
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateMoneygramCommitTransactionDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMoneygramCommitTransactionDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertMoneygramLookupTransactionDtls(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	 MoneygramSendValidationReqResDtls 	SET			");
			updQry.append("			lookupReq					= ? ,		");//3						
			updQry.append("			lookupApiStatus				= ? 	,	");//4
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//6
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	(moneygramRefNo=? OR mgiTxnSesId=?) 	");//5

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(4));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			params.add((String)exRateData.get(5));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in insertMoneygramLookupTransactionDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in insertMoneygramLookupTransactionDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateMoneygramLookupTransactionDtls(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE  MoneygramSendValidationReqResDtls 	SET		");
			updQry.append("			lookupRes					= ? ,			");//3						
			updQry.append("			lookupApiStatus				= ? ,			");//4
			updQry.append("			mgTxnStatus					= ? ,			");//5
			updQry.append("			updatedBy					= ?,			");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 			");//7
			updQry.append(" WHERE	groupId						= ? 			");//0
			updQry.append(" AND		(moneygramRefNo=? OR mgiTxnSesId=?) 		");//6
			//updQry.append(" 	AND	moneygramRefNo				= ? 	   		");//6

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
			params.add((String)exRateData.get(7));
			paramTypes.add(0);
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			params.add((String)exRateData.get(6));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateMoneygramLookupTransactionDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMoneygramLookupTransactionDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertMoneygramTxnDtls(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		ArrayList rgtnExists= new ArrayList();
		
		try
		{
			rgtnExists  = checkRgtnExists((String)exRateData.get(0),(String)exRateData.get(1),(String)exRateData.get(3));
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: rgtnExists " , "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL,(String)exRateData.get(2));
		}
		
		if (null !=rgtnExists && rgtnExists.size()>0)
		{
			try
			{
				updQry.append(" UPDATE	MoneygramTransactionDetails SET			");
				updQry.append("			readyToCommit = ?	,		");//7
				updQry.append("			mgSessionId	 = ?	,		");//8
				updQry.append("			receiveFee	= ?	,			");//9
				updQry.append("			receiveFeeTax = ? ,			");//10
				updQry.append("			updatedBy		= ? ,		");//1
				updQry.append("			updatedDate		= " + currentdatetime 	+ ",");
				updQry.append("			updatedUlId		= ? 		");//11
				updQry.append(" WHERE	groupId			= ? 		");//0
				updQry.append("     AND userId			= ? 		");//1
				updQry.append(" 	AND	rgtn    		= ? 	    ");//3
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
					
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
				params.add((String)exRateData.get(0));
				paramTypes.add(0);
				params.add((String)exRateData.get(1));
				paramTypes.add(0);
				params.add((String)exRateData.get(3));
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(updQry, params, paramTypes,(String)exRateData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in update mg quote details", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
					insertResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in  update mg quote details", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
				insQry.append(" INSERT INTO MoneygramTransactionDetails (    ");
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			senderId,						");//2
				insQry.append("			rgtn			,				");//3
				insQry.append("			txnRefNo		,				");//4
				insQry.append("			recvModeCode	,				");//5
				insQry.append("			statusCode		,				");//6
				insQry.append("			readyToCommit	,				");//7
				insQry.append("			mgSessionId		,				");//8
				insQry.append("			receiveFee		,				");//9
				insQry.append("			receiveFeeTax	,				");//10
				insQry.append("			createdBy,						");//01
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId  )	VALUES	(		");//1
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,			    			");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
				insQry.append("		      ?,			    			");//5
				insQry.append("		      ?,							");//6
				insQry.append("		      ?,			    			");//7
				insQry.append("		      ?,			    			");//8
				insQry.append("		      ?,			    			");//9
				insQry.append("		      ?,			    			");//10
				insQry.append("		      ?,			    			");//1
				insQry.append("		 " + currentdatetime +" ,			");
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
				params.add((String)exRateData.get(9));
				paramTypes.add(0);
				params.add((String)exRateData.get(10));
				paramTypes.add(0);
				params.add((String)exRateData.get(1));
				paramTypes.add(0);
				params.add((String)exRateData.get(11));
				paramTypes.add(0);
				
				
				try 
				{
					if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "MGTID" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "mgtId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertMoneygramGFFPDtls inner catch", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertMoneygramGFFPDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateMoneygrami2cDataAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	MoneygramTransactionDetails SET			");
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
				Logger.log("Error in upadteMoneygramTransactionDetails", "moneygramIntegration.java", "moneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMoneygramTransactionDetails", "moneygramIntegration.java", "moneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateMoneygramTransactionDetails(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
	
		try
		{
		updQry.append(" UPDATE	MoneygramTransactionDetails SET			");
		updQry.append("			mgTxnNo				= ? ,				");//4
		updQry.append("			iscommited			= ? ,				");//5
		updQry.append("			commitError			= ? ,				");//6 
		updQry.append("			statusCode					= ? ,		");//7
		updQry.append("			subStatusCode				= ? ,		");//8
		updQry.append("			commitAttempt				= ? ,		");//9
		updQry.append("			updatedBy					= ? ,		");//1
		updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
		updQry.append("			updatedUlId					= ? 		");//10
		updQry.append(" WHERE	groupId						= ? 		");//0
		updQry.append("     AND userId						= ? 		");//1
		updQry.append(" 	AND	rgtn    					= ? 	    ");//2
		updQry.append(" 	AND	mgSessionId					= ? 	    ");//3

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
		paramTypes.add(1);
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
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in update MoneygramTransactionDetails", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
		
		}	
		catch(Throwable t)
		{
			Logger.log("Error in update MoneygramTransactionDetails", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateMoneygramCancelTxn(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		ArrayList recordExists 			= new ArrayList();
		
		TransactionQueriesController tqCnt =  new TransactionQueriesController();
		
		try 
		{
			recordExists = tqCnt.getMgSessionIdFromRGTN((String)txnData.get(0), (String)txnData.get(2));
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getMgSessionIdFromRGTN", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
			updateResult = -1;
		}
		
		if (null != recordExists && recordExists.size()>0)
		{
			try
			{
				updQry.append(" UPDATE	MoneygramTransactionDetails SET			");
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
					Logger.log("Error in updateMoneygramCancelTxn", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
					updateResult = -1;
				}				
				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateMoneygramCancelTxn", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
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
			updateResult=1;
		}

		return updateResult;
	}
	
	public int updateMoneygramBenefitDataAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	MoneygramTransactionDetails SET			");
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
				Logger.log("Error in updateMoneygramBenefitDataAndStatusCode", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMoneygramBenefitDataAndStatusCode", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList getMgPurposeOfFund(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			
			selectQry.append("SELECT *  							");
			selectQry.append("	FROM								");
			selectQry.append("	(									");
			selectQry.append(" SELECT								"); 
			selectQry.append("  	purposeofFundId	,				"); 
			selectQry.append("  	1 as sortorder					"); 
			selectQry.append(" FROM									");
			selectQry.append("  	recvPurposeOfFundMap	   		");
			selectQry.append(" WHERE								");
			selectQry.append(" 		groupId 			= ?			");		
			selectQry.append(" AND 	recvCountryCode 	= ?			");
			selectQry.append(" AND	recvCurrencyCode	= ?			");
			selectQry.append(" AND	recvModeCode		= ?			");
			selectQry.append(" AND	procType			= ?			");
			selectQry.append(" AND	isActive			= 'Y'		");
			selectQry.append(" AND	mgPurpose			= ?			");
			selectQry.append(" UNION								"); 
			selectQry.append(" SELECT								"); 
			selectQry.append("  	purposeofFundId,				"); 
			selectQry.append("  	2 as sortorder					"); 
			selectQry.append(" FROM									");
			selectQry.append("  	recvPurposeOfFundMap	   		");
			selectQry.append(" WHERE								");
			selectQry.append(" 		groupId 			= ?			");		
			selectQry.append(" AND 	recvCountryCode 	= ?			");
			selectQry.append(" AND	recvCurrencyCode	= ?			");
			selectQry.append(" AND	recvModeCode		= ?			");
			selectQry.append(" AND	procType			= ?			");
			selectQry.append(" AND	isActive			= 'Y'		");
			selectQry.append(" AND	isDefault			= 'Y'		");
			selectQry.append("	) t1								");
			selectQry.append("	ORDER BY sortorder					");
			
			params.add((String)reqData.get(0)); // 0  groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); // 1  ,countryCode
			paramTypes.add(0);
			params.add((String)reqData.get(2)); // 2  ,currencyCode					
			paramTypes.add(0);
			params.add((String)reqData.get(3)); // 3 ,mode					
			paramTypes.add(0);
			params.add((String)reqData.get(4)); // 4 ,proctype					
			paramTypes.add(0);
			params.add((String)reqData.get(5)); // 5 ,purposeOfTransaction					
			paramTypes.add(0);
			
			params.add((String)reqData.get(0)); // 0  groupId
			paramTypes.add(0);
			params.add((String)reqData.get(1)); // 1  ,countryCode
			paramTypes.add(0);
			params.add((String)reqData.get(2)); // 2  ,currencyCode					
			paramTypes.add(0);
			params.add((String)reqData.get(3)); // 3 ,mode					
			paramTypes.add(0);
			params.add((String)reqData.get(4)); // 4 ,proctype					
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getMgPurposeOfFund", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMgPurposeOfFund", "Bank.java", "Bank", t, Logger.CRITICAL, (String)reqData.get(0));
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	public int insertMoneygramSendReversalDtls(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO MoneygramSendReversalReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			recvMode,						");//3
			insQry.append("			apiRequest			,			");//4
			insQry.append("			mgReferenceNumber	,			");//5
			insQry.append("			sendAmount	,					");//6
			insQry.append("			feeAmount	,					");//7
			insQry.append("			sendCurrency,					");//8
			insQry.append("			reversalType,					");//9
			insQry.append("			createdBy,						");//01
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//1
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,			    			");//7
			insQry.append("		      ?,			    			");//8
			insQry.append("		      ?,			    			");//9
			insQry.append("		      ?,							");//01
			insQry.append("		 " + currentdatetime +" ,			");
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
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "MSRID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "msrId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMoneygramSendReversalDtls inner catch", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMoneygramSendReversalDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateMoneygramSendReversalDtls(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE  MoneygramSendReversalReqResDtls 	SET		");
			updQry.append("			apiResponse					= ? ,			");//4						
			updQry.append("			apiStatus					= ? ,			");//5
			updQry.append("			refundTotalAmount			= ? ,			");//6
			updQry.append("			refundFeeAmount				= ? ,			");//7
			updQry.append("			totalCheckAmount			= ? ,			");//8
			updQry.append("			updatedBy					= ? ,			");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 			");//10
			updQry.append(" WHERE	groupId						= ? 			");//0
			updQry.append(" 	AND	rgtn						= ? 	   		");//3
			updQry.append(" 	AND	mgReferenceNumber			= ? 	   		");//9
			updQry.append(" 	AND	msrId						= ? 	   		");//2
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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(10));
			paramTypes.add(0);
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(3));
			paramTypes.add(0);
			params.add((String)exRateData.get(9));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateMoneygramSendReversalDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMoneygramSendReversalDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateMoneygramTxnStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	MoneygramTransactionDetails SET			");
			updQry.append("			statusCode					= ? ,		");//3
			updQry.append("			substatusCode				= ? ,		");//4
			updQry.append("			isreleased					= ? ,		");//5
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
				Logger.log("Error in updateMoneygramTxnStatus", "moneygramIntegration.java", "moneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMoneygramTxnStatus", "moneygramIntegration.java", "moneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertMoneygramWebHookStatusDetails(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO moneygramPushNotificationReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			webHookResponse,		    	");//1
			insQry.append("			txnRefNo,						");//2
			insQry.append("			moneygramRefNo,					");//3
			insQry.append("			transactionSendDate	,			");//4
			insQry.append("			transactionStatusDate	,		");//5
			insQry.append("			transactionStatus			,	");//6
			insQry.append("			transactionSubStatus	,		");//7
			insQry.append("			createdBy,						");//8
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,			    			");//7
			insQry.append("		      ?,			    			");//8
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");//9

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
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "MPNID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "mpnId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMoneygramWebHookStatusDetails inner catch", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMoneygramWebHookStatusDetails", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateMoneygramWebHookStatusDetails(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	MoneygramTransactionDetails SET			");
			updQry.append("			webHookStatus				= ? ,		");//3
			updQry.append("			webHookSubStatus			= ? ,		");//4
			updQry.append("			recvDataCollection			= ? ,		");//5
			updQry.append("			recvDocCollection			= ? ,		");//6
			updQry.append("			senderDataCollection		= ? ,		");//7
			updQry.append("			senderDocCollection			= ? ,		");//8
			updQry.append("			isTxnHold					= ? ,		");//9
			//updQry.append("			statusCode					= ? ,		");//
			//updQry.append("			substatusCode				= ? ,		");//
			//updQry.append("			isreleased					= ? ,		");//
			updQry.append("			updatedBy					= ? ,		");//10
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//11
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND rgtn						= ? 		");//1
			updQry.append(" 	AND	mgTxnNo    					= ? 	    ");//2
			
			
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
				Logger.log("Error in updateMoneygramTxnStatus", "moneygramIntegration.java", "moneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateMoneygramTxnStatus", "moneygramIntegration.java", "moneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList getSendValidationDetails(String groupId, String userId,String mgiSessionId)
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		try
		{
			query.append(" SELECT                   			");
			query.append("			userid,						");//0
			query.append("			rgtn,						");//1
			query.append("			apiStatus,					");//2
			query.append("			readyToCommit,				");//3
			query.append("			recvModeCode,				");//4
			query.append("			mgiTxnSesId,				");//5
			query.append("			recvAmount,					");//6
			query.append("			exRate,						");//7
			query.append("			sendAmount,					");//8
			query.append("			totalSendFees,				");//9
			query.append("			totalAmountToCollect,		");//10
			query.append("			curIndicator,				");//11
			query.append("			receiveFee,					");//12
			query.append("			receiveFeeTax				");//13
			query.append(" FROM							 		");
			query.append("		MoneygramSendValidationReqResDtls		");
			query.append(" WHERE					     				");
			query.append("		groupId = 	?	         				");
			query.append("	AND	userId = 	?	         				");
			query.append("	AND	mgiTxnSesId = ?		         			");
			query.append("	AND	readyToCommit='true'         			");
		
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(mgiSessionId);
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSendValidationDetails", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	
	public int updateRgtnAgaintsMgiSessionId(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	MoneygramTransactionDetails SET			");
			updQry.append("			rgtn						= ? ,		");//3
			updQry.append("			txnRefNo					= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	mgSessionId 				= ? 	    ");//2
			
			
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
				Logger.log("Error in updateRgtnAgaintsMgiSessionId", "moneygramIntegration.java", "moneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateRgtnAgaintsMgiSessionId", "moneygramIntegration.java", "moneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateMoneygramViewTxnStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	MoneygramTransactionDetails SET			");
			updQry.append("			mgTxnStatus					= ? ,		");//3
			updQry.append("			statusCode					= ? ,		");//4
			updQry.append("			subStatusCode				= ? ,		");//5
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= GETDATE(),");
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
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(1));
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
				updateResult = -1;
				Logger.log("Error in updateMoneygramViewTxnStatus"+updateResult, "MoneygramStatusUpdateDaemon.java", "moneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateMoneygramViewTxnStatus"+updateResult, "MoneygramStatusUpdateDaemon.java", "moneygramIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	
	public int insertMoneygramFeeLookupDaemonDtls(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO MoneygramFeeLookupDaemonReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			nickName,						");//2
			insQry.append("			sendCountry		,				");//3
			insQry.append("			entAmtCur		,				");//4
			insQry.append("			receiveCountry	,				");//5
			insQry.append("			receiveCurrency	,				");//6
			insQry.append("			entAmount		,				");//7
			insQry.append("			recvModeCode	,				");//8
			insQry.append("			apiRequest		,				");//9
			insQry.append("			apiStatus,						");//10
			insQry.append("			createdBy,						");//01
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//1
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,			    			");//7
			insQry.append("		      ?,			    			");//8
			insQry.append("		      ?,			    			");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//01
			insQry.append("		 " + currentdatetime +" ,			");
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
			params.add((String)exRateData.get(9));
			paramTypes.add(0);
			params.add((String)exRateData.get(10));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(11));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "MFLID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "mflId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertMoneygramFeeLookupDtls inner catch", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertMoneygramFeeLookupDtls", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateMoneygramFeeLookupDaemonDtls(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	 MoneygramFeeLookupDaemonReqResDtls 	SET			");
			updQry.append("			apiResponse					= ? ,		");//3						
			updQry.append("			apiStatus					= ? 	,	");//4
			updQry.append("			recvAmount					= ? ,		");//5
			updQry.append("			exRate						= ? ,		");//6
			updQry.append("			sendAmount					= ? ,		");//7
			updQry.append("			totalSendFees				= ? ,		");//8
			updQry.append("			totalSendTaxes				= ? ,		");//9
			updQry.append("			totalAmountToCollect		= ? ,		");//10
			updQry.append("			mgiTxnSesId					= ? ,		");//11
			updQry.append("			curIndicator				= ? ,		");//12
			updQry.append("			receiveAgentID				= ? ,		");//13
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//14
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	mflId						= ? 	    ");//2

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
			params.add((String)exRateData.get(13));//receiveAgentID
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(14));//ulid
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
				Logger.log("Error in updateAccountStatus", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateAccountStatus", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public ArrayList getPKPRIRebitTxnDetails(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();

			selectQry.append(" SELECT                                ");
			selectQry.append("     a.rgtn,                           ");
			selectQry.append("     a.recvBankName,                   ");
			selectQry.append("     a.recvAccNumber,                  ");
			selectQry.append("     d.receiveAgentID,                 ");
			selectQry.append("     a.convSendAmount                  ");
			selectQry.append(" FROM                                  ");
			selectQry.append("     Transactions a,                   ");
			selectQry.append("     TransactionStatusDetails b,       ");
			selectQry.append("     MoneygramTransactionDetails c,    ");
			selectQry.append("     MoneygramSendValidationReqResDtls d ");
			selectQry.append(" WHERE                                 ");
			selectQry.append("     a.rgtn = b.rgtn                   ");
			selectQry.append(" AND a.rgtn = c.rgtn                   ");
			selectQry.append(" AND a.sendGroupId = c.groupId        ");
			selectQry.append(" AND a.sendUserId = c.userid          ");
			selectQry.append(" AND c.mgSessionId = d.mgiTxnSesId    ");
			selectQry.append(" AND c.userid = d.userid              ");
			selectQry.append(" AND c.groupid = d.groupid            ");
			selectQry.append(" AND b.statusCode IN ('101','151','152','203')    ");
			selectQry.append(" AND a.sendGroupId IN ("+(String)reqData.get(2)+") ");
			selectQry.append(" AND a.sendUserId IN  ("+(String)reqData.get(3)+") ");
			selectQry.append(" AND a.recvCountryCode = ?         	");
			selectQry.append(" AND a.receiveModeCode = ?         	");
			selectQry.append(" AND a.recvBankName = ?   			");
			selectQry.append(" AND a.recvAccNumber = ? 				");
			selectQry.append(" AND a.convSendAmount > ?            	");
			selectQry.append(" AND a.PROCESSINGPARTNER = ? 			");
			selectQry.append(" AND d.receiveAgentID = ?    			");
			selectQry.append(" AND c.createdDate >= DATEADD(hour, -?, GETDATE()) ");
			
			params.add((String)reqData.get(4)); // 0  countryCode
			paramTypes.add(0);
			params.add((String)reqData.get(5)); // 1  ,receiveModeCode
			paramTypes.add(0);
			params.add((String)reqData.get(6)); // 2  ,	bankname				
			paramTypes.add(0);
			params.add(encDec.encryptE((String)reqData.get(7)));
			paramTypes.add(0);
			params.add((String)reqData.get(8)); // 3  ,convSendAmount					
			paramTypes.add(0);
			params.add((String)reqData.get(9)); // 4  ,PROCESSINGPARTNER					
			paramTypes.add(0); 
			params.add((String)reqData.get(10)); // 4  ,agentid					
			paramTypes.add(0); 
			params.add(reqData.get(11)); 		// 5  ,date					
			paramTypes.add(1);

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getPKPRIRebitTxnDetails", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)reqData.get(0));			
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPKPRIRebitTxnDetails", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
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
		query.append("		MoneygramTransactionDetails");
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
			Logger.log("Error in checkRgtnExists", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public String getMgReceiveAgentIdfromRgtn(String groupId, String userId, String rgtn) 
	{
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry 			= new StringBuffer();
		String agentId 					= "";
		
		try
		{
			selectQry.append("SELECT 									");
			selectQry.append("    d.receiveAgentID 						");
			selectQry.append("FROM 										");
			selectQry.append("    MoneygramTransactionDetails c, 		");
			selectQry.append("    MoneygramSendValidationReqResDtls d 	");
			selectQry.append("WHERE 									");
			selectQry.append("    c.mgSessionId = d.mgiTxnSesId 		");
			selectQry.append("    AND c.userid = d.userid 				");
			selectQry.append("    AND c.groupid = d.groupid 			");
			selectQry.append("    AND c.GroupId = ? 					");
			selectQry.append("    AND c.userid = ? 						");
			selectQry.append("    AND c.rgtn = ? 						");
				
			params.add(groupId);//0 groupId
			paramTypes.add(0);
			params.add(userId); //1 userId
			paramTypes.add(0);
			params.add(rgtn); //2 rgtn
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(selectQry,params,paramTypes, groupId); 
			
			if(result != null && result.size()>0)
			{
				String[] userIdData = (String[]) result.get(0);
				agentId = userIdData[0] == null ? "" : userIdData[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMgReceiveAgentIdfromRgtn", "MoneygramIntegration.java", "MoneygramIntegration", t, Logger.CRITICAL, groupId);
		}
		finally
		{
             params        = null;
			 paramTypes    = null;
			 selectQry     = null;
		}
		return agentId;
	}
}
