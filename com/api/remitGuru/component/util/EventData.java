package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.webapi.entity.RemitAPIRequestDTO;
import com.api.remitGuru.webapi.entity.SenderDataResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionReceiptDataResponseDTO;
import com.api.remitGuru.webapi.entity.TransactionRefNoRequestDTO;
import com.api.remitGuru.webapi.service.Transactions;
import com.api.remitGuru.webapi.service.User;


//secure/admin/addEventMaster.jsp 
//secure/admin/modifyEventMaster.jsp
//secure/admin/addGroupEventMap.jsp

//Any changes in method select parameter, needs to be map with the drop down values in this pages
//First element of the select query must be a Group ID for text mailer
//Second element of the select query must be a Email ID for mailer
//Third element of the select query must be a mobile no for mailer

public class EventData {

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */
	public EventData(){
	
		RGUtil rgutil = new RGUtil();
		repository = (SQLRepository)(rgutil.getRepositoryObject());
	}
	
	public ArrayList getSenderDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		query.append(" SELECT					");
		query.append(" 		a.groupId,			");//0
		query.append(" 		a.emailId,			");//1
		query.append(" 		a.mobile,			");//2
		query.append(" 		a.userId,			");//3
		query.append(" 		a.smsFlag,			");//4	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		
	    if("ORACLE".equals(SQLRepository.getDatabaseType((String)eventData.get(0))))
		   query.append("            localTimeStamp,     ");
	    else if ("POSTGRE".equalsIgnoreCase(SQLRepository.getDatabaseType((String)eventData.get(0)))) {
		    query.append("            TO_CHAR(CURRENT_DATE, 'DD-MM-YYYY'), ");
	    }
	    else
    	   query.append("            FORMAT(GETDATE(), 'dd-MM-yyyy'),          ");
		 
	    if ("POSTGRE".equalsIgnoreCase(SQLRepository.getDatabaseType((String)eventData.get(0)))) {
	    	query.append("            '' AS filler1, ");
	 	   query.append("            '' AS filler2, ");
	    }
	    else
	    {
	    	query.append(" 		'' filler,			");
			query.append(" 		'' filler,			");
	    }
	   
		//query.append(" 		'' filler,			");//10
		query.append(" 		a.homePhoneNo,		");//10
		query.append(" 		a.firstName,		");//11		
		query.append(" 		a.middleName,		");//12
		query.append(" 		a.lastname,			");//13
		query.append(" 		b.loginId,			");//14
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.registrationDate, 105)", (String)eventData.get(0)) + "	,	"); //15
		query.append(" 		c.otpExpiryTime		");//16
	
		query.append(" FROM						");
		query.append(" 		Sender a, UserMaster b,GroupServices c		");
		query.append(" WHERE 					");
		query.append(" 	a.groupId = b.groupId	");
		query.append(" AND a.userId = b.userId 	");
		query.append(" AND a.groupId = c.groupId");
		query.append(" AND a.groupId	= ?		");

		params.add((String)eventData.get(0));
		paramTypes.add(0);
		
		if("IFR".equals((String)eventData.get(0)))
		{
			query.append(" AND	(CONVERT(varchar(100),a.userId) = CONVERT(varchar(100), ?) or b.loginId = ? or (b.cif is not null and b.cif = ?))		");
			
			params.add((String)eventData.get(1));
			paramTypes.add(0);
			params.add((String)eventData.get(1));
			paramTypes.add(0);
			params.add((String)eventData.get(1));
			paramTypes.add(0);
		}		
		else
		{
			query.append(" AND a.userId		= ?		");
			params.add((String)eventData.get(1));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getSenderDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		RGUtil.decryptRowData(result, 11 ,12, 13);

		return result;
	}
	
	public ArrayList getPreOtpDetails(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		String userId = (String)eventData.get(1);
		
		query.append(" SELECT						");
		query.append(" 		a.groupId,				");//0
		query.append(" 		a.emailId,				");//1
		query.append(" 		a.mobileNo,				");//2
		query.append(" 		a.userId,				");//3
		query.append(" 		'S' smsFlag,			");//4	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");//10
		query.append(" 		b.otpExpiryTime,	");//11
		query.append(" 		a.otpType,			");//12
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)eventData.get(0))))
		{
			query.append(" 		NVL(um.firstName,''),		");//13		
			query.append(" 		NVL(um.middleName,''),		");//14
			query.append(" 		NVL(um.lastname,'')			");//15
		}
		else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)eventData.get(0))))
		{
			query.append(" 		COALESCE (um.firstName,''),		");//13		
			query.append(" 		COALESCE (um.middleName,''),	");//14
			query.append(" 		COALESCE (um.lastname,'')		");//15
		}
		else
		{
			query.append(" 		isnull(um.firstName,''),		");//13		
			query.append(" 		isnull(um.middleName,''),		");//14
			query.append(" 		isnull(um.lastname,'')			");//15
		}
		
		query.append(" FROM						");
		query.append(" 		otp_pool a,			");
		query.append(" 		GroupServices b		");
		
		query.append(" 		LEFT JOIN   UserMaster   um ON b.groupId = um.groupId  AND um.userId = ?	");
		
		query.append(" WHERE					");
		query.append(" 		a.groupid = b.groupid 	");
		query.append(" AND a.groupId	= ?		");
		query.append(" AND a.otpId		= ?		");
		
		
		params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID) == null ? "" : CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
		paramTypes.add(0);			
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(8));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getPreOtpDetails query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		RGUtil.decryptRowData(result, 13 ,14, 15);

		return result;
	}
	
	public ArrayList bzGetSenderDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		query.append(" SELECT					");
		query.append(" 		a.groupId,			");//0
		query.append(" 		a.emailId,			");//1
		query.append(" 		a.mobile,			");//2
		query.append(" 		a.userId,			");//3
		query.append(" 		a.smsFlag,			");//4	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");//10
		query.append(" 		a.firstName,		");//11		
		query.append(" 		a.middleName,		");//12
		query.append(" 		a.lastname,			");//13	
		query.append(" 		a.loginId,			");//14
		query.append(" 		b.registeredBusinessName as registeredBusinessName,				");//15
		query.append(" 		b.tradingName as TradingName,				");//16
		query.append(" 		CASE WHEN cu.userId IS NULL THEN 'INDIVIDUAL' ELSE 'BUSINESS' END AS senderType,				");//17
		query.append(" 		CONCAT(c.FirstName,' ', c.MiddleName,' ',c.LastName) AS DirectorName,				");//18
		query.append(" 		c.emailId as DirectorEmailId,				");//19
		query.append(" 		b.emailId as businessEmailId				");//20
		query.append(" FROM						");
		query.append(" 		Sender a			");
		query.append(" 		INNER JOIN CompanyInfo b ON a.groupId = b.groupId	");
		query.append(" 			AND a.loginId = b.emailId	");
		query.append(" 		INNER JOIN companyDirectorInfo c ON a.groupId = c.groupId	");
		query.append(" 			AND a.loginId = c.emailId	");
		query.append(" 		LEFT JOIN UserMaster um ON um.groupId = a.groupId	");
		query.append(" 			AND um.loginId = a.loginId	");
		query.append(" 			AND um.userId = a.userId	");
		query.append(" 		LEFT JOIN CompanyUserMap cu ON um.groupid = cu.groupid	");
		query.append(" 			AND um.userId = cu.userId	");
		query.append(" 			AND um.loginId = cu.loginId	");
		query.append(" WHERE a.groupId	= ?		");
		query.append(" AND a.userId		= ?		");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getSenderDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}

		RGUtil.decryptRowData(result, 11 , 12 ,13);

		return result;
	}

	public ArrayList getACHAccountDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();

		query.append("	SELECT							");
		query.append("		a.groupId,					");
		query.append("		b.emailId,					");
		query.append(" 		b.mobile,					");//2
		query.append(" 		b.userId,					");//3
		query.append(" 		b.smsFlag,					");//4
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");//10
		query.append("		a.achAccId,					");
		query.append(" 		b.firstName,				");//12
		query.append(" 		b.middleName,				");//13
		query.append(" 		b.lastname,					");//14
		query.append("		a.countryCode,				");//15
		query.append("		a.currencyCode,				");
		query.append("		a.accountHolder,			");
		query.append("		a.bankName,					");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,			");
		//query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, ");
		query.append("		a.accountNo,				");//20
		query.append("		a.accountType,				");//21
		query.append("		a.processType				");//22
		query.append("	FROM							");
		query.append("		ACHAccount a,				");
		query.append("		Sender b					");
		query.append("	WHERE							");
		query.append("		a.groupId	= b.groupId		");
		query.append("	AND	a.userId	= b.userId		");
		//query.append("	AND	a.loginId	= b.loginId		");
		query.append("	AND a.groupId	= ?				");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);		
		
		if(((String)eventData.get(4) != null && !((String)eventData.get(4)).equals("")))
		{
			query.append("	AND a.achAccId	= ?			");
			params.add((String)eventData.get(4));
			paramTypes.add(0);
		}
		else
		{
			query.append(" AND a.userId		= ?			");
			params.add((String)eventData.get(1));
			paramTypes.add(0);
			
			query.append(" ORDER BY  a.createdDate DESC 	");
		}

		try
		{
			//Logger.log("In getACHAccountDetail query : " + query + "\n Param : " + params + "\n eventData : " + eventData, "EventData.java", "EventData", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getACHAccountDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		try
		{
			if(result != null && result.size() > 0)
			{
				for(int i=0; i<result.size(); i++)
				{
					String temp[] = result.get(i);
					String encAcchAccNo = temp[20] == null ? "" : temp[20];
					Logger.log("temp[20] before : "+temp[20], "EventData.java", "EventData", null, Logger.INFO);
					String decAcchAccNo = "";
					try
					{
						EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
						decAcchAccNo = encDec.decryptString(encAcchAccNo.trim());
						//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
					}
					catch(Throwable t)
					{
						decAcchAccNo = encAcchAccNo;
						Logger.log("Error while decrypting data : "+encAcchAccNo, "EventData.java", "EventData", t, Logger.CRITICAL);
					}
					temp[20] = decAcchAccNo.replaceAll("\\w(?=\\w{4})","*");
					Logger.log("temp[20] after : "+temp[20], "EventData.java", "EventData", null, Logger.INFO);
					result.set(i, temp);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccountDetail while decrypting account number : " + t, "EventData.java", "EventData", t, Logger.CRITICAL);
		}
		
		RGUtil.decryptRowData(result, 12 ,13, 14);
		
		return result;
	}
	
	public ArrayList getSenderAccountDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();

		query.append("	SELECT							");
		query.append("		a.groupId,					");
		query.append("		b.emailId,					");
		query.append(" 		b.mobile,					");//2
		query.append(" 		b.userId,					");//3
		query.append(" 		b.smsFlag,					");//4
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");//10
		query.append("		a.sendaccId,				");
		query.append(" 		b.firstName,				");//12
		query.append(" 		b.middleName,				");//13
		query.append(" 		b.lastname,					");//14
		query.append("		a.countryCode,				");//15
		query.append("		a.currencyCode,				");
		query.append("		a.accountHolder,			");
		query.append("		a.bankName,					");
		query.append("		a.accountNo	,				");//19
		query.append("		a.accountNo	,				");//20
		query.append("		a.sortCode					");//21
		query.append("	FROM							");
		query.append("		SenderAccount a,			");
		query.append("		Sender b					");
		query.append("	WHERE							");
		query.append("		a.groupId	= b.groupId		");
		query.append("	AND	a.userId	= b.userId		");
		query.append("	AND a.groupId	= ?				");
		query.append("  AND a.userId	= ?				");
		query.append("	AND a.sendaccId	= ?				");
		query.append(" ORDER BY  a.createdDate DESC 	");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);	
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		params.add((String)eventData.get(4));
		paramTypes.add(0);

		try
		{
			//Logger.log("In getACHAccountDetail query : " + query + "\n Param : " + params + "\n eventData : " + eventData, "EventData.java", "EventData", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getSenderAccountDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		try
		{
			if(result != null && result.size() > 0)
			{
				for(int i=0; i<result.size(); i++)
				{
					String temp[] = result.get(i);
					String encAcchAccNo = temp[20] == null ? "" : temp[20];
					Logger.log("temp[20] before : "+temp[20], "EventData.java", "EventData", null, Logger.INFO);
					String decAcchAccNo = "";
					try
					{
						EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
						decAcchAccNo = encDec.decryptString(encAcchAccNo.trim());
						//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
					}
					catch(Throwable t)
					{
						decAcchAccNo = encAcchAccNo;
						Logger.log("Error while decrypting data : "+encAcchAccNo, "EventData.java", "EventData", t, Logger.CRITICAL);
					}
					temp[20] = decAcchAccNo.replaceAll("\\w(?=\\w{4})","*");
					Logger.log("temp[20] after : "+temp[20], "EventData.java", "EventData", null, Logger.INFO);
					result.set(i, temp);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderAccountDetail while decrypting account number : " + t, "EventData.java", "EventData", t, Logger.CRITICAL);
		}
		
		RGUtil.decryptRowData(result, 12 ,13, 14, 17,19);
		
		return result;
	}


	public ArrayList getReceiverDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();

		query.append("	SELECT							");
		query.append("		a.groupId,					");
		query.append("		b.emailId,					");
		query.append(" 		b.mobile,					");//2
		query.append(" 		b.userId,					");//3
		query.append(" 		b.smsFlag,					");	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");//10
		query.append(" 		b.firstName,				");//11		
		query.append(" 		b.middleName,				");//12
		query.append(" 		b.lastname,					");//13
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.registrationDate, 105)",(String)eventData.get(0)) + ",		"); 	
		query.append("		a.firstName,				");//15
		query.append("		a.middleName,				");//16
		query.append("		a.lastName,					");//17
		query.append("		a.countryCode,				");
		query.append("		a.state,					");
		query.append("		a.city,						");//20
		query.append("		a.pinCode,					");
		query.append("		a.emailId,					");
		query.append("		a.mobile,					");//23
		query.append("		a.accNumber,				");//24
		query.append("		a.accType,					");//25
		query.append("		a.micr,						");
		query.append("		a.bankName,					");
		query.append("		a.bankBranch,				");
		query.append("		a.bankCity,					");
		query.append("		a.bankState,				");//30
		query.append("		a.nickName,					");//31
		query.append("		a.firstName,				");//32
		query.append("		a.middleName,				");//33
		query.append("		a.lastName,					");//34
		query.append("		a.accNumber,				");//35
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.registrationDate_tz, 105)",(String)eventData.get(0)) + ",		"); //36
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),GETDATE(), 105)",(String)eventData.get(0)) + "	"); //37
		query.append("	FROM							");
		query.append("		Receiver a,					");
		query.append("		Sender b					");
		query.append("	WHERE							");
		query.append("		a.groupId	= b.groupId		");
		query.append("	AND	a.userId	= b.userId		");
		//query.append("	AND	a.loginId	= b.loginId		");
		query.append("	AND a.groupId	= ?				");
		query.append("	AND a.userId	= ?				");
		//query.append("	AND a.loginid	= ?				");
		query.append("	AND a.nickName	= ?				");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		//params.add((String)eventData.get(2));
		//paramTypes.add(0);
		params.add((String)eventData.get(5));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getReceiverDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		if(result != null && result.size() > 0)
		{
			String temp[] = result.get(0);
			String encAcchAccNo = temp[35] == null ? "" : temp[35];
			Logger.log("temp[35] before : "+temp[35], "EventData.java", "EventData", null, Logger.INFO);
			String decAcchAccNo = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decAcchAccNo = encDec.decryptString(encAcchAccNo.trim());
				//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				decAcchAccNo = encAcchAccNo;
				Logger.log("Error while decrypting data : "+encAcchAccNo, "EventData.java", "EventData", t, Logger.CRITICAL);
			}
			temp[35] = decAcchAccNo.replaceAll("\\w(?=\\w{4})","*");
			//Logger.log("temp[24] after : "+temp[24], "EventData.java", "EventData", null, Logger.INFO);
			
			String firstName = temp[32] == null ? "" : temp[32];
			String lastName  = temp[34] == null ? "" : temp[34];
			
			Logger.log("temp[24] before : "+temp[24], "EventData.java", "EventData", null, Logger.INFO);
			
			String encFirstName = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				encFirstName = encDec.decryptString(firstName.trim());
				//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				encFirstName = firstName;
				Logger.log("Error while decrypting data : "+firstName, "EventData.java", "EventData", t, Logger.CRITICAL);
			}
			
			String encLastName = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				encLastName = encDec.decryptString(lastName.trim());
				//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				encLastName = firstName;
				Logger.log("Error while decrypting data : "+lastName, "EventData.java", "EventData", t, Logger.CRITICAL);
			}
			
			if(encFirstName.length() > 4)
				temp[32] = encFirstName.replaceAll("\\w(?=\\w{4})","*");
			else
				temp[32] = encFirstName.replaceAll("\\w(?=\\w{1})","*");
			
			if(encLastName.length() > 4)
				temp[34] = encLastName.replaceAll("\\w(?=\\w{4})","*");
			else
				temp[34] = encLastName.replaceAll("\\w(?=\\w{1})","*");
			
			//Logger.log("temp[24] after : "+temp[24], "EventData.java", "EventData", null, Logger.INFO);
			result.set(0, temp);
		}
		
		RGUtil.decryptRowData(result, 11 , 12 ,13, 15, 16 ,17 , 23, 24);

		return result;
	}
	
	public ArrayList bzGetReceiverDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();

		query.append("	SELECT							");
		query.append("		a.groupId,					");
		query.append("		b.emailId,					");
		query.append(" 		b.mobile,					");//2
		query.append(" 		b.userId,					");//3
		query.append(" 		b.smsFlag,					");	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");//10
		query.append(" 		b.firstName,				");//11
		query.append(" 		b.middleName,				");//12
		query.append(" 		b.lastname,					");//13
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.registrationDate, 105)",(String)eventData.get(0)) + ",		"); 	
		query.append("		a.firstName,				");//15
		query.append("		a.middleName,				");//16
		query.append("		a.lastName,					");//17
		query.append("		a.countryCode,				");
		query.append("		a.state,					");
		query.append("		a.city,						");//20
		query.append("		a.pinCode,					");
		query.append("		a.emailId,					");
		query.append("		a.mobile,					");//23
		query.append("		a.accNumber,				");//24
		query.append("		a.accType,					");//25
		query.append("		a.micr,						");
		query.append("		a.bankName,					");
		query.append("		a.bankBranch,				");
		query.append("		a.bankCity,					");
		query.append("		a.bankState,				");//30
		query.append("		a.nickName,					");//31
		query.append("		CASE WHEN cu.userId IS NULL THEN 'INDIVIDUAL' ELSE 'BUSINESS' END AS ReceiverType					");//32
		query.append("	FROM							");
		query.append("		Receiver a					");
		query.append("		INNER JOIN Sender b			");
		query.append("		ON a.groupId = b.groupId	");
		query.append("	AND	a.userId	= b.userId		");
		//query.append("	AND	a.loginId	= b.loginId		");
		query.append(" 	LEFT JOIN UserMaster um 		");
		query.append(" 		ON um.groupId = a.groupId	");
		query.append(" 	AND um.loginId = a.loginId		");
		query.append(" 	AND um.userId = a.userId		");
		query.append(" 	LEFT JOIN CompanyUserMap cu 	");
		query.append(" 		ON um.groupid = cu.groupid 	");
		query.append(" 	AND um.userId = cu.userId		");
		query.append(" 	AND um.loginId = cu.loginId		");
		query.append("	WHERE							");
		query.append("	a.groupId	= ?					");
		query.append("	AND a.userId	= ?				");
		//query.append("	AND a.loginid	= ?				");
		query.append("	AND a.nickName	= ?				");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		//params.add((String)eventData.get(2));
		//paramTypes.add(0);
		params.add((String)eventData.get(5));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getReceiverDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		if(result != null && result.size() > 0)
		{
			String temp[] = result.get(0);
			String encAcchAccNo = temp[24] == null ? "" : temp[24];
			Logger.log("temp[24] before : "+temp[24], "EventData.java", "EventData", null, Logger.INFO);
			String decAcchAccNo = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decAcchAccNo = encDec.decryptString(encAcchAccNo.trim());
				//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				decAcchAccNo = encAcchAccNo;
				Logger.log("Error while decrypting data : "+encAcchAccNo, "EventData.java", "EventData", t, Logger.CRITICAL);
			}
			temp[24] = decAcchAccNo.replaceAll("\\w(?=\\w{4})","*");
			//Logger.log("temp[24] after : "+temp[24], "EventData.java", "EventData", null, Logger.INFO);
			result.set(0, temp);
		}
		
		RGUtil.decryptRowData(result, 11 , 12 ,13, 15, 16 ,17, 23);

		return result;
	}
	
	public ArrayList getAlfanowTxnHistoryCountDtls(ArrayList eventData) {
		
		 ArrayList<String[]> result = new ArrayList<>();	    

		try
		{
			String[] tmp = new String[3];
	    
			if (eventData != null && eventData.size() > 10) {
				tmp[0] = (String) eventData.get(10); // FROM MAILBODY
			} else {
				tmp[0] = ""; 
			}

			tmp[1] = ""; 
			
			if (eventData != null && "ALN_COMPLIANCE_TXN_ALERT".equals((String)eventData.get(13))) {
				tmp[2] =  EnvProperties.getValue("COMPLIANCE_TXN_COUNT_SMS",(String)eventData.get(0)) == null ? 
						"" : EnvProperties.getValue("COMPLIANCE_TXN_COUNT_SMS",(String)eventData.get(0)); 
			}
			else {
				tmp[2] =  EnvProperties.getValue("TXN_COUNT_SMS_RECV_LIST",(String)eventData.get(0)) == null ? 
						"" : EnvProperties.getValue("TXN_COUNT_SMS_RECV_LIST",(String)eventData.get(0)); 
			}

			result.add(tmp);
		}
		catch (Exception e)
		{
			Logger.log("Error in getAlfanowTxnHistoryCountDtls() setting parameters : "+eventData, "EventData.java", "EventData", e, Logger.CRITICAL,(String)eventData.get(0));
		}
		return result;
	}

	public ArrayList getTransactionDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();

		String groupId = (String)eventData.get(0);
		query.append("	SELECT							");
		query.append("		a.sendGroupId,				");
		query.append("		b.emailId,					");
		query.append(" 		b.mobile,					");//2
		query.append(" 		b.userId,					");//3
		query.append(" 		b.smsFlag,					");	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		
		if("XR".equals(groupId))
		{	
			//	query.append(" 		'jayanta@fablefintech.com, vikas.saxena@xeopar.com' filler,					"); //7
			query.append(" 		'' filler,					"); //7
		}
		else
			query.append(" 		'' filler,					"); //7
		
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");//10
		query.append("		a.rgtn,						");
		query.append(" 		b.firstName,				");//12
		query.append(" 		b.middleName,				");//13
		query.append(" 		b.lastname,					");//14
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate, 105)",groupId) + ",			"); //15 
		query.append("		a.sendAmount,				"); 
		query.append("		a.recvNickName,				");
		query.append(" 		a.recvFirstName,			");//18
		query.append(" 		a.recvMiddleName,			");//19
		query.append(" 		a.recvLastName,				");//20
		query.append("		a.sendCurrencyCode,			");
		query.append("		c.payAmount,				");
		query.append("		a.recvCurrencyCode,			");
		query.append("		" + SQLRepository.getNullCheck(groupId) + "(d.userDescription , '') subStatus,		"); //24
		query.append("		b.address1,					"); //25
		query.append("		e.country,										"); //26
		query.append("		b.state,										"); //27
		query.append("		b.city,											"); //28
		query.append("		b.zip,											"); //29
		query.append("		recvBankName,									"); //30
		query.append("		recvBankBranch,									"); //31
		query.append("		a.groupTxnFee + a.custTxnFee AS Fee,			"); //32	
		query.append("		a.txnRefNo,										"); //33
		query.append("		c.conversionRate,								"); //34
		query.append("		c.totalspread,									"); //35
		query.append("		c.serviceTaxAmt,								"); //36
		query.append("		c.eduCessTaxAmt,								"); //37
		query.append("		c.highEduCessTaxAmt,							"); //38
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("		CAST(round(c.conversionrate -(c.conversionrate * c.totalspread),  1) AS DECIMAL(10, 2)),	"); //39
		} else {
			query.append("		CAST(ROUND(c.conversionRate-(c.conversionrate * c.totalspread),2,1) AS DECIMAL(10,2)),	"); //39
		}		
		query.append("		ROUND(c.serviceTaxAmt,0) + ROUND((c.eduCessTaxAmt+c.highEduCessTaxAmt),0),				"); //40
		query.append("		a.sendModecode,				"); //41
		query.append("		a.programCode,				"); //42
		query.append("		a.recvAmount,				"); //43
		query.append("		a.conversionRate,			"); //44
		query.append("		a.totalspread,				"); //45
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			query.append("		CAST(round(a.conversionrate -(a.conversionrate * a.totalspread),  1) AS DECIMAL(10, 2)),	"); //46
		} else {
			query.append("		CAST(ROUND(a.conversionRate-(a.conversionrate * a.totalspread),2,1) AS DECIMAL(10,2)),	"); //46
		}
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.expDeliveryDate, 105)",groupId) + ",		"); //47
		query.append("		replace(txnRefNo,'RXM',''),	"); //48
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),GETDATE(), 105)	",groupId) + ",				"); //49
		query.append("		b.address2,				"); //50
		query.append("		b.address3,				"); //51
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate_tz, 105)",groupId) + ",			"); //52
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.expDeliveryDate_tz, 105)",groupId) + ",		"); //53
		query.append("		a.txnamtPayable,										"); //54
		query.append("		a.enteredAmount,										"); //55
		query.append("		a.convSendAmount,										"); //56
		query.append("		a.FixedAmountFlag,										"); //57
		query.append("		f.programName,											"); //58
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN tc.accountNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN tc.accountNo	");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.accountNo		");
		query.append("			ELSE ''											");
		query.append("		END accountNo,										");//59
		query.append("		a.recvAccNumber	,									"); //60
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode='CIP' THEN tc.accountNo		");
		query.append("			WHEN a.sendModeCode='IBTR' THEN tc.accountNo	");
		query.append("			WHEN a.sendModeCode='ACH' THEN i.accountNo		");
		query.append("			ELSE ''											");
		query.append("		END accountNo,										");//61
		query.append("		a.recvAccNumber	,									"); //62
		query.append("		gs.FerExpiryDays,									"); //63
		query.append("		CASE												");
		query.append("			WHEN a.sendModeCode = 'CIP' THEN tc.bankName	");
		query.append("			WHEN a.sendModeCode = 'IBTR' THEN tc.bankName	");
		query.append("			WHEN a.sendModeCode='WIRE' THEN tc.bankName		");
		query.append("			WHEN a.sendModeCode='ACH' THEN tc.bankName		");
		query.append("			ELSE ''											");
		query.append("		END bankName	,									");//64
		query.append("		a.NETRATEAPPLIED,									");//65
		query.append("		gs.exchnageRateDecimals	,							");//66
		query.append("		gs.exRateRoundingOption,								");//67
		query.append("		um.loginid,											");//68
		query.append("		a.WISETRANSACTIONDID,								");//69
		query.append("		a.LULUTRANSACTIONID,								");//70
		query.append("		a.RATEEXPIRATIONTIME,								");//71
		query.append("		a.purposeDesc,										");//72
		query.append("		pa.promoId,											");//73
		query.append("		pa.promoCode,										");//74
		query.append("		pa.promoName,										");//74
		query.append("		pa.promoDesc										");//75
		query.append("	FROM							");
		query.append("		Transactions a				");
		query.append("		LEFT JOIN GrpCntCurSendModeProgram f ON f.groupId = a.sendGroupId  AND f.countryCode = a.sendCountryCode   AND f.currencyCode = a.sendCurrencyCode AND f.sendModeCode = a.sendModecode  AND f.programCode = a.programCode   ");
		query.append("			LEFT JOIN TxnCipDtls tc LEFT JOIN (select sendAccId,sortcode from senderaccount) o ON tc.sendAccId = o.sendAccId ON a.rgtn = tc.rgtn			");
		query.append("			LEFT JOIN TxnAchDtls i ON a.rgtn = i.rgtn  LEFT JOIN groupservices gs ON a.sendGroupId =gs.groupId 			");
		query.append("		LEFT JOIN (select pb.rgtn,pb.promoId,pm.promoCode,pm.promoName,pm.promoDesc from PromoBenefits pb ,				");
		query.append("		PromoMaster pm where pb.promoId=pm.promoId ) pa on pa.rgtn=a.rgtn,												");
		query.append("		Sender b,					");
		query.append("		TransactionStatusDetails c	");
		query.append("		LEFT JOIN SubStatus d ON d.subStatusCode = c.subStatusCode,   ");
		query.append("		Country e,				   ");
		query.append("		UserMaster um				");
		query.append("	WHERE							");
		query.append("		a.rgtn			= c.rgtn	");
		query.append("	AND	c.recordStatus	= 'A'		");
		query.append("	AND	a.sendGroupId	= b.groupId	");
		query.append("	AND	a.sendUserId	= b.userId	");
		query.append("	AND	a.sendGroupId	= um.groupId");
		query.append("	AND	a.sendUserId	= um.userId	");
		//query.append("	AND	a.sendLoginId	= b.loginId	");
		query.append("	AND b.countryCode	= e.countryCode	");
		query.append("	AND a.sendGroupId	= ?			");
		query.append("	AND a.rgtn			= ?			");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getTransactionDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		if(result != null && result.size() > 0)
		{
			String temp[] = result.get(0);
			String encSendAccNo = temp[59] == null ? "" : temp[59];
			Logger.log("temp[35] before : "+temp[35], "EventData.java", "EventData", null, Logger.INFO);
			String decSendAccNo = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decSendAccNo = encDec.decryptString(encSendAccNo.trim());
				//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				decSendAccNo = encSendAccNo;
				Logger.log("Error while decrypting data : "+encSendAccNo, "EventData.java", "EventData", t, Logger.CRITICAL);
			}
			temp[61] = decSendAccNo.replaceAll("\\w(?=\\w{4})","*");
			
			String encRecvAccNo = temp[60] == null ? "" : temp[60];
			Logger.log("temp[60] before : "+temp[60], "EventData.java", "EventData", null, Logger.INFO);
			String decRecvAccNo = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decRecvAccNo = encDec.decryptString(encRecvAccNo.trim());
				//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				decRecvAccNo = encSendAccNo;
				Logger.log("Error while decrypting data : "+encRecvAccNo, "EventData.java", "EventData", t, Logger.CRITICAL);
			}
			temp[62] = decRecvAccNo.replaceAll("\\w(?=\\w{4})","*");
			
			int exchnageRateDecimals = Integer.parseInt(temp[66] == null ? "2" : temp[66]);
			int exchangeRateRoundingOption = Integer.parseInt(temp[67] == null ? "3" : temp[67]);
			
			BigDecimal exRate = new BigDecimal(temp[65] == null ? "0.0" : temp[65]).setScale(exchnageRateDecimals, exchangeRateRoundingOption);
			
			temp[65] = ""+exRate;
			
			// format RATEEXPIRATIONTIME 
			String rateExpTime = temp[71] == null ? "" : temp[71];
			if(!rateExpTime.isEmpty() ) {
				rateExpTime = rateExpTime.replace("T"," ").replace("Z", "");
				temp[71] =  rateExpTime;
			}		
			
			//Logger.log("temp[24] after : "+temp[24], "EventData.java", "EventData", null, Logger.INFO);
			result.set(0, temp);
		}

		RGUtil.decryptRowData(result, 12 ,13, 14, 18 ,19, 20,59,60);

		return result;
	}
	
	public ArrayList getBatelcoTransactionDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		String groupId = (String)eventData.get(0);

		query.append("	SELECT							");
		query.append("		a.sendGroupId,				");
		query.append("		b.emailId,					");
		query.append(" 		b.mobile,					");//2
		query.append(" 		b.userId,					");//3
		query.append(" 		b.smsFlag,					");	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");//10
		query.append("		a.rgtn,						");
		query.append(" 		b.firstName,				");//12
		query.append(" 		b.middleName,				");//13
		query.append(" 		b.lastname,					");//14
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate, 105)",groupId) + ",			"); //15 
		query.append("		a.sendAmount,				"); 
		query.append("		a.recvNickName,				");
		query.append(" 		a.recvFirstName,			");//18
		query.append(" 		a.recvMiddleName,			");//19
		query.append(" 		a.recvLastName,				");//20
		query.append("		a.sendCurrencyCode,			");
		query.append("		c.payAmount,				");
		query.append("		a.recvCurrencyCode,			");
		query.append("		" + SQLRepository.getNullCheck(groupId) + "(d.userDescription , '') subStatus,		"); //24
		query.append("		b.address1,					"); //25
		query.append("		e.country,										"); //26
		query.append("		b.state,										"); //27
		query.append("		b.city,											"); //28
		query.append("		b.zip,											"); //29
		query.append("		recvBankName,									"); //30
		query.append("		recvBankBranch,									"); //31
		query.append("		a.groupTxnFee + a.custTxnFee AS Fee,			"); //32	
		query.append("		a.txnRefNo,										"); //33
		query.append("		c.conversionRate,								"); //34
		query.append("		c.totalspread,									"); //35
		query.append("		c.serviceTaxAmt,								"); //36
		query.append("		c.eduCessTaxAmt,								"); //37
		query.append("		c.highEduCessTaxAmt,							"); //38
		query.append("		CAST(ROUND(c.conversionRate-(c.conversionrate * c.totalspread),2,1) AS DECIMAL(10,2)),	"); //39
		query.append("		ROUND(c.serviceTaxAmt,0) + ROUND((c.eduCessTaxAmt+c.highEduCessTaxAmt),0),				"); //40
		query.append("		a.sendModecode,				"); //41
		query.append("		a.programCode,				"); //42
		query.append("		a.recvAmount,				"); //43
		query.append("		a.conversionRate,			"); //44
		query.append("		a.totalspread,				"); //45
		query.append("		CAST(ROUND(a.conversionRate-(a.conversionrate * a.totalspread),2,1) AS DECIMAL(10,2)),	"); //46
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.expDeliveryDate, 105)",groupId) + ",		"); //47
		query.append("		replace(a.txnRefNo,'RXM',''),	"); //48
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),GETDATE(), 105)	",groupId) + ",				"); //49
		query.append("		b.address2,				"); //50
		query.append("		b.address3,				"); //51
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate_tz, 105)",groupId) + ",			"); //52
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.expDeliveryDate_tz, 105)",groupId) + ",		"); //53
		query.append("		a.txnamtPayable,										"); //54
		query.append("		a.enteredAmount,										"); //55
		query.append("		a.convSendAmount,										"); //56
		query.append("		a.FixedAmountFlag,										"); //57
		query.append("		f.programName,											"); //58
		query.append("		 COALESCE(t.tfPin,tp.terrapayTxnRefNo,mg.mgTxnNo,hb.hblRefNo,us.usiRefNo,hp.helloPaisaRefNo,ez.ezRemitRefNo,sw.txnRefNo,ime.imeRefNo,arp.txnRefNo) as 'partnerTxnNo' ,"); //59
		query.append("		r.receiveModeDesc,										"); //60
		query.append(" " + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),c.updatedDate, 120)",groupId)+ ","); //61
		query.append(" " + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),c.updatedDate, 105)",groupId)+ ","); //62	
		query.append("	" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate, 120)",groupId) + ""); //63 
		query.append("	FROM							");
		query.append("		Transactions a				");
		query.append("		LEFT JOIN TransfastTransactionDetails t ON t.groupId = a.sendGroupId and t.rgtn = a.rgtn ");
		query.append("		LEFT JOIN TerrapayTransactionDetails tp ON tp.groupId = a.sendGroupId and tp.rgtn = a.rgtn ");
		query.append("		LEFT JOIN MoneygramTransactionDetails mg ON mg.groupId = a.sendGroupId and mg.rgtn = a.rgtn ");
		query.append(" 		LEFT JOIN HblTransactionDetails hb ON hb.groupId = a.sendGroupId and a.rgtn = hb.rgtn 		");
		query.append(" 		LEFT JOIN UsiMoneyTransactionDetails us ON us.groupId = a.sendGroupId and  a.rgtn = us.rgtn ");
		query.append(" 		LEFT JOIN HelloPaisaTransactionDetails hp ON hp.groupId = a.sendGroupId and  a.rgtn = hp.rgtn ");
		query.append(" 		LEFT JOIN EzRemitTransactionDetails ez ON ez.groupId = a.sendGroupId and  a.rgtn = ez.rgtn ");
		query.append(" 		LEFT JOIN swiftxtransactiondetails sw ON sw.groupId = a.sendGroupId and  a.rgtn = sw.rgtn ");
		query.append(" 		LEFT JOIN imeTransactionDetails ime ON ime.groupId = a.sendGroupId and  a.rgtn = ime.rgtn ");
		query.append(" 		LEFT JOIN arpTransactionDetails arp ON arp.groupId = a.sendGroupId and  a.rgtn = arp.rgtn ");
		query.append("		LEFT JOIN GrpCntCurSendModeProgram f ON f.groupId = a.sendGroupId  AND f.countryCode = a.sendCountryCode   AND f.currencyCode = a.sendCurrencyCode AND f.sendModeCode = a.sendModecode  AND f.programCode = a.programCode,   ");
		query.append("		Sender b,					");
		query.append("		TransactionStatusDetails c	");
		query.append("		LEFT JOIN SubStatus d ON d.subStatusCode = c.subStatusCode,   ");
		query.append("		Country e,				   ");
		query.append("		ReceiveMode r				");
		query.append("	WHERE							");
		query.append("		a.rgtn			= c.rgtn	");
		query.append("	AND	c.recordStatus	= 'A'		");
		query.append("	AND	a.sendGroupId	= b.groupId	");
		query.append("	AND	a.sendUserId	= b.userId	");
		query.append(" 	AND	a.receiveModeCode = r.receiveModeCode	");
		query.append("	AND b.countryCode	= e.countryCode			");
		query.append("	AND a.sendGroupId	= ?			");
		query.append("	AND a.rgtn			= ?			");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getBatelcoTransactionDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}

		RGUtil.decryptRowData(result, 12 ,13, 14, 18 ,19, 20);

		return result;
	}
	
	public ArrayList bzGetTransactionDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		String groupId = (String)eventData.get(0);
		
		String nullCheck = SQLRepository.getNullCheck(groupId);

		query.append("	SELECT							");
		query.append("		a.sendGroupId,				");
		query.append("		b.emailId,					");
		query.append(" 		b.mobile,					");//2
		query.append(" 		b.userId,					");//3
		query.append(" 		b.smsFlag,					");	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");//10
		query.append("		a.rgtn,						");
		query.append(" 		b.firstName,				");//12
		query.append(" 		b.middleName,				");//13
		query.append(" 		b.lastname,					");//14
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate, 105)",groupId) + ",			"); //15 
		query.append("		a.sendAmount,				"); 
		query.append("		a.recvNickName,				");
		query.append(" 		a.recvFirstName,			");//18	
		query.append(" 		a.recvMiddleName,			");//19
		query.append(" 		a.recvLastName,				");//20
		query.append("		a.sendCurrencyCode,			");
		query.append("		c.payAmount,				");
		query.append("		a.recvCurrencyCode,			");
		query.append("		" + nullCheck + "(d.userDescription , '') subStatus,		"); //24
		query.append("		b.address1,					"); //25
		query.append("		e.country,										"); //26
		query.append("		b.state,										"); //27
		query.append("		b.city,											"); //28
		query.append("		b.zip,											"); //29
		query.append("		recvBankName,									"); //30
		query.append("		recvBankBranch,									"); //31
		query.append("		a.groupTxnFee + a.custTxnFee AS Fee,			"); //32	
		query.append("		a.txnRefNo,										"); //33
		query.append("		c.conversionRate,								"); //34
		query.append("		c.totalspread,									"); //35
		query.append("		c.serviceTaxAmt,								"); //36
		query.append("		c.eduCessTaxAmt,								"); //37
		query.append("		c.highEduCessTaxAmt,							"); //38
		query.append("		CAST(ROUND(c.conversionRate-(c.conversionrate * c.totalspread),2,1) AS DECIMAL(10,2)),	"); //39
		query.append("		ROUND(c.serviceTaxAmt,0) + ROUND((c.eduCessTaxAmt+c.highEduCessTaxAmt),0),				"); //40
		query.append("		a.sendModecode,				"); //41
		query.append("		a.programCode,				"); //42
		query.append("		a.recvAmount,				"); //43
		query.append("		a.conversionRate,			"); //44
		query.append("		a.totalspread,				"); //45
		query.append("		CAST(ROUND(a.conversionRate-(a.conversionrate * a.totalspread),2,1) AS DECIMAL(10,2)),	"); //46
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.expDeliveryDate, 105)",groupId) + ",	"); //47
		query.append("		replace(txnRefNo,'RXM',''),	"); //48
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),GETDATE(), 105)",groupId) + "	,	"); //49
		query.append("		ci.registeredBusinessName AS registeredBusinessName,		"); //50
		query.append("		ci.tradingName AS TradingName,								"); //51
		query.append("		CASE WHEN cu.userId IS NULL THEN 'INDIVIDUAL' ELSE 'BUSINESS' END AS senderType,"); //52
		query.append("		" + nullCheck + "(id.invoiceNumber,'') AS InvoiceNumber,				"); //53
		query.append("		" + nullCheck + "(id.description,'') AS invoiceDescription,			"); //54
		query.append("		CONCAT(cdi.FirstName,' ', cdi.MiddleName,' ',cdi.LastName) AS DirectorName,		"); //55
		query.append("		cdi.emailId AS DirectorEmailId,			"); //56
		query.append("		ci.emailId AS businessEmailId,			"); //57
		query.append("		b.address2,			"); //58
		query.append("		b.address3,			"); //59
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate_tz, 105)",groupId) + ",		"); //60
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.expDeliveryDate_tz, 105)",groupId) + "	"); //61
		query.append("	FROM										");
		query.append("		Transactions a							");
		query.append("		INNER JOIN Sender b 					");
		query.append("				ON a.sendGroupId = b.groupId	");
		query.append("				AND	a.sendUserId = b.userId		");
		//query.append("				AND	a.sendLoginId = b.loginId	");
		query.append("		INNER JOIN TransactionStatusDetails c 	");
		query.append("				ON a.rgtn = c.rgtn				");
		query.append("		INNER JOIN Country e 					");
		query.append("		 		ON b.countryCode = e.countryCode ");
		query.append("		INNER JOIN CompanyInfo ci 				");
		query.append("		 		ON b.groupId = ci.groupId		");
		query.append("				AND b.loginId = ci.emailId		");
		query.append("		INNER JOIN companyDirectorInfo cdi 		");
		query.append("				ON b.groupId = cdi.groupId		");
		query.append("				AND b.loginId = cdi.emailId		");
		query.append("		LEFT JOIN SubStatus d    				");
		query.append("				ON d.subStatusCode = c.subStatusCode ");
		query.append("		LEFT JOIN UserMaster um    				");
		query.append("				ON um.groupId = b.groupId   	");
		query.append("				AND um.loginId = b.loginId 		");
		query.append("				AND um.userId = b.userId 		");
		query.append("		LEFT JOIN CompanyUserMap cu 			");
		query.append("				ON um.groupid = cu.groupid   	");
		query.append("				AND um.userId = cu.userId 		");
		query.append("				AND um.loginId = cu.loginId		");
		query.append("		LEFT JOIN TxnInvoiceDtls tid 			");
		query.append("				ON a.sendGroupId = tid.groupId  ");
		query.append("				AND a.rgtn = tid.rgtn			");
		query.append("				AND a.sendUserId = tid.userId 	");
		//query.append("				AND a.sendLoginId = tid.loginId ");
		query.append("		LEFT JOIN bzInvoiceDetails id 			");
		query.append("				ON tid.groupId = id.groupId  	");
		query.append("				AND tid.userId = id.userId		");
		query.append("				AND tid.loginId = id.loginId	");
		query.append("				AND tid.invoiceId = id.invId	");
		query.append("	WHERE							");
		query.append("		a.rgtn			= c.rgtn	");
		query.append("	AND	c.recordStatus	= 'A'		");		
		query.append("	AND a.sendGroupId	= ?			");
		query.append("	AND a.rgtn			= ?			");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getTransactionDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		RGUtil.decryptRowData(result, 12 ,13, 14, 18 ,19, 20);

		return result;
	}
	
	
	public ArrayList getTransactionReceiverDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		String groupId = (String)eventData.get(0);
		query.append("	SELECT							");
		query.append("		a.sendGroupId,				");
		query.append("		a.recvEmailId,				");
		query.append(" 		a.recvMobileNo,				");//2
		query.append(" 		b.userId,					");//3
		query.append(" 		b.smsFlag,					");	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");//10
		query.append("		a.rgtn,						");
		query.append(" 		b.firstName,				");//12
		query.append(" 		b.middleName,				");//13
		query.append(" 		b.lastname,					");//14
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate, 105)",groupId) + ",		"); //15 
		query.append("		a.sendAmount,				"); 
		query.append("		a.recvNickName,				");
		query.append(" 		a.recvFirstName,			");//18		
		query.append(" 		a.recvMiddleName,			");//19
		query.append(" 		a.recvLastName,				");//20
		query.append("		a.sendCurrencyCode,			");
		query.append("		c.payAmount,				");
		query.append("		a.recvCurrencyCode,			");
		query.append("		" + SQLRepository.getNullCheck(groupId) + "(d.userDescription , '') subStatus,		"); //24
		query.append("		recvBankName,				"); //25
		query.append("		recvBankBranch,				"); //26
		query.append("		a.personalMsg,				"); //27
		query.append("		a.groupTxnFee + a.custTxnFee AS Fee,				");//28
		query.append("		a.txnRefNo,					"); //29
		query.append("		c.conversionRate,								"); //30
		query.append("		c.totalspread,									"); //31
		query.append("		c.serviceTaxAmt,								"); //32
		query.append("		c.eduCessTaxAmt,								"); //33
		query.append("		c.highEduCessTaxAmt,							"); //34
		query.append("		CAST(ROUND(c.conversionRate-(c.conversionrate * c.totalspread),2,1) AS DECIMAL(10,2)),	"); //35
		query.append("		ROUND(c.serviceTaxAmt,0) + ROUND((c.eduCessTaxAmt+c.highEduCessTaxAmt),0),				"); //36
		query.append("		a.recvAmount,				"); //37
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate_tz, 105)",groupId) + "			"); //38
		query.append("	FROM							");
		query.append("		Transactions a,				");
		query.append("		Sender b,					");
		query.append("		TransactionStatusDetails c	");
		query.append("		LEFT JOIN SubStatus d ON d.subStatusCode = c.subStatusCode   ");
		query.append("	WHERE							");
		query.append("		a.rgtn			= c.rgtn	");
		query.append("	AND	c.recordStatus	= 'A'		");
		query.append("	AND	a.sendGroupId	= b.groupId	");
		query.append("	AND	a.sendUserId	= b.userId	");
		//query.append("	AND	a.sendLoginId	= b.loginId	");
		query.append("	AND a.sendGroupId	= ?			");
		query.append("	AND a.rgtn			= ?			");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getTransactionDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		RGUtil.decryptRowData(result, 12 ,13, 14, 18 ,19, 20);

		return result;
	}
	
	public ArrayList bzGetTransactionReceiverDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();

		String groupId = (String)eventData.get(0);
		String nullCheck = SQLRepository.getNullCheck(groupId);
		
		query.append("	SELECT							");
		query.append("		a.sendGroupId,				");
		query.append("		a.recvEmailId,				");
		query.append(" 		a.recvMobileNo,				");//2
		query.append(" 		b.userId,					");//3
		query.append(" 		b.smsFlag,					");	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");//10
		query.append("		a.rgtn,						");
		query.append(" 		b.firstName,				");//12
		query.append(" 		b.middleName,				");//13
		query.append(" 		b.lastname,					");//14
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate, 105)",groupId) + ",		"); //15 
		query.append("		a.sendAmount,				"); 
		query.append("		a.recvNickName,				");
		query.append(" 		a.recvFirstName,			");//18
		query.append(" 		a.recvMiddleName,			");//19
		query.append(" 		a.recvLastName,				");//20
		query.append("		a.sendCurrencyCode,			");
		query.append("		c.payAmount,				");
		query.append("		a.recvCurrencyCode,			");
		query.append("		" + nullCheck + "(d.userDescription , '') subStatus,		"); //24
		query.append("		recvBankName,				"); //25
		query.append("		recvBankBranch,				"); //26
		query.append("		a.personalMsg,				"); //27
		query.append("		a.groupTxnFee + a.custTxnFee AS Fee,				");//28
		query.append("		a.txnRefNo,					"); //29
		query.append("		c.conversionRate,								"); //30
		query.append("		c.totalspread,									"); //31
		query.append("		c.serviceTaxAmt,								"); //32
		query.append("		c.eduCessTaxAmt,								"); //33
		query.append("		c.highEduCessTaxAmt,							"); //34
		query.append("		CAST(ROUND(c.conversionRate-(c.conversionrate * c.totalspread),2,1) AS DECIMAL(10,2)),	"); //35
		query.append("		ROUND(c.serviceTaxAmt,0) + ROUND((c.eduCessTaxAmt+c.highEduCessTaxAmt),0),				"); //36
		query.append("		a.recvAmount,				"); //37
		query.append("		ci.registeredBusinessName AS registeredBusinessName,		"); //38
		query.append("		ci.tradingName AS TradingName,								"); //39
		query.append("		CASE WHEN cu.userId IS NULL THEN 'INDIVIDUAL' ELSE 'BUSINESS' END AS senderType,"); //40
		query.append("		" + nullCheck + "(id.invoiceNumber,'') AS InvoiceNumber,				"); //41
		query.append("		" + nullCheck + "(id.description,'') AS invoiceDescription,			"); //42
		query.append("		CONCAT(cdi.FirstName,' ', cdi.MiddleName,' ',cdi.LastName) AS DirectorName,		"); //43
		query.append("		cdi.emailId AS DirectorEmailId,			"); //44
		query.append("		ci.emailId AS businessEmailId,			"); //45
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate_tz, 105)",groupId) + "	"); //46
		query.append("	FROM										");
		query.append("		Transactions a							");
		query.append("		INNER JOIN Sender b 					");
		query.append("				ON a.sendGroupId = b.groupId	");
		query.append("				AND	a.sendUserId = b.userId		");
		//query.append("				AND	a.sendLoginId = b.loginId	");
		query.append("		INNER JOIN TransactionStatusDetails c 	");
		query.append("				ON a.rgtn = c.rgtn				");
		query.append("		INNER JOIN Country e 					");
		query.append("		 		ON b.countryCode = e.countryCode ");
		query.append("		INNER JOIN CompanyInfo ci 				");
		query.append("		 		ON b.groupId = ci.groupId		");
		query.append("				AND b.loginId = ci.emailId		");
		query.append("		INNER JOIN companyDirectorInfo cdi 		");
		query.append("				ON b.groupId = cdi.groupId		");
		query.append("				AND b.loginId = cdi.emailId		");
		query.append("		LEFT JOIN SubStatus d    				");
		query.append("				ON d.subStatusCode = c.subStatusCode ");
		query.append("		LEFT JOIN UserMaster um    				");
		query.append("				ON um.groupId = b.groupId   	");
		query.append("				AND um.loginId = b.loginId 		");
		query.append("				AND um.userId = b.userId 		");
		query.append("		LEFT JOIN CompanyUserMap cu 			");
		query.append("				ON um.groupid = cu.groupid   	");
		query.append("				AND um.userId = cu.userId 		");
		query.append("				AND um.loginId = cu.loginId		");
		query.append("		LEFT JOIN TxnInvoiceDtls tid 			");
		query.append("				ON a.sendGroupId = tid.groupId  ");
		query.append("				AND a.rgtn = tid.rgtn			");
		query.append("				AND a.sendUserId = tid.userId 	");
		//query.append("				AND a.sendLoginId = tid.loginId ");
		query.append("		LEFT JOIN bzInvoiceDetails id 			");
		query.append("				ON tid.groupId = id.groupId  	");
		query.append("				AND tid.userId = id.userId		");
		query.append("				AND tid.loginId = id.loginId	");
		query.append("				AND tid.invoiceId = id.invId	");
		query.append("	WHERE							");
		query.append("		a.rgtn			= c.rgtn	");
		query.append("	AND	c.recordStatus	= 'A'		");		
		query.append("	AND a.sendGroupId	= ?			");
		query.append("	AND a.rgtn			= ?			");		
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getTransactionDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		RGUtil.decryptRowData(result, 12 ,13, 14, 18 ,19, 20);

		return result;
	}
	
	public ArrayList getPasswordDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		query.append(" SELECT					");
		query.append(" 		groupId,			");//0
		query.append(" 		emailId,			");//1
		query.append(" 		mobile,				");//2
		query.append(" 		userId,				");//3
		query.append(" 		'S' smsFlag,		");	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");//10
		query.append(" 		firstName,			");//11		
		query.append(" 		middleName,			");//12
		query.append(" 		lastname,			");//13
		query.append(" 		'" + (String)eventData.get(6) + "',					");		
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),lastPasswordChangeDate, 105)",(String)eventData.get(0)) + ""); //15
		query.append(" FROM						");
		query.append(" 		UserMaster			");
		query.append(" WHERE groupId	= ?		");
		query.append(" AND userId		= ?		");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getPasswordDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		RGUtil.decryptRowData(result, 11 ,12, 13);

		return result;
	}	
	
	public ArrayList getReferralDetails(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		query.append(" SELECT					");
		query.append(" 		a.referrerGroupId,	");//0
		query.append(" 		a.referralEmailId,	");//1
		query.append(" 		a.referralMobile,	");//2
		query.append(" 		b.userId,			");//3		
		query.append(" 		b.smsFlag,			");
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");//10
		query.append(" 		a.referralId,		");//11
		query.append(" 		a.referralFirstName,");//12		
		query.append(" 		a.referralLastName,	");//13
		query.append(" 		a.referrerUserId,	");//14
		query.append(" 		b.firstName,		");//15		
		query.append(" 		b.lastname,			");//16
		query.append(" 		'" + EnvProperties.getValue("httpsecure", (String)eventData.get(0)) +"' URL				");//17
		query.append(" FROM						");
		query.append(" 		ReferralDetails	a,	");
		query.append(" 		Sender b			");		
		query.append(" WHERE a.referrerGroupId	= b.groupId		");
		query.append(" AND a.referrerUserId		= b.userId		");
		//query.append(" AND a.referrerLoginId	= b.loginId		");
		query.append(" AND b.groupId	= ?		");
		query.append(" AND a.referralId	= ?		");
				
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(7));
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getReferralDetails query : " + query + " params : " + params, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		RGUtil.decryptRowData(result, 12, 13, 15, 16);
	
		return result;
	}


	public ArrayList getReferrerDetails(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		query.append(" SELECT					");
		query.append(" 		a.referrerGroupId,	");//0
		query.append(" 		b.emailId,			");//1
		query.append(" 		b.mobile,			");//2
		query.append(" 		b.userId,			");//3		
		query.append(" 		b.smsFlag,			");
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");//10
		query.append(" 		b.firstName,		");//11	
		query.append(" 		b.lastname,			");//12
		query.append(" 		a.referralFirstName,");//13		
		query.append(" 		a.referralLastName,	");//14
		query.append(" 		a.referralEmailId,	");//15
		query.append(" 		a.referralId		");//16
		query.append(" FROM						");
		query.append(" 		ReferralDetails	a,	");
		query.append(" 		Sender b			");		
		query.append(" WHERE a.referrerGroupId	= b.groupId		");
		query.append(" AND a.referrerUserId		= b.userId		");
		//query.append(" AND a.referrerLoginId	= b.loginId		");
		query.append(" AND b.groupId	= ?		");
		query.append(" AND a.referralId	= ?		");
			
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(7));
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getReferralDetails query : " + query + " params : " + params, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
	
		RGUtil.decryptRowData(result, 11 ,12, 13, 14, 15);
		
		return result;
	}

	public ArrayList getRPSenderDetails(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		query.append(" SELECT					");
		query.append(" 		groupId,			");//0
		query.append(" 		emailId,			");//1
		query.append(" 		mobile,				");//2
		query.append(" 		a.userId,			");//3
		query.append(" 		a.smsFlag,			");	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");//10
		query.append(" 		a.firstName,		");//11	
		query.append(" 		a.middleName,		");//12
		query.append(" 		a.lastname,			");//13
		query.append(" 		rpId,				");		
		query.append(" 		amount,				");		
		query.append(" 		rpBookingDate,		");		
		query.append(" 		recvNickName,		");	//17
		query.append(" 		frequency,			");	//18
		query.append(" 		CASE				");	//19 Recurring period
		query.append(" 		WHEN frequency=30 THEN 'Monthly'				");
		query.append(" 		WHEN frequency=90 THEN 'Quaterly'				");
		query.append(" 		WHEN frequency=180 THEN 'Half Yearly'			");
		query.append(" 		WHEN frequency=365 THEN 'Yearly'				");
		query.append(" 		ELSE ''	END AS RecurringPeriod,					"); 
		query.append(" 		b.sendCurrencyCode								"); //20
		query.append(" FROM						");
		query.append(" 		Sender a,			");
		query.append(" 		RecurringPaymentsDetail b ");
		query.append(" WHERE						");
		query.append(" a.groupId = b.sendGroupId	");
		//query.append(" AND b.sendLoginId = a.loginId ");
		query.append(" AND b.sendUserId = a.userId	");
		query.append(" AND a.groupId	= ?			");
		query.append(" AND a.userId		= ?			");
		query.append(" AND rpId			= ?			");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		params.add((String)eventData.get(8));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getRPSenderDetails query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		RGUtil.decryptRowData(result, 11 ,12, 13);

		return result;
	}
	
	public ArrayList getSchTxnSenderDetails(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		query.append(" SELECT					");
		query.append(" 		groupId,			");//0
		query.append(" 		emailId,			");//1
		query.append(" 		mobile,				");//2
		query.append(" 		a.userId,			");//3
		query.append(" 		a.smsFlag,			");//4
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,			");//7
		query.append(" 		'' filler,			");//8
		query.append(" 		'' filler,			");//9
		query.append(" 		'' filler,			");//10
		query.append(" 		firstName,			");//11	
		query.append(" 		middleName,			");//12		
		query.append(" 		lastname,			");//13
		query.append(" 		strId,				");			
		query.append(" 		amount,				");		
		query.append(" 		srBookingDate,		");
		query.append(" 		recvNickName,		");	//17
		query.append(" 		frequency,			");	//18
		query.append(" 		CASE				");	//19 Recurring period
		query.append(" 		WHEN frequency=30 THEN 'Monthly'				");
		query.append(" 		WHEN frequency=90 THEN 'Quaterly'				");
		query.append(" 		WHEN frequency=180 THEN 'Half Yearly'			");
		query.append(" 		WHEN frequency=365 THEN 'Yearly'				");
		query.append(" 		ELSE ''	END AS RecurringPeriod,					");
		query.append(" 		b.sendCurrencyCode								"); //20
		query.append(" FROM						");
		query.append(" 		Sender a,			");
		query.append(" 		ScheduleTxnReminderDetail b			");
		query.append(" WHERE						");
		query.append(" a.groupId = b.sendGroupId	");
		//query.append(" AND b.sendLoginId = a.loginId	");
		query.append(" AND b.sendUserId = a.userId	");
		query.append(" AND a.groupId	= ?			");
		query.append(" AND a.userId		= ?			");
		query.append(" AND strId		= ?			");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		params.add((String)eventData.get(9));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getSchTxnSenderDetails query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}

		RGUtil.decryptRowData(result, 11 ,12, 13);
		
		return result;
	}
	
	public ArrayList getEscalltionMailContentDetails(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		//String loginId = (String)eventData.get(2);
			
		query.append(" SELECT					");
		query.append(" 		'" + (String)eventData.get(0) + "' filler, ");//0
		query.append(" 		'' filler,			");//1
		query.append(" 		'' filler,			");//2
		query.append(" 		'' filler,			");//3
		query.append(" 		'' filler,			");	
		query.append("		'"	+ (String)eventData.get(10) + "' mailBody,   ");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,	");//6
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler			");//10
				
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getEscalltionMailContentDetails query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		return result;
	}	
	
	public ArrayList getPreLoginMailDetails(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		String emailid = (String)eventData.get(11);
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			emailid = encDec.encryptString(emailid.trim());
		}
		catch(Throwable t)
		{
			Logger.log("Error while decrypting data : "+emailid, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		
		query.append(" SELECT					");
		query.append(" 		'" + (String)eventData.get(0) + "' filler, ");//0
		query.append(" 		'"	+ emailid + "' email,	");//1 email
		query.append(" 		'' filler,			");//2
		query.append(" 		'' filler,			");//3
		query.append(" 		'' filler,			");	
		query.append("		'"	+ (String)eventData.get(10) + "' mailBody,   ");//5	
		query.append(" 		'' mailBody2,		");//6
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler			");//10
				
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getEscalltionMailContentDetails query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		return result;
	}
	
	public ArrayList getRPSenderDetails1(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETRPSENDERDETAILS1";
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(2));
		paramTypes.add(0);
		params.add((String)eventData.get(8));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getRPSenderDetails1 query : " + queryName, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}

		return result;
	}
	
	public ArrayList getSenderDetail1(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETSENDERDETAIL1";
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(2));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getSenderDetail1 queryName : " + queryName, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}

		return result;
	}

	public ArrayList getReceiverDetail1(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETRECEIVERDETAIL1";
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		params.add((String)eventData.get(2));
		paramTypes.add(0);
		params.add((String)eventData.get(5));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getReceiverDetail1 queryName : " + queryName, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}
		
		if(result != null && result.size() > 0)
		{
			String temp[] = result.get(0);
			String encAcchAccNo = temp[24] == null ? "" : temp[24];
			Logger.log("temp[24] before : "+temp[24], "EventData.java", "EventData", null, Logger.INFO, (String)eventData.get(0));
			String decAcchAccNo = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decAcchAccNo = encDec.decryptString(encAcchAccNo.trim());
				//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				decAcchAccNo = encAcchAccNo;
				Logger.log("Error while decrypting data : "+encAcchAccNo, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
			}
			temp[24] = decAcchAccNo.replaceAll("\\w(?=\\w{4})","*");
			//Logger.log("temp[24] after : "+temp[24], "EventData.java", "EventData", null, Logger.INFO);
			result.set(0, temp);
		}

		return result;
	}

	public ArrayList getTransactionDetail1(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETTRANSACTIONDETAIL1";
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getTransactionDetail1 queryName : " + queryName, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}
		
		if(result != null && result.size() > 0)
		{
			String temp[] = result.get(0);
			String encAcchAccNo = temp[51] == null ? "" : temp[51];
			Logger.log("temp[51] before : "+temp[51], "EventData.java", "EventData", null, Logger.INFO, (String)eventData.get(0));
			String decAcchAccNo = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decAcchAccNo = encDec.decryptString(encAcchAccNo.trim());
				//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				decAcchAccNo = encAcchAccNo;
				Logger.log("Error while decrypting data : "+encAcchAccNo, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
			}
			temp[51] = decAcchAccNo.replaceAll("\\w(?=\\w{4})","*");
			//Logger.log("temp[51] after : "+temp[51], "EventData.java", "EventData", null, Logger.INFO);
			result.set(0, temp);
		}

		return result;
	}
	
	public ArrayList getTransactionReceiverDetail1(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETTRANSACTIONRECEIVERDETAIL1";
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getTransactionReceiverDetail1 queryName : " + queryName, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}

		return result;
	}
	
	public ArrayList getPasswordDetail1(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETPASSWORDDETAIL1";
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(2));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getPasswordDetail1 queryName : " + queryName, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}

		return result;
	}	
	
	public ArrayList getReferralDetails1(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETREFERRALDETAILS1";
				
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(7));
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getReferralDetails1 queryName : " + queryName + " params : " + params, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}
	
		return result;
	}


	public ArrayList getReferrerDetails1(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETREFERRERDETAILS1";
			
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(7));
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getReferrerDetails1 queryName : " + queryName + " params : " + params, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}
	
		return result;
	}

	public ArrayList getSchTxnSenderDetails1(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETSCHTXNSENDERDETAILS1";
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(2));
		paramTypes.add(0);
		params.add((String)eventData.get(9));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getSchTxnSenderDetails1 queryName : " + queryName, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}

		return result;
	}
	
	public ArrayList getACHAccountDetail1(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETACHACCOUNTDETAIL1";

		params.add((String)eventData.get(0));
		paramTypes.add(0);		
		
		params.add((String)eventData.get(4));
		paramTypes.add(0);

		try
		{
			//Logger.log("In getACHAccountDetail queryName : " + queryName + "\n Param : " + params + "\n eventData : " + eventData, "EventData.java", "EventData", null, Logger.INFO);
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getACHAccountDetail1 queryName : " + queryName, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}
		
		try
		{
			if(result != null && result.size() > 0)
			{
				for(int i=0; i<result.size(); i++)
				{
					String temp[] = result.get(i);
					String encAcchAccNo = temp[20] == null ? "" : temp[20];
					Logger.log("temp[20] before : "+temp[20], "EventData.java", "EventData", null, Logger.INFO, (String)eventData.get(0));
					String decAcchAccNo = "";
					try
					{
						EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
						decAcchAccNo = encDec.decryptString(encAcchAccNo.trim());
						//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
					}
					catch(Throwable t)
					{
						decAcchAccNo = encAcchAccNo;
						Logger.log("Error while decrypting data : "+encAcchAccNo, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
					}
					temp[20] = decAcchAccNo.replaceAll("\\w(?=\\w{4})","*");
					//Logger.log("temp[20] after : "+temp[20], "EventData.java", "EventData", null, Logger.INFO);
					result.set(i, temp);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccountDetail while decrypting account number : " + t, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}

		return result;
	}

	public ArrayList getACHAccountDetail2(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETACHACCOUNTDETAIL2";
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);		
		
		params.add((String)eventData.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("In getACHAccountDetail queryName : " + queryName + "\n Param : " + params + "\n eventData : " + eventData, "EventData.java", "EventData", null, Logger.INFO);
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getACHAccountDetail2 queryName : " + queryName, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}
		
		try
		{
			if(result != null && result.size() > 0)
			{
				for(int i=0; i<result.size(); i++)
				{
					String temp[] = result.get(i);
					String encAcchAccNo = temp[20] == null ? "" : temp[20];
					Logger.log("temp[20] before : "+temp[20], "EventData.java", "EventData", null, Logger.INFO, (String)eventData.get(0));
					String decAcchAccNo = "";
					try
					{
						EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
						decAcchAccNo = encDec.decryptString(encAcchAccNo.trim());
						//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
					}
					catch(Throwable t)
					{
						decAcchAccNo = encAcchAccNo;
						Logger.log("Error while decrypting data : "+encAcchAccNo, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
					}
					temp[20] = decAcchAccNo.replaceAll("\\w(?=\\w{4})","*");
					//Logger.log("temp[20] after : "+temp[20], "EventData.java", "EventData", null, Logger.INFO);
					result.set(i, temp);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccountDetail while decrypting account number : " + t, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}

		return result;
	}
	
	public ArrayList getTransactionDetailWithPoints(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		String groupId =  (String)eventData.get(0);
		query.append("	SELECT							");
		query.append("		a.sendGroupId,				");
		query.append("		b.emailId,					");
		query.append(" 		b.mobile,					");//2
		query.append(" 		b.userId,					");//3
		query.append(" 		b.smsFlag,					");	//4
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,					");//7
		query.append(" 		'' filler,					");//8
		query.append(" 		'' filler,					");//9
		query.append(" 		'' filler,					");//10
		query.append("		a.rgtn,						");//11
		query.append(" 		b.firstName,				");//12		
		query.append(" 		b.middleName,				");//13	
		query.append(" 		b.lastname,					");//14
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate, 105)",groupId) + ",		"); //15 
		query.append("		a.sendAmount,				");//16
		query.append("		a.recvNickName,				");//17
		query.append(" 		a.recvFirstName,			");//18		
		query.append(" 		a.recvMiddleName,			");//19
		query.append(" 		a.recvLastName,				");//20
		query.append("		a.sendCurrencyCode,			");
		query.append("		c.payAmount,				");
		query.append("		a.recvCurrencyCode,			");
		query.append("		" + SQLRepository.getNullCheck(groupId) + "(d.userDescription , '') subStatus,		"); //24
		query.append("		b.address1 ,				"); //25
		query.append("		e.country,										"); //26
		query.append("		b.state,										"); //27
		query.append("		b.city,											"); //28
		query.append("		b.zip,											"); //29
		query.append("		recvBankName,									"); //30
		query.append("		recvBankBranch,									"); //31
		query.append("		a.groupTxnFee + a.custTxnFee AS Fee,			"); //32	
		query.append("		a.txnRefNo,										"); //33
		query.append("		c.conversionRate,								"); //34
		query.append("		c.totalspread,									"); //35
		query.append("		c.serviceTaxAmt,								"); //36
		query.append("		c.eduCessTaxAmt,								"); //37
		query.append("		c.highEduCessTaxAmt,							"); //38
		query.append("		CAST(ROUND(c.conversionRate-(c.conversionrate * c.totalspread),2,1) AS DECIMAL(10,2)),	"); //39
		query.append("		ROUND(c.serviceTaxAmt,0) + ROUND((c.eduCessTaxAmt+c.highEduCessTaxAmt),0),				"); //40
		query.append("		a.sendModecode,				"); //41
		query.append("		a.programCode,				"); //42
		query.append("		a.recvAmount,				"); //43
		query.append("		a.conversionRate,			"); //44
		query.append("		a.totalspread,				"); //45
		query.append("		CAST(ROUND(a.conversionRate-(a.conversionrate * a.totalspread),2,1) AS DECIMAL(10,2)),	"); //46
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.expDeliveryDate, 105)",groupId) + ",	"); //47
		query.append("		replace(txnRefNo,'RXM',''),	"); //48
		query.append("	CASE WHEN a.sendModeCode='CIP'	THEN g.accHolderName 							");
		query.append("		 WHEN a.sendModeCode='IBTR' THEN b.firstName + '' + b.lastName 					");
		query.append("		 WHEN a.sendModeCode='WIRE' THEN b.firstName + '' + b.lastName 					");
		query.append("		 WHEN a.sendModeCode='ACH' OR a.sendModeCode='PAD'  THEN j.accountHolder END 'accountHolder',	"); //49
		query.append("	CASE WHEN a.sendModeCode='CIP'	THEN g.bankName 							");
		query.append("		 WHEN a.sendModeCode='IBTR' THEN g.bankName 							");
		query.append("		 WHEN a.sendModeCode='WIRE' THEN g.bankName 							");
		query.append("		 WHEN a.sendModeCode='ACH' OR a.sendModeCode='PAD'  THEN j.bankName END 'bankName',		"); //50
		query.append("	CASE WHEN a.sendModeCode='CIP'	THEN g.accountNo 							");
		query.append("		 WHEN a.sendModeCode='IBTR' THEN g.accountNo 							");
		query.append("		 WHEN a.sendModeCode='WIRE' THEN g.bankBranch							");
		query.append("		 WHEN a.sendModeCode='ACH' OR a.sendModeCode='PAD'  THEN j.accountNo END,			"); //51
		query.append("	" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),GETDATE(), 105)",groupId) + ",	"); //52		
		query.append("	k.loyaltyPts,			"); //53
		query.append("	k.exchangeRate,			"); //54
		query.append("	k.serviceTaxAmt,		"); //55
		query.append("	k.sendAmount,			"); //56
		query.append("	k.recvAmount,			"); //57
		query.append("	k.fcyAmtSplit,			"); //58
		query.append("	k.destAmtSplit,			"); //59
		query.append("	k.claimType,			"); //60
		query.append("	k.custCategory,			"); //61
		query.append("	k.promoType,			"); //62
		query.append("	k.promoValue,			"); //63
		query.append("	k.promoCode,			"); //64
		query.append("	k.loyaltyType,			"); //65
		query.append("	k.exRateWithoutPromo,	"); //66
		query.append("	CAST(ROUND((c.payAmount / a.sendAmount),2,1) AS DECIMAL(10,2)),	"); //67
		query.append("	" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),m.authorizedDate , 105)",groupId) + ",	"); //68
		query.append("	b.address2,	"); //69
		query.append("	b.address3,	"); //70
		query.append("	" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.bookingDate_tz, 105)",groupId) + ",		"); //71
		query.append("	" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.expDeliveryDate_tz, 105)",groupId) + "	"); //72
		query.append("	FROM							");
		query.append("		Transactions a				");
		query.append("			LEFT JOIN TxnCipDtls g  ON a.rgtn = g.rgtn	");
		//query.append("			LEFT JOIN TxnIbtrDtls h ON a.rgtn = h.rgtn	");
		//query.append("			LEFT JOIN TxnWireDtls i ON a.rgtn = i.rgtn	");
		query.append("			LEFT JOIN TxnAchDtls j  ON a.rgtn = j.rgtn	");
		query.append("			LEFT JOIN TxnAmtCollectionStatusDetails m ON a.rgtn = m.rgtn,		");
		query.append("		Sender b,					");
		query.append("		TransactionStatusDetails c	");
		query.append("		LEFT JOIN SubStatus d ON d.subStatusCode = c.subStatusCode,   ");
		query.append("		Country e,				   ");
		query.append("		TxnDtls k				   ");
		query.append("	WHERE							");
		query.append("		a.rgtn			= c.rgtn	");
		query.append("	AND	c.recordStatus	= 'A'		");
		query.append("	AND	a.sendGroupId	= b.groupId	");
		query.append("	AND	a.sendUserId	= b.userId	");
		//query.append("	AND	a.sendLoginId	= b.loginId	");
		query.append("	AND b.countryCode	= e.countryCode	");
		query.append("	AND	a.rgtn			= k.rgtn	");
		query.append("	AND a.sendGroupId	= ?			");
		query.append("	AND a.rgtn			= ?			");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(3));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getTransactionDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		if(result != null && result.size() > 0)
		{
			String temp[] = result.get(0);
			String encAcchAccNo = temp[51] == null ? "" : temp[51];
			Logger.log("temp[51] before : "+temp[51], "EventData.java", "EventData", null, Logger.INFO, (String)eventData.get(0));
			String decAcchAccNo = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decAcchAccNo = encDec.decryptString(encAcchAccNo.trim());
				//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				decAcchAccNo = encAcchAccNo;
				Logger.log("Error while decrypting data : "+encAcchAccNo, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
			}
			temp[51] = decAcchAccNo.replaceAll("\\w(?=\\w{4})","*");
			//Logger.log("temp[51] after : "+temp[51], "EventData.java", "EventData", null, Logger.INFO);
			result.set(0, temp);
		}

		RGUtil.decryptRowData(result, 12 ,13, 14, 18, 19, 20);
		
		return result;
	}
	
	public ArrayList getAgencyValidityReminderDetails(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		String validityReminderDays = EnvProperties.getValue("SCHEDULE_AGENCY_VALIDITY_REMINDER_MAIL_DAYS", (String)eventData.get(0));
		if(validityReminderDays ==null || validityReminderDays.isEmpty()) {
			return null;
		}
		
		String[] dayDifference = validityReminderDays.split(",");
		if(dayDifference.length <= 0) {
			return null;
		}
		
		query.append(" SELECT									");
		query.append("		groupId,							");
		query.append("		emailId,							");
		query.append(" 		mobile,								");//2
		query.append(" 		agencyId,							");//3
		query.append(" 		'S' smsFlag,						");//4	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,							");//7
		query.append(" 		'' filler,							");//8
		query.append(" 		'' filler,							");//9
		query.append(" 		'' filler,							");//10
	
		query.append("		AGENCYID,							");
		query.append("		AGENCYNAME,							");
		query.append("		AGENCYDISPLAYNAME,					");
		query.append("		VALIDFROM,							");
		query.append("		VALIDTO,							");	
		query.append("		CREATEDDATE,						");	
		query.append("		ISACTIVE,							");
		query.append("		DATEDIFF(day, GETDATE(), VALIDTO) as dayDiff ");
		query.append("	FROM											");
		query.append("		AgencyMaster								");
		query.append("	WHERE											");
		query.append("	(												");
		for (int i = 0; i < dayDifference.length; i++) {
			query.append("	DATEDIFF(day, GETDATE(), VALIDTO) = ").append(dayDifference[i]).append("  ");
			query.append("OR");
		}
		query.setLength(query.length() - 2); // remove extra OR after completion of for loop
		query.append("	)												");		
		query.append("		AND	groupId = ?									");
		query.append(" 		AND	isActive='Y'								");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getSchTxnSenderDetails query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}

		// RGUtil.decryptRowData(result, 11 ,12, 13);
		
		return result;
	}
	
	public ArrayList getSenderExchangeRateDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)eventData.get(0))))
			query.append(" SELECT								");
		else
			query.append(" SELECT TOP 1							");

		query.append(" 		a.groupId,			");//0
		query.append(" 		a.emailId,			");//1
		query.append(" 		a.mobile,			");//2
		query.append(" 		a.userId,			");//3
		query.append(" 		a.smsFlag,			");//4	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");//10
		query.append(" 		b.userId,			");//11
		query.append(" 		b.createdDate,		");//12
		query.append(" 		b.expiryDate,		");//13
		query.append(" 		b.createdDate_tz	");//14
		query.append(" FROM						");
		query.append(" 		Sender a, UserExchangeRate b		");
		query.append(" WHERE 					");
		query.append(" 	a.groupId = b.groupId	");
		query.append(" AND a.userId = b.userId 	");
		query.append(" AND b.groupId	= ?		");
		query.append(" AND b.userId		= ?		");
		query.append(" order by createdDate desc");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)eventData.get(0))))
			query.append("  FETCH FIRST 1 rows only  			");

		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getSenderDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		if(result != null && result.size() > 0)
		{
			String temp[] = result.get(0);
			
			String crtDate 	  = temp[12] == null ? "" : temp[12];
			String crtDate_tz = temp[14] == null ? "" : temp[14];
			String strGroupId =  (String)eventData.get(0);
			
			String UKTimeZone = "GMT";
			
			RGUtil rgutil = new RGUtil();
			
			if("IUK".equals(strGroupId))
				UKTimeZone = rgutil.getUKTimeZone(crtDate,crtDate_tz,  "yyyy-MM-dd HH:mm:ss.SSS",strGroupId);
			
			if("IUK".equals(strGroupId))
				crtDate_tz = RGUtil.getStringFomattedDate("dd/MM/yyyy, HH:mm '" + UKTimeZone + "'", crtDate_tz,"yyyy-MM-dd hh:mm:sss");
			else 
				crtDate_tz = RGUtil.getStringFomattedDate("yyyy-MM-dd hh:mm a", crtDate_tz,"yyyy-MM-dd hh:mm:sss");
			
			temp[14] = crtDate_tz;
			
			result.set(0, temp);
		}
		
		return result;
	}
	
	public ArrayList getUserDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		query.append(" SELECT					");
		query.append(" 		a.groupId,			");//0
		query.append(" 		a.emailId,			");//1
		query.append(" 		a.mobile,			");//2
		query.append(" 		a.userId,			");//3
		query.append(" 		'',					");//4	smsFlag
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");//10
		query.append(" 		a.firstName,		");//11		
		query.append(" 		a.middleName,		");//12
		query.append(" 		a.lastname,			");//13
		query.append(" 		a.loginId			");//14
		query.append(" FROM						");
		query.append(" 		UserMaster a		");
		query.append(" WHERE 					");
		query.append(" 	   a.groupId  = ?		");
		query.append(" AND a.userId	  = ?		");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getSenderDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		RGUtil.decryptRowData(result, 11 ,12, 13);

		return result;
	}
	
	public ArrayList getRequestMoneyDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();

		query.append("	SELECT							");
		query.append("		groupId,					");
		query.append("		emailId,					");
		query.append(" 		recvMobileNo,				");//2
		query.append(" 		userId,						");//3
		query.append(" 		'' filler,					");	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");
		query.append(" 		'' filler,					");//10
		query.append(" 		recvFirstName,				");//11
		query.append(" 		recvLastName				");//12
		query.append("	FROM							");
		query.append("		RequestMoney a				");
		query.append("	WHERE							");
		query.append("	 	groupId	= ?					");
		query.append("	AND userId	= ?					");
		query.append("	AND rmId	= ?					");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		params.add((String)eventData.get(9));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
			
			RGUtil.decryptRowData(result, 11 , 12);
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getReceiverDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		return result;
	}
	
	public ArrayList getSenderDetailForRateAlert(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		query.append(" SELECT					");
		query.append(" 		a.groupId,			");//0
		query.append(" 		a.emailId,			");//1
		query.append(" 		a.mobile,			");//2
		query.append(" 		a.userId,			");//3
		query.append(" 		a.smsFlag,			");//4	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'"	+ (String)eventData.get(9) + "' exrateId,			");//7
		query.append(" 		'"	+ (String)eventData.get(8) + "' exRate,				");//8
		query.append(" 		'' filler,			");
		//query.append(" 		'' filler,			");//10
		query.append(" 		a.homePhoneNo,		");//10
		query.append(" 		a.firstName,		");//11		
		query.append(" 		a.middleName,		");//12
		query.append(" 		a.lastname,			");//13
		query.append(" 		b.loginId,			");//14
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),a.registrationDate, 105)", (String)eventData.get(0)) + "	,	"); //15
		query.append(" 		c.otpExpiryTime,	");//16
		query.append(" 		a.countryCode,		");//17
		query.append(" 		d.currencyCode,		");//18
		query.append(" 		CONVERT(DATE, GETDATE(), 102) 'Current Date' ");//19
	
		query.append(" FROM						");
		query.append(" 		Sender a left join GroupCountryCurrency d on d.countryCode=a.countryCode and d.isActive='Y' and d.groupId=a.groupId, UserMaster b,GroupServices c	");
		query.append(" WHERE 					");
		query.append(" 	a.groupId = b.groupId	");
		query.append(" AND a.userId = b.userId 	");
		query.append(" AND a.groupId = c.groupId");
		query.append(" AND a.groupId	= ?		");

		params.add((String)eventData.get(0));
		paramTypes.add(0);
		
		if("IFR".equals((String)eventData.get(0)))
		{
			query.append(" AND	(CONVERT(varchar(100),a.userId) = CONVERT(varchar(100), ?) or b.loginId = ? or (b.cif is not null and b.cif = ?))		");
			
			params.add((String)eventData.get(1));
			paramTypes.add(0);
			params.add((String)eventData.get(1));
			paramTypes.add(0);
			params.add((String)eventData.get(1));
			paramTypes.add(0);
		}		
		else
		{
			query.append(" AND a.userId		= ?		");
			params.add((String)eventData.get(1));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getSenderDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		RGUtil.decryptRowData(result, 11 ,12, 13);

		return result;
	}
	
	public ArrayList getAgencyDts(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		 
		
		query.append(" SELECT									");
		query.append("		groupId,							");
		query.append("		emailId,							");
		query.append(" 		mobile,								");//2
		query.append(" 		agencyId,							");//3
		query.append(" 		'S' smsFlag,						");//4	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,							");//7
		query.append(" 		'' filler,							");//8
		query.append(" 		'' filler,							");//9
		query.append(" 		'' filler,							");//10
	
		query.append("		AGENCYID,							");//11
		query.append("		AGENCYNAME,							");//12
		query.append("		AGENCYDISPLAYNAME,					");//13
		query.append("		VALIDFROM,							");//14
		query.append("		VALIDTO,							");//15	
		query.append("		CREATEDDATE,						");//16	
		query.append("		ISACTIVE,							");//17
		query.append(" 		UNIQUEIDENTIFIERVALUE				");//18
 		query.append("	FROM									");
		query.append("		AgencyMaster						");
		query.append("	WHERE									");		
		query.append("			groupId = ?						");
 		query.append(" AND	agencyId = ? 						");
		
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getAgencyDts query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}

 		
		return result;
	}
	
	public ArrayList getBranchDts(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		 
		
		query.append(" SELECT									");
		query.append("		groupId,							");//0
		query.append("		emailId,							");//1
		query.append(" 		mobile,								");//2
		query.append(" 		agencyId,							");//3
		query.append(" 		branchId,							");//4
		query.append(" 		'S' smsFlag,						");//5	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//6	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//7
		query.append(" 		'' filler,							");//8
		query.append(" 		'' filler,							");//9
		query.append(" 		'' filler,							");//10
		query.append(" 		'' filler,							");//11
		query.append("		AGENCYID,							");
		query.append("		BRANCHID,							");
		query.append("		BRANCHNAME,							");
		query.append("		VALIDFROM,							");
		query.append("		VALIDTO,							");	
		query.append("		CREATEDDATE,						");	
		query.append("		ISACTIVE							");
 		query.append("	FROM									");
		query.append("		BRANCHMASTER						");
		query.append("	WHERE									");		
		query.append("			groupId = ?						");
		query.append("	AND		branchId = ? 						");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getBranchDts query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}

 		
		return result;
	}
	
	public ArrayList getUserLockUnlockDetails(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		//String loginId = (String)eventData.get(2);
			
		query.append(" SELECT					");
		query.append(" 		groupId,			");//0
		query.append(" 		emailid,			");//1
		query.append(" 		loginId,			");//2
		query.append(" 		userId,				");	//3
		query.append(" 		'' filler,			");//4
		query.append("		'"	+ (String)eventData.get(10) + "' mailBody,   ");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,	");//6
		query.append(" 		firstName,			");//7
		query.append(" 		lastName,			");//8
		query.append(" 		middleName,			");//9
		query.append(" 		dob,				");//10
		query.append(" 		isActive,			");//11
		query.append(" 		createdBy,			");//12
		query.append(" 		updatedBy,		");//13
		query.append(" 		mobile			");//13
		query.append("	FROM									");
		query.append("		UserMaster						");
		query.append("	WHERE									");		
		query.append("			groupId = ?						");
 		query.append(" AND	userId = ? 						");
		
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
				
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getUserLockUnlockDetails query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		RGUtil.decryptRowData(result, 1 , 7, 8, 9, 10, 13);
		return result;
	}
	
	public ArrayList getStaleDaemonTxn(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		 
		
		query.append(" SELECT																	");		 
		query.append("	  t.sendgroupid,														");//0
		query.append("	  a.emailId	,															");//1
		query.append("	'' as loginId,															");//2
		query.append("	'' as userId,      									 					");//3
		query.append("	'S' smsFlag, 															");//4
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,						");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,						");//6		
		query.append(" 		'' filler,															");//7
		query.append(" 		'' filler,															");//8
		query.append(" 		'' filler,															");//9
		query.append(" 		'' filler,															");//10		
		query.append("	t.rgtn ,                                               					");//11	
		query.append("	t.txnrefno                                                					");//12	
		query.append("	 from Transactions t, usermaster a, agencyuser b                        ");
		query.append("	where t.sendGroupId = ?                                       		    ");
		query.append("	and t.rgtn=	?				                                            ");
		query.append("	and a.roleid in(select roleId from role_mst where roleType = 'AGN' and UPPER(rolename) = 'AGENCY ADMIN')     ");
		query.append("	and a.groupid = b.groupid                                               ");
		query.append("	and a.userid = b.userid                                                 ");
		query.append("	and t.sendGroupId = b.groupid                                           ");
		query.append("	and b.agencyid =t.agencyId                                              ");
		//query.append("	and b.branchid =t.branchid                                              ");
		 
		
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(3));
		paramTypes.add(0);
		
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getStaleDaemonTxn query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		RGUtil.decryptRowData(result, 1 );

 		
		return result;
	}
	public ArrayList senderDocExpReminderMail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		 
		
 		query.append("	SELECT															");
		query.append("	a.groupId,													    ");//0
		query.append("	b.emailId,													    ");//1
		query.append("	a.userId,													    ");//2
		query.append("	a.loginId,													    ");//3
		query.append("	'S' smsFlag,												    ");//4
		query.append("	'"	+ (String)eventData.get(10) + "' mailBody,				    ");//5
		query.append("	'"	+ (String)eventData.get(11) + "' mailBody2,				    ");//6
		query.append("	'' filler,													    ");//7
		query.append("	'' filler,													    ");//8
		query.append("	'' filler,													    ");//9
		query.append("	'' filler,										                ");//10
		query.append("	a.ISEXPIRED,													");//11
		query.append("	FORMAT(a.EXPIRYDATE, 'dd-mm-yyyy'),							    ");//12
		query.append("	b.firstName+''+b.lastName,									    ");//13
 		query.append("	a.docIdNumber,												    ");//13
		query.append("	a.docType,													    ");//15
		query.append("	a.docIdNumber												    ");//16
		query.append("	FROM															");
		query.append("	SenderRiskDocUploadDetails	a, sender b	, DocumentMaster c 		");																
		query.append("	where a.groupId=?                                   	        ");	
		query.append("	and a.groupid = b.groupid                                 	 	");	
		query.append("	and b.userId = a.userId                                  	  	");	
		query.append("	and a.docType = c.docType                                	  	");	
		query.append("	and a.ISEXPIRED='N'                                       	 	");	
		query.append("	 and a.userId=?		                                       	 	");	
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		 
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in senderDocExpReminderMail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		RGUtil.decryptRowData(result, 1 );

 		
		return result;
	}
	public ArrayList agencyOwnerExpReminderMail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		
		 
		
		query.append("	SELECT															");
		query.append("	a.groupId,													    ");//0
		query.append("	a.Email,													    ");//1
		query.append("	b.mobile,													    ");//2
		query.append("	a.agencyId,													    ");//3
		query.append("	'S' smsFlag,												    ");//4
		query.append("	'"	+ (String)eventData.get(10) + "' mailBody,				    ");//5
		query.append("	'"	+ (String)eventData.get(11) + "' mailBody2,				    ");//6
		query.append("	'' filler,													    ");//7
		query.append("	'' filler,													    ");//8
		query.append("	'' filler,													    ");//9
		query.append("	'' filler,										                ");//10
		query.append("	a.AGENCYID,													    ");//11
		query.append("	b.AGENCYNAME,												    ");//12
		query.append("	b.AGENCYDISPLAYNAME,										    ");//13
		query.append("	FORMAT(a.docEXPIRYDATE, 'dd-MM-yyyy'),						    ");//14
		query.append("	a.docFilename,												    ");//15
		query.append("	g.docName,													    ");//16
		query.append("	A.DoctNumber												    ");//17
		query.append("	FROM															");
		query.append("	AgentOwnerDetails	a, AGENCYMASTER b  ,DocumentMaster g		");																
		query.append("	where a.groupId=?		                                  	    ");	
		query.append("	and a.groupid = b.groupid                                   	");	
		query.append("	and a.agencyId = b.agencyId  									");	
		query.append("	and a.DocType=cast(g.docId as varchar)							");	
		query.append("	and a.agencyId	=?												");	
		query.append("	order by a.createdDate desc										");	
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		
		 
	 
		
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in agencyOwnerExpReminderMail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		RGUtil.decryptRowData(result, 1 );

 		
		return result;
	}

	public ArrayList txnReceiptsFormatMailer(ArrayList eventData) throws Throwable {
		Logger.log("eventData ArrayList	:" + eventData, "EventData.java", "EventData", null, Logger.INFO,
				(String) eventData.get(0));

		TransactionRefNoRequestDTO txnRefNoReqDto = new TransactionRefNoRequestDTO();
		TransactionReceiptDataResponseDTO txnDataRespDTO = new TransactionReceiptDataResponseDTO();
		RemitAPIRequestDTO remitAPIReqDto = new RemitAPIRequestDTO();
		SenderDataResponseDTO sendDataRespDTO = new SenderDataResponseDTO();
		RGUtil rgutil = new RGUtil();
		
		ArrayList arryList = new ArrayList();

		ArrayList<String[]> resultArry = new ArrayList<String[]>();
		String[] resultArryTxn = null;

		txnRefNoReqDto.setTxnRefNo((String) eventData.get(3));
		txnRefNoReqDto.setGroupId((String) eventData.get(0));
		txnRefNoReqDto.setUserId((String) eventData.get(1));
		Logger.log("txnRefNoReqDto	:" + txnRefNoReqDto, "EventData.java", "EventData", null, Logger.INFO,
				(String) eventData.get(0));

		try {
			Transactions txn = new Transactions();
			txnDataRespDTO = txn.getTransactionReceiptDetails(txnRefNoReqDto);
			Logger.log("Inside txnReceiptsFormatMailer calling:" + txnDataRespDTO, "EventData.java", "EventData", null,
					Logger.INFO, (String) eventData.get(0));

		} catch (Throwable t) {
			Logger.log("Error in txnReceiptsFormatMailer query : " + t, "EventData.java", "EventData", t,
					Logger.CRITICAL, (String) eventData.get(0));
		}
		try {
			
			User usr = new User();
			remitAPIReqDto.setGroupId((String) eventData.get(0));
			remitAPIReqDto.setUserId((String) eventData.get(1));
			remitAPIReqDto.setAgencyId((String) eventData.get(2));
			remitAPIReqDto.setBranchId((String) eventData.get(5));
			
			sendDataRespDTO= usr.getSenderDetails(remitAPIReqDto);		
			Logger.log("Inside getSenderDetails Data calling:" + sendDataRespDTO, "EventData.java", "EventData", null,
					Logger.INFO, (String) eventData.get(0));

		} catch (Exception e) {
			Logger.log("Error in getSenderDetails method : " + e, "EventData.java", "EventData", e,
					Logger.CRITICAL, (String) eventData.get(0));
			 
		}
		//String totalSentAmt=rgutil.convertRupeesToWords(((int)Math.round(Double.parseDouble(txnDataRespDTO.getAmountPayable() == null ? "0.00" : txnDataRespDTO.getAmountPayable())))).trim();
		String[] parts = txnDataRespDTO.getBookingDate().split(" ");
		String bookingDatdatePart = parts[0];
        String bookingDattimePart = parts[1];
        String totalSentAmtConvertWord ="";
        String ibanOrAccNo ="";
        String backendChargesAppy="-";
        String totalSentAmtConvert=txnDataRespDTO.getAmountPayable() == null ? "0.00" : txnDataRespDTO.getAmountPayable();
       
        Logger.log("totalSentAmtConvert set :" + totalSentAmtConvert, "EventData.java", "EventData", null,
				Logger.INFO, (String) eventData.get(0));
		try {
			if (!"ALN".equals((String) eventData.get(0))) {
				double number = Double.valueOf(totalSentAmtConvert);
				totalSentAmtConvertWord = rgutil.convertToWords(number);
			}
			if ("ALN".equals((String) eventData.get(0))) {
				 
				if (totalSentAmtConvert.contains(".")) {
					String[] partsNum = totalSentAmtConvert.split("\\.");
					long integralPart1 = Long.parseLong(partsNum[0].replace(",", ""));
					double decimalPart1 = Double.parseDouble("0." + partsNum[1]);
					if (partsNum[1].matches("0+")) {
						totalSentAmtConvertWord =  rgutil.numberToWordsALN(integralPart1);
		
					} else {
						totalSentAmtConvertWord =  rgutil.numberToWordsALN(integralPart1) + " "+ rgutil.decimalToWordsALN(decimalPart1);
		
					}
				} else {
					long integralPart1 = Long.parseLong(totalSentAmtConvert);
					totalSentAmtConvertWord =  rgutil.numberToWordsALN(integralPart1);
		
				}
				
			}

		} catch (Exception e) {
			Logger.log(
					"Error in txnReceiptsFormatMailer , convertToWords method (Invalid input string. Could not convert to double.) "
							+ e,
					"EventData.java", "EventData", e, Logger.CRITICAL, (String) eventData.get(0));
		}
		
		
		try {
			
			if(txnDataRespDTO.getBackendChargesOn().equals("SEND"))
			{
				backendChargesAppy=txnDataRespDTO.getBackendChargesCalculated();
				
				if(!"".equalsIgnoreCase(backendChargesAppy))
					backendChargesAppy = RGUtil.setDynamicDecimalValueInString(backendChargesAppy,"");// 108
				
			}
			
		} catch (Exception e) {
			Logger.log("Error in backendChargesAppy  : " + e, "EventData.java", "EventData", e,
					Logger.CRITICAL, (String) eventData.get(0));
		}
		
		try {
			
			Logger.log("Inside getRecvAccNumber respData:" + txnDataRespDTO.getRecvAccNumber(), "EventData.java", "EventData", null,
					Logger.INFO, (String) eventData.get(0));

			if(txnDataRespDTO.getRecvAccNumber()!=null && !txnDataRespDTO.getRecvAccNumber().equals(""))
			{
				Logger.log("Insideif  getRecvAccNumber respData:" + txnDataRespDTO.getRecvAccNumber(), "EventData.java", "EventData", null,
						Logger.INFO, (String) eventData.get(0));
				ibanOrAccNo="A/C No. "+txnDataRespDTO.getRecvAccNumber();
			}else
			{
				Logger.log("Inside else getRecvAccNumber respData:" + txnDataRespDTO.getRecvAccNumber(), "EventData.java", "EventData", null,
						Logger.INFO, (String) eventData.get(0));
				ibanOrAccNo ="IBAN : "+txnDataRespDTO.getRecvIFSCCode();
			}
			Logger.log("getRecvAccNumber ibanOrAccNo:" + ibanOrAccNo, "EventData.java", "EventData", null,
					Logger.INFO, (String) eventData.get(0));
			
		} catch (Exception e) {
			Logger.log("Error in ibanOrAccNo Check  : " + e, "EventData.java", "EventData", e,
					Logger.CRITICAL, (String) eventData.get(0));
		}
		
		
		/*** START Formation of arraylist as per response **/
		String[] receiptsFormatMailer = new String[200];
		
 		receiptsFormatMailer[0] = txnDataRespDTO.getGroupId();// 0
		receiptsFormatMailer[1] = txnDataRespDTO.getSenderEmailId();// 1
		receiptsFormatMailer[2] = txnDataRespDTO.getSenderMobileNo();// 2
		receiptsFormatMailer[3] = (String) eventData.get(1);// 3
		receiptsFormatMailer[4] = "'S' smsFlag";// 4
		receiptsFormatMailer[5] = "mailBody";// 5
		receiptsFormatMailer[6] = "mailBody2";// 6
		receiptsFormatMailer[7] = "filler";// 7
		receiptsFormatMailer[8] = "filler";//// 8
		receiptsFormatMailer[9] = "filler";//// 9
		receiptsFormatMailer[10] = "filler";// 10
		receiptsFormatMailer[11] = RGUtil.setDynamicDecimalValueInString(txnDataRespDTO.getAmountPayable(),"");// 11
		receiptsFormatMailer[12] = txnDataRespDTO.getRgtn();// 12
		receiptsFormatMailer[13] = txnDataRespDTO.getSendModeCode();// 13
		receiptsFormatMailer[14] = txnDataRespDTO.getProgramCode();// 14
		receiptsFormatMailer[15] = txnDataRespDTO.getProgramName();// 15
		receiptsFormatMailer[16] = txnDataRespDTO.getPaymodeType();// 16
		receiptsFormatMailer[17] = txnDataRespDTO.getSendCountry().split("-")[1];// 17
		receiptsFormatMailer[18] = RGUtil.setDynamicDecimalValueInString(txnDataRespDTO.getSendAmount(),"");// 18
		receiptsFormatMailer[19] = txnDataRespDTO.getSendAmountText();// 19
		receiptsFormatMailer[20] = txnDataRespDTO.getExRateWithoutPromo();// 20
		if("ALN".equalsIgnoreCase(txnDataRespDTO.getGroupId())) {
			receiptsFormatMailer[21] = txnDataRespDTO.getExRate();// 21
		}else {
			receiptsFormatMailer[21] = RGUtil.setDynamicDecimalValueInString(txnDataRespDTO.getExRate(),"");// 21
		}
		
		receiptsFormatMailer[22] = txnDataRespDTO.getPromoBenefit();// 22
		receiptsFormatMailer[23] = txnDataRespDTO.getPromoBenefit();// 23
		receiptsFormatMailer[24] = txnDataRespDTO.getPromoValueCurrency();// 24
		receiptsFormatMailer[25] = txnDataRespDTO.getRecvCountry().split("-")[1];// 25
		receiptsFormatMailer[26] = txnDataRespDTO.getRecvAmount();// 26
		receiptsFormatMailer[27] = txnDataRespDTO.getReceiveAmountText();// 27
		receiptsFormatMailer[28] = txnDataRespDTO.getReceiverNickName();// 28
		receiptsFormatMailer[29] = txnDataRespDTO.getRecvNationality();// 29
		receiptsFormatMailer[30] = txnDataRespDTO.getRecvRelationship();// 30
		receiptsFormatMailer[31] = txnDataRespDTO.getSourceOfFund();// 31
		receiptsFormatMailer[32] = txnDataRespDTO.getReceiverName();// 32
		receiptsFormatMailer[33] = txnDataRespDTO.getRecvBankName();// 33
		receiptsFormatMailer[34] = ibanOrAccNo;// 34
		receiptsFormatMailer[35] = txnDataRespDTO.getRecvAddress();// 35
		receiptsFormatMailer[36] = txnDataRespDTO.getRecvMobileNo();// 36
		receiptsFormatMailer[37] = txnDataRespDTO.getRecvBankBranchName();// 37
		receiptsFormatMailer[38] = txnDataRespDTO.getRecvModeCodeDesc();// 38
		receiptsFormatMailer[39] = txnDataRespDTO.getRecvModeCode();// 39
		receiptsFormatMailer[40] = txnDataRespDTO.getMobileWalletName();// 40
		receiptsFormatMailer[41] = txnDataRespDTO.getRecvBranchName();// 41
		receiptsFormatMailer[42] = txnDataRespDTO.getRecvBranchAdd();// 42
		receiptsFormatMailer[43] = txnDataRespDTO.getRecvBranchCity();// 43
		receiptsFormatMailer[44] = txnDataRespDTO.getRecvBranchMob();// 44
		receiptsFormatMailer[45] = txnDataRespDTO.getRecvBranchEmail();// 45
		receiptsFormatMailer[46] = txnDataRespDTO.getRecvBranchAgencyName();// 46
		receiptsFormatMailer[47] = txnDataRespDTO.getRecvBranchZip();// 47
		receiptsFormatMailer[48] = txnDataRespDTO.getRecvBranchCountry();// 48
		receiptsFormatMailer[49] = RGUtil.getStringFomattedDate("dd-MM-yyyy", txnDataRespDTO.getBookingDate());// 49
		receiptsFormatMailer[50] = bookingDattimePart;// 50
 
		receiptsFormatMailer[51] = txnDataRespDTO.getPaymentCutOffTimeTZ();// 51
		receiptsFormatMailer[52] = txnDataRespDTO.getPayDate();// 52
		receiptsFormatMailer[53] = txnDataRespDTO.getPayDateTZ();// 53
		receiptsFormatMailer[54] = txnDataRespDTO.getValidityDate();// 54
		receiptsFormatMailer[55] = txnDataRespDTO.getTransactionStatusCode();// 55
		receiptsFormatMailer[56] = txnDataRespDTO.getTransactionStatus();// 56
		receiptsFormatMailer[57] = txnDataRespDTO.getTransactionSubStatus();// 57
		receiptsFormatMailer[58] = txnDataRespDTO.getSenderBankName();// 58
		receiptsFormatMailer[59] = txnDataRespDTO.getRoutingNumber();// 59
		receiptsFormatMailer[60] = txnDataRespDTO.getSenderAccountNo();// 60
		receiptsFormatMailer[61] = txnDataRespDTO.getShowCancelButton();// 61
		receiptsFormatMailer[62] = txnDataRespDTO.getPointEarnValue();// 62
		receiptsFormatMailer[63] = txnDataRespDTO.getPointsEarn();// 63
		receiptsFormatMailer[64] = txnDataRespDTO.getPurpose();// 64
		receiptsFormatMailer[65] = txnDataRespDTO.getPurposeDesc();// 65
		receiptsFormatMailer[66] = txnDataRespDTO.getRecordToken();// 66
		receiptsFormatMailer[67] = txnDataRespDTO.getCustomerName();// 67
		receiptsFormatMailer[68] = txnDataRespDTO.getCustomerAddress1();// 68
		receiptsFormatMailer[69] = txnDataRespDTO.getCustomerAddress2();// 69
		receiptsFormatMailer[70] = txnDataRespDTO.getCustomerState();// 70
		receiptsFormatMailer[71] = txnDataRespDTO.getCustomerCity();// 71
		receiptsFormatMailer[72] = txnDataRespDTO.getCustomerZipCode();// 72
		receiptsFormatMailer[73] = txnDataRespDTO.getCustomerMobileNo();// 73
		receiptsFormatMailer[74] = txnDataRespDTO.getSenderDocType();// 74
		receiptsFormatMailer[75] = txnDataRespDTO.getSenderDocNumber();// 75
		receiptsFormatMailer[76] = RGUtil.getStringFomattedDate("dd-MM-yyyy", txnDataRespDTO.getSenderDocIssueDate());// 76
		receiptsFormatMailer[77] = RGUtil.getStringFomattedDate("dd-MM-yyyy", txnDataRespDTO.getSenderDocExpDate());// 77
		receiptsFormatMailer[78] = txnDataRespDTO.getSenderDocOrigin();// 78
		receiptsFormatMailer[79] = txnDataRespDTO.getRecvAddress2();// 79
		receiptsFormatMailer[80] = txnDataRespDTO.getRecvState();// 80
		receiptsFormatMailer[81] = txnDataRespDTO.getRecvCity();// 81
		receiptsFormatMailer[82] = txnDataRespDTO.getRecvZipCode();// 82
		receiptsFormatMailer[83] = txnDataRespDTO.getTransaferFee();// 83
		receiptsFormatMailer[84] = txnDataRespDTO.getSenderCountryName();// 84
		receiptsFormatMailer[85] = txnDataRespDTO.getSenderCitizenshipDesc();// 85
		receiptsFormatMailer[86] = txnDataRespDTO.getSenderSalutation();// 86
		receiptsFormatMailer[87] = txnDataRespDTO.getSenderFirstName();// 87
		receiptsFormatMailer[88] = txnDataRespDTO.getSenderLastName();// 88
		receiptsFormatMailer[89] = txnDataRespDTO.getSenderCif();// 89
		receiptsFormatMailer[90] = txnDataRespDTO.getSenderEmailId();// 90
		receiptsFormatMailer[91] = txnDataRespDTO.getSenderProfessionDesc();// 91
		receiptsFormatMailer[92] = txnDataRespDTO.getSenderProfession();// 92
		receiptsFormatMailer[93] = txnDataRespDTO.getSenderIndustry();// 93
		receiptsFormatMailer[94] = txnDataRespDTO.getSenderIndustryDesc();// 4
		receiptsFormatMailer[95] = txnDataRespDTO.getSenderTitle();// 95
		receiptsFormatMailer[96] = txnDataRespDTO.getSenderTitleDesc();// 96
		receiptsFormatMailer[97] = txnDataRespDTO.getFee();// 97
		receiptsFormatMailer[98] = txnDataRespDTO.getTotalFee();// 98
		receiptsFormatMailer[99] = RGUtil.setDynamicDecimalValueInString(txnDataRespDTO.getFeeTax(),"");// 99
		receiptsFormatMailer[100] = txnDataRespDTO.getFeeTaxPercentage();// 100
		receiptsFormatMailer[101] = RGUtil.setDynamicDecimalValueInString(txnDataRespDTO.getConvertedAmount(),"");// 101
		receiptsFormatMailer[102] = txnDataRespDTO.getGst();// 102
		receiptsFormatMailer[103] = txnDataRespDTO.getGst();// 103
		receiptsFormatMailer[104] = txnDataRespDTO.getProgramName();// 104
		receiptsFormatMailer[105] = txnDataRespDTO.getIsCategoryPromo();// 105
		receiptsFormatMailer[106] = txnDataRespDTO.getPromoCode();// 106
		receiptsFormatMailer[107] = txnDataRespDTO.getBankCode();// 107
		receiptsFormatMailer[108] = backendChargesAppy;// 108
		receiptsFormatMailer[109] = txnDataRespDTO.getBackendChargesOn();// 109
		receiptsFormatMailer[110] = RGUtil.setDynamicDecimalValueInString(txnDataRespDTO.getEnteredAmount(),"");// 110
		receiptsFormatMailer[111] = txnDataRespDTO.getTransferMessage();// 111
		receiptsFormatMailer[112] = txnDataRespDTO.getExpDeliveryDate();// 112
		receiptsFormatMailer[113] = txnDataRespDTO.getExpDeliveryDateTZ();// 113
		receiptsFormatMailer[114] = txnDataRespDTO.getTransferMessage();// 114
		receiptsFormatMailer[115] = txnDataRespDTO.getExpDeliveryDate();// 115
		receiptsFormatMailer[116] = txnDataRespDTO.getExpDeliveryDateTZ();// 116
		receiptsFormatMailer[117] = txnDataRespDTO.getPayModeTypeFee1();// 117
		receiptsFormatMailer[118] = txnDataRespDTO.getPayModeTypeFee2();// 118
		receiptsFormatMailer[119] = txnDataRespDTO.getPayModeTypeFee3();// 119
		receiptsFormatMailer[120] = txnDataRespDTO.getPayModeTypeFee4();// 120
		receiptsFormatMailer[121] = txnDataRespDTO.getPayModeTypeFee5();// 121
		receiptsFormatMailer[122] = txnDataRespDTO.getPayModeTypeCharges1();// 122
		receiptsFormatMailer[123] = txnDataRespDTO.getPayModeType2();// 123
		receiptsFormatMailer[124] = txnDataRespDTO.getPayModeTypeCharges2();// 124
		receiptsFormatMailer[125] = txnDataRespDTO.getPayModeType3();// 125
		receiptsFormatMailer[126] = txnDataRespDTO.getPayModeTypeCharges3();// 126
		receiptsFormatMailer[127] = txnDataRespDTO.getPayModeType4();// 127
		receiptsFormatMailer[128] = txnDataRespDTO.getPayModeTypeCharges4();// 128
		receiptsFormatMailer[129] = txnDataRespDTO.getPayModeType5();// 129
		receiptsFormatMailer[130] = txnDataRespDTO.getPayModeTypeCharges5();// 130
		receiptsFormatMailer[131] = txnDataRespDTO.getPayModeTypeAmount1();// 131
		receiptsFormatMailer[132] = txnDataRespDTO.getPayModeTypeAmount2();// 132
		receiptsFormatMailer[133] = txnDataRespDTO.getPayModeTypeAmount3();// 133
		receiptsFormatMailer[134] = txnDataRespDTO.getPayModeTypeAmount4();// 134
		receiptsFormatMailer[135] = txnDataRespDTO.getPayModeTypeAmount5();// 135
		receiptsFormatMailer[136] = txnDataRespDTO.getViaFolio();// 136
		receiptsFormatMailer[137] = txnDataRespDTO.getRefCode();// 137
		receiptsFormatMailer[138] = txnDataRespDTO.getPersonalMessage();// 138
		receiptsFormatMailer[139] = txnDataRespDTO.getSendAmountText();// 139
		receiptsFormatMailer[140] = txnDataRespDTO.getGrpTxnFee();// 140
		receiptsFormatMailer[141] = txnDataRespDTO.getCustTxnFee();// 141
		receiptsFormatMailer[142] = txnDataRespDTO.getFeeFlatPercFlag();// 142
		receiptsFormatMailer[143] = RGUtil.setDynamicDecimalValueInString(txnDataRespDTO.getServiceCharge(),"");// 143
		receiptsFormatMailer[144] = RGUtil.setDynamicDecimalValueInString(txnDataRespDTO.getOtherCharge(),"");// 144
		receiptsFormatMailer[145] = txnDataRespDTO.getTraceNo();// 145
		receiptsFormatMailer[146] = txnDataRespDTO.getTraceNo();// 146
		receiptsFormatMailer[147] = txnDataRespDTO.getBankAcc_labelCode();// 147
		receiptsFormatMailer[148] = txnDataRespDTO.getBankAcc_captionCode();// 148
		receiptsFormatMailer[149] = txnDataRespDTO.getBankAcc_valueCode();// 149
		receiptsFormatMailer[150] = txnDataRespDTO.getTxnRefNumber();// 150
		receiptsFormatMailer[151] = RGUtil.getStringFomattedDate("dd-MM-yyyy", sendDataRespDTO.getDob());;// 151
		receiptsFormatMailer[152] = sendDataRespDTO.getGender();// 152
		receiptsFormatMailer[153] = txnDataRespDTO.getSendBranchCountryPhoneCode()+"-"+sendDataRespDTO.getBranchMobile();// 153
		receiptsFormatMailer[154] = sendDataRespDTO.getSendCountryName();// 154
		receiptsFormatMailer[155] = txnDataRespDTO.getRecvIFSCCode();// 155 
		receiptsFormatMailer[156] = totalSentAmtConvertWord;//156
		receiptsFormatMailer[157] = txnDataRespDTO.getSendAgencyName();//157
		receiptsFormatMailer[158] = txnDataRespDTO.getSendBranchName();//158
		receiptsFormatMailer[159] = txnDataRespDTO.getSendTellerName();//159 
		
		receiptsFormatMailer[160] = txnDataRespDTO.getSendBranchAddress()==null?"":txnDataRespDTO.getSendBranchAddress();			//160 
		receiptsFormatMailer[161] = txnDataRespDTO.getSendBranchCountryPhoneCode()==null?"":txnDataRespDTO.getSendBranchCountryPhoneCode();	//161 
		receiptsFormatMailer[162] = txnDataRespDTO.getSendBranchMobNo()==null?"":txnDataRespDTO.getSendBranchMobNo();			//162 
		receiptsFormatMailer[163] = txnDataRespDTO.getSendBranchEmailId()==null?"":txnDataRespDTO.getSendBranchEmailId();			//163 
		receiptsFormatMailer[164] = txnDataRespDTO.getRecvAgentDBAName()==null?"":txnDataRespDTO.getRecvAgentDBAName();			//164  -- 46
		receiptsFormatMailer[165] = (txnDataRespDTO.getRecvBranchCountryPhoneCode()==null?"":txnDataRespDTO.getRecvBranchCountryPhoneCode())+"-"+(txnDataRespDTO.getRecvBranchMob()==null?"":txnDataRespDTO.getRecvBranchMob()); //165
		
		if((txnDataRespDTO.getRecvModeCode()).equalsIgnoreCase("CP") && !"".equals(txnDataRespDTO.getRecvBranchName()==null?"":txnDataRespDTO.getRecvBranchName()))
		{
			
			receiptsFormatMailer[166] = txnDataRespDTO.getRecvBranchName()==null?"":txnDataRespDTO.getRecvBranchName();//41 - 166
			receiptsFormatMailer[167] = txnDataRespDTO.getRecvBranchAdd()==null?"":txnDataRespDTO.getRecvBranchAdd();//42 - 167
			receiptsFormatMailer[168] = txnDataRespDTO.getRecvBranchCountry()==null?"":txnDataRespDTO.getRecvBranchCountry();//48 - 168
			receiptsFormatMailer[169] = (txnDataRespDTO.getRecvBranchCountryPhoneCode()==null?"":txnDataRespDTO.getRecvBranchCountryPhoneCode())+"-"+(txnDataRespDTO.getRecvBranchMob()==null?"":txnDataRespDTO.getRecvBranchMob());//44 - 169
			receiptsFormatMailer[170] = txnDataRespDTO.getRecvBranchEmail()==null?"":txnDataRespDTO.getRecvBranchEmail();//170
			Logger.log("getRecvBranchCountryPhoneCode:"+(txnDataRespDTO.getRecvBranchCountryPhoneCode()==null?"":txnDataRespDTO.getRecvBranchCountryPhoneCode()) , "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
		}
		else
		{
			receiptsFormatMailer[166] = "";//41 - 166
			receiptsFormatMailer[167] = txnDataRespDTO.getRecvAgencyAddress1()==null?"":txnDataRespDTO.getRecvAgencyAddress1();//42 - 167
			receiptsFormatMailer[168] = txnDataRespDTO.getRecvAgencyCountry()==null?"":txnDataRespDTO.getRecvAgencyCountry();//48 - 168
			receiptsFormatMailer[169] = txnDataRespDTO.getRecvAgencyMobile()==null?"":txnDataRespDTO.getRecvAgencyMobile();//44 - 169
			receiptsFormatMailer[170] = txnDataRespDTO.getRecvAgencyEmailId()==null?"":txnDataRespDTO.getRecvAgencyEmailId();//170
		}
		receiptsFormatMailer[171] = txnDataRespDTO.getSendBranchCity()==null?"":txnDataRespDTO.getSendBranchCity();//171
		receiptsFormatMailer[172] = txnDataRespDTO.getRecvAgentDBAName()==null?"":txnDataRespDTO.getRecvAgentDBAName();//172
		receiptsFormatMailer[173] = txnDataRespDTO.getSendBranchCityName()==null?"":txnDataRespDTO.getSendBranchCityName();//173
		receiptsFormatMailer[174] = txnDataRespDTO.getReceiverCountryName()==null?"":txnDataRespDTO.getReceiverCountryName();//174
		
		BigDecimal GrpTxnFee = BigDecimal.ZERO;
		BigDecimal CustTxnFee = BigDecimal.ZERO;
		
		try {
			Logger.log("\n 3520 Value feeTax : " + txnDataRespDTO.getFeeTax(), "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			
			if(txnDataRespDTO.getFeeTax() != null && !(Double.parseDouble(txnDataRespDTO.getFeeTax()) == 0)) 
			{
				receiptsFormatMailer[175] = "Tax Invoice -";//175
				Logger.log("\n 3525 Value feeTax : " + txnDataRespDTO.getFeeTax(), "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			}else {
				receiptsFormatMailer[175] = "";//175
				Logger.log("\n 3526 Value feeTax : " + txnDataRespDTO.getFeeTax(), "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			}
			
			Logger.log("\n 3528 Value feeTax : " + txnDataRespDTO.getFeeTax(), "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
		
			
			if(txnDataRespDTO.getGrpTxnFee() != null) {
				GrpTxnFee = new BigDecimal(txnDataRespDTO.getGrpTxnFee());
			}
			
			if(txnDataRespDTO.getGrpTxnFee() != null) {
				CustTxnFee = new BigDecimal(txnDataRespDTO.getCustTxnFee());
			}
			Logger.log("\n 3543 Value GrpTxnFee : " + GrpTxnFee + " CustTxnFee: " + CustTxnFee, "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			
			if(txnDataRespDTO.getFeeFlatPercFlag() == "P")
			{
				if(GrpTxnFee.compareTo(BigDecimal.ZERO) > 0)
				{
					GrpTxnFee = new BigDecimal(txnDataRespDTO.getConvSendAmount()).multiply(GrpTxnFee);			                
					if(GrpTxnFee.compareTo(BigDecimal.ZERO) > 0){
						GrpTxnFee.divide(new BigDecimal(100));
					}		
				}	
				if(CustTxnFee.compareTo(BigDecimal.ZERO) > 0)
				{
					CustTxnFee = new BigDecimal(txnDataRespDTO.getConvSendAmount()).multiply(CustTxnFee);			                
					if(CustTxnFee.compareTo(BigDecimal.ZERO) > 0){
						CustTxnFee.divide(new BigDecimal(100));
					}		
				}
				Logger.log("\n 3560 Value GrpTxnFee : " + GrpTxnFee + " CustTxnFee: " + CustTxnFee, "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			}else{
				if(GrpTxnFee.compareTo(BigDecimal.ZERO) > 0)
				{
					// l_grpTxnFee =  (parseFloat(l_enteredAmount).toFixed(4) - parseFloat(l_grpTxnFee).toFixed(4));					
					GrpTxnFee = new BigDecimal(txnDataRespDTO.getGrpTxnFee());					
				}		
				if(CustTxnFee.compareTo(BigDecimal.ZERO) > 0)
				{
					CustTxnFee = new BigDecimal(txnDataRespDTO.getCustTxnFee());		
				}	
				Logger.log("\n 3571 Value GrpTxnFee : " + GrpTxnFee + " CustTxnFee: " + CustTxnFee, "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			}
			
			GrpTxnFee = (GrpTxnFee.add(CustTxnFee)).setScale(4, 4);
			Logger.log("\n 3575 Value GrpTxnFee : " + GrpTxnFee + " CustTxnFee: " + CustTxnFee, "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			
		} catch (Exception e) {
			Logger.log("Error in feeTaxvalue Check  : " + e, "EventData.java", "EventData", e, Logger.CRITICAL, (String) eventData.get(0));
		}
		
		receiptsFormatMailer[176] = txnDataRespDTO.getAgentIdName()==null?"":txnDataRespDTO.getAgentIdName();//176
		Logger.log("\n 3540 Value getAgentIdName : " + txnDataRespDTO.getAgentIdName(), "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
		
		if(txnDataRespDTO.getRecvModeCode().equalsIgnoreCase("DTD")){	
			Logger.log("\n 3542 Value getAgentIdName : " + txnDataRespDTO.getRecvModeCode() + " txnDataRespDTO.getRecvDeliveryAddress : " + txnDataRespDTO.getRecvDeliveryAddress(), "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			receiptsFormatMailer[177] = "Delivery Address"; //177
			receiptsFormatMailer[178] = txnDataRespDTO.getRecvDeliveryAddress() +","+ txnDataRespDTO.getRecvDeliveryCity() +","+ txnDataRespDTO.getRecvDeliveryState() +","+ txnDataRespDTO.getRecvDeliveryZipCode(); //178
		}else if(txnDataRespDTO.getRecvModeCode().equalsIgnoreCase("WL")){	
			Logger.log("\n 3546 Value getRecvModeCode : " + txnDataRespDTO.getRecvModeCode() + " txnDataRespDTO.getRecvWalletMobNo : " + txnDataRespDTO.getRecvWalletMobNo(), "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			receiptsFormatMailer[177] = "Mobile Wallet Number"; //177
			receiptsFormatMailer[178] = txnDataRespDTO.getRecvWalletMobNo() ; //178
		}else{
			Logger.log("\n 3550 Value getRecvModeCode : " + txnDataRespDTO.getRecvModeCode(), "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			receiptsFormatMailer[177] = ""; //177
			receiptsFormatMailer[178] = ""; //178
		}
		
		receiptsFormatMailer[179] = RGUtil.setDynamicDecimalValueInString(GrpTxnFee.toString(),"");//179
		receiptsFormatMailer[180] = txnDataRespDTO.getRecvBranchifscCode() == null ? "" : txnDataRespDTO.getRecvBranchifscCode();// 180 
		receiptsFormatMailer[181] = txnDataRespDTO.getReceiverNameDisplay() == null ? "" : txnDataRespDTO.getReceiverNameDisplay();// 181
	
		String l_paymodeType = txnDataRespDTO.getPaymodeType() == null ? "" : txnDataRespDTO.getPaymodeType() ;
		Logger.log("\n 3606 l_paymodeType : " + l_paymodeType, "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
		try {
			
			 String l_paymodeType2 = txnDataRespDTO.getPayModeType2() == null ? "" : txnDataRespDTO.getPayModeType2();
			 Logger.log("\n 3610 l_paymodeType2 : " + l_paymodeType2, "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			    if (!l_paymodeType2.isEmpty()) {
			        l_paymodeType += " / " + l_paymodeType2;
			    }

			    String l_paymodeType3 = txnDataRespDTO.getPayModeType3() == null ? "" : txnDataRespDTO.getPayModeType3();
			    Logger.log("\n 3616 l_paymodeType3 : " + l_paymodeType3, "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			    if (!l_paymodeType3.isEmpty()) {
			        l_paymodeType += " / " + l_paymodeType3;
			    }

			    String l_paymodeType4 = txnDataRespDTO.getPayModeType4() == null ? "" : txnDataRespDTO.getPayModeType4();
			    Logger.log("\n 3622 l_paymodeType4 : " + l_paymodeType4, "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			    if (!l_paymodeType4.isEmpty()) {
			        l_paymodeType += " / " + l_paymodeType4;
			    }

			    String l_paymodeType5 = txnDataRespDTO.getPayModeType5() == null ? "" : txnDataRespDTO.getPayModeType5();
			    Logger.log("\n 3628 l_paymodeType5 : " + l_paymodeType5, "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
			    if (!l_paymodeType5.isEmpty()) {
			        l_paymodeType += " / " + l_paymodeType5;
			    }			
			
		} catch (Exception e) {
			Logger.log("Error in paymodeType Check  : " + e, "EventData.java", "EventData", e, Logger.CRITICAL, (String) eventData.get(0));
		}
		
		Logger.log("\n 3637 l_paymodeType : " + l_paymodeType, "EventData.java", "EventData", null,Logger.INFO, (String) eventData.get(0));
		receiptsFormatMailer[182] = l_paymodeType == null ? "" : l_paymodeType;// 182
		receiptsFormatMailer[183] = txnDataRespDTO.getPartnerReqRefNo() == null ? "" : txnDataRespDTO.getPartnerReqRefNo();// 182 from altTransactions partReqRefNo
		
		//	For CashOnCard Details
		if("ALN".equalsIgnoreCase(txnDataRespDTO.getGroupId())) {
			receiptsFormatMailer[184] = txnDataRespDTO.getCashOnCardCardNO() == null ? "" : txnDataRespDTO.getCashOnCardCardNO();			
			receiptsFormatMailer[185] = txnDataRespDTO.getCashOnCardBankName() == null ? "" : txnDataRespDTO.getCashOnCardBankName();
			receiptsFormatMailer[186] = txnDataRespDTO.getCashOnCardBankCode() == null ? "" : txnDataRespDTO.getCashOnCardBankCode();
		}
						
		/*** END Formation of arraylist as per response **/
		Logger.log("END Formation of arraylist as per response \n" +receiptsFormatMailer, "EventData.java", "EventData", null,
				Logger.INFO, (String) eventData.get(0));
		
		resultArry.add(receiptsFormatMailer);

		return resultArry;

		 
		
	}
	
	public ArrayList getReceiverHistoryDetail(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETRECEIVERHISTORYDETAIL";
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(1));
		paramTypes.add(0);
		//params.add((String)eventData.get(2));
		//paramTypes.add(0);
		params.add((String)eventData.get(5));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getReceiverHistoryDetail queryName : " + queryName, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}
		
		if(result != null && result.size() > 0)
		{
			String temp[] = result.get(0);
			String encAcchAccNo = temp[35] == null ? "" : temp[35];
			Logger.log("temp[35] before : "+temp[35], "EventData.java", "EventData", null, Logger.INFO);
			String decAcchAccNo = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				decAcchAccNo = encDec.decryptString(encAcchAccNo.trim());
				//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				decAcchAccNo = encAcchAccNo;
				Logger.log("Error while decrypting data : "+encAcchAccNo, "EventData.java", "EventData", t, Logger.CRITICAL);
			}
			temp[35] = decAcchAccNo.replaceAll("\\w(?=\\w{4})","*");
			//Logger.log("temp[24] after : "+temp[24], "EventData.java", "EventData", null, Logger.INFO);
			
			String firstName = temp[32] == null ? "" : temp[32];
			String lastName  = temp[34] == null ? "" : temp[34];
			
			Logger.log("temp[24] before : "+temp[24], "EventData.java", "EventData", null, Logger.INFO);
			
			String encFirstName = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				encFirstName = encDec.decryptString(firstName.trim());
				//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				encFirstName = firstName;
				Logger.log("Error while decrypting data : "+firstName, "EventData.java", "EventData", t, Logger.CRITICAL);
			}
			
			String encLastName = "";
			try
			{
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				encLastName = encDec.decryptString(lastName.trim());
				//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				encLastName = firstName;
				Logger.log("Error while decrypting data : "+lastName, "EventData.java", "EventData", t, Logger.CRITICAL);
			}
			
			if(encFirstName.length() > 4)
				temp[32] = encFirstName.replaceAll("\\w(?=\\w{4})","*");
			else
				temp[32] = encFirstName.replaceAll("\\w(?=\\w{1})","*");
			
			if(encLastName.length() > 4)
				temp[34] = encLastName.replaceAll("\\w(?=\\w{4})","*");
			else
				temp[34] = encLastName.replaceAll("\\w(?=\\w{1})","*");
			
			//Logger.log("temp[24] after : "+temp[24], "EventData.java", "EventData", null, Logger.INFO);
			result.set(0, temp);
		}
		
		RGUtil.decryptRowData(result, 11 , 12 ,13, 15, 16 ,17 , 23, 24);

		return result;
	}
	
	public ArrayList getMgSenderHoldData(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();
		//String loginId = (String)eventData.get(2);
		
					
		query.append(" SELECT TOP 1									");
		query.append(" 		b.groupId,			");//0
		query.append(" 		b.emailId,			");//1
		query.append(" 		b.mobile,			");//2
		query.append(" 		b.userId,			");//3
		query.append(" 		b.smsFlag,			");//4	
		query.append(" 		'"	+ (String)eventData.get(10) + "' mailBody,			");//5	
		query.append(" 		'"	+ (String)eventData.get(11) + "' mailBody2,			");//6
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");
		query.append(" 		'' filler,			");//10
		query.append(" 		a.rgtn,									");//11
		query.append(" 		a.mgTxnNo,								");	//12
		query.append(" 		a.mgiSessionId,							");	//13
		query.append(" 		a.senderFirstName,						");	//14
		query.append(" 		a.senderLastName,						");	//15
		query.append(" 		a.senderFatherName,						");	//16
		query.append(" 		a.senderGrandFatherName,				");	//17
		query.append(" 		a.senderDateOfBirth,					");	//18
		query.append(" 		a.senderCountryOfBirth,					");	//19
		query.append(" 		a.senderCitizenshipCountry,				");	//20
		query.append(" 		a.senderPhoneNumber,					");	//21
		query.append(" 		a.generalReasonForUsingMG,				");	//22
		query.append(" 		a.purpose,								");	//23
		query.append(" 		a.relationship,							");	//24
		query.append(" 		a.sourceofFunds,						");	//25
		query.append(" 		a.senderOccupation						");	//26
		query.append("	FROM										");
		query.append("		moneygramHoldTransactionSubmitDtls	a, sender b	");
		query.append("	WHERE													");	
		query.append("			a.groupId=b.groupId								");
		query.append("		AND a.userId= b.userId								");
		query.append("		AND	a.groupId = ?									");
		query.append("		AND a.rgtn= ?										");
		query.append("	Order by a.createdDate desc								");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(3));
		paramTypes.add(0);
				
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getUserLockUnlockDetails query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			paramTypes = null;			
		}
		
		//RGUtil.decryptRowData(result, 1 , 7, 8, 9, 10);
		return result;
	}
	public ArrayList getTxnInvoiceDetails(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		String queryName = "GETTXNINVOICEDETAILS";
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);		
		
		params.add((String)eventData.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("In getACHAccountDetail queryName : " + queryName + "\n Param : " + params + "\n eventData : " + eventData, "EventData.java", "EventData", null, Logger.INFO);
			result = repository.getRepositoryItemsFromFileWithoutHeader(queryName, params, paramTypes,(String)eventData.get(0));
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getACHAccountDetail2 queryName : " + queryName, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			queryName = null;
			params = null;
			paramTypes = null;			
		}
		
		try
		{
			if(result != null && result.size() > 0)
			{
				for(int i=0; i<result.size(); i++)
				{
					String temp[] = result.get(i);
					String encAcchAccNo = temp[20] == null ? "" : temp[20];
					Logger.log("temp[20] before : "+temp[20], "EventData.java", "EventData", null, Logger.INFO, (String)eventData.get(0));
					String decAcchAccNo = "";
					try
					{
						EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
						decAcchAccNo = encDec.decryptString(encAcchAccNo.trim());
						//Logger.log("Decrypting data : "+encAcchAccNo+" after dec : "+decAcchAccNo, "EventData.java", "EventData", null, Logger.INFO);
					}
					catch(Throwable t)
					{
						decAcchAccNo = encAcchAccNo;
						Logger.log("Error while decrypting data : "+encAcchAccNo, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
					}
					temp[20] = decAcchAccNo.replaceAll("\\w(?=\\w{4})","*");
					//Logger.log("temp[20] after : "+temp[20], "EventData.java", "EventData", null, Logger.INFO);
					result.set(i, temp);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccountDetail while decrypting account number : " + t, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}

		return result;
	}	
	
	public ArrayList getRequestMoneyDetailForSender(ArrayList eventData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList<String[]> result = new ArrayList<String[]>();
		StringBuffer query = new StringBuffer();

		query.append("	SELECT							");
		query.append("		groupId,					");//0
		query.append("		senderLoginid,				");//1
		query.append(" 		invoiceNumber,				");//2
		query.append(" 		userId,						");//3
		query.append(" 		dueDate,					");//4
		query.append(" 		invoiceDate,				");//5	
		query.append(" 		sendCurrencyCode,			");//6
		query.append(" 		sendAmount,					");//7
		query.append(" 		description,				");//8
		query.append(" 		emailId,					");//9
		query.append(" 		sendEmailId,				");//10
		query.append(" 		recvMobileNo,				");//11
		query.append(" 		sendMobileNo,				");//12
		query.append(" 		sendFirstName,				");//13
		query.append(" 		sendLastName,				");//14
		query.append(" 		recvFirstName,				");//15
		query.append(" 		recvLastName				");//16
		query.append("	FROM							");
		query.append("		RequestMoney a				");
		query.append("	WHERE							");
		query.append("	 	groupId	= ?					");
		query.append("	AND senderLoginid	= ?			");
		query.append("	AND rmId	= ?					");
		
		params.add((String)eventData.get(0));
		paramTypes.add(0);
		params.add((String)eventData.get(2));
		paramTypes.add(0);
		params.add((String)eventData.get(8));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)eventData.get(0));
			
			RGUtil.decryptRowData(result, 11 , 12, 13, 14,15,16,17);
		}
		catch (Throwable t)
		{
			result = null;
			Logger.log("Error in getReceiverDetail query : " + query, "EventData.java", "EventData", t, Logger.CRITICAL, (String)eventData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;			
		}
		
		return result;
	}
}
