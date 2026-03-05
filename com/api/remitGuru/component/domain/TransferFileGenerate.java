/*
 * @(#)TransferFileGenerate.java	5/3/2012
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
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;


public class TransferFileGenerate implements Serializable{

	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public TransferFileGenerate(){

		repository = new SQLRepository();
	}
	
	public ArrayList getTransferFilesList(ArrayList fileInfo)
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
		query.append("		SUM(b.amount) AS transactionAmount,	");
		query.append("		c.ftpFileId,						");
		query.append("		c.fileStatus,						");
		query.append("		c.createdDate,						");
		query.append("		c.updatedDate,						");
		query.append("		c.ackFileName						");
		
		if(((String)fileInfo.get(4)).equals("T"))
		{
			query.append("		,COUNT(d.rgtn) AS processTxnCount		");
			query.append("		,COUNT(e.rgtn) AS notProcessTxnCount	");
		}
		else if(((String)fileInfo.get(4)).equals("V"))
		{
			query.append("		,COUNT(d.achAccId) AS processTxnCount		");
			query.append("		,COUNT(e.achAccId) AS notProcessTxnCount	");
		}
		
		query.append(" FROM										");
		query.append(" 		TransferFileGeneration a			");
		query.append(" LEFT JOIN FTPFileDetails c ON a.srNo = c.srNo,	");
		query.append(" 		TransferFileGenerationDetails b		");
		
		if(((String)fileInfo.get(4)).equals("T"))
		{
			query.append("		LEFT JOIN (select rgtn  from TransactionStatusDetails where recordStatus = 'A' AND statusCode = 203 ) d  ON b.transferNo = d.rgtn 	");
			query.append("		LEFT JOIN (select rgtn  from TransactionStatusDetails where recordStatus = 'A' AND statusCode NOT IN (122,203)) e  ON b.transferNo = e.rgtn	");
		}
		else if(((String)fileInfo.get(4)).equals("V"))
		{
			query.append("		LEFT JOIN (select achAccId  from ACHAccount where recordStatus = 'R' AND authStatus = 'A' ) d  ON b.transferNo = d.achAccId		");
			query.append("		LEFT JOIN (select achAccId  from ACHAccount where recordStatus IN ('I','D','C','L','H') AND authStatus = 'A' ) e  ON b.transferNo = e.achAccId		");
		}
		
		query.append(" WHERE 									");
		query.append(" 		a.srNo			= b.srNo			");
		query.append(" AND	a.groupId		= ?					");
		query.append(" AND	a.countryCode	= ?					");
		query.append(" AND	a.currencyCode	= ?					");
		query.append(" AND	a.fileType		= ?					");
		
		if(!((String)fileInfo.get(6)).equals("")  && !(((String)fileInfo.get(7)).equals("")))
		{
			query.append(" AND	a.createdDate between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	 ");				
		}

		query.append(" Group by									");
		query.append("		a.srNo, a.countryCode,				");
		query.append("		a.currencyCode, a.fileNumber,		");	
		query.append("		a.fileType, a.createdDate,			");
		query.append("		c.ftpFileId, c.fileStatus,			");
		query.append("		c.createdDate, c.updatedDate, c.ackFileName		");
		query.append(" Order by a.srNo asc, c.createdDate desc	");

		params.add((String)fileInfo.get(0));
		paramTypes.add(0);
		params.add((String)fileInfo.get(1));
		paramTypes.add(0);
		params.add((String)fileInfo.get(2));
		paramTypes.add(0);
		params.add((String)fileInfo.get(4));
		paramTypes.add(0);
		
		if(!((String)fileInfo.get(6)).equals("")  && !(((String)fileInfo.get(7)).equals("")))
		{
			params.add((String)fileInfo.get(6));
			paramTypes.add(0);
			params.add((String)fileInfo.get(7));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransferFilesList", "Bank.java", "Bank", t, Logger.CRITICAL, (String)fileInfo.get(0));
		}

		return result;
	}

	public int checkTransactionDealRateRgtnExists(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
        ArrayList recordData			= new ArrayList();
		int result 						= -1;
		ArrayList  rgtnList				= new ArrayList();
		
		StringBuffer selectRgtnQry = new StringBuffer("SELECT rgtn FROM TransactionDealRate WHERE rgtn =  ? ");

		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			rgtnList = repository.getRepositoryItems(selectRgtnQry, params, paramTypes, groupId);
			if(rgtnList != null && rgtnList.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionReconciliation.java", "TransactionReconciliation", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectRgtnQry 	   = null;
		}
		return result;
	}


	public int insertTransactionDealRate(ArrayList addTxnInfo,ArrayList rgtnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = null;
		int result 				= -1;	
		int rgtnResult			= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)addTxnInfo.get(0));

	
		for(int x=0; x < rgtnData.size(); x=x+5)
		{
			rgtnResult = checkTransactionDealRateRgtnExists((String)rgtnData.get(x), (String)addTxnInfo.get(0));			

			if(rgtnResult!=-9)
			{
				insQry		= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				insQry.append("	INSERT INTO TransactionDealRate  ");      
				insQry.append("	(								 ");      
				insQry.append("				rgtn                 "); //0     
				insQry.append("	           ,sendGroupId          "); //1     
				insQry.append("	           ,sendCountryCode      "); //2     
				insQry.append("	           ,sendCurrencyCode     "); //3     
				insQry.append("	           ,recvCountryCode      "); //4     
				insQry.append("	           ,recvCurrencyCode     "); //5     
				insQry.append("	           ,bankId               "); //6     
				insQry.append("	           ,dealDate             "); //7    
				insQry.append("	           ,utlisationDate       "); //8     
				insQry.append("	           ,coverRate            "); //9     
				insQry.append("	           ,ticketNo             "); //10 
				insQry.append("	           ,margin               "); //11 
				insQry.append("	           ,defaultMarginFlat    "); //12 
				insQry.append("	           ,createdBy            "); //13 
				insQry.append("	           ,createdDate )        "); //14    
				insQry.append("	     VALUES                      ");      
				insQry.append("	     (                           ");      
				insQry.append("			?,						"); //	 rgtn            
				insQry.append("			?,						"); //0  groupId            
				insQry.append("			?,						"); //1  sendCountryCode            
				insQry.append("			?,						"); //2  sendCurrencyCode           
				insQry.append("			?,						"); //3  recvCountryCode            
				insQry.append("			?,						"); //4  recvCurrencyCode            
				insQry.append("			?,						"); //5              
				insQry.append("			" + currentdatetime + ",				"); //6             
				insQry.append("			" + currentdatetime + ",				"); //7              
				insQry.append("			?,						"); //8 //coverRate             
				insQry.append("			?,						"); //9  //ticketNo            
				insQry.append("			?,						"); //10              
				insQry.append("			?,						"); //11              
				insQry.append("			?,						"); //12  //createdby           
				insQry.append("			" + currentdatetime + " )				"); //13 
				
				params.add((String)rgtnData.get(x));//rgtn
				paramTypes.add(0);	
				params.add((String)addTxnInfo.get(0));//groupId
				paramTypes.add(0);
				params.add((String)addTxnInfo.get(1));//sendCountryCode
				paramTypes.add(0);
				params.add((String)addTxnInfo.get(2));//sendCurrencyCode
				paramTypes.add(0);
				params.add((String)addTxnInfo.get(3));//recvCountryCode
				paramTypes.add(0);
				params.add((String)addTxnInfo.get(4));//recvCurrencyCode
				paramTypes.add(0);
				params.add((String)addTxnInfo.get(6));//bankId
				paramTypes.add(0);
				params.add((String)rgtnData.get(x+1));//coverRate
				paramTypes.add(0);
				params.add((String)rgtnData.get(x+2));//ticketNo
				paramTypes.add(0);
				params.add((String)rgtnData.get(x+3));//margin
				paramTypes.add(0);
				params.add((String)rgtnData.get(x+4));//defaultMarginFlat
				paramTypes.add(0);
				params.add((String)addTxnInfo.get(5));//createdBY
				paramTypes.add(0);

				quries.add(insQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);			
			}
		}
		try
		{
			if (quries != null && quries.size() > 0)
			{
				result = repository.executeBatch(quries, paramsList, paramTypesList,(String)addTxnInfo.get(0));
			}
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getManualRecon", "TransactionQueries.java", "TransactionQueries", t, Logger.CRITICAL, (String)addTxnInfo.get(0));
		}
		finally
		{
			
			params     	= null;
			paramTypes 	= null;
			insQry 		= null;
			quries 		= null;
			paramsList  = null;
			paramTypesList  = null;
		}

		return result;
	}

	public ArrayList getTransferNo(String detailNo, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer("");
		
		int result                      = -1;

		selectRecordQry.append(" SELECT 					 ");
		selectRecordQry.append("		srNo,				 ");//0
		selectRecordQry.append("		transferNo,			 ");//1
		selectRecordQry.append("		amount,				 ");//2
		selectRecordQry.append("		srDtlNo				 ");//3
		selectRecordQry.append(" FROM 						 ");
		selectRecordQry.append("		TransferFileGenerationDetails ");
		selectRecordQry.append(" WHERE					     ");
		selectRecordQry.append("		srDtlNo =?		     ");

		params.add(detailNo);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
						
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransferNo", "TransferFileGenerate.java", "TransferFileGenerate", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			selectRecordQry = null;
		}
		
		return recordData;
	}
	
	public ArrayList getAchTransferFilesList(ArrayList fileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		String groupId =  (String)fileInfo.get(0);

		query.append(" SELECT										");
		query.append("		a.srNo,									");
		query.append("		a.countryCode,							");
		query.append("		a.currencyCode,							");
		query.append("		a.fileNumber,							");
		query.append("		a.fileType,								");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)",groupId) + ",	");
		query.append("		COUNT(b.srNo) AS transactionCount,		");
		query.append("		SUM(b.amount) AS transactionAmount,		");
		query.append("		c.ftpFileId,							");
		query.append("		c.fileStatus,							");
		query.append("		c.createdDate,							");
		query.append("		c.updatedDate							");
		query.append(" FROM											");
		query.append(" 		TransferFileGeneration a				");
		query.append(" LEFT JOIN FTPFileDetails c ON a.srNo = c.srNo,");
		query.append(" 		TransferFileGenerationDetails b		");
		query.append(" WHERE 										");
		query.append(" 		a.srNo			= b.srNo				");
		query.append(" AND	a.groupId		= ?						");
		query.append(" AND	a.countryCode	= ?						");
		query.append(" AND	a.currencyCode	= ?						");
		query.append(" AND	a.fileType		= ?						");
		query.append(" AND	c.fileStatus	IN	( "+((String)fileInfo.get(8))+" )");
		
		if(!((String)fileInfo.get(6)).equals("")  && !(((String)fileInfo.get(7)).equals("")))
		{
			query.append(" AND	a.createdDate between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	 ");				
		}

		query.append(" Group by									");
		query.append("		a.srNo, a.countryCode,				");
		query.append("		a.currencyCode, a.fileNumber,		");	
		query.append("		a.fileType, a.createdDate,			");
		query.append("		c.ftpFileId, c.fileStatus,			");
		query.append("		c.createdDate, c.updatedDate		");

		params.add((String)fileInfo.get(0));
		paramTypes.add(0);
		params.add((String)fileInfo.get(1));
		paramTypes.add(0);
		params.add((String)fileInfo.get(2));
		paramTypes.add(0);
		params.add((String)fileInfo.get(4));
		paramTypes.add(0);
		
		if(!((String)fileInfo.get(6)).equals("")  && !(((String)fileInfo.get(7)).equals("")))
		{
			params.add((String)fileInfo.get(6));
			paramTypes.add(0);
			params.add((String)fileInfo.get(7));
			paramTypes.add(0);
		}


		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAchTransferFilesList", "TransferFileGenerate.java", "TransferFileGenerate", t, Logger.CRITICAL, (String)fileInfo.get(0));
		}

		return result;
	}
	
	public ArrayList getTransferFileTxnDetails(String srNo, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT									");
		query.append("		a.rgtn,								");
		query.append("		a.statusCode,						");
		query.append("		b.sendLoginId,						");
		query.append("		b.bookingDate,						");
		query.append("		c.description,						");
		query.append("		b.txnRefNo							");
		query.append(" FROM										");
		query.append(" 		TransactionStatusDetails a,			");
		query.append("		Transactions b,						");
		query.append(" 		Status c							");
		query.append(" WHERE 									");
		query.append(" 		b.rgtn in (							");
		query.append(" 		SELECT transferno					");
		query.append(" 		FROM TransferFileGenerationDetails 	");
		query.append(" 		WHERE srno = ? )					");
		query.append(" AND	a.recordStatus ='A'					");
		query.append(" AND	a.rgtn = b.rgtn						");
		query.append(" AND	a.statusCode = c.statusCode			");
		query.append(" ORDER BY a.statusCode					");

		params.add(srNo.trim());
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransferFileTxnDetails", "TransferFileGenerate.java", "TransferFileGenerate", t, Logger.CRITICAL, groupId);
		}

		return result;
	}
	
	public ArrayList getTransferFileAchAccDetails(String srNo, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();

		query.append(" SELECT									");
		query.append("		a.achAccId ,						");
		query.append("		a.recordStatus,						");
		query.append("		a.loginId,							");
		query.append("		a.createdDate,						");
		query.append("		a.updatedDate,						");
		query.append("		a.updatedBy,						");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo 				");
		query.append(" FROM										");
		query.append(" 		ACHAccount a						");
		query.append(" WHERE 									");
		query.append(" 		a.achAccId in  (					");
		query.append(" 		SELECT transferno					");
		query.append(" 		FROM TransferFileGenerationDetails 	");
		query.append(" 		WHERE srno = ? )					");
		query.append(" ORDER BY a.recordStatus					");

		params.add(srNo.trim());
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransferFileAchAccDetails", "popupVerificationFileAccDetails.java", "popupVerificationFileAccDetails", t, Logger.CRITICAL, groupId);
		}

		return result;
	}
}
