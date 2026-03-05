package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCustomerRiskLimitController;
import com.api.remitGuru.web.controller.SQLRepositoryController;
import com.api.remitGuru.web.controller.TransactionQueriesController;

public class ProcessPreFicoClearTranscations
{
	boolean errFlag = false;
	String nextAction = "", message = "";
	
	SQLRepositoryController repository = new SQLRepositoryController();
	TransactionQueriesController txnQuriesCntrl = new TransactionQueriesController();
	
	public void processTransaction(String groupId, String rgtn)
	{
		nextAction = "";
		
		ArrayList txnData = new ArrayList();
		try
		{
			txnData = txnQuriesCntrl.getTransactionDtl(groupId, "", rgtn);
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling getTransactionDtl for rgtn :"+rgtn+":", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL, groupId);
		}
		
		if(null != txnData && txnData.size() > 0)
		{
			String [] temp = (String[])txnData.get(0);
			String loginId			=	temp[150] == null ? "" : temp[150];
			String userId			=	temp[53]  == null ? "" : temp[53];
			String programCode		=	temp[26]  == null ? "" : temp[26];
			String sendModeCode		=	temp[8]   == null ? "" : temp[8];
			
			Boolean checkSuspicious = false, checkHoldMaster = false, checkRecovery = false;
			String suspiousQueueStatus = "N", holdQueueStatus = "N", recoveryQueueStatus = "N";
			
			int addResult = addTransactionHoldDtls(groupId, rgtn);
			
			Logger.log("addTransactionHoldDtls addResult :"+addResult +" for rgtn"+rgtn+":", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
			
			if(addResult !=-1)
			{
				ArrayList holdData = new ArrayList();
			
				try
				{
					holdData = getHoldStatustDtl(groupId, rgtn);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling getTransactionDtl for rgtn :"+rgtn+":", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL, groupId);
				}
				
				if(null != holdData && holdData.size() > 0)
				{
					 String [] temp1	 = (String[])holdData.get(0);
					 
					 suspiousQueueStatus	=	temp1[0] == null ? "N" : temp1[0];
					 holdQueueStatus		=	temp1[1] == null ? "N" : temp1[1];
					 recoveryQueueStatus	=	temp1[2] == null ? "N" : temp1[2];
				}
				
				Logger.log("holdData :"+holdData.size() +" suspiousQueueStatus "+suspiousQueueStatus+" holdQueueStatus "+holdQueueStatus+" recoveryQueueStatus "+recoveryQueueStatus+" for rgtn :"+rgtn , "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
				
				if("N".equals(suspiousQueueStatus))
				{
					try
					{
						checkSuspicious = checkForSuspicious(groupId,rgtn);
					}
					catch(Throwable t)
					{
						Logger.log("Error in checkForSuspicious", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL);
					}
					
					if(checkSuspicious == true)
					{
						nextAction = "TXN_HOLD";
					}
					else
					{
						nextAction = "checkForHold";
					}
				}
				else if("H".equals(suspiousQueueStatus))
				{
					nextAction = "TXN_HOLD";
				}
				else
				{
					nextAction = "checkForHold";
				}
				
				Logger.log("After suspicious check :"+nextAction +" checkSuspicious :"+checkSuspicious+" for rgtn :"+rgtn , "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
				
				if("checkForHold".equals(nextAction))
				{
					if("N".equals(holdQueueStatus))
					{
						try
						{
							checkHoldMaster = checkForHoldMaster(groupId,rgtn,loginId);
						}
						catch(Throwable t)
						{
							Logger.log("Error in checkForHoldMaster", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL);
						}
						
						if(checkHoldMaster == true)
						{
							nextAction = "TXN_HOLD";
						}
						else
						{
							nextAction = "checkForRecovery";
						}
					}
					else if("H".equals(holdQueueStatus))
					{
						nextAction = "TXN_HOLD";
					}
					else
					{
						nextAction = "checkForRecovery";
					}
				}
				
				Logger.log("After check for hold :"+nextAction +" checkHoldMaster :"+checkHoldMaster+" for rgtn :"+rgtn , "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
				
				if("checkForRecovery".equals(nextAction))
				{
					if("N".equals(recoveryQueueStatus))
					{
						try
						{
							checkRecovery = checkForRecovery(groupId,rgtn,userId);
						}
						catch(Throwable t)
						{
							Logger.log("Error in checkForHoldMaster", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL);
						}
						
						if(checkRecovery == true)
						{
							nextAction = "TXN_HOLD";
						}
						else
						{
							if("CIP".equals(sendModeCode) && "FER".equals(programCode))
							{
								nextAction = "SWIFT_QUEUE";
							}
							else
							{
								nextAction = "DEAL_UTILIZATION";
							}
							
						}
					}
					else if("H".equals(recoveryQueueStatus))
					{
						nextAction = "TXN_HOLD";
					}	
					else
					{
						if("CIP".equals(sendModeCode) && "FER".equals(programCode))
						{
							nextAction = "SWIFT_QUEUE";
						}
						else
						{
							nextAction = "DEAL_UTILIZATION";
						}
					}
				 }
				
				 Logger.log("After check for recovery :"+nextAction +" checkRecovery :"+checkRecovery+" for rgtn :"+rgtn , "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
			}
		
			ArrayList resultData = new ArrayList();
			
			try
			{
				resultData = getHoldStatustDtl(groupId, rgtn);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling getTransactionDtl for rgtn :"+rgtn+":", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL, groupId);
			}
			
			if(null != resultData && resultData.size() > 0)
			{
				 String [] temp1	 = (String[])resultData.get(0);
				 
				 String strSuspiousQueueStatus	=	temp1[0] == null ? "N" : temp1[0];
				 String strHoldQueueStatus		=	temp1[1] == null ? "N" : temp1[1];
				 String strRecoveryQueueStatus	=	temp1[2] == null ? "N" : temp1[2];
				 
				 if(("Y".equals(strSuspiousQueueStatus) || "N".equals(strSuspiousQueueStatus)) && ("Y".equals(strHoldQueueStatus) || "N".equals(strHoldQueueStatus)) && ("Y".equals(strRecoveryQueueStatus) || "N".equals(strRecoveryQueueStatus)))
				 {
					int updDisbStatusResult = -1;

					updDisbStatusResult = updateTxnStatus(groupId,rgtn, txnData);
						
					Logger.log("updateTxnStatus updDisbStatusResult :"+updDisbStatusResult, "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
				}
			}
			
			if("DEAL_UTILIZATION".equals(nextAction))
			{
				//process for next step
				String dealUtilResult = "";
				
				dealUtilResult = txnDealUtilizationProcess(groupId, rgtn, txnData);
				
				nextAction = dealUtilResult;
				
				Logger.log("Deal Utilization Process dealUtilResult :"+dealUtilResult+": nextAction :"+nextAction+": errFlag :"+errFlag+":", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
			
			}
			else if("SWIFT_QUEUE".equals(nextAction))
			{
				int updDisbStatusResult = -1;

				updDisbStatusResult = updateDAGTxnStatus(groupId,rgtn, txnData);
				
				Logger.log("updateDAGTxnStatus updDisbStatusResult :"+updDisbStatusResult, "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
			}
			else
			{
				Logger.log("No transcation found for process", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO);
			}
			
			if("AMT_COLL".equals(nextAction))
			{
				ProcessAmountArrivedTransaction pamtTxn = new ProcessAmountArrivedTransaction();
				
				if("FEREXP".equals(programCode))
					nextAction = "FIRCO";
				
				pamtTxn.amtArrivedProcessing(groupId, rgtn, txnData,nextAction);
			}
			else if("DFRR_QUEUE".equals(nextAction))
			{
				int updDisbStatusResult = -1;

				updDisbStatusResult = updateTxnStatus(groupId,rgtn, txnData);
				
				Logger.log("updateTxnStatus updDisbStatusResult :"+updDisbStatusResult, "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
			}
			else if("SWIFT_QUEUE".equals(nextAction))
			{
				int updDisbStatusResult = -1;

				updDisbStatusResult = updateDAGTxnStatus(groupId,rgtn, txnData);
				
				Logger.log("updateDAGTxnStatus updDisbStatusResult :"+updDisbStatusResult, "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
			}
			
			Logger.log("final nextAction :"+nextAction+" for rgtn :"+rgtn , "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
		}
	}

	public boolean checkForSuspicious(String groupId, String rgtn)
	{
		boolean isValid = false;			
		
		try
		{
			GroupCustomerRiskLimitController groupCustRiskLimitCntrl = new GroupCustomerRiskLimitController();
			isValid = groupCustRiskLimitCntrl.checkWithBlackListData(groupId, rgtn, "");
			
			if(isValid)
			{
				ArrayList quriesb	                         = new ArrayList();
				ArrayList<ArrayList<Object>> paramsListb      = new ArrayList<ArrayList<Object>>();
				ArrayList<ArrayList<Integer>> paramTypesListb = new ArrayList<ArrayList<Integer>>();
				ArrayList<Object> paramsb		             = new ArrayList<Object>();
				ArrayList<Integer> paramTypesb	             = new ArrayList<Integer>();
				StringBuffer updQryb		                 = new StringBuffer();
				int insertResult		                     = -1;
				String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
				
				updQryb.append(" UPDATE  TransactionStatusDetails SET	");						
				updQryb.append("		statusCode			= '170',	");
				updQryb.append("		updatedBy			= ? ,		");
				updQryb.append("		updateddate			= " + currentdatetime + ",  ");
				updQryb.append("		authorizedBy		= ? ,		");
				updQryb.append("		authorizedDate		= " + currentdatetime + ",  ");
				updQryb.append("		recordStatus		= 'A' 		");
				updQryb.append(" WHERE 									");
				updQryb.append("		rgtn				= ?			");

				paramsb.add("-7");
				paramTypesb.add(0);
				paramsb.add("-7");
				paramTypesb.add(0);
				paramsb.add(rgtn);
				paramTypesb.add(0);
				
				paramsListb.add(paramsb);
				paramTypesListb.add(paramTypesb);

				quriesb.add(updQryb.toString());
				
				paramsb		 = new ArrayList<Object>();
				paramTypesb	 = new ArrayList<Integer>();
				updQryb		 = new StringBuffer();
				
				updQryb.append(" UPDATE  TransactionHoldDtls SET	");						
				updQryb.append("		SuspiousQueue		= 'H'	");
				updQryb.append(" WHERE 								");
				updQryb.append("		rgtn				= ?		");

				paramsb.add(rgtn);
				paramTypesb.add(0);
				
				paramsListb.add(paramsb);
				paramTypesListb.add(paramTypesb);

				quriesb.add(updQryb.toString());
				
				try 
				{
					//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO);
					insertResult = repository.executeBatch(quriesb, paramsListb, paramTypesListb, groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in updateTransactionStatus", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
				}	
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkWithBlackListData()", "TransactionProcessor.java", "Transaction", t, Logger.CRITICAL,groupId);
		}
		
		return isValid;
	}
	
	public Boolean checkForRecovery(String groupId, String rgtn, String loginId) 
	{
		ArrayList quriesb	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsListb      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesListb = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> paramsb		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypesb	             = new ArrayList<Integer>();
		StringBuffer updQryb		                 = new StringBuffer();
		int insertResult		                     = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		Boolean checkRecovery = false;
		
		ArrayList recoveryData = new ArrayList();
		ArrayList recoveryMatch = new ArrayList();
		recoveryData.add(groupId);
		recoveryData.add(rgtn);
		recoveryData.add(loginId);
		
		GroupCustomerRiskLimitController groupCustRiskLimitCntrl = new GroupCustomerRiskLimitController();
		
		try
		{
			recoveryMatch = groupCustRiskLimitCntrl.getRecoveryMasterDtls(recoveryData);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecoveryMasterDtls", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL);
		}

		if(recoveryMatch != null && recoveryMatch.size() > 0)	
		{
			String[] temp = (String[]) recoveryMatch.get(0);
			
			BigDecimal dueAmount =  new BigDecimal(temp[2] == null ? "0.0" : temp[2]);
			
			Logger.log("dueAmount :"+dueAmount, "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO);
			
			if(dueAmount.compareTo(BigDecimal.ZERO) == 1)
			{
				updQryb.append(" UPDATE  TransactionStatusDetails SET	");						
				updQryb.append("		statusCode			= '190',	");
				updQryb.append("		updatedBy			= ? ,		");
				updQryb.append("		updateddate			= " + currentdatetime + ",  ");
				updQryb.append("		authorizedBy		= ? ,		");
				updQryb.append("		authorizedDate		= " + currentdatetime + ",  ");
				updQryb.append("		recordStatus		= 'A' 		");
				updQryb.append(" WHERE 									");
				updQryb.append("		rgtn				= ?			");
		
				paramsb.add("-7");
				paramTypesb.add(0);
				paramsb.add("-7");
				paramTypesb.add(0);
				paramsb.add(rgtn);
				paramTypesb.add(0);
				
				paramsListb.add(paramsb);
				paramTypesListb.add(paramTypesb);
		
				quriesb.add(updQryb.toString());
				
				paramsb		 = new ArrayList<Object>();
				paramTypesb	 = new ArrayList<Integer>();
				updQryb		 = new StringBuffer();
				
				updQryb.append(" UPDATE  TransactionHoldDtls SET	");						
				updQryb.append("		RecoveryQueue		= 'H'	");
				updQryb.append(" WHERE 								");
				updQryb.append("		rgtn				= ?		");
		
				paramsb.add(rgtn);
				paramTypesb.add(0);
				
				paramsListb.add(paramsb);
				paramTypesListb.add(paramTypesb);
				
				quriesb.add(updQryb.toString());
				
				try 
				{
					//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO);
					insertResult = repository.executeBatch(quriesb, paramsListb, paramTypesListb, groupId);
				}
				catch(Throwable t)
				{
					Logger.log("Error in updateTransactionStatus", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
				}
			}
		}
	
		if(insertResult != -1)
			checkRecovery = true;
		
		return checkRecovery;
	}

	public Boolean checkForHoldMaster(String groupId, String rgtn, String loginId) 
	{ 
		GroupCustomerRiskLimitController  groupcustlimitCtrl = new GroupCustomerRiskLimitController();
		ArrayList holdData = new ArrayList();
		ArrayList HoldMatch = new ArrayList();
		holdData.add(groupId);
		holdData.add(rgtn);
		holdData.add(loginId);
		
		Boolean checkHold = false;
		
		try
		{
			HoldMatch = groupcustlimitCtrl.getHoldMasterDtls(holdData);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getHoldMasterDtls()", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL);
		}

		if(HoldMatch != null && HoldMatch.size() > 0)	
		{
			ArrayList quriesb	                         = new ArrayList();
			ArrayList<ArrayList<Object>> paramsListb      = new ArrayList<ArrayList<Object>>();
			ArrayList<ArrayList<Integer>> paramTypesListb = new ArrayList<ArrayList<Integer>>();
			ArrayList<Object> paramsb		             = new ArrayList<Object>();
			ArrayList<Integer> paramTypesb	             = new ArrayList<Integer>();
			StringBuffer updQryb		                 = new StringBuffer();
			int insertResult		                     = -1;
			String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
			
			updQryb.append(" UPDATE  TransactionStatusDetails SET	");						
			updQryb.append("		statusCode			= '130',	");
			updQryb.append("		updatedBy			= ? ,		");
			updQryb.append("		updateddate			= " + currentdatetime + ",  ");
			updQryb.append("		authorizedBy		= ? ,		");
			updQryb.append("		authorizedDate		= " + currentdatetime + ",  ");
			updQryb.append("		recordStatus		= 'A' 		");
			updQryb.append(" WHERE 									");
			updQryb.append("		rgtn				= ?			");

			paramsb.add("-7");
			paramTypesb.add(0);
			paramsb.add("-7");
			paramTypesb.add(0);
			paramsb.add(rgtn);
			paramTypesb.add(0);
			
			paramsListb.add(paramsb);
			paramTypesListb.add(paramTypesb);

			quriesb.add(updQryb.toString());
			
			paramsb		 = new ArrayList<Object>();
			paramTypesb	 = new ArrayList<Integer>();
			updQryb		 = new StringBuffer();
			
			updQryb.append(" UPDATE  TransactionHoldDtls SET	");						
			updQryb.append("		HoldQueue			= 'H'	");
			updQryb.append(" WHERE 								");
			updQryb.append("		rgtn				= ?		");

			paramsb.add(rgtn);
			paramTypesb.add(0);
			
			paramsListb.add(paramsb);
			paramTypesListb.add(paramTypesb);
			
			quriesb.add(updQryb.toString());
			try 
			{
				//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO);
				insertResult = repository.executeBatch(quriesb, paramsListb, paramTypesListb, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTransactionStatus", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
			}	
			
			if(insertResult != -1)
				checkHold = true;
		}	
		
		return checkHold;
	}
	
	public ArrayList getHoldStatustDtl(String groupId, String rgtnList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		query.append(" SELECT							");
		query.append("		SuspiousQueue,	 			");
		query.append("		HoldQueue, 					");
		query.append("		RecoveryQueue 				");
		query.append(" FROM								");
		query.append("		TransactionHoldDtls			");
		query.append(" WHERE							");
		query.append(" 		groupId = ?					");
		
		params.add(groupId);
		paramTypes.add(0);

		String [] rgtnListArr = rgtnList.split(",");
		
		if(rgtnListArr.length > 0)
		{
			query.append(" AND ( rgtn IN	( ");

			for(int count = 0 ; count < rgtnListArr.length ; count++)
			{
				if(count == (rgtnListArr.length-1))	
					query.append("? )	");
				else if((count+1) % 999 == 0)
					query.append("? ) OR	rgtn	IN ( ");
				else
					query.append("?, ");
		
				params.add(rgtnListArr[count]);
				paramTypes.add(0);
			}
			
			query.append("  	)								");
		}

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getHoldStatustDtl", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}
		
		return result;
	}
	
	public int addTransactionHoldDtls(String groupId, String rgtn)
	{
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer insQry		                    = new StringBuffer();	
		int inserResult 							= -1;
		
		try
		{
			int result = checkTransactionHoldDtls(rgtn, groupId);
			
			if(result != -9)
			{
				insQry.append(" INSERT INTO TransactionHoldDtls (	");
				insQry.append(" 	groupId,						");
				insQry.append(" 	rgtn,							");
				insQry.append(" 	SuspiousQueue,					");
				insQry.append(" 	HoldQueue,						");
				insQry.append(" 	RecoveryQueue					");
				insQry.append(" 	) VALUES  (                     ");
				insQry.append(" 		?,							");//groupId
				insQry.append(" 		?,							");//rgtn
				insQry.append(" 		'N',						");//SuspiousQueue
				insQry.append(" 		'N',						");//HoldQueue
				insQry.append(" 		'N'							");//RecoveryQueue
				insQry.append(" 		)						    ");
			
				params.add(groupId);//groupId
				paramTypes.add(0);
				params.add(rgtn);//rgtn
				paramTypes.add(0);
				
				inserResult = repository.executeQuery(insQry, params, paramTypes, groupId);
			}
			else
			{
				inserResult = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addTransactionHoldDtls", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL,groupId);
			inserResult = -1;
		}
		finally
		{
			insQry 	   = null;
			params     = null;
			paramTypes = null;
		}		
		return inserResult;
	}
	
	public int checkTransactionHoldDtls(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result                      = -1;
	
		StringBuffer selectRecordQry = new StringBuffer();
	
		selectRecordQry.append(" SELECT						");
		selectRecordQry.append("	rgtn					");//0
		selectRecordQry.append(" FROM						");
		selectRecordQry.append("	TransactionHoldDtls 	");
		selectRecordQry.append(" WHERE 	rgtn = ?		    ");
		selectRecordQry.append(" AND 	groupId = ?			");
		
		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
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
			Logger.log("Error in checkTransactionHoldDtls", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL);
			recordData = null;
			result = -1;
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
	
	/************** Deal Utilization section starts ********************************/
	public String txnDealUtilizationProcess(String groupId, String rgtn, ArrayList txnData)
	{
		String nextAction = "";
		try
		{
			if(null != txnData && txnData.size() > 0)
			{
				String roleId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", sendAmount = "", convRate = "",
						intCountryCode = "", intCurrencyCode = "", intAmount = "", intConvRate = "",
						agencyId = "", branchId = "", agentId = "" , p_txnType = "TB", p_noopDay = "",programCode = "", sendModeCode = "",
						statusCode = "", subStatusCode = "", sendUserId = "", sendLoginId = "", txnRefNo = "", closeReason = "Payment Not Done",
						amtArriveCloseSubStatus = "30101";
				
				String dealToStatusCode = "";
				
				String [] temp	= (String [])txnData.get(0);
				
				roleId 				= temp[59] == null ? "" : temp[59];
				sendUserId 			= temp[53] == null ? "" : temp[53];
				txnRefNo			= temp[35] == null ? "" : temp[35];
				sendCountryCode 	= temp[5] == null ? "" : temp[5];
				sendCurrencyCode 	= temp[6] == null ? "" : temp[6];
				recvCountryCode 	= temp[24] == null ? "" : temp[24];
				recvCurrencyCode 	= temp[25] == null ? "" : temp[25];
				sendAmount 			= temp[87] == null ? "" : temp[87];//only for Deal calculation
				convRate			= temp[65] == null ? "" : temp[65];
				
				intCountryCode 		= temp[63] == null ? "" : temp[63];
				intCurrencyCode		= temp[64] == null ? "" : temp[64];
				intAmount	 		= temp[56] == null ? "" : temp[56];
				intConvRate 		= temp[57] == null ? "" : temp[57];
				
				agencyId 			= temp[60] == null ? "" : temp[60];
				branchId 			= temp[61] == null ? "" : temp[61];
				agentId 			= temp[62] == null ? "" : temp[62];
				
				statusCode 			= temp[1] == null ? "" : temp[1];
				subStatusCode		= temp[22] == null ? "" : temp[22];
				programCode			= temp[26] == null ? "" : temp[26];
				sendModeCode			= temp[8] == null ? "" : temp[8];
				
				if(!"181".equals(statusCode))
				{
					DealBookingUtil dbl = new DealBookingUtil();
	
					String p_credDealId = "0", p_claimType = "D", p_remarks = "Amount Arrived", 
							p_credenceRate_S = "0", p_credenceRate_I = "0", p_sendInterimCreditFlag = "", interimFlag="Y";
					
					com.api.remitGuru.component.util.RGUtil rg = new com.api.remitGuru.component.util.RGUtil();
					p_noopDay = rg.getCurrentDayType(sendCountryCode, recvCountryCode, groupId);
	
					ArrayList resultData = new ArrayList();
					ArrayList<String> bookingData = new ArrayList<String>();
					
					dbl.setGroupId(groupId);
					dbl.setAgencyId(agencyId);
					dbl.setBranchId(branchId);
					dbl.setAgentId(agentId);
					dbl.setUpdatedBy("-7");	//p_updatedBy);
					dbl.setUpdatedByUlid("-33"); //p_updBy_Ulid);
					dbl.setSendCountryCode(sendCountryCode);
					dbl.setSendCurrencyCode(sendCurrencyCode);
					dbl.setInterimCountryCode(intCountryCode);
					dbl.setInterimCurrencyCode(intCurrencyCode);
					dbl.setRecvCountryCode(recvCountryCode);
					dbl.setRecvCurrencyCode(recvCurrencyCode);
					dbl.setTxnType(p_txnType);
					dbl.setClaimType(p_claimType);
					dbl.setRemarks(p_remarks);
					dbl.setSendAmount(sendAmount);
					dbl.setCredenceRate_S(p_credenceRate_S);
					dbl.setCredenceRate_I(p_credenceRate_I);
					dbl.setSendInterimCreditFlag(p_sendInterimCreditFlag);
					dbl.setNoopDay(p_noopDay);
					dbl.setUniqueRefNo(rgtn);
					dbl.setCredDealId(p_credDealId); //credDealId);
					dbl.setIntAmount(intAmount);
					dbl.setInterimFlag(interimFlag);
	
					
					boolean flag = dbl.bookDeal();
					
					Logger.log("flag :"+flag+" for rgtn :"+rgtn+": programCode :"+programCode+":" , "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
					
					if(flag)
					{
						message = "Deal Utilization Successful";
						
						if("FEREXP".equals(programCode))
						{
							nextAction = "AMT_COLL";
						}
						else if("CIP".equals(sendModeCode) && "FER".equals(programCode))
						{
							nextAction = "DAG_QUEUE";//"Transaction Verification";
						}
						else
						{	
							nextAction = "AMT_COLL";
						}
						
						dealToStatusCode = "181";
					}
					else
					{
						errFlag = true;
						message = "Deal Utilization Failed";
						nextAction = "Deal Exception queue";
						dealToStatusCode = "182";
					}
					
					int dealTxnStatusUpdRes = -1;
					
					try
					{
						ArrayList txnInfo = new ArrayList();
						txnInfo.add(groupId);
						txnInfo.add(rgtn);
						txnInfo.add(dealToStatusCode);
						txnInfo.add("-7");
						txnInfo.add("-33");
						txnInfo.add("201");//from statusCode
						dealTxnStatusUpdRes = updateDealUtilizationTxnStatus(txnInfo);
					}
					catch(Throwable t)
					{
						Logger.log("Error while updating deal utilization txn status for rgtn :"+rgtn+":" , "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL, groupId);
					}
					
					if(dealTxnStatusUpdRes < 1)
					{
						errFlag = true;
						message = "Deal Utilization Txn Status Update Failed";
						nextAction = "Deal Exception queue";
					}
					
					Logger.log("Update deal utilization txn status for rgtn :"+rgtn+": dealTxnStatusUpdRes :"+dealTxnStatusUpdRes+":" , "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
				}
				else
				{
					if("FEREXP".equals(programCode))
					{
						nextAction = "AMT_COLL";
					}
					else if("CIP".equals(sendModeCode) && "FER".equals(programCode))
					{
						nextAction = "DAG_QUEUE";
					}
					else
					{	
						nextAction = "AMT_COLL";
					}
				}
				
				Logger.log("Update deal utilization txn status for rgtn :"+rgtn+": nextAction :"+nextAction+":" , "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while deal utilization for rgtn :"+rgtn+":" , "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL, groupId);
		}
		
		return nextAction;
	}
	
	public int updateDealUtilizationTxnStatus(ArrayList txnInfo)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = new ArrayList<Object>();
		ArrayList<Integer> paramTypes	             = new ArrayList<Integer>();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 4;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnInfo.get(0));
		
		try
		{
		
			updQry		= new StringBuffer();

			updQry.append(" DELETE FROM TransactionStatusDetails	"); 
			updQry.append(" WHERE							");
			updQry.append(" 	rgtn	IN	("+ ((String)txnInfo.get(1)) +")	");
			updQry.append(" AND	recordStatus  = 'U'				");

			quries.add(updQry.toString());

			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updQry		= new StringBuffer();

			updQry.append(" UPDATE	 TransactionStatusDetails	SET	"); 
			updQry.append("		   statusCode = ?,			"); 
			updQry.append("		   updatedBy	= ? ,		"); 
			updQry.append("		   updatedDate	= " + currentdatetime + ",	");
			updQry.append("		   updatedUlId	= ? ,		");
			updQry.append("		   dealUtilzeDate= " + currentdatetime + "	");
			updQry.append(" WHERE							");
			updQry.append(" rgtn IN	("+ (((String)txnInfo.get(1))) +")	");
			//updQry.append(" AND statusCode = ?				");
			updQry.append(" AND recordStatus = 'A'			");


			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(2));//toStatusCode
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(4));//updatedUlId
			paramTypes.add(0);
			//params.add((String)txnInfo.get(5));//fromStatusCode
			//paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			Logger.log("updateTransactionStatus : "+ updQry.toString() +  "  \n  params : "  + params , "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", null, Logger.INFO, (String)txnInfo.get(0));
			
			insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnInfo.get(0));
			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL, (String)txnInfo.get(0));
			insertResult = -1;
		}
		finally
		{
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	/************** Deal Utilization section ends ********************************/
	
	public int updateTxnStatus(String groupId, String rgtn, ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		StringBuffer updQry				= new StringBuffer();
		int result 						= -1;	
		
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		String convRate = "",recvAmount = "",mandateType ="";
		
		if(null != txnData && txnData.size() > 0)
		{
			String [] temp	= (String [])txnData.get(0);

			convRate			= temp[65] == null ? "" : temp[65];
			recvAmount			= temp[23] == null ? "" : temp[23];
			mandateType			= temp[54] == null ? "" : temp[54];
		}
		
		updQry		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		updQry.append(" UPDATE  TransactionStatusDetails SET ");						
		updQry.append("		statusCode			= '110',	");
		updQry.append("		authorizedBy		= ? ,		");
		updQry.append("		authorizedDate		= " + currentdatetime + ", ");
		updQry.append("		updatedBy			= ? ,		");
		updQry.append("		updatedDate			= " + currentdatetime + ", ");
		updQry.append("		amtCalculated		= "+recvAmount+" ,  		");			//	      amtCalculated,			
		updQry.append("		payAmount			= "+recvAmount+" ,  	");			//	      payAmount,					
		updQry.append("		conversionRate		= "+convRate+" ,  		");			//	      conversionRate,	
		updQry.append("		conversionRateApplied = "+convRate+" ,  		");			//	      conversionRateApplied,	
		updQry.append("		mandateType			= '"+mandateType+"'   	");			//	      mandateType,
		updQry.append("	WHERE 							");
		updQry.append("		rgtn				= ?		");
		updQry.append("	AND	recordStatus		= 'A'	");
		
		params.add("-7");
		paramTypes.add(0);
		params.add("-7");
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		
		quries.add(updQry.toString());

		paramsList.add(params);
		paramTypesList.add(paramTypes);

		try 
		{
			result = repository.executeBatch(quries, paramsList, paramTypesList, groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnStatus", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL,groupId);
			result = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updQry          = null;
		}
		
		return result;
	}
	
	public int updateDAGTxnStatus(String groupId, String rgtn, ArrayList txnData)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		StringBuffer updQry				= new StringBuffer();
		int result 						= -1;	
	
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		updQry		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		updQry.append(" UPDATE  TransactionStatusDetails SET ");						
		updQry.append("		statusCode			= '112',	");
		updQry.append("		authorizedBy		= ? ,		");
		updQry.append("		authorizedDate		= " + currentdatetime + ", ");
		updQry.append("		updatedBy			= ? ,		");
		updQry.append("		updatedDate			= " + currentdatetime + "  ");
		updQry.append("	WHERE 							");
		updQry.append("		rgtn				= ?		");
		updQry.append("	AND	recordStatus		= 'A'	");
		
		params.add("-7");
		paramTypes.add(0);
		params.add("-7");
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try 
		{
			result = repository.executeQuery(updQry, params, paramTypes, groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in updateTxnStatus", "ProcessPreFicoClearTranscations.java", "ProcessPreFicoClearTranscations", t, Logger.CRITICAL,groupId);
			result = -1;
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			updQry          = null;
		}
		
		return result;
	}
}
