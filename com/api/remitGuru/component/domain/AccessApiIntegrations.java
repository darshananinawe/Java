package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class AccessApiIntegrations {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public AccessApiIntegrations(){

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
			Logger.log("Error in getApiPropDetails", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, groupId);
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
	
	public int insertAccessApiCountries(ArrayList accessData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO AccessApiCountriesReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			sendCountryCode,				");//1
			insQry.append("			paymentType,					");//2
			insQry.append("			requestId,						");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			apiStatus,							");//5
			insQry.append("			isActive,						");//6
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//7		
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(7));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "aacId" });//aacid
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertAccessApiCountries inner catch", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL,(String)accessData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertAccessApiCountries", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int updateAccessApiCountries(ArrayList accessData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));

		try
		{
			updQry.append(" UPDATE	AccessApiCountriesReqResDtls 	SET			");
			updQry.append("			apiResponse					= ? ,		");//3							
			updQry.append("			apiStatus						= ? ,		");//4
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//20
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	aacId						= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateAccessApiCountries", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateAccessApiCountries", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	
	public int insertAccessApiCountryBanks(ArrayList accessData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO AccessApiCountryBanksReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			countryCode,					");//2
			insQry.append("			paymentType,					");//3
			insQry.append("			paymentMode,					");//4
			insQry.append("			requestId,						");//5
			insQry.append("			apiRequest,						");//6
			insQry.append("			apiStatus,							");//7
			insQry.append("			isActive,						");//8
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9		
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,	");
			insQry.append("		      ?)							");

			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(7));
			paramTypes.add(0);
			params.add((String)accessData.get(8));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(9));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "acbId" });//acbid
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertAccessApiCountryBanks inner catch", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL,(String)accessData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertAccessApiCountryBanks", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int updateAccessApiCountryBanks(ArrayList accessData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));

		try
		{
			updQry.append(" UPDATE	AccessApiCountryBanksReqResDtls 	SET			");
			updQry.append("			apiResponse					= ? ,		");//3							
			updQry.append("			apiStatus						= ? ,		");//4
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//20
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	acbId						= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateAccessApiCountryBanks", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateAccessApiCountryBanks", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int insertAccessApiNameEnquiry(ArrayList accessData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO AccessApiNameEnquiryReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			countryCode,					");//2
			insQry.append("			paymentType,					");//3
			insQry.append("			paymentMode,					");//4
			insQry.append("			bankCode,						");//5
			insQry.append("			accountNUmber,					");//6
			insQry.append("			requestId,						");//7
			insQry.append("			apiRequest,						");//8
			insQry.append("			apiStatus,							");//9
			insQry.append("			isActive,						");//10
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//11		
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(7));
			paramTypes.add(0);
			params.add((String)accessData.get(8));
			paramTypes.add(0);
			params.add((String)accessData.get(9));
			paramTypes.add(0);
			params.add((String)accessData.get(10));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(11));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "aneId" });//aneid
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertAccessApiNameEnquiry inner catch", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL,(String)accessData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertAccessApiNameEnquiry", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int updateAccessApiNameEnquiry(ArrayList accessData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));

		try
		{
			updQry.append(" UPDATE	AccessApiNameEnquiryReqResDtls 	SET			");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			responseName				= ? ,		");//4	
			updQry.append("			customerCategory			= ? ,		");//5	
			updQry.append("			apiStatus						= ? ,		");//6
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//7
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	aneId						= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(7));
			paramTypes.add(0);
			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateAccessApiNameEnquiry", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateAccessApiNameEnquiry", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int insertExtBankReqTxnDetails(ArrayList accessData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO ExtBankReqTxnDetails (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			extTxnId,					    ");//1
			insQry.append("			senderFullName,					");//2
			insQry.append("			custType,						");//3
			insQry.append("			gender,							");//4
			insQry.append("			address,						");//5
			insQry.append("			state,							");//6
			insQry.append("			city,							");//7
			insQry.append("			zipCode,						");//8
			insQry.append("			mobilePhoneCode,				");//9
			insQry.append("			mobileNo,						");//10
			insQry.append("			emailId,						");//11
			insQry.append("			dob,							");//12
			insQry.append("			nationality,					");//13
			insQry.append("			IdType,							");//14
			insQry.append("			IdNumber,						");//15
			insQry.append("			IdExpiryDate,					");//16
			insQry.append("			recvFullName,					");//17
			insQry.append("			recvType,						");//18
			insQry.append("			recvAccountType,				");//19
			insQry.append("			recvBranchCode,					");//20
			insQry.append("			recvBankName,					");//21
			insQry.append("			recvAccountNo,					");//22
			insQry.append("			recvAddress,					");//23
			insQry.append("			recvMode,						");//24
			insQry.append("			recvMobilePhoneCode,			");//25
			insQry.append("			recvmMobileNo,					");//26
			insQry.append("			recvMobilewalletName,			");//27
			insQry.append("			sendCountryCode,				");//28
			insQry.append("			sendCurrencyCode,				");//29
			insQry.append("			recvCountryCode,				");//30
			insQry.append("			recvCurrencyCode,				");//31
			insQry.append("			sendModeCode,					");//32
			insQry.append("			programCode,					");//33
			insQry.append("			sendamount,						");//34
			insQry.append("			recvamount,						");//35
			insQry.append("			purpose,						");//36
			insQry.append("			sOfFund,						");//37
			insQry.append("			fee,							");//38
			insQry.append("			exRate,							");//39
			insQry.append("			isTravelRuleData,				");//40
			insQry.append("			institutionCode,				");//41
			insQry.append("			ioInstitutionName,				");//42
			insQry.append("			ioCountryIsoCode,				");//43
			insQry.append("			recvEmailId,					");//44
			insQry.append("			tfPin,							");//45
			insQry.append("			createdBy,						");
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");	
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append(" 	'"+(String)accessData.get(5)+"', 	");//5
			insQry.append("		      ?,							");//6
			insQry.append("		      ?,							");//7
			insQry.append("		      ?,							");//8
			insQry.append("		      ?,							");//9
			insQry.append("		      ?,							");//10
			insQry.append("		      ?,							");//11
			insQry.append("		      ?,			    			");//12
			insQry.append("		      ?,			    			");//13
			insQry.append("		      ?,			    			");//14
			insQry.append("		      ?,			    			");//15
			insQry.append("		      ?,							");//16
			insQry.append("		      ?,							");//17
			insQry.append("		      ?,							");//18
			insQry.append("		      ?,							");//19
			insQry.append("		      ?,							");//20
			insQry.append("		      ?,							");//21
			insQry.append("		      ?,			    			");//22
			insQry.append(" 	'"+(String)accessData.get(23)+"', 	");//23
			insQry.append("		      ?,			    			");//24
			insQry.append("		      ?,			    			");//25
			insQry.append("		      ?,							");//26
			insQry.append("		      ?,							");//27
			insQry.append("		      ?,							");//28
			insQry.append("		      ?,							");//29
			insQry.append("		      ?,							");//30
			insQry.append("		      ?,							");//31
			insQry.append("		      ?,							");//32
			insQry.append("		      ?,							");//33
			insQry.append("		      ?,			    			");//34
			insQry.append("		      ?,			    			");//35
			insQry.append("		      ?,			    			");//36
			insQry.append("		      ?,			    			");//37
			insQry.append("		      ?,							");//38
			insQry.append("		      ?,							");//39
			insQry.append("		      ?,							");//40
			insQry.append("		      ?,							");//41
			insQry.append("		      ?,							");//42
			insQry.append("		      ?,							");//43
			insQry.append("		      ?,							");//44
			insQry.append("		      ?,							");//45
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(7));
			paramTypes.add(0);
			params.add((String)accessData.get(8));
			paramTypes.add(0);
			params.add((String)accessData.get(9));
			paramTypes.add(0);
			params.add((String)accessData.get(10));
			paramTypes.add(0);
			params.add((String)accessData.get(11));
			paramTypes.add(0);
			params.add((String)accessData.get(12));
			paramTypes.add(0);
			params.add((String)accessData.get(13));
			paramTypes.add(0);
			params.add((String)accessData.get(14));
			paramTypes.add(0);
			params.add((String)accessData.get(15));
			paramTypes.add(0);
			params.add((String)accessData.get(16));
			paramTypes.add(0);
			params.add((String)accessData.get(17));
			paramTypes.add(0);
			params.add((String)accessData.get(18));
			paramTypes.add(0);
			params.add((String)accessData.get(19));
			paramTypes.add(0);
			params.add((String)accessData.get(20));
			paramTypes.add(0);
			params.add((String)accessData.get(21));
			paramTypes.add(0);
			params.add((String)accessData.get(22));
			paramTypes.add(0);
			params.add((String)accessData.get(24));
			paramTypes.add(0);
			params.add((String)accessData.get(25));
			paramTypes.add(0);
			params.add((String)accessData.get(26));
			paramTypes.add(0);
			params.add((String)accessData.get(27));
			paramTypes.add(0);
			params.add((String)accessData.get(28));
			paramTypes.add(0);
			params.add((String)accessData.get(29));
			paramTypes.add(0);
			params.add((String)accessData.get(30));
			paramTypes.add(0);
			params.add((String)accessData.get(31));
			paramTypes.add(0);
			params.add((String)accessData.get(32));
			paramTypes.add(0);
			params.add((String)accessData.get(33));
			paramTypes.add(0);
			params.add((String)accessData.get(34));
			paramTypes.add(0);
			params.add((String)accessData.get(35));
			paramTypes.add(0);
			params.add((String)accessData.get(36));
			paramTypes.add(0);
			params.add((String)accessData.get(37));
			paramTypes.add(0);
			params.add((String)accessData.get(38));
			paramTypes.add(0);
			params.add((String)accessData.get(39));
			paramTypes.add(0);
			params.add((String)accessData.get(40));
			paramTypes.add(0);
			params.add((String)accessData.get(41));
			paramTypes.add(0);
			params.add((String)accessData.get(42));
			paramTypes.add(0);
			params.add((String)accessData.get(43));
			paramTypes.add(0);
			params.add((String)accessData.get(44));
			paramTypes.add(0);
			params.add((String)accessData.get(45));
			paramTypes.add(0);
			params.add("0");//userId
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "EXRATEID" });//extTxnId
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertExtBankReqTxnDetails inner catch", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL,(String)accessData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertExtBankReqTxnDetails", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int insertExtBankReqFailTxnDetails(ArrayList accessData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO ExtBankReqFailTxnDetails (  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			extTxnId,					    ");//1
			insQry.append("			senderFullName,					");//2
			insQry.append("			custType,						");//3
			insQry.append("			gender,							");//4
			insQry.append("			address,						");//5
			insQry.append("			state,							");//6
			insQry.append("			city,							");//7
			insQry.append("			zipCode,						");//8
			insQry.append("			mobilePhoneCode,				");//9
			insQry.append("			mobileNo,						");//10
			insQry.append("			emailId,						");//11
			insQry.append("			dob,							");//12
			insQry.append("			nationality,					");//13
			insQry.append("			IdType,							");//14
			insQry.append("			IdNumber,						");//15
			insQry.append("			IdExpiryDate,					");//16
			insQry.append("			recvFullName,					");//17
			insQry.append("			recvType,						");//18
			insQry.append("			recvAccountType,				");//19
			insQry.append("			recvBranchCode,					");//20
			insQry.append("			recvBankName,					");//21
			insQry.append("			recvAccountNo,					");//22
			insQry.append("			recvAddress,					");//23
			insQry.append("			recvMode,						");//24
			insQry.append("			recvMobilePhoneCode,			");//25
			insQry.append("			recvmMobileNo,					");//26
			insQry.append("			recvMobilewalletName,			");//27
			insQry.append("			sendCountryCode,				");//28
			insQry.append("			sendCurrencyCode,				");//29
			insQry.append("			recvCountryCode,				");//30
			insQry.append("			recvCurrencyCode,				");//31
			insQry.append("			sendModeCode,					");//32
			insQry.append("			programCode,					");//33
			insQry.append("			sendamount,						");//34
			insQry.append("			recvamount,						");//35
			insQry.append("			purpose,						");//36
			insQry.append("			sOfFund,						");//37
			insQry.append("			fee,							");//38
			insQry.append("			exRate,							");//39
			insQry.append("			isTravelRuleData,				");//40
			insQry.append("			institutionCode,				");//41
			insQry.append("			ioInstitutionName,				");//42
			insQry.append("			ioCountryIsoCode,				");//43
			insQry.append("			recvEmailId,					");//44
			insQry.append("			errorCode,						");//45
			insQry.append("			errorMessage,					");//46
			insQry.append("			createdBy,						");//
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//		
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(7));
			paramTypes.add(0);
			params.add((String)accessData.get(8));
			paramTypes.add(0);
			params.add((String)accessData.get(9));
			paramTypes.add(0);
			params.add((String)accessData.get(10));
			paramTypes.add(0);
			params.add((String)accessData.get(11));
			paramTypes.add(0);
			params.add((String)accessData.get(12));
			paramTypes.add(0);
			params.add((String)accessData.get(13));
			paramTypes.add(0);
			params.add((String)accessData.get(14));
			paramTypes.add(0);
			params.add((String)accessData.get(15));
			paramTypes.add(0);
			params.add((String)accessData.get(16));
			paramTypes.add(0);
			params.add((String)accessData.get(17));
			paramTypes.add(0);
			params.add((String)accessData.get(18));
			paramTypes.add(0);
			params.add((String)accessData.get(19));
			paramTypes.add(0);
			params.add((String)accessData.get(20));
			paramTypes.add(0);
			params.add((String)accessData.get(21));
			paramTypes.add(0);
			params.add((String)accessData.get(22));
			paramTypes.add(0);
			params.add((String)accessData.get(23));
			paramTypes.add(0);
			params.add((String)accessData.get(24));
			paramTypes.add(0);
			params.add((String)accessData.get(25));
			paramTypes.add(0);
			params.add((String)accessData.get(26));
			paramTypes.add(0);
			params.add((String)accessData.get(27));
			paramTypes.add(0);
			params.add((String)accessData.get(28));
			paramTypes.add(0);
			params.add((String)accessData.get(29));
			paramTypes.add(0);
			params.add((String)accessData.get(30));
			paramTypes.add(0);
			params.add((String)accessData.get(31));
			paramTypes.add(0);
			params.add((String)accessData.get(32));
			paramTypes.add(0);
			params.add((String)accessData.get(33));
			paramTypes.add(0);
			params.add((String)accessData.get(34));
			paramTypes.add(0);
			params.add((String)accessData.get(35));
			paramTypes.add(0);
			params.add((String)accessData.get(36));
			paramTypes.add(0);
			params.add((String)accessData.get(37));
			paramTypes.add(0);
			params.add((String)accessData.get(38));
			paramTypes.add(0);
			params.add((String)accessData.get(39));
			paramTypes.add(0);
			params.add((String)accessData.get(40));
			paramTypes.add(0);
			params.add((String)accessData.get(41));
			paramTypes.add(0);
			params.add((String)accessData.get(42));
			paramTypes.add(0);
			params.add((String)accessData.get(43));
			paramTypes.add(0);
			params.add((String)accessData.get(44));
			paramTypes.add(0);
			params.add((String)accessData.get(45));
			paramTypes.add(0);
			params.add((String)accessData.get(46));
			paramTypes.add(0);
			params.add("0");//userId
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "tfPin" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertExtBankReqFailTxnDetails inner catch", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL,(String)accessData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertExtBankReqFailTxnDetails", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int updateTfpinRelease(String groupId, String tfpin)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try
		{
			updQry.append(" UPDATE	ExtBankReqTxnDetails 	SET			");
			updQry.append("			isReleased					= 'Y', 		");	
			updQry.append("			updatedBy					= '-7',		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ " ");
			updQry.append(" WHERE	tfPin						= ? 		");//0

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add(tfpin);
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateAccessApiCountryBanks", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateAccessApiCountryBanks", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, groupId);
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
	
	public int checkDuplicateTxnRecvExists(String groupId, String extTxnId) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result 						= -1;
		StringBuffer query			= new StringBuffer();

		query.append(" SELECT extTxnId from ExtBankReqTxnDetails WHERE extTxnId = ? and  groupId = ?	");
		
		params.add(extTxnId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			recordData = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			if(recordData != null && recordData.size() > 0)
			{
				result = -9;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getPaymentModeList1", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public int insertAccessApiAddPayment(ArrayList accessData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO AccessApiAddpaymentReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			tfpin,							");//2
			insQry.append("			extReferenceNumber	,			");//3
			insQry.append("			requestId,						");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			apiStatus,						");//6
			insQry.append("			isActive,						");//7
			insQry.append("			createdBy,						");//8
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9		
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(7));
			paramTypes.add(0);
			params.add((String)accessData.get(8));
			paramTypes.add(0);
			params.add((String)accessData.get(9));
			paramTypes.add(0);
						
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "aapId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertAccessApiAddPayment inner catch", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL,(String)accessData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertAccessApiAddPayment", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int updateAccessApiAddPayment(ArrayList accessData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));

		try
		{
			updQry.append(" UPDATE	AccessApiAddpaymentReqResDtls 	SET			");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			referenceNumber				= ? ,		");//4	
			updQry.append("			txnStatus					= ? ,		");//5	
			updQry.append("			apiStatus						= ? ,		");//6
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//7
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	aapId						= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(7));
			paramTypes.add(0);
			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateAccessApiAddPayment", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateAccessApiAddPayment", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int insertAccessApiPaymentFee(ArrayList accessData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO AccessApiPaymentFeeReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			tfpin,							");//2
			insQry.append("			extReferenceNumber	,			");//3
			insQry.append("			requestId,						");//4
			insQry.append("			apiRequest,						");//5
			insQry.append("			apiStatus,						");//6
			insQry.append("			isActive,						");//7
			insQry.append("			createdBy,						");//8
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//9		
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(7));
			paramTypes.add(0);
			params.add((String)accessData.get(8));
			paramTypes.add(0);
			params.add((String)accessData.get(9));
			paramTypes.add(0);
						
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "aapfId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertAccessApiPaymentFee inner catch", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL,(String)accessData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertAccessApiPaymentFee", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int updateAccessApiPaymentFee(ArrayList accessData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));

		try
		{
			updQry.append(" UPDATE	AccessApiPaymentFeeReqResDtls 	SET		");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			gateway						= ? ,		");//4	
			updQry.append("			fee							= ? ,		");//5	
			updQry.append("			apiStatus					= ? ,		");//6
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//7
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	aapfId						= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(7));
			paramTypes.add(0);
			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateAccessApiPaymentFee", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateAccessApiPaymentFee", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int insertAccessFetchTransactions(ArrayList accessData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO AccessApiFetchTransactionsReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			requestId,						");//2
			insQry.append("			transactionDate,				");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			apiStatus,						");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//7		
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(7));
			paramTypes.add(0);
						
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "aftId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertAccessFetchTransactions inner catch", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL,(String)accessData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertAccessFetchTransactions", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int updateAccessFetchTransactions(ArrayList accessData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));

		try
		{
			updQry.append(" UPDATE	AccessApiFetchTransactionsReqResDtls 	SET			");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//5
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	aftId						= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateAccessFetchTransactions", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateAccessFetchTransactions", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int insertAccessTransactionStatus(ArrayList accessData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO AccessTransactionStatusReqResDtls (    ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			tfpin,							");//2
			insQry.append("			aaRefNo,						");//3
			insQry.append("			apiRequest,						");//4
			insQry.append("			apiStatus,						");//5
			insQry.append("			createdBy,						");//6
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//7		
			insQry.append("		      ?,							");
			insQry.append("		      ?,							");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,			    			");
			insQry.append("		      ?,							");
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?)							");

			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(7));
			paramTypes.add(0);
						
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)accessData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)accessData.get(0), new String [] { "atsId" });//atsid
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertAccessTransactionStatus inner catch", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL,(String)accessData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertAccessTransactionStatus", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
	
	public int updateAccessTransactionStatus(ArrayList accessData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)accessData.get(0));

		try
		{
			updQry.append(" UPDATE	AccessTransactionStatusReqResDtls 	SET			");
			updQry.append("			apiResponse					= ? ,		");//3
			updQry.append("			apiStatus					= ? ,		");//4
			updQry.append("			aaTxnStatus					= ? ,		");//5
			updQry.append("			updatedBy					= ?,		");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 		");//6
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	atsId						= ? 	    ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)accessData.get(3));
			paramTypes.add(0);
			params.add((String)accessData.get(4));
			paramTypes.add(0);
			params.add((String)accessData.get(5));
			paramTypes.add(0);
			params.add((String)accessData.get(1));
			paramTypes.add(0);
			params.add((String)accessData.get(6));
			paramTypes.add(0);
			params.add((String)accessData.get(0));
			paramTypes.add(0);
			params.add((String)accessData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)accessData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateAccessTransactionStatus", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateAccessTransactionStatus", "AccessApiIntegrations.java", "AccessApiIntegrations", t, Logger.CRITICAL, (String)accessData.get(0));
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
