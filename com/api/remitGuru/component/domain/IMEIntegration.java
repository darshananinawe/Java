
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class IMEIntegration implements Serializable
{

	SQLRepository repository;
		
	RGUtil rgUtil = new RGUtil();
	
	public IMEIntegration(){
	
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
	
	public int insertIMEGetCalculation(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			try
			{		
				insQry.append(" INSERT INTO imeGetCalculationAPIReqResDtls(  "); 
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			rgtn,						    ");//2
				insQry.append("			paymentType,						");//3
				insQry.append("			quoteType,						");//4
				insQry.append("			amount,						    ");//5
				insQry.append("			recvCountryCode,						    ");//6
				insQry.append("			recvCurrencyCode,						    ");//7
				insQry.append("			apiMethodType,				    ");//8
				insQry.append("			apiURL,						    ");//9
				insQry.append("			apiRequest,					    ");//10
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId )	VALUES	(		");//11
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
				insQry.append("		      ?,							");//10
				insQry.append("		      ?,							");//1
				insQry.append("		 " +currentdatetime+" ,				");
				insQry.append("		      ?				)				");//11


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
				params.add((String)reqData.get(10));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(11));
				paramTypes.add(0);

				try 
				{
					if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "IMEID" });
					else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "imeId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertIMEGetCalculation inner catch", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertIMEGetCalculation", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateIMEGetCalculation(ArrayList reqData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{
			updQry.append(" UPDATE	imeGetCalculationAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3			
			updQry.append("			apiStatus					= ? ,		");//4 
			updQry.append("			exchangeRate				= ? ,		");//5
			updQry.append("			payoutAmount				= ? ,		");//6
			updQry.append("			forexSessionId				= ? ,		");//7
			updQry.append("			serviceCharge				= ? ,		");//8
			updQry.append("			errorDescription	     	= ? ,		");//9
			updQry.append("			errorCode				    = ? ,		");//10
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");//11
			updQry.append(" WHERE	groupId						= ? 		");//0 
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	imeId						= ? 	    ");//2
			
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
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(11));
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
				Logger.log("Error in updateIMEGetCalculation", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateIMEGetCalculation", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int insertIMECreateTxnV2(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			try
			{		
					
				insQry.append(" INSERT INTO imeCreateTransactionV2APIReqResDtls(  "); 
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			rgtn,					        ");//2
				insQry.append("			recvCountryCode,			    ");//3
				insQry.append("			recvCurrencyCode,				");//4
				insQry.append("			paymentType,					");//5
				insQry.append("			forexSessionId,					");//6
				insQry.append("			collectAmt,					    ");//7
				insQry.append("			apiMethodType,				     ");//8
				insQry.append("			apiURL,							");//9
				insQry.append("			apiRequest,					     ");//10
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId )	VALUES	(	    ");//11
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,							");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
				insQry.append("		      ?,							");//5
				insQry.append("		      ?,							");//6
				insQry.append("		      ?,								");//7 
				insQry.append("		      ?,							");//8
				insQry.append("		      ?,								");//9 
				insQry.append("		      ?,								");//10 
				insQry.append("		      ?,							");//1
				insQry.append("		 " +currentdatetime+" ,				");
				insQry.append("		      ?				)				");//11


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
				params.add((String)reqData.get(10));
				paramTypes.add(0);
				params.add((String)reqData.get(1));
				paramTypes.add(0);
				params.add((String)reqData.get(11));
				paramTypes.add(0);

				try 
				{
					if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "IMEID" });
					else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "imeId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertIMECreateTxnV2 inner catch", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertIMECreateTxnV2", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateIMECreateTxnV2(ArrayList reqData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{
			updQry.append(" UPDATE	imeCreateTransactionV2APIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3			
			updQry.append("			apiStatus					= ? ,		");//4 
			updQry.append("			imeRefNo				    = ? ,		");//5
			updQry.append("			errorDescription	     	= ? ,		");//6
			updQry.append("			errorCode				    = ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0 
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	imeId						= ? 	    ");//2
			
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
				Logger.log("Error in updateIMECreateTxnV2", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateIMECreateTxnV2", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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

	public int insertIMEGetTxnStatus(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
			try
			{		
				insQry.append(" INSERT INTO imeGetTxnStatusAPIReqResDtls(  "); 
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			rgtn,					    	");//2
				insQry.append("			imeRefNo,					    ");//3
				insQry.append("			apiMethodType,				     ");//4
				insQry.append("			apiURL,							 ");//5
				insQry.append("			apiRequest,					     ");//6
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
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "IMEID" });
					else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)reqData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "imeId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertIMEGetTxnStatus inner catch", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL,(String)reqData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertIMEGetTxnStatus", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateIMEGetTxnStatus(ArrayList reqData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{
			updQry.append(" UPDATE	imeGetTxnStatusAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3			
			updQry.append("			apiStatus					= ? ,		");//4 
			updQry.append("			imeStatus				   = ? ,		");//5
			updQry.append("			errorDescription	     	= ? ,		");//6
			updQry.append("			errorCode				    = ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0 
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	imeId						= ? 	    ");//2
			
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
				Logger.log("Error in updateIMEGetTxnStatus", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateIMEGetTxnStatus", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateImeTransactionStatus(ArrayList txnData) {
	      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
			try
			{
				updQry.append(" UPDATE	imeTransactionDetails SET			");
				updQry.append("			imerefno					= ? ,		");//4
				updQry.append("			imeTxnStatus				= ? ,		");//5
				updQry.append("			statusCode					= ? ,		");//6
				updQry.append("			subStatusCode				= ? ,		");//7
				updQry.append("			updatedBy					= ? ,		");//1
				updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
				updQry.append("			updatedUlId					= ? 		");//8
				updQry.append(" WHERE	groupId						= ? 		");//0
				updQry.append("     AND userId						= ? 		");//1
				updQry.append(" 	AND	rgtn    					= ? 	    ");//2
				updQry.append(" 	AND	imequoteid				    = ? 	    ");//3
		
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
				params.add((String)txnData.get(3));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateImeTransactionStatus", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
						updateResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateImeTransactionStatus", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateImei2cDataAndStatusCode(ArrayList txnData) {
	      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
			
			try
			{
				updQry.append(" UPDATE	imeTransactionDetails SET			");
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
					Logger.log("Error in updateImei2cDataAndStatusCode", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
					updateResult = -1;
				}				
				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateImei2cDataAndStatusCode", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList checkImeRgtnExists(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn					");
		query.append(" FROM							");
		query.append("		imeTransactionDetails");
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
			Logger.log("Error in checkImeRgtnExists", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int insertImeQuoteTxnDetails(ArrayList txnData) {

		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		ArrayList rgtnExists= new ArrayList();
		
		try
		{
			rgtnExists  = checkImeRgtnExists((String)txnData.get(0),(String)txnData.get(1),(String)txnData.get(2));
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: rgtnExists " , "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL,(String)txnData.get(2));
		}
		
		if (null !=rgtnExists && rgtnExists.size()>0)
		{
			try
			{
				updQry.append(" UPDATE	imeTransactionDetails SET			   ");
				updQry.append("			imequoteid				= ? ,		    ");//3
				updQry.append("			imerate					= ? ,		    ");//4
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
					insertResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateIMEQuote", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
					insertResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateImeTransactionStatus", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
				insQry.append(" INSERT INTO imeTransactionDetails (  ");
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,							");//1
				insQry.append("			rgtn,							");//2
				insQry.append("			imequoteid,					    ");//3
				insQry.append("			imerate,				        ");//4
				insQry.append("			statusCode,						");//5
				insQry.append("			txnRefNo,						");//6
				insQry.append("			recvmodecode,					");//7
				insQry.append("			recvnickname,					");//8
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId  )	VALUES	(		");//9
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,			    			");//1
				insQry.append("		      ?,			    			");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
				insQry.append("		      ?,							");//5
				insQry.append("		      ?,							");//6
				insQry.append("		      ?,							");//7
				insQry.append("		      ?,							");//8
				insQry.append("		      ?,							");//1
				insQry.append("		 " + currentdatetime +" ,			");
				insQry.append("		      ?	)							");//9
			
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
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(9));
				paramTypes.add(0);
					
				try 
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "cqId" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "rgtn" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertIMEQuoteTxnDetails inner catch", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL,(String)txnData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertIMEQuoteTxnDetails", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateIMECancelTxn(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	IMETransactionDetails SET			");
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
				Logger.log("Error in updateIMECancelTxn", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateIMECancelTxn", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateImeBenefitDataAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	ImeTransactionDetails SET			");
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
				Logger.log("Error in updateImeBenefitDataAndStatusCode", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateImeBenefitDataAndStatusCode", "IMEIntegration.java", "IMEIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
