package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.CountryController;
import com.api.remitGuru.web.controller.EODController;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.GroupRiskLimitController;
import com.api.remitGuru.web.controller.SQLRepositoryController;

public class ProcessAmountArrivedTransaction {
	
	boolean errFlag = false;
	String nextAction = "", message = "";
	
	SQLRepositoryController repository = new SQLRepositoryController();
	EODController eodCntrl = new EODController();
	ArrayList serviceTaxData = new ArrayList();
	
	public void amtArrivedProcessing(String groupId, String rgtn, ArrayList txnData,String lastNextAction)
	{
		String fircoResult = "";
		
		ArrayList result = new ArrayList();
		
		Logger.log("amtArrivedProcessing groupId :"+groupId+": lastNextAction :"+lastNextAction+": rgtn :"+rgtn+":", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);

		if("DAG_QUEUE".equals(lastNextAction))
		{
			if(null != txnData && txnData.size() > 0)
			{
				String [] temp = (String[])txnData.get(0);
				
				String sendAmount 		= temp[7] == null ? "" : temp[7];
				String sendCountryCode 	= temp[5] == null ? "" : temp[5];
				String sendCurrencyCode = temp[6] == null ? "" : temp[6];
				String recvCountryCode 	= temp[24] == null ? "" : temp[24];
				String recvCurrencyCode = temp[25] == null ? "" : temp[25];
				String sendModeCode		= temp[8] == null ? "" : temp[8];
				String mandateType		= temp[54] == null ? "" : temp[54];
				String recvMicr			= temp[73] == null ? "" : temp[73];
				String programCode		= temp[26] == null ? "" : temp[26];
				String convSendAmount	= temp[87] == null ? "" : temp[87];
				String recvAcctype		= temp[19] == null ? "" : temp[19];
				String sendUserId 			= temp[53] == null ? "" : temp[53];
				
				/*ArrayList txnAAData = new ArrayList<String>();
				int resultAmtArrived = -1;
				
				txnAAData.add("-7");	//0
				txnAAData.add(groupId);	//1
				txnAAData.add(rgtn);//2		
				txnAAData.add(sendAmount);//3
				txnAAData.add("A");//4
				txnAAData.add("");//5
				txnAAData.add(sendCountryCode);//6
				*/
		
				try
				{
					//resultAmtArrived = updateTxnAmtCollectionStatusSTP(txnAAData); //txnReconciliationCntrl
		
				//	Logger.log("after AmtArrived updateTxnReconMaker resultAmtArrived : " + resultAmtArrived + " : " + groupId + " : " +  rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
					
					int resultAmtArrived = 1;
					if(resultAmtArrived > 0)
					{
						message = "Amount Arrived Successful";
						nextAction = "TXN_RECON";
					}
					else
					{
						errFlag = true;
						message = "Amount Arrived Failed";
						nextAction = "Amount Arrived Failed";
					}
					
					if("TXN_RECON".equals(nextAction))
					{
						ArrayList txnReconData = new ArrayList();
	
						int reconResult = -1;
						
						txnReconData.add("-7");//0				updated By SYSTEM
						txnReconData.add(groupId);//1
						txnReconData.add(sendCountryCode);//2
						txnReconData.add(sendCurrencyCode);//3
						txnReconData.add(sendModeCode);//4
						txnReconData.add(recvCountryCode);//5
						txnReconData.add(recvCurrencyCode);//6
						txnReconData.add("123");//7				from status 152
						txnReconData.add(rgtn);//8		
						txnReconData.add("A");//9		
						txnReconData.add("201");//10			to status
						txnReconData.add(sendAmount);//11
						txnReconData.add(sendUserId);//12	
						txnReconData.add("-7");//13	
						txnReconData.add("2");//14
						txnReconData.add(mandateType);//15
						txnReconData.add(recvMicr);//16
						txnReconData.add(recvAcctype);//17
						txnReconData.add(programCode);//18
						txnReconData.add(convSendAmount);//19
	
						try
						{
							reconResult = updateTxnReconSTP(txnReconData); //txnReconciliationCntrls
							Logger.log("after 123 updateTxnReconMaker result201 :" + reconResult + ":" + groupId + ":" +  rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
							
							if(reconResult != -1)
							{
								message = "Transaction Recon Successful";
								if("DAG_QUEUE".equals(lastNextAction))
									nextAction = "DFRR_QUEUE";
								else
									nextAction = "FIRCO";
							}
						}
						catch(Throwable t)
						{
							message = "Transaction Recon Failed";
							errFlag = true;
							Logger.log("Error: Record Not Added. "+ " : " + groupId + " : " +  rgtn, "ProcessAmountArrivedTransaction.jsp", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, groupId);
						}
					}
				}
				catch(Exception t)
				{
					message = "Amount Arrived failed";
					errFlag = true;
		
					Logger.log("Error: AmtArrived Record Not Added. "+ " : " + groupId + " : " +  rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL);
				}
				
				Logger.log("after amtArrivedProcessing nextAction :" + nextAction+ " for rgtn : " + rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
				
				if("FIRCO".equals(nextAction))
				{
					try
					{
						HashMap<String, String> rgtnKycStatusMap = new HashMap<String, String>();
						FircosoftContinuityWrite fircCntWrite = new FircosoftContinuityWrite();
						rgtnKycStatusMap = fircCntWrite.sendToFircosoft_KYC(groupId, rgtn,"POST");
						Logger.log("Send to Firco Continuty Result :" + rgtnKycStatusMap+": for groupId : "+groupId + " rgtn : " + rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
						
						fircoResult = "Sent";
					}
					catch(Throwable t)
					{
						fircoResult = "Sent Fail";
						Logger.log("Error iSend to Firco Continuty  groupId :"+groupId+" rgtn : " + rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, groupId);
					}
				}
				else if("DFRR_QUEUE".equals(nextAction))
				{
					int updDisbStatusResult = -1;

					updDisbStatusResult = updateTxnStatus(groupId,rgtn);
					
					Logger.log("updateTxnStatus updDisbStatusResult :"+updDisbStatusResult, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
				}
				
				Logger.log("Firco Continuty Process fircoResult :"+fircoResult+": nextActon :"+nextAction+": errFlag :"+errFlag+":", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
			}
		}
		else if("FIRCO".equals(lastNextAction))
		{
			try
			{
				HashMap<String, String> rgtnKycStatusMap = new HashMap<String, String>();
				FircosoftContinuityWrite fircCntWrite = new FircosoftContinuityWrite();
				rgtnKycStatusMap = fircCntWrite.sendToFircosoft_KYC(groupId, rgtn,"POST");
				Logger.log("Send to Firco Continuty Result :" + rgtnKycStatusMap+": for groupId : "+groupId + " rgtn : " + rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
				
				fircoResult = "Sent";
			}
			catch(Throwable t)
			{
				fircoResult = "Sent Fail";
				Logger.log("Error iSend to Firco Continuty  groupId :"+groupId+" rgtn : " + rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, groupId);
			}
		}
		else
		{	
			int achVeriCnt = EnvProperties.getPropertyValue("ACH_VERI_COUNT") == null ? Integer.parseInt("5") : Integer.parseInt(EnvProperties.getPropertyValue("ACH_VERI_COUNT"));
			
			String txnAmtArrivedStatus = "N"; int amtReceviedDay = 0;
			
			result = checkTxnAmtArrivedStatus(groupId,rgtn);
			
			if(result != null && result.size() > 0)
			{
				String [] temp = (String[])result.get(0);
				
				txnAmtArrivedStatus	= temp[0] == null ? "" : temp[0];
				amtReceviedDay = Integer.parseInt(temp[2] == null ? "0" : temp[2]);
				
				if(null == txnAmtArrivedStatus)
					txnAmtArrivedStatus = "N";
			}
			
			Logger.log("achVeriCnt :" + achVeriCnt + " txnAmtArrivedStatus : " + txnAmtArrivedStatus +  " amtReceviedDay : " + amtReceviedDay + " rgtn :" +  rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
			
			if("Y".equals(txnAmtArrivedStatus) && amtReceviedDay >= achVeriCnt)
			{
				if(null != txnData && txnData.size() > 0)
				{
					String [] temp = (String[])txnData.get(0);
					
					String sendAmount 		= temp[7] == null ? "" : temp[7];
					String sendCountryCode 	= temp[5] == null ? "" : temp[5];
					String sendCurrencyCode = temp[6] == null ? "" : temp[6];
					String recvCountryCode 	= temp[24] == null ? "" : temp[24];
					String recvCurrencyCode = temp[25] == null ? "" : temp[25];
					String sendModeCode		= temp[8] == null ? "" : temp[8];
					String mandateType		= temp[54] == null ? "" : temp[54];
					String recvMicr			= temp[73] == null ? "" : temp[73];
					String programCode		= temp[26] == null ? "" : temp[26];
					String convSendAmount	= temp[87] == null ? "" : temp[87];
					String recvAcctype		= temp[19] == null ? "" : temp[19];
					String sendUserId 			= temp[53] == null ? "" : temp[53];
					
					ArrayList txnAAData = new ArrayList<String>();
					int resultAmtArrived = -1;
					
					txnAAData.add("-7");	//0
					txnAAData.add(groupId);	//1
					txnAAData.add(rgtn);//2		
					txnAAData.add(sendAmount);//3
					txnAAData.add("A");//4
					txnAAData.add("");//5
					txnAAData.add(sendCountryCode);//6
			
					try
					{
						resultAmtArrived = updateTxnAmtCollectionStatusSTP(txnAAData); //txnReconciliationCntrl
			
						Logger.log("after AmtArrived updateTxnReconMaker resultAmtArrived : " + resultAmtArrived + " : " + groupId + " : " +  rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
						
						if(resultAmtArrived > 0)
						{
							message = "Amount Arrived Successful";
							nextAction = "TXN_RECON";
						}
						else
						{
							errFlag = true;
							message = "Amount Arrived Failed";
							nextAction = "Amount Arrived Failed";
						}
						
						if("TXN_RECON".equals(nextAction))
						{
							ArrayList txnReconData = new ArrayList();
		
							int reconResult = -1;
							
							txnReconData.add("-7");//0				updated By SYSTEM
							txnReconData.add(groupId);//1
							txnReconData.add(sendCountryCode);//2
							txnReconData.add(sendCurrencyCode);//3
							txnReconData.add(sendModeCode);//4
							txnReconData.add(recvCountryCode);//5
							txnReconData.add(recvCurrencyCode);//6
							txnReconData.add("123");//7				from status 152
							txnReconData.add(rgtn);//8		
							txnReconData.add("A");//9		
							txnReconData.add("201");//10			to status
							txnReconData.add(sendAmount);//11
							txnReconData.add(sendUserId);//12	
							txnReconData.add("-7");//13	
							txnReconData.add("2");//14
							txnReconData.add(mandateType);//15
							txnReconData.add(recvMicr);//16
							txnReconData.add(recvAcctype);//17
							txnReconData.add(programCode);//18
							txnReconData.add(convSendAmount);//19
		
							try
							{
								reconResult = updateTxnReconSTP(txnReconData); //txnReconciliationCntrls
								Logger.log("after 123 updateTxnReconMaker result201 :" + reconResult + ":" + groupId + ":" +  rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
								
								if(reconResult != -1)
								{
									message = "Transaction Recon Successful";
									nextAction = "FIRCO";
								}
							}
							catch(Throwable t)
							{
								message = "Transaction Recon Failed";
								errFlag = true;
								Logger.log("Error: Record Not Added. "+ " : " + groupId + " : " +  rgtn, "ProcessAmountArrivedTransaction.jsp", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, groupId);
							}
						}
					}
					catch(Exception t)
					{
						message = "Amount Arrived failed";
						errFlag = true;
			
						Logger.log("Error: AmtArrived Record Not Added. "+ " : " + groupId + " : " +  rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL);
					}
					
					Logger.log("after amtArrivedProcessing nextAction :" + nextAction+ " for rgtn : " + rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
					
					if("FIRCO".equals(nextAction))
					{
						try
						{
							HashMap<String, String> rgtnKycStatusMap = new HashMap<String, String>();
							FircosoftContinuityWrite fircCntWrite = new FircosoftContinuityWrite();
							rgtnKycStatusMap = fircCntWrite.sendToFircosoft_KYC(groupId, rgtn,"POST");
							Logger.log("Send to Firco Continuty Result :" + rgtnKycStatusMap+": for groupId : "+groupId + " rgtn : " + rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
							
							fircoResult = "Sent";
						}
						catch(Throwable t)
						{
							fircoResult = "Sent Fail";
							Logger.log("Error iSend to Firco Continuty  groupId :"+groupId+" rgtn : " + rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, groupId);
						}
					}
					
					Logger.log("Firco Continuty Process fircoResult :"+fircoResult+": nextActon :"+nextAction+": errFlag :"+errFlag+":", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
				}
			}
			else
			{
				Logger.log("txnAmtArrivedStatus :"+txnAmtArrivedStatus+" , Amount arrived pending for rgtn :" + rgtn, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
			}
		}
	}

	//need to update it as per amtArrive jsp page
	public int updateTxnAmtCollectionStatusSTP(ArrayList txnData)
	{
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer insQry		                     = new StringBuffer();
		StringBuffer updQry		                     = new StringBuffer();
		int dataArrayStart							 = 2;
		int insertResult		                     = -1;		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{
			for(int x=dataArrayStart; x < txnData.size(); x = x+5)
			{
				int dupResult = -1;
				
				dupResult = getTxnAmtCollectionExist((String)txnData.get(1),(String)txnData.get(x));
				
				if(dupResult == -1)
				{
					insQry		= new StringBuffer();
	
					insQry.append(" INSERT INTO  TxnAmtCollectionStatusDetails ( ");
					insQry.append("		rgtn,					");		
					insQry.append("		amount,					");		
					insQry.append("		status,					");		
					insQry.append("		createdBy,				");	
					insQry.append("		createdDate,			");
					insQry.append("		authorizedBy,			");
					insQry.append("		authorizedDate,			");
					insQry.append("		amtArrivedDate,			");
					insQry.append("		amtArrivedDate_tz,		");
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
					insQry.append("	GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? ,  ");//amtArrivedDate
					insQry.append("	?,			");
					insQry.append("	'PG')		");
	
					quries.add(insQry.toString());
	
					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
						
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					params.add((String)txnData.get(x+1));
					paramTypes.add(0);
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					
					//time zone wise date update
					ArrayList countryInfo = new ArrayList();
					CountryController countryCntrl = new CountryController();
					String timeZone_tz = "India Standard Time";
					String SendCountryCode = (String)txnData.get(x+4);
					
					try
					{
						countryInfo = countryCntrl.getCountryDetails(SendCountryCode,(String)txnData.get(1));
					}
					catch(Throwable t)
					{
						Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
					}
					
					if(countryInfo != null && countryInfo.size() > 0)
					{
						String [] temp	= (String [])countryInfo.get(0);			 
						timeZone_tz		= (temp[9] == null) ? "India Standard Time" : temp[9];
						String timeZone_tz_temp = timeZone_tz;
						
						CurrentThreadRequest.set(attributes -> { 
							attributes.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz_temp);
						});
					}
					
					if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
						timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
					
					params.add(timeZone_tz);
					paramTypes.add(0);
					params.add((String)txnData.get(x+3));
					paramTypes.add(0);
						
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				else
				{
					insQry		= new StringBuffer();

					insQry.append(" UPDATE  TxnAmtCollectionStatusDetails SET	");
					insQry.append("		authorizedBy		= ? ,		");
					insQry.append("		authorizedDate		= " + currentdatetime + ", ");
					insQry.append("		amtArrivedDate		= " + currentdatetime + ",	");
					insQry.append("		amtArrivedDate_tz	= GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ?	");
					insQry.append("	WHERE 								");
					insQry.append("		rgtn				= ?			");
					
					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					//time zone wise date update
					ArrayList countryInfo = new ArrayList();
					CountryController countryCntrl = new CountryController();
					String timeZone_tz = "India Standard Time";
					String SendCountryCode = (String)txnData.get(x+4);
					
					try
					{
						countryInfo = countryCntrl.getCountryDetails(SendCountryCode,(String)txnData.get(1));
					}
					catch(Throwable t)
					{
						Logger.log("4032-1 ERROR: getCountryDetails() webAPI: ", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
					}
					
					if(countryInfo != null && countryInfo.size() > 0)
					{
						String [] temp	= (String [])countryInfo.get(0);			 
						timeZone_tz		= (temp[9] == null) ? "India Standard Time" : temp[9];
						String timeZone_tz_temp = timeZone_tz;
						
						CurrentThreadRequest.set(attributes -> { 
							attributes.put(RequestAttributeTypes.TIMEZONE_TZ,timeZone_tz_temp);
						});
					}
					
					if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
						timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
					
					params.add(timeZone_tz);
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
						
					paramsList.add(params);
					paramTypesList.add(paramTypes);
				}
				
				updQry		= new StringBuffer();

				updQry.append(" UPDATE  TransactionStatusDetails SET	");
				updQry.append("		statusCode			= '123',	");
				updQry.append("		updatedBy			= ? ,		");
				updQry.append("		updatedDate			= " + currentdatetime + ", ");
				updQry.append("		authorizedBy		= ? ,		");
				updQry.append("		authorizedDate		= " + currentdatetime + ", ");
				updQry.append("		amtArrived			= ? ,		");
				updQry.append("		amtArrivedDate		= " + currentdatetime + "	");
				updQry.append("	WHERE 								");
				updQry.append("		rgtn				= ?			");
				updQry.append("	AND	recordStatus		= 'A'		");
				//updQry.append("	AND	statusCode			in ('101','107','105') ");  // 101 for online and 107 for branch

				quries.add(updQry.toString());

				params		= new ArrayList<Object>();
				paramTypes	= new ArrayList<Integer>();
		
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(0));
				paramTypes.add(0);
				params.add((String)txnData.get(x+1));
				paramTypes.add(0);
				params.add((String)txnData.get(x));
				paramTypes.add(0);
				
				paramsList.add(params);
				paramTypesList.add(paramTypes);
			}	

			try 
			{
				Logger.log("TransactionReconciliation Maker Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
				
				insertResult = repository.executeBatch2(quries, paramsList, paramTypesList,(String)txnData.get(1));
				
				if(insertResult > 0 )
				{
					for(int x=dataArrayStart; x < txnData.size(); x = x+5)
					{
						EventHandler eh = new EventHandler();
						eh.setGroupId((String)txnData.get(1)); //Group Id
						eh.setRgtn((String)txnData.get(x));
	
						eh.setEventName("MAIL_TXN_STATUS_123");
						eh.raiseEvent();
	
						eh.setEventName("SMS_TXN_STATUS_123");
						eh.raiseEvent();
					}
				}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in query updateTxnAmtCollectionStatusSTP", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnAmtCollectionStatusSTP", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			insQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
		}

		return insertResult;
	}
	
	public int getTxnAmtCollectionExist(String groupId, String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query	= new StringBuffer();
		ArrayList result	= new ArrayList();
		int recordResult = -1;
		
		query.append(" SELECT rgtn from TxnAmtCollectionStatusDetails where rgtn = ? ");		
		
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			
			if(null != result && result.size() >0)
			{
				recordResult = 1;
			}
			else
			{
				recordResult = -1;
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnAmtCollectionExist", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return recordResult;
	}
	
	public int updateTxnReconSTP(ArrayList txnData)
	{  
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		ArrayList<Object> params		             = null;
		ArrayList<Integer> paramTypes	             = null;
		StringBuffer updQry		                     = new StringBuffer();
		StringBuffer insQry		                     = new StringBuffer();
		StringBuffer rgtnList		                 = new StringBuffer();
		String [] calRecvAmtData					 = null;
		int dataArrayStart							 = 8;
		int insertResult		                     = -1;
		Map promoBenefitsMap 						 = new HashMap();	
		String programCode							 = "";
		String mandateType							 = (String)txnData.get(15);
		String recvMicr								 = (String)txnData.get(16);
		String recvAcctype							 = (String)txnData.get(17);
		
		String currentdatetime = SQLRepository.getCurrentDatetime((String)txnData.get(1));
		
		try
		{	
			int updateResult = eodCntrl.FERProgramCodeUpdate_hourly((String)txnData.get(1), (String)txnData.get(8)); //FERProgramCodeUpdate_hourly
			
			if(updateResult > 0)
				programCode = "NORMAL";
			
			
			/* PROMO CODE GET DATA*/
			try
			{
				for(int x=dataArrayStart; x < txnData.size(); x = x+12)
				{
					rgtnList.append((String)txnData.get(x) + ",");
				}

				promoBenefitsMap = getPromoBenefitsData(rgtnList.substring(0,rgtnList.length()-1),(String)txnData.get(1));//promoCodeObj #2
			}
			catch(Throwable t)
			{
				Logger.log("Error in calling getPromoBenefitsData.", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));	
			}
			/* PROMO CODE GET DATA END*/
				
			
			if(programCode.equals("NORMAL"))
			{
				Logger.log("Converted to NORMAL rgtn :" + (String)txnData.get(8), "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));	

				//Get the Service Tax Details
				try
				{
					serviceTaxData = getGroupServiceTaxBreakUpDetails((String)txnData.get(1), (String)txnData.get(2), (String)txnData.get(3), (String)txnData.get(5), (String)txnData.get(6)); //Group Id, Send Country Code, Send Currency Code, Recv Country Code, Recv Currency Code
				}
				catch (Throwable t) 
				{
					errFlag = true;
					Logger.log("Error in serviceTaxData :: Service Tax Group Id : " + (String)txnData.get(1) + "   Send Country Code : " + (String)txnData.get(2) + "  Send Currency Code : " +  (String)txnData.get(3) + "  Recv Country Code : " +  (String)txnData.get(5) + " Recv Currency Code : " + (String)txnData.get(6), "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
				}
				//End Get the Service Tax Details
			}

			for(int x=dataArrayStart; x < txnData.size(); x = x+12)
			{
				Logger.log("inside Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));	
				
				if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
				{
					Logger.log("inside Status Code 201 for RGTN : " + (String)txnData.get(x), "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));				
					
					try
					{
						RecoProcessing rec = new RecoProcessing();
						calRecvAmtData = rec.calculateReceivingAmount((String)txnData.get(0), (String)txnData.get(1), (String)txnData.get(x), (String)txnData.get(x+2), (String)txnData.get(x+3), promoBenefitsMap); //Admin Login Id, Group Id, rgtn, Status Code, Amount, promoBenefitsMap
					}
					catch (Throwable t) 
					{
						errFlag = true;
						Logger.log("Error in updateTxnReconMaker :: calculateReceivingAmount : Status Code " +  (String)txnData.get(x+2) + "  for RGTN : " + (String)txnData.get(x), "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
					}
				}
				
				if(programCode.equals("NORMAL"))
				{
					/*try
					{							
						if(mandateType.equals("IMPS") &&  Double.parseDouble("" + calRecvAmtData[10]) > 200000)
						{
							mandateType = "NEFT";
						}

						if(mandateType.equals("NEFT") &&  Double.parseDouble("" + calRecvAmtData[10]) <= 200000)
						{
							ArrayList ifscFileData = new ArrayList();
							ifscFileData.add(recvMicr);

							HashMap<String, String> ifscCodeMap = new HashMap<String, String>();
							ifscCodeMap = getIFSCCodeList((String)txnData.get(1), ifscFileData);
			
							Logger.log("ifscCodeMap : " + ifscCodeMap, "ProcessAmountArrivedTransaction.java","ProcessAmountArrivedTransaction", null, Logger.INFO,(String)txnData.get(1));

							String isIMPSBankFlagA 	= (ifscCodeMap.get(recvMicr)) == null ? "" : ifscCodeMap.get(recvMicr).split("~")[1];
							
							if(isIMPSBankFlagA.equals("Y"))
								mandateType = "IMPS";
						}					

						Logger.log("mandateType : " + mandateType + " : " + (String)txnData.get(1) + " : " +  (String)txnData.get(x), "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
					}
					catch(Throwable t)
					{
						Logger.log("Error while checking Mandate Type", "ProcessAmountArrivedTransaction.java","ProcessAmountArrivedTransaction", t, Logger.CRITICAL,(String)txnData.get(1));
					}*/
					
					try
					{
						String  splitIMPSFlag = "N", isSameBankFlagA = "", isIMPSBankFlagA = "",splitTxnAmt="", txnRefNumber = (String)txnData.get(x); 
						ArrayList txnArray = new ArrayList();	
						Double transferAmountD =  Double.parseDouble("" + calRecvAmtData[10]);
						
						String mandatesActive = getActiveMandates((String)txnData.get(1));
						Logger.log("mandatesActive : " + mandatesActive, "ProcessAmountArrivedTransaction.java","ProcessAmountArrivedTransaction", null, Logger.INFO,(String)txnData.get(1));
						
						
						// check the priorities here 
						if(mandatesActive == null || mandatesActive.isEmpty())
						{
							mandateType = "";							
						}
						else
						{
							ArrayList ifscFileData 					= new ArrayList();
							ifscFileData.add(recvMicr);
							
							HashMap<String, String> ifscCodeMap = new HashMap<String, String>();
							ifscCodeMap = getIFSCCodeList((String)txnData.get(1), ifscFileData, (String)txnData.get(5));
			
							Logger.log("ifscCodeMap : " + ifscCodeMap, "ProcessAmountArrivedTransaction.java","ProcessAmountArrivedTransaction", null, Logger.INFO,(String)txnData.get(1));
		
							isSameBankFlagA 	= (ifscCodeMap.get(recvMicr)) == null ? "" : ifscCodeMap.get(recvMicr).split("~")[0];
							isIMPSBankFlagA 	= (ifscCodeMap.get(recvMicr)) == null ? "" : ifscCodeMap.get(recvMicr).split("~")[1];
							
							Logger.log("Final mandatesActive  : " + mandatesActive + " transferAmountD : " +  transferAmountD + " isSameBankFlagA : "+isSameBankFlagA +  " isIMPSBankFlagA : " + isIMPSBankFlagA + " splitIMPSFlag : " + splitIMPSFlag + " txnRefNumber : " + txnRefNumber, "ProcessAmountArrivedTransaction.java","ProcessAmountArrivedTransaction", null, Logger.INFO,(String)txnData.get(1));
							
							if("Y".equals(isSameBankFlagA) && mandatesActive.contains("IFT"))
								mandatesActive = "IFT";
							else
								mandatesActive = mandatesActive.replace("IFT","");
							
							Logger.log("Final mandatesActive2  : " + mandatesActive + " transferAmountD : " +  transferAmountD, "ProcessAmountArrivedTransaction.java","ProcessAmountArrivedTransaction", null, Logger.INFO,(String)txnData.get(1));
														
							String[] activeMandatesList =  mandatesActive.split(",");
							
							for(String selectedMandate : activeMandatesList){
								
								if(!"".equals(selectedMandate))
								{
									txnArray = classifyPaymentType(mandatesActive, selectedMandate, transferAmountD, isSameBankFlagA, isIMPSBankFlagA, splitIMPSFlag, txnRefNumber, recvAcctype ,splitTxnAmt,(String)txnData.get(1));
									
									if(txnArray != null && txnArray.size() > 0 ) 
									{
										String splitAmt[] = (String [])txnArray.get(0);
										Logger.log("TxnRefno : "+splitAmt[1]+" and txnAmount : "+ splitAmt[0] + " mandateType : "+splitAmt[2], "ProcessAmountArrivedTransaction.java","ProcessAmountArrivedTransaction", null, Logger.INFO,(String)txnData.get(1));
										mandateType = splitAmt[2];
										break; // transaction was successful to no need to try the next mandate
									} 									
								}
				
								// remove the first mandate from comma seperated list 
								mandatesActive = mandatesActive.substring(mandatesActive.indexOf(",") + 1);						
							}
							
							/*txnArray = classifyPaymentType(mandatesActive, transferAmountD, isSameBankFlagA, isIMPSBankFlagA, splitIMPSFlag, txnRefNumber);
							
							if(txnArray != null && txnArray.size() > 0 )
							{		
								String splitAmt[] = (String [])txnArray.get(0);
								Logger.log("TxnRefno : "+splitAmt[1]+" and txnAmount : "+ splitAmt[0] + " mandateType : "+splitAmt[2], "ProcessAmountArrivedTransaction.java","ProcessAmountArrivedTransaction", null, Logger.INFO,(String)txnData.get(1));
								mandateType = splitAmt[2];
							}*/
						} 
					}
					catch(Throwable t)
					{
						Logger.log("Error while checking Mandate Type", "ProcessAmountArrivedTransaction.java","ProcessAmountArrivedTransaction", t, Logger.CRITICAL,(String)txnData.get(1));
					}
					
					Logger.log("mandateType : " + mandateType + " : " + (String)txnData.get(1) + " : " +  (String)txnData.get(x), "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
				}
				/*if(((String)txnData.get(x+1)).equals("A"))
				{
					insQry		= new StringBuffer();

					insQry.append(" INSERT INTO  TransactionStatusDetails	");
					insQry.append("		(rgtn,							");
					insQry.append("		recordStatus,					");
					insQry.append("		statusCode,						");
					insQry.append("		subStatusCode,					");
					insQry.append("		amtArrived,						");
					insQry.append("		amtArrivedDate,					");
					insQry.append("		amtCalculated,					");
					insQry.append("		payAmount,						");
					insQry.append("		payDate,						");
					insQry.append("		conversionRate,					");
					insQry.append("		groupTxnSpread,					");
					insQry.append("		rgTxnSpread,					");
					insQry.append("		merchTxnSpread,					");
					insQry.append("		totalspread,					");
					insQry.append("		spreadFlatPercFlag,				");
					insQry.append("		conversionRateApplied,			");
					insQry.append("		serviceTaxAmt,					");
					insQry.append("		eduCessTaxAmt,					");
					insQry.append("		highEduCessTaxAmt,				");
					insQry.append("		statusRemarks,					");
					insQry.append("		updatedBy,						");
					insQry.append("		updatedDate,					");
					insQry.append("		authorizedBy,					");
					insQry.append("		authorizedDate)					");
					insQry.append("		SELECT 							");
					insQry.append("			  rgtn, 					");
					insQry.append("		      'U',						");
					insQry.append("		      ? ,						"); //status
					insQry.append("		      subStatusCode,			");

					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						insQry.append("	?,  "); //	      amtArrived,				
						insQry.append("	" + currentdatetime + ",  "); //	      amtArrivedDate,			
						insQry.append("	?,  "); //	      amtCalculated,			
						insQry.append("	?,  "); //	      payAmount,				
						insQry.append("	" + currentdatetime + ",  "); //	      payDate,					
						insQry.append("	?,  "); //	      conversionRate,			
						insQry.append("	?,  "); //	      groupTxnSpread,			
						insQry.append("	?,  "); //	      rgTxnSpread,				
						insQry.append("	?,  "); //	      merchTxnSpread,				
						insQry.append("	?,  "); //	      totalspread,				
						insQry.append("	?,  "); //	      spreadFlatPercFlag,	
						insQry.append("	?,  "); //	      conversionRateApplied,	
						insQry.append("	?,  "); //	      serviceTaxAmt,	
						insQry.append("	?,  "); //	      eduCessTaxAmt,	
						insQry.append("	?,  "); //	      highEduCessTaxAmt,	
					}
					else
					{
						insQry.append("		      amtArrived,				");
						insQry.append("		      amtArrivedDate,			");
						insQry.append("		      amtCalculated,			");
						insQry.append("		      payAmount,				");
						insQry.append("		      payDate,					");
						insQry.append("		      conversionRate,			");
						insQry.append("		      groupTxnSpread,			");
						insQry.append("		      rgTxnSpread,				");
						insQry.append("		      merchTxnSpread,			");
						insQry.append("		      totalspread,				");
						insQry.append("		      spreadflatPercFlag,		");
						insQry.append("		      conversionRateApplied,	");
						insQry.append("		      serviceTaxAmt,			");
						insQry.append("		      eduCessTaxAmt,			");
						insQry.append("		      highEduCessTaxAmt,		");
					}

					insQry.append("		      statusRemarks,			");
					insQry.append("		      ? ,						"); //updatedBy
					insQry.append("		      " + currentdatetime + ",				");	
					insQry.append("		      authorizedBy,				");
					insQry.append("		      authorizedDate			");
					insQry.append("		FROM							");
					insQry.append("			  TransactionStatusDetails	");
					insQry.append("		WHERE							");		
					insQry.append("			  rgtn			= ?			");
					insQry.append("		AND	  recordStatus	= 'A'		");

					quries.add(insQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);

					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						params.add((String)txnData.get(x+3));
						paramTypes.add(0);
						params.add(calRecvAmtData[0]);
						paramTypes.add(0);
						params.add(calRecvAmtData[10]);
						paramTypes.add(0);
						params.add(calRecvAmtData[1]);
						paramTypes.add(0);
						params.add(calRecvAmtData[2]);
						paramTypes.add(0);
						params.add(calRecvAmtData[3]);
						paramTypes.add(0);
						params.add(calRecvAmtData[11]);
						paramTypes.add(0);
						params.add(calRecvAmtData[4]);
						paramTypes.add(0);						
						params.add(calRecvAmtData[5]);
						paramTypes.add(0);
						params.add(calRecvAmtData[6]);
						paramTypes.add(0);
						params.add(calRecvAmtData[7]);
						paramTypes.add(0);
						params.add(calRecvAmtData[8]);
						paramTypes.add(0);
						params.add(calRecvAmtData[9]);
						paramTypes.add(0);
					}

					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("updateTxnReconMaker : "+ insQry.toString() +  "  \n  params : "  + params , "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO);
				}
				else
				{*/
					
					updQry		= new StringBuffer();

					updQry.append(" UPDATE  TransactionStatusDetails SET	");
					updQry.append("		statusCode			= ? ,		");

					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						//updQry.append("	amtArrived			= ? ,  ");			//	      amtArrived,				
						//updQry.append("	amtArrivedDate		= " + currentdatetime + ",  ");	//	      amtArrivedDate,			
						updQry.append("	amtCalculated		= ? ,  ");			//	      amtCalculated,			
						updQry.append("	payAmount			= ? ,  ");			//	      payAmount,				
						updQry.append("	payDate				= " + currentdatetime + ",  ");	//	      payDate,					
						updQry.append("	conversionRate		= ? ,  ");			//	      conversionRate,			
						updQry.append("	groupTxnSpread		= ? ,  ");			//	      groupTxnSpread,			
						updQry.append("	rgTxnSpread			= ? ,  ");			//	      rgTxnSpread,				
						updQry.append("	merchTxnSpread		= ? ,  ");			//	      merchTxnSpread,				
						updQry.append("	totalspread			= ? ,  ");			//	      totalspread,				
						updQry.append("	spreadFlatPercFlag	= ? ,  ");			//	      spreadFlatPercFlag,	
						updQry.append("	conversionRateApplied= ? , ");			 //	      conversionRateApplied,
						
						updQry.append("	txnSpread1			= ? ,  ");			//	      txnSpread1,	
						updQry.append("	txnSpread2			= ? ,  ");			//	      txnSpread2,	
						
						updQry.append("	serviceTaxAmt		= ? ,  ");			//	      serviceTaxAmt,	
						updQry.append("	eduCessTaxAmt		= ? ,  ");			//	      eduCessTaxAmt,	
						updQry.append("	highEduCessTaxAmt	= ? ,  ");			//	      highEduCessTaxAmt,	
						updQry.append("	mandateType			= ? ,  ");			//	      mandateType,	
					}

					updQry.append("		updatedBy			= ? ,		");
					updQry.append("		updatedDate			= " + currentdatetime + ", ");	
					updQry.append("		authorizedBy		= ? ,		");
					updQry.append("		authorizedDate		= " + currentdatetime + "	");	
					updQry.append("	WHERE 								");
					updQry.append("		rgtn				= ?			");
					updQry.append("	AND	recordStatus		= 'A'		");

					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(x+2));
					paramTypes.add(0);
					
					if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
					{
						//params.add((String)txnData.get(x+3));
						//paramTypes.add(0);
						params.add(calRecvAmtData[0]);
						paramTypes.add(0);
						params.add(calRecvAmtData[10]);
						paramTypes.add(0);
						params.add(calRecvAmtData[1]);
						paramTypes.add(0);
						params.add(calRecvAmtData[2]);
						paramTypes.add(0);
						params.add(calRecvAmtData[3]);
						paramTypes.add(0);
						params.add(calRecvAmtData[11]);
						paramTypes.add(0);
						params.add(calRecvAmtData[4]);
						paramTypes.add(0);
						params.add(calRecvAmtData[5]);
						paramTypes.add(0);
						params.add(calRecvAmtData[6]);
						paramTypes.add(0);
						
						params.add(calRecvAmtData[12]);
						paramTypes.add(0);
						params.add(calRecvAmtData[13]);
						paramTypes.add(0);
						
						params.add(calRecvAmtData[7]);
						paramTypes.add(0);
						params.add(calRecvAmtData[8]);
						paramTypes.add(0);
						params.add(calRecvAmtData[9]);
						paramTypes.add(0);
						params.add(mandateType);
						paramTypes.add(0);						
					}

					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(0));
					paramTypes.add(0);
					params.add((String)txnData.get(x));
					paramTypes.add(0);

					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					Logger.log("updateTxnReconMaker : "+ updQry.toString() +  "  \n  params : "  + params , "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
				//}


				//Checker Part
				if(((String)txnData.get(x+2)).equals("201")) //Amount Arrived
				{
					String limitApplicableFlag 		= "P";
					GroupRiskLimitController grl = new GroupRiskLimitController();
					limitApplicableFlag = grl.checkLimitApplicableFlag((String)txnData.get(1));
					
					String limitWithFeeFlag =  "N";
					limitWithFeeFlag = grl.getLimitWithFeeFlag((String)txnData.get(1));
					
					String txnAmount = "";
					
					if("N".equals(limitWithFeeFlag))
						txnAmount = ((String)txnData.get(x+11));
					else
						txnAmount = ((String)txnData.get(x+3));
					
					updQry		= new StringBuffer();

					updQry.append(" UPDATE SenderTransactionDetails SET		");
					
					if(limitApplicableFlag.equals("P"))
					{
						updQry.append(" 	txnAmtDailyLimit		= txnAmtDailyLimit		+ "+ txnAmount +",	");
						updQry.append(" 	dailyTxnNoLimit			= dailyTxnNoLimit		+ 1,								");
						updQry.append(" 	txnAmtWeeklyLimit 		= txnAmtWeeklyLimit		+ "+ txnAmount +",	");
						updQry.append(" 	weeklyTxnNoLimit 		= weeklyTxnNoLimit		+ 1,								");
						updQry.append(" 	txnAmtMonthlyLimit 		= txnAmtMonthlyLimit	+ "+ txnAmount +",	");
						updQry.append(" 	monthlyTxnNoLimit 		= monthlyTxnNoLimit		+ 1,								");
						updQry.append(" 	txnAmtQuarterlyLimit 	= txnAmtQuarterlyLimit	+ "+ txnAmount +",	");
						updQry.append(" 	quarterlyTxnNoLimit 	= quarterlyTxnNoLimit	+ 1,								");
						updQry.append(" 	txnAmtHalfyearlyLimit 	= txnAmtHalfyearlyLimit + "+ txnAmount +",	");
						updQry.append(" 	halfyearlyTxnNoLimit 	= halfyearlyTxnNoLimit	+ 1,								");
						updQry.append(" 	txnAmtAnnualLimit 		= txnAmtAnnualLimit		+ "+ txnAmount +",	");
						updQry.append(" 	annualTxnNoLimit 		= annualTxnNoLimit		+ 1,								");
					}
					
					updQry.append(" 	pendingAmt				= pendingAmt			- "+ txnAmount +",	");
					updQry.append(" 	pendingTxns				= pendingTxns			- 1									"); 	
					updQry.append(" WHERE							");
					updQry.append("		groupId				= ?		"); 
					updQry.append(" AND	userId				= ?		"); 
					//updQry.append(" AND	loginId				= ?		"); 
					updQry.append(" AND	roleId				= ?		");
					updQry.append(" AND	sendCountryCode		= ?		");
					updQry.append(" AND	sendCurrencyCode	= ?		");
					updQry.append(" AND	recvCountryCode		= ?		");
					updQry.append(" AND	recvCurrencyCode	= ?		");
					updQry.append(" AND	pendingTxns > 0				");
					updQry.append(" AND	sendModeCode	= ?			");
					updQry.append(" AND	programCode		= ?			");
					
					quries.add(updQry.toString());

					params		= new ArrayList<Object>();
					paramTypes	= new ArrayList<Integer>();
					
					params.add((String)txnData.get(1)); //Group Id
					paramTypes.add(0);
					params.add((String)txnData.get(x+4));  //sendUserId
					paramTypes.add(0);
					//params.add((String)txnData.get(x+5));  //sendLoginId
					//paramTypes.add(0);
					params.add((String)txnData.get(x+6));  //sendRoleId
					paramTypes.add(0);
					params.add((String)txnData.get(2)); //sendCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(3));
					paramTypes.add(0);
					params.add((String)txnData.get(5)); //recvCountryCode
					paramTypes.add(0);
					params.add((String)txnData.get(6));
					paramTypes.add(0);
					params.add((String)txnData.get(4));
					paramTypes.add(0);
					params.add((String)txnData.get(18));
					paramTypes.add(0);
					
					paramsList.add(params);
					paramTypesList.add(paramTypes);

					/* Refer a Friend Check
					Step 1: check if txn of the logged in user is the first txn
					Step 2: if yes check if he is a referral
					Step 3: if yes then insert record in statement table
					*/			
					
					RGUtil rgutil = new RGUtil();
					String txnSrNo = rgutil.getSrNoFromRGTN((String)txnData.get(x),(String)txnData.get(2));

					if(txnSrNo.equals("0001"))
					{
						Logger.log("inside refer friend for RGTN : " + ((String)txnData.get(x)), "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
						insQry = new StringBuffer();
						String amount = "0.00";
						String redeemFlag = "N";
						boolean ispromoActive = false;
						com.api.remitGuru.web.controller.PromoCodeController promoCodeCntl = new com.api.remitGuru.web.controller.PromoCodeController();

						com.api.remitGuru.web.controller.ReferralController referCntl = new com.api.remitGuru.web.controller.ReferralController();

						//Step 1  : Get if promo is defined or active for following form RAF~GB~GBP~IN~INR
						ArrayList promoDtls = promoCodeCntl.getPromoMasterDetails("RAF~" + (String)txnData.get(2) + "~" +(String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" +(String)txnData.get(6) ,(String)txnData.get(1));
						
						//Step 2 : If promo is defined then check if entry is made in PromoBenefits table, else make redeemable flag as Y and amount as defined.
						if(promoDtls != null && promoDtls.size() > 0)
						{
							Logger.log("inside 1 : " +((String[])promoDtls.get(0))[0]+ "\t"+((String)txnData.get(x)), "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
							
							ArrayList value = (ArrayList) promoBenefitsMap.get((String)txnData.get(x));
							if(value != null && value.size() > 0)
							{
								for(int j=0;j<value.size();j++)
								{
									String [] temp = (String [])value.get(j);
									Logger.log("in map:"+(String)txnData.get(x) + " = " + temp[1] + "\t" + ((String[])promoDtls.get(0))[0], "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
									if(temp[1].equals(((String[])promoDtls.get(0))[0]))
									{
										ispromoActive = true;
										break;
									}
								}
							}						  
							
							//Step 3 : If entry made in PromoBenefits table then make redeemable flag as Y and amount as defined, else set amount to  0 and redeemable flag as N
							if(ispromoActive)
							{
								Logger.log("inside 2 "  , "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
								ArrayList referralData = new ArrayList();
								ArrayList referPointsDtls = new ArrayList();
								
								referralData.add((String)txnData.get(1));
								referralData.add("T");// For Transaction
								referralData.add((String)txnData.get(2));
								referralData.add((String)txnData.get(3));
								referralData.add((String)txnData.get(5));
								referralData.add((String)txnData.get(6));
								
								try{
									referPointsDtls  = referCntl.getCreditPoints(referralData);		
								}
								catch(Throwable t)
								{
									Logger.log("Error in getCreditPoints", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL , (String)txnData.get(1));
								}
								if(referPointsDtls != null && referPointsDtls.size() > 0)
								{
									Logger.log("inside 3 : " + ((String[])referPointsDtls.get(0))[1], "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
									amount = ((String[])referPointsDtls.get(0))[1];
									redeemFlag = "Y";
								}
							}
							else
							{
								amount = "0.00";
								redeemFlag = "N";
							}
						}
						else
						{
							ArrayList referralData = new ArrayList();
							ArrayList referPointsDtls = new ArrayList();
							
							referralData.add((String)txnData.get(1));
							referralData.add("T");// For Transaction
							referralData.add((String)txnData.get(2));
							referralData.add((String)txnData.get(3));
							referralData.add((String)txnData.get(5));
							referralData.add((String)txnData.get(6));
							
							try{
								referPointsDtls  = referCntl.getCreditPoints(referralData);		
							}
							catch(Throwable t)
							{
								Logger.log("Error in getCreditPoints", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
							}

							if(referPointsDtls != null && referPointsDtls.size() > 0)
							{
								amount = ((String[])referPointsDtls.get(0))[1];
								redeemFlag = "Y";
							}
						}

						insQry.append(" INSERT INTO referrerstatement (					");
						insQry.append("		groupId,									");
						insQry.append("		userId,										");
						insQry.append("		loginId,									");
						insQry.append("		referralId,									");
						insQry.append("		eventDate,									");
						insQry.append("		eventType,									");
						insQry.append("		eventNo,									");
						insQry.append("		particulars,								");
						insQry.append("		claimType,									");
						insQry.append("		currencycode,								");
						insQry.append("		amount,										");
						insQry.append("		canRedeem,									");
						insQry.append("     createdBy,									");
						insQry.append("     createdDate,								");
						insQry.append("     updatedBy,									");
						insQry.append("     updatedDate)			                    ");
						insQry.append("     SELECT 										");
						insQry.append("     	referrerGroupId, 						");
						insQry.append("     	referrerUserId, 						");
						insQry.append("     	referrerLoginId, 						");
						insQry.append("     	referralId, 							");
						insQry.append("     	" + currentdatetime + ", 								");
						insQry.append("     	'T', 									");
						insQry.append("     	?, 										");
						insQry.append("     	'', 									");
						insQry.append("     	'C',									");
						insQry.append("     	?,	 									");
						insQry.append("      	?,										");
						insQry.append("     	?,										");
						insQry.append("     	?,										");
						insQry.append("     	" + currentdatetime + ",								");
						insQry.append("     	?,										");
						insQry.append("     	" + currentdatetime + "  								");
						insQry.append("     FROM 										");
						insQry.append("     	ReferralDetails 						");
						insQry.append("     WHERE 										");
						insQry.append("     	referrerGroupid			= ? 			");
						insQry.append("     AND UPPER(referralEmailId)	= ? 			");
						insQry.append("     AND status					= 'R'			"); 	
						
						quries.add(insQry.toString());
						
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);				
						params.add((String)txnData.get(6));//recv currency code
						paramTypes.add(0);
						
						params.add(amount);//amount
						paramTypes.add(0);
						params.add(redeemFlag);//redeemFlag
						paramTypes.add(0);
						
						params.add((String)txnData.get(x+5));// created by
						paramTypes.add(0);
						params.add((String)txnData.get(x+5));// updatedBy
						paramTypes.add(0);
						params.add((String)txnData.get(1));
						paramTypes.add(0);
						params.add((String)txnData.get(x+5));// login id
						paramTypes.add(0);
						
						Logger.log("generateTransactionQueries Refer a Friend : " + insQry.toString() + "\nparams : " + params, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));

						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Update status as transacted in referralDetails table
						updQry		= new StringBuffer();

						updQry.append(" UPDATE ReferralDetails SET					");
						updQry.append("		status			= 'T', 					");
						updQry.append("		updatedDate		= " + currentdatetime + "				");
						updQry.append("	WHERE 										");
						updQry.append("		referralId			IN					");
						updQry.append("		(SELECT referralId FROM ReferrerStatement");
						updQry.append("		WHERE									");
						updQry.append("			eventNo			= 	? )				");

						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);	

						paramsList.add(params);
						paramTypesList.add(paramTypes);

						//Update redeem flag for registration also
						updQry		= new StringBuffer();

						updQry.append(" UPDATE referrerstatement SET					");
						updQry.append("		canRedeem			= ?,					");
						updQry.append("		updatedDate		= " + currentdatetime + "					");
						updQry.append("	WHERE 											");
						updQry.append("		referralId			IN						");
						updQry.append("		(SELECT referralId FROM ReferrerStatement	");
						updQry.append("		WHERE										");
						updQry.append("			eventNo			= 	? )					");

						quries.add(updQry.toString());

						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();

						params.add(redeemFlag);//redeemFlag
						paramTypes.add(0);
						params.add(((String)txnData.get(x))); //rgtn
						paramTypes.add(0);	

						paramsList.add(params);
						paramTypesList.add(paramTypes);
					}
					
					//Code to redeem the refer friend points
					
					ArrayList promoBenefitsAL = new ArrayList();
					
					try
					{
						promoBenefitsAL = (ArrayList)promoBenefitsMap.get(((String)txnData.get(x)));
						
						if(null != promoBenefitsAL)
							Logger.log(" promoBenefitsAL : " + promoBenefitsAL.size() + "  ---  rgtn : " + ((String)txnData.get(x)), "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
					}
					catch(Throwable t)
					{
						Logger.log("Error in promoBenefitsMap", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
					}
					
					if(promoBenefitsAL != null && promoBenefitsAL.size() > 0)
					{
						for(int i=0; i < promoBenefitsAL.size(); i++)
						{	
							String [] temp	= (String [])promoBenefitsAL.get(i);	
							String lpPromoName = "LP~" + (String)txnData.get(2) + "~" + (String)txnData.get(3) + "~" + (String)txnData.get(5) + "~" + (String)txnData.get(6) ;

							Logger.log(" lpPromoName : " + lpPromoName + " ----- temp[7] : " + temp[7] + "  -----   ((String)txnData.get(1)) : " + ((String)txnData.get(1)) + "   -----  temp[8] : " + temp[8] + "   -----   temp[3] : " + temp[3] , "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));

							if(temp[7].contains("RAF-"))//promo code
							{		
								Logger.log("in if>>>"+temp[7], "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));

								insQry = new StringBuffer();
								insQry.append(" INSERT INTO ReferrerStatement (					");
								insQry.append("		groupId,									");   
								insQry.append("		userId,										");   
								insQry.append("		loginId,									");  
								insQry.append("		referralId,									");   
								insQry.append("		eventDate,									"); 
								insQry.append("		eventType,									");  
								insQry.append("		eventNo,									");				    
								insQry.append("		particulars,								");  
								insQry.append("		claimType,									");
								insQry.append("		currencycode,								");				
								insQry.append("		amount,										");
								insQry.append("		canRedeem,									");
								insQry.append("     createdBy,									");                
								insQry.append("     createdDate,								");   
								insQry.append("     updatedBy,									");    
								insQry.append("     updatedDate)			                    "); 
								// insQry.append("     SELECT TOP 1								");
								if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
									insQry.append(" SELECT						");
								else
									insQry.append(" SELECT TOP 1					");
								insQry.append("     	referrerGroupId, 						");
								insQry.append("     	referrerUserId, 						");
								insQry.append("     	referrerLoginId, 						");
								insQry.append("     	referralId, 							");
								insQry.append("     	" + currentdatetime + ", 								");
								insQry.append("     	'T', 									");
								insQry.append("     	?, 										");
								insQry.append("     	'', 									");
								insQry.append("     	'D',									");
								insQry.append("     	?,	 									");
								insQry.append("     	?,										");
								insQry.append("     	'Y',									");
								insQry.append("     	?,										");
								insQry.append("     	" + currentdatetime + ",								");
								insQry.append("     	?,										");
								insQry.append("     	" + currentdatetime + "  								");
								insQry.append("     FROM 										");
								insQry.append("     	ReferralDetails 						");
								insQry.append("     WHERE 										");
								insQry.append("     	referrerGroupid			= ? 			");
								insQry.append("     AND UPPER(referrerLoginId)	= ? 			");
								insQry.append("     AND status					= 'T'			"); 	
								if("ORACLE".equals(SQLRepository.getDatabaseType((String)txnData.get(1))))
									insQry.append("  FETCH FIRST 1 rows only   	");
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //rgtn
								paramTypes.add(0);				
								params.add((String)txnData.get(6));//recv currency code
								paramTypes.add(0);	
								params.add(temp[4]);//amount
								paramTypes.add(0);

								params.add((String)txnData.get(x+5));// created by
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// updatedBy
								paramTypes.add(0);
								
								params.add((String)txnData.get(1));//referrerGroupid
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// login id
								paramTypes.add(0);
								
								Logger.log(" ReferrerStatement Refer a Friend Q : " + insQry.toString() + "\n params : " + params, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));

								paramsList.add(params);
								paramTypesList.add(paramTypes);	
							}
							else if(temp[7].contains("LP-"))
							{				
								int lpFactor = 1;
								double lpPoints = 0;// Take from property file
								if(Double.parseDouble(temp[4])== 2500)
										lpFactor = 1;
								else if(Double.parseDouble(temp[4])== 6000)
										lpFactor = 2;
								else if(Double.parseDouble(temp[4])== 10000)
									lpFactor = 3;								
									
								lpPoints = 2500 * lpFactor;

								insQry = new StringBuffer();

								insQry.append(" INSERT INTO LoyaltyPointStatement (				");
								insQry.append("		groupId,									");//0   
								insQry.append("		userId,										");//1
								insQry.append("		loginId,									");//2
								insQry.append("		eventDate,									");//3
								insQry.append("		eventType,									");//4
								insQry.append("		eventNo,									");//5
								insQry.append("		particulars,								");//6
								insQry.append("		claimType,									");//7
								insQry.append("		currencycode,								");//8
								insQry.append("		points,										");//9
								insQry.append("		amount,										");//10
								insQry.append("		canRedeem,									");//11
								insQry.append("     createdBy,									");//12
								insQry.append("     createdDate,								");//13
								insQry.append("     updatedBy,									");//14
								insQry.append("     updatedDate) VALUES (	                    ");//15
								insQry.append("     ?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?," + currentdatetime + ",?," + currentdatetime + ")  "); 	
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId sendLoginId
								paramTypes.add(0);
								params.add("T");  //eventType
								paramTypes.add(0);
								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add(""); //particulars
								paramTypes.add(0);	
								params.add("D");  //claimType
								paramTypes.add(0);
								params.add((String)txnData.get(6));//currency code
								paramTypes.add(0);
								params.add(lpPoints);  //points
								paramTypes.add(4);
								params.add(temp[4]);//amount
								paramTypes.add(0);
								params.add("Y");  //canRedeem
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// created by
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// updatedBy
								paramTypes.add(0);
								
								Logger.log(" LoyaltyPointStatement Loyalty Payment Q INSERT : " + insQry.toString() + "\nparams : " + params, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
							else if(temp[7].equalsIgnoreCase("LPREEDEM"))
							{
								// reedem points update
								insQry = new StringBuffer();

								insQry.append(" update TxnLoyaltyDtls 		");
								insQry.append(" SET canReedem = 'Y',        ");
								insQry.append("  updatedDate = " + currentdatetime + "    ");
								insQry.append(" Where                       ");
								insQry.append(" rgtn = ?                    ");
								insQry.append(" AND sendGroupId = ?         ");
								insQry.append(" AND sendUserId = ?          ");
								//insQry.append(" AND sendLoginId = ?         ");
								insQry.append(" AND claimType = 'D'         ");
								insQry.append(" AND canReedem = 'N'         ");
								insQry.append(" AND loyaltyType = 'RED'     ");
								insQry.append(" AND isActive = 'Y'   		");
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								//params.add((String)txnData.get(x+5));  //sendLoginId
								//paramTypes.add(0);
								
								Logger.log(" LPREEDEM Loyalty Payment Q : " + insQry.toString() + "\n params : " + params, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
								
								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
							
							if(temp[8].equalsIgnoreCase(lpPromoName) && temp[3].equalsIgnoreCase("LP"))
							{
								insQry = new StringBuffer();

								insQry.append(" INSERT INTO LoyaltyPointStatement (				");
								insQry.append("		groupId,									");//0   
								insQry.append("		userId,										");//1
								insQry.append("		loginId,									");//2
								insQry.append("		eventDate,									");//3
								insQry.append("		eventType,									");//4
								insQry.append("		eventNo,									");//5
								insQry.append("		particulars,								");//6
								insQry.append("		claimType,									");//7
								insQry.append("		currencycode,								");//8
								insQry.append("		points,										");//9
								insQry.append("		amount,										");//10
								insQry.append("		canRedeem,									");//11
								insQry.append("     createdBy,									");//12
								insQry.append("     createdDate,								");//13
								insQry.append("     updatedBy,									");//14
								insQry.append("     updatedDate) VALUES (	                    ");//15
								insQry.append("     ?,?,?," + currentdatetime + ",?,?,?,?,?,?,?,?,?," + currentdatetime + ",?," + currentdatetime + ")  "); 	
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId sendLoginId
								paramTypes.add(0);
								params.add("T");  //eventType
								paramTypes.add(0);
								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add(""); //particulars
								paramTypes.add(0);	
								params.add("C");  //claimType
								paramTypes.add(0);
								params.add((String)txnData.get(6));//currency code
								paramTypes.add(0);
								params.add(temp[4]);  //points
								paramTypes.add(0);
								params.add((String)txnData.get(x+3));//txn amount
								paramTypes.add(0);
								params.add("Y");  //canRedeem
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// created by
								paramTypes.add(0);
								params.add((String)txnData.get(x+5));// updatedBy
								paramTypes.add(0);
								
								Logger.log(" LoyaltyPointStatement Loyalty Payment Q :: " + insQry.toString() + "\n params : " + params, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}

							if(temp[8].equalsIgnoreCase("LP_All_Loyalty_Points") && temp[3].equalsIgnoreCase("LP"))
							{
								// earn points update
								insQry = new StringBuffer();

								insQry.append(" UPDATE TxnLoyaltyDtls 		");
								insQry.append(" SET canReedem = 'Y',        ");
								insQry.append("  updatedDate = " + currentdatetime + "    ");
								insQry.append(" Where                       ");
								insQry.append(" rgtn = ?                    ");
								insQry.append(" AND sendGroupId = ?         ");
								insQry.append(" AND sendUserId = ?          ");
								//insQry.append(" AND sendLoginId = ?         ");
								insQry.append(" AND claimType = 'C'         ");
								insQry.append(" AND canReedem = 'N'         ");
								insQry.append(" AND loyaltyType = 'ERN'     ");
								insQry.append(" AND isActive = 'Y'   		");
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								params.add((String)txnData.get(x+4));  //sendUserId
								paramTypes.add(0);
								//params.add((String)txnData.get(x+5));  //sendLoginId
								//paramTypes.add(0);
								
								Logger.log("LP_All_Loyalty_Points Loyalty Payment Q : " + insQry.toString() + "\n params : " + params, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
							
							if(temp[8].equalsIgnoreCase("Reward_On_Referral") && temp[3].equalsIgnoreCase("LP"))
							{
								// Referral earn points update
								insQry = new StringBuffer();

								insQry.append(" update TxnLoyaltyDtls 		");
								insQry.append(" set canReedem = 'Y',        ");
								insQry.append("  updatedDate = " + currentdatetime + "    ");
								insQry.append(" Where                       ");
								insQry.append(" rgtn = ?                    ");
								insQry.append(" AND sendGroupId = ?         ");
								insQry.append(" AND claimType = 'C'         ");
								insQry.append(" AND canReedem = 'N'         ");
								insQry.append(" AND loyaltyType = 'REF'     ");
								insQry.append(" AND isActive = 'Y'   		");
								
								quries.add(insQry.toString());
								
								params		= new ArrayList<Object>();
								paramTypes	= new ArrayList<Integer>();

								params.add(((String)txnData.get(x))); //eventNo - rgtn
								paramTypes.add(0);	
								params.add((String)txnData.get(1)); //Group Id
								paramTypes.add(0);
								
								Logger.log(" Reward on Referral Loyalty Payment Q : " + insQry.toString() + "\n params : " + params, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));

								paramsList.add(params);
								paramTypesList.add(paramTypes);
							}
						}
					}					

					/* MAILER ON AMT ARRIVED*/
				}
				//Checker Part
			}	

			try 
			{
				Logger.log("stp Maker errFlag1 : " + errFlag + "\n Final Queries : "+ quries +  "  \n  paramsList : "  + paramsList , "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, (String)txnData.get(1));
				
				if(!errFlag)
				{
					insertResult = repository.executeBatch(quries, paramsList, paramTypesList,(String)txnData.get(1));
				}
			}
			catch (Throwable t) 
			{
				errFlag = true;
				Logger.log("Error in updateTxnReconMaker", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			errFlag = true;
			Logger.log("Error in updateTxnReconMaker", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, (String)txnData.get(1));
			insertResult = -1;
		}
		finally
		{
			calRecvAmtData = null;
			insQry         = null;
			updQry         = null;
			quries	       = null;
			params         = null;
			paramTypes     = null;
			paramsList     = null;
			paramTypesList = null;
			serviceTaxData = null;
		}

		return insertResult;
	}
	
	public HashMap getPromoBenefitsData(String rgtnList,String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList result 				= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		HashMap promo					= new HashMap();
		String prevRgtn					= "";
		
		if(rgtnList!=null && !rgtnList.equals(""))
		{
			String [] rgtnListArr = rgtnList.split(",");

			query.append(" SELECT									");
			query.append("		a.rgtn,								");//0
			query.append("		a.promoId,							");//1
			query.append("		a.promoEvent,						");//2
			query.append("		a.promoType,						");//3
			query.append("		a.value,							");//4
			query.append("		a.flatPercFlag,						");//5
			query.append("		a.promoPriority,					");//6
			query.append("		b.promoCode,						");//7
			query.append("		b.promoName							");//8
			query.append(" FROM										");
			query.append("		PromoBenefits a, PromoMaster b		");
			query.append(" WHERE									");
			query.append("		a.promoId = b. promoId AND			");
			query.append("		a.isActive in ('Y','P','R')		 	");
						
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
			
			query.append(" ORDER BY rgtn, promoPriority	");
			
			try
			{				
				result = repository.getRepositoryItems(query,params, paramTypes,groupId);
				
				ArrayList promos = new ArrayList();

				if(result != null && result.size() > 0)
				{
					for(int x=0; x < result.size(); x++)
					{	
						String [] temp	= (String [])result.get(x);			
						
						if(!prevRgtn.equals(temp[0]))
						{
							if(!prevRgtn.equals(""))
							{
								promo.put(prevRgtn,promos);
								promos = new ArrayList();																		
							}
							prevRgtn = temp[0];
							promos.add(temp);
						}
						else
						{
							promos.add(temp);
						}
					}					
					promo.put(prevRgtn,promos);
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getPromoBenefitsData", "ProcessAmountArrivedTransaction.jsp", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL);
			}
			finally
			{
				params     = null;
				paramTypes = null;
				query = null;
			}
		}
		return promo;
	}
		
	public ArrayList getGroupServiceTaxBreakUpDetails(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode) 
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();	
		ArrayList<String []> serviceTaxInfo = new ArrayList<String []>();
		
		query.append(" SELECT								");  
		query.append("		roleId,							"); //0   
		query.append("		rangeFrom,						");       
		query.append("		rangeTo,						");       
		query.append("		compoundType,					");       
		query.append("		defaultServTaxFlat,				");       
		query.append("		servTax,						"); //5   
		query.append("		servTaxFlatPercFlag,			");       
		query.append("		eduCessTax,						");       
		query.append("		eduCessFlatPercFlag,			");       
		query.append("		highEduCessTax,					");       
		query.append("		highEduCessFlatPercFlag,		"); //10  
		query.append("		maxServTaxAllowed,				"); //11  
		query.append("		maxServTaxAllowedApplicable		");       
		query.append(" FROM 								"); 
		query.append(" 		GroupServiceTaxBreakUp			"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	isActive			= 'Y'	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);

		try
		{			
			//Logger.log("getGroupServiceTaxBreakUpDetails query : " + query +  "  \n params:  " + params, "GroupServiceTaxBreakUp.java", "GroupServiceTaxBreakUp", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			if(result != null && result.size() > 0)
			{
				for(int x=0; x < result.size(); x++)
				{
					String [] temp	= (String [])result.get(x);
					Logger.log("getGroupServiceTaxBreakUpDetails temp : " + temp, "GroupServiceTaxBreakUp.java", "GroupServiceTaxBreakUp", null, Logger.INFO, groupId);
					
					serviceTaxInfo.add(temp);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupServiceTaxBreakUpDetails", "GroupServiceTaxBreakUp.java", "GroupServiceTaxBreakUp", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
			result = null;
		}		

		return serviceTaxInfo;
	}
	
	public String getActiveMandates(String groupId)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer qry 				= new StringBuffer();
		String mandates					= "";

		if ("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
			qry.append(" SELECT STUFF((						");
			qry.append(" SELECT								");
			qry.append("	',' + mandateCode				");
			qry.append(" FROM								");
			qry.append("	GroupCountryMandate				");
			qry.append(" WHERE								");
			qry.append(" 	groupId = ?						");
			qry.append(" AND isActive = 'Y'		ORDER BY orderPriority ASC	");
			qry.append(" FOR XML PATH(''))					");
			qry.append(" ,1,1,'') AS mandateType			");
		} else  { // for oracle
			qry.append("select listagg(mandateCode, ',') within group (order by orderPriority) as mandateType from GroupCountryMandate WHERE groupId = ? AND isActive = 'Y'");
		}
		
		params.add(groupId);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(qry, params, paramTypes, groupId);

			if(recordData != null && recordData.size() > 0)
			{
				String [] mandateArray = (String[])recordData.get(0);
				mandates = mandateArray[0];
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveMandates", "disbRouter.java", "disbRouter", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
			recordData = null;
		}
		
		return mandates;
	}
	
	public HashMap<String, String> getIFSCCodeList(String groupId, ArrayList ifscCodeMapTemp, String countryCode)
	{
		HashMap<String, String> ifscCodeMap = new HashMap<String, String>();
		ArrayList result   					= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		if(ifscCodeMapTemp != null && ifscCodeMapTemp.size() > 0)
		{
			query.append("	SELECT					");		  
			query.append("		a.ifscCode,		    ");      
			query.append("		b.isSameBank,	    ");  
			query.append("		a.bankName,		    ");      
			query.append("		a.branchName,		");
			query.append("		b.isIMPSReady		");	  
			query.append("	FROM					");		  
			query.append("		BankBranch a,	    ");      
			query.append("		GroupBanks b	    ");  
			query.append("	WHERE					");	  
			query.append("		b.groupId = ?		");	      
			query.append("	AND	a.bankId = b.bankId	");
			
			if(null != countryCode && !"".equals(countryCode))
				query.append("	AND	b.countryCode = ?	");
		
			params.add(groupId);
			paramTypes.add(0);
			
			if(null != countryCode && !"".equals(countryCode))
			{
				params.add(countryCode);
				paramTypes.add(0);
			}

			query.append("AND (a.ifscCode IN	( ");
			for(int count = 0 ; count < ifscCodeMapTemp.size() ; count++)
			{
				if(count == (ifscCodeMapTemp.size()-1))
					query.append("? ))	");
				else if((count+1) % 999 == 0)
					query.append("? ) OR	a.ifscCode	IN ( ");
				else
					query.append("?, ");

				params.add(ifscCodeMapTemp.get(count));
				paramTypes.add(0);
			}

			try
			{
				Logger.log("query " + query + "\n params : " + params, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", null, Logger.INFO, groupId);
				result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			}
			catch(Throwable t)
			{
				Logger.log("query " + query + "\n params : " + params + " : " +"Error in getIFSCCodeList", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL, groupId);
			}
			finally
			{
				query 		= null;
				params      = null;
				paramTypes  = null;
			}
		}

		if(result != null && result.size() > 0)
		{
			for(int i=0; i < result.size(); i++)
			{
				String temp[] = (String [])result.get(i);
				ifscCodeMap.put((temp[0] == null ? "" : temp[0]), (temp[1] == null ? "" : temp[1]) + "~" + (temp[4] == null ? "" : temp[4]) + "~" + (temp[2] == null ? "" : temp[2]) + "~" + (temp[3] == null ? "" : temp[3]));	
			}
		}

		return ifscCodeMap;
	}
	
public ArrayList classifyPaymentType(String mandatesActive, String selectedMandate, Double transferAmountD, String isSameBankFlagA, String isIMPSBankFlagA, String splitIMPSFlag, String txnRefNumber, String recvAccType ,String splitTxnAmt ,String groupId) {
		
		// String mandatesActive = "NEFT,IMPS,RTGS";
		double IMPSLimit = 200000;
		try
		{
			 if ("ICA".equals(groupId))
			 {
				 GroupController grpCntrl 	= new GroupController();
				 ArrayList groupServiceList = grpCntrl.getGroupServiceList(groupId);
				 
				 if (null != groupServiceList && groupServiceList.size() > 0) 
				 {
					String[] temp = (String[])groupServiceList.get(0);
					
					IMPSLimit = Double.parseDouble(temp[45] == null ? "" : temp[45]);
				  }
			 }
		}
		catch(Throwable t) {
			Logger.log("erorr occured at getGroupServiceList() for splitTxnAmt : "+splitTxnAmt, "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL);
		}
		ArrayList txnArray = new ArrayList();
		String paymentType = "";

		if (isSameBankFlagA.equals("Y")) {
			// IFT used for internal bank transfer
			processTransactionMode("IFT", transferAmountD, txnRefNumber, txnArray);
		} 
		else if ("N".equals(recvAccType))
		{
			processTransactionMode("NEFT", transferAmountD, txnRefNumber, txnArray);
		}
		else {
			if (transferAmountD <= IMPSLimit) {
				switch (selectedMandate) {
				case "IMPS":
					if(isIMPSBankFlagA.equals("Y"))	processTransactionMode("IMPS", transferAmountD, txnRefNumber, txnArray);
					break;
				case "NEFT":
					//if(isValidNEFTTime.equals("Y")) 
					processTransactionMode("NEFT", transferAmountD, txnRefNumber, txnArray);
					break;
				case "RTGS":
					//if(isValidRTGSTime.equals("Y")) 
					processTransactionMode("RTGS", transferAmountD, txnRefNumber, txnArray);
					break;
				}
			} else if (transferAmountD > IMPSLimit) {
				switch (selectedMandate) {
				case "IMPS":
					if (transferAmountD > IMPSLimit && isIMPSBankFlagA.equals("Y") && splitIMPSFlag.contains("Y")
							&& mandatesActive.contains("IMPS") && mandatesActive.contains("IMPS")) {
						// split logic
						double co = transferAmountD / IMPSLimit;
						for (int ii = 0; ii <= co; ii++) {
							if ((transferAmountD - IMPSLimit) > 0) {
								if (ii != 0) {
									txnRefNumber = createMessageID(txnRefNumber);
								}
								processTransactionMode("IMPS", IMPSLimit, txnRefNumber, txnArray);
								transferAmountD = transferAmountD - IMPSLimit;
							} else {
								if (ii != 0) {
									txnRefNumber = createMessageID(txnRefNumber);
								}
								processTransactionMode("IMPS", transferAmountD, txnRefNumber, txnArray);
							}
						}
					}
					break;
				case "NEFT":
					//if(isValidNEFTTime.equals("Y") && transferAmountD <= 1000000)
					processTransactionMode("NEFT", transferAmountD, txnRefNumber, txnArray);
					break;
				case "RTGS":
					//if(isValidRTGSTime.equals("Y") && transferAmountD <= 1000000) 
					if(transferAmountD <= 1000000)
						processTransactionMode("RTGS", transferAmountD, txnRefNumber, txnArray);					
					break;
				}
			}
		}

		return txnArray;
	}
	
	private void processTransactionMode(String paymentType, Double transferAmountD, String txnRefNumber,
			ArrayList txnArray) {
		String splitAmt[] = new String[3];
		splitAmt[0] = String.valueOf(transferAmountD);
		splitAmt[1] = txnRefNumber;
		splitAmt[2] = paymentType;
		txnArray.add(splitAmt);
	}
	
	public String createMessageID(String rgtn)
	{
		String result = "";
		try
		{
			char lastChar = rgtn.charAt(rgtn.length()-1);
			Logger.log("lastChar : "+lastChar, "disbRouter.jsp", "disbRouter", null, Logger.INFO);
			if(!Character.isDigit(lastChar))
			{
				//increment the ascii value of char and update it in RGTN value
				int asciiVal = (int)lastChar + 1;
				//Logger.log("ASCII value : "+asciiVal, "disbRouter.jsp", "disbRouter", null, Logger.INFO);
				char toAppend = (char)asciiVal;
				String val = rgtn.substring(0,rgtn.length()-1);
				//Logger.log("value after removing lastChar char : "+val, "disbRouter.jsp", "disbRouter", null, Logger.INFO);
				result = val+toAppend;
			}
			else
			{
				//add A to the start of the RGTN ....
				result = rgtn+"A";
			}
		}
		catch(Throwable t)
		{
			Logger.log("erorr occured at createMessageID() for rgtn : "+rgtn, "disbRouter.jsp", "disbRouter", t, Logger.CRITICAL);
		}
		return result;
	}
	
	public ArrayList checkTxnAmtArrivedStatus(String groupId, String rgtn)
	{    
		ArrayList<Object> params		= new ArrayList();
		ArrayList<Integer> paramTypes	= new ArrayList();		
		StringBuffer query				= new StringBuffer();
		ArrayList result 				= new ArrayList();
		
		query.append(" SELECT 	amtArrived	,		");
		query.append(" 			amtArrivedDate,		");
		query.append(" 			datediff(day,b.bookingDate,a.amtArrivedDate) ");
		query.append(" FROM TransactionHoldDtls a , Transactions b	");
		query.append(" WHERE	a.rgtn = b.rgtn		");		
		query.append(" AND a.rgtn	=	?			");		
		
		params.add(rgtn);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(query,params, paramTypes,groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in checkTxnAmtArrivedStatus", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction.java", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params         = null;
			paramTypes     = null;
			query          = null;
		}
		
		return result;
	}
	
	public int updateTxnStatus(String groupId, String rgtn)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();	
		StringBuffer updQry				= new StringBuffer();
		int result 						= -1;	
		
		ArrayList quries	                         = new ArrayList();
		ArrayList<ArrayList<Object>> paramsList      = new ArrayList<ArrayList<Object>>();
		ArrayList<ArrayList<Integer>> paramTypesList = new ArrayList<ArrayList<Integer>>();
		
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		updQry		= new StringBuffer();
		params		= new ArrayList<Object>();
		paramTypes	= new ArrayList<Integer>();
		
		updQry.append(" UPDATE  TransactionStatusDetails SET ");						
		updQry.append("		statusCode			= '110',	 ");
		updQry.append("		authorizedBy		= '-7' ,	 ");
		updQry.append("		authorizedDate		= " + currentdatetime + ", ");
		updQry.append("		updatedBy			= '-7'  ,	");
		updQry.append("		updatedDate			= " + currentdatetime + "  ");
		updQry.append("	WHERE 							");
		updQry.append("		rgtn				= ?		");
		updQry.append("	AND	recordStatus		= 'A'	");
		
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
			Logger.log("Error in updateTxnStatus", "ProcessAmountArrivedTransaction.java", "ProcessAmountArrivedTransaction", t, Logger.CRITICAL,groupId);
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
