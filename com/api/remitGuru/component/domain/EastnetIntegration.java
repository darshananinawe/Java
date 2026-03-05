package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class EastnetIntegration {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public EastnetIntegration(){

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
			Logger.log("Error in getApiPropDetails", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL, groupId);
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
	

	
	public int insertEastnetTransactionStatus(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO EastnetTransactionStatusReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			rgtn,					    	");//2
			insQry.append("			mesgId,				   			");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			apiStatus,						");//5
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId,  					");//6
			insQry.append("			apiMethodType,					");//7
			insQry.append("			apiURL )	VALUES	(			");//8
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,			    			");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?)							");//8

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
			params.add((String)exRateData.get(8));
			paramTypes.add(0);

			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "estid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertEastnetTransactionStatus inner catch", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertEastnetTransactionStatus", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateEastnetTransactionStatus(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	EastnetTransactionStatusReqResDtls SET			");
			updQry.append("			apiResponse					= ? ,		");//3				
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			actionId					= ? ,		");//5					
			updQry.append("			action						= ? ,		");//6
			updQry.append("			errorCode					= ? ,		");//7					
			updQry.append("			errorMessage				= ? ,		");//8
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//9
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	estid						= ? 	    ");//2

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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(9));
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
				Logger.log("Error in updateEastnetTransactionStatus", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateEastnetTransactionStatus", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	

	public int insertEastnetCreateTransaction(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{	

			insQry.append(" INSERT INTO EastnetCreateTransactionReqResDtls(     ");
			insQry.append("			groupId,		    						");//0
			insQry.append("			userId,	    								");//1
			insQry.append("			rgtn ,  									");//2
			insQry.append("			messageId,									");//3
			insQry.append("			partitionId,								");//4
			insQry.append("			recvModeCode,								");//5
			insQry.append("			apiRequest,									");//6
			insQry.append("			createdBy,									");//1
			insQry.append("			createdDate,								");
			insQry.append("			createdUlId,  								");//7
			insQry.append("			apiMethodType,								");//8
			insQry.append("			apiURL )	VALUES	(						");//9
			insQry.append("		      ?,										");//0
			insQry.append("		      ?,										");//1
			insQry.append("		      ?,			    						");//2
			insQry.append("		      ?,			    						");//3
			insQry.append("		      ?,										");//4
			insQry.append("		      ?,										");//5
			insQry.append("		      ?,										");//6
			insQry.append("		      ?,			    						");//1
			insQry.append("		 " + currentdatetime +" ,						");
			insQry.append("		      ?,										");//7
			insQry.append("		      ?,			    						");//8
			insQry.append("		      ?)			    						");//9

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
			params.add((String)exRateData.get(9));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "estid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertEastnetCreateTransaction inner catch", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertEastnetCreateTransaction", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateEastnetCreateTransaction(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			
			updQry.append(" UPDATE	EastnetCreateTransactionReqResDtls SET			");
			updQry.append("			apiResponse					= ? ,		");//3	
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseStatus				= ? ,		");//5
			updQry.append("			responseMessage				= ? ,		");//6
			updQry.append("			errorCode					= ? ,		");//7
			updQry.append("			errorDesc					= ? ,		");//8
			updQry.append("			isActive					= ? ,		");//9
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//10
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	estid						= ? 	    ");//2
			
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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(10));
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
				Logger.log("Error in updateEastnetCreateTransaction", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateEastnetCreateTransaction", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertEastnetCreateTransactionOffline(ArrayList exRateData)
	{
	     
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			StringBuffer updQry				= new StringBuffer();
			int insertResult				= -1;		
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
			
			try
			{	

				insQry.append(" INSERT INTO EastnetCreateTxnOfflineReqResDtls(     ");
				insQry.append("			groupId,		    						");//0
				insQry.append("			userId,	    								");//1
				insQry.append("			rgtn ,  									");//2
				insQry.append("			recvModeCode,								");//3
				insQry.append("			apiRequest,									");//4
				insQry.append("			createdBy,									");//1
				insQry.append("			createdDate,								");
				insQry.append("			createdUlId,  								");//5
				insQry.append("			apiMethodType,								");//6
				insQry.append("			apiURL )	VALUES	(						");//7
				insQry.append("		      ?,										");//0
				insQry.append("		      ?,										");//1
				insQry.append("		      ?,			    						");//2
				insQry.append("		      ?,			    						");//3
				insQry.append("		      ?,										");//4
				insQry.append("		      ?,			    						");//1
				insQry.append("		 " + currentdatetime +" ,						");
				insQry.append("		      ?,										");//5
				insQry.append("		      ?,			    						");//6
				insQry.append("		      ?)			    						");//7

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
				params.add((String)exRateData.get(6));
				paramTypes.add(0);
				params.add((String)exRateData.get(7));
				paramTypes.add(0);
				
				try 
				{
					if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
					else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "estid" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertEastnetCreateTransactionOffline inner catch", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertEastnetCreateTransactionOffline", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateEastnetCreateTransactionOffline(ArrayList exRateData)
	{
	      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

			try
			{
				
				updQry.append(" UPDATE	EastnetCreateTxnOfflineReqResDtls SET			");
				updQry.append("			apiResponse					= ? ,		");//3	
				updQry.append("			apiStatus					= ? ,		");//4
				updQry.append("			responseStatus				= ? ,		");//5
				updQry.append("			responseMessage				= ? ,		");//6
				updQry.append("			errorCode					= ? ,		");//7
				updQry.append("			errorDesc					= ? ,		");//8
				updQry.append("			isActive					= ? ,		");//9
				updQry.append("			updatedBy					= ? ,		");//1
				updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
				updQry.append("			updatedUlId					= ? 		");//10
				updQry.append(" WHERE	groupId						= ? 		");//0
				updQry.append(" 	AND	estid						= ? 	    ");//2
				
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
				params.add((String)exRateData.get(1));
				paramTypes.add(0);
				params.add((String)exRateData.get(10));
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
					Logger.log("Error in updateEastnetCreateTransactionOffline", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
					updateResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateEastnetCreateTransactionOffline", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public String getAmlAndComplianceTxnAction(String groupId, String isAml, String isCompliance)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String action					= "";

		query.append(" SELECT					");
		query.append("		action				");
		query.append(" FROM						");
		query.append("		TransactionAmlComplianceActionDtls	");
		query.append(" WHERE					");
		query.append("		groupId = ?			");
		query.append(" AND	isAml = ?			");
		query.append(" AND	isCompliance = ?	");
		

		params.add(groupId);
		paramTypes.add(0);
		params.add(isAml);
		paramTypes.add(0);
		params.add(isCompliance);
		paramTypes.add(0);

		try
		{
			//Logger.log("getTransactionCount"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			if(result != null && result.size() > 0)
			{		
				String [] temp	= (String [])result.get(0);
				action =temp[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionCountry", "EastnetIntegration.java", "EastnetIntegration", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			result 	   = null;
			query      = null;
			params     = null;
			paramTypes = null;
		}		
		return action;
	}
}
