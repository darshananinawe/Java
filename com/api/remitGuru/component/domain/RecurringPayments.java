/*
 * @(#)RecurringPayments.java	13-July-2012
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

import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;

/**
*  Class Name:			RecurringPayments

*  Class Description:	This class use to manage RecurringPayments details.

*  Methods List:         
 
    public ArrayList getRecurringPaymentsList(String sendGroupId, String sendUserId, String sendLoginId, String sendRoleId);
	
	public int addRecurringPayments(ArrayList payments);
	
	public ArrayList getRecurringPaymentsTransactionsList(String sendGroupId,ArrayList fileInfo);
	
	public ArrayList getScheduleTxnReminderDetail(String sendGroupId, String sendUserId, String sendLoginId, String sendRoleId);
	
	public int addSchedulePayments(ArrayList payments);

	public int updateSchedulePaymentSender(String senderGroupId,String senderUserID,String senderloginID,String strId);
	
	public int updateRecurringPaymentDetails(ArrayList recurringDetails);
	
*  Method Description:	

*  List of JSPs associated with this class:	 transfer/secure/recurringPayments.jsp

*  Version:				1.00, 13-July-2012

*  Author:				Shankar
*/

public class RecurringPayments implements Serializable{
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public RecurringPayments(){

		repository = new SQLRepository();
	}
	
	public ArrayList getRecurringPaymentsList(ArrayList recData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String groupId = (String)recData.get(0);
		
		
		query.append(" SELECT				        ");  
		query.append("		a.rpId,			        "); // 0 
		query.append("		a.recvNickName,	        "); // 1 
		query.append("		a.amount,					"); // 2 
		query.append("		a.noOfTransactions,       "); // 3 
		query.append("		format(a.nextDueDate,'yyyy-MM-dd hh:mm:ss'),	"); // 4 
		query.append("		format(a.startDate,'yyyy-MM-dd hh:mm:ss'),	"); // 5
		query.append("		a.frequency,				"); // 6 
		query.append("		a.status,					"); // 7 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.rpBookingDate, "+SQLRepository.getDateFormat(groupId)+")", groupId) + ",	");	// 8
		query.append("		a.sendCurrencyCode,	    "); // 9 
		query.append("		a.exchangeRate	,    	"); // 10 
		query.append("		a.rateBlockFlag	,   	"); // 11 
		query.append("		a.favouriteFlag	,   	"); // 12 
		query.append("		a.recvCurrencyCode,	   	"); // 13 
		query.append("		a.recvFirstName	,		"); // 14
		query.append("		a.recvLastName	,		"); // 15
		query.append("		a.usrFrequency	,		"); // 16
		query.append("		a.usrNoOfTransactions,	"); // 17
		query.append("		a.txnType	,			"); // 18
		query.append("		a.uniqueRefNo			"); //19
		query.append("  FROM						"); 
		query.append("		RecurringPaymentsDetail a"); 
		query.append("  WHERE						");  
		query.append("		a.status  IN ('A','I','C') 	 ");   
		query.append("	AND	a.sendGroupId = ?	     ");  
		query.append("  AND	a.sendUserId  = ?		 ");  
		//query.append("  AND	sendLoginId = ?		");  
		query.append("  AND	a.sendRoleId  = ?		");
	
		params.add((String)recData.get(0));
		paramTypes.add(0);
		params.add((String)recData.get(1));
		paramTypes.add(0);
		params.add((String)recData.get(2));
		paramTypes.add(0);
		
		if (!((String)recData.get(5)).equals(""))										
		{															
			query.append(" AND	a.rpid = ?			");				
			
			params.add((String)recData.get(5));										
			paramTypes.add(0);										
		}
		
		if (!((String)recData.get(6)).equals(""))										
		{															
			query.append(" AND	a.favouriteFlag = ?	");				
			
			params.add((String)recData.get(6));										
			paramTypes.add(0);										
		}
		
		if (!((String)recData.get(3)).equals("") && !((String)recData.get(4)).equals(""))
		{
			query.append(" AND a.rpBookingDate BETWEEN ? AND ? ");
			
			params.add((String)recData.get(3)+" 00:00:00");
			paramTypes.add(0);
			params.add((String)recData.get(4)+" 23:59:59");
			paramTypes.add(0);
		}
		
		query.append(" ORDER BY a.rpBookingDate DESC	"); 
		
		try
		{
			//Logger.log("getRecurringPaymentsList"+query + " \n  params : " + params, "RGAccount.java", "Account", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)recData.get(0));
			
			RGUtil.decryptRowData(result, 14,15);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupDetails", "RGAccount.java", "Account", t, Logger.CRITICAL, (String)recData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int[] addRecurringPayments(ArrayList payments) {

		ArrayList<Object> params 		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes 	= new ArrayList<Integer>();
		StringBuffer insQry 			= new StringBuffer();
		int insertResult 				= -1;
		String uniqueRefNo 				= "";
		String recurringPaymentRefNo	="";
		
		String getMaxQuery = "SELECT MAX(rpId) + 1 FROM RecurringPaymentsDetail";

		try 
		{
		    ArrayList<String[]> result = repository.getRepositoryItems(new StringBuffer(getMaxQuery), (String) payments.get(0));

		    if (result != null && !result.isEmpty()) 
		    {   
		        String [] temp = (String [])result.get(0);
		        
		        uniqueRefNo = temp[0] == null ? "" : temp[0];
		        
		        recurringPaymentRefNo  = "RPID" + uniqueRefNo;
		    }
		}
		catch (Throwable t) 
		{
		    Logger.log("Error retrieving UniqueRefNo: " + t, "recurringPayments.java", "recurringPayments", t, Logger.CRITICAL, (String) payments.get(0));
		}
		 
		Logger.log("Generated recurringPaymentRefNo: " + recurringPaymentRefNo, "recurringPayments.java", "recurringPayments", null, Logger.INFO, (String) payments.get(0));

		int noOfTxn = Integer.valueOf((String) payments.get(21));
		int[] returnResult = new int[noOfTxn+1];
		
		Logger.log("addRecurringPayments noOfTxn : "+ noOfTxn, "recurringPayments.java","recurringPayments", null, Logger.INFO, (String) payments.get(0));
		String currentdatetime = SQLRepository.getCurrentDatetime((String) payments.get(0));
		try 
		{
			EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();

			String nextDueDate = "";
			for(int x=0; x < noOfTxn; x++)
			{
				 params 		= new ArrayList<Object>();
				 paramTypes 	= new ArrayList<Integer>();
				 insQry 			= new StringBuffer();
				
				if(x >= 1)
				{
					nextDueDate = getNextDueDate((String) payments.get(0), ""+returnResult[x-1], (String) payments.get(1), (String) payments.get(25));
				}
			
				Logger.log("addRecurringPayments x : "+ x, "recurringPayments.java","recurringPayments", null, Logger.INFO, (String) payments.get(0));

				insQry.append("INSERT INTO RecurringPaymentsDetail( ");
				insQry.append("	sendGroupId,       					");// 0
				insQry.append("	sendUserId ,       					");// 1
				insQry.append("	sendLoginId,       					");// 2
				insQry.append("	sendRoleId ,       					");// 3
				insQry.append("	sendCountryCode,   					");// 4
				insQry.append("	sendCurrencyCode,  					");// 5
				insQry.append("	recvCountryCode,   					");// 6
				insQry.append("	recvCurrencyCode,  					");// 7
				insQry.append("	sendModeCode,      					");// 8
				insQry.append("	programCode,       					");// 9
				insQry.append("	recvGroupId,       					");// 10 recvGroupId
				insQry.append("	recvUserId,        					");// 11 recvUserId
				insQry.append("	recvLoginId ,      					");// 12 recvLoginId
				insQry.append("	recvRoleId,        					");// 13 recvRoleId
				insQry.append("	recvNickName,      					");// 14 recvNickName
				insQry.append("	amount,           		 			");// 15 amount
				insQry.append("	achAccId,          					");// 16 acchid
				insQry.append("	routingNumber,     					");// 17
				insQry.append("	accountNo,         					");// 18
				insQry.append("	accountType,       					");// 19
				insQry.append("	bankName,          					");// 20
				insQry.append("	accountHolder,     					");// 21
				insQry.append("	promoCode,     						");// 22
				insQry.append("	exchangeRate,     					");// 23
				insQry.append("	premiumCharge,     					");// 24
				insQry.append("	noOfTransactions,  					");// 25
				insQry.append("	nextDueDate,       					");// 26
				insQry.append("	startDate,         					");// 27
				insQry.append("	frequency,         					");// 28
				insQry.append("	purpose,          	 				");// 29
				insQry.append("	personalMsg,       					");// 30
				insQry.append("	status,            					");// 31
				insQry.append("	rpBookingDate,     					");// 32
				insQry.append("	purposeDesc,     					");// 33
				insQry.append("	subPurpose,     					");// 34
				insQry.append("	subPurposeDesc,     				");// 35
				insQry.append("	receiveModeCode,     				");// 36
				insQry.append("	outwardTransactionFlag,     		");// 37
				insQry.append("	corrBankId,     					");// 38
				insQry.append("	enteredAmtCurrency,     			");// 39
				insQry.append("	rateBlockFlag,     					");// 40
				insQry.append("	recvFirstName,     					");// 
				insQry.append("	recvLastName,     					");//
				insQry.append("	recvAddress,     					");// 
				insQry.append("	recvState,     						");//
				insQry.append("	recvCity,     						");// 
				insQry.append("	recvPinCode,     					");//
				insQry.append("	recvMobileNo,     					");//
				insQry.append("	recvBankName,     					");//
				insQry.append("	recvAccNumber,     					");//
				insQry.append("	usrNoOfTransactions,     			");//
				insQry.append("	usrFrequency,     					");//
				insQry.append("	txntype,     						");//
				insQry.append("	channelId,     						");//
				insQry.append("	sourceOFFunds,     					");//
				insQry.append("	enteredAmount,     					");//
				insQry.append("	updatedBy,         					");// 1
				insQry.append("	updatedUlId,         				");
				insQry.append("	updatedDate ,           			");
				insQry.append("	UniqueRefNo )            			");
				insQry.append(" values(				     			");
				insQry.append("	?,?,?,?,?,?,?,?,?,?,	 			");// 10 ? per line
				insQry.append("	?,?,?,?,?,?,?,?,?,?,	 			");
				insQry.append("	?,?,?,?,?,?,DATEADD(day,?, ?),?,?,?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?," + currentdatetime + ",?)	"); // DATEADD(day,// 30,// " + currentdatetime + ")
				
				params.add((String) payments.get(0));// sendGroupId
				paramTypes.add(0);
				params.add((String) payments.get(1));// sendUserId
				paramTypes.add(0);
				params.add((String) payments.get(1));// loginId
				paramTypes.add(0);
				params.add((String) payments.get(2));// roleId
				paramTypes.add(0);
				params.add((String) payments.get(3));// sendCountryCode
				paramTypes.add(0);
				params.add((String) payments.get(4));// sendCurrencyCode
				paramTypes.add(0);
				params.add((String) payments.get(5));// recvCountryCode
				paramTypes.add(0);
				params.add((String) payments.get(6));// recvCurrencyCode
				paramTypes.add(0);
				params.add((String) payments.get(7));// sendModeCode
				paramTypes.add(0);
				params.add((String) payments.get(8));// programCode
				paramTypes.add(0);
				params.add((String) payments.get(0));// recvGroupId
				paramTypes.add(0);
				params.add((String) payments.get(1));// recvUserId
				paramTypes.add(0);
				params.add((String) payments.get(1));// recvLoginId
				paramTypes.add(0);
				params.add((String) payments.get(9));// recvRoleId
				paramTypes.add(0);
				params.add((String) payments.get(10));// recvNickName
				paramTypes.add(0);
				params.add((String) payments.get(11));// amount
				paramTypes.add(0);
				params.add((String) payments.get(12));// acchid
				paramTypes.add(0);
				params.add((String) payments.get(13));// routingNumber
				paramTypes.add(0);
				params.add(encDec.encryptE(((String) payments.get(14)).toUpperCase()));// accountNo
				paramTypes.add(0);
				params.add((String) payments.get(15));// accountType
				paramTypes.add(0);
				params.add((String) payments.get(16));// bankName
				paramTypes.add(0);
				params.add((String) payments.get(17));// accountHolder
				paramTypes.add(0);
				params.add((String) payments.get(18));// promocode
				paramTypes.add(0);
				params.add((String) payments.get(19));// exchangeRate
				paramTypes.add(0);
				params.add((String) payments.get(20));// premium
				paramTypes.add(0);
				params.add("1");// noOfTransaction
				paramTypes.add(0);
				params.add((String) payments.get(22));// freequency added in // nextDate 										
				paramTypes.add(1);
				
				if(x >= 1)
				{
					params.add(nextDueDate);// freequency added in // nextDate 										
					paramTypes.add(0);
				}
				else
				{
					params.add((String) payments.get(23));// startDate added in // nextdueDate
					paramTypes.add(0);
				}
				
				params.add((String) payments.get(24));// startDate
				paramTypes.add(0);
				params.add("0");// frequency
				paramTypes.add(0);
				params.add((String) payments.get(28));// purpose
				paramTypes.add(0);
				params.add((String) payments.get(26));// message
				paramTypes.add(0);
				params.add((String) payments.get(27));// status
				paramTypes.add(0);
				params.add((String) payments.get(29));// PurposeDesc
				paramTypes.add(0);
				params.add((String) payments.get(30));// SubPurpose
				paramTypes.add(0);
				params.add((String) payments.get(31));// SubPurposeDsc
				paramTypes.add(0);
				params.add((String) payments.get(32));// RecvModeCode
				paramTypes.add(0);
				params.add((String) payments.get(33));// OutwardFlag
				paramTypes.add(0);
				params.add((String) payments.get(34));// CorrBankId
				paramTypes.add(0);
				params.add((String) payments.get(35));// enteredAmtCurrency
				paramTypes.add(0);
				params.add((String) payments.get(36));// rateBlockFlag
				paramTypes.add(0);
				params.add(encDec.encryptE(((String) payments.get(37)).toUpperCase()));// recvFirstName
				paramTypes.add(0);
				params.add(encDec.encryptE(((String) payments.get(38)).toUpperCase()));// recvLastName
				paramTypes.add(0);
				params.add(encDec.encryptE(((String) payments.get(39)).toUpperCase()));// recvAddress
				paramTypes.add(0);
				params.add((String) payments.get(40));// recvState
				paramTypes.add(0);
				params.add((String) payments.get(41));// recvCity
				paramTypes.add(0);
				params.add((String) payments.get(42));// recvPinCode
				paramTypes.add(0);
				params.add(encDec.encryptE(((String) payments.get(43)).toUpperCase()));// recvMobileNo
				paramTypes.add(0);
				params.add((String) payments.get(44));// recvBankName
				paramTypes.add(0);
				params.add(encDec.encryptE(((String) payments.get(45)).toUpperCase()));// recvAccNumber
				paramTypes.add(0);
				params.add((String) payments.get(21));// usrNoOfTransactions
				paramTypes.add(0);
				params.add((String) payments.get(25));// usrFrequency
				paramTypes.add(0);
				params.add((String) payments.get(46));// txntype
				paramTypes.add(0);
				params.add((String) payments.get(47));// channelId
				paramTypes.add(0);
				params.add((String) payments.get(48));// sourceOFFunds
				paramTypes.add(0);
				params.add((String) payments.get(49));// enteredAmount
				paramTypes.add(0);
				params.add((String) payments.get(1));// updatedBy
				paramTypes.add(0);
				params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
				paramTypes.add(0);
				params.add(recurringPaymentRefNo ); // UniqueRefNo
				paramTypes.add(0);
	
				try 
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)payments.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)payments.get(0), new String [] { "RPID" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)payments.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)payments.get(0), new String [] { "RPID" });
					else
						insertResult = repository.retrieveIdentity(insQry, params,paramTypes,(String) payments.get(0));
					//Logger.log("addRecurringPayments : " + insertResult,"recurringPaymentsAddAction.jsp","recurringPaymentsAddActionError", null, Logger.INFO);
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addRecurringPayments outer try" + t,"recurringPaymentsAddAction.jsp","recurringPaymentsAddActionError", null, Logger.INFO, (String) payments.get(0));
				}
				finally
				{
					insQry 		= null;
					params 		= null;
					paramTypes 	= null;
				}
				
				returnResult[x] = insertResult;
			}
			
			returnResult[1] = Integer.parseInt(uniqueRefNo);
		} 
		catch (Throwable t)
		{
			
			Logger.log("addRecurringPayments outer catch : "+ insertResult + " " + t, "recurringPaymentsAddAction.jsp","recurringPaymentsAddActionError", null, Logger.INFO, (String) payments.get(0));
		}
		finally
		{
			insQry 		= null;
			params 		= null;
			paramTypes 	= null;
		}
		
		return returnResult;
	}
	
	
	public String getNextDueDate(String sendGroupId, String rpId, String userId,String frequency)
	{
		
		String nextDueDate = "";
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append(" SELECT				            					 "); 
		/*query.append("	(CASE                                                ");
		query.append("	     WHEN                                          	 ");
		query.append("		("+frequency+" < 30)                             ");
		query.append("	    THEN                                             ");
		query.append("		DATEADD(day,"+frequency+",nextDueDate)           ");
		query.append("	    ELSE                                             ");
		query.append("		DATEADD(month,("+frequency+"/30),nextDueDate)    ");
		query.append("	END)												 ");*/
		query.append(" nextdueDate											 "); 
		query.append(" FROM													 "); 
		query.append("		RecurringPaymentsDetail     					 ");  
		query.append(" WHERE												 ");  
		query.append("		rpid 		  = ?           					 ");  
		query.append(" AND	sendGroupId   = ?	           					 ");
		query.append(" AND	sendUserId    = ?	        					 ");
		
		params.add(rpId);
		paramTypes.add(0);
		params.add(sendGroupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
			
			if(null != result && result.size() > 0)
			{
				String[] temp = (String[]) result.get(0);
				
				nextDueDate = temp[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecurringPaymentsDetail", "getScheduleTxnReminderDetail.java", "getScheduleTxnReminderDetail", t, Logger.CRITICAL, sendGroupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return nextDueDate;
	}
	
	public ArrayList getRecurringPaymentsTransactionsList(String sendGroupId,ArrayList fileInfo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		String groupId =  (String)fileInfo.get(0);
		
			query.append(" SELECT	                     ");               
			query.append("      a.rpTxnId,			     ");  
			query.append("      a.rpId,			         ");  
			query.append("      a.serialId,			     ");  
			query.append("      a.amount,			     ");  
			query.append("      " + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.bookingDate, 106)",groupId) + ", ");  
			query.append("      a.status,			     ");  
			query.append("      a.remark,			     ");  
			query.append("      a.rgtn,				     ");  
			query.append("      b.sendLoginId,			 ");  
			query.append("      b.sendCountryCode,		 ");  
			query.append("		b.sendCurrencyCode,		 ");  
			query.append("		b.recvCountryCode,		 ");  
			query.append("		b.recvCurrencyCode,		 ");  
			query.append("		b.sendModeCode,			 ");  
			query.append("		b.programCode,			 ");  
			query.append("		b.recvNickName,			 ");  
			query.append("		b.noOfTransactions,		 ");  
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10), b.nextDueDate, 120)",groupId) + ", ");  
			query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(10), b.startDate, 120)",groupId) + ",	");  
			query.append("		b.frequency,			 ");  
			query.append("		b.status			     ");  
			query.append(" FROM 				         ");  			
			query.append("  RPTransactions a,			 ");  
			query.append("  RecurringPaymentsDetail b	 ");  
			query.append(" WHERE 				         ");  		
			query.append(" 	 a.rpId    = b.rpId			 ");  		
			query.append(" AND  b.sendGroupId = ? 		 ");    
		    
		     params.add((String)fileInfo.get(0));
		     paramTypes.add(0);
			

		 if(!((String)fileInfo.get(1)).equals(""))
		 {
			query.append(" AND	b.sendLoginId	= ?				");

			params.add(((String)fileInfo.get(1)).toUpperCase());
			paramTypes.add(0);
		  }

		  if(!((String)fileInfo.get(2)).equals(""))
		 {
			query.append(" AND	a.status	= ?				");

			params.add(((String)fileInfo.get(2)).toUpperCase());
			paramTypes.add(0);
		  }

	     if(!((String)fileInfo.get(3)).equals("")  && !(((String)fileInfo.get(4)).equals("")))
		 {			
			query.append(" AND a.bookingDate	between " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104) ",groupId) + "and " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "	 ");	
			
			params.add((String)fileInfo.get(3));
			paramTypes.add(0);
			params.add((String)fileInfo.get(4));
			paramTypes.add(0);
		 }

		  query.append(" ORDER BY	a.bookingDate DESC		");

		try
		{
			//Logger.log("shankar query : "+query + " \n params : " +result , "shankar.java", "shankar", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)fileInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecurringPaymentsTransactionsList", "Registration.java", "Registration", t, Logger.CRITICAL, (String)fileInfo.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;     
		}

		return result;
	}
	
	public ArrayList getScheduleTxnReminderDetail(String sendGroupId, String sendUserId, String sendLoginId, String sendRoleId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT				            		");  
		query.append("		strId,			            		"); // 0 
		query.append("		recvNickName,	                    "); // 1 
		query.append("		amount,								"); // 2 
		query.append("		noOfTransactions,                   "); // 3 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, nextDueDate, 106)", sendGroupId) + ",	"); // 4 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, startDate, 106)", sendGroupId) + ",	"); // 5 
		query.append("		frequency,							"); // 6 
		query.append("		status,								"); // 7 
		query.append("		srBookingDate,	                    "); // 8 
		query.append("		sendCurrencyCode	            	"); // 9 
		query.append(" FROM										"); 
		query.append("		ScheduleTxnReminderDetail          	");  
		query.append(" WHERE									");  
		query.append("		status  IN ('A','I','C')           	");  
		query.append(" AND	sendGroupId = ?	                    ");  
		query.append(" AND	sendUserId  = ?		            	");  
		//query.append(" AND	sendLoginId = ?			    		");  
		query.append(" AND	sendRoleId  = ?	                    ");
		query.append(" ORDER BY	updatedDate desc	            ");  	
					                                              
		params.add(sendGroupId);
		paramTypes.add(0);
		params.add(sendUserId);
		paramTypes.add(0);
		//params.add(sendLoginId);
		//paramTypes.add(0);
		params.add(sendRoleId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getScheduleTxnReminderDetail", "getScheduleTxnReminderDetail.java", "getScheduleTxnReminderDetail", t, Logger.CRITICAL, sendGroupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int addSchedulePayments(ArrayList payments)
	{
		
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer insQry				= new StringBuffer();
	int insertResult				= -1;	
	String currentdatetime = SQLRepository.getCurrentDatetime((String)payments.get(0));
	
	try
	{
		EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
		
		insQry.append("	INSERT INTO  ScheduleTxnReminderDetail(	 ");	
		insQry.append("	 sendGroupId,							 "); 
		insQry.append("	 sendUserId,							 "); 
		insQry.append("	 sendLoginId,							 "); 
		insQry.append("	 sendRoleId,							 "); 
		insQry.append("	 sendCountryCode,						 "); 
		insQry.append("	 sendCurrencyCode,						 "); 
		insQry.append("	 recvCountryCode,						 "); 
		insQry.append("	 recvCurrencyCode,						 "); 
		insQry.append("	 sendModeCode,							 "); 
		insQry.append("	 programCode,							 "); 
		insQry.append("	 recvGroupId,							 "); 
		insQry.append("	 recvUserId,							 "); 
		insQry.append("	 recvLoginId,							 "); 
		insQry.append("	 recvRoleId,							 "); 
		insQry.append("	 recvNickName,							 "); 
		insQry.append("	 amount,								 "); 
		insQry.append("	 bankName,								 "); 
		insQry.append("	 accountNo,								 "); 
		insQry.append("	 noOfTransactions,						 "); 
		insQry.append("	 nextDueDate,							 "); 
		insQry.append("	 startDate,								 "); 
		insQry.append("	 frequency,								 "); 
		insQry.append("	 purpose,								 "); 
		insQry.append("	 personalMsg,							 "); 
		insQry.append("	 status,								 "); 
		insQry.append("	 srBookingDate,							 "); 
		insQry.append("	 updatedBy,								 ");
		insQry.append("  updatedUlId,							 ");	
		insQry.append("	 updatedDate)							 ");	
		insQry.append("	 values(								 "); 
		insQry.append("	?,										 ");//0 sendGroupId                  
		insQry.append(" ?,										 ");//1 UserId                       
		insQry.append(" ?,										 ");//2 loginId                      
		insQry.append(" ?,										 ");//3 roleId                       
		insQry.append(" ?,										 ");//4 sendcountrycode               
		insQry.append(" ?,										 ");//5 sendcurrencycode				
		insQry.append(" ?,										 ");//6 reccountrycode				
		insQry.append(" ?,										 ");//7 recurrecycode	                
		insQry.append(" ?,										 ");//8 sendmode 	                    
		insQry.append(" ?,										 ");//9 programcode		            
		insQry.append(" ?,										 ");//10 recvgroupid				    
		insQry.append(" ?,										 ");//11 recuserid				    
		insQry.append(" ?,										 ");//12 redvLogin				    
		insQry.append("	?,										 ");//13 recRoleId				    
		insQry.append(" ?,										 ");//14 recvNickName				    
		insQry.append(" ?,										 ");//15 amount					    
		insQry.append(" ?,										 ");//16 bankName					    
		insQry.append(" ?,										 ");//17 accountNo					
		insQry.append(" ?,										 ");//18 no of trannsation		
		
		if ("ORACLE".equals(SQLRepository.getDatabaseType((String) payments.get(0)))) {
		    insQry.append(" to_date(? , 'YYYY-MM-DD'), to_date(?, 'YYYY-MM-DD'), ");
		}
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType((String) payments.get(0)))) {
		    insQry.append(" (? + (? * INTERVAL '1 day')), ");
		}
		else {
		    insQry.append(" DATEADD(day, ?, ?), ");
		}
		
		insQry.append(" ?,										 ");//20 startDate added in nextdueDate
		insQry.append(" ?,										 ");//21 frequency	 
		insQry.append(" ?,										 ");//22 purpose	
		insQry.append(" ?,										 ");//23 message
		insQry.append(" ?,										 ");//24 status
		insQry.append(" " + currentdatetime + ",								 ");//25
		insQry.append(" ?,										 ");//26 updatedBY
		insQry.append(" ?,										 ");//26 updatedUlId
		insQry.append(" " + currentdatetime + ")								 ");//27

		params.add((String)payments.get(0));
		paramTypes.add(0);
		params.add((String)payments.get(1));
		paramTypes.add(0);
		params.add((String)payments.get(1));
		paramTypes.add(0);
		params.add((String)payments.get(2));
		paramTypes.add(0);
		params.add((String)payments.get(3));
		paramTypes.add(0);
		params.add((String)payments.get(4));
		paramTypes.add(0);
		params.add((String)payments.get(5));
		paramTypes.add(0);
		params.add((String)payments.get(6));
		paramTypes.add(0);
		params.add((String)payments.get(7));
		paramTypes.add(0);
		params.add((String)payments.get(8));
		paramTypes.add(0);
		params.add((String)payments.get(0));
		paramTypes.add(0);
		params.add((String)payments.get(1));
		paramTypes.add(0);
		params.add((String)payments.get(1));
		paramTypes.add(0);
		params.add((String)payments.get(9));
		paramTypes.add(0);
		params.add((String)payments.get(10));
		paramTypes.add(0);
		params.add((String)payments.get(11));
		paramTypes.add(0);
		params.add((String)payments.get(12));
		paramTypes.add(0);
		params.add(encDec.encryptE(((String)payments.get(13)).toUpperCase()));
		paramTypes.add(0);
		params.add((String)payments.get(14));
		paramTypes.add(0);
		params.add((String)payments.get(15));
		paramTypes.add(1);
		params.add((String)payments.get(16));
		paramTypes.add(0);
		params.add((String)payments.get(17));
		paramTypes.add(0);
		params.add((String)payments.get(18));
		paramTypes.add(0);
		params.add((String)payments.get(19));
		paramTypes.add(0);
		params.add((String)payments.get(20));
		paramTypes.add(0);
		params.add((String)payments.get(21));
		paramTypes.add(0);
		params.add((String)payments.get(1));
		paramTypes.add(0);
		params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
		paramTypes.add(0);

		try 
		{
			insertResult = repository.executeQuery(insQry,params,paramTypes,(String)payments.get(0));
			//Logger.log("recurringPaymentsAddAction : "+insertResult, "recurringPaymentsAddAction.jsp","schedulePaymentsAddActionError", null, Logger.INFO);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in addSchedulePayments outer try"+t, "recurringPaymentsAddAction.jsp","schedulePaymentsAddActionError", null, Logger.INFO, (String)payments.get(0));
		}
			//insertResult = -1;
	}
	catch(Throwable t)
	{
		Logger.log("addSchedulePayments outer catch : "+insertResult+" "+t, "recurringPaymentsAddAction.jsp","schedulePaymentsAddActionError", null, Logger.INFO, (String)payments.get(0));
	}
	finally
	{
		insQry 	   = null;
		params 	   = null;
		paramTypes = null;
	}
	return insertResult;
	}
	
	public int updateSchedulePaymentSender(String senderGroupId,String senderUserID,String senderloginID,String strId)
	{
		StringBuffer updateQry			= new StringBuffer();
		int result						= -1;	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		try
		{
			updateQry.append(" UPDATE ScheduleTxnReminderDetail	");  
			updateQry.append(" SET  status		 = 'I'			");  
			updateQry.append(" WHERE sendGroupId =?				");  
			updateQry.append(" AND  sendUserId	 =?				");  
			//updateQry.append(" AND  sendLoginId  =?				");  
			updateQry.append(" AND  strId		 =?				");  
									
			params.add(senderGroupId);//senderGroupId					
			paramTypes.add(0);	
			params.add(senderUserID);//sendUserID					
			paramTypes.add(0);	        
			//params.add(senderloginID);//sendloginID						
			//paramTypes.add(0);		
			params.add(strId);	
			paramTypes.add(0);

			try 
			{
				result = repository.executeQuery(updateQry,params,paramTypes,senderGroupId);
			}
			catch (Throwable t) 
			{
				Logger.log("updateSchedulePaymentSender inner catch"+t, "RecurringPayments.java","RecurringPayments", null, Logger.INFO, senderGroupId);
			}
				//result = -1;
		}
		catch(Throwable t)
		{
			Logger.log("updateSchedulePaymentSender outer catch : "+result+" "+t, "RecurringPayments.java","RecurringPayments", null, Logger.INFO, senderGroupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updateQry  = null;

		}
		return result;
	}
	
	public int updateRecurringPaymentDetails(ArrayList recurringDetails)
	{
		StringBuffer updateQry			= new StringBuffer();
		int result						= -1;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		try
		{
			updateQry.append(" UPDATE RecurringPaymentsDetail	");
			updateQry.append("		SET  status			= ?		");
			updateQry.append(" WHERE sendGroupId		= ?		");
			updateQry.append("		AND  sendUserId		= ?		");
			//updateQry.append("		AND  sendLoginId	= ?		");
			updateQry.append("		AND  rpId			= ?		");

			params.add((String)recurringDetails.get(0));//status
			paramTypes.add(0);
			params.add((String)recurringDetails.get(1));//senderGroupId
			paramTypes.add(0);
			params.add((String)recurringDetails.get(2));//sendUserID
			paramTypes.add(0);
			//params.add((String)recurringDetails.get(3));//sendloginID
			//paramTypes.add(0);
			params.add((String)recurringDetails.get(4));//rpId
			paramTypes.add(0);

			try
			{
				result = repository.executeQuery(updateQry,params,paramTypes,(String)recurringDetails.get(1));
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateRecurringPaymentDetails inner catch","RecurringPayments.java","RecurringPayments", t, Logger.CRITICAL, (String)recurringDetails.get(1));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateRecurringPaymentDetails outer catch","RecurringPayments.java","RecurringPayments", t, Logger.CRITICAL, (String)recurringDetails.get(1));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updateQry  = null;
		}
		return result;
	}
	
	public int cancelRecurringPaymentDetails(ArrayList recurringDetails)
	{
		StringBuffer updateQry			= new StringBuffer();
		int result						= -1;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		String currentdatetime = SQLRepository.getCurrentDatetime((String)recurringDetails.get(1));
		try
		{
			updateQry.append(" UPDATE RecurringPaymentsDetail			");
			updateQry.append("		SET  status			= ?,			");
			updateQry.append("		  	updatedBy		= ?,			");
			updateQry.append("		  	cancelledBy		= ?,			");
			updateQry.append("		  	updatedDate		="+currentdatetime+",	");
			updateQry.append("		  	updatedUlId		= ?				");
			updateQry.append(" WHERE sendGroupId		= ?				");
			updateQry.append("		AND  sendUserId		= ?				");
			if(!"".equals((String) recurringDetails.get(4)))
			{
				updateQry.append(" 		AND rpId in ("+(String) recurringDetails.get(4)+")  ");
			}
			else
				updateQry.append(" 		AND uniqueRefNo = '"+(String) recurringDetails.get(5)+"'  ");
			
			updateQry.append("		AND  status ='A'			");

			params.add((String)recurringDetails.get(0));//status
			paramTypes.add(0);
			params.add((String)recurringDetails.get(2));//updatedBy
			paramTypes.add(0);
			params.add((String)recurringDetails.get(2));//cancelledBy
			paramTypes.add(0);
			
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//updatedUlId
			paramTypes.add(0);
			
			params.add((String)recurringDetails.get(1));//senderGroupId
			paramTypes.add(0);
			params.add((String)recurringDetails.get(2));//sendUserID
			paramTypes.add(0);

			try
			{
				result = repository.executeQuery(updateQry,params,paramTypes,(String)recurringDetails.get(1));
			}
			catch (Throwable t)
			{
				Logger.log("Error in cancelRecurringPaymentDetails inner catch","RecurringPayments.java","RecurringPayments", t, Logger.CRITICAL, (String)recurringDetails.get(1));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in cancelRecurringPaymentDetails outer catch","RecurringPayments.java","RecurringPayments", t, Logger.CRITICAL, (String)recurringDetails.get(1));
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updateQry  = null;
		}
		return result;
	}
	
	public ArrayList getRecurringPaymentsDetail(String sendGroupId, String sendUserId, String rpId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
	
		query.append(" SELECT				            		");  
		query.append("		a.sendCountryCode,			        "); // 0 
		query.append("		a.sendCurrencyCode,	                "); // 1 
		query.append("		a.recvCountryCode,					"); // 2 
		query.append("		a.recvCurrencyCode,                 "); // 3 
		query.append("		a.sendModeCode,                   	"); // 4 
		query.append("		a.programCode,                   	"); // 5 
		query.append("		a.amount,                  		 	"); // 6 
		query.append("		a.accountNo,                   		"); // 7 
		query.append("		a.accountType,                  	"); // 8 
		query.append("		a.bankName,                   		"); // 9 
		query.append("		a.accountHolder,                   	"); // 10 
		query.append("		a.noOfTransactions,                 "); // 11
		query.append("		format(a.nextDueDate,'yyyy-MM-dd hh:mm:ss'),                 	  	"); // 12
		query.append("		format(a.startDate,'yyyy-MM-dd hh:mm:ss'),                   		"); // 13 
		query.append("		a.frequency,                   		"); // 14
		query.append("		a.purpose,                   		"); // 15
		query.append("		a.purposeDesc,                 	 	"); // 16 
		query.append("		a.subPurpose,                   	"); // 17 
		query.append("		a.subPurposeDesc,                   "); // 18 
		query.append("		a.status,                  			"); // 19
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.rpBookingDate, 120)", sendGroupId) + ",                   "); // 20
		query.append("		a.promoCode,                  		"); // 21
		query.append("		a.exchangeRate,                   	"); // 22
		query.append("		a.receiveModeCode,                  "); // 23
		query.append("		a.corrBankId,                   	"); // 24
		query.append("		a.rateBlockFlag ,                 	"); // 25
		query.append("		a.recvNickName,                  	"); // 26
		query.append("		b.programName,                   	"); // 27
		query.append("		a.favouriteFlag,                   	"); // 28
		query.append("		a.recvFirstName  ,               	"); // 29
		query.append("		a.recvLastName   ,               	"); // 30
		query.append("		a.recvMobileNo   ,               	"); // 31
		query.append("		a.recvBankName    ,               	"); // 32
		query.append("		a.recvAccNumber    ,               	"); // 33
		query.append("		a.recvAddress    ,               	"); // 34
		query.append("		a.recvState   ,               		"); // 35
		query.append("		a.recvCity   ,               	    "); // 36
		query.append("		a.recvPinCode ,  		            "); // 37
		query.append("		a.usrFrequency  , 		            "); // 38
		query.append("		a.usrNoOfTransactions ,  		    "); // 39
		query.append("		a.nextDueDate  , 		   	 		"); // 40
		query.append("		a.uniqueRefNo   		   	 		"); // 41
		query.append(" FROM										"); 
		query.append("		RecurringPaymentsDetail   a ,      	");  
		query.append("		GrpCntCurSendModeProgram  b         ");  
		query.append(" WHERE									");  
		query.append("		a.rpid 		  = ?           		");  
		query.append(" AND	a.sendGroupId = ?	                ");  
		query.append(" AND	a.sendUserId  = ?		            ");
		query.append(" AND	a.sendCountryCode  = b.countryCode	");
		query.append(" AND	a.sendCurrencyCode = b.currencyCode	");
		query.append(" AND	a.sendGroupId  = b.groupId	        ");
		query.append(" AND	a.sendModeCode = b.sendModeCode     ");
		query.append(" AND	a.programCode  = b.programCode      ");
		
		params.add(rpId);
		paramTypes.add(0);
		params.add(sendGroupId);
		paramTypes.add(0);
		params.add(sendUserId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
			
			RGUtil.decryptRowData(result, 7,29,30,31,33,34);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecurringPaymentsDetail", "RecurringPayments.java","RecurringPayments", t, Logger.CRITICAL, sendGroupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int addFavouriteScheduleTxn(ArrayList favData)
	{
		StringBuffer updQry 						= new StringBuffer();
		ArrayList<Object> param 					= new ArrayList<Object>();
		ArrayList<Integer>  paramTypes 				= new ArrayList<Integer>();
		int updateResult 							= -1;		
		
		updQry.append(" UPDATE 						");
		updQry.append(" 	RecurringPaymentsDetail ");
		updQry.append(" SET							");
		updQry.append(" 	favouriteFlag  	= ? 	");		
		updQry.append(" WHERE 			 			");
		updQry.append(" 	sendGroupId	    = ? 	");
		updQry.append(" AND sendUserId		= ?	 	");
		updQry.append(" AND rpid			= ?	 	");	
		
		param.add((String)favData.get(3));
		paramTypes.add(0);
		param.add((String)favData.get(0));
		paramTypes.add(0);
		param.add((String)favData.get(1));
		paramTypes.add(0);		
		param.add((String)favData.get(2));	
		paramTypes.add(0);
	
		try
		{
			updateResult = repository.executeQuery(updQry,param,paramTypes,(String)favData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error is AddFavouriteFlag", "RecurringPayments.java","RecurringPayments", t, Logger.CRITICAL, (String)favData.get(0));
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
	
	public ArrayList getRecurringPaymentsStatus(String sendGroupId, String rpId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append(" SELECT				            	");  
		query.append("		a.status	,	        		"); 
		query.append("		a.sendUserId	        		"); 
		query.append(" FROM									"); 
		query.append("		RecurringPaymentsDetail a     	");  
		query.append(" WHERE								");  
		query.append("		a.rpid 		  = ?           	");  
		query.append(" AND	a.sendGroupId = ?	            ");
		if(!"".equals(userId))
		{
			query.append(" AND	a.sendUserId = ?	        ");
			params.add(userId);
			paramTypes.add(0);
		}
		
		params.add(rpId);
		paramTypes.add(0);
		params.add(sendGroupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,sendGroupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecurringPaymentsDetail", "RecurringPayments.java","RecurringPayments", t, Logger.CRITICAL, sendGroupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getReccurringTransactionDtls(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT				            	");  
		query.append("		b.rateBlockFlag,	        	"); 
		query.append("		b.frequency	,        			"); 
		query.append("		b.usrFrequency,	        		"); 
		query.append("		a.rgtn			        		"); 
		query.append(" FROM									"); 
		query.append("		RPTransactions a  ,   			");  
		query.append("		RecurringPaymentsDetail b   	");  
		query.append(" WHERE								");  
		
		String param = " a.rgtn IN ( " + rgtn + ")";
		
		query.append(param);
		query.append(" AND	a.rpId=b.rpId	           	 	");
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReccurringTransactionDtls", "RecurringPayments.java","RecurringPayments", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList isCancellationTimeValid( String groupId,String rpId,String uniqueRefNo)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		int recurTime = Integer.parseInt(EnvProperties.getPropertyValue("RECURRING_TIME") == null ? "09" : EnvProperties.getPropertyValue("RECURRING_TIME"));
		
		query.append("SELECT 					");
		query.append("    rpId,          		");
		query.append("    nextDueDate,          ");
		query.append("   CASE                   ");
		query.append("        WHEN  CAST(CONVERT(VARCHAR,nextDueDate,120) +' '+ CONVERT(VARCHAR,dbo.getdate2(),108) as DATETIME)");
		query.append("        BETWEEN DATEADD(MINUTE,"+recurTime+"*60+15,CAST(CAST(dbo.getdate2() as DATE) AS DATETIME))		");
		query.append("        AND DATEADD(MINUTE,"+recurTime+"*60+30,CAST(CAST(dbo.getdate2() as DATE) AS DATETIME))			");
		query.append("        THEN 'Not Cancellable' ELSE 'Cancellable'			");
		query.append("    END AS CancellationStatus								");
		query.append("FROM 														");
		query.append("    RecurringPaymentsDetail								");
		query.append("WHERE status = 'A'										");
		
		if (rpId != null && !rpId.trim().isEmpty())
		{
		    query.append("AND rpId = ?						 ");
		    
		    params.add(rpId);
		    paramTypes.add(0);
		}
		else if (uniqueRefNo != null && !uniqueRefNo.trim().isEmpty()) 
		{
		    query.append("AND uniqueRefNo = ? 				");
		    
		    params.add(uniqueRefNo);
		    paramTypes.add(0);
		}
		
		try
		{
			Logger.log("Executing cancellation time check query: " + query.toString(), "RecurringPayments.java", "RecurringPayments",null, Logger.INFO, groupId);
			
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in isCancellationTimeValid", "RecurringPayments.java","RecurringPayments", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList<String> getRpId(String uniqueRefNo,String groupId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList<String> rpIdList = new ArrayList<String>();

		try
		{
			selectQry.append("  SELECT					");
			selectQry.append("     rpId					");
			selectQry.append("  FROM					");
			selectQry.append("		RecurringPaymentsDetail 		");
			selectQry.append("  WHERE					");
			selectQry.append("     uniqueRefNo=?		");
			selectQry.append("  AND sendGroupId=?		");
			
			params.add(uniqueRefNo);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);

			try
			{
				ArrayList<String[]>	result =(ArrayList<String[]>) repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				
				if (result != null && !result.isEmpty())
				{
	                for (String[] row : result) 
	                {
	                    if (row != null && row.length > 0)
	                    {
	                        rpIdList.add(row[0]);
	                    }
	                }
	            }
			}
			catch (Throwable t)
			{
				Logger.log("Error in getRpId() ", "TransactionQuery.jsp", "TransactionQuery", t, Logger.CRITICAL, groupId);
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getRpId() ", "TransactionQuery.jsp", "TransactionQuery", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			selectQry  = null;
		}

		return rpIdList;
	}
}
