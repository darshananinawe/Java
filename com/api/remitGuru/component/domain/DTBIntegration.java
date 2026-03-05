
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class DTBIntegration implements Serializable
{

	SQLRepository repository;
		
	RGUtil rgUtil = new RGUtil();
	
	public DTBIntegration(){
	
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
			Logger.log("Error in getApiPropDetails", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, groupId);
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
	
	
	public int insertDTBQueryCustomerByID(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			try
			{		
				insQry.append(" INSERT INTO dtbQueryCustByIdAPIReqResDtls(  "); 
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			apiMethodType,				");//2
				insQry.append("			apiURL,							");//3
				insQry.append("			apiRequest,					");//4
				insQry.append("			idType,						");//5
				insQry.append("			idNumber,						");//6
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId )	VALUES	(			");//7
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,							");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
				insQry.append("		      ?,							");//5
				insQry.append("		      ?,							");//6
				insQry.append("		      ?,							");//1
				insQry.append("		 " +currentdatetime+" ,				");
				insQry.append("		      ?				)				");//7 


				params.add((String)reqData.get(0));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(2));
				paramTypes.add(0);
				params.add((String)reqData.get(3));
				paramTypes.add(0);
				params.add((String)reqData.get(4));
				paramTypes.add(0);
				params.add((String)reqData.get(5));
				paramTypes.add(0);
				params.add((String)reqData.get(6));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(7));
				paramTypes.add(0);

				try 
				{
					if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
					else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "dtbId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertDTBQueryCustomerByID inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertDTBQueryCustomerByID", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateDTBQueryCustomerByID(ArrayList reqData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{
			updQry.append(" UPDATE	dtbQueryCustByIdAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3			
			updQry.append("			apiStatus					= ? ,		");//4 
			updQry.append("			customerNumber				= ? ,		");//5
			updQry.append("			errorDescription	     	= ? ,		");//6
			updQry.append("			errorCode				    = ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0 
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	dtbId						= ? 	    ");//2
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)reqData.get(3));
			paramTypes.add(0);
			params.add((String)reqData.get(4));
			paramTypes.add(0);
			params.add((String)reqData.get(5));
			paramTypes.add(0);
			params.add((String)reqData.get(6));
			paramTypes.add(0);
			params.add((String)reqData.get(7));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(8));
			paramTypes.add(0);
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in DTBQueryCustomerByID", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in DTBQueryCustomerByID", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int insertIFTCreateTransaction(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			try
			{		
				insQry.append(" INSERT INTO dtbcreateTransactionAPIReqRes(  "); 
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			debitCurrency,					");//2
				insQry.append("			creditCurrency,				    ");//3
				insQry.append("			debitAmount,				     ");//4
				insQry.append("			debitBranch,				     ");//5
				insQry.append("			creditBranch,				    ");//6
				insQry.append("			apiRequest,						");//7
				insQry.append("			apiStatus,						");//8
				insQry.append("			externalRef,					");//9
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId,  					");//10
				insQry.append("			apiMethodType,					");//11
				insQry.append("			apiURL )	VALUES	(			");//12
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,							");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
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

				params.add((String)reqData.get(0));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(2));
				paramTypes.add(0);
				params.add((String)reqData.get(3));
				paramTypes.add(0);
				params.add((String)reqData.get(4));
				paramTypes.add(0);
				params.add((String)reqData.get(5));
				paramTypes.add(0);
				params.add((String)reqData.get(6));
				paramTypes.add(0);
				params.add((String)reqData.get(7));
				paramTypes.add(0);		
				params.add((String)reqData.get(8));
				paramTypes.add(0);
				params.add((String)reqData.get(9));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(10));
				paramTypes.add(0);
				params.add((String)reqData.get(11));
				paramTypes.add(0);
				params.add((String)reqData.get(12));
				paramTypes.add(0);
			
				try 
				{
					if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
					else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "ctId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertCreateTransaction inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertDTBQueryCustomerByID", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateIFTCreateTransaction(ArrayList reqData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{
			updQry.append(" UPDATE	dtbcreateTransactionAPIReqRes SET		");
			updQry.append("			apiResponse					= ? ,		");//3			
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			cbsRef	     	            = ? ,	    ");//5
			updQry.append("			errorDescription	     	= ? ,		");//6
			updQry.append("			errorCode				    = ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0 
			updQry.append(" 	AND	ctId						= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			
			params.add((String)reqData.get(3));
			paramTypes.add(0);
			params.add((String)reqData.get(4));
			paramTypes.add(0);
			params.add((String)reqData.get(5));
			paramTypes.add(0);
			params.add((String)reqData.get(6));
			paramTypes.add(0);
			params.add((String)reqData.get(7));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(8));
			paramTypes.add(0);
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateCreateTransaction", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCreateTransaction", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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

//insertDTBGetCustomerByNumber

	public int insertDTBGetCustomerByNumber(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			try
			{		
				insQry.append(" INSERT INTO dtbGetCustByNumAPIReqResDtls(  "); 
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			apiMethodType,					");//2
				insQry.append("			apiURL,							");//3
				insQry.append("			apiRequest,						");//4
				insQry.append("			customerNo,						");//5
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId )	VALUES	(		");//6
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,							");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
				insQry.append("		      ?,							");//5
				insQry.append("		      ?,							");//1
				insQry.append("		 " + currentdatetime +" ,			");
				insQry.append("		      ?	)							");//6 
	
				params.add((String)reqData.get(0));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(2));
				paramTypes.add(0);
				params.add((String)reqData.get(3));
				paramTypes.add(0);
				params.add((String)reqData.get(4));
				paramTypes.add(0);
				params.add((String)reqData.get(5));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(6));
				paramTypes.add(0);
	
				try 
				{
					if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
					else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "dtbId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertDTBGetCustomerByNumber inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertDTBGetCustomerByNumber", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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

	//updateDTBGetCustomerByNumber
	public int updateDTBGetCustomerByNumber(ArrayList reqData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{
			updQry.append(" UPDATE	dtbGetCustByNumAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3			
			updQry.append("			apiStatus					= ? ,		");//4 
			updQry.append("			expiryDate				    = ? ,		");//5
			updQry.append("			errorDescription	     	= ? ,		");//6
			updQry.append("			errorCode				    = ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0 
			updQry.append(" 	AND	dtbId						= ? 	    ");//2
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)reqData.get(3));
			paramTypes.add(0);
			params.add((String)reqData.get(4));
			paramTypes.add(0);
			params.add((String)reqData.get(5));
			paramTypes.add(0);
			params.add((String)reqData.get(6));
			paramTypes.add(0);
			params.add((String)reqData.get(7));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(8));
			paramTypes.add(0);
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateDTBGetCustomerByNumber", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateDTBGetCustomerByNumber", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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

	public int insertDTBQuerySmsIntrigration(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
		
		try 
		{
			insQry.append(" INSERT INTO dtbSMSIntegrationAPIReqResDtls(  ");
			insQry.append("			groupId,					    ");// 0
			insQry.append("			userId,					    	");// 1
			insQry.append("			apiMethodType,					");// 2
			insQry.append("			apiURL,							");// 3
			insQry.append("			apiRequest,						");// 4
			insQry.append("			country,						");// 5
			insQry.append("			messageid,						");// 6
			insQry.append("			senderid,						");// 7
			insQry.append("			mobilenumber ,	                ");// 8
			insQry.append("			message,						");// 9
			insQry.append("			createdBy,						");// 1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");// 10
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,							");// 1
			insQry.append("		      ?,							");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 6
			insQry.append("		      ?,							");// 7
			insQry.append("		      ?,							");// 8
			insQry.append("		      ?,							");// 9
			insQry.append("		      ?,							");// 1
			insQry.append("		 " + currentdatetime + " ,			");
			insQry.append("		      ?)							");// 10

			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
			params.add((String) reqData.get(3));
			paramTypes.add(0);
			params.add((String) reqData.get(4));
			paramTypes.add(0);
			params.add((String) reqData.get(5));
			paramTypes.add(0);
			params.add((String) reqData.get(6));
			paramTypes.add(0);
			params.add((String) reqData.get(7));
			paramTypes.add(0);
			params.add((String) reqData.get(8));
			paramTypes.add(0);
			params.add((String) reqData.get(9));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(10));
			paramTypes.add(0);

				try 
				{
					if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String) reqData.get(0), new String[] { "DTBID" });
					else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String) reqData.get(0), new String[] { "dtbId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) reqData.get(0));
				} catch (Throwable t)
				{
						insertResult = -1;
						Logger.log("Error in insertDTBQuerySmsIntrigration inner catch", "DTBIntegration.java", "DTBIntegration",
								t, Logger.CRITICAL, (String) reqData.get(0));
				}
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in insertDTBQuerySmsIntrigration", "DTBIntegration.java", "DTBIntegration", t,
						Logger.CRITICAL, (String) reqData.get(0));
				insertResult = -1;
			} finally {
				insQry = null;
				params = null;
				paramTypes = null;
			}
			return insertResult;
		}

		// updateDTBQuerySmsIntrigration
		public int updateDTBQuerySmsIntrigration(ArrayList reqData) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));

		try
		{
			updQry.append(" UPDATE	dtbSMSIntegrationAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");// 3
			updQry.append("			apiStatus					= ? ,		");// 4
			updQry.append("			smsStatus					= ? ,		");// 5
			updQry.append("			smsStatusdes				= ? ,		");// 6
			updQry.append("			errorCode			     	= ? ,		");// 7
			updQry.append("			errorDescription	     	= ? ,		");// 8
			updQry.append("			updatedBy					= ? ,		");// 1
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");// 9
			updQry.append(" WHERE	groupId						= ? 		");// 0
			updQry.append(" 	AND	dtbId						= ? 	    ");// 2

			params = new ArrayList<Object>();
			paramTypes = new ArrayList<Integer>();

			params.add((String) reqData.get(3));
			paramTypes.add(0);
			params.add((String) reqData.get(4));
			paramTypes.add(0);
			params.add((String) reqData.get(5));
			paramTypes.add(0);
			params.add((String) reqData.get(6));
			paramTypes.add(0);
			params.add((String) reqData.get(7));
			paramTypes.add(0);
			params.add((String) reqData.get(8));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(9));
			paramTypes.add(0);
			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
				
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
			} 
			catch (Throwable t)
			{
				Logger.log("Error in updateDTBQuerySmsIntrigration", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
				Logger.log("Error in updateDTBQuerySmsIntrigration", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,
						(String) reqData.get(0));
				updateResult = -1;
		} 
		finally 
		{
				updQry = null;
				params = null;
				paramTypes = null;
			
		}
			return updateResult;
	}
		
		
		public int insertDTBQueryBalanceInquiry(ArrayList reqData) 
		{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer insQry = new StringBuffer();
			int insertResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
			
			try 
			{
				insQry.append(" INSERT INTO dtbGetBalanceAPIReqResDtls(  ");
				insQry.append("			groupId,					    ");// 0
				insQry.append("			userId,					    	");// 1
				insQry.append("			sendAcctId,						");// 2
				insQry.append("			apiMethodType,					");// 3
				insQry.append("			apiURL,							");// 4
				insQry.append("			apiRequest,						");// 5
				insQry.append("			createdBy,						");// 1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId )	VALUES	(		");// 6
				insQry.append("		      ?,							");// 0
				insQry.append("		      ?,							");// 1
				insQry.append("		      ?,							");// 2
				insQry.append("		      ?,			    			");// 3
				insQry.append("		      ?,			    			");// 4
				insQry.append("		      ?,							");// 5
				insQry.append("		      ?,							");// 1
				insQry.append("		 " + currentdatetime + " ,			");
				insQry.append("		      ?)							");// 6

				params.add((String) reqData.get(0));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);
				params.add((String) reqData.get(3));
				paramTypes.add(0);
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				params.add((String) reqData.get(5));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(6));
				paramTypes.add(0);

					try 
					{
						if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
							insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String) reqData.get(0), new String[] { "DTBID" });
						else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
							insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String) reqData.get(0), new String[] { "dtbId" });
						else
							insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) reqData.get(0));
					} catch (Throwable t)
					{
							insertResult = -1;
							Logger.log("Error in insertDTBQueryBalanceInquiry inner catch", "DTBIntegration.java", "DTBIntegration",
									t, Logger.CRITICAL, (String) reqData.get(0));
					}
				} 
				catch (Throwable t) 
				{
					Logger.log("Error in insertDTBQueryBalanceInquiry", "DTBIntegration.java", "DTBIntegration", t,
							Logger.CRITICAL, (String) reqData.get(0));
					insertResult = -1;
				} finally {
					insQry = null;
					params = null;
					paramTypes = null;
				}
				return insertResult;
			}
		
		public int updateDTBQueryBalanceInquiry(ArrayList reqData) 
		{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer updQry = new StringBuffer();
			int updateResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));

			try
			{
				updQry.append(" UPDATE	dtbGetBalanceAPIReqResDtls SET		");
				updQry.append("			apiResponse					= ? ,		");// 3
				updQry.append("			apiStatus					= ? ,		");// 4
				updQry.append("			availableBalence			= ? ,		");// 5
				updQry.append("			errorCode			     	= ? ,		");// 6
				updQry.append("			errorDescription	     	= ? ,		");// 7
				updQry.append("			updatedBy					= ? ,		");// 1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		");// 8
				updQry.append(" WHERE	groupId						= ? 		");// 0
				updQry.append(" 	AND	dtbId						= ? 	    ");// 2

				params = new ArrayList<Object>();
				paramTypes = new ArrayList<Integer>();

				params.add((String) reqData.get(3));
				paramTypes.add(0);
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				params.add((String) reqData.get(5));
				paramTypes.add(0);
				params.add((String) reqData.get(6));
				paramTypes.add(0);
				params.add((String) reqData.get(7));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(8));
				paramTypes.add(0);
				params.add((String) reqData.get(0));
				paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);
					
				try
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
				} 
				catch (Throwable t)
				{
					Logger.log("Error in updateDTBQueryBalanceInquiry", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
					updateResult = -1;
				}
			} 
			catch (Throwable t) 
			{
					Logger.log("Error in updateDTBQueryBalanceInquiry", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,
							(String) reqData.get(0));
					updateResult = -1;
			} 
			finally 
			{
					updQry = null;
					params = null;
					paramTypes = null;
				
			}
				return updateResult;
		}
		
		public int insertDtbCurrencyExchange(ArrayList reqData)
		{     
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			int insertResult				= -1;		
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
				try
				{		
					insQry.append(" INSERT INTO dtbCurrExchAPIReqResDtls(   "); 
					insQry.append("			groupId,					    ");//0
					insQry.append("			userId,					    	");//1
					insQry.append("			apiMethodType,					");//2
					insQry.append("			apiURL,							");//3
					insQry.append("			apiRequest,						");//4
					insQry.append("			currencyFrom,					");//5
					insQry.append("			currencyTo,						");//6
					insQry.append("			createdBy,						");//1
					insQry.append("			createdDate,					");
					insQry.append("			createdUlId )	VALUES	(		");//7
					insQry.append("		      ?,							");//0
					insQry.append("		      ?,							");//1
					insQry.append("		      ?,							");//2
					insQry.append("		      ?,			    			");//3
					insQry.append("		      ?,			    			");//4
					insQry.append("		      ?,							");//5
					insQry.append("		      ?,							");//6
					insQry.append("		      ?,							");//1
					insQry.append("		 " +currentdatetime+" ,				");
					insQry.append("		      ?				)				");//7 


					params.add((String)reqData.get(0));
					paramTypes.add(0);
					params.add((String)reqData.get(1));
					paramTypes.add(0);
					params.add((String)reqData.get(2));
					paramTypes.add(0);
					params.add((String)reqData.get(3));
					paramTypes.add(0);
					params.add((String)reqData.get(4));
					paramTypes.add(0);
					params.add((String)reqData.get(5));
					paramTypes.add(0);
					params.add((String)reqData.get(6));
					paramTypes.add(0);
					params.add((String)reqData.get(1));
					paramTypes.add(0);
					params.add((String)reqData.get(7));
					paramTypes.add(0);

					try 
					{
						if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
							insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
						else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
							insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "dtbid" });
						else
							insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
					}
					catch (Throwable t) 
					{
						insertResult = -1;
						Logger.log("Error in insertDtbCurrencyExchange inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in insertDtbCurrencyExchange", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
		
		public int updateDtbCurrencyExchange(ArrayList reqData)
		{      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			
			try
			{
				updQry.append(" UPDATE	dtbCurrExchAPIReqResDtls SET						");
				updQry.append("			apiResponse					= ? ,					");//3			
				updQry.append("			apiStatus					= ? ,					");//4 		
				updQry.append("			brn							= ? ,					");//5
				updQry.append("			rateType					= ? ,					");//6
				updQry.append("			midRate						= ? ,					");//7
				updQry.append("			buySpread					= ? ,					");//8
				updQry.append("			saleSpread					= ? ,					");//9
				updQry.append("			buyRate						= ? ,					");//10
				updQry.append("			saleRate					= ? ,					");//11
				updQry.append("			rateDate					= ? ,					");//12
				updQry.append("			errorDescription	     	= ? ,					");//13
				updQry.append("			errorCode				    = ? ,					");//14
				updQry.append("			updatedBy					= ? ,					");//1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 					");//15
				updQry.append(" WHERE	groupId						= ? 					");//0 
				updQry.append(" 	AND	dtbid						= ? 	   				 ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				params.add((String)reqData.get(3));
				paramTypes.add(0);
				params.add((String)reqData.get(4));
				paramTypes.add(0);
				params.add((String)reqData.get(5));
				paramTypes.add(0);
				params.add((String)reqData.get(6));
				paramTypes.add(0);
				params.add((String)reqData.get(7));
				paramTypes.add(0);
				params.add((String)reqData.get(8));
				paramTypes.add(0);
				params.add((String)reqData.get(9));
				paramTypes.add(0);
				params.add((String)reqData.get(10));
				paramTypes.add(0);
				params.add((String)reqData.get(11));
				paramTypes.add(0);
				params.add((String)reqData.get(12));
				paramTypes.add(0);
				params.add((String)reqData.get(13));
				paramTypes.add(0);						
				params.add((String)reqData.get(14));
				paramTypes.add(0);	
				params.add((String)reqData.get(1));
				paramTypes.add(0);			
				params.add((String)reqData.get(15));
				paramTypes.add(0);
				params.add((String)reqData.get(0));
				paramTypes.add(0);
				params.add((String)reqData.get(2));
				paramTypes.add(0);
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateDtbCurrencyExchange", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
					updateResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateDtbCurrencyExchange", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
		
		//insertDTBQueryAccount
		public int insertDTBQueryAccount(ArrayList reqData)
		{     
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			int insertResult				= -1;		
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
				try
				{		
					insQry.append(" INSERT INTO dtbQueryAccountAPIReqRes(  "); 
					insQry.append("			groupId,					    ");//0
					insQry.append("			userId,					    	");//1
					insQry.append("			apiMethodType,					");//2
					insQry.append("			apiURL,							");//3
					insQry.append("			apiRequest,						");//4
					insQry.append("			accountNo,						");//5
					insQry.append("			createdBy,						");//1
					insQry.append("			createdDate,					");
					insQry.append("			createdUlId )	VALUES	(		");//6
					insQry.append("		      ?,							");//0
					insQry.append("		      ?,							");//1
					insQry.append("		      ?,							");//2
					insQry.append("		      ?,			    			");//3
					insQry.append("		      ?,			    			");//4
					insQry.append("		      ?,							");//5
					insQry.append("		      ?,							");//1
					insQry.append("		 " + currentdatetime +" ,			");
					insQry.append("		      ?			)					");//6 
		
					params.add((String)reqData.get(0));
					paramTypes.add(0);
					params.add((String)reqData.get(1));
					paramTypes.add(0);
					params.add((String)reqData.get(2));
					paramTypes.add(0);
					params.add((String)reqData.get(3));
					paramTypes.add(0);
					params.add((String)reqData.get(4));
					paramTypes.add(0);
					params.add((String)reqData.get(5));
					paramTypes.add(0);
					params.add((String)reqData.get(1));
					paramTypes.add(0);
					params.add((String)reqData.get(6));
					paramTypes.add(0);
				
					try 
					{
						if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
							insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
						else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
							insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "dtbId" });
						else
							insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
					}
					catch (Throwable t) 
					{
						insertResult = -1;
						Logger.log("Error in insertDTBQueryAccount inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in insertDTBQueryAccount", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
		
		//updateDTBQueryAccount
		public int updateDTBQueryAccount(ArrayList reqData) 
		{      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			
			try
			{
				updQry.append(" UPDATE	dtbQueryAccountAPIReqRes SET		");
				updQry.append("			apiResponse					= ? ,		");//3			
				updQry.append("			apiStatus					= ? ,		");//4
				updQry.append("			branchCode				    = ? ,		");//5
				updQry.append("			accountNumber	     	    = ? ,	    ");//6
				updQry.append("			customerName	     	    = ? ,	    ");//7
				updQry.append("			accType				        = ? ,		");//8
				updQry.append("			accStat	     	            = ? ,	    ");//9 
				updQry.append("			acyAvailableBal	     	    = ? ,	    ");//10
				updQry.append("			errorDescription	     	= ? ,		");//11
				updQry.append("			errorCode				    = ? ,		");//12
				updQry.append("			updatedBy					= ? ,		");//1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		");//13
				updQry.append(" WHERE	groupId						= ? 		");//0 
				updQry.append(" 	AND	dtbId						= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				
				params.add((String)reqData.get(3));
				paramTypes.add(0);
				params.add((String)reqData.get(4));
				paramTypes.add(0);
				params.add((String)reqData.get(5));
				paramTypes.add(0);
				params.add((String)reqData.get(6));
				paramTypes.add(0);
				params.add((String)reqData.get(7));
				paramTypes.add(0);
				params.add((String)reqData.get(8));
				paramTypes.add(0);
				params.add((String)reqData.get(9));
				paramTypes.add(0);
				params.add((String)reqData.get(10));
				paramTypes.add(0);
				params.add((String)reqData.get(11));
				paramTypes.add(0);
				params.add((String)reqData.get(12));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(13));
				paramTypes.add(0);
				params.add((String)reqData.get(0));
				paramTypes.add(0);
				params.add((String)reqData.get(2));
				paramTypes.add(0);
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateDTBQueryAccount", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
					updateResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateDTBQueryAccount", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
		
		//insertDTBQueryTransactionAll

		public int insertDTBQueryTransactionAll(ArrayList reqData)
		{     
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			int insertResult				= -1;		
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
				try
				{		
					insQry.append(" INSERT INTO qtbQueryTxnAllAPIReqResDtls(  "); 
					insQry.append("			groupId,					    ");//0
					insQry.append("			userId,					    	");//1
					insQry.append("			apiMethodType,					");//2
					insQry.append("			apiURL,							");//3
					insQry.append("			apiRequest,						");//4
					insQry.append("			TxnType,						");//5
					insQry.append("			uniqueId,						");//6
					insQry.append("			rgtn,							");//8
					insQry.append("			createdBy,						");//1
					insQry.append("			createdDate,					");
					insQry.append("			createdUlId )	VALUES	(		");//7
					insQry.append("		      ?,							");//0
					insQry.append("		      ?,							");//1
					insQry.append("		      ?,							");//2
					insQry.append("		      ?,			    			");//3
					insQry.append("		      ?,			    			");//4
					insQry.append("		      ?,							");//5
					insQry.append("		      ?,							");//6
					insQry.append("		      ?,							");//7
					insQry.append("		      ?,							");//1
					insQry.append("		 " + currentdatetime +" ,			");
					insQry.append("		      ?	)							");//8 
		
					params.add((String)reqData.get(0));
					paramTypes.add(0);
					params.add((String)reqData.get(1));
					paramTypes.add(0);
					params.add((String)reqData.get(2));
					paramTypes.add(0);
					params.add((String)reqData.get(3));
					paramTypes.add(0);
					params.add((String)reqData.get(4));
					paramTypes.add(0);
					params.add((String)reqData.get(5));
					paramTypes.add(0);
					params.add((String)reqData.get(6));
					paramTypes.add(0);
					params.add((String)reqData.get(7));
					paramTypes.add(0);
					params.add((String)reqData.get(1));
					paramTypes.add(0);
					params.add((String)reqData.get(8));
					paramTypes.add(0);
		
					try 
					{
						if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
							insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
						else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
							insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "dtbId" });
						else
							insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
					}
					catch (Throwable t) 
					{
						insertResult = -1;
						Logger.log("Error in insertDTBQueryTransactionAll inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in insertDTBQueryTransactionAll", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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

		//updateDTBQueryTransactionAll
		public int updateDTBQueryTransactionAll(ArrayList reqData)
		{      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			
			try
			{
				updQry.append(" UPDATE	qtbQueryTxnAllAPIReqResDtls SET		");
				updQry.append("			apiResponse					= ? ,		");//3			
				updQry.append("			apiStatus					= ? ,		");//4 
				updQry.append("			errorDescription	     	= ? ,		");//5
				updQry.append("			errorCode				    = ? ,		");//6
				updQry.append("			updatedBy					= ? ,		");//1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		");//7
				updQry.append(" WHERE	groupId						= ? 		");//0 
				updQry.append(" 	AND	dtbId						= ? 	    ");//2
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)reqData.get(3));
				paramTypes.add(0);
				params.add((String)reqData.get(4));
				paramTypes.add(0);
				params.add((String)reqData.get(5));
				paramTypes.add(0);
				params.add((String)reqData.get(6));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(7));
				paramTypes.add(0);
				params.add((String)reqData.get(0));
				paramTypes.add(0);
				params.add((String)reqData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateDTBQueryTransactionAll", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
					updateResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateDTBQueryTransactionAll", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
		
		public int insertDTBPesalinkTxnStatus(ArrayList reqData)
		{     
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			int insertResult				= -1;		
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
				try
				{		
					insQry.append(" INSERT INTO dtbPesalinkTxnStatusAPIReqResDtls(  "); 
					insQry.append("			groupId,					    ");//0
					insQry.append("			tfpin,					    	");//1
					insQry.append("			apiMethodType,					");//2
					insQry.append("			apiURL,							");//3
					insQry.append("			apiRequest,						");//4
					insQry.append("			endToEndId,						");//5
					insQry.append("			createdBy,						");//1
					insQry.append("			createdDate,					");
					insQry.append("			createdUlId )	VALUES	(		");//6
					insQry.append("		      ?,							");//0
					insQry.append("		      ?,							");//1
					insQry.append("		      ?,							");//2
					insQry.append("		      ?,			    			");//3
					insQry.append("		      ?,			    			");//4
					insQry.append("		      ?,							");//5
					insQry.append("		      ?,							");//1
					insQry.append("		 " + currentdatetime +" ,			");
					insQry.append("		      ?	)							");//6

					params.add((String)reqData.get(0));
					paramTypes.add(0);
					params.add((String)reqData.get(1));
					paramTypes.add(0);
					params.add((String)reqData.get(2));
					paramTypes.add(0);
					params.add((String)reqData.get(3));
					paramTypes.add(0);
					params.add((String)reqData.get(4));
					paramTypes.add(0);
					params.add((String)reqData.get(5));
					paramTypes.add(0);
					params.add((String)reqData.get(1));
					paramTypes.add(0);
					params.add((String)reqData.get(6));
					paramTypes.add(0);

					try 
					{
						if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
							insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
						else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
							insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "dtbId" });
						else
							insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
					}
					catch (Throwable t) 
					{
						insertResult = -1;
						Logger.log("Error in insertDTBPesalinkTxnStatus inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in insertDTBPesalinkTxnStatus", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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

		//updateDTBPesalinkTxnStatus
		public int updateDTBPesalinkTxnStatus(ArrayList reqData)
		{      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			
			try
			{
				updQry.append(" UPDATE	dtbPesalinkTxnStatusAPIReqResDtls SET		");
				updQry.append("			apiResponse					= ? ,		");//3			
				updQry.append("			apiStatus					= ? ,		");//4 
				updQry.append("			txnStatus					= ? ,		");//5			
				updQry.append("			txnRefNo					= ? ,		");//6
				updQry.append("			errorDescription	     	= ? ,		");//7
				updQry.append("			errorCode				    = ? ,		");//8
				updQry.append("			updatedBy					= ? ,		");//1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		");//9
				updQry.append(" WHERE	groupId						= ? 		");//0 
				updQry.append(" 	AND	dtbId						= ? 	    ");//2
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)reqData.get(3));
				paramTypes.add(0);
				params.add((String)reqData.get(4));
				paramTypes.add(0);
				params.add((String)reqData.get(5));
				paramTypes.add(0);
				params.add((String)reqData.get(6));
				paramTypes.add(0);
				params.add((String)reqData.get(7));
				paramTypes.add(0);
				params.add((String)reqData.get(8));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(9));
				paramTypes.add(0);
				params.add((String)reqData.get(0));
				paramTypes.add(0);
				params.add((String)reqData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateDTBPesalinkTxnStatus", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
					updateResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateDTBPesalinkTxnStatus", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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

		//insertDTBQueryTransaction

				public int insertDTBQueryTransaction(ArrayList reqData)
				{     
					ArrayList<Object> params		= new ArrayList<Object>();
					ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
					StringBuffer insQry				= new StringBuffer();
					int insertResult				= -1;		
					String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
						try
						{		
							insQry.append(" INSERT INTO qtbQueryTxnAllAPIReqResDtls(  "); 
							insQry.append("			groupId,					    ");//0
							insQry.append("			userId,					    	");//1
							insQry.append("			apiMethodType,					");//2
							insQry.append("			apiURL,							");//3
							insQry.append("			apiRequest,						");//4
							insQry.append("			rgtn,							");//5
							insQry.append("			refno,							");//6
							insQry.append("			createdBy,						");//1
							insQry.append("			createdDate,					");
							insQry.append("			createdUlId )	VALUES	(		");//7
							insQry.append("		      ?,							");//0
							insQry.append("		      ?,							");//1
							insQry.append("		      ?,							");//2
							insQry.append("		      ?,			    			");//3
							insQry.append("		      ?,			    			");//4
							insQry.append("		      ?,							");//5
							insQry.append("		      ?,							");//6
							insQry.append("		      ?,							");//1
							insQry.append("		 " + currentdatetime +" ,			");
							insQry.append("		      ?	)							");//7
				
							params.add((String)reqData.get(0));
							paramTypes.add(0);
							params.add((String)reqData.get(1));
							paramTypes.add(0);
							params.add((String)reqData.get(2));
							paramTypes.add(0);
							params.add((String)reqData.get(3));
							paramTypes.add(0);
							params.add((String)reqData.get(4));
							paramTypes.add(0);
							params.add((String)reqData.get(5));
							paramTypes.add(0);
							params.add((String)reqData.get(6));
							paramTypes.add(0);
							params.add((String)reqData.get(1));
							paramTypes.add(0);
							params.add((String)reqData.get(7));
							paramTypes.add(0);
				
							try 
							{
								if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
									insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
								else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
									insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "dtbId" });
								else
									insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
							}
							catch (Throwable t) 
							{
								insertResult = -1;
								Logger.log("Error in insertDTBQueryTransaction inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in insertDTBQueryTransaction", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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

				//updateDTBQueryTransaction
				public int updateDTBQueryTransaction(ArrayList reqData)
				{      
					ArrayList<Object> params		= new ArrayList<Object>();
					ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
					StringBuffer updQry 			= new StringBuffer();
					int updateResult 				= -1;
					String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
					
					try
					{
						updQry.append(" UPDATE	qtbQueryTxnAllAPIReqResDtls SET		");
						updQry.append("			apiResponse					= ? ,		");//3			
						updQry.append("			apiStatus					= ? ,		");//4 
						updQry.append("			errorDescription	     	= ? ,		");//5
						updQry.append("			errorCode				    = ? ,		");//6
						updQry.append("			updatedBy					= ? ,		");//1
						updQry.append("			updatedDate					= " + currentdatetime + ",");
						updQry.append("			updatedUlId					= ? 		");//7
						updQry.append(" WHERE	groupId						= ? 		");//0 
						updQry.append(" 	AND	dtbId						= ? 	    ");//2
						
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)reqData.get(3));
						paramTypes.add(0);
						params.add((String)reqData.get(4));
						paramTypes.add(0);
						params.add((String)reqData.get(5));
						paramTypes.add(0);
						params.add((String)reqData.get(6));
						paramTypes.add(0);
						params.add((String)reqData.get(1));
						paramTypes.add(0);
						params.add((String)reqData.get(7));
						paramTypes.add(0);
						params.add((String)reqData.get(0));
						paramTypes.add(0);
						params.add((String)reqData.get(2));
						paramTypes.add(0);
						
						try 
						{
							updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
						}
						catch (Throwable t) 
						{
							Logger.log("Error in updateDTBQueryTransaction", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
							updateResult = -1;
						}				
					}	
					catch(Throwable t)
					{
						Logger.log("Error in updateDTBQueryTransaction", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
				
				
				//insertDTBQueryPesalinkAcctValidate

				public int insertDTBQueryPesalinkAcctValidate(ArrayList reqData)
				{     
					ArrayList<Object> params		= new ArrayList<Object>();
					ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
					StringBuffer insQry				= new StringBuffer();
					int insertResult				= -1;		
					String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
						try
						{		
							insQry.append(" INSERT INTO dtbpesaAcctValidateAPIReqResDtls (  "); 
							insQry.append("			groupId,					    ");//0
							insQry.append("			 tfpin,					    	");//1
							insQry.append("			apiMethodType,					");//2
							insQry.append("			apiURL,							");//3
							insQry.append("			apiRequest,						");//4
							insQry.append("			bankcode,					    ");//5
							insQry.append("			benaccountno,					");//6
							insQry.append("			createdBy,						");//1
							insQry.append("			createdDate,					");
							insQry.append("			createdUlId )	VALUES	(		");//7
							insQry.append("		      ?,							");//0
							insQry.append("		      ?,							");//1
							insQry.append("		      ?,							");//2
							insQry.append("		      ?,			    			");//3
							insQry.append("		      ?,			    			");//4
							insQry.append("		      ?,							");//5
							insQry.append("		      ?,							");//6
							insQry.append("		      ?,							");//1
							insQry.append("		 " + currentdatetime +" ,			");
							insQry.append("		      ?	)							");//7
				
							params.add((String)reqData.get(0));
							paramTypes.add(0);
							params.add((String)reqData.get(1));
							paramTypes.add(0);
							params.add((String)reqData.get(2));
							paramTypes.add(0);
							params.add((String)reqData.get(3));
							paramTypes.add(0);
							params.add((String)reqData.get(4));
							paramTypes.add(0);
							params.add((String)reqData.get(5));
							paramTypes.add(0);
							params.add((String)reqData.get(6));
							paramTypes.add(0);
							params.add((String)reqData.get(1));
							paramTypes.add(0);
							params.add((String)reqData.get(7));
							paramTypes.add(0);
				
							try 
							{
								if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
									insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
								else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
									insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "dtbId" });
								else
									insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
							}
							catch (Throwable t) 
							{
								insertResult = -1;
								Logger.log("Error in insertDTBQueryPesalinkAcctValidate inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
							}
						}
						catch(Throwable t)
						{
							Logger.log("Error in insertDTBQueryPesalinkAcctValidate", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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

				//updateDTBQueryPesalinkAcctValidate
				public int updateDTBQueryPesalinkAcctValidate(ArrayList reqData)
				{      
					ArrayList<Object> params		= new ArrayList<Object>();
					ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
					StringBuffer updQry 			= new StringBuffer();
					int updateResult 				= -1;
					String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
					
					try
					{
						updQry.append(" UPDATE	dtbpesaAcctValidateAPIReqResDtls   SET		");
						updQry.append("			apiResponse					= ? ,		");//3			
						updQry.append("			apiStatus					= ? ,		");//4 
						updQry.append("			msgid					    = ? ,		");//5
						updQry.append("			status					    = ? ,		");//6 
						updQry.append("			errorCode				    = ? ,		");//7
						updQry.append("			updatedBy					= ? ,		");//1
						updQry.append("			updatedDate					= " + currentdatetime + ",");
						updQry.append("			updatedUlId					= ? 		");//8
						updQry.append(" WHERE	groupId						= ? 		");//0 
						updQry.append(" 	AND	dtbId						= ? 	    ");//2
						
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)reqData.get(3));
						paramTypes.add(0);
						params.add((String)reqData.get(4));
						paramTypes.add(0);
						params.add((String)reqData.get(5));
						paramTypes.add(0);
						params.add((String)reqData.get(6));
						paramTypes.add(0);
						params.add((String)reqData.get(7));
						paramTypes.add(0);
						params.add((String)reqData.get(1));
						paramTypes.add(0);
						params.add((String)reqData.get(8));
						paramTypes.add(0);
						params.add((String)reqData.get(0));
						paramTypes.add(0);
						params.add((String)reqData.get(2));
						paramTypes.add(0);
						
						try 
						{
							updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
						}
						catch (Throwable t) 
						{
							Logger.log("Error in updateDTBQueryPesalinkAcctValidate", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
							updateResult = -1;
						}				
					}	
					catch(Throwable t)
					{
						Logger.log("Error in updateDTBQueryPesalinkAcctValidate", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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


		public int insertDtbPesaLinkSingleTransfer(ArrayList reqData)
		{     
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			int insertResult				= -1;		
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
				try
				{		
					insQry.append(" INSERT INTO dtbPesaSingleTxnReqResDtls(  "); 
					insQry.append("			groupId,					    ");//0
					insQry.append("			tfpin,					    	");//1
					insQry.append("			apiMethodType,					");//2
					insQry.append("			apiURL,							");//3
					insQry.append("			apiRequest,						");//4
					insQry.append("			externalRef,					");//5
					insQry.append("			transactionRefNo,				");//6
					insQry.append("			txnAmount,						");//7			
					insQry.append("			createdBy,						");//1
					insQry.append("			createdDate,					");
					insQry.append("			createdUlId )	VALUES	(			");//8
					insQry.append("		      ?,							");//0
					insQry.append("		      ?,							");//1
					insQry.append("		      ?,							");//2
					insQry.append("		      ?,			    			");//3
					insQry.append("		      ?,			    			");//4
					insQry.append("		      ?,							");//5
					insQry.append("		      ?,							");//6
					insQry.append("		      ?,							");//7
					insQry.append("		      ?,							");//1
					insQry.append("		 " +currentdatetime+" ,				");
					insQry.append("		      ?				)				");//8

					params.add((String)reqData.get(0));
					paramTypes.add(0);
					params.add((String)reqData.get(1));
					paramTypes.add(0);
					params.add((String)reqData.get(2));
					paramTypes.add(0);
					params.add((String)reqData.get(3));
					paramTypes.add(0);
					params.add((String)reqData.get(4));
					paramTypes.add(0);
					params.add((String)reqData.get(5));
					paramTypes.add(0);
					params.add((String)reqData.get(6));
					paramTypes.add(0);
					params.add((String)reqData.get(7));
					paramTypes.add(0);
					params.add((String)reqData.get(1));
					paramTypes.add(0);
					params.add((String)reqData.get(8));
					paramTypes.add(0);

					try 
					{
						if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
							insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
						else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
							insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "dtbId" });
						else
							insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
					}
					catch (Throwable t) 
					{
						insertResult = -1;
						Logger.log("Error in insertDtbPesaLinkSingleTransfer inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in insertDtbPesaLinkSingleTransfer", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
		
		public int updateDtbPesaLinkSingleTransfer(ArrayList reqData)
		{      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			
			try
			{
				updQry.append(" UPDATE	dtbPesaSingleTxnReqResDtls SET		");
				updQry.append("			apiResponse					= ? ,		");//3			
				updQry.append("			apiStatus					= ? ,		");//4 
				updQry.append("			responseMessage				= ? ,		");//5
				updQry.append("			responseStatus				= ? ,		");//6
				updQry.append("			endToEndId					= ? ,		");//7
				updQry.append("			errorCode			     	= ? ,		");//8
				updQry.append("			errorDescription		    = ? ,		");//9
				updQry.append("			updatedBy					= ? ,		");//1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		");//10
				updQry.append(" WHERE	groupId						= ? 		");//0 
				updQry.append(" 	AND	tfpin						= ? 	    ");//1
				updQry.append(" 	AND	dtbId						= ? 	    ");//2
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)reqData.get(3));
				paramTypes.add(0);
				params.add((String)reqData.get(4));
				paramTypes.add(0);
				params.add((String)reqData.get(5));
				paramTypes.add(0);
				params.add((String)reqData.get(6));
				paramTypes.add(0);
				params.add((String)reqData.get(7));
				paramTypes.add(0);
				params.add((String)reqData.get(8));
				paramTypes.add(0);
				params.add((String)reqData.get(9));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(10));
				paramTypes.add(0);
				params.add((String)reqData.get(0));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateDtbPesaLinkSingleTransfer", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
					updateResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateDtbPesaLinkSingleTransfer", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
		
		public int insertDTBQueryMpesaAndAirtelB2c(ArrayList reqData) 
		{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer insQry = new StringBuffer();
			int insertResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
			
			try 
			{
				insQry.append(" INSERT INTO dtbGetMpesaB2cAPIReqResDtls( ");
				insQry.append("			groupId,					    ");// 0
				insQry.append("			tfpin,					    	");// 1
				insQry.append("			referenceID,					");// 2
				insQry.append("			walletType,					    ");// 3
				insQry.append("			transactionType,				");// 4
				insQry.append("			apiMethodType,					");// 5
				insQry.append("			apiURL,							");// 6
				insQry.append("			apiRequest,						");// 7
				insQry.append("			createdBy,						");// 1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId )	VALUES	(		");// 8
				insQry.append("		      ?,							");// 0
				insQry.append("		      ?,							");// 1
				insQry.append("		      ?,							");// 2
				insQry.append("		      ?,			    			");// 3
				insQry.append("		      ?,			    			");// 4
				insQry.append("		      ?,							");// 5
				insQry.append("		      ?,							");// 6
				insQry.append("		      ?,							");// 7
				insQry.append("		      ?,							");// 1
				insQry.append("		 " + currentdatetime + " ,			");
				insQry.append("		      ?)							");// 8

				params.add((String) reqData.get(0));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);
				params.add((String) reqData.get(3));
				paramTypes.add(0);
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				params.add((String) reqData.get(5));
				paramTypes.add(0);
				params.add((String) reqData.get(6));
				paramTypes.add(0);
				params.add((String) reqData.get(7));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(8));
				paramTypes.add(0);

					try 
					{
						if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
							insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String) reqData.get(0), new String[] { "DTBID" });
						else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
							insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String) reqData.get(0), new String[] { "dtbId" });
						else
							insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) reqData.get(0));
					} catch (Throwable t)
					{
							insertResult = -1;
							Logger.log("Error in insertDTBQueryMpesaAndAirtelB2c inner catch", "DTBIntegration.java", "DTBIntegration",
									t, Logger.CRITICAL, (String) reqData.get(0));
					}
				} 
				catch (Throwable t) 
				{
					Logger.log("Error in insertDTBQueryMpesaAndAirtelB2c", "DTBIntegration.java", "DTBIntegration", t,
							Logger.CRITICAL, (String) reqData.get(0));
					insertResult = -1;
				} finally {
					insQry = null;
					params = null;
					paramTypes = null;
				}
				return insertResult;
			}
		
		public int updateDTBQueryMpesaAndAirtelB2c(ArrayList reqData) 
		{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer updQry = new StringBuffer();
			int updateResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));

			try
			{
				updQry.append(" UPDATE	dtbGetMpesaB2cAPIReqResDtls SET		     ");
				updQry.append("			apiResponse					= ? ,		 ");// 3
				updQry.append("			apiStatus					= ? ,		 ");// 4
				updQry.append("			errorDescription 			= ? ,        ");// 5
				updQry.append("			externalRef    			    = ? ,        ");// 6
				updQry.append("			errorCode	     	        = ? ,		 ");// 7
				updQry.append("			status	     	            = ? ,		 ");// 8
				updQry.append("			responseMessage	     	    = ? ,		 ");// 9
				updQry.append("			updatedBy					= ? ,		 ");// 1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		 ");// 10
				updQry.append(" WHERE	groupId						= ? 		 ");// 0
				updQry.append(" 	AND	dtbId						= ? 	     ");// 2

				params = new ArrayList<Object>();
				paramTypes = new ArrayList<Integer>();

				params.add((String) reqData.get(3));
				paramTypes.add(0);
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				params.add((String) reqData.get(5));
				paramTypes.add(0);
				params.add((String) reqData.get(6));
				paramTypes.add(0);
				params.add((String) reqData.get(7));
				paramTypes.add(0);
				params.add((String) reqData.get(8));
				paramTypes.add(0);
				params.add((String) reqData.get(9));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(10));
				paramTypes.add(0);
				params.add((String) reqData.get(0));
				paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);
					
				try
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
				} 
				catch (Throwable t)
				{
					Logger.log("Error in updateDTBQueryMpesaAndAirtelB2c", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
					updateResult = -1;
				}
			} 
			catch (Throwable t) 
			{
					Logger.log("Error in updateDTBQueryMpesaAndAirtelB2c", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,
							(String) reqData.get(0));
					updateResult = -1;
			} 
			finally 
			{
					updQry = null;
					params = null;
					paramTypes = null;
				
			}
				return updateResult;
		}
		
		public int insertDtbWorldCheckAML(ArrayList reqData)
		{     
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			int insertResult				= -1;		
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
				try
				{		
					insQry.append(" INSERT INTO dtbWorldCheckAMLReqResDtls( "); 
					insQry.append("			groupId,					    ");//0
					insQry.append("			rgtn,					    	");//1
					insQry.append("			apiMethodType,					");//2
					insQry.append("			apiURL,							");//3
					insQry.append("			apiRequest,						");//4		
					insQry.append("			createdBy,						");//1
					insQry.append("			createdDate,					");
					insQry.append("			createdUlId )	VALUES	(		");//5
					insQry.append("		      ?,							");//0
					insQry.append("		      ?,							");//1
					insQry.append("		      ?,							");//2
					insQry.append("		      ?,			    			");//3
					insQry.append("		      ?,			    			");//4
					insQry.append("		      ?,							");//1
					insQry.append("		 " +currentdatetime+" ,				");
					insQry.append("		      ?				)				");//5

					params.add((String)reqData.get(0));
					paramTypes.add(0);
					params.add((String)reqData.get(1));
					paramTypes.add(0);
					params.add((String)reqData.get(2));
					paramTypes.add(0);
					params.add((String)reqData.get(3));
					paramTypes.add(0);
					params.add((String)reqData.get(4));
					paramTypes.add(0);
					params.add((String)reqData.get(1));
					paramTypes.add(0);
					params.add((String)reqData.get(5));
					paramTypes.add(0);

					try 
					{
						if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
							insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
						else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
							insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "dtbId" });
						else
							insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
					}
					catch (Throwable t) 
					{
						insertResult = -1;
						Logger.log("Error in insertDtbWorldCheckAML inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in insertDtbWorldCheckAML", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
		
		public int updateDtbWorldCheckAML(ArrayList reqData)
		{      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			
			try
			{
				updQry.append(" UPDATE	dtbWorldCheckAMLReqResDtls SET		");
				updQry.append("			apiResponse					= ? ,		");//3			
				updQry.append("			apiStatus					= ? ,		");//4 
				updQry.append("			responseStatus				= ? ,		");//5
				updQry.append("			caseSystemId				= ? ,		");//6
				updQry.append("			errorCode			     	= ? ,		");//7
				updQry.append("			errorDescription		    = ? ,		");//8
				updQry.append("			updatedBy					= ? ,		");//1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		");//9
				updQry.append(" WHERE	groupId						= ? 		");//0 
				updQry.append(" 	AND	rgtn						= ? 	    ");//1
				updQry.append(" 	AND	dtbId						= ? 	    ");//2
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)reqData.get(3));
				paramTypes.add(0);
				params.add((String)reqData.get(4));
				paramTypes.add(0);
				params.add((String)reqData.get(5));
				paramTypes.add(0);
				params.add((String)reqData.get(6));
				paramTypes.add(0);
				params.add((String)reqData.get(7));
				paramTypes.add(0);
				params.add((String)reqData.get(8));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(9));
				paramTypes.add(0);
				params.add((String)reqData.get(0));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateDtbWorldCheckAML", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
					updateResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateDtbWorldCheckAML", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	public int insertDTBQueryWorldCheckRetriveRecord(ArrayList reqData) {
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer insQry = new StringBuffer();
			int insertResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository
					.getCurrentDatetime((String) reqData.get(0));
			try {
				insQry.append(" INSERT INTO dtbworldCheckRetriveRecordAPIReqResDtls(  ");
				insQry.append("			groupId,					    ");// 0
				insQry.append("			userId,					    	");// 1
				insQry.append("			rgtn,					    	");// 2
				insQry.append("			referenceID,					");// 3
				insQry.append("			apiMethodType,					");// 4
				insQry.append("			apiURL,							");// 5
				insQry.append("			apiRequest,						");// 6
				insQry.append("			createdBy,						");// 1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId )	VALUES	(		");// 7
				insQry.append("		      ?,							");// 0
				insQry.append("		      ?,							");// 1
				insQry.append("		      ?,							");// 2
				insQry.append("		      ?,			    			");// 3
				insQry.append("		      ?,			    			");// 4
				insQry.append("		      ?,			    			");// 5
				insQry.append("		      ?,			    			");// 6
				insQry.append("		      ?,							");// 1
				insQry.append("		 " + currentdatetime + " ,			");
				insQry.append("		      ?	)							");// 7

				params.add((String) reqData.get(0));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);
				params.add((String) reqData.get(3));
				paramTypes.add(0);
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				params.add((String) reqData.get(5));
				paramTypes.add(0);
				params.add((String) reqData.get(6));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(7));
				paramTypes.add(0);

				try 
			     {
					if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes,(String) reqData.get(0), new String[] { "DTBID" });
					else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes,(String) reqData.get(0), new String[] { "dtbId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) reqData.get(0));
				} catch (Throwable t) {
					insertResult = -1;
					Logger.log("Error in insertDTBQueryWorldCheckRetriveRecord inner catch", "DTBIntegration.java","DTBIntegration", t, Logger.CRITICAL, (String) reqData.get(0));
				}
			} catch (Throwable t){
				Logger.log("Error in insertDTBQueryWorldCheckRetriveRecord", "DTBIntegration.java", "DTBIntegration", t,Logger.CRITICAL, (String) reqData.get(0));
				insertResult = -1;
			} finally
			{
				insQry = null;
				params = null;
				paramTypes = null;
			}
			return insertResult;
		}

		public int updateDTBQueryWorldCheckRetriveRecord(ArrayList reqData) {
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer updQry = new StringBuffer();
			int updateResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository
					.getCurrentDatetime((String) reqData.get(0));

			try {
				updQry.append(" UPDATE	dtbworldCheckRetriveRecordAPIReqResDtls SET	");
				updQry.append("			apiResponse					= ? ,		");// 3
				updQry.append("			apiStatus					= ? ,		");// 4
				updQry.append("			active					    = ? ,		");// 5
				updQry.append("			errorDescription	     	= ? ,		");// 6
				updQry.append("			errorCode				    = ? ,		");// 7
				updQry.append("			updatedBy					= ? ,		");// 1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		");// 8
				updQry.append("     WHERE groupId					= ? 		");// 0
				updQry.append(" 	AND	dtbId						= ? 	    ");// 2

				params = new ArrayList<Object>();
				paramTypes = new ArrayList<Integer>();

				params.add((String) reqData.get(3));
				paramTypes.add(0);
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				params.add((String) reqData.get(5));
				paramTypes.add(0);
				params.add((String) reqData.get(6));
				paramTypes.add(0);
				params.add((String) reqData.get(7));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(8));
				paramTypes.add(0);
				params.add((String) reqData.get(0));
				paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);

				try {
					updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
				} catch (Throwable t) {
					Logger.log("Error in updateDTBQueryWorldCheckRetriveRecord", "DTBIntegration.java", "DTBIntegration",t, Logger.CRITICAL, (String) reqData.get(0));
					updateResult = -1;
				}
			} catch (Throwable t) {
				Logger.log("Error in updateDTBQueryWorldCheckRetriveRecord", "DTBIntegration.java", "DTBIntegration", t,Logger.CRITICAL, (String) reqData.get(0));
				updateResult = -1;
			} finally
			{
				updQry = null;
				params = null;
				paramTypes = null;
			}
			return updateResult;
		}	
		
		public int insertDtbTxnWorldCheckDtls(ArrayList reqData) 
		{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer insQry = new StringBuffer();
			int insertResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
			try 
			{
			    insQry.append("INSERT INTO worldCheckTransactionDetails ( ");
			    insQry.append("groupId, 					");// 0
			    insQry.append("userId, 						");// 1
			    insQry.append("rgtn, 						");// 2
			    insQry.append("wcParty, 					");// 3
			    insQry.append("wcApiStatus, 				");// 4
			    insQry.append("caseId,	 					");// 5
			    insQry.append("resultId, 					");// 6
			    insQry.append("referenceId, 				");// 7
			    insQry.append("matchedTerm, 				");// 8
			    insQry.append("matchStrength, 				");// 9
			    insQry.append("matchScore,  				");// 10
			    insQry.append("category,  					");// 11
			    insQry.append("subCategory,  				");// 12
			    insQry.append("pepStatus,  					");// 13
			    insQry.append("providerType,  				");// 14
			    insQry.append("resolutionRemark,  			");// 15
			    insQry.append("gender, 						");// 16
			    insQry.append("dateOfBirth, 				");// 17
			    insQry.append("placeOfBirth, 				");// 18
			    insQry.append("citizenship, 				");// 19
			    insQry.append("idNumber, 					");// 20
			    insQry.append("idType, 						");// 21
			    insQry.append("idIssuer,					");// 22
			    insQry.append("entityCreationDate , 		");// 23
			    insQry.append("entityModificationDate ,		");// 24
			    insQry.append("caseScreeningState , 		");// 25
			    insQry.append("primaryName, 				");// 26
			    insQry.append("allIdDetails, 				");// 27
			    insQry.append("createdBy, 					");// 01
			    insQry.append("createdDate, 				");                  
				insQry.append("createdUlId )	VALUES	(   ");// 27
				insQry.append("		      ?,							");// 0
				insQry.append("		      ?,							");// 1
				insQry.append("		      ?,							");// 2
				insQry.append("		      ?,			    			");// 3
				insQry.append("		      ?,			    			");// 4
				insQry.append("		      ?,			    			");// 5
				insQry.append("		      ?,			    			");// 6
				insQry.append("		      ?,							");// 7
				insQry.append("		      ?,							");// 8
				insQry.append("		      ?,							");// 9
				insQry.append("		      ?,							");// 10
				insQry.append("		      ?,			    			");// 11
				insQry.append("		      ?,			    			");// 12
				insQry.append("		      ?,			    			");// 13
				insQry.append("		      ?,			    			");// 14
				insQry.append("		      ?,							");// 15
				insQry.append("		      ?,							");// 16
				insQry.append("		      ?,							");// 17
				insQry.append("		      ?,							");// 18
				insQry.append("		      ?,							");// 19
				insQry.append("		      ?,							");// 20
				insQry.append("		      ?,							");// 21
				insQry.append("		      ?,							");// 22
				insQry.append("		      ?,							");// 23
				insQry.append("		      ?,							");// 24
				insQry.append("		      ?,							");// 25
				insQry.append("		      ?,							");// 26
				insQry.append("		      ?,							");// 27
				insQry.append("		      ?,							");// 01
				insQry.append("		 " + currentdatetime + " ,			");
				insQry.append("		      ?	)							");// 28

				params.add((String) reqData.get(0));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);
				params.add((String) reqData.get(3));
				paramTypes.add(0);
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				params.add((String) reqData.get(5));
				paramTypes.add(0);
				params.add((String) reqData.get(6));
				paramTypes.add(0);
				params.add((String) reqData.get(7));
				paramTypes.add(0);
				params.add((String) reqData.get(8));
				paramTypes.add(0);
				params.add((String) reqData.get(9));
				paramTypes.add(0);
				params.add((String) reqData.get(10));
				paramTypes.add(0);
				params.add((String) reqData.get(11));
				paramTypes.add(0);
				params.add((String) reqData.get(12));
				paramTypes.add(0);
				params.add((String) reqData.get(13));
				paramTypes.add(0);
				params.add((String) reqData.get(14));
				paramTypes.add(0);
				params.add((String) reqData.get(15));
				paramTypes.add(0);
				params.add((String) reqData.get(16));
				paramTypes.add(0);
				params.add((String) reqData.get(17));
				paramTypes.add(0);
				params.add((String) reqData.get(18));
				paramTypes.add(0);
				params.add((String) reqData.get(19));
				paramTypes.add(0);
				params.add((String) reqData.get(20));
				paramTypes.add(0);
				params.add((String) reqData.get(21));
				paramTypes.add(0);
				params.add((String) reqData.get(22));
				paramTypes.add(0);
				params.add((String) reqData.get(23));
				paramTypes.add(0);
				params.add((String) reqData.get(24));
				paramTypes.add(0);
				params.add((String) reqData.get(25));
				paramTypes.add(0);
				params.add((String) reqData.get(26));
				paramTypes.add(0);
				params.add((String) reqData.get(27));
				paramTypes.add(0);
				params.add((String) reqData.get(01));
				paramTypes.add(0);
				params.add((String) reqData.get(28));
				paramTypes.add(0);

				try 
			    {
					if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes,(String) reqData.get(0), new String[] { "DTBID" });
					else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes,(String) reqData.get(0), new String[] { "DTBID" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) reqData.get(0));
				} 
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertDtbTxnWorldCheckDtls inner catch", "DTBIntegration.java","DTBIntegration", t, Logger.CRITICAL, (String) reqData.get(0));
				}
			} 
			catch (Throwable t)
			{
				Logger.log("Error in insertDtbTxnWorldCheckDtls", "DTBIntegration.java", "DTBIntegration", t,Logger.CRITICAL, (String) reqData.get(0));
				insertResult = -1;
			} 
			finally
			{
				insQry = null;
				params = null;
				paramTypes = null;
			}
			return insertResult;
		}
		
		public int insertDTBRtgsQueryFtContract(ArrayList reqData) 
		{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer insQry = new StringBuffer();
			int insertResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
			
			try 
			{
				insQry.append(" INSERT INTO dtbGetRtgFtContAPIReqResDtls( ");
				insQry.append("			groupId,					    ");// 0
				insQry.append("			tfpin,					    	");// 1
				insQry.append("			refNo,					    	");// 2
				insQry.append("			apiMethodType,					");// 3
				insQry.append("			apiURL,							");// 4
				insQry.append("			apiRequest,						");// 5
				insQry.append("			createdBy,						");// 1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId )	VALUES	(		");// 6
				insQry.append("		      ?,							");// 0
				insQry.append("		      ?,							");// 1
				insQry.append("		      ?,							");// 2
				insQry.append("		      ?,			    			");// 3
				insQry.append("		      ?,			    			");// 4
				insQry.append("		      ?,							");// 5
				insQry.append("		      ?,							");// 1
				insQry.append("		 " + currentdatetime + " ,			");
				insQry.append("		      ?)							");// 6

				params.add((String) reqData.get(0));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);
				params.add((String) reqData.get(3));
				paramTypes.add(0);
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				params.add((String) reqData.get(5));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(6));
				paramTypes.add(0);

				try 
				{
					if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String) reqData.get(0), new String[] { "DTBID" });
					else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String) reqData.get(0), new String[] { "dtbId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) reqData.get(0));
				} 
				catch (Throwable t)
				{
							insertResult = -1;
							Logger.log("Error in insertDTBRtgsQueryFtContract inner catch", "DTBIntegration.java", "DTBIntegration",
									t, Logger.CRITICAL, (String) reqData.get(0));
				}
			} 
			catch (Throwable t) 
			{
					Logger.log("Error in insertDTBRtgsQueryFtContract", "DTBIntegration.java", "DTBIntegration", t,
							Logger.CRITICAL, (String) reqData.get(0));
					insertResult = -1;
			} 
			finally 
			{
					insQry = null;
					params = null;
					paramTypes = null;
			}
			return insertResult;
		}
		
		public int updateDTBRtgsQueryFtContract(ArrayList reqData) 
		{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer updQry = new StringBuffer();
			int updateResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));

			try
			{
				updQry.append(" UPDATE	dtbGetRtgFtContAPIReqResDtls SET    ");
				updQry.append("			apiResponse					= ? ,		 ");// 3
				updQry.append("			apiStatus					= ? ,		 ");// 4
				updQry.append("			externalRef 			    = ? ,		 ");// 5
				updQry.append("			errorDescription 			= ? ,        ");// 6
				updQry.append("			errorCode	     	        = ? ,		 ");// 7
				updQry.append("			status	     	            = ? ,		 ");// 8
				updQry.append("			updatedBy					= ? ,		 ");// 1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		 ");// 9
				updQry.append(" WHERE	groupId						= ? 		 ");// 0
				updQry.append(" 	AND	dtbId						= ? 	     ");// 2

				params = new ArrayList<Object>();
				paramTypes = new ArrayList<Integer>();

				params.add((String) reqData.get(3));
				paramTypes.add(0);
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				params.add((String) reqData.get(5));
				paramTypes.add(0);
				params.add((String) reqData.get(6));
				paramTypes.add(0);
				params.add((String) reqData.get(7));
				paramTypes.add(0);
				params.add((String) reqData.get(8));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(9));
				paramTypes.add(0);
				params.add((String) reqData.get(0));
				paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);
					
				try
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
				} 
				catch (Throwable t)
				{
					Logger.log("Error in updateDTBRtgsQueryFtContract", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
					updateResult = -1;
				}
			} 
			catch (Throwable t) 
			{
					Logger.log("Error in updateDTBRtgsQueryFtContract", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,
							(String) reqData.get(0));
					updateResult = -1;
			} 
			finally 
			{
					updQry = null;
					params = null;
					paramTypes = null;
				
			}
				return updateResult;
		}
		
		public int insertDTBSendRtgsRequest(ArrayList reqData) 
		{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer insQry = new StringBuffer();
			int insertResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
			
			try 
			{
				insQry.append(" INSERT INTO dtbGetSendRtgsAPIReqResDtls( ");
				insQry.append("			groupId,					    ");// 0
				insQry.append("			tfpin,					    	");// 1
				insQry.append("			debitAcc,					    ");// 2
				insQry.append("			debitBranch,					");// 3
				insQry.append("			debitAmount,					");// 4
				insQry.append("			debitCurrency,					");// 5
				insQry.append("			creditCurrency,					");// 6
				insQry.append("			externalRef,					");// 7
				insQry.append("			apiMethodType,					");// 8
				insQry.append("			apiURL,							");// 9
				insQry.append("			apiRequest,						");// 10
				insQry.append("			createdBy,						");// 1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId )	VALUES	(		");// 11
				insQry.append("		      ?,							");// 0
				insQry.append("		      ?,							");// 1
				insQry.append("		      ?,							");// 2
				insQry.append("		      ?,			    			");// 3
				insQry.append("		      ?,			    			");// 4
				insQry.append("		      ?,							");// 5
				insQry.append("		      ?,							");// 6
				insQry.append("		      ?,							");// 7
				insQry.append("		      ?,							");// 8
				insQry.append("		      ?,							");// 9
				insQry.append("		      ?,							");// 10
				insQry.append("		      ?,							");// 1
				insQry.append("		 " + currentdatetime + " ,			");
				insQry.append("		      ?)							");// 11

				params.add((String) reqData.get(0));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);
				params.add((String) reqData.get(3));
				paramTypes.add(0);
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				params.add((String) reqData.get(5));
				paramTypes.add(0);
				params.add((String) reqData.get(6));
				paramTypes.add(0);
				params.add((String) reqData.get(7));
				paramTypes.add(0);
				params.add((String) reqData.get(8));
				paramTypes.add(0);
				params.add((String) reqData.get(9));
				paramTypes.add(0);
				params.add((String) reqData.get(10));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(11));
				paramTypes.add(0);

					try 
					{
						if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
							insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String) reqData.get(0), new String[] { "DTBID" });
						else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
							insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String) reqData.get(0), new String[] { "dtbId" });
							else
								insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) reqData.get(0));
					} catch (Throwable t)
					{
							insertResult = -1;
							Logger.log("Error in insertDTBSendRtgsRequest inner catch", "DTBIntegration.java", "DTBIntegration",
									t, Logger.CRITICAL, (String) reqData.get(0));
					}
				} 
				catch (Throwable t) 
				{
					Logger.log("Error in insertDTBSendRtgsRequest", "DTBIntegration.java", "DTBIntegration", t,
							Logger.CRITICAL, (String) reqData.get(0));
					insertResult = -1;
				} 
			finally 
			{
					insQry = null;
					params = null;
					paramTypes = null;
			}
		return insertResult;
	}
		
	public int updateDTBSendRtgsRequest(ArrayList reqData) 
	{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer updQry = new StringBuffer();
			int updateResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));

			try
			{
				updQry.append(" UPDATE	dtbGetSendRtgsAPIReqResDtls SET    ");
				updQry.append("			apiResponse					= ? ,		 ");// 3
				updQry.append("			apiStatus					= ? ,		 ");// 4
				updQry.append("			cbsRef 			            = ? ,		 ");// 5
				updQry.append("			errorDescription 			= ? ,        ");// 6
				updQry.append("			errorCode	     	        = ? ,		 ");// 7
				updQry.append("			status	     	            = ? ,		 ");// 8
				updQry.append("			updatedBy					= ? ,		 ");// 1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		 ");// 9
				updQry.append(" WHERE	groupId						= ? 		 ");// 0
				updQry.append(" 	AND	dtbId						= ? 	     ");// 2

				params = new ArrayList<Object>();
				paramTypes = new ArrayList<Integer>();

				params.add((String) reqData.get(3));
				paramTypes.add(0);
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				params.add((String) reqData.get(5));
				paramTypes.add(0);
				params.add((String) reqData.get(6));
				paramTypes.add(0);
				params.add((String) reqData.get(7));
				paramTypes.add(0);
				params.add((String) reqData.get(8));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(9));
				paramTypes.add(0);
				params.add((String) reqData.get(0));
				paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);
					
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
			} 
			catch (Throwable t)
			{
				Logger.log("Error in updateDTBSendRtgsRequest", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in updateDTBSendRtgsRequest", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
					updateResult = -1;
		} 
		finally 
		{
					updQry = null;
					params = null;
					paramTypes = null;
				
		}
		return updateResult;
	}
	
	public int updateworldCheckRetIdenDtls(ArrayList reqData) 
	{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer updQry = new StringBuffer();
			int updateResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));

			try
			{
				updQry.append(" UPDATE	worldCheckTransactionDetails SET    ");
				updQry.append("			spIntCategory				= ? ,		 ");// 4
				updQry.append("			address1					= ? ,		 ");// 5
				updQry.append("			address2 			    	= ? ,		 ");// 6
				updQry.append("			address3 					= ? ,        ");// 7
				updQry.append("			address4	     	        = ? ,		 ");// 8
				updQry.append("			address5	     	        = ? ,		 ");// 9
				updQry.append("			biography					= ? ,		 ");// 10
				updQry.append("			identification 			    = ? ,		 ");// 11
				updQry.append("			unknownDetails 				= ? ,        ");// 12
				updQry.append("			noteDetails 				= ? ,        ");// 13
				updQry.append("			reportsDetails	     	    = ? ,		 ");// 14
				updQry.append("			aliasFullName	     	    = ? ,		 ");// 15
				updQry.append("			allRoles	     	    	= ? ,		 ");// 16
				updQry.append("			weblinks	     	    	= ? ,		 ");// 17
				updQry.append("			allAssociates	     	    = ? ,		 ");// 18
				updQry.append("			fullAddress		     	    = ? ,		 ");// 19
				updQry.append("			placeOfBirth		     	= ? ,		 ");// 20
				updQry.append("			scriptName		     		= ? ,		 ");// 21
				updQry.append("			subCategory		     		= ? ,		 ");// 22
				updQry.append("			pepSubCategory		     	= ? ,		 ");// 23
				updQry.append("			spInteCategoryKeywords     	= ? ,		 ");// 24
				updQry.append("			allPosition     			= ? ,		 ");// 25
				updQry.append("			isRetIdenCalled	     	    = ? ,		 ");// 26
				updQry.append("			updatedBy					= ? ,		 ");// 1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		 ");// 27
				updQry.append(" WHERE	groupId						= ? 		 ");// 0
				updQry.append(" 	AND	userId						= ? 	     ");// 1
				updQry.append(" 	AND	rgtn						= ? 	     ");// 2
				updQry.append(" 	AND	referenceId					= ? 	     ");// 3

				params = new ArrayList<Object>();
				paramTypes = new ArrayList<Integer>();
				
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				params.add((String) reqData.get(5));
				paramTypes.add(0);
				params.add((String) reqData.get(6));
				paramTypes.add(0);
				params.add((String) reqData.get(7));
				paramTypes.add(0);
				params.add((String) reqData.get(8));
				paramTypes.add(0);
				params.add((String) reqData.get(9));
				paramTypes.add(0);
				params.add((String) reqData.get(10));
				paramTypes.add(0);
				params.add((String) reqData.get(11));
				paramTypes.add(0);
				params.add((String) reqData.get(12));
				paramTypes.add(0);
				params.add((String) reqData.get(13));
				paramTypes.add(0);
				params.add((String) reqData.get(14));
				paramTypes.add(0);
				params.add((String) reqData.get(15));
				paramTypes.add(0);
				params.add((String) reqData.get(16));
				paramTypes.add(0);
				params.add((String) reqData.get(17));
				paramTypes.add(0);
				params.add((String) reqData.get(18));
				paramTypes.add(0);
				params.add((String) reqData.get(19));
				paramTypes.add(0);
				params.add((String) reqData.get(20));
				paramTypes.add(0);
				params.add((String) reqData.get(21));
				paramTypes.add(0);
				params.add((String) reqData.get(22));
				paramTypes.add(0);
				params.add((String) reqData.get(23));
				paramTypes.add(0);
				params.add((String) reqData.get(24));
				paramTypes.add(0);
				params.add((String) reqData.get(25));
				paramTypes.add(0);
				params.add((String) reqData.get(26));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(27));
				paramTypes.add(0);
				params.add((String) reqData.get(0));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);
				params.add((String) reqData.get(3));
				paramTypes.add(0);
					
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
			} 
			catch (Throwable t)
			{
				Logger.log("Error in updateworldCheckRetIdenDtls", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in updateworldCheckRetIdenDtls", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
					updateResult = -1;
		} 
		finally 
		{
			updQry = null;
			params = null;
			paramTypes = null;
				
		}
		return updateResult;
	}
	
	public int updateworldCheckFlag(ArrayList reqData) 
	{
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer updQry = new StringBuffer();
			int updateResult = -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));

			try
			{
				updQry.append(" UPDATE	TransactionStatusDetails SET    ");
				updQry.append("			workflowpage				= ? ,		 ");// 3
				updQry.append("			updatedBy					= ? ,		 ");// 1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		 ");// 4
				updQry.append(" WHERE	rgtn						= ? 		 ");// 2
				//updQry.append(" 	AND	rgtn						= ? 	     ");// 2

				params = new ArrayList<Object>();
				paramTypes = new ArrayList<Integer>();
				
				params.add((String) reqData.get(3));
				paramTypes.add(0);
				params.add((String) reqData.get(1));
				paramTypes.add(0);
				params.add((String) reqData.get(4));
				paramTypes.add(0);
				//params.add((String) reqData.get(0));
				//paramTypes.add(0);
				params.add((String) reqData.get(2));
				paramTypes.add(0);
					
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
			} 
			catch (Throwable t)
			{
				Logger.log("Error in updateworldCheckFlag", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in updateworldCheckFlag", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
					updateResult = -1;
		} 
		finally 
		{
			updQry = null;
			params = null;
			paramTypes = null;
				
		}
		return updateResult;
	}
	
	//insertDTBUCurrencyExchange
	
	public int insertDTBUCurrencyExchange(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			try
			{		
				insQry.append(" INSERT INTO dtbUGCurrencyExchangeAPIReqRes(  "); 
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			apiMethodType,					");//2
				insQry.append("			apiURL,							");//3
				insQry.append("			apiRequest,						");//4
				insQry.append("			toCurrency,						");//5
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId )	VALUES	(		");//6
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,							");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
				insQry.append("		      ?,							");//5
				insQry.append("		      ?,							");//1
				insQry.append("		 " + currentdatetime +" ,			");
				insQry.append("		      ?			)					");//6 
	
				params.add((String)reqData.get(0));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(2));
				paramTypes.add(0);
				params.add((String)reqData.get(3));
				paramTypes.add(0);
				params.add((String)reqData.get(4));
				paramTypes.add(0);
				params.add((String)reqData.get(5));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(6));
				paramTypes.add(0);
			
				try 
				{
					if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
					else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "dtbId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertDTBUCurrencyExchange inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertDTBUCurrencyExchange", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	//updateDTBQueryAccount
	public int updateDTBUCurrencyExchange(ArrayList reqData) 
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{
			updQry.append(" UPDATE	dtbUGCurrencyExchangeAPIReqRes SET		");
			updQry.append("			apiResponse					= ? ,		");//3			
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			fromCurrency				= ? ,		");//5
			updQry.append("			buyRate	     	            = ? ,	    ");//6
			updQry.append("			saleRate	     	        = ? ,	    ");//7
			updQry.append("			errorDescription		   = ? ,        ");//8
			updQry.append("			errorCode	     	       = ? ,	    ");//9 
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");//10
			updQry.append(" WHERE	groupId						= ? 		");//0 
			updQry.append(" 	AND	dtbId						= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			
			params.add((String)reqData.get(3));
			paramTypes.add(0);
			params.add((String)reqData.get(4));
			paramTypes.add(0);
			params.add((String)reqData.get(5));
			paramTypes.add(0);
			params.add((String)reqData.get(6));
			paramTypes.add(0);
			params.add((String)reqData.get(7));
			paramTypes.add(0);
			params.add((String)reqData.get(8));
			paramTypes.add(0);
			params.add((String)reqData.get(9));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(10));
			paramTypes.add(0);
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateDTBUCurrencyExchange", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateDTBUCurrencyExchange", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	//insertDTBUQuerySmsIntegration
	
	public int insertDTBUSmsIntegration(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
		
		try 
		{
			insQry.append(" INSERT INTO dtbUGSMSIntegrationAPIReqResDtls(  ");
			insQry.append("			groupId,					    ");// 0
			insQry.append("			userId,					    	");// 1
			insQry.append("			apiMethodType,					");// 2
			insQry.append("			apiURL,							");// 3
			insQry.append("			apiRequest,						");// 4
			insQry.append("			vendorTranId,					");// 5
			insQry.append("			mobileNumber,					");// 6
			insQry.append("			message,						");// 7
			insQry.append("			createdBy,						");// 1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");// 8
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,							");// 1
			insQry.append("		      ?,							");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 6
			insQry.append("		      ?,							");// 7
			insQry.append("		      ?,							");// 1
			insQry.append("		 " + currentdatetime + " ,			");
			insQry.append("		      ?)							");// 8

			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
			params.add((String) reqData.get(3));
			paramTypes.add(0);
			params.add((String) reqData.get(4));
			paramTypes.add(0);
			params.add((String) reqData.get(5));
			paramTypes.add(0);
			params.add((String) reqData.get(6));
			paramTypes.add(0);
			params.add((String) reqData.get(7));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(8));
			paramTypes.add(0);

				try 
				{
					if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String) reqData.get(0), new String[] { "DTBID" });
					else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String) reqData.get(0), new String[] { "dtbId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) reqData.get(0));
				} catch (Throwable t)
				{
						insertResult = -1;
						Logger.log("Error in insertDTBUSmsIntegration inner catch", "DTBIntegration.java", "DTBIntegration",
								t, Logger.CRITICAL, (String) reqData.get(0));
				}
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in insertDTBUSmsIntegration", "DTBIntegration.java", "DTBIntegration", t,
						Logger.CRITICAL, (String) reqData.get(0));
				insertResult = -1;
			} 
		finally 
		{
				insQry = null;
				params = null;
				paramTypes = null;
		}
			return insertResult;
	}

		// updateDTBUQuerySmsIntegration
	
	public int updateDTBUSmsIntegration(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));

		try
		{
			updQry.append(" UPDATE	dtbUGSMSIntegrationAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");// 3
			updQry.append("			apiStatus					= ? ,		");// 4
			updQry.append("			statusCode					= ? ,		");// 5
			updQry.append("			reference				    = ? ,		");// 6
			updQry.append("			responseMessage			     = ?,       ");// 7
			updQry.append("			updatedBy					= ? ,		");// 1
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");// 8
			updQry.append(" WHERE	groupId						= ? 		");// 0
			updQry.append(" 	AND	dtbId						= ? 	    ");// 2

			params = new ArrayList<Object>();
			paramTypes = new ArrayList<Integer>();

			params.add((String) reqData.get(3));
			paramTypes.add(0);
			params.add((String) reqData.get(4));
			paramTypes.add(0);
			params.add((String) reqData.get(5));
			paramTypes.add(0);
			params.add((String) reqData.get(6));
			paramTypes.add(0);
			params.add((String) reqData.get(7));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(8));
			paramTypes.add(0);
			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
				
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
			} 
			catch (Throwable t)
			{
				Logger.log("Error in updateDTBUSmsIntegration", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
				Logger.log("Error in updateDTBUSmsIntegration", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,
						(String) reqData.get(0));
				updateResult = -1;
		} 
		finally 
		{
			updQry = null;
			params = null;
			paramTypes = null;
		}
		return updateResult;
	}
		
	//insertDTBUEmailIntegration
		
	public int insertDTBUEmailIntegration(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
		
		try 
		{
			insQry.append(" INSERT INTO dtbUGEmailIntegrationAPIReqResDtls(  ");
			insQry.append("			groupId,	    ");// 0
			insQry.append("			userId,	    	");// 1
			insQry.append("			apiMethodType,	");// 2
			insQry.append("			apiURL,			");// 3
			insQry.append("			apiRequest,		");// 4
			insQry.append("			toReceiver,	    ");// 5
			insQry.append("			fromSender,	    ");// 6
			insQry.append("			type,		    ");// 7
			insQry.append("			message,		");// 8
			insQry.append("			createdBy,		");// 1
			insQry.append("			createdDate,	");
			insQry.append("			createdUlId )	VALUES	(		");// 9
			insQry.append("		      ?,			");// 0
			insQry.append("		      ?,			");// 1
			insQry.append("		      ?,			");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,			");// 5
			insQry.append("		      ?,			");// 6
			insQry.append("		      ?,			");// 7
			insQry.append("		      ?,			");// 8
			insQry.append("		      ?,			");// 1
			insQry.append("		 " + currentdatetime + " ,			");
			insQry.append("		      ?)			");// 9
	
			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
			params.add((String) reqData.get(3));
			paramTypes.add(0);
			params.add((String) reqData.get(4));
			paramTypes.add(0);
			params.add((String) reqData.get(5));
			paramTypes.add(0);
			params.add((String) reqData.get(6));
			paramTypes.add(0);
			params.add((String) reqData.get(7));
			paramTypes.add(0);
			params.add((String) reqData.get(8));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(9));
			paramTypes.add(0);
	
			try 
			{
				if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes,(String) reqData.get(0), new String[] { "DTBID" });
				else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes,(String) reqData.get(0), new String[] { "dtbId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) reqData.get(0));
				} 
			catch (Throwable t)
			{
				insertResult = -1;
				Logger.log("Error in insertDTBUEmailIntegration inner catch", "DTBIntegration.java", "DTBIntegration",t, Logger.CRITICAL, (String) reqData.get(0));
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in insertDTBUEmailIntegration", "DTBIntegration.java", "DTBIntegration", t,Logger.CRITICAL, (String) reqData.get(0));
				insertResult = -1;
		} 
		finally 
		{
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	// updateDTBUEmailIntegration
				
	public int updateDTBUEmailIntegration(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));

		try
		{
			updQry.append(" UPDATE	dtbUGEmailIntegrationAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");// 3
			updQry.append("			apiStatus					= ? ,		");// 4
			updQry.append("			statusCode					= ? ,		");// 5
			updQry.append("			responseMessage				= ? ,		");// 6
			updQry.append("			updatedBy= ? ,							");// 1
			updQry.append("			updatedDate= " + currentdatetime + ",	");
			updQry.append("			updatedUlId= ? 							");// 7
			updQry.append(" WHERE	groupId	= ? 							");// 0
			updQry.append(" 	AND	dtbId	= ? 	    					");// 2
		
			params = new ArrayList<Object>();
			paramTypes = new ArrayList<Integer>();
		
			params.add((String) reqData.get(3));
			paramTypes.add(0);
			params.add((String) reqData.get(4));
			paramTypes.add(0);
			params.add((String) reqData.get(5));
			paramTypes.add(0);
			params.add((String) reqData.get(6));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(7));
			paramTypes.add(0);
			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
				
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
			} 
			catch (Throwable t)
			{
				Logger.log("Error in updateDTBUEmailIntegration", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
				Logger.log("Error in updateDTBUEmailIntegration", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,
						(String) reqData.get(0));
				updateResult = -1;
		} 
		finally 
		{
				updQry = null;
				params = null;
				paramTypes = null;
			
		}
		return updateResult;
	}

//insertDtbDisbursementB2B
	public int insertDtbDisbursementB2B(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
	
		try 
		{
			insQry.append(" INSERT INTO dtbUGDisbursementB2BAPIReqResDtls(  ");
			insQry.append("			groupId,					    ");// 0
			insQry.append("			userId,					    	");// 1
			insQry.append("			apiMethodType,					");// 2
			insQry.append("			apiURL,							");// 3
			insQry.append("			apiRequest,						");// 4
			insQry.append("			beneAccountNumber,				");// 5
			insQry.append("			beneName,					    ");// 6
			insQry.append("			beneMobile,						");// 7
			insQry.append("			beneEmail,						");// 8
			insQry.append("			bicCode,					    ");// 9
			insQry.append("			remitterAccountNumber,			");// 10
			insQry.append("			remitterMobile,					");//11
			insQry.append("			remitterEmail,					");// 12
			insQry.append("			createdBy,						");// 1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");// 13
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,							");// 1
			insQry.append("		      ?,							");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 6
			insQry.append("		      ?,							");// 7
			insQry.append("		      ?,							");// 8
			insQry.append("		      ?,							");// 9
			insQry.append("		      ?,							");// 10
			insQry.append("		      ?,							");// 11
			insQry.append("		      ?,							");// 12
			insQry.append("		      ?,							");// 1
			insQry.append("		 " + currentdatetime + " ,			");
			insQry.append("		      ?)							");// 13
			
			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
			params.add((String) reqData.get(3));
			paramTypes.add(0);
			params.add((String) reqData.get(4));
			paramTypes.add(0);
			params.add((String) reqData.get(5));
			paramTypes.add(0);
			params.add((String) reqData.get(6));
			paramTypes.add(0);
			params.add((String) reqData.get(7));
			paramTypes.add(0);
			params.add((String) reqData.get(8));
			paramTypes.add(0);
			params.add((String) reqData.get(9));
			paramTypes.add(0);
			params.add((String) reqData.get(10));
			paramTypes.add(0);
			params.add((String) reqData.get(11));
			paramTypes.add(0);
			params.add((String) reqData.get(12));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(13));
			paramTypes.add(0);
			
			try 
			{
				if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes,(String) reqData.get(0), new String[] { "DTBID" });
				else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes,(String) reqData.get(0), new String[] { "dtbId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) reqData.get(0));
			} 
			catch (Throwable t)
			{
				insertResult = -1;
					Logger.log("Error in insertDtbDisbursementB2B inner catch", "DTBIntegration.java", "DTBIntegration",
					t, Logger.CRITICAL, (String) reqData.get(0));
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in insertDtbDisbursementB2B", "DTBIntegration.java", "DTBIntegration", t,Logger.CRITICAL, (String) reqData.get(0));
				insertResult = -1;
		} 
		finally 
		{
			insQry = null;
			params = null;
			paramTypes = null;
		}
	return insertResult;
	}
			
	public int updateDtbDisbursementB2B(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
	
		try
		{
			updQry.append(" UPDATE	dtbUGDisbursementB2BAPIReqResDtls SET		");
			updQry.append("apiResponse		= ? ,		");// 3
			updQry.append("apiStatus		= ? ,		");// 4
			updQry.append("serviceRef		= ? ,		");// 5
			updQry.append("errorCode	    = ? ,		");// 6
			updQry.append("errorDescription= ? ,		");// 7
			updQry.append("updatedBy		= ? ,		");// 1
			updQry.append("updatedDate		= " + currentdatetime + ",");
			updQry.append("updatedUlId		= ? 		");// 8
			updQry.append(" WHERE	groupId= ? 			");// 0
			updQry.append(" 	AND	dtbId= ? 	    	");// 2
	
			params = new ArrayList<Object>();
			paramTypes = new ArrayList<Integer>();
	
			params.add((String) reqData.get(3));
			paramTypes.add(0);
			params.add((String) reqData.get(4));
			paramTypes.add(0);
			params.add((String) reqData.get(5));
			paramTypes.add(0);
			params.add((String) reqData.get(6));
			paramTypes.add(0);
			params.add((String) reqData.get(7));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(8));
			paramTypes.add(0);
			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
	
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
			} 
			catch (Throwable t)
			{
				Logger.log("Error in updateDtbDisbursementB2B", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in updateDtbDisbursementB2B", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,
			(String) reqData.get(0));
			updateResult = -1;
		} 
		finally 
		{
			updQry = null;
			params = null;
			paramTypes = null;
		}
		return updateResult;
	}

	public int insertDTBUQueryTransaction(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry	= new StringBuffer();
		int insertResult	= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{		
			insQry.append(" INSERT INTO dtbUQueryTransactionReqResDtls(  "); 
			insQry.append("groupId,		   		");//0
			insQry.append("userId,		    	");//1
			insQry.append("apiMethodType,		");//2
			insQry.append("apiURL,				");//3
			insQry.append("apiRequest,			");//4
			insQry.append("transactionType,		");//5
			insQry.append("bicCode,				");//6
			insQry.append("transactionRef,		");//7
			insQry.append("createdBy,			");//1
			insQry.append("createdDate,			");
			insQry.append("createdUlId ) VALUES	(		");//8
			insQry.append("		      ?,		");//0
			insQry.append("		      ?,		");//1
			insQry.append("		      ?,		");//2
			insQry.append("		      ?,   	 	");//3
			insQry.append("		      ?,  	 	");//4
			insQry.append("		      ?,		");//5
			insQry.append("		      ?,		");//6
			insQry.append("		      ?,		");//7
			insQry.append("		      ?,		");//1
			insQry.append("		 " +currentdatetime+" ,	");
			insQry.append("		      ?)		");//8 
		
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);
			params.add((String)reqData.get(3));
			paramTypes.add(0);
			params.add((String)reqData.get(4));
			paramTypes.add(0);
			params.add((String)reqData.get(5));
			paramTypes.add(0);
			params.add((String)reqData.get(6));
			paramTypes.add(0);
			params.add((String)reqData.get(7));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(8));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "DTBID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "dtbId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertDTBUQueryTransaction inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertDTBUQueryTransaction", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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


	public int updateDTBUQueryTransaction(ArrayList reqData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult 	= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{
			updQry.append(" UPDATE	dtbUQueryTransactionReqResDtls SET		");
			updQry.append("apiResponse		= ? ,		");//3
			updQry.append("apiStatus		= ? ,		");//4 
			updQry.append("responseDescription= ? ,		");//5
			updQry.append("serviceReference= ? ,		");//6
			updQry.append("errorCode	    = ? ,		");//7
			updQry.append("errorDescription	= ? ,		");//8
			updQry.append("updatedBy		= ? ,		");//1
			updQry.append("updatedDate		= " + currentdatetime + ",");
			updQry.append("updatedUlId		= ? 		");//9
			updQry.append(" WHERE	groupId= ? 			");//0 
			updQry.append(" 	AND	userId= ? 	    	");//1
			updQry.append(" 	AND	dtbId= ? 	    	");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)reqData.get(3));
			paramTypes.add(0);
			params.add((String)reqData.get(4));
			paramTypes.add(0);
			params.add((String)reqData.get(5));
			paramTypes.add(0);
			params.add((String)reqData.get(6));
			paramTypes.add(0);
			params.add((String)reqData.get(7));
			paramTypes.add(0);
			params.add((String)reqData.get(8));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(9));
			paramTypes.add(0);
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);

			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateDTBUQueryTransaction", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}	
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateDTBUQueryTransaction", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int insertDtbDisbursementB2W(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
	
		try 
		{
			insQry.append(" INSERT INTO dtbUGDisbursementB2WReqResDtls(  ");
			insQry.append("			groupId,					    ");// 0
			insQry.append("			userId,					    	");// 1
			insQry.append("			apiMethodType,					");// 2
			insQry.append("			apiURL,							");// 3
			insQry.append("			apiRequest,						");// 4
			insQry.append("			beneAccountNumber,				");// 5
			insQry.append("			beneName,					    ");// 6
			insQry.append("			beneMobile,						");// 7
			insQry.append("			beneEmail,						");// 8
			insQry.append("			bicCode,					    ");// 9
			insQry.append("			remitterAccountNumber,			");// 10
			insQry.append("			remitterMobile,					");//11
			insQry.append("			remitterEmail,					");// 12
			insQry.append("			createdBy,						");// 1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");// 13
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,							");// 1
			insQry.append("		      ?,							");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 6
			insQry.append("		      ?,							");// 7
			insQry.append("		      ?,							");// 8
			insQry.append("		      ?,							");// 9
			insQry.append("		      ?,							");// 10
			insQry.append("		      ?,							");// 11
			insQry.append("		      ?,							");// 12
			insQry.append("		      ?,							");// 1
			insQry.append("		 " + currentdatetime + " ,			");
			insQry.append("		      ?)							");// 13
			
			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
			params.add((String) reqData.get(3));
			paramTypes.add(0);
			params.add((String) reqData.get(4));
			paramTypes.add(0);
			params.add((String) reqData.get(5));
			paramTypes.add(0);
			params.add((String) reqData.get(6));
			paramTypes.add(0);
			params.add((String) reqData.get(7));
			paramTypes.add(0);
			params.add((String) reqData.get(8));
			paramTypes.add(0);
			params.add((String) reqData.get(9));
			paramTypes.add(0);
			params.add((String) reqData.get(10));
			paramTypes.add(0);
			params.add((String) reqData.get(11));
			paramTypes.add(0);
			params.add((String) reqData.get(12));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(13));
			paramTypes.add(0);
			
			try 
			{
				if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes,(String) reqData.get(0), new String[] { "DTBID" });
				else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes,(String) reqData.get(0), new String[] { "dtbId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) reqData.get(0));
			} 
			catch (Throwable t)
			{
				insertResult = -1;
					Logger.log("Error in insertDtbDisbursementB2W inner catch", "DTBIntegration.java", "DTBIntegration",
					t, Logger.CRITICAL, (String) reqData.get(0));
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in insertDtbDisbursementB2W", "DTBIntegration.java", "DTBIntegration", t,Logger.CRITICAL, (String) reqData.get(0));
				insertResult = -1;
		} 
		finally 
		{
			insQry = null;
			params = null;
			paramTypes = null;
		}
	return insertResult;
	}
			
	public int updateDtbDisbursementB2W(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
	
		try
		{
			updQry.append(" UPDATE	dtbUGDisbursementB2WReqResDtls SET		");
			updQry.append("apiResponse		= ? ,		");// 3
			updQry.append("apiStatus		= ? ,		");// 4
			updQry.append("serviceRef		= ? ,		");// 5
			updQry.append("errorCode	    = ? ,		");// 6
			updQry.append("errorDescription= ? ,		");// 7
			updQry.append("updatedBy		= ? ,		");// 1
			updQry.append("updatedDate		= " + currentdatetime + ",");
			updQry.append("updatedUlId		= ? 		");// 8
			updQry.append(" WHERE	groupId= ? 			");// 0
			updQry.append(" 	AND	dtbId= ? 	    	");// 2
	
			params = new ArrayList<Object>();
			paramTypes = new ArrayList<Integer>();
	
			params.add((String) reqData.get(3));
			paramTypes.add(0);
			params.add((String) reqData.get(4));
			paramTypes.add(0);
			params.add((String) reqData.get(5));
			paramTypes.add(0);
			params.add((String) reqData.get(6));
			paramTypes.add(0);
			params.add((String) reqData.get(7));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(8));
			paramTypes.add(0);
			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
	
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
			} 
			catch (Throwable t)
			{
				Logger.log("Error in updateDtbDisbursementB2W", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in updateDtbDisbursementB2W", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,
			(String) reqData.get(0));
			updateResult = -1;
		} 
		finally 
		{
			updQry = null;
			params = null;
			paramTypes = null;
		}
		return updateResult;
	}
	
	public int insertDTBUGQueryAccount(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
	
		try 
		{
			insQry.append(" INSERT INTO dtbUGQueryAccReqResDtls(  ");
			insQry.append("			groupId,					    ");// 0
			insQry.append("			userId,					    	");// 1
			insQry.append("			apiMethodType,					");// 2
			insQry.append("			apiURL,							");// 3
			insQry.append("			apiRequest,						");// 4
			insQry.append("			accountNumber,				    ");// 5
			insQry.append("			createdBy,						");// 1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");// 6
			insQry.append("		      ?,							");// 0
			insQry.append("		      ?,							");// 1
			insQry.append("		      ?,							");// 2
			insQry.append("		      ?,			    			");// 3
			insQry.append("		      ?,			    			");// 4
			insQry.append("		      ?,							");// 5
			insQry.append("		      ?,							");// 1
			insQry.append("		 " + currentdatetime + " ,			");
			insQry.append("		      ?)							");// 6
			
			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
			params.add((String) reqData.get(3));
			paramTypes.add(0);
			params.add((String) reqData.get(4));
			paramTypes.add(0);
			params.add((String) reqData.get(5));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(6));
			paramTypes.add(0);
			
			try 
			{
				if ("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes,(String) reqData.get(0), new String[] { "DTBID" });
				else if ("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String) reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes,(String) reqData.get(0), new String[] { "dtbId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) reqData.get(0));
			} 
			catch (Throwable t)
			{
				insertResult = -1;
					Logger.log("Error in insertDTBUGQueryAcc inner catch", "DTBIntegration.java", "DTBIntegration",
					t, Logger.CRITICAL, (String) reqData.get(0));
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in insertDTBUGQueryAcc", "DTBIntegration.java", "DTBIntegration", t,Logger.CRITICAL, (String) reqData.get(0));
				insertResult = -1;
		} 
		finally 
		{
			insQry = null;
			params = null;
			paramTypes = null;
		}
	return insertResult;
	}
			
	public int updateDTBUGQueryAccount(ArrayList reqData) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String) reqData.get(0));
	
		try
		{
			updQry.append(" UPDATE	dtbUGQueryAccReqResDtls SET		");
			updQry.append("apiResponse		= ? ,		");// 3
			updQry.append("apiStatus		= ? ,		");// 4
			updQry.append("errorCode	    = ? ,		");// 5
			updQry.append("errorDescription= ? ,		");// 6
			updQry.append("updatedBy		= ? ,		");// 1
			updQry.append("updatedDate		= " + currentdatetime + ",");
			updQry.append("updatedUlId		= ? 		");// 7
			updQry.append(" WHERE	groupId= ? 			");// 0
			updQry.append(" 	AND	dtbId= ? 	    	");// 2
	
			params = new ArrayList<Object>();
			paramTypes = new ArrayList<Integer>();
	
			params.add((String) reqData.get(3));
			paramTypes.add(0);
			params.add((String) reqData.get(4));
			paramTypes.add(0);
			params.add((String) reqData.get(5));
			paramTypes.add(0);
			params.add((String) reqData.get(6));
			paramTypes.add(0);
			params.add((String) reqData.get(1));
			paramTypes.add(0);
			params.add((String) reqData.get(7));
			paramTypes.add(0);
			params.add((String) reqData.get(0));
			paramTypes.add(0);
			params.add((String) reqData.get(2));
			paramTypes.add(0);
	
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String) reqData.get(0));
			} 
			catch (Throwable t)
			{
				Logger.log("Error in updateDTBUGQueryAccount", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String) reqData.get(0));
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in updateDTBUGQueryAccount", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,
			(String) reqData.get(0));
			updateResult = -1;
		} 
		finally 
		{
			updQry = null;
			params = null;
			paramTypes = null;
		}
		return updateResult;
	}
	
	public int insertDtbIPRS(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			try
			{		
				insQry.append(" INSERT INTO dtbIPRSAPIReqResDtls(   "); 
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			apiMethodType,					");//2
				insQry.append("			apiURL,							");//3
				insQry.append("			apiRequest,						");//4
				insQry.append("			idNumber,					    ");//5
				insQry.append("			serialNumber,					");//6
				insQry.append("			passportNumber,					");//7
				insQry.append("			apiName,						");//8
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId )	VALUES	(		");//9
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,							");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
				insQry.append("		      ?,							");//5
				insQry.append("		      ?,							");//6
				insQry.append("		      ?,							");//7
				insQry.append("		      ?,							");//8
				insQry.append("		      ?,							");//1
				insQry.append("		 " +currentdatetime+" ,				");
				insQry.append("		      ?				)				");//9 


				params.add((String)reqData.get(0));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(2));
				paramTypes.add(0);
				params.add((String)reqData.get(3));
				paramTypes.add(0);
				params.add((String)reqData.get(4));
				paramTypes.add(0);
				params.add((String)reqData.get(5));
				paramTypes.add(0);
				params.add((String)reqData.get(6));
				paramTypes.add(0);
				params.add((String)reqData.get(7));
				paramTypes.add(0);
				params.add((String)reqData.get(8));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(9));
				paramTypes.add(0);

				try 
				{
					if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "apiId" });
					else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "apiId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertDtbIPRS inner catch", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertDtbIPRS", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateDtbIPRS(ArrayList reqData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{
			updQry.append(" UPDATE	dtbIPRSAPIReqResDtls SET						");
			updQry.append("    apiResponse       = ?, 								"); // 3
	        updQry.append("    apiStatus         = ?, 								"); // 4
	        updQry.append("    errorCode         = ?, 								"); // 5
	        updQry.append("    errorMessage      = ?, 								"); // 6
			updQry.append("			updatedBy					= ? ,					");//1
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 					");//7
			updQry.append(" WHERE	groupId						= ? 					");//0 
			updQry.append(" 	AND	apiId						= ? 	   				 ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			params.add((String)reqData.get(3));
			paramTypes.add(0);
			params.add((String)reqData.get(4));
			paramTypes.add(0);
			params.add((String)reqData.get(5));
			paramTypes.add(0);
			params.add((String)reqData.get(6));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);			
			params.add((String)reqData.get(7));
			paramTypes.add(0);
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateDtbIPRS", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateDtbIPRS", "DTBIntegration.java", "DTBIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
