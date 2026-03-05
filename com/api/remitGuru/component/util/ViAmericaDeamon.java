package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.ViAmericaIntegrationController;
import com.api.remitGuru.webapi.entity.SingxApiRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaRequestDTO;
import com.api.remitGuru.webapi.entity.ViAmericaTxnRequestDTO;

public class ViAmericaDeamon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	RGUtil rgUtil = new RGUtil();

	public ArrayList getTransactionStatusDetailsLists(ArrayList txnData)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();

		query.append(" SELECT									");
		query.append("		d.groupId,							");
		query.append("		a.sendUserId,						");
		query.append("		d.loginId,							");
		query.append("		a.txnRefNo,							");
		query.append("		a.rgtn,								");
		query.append("		a.viaTransactionUuid,				");
		query.append("		a.sendCountryCode,					");
		query.append("		a.recvAmount,						"); // 7
		query.append("		b.statusCode						"); // 8
		query.append(" FROM										");
		query.append("		Transactions a,						");
		query.append("		TransactionStatusDetails b,			");
		query.append("		status c,							");
		query.append("		usermaster d						");
		query.append(" WHERE									");
		query.append("		a.rgtn			= b.rgtn			");
		query.append(" AND	a.sendUserId	= d.userId			");
		query.append(" AND	a.sendGroupId	= d.groupId			");
		query.append(" AND	b.statusCode	= c.statusCode		");
		query.append(" AND	a.sendGroupId	= ?					");
		query.append(" AND	b.statusCode NOT IN ('301','203')	");
		query.append(" AND	b.recordStatus = 'A'				");
	
		params.add((String) txnData.get(0));
		paramTypes.add(0);
		
		if("SINGX".equalsIgnoreCase((String) txnData.get(2)))
		{
			query.append(" AND	a.PROCESSINGPARTNER = 'SINGX' 		");
			query.append(" AND	b.statusCode = ? 					");
			
			params.add((String) txnData.get(1));
			paramTypes.add(0);
		}
		else
		{
			query.append(" AND	a.sendModeCode = 'ACH' 				");
			query.append(" AND	a.viaTransactionUuid IS NOT NULL 	");
		}
		
		try 
		{
			result = rgUtil.repository.getRepositoryItems(query, params, paramTypes, (String) txnData.get(0));
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "ViAmericaDaemon.java", "ViAmericaDaemon", t,Logger.CRITICAL, (String) txnData.get(0));
		} 
		finally 
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}

	public ArrayList getTxnUserDetails(ArrayList txnData)
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
				
		query.append(" SELECT DISTINCT							");
		query.append("		a.sendUserId,						");
		query.append("		c.loginId							");
		query.append(" FROM										");
		query.append("		Transactions a,						");
		query.append("		TransactionStatusDetails b,			");
		query.append("		usermaster c						");
		query.append(" WHERE									");
		query.append("		a.rgtn			= b.rgtn			");
		query.append(" AND	a.sendGroupId	= ?					");
		query.append(" AND	a.sendGroupId	= c.groupId			");
		query.append(" AND	a.sendUserId	= c.userId			");
		query.append(" AND	b.statusCode NOT IN ('301','203')	");
		query.append(" AND	b.recordStatus	= 'A'				");
		query.append(" AND	a.viaTransactionUuid IS NOT NULL 	");
		
		if("SQL".equals(SQLRepository.getDatabaseType((String) txnData.get(0))))
			query.append(" AND	a.viaTransactionUuid != '' 		");

		params.add((String) txnData.get(0));
		paramTypes.add(0);

		try 
		{
			result = rgUtil.repository.getRepositoryItems(query, params, paramTypes, (String) txnData.get(0));
			
			Logger.log("getTxnUserDetails params : " + params + " : result : " + result.size(), "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", null ,Logger.INFO, (String) txnData.get(0));
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "ViAmericaDaemon.java", "ViAmericaDaemon", t,Logger.CRITICAL, (String) txnData.get(0));
		} 
		finally 
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}

	public int updateTransactionStatusDetails(String rgtn, String groupid, String statusCode, String recvAmount) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try
		{
			updQry.append(" UPDATE transactionstatusdetails 	");
			updQry.append("		set statusCode=?,				"); // 0
			updQry.append("		updatedDate=GETDATE(),			"); // 1
			updQry.append("		updatedBy='-7'				"); // 2

			if ("203".equals(statusCode))
				updQry.append("	 	,payAmount = ?				");

			updQry.append("		where rgtn=?					"); // 3

			params.add(statusCode);
			paramTypes.add(0);

			if ("203".equals(statusCode)) 
			{
				params.add(recvAmount);
				paramTypes.add(0);
			}

			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				updateResult = rgUtil.repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log(" updQry : " + updQry + "\n params : " + params + "\n updateResult : " + updateResult, "ViAmericaDaemon.java", "ViAmericaDaemon", null, Logger.INFO, groupid);
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransactionStatusDetails Inner : ", "ViAmericaDaemon.java","ViAmericaDaemon", t, Logger.CRITICAL, groupid);
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in updateTransactionStatusDetails : ", "ViAmericaDaemon.java", "ViAmericaDaemon", t,Logger.CRITICAL, groupid);
			updateResult = -1;
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			updQry = null;
		}

		return updateResult;
	}
	
	public int updateTransactionStatusFolioDetails(String folio, String groupid, String statusCode) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try
		{
			updQry.append(" UPDATE transactionstatusdetails 	");
			updQry.append("		set statusCode = ?,				"); // 0
			updQry.append("		updatedDate=GETDATE(),			"); // 1
			updQry.append("		updatedBy='-7'				"); // 2

			params.add(statusCode);
			paramTypes.add(0);
			
			if ("203".equals(statusCode))
			{
				updQry.append("	 	,payAmount = (SELECT recvAmount FROM transactions WHERE viaFolioId = ?)	");
				
				params.add(folio);
				paramTypes.add(0);
			}

			updQry.append("		where rgtn = (SELECT rgtn FROM transactions WHERE viaFolioId = ?) "); // 3
			updQry.append("		AND statusCode != ?				"); // 4

			params.add(folio);
			paramTypes.add(0);
			params.add(statusCode);
			paramTypes.add(0);

			try
			{
				updateResult = rgUtil.repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log("updateTransactionStatusFolioDetails updQry : " + updQry + "\n params : " + params + "\n updateResult : " + updateResult, "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", null, Logger.INFO, groupid);
			} 
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransactionStatusDetails Inner : ", "ViAmericaDaemon.java","ViAmericaDaemon_c2r", t, Logger.CRITICAL, groupid);
				updateResult = -1;
			}
		} 
		catch (Throwable t) 
		{
			Logger.log("Error in updateTransactionStatusDetails : ", "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", t,Logger.CRITICAL, groupid);
			updateResult = -1;
		} 
		finally 
		{
			params = null;
			paramTypes = null;
			updQry = null;
		}

		return updateResult;
	}

	public ArrayList checkDaemonStatus(String groupId, String daemonName) 
	{
		ArrayList daemonResult = new ArrayList();
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();

		query.append(" SELECT				");
		query.append("		daemonName,		");
		query.append("		status,			");
		query.append("		isActive		");
		query.append(" FROM					");
		query.append("		Daemons			");

		if (!"ORACLE".equals(repository.getDatabaseType(groupId)))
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
			daemonResult = rgUtil.repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in checkDaemonStatus", "ViAmericaDaemon.java", "ViAmericaDaemon", t, Logger.CRITICAL,groupId);
		} 
		finally 
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return daemonResult;
	}

	public void callViaStatusAPI1(String groupId, String txnStatusCode) 
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		groupId = groupId.toUpperCase();
		
		try 
		{
			daemonResult = checkDaemonStatus(groupId, "VIA_STATUS_UPDATE_DAEMON");
		} 
		catch (Exception e) 
		{
			Logger.log("VIA_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : " + groupId,"ViAmericaDaemon.java", "ViAmericaDaemon_c2r", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && daemonResult.size() > 0) 
		{
			for (int i = 0; i < daemonResult.size(); i++)
			{
				String temp[] = (String[]) daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("VIA_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			String txnRefNo = "", rgtn = "", sendUserId = "", loginId = "", viatransactiondid = "", countryCode = "", recvAmount = "";

			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();

			userData.add(groupId);
			userData.add(txnStatusCode);

			try 
			{
				txnData = getTxnUserDetails(userData);
			} 
			catch (Throwable t) 
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ","ViAmericaDaemon.java", "ViAmericaDaemon_c2r", t, Logger.CRITICAL,groupId);
			}

			Logger.log("txnData size :" + txnData.size(), "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", null, Logger.INFO, groupId);

			if (txnData != null && txnData.size() > 0)
			{
				for (int x = 0; x < txnData.size(); x++) 
				{
					String[] temp = (String[]) txnData.get(x);
					
					try 
					{
						sendUserId	= temp[0] == null ? "" : temp[0];
						loginId		= temp[1] == null ? "" : temp[1];
					} 
					catch (Throwable t) 
					{
						Logger.log("ERROR: error in getting getTransactionStatusDetailsLists temp  : ", "ViAmericaDaemon.java",	"ViAmericaDaemon_c2r", t, Logger.CRITICAL, groupId);
					}

					Logger.log(" sendUserId : " + sendUserId + " : loginId : " + loginId, "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", null, Logger.INFO, groupId);

					ViAmericaTxnRequestDTO viAmericaTxnReqtDTO = new ViAmericaTxnRequestDTO();
					
					viAmericaTxnReqtDTO.setGroupId(groupId);
					viAmericaTxnReqtDTO.setUserId(sendUserId);
					viAmericaTxnReqtDTO.setLoginId(loginId);
								
					ViAmericaRequestDTO viAmericaRequestDTO		= new ViAmericaRequestDTO();
					ViAmericaIntegrationController viaQryCntrl 	= new ViAmericaIntegrationController();
					ViAmericaIntegrations viaIntegration 		= new ViAmericaIntegrations();
					
					userData = new ArrayList();
							
					try
					{
						userData = viaQryCntrl.getSenderDetails(sendUserId, groupId);
					}
					catch(Throwable t)
					{	
						Logger.log("ERROR: in calling via getSenderDetails method for loginId : " + loginId, "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", t, Logger.CRITICAL,groupId);
					}
					
					String id_token = "", idSenderGlobal = "";
					
					if(userData.size() > 0 && userData != null)
					{
						for(int y = 0; y < userData.size(); y++) // loop for row
						{
							String [] tempUser = (String [])userData.get(y);
							
							id_token		= tempUser[14] == null ? "" :  tempUser[14];
							idSenderGlobal	= tempUser[16] == null ? "" :  tempUser[16];
						}
					}
					
					Logger.log("1.  " + loginId + " : id_token : " + id_token + "\n idSenderGlobal : " + idSenderGlobal, "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", null, Logger.INFO,groupId);
					
					if("".equals(id_token))
					{
						viAmericaRequestDTO.setGroupId(groupId);
						viAmericaRequestDTO.setUserId(sendUserId);
						viAmericaRequestDTO.setEmailId(loginId);
						viAmericaRequestDTO.setPassword("");
						viAmericaRequestDTO.setDevicekey("123456");
						
						Map<String, String> viaLogin = (Map<String, String>)viaIntegration.viaLogin(viAmericaRequestDTO) ;
					
						Logger.log("2.  " + loginId + " : viaLogin : " + viaLogin, "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", null, Logger.INFO,groupId);
						
						id_token		= (String)viaLogin.get("id_token")			== null ? "" : (String)viaLogin.get("id_token");
						idSenderGlobal	= (String)viaLogin.get("idSenderGlobal")	== null ? "" : (String)viaLogin.get("idSenderGlobal");
					}

					viAmericaTxnReqtDTO.setIdSenderGlobal(idSenderGlobal);
					viAmericaTxnReqtDTO.setViaIdToken(id_token);
					
					if(!"".equals(id_token))
					{
						//call via sign up api
						viaIntegration = new ViAmericaIntegrations();
						
						try
						{
							Map<String, Object> getTransactionStatusIndividual = (Map<String, Object>) viaIntegration.getTransactionStatus(viAmericaTxnReqtDTO);
						
							Logger.log(" getTransactionStatusIndividual : " + getTransactionStatusIndividual, "ViAmericaDaemon.java","ViAmericaDaemon_c2r", null, Logger.INFO, groupId);
	
							org.json.JSONArray arrJson = (org.json.JSONArray) getTransactionStatusIndividual.get("activities");
							
							Logger.log(" arrJson : " + arrJson, "ViAmericaDaemon.java", "ViAmericaDaemon", null, Logger.INFO, groupId);
	
							String[] jsonArr = null;
							
							for (int i = 0; i < arrJson.length(); i++)
							{
								org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
								
								String statusCode	= (String) jsonProductObject.get("statusCode")	== null ? "" : (String) jsonProductObject.get("statusCode");
								String Folio 		= (String) jsonProductObject.get("Folio")		== null ? "" : (String) jsonProductObject.get("Folio");
								
								Logger.log(" statusCode : " + statusCode, "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", null, Logger.INFO, groupId);
								
								if (statusCode != null && !"".equals(statusCode)) 
								{
									int updResult = -1;
									String viaStatusCode = statusCode;
									
									if ("I".equals(statusCode))
										statusCode = "122";
									else if ("H".equals(statusCode))
										statusCode = "121";
									else if ("A".equals(statusCode))
										statusCode = "301";
									else if ("E".equals(statusCode))
										statusCode = "304";
									else if ("T".equals(statusCode))
										statusCode = "122";
									else if ("P".equals(statusCode))
										statusCode = "203";
									else if ("C".equals(statusCode))
										statusCode = "302";
									else
										statusCode = "101";
																
									try 
									{
										updResult = updateTransactionStatusFolioDetails(Folio, groupId, statusCode);
									} 
									catch (Throwable t) 
									{
										Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + txnRefNo,"ViAmericaDaemon.java", "ViAmericaDaemon_c2r", t, Logger.CRITICAL, groupId);
									}
	
									Logger.log("updateTransactionStatusDetails : updResult :" + updResult, "ViAmericaDaemon.java","ViAmericaDaemon_c2r", null, Logger.INFO, groupId.toUpperCase());
									
									if(updResult > 0 && ("121".equals(statusCode) || "304".equals(statusCode) || "122".equals(statusCode) || "302".equals(statusCode)) && "C2R".equalsIgnoreCase(groupId)) 
									{
										// Send Transaction processing Mail and SMS
										EventHandler eh = new EventHandler();
										eh.setGroupId(groupId); // Group Id
										eh.setUserId(sendUserId); // User Id
										eh.setRgtn(rgtn); // RGTN
	
										eh.setEventName("MAIL_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("SMS_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
									}
	
									if(updResult > 0 && "301".equals(statusCode)) 
									{
										// Send Transaction cancelled Mail and SMS
										EventHandler eh = new EventHandler();
										eh.setGroupId(groupId); // Group Id
										eh.setUserId(sendUserId); // User Id
										eh.setRgtn(rgtn); // RGTN
	
										eh.setEventName("MAIL_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("SMS_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
									}
	
									if(updResult > 0 && "203".equals(statusCode)) 
									{
										// Send Transaction Booked Mail and SMS
										EventHandler eh = new EventHandler();
										eh.setGroupId(groupId); // Group Id
										eh.setUserId(sendUserId); // User Id
										eh.setRgtn(rgtn); // RGTN
	
										eh.setEventName("MAIL_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("SMS_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("MAIL_TXN_STATUS_RECV_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("SMS_TXN_STATUS_RECV_" + statusCode);
										eh.raiseEvent();
	
										if("MF".equals(groupId)) 
										{
											// call sendTransaction and authorizeTransaction and update its status in DB
											new RexTransactionStatusUpdateHandler().callSendAndAuthorizeTransaction(groupId,sendUserId, txnRefNo, rgtn, viaStatusCode);
										}
									}								
								} 
								else 
								{
									Logger.log("statusCode is Blank :", "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", null, Logger.INFO, groupId.toUpperCase());
								}
							}
						} 
						catch (Throwable t) 
						{
							Logger.log(" ERROR: error in getting ", "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", t, groupId);
						}	
					}
					else
					{
						Logger.log("Login token not found", "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", null, groupId);
					}
				}
			}
		} 
		else
		{
			Logger.log("updateTransactionStatusDetails Daemon Status :" + daemonStatus + ": Is Daemon Active :"+ daemonIsActive, "ViAmericaDaemon.java", "ViAmericaDaemon_c2r", null, Logger.INFO, groupId);
		}
	}
	
	public void callViaStatusAPI(String groupId, String txnStatusCode) 
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		groupId = groupId.toUpperCase();
		
		try 
		{
			daemonResult = checkDaemonStatus(groupId, "VIA_STATUS_UPDATE_DAEMON");
		} 
		catch (Exception e) 
		{
			Logger.log("VIA_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : " + groupId,"ViAmericaDaemon.java", "ViAmericaDaemon", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && daemonResult.size() > 0) 
		{
			for (int i = 0; i < daemonResult.size(); i++)
			{
				String temp[] = (String[]) daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("VIA_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "ViAmericaDaemon.java", "ViAmericaDaemon", null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			String txnRefNo = "", rgtn = "", sendUserId = "", statusCode = "", loginId = "", viatransactiondid = "", countryCode = "", recvAmount = "";

			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();

			userData.add(groupId);
			userData.add(txnStatusCode);
			userData.add("VIA");

			try 
			{
				txnData = getTransactionStatusDetailsLists(userData);
			} 
			catch (Throwable t) 
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ","ViAmericaDaemon.java", "ViAmericaDaemon", t, Logger.CRITICAL,groupId);
			}

			if (txnData != null && txnData.size() > 0)
			{
				Logger.log("txnData size :" + txnData.size(), "ViAmericaDaemon.java", "ViAmericaDaemon", null, Logger.INFO, groupId);

				txnStatusCode = "";
				
				for (int x = 0; x < txnData.size(); x++) 
				{
					String[] temp = (String[]) txnData.get(x);
					
					try 
					{
						groupId				= temp[0] == null ? "" : temp[0];
						sendUserId			= temp[1] == null ? "" : temp[1];
						loginId				= temp[2] == null ? "" : temp[2];
						txnRefNo			= temp[3] == null ? "" : temp[3];
						rgtn				= temp[4] == null ? "" : temp[4];
						viatransactiondid	= temp[5] == null ? "" : temp[5];
						countryCode			= temp[6] == null ? "" : temp[6];
						recvAmount			= temp[7] == null ? "" : temp[7];
						txnStatusCode		= temp[8] == null ? "" : temp[8];
					} 
					catch (Throwable t) 
					{
						Logger.log("ERROR: error in getting getTransactionStatusDetailsLists temp  : ", "ViAmericaDaemon.java",	"ViAmericaDaemon", t, Logger.CRITICAL, groupId);
					}

					Logger.log(" loginId : " + loginId + ": rgtn :" + rgtn + " : txnRefNo :" + txnRefNo + " : sendUserId : " + sendUserId + " : viatransactiondid : " + viatransactiondid + " : txnStatusCode : " + txnStatusCode, "ViAmericaDaemon.java", "ViAmericaDaemon", null, Logger.INFO, groupId);

					ViAmericaTxnRequestDTO requestDto = new ViAmericaTxnRequestDTO();
					
					requestDto.setStateOrigin(countryCode);
					requestDto.setGroupId(groupId);
					requestDto.setUserId(sendUserId);
					requestDto.setLoginId(loginId);
					requestDto.setRgtn(rgtn);
					requestDto.setTransactionUUID(viatransactiondid); // ViAmericaTransaction Id
					
					try 
					{
						ViAmericaIntegrations viAmericaIntegrations = new ViAmericaIntegrations();
						
						Map<String, Object> getTransactionStatusIndividual = (Map<String, Object>) viAmericaIntegrations.getTransactionStatusIndividual(requestDto);
						
						Logger.log(" getTransactionStatusIndividual : " + getTransactionStatusIndividual, "ViAmericaDaemon.java","ViAmericaDaemon", null, Logger.INFO, groupId);

						org.json.JSONArray arrJson = (org.json.JSONArray) getTransactionStatusIndividual.get("activities");
						
						Logger.log(" arrJson : " + arrJson, "ViAmericaDaemon.java", "ViAmericaDaemon", null, Logger.INFO, groupId);

						String[] jsonArr = null;
						
						for (int i = 0; i < arrJson.length(); i++)
						{
							org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);
							
							statusCode = (String) jsonProductObject.get("statusCode") == null ? "" : (String) jsonProductObject.get("statusCode");
							
							Logger.log(" statusCode : " + statusCode, "ViAmericaDaemon.java", "ViAmericaDaemon", null, Logger.INFO, groupId);
							
							if (statusCode != null && !"".equals(statusCode)) 
							{
								int updResult = -1;
								String viaStatusCode = statusCode;
								
								if ("I".equals(statusCode))
									statusCode = "122";
								else if ("H".equals(statusCode))
									statusCode = "121";
								else if ("A".equals(statusCode))
									statusCode = "301";
								else if ("E".equals(statusCode))
									statusCode = "304";
								else if ("T".equals(statusCode))
									statusCode = "122";
								else if ("P".equals(statusCode))
									statusCode = "203";
								else if ("C".equals(statusCode))
									statusCode = "302";
								else
									statusCode = "101";
								
								if(!txnStatusCode.equals(statusCode))
								{								
									try 
									{
										updResult = updateTransactionStatusDetails(rgtn, groupId, statusCode, recvAmount);
									} 
									catch (Throwable t) 
									{
										Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + txnRefNo,"ViAmericaDaemon.java", "ViAmericaDaemon", t, Logger.CRITICAL, groupId);
									}
	
									Logger.log("updateTransactionStatusDetails : updResult :" + updResult, "ViAmericaDaemon.java","ViAmericaDaemon", null, Logger.INFO, groupId.toUpperCase());
									
									if(updResult != -1 && ("121".equals(statusCode) || "304".equals(statusCode) || "122".equals(statusCode) || "302".equals(statusCode)) && "C2R".equalsIgnoreCase(groupId)) 
									{
										// Send Transaction processing Mail and SMS
										EventHandler eh = new EventHandler();
										eh.setGroupId(groupId); // Group Id
										eh.setUserId(sendUserId); // User Id
										eh.setRgtn(rgtn); // RGTN
	
										eh.setEventName("MAIL_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("SMS_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
									}
	
									if(updResult != -1 && "301".equals(statusCode)) 
									{
										// Send Transaction cancelled Mail and SMS
										EventHandler eh = new EventHandler();
										eh.setGroupId(groupId); // Group Id
										eh.setUserId(sendUserId); // User Id
										eh.setRgtn(rgtn); // RGTN
	
										eh.setEventName("MAIL_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("SMS_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
									}
	
									if(updResult != -1 && "203".equals(statusCode)) 
									{
										// Send Transaction Booked Mail and SMS
										EventHandler eh = new EventHandler();
										eh.setGroupId(groupId); // Group Id
										eh.setUserId(sendUserId); // User Id
										eh.setRgtn(rgtn); // RGTN
	
										eh.setEventName("MAIL_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("SMS_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("MAIL_TXN_STATUS_RECV_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("SMS_TXN_STATUS_RECV_" + statusCode);
										eh.raiseEvent();
	
										if("MF".equals(groupId)) 
										{
											// call sendTransaction and authorizeTransaction and update its status in DB
											new RexTransactionStatusUpdateHandler().callSendAndAuthorizeTransaction(groupId,sendUserId, txnRefNo, rgtn, viaStatusCode);
										}
									}
								}
							} 
							else 
							{
								Logger.log("statusCode is Blank :", "ViAmericaDaemon.java", "ViAmericaDaemon", null, Logger.INFO, groupId.toUpperCase());
							}
						}
					} 
					catch (Throwable t) 
					{
						Logger.log(" ERROR: error in getting ", "ViAmericaDaemon.java", "ViAmericaDaemon", t, groupId);
					}					
				}
			}
		} 
		else
		{
			Logger.log("updateTransactionStatusDetails Daemon Status :" + daemonStatus + ": Is Daemon Active :"+ daemonIsActive, "ViAmericaDaemon.java", "ViAmericaDaemon", null, Logger.INFO, groupId);
		}
	}

	public void callSingxStatusAPI(String groupId, String txnStCode) 
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";

		groupId = groupId.toUpperCase();
		
		try 
		{
			daemonResult = checkDaemonStatus(groupId, "SINGX_STATUS_UPDATE_DAEMON");
		} 
		catch (Exception e) 
		{
			Logger.log("SINGX_STATUS_UPDATE_DAEMON () >> Exception in checking Daemon Status groupId : " + groupId,"ViAmericaDaemon.java", "SingXDaemon", e, Logger.CRITICAL, groupId);
		}

		if (daemonResult != null && daemonResult.size() > 0) 
		{
			for (int i = 0; i < daemonResult.size(); i++)
			{
				String temp[] = (String[]) daemonResult.get(i);
				daemonStatus = temp[1];
				daemonIsActive = temp[2];
			}
		}

		Logger.log("SINGX_STATUS_UPDATE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "ViAmericaDaemon.java", "SingXDaemon", null, Logger.INFO, groupId);

		if (daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			String txnRefNo = "", rgtn = "", sendUserId = "", statusCode = "", loginId = "", content = "", recvAmount = "", res = "";

			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();

			userData.add(groupId);
			userData.add(txnStCode);
			userData.add("SINGX");

			try 
			{
				txnData = getTransactionStatusDetailsLists(userData);
			} 
			catch (Throwable t) 
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ","ViAmericaDaemon.java", "SingXDaemon", t, Logger.CRITICAL,groupId);
			}

			Logger.log("txnData size :" + txnData.size(), "ViAmericaDaemon.java", "SingXDaemon", null, Logger.INFO, groupId);
			
			try
			{
				if (txnData != null && txnData.size() > 0)
				{
					SingxApiRequestDTO requestDto = new SingxApiRequestDTO();
					
					requestDto.setGroupId(groupId);
					
					SingXIntegrations singXIntegrations = new SingXIntegrations();
					
					Map<String, Object> getTransactionStatusIndividual = (Map<String, Object>) singXIntegrations.transactionHistoryByDate(requestDto);
					
					Logger.log(" getTransactionStatusIndividual : " + getTransactionStatusIndividual, "ViAmericaDaemon.java","SingXDaemon", null, Logger.INFO, groupId);
					
					if(null != getTransactionStatusIndividual && "S".equalsIgnoreCase(String.valueOf(getTransactionStatusIndividual.get("status"))))
					{
						res = String.valueOf(getTransactionStatusIndividual.get("res"));
						
						com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
						
						Map tempRespMap = new HashMap();
						ArrayList reqData = new ArrayList();
						reqData.add(res);
						
						tempRespMap = trjsonp.readJSONRequestData(reqData);
						
						if(tempRespMap != null)
						{
							content = ((String)tempRespMap.get("content") == null ? "" : (String)tempRespMap.get("content")).trim();
						}
					}
				}
			}
			catch (Throwable t) 
			{
				Logger.log("ERROR in callinf method transactionHistoryByDate  : ","ViAmericaDaemon.java", "SingXDaemon", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("content :" + content, "ViAmericaDaemon.java", "SingXDaemon", null, Logger.INFO, groupId);
			
			if (txnData != null && txnData.size() > 0 && !"".equals(content) && content.startsWith("["))
			{
				String txnStatusCode = "";
				
				for (int x = 0; x < txnData.size(); x++) 
				{
					String[] temp = (String[]) txnData.get(x);
					
					try 
					{
						sendUserId			= temp[1] == null ? "" : temp[1];
						loginId				= temp[2] == null ? "" : temp[2];
						txnRefNo			= temp[3] == null ? "" : temp[3];
						rgtn				= temp[4] == null ? "" : temp[4];
						recvAmount			= temp[7] == null ? "" : temp[7];
						txnStatusCode		= temp[8] == null ? "" : temp[8];
					} 
					catch (Throwable t) 
					{
						Logger.log("ERROR: error in getting getTransactionStatusDetailsLists temp  : ", "ViAmericaDaemon.java",	"SingXDaemon", t, Logger.CRITICAL, groupId);
					}

					Logger.log(" loginId : " + loginId + ": rgtn :" + rgtn + " : txnRefNo :" + txnRefNo + " : sendUserId : " + sendUserId + " : txnStatusCode : " + txnStatusCode, "ViAmericaDaemon.java", "SingXDaemon", null, Logger.INFO, groupId);

					try 
					{
						org.json.JSONArray arrJson = new org.json.JSONArray(content);
						
						for (int i=0; i<arrJson.length(); i++)
						{
							org.json.JSONObject jsonProductObject = arrJson.getJSONObject(i);

							if(!"".equals(jsonProductObject.has("txnId") ? (String)jsonProductObject.get("txnId") : "") && txnRefNo.equalsIgnoreCase(jsonProductObject.has("txnId") ? (String)jsonProductObject.get("txnId") : ""))
							{	
								String sendAmount		= (String)jsonProductObject.get("sendAmount") == null ? "" : (String)jsonProductObject.get("sendAmount");
								String receiveAmount	= (String)jsonProductObject.get("receiveAmount") == null ? "" : (String)jsonProductObject.get("receiveAmount");											
								String txnStatus		= ((String)jsonProductObject.get("status") == null ? "" : (String)jsonProductObject.get("status")).replaceAll("\\s+","").toUpperCase().trim();
								String fableStatusCode = "";
								
								if(txnStatus.indexOf("TRANSFERINITIATED") > -1)
									fableStatusCode = "101";
								else if(txnStatus.indexOf("PROCESSINGPAYMENT/AMOUNTMATCHED") > -1)
									fableStatusCode = "152";
								else if(txnStatus.indexOf("VALIDITYEXPIRED") > -1 || txnStatus.indexOf("CANCELLED") > -1) 
									fableStatusCode = "301";
								else if(txnStatus.indexOf("FUNDSINTRANSIT/READYTOTRANSFER") > -1)
									fableStatusCode = "202";
								else if(txnStatus.indexOf("PAYMENTSUCCESSFUL/FUNDTRANSFERRED") > -1)
									fableStatusCode = "203";
								else if(txnStatus.indexOf("PAYMENTFAILED/UNABLETOCREDIT") > -1)
									fableStatusCode = "307";
								
								if(!"101".equals(fableStatusCode) && !txnStatusCode.equals(fableStatusCode))
								{
									int updResult = -1;
									
									try 
									{
										updResult = updateTransactionStatusDetails(rgtn, groupId, fableStatusCode, receiveAmount);
									} 
									catch (Throwable t) 
									{
										Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + txnRefNo,"ViAmericaDaemon.java", "SingXDaemon", t, Logger.CRITICAL, groupId);
									}
	
									Logger.log("updateTransactionStatusDetails : updResult :" + updResult, "ViAmericaDaemon.java","SingXDaemon", null, Logger.INFO, groupId.toUpperCase());
										
									if(updResult != -1 && "301".equals(statusCode)) 
									{
										// Send Transaction cancelled Mail and SMS
										EventHandler eh = new EventHandler();
										eh.setGroupId(groupId); // Group Id
										eh.setUserId(sendUserId); // User Id
										eh.setRgtn(rgtn); // RGTN
	
										eh.setEventName("MAIL_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("SMS_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
									}
	
									if(updResult != -1 && "203".equals(statusCode)) 
									{
										// Send Transaction Booked Mail and SMS
										EventHandler eh = new EventHandler();
										eh.setGroupId(groupId); // Group Id
										eh.setUserId(sendUserId); // User Id
										eh.setRgtn(rgtn); // RGTN
	
										eh.setEventName("MAIL_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("SMS_TXN_STATUS_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("MAIL_TXN_STATUS_RECV_" + statusCode);
										eh.raiseEvent();
	
										eh.setEventName("SMS_TXN_STATUS_RECV_" + statusCode);
										eh.raiseEvent();
									}
								}
							}
						}
					} 
					catch (Throwable t) 
					{
						Logger.log(" ERROR: error in getting ", "ViAmericaDaemon.java", "SingXDaemon",t,Logger.CRITICAL, groupId);
					}					
				}
			}
			else
			{
				Logger.log(" ERROR: in getting data from integration ", "ViAmericaDaemon.java", "SingXDaemon", null, groupId);
			}
		} 
		else
		{
			Logger.log("updateTransactionStatusDetails Daemon Status :" + daemonStatus + ": Is Daemon Active :"+ daemonIsActive, "ViAmericaDaemon.java", "SingXDaemon", null, Logger.INFO, groupId);
		}		
	}
}
