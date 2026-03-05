package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class AccessAfricaStatusUpdateDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getTransfastRecvProcessTxnList(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT						");
		query.append("TfPin 						,");//0
		query.append("AgentBranchId 				,");
		query.append("Status	 					,");
		query.append("StatusName					,");
		query.append("TransactionDate				,");
		query.append("ReceiveCurrencyIsoCode 		,");//5
		query.append("ReceiveAmount					,");
		query.append("SendAmount 					,");
		query.append("PayoutBranchId 				,");
		query.append("ExchangeRate 					,");
		query.append("PaymentModeId 				,");//10
		query.append("PaymentModeName				,");	 
		query.append("AccountNumber 				,");
		query.append("BankName  					,");
		query.append("BankBranch 					,");
		query.append("SenderFullName				,");//15
		query.append("SenderId 						,");
		query.append("SenderIDNumber 				,");
		query.append("SenderIDType	 				,");
		query.append("SenderAddress 				,");
		query.append("SenderIDDateExpiry 			,");//20
		query.append("SenderDateofBirth 			,");
		query.append("SenderCityId 					,");
		query.append("SenderCityName				,"); 
		query.append("SenderStateId 				,");
		query.append("SenderStateName 				,");//25
		query.append("SenderCountryIsoCode			,"); 
		query.append("SenderCountryName 			,");
		query.append("SenderPhoneMobile 			,");
		query.append("ReceiverFullName 				,");
		query.append("ReceiverCountryIsoCode		,");//30 
		query.append("ReceiverCountryName 			,");
		query.append("ReceiverStateId 				,");
		query.append("ReceiverStateName 			,");
		query.append("ReceiverCityId 				,");
		query.append("ReceiverCityName				,");//35
		query.append("ReceiverAddress				,");
		query.append("ReceiverPhoneMobile 			,");
		query.append("ReceiverPhoneHome	 			,");
		query.append("PurposeOfRemittanceId 		,");
		query.append("PurposeOfRemittanceDesc 		,");//40
		query.append("SourceOfFunds, 				");
		query.append("accessRefNum ,				"); //42
		query.append("credentialMode 				"); //43
		query.append(" FROM							");
		query.append("		transfastReceiveInvoiceTransactions	");
		query.append(" WHERE									");
		query.append("			PaymentModeId in ('C','G')		");
		query.append("		AND	(addpaymentStatus='approved' OR addpaymentStatus='draft')	");
		query.append("		AND	(accessRefNum is not null OR accessRefNum!='') 				");
		query.append("		AND	groupId = ?						");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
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
			updQry.append("			addpaymentStatus			= ? ,		");//3
			updQry.append("			updatedBy					= ? ,		");//4
			updQry.append("			updatedDate					= GETDATE()	");
			updQry.append(" WHERE	groupId						= ? 		");//0
			updQry.append("     AND tfpin						= ? 		");//1
			updQry.append("     AND accessRefNum				= ? 		");//2
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
						
			params.add((String)txnData.get(3));
			paramTypes.add(0);
			params.add((String)txnData.get(4));
			paramTypes.add(0);
			params.add((String)txnData.get(0));
			paramTypes.add(0);	
			params.add((String)txnData.get(1));
			paramTypes.add(0);
			params.add((String)txnData.get(2));
			paramTypes.add(0);
			
			try 
			{
				updateResult = repository.executeQuery(updQry, params, paramTypes,(String)txnData.get(0));
			}
			catch (Throwable t) 
			{
				updateResult = -1;
				Logger.log("Error in updateAddPaymentResponse"+updateResult, "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
			}				
			
		}	
		catch(Throwable t)
		{
			updateResult = -2;
			Logger.log("Error in updateAddPaymentResponse"+updateResult, "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		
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
			Logger.log("ERROR  in calling getInvoiceStatus for ref no : " +tfpin, "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
		}
				
		String statusName="",statusId="",outStatus="";
				
		if(null != resMap && resMap.size() > 0)
		{	
			statusName 	= 	resMap.get("StatusName") == null ? "" : resMap.get("StatusName");
			statusId 	=  	resMap.get("Status") == null ? "" : resMap.get("Status");
			outStatus 	=  	resMap.get("OutStatus") == null ? "" : resMap.get("OutStatus");
		}
			
		Logger.log("tfPin :"+tfpin+  " outStatus :"+outStatus , "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO,groupId);
		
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
				Logger.log("ERROR  in calling updateTransfastRecvStatus for tfpin : " + tfpin, "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			Logger.log("updateTransfastRecvStatus: "+tfpin+",updResult:"+updResult+",statusName-"+statusName+",outStatus-"+outStatus , "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO,groupId.toUpperCase());
		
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
					Logger.log("ERROR  in calling  updateIsPayInvoiced:"+tfpin , "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
				}
				
				Logger.log("updateIsPayInvoiced" +tfpin+",updateResult:"+updResult, "AATxnStatusUpdateDaemon.jsp", "AATxnStatusUpdateDaemon", null, Logger.INFO,groupId);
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
			daemonResult = checkDaemonStatus(groupId, "AA_TXN_STATUS_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("AA_TXN_STATUS_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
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
		Logger.log("AA_TXN_STATUS_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			//TransFastIntegrationsController tfcntrl = new TransFastIntegrationsController();
			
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
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				Logger.log("TransactionStatusDetailsLists-size :"+txnData.size(), "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++)
				{	
					String tfpin="",recvCountryCode="",recvCurrencyCode="",recvName="",recvMode="",transferMode="";
					String sendCountryCode="";
					String aaRefNo="",credentialMode="";
					
					AccessApiIntegration tFIntegrations=  new AccessApiIntegration();
					HashMap<String,String> respResult =new HashMap<String,String>();
					ArrayList addPaymentReq =new ArrayList();
					
					String [] temp		= (String [])txnData.get(x);
					try
					{
						tfpin				= temp[0] == null ? "" : temp[0];
						aaRefNo				= temp[42] == null ? "" : temp[42];
						recvCountryCode		= temp[30] == null ? "" : temp[30];
						recvCurrencyCode	= temp[5] == null ? "" : temp[5];
						recvName			= temp[29] == null ? "" : temp[29];
						transferMode		= temp[10] == null ? "" : temp[10].trim();
						sendCountryCode		= temp[26] == null ? "" : temp[26];
						credentialMode		= temp[43] == null ? "" : temp[43];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+")txnRefNo :"+tfpin+","+recvCountryCode+","+recvCurrencyCode+","+recvName+","+transferMode+","+aaRefNo, "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO,groupId);	

					if (null !=aaRefNo && !"".equalsIgnoreCase(aaRefNo))
					{
						int statusUpdated =-1;
						String aaStatusApiRes="",aaTxnStatus="",aaTxnRefNo="";
						addPaymentReq.add(groupId);
						addPaymentReq.add("-7");
						addPaymentReq.add(tfpin);
						addPaymentReq.add(aaRefNo);			
						
						try
						{
							respResult = tFIntegrations.AccessTransactionStatusIntegration(addPaymentReq);
						}
						catch(Exception e)
						{
							Logger.log("Integration AccessAddPayment for tfpin failed : "+tfpin,  "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
						}
						
						Logger.log("AccessTransactionStatusIntegration Response "+tfpin+",addpaymentResponse:"+respResult , "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO,groupId);
				 	
						if(null != respResult && respResult.size() > 0)
						{
							aaStatusApiRes  	= respResult.get("successFlag") == null ? "" : respResult.get("successFlag");
							aaTxnStatus 	  	= respResult.get("txnStatus") == null ? "" : respResult.get("txnStatus");
						}
						else
						{
							Logger.log("AccessTransactionStatusIntegration Response Blank "+tfpin+",AccessTransactionStatusIntegration:"+respResult , "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO,groupId);
						}
						
						Logger.log("AccessTransactionStatusIntegration:tfpin-"+tfpin+",successFlag-"+aaStatusApiRes+",aaTxnStatus-"+aaTxnStatus, "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO,groupId);
					
						if(null!=aaTxnStatus && !"".equalsIgnoreCase(aaTxnStatus))
						{
							int updateStatus=-1;
							ArrayList addPayment = new ArrayList();
							
							addPayment.add(groupId);		//0
							addPayment.add(tfpin);			//1
							addPayment.add(aaRefNo);		//2
							addPayment.add(aaTxnStatus);	//3
							addPayment.add("-7");			//4 updatedBy
								
							try
							{
								updateStatus = updateAddPaymentResponse(addPayment);
							}
							catch(Exception e)
							{
								Logger.log("accessAddPaymentMethod- update AA Status Failed : "+tfpin,  "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", e, Logger.CRITICAL, groupId);
							}
							
							Logger.log("update AA Status Result : "+updateStatus+",accTxnStatus-"+aaTxnStatus+",aaRefNo-"+aaRefNo,  "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO, groupId);
						}
						else
						{
							Logger.log("AccessTransactionStatusIntegration: Status Blank-", "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO,groupId);
						}
					}
					else
					{
						Logger.log("AA Ref No Blank ",  "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO, groupId);
					}
				}
			}	
			else
			{
				Logger.log("No Records Found to update Status ",  "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO, groupId);
			}
		}
		else
		{
			Logger.log("TransfastStatusUPdate Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", t, Logger.CRITICAL, groupId);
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
		AccessAfricaStatusUpdateDaemon daemon = new AccessAfricaStatusUpdateDaemon();	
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
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						AccessAfricaStatusUpdateDaemon mgDeamon = new AccessAfricaStatusUpdateDaemon();
					
						mgDeamon.callProcessReceiveTransactions((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "AATxnStatusUpdateDaemon.java", "AATxnStatusUpdateDaemon", t, Logger.CRITICAL);
		}
	}
}
