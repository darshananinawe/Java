package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class BeyonMoneyIntegration {

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();

	public BeyonMoneyIntegration(){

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
			Logger.log("Error in getApiPropDetails", "BeyonMoneyIntegration.java.java", "BeyonMoneyIntegration.java", t, Logger.CRITICAL, groupId);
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
	
	public int insertBeyonMoneyUpdateSender(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO beyonMoneyUpdateUsrReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			loginId,				   		");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			apiStatus,						");//4
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId, 					");//5
			insQry.append("			apiMethodType,					");//6
			insQry.append("			apiURL	 )	VALUES	(			");//7
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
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
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "emiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertBeyonMoneyUpdateSender inner catch", "BeyonMoneyIntegration.java.java", "BeyonMoneyIntegration.java", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertBeyonMoneyUpdateSender", "BeyonMoneyIntegration.java.java", "BeyonMoneyIntegration.java", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateBeyonMoneyUpdateSender(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	beyonMoneyUpdateUsrReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3				
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseId					= ? ,		");//5					
			updQry.append("			responseMessage				= ? ,		");//6
			updQry.append("			errorCode					= ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	emiId						= ? 	    ");//2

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
				Logger.log("Error in updateBeyonMoneyUpdateSender", "BeyonMoneyIntegration.java.java", "BeyonMoneyIntegration.java", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateBeyonMoneyUpdateSender", "BeyonMoneyIntegration.java.java", "BeyonMoneyIntegration.java", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	public int insertBeyonMoneyAuthToken(ArrayList exRateData)
	{
	     
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			StringBuffer updQry				= new StringBuffer();
			int insertResult				= -1;		
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
			
			try
			{		
				insQry.append(" INSERT INTO beyonMoneyAuthTokenReqResDtls(  ");
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			apiRequest,						");//2
				insQry.append("			apiStatus,						");//3
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId, 					");//4
				insQry.append("			apiMethodType,					");//5
				insQry.append("			apiURL	 )	VALUES	(			");//6
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,			    			");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,							");//1
				insQry.append("		 " + currentdatetime +" ,			");
				insQry.append("		      ?,							");//4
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
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "bmiId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertBeyonMoneyAuthToken inner catch", "BeyonMoneyIntegration.java.java", "BeyonMoneyIntegration.java", t, Logger.CRITICAL,(String)exRateData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertBeyonMoneyAuthToken", "BeyonMoneyIntegration.java.java", "BeyonMoneyIntegration.java", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	public int updateBeyonMoneyAuthToken(ArrayList exRateData)
	{
	      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

			try
			{
				updQry.append(" UPDATE	beyonMoneyAuthTokenReqResDtls SET		");
				updQry.append("			apiResponse					= ? ,		");//3				
				updQry.append("			apiStatus					= ? ,		");//4
				updQry.append("			responseId					= ? ,		");//5					
				updQry.append("			responseMessage				= ? ,		");//6
				updQry.append("			errorCode					= ? ,		");//7
				updQry.append("			updatedBy					= ? ,		");//1
				updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
				updQry.append("			updatedUlId					= ? 		");//8
				updQry.append(" WHERE	groupId						= ? 		");//0
				updQry.append(" 	AND	bmiId						= ? 	    ");//2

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
					Logger.log("Error in updateBeyonMoneyAuthToken", "BeyonMoneyIntegration.java.java", "BeyonMoneyIntegration.java", t, Logger.CRITICAL, (String)exRateData.get(0));
					updateResult = -1;
				}				
				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateBeyonMoneyAuthToken", "BeyonMoneyIntegration.java.java", "BeyonMoneyIntegration.java", t, Logger.CRITICAL, (String)exRateData.get(0));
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
