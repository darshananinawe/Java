package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.TransFastIntegrationsController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class complianceReleaseTxnDeamon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	String logname="ComplianceReleaseTxnDeamon";
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getComplianceClearTransactions(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT								");
		query.append("		a.txnRefNo,						");//0
		query.append("		b.tfPin,						");//1
		query.append("		a.rgtn,							");//2
		query.append("		a.PROCESSINGPARTNER,			");//3
		query.append("		a.sendUserId,					");//4
		query.append("		a.sendModeCode,					");//5
		query.append("		a.programCode,					");//6
		query.append("		a.sendCountryCode,				");//7
		query.append("		a.sendCurrencyCode,				");//8
		query.append("		a.recvCountryCode,				");//9
		query.append("		a.recvCurrencyCode,				");//10
		query.append("		a.receiveModeCode,				");//11
		query.append("		a.convSendAmount,				");//12
		query.append("		a.recvNickName	,				");//13
		query.append("		a.paymentDetails,				");//14
		query.append("		b.paymentStatus,				");//15
		query.append("		b.isreleased					");//16
		query.append(" FROM									");
		query.append("		Transactions a	,				");
		query.append("		TransfastTransactionDetails b, 		");
		query.append("		TransactionStatusDetails d			");
		query.append(" WHERE									");
		query.append("			a.rgtn = d.rgtn					");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND d.statusCode= '152'				");
		query.append("		AND d.recordStatus = 'A'			");
		query.append("		AND a.isComplianceApp = 'Y' 		");
		query.append("		AND a.rgtn= b.rgtn 					");
		query.append("		AND d.rgtn= b.rgtn 					");
		query.append("		AND a.sendGroupId= b.groupid 		");
		query.append("		AND a.sendUserId= b.userId 			");
		
		
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "complianceReleaseTxnDeamon.java", logname, t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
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
			Logger.log("COMPLIANCE_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "complianceReleaseTxnDeamon.java", logname, e, Logger.CRITICAL, groupId);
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
		Logger.log("COMPLIANCE_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "complianceReleaseTxnDeamon.java", logname, null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			TransFastIntegrations tfIntegrations = new TransFastIntegrations();
			TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();

			
			String rgtn = "", statusCode = "",strUserId = "",txnRefNo="", txnSendModeCode="", txnProgramCode="";
			String processingPartner="",ProcPartnerTxn="",recvNickName="";
			String sendCountryCode="",sendCurrencyCode="",recvCountryCode="",recvCurrencyCode="",recvModeCode="";
			String paymentStatus="",isreleased="";
			
			ArrayList compalinceData 	= new ArrayList();
			ArrayList userData 	= new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				compalinceData  = getComplianceClearTransactions(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getComplianceClearTransactions  : ", "complianceReleaseTxnDeamon.java", logname, t, Logger.CRITICAL,groupId);
			}
			
			if(compalinceData != null &&  compalinceData.size() > 0)
			{
				
				Logger.log("GetComplianceClearTransactions-size :"+compalinceData.size(), "complianceReleaseTxnDeamon.java", logname, null, Logger.INFO,groupId);	

				for(int x = 0; x < compalinceData.size(); x++)
				{	
					String [] temp		= (String [])compalinceData.get(x);
					
					try
					{
						txnRefNo			= temp[0] == null ? "" : temp[0];
						ProcPartnerTxn		= temp[1] == null ? "" : temp[1];
						rgtn				= temp[2] == null ? "" : temp[2];
						processingPartner	= temp[3] == null ? "" : temp[3];
						strUserId			= temp[4] == null ? "" : temp[4];
						txnSendModeCode		= temp[5] == null ? "" : temp[5];
						txnProgramCode		= temp[6] == null ? "" : temp[6];
						sendCountryCode		= temp[7] == null ? "" : temp[7];
						sendCurrencyCode	= temp[8] == null ? "" : temp[8];
						recvCountryCode 	= temp[9] == null ? "" : temp[9];
						recvCurrencyCode 	= temp[10] == null ? "" : temp[10];
						recvModeCode 		= temp[11] == null ? "" : temp[11];
						recvNickName		= temp[13] == null ? "" : temp[13];
						paymentStatus		= temp[15] == null ? "" : temp[15];
						isreleased			= temp[16] == null ? "" : temp[16];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "complianceReleaseTxnDeamon.java", logname, t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+") rgtn :"+rgtn+" ProcPartnerTxn :"+ProcPartnerTxn+",processingPartner"+processingPartner+" isreleased :"+isreleased, "complianceReleaseTxnDeamon.java", logname, null, Logger.INFO,groupId);	

					if((null==isreleased || "".equals(isreleased)))
					{
						if("MASTERCARD".equalsIgnoreCase(processingPartner))
						{
							String  tfPIN = ProcPartnerTxn;
															
							Logger.log("TFPIN :"+tfPIN, "complianceReleaseTxnDeamon.java", logname, null, Logger.INFO, groupId);

							if(null != tfPIN && !"".equalsIgnoreCase(tfPIN) && !"Y".equalsIgnoreCase(isreleased))
							{
								int updResult = -1;
								String releaseResp = "";
								try
								{
									releaseResp = tfIntegrations.releaseTransactionIntegration(groupId,strUserId,tfPIN);
								}
								catch(Throwable t)
								{	
									Logger.log("ERROR  in calling releaseTransactionIntegration for ref no : " + rgtn, "ComplianceStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
								}

								Logger.log("transfast release result :  tfPIN :"+tfPIN +" releaseResp :"+releaseResp , "ComplianceStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);
								
								if("SUCCESS".equals(releaseResp))
								{
									ArrayList txnData = new ArrayList<>();
									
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
										Logger.log("ERROR  in calling updateTransfastTransactionDetails for ref no : " + rgtn, "ComplianceStatusUpdateDaemon.java", logname, t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("isreleased flag updated : "+updResult , "ComplianceStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);
								
									if (updResult>0)
									{

										ArrayList txnrelData = new ArrayList<>();
										
										updResult = -1;
										
										txnrelData.add(groupId);
										txnrelData.add(strUserId);
										txnrelData.add(rgtn);
										txnrelData.add(tfPIN);
										txnrelData.add("Y");
										txnrelData.add("-7");
										
										try
										{
											updResult = tfcntrl.updateTransfastTransactionDetails(txnrelData);
										}
										catch(Throwable t)
										{	
											Logger.log("ERROR  in calling updateTransfastTransactionDetails for ref no : " + txnRefNo, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
										}
										
										Logger.log("release : updateTransfastTransactionDetails : updResult :"+updResult , "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
										
										if(updResult > 0)
										{
											
											ArrayList<String[]> rgtnData = new ArrayList<String[]>();
											try
											{
												rgtnData  = txnQueryCntrl.getTransactionDtl(groupId, strUserId, rgtn); //txnQueryCntrl. //loginId
											}
											catch(Throwable t)
											{	
												Logger.log("ERROR: Could Not Get Records By getTransactionDtl() for decRgtn : " + rgtn, "TransfastStatusUpdateDaemon.java", "TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
											
											String roleId = "", sendAmount = "", convRate = "", convSendAmount = "",sendModeCode = "",programCode = "",amtPayable= "";
											
											if(rgtnData != null && rgtnData.size() > 0)
											{
												String [] temp1	= (String [])rgtnData.get(0);			
												
												roleId 				= temp1[59] == null ? "" : temp1[59];
												sendCountryCode 	= temp1[5] == null ? "" : temp1[5];
												sendCurrencyCode 	= temp1[6] == null ? "" : temp1[6];
												recvCountryCode 	= temp1[24] == null ? "" : temp1[24];
												recvCurrencyCode 	= temp1[25] == null ? "" : temp1[25];
												sendAmount 			= temp1[7] == null ? "" : temp1[7];
												convSendAmount		= temp1[87] == null ? "" : temp1[87];
												convRate			= temp1[57] == null ? "" : temp1[57]; //temp[65] == null ? "" : temp[65];
												sendModeCode 		= temp1[8] == null ? "" : temp1[8];
												programCode			= temp1[26] == null ? "" : temp1[26];
												amtPayable 			= temp1[67] == null ? "" : temp1[67];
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
											transactionData.add(recvCountryCode);//7
											transactionData.add(recvCurrencyCode);//8
											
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
											
											int result1	= -1;
											
											try
											{
												result1  = txnQueryCntrl.updateSenderTransactionDetails(transactionData);
											}
											catch(Throwable t)
											{	
												Logger.log( "4003 Error in updateSenderTransactionDetails()  ", "TransfastStatusUpdateDaemon.java","TransfastStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
											}
									
											Logger.log( "updateSenderTransactionDetails result :  " + result1, "TransfastStatusUpdateDaemon.java","TransfastStatusUpdateDaemon", null, Logger.INFO,groupId);
										}
									}
								}
								else
								{
									Logger.log("failed to release Transfast Transaction for ref no  : "+ rgtn, "ComplianceStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId.toUpperCase());
								}
							}
						}
					}
					else
					{
						Logger.log(" Txn already realeased " + rgtn, "ComplianceStatusUpdateDaemon.java", logname, null, Logger.INFO,groupId);
					}
				}
			}	
		}
		else
		{
			Logger.log("COMPLIANCE_DAEMON Daemon Status :" + daemonStatus+": COMPLIANCE_DAEMON Active :" + daemonIsActive,  "ComplianceStatusUpdateDaemon.java", logname, null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "ComplianceStatusUpdateDaemon.java", logname, t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public static void main(String[] args) 
	{
		complianceReleaseTxnDeamon daemon = new complianceReleaseTxnDeamon();	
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
					if("DTBT".equals((String)grpArr[i]) || "DTBU".equals((String)grpArr[i]) || "DTBK".equals((String)grpArr[i])  || "BCP".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "ComplianceStatusUpdateDaemon.java", logname, null, Logger.INFO,((String)grpArr[i]));
					
						complianceReleaseTxnDeamon mgDeamon = new complianceReleaseTxnDeamon();
					
						mgDeamon.complianceStatusUpdate((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "ComplianceStatusUpdateDaemon.java", logname, t, Logger.CRITICAL);
		}
	}
}
