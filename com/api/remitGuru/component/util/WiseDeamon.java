package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;


public class WiseDeamon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getTransactionStatusDetailsLists(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		
		query.append(" SELECT								");
		query.append(" d.groupId,			                ");
		query.append(" a.sendUserId,		                ");
		query.append(" d.loginId,			                ");
		query.append(" a.txnRefNo,							");
		query.append(" a.rgtn,							    ");
		query.append(" a.wisetransactiondid,	            ");
		query.append(" a.recvAmount,                        ");
		query.append(" e.wiseprofileid,                     ");
		query.append(" f.wisereceiverid,                    ");
		query.append(" a.quoteId,                    		");
		query.append(" a.bankRefNo ,                   		");
		query.append(" e.ifrRegistrationCode                ");
		query.append(" FROM									");
		query.append(" Transactions a,				        ");
		query.append(" TransactionStatusDetails b,			");
		query.append(" status c,			                ");
		query.append(" usermaster d,                        ");
		query.append(" Sender e,                            ");
		query.append(" Receiver f		                    ");
		query.append(" WHERE								");		
		query.append(" a.rgtn = b.rgtn		                ");
		query.append(" and a.sendUserId=d.userId	        ");
		query.append("and a.sendUserId=e.userId             ");
		query.append("and a.sendUserId=f.userId             ");
		query.append("and a.recvNickName=f.nickName		    ");
		query.append(" AND b.statusCode = c.statusCode 	    ");
		query.append(" AND a.sendGroupId = ?				");	
		query.append(" AND b.statusCode = ?            		");
		query.append(" and a.wisetransactiondid is not null ");
		
		/*query.append(" SELECT				");
		query.append(" d.groupId,			");
		query.append(" a.sendUserId,		");
		query.append(" d.loginId,			");
		query.append(" a.txnRefNo,			");				
		query.append(" a.rgtn,				");			
		query.append(" a.wisetransactiondid,	");
		query.append(" a.recvAmount			");
		query.append(" FROM					");				
		query.append(" Transactions a,		");		
		query.append(" TransactionStatusDetails b,	");		
		query.append(" status c,			");
		query.append(" usermaster d			");
		query.append(" WHERE				");						
		query.append(" a.rgtn = b.rgtn		");
		query.append(" and a.sendUserId=d.userId	 ");
		query.append(" AND b.statusCode = c.statusCode 	 ");
		query.append(" AND a.sendGroupId = ?	");			
		query.append(" AND b.statusCode = ?	");
		query.append(" and a.wisetransactiondid is not null ");*/
		
		String txnStatusCode = (String)txnData.get(1);
		//to get the bank reference number for a transaction whose status is outgoing_payment_sent = 203
		if("203".equals(txnStatusCode)) {
			// get those records whose bankRefNo is null
			query.append(" AND a.bankRefNo IS NULL ");
		}		
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		params.add(txnStatusCode);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getTransactionStatusDetailsForRgtn(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT								");
		query.append(" d.groupId,			                ");
		query.append(" a.sendUserId,		                ");
		query.append(" d.loginId,			                ");
		query.append(" a.txnRefNo,							");
		query.append(" a.rgtn,							    ");
		query.append(" a.wisetransactiondid,	            ");
		query.append(" a.recvAmount,                        ");
		query.append(" e.wiseprofileid,                     ");
		query.append(" f.wisereceiverid,                    ");
		query.append(" a.quoteId ,                    		");
		query.append(" e.ifrRegistrationCode                 ");
		query.append(" FROM									");
		query.append(" Transactions a,				        ");
		query.append(" TransactionStatusDetails b,			");
		query.append(" status c,			                ");
		query.append(" usermaster d,                        ");
		query.append(" Sender e,                            ");
		query.append(" Receiver f		                    ");
		query.append(" WHERE								");		
		query.append(" a.rgtn = b.rgtn		                ");
		query.append(" and a.sendUserId=d.userId	        ");
		query.append("and a.sendUserId=e.userId             ");
		query.append("and a.sendUserId=f.userId             ");
		query.append("and a.recvNickName=f.nickName		    ");
		query.append(" AND b.statusCode = c.statusCode 	    ");
		query.append(" AND a.sendGroupId = ?				");	
		query.append(" AND a.rgtn = ?            		");
		
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsForRgtn", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateTransactionStatusDetails(String rgtn,String groupid,String statusCode, String wiseStatus, String apiStatusModDate, String recvAmount)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry		        = new StringBuffer();
		int updateResult		        = -1;

		try
		{
			updQry.append(" UPDATE transactionstatusdetails 	");
			updQry.append("		set statusCode=?,				");	//0
			updQry.append("		statusRemarks=?,				");	//4
			updQry.append("		updatedDate=GETDATE(),			");	//1
			updQry.append("		updatedBy='-7'				");	//2
			
			if (apiStatusModDate != null && !apiStatusModDate.isEmpty()) {

				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupid))) {
					updQry.append("	 ,apiStatusModDate = TO_TIMESTAMP_TZ(?, 'yyyy-MM-dd HH24:MI:SS') 	");
				} else {
					updQry.append("	 ,apiStatusModDate = CONVERT(DATETIME, ? ,120)	");
				}

				// amtArrivedDate - Funded - processing
				// dealUtilzeDate
				// riskClearDate
				// payDate - Paid out - outgoing-payment-sent
				// REFUNDDATE - funds_refunded

				switch (wiseStatus) {

				case "processing":
					if ("ORACLE".equals(SQLRepository.getDatabaseType(groupid))) {
						updQry.append("	 ,amtArrivedDate = TO_TIMESTAMP_TZ(?, 'yyyy-MM-dd HH24:MI:SS') 	");
					} else {
						updQry.append("	 ,amtArrivedDate = CONVERT(DATETIME, ? ,120)	");
					}
					break;
				case "outgoing_payment_sent":
					if ("ORACLE".equals(SQLRepository.getDatabaseType(groupid))) {
						updQry.append("	 ,payDate = TO_TIMESTAMP_TZ(?, 'yyyy-MM-dd HH24:MI:SS') 	");
					} else {
						updQry.append("	 ,payDate = CONVERT(DATETIME, ? ,120)	");
					}
					break;
				// case "incoming_payment_sent":break;
				// case "funds_converted":break;
				// case "bounced_back":break;
				// case "cancelled":break;
				case "funds_refunded":
					if ("ORACLE".equals(SQLRepository.getDatabaseType(groupid))) {
						updQry.append("	 ,REFUNDDATE = TO_TIMESTAMP_TZ(?, 'yyyy-MM-dd HH24:MI:SS') 	");
					} else {
						updQry.append("	 ,REFUNDDATE = CONVERT(DATETIME, ? ,120)	");
					}
					break;
				}
			}
			
			if("203".equals(statusCode) && recvAmount!=null)
				updQry.append("	 	,payAmount = ?				");
			
			updQry.append("		where rgtn=?					");	//3
			
			

			params.add(statusCode);
			paramTypes.add(0);
			params.add(wiseStatus);
			paramTypes.add(0);
			
			if (apiStatusModDate != null && !apiStatusModDate.isEmpty()) {
				params.add(apiStatusModDate);
				paramTypes.add(0);
				
				switch (wiseStatus) {
				case "processing":
				case "outgoing_payment_sent":
				case "funds_refunded":
					params.add(apiStatusModDate);
					paramTypes.add(0);
					break;
				}
			}
			
			if("203".equals(statusCode) && recvAmount!=null)
			{
				params.add(recvAmount);
				paramTypes.add(0);
			}
			
			params.add(rgtn);
			paramTypes.add(0);
			
			try
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "WiseDaemon.java", "WiseDaemon", null, Logger.INFO, groupid);
			}
			catch (Throwable t)
			{
				Logger.log("Error in updateTransactionStatusDetails Inner : ", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL, groupid);
				updateResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatusDetails : ", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL, groupid);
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
	
	public int updateWiseBankReferenceNumberForTransaction(String groupid, String rgtn, String bankingPartnerReference) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try {
			updQry.append(" UPDATE Transactions 				");
			updQry.append("		SET bankRefNo = ?				"); // 0
			updQry.append("		WHERE rgtn = ?					"); // 3

			params.add(bankingPartnerReference);
			paramTypes.add(0);

			params.add(rgtn);
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "WiseDaemon.java", "WiseDaemon", null, Logger.INFO, groupid);
			} catch (Throwable t) {
				Logger.log("Error in updateWiseBankReferenceNumberForTransaction Inner : ", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL, groupid);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateWiseBankReferenceNumberForTransaction : ", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL, groupid);
			updateResult = -1;
		}

		return updateResult;
	}
	
	public ArrayList checkDaemonStatus(String groupId, String daemonName)
	{
		ArrayList daemonResult   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");
		
		if(!"ORACLE".equals(repository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");
		
		query.append(" WHERE				");
		query.append(" 		groupId = ?		");
		query.append(" 	AND	daemonName = ?	");

		params.add(groupId);
		paramTypes.add(0);
		params.add(daemonName);
		paramTypes.add(0);

		try
		{
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus",  "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public void callWiseStatusAPI(String groupId,String txnStatusCode)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "WISE_STATUS_UPDATE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("WISE_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "WiseDaemon.java", "WiseDaemon", e, Logger.CRITICAL, groupId);
		}

		if(daemonResult != null && daemonResult.size() > 0)
		{
			for(int i=0; i < daemonResult.size(); i++)
			{
				String temp[] = (String [])daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("TRANSFAST_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "WiseDaemon.java", "WiseDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			WiseIntegrations wiseIntegrations=new WiseIntegrations();
						
			HashMap<String, String> resMap = new HashMap<>();
			HashMap<String, String> resGenAccToken=new HashMap<>();
			
			String txnRefNo ="", rgtn = "", sendUserId = "", statusCode = "",loginId = "",wisetransactiondid="",recvAmount="",convRateApplied = "";
			
			String quateId = "",profile = "",wiseReceiverId = "",bankRefNo = "";
			
			ArrayList txnData = new ArrayList();
			ArrayList txnUpData = new ArrayList();
			
			ArrayList userData = new ArrayList();
			userData.add(groupId);
			userData.add(txnStatusCode);
			
			try
			{
				txnData  = getTransactionStatusDetailsLists(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL);
			}
			
			String registrationCode = "";
			
			if(txnData != null &&  txnData.size() > 0)
			{
				Logger.log("txnData size :"+txnData.size(), "WiseDaemon.java", "WiseDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String [] temp		= (String [])txnData.get(x);
					try
					{
						groupId		= temp[0] == null ? "" : temp[0];
						sendUserId	= temp[1] == null ? "" : temp[1];
						loginId		= temp[2] == null ? "" : temp[2];
						txnRefNo	= temp[3] == null ? "" : temp[3];
						rgtn		= temp[4] == null ? "" : temp[4];
						wisetransactiondid	= temp[5] == null ? "" : temp[5];
						recvAmount	= temp[6] == null ? "" : temp[6];
						profile		= temp[7] == null ? "" : temp[7];
						wiseReceiverId	= temp[8] == null ? "" : temp[8];
						quateId	= temp[9] == null ? "" : temp[9];
						bankRefNo = temp[10] == null ? "" : temp[10];
						registrationCode = temp[11] == null ? "" : temp[11];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in getting  sendCountryData temp  : ", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("rgtn :"+rgtn+" txnRefNo :"+txnRefNo+  " sendUserId :"+sendUserId  +" loginId : "+loginId + " wisetransactiondid :"+wisetransactiondid+ " bankrefNo :"+bankRefNo, "WiseDaemon.java", "WiseDaemon", null, Logger.INFO,groupId);	
					
					if("203".equals(txnStatusCode) && !"".equals((bankRefNo)))
						continue;
					
					String accessToken = "",wiseStatus="",wiseErrors="", apiStatusModDate="";
					String processorName = "";
					String deliveryMode = "";
					String bankingPartnerReference = "";
					String bankingPartnerName = "";
					String mt103 = "";
					
					txnUpData = new ArrayList();
					txnUpData.add(groupId);
					txnUpData.add(sendUserId);
					txnUpData.add(loginId);
					txnUpData.add(registrationCode);
					
					try 
					{
						//resGenAccToken=(HashMap<String,String>)wiseIntegrations.generateAccessToken(txnUpData);
						resGenAccToken=(HashMap<String,String>)wiseIntegrations.getUsertToken(txnUpData);
						accessToken=(String)resGenAccToken.get("access_token");
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR  in calling generateAccessToken for accessToken : " , "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL,groupId);
					}
					
					if(accessToken!=null && !"".equals(accessToken))
					{
						txnUpData.add(rgtn);
						txnUpData.add(wisetransactiondid);
						txnUpData.add(accessToken);
					
						try
						{
							//to get the bank reference number for a transaction whose status is outgoing_payment_sent = 203
							if ("203".equals(txnStatusCode)) {
								resMap = wiseIntegrations.getWiseBankReferenceNumberForTransaction(txnUpData);
							} else
								resMap = wiseIntegrations.getWiseTransactionStatus(txnUpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling getWiseTransactionStatus for ref no : "+rgtn , "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL,groupId);
						}
						
						String wiseRate = "", wiseTargetAmount = "";
						
						if(null != resMap && resMap.size() > 0)
						{	
							wiseStatus 	= resMap.get("status") == null ? "" :resMap.get("status");
							apiStatusModDate = resMap.get("createdDate") == null ? "" :resMap.get("createdDate");
							wiseErrors	= resMap.get("errors") == null ? "" :resMap.get("errors");	
														
							if ("203".equals(txnStatusCode)) {
								wiseRate = resMap.get("rate") == null ? "" :resMap.get("rate");
								wiseTargetAmount = resMap.get("targetValue") == null ? "" :resMap.get("targetValue");
								processorName = resMap.get("processorName") == null ? "" : resMap.get("processorName");
								deliveryMode = resMap.get("deliveryMode") == null ? "" : resMap.get("deliveryMode");
								bankingPartnerReference = resMap.get("bankingPartnerReference") == null ? "" : resMap.get("bankingPartnerReference");
								bankingPartnerName = resMap.get("bankingPartnerName") == null ? "" : resMap.get("bankingPartnerName");
								mt103 = resMap.get("mt103") == null ? "" : resMap.get("mt103");
							}
						}
						
						Logger.log("wiseStatus :"+wiseStatus+  " wiseErrors :"+wiseErrors, "WiseDaemon.java", "WiseDaemon", null, Logger.INFO,groupId);
						
						if(!"".equals(wiseStatus))
						{
							// update status responses in transfast transaction details
							int updResult = -1;
							
							if("incoming_payment_sent".equals(wiseStatus))
								statusCode="101";
							else if("processing".equals(wiseStatus))
								statusCode="152";
							else if("funds_converted".equals(wiseStatus))
								statusCode="202";
							else if("outgoing_payment_sent".equals(wiseStatus))
								statusCode="203";
							else if("bounced_back".equals(wiseStatus))
								statusCode="302";
							else if("cancelled".equals(wiseStatus))
								statusCode="301";
							else if("funds_refunded".equals(wiseStatus))
								statusCode="307";
							else
								statusCode="101";
							
							if ("203".equals(statusCode)) 
							{
								wiseRate = resMap.get("rate") == null ? "" :resMap.get("rate");
								wiseTargetAmount = resMap.get("targetValue") == null ? "" :resMap.get("targetValue");
								
								ArrayList genToken = new ArrayList();
								genToken.add(groupId);
								genToken.add(sendUserId);
								genToken.add(loginId);
								
								genToken.add(quateId);
								genToken.add(wiseReceiverId);
								genToken.add(profile);
								genToken.add("");
								genToken.add(accessToken);
								genToken.add("");
								
								HashMap<String, String> updateQuote = (HashMap<String, String>) wiseIntegrations.updateQuote(genToken);
								Logger.log(" quoteId :: " + updateQuote.get("quoteId"), "API_Transactions.java", "WiseAPI", null, Logger.INFO);
								String quoteIdRetrive = (String) (updateQuote.get("quoteId") == null ? "" :updateQuote.get("quoteId"));
								String rateExpirationTime = (String) (updateQuote.get("rateExpirationTime") == null ? "" :updateQuote.get("rateExpirationTime"));
								
								if("".equals(wiseRate) || (Double.parseDouble(wiseRate) <= 0))
									wiseRate = (String) (updateQuote.get("rate") == null ? "" :updateQuote.get("rate"));
								
								String wiseTotalFees = (String) (updateQuote.get("total") == null ? "" :updateQuote.get("total"));
								
								if("".equals(wiseTargetAmount) || (Double.parseDouble(wiseTargetAmount) <= 0))
									wiseTargetAmount = (String) (updateQuote.get("targetAmount") == null ? "" :updateQuote.get("targetAmount"));
								
								if(null != wiseTargetAmount && !"".equals(wiseTargetAmount))
									recvAmount = wiseTargetAmount;
								
								if(null != wiseRate && !"".equals(wiseRate))
									convRateApplied = wiseRate;
								
								String errors=(String)(updateQuote.get("errors")== null ? "" :updateQuote.get("errors"));
								
								if(errors!=null && "".equals(errors))
								{
									
									//return txnRespDto; //TODO test for PATCH method pending
								}
								
								Logger.log("rgtn : "+ rgtn +" recvAmount :: " + recvAmount + " convRateApplied :"+convRateApplied, "API_Transactions.java", "WiseAPI", null, Logger.INFO);
							}
							
							try
							{
								if("HDFC".equals(groupId))
									updResult = updateTransactionStatusDetailsWithLocalTime(rgtn, groupId, statusCode, wiseStatus, apiStatusModDate, recvAmount,convRateApplied);
								else	
									updResult = updateTransactionStatusDetails(rgtn,groupId,statusCode,wiseStatus, apiStatusModDate, recvAmount);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + txnRefNo, "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL,groupId);
							}
							
							if(updResult!=-1 && "203".equals(statusCode))
							{
								//Send Transaction Booked Mail and SMS
								EventHandler eh = new EventHandler();
								eh.setGroupId(groupId); //Group Id
								eh.setUserId(sendUserId); //User Id
								eh.setRgtn(rgtn); //RGTN

								eh.setEventName("MAIL_TXN_STATUS_"+statusCode);
								eh.raiseEvent();

								eh.setEventName("SMS_TXN_STATUS_"+statusCode);
								eh.raiseEvent();
								
								eh.setEventName("MAIL_TXN_STATUS_RECV_"+statusCode);
								eh.raiseEvent();

								eh.setEventName("SMS_TXN_STATUS_RECV_"+statusCode);
								eh.raiseEvent();
							}
							
							if ("HDFC".equals(groupId) && updResult > 0 && (statusCode.equals("203") || statusCode.equals("307"))) {
								triggerTxnStatusUpdateEvents(groupId, sendUserId, rgtn, statusCode);
							}							
							
							Logger.log("updateTransactionStatusDetails : updResult :" + updResult, "WiseDaemon.java", "WiseDaemon", null, Logger.INFO, groupId.toUpperCase());
						} else if ("203".equals(txnStatusCode)) {
							if(null != bankingPartnerReference && !bankingPartnerReference.isEmpty()) {
								// update the bankingPartnerReference into transaction table 
								updateWiseBankReferenceNumberForTransaction(groupId, rgtn, bankingPartnerReference);	
							} else {
								// if we are getting blank reference number for 203 status then try to call the status update API, if this transaction is over 
								Logger.log("updateTransactionStatusDetails : bankingPartnerReference is null or blank", "WiseDaemon.java", "WiseDaemon", null, Logger.INFO, groupId.toUpperCase());
							}							
						}
					}
					else
					{
						Logger.log("Access Token is Blank for sendUserId :" + sendUserId , "WiseDaemon.java", "WiseDaemon", null, Logger.INFO,groupId.toUpperCase());
					}
				}
			}
		}
		else
		{
			Logger.log("updateTransactionStatusDetails Daemon Status :" + daemonStatus+": Is Daemon Active :" + daemonIsActive,  "WiseDaemon.java", "WiseDaemon", null, Logger.INFO, groupId);
		}
	}
	

	public int updateTxnStatusAfterWiseStausCheck(String groupId, String userId, String rgtn, String wiseStatus, String apiStatusModDate) {
		int updResult = -1;
		String statusCode = "";
		if ("incoming_payment_sent".equals(wiseStatus))
			statusCode = "101";
		else if ("processing".equals(wiseStatus))
			statusCode = "152";
		else if ("funds_converted".equals(wiseStatus))
			statusCode = "202";
		else if ("outgoing_payment_sent".equals(wiseStatus))
			statusCode = "203";
		else if ("bounced_back".equals(wiseStatus))
			statusCode = "302";
		else if ("cancelled".equals(wiseStatus))
			statusCode = "301";
		else if ("funds_refunded".equals(wiseStatus))
			statusCode = "307";
		else
			statusCode = "101";
		
		String recvAmount = null;
		String convRateApplied = null;
		
		if ("203".equals(statusCode)) 
		{
			ArrayList txnUpData = new ArrayList();
			
			ArrayList userData = new ArrayList();
			userData.add(groupId);
			userData.add(rgtn);
			
			try
			{
				txnUpData  = getTransactionStatusDetailsForRgtn(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL);
			}
			
			String sendUserId ="",loginId = "",txnRefNo = "",wisetransactiondid = "",profile ="",wiseReceiverId = "",quateId= "", registrationCode = "";
			if(txnUpData != null &&  txnUpData.size() > 0)
			{
					
				String [] temp		= (String [])txnUpData.get(0);
				try
				{
					groupId		= temp[0] == null ? "" : temp[0];
					sendUserId	= temp[1] == null ? "" : temp[1];
					loginId		= temp[2] == null ? "" : temp[2];
					txnRefNo	= temp[3] == null ? "" : temp[3];
					rgtn		= temp[4] == null ? "" : temp[4];
					wisetransactiondid	= temp[5] == null ? "" : temp[5];
					//recvAmount	= temp[6] == null ? "" : temp[6];
					profile		= temp[7] == null ? "" : temp[7];
					wiseReceiverId	= temp[8] == null ? "" : temp[8];
					quateId	= temp[9] == null ? "" : temp[9];
					registrationCode	= temp[10] == null ? "" : temp[10];
				}
				catch(Throwable t)
				{
					Logger.log("ERROR: error in getting  sendCountryData temp  : ", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL);
				}
			}
			
			String accessToken = "";
			HashMap<String, String> resGenAccToken=new HashMap<>();
			WiseIntegrations wiseIntegrations=new WiseIntegrations();
			
			txnUpData = new ArrayList();
			txnUpData.add(groupId);
			txnUpData.add(sendUserId);
			txnUpData.add(loginId);
			txnUpData.add(registrationCode);
			
			try 
			{
				//resGenAccToken=(HashMap<String,String>)wiseIntegrations.generateAccessToken(txnUpData);
				resGenAccToken=(HashMap<String,String>)wiseIntegrations.getUsertToken(txnUpData);
				accessToken=(String)resGenAccToken.get("access_token");
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling generateAccessToken for accessToken : " , "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(null != accessToken  && !"".equals(accessToken))
			{
				//txnUpData = new ArrayList();
					
				txnUpData.add(rgtn);
				txnUpData.add(wisetransactiondid);
				txnUpData.add(accessToken);
				
				Map<String, String> resMap = new HashMap<String, String>();
				
				String wiseRate = "", wiseTargetAmount = "";
								
				try
				{						
					resMap = wiseIntegrations.getWiseTransactionStatus(txnUpData);
				}
				catch(Throwable t)
				{	
					Logger.log("ERROR  in calling getWiseTransactionStatus for ref no : " +rgtn, "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL,groupId);
				}
					
				if(null != resMap && resMap.size() > 0)
				{
					wiseRate			= resMap.get("rate")		== null ? "" :resMap.get("rate");
					wiseTargetAmount	= resMap.get("targetValue") == null ? "" :resMap.get("targetValue");
				}				
				
				Boolean callApi = false;
				
				if("".equals(wiseRate) || (Double.parseDouble(wiseRate) <= 0))
					callApi = true;
				
				if ("".equals(wiseTargetAmount) || (Double.parseDouble(wiseTargetAmount) <= 0))
					callApi = true;
				
				if(callApi)
				{
					ArrayList genToken = new ArrayList();
					genToken.add(groupId);
					genToken.add(sendUserId);
					genToken.add(loginId);
					
					genToken.add(quateId);
					genToken.add(wiseReceiverId);
					genToken.add(profile);
					genToken.add("");
					genToken.add(accessToken);
					genToken.add("");
					
					HashMap<String, String> updateQuote = (HashMap<String, String>) wiseIntegrations.updateQuote(genToken);
					Logger.log(" quoteId :: " + updateQuote.get("quoteId"), "API_Transactions.java", "WiseAPI", null, Logger.INFO);
					String quoteIdRetrive = (String) updateQuote.get("quoteId");
					String rateExpirationTime = (String) updateQuote.get("rateExpirationTime");
					
					if(null != wiseRate && !"".equals(wiseRate))
						wiseRate = (String) updateQuote.get("rate");
					
					String wiseTotalFees = (String) updateQuote.get("total");
					
					if(null != wiseTargetAmount && !"".equals(wiseTargetAmount))
						wiseTargetAmount = (String) updateQuote.get("targetAmount");

					String errors=(String)updateQuote.get("errors");
					
					if(errors!=null && "".equals(errors))
					{
						
						//return txnRespDto; //TODO test for PATCH method pending
					}
				}
				
				if(null != wiseTargetAmount && !"".equals(wiseTargetAmount))
					recvAmount = wiseTargetAmount;
				
				if(null != wiseRate && !"".equals(wiseRate))
					convRateApplied = wiseRate;				
			}
			
			Logger.log("rgtn : "+ rgtn +" recvAmount :: " + recvAmount + " convRateApplied :"+convRateApplied, "API_Transactions.java", "WiseAPI", null, Logger.INFO);
		}
		try {
			if("HDFC".equals(groupId))
				updResult = updateTransactionStatusDetailsWithLocalTime(rgtn, groupId, statusCode, wiseStatus, apiStatusModDate, recvAmount,convRateApplied);
			else	
				updResult = updateTransactionStatusDetails(rgtn, groupId, statusCode, wiseStatus, apiStatusModDate, null);
			
			if ("HDFC".equals(groupId) && updResult > 0 && (statusCode.equals("203") || statusCode.equals("307"))) {
				triggerTxnStatusUpdateEvents(groupId, userId, rgtn, statusCode);
			}
			
		} catch (Throwable t) {
			Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + rgtn, "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL, groupId);
		}
		return updResult;
	}
	
	public int updateTransactionStatusDetailsWithLocalTime(String rgtn, String groupid, String statusCode, String wiseStatus, String apiStatusModDate, String recvAmount,String convRateApplied) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try {
			updQry.append(" UPDATE transactionstatusdetails 	");
			updQry.append("		set statusCode=?,				"); // 0
			updQry.append("		statusRemarks=?,				"); // 4
			updQry.append("		updatedDate=GETDATE(),			"); // 1
			updQry.append("		updatedBy='-7'				"); // 2

			if (apiStatusModDate != null && !apiStatusModDate.isEmpty()) {
				if ("ORACLE".equals(SQLRepository.getDatabaseType(groupid))) {
					updQry.append("	 ,apiStatusModDate = TO_TIMESTAMP_TZ(?, 'yyyy-MM-dd HH24:MI:SS') 	");
				} else {
					updQry.append("	 ,apiStatusModDate = CONVERT(DATETIME, ? ,120)	");
				}
			}

			switch (wiseStatus) {
			// amtArrivedDate - Funded - processing
			// dealUtilzeDate
			// riskClearDate
			// payDate - Paid out - outgoing-payment-sent
			// REFUNDDATE - funds_refunded
			//updQry.append("	 ,amtArrivedDate = " + SQLRepository.getCurrentDatetime(groupid) + " AT TIME ZONE 'America/New_York'	");
			case "processing":
				updQry.append("	 ,amtArrivedDate = TO_TIMESTAMP_TZ('"+apiStatusModDate+"', 'yyyy-MM-dd HH24:MI:SS') 	");
				break;
				//updQry.append("	 ,payDate = " + SQLRepository.getCurrentDatetime(groupid) + " AT TIME ZONE 'America/New_York' 	");
			case "outgoing_payment_sent":
				updQry.append("	 ,payDate = TO_TIMESTAMP_TZ('"+apiStatusModDate+"', 'yyyy-MM-dd HH24:MI:SS') 	");
				break;
			// case "incoming_payment_sent":break;
			// case "funds_converted":break;
			// case "bounced_back":break;
			// case "cancelled":break;
				//updQry.append("	 ,REFUNDDATE = " + SQLRepository.getCurrentDatetime(groupid) + " AT TIME ZONE 'America/New_York'	");
			case "funds_refunded":
				updQry.append("	 ,REFUNDDATE = TO_TIMESTAMP_TZ('"+apiStatusModDate+"', 'yyyy-MM-dd HH24:MI:SS') 	");
				break;
			}

			if ("203".equals(statusCode) && null != recvAmount && !"".equals(recvAmount)) {
				updQry.append("	 	,payAmount = ?				");
			}
			
			if ("203".equals(statusCode) && null != convRateApplied && !"".equals(convRateApplied)) {
				updQry.append("	 	,conversionRateApplied = ?				");
			}

			updQry.append("		where rgtn=?					"); // 3
			
			
			//if("203".equals(statusCode))
				//updQry.append("		AND  statusCode != ?		"); // 4 - do not update the same status again

			params.add(statusCode);
			paramTypes.add(0);
			params.add(wiseStatus);
			paramTypes.add(0);

			if (apiStatusModDate != null && !apiStatusModDate.isEmpty()) {
				params.add(apiStatusModDate);
				paramTypes.add(0);
			}

			if ("203".equals(statusCode) && null != recvAmount && !"".equals(recvAmount)) {
				params.add(recvAmount);
				paramTypes.add(0);
			}
			
			if ("203".equals(statusCode) && null != convRateApplied && !"".equals(convRateApplied)) {
				params.add(convRateApplied);
				paramTypes.add(0);
			}

			params.add(rgtn);
			paramTypes.add(0);

			//if("203".equals(statusCode))
			/*{
				params.add(statusCode);
				paramTypes.add(0);
			}
			*/
			if("processing".equals(wiseStatus))
			{
				updQry.append("		AND  (statusCode != ?			");
				updQry.append("		OR amtArrivedDate is null)		");
				
				params.add(statusCode);
				paramTypes.add(0);
			}
			else if("outgoing_payment_sent".equals(wiseStatus))
			{
				updQry.append("		AND  (statusCode != ?			");
				updQry.append("		OR payDate is null)				");
				
				params.add(statusCode);
				paramTypes.add(0);
			}
			else if("funds_refunded".equals(wiseStatus))
			{
				updQry.append("		AND  (statusCode != ?			");
				updQry.append("		OR REFUNDDATE is null)			");
				
				params.add(statusCode);
				paramTypes.add(0);
			}
			
			//params.add(statusCode);
			//paramTypes.add(0);
		

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log(" updQry : " + updQry + " \n params : " + params + "\n updateResult : " + updateResult, "WiseDaemon.java", "WiseDaemon", null, Logger.INFO, groupid);
			} catch (Throwable t) {
				Logger.log("Error in updateTransactionStatusDetailsWithLocalTime Inner : ", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL, groupid);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateTransactionStatusDetailsWithLocalTime : ", "WiseDaemon.java", "WiseDaemon", t, Logger.CRITICAL, groupid);
			updateResult = -1;
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}

		return updateResult;
	}

	private void triggerTxnStatusUpdateEvents(String groupId, String userId, String rgtn, String status) {
		EventHandler eh = new EventHandler();
		eh.setGroupId(groupId);
		eh.setUserId(userId);
		eh.setRgtn(rgtn);
		eh.setEventName("US_IN_SMS_TXN_" + status);
		eh.raiseEvent();
		eh.setEventName("US_IN_MAIL_TXN_" + status);
		eh.raiseEvent();
	}
	
}
