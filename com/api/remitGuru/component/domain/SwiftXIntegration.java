package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class SwiftXIntegration implements Serializable
{

	SQLRepository repository;
		
	RGUtil rgUtil = new RGUtil();
	
	public SwiftXIntegration(){
	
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
	
	
	public int insertSwiftXCreateQuote(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
	
		try
		{		
			insQry.append(" INSERT INTO swiftxCreateQuoteAPIReqRes(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			recvNickName,					");//2
			insQry.append("			sendCountryCode,				");//3
			insQry.append("			sendCurrencyCode,				");//4
			insQry.append("			recvCountryCode,				");//5
			insQry.append("			recvCurrencyCode,				");//6
			insQry.append("			recvMode,				        ");//7
			insQry.append("			rgtn,							");//8
			insQry.append("			apiRequest,						");//9
			insQry.append("			apiStatus,						");//10
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId,  					");//11
			insQry.append("			apiMethodType,					");//12
			insQry.append("			apiURL )	VALUES	(			");//13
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
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");//11 
			insQry.append("		      ?,							");//12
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
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "cqId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertSwiftXCreateQuote inner catch", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertSwiftXCreateQuote", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateSwiftXCreateQuote(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{
			updQry.append(" UPDATE	swiftxCreateQuoteAPIReqRes SET			");
			updQry.append("			apiResponse					= ? ,		");//3			
			updQry.append("			apiStatus					= ? ,		");//4 
			updQry.append("		    quoteId				        = ? ,		");//5
			updQry.append("			rate						= ? ,		");//6
			updQry.append("			expire						= ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1//userId
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	cqId						= ? 	    ");//2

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
				Logger.log("Error in updateSwiftXCreateQuote", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSwiftXCreateQuote", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertSwiftXPayment(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		try
		{		
			insQry.append(" INSERT INTO swiftxPaymentAPIReqRes(  "); 
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			recvNickName,					");//2
			insQry.append("			sendCountryCode,				");//3
			insQry.append("			sendCurrencyCode,				");//4
			insQry.append("			recvCountryCode,				");//5
			insQry.append("			recvCurrencyCode,				");//6
			insQry.append("			recvMode,				        ");//7
			insQry.append("			rgtn,							");//8
			insQry.append("			quoteId,						");//9
			insQry.append("			apiRequest,						");//10
			insQry.append("			apiStatus,						");//11
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId,  					");//12
			insQry.append("			apiMethodType,					");//13
			insQry.append("			apiURL )	VALUES	(			");//14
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
			insQry.append("		      ?,							");//11
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");//12 
			insQry.append("		      ?,							");//13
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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(12));
			paramTypes.add(0);
			params.add((String)exRateData.get(13));
			paramTypes.add(0);
			params.add((String)exRateData.get(14));
			paramTypes.add(0);

			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "spId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertSwiftXPayment inner catch", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertSwiftXPayment", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateSwiftXPayment(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{
			updQry.append(" UPDATE	swiftxPaymentAPIReqRes SET				");
			updQry.append("			apiResponse					= ? ,		");//3			
			updQry.append("			apiStatus					= ? ,		");//4 
			updQry.append("		    swiftxRefNo				    = ? ,		");//5
			updQry.append("			swiftxStatus				= ? ,		");//6
			updQry.append("			msg				        	= ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1//userId
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0 
			updQry.append(" 	AND	spId						= ? 	    ");//2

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
				Logger.log("Error in updateSwiftXPayment", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSwiftXPayment", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int insertSwiftXPaymentStatus(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		ArrayList rgtnExists 			= new ArrayList();
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));

		rgtnExists = checkSwiftxRgtnExist((String)exRateData.get(0),(String)exRateData.get(1), (String)exRateData.get(3));
		
		if(rgtnExists != null && rgtnExists.size() > 0)
		{
			insertResult=1;
		}
		else
		{
			try
			{		
				insQry.append(" INSERT INTO swiftxPaymentStatusAPIReqRes(  "); 
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			recvCountryCode,				");//2
				insQry.append("			rgtn,							");//3
				insQry.append("			swiftxRefNo,					");//4
				insQry.append("			apiRequest,						");//5
				insQry.append("			apiStatus,						");//6
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId,  					");//7
				insQry.append("			apiMethodType,					");//8
				insQry.append("			apiURL )	VALUES	(			");//9
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,							");//1
				insQry.append("		      ?,							");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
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
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertSwiftXPayment inner catch", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL,(String)exRateData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertSwiftXPayment", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	// PaymentStatus 
	public int updateSwiftXPaymentStatus(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{
			updQry.append(" UPDATE	swiftxPaymentStatusAPIReqRes SET		");
			updQry.append("			apiResponse					= ? ,		");//4			
			updQry.append("			apiStatus					= ? ,		");//5 
			updQry.append("			swiftxTxnStatus				= ? ,		");//6
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");//7
			updQry.append(" WHERE	groupId						= ? 		");//0 
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	rgtn						= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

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
			params.add((String)exRateData.get(0));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(2));
			paramTypes.add(0);

			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateSwiftXPayment", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSwiftXPayment", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public ArrayList checkSwiftxRgtnExist(String groupId,String userId,String rgtn) 
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		com.api.remitGuru.component.util.dao.SQLRepository repository	= new com.api.remitGuru.component.util.dao.SQLRepository()	;

		try
		{
			selectQry.append("SELECT rgtn FROM  swiftxPaymentStatusAPIReqRes where groupId= ? AND userId= ? AND rgtn= ? ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
									
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in checkSwiftxRgtnExist execute query", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkSwiftxRgtnExist ", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public int insertSwiftXQuoteTxnDetails(ArrayList txnData) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		ArrayList rgtnExists= new ArrayList();
		
		try
		{
			rgtnExists  = checkSwiftxRgtnExists((String)txnData.get(0),(String)txnData.get(1),(String)txnData.get(2));
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR: rgtnExists " , "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL,(String)txnData.get(2));
		}
		
		if (null !=rgtnExists && rgtnExists.size()>0)
		{
			try
			{
				updQry.append(" UPDATE	SwiftXTransactionDetails SET			");
				updQry.append("			swiftxQuoteId				= ? ,		");//3
				updQry.append("			swiftxRate					= ? ,		");//4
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
					Logger.log("Error in updateSwiftXQuote", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
					insertResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateSwiftXTransactionStatus", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
				insQry.append(" INSERT INTO SwiftXTransactionDetails (  ");
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,							");//1
				insQry.append("			rgtn,							");//2
				insQry.append("			swiftxQuoteId,					");//3
				insQry.append("			swiftxRate,				        ");//4
				insQry.append("			statusCode,						");//5
				insQry.append("			txnRefNo,						");//6
				insQry.append("			createdBy,						");//1
				insQry.append("			createdDate,					");
				insQry.append("			createdUlId  )	VALUES	(		");//7
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,			    			");//1
				insQry.append("		      ?,			    			");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      ?,			    			");//4
				insQry.append("		      ?,							");//5
				insQry.append("		      ?,							");//6
				insQry.append("		      ?,							");//1
				insQry.append("		 " + currentdatetime +" ,			");
				insQry.append("		      ?	)							");//7
			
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
				params.add((String)txnData.get(1));
				paramTypes.add(0);
				params.add((String)txnData.get(7));
				paramTypes.add(0);
					
				try 
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "cqId" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)txnData.get(0), new String [] { "swiftxQuoteId" });//umtid
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)txnData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertSwiftXQuoteTxnDetails inner catch", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL,(String)txnData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertSwiftXQuoteTxnDetails", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateSwiftXTransactionStatus(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
	
		try
		{
			updQry.append(" UPDATE	SwiftXTransactionDetails SET			");
			updQry.append("			swiftxRefNo					= ? ,		");//4
			updQry.append("			swiftxTxnStatus				= ? ,		");//5
			updQry.append("			statusCode					= ? ,		");//6
			updQry.append("			subStatusCode				= ? ,		");//7
			updQry.append("			updatedBy					= ? ,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//8
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND userId						= ? 		");//1
			updQry.append(" 	AND	rgtn    					= ? 	    ");//2
			updQry.append(" 	AND	swiftxQuoteId				= ? 	    ");//3
	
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
				Logger.log("Error in updateSwiftXTransactionStatus", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
					updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSwiftXTransactionStatus", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateSwiftXi2cDataAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	SwiftXTransactionDetails SET			");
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
				Logger.log("Error in updateSwiftXi2cDataAndStatusCode", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSwiftXi2cDataAndStatusCode", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public int updateSwiftXBenefitDataAndStatusCode(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE	SwiftXTransactionDetails SET			");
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
				Logger.log("Error in updateSwiftXBenefitDataAndStatusCode", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSwiftXBenefitDataAndStatusCode", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
	
	public ArrayList checkSwiftxRgtnExists(String groupId, String userId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		rgtn					");
		query.append(" FROM							");
		query.append("		SwiftxTransactionDetails");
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
			Logger.log("Error in checkSwiftxRgtnExists", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateSwiftXCancelTxn(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(0));
		
		try
		{
			updQry.append(" UPDATE	SwiftxTransactionDetails SET			");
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
				Logger.log("Error in updateSwiftXCancelTxn", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateSwiftXCancelTxn", "SwiftXIntegration.java", "SwiftXIntegration", t, Logger.CRITICAL, (String)txnData.get(0));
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
