package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.SQLRepositoryController;
import com.api.remitGuru.web.controller.TransactionQueriesController;


//file not in use
public class DisbUtil {

	
	SQLRepositoryController repository = new SQLRepositoryController();
	/************** Disbursement Section starts**************************************/
	
	public String txnDisbursementProcess(String groupId, ArrayList<String> fileData)
	{
		TransactionQueriesController txnQuriesCntrl = new TransactionQueriesController();
		try
		{
			if(null != fileData && fileData.size() > 0)
			{
				String rgtnList = "", sendCountryCode = "";
				
				rgtnList = (String)fileData.get(0);
				
				ArrayList txnData = new ArrayList();
				try
				{
					txnData = txnQuriesCntrl.getTransactionDtl(groupId, "", rgtnList);
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling getTransactionDtl for rgtn :"+rgtnList+":", "DisbUtil.java", "DisbUtil", t, Logger.CRITICAL, groupId);
				}
				
				if(null != txnData && txnData.size() > 0)
				{
					HashSet<String> mandateTypeSet = new HashSet<String>();
					HashMap<String,Double> mandateWiseBalMap = new HashMap<String,Double>();
					
					boolean uniqMandateFlag = false, balMapFlag = false;
					try
					{
						uniqMandateFlag = getDistinctMandate(txnData, mandateTypeSet);
						
						balMapFlag = getBalanceMandatewise(mandateTypeSet, mandateWiseBalMap);
					}
					catch(Throwable t)
					{
						Logger.log("Error while calling getTransactionDtl for rgtn :"+rgtnList+":", "DisbUtil.java", "DisbUtil", t, Logger.CRITICAL, groupId);
					}
					
					Logger.log("Unique Mandate list uniqMandateFlag :"+uniqMandateFlag+": mandateTypeSet :"+mandateTypeSet+":"+
							" Balance Map balMapFlag :"+balMapFlag+": mandateWiseBalMap :"+mandateWiseBalMap+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO, groupId);
					
					if(uniqMandateFlag || balMapFlag)
					{
						Logger.log("Error while getting getDistinctMandate or getBalanceMandatewise", "DisbUtil.java", "DisbUtil", null, Logger.CRITICAL, groupId);
					}
					else
					{
						
						
						
						for(int i=0; i < txnData.size(); i++)
						{
							String temp[] = (String[])txnData.get(i);
							
							int updDisbStatusResult = -1, insDisbStatusResult = -1;
							String rgtn = "", mandateType = "", txnRefno = "", recvAmt = "";
							String disbStatus = "", toStatusCode = "", updatedBy = "", updatedUlid = "";
							//need to add other data or we can pass the temp directly
							
							updatedBy = "-7"; updatedUlid = "-33"; disbStatus = "P";
							
							rgtn 		= temp[0] == null ? "" : temp[0];
							mandateType = temp[54] == null ? "" : temp[54];
							txnRefno	= temp[35] == null ? "" : temp[35];
							recvAmt		= temp[23] == null ? "" : temp[23];
							
							Logger.log("Started disbursement for rgtn :"+rgtn+": with mandateType :"+mandateType+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO, groupId);
							
							boolean procFlg = checkBalance(mandateType, recvAmt, mandateWiseBalMap);
							
							if(!procFlg)
							{
								//we might need to call balance api again and check for txn min amount
								//if all true than set procFlag = true
								//it might get recursive so need to check it
							}
							
							if(procFlg)
							{
								try
								{
									ArrayList disbStatData = new ArrayList();
									disbStatData.add(groupId);
									disbStatData.add(rgtn);
									disbStatData.add(toStatusCode);
									disbStatData.add(updatedBy);
									disbStatData.add(updatedUlid);
									disbStatData.add(disbStatus);
									disbStatData.add(mandateType);
									disbStatData.add(txnRefno);
									
									insDisbStatusResult = addTxnDisbursementData(disbStatData);
								}
								catch(Throwable t)
								{
									Logger.log("Error while disbursement process for rgtn :"+fileData+":", "DisbUtil.java", "DisbUtil", t, Logger.CRITICAL);
								}
								Logger.log("Disbursement status add for rgtn :"+rgtn+": with mandateType :"+mandateType+": insDisbStatusResult :"+insDisbStatusResult+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO, groupId);
								if(insDisbStatusResult == 1)
								{
									if("IFT".equals(mandateType))
									{
										//call ift integration
										disbStatus = callCDCIIntegrationDisb(temp);
									}
									else if("IMPS".equals(mandateType))
									{
										//public String CDCIIntegrationDisb(ArrayList<String> txnData)
									}
									else if("NEFT".equals(mandateType))
									{
										//
									}
									else if("RTGS".equals(mandateType))
									{
										//
									}
									else
									{
										Logger.log("Invalid mandateType :"+mandateType+": for rgtn :"+rgtn+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO, groupId);
									}
									
									Logger.log("Ended disbursement for rgtn :"+rgtn+": with mandateType :"+mandateType+": status :"+disbStatus+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO, groupId);
									
									if("SUCCESS".equals(disbStatus))
									{
										toStatusCode = "203";
										disbStatus = "S";
									} 
									else if("HOLD".equals(disbStatus))
									{
										toStatusCode = "205"; //need to check
										disbStatus = "H";
									}
									else if("FAIL".equals(disbStatus))
									{
										toStatusCode = "205"; //need to check
										disbStatus = "F";
									}
									else if("ERROR".equals(disbStatus))
									{
										toStatusCode = "205"; //need to check
										disbStatus = "E";
										//this block for connectivity error or java error
										//might need to bifurgate as per error msg
										//call enquiry if there
										//or manually check status and take decision
									}
									else 
									{
										toStatusCode = "205";
										//disbStatus = "E";
										//no clarity hence pushed to hold queue
										//manual action required
									}
									
									try
									{
										ArrayList disbStatusData = new ArrayList();
										disbStatusData.add(groupId);
										disbStatusData.add(rgtn);
										disbStatusData.add(toStatusCode);
										disbStatusData.add(updatedBy);
										disbStatusData.add(updatedUlid);
										disbStatusData.add(disbStatus);
										
										updDisbStatusResult = updateTransactionStatus(disbStatusData);
									}
									catch(Throwable t)
									{
										Logger.log("Error while updating disbursement status for rgtn :"+rgtn+": mandateType :"+mandateType+": toStatusCode :"+toStatusCode+":", "DisbUtil.java", "DisbUtil", t, Logger.CRITICAL);
									}
								}
								else
								{
									Logger.log("Insert/Update failed for rgtn :"+rgtn+": insDisbStatusResult :"+insDisbStatusResult+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO, groupId);
								}
								Logger.log("Final disbursement status for rgtn :"+rgtn+": with mandateType :"+mandateType+": status :"+disbStatus+": updDisbStatusResult :"+updDisbStatusResult+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO, groupId);
							}
							else
							{
								//might not be required as min check will decide
							}
						}
					}
				}
				else
				{
					Logger.log("No data found for disbursement process for rgtn :"+fileData+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while disbursement process for rgtn :"+fileData+":", "DisbUtil.java", "DisbUtil", t, Logger.CRITICAL);
		}
		
		return "";
	}
	
	public int addTxnDisbursementData(ArrayList disbStatData)
	{
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer insQry		                    = new StringBuffer();	
		int inserResult 							= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime((String)disbStatData.get(0));
		
		try
		{
			int result = checkTxnDisbDataExists((String)disbStatData.get(1),(String)disbStatData.get(0));
			if(result == -8)
			{
				insQry.append(" INSERT INTO TxnDisbursmentStatus (	");
				insQry.append(" 	groupId,						");
				insQry.append(" 	rgtn,							");
				insQry.append(" 	mandateType,					");
				insQry.append(" 	disbStatus,						");
				insQry.append(" 	txnRefno,						");
				//insQry.append(" 	remark,							");
				insQry.append(" 	sysRemark,						");
				insQry.append(" 	createdBy,						");
				insQry.append(" 	createdUlId,					");
				insQry.append(" 	createdDate, 					");
				
				insQry.append(" 	updatedBy,						");
				insQry.append(" 	updatedUlid,					");
				insQry.append(" 	updatedDate 					");
				
				insQry.append(" 	) VALUES  (                     ");
				insQry.append(" 		?,							");//groupId
				insQry.append(" 		?,							");//rgtn
				insQry.append(" 		?,							");//mandateType
				insQry.append(" 		?,							");//disbStatus
				insQry.append(" 		?,							");//txnRefno
				//insQry.append(" 		?,							");//remark
				insQry.append(" 		?,							");//sysRemark
				insQry.append(" 		?,							");//createdBy
				insQry.append(" 		?,							");//createdUlId
				insQry.append("	"+currentdatetime+"		");//createdDate				
				insQry.append(" 		?,							");//updatedBy
				insQry.append(" 		?,							");//updatedUlid
				insQry.append("	"+currentdatetime+"		");//updatedDate
				insQry.append(" 		)						    ");
			
				params.add((String)disbStatData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)disbStatData.get(1));//rgtn
				paramTypes.add(0);
				params.add((String)disbStatData.get(6));//mandateType
				paramTypes.add(0);
				params.add((String)disbStatData.get(5));//disbStatus
				paramTypes.add(0);
				params.add((String)disbStatData.get(7));//txnRefno
				paramTypes.add(0);
				/*params.add((String)disbStatData.get(9));//remark
				paramTypes.add(0);*/
				params.add("Started processing attempt 1");//sysRemark
				paramTypes.add(0);
				params.add((String)disbStatData.get(3));//createdBy
				paramTypes.add(0);
				params.add((String)disbStatData.get(4));//createdUlId
				paramTypes.add(0);
				params.add((String)disbStatData.get(3));//updatedBy
				paramTypes.add(0);
				params.add((String)disbStatData.get(4));//updatedUlid
				paramTypes.add(0);
				
				inserResult = repository.executeQuery(insQry, params, paramTypes, (String)disbStatData.get(0));
				Logger.log("Insert query   params:"+params+"\n inserResult : "+inserResult, "DisbUtil.java", "DisbUtil", null, Logger.INFO, (String)disbStatData.get(0));
			}
			else if(result == -9 || result == -7)
			{
				insQry.append(" UPDATE TxnDisbursmentStatus SET		");
				insQry.append(" 	disbStatus = ?,                 ");
				insQry.append(" 	attemptCnt = attemptCnt+1,      ");
				insQry.append(" 	sysRemark = 'Reattempt Started',");
				insQry.append("		updatedBy = ?,                 	");
				insQry.append("		updatedUlId = ?,                ");
				insQry.append(" 	updateddate = "+currentdatetime+"  ");
				insQry.append(" WHERE						     	");
				insQry.append(" 	groupId = ?				       	");
				insQry.append(" AND	rgtn = ?				       	");
				
				if(result == -9) 
				{
					insQry.append(" AND disbStatus = 'P' 		        ");
					
					if("ORACLE".equals(SQLRepository.getDatabaseType((String)disbStatData.get(0))))
					{
						insQry.append(" AND updatedDate < (CURRENT_TIMESTAMP - interval '30' minute )     ");
					}
					else
					{
						insQry.append(" AND updatedDate < DateADD(mi, -30, CURRENT_TIMESTAMP)     ");	
					}
					
				}
				else if(result == -7) 
				{
					insQry.append(" AND disbStatus = 'E' 		        ");
				}
				
				params.add((String)disbStatData.get(5));//disbStatus
				paramTypes.add(0);
				params.add((String)disbStatData.get(3));//updatedBy
				paramTypes.add(0);
				params.add((String)disbStatData.get(4));//updatedUlId
				paramTypes.add(0);
				params.add((String)disbStatData.get(0));//groupId
				paramTypes.add(0);
				params.add((String)disbStatData.get(1));//rgtn
				paramTypes.add(0);
						
				inserResult = repository.executeQuery(insQry, params, paramTypes, (String)disbStatData.get(0));
				Logger.log("Update query params:"+params+"\n inserResult : "+inserResult, "DisbUtil.java", "DisbUtil", null, Logger.INFO, (String)disbStatData.get(0));
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addTxnDisbursementData", "DisbUtil.java", "DisbUtil", t, Logger.CRITICAL);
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
	
	public int checkTxnDisbDataExists(String rgtn, String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		int result                      = -1;
	
		//add time check query
		StringBuffer selectRecordQry = new StringBuffer();
	
		selectRecordQry.append(" SELECT						");
		selectRecordQry.append("	a.rgtn,					");//0
		selectRecordQry.append("	a.txnRefNo,	        	");//1
		selectRecordQry.append("	a.disbStatus,			");//2
		selectRecordQry.append("	a.createdDate,			");//3
		selectRecordQry.append("	a.updatedDate,			");//4
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			selectRecordQry.append("	CASE WHEN a.updatedDate < (CURRENT_TIMESTAMP - interval '30' minute)	");
		}
		else
		{
			selectRecordQry.append("	CASE WHEN a.updatedDate < DateADD(mi, -30, CURRENT_TIMESTAMP)	");
		}
		
		selectRecordQry.append("		THEN 'Y' ELSE 'N' END upDate30,								");//5
		selectRecordQry.append("	a.attemptCnt,			");//6
		selectRecordQry.append("	a.mandateType			");//7
		
		selectRecordQry.append(" FROM						");
		selectRecordQry.append("	TxnDisbursmentStatus a	");
		selectRecordQry.append(" WHERE a.rgtn = ?		    ");
		selectRecordQry.append(" 	AND a.groupId = ?		");
		
		params.add(rgtn);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
	
		ArrayList recordData  = new ArrayList();
		try
		{
			Logger.log("selectRecordQry selectRecordQry :"+selectRecordQry+": params:"+params+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO);
			recordData = repository.getRepositoryItems(selectRecordQry, params, paramTypes, groupId);
			if(recordData != null && recordData.size() > 0)
			{	
				//result = -9;
				String temp[] = (String[]) recordData.get(0);
				String txnRefNo = temp[1] == null ? "" : temp[1];
				String attemptCnt = temp[6] == null ? "" : temp[6];
				String disbStatus = temp[2] == null ? "" : temp[2];
				String mandateType = temp[7] == null ? "" : temp[7];
				String updDateChkWaitFlag = temp[5] == null ? "" : temp[5];
				
				Logger.log("Disb Status rgtn:"+temp[0]+": txnRefNo:"+temp[1]+": status :"+disbStatus+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO);
				
				if("S".equals(disbStatus)) {
					result = -1;
				} else if("H".equals(disbStatus)) {
					//hold will be process in exception queue
					result = -1;
				} else if("E".equals(disbStatus)) {
					//System or Any other reason hence manual intervention needed
					//check status if inquiry available
					result = -7;
				} else if("F".equals(disbStatus)) {
					//write logic
					//might need to change refno as per individual apis
					result = -1;
				} else if("P".equals(disbStatus)) {
					if("Y".equals(updDateChkWaitFlag)) {
						//check inquiry api
						result = -9;
					} else {
						result = -1;
					}
				}
				
				if(result == -7 || result == -9)
				{
					//write code for inquiry
					String inqResult = checkInquiry(groupId, rgtn, txnRefNo, mandateType, attemptCnt);
					if("SUCCESS".equals(inqResult)) {
						result = -1;
					}
					else if("".equals(inqResult)) {
						result = -1;
					}
				}
					
			}
			else
			{
				result = -8;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkTxnDisbDataExists", "DisbUtil.java", "DisbUtil", t, Logger.CRITICAL);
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
	
	public String checkInquiry(String groupId, String rgtn, String txnRefno, String mandateType, String attemptCnt)
	{
		String inqStaus = "";
		
		//call inquiry as per api
		inqStaus = "SUCCESS";
		
		return inqStaus;
	}
	
	public String callCDCIIntegrationDisb(String[] temp)
	{
		return "SUCCESS";
	}
	
	public int updateTransactionStatus(ArrayList txnInfo)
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
			updQry.append("		   updatedUlId	= ? ,		");
			updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
			updQry.append(" WHERE							");
			updQry.append(" rgtn IN	("+ (((String)txnInfo.get(1))) +")	"); 


			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(2));//statusCode
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(4));//updatedUlId
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			updQry		= new StringBuffer();

			updQry.append(" UPDATE	 TxnDisbursmentStatus	SET	"); 
			updQry.append("		   disbStatus = ?,			"); 
			updQry.append("		   updatedBy	= ? ,		"); 
			updQry.append("		   updatedUlId	= ? ,		");
			updQry.append("		   updatedDate	= " + currentdatetime + "	"); 
			updQry.append(" WHERE							");
			updQry.append(" 	rgtn IN	("+ (((String)txnInfo.get(1))) +")	");
			
			quries.add(updQry.toString());

			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add((String)txnInfo.get(5));//disbStatus
			paramTypes.add(0);
			params.add((String)txnInfo.get(3));//updatedBy
			paramTypes.add(0);
			params.add((String)txnInfo.get(4));//updatedUlId
			paramTypes.add(0);
			
			paramsList.add(params);
			paramTypesList.add(paramTypes);
			
			
			Logger.log("updateTransactionStatus :"+quries+": params :"+params+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO, (String)txnInfo.get(0));

			try 
			{
				//Logger.log("in achBankAccountAddAction nested try quries: " + quries + " \n paramsList : " + paramsList, "DisbUtil.java", "DisbUtil", null, Logger.INFO);
				insertResult = repository.executeBatch(quries, paramsList, paramTypesList, (String)txnInfo.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("Error in updateTransactionStatus", "DisbUtil.java", "DisbUtil", null, Logger.INFO, (String)txnInfo.get(0));
			}
		}	

		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatus", "DisbUtil.java", "DisbUtil", t, Logger.CRITICAL, (String)txnInfo.get(0));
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
	
	
	public boolean getDistinctMandate(ArrayList txnData, HashSet<String> mandateTypeSet)
	{
		boolean errFlag = false;
		try
		{
			if(null != txnData && txnData.size() >0)
			{
				//for(String[] strMandArr : txnData)
				for(int i=0; i<txnData.size(); i++)
				{
					String[] temp = (String[]) txnData.get(i);
					String mandateType = temp[54] == null ? "" : temp[54];
					
					mandateTypeSet.add(mandateType);
				}
			}
		}
		catch(Throwable t)
		{
			errFlag= true;
			Logger.log("Error while getting getDistinctMandate for txnData :"+txnData+":", "DisbUtil.java", "DisbUtil", t, Logger.CRITICAL);
		}
		
		Logger.log("MandateType unique list :"+mandateTypeSet+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO);
		return errFlag;
	}
	
	
	//to configure for cases when 2 mandate types have the same account
	//refere GroupCountryMandate table for active mandates and their accno
	public boolean getBalanceMandatewise(HashSet<String> mandateTypeSet, HashMap<String,Double> mandateWiseBalMap)
	{
		boolean errFlag = false;
		
		try
		{
			for(String mandate : mandateTypeSet)
			{
				mandateWiseBalMap.put(mandate, 0d);
				
				if("IFT".equals(mandate))
				{
					double iftBalance = getIFTBalance();
					mandateWiseBalMap.put(mandate, iftBalance);
				}
				else if("NEFT".equals(mandate))
				{
					double neftBalance = getNEFTBalance();
					mandateWiseBalMap.put(mandate, neftBalance);
				}
				else if("RTGS".equals(mandate))
				{
					double rtgsBalance = getIRTGSBalance();
					mandateWiseBalMap.put(mandate, rtgsBalance);
				}
				else if("IMPS".equals(mandate))
				{
					double impsBalance = getIMPSBalance();
					mandateWiseBalMap.put(mandate, impsBalance);
				}
			}
		}
		catch(Throwable t)
		{
			errFlag= true;
			Logger.log("Error while getting getBalanceMandatewise for txnData :"+mandateTypeSet+":", "DisbUtil.java", "DisbUtil", t, Logger.CRITICAL);
		}
		
		Logger.log("MandateType wise balance list :"+mandateWiseBalMap+":", "DisbUtil.java", "DisbUtil", null, Logger.INFO);
		
		return errFlag;
	}
	
	/************************ balance section starts*********************/
	public double getIFTBalance() 
	{
		return 1000000;
	}
	
	public double getNEFTBalance() 
	{
		return 2000000;
	}
	
	public double getIRTGSBalance() 
	{
		return 3000000;
	}
	
	public double getIMPSBalance() 
	{
		return 4000000;
	}
	
	/************************ balance section ends*********************/
	
	public boolean chkBalGreaterThanMinAmt(ArrayList txnData, HashMap<String,Double> mandateWiseBalMap, String mandateType, int startIndex)
	{
		boolean allowFlag = true;
		
		try
		{
			double minTxnAmt = getMinTxnAmt(txnData, mandateType, startIndex);
			double mandateBal = mandateWiseBalMap.get(mandateType);
			
			if(minTxnAmt > mandateBal) {
				allowFlag = false;
			}
		}
		catch(Throwable t)
		{
			allowFlag= false;
			Logger.log("Error while chkBalGreaterThanMinAmt for mandateType :"+mandateType+":", "DisbUtil.java", "DisbUtil", t, Logger.CRITICAL);
		}
		
		return allowFlag;
	}
	
	public double getMinTxnAmt(ArrayList txnData, String mandateType, int startIndex)
	{
		double minAmt = 0d;
		
		int j=0;
		for(int i=startIndex; i<txnData.size(); i++)
		{
			String[] temp = (String[]) txnData.get(i);
			double recvAmt = Double.parseDouble(temp[23]);
			String mandate = temp[54] == null ? "" : temp[54];
			
			if(mandateType.equals(mandate))
			{
				if(j == 0)
				{
					minAmt = recvAmt;
				}
				else 
				{
					{
						if(minAmt > recvAmt) {
							minAmt = recvAmt;
						}
					}
				}
				j++;
			}
		}
		
		return minAmt;
	}
	
	public boolean checkBalance(String mandateType, String recvAmt, HashMap<String,Double> mandateWiseBalMap)
	{
		boolean availBalFlag = false;
		
		try
		{
			double recvAmount = Double.parseDouble(recvAmt);
			double curBal = mandateWiseBalMap.get(mandateType);
			
			if(curBal >= recvAmount)
			{
				mandateWiseBalMap.put(mandateType, (curBal-recvAmount));
				availBalFlag = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error while checkBalance for mandateType :"+mandateType+":", "DisbUtil.java", "DisbUtil", t, Logger.CRITICAL);
		}
		
		return availBalFlag;
	}
	
	
	/************** Disbursement Section ends **************************************/
	
}
