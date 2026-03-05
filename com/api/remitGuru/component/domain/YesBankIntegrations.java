package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class YesBankIntegrations implements Serializable {
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public YesBankIntegrations(){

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
			Logger.log("Error in getApiPropDetails", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, groupId);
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
	public int insertSaveRemitDetails(ArrayList<String> insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO yesbankCreateRemitReqResDtls (	");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			apiRequest,						");//2
			insQry.append("			status,							");//3
			insQry.append("			isActive,						");//
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//5	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//apiRequest	 2
			insQry.append("		      ?,			    			");//status	 2
			insQry.append("		      'Y',			    			");
			insQry.append("		      ?,							");//createdBy	1
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 3
				
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //apiRequest
			paramTypes.add(0);	
			params.add((String)insData.get(3)); //status
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(4)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertSaveRemitDetails inner catch", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertSaveRemitDetails", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	public int updateSaveRemitDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
				updQry.append(" UPDATE yesbankCreateRemitReqResDtls  SET		");
				updQry.append("			apiResponse		= ? ,		");//2							
				updQry.append("			status			= ? ,		");//3
				updQry.append("			statusResponse	= ? ,		");//4
				updQry.append("			statusResponseCode	= ? ,	");//5
				updQry.append("			substatus		= ? ,		");//6
				updQry.append("			substatusCode	= ? ,		");//7
				updQry.append("			micrositeurl	= ? ,		");//8
				updQry.append("			errormessage	= ? ,		");//9
				updQry.append("			updatedBy		= ? ,		");//10
				updQry.append("			updatedDate		= " + currentdatetime + ",");
				updQry.append("			updatedUlId		= ? 		");//11
				updQry.append(" WHERE	yesbCRId		= ? 		");//1

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)insData.get(2));
				paramTypes.add(0);
				params.add((String)insData.get(3));
				paramTypes.add(0);
				params.add((String)insData.get(4));
				paramTypes.add(0);
				params.add((String)insData.get(5));
				paramTypes.add(0);
				params.add((String)insData.get(6));
				paramTypes.add(0);
				params.add((String)insData.get(7));
				paramTypes.add(0);
				params.add((String)insData.get(8));
				paramTypes.add(0);
				params.add((String)insData.get(9));
				paramTypes.add(0);
				params.add((String)insData.get(10));
				paramTypes.add(0);
				params.add((String)insData.get(11));
				paramTypes.add(0);
				params.add((String)insData.get(1));	//txnId
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateSaveRemitDetails", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSaveRemitDetails", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	public int insertTxnDetails(ArrayList<String> insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO yesbankTransactionReqResDtls (	");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			nickname,						");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			status,							");//5
			insQry.append("			isActive,						");
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//6	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//rgtn	 2
			insQry.append("		      ?,			    			");//nickname	 3
			insQry.append("		      ?,			    			");//apirequest 4
			insQry.append("		      ?,			    			");//status 5
			insQry.append("		      'Y',			    			");
			insQry.append("		      ?,							");//createdBy	1
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 6
				
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(3)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(4)); //apiRequest
			paramTypes.add(0);		
			params.add((String)insData.get(5)); //createdUlId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(6)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertTxnDetails inner catch", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertTxnDetails", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	public int updateTxnDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
				updQry.append(" UPDATE yesbankTransactionReqResDtls  SET		");
				updQry.append("			apiResponse		= ? ,		");//2							
				updQry.append("			status			= ? ,		");//3
				updQry.append("			statusResponse	= ? ,		");//4
				updQry.append("			statusResponseCode	= ? ,	");//5
				updQry.append("			substatus		= ? ,		");//6
				updQry.append("			substatusCode	= ? ,		");//7
				updQry.append("			errormessage	= ? ,		");//8
				updQry.append("			updatedBy		= ? ,		");//9
				updQry.append("			updatedDate		= " + currentdatetime + ",");
				updQry.append("			updatedUlId		= ? 		");//10
				updQry.append(" WHERE	yesbTrId		= ? 		");//1

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)insData.get(2));
				paramTypes.add(0);
				params.add((String)insData.get(3));
				paramTypes.add(0);
				params.add((String)insData.get(4));
				paramTypes.add(0);
				params.add((String)insData.get(5));
				paramTypes.add(0);
				params.add((String)insData.get(6));
				paramTypes.add(0);
				params.add((String)insData.get(7));
				paramTypes.add(0);
				params.add((String)insData.get(8));
				paramTypes.add(0);
				params.add((String)insData.get(9));
				paramTypes.add(0);
				params.add((String)insData.get(10));
				paramTypes.add(0);			
				params.add((String)insData.get(1));	//txnId
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateTxnDetails", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnDetails", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	public int updateCheckTxnDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
				updQry.append(" UPDATE yesbankTransactionReqResDtls  SET		");
				updQry.append("			statusApiRequest	= ? ,		");//4							
				updQry.append("			statusApiResponse	= ? 		");//5			
				
				/*updQry.append("			updatedBy		= ? ,		");//8
				updQry.append("			updatedDate		= " + currentdatetime + ",");
				updQry.append("			updatedUlId		= ? 		");//9
				*/
				updQry.append(" WHERE	groupId		= ? 		");//0
				updQry.append(" and 	userId		= ? 		");//1
				updQry.append(" and		rgtn		= ? 		");//2
				updQry.append(" and		nickname	= ? 		");//3

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)insData.get(4));
				paramTypes.add(0);
				params.add((String)insData.get(5));
				paramTypes.add(0);
				params.add((String)insData.get(0));
				paramTypes.add(0);
				params.add((String)insData.get(1));
				paramTypes.add(0);
				params.add((String)insData.get(2));
				paramTypes.add(0);
				params.add((String)insData.get(3));
				paramTypes.add(0);
								
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateCheckTxnDetails", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateCheckTxnDetails", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	public int updateRemitterStatusDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
				updQry.append(" UPDATE  yesbankCreateRemitReqResDtls  SET		");
				updQry.append("			statusApiRequest	= ? ,		");//1							
				updQry.append("			statusApiResponse	= ? 		");//2			
				
				/*updQry.append("			updatedBy		= ? ,		");//8
				updQry.append("			updatedDate		= " + currentdatetime + ",");
				updQry.append("			updatedUlId		= ? 		");//9
				*/
				updQry.append(" WHERE	groupId		= ? 		");//0
				updQry.append(" and		userId		= ? 		");//3
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)insData.get(1));
				paramTypes.add(0);
				params.add((String)insData.get(2));
				paramTypes.add(0);
				params.add((String)insData.get(0));
				paramTypes.add(0);
				params.add((String)insData.get(3));
				paramTypes.add(0);
				
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateRemitterStatusDetails", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateRemitterStatusDetails", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int updatePaymentNotificationDtls(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
				updQry.append(" UPDATE yesbankTransactionReqResDtls  SET		");
							
				updQry.append("			payoutApiRequest = ? ,		");//4									
				updQry.append("			payoutApiResponse = ? 		");//5	
				
				/*
				updQry.append("			updatedBy		= ? ,		");//8
				updQry.append("			updatedDate		= " + currentdatetime + ",");
				updQry.append("			updatedUlId		= ? 		");//9
				*/
				updQry.append(" WHERE	groupId		= ? 		");//0
				updQry.append(" and 	userId		= ? 		");//1
				updQry.append(" and		rgtn		= ? 		");//2		

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)insData.get(3));
				paramTypes.add(0);
				params.add((String)insData.get(4));
				paramTypes.add(0);
				params.add((String)insData.get(0));
				paramTypes.add(0);
				params.add((String)insData.get(1));
				paramTypes.add(0);
				params.add((String)insData.get(2));
				paramTypes.add(0);
				
							
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updatePaymentNotificationDtls", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updatePaymentNotificationDtls", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	public int insertYesBankTransactionDtls(ArrayList<String> insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO yesbankTransactionDetails (	");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			nickname,						");//3
			insQry.append("			errormessage,					");//4
			insQry.append("			statusResponse,					");//5
			insQry.append("			statusResponseCode,				");//6
			insQry.append("			substatus,						");//7
			insQry.append("			substatusCode,					");//8
			insQry.append("			status,							");//9
			insQry.append("			isActive,						");
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//10	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//rgtn	 2
			insQry.append("		      ?,			    			");//nickname	 3
			insQry.append("		      ?,			    			");//errormessage 4
			insQry.append("		      ?,			    			");//statusResponse 5
			insQry.append("		      ?,			    			");//statusResponseCode 6
			insQry.append("		      ?,			    			");//substatus 7
			insQry.append("		      ?,			    			");//substatusCode 8
			insQry.append("		      ?,			    			");//status 9
			insQry.append("		      'Y',			    			");
			insQry.append("		      ?,							");//createdBy	1
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 10
				
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(3)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(4)); //
			paramTypes.add(0);		
			params.add((String)insData.get(5)); //
			paramTypes.add(0);
			params.add((String)insData.get(6)); //
			paramTypes.add(0);		
			params.add((String)insData.get(7)); //
			paramTypes.add(0);
			params.add((String)insData.get(8)); //
			paramTypes.add(0);		
			params.add((String)insData.get(9)); //
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(10)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertYesBankTransactionDtls inner catch", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertYesBankTransactionDtls", "YesBankIntegrations.java", "YesBankIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
}
