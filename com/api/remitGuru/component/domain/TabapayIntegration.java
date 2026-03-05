package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.HashMap;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;



public class TabapayIntegration {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public TabapayIntegration(){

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
			Logger.log("Error in getApiPropDetails", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, groupId);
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
	
	public int insertTabapayQueryCard(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TabapayQueryCardReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			rgtn,				   			");//2
			insQry.append("			recvModeCode,					");//3
			insQry.append("			accID,							");//4
			insQry.append("			txnID,							");//5
			insQry.append("			token,							");//6
			insQry.append("			apiRequest,						");//7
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
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tbpid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTabapayQueryCard inner catch", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTabapayQueryCard", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateTabapayQueryCard(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	TabapayQueryCardReqResDtls SET			");
			updQry.append("			apiResponse					= ? ,		");//3				
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5					
			updQry.append("			responseMessage				= ? ,		");//6
			updQry.append("			nameFI						= ? ,		");//7
			updQry.append("			pullEnable					= ? ,		");//8
			updQry.append("			pushEnable					= ? ,		");//9
			updQry.append("			errorCode					= ? ,		");//10
			updQry.append("			errorMessage				= ? ,		");//11
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//12
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	tbpid						= ? 	    ");//2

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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(12));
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
				Logger.log("Error in updateTabapayQueryCard", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTabapayQueryCard", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertTabapayCreateAccountCard(ArrayList exRateData)
	{
	     
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			StringBuffer updQry				= new StringBuffer();
			int insertResult				= -1;		
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
			
			try
			{		
				insQry.append(" INSERT INTO TabapayCreateAccCardReqResDtls(  ");
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			rgtn,				   			");//2
				insQry.append("			recvModeCode,					");//3
				insQry.append("			token,							");//4
				insQry.append("			referenceID,					");//5
				insQry.append("			apiRequest,						");//6
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId, 					");//7
				insQry.append("			apiMethodType,					");//8
				insQry.append("			apiURL	 )	VALUES	(			");//9
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,			    			");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,							");//4
				insQry.append("		      ?,							");//5
				insQry.append("		      ?,							");//6
				insQry.append("		      ?,							");//1
				insQry.append("		 " + currentdatetime +" ,			");
				insQry.append("		      ?,							");//7
				insQry.append("		      ?,							");//8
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
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tcaId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertTabapayCreateAccountCard inner catch", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertTabapayCreateAccountCard", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateTabapayCreateAccountCard(ArrayList exRateData)
	{
	      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

			try
			{
				updQry.append(" UPDATE	TabapayCreateAccCardReqResDtls SET			");
				updQry.append("			apiResponse					= ? ,		");//3				
				updQry.append("			apiStatus					= ? ,		");//4
				updQry.append("			responseCode				= ? ,		");//5					
				updQry.append("			responseMessage				= ? ,		");//6
				updQry.append("			accountID					= ? ,		");//7
				updQry.append("			duplicateAccountIDs			= ? ,		");//8
				updQry.append("			errorCode					= ? ,		");//9
				updQry.append("			errorMessage				= ? ,		");//10
				updQry.append("			updatedBy					= ? ,		");//1
				updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
				updQry.append("			updatedUlId					= ? 		");//11
				updQry.append(" WHERE	groupId						= ? 		");//0
				updQry.append(" 	AND	tcaId						= ? 	    ");//2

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
				params.add((String)exRateData.get(1));
				paramTypes.add(0);
				params.add((String)exRateData.get(11));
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
					Logger.log("Error in updateTabapayCreateAccountCard", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
					updateResult = -1;
				}				
				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateTabapayCreateAccountCard", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	public int insertTabapaySecureInitialize(ArrayList exRateData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TabapaySecureInitializeReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			rgtn,				   			");//2
			insQry.append("			recvModeCode,					");//3
			insQry.append("			accountNumber,					");//4
			insQry.append("			sdkVersion,						");//5
			insQry.append("			apiRequest,						");//6
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId, 					");//7
			insQry.append("			apiMethodType,					");//8
			insQry.append("			apiURL	 )	VALUES	(			");//9
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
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
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tsiId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTabapaySecureInitialize inner catch", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTabapaySecureInitialize", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateTabapaySecureInitialize(ArrayList exRateData)
	{
	      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	TabapaySecureInitializeReqResDtls SET			");
			updQry.append("			apiResponse					= ? ,		");//3				
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5					
			updQry.append("			responseMessage				= ? ,		");//6
			updQry.append("			ds3ID						= ? ,		");//7
			updQry.append("			jwt							= ? ,		");//8
			updQry.append("			deviceCollectionURL			= ? ,		");//9
			updQry.append("			errorCode					= ? ,		");//10
			updQry.append("			errorMessage				= ? ,		");//11
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//12
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	tsiId						= ? 	    ");//2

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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(12));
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
				Logger.log("Error in updateTabapaySecureInitialize", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTabapaySecureInitialize", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	public int insertTabapaySecureLookup(ArrayList exRateData)
	{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TabapaySecureLookupReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			rgtn,				   			");//2
			insQry.append("			recvModeCode,					");//3
			insQry.append("			accountID,						");//4
			insQry.append("			deviceChannel,					");//5
			insQry.append("			ds3ID,							");//6
			insQry.append("			authenticationIndicator,		");//7
			insQry.append("			transactionType,				");//8
			insQry.append("			apiRequest,						");//9
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId, 					");//10
			insQry.append("			apiMethodType,					");//11
			insQry.append("			apiURL	 )	VALUES	(			");//12
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//11
			insQry.append("		      ?)							");//12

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
			params.add((String)exRateData.get(11));
			paramTypes.add(0);
			params.add((String)exRateData.get(12));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tslId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTabapaySecureLookup inner catch", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTabapaySecureLookup", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	public int updateTabapaySecureLookup(ArrayList exRateData)
	{
	      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	TabapaySecureLookupReqResDtls SET			");
			updQry.append("			apiResponse					= ? ,		");//3				
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5					
			updQry.append("			responseMessage				= ? ,		");//6
			updQry.append("			dsTransactionID				= ? ,		");//7
			updQry.append("			status						= ? ,		");//8
			updQry.append("			ECI							= ? ,		");//9
			updQry.append("			UCAF						= ? ,		");//10
			updQry.append("			errorCode					= ? ,		");//11
			updQry.append("			errorMessage				= ? ,		");//12
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//13
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	tslId						= ? 	    ");//2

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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(13));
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
				Logger.log("Error in updateTabapaySecureLookup", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTabapaySecureLookup", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	public int insertTabapaySecureAuthenticate(ArrayList exRateData)
	{


		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TabapaySecureAuthenticateReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			rgtn,				   			");//2
			insQry.append("			recvModeCode,					");//3
			insQry.append("			ds3ID,							");//4
			insQry.append("			jwt,							");//5
			insQry.append("			apiRequest,						");//6
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId, 					");//7
			insQry.append("			apiMethodType,					");//8
			insQry.append("			apiURL	 )	VALUES	(			");//9
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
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
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "tsaId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTabapaySecureAuthenticate inner catch", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTabapaySecureAuthenticate", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateTabapaySecureAuthenticate(ArrayList exRateData)
	{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{
			updQry.append(" UPDATE	TabapaySecureAuthenticateReqResDtls SET			");
			updQry.append("			apiResponse					= ? ,		");//3				
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5					
			updQry.append("			responseMessage				= ? ,		");//6
			updQry.append("			processorTransactionID		= ? ,		");//7
			updQry.append("			status						= ? ,		");//8
			updQry.append("			ECI							= ? ,		");//9
			updQry.append("			UCAF						= ? ,		");//10
			updQry.append("			errorCode					= ? ,		");//11
			updQry.append("			errorMessage				= ? ,		");//12
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//13
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	tsaId						= ? 	    ");//2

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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(13));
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
				Logger.log("Error in updateTabapaySecureAuthenticate", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTabapaySecureAuthenticate", "TabapayIntegration.java", "TabapayIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
