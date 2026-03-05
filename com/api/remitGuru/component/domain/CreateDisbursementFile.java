package com.api.remitGuru.component.domain;

import java.util.ArrayList;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public abstract class CreateDisbursementFile {
	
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
		query.append(" 		DisbursementFileMetaData ");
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
		params.add((String)fileGenerateInfo.get(5));
		paramTypes.add(0);

		try
		{
			//Logger.log("getBankFileClassId query : "+query + " \n params : " +params , "CreateDisbursementFile.java", "CreateDisbursementFile", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileGenerateInfo.get(0));
			
			classId	= ((String [])result.get(0))[0];
		}
		catch(Throwable t)
		{
			classId = "";
			Logger.log("Error in getBankFileClassId", "CreateDisbursementFile.java", "CreateDisbursementFile", t, Logger.CRITICAL,(String)fileGenerateInfo.get(0));
		}
		finally
		{
			repository 	    = null;
			params 			= null;
			paramTypes 		= null;		
			query 			= null;
			result 			= null;
		}

		return classId;
	}
	
	public ArrayList getDisbursementFileData(ArrayList fileGenerateInfo)
	{
		com.api.remitGuru.component.util.dao.SQLRepository repository = new com.api.remitGuru.component.util.dao.SQLRepository();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();	
		String groupId = (String)fileGenerateInfo.get(0);
				
		query.append(" SELECT										");
		query.append("	b.rgtn,										");//0
		query.append("	c.sendCountryCode,							");//1
		query.append("	c.sendCurrencyCode,							");//2
		query.append("	c.sendAmount,								");//3
		query.append("	c.sendGroupId,								");//4
		query.append("	c.sendUserId,								");//5
		query.append("	c.sendLoginId,								");//6
		query.append("	" + rgUtil.convertDateFormat("CONVERT(varchar, c.bookingDate, 101)",groupId) + ",		");//7
		query.append("	d.firstName,								");//8
		query.append("	d.lastName,	                        		");//9
		query.append("	d.emailId,									");//10
		query.append("	d.telNo,									");//11
		query.append("	d.fax,										");//12
		query.append("	d.mobile,									");//13
		query.append("	REPLACE(REPLACE(d.address1, CHAR(13),' '), CHAR(10),' '),		");//14
		query.append("	REPLACE(REPLACE(d.address2, CHAR(13),' '), CHAR(10),' '),		");//15
		query.append("	REPLACE(REPLACE(d.address3, CHAR(13),' '), CHAR(10),' '),		");//16
		query.append("	d.street,									");//17
		query.append("	d.city,										");//18
		query.append("	d.countryCode,								");//19
		query.append("	d.state,									");//20
		query.append("	d.zip,										");//21
		query.append("	c.groupTxnFee,								");//22
		query.append("	c.custTxnFee,								");//23
		query.append("	c.conversionRate,							");//24
		query.append("	c.groupTxnSpread,							");//25
		query.append("	c.rgTxnSpread,								");//26
		query.append("	c.merchTxnSpread,							");//27
		query.append("	c.totalspread,								");//28
		query.append("	c.receiveModeCode,							");//29
		query.append("	c.recvFirstName,							");//30
		query.append("	c.recvMiddleName,							");//31
		query.append("	c.recvLastName,								");//32
		query.append("	c.recvCountryCode,							");//33
		query.append("	c.recvCurrencyCode,							");//34
		query.append("	f.payAmount,								");//35
		query.append("	c.recvBankName,								");//36
		query.append("	c.recvAccNumber,							");//37
		query.append("	c.recvMicr,									");//38
		query.append("	c.fircPurpose,								");//39
		query.append("	REPLACE(REPLACE(c.recvAddress, CHAR(13),' '), CHAR(10),' '),	");//40
		query.append("	c.recvState,								");//41
		query.append("	c.recvCity,									");//42
		query.append("	c.recvPinCode,								");//43
		query.append("	c.recvMobileNo,								");//44
		query.append("	c.recvEmailId,								");//45
		query.append("	g.country,	                        		");//46
		query.append("	" + rgUtil.convertDateFormat("CONVERT(varchar, f.payDate, 101)",groupId) + ",			");//47
		query.append("	f.statusCode,								");//48
		query.append("	f.conversionRateApplied,					");//49
		query.append("	h.receiveModeDesc,							");//50
		query.append("	" + rgUtil.convertDateFormat("CONVERT(varchar, c.bookingDate, 100)",groupId) + ",		");//51

		query.append(" 	d.passportNo,								"); //52
		query.append(" 	d.drivingLicenseNo,							"); //53
		query.append(" 	d.nin,										"); //54
		query.append(" 	c.recvBankBranch,							"); //55
		query.append(" 	c.recvBankCity,								"); //56
		query.append(" 	c.recvBankState,							"); //57
		query.append(" 	c.recvAccHolderName,						"); //58
		query.append(" 	c.recvIsSameBank,							"); //59     
		query.append(" 	c.recvNearestLogisticCity,					"); //60
		query.append(" 	i.RGTNCount,								"); //61
		query.append(" 	j.country,									"); //62
		query.append(" 	d.sin,										"); //63
		query.append(" 	d.uniqueIdentifierType,						"); //64
		query.append(" 	d.uniqueIdentifierValue,					"); //65
		query.append(" 	c.recvAccType,								"); //66
		query.append(" 	c.txnRefNo									"); //67

		query.append("FROM											");
		query.append("	DisbursementFileGeneration a,				");
		query.append("	DisbursementFileGenerationDtls b			");
		
		query.append("	LEFT Join (									");
		query.append("		SELECT rgtn,  COUNT(rgtn) RGTNCount FROM DisbursementFileGenerationDtls ");
		query.append("		WHERE									");
		query.append("			srNo  BETWEEN ? - 90 AND ?			");
		query.append("		GROUP BY rgtn HAVING COUNT(rgtn) > 1	");
		query.append("	) i ON i.rgtn = b.rgtn,						");
		
		query.append("	Transactions c,								");
		query.append("	Sender d,									");
		query.append("	TransactionStatusDetails f,					");
		query.append("	Country g,									");
		query.append("	Country j,									");
		query.append("	ReceiveMode h								");
		query.append("WHERE											");
		query.append("	a.srNo = b.srNo								");
		query.append("AND b.rgtn = c.rgtn							");
		query.append("AND c.sendUserId = d.userId					");
		//query.append("AND c.sendLoginId = d.loginId					");
		query.append("AND c.sendGroupId = d.groupId					");
		query.append("AND c.rgtn = f.rgtn							");
		query.append("AND c.recvCountry	= g.countryCode				");
		query.append("AND d.countryCode	= j.countryCode				");
		query.append("AND c.receiveModeCode= h.receiveModeCode		");
		query.append("AND f.recordStatus	= 'A'					");
		query.append("AND a.srNo			= ?						");
		query.append("AND a.groupId			= ?						");
		query.append("AND a.countryCode		= ?						");
		query.append("AND a.currencyCode	= ?						");
		query.append("AND a.fileType		= ?						");
		
		params.add((String)fileGenerateInfo.get(3)); //Sr No
		paramTypes.add(0);
		params.add((String)fileGenerateInfo.get(3)); //Sr No
		paramTypes.add(0);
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

		try
		{
			//Logger.log("getDisbursementFileData query : "+query + " \n params : " +params , "CreateDisbursementFile.java", "CreateDisbursementFile", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileGenerateInfo.get(0));
		}
		catch(Throwable t)
		{
			result = null;
			Logger.log("Error in getDisbursementFileData", "CreateDisbursementFile.java", "CreateDisbursementFile", t, Logger.CRITICAL,(String)fileGenerateInfo.get(0));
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
	
	
	public ArrayList getDisbursementFileDataWithBenefits(ArrayList fileGenerateInfo)
	{
		com.api.remitGuru.component.util.dao.SQLRepository repository = new com.api.remitGuru.component.util.dao.SQLRepository();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String groupId = (String)fileGenerateInfo.get(0);
				
		query.append(" SELECT										");
		query.append("	b.rgtn,										");//0
		query.append("	c.sendCountryCode,							");//1
		query.append("	c.sendCurrencyCode,							");//2
		query.append("	c.sendAmount,								");//3
		query.append("	c.sendGroupId,								");//4
		query.append("	c.sendUserId,								");//5
		query.append("	c.sendLoginId,								");//6
		query.append("	" + rgUtil.convertDateFormat("CONVERT(varchar, c.bookingDate, 101)",groupId) + ",		");//7
		query.append("	d.firstName,								");//8
		query.append("	d.lastName,	                        		");//9
		query.append("	d.emailId,									");//10
		query.append("	d.telNo,									");//11
		query.append("	d.fax,										");//12
		query.append("	d.mobile,									");//13
		query.append("	REPLACE(REPLACE(d.address1, CHAR(13),' '), CHAR(10),' '),	    ");//14
		query.append("	REPLACE(REPLACE(d.address2, CHAR(13),' '), CHAR(10),' '),	    ");//15
		query.append("	REPLACE(REPLACE(d.address3, CHAR(13),' '), CHAR(10),' '),		");//16
		query.append("	d.street,									");//17
		query.append("	d.city,										");//18
		query.append("	d.countryCode,								");//19
		query.append("	d.state,									");//20
		query.append("	d.zip,										");//21
		query.append("	c.groupTxnFee,								");//22
		query.append("	c.custTxnFee,								");//23
		query.append("	c.conversionRate,							");//24
		query.append("	c.groupTxnSpread,							");//25
		query.append("	c.rgTxnSpread,								");//26
		query.append("	c.merchTxnSpread,							");//27
		query.append("	c.totalspread,								");//28
		query.append("	c.receiveModeCode,							");//29
		query.append("	c.recvFirstName,							");//30
		query.append("	c.recvMiddleName,							");//31
		query.append("	c.recvLastName,								");//32
		query.append("	c.recvCountryCode,							");//33
		query.append("	c.recvCurrencyCode,							");//34
		query.append("	f.payAmount,								");//35
		query.append("	c.recvBankName,								");//36
		query.append("	c.recvAccNumber,							");//37
		query.append("	c.recvMicr,									");//38
		query.append("	c.fircPurpose,								");//39
		query.append("	REPLACE(REPLACE(c.recvAddress, CHAR(13),' '), CHAR(10),' '),								");//40
		query.append("	c.recvState,								");//41
		query.append("	c.recvCity,									");//42
		query.append("	c.recvPinCode,								");//43
		query.append("	c.recvMobileNo,								");//44
		query.append("	c.recvEmailId,								");//45
		query.append("	g.country,	                        		");//46
		query.append("	" + rgUtil.convertDateFormat("CONVERT(varchar, f.payDate, 101)",groupId) + ",			");//47
		query.append("	f.statusCode,								");//48
		query.append("	f.conversionRateApplied,					");//49
		query.append("	h.receiveModeDesc,							");//50
		query.append("	" + rgUtil.convertDateFormat("CONVERT(varchar, c.bookingDate, 100)",groupId) + ",		");//51

		query.append(" 	d.passportNo,								"); //52
		query.append(" 	d.drivingLicenseNo,							"); //53
		query.append(" 	d.nin,										"); //54
		query.append(" 	c.recvBankBranch,							"); //55
		query.append(" 	c.recvBankCity,								"); //56
		query.append(" 	c.recvBankState,							"); //57
		query.append(" 	c.recvAccHolderName,						"); //58
		query.append(" 	c.recvIsSameBank,							"); //59     
		query.append(" 	c.recvNearestLogisticCity,					"); //60
		query.append(" 	i.amount,									"); //61
		query.append(" 	c.txnRefNo,									"); //62
		query.append(" 	d.uniqueIdentifierType,						"); //63
		query.append(" 	d.uniqueIdentifierValue						"); //64		
		query.append("FROM											");
		query.append("	DisbursementFileGeneration a,				");
		query.append("	DisbursementFileGenerationDtls b,			");
		query.append("	Transactions c,								");
		query.append("	Sender d,									");
		query.append("	TransactionStatusDetails f,					");
		query.append("	Country g,									");
		query.append("	ReceiveMode h,								");
		query.append("	(SELECT rgtn, SUM(value) AS amount FROM PromoBenefits WHERE promoType ='ER' AND isActive in ('Y','P','R') GROUP BY rgtn) i	");
		query.append("WHERE											");
		query.append("	a.srNo = b.srNo								");
		query.append("AND b.rgtn = c.rgtn							");
		query.append("AND b.rgtn = i.rgtn							");
		query.append("AND c.sendUserId = d.userId					");
		//query.append("AND c.sendLoginId = d.loginId					");
		query.append("AND c.sendGroupId = d.groupId					");
		query.append("AND c.rgtn = f.rgtn							");
		query.append("AND c.recvCountry	= g.countryCode				");
		query.append("AND c.receiveModeCode= h.receiveModeCode		");
		query.append("AND f.recordStatus	= 'A'					");
		query.append("AND a.srNo			= ?						");
		query.append("AND a.groupId			= ?						");
		query.append("AND a.countryCode		= ?						");
		query.append("AND a.currencyCode	= ?						");
		query.append("AND a.fileType		= ?						");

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

		try
		{
			//Logger.log("getDisbursementFileData query : "+query + " \n params : " +params , "CreateDisbursementFile.java", "CreateDisbursementFile", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileGenerateInfo.get(0));
		}
		catch(Throwable t)
		{
			result = null;
			Logger.log("Error in getDisbursementFileData", "CreateDisbursementFile.java", "CreateDisbursementFile", t, Logger.CRITICAL,(String)fileGenerateInfo.get(0));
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
		query.append(" 	AND a.bankType		= 'D'	");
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
		params.add((String)fileGenerateInfo.get(5)); //Bank Id
		paramTypes.add(0);

		try
		{
			Logger.log("getBankDetails query : "+query + " \n params : " +params , "CreateDisbursementFile.java", "CreateDisbursementFile", null, Logger.INFO, (String)fileGenerateInfo.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileGenerateInfo.get(0));
		}
		catch(Throwable t)
		{
			result = null;
			Logger.log("Error in getBankDetails", "CreateDisbursementFile.java", "CreateDisbursementFile", t, Logger.CRITICAL,(String)fileGenerateInfo.get(0));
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
