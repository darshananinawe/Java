
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class ARPIntegration implements Serializable
{

	SQLRepository repository;
		
	RGUtil rgUtil = new RGUtil();
	
	public ARPIntegration(){
	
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
			Logger.log("Error in getApiPropDetails", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, groupId);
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
	
	public int insertArpCreateQuote(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{	
			insQry.append(" INSERT INTO arpCreateQuoteReqResDtls (		");
			insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			rgtn,						    ");//2
				insQry.append("			fromCurrency,					");//3
				insQry.append("			toCurrency,						");//4
				insQry.append("			amount,						    ");//5
				insQry.append("			apiMethodType,				    ");//6
				insQry.append("			apiURL,						    ");//7
				insQry.append("			apiRequest,					    ");//8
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
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "arpId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "arpId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertArpCreateQuote inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertArpCreateQuote", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateArpCreateQuote(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
					
					
				updQry.append(" UPDATE	arpCreateQuoteReqResDtls  SET		 ");
				updQry.append("			apiResponse			    = ? ,		 ");//3							
				updQry.append("			apiStatus				= ? ,		 ");//4
				updQry.append("			status				= ? ,		     ");//5
				updQry.append("			quoteId				= ? ,		     ");//6
				updQry.append("			rate				= ? ,		     ");//7
				updQry.append("			expires				= ? ,		     ");//8
				updQry.append("			toAmount				= ? ,		 ");//9
				updQry.append("			errorDescription	= ? ,            ");//10
				updQry.append("			updatedBy					= ? ,		");//1
			    updQry.append("			updatedDate					= " + currentdatetime + ",");
			    updQry.append("			updatedUlId					= ? 		");//11
			    updQry.append(" WHERE	groupId						= ? 		");//0 
			    updQry.append(" 	AND	userId						= ? 	    ");//1
			    updQry.append(" 	AND	arpId						= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//status
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//quoteId
				paramTypes.add(0);
				params.add((String)mcbData.get(7));//rate
				paramTypes.add(0);
				params.add((String)mcbData.get(8)); //expires
				paramTypes.add(0);				
				params.add((String)mcbData.get(9));//toAmount
				paramTypes.add(0);
				params.add((String)mcbData.get(10));//errorDescription
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(11));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//arpId
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateArpCreateQuote", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateArpCreateQuote", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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

	public int insertArpTransaction(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{	
			    insQry.append(" INSERT INTO arpTransactionReqResDtls (		");
			    insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			rgtn,						    ");//2
				insQry.append("			quoteId,					    ");//3
				insQry.append("			recipientId,					");//4
				insQry.append("			apiMethodType,				    ");//5
				insQry.append("			apiURL,						    ");//6
				insQry.append("			apiRequest,					    ");//7
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId )	VALUES	(		");//8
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
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "arpId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "arpId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertArpTransaction inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertArpTransaction", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateArpTransaction(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
					
					
				updQry.append(" UPDATE	arpTransactionReqResDtls  SET		 ");
				updQry.append("			apiResponse			        = ? ,    ");//3							
				updQry.append("			apiStatus				    = ? ,	 ");//4
				updQry.append("			status				        = ? ,    ");//5
				updQry.append("			transactionId			    = ? ,    ");//6
				updQry.append("			arpTxnMsg				    = ? ,    ");//7
				updQry.append("			arpTxnStatus			    = ? ,    ");//8
				updQry.append("			errorDescription	        = ? ,    ");//9
				updQry.append("			updatedBy					= ? ,		");//1
			    updQry.append("			updatedDate					= " + currentdatetime + ",");
			    updQry.append("			updatedUlId					= ? 		");//10
			    updQry.append(" WHERE	groupId						= ? 		");//0 
			    updQry.append(" 	AND	userId						= ? 	    ");//1
			    updQry.append(" 	AND	arpId						= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//status
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//quoteId
				paramTypes.add(0);
				params.add((String)mcbData.get(7));//rate
				paramTypes.add(0);
				params.add((String)mcbData.get(8)); //expires
				paramTypes.add(0);				
				params.add((String)mcbData.get(9));//toAmount
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(10));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//arpId
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateArpTransaction", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateArpTransaction", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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

	public int insertArpTransactionStatus(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{	
			    insQry.append(" INSERT INTO arpTxnStatusReqResDtls (   ");
			    insQry.append("			groupId,					   ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			rgtn,						    ");//2
				insQry.append("			arpRefNo,					    ");//3
				insQry.append("			apiMethodType,				    ");//4
				insQry.append("			apiURL,						    ");//5
				insQry.append("			apiRequest,					    ");//6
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
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "arpId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "arpId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertArpTransactionStatus inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertArpTransactionStatus", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateArpTransactionStatus(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{
					
					
				updQry.append(" UPDATE	arpTxnStatusReqResDtls  SET		     ");
				updQry.append("			apiResponse			    = ? ,		 ");//3							
				updQry.append("			apiStatus				= ? ,		 ");//4
				updQry.append("			status				= ? ,		     ");//5
				updQry.append("			txnStatus				= ? ,		  ");//6
				updQry.append("			errorDescription	= ? ,            ");//7
				updQry.append("			updatedBy					= ? ,		");//1
			    updQry.append("			updatedDate					= " + currentdatetime + ",");
			    updQry.append("			updatedUlId					= ? 		");//8
			    updQry.append(" WHERE	groupId						= ? 		");//0 
			    updQry.append(" 	AND	userId						= ? 	    ");//1
			    updQry.append(" 	AND	arpId						= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//status
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//quoteId
				paramTypes.add(0);
				params.add((String)mcbData.get(7));//rate
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(8));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//arpId
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateArpTransactionStatus", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateArpTransactionStatus", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public int insertCreateRecipientDtls(ArrayList reqData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{	
			    insQry.append(" INSERT INTO arpCreateRecipientReqResDtls (   ");
			    insQry.append("			groupId,					   ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			rgtn,						    ");//2
				insQry.append("			senderId,					    ");//3
				insQry.append("			arpPaymentType,					");//4
				insQry.append("			recvIsoCountryCode,			    ");//5
				insQry.append("			apiMethodType,				    ");//6
				insQry.append("			apiURL,						    ");//7
				insQry.append("			apiRequest,					    ");//8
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
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "arpId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "arpId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertCreateRecipientDtls inner catch", "Integrations.java", "Integrations", t, Logger.CRITICAL,(String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertCreateRecipientDtls", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateArpCreateRecipient(ArrayList mcbData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)mcbData.get(0));
		
		try
		{	
				updQry.append(" UPDATE	arpCreateRecipientReqResDtls  SET		     ");
				updQry.append("			apiResponse			    = ? ,		  ");//3							
				updQry.append("			apiStatus				= ? ,		  ");//4
				updQry.append("			status				= ? ,		      ");//5
				updQry.append("			receipentId				= ? ,		  ");//6
				updQry.append("			responseMsg				= ? ,		  ");//7
				updQry.append("			errorDescription	= ? ,             ");//8
				updQry.append("			updatedBy					= ? ,	  ");//1
			    updQry.append("			updatedDate					= " + currentdatetime + ",");
			    updQry.append("			updatedUlId					= ? 		");//9
			    updQry.append(" WHERE	groupId						= ? 		");//0 
			    updQry.append(" 	AND	userId						= ? 	    ");//1
			    updQry.append(" 	AND	arpId						= ? 	    ");//2

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)mcbData.get(3));//apiResponse
				paramTypes.add(0);
				params.add((String)mcbData.get(4)); //apistatus
				paramTypes.add(0);				
				params.add((String)mcbData.get(5));//status
				paramTypes.add(0);
				params.add((String)mcbData.get(6));//receipentId
				paramTypes.add(0);
				params.add((String)mcbData.get(7));//responseMsg
				paramTypes.add(0);
				params.add((String)mcbData.get(8));//errorDescription
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)mcbData.get(9));//updatedUlId
				paramTypes.add(0);
				params.add((String)mcbData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)mcbData.get(1));//userId
				paramTypes.add(0);
				params.add((String)mcbData.get(2));//arpId
				paramTypes.add(0);
			
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)mcbData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateArpCreateRecipient", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateArpTransactionStatus", "Integrations.java", "Integrations", t, Logger.CRITICAL, (String)mcbData.get(0));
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
	
	public ArrayList checkArpRgtnExists(String groupId, String userId, String rgtn)
	{

		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn					");
		query.append(" FROM							");
		query.append("		arpTransactionDetails");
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
			Logger.log("Error in checkImeRgtnExists", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	
	}
	
	public int insertArpQuoteTxnDetails(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		ArrayList rgtnExists= new ArrayList();
		
		try
		{
			rgtnExists  = checkArpRgtnExists((String)txnData.get(0),(String)txnData.get(1),(String)txnData.get(2));
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: rgtnExists " , "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL,(String)txnData.get(2));
		}
		
		if (null !=rgtnExists && rgtnExists.size()>0)
		{
			try
			{
				updQry.append(" UPDATE	arpTransactionDetails SET			   ");
				updQry.append("			arpquoteid				= ? ,		    ");//3
				updQry.append("			arprate					= ? ,		    ");//4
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
					Logger.log("Error in updateArpQuote", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
					insertResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateArpTransactionStatus", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
				insQry.append(" INSERT INTO arpTransactionDetails (  ");
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,							");//1
				insQry.append("			rgtn,							");//2
				insQry.append("			arpquoteid,					    ");//3
				insQry.append("			arprate,				        ");//4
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
					Logger.log("Error in insertARPQuoteTxnDetails inner catch", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL,(String)txnData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertARPQuoteTxnDetails", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateTransactionStatus(ArrayList txnData)
	{ 
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
	
		try
		{
			updQry.append(" UPDATE	arpTransactionDetails SET			    ");
			updQry.append("			arpQuoteId					= ? ,		");//3
			updQry.append("			arprefno					= ? ,		");//4
			updQry.append("			arpTxnStatus				= ? ,		");//5
			updQry.append("			statusCode					= ? ,		");//6
			updQry.append("			subStatusCode				= ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//8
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
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransactionStatus", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
					updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateArpi2cDataAndStatusCode(ArrayList txnData)
	{

	      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	arpTransactionDetails SET			    ");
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
				Logger.log("Error in updateArpi2cDataAndStatusCode", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateArpi2cDataAndStatusCode", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateARPCancelTxn(ArrayList txnData)
	{
	      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
			
			try
			{
				updQry.append(" UPDATE	arpTransactionDetails SET			");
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
					Logger.log("Error in updateARPCancelTxn", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
					updateResult = -1;
				}				
				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateARPCancelTxn", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateArpBenefitDataAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	ArpTransactionDetails SET			");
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
				Logger.log("Error in updateArpBenefitDataAndStatusCode", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateArpBenefitDataAndStatusCode", "ARPIntegration.java", "ARPIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int insertArpTransactionDtls(ArrayList exRateData)
	{
	     
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			StringBuffer updQry				= new StringBuffer();
			int insertResult				= -1;		
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
			
			try
			{		
				insQry.append(" INSERT INTO ArpTransactionDetails (    ");
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			rgtn,							");//2
				insQry.append("			txnRefNo,						");//3
				insQry.append("			recvModeCode,					");//4
				insQry.append("			statusCode,						");//5
				insQry.append("			subStatusCode,					");//6
				insQry.append("		    recvNickName,					");//7
				insQry.append("			createdBy,						");//01
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId  )	VALUES	(		");//8
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,			    			");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
				insQry.append("		      ?,			    			");//5
				insQry.append("		      ?,							");//6
				insQry.append("		      ?,							");//7
				insQry.append("		      ?,			    			");//1
				insQry.append("		 " + currentdatetime +" ,			");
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
				params.add((String)exRateData.get(6));
				paramTypes.add(0);
				params.add((String)exRateData.get(7));
				paramTypes.add(0);
				params.add((String)exRateData.get(1));
				paramTypes.add(0);
				params.add((String)exRateData.get(8));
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
					Logger.log("Error in insertArpTransactionDtls inner catch", "ArpIntegration.java", "ArpIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertArpTransactionDtls", "ArpIntegration.java", "ArpIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
