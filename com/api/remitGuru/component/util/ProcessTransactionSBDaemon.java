package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.api.remitGuru.component.util.dao.SQLRepository;

public class ProcessTransactionSBDaemon {

	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	Integrations integration = new Integrations();
	

	public ArrayList getTransactionDtls(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append(" SELECT							");					
		query.append("		a.rgtn,						");//0
		query.append("		a.sendGroupId,				");
		query.append("		a.sendUserId,				");
		query.append("		a.sendAmount,				");
		query.append("		a.sendCurrencyCode,			");
		query.append("		a.txnRefNo,					");//5
		query.append("		a.totalFee,					");
		query.append("		a.convSendAmount,			");
		query.append("		a.sendModeCode,				");
		query.append("		a.programCode,				");//9
		query.append("		c.accountNo,				");//10
		query.append("		gp.purposeCode				");//11
		query.append(" FROM								");  
		query.append("		transactions a  LEFT JOIN GroupPurpose gp ON a.fircPurpose = gp.purposeId ,");  
		query.append("		transactionstatusdetails b, ");
		query.append("		TxnAchDtls c  				");  
		query.append(" WHERE							");	
		query.append("	  	a.rgtn = b.rgtn				");	
		query.append("  AND	a.rgtn = c.rgtn 			");
		query.append("	and a.sendModeCode = 'ACH'  	");		
		query.append("	and ((a.programCode in ('FERSB','FERSB_IMOB')  AND  b.statusCode = '101') OR (a.programCode = 'FERSB_BR'  AND  b.statusCode = '107') ) 	");		
		query.append("	and a.sendCountryCode = 'CA'  	");		
		query.append("	and a.sendCurrencyCode = 'CAD'  ");		
		//query.append("	and b.statusCode = '101'  		");		
		query.append("	and a.sendGroupId = ? 			");	
		
		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			Logger.log("getTransactionDtls query : "+query + "\n params : "+params, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFircoPendingList", "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		RGUtil.decryptRowData(result , 10);
		
		return result;
	}
	
	public void callProcessTransactionSB(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "PROCESS_INST_SBTRANSACTION");
		}
		catch(Exception e)
		{
			Logger.log("PROCESS_TRANSACTION() >> Exception in checking Daemon Status groupId : "+groupId, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("PROCESS_INST_SBTRANSACTION Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
			
			try
			{
				txnData  = getTransactionDtls(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getTransactionDtls()  ", "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log( " getTransactionDtls txnData size : "+txnData.size() +" for groupid :"+ groupId, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
			
			if(txnData != null && txnData.size() > 0)
			{	
				try
				{
					for(int i=0; i<txnData.size(); i++)
					{
						String [] temp	= (String [])txnData.get(i);
						
						String rgtn = "", sendUserId ="", sendAmount ="",convSendAmount = "",sendModeCode = "",programCode = "", sendCurrencyCode = "",txnRefNo = "", feeTxnAmt ="", accountNo = "", purposeCode ="";
						
						rgtn 				= temp[0] == null ? "" : temp[0];
						sendUserId 			= temp[2] == null ? "" : temp[2];
						sendAmount 			= temp[3] == null ? "" : temp[3];
						sendCurrencyCode	= temp[4] == null ? "" : temp[4];
						txnRefNo			= temp[5] == null ? "" : temp[5];
						feeTxnAmt			= temp[6] == null ? "" : temp[6];
						convSendAmount 	 	= temp[7] == null ? "" : temp[7];
						sendModeCode 	 	= temp[8] == null ? "" : temp[8];
						programCode 	 	= temp[9] == null ? "" : temp[9];
						accountNo			= temp[10] == null ? "" : temp[10];
						purposeCode			= temp[11] == null ? "" : temp[11];
						
						//call CDCI_INT_TRANSACTION api
						//accounting entry
						ArrayList accEntryStatusData = new ArrayList();
						accEntryStatusData.add(groupId); //groupId
						accEntryStatusData.add(rgtn);	//rgtn
						accEntryStatusData.add(sendAmount);	//rgtn
						accEntryStatusData.add("-7");	//rgtn
						accEntryStatusData.add("A");	//rgtn
						accEntryStatusData.add("");	//rgtn
						
						String accEntryStatus = "N";
						String cdciInterationalStatus = "";
						ArrayList accTransferData = new ArrayList();
						String collStatus = "FAIL";
						
						accEntryStatus = checkTxnCollAccountingStatus(accEntryStatusData);
						
						Logger.log("accounting entry status : " + accEntryStatus + " : " + groupId + " : " +  rgtn, "ProcessTransactionSBDaemon.java", "ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
						
						if(accEntryStatus.equals("N"))
						{		
							try
							{	
								accTransferData.add(sendUserId); //sendUserId
								accTransferData.add(rgtn);	//rgtn
								accTransferData.add(sendAmount);//txnAmt
								accTransferData.add(sendAmount);//authNum
								accTransferData.add(sendCurrencyCode);//currency
								accTransferData.add(txnRefNo);//txnRefNo
								accTransferData.add(feeTxnAmt);//feeTxnAmt
								accTransferData.add(convSendAmount);//convSendAmount
								accTransferData.add(sendModeCode);//sendModeCode
								accTransferData.add(programCode);//programCode
								accTransferData.add(purposeCode);//purposeCode
																
								cdciInterationalStatus =  callCDCIIntegrationTransaction(groupId, accTransferData,  accountNo,  "");
								
								Logger.log( " cdciInterationalStatus : "+ cdciInterationalStatus +" for groupid :"+ groupId + " : " + accTransferData, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
							}
							catch(Throwable t)
							{	
								Logger.log("Error while calling callCDCIIntegrationTransaction", "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", t, Logger.CRITICAL, groupId);
							}
							
							collStatus = cdciInterationalStatus.split("~")[0];
							
							//update txnCollstatus
							int accountingResult = -1;
							try
							{
								accTransferData = new ArrayList();
								accTransferData.add(groupId);
								accTransferData.add(rgtn);	//rgtn
								accTransferData.add(collStatus);
								accTransferData.add("");
								
								accountingResult = updateTxnCollStatus(accTransferData);
							}
							catch(Throwable t)
							{	
								Logger.log("Error while calling updateTxnCollStatus accTransferData : " + accTransferData, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", t, Logger.CRITICAL, groupId);
							}
							
							Logger.log("after accounting entry callCDCIIntegrationTransaction cdciInterationalStatus : " + cdciInterationalStatus + " : " + accountingResult + " : " + groupId + " : " +  rgtn, "ProcessTransactionSBDaemon.java", "ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
						}
						else
							collStatus = "SUCCESS";
											
						
						try 
						{
							if("SUCCESS".equals(collStatus))
							{
								//com.api.remitGuru.web.controller.ProcessTransactionSTPController ptstp = new com.api.remitGuru.web.controller.ProcessTransactionSTPController();
								//ptstp.processTransactionSTP(rgtn, "101", "", "AMT_ARRIVED_SB", groupId);
								
								HashMap<String,String> recoProcMap = new HashMap<String,String>();
								RecoProcessing rcProcess = new RecoProcessing();
								recoProcMap = rcProcess.adminProcessing(groupId, rgtn, "SUCCESS", null, "AMT_ARRIVED_SB", "N");
								
								Logger.log( " adminProcessing recoProcMap : "+ recoProcMap +" for groupid :"+ groupId + " : " + rgtn, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
							}
							else
							{
								HashMap<String,String> recoProcMap = new HashMap<String,String>();
								RecoProcessing rcProcess = new RecoProcessing();
								recoProcMap = rcProcess.adminProcessing(groupId, rgtn, "FAIL", null, "AMT_ARRIVED_SB", "N");
								
								Logger.log( "FAIL adminProcessing recoProcMap : "+ recoProcMap +" for groupid :"+ groupId + " : " + rgtn, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
				
								
								Logger.log( " collStatus : "+ collStatus +" for groupid :"+ groupId + " : " + accTransferData, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
							}
						} 
						catch (Throwable e) 
						{
							Logger.log("Error while calling callCDCIIntegrationTransaction", "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", e, Logger.CRITICAL, groupId);
						}
					}
				}
				catch(Exception e)
				{
					Logger.log( "4003 Error in ProcessTransactionSBDaemon()  ", "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", e, Logger.CRITICAL, groupId);
				}
						
			}
			else
			{
				Logger.log("No data found  : "+txnData.size(), "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
			}
			Logger.log("End Of Deamon  : "+txnData.size(), "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check ProcessTransactionSBDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "ProcessTransactionDaemon.java", "ProcessTransactionDaemon", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public String callCDCIIntegrationTransaction(String groupId, ArrayList temp, String sourceAccNo, String recvAccNo)
	{
		String result = "", apiResult = "", apiErrCode = "";
		try
		{
			HashMap<String,String> apiRespMap = new HashMap<String,String>();
			ArrayList<String> accTransferData = new ArrayList<String>();
			accTransferData.add(groupId);
			accTransferData.add((String)temp.get(0));
			accTransferData.add((String)temp.get(1));
			accTransferData.add((String)temp.get(2));//txnAmt
			accTransferData.add((String)temp.get(3));//authNum
			accTransferData.add((String)temp.get(4));//currency
			accTransferData.add(sourceAccNo);//sendAccNo
			accTransferData.add(recvAccNo);//recvAccNo
			//accTransferData.add("INFT/20191216000001/Exp/Self");//addnDataPvt125 remar5ks need to decide
			accTransferData.add((String)temp.get(5));//ref no
			accTransferData.add((String)temp.get(6));//feeamt
			accTransferData.add((String)temp.get(7));//convSendAmount
			accTransferData.add((String)temp.get(8));//sendModeCode
			accTransferData.add((String)temp.get(9));//programCode
			accTransferData.add((String)temp.get(10));//purposeCode
			
			Logger.log("Sending data to CDCI_INT fundtransfer :"+accTransferData+":", "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO, groupId);
			apiRespMap = integration.CDCIInternationalTransaction(accTransferData, "Forward");
			
			if(null != apiRespMap && apiRespMap.size() >0)
			{
				String apiStatus = apiRespMap.get("apiStatus");
				if("S".equals(apiStatus)) {
					apiResult = "SUCCESS";
					apiErrCode = "SUFFICIENT";
				} else {
					String apiErrMsg = apiRespMap.get("apiErrorCode");
					
					//might need to right logic to check insufficient
					
					apiResult = "FAIL";
					apiErrCode = "INSUFFICIENT";
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in callCDCIIntegrationTransaction CDCI_INT", "ProcessTransactionSBDaemon.java", "ProcessTransactionSBDaemon", t, Logger.CRITICAL, groupId);
		}
		
		result = apiResult+"~"+apiErrCode;
		
		return result;
	}	
	
	public String checkTxnCollAccountingStatus(ArrayList statusData)
	{      
		ArrayList queries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		ArrayList result 				= new ArrayList();	
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();
		String collectionLeg1Status	= "N";
		
		query		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		query.append(" SELECT 	collectionLeg1Status			");
		query.append(" FROM TxnAmtCollectionStatusDetails 		");
		query.append(" WHERE	rgtn	= ?						");		
		
		params.add((String)statusData.get(1));
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query,params, paramTypes,(String)statusData.get(0));

			if(result != null && result.size() > 0)
			{
				collectionLeg1Status	= ((String [])result.get(0))[0];
					
				if(null == collectionLeg1Status)
					collectionLeg1Status = "N";
			}
			else
			{
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				StringBuffer insQry		                     = new StringBuffer();
				int insertResult		                     = -1;	
				String currentdatetime = SQLRepository.getCurrentDatetime((String)statusData.get(0));

				insQry.append(" INSERT INTO  TxnAmtCollectionStatusDetails ( ");
				insQry.append("		rgtn,					");		
				insQry.append("		amount,					");		
				insQry.append("		status,					");		
				insQry.append("		createdBy,				");	
				insQry.append("		createdDate,			");
				insQry.append("		authorizedBy,			");
				insQry.append("		authorizedDate,			");
				insQry.append("		amtArrivedDate,			");
				insQry.append("		refNo,					");
				insQry.append("		payModeType)			");
				insQry.append("	VALUES	(					");
				insQry.append("	?,			"); 
				insQry.append("	?,			"); 
				insQry.append("	?,			"); 
				insQry.append("	?,			");
				insQry.append("	" + currentdatetime + ",  ");
				insQry.append("	?,			");
				insQry.append("	" + currentdatetime + ",  ");
				insQry.append("	" + currentdatetime + ",  ");
				insQry.append("	?,			");
				insQry.append("	'PG')		");
				
				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
				
				params.add((String)statusData.get(1));
				paramTypes.add(0);
				params.add((String)statusData.get(2));
				paramTypes.add(0);
				params.add((String)statusData.get(4));
				paramTypes.add(0);
				params.add((String)statusData.get(3));
				paramTypes.add(0);
				params.add((String)statusData.get(3));
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
					
				insertResult = repository.executeQuery(insQry, params, paramTypes,(String)statusData.get(0));
			}	
			
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnCollStatus", "ProcessTransactionSBDaemon.java", "ProcessTransactionSBDaemon", t, Logger.CRITICAL, (String)statusData.get(0));
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		return collectionLeg1Status;
	}
	
	public int updateTxnCollStatus(ArrayList statusData)
	{      
		ArrayList queries	            = new ArrayList();
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		int result 						= -1;	
		ArrayList<ArrayList<Object>> paramsList       = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList  = new ArrayList<ArrayList<Integer>>();

		query		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		query.append(" UPDATE	TxnAmtCollectionStatusDetails SET		");
		query.append("			collectionLeg1Status	= ?				");
		
		if(!"".equals((String)statusData.get(3)))
		{
			query.append("			, payModeType	= ?						");
		}
		
		query.append(" WHERE	rgtn	= ?								");
		
		if("SUCCESS".equals((String)statusData.get(2)))
			params.add("Y");
		else
			params.add("N");
		
		paramTypes.add(0);	
		
		if(!"".equals((String)statusData.get(3)))
		{
			params.add((String)statusData.get(3));
			paramTypes.add(0);
		}
		
		params.add((String)statusData.get(1));
		paramTypes.add(0);

		try 
		{
			result = repository.executeQuery(query, params, paramTypes, (String)statusData.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnCollStatus", "ProcessTransactionSBDaemon.java", "ProcessTransactionSBDaemon", t, Logger.CRITICAL, (String)statusData.get(0));
			result = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		return result;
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					ProcessTransactionSBDaemon prTxnSBDaemon = new ProcessTransactionSBDaemon();
					
					prTxnSBDaemon.callProcessTransactionSB((String)grpArr[i]);
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "ProcessTransactionSBDaemon.java","ProcessTransactionSBDaemon", t, Logger.CRITICAL);
		}
	}
}
