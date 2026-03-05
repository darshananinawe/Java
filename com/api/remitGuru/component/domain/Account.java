/*
 * @(#)Account.java	04-May-2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */
package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashSet;
import com.api.remitGuru.component.environment.Constants;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			Account

*  Class Description:	This class use to manage Account details.

*  Methods List:         
 
 
	public int accountExists(String groupId,String routingNo,String accountNo);
	
	public int [] addAccount(ArrayList accInfo);
	
	public ArrayList getACHAccDtlforVerification(String groupId, String loginId, String achAccId);
	
	public int verifyAccount(ArrayList accInfo);
	
	public ArrayList getACHAccountList(String groupId, String loginId, String countryCode);
	
	public ArrayList getACHAccontDtl(String groupId, String loginId, String achAccId, String countryCode, String currencyCode);
	
	public ArrayList getACHAccountDetail(String groupId, String loginId, String achAccId);
	
	public ArrayList getACHAccCancelCheckerRecords(ArrayList accInfo);
	
	public int updateACHAccountChecker(ArrayList accData);
	
	public ArrayList getACHAccCancelMakerRecords(ArrayList accInfo);
	
	public int updateACHAccountMaker(ArrayList accData);
	
	public ArrayList getACHAccDeleteMakerRecords(ArrayList accInfo);
	
	public ArrayList getACHAccVerificationCheckerRecords(ArrayList accInfo);
	
	public int getVerificationFileGenerationQuery(ArrayList txnData);
	
	public ArrayList getVerificationFileGenerationDetailQuery(int srNo, String rgtn, String amount);
	
	public ArrayList getACHAccVerificationMakerRecords(ArrayList accInfo);
	
	public ArrayList getACHAccDeleteCheckerRecords(ArrayList accInfo);
	
	public ArrayList getACHAccVerificationCheckerRecordsDetail(ArrayList accInfo);
	
	public ArrayList getAccountList(String groupId, String loginId, String countryCode);

	public int achAccountsChecker(ArrayList grpCtryCurrencyInfo);

	public int rejectACHAccountVerificationChecker(ArrayList accDataDel)

	public int  addAchRefType(ArrayList solInfoList)

	public int refIdExists(String refId, String groupId)
	
	public ArrayList getACHAccountDetails(ArrayList achAccDtl)
	
	public ArrayList getCustomerAccountList(ArrayList accInfo)
	
	public ArrayList addSenderAccount(ArrayList addSenderAccountAPIReqDto);
	
	public ArrayList getSenderAccountList(String groupId, String userId, String countryCode);
	
	public ArrayList getSenderAccountData(String groupId, String userId, String sendAccId);
	
	public int deleteSenderAccount(String groupId, String userId, String sendAccId);
	
	public ArrayList validateSwiftCode(String groupId, String userId, String swiftCode);
	
	public int modifyACHAccount(ArrayList senderACHAccountAddRequestDTO);
	
	public int deleteACHAccount(String groupId, String userId, String achAccId);
	
	public ArrayList getSenderAccountCount(String groupId, String userId);
	
	public ArrayList getAchAccountCount(String groupId, String userId);
	
	public int updateYodleeRequestResponse(ArrayList reqData)
	
	public int updateYodleeResponse(ArrayList yodleeInfo);
	
	public int updateACHStatus(ArrayList updData);
	
	public ArrayList checkDuplicateSenderAccount(ArrayList reqData);
	
	public ArrayList getBankList(ArrayList bankData);
	
	public ArrayList getRoutingNoFromBankName(String groupId, String countryCode, String bankName);
	
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/achBankAccount.jsp

*  Version:				1.00, 04-May-2012

*  Author:				Shankar
*/

public class Account implements Serializable {
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	static String ACTIVE_VIAMERICAS = EnvProperties.getPropertyValue("ACTIVE_VIAMERICAS") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_VIAMERICAS");
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public Account(){

		repository = new SQLRepository();
	}
	
	
	public int accountExists(String groupId,String routingNo,String accountNo,String processType,String userId,String mode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer("");
		int result                      = -1;
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
	
			selectRecordQry.append(" SELECT 				 ");
			selectRecordQry.append("		groupId,		 ");//0
			selectRecordQry.append("		routingNumber,	 ");//1
			selectRecordQry.append("		accountNo		 ");//2
			selectRecordQry.append(" FROM 					 ");
			selectRecordQry.append("		ACHAccount		 ");
			selectRecordQry.append(" WHERE					 ");
			selectRecordQry.append("		groupId =?		 ");
			selectRecordQry.append(" AND	routingNumber=?  ");
			selectRecordQry.append(" AND	accountNo=?	     ");
			selectRecordQry.append(" AND	recordStatus <> 'D' ");
			selectRecordQry.append(" AND    processType = ?		");
			
			if ("ICA".equalsIgnoreCase(groupId) && !"SING".equalsIgnoreCase(mode))
			{
			    selectRecordQry.append(" AND userId = ? ");
			}
			
			if(!"".equals(groupId) && null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+groupId.toUpperCase()+",") > -1)
				selectRecordQry.append(" AND userId = ?  	 ");
	
			params.add(groupId);
			paramTypes.add(0);
			params.add(routingNo);
			paramTypes.add(0);
			params.add(encDec.encryptE(accountNo.toUpperCase()));
			paramTypes.add(0);
			params.add(processType);
			paramTypes.add(0);
			
			if ("ICA".equalsIgnoreCase(groupId) && !"SING".equalsIgnoreCase(mode)) 
			{
			    params.add(userId);
			    paramTypes.add(0);
			}
			
			if(!"".equals(groupId) && null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+groupId.toUpperCase()+",") > -1)
			{
				params.add(userId);
				paramTypes.add(0);
			}	
			
			try
			{
				recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);
				
				if(recordData != null && recordData.size() > 0)
				{	
					result = -9; //an account with same details exists
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in achBankAccountAddAction", "RGAccount.java", "Account", t, Logger.CRITICAL,groupId);
				recordData = null;
			}
		
		}
		catch(Throwable t)
		{
			Logger.log("Error in achBankAccountAddAction outer", "RGAccount.java", "Account", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}
		
		return result;
	}
	
	public int accountExists(String groupId,String routingNo,String accountNo,String processType,String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer("");
		int result                      = -1;
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
	
			selectRecordQry.append(" SELECT 				 ");
			selectRecordQry.append("		groupId,		 ");//0
			selectRecordQry.append("		routingNumber,	 ");//1
			selectRecordQry.append("		accountNo		 ");//2
			selectRecordQry.append(" FROM 					 ");
			selectRecordQry.append("		ACHAccount		 ");
			selectRecordQry.append(" WHERE					 ");
			selectRecordQry.append("		groupId =?		 ");
			selectRecordQry.append(" AND	routingNumber=?  ");
			selectRecordQry.append(" AND	accountNo=?	     ");
			selectRecordQry.append(" AND	recordStatus <> 'D' ");
			selectRecordQry.append(" AND    processType = ?		");
			
			if(!"".equals(groupId) && null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+groupId.toUpperCase()+",") > -1)
				selectRecordQry.append(" AND userId = ?  	 ");
	
			params.add(groupId);
			paramTypes.add(0);
			params.add(routingNo);
			paramTypes.add(0);
			params.add(encDec.encryptE(accountNo.toUpperCase()));
			paramTypes.add(0);
			params.add(processType);
			paramTypes.add(0);
			
			if(!"".equals(groupId) && null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+groupId.toUpperCase()+",") > -1)
			{
				params.add(userId);
				paramTypes.add(0);
			}	
			
			try
			{
				recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);
				
				if(recordData != null && recordData.size() > 0)
				{	
					result = -9; //an account with same details exists
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in achBankAccountAddAction", "RGAccount.java", "Account", t, Logger.CRITICAL,groupId);
				recordData = null;
			}
		
		}
		catch(Throwable t)
		{
			Logger.log("Error in achBankAccountAddAction outer", "RGAccount.java", "Account", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}
		
		return result;
	}

	/**
	 * This method provides functionality to insert the table AchAccount
	 * 
	 */
	public int [] addAccount(ArrayList accInfo)
	{     
		ArrayList quries								= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList 		= new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList 	= new ArrayList<ArrayList<Integer>>();
		StringBuffer insQry								= new StringBuffer();
		ArrayList resultCheckFlag 						= new ArrayList();
		RGUser rgUser 									= new RGUser();
		boolean result									= false;
		ArrayList<Object> params						= null;
		ArrayList<Integer> paramTypes					= null;
		String accAddFlag 								= "";
		int insertResult = -1, resultExists = 0;
		int[] returnResult = new int[2];
		returnResult[0] = insertResult;	
		
		int sendAccInsertRes = -1 ;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)accInfo.get(0));

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			result = rgUser.isUserExists((String)accInfo.get(0), (String)accInfo.get(2));//groupId,loginId //rgUserCntrl1
			
			if("ICA".equals((String)accInfo.get(0))) 
			{
				resultExists = accountExists((String)accInfo.get(0),(String)accInfo.get(7),(String)accInfo.get(8),(String)accInfo.get(14),(String)accInfo.get(1),(String)accInfo.get(20)); //groupId,routingNo,accountNo,processType,mode
			}
			else
			{
				resultExists = accountExists((String)accInfo.get(0),(String)accInfo.get(7),(String)accInfo.get(8),(String)accInfo.get(14),(String)accInfo.get(1)); //groupId,routingNo,accountNo,processType
			}
			resultCheckFlag = rgUser.getAccessFlagsForSender((String)accInfo.get(0),(String)accInfo.get(1),"");//(String)accInfo.get(2));//groupId,userId,loginId

			if(resultCheckFlag != null && resultCheckFlag.size() > 0)
			{
				for(int x = 0; x < resultCheckFlag.size(); x++)
				{
					String [] temp	= (String [])resultCheckFlag.get(x);
					accAddFlag		= temp[2];
					
				}
			}
			Logger.log("result: " + result + ", resultExists: " + resultExists + ", accAddFlag: " + accAddFlag ,
			           "Account.java", "Account", null, Logger.INFO, (String)accInfo.get(0));

			// below if will be executed if user exists, is allowed to add a/c and same a/c n routing no.
			//already DONOT exist in ACHAccount table
			if (result && resultExists == -1 && accAddFlag.equalsIgnoreCase("Y"))
			{
				
				Logger.log("result: " + result + ", resultExists: " + resultExists + ", accAddFlag: " + accAddFlag ,
				           "UserEP.Account", "Account", null, Logger.INFO, (String)accInfo.get(0));  
				insQry		= new StringBuffer();
			
				DecimalFormat formatter = new DecimalFormat("#0.00");
				int creditDebitNo = EnvProperties.getValue("ACH_ACC_VERIFICATION_CREDIT_COUNT",((String)accInfo.get(0)).toUpperCase()) == null ? 1 : Integer.parseInt(""+EnvProperties.getValue("ACH_ACC_VERIFICATION_CREDIT_COUNT",((String)accInfo.get(0)).toUpperCase()));
				
				String creditAmt 	= "0.00";
				String creditAmt2 	= "0.00";
				String creditAmt3   = "0.00";

				if(creditDebitNo == 1)
				{
					creditAmt 	= generateDebitCreditAmount();					
				}
				else if(creditDebitNo == 2)
				{
					creditAmt 	= generateDebitCreditAmount();
					creditAmt2 	= generateDebitCreditAmount();					
				}
				else if(creditDebitNo == 3)
				{
					creditAmt 	= generateDebitCreditAmount();
					creditAmt2 	= generateDebitCreditAmount();	
					creditAmt3 	= generateDebitCreditAmount();					
				}
				
				String loadTesting = EnvProperties.getPropertyValue("LOADTESTING") == null ? "N" : EnvProperties.getPropertyValue("LOADTESTING");

				if("Y".equals(loadTesting))
				{
					creditAmt = EnvProperties.getPropertyValue("LOAD_CREDITAMT1") == null ? "0" : EnvProperties.getPropertyValue("LOAD_CREDITAMT1");
					creditAmt2 = EnvProperties.getPropertyValue("LOAD_CREDITAMT2") == null ? "0" : EnvProperties.getPropertyValue("LOAD_CREDITAMT2");
					creditAmt3 = EnvProperties.getPropertyValue("LOAD_CREDITAMT3") == null ? "0" : EnvProperties.getPropertyValue("LOAD_CREDITAMT3");
				}
				
				String debitAmt = "" + formatter.format((Double.parseDouble("" + creditAmt) + Double.parseDouble("" + creditAmt2) + Double.parseDouble("" + creditAmt3)));

				insQry.append(" INSERT INTO ACHAccount			"); 
				insQry.append("		   (groupId,				"); 
				insQry.append("		   userId,					"); 
				insQry.append("		   loginId,					"); 
				insQry.append("		   roleId,					"); 
				insQry.append("		   countryCode,				"); 
				insQry.append(" 	   currencyCode,			"); 
				insQry.append("		   accountHolder,			"); //6
				insQry.append("		   bankName,				"); //7
				insQry.append("		   routingNumber,			"); //8
				insQry.append("		   accountNo,				"); //9
				insQry.append("		   accountType,				"); //10
				insQry.append("		   tncAgree,				"); //11
				insQry.append("		   creditValue,				"); 
				insQry.append("		   creditValue2,			"); 
				insQry.append("		   creditValue3,			"); 
				insQry.append(" 	   debitValue,				"); 
				insQry.append("		   noOfAttempts,			"); 
				insQry.append("		   authStatus,				"); 
				insQry.append("		   recordStatus,			"); 
				insQry.append("		   remark,					"); 
				insQry.append("		   createdBy,				"); 
				insQry.append("		   createdUlId,				"); 
				insQry.append(" 	   createdDate,				"); //19
				insQry.append(" 	   createdDate_tz,			"); //20
				insQry.append("		   updatedBy,				"); //21
				insQry.append("		   updatedUlId,				"); 
				insQry.append("		   updatedDate,				"); //22
				insQry.append("		   processType,				"); //23
				insQry.append("		   nickname,				"); //24
				insQry.append("		   viaAccessToken,			"); //25
				insQry.append("		   viaAccountId,			"); //26
				insQry.append("		   viaIdPayment)			"); //27
				insQry.append("	     VALUES						"); 
				insQry.append("		( ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?," + currentdatetime );
				
				if("SQL".equals(SQLRepository.getDatabaseType((String)accInfo.get(0)))) {
					insQry.append(" , GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? , 	");
				} else {
					insQry.append(" , " + currentdatetime + " , ");
				}
				
				insQry.append("	?,?," + currentdatetime + ",?,?,?,?,?)");

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add(((String)accInfo.get(0)).toUpperCase());//0
				paramTypes.add(0);
				params.add((String)accInfo.get(1));
				paramTypes.add(0);
				params.add(((String)accInfo.get(1)));
				paramTypes.add(0);
				params.add((String)accInfo.get(3));
				paramTypes.add(0);
				params.add((String)accInfo.get(10));
				paramTypes.add(0);
				params.add((String)accInfo.get(11)); 
				paramTypes.add(0);
				params.add(encDec.encryptE(((String)accInfo.get(5)).toUpperCase())); //6 accountHolder
				paramTypes.add(0);
				params.add((String)accInfo.get(6));//7
				paramTypes.add(0);
				params.add((String)accInfo.get(7));//8
				paramTypes.add(0);
				params.add(encDec.encryptE(((String)accInfo.get(8)).toUpperCase()));//9 accno
				paramTypes.add(0);
				params.add((String)accInfo.get(9));//10
				paramTypes.add(0);
				params.add((String)accInfo.get(12));//11
				paramTypes.add(0);
				params.add(creditAmt);//12
				paramTypes.add(0);
				params.add(creditAmt2);//13
				paramTypes.add(0);
				params.add(creditAmt3);//14
				paramTypes.add(0);
				params.add(debitAmt);//15
				paramTypes.add(0);
				params.add(0);//14 no of attemps
				paramTypes.add(1);
				params.add("A"); //15 auth
				paramTypes.add(0);
				
				if(!"".equals((String)accInfo.get(0)) && ("KCB".equals((String)accInfo.get(0)) || (null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+((String)accInfo.get(0)).toUpperCase()+",") > -1)))
					params.add("R");//16 record
				else
					params.add("P");//16 record
				
				paramTypes.add(0);
				
				if(!"".equals((String)accInfo.get(0)) && ("RXM".equals((String)accInfo.get(0)) && (null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+((String)accInfo.get(0)).toUpperCase()+",") > -1)))
					params.add("VERIFIED");//17 rmk
				else
					params.add("");//17 rmk
				
				paramTypes.add(0);
				params.add((String)accInfo.get(1));// created by
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));// createdUlId
				paramTypes.add(0);
				
				if("SQL".equals(SQLRepository.getDatabaseType((String)accInfo.get(0)))) {
					String timeZone_tz = "India Standard Time";
					if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
						timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
					
					params.add(timeZone_tz);
					paramTypes.add(0);
				}
				
				params.add((String)accInfo.get(1));// updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));// updatedUlId
				paramTypes.add(0);			
				params.add((String)accInfo.get(14));// processingMode
				paramTypes.add(0);
				params.add((String)accInfo.get(16));// nickName
				paramTypes.add(0);
				params.add((String)accInfo.get(17));// viaAccessToken
				paramTypes.add(0);
				params.add((String)accInfo.get(18));// viaAccountId
				paramTypes.add(0);
				params.add((String)accInfo.get(19));// viaIdPayment
				paramTypes.add(0);
					
				try 
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)accInfo.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)accInfo.get(0), new String [] { "ACHACCID" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)accInfo.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)accInfo.get(0), new String [] { "achAccId" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes,((String)accInfo.get(0)).toUpperCase());
					
					returnResult[0] = insertResult;
					returnResult[1] = insertResult;
					
				}
				catch (Throwable t) 
				{
					Logger.log("Error in achBankAccountAddAction retrieveIdentity", "RGAccount.java", "Account", t, Logger.CRITICAL, (String)accInfo.get(0));
					insertResult = -1;
					returnResult[0] = insertResult;
				}
				
				if (insertResult != -1)
				{
					insQry		= new StringBuffer();
					
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					insQry.append("	INSERT INTO SenderAccount(  ");
					insQry.append("		groupId,				");
					insQry.append("		userId,                 ");
					insQry.append("		loginId,				");
					insQry.append("		nickname,               ");
					insQry.append("		roleId,                 ");
					insQry.append("		countryCode,            ");
					insQry.append("		currencyCode,           ");
					insQry.append("		outwardFlag,            ");
					insQry.append("		accountHolder,          ");
					insQry.append("		bankName,               ");	
					insQry.append("		accountNo,              ");
					insQry.append("		accountType,            ");
					insQry.append("		processType,            ");
					insQry.append("		routingNumber,          ");
					insQry.append("		creditValue,			");
					insQry.append("		creditValue2,			");
					insQry.append("		creditValue3,			");
					insQry.append("		debitValue,		     	");
					insQry.append("		noOfAttempts,			");
					insQry.append("		tncAgree,		     	");
					insQry.append("		authStatus,		     	");
					insQry.append("		recordStatus,		    ");
					insQry.append("		remark,			     	");
					insQry.append("		isActive,				");
					insQry.append("		createdBy,				");
					insQry.append("		createdDate,			");
					insQry.append(" 	createdDate_tz,			");
					insQry.append("		updatedBy,			    ");
					insQry.append("		updatedDate,		    ");
					insQry.append("		authorizedBy,		    ");
					insQry.append("		authorizedDate		    ");
					insQry.append("		  )			        	");
					insQry.append("		VALUES(					");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");//10
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");	//20
					insQry.append("		?,						");
					insQry.append("		?,						");
					insQry.append("		?,						");		
					insQry.append("		?,						");//createdBy,			
					insQry.append("		" + currentdatetime +",	");//createdDate,	
					
					if("SQL".equals(SQLRepository.getDatabaseType((String)accInfo.get(0)))) {
						insQry.append(" GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? , 	");
					} else {
						insQry.append(" " + currentdatetime + " , ");
					}
					
					insQry.append("		?,						");//updatedBy,	
					insQry.append("		" + currentdatetime +",	");//updatedDate,	
					insQry.append("		?,						");//authorizedBy,	
					insQry.append("		" + currentdatetime +")	");//authorizedDate,
					
					params.add((String) accInfo.get(0));//groupId
					paramTypes.add(0);
					params.add((String) accInfo.get(1));//userId
					paramTypes.add(0);
					params.add((String) accInfo.get(1));//loginId
					paramTypes.add(0);			
					params.add((String) accInfo.get(16));//nickname
					paramTypes.add(0);
					params.add((String) accInfo.get(3));//roleId
					paramTypes.add(0);
					params.add((String) accInfo.get(10));
					paramTypes.add(0);
					params.add((String) accInfo.get(11));
					paramTypes.add(0);
					params.add("N");
					paramTypes.add(0);
					params.add(encDec.encryptE(((String) accInfo.get(5)).toUpperCase()));//accountHolder
					paramTypes.add(0);
					params.add((String) accInfo.get(6));
					paramTypes.add(0);
					params.add(encDec.encryptE(((String) accInfo.get(8)).toUpperCase()));
					paramTypes.add(0);
					params.add((String) accInfo.get(9));
					paramTypes.add(0);
					params.add((String) accInfo.get(14));
					paramTypes.add(0);
					params.add((String) accInfo.get(7));
					paramTypes.add(0);
					params.add(creditAmt);
					paramTypes.add(0);
					params.add(creditAmt2);
					paramTypes.add(0);
					params.add(creditAmt3);
					paramTypes.add(0);
					params.add(debitAmt);
					paramTypes.add(0);
					params.add(0);// no of attemps
					paramTypes.add(1);
					params.add((String) accInfo.get(12));
					paramTypes.add(0);
					params.add("A"); // auth
					paramTypes.add(0);
					params.add("R");// record
					paramTypes.add(0);
					params.add("");// rmk
					paramTypes.add(0);
					params.add("Y");// isActive
					paramTypes.add(0);
					params.add((String) accInfo.get(1));
					paramTypes.add(0);	
					
					if("SQL".equals(SQLRepository.getDatabaseType((String)accInfo.get(0)))) {
						String timeZone_tz = "India Standard Time";
						if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
							timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
						
						params.add(timeZone_tz);
						paramTypes.add(0);
					}
					
					params.add((String) accInfo.get(1));
					paramTypes.add(0);
					params.add((String) accInfo.get(1));
					paramTypes.add(0);
					
					try 
					{
						sendAccInsertRes = repository.executeQuery(insQry, params, paramTypes,((String)accInfo.get(0)).toUpperCase());
					}
					catch (Throwable t) 
					{
						Logger.log("Error in add SenderAccount ", "RGAccount.java", "Account", t, Logger.CRITICAL, (String)accInfo.get(0));
						sendAccInsertRes = -1;
					}
				}

				if (insertResult != -1 && sendAccInsertRes != -1)
				{
					//Send Account Addition Mail
					EventHandler eh = new EventHandler();
					eh.setGroupId((String)accInfo.get(0));
					eh.setLoginId((String)accInfo.get(2));
					eh.setUserId((String)accInfo.get(1));
					eh.setSendAccountId(""+insertResult);
					
					if("RXM".equals((String)accInfo.get(0)))
						eh.setEventName("ACHACCADD_"+(String) accInfo.get(10));
					else
						eh.setEventName(Constants.ACHACCADD_MAIL);
					
					//eh.setSubject("ACH Account Added");
					eh.raiseEvent();
					
					//Send Registration SMS
					
					if("RXM".equals((String)accInfo.get(0)))
						eh.setEventName("ACHACCADD_"+(String) accInfo.get(10));
					else
						eh.setEventName(Constants.ACHACCADD_SMS);
					
					eh.raiseEvent();
				}
				
				if(!((String)accInfo.get(13)).equals("") && insertResult > 0) // SSN Check
				{
					insQry		= new StringBuffer();				
					insQry.append(" UPDATE Sender	SET		");
					insQry.append("		ssn			= ? 	");   
					insQry.append("	WHERE					");   
					insQry.append("		groupId		= ?		");   
					insQry.append("	AND	userId		= ?		");   
					//insQry.append("	AND	loginId		= ?		");  

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)accInfo.get(13));
					paramTypes.add(0);
					params.add((String)accInfo.get(0));
					paramTypes.add(0);
					params.add((String)accInfo.get(1));
					paramTypes.add(0);
					//params.add((String)accInfo.get(2));
					//paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					try 
					{
						insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)accInfo.get(0));
						returnResult[0] = insertResult;
					}
					catch (Throwable t) 
					{
						Logger.log("Error in achBankAccountAddAction SSN Update paramsList : " + paramsList,"RGAccount.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
						insertResult = -1;
						returnResult[0] = insertResult;
					}

					insertResult = 1;
					returnResult[0] = insertResult;
				}
				else if(!((String)accInfo.get(15)).equals("") && insertResult > 0) //SIN check
				{
					insQry		= new StringBuffer();				
					insQry.append(" UPDATE Sender	SET		");
					insQry.append("		sin			= ? 	");   
					insQry.append("	WHERE					");   
					insQry.append("		groupId		= ?		");   
					insQry.append("	AND	userId		= ?		");   
					//insQry.append("	AND	loginId		= ?		");  

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)accInfo.get(15));
					paramTypes.add(0);
					params.add((String)accInfo.get(0));
					paramTypes.add(0);
					params.add((String)accInfo.get(1));
					paramTypes.add(0);
					//params.add((String)accInfo.get(2));
					//paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					try 
					{
						insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)accInfo.get(0));
						returnResult[0] = insertResult;
					}
					catch (Throwable t) 
					{
						Logger.log("Error in achBankAccountAddAction SIN Update paramsList : " + paramsList, "RGAccount.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
						insertResult = -1;
						returnResult[0] = insertResult;
					}

					insertResult = 1;
					returnResult[0] = insertResult;
					
				}
			}
			else
			{
				if(resultExists == -9)
				{
					insertResult = -9;
					returnResult[0] = insertResult;
				}
				else
				{
					insertResult = -1;
					returnResult[0] = insertResult;
				}
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in achBankAccountAddAction try", "RGAccount.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
			insertResult = -1;
			returnResult[0] = insertResult;
		}
		finally
		{
			rgUser	   = null;
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		
		return returnResult; //0 - result and 1 - achAccountId
	}

	private String generateDebitCreditAmount()
	{
		int START = 1;
		int END = 99;
		java.security.SecureRandom random = new java.security.SecureRandom();
		String debitCreditAmt = "";

		//get the range, casting to long to avoid overflow problems
	    long range = (long)END - (long)START + 1;
		// compute a fraction of the range, 0 <= frac < range
	    long fraction = (long)(range * random.nextDouble());
		int randomNumber =  (int)(fraction + START);    
		
		if(randomNumber < 10){

			debitCreditAmt = "0.0" + ("" + randomNumber);
		}
		else{

			debitCreditAmt = "0." + ("" + randomNumber);
		}

	    return debitCreditAmt;
	}
	
	
	public ArrayList getACHAccDtlforVerification(String groupId, String loginId, String achAccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						");	
		query.append("		countryCode, 			");
		query.append("		currencyCode, 			");
		query.append("		accountHolder, 			");
		query.append("		bankName, 				");
		query.append("		'*****' + substring(routingNumber,LEN(routingNumber) -3 ,4) routingNumber, 			");
		query.append("		LEFT(REPLICATE('*', LEN(substring(accountNo,0 ,LEN(accountNo)-3))), LEN(substring(accountNo,0 ,LEN(accountNo)-3)))+substring(accountNo,LEN(accountNo) -3 ,5) accountNo, 				");
		query.append("		accountType, 			");
		query.append("		authStatus,				");
		query.append("		recordStatus			");
		query.append(" FROM							");
		query.append("		ACHAccount 				");
		query.append(" WHERE						");
		query.append("		achAccId = ?			");
		query.append(" AND	groupId = ?				");
		query.append(" AND	loginId = ?				");
		query.append(" AND	recordStatus = 'V'		");
		query.append(" AND	authStatus = 'A'		");
		
		params.add(achAccId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccDtlforVerification", "RGAccount.java", "Account", t, Logger.CRITICAL, groupId);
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
	 * This method provides functionality to check if account with same a/c no. & routing no. exists in ACHAccount Table
	 * 
	 */
	public int verifyAccount(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int result 						= -1;
		int insertResult  				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String)accInfo.get(0));

		selectRecordQry.append(" SELECT 					");
		selectRecordQry.append("		creditValue,		");//0
		selectRecordQry.append("		creditValue2,		");//1
		selectRecordQry.append("		creditValue3,		");//2
		selectRecordQry.append("		debitValue,			");//3
		selectRecordQry.append("		noOfAttempts		");//4
		selectRecordQry.append(" FROM 						");
		selectRecordQry.append("		ACHAccount			");
		selectRecordQry.append(" WHERE						");
		selectRecordQry.append("		groupId  = ?		");
		selectRecordQry.append(" AND	userId	 = ?		");
		//selectRecordQry.append(" AND	loginId  = ?		");
		selectRecordQry.append(" AND	achAccId = ?		");
		selectRecordQry.append(" AND	authStatus = 'A'	");
		selectRecordQry.append(" AND	recordStatus = 'V'	");
		
		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		//params.add((String)accInfo.get(2));
		//paramTypes.add(0);
		params.add((String)accInfo.get(5));
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,(String)accInfo.get(0));

			if(recordData != null && recordData.size() > 0)
			{	
				String [] temp	= (String [])recordData.get(0);

				ArrayList<String> amntDtaBsList=new ArrayList<String>();
				ArrayList<String> amntDtaUserList=new ArrayList<String>();

				amntDtaBsList.add(temp[2]);
				amntDtaBsList.add(temp[1]);
				amntDtaBsList.add(temp[0]);
				
				amntDtaUserList.add((String)accInfo.get(6));
				amntDtaUserList.add((String)accInfo.get(7));
				amntDtaUserList.add((String)accInfo.get(8));

				HashSet<String> hmAmntDtaBsList=new HashSet<String>(amntDtaBsList);
				HashSet<String> hmAmntDtaUserList=new HashSet<String>(amntDtaUserList);
				
				if((hmAmntDtaBsList.equals(hmAmntDtaUserList)) && (hmAmntDtaBsList.size()==hmAmntDtaUserList.size())
					&& Integer.parseInt(temp[4]) <= Integer.parseInt((String)accInfo.get(9)))
				{
					ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
					ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
					ArrayList quries							 = new ArrayList();

					updQry		= new StringBuffer();

					updQry.append(" UPDATE	 ACHAccount	SET			"); 
					updQry.append("		   recordStatus = 'R',		"); 
					updQry.append("		   updatedBy	= ? ,		"); 
					updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
					updQry.append(" WHERE							");
					updQry.append("		groupId  = ?				");
					updQry.append(" AND	userId	 = ?				");
					//updQry.append(" AND	loginId  = ?				");
					updQry.append(" AND	achAccId = ?				");
					updQry.append(" AND	authStatus = 'A'			");
					updQry.append(" AND	recordStatus = 'V'			");

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)accInfo.get(2));
					paramTypes.add(0);
					params.add((String)accInfo.get(0));
					paramTypes.add(0);
					params.add((String)accInfo.get(1));
					paramTypes.add(0);
					//params.add((String)accInfo.get(2));
					//paramTypes.add(0);
					params.add((String)accInfo.get(5));
					paramTypes.add(0);

					quries.add(updQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					updQry		= new StringBuffer();
					
					updQry.append(" UPDATE TransactionStatusDetails SET ");
					updQry.append(" 	statusCode	= 103, 				");
					updQry.append(" 	updatedBy	= ? ,				");
					updQry.append(" 	updatedDate	= " + currentdatetime + "			");
					updQry.append(" WHERE rgtn IN (						");
					updQry.append(" 	SELECT 							");
					updQry.append(" 		a.rgtn 						");
					updQry.append(" 	FROM 							");
					updQry.append(" 		Transactions a, 			");
					updQry.append(" 		TransactionStatusDetails b,	");
					updQry.append(" 		TxnAchDtls c				");
					updQry.append(" 	WHERE 							");
					updQry.append(" 		a.rgtn = b.rgtn 			");
					updQry.append(" 	AND	a.rgtn = c.rgtn 			");
					updQry.append(" 	AND	b.recordStatus	= 'A'		");
					updQry.append(" 	AND	b.statusCode	IN (102,151)");
					updQry.append(" 	AND	c.achAccId		= ?			");
					updQry.append(" 	AND	a.sendGroupId   = ?			");
					updQry.append(" 	AND	a.sendUserId 	= ?	)		");
					//updQry.append(" 	AND	a.sendloginId	= ? )		");

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)accInfo.get(2));
					paramTypes.add(0);
					params.add((String)accInfo.get(5));
					paramTypes.add(0);
					params.add((String)accInfo.get(0));
					paramTypes.add(0);
					params.add((String)accInfo.get(1));
					paramTypes.add(0);
					//params.add((String)accInfo.get(2));
					//paramTypes.add(0);					

					quries.add(updQry.toString());
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					try 
					{
						//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "RGAccount.java", "Account", null, Logger.INFO);
						insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)accInfo.get(0));
						result = insertResult;
						
						if (insertResult != -1)
						{
							//Send ACH Account Verified Mail
							EventHandler eh = new EventHandler();
							eh.setGroupId((String)accInfo.get(0));
							eh.setLoginId((String)accInfo.get(2));
							eh.setSendAccountId((String)accInfo.get(5));
							eh.setEventName(Constants.ACHACCVERIFY_MAIL);
							//eh.setSubject("ACH Account Verification");
							eh.raiseEvent();
							
							eh.setEventName(Constants.ACHACCVERIFY_SMS);
							eh.raiseEvent();
						}	
					}
					catch (Throwable t) 
					{
						Logger.log("Error in achBankAccountAddAction nested try", "RGAccount.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
						insertResult = -1;
					}
					finally
					{
						paramsList		= null;
						paramTypesList  = null;
						quries			= null;
					}
				}	
				else
				{
					updQry		= new StringBuffer();

					updQry.append(" UPDATE	 ACHAccount	SET					"); 
					updQry.append("		   noOfAttempts = noOfAttempts + 1,	"); 

					if(Integer.parseInt(temp[4]) >= (Integer.parseInt(EnvProperties.getValue("ACH_ACCOUNT_VERIFICATION_ATTEMPTS")) -1))
					{
						updQry.append("		recordStatus = 'L',		"); 
					}

					updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
					updQry.append(" WHERE							");
					updQry.append("		groupId  = ?				");
					updQry.append(" AND	userId	 = ?				");
					//updQry.append(" AND	loginId  = ?				");
					updQry.append(" AND	achAccId = ?				");
					updQry.append(" AND	authStatus = 'A'			");
					updQry.append(" AND	recordStatus = 'V'			");

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)accInfo.get(0));
					paramTypes.add(0);
					params.add((String)accInfo.get(1));
					paramTypes.add(0);
					//params.add((String)accInfo.get(2));
					//paramTypes.add(0);
					params.add((String)accInfo.get(5));
					paramTypes.add(0);

					try 
					{
						insertResult = repository.executeQuery(updQry, params, paramTypes,(String)accInfo.get(0));
					}
					catch (Throwable t) 
					{
						Logger.log("Error in achBankAccountAddAction nested try", "RGAccount.java", "Account", t, Logger.CRITICAL, (String)accInfo.get(0));
						insertResult = -1;
					}

					result = -1;
				}
			}
			else
			{
				result = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in achBankAccountAddAction", "RGAccount.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
			recordData = null;
		}
		finally
		{			
			updQry          = null;
			recordData      = null;
			selectRecordQry = null;
			params          = null;
			paramTypes      = null;			
		}
		
		return result;
	}
	
	public ArrayList getACHAccountList(String groupId, String loginId, String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						");
		query.append("		achAccId, 				");//0
		query.append("		groupId, 				");
		query.append("		userId, 				");
		query.append("		loginId, 				");
		query.append("		roleId, 				");
		query.append("		countryCode, 			");//5
		query.append("		currencyCode, 			");
		query.append("		accountHolder, 			");//7
		query.append("		bankName, 				");
		query.append("		accountType, 			");//9
		query.append("		recordStatus			");
		query.append(" FROM							");
		query.append("		ACHAccount 				");
		query.append(" WHERE						");
		query.append("		groupId		= ?			");
		query.append(" AND	loginId		= ?			");
		query.append(" AND	countryCode = ?			");
		query.append(" AND	recordStatus = 'R'		");
		query.append(" AND	authStatus = 'A'		");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccountList"+query + " \n  params : " + params, "RGAccount.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupDetails", "RGAccount.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getACHAccontDtl(String groupId, String userId, String achAccId, String countryCode, String currencyCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT					"); 
		query.append("		a.achAccID,			"); 
		query.append("		a.groupId,     		"); 
		query.append("		a.userId,			"); 
		query.append("		a.loginId,			"); 
		query.append("		a.roleId,			"); 
		query.append("		a.countryCode,		"); 
		query.append("		a.currencyCode,		"); 
		query.append("		a.accountHolder,	"); 
		query.append("		a.bankName,			"); 
		query.append("		a.routingNumber,	"); 
		query.append("		a.accountNo,		"); 
		query.append("		a.accountType,		"); 
		query.append("		a.tncAgree,			"); 
		query.append("		a.creditValue,		"); 
		query.append("		a.debitValue,		"); 
		query.append("		a.noOfAttempts,		"); 
		query.append("		a.authStatus,		"); 
		query.append("		a.recordStatus,		"); 
		query.append("		a.remark			"); 
		query.append(" FROM 					"); 
		query.append(" 		ACHAccount	a		"); 
		query.append(" WHERE 					"); 
		query.append("		a.groupId		= ?	"); 
		query.append(" AND	a.userId		= ?	");
		query.append(" AND	a.achAccId		= ?	");
		query.append(" AND	a.countryCode	= ?	");
		query.append(" AND	a.currencyCode	= ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(achAccId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		params.add(currencyCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccontDtl", "RGAccount.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getACHAccountDetail(String groupId, String loginId, String achAccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						");	
		query.append("		countryCode, 			");//0
		query.append("		currencyCode, 			");
		query.append("		accountHolder, 			");
		query.append("		bankName, 				");
		query.append("		routingNumber, 			");
		query.append("		accountNo, 				");
		query.append("		accountType, 			");
		query.append("		authStatus,				");
		query.append("		recordStatus,			");
		query.append("		roleId	,				");//9
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, createdDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + ", ");//10
		query.append("		nickname,				");//11
		query.append("		viaAccountId,			");//12
		query.append("		viaAccessToken,			");//13
		query.append("		viaIdPayment			");//14
		query.append(" FROM							");
		query.append("		ACHAccount 				");
		query.append(" WHERE						");
		query.append("		achAccId = ?			");
		query.append(" AND	groupId = ?				");
		query.append(" AND	loginId = ?				");
		
		params.add(achAccId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccountDetail"+query + " \n  params : " + params, "RGAccount.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 2 ,5);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccountDetail", "RGAccount.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getACHAccCancelCheckerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber, 			");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)",(String) accInfo.get(0)) + ",	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		c.reasonCode,		");//19
		query.append("		d.reasonDesc,		");//20
		query.append("		c.createdDate		");//21
		query.append(" FROM 					");
		query.append(" 		ACHAccount a		");
		query.append(" 		LEFT JOIN  PaylynxACHResponse c ON a.achAccId=c.achId	 AND c.refType='V' ");
		query.append(" 		LEFT JOIN  PaylynxACHReason d ON c.reasonCode like d.reasonCode,		   ");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		//query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	a.recordStatus  = 'C'			");
		query.append(" AND	a.authStatus	= 'U'			");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccCancelCheckerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccCancelCheckerRecords", "Account.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
		}			
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int updateACHAccountChecker(ArrayList accData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String) accData.get(1));
		
		try
		{
			for(int x=dataArrayStart; x < accData.size(); x = x+4)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  ACHAccount SET				");
				updQry.append("		authStatus			= ? ,		");
				updQry.append("		recordStatus		= ? ,		");
				updQry.append("		remark				= ? ,		");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedUlId			= ? ,		");
				updQry.append("		updatedDate			= " + currentdatetime + "	");	
				updQry.append("	WHERE 								");
				updQry.append("		achAccId			= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)accData.get(x+1));
				paramTypes.add(0);
				params.add((String)accData.get(x+2));
				paramTypes.add(0);
				params.add((String)accData.get(x+3));
				paramTypes.add(0);
				params.add((String)accData.get(0));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)accData.get(x));
				paramTypes.add(0);				
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
				
				Logger.log("updateACHAccountChecker : " + updQry.toString() + "  \n  params : " + params, "Account.java", "Account", null, Logger.INFO, (String) accData.get(1));
			}	

			try 
			{
				//Logger.log("updateACHAccountChecker Checker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Account.java", "Account", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)accData.get(1));
				
				if (insertResult != -1) {
				
					for(int x=dataArrayStart; x < accData.size(); x = x+4)
					{
						//Send Account Verification  Mail
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)accData.get(1));
						eh.setSendAccountId((String)accData.get(x));
						
						if (((String)accData.get(x+2)).equalsIgnoreCase("V"))
						{
							eh.setEventName(Constants.ACHACCVALID_MAIL);
							eh.raiseEvent();
						}
						else if (((String)accData.get(x+2)).equalsIgnoreCase("I")) {
							eh.setEventName(Constants.ACHACCINVALID_MAIL);
							eh.raiseEvent();
						}
						
						
						
						//Send Account Verification  SMS
						if (((String)accData.get(x+2)).equalsIgnoreCase("V"))
						{
							eh.setEventName(Constants.ACHACCVALID_SMS);
							eh.raiseEvent();
						}
						else if (((String)accData.get(x+2)).equalsIgnoreCase("I")) {
							eh.setEventName(Constants.ACHACCINVALID_SMS);
							eh.raiseEvent();
						}
							
	
					}
				}					
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateACHAccountChecker", "Account.java", "Account", t, Logger.CRITICAL, (String) accData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateACHAccountChecker", "Account.java", "Account", t, Logger.CRITICAL, (String) accData.get(1));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getACHAccCancelMakerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber, 			");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)",(String) accInfo.get(0)) + ",	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		c.reasonCode,		");//19
		query.append("		d.reasonDesc,		");//20
		query.append("		c.createdDate		");//21
		query.append(" FROM 					");
		query.append(" 		ACHAccount a		");
		query.append(" 		LEFT JOIN  PaylynxACHResponse c ON a.achAccId=c.achId	 AND c.refType='V' ");
		query.append(" 		LEFT JOIN  PaylynxACHReason d ON c.reasonCode like d.reasonCode,		   ");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		//query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	((a.recordStatus  = 'P'			");
		query.append("			AND	a.authStatus  = 'A'))	");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccCancelMakerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccCancelMakerRecords", "Account.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
		}			
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int updateACHAccountMaker(ArrayList accData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String) accData.get(1));
		
		try
		{
			for(int x=dataArrayStart; x < accData.size(); x = x+4)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  ACHAccount SET				");
				updQry.append("		authStatus			= ? ,		");
				updQry.append("		recordStatus		= ? ,		");
				updQry.append("		remark				= ? ,		");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedUlId			= ? ,		");
				updQry.append("		updatedDate			= " + currentdatetime + "	");	
				updQry.append("	WHERE 								");
				updQry.append("		achAccId			= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)accData.get(x+1));
				paramTypes.add(0);
				params.add((String)accData.get(x+2));
				paramTypes.add(0);
				params.add((String)accData.get(x+3));
				paramTypes.add(0);
				params.add((String)accData.get(0));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)accData.get(x));
				paramTypes.add(0);				
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("updateACHAccountMaker : "+ updQry.toString() +  "  \n  params : "  + params , "Account.java", "Account", null, Logger.INFO);
			}	

			try 
			{
				//Logger.log("updateACHAccountMaker Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Account.java", "Account", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)accData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateACHAccountMaker", "Account.java", "Account", t, Logger.CRITICAL, (String) accData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateACHAccountMaker", "Account.java", "Account", t, Logger.CRITICAL, (String) accData.get(1));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public ArrayList getACHAccDeleteMakerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)",(String) accInfo.get(0)) + ",	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName			");
		query.append(" FROM 					");
		query.append(" 		ACHAccount a,		");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		//query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	((a.recordStatus IN ('P', 'C', 'I')	");
		query.append("			AND	a.authStatus  = 'A'))	");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 
		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");
		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccDeleteMakerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccDeleteMakerRecords", "Account.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getACHAccVerificationCheckerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");//0
		query.append("		a.groupId,			");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");//5
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				"); */
		query.append("		a.accountNo,		");//10
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)", (String) accInfo.get(0)) + ",	"); //15
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		a.creditValue,		");
		query.append("		a.creditValue2,		");//20
		query.append("		a.creditValue3,		");
		query.append("		a.debitValue		");//22
		query.append(" FROM 					");
		query.append(" 		ACHAccount a,		");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		//query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	a.recordStatus  = 'P'			");
		query.append(" AND	a.authStatus	= 'U'			");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 
		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");
		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccVerificationCheckerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccVerificationCheckerRecords", "Account.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int updateACHAccountVerificationFileChecker(ArrayList accData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer delQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int srNo									 = -1;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String) accData.get(1));

		try
		{
			for(int x=dataArrayStart; x < accData.size(); x = x+5)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  ACHAccount SET				");
				updQry.append("		authStatus			= ? ,		");
				updQry.append("		recordStatus		= ? ,		");
				updQry.append("		remark				= ? ,		");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= " + currentdatetime + "	");	
				updQry.append("	WHERE 								");
				updQry.append("		achAccId			= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)accData.get(x+1));
				paramTypes.add(0);
				params.add((String)accData.get(x+2));
				paramTypes.add(0);
				params.add((String)accData.get(x+3));
				paramTypes.add(0);
				params.add((String)accData.get(0));
				paramTypes.add(0);
				params.add((String)accData.get(x));
				paramTypes.add(0);				
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				Logger.log("updateACHAccountVerificationFileChecker : " + updQry.toString() + "  \n  params : " + params, "Account.java", "Account", null, Logger.INFO, (String) accData.get(1));

				if(x == dataArrayStart)
				{	
					Logger.log("Creating file number", "Account.java", "Account", null, Logger.INFO, (String) accData.get(1));
					
					ArrayList dataAL = new ArrayList();
					dataAL.add((String)accData.get(0));
					dataAL.add((String)accData.get(1));
					dataAL.add((String)accData.get(2));
					dataAL.add((String)accData.get(3));
				
					srNo = getVerificationFileGenerationQuery(dataAL);
					dataAL = null;

					Logger.log("File number Generated srNo : " + srNo, "Account.java", "Account", null, Logger.INFO, (String) accData.get(1));
				}

				ArrayList verificationFileGenerationDtlQuery = new ArrayList();

				verificationFileGenerationDtlQuery = getVerificationFileGenerationDetailQuery(srNo, (String)accData.get(x), (String)accData.get(x+4), (String)accData.get(1)); //ACH ID , amount

				if(verificationFileGenerationDtlQuery != null)
				{
					Logger.log("Transaction File Generated insert Query : " + (String) verificationFileGenerationDtlQuery.get(0) + "  \n  params : "+ (ArrayList) verificationFileGenerationDtlQuery.get(1),"Account.java", "Account", null, Logger.INFO, (String) accData.get(1));

					quries.add((String)verificationFileGenerationDtlQuery.get(0));
					paramsList.add((ArrayList)verificationFileGenerationDtlQuery.get(1));
					paramTypesList.add((ArrayList)verificationFileGenerationDtlQuery.get(2));
				}
				
				verificationFileGenerationDtlQuery = null;
			}	

			try
			{ 
				Logger.log("updateACHAccountVerificationFileChecker Checker Final Queries : " + quries + "  \n  paramsList : " + paramsList, "Account.java", "Account", null, Logger.INFO, (String) accData.get(1));

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)accData.get(1));
				
				insertResult = srNo;
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateACHAccountVerificationFileChecker", "Account.java", "Account", t, Logger.CRITICAL, (String) accData.get(1));
				insertResult = -1;
			}

			if(insertResult == -1)
			{
				int revertResult = -1;
				
				quries			= new ArrayList();
				paramsList      = new ArrayList<ArrayList<Object>>();
				paramTypesList	= new ArrayList<ArrayList<Integer>>();

				delQry		= new StringBuffer();

				delQry.append(" DELETE FROM TransferFileGeneration							");
				delQry.append(" WHERE srno IN (												");
				delQry.append(" 		SELECT a.srno										");
				delQry.append("			FROM TransferFileGeneration a						");		
				delQry.append(" 		LEFT OUTER JOIN TransferFileGenerationDetails b		");
				delQry.append(" 		ON a.srno = b.srno									");	
				delQry.append(" 		WHERE b.srno  IS null)								");

				quries.add(delQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				paramsList.add(params);
				paramTypesList.add(paramTypes);	
					
				Logger.log("Failure Exception Query : " + delQry.toString() + "  \n  params : " + params, "Account.java", "Account", null, Logger.INFO, (String) accData.get(1));
				try 
				{
					Logger.log("Account Final Revert Queries : " + quries + "  \n  paramsList : " + paramsList, "Account.java", "Account", null, Logger.INFO, (String) accData.get(1));

					revertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)accData.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in updateAccountChecker", "Account.java", "Account", t, Logger.CRITICAL, (String) accData.get(1));
					revertResult = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateACHAccountVerificationFileChecker", "Account.java", "Account", t, Logger.CRITICAL, (String) accData.get(1));
			insertResult = -1;
		}
		finally
		{
			delQry		   = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public int getVerificationFileGenerationQuery(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		int fileNumber 					= 1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) txnData.get(1));

		query.append(" SELECT							");  
		query.append("		max(fileNumber)				"); 
		query.append(" FROM 							"); 
		query.append(" 		TransferFileGeneration		"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	countryCode			= ?		");
		query.append(" AND	currencyCode		= ?		");
		query.append(" AND	fileType			= 'V'	");
			
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);

		try
		{			
			//Logger.log("getVerificationFileGenerationQuery query : " + query +  "  \n params:  " + params, "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getVerificationFileGenerationQuery ", "Account.java", "Account", t, Logger.CRITICAL, (String) txnData.get(1));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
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

		query.append(" INSERT INTO TransferFileGeneration	");  
		query.append("		(groupId,						"); 
		query.append("		countryCode,				"); 
		query.append("		currencyCode,				"); 
		query.append("		fileNumber,					"); 
		query.append("		fileType,						"); 
		query.append("		createdBy,					");
		query.append("		createdUlId,					");
		query.append("		createdDate ) VALUES (	");
		query.append("		?, ?, ?, ?, 'V', ?, ?, " + currentdatetime + " )");

		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		params.add((String)txnData.get(3));
		paramTypes.add(0);
		params.add(""+fileNumber);
		paramTypes.add(0);
		params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.USERID));//createdBy
		paramTypes.add(0);
		params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
		paramTypes.add(0);

		try
		{
			//Logger.log("getVerificationFileGenerationQuery query : " + query +  "  \n params:  " + params, "Account.java", "Account", null, Logger.INFO);
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
				intResult = repository.retrieveIdentityOracle(query, params, paramTypes, (String)txnData.get(1), new String [] { "SRNO" });
			else
				intResult = repository.retrieveIdentity(query, params, paramTypes,(String)txnData.get(1));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getVerificationFileGenerationQuery", "Account.java", "Account", t, Logger.CRITICAL, (String) txnData.get(1));
		}			
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}	

		return intResult;
	}
	
	public ArrayList getVerificationFileGenerationDetailQuery(int srNo, String rgtn, String amount, String groupId)
	{
		ArrayList queries 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		
		try
		{
			query.append(" INSERT INTO TransferFileGenerationDetails	");  
			query.append("		(srNo,		"); 
			query.append("		transferNo,	"); 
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
			
			//Logger.log("getVerificationFileGenerationDetailQuery query : " + query +  "  \n params:  " + params, "Account.java", "Account", null, Logger.INFO);

		}
		catch(Throwable t)
		{
			Logger.log("Error in getVerificationFileGenerationDetailQuery", "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}	

		return queries;
	}
	
	public ArrayList getACHAccVerificationMakerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
		String fileNumber 				= (String)accInfo.get(3);

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)", (String) accInfo.get(0)) + ",	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		c.reasonCode,		");//19
		query.append("		d.reasonDesc,		");//20
		query.append("		c.createdDate		");//21
		query.append(" FROM 					");
		query.append(" 		ACHAccount a		");
		query.append(" 		LEFT JOIN  PaylynxACHResponse c ON a.achAccId=c.achId	 AND c.refType='V'	");
		query.append(" 		LEFT JOIN  PaylynxACHReason d ON c.reasonCode like d.reasonCode,		     ");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		//query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	((a.recordStatus  = 'Y'			");
		query.append("			AND	a.authStatus  = 'A'))	");
		//query.append("		 OR a.authStatus  = 'U')		");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		if(!fileNumber.equals(""))
		{
			query.append(" AND a.achAccId IN							"); 
			query.append(" 		(SELECT 								"); 
			query.append("			transferNo 							"); 
			query.append(" 		FROM 									"); 
			query.append(" 			TransferFileGenerationDetails a, 	");  
			query.append(" 			TransferFileGeneration b 			"); 
			query.append(" 		WHERE  									"); 
			query.append("			a.srNo = b.srNo 					"); 
			query.append(" 		AND b.groupId		= ? 				"); 
			query.append(" 		AND b.countryCode	= ? 				"); 
			query.append("		AND b.currencyCode	= ? 				"); 
			query.append(" 		AND b.fileNumber	= ? 				"); 
			query.append(" 		AND b.fileType		= 'V')				"); 
		}

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		if(!fileNumber.equals(""))
		{
			params.add((String)accInfo.get(0));
			paramTypes.add(0);
			params.add((String)accInfo.get(1));
			paramTypes.add(0);
			params.add((String)accInfo.get(2));
			paramTypes.add(0);
			params.add((String)accInfo.get(3));
			paramTypes.add(0);
		}

		try
		{
			//Logger.log("getACHAccVerificationMakerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccVerificationMakerRecords", "Account.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
		}			
		finally
		{
			query	   = null;
			params     = null;
			paramTypes = null;			
		}

		return result;
	}
	
	public ArrayList getACHAccDeleteCheckerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)", (String) accInfo.get(0)) + ",	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName			");
		query.append(" FROM 					");
		query.append(" 		ACHAccount a,		");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		//query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	a.recordStatus  = 'D'			");
		query.append(" AND	a.authStatus	= 'U'			");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			Logger.log("getACHAccDeleteCheckerRecords" + query + " \n params : " + params, "Account.java", "Account", null, Logger.INFO, (String) accInfo.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccDeleteCheckerRecords", "Account.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getACHAccVerificationCheckerRecordsDetail(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)", (String) accInfo.get(0)) + ",	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		c.reasonCode,		");//19
		query.append("		d.reasonDesc,		");//20
		query.append("		c.createdDate		");//21
		query.append(" FROM 					");
		query.append(" 		ACHAccount a		");
		query.append(" 		LEFT JOIN  PaylynxACHResponse c ON a.achAccId=c.achId	 AND c.refType='V'	");
		query.append(" 		LEFT JOIN  PaylynxACHReason d ON c.reasonCode like d.reasonCode,		    ");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		//query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	a.recordStatus  IN ('V','I')	");
		query.append(" AND	a.authStatus	= 'U'			");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccVerificationCheckerRecordsDetail"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccVerificationCheckerRecordsDetail", "Account.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
		}			
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public ArrayList getACHAccVerificationFileMakerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,			");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)", (String) accInfo.get(0)) + ",	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName			");
		query.append(" FROM 					");
		query.append(" 		ACHAccount a,		");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		//query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	((a.recordStatus  = 'P'			");
		query.append("			AND	a.authStatus  = 'A'))	");
		//query.append("		 OR a.authStatus  = 'U')		");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 
		query.append(" AND	a.createdDate <= CONVERT(datetime,CONVERT(VARCHAR(11), GETDATE(), 106) + ' ' + ?,113) "); 
		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);
		params.add((String)accInfo.get(3));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccVerificationFileMakerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccVerificationFileMakerRecords", "Account.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
		}			
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getAccountList(String groupId, String userId,String countryCode, String recvNickName, String statusFlag, String sameBankFlag)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT													");
		query.append("		a.achAccId,											");//0
		query.append("		a.groupId,											");
		query.append("		a.userId,											");
		query.append("		a.loginId,											");
		query.append("		a.roleId,											");
		query.append("		a.countryCode,										");//5
		query.append("		a.currencyCode,										");
		query.append("		a.accountHolder,									");
		query.append("		a.bankName,											");
		query.append("		a.accountType,										");
		query.append("		a.recordStatus,										");//10
		query.append("		a.authStatus,										");//11
		query.append("		a.accountNo ,										");//12
		query.append("		a.routingNumber,									");//13
		query.append("		a.createdDate,										");//14
		query.append("		a.nickname,											");//15
		query.append("		b.achAccId	,										");//16
		query.append("		b.recvNickName,										");//17
		query.append("		CASE WHEN b.recvNickName = ? THEN 'Y' ELSE 'N' END AS instaReceiver, ");//18
		query.append("		b.isInstantTransfer,								");//19
		query.append("		a.createdDate_tz,									");//20
		query.append("		a.viaAccountId,										");//21
		query.append("		a.viaAccessToken,									");//22
		query.append("		a.viaIdPayment,										");//23
		query.append("		a.remark											");//24
		query.append(" FROM														");
		query.append("		ACHAccount a										");
		query.append("		LEFT JOIN	(SELECT DISTINCT userId,groupId,achAccId,recvNickName, isInstantTransfer ");
		query.append("		FROM VerifiedSenderReceiver) b ON a.userid = b.userId ");
		query.append("		AND a.groupid = b.groupId AND a.achAccId = b.achAccId ");
		query.append(" WHERE													 ");
		query.append("		a.groupId = ?										 ");
		//query.append(" AND	loginId = ?										 ");
		query.append(" AND	a.userId = ?										 ");
		query.append(" AND	a.countryCode = ?									 ");
		
		if(!"".equals(statusFlag))
		{
			query.append("AND a.recordStatus = ?							     ");
		}
		
		if("Y".equals(sameBankFlag))
		{
			query.append("AND a.bankName like '%ICICI BANK%'					 ");
			query.append("AND a.processType = 'SB'			 					 ");
		}
		else
		{
			query.append("AND a.processType != 'SB'			 					 ");
		}
		
		query.append(" AND	a.recordStatus NOT IN ('D')							 ");
		query.append(" 			ORDER BY a.createdDate DESC					 	 ");
				 
		params.add(recvNickName);
		paramTypes.add(0);		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);
		
		if(!"".equals(statusFlag))
		{
			params.add(statusFlag);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			
			RGUtil.decryptRowData(result, 7, 12);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupDetails", "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public int achAccountsChecker(ArrayList grpCtryCurrencyInfo) // Not used any where
	{  
		ArrayList quries	= new ArrayList();
		ArrayList<ArrayList<Object>> paramsList = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		StringBuffer updQry		= new StringBuffer();
		StringBuffer delQry		= new StringBuffer();
		int insertResult		= -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String) grpCtryCurrencyInfo.get(0));

		try
		{
			for(int x=1; x < grpCtryCurrencyInfo.size(); x = x+2)
			{
				//Logger.log("X : "+ x + " - " + (String)grpCtryCurrencyInfo.get(x+1), "achAccountsChecker.java", "achAccountsChecker", null, Logger.INFO);

				if(((String)grpCtryCurrencyInfo.get(x+2)).equals("U"))
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  ACHAccount 		");
					delQry.append("	WHERE 							");
					delQry.append("		achAccId	= ?				");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete : "+ delQry.toString() +  "  \n  params : "  + params , "achAccountsChecker.java", "achAccountsChecker", null, Logger.INFO);
				}
				else
				{
					delQry		= new StringBuffer();

					delQry.append(" DELETE FROM  ACHAccount 		");
					delQry.append("	WHERE 							");
					delQry.append("		achAccId			= (SELECT achAccId FROM ACHAccount WHERE achAccId = ? AND recordStatus  = 'U' )	");
					delQry.append("	AND	recordStatus		= 'A'	");

					quries.add(delQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("Delete Unauthorised : "+ delQry.toString() +  "  \n  params : "  + params , "achAccountsChecker.java", "achAccountsChecker", null, Logger.INFO);

					updQry		= new StringBuffer();

					updQry.append(" UPDATE  ACHAccount SET							");
					updQry.append("		recordStatus		= 'A',					");
					updQry.append("		updatedBy			= ? ,					");
					updQry.append("		updatedUlId			= ? ,					");
					updQry.append("		updatedDate			= " + currentdatetime + ",			");
					updQry.append("		authorizedBy		= ? ,					");
					updQry.append("		authorizedUlId		= ? ,					");					
					updQry.append("		authorizedDate		= " + currentdatetime + "			");
					updQry.append("	WHERE 											");
					updQry.append("		achAccId			= ?						");
					updQry.append("	AND	recordStatus		= 'U'					");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
			
					params.add((String)grpCtryCurrencyInfo.get(0));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(0));
					paramTypes.add(0);
					params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
					paramTypes.add(0);
					params.add((String)grpCtryCurrencyInfo.get(x+1));
					paramTypes.add(0);

					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					//Logger.log("update to A : "+ updQry.toString() +  "  \n  params : "  + params , "achAccountsChecker.java", "achAccountsChecker", null, Logger.INFO);
				}				
			}	

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)grpCtryCurrencyInfo.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in achAccountsChecker", "achAccountsChecker.java", "achAccountsChecker", t, Logger.CRITICAL, (String) grpCtryCurrencyInfo.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in achAccountsChecker", "achAccountsChecker.java", "achAccountsChecker", t, Logger.CRITICAL, (String) grpCtryCurrencyInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			delQry = null;
			updQry = null;
			quries	= null;
			params   = null;
			paramTypes = null;
			paramsList = null;
			paramTypesList = null;
		}

		return insertResult;
	} 

	public int rejectACHAccountVerificationChecker(ArrayList accDataDel)
	{

		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 0;
		int updateResult		                     = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String) accDataDel.get(5));
		
		for(int x=0; x < accDataDel.size()-1; x = x+5)
		{
			updQry		= new StringBuffer();

			updQry.append(" UPDATE  ACHAccount SET				");
			updQry.append("		authStatus			= ? ,		");
			updQry.append("		recordStatus		= ? ,		");
			updQry.append("		remark				= ? ,		");
			updQry.append("		updatedBy			= ? ,		");
			updQry.append("		updatedUlId			= ? ,		");
			updQry.append("		updatedDate			= " + currentdatetime + "	");	
			updQry.append("	WHERE 								");
			updQry.append("		achAccId			= ?			");

			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
				
			params.add((String)accDataDel.get(x+1));
			paramTypes.add(0);
			params.add((String)accDataDel.get(x+2));
			paramTypes.add(0);
			params.add((String)accDataDel.get(x+3));
			paramTypes.add(0);
			params.add((String)accDataDel.get(x+4));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add((String)accDataDel.get(x));
			paramTypes.add(0);				
				
			paramsList.add(params);
			paramTypesList.add(paramTypes);

		}

		try 
		{
			updateResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)accDataDel.get(5));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateACHAccountVerificationFileChecker", "Account.java", "Account", t, Logger.CRITICAL, (String) accDataDel.get(5));
			updateResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return updateResult;
	
	}

	public int  addAchRefType(ArrayList solInfoList)
	{
		ArrayList quries	            = new ArrayList();
		ArrayList<Object> params		= null;
		ArrayList<Integer> paramTypes	= null;
		StringBuffer insQuery		= new StringBuffer();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		int result		= -1;	

		int resultExists = 0;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) solInfoList.get(7));

		for(int x=0; x < solInfoList.size(); x = x+7)
		{
		
			insQuery		= new StringBuffer();		
			resultExists    = refIdExists((String)solInfoList.get(x+0),(String)solInfoList.get(7));	

			if(resultExists!=-9)
			{
				insQuery.append(" INSERT INTO PAYLYNXACHRESPONSE	");
				insQuery.append("		(refId,						");
				insQuery.append("		refType,					");
				insQuery.append("		rgtn,						");
				insQuery.append("		achId,						");
				insQuery.append("		reasonCode,					");
				insQuery.append("		createdBy,					");
				insQuery.append("		createdDate ,				");
				insQuery.append("		srDtlNo    )				");
				insQuery.append(" VALUES(							");
				insQuery.append("		? ,							");
				insQuery.append("		? ,							");
				insQuery.append("		? ,							");
				insQuery.append("		? ,							");
				insQuery.append("		? ,							");
				insQuery.append("		? ,							");
				insQuery.append("		" + currentdatetime + " ,					");
				insQuery.append("		? )							");
				
				quries.add(insQuery.toString());


				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)solInfoList.get(x+0));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+1));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+2));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+3));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+4));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+5));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+6));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);		
			}
			else
			{
				insQuery.append(" UPDATE  PAYLYNXACHRESPONSE	");
				insQuery.append(" SET							");
				insQuery.append("		reasonCode = ?,			");
				insQuery.append("		createdBy = ?,			");
				insQuery.append("		createdDate = " + currentdatetime + "	");
				insQuery.append(" WHERE	refId = ?				");
				
				quries.add(insQuery.toString());


				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();

				params.add((String)solInfoList.get(x+4));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+5));
				paramTypes.add(0);
				params.add((String)solInfoList.get(x+0));
				paramTypes.add(0);

				paramsList.add(params);
				paramTypesList.add(paramTypes);	

			}		
		}
		
		try
		{
			result = repository.executeBatch(quries, paramsList, paramTypesList, (String)solInfoList.get(7));
		}
		catch(Throwable t)
		{
			Logger.log("Error in addAchRefType", "Account.java", "Account", t, Logger.CRITICAL, (String) solInfoList.get(7));
		}			
		finally
		{
			quries			= null;
			insQuery		= null;
			params			= null;
			paramTypes		= null;
			paramsList		= null;
			paramTypesList	= null;
		}

		return result;
	}

	public int refIdExists(String refId, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer("");
		int result                      = -1;

		selectRecordQry.append(" SELECT 					 ");
		selectRecordQry.append("		refId				 ");//0
		selectRecordQry.append(" FROM 						 ");
		selectRecordQry.append("		PaylynxACHResponse	 ");
		selectRecordQry.append(" WHERE					     ");
		selectRecordQry.append("		refId =?		     ");

		params.add(refId);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9; //a refId with same details exists
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in refIdExists", "Account.java", "Account", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}		
		return result;
	}

	public ArrayList getLockedACHAccCheckerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(routingNumber,LEN(routingNumber) -3 ,4) routingNumber, 			");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(accountNo,0 ,LEN(accountNo)-3))), LEN(substring(accountNo,0 ,LEN(accountNo)-3)))+substring(accountNo,LEN(accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)", (String) accInfo.get(0)) + ",	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		c.reasonCode,		");//19
		query.append("		d.reasonDesc,		");//20
		query.append("		c.createdDate		");//21
		query.append(" FROM 					");
		query.append(" 		ACHAccount a		");
		query.append(" 		LEFT JOIN  PaylynxACHResponse c ON a.achAccId=c.achId	 AND c.refType='V' ");
		query.append(" 		LEFT JOIN  PaylynxACHReason d ON c.reasonCode like d.reasonCode,		   ");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		//query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	a.recordStatus  = 'L'			");
		query.append(" AND	a.authStatus	= 'U'			");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getLockedACHAccCheckerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLockedACHAccCheckerRecords", "Account.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
		}			
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}

	public int unlockACHAccountChecker(ArrayList accData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String) accData.get(1));
		
		try
		{
			for(int x=dataArrayStart; x < accData.size(); x = x+5)
			{
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  ACHAccount SET				");
				updQry.append("		authStatus			= ? ,		");
				updQry.append("		recordStatus		= ? ,		");
				updQry.append("		noOfAttempts		= ? ,		");
				updQry.append("		remark				= ? ,		");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedUlId			= ? ,		");
				updQry.append("		updatedDate			= " + currentdatetime + "	");	
				updQry.append("	WHERE 								");
				updQry.append("		achAccId			= ?			");

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)accData.get(x+1));
				paramTypes.add(0);
				params.add((String)accData.get(x+2));
				paramTypes.add(0);
				params.add((String)accData.get(x+4));
				paramTypes.add(0);
				params.add((String)accData.get(x+3));
				paramTypes.add(0);
				params.add((String)accData.get(0));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add((String)accData.get(x));
				paramTypes.add(0);				
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);

				//Logger.log("unlockACHAccountChecker : "+ updQry.toString() +  "  \n  params : "  + params , "Account.java", "Account", null, Logger.INFO);
			}	

			try 
			{
				//Logger.log("unlockACHAccountChecker Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "Account.java", "Account", null, Logger.INFO);

				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)accData.get(1));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in unlockACHAccountChecker", "Account.java", "Account", t, Logger.CRITICAL, (String) accData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in unlockACHAccountChecker", "Account.java", "Account", t, Logger.CRITICAL, (String) accData.get(1));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}

	public ArrayList getLockedACHAccMakerRecords(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,     		");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(routingNumber,LEN(routingNumber) -3 ,4) routingNumber, 			");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(accountNo,0 ,LEN(accountNo)-3))), LEN(substring(accountNo,0 ,LEN(accountNo)-3)))+substring(accountNo,LEN(accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)", (String) accInfo.get(0)) + ",	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName,			");
		query.append("		c.reasonCode,		");//19
		query.append("		d.reasonDesc,		");//20
		query.append("		c.createdDate		");//21
		query.append(" FROM 					");
		query.append(" 		ACHAccount a		");
		query.append(" 		LEFT JOIN  PaylynxACHResponse c ON a.achAccId=c.achId	 AND c.refType='V' ");
		query.append(" 		LEFT JOIN  PaylynxACHReason d ON c.reasonCode like d.reasonCode,		   ");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		//query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	((a.recordStatus  = 'L'			");
		query.append("			AND	a.authStatus  = 'A' AND a.noOfAttempts  = '3'))	");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.countryCode	= ?				"); 
		query.append(" AND	a.currencyCode	= ?				"); 

		query.append(" ORDER BY a.createdDate DESC, a.achAccId, a.authStatus");

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);
		params.add((String)accInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccCancelMakerRecords"+query + " \n params : " +params , "Account.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getLockedACHAccMakerRecords", "Account.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
		}			
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public ArrayList getACHAccountDetails(ArrayList achAccDtl)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		String groupId =  (String) achAccDtl.get(0);
		
		query.append(" SELECT										");	
		query.append("		a.achAccId,								");
		query.append("		a.groupId,								");
		query.append("		a.userId,								");
		query.append("		a.loginId,								");
		query.append("		a.achAccId,								");
		query.append("		a.roleId,								");
		query.append("		a.countryCode,							");
		query.append("		a.currencyCode,							");
		query.append("		a.accountHolder,						");
		query.append("		a.bankName,								");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,					");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(accountNo,0 ,LEN(accountNo)-3))), LEN(substring(accountNo,0 ,LEN(accountNo)-3)))+substring(accountNo,LEN(accountNo) -3 ,5) accountNo, 											");*/
		query.append("		a.accountNo,							"); //11
		query.append("		a.accountType,							");
		query.append("		a.authStatus,							");
		query.append("		a.recordStatus,							");
		query.append("		a.remark,								"); //15		
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 120)",groupId) + ",	"); 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.updatedDate, 120)",groupId) + ",	"); 
		query.append("		b.ssn									"); //18
		query.append(" FROM										");
		query.append("		ACHAccount a, Sender b				");
		query.append(" WHERE									");
		query.append(" 		a.groupId = b.groupId				");
		query.append(" AND	a.userId = b.userId					");
		//query.append(" AND	a.loginId = b.loginId				");
		query.append(" AND	a.groupId = ?						");
		query.append(" AND	a.countryCode = ?					");
		query.append(" AND	a.currencyCode = ?					");
		query.append(" AND	a.createdDate between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + " ");

		if(!((String)achAccDtl.get(5)).equals(""))
		{
			query.append(" AND	a.recordStatus = ?				");
		}
		if(!((String)achAccDtl.get(6)).equals(""))
		{
			query.append(" AND	a.loginId = ?						");
		}
		
		query.append(" AND a.loginId NOT LIKE 'rg^_%' ESCAPE '^'		");
		query.append(" AND a.loginId NOT LIKE '%@remit.in'			");
		query.append(" AND a.loginId NOT LIKE '%@remitguru.com'		");
		
		params.add((String)achAccDtl.get(0));
		paramTypes.add(0);
		params.add((String)achAccDtl.get(1));
		paramTypes.add(0);
		params.add((String)achAccDtl.get(2));
		paramTypes.add(0);
		params.add((String)achAccDtl.get(3));
		paramTypes.add(0);
		params.add((String)achAccDtl.get(4));
		paramTypes.add(0);

		if(!((String)achAccDtl.get(5)).equals(""))
		{
			params.add((String)achAccDtl.get(5));
			paramTypes.add(0);
		}

		if(!((String)achAccDtl.get(6)).equals(""))
		{
			params.add((String)achAccDtl.get(6));
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)achAccDtl.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccountDetails", "Account.java", "Account", t, Logger.CRITICAL, (String) achAccDtl.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	/* This method is for future use*/
	public ArrayList getACHAccountsList(String groupId, String loginId,String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT													");
		query.append("		achAccId,											");//0
		query.append("		groupId,											");
		query.append("		userId,												");
		query.append("		loginId,											");
		query.append("		roleId,												");
		query.append("		countryCode,										");//5
		query.append("		currencyCode,										");
		query.append("		accountHolder,										");
		query.append("		bankName,											");
		query.append("		accountType,										");
		query.append("		recordStatus,										");//10
		query.append("		authStatus,											");//11
		query.append("		LEFT(REPLICATE('*', LEN(substring(accountNo,0 ,LEN(accountNo)-3))), LEN(substring(accountNo,0 ,LEN(accountNo)-3)))+substring(accountNo,LEN(accountNo) -3 ,5) accountNo ,");//12
		query.append("		'*****' + substring(routingNumber,LEN(routingNumber) -3 ,4) routingNumber		");//13
		query.append(" FROM														");
		query.append("		ACHAccount											");
		query.append(" WHERE													");
		query.append("		groupId = ?											");
		query.append(" AND	loginId = ?											");
		query.append(" AND	countryCode = ?										");
		query.append(" AND	recordStatus NOT IN ('D','C')						");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(countryCode);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccountsList", "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getCustomerAccountList(ArrayList accInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();		

		query.append(" SELECT					");
		query.append("		a.achAccId,			");
		query.append("		a.groupId,			");
		query.append("		a.userId,			");
		query.append("		a.loginId,			");
		query.append("		a.roleId,			");
		query.append("		a.countryCode,		");
		query.append("		a.currencyCode,		");
		query.append("		a.accountHolder,	");
		query.append("		a.bankName,			");
		query.append("		'*****' + substring(a.routingNumber,LEN(a.routingNumber) -3 ,4) routingNumber,		");
		/*query.append("		LEFT(REPLICATE('*', LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3))), LEN(substring(a.accountNo,0 ,LEN(a.accountNo)-3)))+substring(a.accountNo,LEN(a.accountNo) -3 ,5) accountNo, 				");*/
		query.append("		a.accountNo,		");
		query.append("		a.accountType,		");	
		query.append("		a.authStatus,		");
		query.append("		a.recordStatus,		");
		query.append("		a.remark,			");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.createdDate, 106)",(String) accInfo.get(0)) + ",	");
		query.append("		b.firstName,		");
		query.append("		b.middleName,		");
		query.append("		b.lastName			");
		query.append(" FROM 					");
		query.append(" 		ACHAccount a,		");
		query.append(" 		Sender b			");
		query.append(" WHERE 								");
		query.append(" 		a.groupId = b.groupId			");
		query.append(" AND	a.userId = b.userId				");
		//query.append(" AND	a.loginId = b.loginId			");
		query.append(" AND	a.groupId		= ?				"); 
		query.append(" AND	a.loginId		= ?				");
		query.append(" ORDER BY a.createdDate desc			"); 

		params.add((String)accInfo.get(0));
		paramTypes.add(0);
		params.add((String)accInfo.get(1));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)accInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCustomerAccountList", "Account.java", "Account", t, Logger.CRITICAL, (String) accInfo.get(0));
		}			
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}

		return result;
	}
	
	public ArrayList getAccountDtls(String groupId,String achAccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		
		query.append(" SELECT					"); 
		query.append("		a.achAccID,			"); //0
		query.append("		a.groupId,     		"); 
		query.append("		a.userId,			"); 
		query.append("		a.loginId,			"); 
		query.append("		a.roleId,			"); 
		query.append("		a.countryCode,		"); //5
		query.append("		a.currencyCode,		"); 
		query.append("		a.accountHolder,	"); 
		query.append("		a.bankName,			"); 
		query.append("		a.routingNumber,	"); 
		query.append("		a.accountNo,		"); //10
		query.append("		a.accountType,		"); 
		query.append("		a.tncAgree,			"); 
		query.append("		a.creditValue,		"); 
		query.append("		a.creditValue2,		"); 
		query.append("		a.creditValue3,		"); //15
		query.append("		a.debitValue,		"); 
		query.append("		a.noOfAttempts,		"); 
		query.append("		a.authStatus,		"); 
		query.append("		a.recordStatus,		"); 
		query.append("		a.remark,			"); //20
		query.append("		a.createdBy,		");
		query.append("		a.createdDate,		");
		query.append("		a.updatedBy,		");
		query.append("		a.updatedDate,		");	
		query.append("		a.authorizedBy,		");	//25
		query.append("		a.authorizedDate,	");
		query.append("		a.processType		"); //27
		query.append(" FROM 					"); 
		query.append(" 		ACHAccount	a		"); 
		query.append(" WHERE 					"); 
		query.append("		a.groupId		= ?	");		
		query.append(" AND	a.achAccId		= ?	");		

		params.add(groupId);
		paramTypes.add(0);		
		params.add(achAccId);
		paramTypes.add(0);	

		try
		{
			//Logger.log("query : " + query +  "  params:  " + params, "RGAccount.java", "Account", null, Logger.CRITICAL);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccontDtl", "RGAccount.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
		}

		return result;
	}
	
	public int addSenderAccount(ArrayList senderAccData)
	{
		//ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime( (String) senderAccData.get(0));
		
		DecimalFormat formatter = new DecimalFormat("#0.00");
		int creditDebitNo = EnvProperties.getValue("ACH_ACC_VERIFICATION_CREDIT_COUNT",((String) senderAccData.get(0)).toUpperCase()) == null ? 1 : Integer.parseInt(""+EnvProperties.getValue("ACH_ACC_VERIFICATION_CREDIT_COUNT",((String) senderAccData.get(0)).toUpperCase()));
		
		String creditAmt 	= "0.00";
		String creditAmt2 	= "0.00";
		String creditAmt3   = "0.00";

		if(creditDebitNo == 1)
		{
			creditAmt 	= generateDebitCreditAmount();					
		}
		else if(creditDebitNo == 2)
		{
			creditAmt 	= generateDebitCreditAmount();
			creditAmt2 	= generateDebitCreditAmount();					
		}
		else if(creditDebitNo == 3)
		{
			creditAmt 	= generateDebitCreditAmount();
			creditAmt2 	= generateDebitCreditAmount();	
			creditAmt3 	= generateDebitCreditAmount();					
		}
		String debitAmt = "" + formatter.format((Double.parseDouble("" + creditAmt) + Double.parseDouble("" + creditAmt2) + Double.parseDouble("" + creditAmt3)));
		
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			insQry.append("	INSERT INTO SenderAccount(  ");
			insQry.append("		groupId,				");
			insQry.append("		userId,                 ");
			insQry.append("		loginId,				");
			insQry.append("		nickname,               ");
			insQry.append("		roleId,                 ");
			insQry.append("		countryCode,            ");
			insQry.append("		currencyCode,           ");
			insQry.append("		outwardFlag,            ");
			insQry.append("		accountHolder,          ");
			insQry.append("		bankName,               ");	
			insQry.append("		accountNo,              ");
			insQry.append("		accountType,            ");
			insQry.append("		processType,            ");
			insQry.append("		accCurrencyCode,        ");
			insQry.append("		routingNumber,          ");
			insQry.append("		transitNumber,          ");
			insQry.append("		swiftCode,              ");
			insQry.append("		iban,                   ");
			insQry.append("		bsbCode,                ");
			insQry.append("		sortCode,               ");
			insQry.append("		ifsc,					");
			insQry.append("		bankNumber,				");
			insQry.append("		branchCode,				");
			insQry.append("		bankBranch,				");
			insQry.append("		bankCity,				");
			insQry.append("		bankState,				");
			insQry.append("		bankCountry,			");
			insQry.append("		creditValue,			");
			insQry.append("		creditValue2,			");
			insQry.append("		creditValue3,			");//30
			insQry.append("		debitValue,		     	");
			insQry.append("		noOfAttempts,			");
			insQry.append("		isSwiftCodeValid,		");
			insQry.append("		isSameBank,				");
			insQry.append("		isDefaultAcc,			");
			insQry.append("		txnPurpose,				");
			insQry.append("		tncAgree,		     	");
			insQry.append("		authStatus,		     	");
			insQry.append("		recordStatus,		    ");
			insQry.append("		remark,			     	");
			insQry.append("		isActive,				");
			insQry.append("		createdBy,				");
			insQry.append("		createdDate,			");
			insQry.append(" 	createdDate_tz,			");
			insQry.append("		updatedBy,			    ");
			insQry.append("		updatedDate,		    ");
			insQry.append("		authorizedBy,		    ");
			insQry.append("		authorizedDate,		    ");
			insQry.append("		userRole,				");
			insQry.append("		processingPartner, 		");
			insQry.append("		processingMode,		    ");//50
			insQry.append("		verifiedBy,			    ");
			insQry.append("		field1,		 		    ");
			insQry.append("		field2				    ");//53
			if("OEQ".equals((String) senderAccData.get(0)))
			{
				insQry.append("		,customerAccType	");//54
			}
			insQry.append("		  )			        	");
			insQry.append("		VALUES(					");
			insQry.append("		?,						");//groupId,			
			insQry.append("		?,	    				");//userId,              
			insQry.append("		?,						");//loginId,			 
			insQry.append("		?,						");//countryCode,  
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");//20
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");	
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");//30
			insQry.append("		?,						");
			insQry.append("		?,						");	
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");	
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");//currencyCode,        
			insQry.append("		?,						");//bankName,            
			insQry.append("		?,						");//accountNo,           
			insQry.append("		?,						");//isActive,			
			insQry.append("		?,						");//createdBy,		//42	
			insQry.append("		" + currentdatetime +",	");//createdDate,	
			
			if("SQL".equals(SQLRepository.getDatabaseType((String)senderAccData.get(0)))) {
				insQry.append(" GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? , 	");
			} else {
				insQry.append(" " + currentdatetime + " , ");
			}
			
			
			insQry.append("		?,						");//updatedBy,	
			insQry.append("		" + currentdatetime +",	");//updatedDate,	
			insQry.append("		?,						");//authorizedBy,	
			insQry.append("		" + currentdatetime +",	");//authorizedDate,
			insQry.append("		?,						");
			insQry.append("		?,						");	
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");	
			insQry.append("		?						");//50
			if("OEQ".equals((String) senderAccData.get(0)))
			{
				insQry.append("		,?					"); 
			}

			insQry.append("		)						");

			params.add((String) senderAccData.get(0));//groupId
			paramTypes.add(0);
			params.add((String) senderAccData.get(1));//userId
			paramTypes.add(0);
			params.add((String) senderAccData.get(1));//loginId
			paramTypes.add(0);			
			params.add((String) senderAccData.get(3));//nickname
			paramTypes.add(0);
			params.add((String) senderAccData.get(4));//roleId
			paramTypes.add(0);
			params.add((String) senderAccData.get(5));
			paramTypes.add(0);
			params.add((String) senderAccData.get(6));
			paramTypes.add(0);
			params.add((String) senderAccData.get(7));
			paramTypes.add(0);
			params.add(encDec.encryptE(((String) senderAccData.get(8)).toUpperCase()));//accountHolder
			paramTypes.add(0);
			params.add((String) senderAccData.get(9));
			paramTypes.add(0);
			params.add(encDec.encryptE(((String) senderAccData.get(10)).toUpperCase()));
			paramTypes.add(0);
			params.add((String) senderAccData.get(11));
			paramTypes.add(0);
			params.add((String) senderAccData.get(12));
			paramTypes.add(0);
			params.add((String) senderAccData.get(13));
			paramTypes.add(0);
			params.add((String) senderAccData.get(14));
			paramTypes.add(0);
			params.add((String) senderAccData.get(15));
			paramTypes.add(0);
			params.add((String) senderAccData.get(16));
			paramTypes.add(0);
			params.add((String) senderAccData.get(17));
			paramTypes.add(0);
			params.add((String) senderAccData.get(18));
			paramTypes.add(0);
			params.add((String) senderAccData.get(19));
			paramTypes.add(0);
			params.add((String) senderAccData.get(20));
			paramTypes.add(0);
			params.add((String) senderAccData.get(21));
			paramTypes.add(0);
			params.add((String) senderAccData.get(22));
			paramTypes.add(0);
			params.add((String) senderAccData.get(23));
			paramTypes.add(0);
			params.add((String) senderAccData.get(24));
			paramTypes.add(0);
			params.add((String) senderAccData.get(25));
			paramTypes.add(0);
			params.add((String) senderAccData.get(26));
			paramTypes.add(0);
			params.add((String) senderAccData.get(27));
			paramTypes.add(0);
			params.add((String) senderAccData.get(28));
			paramTypes.add(0);
			params.add((String) senderAccData.get(29));
			paramTypes.add(0);
			params.add((String) senderAccData.get(30));
			paramTypes.add(0);
			params.add((String) senderAccData.get(31));
			paramTypes.add(0);
			params.add((String) senderAccData.get(32));
			paramTypes.add(0);
			params.add((String) senderAccData.get(33));
			paramTypes.add(0);
			params.add((String) senderAccData.get(34));
			paramTypes.add(0);
			params.add((String) senderAccData.get(35));
			paramTypes.add(0);
			params.add((String) senderAccData.get(36));
			paramTypes.add(0);
			params.add((String) senderAccData.get(37));
			paramTypes.add(0);
			params.add((String) senderAccData.get(38));
			paramTypes.add(0);
			params.add((String) senderAccData.get(39));
			paramTypes.add(0);
			params.add((String) senderAccData.get(40));
			paramTypes.add(0);
			params.add((String) senderAccData.get(1));
			paramTypes.add(0);
			
			if("SQL".equals(SQLRepository.getDatabaseType((String)senderAccData.get(0)))) {
				String timeZone_tz = "India Standard Time";
				if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
					timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
				
				params.add(timeZone_tz);
				paramTypes.add(0);
			}
			
			params.add((String) senderAccData.get(1));
			paramTypes.add(0);
			params.add((String) senderAccData.get(1));
			paramTypes.add(0);
			params.add((String) senderAccData.get(44));
			paramTypes.add(0);
			params.add((String) senderAccData.get(45));
			paramTypes.add(0);
			params.add((String) senderAccData.get(46));
			paramTypes.add(0);
			params.add((String) senderAccData.get(47));
			paramTypes.add(0);
			params.add((String) senderAccData.get(48));
			paramTypes.add(0);
			params.add((String) senderAccData.get(49));
			paramTypes.add(0);
			if("OEQ".equals((String) senderAccData.get(0)))
			{
				params.add((String) senderAccData.get(50));
				paramTypes.add(0);
			}

			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String) senderAccData.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String) senderAccData.get(0), new String [] { "sendAccId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String) senderAccData.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String) senderAccData.get(0), new String [] { "sendaccid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) senderAccData.get(0));
				
				Logger.log(" addSenderAccount insQry  : " + insQry + "\n params  : " + params + "\n insertResult  : "+ insertResult,"Account.java", "Account", null, Logger.INFO, (String) senderAccData.get(0));
				
				if(insertResult != -1)
				{
					//Send Account Addition Mail
					EventHandler eh = new EventHandler();
					eh.setGroupId((String) senderAccData.get(0));
					eh.setLoginId((String) senderAccData.get(2));
					eh.setUserId((String) senderAccData.get(1));
					eh.setSendAccountId(""+insertResult);
					
					if("RXM".equals((String)senderAccData.get(0)))
						eh.setEventName("ACCADD_"+(String) senderAccData.get(5));
					else
						eh.setEventName(Constants.ACCADD_MAIL);
						
					eh.raiseEvent();
					
					//Send Account Addition SMS
					
					if("RXM".equals((String)senderAccData.get(0)))
						eh.setEventName("ACCADD_SMS_"+(String) senderAccData.get(5));
					else
						eh.setEventName(Constants.ACCADD_SMS);
					
					eh.raiseEvent();
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addSenderAccount", "Account.java", "Account", t, Logger.CRITICAL, (String) senderAccData.get(0));
				insertResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in addSenderAccount", "Account.java", "Account", t, Logger.CRITICAL, (String) senderAccData.get(0));
			insertResult = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;
		}

		return insertResult;
	}
	
	public ArrayList getSenderAccountList(String groupId, String userId, String countryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" 	SELECT					");
		query.append("		a.sendAccId, 		");
		query.append("		a.groupId, 			");
		query.append("		a.userId,			");
		query.append("		a.roleId, 			");
		query.append("		a.countryCode, 		");
		query.append("		a.currencyCode, 	");
		query.append("		a.accCurrencyCode,	");
		query.append("		a.nickName,			");
		query.append("		a.accountHolder, 	");
		query.append("		a.bankName, 		");
		query.append("		a.accountNo,		");
		query.append(" 		a.accountType, 		");
		query.append("		a.recordStatus,		");
		query.append(" 		a.processingPartner,");
		query.append(" 		a.createdDate,		");
		query.append(" 		a.sortCode,			");//15
		query.append(" 		a.routingNumber,	");//16
		query.append(" 		a.processType,		");//17
		query.append(" 		a.field1,			");//18
		query.append(" 		a.branchCode,		");//19
		query.append(" 		a.bankBranch,		");//20
		query.append(" 		a.ifsc,				");//21
		query.append(" 		a.bankCity,			");//22
		query.append(" 		a.bankState,		");//23
		query.append(" 		a.bankCountry,		");//24
		query.append(" 		a.field2			");//25
		if("OEQ".equals(groupId))
		{
			query.append(" 		,a.customerAccType	");//26
		}
		else
			query.append(" 		,''	");//26
		query.append(" 		,a.banknumber			");//27
		query.append("	 FROM					");
		query.append(" 		SenderAccount 	a	");
		query.append("  WHERE					");
		query.append(" 		a.groupId		= ?		");
		query.append("  AND	a.userId		= ?		");
		
		if(null != countryCode && !"".equals(countryCode))
			query.append("  AND	a.countryCode = ?		");
		
		query.append("  AND	a.recordStatus = 'R'	");
		query.append("  AND	a.authStatus  = 'A'		");
		if("OEQ".equals(groupId))
		{
			query.append("  AND	a.isActive  = 'Y'		");
		}
		query.append(" ORDER BY a.createdDate DESC	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		
		if(null != countryCode && !"".equals(countryCode))
		{
			params.add(countryCode);
			paramTypes.add(0);
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result ,8, 10);
			
			//Logger.log("getSenderAccountList" + query + " \n  params : " + params, "Account.java", "Account", null, Logger.INFO, groupId);
		}			
		catch(Throwable t)
		{
			Logger.log("Error in getSenderAccountList", "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public String getUpdatedAccountBalance(String groupId, String userId, String accountNo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		String accountBalance = "";
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			accountNo = encDec.encryptString(accountNo);
		}
		catch (Throwable e) {
			// TODO: handle exception
			Logger.log("Error in encrypting AccountNumber", "Account.java", "Account", e, Logger.CRITICAL, groupId);
		}
		

		query.append(" 	SELECT						");
		query.append(" 		a.field1				");//0
		query.append("	 FROM						");
		query.append(" 		SenderAccount 	a		");
		query.append("  WHERE						");
		query.append(" 		a.groupId		= ?		");
		query.append("  AND	a.userId		= ?		");
		query.append("  AND	a.accountNo		= ?		");
		query.append("  AND	a.recordStatus = 'R'	");
		query.append("  AND	a.authStatus  = 'A'		");
		query.append(" ORDER BY a.createdDate DESC	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(accountNo);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			if(result != null && result.size() > 0)
			{
				for(int i=0;i<result.size();i++)
				{
					String [] temp	= (String [])result.get(i);	
					accountBalance = temp[0] == null ? "" : temp[0];
				}
			}
			
			//Logger.log("getSenderAccountList" + query + " \n  params : " + params, "Account.java", "Account", null, Logger.INFO, groupId);
		}			
		catch(Throwable t)
		{
			Logger.log("Error in getSenderAccountList", "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return accountBalance;
	}
	
	public ArrayList getSenderAccountData(String groupId, String userId, String sendAccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append("	SELECT					     ");
		query.append("			sendAccId, 			 ");//0
		query.append("			groupId, 			 ");
		query.append("			userId,				 ");
		query.append("			roleId, 			 ");
		query.append("			countryCode, 		 ");
		query.append("			currencyCode, 		 ");
		query.append("			accCurrencyCode,	 ");
		query.append("			outwardFlag,		 ");
		query.append("			nickName,			 ");
		query.append("			accountHolder, 		 ");//9
		query.append("			bankName, 			 ");
		query.append("			accountNo,			 ");//11
		query.append("	 		accountType, 		 ");
		query.append("			recordStatus, 		 ");
		query.append("			authStatus,   		 ");
		query.append("			routingNumber,		 ");//15
		query.append("			transitNumber,		 ");
		query.append("			swiftCode, 			 ");
		query.append("			iban,      			 ");
		query.append("			bsbCode,   			 ");
		query.append("			sortCode,  			 ");//20
		query.append("			ifsc,      			 ");
		query.append("			bankNumber,			 ");
		query.append("			branchCode,			 ");
		query.append("			bankBranch,			 ");
		query.append("			bankCity,  			 ");
		query.append("			bankState, 			 ");
		query.append("			bankCountry,     	 ");
		query.append("			isSwiftCodeValid,	 ");
		query.append("			isSameBank,  		 ");
		query.append("			isDefaultAcc,		 ");//30
		query.append("			txnPurpose,  		 ");
		query.append("			tncAgree,    		 ");
		query.append("			remark ,      		 ");
		query.append("			processType, 		 ");
		query.append("	 		processingPartner,   ");
		query.append("			isActive,      		 ");
		query.append("			verifiedBy,    		 ");
		query.append("			processingMode,		 ");
		query.append("			noOfAttempts,  		 ");//39
		query.append("			field1,				 ");//40
		query.append("			field2 	,			 ");//41
		query.append("			" + rgUtil.convertDateFormat("CONVERT(VARCHAR, createdDate, "+SQLRepository.getDateFormat(groupId)+")",groupId) + "  ");//42
		if("OEQ".equals(groupId))
		{
			query.append("			,customerAccType			 ");//43
		}
		query.append("		 FROM					 ");
		query.append("			SenderAccount 		 ");
		query.append("	WHERE						 ");
		query.append("		groupId		= ?			 ");
		query.append("	AND	userId		= ?			 ");
		query.append("	AND	sendAccId	= ?			 ");
		query.append("	AND	recordStatus = 'R'		 ");
		query.append("	AND	authStatus  = 'A' 		 ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(sendAccId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 9 ,11);
			
			//Logger.log("getSenderAccountList" + query + " \n  params : " + params, "Account.java", "Account", null, Logger.INFO, groupId);
		}			
		catch(Throwable t)
		{
			Logger.log("Error in getSenderAccountList", "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int deleteSenderAccount(String groupId, String userId, String sendAccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer delQry				= new StringBuffer();
		int deleteResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{	
			/*delQry.append(" DELETE				"); 
			delQry.append(" FROM				");
			delQry.append("  	senderAccount	");
			delQry.append(" WHERE				");
			delQry.append("		groupId   = ?	");  
			delQry.append("	AND	userId    = ?	");  
			delQry.append("	AND	sendAccId = ?	");*/
			
			delQry.append(" UPDATE senderAccount SET 		");  	
			delQry.append("		recordStatus 	= 'D',		"); 
			delQry.append("		updatedBy 		= ?,		");  
			delQry.append("		updatedUlId 	= ?,		");  
			delQry.append("		updatedDate		= " + currentdatetime + "");  
			delQry.append("	WHERE							");  
			delQry.append("		groupId   = ?				");  
			delQry.append("	AND	userId    = ?				");  
			delQry.append("	AND	sendAccId = ?				");  

			params.add(userId);
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(sendAccId);
			paramTypes.add(0);
			
			try 
			{
				deleteResult = repository.executeQuery(delQry, params, paramTypes, groupId);
				
				if(deleteResult != -1)
				{
					//Send Account deletion Mail
					EventHandler eh = new EventHandler();
					eh.setGroupId(groupId);
					eh.setUserId(userId);
					eh.setSendAccountId(sendAccId);
					eh.setEventName(Constants.ACCDEL_MAIL);
					eh.raiseEvent();
					
					//Send Account deletion SMS
					eh.setEventName(Constants.ACCDEL_SMS);
					eh.raiseEvent();
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in deleteSenderAccount", "Account.java", "Account", t, Logger.CRITICAL, groupId);
				deleteResult = -1;
			}
			finally
			{
				delQry 		= null;
				params 		= null;
				paramTypes 	= null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in deleteSenderAccount main catch", "Account.java", "Account", t, Logger.CRITICAL, groupId);
			deleteResult = -1;
		}
		finally
		{
			delQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return deleteResult;
	}
	
	public ArrayList validateBankCode(ArrayList swiftData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		try
		{
			selectQry.append("	SELECT  				");
			selectQry.append("			bankName		");
			selectQry.append("	FROM					");
			selectQry.append("			swiftMaster		");
			selectQry.append("	WHERE					");
			selectQry.append("			swiftCode 	= ?	");
			selectQry.append("	AND		countryCode	= ?	");
			
			params.add((String)swiftData.get(1));
			paramTypes.add(0);
			params.add((String)swiftData.get(2));
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)swiftData.get(0));
				
				Logger.log(" validateBankCode selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size(), "Account.java", "Account", null, Logger.INFO, (String)swiftData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in validateBankCode inner", "Account.java", "Account", t, Logger.CRITICAL, (String)swiftData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in validateBankCode", "Account.java", "Account", t, Logger.CRITICAL, (String)swiftData.get(0));
		}			
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	public ArrayList swiftCodeList(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		try
		{
			selectQry.append("	SELECT  				");
			selectQry.append("			swiftCode,		");
			selectQry.append("			bankName,		");
			selectQry.append("			countryCode		");
			selectQry.append("	FROM					");
			selectQry.append("			swiftMaster		");
			selectQry.append("	WHERE					");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				selectQry.append("	to_char(SMID)<> ' '	");
			else
				selectQry.append("	SMID <> ' '			");
			
			if(!("".equals((String)reqData.get(2))))
			{				
				selectQry.append(" AND	upper(swiftCode) 	like  ?	");
			
				params.add("%" +((String)reqData.get(2)).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			if(!("".equals((String)reqData.get(1))))
			{
				selectQry.append(" AND	countryCode	= ?			");
			
				params.add((String)reqData.get(1));
				paramTypes.add(0);
			}
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getSwiftCodeDtls inner", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSwiftCodeDtls", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
		}			
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	public ArrayList getSwiftCodeList(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		try
		{
			selectQry.append("    swiftCode, ");
			selectQry.append("    bankName, ");
			selectQry.append("    countryCode, ");
			selectQry.append("    bankAddress1, ");
			selectQry.append("    bankAddress2, ");
			selectQry.append("    bankAddress3 ");
			selectQry.append("FROM swiftMasterAU ");
			selectQry.append("	WHERE					");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)reqData.get(0))))
				selectQry.append("	to_char(SMID)<> ' '	");
			else
				selectQry.append("	SMID <> ' '			");
			
			if(!("".equals((String)reqData.get(2))))
			{				
				selectQry.append(" AND	upper(swiftCode) 	like  ?	");
			
				params.add("%" +((String)reqData.get(2)).toUpperCase().replace("_","[_]") + "%");
				paramTypes.add(0);
			}
			
			if(!("".equals((String)reqData.get(1))))
			{
				selectQry.append(" AND	countryCode	= ?			");
			
				params.add((String)reqData.get(1));
				paramTypes.add(0);
			}
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getSwiftCodeDtls inner", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSwiftCodeDtls", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
		}			
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	public ArrayList getAccountTypeList(String groupId, String countryCode, String transferType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		try
		{
			selectQry.append("	SELECT  				");
			selectQry.append("			accountType,	");
			selectQry.append("			accountTypeDesc,");
			selectQry.append("			accountTypeCode	");
			selectQry.append("	FROM					");
			selectQry.append("			AccountType		");
			selectQry.append("	WHERE					");
			selectQry.append("			isActive = 'Y'	");
			
			selectQry.append(" AND	groupId	= ?			");
			
			params.add(groupId);
			paramTypes.add(0);
			
			if(!("".equals(transferType)))
			{				
				selectQry.append(" AND	transferType = ? ");
			
				params.add(transferType);
				paramTypes.add(0);
			}
			
			if(!("".equals(countryCode)))
			{
				selectQry.append(" AND	countryCode	= ?			");
				
				params.add(countryCode);
				paramTypes.add(0);
			}
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getAccountTypeList inner", "Account.java", "Account", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAccountTypeList", "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}
	
	public ArrayList getBeneAccountTypeList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		
		try
		{
			selectQry.append("	SELECT  				");
			selectQry.append("			accountType,	");
			selectQry.append("			accountTypeDesc,");
			selectQry.append("			accountTypeCode	");
			selectQry.append("	FROM					");
			selectQry.append("			beneAccountType	");
			selectQry.append("	WHERE					");
			selectQry.append("			isActive = 'Y'	");
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getBeneAccountTypeList inner", "Account.java", "Account", t, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBeneAccountTypeList", "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			params      = null;
			paramTypes  = null;
			selectQry   = null;
		}
		
		return result;
	}

	public ArrayList checkBankAccNickname(ArrayList reqData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append(" SELECT						"); 
			selectQry.append("  	nickname,	   		 	"); // 0 
			selectQry.append("  	sendAccId	   		 	"); // 1 
			selectQry.append(" FROM							");
			selectQry.append("  	senderAccount			");
			selectQry.append(" WHERE						");
			selectQry.append("  	groupId = ?				");
			selectQry.append(" AND 	userId = ?				");		
			selectQry.append(" AND 	UPPER(nickname) = ?     ");
			//selectQry.append(" AND 	recordStatus != 'D'     ");
			
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1)); 
			paramTypes.add(0);		
			params.add((String)reqData.get(2)); 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkBankAccNickname", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkBankAccNickname", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}

	public int modifySenderAccount(ArrayList reqData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int insertResult		        = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			updQry.append(" UPDATE SenderAccount SET 		"); 
			
			updQry.append("		updatedDate	= " + currentdatetime + "");
			
			if(!"".equals((String)reqData.get(4)))
				updQry.append("		,accountHolder 	= ?		"); 
			
			if(!"".equals((String)reqData.get(5)))
				updQry.append("		,bankName 	  	= ?		"); 
			
			if(!"".equals((String)reqData.get(6)))
				updQry.append("		,accountNo 	  	= ?		");  
			
			if(!"".equals((String)reqData.get(7)))
				updQry.append("		,routingNumber 	= ?		");  
						
			if(!"".equals((String)reqData.get(8)))
				updQry.append("		,accountType 	= ?		");  
						
			if(!"".equals((String)reqData.get(9)))
				updQry.append("		,processType 	= ?		");  
						
			if(!"".equals((String)reqData.get(10)))
				updQry.append("		,transitNumber 	= ?		");  
						
			if(!"".equals((String)reqData.get(11)))
				updQry.append("		,swiftCode 		= ?		");  
						
			if(!"".equals((String)reqData.get(12)))
				updQry.append("		,bsbCode 		= ?		");  
						
			if(!"".equals((String)reqData.get(13)))
				updQry.append("		,iban 			= ?		"); 
			
			if(!"".equals((String)reqData.get(14)))
				updQry.append("		,sortCode 		= ?		");  
						
			if(!"".equals((String)reqData.get(15)))
				updQry.append("		,ifsc 			= ?		");  			
			
			if(!"".equals((String)reqData.get(16)))
				updQry.append("		,bankNumber 	= ?		"); 			
			
			if(!"".equals((String)reqData.get(17)))
				updQry.append("		,branchCode 	= ?		"); 			
			
			if(!"".equals((String)reqData.get(18)))
				updQry.append("		,bankCity 		= ?		"); 
			
			if(!"".equals((String)reqData.get(19)))
				updQry.append("		,bankState 		= ?		"); 
			
			if(!"".equals((String)reqData.get(20)))
				updQry.append("		,bankBranch 	= ?		"); 
			
			if(!"".equals((String)reqData.get(23)))
				updQry.append("		,field1 	= ?			"); 			
			
			if(!"".equals((String)reqData.get(24)))
				updQry.append("		,recordStatus 	= ?		"); 
						
			updQry.append("		,updatedBy 		= ?			");  
									
			updQry.append("	WHERE							");  
			updQry.append("		groupId  = ?				");  
			updQry.append("	AND	userId   = ?				"); 
			updQry.append("	AND	sendAccId = ?				");  
			
			if(!"".equals((String)reqData.get(4)))
			{
				params.add(encDec.encryptE(((String)reqData.get(4)).toUpperCase()));  //accountHolder
				paramTypes.add(0);	
			}
			
			if(!"".equals((String)reqData.get(5)))
			{
				params.add((String)reqData.get(5));  //bankName
				paramTypes.add(0);	
			}
			
			if(!"".equals((String)reqData.get(6)))
			{
				params.add(encDec.encryptE(((String)reqData.get(6)).toUpperCase()));  //accountNo
				paramTypes.add(0);
			}
			
			if(!"".equals((String)reqData.get(7)))
			{
				params.add((String)reqData.get(7));  //routingNumber
				paramTypes.add(0);
			}
						
			if(!"".equals((String)reqData.get(8)))
			{
				params.add((String)reqData.get(8));  //accountType
				paramTypes.add(0);
			}
						
			if(!"".equals((String)reqData.get(9)))
			{
				params.add((String)reqData.get(9));  //processType
				paramTypes.add(0);
			}
										
			if(!"".equals((String)reqData.get(10)))
			{
				params.add((String)reqData.get(10));  //transitNumber
				paramTypes.add(0);
			}
						
			if(!"".equals((String)reqData.get(11)))
			{
				params.add((String)reqData.get(11));  //swiftCode
				paramTypes.add(0);
			} 
						
			if(!"".equals((String)reqData.get(12)))
			{
				params.add((String)reqData.get(12));  //bsbCode
				paramTypes.add(0);
			}  
						
			if(!"".equals((String)reqData.get(13)))
			{
				params.add((String)reqData.get(13));  //iban
				paramTypes.add(0);
			}				
			
			if(!"".equals((String)reqData.get(14)))
			{
				params.add((String)reqData.get(14));  //sortCode
				paramTypes.add(0);
			}
									
			if(!"".equals((String)reqData.get(15)))
			{
				params.add((String)reqData.get(15));  //ifsc
				paramTypes.add(0);
			}
			
			if(!"".equals((String)reqData.get(16)))
			{
				params.add((String)reqData.get(16));  //bankNumber
				paramTypes.add(0);
			}			
			
			if(!"".equals((String)reqData.get(17)))
			{
				params.add((String)reqData.get(17));  //branchCode
				paramTypes.add(0);
			}		
			
			if(!"".equals((String)reqData.get(18)))
			{
				params.add((String)reqData.get(18));  //bankCity
				paramTypes.add(0);
			}
			
			if(!"".equals((String)reqData.get(19)))
			{
				params.add((String)reqData.get(19));  //bankState
				paramTypes.add(0);
			}
						
			if(!"".equals((String)reqData.get(20)))
			{
				params.add((String)reqData.get(20));  //bankBranch
				paramTypes.add(0);
			}
				
			if(!"".equals((String)reqData.get(23)))
			{
				params.add((String)reqData.get(23));  //field1
				paramTypes.add(0);
			}			
		
			if(!"".equals((String)reqData.get(24)))
			{
				params.add((String)reqData.get(24));  //recordStatus
				paramTypes.add(0);
			}
			
			params.add((String)reqData.get(1));  //updatedBy
			paramTypes.add(0);			
			params.add((String)reqData.get(0));  //groupId
			paramTypes.add(0);				
			params.add((String)reqData.get(1));  //userId
			paramTypes.add(0);			
			params.add((String)reqData.get(22));  //sendAccId
			paramTypes.add(0);	
						  
			if(!"".equals((String)reqData.get(3)))
			{
				updQry.append("	AND	nickname = ?				"); 
				
				params.add(((String)reqData.get(3)).toUpperCase());  //nickname
				paramTypes.add(0);
			}
		
			try 
			{
				insertResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));	
				
				if(insertResult != -1)
				{
					//Send Account Addition Mail
					EventHandler eh = new EventHandler();
					eh.setGroupId((String) reqData.get(0));
					eh.setLoginId((String) reqData.get(2));
					eh.setUserId((String) reqData.get(1));
					eh.setSendAccountId(""+(String) reqData.get(22));
					
					eh.setEventName("ACCMODIFY_MAIL");						
					eh.raiseEvent();
					
					//Send Account Addition SMS
					
					eh.setEventName("ACCMODIFY_SMS");					
					eh.raiseEvent();
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifySenderAccount inner catch", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifySenderAccount outer catch", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int modifyACHAccount(ArrayList senderACHAccountAddRequestDTO)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int insertResult		        = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)senderACHAccountAddRequestDTO.get(0));

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			updQry.append(" UPDATE ACHAccount SET 			");  	
			updQry.append("		accountHolder 	= ?,		");  
			updQry.append("		bankName 	  	= ?,		");  
			updQry.append("		accountNo 	  	= ?,		");  
			updQry.append("		routingNumber 	= ?,		");  
			updQry.append("		accountType 	= ?,		");  
			updQry.append("		processType 	= ?,		");  
			updQry.append("		updatedBy 		= ?,		");  
			updQry.append("		updatedUlId 	= ?,		");  
			updQry.append("		updatedDate		= " + currentdatetime + "");  
			updQry.append("	WHERE							");  
			updQry.append("		groupId  = ?				");  
			updQry.append("	AND	userId   = ?				");  
			updQry.append("	AND	achAccId = ?				");  
			
			params.add(encDec.encryptE(((String)senderACHAccountAddRequestDTO.get(4)).toUpperCase()));  //accountHolder
			paramTypes.add(0);				
			params.add((String)senderACHAccountAddRequestDTO.get(5));  //bankName
			paramTypes.add(0);				
			params.add(encDec.encryptE(((String)senderACHAccountAddRequestDTO.get(6)).toUpperCase()));  //accountNo
			paramTypes.add(0);			
			params.add((String)senderACHAccountAddRequestDTO.get(7));  //routingNumber
			paramTypes.add(0);	
			params.add((String)senderACHAccountAddRequestDTO.get(8));  //accountType
			paramTypes.add(0);	
			params.add((String)senderACHAccountAddRequestDTO.get(9));  //processType
			paramTypes.add(0);	
			params.add((String)senderACHAccountAddRequestDTO.get(1));  //updatedBy
			paramTypes.add(0);	
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));  //updatedUlId
			paramTypes.add(0);	
			params.add((String)senderACHAccountAddRequestDTO.get(0));  //groupId
			paramTypes.add(0);				
			params.add((String)senderACHAccountAddRequestDTO.get(1));  //userId
			paramTypes.add(0);	
			params.add(((String)senderACHAccountAddRequestDTO.get(3)).toUpperCase());  //achAccId
			paramTypes.add(0);		

			try 
			{
				insertResult = repository.executeQuery(updQry, params, paramTypes,(String)senderACHAccountAddRequestDTO.get(0));				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyACHAccount inner catch", "Account.java", "Account", t, Logger.CRITICAL, (String)senderACHAccountAddRequestDTO.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyACHAccount outer catch", "Account.java", "Account", t, Logger.CRITICAL, (String)senderACHAccountAddRequestDTO.get(0));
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
	
	public int deleteACHAccount(String groupId, String userId, String achAccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int deleteResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{
			updQry.append(" UPDATE ACHAccount SET 			");  	
			updQry.append("		recordStatus 	= 'D',		"); 
			updQry.append("		updatedBy 		= ?,		");  
			updQry.append("		updatedUlId 	= ?,		");  
			updQry.append("		updatedDate		= " + currentdatetime + "");  
			updQry.append("	WHERE							");  
			updQry.append("		groupId  = ?				");  
			updQry.append("	AND	userId   = ?				");  
			updQry.append("	AND	achAccId = ?				");  
			
			params.add(userId);
			paramTypes.add(0);	
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId);
			paramTypes.add(0);
			params.add(achAccId);
			paramTypes.add(0);
			
			try 
			{
				deleteResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				
				if (deleteResult != -1)
				{
					//Delete ACH Account SMS and Mail Event
					EventHandler eh = new EventHandler();
					eh.setGroupId(groupId);
					eh.setLoginId(userId);
					eh.setUserId(userId);
					eh.setEventName(Constants.ACHACCDEL_MAIL);
					eh.raiseEvent();
					
					eh.setEventName(Constants.ACHACCDEL_SMS);
					eh.raiseEvent();
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in deleteACHAccount", "Account.java", "Account", t, Logger.CRITICAL, groupId);
				deleteResult = -1;
			}
			finally
			{
				updQry 		= null;
				params 		= null;
				paramTypes 	= null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in deleteACHAccount main catch", "Account.java", "Account", t, Logger.CRITICAL, groupId);
			deleteResult = -1;
		}
		finally
		{
			updQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return deleteResult;
	}


	public ArrayList getAbroadBankList(ArrayList bankData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer("");
	 
		selectRecordQry.append(" SELECT 				 ");
		 
		 if("CA".equals((String)bankData.get(1)))
		 {	
			 selectRecordQry.append("		a.fiName		 ");//0
			 selectRecordQry.append(" FROM 					 ");
			 selectRecordQry.append("		AchBank	a	 	 ");				
			 selectRecordQry.append(" WHERE					 ");
			 selectRecordQry.append("	  a.countrycode = ?	 ");
			 selectRecordQry.append(" AND a.fiName LIKE ?	 ");
		 }
		 else
		 {
			 selectRecordQry.append("		a.bankName	 	 ");//0
			 selectRecordQry.append(" FROM 				 	 ");
			 selectRecordQry.append("		SwiftMaster a 	 ");		
			 selectRecordQry.append(" WHERE					 ");
			 selectRecordQry.append("	  a.countrycode = ?	 ");
			 selectRecordQry.append(" AND a.bankName LIKE ?	 ");
		 }
		 
		params.add((String)bankData.get(1));
		paramTypes.add(0);
		params.add(((String)bankData.get(2)).toUpperCase().replace("_","[_]") + "%");
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,(String)bankData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAbroadBankList", "RGAccount.java", "Account", t, Logger.CRITICAL,(String)bankData.get(0));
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


	public ArrayList getRoutingList(ArrayList bankData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer("");
	 		 
		selectRecordQry.append(" SELECT						");
		selectRecordQry.append("		a.routingNumber		");//0
		selectRecordQry.append(" FROM 				 	 	");
		selectRecordQry.append("		RoutingMaster a		");		
		selectRecordQry.append(" WHERE						");
		selectRecordQry.append("	  a.countryCode = ?	 	");
		selectRecordQry.append(" AND a.routingNumber LIKE ?	");
		 		 
		params.add((String)bankData.get(1));
		paramTypes.add(0);
		params.add(((String)bankData.get(2)).toUpperCase().replace("_","[_]") + "%");
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,(String)bankData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRoutingList", "RGAccount.java", "Account", t, Logger.CRITICAL,(String)bankData.get(0));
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
	
	public ArrayList getSenderAccountCount(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append("	SELECT					     		 ");
		query.append("	count(sendAccId) as accountCount 	 ");
		query.append("		 FROM							 ");
		query.append("			SenderAccount 		 		 ");
		query.append("	WHERE						 		 ");
		query.append("		groupId		= ?			 		 ");
		query.append("	AND	userId		= ?			 		 ");
		query.append("	AND	recordStatus ='R'			 	 ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getSenderAccountCount" + query + " \n  params : " + params, "Account.java", "Account", null, Logger.INFO, groupId);
		}			
		catch(Throwable t)
		{
			Logger.log("Error in getSenderAccountCount", "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getAchAccountCount(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append("	SELECT					     		 ");
		query.append("	count(achAccId) as accountCount 	 ");
		query.append("		 FROM							 ");
		query.append("			ACHAccount 		 			 ");
		query.append("	WHERE						 		 ");
		query.append("		groupId		= ?			 		 ");
		query.append("	AND	userId		= ?			 		 ");
		query.append("	AND	recordStatus  <> 'D'	 		 ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("getAchAccountCount" + query + " \n  params : " + params, "Account.java", "Account", null, Logger.INFO, groupId);
		}			
		catch(Throwable t)
		{
			Logger.log("Error in getAchAccountCount", "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int updateYodleeRequestResponse(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int insertResult		        = -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime((String)reqData.get(0));
		
		try
		{
			updQry.append("	UPDATE TxnYodleeDtls SET				");
			updQry.append("			qsRequest		= ?,			");
			updQry.append("			qsResponse		= ?,			");
			updQry.append("			qsStatus		= ?,			");
			updQry.append("    		updatedBy		= ?,			");
			updQry.append("    		updatedUlId		= ?,			");
			updQry.append("    		updatedDate		= " + currentdatetime + "    	");
			updQry.append(" WHERE									");
			updQry.append("			groupId			= ?	 		 	");//2
			updQry.append("	AND		yodleeId		= ? 			");//3
			updQry.append("	AND		userId			= ? 			");//4
			updQry.append("	AND		achAccId 		= ? 			");//5
			
			params.add((String)reqData.get(4));  //finalRequest
			paramTypes.add(0);				
			params.add((String)reqData.get(5));  //finalResponse
			paramTypes.add(0);
			params.add((String)reqData.get(6));  //finalStatus
			paramTypes.add(0);
			params.add((String)reqData.get(1));  //updatedBy
			paramTypes.add(0);	
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));  //updatedUlId
			paramTypes.add(0);
			params.add((String)reqData.get(0));  //groupId
			paramTypes.add(0);	
			params.add((String)reqData.get(3));  //yodleeId
			paramTypes.add(0);	
			params.add((String)reqData.get(1));  //userId
			paramTypes.add(0);	
			params.add((String)reqData.get(2));  //achAccId
			paramTypes.add(0);		

			try 
			{
				insertResult = repository.executeQuery(updQry, params, paramTypes,(String)reqData.get(0));				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateYodleeRequestResponse inner catch", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateYodleeRequestResponse outer catch", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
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
	
	public int updateYodleeResponse(ArrayList yodleeInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int updateResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)yodleeInfo.get(4));
		
		try
		{		
			updQry.append("    UPDATE TxnYodleeDtls SET				      ");					
			updQry.append("    			qsBankName			=?,			  ");//2
			updQry.append("    			providerAccountId	=?,			  ");//3
			updQry.append("    			updatedBy			=?,			  ");//3
			updQry.append("    			updatedUlId			=?,			  ");//3
			updQry.append("    			updatedDate		= " + currentdatetime + "   	  ");
			updQry.append("    WHERE									  ");
			updQry.append("    			groupId	=?	 		 			  ");//4
			updQry.append("    	AND		userId	=? 						  ");//5
			//updQry.append("    	AND		loginId	=? 						  ");//6
			updQry.append("    	AND		itemId	=? 						  ");//7
			updQry.append("    	AND		YodleeId=? 						  ");//8
			updQry.append("		AND		userType		= 'CUST'		  ");
			updQry.append("		AND		isActive		= 'A'			  ");			
					
			params.add((String)yodleeInfo.get(2));//bankName
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(3));//providerAccountId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(5));//updatedBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));  //updatedUlId
			paramTypes.add(0);	
			params.add((String)yodleeInfo.get(4));//groupId
			paramTypes.add(0);
			params.add((String)yodleeInfo.get(5));//userId
			paramTypes.add(0);
			//params.add((String)yodleeInfo.get(6));//loginId
			//paramTypes.add(0);
			params.add((String)yodleeInfo.get(7));//itemId
			paramTypes.add(0);	
			params.add((String)yodleeInfo.get(8));//YodleeId
			paramTypes.add(0);	

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)yodleeInfo.get(4));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateYodleeResponse", "Account.java", "Account", t, Logger.CRITICAL,(String)yodleeInfo.get(4));
				updateResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateYodleeResponse", "Account.java", "Account", t, Logger.CRITICAL,(String)yodleeInfo.get(4));
			updateResult = -1;
		}
		finally
		{	
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return updateResult;
	}
	
	public int updateACHStatus(ArrayList updData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int deleteResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)updData.get(0));
		
		try
		{
			updQry.append(" UPDATE ACHAccount SET 			");  	
			updQry.append("		recordStatus 	= 'S',		"); 
			updQry.append("		processType 	= ?,		"); 
			updQry.append("		updatedBy 		= ?,		");  
			updQry.append("		updatedUlId 	= ?,		");  
			updQry.append("		updatedDate		= " + currentdatetime + "");  
			updQry.append("	WHERE							");  
			updQry.append("		groupId  = ?				");  
			updQry.append("	AND	userId   = ?				");  
			updQry.append("	AND	achAccId = ?				");  
			
			params.add((String)updData.get(3));
			paramTypes.add(0);
			params.add((String)updData.get(1));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);	
			params.add((String)updData.get(0));
			paramTypes.add(0);
			params.add((String)updData.get(1));
			paramTypes.add(0);
			params.add((String)updData.get(2));
			paramTypes.add(0);
			
			try 
			{
				deleteResult = repository.executeQuery(updQry, params, paramTypes, (String)updData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateACHStatus", "Account.java", "Account", t, Logger.CRITICAL, (String)updData.get(0));
				deleteResult = -1;
			}
			finally
			{
				updQry 		= null;
				params 		= null;
				paramTypes 	= null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateACHStatus main catch", "Account.java", "Account", t, Logger.CRITICAL, (String)updData.get(0));
			deleteResult = -1;
		}
		finally
		{
			updQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return deleteResult;
	}
	
	public int updateACHRecordStatus(ArrayList updData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int deleteResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)updData.get(0));
		
		try
		{
			updQry.append(" UPDATE ACHAccount SET 			");  	
			updQry.append("		recordStatus 	= ?,		"); 
			updQry.append("		updatedBy 		= ?,		");  
			updQry.append("		updatedUlId 	= ?,		");  
			updQry.append("		updatedDate		= " + currentdatetime + "");  
			updQry.append("	WHERE							");  
			updQry.append("		groupId  = ?				");  
			updQry.append("	AND	userId   = ?				");  
			updQry.append("	AND	achAccId = ?				");  
			
			params.add((String)updData.get(3));
			paramTypes.add(0);
			params.add((String)updData.get(1));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);	
			params.add((String)updData.get(0));
			paramTypes.add(0);
			params.add((String)updData.get(1));
			paramTypes.add(0);
			params.add(Integer.parseInt((String)updData.get(2)));
			paramTypes.add(1);
			
			try 
			{
				deleteResult = repository.executeQuery(updQry, params, paramTypes, (String)updData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateACHRecordStatus", "Account.java", "Account", t, Logger.CRITICAL, (String)updData.get(0));
				deleteResult = -1;
			}
			finally
			{
				updQry 		= null;
				params 		= null;
				paramTypes 	= null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateACHRecordStatus main catch", "Account.java", "Account", t, Logger.CRITICAL, (String)updData.get(0));
			deleteResult = -1;
		}
		finally
		{
			updQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}

		return deleteResult;
	}

	public ArrayList getPaymentsOptions(ArrayList paymentData) {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
				
		query.append(" SELECT DISTINCT							");
		query.append("		a.sendModeCode,						");
		query.append("		a.programCode,						");
		query.append("		b.programName						");
		query.append(" FROM										");
		query.append("		GroupCurrencyRate a,				");
		query.append("      GrpCntCurSendModeProgram b			");
		query.append(" WHERE									");
		query.append("		? BETWEEN a.rangeFrom AND a.rangeTo	");
		query.append(" AND	a.groupId = ?						");
		query.append(" AND	a.recordStatus = 'A'				");
		query.append(" AND	a.groupId = b.groupId				");
		query.append(" AND	a.sendCountryCode = b.countryCode	");
		query.append(" AND	a.sendCurrencyCode = b.currencyCode	");
		query.append(" AND	a.sendModeCode = b.sendModeCode		");
		query.append(" AND	a.programCode = b.programCode		");
		query.append(" AND	a.isActive = 'Y'					");
		query.append(" AND	b.isActive = 'Y'					");
		query.append(" AND	a.sendCountryCode	= ?				");
		query.append(" AND	a.sendCurrencyCode	= ?				");
		query.append(" AND	a.recvCountryCode	= ?				");
		query.append(" AND	a.recvCurrencyCode	= ?				");

		params.add((String)paymentData.get(3));
		paramTypes.add(0);
		params.add((String)paymentData.get(0));
		paramTypes.add(0);
		params.add((String)paymentData.get(1));
		paramTypes.add(0);
		params.add((String)paymentData.get(4));
		paramTypes.add(0);
		params.add((String)paymentData.get(2));
		paramTypes.add(0);
		params.add((String)paymentData.get(5));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)paymentData.get(0));
			Logger.log("getPaymentsOptions query : " + query + " \n  params : " + params, "Account.java", "Account", null, Logger.INFO, (String)paymentData.get(0));
		}			
		catch(Throwable t)
		{
			Logger.log("Error in getPaymentsOptions", "Account.java", "Account", t, Logger.CRITICAL, (String)paymentData.get(0));
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList checkDuplicateSenderAccount(ArrayList reqData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
	
		try
		{
			
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			query.append(" 	SELECT					");
			query.append("		sendAccId 			");
			query.append("	 FROM					");
			query.append(" 		SenderAccount 		");
			query.append("  WHERE					");
			query.append(" 		groupId		= ?		");
			query.append("  AND	userId		= ?		");
			query.append("  AND	bankName 	= ?		");
			query.append("  AND	accountNo 	= ?		");

			if(null != (String)reqData.get(4) && !"".equals((String)reqData.get(4)))
			{
				query.append(" AND	nickName <> ?	");				
			}

			query.append("  AND	recordStatus <> 'D'	");
			query.append("  AND	authStatus   = 'A'	");
		
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1));
			paramTypes.add(0);
			params.add((String)reqData.get(2));
			paramTypes.add(0);
			params.add(encDec.encryptE(((String) reqData.get(3)).toUpperCase()));
			paramTypes.add(0);
			
			if(null != (String)reqData.get(4) && !"".equals((String)reqData.get(4)))
			{
				params.add((String)reqData.get(4));// 4 ,nickName		
				paramTypes.add(0);
			}
			
			try
			{
				result = repository.getRepositoryItems(query, params, paramTypes,(String)reqData.get(0));
				
				Logger.log("checkDuplicateSenderAccount" + query + " \n  params : " + params, "Account.java", "Account", null, Logger.INFO, (String)reqData.get(0));
			}			
			catch(Throwable t)
			{
				Logger.log("Error in checkDuplicateSenderAccount inner ", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
			}			
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDuplicateSenderAccount outer ", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getRoutingNumberData(String groupId, String countryCode, String routingNumber)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer("");
	 		 
		selectRecordQry.append(" SELECT						");
		selectRecordQry.append("		bankName,			");//0
		selectRecordQry.append("		branchName	,		");//1
		selectRecordQry.append("		isYodleeSupported	");//2
		selectRecordQry.append(" FROM 				 	 	");
		selectRecordQry.append("		RoutingMaster		");		
		selectRecordQry.append(" WHERE						");
		selectRecordQry.append("	  countryCode   = ?	 	");
		selectRecordQry.append(" AND  routingNumber = ?		");
		selectRecordQry.append(" AND  isActive = 'Y'		");
		 		 
		params.add(countryCode);
		paramTypes.add(0);
		params.add(routingNumber);
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRoutingNumberData", "RGAccount.java", "Account", t, Logger.CRITICAL,groupId);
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
	
	public ArrayList checkAchAccNickname(ArrayList reqData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append(" SELECT						"); 
			selectQry.append("  	nickname	   		 	"); // 0 
			selectQry.append(" FROM							");
			selectQry.append("  	ACHAccount				");
			selectQry.append(" WHERE						");
			selectQry.append("  	groupId = ?				");
			selectQry.append(" AND 	userId = ?				");		
			selectQry.append(" AND 	UPPER(nickname) = ?     ");

			if(!"".equals((String)reqData.get(0) == null ? "" : (String)reqData.get(0)) && null != ACTIVE_VIAMERICAS && !"".equals(ACTIVE_VIAMERICAS) && ACTIVE_VIAMERICAS.toUpperCase().indexOf(","+((String)reqData.get(0) == null ? "" : (String)reqData.get(0)).toUpperCase()+",") > -1)
			{
				selectQry.append(" AND 	recordStatus != 'D'  ");
			}
			
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1)); 
			paramTypes.add(0);		
			params.add((String)reqData.get(2)); 
			paramTypes.add(0);
				
			if(!"".equals((String)reqData.get(3) == null ? "" : (String)reqData.get(3)))
			{
				selectQry.append(" AND 	viaIdPayment = ?  ");
				
				params.add((String)reqData.get(3)); 
				paramTypes.add(0);
			}
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkAchAccNickname", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkAchAccNickname", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getACHAccHolderDetail(String groupId, String userId, String achAccId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT						");	
		query.append("		a.achAccId, 			");//0
		query.append("		a.accountNo, 			");//1
		query.append("		a.routingNumber, 		");//2
		query.append("		b.firstName, 			");//3
		query.append("		b.middleName, 			");//4
		query.append("		b.lastName, 			");//5
		query.append("		b.emailId,				");//6
		query.append("		c.userId,				");//7
		query.append("		c.loginid,				");//8
		query.append("		a.countryCode,			");//9
		query.append("		a.currencyCode,			");//10
		query.append("		a.accountHolder,		");//11
		query.append("		a.accountType			");//12
		query.append(" FROM							");
		query.append("		ACHAccount a, 			");
		query.append("		Sender b, UserMaster c	");
		query.append(" WHERE						");
		query.append("		a.groupId  = ?			");
		query.append(" AND	a.achAccId = ?			");
		query.append(" AND	a.userId   = ?			");
		query.append(" AND	a.groupId  = b.groupId	");
		query.append(" AND	a.userId   = b.userId	");
		query.append(" AND	a.groupId  = c.groupId	");
		query.append(" AND	a.userId   = c.userId	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(achAccId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		try
		{
			//Logger.log("getACHAccHolderDetail"+query + " \n  params : " + params, "RGAccount.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			RGUtil.decryptRowData(result, 1 ,3 ,4 ,5 ,6 ,11);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getACHAccHolderDetail", "RGAccount.java", "Account", t, Logger.CRITICAL, groupId);
		}			
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}


	public int getNoOfVerifyAttempts(String groupId, String userId, String achAccId) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		int noOfAttempts = 0;
		
		try
		{
			selectQry.append(" SELECT						"); 
			selectQry.append("  	noOfAttempts	   		"); // 0 
			selectQry.append(" FROM							");
			selectQry.append("  	ACHAccount				");
			selectQry.append(" WHERE						");
			selectQry.append("  	groupId = ?				");
			selectQry.append(" AND 	userId = ?				");	
			selectQry.append(" AND	achAccId = ?			");
			//selectQry.append(" AND	authStatus = 'A'		");
			//selectQry.append(" AND	recordStatus = 'V'		");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);		
			params.add(achAccId); 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkAchAccNickname", "Account.java", "Account", t, Logger.CRITICAL, groupId);
				
			}
			
			if(result != null && result.size() > 0)
			{
				String [] temp	= (String [])result.get(0);
					
				 noOfAttempts = Integer.parseInt(temp[0] == null ? "0" : temp[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkAchAccNickname", "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return noOfAttempts;
	}
	
	public ArrayList checkVerifiedInstantAccount(String groupId, String userId, String achAccId, String recvNickName) {
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append(" SELECT						"); 
			selectQry.append("  	userId,			   		"); // 0 
			selectQry.append("  	isInstantTransfer		"); // 1 
			selectQry.append(" FROM							");
			selectQry.append("  	VerifiedSenderReceiver	");
			selectQry.append(" WHERE						");
			selectQry.append("  	groupId = ?				");
			selectQry.append(" AND 	userId = ?				");	
			selectQry.append(" AND	achAccId = ?			");
			selectQry.append(" AND	recvNickName = ?		");
			selectQry.append(" AND	isInstantTransfer = 'Y'	");
			selectQry.append(" AND	recordStatus = 'A'		");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(userId); 
			paramTypes.add(0);		
			params.add(achAccId); 
			paramTypes.add(0);
			params.add(recvNickName); 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,groupId);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkVerifiedInstantAccount", "Account.java", "Account", t, Logger.CRITICAL, groupId);
				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkVerifiedInstantAccount", "Account.java", "Account", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	public int updateACHAccountStatus(ArrayList achAccInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int updateResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)achAccInfo.get(0));
		
		try
		{	
			updQry.append(" UPDATE	 ACHAccount	SET			"); 
			updQry.append("		   recordStatus = 'R',		"); 
			updQry.append("		   updatedBy	= ? ,		"); 
			updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
			updQry.append(" WHERE							");
			updQry.append("		groupId  = ?				");
			updQry.append(" AND	userId	 = ?				");
			updQry.append(" AND	achAccId = ?				");
			updQry.append(" AND	authStatus = 'A'			");
			updQry.append(" AND	recordStatus = 'P'			");
			updQry.append(" AND	processType = 'YODLEE'		");
			
			params.add((String)achAccInfo.get(1));
			paramTypes.add(0);
			params.add((String)achAccInfo.get(0));
			paramTypes.add(0);
			params.add((String)achAccInfo.get(1));
			paramTypes.add(0);
			params.add((String)achAccInfo.get(2));
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)achAccInfo.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateACHAccountStatus", "Account.java", "Account", t, Logger.CRITICAL,(String)achAccInfo.get(0));
				updateResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateACHAccountStatus", "Account.java", "Account", t, Logger.CRITICAL,(String)achAccInfo.get(0));
			updateResult = -1;
		}
		finally
		{	
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}
		
		return updateResult;
	}
	
	public int updateInvalidACHAccount(ArrayList achAccInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int updateResult				= -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)achAccInfo.get(0));
		
		try
		{	
			updQry.append(" UPDATE	 ACHAccount	SET			"); 
			updQry.append("		   recordStatus = 'I',		"); 
			updQry.append("		   updatedBy	= ? ,		"); 
			updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
			updQry.append(" WHERE							");
			updQry.append("		groupId  = ?				");
			updQry.append(" AND	userId	 = ?				");
			updQry.append(" AND	achAccId = ?				");
			updQry.append(" AND	authStatus = 'A'			");
			updQry.append(" AND	recordStatus = 'P'			");
			updQry.append(" AND	processType = 'YODLEE'		");
			
			params.add((String)achAccInfo.get(1));
			paramTypes.add(0);
			params.add((String)achAccInfo.get(0));
			paramTypes.add(0);
			params.add((String)achAccInfo.get(1));
			paramTypes.add(0);
			params.add((String)achAccInfo.get(2));
			paramTypes.add(0);

			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, (String)achAccInfo.get(0));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateACHAccountStatus", "Account.java", "Account", t, Logger.CRITICAL,(String)achAccInfo.get(0));
				updateResult = -1;
			}		
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateACHAccountStatus", "Account.java", "Account", t, Logger.CRITICAL,(String)achAccInfo.get(0));
			updateResult = -1;
		}
		finally
		{	
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}
		
		return updateResult;
	}
	
	public ArrayList getBankList(ArrayList bankData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer();
		 
		selectRecordQry.append(" SELECT	 DISTINCT			");
		selectRecordQry.append("		bankName			");
		selectRecordQry.append(" FROM 				 	 	");
		selectRecordQry.append("		RoutingMaster 		");		
		selectRecordQry.append(" WHERE						");
		selectRecordQry.append("	  countryCode  = ?	 	");
		selectRecordQry.append(" AND  isActive 	   = 'Y' 	");
		
		selectRecordQry.append(" AND  isYodleeSupported	= 'Y'	"); //this will return only Yodlee supported routing numbers
		
		params.add((String)bankData.get(1));
		paramTypes.add(0);
		
		if(!"".equals((String)bankData.get(2)))
		{
			selectRecordQry.append(" AND  bankName LIKE ?	");
	
			params.add("%" + ((String)bankData.get(2)).toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		selectRecordQry.append(" ORDER BY bankName ASC	 	");
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,(String)bankData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getBankList", "RGAccount.java", "Account", t, Logger.CRITICAL,(String)bankData.get(0));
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
	
	public ArrayList getRoutingNoFromBankName(String groupId, String countryCode, String bankName,String keyword)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer();
		 		 
		selectRecordQry.append(" SELECT						");
		selectRecordQry.append("		routingNumber,		");
		selectRecordQry.append("		bankName,			");
		selectRecordQry.append("		branchName			");
		selectRecordQry.append(" FROM 				 	 	");
		selectRecordQry.append("	    RoutingMaster		");		
		selectRecordQry.append(" WHERE						");
		selectRecordQry.append("	  countryCode   = ?	 	");
		selectRecordQry.append(" AND  bankName 		= ?		");
		selectRecordQry.append(" AND  isActive 		= 'Y'	");
		
		selectRecordQry.append(" AND  isYodleeSupported	= 'Y'	"); //this will return only Yodlee supported routing numbers
		
		params.add(countryCode);
		paramTypes.add(0);
		params.add(bankName);
		paramTypes.add(0);
		
		if(!"".equals(keyword))
		{
			selectRecordQry.append(" AND  routingNumber LIKE ?	");
	
			params.add("%" + keyword.toUpperCase().replace("_","[_]") + "%");
			paramTypes.add(0);
		}
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRoutingNoFromBankName", "RGAccount.java", "Account", t, Logger.CRITICAL,groupId);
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


	public ArrayList checkSameBankExist(ArrayList reqData) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			selectQry.append(" SELECT						"); 
			selectQry.append("  	nickname	   		 	"); // 0 
			selectQry.append(" FROM							");
			selectQry.append("  	ACHAccount				");
			selectQry.append(" WHERE						");
			selectQry.append("  	groupId = ?				");
			selectQry.append(" AND 	userId = ?				");		
			selectQry.append(" AND 	processType = ?    		");
			
			params.add((String)reqData.get(0));
			paramTypes.add(0);
			params.add((String)reqData.get(1)); 
			paramTypes.add(0);		
			params.add((String)reqData.get(2)); 
			paramTypes.add(0);
						
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)reqData.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in checkAchAccNickname", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkAchAccNickname", "Account.java", "Account", t, Logger.CRITICAL, (String)reqData.get(0));
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}
	
	public ArrayList getDuplicateAchAccount(ArrayList accountInfo)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();	

		try
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			selectQry.append(" SELECT				"); 
			selectQry.append("  	bankName,	    "); // 0 
			selectQry.append("  	achAccId	    "); // 1 
			selectQry.append(" FROM					");
			selectQry.append("  	ACHAccount	    ");
			selectQry.append(" WHERE				");
			selectQry.append("  	groupId = ?		");
			selectQry.append(" AND 	userId = ?		");		
			selectQry.append(" AND 	bankName = ?    ");
			selectQry.append(" AND	accountNo = ?	");
			
			if(null != (String)accountInfo.get(4) && !"".equals((String)accountInfo.get(4)))
			{
				selectQry.append(" AND	nickName <> ?	");				
			}
			
			selectQry.append("AND recordStatus NOT IN ('D')		");
			
			params.add(((String)accountInfo.get(0)).toUpperCase()); // 0  groupId
			paramTypes.add(0);
			params.add((String)accountInfo.get(1)); // 1  ,userId
			paramTypes.add(0);
			
			params.add(((String)accountInfo.get(2)).toUpperCase()); // 2  ,bankName					
			paramTypes.add(0);
			
			params.add(encDec.encryptE((String)accountInfo.get(3)));// 3  ,accNumber		
			paramTypes.add(0);
			
			if(null != (String)accountInfo.get(4) && !"".equals((String)accountInfo.get(4)))
			{
				params.add((String)accountInfo.get(4));// 4 ,nickName		
				paramTypes.add(0);
			}
			
			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,((String)accountInfo.get(0)).toUpperCase());
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getDuplicateAchAccount", "Account.java", "Account", t, Logger.CRITICAL, ((String)accountInfo.get(0)).toUpperCase());
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getDuplicateAchAccount", "Account.java", "Account", t, Logger.CRITICAL, ((String)accountInfo.get(0)).toUpperCase());
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			selectQry = null;
		}
		
		return result;
	}	
	
	public int addPlaidAccountResponse(String groupId,String userId,String loginId,String response)
	{     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insertQry			= new StringBuffer();
		int result				= -1;	
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);

		try
		{
			insertQry.append(" insert into 			"); 
			insertQry.append("  	txnplaiddtls    ");  
			insertQry.append(" ( 	groupId,		");
			insertQry.append("  	userId,			");
			insertQry.append("  	loginId	,    	");
			insertQry.append(" 		plaidResponse,	");
			insertQry.append("  	createddate,	");
			insertQry.append(" 		createdby )		");		
			insertQry.append(" values(?,?,?,?," + currentdatetime + ",?)    ");
			
			
			
			
			params.add(groupId); // 0  groupId
			paramTypes.add(0);
			params.add(userId); // 1  ,userId
			paramTypes.add(0);
			params.add(loginId); // 2  ,loginId					
			paramTypes.add(0);
			params.add(response);// 3  ,response		
			paramTypes.add(0);
			params.add(userId); // 4  ,userId
			paramTypes.add(0);
			
			try 
			{
				result = repository.executeQuery(insertQry, params, paramTypes,groupId);
				//result = repository.getRepositoryItems(selectQry);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getDuplicateAchAccount", "Account.java", "Account", t, Logger.CRITICAL, groupId);
				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getDuplicateAchAccount", "Account.java", "Account", t, Logger.CRITICAL, groupId);
			
		}
		finally
		{
			params = null;
			paramTypes = null;
			insertQry = null;
		}
		
		return result;
	}
	
	public int modifyAccFavourite(ArrayList accData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int insertResult		        = -1;	

		try
		{
			
			updQry.append(" UPDATE senderAccount SET 		");  	
			updQry.append("		favouriteFlag 	= ?,		");  
			updQry.append("		updatedBy 		= ?,		");  
			updQry.append("		updatedUlId 	= ?,		");  
			updQry.append("		updatedDate		= GETDATE() ");  
			updQry.append("	WHERE							");  
			updQry.append("		groupId  = ?				");  
			updQry.append("	AND	userId   = ?				");  
			updQry.append("	AND	sendAccId = ?				");  
			
			params.add((String)accData.get(3));  //favoritefLAG
			paramTypes.add(0);
			params.add((String)accData.get(1));  //updatedBy
			paramTypes.add(0);	
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));  //updatedUlId
			paramTypes.add(0);	
			params.add((String)accData.get(0));  //groupId
			paramTypes.add(0);				
			params.add((String)accData.get(1));  //userId
			paramTypes.add(0);	
			params.add(((String)accData.get(2)));  //sendAccId
			paramTypes.add(0);		

			try 
			{
				insertResult = repository.executeQuery(updQry, params, paramTypes,(String)accData.get(0));				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyAccFavorite inner catch", "Account.java", "Account", t, Logger.CRITICAL, (String)accData.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyAccFavorite outer catch", "Account.java", "Account", t, Logger.CRITICAL, (String)accData.get(0));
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

	public int generateVirtualAccount(ArrayList accountInfo) 
	{
		//ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) accountInfo.get(0));
		
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			insQry.append("	INSERT INTO VirtualAccount(  ");
			insQry.append("		groupId,				");
			insQry.append("		userId,                 ");
			insQry.append("		countryCode,            ");
			insQry.append("		currencyCode,           ");
			insQry.append("		bankName,               ");	
			insQry.append("		branchCode,				");
			insQry.append("		bankBranch,				");
			insQry.append("		accountNo,              ");
			insQry.append("		accType,            	");
			insQry.append("		fieldValue1,			");
			insQry.append("		fieldValue2,			");
			insQry.append("		isActive,				");
			insQry.append("		createdBy,				");
			insQry.append("		createdDate,			");
			insQry.append("		createdUlId				");
			insQry.append("		  )			        	");
			insQry.append("		VALUES(					");
			insQry.append("		?,						");//groupId,			
			insQry.append("		?,	    				");//userId,              
			insQry.append("		?,						");//loginId,			 
			insQry.append("		?,						");//countryCode,  
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		'Y',					");
			insQry.append("		?,						");
			insQry.append("		" + currentdatetime +",	");//createdDate,	
			insQry.append("		?						");
			insQry.append("		)						");

			params.add((String) accountInfo.get(0));//groupId
			paramTypes.add(0);
			params.add((String) accountInfo.get(1));//userId
			paramTypes.add(0);
			params.add((String) accountInfo.get(2));//loginId
			paramTypes.add(0);			
			params.add((String) accountInfo.get(3));//nickname
			paramTypes.add(0);
			params.add((String) accountInfo.get(4));//roleId
			paramTypes.add(0);
			params.add((String) accountInfo.get(5));
			paramTypes.add(0);
			params.add((String) accountInfo.get(6));
			paramTypes.add(0);
			params.add(encDec.encryptE(((String) accountInfo.get(7)).toUpperCase()));//accountHolder
			paramTypes.add(0);
			params.add((String) accountInfo.get(8));
			paramTypes.add(0);
			params.add((String) accountInfo.get(9));
			paramTypes.add(0);
			params.add((String) accountInfo.get(10));
			paramTypes.add(0);
			params.add((String) accountInfo.get(1));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String) accountInfo.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String) accountInfo.get(0), new String [] { "vaId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String) accountInfo.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String) accountInfo.get(0), new String [] { "vaid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) accountInfo.get(0));
				
				Logger.log(" generateVirtualAccount insQry  : " + insQry + "\n params  : " + params + "\n insertResult  : "+ insertResult,"Account.java", "Account", null, Logger.INFO, (String) accountInfo.get(0));
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in generateVirtualAccount", "Account.java", "Account", t, Logger.CRITICAL, (String) accountInfo.get(0));
				insertResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in generateVirtualAccount", "Account.java", "Account", t, Logger.CRITICAL, (String) accountInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;
		}

		return insertResult;
	}
	
	public int addVirtualAccountPassbook(ArrayList accountInfo) 
	{
		//ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) accountInfo.get(0));
		
		try
		{	
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
			
			insQry.append("	INSERT INTO VirtualAccountPassbook(  ");
			insQry.append("		groupId,				");
			insQry.append("		userId,                 ");
			insQry.append("		vaId,           		");
			insQry.append("		countryCode,            ");
			insQry.append("		currencyCode,           ");
			insQry.append("		amount,              	");	
			insQry.append("		transType,              	");	
			insQry.append("		fieldValue1,			");
			insQry.append("		fieldValue2,			");
			insQry.append("		fieldValue3,            ");
			insQry.append("		fieldValue4,            ");
			insQry.append("		fieldValue5,			");
			insQry.append("		isActive,				");
			insQry.append("		createdBy,				");
			insQry.append("		createdDate,			");
			insQry.append("		createdUlId				");
			insQry.append("		  )			        	");
			insQry.append("		VALUES(					");
			insQry.append("		?,						");//groupId,			
			insQry.append("		?,	    				");//userId,              
			insQry.append("		?,						");//vaId,			 
			insQry.append("		?,						");//countryCode,  
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		'Y',					");
			insQry.append("		?,						");
			insQry.append("		" + currentdatetime +",	");//createdDate,	
			insQry.append("		?						");
			insQry.append("		)						");

			params.add((String) accountInfo.get(0));//groupId
			paramTypes.add(0);
			params.add((String) accountInfo.get(1));//userId
			paramTypes.add(0);
			params.add((String) accountInfo.get(2));//vaId
			paramTypes.add(0);			
			params.add((String) accountInfo.get(3));//nickname
			paramTypes.add(0);
			params.add((String) accountInfo.get(4));//roleId
			paramTypes.add(0);
			params.add((String) accountInfo.get(5));
			paramTypes.add(0);
			params.add((String) accountInfo.get(6));
			paramTypes.add(0);
			params.add((String) accountInfo.get(7));//accountHolder
			paramTypes.add(0);
			params.add((String) accountInfo.get(8));
			paramTypes.add(0);
			params.add((String) accountInfo.get(9));
			paramTypes.add(0);
			params.add((String) accountInfo.get(10));
			paramTypes.add(0);
			params.add((String) accountInfo.get(1));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String) accountInfo.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String) accountInfo.get(0), new String [] { "vaId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String) accountInfo.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String) accountInfo.get(0), new String [] { "pbid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) accountInfo.get(0));
				
				Logger.log(" addVirtualAccountPassbook insQry  : " + insQry + "\n params  : " + params + "\n insertResult  : "+ insertResult,"Account.java", "Account", null, Logger.INFO, (String) accountInfo.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in addVirtualAccountPassbook", "Account.java", "Account", t, Logger.CRITICAL, (String) accountInfo.get(0));
				insertResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in addVirtualAccountPassbook", "Account.java", "Account", t, Logger.CRITICAL, (String) accountInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;
		}

		return insertResult;
	}
	
	public ArrayList getVirtualAccountsList(ArrayList bankData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer();
		 
		selectRecordQry.append(" SELECT	 					");
		selectRecordQry.append("		countryCode	,		");//0
		selectRecordQry.append("		currencyCode,		");//1
		selectRecordQry.append("		bankName,			");//2
		selectRecordQry.append("		bankBranch,			");//3
		selectRecordQry.append("		BranchCode,			");//4
		selectRecordQry.append("		accountNo,			");//5
		selectRecordQry.append("		accType,			");//6
		selectRecordQry.append("		fieldValue1,		");//7
		selectRecordQry.append("		fieldValue2,		");//8
		selectRecordQry.append("		isActive,			");//9
		selectRecordQry.append("		vaId				");//10
		selectRecordQry.append(" FROM 				 	 	");
		selectRecordQry.append("		VirtualAccount 		");		
		selectRecordQry.append(" WHERE						");
		selectRecordQry.append("	   groupId = ?	 		");
		selectRecordQry.append(" AND   userId = ?	 		");
		selectRecordQry.append(" AND  isActive 	   = 'Y' 	");
		
		if(null != bankData.get(2)  && !"".equals((String)bankData.get(2)))
		{
			selectRecordQry.append(" AND  countryCode 	   = ? 	");
		}
		
		params.add((String)bankData.get(0));
		paramTypes.add(0);
		params.add((String)bankData.get(1));
		paramTypes.add(0);
		
		if(null != bankData.get(2)  && !"".equals((String)bankData.get(2)))
		{
			params.add((String)bankData.get(2));
			paramTypes.add(0);
		}
				
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes,(String)bankData.get(0));
			rgUtil.decryptRowData(recordData, 5);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getVirtualAccountsList", "RGAccount.java", "Account", t, Logger.CRITICAL,(String)bankData.get(0));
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
	
	
	public ArrayList getVirtualAccountListBalance(ArrayList virtualData)
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{
			query.append("		SELECT	 					 										");
			query.append("			b.countryCode,													");
			query.append("			b.currencyCode,													");
			query.append("			b.bankBranch,													");
			query.append("			b.BranchCode,													");
			query.append("			b.bankName,														");
			query.append("			b.accountNo,													");
			query.append("			b.accType,														");
			query.append("			b.fieldValue1,													");
			query.append("			b.fieldValue2,													");
			query.append("			b.isActive,														");
			query.append("			b.vaId,															");
			query.append("	 		ISNULL (a.reg ,'0') as credit,									");						
			query.append("	 		ISNULL (a.txn ,'0') as inProcess,								");						
			query.append("			ISNULL (a.debitTxn ,'0') as  debit								");					
			query.append("	 FROM																	");		
			query.append("	 		VirtualAccount b LEFT JOIN										");		
			query.append("	 		(																");		
			query.append("				SELECT														");		
			query.append("	 				vaId,													");	
			query.append("					SUM(reg) reg,											");		
			query.append("	 				SUM(txn) txn,											");		
			query.append("	 				SUM(debitTxn) debitTxn									");		
			query.append("	 	FROM  (									   							");      
			query.append("	 				SELECT													");
			query.append("	 					vaId,												");
			query.append("	 					(CASE transType WHEN 'C' THEN SUM(amount) END) reg, ");
			query.append("	 					(CASE transType WHEN 'D' THEN   					");
			query.append("	 					 	(CASE 	WHEN status='I' THEN SUM(amount)		");
			query.append("	 					 	END) 											");
			query.append("	 					 END) txn, 											");		
			query.append("	 					(CASE 	WHEN status='P' THEN SUM(amount)			");		
			query.append("	 					END) debitTxn										");
			query.append("	 				FROM													");
			query.append("	 					VirtualAccountPassbook								");	
			query.append("	 				WHERE													");
			query.append("	 					groupId = ?											");	
			query.append("	 				AND userId = ?											");			
			query.append("	 				GROUP BY												");
			query.append("	 					vaId, transType, status) sheet						");
			query.append("	 			GROUP BY vaId												");
			query.append("	 		) a ON a.vaId = b.vaId											");
			query.append("	 WHERE																	");	
			query.append("	 		b.groupId = ?													");	
			query.append("	 AND		b.userId = ?												");	
			query.append("	 ORDER BY		b.createdDate desc										");

			params.add((String)virtualData.get(0));
			paramTypes.add(0);
			params.add((String)virtualData.get(1));
			paramTypes.add(0);
			params.add((String)virtualData.get(0));
			paramTypes.add(0);
			params.add((String)virtualData.get(1));
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, (String)virtualData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getVirtualAccountListBalance", "Account.java", "Account", t, Logger.CRITICAL, (String)virtualData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		rgUtil.decryptRowData(result, 5);
		
		return result;
	}
	
	public ArrayList getVirtualAccountsPassbook(ArrayList virtualData)
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{
			query.append(" SELECT                        			");
			query.append("		a.vaId,			 					");//0
			query.append("		a.countryCode,			 			");//1
			query.append("		a.currencyCode,			 			");//2
			query.append("		a.amount,			 				");//3
			query.append("		a.transType,			 			");//4
			query.append("		a.fieldValue1,			 			");//5
			query.append("		b.bankName,			 				");//6
			query.append("		b.accountNo,		 				");//7
			query.append("		a.status,			 				");//8
			query.append("		a.pbId,			 					");//9
			query.append("		a.transType,		 				");//10
			query.append("		a.fieldValue5,			 			");//11
			query.append("		a.createdDate			 			");//12
			query.append(" FROM							 			");
			query.append("		VirtualAccountPassbook  a, VirtualAccount b	");
			query.append(" WHERE					     			");
			query.append("		a.groupId 	= ?	         			");
			query.append("	AND	a.userId 	= ?	         			");
			query.append("	AND	a.vaId 		= ?	         			");
			query.append("	AND	a.vaId = b.vaId		         		");
			query.append("	AND	a.isActive = 'Y'	         		");
			query.append("	order by a.createdDate desc         		");

			params.add((String)virtualData.get(0));
			paramTypes.add(0);
			params.add((String)virtualData.get(1));
			paramTypes.add(0);
			params.add((String)virtualData.get(2));
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, (String)virtualData.get(0));
			
			rgUtil.decryptRowData(result, 7);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getVirtualAccountPassbook", "Account.java", "Account", t, Logger.CRITICAL, (String)virtualData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	
	
	public int modifyVirualAccPassbookStatus(ArrayList accData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int insertResult		        = -1;	

		try
		{
			updQry.append(" UPDATE VirtualAccountPassbook SET 	");  	
			updQry.append("		status 	= ?,					"); 
			updQry.append("		fieldValue2 	= ?,			"); 
			updQry.append("		fieldValue3 	= ?,			"); 
			updQry.append("		updatedBy 		= ?,		");  
			updQry.append("		updatedUlId 	= ?,		");  
			updQry.append("		updatedDate		= GETDATE() ");  
			updQry.append("	WHERE							");  
			updQry.append("		groupId  = ?				");  
			updQry.append("	AND	userId   = ?				");  
			updQry.append("	AND	pbId = ?					");  
			
			params.add((String)accData.get(3));  //status
			paramTypes.add(0);
			params.add((String)accData.get(4));  //fieldValue2
			paramTypes.add(0);
			params.add((String)accData.get(5));  //fieldValue3
			paramTypes.add(0);
			params.add((String)accData.get(1));  //updatedBy
			paramTypes.add(0);	
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));  //updatedUlId
			paramTypes.add(0);	
			params.add((String)accData.get(0));  //groupId
			paramTypes.add(0);				
			params.add((String)accData.get(1));  //userId
			paramTypes.add(0);	
			params.add(((String)accData.get(2)));  //sendAccId
			paramTypes.add(0);		

			try 
			{
				insertResult = repository.executeQuery(updQry, params, paramTypes,(String)accData.get(0));				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in modifyVirualAccPassbookStatus inner catch", "Account.java", "Account", t, Logger.CRITICAL, (String)accData.get(0));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyVirualAccPassbookStatus outer catch", "Account.java", "Account", t, Logger.CRITICAL, (String)accData.get(0));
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
	
	public ArrayList getVirtualAccountsPassbookDtls(ArrayList virtualData)
	{
		SQLRepository repository = new RGUtil().getRepositoryObject();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		try
		{
			query.append(" SELECT                        			");
			query.append("		a.amount,			 				");//0
			query.append("		a.currencyCode,			 			");//1
			query.append("		a.vaId,			 					");//2
			query.append("		a.fieldValue1,			 			");//3
			query.append("		a.fieldValue2,			 			");//4
			query.append("		a.fieldValue3,			 			");//5
			query.append("		a.fieldValue4,		 				");//6
			query.append("		a.countryCode,			 			");//7
			query.append("		b.bankName,			 				");//8
			query.append("		b.accountNo		 					");//9
			query.append(" FROM							 			");
			query.append("		VirtualAccountPassbook a,			");
			query.append("		VirtualAccount b					");
			query.append(" WHERE					     			");
			query.append("		a.groupId 	= ?	         			");
			query.append("	AND	a.userId 	= ?	         			");
			query.append("	AND	a.pbId 		= ?	         			");
			query.append("	AND	a.vaId = b.vaId		         		");
			//query.append("	AND	a.isActive = 'Y'	         		");

			params.add((String)virtualData.get(0));
			paramTypes.add(0);
			params.add((String)virtualData.get(1));
			paramTypes.add(0);
			params.add((String)virtualData.get(2));
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(query, params, paramTypes, (String)virtualData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getVirtualAccountsPassbookDtls", "Account.java", "Account", t, Logger.CRITICAL, (String)virtualData.get(0));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}
		
		return result;
	}
	
	public int addDebitVirtualAccount(ArrayList accountInfo) 
	{
		//ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String) accountInfo.get(0));

		try
		{	
			insQry.append("	INSERT INTO VirtualAccountPassbook(  ");
			insQry.append("		groupId,				");
			insQry.append("		userId,                 ");
			insQry.append("		vaId,          	  		");
			insQry.append("		countryCode,            ");
			insQry.append("		currencyCode,           ");
			insQry.append("		amount,               	");	
			insQry.append("		fieldValue1,			");
			insQry.append("		fieldValue2,			");
			insQry.append("		fieldValue3,			");
			insQry.append("		fieldValue4,			");
			insQry.append("		fieldValue5,			");
			insQry.append("		transType,				");
			insQry.append("		status,					");
			insQry.append("		isActive,				");
			insQry.append("		createdBy,				");
			insQry.append("		createdDate,			");
			insQry.append("		createdUlId				");
			insQry.append("		  )			        	");
			insQry.append("		VALUES(					");
			insQry.append("		?,						");//groupId,			
			insQry.append("		?,	    				");//userId,              
			insQry.append("		?,						");//loginId,			 
			insQry.append("		?,						");//countryCode,  
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		?,						");
			insQry.append("		'D',					");
			insQry.append("		'I',					");
			insQry.append("		'Y',					");
			insQry.append("		?,						");
			insQry.append("		" + currentdatetime +",	");//createdDate,	
			insQry.append("		?						");
			insQry.append("		)						");

			params.add((String) accountInfo.get(0));//groupId
			paramTypes.add(0);
			params.add((String) accountInfo.get(1));//userId
			paramTypes.add(0);
			params.add((String) accountInfo.get(2));//loginId
			paramTypes.add(0);			
			params.add((String) accountInfo.get(3));//nickname
			paramTypes.add(0);
			params.add((String) accountInfo.get(4));//roleId
			paramTypes.add(0);
			params.add((String) accountInfo.get(5));
			paramTypes.add(0);
			params.add((String) accountInfo.get(6));
			paramTypes.add(0);
			params.add((String) accountInfo.get(7));//accountHolder
			paramTypes.add(0);
			params.add((String) accountInfo.get(8));
			paramTypes.add(0);
			params.add((String) accountInfo.get(9));
			paramTypes.add(0);
			params.add((String) accountInfo.get(10));
			paramTypes.add(0);
			params.add((String) accountInfo.get(1));
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			paramTypes.add(0);
			
			try 
			{
				if("ORACLE".equals(SQLRepository.getDatabaseType((String) accountInfo.get(0))))
					insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String) accountInfo.get(0), new String [] { "vaId" });
				else if("POSTGRE".equals(SQLRepository.getDatabaseType((String) accountInfo.get(0))))
					insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String) accountInfo.get(0), new String [] { "pbid" });
				else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) accountInfo.get(0));
				
				Logger.log(" generateVirtualAccount insQry  : " + insQry + "\n params  : " + params + "\n insertResult  : "+ insertResult,"Account.java", "Account", null, Logger.INFO, (String) accountInfo.get(0));
				
			}
			catch (Throwable t) 
			{
				Logger.log("Error in generateVirtualAccount", "Account.java", "Account", t, Logger.CRITICAL, (String) accountInfo.get(0));
				insertResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in generateVirtualAccount", "Account.java", "Account", t, Logger.CRITICAL, (String) accountInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			insQry 		= null;
		}

		return insertResult;
	}
	
	public int addRoutingMasterMissingData(ArrayList insData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		ArrayList isExistBlackListedData	= new ArrayList();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult		            = -1;

		String currentdatetime = SQLRepository.getCurrentDatetime((String) insData.get(0));
		
		try
		{
			int existReult = missingDataExists(insData);
			
			if(existReult != -9)
			{
				insQry.append(" INSERT INTO RoutingMasterMissingData	(	");
				insQry.append("		groupId,						");
				insQry.append("		countryCode,					");
				insQry.append("		routingNumber ,					");
				insQry.append("		isActive ,						");
				insQry.append("		createdDate  ,					");
				insQry.append("		createdBy  ,					");
				insQry.append("		createdUlId						");
				insQry.append("		) VALUES (						");
				insQry.append("		? , 							");
				insQry.append("		? , 							");
				insQry.append("		? , 							");
				insQry.append("		'Y' , 							");
				insQry.append("		" + currentdatetime +",			");
				insQry.append("		? ,								");
				insQry.append("		? )								");
				
				params.add((String)insData.get(0));
				paramTypes.add(0);
				params.add((String)insData.get(1));
				paramTypes.add(0);
				params.add((String)insData.get(2));
				paramTypes.add(0);
				params.add((String)insData.get(3));
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				
				try
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String) insData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String) insData.get(0), new String [] { "rmmId" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String) insData.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String) insData.get(0), new String [] { "rmid" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String) insData.get(0));
					
					Logger.log(" addRoutingMasterMissingData insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "Account.java", "Account", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addRoutingMasterMissingData inner ", "Account.java", "Account", t, Logger.CRITICAL);
					insertResult = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addRoutingMasterMissingData outer", "Account.java", "Account", t, Logger.CRITICAL);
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
	
	public int missingDataExists(ArrayList insData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer selectRecordQry	= new StringBuffer("");
		int result                      = -1;

		selectRecordQry.append(" SELECT 					     ");
		selectRecordQry.append("		routingNumber		  	 ");//0
		selectRecordQry.append(" FROM 							 ");
		selectRecordQry.append("		RoutingMasterMissingData ");
		selectRecordQry.append(" WHERE					    	 ");
		selectRecordQry.append("		groupId = ?		     	 ");
		selectRecordQry.append(" AND	countryCode = ?		     ");
		selectRecordQry.append(" AND	routingNumber = ?		 ");
		selectRecordQry.append(" AND	createdBy = ?		     ");

		params.add((String)insData.get(0));
		paramTypes.add(0);
		params.add((String)insData.get(1));
		paramTypes.add(0);
		params.add((String)insData.get(2));
		paramTypes.add(0);
		params.add((String)insData.get(3));
		paramTypes.add(0);
		
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, (String)insData.get(0));
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9; //a refId with same details exists
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in missingDataExists", "Account.java", "Account", t, Logger.CRITICAL, (String)insData.get(0));
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}		
		return result;
	}
	
}
