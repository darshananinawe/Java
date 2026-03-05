package com.api.remitGuru.component.domain;

import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class BeneValidationIntegration {

	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public BeneValidationIntegration(){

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
			Logger.log("Error in getApiPropDetails", "BeneValidationIntegration.java", "BeneValidationIntegration", t, Logger.CRITICAL, groupId);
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
	//NameMatchWithPercentage
	public int insertNameMatchWithPercentage(ArrayList exRateData)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		
		try
		{		
			insQry.append(" INSERT INTO NameMatchPerReqResDtls(  ");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			recvNickName,					");//2
			insQry.append("			beneAccNo,					    ");//3
			insQry.append("			beneIFSC,				        ");//4
			insQry.append("			senderName,				         ");//5
			insQry.append("			remMobile,				         ");//6
			insQry.append("			retailerCode,				     ");//7
			insQry.append("			bcID,				             ");//8
			insQry.append("			beneficiaryName,				 ");//9
			insQry.append("			remName,				         ");//10
			insQry.append("			apiRequest,						");//11
			insQry.append("			apiStatus,						");//12
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId,  					");//13
			insQry.append("			apiMethodType,					");//14
			insQry.append("			apiURL )	VALUES	(			");//15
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
			insQry.append("		      ?,							");//12
			insQry.append("		      ?,							");//1
			insQry.append("		 " + currentdatetime +" ,			");
			insQry.append("		      ?,							");//13 
			insQry.append("		      ?,							");//14
			insQry.append("		      ?)							");//15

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
			params.add((String)exRateData.get(12));
			paramTypes.add(0);
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(13));
			paramTypes.add(0);
			params.add((String)exRateData.get(14));
			paramTypes.add(0);
			params.add((String)exRateData.get(15));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "EXRATEID" });
				else if("POSTGRE".equals(com.api.remitGuru.component.util.dao.SQLRepository.getDatabaseType((String)exRateData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "nmpId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertNameMatchWithPercentage inner catch", "BeneValidationIntegration.java", "NameMatchWithPercentage", t, Logger.CRITICAL,(String)exRateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertNameMatchWithPercentage", "BeneValidationIntegration.java", "NameMatchWithPercentage", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	public int updateNameMatchWithPercentage(ArrayList exRateData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
		
		try
		{
			updQry.append(" UPDATE	NameMatchPerReqResDtls SET		");
			updQry.append("			apiResponse					= ? ,		");//3			
			updQry.append("			apiStatus					= ? ,		");//4 
			updQry.append("		    actCode				        = ? ,		");//5
			updQry.append("	        response			        = ? ,		");//6
			updQry.append("			bankRRN				     	= ? ,		");//7
			updQry.append("			beneName				    = ? ,		");//8
			updQry.append("			matchPer					= ? ,		");//9
			updQry.append("			updatedBy					= ? ,		");//1//userId
			updQry.append("			updatedDate					= " + currentdatetime + ",");
			updQry.append("			updatedUlId					= ? 		");//10
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append(" 	AND	nmpId						= ? 	    ");//2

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
			params.add((String)exRateData.get(1));
			paramTypes.add(0);
			params.add((String)exRateData.get(10));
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
				Logger.log("Error in updateNameMatchWithPercentage", "BeneValidationIntegration.java", "NameMatchWithPercentage", t, Logger.CRITICAL, (String)exRateData.get(0));
				updateResult = -1;
			}				
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateNameMatchWithPercentage", "BeneValidationIntegration.java", "NameMatchWithPercentage", t, Logger.CRITICAL, (String)exRateData.get(0));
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
	
	//IMPSNameEquiry
	
		public int insertIMPSNameEquiry(ArrayList exRateData)
		{     
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			int insertResult				= -1;		
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
			
			try
			{		
				insQry.append(" INSERT INTO IMPSNameEquiryReqResDtls(  ");
				insQry.append("			groupId,					    ");//0
				insQry.append("			userId,					    	");//1
				insQry.append("			recvNickName,					");//2
				insQry.append("			beneAccNo,					    ");//3
				insQry.append("			beneIFSC,				        ");//4
				insQry.append("			paymentRef,				         ");//5
				insQry.append("			remName,				         ");//6
				insQry.append("			remMobile,				         ");//7
				insQry.append("			retailerCode,				     ");//8
				insQry.append("			bcID,				             ");//9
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
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exRateData.get(0), new String [] { "imId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exRateData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertIMPSNameEquiry inner catch", "BeneValidationIntegration.java", "IMPSNameEquiry", t, Logger.CRITICAL,(String)exRateData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in insertIMPSNameEquiry", "BeneValidationIntegration.java", "IMPSNameEquiry", t, Logger.CRITICAL, (String)exRateData.get(0));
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
		
		public int updateIMPSNameEquiry(ArrayList exRateData)
		{      
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer updQry 			= new StringBuffer();
			int updateResult 				= -1;
			String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exRateData.get(0));
			
			try
			{
				updQry.append(" UPDATE	IMPSNameEquiryReqResDtls SET		");
				updQry.append("			apiResponse					= ? ,		");//3				
				updQry.append("			apiStatus					= ? ,		");//4
				updQry.append("		    actCode				        = ? ,		");//5
				updQry.append("	        response			        = ? ,		");//6
				updQry.append("			bankRRN				     	= ? ,		");//7
				updQry.append("			beneName				    = ? ,		");//8
				updQry.append("			updatedBy					= ? ,		");//1
				updQry.append("			updatedDate					= " + currentdatetime + ",");
				updQry.append("			updatedUlId					= ? 		");//9
				updQry.append(" WHERE	groupId						= ? 		");//0
				updQry.append(" 	AND	imId						= ? 	    ");//2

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
				params.add((String)exRateData.get(1));
				paramTypes.add(0);
				params.add((String)exRateData.get(9));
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
					Logger.log("Error in updateIMPSNameEquiry", "BeneValidationIntegration.java", "IMPSNameEquiry", t, Logger.CRITICAL, (String)exRateData.get(0));
					updateResult = -1;
				}				
			}	
			catch(Throwable t)
			{
				Logger.log("Error in updateIMPSNameEquiry", "BeneValidationIntegration.java", "IMPSNameEquiry", t, Logger.CRITICAL, (String)exRateData.get(0));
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
		
	public int insertUpiValidationData(ArrayList<String> exrateData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();

		int insertResult				= -1;		
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exrateData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO UPIValidationAPIReqResDtls (    		");
			insQry.append("			groupId,					    ");//0
			insQry.append("			userId,					    	");//1
			insQry.append("			recvNickName,					");//2
			insQry.append("			apiStatus,						");//3
			insQry.append("			apiRequest,						");//4	
			insQry.append("			apiMethodType,					");//12	
			insQry.append("			apiUrl,							");//13	
			insQry.append("			mobile,							");//5
			insQry.append("			seqNo,							");//6
			insQry.append("			profileId,						");//7
			insQry.append("			channelCode,					");//8
			insQry.append("			virtualAddress,					");//9
			insQry.append("			payeeName,						");//10	
			insQry.append("			createdBy,						");//1
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//11
			insQry.append("		      ?,							");//0
			insQry.append("		      ?,							");//1
			insQry.append("		      ?,			    			");//2
			insQry.append("		      ?,			    			");//3
			insQry.append("		      ?,			    			");//4
			insQry.append("		      ?,			    			");//12
			insQry.append("		      ?,							");//13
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
			params.add((String)exrateData.get(12));
			paramTypes.add(0);
			params.add((String)exrateData.get(13));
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
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)exrateData.get(0), new String [] { "upiValId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)exrateData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertUpiValidationData inner catch", "BeneValidationIntegration.java", "BeneUpiValidation", t, Logger.CRITICAL,(String)exrateData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertUpiValidationData", "BeneValidationIntegration.java", "BeneUpiValidation", t, Logger.CRITICAL, (String)exrateData.get(0));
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

	public int updateUpiValidationData(ArrayList<String> exrateData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = com.api.remitGuru.component.util.dao.SQLRepository.getCurrentDatetime((String)exrateData.get(0));

		try
		{
			updQry.append(" UPDATE	UPIValidationAPIReqResDtls 	SET									");
			updQry.append("			apiResponse					= ?,						");//3						
			updQry.append("			apiStatus					= ?,						");//4
			updQry.append("			success						= ?,						");//5
			updQry.append("			response					= ?,						");//6
			updQry.append("			message						= ?,						");//7
			updQry.append("			BankRRN						= ?,						");//8
			updQry.append("			UpiTranlogId				= ?,						");//9
			updQry.append("			UserProfile					= ?,						");//10
			updQry.append("			SeqNo						= ?,						");//11
			updQry.append("			ifsc						= ?,						");//12
			updQry.append("			isActive					= ?,						");//13
			updQry.append("			updatedBy					= ?,						");//1
			updQry.append("			updatedDate					= " + currentdatetime 	+ ",");
			updQry.append("			updatedUlId					= ? 						");//14
			updQry.append(" 	WHERE groupId					= ? 						");//0
			updQry.append(" 	AND	upiValId					= ? 	   					");//2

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
			params.add((String)exrateData.get(8));
			paramTypes.add(0);
			params.add((String)exrateData.get(9));
			paramTypes.add(0);
			params.add((String)exrateData.get(10));
			paramTypes.add(0);
			params.add((String)exrateData.get(11));
			paramTypes.add(0);
			params.add((String)exrateData.get(12));
			paramTypes.add(0);
			params.add((String)exrateData.get(13));
			paramTypes.add(0);
			params.add((String)exrateData.get(1));
			paramTypes.add(0);
			params.add((String)exrateData.get(14));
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
				Logger.log("Error in updateUpiValidationData", "BeneValidationIntegration.java", "BeneUpiValidation", t, Logger.CRITICAL, (String)exrateData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateUpiValidationData", "BeneValidationIntegration.java", "BeneUpiValidation", t, Logger.CRITICAL, (String)exrateData.get(0));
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
