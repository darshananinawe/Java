package com.api.remitGuru.component.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.component.util.AlfaNowPartnerDisbProcessingDaemon;
import com.api.remitGuru.component.util.DisbursementPartnerAPIIntegration;



public class AlfanowWebHookStatusUtil {
	
	SQLRepository repository = new SQLRepository();
	
	public ArrayList getStatusCodeData(String groupId, String apiName)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append("   select 									");
		query.append("   	gdp.successCode,                        "); // 0
		query.append("   	gdp.successAllowedMsgs,                 "); // 1
		query.append("   	gdp.retryDeniedErrorCodes,              "); // 2
		query.append("   	gdp.cancelledErrMsgs                    "); // 3
		query.append("   from                                       ");
		query.append("   	GroupDisbPartIntegrationDtls gdp,       ");
		query.append("   	Integrations i                          ");
		query.append("   where                                      ");
		query.append("   		gdp.groupId = ?                     ");
		query.append("   	AND gdp.groupId = i.groupId             ");
		query.append("   	AND gdp.intgid	= i.intgId              ");
		query.append("   	AND gdp.apiType = 'STATUS_ENQUIRY'      ");
		query.append("   	AND i.APIName = ?                       ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(apiName);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getStatusCodeData", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getTxnFromPartRefNo(String partRefno, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		if("ALN".equals(groupId))
		{
			query.append(" SELECT						");
			query.append("		t.rgtn,					"); // 0
			query.append("		t.txnRefNo				"); // 1
			query.append(" FROM							");
			query.append("		Transactions t, DISBPARTNERPROCESSINGQUEUE d			");
			query.append(" WHERE						");
			query.append("		d.rgtn = t.rgtn			");
			query.append("		AND d.disbRefNo = ?		");
		}
		else
		{
			query.append(" SELECT						");
			query.append("		t.rgtn,					"); // 0
			query.append("		t.txnRefNo				"); // 1
			query.append(" FROM							");
			query.append("		Transactions t			");
			query.append(" WHERE						");
			query.append("		t.bankRefNo = ?			");
		}

		params.add(partRefno);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnFromPartRefNo", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	private HashMap<String, String> parseWebHookResponseFawry(String res, String groupId)
	{
		HashMap<String, String> respMap = new HashMap<String, String>();
		Logger.log("in parseWebHookResponseFawry(): res :"+res, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		
		try
		{
			if(!"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				Map tempRespMap = new HashMap();
				ArrayList reqData = new ArrayList();
				reqData.add(res);
				String txnRefNo ="", paymentStatus="", signature = "", billTypeCode = "" , confSecretKey ="";
				HashMap<String,String> propMap = new HashMap<String,String>();
				String apiName = "ALFANOW_FAWERYBANK_REMITTANCECREATION_API";			
				
				tempRespMap = trjsonp.readJSONRequestData(reqData);
				try {
					 
			        String customPropsStr = (String) tempRespMap.get("customProperties");
			        if (customPropsStr != null && !customPropsStr.isEmpty()) {
			            JSONArray customPropsArr = new JSONArray(customPropsStr);
			            for (int i = 0; i < customPropsArr.length(); i++) {
			                JSONObject prop = customPropsArr.getJSONObject(i);
			                if ("Remittance_Ref_Number".equals(prop.getString("key"))) {
			                    txnRefNo = prop.getString("value");
			                    break;
			                }
			            }
			        }

			        
			        String pmtRecStr = (String) tempRespMap.get("pmtRec");
			        if (pmtRecStr != null && !pmtRecStr.isEmpty()) {
			            JSONArray pmtRecArr = new JSONArray(pmtRecStr);
			            if (pmtRecArr.length() > 0) {
			                JSONObject pmtInfo = pmtRecArr.getJSONObject(0).getJSONObject("pmtInfo");
			                paymentStatus = pmtInfo.getString("pmtStatusCode");
			                signature     = pmtInfo.getString("signature");
			                billTypeCode  = String.valueOf(pmtInfo.get("billTypeCode"));
			            }
			        }
 
				    Logger.log("After Parsing txnRefNo :" + txnRefNo + "\n paymentStatus: " + paymentStatus,
				            "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil",
				            null, Logger.INFO, groupId);
				} catch (Throwable e) {
				    Logger.log("Error while getting txnRefNo or paymentStatus", 
				            "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", 
				            e, Logger.CRITICAL, groupId);
				}
				
				respMap.put("txnRefNo", txnRefNo);
				respMap.put("refNo", (String)tempRespMap.get("refNo"));
				respMap.put("paymentStatus", paymentStatus);
				respMap.put("partRefNo", (String)tempRespMap.get("partRefNo"));
				
				try
			     {
					   DisbursementPartnerAPIIntegration disbPartApiIntg = new DisbursementPartnerAPIIntegration();
				       propMap = disbPartApiIntg.getApiPropDetails(groupId, apiName);
			     }
			     catch(Throwable t)
				 {									
		            Logger.log("Error in getApiPropDetails for groupId=" + groupId +"\n apiName: "
				     + apiName,"AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);			
				 }
				 
				if(null != propMap && propMap.size() > 0)
			    {
					confSecretKey = (propMap != null && propMap.get("SecretKey") != null) ? propMap.get("SecretKey").trim() : "";
			    }
			    else
			    {			
		            Logger.log("PropMap Data Not Found : " + propMap + "\n apiName: "
				         + apiName , "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
				}
				
				try {
					String strSignatureHash = "";
					String rqUID = (String)tempRespMap.get("rqUID");				
					
					String stringToSign = rqUID + txnRefNo + billTypeCode + confSecretKey;
					MessageDigest digest = MessageDigest.getInstance("SHA-256");
		            byte[] hashBytes = digest.digest(stringToSign.getBytes(StandardCharsets.UTF_8));
		            strSignatureHash = Base64.getEncoder().encodeToString(hashBytes);
		            
		            Logger.log("strSignatureHash :" + strSignatureHash + "\n signature: "
					         + signature , "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		            
		            if(!strSignatureHash.equals(signature)) {
		            	respMap.put("signature", "N");
		            }
		            else {
		            	respMap.put("signature", "Y");
		            }
				}catch(Throwable e) {
					 Logger.log("Error while comapring Signature ", 
					            "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", 
					            e, Logger.CRITICAL, groupId);
				}
	            
			}
			else
			{
				Logger.log("Blank parseWebHookResponseFawry Response For groupId :" + groupId+": and response :"+res+":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in parseWebHookResponseFawry", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("ResponseMap parseWebHookResponseFawry :" + respMap+":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		
		return respMap;
	}
	
	private HashMap<String, String> parseWebHookResponse(String res, String groupId)
	{
		HashMap<String, String> respMap = new HashMap<String, String>();
		Logger.log("in parseWebHookResponse(): res :"+res, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		
		try
		{
			if(!"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				Map tempRespMap = new HashMap();
				ArrayList reqData = new ArrayList();
				reqData.add(res);
				
				String txnRefNo ="", paymentStatus="";				
				
				tempRespMap = trjsonp.readJSONRequestData(reqData);							
				
				respMap.put("txnRefNo", (String)tempRespMap.get("txnRefNo"));
				respMap.put("refNo", (String)tempRespMap.get("refNo"));
				respMap.put("paymentStatus", (String)tempRespMap.get("paymentStatus"));
				respMap.put("partRefNo", (String)tempRespMap.get("partRefNo"));
				respMap.put("remarks", (String)tempRespMap.get("remarks"));
				
			}
			else
			{
				Logger.log("Blank Response For groupId :" + groupId+": and response :"+res+":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in parseebHookResponse", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("ResponseMap :" + respMap+":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		
		return respMap;
	}
	
	private HashMap<String, String> parseWebHookResponseRemitPro(String res, String groupId)
	{
		HashMap<String, String> respMap = new HashMap<String, String>();
		Logger.log("in parseWebHookResponseRemitPro(): res :"+res, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		
		try
		{
			if(!"".equals(res))
			{
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				Map tempRespMap = new HashMap();
				ArrayList reqData = new ArrayList();
				ArrayList txnDisbData = new ArrayList();
				
				reqData.add(res);
				tempRespMap = trjsonp.readJSONRequestData(reqData);	
				
				String txnRefNo ="", paymentStatus="", partRefNo="";	
				partRefNo = (String)tempRespMap.get("trxNumber");
				
				try {
					txnDisbData = getTxnFromPartRefNo(partRefNo, groupId);
					String [] temp = (String[])txnDisbData.get(0);
					txnRefNo = temp[1];					
				}
				catch(Throwable t)
				{
					Logger.log("Error in parseWebHookResponseRemitPro", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
				}														
				
				respMap.put("txnRefNo", txnRefNo);
				respMap.put("refNo", (String)tempRespMap.get("referenceId"));
				respMap.put("paymentStatus", (String)tempRespMap.get("status"));
				respMap.put("partRefNo", (String)tempRespMap.get("trxNumber"));
			}
			else
			{
				Logger.log("Blank parseWebHookResponseRemitPro Response For  groupId :" + groupId+": and response :"+res+":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in parseWebHookResponseRemitPro", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("ResponseMap parseWebHookResponseRemitPro :" + respMap+":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		
		return respMap;
	}
	
	@SuppressWarnings("unchecked")
	private HashMap<String, String> parseWebHookResponseRBL(String res, String groupId)
	{
	    HashMap<String, String> respMap = new HashMap<String, String>();
	    Logger.log("in parseWebHookResponseRBL(): res :"+res, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
	    
	    try
	    {
	        if(!"".equals(res))
	        {
	            com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
	            Map tempRespMap = new HashMap();
	            ArrayList reqData = new ArrayList();
	            reqData.add(res);
	            String userName = "", password = "", partnerReferenceNumber = "";
	            String code = "", subCode = "", msg = "", paymentStatus = "";
	            String usernameProp = "", passwordProp = "";
	            
	            HashMap<String,String> propMap = new HashMap<String,String>();
	            String apiName = "ALFANOW_RBL_STATUSINQUIRY_API";			
	            
	            tempRespMap = trjsonp.readJSONRequestData(reqData);
	            
	            try {
	                String headerStr = (String) tempRespMap.get("header");
	                if (headerStr != null && !headerStr.isEmpty()) {
	                    JSONObject headerObj = new JSONObject(headerStr);
	                    if (headerObj.has("auth")) {
	                        JSONObject authObj = headerObj.getJSONObject("auth");
	                        userName = authObj.optString("userName", "");
	                        password = authObj.optString("password", "");
	                    }
	                }

	                String paymentInfoStr = (String) tempRespMap.get("paymentInfo");
	                if (paymentInfoStr != null && !paymentInfoStr.isEmpty()) {
	                    JSONObject paymentInfoObj = new JSONObject(paymentInfoStr);
	                    if (paymentInfoObj.has("identification")) {
	                        JSONObject identificationObj = paymentInfoObj.getJSONObject("identification");
	                        partnerReferenceNumber = identificationObj.optString("endToEndId", "");
	                    }
	                }

	                String statusStr = (String) tempRespMap.get("status");
	                if (statusStr != null && !statusStr.isEmpty()) {
	                    JSONObject statusObj = new JSONObject(statusStr);
	                    code = statusObj.optString("code", "");
	                    subCode = statusObj.optString("subCode", "");
	                    msg = statusObj.optString("msg", "");
	                }

	                Logger.log("Parsed RBL Webhook Response:\n" +
	                           "userName: " + userName + "\n" +
	                           "password: " + password + "\n" + 
	                           "partnerReferenceNumber: " + partnerReferenceNumber + "\n" +
	                           "code: " + code + "\n" +
	                           "subCode: " + subCode + "\n" +
	                           "msg: " + msg,
	                           "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
	                           
	            } catch (Throwable e) {
	                Logger.log("Error while getting partnerReferenceNumber or code", 
	                        "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", 
	                        e, Logger.CRITICAL, groupId);
	            }
	            
	            respMap.put("txnRefNo", partnerReferenceNumber);
	            respMap.put("refNo", "");
	            respMap.put("code", code);
	            respMap.put("subCode", subCode);
	            respMap.put("msg", msg);
	            
	            try
	            {
	                DisbursementPartnerAPIIntegration disbPartApiIntg = new DisbursementPartnerAPIIntegration();
	                propMap = disbPartApiIntg.getApiPropDetails(groupId, apiName);
	            }
	            catch(Throwable t)
	            {									
	                Logger.log("Error in getApiPropDetails for groupId=" + groupId +"\n apiName: "
	                     + apiName,"AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);			
	            }
	             
	            if(null != propMap && propMap.size() > 0)
	            {
	                usernameProp = (propMap != null && propMap.get("username") != null) ? propMap.get("username").trim() : "";
	                passwordProp = (propMap != null && propMap.get("password") != null) ? propMap.get("password").trim() : "";
	            }
	            else
	            {			
	                Logger.log("PropMap Data Not Found : " + propMap + "\n apiName: "
	                     + apiName , "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
	            }
	            
	            try {
	                if(usernameProp.equals(userName) && passwordProp.equals(password)) {
	                    respMap.put("auth", "Y");
	                }
	                else {
	                    respMap.put("auth", "N");
	                }
	            }catch(Throwable e) {
	                Logger.log("Error while comparing Auth ", 
	                        "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", 
	                        e, Logger.CRITICAL, groupId);
	            }
	            
	            try {
	                ArrayList statusCodeData = new ArrayList<>();
	                statusCodeData = getStatusCodeData(groupId, apiName);
	                
	                String temp[] = (String[])statusCodeData.get(0);
	                
	                String successCodes = temp[0];
	                String successMsg = temp[1];
	                String rejectCodes = temp[2];		
	                String rejectMsg = temp[3];
	                
	                if (("," + successCodes + ",").indexOf("," + code + ",") != -1 && successMsg.equals(subCode)) {
	                    paymentStatus = "SUCCESS";
	                }
	                else if(("," + rejectCodes + ",").indexOf("," + code + ",") != -1 && !rejectMsg.equals(msg)){
	                    paymentStatus = "FAIL";
	                }
	                
	                respMap.put("paymentStatus", paymentStatus);
	                
	            }catch(Throwable e) {
	                Logger.log("Error while Calling Status Enquiry Data ", 
	                        "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", 
	                        e, Logger.CRITICAL, groupId);
	            }
	            
	        }
	        else
	        {
	            Logger.log("Blank parseWebHookResponseRBL Response For groupId :" + groupId+": and response :"+res+":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
	        }
	    }
	    catch(Throwable t)
	    {
	        Logger.log("Error in parseWebHookResponseRBL", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
	    }
	    
	    Logger.log("ResponseMap parseWebHookResponseRBL :" + respMap+":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);	    
	    
	    return respMap;
	}
	
	public ArrayList getTransactionDetails(String groupId,String txnrefno) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();
		
		if("ALN".equals(groupId))
		{
			String refundAuthWithStatusEnqPart = EnvProperties.getPropertyValue("RefundAuthorizationFlowPartnerEnabledForStatusEnq") == null ? "" : EnvProperties.getPropertyValue("RefundAuthorizationFlowPartnerEnabledForStatusEnq");

			query.append(" SELECT					");
			query.append(" 		t.rgtn,				");
			query.append(" 		t.sendUserId,		");
			query.append(" 		d.disbProcId,		");
			query.append("      d.disbPartner,		");
			query.append("      d.processingPtatus	");
			query.append(" FROM						");
			query.append("   Transactions t, transactionstatusdetails st , DISBPARTNERPROCESSINGQUEUE d	");
			query.append(" WHERE					");
			query.append("  	t.sendgroupid = ?	");
			query.append("  AND t.txnrefno = ? 		");
			query.append("  AND t.rgtn = d.rgtn 	");
			query.append("  AND t.sendgroupid = d.groupId 	");
			query.append("  AND t.rgtn = st.rgtn 	");

			query.append(" 	AND st.statusCode='202'   ");
			query.append(" 	AND st.subStatusCode IN(select subStatusCode from SubStatusMap where statuscode='202')");

			params.add(groupId);
			paramTypes.add(0);
			params.add(txnrefno);
			paramTypes.add(0);

			if (refundAuthWithStatusEnqPart != null && !"".equals(refundAuthWithStatusEnqPart)) {
				query.append(" AND ((t.recvAgencyId in (?) AND st.subStatusCode IN('20208','20204'))	");
				query.append(" OR (t.recvAgencyId not in (?) AND st.subStatusCode not IN('20208','20209','20210')))");

				params.add(refundAuthWithStatusEnqPart); // refundAuthWithStatusEnqPart
				paramTypes.add(0);

				params.add(refundAuthWithStatusEnqPart); // refundAuthWithStatusEnqPart
				paramTypes.add(0);

			} else {
				query.append(" AND st.subStatusCode NOT IN('20208','20209','20210')");
			}
		}
		else
		{
			query.append(" SELECT					");
			query.append(" 		t.rgtn,				");
			query.append(" 		t.sendUserId,		");
			query.append(" 		'',					");
			query.append("      t.recvAgencyId,		");
			query.append("      ''					");
			query.append(" FROM						");
			query.append("   Transactions t, transactionstatusdetails st 	");
			query.append(" WHERE					");
			query.append("  	t.sendgroupid = ?	");
			query.append("  AND t.txnrefno = ? 		");
			query.append("  AND t.rgtn = st.rgtn 	");
			query.append(" 	AND st.statusCode='202'   ");
			//query.append(" 	AND st.subStatusCode IN(select subStatusCode from SubStatusMap where statuscode='202')");

			params.add(groupId);
			paramTypes.add(0);
			params.add(txnrefno);
			paramTypes.add(0);
			
			//query.append(" AND st.subStatusCode IN('20204')");			
		}

		try {
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		} catch (Throwable t) {
			Logger.log("Error in getTransactionDetails", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
		} finally {
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}
	
	public String updatePartnerStatusTxn(String rgtn, String groupId, String txnRefNo, String partRefNo, 
			String disbProcId, String disbPartner, String status ,String paymentStatus, String remarks, String partner) {

		Logger.log("In updatePartnerStatusTxn() for rgtn :"+rgtn+" txnRefNo : "+txnRefNo +" :: partRefNo :"+partRefNo + " :: disbProcId :"+disbProcId+" :: disbPartner :"+disbPartner+" : status :"+status+" :: paymentStatus :"+paymentStatus+" :: partner :"+partner, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
	
		AlfaNowPartnerDisbProcessingDaemon alfanowPartDisb = new AlfaNowPartnerDisbProcessingDaemon();
		List<String> data = new ArrayList<>();
		status = null;
		
		boolean isSuccess = (Arrays.asList("201", "202", "205", "203").contains(paymentStatus) && "Fawry".equalsIgnoreCase(partner))
				|| ("SUCCESS".equalsIgnoreCase(paymentStatus) && !"Fawry".equalsIgnoreCase(partner) && !"RemitPro".equalsIgnoreCase(partner)) || ("COMPLETED".equalsIgnoreCase(paymentStatus) && ("RemitPro".equalsIgnoreCase(partner) || "eficyent".equalsIgnoreCase(partner)));

		boolean isFailed = (Arrays.asList("400", "401", "39092", "29101", "40012").contains(paymentStatus) && "Fawry".equalsIgnoreCase(partner)) || ("FAILED".equalsIgnoreCase(paymentStatus) && ("RemitPro".equalsIgnoreCase(partner) || "eficyent".equalsIgnoreCase(partner))) || ("FAIL".equalsIgnoreCase(paymentStatus) && ("RBL".equalsIgnoreCase(partner)));
		
		//isSuccess = ("SUCCESS".equalsIgnoreCase(paymentStatus) && "RBL".equalsIgnoreCase(partner));
		//isFailed  = ("FAIL".equalsIgnoreCase(paymentStatus) && "RBL".equalsIgnoreCase(partner));
		
		
		data.add(groupId);
		if (isSuccess) {

		    data.add("C");      // processingStatus
		    data.add(rgtn);
		    data.add(disbProcId);
		    data.add("203");    // Amount Delivered
		}

		else if (isFailed) {

		    data.add("F");      // processingStatus
		    data.add(rgtn);
		    data.add(disbProcId);
		    data.add("204");    // Amount Not Delivered
		}
		
		data.add(remarks);
		data.add(disbPartner);

		Logger.log("\n 1001 ******* before update in updateTransactionCompletedStatus data : "+data +" :: isSuccess :"+isSuccess + " :: isFailed :"+isFailed, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);

		int status1 = -1;
		if(isSuccess || isFailed)
			 status1 = alfanowPartDisb.updateTransactionCompletedStatus(data);
		
		if(status1 != -1)
			status = "SUCCESS";
		
		com.api.remitGuru.webapi.service.ComissionManagemrntThreadExecution commissionMgmtExecution = new com.api.remitGuru.webapi.service.ComissionManagemrntThreadExecution();
		
		if(status1 > 0 && isSuccess && "ALN".equals(groupId))
		{
			
			try{
				com.api.remitGuru.webapi.entity.CommissionDetailsRequestDTO commissionDetailsRequestDTO = new com.api.remitGuru.webapi.entity.CommissionDetailsRequestDTO();
				com.api.remitGuru.webapi.entity.CommissionDetailsResponseDTO remitAPIResponseDTO = new com.api.remitGuru.webapi.entity.CommissionDetailsResponseDTO();
				commissionDetailsRequestDTO.setRgtn(rgtn);
				commissionDetailsRequestDTO.setRemitType("RECV");
				commissionDetailsRequestDTO.setGroupId(groupId);
											
				String commissionCalResponse = commissionMgmtExecution.AllModesOfCommissionCalculation(commissionDetailsRequestDTO);
				
				Logger.log("\n 1019 commission recv:"+commissionCalResponse, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("\n 1023 Error while calling recv:"+t, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL);
			}
			
			try{
				com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();
				autoDisbFileTransmissionDaemon.receiveTransactionApi(groupId,rgtn);
			}
			catch(Throwable t)
			{
				Logger.log("\n 1032 Error while calling receiveTransactionApi:"+t, "AlfanowWebHookStatusUtil.jsp", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL);
			}
			
			ArrayList getTxnCommData = new ArrayList();
			try
			{
				getTxnCommData = new ArrayList();
				getTxnCommData = commissionMgmtExecution.getCommissionDtls(groupId,rgtn);
				Logger.log("\n 1040 getTxnCommData recv :  " + getTxnCommData.size(), "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO);
				
				
				 if(getTxnCommData.size() > 0){
					 
						String calSendShareAmnt="",calSendShareAmntInShareCurncy="",sendSareCurrencyCode="",sendTreasuryRate="",calRecvShareAmnt="",recvTreasuryRate="",fxRateRecvAgent="",fxRateRecvAgentRecvAmount="",recvfeeTax="",recvAmountTaxInRecvCurrency="",recvAmountTaxInRecvInUSD="";
						for(int z=0;z<getTxnCommData.size();z++)
						{
							String [] temp8			= (String [])getTxnCommData.get(z);
							calSendShareAmnt						= (temp8[0]  == null) ? "0"  :temp8[0];
							calSendShareAmntInShareCurncy			= (temp8[1]  == null) ? "0"  :temp8[1];
							sendSareCurrencyCode					= (temp8[2]  == null) ? ""  :temp8[2];
							sendTreasuryRate						= (temp8[3]  == null) ? "0"  :temp8[3];
							calRecvShareAmnt						= (temp8[4]  == null) ? "0"  :temp8[4];
							recvTreasuryRate						= (temp8[5]  == null) ? "0"  :temp8[5];
							fxRateRecvAgent   						= (temp8[6]  == null) ? "0"  :temp8[6];
							fxRateRecvAgentRecvAmount   			= (temp8[7]  == null) ? "0"  :temp8[7];
							recvfeeTax   							= (temp8[8]  == null) ? "0"  :temp8[8];
							recvAmountTaxInRecvCurrency 			= (temp8[9]  == null) ? "0"  :temp8[9];
							recvAmountTaxInRecvInUSD  				= (temp8[10]  == null) ? "0"  :temp8[10];
						Logger.log("\n 1060 calRecvShareAmnt recv :  " + calRecvShareAmnt + "\nfxRateRecvAgent:"+fxRateRecvAgent+"\nfxRateRecvAgentRecvAmount:"+fxRateRecvAgentRecvAmount+"\nrecvfeeTax:"+recvfeeTax+"\nrecvAmountTaxInRecvCurrency:"+recvAmountTaxInRecvCurrency+"\nrecvAmountTaxInRecvInUSD:"+recvAmountTaxInRecvInUSD, "AlfaNowPartnerDisbProcessingDaemon.java", "AlfaNowPartnerDisbProcessingDaemon", null, Logger.INFO);
						}
						
					 int resultTax = commissionMgmtExecution.updateTxnTaxCommData(groupId,rgtn,"RECV",calRecvShareAmnt,calSendShareAmntInShareCurncy,"0","0","","",recvTreasuryRate,recvAmountTaxInRecvCurrency,recvAmountTaxInRecvInUSD);
					 
					 Logger.log("\n 1065  recv getTxnCommData "+resultTax, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO,groupId);
					 
				 }
			}
			catch(Throwable t)
			{
				Logger.log("\n 1071 Error in recv getTxnCommData ", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL,groupId);
			}
			
			try
			{
				com.api.remitGuru.web.controller.GroupCurrencyRateController grpCnt = new com.api.remitGuru.web.controller.GroupCurrencyRateController();
				
				try {
					int updtRes = grpCnt.getUpdateRecvExchangeRateAtPayout(groupId, rgtn);
				} catch (Throwable e) {
					Logger.log("\n 1089 ERROR in getUpdateRecvExchangeRateAtPayout",
							"AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", e, Logger.CRITICAL,groupId);
				}
			}
			catch(Exception e)
			{
				Logger.log("\n Error while updating getUpdateRecvExchangeRateAtPayout() for RGTN :"+rgtn, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO,groupId);
			}
			
			try
			{
				if("ALN".equals(groupId)) {
					if(status1 > 0){
						int insResult = -1;
						insResult = alfanowPartDisb.insertTxnAccStatementDtls(groupId,rgtn,"Receive");	//groupId RGTN event
						
						Logger.log("\n 1082  After insert in insertTxnAccStatementDtls 483 rgtn : "+rgtn+" :: insResult : "+insResult,"AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO,groupId);
					}
				}
				
			}
			catch(Throwable t)
			{	
				Logger.log("\n 1089 ERROR  in calling insertTxnAccStatementDtls for rgtn : " + rgtn, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL,groupId);
			}

		}//end if
		
		Logger.log("\n 1092 updateTransactionCompletedStatus = " + status + " | " + data, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.CRITICAL, groupId);
				
		return status;		
	}

	
	public String alfanowWebhookStatusUpdate(String apiRequest,String groupId,String partner) {
			
			HashMap<String, String> respMap = new HashMap<String, String>();
			
			String statusResponse = "FAIL";
			
			Logger.log("In alfanowWebhookStatusUpdate() :", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
			
			try
			{
				respMap = parseWebHookResponse(apiRequest, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling parseWebHookResponse", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("After Parsing respMap :" + respMap+":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
			
			if(null != respMap && respMap.size() > 0 )
			{
				String txnRefNo = "", refno = "", statusCode = "", subStatusCode = "", rgtn = "",
						paymentStatus = "", partRefNo = "", status = "",sendUserId = "", subState = "", state = "",
						disbProcId = "", disbPartner = "", remarks="";	
				
				txnRefNo 	= respMap.get("txnRefNo") == null ? "" : respMap.get("txnRefNo");
				refno 		= respMap.get("refno") 	  == null ? "" : respMap.get("refno");
				paymentStatus 	= respMap.get("paymentStatus") == null ? "" : respMap.get("paymentStatus");
				partRefNo   = respMap.get("partRefNo") == null ? "" : respMap.get("partRefNo");
				remarks    = respMap.get("remarks") == null ? "" : respMap.get("remarks");
				
				ArrayList txnData = new ArrayList();
				
				try
				{
					txnData = getTransactionDetails(groupId,txnRefNo);
				}
				catch (Throwable t) 
				{
					Logger.log("ERROR: Could Not Get Records By getTransactionDetails  : ", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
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
							disbProcId = temp[2] == null ? "" : temp[2];
							disbPartner = temp[3] == null ? "" : temp[3];
						} 
						catch (Throwable t) 
						{
							Logger.log("ERROR: error in getting  sendCountryData temp  : ", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
						}
						
						
						
						String updResult = "FAIL";
						
						try 
						{
							
							if("SUCCESS".equals(paymentStatus)) {
								updResult = updatePartnerStatusTxn(rgtn, groupId, txnRefNo ,partRefNo, disbProcId, disbPartner, 
										statusCode, paymentStatus, remarks, partner);
							}
						} 
						catch (Throwable t)
						{
							Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + txnRefNo, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
						}
						
						if(updResult != null && "SUCCESS".equals(updResult))
						{					
							//if(!"101".equals(statusCode))
							if(false)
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
						
						Logger.log("updResult :" + updResult+"for rgtn :"+rgtn +" for lulu id :"+txnRefNo +"with status :"+statusCode+ "sub status :"+subStatusCode , "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
					}
					
				}
				else {
					ArrayList txnExists = new ArrayList();
					TransactionQueriesController txnQry = new TransactionQueriesController();
					try {
						txnExists = txnQry.getRGTNFromRefNo(txnRefNo,groupId);
					}
					catch(Throwable t){
						Logger.log("Error calling getRGTNFromRefNo", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
					}
					
					if(txnExists == null || txnExists.size() == 0 || txnExists.isEmpty()) {
						statusResponse = "NOT EXIST";
					}
				}
			}
			else
			{
				Logger.log("respMap is null or blank :" + respMap, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
			}	
			
			return statusResponse;
		}
	
	public String alfanowWebhookStatusUpdateFawry(String apiRequest,String groupId,String partner) {
		
		HashMap<String, String> respMap = new HashMap<String, String>();
		
		String statusResponse = "FAIL";
		
		Logger.log("In alfanowWebhookStatusUpdate() :", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		
		try
		{
			respMap = parseWebHookResponseFawry(apiRequest, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling parseWebHookResponse", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("After Parsing respMap :" + respMap+":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		
		if(null != respMap && respMap.size() > 0 )
		{
			String txnRefNo = "", refno = "", statusCode = "", subStatusCode = "", rgtn = "",
					paymentStatus = "", partRefNo = "", status = "",sendUserId = "", subState = "", state = "",
					disbProcId = "", disbPartner = "", remarks="", processingPtatus = "", signature = "";	

			txnRefNo 	= respMap.get("txnRefNo") == null ? "" : respMap.get("txnRefNo");
			refno 		= respMap.get("refno") 	  == null ? "" : respMap.get("refno");
			paymentStatus 	= respMap.get("paymentStatus") == null ? "" : respMap.get("paymentStatus");
			partRefNo   = respMap.get("partRefNo") == null ? "" : respMap.get("partRefNo");	
			signature   = respMap.get("signature") == null ? "" : respMap.get("signature");	
			
			if("N".equals(signature)) {
				return "INVALID SIGNATURE";
			}
			
			if (Arrays.asList("201","202","205","203").contains(paymentStatus)) {
			    remarks = "200-Success";
			}
			else if (Arrays.asList("400","401","39092","29101","40012").contains(paymentStatus)) {
			    remarks = "204-Not Delivered";
			}

			ArrayList txnData = new ArrayList();
			
			try
			{
				txnData = getTransactionDetails(groupId, txnRefNo);
			}
			catch (Throwable t) 
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionDetails  : ", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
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
						disbProcId = temp[2] == null ? "" : temp[2];
						disbPartner = temp[3] == null ? "" : temp[3];
						processingPtatus = temp[4] == null ? "" : temp[4];
					} 
					catch (Throwable t) 
					{
						Logger.log("ERROR: error in getting  sendCountryData temp  : ", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
					}
					
					
					
					String updResult = "FAIL";
					if ("R".equals(processingPtatus)) {
						try 
						{
							updResult = updatePartnerStatusTxn(rgtn, groupId, txnRefNo ,partRefNo, disbProcId, disbPartner, 
										statusCode, paymentStatus, remarks, partner);
						} 
						catch (Throwable t)
						{
							Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + txnRefNo, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
						}
						
						if(updResult != null && "SUCCESS".equals(updResult))
						{					
							//if(!"101".equals(statusCode))
							if(false)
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
					}
					Logger.log("updResult :" + updResult+"for rgtn :"+rgtn +" for lulu id :"+txnRefNo +"with status :"+statusCode+ "sub status :"+subStatusCode , "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
				}
							
			}
			else {
				ArrayList txnExists = new ArrayList();
				String statusCode1 = "";
				TransactionQueriesController txnQry = new TransactionQueriesController();
				try {
					txnExists = txnQry.getRGTNFromRefNo(txnRefNo,groupId);
				}
				
				catch(Throwable t){
					Logger.log("Error calling getRGTNFromRefNo", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
				}
				
				if(txnExists != null && txnExists.size() > 0)
				{
					String[] temp = (String[]) txnExists.get(0);
					try 
					{
						statusCode1 = temp[2] == null ? "" : temp[2];
					}
					catch(Throwable t)
					{
						Logger.log("Error in fetching txnExists statusCode1:", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
					}
					
					if ("203".equals(statusCode1))
					{
						statusResponse = "SUCCESS";
					}
				}
				
				if(txnExists == null || txnExists.size() == 0 || txnExists.isEmpty()) {
					statusResponse = "NOT EXIST";
				}
				Logger.log("Inside Else block for statusResponse  :" + statusResponse + "\n statusCode1 :" + statusCode1, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
			}								
		}
		else
		{
			Logger.log("respMap is null or blank :" + respMap, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		}	
		
		return statusResponse;
	}
	
public String alfanowWebhookStatusUpdateRemitPro(String apiRequest,String groupId,String partner) {
		
		HashMap<String, String> respMap = new HashMap<String, String>();
		
		String statusResponse = "FAIL";
		
		Logger.log("In alfanowWebhookStatusUpdate() :", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		
		try
		{
			respMap = parseWebHookResponseRemitPro(apiRequest, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling parseWebHookResponse", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("After Parsing respMap :" + respMap+":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		
		if(null != respMap && respMap.size() > 0 )
		{
			String txnRefNo = "", refno = "", statusCode = "", subStatusCode = "", rgtn = "",
					paymentStatus = "", partRefNo = "", status = "",sendUserId = "", subState = "", state = "",
					disbProcId = "", disbPartner = "", remarks="";	

			txnRefNo 	= respMap.get("txnRefNo") == null ? "" : respMap.get("txnRefNo");
			refno 		= respMap.get("refno") 	  == null ? "" : respMap.get("refno");
			paymentStatus 	= respMap.get("paymentStatus") == null ? "" : respMap.get("paymentStatus");
			partRefNo   = respMap.get("partRefNo") == null ? "" : respMap.get("partRefNo");		
			
			if (Arrays.asList("COMPLETED").contains(paymentStatus)) {
			    remarks = "200-Success";
			}
			else if (Arrays.asList("FAILED").contains(paymentStatus)) {
			    remarks = "204-Not Delivered";
			}

			ArrayList txnData = new ArrayList();
			
			try
			{
				txnData = getTransactionDetails(groupId,txnRefNo);
			}
			catch (Throwable t) 
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionDetails  : ", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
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
						disbProcId = temp[2] == null ? "" : temp[2];
						disbPartner = temp[3] == null ? "" : temp[3];
					} 
					catch (Throwable t) 
					{
						Logger.log("ERROR: error in getting  sendCountryData temp  : ", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
					}
					
					
					
					String updResult = "FAIL";
					
					try 
					{
						updResult = updatePartnerStatusTxn(rgtn, groupId, txnRefNo ,partRefNo, disbProcId, disbPartner, 
									statusCode, paymentStatus, remarks, partner);
					} 
					catch (Throwable t)
					{
						Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + txnRefNo, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
					}
					
					if(updResult != null && "SUCCESS".equals(updResult))
					{					
						//if(!"101".equals(statusCode))
						if(false)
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
					
					Logger.log("updResult :" + updResult+"for rgtn :"+rgtn +" for lulu id :"+txnRefNo +"with status :"+statusCode+ "sub status :"+subStatusCode , "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
				}
							
			}
			else {
				ArrayList txnExists = new ArrayList();
				TransactionQueriesController txnQry = new TransactionQueriesController();
				try {
					txnExists = txnQry.getRGTNFromRefNo(txnRefNo,groupId);
				}
				catch(Throwable t){
					Logger.log("Error calling getRGTNFromRefNo", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
				}
				
				if(txnExists == null || txnExists.size() == 0 || txnExists.isEmpty()) {
					statusResponse = "NOT EXIST";
				}
			}								
		}
		else
		{
			Logger.log("respMap is null or blank :" + respMap, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		}	
		
		return statusResponse;
	}

	private HashMap<String, String> parseWebHookResponseEfficyent(String res, String groupId) {
		HashMap<String, String> respMap = new HashMap<String, String>();
		Logger.log("in parseWebHookResponseEfficyent(): res :" + res, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);

		try {
			if (!"".equals(res)) {
				com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();
				Map tempRespMap = new HashMap();
				ArrayList reqData = new ArrayList();
				ArrayList txnDisbData = new ArrayList();

				reqData.add(res);
				tempRespMap = trjsonp.readJSONRequestData(reqData);

				String txnRefNo = "", paymentStatus = "", partRefNo = "";
				partRefNo = (String) tempRespMap.get("utr_number");

				try 
				{
					txnDisbData = getTxnFromPartRefNo(partRefNo, groupId);

					if(txnDisbData != null && txnDisbData.size() > 0)
					{
						String[] temp = (String[]) txnDisbData.get(0);
						txnRefNo = temp[1];
					}
				} catch (Throwable t) {
					Logger.log("Error in parseWebHookResponseRemitPro", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
				}

				respMap.put("txnRefNo", txnRefNo);
				//respMap.put("refNo", (String) tempRespMap.get("referenceId"));
				respMap.put("paymentStatus", (String) tempRespMap.get("status"));
				respMap.put("partRefNo", (String) tempRespMap.get("utr_number"));
			} else {
				Logger.log("Blank parseWebHookResponseRemitPro Response For  groupId :" + groupId + ": and response :" + res + ":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in parseWebHookResponseRemitPro", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
		}

		Logger.log("ResponseMap parseWebHookResponseRemitPro :" + respMap + ":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);

		return respMap;
	}
	
	
	public String efficyentWebhookStatusUpdate(String apiRequest, String groupId, String partner) {

		HashMap<String, String> respMap = new HashMap<String, String>();

		String statusResponse = "FAIL";

		Logger.log("In alfanowWebhookStatusUpdate() :", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);

		try {
			respMap = parseWebHookResponseEfficyent(apiRequest, groupId);
		} catch (Throwable t) {
			Logger.log("Error while calling parseWebHookResponse", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
		}

		Logger.log("partner : "+partner+ " :: After Parsing respMap :" + respMap + ":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);

		if (null != respMap && respMap.size() > 0) {
			String txnRefNo = "", refno = "", statusCode = "", subStatusCode = "", rgtn = "", paymentStatus = "", partRefNo = "", status = "", sendUserId = "", subState = "", state = "", disbProcId = "", disbPartner = "", remarks = "";

			txnRefNo = respMap.get("txnRefNo") == null ? "" : respMap.get("txnRefNo");
			//refno = respMap.get("refno") == null ? "" : respMap.get("refno");
			paymentStatus = respMap.get("paymentStatus") == null ? "" : respMap.get("paymentStatus");
			partRefNo = respMap.get("partRefNo") == null ? "" : respMap.get("partRefNo");
						

			if (Arrays.asList("COMPLETED").contains(paymentStatus)) {
				remarks = "200-Success";
			} else if (Arrays.asList("FAILED").contains(paymentStatus)) {
				remarks = "204-Not Delivered";
			}

			ArrayList txnData = new ArrayList();

			try {
				txnData = getTransactionDetails(groupId, txnRefNo);
			} catch (Throwable t) {
				Logger.log("ERROR: Could Not Get Records By getTransactionDetails  : ", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
			}

			if (txnData != null && txnData.size() > 0) {
				for (int x = 0; x < txnData.size(); x++) {
					String[] temp = (String[]) txnData.get(x);

					try {
						rgtn = temp[0] == null ? "" : temp[0];
						sendUserId = temp[1] == null ? "" : temp[1];
						disbProcId = temp[2] == null ? "" : temp[2];
						disbPartner = temp[3] == null ? "" : temp[3];
					} catch (Throwable t) {
						Logger.log("ERROR: error in getting  sendCountryData temp  : ", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
					}

					String updResult = "FAIL";

					try {
						updResult = updatePartnerStatusTxn(rgtn, groupId, txnRefNo, partRefNo, disbProcId, disbPartner, statusCode, paymentStatus, remarks, partner);
					} catch (Throwable t) {
						Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + txnRefNo, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
					}

					if (updResult != null && "SUCCESS".equals(updResult)) {
						// if(!"101".equals(statusCode))
						if (false) {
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

					Logger.log("updResult :" + updResult + "for rgtn :" + rgtn + " for lulu id :" + txnRefNo + "with status :" + statusCode + "sub status :" + subStatusCode, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null,
							Logger.INFO, groupId);
				}

			} else {
				ArrayList txnExists = new ArrayList();
				TransactionQueriesController txnQry = new TransactionQueriesController();
				try {
					txnExists = txnQry.getRGTNFromRefNo(txnRefNo, groupId);
				} catch (Throwable t) {
					Logger.log("Error calling getRGTNFromRefNo", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
				}

				if (txnExists == null || txnExists.size() == 0 || txnExists.isEmpty()) {
					statusResponse = "NOT EXIST";
				}
			}
		} else {
			Logger.log("respMap is null or blank :" + respMap, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
		}

		return statusResponse;
	}
	
	public String alfanowWebhookStatusUpdateRBL(String apiRequest,String groupId,String partner) {
			
			HashMap<String, String> respMap = new HashMap<String, String>();
			
			String statusResponse = "FAIL";
			
			Logger.log("In alfanowWebhookStatusUpdate() :", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
			
			try
			{
				respMap = parseWebHookResponseRBL(apiRequest, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling parseWebHookResponse", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("After Parsing respMap :" + respMap+":", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
			
			if(null != respMap && respMap.size() > 0 )
			{
				String txnRefNo = "", refno = "", statusCode = "", subStatusCode = "", rgtn = "",
						paymentStatus = "", partRefNo = "", status = "",sendUserId = "", subState = "", state = "",
						disbProcId = "", disbPartner = "", remarks="", processingPtatus = "", auth = "";	
		
				txnRefNo 	= respMap.get("txnRefNo") == null ? "" : respMap.get("txnRefNo");
				refno 		= respMap.get("refno") 	  == null ? "" : respMap.get("refno");
				paymentStatus 	= respMap.get("paymentStatus") == null ? "" : respMap.get("paymentStatus");
				partRefNo   = respMap.get("partRefNo") == null ? "" : respMap.get("partRefNo");	
				auth   		= respMap.get("auth") == null ? "" : respMap.get("auth");	
				
				if("N".equals(auth)) {
					return "INVALID AUTH";
				}
				
				if ("SUCCESS".equals(paymentStatus)) {
				    remarks = "200-Success";
				}
				else if ("FAIL".equals(paymentStatus)) {
				    remarks = "204-Not Delivered";
				}
		
				ArrayList txnData = new ArrayList();
				
				try
				{
					txnData = getTransactionDetails(groupId, txnRefNo);
				}
				catch (Throwable t) 
				{
					Logger.log("ERROR: Could Not Get Records By getTransactionDetails  : ", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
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
							disbProcId = temp[2] == null ? "" : temp[2];
							disbPartner = temp[3] == null ? "" : temp[3];
							processingPtatus = temp[4] == null ? "" : temp[4];
						} 
						catch (Throwable t) 
						{
							Logger.log("ERROR: error in getting  sendCountryData temp  : ", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
						}
						
						
						
						String updResult = "FAIL";
						if ("R".equals(processingPtatus)) {
							try 
							{
								updResult = updatePartnerStatusTxn(rgtn, groupId, txnRefNo ,partRefNo, disbProcId, disbPartner, 
											statusCode, paymentStatus, remarks, partner);
							} 
							catch (Throwable t)
							{
								Logger.log("ERROR  in calling updateTransactionStatusDetails for ref no : " + txnRefNo, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
							}
							
							if(updResult != null && "SUCCESS".equals(updResult))
							{					
								//if(!"101".equals(statusCode))
								if(false)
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
						}
						Logger.log("updResult :" + updResult+"for rgtn :"+rgtn +" for lulu id :"+txnRefNo +"with status :"+statusCode+ "sub status :"+subStatusCode , "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
					}
								
				}
				else {
					ArrayList txnExists = new ArrayList();
					String statusCode1 = "";
					TransactionQueriesController txnQry = new TransactionQueriesController();
					try {
						txnExists = txnQry.getRGTNFromRefNo(txnRefNo,groupId);
					}
					
					catch(Throwable t){
						Logger.log("Error calling getRGTNFromRefNo", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
					}
					
					if(txnExists != null && txnExists.size() > 0)
					{
						String[] temp = (String[]) txnExists.get(0);
						try 
						{
							statusCode1 = temp[2] == null ? "" : temp[2];
						}
						catch(Throwable t)
						{
							Logger.log("Error in fetching txnExists statusCode1:", "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", t, Logger.CRITICAL, groupId);
						}
						
						if ("203".equals(statusCode1))
						{
							statusResponse = "SUCCESS";
						}
					}
					
					if(txnExists == null || txnExists.size() == 0 || txnExists.isEmpty()) {
						statusResponse = "NOT EXIST";
					}
					Logger.log("Inside Else block for statusResponse  :" + statusResponse + "\n statusCode1 :" + statusCode1, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
				}								
			}
			else
			{
				Logger.log("respMap is null or blank :" + respMap, "AlfanowWebHookStatusUtil.java", "AlfanowWebHookStatusUtil", null, Logger.INFO, groupId);
			}	
			
			return statusResponse;
		}

}
