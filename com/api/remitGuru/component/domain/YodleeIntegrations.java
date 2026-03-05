package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;


public class YodleeIntegrations implements Serializable
{

	SQLRepository repository;
		
	RGUtil rgUtil = new RGUtil();
	
	public YodleeIntegrations(){
	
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
			Logger.log("Error in getApiPropDetails", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, groupId);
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


	public int insertYodleeCobData(ArrayList yodleeInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)yodleeInfo.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnYodleeDtls (		");
			insQry.append("			groupId,				");//0
			insQry.append("			userId,					");//1
			insQry.append("			loginId,				");//2
			insQry.append("			YodleeLoginId,			");//3
			insQry.append("			YodleePassword,			");//4
			insQry.append("			accountNumber,			");//5
			insQry.append("			accountType,			");//6
			insQry.append("			routingNumber,			");//7
			insQry.append("			createdBy,				");//8
			insQry.append("			createdUlId,			");//9
			insQry.append("			cobFlag,				");//10
			insQry.append("			regFlag,				");//11
			insQry.append("			loginFlag,				");//12
			insQry.append("			transFlag,				");//13
			insQry.append("			fastlinkFlag,			");//14
			insQry.append("			routingFlag,			");//15
			insQry.append("			achAccId,				");//16
			insQry.append("			userType,				");//17
			insQry.append("			isActive,				");//18
			insQry.append("			createdDate) VALUES	(	");//19
			insQry.append("		      ?,					");//groupId
			insQry.append("		      ?,			    	");//userId
			insQry.append("		      ?,			    	");//loginId
			insQry.append("		      ?,			    	");//YodleeLoginId
			insQry.append("		      ?,			    	");//YodleePassword
			insQry.append("		      ?,					");//accountNumber
			insQry.append("		      ?,					");//accountType
			insQry.append("		      ?,					");//routingNumber
			insQry.append("		      ?,					");//createdBy
			insQry.append("		      ?,					");//createdUlId
			insQry.append("		      'P',					");//cobFlag
			insQry.append("		      'P',					");//regFlag
			insQry.append("		      'P',					");//loginFlag
			insQry.append("		      'P',					");//transFlag
			insQry.append("		      'P',					");//fastlinkFlag
			insQry.append("		      'P',					");//routingFlag
			insQry.append("		      ?,					");//achAccId
			insQry.append("		      'CUST',				");//userType
			insQry.append("		      'A',					");//isActive
			insQry.append("	" + currentdatetime +" )	");//createdDate
			
			params.add((String)yodleeInfo.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(1)); //userId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(2)); //loginId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(3)); //YodleeLoginId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(4)); //YodleePassword
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(5)); //accountNumber
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(6)); //accountType
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(7)); //routingNumber
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(8)); //createdBy
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(9)); //createdUlId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(10)); //achAccId
			paramTypes.add(0);
	
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)yodleeInfo.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)yodleeInfo.get(0), new String [] { "YODLEEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)yodleeInfo.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)yodleeInfo.get(0), new String [] { "yodleeId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)yodleeInfo.get(0));
				
				Logger.log("insertYodleeData insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult , "YodleeIntegrations.java", "YodleeIntegrations", null, Logger.INFO,(String)yodleeInfo.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertYodleeData inner catch", "YodleeIntegrations.java", "YodleeIntegrations", t, Logger.CRITICAL,(String)yodleeInfo.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertYodleeData outer catch", "YodleeIntegrations.java", "YodleeIntegrations", t, Logger.CRITICAL,(String)yodleeInfo.get(0));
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
	
	public int updateCobrandDetails(ArrayList recordList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int updResult					= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)recordList.get(0));
		
		try
		{
			updQry.append("	UPDATE TxnYodleeDtls SET		");
			updQry.append("		cobrandId		= ?,		");//0
			updQry.append("		cobrandapplicationId = ?,	");//1 
			updQry.append("		cobrandSessionToken	 = ?,	");//2 
			updQry.append("		cobrandRequest	= ?,		");//3 
			updQry.append("		cobrandResponse	= ?,		");//4
			updQry.append("		countryCode		= ?,		");//5
			updQry.append("		userFirstName	= ?,		");//6
			updQry.append("		userLastName	= ?,		");//7
			updQry.append("		userEmailId		= ?,		");//8
			updQry.append("		updatedDate		=" + currentdatetime 	+ ",");
			updQry.append("		cobFlag			= 'S',		");
			updQry.append("		finalStatus		= ?,		");
			updQry.append("		yodleeStatus	= ?,		");
			updQry.append("		updatedUlId		= ?,		");
			updQry.append("		updatedBy		= ?			");
			updQry.append(" WHERE							");
			updQry.append("		groupId			= ?	 		");
			updQry.append("	AND	userId			= ?			");
			updQry.append("	AND	loginId			= ?			");
			updQry.append("	AND	achAccId		= ? 		");
			updQry.append("	AND	routingNumber	= ? 		");
			updQry.append("	AND	YodleeLoginId	= ? 		");
			updQry.append("	AND	YodleeId		= ? 		");
			updQry.append(" AND	userType		= 'CUST'	");
			updQry.append(" AND	isActive		= 'A'		");
	
			params.add((String)recordList.get(0));//cobrandId
			paramTypes.add(0);
			params.add((String)recordList.get(1));//cobrandapplicationId
			paramTypes.add(0);
			params.add((String)recordList.get(2));//cobrandSessionToken
			paramTypes.add(0);
			params.add((String)recordList.get(3));//cobrandRequest
			paramTypes.add(0);
			params.add((String)recordList.get(4));//cobrandResponse
			paramTypes.add(0);
			params.add((String)recordList.get(11));//countryCode
			paramTypes.add(0);
			params.add((String)recordList.get(13));//userFirstName
			paramTypes.add(0);
			params.add((String)recordList.get(14));//userLastName
			paramTypes.add(0);
			params.add((String)recordList.get(15));//userEmailId
			paramTypes.add(0);
			params.add((String)recordList.get(16));//finalStatus
			paramTypes.add(0);
			params.add((String)recordList.get(17));//yodleeStatus
			paramTypes.add(0);
			params.add((String)recordList.get(18));//updatedUlId
			paramTypes.add(0);
			params.add((String)recordList.get(7));//updatedBy
			paramTypes.add(0);
			params.add((String)recordList.get(5));//groupId
			paramTypes.add(0);
			params.add((String)recordList.get(6));//userId
			paramTypes.add(0);
			params.add((String)recordList.get(7));//loginId
			paramTypes.add(0);
			params.add((String)recordList.get(8));//accountNumber
			paramTypes.add(0);
			params.add((String)recordList.get(9));//routingNumber
			paramTypes.add(0);
			params.add((String)recordList.get(10));//YodleeLoginId
			paramTypes.add(0);
			params.add((String)recordList.get(12));//YodleeId
			paramTypes.add(0);
			
			try 
			{
				updResult = repository.executeQuery(updQry, params, paramTypes,(String)recordList.get(5));
				
				Logger.log("updateCobrandDetails updQry : " + updQry + "\n params : " + params + "\n updResult : " + updResult , "yodleeCoBrandApi.jsp", "yodleeCoBrandApi", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				updResult = -1;
				Logger.log("Error in updateCobrandDetails inner catch", "YodleeIntegrations.java", "YodleeIntegrations", t, Logger.CRITICAL,(String)recordList.get(0));
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in updateCobrandDetails outer catch", "YodleeIntegrations.java", "YodleeIntegrations",e, Logger.CRITICAL,(String)recordList.get(0));
		}
		finally
		{	
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return updResult;
	}
	
	public ArrayList geACHAccDetails(String achAccId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		groupId,			");//0
		query.append("		userId,				");
		query.append("		loginId,			");
		query.append("		roleId,				");
		query.append("		countryCode,		");//4
		query.append("		currencyCode,		");
		query.append("		accountHolder,		");
		query.append("		bankName,			");
		query.append("		accountType,		");
		query.append("		recordStatus,		");//9
		query.append("		authStatus,			");//10
		query.append("		accountNo,			");//11
		query.append("		routingNumber		");//12
		query.append(" FROM						");
		query.append("		ACHAccount			");
		query.append(" WHERE					");
		query.append("		groupId		= ?		");
		query.append(" AND	achAccId 	= ?		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(achAccId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			Logger.log("geACHAccDetails params : "+ params + "\n result : " + result.size() , "YodleeIntegrations.java", "YodleeIntegrations", null, Logger.INFO,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in geACHAccDetails", "YodleeIntegrations.java", "YodleeIntegrations", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public int insertYodleeData(ArrayList yodleeInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)yodleeInfo.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO TxnYodleeDtls (		");
			insQry.append("			groupId,				");
			insQry.append("			userId,					");
			insQry.append("			loginId,				");
			insQry.append("			achAccId,				");
			insQry.append("			accountNumber,			");
			insQry.append("			routingNumber,			");
			insQry.append("			accountType,			");
			insQry.append("			userFirstName,			");
			insQry.append("			userLastName,			");
			insQry.append("			userEmailId,			");
			insQry.append("			YodleeLoginId,			");
			insQry.append("			YodleePassword,			");
			insQry.append("			countryCode,			");
			insQry.append("			createdBy,				");//12
			insQry.append("			createdUlId,			");//13
			insQry.append("			createdDate) VALUES	(	");
			insQry.append("		      ?,					");
			insQry.append("		      ?,			    	");
			insQry.append("		      ?,			    	");
			insQry.append("		      ?,			    	");
			insQry.append("		      ?,			    	");
			insQry.append("		      ?,					");
			insQry.append("		      ?,					");
			insQry.append("		      ?,					");
			insQry.append("		      ?,					");
			insQry.append("		      ?,					");
			insQry.append("		      ?,					");
			insQry.append("		      ?,					");
			insQry.append("		      ?,					");
			insQry.append("		      ?,					");
			insQry.append("		      ?,					");
			insQry.append("	" + currentdatetime +" )	");
			
			params.add((String)yodleeInfo.get(0)); 
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(1)); 
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(1)); 
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(3)); 
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(4));
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(5)); 
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(6));
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(7));
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(8)); 
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(9));
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(10)); 
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(11)); 
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(13)); 
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(1)); 
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(12)); 
			paramTypes.add(0);
	
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)yodleeInfo.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)yodleeInfo.get(0), new String [] { "YODLEEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)yodleeInfo.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)yodleeInfo.get(0), new String [] { "yodleeId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)yodleeInfo.get(0));
				
				Logger.log("insertYodleeData insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult , "YodleeIntegrations.java", "YodleeIntegrations", null, Logger.INFO,(String)yodleeInfo.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertYodleeData inner catch", "YodleeIntegrations.java", "YodleeIntegrations", t, Logger.CRITICAL,(String)yodleeInfo.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertYodleeData outer catch", "YodleeIntegrations.java", "YodleeIntegrations", t, Logger.CRITICAL,(String)yodleeInfo.get(0));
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
	
	public int updateYodleeData(ArrayList yodleeInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int updResult					= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)yodleeInfo.get(0));
		
		try
		{
			updQry.append("	UPDATE TxnYodleeDtls SET		");
			updQry.append("		cobrandId		= ?,		");//3
			updQry.append("		cobrandapplicationId = ?,	");//4 
			updQry.append("		fastlinkResToken	 = ?,	");//5 
			updQry.append("		cobrandResponse	= ?,		");//6
			updQry.append("		itemId			= ?,		");//7
			updQry.append("		itemAccountId	= ?,		");//7
			updQry.append("		yodleeStatus	= ?,		");//8
			updQry.append("		updatedBy		= ?,		");//1
			updQry.append("		updatedUlId		= ?,		");//9
			updQry.append("		transferAccountId= ?,		");//10
						
			updQry.append("		cobrandSessionToken = ?,	");
			updQry.append("		userRegSessionToken = ?,	");
			updQry.append("		userRegValid	    = ?,	");     
			updQry.append("		userSessionToken    = ?,	");
			updQry.append("		contentServiceId    = ?,	");
			updQry.append("		bankName            = ?,	");
			updQry.append("		isACHSupported      = ?,	");
			updQry.append("		fastlinkReq         = ?,	");	
			updQry.append("		fastlinkRes         = ?,	");			
			updQry.append("		errorCode           = ?,	");
			updQry.append("		errorMsg            = ?,	");

			updQry.append("		cobFlag	            = ?,	");
			updQry.append("		regFlag		        = ?,	");			
			updQry.append("		loginFlag           = ?,	");			
			updQry.append("		routingFlag         = ?,	");
			updQry.append("		transAccFlag        = ?,	");
			updQry.append("		fastlinkFlag        = ?,	"); 
			updQry.append("		isActive        	= ?,	");
			updQry.append("		userType			= ?,	");
			updQry.append("		prevTransferAccDelFlag= ?,	");
			
			updQry.append("		updatedDate		=" + currentdatetime 	+ " ");
			updQry.append(" WHERE							");
			updQry.append("		groupId			= ?	 		");
			updQry.append("	AND	userId			= ?			");
			updQry.append("	AND	YodleeId		= ? 		");
			
			params.add((String)yodleeInfo.get(3));//cobrandId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(4));//cobrandapplicationId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(5));//cobrandSessionToken
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(6));//cobrandResponse
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(11));//itemId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(7));//itemAccountId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(8));//yodleeStatus
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(1));//updatedBy
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(9));//updatedUlId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(10));//transferAccountId
			paramTypes.add(0);
			
			params.add((String)yodleeInfo.get(12));//cobrandSession
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(13));//regSessionToken
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(14));//alreayReg
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(15));//userSession
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(16));//contentServiceId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(17));//siteDisplayName
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(18));//isIsIAVFastSupported
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(28));//tokenReq
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(19));//tokenResp
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(20));//errorCode
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(21));//errorMsg
			paramTypes.add(0);

			params.add((String)yodleeInfo.get(22));//cobFlag
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(23));//regFlag
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(24));//loginFlag
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(25));//routingFlag
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(26));//transAccFlag
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(27));//fastlinkFlag
			paramTypes.add(0);
			params.add("A");//A - Authorized / E- Expire / D - Delete
			paramTypes.add(0);
			params.add("CUST");// CUST / ADMIN
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(29));//prevTransferAccDelFlag
			paramTypes.add(0);
			
			params.add((String)yodleeInfo.get(0));//groupId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(1));//userId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(2));//YodleeId
			paramTypes.add(0);
			
			try 
			{
				Logger.log("updateYodleeData updQry : " + updQry + "\n params : " + params + "\n updResult : " + updResult , "yodleeCoBrandApi.jsp", "yodleeCoBrandApi", null, Logger.INFO,(String)yodleeInfo.get(0));
				updResult = repository.executeQuery(updQry, params, paramTypes,(String)yodleeInfo.get(0));
			}
			catch (Throwable t) 
			{
				updResult = -1;
				Logger.log("Error in updateYodleeData inner catch", "YodleeIntegrations.java", "YodleeIntegrations", t, Logger.CRITICAL,(String)yodleeInfo.get(0));
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in updateYodleeData outer catch", "YodleeIntegrations.java", "YodleeIntegrations",e, Logger.CRITICAL,(String)yodleeInfo.get(0));
		}
		finally
		{	
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return updResult;
	}
	
	public ArrayList getTxnYodleeData(String groupId, String userId, String achAccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQry				= new StringBuffer();
		ArrayList result				= new ArrayList();

		try
		{

		    selQry.append(" SELECT ");
		    
		    if ("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
		        selQry.append(" TOP 1 ");
		    }

		    selQry.append("  a.accountNumber,       "); //0
		    selQry.append("  a.routingNumber,       "); //1
		    selQry.append("  a.accountType,         "); //2  
		    selQry.append("  a.YodleeLoginId,       "); //3
		    selQry.append("  a.YodleePassword,      "); //4
		    selQry.append("  a.itemAccountId,       "); //5
		    selQry.append("  a.transferAccountId,   "); //6
		    selQry.append("  a.countryCode,         "); //7
		    selQry.append("  a.YodleeId,            "); //8
		    selQry.append("  a.isActive             "); //9
		    selQry.append(" FROM TxnYodleeDtls a   ");  
		    selQry.append(" WHERE a.groupId  = ?   ");  
		    selQry.append(" AND   a.userId = ?     ");
		    selQry.append(" AND   a.achAccId = ?   ");
		    selQry.append(" ORDER BY a.createdDate DESC ");

		    if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		        selQry.append(" LIMIT 1 ");
		    } else if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
		        selQry.append(" FETCH FIRST 1 ROWS ONLY ");
		    }
			params.add(groupId); 
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			params.add(achAccId); 
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Exception in getTxnYodleeData outer ", "YodleeIntegrations.java", "YodleeIntegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selQry 		= null;
		}
		
		RGUtil.decryptRowData(result, 0,4);
		
		return result;
	}
	
	public int getTxnYodleeAttemptCount(String groupId, String userId, String achAccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQry				= new StringBuffer();
		ArrayList result				= new ArrayList();
		int count						= 1;

		try
		{
			selQry.append(" SELECT						");
			selQry.append(" 	count(a.accountNumber)	");//0
			selQry.append(" FROM						");
			selQry.append(" 	 TxnYodleeDtls a		");	
			selQry.append(" WHERE						");	
			selQry.append(" 	 a.groupId  = ?			");	
			selQry.append(" AND	 a.userId = ?			");
			selQry.append(" AND	 a.achAccId = ?			");
			selQry.append(" GROUP BY a.groupId, a.userId, a.achAccId	");

			params.add(groupId); 
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			params.add(achAccId); 
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Exception in getTxnYodleeData outer ", "YodleeIntegrations.java", "YodleeIntegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selQry 		= null;
		}
		
		if(null != result && result.size() > 0)
		{
			count = Integer.parseInt("" + ((String[])result.get(0))[0]);
		}
			
		return count;
	}
	
	public int updateYodleeResponseData(ArrayList yodleeInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int updResult					= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)yodleeInfo.get(0));
		try
		{
			updQry.append("	UPDATE TxnYodleeDtls SET			");
			updQry.append("		dfiAccountId			= ?,	");
			updQry.append("		targetAccountId 		= ?,	"); 
			updQry.append("		availableBalanceAmount	= ?,	"); 
			updQry.append("		availableBalancecurrencyCode	= ?,	");
			updQry.append("		matchingVerificationDataFlag	= ?,	");
			updQry.append("		iavMatchCodeDescriptionRes		= ?,	");
			updQry.append("		iavMatchCodeRes			= ?,	");
			updQry.append("		accountNumberRes		= ?,	");
			updQry.append("		accountNameRes			= ?,	");
			updQry.append("		fullNameRes				= ?,	");		
			
			updQry.append("		finalStatus				= ?,	");		
			updQry.append("		finalStatusDesc			= ?,	");		
			updQry.append("		errorCode				= ?,	");		
			updQry.append("		errorMsg				= ?,	");		
			
			updQry.append("		updatedBy 				= ?,	");
			updQry.append("		updatedUlId 			= ?,	");
			updQry.append("		isActive 				= ?,	");
			updQry.append("		updatedDate		=" + currentdatetime 	+ " ");
			updQry.append(" WHERE							");
			updQry.append("		groupId			= ?	 		");
			updQry.append("	AND	userId			= ?			");
			updQry.append("	AND	YodleeId		= ? 		");
			
			params.add((String)yodleeInfo.get(3));//dfiAccountRes
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(4));//targetAccountIdRes
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(5));//amountRes
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(6));//currencyCodeRes
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(7));//matchingVerificationDataFlag
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(8));//iavMatchCodeDescriptionRes
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(9));//iavMatchCodeRes
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(10));//accountNumberRes
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(11));//accountNameRes
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(12));//fullNameRes
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(13));//respMsg
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(14));//respDesc
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(15));//errorCode
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(16));//errorMsg
			paramTypes.add(0);
			
			params.add((String)yodleeInfo.get(1));//updatedBy
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(17));//updatedUlId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(18));//isActive
			paramTypes.add(0);
			
			params.add((String)yodleeInfo.get(0));//groupId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(1));//userId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(2));//YodleeId
			paramTypes.add(0);
			
			try 
			{
				Logger.log("updateYodleeData updQry : " + updQry + "\n params : " + params + "\n updResult : " + updResult , "yodleeCoBrandApi.jsp", "yodleeCoBrandApi", null, Logger.INFO,(String)yodleeInfo.get(0));
				updResult = repository.executeQuery(updQry, params, paramTypes,(String)yodleeInfo.get(0));
			}
			catch (Throwable t) 
			{
				updResult = -1;
				Logger.log("Error in updateYodleeData inner catch", "YodleeIntegrations.java", "YodleeIntegrations", t, Logger.CRITICAL,(String)yodleeInfo.get(0));
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in updateYodleeData outer catch", "YodleeIntegrations.java", "YodleeIntegrations",e, Logger.CRITICAL,(String)yodleeInfo.get(0));
		}
		finally
		{	
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return updResult;
	}
	
	public int insertGenTokenData(ArrayList<String> exrateData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();

		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exrateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO GenerateTokenApiReqRes (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			achId,							");//2
			insQry.append("			apiStatus,						");//3
			insQry.append("			apiRequest,						");//4	
			insQry.append("			apiMethodType,					");//5	
			insQry.append("			apiUrl,							");//6				
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//7  
			insQry.append("		      ?,							");//0  
			insQry.append("		      ?,							");//1  
			insQry.append("		      ?,			    			");//2  
			insQry.append("		      ?,			    			");//3  
			insQry.append("		      ?,			    			");//4	
			insQry.append("		      ?,							");//5	
			insQry.append("		      ?,							");//6				
			insQry.append("		      ?,							");//1		
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");//9

			params.add((String)exrateData.get(0));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(2));
			paramTypes.add(0);
			params.add((String)exrateData.get(3));
			paramTypes.add(0);
			params.add((String)exrateData.get(4));
			paramTypes.add(0);
			params.add((String)exrateData.get(5));
			paramTypes.add(0);
			params.add((String)exrateData.get(6));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(7));
			paramTypes.add(0);
		
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exrateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exrateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exrateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exrateData.get(0), new String [] { "genTokenValId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exrateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertGenTokenData inner catch", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL,(String)exrateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGenTokenData", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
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

	public int updateGenTokenData(ArrayList<String> exrateData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exrateData.get(0));

		try
		{
			updQry.append(" UPDATE	GenerateTokenApiReqRes 	SET								");
			updQry.append("			apiResponse					= ?,						");//3						
			updQry.append("			apiStatus					= ?,						");//4
			updQry.append("			accessToken					= ?,						");//5
			updQry.append("			issuedAt					= ?,						");//6
			updQry.append("			expiresIn					= ?,						");//7
			updQry.append("			updatedBy					= ?,						");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 						");//8
			updQry.append(" 	WHERE groupId					= ? 						");//0
			updQry.append(" 	AND	genTokenValId				= ? 	   					");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)exrateData.get(3));
			paramTypes.add(0);
			params.add((String)exrateData.get(4));
			paramTypes.add(0);
			params.add((String)exrateData.get(5));
			paramTypes.add(0);
			params.add((String)exrateData.get(6));
			paramTypes.add(0);
			params.add((String)exrateData.get(7));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(8));
			paramTypes.add(0);
			params.add((String)exrateData.get(0));
			paramTypes.add(0);
			params.add((String)exrateData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exrateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateGenTokenData", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateGenTokenData", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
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
	
	public int insertYodleeDtls(ArrayList<String> exrateData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();

		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exrateData.get(0));

		try
		{		
			insQry.append(" INSERT INTO yodleeFastlinkDtls (    	");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			enterAcctNo,					");//2
			insQry.append("			authToken,						");//3
			insQry.append("			accProviderId,					");//4	
			insQry.append("			fastlinkURL,					");//5	
			insQry.append("			callbackURL,					");//6	
			insQry.append("			attemptCount,					");//7	
			insQry.append("			countryCode,					");//8
			insQry.append("			currencyCode,					");//9
			insQry.append("			bankName,						");//10
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//11  
			insQry.append("		      ?,							");//0  
			insQry.append("		      ?,							");//1  
			insQry.append("		      ?,			    			");//2  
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
			insQry.append("		      ?)							");//11

			params.add((String)exrateData.get(0));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(2));
			paramTypes.add(0);
			params.add((String)exrateData.get(3));
			paramTypes.add(0);
			params.add((String)exrateData.get(4));
			paramTypes.add(0);
			params.add((String)exrateData.get(5));
			paramTypes.add(0);
			params.add((String)exrateData.get(6));
			paramTypes.add(0);
			params.add((String)exrateData.get(7));
			paramTypes.add(0);
			params.add((String)exrateData.get(8));
			paramTypes.add(0);
			params.add((String)exrateData.get(9));
			paramTypes.add(0);
			params.add((String)exrateData.get(10));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(11));
			paramTypes.add(0);
		
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exrateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exrateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exrateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exrateData.get(0), new String [] { "ydId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exrateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertGenTokenData inner catch", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL,(String)exrateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGenTokenData", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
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
		
	public int insertGetVerifiedAccounts(ArrayList<String> exrateData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();

		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exrateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO YodleeVerifiedAccountsReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			achId,							");//2
			insQry.append("			apiStatus,						");//3
			insQry.append("			apiRequest,						");//4	
			insQry.append("			apiMethodType,					");//5	
			insQry.append("			apiUrl,							");//6	
			insQry.append("			providerAccountId,				");//7			
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//8  
			insQry.append("		      ?,							");//0  
			insQry.append("		      ?,							");//1  
			insQry.append("		      ?,			    			");//2  
			insQry.append("		      ?,			    			");//3  
			insQry.append("		      ?,			    			");//4	
			insQry.append("		      ?,							");//5	
			insQry.append("		      ?,							");//6	
			insQry.append("		      ?,							");//7	
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");//8

			params.add((String)exrateData.get(0));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(2));
			paramTypes.add(0);
			params.add((String)exrateData.get(3));
			paramTypes.add(0);
			params.add((String)exrateData.get(4));
			paramTypes.add(0);
			params.add((String)exrateData.get(5));
			paramTypes.add(0);
			params.add((String)exrateData.get(6));
			paramTypes.add(0);		
			params.add((String)exrateData.get(7));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(8));
			paramTypes.add(0);
		
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exrateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exrateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exrateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exrateData.get(0), new String [] { "vcId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exrateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertGetVerifiedAccounts inner catch", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL,(String)exrateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGetVerifiedAccounts", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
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


	public int updateGetVerifiedAccounts(ArrayList<String> exrateData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exrateData.get(0));

		
		try
		{
			updQry.append(" UPDATE	YodleeVerifiedAccountsReqResDtls 	SET						");
			updQry.append("			apiResponse					= ?,						");//3						
			updQry.append("			apiStatus					= ?,						");//4
			updQry.append("			stateResp					= ?,						");//5
			updQry.append("			updatedBy					= ?,						");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 						");//6
			updQry.append(" 	WHERE groupId					= ? 						");//0
			updQry.append(" 	AND	vcId						= ? 	   					");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)exrateData.get(3));
			paramTypes.add(0);
			params.add((String)exrateData.get(4));
			paramTypes.add(0);
			params.add((String)exrateData.get(5));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(6));
			paramTypes.add(0);
			params.add((String)exrateData.get(0));
			paramTypes.add(0);
			params.add((String)exrateData.get(2));
			paramTypes.add(0);
				
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exrateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateGetVerifiedAccounts", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
				updateResult = -1;
			}							
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateGetVerifiedAccounts", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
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


	public int insertGetAccountDetails(ArrayList<String> exrateData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();

		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exrateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO YodleeAccountDetailsReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			achId,							");//2
			insQry.append("			apiStatus,						");//3
			insQry.append("			apiRequest,						");//4	
			insQry.append("			apiMethodType,					");//5	
			insQry.append("			apiUrl,							");//6	
			insQry.append("			AccountId,						");//7			
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//8  
			insQry.append("		      ?,							");//0  
			insQry.append("		      ?,							");//1  
			insQry.append("		      ?,			    			");//2  
			insQry.append("		      ?,			    			");//3  
			insQry.append("		      ?,			    			");//4	
			insQry.append("		      ?,							");//5	
			insQry.append("		      ?,							");//6	
			insQry.append("		      ?,							");//7	
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");//8

			params.add((String)exrateData.get(0));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(2));
			paramTypes.add(0);
			params.add((String)exrateData.get(3));
			paramTypes.add(0);
			params.add((String)exrateData.get(4));
			paramTypes.add(0);
			params.add((String)exrateData.get(5));
			paramTypes.add(0);
			params.add((String)exrateData.get(6));
			paramTypes.add(0);		
			params.add((String)exrateData.get(7));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(8));
			paramTypes.add(0);
		
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exrateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exrateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exrateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exrateData.get(0), new String [] { "vcId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exrateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertGetAccountDetails inner catch", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL,(String)exrateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGetAccountDetails", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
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


	public int updateGetAccountDetails(ArrayList<String> exrateData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exrateData.get(0));
		
		try
		{
			updQry.append(" UPDATE	YodleeAccountDetailsReqResDtls 	SET								");
			updQry.append("			apiResponse					= ?,						");//3						
			updQry.append("			apiStatus					= ?,						");//4
			updQry.append("			accountStatus				= ?,						");//5
			updQry.append("			updatedBy					= ?,						");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 						");//6
			updQry.append(" 	WHERE groupId					= ? 						");//0
			updQry.append(" 	AND	vcId						= ? 	   					");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)exrateData.get(3));
			paramTypes.add(0);
			params.add((String)exrateData.get(4));
			paramTypes.add(0);
			params.add((String)exrateData.get(5));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(6));
			paramTypes.add(0);
			params.add((String)exrateData.get(0));
			paramTypes.add(0);
			params.add((String)exrateData.get(2));
			paramTypes.add(0);
				
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exrateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateGetAccountDetails", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
				updateResult = -1;
			}	
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateGetAccountDetails", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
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
	
	public int updateYodleeCallbackResponseDtls(ArrayList yodleeInfo)
	{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry				= new StringBuffer();
			int updateResult				= -1;		
			String currentdatetime = SQLRepository.getCurrentDatetime((String)yodleeInfo.get(0));
			
			try
			{		
				updQry.append("    UPDATE yodleeFastlinkDtls SET		");					
				updQry.append("    			callbackResponse		=?,	");//4
				updQry.append("    			callbackReceived		=?,	");//5
				updQry.append("    			accountNumber			=?,	");//6
				updQry.append("    			accountName				=?,	");//7
				updQry.append("    			verificationStatus		=?,	");//8
				updQry.append("    			accountType				=?,	");//9
				updQry.append("    			accountStatus			=?,	");//10
				updQry.append("    			balenceAmount			=?,	");//11
				updQry.append("    			rountingNumber			=?,	");//12
				updQry.append("    			isVerAcctsCalled		=?,	");//13
				updQry.append("    			isAcctDtlsCalled		=?,	");//14
				updQry.append("    			isNameMatched			=?,	");//15
				updQry.append("    			nameMatchPer			=?,	");//16
				updQry.append("    			updatedBy				=?,		");//1
				updQry.append("    			updatedUlId				=?,		");//17
				updQry.append("    			updatedDate				= " + currentdatetime + "   	  ");
				updQry.append("    WHERE								");
				updQry.append("    			groupId	=?	 		 		");//0
				updQry.append("    	AND		userId	=? 					");//1
				//updQry.append("    	AND		achId =? 					");//2
				updQry.append("		AND		ydId	= ?					");	//3		
						
				params.add((String)yodleeInfo.get(4));//callbackResponse
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(5));//callbackReceived
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(6));//accountNumber
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(7));//accountName
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(8));//verificationStatus
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(9));//accountType
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(10));//accountStatus
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(11));//balenceAmount
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(12));//rountingNumber
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(13));//isVerAcctsCalled
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(14));//isAcctDtlsCalled
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(15));//isNameMatched
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(16));//nameMatchPerc
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(17));  //updatedUlId
				paramTypes.add(0);	
				params.add((String)yodleeInfo.get(0));//groupId
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(1));//userId
				paramTypes.add(0);
				//params.add((String)yodleeInfo.get(2));//achId
				//paramTypes.add(0);	
				params.add((String)yodleeInfo.get(3));//yodleeId
				paramTypes.add(0);

				try
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes, (String)yodleeInfo.get(0));
				}
				catch (Throwable t)
				{
					Logger.log("Error in updateYodleeDtls", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL,(String)yodleeInfo.get(0));
					updateResult = -1;
				}		
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateYodleeDtls", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL,(String)yodleeInfo.get(0));
				updateResult = -1;
			}
			finally
			{	
				updQry	   = null;
				params     = null;
				paramTypes = null;
			}
			return updateResult;
		
	}


	public int insertYodProviderIdIntDtls(ArrayList<String> exrateData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();

		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exrateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO yodleeGetProviderReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			achId,							");//2
			insQry.append("			apiStatus,						");//3
			insQry.append("			apiRequest,						");//4	
			insQry.append("			apiMethodType,					");//5	
			insQry.append("			apiUrl,							");//6	
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//7  
			insQry.append("		      ?,							");//0  
			insQry.append("		      ?,							");//1  
			insQry.append("		      ?,			    			");//2  
			insQry.append("		      ?,			    			");//3  
			insQry.append("		      ?,			    			");//4	
			insQry.append("		      ?,							");//5	
			insQry.append("		      ?,							");//6	
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");//7

			params.add((String)exrateData.get(0));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(2));
			paramTypes.add(0);
			params.add((String)exrateData.get(3));
			paramTypes.add(0);
			params.add((String)exrateData.get(4));
			paramTypes.add(0);
			params.add((String)exrateData.get(5));
			paramTypes.add(0);
			params.add((String)exrateData.get(6));
			paramTypes.add(0);		
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(7));
			paramTypes.add(0);
		
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exrateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exrateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exrateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exrateData.get(0), new String [] { "vcId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exrateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertYodProviderIdIntDtls inner catch", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL,(String)exrateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertYodProviderIdIntDtls", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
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


	public int updateYodProviderIdIntDtls(ArrayList<String> exrateData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exrateData.get(0));
		
		try
		{
			updQry.append(" UPDATE	yodleeGetProviderReqResDtls 	SET				");
			updQry.append("			apiResponse					= ?,						");//3						
			updQry.append("			apiStatus					= ?,						");//4
			updQry.append("			updatedBy					= ?,						");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 						");//5
			updQry.append(" 	WHERE groupId					= ? 						");//0
			updQry.append(" 	AND	vcId						= ? 	   					");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)exrateData.get(3));
			paramTypes.add(0);
			params.add((String)exrateData.get(4));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(5));
			paramTypes.add(0);
			params.add((String)exrateData.get(0));
			paramTypes.add(0);
			params.add((String)exrateData.get(2));
			paramTypes.add(0);
				
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)exrateData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateYodProviderIdIntDtls", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
				updateResult = -1;
			}	
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateYodProviderIdIntDtls", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, (String)exrateData.get(0));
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

	public ArrayList<String[]> getProviderList(String groupId, String countryCode, String keyword) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		
		try
		{		
	        query.append(" SELECT 					");
	        query.append(" providerId,		 		");
	        query.append(" bankName,		 		");
	        query.append(" status	, 				");
	        query.append(" countryCode,		 		");
	        query.append(" priority,		 		");
	        query.append(" loginUrl,		 		");
	        query.append(" baseUrl,		 			");
	        query.append(" favicon,		 			");
	        query.append(" logo,		 			");
	        query.append(" isactive	,	 			");
	        query.append(" displayOrder,		 	");
	        query.append(" last4digitFlag,		 	");
	        query.append(" retryAttApplicable,		");
	        query.append(" maxRetryAttempt		 	");
	        query.append(" FROM 					");
	        query.append(" yodleeProviderIdMaster  	");
	        query.append(" WHERE 					");
	        query.append(" groupId = ? 				");
	        query.append(" AND countryCode = ? 		");
	        query.append(" AND isActive = 'Y' 		");

	        params.add(groupId); // Add groupId
	        paramTypes.add(0); 
	        params.add(countryCode); // Add countryCode
	        paramTypes.add(0); 
	        
			if(null != keyword && !"".equals(keyword))
			{
			  query.append(" AND bankName like '"+keyword+"%' ");
			}
			
			query.append(" ORDER BY  displayOrder	");
			 
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);  			        
	   	}
	 	catch (Throwable t) 
	   	{
	 		Logger.log("Error in getProviderList", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, groupId);
	   	} 
		finally
		{
			query = null;
			params = null; 
			paramTypes = null; 
		}
		
		return result;
	}
	
	public ArrayList<String[]> getYodleeProviderDetails(String groupId, String countryCode, String providerId) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		
		try
		{		
	        query.append(" SELECT 					");
	        query.append(" providerId,		 		");//0
	        query.append(" bankName,		 		");//1
	        query.append(" status	, 				");//2
	        query.append(" countryCode,		 		");//3
	        query.append(" priority,		 		");//4
	        query.append(" loginUrl,		 		");//5
	        query.append(" baseUrl,		 			");//6
	        query.append(" favicon,		 			");//7
	        query.append(" logo,		 			");//8
	        query.append(" isactive	,	 			");//9
	        query.append(" displayOrder,		 	");//10
	        query.append(" last4digitFlag,		 	");//11
	        query.append(" retryAttApplicable,		");//12
	        query.append(" maxRetryAttempt		 	");//13
	        query.append(" FROM 					");
	        query.append(" yodleeProviderIdMaster  	");
	        query.append(" WHERE 					");
	        query.append(" groupId = ? 				");
	        query.append(" AND countryCode = ? 		");
	        query.append(" AND isActive = 'Y' 		");

	        params.add(groupId); // Add groupId
	        paramTypes.add(0); 
	        params.add(countryCode); // Add countryCode
	        paramTypes.add(0); 
	        
			if(null != providerId && !"".equals(providerId))
			{
				query.append(" AND ( providerId = ?  OR bankname= ?	)");
				
				params.add(providerId); //
			    paramTypes.add(0); 
			    params.add(providerId); // 
			    paramTypes.add(0); 
			}
			
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);  
			
	   	}
	 	catch (Throwable t) 
	   	{
	 		Logger.log("Error in getYodleeProviderDetails", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, groupId);
	   	} 
		finally
		{
			query = null;
			params = null; 
			paramTypes = null; 
		}
		return result;
	}
	
	public int getYodleeAcctVerAttemptCount(String groupId, String userId, String providerId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQry				= new StringBuffer();
		ArrayList result				= new ArrayList();
		int count						= 1;

		try
		{
			selQry.append(" SELECT						");
			selQry.append(" 	count(a.userId)			");//0
			selQry.append(" FROM						");
			selQry.append(" 	 yodleeFastlinkDtls a	");	
			selQry.append(" WHERE						");	
			selQry.append(" 	 a.groupId  = ?			");	
			selQry.append(" AND	 a.userId = ?			");
			selQry.append(" AND	 a.accProviderId = ?			");
			selQry.append(" GROUP BY a.groupId, a.userId, a.accProviderId ");

			params.add(groupId); 
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			params.add(providerId); 
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Exception in getYodleeAcctVerAttemptCount outer ", "YodleeIntegrations.java", "YodleeIntegrations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selQry 		= null;
		}
		
		if(null != result && result.size() > 0)
		{
			count = Integer.parseInt("" + ((String[])result.get(0))[0]);
		}
		
		return count;
	}
	public ArrayList<String[]> getYodleeIdDetails(String groupId, String userId, String yodleeId) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		
		try
		{		
	        query.append(" SELECT					");
	        query.append(" 	accProviderId,			");//0
	        query.append(" 	countryCode,			");//1
	        query.append(" 	enterAcctNo,			");//2
	        query.append(" 	currencyCode,			");//3
	        query.append(" 	bankName				");//4
	        query.append(" FROM						");
	        query.append(" 	 yodleeFastlinkDtls 	");	
	        query.append(" WHERE					");	
	        query.append(" 	 groupId  = ?			");	
	        query.append(" AND	 userId = ?			");
	        query.append(" AND	 ydId = ?			");

	        params.add(groupId); // Add groupId
	        paramTypes.add(0); 
	        params.add(userId); // Add userId
	        paramTypes.add(0); 
	        params.add(yodleeId); // Add yodleeId
	        paramTypes.add(0); 
	        
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);  
			
	   	}
	 	catch (Throwable t) 
	   	{
	 		Logger.log("Error in getYodleeProviderDetails", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL, groupId);
	   	} 
		finally
		{
			query = null;
			params = null; 
			paramTypes = null; 
		}
		return result;
	}
	
	public int updateAchIdAgaintsYodleeId(ArrayList yodleeInfo)
	{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry				= new StringBuffer();
			int updateResult				= -1;		
			String currentdatetime = SQLRepository.getCurrentDatetime((String)yodleeInfo.get(0));
			
			try
			{		
				updQry.append("    UPDATE yodleeFastlinkDtls SET		");					
				updQry.append("    			achId					=?,	");//3
				updQry.append("    			updatedBy				=?,	");//1
				updQry.append("    			updatedUlId				=?,	");//4
				updQry.append("    			updatedDate				= " + currentdatetime + "   	  ");
				updQry.append("    WHERE								");
				updQry.append("    			groupId	=?	 		 		");//0
				updQry.append("    	AND		userId	=? 					");//1
				updQry.append("		AND		ydId	= ?					");//2		
						
				params.add((String)yodleeInfo.get(3));//achId
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(1));//updatedBy
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(4));  //updatedUlId
				paramTypes.add(0);	
				params.add((String)yodleeInfo.get(0));//groupId
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(1));//userId
				paramTypes.add(0);
				params.add((String)yodleeInfo.get(2));//yodleeId
				paramTypes.add(0);

				try
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes, (String)yodleeInfo.get(0));
				}
				catch (Throwable t)
				{
					Logger.log("Error in updateAchIdAgaintsYodleeId", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL,(String)yodleeInfo.get(0));
					updateResult = -1;
				}		
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateAchIdAgaintsYodleeId", "YodleeIntegration.java", "YodleeIntegration", t, Logger.CRITICAL,(String)yodleeInfo.get(0));
				updateResult = -1;
			}
			finally
			{	
				updQry	   = null;
				params     = null;
				paramTypes = null;
			}
			return updateResult;
		
	}
}
