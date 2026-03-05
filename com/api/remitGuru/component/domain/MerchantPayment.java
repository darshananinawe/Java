package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			MerchantPayment

*  Class Description:	This class use to manage Merchant details.

*  Methods List:     
	
		public ArrayList checkRequestId(String requestId, String groupId);
		
		public int setMerchTxnRequest(ArrayList merchTxnReq);
		
		public int setMerchTxnResponse(ArrayList merchTxnRes);
		
		public int setMerchantAuditTrail(String reqData, String dataFormat, String webName, String ipAddress, String reason);
		
		public int updateMerchantAuditTrail(int reqId, String reason);
		
		public ArrayList getMerchantPaymentDetails(ArrayList merchData);
		
		public ArrayList getAgentReport(ArrayList agentDtls);
						
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/jsp/pageRedirect.jsp, transactionConfirmation.jsp

*  Version:				1.00, 07-May-2013

*  Author:				Tejas
*/

public class MerchantPayment implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */
	
	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	/**
	 *	Default no parameter constructor
	 */

	public MerchantPayment(){

		repository = new SQLRepository();
	}
	
	public ArrayList checkRequestId(String requestId, String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{		
			selectQry.append(" SELECT							"); 
			selectQry.append(" mtrId,							");  
			selectQry.append(" requestId,						");  
			selectQry.append(" requestType,						");  
			selectQry.append(" channelId,						");  
			selectQry.append(" groupId,							");  
			selectQry.append(" clientId,						");  
			selectQry.append(" sendCountryCode,					");  
			selectQry.append(" sendCurrencyCode,				");  
			selectQry.append(" recvCountryCode,					");  
			selectQry.append(" recvCurrencyCode,				");  
			selectQry.append(" sendModeCode,					");  
			selectQry.append(" programCode,						");  
			selectQry.append(" payAmount,						");  
			selectQry.append(" orderNo,							");				 
			selectQry.append(" redirectUrl,						");  
			selectQry.append(" checksumKey,						");  
			selectQry.append(" merchantParamId,					");  
			selectQry.append(" merchantParamName,				");  
			selectQry.append(" merchantParamValue,				");  
			selectQry.append(" webName,							");				 
			selectQry.append(" ipAddress,						");  
			selectQry.append(" processStatus,					");  
			selectQry.append(" createdDate,						");  
			selectQry.append(" processDate						");  
			selectQry.append(" FROM								");
			selectQry.append("  	MerchantTransactionRequest	");
			selectQry.append(" WHERE							");
			selectQry.append("  	requestId = ?				");
			
			params.add(requestId); 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}

			catch (Throwable t) 
			{
				Logger.log("Error in checkRequestId", "MerchantPayment.java", "MerchantPayment", t, Logger.CRITICAL, groupId);				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkRequestId", "MerchantPayment.java", "MerchantPayment", t, Logger.CRITICAL, groupId);			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}		
		return result;
	}
	
	public int setMerchTxnRequest(ArrayList merchTxnReq)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
	    int insertResult		        = -1;
	    String currentdatetime = SQLRepository.getCurrentDatetime((String)merchTxnReq.get(3));
	    
		try
		{
			insQry.append(" INSERT INTO merchantTransactionRequest(	");
			insQry.append("		requestId,							");//1
			insQry.append("		requestType,						");//2
			insQry.append("		channelId,							");//3
			insQry.append("		groupId,							");//4
			insQry.append("		clientId,							");//5
			insQry.append("		sendCountryCode,					");//6
			insQry.append("		sendCurrencyCode,					");//7
			insQry.append("		recvCountryCode,					");//8
			insQry.append("		recvCurrencyCode,					");//9
			insQry.append("		sendModeCode,						");//10
			insQry.append("		programCode,						");//11
			insQry.append("		payAmount,							");//12
			insQry.append("		orderNo,							");//13
			insQry.append("		redirectUrl,						");//14
			insQry.append("		checksumKey,						");//15
			insQry.append("		merchantParamId,					");//16
			insQry.append("		merchantParamName,					");//17
			insQry.append("		merchantParamValue,					");//18
			insQry.append("		webName,							");//19
			insQry.append("		ipAddress,							");//20
			insQry.append("		processStatus,						");//21
			insQry.append("		createdDate,						");//22
			insQry.append("		processDate )						");//23
			insQry.append("	VALUES (								");
			insQry.append("		?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?, " + currentdatetime + ", " + currentdatetime + ")	");

			params.add((String)merchTxnReq.get(0));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(1));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(2));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(3));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(4));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(5));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(6));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(7));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(8));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(9));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(10));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(11));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(12));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(13));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(14));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(15));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(16));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(17));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(18));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(19));
			paramTypes.add(0);
			params.add((String)merchTxnReq.get(20));
			paramTypes.add(0);

			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String)merchTxnReq.get(3))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)merchTxnReq.get(3), new String [] { "MTRID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)merchTxnReq.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)merchTxnReq.get(0), new String [] { "MTRID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)merchTxnReq.get(3));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in setMerchTxnRequest", "MerchantPayment.java", "MerchantPayment", t, Logger.CRITICAL, (String)merchTxnReq.get(3));
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in setMerchTxnRequest", "MerchantPayment.java", "MerchantPayment", t, Logger.CRITICAL, (String)merchTxnReq.get(3));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		return insertResult;
	}
	
	public int setMerchTxnResponse(ArrayList merchTxnRes)
	{  
		
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList			= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList	= new ArrayList<ArrayList<Integer>>();		
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer insQry								= new StringBuffer();
		StringBuffer updQry 							= new StringBuffer();
		int insertResult    							= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)merchTxnRes.get(18));

		try
		{
			updQry		= new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			updQry.append(" UPDATE merchantTransactionRequest	");
			updQry.append("	SET									");
			updQry.append("		processStatus = ?				");
			updQry.append(" WHERE								");
			updQry.append("		mtrId = ?						");
			
			params.add((String)merchTxnRes.get(23));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(0));
			paramTypes.add(0);

			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			insQry		= new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			insQry.append(" INSERT INTO merchantTransactionResponse(");
			insQry.append("		mtrId,								");//1	mtrId			
			insQry.append("		requestId,							");//2	requestId		
			insQry.append("		successFlag,						");//3	successFlag		
			insQry.append("		rgtn,								");//4	rgtn			
			insQry.append("		orderNo,							");//5	orderNo			
			insQry.append("		clientId,							");//6	clientId		
			insQry.append("		statusCode,							");//7	statusCode		
			insQry.append("		statusDescription,					");//8	statusDescription	
			insQry.append("		subStatusCode,						");//9	subStatusCode		
			insQry.append("		subStatusDescription,				");//10	subStatusDescription	
			insQry.append("		payAmount,							");//11	payAmount		
			insQry.append("		recvCountryCode,					");//12	recvCountryCode		
			insQry.append("		recvCurrencyCode,					");//13	recvCurrencyCode	
			insQry.append("		senderFirstName,					");//14	senderFirstName		
			insQry.append("		senderMiddleName,					");//15	senderMiddleName	
			insQry.append("		senderLastName,						");//16	senderLastName		
			insQry.append("		senderEmailId,						");//17	senderEmailId		
			insQry.append("		senderMobile,						");//18	senderMobile		
			insQry.append("		bookingDate,						");//19	bookingDate		
			insQry.append("		processingDate,						");//20	processingDate		
			insQry.append("		disbursementDate,					");//21	disbursementDate	
			insQry.append("		groupId, 							");//22	groupId			
			insQry.append("		userId,								");//23	userId			
			insQry.append("		loginId,							");//24	loginId			
			insQry.append("		responseType,						");//25	responseType		
			insQry.append("		postStatus,							");//26	postStatus		
			insQry.append("		createdDate,						");//27	createdDate		
			insQry.append("		postDate )							");//28	postDate		
			insQry.append("	VALUES (								");
			insQry.append("		?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?," + currentdatetime + "," + currentdatetime + "," + currentdatetime + ",?,?,?,?,?," + currentdatetime + "," + currentdatetime + ")	");

			params.add((String)merchTxnRes.get(0));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(1));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(2));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(3));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(4));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(5));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(6));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(7));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(8));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(9));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(10));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(11));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(12));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(13));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(14));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(15));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(16));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(17));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(18));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(19));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(19));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(21));
			paramTypes.add(0);
			params.add((String)merchTxnRes.get(22));
			paramTypes.add(0);

			quries.add(insQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)merchTxnRes.get(18));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in setMerchTxnResponse1", "MerchantPayment.java", "MerchantPayment", t, Logger.CRITICAL, (String)merchTxnRes.get(18));
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in setMerchTxnResponse2", "MerchantPayment.java", "MerchantPayment", t, Logger.CRITICAL, (String)merchTxnRes.get(18));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		return insertResult;
	}
	
	public int setMerchantAuditTrail(String reqData, String dataFormat, String webName, String ipAddress, String reason, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
	    int insertResult		        = -1;
	    String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try
		{
			insQry.append(" INSERT INTO MerchantRequestAuditTrail(	");
			insQry.append("		requestData,						");//1
			insQry.append("		dataFormat,							");//2
			insQry.append("		webName,							");//3
			insQry.append("		ipAddress,							");//4
			insQry.append("		reason,								");//5
			insQry.append("		createdDate )						");//6
			insQry.append("	VALUES (								");
			insQry.append("		?,?,?,?,?, " + currentdatetime + ")				");

			params.add(reqData.trim());
			paramTypes.add(0);
			params.add(dataFormat.trim());
			paramTypes.add(0);
			params.add(webName.trim());
			paramTypes.add(0);
			params.add(ipAddress.trim());
			paramTypes.add(0);
			params.add(reason.trim());
			paramTypes.add(0);

			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String [] { "REQUESTID" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, groupId, new String [] { "REQUESTID" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in setMerchantAuditTrail", "MerchantPayment.java", "MerchantPayment", t, Logger.CRITICAL, groupId);
				insertResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in setMerchantAuditTrail", "MerchantPayment.java", "MerchantPayment", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		return insertResult;
	}
	
	public int updateMerchantAuditTrail(int reqId, String reason, String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
	    int updateResult		        = -1;

		try
		{
			updQry.append(" UPDATE MerchantRequestAuditTrail	");
			updQry.append("	SET									");
			updQry.append("		reason = ?						");
			updQry.append("	WHERE 								");
			updQry.append("		requestId = ?					");

			params.add(reason.trim());
			paramTypes.add(0);
			params.add(reqId);
			paramTypes.add(1);

			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateMerchantAuditTrail", "MerchantPayment.java", "MerchantPayment", t, Logger.CRITICAL, groupId);
				updateResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateMerchantAuditTrail", "MerchantPayment.java", "MerchantPayment", t, Logger.CRITICAL, groupId);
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
	
	public ArrayList getMerchantPaymentDetails(ArrayList merchData)
	{
		ArrayList<Object> params	= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query		= new StringBuffer();
		ArrayList result		= new ArrayList();	
		String groupId = (String)merchData.get(0);

		query.append(" SELECT												 ");
		query.append("		a.rgtn,											 ");//0  
		query.append("		a.groupTransactionId,							 ");//1  
		query.append("		c.firstName,									 ");//2  
		query.append("		c.middleName,									 ");//3  
		query.append("		c.lastName ,									 ");//4  
		query.append("		a.sendCountryCode,								 ");//5  
		query.append("		a.sendCurrencyCode,								 ");//6  
		query.append("		a.sendAmount,									 ");//7  
		query.append("		a.recvCountryCode,								 ");//8  
		query.append("		a.recvCurrencyCode,								 ");//9  
		query.append("		a.recvAmount,									 ");//10 
		query.append("		b.statusCode,									 ");//11 
		query.append("		d.description,									 ");//12 
		query.append("		b.subStatusCode,								 ");//13 
		query.append("		e.description,									 ");//14 
		query.append("		c.emailId,										 ");//15
		query.append("		c.mobile,										 ");//16
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,a.bookingDate,120)",groupId) + ", 	");//17 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,b.amtArrivedDate,120)",groupId) + ",	");//18
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,b.payDate,120)",groupId) + ",			");//19
		query.append("		a.txnRefNo										 ");//20
		query.append(" FROM													 ");
		query.append("		Transactions a,									 ");
		query.append("		TransactionStatusDetails b LEFT JOIN SubStatus e ");
		query.append("			ON b.subStatusCode = e.subStatusCode,		 ");
		query.append("		Sender c,										 ");
		query.append("		Status d										 ");				
		query.append(" WHERE												 ");
		query.append(" 			a.rgtn = b.rgtn								 ");  
		query.append("   AND	d.statusCode  = b.statusCode				 ");  
		query.append("   AND	a.sendGroupId = c.groupId					 ");  
		query.append("   AND	a.sendUserId = c.userId						 ");  
		//query.append("   AND    a.sendLoginId = c.loginId					 ");  
		query.append("   AND    b.recordStatus 		= 'A'					 ");  
		query.append("   AND	a.recvRoleId		= 6  					 ");
		query.append("   AND	a.sendGroupId		= ?  					 ");
		query.append("   AND	a.rgtn				= ?						 ");  

		params.add((String)merchData.get(0));
		paramTypes.add(0);
		params.add((String)merchData.get(1));
		paramTypes.add(0);

		if(!((String)merchData.get(2)).equals(""))
		{
			query.append("   AND	a.groupTransactionId		= ?			 "); 
			
			params.add((String)merchData.get(2));
			paramTypes.add(0);
		}

		if(!((String)merchData.get(3)).equals(""))
		{
			query.append("   AND	a.recvUserId				= ?			 "); 
			
			params.add((String)merchData.get(3));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)merchData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMerchantPaymentDetails", "MerchantPayment.java", "MerchantPayment", t, Logger.CRITICAL, (String)merchData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getAgentReport(ArrayList agentDtls)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String groupId = (String)agentDtls.get(0);

		query.append(" SELECT											");
		query.append("		a.rgtn,										");//0  
		query.append("		a.sendLoginId,								");//1  
		query.append("		c.firstName,								");//2  
		query.append("		c.middleName,								");//3  
		query.append("		c.lastName ,								");//4  
		query.append("		a.sendCountryCode,							");//5  
		query.append("		a.sendCurrencyCode,							");//6  
		query.append("		a.sendAmount,								");//7

		query.append("		b.statusCode,								");//8 
		query.append("		d.description,								");//9 
		query.append("		b.subStatusCode,							");//10 
		query.append("		e.description,								");//11
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,b.amtArrivedDate,120)",groupId) + ",		");//12
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,b.payDate,120)",groupId) + ",				");//13

		query.append(" 		a.recvFirstName,							");//14
		query.append(" 		a.recvLastName,								");//15
		query.append(" 		a.recvNickName,								");//16
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,a.bookingDate,120)",groupId) + ",			");//17 
		query.append(" 		a.recvBankName,								");//18
		query.append(" 		a.recvMicr,									");//19
		query.append(" 		a.recvAccNumber,							");//20
		query.append(" 		CASE WHEN a.recvAccType='S' THEN 'Savings'	");
		query.append(" 		WHEN a.recvAccType='C' THEN 'Current'		");
		query.append(" 		ELSE a.recvAccType END,						");//21
		query.append("		a.recvCountryCode,							");//22  
		query.append("		a.recvCurrencyCode,							");//23  
		query.append("		a.recvAmount,								");//24 
		query.append(" 		a.conversionRate,							");//25
		query.append(" 		a.receiveModeCode,							");//26
		query.append(" 		b.payAmount,								");//27
		query.append(" 		b.conversionRateApplied,					");//28
		query.append(" 		a.txnRefNo									");//29
		query.append(" FROM												");
		query.append("		Transactions a,								");
		query.append("		TransactionStatusDetails b LEFT JOIN SubStatus e ");
		query.append("			ON b.subStatusCode = e.subStatusCode,		");
		query.append("		Sender c,					");
		query.append("		Status d					");		
		query.append(" WHERE							");
		query.append(" 			a.rgtn		  = b.rgtn			");  
		query.append("   AND	d.statusCode  = b.statusCode	");  
		query.append("   AND	a.sendGroupId = c.groupId		");  
		query.append("   AND	a.sendUserId = c.userId			");  
		//query.append("   AND    a.sendLoginId = c.loginId		");  
		query.append("   AND    b.recordStatus 		= 'A'		");  
		
		query.append("   AND	a.sendCountryCode	= ?			");  
		query.append("   AND	a.sendCurrencyCode	= ?			");  
		query.append("   AND	a.sendModeCode		= ?			");  
		query.append("   AND	a.programCode		= ?			");  
		query.append("   AND	a.recvCountryCode	= ?			");  
		query.append("   AND	a.recvCurrencyCode	= ?			");
		query.append("	 AND    a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " AND " + rgUtil.convertDateFormat("CONVERT(datetime,? + '  23:59',104)",groupId) + "");
		query.append("   AND	c.marketingRef	=   ?			");

		params.add((String)agentDtls.get(3));//send country
		paramTypes.add(0);
		params.add((String)agentDtls.get(4));//send currency code
		paramTypes.add(0);
		params.add((String)agentDtls.get(5));//send mode code
		paramTypes.add(0);
		params.add((String)agentDtls.get(6));//program code
		paramTypes.add(0);
		params.add((String)agentDtls.get(7));// recv country
		paramTypes.add(0);
		params.add((String)agentDtls.get(8));//recv currency code
		paramTypes.add(0);
		params.add((String)agentDtls.get(9)); //date from
		paramTypes.add(0);	
		params.add((String)agentDtls.get(10)); //date to
		paramTypes.add(0);
		params.add((String)agentDtls.get(13));//agent user key check with marketing ref of user
		paramTypes.add(0);

		if (!((String)agentDtls.get(11)).equals(""))	
		{
			if(((String)agentDtls.get(11)).equals("101"))
				query.append("   AND	b.statusCode	between 100 and 200		");

			if(((String)agentDtls.get(11)).equals("201"))
				query.append("   AND (	b.statusCode	between 201 and 202	or b.statusCode > 400) ");

			if(((String)agentDtls.get(11)).equals("203"))
				query.append("   AND	b.statusCode	between 203 and 204		");

			if(((String)agentDtls.get(11)).equals("301"))
				query.append("   AND	b.statusCode	between 301 and 400		");
		}

		if (!((String)agentDtls.get(12)).equals(""))	
		{
			query.append("   AND	a.rgtn				= ?			");  

			params.add((String)agentDtls.get(12));//rgtn
			paramTypes.add(0);
		}

		if (!((String)agentDtls.get(14)).equals(""))	
		{
			query.append("   AND	a.sendUserId				= ?			");  

			params.add((String)agentDtls.get(14));//sender login id
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)agentDtls.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgentReport", "MerchantPayment.java", "MerchantPayment", t, Logger.CRITICAL, (String)agentDtls.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
}
