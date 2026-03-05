package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class TransfastRecvTxnStatusUpdateDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getTransfastRecvProcessTxnList(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append("SELECT						");
		query.append("TfPin,						");//0
		query.append("Status,						");//1
		query.append("StatusName,					");//2
		query.append("PaymentModeId,				");//3
		query.append("PaymentModeName,				");//4
		query.append("ReceiverCountryIsoCode,		");//5 
		query.append("credentialMode,				");//6
		query.append("accessRefNum,					");//7
		query.append("isPayInvoiced,				");//8
		query.append("isAComplaintRaised,			");//9
		query.append("isAddPayment,					");//10
		query.append("ReceiveCurrencyIsoCode,		");//11
		query.append("ReceiverCountryIsoCode,		");//12
		query.append("isAcknowledged,				");//13
		query.append("addpaymentStatus				");//14
		query.append(" FROM							");
		query.append("		transfastReceiveInvoiceTransactions	");
		query.append(" WHERE									");
		query.append("			Status NOT IN ('P','C')			");
		query.append("		AND	PaymentModeId in ('C','G')		");	
		query.append("		AND	(addpaymentStatus is not null OR addpaymentStatus!='') ");
		query.append("		AND	groupId = ?						");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "MCTxnStatusUpdateDaemon.java", "MCTxnStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public int updateAddPaymentResponse(ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult 				= -1;
	
		try
		{
			updQry.append(" UPDATE	transfastReceiveInvoiceTransactions SET	");
			updQry.append("			isAddPayment				= ? ,		");//2
			updQry.append("			accessRefNum				= ? ,		");//3
			updQry.append("			addpaymentStatus			= ? ,		");//4
			updQry.append("			updatedBy					= ? ,		");//5
			updQry.append("			updatedDate					= GETDATE()	");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND tfpin						= ? 		");//1
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnData.get(2));
			paramTypes.add(0);			
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(5));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);	
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in updateAddPaymentResponse"+updateResult, "MCTxnStatusUpdateDaemon.java", "MCTxnStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateAddPaymentResponse"+updateResult, "MCTxnStatusUpdateDaemon.java", "MCTxnStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		
		}
		finally
		{
			updQry     = null;
			params     = null;
			paramTypes = null;
		}
	
		return updateResult;
	}
	
	public int updateTransfastInvoiceStatus(String groupId,String tfpin,String recvCountryCode,String paymentMode)
	{
		com.api.remitGuru.component.util.TransFastIntegrations tfCnt= new com.api.remitGuru.component.util.TransFastIntegrations();
		int updResult=-1;
		ArrayList<String> exrateData = new ArrayList<String>();

		exrateData.add(groupId); //0	
		exrateData.add("-7");//1
		exrateData.add(tfpin);//2
		exrateData.add(recvCountryCode);//3
		exrateData.add(paymentMode);//4
				
		HashMap<String, String> resMap = new HashMap<String, String>();
			
		try
		{
			resMap = tfCnt.getInvoiceStatus(exrateData);
		}
		catch(Throwable t)
		{	
			Logger.log("ERROR  in calling getInvoiceStatus for ref no : " +tfpin, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
		}
				
		String statusName="",statusId="",outStatus="";
				
		if(null != resMap && resMap.size() > 0)
		{	
			statusName 	= 	resMap.get("StatusName") == null ? "" : resMap.get("StatusName");
			statusId 	=  	resMap.get("Status") == null ? "" : resMap.get("Status");
			outStatus 	=  	resMap.get("OutStatus") == null ? "" : resMap.get("OutStatus");
		}
			
		Logger.log("tfPin :"+tfpin+  " outStatus :"+outStatus , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId);
		
		if(!"".equals(statusName) || (!"".equals(outStatus) && !"UnknownStatus" .equalsIgnoreCase(outStatus)))
		{
			// update status responses in transfast transaction details
			com.api.remitGuru.web.controller.TransFastIntegrationsController transfCntrl = new com.api.remitGuru.web.controller.TransFastIntegrationsController();
			ArrayList txnUpData = new ArrayList<>();
			
			txnUpData.add(groupId);//0
			txnUpData.add("-7");//1
			txnUpData.add(tfpin);//2
			if(!"".equals(outStatus) && "NotPaid".equalsIgnoreCase(outStatus))
			{
				txnUpData.add("NP");//3
				txnUpData.add(outStatus);//4
			}
			else
			{
				txnUpData.add(statusId);//3
				txnUpData.add(statusName);//4
			}	
			txnUpData.add("-7");//5
			
			try
			{
				updResult = transfCntrl.updateTransfastRecvStatus(txnUpData);//tfcntrl.
			}
			catch(Throwable t)
			{	
				Logger.log("ERROR  in calling updateTransfastRecvStatus for tfpin : " + tfpin, "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("updateTransfastRecvStatus: "+tfpin+",updResult:"+updResult+",statusName-"+statusName+",outStatus-"+outStatus , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", null, Logger.INFO,groupId.toUpperCase());
		
			if("PAID".equalsIgnoreCase(statusName))
			{
				updResult=-1;
				
				ArrayList invoiceData = new ArrayList();
				
				invoiceData.add(groupId);
				invoiceData.add("-7");
				invoiceData.add(tfpin);
				invoiceData.add("Y");
				invoiceData.add("1234567");
				
				try
				{
					updResult = transfCntrl.updateIsPayInvoiced(invoiceData);
				}
				catch(Throwable t)
				{
					Logger.log("ERROR  in calling  updateIsPayInvoiced:"+tfpin , "TransfastRecvTxnProcDaemon.java", "TransfastRecvTxnProcDaemon", t, Logger.CRITICAL,groupId);
				}
				
				Logger.log("updateIsPayInvoiced" +tfpin+",updateResult:"+updResult, "MCRecvTxnStatusUpdateDaemon.jsp", "MCRecvTxnStatusUpdateDaemon", null, Logger.INFO,groupId);
			}
		
		}
		
		return updResult;
	}
	
	public void callProcessReceiveTransactions(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "MC_RECV_TXN_STATUS_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("MC_RECV_TXN_STATUS_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "MCTxnStatusUpdateDaemon.java", "MCTxnStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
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
		Logger.log("MC_RECV_TXN_STATUS_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "MCTxnStatusUpdateDaemon.java", "MCTxnStatusUpdateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			
			TransactionQueriesController txnQueryCntrl = new TransactionQueriesController();
			com.api.remitGuru.component.util.AccessApiIntegration apInt = new  com.api.remitGuru.component.util.AccessApiIntegration();
			com.api.remitGuru.component.util.TransFastIntegrations transInt = new  com.api.remitGuru.component.util.TransFastIntegrations();
			com.api.remitGuru.web.controller.TransFastIntegrationsController transfastCnt = new com.api.remitGuru.web.controller.TransFastIntegrationsController ();
			
			ArrayList txnData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				txnData  = getTransfastRecvProcessTxnList(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "MCTxnStatusUpdateDaemon.java", "MCTxnStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				Logger.log("TransactionStatusDetailsLists-size :"+txnData.size(), "MCTxnStatusUpdateDaemon.java", "MCTxnStatusUpdateDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String tfpin="",recvCountryCode="",transferMode="",tfStatusName="",tfStatus="",recvMode="";
					String credentialMode="",recvCurrencyCode="",isCompliantRaised="",isPayInvoiced="",aaRefNo="",aaStatus="";
					
					String [] temp		= (String [])txnData.get(x);
					try
					{
						tfpin				= temp[0] == null ? "" : temp[0];
						tfStatus			= temp[1] == null ? "" : temp[1];
						tfStatusName		= temp[2] == null ? "" : temp[2];
						recvCountryCode		= temp[5] == null ? "" : temp[5];
						transferMode		= temp[3] == null ? "" : temp[3].trim();
						credentialMode		= temp[6] == null ? "" : temp[6].trim();
						recvCurrencyCode	= temp[11] == null ? "" : temp[11].trim();
						isCompliantRaised	= temp[9] == null ? "" : temp[9].trim();
						isPayInvoiced		= temp[8] == null ? "" : temp[8].trim();
						aaRefNo				= temp[7] == null ? "" : temp[7].trim();
						aaStatus			= temp[14] == null ? "" : temp[14].trim();
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "MCRecvTxnStatusUpdateDaemon.java", "MCRecvTxnStatusUpdateDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+")txnRefNo :"+tfpin+" ,recvCountryCode- "+recvCountryCode+" ,tfStatus- "+tfStatus+" , aaStatus-"+aaStatus+",transferMode-"+transferMode+",credentialMode-"+credentialMode, "MCRecvTxnStatusUpdateDaemon.java", "MCRecvTxnStatusUpdateDaemon", null, Logger.INFO,groupId);	

					if(null !=transferMode && !"".equals(transferMode) )
					{
						if ("C".equalsIgnoreCase(transferMode))
						{
							recvMode="DC";
						}
						else if ("2".equalsIgnoreCase(transferMode))
						{
							recvMode="CP";
						}
						else if ("G".equalsIgnoreCase(transferMode))
						{
							recvMode="MW";
						}
					}
					
					if(null != aaStatus && !"".equalsIgnoreCase(aaStatus) && !"Y".equalsIgnoreCase(isCompliantRaised))
					{
						if("success".equalsIgnoreCase(aaStatus) && !"Y".equalsIgnoreCase(isPayInvoiced))
						{
							ArrayList putRequest = new ArrayList();
							HashMap<String, String> putResponse = new HashMap<>();
							
							putRequest.add(groupId);			//0	
							putRequest.add("-7");				//1
							putRequest.add(tfpin);				//2
							putRequest.add(recvCountryCode);	//3 
							putRequest.add(recvCurrencyCode);	//4 
							putRequest.add(recvMode);			//5
							putRequest.add(credentialMode);		//6
							
							try
							{
								putResponse = transInt.putPayInvoiceIntegration(putRequest);
							}
							catch(Throwable t)
							{
								Logger.log("ERROR  in calling  putPayInvoiceIntegration API "+tfpin+""+putResponse , "MCRecvTxnStatusUpdateDaemon.java", "MCRecvTxnStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}

							Logger.log("processTransaction - putPayInvoiceIntegration Res "+tfpin+",putResponse:"+putResponse , "MCRecvTxnStatusUpdateDaemon.java", "MCRecvTxnStatusUpdateDaemon", null, Logger.INFO,groupId);

							int statusUpdated=-1;
							
							try
							{
								statusUpdated = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
							}
							catch(Throwable t)
							{
								Logger.log("PAY-updateTransfastInvoiceStatus" +tfpin+"-"+ statusUpdated, "MCRecvTxnStatusUpdateDaemon.jsp", "MCRecvTxnStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
						
							Logger.log("processTransaction - updateTransfastInvoiceStatus:" +tfpin+",updateStatus:"+ statusUpdated, "MCRecvTxnStatusUpdateDaemon.jsp", "MCRecvTxnStatusUpdateDaemon", null, Logger.INFO,groupId);
						}
						else if ("fail".equalsIgnoreCase(aaStatus) || "rejected".equalsIgnoreCase(aaStatus))
						{
							ArrayList<String> tpData = new ArrayList<String>();
							HashMap<String, String> rateResponse = new HashMap<>();
							
							tpData.add(groupId);
							tpData.add("-7");
							tpData.add(tfpin);
							tpData.add("Transaction Failed  or rejected");
							tpData.add("ER080");
							tpData.add("RECV");
							tpData.add("");
							tpData.add(recvCountryCode);
							tpData.add(credentialMode);
							
							try
							{
								rateResponse = transInt.customercareComplaintsIntegration(tpData);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling customercareComplaintsIntegration " , "MCRecvTxnStatusUpdateDaemon.java", "MCRecvTxnStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
							}
							
							Logger.log("REJECT- Update is complaint flag" +tfpin+":"+ rateResponse, "MCRecvTxnStatusUpdateDaemon.jsp", "MCRecvTxnStatusUpdateDaemon", null, Logger.INFO,groupId);
							
							if (null !=  rateResponse &&  rateResponse.size()>0)
							{
								int updatePayInvoice=-1;
								
								ArrayList invoiceData = new ArrayList();
								invoiceData.add(groupId);
								invoiceData.add("-7");
								invoiceData.add(tfpin);
								invoiceData.add("Y");
								invoiceData.add("ER080");
								invoiceData.add("1234567");
								
								try
								{
									updatePayInvoice = transfastCnt.updateIsComplaintRaised(invoiceData);
								}
								catch(Throwable t)
								{
									Logger.log("ERROR  in calling updateIsComplaintRaised " , "MCRecvTxnStatusUpdateDaemon.java", "MCRecvTxnStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("REJECT- Update is complaint flag" +tfpin+":"+ updatePayInvoice, "MCRecvTxnStatusUpdateDaemon.jsp", "MCRecvTxnStatusUpdateDaemon", null, Logger.INFO,groupId);
								
								int updateStatus=-1;
								
								try
								{
									updateStatus = updateTransfastInvoiceStatus(groupId,tfpin,recvCountryCode,credentialMode);
								}
								catch(Throwable t)
								{
									Logger.log("REJECT-updateTransfastInvoiceStatus" + tfpin, "transfastProcessReceiveTransactionAction.jsp", "transfastProcessReceiveTransactionAction", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("REJECT-updateTransfastInvoiceStatus" +tfpin+":"+ updateStatus, "transfastProcessReceiveTransactionAction.jsp", "transfastProcessReceiveTransactionAction", null, Logger.INFO,groupId);
							}
						}
						else
						{
							Logger.log("aaStatus:" +tfpin+"-"+ aaStatus, "transfastProcessReceiveTransactionAction.jsp", "transfastProcessReceiveTransactionAction", null, Logger.INFO,groupId);
						}
					}
				}
			}	
		}
		else
		{
			Logger.log("TransfastStatusUPdate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "MCRecvTxnStatusUpdateDaemon.java", "MCRecvTxnStatusUpdateDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "MCRecvTxnStatusUpdateDaemon.java", "MCRecvTxnStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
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
		TransfastRecvTxnStatusUpdateDaemon daemon = new TransfastRecvTxnStatusUpdateDaemon();	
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
					if("BT".equals((String)grpArr[i]) || "FOL".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "MCRecvTxnStatusUpdateDaemon.java", "MCRecvTxnStatusUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						TransfastRecvTxnStatusUpdateDaemon mgDeamon = new TransfastRecvTxnStatusUpdateDaemon();
					
						mgDeamon.callProcessReceiveTransactions((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "MCRecvTxnStatusUpdateDaemon.java", "MCRecvTxnStatusUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}
