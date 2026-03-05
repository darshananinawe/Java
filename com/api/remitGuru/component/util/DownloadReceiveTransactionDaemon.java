package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCountryCurrencyController;

public class DownloadReceiveTransactionDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");

	public ArrayList getActiveReceivingCountryModeofPayment(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		
		query.append(" SELECT						");
		query.append("		countrycode,			");//0
		query.append("		paymentMode,			");//1
		query.append("		currnecyCode			");//2
		query.append(" FROM							");
		query.append("		TransfastCountryMapTransType		");
		query.append(" WHERE									");
		query.append("			groupid =	?					");
		query.append("		AND	isactive= 'Y'					");
		query.append("		AND	transferType='RECV'				");
		query.append("		AND	paymentMode in ('G','C','C2')		");
		
		params.add((String)txnData.get(0));
		paramTypes.add(0);
	
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in TransfastCountryMapTransType", "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public void downloadReceiveTransaction(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "DOWNLOAD_RECEIVE_TRANSACTION");
		}
		catch(Exception e)
		{
			Logger.log("DOWNLOAD_RECEIVE_TRANSACTION >> Exception in checking Daemon Status groupId : "+groupId, "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("DOWNLOAD_RECEIVE_TRANSACTION >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			GroupCountryCurrencyController cntCntrl = new GroupCountryCurrencyController();
			TransFastIntegrations tpIntegrations = new TransFastIntegrations();
			
			
			ArrayList recvCountryData = new ArrayList();
			ArrayList userData = new ArrayList();
			
			userData.add(groupId);
			
			//get Active Receive Country and Mode of Payments
			try
			{
				recvCountryData  = getActiveReceivingCountryModeofPayment(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getActiveReceivingCountryModeofPayment  : ", "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(recvCountryData != null &&  recvCountryData.size() > 0)
			{
				Logger.log("getActiveReceivingCountryModeofPayment-size :"+recvCountryData.size(), "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < recvCountryData.size(); x++)
				{	
					String recvCountryCode="", modeOfPayment="";
					
					String [] temp		= (String [])recvCountryData.get(x);
					try
					{
						recvCountryCode			= temp[0] == null ? "" : temp[0].trim();
						modeOfPayment			= temp[1] == null ? "" : temp[1].trim();
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading TransactionStatusDetailsLists Records: ", "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+")recvCountryCode :"+recvCountryCode+  " modeOfPayment :"+modeOfPayment, "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", null, Logger.INFO,groupId);	
					
					//Download Receive Transactions 
					
					int updResult=-1;
					
					String  invoice ="",noOfDownloadedTransactions="0",noOfRemainingTransactions="0";
					
					String includeDownloadedInvoices = EnvProperties.getPropertyValue("TRANSFAST_INCLUDE_DOWNLOADED_TXN") == null ? "True" : EnvProperties.getPropertyValue("TRANSFAST_INCLUDE_DOWNLOADED_TXN");
					
					String invoicesDownloadLimit = EnvProperties.getPropertyValue("TRANSFAST_INCLUDE_DOWNLOADED_LIMIT") == null ? "50" : EnvProperties.getPropertyValue("TRANSFAST_INCLUDE_DOWNLOADED_LIMIT");
					
					ArrayList<String> tpData = new ArrayList<String>();
					
					HashMap<String, String> rateResponse = new HashMap<>();
					
					tpData.add(groupId);
					tpData.add("-7");
					if("C2".equalsIgnoreCase(modeOfPayment))
					{
						tpData.add("C");//mode of payment
					}
					else
					{
						tpData.add(modeOfPayment);//mode of payment
					}
					tpData.add("");//3 asExcelFile
					tpData.add(includeDownloadedInvoices);//4 includeDownloadedInvoices
					tpData.add(invoicesDownloadLimit);//5 invoicesDownloadLimit
					tpData.add(recvCountryCode);//6 recvCountryCode
					tpData.add(modeOfPayment);//7 modeOfPayment
					
					
					if("DTBK".equalsIgnoreCase(groupId))
					{
						try
						{
							rateResponse = tpIntegrations.downloadedInvoicesV1(tpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling downloadedInvoices " , "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", t, Logger.CRITICAL,groupId);
						}
					}
					else
					{
						try
						{
							rateResponse = tpIntegrations.downloadedInvoices(tpData);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling downloadedInvoices " , "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", t, Logger.CRITICAL,groupId);
						}
					}
					
					Logger.log("Daemon-downloadedInvoices Response : "+rateResponse, "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", null, Logger.INFO,groupId);
					
					if(null != rateResponse && rateResponse.size() > 0)
					{
						invoice 					= rateResponse.get("Invoices") == null ? "" :  rateResponse.get("Invoices");
						noOfDownloadedTransactions	= rateResponse.get("NoOfDownloadedTransactions") == null ? "0" : rateResponse.get("NoOfDownloadedTransactions");
						noOfRemainingTransactions	= rateResponse.get("NoOfRemainingTransactions") == null ? "0" :  rateResponse.get("NoOfRemainingTransactions");
					}
					Logger.log("Daemon Response - noOfRemainingTransactions :"+noOfRemainingTransactions+",noOfDownloadedTransactions:"+noOfDownloadedTransactions, "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", null, Logger.INFO,groupId);
					
					//if txn not receievd in response then additional check
					if ("DTBK".equalsIgnoreCase(groupId))
					{
						if ("".equalsIgnoreCase(invoice))
						{
							rateResponse = new HashMap<>();
							
							try
							{
								rateResponse = tpIntegrations.downloadedInvoicesGetService(tpData);
							}
							catch(Throwable t)
							{	
								Logger.log("ERROR  in calling downloadedInvoicesGetService " , "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", t, Logger.CRITICAL,groupId);
							}
							
							if(null != rateResponse && rateResponse.size() > 0)
							{
								invoice 					= rateResponse.get("Invoices") == null ? "" :  rateResponse.get("Invoices");
								noOfDownloadedTransactions	= rateResponse.get("NoOfDownloadedTransactions") == null ? "0" : rateResponse.get("NoOfDownloadedTransactions");
								noOfRemainingTransactions	= rateResponse.get("NoOfRemainingTransactions") == null ? "0" :  rateResponse.get("NoOfRemainingTransactions");
							}
							Logger.log("downloadedInvoicesGetService Response - noOfRemainingTransactions :"+noOfRemainingTransactions+",noOfDownloadedTransactions:"+noOfDownloadedTransactions, "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", null, Logger.INFO,groupId);
						}
					}
					
					//update Txns In MainTable
					if (null !=invoice && !"".equalsIgnoreCase(invoice))
					{
						try
						{
							updResult = tpIntegrations.updateTransfastReceiveInvoice(groupId,invoice,modeOfPayment);
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling updateTransfastReceiveInvoice " , "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", t, Logger.CRITICAL,groupId);
						}
					}
					Logger.log("Daemon- updateTransfastReceiveInvoice : "+updResult, "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", null, Logger.INFO,groupId);

					//Download remaining Txns
					if (Integer.parseInt(noOfRemainingTransactions)>0)
					{
						downloadReceiveTransaction(groupId);
					}
				}
			}
			else
			{
				Logger.log("getActiveReceivingCountryModeofPayment-size : Records Not Found"+recvCountryData.size(), "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", null, Logger.INFO,groupId);	
			}
		}
		else
		{
			Logger.log("downloadRecvTxnDaemon Daemon not Active:" + daemonStatus+": Payment Daemon Active :" + daemonIsActive,  "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", null, Logger.INFO, groupId);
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "downloadRecvTxnDaemon.java", "downloadRecvTxnDaemon", t, Logger.CRITICAL, groupId);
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
		DownloadReceiveTransactionDaemon daemon = new DownloadReceiveTransactionDaemon();
		daemon.processDaemon();
	}

	public void processDaemon()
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
					//if("BT".equals(((String)grpArr[i])) || "BPI".equals(((String)grpArr[i])))
					if("FOL".equals(((String)grpArr[i]))|| "DTBK".equals(((String)grpArr[i])))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "downloadRecvTxnDaemon.java","downloadRecvTxnDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						DownloadReceiveTransactionDaemon downRevTxn = new DownloadReceiveTransactionDaemon();
					
						downRevTxn.downloadReceiveTransaction((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "downloadRecvTxnDaemon.java","downloadRecvTxnDaemon", t, Logger.CRITICAL);
		}
	}
}

