package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class LuluWebhookStatusUtil {
	
	SQLRepository repository = new SQLRepository();

	public String luluWebhookStatusUpdate(String apiRequest,String groupId) {
		
		HashMap<String, String> respMap = new HashMap<String, String>();
		
		String statusResponse = "FAIL";
		
		Logger.log("In luluWebhookStatusUpdate() :", "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO, groupId);
		
		try
		{
			respMap = parseWebHookResponse(apiRequest, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling parseWebHookResponse", "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("After Parsing respMap :" + respMap+":", "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO, groupId);
		
		if(null != respMap && respMap.size() > 0 )
		{
			String txnRefNo = "", state = "", subState = "", rgtn = "", statusCode = "", subStatusCode = "", sendUserId = "";	
			
			txnRefNo 	= respMap.get("txnRefNo") == null ? "" : respMap.get("txnRefNo");
			state 		= respMap.get("state") 	  == null ? "" : respMap.get("state");
			subState 	= respMap.get("subState") == null ? "" : respMap.get("subState");
			
			ArrayList txnData = new ArrayList();
			
			try
			{
				txnData = getTransactionDetails(groupId,txnRefNo);
			}
			catch (Throwable t) 
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionDetails  : ", "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", t, Logger.CRITICAL, groupId);
			}
	
			if(txnData != null && txnData.size() > 0)
			{
				for (int x = 0; x < txnData.size(); x++) 
				{
					String[] temp = (String[]) txnData.get(x);
					
					try 
					{
						rgtn = temp[0] == null ? "" : temp[0];
						sendUserId  = temp[1] == null ? "" : temp[1];
					} 
					catch (Throwable t) 
					{
						Logger.log("ERROR: error in getting  sendCountryData temp  : ", "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", t, Logger.CRITICAL, groupId);
					}
					
					if ("ACCEPTED".equals(state) || "INITIATED".equals(state))
						statusCode = "101";
					else if ("REJECTED".equals(state) || "FAILED".equals(state))
						statusCode = "302";
					else if ("IN_PROGRESS".equals(state))
					{
						statusCode = "152";
						
						if ("PAYMENT_PENDING".equals(subState))
							subStatusCode = "15201";
						else if ("PAYMENT_AWAIT_CLEARANCE".equals(subState))
							subStatusCode = "15202";
						else if ("PAYMENT_FAILED".equals(subState))
							subStatusCode = "15203";
						else if ("PAYMENT_APPROVED".equals(subState))
							subStatusCode = "15204";
						else if ("PAYMENT_PENDING".equals(subState))
							statusCode 	  = "101";
						else if ("TXN_PREPARED".equals(subState))
							subStatusCode = "15205";
						else if ("BALANCE_IN_SUFFICIENT".equals(subState))
							subStatusCode = "15206";
						else if ("PAYMENT_SETTLED".equals(subState))
							subStatusCode = "15207";
						else if ("PAYMENT_REJECTED".equals(subState))
							statusCode 	  = "302";
						else if ("AML_PENDING".equals(subState))
							subStatusCode = "15208";
						else if ("AML_COMPLETED".equals(subState))
							subStatusCode = "15209";
						else if ("AML_MARKED_FOR_EDD".equals(subState))
							subStatusCode = "15210";
						else if ("AML_EDD_COLLECTED".equals(subState))
							subStatusCode = "15211";
						else if ("AWAITING_CLEARANCE".equals(subState))
							subStatusCode = "15212";
						else if ("CLEARANCE_ACCEPTED".equals(subState))
							subStatusCode = "15213";
						else if ("TXN_VERIFIED".equals(subState))
							subStatusCode = "15214";
						else if ("STOP_PAYMENT_REQUESTED".equals(subState))
							subStatusCode = "301";
						else if ("STOP_PAYMENT_CONFIRMED".equals(subState))
							subStatusCode = "301";
					}
					else if ("EXECUTED".equals(state))
						statusCode = "202";
					else if ("COMPLETED".equals(state))
					{
						statusCode = "203";
						
						if ("RECONCILED".equals(subState))
							subStatusCode = "20301";
					}
					else
						statusCode = "101";
					
					int updResult = -1;
					
					try 
					{
						updResult = updateTransactionStatusDetails(rgtn, groupId, statusCode, subStatusCode);
					} 
					catch (Throwable t)
					{
						Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + txnRefNo, "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", t, Logger.CRITICAL, groupId);
					}
					
					if(updResult != -1)
					{					
						if(!"101".equals(statusCode))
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
						
						statusResponse = "SUCCESS";
					}
					
					Logger.log("updResult :" + updResult+"for rgtn :"+rgtn +" for lulu id :"+txnRefNo +"with status :"+statusCode+ "sub status :"+subStatusCode , "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO, groupId);
				}
				
			}
		}
		else
		{
			Logger.log("respMap is null or blank :" + respMap, "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO, groupId);
		}	
		
		return statusResponse;
	}

	private HashMap<String, String> parseWebHookResponse(String res, String groupId)
	{
		HashMap<String, String> respMap = new HashMap<String, String>();
		Logger.log("in parseWebHookResponse(): res :"+res, "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO, groupId);
		
		try
		{
			if(!"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				Map tempRespMap = new HashMap();
				ArrayList reqData = new ArrayList();
				reqData.add(res);
				
				tempRespMap = trjsonp.readJSONRequestData(reqData);
				
				respMap.put("txnRefNo", (String)tempRespMap.get("transaction_ref_number"));
				respMap.put("state", (String)tempRespMap.get("state"));
				respMap.put("subState", (String)tempRespMap.get("sub_state"));
				
			}
			else
			{
				Logger.log("Blank Response For groupId :" + groupId+": and response :"+res+":", "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in parseebHookResponse", "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("ResponseMap :" + respMap+":", "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO, groupId);
		
		return respMap;
	}
	
	public ArrayList getTransactionDetails(String groupId,String luluTransactionId) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		
		query.append(" SELECT				");
		query.append(" 		rgtn,			");
		query.append(" 		sendUserId		");
		query.append(" FROM					");
		query.append("   Transactions 		");
		query.append(" WHERE				");
		query.append("  	sendgroupid = ?	");
		query.append(" AND luluTransactionId = ? ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(luluTransactionId);
		paramTypes.add(0);

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getTransactionDetails", "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}

	public int updateTransactionStatusDetails(String rgtn, String groupid, String statusCode,String subStatusCode) 
	{
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;

		try 
		{
			updQry.append(" UPDATE transactionstatusdetails 	");
			updQry.append("	set statusCode  	= ?,			");
			
			/*if(!"".equals(subStatusCode))
				updQry.append("		subStatusCode   = ?,		"); */
			
			updQry.append("		subStatusCode   = ?,			");
			
			updQry.append("		updatedDate = GETDATE(),		"); 
			updQry.append("		updatedBy       = '-7'			");
			updQry.append("		where rgtn      = ?				");
			updQry.append("		and statuscode != '203'			");

			params.add(statusCode);
			paramTypes.add(0);
			//if(!"".equals(subStatusCode))
			//{
				params.add(subStatusCode);
				paramTypes.add(0);
			//}
			params.add(rgtn);
			paramTypes.add(0);

			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupid);

				Logger.log("updQry : " + updQry + " params : " + params + " updateResult : " + updateResult, "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", null, Logger.INFO, groupid);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTransactionStatusDetails Inner : ", "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", t, Logger.CRITICAL, groupid);
				updateResult = -1;
			}
		} 
		catch (Throwable t)
		{
			Logger.log("Error in updateTransactionStatusDetails : ", "LuluWebhookStatusUtil.java", "LuluWebhookStatusUtil", t, Logger.CRITICAL, groupid);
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
}
