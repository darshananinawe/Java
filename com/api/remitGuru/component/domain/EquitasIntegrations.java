package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class EquitasIntegrations implements Serializable{
	
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public EquitasIntegrations() {

		repository = new SQLRepository();
	}

	
	public int updateEquitasApiDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
				updQry.append(" UPDATE equitasApiDetails  SET		");
				updQry.append("			apiResponse		= ? ,		");//1							
				updQry.append("			apiStatus		= ? ,		");//2
				updQry.append("			accessToken		= ? ,		");//3
				updQry.append("			expires_in		= ? ,		");//4
				updQry.append("			updatedBy		= ? ,		");//5
				updQry.append("			updatedDate		= " + currentdatetime + ",");
				updQry.append("			updatedUlId		= ?, 		");//6
				updQry.append("			customerId		= ? 		");//7
				
				if("SINGLETXNFETCH".equalsIgnoreCase((String)insData.get(2) == null ? "" : (String)insData.get(2)) || "SINGLEPAYOUT".equalsIgnoreCase((String)insData.get(2) == null ? "" : (String)insData.get(2)))
					updQry.append("		,txnRefNo		= ? 		");
				
				updQry.append(" WHERE	txnId			= ? 		");//8

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)insData.get(6));
				paramTypes.add(0);
				params.add((String)insData.get(7));
				paramTypes.add(0);
				params.add((String)insData.get(8));
				paramTypes.add(0);
				params.add((String)insData.get(9));
				paramTypes.add(0);
				params.add((String)insData.get(1));
				paramTypes.add(0);
				params.add((String)insData.get(4));
				paramTypes.add(0);
				params.add((String)insData.get(10)); //customerId
				paramTypes.add(0);
				
				if("SINGLETXNFETCH".equalsIgnoreCase((String)insData.get(2) == null ? "" : (String)insData.get(2)) || "SINGLEPAYOUT".equalsIgnoreCase((String)insData.get(2) == null ? "" : (String)insData.get(2)))
				{
					params.add((String)insData.get(11)); //txnRefNo
					paramTypes.add(0);
				}
				
				params.add((String)insData.get(5)); //txnId
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateEquitasApiDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateEquitasApiDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	public ArrayList checkEquitasCustFetchData(ArrayList custReqData)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    							");
			query.append("		itrCompliant					"); //0
			query.append(" FROM									"); //
			query.append("		customerFetchData				");
			query.append(" WHERE								");
			query.append("		groupId = ?						");
			query.append("	AND	customerId = ?					");
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)custReqData.get(0));
			paramTypes.add(0);
			params.add((String)custReqData.get(2));
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)custReqData.get(0));
				Logger.log("checkEquitasCustFetchData :: " + query  +"\n params :: " + params + "\n result : " + result.size(), "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select checkEquitasCustFetchData inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select checkEquitasCustFetchData outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public int updateEquitasCustDetails(ArrayList<String> custReqData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		StringBuffer insQry				= new StringBuffer();
		int updateResult 				= -1;
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)custReqData.get(0));
		ArrayList custResult = new ArrayList<>();
		
		Logger.log("custReqData for updateEquitasCustDetails:: " + custReqData, "API_Transactions.java", "EquitasIntegrations", null, Logger.INFO);

		try {
			custResult = checkEquitasCustFetchData(custReqData);
		}catch (Exception e) {
		    Logger.log("Error fetching customer data","EquitasIntegrations.java","EquitasIntegrations", e,Logger.CRITICAL,custReqData.get(0));
		}
		
	
		if(custResult.size() > 0)
		{
			try
			{
				updQry.append(" UPDATE customerFetchData  SET			");
				if (!"".equals((String) custReqData.get(1) == null ? "" : (String) custReqData.get(1))) {
					updQry.append("			itrCompliant	= ?, 					");// 1
				}

				updQry.append("			updatedBy		= ?,						");// 2
				//updQry.append("			updatedDate		= ?				");// 3
				updQry.append("			updatedDate		= " + currentdatetime + " ");

				if (!"".equals((String) custReqData.get(3) == null ? "" : (String) custReqData.get(3))) {
					updQry.append("			,IsVintageCustomer = ?				");// 4
				}

				updQry.append(" WHERE	customerId		= ? 			");
				
				//parms set
				if (!"".equals((String) custReqData.get(1) == null ? "" : (String) custReqData.get(1))) {
					params.add((String) custReqData.get(1));
					paramTypes.add(0);
				}

				params.add("SYSTEM");
				paramTypes.add(0);
				
				//params.add(currentdatetime);
				//paramTypes.add(0);

				if (!"".equals((String) custReqData.get(3) == null ? "" : (String) custReqData.get(3))) {
					params.add((String) custReqData.get(3));
					paramTypes.add(0);
				}
				params.add((String) custReqData.get(2));
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)custReqData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateEquitasCustDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)custReqData.get(0));
					updateResult = -1;
				}
			}catch(Throwable t)
			{
				Logger.log("Error in updateEquitasCustDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)custReqData.get(0));
				updateResult = -1;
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
				
				insQry.append(" INSERT INTO customerFetchData ( ");
				insQry.append(" groupId, 						");//0
				insQry.append(" itrCompliant, 					");//1
				insQry.append(" customerId, 					");//2
				insQry.append(" createdBy, 						");//3
				insQry.append(" createdDate, 					");//4
				insQry.append(" IsVintageCustomer				");//5
				insQry.append(" ) VALUES ( 						");
				insQry.append(" ?,  							");
				insQry.append(" ?, 								");
				insQry.append(" ?,  							");
				insQry.append(" ?,								");
				insQry.append("		 " + currentdatetime +" ,			");//createdDate 
				insQry.append(" ? 								");					
				insQry.append(" ) 								");



				params.add((String) custReqData.get(0)); // groupId
				paramTypes.add(0);

				params.add((String) custReqData.get(1)); // itrCompliant
				paramTypes.add(0);

				params.add((String) custReqData.get(2)); // customerId
				paramTypes.add(0);

				params.add("SYSTEM");                    // createdBy
				paramTypes.add(0);

				//params.add(currentdatetime);             // createdDate
				//paramTypes.add(0);

				params.add((String) custReqData.get(3)); // IsVintageCustomer
				paramTypes.add(0);

								
				try 
				{
					
					
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)custReqData.get(0));

				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in insertEquitasCustDetails inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,(String)custReqData.get(0));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error inn insertEquitasCustDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)custReqData.get(0));
				insertResult = -1;
			}
			finally
			{	
				insQry	   = null;
				params     = null;
				paramTypes = null;
			}
		}
								
		return updateResult;
	}
	
	public int updateEquitasStatusApiDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{
				updQry.append(" UPDATE equitasStatusApiDetails  SET		");
				updQry.append("			apiResponse		= ? ,		");//1							
				updQry.append("			apiStatus		= ? ,		");//2
				updQry.append("			accessToken		= ? ,		");//3
				updQry.append("			expires_in		= ? ,		");//4
				updQry.append("			updatedBy		= ? ,		");//5
				updQry.append("			updatedDate		= " + currentdatetime + ",");
				updQry.append("			updatedUlId		= ?, 		");//6
				updQry.append("			customerId		= ? 		");//7
				
				if("SINGLETXNFETCH".equalsIgnoreCase((String)insData.get(2) == null ? "" : (String)insData.get(2)) || "SINGLEPAYOUT".equalsIgnoreCase((String)insData.get(2) == null ? "" : (String)insData.get(2)))
					updQry.append("		,txnRefNo		= ? 		");
				
				updQry.append(" WHERE	txnId			= ? 		");//8

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)insData.get(6));
				paramTypes.add(0);
				params.add((String)insData.get(7));
				paramTypes.add(0);
				params.add((String)insData.get(8));
				paramTypes.add(0);
				params.add((String)insData.get(9));
				paramTypes.add(0);
				params.add((String)insData.get(1));
				paramTypes.add(0);
				params.add((String)insData.get(4));
				paramTypes.add(0);
				params.add((String)insData.get(10)); //customerId
				paramTypes.add(0);
				
				if("SINGLETXNFETCH".equalsIgnoreCase((String)insData.get(2) == null ? "" : (String)insData.get(2)) || "SINGLEPAYOUT".equalsIgnoreCase((String)insData.get(2) == null ? "" : (String)insData.get(2)))
				{
					params.add((String)insData.get(11)); //txnRefNo
					paramTypes.add(0);
				}
				
				params.add((String)insData.get(5)); //txnId
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateEquitasStatusApiDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateEquitasStatusApiDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	
	public int updateTxnCloseStatus(ArrayList<String> updData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int updateResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)updData.get(0));
		
		try
		{		
			updQry.append(" UPDATE TransactionStatusDetails				");
			updQry.append(" SET											");
			updQry.append("		statusCode = ?							"); //0
			updQry.append("	WHERE										"); //0
			updQry.append("		RGTN = ?								"); //0
			

			params.add("301"); //StatusCode
			paramTypes.add(0);
			params.add((String)updData.get(1)); //RGTN
			paramTypes.add(0);
			
			try 
			{
 				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)updData.get(0));

				Logger.log(" updateTxnCloseStatus updQry :: "+updQry + "params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log(" updateTxnCloseStatus updateResult : "+updateResult  , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in updateTxnCloseStatus inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,(String)updData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error inn updateTxnCloseStatus", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
			updateResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		
		return updateResult;
	}
	public int updateTxnCompleteStatus(ArrayList<String> updData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int updateResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)updData.get(0));
		
		try
		{		
			updQry.append(" UPDATE TransactionStatusDetails				");
			updQry.append(" SET											");
			updQry.append("		statusCode = ?							"); //0
			updQry.append("	WHERE										"); //0
			updQry.append("		RGTN = ?								"); //0
			

			params.add("203"); //StatusCode
			paramTypes.add(0);
			
			params.add((String)updData.get(1)); //RGTN
			paramTypes.add(0);
			
			try 
			{
 				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)updData.get(0));

				Logger.log(" updateTxnCompleteStatus updQry :: "+updQry + "params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log(" updateTxnCompleteStatus updateResult : "+updateResult  , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in updateTxnCompleteStatus inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,(String)updData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error inn updateTxnCompleteStatus", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
			updateResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		
		return updateResult;
	}

	public int insertEquitasApiDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO equitasApiDetails (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			createdBy,						");//4
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//5	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//createdBy	 4
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 5
			
			String userId1 = insData.get(1) == null ? "" : (String)insData.get(1);
			
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add(userId1); //(String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)insData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(4)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "TXNID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)insData.get(0), new String [] { "txnid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertEquitasApiDetails inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error inn insertEquitasApiDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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

	public int insertEquitasStatusApiDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO equitasStatusApiDetails (			");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			requestType,					");//2
			insQry.append("			apiRequest,						");//3
			insQry.append("			createdBy,						");//4
			insQry.append("			createdDate,					");
			insQry.append("			createdUlId  )	VALUES	(		");//5	
			insQry.append("		      ?,							");//groupId 0
			insQry.append("		      ?,			    			");//userId	 1
			insQry.append("		      ?,			    			");//requestType 2
			insQry.append("		      ?,			    			");//apiRequest	 3
			insQry.append("		      ?,							");//createdBy	 4
			insQry.append("		 " + currentdatetime +" ,			");//createdDate 
			insQry.append("		      ?)							");//createdUlId 5
			
			String userId1 = insData.get(1) == null ? "" : (String)insData.get(1);
			
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add(userId1); //(String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //requestType
			paramTypes.add(0);
			params.add((String)insData.get(3)); //apiRequest
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(4)); //createdUlId
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)insData.get(0), new String [] { "TXNID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertEquitasStatusApiDetails inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error inn insertEquitasStatusApiDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	public int deleteAccessTokenData(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		
		try
		{
			updQry.append(" DELETE FROM equitasApiDetails	"); 
			updQry.append(" WHERE					");
			updQry.append("		groupId	= ?			");
			updQry.append("	AND	requestType	= ?		");
				
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //requestType
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in deleteAccessTokenData", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
				updateResult = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in deleteAccessTokenData", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	// Update Result Month
	
	public int updateAvgMonthlyBalanceData(ArrayList customerData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResultByMonth 				= -1;
		
		try
		{
			updQry.append(" UPDATE	SenderAccount  SET		");
			updQry.append("			field1			= ? 	");//0							
			updQry.append(" WHERE	groupId			= ? 	");//1
			updQry.append(" AND		accountNo		= ? 	 ");//2

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)customerData.get(0));
			paramTypes.add(0);
			params.add((String)customerData.get(1));
			paramTypes.add(0);
			params.add((String)customerData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResultByMonth = repository.executeQuery(updQry, params, paramTypes,(String)customerData.get(1));
				
				Logger.log("updateResultByMonth "+updQry+"\n Params"+params,"EquitasIntegrations.java","EquitasIntegrations",null,Logger.INFO );
				Logger.log("updateResultByMonth updateResultByMonth  ::: "+updateResultByMonth,"EquitasIntegrations.java","EquitasIntegrations",null,Logger.INFO );
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateResultByMonth", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)customerData.get(0));
				updateResultByMonth = -1;
			}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateResultByMonth :", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)customerData.get(0));
			updateResultByMonth = -1;
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}

		return updateResultByMonth;
	}
	
	public ArrayList getTransactionDtl(String groupId, String loginId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		a.rgtn,	 					");//0
		query.append("		b.statusCode, 				");
		query.append("		c.description, 				");
		query.append("		c.userDescription,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");		//4
		query.append("		a.sendCountryCode,			");//5
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.sendAmount,				");//7
		query.append("		a.sendModeCode,				");
		query.append("		d.programName,				");
		query.append("		a.recvNickName,				");//10
		query.append("		a.recvFirstName,			");
		query.append("		a.recvMiddleName,			");
		query.append("		a.recvLastName,				");
		query.append("		a.recvAddress,				");
		query.append("		a.recvMobileNo,				");//15
		query.append("		a.receiveModeCode,			");
		query.append("		e.receiveModeDesc,			");
		query.append("		a.recvAccNumber,			");
		query.append("		a.recvAccType,				");
		query.append("		a.recvBankName,				");//20
		query.append("		a.recvBankBranch,			");
		query.append("		b.subStatusCode,			");
		query.append("		a.recvAmount,				");//23
		query.append("		a.recvCountryCode,			");
		query.append("		a.recvCurrencyCode,			");//25
		query.append("		a.programCode,				");//26
		query.append("		a.groupTransactionId,		");//27
		query.append("		a.recvEmailId,				");//28
		query.append("		a.recvBankState,			");//29
		query.append("		a.recvNearestLogisticCity,	");//30	
		query.append("		b.payAmount,				");//31
		query.append("		b.serviceTaxAmt,			");//32
		query.append("		b.eduCessTaxAmt,			");//33
		query.append("		b.highEduCessTaxAmt,		");//34
		query.append("		a.txnRefNo,					");//35
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " || '@' || " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm			
		}
		else
		{
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",	");//36		// dd MMM yyyy@HH:mm
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.updatedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.updatedDate, 114)",groupId) + ",	");//37		// dd MMM yyyy@HH:mm
		}
		
		query.append("		a.groupTxnFee + a.custTxnFee fee,		");//38
		query.append("		a.groupTxnFee, 				");//39
		query.append("		a.custTxnFee,				");//40
		query.append("		a.conversionRate, 			");//41
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.payDate,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");	//42
		query.append("		a.fircPurpose,				");//43
		
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode = 'CIP' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode = 'IBTR' THEN f.bankName	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankName		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.bankName		");
		query.append("			ELSE ''											");
		query.append("		END bankName,										");//44
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.accountNo		");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.accountNo		");
		query.append("			ELSE ''											");
		query.append("		END accountNo,										");//45
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bankBranch		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bankBranch	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN f.bankBranch	");
		query.append("			ELSE ''											");
		query.append("		END bankBranch,										");//46
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.traceNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.traceNo		");
		query.append("			ELSE ''											");
		query.append("		END traceNo,										");//47
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.swiftCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.swiftCode		");
		query.append("			ELSE ''											");
		query.append("		END swiftCode,										");//48
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN f.bsbCode		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN f.bsbCode		");
		query.append("			ELSE ''											");
		query.append("		END bsbCode,										");//49
		query.append("		i.achAccId,					");//50
		query.append("		a.personalMsg,				");//51
		query.append("		a.expDeliveryDate,			");//52
		query.append("		a.sendUserId,				");//53
		query.append("		b.mandateType,				");//54
		query.append("		a.purposeDesc,				");//55
		query.append("		a.interimSendAmount,		");//56
		query.append("		a.interimConversionRate,	");//57
		query.append("		j.loyaltyPts	,			");//58
		query.append("		a.sendRoleId,				");//59
		query.append("		a.agencyId,					");//60
		query.append("		a.branchId,					");//61
		query.append("		a.agentId,					");//62
		query.append("		a.interimCountryCode,		");//63
		query.append("		a.interimCurrencyCode,		");//64
		query.append("		a.conversionRate,			");//65
		query.append("		a.payModeType1	,			");//66
		query.append("		a.txnAmtPayable	,			");//67
		query.append("		a.recvState	,				");//68
		query.append("		a.recvCity	,				");//69
		query.append("		a.recvPinCode,				");//70
		query.append("		a.CONVERSIONRATEAPPLIED,	");//71
		query.append("		a.feeType,					");//72
		query.append("		a.recvMicr,					");//73
		query.append("		f.sendAccId,				");//74
		query.append("		a.fircSubPurpose,			");//75
		query.append("		a.subPurposeDesc,			");//76
		query.append("		a.fixedAmountFlag	,		");//77
		query.append("		g.displayName	,			");//78
		query.append("		a.NETRATEAPPLIED,			");//79
		query.append("		a.totalFee	,				");//80
		query.append("		g.sourceOfFund,				");//81
		query.append("		a.receiveModeCode,			");//82
		query.append("		a.pepStatus,				");//83
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz,  "+SQLRepository.getDateFormat(groupId)+")",groupId) + ",	");		//84
		query.append("		a.expDeliveryDate_tz,		");//85
		query.append("		a.enteredAmount,			");//86
		query.append("		a.convSendAmount,			");//87
		query.append("		m.txnType	,				");//88
		query.append("		gp.purposeId	,			");//89
		query.append("		gp.purpose	,				");//90
		query.append("		sp.subPurposeId	,			");//91
		query.append("		sp.subPurpose,				");//92
		query.append("		gp.purposeCode	,			");//93
		query.append("		o.sortCode	,				");//94
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("	TO_CHAR((a.bookingDate_tz + interval '2' HOUR ),'YYYY-MM-DD HH24:MI:SS'), 	");//95		
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    query.append(" TO_CHAR(a.bookingDate_tz + INTERVAL '2 hour','YYYY-MM-DD HH24:MI:SS'), "); //95
		}
		else
		{
			query.append("		DATEADD(HOUR, 2, a.bookingDate_tz), ");//95
		}
		query.append("		a.dealRateI,					");//96
		query.append("		a.feeTax,					");//97
		query.append("		a.feeTaxPercentage	,		");//98
		query.append("		a.wisetransactiondid,		");//99
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append("	TO_CHAR(a.bookingDate_tz,'YYYY-MM-DD HH24:MI:SS'), 		");//100		
		}
		else
		{
			query.append("	FORMAT(a.bookingDate_tz,'yyyy-MM-dd hh:mm:ss tt'), 		");//100
		}
		query.append("		a.bookingDate,				");//101
		query.append("		a.bookingDate_tz,			");//102
		query.append("		a.sendAmtBenefit,			");//103
		query.append("		a.recvAmtBenefit,			");//104
		query.append("		a.feeBenefit,				");//105
		query.append("		a.payModeType1,				");//106
		query.append("		a.payModeTypeCharges1,		");//107
		query.append("		a.payModeType2,				");//108
		query.append("		a.payModeTypeCharges2,		");//109
		query.append("		a.payModeType3,				");//110
		query.append("		a.payModeTypeCharges3,		");//111
		query.append("		a.payModeType4,				");//112
		query.append("		a.payModeTypeCharges4,		");//113
		query.append("		a.payModeType5,				");//114
		query.append("		a.payModeTypeCharges5,		");//115
		query.append("		a.payModeTypeAmount1,		");//116
		query.append("		a.payModeTypeFee1,			");//117
		query.append("		a.payModeTypeAmount2,		");//118
		query.append("		a.payModeTypeFee2,			");//119
		query.append("		a.payModeTypeAmount3,		");//120
		query.append("		a.payModeTypeFee3,			");//121
		query.append("		a.payModeTypeAmount4,		");//122
		query.append("		a.payModeTypeFee4,			");//123
		query.append("		a.payModeTypeAmount5,		");//124
		query.append("		a.payModeTypeFee5,			");//125
		query.append("		a.quoteId,					");//126
		query.append("		a.rateExpirationTime,		");//127
		query.append("		a.luluTransactionId,		");//128
		query.append("		a.bankRefNo,				");//129
		query.append("		b.amtArrivedDate,			");//130
		query.append("		b.dealUtilzeDate,			");//131
		query.append("		b.riskClearDate	,			");//132
		query.append("		a.PROCESSINGPARTNER,		");//133
		query.append("		a.QUOTEDETAILS,				");//134
		query.append("		a.RECVADDRESS2,				");//135
		query.append("		i.routingNumber,			");//136
		query.append("		a.iscomplianceApp,			");//137
		query.append("		a.complianceRuleApplied ,	");//138
		query.append("		a.viaFolioId ,				");//139
		query.append("		a.refCode 	,				");//140
		query.append("		a.backendChargesCalculated ,");//141
		query.append("		a.recvMicr, 				"); //142
		query.append("		g.displayname ,				"); //143
		query.append("		a.recvBranchId ,			"); //144
		query.append("		'' ,						"); //145
		query.append("		'' ,						"); //146
		query.append("		'' ,						"); //147
		query.append("		'',							"); //148
		query.append("		'', 						"); //149
		query.append("		u.loginId,					"); //150
		query.append("		snd.singxSenderId,			"); //151
		query.append("		rc.singXReceiverId,			"); //152
		query.append("		a.partnerRefData,			"); //153
		query.append("		'', 						"); //154 AGENCYNAME
		query.append("		'', 						"); //155 BRANCHNAME
		query.append("		'', 						"); //156 TellerName
		query.append("		'', 						"); //157 LIMITCURRENCYCODE
		query.append("		'', 						"); //158 LIMITSENDAMOUNT
		query.append("		'', 						"); //159 LIMITCONVERSIONRATE
		query.append("		u.firstName,				"); //160 middleName
		query.append("		u.middleName,				"); //161 LIMITCONVERSIONRATE
		query.append("		u.lastName,					"); //162 lastName
		query.append("		a.partnerTransactionId,		"); //163
		query.append("		a.tcsAmount,				"); //164
		query.append("		a.isTCSApplied,				"); //165
		query.append("		a.TCSTaxableAmt,			"); //166
		query.append("		a.gstAmount,				"); //167
		query.append("		a.swiftChargeType,			"); //168
		query.append("		a.paymentDetails,			"); //169
		query.append("		snd.address1,				"); //170
		query.append("		snd.address2,				"); //171
		query.append("		snd.uniqueIdentifierValue,	"); //172
		query.append("		snd.address3,				"); //173
		query.append("		snd.address4,				"); //174
		query.append("		snd.city,					"); //175
		query.append("		cct.country	,				"); //176
		query.append("		u.emailId,					"); //177
		query.append("		snd.customerType,			"); //178
		query.append("		rc.FIELD2,					"); //179
		query.append("		recvcct.country,			"); //180
		query.append("		rc.relationship	,			"); //181
		query.append("		a.luluTransactionId	,		"); //182
		query.append("		snd.luluCustomerNumber,		"); //183
		query.append("		snd.nationality,			"); //184
		query.append("		a.viaTransactionId,			"); //185
		query.append("		a.viaTransactionUuid		"); //186
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{			
			query.append("		,(SELECT a.rbiPurposeCode FROM GroupUserPurposeMap a, GroupPurpose b WHERE a.groupId='AU' and a.purposeId=b.purposeId and a.isActive='Y' and b.isActive='Y' and b.purposeCode=gp.purposeCode  FETCH FIRST 1 rows only) as rbiPurposeCode  	");//187
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{			
			query.append("		,(SELECT a.rbiPurposeCode FROM GroupUserPurposeMap a, GroupPurpose b WHERE a.groupId='AU' and a.purposeId=b.purposeId and a.isActive='Y' and b.isActive='Y' and b.purposeCode=gp.purposeCode  LIMIT 1) as rbiPurposeCode  	");
		}
		else
		{
			query.append("	,(SELECT TOP 1 a.rbiPurposeCode FROM GroupUserPurposeMap a, GroupPurpose b WHERE a.groupId='AU' and a.purposeId=b.purposeId and a.isActive='Y' and b.isActive='Y' and b.purposeCode=gp.purposeCode) as rbiPurposeCode	");//187
		}
		
		query.append("		,ac.amount,					"); //188
		query.append("		gp.displayname,				");//189
		query.append("		cct2.country,				");//190
		
		if("XR".equalsIgnoreCase(groupId))
			query.append("		gp.purpose1				");//191
		else
			query.append("		''						");//191
		
		query.append("		,o.ifsc						");//192
		query.append("		,snd.mobile					");//193
		query.append("		,a.extTxnId					");//194
		 
		query.append(" FROM								");
		query.append("		Transactions a				");
		query.append("			LEFT JOIN TxnCipDtls f LEFT JOIN (select sendAccId,sortcode,ifsc from senderaccount) o ON f.sendAccId = o.sendAccId ON a.rgtn = f.rgtn			");
		//query.append("			LEFT JOIN TxnIbtrDtls g ON a.rgtn = g.rgtn			");
		//query.append("			LEFT JOIN TxnWireDtls h ON a.rgtn = h.rgtn			");
		query.append("			LEFT JOIN TxnAchDtls i ON a.rgtn = i.rgtn			");
		query.append("			LEFT JOIN TxnLoyaltyDtls j ON a.rgtn = j.rgtn		");
		query.append("			LEFT JOIN TxnKycDtls k LEFT JOIN (SELECT sofid,displayName,sourceOfFund,groupId FROM GroupSourceOfFund) g ON g.sourceOfFund = k.sourceOFFunds and g.groupId =k.groupId ON a.rgtn = k.rgtn 		");
		query.append("			LEFT JOIN TransactionTechnicalDetails m ON a.rgtn = m.rgtn		");
		
		if("HDFC".equals(groupId))
			query.append("			LEFT JOIN GroupPurpose gp ON a.purposeDesc = gp.purposeCode ");
		else if("AU".equals(groupId))
			query.append("			LEFT JOIN GroupPurpose gp ON a.fircPurpose = gp.purposeId	");
		else
			query.append("			LEFT JOIN GroupPurpose gp ON a.fircPurpose = gp.purposeId and a.purposeDesc = gp.purpose ");

		query.append("			LEFT JOIN GroupSubPurpose sp ON a.fircSubPurpose = sp.subPurposeId and a.subPurposeDesc = sp.subPurpose		");
		query.append("			LEFT JOIN usermaster u on a.sendUserId=u.userId and a.sendGroupId=u.groupId			");
		query.append("			LEFT JOIN Receiver rc ON a.recvNickName=rc.nickName AND a.recvUserId=rc.userId AND a.sendGroupId=rc.groupId	");
		query.append("			LEFT JOIN Sender snd on a.sendUserId=snd.userId and a.sendGroupId=snd.groupId			");
		query.append("			LEFT JOIN Country cct ON a.sendCountryCode=cct.countryCode							");
		query.append("			LEFT JOIN Country recvcct ON a.recvCountryCode=recvcct.countryCode							");
		query.append("			LEFT JOIN TxnAmtCollectionStatusDetails ac ON ac.rgtn = a.rgtn	");
		query.append("			LEFT JOIN country cct2 on a.recvCountryCode = cct2.countryCode,	");

		query.append("		TransactionStatusDetails b,	");
		query.append("		Status c,					");
		query.append("		GrpCntCurSendModeProgram d,	");
		query.append("		ReceiveMode e				");
		 
		query.append(" WHERE							");
		query.append("		a.rgtn	= b.rgtn			");
		query.append(" AND	b.statusCode = c.statusCode	");
		query.append(" AND	a.sendModeCode = d.sendModeCode		");
		query.append(" AND	a.sendCountryCode = d.countryCode	");
		query.append(" AND	a.sendCurrencyCode = d.currencyCode	");	
		query.append(" AND	a.programCode = d.programCode		");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.receiveModeCode = e.receiveModeCode	");	  
		query.append(" AND	b.recordStatus = 'A'		");
		query.append(" AND	a.sendGroupId = ?			");
		query.append(" AND  a.rgtn = ?					");		

		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		
		/*if(!(loginId.equals("")))
		{
			query.append(" AND	a.sendLoginId = ?			");
			
			params.add(loginId);
			paramTypes.add(0);
		}*/
		

		try
		{
			//Logger.log("getTransactionDtl"+query + " \n  params : " + params, "TransactionQuery.java", "TransactionQuery", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionDtl", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	//@@
	
	public ArrayList getDealTransactionDetails(ArrayList dealTransactionValues)
	{ 
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    				");
			query.append("		sendCurrencyCode,	"); //0
			query.append("		recvCurrencyCode,	"); //1
			query.append("		sendAmount,			"); //2
			query.append("		recvAmount,			"); //3
			query.append("		conversionRate,		"); //4
			query.append("		totalspread,		"); //5
			query.append("		sendCountryCode,	"); //6
			query.append("		conversionrateapplied		"); //7

			query.append(" FROM					");
			query.append("		transactions	");
			query.append(" WHERE				");
			query.append("		sendGroupId = ?	");
			query.append("		AND sendUserId = ?	");
			query.append("		AND rgtn = ?	");
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)dealTransactionValues.get(0));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(1));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(2));
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)dealTransactionValues.get(0));
				
				Logger.log("getDealTransactionDetails query :"+query +"params :"+params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log("getDealTransactionDetails result  ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getDealTransactionDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in getDealTransactionDetails Two", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getMarketingHoursTime(ArrayList dealTransactionValues)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    				");
			query.append("		startTime,			"); //0
			query.append("		endTime				"); //1
			query.append(" FROM						");
			query.append("		CurrencyRateCode c		");
			query.append(" WHERE						");
			query.append("		groupId = ?				");
			query.append("		AND sendCurrencyCode = ?	");
			query.append("		AND recvCurrencyCode = ?	");
			query.append("		AND isActive='Y'				");
			query.append("		AND recordStatus ='A'			");
			if("txnBook".equals((String)dealTransactionValues.get(5)))
			{
				query.append("		AND exists (select rgtn from Transactions t where c.sendCurrencyCode=t.sendCurrencyCode and t.recvCurrencyCode=c.recvCurrencyCode and t.sendGroupId= ? and t.sendUserId= ? and t.rgtn= ? )	");
			
			}
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)dealTransactionValues.get(0))))
			{
				query.append("		AND TO_CHAR(localtimestamp, 'HH24:MI:SS') between starttime and endtime	");
			}
			else 
			{
				query.append("		AND CAST(GETDATE() AS TIME) >= startTime	");
				query.append("		AND CAST(GETDATE() AS TIME) <= endTime		");
			}
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)dealTransactionValues.get(0));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(3));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(4));
			paramTypes.add(0);
			if("txnBook".equals((String)dealTransactionValues.get(5)))
			{
				params.add((String)dealTransactionValues.get(0));
				paramTypes.add(0);
				params.add((String)dealTransactionValues.get(1));
				paramTypes.add(0);
				params.add((String)dealTransactionValues.get(2));
				paramTypes.add(0);
			}
			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)dealTransactionValues.get(0));
				
				Logger.log("getMarketingHoursTime query :"+query +"params :"+params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log("getMarketingHoursTime result  ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getMarketingHoursTime inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getMarketingHoursTime outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	//Insert Deal ID
	public int insertDealId(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList quries	            = new ArrayList();
		
		insQry		= new StringBuffer();		

		try
		{		
			insQry.append(" INSERT INTO TransactionDealBooking (	");
			insQry.append("			groupId,						");//0
			insQry.append("			userId,							");//1
			insQry.append("			rgtn,							");//2
			insQry.append("			txnRefNo,						");//3
			insQry.append("			dealId,							");//4
			insQry.append("			dealStatus,						");//5
			insQry.append("			dealBook,						");//6
			insQry.append("			dealRemarks,					");//7
			insQry.append("			createdDate,					");
			insQry.append("			createdBy,						"); //8
			insQry.append("			dealCreationTime,			  	");// 9	
			insQry.append("			dealBookRate	  )	VALUES	(	");// 10	
			insQry.append("		      ?,							"); //groupId 0
			insQry.append("		      ?,			    			"); //userId  1
			insQry.append("		      ?,			    			"); //rgtn 	  2
			insQry.append("		      ?,			    			"); //txnRefNo 3
			insQry.append("		      ?,							"); //dealId  4
			insQry.append("		      ?,							"); //dealStatus 5
			insQry.append("		      ?,							"); //dealType 6
			insQry.append("		      ?,							"); //dealRemarks 7
			insQry.append("		 "+currentdatetime+" ,				"); //createdDate 
			insQry.append("		      ?,							"); //createdBy 8
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)insData.get(0))))
				insQry.append("		     to_timestamp(?, 'YYYY-MM-DD\"T\"HH24:MI:SS.FF3'),    						"); //dealCreationTime 9
			else
				insQry.append("		      ?,    						"); //dealCreationTime 9
			insQry.append("		      ?    )						"); //dealBookRate 10
			
			quries.add(insQry.toString());


			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //rgtn
			paramTypes.add(0);
			params.add((String)insData.get(3)); //txnRefNo
			paramTypes.add(0);
			params.add((String)insData.get(4)); //dealId
			paramTypes.add(0);
			params.add((String)insData.get(5)); //dealStatus
			paramTypes.add(0);
			params.add((String)insData.get(6)); //dealType
			paramTypes.add(0);
			params.add((String)insData.get(7)); //dealRemarks
			paramTypes.add(0);
			params.add((String)insData.get(8)); //createdBy
			paramTypes.add(0);
			params.add((String)insData.get(9)); //dealCreationTime
			paramTypes.add(0);
			params.add((String)insData.get(10)); //dealBookRate
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);	
			
			if ("DEALFAIL".equals((String) insData.get(11))) {
				insQry = new StringBuffer();

				insQry.append(" UPDATE TransactionStatusDetails				");
				insQry.append(" SET											");
				insQry.append("		statusCode = '123'						");
				insQry.append("	WHERE										");
				insQry.append("		RGTN = ?								");

				quries.add(insQry.toString());

				params = new ArrayList<Object>();
				paramTypes = new ArrayList<Integer>();

				params.add((String) insData.get(2));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);

			}

			try 
			{
 
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)insData.get(0));
				
				Logger.log(" insertDealId insQry : "+quries , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log(" insertDealId params: "+paramsList , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertDealId inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error inn insertDealId", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	//Deal Status Record
	
	public ArrayList getDealStatusRecord(ArrayList dealTransactionValues)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    				");
			query.append("		dealId,				"); //0
			query.append("		dealStatus,			"); //1
			query.append("		dealBook,			"); //2
			query.append("		dealUtilised,		"); //3
			query.append("		dealCancel			"); //4
			query.append(" FROM						");
			query.append("		TransactionDealBooking			");
			query.append(" WHERE								");
			query.append("		groupId = ?				");
			query.append("		AND userId = ?			");
			query.append("		AND rgtn = ?			");
			
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)dealTransactionValues.get(0));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(1));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(2));
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)dealTransactionValues.get(0));
				
				Logger.log("getDealStatusRecord query :"+query +"params :"+params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log("getDealStatusRecord result  ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getDealStatusRecord inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getDealStatusRecord outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	//update Deal Status Record
	
	public int updateDealStatusRecord(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(3));
		
		try
		{
			updQry.append(" UPDATE TransactionDealBooking  SET		");
			updQry.append("			dealId			= ? ,				");//0							
			updQry.append("			dealStatus		= ? ,			");//1
			updQry.append("			updatedBy		= ? ,			");//2
			updQry.append("			updatedDate		= "+currentdatetime+" ,	"); //6
			updQry.append("			dealCreationTime 	= TO_TIMESTAMP(?, 'YYYY-MM-DD\"T\"HH24:MI:SS.FF3') ");
			updQry.append(" WHERE	groupId			= ? 			");//3
			updQry.append(" AND	userId			= ? 				");//4
			updQry.append(" AND	rgtn			= ? 				");//5

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)insData.get(0)); 	// 0 dealId
			paramTypes.add(0);
			params.add((String)insData.get(1));		// 1 dealStatus
			paramTypes.add(0);
			params.add((String)insData.get(2));  	//2 updatedBy
			paramTypes.add(0);
			params.add((String)insData.get(6));		//6 dealCreationTime
			paramTypes.add(0);
			params.add((String)insData.get(3));		//3 groupId	
			paramTypes.add(0);
			params.add((String)insData.get(4)); 	//4 userId
			paramTypes.add(0);
			params.add((String)insData.get(5));		//5 rgtn
			paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)insData.get(3));
					
					Logger.log("updateDealStatusRecord updateResult::" + updateResult, "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.CRITICAL, (String)insData.get(3));
					Logger.log("updateDealStatusRecord updQry::" + updQry + "params :: " + params, "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.CRITICAL, (String)insData.get(3));
					
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateEquitasApiDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
					updateResult = -1;
				}				
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateEquitasApiDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	
	// Get Deal Creation time
	
	public ArrayList getDealCreationTimeStamp(ArrayList dealTransactionValues)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    							");
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)dealTransactionValues.get(0))))
			{
				query.append("		TO_CHAR(TO_TIMESTAMP(dealCreationTime, 'YY-MM-DD HH12:MI:SS.FF AM'), 'YYYY-MM-DD') AS deal_date,		"); //0
				query.append("		TO_CHAR(TO_TIMESTAMP(dealCreationTime, 'DD-MM-YY HH:MI:SS.FF AM'),'YYYY-MM-DD\"T\"HH24:MI:SS')			"); //1
			}
			else
			{
				query.append("		CONVERT(VARCHAR, CAST(dealCreationTime AS DATETIME), 23),						"); //0
				query.append("		FORMAT(CAST(dealCreationTime AS DATETIME), 'yyyy-MM-dd''T''HH:mm:ss')			"); //1
			}
			
			query.append(" FROM									"); // 
			query.append("		TransactionDealBooking			");
			query.append(" WHERE								");
			query.append("		groupId = ?						");
			query.append("	AND	dealId = ?						");
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)dealTransactionValues.get(0));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(1));
			paramTypes.add(0);
			

			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)dealTransactionValues.get(0));
				
				Logger.log("getDealCreationTimeStamp ::"+query  +"params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log("getDealCreationTimeStamp  ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getDealCreationTimeStamp  inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getDealCreationTimeStamp  outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	
	//insert Holda Marking Data 
	
	public int insertHoldMarkingData(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO equitasHoldMarking (			");
			insQry.append("			groupId,							"); //0
			insQry.append("			userId,								"); //1
			insQry.append("			rgtn,								"); //2
			insQry.append("			holdNumber,							"); //3
			insQry.append("			transactionID,						"); //4
			insQry.append("			createdDate,						"); //
			insQry.append("			createdBy  )	VALUES	(			");// 5	
			insQry.append("		      ?,								"); //groupId 0
			insQry.append("		      ?,			    				"); //userId  1
			insQry.append("		      ?,			    				"); //rgtn 	  2
			insQry.append("		      ?,			    				"); //holdNumber 3
			insQry.append("		      ?,								"); //transactionID  4
			insQry.append("		 "+currentdatetime+" ,					"); //createdDate 
			insQry.append("		      ?    )							"); //createdBy 5
			
			params.add((String)insData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)insData.get(1)); //userId
			paramTypes.add(0);
			params.add((String)insData.get(2)); //rgtn
			paramTypes.add(0);
			params.add((String)insData.get(3)); //holdNumber
			paramTypes.add(0);
			params.add((String)insData.get(4)); //transactionID
			paramTypes.add(0);
			params.add((String)insData.get(5)); //createdBy
			paramTypes.add(0);
			
			
			try 
			{
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
				
				Logger.log(" insertHoldMarkingData insQry : "+insQry + "params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertHoldMarkingData inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error inn insertHoldMarkingData", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	// Get HoldMarking Data
	
	public ArrayList getHoldMarkingData(ArrayList dealTransactionValues)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    							");
			query.append("		holdNumber,						"); //0
			query.append("		transactionId					"); //1
			query.append(" FROM									"); //
			query.append("		equitasHoldMarking				");
			query.append(" WHERE								");
			query.append("		groupId = ?						");
			query.append("	AND	rgtn = ?						");
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)dealTransactionValues.get(0));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(1));
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)dealTransactionValues.get(0));
				
				Logger.log("getHoldMarkingData ::"+query  +"params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log("getHoldMarkingData  ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select updateUserAddressC2R inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select updateUserAddressC2R outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList checkEquitasCustomerRegistration(ArrayList selData)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    							");
			query.append("		loginId						"); //0
			query.append(" FROM									"); //
			query.append("		usermaster				");
			query.append(" WHERE								");
			query.append("		groupId = ?						");
			query.append("	AND	loginId = ?				");
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)selData.get(0));
			paramTypes.add(0);
			params.add((String)selData.get(1));
			paramTypes.add(0);

			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)selData.get(0));
				
				Logger.log("checkEquitasCustomerRegistration ::"+query  +"params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log("getHoldMarkingData  ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select updateUserAddressC2R inner catch", "generateOTP.jsp", "generateOTP", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select updateUserAddressC2R outer catch", "generateOTP.jsp", "generateOTP",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
		//ALM data
	
	public int insertAmlDetails(ArrayList<String> insData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)insData.get(0));
		
		try
		{		
			insQry.append(" INSERT INTO equitasAmlDetails (				");
			insQry.append("			groupId,							"); //0
			insQry.append("			userId,								"); //1
			insQry.append("			rgtn,								"); //2
			insQry.append("			tranRefId,							"); //3
			insQry.append("			decision,							"); //4 
			insQry.append("			resDateTime,						"); //5
			insQry.append("			createdDate,						"); //
			insQry.append("			createdBy  )	VALUES	(			");	
			insQry.append("		      ?,								"); // groupId
			insQry.append("		      ?,			    				"); // userId
			insQry.append("		      ?,			    				"); // rgtn
			insQry.append("		      ?,			    				"); // tranRefId
			insQry.append("		      ?,								"); // decision
			insQry.append("	TO_TIMESTAMP(?, 'YYYY-MM-DD HH24:MI:SS.FF3') ,"); // resDateTime
			insQry.append("		 " + currentdatetime + ",			"); // createdDate
			insQry.append("		      ?    )							"); // createdBy


			params.add((String) insData.get(0));	// groupId
			paramTypes.add(0);

			params.add((String) insData.get(1));	// userId
			paramTypes.add(0);

			params.add((String) insData.get(2));	// rgtn
			paramTypes.add(0);

			params.add((String) insData.get(3));	// tranRefId
			paramTypes.add(0);

			params.add((String) insData.get(4));	// decision 
			paramTypes.add(0);

			params.add((String) insData.get(5));	// resDateTime 
			paramTypes.add(0);

			params.add((String) insData.get(6));	// createdBy
			paramTypes.add(0);
			
			
			try 
			{
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)insData.get(0));
				
				Logger.log(" insertAmlDetails insQry :: "+insQry + "params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log(" insertAmlDetails insertResult : "+insertResult  , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in insertAmlDetails inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,(String)insData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error inn insertAmlDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)insData.get(0));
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
	
	public int updateAlmStatusDetails(ArrayList<String> updData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int updateResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)updData.get(0));
		
		try
		{		
			updQry.append(" UPDATE TransactionStatusDetails				");
			updQry.append(" SET											");
			updQry.append("		statusCode = ?							"); //0
			updQry.append("	WHERE										"); //0
			updQry.append("		RGTN = ?								"); //0
			
			
			if("HOLD".equalsIgnoreCase((String)updData.get(2)))
			{
				params.add("151"); //StatusCode
				paramTypes.add(0);
			}
			else if("REJECT".equalsIgnoreCase((String)updData.get(2)))
			{
				params.add("301"); //StatusCode
				paramTypes.add(0);
			}
			else if("Allow".equalsIgnoreCase((String)updData.get(2)))
			{
				params.add("101"); //StatusCode
				paramTypes.add(0);
			}
			params.add((String)updData.get(1)); //RGTN
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)updData.get(0));
				
				Logger.log(" updateAlmStatusDetails updQry :: "+updQry + "params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log(" updateAlmStatusDetails updateResult : "+updateResult  , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in updateAlmStatusDetails inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,(String)updData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error inn updateAlmStatusDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
			updateResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		
		return updateResult;
	}
	
	//select ALM data
	
	public ArrayList getAmlDetails(ArrayList dealTransactionValues)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    									");
			query.append("		a.txnAmtPayable,						"); //0 txnAmntFCY
			query.append("		a.sendCurrencyCode,						"); //1 txnCurr
			query.append("		a.bookingDate,							"); //2 txnDate
			query.append("		b.firstName,							"); //3 senderName
			query.append("		b.middleName,							"); //4
			query.append("		b.lastName,								"); //5
			query.append("		b.countryCode,							"); //6 senderCountryCode
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)dealTransactionValues.get(0))))
				query.append("		(select country from country c1 where b.countryCode = c1.countryCode FETCH FIRST 1 ROWS ONLY) Send_CountryName,		"); //7 senderCountryName
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)dealTransactionValues.get(0))))
				query.append("		(select country from country c1 where b.countryCode = c1.countryCode LIMIT 1) Send_CountryName,		"); //7 senderCountryName
			else
				query.append("		(select top 1 country from country c1 where b.countryCode = c1.countryCode) Send_CountryName,		"); //7 senderCountryName
			query.append("		b.address1,								"); //8 senderCountryAddress1
			query.append("		c.firstName,							"); //9 receiverName
			query.append("		c.middleName,							"); //10
			query.append("		c.lastName,								"); //11
			query.append("		c.countryCode,							"); //12 receivingCountryCode
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)dealTransactionValues.get(0))))
				query.append("		(select country from country c2 where c.countryCode = c2.countryCode FETCH FIRST 1 ROWS ONLY) as Recv_countryName,	"); //13 receivingCountryName
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)dealTransactionValues.get(0))))
				query.append("		(select country from country c2 where c.countryCode = c2.countryCode LIMIT 1) as Recv_countryName,	"); //13 receivingCountryName
			else
				query.append("		(select top 1 country from country c2 where c.countryCode = c2.countryCode) as Recv_countryName,	"); //13 receivingCountryName	
			query.append("		c.address1,								"); //14 receivingCountryAddress
			query.append("		c.FIELD2,								"); //15 beneBankBIC
			query.append("		c.bankName,								"); //16 beneBankName
			query.append("		a.sendUserId,							"); //17 sendUserID
			query.append("		a.recvAmount,							"); //18 recvAmount
			query.append("		a.recvCurrencyCode,						"); //19 recvCurrencyCode
			query.append("		c.address2,								"); //20 receivingCountryAddress2
			query.append("		c.city,									"); //21 receivingCity
			query.append("		c.corrbankswift,						"); //22 intermediate swift
			query.append("		c.corrbank,								"); //23 intermediate bank name
			query.append("		c.corrbankaddress,						"); //24 intermediate bank address
			query.append("		c.corrbankcountry,						"); //25 intermediate bank county code
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)dealTransactionValues.get(0))))
				query.append("		(select country from country c2 where c.corrbankcountry = c2.countryCode FETCH FIRST 1 ROWS ONLY) as Recv_corrCountryName	"); //26 Recv_corrCountryName
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)dealTransactionValues.get(0))))
				query.append("		(select country from country c2 where c.corrbankcountry = c2.countryCode LIMIT 1) as Recv_corrCountryName	");
			else
				query.append("		(select top 1 country from country c2 where c.corrbankcountry = c2.countryCode) as Recv_corrCountryName	"); //26 Recv_corrCountryName		
			
			query.append("		,c.nickName,						"); //27 nickName
			query.append("		c.state,							"); //28 state
			query.append("		c.bankBranch,						"); //29 bankBranch
			query.append("		c.micr	,							"); //30 sortcode
			query.append("		c.pincode							"); //31 zipCode


			query.append(" FROM											"); //
			query.append("		transactions a,							");
			query.append("		Sender b,								");
			query.append("		Receiver c								");
			query.append(" WHERE										");
			query.append("		a.sendGroupId=b.groupId					");
			query.append("	AND	a.sendGroupId = c.groupId				");
			query.append("	AND	b.groupId = c.groupId					");
			query.append("	AND	a.sendUserId = b.userId					");
			query.append("	AND	a.sendUserId = c.userId					");
			query.append("	AND	a.recvNickName =c.nickName				");
			query.append("	AND	a.rgtn = ?								");
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)dealTransactionValues.get(1));
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)dealTransactionValues.get(0));
				
				Logger.log("getAmlDetails ::"+query  +"params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log("getAmlDetails  ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getAmlDetails inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getAmlDetails outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getDealData(ArrayList dealReqData)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    									");
			query.append("		a.sendCurrencyCode,						");//0
			query.append("		a.recvCurrencyCode,						");//1
			query.append("		a.sendAmount,							");//2
			query.append("		a.recvAmount,							");//3
			query.append("		b.dealId,								");//4
			query.append("		b.dealBookRate,							");//5
			query.append("		a.rgtn									");//6
			query.append(" FROM											"); //
			query.append("		transactions a,							");
			query.append("		TransactionDealBooking b				");
			query.append(" WHERE										");
			query.append("		a.sendGroupId = ?						");
			query.append("	AND	a.txnRefNo = ?							");
			query.append("	AND a.rgtn=b.rgtn							");
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
	
			params.add((String)dealReqData.get(0));
			paramTypes.add(0);
			//params.add((String)dealReqData.get(1));
			//paramTypes.add(0);
			
			params.add("O" + (String) dealReqData.get(1));
			paramTypes.add(0);
			
			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)dealReqData.get(0));
				
				Logger.log("getDealData ::"+query  +"params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log("getDealData  ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getDealData inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getDealData outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}
		
		return result;
	}
	
	public ArrayList getUserRecord(ArrayList dealTransactionValues)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    						");
			query.append("		a.loginId,					"); //0
			query.append("		a.firstName,				"); //1
			query.append("		a.middleName,				"); //2
			query.append("		a.lastName,					"); //3
			query.append("		a.mobile,					"); //4
			query.append("		a.emailId,					"); //5
			query.append("		a.gender,					"); //6
			query.append("		b.zip,						"); //7
			query.append("		b.address1,					"); //8
			query.append("		b.city,						"); //9
			query.append("		b.state,					"); //10
			query.append("		b.nationality,				"); //11
			query.append("		c.kycStatus,				"); //12
			query.append("		a.countryCode,				"); //13
			query.append("		b.uniqueIdentifierValue,	"); //14
			query.append("		a.ipAddress,				"); //15
			query.append("		d.accountNo,				"); //16
			query.append("		d.field1,					"); //17
			query.append("		d.processType,				"); //18
			query.append("		a.registrationDate,			"); //19
			query.append("		a.createdDate,				"); //20
			query.append("		a.updatedDate,				"); //21
			query.append("		a.forceChangePassword		"); //22
			query.append(" FROM								");
			query.append("		usermaster  a ,				");
			query.append("		sender b , SenderKYCDetails c ,SenderAccount d	");
			query.append(" WHERE							");
			query.append("		a.userId = b.userId			");
			query.append("		AND b.userId = c.userId		");
			query.append("		AND  c.userId = a.userId 	");
			query.append("		AND  d.userId = a.userId	");
			query.append("		AND  d.userId = b.userId 	");
			query.append("		AND  d.userId = c.userId	");
			query.append("		AND  a.groupId = ?			");
			query.append("		AND  a.loginId = ?			");
			
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)dealTransactionValues.get(0)); // 0 Group Id
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(1)); // 1 login Id
			paramTypes.add(0);
			
		  try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,"OEQ");
				
				Logger.log("getUserRecord One :"+query +"params :"+params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getUserRecord  inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getUserRecord outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getUserDetailsBene(ArrayList dealTransactionValues)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT  					");
			query.append("		loginId				");
			query.append(" FROM						");
			query.append("		usermaster			");
			query.append(" WHERE					");
			query.append("		groupid = ?			");
			query.append("	AND userid = ?			");
			
			
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)dealTransactionValues.get(0));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(1));
			paramTypes.add(0);
			

			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,"OEQ");
				
				Logger.log("query :"+query +"params :"+params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log("getUserDetailsBene result  ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getUserDetailsBene inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getUserDetailsBene outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getSpotRateDate(ArrayList spotDateReq)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    					");
			query.append("		holidayDate				"); //0	
			query.append(" FROM							");
			query.append("		Holiday					");
			query.append(" WHERE						");
			query.append("			countryCode = ?		");
			query.append("		AND holidayDate = TO_DATE(?, 'DD-MM-YY')		");
 
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			
			params.add((String)spotDateReq.get(2));
			paramTypes.add(0);
			params.add((String)spotDateReq.get(3));
			paramTypes.add(0);
			

			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)spotDateReq.get(0));
				
				Logger.log("query :"+query +"params :"+params + "\n result : " + result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getSpotRateDate inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getSpotRateDate outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	
	public ArrayList getReceiverRecords(ArrayList dealTransactionValues)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    						");
			query.append("		a.nickName,					"); //0
			query.append("		a.firstName,				"); //1
			query.append("		a.middleName,				"); //2
			query.append("		a.lastName,					"); //3
			query.append("		a.bankName,					"); //4
			query.append("		a.accNumber,				"); //5
			query.append("		a.bankAddress,				"); //6
			query.append("		a.address1,					"); //7
			query.append("		a.address2,					"); //8
			query.append("		a.city,						"); //9
			query.append("		a.state,					"); //10
			query.append("		a.pinCode,					"); //11
			query.append("		a.bankBranch,				"); //12
			query.append("		a.micr ,					"); //13
			query.append("		a.loginId, 					"); //14
			query.append("		a.FIELD2,					"); //15
			query.append("		a.currencyCode,				"); //16
			query.append("		a.countryCode,				"); //17
			query.append("		a.corrBank,					"); //18
			query.append("		a.corrBankCountry,			"); //19
			query.append("		a.registrationDate,			"); //20
			query.append("		a.corrBankAccount,			"); //21
			query.append("		a.corrBankAddress			"); //22
			query.append(" FROM								");
			query.append("		Receiver a 					");
			query.append(" WHERE							");
			query.append("		     a.groupId = ?			"); 
			query.append(" AND (a.userid = ? OR a.userid = (SELECT userid FROM USERMASTER WHERE loginid = ?)) ");
			query.append("		AND  a.nickName = ?			");
			
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)dealTransactionValues.get(0));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(1));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(1));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(2));
			paramTypes.add(0);
			
		try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,"OEQ");
				
				Logger.log("getReceiverRecords One :"+query +"params :"+params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log("getReceiverRecords  One ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getReceiverRecords inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getReceiverRecords outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	//Sender
	
	public ArrayList getSenderRecords(ArrayList dealTransactionValues)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    						");
			query.append("		b.firstName,				"); //0
			query.append("		b.address1,					"); //1
			query.append("		b.address2,					"); //2
			query.append("		b.city,						"); //3
			query.append("		b.state,					"); //4
			query.append("		b.zip,						"); //5
			query.append("		b.mobile,					"); //6
			query.append("		b.countryCode,				"); //7
			query.append("		b.lastName,					"); //8
			query.append("		b.middleName				"); //9
			query.append(" FROM								");
			query.append("		Sender b					");
			query.append(" WHERE							");
			query.append("		     b.groupId = ?			");
			query.append("		AND  b.loginId = ?			");
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)dealTransactionValues.get(0));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(1));
			paramTypes.add(0);
			
			
		  try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,"OEQ");
				
				Logger.log("getSenderRecords One :"+query +"params :"+params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log("getSenderRecords  One ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getSenderRecords inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getSenderRecords outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	
	public ArrayList getUserDataInfo(ArrayList dealTransactionValues)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append(" SELECT    				");
			query.append("		a.sendUserId,		"); //0
			query.append("		a.sendLoginId,		"); //1
			query.append("		a.recvNickName,		"); //2
			query.append("		a.txnRefNo,			"); //3
			query.append("		b.loginId			"); //4
			query.append(" FROM						");
			query.append("		transactions  a,	");
			query.append("		UserMaster b		");
			query.append(" WHERE					");
			query.append("		a.sendGroupId = ?	");
			query.append("		AND a.rgtn = ?	    ");
			query.append("		AND a.sendUserId = b.userId	    ");
			query.append("		AND a.sendGroupId = b.groupId    ");
			
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)dealTransactionValues.get(0));
			paramTypes.add(0);
			params.add((String)dealTransactionValues.get(1));
			paramTypes.add(0);
			

			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)dealTransactionValues.get(0));
				
				Logger.log("query :"+query +"params :"+params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log("getUserDataInfo result  ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getUserDataInfo inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getUserDataInfo outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getFrmTransactionRecords(ArrayList txnReqData)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
			query.append("	select 							");
			query.append("		a.txnRefNo,					"); //0
			query.append("		a.rgtn,						"); //1
			query.append("		a.purposeDesc,				"); //2
			query.append("		a.totalFee,					"); //3
			query.append("		a.conversionRate,			"); //4
			query.append("		a.sendModeCode,				"); //5 
			query.append("		a.programCode,				"); //6
			query.append("		a.sourceOfFundsName,		"); //7
			query.append("		a.swiftChargeType,			"); //8
			query.append("		a.recvBankBranch,			"); //9
			query.append("		a.sendAmount,				"); //10
			query.append("		a.payModeType3,				"); //11
			query.append("		a.PROCESSINGPARTNER ,		"); //12
			query.append("		a.convSendAmount ,			"); //13
			query.append("		a.sendUserId 				"); //14

			query.append("	FROM							");
			query.append("		transactions a,				");
			query.append("		TxnCipDtls b				");
			query.append("	WHERE							");
			query.append("		a.sendGroupId=?				");
			query.append("	AND a.rgtn=?					");
			query.append("	AND a.rgtn=b.rgtn				");
			
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)txnReqData.get(0));
			paramTypes.add(0);
			params.add((String)txnReqData.get(1));
			paramTypes.add(0);
			

			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)txnReqData.get(0));
				
				Logger.log("getFrmTransactionRecords method query :"+query +"params :"+params + "\n result :" + result.size(), "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getFrmTransactionRecords inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getFrmTransactionRecords outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	
	public ArrayList getClientApiData(ArrayList clientApiData)
	{
		ArrayList<Object> params	 = null;
		ArrayList<Integer> paramTypes	 = null;
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		
		try
		{
		
			query.append(" SELECT    				");
		
		if("HOLD_MARKING".equalsIgnoreCase((String)clientApiData.get(2)))
		{
			query.append("		transactionID			"); //0
			query.append(" FROM							");
			query.append("		equitasHoldMarking		");
		}
		else if("DEAL".equalsIgnoreCase((String)clientApiData.get(2)))
		{
			query.append("		dealId			"); //0
			query.append(" FROM							");
			query.append("		TransactionDealBooking		");
		}
		else if("AML".equalsIgnoreCase((String)clientApiData.get(2)))
		{
			query.append("		tranRefId				"); //0
			query.append(" FROM							");
			query.append("		equitasAmlDetails		");
		}
			
			query.append(" WHERE					");
			query.append("		groupId = ?	");
			query.append("		AND rgtn = ?	    ");
			
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add((String)clientApiData.get(0));
			paramTypes.add(0);
			params.add((String)clientApiData.get(1));
			paramTypes.add(0);
			

			try 
			{
				result = repository.getRepositoryItems(query,params,paramTypes,(String)clientApiData.get(0));
				
				Logger.log("getClientApiData method query :"+query +"params :"+params + "\n result :" + result.size(), "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in Select getClientApiData inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in Select getClientApiData outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
		}
		finally
		{
			query = null;
		}

		return result;
	}
	

	 
	 public ArrayList getCustomerValidationData(ArrayList dealTransactionValues)
	 {
	 	ArrayList<Object> params	 = null;
	 	ArrayList<Integer> paramTypes	 = null;
	 	StringBuffer query	= new StringBuffer();
	 	ArrayList result	= new ArrayList();
	 	
	 	try
	 	{
	 		query.append(" SELECT    						");
	 		query.append("		productCode,				"); //0
	 		query.append("		accountType,				"); //1
	 		query.append("		mappedCode					"); //2
	 		query.append(" FROM								");
	 		query.append("		customerTypeValidationMap 		");
	 		query.append(" WHERE							");
	 		query.append("		  accountType = ?			");
	 		query.append("		AND  productCode = ?		"); 
	 		query.append("		AND  mappedCode = ?			");
	 		
	 		params		= new ArrayList<Object>();
	 		paramTypes	= new ArrayList<Integer>();
	 
	 		params.add((String)dealTransactionValues.get(0));
	 		paramTypes.add(0);
	 		params.add((String)dealTransactionValues.get(1));
	 		paramTypes.add(0);
	 		params.add((String)dealTransactionValues.get(2));
	 		paramTypes.add(0);
	 		
	 		
	 		
	 	  try 
	 		{
	 			result = repository.getRepositoryItems(query,params,paramTypes,"OEQ");
	 			
	 			Logger.log("getCustomerValidationData:"+query +" params :"+params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
	 			Logger.log("getCustomerValidationData ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
	 		}
	 		catch (Throwable t) 
	 		{
	 			Logger.log("Error in Select getCustomerValidationData inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
	 		}
	 	}
	 	catch(Exception e)
	 	{
	 		Logger.log("Error in Select getCustomerValidationData outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
	 	}
	 	finally
	 	{
	 		query = null;
	 	}
	 
	 	return result;
	 }
	 

	public boolean isCustomerValidationDataMatch(String relationship, String product, String category,String GroupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		boolean  mapped					= false;

		try
		{		
			selectQry.append("		select						"); //0
			 selectQry.append("		productCode,				"); //0
			 selectQry.append("		accountType,				"); //1
			 selectQry.append("		mappedCode					"); //2
			 selectQry.append(" FROM								");
			 selectQry.append("		customerTypeValidationMap 		");
			 selectQry.append(" WHERE							");
			 selectQry.append("		  accountType = ?			");
			 selectQry.append("		AND  productCode = ?		"); 
			 selectQry.append("		AND  mappedCode = ?			");
			// selectQry.append("		AND  isActive = 'Y'			");
			  
			params.add(relationship); 
			paramTypes.add(0);
			params.add(product); 
			paramTypes.add(0);	
			params.add(category); 
			paramTypes.add(0);	
			 
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,GroupId);
				Logger.log("isCustomerValidationDataMatch:"+selectQry +" params :"+params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
 				Logger.log("isCustomerValidationDataMatch ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
 
				if(result != null && result.size() > 0)
				{
					mapped = true;
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in isCustomerValidationDataMatch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, GroupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in outter catch isCustomerValidationDataMatch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,GroupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
			result 		= null;
		}
		
		return mapped;
	}
	
	public int updatePanDetails(ArrayList<String> updData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int updateResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)updData.get(0));
		
		try
		{		
			updQry.append(" UPDATE Sender								");
			updQry.append(" SET											");
			updQry.append("		uniqueIdentifierType = 'PAN',			"); //0
			updQry.append("		uniqueIdentifierValue = ?				"); //0
			updQry.append("	WHERE										"); //0
			updQry.append("		groupId= ?								"); //0
			updQry.append(" AND userId= (select userId from UserMaster where loginId= ? )");
			

			params.add((String)updData.get(2)); //pannumber
			paramTypes.add(0);
			params.add((String)updData.get(0)); //groupid
			paramTypes.add(0);
			params.add((String)updData.get(1)); //loginId
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)updData.get(0));
				
				Logger.log(" updatePanDetails updQry :: "+updQry + "params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log(" updatePanDetails updateResult : "+updateResult  , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in updatePanDetails inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,(String)updData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error inn updatePanDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)updData.get(0));
			updateResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		
		return updateResult;
	}
	
	public int updateSenderAccount(String groupId,String accountNo,String UserId,String isActive,String customerRelationship)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int updateResult		        = -1;	

		try 
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();

			updQry.append(" UPDATE senderAccount SET 		");  	
			updQry.append("		isActive 	= ?	,			");  
			updQry.append("		updatedBy 		= ?,		");  
			updQry.append("		updatedUlId 	= ?,		");  
			updQry.append("		updatedDate		= SYSDATE, ");  
			updQry.append("		customerAccType 	= ?		 ");  
			updQry.append("	WHERE							");  
			updQry.append("		groupId  = ?				");  
 			updQry.append("	AND	accountNo = ?				");  
			
			params.add(isActive);  //isActive
			paramTypes.add(0);				
			params.add(UserId);  //updatedBy
			paramTypes.add(0);				
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));  //updatedUlId
			paramTypes.add(0);	
			params.add(customerRelationship);  //customerAccType
			paramTypes.add(0);
			params.add(groupId);  //groupId
			paramTypes.add(0);				
			params.add(encDec.encryptE((accountNo).toUpperCase()));  //accountNo
			paramTypes.add(0);

			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);		
				Logger.log(" updateSenderAccount updQry :: "+updQry + "params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				Logger.log(" updateSenderAccount updateResult : "+updateResult  , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateSenderAccount inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateSenderAccount outer catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}
		
		return updateResult;
	}
	
	
	 public ArrayList getLastLoginTsData(ArrayList dealTransactionValues)
	 {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	 	StringBuffer query	= new StringBuffer();
	 	ArrayList result	= new ArrayList(); 
	 	
	 	try
	 	{
	 		if("ORACLE".equals(SQLRepository.getDatabaseType((String)dealTransactionValues.get(0))))
				query.append(" SELECT							");
	 		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)dealTransactionValues.get(0))))
				query.append(" SELECT							");
			else
				query.append(" SELECT TOP 1						");		 
	 			
 	 		query.append("		loginTime						"); //0
	 		query.append(" FROM									");
	 		query.append("		UserLoginDetails 				");
	 		query.append(" WHERE								");
	 		query.append("		  groupId = ?					");
	 		query.append("		and ulStatus IN ('I','F')		");
	 		query.append("		and userid=(select userid from UserMaster where loginid=?)	"); 
	 		query.append("		order by loginTime DESC			");
	 		if("ORACLE".equals(SQLRepository.getDatabaseType((String)dealTransactionValues.get(0))))
				query.append("  FETCH FIRST 1 ROWS ONLY   		");
	 		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)dealTransactionValues.get(0))))
				query.append("  LIMIT 1   		"); 
	 		 
	 		params.add((String)dealTransactionValues.get(0));
	 		paramTypes.add(0);
	 		params.add((String)dealTransactionValues.get(1));
	 		paramTypes.add(0);
	 		
	 		
	 		try 
	 		{
	 			result = repository.getRepositoryItems(query,params,paramTypes,(String)dealTransactionValues.get(0));
	 			
	 			Logger.log("getLastLoginTsData:"+query +" params :"+params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
	 			Logger.log("getLastLoginTsData ::"+result.size() , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
	 		}
	 		catch (Throwable t) 
	 		{
	 			Logger.log("Error in Select getLastLoginTsData inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
	 		}
	 	}
	 	catch(Exception e)
	 	{
	 		Logger.log("Error in Select getLastLoginTsData outer catch", "EquitasIntegrations.java", "EquitasIntegrations",e, Logger.CRITICAL);
	 	}
	 	finally
	 	{
	 		query = null;
	 	}
	 
	 	return result;
	 }
	 
	 
	 public ArrayList getEquitasTokenFromDB(ArrayList tokenValues)
	 {
	 	ArrayList<Object> params 		= new ArrayList<Object>();
	 	ArrayList<Integer> paramTypes 	= new ArrayList<Integer>();
	 	StringBuffer query 				= new StringBuffer();
	 	ArrayList result 				= new ArrayList();

	 	try
	 	{
	 		if ("ORACLE".equals(SQLRepository.getDatabaseType((String)tokenValues.get(0))))
	 		    query.append(" SELECT ");
	 		else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String)tokenValues.get(0))))
	 		    query.append(" SELECT ");
	 		else
	 		    query.append(" SELECT TOP 1 ");

	 		query.append(" groupId,                                                           ");  // 0
	 		query.append(" apiName,                                                           ");  // 1
	 		query.append(" accessToken,                                                       ");  // 2
	 		query.append(" TO_CHAR(expiresAt, 'YYYY-MM-DD\"T\"HH24:MI:SS.FF6') as expiresAt, ");   // 3
	 		query.append(" createdBy,                                                         ");  // 4
	 		query.append(" createdDate,                                                       ");  // 5
	 		query.append(" updatedBy,                                                         ");  // 6
	 		query.append(" updatedDate                                                        ");  // 7
	 		query.append(" FROM EquitasApiToken                                               ");
	 		query.append(" WHERE groupId = ?                                                  ");
	 		query.append(" AND apiName = ?                                                    ");
	 		query.append(" ORDER BY updatedDate DESC                                          ");

	 		if ("ORACLE".equals(SQLRepository.getDatabaseType((String)tokenValues.get(0))))
	 		    query.append(" FETCH FIRST 1 ROWS ONLY                                        ");
	 		else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String)tokenValues.get(0))))
	 		    query.append(" LIMIT 1                                                        ");

	 		// Bind Parameters
	 		params.add((String)tokenValues.get(0)); // groupId
	 		paramTypes.add(0);
	 		params.add((String)tokenValues.get(1)); // apiName
	 		paramTypes.add(0);

	 		try
	 		{
	 			result = repository.getRepositoryItems(query, params, paramTypes, (String)tokenValues.get(0));

	 			Logger.log("getTokenFromDB :: " + query + " params :" + params,
	 					   "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
	 			Logger.log("getTokenFromDB :: Result Size :: " + result.size(),
	 					   "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
	 		}
	 		catch (Throwable t)
	 		{
	 			Logger.log("Error in Select getTokenFromDB inner catch",
	 					   "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
	 		}
	 	}
	 	catch (Exception e)
	 	{
	 		Logger.log("Error in Select getTokenFromDB outer catch",
	 				   "EquitasIntegrations.java", "EquitasIntegrations", e, Logger.CRITICAL);
	 	}
	 	finally
	 	{
	 		query = null;
	 		params = null;
	 		paramTypes = null;
	 	}

	 	return result;
	 }
	 
	    public int updateAccessTokenInDB(ArrayList<String> insData)
	    {
	    	// insData: 0=groupId, 1=apiName, 2=accessToken, 3=expiresAt, 4=user

	    	StringBuffer qry								= new StringBuffer();
	    	ArrayList<String> quries						= new ArrayList<String>();
	    	ArrayList<ArrayList<Object>> paramsList			= new ArrayList<ArrayList<Object>>();
	    	ArrayList<ArrayList<Integer>> paramTypesList	= new ArrayList<ArrayList<Integer>>();
	    	ArrayList<Object> params						= null;
	    	ArrayList<Integer> paramTypes					= null;
	    	int result										= -1;

	    	String currentdatetime = SQLRepository.getCurrentDatetime(insData.get(0));

	    	try
	    	{
	    		/* ---------------- DELETE OLD TOKEN ---------------- */
	    		qry.append(" DELETE FROM EquitasApiToken ");
	    		qry.append(" WHERE groupId = ? AND apiName = ? ");

	    		quries.add(qry.toString());

	    		params		= new ArrayList<Object>();
	    		paramTypes	= new ArrayList<Integer>();

	    		params.add(insData.get(0)); // groupId
	    		paramTypes.add(0);
	    		params.add(insData.get(1)); // apiName
	    		paramTypes.add(0);

	    		paramsList.add(params);
	    		paramTypesList.add(paramTypes);

	    		/* ---------------- INSERT NEW TOKEN ---------------- */
	    		qry = new StringBuffer();

	    		qry.append(" INSERT INTO EquitasApiToken (                ");
	    		qry.append("     groupId,                                 ");
	    		qry.append("     apiName,                                 ");
	    		qry.append("     accessToken,                             ");
	    		qry.append("     expiresAt,                               ");
	    		qry.append("     createdBy,                               ");
	    		qry.append("     createdDate,                             ");
	    		qry.append("     updatedBy,                               ");
	    		qry.append("     updatedDate                              ");
	    		qry.append(" ) VALUES (                                   ");
	    		qry.append("     ?,                                       "); // groupId
	    		qry.append("     ?,                                       "); // apiName
	    		qry.append("     ?,                                       "); // accessToken
	    		qry.append("TO_TIMESTAMP(?, 'YYYY-MM-DD\"T\"HH24:MI:SS.FF6'), ");
	    		qry.append("     ?,                                       "); // createdBy
	    		qry.append("     " + currentdatetime + ",                 "); // createdDate
	    		qry.append("     ?,                                       "); // updatedBy
	    		qry.append("     " + currentdatetime + "                  "); // updatedDate
	    		qry.append(" )                                            ");

	    		quries.add(qry.toString());

	    		params		= new ArrayList<Object>();
	    		paramTypes	= new ArrayList<Integer>();

	    		params.add(insData.get(0)); // groupId
	    		paramTypes.add(0);
	    		params.add(insData.get(1)); // apiName
	    		paramTypes.add(0);
	    		params.add(insData.get(2)); // accessToken
	    		paramTypes.add(0);
	    		params.add(insData.get(3)); // expiresAt
	    		paramTypes.add(0);
	    		params.add(insData.get(4)); // createdBy
	    		paramTypes.add(0);
	    		params.add(insData.get(4)); // updatedBy
	    		paramTypes.add(0);

	    		paramsList.add(params);
	    		paramTypesList.add(paramTypes);

	    		
	    		result = repository.executeBatch(quries,paramsList,paramTypesList,insData.get(0));
	    		Logger.log("updateAccessTokenInDB :insert: " + quries + " params :" + paramsList,
	 					   "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);	 		

	    		Logger.log("updateAccessTokenInDB : DELETE + INSERT Result :: " + result,"EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
	    	}
	    	catch (Throwable t)
	    	{
	    		Logger.log("Error in updateAccessTokenInDB","EquitasIntegrations.java", "EquitasIntegrations",t, Logger.CRITICAL, insData.get(0));
	    		result = -1;
	    	}
	    	finally
	    	{
	    		params			= null;
	    		paramTypes		= null;
	    		paramsList		= null;
	    		paramTypesList	= null;
	    		quries			= null;
	    		qry				= null;
	    	}

	    	return result;
	    }

	    
		// ======================================================
		// 1. Get OTP attempt details
		// ======================================================
		public ArrayList getOtpAttemptDetails(ArrayList<String> otpValues) {
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer query = new StringBuffer();
			ArrayList result = new ArrayList();
						
			try {
				query.append(" SELECT ATTEMPT_COUNT, LAST_FAILED_AT ");
				query.append(" FROM OTP_AttemptTracker 				");
				query.append(" WHERE GROUPID = ? AND USERID = ? 	");

				params.add((String) otpValues.get(0)); // groupId
				paramTypes.add(0);
				params.add((String) otpValues.get(1)); // userId
				paramTypes.add(0);

				try {
					result = repository.getRepositoryItems(query, params, paramTypes, (String) otpValues.get(0));

					Logger.log("getOtpAttemptDetails query : " + query + " params : " + params,
							"EquitasOTPRepository.java", "EquitasIntegrations", null, Logger.INFO);
					Logger.log("getOtpAttemptDetails result size : " + result.size(),
							"EquitasOTPRepository.java", "EquitasIntegrations", null, Logger.INFO);
				} catch (Throwable t) {
					Logger.log("Error in getOtpAttemptDetails inner catch", "EquitasOTPRepository.java",
							"EquitasIntegrations", t, Logger.CRITICAL, (String) otpValues.get(0));
				}
			} catch (Throwable t) {
				Logger.log("Error in getOtpAttemptDetails outer catch", "EquitasOTPRepository.java",
						"EquitasIntegrations", t, Logger.CRITICAL, (String) otpValues.get(0));
			} finally {
				query = null;
				params = null;
				paramTypes = null;
			}

			return result;
		}

		// ======================================================
		// 2. Insert or update OTP attempt (MERGE)
		// ======================================================
		public int insertOrUpdateOtpAttempt(ArrayList otpValues) {
		    ArrayList<Object> params = new ArrayList<>();
		    ArrayList<Integer> paramTypes = new ArrayList<>();
		    StringBuffer updQry = new StringBuffer();
		    int updateResult = -1;

		    try {
		        updQry.append(" MERGE INTO OTP_AttemptTracker t 												");
		        updQry.append(" USING (SELECT ? AS GROUPID, ? AS USERID FROM dual) s 							");
		        updQry.append(" ON (t.GROUPID = s.GROUPID AND t.USERID = s.USERID) 								");
		        updQry.append(" WHEN MATCHED THEN UPDATE SET ATTEMPT_COUNT = ?, LAST_FAILED_AT = SYSTIMESTAMP 	");
		        updQry.append(" WHEN NOT MATCHED THEN INSERT (GROUPID, USERID, ATTEMPT_COUNT, LAST_FAILED_AT) 	");
		        updQry.append(" VALUES (?, ?, ?, SYSTIMESTAMP) 												    ");

		        String groupId = String.valueOf(otpValues.get(0));
		        String userId = String.valueOf(otpValues.get(1));
		        String attemptCount = String.valueOf(otpValues.get(2));

		        params.add(groupId);
		        paramTypes.add(0);
		        params.add(userId);
		        paramTypes.add(0);
		        params.add(attemptCount);
		        paramTypes.add(0);
		        params.add(groupId);
		        paramTypes.add(0);
		        params.add(userId);
		        paramTypes.add(0);
		        params.add(attemptCount);
		        paramTypes.add(0);

		        try {
		            updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);

		            Logger.log("insertOrUpdateOtpAttempt updQry :: " + updQry + " params :: " + params,
		                    "EquitasOTPRepository.java", "insertOrUpdateOtpAttempt", null, Logger.INFO);
		            Logger.log("insertOrUpdateOtpAttempt updateResult :: " + updateResult,
		                    "EquitasOTPRepository.java", "EquitasIntegrations", null, Logger.INFO);

		        } catch (Throwable t) {
		            updateResult = -1;
		            Logger.log("Error in insertOrUpdateOtpAttempt inner catch", "EquitasOTPRepository.java",
		                    "EquitasIntegrations", t, Logger.CRITICAL, groupId);
		        }
		    } catch (Throwable t) {
		        updateResult = -1;
		        Logger.log("Error in insertOrUpdateOtpAttempt outer catch", "EquitasOTPRepository.java",
		                "EquitasIntegrations", t, Logger.CRITICAL, String.valueOf(otpValues.get(0)));
		    } finally {
		        updQry = null;
		        params = null;
		        paramTypes = null;
		    }

		    return updateResult;
		}


		// ======================================================
		// 3. Reset OTP attempts
		// ======================================================
		public int resetOtpAttempt(ArrayList<String> otpValues) {
			ArrayList<Object> params = new ArrayList<Object>();
			ArrayList<Integer> paramTypes = new ArrayList<Integer>();
			StringBuffer delQry = new StringBuffer();
			int deleteResult = -1;

			try {
				delQry.append(" DELETE FROM OTP_AttemptTracker WHERE GROUPID = ? AND USERID = ? ");

				params.add((String) otpValues.get(0)); // groupId
				paramTypes.add(0);
				params.add((String) otpValues.get(1)); // userId
				paramTypes.add(0);

				try {
					deleteResult = repository.executeQuery(delQry, params, paramTypes, (String) otpValues.get(0));

					Logger.log("resetOtpAttempt delQry :: " + delQry + " params :: " + params,
							"EquitasOTPRepository.java", "EquitasIntegrations", null, Logger.INFO);
					Logger.log("resetOtpAttempt deleteResult :: " + deleteResult,
							"EquitasOTPRepository.java", "EquitasIntegrations", null, Logger.INFO);

				} catch (Throwable t) {
					deleteResult = -1;
					Logger.log("Error in resetOtpAttempt inner catch", "EquitasOTPRepository.java",
							"EquitasIntegrations", t, Logger.CRITICAL, (String) otpValues.get(0));
				}
			} catch (Throwable t) {
				deleteResult = -1;
				Logger.log("Error in resetOtpAttempt outer catch", "EquitasOTPRepository.java",
						"EquitasIntegrations", t, Logger.CRITICAL, (String) otpValues.get(0));
			} finally {
				delQry = null;
				params = null;
				paramTypes = null;
			}

			return deleteResult;
		}

		public ArrayList getStatusRecordHoldAML(ArrayList<String> customerData)
		{
		    ArrayList<Object> params = null;
		    ArrayList<Integer> paramTypes = null;
		    StringBuffer query = new StringBuffer();
		    ArrayList result = new ArrayList();

		    try
		    {
		        query.append(" SELECT                 ");
		        query.append("     groupId,           "); //0
		        query.append("     rgtn,              "); //1
		        query.append("     userId,            "); //2
		        query.append("     tranRefId,         "); //3
		        query.append("     decision,          "); //4
		        query.append("     resDateTime        "); //5
		        query.append(" FROM equitasAmlDetails ");
		        query.append(" WHERE                  ");
		        query.append("     groupId = ?        ");
		        query.append(" AND rgtn = ?           ");
		        query.append(" AND createdDate >= SYSDATE - 10 ");
		        query.append(" AND decision = 'Reject' ");

		        params     = new ArrayList<Object>();
		        paramTypes = new ArrayList<Integer>();

		        params.add((String) customerData.get(0));
		        paramTypes.add(0);

		        params.add((String) customerData.get(1));
		        paramTypes.add(0);

		        try 
		        {
		            result = repository.getRepositoryItems(query, params, paramTypes, (String) customerData.get(0));

		            Logger.log("getStatusRecordHoldAML :: " + query + " params :: " + params,
		                    "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);

		            Logger.log("getStatusRecordHoldAML result :: " + result.size(),
		                    "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
		        }
		        catch (Throwable t) 
		        {
		            Logger.log("Error in Select getStatusRecordHoldAML inner catch",
		                    "EquitasIntegrations.java", "EquitasIntegrations",
		                    t, Logger.CRITICAL);
		        }
		    }
		    catch(Exception e)
		    {
		        Logger.log("Error in Select getStatusRecordHoldAML outer catch",
		                "EquitasIntegrations.java", "EquitasIntegrations",
		                e, Logger.CRITICAL);
		    }
		    finally
		    {
		        query = null;
		    }

		    return result;   // only list returned
		}

		public ArrayList getAmlDetailsByRgtn(ArrayList<String> amlSearchData)
		{
		    ArrayList<Object> params = null;
		    ArrayList<Integer> paramTypes = null;
		    StringBuffer query = new StringBuffer();
		    ArrayList result = new ArrayList();

		    try
		    {
		        query.append(" SELECT                 ");
		        query.append("     groupId,           "); //0
		        query.append("     rgtn,              "); //1
		        query.append("     userId,            "); //2
		        query.append("     tranRefId,         "); //3
		        query.append("     decision,          "); //4
		        query.append("     resDateTime        "); //5
		        query.append(" FROM equitasAmlDetails ");
		        query.append(" WHERE                  ");
		        query.append("     groupId = ?        ");
		        query.append(" AND rgtn = ?           ");
		       

		        params     = new ArrayList<Object>();
		        paramTypes = new ArrayList<Integer>();

		        params.add((String) amlSearchData.get(0));
		        paramTypes.add(0);

		        params.add((String) amlSearchData.get(1));
		        paramTypes.add(0);

		        try 
		        {
		            result = repository.getRepositoryItems(query, params, paramTypes, (String) amlSearchData.get(0));

		            Logger.log("getAmlDetailsByRgtn :: " + query + " params :: " + params,
		                    "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);

		            Logger.log("getAmlDetailsByRgtn result :: " + result.size(),
		                    "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
		        }
		        catch (Throwable t) 
		        {
		            Logger.log("Error in Select getAmlDetailsByRgtn inner catch",
		                    "EquitasIntegrations.java", "EquitasIntegrations",
		                    t, Logger.CRITICAL);
		        }
		    }
		    catch(Exception e)
		    {
		        Logger.log("Error in Select getAmlDetailsByRgtn outer catch",
		                "EquitasIntegrations.java", "EquitasIntegrations",
		                e, Logger.CRITICAL);
		    }
		    finally
		    {
		        query = null;
		    }

		    return result;    
		}
		public int updateAlmDetails(ArrayList<String> updData) 
		{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer insQry				= new StringBuffer();
			StringBuffer updQry				= new StringBuffer();
			int updateResult				= -1;		
			String currentdatetime = SQLRepository.getCurrentDatetime((String)updData.get(0));
			
			try
			{		
				updQry.append(" UPDATE equitasAmlDetails					");
				updQry.append(" SET											");
				updQry.append("		decision = ?							"); //0
				updQry.append("	WHERE										"); //0
				updQry.append("		RGTN = ?								"); //0
				
				
				params.add((String)updData.get(0)); //decision
				paramTypes.add(0);
				params.add((String)updData.get(3)); //RGTN
				paramTypes.add(0);
				
				try 
				{
					updateResult = repository.executeQuery(updQry, params, paramTypes,(String)updData.get(2));		

					Logger.log(" updateAlmDetails updQry :: "+updQry + "params ::" +params , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
					Logger.log(" updateAlmDetails updateResult : "+updateResult  , "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
					
				}
				catch (Throwable t) 
				{
					updateResult = -1;
					Logger.log("Error in updateAlmDetails inner catch", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL,(String)updData.get(2));
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error inn updateAlmDetails", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL, (String)updData.get(2));
				updateResult = -1;
			}
			finally
			{	
				insQry	   = null;
				params     = null;
				paramTypes = null;
			}
			
			return updateResult;
		}
		public ArrayList getCustomerFetchStatus(ArrayList custReqData)
		{
		    ArrayList<Object> params      = null;
		    ArrayList<Integer> paramTypes = null;
		    StringBuffer query            = new StringBuffer();
		    ArrayList result              = new ArrayList();

		    try
		    {
		        query.append(" SELECT 					 			");
		        query.append("  IsVintageCustomer,					");
		        query.append("  itrCompliant						");
		        query.append(" FROM customerFetchData 				");
		        query.append(" WHERE groupId = ? 					");
		        query.append(" AND customerId = ?					");

		        params = new ArrayList<Object>();
		        paramTypes = new ArrayList<Integer>();

		        params.add((String) custReqData.get(0)); // groupId
		        paramTypes.add(0);

		        params.add((String) custReqData.get(1)); // customerId
		        paramTypes.add(0);

		        result = repository.getRepositoryItems(query, params, paramTypes, (String) custReqData.get(0));

		        Logger.log("getCustomerFetchStatus | rows=" + result.size() + " | params=" + params, "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);
		    }
		    catch (Throwable t)
		    {
		        Logger.log("getCustomerFetchStatus | ERROR", "EquitasIntegrations.java", "EquitasIntegrations", t, Logger.CRITICAL);
		    }
		    finally
		    {
		        query = null;
		    }

		    return result;
		}
		
		public ArrayList getMakerCheckerRecord(String groupId, String customerId, String rgtn)
		{
		    ArrayList result                = new ArrayList();
		    ArrayList<Object> params        = new ArrayList<Object>();
		    ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		    StringBuffer query              = new StringBuffer();

		    try
		    {
		    	query.append(" SELECT                         ");
		    	query.append("     m.groupId,                 ");
		    	query.append("     m.userId,                  ");
		    	query.append("     m.customerId,              ");
		    	query.append("     m.rgtn,                    ");
		    	query.append("     m.makerRemarks,            ");
		    	query.append(" (SELECT u.loginId FROM UserMaster u WHERE u.userId = m.makerLoginId) AS makerLoginId, ");
		    	query.append("     m.checkerRemarks,          ");
		    	query.append(" (SELECT u.loginId FROM UserMaster u WHERE u.userId = m.chekerLoginId) AS chekerLoginId, ");
		    	query.append("     m.createdDate,             ");
		    	query.append("     m.updatedDate,             ");
		    	query.append("     m.createdBy,               ");
		    	query.append("     m.updatedBy                ");
		    	query.append(" FROM MakerCheckerAudit m       ");
		    	query.append(" WHERE m.groupId = ?            ");
		    	query.append("   AND m.rgtn = ?               ");

		        params.add(groupId.toUpperCase());
		        paramTypes.add(0);
		        params.add(rgtn);
		        paramTypes.add(0);

		        result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		        Logger.log("getMakerCheckerRecord query: "+query+" | params=" + params, "EquitasIntegrations.java", "EquitasIntegrations", null, Logger.INFO);

		    }
		    catch(Throwable t)
		    {
		        Logger.log("Error in getMakerCheckerRecord", "MakerChecker.java", "EquitasIntegrations",
		                   t, Logger.CRITICAL, groupId);
		    }
		    finally
		    {
		        params      = null;
		        paramTypes  = null;
		        query       = null;
		    }

		    return result;
		} 
 
}
