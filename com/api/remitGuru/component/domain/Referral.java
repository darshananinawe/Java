/*
 * @(#)Referral.java	12-July-2012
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
import com.api.remitGuru.component.util.EncryptionDecryption2;
import com.api.remitGuru.component.util.EventHandler;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUserDataObj;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;


/**
*  Class Name:			Referral

*  Class Description:	This class use to manage Referral details.

*  Methods List:      
*  
*   public ArrayList updateReferralDetails(String referralId, String groupId);
	
	public ArrayList getCreditPoints(ArrayList referralData);
	
	public ArrayList getReferralDetails(String refId,String emailId, String groupId);
	
	public ArrayList getReferralDetails(String referralId, String groupId);
	
	public ArrayList createReferrerStatement(ArrayList referrerInfo);
	
	public ArrayList getStmt(String groupId, String loginId);
	
	public int createReferral(ArrayList referralInfo);
	
	public ArrayList generateReferFriendQueries(RGUserDataObj rgUserDataObj);
	
	public int addReferralCreditPoints(ArrayList ReferralPoints);
	
	public ArrayList getReferralCreditPointsDetails(String groupId,String currencyCode,String eventType);
	
	public int modfifyReferralCreditPoints(ArrayList ReferralCreditPoints);
	
	public ArrayList referFriendPopDetails(String groupId, String loginId);

	public ArrayList getReferralList(ArrayList referralDataParam);
	
	public ArrayList getRORBalance(String loginId,String groupId);

	public int createReferralReg(ArrayList referralInfo);

	
    
*      Method Description:	

*  List of JSPs associated with this class:	 .jsp

*  Version:				1.00, 12-July-2012

*  Author:				Shankar
*/

 

public class Referral implements Serializable {
	
	
	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public Referral(){

		repository = new SQLRepository();
	}
	
	public ArrayList updateReferralDetails(String referralId, String groupId)
	{ 
		
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		ArrayList<Object> updateQuery				= new ArrayList<Object>();
		StringBuffer updQry		                    = new StringBuffer();	
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		updQry.append(" UPDATE ReferralDetails SET			 ");
		updQry.append("		status			= 'R', 			 ");
		updQry.append("		updatedDate		= " + currentdatetime + "		 ");
		updQry.append("	WHERE 								 ");
		updQry.append("		referralId			= ?			 ");		
		
		params.add(referralId);
		paramTypes.add(0);											
		
		updateQuery.add(updQry);
		updateQuery.add(params);
		updateQuery.add(paramTypes);
		
		updQry         = null;			
		params         = null;
		paramTypes     = null;		

		return updateQuery;
	}

	public ArrayList getCreditPoints(ArrayList referralData)
	{		
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query					= new StringBuffer();
		ArrayList result					= new ArrayList();		

		query.append(" SELECT							");			
		query.append("		recvCurrencyCode, 			");
		query.append("		amount,						");
		query.append("		sendCountryCode,			");
		query.append("		sendCurrencyCode,			");
		query.append("		recvCountryCode,			");
		query.append("		creditCurrencyCode,			");
		query.append("		selfCreditAmount,			");
		query.append("		bonusAmount					");
		query.append(" FROM								");
		query.append("		ReferralCreditPointsMaster	");
		query.append(" WHERE							");
		query.append("		groupId = ?					");
		query.append(" AND	eventType = ?				");
		query.append(" AND	sendCountryCode = ?			");
		query.append(" AND	sendCurrencyCode = ?		");
		query.append(" AND	recvCountryCode  = ?		");
		query.append(" AND	recvCurrencyCode = ?		");
		query.append(" AND	isActive = 'Y'				");
		
		params.add((String)referralData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)referralData.get(1));//eventType
		paramTypes.add(0);
		params.add((String)referralData.get(2));//sendCountryCode
		paramTypes.add(0);
		params.add((String)referralData.get(3));//sendCurrencyCode
		paramTypes.add(0);
		params.add((String)referralData.get(4));//recvCountryCode
		paramTypes.add(0);
		params.add((String)referralData.get(5));//recvCurrencyCode
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,(String)referralData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCreditPoints", "Referral.java", "Referral", t, Logger.CRITICAL, (String)referralData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList getReferralDetails(String refId,String emailId, String groupId)
	{		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");			
		query.append("		referrerUserId,				");
		query.append("		referrerGroupId,			");
		query.append("		referrerLoginId				");
		query.append(" FROM								");
		query.append("		ReferralDetails				");
		query.append(" WHERE							");
		query.append("		referralId = ?			    ");
		query.append(" AND	referralEmailId = ?			");
		
		params.add(refId);
		paramTypes.add(0);
		params.add(emailId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralDetails", "Referral.java", "Referral", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getReferralDetails(String referralId, String groupId)
	{			
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");			
		query.append("		referrerUserId, 			");
		query.append("		referralEmailId,			");
		query.append("		referralCountryCode 		");
		query.append(" FROM								");
		query.append("		ReferralDetails				");
		query.append(" WHERE							");
		query.append("		referralId = ?				");
					
		params.add(referralId);
		paramTypes.add(0);
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralDetails", "ReferralDetails.java", "ReferralDetails", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public ArrayList createReferrerStatement(ArrayList referrerInfo)
	{  		
		ArrayList<Object> params				= new ArrayList<Object>();
		ArrayList<Integer> paramTypes			= new ArrayList<Integer>();
		StringBuffer insQry						= new StringBuffer();		
		ArrayList<Object> insertQuery			= new ArrayList<Object>();
		String currentdatetime = SQLRepository.getCurrentDatetime((String)referrerInfo.get(0));
		
		insQry.append(" INSERT INTO referrerstatement (						");
		insQry.append("		groupId,										");   
		insQry.append("		userId,											");   
		insQry.append("		loginId,										");  
		insQry.append("		referralId	,									");   
		insQry.append("		eventDate,										"); 
		insQry.append("		eventType,										");  
		insQry.append("		eventNo,										");			         
		insQry.append("		particulars,									");  
		insQry.append("		claimType,										");
		insQry.append("		currencycode,									");				
		insQry.append("		amount	,										");
		insQry.append("		canRedeem	,									");
		insQry.append("     createdBy,										");                
		insQry.append("     createdDate,									");   
		insQry.append("     updatedBy,										");    
		insQry.append("     updatedDate)   VALUES (							"); 
		insQry.append(" ?,													");
		insQry.append("	?,													");
		insQry.append(" ?,													");
		insQry.append(" ?,													");
		insQry.append(" " + currentdatetime + ",											");
		insQry.append(" 'R',												");
		insQry.append(" ?,													");
		insQry.append(" '',													");
		insQry.append(" 'C',												");
		insQry.append(" ?,													");
		insQry.append(" ?,													");
		insQry.append(" 'N',												");
		insQry.append(" ?,													");
		insQry.append(" " + currentdatetime + ",											");
		insQry.append(" ?,													");
		insQry.append(" " + currentdatetime + ")											");

		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();

		params.add((String)referrerInfo.get(0)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(1)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(1)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(3)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(4)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(5)); 
		paramTypes.add(0);
		params.add((String)referrerInfo.get(6)); 
		paramTypes.add(0);		
		params.add((String)referrerInfo.get(7));// created by
		paramTypes.add(0);
		params.add((String)referrerInfo.get(7));// updatedBy
		paramTypes.add(0);

		insertQuery.add(insQry);
		insertQuery.add(params);
		insertQuery.add(paramTypes);

		params     = null;
		paramTypes = null;
		insQry     = null;
		
		return insertQuery;
	}
	
	public ArrayList getStmt(String groupId, String loginId)
	{		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String nullCheck = SQLRepository.getNullCheck(groupId);

		query.append(" SELECT											");
		query.append(" 		b.referralId,								");
		query.append(" 		b.referralEmailId,							");
		query.append(" 		b.referralFirstName,						");
		query.append(" 		b.referralLastName,							");
		query.append(" 		" + rgUtil.convertDateFormat("convert(varchar, b.referralDate, 105)",groupId) + ",		");
		query.append(" 		b.status,									");
		query.append(" 		" + nullCheck + "(a.reg ,'0'),							");
		query.append(" 		" + nullCheck + "(a.txn ,'0'),							");
		query.append(" 		" + nullCheck + "(a.debitTxn ,'0')						");
		query.append(" FROM												");
		query.append(" 		ReferralDetails b LEFT JOIN					");
		query.append(" 		(											");
		query.append(" 			SELECT									");
		query.append(" 				referralId,							");
		query.append(" 				SUM(reg) reg,						");
		query.append(" 				SUM(txn) txn,						");
		query.append(" 				SUM(debitTxn) debitTxn				");
		query.append(" 	FROM  (									         ");
		query.append(" 				SELECT								");
		query.append(" 					referralId,						");
		query.append(" 					(CASE eventtype WHEN 'R' THEN SUM(amount) END) reg, ");
		query.append(" 					(CASE eventtype WHEN 'T' THEN   					");
		query.append(" 					 	(CASE 	WHEN claimType='C' THEN SUM(amount)		");
		query.append(" 					 	END) 						");
		query.append(" 					 END) txn, 						");
		query.append(" 					(CASE 	WHEN claimType='D' THEN SUM(amount)			");
		query.append(" 					END) debitTxn					");		
		query.append(" 				FROM								");
		query.append(" 					ReferrerStatement				");
		query.append(" 				WHERE								");
		query.append(" 					groupId = ?						");
		query.append(" 				AND loginId = ?						");
		query.append(" 				GROUP BY							");
		query.append(" 					referralId, eventtype, claimType) sheet	");
		query.append(" 			GROUP BY referralId						");
		query.append(" 		) a ON a.referralId = b.referralId			");
		query.append(" WHERE											");
		query.append(" 		b.referrerGroupId = ?						");
		query.append(" AND		b.referrerLoginId = ?					");
		query.append(" ORDER BY		b.referralDate desc					");

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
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
			Logger.log("Error in getStmt", "Statement.java", "Statement", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int createReferral(ArrayList referralInfo)
	{    
		StringBuffer insQry								= new StringBuffer();
		StringBuffer updQry								= new StringBuffer();
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		int insertResult = -1;	
		int  existRefId=-1; 
		String currentdatetime = SQLRepository.getCurrentDatetime((String)referralInfo.get(0));
		
		try
		{
			existRefId = checkEmailExist(((String)referralInfo.get(0)),((String)referralInfo.get(1)),((String)referralInfo.get(5)));
			
			if(existRefId==-1)
			{
				insQry.append(" INSERT INTO ReferralDetails (					");
				insQry.append("		referrerGroupId,							");   
				insQry.append("		referrerUserId,								");   
				insQry.append("		referrerLoginId,							");  
				insQry.append("		referralDate,								");   
				insQry.append("		referralFirstName,							"); 
				insQry.append("		referralLastName,							");  
				insQry.append("		referralEmailId,							");			         
				insQry.append("		referralMobile,								");  
				insQry.append("		referralcountryCode,						");
				insQry.append("		status,										");				
				insQry.append("     updatedDate,								");
				insQry.append("     source	)									");
				insQry.append("		VALUES (									"); 
				insQry.append(" ?,?,?," + currentdatetime + ",?,?,?,?,?,'P'," + currentdatetime + ",?)		");

				params.add((String)referralInfo.get(0)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(1)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(1)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(3)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(4)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(5)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(6)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(7)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(10)); 
				paramTypes.add(0);
				
				try
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)referralInfo.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)referralInfo.get(0), new String [] { "REFERRALID" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)referralInfo.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)referralInfo.get(0), new String [] { "REFERRALID" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)referralInfo.get(0));
				}
				catch (Throwable t)
				{
					Logger.log("Error in insertReferralDetails()", "Referral.java", "Referral", t, Logger.CRITICAL, (String)referralInfo.get(0));
					insertResult = -1;
				}
			}
			else 
			{
				updQry.append(" UPDATE	ReferralDetails  SET	");
				updQry.append("		referralDate		=  " + currentdatetime + ",	");
				updQry.append("		updatedDate		= " + currentdatetime + ",		");
				updQry.append("		status		= 'P' ,				");
				updQry.append("		referralMobile		= ? ,		");
				updQry.append("		referralcountryCode		= ?  	");
				updQry.append(" WHERE	referrerUserId		= ?		");				
				updQry.append(" AND		referrerGroupId		= ?		");
				updQry.append(" AND		referralEmailId		= ?		");
				updQry.append(" AND		referralId		= ?			");
				
				params.add((String)referralInfo.get(6));  //mobile
				paramTypes.add(0);
				params.add((String)referralInfo.get(7));  //countrycode
				paramTypes.add(0);
				params.add((String)referralInfo.get(1)); //userid
				paramTypes.add(0);
				params.add((String)referralInfo.get(0)); //groupid
				paramTypes.add(0);
				params.add((String)referralInfo.get(5)); 
				paramTypes.add(0);
				params.add(""+existRefId); 
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(updQry,params, paramTypes, ((String)referralInfo.get(0)));
					if (insertResult>0)
					{
						insertResult=existRefId;//set referralId
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in UpdateReferralDetails()", "Referral.java", "Referral", t, Logger.CRITICAL, (String)referralInfo.get(0));
					insertResult = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertRefDetails()", "Referral.java", "Referral", t, Logger.CRITICAL, (String)referralInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
			updQry		=null;
		}
			
		try 
		{
			if(insertResult >= 0)
			{
				String loginId = "";
				
				RGUser rgusr = new RGUser();
				try
				{
					loginId = rgusr.getLoginId((String)referralInfo.get(0), (String)referralInfo.get(1));
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getLoginId()  ", "API_User.java","UserEP", t, Logger.CRITICAL, (String)referralInfo.get(0));
				}
				
				EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
				String refId = encDec.encryptE(""+insertResult);
				//Send Mail to the referral
				EventHandler eh = new EventHandler();
				eh.setGroupId((String)referralInfo.get(0)); //groupId
				eh.setUserId((String)referralInfo.get(1)); //loginId
				eh.setReferralId(""+insertResult);
				eh.setMailBody(refId);
				eh.setSubject((String)referralInfo.get(8) + " " + (String)referralInfo.get(9) + " " + loginId);
				eh.setEventName("REFERRAL_MAIL_CUSTOM_SUBJECT");
				eh.raiseEvent();
				
				//Send Registration SMS
				eh.setEventName(Constants.REFERRAL_SMS);
				eh.raiseEvent();				
			}		
		}
		catch (Throwable t) 
		{
			Logger.log("Error in insertRefDetails", "Referral.java", "Referral", t, Logger.CRITICAL, (String)referralInfo.get(0));
			insertResult = -1;
		}
		
		return insertResult;
	}
	
	private int checkEmailExist(String groupId, String userId, String referralEmailId) 
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int refid=-1;

		StringBuffer selectRecordQry = new StringBuffer();

		if ("SQL".equals(groupId)) { // SQL Server
		    selectRecordQry.append("SELECT TOP 1 referralId ");
		} else { // Oracle or PostgreSQL
		    selectRecordQry.append("SELECT referralId ");
		}

		selectRecordQry.append("FROM ReferralDetails ");
		selectRecordQry.append("WHERE UPPER(referrerGroupId) = UPPER(?) ");
		selectRecordQry.append("AND referrerUserId = ? ");
		selectRecordQry.append("AND referralEmailId = ? ");
		selectRecordQry.append("ORDER BY referralDate DESC ");

		if ("ORACLE".equals(groupId)) {
		    selectRecordQry.append("FETCH FIRST 1 ROWS ONLY");
		} else if ("POSTGRE".equals(groupId)) {
		    selectRecordQry.append("LIMIT 1");
		}
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		params.add(referralEmailId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("checkEmailExist : "+selectRecordQry.toString(), "Referral.java", "Referral", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				String [] temp	= (String [])recordData.get(0);
				refid=Integer.parseInt(temp[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkEmailExist", "Referral.java", "Referral", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			params     = null;
			paramTypes = null; 
			recordData = null;
		}
		return refid;
	}

	public ArrayList generateReferFriendQueries(RGUserDataObj regDataObj, String userId)
	{
		RGUser rgUser					= new RGUser();
		//PromoCode promoCode				= new PromoCode();
		ArrayList queryList				= new ArrayList();
		ArrayList<Object> referrerData	= new ArrayList<Object>();
		ArrayList creditPointsData		= new ArrayList();
		ArrayList referralDetailsData	= new ArrayList();		
		//ArrayList promoData				= new ArrayList();	

		try
		{				
			//query creditPointsMaster table and referralDetails table
			if(regDataObj.getMarketingRef() != null)
			{
				String refId = (regDataObj.getMarketingRef().split("~"))[1];
				
				ArrayList countryData = new ArrayList();
				String currencyCode = "";
				ArrayList referralData = new ArrayList();				
				Country country = new Country();
				
				try
				{
					countryData = country.getCurrencyDetails(regDataObj.getLoggedInGroupId(),regDataObj.getCountryCode(),"SEND");
				}
				catch(Throwable t)
				{
					Logger.log("Error in getCurrencyDetails", "Referral.java", "Referral", t, Logger.CRITICAL, regDataObj.getLoggedInGroupId());
				}
				
				if(countryData!= null && countryData.size() > 0)
				{
					currencyCode = ((String[])countryData.get(0))[3];
				}
				else
				{
					Logger.log("No currency found for country " + regDataObj.getCountryCode() + " for user " + regDataObj.getLoginId() , "Referral.java", "Referral", null, Logger.INFO, regDataObj.getLoggedInGroupId());
				}
				
				String recvCountrycode = "",recvCurrencyCode = "";
				ArrayList result = new ArrayList();
				GroupCountryCurrency grpCntCur = new GroupCountryCurrency();
				try
				{
					result  = grpCntCur.getActiveGroupRecvCountryCurrency(regDataObj.getLoggedInGroupId(), regDataObj.getCountryCode());
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getActiveGroupRecvCountryCurrency()  ", "Referral.java","Referral", t, Logger.CRITICAL, regDataObj.getLoggedInGroupId());
				}

				if(result != null && result.size() > 0)
				{	
					recvCountrycode = ((String[])result.get(0))[2];
					recvCurrencyCode = ((String[])result.get(0))[4];
				}
				else
				{
					recvCountrycode = "IN";
					recvCurrencyCode = "INR";
				}
				
				referralData.add(regDataObj.getLoggedInGroupId());
				referralData.add("R");// For Registration
				referralData.add(regDataObj.getCountryCode());
				referralData.add(currencyCode);
				referralData.add(recvCountrycode);
				referralData.add(recvCurrencyCode);
				
				try
				{
					creditPointsData  = getCreditPoints(referralData); 
				}
				catch(Throwable t)
				{
					Logger.log("Error in generateReferFriendQueries :  getCreditPoints", "Referral.java", "Referral", t, Logger.CRITICAL, regDataObj.getGroupId());
				}	
				if(creditPointsData!=null && creditPointsData.size()>0)
				{					
					String [] creditPointstemp			= (String [])creditPointsData.get(0);
	
					try
					{
						referralDetailsData = getReferralDetails(refId,regDataObj.getEmailId(), regDataObj.getGroupId());
					}
					catch(Throwable t)
					{
						Logger.log("Error in generateReferFriendQueries : getReferralDetails", "Referral.java", "Referral", t, Logger.CRITICAL, regDataObj.getGroupId());
					}
	
					if(referralDetailsData!= null &&  referralDetailsData.size()>0)
					{
						if(referralDetailsData.size()==1)
						{
							String [] referralDetailstemp = (String [])referralDetailsData.get(0);							
							
							referrerData.add(referralDetailstemp[1]);//group id
							referrerData.add(referralDetailstemp[0]);//ref id
							referrerData.add(referralDetailstemp[2]);//login id
							referrerData.add(refId);//referral id
	
							try 
							{
								referrerData.add(userId);
							} 
							catch (Throwable t) 
							{							
								Logger.log("Error in generateReferFriendQueries : getUserId", "Referral.java", "Referral", t, Logger.CRITICAL, regDataObj.getGroupId());
							} 
	
							referrerData.add(creditPointstemp[5]);// credit currency code
							referrerData.add(creditPointstemp[1]);//amount
							referrerData.add(regDataObj.getLoginId());//login id of new user
							//Then insert the data in referrerStatement table
							queryList.add(createReferrerStatement(referrerData));
													
							//update referraldetails table, change flag from 'P' to 'R'
							queryList.add(updateReferralDetails(refId,referralDetailstemp[1]));
							
							//add data in promo benefits
							/*ArrayList promoMasterDtls = new ArrayList();
							ArrayList promoDtls = new ArrayList();
							try
							{
								promoMasterDtls = promoCode.getPromoMasterDetails("RAF~GBP~INR",regDataObj.getLoggedInGroupId());
							}
							catch(Throwable t)
							{
								Logger.log("Error in getPromoMasterDetails", "Referral.java", "Referral", t, Logger.CRITICAL);
							}
							
							if(promoMasterDtls!=null && promoMasterDtls.size() > 0)
							{
								try
								{
									promoDtls = promoCode.getPromoDetails(((String [])promoMasterDtls.get(0))[0]);
								}
								catch(Throwable t)
								{
									Logger.log("Error in getPromoDetails", "Referral.java", "Referral", t, Logger.CRITICAL);
								}
								
								if(promoDtls!=null && promoDtls.size() > 0)
								{
									promoData.add(userId+"0001");//rgtn
									promoData.add(((String [])promoMasterDtls.get(0))[0]);//promoId 
									promoData.add("B");//promoEvent
									promoData.add(((String [])promoDtls.get(0))[0]);//promoType
									promoData.add(((String [])promoDtls.get(0))[1]);//value
									promoData.add(((String [])promoDtls.get(0))[2]);//flatPercent flag
									promoData.add("");//eligibilityCode
									promoData.add("");//eligibilityPromoValue
									promoData.add("");//eligibilityValue
									promoData.add("0");//promoPriiority
									
									queryList.add(promoCode.createPromoBenefits(promoData));
								}
							}*/
						}
						else
						{
							Logger.log("Duplicate records of the referral.", "Referral.java", "Referral", null, Logger.INFO, regDataObj.getGroupId());
						}
					}
					else
					{
						Logger.log("No records of the referral.", "Referral.java", "Referral", null, Logger.INFO, regDataObj.getGroupId());
					}
				}
				else
				{
					Logger.log("Credit points not defined for registration in master table. For Group ID : " + regDataObj.getLoggedInGroupId() +" and Login Id : " + regDataObj.getLoggedInEmailId(), "Referral.java", "Referral", null, Logger.INFO, regDataObj.getGroupId());
				}
			}
			else
			{
				Logger.log("Marketing Ref is Null. For Group ID : " + regDataObj.getLoggedInGroupId() +" and Login Id : " + regDataObj.getLoggedInEmailId(), "Referral.java", "Referral", null, Logger.INFO, regDataObj.getGroupId());
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in generateReferFriendQueries", "Referral.java", "Referral", t, Logger.CRITICAL, regDataObj.getGroupId());
			queryList = null;
		}
		finally
		{
			rgUser     			= null;
			referrerData 		= null;
			creditPointsData 	= null;
			referralDetailsData = null;
		}

		return queryList;
	}
	
	public int addReferralCreditPoints(ArrayList ReferralPoints)
	{  
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ReferralPoints.get(1));
		
		try
		{
			int result = checkReferralCreditPoints((String)ReferralPoints.get(1),(String)ReferralPoints.get(2),(String)ReferralPoints.get(3),(String)ReferralPoints.get(5),(String)ReferralPoints.get(6),(String)ReferralPoints.get(7));

			if (result != -9)
			{
				insQry.append(" INSERT INTO	ReferralCreditPointsMaster(		");
				insQry.append("		groupId,								");  
				insQry.append("		eventType,								"); 
				insQry.append("		recvCurrencyCode,						"); 
				insQry.append("		amount,									"); 
				insQry.append("		isActive,								");                        
				insQry.append("		createdBy,								"); 
				insQry.append("		createdDate,							");								
				insQry.append("		updatedBy,								");
				insQry.append("		updatedDate,							");
				insQry.append("		sendCountryCode,						");
				insQry.append("		sendCurrencyCode,						");
				insQry.append("		recvCountryCode,						");
				insQry.append("		creditCurrencyCode,						");
				insQry.append("		selfCreditAmount,						");
				insQry.append("		bonusAmount,							"); 							                                                   
				insQry.append("		refTxnCount) VALUES (					"); 							                                                   
				insQry.append("		 ?, ?, ?, ?, 							");								     
				insQry.append("		?,	?, " + currentdatetime + ",	?,					");								      
				insQry.append("		" + currentdatetime + ", ?, ?, ?, ?,?, ?,?)			");								      
																												    
				params.add((String)ReferralPoints.get(1));
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(2)); 
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(3));
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(4));
				paramTypes.add(0);
				params.add("Y");			
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(0));
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(0));
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(5));//sendCountryCode
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(6));//sendCurrencyCode
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(7));//recvCountryCode
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(8));//creditCurrencyCode
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(9));//selfCreditAmount
				paramTypes.add(0);
				
				params.add((String)ReferralPoints.get(10));//bonusAmount
				paramTypes.add(0);
				params.add((String)ReferralPoints.get(11));//refTxnCount
				paramTypes.add(0);
				
				try 
				{
					//Logger.log("addReferralCreditPoints : " + insQry.toString(), "addReferralCreditPoints.java", "addReferralCreditPoints", null, Logger.INFO);
					insertResult = repository.executeQuery(insQry, params, paramTypes,(String)ReferralPoints.get(1));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addReferralCreditPoints", "addReferralCreditPoints.java", "ReferralCreditPoints", t, Logger.CRITICAL, (String)ReferralPoints.get(1));
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}	
		}
		catch(Throwable t)
		{
			Logger.log("Error in addReferralCreditPoints", "ReferralCreditPoints.java", "ReferralCreditPoints", t, Logger.CRITICAL, (String)ReferralPoints.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry     = null;
			params     = null;
			paramTypes = null;	
		}

		return insertResult;
	} 

	public int checkReferralCreditPoints(String groupId,String eventType,String recvCurrencyCode,String sendCountryCode, String sendCurrencyCode, String recvCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		int result						= 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT groupId,eventType,recvCurrencyCode FROM ReferralCreditPointsMaster WHERE upper(groupId) = upper( ? ) AND  upper(eventType) = upper( ? ) AND upper(sendCountryCode) = upper( ? ) AND upper(sendCurrencyCode) = upper( ? ) AND upper(recvCountryCode) = upper( ? ) AND upper(recvCurrencyCode) = upper( ? )");

		params.add(groupId);
		paramTypes.add(0);
		params.add(eventType);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry,params, paramTypes,groupId);		

			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkReferralCreditPoints", "ReferralCreditPoints.java", "addReferralCreditPoints", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			selectRecordQry = null;
			params          = null;
			paramTypes      = null;
		}

		return result;
	}
	
	public ArrayList getReferralCreditPointsDetails(String groupId,String recvCurrencyCode,String eventType,String sendCountryCode, String sendCurrencyCode, String recvCountryCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();

		query.append(" SELECT                   ");
		query.append("		eventType,			");
		query.append("		recvCurrencyCode,	");
		query.append("		amount,			    ");
		query.append("		isActive,			");
		query.append("		sendCountryCode,	");
		query.append("		sendCurrencyCode,	");
		query.append("		recvCountryCode,	");
		query.append("		creditCurrencyCode,	");
		query.append("		selfCreditAmount,	");
		query.append("		bonusAmount,		");
		query.append("		refTxnCount			");
		query.append(" FROM						");
		query.append("		ReferralCreditPointsMaster	");
		query.append(" WHERE					");
		query.append("		groupId = ?			");
		query.append("	AND	recvCurrencyCode = ?");
		query.append("	AND	eventType = ?		");
		query.append("	AND	sendCountryCode = ?	");
		query.append("	AND	sendCurrencyCode = ?");
		query.append("	AND	recvCountryCode = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(eventType);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);


		try
		{
			//Logger.log("getReferralCreditPointsDetails"+query, "ReferralCreditPoints.java", "ReferralCreditPoints", null, Logger.INFO);
			result = repository.getRepositoryItems(query,params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralCreditPointsDetails", "ReferralCreditPoints.java", "ReferralCreditPoints", t, Logger.CRITICAL, groupId);
		}

		return result;
	}
	
	public int modfifyReferralCreditPoints(ArrayList ReferralCreditPoints)
	{    
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)ReferralCreditPoints.get(0));
		
		try
		{				
			updQry.append(" UPDATE	ReferralCreditPointsMaster  SET	");
			updQry.append("			amount			    = ?,		"); 
			updQry.append("			creditCurrencyCode	= ?,		"); 
			updQry.append("			selfCreditAmount	= ?,		"); 
			updQry.append("			bonusAmount			= ?,		"); 
			updQry.append("			refTxnCount			= ?,		"); 
			updQry.append("			isActive		= ?,		"); 
			updQry.append("			updatedBy		= ?,		"); 
			updQry.append("			updatedDate		= " + currentdatetime + "	"); 
			updQry.append(" WHERE	groupId			= ?			"); 
			updQry.append(" AND		recvCurrencyCode	= ?		"); 
			updQry.append(" AND		eventType	    = ?			"); 
			updQry.append(" AND		sendCountryCode	    = ?		");
			updQry.append(" AND		sendCurrencyCode	    = ?	");
			updQry.append(" AND		recvCountryCode	    = ?		");

			params.add((String)ReferralCreditPoints.get(3));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(9));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(10));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(11));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(12));
			paramTypes.add(0);
	
			params.add((String)ReferralCreditPoints.get(4));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(5));
			paramTypes.add(0);
			
			params.add((String)ReferralCreditPoints.get(0));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(1));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(2));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(6));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(7));
			paramTypes.add(0);
			params.add((String)ReferralCreditPoints.get(8));
			paramTypes.add(0);

			Logger.log("modfifyReferralCreditPoints: "+updQry.toString(), "modfifyReferralCreditPoints.java", "ReferralCreditPoints", null, Logger.INFO, (String)ReferralCreditPoints.get(0));
			updateResult = repository.executeQuery(updQry, params, paramTypes,(String)ReferralCreditPoints.get(0));	
			
		}
		
		catch(Throwable t)
		{
			Logger.log("Error in modfifyReferralCreditPoints", "ReferralCreditPoints.java", "ReferralCreditPoints", t, Logger.CRITICAL, (String)ReferralCreditPoints.get(0));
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
	
	public ArrayList referFriendPopDetails(String groupId, String loginId,String rgtn)
	{		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	


		query.append(" 	SELECT										"); 					
		query.append(" 		b.rgtn,									"); 
		query.append("		b.recvNickName,							"); 
		query.append(" 		b.recvFirstName,						"); 
		query.append(" 		b.recvLastName,							"); 
		query.append(" 		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),b.bookingDate,106)",groupId) + ",	"); 
		query.append(" 		amount,									"); 
		query.append(" 		a.currencyCode, 						");
		query.append(" 		b.txnRefNo 								"); 
		query.append(" 	FROM 										"); 
		query.append(" 		ReferrerStatement a,					"); 
		query.append(" 		Transactions b							"); 
		query.append(" 	WHERE 										"); 
		query.append(" 		a.eventNo = b.rgtn						"); 
		query.append(" 	AND a.claimType = 'D'						"); 
		query.append(" 	AND	a.groupId = ?							"); 
		query.append(" 	AND	a.loginId = ?							"); 
		
		if(!rgtn.equals(""))
			query.append(" 	AND	b.rgtn = ?							"); 									

		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		
		if(!rgtn.equals(""))
		{			
			params.add(rgtn);
			paramTypes.add(0);
		}		
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in referFriendPop", "referFriendPop.java", "referFriendPop", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
		
	public ArrayList getReferralPassbook(String groupId, String loginId)
	{		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();	
		String nullCheck = SQLRepository.getNullCheck(groupId);

		query.append(" SELECT											");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append(" 		to_char(b.referralId),					");
		else
			query.append(" 		convert(varchar(20) ,b.referralId),		");
		
		query.append(" 		b.referralEmailId,							");
		query.append(" 		b.referralFirstName,						");
		query.append(" 		b.referralLastName,							");
		query.append(" 		" + rgUtil.convertDateFormat("convert(varchar, b.referralDate, 106)",groupId) + " date1,");
		query.append(" 		b.status,									");
		query.append(" 		" + nullCheck + "(a.reg ,0),							");
		query.append(" 		" + nullCheck + "(a.txn ,0),							");
		query.append(" 		" + nullCheck + "(a.debitTxn ,0),					");
		query.append(" 		'' currencyCode								");
		query.append(" FROM												");
		query.append(" 		ReferralDetails b LEFT JOIN					");
		query.append(" 		(											");
		query.append(" 			SELECT									");
		query.append(" 				referralId,							");
		query.append(" 				SUM(reg) reg,						");
		query.append(" 				SUM(txn) txn,						");
		query.append(" 				SUM(debitTxn) debitTxn				");
		query.append(" 	FROM  (									         ");
		query.append(" 				SELECT								");
		query.append(" 					referralId,						");
		query.append(" 					(CASE eventtype WHEN 'R' THEN SUM(amount) END) reg, ");
		query.append(" 					(CASE eventtype WHEN 'T' THEN   					");
		query.append(" 					 	(CASE 	WHEN claimType='C' THEN SUM(amount)		");
		query.append(" 					 	END) 						");
		query.append(" 					 END) txn, 						");
		query.append(" 					(CASE 	WHEN claimType='D' THEN SUM(amount)			");
		query.append(" 					END) debitTxn					");		
		query.append(" 				FROM								");
		query.append(" 					ReferrerStatement				");
		query.append(" 				WHERE								");
		query.append(" 					groupId = ?						");
		query.append(" 				AND loginId = ?						");
		query.append(" 				GROUP BY							");
		query.append(" 					referralId, eventtype, claimType) sheet	");
		query.append(" 			GROUP BY referralId						");
		query.append(" 		) a ON a.referralId = b.referralId			");
		query.append(" WHERE											");
		query.append(" 		b.referrerGroupId = ?						");
		query.append(" AND		b.referrerLoginId = ?					");
		query.append("					UNION							");
		query.append("SELECT											");
		query.append("		b.txnRefNo referralId,						");
		query.append("		b.recvNickName referralEmailId,				");
		query.append("		b.recvFirstName,							");
		query.append("		b.recvLastName,								");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(VARCHAR(20),b.bookingDate,106)",groupId) + " date1,	");
		query.append("		'D' status,									");
		query.append("		0 amt1,										");
		query.append("		amount,										");
		query.append("		0 amt2,										");
		query.append("		a.currencyCode								");
		query.append("FROM												");
		query.append("		ReferrerStatement a, Transactions b			");
		query.append("WHERE												");
		query.append("		a.eventNo = b.rgtn							");
		query.append("		AND a.claimType = 'D'						");
		query.append("		AND a.groupId = ?							");
		query.append("		AND a.loginId = ?							");
		query.append("		ORDER BY date1								");


		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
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
			Logger.log("Error in getStmt", "Statement.java", "Statement", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public boolean checkIsReferral(ArrayList userInfo)
	{
		ArrayList result   				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" 	SELECT											");
		query.append(" 		userId										");	
		query.append(" 	FROM											");
		query.append(" 		Sender										");		
		query.append(" 	WHERE											");
		query.append(" 		groupId = ?									");
		query.append(" 		AND userId = ?								");
		//query.append(" 		AND loginId = ?								");
		query.append(" 		AND marketingRef LIKE '%ReferFriend~%'		");
				
		params.add((String)userInfo.get(0));
		paramTypes.add(0);
		params.add((String)userInfo.get(1));
		paramTypes.add(0);
		params.add((String)userInfo.get(2));
		paramTypes.add(0);

		try
		{
			//Logger.log("checkIsReferral : " + query + "\nparams : " + params.toString(), "Referral.java", "Referral", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)userInfo.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIsReferral", "Referral.java", "Referral", t, Logger.CRITICAL, (String)userInfo.get(0));
		}
		finally
		{
			query 		= null;
			params 		= null;
			paramTypes  = null;
		}
		
		if(result!=null && result.size() > 0)
			return true;
		else 
			return false;	
		
	}


	public ArrayList getReferralList(ArrayList referralDataParam)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();
		String groupId = (String)referralDataParam.get(0);
		try
		{
			selectQry.append(" SELECT								");
			selectQry.append("		  a.referralId,		   			"); //0 
			selectQry.append("		  a.referrerGroupId,	   		"); //1
			selectQry.append("		  a.referrerUserId,      		"); //2
			selectQry.append("		  a.referrerLoginId,      		"); //3  
			selectQry.append("	      " + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.referralDate, 106)",groupId) + ",    "); //4  
			selectQry.append("	      a.referralFirstName,       	"); //5 
			selectQry.append("	      a.referralLastName,        	"); //6  
			selectQry.append("	      a.referralEmailId,         	"); //7 
			selectQry.append("	      a.referralMobile,          	"); //8  
			selectQry.append("	      a.referralCountryCode,     	"); //9   
			selectQry.append("	      a.status,                  	"); //10       
			selectQry.append("	      b.firstName,                  "); //11       
			selectQry.append("	      b.lastName,                  	"); //12       
			selectQry.append("	      a.source                  	"); //13       
			selectQry.append("  FROM								");
			selectQry.append("		ReferralDetails a,				"); 
			selectQry.append("		Sender b						"); 
			selectQry.append("  WHERE								");
			selectQry.append("		a.referrerGroupId = ?			");
			selectQry.append(" AND									");
			selectQry.append(" 		a.referrerUserId = b.userId	");
			selectQry.append(" AND									");
			selectQry.append(" 		a.referrerGroupId = b.groupId	");
			selectQry.append(" AND									");
			selectQry.append(" a.referralDate BETWEEN " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 00:00',104)",groupId) + " AND " + rgUtil.convertDateFormat("CONVERT(datetime, ? + ' 23:59',104)",groupId) + "");
			
			if(!((String)referralDataParam.get(1)).equals(""))
			{
				selectQry.append("  AND					 ");			
				selectQry.append("  a.referrerLoginId =  ? ");		
			}
			if(!((String)referralDataParam.get(4)).equals(""))
			{
				selectQry.append("  AND					 ");			
				selectQry.append("  a.status =  ?			 ");		
			}
			if(!((String)referralDataParam.get(6)).equals(""))
			{
				selectQry.append("  AND					 ");			
				selectQry.append("  a.referralCountryCode =  ?	 ");		
			}
			if(!((String)referralDataParam.get(5)).equals(""))
			{
				selectQry.append("  AND					 ");			
				selectQry.append("  a.source =  ?	     ");		
			}
			selectQry.append("    ORDER BY a.referralDate desc  "	);
			
			params.add(referralDataParam.get(0));
			paramTypes.add(0);
			params.add(referralDataParam.get(2)); 
			paramTypes.add(0);	
			params.add(referralDataParam.get(3)); 
			paramTypes.add(0);	

			if(!((String)referralDataParam.get(1)).equals(""))
			{
				params.add(referralDataParam.get(1));
				paramTypes.add(0);
			}
			if(!((String)referralDataParam.get(4)).equals(""))
			{
				params.add(referralDataParam.get(4));
				paramTypes.add(0);
			}
			if(!((String)referralDataParam.get(6)).equals(""))
			{
				params.add(referralDataParam.get(6));
				paramTypes.add(0);
			}
			if(!((String)referralDataParam.get(5)).equals(""))
			{
				params.add(referralDataParam.get(5));
				paramTypes.add(0);
			}

			try 
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)referralDataParam.get(0));
			}
			catch (Throwable t) 
			{
				Logger.log("Error in getReferralList() ", "Referral.java", "Referral", t, Logger.CRITICAL, (String)referralDataParam.get(0));				
			}

		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralList() ", "Referral.java", "Referral", t, Logger.CRITICAL, (String)referralDataParam.get(0));
			
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}


	public ArrayList getRORBalance(String loginId,String groupId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		String nullCheck = SQLRepository.getNullCheck(groupId);

		query.append("	SELECT																					");
		query.append("		groupId, loginId, " + nullCheck + "(sum(CR),0)- " + nullCheck + "(sum(dr),0) - " + nullCheck + "(sum(rdr),0) balance	");
		query.append("	FROM (																					");
		query.append("	SELECT																					");
		query.append("		groupId, loginId,																	");
		query.append("		(CASE claimType WHEN 'C' THEN SUM(amount) END) Cr,									");
		query.append("		(CASE claimType WHEN 'D' THEN SUM(amount) END) Dr, 0 RDR							");
		query.append("	FROM																					");
		query.append("		ReferrerStatement																	");	
		query.append("	WHERE																					");
		query.append("		loginId = ?																			");
		query.append("	AND	groupId = ?																			"); 
		query.append("	AND	canRedeem = 'Y'																		"); 
		query.append("		GROUP BY groupId, loginId, claimType												"); 
		query.append("  UNION																					"); 
		query.append("	SELECT																					"); 
		query.append("		c.sendGroupId , c.sendLoginId , 0 Cr, 0 dr  ,sum(value) RDR							"); 
		query.append("	FROM																					");
		query.append("		PromoBenefits a, TransactionStatusDetails b, Transactions c, PromoMaster d			"); 
		query.append("	WHERE																					"); 
		query.append("		c.rgtn = a.rgtn																		");	
		query.append("	AND	c.rgtn = b.rgtn																		"); 
		query.append("	AND	 b.rgtn = a.rgtn																	"); 
		query.append("	AND a.promoid = d.promoid																"); 
		query.append("	AND	c.sendLoginId  = ?																	");
		query.append("	AND c.sendgroupId = ?																	"); 
		query.append("	AND	b.recordStatus = 'A'																"); 
		query.append("	AND	b.statusCode in (101, 151, 152)														");
		query.append("	AND d.promoCode like 'RAF-%'															"); 
		query.append("	AND	a.isActive = 'Y'																	"); 
		query.append("	GROUP BY c.sendGroupId , c.sendLoginId													"); 
		query.append(" ) a																						"); 
		query.append(" GROUP BY groupId, loginId																");


		params.add(loginId);							
		paramTypes.add(0);	
		params.add(groupId);					
		paramTypes.add(0);	
		params.add(loginId);					
		paramTypes.add(0);	
		params.add(groupId);				
		paramTypes.add(0);	

		try
		{
			result = repository.getRepositoryItems(query,params,paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRORBalance", "getTotalRedeemableCredit.java", "getRORBalance", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params 			= null;
			paramTypes 		= null;
			query			= null;
		}
		return result;
	}
	
	public ArrayList getReferralDetailsList(String referralId, String groupId)
	{			
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");			
		query.append("		 referrerGroupId,      		");
		query.append("		 referrerUserId,       		");
		query.append("		 referrerLoginId,      		");
		query.append("		 referralDate,         		");
		query.append("		 referralFirstName,    		");
		query.append("		 referralLastName,     		");
		query.append("		 referralEmailId,      		");
		query.append("		 referralMobile				");
		query.append(" FROM								");
		query.append("		ReferralDetails				");
		query.append(" WHERE							");
		query.append("		referralId = ?				");
					
		params.add(referralId);
		paramTypes.add(0);
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralDetails", "ReferralDetails.java", "ReferralDetails", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getReferralHoldPoints(String groupId, String userId)
	{			
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");			
		query.append("		 sum(c.value) as value      ");
		query.append(" FROM								");
		query.append("		transactions a,				");
		query.append("		TransactionStatusDetails b ,");
		query.append("		PromoBenefits c ,			");
		query.append("		PromoMaster d				");
		query.append(" WHERE							");
		query.append("		a.rgtn = b.rgtn				");
		query.append("AND	a.rgtn = c.rgtn				");
		query.append("AND	c.promoId = d.promoId						");
		query.append("AND	a.rgtn = c.rgtn								");
		query.append("AND	a.sendGroupId = ?							");
		query.append("AND	d.promoCode like 'RAF-%'					");
		query.append("AND	b.statusCode in ('101','151','152','154')	");
		query.append("AND 	b.recordStatus = 'A'						");
		query.append("AND	a.rgtn like ?								");
						
		params.add(groupId);
		paramTypes.add(0);
		
		params.add(userId+"%");
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralHoldPoints", "ReferralDetails.java", "ReferralDetails", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}

	public int createReferralReg(ArrayList referralInfo)
	{    
		StringBuffer insQry								= new StringBuffer();
		StringBuffer updQry								= new StringBuffer();
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		int insertResult = -1;	
		int existRefId = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)referralInfo.get(0));
		
		existRefId = checkEmailExist(((String)referralInfo.get(0)),((String)referralInfo.get(1)),((String)referralInfo.get(5)));
		
		try
		{
			if(existRefId==-1)
			{
				insQry.append(" INSERT INTO ReferralDetails (					");
				insQry.append("		referrerGroupId,							");   
				insQry.append("		referrerUserId,								");   
				insQry.append("		referrerLoginId,							");  
				insQry.append("		referralDate,								");   
				insQry.append("		referralFirstName,							"); 
				insQry.append("		referralLastName,							");  
				insQry.append("		referralEmailId,							");			         
				insQry.append("		referralMobile,								");  
				insQry.append("		referralcountryCode,						");
				insQry.append("		status,										");				
				insQry.append("     updatedDate,								");
				insQry.append("     source )									");
				insQry.append("		VALUES (									"); 
				insQry.append(" ?,?,?," + currentdatetime + ",?,?,?,?,?,'R'," + currentdatetime + ",?)		");
		
				params.add((String)referralInfo.get(0)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(1)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(2)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(3)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(4)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(5)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(6)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(7)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(8)); 
				paramTypes.add(0);
				
				try 
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)referralInfo.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)referralInfo.get(0), new String [] { "REFERRALID" });
					else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)referralInfo.get(0))))
						insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)referralInfo.get(0), new String [] { "REFERRALID" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes,(String)referralInfo.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in createReferralReg", "Referral.java", "Referral", t, Logger.CRITICAL, (String)referralInfo.get(0));
					insertResult = -1;
				}
			}
			else 
			{
				updQry.append(" UPDATE	ReferralDetails  SET	");
				updQry.append("		referralDate		=  " + currentdatetime + ",	");
				updQry.append("		updatedDate		= " + currentdatetime + ",		");
				updQry.append("		status		= 'R' ,				");
				updQry.append("		referralFirstName  = ?,				"); 
				updQry.append("		referralLastName =   ?,				");  
				updQry.append("		referralMobile		= ? ,		");
				updQry.append("		referralcountryCode		= ?,  	");
				updQry.append("		source					= ?  	");
				updQry.append(" WHERE	referrerUserId		= ?		");				
				updQry.append(" AND		referrerGroupId		= ?		");
				updQry.append(" AND		referralEmailId		= ?		");
				updQry.append(" AND		referralId		= ?			");
				
				params.add((String)referralInfo.get(3)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(4)); 
				paramTypes.add(0);
				params.add((String)referralInfo.get(6));  //mobile
				paramTypes.add(0);
				params.add((String)referralInfo.get(7));  //countrycode
				paramTypes.add(0);
				params.add((String)referralInfo.get(8));  //source
				paramTypes.add(0);
				params.add((String)referralInfo.get(1)); //userid
				paramTypes.add(0);
				params.add((String)referralInfo.get(0)); //groupid
				paramTypes.add(0);
				params.add((String)referralInfo.get(5)); 
				paramTypes.add(0);
				params.add(""+existRefId); 
				paramTypes.add(0);
				
				try 
				{
					insertResult = repository.executeQuery(updQry,params, paramTypes, ((String)referralInfo.get(0)));
					if (insertResult>0)
					{
						insertResult=existRefId;//set referralId
					}
				}
				catch (Throwable t) 
				{
					Logger.log("Error in UpdateReferralDetails()", "Referral.java", "Referral", t, Logger.CRITICAL, (String)referralInfo.get(0));
					insertResult = -1;
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in createReferralReg()", "Referral.java", "Referral", t, Logger.CRITICAL, (String)referralInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
			updQry		=null;
		}
		return insertResult;
	}

	public ArrayList getReferralDetailsByToken(String groupId,String refId)
	{			
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");			
		query.append("		referralFirstName, 			");//0
		query.append("		referralLastName,			");//1
		query.append("		referralEmailId,	 		");//2
		query.append("		referralCountryCode, 		");//3
		query.append("		status,				 		");//4
		query.append("		referralMobile		 		");//5
		query.append(" FROM								");
		query.append("		ReferralDetails				");
		query.append(" WHERE							");
		query.append("		referrerGroupId = ?			");
		query.append(" AND								");
		query.append("		referralId = ?				");
					
		params.add(groupId);
		paramTypes.add(0);
		params.add(refId);
		paramTypes.add(0);
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralDetailsByToken", "ReferralDetails.java", "ReferralDetails", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public ArrayList getUserRefEarnlists(ArrayList earnData)
	{		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String nullCheck = SQLRepository.getNullCheck((String)earnData.get(0));
		
		query.append(" SELECT											");
		query.append(" 		a.userId,									");//0
		query.append(" 		a.referralId,								");//1
		query.append(" 		a.eventNo,									");//2
		query.append(" 		a.amount,									");//3
		query.append(" 		a.currencyCode,								");//4
		query.append("	      " + rgUtil.convertDateFormat("CONVERT(VARCHAR, a.eventDate, 106)",(String)earnData.get(0)) + " ,   "); //5 
		query.append(" 		a.particulars,								");// 6
		query.append(" 		b.referralEmailId,							");// 7
		query.append(" 		c.firstName,								");// 8
		query.append(" 		c.lastName									");// 9
		query.append(" FROM												");
		query.append(" 		ReferrerStatement a 						");
		query.append(" 		LEFT JOIN ReferralDetails b on a.referralId = b.referralId and a.referralId > 0 and a.groupId = b.referrerGroupId ");
		query.append(" 		LEFT JOIN UserMaster c on b.referralEmailId = c.loginId and c.groupId=a.groupId		");
		query.append(" 				WHERE								");
		query.append(" 					a.groupId = ?					");
		query.append(" 				AND a.userId = ?					");
		query.append(" 				AND a.eventtype = ?					");
		query.append(" 				AND a.claimType = ?					");
		query.append(" 				AND a.canRedeem = ?					");
		query.append(" 				ORDER BY a.eventDate				");
	/*	query.append(" 				GROUP BY							");
		query.append(" 					referralId, eventtype, claimType) sheet	");
		query.append(" 			GROUP BY referralId						");
		query.append(" 		) a ON a.referralId = b.referralId			");
		query.append(" WHERE											");
		query.append(" 		b.referrerGroupId = ?						");
		query.append(" AND		b.referrerLoginId = ?					");*/

		params.add((String)earnData.get(0));
		paramTypes.add(0);
		params.add((String)earnData.get(1));
		paramTypes.add(0);
		params.add((String)earnData.get(2));
		paramTypes.add(0);
		params.add((String)earnData.get(3));
		paramTypes.add(0);
		params.add((String)earnData.get(4));
		paramTypes.add(0);
	/*	params.add(groupId);
		paramTypes.add(0);
		params.add(loginId);
		paramTypes.add(0);*/
		
		

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,((String)earnData.get(0)));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserRefEarnlists", "Reffrral.java", "Statement", t, Logger.CRITICAL, (String)earnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		RGUtil.decryptRowData(result, 8,9);

		return result;
	}
	
	public ArrayList getUserRedeemCheck(ArrayList redeemCheck)
	{			
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");			
		query.append("		minTxnAmount, 				");//0
		query.append("		redeemValue,				");//1
		query.append("		redeemflatPercFlag,	 		");//2
		query.append("		isActive					");//3
		query.append(" FROM								");
		query.append("		ReferralRedeemMaster		");
		query.append(" WHERE							");
		query.append("		groupId = ?					");
		query.append(" AND	sendCountryCode = ?			");
		query.append(" AND	sendCurrencyCode = ?		");
		query.append(" AND	recvCountryCode = ?			");
		query.append(" AND	recvCurrencyCode = ?		");
		query.append(" AND	isActive = 'Y'				");
						
		params.add((String)redeemCheck.get(0));
		paramTypes.add(0);
		params.add((String)redeemCheck.get(1));
		paramTypes.add(0);
		params.add((String)redeemCheck.get(2));
		paramTypes.add(0);
		params.add((String)redeemCheck.get(3));
		paramTypes.add(0);
		params.add((String)redeemCheck.get(4));
		paramTypes.add(0);
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)redeemCheck.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getReferralDetailsByToken", "ReferralDetails.java", "ReferralDetails", t, Logger.CRITICAL, (String)redeemCheck.get(0));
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
