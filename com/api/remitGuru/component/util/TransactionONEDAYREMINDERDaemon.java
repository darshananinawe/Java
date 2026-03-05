package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class TransactionONEDAYREMINDERDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getPendingTXNList(String groupId,String today)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT							");					
		query.append("		a.rgtn,						");//0
		query.append("		a.txnRefNo,					");//1
		query.append("		a.sendUserId				");//2
		query.append(" FROM								");  
		query.append("		Transactions a LEFT JOIN MailerNotification c on a.rgtn = c.rgtn and c.amtArrivedOneDayMailSend not in ('Y'), 			");  
		query.append("		TransactionStatusDetails b 	");  
		query.append(" WHERE							");		
		query.append("	 	b.statusCode = '101'		");
		query.append("	AND a.payModeType1  not in ('GlobalPay')	AND a.programCode in ('FER','NORMAL')			");
		query.append("	AND a.rgtn		  = b.rgtn		");
		query.append("	AND a.bookingdate BETWEEN DateADD(DAY, -1, CONVERT(datetime, ? + ' 00:00',104)) AND DateADD(DAY, -1, CONVERT(datetime, ? + ' 23:59',104))	");

		params.add(today); 
		paramTypes.add(0);
		params.add(today); 
		paramTypes.add(0);
		
		try
		{
			Logger.log("getPendingTXNList query : "+query + "\n params : "+params, "TransactionONEDAYREMINDERDaemon.java","TransactionONEDAYREMINDERDaemon", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPendingTXNList", "TransactionONEDAYREMINDERDaemon.java","TransactionONEDAYREMINDERDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public void callTxnMailer(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "TRANSACTION_ONEDAY_REMINDER");
		}
		catch(Exception e)
		{
			Logger.log("TRANSACTION_ONEDAY_REMINDER() >> Exception in checking Daemon Status groupId : "+groupId, "TransactionONEDAYREMINDERDaemon.java", "TransactionONEDAYREMINDERDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("TRANSACTION_MAILER Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "TransactionONEDAYREMINDERDaemon.java", "TransactionONEDAYREMINDERDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();

			String todaysDate = "";
			try
			{
				java.text.DateFormat dateFormat = new java.text.SimpleDateFormat("dd-MM-yyyy");
				java.util.Date date1 = new java.util.Date();
				todaysDate = dateFormat.format(date1);
			}
			catch(Throwable t) 
			{
				Logger.log("Error in getting dateFrom", "TransactionONEDAYREMINDERDaemon.java", "TransactionONEDAYREMINDERDaemon", t, Logger.CRITICAL);
			}
			
			try
			{
				txnData  = getPendingTXNList(groupId,todaysDate);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getPendingTXNList()  ", "TransactionONEDAYREMINDERDaemon.java","TransactionONEDAYREMINDERDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log( " getPendingTXNList txnData size : "+txnData.size() +" for groupid :"+ groupId, "TransactionONEDAYREMINDERDaemon.java","TransactionONEDAYREMINDERDaemon", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{	
				try
				{
					for(int i=0; i<txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String rgtn = "" ,txnRefNo = "",userId = "";
						
						rgtn 	 = temp[0] == null ? "" : temp[0];
						txnRefNo = temp[1] == null ? "" : temp[1];
						userId 	 = temp[2] == null ? "" : temp[2];
						
						int smsResult = 0,mailResult = 0;
						
						boolean includeSunday = true, includeSaturday = true;
						RGUtil rgUtil = new RGUtil();
						boolean holidayFlag = rgUtil.holidayCheck("GB", includeSunday, includeSaturday, groupId);
						
						Logger.log("holidayFlag  :"+holidayFlag, "TransactionONEDAYREMINDERDaemon.java","TransactionONEDAYREMINDERDaemon", null, Logger.INFO, groupId);
						
						if(!holidayFlag)
						{
							EventHandler eh = new EventHandler();
							eh.setGroupId(groupId); //groupId
							eh.setUserId(userId); //loginId
							eh.setRgtn(rgtn); //rgtn
							eh.setEventName("GB_IN_AMTCOLLREMINDER_1DAY_SMS");
							smsResult = eh.raiseEvent();
							
							//Send sms
							eh.setEventName("GB_IN_AMTCOLLREMINDER_1DAY_MAIL");
							mailResult = eh.raiseEvent();
						}
						else
						{
							smsResult = 1;
							mailResult = 1;
						}
						
						Logger.log("smsResult  :"+smsResult+": mailResult  :"+mailResult, "TransactionONEDAYREMINDERDaemon.java","TransactionONEDAYREMINDERDaemon", null, Logger.INFO, groupId);
						
						if(smsResult == 1 || mailResult == 1)
						{
							ArrayList<Object> params		= new ArrayList<Object>();
							ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
							StringBuffer insQry		        = new StringBuffer();
							int insertResult		        = -1;
							
							try
							{
								insQry.append(" INSERT INTO MailerNotification( ");
								insQry.append("		 groupId,     				");	//0      
								insQry.append("		 rgtn,      				");	//1      
								insQry.append("		 amtArrivedOneDayMailSend)  ");	//2
								insQry.append("		values(						");
								insQry.append("		?,							");//0  
								insQry.append("		?,							");//1  
								insQry.append("		?)							");//2
								
								params.add(groupId);
								paramTypes.add(0);
								params.add(rgtn);
								paramTypes.add(0);
								params.add("Y");
								paramTypes.add(0);
								
								try 
								{				
									insertResult = repository.executeQuery(insQry, params, paramTypes,groupId);
								}
								catch (Throwable t) 
								{
									Logger.log("Error in TRANSACTION_ONEDAY_REMINDER() inner", "TransactionONEDAYREMINDERDaemon.java", "TransactionONEDAYREMINDERDaemon", t, Logger.CRITICAL, groupId);
									insertResult = -1;
								}	
							}
							catch(Throwable t)
							{
								Logger.log("Error in TRANSACTION_ONEDAY_REMINDER()", "TransactionONEDAYREMINDERDaemon.java", "TransactionONEDAYREMINDERDaemon", t, Logger.CRITICAL, groupId);
								insertResult = -1;
							}

							finally
							{
								params       = null;
								paramTypes   = null;
								insQry       = null;
							}	
						
							Logger.log("insertResult  : "+insertResult, "TransactionONEDAYREMINDERDaemon.java","TransactionONEDAYREMINDERDaemon", null, Logger.INFO, groupId);
						}
					}
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getPendingTXNList()  ", "TransactionONEDAYREMINDERDaemon.java","TransactionONEDAYREMINDERDaemon", t, Logger.CRITICAL, groupId);
				}
			}
			
			Logger.log("End Of Deamon  : "+txnData.size(), "TransactionONEDAYREMINDERDaemon.java","TransactionONEDAYREMINDERDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check TransactionONEDAYREMINDERDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "TransactionONEDAYREMINDERDaemon.java", "TransactionONEDAYREMINDERDaemon", null, Logger.INFO, groupId);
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
		
		if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "FircosoftContinuityWrite.java", "FircosoftContinuityWrite", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "TransactionONEDAYREMINDERDaemon.java", "TransactionONEDAYREMINDERDaemon", t, Logger.CRITICAL, groupId);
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "TransactionONEDAYREMINDERDaemon.java","TransactionONEDAYREMINDERDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					TransactionONEDAYREMINDERDaemon mailerDaemon = new TransactionONEDAYREMINDERDaemon();
					
					mailerDaemon.callTxnMailer((String)grpArr[i]);
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "TransactionONEDAYREMINDERDaemon.java","TransactionONEDAYREMINDERDaemon", t, Logger.CRITICAL);
		}
	}
}
