/*
 * @(#)Receiver.java	14-May-2012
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

import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGSequence;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.ReceiverDataObj;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			Receiver

*  Class Description:	This class use to manage Receiver details.

*  Methods List:        
  
    public int addReceiver(ReceiverDataObj receiverDataObj);
	
	public ArrayList getReceiverList(String groupId, String userId);
	
	public ArrayList getNickNameDetails(String groupId, String userId, String loginId, String enteredNickName);
	
	public ArrayList getReceiverDetails(ArrayList receiverInfo);
	
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode);
	
	public int modifyReceiver(ReceiverDataObj receiverDataObj);
	
	public int deleteReceiverData(String groupId, String userId, String loginId, String nickName);
	
	public int deleteReceiverData(String groupId, String userId, String nickName);

	public ArrayList getMerchantReceiverDetails(ArrayList merchInfo);
	
	public boolean checkSenderReceiverMapping(ArrayList recvInfo);
	
	public int mapSenderReceiver(ArrayList recvInfo);
	
	public ArrayList getReceiverDetailsList(ArrayList receiverInfo);
	
	public int modifyReceiverList(ReceiverDataObj receiverDataObj);
	
	public ArrayList getReceiverInfoChecker(String groupId, String userId);
	
	public int updateReceiverData(ArrayList updateReceiver);
	
	public ArrayList getReceiverChangeDetail(String groupId, String rgtn);
	
	public ArrayList getReceiverInfo(String rgtn, String groupId);
	
	public ArrayList newReceiverData(String rgtn,String nickName, String groupId);
	
	public int changeReceiverData(ArrayList changeReceiver);

	public ArrayList getMerchantRevenueReport(ArrayList merchantDtls);
	
	public ArrayList getReceiverList(ArrayList recvData);
	
	public ArrayList getRecvPurpose(ArrayList recvData);
	
	public int addReceiverReqMoney(ReceiverDataObj receiverDataObj , ArrayList list);
	
	public int modifyAccountType(ArrayList<String> recvData);
	
	public ArrayList getRecvAddCount(ArrayList receiverInfo);
						
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/addressBook.jsp, checkNickName.jsp, getBankCityDetails, 

*  Version:				1.00, 14-May-2012

*  Author:				Divesh
*/

public class Receiver implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	static String ACTIVE_VIAMERICAS = EnvProperties.getPropertyValue("ACTIVE_VIAMERICAS") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_VIAMERICAS");
	/**
	 *	Default no parameter constructor
	 */

	public Receiver(){

		repository = new SQLRepository();
	}
	
	
	public ArrayList getReceiverList(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		

		query.append("	SELECT											");  
		query.append("		a.groupId,									"); //0  
		query.append("		a.userId,									"); //1  
		query.append("		a.loginId,									"); //2  
		query.append("		a.nickName,									"); //3  
		query.append("		a.accHolderName,							"); //4  
		query.append("		a.firstName,								"); //5  
		query.append("		a.lastName,									");  //6 
		query.append("		a.receiveModeCode,							");//7  
		query.append("		a.state,									"); //8  
		query.append("		a.city,										"); //9  
		query.append("		a.countryCode,								"); //10  
		query.append("		a.emailId,									"); //11
		query.append("		a.nearestLogisticCity,						");//12  
		query.append("		b.receiveModeDesc,							");//13  
		query.append("		a.bankName,									");//14  
		query.append("		a.bankBranch,								");//15 
		query.append("		a.roleId,									");//16  
		query.append("		c.roleType,									");//17  
		query.append("		d.currencyCode,								");//18 
		query.append("		a.wiseUpdateRequired,						");//19 
		query.append("		a.recvRefNo									");//20

		query.append("	FROM	Receiver a,								");  
		query.append("			ReceiveMode b,							");  
		query.append("			role_mst c,								");
		query.append("			GroupRecvCountryCurrency d				");
		query.append("	WHERE											");  
		query.append("			a.receiveModeCode = b.receivemodeCode	");  
		query.append("	AND		a.roleId = c.roleId						");
		query.append("	AND		a.countryCode = d.countryCode			");
		query.append("	AND		a.groupId = d.groupId					");
		query.append("	AND		d.isActive = 'Y'						");
		query.append("	AND		a.groupId=?								");  
		query.append("	AND		a.userId=?								");  
		query.append("	ORDER BY a.registrationDate DESC				");  

		params.add(groupId.toUpperCase());
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getReceiverList"+query + " \n  params : " + params, "Receiver.java", "Receiver", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverList", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	

	/**
	 * This method provides functionality to get bankName city from bank branch table
	 * 
	 */
	public ArrayList getNickNameDetails(String groupId, String userId, String loginId, String enteredNickName)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			selectQry.append(" SELECT				"); 
			selectQry.append("  	nickName	    "); // 0 
			selectQry.append(" FROM					");
			selectQry.append("  	Receiver	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId = ?		");
			selectQry.append(" AND 	userId = ?		");
			
			if(!loginId.equals(""))
				selectQry.append(" AND 	loginId = ?		");
			
			selectQry.append(" AND 	nickName = ?    ");
			
			params.add(groupId.toUpperCase());
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			
			if(!loginId.equals(""))
			{
				params.add(loginId.toUpperCase()); 
				paramTypes.add(0);
			}
			
			params.add(enteredNickName.toUpperCase()); 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkNickName", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in checkNickName", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getNickNameDetails(String groupId, String userId, String enteredNickName)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			
			selectQry.append(" SELECT				"); 
			selectQry.append("  	nickName	    "); // 0 
			selectQry.append(" FROM					");
			selectQry.append("  	Receiver	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId = ?		");
			selectQry.append(" AND 	userId = ?		");		
			selectQry.append(" AND 	nickName = ?    ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);		
			params.add(enteredNickName.toUpperCase()); 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkNickName", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in checkNickName", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getDuplicateReceiver(ArrayList receiverInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			selectQry.append(" SELECT				"); 
			selectQry.append("  	bankName	    "); // 0 
			selectQry.append("  	, nickName	    "); // 1 
			selectQry.append("  	, firstName	    "); // 2 
			selectQry.append("  	, middleName	"); // 3
			selectQry.append("  	, lastName	    "); // 4 
			selectQry.append(" FROM					");
			selectQry.append("  	Receiver	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId = ?		");
			selectQry.append(" AND 	userId = ?		");		
			selectQry.append(" AND 	bankName = ?    ");
			if("ALN".equals((String)receiverInfo.get(0)))
			{
				if(null != (String)receiverInfo.get(5) && !"".equals((String)receiverInfo.get(5)) && "IBAN".equals((String)receiverInfo.get(5)))
				{
				
					selectQry.append(" AND	micr = ?	");
				}else {
					selectQry.append(" AND	accNumber = ?	");				
				}
			}else {
				selectQry.append(" AND	accNumber = ?	");		
			}
			
			if(null != (String)receiverInfo.get(4) && !"".equals((String)receiverInfo.get(4)))
			{
				selectQry.append(" AND	nickName <> ?	");				
			}
			
			selectQry.append(" AND  status not in ('F','R') "); //failed or rejected
			
			params.add(((String)receiverInfo.get(0)).toUpperCase()); // 0  groupId
			paramTypes.add(0);
			params.add((String)receiverInfo.get(1)); // 1  ,userId
			paramTypes.add(0);
			
			params.add(((String)receiverInfo.get(2)).toUpperCase()); // 2  ,bankName					
			paramTypes.add(0);
			
			if("ALN".equals((String)receiverInfo.get(0)))
			{
				if(null != (String)receiverInfo.get(5) && !"".equals((String)receiverInfo.get(5)) && "IBAN".equals((String)receiverInfo.get(5)))
 				{
  
					params.add((String)receiverInfo.get(3));// 4 ,micr IBAN DATA		
					paramTypes.add(0);
				}else {
					params.add(encDec.encryptE((String)receiverInfo.get(3)));// 3  ,accNumber		
					paramTypes.add(0);				
				}
			}else {
				params.add(encDec.encryptE((String)receiverInfo.get(3)));// 3  ,accNumber		
				paramTypes.add(0);	
			}
			 
			if(null != (String)receiverInfo.get(4) && !"".equals((String)receiverInfo.get(4)))
			{
				params.add((String)receiverInfo.get(4));// 4 ,nickName		
				paramTypes.add(0);
			}
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,((String)receiverInfo.get(0)).toUpperCase());
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getDuplicateReceiver", "Receiver.java", "Receiver", t, Logger.CRITICAL, ((String)receiverInfo.get(0)).toUpperCase());
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getDuplicateReceiver", "Receiver.java", "Receiver", t, Logger.CRITICAL, ((String)receiverInfo.get(0)).toUpperCase());
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}	
	
	public boolean getReceiverAddFlag(String userId, String groupId)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT				");
			selectQry.append(" 	a.groupid,			");
			selectQry.append(" 	a.userid,			");	
			selectQry.append(" 	a.primaryDtlsUpdatedDate,	");
			selectQry.append(" 	b.profileUpdateBeneDiff		");	
			selectQry.append(" FROM					");	
			selectQry.append(" 	sender a,			");
			selectQry.append(" 	groupservices  b		");
			selectQry.append(" WHERE				");	
			selectQry.append(" 	a.groupID = b.groupID		");
			selectQry.append(" AND	a.groupid = ?			");
			selectQry.append(" AND	a.userId  = ?			");
			selectQry.append(" AND	a.primaryDtlsUpdatedDate is not NULL	");
			selectQry.append(" AND	b.profileUpdateBeneDiff <>  '-1'	");	
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				selectQry.append(" AND TO_Char(primarydtlsupdateddate + profileupdatebenediff/24 ,'YYYY-MM-DD HH24:MI:SS') < TO_Char(localtimestamp,'YYYY-MM-DD HH24:MI:SS') ");
			else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) 
			    selectQry.append( " AND (primarydtlsupdateddate + (profileupdatebenediff * INTERVAL '1 hour')) < CURRENT_TIMESTAMP " );
			else
				selectQry.append(" AND	DATEADD(hh,profileUpdateBeneDiff,primaryDtlsUpdatedDate) < GETDATE()	");
	
			params.add(groupId); // 0  groupId
			paramTypes.add(0);
			params.add(userId); // 1  ,userId
			paramTypes.add(0);
		
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getReceiverAddFlag" + selectQry + "  params : " + params, "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverAddFlag", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		if(result != null && result.size() > 0)
		{
			return false;
		}
		else
			return true;
	}
	 
	public ArrayList getReceiverBranchDetails(String groupId, String branchId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer(); 
		ArrayList result 				= new ArrayList();		

		
		query.append(" SELECT									");
		query.append("		b.groupId,							");//0
		query.append("		b.emailId,							");//1
		query.append(" 		b.mobile,							");//2
		query.append(" 		b.agencyId,							");//3
		query.append(" 		b.branchId,							");//4		 
		query.append("		b.AGENCYID,							");//5
		query.append("		b.BRANCHID,							");//6
		query.append("		b.BRANCHNAME,						");//7
		query.append("		b.VALIDFROM,						");//8
		query.append("		b.VALIDTO,							");//9
		query.append("		b.CREATEDDATE,						");//10
		query.append("		b.ISACTIVE,							");//11
 		query.append("		b.BRANCHDISPLAYNAME ,              	");//12
 		query.append("		b.ADDRESS1,                  	  	");//13
 		query.append("		b.city ,     	             	  	");//14
 		query.append("		b.zip ,                  	  		");//15
 		query.append("		b.COUNTRYCODE ,                  	");//16
 		query.append("		c.country,                  	  	");//17
 		query.append("		ag.AGENCYNAME                   	");//18
 		query.append("		, b.REMARK                   		");//19

 		query.append("	FROM									");
		query.append("		BRANCHMASTER b,						");
		query.append("		 AGENCYMASTER ag,					");
		query.append("		country c							");

		query.append("	WHERE									");

		query.append("	 b.AGENCYID=ag.AGENCYID 				");
		query.append("	and b.COUNTRYCODE= c.CountryCode  		");
 		query.append("	and		b.groupId = ?						");
		query.append("	AND		b.branchId = ? 					");
		

		params.add(groupId);
		paramTypes.add(0);
		params.add(branchId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverBranchDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	
	public ArrayList getReceiverDetails(ArrayList receiverInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			selectQry.append(" SELECT						"); 
			selectQry.append("  	a.groupId,				"); // 0 
			selectQry.append("  	a.userId,				");	// 1 
			selectQry.append("  	a.loginId,				");	// 2 
			selectQry.append("  	a.nickName,				");	// 3 
			selectQry.append("  	a.roleId,				");	// 4 
			selectQry.append("  	a.registrationDate,		");// 5 
			selectQry.append("  	a.firstName,			");	// 6 
			selectQry.append("  	a.middleName,			");	// 7 
			selectQry.append("  	a.lastName,				");	// 8 
			selectQry.append("  	a.gender,				");	// 9 
			selectQry.append("  	a.dob, 					");	// 10
			selectQry.append("  	a.address1,				");	// 11
			selectQry.append("  	a.countryCode,			");	// 12
			selectQry.append("  	a.state,				");	// 13
			selectQry.append("  	a.city,					");	// 14
			selectQry.append("  	a.pinCode,				");	// 15
			selectQry.append("  	a.emailId,				");	// 16
			selectQry.append("  	a.resPhone,				");	// 17
			selectQry.append("  	a.offPhone,				");	// 18
			selectQry.append("  	a.mobile,				");	// 19
			selectQry.append("  	a.fax,					");	// 20
			selectQry.append("  	a.receiveModeCode,		");	// 21
			selectQry.append("  	a.accHolderName,		");	// 22
			selectQry.append("  	a.accNumber,			");	// 23
			selectQry.append("  	a.accType,				");	// 24
			selectQry.append("  	a.micr,					");	// 25
			selectQry.append("  	a.bankName,				");	// 26
			selectQry.append("  	a.bankBranch,			");	// 27
			selectQry.append("  	a.bankCity,				");	// 28
			selectQry.append("  	a.bankState,			");	// 29
			selectQry.append("  	a.isSameBank,			");	// 30
			selectQry.append("  	a.nearestLogisticCity,	");	// 31
			selectQry.append("  	a.uniqueIdentifierType,	");	// 32
			selectQry.append("  	a.uniqueIdentifierValue,");	// 33
			selectQry.append("  	a.relationship,			");	// 34
			if("ALN".equals(((String)receiverInfo.get(0)).toUpperCase())) {
			selectQry.append("  (select cc1.country from Country cc1 where a.field1 = cc1.countryCode ), "); // 35
			}
			else{
				selectQry.append("  	a.field1,				");	// 35
			}
			selectQry.append("  	a.field2,				");	// 36
			selectQry.append("  	a.purpose,				");	// 37
			selectQry.append("  	a.receiverType,			");	// 38
			selectQry.append("  	a.status,				");	// 39
			selectQry.append("		b.recvNickname,			");	// 40
			selectQry.append("		a.schemeCode,			");	// 41
			selectQry.append("		a.isSameBank,			");	// 42
			selectQry.append("		a.address2,				");	// 43
			selectQry.append("		c.country,				");	// 44
			selectQry.append("		b.isInstantTransfer	,	");	// 45
			selectQry.append("		a.recvCountryCode,		");	// 46
			selectQry.append("		a.occupation,			");	// 47
			selectQry.append("		a.otpStatus	,			");	// 48
			selectQry.append("		d.docName,				");	// 49
			selectQry.append("		e.occupationName,		");	// 50
			selectQry.append("		a.currencyCode,			");	// 51
			selectQry.append("		f.receiveModeDesc,		");	// 52
			selectQry.append("		g.stateCode,			");	// 53
			selectQry.append("		i.relationshipValue,	");	// 54
			selectQry.append("		i.relationship,			");	// 55
			selectQry.append("		a.wisereceiverid,		");	// 56
			selectQry.append("		a.FAVORITEFLAG,			");	// 57
			selectQry.append("		a.viAmericaReceiverId,	");	// 58
			selectQry.append("		a.COMMENTS,				");	// 59			
			selectQry.append("		gp.purpose,				");	// 60		
			selectQry.append("		a.wiseUpdateRequired,	"); // 61	
			selectQry.append("		a.recvRefNo	,			"); // 62
			selectQry.append("		a.IsBlocked,			"); // 63
			selectQry.append("		nc.NATIONALITY,			"); // 64

			if ("ALN".equals(((String)receiverInfo.get(0)).toUpperCase())) {
			    if ("ORACLE".equals(SQLRepository.getDatabaseType(((String)receiverInfo.get(0)).toUpperCase()))) {
			        selectQry.append(" (SELECT bb.ifscCode FROM BankBranch bb WHERE bb.isActive='Y' AND bb.bankName = a.bankName AND bb.branchName = a.bankBranch FETCH FIRST 1 rows only) "); // Oracle
			    } else if ("POSTGRE".equals(SQLRepository.getDatabaseType(((String)receiverInfo.get(0)).toUpperCase()))) {
			        selectQry.append(" (SELECT bb.ifscCode FROM BankBranch bb WHERE bb.isActive='Y' AND bb.bankName = a.bankName AND bb.branchName = a.bankBranch LIMIT 1) "); // PostgreSQL
			    } else { // SQL Server
			        selectQry.append(" (SELECT TOP 1 bb.ifscCode FROM BankBranch bb WHERE bb.isActive='Y' AND bb.bankName = a.bankName AND bb.branchName = a.bankBranch) "); // SQL Server
			    }
			} else {
			    if ("ORACLE".equals(SQLRepository.getDatabaseType(((String)receiverInfo.get(0)).toUpperCase()))) {
			        selectQry.append(" (SELECT gb.bankId FROM GroupBanks gb, BankBranch bb WHERE gb.groupId=a.groupId AND gb.bankId=bb.bankId AND gb.isActive='Y' AND bb.bankName = a.bankName FETCH FIRST 1 rows only) "); // Oracle
			    } else if ("POSTGRE".equals(SQLRepository.getDatabaseType(((String)receiverInfo.get(0)).toUpperCase()))) {
			        selectQry.append(" (SELECT gb.bankId FROM GroupBanks gb, BankBranch bb WHERE gb.groupId=a.groupId AND gb.bankId=bb.bankId AND gb.isActive='Y' AND bb.bankName = a.bankName LIMIT 1) "); // PostgreSQL
			    } else { // SQL Server
			        selectQry.append(" (SELECT TOP 1 gb.bankId FROM GroupBanks gb, BankBranch bb WHERE gb.groupId=a.groupId AND gb.bankId=bb.bankId AND gb.isActive='Y' AND bb.bankName = a.bankName) "); // SQL Server
			    }
			}

			
			if("ALN".equals(((String)receiverInfo.get(0)).toUpperCase()))
			{
				selectQry.append("		,a.DisplayFirstName			"); // 66
				selectQry.append("		,a.DisplayMiddleName			"); // 67
				selectQry.append("		,a.DisplayLastName			"); // 68
				selectQry.append("		,a.DisplayEmailID			"); // 69
			}
			else
			{
				selectQry.append("		,''							"); // 66
				selectQry.append("		,''							"); // 67
				selectQry.append("		,''							"); // 68
				selectQry.append("		,''							"); // 69				
			}
			
			selectQry.append("		,c.isoCountryCode				"); // 70
			
			if("IFR".equals(((String)receiverInfo.get(0)).toUpperCase()) || "RRR".equals(((String)receiverInfo.get(0)).toUpperCase()))
				selectQry.append("		,a.singXReceiverId			"); // 71
			else
				selectQry.append("		,''							"); // 71
			
			selectQry.append("		,u.loginId						"); // 72
			selectQry.append("		,snd.singxSenderId				"); // 73
			selectQry.append("		,a.bankAddress					"); // 74
			selectQry.append("		,a.corrBankSwift				"); // 75
			selectQry.append("		,a.corrBank						"); // 76
			selectQry.append("		,a.corrBankAddress				"); // 77
			selectQry.append("		,a.corrBankCountry				"); // 78
			selectQry.append("		,a.corrBankAccount				"); // 79
			selectQry.append("		,a.channelId					"); // 80
			selectQry.append("		,a.bankId 						"); // 81
			
			if("ALN".equals(((String)receiverInfo.get(0)).toUpperCase()))
			{
				selectQry.append("		,(select TOP 1 ifscCode from BankBranch where bankId = a.bankId and bankName = a.bankName and branchName = a.bankBranch) as 'recvBranchifscCode' "); // 82
			}else {
				selectQry.append("		,''							"); // 82
			}
			selectQry.append("		,a.updatedDate						"); // 83
			
			if("ALN".equals(((String)receiverInfo.get(0)).toUpperCase()))
			{
				selectQry.append("		,a.VPAId 						"); // 84
				selectQry.append("		,a.VPANAME 						"); // 85
			}else {
				selectQry.append("		,''							"); // 84
				selectQry.append("		,''							"); // 85
			}
			selectQry.append("		,cb.country						"); // 86
			if("ORACLE".equals(SQLRepository.getDatabaseType(((String)receiverInfo.get(0)).toUpperCase())))
				selectQry.append(" 	,(SELECT gb.bankCode FROM GroupBanks gb, BankBranch bb WHERE gb.groupId=a.groupId AND gb.bankId=bb.bankId AND gb.isActive='Y' AND bb.bankName = a.bankName and gb.groupId=a.groupId and gb.countryCode=a.countryCode and gb.isActive='Y' FETCH FIRST 1 rows only )  "); //87
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(((String)receiverInfo.get(0)).toUpperCase()))) 
				selectQry.append(" 	,(SELECT gb.bankCode FROM GroupBanks gb, BankBranch bb WHERE gb.groupId=a.groupId AND gb.bankId=bb.bankId AND gb.isActive='Y' AND bb.bankName = a.bankName and gb.groupId=a.groupId and gb.countryCode=a.countryCode and gb.isActive='Y' LIMIT 1 )  "); //87
			else
				selectQry.append("	,( SELECT TOP 1 gb.bankCode FROM GroupBanks gb, BankBranch bb WHERE gb.groupId=a.groupId AND gb.bankId=bb.bankId AND gb.isActive='Y' AND bb.bankName = a.bankName and gb.groupId=a.groupId and gb.countryCode=a.countryCode and gb.isActive='Y')	"); // 87	
			
			if("ALN".equals(((String)receiverInfo.get(0)).toUpperCase()))
			{
				selectQry.append("		,wl.walletName										"); // 88
				selectQry.append("		,wl.countryCode as 'walletCountryCode'				"); // 89
				selectQry.append("		,wl.countryCurrency as 'walletCountryCurrency'		"); // 90
				selectQry.append("		,wl.walletServiceCode1								"); // 91
				selectQry.append("		,wl.walletServiceCode2								"); // 92
				selectQry.append("		,wl.disburseIntId									"); // 93
			}else {
				selectQry.append("		,'','','','','',''									"); // 88-93
			}
			
			selectQry.append("		,a.userRefNo											"); // 94
			if("ALN".equals(((String)receiverInfo.get(0)).toUpperCase()))
			{
				selectQry.append("		,a.panNo									"); // 95
				selectQry.append("		,a.panType									"); // 96
				selectQry.append("		,a.panExpiry								"); // 97
				selectQry.append("		,(select TOP 1 b.bankName from Bank b  where b.bankId = a.bankId AND b.isActive = 'Y' )	 "); // 98
			}else {
				selectQry.append("		,'','','',''									"); // 95,96,97	,98			
			}
			
			selectQry.append(" 	,snd.additionalInfo10	"); //99
			
			if("SCB".equals((String)receiverInfo.get(0)))
				selectQry.append(" 	,st.stateCode1		"); //100
			else
				selectQry.append(" 	,''					"); //100
			
			selectQry.append(" FROM						");
			selectQry.append("  	Receiver a			");			
			selectQry.append("			LEFT JOIN (SELECT DISTINCT recvUserId, groupId,recvNickName, recvroleid, isInstantTransfer ");
			selectQry.append("			FROM  VerifiedSenderReceiver) b ON a.userid = b.recvUserId 				");
			selectQry.append("			AND a.groupid = b.groupId AND a.nickname = b.recvNickName				");
			selectQry.append("			AND a.roleid = b.recvRoleId LEFT JOIN DocumentMaster d on d.docType = a.uniqueIdentifierType and d.idFor='RECV'");
			
			if("POSTGRE".equals(SQLRepository.getDatabaseType(((String)receiverInfo.get(0)).toUpperCase()))) 
				selectQry.append(" 			LEFT JOIN Occupation e  ON e.occId = NULLIF(a.occupation,'')::INTEGER ");
			else
				selectQry.append("			LEFT JOIN Occupation e ON e.occId = a.occupation 						");

			selectQry.append("			LEFT JOIN ReceiveMode f ON f.receiveModeCode = a.receiveModeCode 		");
			selectQry.append("			LEFT JOIN State g ON g.state = a.state 	and a.recvCountryCode = g.countryCode			");
			
			if("C2R".equals((String)receiverInfo.get(0)))
				selectQry.append("			LEFT JOIN GroupPurpose gp ON gp.groupId = a.groupId and gp.purposeCode = a.purpose and gp.isActive = 'Y'		");
			else
				selectQry.append("			LEFT JOIN GroupPurpose gp ON gp.groupId = a.groupId and gp.purposeCode = a.purpose		");
			
			selectQry.append("			LEFT JOIN relationship i ON  i.groupId = a.groupId and (i.relationship = a.relationship OR i.relationshipValue = a.relationship) ");
			selectQry.append("			LEFT JOIN country nc on nc.countryCode = a.FIELD1 						");
			selectQry.append("			LEFT JOIN usermaster u on a.userId=u.userId and a.groupId=u.groupId		");
			selectQry.append("			LEFT JOIN Sender snd on a.userId=snd.userId and a.groupId=snd.groupId		");
			selectQry.append("			LEFT JOIN country cb on cb.countryCode = a.corrBankCountry				");
			
			if("ALN".equals(((String)receiverInfo.get(0)).toUpperCase()))
			{
				selectQry.append("			LEFT JOIN WalletMaster wl ON wl.wid = a.VPANAME						");
			}
			
			if("SCB".equals(((String)receiverInfo.get(0)).toUpperCase()))
				selectQry.append("			LEFT JOIN State st ON st.state = a.state and a.FIELD2 = st.countryCode		");
			
			selectQry.append(" 		, Country c				");
			selectQry.append(" WHERE						");
			selectQry.append("  	a.groupId = ?			");
			selectQry.append("  AND	a.userId 	= ?			");
			selectQry.append("  AND	a.recvCountryCode 	= c.countryCode		");
			

			params.add(((String)receiverInfo.get(0)).toUpperCase()); // 0  groupId
			paramTypes.add(0);
			params.add((String)receiverInfo.get(1)); // 1  ,userId
			paramTypes.add(0);
			
			/*if (!((String)receiverInfo.get(2)).equals(""))
			{
				selectQry.append("  AND	a.loginId = ?			");
			
				params.add(((String)receiverInfo.get(2)).toUpperCase()); // 2  ,loginId					
				paramTypes.add(0);	
			}*/
			
			if(null != ((String)receiverInfo.get(3)) && !((String)receiverInfo.get(3)).equals(""))
			{
				selectQry.append("  AND	a.nickName = ?		");	
				
				params.add(((String)receiverInfo.get(3)).toUpperCase());// 3  ,nickName		
				paramTypes.add(0);
			}
			
			if(null != receiverInfo && receiverInfo.size() > 4) 
			{
				if (!((String)receiverInfo.get(4)).equals(""))
				{
					selectQry.append("  AND	(a.nickName LIKE ? OR a.bankName LIKE ?  OR a.firstName = ? OR a.lastName = ? OR a.accNumber = ? OR a.accHolderName = ?)	");	
					
					params.add("%" +((String)receiverInfo.get(4)).toUpperCase().replace("_","[_]") + "%");		
					paramTypes.add(0);
					
					params.add("%" +((String)receiverInfo.get(4)).replace("_","[_]") + "%");		
					paramTypes.add(0);
					
					params.add(encDec.encryptE(((String)receiverInfo.get(4)).replace("_","[_]").toUpperCase()));		
					paramTypes.add(0);
					
					params.add(encDec.encryptE(((String)receiverInfo.get(4)).replace("_","[_]").toUpperCase()));		
					paramTypes.add(0);
					
					params.add(encDec.encryptE(((String)receiverInfo.get(4)).replace("_","[_]").toUpperCase()));		
					paramTypes.add(0);
					
					params.add(encDec.encryptE(((String)receiverInfo.get(4)).replace("_","[_]").toUpperCase()));		
					paramTypes.add(0);

				}
			}
			
			if(null != receiverInfo && receiverInfo.size() > 5) 
			{
				if (!((String)receiverInfo.get(5)).equals("") && ((String)receiverInfo.get(5)).equals("VALID")) 
				{
					if((null == ACTIVE_VIAMERICAS || "".equals(ACTIVE_VIAMERICAS)) || !(ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+((String)receiverInfo.get(0)).toUpperCase()+",") > -1))
						selectQry.append("  AND	status = 'V'		");	
				}
			}
			
			if(null != receiverInfo && receiverInfo.size() > 6)
			{
				if (!((String)receiverInfo.get(6)).equals(""))
				{
					selectQry.append(" AND a.FAVORITEFLAG = ?	");	
					
					params.add((String)receiverInfo.get(6));// 6  ,FAVORITEFLAG		
					paramTypes.add(0);
				}
			}
			
			if(null != receiverInfo && receiverInfo.size() > 7)
			{
				if (!((String)receiverInfo.get(7)).equals(""))
				{
					selectQry.append(" AND a.countryCode = ?	");	
					selectQry.append(" AND a.currencyCode = ?	");	
					
					params.add((String)receiverInfo.get(7));// 7  ,countryCode		
					paramTypes.add(0);
					
					params.add((String)receiverInfo.get(8));// 8  ,currencyCode		
					paramTypes.add(0);
				}
			}
			
			if(null != receiverInfo && receiverInfo.size() > 9)
			{
				if (!((String)receiverInfo.get(9)).equals(""))
				{
					selectQry.append(" AND a.receiveModeCode = ?	");	
					
					params.add((String)receiverInfo.get(9));// 9  ,receiveModeCode		
					paramTypes.add(0);
				}
			}

			selectQry.append("ORDER BY a.registrationDate desc");
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)receiverInfo.get(0));
				
				if("ALN".equals((String)receiverInfo.get(0)))
					RGUtil.decryptRowData(result, 6, 7, 8, 10, 11, 16, 19, 23 , 22, 43, 66, 67, 68, 69);
				else
					RGUtil.decryptRowData(result, 6, 7, 8, 10, 11, 16, 19, 23 , 22, 43, 79);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getReceiverDetails" + selectQry + "  params : " + params, "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)receiverInfo.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)receiverInfo.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	/**
	 * This method provides functionality to get Receive Mode Code DropDown data 
	 * 
	 */
	public ArrayList getGroupCountryCurrencyReceiveModeList(String groupId, String recvCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT										");
		query.append(" 		a.groupId,								");
		query.append(" 		b.groupName,							");
		query.append(" 		a.countryCode,							");
		query.append(" 		c.country, 								");
		query.append(" 		a.currencyCode, 						");
		query.append(" 		d.currency, 							");
		query.append(" 		e.receiveModeCode, 						");
		query.append(" 		e.receiveModeDesc, 						");
		query.append("		a.isActive								");
		query.append(" FROM 										");
		query.append(" 		GroupCountryCurrencyRecvMode a, 		");
		query.append(" 		GroupMaster b, 							");
		query.append(" 		Country c,								");
		query.append(" 		Currency d,								");
		query.append(" 		ReceiveMode e							");
		query.append(" WHERE 										");
		query.append(" 		a.groupId = b.groupId 					");
		query.append(" AND	a.countryCode = c.countryCode			");
		query.append(" AND	a.currencyCode = d.currencyCode			");
		query.append(" AND	a.receiveModeCode  = e.receiveModeCode	");
		query.append(" AND	a.isActive	= 'Y'						");
		query.append(" AND	a.groupId	= ?							");
		query.append(" AND	c.countryCode	= ?						");	

		params.add(groupId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupCountryCurrencyReceiveModeList", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	/**
	 * This method provides functionality to add receiver in Receiver Table
	 * 
	 */
	public int addReceiver(ReceiverDataObj receiverDataObj)
	{ 
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();		
		StringBuffer insQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;	
		String userId 									= "";
		String currentdatetime = SQLRepository.getCurrentDatetime(receiverDataObj.getGroupId());
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			if(!(receiverDataObj.getRoleIdRecv()).equals("3") )  // 4 roleIdRecv NOT equals 3 RECV
			{
				/**	Added for UserMaster */
				
				RGSequence rgSeq = new RGSequence();
				RGUser rgUser    = new RGUser();
				userId           = rgSeq.getNextUserId(receiverDataObj.getGroupIdRecv());	
				insQry           = new StringBuffer();

				insQry.append(" INSERT INTO UserMaster (						");
				insQry.append("		groupId,									");//0   
				insQry.append("		userId,										");//1   
				insQry.append("		roleId,										");//2    
				insQry.append("		loginId,									");//3  
                insQry.append("		password,									");//4  
				insQry.append("		emailId,									");//5  
				insQry.append("		alternateEmailId,							");//6  
				insQry.append("		registrationDate,							");//7   
				insQry.append("		firstName,									");//8 
				insQry.append("		middleName,									"); //9  
				insQry.append("		lastName,									");//10  
				insQry.append("		gender,										");//11   
				insQry.append("		dob,										");//12  
				insQry.append("		telNo,										"); //13 
				insQry.append("		fax,										");//14  
				insQry.append("		mobile,										");//15  
				insQry.append("		forceChangePassword,						");//16 
				insQry.append("		lastPasswordChangeDate,						");//17  
				insQry.append("		nextPasswordChangeDate,						");//18   
				insQry.append("		isActive,									"); //19 
				insQry.append("		isLocked,									");//20  
				insQry.append("     eventType,									");//21 
				insQry.append("     userRefNo,									");
				insQry.append("     ipAddress,									");//22                
				insQry.append("     createdBy,									");//23  
				insQry.append("		createdUlId,								");
				insQry.append("     createdDate,								");//24   
				insQry.append("     updatedBy,									");//25 
				insQry.append("		updatedUlId,								");
				insQry.append("		countryCode,								");
				insQry.append("     updatedDate)   VALUES (                     "); //27
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");		
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" " + currentdatetime + ",		");//registrationDate
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");//mobile
				insQry.append(" 'Y',			");//forceChangePassword				
				insQry.append(" " + currentdatetime + ",		");//lastPasswordChangeDate
				insQry.append(" DATEADD(day, " + (EnvProperties.getValue(receiverDataObj.getRoleType() + "_FORCE_PASSWORD_CHANGE_DAYS") == null ? EnvProperties.getValue("_FORCE_PASSWORD_CHANGE_DAYS") : EnvProperties.getValue(receiverDataObj.getRoleType() + "_FORCE_PASSWORD_CHANGE_DAYS")) + ", " + currentdatetime + "), ");//nextPasswordChangeDate
				insQry.append(" 'Y',			");//isActive
				insQry.append(" 'N',			");//isLocked
				insQry.append(" 'Registration',	");//eventType
				insQry.append(" ? ,				");//userRefNo
				insQry.append(" ? ,				");//ipAddress
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" " + currentdatetime + ",		");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" ? ,				");
				insQry.append(" " + currentdatetime + ")		");

				quries.add(insQry.toString());
				
				if(EnvProperties.getValue(receiverDataObj.getRoleType() + "_FORCE_PASSWORD_CHANGE_DAYS") == null)
					Logger.log("In addReceiver(): Value not found in globalremit.xml for " + receiverDataObj.getRoleType() + "_FORCE_PASSWORD_CHANGE_DAYS", "Receiver.java", "MissingKeys", null, Logger.INFO,receiverDataObj.getGroupId());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add(receiverDataObj.getGroupIdRecv().toUpperCase());//groupIdRecv
				paramTypes.add(0);
				params.add(userId);//userId
				paramTypes.add(0);
				params.add(receiverDataObj.getRoleIdRecv());//roleIdRecv
				paramTypes.add(0);
				params.add((receiverDataObj.getLoginIdRecv()).toUpperCase());//loginIdRecv 
				paramTypes.add(0);
				//params.add(rgUser.getReceiverPassword(receiverDataObj.getNickName())); //Nick Name
				//params.add(rgUser.getReceiverPassword("password",receiverDataObj.getGroupId())); //Nick Name
				//paramTypes.add(0);
				
				params.add(rgUser.getReceiverPassword("password",userId)); //Nick Name
				paramTypes.add(0);
				params.add(encDec.encryptE(receiverDataObj.getEmailId().toUpperCase()));//emailId
				paramTypes.add(0);
				params.add(receiverDataObj.getAlternateEmailId() == null ? "" : receiverDataObj.getAlternateEmailId());//alternateEmailId
				paramTypes.add(0);
				
				params.add(encDec.encryptE(receiverDataObj.getFirstName().toUpperCase()));//firstName
				paramTypes.add(0);
				params.add(encDec.encryptE(receiverDataObj.getMiddleName().toUpperCase()));//middleName
				paramTypes.add(0);
				params.add(encDec.encryptE(receiverDataObj.getLastName().toUpperCase()));//lastName
				paramTypes.add(0);
				
				params.add(receiverDataObj.getGender());//gender
				paramTypes.add(0);
				params.add(encDec.encryptE(receiverDataObj.getDob()));  //DOB
				paramTypes.add(0);
				params.add(receiverDataObj.getResPhone());//telNo   
				paramTypes.add(0);
				params.add(receiverDataObj.getFax());//fax
				paramTypes.add(0);
				params.add(encDec.encryptE(receiverDataObj.getMobile()));//mobile
				paramTypes.add(0);
				params.add(receiverDataObj.getRecvRefNo() == null ? "" : receiverDataObj.getRecvRefNo());//userRefNo
				paramTypes.add(0);
				params.add(receiverDataObj.getIpaddress());//ipAddress
				paramTypes.add(0);
				params.add(userId); //receiverDataObj.getLoginId());//createdBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add(userId) ; //receiverDataObj.getLoginId());//updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add(receiverDataObj.getCountryCode()) ; //receiverDataObj.getLoginId());//updatedBy
				paramTypes.add(0);
			
				//Logger.log("Error in addReceiver step 2", "Receiver.java", "Receiver", null, Logger.INFO);	

				paramsList.add(params);
				paramTypesList.add(paramTypes);
				/**	Added for UserMaster */	
			}

			insQry = new StringBuffer();
			insQry.append(" INSERT INTO Receiver ");  	
			insQry.append("	(groupId		");  // 0
			insQry.append("	,userId			");  // 1
			insQry.append("	,loginId		");  // 2
			insQry.append("	,nickName		");  // 3
			insQry.append("	,roleId			");  // 4
			insQry.append("	,registrationDate	");  // 5
			insQry.append("	,firstName		");  // 6
			insQry.append("	,middleName		");  // 7
			insQry.append("	,lastName		");  // 8
			insQry.append("	,gender			");  // 9
			insQry.append("	,dob			");  // 10
			insQry.append("	,address1		");  // 11
			insQry.append("	,countryCode	");  // 12
			insQry.append("	,state			");  // 13
			insQry.append("	,city			");  // 14
			insQry.append("	,pinCode		");  // 15
			insQry.append("	,emailId		");  // 16
			insQry.append("	,resPhone		");  // 17
			insQry.append("	,offPhone		");  // 18
			insQry.append("	,mobile			");  // 19
			insQry.append("	,fax			");  // 20
			insQry.append("	,receiveModeCode");  // 21
			insQry.append("	,accHolderName	");  // 22
			insQry.append("	,accNumber		");  // 23
			insQry.append("	,accType		");  // 24
			insQry.append("	,micr			");  // 25
			insQry.append("	,bankName		");  // 26
			insQry.append("	,bankBranch		");  // 27
			insQry.append("	,bankCity		");  // 28
			insQry.append("	,bankState		");  // 29
			insQry.append("	,isSameBank		");  // 30
			insQry.append("	,nearestLogisticCity 	"); // 31
			insQry.append("	,uniqueIdentifierType 	"); // 32
			insQry.append("	,uniqueIdentifierValue 	"); // 33
			insQry.append("	,relationship 			"); // 34
			insQry.append("	,field1 				"); // 35
			insQry.append("	,field2 				"); // 36
			insQry.append("	,receiverType 			"); // 37
			insQry.append("	,status 				"); // 38
			insQry.append("	,purpose 				"); // 39
			insQry.append("	,channelId 				"); // 40			
			insQry.append("	,occupation				"); // 41
			insQry.append("	,schemeCode				"); // 42
			insQry.append("	,currencyCode			"); // 43			
			insQry.append("	,GST					"); // 44			
			insQry.append("	,COMMENTS				"); // 45
			insQry.append("	,recvCountryCode		"); // 46
			insQry.append("	,address2				"); // 47
			insQry.append("	,otpStatus				"); // 48
			insQry.append("	,updatedBy				"); // 49
			insQry.append("	,updatedUlId			"); // 50
			insQry.append("	,updatedDate			"); // 51
			insQry.append("	,registrationDate_tz	"); // 52
			insQry.append("	,isOwnAccount			"); // 53
			insQry.append(" ,recvRefNo				");	// 54
			insQry.append(" ,FAVORITEFLAG			"); // 55		
			insQry.append(" ,VPAID					"); // 56
			insQry.append(" ,VPANAME				"); // 57
			insQry.append(" ,agentId				"); // 58
			
			if("ALN".equals(receiverDataObj.getGroupId()))
			{
				insQry.append("     ,DisplayFirstName 		 			");
				insQry.append("     ,DisplayMiddleName			 		");
				insQry.append("     ,DisplayLastName		 			");
				insQry.append("     ,DisplayEmailID  		 			");
				insQry.append("     ,bankId 		  		 			");
				insQry.append(" 	,bankBranchId						"); 	// 64 branchId
			}
			
			insQry.append(" ,corrBankSwift					"); // 59
			insQry.append(" ,corrBank						"); // 60
			insQry.append(" ,corrBankAddress				"); // 61
			insQry.append(" ,corrBankCountry				"); // 62
			insQry.append(" ,corrBankAccount				"); // 63
			insQry.append(" ,bankAddress					"); // 64
			insQry.append(" ,userRefNo						"); // 65
			
			if("ALN".equals(receiverDataObj.getGroupId()))
			{
				insQry.append(" ,panNo					"); // 66
				insQry.append(" ,panType				"); // 67
				insQry.append(" ,panExpiry				"); // 68
			}
			
			if("OB".equals(receiverDataObj.getGroupId()))
			{
				insQry.append(" ,bankId 		  		 			");
			}
						 
			if(null != receiverDataObj.getQryMap() && receiverDataObj.getQryMap().size() > 0)
			{
				if(receiverDataObj.getQryMap().containsKey("Receiver"))
				{
					ArrayList<Object> tbData = receiverDataObj.getQryMap().get("Receiver");
					if(null != tbData && tbData.size() > 0)
					{
						ArrayList<String> columns = (ArrayList<String>)tbData.get(0);
						
						for(int i=0; i < columns.size(); i++)
						{
							insQry.append("		,"+columns.get(i)+"		");
						}
					}
				}
			}
			
			
			insQry.append("    ) VALUES	"); 
			insQry.append("    ( ?,?,?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?,?,	");	
			insQry.append("		 ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,? ,?,?,?,?,?,?,?,	");	
			
			insQry.append("		 ?,?, ? , " + currentdatetime  + ",		 			");
			
			if("SQL".equals(SQLRepository.getDatabaseType(receiverDataObj.getGroupId()))) {
				insQry.append(" GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? , ");
			} else {
				insQry.append(" "+currentdatetime + " , ");
			}
		
			insQry.append("  ?, ?, ?, ?, ?, ?");
			
			if("ALN".equals(receiverDataObj.getGroupId()))
				insQry.append(", ?, ?, ?, ? ,?, ?");
			
			insQry.append(", ?, ?, ?, ? , ?, ?, ?");
			
			if("ALN".equals(receiverDataObj.getGroupId()))
				insQry.append(", ?, ?, ? "); // 66, 67, 68 
			
			if("OB".equals(receiverDataObj.getGroupId()))
				insQry.append(", ? ");
			
			if(null != receiverDataObj.getQryMap() && receiverDataObj.getQryMap().size() > 0)
			{
				if(receiverDataObj.getQryMap().containsKey("Receiver"))
				{
					ArrayList<Object> tbData = receiverDataObj.getQryMap().get("Receiver");
					if(null != tbData && tbData.size() >0)
					{
						ArrayList<String> columns = (ArrayList<String>)tbData.get(0);
						
						for(int i=0; i < columns.size(); i++)
						{
							insQry.append("		, ?		");
						}
					}
				}
			}
			
			insQry.append(" ) 			");
			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();


			
			if(!(receiverDataObj.getRoleIdRecv()).equals("3") )  // 4 roleIdRecv NOT equals 3 RECV
			{
				params.add(receiverDataObj.getGroupIdRecv().toUpperCase()); // 0  groupId
				paramTypes.add(0);
				params.add(userId);						// 1  ,userId
				paramTypes.add(0);
				//params.add(receiverDataObj.getLoginIdRecv().toUpperCase()); // 2  ,loginIdRecv
				params.add(userId);		
				paramTypes.add(0);
			}
			else
			{
				params.add(receiverDataObj.getGroupId().toUpperCase()); // 0  groupId
				paramTypes.add(0);
				params.add(receiverDataObj.getUserId()); // 1  ,userId
				paramTypes.add(0);
																					//ArrayList receiverInfo Numbering
				//params.add(receiverDataObj.getLoginId()); // 2  ,loginId						//0	 groupId	
				params.add(receiverDataObj.getUserId()); 		
				paramTypes.add(0);
			}																			//1	 userId  
			
			params.add(receiverDataObj.getNickName().toUpperCase());// 3  ,nickName						//2	 loginId              
			paramTypes.add(0);															//3	 nickName             
			params.add(receiverDataObj.getRoleIdRecv()); // 4  ,roleId						//4	 roleIdRecv               
			paramTypes.add(0);																                        
			params.add(encDec.encryptE(receiverDataObj.getFirstName().toUpperCase())); // 6  ,firstName					//5	roleType      
			paramTypes.add(0);															//6	 firstName            
			params.add(encDec.encryptE(receiverDataObj.getMiddleName().toUpperCase())); // 7  ,middleName					//7	 middleName           
			paramTypes.add(0);															//8	 lastName	      
			params.add(encDec.encryptE(receiverDataObj.getLastName().toUpperCase())); // 8  ,lastName					//9	 gender	              
			paramTypes.add(0);															//10 dob	              
			params.add(receiverDataObj.getGender());// 9  ,gender						//11 address1	      
			paramTypes.add(0);															//12 countryCode	      
			params.add(encDec.encryptE(receiverDataObj.getDob()));// 10 ,dob	 						//13 state                    
			paramTypes.add(0);															//14  city                    
			params.add(encDec.encryptE(receiverDataObj.getAddress1()));  // 11 ,address1								              
			paramTypes.add(0);															//16 emailId	              
			params.add(receiverDataObj.getCountryCode());// 12 ,countryCode					//17 resPhone	              
			paramTypes.add(0);															//18 offPhone	              
			params.add(receiverDataObj.getState().toUpperCase()); // 13 ,state						//19 mobile		      
			paramTypes.add(0);															//20 fax		      
			params.add(receiverDataObj.getCity().toUpperCase()); // 14 ,city						//21 receiveModeCode          
			paramTypes.add(0);															//22 accHolderName            
			params.add(receiverDataObj.getPincode().toUpperCase()); // 15 ,pinCode					//23 accNumber                
			paramTypes.add(0);															//24 accType                  
			params.add(encDec.encryptE(receiverDataObj.getEmailId().toUpperCase())); // 16 ,emailId					//25 micr                     
			paramTypes.add(0);															//26 bankName                 
			params.add(receiverDataObj.getResPhone()); // 17 ,resPhone					//27 bankBranch               
			paramTypes.add(0);															//28 bankCity                 
			params.add(receiverDataObj.getOffPhone());// 18 ,offPhone					//29 bankState                
			paramTypes.add(0);															//30 isSameBank            
			params.add(encDec.encryptE(receiverDataObj.getMobile()));// 19 ,mobile						//31 nearestLogisticCity      
			paramTypes.add(0);															                              
			params.add(receiverDataObj.getFax()); // 20 ,fax	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiveModeCode());// 21 ,receiveModeCode
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDataObj.getFirstName().toUpperCase() + " " + receiverDataObj.getLastName().toUpperCase()));// 22 ,accHolderName	
			paramTypes.add(0);
			params.add(receiverDataObj.getAccNumber()); // 23 ,accNumber	
			paramTypes.add(0);		
			params.add(receiverDataObj.getAccType());// 24 ,accType	
			paramTypes.add(0);
			params.add(receiverDataObj.getMicr() != null ? receiverDataObj.getMicr().toUpperCase() : receiverDataObj.getMicr());	// 25 ,micr	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankName().toUpperCase());  // 26 ,bankName	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankBranch()); // 27 ,bankBranch	
			paramTypes.add(0);		
			params.add(receiverDataObj.getBankCity());// 28 ,bankCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankState());// 29 ,bankState	
			paramTypes.add(0);
			params.add(receiverDataObj.getIsPartnerBank());// 30 ,isSameBank	
			paramTypes.add(0);
			params.add(receiverDataObj.getNearestLogisticCity());// 31  ,nearestLogisticCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierType());// 32  ,uniqueIdentifierType	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierValue());// 33  ,uniqueIdentifierValue	
			paramTypes.add(0);
			params.add(receiverDataObj.getRelationshipValue());// 34  ,relationship	
			paramTypes.add(0);
			params.add(receiverDataObj.getField1Value());// 35  ,field1	
			paramTypes.add(0);
			params.add(receiverDataObj.getField2Value());// 36  ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiverType());// 37  ,receiverType	
			paramTypes.add(0);
			params.add(receiverDataObj.getStatus());// 38  ,status	
			paramTypes.add(0);
			params.add(receiverDataObj.getPurpose());// 39  ,purpose	
			paramTypes.add(0);
			params.add(receiverDataObj.getChannelId());// 40  ,channelId	
			paramTypes.add(0);
			
			params.add(receiverDataObj.getOccupation());// 41  ,occupation	
			paramTypes.add(0);
			params.add(receiverDataObj.getSchemeCode());// 42  ,schemeCode	
			paramTypes.add(0);
			params.add(receiverDataObj.getCurrencyCode());// 43  ,currencyCode	
			paramTypes.add(0);
			params.add(receiverDataObj.getGst());// 44  ,gst	
			paramTypes.add(0);
			params.add(receiverDataObj.getRemark());// 45  ,remark	
			paramTypes.add(0);
			params.add(receiverDataObj.getRecvCountryCode());// 46  ,recvCountryCode	
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDataObj.getAddress2()));// 47  ,address2	
			paramTypes.add(0);
			params.add(receiverDataObj.getOtpStatus());// 46  ,recvCountryCode	
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));// 44  , userid	
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));// 48  ,ulid	
			paramTypes.add(0);	
			
			if("SQL".equals(SQLRepository.getDatabaseType(receiverDataObj.getGroupId()))) {
				String timeZone_tz = (null == receiverDataObj.getTimeZone_tz() ? "India Standard Time" : receiverDataObj.getTimeZone_tz());
				if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
					timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
		
				params.add(timeZone_tz);	//registration_tz
				paramTypes.add(0);
			}
			
			params.add(receiverDataObj.getIsOwnAccount());	//IsOwnAccount
			paramTypes.add(0);
			params.add(receiverDataObj.getRecvRefNo() == null ? "" : receiverDataObj.getRecvRefNo());	 
			paramTypes.add(0);
			params.add(receiverDataObj.getFavouriteFlag() == null ? "0" : receiverDataObj.getFavouriteFlag());	 
			paramTypes.add(0);
			params.add(receiverDataObj.getVpaId() == null ? "" : receiverDataObj.getVpaId());	 
			paramTypes.add(0);
			params.add(receiverDataObj.getVpaName() == null ? "" : receiverDataObj.getVpaName());	 
			paramTypes.add(0);
			
			params.add(receiverDataObj.getAgentId());//agentId
			paramTypes.add(0);		
			
			if("ALN".equals(receiverDataObj.getGroupId()))
			{
				params.add(encDec.encryptE(receiverDataObj.getFirstName())); // 6  ,dispayfirstName					 
				paramTypes.add(0);															   
				params.add(encDec.encryptE(receiverDataObj.getMiddleName())); // 7  ,dispaymiddleName					      
				paramTypes.add(0);															
				params.add(encDec.encryptE(receiverDataObj.getLastName())); // 8  ,dispaylastName					              
				paramTypes.add(0);
				params.add(encDec.encryptE(receiverDataObj.getEmailId())); // 8  ,dispaylastName					              
				paramTypes.add(0);
				params.add(receiverDataObj.getBankId()); // BankId					              
				paramTypes.add(0);
				
				params.add(receiverDataObj.getBranchId()); // BranchCode				              
				paramTypes.add(0);
			}
			
			params.add(receiverDataObj.getCorrBankSwift() == null ? "" : receiverDataObj.getCorrBankSwift());//corrBankSwift
			paramTypes.add(0);	
			params.add(receiverDataObj.getCorrBank() == null ? "" : receiverDataObj.getCorrBank());//corrBank
			paramTypes.add(0);	
			params.add(receiverDataObj.getCorrBankAddress() == null ? "" : receiverDataObj.getCorrBankAddress());//corrBankAddress
			paramTypes.add(0);	
			params.add(receiverDataObj.getCorrBankCountry() == null ? "" : receiverDataObj.getCorrBankCountry());//corrBankCountry
			paramTypes.add(0);	
			params.add(encDec.encryptE(receiverDataObj.getCorrBankAccount() == null ? "" : receiverDataObj.getCorrBankAccount()));//corrBankAccount
			paramTypes.add(0);	
			params.add(receiverDataObj.getBankAddress() == null ? "" : receiverDataObj.getBankAddress());//bankAddress
			paramTypes.add(0);
			params.add(receiverDataObj.getUserRefNo() == null ? "" : receiverDataObj.getUserRefNo());//ieCode
			paramTypes.add(0);	
			
			if("ALN".equals(receiverDataObj.getGroupId())) {
				params.add(receiverDataObj.getCardNo() == null ? "" : receiverDataObj.getCardNo());			// 66 getCardNo
				paramTypes.add(0);
				params.add(receiverDataObj.getCardType() == null ? "" : receiverDataObj.getCardType());		// 67 getCardType
				paramTypes.add(0);
				params.add(receiverDataObj.getCardExpiry() == null ? "" : receiverDataObj.getCardExpiry());	// 68 getCardExpiry
				paramTypes.add(0);				
			}
			
			if("OB".equals(receiverDataObj.getGroupId()))
			{
				params.add(receiverDataObj.getBankId()); // BankId					              
				paramTypes.add(0);
			}
			
			if(null != receiverDataObj.getQryMap() && receiverDataObj.getQryMap().size() > 0)
			{
				if(receiverDataObj.getQryMap().containsKey("Receiver"))
				{
					ArrayList<Object> tbData = receiverDataObj.getQryMap().get("Receiver");
					if(null != tbData && tbData.size() >0)
					{
						ArrayList<String> dParams = (ArrayList<String>)tbData.get(1);
						ArrayList<Integer> dParamTypes = (ArrayList<Integer>)tbData.get(2);
						
						for(int i=0; i < dParams.size(); i++)
						{
							params.add(dParams.get(i));
							paramTypes.add(dParamTypes.get(i));
						}
					} 
				}
			}
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
		
			//Logger.log("Error in addReceiver step 1", "Receiver.java", "Receiver", null, Logger.INFO);	

			if((receiverDataObj.getRoleIdRecv()).equals("3") )  // 4 roleIdRecv equals 3 
			{
				insQry = new StringBuffer();
				
				insQry.append("   INSERT INTO SenderReceiver ");       
			  //insQry.append("		(sendRecvMap,");//0    
				insQry.append("		(sendGroupId, ");//1    
				insQry.append("		sendUserId,	 ");//2    
				insQry.append("		sendLoginId, ");//3    
				insQry.append("		sendRoleId,	 ");//4    
				insQry.append("		recvUserId,	 ");//5    
				insQry.append("		recvLoginId, ");//6    
				insQry.append("		recvRoleId,	 ");//7    
				insQry.append("		recvNickName) ");//8  
				
				insQry.append("	VALUES	(	 "); //9   
			  //insQry.append("		?,		 ");//10   
				insQry.append("		?,		 ");//11   
				insQry.append("		?,		 ");//12   
				insQry.append("		?,		 "); //13  
				insQry.append("		?,		 ");//14   
				insQry.append("		?,		 ");//15   
				insQry.append("		?,		 ");//16   
				insQry.append("		?,		 ");//17   
				insQry.append("		?)		 ");//18   

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				//params.add("12345"); // 0  sendRecvMap
				//paramTypes.add(0);
				params.add(receiverDataObj.getGroupId().toUpperCase()); // 1  ,sendGroupId
				paramTypes.add(0);											
				params.add(receiverDataObj.getUserId()); // 2  ,sendUserId	
				paramTypes.add(0);
				params.add(receiverDataObj.getUserId());
				//params.add(receiverDataObj.getLoginId().toUpperCase());// 3  ,sendLoginId	
				paramTypes.add(0);											
				params.add(receiverDataObj.getRoleIdSender()); // 4  ,sendRoleId	
				paramTypes.add(0);											
				params.add((receiverDataObj.getRecvUserId() == null || "".equals(receiverDataObj.getRecvUserId())) ? receiverDataObj.getUserId() : receiverDataObj.getRecvUserId()); // 5  ,recvUserId	
				paramTypes.add(0);
				params.add((receiverDataObj.getRecvUserId() == null || "".equals(receiverDataObj.getRecvUserId())) ? receiverDataObj.getUserId() : receiverDataObj.getRecvUserId());//6
				//params.add(receiverDataObj.getLoginId().toUpperCase()); // 6  ,recvLoginId	
				paramTypes.add(0);											
				params.add(receiverDataObj.getRoleIdRecv()); // 7  ,recvRoleId	
				paramTypes.add(0);	
				params.add(receiverDataObj.getNickName().toUpperCase()); // 8  ,recvNickName
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				
				//insert in ReceiverKYC for KYC
				insQry		= new StringBuffer();
				insQry.append(" INSERT INTO ReceiverKYCDetails	");
				insQry.append(" (    					");
				insQry.append(" 	groupId,    		");
				insQry.append(" 	userId,    			");
				insQry.append(" 	nickName,  			");
				insQry.append(" 	roleId    			");
				insQry.append(" ) VALUES (  ");
				insQry.append(" 	? ,  ");
				insQry.append(" 	? ,  ");
				insQry.append(" 	? ,  ");
				insQry.append(" 	?    ");
				insQry.append(" )	     ");

				quries.add(insQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(receiverDataObj.getGroupId().toUpperCase());
				paramTypes.add(0);
				params.add(receiverDataObj.getUserId());
				paramTypes.add(0);				
				params.add(receiverDataObj.getNickName().toUpperCase()); // 8  ,recvNickName
				paramTypes.add(0);
				params.add(receiverDataObj.getRoleIdRecv()); // 7  ,recvRoleId	
				paramTypes.add(0);	
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}

			try 
			{
				//Logger.log("In addReceiver step 2 quries :" + quries + "\n paramsList = " + paramsList, "Receiver.java", "Receiver", null, Logger.INFO);	

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,receiverDataObj.getGroupIdRecv());
				//insertResult = repository.executeQuery(insQry, params, paramTypes);

				if("AU".equals(receiverDataObj.getGroupId()))
				{
					if(insertResult >= 0)
					{	
						//Send Receiver Addition Mail
						EventHandler eh = new EventHandler();
						eh.setGroupId(receiverDataObj.getGroupId());
						eh.setUserId(receiverDataObj.getUserId());
						//eh.setLoginId(receiverDataObj.getLoginId().toUpperCase());
						eh.setRecvNickName(receiverDataObj.getNickName().toUpperCase());
						eh.setEventName(Constants.RECEIVERADD_MAIL);
						//eh.setSubject("Receiver Added");
						eh.raiseEvent();
						
						//Send Registration SMS
						eh.setEventName(Constants.RECEIVERADD_SMS);
						eh.raiseEvent();
					}
				}
				else if((receiverDataObj.getRoleIdRecv()).equals("3") && "N".equals(receiverDataObj.getIsOwnAccount()) && !"HDFC".equalsIgnoreCase(receiverDataObj.getGroupId()))  // 4 roleIdRecv equals 3 
				{
					if((null == ACTIVE_VIAMERICAS || "".equals(ACTIVE_VIAMERICAS)) || !(ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+receiverDataObj.getGroupId().toUpperCase()+",") > -1))
					{	
						if(insertResult >= 0)
						{	
							//Send Receiver Addition Mail
							EventHandler eh = new EventHandler();
							eh.setGroupId(receiverDataObj.getGroupId());
							eh.setUserId(receiverDataObj.getUserId());
							//eh.setLoginId(receiverDataObj.getLoginId().toUpperCase());
							eh.setRecvNickName(receiverDataObj.getNickName().toUpperCase());
							
							if("RXM".equals(receiverDataObj.getGroupId()))
								eh.setEventName((Constants.RECEIVERADD_MAIL)+"_"+receiverDataObj.getSendCountryCode());
							else
								eh.setEventName(Constants.RECEIVERADD_MAIL);
							
							//eh.setSubject("Receiver Added");
							eh.raiseEvent();
							
							//Send Registration SMS
							if("RXM".equals(receiverDataObj.getGroupId()))
								eh.setEventName((Constants.RECEIVERADD_SMS)+"_"+receiverDataObj.getSendCountryCode());
							else
								eh.setEventName(Constants.RECEIVERADD_SMS);
							eh.raiseEvent();
						}
					}
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addReceiver catch 1", "Receiver.java", "Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupId());
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addReceiver", "Receiver.java", "Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupId());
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
	
	public int modifyReceiverAccountDetails(ReceiverDataObj receiverDataObj)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			insQry.append(" UPDATE Receiver SET ");  	
			
			insQry.append("	countryCode = ?		");  // 4
			insQry.append("	,accNumber = ?		");  // 5
			insQry.append("	,accType = ?		");  // 6
			insQry.append("	,micr = ?			");  // 7
			insQry.append("	,bankName = ?		");  // 8
			insQry.append("	,bankBranch	= ? 	");  // 9
			insQry.append("	,bankCity = ?		");  // 10
			insQry.append("	,bankState	= ? 	");  // 11
			insQry.append("	,isSameBank = ?		");  //12
			insQry.append("	,relationship = ? 	"); // 13
			insQry.append("	,field1 = ? 		"); // 14
			insQry.append("	,field2 = ? 		"); // 15
			insQry.append("	,FAVORITEFLAG	= ? 	"); // 16
			insQry.append("	,currencyCode	= ?		"); // 17			
			insQry.append("	,recvCountryCode = ?	"); // 18
			insQry.append("	WHERE	groupId		= ?		"); // 0
			insQry.append(" AND		userId = ?	"); // 1
			insQry.append(" AND		UPPER(nickName) = ? "); // 2
			insQry.append(" AND		roleId = ?	"); // 3
																					//ArrayList receiverInfo Numbering														//14  city                      														//16 emailId	                
			params.add(receiverDataObj.getCountryCode());	// 12 ,countryCode					//17 resPhone	                
			paramTypes.add(0);															//18 offPhone	                
			params.add(receiverDataObj.getAccNumber());	// 23 ,accNumber	
			paramTypes.add(0);		
			params.add(receiverDataObj.getAccType());	// 24 ,accType	
			paramTypes.add(0);
			params.add(receiverDataObj.getMicr());	// 25 ,micr	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankName().toUpperCase()); // 26 ,bankName	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankBranch()); // 27 ,bankBranch	
			paramTypes.add(0);		
			params.add(receiverDataObj.getBankCity());// 28 ,bankCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankState());	// 29 ,bankState	
			paramTypes.add(0);
			params.add(receiverDataObj.getIsPartnerBank());	// 30 ,isSameBank	
			paramTypes.add(0);
			params.add(receiverDataObj.getRelationshipValue());	// 34 ,relationship	
			paramTypes.add(0);
			params.add(receiverDataObj.getField1Value());	// 35 ,field1	
			paramTypes.add(0);
			params.add(receiverDataObj.getField2Value());	// 36 ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getFavouriteFlag());	 	
			paramTypes.add(0);
			params.add(receiverDataObj.getCurrencyCode());	 	
			paramTypes.add(0);
			params.add(receiverDataObj.getRecvCountryCode());	 	
			paramTypes.add(0);
			
			params.add(receiverDataObj.getGroupId().toUpperCase()); // 39 groupId    
			paramTypes.add(0);                                          
			params.add(receiverDataObj.getUserId()); // 40 ,userId      
			paramTypes.add(0);
			
			params.add(receiverDataObj.getNickName().toUpperCase());// 42  ,nickName		
			paramTypes.add(0);											
			params.add(receiverDataObj.getRoleIdRecv()); // 43  ,roleId		
			paramTypes.add(0);		

			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,receiverDataObj.getGroupId());
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyReceiverAccountDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupId());
				insertResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyReceiverAccountDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupId());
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
	
	public int modifyReceiver(ReceiverDataObj receiverDataObj)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			insQry.append(" UPDATE Receiver SET ");  
			
			if("ALN".equals(receiverDataObj.getGroupId()))
			{
				//insQry.append("     DisplayFirstName = ?		 			");	//AC-1347
				//insQry.append("     ,DisplayMiddleName	= ?		 		");
				//insQry.append("     ,DisplayLastName= ?		 			");
				insQry.append("     bankid= ?		 					");
				insQry.append("    ,bankBranchId= ?		 				");
				
			}else {
				insQry.append("	firstName = ?		");  // 6
				insQry.append("	,middleName = ?		");  // 7
				insQry.append("	,lastName = ?		");  // 8				
			}

			insQry.append("	,gender = ?	 		");  // 9
			insQry.append("	,dob = ?			");  // 10
			insQry.append("	,address1 = ?		");  // 11
			insQry.append("	,countryCode = ?	");  // 12
			insQry.append("	,state = ?			");  // 13
			insQry.append("	,city = ?			");  // 14
			insQry.append("	,pinCode = ?		");  // 15
			insQry.append("	,emailId = ?		");  // 16
			insQry.append("	,resPhone = ?		");  // 17
			insQry.append("	,offPhone = ?		");  // 18
			insQry.append("	,mobile = ? 		");  // 19
			insQry.append("	,fax = ?			");  // 20
			insQry.append("	,receiveModeCode = ? ");  // 21
			insQry.append("	,accHolderName = ?	");  // 22
			insQry.append("	,accNumber = ?		");  // 23
			insQry.append("	,accType = ?		");  // 24
			insQry.append("	,micr = ?			");  // 25
			insQry.append("	,bankName = ?		");  // 26
			insQry.append("	,bankBranch	= ? 	");  // 27
			insQry.append("	,bankCity = ?		");  // 28
			insQry.append("	,bankState	= ? 	");  // 29
			insQry.append("	,isSameBank = ?		");  // 30
			insQry.append("	,nearestLogisticCity = ? 	"); // 31
			insQry.append("	,uniqueIdentifierType = ? 	"); // 32
			insQry.append("	,uniqueIdentifierValue = ? 	"); // 33
			insQry.append("	,relationship = ? 	"); // 34
			insQry.append("	,field1 = ? 		"); // 35
			insQry.append("	,field2 = ? 		"); // 36
			insQry.append("	,receiverType = ? 		"); // 37
			insQry.append("	,purpose = ? 		"); // 38
			insQry.append("	,occupation = ? 	"); // 39
			insQry.append("	,GST		= ? 	"); // 40
			insQry.append("	,COMMENTS	= ? 	"); // 41
			insQry.append("	,address2	= ? 	"); // 42
			insQry.append("	,otpStatus	= ? 	"); // 43
			insQry.append("	,FAVORITEFLAG	= ? 	"); // 44
			insQry.append("	,currencyCode	= ?		"); // 45			
			insQry.append("	,recvCountryCode = ?	"); // 46			
			insQry.append("	,corrBankSwift = ?		"); // 47			
			insQry.append("	,corrBank = ?			"); // 48			
			insQry.append("	,corrBankAddress = ?	"); // 49			
			insQry.append("	,corrBankCountry = ?	"); // 50
			insQry.append("	,corrBankAccount = ?	"); // 51
			insQry.append("	,bankAddress = ?		"); // 52
			insQry.append("	,userRefNo = ?			"); // 53
			
			if("ALN".equals(receiverDataObj.getGroupId())) {
				insQry.append("	,vpaid = ?		"); // 54
				insQry.append("	,DisplayEmailID = ?		"); // 55
				insQry.append("	,VPANAME = ?			"); // 56
				insQry.append("	,panNo = ?				"); // 57
				insQry.append("	,panType = ?			"); // 58
				insQry.append("	,panExpiry = ?			"); // 59
			}
			
			if(null != receiverDataObj.getQryMap() && receiverDataObj.getQryMap().size() > 0)
			{
				if(receiverDataObj.getQryMap().containsKey("Receiver"))
				{
					ArrayList<Object> tbData = receiverDataObj.getQryMap().get("Receiver");
					if(null != tbData && tbData.size() >0)
					{
						ArrayList<String> columns = (ArrayList<String>)tbData.get(0);
						
						for(int i=0; i < columns.size(); i++)
						{
							insQry.append("	,"+columns.get(i)+" = ?		");
						}
					}
				}
			}
			
			
			insQry.append("	WHERE	groupId		= ?		"); // 39
			insQry.append(" AND		userId = ?	"); // 40
			
			//if(!receiverDataObj.getLoginId().equals(""))
				//insQry.append(" AND		loginId = ?	"); // 41
			
			insQry.append(" AND		UPPER(nickName) = ? "); // 42
			insQry.append(" AND		roleId = ?	"); // 43
		
			if("ALN".equals(receiverDataObj.getGroupId()))
			{																		//ArrayList receiverInfo Numbering
				//params.add(encDec.encryptDE(receiverDataObj.getFirstName())); // 6  ,firstName					//5	roleType            
				//paramTypes.add(0);															//6	 firstName                  
				//params.add(encDec.encryptDE(receiverDataObj.getMiddleName() == null ? receiverDataObj.getMiddleName() : receiverDataObj.getMiddleName())); // 7  ,middleName					//7	 middleName                 
				//paramTypes.add(0);															//8	 lastName	                
				//params.add(encDec.encryptDE(receiverDataObj.getLastName())); // 8  ,lastName					//9	 gender	                    
				//paramTypes.add(0);
				params.add(receiverDataObj.getBankId()); //  bankid	            
				paramTypes.add(0);
				params.add(receiverDataObj.getBranchId()); //  branchId	            
				paramTypes.add(0);
			
			}else {
			
			params.add(encDec.encryptDE(receiverDataObj.getFirstName().toUpperCase())); // 6  ,firstName					//5	roleType            
			paramTypes.add(0);															//6	 firstName                  
			params.add(encDec.encryptDE(receiverDataObj.getMiddleName() == null ? receiverDataObj.getMiddleName() : receiverDataObj.getMiddleName().toUpperCase())); // 7  ,middleName					//7	 middleName                 
			paramTypes.add(0);															//8	 lastName	                
			params.add(encDec.encryptDE(receiverDataObj.getLastName().toUpperCase())); // 8  ,lastName					//9	 gender	                    
			paramTypes.add(0);	
			
			}
			params.add(receiverDataObj.getGender()); // 9  ,gender					//11 address1	            
			paramTypes.add(0);															//12 countryCode	        
			params.add(encDec.encryptDE(receiverDataObj.getDob()));	// 10 ,dob	 						//13 state                      
			paramTypes.add(0);															//14  city                      
			params.add(encDec.encryptDE(receiverDataObj.getAddress1()));  // 11 ,address1					//15 pincode	                
			paramTypes.add(0);															//16 emailId	                
			params.add(receiverDataObj.getCountryCode());	// 12 ,countryCode					//17 resPhone	                
			paramTypes.add(0);															//18 offPhone	                
			params.add(receiverDataObj.getState().toUpperCase()); // 13 ,state						//19 mobile		                
			paramTypes.add(0);															//20 fax		                
			params.add(receiverDataObj.getCity().toUpperCase()); // 14 ,city						//21 receiveModeCode            
			paramTypes.add(0);															//22 accHolderName              
			params.add(receiverDataObj.getPincode().toUpperCase()); // 15 ,pinCode					//23 accNumber                  
			paramTypes.add(0);															//24 accType                    
			params.add(encDec.encryptDE(receiverDataObj.getEmailId().toUpperCase())); // 16 ,emailId					//25 micr                       
			paramTypes.add(0);															//26 bankName                   
			params.add(receiverDataObj.getResPhone()); // 17 ,resPhone					//27 bankBranch                 
			paramTypes.add(0);															//28 bankCity                   
			params.add(receiverDataObj.getOffPhone());	// 18 ,offPhone						//29 bankState                  
			paramTypes.add(0);															//30 isSameBank              
			params.add(encDec.encryptDE(receiverDataObj.getMobile()));// 19 ,mobile						//31 nearestLogisticCity        
			paramTypes.add(0);		
			params.add(receiverDataObj.getFax());  // 20 ,fax	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiveModeCode());// 21 ,receiveModeCode
			paramTypes.add(0);
			params.add(encDec.encryptDE(receiverDataObj.getFirstName().toUpperCase()  + " " + receiverDataObj.getLastName().toUpperCase()));// 22 ,accHolderName	
			paramTypes.add(0);
			params.add(receiverDataObj.getAccNumber());	// 23 ,accNumber	
			paramTypes.add(0);		
			params.add(receiverDataObj.getAccType());	// 24 ,accType	
			paramTypes.add(0);
			params.add(receiverDataObj.getMicr());	// 25 ,micr	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankName().toUpperCase()); // 26 ,bankName	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankBranch()); // 27 ,bankBranch	
			paramTypes.add(0);		
			params.add(receiverDataObj.getBankCity());// 28 ,bankCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankState());	// 29 ,bankState	
			paramTypes.add(0);
			params.add(receiverDataObj.getIsPartnerBank());	// 30 ,isSameBank	
			paramTypes.add(0);
			params.add(receiverDataObj.getNearestLogisticCity());	// 31  ,nearestLogisticCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierType());	// 32 ,getUniqueIdentifierType	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierValue());	// 33 ,getUniqueIdentifierValue	
			paramTypes.add(0);
			params.add(receiverDataObj.getRelationshipValue());	// 34 ,relationship	
			paramTypes.add(0);
			params.add(receiverDataObj.getField1Value());	// 35 ,field1	
			paramTypes.add(0);
			params.add(receiverDataObj.getField2Value());	// 36 ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiverType());	// 37 ,receiverType	
			paramTypes.add(0);
			params.add(receiverDataObj.getPurpose());	// 38 ,purpose	
			paramTypes.add(0);
			params.add(receiverDataObj.getOccupation());	// 39 ,occupation	
			paramTypes.add(0);
			params.add(receiverDataObj.getGst());	// 40 ,gst	
			paramTypes.add(0);
			params.add(receiverDataObj.getGst());	// 41 ,remark	
			paramTypes.add(0);
			params.add(encDec.encryptDE(receiverDataObj.getAddress2()));	// 42 ,address2	
			paramTypes.add(0);
			params.add(receiverDataObj.getOtpStatus());	// 41 ,remark	
			paramTypes.add(0);
			params.add(receiverDataObj.getFavouriteFlag());	 	
			paramTypes.add(0);
			params.add(receiverDataObj.getCurrencyCode());	 	
			paramTypes.add(0);
			params.add(receiverDataObj.getRecvCountryCode());	 	
			paramTypes.add(0);			
			params.add(receiverDataObj.getCorrBankSwift() == null ? "" : receiverDataObj.getCorrBankSwift());	 	
			paramTypes.add(0);
			params.add(receiverDataObj.getCorrBank() == null ? "" : receiverDataObj.getCorrBank());	 	
			paramTypes.add(0);
			params.add(receiverDataObj.getCorrBankAddress() == null ? "" : receiverDataObj.getCorrBankAddress());	 	
			paramTypes.add(0);
			params.add(receiverDataObj.getCorrBankCountry() == null ? "" : receiverDataObj.getCorrBankCountry());	 	
			paramTypes.add(0);
			params.add(encDec.encryptDE(receiverDataObj.getCorrBankAccount() == null ? "" : receiverDataObj.getCorrBankAccount()));	 	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankAddress() == null ? "" : receiverDataObj.getBankAddress());//bankAddress
			paramTypes.add(0);
			params.add(receiverDataObj.getUserRefNo() == null ? "" : receiverDataObj.getUserRefNo());//ieCode
			paramTypes.add(0);	
			
			if("ALN".equals(receiverDataObj.getGroupId())) {
				params.add(receiverDataObj.getVpaId() == null ? "" : receiverDataObj.getVpaId());//vpaid
				paramTypes.add(0);	
				params.add(encDec.encryptDE(receiverDataObj.getEmailId())); // 16 ,emailId					                      
				paramTypes.add(0);															//
				params.add(receiverDataObj.getVpaName() == null ? "" : receiverDataObj.getVpaName());//vpaName 55
				paramTypes.add(0);	
				params.add(receiverDataObj.getCardNo() == null ? "" : receiverDataObj.getCardNo()); paramTypes.add(0);			//getCardNo 56 
				params.add(receiverDataObj.getCardType() == null ? "" : receiverDataObj.getCardType()); paramTypes.add(0);		//getCardType 57 
				params.add(receiverDataObj.getCardExpiry() == null ? "" : receiverDataObj.getCardExpiry()); paramTypes.add(0);	//getCardExpiry 58
			}
			
			if(null != receiverDataObj.getQryMap() && receiverDataObj.getQryMap().size() > 0)
			{
				if(receiverDataObj.getQryMap().containsKey("Receiver"))
				{
					ArrayList<Object> tbData = receiverDataObj.getQryMap().get("Receiver");
					if(null != tbData && tbData.size() >0)
					{
						ArrayList<String> dParams = (ArrayList<String>)tbData.get(1);
						ArrayList<Integer> dParamTypes = (ArrayList<Integer>)tbData.get(2);
						
						for(int i=0; i < dParams.size(); i++)
						{
							params.add(dParams.get(i));
							paramTypes.add(dParamTypes.get(i));
						}
					}
				}
			}
			params.add(receiverDataObj.getGroupId().toUpperCase()); // 39 groupId    
			paramTypes.add(0);                                          
			params.add(receiverDataObj.getUserId()); // 40 ,userId      
			paramTypes.add(0);
			
			/*if(!receiverDataObj.getLoginId().equals(""))
			{
				params.add(receiverDataObj.getLoginId().toUpperCase()); // 41  ,loginId		
				paramTypes.add(0);
			}*/
			
			params.add(receiverDataObj.getNickName().toUpperCase());// 42  ,nickName		
			paramTypes.add(0);											
			params.add(receiverDataObj.getRoleIdRecv()); // 43  ,roleId		
			paramTypes.add(0);		

			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,receiverDataObj.getGroupId());
				//insertResult = repository.executeQuery(insQry);
				if(insertResult >= 0)
				{			
					//Send Receiver Modification Mail
					EventHandler eh = new EventHandler();
					eh.setGroupId(receiverDataObj.getGroupId());
					eh.setUserId(receiverDataObj.getUserId());
					eh.setLoginId(receiverDataObj.getLoginId().toUpperCase());
					eh.setRecvNickName(receiverDataObj.getNickName().toUpperCase());
					
					if("RXM".equals(receiverDataObj.getGroupId()))
						eh.setEventName("RECEIVERMODIFY_"+receiverDataObj.getSendCountryCode());
					else
						eh.setEventName(Constants.RECEIVERMODIFY_MAIL);
					
					//eh.setSubject("Receiver Data Updated");
					eh.raiseEvent();
					
					//Send Registration SMS
					
					if("RXM".equals(receiverDataObj.getGroupId()))
						eh.setEventName("RECEIVERMODIFY_"+receiverDataObj.getSendCountryCode());
					else
						eh.setEventName(Constants.RECEIVERMODIFY_SMS);
					
					eh.raiseEvent();
	
				}	
			}
			catch (Throwable t) 
			{
				Logger.log("Error in receiverModifyAction", "Receiver.java", "Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupId());
				insertResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in receiverModifyAction", "Receiver.java", "Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupId());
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
	
	public int modifyReceiverAll(ReceiverDataObj receiverDataObj)
	{     
		ArrayList quries = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList			= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList	= new ArrayList<ArrayList<Integer>>();	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			insQry.append(" UPDATE Receiver SET ");  	
			if("ALN".equals(receiverDataObj.getGroupId()))
			{
				insQry.append(" DisplayFirstName = ?		");  // 6
				insQry.append(" ,DisplayMiddleName = ?		");  // 6
				insQry.append(" ,DisplayLastName = ?,		");  // 6
			}
			insQry.append("	firstName = ?		");  // 6
			insQry.append("	,middleName = ?		");  // 7
			insQry.append("	,lastName = ?		");  // 8
			insQry.append("	,gender = ?	 		");  // 9
			insQry.append("	,dob = ?			");  // 10
			insQry.append("	,address1 = ?		");  // 11
			insQry.append("	,countryCode = ?	");  // 12
			insQry.append("	,state = ?			");  // 13
			insQry.append("	,city = ?			");  // 14
			insQry.append("	,pinCode = ?		");  // 15
			insQry.append("	,emailId = ?		");  // 16
			insQry.append("	,resPhone = ?		");  // 17
			insQry.append("	,offPhone = ?		");  // 18
			insQry.append("	,mobile = ? 		");  // 19
			insQry.append("	,fax = ?			");  // 20
			insQry.append("	,uniqueIdentifierType = ? 	"); // 32
			insQry.append("	,uniqueIdentifierValue = ? 	"); // 33
			insQry.append("	,relationship = ? 	"); // 34
			insQry.append("	,field1 = ? 		"); // 35
			insQry.append("	,field2 = ? 		"); // 36
			insQry.append("	,receiverType = ? 		"); // 37
			insQry.append("	,purpose = ? 		"); // 38
			insQry.append("	,occupation = ? 	"); // 39
			insQry.append("	,GST		= ? 	"); // 40
			insQry.append("	,COMMENTS	= ? 	"); // 41
			insQry.append("	,address2	= ? 	"); // 42
			insQry.append("	,otpStatus	= ? 	"); // 43
			insQry.append("	,FAVORITEFLAG	= ? 	"); // 44
			insQry.append("	,currencyCode	= ?		"); // 45			
			insQry.append("	,recvCountryCode = ?	"); // 46
			
			insQry.append("	WHERE	groupId		= ?		"); // 39
			insQry.append(" AND		userId = ?	"); // 40
			
			insQry.append(" AND		UPPER(receiverType) = ? "); // 41
			insQry.append(" AND		firstName = ?  "); // 42
			insQry.append(" AND		lastName = ?  "); // 43
			insQry.append(" AND		UPPER(relationship) = ? "); // 44
			insQry.append(" AND		UPPER(recvCountryCode) = ? "); // 45
			insQry.append(" AND		roleId = ?	"); // 46
		
			if("ALN".equals(receiverDataObj.getGroupId()))
			{																		//ArrayList receiverInfo Numbering
				params.add(encDec.encryptDE(receiverDataObj.getFirstName())); // 6  ,firstName					//5	roleType            
				paramTypes.add(0);															//6	 firstName                  
				params.add(encDec.encryptDE(receiverDataObj.getMiddleName() == null ? receiverDataObj.getMiddleName() : receiverDataObj.getMiddleName())); // 7  ,middleName					//7	 middleName                 
				paramTypes.add(0);															//8	 lastName	                
				params.add(encDec.encryptDE(receiverDataObj.getLastName())); // 8  ,lastName					//9	 gender	                    
				paramTypes.add(0);															//10 dob
			}
			
			params.add(encDec.encryptDE(receiverDataObj.getFirstName().toUpperCase())); // 6  ,firstName					//5	roleType            
			paramTypes.add(0);															//6	 firstName                  
			params.add(encDec.encryptDE(receiverDataObj.getMiddleName() == null ? receiverDataObj.getMiddleName() : receiverDataObj.getMiddleName().toUpperCase())); // 7  ,middleName					//7	 middleName                 
			paramTypes.add(0);															//8	 lastName	                
			params.add(encDec.encryptDE(receiverDataObj.getLastName().toUpperCase())); // 8  ,lastName					//9	 gender	                    
			paramTypes.add(0);															//10 dob	                
			params.add(receiverDataObj.getGender()); // 9  ,gender					//11 address1	            
			paramTypes.add(0);															//12 countryCode	        
			params.add(encDec.encryptDE(receiverDataObj.getDob()));	// 10 ,dob	 						//13 state                      
			paramTypes.add(0);															//14  city                      
			params.add(encDec.encryptDE(receiverDataObj.getAddress1()));  // 11 ,address1					//15 pincode	                
			paramTypes.add(0);															//16 emailId	                
			params.add(receiverDataObj.getCountryCode());	// 12 ,countryCode					//17 resPhone	                
			paramTypes.add(0);															//18 offPhone	                
			params.add(receiverDataObj.getState().toUpperCase()); // 13 ,state						//19 mobile		                
			paramTypes.add(0);															//20 fax		                
			params.add(receiverDataObj.getCity().toUpperCase()); // 14 ,city						//21 receiveModeCode            
			paramTypes.add(0);															//22 accHolderName              
			params.add(receiverDataObj.getPincode().toUpperCase()); // 15 ,pinCode					//23 accNumber                  
			paramTypes.add(0);															//24 accType                    
			params.add(encDec.encryptDE(receiverDataObj.getEmailId().toUpperCase())); // 16 ,emailId					//25 micr                       
			paramTypes.add(0);															//26 bankName                   
			params.add(receiverDataObj.getResPhone()); // 17 ,resPhone					//27 bankBranch                 
			paramTypes.add(0);															//28 bankCity                   
			params.add(receiverDataObj.getOffPhone());	// 18 ,offPhone						//29 bankState                  
			paramTypes.add(0);															//30 isSameBank              
			params.add(encDec.encryptDE(receiverDataObj.getMobile()));// 19 ,mobile						//31 nearestLogisticCity        
			paramTypes.add(0);		
			params.add(receiverDataObj.getFax());  // 20 ,fax	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierType());	// 32 ,getUniqueIdentifierType	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierValue());	// 33 ,getUniqueIdentifierValue	
			paramTypes.add(0);
			params.add(receiverDataObj.getRelationshipValue());	// 34 ,relationship	
			paramTypes.add(0);
			params.add(receiverDataObj.getField1Value());	// 35 ,field1	
			paramTypes.add(0);
			params.add(receiverDataObj.getField2Value());	// 36 ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiverType());	// 37 ,receiverType	
			paramTypes.add(0);
			params.add(receiverDataObj.getPurpose());	// 38 ,purpose	
			paramTypes.add(0);
			params.add(receiverDataObj.getOccupation());	// 39 ,occupation	
			paramTypes.add(0);
			params.add(receiverDataObj.getGst());	// 40 ,gst	
			paramTypes.add(0);
			params.add(receiverDataObj.getGst());	// 41 ,remark	
			paramTypes.add(0);
			params.add(encDec.encryptDE(receiverDataObj.getAddress2()));	// 42 ,address2	
			paramTypes.add(0);
			params.add(receiverDataObj.getOtpStatus());	// 41 ,remark	
			paramTypes.add(0);
			params.add(receiverDataObj.getFavouriteFlag());	 	
			paramTypes.add(0);
			params.add(receiverDataObj.getCurrencyCode());	 	
			paramTypes.add(0);
			params.add(receiverDataObj.getRecvCountryCode());	 	
			paramTypes.add(0);
			
			params.add(receiverDataObj.getGroupId().toUpperCase()); // 39 groupId    
			paramTypes.add(0);                                          
			params.add(receiverDataObj.getUserId()); // 40 ,userId      
			paramTypes.add(0);
			
			params.add(receiverDataObj.getOldReceiverType().toUpperCase());// 41  ,ReceiverType		
			paramTypes.add(0);	
			params.add(encDec.encryptDE(receiverDataObj.getOldFirstName().toUpperCase()));// 42  ,getOldFirstName		
			paramTypes.add(0);		
			params.add(encDec.encryptDE(receiverDataObj.getOldLastName().toUpperCase()));// 43  ,getOldLastName		
			paramTypes.add(0);		
			params.add(receiverDataObj.getOldRelationship().toUpperCase());// 44  ,getOldRelationship		
			paramTypes.add(0);		
			params.add(receiverDataObj.getOldRecvCountry().toUpperCase());// 45  ,getOldRecvCountry		
			paramTypes.add(0);		
			params.add(receiverDataObj.getRoleIdRecv()); // 46  ,roleId		
			paramTypes.add(0);	
			
			quries.add(insQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			insQry		        = new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			insQry.append(" UPDATE Receiver SET ");  
			
			if("ALN".equals(receiverDataObj.getGroupId()))
			{
				insQry.append(" DisplayFirstName = ?		");  // 6
				insQry.append(" ,DisplayMiddleName = ?		");  // 6
				insQry.append(" ,DisplayLastName = ?,		");  // 6
			}
			insQry.append("	firstName = ?		");  // 6
			insQry.append("	,middleName = ?		");  // 7
			insQry.append("	,lastName = ?		");  // 8
			insQry.append("	,gender = ?	 		");  // 9
			insQry.append("	,dob = ?			");  // 10
			insQry.append("	,address1 = ?		");  // 11
			insQry.append("	,countryCode = ?	");  // 12
			insQry.append("	,state = ?			");  // 13
			insQry.append("	,city = ?			");  // 14
			insQry.append("	,pinCode = ?		");  // 15
			insQry.append("	,emailId = ?		");  // 16
			insQry.append("	,resPhone = ?		");  // 17
			insQry.append("	,offPhone = ?		");  // 18
			insQry.append("	,mobile = ? 		");  // 19
			insQry.append("	,fax = ?			");  // 20
			insQry.append("	,receiveModeCode = ? ");  // 21
			insQry.append("	,accHolderName = ?	");  // 22
			insQry.append("	,accNumber = ?		");  // 23
			insQry.append("	,accType = ?		");  // 24
			insQry.append("	,micr = ?			");  // 25
			insQry.append("	,bankName = ?		");  // 26
			insQry.append("	,bankBranch	= ? 	");  // 27
			insQry.append("	,bankCity = ?		");  // 28
			insQry.append("	,bankState	= ? 	");  // 29
			insQry.append("	,isSameBank = ?		");  // 30
			insQry.append("	,nearestLogisticCity = ? 	"); // 31
			insQry.append("	,uniqueIdentifierType = ? 	"); // 32
			insQry.append("	,uniqueIdentifierValue = ? 	"); // 33
			insQry.append("	,relationship = ? 	"); // 34
			insQry.append("	,field1 = ? 		"); // 35
			insQry.append("	,field2 = ? 		"); // 36
			insQry.append("	,receiverType = ? 		"); // 37
			insQry.append("	,purpose = ? 		"); // 38
			insQry.append("	,occupation = ? 	"); // 39
			insQry.append("	,GST		= ? 	"); // 40
			insQry.append("	,COMMENTS	= ? 	"); // 41
			insQry.append("	,address2	= ? 	"); // 42
			insQry.append("	,otpStatus	= ? 	"); // 43
			insQry.append("	,FAVORITEFLAG	= ? 	"); // 44
			insQry.append("	,currencyCode	= ?		"); // 45			
			insQry.append("	,recvCountryCode = ?	"); // 46
			
			if(null != receiverDataObj.getQryMap() && receiverDataObj.getQryMap().size() > 0)
			{
				if(receiverDataObj.getQryMap().containsKey("Receiver"))
				{
					ArrayList<Object> tbData = receiverDataObj.getQryMap().get("Receiver");
					if(null != tbData && tbData.size() >0)
					{
						ArrayList<String> columns = (ArrayList<String>)tbData.get(0);
						
						for(int i=0; i < columns.size(); i++)
						{
							insQry.append("	,"+columns.get(i)+" = ?		");
						}
					}
				}
			}
			
			
			insQry.append("	WHERE	groupId		= ?		"); // 39
			insQry.append(" AND		userId = ?	"); // 40
			
			//if(!receiverDataObj.getLoginId().equals(""))
				//insQry.append(" AND		loginId = ?	"); // 41
			
			insQry.append(" AND		UPPER(nickName) = ? "); // 42
			insQry.append(" AND		roleId = ?	"); // 43
		
			if("ALN".equals(receiverDataObj.getGroupId()))
			{															//ArrayList receiverInfo Numbering
				params.add(encDec.encryptDE(receiverDataObj.getFirstName())); // 6  ,firstName					//5	roleType            
				paramTypes.add(0);															//6	 firstName                  
				params.add(encDec.encryptDE(receiverDataObj.getMiddleName() == null ? receiverDataObj.getMiddleName() : receiverDataObj.getMiddleName())); // 7  ,middleName					//7	 middleName                 
				paramTypes.add(0);															//8	 lastName	                
				params.add(encDec.encryptDE(receiverDataObj.getLastName())); // 8  ,lastName					//9	 gender	                    
				paramTypes.add(0);
			}//10 dob
			
			params.add(encDec.encryptDE(receiverDataObj.getFirstName().toUpperCase())); // 6  ,firstName					//5	roleType            
			paramTypes.add(0);															//6	 firstName                  
			params.add(encDec.encryptDE(receiverDataObj.getMiddleName() == null ? receiverDataObj.getMiddleName() : receiverDataObj.getMiddleName().toUpperCase())); // 7  ,middleName					//7	 middleName                 
			paramTypes.add(0);															//8	 lastName	                
			params.add(encDec.encryptDE(receiverDataObj.getLastName().toUpperCase())); // 8  ,lastName					//9	 gender	                    
			paramTypes.add(0);
			
			params.add(receiverDataObj.getGender()); // 9  ,gender					//11 address1	            
			paramTypes.add(0);															//12 countryCode	        
			params.add(encDec.encryptDE(receiverDataObj.getDob()));	// 10 ,dob	 						//13 state                      
			paramTypes.add(0);															//14  city                      
			params.add(encDec.encryptDE(receiverDataObj.getAddress1()));  // 11 ,address1					//15 pincode	                
			paramTypes.add(0);															//16 emailId	                
			params.add(receiverDataObj.getCountryCode());	// 12 ,countryCode					//17 resPhone	                
			paramTypes.add(0);															//18 offPhone	                
			params.add(receiverDataObj.getState().toUpperCase()); // 13 ,state						//19 mobile		                
			paramTypes.add(0);															//20 fax		                
			params.add(receiverDataObj.getCity().toUpperCase()); // 14 ,city						//21 receiveModeCode            
			paramTypes.add(0);															//22 accHolderName              
			params.add(receiverDataObj.getPincode().toUpperCase()); // 15 ,pinCode					//23 accNumber                  
			paramTypes.add(0);															//24 accType                    
			params.add(encDec.encryptDE(receiverDataObj.getEmailId().toUpperCase())); // 16 ,emailId					//25 micr                       
			paramTypes.add(0);															//26 bankName                   
			params.add(receiverDataObj.getResPhone()); // 17 ,resPhone					//27 bankBranch                 
			paramTypes.add(0);															//28 bankCity                   
			params.add(receiverDataObj.getOffPhone());	// 18 ,offPhone						//29 bankState                  
			paramTypes.add(0);															//30 isSameBank              
			params.add(encDec.encryptDE(receiverDataObj.getMobile()));// 19 ,mobile						//31 nearestLogisticCity        
			paramTypes.add(0);		
			params.add(receiverDataObj.getFax());  // 20 ,fax	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiveModeCode());// 21 ,receiveModeCode
			paramTypes.add(0);
			params.add(encDec.encryptDE(receiverDataObj.getFirstName().toUpperCase()  + " " + receiverDataObj.getLastName().toUpperCase()));// 22 ,accHolderName	
			paramTypes.add(0);
			params.add(receiverDataObj.getAccNumber());	// 23 ,accNumber	
			paramTypes.add(0);		
			params.add(receiverDataObj.getAccType());	// 24 ,accType	
			paramTypes.add(0);
			params.add(receiverDataObj.getMicr());	// 25 ,micr	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankName().toUpperCase()); // 26 ,bankName	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankBranch()); // 27 ,bankBranch	
			paramTypes.add(0);		
			params.add(receiverDataObj.getBankCity());// 28 ,bankCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankState());	// 29 ,bankState	
			paramTypes.add(0);
			params.add(receiverDataObj.getIsPartnerBank());	// 30 ,isSameBank	
			paramTypes.add(0);
			params.add(receiverDataObj.getNearestLogisticCity());	// 31  ,nearestLogisticCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierType());	// 32 ,getUniqueIdentifierType	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierValue());	// 33 ,getUniqueIdentifierValue	
			paramTypes.add(0);
			params.add(receiverDataObj.getRelationshipValue());	// 34 ,relationship	
			paramTypes.add(0);
			params.add(receiverDataObj.getField1Value());	// 35 ,field1	
			paramTypes.add(0);
			params.add(receiverDataObj.getField2Value());	// 36 ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiverType());	// 37 ,receiverType	
			paramTypes.add(0);
			params.add(receiverDataObj.getPurpose());	// 38 ,purpose	
			paramTypes.add(0);
			params.add(receiverDataObj.getOccupation());	// 39 ,occupation	
			paramTypes.add(0);
			params.add(receiverDataObj.getGst());	// 40 ,gst	
			paramTypes.add(0);
			params.add(receiverDataObj.getGst());	// 41 ,remark	
			paramTypes.add(0);
			params.add(encDec.encryptDE(receiverDataObj.getAddress2()));	// 42 ,address2	
			paramTypes.add(0);
			params.add(receiverDataObj.getOtpStatus());	// 41 ,remark	
			paramTypes.add(0);
			params.add(receiverDataObj.getFavouriteFlag());	 	
			paramTypes.add(0);
			params.add(receiverDataObj.getCurrencyCode());	 	
			paramTypes.add(0);
			params.add(receiverDataObj.getRecvCountryCode());	 	
			paramTypes.add(0);
			
			if(null != receiverDataObj.getQryMap() && receiverDataObj.getQryMap().size() > 0)
			{
				if(receiverDataObj.getQryMap().containsKey("Receiver"))
				{
					ArrayList<Object> tbData = receiverDataObj.getQryMap().get("Receiver");
					if(null != tbData && tbData.size() >0)
					{
						ArrayList<String> dParams = (ArrayList<String>)tbData.get(1);
						ArrayList<Integer> dParamTypes = (ArrayList<Integer>)tbData.get(2);
						
						for(int i=0; i < dParams.size(); i++)
						{
							params.add(dParams.get(i));
							paramTypes.add(dParamTypes.get(i));
						}
					}
				}
			}
			params.add(receiverDataObj.getGroupId().toUpperCase()); // 39 groupId    
			paramTypes.add(0);                                          
			params.add(receiverDataObj.getUserId()); // 40 ,userId      
			paramTypes.add(0);
			
			/*if(!receiverDataObj.getLoginId().equals(""))
			{
				params.add(receiverDataObj.getLoginId().toUpperCase()); // 41  ,loginId		
				paramTypes.add(0);
			}*/
			
			params.add(receiverDataObj.getNickName().toUpperCase());// 42  ,nickName		
			paramTypes.add(0);											
			params.add(receiverDataObj.getRoleIdRecv()); // 43  ,roleId		
			paramTypes.add(0);	
			
			quries.add(insQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,receiverDataObj.getGroupId());
				//insertResult = repository.executeQuery(insQry);
				if(insertResult >= 0)
				{			
					//Send Receiver Modification Mail
					EventHandler eh = new EventHandler();
					eh.setGroupId(receiverDataObj.getGroupId());
					eh.setUserId(receiverDataObj.getUserId());
					eh.setLoginId(receiverDataObj.getLoginId().toUpperCase());
					eh.setRecvNickName(receiverDataObj.getNickName().toUpperCase());
					eh.setEventName(Constants.RECEIVERMODIFY_MAIL);
					//eh.setSubject("Receiver Data Updated");
					eh.raiseEvent();
					
					//Send Registration SMS
					eh.setEventName(Constants.RECEIVERMODIFY_SMS);
					eh.raiseEvent();
	
				}	
			}
			catch (Throwable t) 
			{
				Logger.log("Error in receiverModifyAction", "Receiver.java", "Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupId());
				insertResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in receiverModifyAction", "Receiver.java", "Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupId());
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
	
	/**
	 * This method provides functionality to get bankName city from bank branch table
	 * 
	 */
	public int deleteReceiverData(String groupId, String userId, String loginId, String nickName)
	{    
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList			= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList	= new ArrayList<ArrayList<Integer>>();	
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer selectQry							= new StringBuffer();
		int deleteResult 								= -1;	

		try
		{
			selectQry.append(" DELETE					"); 
			selectQry.append(" FROM						");
			selectQry.append("  	SenderReceiver	    ");
			selectQry.append(" WHERE					");
			selectQry.append("  	sendGroupId 	= ? ");
			selectQry.append(" AND 	sendUserId 		= ? ");
			
			if(!loginId.equals(""))
				selectQry.append(" AND 	sendLoginId 	= ? ");
			
			selectQry.append(" AND 	UPPER(recvNickName) 	= ? ");

			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			
			if(!loginId.equals(""))
			{
				params.add(loginId.toUpperCase()); 
				paramTypes.add(0);
			}
			
			params.add(nickName.toUpperCase()); 
			paramTypes.add(0);

			quries.add(selectQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			//---------------------
			selectQry   = new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			selectQry.append(" DELETE				"); 
			selectQry.append(" FROM					");
			selectQry.append("  	VerifiedSenderReceiver	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId 	= ? ");
			selectQry.append(" AND 	userId 		= ? ");
			
			//if(!loginId.equals(""))
				//selectQry.append(" AND 	loginId 	= ? ");
			
			selectQry.append(" AND 	UPPER(recvNickName) 	= ? ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			
			/*if(!loginId.equals(""))
			{
				params.add(loginId.toUpperCase()); 
				paramTypes.add(0);
			}*/
			
			params.add(nickName.toUpperCase()); 
			paramTypes.add(0);

			quries.add(selectQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			selectQry   = new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			selectQry.append(" DELETE				"); 
			selectQry.append(" FROM					");
			selectQry.append("  	ReceiverKYCDetails	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId 	= ? ");
			selectQry.append(" AND 	userId 		= ? ");
			
			//if(!loginId.equals(""))
				//selectQry.append(" AND 	loginId 	= ? ");
			
			selectQry.append(" AND 	UPPER(nickName) 	= ? ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			
			/*if(!loginId.equals(""))
			{
				params.add(loginId.toUpperCase()); 
				paramTypes.add(0);
			}*/
			
			params.add(nickName.toUpperCase()); 
			paramTypes.add(0);

			quries.add(selectQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			//---------------------

			selectQry   = new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			selectQry.append(" DELETE				"); 
			selectQry.append(" FROM					");
			selectQry.append("  	Receiver	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId 	= ? ");
			selectQry.append(" AND 	userId 		= ? ");
			
			//if(!loginId.equals(""))
				//selectQry.append(" AND 	loginId 	= ? ");
			
			selectQry.append(" AND 	UPPER(nickName) 	= ? ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			
			/*if(!loginId.equals(""))
			{
				params.add(loginId.toUpperCase()); 
				paramTypes.add(0);
			}*/
			
			params.add(nickName.toUpperCase()); 
			paramTypes.add(0);

			quries.add(selectQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
						
			try 
			{
				EventHandler eh = new EventHandler();
				eh.setGroupId(groupId);				
				eh.setUserId(userId);
				eh.setLoginId(loginId.toUpperCase());
				eh.setRecvNickName(nickName.toUpperCase());
				//Send Deletion Mail
				eh.setEventName(Constants.RECEIVERDELETE_MAIL);					
				eh.raiseEvent();		

				//Send Deletion SMS
				eh.setEventName(Constants.RECEIVERDELETE_SMS);
				eh.raiseEvent();
				
				deleteResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);
				//deleteResult = repository.executeQuery(selectQry, params, paramTypes);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in receiverDelete", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
				deleteResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in receiverDelete", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
			deleteResult = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
			selectQry      = null;
		}
		
		return deleteResult;
	}
	
	/**
	 * This method provides functionality to get bankName city from bank branch table
	 * 
	 */
	public int deleteReceiverData(String groupId, String userId, String nickName)
	{    
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList			= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList	= new ArrayList<ArrayList<Integer>>();	
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer selectQry							= new StringBuffer();
		int deleteResult 								= -1;	

		try
		{
			selectQry.append(" DELETE					"); 
			selectQry.append(" FROM						");
			selectQry.append("  	SenderReceiver	    ");
			selectQry.append(" WHERE					");
			selectQry.append("  	sendGroupId 	= ? ");
			selectQry.append(" AND 	sendUserId 		= ? ");
			//selectQry.append(" AND 	sendLoginId 	= ? ");
			selectQry.append(" AND 	UPPER(recvNickName) 	= ? ");

			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			//params.add(loginId); 
			//paramTypes.add(0);
			params.add(nickName.toUpperCase()); 
			paramTypes.add(0);

			quries.add(selectQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			//---------------------
			selectQry   = new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			selectQry.append(" DELETE				"); 
			selectQry.append(" FROM					");
			selectQry.append("  	VerifiedSenderReceiver	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId 	= ? ");
			selectQry.append(" AND 	userId 		= ? ");
			
			//if(!loginId.equals(""))
				//selectQry.append(" AND 	loginId 	= ? ");
			
			selectQry.append(" AND 	UPPER(recvNickName) 	= ? ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			
			/*if(!loginId.equals(""))
			{
				params.add(loginId.toUpperCase()); 
				paramTypes.add(0);
			}*/
			
			params.add(nickName.toUpperCase()); 
			paramTypes.add(0);

			quries.add(selectQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			selectQry   = new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			selectQry.append(" DELETE				"); 
			selectQry.append(" FROM					");
			selectQry.append("  	ReceiverKYCDetails	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId 	= ? ");
			selectQry.append(" AND 	userId 		= ? ");
			
			//if(!loginId.equals(""))
				//selectQry.append(" AND 	loginId 	= ? ");
			
			selectQry.append(" AND 	UPPER(nickName) 	= ? ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			
			/*if(!loginId.equals(""))
			{
				params.add(loginId.toUpperCase()); 
				paramTypes.add(0);
			}*/
			
			params.add(nickName.toUpperCase()); 
			paramTypes.add(0);

			quries.add(selectQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			//---------------------

			selectQry   = new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			selectQry.append(" DELETE				"); 
			selectQry.append(" FROM					");
			selectQry.append("  	Receiver	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId 	= ? ");
			selectQry.append(" AND 	userId 		= ? ");
			//selectQry.append(" AND 	loginId 	= ? ");
			selectQry.append(" AND 	UPPER(nickName) 	= ? ");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			//params.add(loginId); 
			//paramTypes.add(0);
			params.add(nickName.toUpperCase()); 
			paramTypes.add(0);

			quries.add(selectQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			selectQry   = new StringBuffer();
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			selectQry.append(" UPDATE RecurringPaymentsDetail	");
			selectQry.append("		SET  status			= ?		");
			selectQry.append(" WHERE sendGroupId		= ?		");
			selectQry.append("		AND  sendUserId		= ?		");
			selectQry.append("		AND  recvNickName	= ?		");
			
			params.add("I");
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);
			params.add(nickName.toUpperCase()); 
			paramTypes.add(0);

			quries.add(selectQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);
						
			try 
			{
				if((null == ACTIVE_VIAMERICAS || "".equals(ACTIVE_VIAMERICAS)) || !(ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+groupId.toUpperCase()+",") > -1))
				{				
					EventHandler eh = new EventHandler();
					eh.setGroupId(groupId);
					//eh.setLoginId(loginId);
					eh.setUserId(userId);
					eh.setRecvNickName(nickName.toUpperCase());
					//Send Deletion Mail
					eh.setEventName(Constants.RECEIVERDELETE_MAIL);					
					eh.raiseEvent();		
	
					//Send Deletion SMS
					eh.setEventName(Constants.RECEIVERDELETE_SMS);
					eh.raiseEvent();
				}
				
				deleteResult = repository.executeBatch(quries, paramsList, paramTypesList,groupId);
				//deleteResult = repository.executeQuery(selectQry, params, paramTypes);
				
				/*if(deleteResult >= 0)
				{
					EventHandler eh = new EventHandler();
					eh.setGroupId(groupId);
					//eh.setLoginId(loginId);
					eh.setUserId(userId);
					eh.setRecvNickName(nickName.toUpperCase());
					//Send Deletion Mail
					eh.setEventName(Constants.RECEIVERDELETE_MAIL);					
					eh.raiseEvent();		
	
					//Send Deletion SMS
					eh.setEventName(Constants.RECEIVERDELETE_SMS);
					eh.raiseEvent();
				}*/
			}
			catch (Throwable t) 
			{
				Logger.log("Error in receiverDelete", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
				deleteResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in receiverDelete", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
			deleteResult = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
			selectQry      = null;
		}
		
		return deleteResult;
	}
	
	public ArrayList getMerchantReceiverDetails(ArrayList merchInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		//userID and nickname cannot be blank.atleast one field required
		if(((String)merchInfo.get(1) == null || ((String)merchInfo.get(1)).equals(""))	&&	((String)merchInfo.get(3) == null || ((String)merchInfo.get(3)).equals(""))	)
		{
			return result;
		}

		try
		{	
			selectQry.append(" SELECT											"); 
			selectQry.append("		a.groupId,									"); //0  
			selectQry.append("		a.userId,									"); //1  
			selectQry.append("		a.loginId,									"); //2  
			selectQry.append("		a.nickName,									"); //3  
			selectQry.append("		a.accHolderName,							"); //4  
			selectQry.append("		a.firstName,								"); //5  
			selectQry.append("		a.lastName,									");  //6 
			selectQry.append("		a.receiveModeCode,							");//7  
			selectQry.append("		a.state,									"); //8  
			selectQry.append("		a.city,										"); //9  
			selectQry.append("		a.countryCode,								"); //10  
			selectQry.append("		a.emailId,									"); //11
			selectQry.append("		a.nearestLogisticCity,						");//12  
			selectQry.append("		b.receiveModeDesc,							");//13  
			selectQry.append("		a.bankName,									");//14  
			selectQry.append("		a.bankBranch,								");//15 
			selectQry.append("		a.roleId,									");//16  
			selectQry.append("		c.roleType									");//17  
			selectQry.append("	FROM	Receiver a,								");  
			selectQry.append("			ReceiveMode b,							");  
			selectQry.append("			role_mst c								");
			selectQry.append("	WHERE											");  
			selectQry.append("			a.receiveModeCode = b.receivemodeCode	");  
			selectQry.append("	AND		a.roleId = c.roleId						");
			selectQry.append("  AND		a.groupId = ?							");
			selectQry.append("  AND		a.roleId in 							");
			selectQry.append("			(SELECT roleId 							");
			selectQry.append("			FROM role_mst 							");
			selectQry.append("			WHERE roleType = 'MERCH'				");
			selectQry.append("			AND isActive ='Y')						");

			params.add(((String)merchInfo.get(0)).toUpperCase()); // 0  groupId
			paramTypes.add(0);

			if((String)merchInfo.get(1) != null && !((String)merchInfo.get(1)).equals(""))
			{
				selectQry.append("  AND	a.userId = ?			");
				params.add((String)merchInfo.get(1)); // 1  ,userId					
				paramTypes.add(0);	
			}
			
			if((String)merchInfo.get(2) != null && !((String)merchInfo.get(2)).equals(""))
			{
				selectQry.append("  AND	a.loginId = ?			");
				params.add(((String)merchInfo.get(2)).toUpperCase()); // 2  ,loginId					
				paramTypes.add(0);	
			}
			
			if((String)merchInfo.get(3) != null &&  !((String)merchInfo.get(3)).equals(""))
			{
				selectQry.append("  AND	UPPER(a.nickName) = ?			");	
				params.add(((String)merchInfo.get(3)).toUpperCase());// 3  ,nickName		
				paramTypes.add(0);
			}
			
			try 
			{
				//Logger.log("in getMerchantReceiverDetails  selectQry : " + selectQry + " params : " + params + " paramTypes : " + paramTypes, "Receiver.java", "Receiver", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)merchInfo.get(0));
				RGUtil.decryptRowData(result, 5, 6);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getMerchantReceiverDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)merchInfo.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMerchantReceiverDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)merchInfo.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}
		
		return result;
	}


	public boolean checkSenderReceiverMapping(ArrayList recvInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	
		boolean  mapped					= false;

		try
		{			
			selectQry.append(" SELECT						"); 
			selectQry.append("		sendRecvMap				"); //0  
			selectQry.append(" FROM							");  
			selectQry.append("		SenderReceiver			");  
			selectQry.append(" WHERE						");  
			selectQry.append("  	sendGroupId		= ?		");
			selectQry.append(" AND	sendUserId		= ?		");
			selectQry.append(" AND	sendLoginId		= ?		");
			selectQry.append(" AND	sendRoleId		= ?		");
			selectQry.append(" AND	recvUserId		= ?		");
			selectQry.append(" AND	recvLoginId		= ?		");
			selectQry.append(" AND	recvRoleId		= ?		");
			selectQry.append(" AND	recvNickName	= ? 	");

			params.add((String)recvInfo.get(0)); 
			paramTypes.add(0);
			params.add((String)recvInfo.get(1)); 
			paramTypes.add(0);	
			params.add((String)recvInfo.get(2)); 
			paramTypes.add(0);	
			params.add((String)recvInfo.get(3)); 
			paramTypes.add(0);	
			params.add((String)recvInfo.get(4)); 
			paramTypes.add(0);	
			params.add((String)recvInfo.get(5)); 
			paramTypes.add(0);	
			params.add((String)recvInfo.get(6)); 
			paramTypes.add(0);	
			params.add(((String)recvInfo.get(7)).toUpperCase()); 
			paramTypes.add(0);	
			
			try 
			{
				//Logger.log("in checkSenderReceiverMapping  selectQry : " + selectQry + " params : " + params + " paramTypes : " + paramTypes, "Receiver.java", "Receiver", null, Logger.INFO);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)recvInfo.get(0));

				if(result != null && result.size() > 0)
				{
					mapped = true;
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkSenderReceiverMapping", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvInfo.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkSenderReceiverMapping", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvInfo.get(0));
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
	
	public int mapSenderReceiver(ArrayList recvInfo)
	{     
		StringBuffer insQry		        = new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int insertResult				= -1;

		insQry.append(" INSERT INTO SenderReceiver ( ");
		insQry.append("  	sendGroupId,			 ");
		insQry.append("  	sendUserId,				 ");
		insQry.append("  	sendLoginId,			 ");
		insQry.append("  	sendRoleId,				 ");
		insQry.append("  	recvUserId,				 ");
		insQry.append("  	recvLoginId,			 ");
		insQry.append("  	recvRoleId,				 ");
		insQry.append("  	recvNickName) VALUES (	");
		insQry.append("		? , ? , ? , ? , ? , ? ,	");
		insQry.append("		? , ? )					");

		params.add((String)recvInfo.get(0)); 
		paramTypes.add(0);
		params.add((String)recvInfo.get(1)); 
		paramTypes.add(0);	
		params.add((String)recvInfo.get(2)); 
		paramTypes.add(0);	
		params.add((String)recvInfo.get(3)); 
		paramTypes.add(0);	
		params.add((String)recvInfo.get(4)); 
		paramTypes.add(0);	
		params.add((String)recvInfo.get(5)); 
		paramTypes.add(0);	
		params.add((String)recvInfo.get(6)); 
		paramTypes.add(0);	
		params.add((String)recvInfo.get(7)); 
		paramTypes.add(0);	

		try 
		{
			//Logger.log("mapSenderReceiver : "+insQry.toString(), "Receiver.java", "Receiver", null, Logger.INFO);
			insertResult = repository.executeQuery(insQry, params, paramTypes,(String)recvInfo.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in mapSenderReceiver", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			insQry 		= null;
			params 		= null;
			paramTypes 	= null;					
		}

		return insertResult;
	}
	
	public ArrayList getReceiverDetailsList(ArrayList receiverInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{			
			selectQry.append(" SELECT							"); 
			selectQry.append("  	a.groupId,	   			 	"); // 0 
			selectQry.append("  	a.userId,		    		");	// 1 
			selectQry.append("  	a.loginId,	    			");	// 2 
			selectQry.append("  	a.nickName,	    			");	// 3 
			selectQry.append("  	a.roleId,		   			");	// 4 
			selectQry.append("  	a.registrationDate, 		");// 5 
			selectQry.append("  	a.firstName,	    		");	// 6 
			selectQry.append("  	a.middleName,	    		");	// 7 
			selectQry.append("  	a.lastName,	    			");	// 8 
			selectQry.append("  	a.gender,		    		");	// 9 
			selectQry.append("  	a.dob,						");	// 10
			selectQry.append("  	a.address1,	    			");	// 11
			selectQry.append("  	a.countryCode,				");	// 12
			selectQry.append("  	a.state,		    		");	// 13
			selectQry.append("  	a.city,		    			");	// 14
			selectQry.append("  	a.pinCode,	    			");	// 15
			selectQry.append("  	a.emailId,	    			");	// 16
			selectQry.append("  	a.resPhone,	    			");	// 17
			selectQry.append("  	a.offPhone,	    			");	// 18
			selectQry.append("  	a.mobile,		    		");	// 19
			selectQry.append("  	a.fax,		    			");	// 20
			selectQry.append("  	a.receiveModeCode,			");	// 21
			selectQry.append("  	a.accHolderName,			");	// 22
			selectQry.append("  	a.accNumber,	    		");	// 23
			selectQry.append("  	a.accType,	    			");	// 24
			selectQry.append("  	a.micr,		    			");	// 25
			selectQry.append("  	a.bankName,	    			");	// 26
			selectQry.append("  	a.bankBranch,	    		");	// 27
			selectQry.append("  	a.bankCity,	    			");	// 28
			selectQry.append("  	a.bankState,	    		");	// 29
			selectQry.append("  	a.isSameBank,				");	// 30
			selectQry.append("  	a.nearestLogisticCity,	 	");	// 31
			selectQry.append("  	b.isActive, 				");	// 32
			selectQry.append("  	b.alternateEmailId,			");	// 33
			selectQry.append("  	a.uniqueIdentifierType,		");	// 34
			selectQry.append("  	a.uniqueIdentifierValue, 	");	// 35
			selectQry.append("  	a.relationship,			 	");	// 36
			selectQry.append("  	a.field1, 					");	// 37
			selectQry.append("  	a.field2,				 	");	// 38
			selectQry.append("  	a.purpose,				 	");	// 39
			selectQry.append("  	a.FAVORITEFLAG				");	// 40
			selectQry.append(" FROM								");
			selectQry.append("  	 Receiver a,	    		");
			selectQry.append("  	 UserMaster b	    		");
			selectQry.append(" WHERE							");
			selectQry.append("  	a.groupId = ?	    		");
			selectQry.append("  AND	a.roleId = ?	    		");

			selectQry.append("  AND	a.groupId = b.groupId	    ");
			selectQry.append("  AND	a.userId = b.userId	    	");
			selectQry.append("  AND	a.roleId = b.roleId	    	");


			params.add((String)receiverInfo.get(0)); // 0  groupId
			paramTypes.add(0);
			params.add((String)receiverInfo.get(1)); // 2  ,roleId
			paramTypes.add(0);

			if (!((String)receiverInfo.get(2)).equals(""))
			{
				selectQry.append("  AND	a.userId = ?	    		");
				params.add((String)receiverInfo.get(2)); // 1  ,userId
				paramTypes.add(0);

			}
			
			if (! ((String)receiverInfo.get(3)).equals(""))
			{
				selectQry.append("  AND	a.loginId = ?	    ");
				
				params.add((String)receiverInfo.get(3)); // 3  ,loginId					
				paramTypes.add(0);

			}

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)receiverInfo.get(0));
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in receiverAddAction", "receiverAddAction.java", "receiverAddAction", t, Logger.CRITICAL, (String)receiverInfo.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in receiverAddAction", "receiverAddAction.java", "receiverAddAction", t, Logger.CRITICAL, (String)receiverInfo.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	public int modifyReceiverList(ReceiverDataObj receiverDataObj)
	{ 
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();			
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer updQry								= new StringBuffer();
		int insertResult								= -1;	

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
      		updQry.append(" UPDATE	UserMaster  SET 						");
			updQry.append("		emailId			= ?,						"); //2
			updQry.append("		alternateEmailId= ?,						"); //3
			updQry.append("		firstName		= ?,						"); //4
			updQry.append("		middleName		= ?,						");  //5 
			updQry.append("		lastName		= ?,						");  //6
			updQry.append("		gender			= ?,						");  //7
			updQry.append("		dob				= ?,						");  //8
			updQry.append("		telNo			= ?,						");  //9
			updQry.append("		fax				= ?,						");  //10
			updQry.append("		mobile			= ?,						");  // 11
			updQry.append("		isActive		= ?							");  //12
			updQry.append(" WHERE	groupId		= ?							");  //13
			updQry.append("	AND		userId		= ?							");  //14
			updQry.append("	AND		roleId		= ?							");  //15
			//updQry.append("	AND		loginId		= ?						");  //16
			if (! receiverDataObj.getLoginId().equals(""))
			{
				updQry.append(" AND		loginId = ?							"); // 16
			}
	
			params.add(encDec.encryptDE(receiverDataObj.getEmailId()));//emailId
			paramTypes.add(0);   
			params.add(receiverDataObj.getAlternateEmailId());//alternateEmailId
			paramTypes.add(0);   
			params.add(encDec.encryptDE(receiverDataObj.getFirstName()));//firstName
			paramTypes.add(0);  
			params.add(encDec.encryptDE(receiverDataObj.getMiddleName()));//middleName
			paramTypes.add(0);
			params.add(encDec.encryptDE(receiverDataObj.getLastName()));//lastName
			paramTypes.add(0);
			params.add(receiverDataObj.getGender());//gender
			paramTypes.add(0);
			params.add(encDec.encryptDE(receiverDataObj.getDob()));//dob
			paramTypes.add(0);
			params.add(receiverDataObj.getResPhone());//telNo
			paramTypes.add(0);
			params.add(receiverDataObj.getFax());//fax
			paramTypes.add(0);
			params.add(encDec.encryptDE(receiverDataObj.getMobile()));//mobile
			paramTypes.add(0);	
			params.add(receiverDataObj.getIsActive());//isActive
			paramTypes.add(0);
			params.add(receiverDataObj.getGroupId().toUpperCase());//groupId
			paramTypes.add(0); 
			
			params.add(receiverDataObj.getUserId().toUpperCase());//userId
			paramTypes.add(0); 
			params.add((receiverDataObj.getRoleIdRecv()).toUpperCase());//roleId
			paramTypes.add(0); 
			
			if (! receiverDataObj.getLoginId().equals(""))
			{
				params.add(receiverDataObj.getLoginId().toUpperCase());//loginId
				paramTypes.add(0); 	
			}
			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

/***/

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			updQry      = new StringBuffer();
			
			updQry.append(" UPDATE Receiver SET ");  	
			updQry.append("	firstName = ?		");  // 6
			updQry.append("	,middleName = ?		");  // 7
			updQry.append("	,lastName = ?		");  // 8
			updQry.append("	,gender = ?	 		");  // 9
			updQry.append("	,dob = ?			");  // 10
			updQry.append("	,address1 = ?		");  // 11
			updQry.append("	,countryCode = ?	");  // 12
			updQry.append("	,state = ?			");  // 13
			updQry.append("	,city = ?			");  // 14
			updQry.append("	,pinCode = ?		");  // 15
			updQry.append("	,emailId = ?		");  // 16
			updQry.append("	,resPhone = ?		");  // 17
			updQry.append("	,offPhone = ?		");  // 18
			updQry.append("	,mobile = ? 		");  // 19
			updQry.append("	,fax = ?			");  // 20
			updQry.append("	,receiveModeCode = ? ");  // 21
			updQry.append("	,accHolderName = ?	");  // 22
			updQry.append("	,accNumber = ?		");  // 23
			updQry.append("	,accType = ?		");  // 24
			updQry.append("	,micr = ?			");  // 25
			updQry.append("	,bankName = ?		");  // 26
			updQry.append("	,bankBranch	= ? 	");  // 27
			updQry.append("	,bankCity = ?		");  // 28
			updQry.append("	,bankState	= ? 	");  // 29
			updQry.append("	,isSameBank = ?	    ");  // 30
			updQry.append("	,nearestLogisticCity = ? 	"); // 31
			updQry.append("	,uniqueIdentifierType = ? 	"); // 32
			updQry.append("	,uniqueIdentifierValue = ? 	"); // 33
			updQry.append("	,relationship = ? 			"); // 34
			updQry.append("	,field1 = ? 				"); // 35
			updQry.append("	,field2 = ? 				"); // 36
			updQry.append("	,purpose = ? 				"); // 37
			updQry.append("	WHERE	groupId	= ?			"); // 38
			updQry.append(" AND		userId = ?	 		"); // 39
			updQry.append(" AND		roleId = ?	 		"); // 40
			
			if (! receiverDataObj.getLoginId().equals(""))
			{
				updQry.append(" AND		loginId = ?	"); // 34
			}
																					//ArrayList receiverInfo Numbering
			params.add(encDec.encryptDE(receiverDataObj.getFirstName())); // 6  ,firstName					//5	roleType            
			paramTypes.add(0);															//6	 firstName                  
			params.add(encDec.encryptDE(receiverDataObj.getMiddleName())); // 7  ,middleName					//7	 middleName                 
			paramTypes.add(0);															//8	 lastName	                
			params.add(encDec.encryptDE(receiverDataObj.getLastName())); // 8  ,lastName					//9	 gender	                    
			paramTypes.add(0);															//10 dob	                
			params.add(receiverDataObj.getGender()); // 9  ,gender					//11 address1	            
			paramTypes.add(0);															//12 countryCode	        
			params.add(encDec.encryptDE(receiverDataObj.getDob()));	// 10 ,dob	 						//13 state                      
			paramTypes.add(0);															//14  city                      
			params.add(encDec.encryptDE(receiverDataObj.getAddress1()));  // 11 ,address1					//15 pincode	                
			paramTypes.add(0);															//16 emailId	                
			params.add(receiverDataObj.getCountryCode());	// 12 ,countryCode					//17 resPhone	                
			paramTypes.add(0);															//18 offPhone	                
			params.add(receiverDataObj.getState()); // 13 ,state						//19 mobile		                
			paramTypes.add(0);															//20 fax		                
			params.add(receiverDataObj.getCity()); // 14 ,city						//21 receiveModeCode            
			paramTypes.add(0);															//22 accHolderName              
			params.add(receiverDataObj.getPincode()); // 15 ,pinCode					//23 accNumber                  
			paramTypes.add(0);															//24 accType                    
			params.add(encDec.encryptDE(receiverDataObj.getEmailId())); // 16 ,emailId					//25 micr                       
			paramTypes.add(0);															//26 bankName                   
			params.add(receiverDataObj.getResPhone()); // 17 ,resPhone					//27 bankBranch                 
			paramTypes.add(0);															//28 bankCity                   
			params.add(receiverDataObj.getOffPhone());	// 18 ,offPhone						//29 bankState                  
			paramTypes.add(0);															//30 isSameBank              
			params.add(encDec.encryptDE(receiverDataObj.getMobile()));// 19 ,mobile						//31 nearestLogisticCity        
			paramTypes.add(0);		
			params.add(receiverDataObj.getFax());  // 20 ,fax	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiveModeCode());// 21 ,receiveModeCode
			paramTypes.add(0);
			params.add(encDec.encryptDE(receiverDataObj.getFirstName()  + " " + receiverDataObj.getLastName()));// 22 ,accHolderName	
			paramTypes.add(0);
			params.add(receiverDataObj.getAccNumber());	// 23 ,accNumber	
			paramTypes.add(0);		
			params.add(receiverDataObj.getAccType());	// 24 ,accType	
			paramTypes.add(0);
			params.add(receiverDataObj.getMicr());	// 25 ,micr	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankName()); // 26 ,bankName	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankBranch()); // 27 ,bankBranch	
			paramTypes.add(0);		
			params.add(receiverDataObj.getBankCity());// 28 ,bankCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankState());	// 29 ,bankState	
			paramTypes.add(0);
			params.add(receiverDataObj.getIsPartnerBank());	// 30 ,isPartnerBank	
			paramTypes.add(0);
			params.add(receiverDataObj.getNearestLogisticCity());	// 31  ,nearestLogisticCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierType());	// 32 ,getUniqueIdentifierType	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierValue());	// 33 ,getUniqueIdentifierValue	
			paramTypes.add(0);
			params.add(receiverDataObj.getRelationshipValue());	// 34 ,relationship	
			paramTypes.add(0);
			params.add(receiverDataObj.getField1Value());	// 35 ,field1	
			paramTypes.add(0);
			params.add(receiverDataObj.getField2Value());	// 36 ,field2	
			paramTypes.add(0);
			params.add(receiverDataObj.getPurpose());	// 37 ,purpose	
			paramTypes.add(0);
			params.add(receiverDataObj.getGroupId()); // 38 groupId    
			paramTypes.add(0);                                          
			params.add(receiverDataObj.getUserId()); // 39 ,userId      
			paramTypes.add(0);											
			params.add(receiverDataObj.getRoleIdRecv()); // 40  ,roleId		
			paramTypes.add(0);		
			if (! receiverDataObj.getLoginId().equals(""))
			{
				params.add(receiverDataObj.getLoginId().toUpperCase()); // 34  ,loginId		
				paramTypes.add(0);											
			}
	
			quries.add(updQry.toString());
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			try 
			{
			
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,receiverDataObj.getGroupId());
				//insertResult = repository.executeQuery(updQry, params, paramTypes);
				if(insertResult >= 0)
				{				
					//Send Receiver Modification Mail
					EventHandler eh = new EventHandler();
					eh.setGroupId(receiverDataObj.getGroupId());
					eh.setLoginId(receiverDataObj.getLoginId());
					eh.setRecvNickName(receiverDataObj.getNickName());
					
					eh.setEventName(Constants.MERCHANTMODIFY_MAIL);
					eh.raiseEvent();
					
					//Send Registration SMS
					eh.setEventName(Constants.MERCHANTMODIFY_SMS);
					eh.raiseEvent();
				}	
			}
			catch (Throwable t) 
			{
				Logger.log("Error in receiverModifyAction", "receiverModifyAction.java", "receiverModifyAction", t, Logger.CRITICAL, receiverDataObj.getGroupId());
				insertResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in receiverModifyAction", "receiverModifyAction.java", "receiverModifyAction", t, Logger.CRITICAL, receiverDataObj.getGroupId());
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}
		
		return insertResult;
	}
	
	public ArrayList getReceiverInfoChecker(String groupId, String userId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append("  SELECT									 "); 
			selectQry.append("			b.prevRecvLoginId,				 ");//0   
			selectQry.append("			b.prevRecvFirstName,			 ");//1   
			selectQry.append("			b.prevRecvLastName,				 ");//2  
			selectQry.append("			b.prevRecvNickName,				 ");//3 
			selectQry.append("			b.prevRecvState,				 ");//4   
			selectQry.append("			b.prevRecvCity,					 ");//5   
			selectQry.append("			b.prevRecvPinCode,				 ");//6   
			selectQry.append("			b.prevRecvEmailId,				 ");//7   
			selectQry.append("			b.prevRecvMobileNo,				 ");//8  
			selectQry.append("			b.prevRecvAccHolderName,		 ");//9   
			selectQry.append("			b.prevRecvAccNumber,			 ");//10  
			selectQry.append("			b.prevRecvAccType,				 ");//11  
			selectQry.append("			b.prevRecvMicr,					 ");//12  
			selectQry.append("			b.prevRecvBankName,				 ");//13  
			selectQry.append("			b.prevRecvBankBranch,			 ");//14  
			selectQry.append("			b.prevRecvBankCity,				 ");//15  
			selectQry.append("			b.prevRecvBankState,			 ");//16  
			selectQry.append("			b.prevRecvIsSameBank,			 ");//17  
			selectQry.append("			b.prevRecvNearestLogisticCity,	 ");//18
			selectQry.append("			b.prevReceiveModeCode,			 ");//19
			selectQry.append("			a.loginId,						 ");//20  
			selectQry.append("			a.nickName,						 ");//21  
			selectQry.append("			a.firstName,					 ");//22  
			selectQry.append("			a.lastName,						 ");//23  
			selectQry.append("			a.countryCode,					 ");//24  
			selectQry.append("			a.state,						 ");//25  
			selectQry.append("			a.city,							 ");//26  
			selectQry.append("			a.pinCode,						 ");//27  
			selectQry.append("			a.emailId,						 ");//28  
			selectQry.append("			a.mobile,						 ");//29  
			selectQry.append("			a.receiveModeCode,				 ");//30  
			selectQry.append("			a.accHolderName,				 ");//31  
			selectQry.append("			a.accNumber,					 ");//32  
			selectQry.append("			a.accType,						 ");//33  
			selectQry.append("			a.micr,							 ");//34  
			selectQry.append("			a.bankName,						 ");//35 
			selectQry.append("			a.bankBranch,					 ");//36  
			selectQry.append("			a.bankCity,						 ");//37  
			selectQry.append("			a.bankState,					 ");//38  
			selectQry.append("			a.isSameBank,					 ");//39  
			selectQry.append("			a.nearestLogisticCity,			 ");//40  
			selectQry.append("			c.statusCode,					 ");//41  
			selectQry.append("			b.rgtn,							 ");//42 
			selectQry.append("			b.recordStatus,					 ");//43
			selectQry.append("			b.prevRecvCountry,				 ");//44
			selectQry.append("			d.country,						 ");//45
			selectQry.append("			b.makerComments,				 ");//46
			selectQry.append("			b.sendGroupId,					 ");//47
			selectQry.append("			b.sendUserId,					 ");//48
			selectQry.append("			b.sendLoginId,					 ");//49
			selectQry.append("			e.firstName,					 ");//50
			selectQry.append("			e.lastName,						 ");//51
			selectQry.append("  		f.txnRefNo,						 ");//52
			selectQry.append("			a.uniqueIdentifierType,			 ");//53 
			selectQry.append("			a.uniqueIdentifierValue,         ");//54 
			selectQry.append("			a.relationship,      		     ");//55
			selectQry.append("			a.field1,        				 ");//56
			selectQry.append("			a.field2      				     ");//57
			selectQry.append(" FROM										 ");
			selectQry.append("			Receiver a,						 "); 
			selectQry.append("			TxnReceiverChangeDetail b,		 ");
			selectQry.append("			TransactionStatusDetails c,		 ");
			selectQry.append("			Country d,						 ");
			selectQry.append("			Sender e,						 ");
			selectQry.append("			Transactions f, 				 ");
			selectQry.append("			GroupServices gs  				 ");
			selectQry.append(" WHERE									 ");   
			selectQry.append("			a.NickName=b.recvNickName		 "); 
			selectQry.append(" AND		a.groupId=b.sendGroupId			 "); 
			selectQry.append(" AND		a.userId=b.sendUserId			 "); 
			selectQry.append(" AND		a.LoginId = b.sendLoginId		 "); 

			selectQry.append(" AND		e.groupId=b.sendGroupId			 "); 
			selectQry.append(" AND		e.userId=b.sendUserId			 "); 
			selectQry.append(" AND		e.loginId = b.sendLoginId		 "); 
			
			selectQry.append(" AND 		f.sendGroupId =  b.sendGroupId	 ");
			selectQry.append(" AND 		f.sendUserId  =  b.sendUserId	 ");
			//selectQry.append(" AND		f.sendLoginId =  b.sendLoginId	 ");
			selectQry.append(" AND		f.rgtn	= c.rgtn	 			 ");
			selectQry.append(" AND	  	a.groupId = gs.groupId  		 "); 
			selectQry.append(" AND		b.recordStatus='U'				 "); 
			selectQry.append(" AND		c.recordStatus='A'				 "); 
			selectQry.append(" AND		b.rgtn=c.rgtn					 "); 
			selectQry.append(" AND     b.recvCountryCode = d.countryCode ");	
			selectQry.append(" AND     b.prevRecvCountry = d.countryCode ");	
			selectQry.append(" AND	   b.sendGroupId=?					 "); 
			selectQry.append(" AND (gs.sameMakerChecker = 'Y' OR (gs.sameMakerChecker = 'N' and a.createdBy <> ?))");

			
			params.add(groupId); 
			paramTypes.add(0);
			
			params.add(userId);
			paramTypes.add(0);

			try
			{
				Logger.log("getReceiverChangeDetail"+selectQry + " \n  params : " + params, "Receiver.java", "Receiver", null, Logger.INFO, groupId);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getReceiverInfoChecker()","Receiver.java","Receiver", t, Logger.CRITICAL, groupId);
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverInfoChecker()","Receiver.java","Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}
	
	public int updateReceiverData(ArrayList updateReceiver)
	{
	
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList quries							 = new ArrayList();
		StringBuffer updateQry 						 = null;
		ArrayList<Object> params				     = null;
		ArrayList<Integer> paramTypes			     = null;
		int insertResult						     = -1;	
		
		String groupId = "";
		if(updateReceiver.size() > 0)
		{
			int index = updateReceiver.size()-1;
			groupId = (String)updateReceiver.get(index);
		}
		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try 
		{
			for(int x=1; x < updateReceiver.size()-1; x=x+4)
			{
				/** Query 1 **/
				updateQry 				 = new StringBuffer();
				params				     = new ArrayList<Object>();
				paramTypes			     = new ArrayList<Integer>();

				updateQry.append("	UPDATE a SET													"); 
				updateQry.append("		a.recvGroupId		 =	c.groupId,							"); 
				updateQry.append("		a.recvUserId		 =	c.userId,							"); 
				updateQry.append("		a.recvLoginId		 =	c.loginId,							"); 
				updateQry.append("		a.recvRoleId		 =	c.roleId,							"); 
				updateQry.append("		a.recvNickName		 =	c.nickName,							"); 
				updateQry.append("		a.recvFirstName		 =	c.firstName,						"); 
				updateQry.append("		a.recvMiddleName	 =	c.middleName,						"); 
				updateQry.append("		a.recvLastName		 =	c.lastName,							"); 
				updateQry.append("		a.recvGender		 =	c.gender,							"); 
				updateQry.append("		a.recvDob			 =	c.dob,								"); 
				updateQry.append("		a.recvAddress		 =	c.address1,							"); 
				updateQry.append("		a.recvCountryCode	 =	c.countryCode,						"); 
				updateQry.append("		a.recvState			 =	c.state,							"); 
				updateQry.append("		a.recvCity			 =	c.city,								"); 
				updateQry.append("		a.recvPinCode		 =	c.pinCode,							"); 
				updateQry.append("		a.recvEmailId		 =	c.emailId,							"); 
				updateQry.append("		a.recvResPhone		 =	c.resPhone,							"); 
				updateQry.append("		a.recvOffPhone		 =	c.offPhone,							"); 
				updateQry.append("		a.recvMobileNo		 =	c.mobile,							"); 
				updateQry.append("		a.recvFax		 	 =	c.fax,								"); 
				updateQry.append("		a.receiveModeCode	 =	c.receiveModeCode,					"); 
				updateQry.append("		a.recvAccHolderName	 =	c.accHolderName,					"); 
				updateQry.append("		a.recvAccNumber		 =	c.accNumber,						"); 
				updateQry.append("		a.recvAccType		 =	c.accType,							"); 
				updateQry.append("		a.recvMicr			 =	c.micr,								"); 
				updateQry.append("		a.recvBankName		 =	c.bankName,							"); 
				updateQry.append("		a.recvBankBranch	 =	c.bankBranch,						"); 
				updateQry.append("		a.recvBankCity		 =	c.bankCity,							"); 
				updateQry.append("		a.recvBankState		 =	c.bankState,						"); 
				updateQry.append("		a.recvIsSameBank	 =	c.isSameBank,						"); 
				updateQry.append("		a.recvNearestLogisticCity=	c.nearestLogisticCity			"); 
				updateQry.append("   FROM															"); 
				updateQry.append("        Transactions a,TxnReceiverChangeDetail b,Receiver c		"); 
				updateQry.append("   WHERE															"); 
				updateQry.append("			a.rgtn = b.rgtn											"); 
				updateQry.append("	AND		b.recvGroupId = c.groupId								"); 
				updateQry.append("	AND		b.recvUserId  = c.userId								"); 
				updateQry.append("	AND		b.recvLoginId = c.loginId								"); 
				updateQry.append("	AND		b.recvRoleId  = c.roleId								"); 
				updateQry.append("	AND		b.recvNickName = c.nickName								"); 
				updateQry.append("	AND		b.recordStatus = 'U'									"); 
				updateQry.append("	AND		a.rgtn = ?												"); 

				params.add((String)updateReceiver.get(x));//rgtn
				paramTypes.add(0);

				quries.add(updateQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				/** Query 1 End **/
				/** Query 2 **/
				updateQry	= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				updateQry.append(" UPDATE TxnReceiverChangeDetail SET	"); 
				updateQry.append("		recordStatus = 'A',				"); 
				updateQry.append("		checkerComments	= ?				"); 
				updateQry.append(" WHERE 								"); 
				updateQry.append("		rgtn = ?						");	
				updateQry.append(" AND	recordStatus = 'U'				"); 

				
				params.add((String)updateReceiver.get(x+3));//checkerComments
				paramTypes.add(0);

				params.add((String)updateReceiver.get(x));//rgtn
				paramTypes.add(0);

				quries.add(updateQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				/** Query 2 End **/

				/** Query 3 **/
				
				int statusTemp =  ((Integer)updateReceiver.get(x+1));
				
				if (statusTemp  == 202 || statusTemp == 203 || statusTemp == 204 || statusTemp == 403 || statusTemp == 404 || statusTemp == 150)
				{						
					updateQry	= new StringBuffer();
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();

					updateQry.append(" UPDATE TransactionStatusDetails	 SET    "); 
					updateQry.append("		statusCode = ?						"); 
					updateQry.append(" WHERE									"); 
					updateQry.append("		rgtn = ?							");	
					updateQry.append(" AND recordStatus = 'A'					"); 

					params.add((Integer)updateReceiver.get(x+2));//statusCode
					paramTypes.add(1);

					params.add((String)updateReceiver.get(x));//rgtn
					paramTypes.add(0);

					quries.add(updateQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);
					/** Query 3 End**/
				}

				/** Query 4 **/

				updateQry	= new StringBuffer();
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				updateQry.append(" INSERT INTO TransactionRiskDecision								"); 
				updateQry.append("    (groupId,													"); 
				updateQry.append("    userId,														"); 
				updateQry.append("    loginId,														"); 
				updateQry.append("    rgtn,														"); 
				updateQry.append("    recordStatus,												"); 
				updateQry.append("    statusCode,													"); 
				updateQry.append("    comments,													"); 
				updateQry.append("    updatedBy,													"); 
				updateQry.append("    updatedDate)													"); 
				updateQry.append("    (															"); 
				updateQry.append("		SELECT														"); 
				updateQry.append("			a.sendGroupId,											"); 
				updateQry.append("			a.sendUserId,											"); 
				updateQry.append("			a.sendLoginId,											"); 
				updateQry.append("			a.rgtn,													"); 
				updateQry.append("			'A' recordStatus,										"); 
				updateQry.append("			b.statusCode ,											"); 
				updateQry.append("			? comments,												"); 
				updateQry.append("			? updatedBy,											"); 
				updateQry.append("			" + currentdatetime + " updatedDate									"); 
				updateQry.append("		FROM                                            			");
				updateQry.append("			     Transactions a, TransactionStatusDetails b 		");
				updateQry.append("		WHERE														");
				updateQry.append("				 a.rgtn = b.rgtn					        		");
				updateQry.append("		AND	 a.rgtn = ?						            			");
				updateQry.append("		AND	 b.recordStatus = 'A'						            			");
				updateQry.append("     )                                                  			");
				
				params.add("RC:"+(String)updateReceiver.get(x+3));//comments
				paramTypes.add(0);

				params.add((String)updateReceiver.get(0));//updatedBy
				paramTypes.add(0);	
				
				params.add((String)updateReceiver.get(x));//rgtn
				paramTypes.add(0);				
				
				quries.add(updateQry.toString());
				paramsList.add(params);
				paramTypesList.add(paramTypes);				
				
				/** Query 4 **/



			}// loop ends

			try 
			{			
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateReceiverData query outer try"+t, "changeReceiverChecKerAction.jsp", "changeReceiverChecterActionErr", t, Logger.CRITICAL, groupId);
				insertResult = -1;
			}
			finally
			{
				params         = null;
				paramTypes     = null;
				updateQry      = null;
				quries         = null;
				paramsList     = null;
				paramTypesList = null;
			}
		}
		catch(Exception e)
		{
			insertResult = -1;
			Logger.log("Exception in  updateReceiverData " + e+" "+insertResult, "changeReceiverChecterAction.jsp","changeReceiverChecterAction", null, Logger.INFO, groupId);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updateQry      = null;
			quries         = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getReceiverChangeDetail(String groupId, String rgtn)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT											");  
			selectQry.append("		a.LoginId,									");//0   
			selectQry.append("		a.NickName,									");//1   
			selectQry.append("		a.FirstName,								");//2   
			selectQry.append("		a.LastName,									");//3   
			selectQry.append("		c.country,									");//4   
			selectQry.append("		a.State,									");//5   
			selectQry.append("		a.City,										");//6   
			selectQry.append("		a.PinCode,									");//7   
			selectQry.append("		a.EmailId,									");//8   
			selectQry.append("		a.mobile,									");//9   
			selectQry.append("		a.receiveModeCode,							");//10  
			selectQry.append("		a.AccHolderName,							");//11  
			selectQry.append("		a.AccNumber,								");//12  
			selectQry.append("		a.AccType,									");//13  
			selectQry.append("		a.Micr,										");//14  
			selectQry.append("		a.BankName,									");//15  
			selectQry.append("		a.BankBranch,								");//16  
			selectQry.append("		a.BankCity,									");//17  
			selectQry.append("		a.BankState,								");//18  
			selectQry.append("		a.IsSameBank,	                            ");//19  
			selectQry.append("		a.NearestLogisticCity,						");//20
			selectQry.append("		b.makerComments,							");//21
			selectQry.append("		a.uniqueIdentifierType,						");//22
			selectQry.append("		a.uniqueIdentifierValue,					");//23
			selectQry.append("		a.relationship,								");//24
			selectQry.append("		a.field1,									");//25
			selectQry.append("		a.field2									");//26
			selectQry.append(" FROM												");  
			selectQry.append(" 		Receiver  a,								");  
			selectQry.append("		TxnReceiverChangeDetail b,					");  
			selectQry.append("      Country c									");  
			selectQry.append(" WHERE											");  
			selectQry.append("			a.userId       = b.recvUserId			");  
			selectQry.append(" AND		a.groupId      = b.recvGroupId			");  
			selectQry.append(" AND		a.loginId      = b.recvLoginId			");
			selectQry.append(" AND	    a.roleId       = b.recvRoleId			");
			selectQry.append(" AND		a.nickName     = b.recvNickName			");  
			selectQry.append(" AND		b.rgtn		   =	?					");  
			selectQry.append(" AND		b.sendGroupId  =	?					"); 
			selectQry.append(" AND		c.countryCode  = a.countryCode			");
			selectQry.append(" AND		b.recordStatus = 'U'					");

			params.add(rgtn);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			
			try
			{
				Logger.log("getReceiverChangeDetail"+selectQry + " \n  params : " + params, "Receiver.java", "Receiver", null, Logger.INFO, groupId);
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getReceiverChangeDetail() ", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverChangeDetail() ", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		return result;
	}

	//method used to retrive receiver names from rgtn
	public ArrayList getReceiverInfo(String rgtn, String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{
			selectQry.append(" SELECT							"); 
			selectQry.append(" 		a.firstName,				");//0 
			selectQry.append(" 		a.lastName,					");//1 
			selectQry.append(" 		a.nickName,					");//2 
			selectQry.append(" 		a.groupId, 					");//3 
			selectQry.append(" 		a.userId, 					");//4 
			selectQry.append(" 		a.loginid, 					");//5 
			selectQry.append(" 		b.recvAccNumber, 			");//6 
			selectQry.append(" 		a.roleId,					");//7 
			selectQry.append("		a.receiveModeCode,			");//8
			selectQry.append("		a.accNumber					");//9
			selectQry.append(" FROM 							"); 
			selectQry.append(" 		Receiver a,					"); 
			selectQry.append(" 		Transactions b				"); 
			selectQry.append(" WHERE							"); 
			selectQry.append("		a.groupId = b.sendGroupId 	"); 
			selectQry.append(" AND	a.userId = b.sendUserId 	"); 
			selectQry.append(" AND	a.loginId = b.sendLoginId 	");
			if(groupId.equalsIgnoreCase("ALN"))
			{
				selectQry.append(" AND a.recvCountryCode = b.recvCountryCode 	");				
			}
			selectQry.append(" AND	b.rgtn = ?					"); 

			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getReceiverInfo() ", "changeReceiver.jsp", "changeReceiver", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverInfo() ", "changeReceiver.jsp", "changeReceiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		RGUtil.decryptRowData(result,0,1,6);
		return result;
	}


	//method used to retrive new Receiver Data
	public ArrayList newReceiverData(String rgtn,String nickName, String groupId)
	{
		StringBuffer selectQry			= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList   receiverData		= new ArrayList ();
		try
		{
			selectQry = new StringBuffer();
			selectQry.append(" SELECT																		");       
			selectQry.append("	       a.loginId,															");//0      
			selectQry.append("	       a.nickName,															");//1      
			selectQry.append("	       a.firstName,															");//2      
			selectQry.append("	       a.lastName,															");//3      
			selectQry.append("	       a.countryCode,														");//4   
			selectQry.append("         c.country,															");//5   
			selectQry.append("	       a.state,																");//6      
			selectQry.append("	       a.city,																");//7      
			selectQry.append("	       a.pinCode,															");//8      
			selectQry.append("	       a.emailId,															");//9      
			selectQry.append("	       a.mobile,															");//10     
			selectQry.append("	       a.receiveModeCode,													");//11     
			selectQry.append("	       a.accHolderName,														");//12     
			selectQry.append("	       a.accNumber,															");//13     
			selectQry.append("	       a.accType,															");//14     
			selectQry.append("	       a.micr,																");//15     
			selectQry.append("	       a.bankName,															");//16     
			selectQry.append("	       a.bankBranch,														");//17     
			selectQry.append("	       a.bankCity,															");//18     
			selectQry.append("	       a.bankState,															");//19     
			selectQry.append("	       a.nearestLogisticCity,												");//20     
			selectQry.append("	       b.roleName,															");//21     
			selectQry.append("	       b.roleType,															");//22   
			selectQry.append("	       a.uniqueIdentifierType,												");//23
			selectQry.append("	       a.uniqueIdentifierValue,												");//24
			selectQry.append("	       a.relationship,														");//25
			selectQry.append("	       a.field1,															");//26
			selectQry.append("	       a.field2																");//27
			selectQry.append("	FROM																		");    
			selectQry.append("			Receiver a ,role_mst b ,Country c WHERE a.nickName =?				");   
			selectQry.append("	AND																			"); 
			selectQry.append("			a.roleId = b.roleId													"); 
			selectQry.append("	AND 																		"); 
			selectQry.append("			a.countryCode=c.countryCode 										");
			selectQry.append("	AND		a.loginId  = (														");
			selectQry.append("	SELECT  d.sendLoginId from Transactions d where d.rgtn=?)					"); 
		
			params.add(nickName.toUpperCase());
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				receiverData = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in newReceiverData() in inner catch ", "changeReceiver.jsp", "newReceiverData", t, Logger.CRITICAL, groupId);
			}
		}	
		catch(Throwable  t)
		{
			Logger.log("Error in newReceiverData() in inner catch ", "changeReceiver.jsp", "newReceiverData", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			selectQry         = null;
		}
		return receiverData;
	}

	public int changeReceiverData(ArrayList changeReceiver)
	{
		StringBuffer insQry 						 = new StringBuffer();
		ArrayList<Object> params					 = new ArrayList<Object>();
		ArrayList<Integer> paramTypes				 = new ArrayList<Integer> () ;
		int insertResult							 = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)changeReceiver.get(1));
		
		insQry.append("	  BEGIN															 ");     

		insQry.append("	  DELETE														 ");     
		insQry.append("	  FROM															 ");     
		insQry.append("			TxnReceiverChangeDetail									 ");     
		insQry.append("	  WHERE															 ");     
		insQry.append("			rgtn			= ?										 ");     
		insQry.append("	  AND	recordStatus	= 'U'									 ");     
		
		insQry.append("	  INSERT into TxnReceiverChangeDetail							"); 
		insQry.append("			(rgtn,													");
		insQry.append("			sendGroupId,											");
		insQry.append("			sendUserId,												");
		insQry.append("			sendLoginId,											");
		insQry.append("			sendRoleId,												");
		insQry.append("			sendCountryCode,										");
		insQry.append("			sendCurrencyCode,										");
		insQry.append("			recvCountryCode,										");
		insQry.append("			recvCurrencyCode,										");
		insQry.append("			sendModeCode,											");
		insQry.append("			programCode,											");
		insQry.append("			bookingDate,											");
		insQry.append("			sendAmount,												");
		insQry.append("			recvAmount,												");
		insQry.append("			recvGroupId,											");
		insQry.append("			recvUserId,												");
		insQry.append("			recvLoginId,											");
		insQry.append("			recvRoleId,												");
		insQry.append("			recvNickName,											");
		insQry.append("			recvFirstName,											");
		insQry.append("			recvMiddleName,											");
		insQry.append("			recvLastName,											");
		insQry.append("			receiveModeCode,										");
		insQry.append("			prevStatusCode,											");
		insQry.append("			prevRecvGroupId,										");
		insQry.append("			prevRecvUserId,											");
		insQry.append("			prevRecvLoginId,										");
		insQry.append("			prevRecvRoleId,											");
		insQry.append("			prevRecvNickName,										");
		insQry.append("			prevRecvFirstName,										");
		insQry.append("			prevRecvMiddleName,										");
		insQry.append("			prevRecvLastName,										");
		insQry.append("			prevRecvGender,											");
		insQry.append("			prevRecvDob,											");
		insQry.append("			prevRecvAddress,										");
		insQry.append("			prevRecvCountry,										");
		insQry.append("			prevRecvState,											");
		insQry.append("			prevRecvCity,											");
		insQry.append("			prevRecvPinCode,										");
		insQry.append("			prevRecvEmailId,										");
		insQry.append("			prevRecvResPhone,										");
		insQry.append("			prevRecvOffPhone,										");
		insQry.append("			prevRecvMobileNo,										");
		insQry.append("			prevRecvFax,											");
		insQry.append("			prevReceiveModeCode,									");
		insQry.append("			prevRecvAccHolderName,									");
		insQry.append("			prevRecvAccNumber,										");
		insQry.append("			prevRecvAccType,										");
		insQry.append("			prevRecvMicr,											");
		insQry.append("			prevRecvBankName,										");
		insQry.append("			prevRecvBankBranch,										");
		insQry.append("			prevRecvBankCity,										");
		insQry.append("			prevRecvBankState,										");
		insQry.append("			prevRecvIsSameBank,										");
		insQry.append("			prevRecvNearestLogisticCity,							");
		insQry.append("			recordStatus,											");
		insQry.append("			makerComments,											");
		insQry.append("			checkerComments,										");
		insQry.append("			createdBy,												");
		insQry.append("			createdDate,											");
		insQry.append("			authorizedBy,											");
		insQry.append("			authorizedDate)											");
		insQry.append("	 (																");
		insQry.append("   SELECT														 ");     
		insQry.append("			a.rgtn,													 ");     
		insQry.append("			a.sendGroupId,											 ");     
		insQry.append("			a.sendUserId,											 ");     
		insQry.append("			a.sendLoginId,											 ");     
		insQry.append("			a.sendRoleId,											 ");     
		insQry.append("			a.sendCountryCode,										 ");     
		insQry.append("			a.sendCurrencyCode,										 ");     
		insQry.append("			a.recvCountryCode,										 ");     
		insQry.append("			a.recvCurrencyCode,										 ");     
		insQry.append("			a.sendModeCode,											 ");     
		insQry.append("			a.programCode,											 ");     
		insQry.append("			a.bookingDate,											 ");     
		insQry.append("			a.sendAmount,											 ");     
		insQry.append("			a.recvAmount,											 ");     
		insQry.append("			c.groupId,												 ");     
		insQry.append("			c.userId,												 ");     
		insQry.append("			c.loginId,												 ");     
		insQry.append("			c.roleId ,												 ");     
		insQry.append("			c.nickName,												 ");     
		insQry.append("			c.firstName ,											 ");     
		insQry.append("			c.middleName ,											 ");     
		insQry.append("			c.lastName ,											 ");     
		insQry.append("			c.receiveModeCode,										 ");     
		insQry.append("			b.statusCode ,											 ");     
		insQry.append("			a.RecvGroupId ,											 ");     
		insQry.append("			a.RecvUserId ,											 ");     
		insQry.append("			a.RecvLoginId ,											 ");     
		insQry.append("			a.RecvRoleId ,											 ");     
		insQry.append("			a.RecvNickName ,										 ");     
		insQry.append("			a.recvFirstName ,										 ");     
		insQry.append("			a.recvMiddleName ,										 ");     
		insQry.append("			a.recvLastName  ,										 ");     
		insQry.append("			a.recvGender ,											 ");     
		insQry.append("			a.recvDob   ,											 ");     
		insQry.append("			a.recvAddress as prevRecvAddress,						 ");     
		insQry.append("			a.recvCountry  as prevRecvCountry,						 ");     
		insQry.append("			a.recvState   as prevRecvState,							 ");     
		insQry.append("			a.recvCity  as prevRecvCity,							 ");     
		insQry.append("			a.recvPinCode as prevRecvPinCode,						 ");     
		insQry.append("			a.recvEmailId  as prevRecvEmailId,						 ");     
		insQry.append("			a.recvResPhone  as prevRecvResPhone,					 ");     
		insQry.append("			a.recvOffPhone  as prevRecvOffPhone,					 ");     
		insQry.append("			a.recvMobileNo as prevRecvMobileNo,						 ");     
		insQry.append("			a.recvFax    as prevRecvFax,							 ");     
		insQry.append("			a.receiveModeCode as prevReceiveModeCode,				 ");     
		insQry.append("			a.recvAccHolderName as prevRecvAccHolderName,			 ");     
		insQry.append("			a.recvAccNumber  as prevRecvAccNumber,					 ");     
		insQry.append("			a.recvAccType as prevRecvAccType,						 ");     
		insQry.append("			a.recvMicr as prevRecvMicr,								 ");     
		insQry.append("			a.recvBankName as prevRecvBankName,						 ");     
		insQry.append("			a.recvBankBranch as prevRecvBankBranch,					 ");     
		insQry.append("			a.recvBankCity as prevRecvBankCity,						 ");     
		insQry.append("			a.recvBankState as prevRecvBankState,					 ");     
		insQry.append("			a.recvIsSameBank as prevRecvIsSameBank,					 ");     
		insQry.append("			a.recvNearestLogisticCity as prevRecvNearestLogisticCity,");
		insQry.append("			'U' recordStatus,										 "); 		
		insQry.append("			?  makerComments,										 ");     
		insQry.append("			'' checkerComments,										 ");     
		insQry.append("			? createdBy,											 ");     
		insQry.append("			" + currentdatetime + " createdDate,									 ");     
		insQry.append("			'' authorizedBy,										 ");     
		insQry.append("			'' authorizedDate										 ");     
		insQry.append("	 FROM Transactions a, TransactionStatusDetails b,				 ");     
		insQry.append("			(SELECT													 ");     
		insQry.append("				groupId,											 ");     
		insQry.append("				userId,												 ");     
		insQry.append("				loginId,											 ");     
		insQry.append("				roleId ,											 ");     
		insQry.append("				nickName,											 ");     
		insQry.append("				firstName ,											 ");     
		insQry.append("				middleName ,										 ");     
		insQry.append("				lastName ,											 ");     
		insQry.append("				receiveModeCode										 ");     
		insQry.append("			FROM													 ");     
		insQry.append("				Receiver											 ");     
		insQry.append("			WHERE													 ");     
		insQry.append("				 groupId	= ?										 ");     
		insQry.append("			AND	 UPPER(nickname)	= ?										 ");     
		insQry.append("			AND	 loginId	= ? ) c									 ");     
		insQry.append("	 WHERE															 ");     
		insQry.append("			 a.rgtn = b.rgtn										 ");     
		insQry.append("	 AND	 b.recordStatus = 'A'									 ");     
		insQry.append("	 AND	 a.rgtn = ?					)							 ");  
		

		insQry.append(" INSERT INTO TransactionRiskDecision								"); 
		insQry.append("    (groupId,													"); 
		insQry.append("    userId,														"); 
		insQry.append("    loginId,														"); 
		insQry.append("    rgtn,														"); 
		insQry.append("    recordStatus,												"); 
		insQry.append("    statusCode,													"); 
		insQry.append("    comments,													"); 
		insQry.append("    updatedBy,													"); 
		insQry.append("    updatedDate)													"); 
		insQry.append("    (															"); 
		insQry.append("		SELECT														"); 
		insQry.append("			a.sendGroupId,											"); 
		insQry.append("			a.sendUserId,											"); 
		insQry.append("			a.sendLoginId,											"); 
		insQry.append("			a.rgtn,													"); 
		insQry.append("			'U' recordStatus,										"); 
		insQry.append("			b.statusCode ,											"); 
		insQry.append("			? comments,												"); 
		insQry.append("			? updatedBy,											"); 
		insQry.append("			" + currentdatetime + " updatedDate						"); 
		insQry.append("		FROM                                            			");
		insQry.append("			     Transactions a, TransactionStatusDetails b 		");
		insQry.append("		WHERE														");
		insQry.append("				 a.rgtn = b.rgtn					        		");
		insQry.append("		AND	 a.rgtn = ?						            			");
		insQry.append("		AND	 b.recordStatus = 'A'			            			");
		insQry.append("     )                                                  			");
		
		insQry.append("	 END															");   

		params.add((String)changeReceiver.get(0));//rgtn
		paramTypes.add(0);																																																		
		params.add((String)changeReceiver.get(4));//makerComments
		paramTypes.add(0);
		params.add((String)changeReceiver.get(5));//createdBy
		paramTypes.add(0);
		params.add((String)changeReceiver.get(1));//groupId
		paramTypes.add(0);
		params.add(((String)changeReceiver.get(2)).toUpperCase());//nickName
		paramTypes.add(0);
		params.add((String)changeReceiver.get(3));//loginId
		paramTypes.add(0);
		params.add((String)changeReceiver.get(0));//rgtn
		paramTypes.add(0);
		params.add("RC:"+(String)changeReceiver.get(4));//comments
		paramTypes.add(0);
		params.add((String)changeReceiver.get(5));//updatedBy
		paramTypes.add(0);
		params.add((String)changeReceiver.get(0));//rgtn
		paramTypes.add(0);	

		try 
		{
			
			insertResult = repository.executeQuery(insQry, params, paramTypes,(String)changeReceiver.get(1));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in changeReceiverData query outer try"+t, "changeReceiverMakerAction.jsp", "changeReceiverDataERR", t, Logger.CRITICAL, (String)changeReceiver.get(1));
			insertResult = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			insQry         = null;
		}
		return insertResult;
	}
	
	public ArrayList getMerchantRevenueReport(ArrayList merchantDtls)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String groupId = (String)merchantDtls.get(0);
		
		query.append(" SELECT							");
		query.append("		a.rgtn,						");//0  
		query.append("		a.groupTransactionId,		");//1  
		query.append("		c.firstName, 				");//2  
		query.append("		c.middleName,				");//3  
		query.append("		c.lastName ,				");//4  
		query.append("		a.sendCountryCode,			");//5  
		query.append("		a.sendCurrencyCode,			");//6  
		query.append("		a.sendAmount,				");//7  
		query.append("		a.recvCountryCode,			");//8  
		query.append("		a.recvCurrencyCode,			");//9  
		query.append("		a.recvAmount,				");//10 
		query.append("		b.statusCode,				");//11 
		query.append("		d.description,				");//12 
		query.append("		b.subStatusCode,			");//13 
		query.append("		e.description,				");//14 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,a.bookingDate,120)",groupId) + ",");//15 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,b.amtArrivedDate,120)",groupId) + ",");//16
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR,b.payDate,120)",groupId) + ",");//17
		query.append("		a.txnRefNo					");//18
		query.append(" FROM								");
		query.append("		Transactions a,				");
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
		query.append("   AND	a.recvRoleId		= 6  		");
		query.append("   AND	a.recvGroupId		= ?			");  
		query.append("   AND	a.recvUserId		= ?			");  
		query.append("   AND	a.recvLoginId		= ?			");  
		query.append("   AND	a.sendCountryCode	= ?			");  
		query.append("   AND	a.sendCurrencyCode	= ?			");  
		query.append("   AND	a.sendModeCode		= ?			");  
		query.append("   AND	a.programCode		= ?			");  
		query.append("   AND	a.recvCountryCode	= ?			");  
		query.append("   AND	a.recvCurrencyCode	= ?			");
		query.append("	 AND    a.bookingDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " AND " + rgUtil.convertDateFormat("CONVERT(datetime,? + '  23:59',104)",groupId) + " ");

		params.add((String)merchantDtls.get(0));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(1));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(2));
		paramTypes.add(0);
		
		params.add((String)merchantDtls.get(3));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(4));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(5));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(6));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(7));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(8));
		paramTypes.add(0);
		params.add((String)merchantDtls.get(9)); 
		paramTypes.add(0);	
		params.add((String)merchantDtls.get(10)); 
		paramTypes.add(0);

		if (!((String)merchantDtls.get(11)).equals(""))	
		{
			if(((String)merchantDtls.get(11)).equals("101"))
				query.append("   AND	b.statusCode	between 100 and 200		");

			if(((String)merchantDtls.get(11)).equals("201"))
				query.append("   AND (	b.statusCode	between 201 and 202	or b.statusCode > 400) ");

			if(((String)merchantDtls.get(11)).equals("203"))
				query.append("   AND	b.statusCode	between 203 and 204		");

			if(((String)merchantDtls.get(11)).equals("301"))
				query.append("   AND	b.statusCode	between 301 and 400		");
		}

		if (!((String)merchantDtls.get(12)).equals(""))	
		{
			query.append("   AND	a.rgtn				= ?			");  

			params.add((String)merchantDtls.get(12));
			paramTypes.add(0);
		}

		if (!((String)merchantDtls.get(13)).equals(""))	
		{
			query.append("   AND	a.groupTransactionId = ? 		 ");  

			params.add((String)merchantDtls.get(13));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)merchantDtls.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getMerchantRevenueReport", "Receiver.java", "Receiver", t, Logger.CRITICAL,((String)merchantDtls.get(0)));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getRequestMoneyRecvList(String groupId,String loginId, String statusFlag)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT							");
		query.append("		a.rmId,		 				");// 0
		query.append("		a.groupId,	 				");// 1
		query.append("		a.userId, 					");// 2
		query.append("		a.nickName,					");// 3
		query.append("		a.registrationDate, 		");// 4
		query.append("		a.recvFirstName,			");// 5
		query.append("		a.recvMiddleName,			");// 6
		query.append("		a.recvLastName,				");// 7
		query.append("		a.gender,					");// 8
		query.append("		a.dob,						");// 9
		query.append("		a.address1,					");// 10
		query.append("		a.countryCode,				");// 11
		query.append("		a.state,					");// 12
		query.append("		a.city,						");// 13
		query.append("		a.pinCode,					");// 14
		query.append("		a.emailId,					");// 15
		query.append("		a.resPhone,					");// 16
		query.append("		a.offPhone,					");// 17
		query.append("		a.recvMobileNo,				");// 18
		query.append("		a.fax,						");// 19
		query.append("		a.receiveModeCode,			");// 20
		query.append("		a.accHolderName,			");// 21
		query.append("		a.accNumber,				");// 22
		query.append("		a.accType,					");// 23
		query.append("		a.micr,						");// 24
		query.append("		a.bankName,					");// 25
		query.append("		a.bankBranch,				");// 26
		query.append("		a.bankCity,					");// 27
		query.append("		a.bankState,				");// 28
		query.append("		a.isSameBank,				");// 29
		query.append("		a.nearestLogisticCity,		");// 30
		query.append("		a.sendAmount,				");// 31
		query.append("		a.sendCountryCode,			");// 32
		query.append("		a.sendCurrencyCode,			");// 33
		query.append("		a.status,					");// 34
		query.append("		a.sendFirstName,			");// 35
		query.append("		a.sendLastName,				");// 36
		query.append("		a.sendMobileNo,				");// 37 
		query.append("		a.createdBy,				");// 38
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 100)",groupId) + ",	");	// 39
		query.append("		a.address2,					");// 40
		query.append("		a.receiverType,				");// 41
		query.append("		c.currencyCode,				");// 42
		query.append("		rc.country,					");// 43
		query.append("		sc.country,					");// 44  
		query.append("		a.invoiceNumber,			");// 45
		query.append("		a.senderLoginid	,			");// 46
		query.append("		a.dueDate,					");// 47
		query.append("		a.sendAddress1,				");// 48
		query.append("		a.sendAddress2,				");// 49
		query.append("		a.sendCity,					");// 50
		query.append("		a.sendState	,				");// 51
		query.append("		a.invoiceDate				");// 52
		query.append(" FROM								");
		query.append("		RequestMoney a LEFT JOIN CountryCurrency c ON a.countryCode=c.countryCode AND a.currencycode = c.currencyCode	");
		query.append("		LEFT JOIN Country rc ON a.countryCode=rc.countryCode						");
		query.append("		LEFT JOIN Country sc ON a.sendCountryCode=sc.countryCode					");				
		query.append(" WHERE							");
		query.append("		a.groupId	= ?				");
		query.append(" AND	a.userId  = ?				");
		
		if(groupId!=null && "KCB".equals(groupId))
		{
			query.append(" AND	a.status  = 'P'			");	
		}

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		
		if(statusFlag!=null && !"".equals(statusFlag))
		{
			query.append(" AND	a.status  = ?			");	
			
			params.add(statusFlag);
			paramTypes.add(0);
		}

		query.append(" ORDER BY a.createdDate DESC		");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			RGUtil.decryptRowData(result, 5, 6, 7, 9, 10, 18, 21, 22, 35, 36, 37, 40);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRequestMoneyRecvList", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getRequesterRequestMoneyRecvList(String groupId,String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		rmId,		 				");// 0				
		query.append("		groupId,	 				");// 1  
		query.append("		userId, 					");// 2  
		query.append("		nickName,					");// 3
		query.append("		registrationDate, 			");// 4 
		query.append("		recvFirstName,				");// 5 
		query.append("		recvMiddleName,				");// 6
		query.append("		recvLastName,				");// 7   
		query.append("		gender,						");// 8  
		query.append("		dob,						");// 9  
		query.append("		address1,					");// 10
		query.append("		countryCode,				");// 11 
		query.append("		state,						");// 12
		query.append("		city,						");// 13
		query.append("		pinCode,					");// 14
		query.append("		emailId,					");// 15
		query.append("		resPhone,					");// 16
		query.append("		offPhone,					");// 17
		query.append("		recvMobileNo,				");// 18
		query.append("		fax,						");// 19
		query.append("		receiveModeCode,			");// 20
		query.append("		accHolderName,				");// 21
		query.append("		accNumber,					");// 22
		query.append("		accType,					");// 23
		query.append("		micr,						");// 24
		query.append("		bankName,					");// 25
		query.append("		bankBranch,					");// 26
		query.append("		bankCity,					");// 27
		query.append("		bankState,					");// 28
		query.append("		isSameBank,					");// 29
		query.append("		nearestLogisticCity,		");// 30
		query.append("		sendAmount,					");// 31
		query.append("		sendCountryCode,			");// 32
		query.append("		sendCurrencyCode,			");// 33
		query.append("		status,						");// 34
		query.append("		sendFirstName,				");// 35
		query.append("		sendLastName,				");// 36
		query.append("		sendMobileNo,				");// 37 
		query.append("		createdBy,					");// 38
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, createdDate, 100)",groupId) + ",	");	// 39
		query.append("		address2,					");// 40
		query.append("		receiverType				");// 41
		query.append(" FROM								");
		query.append("		RequestMoney 				");  
		query.append(" WHERE							");			
		query.append("		groupId	= ?					");					
		query.append(" AND	requesterUserId  = ?		");	
		if(groupId!=null && "KCB".equals(groupId))
		{
			query.append(" AND	status  = 'P'			");	
		}
																
		params.add(groupId);										
		paramTypes.add(0);																			
		params.add(userId);
		paramTypes.add(0);

		query.append(" ORDER BY createdDate DESC		");

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			RGUtil.decryptRowData(result, 5, 6, 7, 9, 10, 18, 21, 22, 35, 36, 37, 40);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRequesterRequestMoneyRecvList", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getReceiverList(String groupId, String loginId, String sendCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		


		query.append("	SELECT											");  
		query.append("		a.groupId,									"); //0  
		query.append("		a.userId,									"); //1  
		query.append("		a.loginId,									"); //2  
		query.append("		a.nickName,									"); //3  
		query.append("		a.accHolderName,							"); //4  
		query.append("		a.firstName,								"); //5  
		query.append("		a.lastName,									");  //6 
		query.append("		a.receiveModeCode,							");//7  
		query.append("		a.state,									"); //8  
		query.append("		a.city,										"); //9  
		query.append("		a.countryCode,								"); //10  
		query.append("		a.emailId,									"); //11
		query.append("		a.nearestLogisticCity,						");//12  
		query.append("		b.receiveModeDesc,							");//13  
		query.append("		a.bankName,									");//14  
		query.append("		a.bankBranch,								");//15 
		query.append("		a.roleId,									");//16  
		query.append("		c.roleType,									");//17  
		query.append("		d.currencyCode,								");//18  
		query.append("		e.country									");//19  
		query.append("	FROM	Receiver a,								");  
		query.append("			ReceiveMode b,							");  
		query.append("			role_mst c,								");
		query.append("			GroupRecvCountryCurrency d,				");
		query.append("			Country e,								");
		query.append("			GrpCntCurRecvCntCur f					");
		query.append("	WHERE											");  
		query.append("			a.receiveModeCode = b.receivemodeCode	");  
		query.append("	AND		a.roleId = c.roleId						");
		query.append("	AND		a.countryCode = d.countryCode			");
		query.append("	AND		a.countryCode = e.countryCode			");
		query.append("	AND		a.groupId = d.groupId					");
		query.append("	AND		d.isActive = 'Y'						");

		query.append("	AND		a.countryCode = f.recvCountryCode		");
		query.append("	AND		d.currencyCode = f.recvCurrencyCode		");
		query.append("	AND		a.groupId = f.groupId					");
		query.append("	AND		f.isActive = 'Y'						");	

		query.append("	AND		a.groupId=?								");  
		query.append("	AND		a.loginId=?								");  
		query.append("	AND		f.sendCountryCode = ?					");
		query.append("	ORDER BY a.registrationDate DESC				");  

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getReceiverList"+query + " \n  params : " + params, "Receiver.java", "Receiver", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverList", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getReceiverList(ArrayList recvData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		

		query.append("	SELECT											");  
		query.append("		a.groupId,									"); //0  
		query.append("		a.userId,									"); //1  
		query.append("		a.loginId,									"); //2  
		query.append("		a.nickName,									"); //3  
		query.append("		a.accHolderName,							"); //4  
		query.append("		a.firstName,								"); //5  
		query.append("		a.lastName,									");  //6 
		query.append("		a.receiveModeCode,							");//7  
		query.append("		a.state,									"); //8  
		query.append("		a.city,										"); //9  
		query.append("		a.countryCode,								"); //10  
		query.append("		a.emailId,									"); //11
		query.append("		a.nearestLogisticCity,						");//12  
		query.append("		b.receiveModeDesc,							");//13  
		query.append("		a.bankName,									");//14  
		query.append("		a.bankBranch,								");//15 
		query.append("		a.roleId,									");//16  
		query.append("		c.roleType,									");//17  
		query.append("		d.currencyCode,								");//18  
		query.append("		e.country									");//19  
		query.append("	FROM	Receiver a,								");  
		query.append("			ReceiveMode b,							");  
		query.append("			role_mst c,								");
		query.append("			GroupRecvCountryCurrency d,				");
		query.append("			Country e,								");
		query.append("			GrpCntCurRecvCntCur f					");
		query.append("	WHERE											");  
		query.append("			a.receiveModeCode = b.receivemodeCode	");  
		query.append("	AND		a.roleId = c.roleId						");
		query.append("	AND		a.countryCode = d.countryCode			");
		query.append("	AND		a.countryCode = e.countryCode			");
		query.append("	AND		a.groupId = d.groupId					");

		query.append("	AND		a.countryCode = f.recvCountryCode		");
		query.append("	AND		d.currencyCode = f.recvCurrencyCode		");
		query.append("	AND		a.groupId = f.groupId					");
		query.append("	AND		f.isActive = 'Y'						");	

		query.append("	AND		d.isActive = 'Y'						");
		query.append("	AND		a.groupId=?								");  
		query.append("	AND		a.loginId=?								");  
		query.append("	AND		f.sendCountryCode = ?					");
		query.append("	AND		f.recvCountryCode = ?					");
		query.append("	ORDER BY a.registrationDate DESC				");  

		params.add((String)recvData.get(0));
		paramTypes.add(0);
		params.add((String)recvData.get(1));
		paramTypes.add(0);
		params.add((String)recvData.get(2));
		paramTypes.add(0);
		params.add((String)recvData.get(3));
		paramTypes.add(0);

		try
		{
			//Logger.log("getReceiverList"+query + " \n  params : " + params, "Receiver.java", "Receiver", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverList", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getRecvPurpose(ArrayList recvData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		 String groupId = (String)recvData.get(0);
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRE".equals(SQLRepository.getDatabaseType(groupId)) )
			query.append(" SELECT						");
		else
			query.append(" SELECT TOP 1					");
		
		query.append("		 personalMsg				");
		query.append(" FROM								");
		query.append("		Transactions 				");  
		query.append(" WHERE							");			
		query.append("		sendGroupId	= ?				");	
		query.append("	AND	sendUserId	= ?				");
		query.append("	AND	sendLoginId	= ?				");
		query.append("	AND	recvNickName = ?			");	
		query.append("	AND	fircPurpose	= ?				");	
		query.append("	order by bookingDate desc		");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  FETCH FIRST 1 rows only   	");
		else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("  LIMIT 1  	");
																
		params.add((String)recvData.get(0));										
		paramTypes.add(0);
		params.add((String)recvData.get(1));										
		paramTypes.add(0);
		params.add((String)recvData.get(2));										
		paramTypes.add(0);
		params.add(((String)recvData.get(3)).toUpperCase());										
		paramTypes.add(0);
		params.add((String)recvData.get(4));										
		paramTypes.add(0);

		try
		{
			Logger.log("query : "+query + "\n params : "+params, "Receiver.java", "Receiver", null, Logger.INFO, (String)recvData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvPurpose", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int addReceiverReqMoney(ReceiverDataObj receiverDataObj , ArrayList list)
	{ 
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();		
		StringBuffer insQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;	
		String userId 									= "";
		String currentdatetime = SQLRepository.getCurrentDatetime(receiverDataObj.getGroupIdRecv());

		Logger.log("receiverDataObj:"+receiverDataObj.toString(), "addReceiverAction.jsp", "addReceiverAction", null, Logger.INFO, receiverDataObj.getGroupIdRecv());
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();				
			
			insQry = new StringBuffer();
			insQry.append(" INSERT INTO RequestMoney ");  	
			insQry.append("	(groupId		");  // 0
			insQry.append("	,loginId		");  // 2
			insQry.append("	,nickName		");  // 3
			insQry.append("	,registrationDate	");  // 5
			insQry.append("	,recvFirstName		");  // 6
			insQry.append("	,recvMiddleName		");  // 7
			insQry.append("	,recvLastName		");  // 8
			insQry.append("	,gender			");  // 9
			insQry.append("	,dob			");  // 10
			insQry.append("	,address1		");  // 11
			insQry.append("	,countryCode	");  // 12
			insQry.append("	,state			");  // 13
			insQry.append("	,city			");  // 14
			insQry.append("	,pinCode		");  // 15
			insQry.append("	,emailId		");  // 16
			insQry.append("	,resPhone		");  // 17
			insQry.append("	,offPhone		");  // 18
			insQry.append("	,recvMobileNo			");  // 19
			insQry.append("	,fax			");  // 20
			insQry.append("	,receiveModeCode");  // 21
			insQry.append("	,accHolderName	");  // 22
			insQry.append("	,accNumber		");  // 23
			insQry.append("	,accType		");  // 24
			insQry.append("	,micr			");  // 25
			insQry.append("	,bankName		");  // 26
			insQry.append("	,bankBranch		");  // 27
			insQry.append("	,bankCity		");  // 28
			insQry.append("	,bankState		");  // 29
			insQry.append("	,isSameBank	");  // 30
			insQry.append("	,nearestLogisticCity	"); // 31
			insQry.append("	,sendAmount				"); // 32
			insQry.append("	,sendCountryCode 		"); // 33
			insQry.append("	,sendCurrencyCode 		"); // 34
			insQry.append("	,status 	"); // 35
			insQry.append("	,sendFirstName 	"); // 36
			insQry.append("	,sendLastName 	"); // 37
			insQry.append("	,sendMobileNo 	"); // 38
			insQry.append("	,createdBy 		"); // 39
			insQry.append("	,createdUlId 	"); // 39
			insQry.append("	,createdDate 	"); // 40
			insQry.append("	,remarks	 	"); // 41
			insQry.append("	,uniqueIdentifierType	 	"); // 42
			insQry.append("	,uniqueIdentifierValue	 	"); // 43
			insQry.append("	,relationship	 	"); // 44
			insQry.append("	,receiverType	 	"); // 47
			insQry.append("	,senderLoginid	 	"); // 48
			insQry.append("	,userid	 			"); // 49
			insQry.append("	,address2	 		"); // 50
			insQry.append("	,currencyCode	 	"); // 51
			insQry.append("	,requesterUserId	 	"); // 52
			insQry.append("	 )	"); // 
			insQry.append("     VALUES	"); 
			insQry.append("    ( ?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?,?,	");	
			insQry.append("		 ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,  ?,?,?,?,?,?,?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?,?)	");	

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add(receiverDataObj.getGroupIdRecv()); // 0  groupId
			paramTypes.add(0);
			params.add(receiverDataObj.getLoginId()); // 2  ,loginIdRecv	
			paramTypes.add(0);												//1	 userId  		
			params.add(receiverDataObj.getNickName());// 3  ,nickName						//2	 loginId              
			paramTypes.add(0);															//3	 nickName            													
			params.add(encDec.encryptE(receiverDataObj.getFirstName().toUpperCase())); // 6  ,firstName					//5	roleType      
			paramTypes.add(0);															//6	 firstName            
			params.add(encDec.encryptE(receiverDataObj.getMiddleName().toUpperCase())); // 7  ,middleName					//7	 middleName           
			paramTypes.add(0);															//8	 lastName	      
			params.add(encDec.encryptE(receiverDataObj.getLastName().toUpperCase())); // 8  ,lastName					//9	 gender	              
			paramTypes.add(0);															//10 dob	              
			params.add(receiverDataObj.getGender());// 9  ,gender			      
			paramTypes.add(0);														      
			params.add(encDec.encryptE(receiverDataObj.getDob()));// 10 ,dob	 						//13 state                    
			paramTypes.add(0);															//14  city                    
			params.add(encDec.encryptE(receiverDataObj.getAddress1()));  // 11 ,address1					//15 pincode	              
			paramTypes.add(0);															//16 emailId	              
			params.add(receiverDataObj.getCountryCode());// 12 ,countryCode					//17 resPhone	              
			paramTypes.add(0);															//18 offPhone	              
			params.add(receiverDataObj.getState()); // 13 ,state						//19 mobile		      
			paramTypes.add(0);															//20 fax		      
			params.add(receiverDataObj.getCity()); // 14 ,city						//21 receiveModeCode          
			paramTypes.add(0);															//22 accHolderName            
			params.add(receiverDataObj.getPincode()); // 15 ,pinCode					//23 accNumber                
			paramTypes.add(0);															//24 accType                  
			params.add(receiverDataObj.getEmailId()); // 16 ,emailId					//25 micr                     
			paramTypes.add(0);															//26 bankName                 
			params.add(receiverDataObj.getResPhone()); // 17 ,resPhone					//27 bankBranch               
			paramTypes.add(0);															//28 bankCity                 
			params.add(receiverDataObj.getOffPhone());// 18 ,offPhone					//29 bankState                
			paramTypes.add(0);															//30 isSameBank            
			params.add(encDec.encryptE(receiverDataObj.getMobile()));// 19 ,mobile						//31 nearestLogisticCity      
			paramTypes.add(0);															                              
			params.add(receiverDataObj.getFax()); // 20 ,fax	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiveModeCode());// 21 ,receiveModeCode
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDataObj.getFirstName() + " " + receiverDataObj.getLastName()));// 22 ,accHolderName	
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDataObj.getAccNumber())); // 23 ,accNumber	
			paramTypes.add(0);		
			params.add(receiverDataObj.getAccType());// 24 ,accType	
			paramTypes.add(0);
			params.add(receiverDataObj.getMicr());	// 25 ,micr	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankName());  // 26 ,bankName	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankBranch()); // 27 ,bankBranch	
			paramTypes.add(0);		
			params.add(receiverDataObj.getBankCity());// 28 ,bankCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankState());// 29 ,bankState	
			paramTypes.add(0);
			params.add(receiverDataObj.getIsPartnerBank());// 30 ,isSameBank	
			paramTypes.add(0);
			params.add(receiverDataObj.getNearestLogisticCity());// 31  ,nearestLogisticCity	
			paramTypes.add(0);
			params.add((String)list.get(0));// 32  ,sendAmount	
			paramTypes.add(0);
			params.add((String)list.get(1));// 33  ,sendCountryCode	
			paramTypes.add(0);
			params.add((String)list.get(2));// 34  ,sendCurrencyCode	
			paramTypes.add(0);
			params.add((String)list.get(3));// 35  ,status	
			paramTypes.add(0);
			params.add(encDec.encryptE(((String)list.get(4)).toUpperCase()));// 36  ,sendFirstName	
			paramTypes.add(0);
			params.add(encDec.encryptE(((String)list.get(5)).toUpperCase()));// 37  ,sendLastName	
			paramTypes.add(0);
			params.add(encDec.encryptE((String)list.get(6)));// 38  ,sendMobileNo	
			paramTypes.add(0);
			params.add("-7"); // 39 ,createdBy					//25 micr                     
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 39 ,createdULid					//25 micr                     
			paramTypes.add(0);
			params.add(receiverDataObj.getRemark()); // 39 ,remark					//25 micr                     
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierType());// 40  ,uniqueIdentifierType	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierValue());// 41  ,uniqueIdentifierValue	
			paramTypes.add(0);
			params.add((String)list.get(7)); //relationship	                     
			paramTypes.add(0);
			params.add((String)list.get(8)); //receiverType	                     
			paramTypes.add(0);
			params.add((String)list.get(9)); //senderLoginid                     
			paramTypes.add(0);
			params.add((String)list.get(10)); //userid                     
			paramTypes.add(0);
			params.add(encDec.encryptE((String)list.get(11))); //address2                     
			paramTypes.add(0);
			params.add(receiverDataObj.getCurrencyCode());// 41  ,currencyCode	
			paramTypes.add(0);
			params.add((String)list.get(12)); //requesteruserid                     
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
		
			//Logger.log("Error in addReceiver step 1", "Receiver.java", "addReceiverAction", null, Logger.INFO);
			
			try 
			{
				//Logger.log("In addReceiver step 2 quries :" + quries + "\n paramsList = " + paramsList, "Receiver.java", "addReceiverAction", null, Logger.INFO);	

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,receiverDataObj.getGroupIdRecv());
				//insertResult = repository.executeQuery(insQry, params, paramTypes,receiverDataObj.getGroupIdRecv());

				/*if((receiverDataObj.getRoleIdRecv()).equals("3") )  // 4 roleIdRecv equals 3 
				{
					if(insertResult >= 0)
					{	
						//Send Receiver Addition Mail
						EventHandler eh = new EventHandler();
						eh.setGroupId(receiverDataObj.getGroupId());
						eh.setUserId(receiverDataObj.getUserId());
						eh.setLoginId(receiverDataObj.getLoginId());
						eh.setRecvNickName(receiverDataObj.getNickName());
						eh.setEventName(Constants.RECEIVERADD_MAIL);
						//eh.setSubject("Receiver Added");
						eh.raiseEvent();
						
						//Send Registration SMS
						eh.setEventName(Constants.RECEIVERADD_SMS);
						eh.raiseEvent();
					}	
				}*/
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addReceiver catch 1", "API_Receiver.java", "API_Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupIdRecv());
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addReceiver", "API_Receiver.java", "API_Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupIdRecv());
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
	
	public int modifyFavourite(ArrayList<String> favouriteFlagData)
	{
		StringBuffer updQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int updateResult 							= -1;		

		updQry.append(" UPDATE 						");
		updQry.append(" 	Receiver	 			");
		updQry.append(" SET							");
		updQry.append(" 	favoriteFlag  	= ? 	");		
		updQry.append(" WHERE 			 			");
		updQry.append(" 	groupId	    = ? 		");
		updQry.append(" AND 			 			");
		updQry.append(" 	userId  	= ? 		");
		updQry.append(" AND 			 			");
		updQry.append(" 	loginId  	= ? 		");
		updQry.append(" AND 			 			");
		updQry.append(" 	nickName	= ? 		");		
		
		param.add((String)favouriteFlagData.get(3));
		paramTypes.add(0);
		param.add((String)favouriteFlagData.get(0));
		paramTypes.add(0);
		param.add((String)favouriteFlagData.get(2));
		paramTypes.add(0);
		param.add((String)favouriteFlagData.get(1));
		paramTypes.add(0);		
		param.add((String)favouriteFlagData.get(4));	
		paramTypes.add(0);
	
		try
		{
			updateResult = repository.executeQuery(updQry,param,paramTypes,(String)favouriteFlagData.get(0));
			Logger.log(" AddFavouriteFlag updQry : " + updQry + "\n params " + param + "\n updateResult  : " + updateResult  ,"Receiver.java", "Receiver", null, Logger.INFO, (String)favouriteFlagData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error is AddFavouriteFlag", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)favouriteFlagData.get(0));
			updateResult =-1;
		}
		finally
		{
			updQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return updateResult;
	}
	
	public int modifyReceiverStatus(ArrayList recvData)
	{
		StringBuffer updQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int updateResult 							= -1;		

		updQry.append(" UPDATE 						");
		updQry.append(" 	Receiver	 			");
		updQry.append(" SET							");
		updQry.append(" 	status  	= ? 		");	
		
		
		updQry.append(" WHERE 			 			");
		updQry.append(" 	groupId	    = ? 		");
		updQry.append(" AND 			 			");
		updQry.append(" 	userId  	= ? 		");
		updQry.append(" AND 			 			");
		updQry.append(" 	nickName	= ? 		");		
		
		param.add((String)recvData.get(3));
		paramTypes.add(0);
		param.add((String)recvData.get(0));
		paramTypes.add(0);
		param.add((String)recvData.get(1));
		paramTypes.add(0);
		param.add((String)recvData.get(2));
		paramTypes.add(0);		
		
		try
		{
			updateResult = repository.executeQuery(updQry,param,paramTypes,(String)recvData.get(0));
			Logger.log(" modifyReceiverStatus updQry : " + updQry + "\n params " + param + "\n updateResult  : " + updateResult  ,"Receiver.java", "Receiver", null, Logger.INFO, (String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error is modifyReceiverStatus", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvData.get(0));
			updateResult =-1;
		}
		finally
		{
			updQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return updateResult;
	}
	
	
	public int modifyReceiverDetails(ArrayList recvData)
	{
		StringBuffer updQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int updateResult 							= -1;		
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
		
			updQry.append(" UPDATE 						");
			updQry.append(" 	Receiver	 			");
			updQry.append(" SET							");
			updQry.append(" 	status  	    = ?, 	");	
			updQry.append(" 	accType  	    = ?, 	");	
			updQry.append(" 	relationship  	= ?, 	");	
			updQry.append(" 	receiverType  	= ?, 	");	
			updQry.append(" 	schemeCode  	= ?, 	");	
			updQry.append(" 	dob  			= ? 	");
			updQry.append(" WHERE 			 			");
			updQry.append(" 	groupId	    = ? 		");
			updQry.append(" AND 			 			");
			updQry.append(" 	userId  	= ? 		");
			updQry.append(" AND 			 			");
			updQry.append(" 	nickName	= ? 		");		
			
			param.add((String)recvData.get(3));
			paramTypes.add(0);
			param.add((String)recvData.get(4));
			paramTypes.add(0);
			param.add((String)recvData.get(5));
			paramTypes.add(0);
			param.add((String)recvData.get(6));
			paramTypes.add(0);
			param.add((String)recvData.get(7));
			paramTypes.add(0);
			param.add(encDec.encryptDE((String)recvData.get(8)));
			paramTypes.add(0);
			param.add((String)recvData.get(0));
			paramTypes.add(0);
			param.add((String)recvData.get(1));
			paramTypes.add(0);
			param.add((String)recvData.get(2));
			paramTypes.add(0);
		
			updateResult = repository.executeQuery(updQry,param,paramTypes,(String)recvData.get(0));
			Logger.log(" modifyReceiverDetails updQry : " + updQry + "\n params " + param + "\n updateResult  : " + updateResult  ,"Receiver.java", "Receiver", null, Logger.INFO, (String)recvData.get(0));
		
			if(updateResult == 1)
			{	
				if(((String)recvData.get(3)).equals("R") )  // 4 roleIdRecv equals 3 
				{
					//Receiver Rejection Event
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)recvData.get(0));
					eh.setUserId((String)recvData.get(1));
					eh.setRecvNickName((String)recvData.get(2));
					eh.setEventName(Constants.RECEIVERREJ_SMS);
					eh.raiseEvent();
					
					eh = new EventHandler();
					eh.setGroupId((String)recvData.get(0));
					eh.setUserId((String)recvData.get(1));
					eh.setRecvNickName((String)recvData.get(2));
					eh.setEventName(Constants.RECEIVERREJ_MAIL);
					eh.raiseEvent();
						
				}
			}
			
			if(updateResult == -1)
			{	
				//Send Receiver Addition Mail
				EventHandler eh = new EventHandler();
				eh.setGroupId((String)recvData.get(0));
				eh.setUserId((String)recvData.get(1));
				eh.setRecvNickName((String)recvData.get(2));
				eh.setEventName("RECEIVERADDTIONFAIL_MAIL");
				eh.raiseEvent();
				
				//Send Registration SMS
				eh.setEventName("RECEIVERADDTIONFAIL_SMS");
				eh.raiseEvent();
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error is modifyReceiverDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvData.get(0));
			updateResult =-1;
		}
		finally
		{
			updQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return updateResult;
	}
	
	public int modifyReceiverOtpStatus(ArrayList recvData)
	{
		StringBuffer updQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int updateResult 							= -1;		

		updQry.append(" UPDATE 						");
		updQry.append(" 	Receiver	 			");
		updQry.append(" SET							");
		updQry.append(" 	otpStatus  	= ? 		");	
		updQry.append(" WHERE 			 			");
		updQry.append(" 	groupId	    = ? 		");
		updQry.append(" AND 			 			");
		updQry.append(" 	userId  	= ? 		");
		updQry.append(" AND 			 			");
		updQry.append(" 	nickName	= ? 		");		
		
		param.add((String)recvData.get(3));
		paramTypes.add(0);
		param.add((String)recvData.get(0));
		paramTypes.add(0);
		param.add((String)recvData.get(1));
		paramTypes.add(0);
		param.add((String)recvData.get(2));
		paramTypes.add(0);		
		
		try
		{
			updateResult = repository.executeQuery(updQry,param,paramTypes,(String)recvData.get(0));
			Logger.log(" modifyReceiverOtpStatus updQry : " + updQry + "\n params " + param + "\n updateResult  : " + updateResult  ,"Receiver.java", "Receiver", null, Logger.INFO, (String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error is modifyReceiverOtpStatus", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvData.get(0));
			updateResult =-1;
		}
		finally
		{
			updQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return updateResult;
	}
	
	public ArrayList getRelationshipList(ArrayList recvData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append("	SELECT								");
		query.append("		a.relationId,					"); //0
		query.append("		a.groupId,						"); //1
		query.append("		a.relationship,					"); //2
		query.append("		a.recordstatus,					"); //3
		query.append("		a.isActive,						"); //4
		query.append("		a.relationshipValue				"); //5
		
		if("IFR".equals((String)recvData.get(0) == null ? "" : (String)recvData.get(0)) || "RRR".equals((String)recvData.get(0) == null ? "" : (String)recvData.get(0)))
		{
			query.append("		,a.relationship1			"); //6
		}
		
		query.append("	FROM	Relationship a				");
		query.append("	WHERE								");
		query.append("			a.isActive = 'Y'			");
		query.append("	AND		a.groupId = ?				");
		query.append("	AND		a.recordstatus = 'A'		");

		params.add((String)recvData.get(0));
		paramTypes.add(0);
		
		if((String)recvData.get(1) != null && !("".equals((String)recvData.get(1))))
		{
			query.append("	AND	 a.relationship	 LIKE  ? ");	
		}
		
		if((String)recvData.get(1) != null && !("".equals((String)recvData.get(1))))
		{
			params.add("%" + ((String)recvData.get(1)).toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		if(null !=  (String)recvData.get(0) && !"".equals((String)recvData.get(0)) && ((null != (String)recvData.get(2) && !"".equals((String)recvData.get(2))) || (null != (String)recvData.get(3) && !"".equals((String)recvData.get(3))) || (null != (String)recvData.get(4) && !"".equals((String)recvData.get(4))) || (null != (String)recvData.get(5) && !"".equals((String)recvData.get(5)))))
		{
			query.append("	AND	 a.relationId IN (SELECT relationId FROM RelationshipCountry WHERE isActive='Y' AND recordstatus='A'	");	
			
			if((String)recvData.get(2) != null && !("".equals((String)recvData.get(2))))
			{
				query.append("	AND	 sendCountryCode = ? ");
				
				params.add((String)recvData.get(2));
				paramTypes.add(0);
			}
			if((String)recvData.get(3) != null && !("".equals((String)recvData.get(3))))
			{
				query.append("	AND	 sendCurrencyCode = ? ");
				
				params.add((String)recvData.get(3));
				paramTypes.add(0);
			}
			
			if((String)recvData.get(4) != null && !("".equals((String)recvData.get(4))))
			{
				query.append("	AND	 recvCountryCode = ? ");
				
				params.add((String)recvData.get(4));
				paramTypes.add(0);
			}
			
			if((String)recvData.get(5) != null && !("".equals((String)recvData.get(5))))
			{
				query.append("	AND	 recvCurrencyCode = ? ");
				
				params.add((String)recvData.get(5));
				paramTypes.add(0);
			}
			
			query.append(" ) ");
			
		}
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRelationshipList", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int modifyAccountType(ArrayList<String> recvData)
	{
		StringBuffer updQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int updateResult 							= -1;		
		
		updQry.append(" UPDATE 						");
		updQry.append(" 	Receiver	 			");
		updQry.append(" SET							");
		updQry.append(" 	accType  	= ? 		");
		
		if(!"".equals((String)recvData.get(4)))
			updQry.append(" 	,schemeCode  = ? 	");
		
		updQry.append(" WHERE 			 			");
		updQry.append(" 	groupId	    = ? 		");
		updQry.append(" AND userId  	= ?		 	");
		updQry.append(" AND nickName	= ? 		");
		
		param.add((String)recvData.get(3));
		paramTypes.add(0);
		
		if(!"".equals((String)recvData.get(4)))
		{
			param.add((String)recvData.get(4));
			paramTypes.add(0);
		}
		
		param.add((String)recvData.get(0));
		paramTypes.add(0);
		param.add((String)recvData.get(1));
		paramTypes.add(0);
		param.add((String)recvData.get(2));
		paramTypes.add(0);
	
		try
		{
			updateResult = repository.executeQuery(updQry,param,paramTypes,(String)recvData.get(0));
			Logger.log(" modifyAccountType updQry : " + updQry + "\n params " + param + "\n updateResult  : " + updateResult  ,"Receiver.java", "Receiver", null, Logger.INFO, (String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error is modifyAccountType", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvData.get(0));
			updateResult =-1;
		}
		finally
		{
			updQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return updateResult;
	}
	
	public int updateReceiverKYC(ArrayList<String> recvKycData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)recvKycData.get(0));

		try
		{
			updQry.append(" UPDATE	ReceiverKYCDetails  SET			");
			
			if(!((String)recvKycData.get(4)).equals(""))
			{
				updQry.append("			cdciStatus				= ? ,		");//3
				updQry.append("			cdciRemarks				= ? ,		");//9
				updQry.append("			cdciUpdatedDate			= " + currentdatetime 	+ ",");
				updQry.append("			cdciUpdatedBy			= ? ,		");//6
				updQry.append("			cdciUpdatedUlId			= ? ,		");//7
			}
			
			if(!((String)recvKycData.get(5)).equals(""))
			{
				updQry.append("			impsStatus				= ? ,		");//3
				updQry.append("			impsRemarks				= ? ,		");//10
				updQry.append("			impsUpdatedDate			= " + currentdatetime 	+ ",");
				updQry.append("			impsUpdatedBy			= ? ,		");//6
				updQry.append("			impsUpdatedUlId			= ? ,		");//7
			}
			
			if(!((String)recvKycData.get(6)).equals(""))
			{
				updQry.append("			fiStatus				= ? ,		");//3
				updQry.append("			fiRemarks				= ? ,		");//11
				updQry.append("			fiUpdatedDate			= " + currentdatetime 	+ ",");
				updQry.append("			fiUpdatedBy				= ? ,		");//6
				updQry.append("			fiUpdatedUlId			= ? ,		");//7
			}
			
			if(!((String)recvKycData.get(7)).equals(""))
			{
				updQry.append("			fercoStatus				= ? ,		");//3
				updQry.append("			fercoRemarks			= ? ,		");//12
				
				if(!"".equals((String)recvKycData.get(13)))
					updQry.append("			fercoReferenceId		= ? ,		");//13
				
				updQry.append("			fercoUpdatedDate		= " + currentdatetime 	+ ",");
				updQry.append("			fercoUpdatedBy			= ? ,		");//6
				updQry.append("			fercoUpdatedUlId		= ? ,		");//7
			}
			
			if(!((String)recvKycData.get(8)).equals(""))
			{
				updQry.append("			ageStatus				= ? ,		");//3
				
				if(!((String)recvKycData.get(14)).equals(""))
					updQry.append("			ageRemarks				= ? ,		");//14
				
				updQry.append("			ageUpdatedDate			= " + currentdatetime 	+ ",");
				updQry.append("			ageUpdatedBy			= ? ,		");//6
				updQry.append("			ageUpdatedUlId			= ? ,		");//7
				
				if(((String)recvKycData.get(8)).equals("NA"))
					updQry.append("			branchKYCApplicable		= 'N',		");
				else
					updQry.append("			branchKYCApplicable		= 'Y',		");
			}
			
			if(!((String)recvKycData.get(15)).equals(""))
			{
				updQry.append("			keywordStatus				= ? ,		");//3
				
				if(!((String)recvKycData.get(16)).equals(""))
					updQry.append("			keywordRemarks				= ? ,		");//14
				
				updQry.append("			keywordUpdatedDate			= " + currentdatetime 	+ ",");
				updQry.append("			keywordUpdatedBy			= ? ,		");//6
				updQry.append("			keywordUpdatedUlId			= ? ,		");//7
				
				if(!"".equals((String)recvKycData.get(18)))
					updQry.append("			matchedkeyword				= ?,		");//18
			}
			
			if(!"".equals((String)recvKycData.get(17)))
				updQry.append("			nameMatchPercent	= ? ,		");//17
			
			if(!"".equals((String)recvKycData.get(19)))
				updQry.append("			nameMismatchStatus	= ? ,		");//19
			
			if(!"".equals((String)recvKycData.get(20)))
				updQry.append("			nameMismatchName	= ? ,		");//20
			
			if(!"".equals((String)recvKycData.get(21)))
				updQry.append("			cdciMatchName	= ? ,			");//21
			
			if(!"".equals((String)recvKycData.get(22)))
				updQry.append("			enteredBeneName	= ? ,			");//22
			
			if(!((String)recvKycData.get(23)).equals(""))
			{
				updQry.append("			WTRStatus				= ? ,		");//23
				
				if(!((String)recvKycData.get(24)).equals(""))
					updQry.append("			WTRMatchedCase		= ? ,		");//24
				
				updQry.append("			WTRnameMatchPercent		= ? ,		");//25
				updQry.append("			isWTRBene				= ? ,		");//26
				updQry.append("			WTRUpdatedDate			= " + currentdatetime 	+ ",");
				updQry.append("			WTRUpdatedBy			= ? ,		");//6
				updQry.append("			WTRUpdatedUlId			= ? ,		");//7
			}
			
			updQry.append("			roleId		= roleId			");   //dummy update to remove comma error			
			updQry.append(" WHERE									");
			updQry.append(" 		groupId				= ? 	    ");//0
			updQry.append(" 	AND	userId				= ? 	    ");//1
			updQry.append(" 	AND	UPPER(nickName)		= ? 	    ");//2
			updQry.append(" 	AND	roleId				= ? 	    ");//3

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();						
			
			if(!((String)recvKycData.get(4)).equals(""))
			{
				params.add((String)recvKycData.get(4));//cdciStatus
				paramTypes.add(0);
				params.add((String)recvKycData.get(9));//cdciRemarks
				paramTypes.add(0);
				params.add((String)recvKycData.get(1));//userId
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
			}
			
			if(!((String)recvKycData.get(5)).equals(""))
			{
				params.add((String)recvKycData.get(5));//impsStatus
				paramTypes.add(0);
				params.add((String)recvKycData.get(10));//impsRemarks
				paramTypes.add(0);
				params.add((String)recvKycData.get(1));//userId
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
			}
			
			if(!((String)recvKycData.get(6)).equals(""))
			{
				params.add((String)recvKycData.get(6));//fiStatus
				paramTypes.add(0);
				params.add((String)recvKycData.get(11));//fiRemarks
				paramTypes.add(0);
				params.add((String)recvKycData.get(1));//userId
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
			}
			
			if(!((String)recvKycData.get(7)).equals(""))
			{
				params.add((String)recvKycData.get(7));//fercoStatus
				paramTypes.add(0);
				params.add((String)recvKycData.get(12));//fercoRemarks
				paramTypes.add(0);
				
				if(!"".equals((String)recvKycData.get(13)))
				{	
					params.add((String)recvKycData.get(13));//FercoReferid
					paramTypes.add(0);
				}
				
				params.add((String)recvKycData.get(1));//userId
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
			}
			
			if(!((String)recvKycData.get(8)).equals(""))
			{
				params.add((String)recvKycData.get(8));//ageStatus
				paramTypes.add(0);
				if(!((String)recvKycData.get(14)).equals(""))
				{
					params.add((String)recvKycData.get(14));//ageRemarks
					paramTypes.add(0);
				}
				params.add((String)recvKycData.get(1));//userId
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
			}
			
			if(!((String)recvKycData.get(15)).equals(""))
			{
				params.add((String)recvKycData.get(15));//keywordStatus
				paramTypes.add(0);
				if(!((String)recvKycData.get(16)).equals(""))
				{
					params.add((String)recvKycData.get(16));//keywordRemarks
					paramTypes.add(0);
				}
				params.add((String)recvKycData.get(1));//userId
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
				
				if(!"".equals((String)recvKycData.get(18)))
				{
					params.add((String)recvKycData.get(18));//18 keyword
					paramTypes.add(0);
				}
			}
			
			if(!"".equals((String)recvKycData.get(17)))
			{
				params.add((String)recvKycData.get(17));//namematchpercent
				paramTypes.add(0);
			}
			
			if(!"".equals((String)recvKycData.get(19)))
			{
				params.add((String)recvKycData.get(19));//nameMismatchStatus
				paramTypes.add(0);
			}
			
			if(!"".equals((String)recvKycData.get(20)))
			{
				params.add((String)recvKycData.get(20));//nameMismatchName
				paramTypes.add(0);
			}
			
			if(!"".equals((String)recvKycData.get(21)))
			{
				params.add((String)recvKycData.get(21));//cdciMatchName
				paramTypes.add(0);
			}
			
			if(!"".equals((String)recvKycData.get(22)))
			{
				params.add((String)recvKycData.get(22));//enteredBeneName
				paramTypes.add(0);
			}
			
			if(!((String)recvKycData.get(23)).equals(""))
			{
				params.add((String)recvKycData.get(23));//WTRStatus
				paramTypes.add(0);
				if(!((String)recvKycData.get(24)).equals(""))
				{
					params.add((String)recvKycData.get(24));//WTRMatchcases
					paramTypes.add(0);
				}
				params.add((String)recvKycData.get(25));//WTRnameMatchPercent
				paramTypes.add(0);
				params.add((String)recvKycData.get(26));//iswtrben
				paramTypes.add(0);
				params.add((String)recvKycData.get(1));//userId
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
				paramTypes.add(0);
			}
			
			params.add((String)recvKycData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)recvKycData.get(1));//userId
			paramTypes.add(0);
			params.add(((String)recvKycData.get(2)).toUpperCase());//nickName
			paramTypes.add(0);
			params.add((String)recvKycData.get(3));//roleId
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)recvKycData.get(0));
			
			Logger.log("updateResult : "+updateResult+" updQry :"+updQry+" params :"+params, "Receiver.java", "Receiver", null, Logger.INFO, (String)recvKycData.get(0));
			
		}	
		catch(Throwable t)
		{
			Logger.log("Error in updateReceiverKYC", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvKycData.get(0));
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
	
	public ArrayList getRecvAddCount(ArrayList receiverInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append(" SELECT				"); 
			selectQry.append("  	count(nickName) as receiverCount	    "); // 0 
			selectQry.append(" FROM					");
			selectQry.append("  	Receiver	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId = ?		");
			selectQry.append(" AND 	userId = ?		");	
			
			params.add(((String)receiverInfo.get(0)).toUpperCase()); // 0  groupId
			paramTypes.add(0);
			params.add((String)receiverInfo.get(1)); // 1  ,userId
			paramTypes.add(0);
					
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,((String)receiverInfo.get(0)).toUpperCase());
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getRecvAddCount", "Receiver.java", "Receiver", t, Logger.CRITICAL, ((String)receiverInfo.get(0)).toUpperCase());
				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvAddCount", "Receiver.java", "Receiver", t, Logger.CRITICAL, ((String)receiverInfo.get(0)).toUpperCase());
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getReceiverOrMerchantDetails(ArrayList receiverInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			selectQry.append(" SELECT						"); 
			selectQry.append("  	a.groupId,				"); // 0 
			selectQry.append("  	a.userId,				");	// 1 
			selectQry.append("  	a.loginId,				");	// 2 
			selectQry.append("  	a.nickName,				");	// 3 
			selectQry.append("  	a.roleId,				");	// 4 
			selectQry.append("  	a.registrationDate,		");// 5 
			selectQry.append("  	a.firstName,			");	// 6 
			selectQry.append("  	a.middleName,			");	// 7 
			selectQry.append("  	a.lastName,				");	// 8 
			selectQry.append("  	a.gender,				");	// 9 
			selectQry.append("  	a.dob, 					");	// 10
			selectQry.append("  	a.address1,				");	// 11
			selectQry.append("  	a.countryCode,			");	// 12
			selectQry.append("  	a.state,				");	// 13
			selectQry.append("  	a.city,					");	// 14
			selectQry.append("  	a.pinCode,				");	// 15
			selectQry.append("  	a.emailId,				");	// 16
			selectQry.append("  	a.resPhone,				");	// 17
			selectQry.append("  	a.offPhone,				");	// 18
			selectQry.append("  	a.mobile,				");	// 19
			selectQry.append("  	a.fax,					");	// 20
			selectQry.append("  	a.receiveModeCode,		");	// 21
			selectQry.append("  	a.accHolderName,		");	// 22
			selectQry.append("  	a.accNumber,			");	// 23
			selectQry.append("  	a.accType,				");	// 24
			selectQry.append("  	a.micr,					");	// 25
			selectQry.append("  	a.bankName,				");	// 26
			selectQry.append("  	a.bankBranch,			");	// 27
			selectQry.append("  	a.bankCity,				");	// 28
			selectQry.append("  	a.bankState,			");	// 29
			selectQry.append("  	a.isSameBank,			");	// 30
			selectQry.append("  	a.nearestLogisticCity,	");	// 31
			selectQry.append("  	a.uniqueIdentifierType,	");	// 32
			selectQry.append("  	a.uniqueIdentifierValue,");	// 33
			selectQry.append("  	a.relationship,			");	// 34
			selectQry.append("  	a.field1,				");	// 35
			selectQry.append("  	a.field2,				");	// 36
			selectQry.append("  	a.purpose,				");	// 37
			selectQry.append("  	a.receiverType,			");	// 38
			selectQry.append("  	a.status,				");	// 39
			selectQry.append("		b.recvNickname,			");	// 40
			selectQry.append("		a.schemeCode,			");	// 41
			selectQry.append("		a.isSameBank,			");	// 42
			selectQry.append("		a.address2,				");	// 43
			selectQry.append("		c.country,				");	// 44
			selectQry.append("		b.isInstantTransfer	,	");	// 45
			selectQry.append("		a.recvCountryCode,		");	// 46
			selectQry.append("		a.occupation,			");	// 47
			selectQry.append("		a.otpStatus	,			");	// 48
			selectQry.append("		d.docName,				");	// 49
			selectQry.append("		e.occupationName,		");	// 50
			selectQry.append("		a.currencyCode,			");	// 51
			selectQry.append("		f.receiveModeDesc,		");	// 52
			selectQry.append("		g.stateCode,			");	// 53
			selectQry.append("		i.relationshipValue,	");	// 54
			selectQry.append("		i.relationship,			");	// 55
			selectQry.append("		a.wisereceiverid,		");	// 56
			selectQry.append("		a.FAVORITEFLAG,			");	// 57
			selectQry.append("		a.viAmericaReceiverId,	");	// 58
			selectQry.append("		a.COMMENTS,				");	// 59			
			selectQry.append("		gp.purpose,				");	// 60		
			selectQry.append("		a.wiseUpdateRequired,	"); // 61	
			selectQry.append("		a.recvRefNo	,			"); // 62
			selectQry.append("		a.IsBlocked	,			"); // 63
			selectQry.append("		a.bankid,				"); // 64
			selectQry.append("		(select city from city where citycode = a.city and countrycode = a.countryCode and statecode = a.state) 				"); // 65
			
			selectQry.append(" 		,a.corrBankSwift		"); //66
			selectQry.append(" 		,a.corrBank				"); //67
			selectQry.append(" 		,a.corrBankAddress		"); //68
			selectQry.append(" 		,a.corrBankCountry		"); //69
			selectQry.append(" 		,a.corrBankAccount		"); //70
			selectQry.append(" 		,a.bankAddress			"); //71
			selectQry.append(" 		,sr.recvUserId			"); //72
			selectQry.append(" FROM						");
			selectQry.append("  	Receiver a			");			
			selectQry.append("			LEFT JOIN (SELECT DISTINCT recvUserId, groupId,recvNickName, recvroleid, isInstantTransfer ");
			selectQry.append("			FROM  VerifiedSenderReceiver) b ON a.userid = b.recvUserId 				");
			selectQry.append("			AND a.groupid = b.groupId AND a.nickname = b.recvNickName				");
			selectQry.append("			AND a.roleid = b.recvRoleId LEFT JOIN DocumentMaster d on d.docType = a.uniqueIdentifierType ");
			
			if ("POSTGRE".equals(SQLRepository.getDatabaseType((String)receiverInfo.get(0)))) 
			{
				selectQry.append(" LEFT JOIN Occupation e  ON e.occId = NULLIF(a.occupation,'')::INTEGER ");			
			}
			else 
			{
				selectQry.append("			LEFT JOIN Occupation e ON e.occId = a.occupation 						");
			}
			
			selectQry.append("			LEFT JOIN ReceiveMode f ON f.receiveModeCode = a.receiveModeCode 		");
			selectQry.append("			LEFT JOIN State g ON g.state = a.state 	and a.recvCountryCode = g.countryCode			");
			
			if("C2R".equals((String)receiverInfo.get(0)))
				selectQry.append("			LEFT JOIN GroupPurpose gp ON gp.groupId = a.groupId and gp.purposeCode = a.purpose and gp.isActive='Y'			");
			else
				selectQry.append("			LEFT JOIN GroupPurpose gp ON gp.groupId = a.groupId and gp.purposeCode = a.purpose			");
			
			selectQry.append("			LEFT JOIN relationship i ON  i.groupId = a.groupId and (i.relationship = a.relationship OR i.relationshipValue = a.relationship) ");
			selectQry.append("			LEFT JOIN SenderReceiver sr on a.userId = sr.sendUserId and a.nickName = sr.recvNickName and a.groupId =sr.sendGroupId ,");
			selectQry.append(" 		Country c				");
			selectQry.append(" WHERE						");
			selectQry.append("  	a.groupId = ?			");
			selectQry.append("  AND	a.userId 	= ?			");
			selectQry.append("  	AND	UPPER(a.nickName) = ?		");	
			
			if(null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && !(ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+(((String)receiverInfo.get(0)).toUpperCase())+",") > -1))
				selectQry.append("  AND	status = 'V'		");	
			
			selectQry.append("  AND	a.recvCountryCode 	= c.countryCode		");
			
			selectQry.append("  UNION							");
			
			selectQry.append(" SELECT						"); 
			selectQry.append("  	a.groupId,				"); // 0 
			selectQry.append("  	a.userId,				");	// 1 
			selectQry.append("  	a.loginId,				");	// 2 
			selectQry.append("  	a.nickName,				");	// 3 
			selectQry.append("  	a.roleId,				");	// 4 
			selectQry.append("  	a.registrationDate,		");// 5 
			selectQry.append("  	a.firstName,			");	// 6 
			selectQry.append("  	a.middleName,			");	// 7 
			selectQry.append("  	a.lastName,				");	// 8 
			selectQry.append("  	a.gender,				");	// 9 
			selectQry.append("  	a.dob, 					");	// 10
			selectQry.append("  	a.address1,				");	// 11
			selectQry.append("  	a.countryCode,			");	// 12
			selectQry.append("  	a.state,				");	// 13
			selectQry.append("  	a.city,					");	// 14
			selectQry.append("  	a.pinCode,				");	// 15
			selectQry.append("  	a.emailId,				");	// 16
			selectQry.append("  	a.resPhone,				");	// 17
			selectQry.append("  	a.offPhone,				");	// 18
			selectQry.append("  	a.mobile,				");	// 19
			selectQry.append("  	a.fax,					");	// 20
			selectQry.append("  	a.receiveModeCode,		");	// 21
			selectQry.append("  	a.accHolderName,		");	// 22
			selectQry.append("  	a.accNumber,			");	// 23
			selectQry.append("  	a.accType,				");	// 24
			selectQry.append("  	a.micr,					");	// 25
			selectQry.append("  	a.bankName,				");	// 26
			selectQry.append("  	a.bankBranch,			");	// 27
			selectQry.append("  	a.bankCity,				");	// 28
			selectQry.append("  	a.bankState,			");	// 29
			selectQry.append("  	a.isSameBank,			");	// 30
			selectQry.append("  	a.nearestLogisticCity,	");	// 31
			selectQry.append("  	a.uniqueIdentifierType,	");	// 32
			selectQry.append("  	a.uniqueIdentifierValue,");	// 33
			selectQry.append("  	a.relationship,			");	// 34
			selectQry.append("  	a.field1,				");	// 35
			selectQry.append("  	a.field2,				");	// 36
			selectQry.append("  	a.purpose,				");	// 37
			selectQry.append("  	a.receiverType,			");	// 38
			selectQry.append("  	a.status,				");	// 39
			selectQry.append("		'',						");	// 40
			selectQry.append("		a.schemeCode,			");	// 41
			selectQry.append("		a.isSameBank,			");	// 42
			selectQry.append("		a.address2,				");	// 43
			selectQry.append("		c.country,				");	// 44
			selectQry.append("		''	,					");	// 45
			selectQry.append("		a.recvCountryCode,		");	// 46
			selectQry.append("		a.occupation,			");	// 47
			selectQry.append("		a.otpStatus	,			");	// 48
			selectQry.append("		d.docName,				");	// 49
			selectQry.append("		e.occupationName,		");	// 50
			selectQry.append("		a.currencyCode,			");	// 51
			selectQry.append("		f.receiveModeDesc,		");	// 52
			selectQry.append("		g.stateCode,			");	// 53
			selectQry.append("		i.relationshipValue,	");	// 54
			selectQry.append("		i.relationship,			");	// 55
			selectQry.append("		a.wisereceiverid,		");	// 56
			selectQry.append("		a.FAVORITEFLAG,			");	// 57
			selectQry.append("		a.viAmericaReceiverId,	");	// 58
			selectQry.append("		a.COMMENTS,				");	// 59			
			selectQry.append("		gp.purpose,				");	// 60		
			selectQry.append("		a.wiseUpdateRequired,	"); // 61	
			selectQry.append("		a.recvRefNo	,			"); // 62
			selectQry.append("		a.IsBlocked,			"); // 63
			selectQry.append("		a.bankid, 				"); // 64
			//selectQry.append("		,FORMAT(cast(a.dob as date),'yyyy-MM-dd') 		"); // 65
			selectQry.append("		(select city from city where citycode = a.city and countrycode = a.countryCode and statecode = a.state) 				"); // 65
			selectQry.append(" 		,a.corrBankSwift		"); //66
			selectQry.append(" 		,a.corrBank				"); //67
			selectQry.append(" 		,a.corrBankAddress		"); //68
			selectQry.append(" 		,a.corrBankCountry		"); //69
			selectQry.append(" 		,a.corrBankAccount		"); //70
			selectQry.append(" 		,a.bankAddress			"); //71
			selectQry.append(" 		,sr.recvUserId			"); //72
			selectQry.append(" FROM						");
			selectQry.append("  	Receiver a			");			
			selectQry.append("  	LEFT JOIN userMaster b ON a.userid = b.userId AND  a.nickName = b.loginId AND a.groupid = b.groupId  AND a.roleid = b.roleId		");			
			selectQry.append("  	LEFT JOIN DocumentMaster d on d.docType = a.uniqueIdentifierType 		");
			if ("POSTGRE".equals(SQLRepository.getDatabaseType((String)receiverInfo.get(0)))) 
			{
				selectQry.append(" LEFT JOIN Occupation e  ON e.occId = NULLIF(a.occupation,'')::INTEGER ");			
			}
			else 
			{
				selectQry.append("			LEFT JOIN Occupation e ON e.occId = a.occupation 						");
			}
			
			selectQry.append("			LEFT JOIN ReceiveMode f ON f.receiveModeCode = a.receiveModeCode 		");
			selectQry.append("			LEFT JOIN State g ON g.state = a.state 	and a.recvCountryCode = g.countryCode			");
			
			if("C2R".equals((String)receiverInfo.get(0)))
				selectQry.append("			LEFT JOIN GroupPurpose gp ON gp.groupId = a.groupId and gp.purposeCode = a.purpose and gp.isActive = 'Y'			");
			else
				selectQry.append("			LEFT JOIN GroupPurpose gp ON gp.groupId = a.groupId and gp.purposeCode = a.purpose			");
			
			selectQry.append("			LEFT JOIN relationship i ON  i.groupId = a.groupId and (i.relationship = a.relationship OR i.relationshipValue = a.relationship) ");
			selectQry.append("			LEFT JOIN SenderReceiver sr on a.userId = sr.sendUserId and a.nickName = sr.recvNickName and a.groupId =sr.sendGroupId ,");
			
			selectQry.append(" 		Country c				");		
			selectQry.append(" WHERE								");
			selectQry.append("  	  a.roleid <> '3' 				");
			selectQry.append("  	AND a.groupId = ?				");	
			selectQry.append("  	AND	UPPER(a.nickName) = ?		");
			
			if(null == ACTIVE_VIAMERICAS || "".equals(ACTIVE_VIAMERICAS) || !(ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+(((String)receiverInfo.get(0)).toUpperCase())+",") > -1))
				selectQry.append("  	AND	a.status = 'V'				");	
			
			selectQry.append("  	AND	a.countryCode 	= c.countryCode				");	

			params.add(((String)receiverInfo.get(0)).toUpperCase()); // 0  groupId
			paramTypes.add(0);
			params.add((String)receiverInfo.get(1)); // 1  ,userId
			paramTypes.add(0);
			params.add(((String)receiverInfo.get(3)).toUpperCase());// 3  ,nickName		
			paramTypes.add(0);
			
			params.add(((String)receiverInfo.get(0)).toUpperCase()); // 0  groupId
			paramTypes.add(0);
			params.add(((String)receiverInfo.get(3)).toUpperCase());// 3  ,nickName		
			paramTypes.add(0);	
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)receiverInfo.get(0));
				
				RGUtil.decryptRowData(result, 6, 7, 8, 10, 11, 16, 19, 22, 23, 43);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getReceiverOrMerchantDetails" + selectQry + "  params : " + params, "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)receiverInfo.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverOrMerchantDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)receiverInfo.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	public ArrayList getReceiverKYCPendingList(String groupId, String userId, String nickName)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer qry 				= new StringBuffer();

		qry.append(" SELECT								");
		qry.append("	a.groupId,						");
		qry.append("	a.userId,						");
		qry.append("	a.nickName,						");
		qry.append("	b.isSameBank,					");
		qry.append("	a.cdciStatus,					");
		qry.append("	a.impsStatus,					");
		qry.append("	a.fiStatus,						");
		qry.append("	a.fercoStatus,					");
		qry.append("	a.ageStatus,					");//8
		qry.append("	b.firstName,					");
		qry.append("	b.lastName,						");
		qry.append("	b.accNumber,					");
		qry.append("	b.micr							");
		qry.append(" FROM								");
		qry.append("	receiverkycdetails a, receiver b	");
		qry.append(" WHERE								");
		qry.append("		a.groupid = b.groupId		");
		qry.append(" AND	a.userid  = b.userid		");
		qry.append(" AND	a.nickname = b.nickName		");	
		qry.append(" AND	((b.isSameBank = 'Y' AND a.cdciStatus ='P')		");
		qry.append(" OR		(b.issameBank = 'N' AND a.impsStatus ='P')		");
		qry.append(" OR		(b.isSameBank = 'Y' AND a.cdciStatus ='S' AND a.fiStatus = 'P')		");
		qry.append(" OR		(a.fercoStatus	IS null or a.fercoStatus = 'P')	");
		qry.append(" OR		(a.agestatus	IS null or a.ageStatus	 ='P'))	");
		qry.append(" AND	b.groupId	= ?	");

		if(!"".equals(userId))
			qry.append(" AND	b.userId	= ?	");
		
		if(!"".equals(nickName))
			qry.append(" AND	b.nickName	= ?	");

		params.add(groupId);
		paramTypes.add(0);

		if(!"".equals(userId))
		{
			params.add(userId);
			paramTypes.add(0);
		}

		if(!"".equals(nickName))
		{
			params.add(nickName);
			paramTypes.add(0);
		}

		try
		{
			recordData = repository.getRepositoryItems(qry, params, paramTypes, groupId);			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverKYCPendingList", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
		}

		RGUtil.decryptRowData(recordData, 11);
		
		return recordData;
	}
	
	public ArrayList getReceiverKYCDetails(String groupId, String userId, String nickName)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer qry 				= new StringBuffer();

		qry.append(" SELECT								");
		qry.append("	a.groupId,						");
		qry.append("	a.userId,						");
		qry.append("	a.nickName,						");
		qry.append("	b.isSameBank,					");
		qry.append("	a.cdciStatus,					");
		qry.append("	a.impsStatus,					");
		qry.append("	a.fiStatus,						");
		qry.append("	a.fercoStatus,					");
		qry.append("	a.ageStatus,					");//8
		qry.append("	b.firstName,					");
		qry.append("	b.lastName,						");
		qry.append("	b.accNumber,					");
		qry.append("	b.micr	,						");
		qry.append("	a.keywordStatus,				");
		qry.append("	a.nameMatchPercent,				");
		qry.append("	a.matchedkeyword,				");
		qry.append("	a.nameMismatchStatus,			");
		qry.append("	a.WTRStatus						");
		qry.append(" FROM								");
		qry.append("	receiverkycdetails a, receiver b	");
		qry.append(" WHERE								");
		qry.append("		a.groupid = b.groupId		");
		qry.append(" AND	a.userid  = b.userid		");
		qry.append(" AND	a.nickname = b.nickName		");	
		
		qry.append(" AND	b.groupId	= ?	");
		qry.append(" AND	b.userId	= ?	");
		qry.append(" AND	b.nickName	= ?	");

		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);
		
		params.add(nickName);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(qry, params, paramTypes, groupId);			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverKYCPendingList", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
		}

		RGUtil.decryptRowData(recordData, 11);
		
		return recordData;
	}
	
	public int approveRequestRecipient(ArrayList recvData)
	{
		StringBuffer updQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int updateResult 							= -1;		
		
		updQry.append(" UPDATE 						");
		updQry.append(" 	RequestMoney	 		");
		updQry.append(" SET							");
		updQry.append(" 	Status  	= ? 		");	
		if(!"".equals((String)recvData.get(4)))
		{	
			updQry.append(" 	,nickName  	= ? 		");	
		}
		updQry.append(" WHERE 			 			");
		updQry.append(" 	groupId	    = ? 		");
		
		if("OB".equals((String)recvData.get(0)) || "DE".equals((String)recvData.get(0)))
			updQry.append(" AND senderUserId  	= ?		 ");
		else
			updQry.append(" AND userId  	= ?		 	");
		
		updQry.append(" AND rmId	    = ? 		");
		updQry.append(" AND Status	    = 'P' 		");
		
		param.add((String)recvData.get(3));
		paramTypes.add(0);
		
		if(!"".equals((String)recvData.get(4)))
		{	
			param.add((String)recvData.get(4));
			paramTypes.add(0);
		}
		
		param.add((String)recvData.get(0));
		paramTypes.add(0);
		param.add((String)recvData.get(1));
		paramTypes.add(0);
		param.add((String)recvData.get(2));
		paramTypes.add(0);
		
		try
		{
			updateResult = repository.executeQuery(updQry,param,paramTypes,(String)recvData.get(0));
			Logger.log(" approveRequestRecipient updQry : " + updQry + "\n params " + param + "\n updateResult  : " + updateResult  ,"Receiver.java", "Receiver", null, Logger.INFO, (String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in approveRequestRecipient", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvData.get(0));
			updateResult =-1;
		}
		finally
		{
			updQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return updateResult;
	}
	
	public ArrayList getRequestMoneyRecvDetail(String groupId,String loginId,String rmId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		rmId,		 				");// 0				
		query.append("		groupId,	 				");// 1  
		query.append("		userId, 					");// 2  
		query.append("		nickName,					");// 3
		query.append("		registrationDate, 			");// 4 
		query.append("		recvFirstName,				");// 5 
		query.append("		recvMiddleName,				");// 6
		query.append("		recvLastName,				");// 7   
		query.append("		gender,						");// 8  
		query.append("		dob,						");// 9  
		query.append("		address1,					");// 10
		query.append("		countryCode,				");// 11 
		query.append("		state,						");// 12
		query.append("		city,						");// 13
		query.append("		pinCode,					");// 14
		query.append("		emailId,					");// 15
		query.append("		resPhone,					");// 16
		query.append("		offPhone,					");// 17
		query.append("		recvMobileNo,				");// 18
		query.append("		fax,						");// 19
		query.append("		receiveModeCode,			");// 20
		query.append("		accHolderName,				");// 21
		query.append("		accNumber,					");// 22
		query.append("		accType,					");// 23
		query.append("		micr,						");// 24
		query.append("		bankName,					");// 25
		query.append("		bankBranch,					");// 26
		query.append("		bankCity,					");// 27
		query.append("		bankState,					");// 28
		query.append("		isSameBank,					");// 29
		query.append("		nearestLogisticCity,		");// 30
		query.append("		sendAmount,					");// 31
		query.append("		sendCountryCode,			");// 32
		query.append("		sendCurrencyCode,			");// 33
		query.append("		status,						");// 34
		query.append("		sendFirstName,				");// 35
		query.append("		sendLastName,				");// 36
		query.append("		sendMobileNo,				");// 37 
		query.append("		createdBy,					");// 38
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, createdDate, 100)",groupId) + ",	");	// 39
		query.append("		address2,					");// 40
		query.append("		receiverType,				");// 41
		query.append("		relationship,				");// 42
		query.append("		remarks,					");// 43
		query.append("		currencyCode,				");// 44
		query.append("		loginId	,					");// 45
		query.append("		bankId						");// 46
		query.append(" FROM								");
		query.append("		RequestMoney 				");  
		query.append(" WHERE							");			
		query.append("		groupId	= ?					");	
		
		if("OB".equals(groupId) || "DE".equals(groupId))
			query.append(" AND senderUserId  	= ?		");
		else
			query.append(" AND userId  	= ?		 		");

		query.append(" AND	rmId  	= ?					");	
		query.append(" AND	status  = 'Y'				");	
		query.append(" ORDER BY createdDate DESC		");
																
		params.add(groupId);										
		paramTypes.add(0);																			
		params.add(loginId);
		paramTypes.add(0);
		params.add(rmId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			RGUtil.decryptRowData(result, 5, 6, 7, 9, 10, 18, 21, 22, 37, 22, 43, 35, 36, 40);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRequestMoneyRecvDetail", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getRequestMoneyRecvRejectDetail(String groupId,String loginId,String rmId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");
		query.append("		rmId,		 				");// 0				
		query.append("		groupId,	 				");// 1  
		query.append("		userId, 					");// 2  
		query.append("		nickName,					");// 3
		query.append("		registrationDate, 			");// 4 
		query.append("		recvFirstName,				");// 5 
		query.append("		recvMiddleName,				");// 6
		query.append("		recvLastName,				");// 7   
		query.append("		gender,						");// 8  
		query.append("		dob,						");// 9  
		query.append("		address1,					");// 10
		query.append("		countryCode,				");// 11 
		query.append("		state,						");// 12
		query.append("		city,						");// 13
		query.append("		pinCode,					");// 14
		query.append("		emailId,					");// 15
		query.append("		resPhone,					");// 16
		query.append("		offPhone,					");// 17
		query.append("		recvMobileNo,				");// 18
		query.append("		fax,						");// 19
		query.append("		receiveModeCode,			");// 20
		query.append("		accHolderName,				");// 21
		query.append("		accNumber,					");// 22
		query.append("		accType,					");// 23
		query.append("		micr,						");// 24
		query.append("		bankName,					");// 25
		query.append("		bankBranch,					");// 26
		query.append("		bankCity,					");// 27
		query.append("		bankState,					");// 28
		query.append("		isSameBank,					");// 29
		query.append("		nearestLogisticCity,		");// 30
		query.append("		sendAmount,					");// 31
		query.append("		sendCountryCode,			");// 32
		query.append("		sendCurrencyCode,			");// 33
		query.append("		status,						");// 34
		query.append("		sendFirstName,				");// 35
		query.append("		sendLastName,				");// 36
		query.append("		sendMobileNo,				");// 37 
		query.append("		createdBy,					");// 38
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, createdDate, 100)",groupId) + ",	");	// 39
		query.append("		address2,					");// 40
		query.append("		receiverType,				");// 41
		query.append("		relationship,				");// 42
		query.append("		remarks,					");// 43
		query.append("		currencyCode,				");// 44
		query.append("		loginId						");// 45
		query.append(" FROM								");
		query.append("		RequestMoney 				");  
		query.append(" WHERE							");			
		query.append("		groupId	= ?					");	
		
		if("OB".equals(groupId) || "DE".equals(groupId))
			query.append(" AND senderUserId  	= ?		");
		else
			query.append(" AND userId  	= ?		 		");
		
		query.append(" AND	rmId  	= ?					");	
		query.append(" ORDER BY createdDate DESC		");
																
		params.add(groupId);										
		paramTypes.add(0);																			
		params.add(loginId);
		paramTypes.add(0);
		params.add(rmId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			RGUtil.decryptRowData(result, 5, 6, 7, 9, 10, 18, 21, 22, 37, 22, 43, 35, 36, 40);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRequestMoneyRecvRejectDetail", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getVerifiedReceiverListDetails(String groupId, String userId)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer qry 				= new StringBuffer();

		qry.append(" SELECT								");
		qry.append("	a.groupId,						");
		qry.append("	a.userId,						");
		qry.append("	a.nickName,						");
		qry.append("	b.isSameBank,					");
		qry.append("	a.cdciStatus,					");
		qry.append("	a.impsStatus,					");
		qry.append("	a.fiStatus,						");
		qry.append("	a.fercoStatus,					");
		qry.append("	a.ageStatus,					");//8
		qry.append("	b.firstName,					");
		qry.append("	b.lastName,						");
		qry.append("	b.accNumber,					");
		qry.append("	b.micr,							");
		qry.append("	b.updatedDate					");//13
		qry.append(" FROM								");
		qry.append("	receiverkycdetails a, receiver b	");
		qry.append(" WHERE								");
		qry.append("		a.groupid = b.groupId		");
		qry.append(" AND	a.userid  = b.userid		");
		qry.append(" AND	a.nickname = b.nickName		");	
		
		qry.append(" AND	b.groupId	= ?	");
		qry.append(" AND	b.userId	= ?	");
		qry.append(" AND	b.status	= 'V'	");
		
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			qry.append(" AND	b.updateddate > trunc(SYSDATE - 15)				");
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
		    qry.append(" AND b.updateddate > DATE_TRUNC('day', CURRENT_DATE - INTERVAL '15 days') ");
		}
		else {
		    qry.append(" AND b.updatedDate > DATEADD(DAY, -15, GETDATE()) ");
		}
		
		params.add(groupId);
		paramTypes.add(0);

		params.add(userId);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(qry, params, paramTypes, groupId);			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getVerifiedReceiverListDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
		}

		RGUtil.decryptRowData(recordData, 9,10,11);
		
		return recordData;
	}
	
	public ArrayList getReceiverDetailsForVianex(ArrayList receiverInfo)
	{     
		ArrayList<Object> params		= new ArrayList<>();
		ArrayList<Integer> paramTypes	= new ArrayList<>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			selectQry.append(" SELECT					"); 
			selectQry.append("  	a.groupId,			"); // 0 
			selectQry.append("  	a.userId,				");	// 1 
			selectQry.append("  	a.loginId,			");	// 2 
			selectQry.append("  	a.nickName,			");	// 3 
			selectQry.append("  	a.roleId,				");	// 4 
			selectQry.append("  	a.registrationDate,	");// 5 
			selectQry.append("  	a.firstName,			");	// 6 
			selectQry.append("  	a.middleName,			");	// 7 
			selectQry.append("  	a.lastName,			");	// 8 
			selectQry.append("  	a.gender,				");	// 9 
			selectQry.append("  	a.dob, 				");	// 10
			selectQry.append("  	a.address1,			");	// 11
			selectQry.append("  	a.countryCode,		");	// 12
			selectQry.append("  	a.state,				");	// 13
			selectQry.append("  	a.city,				");	// 14
			selectQry.append("  	a.pinCode,			");	// 15
			selectQry.append("  	a.emailId,			");	// 16
			selectQry.append("  	a.resPhone,			");	// 17
			selectQry.append("  	a.offPhone,			");	// 18
			selectQry.append("  	a.mobile,				");	// 19
			selectQry.append("  	a.fax,				");	// 20
			selectQry.append("  	a.receiveModeCode,	");	// 21
			selectQry.append("  	a.accHolderName,		");	// 22
			selectQry.append("  	a.accNumber,			");	// 23
			selectQry.append("  	a.accType,			");	// 24
			selectQry.append("  	a.micr,				");	// 25
			selectQry.append("  	a.bankName,			");	// 26
			selectQry.append("  	a.bankBranch,			");	// 27
			selectQry.append("  	a.bankCity,			");	// 28
			selectQry.append("  	a.bankState,			");	// 29
			selectQry.append("  	a.isSameBank,			");	// 30
			selectQry.append("  	a.nearestLogisticCity,");	// 31
			selectQry.append("  	a.uniqueIdentifierType,	");	// 32
			selectQry.append("  	a.uniqueIdentifierValue,	");	// 33
			selectQry.append("  	a.relationship,		");	// 34
			selectQry.append("  	a.field1,				");	// 35
			selectQry.append("  	a.field2,				");	// 36
			selectQry.append("  	a.purpose,			");	// 37
			selectQry.append("  	a.receiverType,		");	// 38
			selectQry.append("  	a.status,				");	// 39
			selectQry.append("		b.recvNickname,		");	// 40
			selectQry.append("		a.schemeCode,		");	// 41
			selectQry.append("		a.isSameBank,		");	// 42
			selectQry.append("		a.address2,			");	// 43
			selectQry.append("		c.country,				");	// 44
			selectQry.append("		b.isInstantTransfer	,	");	// 45
			selectQry.append("		a.recvCountryCode,		");	// 46
			selectQry.append("		a.occupation,			");	// 47
			selectQry.append("		a.otpStatus	,		");	// 48
			selectQry.append("		d.docName,			");	// 49
			selectQry.append("		e.occupationName,	");	// 50
			selectQry.append("		a.currencyCode,	");	// 51
			selectQry.append("		f.receiveModeDesc,	");	// 52
			selectQry.append("		a.recvRefNo			");	// 53
			selectQry.append(" FROM						");
			selectQry.append("  	Receiver a			");			
			selectQry.append("			LEFT JOIN (SELECT DISTINCT recvUserId, groupId,recvNickName, recvroleid, isInstantTransfer ");
			selectQry.append("			FROM  VerifiedSenderReceiver) b ON a.userid = b.recvUserId 				");
			selectQry.append("			AND a.groupid = b.groupId AND a.nickname = b.recvNickName				");
			selectQry.append("			AND a.roleid = b.recvRoleId LEFT JOIN DocumentMaster d on d.docType = a.uniqueIdentifierType ");
			selectQry.append("			LEFT JOIN Occupation e ON e.occId = a.occupation 						");
			selectQry.append("			LEFT JOIN ReceiveMode f ON f.receiveModeCode = a.receiveModeCode ,						");
			selectQry.append(" 		Country c				");
			selectQry.append(" WHERE						");
			selectQry.append("  	a.groupId = ?			");
			selectQry.append("  AND	a.userId 	= ?			");
			selectQry.append("  AND	a.recvCountryCode 	= c.countryCode		");
			selectQry.append("  AND	a.nickName = ?		");	
			selectQry.append("  AND	a.recvRefNo 	= ?			"); //  receiver uid from vianex 

			params.add(((String)receiverInfo.get(0)).toUpperCase()); // 0  groupId
			paramTypes.add(0);
			params.add((String)receiverInfo.get(1)); // 1  ,userId
			paramTypes.add(0);
			params.add(((String)receiverInfo.get(2)).toUpperCase());// 3  ,nickName		
			paramTypes.add(0);
			params.add((String)receiverInfo.get(3)); // 3 , search field contains receiver uid from vianex which is stored in nearestLogisticCity field in DB
			paramTypes.add(0);
			 
			selectQry.append("ORDER BY a.registrationDate desc");
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)receiverInfo.get(0));
				
				RGUtil.decryptRowData(result, 6, 7, 8, 10, 11, 16, 19, 23 , 22, 43);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getReceiverDetails" + selectQry + "  params : " + params, "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)receiverInfo.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)receiverInfo.get(0));
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		
		return result;
	}
	
	public ArrayList getReceiverCoolingDetails(ArrayList receiverInfo)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT							");					
		query.append("		registrationDate			");//0	
		query.append(" FROM								");  
		query.append("		Receiver	 				");  
		query.append(" WHERE							");		
		query.append("	 	 userId   = ?				");
		query.append("	AND  nickName = ?				");
				
		if ("ORACLE".equals(SQLRepository.getDatabaseType((String) receiverInfo.get(0)))) {
			query.append("	AND registrationDate < (sysdate -?/24)		");
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String) receiverInfo.get(0)))) {
		    query.append(" AND registrationDate < (CURRENT_TIMESTAMP - (? * INTERVAL '1 hour')) ");
		}
		else {
		    query.append(" AND registrationDate < DATEADD(hh, -?, GETDATE()) ");
		}

		params.add((String)receiverInfo.get(1));
		paramTypes.add(0);
		params.add((String)receiverInfo.get(2));
		paramTypes.add(0);
		params.add(Integer.parseInt((String)receiverInfo.get(3)));
		paramTypes.add(1);
		
		try
		{
			recordData = repository.getRepositoryItems(query, params, paramTypes, (String)receiverInfo.get(0));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReceiverKYCPendingList", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)receiverInfo.get(0));
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
		}
		
		return recordData;
	}
	
	public int updateReceiverKYCForKia(ArrayList<String> userData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQuery			= new StringBuffer();
		int result						= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)userData.get(0));
		
		updQuery.append(" UPDATE ReceiverKYCDetails SET	");
		updQuery.append(" 	isKiaKycDone		= ? ,	");
		updQuery.append(" 	kiaResult			= ? ,	");
		updQuery.append(" 	kiaExecutionDate	= " + currentdatetime );
		updQuery.append(" WHERE							");
		updQuery.append("		groupId	= ?				");
		updQuery.append(" AND	userId	= ?				");
		updQuery.append(" AND	nickname = ?				");
				
		params.add((String)userData.get(2));
		paramTypes.add(0);
		params.add((String)userData.get(3));
		paramTypes.add(0);
		
		params.add((String)userData.get(0));
		paramTypes.add(0);
		params.add((String)userData.get(1));
		paramTypes.add(0);
		params.add((String)userData.get(4));
		paramTypes.add(0);
		
		try 
		{
			result = repository.executeQuery(updQuery, params, paramTypes,(String)userData.get(0));
			
			Logger.log(" Update updateReceiverKYCForKia updQuery : " + updQuery + "\n params : " + params + "\n result : " + result, "RGUser.java", "RGUser", null, Logger.INFO);			
		}
		catch(Throwable t) 
		{
			Logger.log("Exception in updateReceiverKYCForKia ", "RGUser.java", "RGUser", t, Logger.CRITICAL);
		}
		
		return result;
	}
	

	public ArrayList getDuplicateReceiverHistory(ArrayList receiverInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			selectQry.append(" SELECT				"); 
			selectQry.append("  	bankName	    "); // 0 
			selectQry.append(" FROM					");
			selectQry.append("  	ReceiverHistory ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId = ?		");
			selectQry.append(" AND 	userId = ?		");		
			selectQry.append(" AND 	bankName = ?    ");
			selectQry.append(" AND	accNumber = ?	");
			
			if(null != (String)receiverInfo.get(4) && !"".equals((String)receiverInfo.get(4)))
			{
				selectQry.append(" AND	nickName <> ?	");				
			}
			
			selectQry.append(" AND  status not in ('F','R') "); //failed or rejected
			
			params.add(((String)receiverInfo.get(0)).toUpperCase()); // 0  groupId
			paramTypes.add(0);
			params.add((String)receiverInfo.get(1)); // 1  ,userId
			paramTypes.add(0);
			
			params.add(((String)receiverInfo.get(2)).toUpperCase()); // 2  ,bankName					
			paramTypes.add(0);
			
			params.add(encDec.encryptE((String)receiverInfo.get(3)));// 3  ,accNumber		
			paramTypes.add(0);
			
			if(null != (String)receiverInfo.get(4) && !"".equals((String)receiverInfo.get(4)))
			{
				params.add((String)receiverInfo.get(4));// 4 ,nickName		
				paramTypes.add(0);
			}
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,((String)receiverInfo.get(0)).toUpperCase());
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getDuplicateReceiver", "Receiver.java", "Receiver", t, Logger.CRITICAL, ((String)receiverInfo.get(0)).toUpperCase());
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getDuplicateReceiver", "Receiver.java", "Receiver", t, Logger.CRITICAL, ((String)receiverInfo.get(0)).toUpperCase());
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getRequestMoneyNotiDetail(String groupId,String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	

		query.append(" SELECT							");
		query.append("		loginId,		 			");// 0	
		query.append("		recvFirstName,				");// 1
		query.append("		recvLastName,				");// 2 
		query.append("		nickname	,				");// 3 
		query.append("		registrationDate,			");// 4 
		query.append("		rmId						");// 5
		query.append(" FROM								");
		query.append("		RequestMoney 				");  
		query.append(" WHERE							");			
		query.append("		groupId	= ?					");					
		query.append(" AND	userId  = ?					");	
		query.append(" AND	status  = 'P'				");	
		query.append(" ORDER BY createdDate DESC		");
																
		params.add(groupId);										
		paramTypes.add(0);																			
		params.add(userId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			RGUtil.decryptRowData(result, 1, 2);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRequestMoneyNotiDetail", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int deleteWiseReceiverFromDB(String groupId, String userId, String wiseReceiverId) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer selectQry = new StringBuffer();
		ArrayList result = new ArrayList();

		try {
			selectQry.append(" SELECT						");
			selectQry.append("  	a.groupId,				"); // 0
			selectQry.append("  	a.userId,				"); // 1
			selectQry.append("  	a.loginId,				"); // 2
			selectQry.append("  	a.nickName,				"); // 3
			selectQry.append("		a.wisereceiverid		"); // 4
			selectQry.append(" FROM							");
			selectQry.append("  	Receiver a				");
			selectQry.append(" WHERE						");
			selectQry.append("  	a.groupId 		 = ?	");
			selectQry.append("  AND	a.userId 		 = ?	");
			selectQry.append("  AND	a.wisereceiverid = ? 	");

			params.add(groupId.toUpperCase()); // 0 groupId
			paramTypes.add(0);
			params.add(userId); // 1 userId
			paramTypes.add(0);
			params.add(wiseReceiverId); // 2 wiseReceiverId
			paramTypes.add(0);

			try {
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				if (result != null && !result.isEmpty()) {
					String[] temp = (String[]) result.get(0);
					String nickName = temp[3] == null ? "" : temp[3];
					return deleteReceiverData(groupId, userId, nickName);
				}
			} catch (Throwable t) {
				Logger.log("Error in deleteWiseReceiverFromDB" + selectQry + "  params : " + params, "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in deleteWiseReceiverFromDB", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		return 0;
	}
	
	public ArrayList getRecvUploadDocumentDetails(String groupId,String userId,String isActive,String recvNickName)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		
		query.append("   SELECT						"); 
		query.append("  	a.groupId,      		"); //0 
		query.append("  	a.sendUserId,       		"); //1
		query.append("  	a.recvloginId,      		"); //2
		query.append("  	a.docType,      		"); //3
		query.append("  	a.recordStatus,      	"); //4
		query.append("  	a.createdBy,    		"); //5
		query.append("  	a.createdDate,  		"); //6
		query.append("  	a.fileName, 			"); //7
		query.append("  	a.uploadDate,			"); //8
		query.append("  	a.uploadedBy,			"); //9
		query.append(" 		a.archiveFlag,	    	"); //10
		query.append(" 		a.compressFlag,	    	"); //11
		query.append(" 		'', 					"); //12 c.loginId
		query.append(" 		'',						"); //13 c.loginId
		query.append(" 		a.rrduId,				"); //14
		query.append(" 		d.docName,				"); //15
		query.append(" 		a.docIdNumber,			"); //16
		query.append(" 		CONVERT(date, a.EXPIRYDATE) as 'EXPIRYDATE',		"); //17
		query.append(" 		CONVERT(date, a.issueDate) as 'issueDate',			"); //18
		query.append(" 		cy.country,				"); //19 idDocOrigin
		query.append(" 		'' ,					"); //20 a.isexpired
		query.append(" 		''	,					"); //21 a.typeOfDocument
		query.append(" 		a.orderid	,			"); //22
		query.append(" 		a.isActive	 			"); //23
		query.append("   FROM						"); 
		query.append("  	ReceiverRiskDocUploadDetails	a,	"); 
		query.append("  	UserMaster	c, 				");
		query.append("  	DocumentMaster	d 	,		");
		query.append("  	Country cy					");
		query.append("   WHERE							"); 
		query.append("      	a.groupId = c.groupId	"); 
		query.append("   AND   	a.sendUserId = c.userId		");
		query.append("   AND   	a.docType = d.docType	");
		query.append(" 	AND		a.idDocOrigin =cy.countryCode				");
		query.append("   AND   	a.groupId = ?		"); 
		query.append("   AND	a.sendUserId  = ?		");
	
		if(isActive != null && !"".equals(isActive))
			query.append("  AND  	a.isActive = ?			");
		
		if(recvNickName != null && !"".equals(recvNickName))
			query.append("  AND  	a.recvNickName = ?			");
			
		query.append("   ORDER BY a.uploadDate DESC	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		
		if(!"".equals(isActive)) {
			params.add(isActive);
			paramTypes.add(0);
		}
	
		if(!"".equals(recvNickName)) {
			params.add(recvNickName);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvUploadDocumentDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getSenderReceiverTypeDetails(ArrayList receiverInfo)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT							");					
		query.append("		a.receiverType,				");//0	
		query.append("		b.customerType				");//1	
		query.append(" FROM								");  
		query.append("		Receiver a,	 				"); 
		query.append("		Sender b	 				");
		query.append(" WHERE							");		
		query.append("	  	a.groupId = b.groupId		");
		query.append("	AND  a.userId = b.userId		");
		query.append("	AND  a.groupId = ?				");
		query.append("	AND	 a.userId   = ?				");
		query.append("	AND  a.nickName = ?				");
		
		params.add((String)receiverInfo.get(0));
		paramTypes.add(0);
		params.add((String)receiverInfo.get(1));
		paramTypes.add(0);
		params.add((String)receiverInfo.get(2));
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(query, params, paramTypes, (String)receiverInfo.get(0));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSenderReceiverTypeDetails", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)receiverInfo.get(0));
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
		}
		
		return recordData;
	}
	
	
	public ArrayList getGroupExpressPowerModeDtls(ArrayList receiverInfo)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT							");					
		query.append("		isExpressEnabled,			");//0	
		query.append("		isPowerEnabled				");//1	
		query.append(" FROM								");  
		query.append("		groupExpressPowerModeDtls 	"); 
		query.append(" WHERE							");		
		query.append("		  groupId 		= ?			");
		query.append("	AND	 remitterType   = ?			");
		query.append("	AND  receiverType 	= ?			");
		query.append("	AND  isActive 	= 'Y'			");
		
		params.add((String)receiverInfo.get(0));
		paramTypes.add(0);
		params.add((String)receiverInfo.get(1));
		paramTypes.add(0);
		params.add((String)receiverInfo.get(2));
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(query, params, paramTypes, (String)receiverInfo.get(0));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupExpressPowerModeDtls", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)receiverInfo.get(0));
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
		}
		
		return recordData;
	}
	
	public int modifyReceiver(ArrayList recvData)
	{
		StringBuffer updQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int updateResult 							= -1;		

		updQry.append(" UPDATE 						");
		updQry.append(" 	Receiver	 			");
		updQry.append(" SET							");

		if(!"".equals((String)recvData.get(4) == null ? "" : (String)recvData.get(4)))
			updQry.append(" 	purpose = ?			");	

		if(!"".equals((String)recvData.get(3) == null ? "" : (String)recvData.get(3)))
		{
			if(!"".equals((String)recvData.get(4) == null ? "" : (String)recvData.get(4)))
				updQry.append(" 	,				");	

			updQry.append(" 	relationship = ?	");	
		}

		updQry.append(" WHERE 			 			");
		updQry.append("		groupId	    = ? 		");
		updQry.append(" AND	userId		= ?			");
		updQry.append(" AND	nickName  	= ? 		");
		
		if(!"".equals((String)recvData.get(4) == null ? "" : (String)recvData.get(4)))
		{
			param.add((String)recvData.get(4));
			paramTypes.add(0);
		}

		if(!"".equals((String)recvData.get(3) == null ? "" : (String)recvData.get(3)))
		{
			param.add((String)recvData.get(3));
			paramTypes.add(0);
		}

		param.add((String)recvData.get(0));
		paramTypes.add(0);
		param.add((String)recvData.get(1));
		paramTypes.add(0);
		param.add((String)recvData.get(2));
		paramTypes.add(0);		
		
		try
		{
			updateResult = repository.executeQuery(updQry,param,paramTypes,(String)recvData.get(0));
			//Logger.log(" modifyReceiver updQry : " + updQry + "\n params " + param + "\n updateResult  : " + updateResult  ,"Receiver.java", "Receiver", null, Logger.INFO, (String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error is modifyReceiver", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvData.get(0));
			updateResult =-1;
		}
		finally
		{
			updQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return updateResult;
	}

	public int modifyReceiverNpci(ArrayList recvData)
	{
		StringBuffer updQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int updateResult 							= -1;		
	
		updQry.append(" UPDATE 						");
		updQry.append(" 	Receiver	 			");
		updQry.append(" SET							");
		updQry.append(" 	firstName = ?,			");	
		updQry.append(" 	middleName = ?,			");	
		updQry.append(" 	lastName = ?,			");	
		updQry.append(" 	FIELD2 = ?				");	
		updQry.append(" WHERE 			 			");
		updQry.append("		groupId	    = ? 		");
		updQry.append(" AND	userId		= ?			");
		updQry.append(" AND	nickName  	= ? 		");
		
		param.add((String)recvData.get(3));
		paramTypes.add(0);
		param.add((String)recvData.get(4));
		paramTypes.add(0);
		param.add((String)recvData.get(5));
		paramTypes.add(0);
		param.add((String)recvData.get(6));
		paramTypes.add(0);
		param.add((String)recvData.get(0));
		paramTypes.add(0);
		param.add((String)recvData.get(1));
		paramTypes.add(0);
		param.add((String)recvData.get(2));
		paramTypes.add(0);		
		
		try
		{
			updateResult = repository.executeQuery(updQry,param,paramTypes,(String)recvData.get(0));
			Logger.log(" modifyReceiver updQry : " + updQry + "\n params " + param + "\n updateResult  : " + updateResult  ,"transactionAction.jsp", "transactionAction", null, Logger.INFO, (String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error is modifyReceiver", "transactionAction.jsp", "transactionAction", t, Logger.CRITICAL, (String)recvData.get(0));
			updateResult =-1;
		}
		finally
		{
			updQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return updateResult;
	}
	
	public int addReceiverReqMoneyV1(ReceiverDataObj receiverDataObj , ArrayList list)
	{ 
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();		
		StringBuffer insQry								= new StringBuffer();
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		int insertResult								= -1;	
		String userId 									= "";
		String currentdatetime = SQLRepository.getCurrentDatetime(receiverDataObj.getGroupIdRecv());

		Logger.log("receiverDataObj:"+receiverDataObj.toString(), "addReceiverAction.jsp", "addReceiverAction", null, Logger.INFO, receiverDataObj.getGroupIdRecv());
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();				
			
			insQry = new StringBuffer();
			insQry.append(" INSERT INTO RequestMoney ");  	
			insQry.append("	(groupId			"); // 0
			insQry.append("	,loginId			"); // 1
			insQry.append("	,nickName			"); // 2
			insQry.append("	,registrationDate	"); 
			insQry.append("	,recvFirstName		"); // 3
			insQry.append("	,recvMiddleName		"); // 4
			insQry.append("	,recvLastName		"); // 5
			insQry.append("	,gender				"); // 6
			insQry.append("	,dob				"); // 7
			insQry.append("	,address1			"); // 8
			insQry.append("	,countryCode		"); // 9
			insQry.append("	,state				"); // 10
			insQry.append("	,city				"); // 11
			insQry.append("	,pinCode			"); // 12
			insQry.append("	,emailId			"); // 13
			insQry.append("	,resPhone			"); // 14
			insQry.append("	,offPhone			"); // 15
			insQry.append("	,recvMobileNo		"); // 16
			insQry.append("	,fax				"); // 17
			insQry.append("	,receiveModeCode	"); // 18
			insQry.append("	,accHolderName		"); // 19
			insQry.append("	,accNumber			"); // 20
			insQry.append("	,accType			"); // 21
			insQry.append("	,micr				"); // 22
			insQry.append("	,bankName			"); // 23
			insQry.append("	,bankBranch			"); // 24
			insQry.append("	,bankCity			"); // 25
			insQry.append("	,bankState			"); // 26
			insQry.append("	,isSameBank			"); // 27
			insQry.append("	,nearestLogisticCity"); // 28
			insQry.append("	,sendAmount			"); // 29
			insQry.append("	,sendCountryCode 	"); // 30
			insQry.append("	,sendCurrencyCode 	"); // 31
			insQry.append("	,status 			"); // 32
			insQry.append("	,sendFirstName 		"); // 33
			insQry.append("	,sendLastName 		"); // 34
			insQry.append("	,sendMobileNo 		"); // 35
			insQry.append("	,createdBy 			"); // 36
			insQry.append("	,createdUlId 		"); // 37
			insQry.append("	,createdDate 		"); 
			insQry.append("	,remarks	 		"); // 38
			insQry.append("	,uniqueIdentifierType	"); // 39
			insQry.append("	,uniqueIdentifierValue	"); // 40
			insQry.append("	,relationship	 	");// 41
			insQry.append("	,receiverType	 	");// 42
			insQry.append("	,senderLoginid	 	");// 43
			insQry.append("	,userid	 			");// 44
			insQry.append("	,address2	 		");// 45
			insQry.append("	,currencyCode	 	");// 46
			insQry.append("	,requesterUserId	");// 47
			insQry.append("	, sendNestedKey 	");// 48
			insQry.append("	, sendSalutation 	");// 49
			insQry.append("	, sendDob 			");// 50
			insQry.append("	, sendGender 		");// 51
			insQry.append("	, sendNationality 	");// 52
			insQry.append("	, sendCompanyName 	");// 53
			insQry.append("	, sendCompanyIncorporationDate ");//54
			insQry.append("	, sendBusinessType 	");//55
			insQry.append("	, sendIndustry 		");//56
			insQry.append("	, sendWebsite 		");//57
			insQry.append("	, sendEmailId 		");//58
			insQry.append("	, sendAltPhone 		");//59
			insQry.append("	, sendFax 			");//60
			insQry.append("	, sendAddress1 		");//61
			insQry.append("	, sendAddress2 		");//62
			insQry.append("	, sendCity 			");//63
			insQry.append("	, sendState 		");//64
			insQry.append("	, sendZipCode 		");//65
			insQry.append("	, recvCompanyName	");//66
			insQry.append("	, recvCompanyIncorporationDate ");//67
			insQry.append("	, recvBusinessType  ");//68
			insQry.append("	, recvIndustry 		");//69
			insQry.append("	, recvWebsite 		");//70
			insQry.append("	, recvBankBranch 	");//71
			insQry.append("	, recvBankCity 		");//72
			insQry.append("	, recvBankState 	");//73
			insQry.append("	, txnCurrencyCode 	");//74
			insQry.append("	, txnPurpose 		");//75
			insQry.append("	, txnPurposeCode 	");//76
			insQry.append("	, invoiceNumber 	");//77
			insQry.append("	, invoiceDate 		");//78
			insQry.append("	, dueDate 			");//79
			insQry.append("	, invoiceCurrency 	");//80
			insQry.append("	, invoiceAmount 	");//81
			insQry.append("	, description 		");//82
			insQry.append("	, senderUserId 		");//83
			insQry.append("	, requestType 		");//84
			insQry.append("	, bankId 			");//85
			insQry.append("	 )	"); // 
			insQry.append("     VALUES	"); 
			insQry.append("    ( ?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?,?,	");	
			insQry.append("		 ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,  ?,?,?,?,?,?,?,?,?," + currentdatetime + 
					",?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)	");	

			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();

			params.add(receiverDataObj.getGroupIdRecv()); // 0  groupId
			paramTypes.add(0);
			params.add(receiverDataObj.getLoginId()); // 1  ,loginIdRecv	
			paramTypes.add(0);														
			params.add(receiverDataObj.getNickName());// 2  ,nickName						              
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDataObj.getFirstName().toUpperCase())); // 3   
			paramTypes.add(0);      
			params.add(encDec.encryptE(receiverDataObj.getMiddleName().toUpperCase())); // 4 	           
			paramTypes.add(0);															      
			params.add(encDec.encryptE(receiverDataObj.getLastName().toUpperCase())); // 5             
			paramTypes.add(0);																              
			params.add(receiverDataObj.getGender());// 6
			paramTypes.add(0);														      
			params.add(encDec.encryptE(receiverDataObj.getDob()));// 7 
			paramTypes.add(0);														               
			params.add(encDec.encryptE(receiverDataObj.getAddress1()));  // 8        
			paramTypes.add(0);													          
			params.add(receiverDataObj.getCountryCode());// 9 ,countryCode		              
			paramTypes.add(0);													          
			params.add(receiverDataObj.getState()); // 10 ,state				  
			paramTypes.add(0);													  
			params.add(receiverDataObj.getCity()); // 11 ,city						    
			paramTypes.add(0);													          
			params.add(receiverDataObj.getPincode()); // 12 ,pinCode			          
			paramTypes.add(0);													          
			params.add(receiverDataObj.getEmailId()); // 13 ,emailId			          
			paramTypes.add(0);													          
			params.add(receiverDataObj.getResPhone()); // 14 ,resPhone			          
			paramTypes.add(0);												          
			params.add(receiverDataObj.getOffPhone());// 15 ,offPhone			          
			paramTypes.add(0);													       
			params.add(encDec.encryptE(receiverDataObj.getMobile()));// 16 
			paramTypes.add(0);															                              
			params.add(receiverDataObj.getFax()); // 17 ,fax	
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiveModeCode());// 18 ,receiveModeCode
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDataObj.getFirstName() + " " + receiverDataObj.getLastName()));// 19 ,accHolderName	
			paramTypes.add(0);
			params.add(encDec.encryptE(receiverDataObj.getAccNumber())); // 20 ,accNumber	
			paramTypes.add(0);		
			params.add(receiverDataObj.getAccType());// 21 ,accType	
			paramTypes.add(0);
			params.add(receiverDataObj.getMicr());	// 22,micr	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankName());  // 23 ,bankName	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankBranch()); // 24 ,bankBranch	
			paramTypes.add(0);		
			params.add(receiverDataObj.getBankCity());// 25 ,bankCity	
			paramTypes.add(0);
			params.add(receiverDataObj.getBankState());// 26 ,bankState	
			paramTypes.add(0);
			params.add(receiverDataObj.getIsPartnerBank());// 27 ,isSameBank	
			paramTypes.add(0);
			params.add(receiverDataObj.getNearestLogisticCity());// 28  ,nearestLogisticCity	
			paramTypes.add(0);
			params.add((String)list.get(0));// 29  ,sendAmount	
			paramTypes.add(0);
			params.add((String)list.get(1));// 30  ,sendCountryCode	
			paramTypes.add(0);
			params.add((String)list.get(2));// 31  ,sendCurrencyCode	
			paramTypes.add(0);
			params.add((String)list.get(3));// 32  ,status	
			paramTypes.add(0);
			params.add(encDec.encryptE(((String)list.get(4)).toUpperCase()));// 33 
			paramTypes.add(0);
			params.add(encDec.encryptE(((String)list.get(5)).toUpperCase()));// 34 
			paramTypes.add(0);
			params.add(encDec.encryptE((String)list.get(6)));// 35
			paramTypes.add(0);
			params.add("-7"); // 36 ,createdBy					                    
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)); // 37 micr                     
			paramTypes.add(0);
			params.add(receiverDataObj.getRemark()); // 38                  
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierType());// 39  ,uniqueIdentifierType	
			paramTypes.add(0);
			params.add(receiverDataObj.getUniqueIdentifierValue());// 40  ,uniqueIdentifierValue	
			paramTypes.add(0);
			params.add((String)list.get(7)); //relationship	41                   
			paramTypes.add(0);
			params.add(receiverDataObj.getReceiverType());// 42  ,uniqueIdentifierValue	
			paramTypes.add(0);
			params.add((String)list.get(8)); // 43              
			paramTypes.add(0);
			params.add((String)list.get(45)); //userid  44              
			paramTypes.add(0);
			params.add(receiverDataObj.getAddress2());// 45
			paramTypes.add(0);
			params.add(receiverDataObj.getCurrencyCode());// 46
			paramTypes.add(0);
			params.add((String)list.get(45)); //userid  47       
			paramTypes.add(0);
			params.add((String)list.get(9)); // 48       
			paramTypes.add(0);
			params.add((String)list.get(10)); //  49               
			paramTypes.add(0);
			params.add((String)list.get(11)); //50               
			paramTypes.add(0);
			params.add((String)list.get(12));// 51                   
			paramTypes.add(0);
			params.add((String)list.get(13));//52              
			paramTypes.add(0);
			params.add((String)list.get(14));//53                 
			paramTypes.add(0);
			params.add((String)list.get(15));//54              
			paramTypes.add(0);                 
			params.add((String)list.get(16));//55
			paramTypes.add(0);                
			params.add((String)list.get(17));//56
			paramTypes.add(0);                 
			params.add((String)list.get(18));//57
			paramTypes.add(0);                 
			params.add((String)list.get(19));//58
			paramTypes.add(0);                 
			params.add((String)list.get(22));//59
			paramTypes.add(0);                 
			params.add((String)list.get(23));//60
			paramTypes.add(0);                 
			params.add((String)list.get(24));//61
			paramTypes.add(0);                 
			params.add((String)list.get(25));//62
			paramTypes.add(0);                 
			params.add((String)list.get(26));//63
			paramTypes.add(0);                
			params.add((String)list.get(28));//64
			paramTypes.add(0);               
			params.add((String)list.get(30));//65
			paramTypes.add(0);                 
			params.add((String)list.get(34));//66
			paramTypes.add(0);                 
			params.add((String)list.get(35));//67
			paramTypes.add(0);                 
			params.add((String)list.get(36));//68
			paramTypes.add(0);                 
			params.add((String)list.get(37));//69
			paramTypes.add(0);                 
			params.add((String)list.get(38));//70
			paramTypes.add(0);                 
			params.add((String)list.get(39));//71
			paramTypes.add(0);                 
			params.add((String)list.get(40));//72
			paramTypes.add(0);                 
			params.add((String)list.get(41));//73
			paramTypes.add(0);                 
			params.add((String)list.get(42));//74
			paramTypes.add(0);
			params.add((String)list.get(43));//75
			paramTypes.add(0);
			params.add((String)list.get(44));//76
			paramTypes.add(0);
			params.add((String)list.get(46));//77
			paramTypes.add(0);
			params.add((String)list.get(47));//78
			paramTypes.add(0);
			params.add((String)list.get(48));//79
			paramTypes.add(0);
			params.add((String)list.get(49));//80
			paramTypes.add(0);
			params.add((String)list.get(50));//81
			paramTypes.add(0);
			params.add((String)list.get(51));//82
			paramTypes.add(0);
			params.add((String)list.get(52));//83
			paramTypes.add(0);
			params.add((String)list.get(53));//84
			paramTypes.add(0);
			params.add(receiverDataObj.getBankId());//85
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
		
			//Logger.log("Error in addReceiver step 1", "Receiver.java", "addReceiverAction", null, Logger.INFO);
			
			try 
			{
				//Logger.log("In addReceiver step 2 quries :" + quries + "\n paramsList = " + paramsList, "Receiver.java", "addReceiverAction", null, Logger.INFO);	
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes,receiverDataObj.getGroupIdRecv());

				//insertResult = repository.executeBatch(quries, paramsList, paramTypesList,receiverDataObj.getGroupIdRecv());
				//insertResult = repository.executeQuery(insQry, params, paramTypes,receiverDataObj.getGroupIdRecv());

				/*if((receiverDataObj.getRoleIdRecv()).equals("3") )  // 4 roleIdRecv equals 3 
				{
					if(insertResult >= 0)
					{	
						//Send Receiver Addition Mail
						EventHandler eh = new EventHandler();
						eh.setGroupId(receiverDataObj.getGroupId());
						eh.setUserId(receiverDataObj.getUserId());
						eh.setLoginId(receiverDataObj.getLoginId());
						eh.setRecvNickName(receiverDataObj.getNickName());
						eh.setEventName(Constants.RECEIVERADD_MAIL);
						//eh.setSubject("Receiver Added");
						eh.raiseEvent();
						
						//Send Registration SMS
						eh.setEventName(Constants.RECEIVERADD_SMS);
						eh.raiseEvent();
					}	
				}*/
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addReceiver catch 1", "API_Receiver.java", "API_Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupIdRecv());
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addReceiver", "API_Receiver.java", "API_Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupIdRecv());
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
	
	public ArrayList getRequesterRequestMoneyPayableList(String groupId,String userId,String statusFlag)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append(" SELECT							");
		query.append("		senderuserid,		 		");// 0				
		query.append("		sendamount,	 				");// 1  
		query.append("		sendCountryCode, 			");// 2  
		query.append("		sendCurrencyCode,			");// 3
		query.append("		sendFirstName, 				");// 4 
		query.append("		sendLastName,				");// 5 
		query.append("		sendMobileNo,				");// 6
		query.append("		sendCompanyName,			");// 7   
		query.append("		sendBusinessType,			");// 8  
		query.append("		sendEmailId,				");// 9  
		query.append("		sendAddress1,				");// 10
		query.append("		sendAddress2,				");// 11 
		query.append("		sendCity,					");// 12
		query.append("		sendState,					");// 13
		query.append("		sendZipCode,				");// 14
		query.append("		invoiceNumber,				");// 15
		query.append("		invoiceCurrency,			");// 16
		query.append("		invoiceDate,				");// 17
		query.append("		invoiceAmount,				");// 18
		query.append("		rmId,						");// 19
		query.append("		accHolderName,				");// 20
		query.append("		accNumber,					");// 21
		query.append("		bankBranch,					");// 22
		query.append("		recvBankCity,				");// 23
		query.append("		micr,						");// 24
		query.append("		bankName,					");// 25
		query.append("		bankState,					");// 26
		query.append("		txnPurposeCode,				");// 27
		query.append("		txnPurpose,					");// 28
		query.append("		dueDate,					");// 29
		query.append("		description,				");// 30
		query.append("		dueDate,					");// 31
		query.append("		a.emailId,					");// 32
		query.append("		a.status,					");// 33
		query.append("		a.recvMobileNo,				");// 34
		query.append("		a.recvFirstName	,			");// 35
		query.append("		a.currencyCode	,			");// 36
		query.append("		a.countryCode	,			");// 37
		query.append("		a.nickName,					");// 38
		query.append("		a.state	,					");// 39
		query.append("		a.city	,					");// 40
		query.append("		a.address1	,				");// 41
		query.append("		a.address2					");// 42
		query.append(" FROM								");
		query.append("		RequestMoney a, Sender b 	");  
		query.append(" WHERE							");			
		query.append("		a.senderuserid = b.userId	");					
		//query.append(" AND	a.status = 'P'				");	
		query.append(" AND	a.senderuserid  = ?			");	
		
		params.add(userId);
		paramTypes.add(0);
		
		if(statusFlag!=null && !"".equals(statusFlag))
		{
			query.append(" AND	a.status  = ?			");	
			
			params.add(statusFlag);
			paramTypes.add(0);
		}
		
		query.append(" ORDER BY a.createdDate DESC		");
																								
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			RGUtil.decryptRowData(result, 4, 5, 6, 9, 10, 11,20,21,34,35,41);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRequesterRequestMoneyRecvList", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}


	public ArrayList sendReqMoneyReminder(String groupId, String senderLoginId, String rmId, String invoiceNumber,String userId) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData 			= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		
		query.append(" SELECT 						");
		query.append(" 		 userId ,senderUserId	");
		query.append(" FROM	RequestMoney  			");
		query.append(" WHERE						");
		query.append("		groupId		= ?			");
		query.append("AND senderLoginid	= ?			");
		query.append("AND rmId			= ?			");
		query.append("AND invoiceNumber	= ?			");
		query.append("AND userId		= ?			");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(senderLoginId);
		paramTypes.add(0);
		params.add(rmId);
		paramTypes.add(0);
		params.add(invoiceNumber);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("sendReqMoneyReminder Query : "+query.toString() + "  groupId "  + groupId +  " userId : " + userId, "Receiver.java", "Receiver", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in sendReqMoneyReminder", "Receiver.java", "Receiver", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			query 			= null;
		}	

		return recordData;
	}
	
	public int updateNickNameRequestRecipient(ArrayList recvData)
	{
		StringBuffer updQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int updateResult 							= -1;		
		
		updQry.append(" UPDATE 						");
		updQry.append(" 	RequestMoney	 		");
		updQry.append(" SET							");
		updQry.append(" 	nickName  	= ? 		");	
		updQry.append(" WHERE 			 			");
		updQry.append(" 	groupId	    = ? 		");
		
		if("OB".equals((String)recvData.get(0)) || "DE".equals((String)recvData.get(0)))
			updQry.append(" AND senderUserId  	= ?		 ");
		else
			updQry.append(" AND userId  	= ?		 	");
		
		updQry.append(" AND rmId	    = ? 		");
		updQry.append(" AND Status	    = 'Y' 		");
		
		param.add((String)recvData.get(3));
		paramTypes.add(0);
		param.add((String)recvData.get(0));
		paramTypes.add(0);
		param.add((String)recvData.get(1));
		paramTypes.add(0);
		param.add((String)recvData.get(2));
		paramTypes.add(0);
		
		try
		{
			updateResult = repository.executeQuery(updQry,param,paramTypes,(String)recvData.get(0));
			Logger.log(" updateNickNameRequestRecipient updQry : " + updQry + "\n params " + param + "\n updateResult  : " + updateResult  ,"Receiver.java", "Receiver", null, Logger.INFO, (String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateNickNameRequestRecipient", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvData.get(0));
			updateResult =-1;
		}
		finally
		{
			updQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return updateResult;
	}
	
	public int updateUserIdForRequestMoney(ArrayList recvData)
	{
		StringBuffer updQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int updateResult 							= -1;		
		
		updQry.append(" UPDATE 						");
		updQry.append(" 	RequestMoney	 		");
		updQry.append(" SET							");
		updQry.append(" 	senderuserid  	= ? 	");	
		updQry.append(" WHERE 			 			");
		updQry.append(" 	groupId	    = ? 		");
		updQry.append(" AND senderloginid  	= ?		");
		updQry.append(" AND Status	    = 'P' 		");
		
		param.add((String)recvData.get(1));
		paramTypes.add(0);
		param.add((String)recvData.get(0));
		paramTypes.add(0);
		param.add((String)recvData.get(2));
		paramTypes.add(0);
		
		try
		{
			updateResult = repository.executeQuery(updQry,param,paramTypes,(String)recvData.get(0));
			Logger.log(" updateUserIdForRequestMoney updQry : " + updQry + "\n params " + param + "\n updateResult  : " + updateResult  ,"Receiver.java", "Receiver", null, Logger.INFO, (String)recvData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateNickNameRequestRecipient", "Receiver.java", "Receiver", t, Logger.CRITICAL, (String)recvData.get(0));
			updateResult =-1;
		}
		finally
		{
			updQry 		= null;
			param 		= null;
			paramTypes 	= null;
		}
		
		return updateResult;
	}
	
	public int modifyReceiverDtlsForReqMoney(ReceiverDataObj receiverDataObj)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;	

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			insQry.append(" UPDATE Receiver SET ");
			insQry.append("	 mobile = ? 		");  // 3
			insQry.append("	,address1 = ?		");  // 4
			insQry.append("	,address2 = ?		");  // 5
			insQry.append("	,state = ?			");  // 6
			insQry.append("	,city = ?			");  // 7
			insQry.append("	,pinCode = ?		");  // 8
			//insQry.append("	,recvCountryCode = ?");  // 9
			insQry.append("	,receiverType = ? 	");  // 10
			insQry.append("	,firstName = ?		");  // 11
			insQry.append("	,middleName = ?		");  // 12
			insQry.append("	,lastName = ?		");  // 13
			insQry.append("	,dob = ?			");  // 14
			insQry.append("	,gender = ?	 		");  // 15
			insQry.append("	,relationship = ? 	");  // 16
			insQry.append("	,field1 = ? 		");  // 17
			insQry.append("	,micr = ?			");  // 18
			insQry.append("	,bankId = ?			");  // 19
			insQry.append("	WHERE	groupId		= ?		"); // 0
			insQry.append(" AND		userId = ?			"); // 1
			insQry.append(" AND		UPPER(nickName) = ? "); // 2
														
			params.add(encDec.encryptDE(receiverDataObj.getMobile()));   //3 
			paramTypes.add(0);	
			params.add(encDec.encryptDE(receiverDataObj.getAddress1()));//4
			paramTypes.add(0);
			params.add(encDec.encryptDE(receiverDataObj.getAddress2()));//5
			paramTypes.add(0);
			params.add(receiverDataObj.getState() == null ? "" : receiverDataObj.getState().toUpperCase()); //6	                
			paramTypes.add(0);																                
			params.add(receiverDataObj.getCity() == null ? "" : receiverDataObj.getCity().toUpperCase()); //7          
			paramTypes.add(0);					            
			params.add(receiverDataObj.getPincode() == null ? "" : receiverDataObj.getPincode().toUpperCase()); //8               
			paramTypes.add(0);              													                
			//params.add(receiverDataObj.getRecvCountryCode());	// 9 	                
			//paramTypes.add(0);	
			params.add(receiverDataObj.getReceiverType() == null ? "" : receiverDataObj.getReceiverType());	// 10	                
			paramTypes.add(0);	
			params.add(encDec.encryptDE(receiverDataObj.getFirstName().toUpperCase())); //11
			paramTypes.add(0);															               
			params.add(encDec.encryptDE(receiverDataObj.getMiddleName() == null ? receiverDataObj.getMiddleName() : receiverDataObj.getMiddleName().toUpperCase())); //12                 
			paramTypes.add(0);															                
			params.add(encDec.encryptDE(receiverDataObj.getLastName().toUpperCase())); //13	                    
			paramTypes.add(0);//18 offPhone	
			params.add(encDec.encryptDE(receiverDataObj.getDob()));	// 14                
			paramTypes.add(0);	
			params.add(receiverDataObj.getGender()); //15        
			paramTypes.add(0);										      
			params.add(receiverDataObj.getRelationshipValue());	// 16
			paramTypes.add(0);
			params.add(receiverDataObj.getField1Value());	// 17
			paramTypes.add(0);
			params.add(receiverDataObj.getMicr());	// 18
			paramTypes.add(0);
			params.add(receiverDataObj.getBankId());	// 19
			paramTypes.add(0);
			params.add(receiverDataObj.getGroupId().toUpperCase()); // 0  
			paramTypes.add(0);                                          
			params.add(receiverDataObj.getUserId()); // 1
			paramTypes.add(0);
			params.add(receiverDataObj.getNickName().toUpperCase());// 2	
			paramTypes.add(0);	

			try 
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes,receiverDataObj.getGroupId());
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyReceiverDtlsForReqMoney", "Receiver.java", "Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupId());
				insertResult = -1;
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyReceiverDtlsForReqMoney", "Receiver.java", "Receiver", t, Logger.CRITICAL, receiverDataObj.getGroupId());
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
}
