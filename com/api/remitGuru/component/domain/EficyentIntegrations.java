
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class EficyentIntegrations implements Serializable
{

	SQLRepository repository;

	RGUtil rgUtil = new RGUtil();

	public EficyentIntegrations(){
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
			Logger.log("Error in getApiPropDetails", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, groupId);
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



	// --- Register User ---
	public int insertEficyentRegisterUser(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			insQry.append(" INSERT INTO eficyentRegisterUserAPIReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiMethodType,					");//3
			insQry.append("			apiURL,							");//4
			insQry.append("			apiRequest,						");//5 - sanitized
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");//6
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,							");//2
			insQry.append("		      ?,							");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime + " ,			");
			insQry.append("		      ?				)				");//6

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
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "EFICYENTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "eficyentId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				insertResult = -1;
				Logger.log("Error in insertEficyentRegisterUser inner catch", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertEficyentRegisterUser", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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

	// --- Step Two (Individual KYC) ---
	public int insertEficyentStepTwo(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			insQry.append(" INSERT INTO eficyentStepTwoAPIReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiMethodType,					");//3
			insQry.append("			apiURL,							");//4
			insQry.append("			apiRequest,						");//5 - redacted
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");//6
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,							");//2
			insQry.append("		      ?,							");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime + " ,			");
			insQry.append("		      ?				)				");//6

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
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "EFICYENTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "eficyentId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				insertResult = -1;
				Logger.log("Error in insertEficyentStepTwo inner catch", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertEficyentStepTwo", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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

	public int updateEficyentStepTwo(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			updQry.append(" UPDATE	eficyentStepTwoAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5
			updQry.append("			errorCode				    = ? ,		");//6
			updQry.append("			errorDescription	     	= ? ,		");//7
			updQry.append("			onboardingStep				= ? ,		");//8
			updQry.append("			updatedDate					= " + currentdatetime + " ");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	eficyentId					= ? 	    ");//2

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
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateEficyentStepTwo", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateEficyentStepTwo", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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


	// --- Create Quote ---
	public int insertEficyentCreateQuote(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			insQry.append(" INSERT INTO eficyentCreateQuoteAPIReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiMethodType,					");//3
			insQry.append("			apiURL,							");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			rgtn,							");//6
			insQry.append("			recvNickName,					");//7
			insQry.append("			recvCountry,					");//8
			insQry.append("			recvCurrency,					");//9
			insQry.append("			amount,							");//10
			insQry.append("			eficyentRecipientId,			");//11
			insQry.append("			quoteType,						");//12
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");//13
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,							");//2
			insQry.append("		      ?,							");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//11
			insQry.append("		      ?,							");//12
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime + " ,			");
			insQry.append("		      ?				)				");//13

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
			params.add((String)reqData.get(11));
			paramTypes.add(0);
			params.add((String)reqData.get(12));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(13));
			paramTypes.add(0);

			try
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "EFICYENTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "eficyentId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				insertResult = -1;
				Logger.log("Error in insertEficyentCreateQuote inner catch", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertEficyentCreateQuote", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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

	public int updateEficyentCreateQuote(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			updQry.append(" UPDATE	eficyentCreateQuoteAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5
			updQry.append("			errorCode				    = ? ,		");//6
			updQry.append("			errorDescription	     	= ? ,		");//7
			updQry.append("			eficyentQuoteID				= ? ,		");//8
			updQry.append("			updatedDate					= " + currentdatetime + " ");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	eficyentId					= ? 	    ");//2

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
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateEficyentCreateQuote", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateEficyentCreateQuote", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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


	// --- Get User Status ---
	public int insertEficyentGetUserStatus(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			insQry.append(" INSERT INTO eficyentGetUserStatusAPIReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiMethodType,					");//3
			insQry.append("			apiURL,							");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			eficyentUserId,					");//6
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");//7
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,							");//2
			insQry.append("		      ?,							");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime + " ,			");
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
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "EFICYENTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "eficyentId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				insertResult = -1;
				Logger.log("Error in insertEficyentGetUserStatus inner catch", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertEficyentGetUserStatus", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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

	public int updateEficyentGetUserStatus(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			updQry.append(" UPDATE	eficyentGetUserStatusAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5
			updQry.append("			errorCode				    = ? ,		");//6
			updQry.append("			errorDescription	     	= ? ,		");//7
			updQry.append("			idVerification				= ? ,		");//8
			updQry.append("			updatedDate					= " + currentdatetime + " ");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	eficyentId					= ? 	    ");//2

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
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateEficyentGetUserStatus", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateEficyentGetUserStatus", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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


	public int updateEficyentRegisterUser(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			updQry.append(" UPDATE	eficyentRegisterUserAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5
			updQry.append("			errorCode				    = ? ,		");//6
			updQry.append("			errorDescription	     	= ? ,		");//7
			updQry.append("			eficyentUserId				= ? ,		");//8
			updQry.append("			updatedDate					= " + currentdatetime + " ");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	eficyentId					= ? 	    ");//2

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
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateEficyentRegisterUser", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateEficyentRegisterUser", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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


	// --- Send Money ---
	public int insertEficyentSendMoney(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			insQry.append(" INSERT INTO eficyentSendMoneyAPIReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiMethodType,					");//3
			insQry.append("			apiURL,							");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			rgtn,							");//6
			insQry.append("			recvNickName,					");//7
			insQry.append("			recvCountry,					");//8
			insQry.append("			recvCurrency,					");//9
			insQry.append("			eficyentUserId,					");//10
			insQry.append("			eficyentRecipientId,			");//11
			insQry.append("			eficyentQuoteID,				");//12
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");//13
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,							");//2
			insQry.append("		      ?,							");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//11
			insQry.append("		      ?,							");//12
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime + " ,			");
			insQry.append("		      ?				)				");//13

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
			params.add((String)reqData.get(11));
			paramTypes.add(0);
			params.add((String)reqData.get(12));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(13));
			paramTypes.add(0);

			try
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "EFICYENTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "eficyentId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				insertResult = -1;
				Logger.log("Error in insertEficyentSendMoney inner catch", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertEficyentSendMoney", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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

	public int updateEficyentSendMoney(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			updQry.append(" UPDATE	eficyentSendMoneyAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5
			updQry.append("			errorCode				    = ? ,		");//6
			updQry.append("			errorDescription	     	= ? ,		");//7
			updQry.append("			eficyentRefNo				= ? ,		");//8
			updQry.append("			updatedDate					= " + currentdatetime + " ");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	eficyentId					= ? 	    ");//2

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
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateEficyentSendMoney", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateEficyentSendMoney", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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


	// --- Check Transaction Status ---
	public int insertEficyentCheckTxnStatus(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			insQry.append(" INSERT INTO eficyentCheckTxnStatusAPIReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiMethodType,					");//3
			insQry.append("			apiURL,							");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			rgtn,							");//6
			insQry.append("			eficyentRefNo,					");//7
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");//8
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,							");//2
			insQry.append("		      ?,							");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime + " ,			");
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
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "EFICYENTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "eficyentId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				insertResult = -1;
				Logger.log("Error in insertEficyentCheckTxnStatus inner catch", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertEficyentCheckTxnStatus", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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

	public int updateEficyentCheckTxnStatus(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			updQry.append(" UPDATE	eficyentCheckTxnStatusAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5
			updQry.append("			errorCode				    = ? ,		");//6
			updQry.append("			errorDescription	     	= ? ,		");//7
			updQry.append("			eficyentTxnStatus			= ? ,		");//8
			updQry.append("			updatedDate					= " + currentdatetime + " ");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	eficyentId					= ? 	    ");//2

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
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateEficyentCheckTxnStatus", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateEficyentCheckTxnStatus", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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


	// --- Step Three (Document Upload) ---
	public int insertEficyentStepThree(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			insQry.append(" INSERT INTO eficyentStepThreeAPIReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiMethodType,					");//3
			insQry.append("			apiURL,							");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			rgtn,							");//6
			insQry.append("			eficyentUserId,					");//7
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");//8
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,							");//2
			insQry.append("		      ?,							");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime + " ,			");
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
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "EFICYENTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "eficyentId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				insertResult = -1;
				Logger.log("Error in insertEficyentStepThree inner catch", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertEficyentStepThree", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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

	public int updateEficyentStepThree(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			updQry.append(" UPDATE	eficyentStepThreeAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5
			updQry.append("			errorCode				    = ? ,		");//6
			updQry.append("			errorDescription	     	= ? ,		");//7
			updQry.append("			updatedDate					= " + currentdatetime + " ");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	eficyentId					= ? 	    ");//2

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
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateEficyentStepThree", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateEficyentStepThree", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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


	// --- Cancel Transaction ---
	public int insertEficyentCancelTxn(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			insQry.append(" INSERT INTO eficyentCancelTxnAPIReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			apiName,						");//2
			insQry.append("			apiMethodType,					");//3
			insQry.append("			apiURL,							");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			rgtn,							");//6
			insQry.append("			eficyentUserId,					");//7
			insQry.append("			eficyentRefNo,					");//8
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId )	VALUES	(		");//9
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,							");//2
			insQry.append("		      ?,							");//3
			insQry.append("		      ?,							");//4
			insQry.append("		      ?,							");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime + " ,			");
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
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "EFICYENTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)reqData.get(0), new String [] { "eficyentId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				insertResult = -1;
				Logger.log("Error in insertEficyentCancelTxn inner catch", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertEficyentCancelTxn", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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

	public int updateEficyentCancelTxn(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		try
		{
			updQry.append(" UPDATE	eficyentCancelTxnAPIReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			responseCode				= ? ,		");//5
			updQry.append("			errorCode				    = ? ,		");//6
			updQry.append("			errorDescription	     	= ? ,		");//7
			updQry.append("			updatedCount				= ? ,		");//8
			updQry.append("			apiMessage				    = ? ,		");//9
			updQry.append("			updatedDate					= " + currentdatetime + " ");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	userId						= ? 	    ");//1
			updQry.append(" 	AND	eficyentId					= ? 	    ");//2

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
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateEficyentCancelTxn", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateEficyentCancelTxn", "EficyentIntegrations.java", "EficyentIntegrations", t, Logger.CRITICAL, (String)reqData.get(0));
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
