/*
 * @(#)TransactionDisbursement.java	11-June-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;
/**
*  Class Name:			TransactionDisbursement

*  Class Description:	This class use to manage TransactionDisbursement details.

*  Methods List:   
  
    public ArrayList getDisbFileCheckerRecords(ArrayList txnInfo);
	
	public int updateDisbFileDownloadChecker(ArrayList txnData);
	
	public int getDisbFileGenerationQuery(ArrayList txnData);
	
	public ArrayList getTxnFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId);
	
	public ArrayList getDisbFileMakerRecords(ArrayList txnInfo);
	
	public int updateDisbFileDownloadMaker(ArrayList txnData);
	
	public ArrayList getDisbursementFilesList(ArrayList fileInfo);
	
	public ArrayList getDisbFileMakerRecordsList(ArrayList txnInfo);
	
	public int updateDisbFileDownload(ArrayList txnData);
	
	public int updateDisbStatusMaker(ArrayList txnData);
  
  						
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/.jsp

*  Version:				1.00, 11-June-2012

*  Author:				Shankar
*/

public class TransactionDisbursement implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public TransactionDisbursement(){

		repository = new SQLRepository();
	}
	
	public ArrayList getDisbFileCheckerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String groupId = (String)txnInfo.get(0);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");//5
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ", ");//10
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  //15
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		b.payAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		a.recvAccHolderName,				");//20
		query.append(" 		a.recvAccNumber,					");
		query.append(" 		a.recvAccType,						");
		query.append(" 		a.recvMicr,							");
		query.append(" 		a.recvBankName,						");
		query.append(" 		a.recvBankBranch,					");//25
		query.append(" 		a.recvBankCity,						");
		query.append(" 		a.recvBankState,					");
		query.append(" 		a.recvIsSameBank,					");
		query.append(" 		a.recvNearestLogisticCity,			");
		query.append(" 		b.statusCode, 						");//30
		query.append(" 		e.description,	 					");
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", "); //34
		query.append(" 		b.subStatusCode, 					");//35
		query.append(" 		f.userDescription, 					");//36
		query.append(" 		a.txnRefNo,		 					");//37
		query.append(" 		a.programCode,		 				");//38
		query.append(" 		a.enteredAmount,		 			");//39
		query.append(" 		a.totalFee	,	 					");//40
		query.append(" 		a.convSendAmount,		 			");//41
		query.append(" 		b.refundAmt	,	 					");//42
		query.append(" 		b.refundFee	,	 					");//43
		query.append(" 		b.totalRefundAmt		 			");//44
		query.append(" FROM 									");
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b  		");
		query.append(" 		LEFT JOIN SubStatus f ON b.subStatusCode = f.subStatusCode, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e,							");
		query.append(" 		GroupServices gs  					");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		query.append(" AND	a.sendGroupId = gs.groupId  		");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	a.payModeType1 <> 'GLOBALPAY'		");
		query.append(" AND	b.statusCode		= ? 			");
		query.append(" AND	b.recordStatus		= 'U'			");
		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.receiveModeCode	= ?				"); 
		query.append(" AND (gs.sameMakerChecker = 'Y' OR (gs.sameMakerChecker = 'N' and b.updatedBy <> ?))");//7
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		params.add((String)txnInfo.get(7));
		paramTypes.add(0);
	
		try
		{
			//Logger.log("getDisbFileCheckerRecords"+query + " \n params : " +params , "Disbursement.java", "Disbursement", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileCheckerRecords", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int updateDisbFileDownloadChecker(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer delQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		                     = -1;		
		int dataArrayStart				             = 9;
		int srNo						             = -1;
		String status					             = "";
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+7)
			{
				if("Y".equals((String)txnData.get(x+6)))
				{
					status		= (String)txnData.get(x+2);
		
					delQry		= new StringBuffer();
		
					delQry.append(" DELETE FROM  TransactionStatusDetails ");
					delQry.append("	WHERE 								");
					delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'U' )			");
					delQry.append("	AND	recordStatus		= 'A'		");
		
					quries.add(delQry.toString());
		
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
		
					Logger.log("Delete Unauthorised (accepted) : "+ delQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);
		
					updQry		= new StringBuffer();
		
					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		recordStatus		= 'A',		");
					updQry.append("		authorizedBy		= ? ,		");
					updQry.append("		authorizedDate		= " + currentdatetime + "	");
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");
		
					quries.add(updQry.toString());
		
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					//params.add((String)txnData.get(0));
					//paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
		
					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);
					
					//Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "Disbursement.java", "Disbursement", null, Logger.INFO);	
		
					if(x == dataArrayStart)
					{	
						Logger.log("Creating file number", "Disbursement.java", "Disbursement", null, Logger.INFO, (String)txnData.get(1));
						
						ArrayList dataAL = new ArrayList();
						dataAL.add((String)txnData.get(0));
						dataAL.add((String)txnData.get(1));
						dataAL.add((String)txnData.get(4));
						dataAL.add((String)txnData.get(5));
						dataAL.add((String)txnData.get(8)); //NEFT /ALL
		
						/*if(((String)txnData.get(x+2)).equals("202")) //Disbursement File Generated
						{
							dataAL.add("NEFT");
						}
						else
						{
							dataAL.add("NEFT");
						}*/
					
						srNo = getDisbFileGenerationQuery(dataAL);
						dataAL = null;
		
						//Logger.log("File number Generated srNo : " + srNo, "Disbursement.java", "Disbursement", null, Logger.INFO);
					}
					
					ArrayList txnFileGenerationDtlQuery = new ArrayList();
		
					txnFileGenerationDtlQuery = getTxnFileGenerationDetailQuery(srNo, (String)txnData.get(x), (String)txnData.get(x+3), (String)txnData.get(1));
		
					if(txnFileGenerationDtlQuery != null)
					{
					//	Logger.log("Transaction File Generated insert Query : "+ (String)txnFileGenerationDtlQuery.get(0) +  "  \n  params : "  + (ArrayList)txnFileGenerationDtlQuery.get(1) , "Disbursement.java", "Disbursement", null, Logger.INFO);
		
						quries.add((String)txnFileGenerationDtlQuery.get(0));
						paramsList.add((ArrayList)txnFileGenerationDtlQuery.get(1));
						paramTypesList.add((ArrayList)txnFileGenerationDtlQuery.get(2));
					}
					
					txnFileGenerationDtlQuery = null;				
				}		
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  TransactionStatusDetails ");
					delQry.append("	WHERE 								");
					delQry.append("		rgtn				= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'A' )			");
					delQry.append("	AND	recordStatus		= 'U'		");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("Delete Unauthorised (rejected) : "+ delQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);

				}
			}	

			try 
			{
				Logger.log("Disbursement Checker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Disbursement.java", "Disbursement", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateDisbFileDownloadChecker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}

			if(insertResult == -1)
			{
				int revertResult = -1;
				
				quries			= new ArrayList();
				paramsList      = new ArrayList<ArrayList<Object>>();
				paramTypesList	= new ArrayList<ArrayList<Integer>>();

				if(status.equals("202")) //Disbursement File Generated
				{						
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM DisbursementFileGeneration							");
					delQry.append(" WHERE srno IN (												    ");
					delQry.append(" 		SELECT a.srno										    ");
					delQry.append("			FROM DisbursementFileGeneration a						");		
					delQry.append(" 		LEFT OUTER JOIN DisbursementFileGenerationDtls b		");
					delQry.append(" 		ON a.srno = b.srno									    ");	
					delQry.append(" 		WHERE b.srno  IS null)								    ");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					paramsList.add(params);
					paramTypesList.add(paramTypes);	
					
					//Logger.log("Status Code 122 Exception Query : "+ delQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);

					try 
					{
						//Logger.log("Disbursement Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Disbursement.java", "Disbursement", null, Logger.INFO);

						revertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
					}
					catch (Throwable t) 
					{
						Logger.log("Error in updateDisbFileDownloadChecker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnData.get(1));
						revertResult = -1;
					}
				}			

			}
			else
			{
				insertResult = srNo;
				for(int x=dataArrayStart; x < txnData.size(); x = x+7)
				{
					//Send Mail and SMS
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)txnData.get(1)); //Group Id
					eh.setUserId((String)txnData.get(x+4));
					//eh.setLoginId((String)txnData.get(x+5));
					eh.setRgtn((String)txnData.get(x));

					//Disbursement File Generated
					eh.setEventName("MAIL_TXN_STATUS_"+(String)txnData.get(x+2));
					eh.raiseEvent();

					eh.setEventName("SMS_TXN_STATUS_"+(String)txnData.get(x+2));
					eh.raiseEvent();
					
					if(((String)txnData.get(x+2)).equals("202")) 
					{
						eh.setEventName("MAIL_TXN_STATUS_RECV_"+(String)txnData.get(x+2));
						eh.raiseEvent();

						eh.setEventName("SMS_TXN_STATUS_RECV_"+(String)txnData.get(x+2));
						eh.raiseEvent();
					}

				}	
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateDisbFileDownloadChecker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			delQry            = null;
			updQry            = null;
			quries	          = null;
			params            = null;
			paramTypes        = null;
			paramsList        = null;
			paramTypesList    = null;
		}

		return insertResult;
	}

	public int getDisbFileGenerationQuery(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		int fileNumber 					= 1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));

		query.append(" SELECT							");  
		query.append("		max(fileNumber)				"); 
		query.append(" FROM 							"); 
		query.append(" 		DisbursementFileGeneration	"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	countryCode			= ?		");
		query.append(" AND	currencyCode		= ?		");
		query.append(" AND	fileType			= ?		");
			
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add((String)txnData.get(4));
		paramTypes.add(0);

		try
		{			
			//Logger.log("getDisbFileGenerationQuery query : " + query +  "  \n params:  " + params, "Disbursement.java", "Disbursement", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileGenerationQuery ", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnData.get(1));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		if(result != null && result.size() > 0)
		{
			String [] temp	= (String [])result.get(0);

			if(temp[0] != null)
				fileNumber = Integer.parseInt("" + temp[0]) + 1;
			else
				fileNumber = 1;
		}

		params			= new ArrayList<Object>();
		paramTypes		= new ArrayList<Integer>();
		query 			= new StringBuffer();
		int intResult 	= -1;	

		query.append(" INSERT INTO DisbursementFileGeneration	");  
		query.append("		(groupId,					"); 
		query.append("		countryCode,				"); 
		query.append("		currencyCode,				"); 
		query.append("		fileNumber,					"); 
		query.append("		fileType,					"); 
		query.append("		createdBy,					"); 
		query.append("		createdUlId,				"); 
		query.append("		createdDate)				"); 
		query.append(" VALUES (							"); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,	 "); 
		query.append(" 		? ,  "); 
		query.append(" 		? ,  "); 
		query.append(" 		? ,  "); 
		query.append(" 		" + currentdatetime + ")	 "); 

		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add(""+fileNumber);
		paramTypes.add(0);
		params.add((String)txnData.get(4));
		paramTypes.add(0);
		params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
		paramTypes.add(0);
		params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
		paramTypes.add(0);
		
		try
		{
			//Logger.log("getDisbFileGenerationQuery query : " + query +  "  \n params:  " + params, "Disbursement.java", "Disbursement", null, Logger.INFO);
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
				intResult = repository.retrieveIdentityOracle(query, params, paramTypes, (String)txnData.get(1), new String [] { "SRNO" });
			else
				intResult = repository.retrieveIdentity(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileGenerationQuery", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnData.get(1));
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}	

		return intResult;
	}	


	public ArrayList getTxnFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId)
	{
		ArrayList queries 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		
		try
		{
			query.append(" INSERT INTO DisbursementFileGenerationDtls	");  
			query.append("		(srNo,		"); 
			query.append("		rgtn,		"); 
			query.append("		amount)		"); 
			query.append(" VALUES (			"); 
			query.append(" 		? ,	 "); 
			query.append(" 		? ,	 "); 
			query.append(" 		?)	 "); 

			queries.add(query.toString());

			params.add("" + srNo);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			params.add(amount);
			paramTypes.add(0);
			
			queries.add(params);
			queries.add(paramTypes);
			
			//Logger.log("getTxnFileGenerationDetailQuery query : " + query +  "  \n params:  " + params, "Disbursement.java", "Disbursement", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnFileGenerationDetailQuery", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}	

		return queries;
	}
	
	public ArrayList getDisbFileMakerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String groupId = (String)txnInfo.get(0);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");//5
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ", ");//10
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  //15
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		b.payAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		a.recvAccHolderName,				");//20
		query.append(" 		a.recvAccNumber,					");
		query.append(" 		a.recvAccType,						");
		query.append(" 		a.recvMicr,							");
		query.append(" 		a.recvBankName,						");
		query.append(" 		a.recvBankBranch,					");//25
		query.append(" 		a.recvBankCity,						");
		query.append(" 		a.recvBankState,					");
		query.append(" 		a.recvIsSameBank,					");
		query.append(" 		a.recvNearestLogisticCity,			");
		query.append(" 		b.statusCode, 						");//30
		query.append(" 		e.description,	 					");
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106) ",groupId) + "+ '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", "); //34
		query.append(" 		a.txnRefNo,							"); //35
		query.append(" 		a.programCode						"); //36
		query.append(" FROM 									");
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	((b.recordStatus  = 'A'				");
		query.append("			AND	b.statusCode  = ? )			");
		
		query.append("		 OR (b.recordStatus  = 'U' 			");
		query.append("		 AND (b.statusCode  = 202)) ) 		");			

		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.receiveModeCode	= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
			query.append("	AND b.authorizedDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104) ",groupId) + "and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		}
		
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");


		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		
		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
			params.add((String)txnInfo.get(7)); 
			paramTypes.add(0);	
			params.add((String)txnInfo.get(8)); 
			paramTypes.add(0);	
		}
		
		try
		{
			//Logger.log("getDisbFileMakerRecords"+query + " \n params : " +params , "Disbursement.java", "Disbursement", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileMakerRecords", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query 		= null;
		}

		return result;
	}
	
	public int updateDisbFileDownloadMaker(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		int dataArrayStart							 = 8;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+6)
			{
				Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "Disbursement.java", "Disbursement", null, Logger.INFO, (String)txnData.get(0));	
				
				if(((String)txnData.get(x+1)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  TransactionStatusDetails	");
					insQry.append("		(rgtn,							");
					insQry.append("		recordStatus,					");
					insQry.append("		statusCode,						");
					insQry.append("		subStatusCode,					");
					insQry.append("		amtArrived,						");
					insQry.append("		amtArrivedDate,					");
					insQry.append("		amtCalculated,					");
					insQry.append("		payAmount,						");
					insQry.append("		payDate,						");
					insQry.append("		conversionRate,					");
					insQry.append("		groupTxnSpread,					");
					insQry.append("		rgTxnSpread,					");
					insQry.append("		merchTxnSpread,					");
					insQry.append("		totalspread,					");
					insQry.append("		spreadFlatPercFlag,				");
					insQry.append("		conversionRateApplied,			");
					
					insQry.append("		txnSpread1,						");
					insQry.append("		txnSpread2,						");
					
					insQry.append("		serviceTaxAmt,					");
					insQry.append("		eduCessTaxAmt,					");
					insQry.append("		highEduCessTaxAmt,				");
					insQry.append("		statusRemarks,					");
					insQry.append("		mandateType,					");
					insQry.append("		updatedBy,						");
					insQry.append("		updatedDate,					");
					insQry.append("		authorizedBy,					");
					insQry.append("		authorizedDate)					");
					insQry.append("		SELECT 							");
					insQry.append("			  rgtn, 					");
					insQry.append("		      'U',						");
					insQry.append("		      ? ,						"); //status
					insQry.append("		      subStatusCode,			");
					insQry.append("		      amtArrived,				");
					insQry.append("		      amtArrivedDate,			");
					insQry.append("		      amtCalculated,			");
					insQry.append("		      payAmount,				");
					insQry.append("		      payDate,					");
					insQry.append("		      conversionRate,			");
					insQry.append("		      groupTxnSpread,			");
					insQry.append("		      rgTxnSpread,				");
					insQry.append("		      merchTxnSpread,			");
					insQry.append("		      totalspread,				");
					insQry.append("		      spreadflatPercFlag,		");
					insQry.append("		      conversionRateApplied,	");	
					
					insQry.append("			  txnSpread1,				");
					insQry.append("			  txnSpread2,				");
					
					insQry.append("		      serviceTaxAmt,			");
					insQry.append("		      eduCessTaxAmt,			");
					insQry.append("		      highEduCessTaxAmt,		");
					insQry.append("		      statusRemarks,			");
					insQry.append("		      mandateType,				");
					insQry.append("		      ? ,						"); //updatedBy
					insQry.append("		      " + currentdatetime + ",				");	
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate			");
					insQry.append("		FROM							");
					insQry.append("			  TransactionStatusDetails	");
					insQry.append("		WHERE							");		
			        insQry.append("			  rgtn			= ?			");
			        insQry.append("		AND	  recordStatus	= 'A'		");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("updateDisbFileDownloadMaker : "+ insQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusCode			= ? ,		");
					updQry.append("		updatedBy			= ? ,		");
					updQry.append("		updatedDate			= " + currentdatetime + "	");	
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("updateDisbFileDownloadMaker : "+ updQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);
				}
			}	

			try 
			{
				//Logger.log("Disbursement Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Disbursement.java", "Disbursement", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateDisbFileDownloadMaker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateDisbFileDownloadMaker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getDisbursementFilesList(ArrayList fileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		String groupId = (String)fileInfo.get(0);

		query.append(" SELECT									");
		query.append("		a.srNo,								");
		query.append("		a.countryCode,						");
		query.append("		a.currencyCode,						");
		query.append("		a.fileNumber,						");
		query.append("		a.fileType,							");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)",groupId) + ",");
		query.append("		COUNT(b.srNo) AS transactionCount,	");
		query.append("		SUM(b.amount) AS transactionAmount	");
		query.append(" FROM										");
		query.append(" 		DisbursementFileGeneration a,		");
		query.append(" 		DisbursementFileGenerationDtls b,	");
		query.append(" 		Transactions c						");
		query.append(" WHERE 									");
		query.append(" 		a.srNo			= b.srNo			");
		query.append(" AND	b.rgtn			= c.rgtn			");
		query.append(" AND	a.groupId		= ?					");
		query.append(" AND	a.countryCode	= ?					");
		query.append(" AND	a.currencyCode	= ?					");
		query.append(" AND	a.fileType		= ?					");
		
		if(!((String)fileInfo.get(7)).equals("") && !(((String)fileInfo.get(8)).equals("")))
		{
			query.append(" AND	c.sendCountryCode   = ?				");
			query.append(" AND	c.sendCurrencyCode  = ?				");
		}

		if(!((String)fileInfo.get(5)).equals("")  && !(((String)fileInfo.get(6)).equals("")))
		{
			//query.append(" AND	a.createdDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',113) ") + "and " + rgUtil.convertDateFormat("CONVERT(VARCHAR, ? + ' 23:59',113)") + "	 ");
			query.append(" AND	a.createdDate between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	");
		}

		query.append(" Group by									");
		query.append("		a.srNo, a.countryCode,				");
		query.append("		a.currencyCode, a.fileNumber,		");	
		query.append("		a.fileType, a.createdDate			");

		params.add((String)fileInfo.get(0));
		paramTypes.add(0);
		params.add((String)fileInfo.get(1));
		paramTypes.add(0);
		params.add((String)fileInfo.get(2));
		paramTypes.add(0);
		params.add((String)fileInfo.get(4));
		paramTypes.add(0);

		if(!((String)fileInfo.get(7)).equals("") && !(((String)fileInfo.get(8)).equals("")))
		{
			params.add((String)fileInfo.get(7));
			paramTypes.add(0);
			params.add((String)fileInfo.get(8));
			paramTypes.add(0);
		}

		if(!((String)fileInfo.get(5)).equals("")  && !(((String)fileInfo.get(6)).equals("")))
		{
			params.add((String)fileInfo.get(5));
			paramTypes.add(0);
			params.add((String)fileInfo.get(6));
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getDisbursementFilesList query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbursementFilesList", "Bank.java", "Bank", t, Logger.CRITICAL, (String)fileInfo.get(0));
		}

		return result;
	}
	
	public ArrayList getDisbursementFilesListWithReturn(ArrayList fileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String groupId =  (String)fileInfo.get(0);

		query.append(" SELECT									");
		query.append("		a.srNo,								");//0
		query.append("		a.countryCode,						");//1
		query.append("		a.currencyCode,						");//2
		query.append("		a.fileNumber,						");//3
		query.append("		a.fileType,							");//4
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)",groupId) + ",");//5
		query.append("		COUNT(b.srNo) AS transactionCount,	");//6
		query.append("		SUM(b.amount) AS transactionAmount,	");//7
		query.append("		COUNT(c.rgtn) as RGTNCount,			");//8
		query.append("		d.sendCountryCode,					");//9
		query.append("		d.sendCurrencyCode,					");//10
		query.append("		e.fileStatus,						");//11
		query.append("		e.ftpFileId,						");//12
		query.append("		e.ackFileName						");//13
		query.append(" FROM										");
		query.append(" 		DisbursementFileGeneration a		");
		query.append(" 		LEFT JOIN FTPFileDetails e ON a.srNo = e.srNo AND a.groupId = e.groupId AND e.batchType = 'DISB',		");
		query.append(" 		DisbursementFileGenerationDtls b	");
		query.append(" 		LEFT Join (							");			
		query.append(" 			SELECT rgtn,  COUNT(rgtn) RGTNCount FROM DisbursementFileGenerationDtls "); 
		query.append(" 			GROUP BY rgtn HAVING COUNT(rgtn) > 1	");
		query.append(" 			) c ON c.rgtn = b.rgtn,			");
		query.append(" 		Transactions d  		 			");
		query.append(" WHERE 									");
		query.append(" 		a.srNo			= b.srNo			");
		query.append(" AND	b.rgtn          = d.rgtn			");
		query.append(" AND	a.groupId		= ?					");
		query.append(" AND	a.countryCode	= ?					");
		query.append(" AND	a.currencyCode	= ?					");
		query.append(" AND	a.fileType		= ?					");

		if(!((String)fileInfo.get(7)).equals("") && !(((String)fileInfo.get(8)).equals("")))
		{
			query.append(" AND	d.sendCountryCode   = ?				");
			query.append(" AND	d.sendCurrencyCode  = ?				");
		}

		if(!((String)fileInfo.get(5)).equals("") && !(((String)fileInfo.get(6)).equals("")))
		{
			//query.append(" AND	a.createdDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',113) ") + "and " + rgUtil.convertDateFormat("CONVERT(VARCHAR, ? + ' 23:59',113)") + "	 ");				
			query.append(" AND	a.createdDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	 ");					
		}

		query.append(" Group by									");
		query.append("		a.srNo, a.countryCode,				");
		query.append("		a.currencyCode, a.fileNumber,		");	
		query.append("		a.fileType, a.createdDate,			");
		query.append("		d.sendCountryCode,					");
		query.append("		d.sendCurrencyCode,					");
		query.append("		e.fileStatus,						");
		query.append("		e.createdDate,						");
		query.append("		e.ftpFileId,						");
		query.append("		e.ackFileName						");
		query.append(" ORDER BY a.srNo asc, e.createdDate desc	");

		params.add((String)fileInfo.get(0));
		paramTypes.add(0);
		params.add((String)fileInfo.get(1));
		paramTypes.add(0);
		params.add((String)fileInfo.get(2));
		paramTypes.add(0);
		params.add((String)fileInfo.get(4));
		paramTypes.add(0);

		if(!((String)fileInfo.get(7)).equals("") && !(((String)fileInfo.get(8)).equals("")))
		{
			params.add((String)fileInfo.get(7));
			paramTypes.add(0);
			params.add((String)fileInfo.get(8));
			paramTypes.add(0);
		}

		if(!((String)fileInfo.get(5)).equals("") && !(((String)fileInfo.get(6)).equals("")))
		{
			params.add((String)fileInfo.get(5));
			paramTypes.add(0);
			params.add((String)fileInfo.get(6));
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getDisbursementFilesList query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbursementFilesList", "TransactionDisbursement.java", "TransactionDisbursement", t, Logger.CRITICAL, (String)fileInfo.get(0));
		}

		return result;
	}

	public ArrayList getDisbursementFilesListWithBenefits(ArrayList fileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String groupId = (String)fileInfo.get(0);

		query.append(" SELECT									");
		query.append("		a.srNo,								");
		query.append("		a.countryCode,						");
		query.append("		a.currencyCode,						");
		query.append("		a.fileNumber,						");
		query.append("		a.fileType,							");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)",groupId) + ",");
		query.append("		COUNT(c.rgtn) AS transactionCount,	");
		query.append("		SUM(c.amount) AS transactionAmount,	");
		query.append("		d.sendCountryCode,					");//8
		query.append("		d.sendCurrencyCode					");//9
		query.append(" FROM										");
		query.append(" 		DisbursementFileGeneration a,		");
		query.append(" 		DisbursementFileGenerationDtls b,	");
		query.append(" 		Transactions d,						");
		query.append(" 		(SELECT rgtn, SUM(value) AS amount FROM PromoBenefits WHERE promoType ='ER' AND isActive in ('Y','P','R') GROUP BY rgtn) c ");
		query.append(" WHERE 									");
		query.append(" 		a.srNo			= b.srNo			");
		query.append(" AND	b.rgtn			= c.rgtn			");
		query.append(" AND	b.rgtn          = d.rgtn			");
		query.append(" AND	a.groupId		= ?					");
		query.append(" AND	a.countryCode	= ?					");
		query.append(" AND	a.currencyCode	= ?					");
		query.append(" AND	a.fileType		= ?					");	

		if(!((String)fileInfo.get(7)).equals("") && !(((String)fileInfo.get(8)).equals("")))
		{
			query.append(" AND	d.sendCountryCode   = ?				");
			query.append(" AND	d.sendCurrencyCode  = ?				");
		}

		if(!((String)fileInfo.get(5)).equals("") && !(((String)fileInfo.get(6)).equals("")))
		{
			//query.append(" AND	a.createdDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',113)") + " and " + rgUtil.convertDateFormat("CONVERT(VARCHAR, ? + ' 23:59',113)") + "	 ");				
			query.append(" AND	a.createdDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104) ",groupId) + "and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	 ");					
		}

		query.append(" Group by									");
		query.append("		a.srNo, a.countryCode,				");
		query.append("		a.currencyCode, a.fileNumber,		");	
		query.append("		a.fileType, a.createdDate,			");
		query.append("		d.sendCountryCode,					");
		query.append("		d.sendCurrencyCode					");

		params.add((String)fileInfo.get(0));
		paramTypes.add(0);
		params.add((String)fileInfo.get(1));
		paramTypes.add(0);
		params.add((String)fileInfo.get(2));
		paramTypes.add(0);
		params.add((String)fileInfo.get(4));
		paramTypes.add(0);

		if(!((String)fileInfo.get(7)).equals("") && !(((String)fileInfo.get(8)).equals("")))
		{
			params.add((String)fileInfo.get(7));
			paramTypes.add(0);
			params.add((String)fileInfo.get(8));
			paramTypes.add(0);
		}

		if(!((String)fileInfo.get(5)).equals("") && !(((String)fileInfo.get(6)).equals("")))
		{
			params.add((String)fileInfo.get(5));
			paramTypes.add(0);
			params.add((String)fileInfo.get(6));
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getDisbursementFilesListWithBenefits query : "+query + " \n params : " +params , "Bank.java", "Bank", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbursementFilesListWithBenefits", "TransactionDisbursement.java", "TransactionDisbursement", t, Logger.CRITICAL, (String)fileInfo.get(0));
		}

		return result;
	}
	
	public int updateAmtDeliveredChecker(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		StringBuffer updQry		        			 = new StringBuffer();
		StringBuffer delQry		        			 = new StringBuffer();
		ArrayList<Object> params					 = null;
		ArrayList<Integer> paramTypes				 = null;
		int insertResult		                     = -1;
		int dataArrayStart				             = 8;
		int srNo						             = -1;
		String status					             = "";
		String recvNickName				             = "";
		String programCode				             = "";

		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+11)
			{
				if("N".equals((String)txnData.get(x+8)))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM TransactionStatusDetails ");
					delQry.append("	WHERE						");
					delQry.append("		rgtn	= (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'A' )	");
					delQry.append("	AND	recordStatus	= 'U'	");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusRemarks		= ? 		");
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add("CHECKER_REJ_REMARKS~"+(String)txnData.get(x+9));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete Unauthorised (Reject Record ): "+ delQry.toString() +  "  \n  params : "  + params , "groupDisbStatusUpdateCheckerAction.java", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
				}
				else
				{
					status		= (String)txnData.get(x+2);
					recvNickName= (String)txnData.get(x+6);
					
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM TransactionStatusDetails ");
					delQry.append("	WHERE						");
					delQry.append("		rgtn = (SELECT rgtn FROM TransactionStatusDetails WHERE rgtn  =  ?  AND recordStatus  = 'U' )	");
					delQry.append("	AND	recordStatus	= 'A'	");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete Unauthorised ( accept  record ): "+ delQry.toString() +  "  \n  params : "  + params , "groupDisbStatusUpdateCheckerAction.java", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET ");
					updQry.append("		recordStatus		= 'A',		");
					updQry.append("		authorizedBy		= ? ,		");
					updQry.append("		authorizedDate		= GETDATE()	");
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");
					updQry.append("	AND	recordStatus		= 'U'		");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					//params.add((String)txnData.get(0));
					//paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					
					if(!"303".equals(status))
					{
						updQry		= new StringBuffer();
						
						updQry.append("	UPDATE PromoBenefits SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = GETDATE() WHERE rgtn = ? ");
						
						quries.add(updQry.toString());
			
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add("-33");
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
			
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					
						// Loylty Points Remove
						
						updQry	= new StringBuffer();
						
						updQry.append("	UPDATE TxnLoyaltyDtls SET isActive = 'N', updatedBy = ?, updatedUlId = ?, updatedDate = GETDATE() WHERE rgtn = ? ");
						
						quries.add(updQry.toString());
			
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add("-33");
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
			
						paramsList.add(params);
						paramTypesList.add(paramTypes);
					
						// Transaction Limit Reset
						if(!status.equals("301"))
						{
							String amtArrivedDate = getTxnDate((String)txnData.get(1), (String)txnData.get(x));
							
							boolean isTodayDate = true,isSameWeekDate = true,isSameMonthDate = true,isSameQuarterDate = true,isSameHalfQuarterDate = true,isSameAnnualYearDate = true;
							
							if(!"".equals(amtArrivedDate))
							{
								isTodayDate = RGUtil.isTodayDate(amtArrivedDate, "dd-MM-yyyy");
								isSameWeekDate = RGUtil.isSameWeekDate(amtArrivedDate, "dd-MM-yyyy");	
								isSameMonthDate = RGUtil.isSameMonthDate(amtArrivedDate, "dd-MM-yyyy");
								isSameQuarterDate = RGUtil.isSameQuarterDate(amtArrivedDate, "dd-MM-yyyy");
								isSameHalfQuarterDate = RGUtil.isSameHalfQuarterDate(amtArrivedDate, "dd-MM-yyyy","Y");
								isSameAnnualYearDate = RGUtil.isSameAnnualYearDate(amtArrivedDate, "dd-MM-yyyy","Y");
							}
							String payAmount = ((String)txnData.get(x+3));
							updQry		= new StringBuffer();
			
							updQry.append(" UPDATE SenderTransactionDetails SET		");
							
							if(isTodayDate)
							{
								updQry.append(" txnAmtDailyLimit = txnAmtDailyLimit - "+ payAmount +", ");
								updQry.append("	dailyTxnNoLimit	= dailyTxnNoLimit - 1,");
							}
							if(isSameWeekDate)
							{
								updQry.append(" txnAmtWeeklyLimit = txnAmtWeeklyLimit		- "+ payAmount +",	");
								updQry.append(" weeklyTxnNoLimit = weeklyTxnNoLimit - 1, ");
							}
							if(isSameMonthDate)
							{
								updQry.append(" txnAmtMonthlyLimit = txnAmtMonthlyLimit	- "+ payAmount +",	");
								updQry.append(" monthlyTxnNoLimit = monthlyTxnNoLimit		- 1, ");
							}
							if(isSameQuarterDate)
							{
								updQry.append(" txnAmtQuarterlyLimit = txnAmtQuarterlyLimit	- "+ payAmount +",	");
								updQry.append(" quarterlyTxnNoLimit = quarterlyTxnNoLimit	- 1, ");
							}
							if(isSameHalfQuarterDate)
							{
								updQry.append(" txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit - "+ payAmount +",	");
								updQry.append(" halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	- 1, ");
							}
							if(isSameAnnualYearDate)
							{
								updQry.append(" 	txnAmtAnnualLimit = txnAmtAnnualLimit - "+ payAmount +", ");
								updQry.append(" 	annualTxnNoLimit = annualTxnNoLimit	- 1,	");	
							}
							
							updQry.append(" 	pendingAmt = pendingAmt - "+ payAmount +",	");
							updQry.append(" 	pendingTxns = pendingTxns - 1 "); 	
							updQry.append(" WHERE									");
							updQry.append("		groupId				= ?				"); 
							updQry.append(" AND	userId				= ?				"); 
							updQry.append(" AND	roleId				= ?				");
							updQry.append(" AND	sendCountryCode		= ?				");
							updQry.append(" AND	sendCurrencyCode	= ?				");
							updQry.append(" AND	recvCountryCode		= ?				");
							updQry.append(" AND	recvCurrencyCode	= ?				");
							updQry.append(" AND	sendModeCode		= ?				");
							updQry.append(" AND	programCode			= ?				");
							updQry.append(" AND	pendingTxns > 0						");
			
							quries.add(updQry.toString());
			
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
			
							params.add((String)txnData.get(1)); //Group Id
							paramTypes.add(0);
							params.add((String)txnData.get(x+4));  //sendUserId
							paramTypes.add(0);
							params.add("2");  //sendRoleId
							paramTypes.add(0);
							params.add((String)txnData.get(2)); //sendCountryCode
							paramTypes.add(0);
							params.add((String)txnData.get(3)); //sendCurrencyCode
							paramTypes.add(0);
							params.add((String)txnData.get(4)); //recvCountryCode
							paramTypes.add(0);
							params.add((String)txnData.get(5)); //recvCurrencyCode
							paramTypes.add(0);
							params.add((String)txnData.get(x+10)); //sendModeCode
							paramTypes.add(0);
							params.add((String)txnData.get(x+7)); //programCode
							paramTypes.add(0);
			
							paramsList.add(params);
							paramTypesList.add(paramTypes);
						}
					}

					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
					
					//Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "groupDisbStatusUpdateCheckerAction.java", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
				}
			}

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
				Logger.log("groupDisbStatusUpdateCheckerAction Checker Final Queries : " + quries + "\n paramsList : " + paramsList + "\n insertResult : " + insertResult, "groupDisbStatusUpdateCheckerAction.java", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
			}
			catch(Throwable t) 
			{
				Logger.log("Error in updateDisbFileDownloadChecker", "groupDisbStatusUpdateCheckerAction.java", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
				insertResult = -1;
			}

			if(insertResult != -1)
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+11)
				{
					status		= (String)txnData.get(x+2);
					recvNickName= (String)txnData.get(x+6);
					programCode = (String)txnData.get(x+7);
					
					if(!programCode.equals("FERINST"))
					{
						//Send Transaction Booked Mail and SMS
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)txnData.get(1)); //Group Id
						eh.setUserId((String)txnData.get(x+4));
						eh.setLoginId((String)txnData.get(x+5));
						eh.setRgtn((String)txnData.get(x));

						if("RXM".equals((String)txnData.get(1) == null ? "" : (String)txnData.get(1)))
							eh.setEventName((String)txnData.get(2)+"_"+(String)txnData.get(4)+"_MAIL_TXN_STATUS_"+status);
						else
							eh.setEventName("MAIL_TXN_STATUS_"+status);
						
						eh.raiseEvent();

						if("RXM".equals((String)txnData.get(1) == null ? "" : (String)txnData.get(1)))
							eh.setEventName((String)txnData.get(2)+"_"+(String)txnData.get(4)+"_SMS_TXN_STATUS_"+status);
						else
							eh.setEventName("SMS_TXN_STATUS_"+status);
						
						eh.raiseEvent();

						if(status.equals("203") || status.equals("204") || status.equals("403") || status.equals("404")) //Amount Delivered for DC and DD
						{
							if(recvNickName.equalsIgnoreCase("JustRechargeIt")) 
							{
								eh.setEventName("MAIL_MERCH_TXN_STATUS_203");
								eh.raiseEvent();
							}
							else
							{
								if("RXM".equals((String)txnData.get(1) == null ? "" : (String)txnData.get(1)))
									eh.setEventName((String)txnData.get(2)+"_"+(String)txnData.get(4)+"_MAIL_TXN_STATUS_RECV_"+status);
								else
									eh.setEventName("MAIL_TXN_STATUS_RECV_"+status);
								
								eh.raiseEvent();

								if("RXM".equals((String)txnData.get(1) == null ? "" : (String)txnData.get(1)))
									eh.setEventName((String)txnData.get(2)+"_"+(String)txnData.get(4)+"_SMS_TXN_STATUS_RECV_"+status);
								else
								eh.setEventName("SMS_TXN_STATUS_RECV_"+status);
								
								eh.raiseEvent();
							}
						}			
					}
					if(programCode.equals("FERINST") && "XR".equals(((String)txnData.get(1))))
					{
						//Send Transaction Booked Mail and SMS
						EventHandler eh = new EventHandler();
						
						eh.setGroupId((String)txnData.get(1)); //Group Id
						eh.setUserId((String)txnData.get(x+4));
						eh.setLoginId((String)txnData.get(x+5));
						eh.setRgtn((String)txnData.get(x));

						eh.setEventName("MAIL_TXN_STATUS_"+status);
						eh.raiseEvent();
					}
					else
					{
						Logger.log("FERINST txn - no mail : " + (String)txnData.get(x), "groupDisbStatusUpdateCheckerAction.java", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
					}
					
					if(status.equals("203") && "XR".equals(((String)txnData.get(1))))
					{
						ArrayList txnRefData = new ArrayList();

						txnRefData.add("SYSTEM");//0
						txnRefData.add("XR");//1
						txnRefData.add("GB");//2
						txnRefData.add("GBP");//3
						txnRefData.add("CIP");//4
						txnRefData.add("IN");//5
						txnRefData.add("INR");//6
						txnRefData.add("152");//7
						txnRefData.add((String)txnData.get(x));//8 rgtn
						txnRefData.add("A");//9
						txnRefData.add("201");//10
						txnRefData.add("100");//11 Amount
						txnRefData.add((String)txnData.get(x+4));//12 userId 
						txnRefData.add((String)txnData.get(x+5));//13 loginId
						txnRefData.add("2");//14

						try
						{
							int insertRefResult = updateRAFStatus(txnRefData);
							
							Logger.log("\n insertRefResult : " + insertRefResult + "\n rgtn : " + (String)txnData.get(x), "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
						}
						catch(Throwable t)
						{
							Logger.log("Error in updateRAFStatus rgtn : " + (String)txnData.get(x), "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
						}
					}
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateDisbFileDownloadChecker", "groupDisbStatusUpdateCheckerAction.java", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			delQry            = null;
			updQry            = null;
			quries	          = null;
			params            = null;
			paramTypes        = null;
			paramsList        = null;
			paramTypesList    = null;
		}

		return insertResult;
	}


	public ArrayList getDisbStatusUpdateMakerRecords(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String groupId = (String)txnInfo.get(0);

		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");//5
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ", ");//10
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  //15
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		b.payAmount,						"); 
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		a.recvAccHolderName,				");//20
		query.append(" 		a.recvAccNumber,					");
		query.append(" 		a.recvAccType,						");
		query.append(" 		a.recvMicr,							");
		query.append(" 		a.recvBankName,						");
		query.append(" 		a.recvBankBranch,					");//25
		query.append(" 		a.recvBankCity,						");
		query.append(" 		a.recvBankState,					");
		query.append(" 		a.recvIsSameBank,					");
		query.append(" 		a.recvNearestLogisticCity,			");
		query.append(" 		b.statusCode, 						");//30
		query.append(" 		e.description,	 					");
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106) ",groupId) + "+ '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ", "); //34
		query.append(" 		b.subStatusCode, 					");//35	
		query.append(" 		a.txnRefNo		 					");//36
		query.append(" FROM 									");
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
		query.append(" AND	a.sendUserId = d.userId				");
		//query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	((b.recordStatus  = 'A'				");
		query.append("			AND	b.statusCode  = ? )			");
		query.append("		 OR (b.recordStatus  = 'U' 			");

		if(((String)txnInfo.get(5)).equals("DD"))
		{
			query.append("		 AND (b.statusCode  = 204 OR b.statusCode  = 404)) ) 		");			
		}
		else
		{
			query.append("		 AND (b.statusCode  = 203 OR b.statusCode  = 403)) ) 		");
		}


		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				");  
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.receiveModeCode	= ?				"); 
		query.append(" AND	a.sendRoleId IN						");
		query.append("			(SELECT roleId FROM role_mst	");
		query.append("			WHERE roleType = 'SEND')		");
		
		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
			query.append("	AND b.authorizedDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		}
		
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus");

		params.add((String)txnInfo.get(6));
		paramTypes.add(0);
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		
		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
			params.add((String)txnInfo.get(7)); 
			paramTypes.add(0);	
			params.add((String)txnInfo.get(8)); 
			paramTypes.add(0);	
		}
		
		try
		{
			//Logger.log("getDisbStatusUpdateMakerRecords"+query + " \n params : " +params , "Disbursement.java", "Disbursement", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbStatusUpdateMakerRecords", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getDisbFileMakerRecordsList(ArrayList txnInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String groupId = (String)txnInfo.get(0);

		query.append(" SELECT									");	//0					
		query.append("		a.rgtn,								");
		query.append("		a.sendGroupId,						");
		query.append("		a.sendUserId,						");
		query.append("		a.sendLoginId,						");
		query.append("		d.firstName,						");//5
		query.append("		d.middleName,						");
		query.append("		d.lastName, 						");
		query.append("		a.sendCountryCode,					");
		query.append("		a.sendCurrencyCode,					");
		query.append("		a.sendAmount, 						");//10
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + " + '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), a.bookingDate, 114)",groupId) + ",  ");
		query.append("		a.recvNickName,						");
		query.append("		a.recvFirstName,					");
		query.append("		a.recvMiddleName,					");
		query.append("		a.recvLastName, 					");
		query.append("		a.recvCountryCode,  				");//15
		query.append("		a.recvCurrencyCode,					");
		query.append("		a.recvAmount,						");
		query.append("		b.payAmount,						");
		query.append("		a.receiveModeCode,					");
		query.append("		a.recvAccHolderName,				");//20
		query.append("		a.recvAccNumber,					");
		query.append("		a.recvAccType,						");
		query.append("		a.recvMicr,							");
		query.append("		a.recvBankName,						");
		query.append("		a.recvBankBranch,					");//25
		query.append("		a.recvBankCity,						");
		query.append("		a.recvBankState,					");
		query.append("		a.recvIsSameBank,					");
		query.append("		a.recvNearestLogisticCity,			");
		query.append("		b.statusCode, 						");//30
		query.append("		e.description,	 					");
		query.append("		b.recordStatus,						");	
		query.append("		b.amtArrived,	 					"); 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate, 106) ",groupId) + "+ '@' + " + rgUtil.convertDateFormat("CONVERT(VARCHAR(5), b.amtArrivedDate, 114)",groupId) + ",	"); 
		query.append("		c.serviceProvider,					"); 
		query.append("		c.traceNo,							"); //36
		query.append("		c.remark,							"); //37
		query.append("		a.txnRefNo							"); //38
		query.append(" FROM 									"); 
		query.append("		Transactions a, 					"); 
		query.append("		TransactionStatusDetails b			"); 
		query.append("		LEFT JOIN (SELECT rgtn,serviceProvider,traceNo,remark FROM TransactionDisbursmentDetails) c	"); 
		query.append("		ON b.rgtn = c.rgtn , 				");//40 
		query.append("		Sender d,							"); 
		query.append("		Status e 							"); 
		query.append(" WHERE 									"); 
		query.append("		a.rgtn = b.rgtn 					"); 
		query.append(" AND	a.sendGroupId = d.groupId			"); 
		query.append(" AND	a.sendUserId = d.userId				"); 
		//query.append(" AND	a.sendLoginId  = d.loginId			"); 
		query.append(" AND	b.statusCode = e.statusCode			"); 
		query.append(" AND b.recordStatus  = 'A' 				"); 
		query.append(" AND b.statusCode  = 202 					");
		query.append(" AND	a.sendGroupId		= ?				"); 
		query.append(" AND	a.sendCountryCode	= ?				"); 
		query.append(" AND	a.sendCurrencyCode	= ?				"); 
		query.append(" AND	a.recvCountryCode	= ?				"); 
		query.append(" AND	a.recvCurrencyCode	= ?				"); 
		query.append(" AND	a.receiveModeCode	= ?				"); 
		query.append(" AND	a.sendRoleId IN						"); 
		query.append(" 		(SELECT roleId FROM role_mst		"); 
		query.append(" 		WHERE roleType = 'SEND')			");
		
		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
			query.append("	AND b.authorizedDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104) ",groupId) + "and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");
		}
		
		query.append(" ORDER BY a.bookingDate DESC, a.rgtn, b.recordStatus	"); //65


		
		params.add((String)txnInfo.get(0));
		paramTypes.add(0);
		params.add((String)txnInfo.get(1));
		paramTypes.add(0);
		params.add((String)txnInfo.get(2));
		paramTypes.add(0);
		params.add((String)txnInfo.get(3));
		paramTypes.add(0);
		params.add((String)txnInfo.get(4));
		paramTypes.add(0);
		params.add((String)txnInfo.get(5));
		paramTypes.add(0);
		
		if((!((String)txnInfo.get(7)).equals("")) && (!((String)txnInfo.get(8)).equals("")))
		{
			params.add((String)txnInfo.get(7)); 
			paramTypes.add(0);	
			params.add((String)txnInfo.get(8)); 
			paramTypes.add(0);	
		}
		
		try
		{
			//Logger.log("getDisbFileMakerRecordsList"+query + " \n params : " +params , "Disbursement.java", "Disbursement", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileMakerRecordsList", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnInfo.get(0));
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query 		= null;
		}

		return result;
	}
	
	public int updateDisbFileDownload(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;	
		
		String groupId = "";
		if(txnData.size() > 0)
		{
			int index = txnData.size()-1;
			groupId = (String)txnData.get(index);
		}
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			for(int x=1; x < txnData.size()-1; x = x+5)
			{
				int result = checkDisbFileExits((String)txnData.get(x), groupId);

				if (result != -9)
				{
					insQry		                     = new StringBuffer();

					insQry.append(" INSERT INTO TransactionDisbursmentDetails (	");
					insQry.append("		rgtn,									");
					insQry.append("		serviceProvider,						");
					insQry.append("		traceNo,			 					");
					insQry.append("		remark,			 						");
					insQry.append("		createdBy,								");
					insQry.append("		createdDate)VALUES (					");
					insQry.append("     ? , ? , ? , ? , ? , " + currentdatetime + ")          ");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					params.add((String)txnData.get(x));//rgtn 
					paramTypes.add(0);
					params.add((String)txnData.get(x+1));//serviceProvider
					paramTypes.add(0);
					params.add((String)txnData.get(x+2));//traceNo
					paramTypes.add(0);
					params.add((String)txnData.get(x+3));//remark
					paramTypes.add(0);
					params.add((String)txnData.get(0));//createdBy
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);					
				}
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE	TransactionDisbursmentDetails  SET		");
					updQry.append("		serviceProvider		= ?,	"); 
					updQry.append("		traceNo				= ?,	"); 
					updQry.append("		remark				= ?		"); 
					updQry.append(" WHERE	rgtn			= ?		"); 

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					 					
					params.add(((String)txnData.get(x+1)));//serviceProvider
					paramTypes.add(0);
					params.add(((String)txnData.get(x+2)));//traceNo
					paramTypes.add(0);
					params.add(((String)txnData.get(x+3)));//remark
					paramTypes.add(0);
					params.add(((String)txnData.get(x)));//rgtn
					paramTypes.add(0);

					paramsList.add(params);
					paramTypesList.add(paramTypes);					

				}
			}			
			try 
			{				
				//Logger.log("groupDisbFileDownloadMaker paramsList : " + paramsList +  " paramTypesList :  " +  paramTypesList + " quries : " + quries , "DisFileDownloadMaker.java", "DisFileDownloadMaker", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);	
			}
			catch(Throwable t)
			{
				Logger.log("Error in groupDisbFileDownloadMaker", "DisFileDownloadMaker.java", "DisFileDownloadMaker", t, Logger.CRITICAL, groupId);
				insertResult = -1;
			}				
		}
		catch(Throwable t)
		{
			Logger.log("Error in groupDisbFileDownloadMaker", "DisFileDownloadMaker.java", "DisFileDownloadMaker", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;			
		}

		return insertResult;
	} 
			
		public int checkDisbFileExits(String rgtn, String groupId)
		{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			ArrayList recordData			= new ArrayList();
			int result                      = 1;

			StringBuffer selectRecordQry = new StringBuffer("SELECT rgtn FROM TransactionDisbursmentDetails WHERE rgtn =  ? ");

			params.add(rgtn);
			paramTypes.add(0);
		
			try
			{
				recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes, groupId);	
				
				if(recordData != null && recordData.size() > 0)
				{	
					result = -9;
				}

			}
			catch(Throwable t)
			{
				recordData = null;
			}
			finally
			{
				params     = null;
				paramTypes = null;	
			}
			
			return result;
		}
		
		public int updateDisbStatusMaker(ArrayList txnData)
		{  
			ArrayList quries	                         = new ArrayList();
			ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
			ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
			ArrayList<Object> params		             = null;
			ArrayList<Integer> paramTypes	             = null;
			StringBuffer updQry		                     = new StringBuffer();
			StringBuffer insQry		                     = new StringBuffer();
			int dataArrayStart							 = 8;
			int insertResult		                     = -1;	
			String currentdatetime = repository.getCurrentDatetime((String)txnData.get(1));

			try
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+11)
				{
					Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "Disbursement.java", "Disbursement", null, Logger.INFO, (String)txnData.get(1));	
					
					if(((String)txnData.get(x+1)).equals("A"))
					{
						insQry		= new StringBuffer();

						insQry.append(" INSERT INTO  TransactionStatusDetails	");
						insQry.append("		(rgtn,							");
						insQry.append("		recordStatus,					");
						insQry.append("		statusCode,						");
						insQry.append("		subStatusCode,					");
						insQry.append("		amtArrived,						");
						insQry.append("		amtArrivedDate,					");
						insQry.append("		amtCalculated,					");
						insQry.append("		payAmount,						");
						insQry.append("		payDate,						");
						insQry.append("		conversionRate,					");
						insQry.append("		groupTxnSpread,					");
						insQry.append("		rgTxnSpread,					");
						insQry.append("		merchTxnSpread,					");
						insQry.append("		totalspread,					");
						insQry.append("		spreadFlatPercFlag,				");
						insQry.append("		conversionRateApplied,			");
						
						insQry.append("		txnSpread1,						");
						insQry.append("		txnSpread2,						");
						
						insQry.append("		serviceTaxAmt,					");
						insQry.append("		eduCessTaxAmt,					");
						insQry.append("		highEduCessTaxAmt,				");
						insQry.append("		statusRemarks,					");
						insQry.append("		refundAmt,						");
						insQry.append("		refundFee,						");
						insQry.append("		totalRefundAmt,					");
						insQry.append("		mandateType,					");
						insQry.append("		updatedBy,						");
						insQry.append("		updatedDate,					");
						insQry.append("		authorizedBy,					");
						insQry.append("		authorizedDate)					");
						insQry.append("		SELECT 							");
						insQry.append("			  rgtn, 					");
						insQry.append("		      'U',						");
						insQry.append("		      ? ,						"); //status
						insQry.append("		      ?,						");//subStatusCode
						insQry.append("		      amtArrived,				");
						insQry.append("		      amtArrivedDate,			");
						insQry.append("		      amtCalculated,			");
						insQry.append("		      payAmount,				");
						insQry.append("		      " + currentdatetime + ",				");
						insQry.append("		      conversionRate,			");
						insQry.append("		      groupTxnSpread,			");
						insQry.append("		      rgTxnSpread,				");
						insQry.append("		      merchTxnSpread,			");
						insQry.append("		      totalspread,				");
						insQry.append("		      spreadflatPercFlag,		");
						insQry.append("		      conversionRateApplied,	");
						
						insQry.append("			  txnSpread1,				");
						insQry.append("			  txnSpread2,				");
						
						insQry.append("		      serviceTaxAmt,			");
						insQry.append("		      eduCessTaxAmt,			");
						insQry.append("		      highEduCessTaxAmt,		");
						insQry.append("		      ?,						");//statusRemarks
						insQry.append("		      ?,						");//refundAmt
						insQry.append("		      ?,						");//refundFee
						insQry.append("		      ?,						");//totalRefundAmt
						insQry.append("			  mandateType,				");
						insQry.append("		      ? ,						"); //updatedBy
						insQry.append("		      " + currentdatetime + ",				");	
						insQry.append("		      authorizedBy,				");
						insQry.append("		      authorizedDate			");
						insQry.append("		FROM							");
						insQry.append("			  TransactionStatusDetails	");
						insQry.append("		WHERE							");		
				        insQry.append("			  rgtn			= ?			");
				        insQry.append("		AND	  recordStatus	= 'A'		");

						quries.add(insQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(x+2));
						paramTypes.add(0);
						params.add((String)txnData.get(x+6));//subStatusCode
						paramTypes.add(0);
						params.add((String)txnData.get(x+7));//statusRemarks
						paramTypes.add(0);
						params.add((String)txnData.get(x+8));//refundAmt
						paramTypes.add(0);
						params.add((String)txnData.get(x+9));//refundFee
						paramTypes.add(0);
						params.add((String)txnData.get(x+10));//totalRefundAmt
						paramTypes.add(0);
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Logger.log("updateDisbStatusMaker : "+ insQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);
					}
					else
					{
						updQry		= new StringBuffer();

						updQry.append(" UPDATE  TransactionStatusDetails SET	");
						updQry.append("		statusCode			= ? ,		");
						updQry.append("		subStatusCode		= ? ,		");
						updQry.append("		statusRemarks		= ? ,		");
						updQry.append("		updatedBy			= ? ,		");
						updQry.append("		updatedDate			= " + currentdatetime + "	");	
						updQry.append("	WHERE 								");
						updQry.append("		rgtn				= ?			");
						updQry.append("	AND	recordStatus		= 'U'		");

						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(x+2));
						paramTypes.add(0);
						params.add((String)txnData.get(x+6));
						paramTypes.add(0);
						params.add((String)txnData.get(x+7));
						paramTypes.add(0);
						params.add((String)txnData.get(0));
						paramTypes.add(0);
						params.add((String)txnData.get(x));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Logger.log("updateDisbStatusMaker : "+ updQry.toString() +  "  \n  params : "  + params , "Disbursement.java", "Disbursement", null, Logger.INFO);
					}
				}	

				try 
				{
					//Logger.log("Disbursement Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Disbursement.java", "Disbursement", null, Logger.INFO);

					insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnData.get(1));
					
					Logger.log("Disbursement Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList +  "  \n  insertResult : "  + insertResult , "Disbursement.java", "Disbursement", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateDisbStatusMaker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnData.get(1));
					insertResult = -1;
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateDisbStatusMaker", "Disbursement.java", "Disbursement", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
			finally
			{
				insQry         = null;
				updQry         = null;
				quries	       = null;
				params         = null;
				paramTypes     = null;
				paramsList     = null;
				paramTypesList = null;
			}

			return insertResult;
		}
		
		public int updateRAFStatus(ArrayList txnData)
		{
			ArrayList quries								= new ArrayList();
			ArrayList<ArrayList<Object>> paramsList			= new ArrayList<ArrayList<Object>>();
			ArrayList<ArrayList<Integer>> paramTypesList	= new ArrayList<ArrayList<Integer>>();
			
			ArrayList<Object> params		= null;
			ArrayList<Integer> paramTypes	= null;
			StringBuffer updQry				= new StringBuffer();
			StringBuffer delQry				= new StringBuffer();
			StringBuffer insQry				= new StringBuffer();
			StringBuffer rgtnList			= new StringBuffer();
			int insertResult				= -1;
			int dataArrayStart				= 8;
			int srNo						= -1;
			String status					= "";
			Map promoBenefitsMap 			= new HashMap();

			try
			{
				/* PROMO CODE GET DATA*/
				try
				{
					for(int x=dataArrayStart; x < txnData.size(); x = x+7)
					{
						rgtnList.append((String)txnData.get(x) + ",");
					}

					promoBenefitsMap = getPromoBenefitsData(rgtnList.substring(0,rgtnList.length()-1),(String)txnData.get(1));
				}
				catch(Throwable t)
				{
					Logger.log("Error in calling getPromoBenefitsData","groupDisbStatusUpdateCheckerAction.jsp","groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
				}
				/* PROMO CODE GET DATA END*/

				for(int x=dataArrayStart; x < txnData.size(); x = x+7)
				{
					status	= (String)txnData.get(x+2);
					
					
					boolean emailFlag = false;

					Logger.log("\n inside Status Code " + (String)txnData.get(x+2) + "\n for RGTN : " + (String)txnData.get(x), "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);	
					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						updQry	= new StringBuffer();

						updQry.append(" UPDATE SenderTransactionDetails SET		");
						updQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		+ "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		+ 1,								");
						updQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		+ "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		+ 1,								");
						updQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	+ "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		+ 1,								");
						updQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	+ "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	+ 1,								");
						updQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit + "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	+ 1,								");
						updQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		+ "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		+ 1,								");
						updQry.append(" 	pendingAmt				= pendingAmt			- "+ ((String)txnData.get(x+3)) +",	");
						updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
						updQry.append(" WHERE						");
						updQry.append("		groupId				= ?	");
						updQry.append(" AND	userId				= ?	");
						updQry.append(" AND	loginId				= ?	");
						updQry.append(" AND	roleId				= ?	");
						updQry.append(" AND	sendCountryCode		= ?	");
						updQry.append(" AND	sendCurrencyCode	= ?	");
						updQry.append(" AND	recvCountryCode		= ?	");
						updQry.append(" AND	recvCurrencyCode	= ?	");
						
						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
						
						params.add((String)txnData.get(1)); //Group Id
						paramTypes.add(0);
						params.add((String)txnData.get(x+4));  //sendUserId
						paramTypes.add(0);
						params.add((String)txnData.get(x+5));  //sendLoginId
						paramTypes.add(0);
						params.add((String)txnData.get(x+6));  //sendRoleId
						paramTypes.add(0);
						params.add((String)txnData.get(2)); //sendCountryCode
						paramTypes.add(0);
						params.add((String)txnData.get(3));
						paramTypes.add(0);
						params.add((String)txnData.get(5)); //recvCountryCode
						paramTypes.add(0);
						params.add((String)txnData.get(6));
						paramTypes.add(0);
						
						paramsList.add(params);
						paramTypesList.add(paramTypes);

						/* Refer a Friend Check
						Step 1: check if txn of the logged in user is the first txn
						Step 2: if yes check if he is a referral
						Step 3: if yes then insert record in statement table
						*/
						
						RGUtil rgutil = new RGUtil();
						String txnSrNo = rgutil.getSrNoFromRGTN((String)txnData.get(x),(String)txnData.get(2));

						Logger.log("\n txnSrNo : " + txnSrNo + "\n rgtn : " + (String)txnData.get(x) + "\n 2 : " + (String)txnData.get(2), "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
						
						boolean isReferralUser = isReferralUser((String)txnData.get(1),(String)txnData.get(x+5));
						
						int txnCount = 0;
						ArrayList txnStatusData = new ArrayList();
						
						txnStatusData.add((String)txnData.get(1));
						txnStatusData.add((String)txnData.get(x+4));// For Transaction
						txnStatusData.add((String)txnData.get(2));
						txnStatusData.add((String)txnData.get(3));
						txnStatusData.add((String)txnData.get(5));
						txnStatusData.add((String)txnData.get(6));
						
						try
						{
							txnCount  = getDeliveredTxnStatusCount(txnStatusData);
						}
						catch(Throwable t)
						{
							Logger.log("Error in getDeliveredTxnStatusCount", "groupDisbStatusUpdateCheckerAction.java", "groupDisbStatusUpdateCheckerAction.java", t, Logger.CRITICAL);
						}
						
						Logger.log("RGTN : " + ((String)txnData.get(x))+ " txnCount success : "+txnCount, "groupDisbStatusUpdateCheckerAction.java", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
									
						//if(txnSrNo.equals("0001") && isReferralUser)
						if(txnCount == 0 && isReferralUser)
						{
							Logger.log("\n inside refer friend for RGTN : " + ((String)txnData.get(x)), "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
							
							insQry = new StringBuffer();
							
							String amount = "0.00", selfCreditAmount = "0.00", bonusAmount = "0.00";
							String redeemFlag = "N";
							boolean ispromoActive = false;
							
							com.api.remitGuru.web.controller.PromoCodeController promoCodeCntl = new com.api.remitGuru.web.controller.PromoCodeController();

							com.api.remitGuru.web.controller.ReferralController referCntl = new com.api.remitGuru.web.controller.ReferralController();

							//Step 1  : Get if promo is defined or active for following form RAF~GB~GBP~IN~INR
							
							ArrayList promoDtls = promoCodeCntl.getPromoMasterDetails("RAF~" + (String)txnData.get(2) + "~" +(String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" +(String)txnData.get(6) ,(String)txnData.get(1));
							
							//Step 2 : If promo is defined then check if entry is made in PromoBenefits table, else make redeemable flag as Y and amount as defined.
							if(promoDtls != null && promoDtls.size() > 0)
							{
								Logger.log("\n INSIDE 1 : " +((String[])promoDtls.get(0))[0] + "\t : " + ((String)txnData.get(x)), "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
								
								ArrayList value = (ArrayList) promoBenefitsMap.get((String)txnData.get(x));
								
								if(value != null && value.size() > 0)
								{
									for(int j=0;j<value.size();j++)
									{
										String [] temp = (String [])value.get(j);
										
										Logger.log("\n in map : " + (String)txnData.get(x) + " = " + temp[1] + "\t  : " + ((String[])promoDtls.get(0))[0], "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
										
										if(temp[1].equals(((String[])promoDtls.get(0))[0]))
										{
											ispromoActive = true;
											break;
										}
									}
								}
								
								//Step 3 : If entry made in PromoBenefits table then make redeemable flag as Y and amount as defined, else set amount to  0 and redeemable flag as N
								if(ispromoActive)
								{
									Logger.log("\n INSIDE 2 "  , "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
									
									ArrayList referralData = new ArrayList();
									ArrayList referPointsDtls = new ArrayList();
									
									referralData.add((String)txnData.get(1));
									referralData.add("T");// For Transaction
									referralData.add((String)txnData.get(2));
									referralData.add((String)txnData.get(3));
									referralData.add((String)txnData.get(5));
									referralData.add((String)txnData.get(6));
									
									try
									{
										referPointsDtls = referCntl.getCreditPoints(referralData);
									}
									catch(Throwable t)
									{
										Logger.log("Error in getCreditPoints", "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
									}
									if(referPointsDtls != null && referPointsDtls.size() > 0)
									{
										Logger.log("\n INSIDE 3 : " + ((String[])referPointsDtls.get(0))[1], "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
										
										amount = ((String[])referPointsDtls.get(0))[1];
										selfCreditAmount = ((String[])referPointsDtls.get(0))[6];
										bonusAmount = ((String[])referPointsDtls.get(0))[7];
										redeemFlag = "Y";
									}
								}
								else
								{
									amount = "0.00";
									redeemFlag = "N";
								}
							}
							else
							{
								Logger.log("\n INSIDE 4 : " , "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
								
								ArrayList referralData = new ArrayList();
								ArrayList referPointsDtls = new ArrayList();
								
								referralData.add((String)txnData.get(1));
								referralData.add("T");// For Transaction
								referralData.add((String)txnData.get(2));
								referralData.add((String)txnData.get(3));
								referralData.add((String)txnData.get(5));
								referralData.add((String)txnData.get(6));
								
								try
								{
									referPointsDtls  = referCntl.getCreditPoints(referralData);
								}
								catch(Throwable t)
								{
									Logger.log("Error in getCreditPoints","groupDisbStatusUpdateCheckerAction.jsp","groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
								}

								if(referPointsDtls != null && referPointsDtls.size() > 0)
								{
									amount = ((String[])referPointsDtls.get(0))[1];
									selfCreditAmount = ((String[])referPointsDtls.get(0))[6];
									bonusAmount = ((String[])referPointsDtls.get(0))[7];
									redeemFlag = "Y";
								}
							}
							
							Logger.log("\n amount : " + amount + "\n selfCreditAmount : " + selfCreditAmount + "\n bonusAmount : " + bonusAmount + "\n UserId : " + (String)txnData.get(x+5) + "\n rgtn : " + ((String)txnData.get(x)), "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
							
							ArrayList txnUserInfo = new ArrayList();
							String userId1 = "";
							
							try
							{
								txnUserInfo.add((String)txnData.get(1));//Group Id
								txnUserInfo.add((String)txnData.get(x+5));// UserId

								userId1 = getLoginId(txnUserInfo);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getLoginId", "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
							}
							
							String referUserId = "";
							
							try
							{
								referUserId = getReferrarDetails((String)txnData.get(1),userId1);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getReferrarDetails", "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
							}

							insQry.append(" INSERT INTO referrerstatement (	");
							insQry.append("		groupId,			");
							insQry.append("		userId,				");
							insQry.append("		loginId,			");
							insQry.append("		referralId,			");
							insQry.append("		eventDate,			");
							insQry.append("		eventType,			");
							insQry.append("		eventNo,			");
							insQry.append("		particulars,		");
							insQry.append("		claimType,			");
							insQry.append("		currencycode,		");
							insQry.append("		amount,				");
							insQry.append("		canRedeem,			");
							insQry.append("		createdBy,			");
							insQry.append("		createdDate,		");
							insQry.append("		updatedBy,			");
							insQry.append("		updatedDate)		");
							insQry.append("		SELECT 				");
							insQry.append("			referrerGroupId,");
							insQry.append("			referrerUserId, ");
							insQry.append("			referrerLoginId,");
							insQry.append("			referralId, 	");
							insQry.append("			GETDATE(), 		");
							insQry.append("			'T', 			");
							insQry.append("			?, 				");
							insQry.append("			'REFERRAL', 	");
							insQry.append("			'C',			");
							insQry.append("			?,	 			");
							insQry.append("		 	?,				");
							insQry.append("			?,				");
							insQry.append("			?,				");
							insQry.append("			GETDATE(),		");
							insQry.append("			?,				");
							insQry.append("			GETDATE()  		");
							insQry.append("		FROM 				");
							insQry.append("			ReferralDetails ");
							insQry.append("		WHERE 				");
							insQry.append("			referrerGroupid	= ? ");
							insQry.append("		AND UPPER(referralEmailId)	= ? ");
							insQry.append("		AND status				= 'R'	");
							
							quries.add(insQry.toString());
							
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();

							params.add(((String)txnData.get(x))); //rgtn
							paramTypes.add(0);
							params.add("GBP");//recv currency code
							paramTypes.add(0);
							
							params.add(amount);//amount
							paramTypes.add(0);
							params.add(redeemFlag);//redeemFlag
							paramTypes.add(0);
							
							params.add((String)txnData.get(x+5));// created by
							paramTypes.add(0);
							params.add((String)txnData.get(x+5));// updatedBy
							paramTypes.add(0);
							params.add((String)txnData.get(1));
							paramTypes.add(0);
							params.add(userId1);	// loginId
							paramTypes.add(0);
							
							Logger.log("\n generateTransactionQueries Refer a Friend : " + insQry.toString() + "\n params : " + params + "\n userId1 : " + userId1, "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);

							paramsList.add(params);
							paramTypesList.add(paramTypes);

							//Update status as transacted in referralDetails table
							updQry	= new StringBuffer();

							updQry.append(" UPDATE ReferralDetails SET	");
							updQry.append("		status		= 'T',		");
							updQry.append("		updatedDate	= GETDATE()	");
							updQry.append("	WHERE						");
							updQry.append("		referralId			IN	");
							updQry.append("	(SELECT referralId FROM ReferrerStatement");
							updQry.append("		WHERE					");
							updQry.append("		eventNo			= 	? )	");

							quries.add(updQry.toString());

							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();

							params.add(((String)txnData.get(x))); //rgtn
							paramTypes.add(0);

							paramsList.add(params);
							paramTypesList.add(paramTypes);

							//Update redeem flag for registration also
							updQry	= new StringBuffer();

							updQry.append(" UPDATE referrerstatement SET	");
							updQry.append("		canRedeem	= ?,	");
							updQry.append("		updatedDate	= GETDATE()	");
							updQry.append("	WHERE				");
							updQry.append("	referralId	IN		");
							updQry.append("	(SELECT referralId FROM ReferrerStatement ");
							updQry.append("	WHERE				");
							updQry.append("		eventNo	= ? )	");

							quries.add(updQry.toString());

							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();

							params.add(redeemFlag);//redeemFlag
							paramTypes.add(0);
							params.add(((String)txnData.get(x))); //rgtn
							paramTypes.add(0);

							paramsList.add(params);
							paramTypesList.add(paramTypes);
							
							//Referal Benefit to 2nd Party Start
							
							insQry = new StringBuffer();
							
							insQry.append(" INSERT INTO ReferrerStatement (	");
							insQry.append("		groupId,		");
							insQry.append("		userId,			");
							insQry.append("		loginId,		");
							insQry.append("		referralId,		");
							insQry.append("		eventDate,		");
							insQry.append("		eventType,		");
							insQry.append("		eventNo,		");
							insQry.append("		particulars,	");
							insQry.append("		claimType,		");
							insQry.append("		currencycode,	");
							insQry.append("		amount,			");
							insQry.append("		canRedeem,		");
							insQry.append("		createdBy,		");
							insQry.append("		createdDate,	");
							insQry.append("		updatedBy,		");
							insQry.append("		updatedDate)	");
							insQry.append("		VALUES(			");
							insQry.append("			?,			");//groupId
							insQry.append("			?, 			"); //userId
							insQry.append("			?,			"); //loginId
							insQry.append(" (SELECT referralId FROM ReferrerStatement WHERE eventNo	= ? ), ");
							insQry.append("			GETDATE(), 	");
							insQry.append("			'T', 		");
							insQry.append("			?, 			");
							insQry.append("			'SELF', 	");
							insQry.append("			'C',		");
							insQry.append("			?,	 		");
							insQry.append("			?,			");
							insQry.append("			'Y',		");
							insQry.append("			?,			");
							insQry.append("			GETDATE(),	");
							insQry.append("			?,			");
							insQry.append("			GETDATE() )	");
							
							quries.add(insQry.toString());
							
							params		= new ArrayList<Object>();
							paramTypes	= new ArrayList<Integer>();
							
							params.add((String)txnData.get(1)); //groupId
							paramTypes.add(0);
							params.add((String)txnData.get(x+5)); //userId
							paramTypes.add(0);
							params.add((String)txnData.get(x+5)); //loginId
							paramTypes.add(0);
							params.add(((String)txnData.get(x))); //rgtn
							paramTypes.add(0);
							params.add(((String)txnData.get(x))); //rgtn
							paramTypes.add(0);
							params.add("GBP");				//recv currency code
							paramTypes.add(0);
							params.add(selfCreditAmount);	//selfCreditAmount
							paramTypes.add(0);

							params.add((String)txnData.get(x+5));// created by
							paramTypes.add(0);
							params.add((String)txnData.get(x+5));// updatedBy
							paramTypes.add(0);
							
							Logger.log(" 2nd Party ReferrerStatement Refer a Friend Q : " + insQry.toString() + "\n params : " + params, "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);

							paramsList.add(params);
							paramTypesList.add(paramTypes);
							
							//Referal Benefit to 2nd Party End
							
							if(null != referUserId && !"".equals(referUserId))
							{
								//SEND REFERRER BONUS RECEIVED MAIL
								EventHandler eh = new EventHandler();
								
								eh.setGroupId((String)txnData.get(1));
								eh.setUserId(referUserId);
								eh.setLoginId(referUserId);
								
								eh.setEventName("REFERRER_BONUS_RECEIVED");
								eh.raiseEvent();
							}
						}
						
						//Code to redeem the refer friend points
						
						ArrayList promoBenefitsAL = new ArrayList();
						
						try
						{
							promoBenefitsAL = (ArrayList)promoBenefitsMap.get(((String)txnData.get(x)));
							
							Logger.log("\n promoBenefitsAL : " + promoBenefitsAL.size() + "\n rgtn : " + ((String)txnData.get(x)), "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
						}
						catch(Throwable t)
						{
							Logger.log("Error in promoBenefitsMap", "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
						}
						
						if(promoBenefitsAL != null && promoBenefitsAL.size() > 0)
						{
							for(int i=0; i < promoBenefitsAL.size(); i++)
							{
								String [] temp	= (String [])promoBenefitsAL.get(i);
								String lpPromoName = "LP~" + (String)txnData.get(2) + "~" + (String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" + (String)txnData.get(6) ;

								Logger.log("\n lpPromoName : " + lpPromoName + "\n temp[7] : " + temp[7] + "\n (txnData.get(1)) : " + ((String)txnData.get(1)) + "\n temp[8] : " + temp[8] + "\n temp[3] : " + temp[3] + "\n temp[4] : " + temp[4], "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);

								if(temp[7].contains("RAF-"))//promo code
								{
									Logger.log("in if>>>"+temp[7], "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);

									insQry = new StringBuffer();
									insQry.append(" INSERT INTO ReferrerStatement (	");
									insQry.append("		groupId,			");
									insQry.append("		userId,				");
									insQry.append("		loginId,			");
									insQry.append("		referralId,			");
									insQry.append("		eventDate,			");
									insQry.append("		eventType,			");
									insQry.append("		eventNo,			");
									insQry.append("		particulars,		");
									insQry.append("		claimType,			");
									insQry.append("		currencycode,		");
									insQry.append("		amount,				");
									insQry.append("		canRedeem,			");
									insQry.append("		createdBy,			");
									insQry.append("		createdDate,		");
									insQry.append("		updatedBy,			");
									insQry.append("		updatedDate)		");
									if ("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))) || "POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(1)))) 
									    insQry.append(" SELECT            ");
									 else 
									    insQry.append(" SELECT   TOP 1  ");
									
									insQry.append("			referrerGroupId,");
									insQry.append("			referrerUserId, ");
									insQry.append("			referrerLoginId,");
									insQry.append("			referralId, 	");
									insQry.append("			GETDATE(), 		");
									insQry.append("			'T', 			");
									insQry.append("			?, 				");
									insQry.append("			'DEBIT', 		");
									insQry.append("			'D',			");
									insQry.append("			?,	 			");
									insQry.append("			?,				");
									insQry.append("			'Y',			");
									insQry.append("			?,				");
									insQry.append("			GETDATE(),		");
									insQry.append("			?,				");
									insQry.append("			GETDATE()  		");
									insQry.append("		FROM 				");
									insQry.append("			ReferralDetails ");
									insQry.append("		WHERE 				");
									insQry.append("			referrerGroupid			= ? ");
									insQry.append("		AND UPPER(referrerLoginId)	= ? ");
									insQry.append("		AND status				= 'T'	");
									
									if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
										insQry.append(" FETCH First 1 rows only ");
									else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
										insQry.append(" LIMIT 1 ");
									
									quries.add(insQry.toString());
									
									params		= new ArrayList<Object>();
									paramTypes	= new ArrayList<Integer>();

									params.add(((String)txnData.get(x))); //rgtn
									paramTypes.add(0);
									params.add("GBP");//recv currency code
									paramTypes.add(0);
									params.add(temp[4]);//amount
									paramTypes.add(0);

									params.add((String)txnData.get(x+5));// created by
									paramTypes.add(0);
									params.add((String)txnData.get(x+5));// updatedBy
									paramTypes.add(0);
									
									params.add((String)txnData.get(1));//referrerGroupid
									paramTypes.add(0);
									params.add((String)txnData.get(x+5));// login id
									paramTypes.add(0);
									
									Logger.log(" ReferrerStatement Refer a Friend Q : " + insQry.toString() + "\n params : " + params, "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);

									paramsList.add(params);
									paramTypesList.add(paramTypes);
								}
							}
						}
					}
					
					Logger.log("inside Status Code 122 for RGTN : " + (String)txnData.get(x), "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
					
					
				}

				try 
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
					Logger.log("\n TransactionReconciliation Checker Final Queries : " + quries + "\n paramsList : " + paramsList + "\n insertResult : " + insertResult, "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
				}
				catch(Throwable t) 
				{
					Logger.log("Error in updateRAFStatus inner", "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
					insertResult = -1;
				}

				if(insertResult == -1)
				{
					int revertResult = -1;
					
					quries			= new ArrayList();
					paramsList		= new ArrayList<ArrayList<Object>>();
					paramTypesList	= new ArrayList<ArrayList<Integer>>();
				}	
				else //success
				{
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateRAFStatus outer", "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
				insertResult = -1;
			}
			finally
			{
				delQry			= null;
				updQry			= null;
				quries			= null;
				params			= null;
				paramTypes		= null;
				paramsList		= null;
				paramTypesList	= null;
			}

			return insertResult;
		}
		

public HashMap getPromoBenefitsData(String rgtnList,String groupId)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	ArrayList result 				= new ArrayList();
	StringBuffer query 				= new StringBuffer();
	HashMap promo					= new HashMap();
	String prevRgtn					= "";
	
	if(rgtnList!=null && !rgtnList.equals(""))
	{
		String [] rgtnListArr = rgtnList.split(",");

		query.append(" SELECT				");
		query.append("		a.rgtn,			");//0
		query.append("		a.promoId,		");//1
		query.append("		a.promoEvent,	");//2
		query.append("		a.promoType,	");//3
		query.append("		a.value,		");//4
		query.append("		a.flatPercFlag,	");//5
		query.append("		a.promoPriority,");//6
		query.append("		b.promoCode,	");//7
		query.append("		b.promoName		");//8
		query.append(" FROM					");
		query.append("		PromoBenefits a, PromoMaster b	");
		query.append(" WHERE				");
		query.append("		a.promoId = b. promoId AND	");
		query.append("		a.isActive in ('Y','P','R')	");
					
		if(rgtnListArr.length > 0)
		{
			query.append(" AND ( rgtn IN	( ");

			for(int count = 0 ; count < rgtnListArr.length ; count++)
			{
				if(count == (rgtnListArr.length-1))	
					query.append("? )	");
				else if((count+1) % 999 == 0)
					query.append("? ) OR	rgtn	IN ( ");
				else
					query.append("?, ");
					
				params.add(rgtnListArr[count]);
				paramTypes.add(0);
			}
			
			query.append("	)						");
		}
		
		query.append(" ORDER BY rgtn, promoPriority	");
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("\n inside updateUserTransactionStatus query : " + query + "\n params : " + params + "\n result : " + result.size(), "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
			
			ArrayList promos = new ArrayList();

			if(result != null && result.size() > 0)
			{
				for(int x=0; x < result.size(); x++)
				{	
					String [] temp	= (String [])result.get(x);	
					
					if(!prevRgtn.equals(temp[0]))
					{
						if(!prevRgtn.equals(""))
						{
							promo.put(prevRgtn,promos);
							promos = new ArrayList();
						}
						prevRgtn = temp[0];
						promos.add(temp);
					}
					else
					{
						promos.add(temp);
					}
				}
				promo.put(prevRgtn,promos);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPromoBenefitsData", "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			query		= null;
		}
	}
	return promo;
}


public String getLoginId(ArrayList txnInfo)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer query 				= new StringBuffer();
	ArrayList result 				= new ArrayList();		
	String userId 					= "";

	query.append(" SELECT				");
	query.append(" 		a.loginId		");
	query.append(" 	FROM				");
	query.append(" 		UserMaster a	");
	query.append(" 	WHERE				");
	query.append(" 		a.groupId = ?	");
	query.append(" AND	a.userId = ?	");
	
	params.add((String)txnInfo.get(0));
	paramTypes.add(0);
	params.add((String)txnInfo.get(1));
	paramTypes.add(0);	

	try
	{
		result = repository.getRepositoryItems(query, params, paramTypes,(String)txnInfo.get(0));
		Logger.log(" getLoginId query : " + query + "\n params : " + params + "\n result : " + result.size(), "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", null, Logger.INFO);
		
		if(result != null && result.size() > 0)
		{
			String [] temp	= (String [])result.get(0);
			userId = temp[0] == null ? "" : temp[0];
		}
	}
	catch(Throwable t)
	{
		Logger.log("Error in getLoginId : ", "groupDisbStatusUpdateCheckerAction.jsp", "groupDisbStatusUpdateCheckerAction", t, Logger.CRITICAL);
	}
	finally
	{
		params     	= null;
		paramTypes 	= null;
		query 		= null;
		result 		= null;
	}

	return userId;
}

public String getTxnDate(String groupId,String rgtn)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	ArrayList result                = new ArrayList();
	StringBuffer selectRecordQry	= new StringBuffer();
	
	GroupRiskLimit grl = new GroupRiskLimit();
	String limitApplicableFlag = grl.checkLimitApplicableFlag(groupId);
	
	String bookingDate = "";
	RGUtil rgutil = new RGUtil();
	selectRecordQry.append (" SELECT "+rgutil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate_tz , 105)",groupId)+", 	");
	selectRecordQry.append (" 	"+rgutil.convertDateFormat("CONVERT(VARCHAR, b.amtArrivedDate_tz , 105)",groupId)+" 	");
	selectRecordQry.append (" FROM Transactions a, TxnAmtCollectionStatusDetails b				");
	selectRecordQry.append (" WHERE	a.rgtn =b.rgtn			");
	selectRecordQry.append (" AND	a.rgtn = ?				");
	
	params.add(rgtn);
	paramTypes.add(0);
	
	try
	{	
		result = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);
		
		if(result != null && result.size() > 0)
		{
			String [] temp = (String[])result.get(0);
			
			if(limitApplicableFlag.equals("B"))
			{
				bookingDate =temp[0] == null ? "": temp[0];
			}
			else
			{
				bookingDate =temp[1] == null ? "": temp[1];
			}
		}
	}
	catch(Throwable t)
	{
		Logger.log("Error in getTxnAmountArrivedDate", "TransactionQueries.jsp", "TransactionQueries", t, Logger.CRITICAL, groupId);
	}
	finally
	{
		params     = null;
		paramTypes = null; 
	}

	return bookingDate;
}	

public String getReferrarDetails(String groupId, String emailId)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	ArrayList result                = new ArrayList();
	StringBuffer query              = new StringBuffer();
	
	String referUserId = "";

	query.append(" SELECT						");
	query.append("		referrerUserId			");
	query.append(" FROM							");
	query.append("		ReferralDetails			");
	query.append(" WHERE					    ");
	query.append("		referrerGroupId= ?		");
	query.append("	AND	referralEmailId = ?		");
	query.append(" AND	status in ( 'R', 'T')	");
	
	params.add(groupId);
	paramTypes.add(0);
	params.add(emailId);
	paramTypes.add(0);

	try
	{
		//Logger.log("getReferrarDetails"+query, "RGUser.java", "User", null, Logger.INFO);
		result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		
		if(null != result && result.size() > 0)
		{
			String[] temp = (String[])result.get(0);
			referUserId = temp[0] == null ? "" : temp[0]; 
		}
	}
	catch(Throwable t)
	{
		Logger.log("Error in getReferrarDetails", "RGUser.java", "User", t, Logger.CRITICAL, groupId);
	}

	return referUserId;
}

public int getDeliveredTxnStatusCount(ArrayList txnStatusData)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	ArrayList recordData			= new ArrayList();
	int result 						= 0;
	StringBuffer query			= new StringBuffer();

	query.append(" select count(a.rgtn) 				");
	query.append(" FROM									");
	query.append("	 	Transactions a,					");
	query.append("	 	TransactionStatusDetails b		");
	query.append(" WHERE								");
	query.append("	   	a.sendGroupId		= ?			");
	query.append(" AND 	a.sendUserId		= ? 			");
	query.append(" AND 	b.statusCode  IN ('201','203','204') ");
	
	
	params.add((String) txnStatusData.get(0));
	paramTypes.add(0);
	params.add((String) txnStatusData.get(1));
	paramTypes.add(0);
	
	try 
	{
		recordData = repository.getRepositoryItems(query, params, paramTypes, (String) txnStatusData.get(0));
		
		if(recordData != null && recordData.size() > 0)
		{
			String [] temp = (String[])recordData.get(0);
			result =Integer.parseInt(temp[0]);
		}
	} 
	catch (Throwable t) 
	{
		Logger.log("Error in getDeliveredTxnStatusCount", "TransactionQuery.java", "TransactionQuery", t, Logger.CRITICAL);
	} 
	finally 
	{
		params = null;
		paramTypes = null;
		query = null;
	}

	return result;
}
	

public boolean isReferralUser(String groupId, String userId)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	ArrayList result                = new ArrayList();
	StringBuffer query              = new StringBuffer();
	
	boolean isReferralUser = false;

	query.append(" SELECT						");
	query.append("		a.groupId,			    ");
	query.append("		a.roleId,				");
	query.append("		a.loginId,			    ");
	query.append("		a.userId			    ");
	query.append(" FROM							");
	query.append("		UserMaster a,			");
	query.append("		sender b			    ");
	query.append(" WHERE					    ");
	query.append("		a.groupId = b.groupId	");
	query.append("	AND	a.userId = b.userId		");
	query.append("	AND	a.groupId = ?			");
	query.append("	AND	a.userId = ?				");
	query.append("	AND	b.marketingRef like '%ReferFriend~%'");
	query.append(" AND	a.isDeleted	= 'N'		");
	
	params.add(groupId);
	paramTypes.add(0);
	params.add(userId);
	paramTypes.add(0);

	try
	{
		//Logger.log("getUserDetailsList"+query, "RGUser.java", "User", null, Logger.INFO);
		result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		
		if(null != result && result.size() > 0)
		{
			isReferralUser = true;
		}
	}
	catch(Throwable t)
	{
		Logger.log("Error in getUserDetailsList", "RGUser.java", "User", t, Logger.CRITICAL, groupId);
	}

	return isReferralUser;
}
}
