package com.api.remitGuru.component.util;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class AlfanowDisbursmentRefundProcessor {
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	RGUtil rgUtil = new RGUtil();
	
	public ArrayList processPartnerCancellation(ArrayList<String> requestData, String apiType) {

		String groupId = "", userId = "", apiStatus = "F", apiResp = "", apiRespMsg = "FAIL", apiError = "", customerType = "";
		String kiaResult = "", recvnickname = "", agencyId = "", ownerid = "", sendCountry = "", event = "", screenFields = "", recvAgencyId = "", recvCountry = "", recvBankName = "", strRgtn = "", strTxnRefNo = "";
		ArrayList<String> echoResponse = new ArrayList<String>();
		ArrayList<String> apiRespResult = new ArrayList<String>();
		
		String respCode = "", respStatus = "", respMessage = "", txnRefNoForNeo = "", rtnMsg = "";
		
		String utilityClass = "",utilityMethod = "", successCode = "", successAllowedMsgs = "", retryAllowedErrorCodes = "";
		String retryAllowedErrorMsgs = "",retryDeniedErrorCodes = "", cancelledErrMsgs = "",recvModeCode = "";
		groupId = requestData.get(0);
		strRgtn = requestData.get(1);
		strTxnRefNo = requestData.get(2);
		agencyId = requestData.get(5);
		String disbRefNo = requestData.get(6);
		Logger.log("\n 33 agencyId " + agencyId + " strTxnRefNo: " + strTxnRefNo +"strRgtn " +strRgtn + " apiType: "+ apiType , "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO,groupId);
		
		ArrayList disbIntgData = new ArrayList();
		disbIntgData = getDisbPartnerIntgDetails(groupId,agencyId,apiType,strRgtn,strTxnRefNo);
		
		Logger.log("\n 38 ****after calling getDisbPartnerIntgDetails disbIntgData :"+disbIntgData.toString(), "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO, groupId);
		Logger.log("\n 39 disbIntgData" + disbIntgData , "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO,groupId);
		
		if(disbIntgData != null && disbIntgData.size() > 0 )
		{
				String temp[] = (String[])disbIntgData.get(0);
				utilityClass			= (String)temp[0] == null ? "" : temp[0];
				utilityMethod			= (String)temp[1] == null ? "" : temp[1];
				successCode				= (String)temp[2] == null ? "" : temp[2];
				successAllowedMsgs		= (String)temp[3] == null ? "" : temp[3];
				retryAllowedErrorCodes	= (String)temp[4] == null ? "" : temp[4];
				retryAllowedErrorMsgs 	= (String)temp[5] == null ? "" : temp[5];
				retryDeniedErrorCodes 	= (String)temp[6] == null ? "" : temp[6];
				cancelledErrMsgs 		= (String)temp[7] == null ? "" : temp[7];
				recvModeCode	 		= (String)temp[10] == null ? "" : temp[10];
			
				Logger.log("\n 54 utilityMeth" + utilityMethod +"recvModeCode	  " +recvModeCode + " successCode: " + successCode	  , "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO,groupId);
			
			
			if("DC".equalsIgnoreCase(recvModeCode) || "WL".equalsIgnoreCase(recvModeCode)|| "CP".equalsIgnoreCase(recvModeCode)|| "DTD".equalsIgnoreCase(recvModeCode))
			{  
				try {
				Logger.log("txnDataRequestList :"+disbIntgData.size(), "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO, groupId);

					Object callClsObj = Class.forName(utilityClass).newInstance();
					
					Logger.log("\n 64 callClsObj :"+callClsObj, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO, groupId);

					Method methodObj = callClsObj.getClass().getDeclaredMethod(utilityMethod, ArrayList.class);

					Logger.log("\n 68 methodObj :"+methodObj, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO, groupId);
					
					Logger.log("\n 69 Request Data :"+requestData, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO, groupId);
					//System.out.println("c : "+m.getReturnType());
					echoResponse = (ArrayList) methodObj.invoke(callClsObj, requestData);

					Logger.log("\n 75 callNeoMoneyEcho:: echoResponse : " + echoResponse.size() + " | " + echoResponse, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO, groupId);
					respCode = echoResponse.get(0) == null ? "" : echoResponse.get(0);
					respStatus = echoResponse.get(1) == null ? "" : echoResponse.get(1);
					respMessage = echoResponse.get(2) == null ? "" : echoResponse.get(2);
					txnRefNoForNeo = echoResponse.get(3) == null ? "" : echoResponse.get(3);
					
					String partnerAgencyCode = EnvProperties.getPropertyValue("ALN_REFUND_UPDATION_SKIP_PARTNER") == null ? "" : EnvProperties.getPropertyValue("ALN_REFUND_UPDATION_SKIP_PARTNER"); 
					Logger.log("\n 81 partnerAgencyCode Data :"+partnerAgencyCode, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO, groupId);
					boolean isAgencyIdPresent = partnerAgencyCode.indexOf("," + agencyId + ",") >= 0;
					Logger.log("\n 83 agencyId Data :"+agencyId + " isAgencyIdPresent" +isAgencyIdPresent + " successCode: " + successCode + " respStatus: "+ respStatus, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO, groupId);
					
					if (respCode != null && (successCode.equalsIgnoreCase(respCode) || "S".equalsIgnoreCase(respStatus)) &&  !isAgencyIdPresent) // If success echo
					{
						rtnMsg = "SUCCESS";
						apiRespResult.add(rtnMsg);
						
						
					} else {
					
						rtnMsg = "FAIL";
						apiRespResult.add(rtnMsg);
					}
					Logger.log("\n 96 rtnMsg Data :"+ rtnMsg, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO, groupId);
					
					apiRespResult.add(recvModeCode);
										
				} catch (ClassNotFoundException e) {
					// TODO Auto-generated catch block
					Logger.log("In ClassNotFoundException Exception :"+e, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", e, Logger.ERROR, groupId);
				}
				catch (NoSuchMethodException e) {
					// TODO Auto-generated catch block
					Logger.log("In NoSuchMethodException Exception :"+e, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", e, Logger.ERROR, groupId);
				}
				catch (SecurityException e) {
					// TODO Auto-generated catch block
					Logger.log("In SecurityException Exception :"+e, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", e, Logger.ERROR, groupId);
				}
				catch (IllegalAccessException e) {
					// TODO Auto-generated catch block
					Logger.log("In IllegalAccessException Exception :"+e, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", e, Logger.ERROR, groupId);
				}
				catch (IllegalArgumentException e) {
					// TODO Auto-generated catch block
					Logger.log("In IllegalArgumentException Exception :"+e, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", e, Logger.ERROR, groupId);
				}
				catch (InvocationTargetException e) {
					// TODO Auto-generated catch block
					Logger.log("In InvocationTargetException Exception :"+e, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", e, Logger.ERROR, groupId);
				}
				catch (InstantiationException e) {
					// TODO Auto-generated catch block
					Logger.log("In InstantiationException Exception :"+e, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", e, Logger.ERROR, groupId);
				}
				
			}
			else
			{
				apiRespResult.add("SUCCESS");
				apiRespResult.add(recvModeCode);
			}
		
		}else{
			Logger.log("\n 144  NoDefinationFound " , "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO, groupId);
			apiRespResult.add("NoDefinationFound");
			apiRespResult.add(recvModeCode);				
		}
		
		apiRespResult.add(respCode);	
		Logger.log("\n 148  apiRespResult " + apiRespResult , "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO, groupId);
		
		if("SUCCESS".equalsIgnoreCase(apiRespResult.get(0)) || "NoDefinationFound".equalsIgnoreCase(apiRespResult.get(0)) )
		{ 

			int result3 = updateDisbProcessingStatus(groupId, strRgtn, strTxnRefNo, agencyId, apiRespResult.get(2), disbRefNo);
			Logger.log("\n 156  result3 " + result3 , "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO, groupId);
			
		}
		
		return apiRespResult;
	}
	

public int updateDisbProcessingStatus(String groupId, String rgtn, String strTxnRefNo, String agencyId, String responseCode, String disbRefNo)
{
	 
	ArrayList<String> quries = new ArrayList<>();
	ArrayList<ArrayList<Object>> paramsList = new ArrayList<>();
	ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<>();

	ArrayList<Object> params = new ArrayList<>();
	ArrayList<Integer> paramTypes = new ArrayList<>();
	StringBuffer updQry = new StringBuffer();
	int updateResult = -1;
	ArrayList result 				= new ArrayList();
	String currentdatetime = SQLRepository.getCurrentDatetime(groupId);	
	String recvCountryCode="";
	Date date1 = new Date();         
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");        
    String formattedDateTz = sdf.format(date1);  
 
	String PayDate_tz =  RGUtil.getTzFormatedDatetime(recvCountryCode, formattedDateTz, groupId) ;	

	try {
		// update the processingStatus to "C" in DISBPARTNERPROCESSINGQUEUE table.
		updQry.append(" UPDATE	DISBPARTNERPROCESSINGQUEUE  SET					");
		updQry.append("			processingPtatus 	= ? ,						");// 1
		updQry.append("			updatedBy			= '-7'		 ,				");
		updQry.append("			updatedDate			=" + currentdatetime + " 	");
		updQry.append(" WHERE	groupId				= ? 						");// 0
		updQry.append(" AND		rgtn				= ? 	    				");// 2
		updQry.append(" AND		disbProcId			= ? 	    				");// 3

		params = new ArrayList<>();
		paramTypes = new ArrayList<>();

		params.add("C");
		paramTypes.add(0);// processingStatus

		params.add(groupId); // groupId
		paramTypes.add(0);
		params.add(rgtn); // rgtn
		paramTypes.add(0);

		params.add(disbRefNo); // disbProcId
		paramTypes.add(0);

		quries.add(updQry.toString());
		paramsList.add(params);
		paramTypesList.add(paramTypes);

		// update the transaction status to 203-Amount Delivered

		updQry = new StringBuffer();
		updQry.append(" UPDATE	transactionstatusdetails  SET			");
		//updQry.append("			statusCode 		= ? ,					");// 4
		//updQry.append("			statusRemarks	= ? ,					");// 5
		updQry.append("			updatedBy		= '-7',					");
		updQry.append("			updatedUlId		= ?,					");
		updQry.append("			subStatusCode = ?,						");
		updQry.append("			updatedDate	= " + currentdatetime + "	");

		 
		updQry.append(" WHERE											");
		updQry.append(" 		rgtn	= ?								");  

		params = new ArrayList<>();
		paramTypes = new ArrayList<>();
 
		params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
		paramTypes.add(0);
 

		params.add("20209"); // rgtn
		paramTypes.add(0);
		params.add(rgtn); // rgtn
		paramTypes.add(0);

		paramsList.add(params);
		paramTypesList.add(paramTypes);
		quries.add(updQry.toString());

		updateResult = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
		Logger.log( "\n 237  quries" + quries + " paramsList:"+ paramsList + " updateResult: " + updateResult, "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO,groupId);

	} catch (Throwable t) {
		Logger.log("Error in updateTransactionCompletedStatus", "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", t, Logger.CRITICAL, groupId);
		updateResult = -1;
	}
	
	try{
		if("5011".equalsIgnoreCase(responseCode) && updateResult != -1) {		
			Logger.log("\n 191 EventHandler NEC MANUAL CANCELLATION " ,"AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO);
			EventHandler eh		=	new EventHandler();
			StringBuffer mailContent = new StringBuffer();
			eh.setGroupId(groupId);
			eh.setUserId("");
			eh.setEventName("NEC MANUAL CANCELLATION");					
			eh.setMailBody(mailContent.toString());
			eh.raiseEvent();
		}				
	}
	catch(Throwable t)
	{	
		Logger.log( "\n 265 Err 4003 Error in email   ", "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", t, Logger.CRITICAL,groupId);
	}
 
		 
	return updateResult;
}
	
public ArrayList getDisbPartnerIntgDetails(String groupId, String recvAgencyId, String apiType, String rgtn,String txnRefNo)
{
	ArrayList result   				= new ArrayList();
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer query 	= new StringBuffer();

	query.append(" select g.utilityClass, 											");
	query.append("   g.utilityMethod,												");
	query.append("   g.successCode,													");
	query.append("   g.successAllowedMsgs,											");
	query.append("   g.retryAllowedErrorCodes,										");
	query.append("   g.retryAllowedErrorMsgs,										");
	query.append("   g.retryDeniedErrorCodes,										");
	query.append("   g.cancelledErrMsgs,											");
	query.append("   ts.payAmount,													");
	query.append("   d.disbRefNo,													");
	query.append("   t.receiveModeCode												");
	query.append("   from GroupDisbPartIntegrationDtls g,							");
	query.append("   Transactions t,												");
	query.append("   Transactionstatusdetails ts,									");
	query.append("   DISBPARTNERPROCESSINGQUEUE d									");
	query.append("   WHERE g.groupId = t.sendGroupId								");
	query.append("   AND t.sendgroupid = ?											");
	query.append("   AND t.txnrefno = ?												");
	query.append("   AND t.rgtn = ?													");
	query.append("   AND d.rgtn = t.rgtn											");
	query.append("   AND t.rgtn = ts.rgtn											");
	//query.append("   AND ts.PAYOUTPROCESSINGPARTNER = g.payoutProcessingPartner		");
	query.append("   AND t.recvAgencyId = g.payoutProcessingPartner		");
	query.append("   AND t.receiveModeCode in ('DC','WL','CP','DTD')							");
	query.append("   AND g.isActive='Y'												");
	query.append("   AND g.apiType=?												");
	
	params.add(groupId);
	paramTypes.add(0);
	params.add(txnRefNo);
	paramTypes.add(0);
	params.add(rgtn);
	paramTypes.add(0);
	params.add(apiType);
	paramTypes.add(0);
	
	try
	{
		result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		Logger.log("\n 318 getDisbPartnerIntgDetails\n query : " + query+ "\n params : " + params + "\n result : "+ result , "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", null, Logger.INFO);	
	}
	catch(Throwable t)
	{
		Logger.log("Error in getActiveAgencyList", "AlfanowDisbursmentRefundProcessor.java", "AlfanowDisbursmentRefundProcessor", t, Logger.CRITICAL);
	}
	finally
	{
		query = null;
		params          = null;
		paramTypes      = null;
	}
	return result;
}	


}
