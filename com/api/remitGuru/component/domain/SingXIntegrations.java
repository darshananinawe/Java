package com.api.remitGuru.component.domain;

import java.util.ArrayList;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			SingXIntegrations

*  Methods List: 

    public ArrayList insertSingXDetails(ArrayList singXData) 
    
*/

public class SingXIntegrations 
{
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public SingXIntegrations(){

		repository = new SQLRepository();
	}
	
	public int insertSingXDetails(ArrayList singXData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)singXData.get(0));
		
		try
		{			
			insQry.append(" INSERT INTO txnSingXDtls (				");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			createdBy,						");//4
			insQry.append("			createdUlId,					");//5
			insQry.append("			createdDate  )	VALUES	(		");//6		
			insQry.append("		      ?,?,							");
			insQry.append("		      ?,?,			    			");
			insQry.append("		      ?,?,		    				");
			insQry.append("		 " + currentdatetime +" )			");//createdDate 
						
			params.add((String)singXData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)singXData.get(1));
			paramTypes.add(0);
			params.add((String)singXData.get(2));
			paramTypes.add(0);
			params.add((String)singXData.get(3));
			paramTypes.add(0);
			params.add((String)singXData.get(1));
			paramTypes.add(0);
			params.add((String)singXData.get(4));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)singXData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)singXData.get(0), new String [] { "txnSXId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)singXData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)singXData.get(0), new String [] { "txnSXId" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)singXData.get(0));
				
				if(insertResult != 1)
					Logger.log("\n insertSingXDetails params : " + params + "\n insertResult : " + insertResult, "SingXIntegrations.java", "SingXIntegrations", null, Logger.INFO, (String)singXData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertSingXDetails inner catch", "SingXIntegrations.java", "SingXIntegrations", t, Logger.CRITICAL,(String)singXData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertSingXDetails", "SingXIntegrations.java", "SingXIntegrations", t, Logger.CRITICAL, (String)singXData.get(0));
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

	public int updateSingXDetails(ArrayList singXData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)singXData.get(0));
		
		try
		{
			updQry.append(" UPDATE txnSingXDtls  SET	");
			updQry.append("		apiResponse		= ?,	");
			updQry.append("		apiStatus		= ?,	");
			
			if("ADD_RECEIVER".equalsIgnoreCase((String)singXData.get(2) == null ? "" : (String)singXData.get(2)))
				updQry.append("		nickName	= ?,	");
			else
				updQry.append("		customerId	= ?,	");
			
			updQry.append("		corridorName	= ?,	");
			updQry.append("		exchangeRate	= ?,	");
			updQry.append("		singxFee		= ?,	");
			updQry.append("		totalPayable	= ?,	");
			updQry.append("		receiversingxFee= ?,	");
			updQry.append("		feeBourneBy		= ?,	");
			updQry.append("		validUntil		= ?,	");
			updQry.append("		quoteId			= ?,	");
			updQry.append("		ceilingRate		= ?,	");
			updQry.append("		exRateBeforeCeiling		= ?,	");
			updQry.append("		deltaPercent	= ?,	");
			updQry.append("		deltaFixed		= ?,	");
			updQry.append("		baseRate		= ?,	");
			updQry.append("		sendAmount		= ?,	");
			updQry.append("		receiveAmount	= ?,	");
			updQry.append("		updatedBy		= ?,	");
			updQry.append("		updatedUlId		= ?,	");			
			updQry.append("		updatedDate = "+ currentdatetime +"	");		
						
			if("CREATE_TRANSACTION".equalsIgnoreCase((String)singXData.get(2) == null ? "" : (String)singXData.get(2)) || "TRANSACTION_HISTORY".equalsIgnoreCase((String)singXData.get(2) == null ? "" : (String)singXData.get(2)))
			{
				updQry.append("		,rgtn	= ?			");
				updQry.append("		,transactionId	= ?	");
			}
			
			if("TRANSACTION_HISTORY".equalsIgnoreCase((String)singXData.get(2) == null ? "" : (String)singXData.get(2)))
			{
				updQry.append("		,transactionStatus	= ?	");
			}
			
			updQry.append(" WHERE						");
			updQry.append(" 	txnSXId			= ?		");
				
			params.add((String)singXData.get(5));	//apiResponse
			paramTypes.add(0);
			params.add((String)singXData.get(6));	//apiStatus
			paramTypes.add(0);
			params.add((String)singXData.get(8));	//customerId
			paramTypes.add(0);
			params.add((String)singXData.get(9));	//corridorName
			paramTypes.add(0);
			params.add((String)singXData.get(10));	//exchangeRate
			paramTypes.add(0);
			params.add((String)singXData.get(11));	//singxFee
			paramTypes.add(0);
			params.add((String)singXData.get(12));	//totalPayable
			paramTypes.add(0);
			params.add((String)singXData.get(13));	//receiversingxFee
			paramTypes.add(0);
			params.add((String)singXData.get(14));	//feeBourneBy
			paramTypes.add(0);
			params.add((String)singXData.get(15));	//validUntil
			paramTypes.add(0);
			params.add((String)singXData.get(16));	//quoteId
			paramTypes.add(0);
			params.add((String)singXData.get(17));	//ceilingRate
			paramTypes.add(0);
			params.add((String)singXData.get(18));	//exRateBeforeCeiling
			paramTypes.add(0);
			params.add((String)singXData.get(19));	//deltaPercent
			paramTypes.add(0);
			params.add((String)singXData.get(20));	//deltaFixed
			paramTypes.add(0);
			params.add((String)singXData.get(21));	//baseRate
			paramTypes.add(0);
			params.add((String)singXData.get(22));	//sendAmount
			paramTypes.add(0);
			params.add((String)singXData.get(23));	//receiveAmount
			paramTypes.add(0);
			params.add((String)singXData.get(1));	//updatedBy
			paramTypes.add(0);
			params.add((String)singXData.get(4));	//updatedUlId
			paramTypes.add(0);
			
			if("CREATE_TRANSACTION".equalsIgnoreCase((String)singXData.get(2) == null ? "" : (String)singXData.get(2)) || "TRANSACTION_HISTORY".equalsIgnoreCase((String)singXData.get(2) == null ? "" : (String)singXData.get(2)))
			{
				params.add((String)singXData.get(24));	//rgtn
				paramTypes.add(0);
				params.add((String)singXData.get(25));	//transactionId
				paramTypes.add(0);
			}
			
			if("TRANSACTION_HISTORY".equalsIgnoreCase((String)singXData.get(2) == null ? "" : (String)singXData.get(2)))
			{
				params.add((String)singXData.get(26));	//transactionStatus
				paramTypes.add(0);
			}
			
			params.add((String)singXData.get(7));	//txnSXId
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)singXData.get(0));
			
			if(updateResult != 1)
				Logger.log("\n updateSingXDetails params : " + params + "\n updateResult : " + updateResult, "SingXIntegrations.java", "SingXIntegrations", null, Logger.INFO, (String)singXData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateSingXDetails", "SingXIntegrations.java", "SingXIntegrations", t, Logger.CRITICAL, (String)singXData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return updateResult;
	}

	public int updateReceiverSingxStatus(ArrayList updRecData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE receiver  SET	");
			updQry.append("		singXReceiverId = ?	");
			updQry.append("	WHERE					");
			updQry.append("		groupId = ?			");
			updQry.append("	AND	userId	= ?			");
			updQry.append("	AND	nickName = ?		");

			params.add((String)updRecData.get(3));	//singXReceiverId
			paramTypes.add(0);
			params.add((String)updRecData.get(0));	//groupId
			paramTypes.add(0);
			params.add((String)updRecData.get(1));	//userId
			paramTypes.add(0);
			params.add((String)updRecData.get(2));	//nickName
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)updRecData.get(0));
			
			if(updateResult != 1)
				Logger.log("\n updateReceiverSingxStatus params : " + params + "\n updateResult : " + updateResult, "SingXIntegrations.java", "SingXIntegrations", null, Logger.INFO, (String)updRecData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateReceiverSingxStatus", "SingXIntegrations.java", "SingXIntegrations", t, Logger.CRITICAL, (String)updRecData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return updateResult;
	}

	public int updateSingxCustomerId(ArrayList updRecData) 
	{	
		StringBuffer updQry 							= new StringBuffer();
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int updateResult 								= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)updRecData.get(0));
		
		try
		{
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			updQry  = new StringBuffer();
			
			if(!"".equals((String)updRecData.get(2) == null ? "" : (String)updRecData.get(2)) || !"".equals((String)updRecData.get(3) == null ? "" : (String)updRecData.get(3)))
			{
				updQry.append(" UPDATE sender  SET		");
				
				if(!"".equals((String)updRecData.get(2) == null ? "" : (String)updRecData.get(2)))
				{
					updQry.append("		singxcustomerId = ?	");
					
					params.add((String)updRecData.get(2));	//singxcustomerId
					paramTypes.add(0);
				}
				
				if(!"".equals((String)updRecData.get(3) == null ? "" : (String)updRecData.get(3)))
				{
					if(!"".equals((String)updRecData.get(2) == null ? "" : (String)updRecData.get(2)))
						updQry.append("		,				");
						
					updQry.append("		singxSenderId = ?	");
					
					params.add((String)updRecData.get(3));	//singxSenderId
					paramTypes.add(0);
				}
				
				updQry.append("	WHERE					");
				updQry.append("		groupId = ?			");
				updQry.append("	AND	userId	= ?			");
	
				quries.add(updQry.toString());			
				
				params.add((String)updRecData.get(0));	//groupId
				paramTypes.add(0);
				params.add((String)updRecData.get(1));	//userId
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);	
			}

			if(!"".equals((String)updRecData.get(4) == null ? "" : (String)updRecData.get(4)) || !"".equals((String)updRecData.get(9) == null ? "" : (String)updRecData.get(9)))
			{
				updQry = new StringBuffer();				
				
				updQry.append(" UPDATE	SenderKYCDetails  SET	");
				
				if(!"".equals((String)updRecData.get(4) == null ? "" : (String)updRecData.get(4)))
					updQry.append("		isSingXOTPVerified	= ?		");
				
				if(!"".equals((String)updRecData.get(9) == null ? "" : (String)updRecData.get(9)))
				{
					if(!"".equals((String)updRecData.get(4) == null ? "" : (String)updRecData.get(4)))
						updQry.append("		,		");
					
					if("token".equalsIgnoreCase((String)updRecData.get(9) == null ? "" : (String)updRecData.get(9)))
					{
						updQry.append("		kycMakerDate = " + currentdatetime + "	"); 
						updQry.append("		,kycMakerComments = ?		");
					}
					else
						updQry.append("		singxExistingCustomer	= ?		");
				}
								
				updQry.append("	WHERE							");
				updQry.append("		groupId = ?					");
				updQry.append("	AND	userId	= ?					");
				
				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				if(!"".equals((String)updRecData.get(4) == null ? "" : (String)updRecData.get(4)))
				{
					params.add((String)updRecData.get(4));	//isSingXOTPVerified
					paramTypes.add(0);
				}
				
				if(!"".equals((String)updRecData.get(9) == null ? "" : (String)updRecData.get(9)))
				{
					if("token".equalsIgnoreCase((String)updRecData.get(9) == null ? "" : (String)updRecData.get(9)))
					{
						params.add((String)updRecData.get(10));	//kycMakerDate
						paramTypes.add(0);
					}
					else
					{
						params.add((String)updRecData.get(9));	//singxExistingCustomer
						paramTypes.add(0);
					}
				}
				
				params.add((String)updRecData.get(0));	//groupId
				paramTypes.add(0);
				params.add((String)updRecData.get(1));	//userId
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);	
			}
			
			if(!"".equals((String)updRecData.get(5) == null ? "" : (String)updRecData.get(5)) || !"".equals((String)updRecData.get(6) == null ? "" : (String)updRecData.get(6)) || !"".equals((String)updRecData.get(8) == null ? "" : (String)updRecData.get(8)))
			{
				updQry = new StringBuffer();				

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				updQry.append(" UPDATE	UserVerificationDetails  SET	");
				
				if(!"".equals((String)updRecData.get(5) == null ? "" : (String)updRecData.get(5)))
				{
					updQry.append("		nationalId = ?	");
					
					params.add((String)updRecData.get(5));	//nationalId
					paramTypes.add(0);
				}
				
				if(!"".equals((String)updRecData.get(6) == null ? "" : (String)updRecData.get(6)) || !"".equals((String)updRecData.get(8) == null ? "" : (String)updRecData.get(8)))
				{
					if(!"".equals((String)updRecData.get(5) == null ? "" : (String)updRecData.get(5)))
						updQry.append("		,				");
						
					updQry.append("		medicareCardNo = ?	");
					updQry.append("		,isMedicareCardNoAvail = ?	");
					
					params.add((String)updRecData.get(6));	//medicareCardNo
					paramTypes.add(0);
					params.add((String)updRecData.get(8));	//isMedicareCardNoAvail
					paramTypes.add(0);
				}
				
				updQry.append("	WHERE							");
				updQry.append("		groupId = ?					");
				updQry.append("	AND	userId	= ?					");
				updQry.append("	AND	countryCode	= ?				");
				
				quries.add(updQry.toString());
				
				params.add((String)updRecData.get(0));	//groupId
				paramTypes.add(0);
				params.add((String)updRecData.get(1));	//userId
				paramTypes.add(0);
				params.add((String)updRecData.get(7));	//countryCode
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);	
			}

			updateResult = repository.executeBatch(quries, paramsList, paramTypesList,((String)updRecData.get(0)).toUpperCase());
			
			if(updateResult != 1)
				Logger.log("\n updateSingxCustomerId params : " + params + "\n updateResult : " + updateResult, "SingXIntegrations.java", "SingXIntegrations", null, Logger.INFO, (String)updRecData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateSingxCustomerId", "SingXIntegrations.java", "SingXIntegrations", t, Logger.CRITICAL, (String)updRecData.get(0));
			updateResult = -1;
		}
		finally
		{
			updQry		= null;
			params		= null;
			paramTypes	= null;
		}
		
		return updateResult;
	}
}
