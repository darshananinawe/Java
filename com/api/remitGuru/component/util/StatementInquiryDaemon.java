package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class StatementInquiryDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void getStatementInquiry(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "STATEMENT_INQUIRY");
		}
		catch(Exception e)
		{
			Logger.log("StatementInquiryDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "StatementInquiryDaemon.java", "StatementInquiryDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("StatementInquiryDaemon Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "StatementInquiryDaemon.java", "StatementInquiryDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			HashMap<String,String> resMap = new HashMap<String,String>();
			
			Integrations integrations = new Integrations();
			
			try
			{
				resMap = integrations.CDCIStatementInquiry(groupId);
			} 
			catch (Throwable t) 
			{
				Logger.log("ERROR: Could Not Get CDCIStatementInquiry() : ","StatementInquiryDaemon.java", "StatementInquiryDaemon", t, Logger.CRITICAL);
			}

			Logger.log("resMap :" + resMap , "StatementInquiryDaemon.java", "StatementInquiryDaemon", null, Logger.INFO);
			
			int mycount = 0;
			
			String rgtn =  "", statusCode= "", amount=  "", amtArrivedDate= "";
			
			if("S".equals(resMap.get("apiStatus")))
			{
				for (int i = 0; i < Integer.parseInt(resMap.get("count")); i++) {
					
					if((resMap.get("record"+i).contains("/")))
					{
						mycount  = mycount+1;
						
						String stmt = resMap.get("record"+i);
						
						String[] stmtArr = stmt.split("/");
						
						String refNo = stmtArr[1] == null ? "" : stmtArr[1];
						
						amount = stmt.substring(34, 50);
						
						Logger.log( "refNo : " + refNo +" amount :"+amount, "StatementInquiryDaemon.java", "StatementInquiryDaemon", null, Logger.INFO,groupId);
						
						ArrayList<String[]> result = new ArrayList<String[]>();
						
						try
						{
							result  = getTransactionStatus(groupId,refNo);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getTransactionStatus()  ", "StatementInquiryDaemon.java", "StatementInquiryDaemon", t, Logger.CRITICAL,groupId);
						}
						
						Logger.log( "result : " + result.size(), "StatementInquiryDaemon.java", "StatementInquiryDaemon", null, Logger.INFO,groupId);
						
						if(result != null && result.size() > 0)
						{
							String [] temp = (String [])result.get(0);
							
							rgtn  	   = temp[3] == null ? "" : temp[3];
							statusCode = temp[1] == null ? "" : temp[1];
							
							ArrayList<String> txnData = new ArrayList<String>();
							
							txnData.add(groupId);
							txnData.add(amount.trim());
							txnData.add(rgtn);
							txnData.add(refNo);
							
							int insertResult = -1;
							
							try
							{
								insertResult = addTxnFundIdentification(txnData);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling addTxnFundIdentification", "StatementInquiryDaemon.java", "StatementInquiryDaemon", t, Logger.CRITICAL, groupId);
							}
							
							Logger.log("addTxnFundIdentification refNo : "+refNo+ " rgtn :"+rgtn+" insertResult : " + insertResult, "StatementInquiryDaemon.java", "StatementInquiryDaemon", null, Logger.INFO, groupId);
							
							/*StringBuffer sucRgtnList = new StringBuffer();
							
							sucRgtnList.append(rgtn + ",");
	
							if("101".equals(statusCode))
							{
								amtArrivedDate = stmt.substring(25, 34);
								amount = stmt.substring(34, 50);
								
								//amtarrived logic
								
								 com.api.remitGuru.web.controller.ProcessTransactionSTPController ptstp = new com.api.remitGuru.web.controller.ProcessTransactionSTPController();
								 
								 try 
								 {
									ptstp.processTransactionSTP(sucRgtnList.substring(0, sucRgtnList.length() -1), "123", "", "AMT_ARRIVED", groupId);
								 } 
								 catch (Throwable t) 
								 {
									 Logger.log("ERROR in processTransactionSTP : ","StatementInquiryDaemon.java", "StatementInquiryDaemon", t, Logger.CRITICAL);
								 }
								 
								 int updateResult = -1;
								 
								 try
								 {
									updateResult  = updateTransactionDtls(rgtn, groupId,amount,amtArrivedDate);
								 }
								 catch(Throwable t)
								 {	
								 	Logger.log("4003 Error in modifyMpin ", "StatementInquiryDaemon.java", "StatementInquiryDaemon", t, Logger.CRITICAL, groupId);
								 }
								
								Logger.log("updateTransactionDtls updateResult : " + updateResult, "StatementInquiryDaemon.java", "StatementInquiryDaemon", null, Logger.INFO, groupId);
								
								Logger.log( "inside 101 amt arrived for rgtn : "+sucRgtnList.toString(), "StatementInquiryDaemon.java", "StatementInquiryDaemon", null, Logger.INFO,groupId);
							}*/
						}
					}
				}
			}
			Logger.log("after for complete : ", "StatementInquiryDaemon.java", "StatementInquiryDaemon", null, Logger.INFO);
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
			Logger.log("Error in checkDaemonStatus", "StatementInquiryDaemon.java", "StatementInquiryDaemon", t, Logger.CRITICAL, groupId);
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "StatementInquiryDaemon.java", "StatementInquiryDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					StatementInquiryDaemon stmtDaemon = new StatementInquiryDaemon();
					
					stmtDaemon.getStatementInquiry((String)grpArr[i]);
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "StatementInquiryDaemon.java", "StatementInquiryDaemon", t, Logger.CRITICAL);
		}
	}
	
	 public ArrayList getTransactionStatus(String groupId, String txnRefNo)
	 {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();

		query.append(" SELECT						");
		query.append("		a.txnRefNo,				");
		query.append("		b.statusCode,			");
		query.append("		c.description,			");
		query.append("		a.rgtn					");
		query.append(" FROM							");
		query.append("		Transactions a,			");
		query.append("		TransactionStatusDetails b,			");
		query.append("		status c							");
		query.append(" WHERE									");
		query.append("			a.rgtn = b.rgtn					");
		query.append("		AND b.statusCode  = c.statusCode 	");
		query.append("		AND a.sendGroupId = ?				");
		query.append("		AND a.txnRefNo 		  = ?			");

		params.add(groupId);
		paramTypes.add(0);
		params.add(txnRefNo);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTransactionStatus", "StatementInquiryDaemon.java", "StatementInquiryDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}		

		return result;
	 }
	 
	 public int updateTransactionDtls(String rgtn, String groupId,String amount, String amtArrivedDate)
	 { 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 							= -1;

		try
		{		
			updQry.append(" update								");
			updQry.append("		TxnAmtCollectionStatusDetails   ");	
			updQry.append("	set									");	
			updQry.append("		amtArrivedDate = ? ,		    "); //3	
			updQry.append("		amount = ?						"); //1
			updQry.append("	where								"); 
			updQry.append("	    rgtn = ? 						"); //2	
			
			params.add(amtArrivedDate);
			paramTypes.add(0);
			params.add(amount);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);
			
			Logger.log("inside updateTransactionDtls : "+updQry+" params " +params, "StatementInquiryDaemon.java", "StatementInquiryDaemon", null, Logger.INFO, groupId);

			updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionDtls", "StatementInquiryDaemon.java", "StatementInquiryDaemon", t, Logger.CRITICAL, groupId);
			updateResult = -1;
		}
		finally
		{
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}		
		return updateResult;
	 }
	 
	 public int addTxnFundIdentification(ArrayList cdciData)
	 {     
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		StringBuffer updQry				= new StringBuffer();
		int insertResult				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)cdciData.get(0));
		
		try
		{
			int result = checkIfTxnExists((String)cdciData.get(3),(String)cdciData.get(0));

			if(result != -9)
			{
				
				insQry.append(" INSERT INTO TxnFundIdentification (		");
				insQry.append("			groupId,						");//0
				insQry.append("			amount,							");//1
				insQry.append("			rgtn,							");//2
				insQry.append("			refNo,							");//3
				insQry.append("			isActive,						");//4
				insQry.append("			createdBy,						");//5
				insQry.append("			createdUlId,					");//6
				insQry.append("			createdDate  )	VALUES	(		");	
				insQry.append("		      ?,							");//0
				insQry.append("		      ?,			    			");//1
				insQry.append("		      ?,			    			");//2
				insQry.append("		      ?,			    			");//3
				insQry.append("		      'Y',			    			");//4
				insQry.append("		      '-7',							");//5
				insQry.append("		 	  '-33',						");//6
				insQry.append("		 " + currentdatetime +" )	");//createdDate
				
				params.add((String)cdciData.get(0)); //groupId
				paramTypes.add(0);
				params.add((String)cdciData.get(1)); //amount
				paramTypes.add(0);
				params.add((String)cdciData.get(2)); //rgtn 
				paramTypes.add(0);
				params.add((String)cdciData.get(3)); //refNo
				paramTypes.add(0);
				
				try 
				{
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)cdciData.get(0))))
						insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)cdciData.get(0), new String [] { "TXFID" });
					else
						insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)cdciData.get(0));
				}
				catch (Throwable t) 
				{
					insertResult = -1;
					Logger.log("Error in addTxnFundIdentification inner catch", "StatementInquiryDaemon.java", "StatementInquiryDaemon", t, Logger.CRITICAL,(String)cdciData.get(0));
				}
			}
			else
			{
				insertResult = result;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addTxnFundIdentification outer catch", "StatementInquiryDaemon.java", "StatementInquiryDaemon", t, Logger.CRITICAL, (String)cdciData.get(0));
			insertResult = -1;
		}
		finally
		{	
			insQry	   = null;
			params     = null;
			paramTypes = null;
		}
		return insertResult;
	 }
	 
	 public int checkIfTxnExists(String refNo,String groupId)
	 {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result                      = 1;

		StringBuffer selectRecordQry = new StringBuffer("SELECT txfId FROM TxnFundIdentification WHERE refNo = ? ");

		params.add(refNo);
		paramTypes.add(0);

		ArrayList recordData  = new ArrayList();
		try
		{
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkIfTxnExists","StatementInquiryDaemon.java", "StatementInquiryDaemon", t, Logger.CRITICAL,groupId);
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			selectRecordQry = null;
		}	

		return result;
	 }
}
