/*
 * @(#)CreateTransferFile.java	5/3/2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.component.domain;

import java.util.ArrayList;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public abstract class CreateTransferFile {
	
	RGUtil rgUtil = new RGUtil();
	
	public abstract String downloadFile(ArrayList fileGenerateInfo);
	
	public static String getBankFileClassId(ArrayList fileGenerateInfo)
	{
		SQLRepository repository  		= new SQLRepository();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		String classId					= ""; 

		query.append(" 	SELECT						");
		query.append("		classId 				");
		query.append(" 	FROM						");
		query.append(" 		TransferFileMetaData	");
		query.append(" 	Where 						");
		query.append(" 		groupId			= ?		");
		query.append(" 	AND countryCode		= ?		");
		query.append(" 	AND currencyCode	= ?		");
		query.append(" 	AND bankId			= ?		");
		
		params.add((String)fileGenerateInfo.get(0));
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(1));
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(2));
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(6));
		paramTypes.add(0);

		try
		{
			Logger.log("getBankFileClassId query : "+query + " \n params : " +params , "CreateTransferFile.java", "CreateTransferFile", null, Logger.INFO,(String)fileGenerateInfo.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileGenerateInfo.get(0));
			
			classId	= ((String [])result.get(0))[0];
		}
		catch(Throwable t)
		{
			classId = "";
			Logger.log("Error in getBankFileClassId", "CreateTransferFile.java", "CreateTransferFile", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}
		finally
		{
			repository 	= null;
			params 		= null;
			paramTypes 	= null;		
			query 		= null;
			result 		= null;
		}

		return classId;
	}

	public ArrayList getTransferFileData(ArrayList fileGenerateInfo)
	{
		SQLRepository repository  		= new SQLRepository();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		if(((String)fileGenerateInfo.get(4)).equals("V"))
		{
			query.append(" SELECT									");
			query.append(" 		b.transferNo,						");//0
			query.append(" 		c.achAccId,							");
			query.append(" 		c.routingNumber,					");
			query.append(" 		c.accountNo,						");
			query.append(" 		c.accountType,						");
			query.append(" 		c.bankName,							");//5
			query.append(" 		c.accountHolder,					");
			query.append(" 		c.debitValue,						");
			query.append(" 		c.countryCode,						");
			query.append(" 		c.currencyCode,						");
			query.append(" 		c.creditValue,						");//10
			query.append(" 		c.creditValue2,						");//11
			query.append(" 		c.creditValue3,						");//12
			query.append(" 		c.debitValue,						");//13
			query.append(" 		c.groupId,							");
			query.append(" 		c.userId,							");
			query.append(" 		c.loginId,							");
			query.append(" 		c.createdDate,						");
			query.append(" 		d.firstName,						"); //18
			query.append(" 		d.lastName,							"); //19
			query.append(" 		b.srDtlNo							"); //20
			query.append(" FROM										");
			query.append(" 		TransferFileGeneration a,			");
			query.append(" 		TransferFileGenerationDetails b,	");
			query.append(" 		ACHAccount c,						");
			query.append(" 		Sender d							");
			query.append(" WHERE									");
			query.append(" 		a.srNo = b.srNo 					");
			query.append(" 	AND b.transferNo = c.achAccId 			");
			query.append(" 	AND c.groupId = d.groupId 				");
			query.append(" 	AND c.userId = d.userId 				");
			//query.append(" 	AND c.loginId = d.loginId 				");
			query.append(" 	AND a.srNo			= ?					");
			query.append(" 	AND a.groupId		= ?					");
			query.append(" 	AND a.countryCode	= ?					");
			query.append(" 	AND a.currencyCode	= ?					");
			query.append(" 	AND a.fileType		= ?					");

			params.add((String)fileGenerateInfo.get(3)); //Sr No
			paramTypes.add(0);
			params.add((String)fileGenerateInfo.get(0)); //GroupId
			paramTypes.add(0);
			params.add((String)fileGenerateInfo.get(1)); //Country Code
			paramTypes.add(0);
			params.add((String)fileGenerateInfo.get(2)); //Currency Code
			paramTypes.add(0);
			params.add((String)fileGenerateInfo.get(4)); //File Type
			paramTypes.add(0);

			//params.add((String)fileGenerateInfo.get(7)); // rgtn
			//paramTypes.add(0);
		}
		else
		{
			query.append(" 	SELECT									");
			query.append(" 		b.transferNo,						"); //0
			query.append(" 		e.achAccId,							");
			query.append(" 		e.routingNumber,					");
			query.append(" 		e.accountNo,						");
			query.append(" 		e.accountType,						");
			query.append(" 		e.bankName,							"); //5
			query.append(" 		e.accountHolder,					");
			query.append(" 		e.referenceNumber,					");
			query.append(" 		c.sendCountryCode,					");
			query.append(" 		c.sendCurrencyCode,					");
			query.append(" 		c.sendAmount,						"); //10
			query.append(" 		c.sendGroupId,						");
			query.append(" 		c.sendUserId,						");
			query.append(" 		c.sendLoginId,						");
			query.append(" 		c.bookingDate,						"); //14
			query.append(" 		d.firstName,						"); //15
			query.append(" 		d.lastName,							"); //16

			query.append(" 		d.emailId,							"); //17		
			query.append(" 		d.telNo,							"); //18		
			query.append(" 		d.fax,								"); //19		
			query.append(" 		d.mobile,							"); //20		
			query.append(" 		REPLACE(REPLACE(d.address1, CHAR(13),' '), CHAR(10),' '),	"); //21	
			query.append(" 		REPLACE(REPLACE(d.address2, CHAR(13),' '), CHAR(10),' '),	"); //22	
			query.append(" 		REPLACE(REPLACE(d.address3, CHAR(13),' '), CHAR(10),' '),	"); //23	
			query.append(" 		d.street,							"); //24		
			query.append(" 		d.city,								"); //25		
			query.append(" 		d.countryCode,						"); //26	
			query.append(" 		d.state,							"); //27		
			query.append(" 		d.zip,								"); //28         

			query.append(" 		c.groupTxnFee,						");   		
			query.append(" 		c.custTxnFee,						"); //30

			query.append(" 		c.conversionRate,					");
			query.append(" 		c.groupTxnSpread,					");		
			query.append(" 		c.rgTxnSpread,						");		
			query.append(" 		c.merchTxnSpread,					");		
			query.append(" 		c.totalspread,						");	//35

			query.append(" 		c.receiveModeCode,					");
			query.append(" 		c.recvFirstName,					");        	
			query.append(" 		c.recvMiddleName,					");        	
			query.append(" 		c.recvLastName,						");     

			query.append(" 		c.recvCountryCode,					");	//40	
			query.append(" 		c.recvCurrencyCode,					");
			query.append(" 		c.recvAmount,						");

			query.append(" 		c.recvBankName,						");
			query.append(" 		c.recvAccNumber,					");
			query.append(" 		c.recvMicr,							"); //45
			query.append(" 		c.fircPurpose,						");

			query.append(" 		REPLACE(REPLACE(c.recvAddress, CHAR(13),' '), CHAR(10),' '),	");
			query.append(" 		c.recvState,						");            	
			query.append(" 		c.recvCity,							");
			query.append(" 		c.recvPinCode,						"); //50	
			query.append(" 		c.recvMobileNo,						");
			query.append(" 		c.recvEmailId,						");

			query.append(" 		g.country,							");

			query.append(" 		" + rgUtil.convertDateFormat("CONVERT(varchar, f.payDate, 101)",(String)fileGenerateInfo.get(0)) + ",	");
			query.append(" 		f.statusCode,						"); //55
			query.append(" 		f.conversionRateApplied,			"); //56
			query.append(" 		h.receiveModeDesc,					"); //57
			query.append(" 		b.srDtlNo							"); //58

			query.append(" 	FROM									");
			query.append(" 		TransferFileGeneration a,			");
			query.append(" 		TransferFileGenerationDetails b,	");
			query.append(" 		Transactions c,						");
			query.append(" 		Sender d,							");
			query.append(" 		TxnAchDtls e,						");
			query.append(" 		TransactionStatusDetails f,			");
			query.append(" 		Country g,							");
			query.append(" 		ReceiveMode h						");
			query.append(" 	WHERE									");
			query.append(" 		a.srNo = b.srNo 					");
			query.append(" 	AND b.transferNo = c.rgtn 				");
			query.append(" 	AND c.sendGroupId = d.groupId 			");
			query.append(" 	AND c.sendUserId = d.userId 			");
			//query.append(" 	AND c.sendLoginId = d.loginId 			");
			query.append(" 	AND c.rgtn = e.rgtn 					");
			query.append(" 	AND c.rgtn = f.rgtn 					");
			query.append(" 	AND c.recvCountry	= g.countryCode		");
			query.append(" 	AND c.receiveModeCode= h.receiveModeCode		");
			query.append(" 	AND f.recordStatus	= 'A'				");
			query.append(" 	AND a.srNo			= ?					");
			query.append(" 	AND a.groupId		= ?					");
			query.append(" 	AND a.countryCode	= ?					");
			query.append(" 	AND a.currencyCode	= ?					");
			query.append(" 	AND a.fileType		= ?					");

			params.add((String)fileGenerateInfo.get(3)); //Sr No
			paramTypes.add(0);
			params.add((String)fileGenerateInfo.get(0)); //GroupId
			paramTypes.add(0);
			params.add((String)fileGenerateInfo.get(1)); //Country Code
			paramTypes.add(0);
			params.add((String)fileGenerateInfo.get(2)); //Currency Code
			paramTypes.add(0);
			params.add((String)fileGenerateInfo.get(4)); //File Type
			paramTypes.add(0);

			//params.add((String)fileGenerateInfo.get(7)); // rgtn
			//paramTypes.add(0);
		}

		try
		{
			Logger.log("getTransferFileData query : "+query + " \n params : " +params , "CreateTransferFile.java", "CreateTransferFile", null, Logger.INFO, (String)fileGenerateInfo.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileGenerateInfo.get(0));
		}
		catch(Throwable t)
		{
			result = null;
			Logger.log("Error in getTransferFileData", "CreateTransferFile.java", "CreateTransferFile", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}
		finally
		{
			repository 	= null;
			params 		= null;
			paramTypes 	= null;		
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getBankDetails(ArrayList fileGenerateInfo)
	{
		SQLRepository repository  		= new SQLRepository();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();		
			
		query.append(" 	SELECT						");
		query.append(" 		a.bankId,				");
		query.append(" 		b.bankName,				");
		query.append(" 		a.bankCode, 			");
		query.append(" 		a.accountHolder,		");
		query.append(" 	    a.routingNumber,		");
		query.append(" 	    a.accountNo,			");
		query.append(" 	    a.accountType			");
		query.append(" 	FROM						");
		query.append(" 		GroupBanks a,			");
		query.append(" 		Bank b					");
		query.append(" 	WHERE 						");
		query.append(" 		a.bankId = b.bankId 	");
		query.append(" 	AND a.bankType		= 'C'	");
		query.append(" 	AND a.groupId		= ?		");
		query.append(" 	AND a.countryCode	= ?		");
		query.append(" 	AND a.currencyCode	= ?		");
		query.append(" 	AND a.bankId		= ?		");
		
		params.add((String)fileGenerateInfo.get(0)); //GroupId
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(1)); //Country Code
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(2)); //Currency Code
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(6)); //Bank Id
		paramTypes.add(0);

		try
		{
			Logger.log("getBankDetails query : "+query + " \n params : " +params , "CreateTransferFile.java", "CreateTransferFile", null, Logger.INFO,(String)fileGenerateInfo.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileGenerateInfo.get(0));
		}
		catch(Throwable t)
		{
			result = null;
			Logger.log("Error in getBankDetails", "CreateTransferFile.java", "CreateTransferFile", t, Logger.CRITICAL, (String)fileGenerateInfo.get(0));
		}
		finally
		{
			repository 	= null;
			params 		= null;
			paramTypes 	= null;		
			query 		= null;			
		}

		return result;
	}

}
