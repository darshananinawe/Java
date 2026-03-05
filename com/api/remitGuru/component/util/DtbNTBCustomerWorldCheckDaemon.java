package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.webapi.service.Transactions;


public class DtbNTBCustomerWorldCheckDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getIFTClearTransactions(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT								");
		query.append("		a.txnRefNo,						");//0
		query.append("		b.tfPin,						");//1
		query.append("		a.rgtn,							");//2
		query.append("		d.amtArrived,					");//3
		query.append("		d.amtArrivedDate,				");//4
		query.append("		a.sendUserId,					");//5
		query.append("		b.paymentStatus,				");//6
		query.append("		b.isreleased					");//7
		query.append(" FROM									");
		query.append("		Transactions a,					");
		query.append("		TransfastTransactionDetails b,	");
		query.append("		TransactionStatusDetails d,			");
		query.append("		usermaster e						");
		query.append(" WHERE									");
		query.append("			a.rgtn = d.rgtn					");
		query.append("		AND	a.rgtn = b.rgtn					");
		query.append("		AND	d.rgtn = b.rgtn					");
		query.append("		AND	a.sendUserId = b.userid			");
		query.append("		AND	a.sendgroupId = b.groupid		");
		query.append("		AND	a.sendUserId = e.userid			");
		query.append("		AND	a.sendgroupId = e.groupId		");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND d.statusCode= '151'				");
		query.append("		AND d.recordStatus = 'A'			");
		query.append("		AND e.isMigCustomer = 'N' 			");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatusDetailsLists", "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList checkWorldCheckCalled(ArrayList txnData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
	
		query.append(" SELECT								");
		query.append("		rgtn							");//0
		query.append(" FROM									");
		query.append("		worldCheckTransactionDetails 	");
		query.append(" WHERE									");
		query.append("		groupid = ?							");
		query.append("		AND userId = ?						");
		query.append("		AND rgtn = ? 						");
	
		params.add((String)txnData.get(0));
		paramTypes.add(0);
		params.add((String)txnData.get(1));
		paramTypes.add(0);
		params.add((String)txnData.get(2));
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkWorldCheckCalled", "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", t, Logger.CRITICAL, (String)txnData.get(0));
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		return result;
	}
		
	public void callNTBWorldCheck(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "NTB_WORLDCHECK_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("NTB_WORLDCHECK_DAEMON () >> Exception in checking Daemon Status groupId : "+groupId,  "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", e, Logger.CRITICAL, groupId);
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
		Logger.log("NTB_WORLDCHECK_DAEMON Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			Transactions txnObj= new Transactions();

			
			String rgtn = "", strUserId = "",txnRefNo="",amtArrived="",tfPIN=""; 
			String paymentStatus="",isreleased="";
			
			ArrayList getIFTTxnData 	= new ArrayList();
			ArrayList userData 	= new ArrayList();
			
			userData.add(groupId);
			
			try
			{
				getIFTTxnData  = getIFTClearTransactions(userData);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getIFTClearTransactions  : ", "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(getIFTTxnData != null &&  getIFTTxnData.size() > 0)
			{
				Logger.log("getIFTClearTransactions -size :"+getIFTTxnData.size(), "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", null, Logger.INFO,groupId);	

				for(int x = 0; x < getIFTTxnData.size(); x++)
				{	
					String [] temp		= (String [])getIFTTxnData.get(x);

					try
					{
						txnRefNo			= temp[0] == null ? "" : temp[0];
						tfPIN				= temp[1] == null ? "" : temp[1];
						rgtn				= temp[2] == null ? "" : temp[2];
						amtArrived			= temp[3] == null ? "" : temp[3];
						strUserId			= temp[5] == null ? "" : temp[5];
						paymentStatus		= temp[6] == null ? "" : temp[6];
						isreleased			= temp[7] == null ? "" : temp[7];
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: error in reading getIFTClearTransactions Records: ", "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", t, Logger.CRITICAL);
					}
					
					Logger.log("Record:("+x+") rgtn :"+rgtn+" ProcPartnerTxn :"+tfPIN+",amtArrived"+amtArrived+" isreleased :"+isreleased, "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", null, Logger.INFO,groupId);	

					// check world check called ?
					ArrayList reqData 	= new ArrayList();
					ArrayList resData 	= new ArrayList();
					
					reqData.add(groupId);
					reqData.add(strUserId);
					reqData.add(rgtn);
					
					try
					{
						resData  = checkWorldCheckCalled(reqData);
					}
					catch(Throwable t)
					{
						Logger.log("ERROR: checkWorldCheckCalled : ", "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", t, Logger.CRITICAL,groupId);
					}
					
					Logger.log("checkWorldCheckCalled -TFPIN :"+tfPIN+",rgtn:"+rgtn+",resData :"+resData.size() , "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", null, Logger.INFO,groupId);

					if(resData != null &&  resData.size() > 0)
					{
						Logger.log("DTB WORLD CHECK Alraedy Called -TFPIN :"+tfPIN+",rgtn:"+rgtn+",resData :"+resData.size() , "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", null, Logger.INFO,groupId);
					}
					else
					{
						String worldCheckStatusSender="",worldCheckStatusReceiver="";
						
						//sender
						try
						{
							worldCheckStatusSender = txnObj.checkWorldCheck(groupId,strUserId,rgtn,"SENDER");	
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling dtbFTDebitPayment for ref no : " + rgtn, "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("DTB WORLD CHECK SENDER-TFPIN :"+tfPIN+",rgtn:"+rgtn+",worldCheckStatusSender :"+worldCheckStatusSender , "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", null, Logger.INFO,groupId);

						//receiver
						try
						{
							worldCheckStatusReceiver = txnObj.checkWorldCheck(groupId,strUserId,rgtn,"RECEIVER");	
						}
						catch(Throwable t)
						{	
							Logger.log("ERROR  in calling dtbFTDebitPayment for ref no : " + rgtn, "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log("DTB WORLD CHECK RECEIVER-TFPIN :"+tfPIN+",rgtn:"+rgtn+",worldCheckStatusReceiver :"+worldCheckStatusReceiver , "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", null, Logger.INFO,groupId);
					}
				}
			}	
		}
		else
		{
			Logger.log("COMPLIANCE_DAEMON Daemon Status :" + daemonStatus+": COMPLIANCE_DAEMON Active :" + daemonIsActive,  "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus",  "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", t, Logger.CRITICAL, groupId);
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
		DtbNTBCustomerWorldCheckDaemon daemon = new DtbNTBCustomerWorldCheckDaemon();	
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
					if("DTBT".equals((String)grpArr[i]) || "DTBU".equals((String)grpArr[i]) || "DTBK".equals((String)grpArr[i]))
					{
						Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]),  "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", null, Logger.INFO,((String)grpArr[i]));
					
						DtbNTBCustomerWorldCheckDaemon mgDeamon = new DtbNTBCustomerWorldCheckDaemon();
					
						mgDeamon.callNTBWorldCheck((String)grpArr[i]);
					}
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon,  "DtbNTBCustomerWorldCheckDaemon.java", "DtbNTBCustomerWorldCheckDaemon", t, Logger.CRITICAL);
		}
	}
}
