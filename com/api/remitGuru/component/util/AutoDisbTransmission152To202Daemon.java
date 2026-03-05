package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class AutoDisbTransmission152To202Daemon {

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	public AutoDisbTransmission152To202Daemon() {
		repository = new SQLRepository();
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public boolean checkRecvAgentExistInDealBalance(String groupId, String agencyId)
	{
		ArrayList result   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();
		boolean rateAgentBalanceflag = false;

		query.append("  select 												");
		query.append("  	a.agencyId,                                     ");//0
		query.append("  	a.prefundBalance,                               ");//1
		query.append("  	a.USDBalance,                                   ");//2
		query.append("  	a.recvBalance,                                  ");//3
		query.append("  	b.FUNDING_TYPE                                  ");//4
		query.append("  from GroupBankDealBalance a,                        ");
		query.append("  	AGENCYMASTER b                                  ");
		query.append("  where                                               ");
		query.append("  	 a.groupId=b.GROUPID                            ");
		query.append("  	 and a.groupId= ?	                            ");
		query.append("  	 and a.agencyId= ?	                            ");
		query.append("  	 and a.agencyId=b.AGENCYID                      ");
		query.append("  	 and b.ISACTIVE='Y'                             ");
		query.append("  	 and b.remitType in('BOTH','RECV-RECEIVER')     ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);

		try
		{
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("exist result : "+result.size()+"\nparams :"+params, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO, groupId);
			if(result != null && result.size() > 0)
			{
					rateAgentBalanceflag = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkRecvAgentExistInDealBalance", "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return rateAgentBalanceflag;
	}
	
   public ArrayList getDisbFileMakerRecords(String groupId,String statusCode)
   {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
	   
		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");//5
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");//10
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  //15
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		b.payAmount,						");//18
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		a.recvAccHolderName,				");//20
		query.append(" 		a.recvAccNumber,					");
		query.append(" 		a.recvAccType,						");
		query.append(" 		a.recvMicr,							");
		query.append(" 		a.recvBankName,						");
		query.append(" 		a.recvBankBranch,					");//25
		query.append(" 		a.recvBankCity,						");
		query.append(" 		a.recvBankState,					");
		query.append(" 		a.recvIsSameBank,					");
		query.append(" 		a.recvNearestLogisticCity,			");
		query.append(" 		b.statusCode, 						");//30
		query.append(" 		e.description,	 					");
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		
		query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //34
		query.append(" 		a.txnRefNo,							"); //35
		query.append(" 		a.programCode,						"); //36
		query.append(" 		a.purposeDesc,						"); //37
		query.append(" 		a.fircPurpose,						"); //38
		query.append(" 		payModeTypeAmount1+payModeTypeAmount2+payModeTypeAmount3+payModeTypeAmount4+payModeTypeAmount5+payModeTypeFee1+payModeTypeFee2+payModeTypeFee3+payModeTypeFee4+payModeTypeFee5 totalAmt	"); //39
		query.append(" 		, b.authorizedDate 	,				");//40
		query.append(" 		DATEDIFF(DAY,GETDATE(), a.expDeliveryDate) as datediff ,");//41
		query.append(" 		a.enteredAmount ,       ");//42
		query.append(" 		(select loginId from usermaster where a.agentId=userId),        ");//43
		query.append(" 		a.PROCESSINGPARTNER			        ");//44
		
		query.append(" FROM 									");
		
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
	
		query.append(" AND	a.sendUserId = d.userId				");
		query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	b.recordStatus  = 'A'				");
		query.append(" AND	a.sendGroupId	= ?					"); 
		query.append(" AND a.PROCESSINGPARTNER is not null		");
		query.append(" AND	b.statusCode  =	?					");
		query.append(" AND	a.rgtn not IN (select rgtn from RefundTransactionDetails)						");
	  	query.append(" AND	a.sendRoleId IN						");
		query.append("		(SELECT roleId FROM role_mst		");
		query.append("		WHERE roleType in ('SEND','CORP') )			");  
		query.append(" ORDER BY a.bookingDate asc, a.rgtn, b.recordStatus");
	   
		params.add(groupId);
		paramTypes.add(0);
		params.add(statusCode);
		paramTypes.add(0);

		try
		{
			Logger.log("getDisbFileMakerRecords"+query + " \n params : " +params , "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileMakerRecords", "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", t, Logger.CRITICAL);
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query 		= null;
		}
   	
		RGUtil.decryptRowData(result, 4,5,6, 12, 13, 14, 20, 21);
   
		return result;
   }
	
	public int updateTxnStatus(ArrayList txnData,String statusCode,String groupId)
	{  
			StringBuffer updQry		        			 = new StringBuffer();
			ArrayList<Object> params					 = null;
			ArrayList txnDataIn							 = new ArrayList();
			ArrayList<Integer> paramTypes				 = null;
			int insertResult		                     = -1;
			String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
			try
			{		for(int i=0; i < txnData.size();i++)
					{
						txnDataIn = (ArrayList)txnData.get(i);
					
						updQry		= new StringBuffer();			
						
						updQry.append(" UPDATE  TransactionStatusDetails SET	");
						updQry.append("		statusCode			= ? ,		");
						
						if("202".equals(statusCode))
							updQry.append("		substatusCode			= '' ,		");
						
						updQry.append("		updatedBy			= ? ,		");
						updQry.append("		updatedDate			= GETDATE()	");						
						updQry.append("	WHERE 								");
						updQry.append("		rgtn				= ?			");
						updQry.append(" AND rgtn not in (select rgtn from RefundTransactionDetails)			");
						updQry.append("	AND	recordStatus		= 'A'		");
			
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
				
						params.add(statusCode);
						paramTypes.add(0);
						//params.add((String)txnDataIn.get(0));
						params.add("-7");
						paramTypes.add(0);
						params.add((String)txnDataIn.get(8));
						paramTypes.add(0);
						
						insertResult = repository.executeQuery(updQry, params, paramTypes, groupId);
						Logger.log("insertResult2 "+insertResult ,"AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
					}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnStatus"+t, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", t, Logger.CRITICAL, groupId);
				insertResult = -1;
			}
			
		return insertResult;	
	}

	


public int getDisbProcessingQuery(String groupId,String sendUserId,String rgtn,String processingPtatus,String disbPartner,String createdBy)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer insQry 				= new StringBuffer();
	int result   				= -1;
	
	insQry.append(" INSERT INTO DISBPARTNERPROCESSINGQUEUE (			");
	insQry.append("	groupId,				");//0
	insQry.append("	sendUserId	,			");//1
	insQry.append("	rgtn,					");//2
	insQry.append("	processingPtatus ,		");//3
	insQry.append("	disbPartner ,			");//4
	insQry.append("	createdBy,				");//5
	insQry.append("	createdDate		 		");//6
	insQry.append(" )   VALUES (            ");                    
	insQry.append("		? ,	   			 	");	  
	insQry.append("		? ,	   			 	");				
	insQry.append("		? ,	   			 	");              
	insQry.append("		? ,	   			 	");              
	insQry.append("		? ,	   			 	");              
	insQry.append("		? ,	   			 	");              
	insQry.append("		GETDATE() )	   		"); 
					
	params.add(groupId);//groupId
	paramTypes.add(0);
	params.add(sendUserId); //sendUserId
	paramTypes.add(0);
	params.add(rgtn);//rgtn
	paramTypes.add(0);
	params.add(processingPtatus);//processingPtatus
	paramTypes.add(0);
	params.add(disbPartner);//disbPartner
	paramTypes.add(0);
	params.add(createdBy);//createdBy
	paramTypes.add(0);
	try 
	{
		result = repository.executeQuery(insQry, params, paramTypes, groupId);
		Logger.log("create getDisbProcessingQuery insQry "+insQry+"\n"+params, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
	}
	catch (Throwable t) 
	{
		Logger.log("Error while creating getDisbProcessingQuery", "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", t, Logger.CRITICAL);
			
	}
	finally
	{
		params     	= null;
		paramTypes 	= null;
		insQry 		= null;
	}	

	return result;
}
	
	public String getAgentFundType(String groupId,String agencyId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		String agentFundType="";
		
		query.append(" SELECT										");//
		query.append(" 		a.FUNDING_TYPE							");//2
		query.append("   FROM 									    ");
		query.append(" 		 AgencyMaster a 						");
		query.append(" WHERE  										");
		query.append(" 		a.groupId = ? 					 		");
		query.append(" 	AND	a.recordStatus = 'A' 					");
		query.append(" 	AND	a.ISACTIVE = 'Y' 						");
		query.append(" 	AND	a.agencyId = ?		  					");
	//	query.append(" 	AND a.rateFetchingType in ('API','MANUAL')	");
	//	query.append(" 	and a.remitType in('BOTH','RECV-RECEIVER')	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("params : " + params, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("result Data : " + result.size(), "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
			
			if(result != null && result.size() > 0)
			{
				for(int l=0;l<result.size();l++){
				
					String[] temp2 = (String[])result.get(l);
					
					agentFundType  		= (temp2[0] == null ? "" : temp2[0]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgentFundType"+agentFundType, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return agentFundType;
	}
	
	public boolean getDisbProcScheduleConfigFlag(String groupId,String agencyId,String recvCountryCode,String recvCurrencyCode,String receiveModeCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		boolean flag	=	false;
		
		query.append(" SELECT										");//
		query.append(" 		a.transmissionType						");//1
		query.append("   FROM 									    ");
		query.append(" 		 GrpBankDisbProcScheduleConfig a, 		");
		query.append(" 		 AGENCYMASTER b 						");
		query.append(" WHERE  										");
		query.append(" 		a.groupId = ? 					 			");
		query.append(" 	AND	a.bankCode=cast(b.AGENCYID as varchar)		");
		query.append(" 	and b.ISACTIVE='Y' 								");
		query.append(" 	and a.ISACTIVE='Y'		  						");
		query.append(" 	and a.bankCode= ?		  						");
		query.append(" 	and a.recvCountryCode= ?		  				");
		query.append(" 	and a.recvCurrencyCode = ?		  				");
		query.append(" 	AND a.receiveModeCode=?			  				");
		//query.append(" 	AND a.transmissionType in ('IMMEDIATE_PROCESSING','SCHEDULED')	");
		//query.append(" AND (a.transmissionType ='IMMEDIATE_PROCESSING' or ( a.transmissionType ='SCHEDULED' and  FORMAT (getdate(), 'hh:mm') = txnStartTime))	");
		query.append(" AND (a.transmissionType ='IMMEDIATE_PROCESSING'  or ( a.transmissionType = 'SCHEDULED' and  CAST(GETDATE() as time) BETWEEN CAST(txnStartTime as time) AND CAST(txnEndTime as time))) 	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);
		
		try
		{
			Logger.log("params : " + params, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("result Data : " + result.size(), "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
			
			if(result != null && result.size() > 0)
			{
				flag = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbProcScheduleConfigFlag:"+flag, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return flag;
	}
	
	public boolean getProcessedAllowd(String agentFundType,double recvAmountTotal,double dealAmt)
	{
		boolean isProcessAllowed = true;
			if(agentFundType.equalsIgnoreCase("DEAL_AGENT"))
			{
				 if(recvAmountTotal <= dealAmt)
				 {
					 isProcessAllowed = true;
				 } 
				 else
				 {
					isProcessAllowed = false; //Commented the logic - yasshashsree
				 }
			}
			else if(agentFundType.equalsIgnoreCase("RATE_AGENT"))
			{
				isProcessAllowed = true;
			}
			else{
				isProcessAllowed = false;
			}
			
		return	isProcessAllowed;
	}
							

	public void autoDisbTranmissionDaemon(String groupId)
	{
		
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "AUTO_DISB_TRANSMISSION_DAEMON");
		}
		catch(Exception e)
		{
			Logger.log("autoDisbFileDaemon() >> Exception in checking Daemon Status groupId : "+groupId,  "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("autoDisbFileDaemon >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO, groupId);
		//daemonStatus="1";daemonIsActive="Y";
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
			String prevStatusCode = "152";
			try
			{
				txnData  = getDisbFileMakerRecords(groupId,prevStatusCode);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", t, Logger.CRITICAL);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				
				Logger.log("txnData size :"+txnData.size(), "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++) //FOR LOOP INTERATION STARTED
				{	
					String [] temp		= (String [])txnData.get(x);
					
					String dateDiff="",recCount = "",dateFrom = "", dateTo= "", bankName="", sendCountry = "", sendCurrency = "", recvCountry = "", recvCurrency = "",recvDelvMode="",procPartner="",processingPartner="", recvModeCode = "", rgtn = "", recordStatus = "", status = "", amount = "", sendUserId= "", sendLoginId = "", rec = "", formId = "", msg = "",rgtnAcceptList="",currentAmountDetails="",agentFundType="",recvamount="";
					boolean isTransactionAllowed=true;

					rgtn			= temp[0] == null ? "" : temp[0];
					sendUserId		= temp[2] == null ? "" : temp[2];
					sendLoginId		= temp[3] == null ? "" : temp[3];
					sendCountry		= temp[7] == null ? "" : temp[7];
					sendCurrency	= temp[8] == null ? "" : temp[8];
					recvCountry		= temp[15] == null ? "" : temp[15];
					recvCurrency	= temp[16] == null ? "" : temp[16];
					recvModeCode	= temp[19] == null ? "" : temp[19];
					prevStatusCode	= prevStatusCode;
					status			= "152";
					recordStatus	= temp[32] == null ? "" : temp[32];
					amount			= temp[18] == null ? "" : temp[18];
					recvamount		= temp[17] == null ? "" : temp[17];
					procPartner		= temp[44] == null ? "" : temp[44];
					
					Logger.log("procPartner : " + procPartner, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
							
					try{
							agentFundType = getAgentFundType(groupId,procPartner);
							Logger.log("agFundType: " + agentFundType, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO,groupId);
					
					}
					catch(Throwable t)
					{
						Logger.log("Error in dealAgent_RateAgentBalanceExistFlag:"+agentFundType, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", t, Logger.CRITICAL, groupId);
					}
			
					if(groupId.equals("ALN") && !"".equals(procPartner)  && !"".equals(agentFundType) )
					{
							
							String  rateGivAgentRate= "",recvUsdAmount=""; 
							ArrayList dealAmt1 = new ArrayList();
							double dealAmt = 0;
							double dAmt = 0;
							
							ArrayList dlAmt = new ArrayList();
							String calculatedDealAmt="", dealId="",weightedAvgRate_RecvCur="0";
							double dlAmnt=0;
							
							
							double recvAmountTotal = 0;
							ArrayList txnDataIn = new ArrayList();
							ArrayList txnDataOut = new ArrayList();
							
							txnDataIn.add("-7");//0
							txnDataIn.add(groupId);//1
							txnDataIn.add(sendCountry);//2
							txnDataIn.add(sendCurrency);//3
							txnDataIn.add(recvCountry);//4
							txnDataIn.add(recvCurrency);//5
							txnDataIn.add(recvModeCode);//6
							txnDataIn.add(prevStatusCode);//7
							txnDataIn.add(rgtn);	//8	
							txnDataIn.add(recordStatus);//9		
							txnDataIn.add(status);//10	
							txnDataIn.add(amount);//11
							txnDataIn.add(sendUserId);//12	
							txnDataIn.add(sendLoginId);//13

							dAmt = Double.parseDouble(amount);
							double currentAmount =0;

							Logger.log("step1 : recvAmountTotal :"+recvAmountTotal+" :: amount :"+amount+" dAmt: " + dAmt+" dlAmnt :"+dlAmnt, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
							
							recvAmountTotal = recvAmountTotal + dAmt;
							
							txnDataIn.add(""+recvAmountTotal);//14
							txnDataIn.add(dealId);//15
							
							if(status.equals("202"))
								rgtnAcceptList += rgtn + ","; 		
							
								txnDataIn.add("Y"); //16
							
							txnDataIn.add("ALL");//17
							txnDataIn.add(recvUsdAmount);//18
							
							txnDataIn.add(rateGivAgentRate);//19
						
							txnDataOut.add(txnDataIn);
							Logger.log("txnDataIn: " + txnDataIn.size(), "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
							
							boolean scheduleFlag=false;
							try{
								scheduleFlag = getDisbProcScheduleConfigFlag( groupId, procPartner, recvCountry, recvCurrency, recvModeCode);	
							}catch(Throwable t){
								Logger.log(" getDisbProcScheduleConfigFlag  : "+t, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", t, Logger.CRITICAL);
							}
							
							Logger.log(" scheduleFlag "+scheduleFlag, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
														

							if( scheduleFlag  )	
							{
								Logger.log(" getDisbProcessingQuery  ", "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
							
								int resultDisbProc = -1;
								
								try{
										resultDisbProc = getDisbProcessingQuery("ALN",sendUserId,rgtn,"P",procPartner,"-99"); 
										Logger.log(" resultDisbProc scheduleFlag : "+resultDisbProc, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
										
										if( resultDisbProc != -1 ) /// to update status 202
											resultDisbProc = updateTxnStatus(txnDataOut,"202",groupId); 
										
										Logger.log(" resultDisbProc  : "+resultDisbProc, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
										
										if(resultDisbProc>0)
										{
											//sendTransactionApi( groupId, rgtn);
										}
										
										/*** SMS START **/
										/*com.api.remitGuru.component.util.EventHandler eh = new com.api.remitGuru.component.util.EventHandler();

										eh.setGroupId("ALN");
										eh.setUserId((String)txnDataIn.get(12));
										eh.setLoginId((String)txnDataIn.get(13));
										eh.setRgtn(rgtn);	//RGTN
										eh.setEventName("ALN_TXN_203_SMS");
										eh.raiseEvent();
										*/
										/**** SMS End **/
								}
								catch(Throwable t){
									Logger.log(" getDisbProcessingQuery err  : "+t, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", t, Logger.CRITICAL);
								}
							}
							
							// to revert txn to 402 if fail
							//delete from  DisbursementFileGenerationDtls where rgtn=?
							//update TransactionStatusDetails set statuscode='402' where rgtn=?
							//delete from DISBPARTNERPROCESSINGQUEUE where groupId='ALN' and disbProcId='134';
					}
					else{
						Logger.log("  procPartner not valid  : "+procPartner, "AutoDisbTransmission152To202Daemon.java", "AutoDisbTransmission152To202Daemon", null, Logger.INFO);
					}
					
				}//FOR LOOP INTERATION ENDED
			}
		}
	}
	
	public static void main(String[] args) {
		AutoDisbTransmission152To202Daemon daemon = new AutoDisbTransmission152To202Daemon();
		daemon.autoDisbTranmissionDaemon("ALN");
	}

	public void processDaemon() {
		String daemon = "0";

		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();

		String datetime = bartDateFormat.format(currdt);
	}

}
