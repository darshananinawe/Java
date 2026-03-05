package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.oneRemit.webapi.service.GroupExchangeRateUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.EzRemitIntegrationController;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.HblIntegrationController;
import com.api.remitGuru.web.controller.HelloPaisaIntegrationController;
import com.api.remitGuru.web.controller.IMEIntegrationController;
import com.api.remitGuru.web.controller.MoneygramIntegrationController;
import com.api.remitGuru.web.controller.SwiftXIntegrationController;
import com.api.remitGuru.web.controller.ARPIntegrationController;
import com.api.remitGuru.web.controller.TerrapayIntegrationController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;
import com.api.remitGuru.web.controller.TransactionQueriesController;
import com.api.remitGuru.web.controller.UsiMoneyIntegrationController;
import com.api.remitGuru.webapi.service.ExchangeRate2;
import com.api.remitGuru.webapi.service.Receiver;
import com.api.remitGuru.webapi.service.Transactions;

public class complianceStatusUpdateDeamon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getComplianceClearTransactions(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT								");
		query.append("		a.txnRefNo,						");//0
		query.append("		COALESCE(b.tfPin,m.terrapayTxnRefNo,mg.mgTxnNo,us.usiRefNo,hb.hblRefNo,hp.helloPaisaRefNo,ez.ezRemitRefNo,sw.swiftxRefNo,ime.imeRefNo,arp.arpRefNo) as 'refno',	");//1
		query.append("		a.rgtn,							");//2
		query.append("		a.PROCESSINGPARTNER,			");//3
		query.append("		a.sendUserId,					");//4
		query.append("		a.sendModeCode,					");//5
		query.append("		a.programCode,					");//6
		query.append("		e.responseCode,					");//7
		query.append("		e.responseDesc,					");//8
		query.append("		e.i2cTransId,					");//9
		query.append("		e.i2cCustomerId,				");//10
		query.append("		f.paymentId,					");//11
		query.append("		f.responseCode,					");//12
		query.append("		f.resultStatus,					");//13
		query.append("		f.callbackResponse,				");//14
		query.append("		a.sendCountryCode,				");//15
		query.append("		a.sendCurrencyCode,				");//16
		query.append("		a.recvCountryCode,				");//17
		query.append("		a.recvCurrencyCode,				");//18
		query.append("		a.receiveModeCode,				");//19
		query.append("		a.convSendAmount,				");//20
		query.append("		a.recvNickName	,				");//21
		query.append("		mg.mgSessionId,					");//22
		query.append("		a.paymentDetails				");//23
		query.append(" FROM									");
		query.append("		Transactions a					");
		query.append("		LEFT JOIN TransfastTransactionDetails b ON a.rgtn = b.rgtn		");
		query.append("		LEFT JOIN TerrapayTransactionDetails m ON a.rgtn = m.rgtn		");
		query.append("		LEFT JOIN SwiftXTransactionDetails sw ON a.rgtn = sw.rgtn		");
		query.append("		LEFT JOIN imeTransactionDetails ime ON a.rgtn = ime.rgtn		");
		query.append("		LEFT JOIN arpTransactionDetails arp ON a.rgtn = arp.rgtn		");
		query.append("		LEFT JOIN MoneygramTransactionDetails mg ON a.rgtn = mg.rgtn 	");
		query.append("		LEFT JOIN HblTransactionDetails hb ON a.rgtn = hb.rgtn 			");
		query.append("		LEFT JOIN UsiMoneyTransactionDetails us ON a.rgtn = us.rgtn 	");
		query.append("		LEFT JOIN HelloPaisaTransactionDetails hp ON a.rgtn = hp.rgtn 	");
		query.append("		LEFT JOIN EzRemitTransactionDetails ez ON a.rgtn = ez.rgtn 		");
		query.append("		LEFT JOIN I2CReqResDtls e ON a.rgtn=e.rgtn and e.txnType= 'D'		  ");
		query.append("		LEFT JOIN BenefitPayReqResDtls f ON cast(a.rgtn as varchar) = f.rgtn ");
		query.append("		LEFT JOIN TransactionComplianceDetails tc ON a.sendGroupId=tc.groupId AND a.sendUserId=tc.userId AND a.rgtn=tc.rgtn, ");
		query.append("		TransactionStatusDetails d			");
		query.append(" WHERE									");
		query.append("			a.rgtn = d.rgtn					");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND d.statusCode= '152'				");
		query.append("		AND d.recordStatus = 'A'			");
		query.append("		AND (a.isComplianceApp = 'Y' OR tc.isAmlApp='Y') 	");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList checkProcessingPartnerReferenceNumberExists(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT								");
		query.append("		a.txnRefNo,						");//0
		query.append("		COALESCE(b.tfPin,m.terrapayTxnRefNo,mg.mgTxnNo,us.usiRefNo,hb.hblRefNo,hp.helloPaisaRefNo,ez.ezRemitRefNo,sw.swiftxRefNo,ime.imeRefNo,arp.arpRefNo) as 'refno',	");//1
		query.append("		a.rgtn							");//2
		query.append(" FROM									");
		query.append("		Transactions a					");
		query.append("		LEFT JOIN TransfastTransactionDetails b ON a.rgtn = b.rgtn and a.sendGroupId=b.groupId	");
		query.append("		LEFT JOIN TerrapayTransactionDetails m ON a.rgtn = m.rgtn and a.sendGroupId=m.groupId	");
		query.append("		LEFT JOIN MoneygramTransactionDetails mg ON a.rgtn = mg.rgtn  and a.sendGroupId=mg.groupId ");
		query.append("		LEFT JOIN HblTransactionDetails hb ON a.rgtn = hb.rgtn  and a.sendGroupId=hb.groupId ");
		query.append("		LEFT JOIN UsiMoneyTransactionDetails us ON a.rgtn = us.rgtn  and a.sendGroupId=us.groupId ");
		query.append("		LEFT JOIN HelloPaisaTransactionDetails hp ON a.rgtn = hp.rgtn  and a.sendGroupId=hp.groupId ");
		query.append("		LEFT JOIN EzRemitTransactionDetails ez ON a.rgtn = ez.rgtn  and a.sendGroupId=ez.groupId ");
		query.append("		LEFT JOIN SwiftXTransactionDetails sw ON a.rgtn = sw.rgtn and a.sendGroupId=sw.groupId	");
		query.append("		LEFT JOIN imeTransactionDetails ime ON a.rgtn = ime.rgtn and a.sendGroupId=ime.groupId	");
		query.append("		LEFT JOIN arpTransactionDetails arp ON a.rgtn = arp.rgtn and a.sendGroupId=arp.groupId	");
		query.append(" WHERE									");
		query.append("		a.sendGroupId = ?					");
		query.append("		AND a.isComplianceApp = 'Y' 		");
		query.append("		AND a.rgtn = ? 						");
	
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
			Logger.log("Error in getTransactionStatusDetailsLists", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	public int updateTransactionFERDetails(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		int insertResult		                     = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
				
		try
		{			
			insQry.append("	UPDATE  								");
			insQry.append("		Transactions 						");
			insQry.append("	SET 									");
			insQry.append("		recvAmount 				= ?	,		");
			insQry.append("		conversionRate 			= ?	,		");
			insQry.append("		CONVERSIONRATEAPPLIED 	= ? ,		");
			//insQry.append("		LIMITCONVERSIONRATE = ?	,			");
			insQry.append("		NETRATEAPPLIED = ?	,				");
			//insQry.append("		interimConversionRate = ?	,		");
			insQry.append("		groupTxnSpread 			= ?	,		");
			insQry.append("		rgTxnSpread 			= ?	,		");
			insQry.append("		totalspread 			= ?		");
			//insQry.append("		updatedBy 				= ?	,		");
			//insQry.append("		updatedDate ="+ currentdatetime+"	");
			insQry.append("	WHERE 									");
			insQry.append("		sendGroupId 			= ?		");
			insQry.append("	AND	rgtn 					= ?			");
			
			quries.add(insQry.toString());		
				
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3)); //recv Amt
			paramTypes.add(0);
			params.add((String)txnData.get(9)); //actual rate
			paramTypes.add(0);
			params.add((String)txnData.get(4)); //rate
			paramTypes.add(0);
			params.add((String)txnData.get(4)); //rate
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(6));
			paramTypes.add(0);
			params.add((String)txnData.get(7));
			paramTypes.add(0);
			//params.add((String)txnData.get(1));//updated BY
			//paramTypes.add(0);
			params.add((String)txnData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)txnData.get(2)); //rgtn
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			// Loylty Points Remove
			
			insQry	= new StringBuffer();
			
			insQry.append("	UPDATE					 		 		");
			insQry.append("		TransactionStatusDetails 			");
			insQry.append("	SET										");
			insQry.append("		amtCalculated		= ? ,  			");	
			insQry.append("		payAmount			= ? ,  			");			//	      payAmount,				
			insQry.append("		payDate				= " + currentdatetime + ",  ");	//	      payDate,					
			insQry.append("		conversionRate		= ? ,  			");			//	      conversionRate,			
			insQry.append("		groupTxnSpread		= ? ,  			");			//	      groupTxnSpread,			
			insQry.append("		rgTxnSpread			= ? ,  			");			//	      rgTxnSpread,				
			insQry.append("		totalspread			= ? ,  			");			//	      totalspread,				
			insQry.append("		spreadFlatPercFlag	= ? ,  			");			//	      spreadFlatPercFlag,	
			insQry.append("		conversionRateApplied=?	, 			");			 //	      conversionRateApplied,
			insQry.append("		updatedDate= " + currentdatetime + " ");		//	      conversionRateApplied,
			//insQry.append("		updatedBy			= ?  			");			//	      txnSpread1,	
			insQry.append("	WHERE 									");
			insQry.append("		rgtn = ?							");
			
			quries.add(insQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(3)); //amt calculated
			paramTypes.add(0);
			params.add((String)txnData.get(3)); //payAmount
			paramTypes.add(0);
			params.add((String)txnData.get(4)); // rate 
			paramTypes.add(0);
			params.add((String)txnData.get(5)); //groupTxnSpread
			paramTypes.add(0);
			params.add((String)txnData.get(6)); // rgTxnSpread
			paramTypes.add(0);
			params.add((String)txnData.get(7)); // totalspread
			paramTypes.add(0);
			params.add((String)txnData.get(8));  // spreadFlatPercFlag
			paramTypes.add(0);
			params.add((String)txnData.get(4)); // rate
			paramTypes.add(0);
			//params.add((String)txnData.get(1)); //userId
			//paramTypes.add(0);
			params.add((String)txnData.get(2)); //rgtn
			paramTypes.add(0);
			//params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
			//paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);

			try 
			{
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(0));
				Logger.log("insQry :"+insQry+"\n params :"+paramsList, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO, (String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				insertResult = -1;
				Logger.log("Error in updateTransactionCancelStatus inner catch", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}
		}
		catch(Exception e)
		{
			Logger.log("Error in updateTransactionCancelStatus outer catch", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon",e, Logger.CRITICAL, (String)txnData.get(0));
		}

		return insertResult;
	}
	
	public void complianceStatusUpdate(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "COMPLIANCE_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("COMPLIANCE_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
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
		Logger.log("COMPLIANCE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			//TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
			
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			MoneygramIntegration mgIntegrations = new MoneygramIntegration();
			
			String rgtn = "", statusCode = "",strUserId = "",txnRefNo="";
			String responseCode="",responseDesc="",i2cTransId="",i2cCustomerId="",txnSendModeCode="",txnProgramCode="";
			String paymentID="",benefitResponseCode="",benefitResult="",plainTrandata="";
			
			String processingPartner="",ProcPartnerTxn="",recvNickName="";
			
			String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode1 = "", recvCurrencyCode1= "", sendAmount = "", convRate = "",
					intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",
					agencyId = "", branchId = "", agentId = "" , p_txnType = "RF", p_noopDay = "",
					subStatusCode = "", convSendAmount = "",sendModeCode = "",programCode = "",recvModeCode = "",firstMGSessionId="",amtPayable = "";
			String paymentStatus="";
			
			ArrayList compalinceData 	= new ArrayList();
			ArrayList userData 	= new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				compalinceData  = getComplianceClearTransactions(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getComplianceClearTransactions  : ", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(compalinceData != null &&  compalinceData.size() > 0)
			{
				
				Logger.log("getComplianceClearTransactions-size :"+compalinceData.size(), "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);	

				for(int x = 0; x < compalinceData.size(); x++)
				{	
					String [] temp		= (String [])compalinceData.get(x);
					String updatedProcPartnerTxn="";
					try
					{
						txnRefNo			= temp[0] == null ? "" : temp[0];
						ProcPartnerTxn		= temp[1] == null ? "" : temp[1];
						rgtn				= temp[2] == null ? "" : temp[2];
						processingPartner	= temp[3] == null ? "" : temp[3];
						strUserId			= temp[4] == null ? "" : temp[4];
						txnSendModeCode		= temp[5] == null ? "" : temp[5];
						txnProgramCode		= temp[6] == null ? "" : temp[6];
						responseCode		= temp[7] == null ? "" : temp[7];
						responseDesc		= temp[8] == null ? "" : temp[8];
						i2cTransId			= temp[9] == null ? "" : temp[9];
						i2cCustomerId		= temp[10] == null ? "" : temp[10];
						paymentID			= temp[11] == null ? "" : temp[11];
						benefitResponseCode	= temp[12] == null ? "" : temp[12];
						benefitResult		= temp[13] == null ? "" : temp[13];
						plainTrandata		= temp[14] == null ? "" : temp[14];
						sendCountryCode 	= temp[15] == null ? "" : temp[15];
						sendCurrencyCode 	= temp[16] == null ? "" : temp[16];
						recvCountryCode1 	= temp[17] == null ? "" : temp[17];
						recvCurrencyCode1 	= temp[18] == null ? "" : temp[18];
						recvModeCode 		= temp[19] == null ? "" : temp[19];
						convSendAmount		= temp[20] == null ? "" : temp[20];
						recvNickName		= temp[21] == null ? "" : temp[21];
						firstMGSessionId	= temp[22] == null ? "" : temp[22];
						paymentStatus		= temp[23] == null ? "" : temp[23];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+")rgtn :"+rgtn+" ProcPartnerTxn :"+ProcPartnerTxn+",processingPartner"+processingPartner, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);	
									
					if(null==ProcPartnerTxn || "".equals(ProcPartnerTxn))//if already txn not proceed with processing partner
					{
						TransFastIntegrations tfIntegrations = new TransFastIntegrations();
						TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
						int updateTxnResult = -1;
						
						//check already transaction proceed						
						ArrayList refNoTxnDataRequest = new ArrayList();
						ArrayList refNoTxnDataResponse = new ArrayList();
						refNoTxnDataRequest.add(groupId);
						refNoTxnDataRequest.add(rgtn);
						
						try
						{		
							refNoTxnDataResponse  = checkProcessingPartnerReferenceNumberExists(refNoTxnDataRequest);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in calling checkProcessingPartnerReferenceNumberExists()  ", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
						}
						
						for(int y = 0; y < refNoTxnDataResponse.size(); y++)
						{	
							String [] temp1		= (String [])refNoTxnDataResponse.get(y);
							try
							{
								updatedProcPartnerTxn	= temp1[1] == null ? "" : temp1[1];
							}
							catch(Throwable t)
							{
								Logger.log("ERROR: error in reading checkProcessingPartnerReferenceNumberExists Records: ", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL);
							}
							
							if (!"".equalsIgnoreCase(updatedProcPartnerTxn))
								break;
						}
						
						Logger.log("Record:("+x+")rgtn :"+rgtn+" updatedProcPartnerTxn :"+updatedProcPartnerTxn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);	

						if(null==updatedProcPartnerTxn || "".equals(updatedProcPartnerTxn))
						{
							if ("BATELCO".equalsIgnoreCase(processingPartner) || "TERRAPAY".equalsIgnoreCase(processingPartner) || "HBL".equalsIgnoreCase(processingPartner) || "SWIFTX".equalsIgnoreCase(processingPartner) || "IME".equalsIgnoreCase(processingPartner)|| "ARP".equalsIgnoreCase(processingPartner))
							{
								ArrayList  reqData = new ArrayList<>();
								reqData.add(groupId);
								reqData.add(sendCountryCode);
								reqData.add(sendCurrencyCode);
								reqData.add(recvCountryCode1);
								reqData.add(recvCurrencyCode1);
								reqData.add(txnSendModeCode);
								reqData.add(txnProgramCode);
								reqData.add("'"+recvModeCode+"'");
								reqData.add(convSendAmount);
								
								HashMap<String,String> resData = new HashMap<>();
								try
								{		
									resData  = calcualteRecvAmountWithNewRate(reqData);
								}
								catch(Throwable t)
								{	
									Logger.log( "4003 Error in calling calcualteRecvAmountWithNewRate()  ", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("calcualteRecvAmountWithNewRate : resData size  :"+resData.size()  + " resData map  :"+resData, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
								
								if(resData != null && resData.size() > 0)
								{
									ArrayList  txnUpdateData = new ArrayList<>();
									
									txnUpdateData.add(groupId);
									txnUpdateData.add(strUserId);
									txnUpdateData.add(rgtn);
									txnUpdateData.add(resData.get("recvAmount") == null ? "0.00" : resData.get("recvAmount"));
									txnUpdateData.add(resData.get("netConvRate") == null ? "0.00" : resData.get("netConvRate"));
									txnUpdateData.add(resData.get("grpTxnSpread") == null ? "0.00" : resData.get("grpTxnSpread"));
									txnUpdateData.add(resData.get("rgTxnSpread") == null ? "0.00" : resData.get("rgTxnSpread"));
									txnUpdateData.add(resData.get("totalSpread") == null ? "0.00" : resData.get("totalSpread"));
									txnUpdateData.add(resData.get("spreadFlatPerFlag") == null ? "0.00" : resData.get("spreadFlatPerFlag"));
									txnUpdateData.add(resData.get("actualConvRate") == null ? "0.00" : resData.get("actualConvRate"));
									
									try
									{		
										updateTxnResult  = updateTransactionFERDetails(txnUpdateData);
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error in calling updateTransactionFERDetails()  ", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
								}
							}
							
							if("BATELCO".equalsIgnoreCase(processingPartner) && updateTxnResult>0)
							{
								String  tfPIN = "";
								HashMap<String, String> transfastCreateTxnResponse = new HashMap<String, String>();
								ExchangeRate2 TxnCnt = new ExchangeRate2();
								try
								{
									transfastCreateTxnResponse = TxnCnt.createTransfastTransaction(groupId, strUserId, rgtn,txnRefNo);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling createTransfastTransaction for rgtn:" + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								if (null!= transfastCreateTxnResponse && transfastCreateTxnResponse.size()>0)
								{
									tfPIN 			= transfastCreateTxnResponse.get("TransfastTransactionPin") == null ? ""  : transfastCreateTxnResponse.get("TransfastTransactionPin").trim();
								}
								else
								{
									Logger.log("TransfastCreateTransactions Integration Response Blank :"+rgtn, "complianceStatusUpdateDeamon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);
								}
								
								if(null != tfPIN && !"".equalsIgnoreCase(tfPIN))
								{
									// update status Code and i2c responses in transfast transaction details
									
									int updResult = -1;
									
									if("CIP".equalsIgnoreCase(txnSendModeCode) && "FER".equalsIgnoreCase(txnProgramCode))
									{
										ArrayList txnData = new ArrayList<>();
										
										txnData.add(groupId);
										txnData.add(strUserId);
										txnData.add(rgtn);
										txnData.add(tfPIN);
										txnData.add(responseCode);
										txnData.add(responseDesc);
										txnData.add(i2cTransId);
										txnData.add(i2cCustomerId);
										txnData.add("152");// txn in progress
										txnData.add("");// sub status code
										txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
										
										try
										{
											updResult = tfcntrl.updateTransfasti2cDataAndStatusCode(txnData);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling updateTransfasti2cDataAndStatusCode for ref no : " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										Logger.log("INFO : updateTransfasti2cDataAndStatusCode : updResult :"+updResult , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									}
									else if("CIP".equalsIgnoreCase(txnSendModeCode) && ("FERINST".equalsIgnoreCase(txnProgramCode) || "FERSB".equalsIgnoreCase(txnProgramCode)))
									{
										ArrayList txnData = new ArrayList<>();
										
										txnData.add(groupId);//0
										txnData.add(strUserId);//1
										txnData.add(rgtn);//2
										txnData.add(paymentID);//3
										txnData.add(benefitResponseCode);//4
										txnData.add(benefitResult);//5
										txnData.add(plainTrandata);//6
										txnData.add("152");// txn in progress //7
										txnData.add("");// sub status code//8
										txnData.add("-7");//9
										
										try
										{
											updResult = tfcntrl.updateTransfastbenefitDataAndStatusCode(txnData);//tfcntrl.
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling updateTransfastbenefitDataAndStatusCode for ref no : " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										
										Logger.log("updateTransfastbenefitDataAndStatusCode : updResult :"+updResult , "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									}
									
									String releaseResp = "";
									
									try
									{
										releaseResp = tfIntegrations.releaseTransactionIntegration(groupId,strUserId,tfPIN);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling releaseTransactionIntegration for ref no : " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}

									Logger.log("transfast release result :  tfPIN :"+tfPIN +" releaseResp :"+releaseResp , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									
									if("SUCCESS".equals(releaseResp))
									{
										ArrayList txnData = new ArrayList<>();
										
										updResult = -1;
										
										txnData.add(groupId);
										txnData.add(strUserId);
										txnData.add(rgtn);
										txnData.add(tfPIN);
										txnData.add("Y");
										txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
										
										try
										{
											updResult = tfcntrl.updateTransfastTransactionDetails(txnData);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling updateTransfastTransactionDetails for ref no : " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										
										Logger.log("release : updateTransfastTransactionDetails : updResult :"+updResult , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
										
										if(updResult > 0)
										{
											ArrayList<String[]> rgtnData1 = new ArrayList<String[]>();
											try
											{
												rgtnData1  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
											
											if(rgtnData1 != null && rgtnData1.size() > 0)
											{
												String [] temp1	= (String [])rgtnData1.get(0);			
												
												roleId 				= temp1[59] == null ? "" : temp1[59];
												
												sendCountryCode 	= temp1[5] == null ? "" : temp1[5];
												sendCurrencyCode 	= temp1[6] == null ? "" : temp1[6];
												recvCountryCode1 	= temp1[24] == null ? "" : temp1[24];
												recvCurrencyCode1 	= temp1[25] == null ? "" : temp1[25];
												sendAmount 			= temp1[7] == null ? "" : temp1[7];
												convSendAmount		= temp1[87] == null ? "" : temp1[87];
												convRate			= temp1[57] == null ? "" : temp1[57]; //temp[65] == null ? "" : temp[65];
												sendModeCode 		= temp1[8] == null ? "" : temp1[8];
												programCode			= temp1[26] == null ? "" : temp1[26];
												amtPayable			= temp1[67] == null ? "" : temp1[67];
											}
											
											GroupRiskLimitController grl = new GroupRiskLimitController();
											String limitApplicableFlag =  "P";
											limitApplicableFlag = grl.checkLimitApplicableFlag(groupId);
											
											String limitWithFeeFlag =  "N";
											limitWithFeeFlag = grl.getLimitWithFeeFlag(groupId);
											
											ArrayList<String> transactionData = new ArrayList<String>();

											transactionData.add(rgtn);//0
											transactionData.add(groupId);//1
											transactionData.add(strUserId);//2
											transactionData.add(strUserId);//3
											transactionData.add(roleId);//4
											transactionData.add(sendCountryCode);//5
											transactionData.add(sendCurrencyCode);//6
											transactionData.add(recvCountryCode1);//7
											transactionData.add(recvCurrencyCode1);//8
											
											if("N".equals(limitWithFeeFlag))
											{
												transactionData.add(convSendAmount);//9
											}
											else
											{
												transactionData.add(sendAmount);//9
											}
											
											transactionData.add(sendModeCode);//10
											transactionData.add(programCode);//11
											transactionData.add(limitApplicableFlag);//12
											
											int result	= -1;
											
											try
											{
												result  = txnQueryCntrl.updateSenderTransactionDetails(transactionData);
											}
											catch(Throwable t)
											{	
												Logger.log( "4003 Error in updateSenderTransactionDetails()  ", "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
																											
											Logger.log( "updateSenderTransactionDetails result :  " + result, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
											
											int amtupdateReult= -1;
											ArrayList amtArrivedData = new ArrayList();
								
											amtArrivedData.add(groupId);
											amtArrivedData.add(rgtn);
											amtArrivedData.add(amtPayable);//amount collected
							
											try
											{
												amtupdateReult = txnQueryCntrl.updateAmtArrivedInTransactionStatus(amtArrivedData);
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR  in calling updateAmtArrivedInTransactionStatus for rgtn : " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
							
											Logger.log(" updateAmtArrivedInTransactionStatus for rgtn : " +rgtn + " amtupdateReult : "+amtupdateReult, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
											
										}
										
									}
									else
									{
										Logger.log("failed to release Transfast Transaction for ref no  : "+ rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
									}
									//need discussion
									EventHandler eh = new EventHandler();
									eh.setGroupId(groupId);
									eh.setUserId(strUserId);
									eh.setRgtn(rgtn);
									eh.setEventName("MAIL_TXN_STATUS_152");
									eh.raiseEvent();
									eh.setEventName("SMS_TXN_STATUS_152");
									eh.raiseEvent();
								
								}
							}
							else if ("TERRAPAY".equalsIgnoreCase(processingPartner) &&  updateTxnResult>0)
							{
								Logger.log("INFO: Processing partner for the :"+rgtn+"-"+processingPartner, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);

								String acctValidation="";
								Receiver recvObj=new Receiver();
								ArrayList acctValData=new ArrayList();
														
								acctValData.add(groupId);
								acctValData.add(strUserId);
								acctValData.add(rgtn);
								acctValData.add(processingPartner);
								acctValData.add(convSendAmount);
								try
								{
									acctValidation=recvObj.checkTerraPayViewAccountStatusCompliance(acctValData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR- getting checkTerraPayViewAccountStatus ", "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
								}
								
								Logger.log("INFO:TerraPayViewAccountStatus:"+rgtn+"-"+acctValidation, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);
				
								if("S".equals(acctValidation)) // beneficiary validation Success
								{
									HashMap<String, String> tpStatus = new HashMap<String, String>();
									String dgErrorDesc="",dgErrorCode="",quoteRespMsg="";
									ExchangeRate2 exCnt = new ExchangeRate2 ();
									try
									{
										tpStatus = exCnt.createTerraPayQuate(groupId, strUserId, rgtn,acctValidation);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: calling createTerraPayQuate for rgtn:" + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									Logger.log("INFO:createTerraPayQuate:"+rgtn+"-"+tpStatus, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);
									
									if (null!= tpStatus && tpStatus.size()>0)
									{
										dgErrorDesc 	= tpStatus.get("DRErrorMsg") == null ? ""  : tpStatus.get("DRErrorMsg").trim();
										dgErrorCode 	= tpStatus.get("DRErrorCode") == null ? ""  : tpStatus.get("DRErrorCode").trim();
										quoteRespMsg 	= tpStatus.get("TerrapayQuoteStatus") == null ? "F"  : tpStatus.get("TerrapayQuoteStatus").trim();
									}
									else
									{
										Logger.log("TerrapayCreateQuote Integration Response Blank :"+rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);
									}
									
									if ("S".equalsIgnoreCase(quoteRespMsg) || "SUCCESS".equalsIgnoreCase(quoteRespMsg))
									{
										ArrayList txnData = new ArrayList<>();
										TerrapayIntegrationController tpCnt= new TerrapayIntegrationController();
										Transactions terraTxnCnt=new Transactions();
										int upTpI2CStatus = -1;
										String terraTxnStatus="";
										
										if("CIP".equalsIgnoreCase(txnSendModeCode) && "FER".equalsIgnoreCase(txnProgramCode))
										{
											txnData.add(groupId);
											txnData.add(strUserId);
											txnData.add(rgtn);
											txnData.add(responseCode);
											txnData.add(responseDesc);
											txnData.add(i2cTransId);
											txnData.add(i2cCustomerId);
											txnData.add("152");// txn in progress
											txnData.add("");// sub status code
											txnData.add("Y");//isreleased
											txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
											
											try
											{
												upTpI2CStatus = tpCnt.updateTerrapayi2cDataAndStatusCode(txnData);
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR: updateTerrapayi2cDataAndStatusCode for rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
											Logger.log("INFO: updateTransfasti2cDataAndStatusCode:" +upTpI2CStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
										}
										else if("CIP".equalsIgnoreCase(txnSendModeCode) && ("FERINST".equalsIgnoreCase(txnProgramCode) || "FERSB".equalsIgnoreCase(txnProgramCode) || "FERBA".equalsIgnoreCase(txnProgramCode)))
										{
											txnData = new ArrayList<>();
											upTpI2CStatus=-1;
											
											txnData.add(groupId);	//0
											txnData.add(strUserId);		//1
											txnData.add(rgtn);			//2
											txnData.add(paymentID);		//3
											txnData.add(benefitResponseCode);	//4
											txnData.add(benefitResult);		//5
											txnData.add(plainTrandata);	//6
											txnData.add("152");// txn in progress 	//7
											txnData.add("");// sub status code		//8
											txnData.add("Y");// isreleased	//8
											txnData.add("-7");						//9
											
											try
											{
												upTpI2CStatus = tpCnt.updateTerrapayBenefitDataAndStatusCode(txnData);//tfcntrl.
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR: calling updateTerrapayBenefitDataAndStatusCode rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
											Logger.log("INFO: updateTerrapayBenefitDataAndStatusCode:"+upTpI2CStatus , "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
										}
										
										if(upTpI2CStatus>0)		
										{
											try
											{
												terraTxnStatus=terraTxnCnt.createTerrapayTransaction(groupId,strUserId,rgtn);
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR - createTerrapayTransaction Failed rgtn:" + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
											Logger.log("Terrapay - createTerrapayTransaction for rgtn "+rgtn+" terrapayRefNo :"+terraTxnStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
										}
									}
									else
									{
										Logger.log("ERROR terrapay create quote failed for rgtn "+ rgtn , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									}
								}
								else
								{
									Logger.log("ERROR terrapay view account status failed for rgtn "+ rgtn , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									//need to call cancel Transaction if view account status failed
								}
							}
							else if ("SWIFTX".equalsIgnoreCase(processingPartner) &&  updateTxnResult>0)
							{
								Logger.log("INFO: Processing partner for the :"+rgtn+"-"+processingPartner, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);

								HashMap<String, String> swiftxCreateQuoteRes = new HashMap<String, String>();
								String dgErrorDesc="",dgErrorCode="",swiftXQuoteStatus="",swiftXQuoteId="";
								ExchangeRate2 exCnt = new ExchangeRate2 ();
								try
								{
									swiftxCreateQuoteRes = exCnt.createSwiftxQuote(groupId, strUserId, rgtn);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR: calling createSwiftxQuote for rgtn:" + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								Logger.log("INFO:createSwiftxQuote:"+rgtn+"-"+swiftxCreateQuoteRes, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);
									
								if (null!= swiftxCreateQuoteRes && swiftxCreateQuoteRes.size()>0)
								{
									dgErrorDesc 	   = swiftxCreateQuoteRes.get("DRErrorMsg") == null ? ""  : swiftxCreateQuoteRes.get("DRErrorMsg").trim();
									dgErrorCode 	  = swiftxCreateQuoteRes.get("DRErrorCode") == null ? ""  : swiftxCreateQuoteRes.get("DRErrorCode").trim();
									swiftXQuoteStatus 	= swiftxCreateQuoteRes.get("SwiftXQuoteStatus") == null ? ""  : swiftxCreateQuoteRes.get("SwiftXQuoteStatus").trim();
									swiftXQuoteId 		= swiftxCreateQuoteRes.get("SwiftXQuoteId") == null ? ""  : swiftxCreateQuoteRes.get("SwiftXQuoteId").trim();
								}
								else
								{
									Logger.log("SwiftXCreateQuote Integration Response Blank :"+rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);
								}
									
								if (("S".equalsIgnoreCase(swiftXQuoteStatus) || "SUCCESS".equalsIgnoreCase(swiftXQuoteStatus)) && !"".equalsIgnoreCase(swiftXQuoteId))
								{
									ArrayList txnData = new ArrayList<>();
									SwiftXIntegrationController swCnt= new SwiftXIntegrationController();
									Transactions swiftxTxnCnt=new Transactions();
									int upTpI2CStatus = -1;
									String swiftxTxnStatus="";
										
									if("CIP".equalsIgnoreCase(txnSendModeCode) && "FER".equalsIgnoreCase(txnProgramCode))
									{
										txnData.add(groupId);
										txnData.add(strUserId);
										txnData.add(rgtn);
										txnData.add(responseCode);
										txnData.add(responseDesc);
										txnData.add(i2cTransId);
										txnData.add(i2cCustomerId);
										txnData.add("152");// txn in progress
										txnData.add("");// sub status code
										txnData.add("Y");//isreleased
										txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
											
										try
										{
											upTpI2CStatus = swCnt.updateSwiftXi2cDataAndStatusCode(txnData);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR: updateSwiftXi2cDataAndStatusCode for rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										Logger.log("INFO: updateSwiftXi2cDataAndStatusCode:" +upTpI2CStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
									}
									else if("CIP".equalsIgnoreCase(txnSendModeCode) && ("FERINST".equalsIgnoreCase(txnProgramCode) || "FERSB".equalsIgnoreCase(txnProgramCode) || "FERBA".equalsIgnoreCase(txnProgramCode)))
									{
										txnData = new ArrayList<>();
										upTpI2CStatus=-1;
											
										txnData.add(groupId);		//0
										txnData.add(strUserId);		//1
										txnData.add(rgtn);			//2
										txnData.add(paymentID);		//3
										txnData.add(benefitResponseCode);		//4
										txnData.add(benefitResult);				//5
										txnData.add(plainTrandata);				//6
										txnData.add("152");// txn in progress 	//7
										txnData.add("");// sub status code		//8
										txnData.add("Y");// isreleased			//9
										txnData.add("-7");						//10
											
										try
										{
											upTpI2CStatus = swCnt.updateSwiftXBenefitDataAndStatusCode(txnData);//tfcntrl.
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR: calling updateSwiftXBenefitDataAndStatusCode rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										Logger.log("INFO: updateSwiftXBenefitDataAndStatusCode:"+upTpI2CStatus , "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									}
										
									if(upTpI2CStatus>0)		
									{
										try
										{
											swiftxTxnStatus= swiftxTxnCnt.createSwiftxTransaction(groupId,strUserId,rgtn);
										}
										catch(Throwable t)
										{	
												Logger.log("ERROR - createSwiftxTransaction Failed rgtn:" + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
											Logger.log("swiftx - createSwiftxTransaction for rgtn "+rgtn+" swiftxRefNo :"+swiftxTxnStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									}
								}
								else
								{
										Logger.log("ERROR swiftx create quote failed for rgtn "+ rgtn , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
								}
							
							}
							else if ("IME".equalsIgnoreCase(processingPartner) &&  updateTxnResult>0)
							{

								Logger.log("INFO: Processing partner for the :"+rgtn+"-"+processingPartner, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);

								HashMap<String, String> imeCreateQuoteRes = new HashMap<String, String>();
								String dgErrorDesc="",dgErrorCode="",imeQuoteId="",imeQuoteStatus="";
								ExchangeRate2 exCnt = new ExchangeRate2 ();
								try
								{
									imeCreateQuoteRes = exCnt.createImeQuote(groupId, strUserId, rgtn);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR: calling createImeQuote for rgtn:" + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								Logger.log("INFO:createImeQuote:"+rgtn+"-"+imeCreateQuoteRes, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);
									
								if (null!= imeCreateQuoteRes && imeCreateQuoteRes.size()>0)
								{
									dgErrorDesc 	   = imeCreateQuoteRes.get("DRErrorMsg") == null ? ""  : imeCreateQuoteRes.get("DRErrorMsg").trim();
									dgErrorCode 	  = imeCreateQuoteRes.get("DRErrorCode") == null ? ""  : imeCreateQuoteRes.get("DRErrorCode").trim();
									imeQuoteStatus 	= imeCreateQuoteRes.get("IMEQuoteStatus") == null ? ""  : imeCreateQuoteRes.get("IMEQuoteStatus").trim();
									imeQuoteId 		= imeCreateQuoteRes.get("IMEQuoteId") == null ? ""  : imeCreateQuoteRes.get("IMEQuoteId").trim();
								}
								else
								{
									Logger.log("createImeQuote Integration Response Blank :"+rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);
								}
									
								if (("S".equalsIgnoreCase(imeQuoteStatus) || "SUCCESS".equalsIgnoreCase(imeQuoteStatus)) && !"".equalsIgnoreCase(imeQuoteId))
								{
									ArrayList txnData = new ArrayList<>();
									IMEIntegrationController imeCnt= new IMEIntegrationController();
									Transactions imeTxnCnt=new Transactions();
									int upTpI2CStatus = -1;
									String imeTxnStatus="";
										
									if("CIP".equalsIgnoreCase(txnSendModeCode) && "FER".equalsIgnoreCase(txnProgramCode))
									{
										txnData.add(groupId);
										txnData.add(strUserId);
										txnData.add(rgtn);
										txnData.add(responseCode);
										txnData.add(responseDesc);
										txnData.add(i2cTransId);
										txnData.add(i2cCustomerId);
										txnData.add("152");// txn in progress
										txnData.add("");// sub status code
										txnData.add("Y");//isreleased
										txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
											
										try
										{
											upTpI2CStatus = imeCnt.updateImei2cDataAndStatusCode(txnData);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR: updateImei2cDataAndStatusCode for rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										Logger.log("INFO: updateImei2cDataAndStatusCode:" +upTpI2CStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
									}
									else if("CIP".equalsIgnoreCase(txnSendModeCode) && ("FERINST".equalsIgnoreCase(txnProgramCode) || "FERSB".equalsIgnoreCase(txnProgramCode) || "FERBA".equalsIgnoreCase(txnProgramCode)))
									{
										txnData = new ArrayList<>();
										upTpI2CStatus=-1;
											
										txnData.add(groupId);		//0
										txnData.add(strUserId);		//1
										txnData.add(rgtn);			//2
										txnData.add(paymentID);		//3
										txnData.add(benefitResponseCode);		//4
										txnData.add(benefitResult);				//5
										txnData.add(plainTrandata);				//6
										txnData.add("152");// txn in progress 	//7
										txnData.add("");// sub status code		//8
										txnData.add("Y");// isreleased			//9
										txnData.add("-7");						//10
											
										try
										{
											upTpI2CStatus = imeCnt.updateImeBenefitDataAndStatusCode(txnData);//tfcntrl.
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR: calling updateImeBenefitDataAndStatusCode rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										Logger.log("INFO: updateImeBenefitDataAndStatusCode:"+upTpI2CStatus , "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									}
										
									if(upTpI2CStatus>0)		
									{
										try
										{
											imeTxnStatus= imeTxnCnt.createImeTransaction(groupId,strUserId,rgtn);
										}
										catch(Throwable t)
										{	
												Logger.log("ERROR - createImeTransaction Failed rgtn:" + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
											Logger.log("ime - createImeTransaction for rgtn "+rgtn+" imeRefNo :"+imeTxnStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									}
								}
								else
								{
										Logger.log("ERROR ime create quote failed for rgtn "+ rgtn , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
								}
							
							
							}
							else if ("ARP".equalsIgnoreCase(processingPartner) &&  updateTxnResult>0)
							{
								Logger.log("INFO: Processing partner for the :"+rgtn+"-"+processingPartner, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);

								String acctValidation="";
								Receiver recvObj=new Receiver();
								Transactions txnObj=new Transactions();
								ArrayList acctValData=new ArrayList();
														
								acctValData.add(groupId);
								acctValData.add(strUserId);
								acctValData.add(recvNickName);
								acctValData.add(processingPartner);
								
								try
								{
									acctValidation=recvObj.checkARPViewAccountStatus(acctValData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR- getting checkArpViewAccountStatus ", "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
								}
								
								Logger.log("checkARPViewAccountStatus:"+rgtn+"-"+acctValidation, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);
				
								if("S".equalsIgnoreCase(acctValidation)) // ARP BANK NOT AVAILABLE
								{
									ARPIntegrationController arpCnt= new ARPIntegrationController();
									Transactions terraTxnCnt=new Transactions();
									HashMap<String, String> arpCreteTxnMethodRes = new HashMap<String, String>();
									ArrayList txnData = new ArrayList<>();
									String arpTxnStatus="";
									int upTpI2CStatus=-1;
									
									if("CIP".equalsIgnoreCase(txnSendModeCode) && "FER".equalsIgnoreCase(txnProgramCode))
									{
										txnData.add(groupId);
										txnData.add(strUserId);
										txnData.add(rgtn);
										txnData.add(responseCode);
										txnData.add(responseDesc);
										txnData.add(i2cTransId);
										txnData.add(i2cCustomerId);
										txnData.add("152");// txn in progress
										txnData.add("");// sub status code
										txnData.add("Y");//isreleased
										txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
										
										try
										{
											upTpI2CStatus = arpCnt.updateArpi2cDataAndStatusCode(txnData);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR: updateArpi2cDataAndStatusCode for rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										
										Logger.log("INFO: updateArpi2cDataAndStatusCode:" +upTpI2CStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
									}
									else if("CIP".equalsIgnoreCase(txnSendModeCode) && ("FERINST".equalsIgnoreCase(txnProgramCode) || "FERSB".equalsIgnoreCase(txnProgramCode) || "FERBA".equalsIgnoreCase(txnProgramCode)))
									{
										txnData.add(groupId);	//0
										txnData.add(strUserId);		//1
										txnData.add(rgtn);			//2
										txnData.add(paymentID);		//3
										txnData.add(benefitResponseCode);	//4
										txnData.add(benefitResult);		//5
										txnData.add(plainTrandata);	//6
										txnData.add("152");// txn in progress 	//7
										txnData.add("");// sub status code		//8
										txnData.add("Y");// isreleased	//8
										txnData.add("-7");						//9
										
										try
										{
											upTpI2CStatus = arpCnt.updateArpBenefitDataAndStatusCode(txnData);//tfcntrl.
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR: calling updateArpBenefitDataAndStatusCode rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										Logger.log("INFO: updateArpBenefitDataAndStatusCode:"+upTpI2CStatus , "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									}
									
									if(upTpI2CStatus>0)		
									{
											try
											{
												arpTxnStatus= terraTxnCnt.createArpTransaction(groupId,strUserId,rgtn);
											}
											catch(Throwable t)
											{	
													Logger.log("ERROR - createArpTransaction Failed rgtn:" + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
											Logger.log("arp - createArpTransaction for rgtn "+rgtn+" imeRefNo :"+arpTxnStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									}
								}
								else
								{
									Logger.log("ERROR ARP view account status failed for rgtn "+ rgtn , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
								}
							}
							else if ("HBL".equalsIgnoreCase(processingPartner) &&  updateTxnResult>0)
							{
								Logger.log("INFO: Processing partner for the :"+rgtn+"-"+processingPartner, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);

								String acctValidation="";
								Receiver recvObj=new Receiver();
								Transactions txnObj=new Transactions();
								ArrayList acctValData=new ArrayList();
														
								acctValData.add(groupId);
								acctValData.add(strUserId);
								acctValData.add(recvNickName);
								acctValData.add(processingPartner);
								
								try
								{
									acctValidation=recvObj.checkHblViewAccountStatus(acctValData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR- getting checkHblViewAccountStatus ", "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
								}
								
								Logger.log("checkHblViewAccountStatus:"+rgtn+"-"+acctValidation, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);
				
								if("SUCCESS".equals(acctValidation)) // HBL BANK NOT AVAILABLE
								{
									HblIntegrationController hblCnt= new HblIntegrationController();
									Transactions terraTxnCnt=new Transactions();
									HashMap<String, String> hblCreteTxnMethodRes = new HashMap<String, String>();
									ArrayList txnData = new ArrayList<>();
									int upTpI2CStatus=-1;
									
									if("CIP".equalsIgnoreCase(txnSendModeCode) && "FER".equalsIgnoreCase(txnProgramCode))
									{
										txnData.add(groupId);
										txnData.add(strUserId);
										txnData.add(rgtn);
										txnData.add(responseCode);
										txnData.add(responseDesc);
										txnData.add(i2cTransId);
										txnData.add(i2cCustomerId);
										txnData.add("152");// txn in progress
										txnData.add("");// sub status code
										txnData.add("Y");//isreleased
										txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
										
										try
										{
											upTpI2CStatus = hblCnt.updateHbli2cDataAndStatusCode(txnData);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR: updateHbli2cDataAndStatusCode for rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										
										Logger.log("INFO: updateHbli2cDataAndStatusCode:" +upTpI2CStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
									}
									else if("CIP".equalsIgnoreCase(txnSendModeCode) && ("FERINST".equalsIgnoreCase(txnProgramCode) || "FERSB".equalsIgnoreCase(txnProgramCode) || "FERBA".equalsIgnoreCase(txnProgramCode)))
									{
										txnData.add(groupId);	//0
										txnData.add(strUserId);		//1
										txnData.add(rgtn);			//2
										txnData.add(paymentID);		//3
										txnData.add(benefitResponseCode);	//4
										txnData.add(benefitResult);		//5
										txnData.add(plainTrandata);	//6
										txnData.add("152");// txn in progress 	//7
										txnData.add("");// sub status code		//8
										txnData.add("Y");// isreleased	//8
										txnData.add("-7");						//9
										
										try
										{
											upTpI2CStatus = hblCnt.updateHblBenefitDataAndStatusCode(txnData);//tfcntrl.
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR: calling updateHBLBenefitDataAndStatusCode rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										Logger.log("INFO: updateHBLBenefitDataAndStatusCode:"+upTpI2CStatus , "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									}
									
									if(upTpI2CStatus>0)		
									{
										try
										{
											hblCreteTxnMethodRes=txnObj.createHblTransaction(groupId,strUserId,rgtn);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR: Failed -createHblTransaction:" + hblCreteTxnMethodRes, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										Logger.log("INFO:Compliance Flow createHblTransaction status for rgtn "+rgtn+" is :"+hblCreteTxnMethodRes , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									
										if(null !=hblCreteTxnMethodRes && hblCreteTxnMethodRes.size()>0)
										{
											String hblRefNumber= hblCreteTxnMethodRes.get("hblRefNumber") == null ? "": hblCreteTxnMethodRes.get("hblRefNumber");
											String hblResponseMessage= hblCreteTxnMethodRes.get("hblResponseMessage") == null ? "": hblCreteTxnMethodRes.get("hblResponseMessage");
											
											Logger.log("INFO:createHblTransaction for rgtn "+rgtn+", hblRefNumber :"+hblRefNumber +","+hblResponseMessage, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
										}
									}
								}
								else
								{
									Logger.log("ERROR HBL view account status failed for rgtn "+ rgtn , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
								}
							}
							else if ("EZREMIT".equalsIgnoreCase(processingPartner) &&  updateTxnResult>0)
							{
								Logger.log("INFO: Processing partner for the :"+rgtn+"-"+processingPartner, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);

								ArrayList txnData = new ArrayList<>();
								EzRemitIntegrationController ezCnt= new EzRemitIntegrationController();
								Transactions terraTxnCnt=new Transactions();
								int upTpI2CStatus = -1;
								String terraTxnStatus="";
								
								if("CIP".equalsIgnoreCase(txnSendModeCode) && "FER".equalsIgnoreCase(txnProgramCode))
								{
									txnData.add(groupId);
									txnData.add(strUserId);
									txnData.add(rgtn);
									txnData.add(responseCode);
									txnData.add(responseDesc);
									txnData.add(i2cTransId);
									txnData.add(i2cCustomerId);
									txnData.add("152");// txn in progress
									txnData.add("");// sub status code
									txnData.add("Y");//isreleased
									txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
									
									try
									{
										upTpI2CStatus = ezCnt.updateEzRemiti2cDataAndStatusCode(txnData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: updateEzRemiti2cDataAndStatusCode for rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									Logger.log("INFO: updateEzRemiti2cDataAndStatusCode:" +upTpI2CStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
								}
								else if("CIP".equalsIgnoreCase(txnSendModeCode) && ("FERINST".equalsIgnoreCase(txnProgramCode) || "FERSB".equalsIgnoreCase(txnProgramCode) || "FERBA".equalsIgnoreCase(txnProgramCode)))
								{
									txnData = new ArrayList<>();
									upTpI2CStatus=-1;
									
									txnData.add(groupId);	//0
									txnData.add(strUserId);		//1
									txnData.add(rgtn);			//2
									txnData.add(paymentID);		//3
									txnData.add(benefitResponseCode);	//4
									txnData.add(benefitResult);		//5
									txnData.add(plainTrandata);	//6
									txnData.add("152");// txn in progress 	//7
									txnData.add("");// sub status code		//8
									txnData.add("Y");// isreleased	//8
									txnData.add("-7");						//9
									
									try
									{
										upTpI2CStatus = ezCnt.updateEzRemitBenefitDataAndStatusCode(txnData);//tfcntrl.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: calling updateEzRemitBenefitDataAndStatusCode rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									Logger.log("INFO: updateEzRemitBenefitDataAndStatusCode:"+upTpI2CStatus , "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
								}
								if(upTpI2CStatus>0)		
								{
									//release transaction
									String ezRemitCommitStatus="";
									Transactions txnObj=new Transactions();
									try
									{
										ezRemitCommitStatus=txnObj.confirmEzRemitTransaction(groupId,strUserId,rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Failed -confirmEzRemitTransaction:" + ezRemitCommitStatus, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									Logger.log("INFO: confirmEzRemitTransaction "+rgtn+" is :"+ezRemitCommitStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
								}
							}						
							else if ("USIMONEY".equalsIgnoreCase(processingPartner))
							{
								UsiMoneyIntegrationController usiCnt=new UsiMoneyIntegrationController();
								Transactions txnObj =new Transactions();
								ArrayList txnData = new ArrayList<>();
								int upTpI2CStatus=-1;
								String usiCommitStatus="";
								
								if("CIP".equalsIgnoreCase(txnSendModeCode) && "FER".equalsIgnoreCase(txnProgramCode))
								{
									txnData.add(groupId);
									txnData.add(strUserId);
									txnData.add(rgtn);
									txnData.add(responseCode);
									txnData.add(responseDesc);
									txnData.add(i2cTransId);
									txnData.add(i2cCustomerId);
									txnData.add("152");// txn in progress
									txnData.add("");// sub status code
									txnData.add("Y");//isreleased
									txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
									
									try
									{
										upTpI2CStatus = usiCnt.updateUsiMoneyi2cDataAndStatusCode(txnData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: updateUsiMoneyi2cDataAndStatusCode for rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("INFO: updateUsiMoneyi2cDataAndStatusCode:" +upTpI2CStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
								}
								else if("CIP".equalsIgnoreCase(txnSendModeCode) && ("FERINST".equalsIgnoreCase(txnProgramCode) || "FERSB".equalsIgnoreCase(txnProgramCode) || "FERBA".equalsIgnoreCase(txnProgramCode)))
								{
									txnData.add(groupId);		//0
									txnData.add(strUserId);		//1
									txnData.add(rgtn);			//2
									txnData.add(paymentID);		//3
									txnData.add(benefitResponseCode);	//4
									txnData.add(benefitResult);			//5
									txnData.add(plainTrandata);			//6
									txnData.add("152");					//7txn in progress 	
									txnData.add("");					//8sub status code		
									txnData.add("Y");					//9isreleased	
									txnData.add("-7");					//10
									
									try
									{
										upTpI2CStatus = usiCnt.updateUsiMoneyBenefitDataAndStatusCode(txnData);//tfcntrl.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: calling updateUsiMoneyBenefitDataAndStatusCode rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									Logger.log("INFO: updateUsiMoneyBenefitDataAndStatusCode:"+upTpI2CStatus , "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
								}
								
								if(upTpI2CStatus>0)		
								{
									try
									{
										usiCommitStatus=txnObj.confirmUsiMoneyTransaction(groupId,strUserId,rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Failed -confirmUsiMoneyTransaction:" + usiCommitStatus, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("INFO confirmUsiMoneyTransaction "+rgtn+" is :"+usiCommitStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
								}
							
							}
							else if ("HELLOPAISA".equalsIgnoreCase(processingPartner))
							{
								HelloPaisaIntegrationController usiCnt=new HelloPaisaIntegrationController();
								
								HashMap<String, String> hpCreateTxnRes = new HashMap<String, String>();

								ArrayList txnData = new ArrayList<>();
								int upTpI2CStatus=-1;
								String hpConfirmQuoteStatus="";
								
								if("CIP".equalsIgnoreCase(txnSendModeCode) && "FER".equalsIgnoreCase(txnProgramCode))
								{
									txnData.add(groupId);
									txnData.add(strUserId);
									txnData.add(rgtn);
									txnData.add(responseCode);
									txnData.add(responseDesc);
									txnData.add(i2cTransId);
									txnData.add(i2cCustomerId);
									txnData.add("152");// txn in progress
									txnData.add("");// sub status code
									txnData.add("Y");//isreleased
									txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
									
									try
									{
										upTpI2CStatus = usiCnt.updateHelloPaisai2cDataAndStatusCode(txnData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: updateHelloPaisai2cDataAndStatusCode for rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("INFO: updateHelloPaisai2cDataAndStatusCode:" +upTpI2CStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
								}
								else if("CIP".equalsIgnoreCase(txnSendModeCode) && ("FERINST".equalsIgnoreCase(txnProgramCode) || "FERSB".equalsIgnoreCase(txnProgramCode) || "FERBA".equalsIgnoreCase(txnProgramCode)))
								{
									txnData.add(groupId);		//0
									txnData.add(strUserId);		//1
									txnData.add(rgtn);			//2
									txnData.add(paymentID);		//3
									txnData.add(benefitResponseCode);	//4
									txnData.add(benefitResult);			//5
									txnData.add(plainTrandata);			//6
									txnData.add("152");					//7txn in progress 	
									txnData.add("");					//8sub status code		
									txnData.add("Y");					//9isreleased	
									txnData.add("-7");					//10
									
									try
									{
										upTpI2CStatus = usiCnt.updateHelloPaisaBenefitDataAndStatusCode(txnData);//tfcntrl.
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: calling updateHelloPaisaBenefitDataAndStatusCode rgtn: " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									Logger.log("INFO: updateHelloPaisaBenefitDataAndStatusCode:"+upTpI2CStatus , "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
								}
								
								if(upTpI2CStatus>0)		
								{
									ExchangeRate2 exchanObj =new ExchangeRate2();
									
									try
									{
										hpCreateTxnRes=exchanObj.createAndConfirmHelloPaisaQuote(groupId,strUserId,rgtn,"ConfirmQuote");
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Failed -createAndConfirmHelloPaisaQuote:" + hpCreateTxnRes, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("INFO createAndConfirmHelloPaisaQuote "+rgtn+" is :"+hpCreateTxnRes , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
								
									String resStatus="";
									
									if (null != hpCreateTxnRes && hpCreateTxnRes.size()>0)
									{
										resStatus	=	hpCreateTxnRes.get("HelloPaisaTransactionStatus") == null ? "" : hpCreateTxnRes.get("HelloPaisaTransactionStatus");
									}
									
									Logger.log("INFO ConfirmHelloPaisaQuote "+rgtn+" is :"+resStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);

								}
							
							}
							else if ("MONEYGRAM".equalsIgnoreCase(processingPartner))
							{
								MoneygramIntegration moneyIntegration = new MoneygramIntegration();
								HashMap<String, String> feeResponse = new HashMap<String, String>();
								String mgSendAmount="",mgiTxnSesId="",receiveAgentID="",mgReceiveAmount="",fxRate="";
								int mgTxnResult = -1;
								
								ArrayList<String> feeData = new ArrayList<String>();
								feeData.add(groupId);
								feeData.add(strUserId);
								feeData.add(recvNickName);
								feeData.add(convSendAmount);
								feeData.add(recvCountryCode1);
								feeData.add(recvCurrencyCode1);
								feeData.add(recvModeCode);
								feeData.add("");
								feeData.add("");
								feeData.add(sendCurrencyCode);//entered amount currency considered BHD Default
								feeData.add(sendCurrencyCode);
								
								if ("PK".equalsIgnoreCase(recvCountryCode1) && "DC".equalsIgnoreCase(recvModeCode))
								{
									String isPkpriApplicable="";
									
									try
									{
										isPkpriApplicable = moneyIntegration.getMgReceiveAgentIdfromRgtn(groupId,strUserId,rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR in getting moneygramFeeLookup response in Compute-Exchange-Rate", "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
									}
									
									Logger.log("isPkpriApplicable:"+rgtn+"-"+isPkpriApplicable, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);

									feeData.add("");
									feeData.add("");
									feeData.add(isPkpriApplicable);
									
									try
									{
										feeResponse = moneyIntegration.moneygramFeeLookupPKBankdeposit(feeData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR in getting moneygramFeeLookup response in Compute-Exchange-Rate", "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
									}
								}
								else
								{
									try
									{
										feeResponse = moneyIntegration.moneygramFeeLookup(feeData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR in getting moneygramFeeLookup response in Compute-Exchange-Rate", "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
									}
								}
								
								if(feeResponse != null && feeResponse.size() > 0)
								{
									mgSendAmount	=	feeResponse.get("sendAmount") == null ? "" : feeResponse.get("sendAmount");
									mgiTxnSesId		=	feeResponse.get("mgiTxnSesId") == null ? "" : feeResponse.get("mgiTxnSesId");
									receiveAgentID	=	feeResponse.get("receiveAgentID") == null ? "" : feeResponse.get("receiveAgentID");
									mgReceiveAmount	= 	feeResponse.get("finalReceiveAmount") == null ? "" : feeResponse.get("finalReceiveAmount");
									
									double dbFxRate = 	feeResponse.get("exRate") == null ? 0.0 : Double.parseDouble(feeResponse.get("exRate"));
									DecimalFormat format = new DecimalFormat("0.00####");
									fxRate = format.format(dbFxRate);
								}
								
								if (!"".equals(mgiTxnSesId) || !"".equals(mgSendAmount) || !"".equals(mgReceiveAmount) || !"".equals(fxRate))
								{
									ArrayList  txnUpdateData = new ArrayList<>();
									
									txnUpdateData.add(groupId);
									txnUpdateData.add(strUserId);
									txnUpdateData.add(rgtn);
									txnUpdateData.add(mgReceiveAmount);
									txnUpdateData.add(fxRate);
									txnUpdateData.add("0.00");//resData.get("grpTxnSpread") == null ? "0.00" : resData.get("grpTxnSpread")
									txnUpdateData.add("0.00");//resData.get("rgTxnSpread") == null ? "0.00" : resData.get("rgTxnSpread")
									txnUpdateData.add("0.00");//resData.get("totalSpread") == null ? "0.00" : resData.get("totalSpread")
									txnUpdateData.add("F");//resData.get("spreadFlatPerFlag") == null ? "0.00" : resData.get("spreadFlatPerFlag")
									txnUpdateData.add(fxRate);
									
									try
									{		
										mgTxnResult  = updateTransactionFERDetails(txnUpdateData);
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error MONEYGRAM in calling updateTransactionFERDetails()  ", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									if(mgTxnResult>0)
									{
										ExchangeRate2 exCnt = new ExchangeRate2 ();
										HashMap<String, String> mgTxnRes = new HashMap<String, String>();
										String dgErrorDesc="",dgErrorCode="",respMsg="";

										try
										{
											mgTxnRes = exCnt.createMoneygramTransaction(groupId,strUserId, rgtn,mgiTxnSesId,receiveAgentID);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling createMoneygramTransaction for rgtn : " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										Logger.log("createMoneygramTransaction Response for rgtn : " + rgtn+",createMoneygramTransaction-"+mgTxnRes, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
										
										if (null!= mgTxnRes && mgTxnRes.size()>0)
										{
											dgErrorDesc 	= mgTxnRes.get("DRErrorMsg") == null ? ""  : mgTxnRes.get("DRErrorMsg").trim();
											dgErrorCode 	= mgTxnRes.get("DRErrorCode") == null ? ""  : mgTxnRes.get("DRErrorCode").trim();
											respMsg 		= mgTxnRes.get("MoneygramTransactionStatus") == null ? ""  : mgTxnRes.get("MoneygramTransactionStatus").trim();
										}
										else
										{
											Logger.log("createMoneygramTransaction Integration Response Blank :"+rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
										}
										Logger.log("createMoneygramTransaction Response for rgtn : " + rgtn+"Status:"+respMsg+",createMoneygramTransaction-"+mgTxnRes, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
										
										if ("SUCCESS".equalsIgnoreCase(respMsg))
										{
											ArrayList txnData = new ArrayList<>();
											MoneygramIntegrationController mgCnt= new MoneygramIntegrationController();
											Transactions terraTxnCnt=new Transactions();
											
											int upTpI2CStatus = -1;
											String mgCommitStatus="";
											
											if("CIP".equalsIgnoreCase(txnSendModeCode) && "FER".equalsIgnoreCase(txnProgramCode))
											{
												txnData.add(groupId);
												txnData.add(strUserId);
												txnData.add(rgtn);
												txnData.add(responseCode);
												txnData.add(responseDesc);
												txnData.add(i2cTransId);
												txnData.add(i2cCustomerId);
												txnData.add("152");// txn in progress
												txnData.add("");	// sub status code
												txnData.add("Y");// isrealeased
												txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
												
												try
												{
													upTpI2CStatus = mgCnt.updateMoneygrami2cDataAndStatusCode(txnData);
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR: updateTransfasti2cDataAndStatusCode for ref no : " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
												}
												Logger.log("INFO: updateTransfasti2cDataAndStatusCode: "+upTpI2CStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
											}
											
											else if("CIP".equalsIgnoreCase(txnSendModeCode) && ("FERINST".equalsIgnoreCase(txnProgramCode) || "FERSB".equalsIgnoreCase(txnProgramCode)))
											{
												txnData = new ArrayList<>();
												upTpI2CStatus=-1;
												mgCommitStatus="";
												
												txnData.add(groupId);	//0
												txnData.add(strUserId);		//1
												txnData.add(rgtn);			//2
												txnData.add(paymentID);//3
												txnData.add(benefitResponseCode);//4
												txnData.add(benefitResult);//5
												txnData.add(plainTrandata);//6
												txnData.add("152");// txn in progress 	//7
												txnData.add("");// sub status code		//8
												txnData.add("Y");// isrealeased 9
												txnData.add("-7");						//10
												
												try
												{
													upTpI2CStatus = mgCnt.updateMoneygramBenefitDataAndStatusCode(txnData);//tfcntrl.
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR: in calling updateTerrapayBenefitDataAndStatusCode for ref no : " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
												}
												
												Logger.log("INFO: updateMoneygramBenefitDataAndStatusCode:"+upTpI2CStatus , "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
											}
											
											if(upTpI2CStatus>0)		
											{
												try
												{
													mgCommitStatus=terraTxnCnt.commitMoneygramTransaction(groupId,strUserId,rgtn);
												}
												catch(Throwable t)
												{	
													Logger.log("ERROR: Failed -commitMoneygramTransaction:" + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
												}
												Logger.log("INFO:commitMoneygramTransaction "+rgtn+" is :"+mgCommitStatus , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
											}
										}
										else
										{
											Logger.log("ERROR moneygram send validation failed for rgtn "+ rgtn , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
										}
									}
								}
								else
								{
									Logger.log("ERROR moneygram feelookup failed for rgtn "+ rgtn , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									//need to call cancel Transaction if feelookup failed
									/*
									int cancelresult = -1;
									
									Transactions txn = new Transactions();
									try
									{
										cancelresult = txn.cancelUserTransaction(groupId, strUserId, rgtn);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR in calling cancelUserTransaction after moneygram feelookup failed for rgtn : " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									*/
								}
							}
							else
							{
								Logger.log(" Processing Partener Reference Number Already Present: " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
							}
						}
					}
					else if (!"".equals(ProcPartnerTxn) &&  "BATELCO".equalsIgnoreCase(processingPartner) && false)
					{
						TransFastIntegrations tfIntegrations = new TransFastIntegrations();
						TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
						ArrayList  tfTransactionDetails = new ArrayList();
						ExchangeRate2 TxnCnt = new ExchangeRate2();
						String tfPIN="",txnIsreleased="";
						
						try
						{
							tfTransactionDetails  = txnQueryCntrl.getTfPinFromRGTN(groupId,rgtn);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR: Could Not Get Records By getTfPinFromRGTN() for refno : " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
						}
						
						if(tfTransactionDetails != null && tfTransactionDetails.size() > 0)
						{
							String [] tempTfpin	= (String []) tfTransactionDetails.get(0);
							tfPIN 			= tempTfpin[0] == null ? "" : tempTfpin[0];
							txnIsreleased	= tempTfpin[1] == null ? "" : tempTfpin[1];
						}
						
						Logger.log("INFO : tfTransactionDetails:"+"rgtn:"+rgtn+",tfpin:"+tfPIN+",txnIsreleased:"+ txnIsreleased, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);

						if(null != tfPIN && !"".equalsIgnoreCase(tfPIN) && !"Y".equalsIgnoreCase(txnIsreleased))
						{
							// update status Code and i2c responses in transfast transaction details
							
							int updResult = -1;
							
							if("CIP".equalsIgnoreCase(txnSendModeCode) && "FER".equalsIgnoreCase(txnProgramCode))
							{
								ArrayList txnData = new ArrayList<>();
								
								txnData.add(groupId);
								txnData.add(strUserId);
								txnData.add(rgtn);
								txnData.add(tfPIN);
								txnData.add(responseCode);
								txnData.add(responseDesc);
								txnData.add(i2cTransId);
								txnData.add(i2cCustomerId);
								txnData.add("152");// txn in progress
								txnData.add("");// sub status code
								txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
								
								try
								{
									updResult = tfcntrl.updateTransfasti2cDataAndStatusCode(txnData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateTransfasti2cDataAndStatusCode for ref no : " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								Logger.log("INFO : updateTransfasti2cDataAndStatusCode :"+rgtn+",updResult :"+updResult , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
							}
							else if("CIP".equalsIgnoreCase(txnSendModeCode) && ("FERINST".equalsIgnoreCase(txnProgramCode) || "FERSB".equalsIgnoreCase(txnProgramCode)))
							{
								ArrayList txnData = new ArrayList<>();
								
								txnData.add(groupId);//0
								txnData.add(strUserId);//1
								txnData.add(rgtn);//2
								txnData.add(paymentID);//3
								txnData.add(benefitResponseCode);//4
								txnData.add(benefitResult);//5
								txnData.add(plainTrandata);//6
								txnData.add("152");// txn in progress //7
								txnData.add("");// sub status code//8
								txnData.add("-7");//9
								
								try
								{
									updResult = tfcntrl.updateTransfastbenefitDataAndStatusCode(txnData);//tfcntrl.
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateTransfastbenefitDataAndStatusCode for ref no : " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("updateTransfastbenefitDataAndStatusCode :"+rgtn+",updResult :"+updResult , "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
							}
							
							String releaseResp = "";
							
							try
							{
								releaseResp = tfIntegrations.releaseTransactionIntegration(groupId,strUserId,tfPIN);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling releaseTransactionIntegration for ref no : " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}

							Logger.log("transfast release result :  tfPIN :"+tfPIN +",releaseResp :"+releaseResp , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
							
							if("SUCCESS".equals(releaseResp))
							{
								ArrayList txnData = new ArrayList<>();
								
								updResult = -1;
								
								txnData.add(groupId);
								txnData.add(strUserId);
								txnData.add(rgtn);
								txnData.add(tfPIN);
								txnData.add("Y");
								txnData.add((CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)) == null ? "" : (CurrentThreadRequest.get().get(RequestAttributeTypes.ULID)));
								
								try
								{
									updResult = tfcntrl.updateTransfastTransactionDetails(txnData);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling updateTransfastTransactionDetails for ref no : " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("Release : updateTransfastTransactionDetails: "+rgtn+",updResult :"+updResult , "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
								
								if(updResult > 0)
								{
									ArrayList<String[]> rgtnData1 = new ArrayList<String[]>();
									try
									{
										rgtnData1  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "ComplianceStatusUpdateDaemon.jsp", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
									
									if(rgtnData1 != null && rgtnData1.size() > 0)
									{
										String [] temp1	= (String [])rgtnData1.get(0);			
										
										roleId 				= temp1[59] == null ? "" : temp1[59];
										
										sendCountryCode 	= temp1[5] == null ? "" : temp1[5];
										sendCurrencyCode 	= temp1[6] == null ? "" : temp1[6];
										recvCountryCode1 	= temp1[24] == null ? "" : temp1[24];
										recvCurrencyCode1 	= temp1[25] == null ? "" : temp1[25];
										sendAmount 			= temp1[7] == null ? "" : temp1[7];
										convSendAmount		= temp1[87] == null ? "" : temp1[87];
										convRate			= temp1[57] == null ? "" : temp1[57]; //temp[65] == null ? "" : temp[65];
										sendModeCode 		= temp1[8] == null ? "" : temp1[8];
										programCode			= temp1[26] == null ? "" : temp1[26];
										amtPayable			= temp1[67] == null ? "" : temp1[67];
									}
									
									GroupRiskLimitController grl = new GroupRiskLimitController();
									String limitApplicableFlag =  "P";
									limitApplicableFlag = grl.checkLimitApplicableFlag(groupId);
									
									String limitWithFeeFlag =  "N";
									limitWithFeeFlag = grl.getLimitWithFeeFlag(groupId);
									
									ArrayList<String> transactionData = new ArrayList<String>();

									transactionData.add(rgtn);//0
									transactionData.add(groupId);//1
									transactionData.add(strUserId);//2
									transactionData.add(strUserId);//3
									transactionData.add(roleId);//4
									transactionData.add(sendCountryCode);//5
									transactionData.add(sendCurrencyCode);//6
									transactionData.add(recvCountryCode1);//7
									transactionData.add(recvCurrencyCode1);//8
									
									if("N".equals(limitWithFeeFlag))
									{
										transactionData.add(convSendAmount);//9
									}
									else
									{
										transactionData.add(sendAmount);//9
									}
									
									transactionData.add(sendModeCode);//10
									transactionData.add(programCode);//11
									transactionData.add(limitApplicableFlag);//12
									
									int result	= -1;
									
									try
									{
										result  = txnQueryCntrl.updateSenderTransactionDetails(transactionData);
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error in updateSenderTransactionDetails()  ", "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
																									
									Logger.log( "UpdateSenderTransactionDetails:"+rgtn+",update:" + result, "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									
									int amtupdateReult= -1;
									ArrayList amtArrivedData = new ArrayList();
						
									amtArrivedData.add(groupId);
									amtArrivedData.add(rgtn);
									amtArrivedData.add(amtPayable);//amount collected
					
									try
									{
										amtupdateReult = txnQueryCntrl.updateAmtArrivedInTransactionStatus(amtArrivedData);
									}
									catch(Throwable t)
									{	
										Logger.log("ERROR  in calling updateAmtArrivedInTransactionStatus for rgtn : " + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
									}
					
									Logger.log(" updateAmtArrivedInTransactionStatus for rgtn : " +rgtn + " amtupdateReult : "+amtupdateReult, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
									
								}
								
							}
							else
							{
								Logger.log("failed to release Transfast Transaction for ref no  : "+ rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
							}
							
							//need discussion
							EventHandler eh = new EventHandler();
							eh.setGroupId(groupId);
							eh.setUserId(strUserId);
							eh.setRgtn(rgtn);
							eh.setEventName("MAIL_TXN_STATUS_152");
							eh.raiseEvent();
							eh.setEventName("SMS_TXN_STATUS_152");
							eh.raiseEvent();
						
						}
						else 
						{
							Logger.log("Transaction already realeased:"+ rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
						}
					}

					//updatePaymentStatusInProcessingPartnerTable
					if (!"".equalsIgnoreCase(paymentStatus))
					{
						
						ArrayList txnData = new ArrayList();
						int updatepaymentStatus=-1;
						
						txnData.add(groupId);
						txnData.add(rgtn);
						txnData.add(paymentStatus);
						txnData.add(processingPartner);
						
						try
						{
							updatepaymentStatus = txnQueryCntrl.updatePaymentStatus(txnData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling updatePaymentStatus for rgtn:" + rgtn, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("payment status update in processing partner table : for rgtn : " +rgtn+",processingPartner:"+processingPartner+" update: "+updatepaymentStatus+ " transfastTxnRequestDTO.getPaymentStatus() :"+paymentStatus, "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,groupId);
					}
				}
			}	
		}
		else
		{
			Logger.log("COMPLIANCE_DAEMON Daemon Status :" + daemonStatus+": COMPLIANCE_DAEMON Active :" + daemonIsActive,  "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO, groupId);
		}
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
			Logger.log("Error in checkDaemonStatus",  "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	
	public HashMap<String,String> calcualteRecvAmountWithNewRate(ArrayList txnData)
	{
		HashMap<String, String> rateMap = new HashMap<String, String>();
		
		GroupExchangeRateUtil grpExUtil = new GroupExchangeRateUtil();	
		
		String convSendAmount = txnData.get(8) == null ? "0.00" : (String)txnData.get(8);
		ArrayList resData = new ArrayList<>();
		
		try
		{		
			resData  = grpExUtil.getExchangeRateCountryWise(txnData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in calling rateFetchIntegration()  ", "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,(String)txnData.get(0));
		}
		
		if(resData != null && resData.size() > 0)
		{
			ArrayList groupServiceData = new ArrayList<>();
			
			GroupController grpCntrl 	= new GroupController();
			try
			{
				groupServiceData = grpCntrl.getGroupServiceList((String)txnData.get(0));
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getGroupServiceList()  ", "ComplianceStatusUpdateDaemon.java","ComplianceStatusUpdateDaemon", t, Logger.CRITICAL,(String)txnData.get(0));
			}
			
			int exchnageRateDecimals = 2, destAmtDecimals = 0, sendAmtRoundingOption = 0, sendAmtDecimals = 0,roundingOption = 0,exRateRoundingOption = 0;
			String liveRate = "N"; 
					
			if(groupServiceData != null && groupServiceData.size() > 0)
			{
				String[] temp = (String[])groupServiceData.get(0);
				
				exchnageRateDecimals = Integer.parseInt(temp[26] == null ? "2" : temp[26]);
				destAmtDecimals		 = Integer.parseInt(temp[27] == null ? "0" : temp[27]);
				sendAmtRoundingOption= Integer.parseInt(temp[28] == null ? "0" : temp[28]);
				sendAmtDecimals		 = Integer.parseInt(temp[29] == null ? "0" : temp[29]);
				roundingOption  	= Integer.parseInt(temp[8] == null ? "0" : temp[8]);
				exRateRoundingOption  	= Integer.parseInt(temp[38] == null ? "0" : temp[38]);
				liveRate			 = temp[17] == null ? "N" : temp[17];
			}
			
			ArrayList<Map<String,String>> rateList = new ArrayList<>();
			
			String temp[] = (String[])resData.get(0);
			
			String conversionRate = temp[4];
			String actualRate = temp[4];
			String totalSpread = temp[5];
			String grpTxnSpread = temp[17];
			String rgTxnSpread = temp[18];
			String spreadFlatPerFlag = temp[8];
			
			DecimalFormat dfExRate = new DecimalFormat("#.00###");

			if (temp[9].equalsIgnoreCase("N")) {
				if (temp[8].equalsIgnoreCase("F")) {
					conversionRate = dfExRate
							.format(Double.parseDouble("" + conversionRate) - Double.parseDouble("" + totalSpread));
				} else {
					conversionRate = String.valueOf(Double.parseDouble("" + conversionRate)
							- (Double.parseDouble("" + conversionRate) * Double.parseDouble("" + totalSpread)));
				}
			} else {
				if (temp[8].equalsIgnoreCase("F")) {
					conversionRate = dfExRate
							.format(Double.parseDouble("" + conversionRate) + Double.parseDouble("" + totalSpread));
				} else {
					conversionRate = String.valueOf(Double.parseDouble("" + conversionRate)
							+ (Double.parseDouble("" + conversionRate) * Double.parseDouble("" + totalSpread)));
				}
			}
			
			BigDecimal netConvRate = new BigDecimal(conversionRate).setScale(exchnageRateDecimals, exRateRoundingOption);
			
			BigDecimal actualConvRate = new BigDecimal(actualRate).setScale(exchnageRateDecimals, exRateRoundingOption);

			BigDecimal netTxnAmt = new BigDecimal(""+convSendAmount).setScale(sendAmtDecimals, sendAmtDecimals);

			BigDecimal bigDestinationAmt = new BigDecimal("0.00");
		
			bigDestinationAmt = netTxnAmt.multiply(netConvRate).setScale(destAmtDecimals, roundingOption);
			
			rateMap.put("actualConvRate", ""+actualConvRate);
			rateMap.put("netConvRate", ""+netConvRate);
			rateMap.put("recvAmount", ""+bigDestinationAmt);
			rateMap.put("rgTxnSpread", ""+rgTxnSpread);
			rateMap.put("grpTxnSpread", ""+grpTxnSpread);
			rateMap.put("totalSpread", ""+totalSpread);
			rateMap.put("spreadFlatPerFlag", ""+spreadFlatPerFlag);
		}
		
		return rateMap;
	}
	
	public static void main(String[] args) 
	{
		complianceStatusUpdateDeamon daemon = new complianceStatusUpdateDeamon();	
		daemon.processDeamon();
	}
	
	public void processDeamon()
	{
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");//",RG,ONECARD,YR,AR,RXM,";
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{	
					if("BT".equals((String)grpArr[i]) || "BPI".equals((String)grpArr[i]) || "SDD".equals((String)grpArr[i]) || "MBME".equals((String)grpArr[i]) || "MAPP".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						complianceStatusUpdateDeamon mgDeamon = new complianceStatusUpdateDeamon();
					
						mgDeamon.complianceStatusUpdate((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "ComplianceStatusUpdateDaemon.java", "ComplianceStatusUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}
