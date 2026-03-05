package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import com.api.remitGuru.component.util.CurrentThreadRequest;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RequestAttributeTypes;
import com.api.remitGuru.component.util.dao.SQLRepository;


public class DealBooking implements Serializable {

	SQLRepository repository;
	
	public DealBooking() 
	{
		repository = new SQLRepository();
	}
	
	public boolean bookDeal()
	{
		boolean flag = false;
		ArrayList resultData = new ArrayList();
		
		
		return flag;
	}
	
	//public int processCredenceLotFund(ArrayList credDealData)
	public int addLotFunding(ArrayList credDealData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult		            = -1;

		try
		{
			insQry.append(" INSERT INTO LotFunding	 (						");
			insQry.append("		groupId     ,								");//0   
			insQry.append("		dealId ,									");//1   
			insQry.append("		sendCountryCode ,							");//2   
			insQry.append("		sendCurrencyCode ,							");//3   
			insQry.append("		recvCountryCode ,							");//4   
			insQry.append("		recvCurrencyCode  ,							");//5
			insQry.append("		referenceType  ,							");//6   
			insQry.append("		lotAmount  ,								");//7   
			insQry.append("		credenceRate  ,								");//8   
			insQry.append("		weightedBaseRate  ,							");//9
			insQry.append("		remarks  ,									");//10  
			insQry.append("		createdDate ,								");  
			insQry.append("		createdBy  ,								");//11  
			insQry.append("		createdUlId,								");//11
			insQry.append("		agencyId,									");//12
			insQry.append("		refNo1,										");//13
			insQry.append("		bankName,									");//14
			insQry.append("		accNumber,									");//15
			insQry.append("		recordstatus,								");//16
			insQry.append("		siFlag,										");//17
			insQry.append("		corridor,									");//18
			insQry.append("		eventType,									");//19
			insQry.append("		trans_noDealId								");//20
			insQry.append("		) VALUES (									");
			insQry.append("		? , 										");
			insQry.append("		? , 										");
			insQry.append("		? , 										");
			insQry.append("		? , 										");
			insQry.append("		? , 										");
			insQry.append("		? , 										");
			insQry.append("		? , 										");
			insQry.append("		? , 										");
			insQry.append("		? , 										");
			insQry.append("		? , 										");
			insQry.append("		? , 										");
			insQry.append("		GETDATE() 	,								");
			insQry.append("		? , 										");
			insQry.append("		? ,											");
			insQry.append("		? ,											");
			insQry.append("		? ,											");
			insQry.append("		? ,											");
			insQry.append("		? ,											");
			insQry.append("		? ,											");
			insQry.append("		? ,											");
			insQry.append("		? ,											");
			insQry.append("		? ,											");
			insQry.append("		? )											");
				
			params.add((String)credDealData.get(0));//strGroupId
			paramTypes.add(0);
			params.add((String)credDealData.get(1));//dealId
			paramTypes.add(0);
			params.add((String)credDealData.get(2));//sendCountryCode
			paramTypes.add(0);
			params.add((String)credDealData.get(3));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)credDealData.get(4));//recvCountryCode
			paramTypes.add(0);
			params.add((String)credDealData.get(5));//recvCurrencyCode
			paramTypes.add(0);
			params.add((String)credDealData.get(6));//referenceType
			paramTypes.add(0);
			params.add((String)credDealData.get(7));//lotAmount
			paramTypes.add(0);
			params.add((String)credDealData.get(8));//credenceRate
			paramTypes.add(0);
			params.add((String)credDealData.get(9));//weightedBaseRate
			paramTypes.add(0);
			params.add((String)credDealData.get(10));//remarks
			paramTypes.add(0);
			params.add((String)credDealData.get(11));//createdBy
			paramTypes.add(0);
			params.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//createdUlId
			paramTypes.add(0);
			params.add((String)credDealData.get(12));//strAgencyId
			paramTypes.add(0);
			params.add((String)credDealData.get(13));//refNo
			paramTypes.add(0);
			params.add((String)credDealData.get(14));//bankName
			paramTypes.add(0);
			params.add((String)credDealData.get(15));//accNumber
			paramTypes.add(0);
			params.add((String)credDealData.get(18));//recordStatus
			paramTypes.add(0);
			params.add((String)credDealData.get(16));//siFlag
			paramTypes.add(0);
			params.add((String)credDealData.get(17));//corridor
			paramTypes.add(0);
			params.add((String)credDealData.get(19));//eventType
			paramTypes.add(0);
			params.add((String)credDealData.get(20));//trans_noDealId
			paramTypes.add(0);

			Logger.log("addLotFunding insQry :"+insQry+":\nparams :"+params+":", "DealBooking.java", "DealBooking", null, Logger.INFO, (String)credDealData.get(0));
			//insertResult = repository.executeQuery(insQry, params, paramTypes, (String)credDealData.get(0));
			
			if("ORACLE".equals(SQLRepository.getDatabaseType((String)credDealData.get(0))))
				insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, (String)credDealData.get(0), new String [] { "LOTFUNDID" });
			else if("POSTGRE".equals(SQLRepository.getDatabaseType((String)credDealData.get(0))))
				insertResult = repository.retrieveIdentityPostgre(insQry, params, paramTypes, (String)credDealData.get(0), new String [] { "lotfundid" });
			else
				insertResult = repository.retrieveIdentity(insQry, params, paramTypes, (String)credDealData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in addLotFunding", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, (String)credDealData.get(0));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		return insertResult;
	}
	
	public LinkedHashMap<String,String> processAgentLotFunding(ArrayList agentLotData)
	{
		LinkedHashMap<String,String> lotStatusMap = new LinkedHashMap<String,String>();
		try
		{
			if(null != agentLotData && agentLotData.size() >0)
			{
				for(int x=0; x < agentLotData.size(); x = x+1)
				{
					ArrayList<String> lotFundfData = (ArrayList<String>) agentLotData.get(x);
					
					String groupId = (String)lotFundfData.get(0);
					String statusFlag = (String)lotFundfData.get(5);
					String lotFundId = (String)lotFundfData.get(2);
					Logger.log("Started processing for groupId :"+groupId+": agencyId :"+lotFundfData.get(1)+": lotFundId :"+lotFundId+": dealId :"+lotFundfData.get(3)+":statusFlag :"+statusFlag+": siFlag :"+lotFundfData.get(6)+": interimFlag :"+lotFundfData.get(7)+": corridor :"+lotFundfData.get(19)+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
					
					if("A".equals(statusFlag))
					{
						ArrayList dealConfigData = new ArrayList();
						dealConfigData = getDealConfigData(lotFundfData);
						
						if(null != dealConfigData && dealConfigData.size() >0)
						{
							//check for record exists
							String lotPostCheck = checkLotPositionExists(lotFundfData);
							Logger.log("For lotFundId :"+lotFundId+": lotPostCheck :"+lotPostCheck+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
						
							if("EXISTS".equals(lotPostCheck))
							{
								boolean procStatus = updateLotPosition(lotFundfData);
								
								if(procStatus)
								{
									int updResult = updLotFuningStatus(lotFundfData);
									
									Logger.log("Update Result for lotFundId :"+lotFundId+": updResult :"+updResult+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
									
									if(updResult > 0) {
										lotStatusMap.put(lotFundId, "SUCCESS");
									} else {
										lotStatusMap.put(lotFundId, "FAILED");
									}
								}
								else
								{
									lotStatusMap.put(lotFundId, "FAILED");
								}
							}
							else if("NOTEXISTS".equals(lotPostCheck))
							{
								int updResult = updLotFuningStatus(lotFundfData);
								
								Logger.log("Update Result for lotFundId :"+lotFundId+": updResult :"+updResult+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
								
								if(updResult > 0) 
								{
									int insResult = insertLotPostionEntry(lotFundfData, dealConfigData);
									
									if(insResult > 0) {
										
										int stmtResult = addStatementEntry(lotFundfData);
										Logger.log("Statement Result for lotFundId :"+lotFundId+": stmtResult :"+stmtResult+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
										
										lotStatusMap.put(lotFundId, "SUCCESS");
									}
									else 
									{
										lotStatusMap.put(lotFundId, "FAILED");
										lotFundfData.set(4, "A");
										lotFundfData.set(5, "U");
										int revUpdResult = updLotFuningStatus(lotFundfData);
										
										Logger.log("Update Result for lotFundId :"+lotFundId+": revUpdResult :"+revUpdResult+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
									}
								}
								else 
								{
									lotStatusMap.put(lotFundId, "FAILED");
								}
							}
							else
							{
								lotStatusMap.put(lotFundId, "FAILED");
							}
						}
						else
						{
							lotStatusMap.put(lotFundId, "FAILED");
							Logger.log("No deal config data fpund for :"+lotFundfData+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
						}
					}
					else
					{
						//update query to update lot funding status
						int updResult = updLotFuningStatus(lotFundfData);
						
						Logger.log("Update Result for lotFundId :"+lotFundId+": updResult :"+updResult+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
						
						if(updResult > 0) {
							lotStatusMap.put(lotFundId, "SUCCESS");
						} else {
							lotStatusMap.put(lotFundId, "FAILED");
						}
					}
				}
			}
			else
			{
				Logger.log("No agent lotfund data found", "DealBooking.java", "DealBooking", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in processAgentLotFunding", "DealBooking.java", "DealBooking", t, Logger.CRITICAL);
		}
		finally
		{
			//
		}
		
		return lotStatusMap;
	}
	
	
	public int updLotFuningStatus(ArrayList<String> lotFundfData)
	{
		ArrayList<Object> params						= new ArrayList<Object>();
		ArrayList<Integer> paramTypes					= new ArrayList<Integer>();
		StringBuffer updQry 							= new StringBuffer();
		int updResult	            					= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(lotFundfData.get(0));
		
		try
		{
			String recordStatus = (String)lotFundfData.get(5);
			updQry = new StringBuffer();
			
			updQry.append("	Update LotFunding	SET	 			");
			updQry.append(" 	recordStatus = ?,	 			");
			updQry.append("   	checkerRemarks = ?,				");
			updQry.append("   	updatedBy = ?,     				");
			updQry.append("   	updatedUlId = ?,     			");
			updQry.append("   	updatedDate = "+currentdatetime+"  ");
			
			if("A".equals(recordStatus)) 
			{
				updQry.append("   	,authorisedBy = ?     		");
				updQry.append("   	,authorisedUlid = ?     	");
				updQry.append("   	,authorisedDate = "+currentdatetime+"  ");
			}
			
			updQry.append("	WHERE groupId	 = ?	    		");
			updQry.append("	 AND agencyId = ?    				");
			updQry.append("	 AND lotFundId = ?    				");
			updQry.append("	 AND recordStatus = ?    			");//might need to change
			
			params		= new ArrayList<Object>();
			paramTypes	= new ArrayList<Integer>();
			
			params.add(lotFundfData.get(5));//toRecordStatus
			paramTypes.add(0);
			params.add(lotFundfData.get(18));//checkerRemark
			paramTypes.add(0);
			params.add(lotFundfData.get(8));//updatedBy
			paramTypes.add(0);
			params.add(lotFundfData.get(9));//updatedUlId
			paramTypes.add(0);
			
			if("A".equals(recordStatus)) 
			{
				params.add(lotFundfData.get(8));//authorisedBy
				paramTypes.add(0);
				params.add(lotFundfData.get(9));//authorisedUlid
				paramTypes.add(0);
			}
			
			params.add(lotFundfData.get(0));//groupId
			paramTypes.add(0);
			params.add(lotFundfData.get(1));//agencyId
			paramTypes.add(0);
			params.add(lotFundfData.get(2));//lotFundId
			paramTypes.add(0);
			params.add(lotFundfData.get(4));//fromRecordStatus
			paramTypes.add(0);
			
			Logger.log("Update lotFund query :"+updQry.toString()+":\nparams :"+params+":\nparamTypes :"+paramTypes+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
			updResult = repository.executeQuery(updQry, params, paramTypes, lotFundfData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error while updating lotFunding status", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, lotFundfData.get(0));
			updResult = -1;
		}
		finally 
		{
			params 		= null;
			paramTypes 	= null;
			updQry 		= null;
		}
		return updResult;
	}
	
	public String checkLotPositionExists(ArrayList<String> lotFundfData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQry				= new StringBuffer();
		ArrayList result				= new ArrayList();
		String chkStatus				= "ERROR";
		
		try
		{
			//String siFlag = (String)lotFundfData.get(6);
			String interimFlag = (String)lotFundfData.get(7);
			
			selQry.append(" SELECT 							");
			selQry.append(" 	a.lotPosId					");//0
			selQry.append("	FROM							");
			selQry.append(" 	lotPosition a	 			");
			selQry.append(" WHERE a.groupid = ?				");
			selQry.append("  AND a.agencyId = ?				");
			
			selQry.append("  AND a.sendCountryCode = ?		");
			selQry.append("  AND a.sendCurrencyCode = ?		");
			
			if("Y".equals(interimFlag))
			{
				selQry.append("  AND a.interimCountryCode = ?	");
				selQry.append("  AND a.interimCurrencyCode = ?	");
			}
			
			selQry.append("  AND a.recvCountryCode = ?		");
			selQry.append("  AND a.recvCurrencyCode = ?		");
			
			
			params.add((String)lotFundfData.get(0)); //groupId
			paramTypes.add(0);
			params.add((String)lotFundfData.get(1)); //agencyId
			paramTypes.add(0);
			
			params.add((String)lotFundfData.get(20)); //sendCountryCode
			paramTypes.add(0);
			params.add((String)lotFundfData.get(21)); //sendCurrencyCode
			paramTypes.add(0);
			if("Y".equals(interimFlag))
			{
				params.add((String)lotFundfData.get(22)); //interimCountryCode
				paramTypes.add(0);
				params.add((String)lotFundfData.get(23)); //interimCurrencyCode
				paramTypes.add(0);
			}
			params.add((String)lotFundfData.get(24)); //recvCountryCode
			paramTypes.add(0);
			params.add((String)lotFundfData.get(25)); //recvCurrencyCode
			paramTypes.add(0);
			
			Logger.log("checkLotPositionExists selQry :" +selQry+ ": params :" +params+ ":", "DealBooking.java", "DealBooking", null, Logger.INFO);
			result = repository.getRepositoryItems(selQry, params, paramTypes, lotFundfData.get(0));
			
			if(null != result && result.size()>0)
			{
				chkStatus = "EXISTS";
			}
			else
			{
				chkStatus = "NOTEXISTS";
			}
		}
		catch(Throwable t)
		{
			chkStatus = "ERROR";
			Logger.log("Exception in checkLotPositionExists outer", "DealBooking.java", "DealBooking", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selQry 		= null;
		}
		return chkStatus;
	}
	
	public boolean updateLotPosition(ArrayList<String> lotFundfData)
	{
		boolean flag = false;
		ArrayList resultData = new ArrayList();
		try
		{
			String p_remarks = "Cover Fund Entry";
			
			com.api.remitGuru.component.util.RGUtil rg = new com.api.remitGuru.component.util.RGUtil();
			String noopDay = rg.getCurrentDayType(lotFundfData.get(20), lotFundfData.get(24), lotFundfData.get(0));
			
			ArrayList<String> bookingData = new ArrayList<String>();
			bookingData.add(lotFundfData.get(0));//groupId
			bookingData.add(lotFundfData.get(1));//agencyId
			bookingData.add("0");//p_branchId
			bookingData.add(lotFundfData.get(8));//p_agentId
			
			bookingData.add(lotFundfData.get(20));//p_sendCntCode
			bookingData.add(lotFundfData.get(21));//p_sendCurCode
			bookingData.add(lotFundfData.get(24));//p_recvCntCode
			bookingData.add(lotFundfData.get(25));//p_recvCurCode
			bookingData.add(lotFundfData.get(22));//p_intCntCode
			bookingData.add(lotFundfData.get(23));//p_intCurCode
			
			bookingData.add(lotFundfData.get(26));//p_txnType
			bookingData.add(lotFundfData.get(2));//p_uniqueRefno
			bookingData.add(lotFundfData.get(3));//p_credDealId
			bookingData.add("C");//p_claimType
			bookingData.add(p_remarks);//p_remarks
			bookingData.add(lotFundfData.get(8));//p_updatedBy
			bookingData.add(lotFundfData.get(9));//p_updBy_Ulid
			
			if("S".equals(lotFundfData.get(6)))
				bookingData.add(lotFundfData.get(15));//p_sendAmount
			else
				bookingData.add("0");//p_sendAmount
			
			bookingData.add(lotFundfData.get(16));//p_credenceRate_S
			bookingData.add(lotFundfData.get(16));//p_credenceRate_I
			
			bookingData.add(lotFundfData.get(6));//p_sendInterimCreditFlag
			bookingData.add(noopDay);//p_noopDay
			
			if("I".equals(lotFundfData.get(6)))
				bookingData.add(lotFundfData.get(15));//p_intAmount
			else
				bookingData.add("0");//p_intAmount
			
			bookingData.add(lotFundfData.get(14));//referenceType
			bookingData.add("");//stmtId pass value in case of reverse entry
			
			resultData = repository.checkAndUpdateBalance(bookingData, lotFundfData.get(0));
			
			Logger.log("Before calling proc data :"+bookingData, "DealBooking.java", "DealBooking", null, Logger.INFO, lotFundfData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateLotPosition", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, lotFundfData.get(0));
			flag = false;
		}
		
		Logger.log("Result of procedure :"+resultData+":", "DealBooking.java", "DealBooking", null, Logger.INFO, lotFundfData.get(0));
		if(null != resultData && resultData.size() > 0)
		{
			try
			{
				String status = (String)resultData.get(0);
				
				if("S".equals(status))
					flag = true;
			}
			catch(Throwable t)
			{
				Logger.log("Error while checking procedure return value", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, lotFundfData.get(0));
				flag = false;
			}
		}
		
		return flag;
	}
	
	public int insertLotPostionEntry(ArrayList<String> lotFundfData, ArrayList dealConfigData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insResult		            = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(lotFundfData.get(0));
		try
		{
			String siFlag = (String)lotFundfData.get(6);
			String interimFlag = (String)lotFundfData.get(7);
			
			String temp[] = (String[])dealConfigData.get(0);
			
			insQry.append(" 	INSERT INTO lotPosition (   		");
			insQry.append(" 			lotStmtId,             		");//0
			insQry.append(" 			groupId,                	");//1
			insQry.append(" 			agencyId,                	");//2
			insQry.append(" 			branchId,               	");//3
			
			insQry.append(" 			sendCountryCode,            ");//4
			insQry.append(" 			sendCurrencyCode,           ");//5
		
			if("Y".equals(interimFlag))
			{
				insQry.append(" 		interimCountryCode,         ");//6
				insQry.append(" 		interimCurrencyCode,        ");//7
			}
			
			insQry.append(" 			recvCountryCode,            ");//8
			insQry.append(" 			recvCurrencyCode,           ");//9
			insQry.append(" 			dealConfigId,               ");//10
			
			insQry.append(" 			eventType,                 	");//11
			insQry.append(" 			claimFlag,                 	");//12
			insQry.append(" 			referenceId,             	");//13
			insQry.append(" 			dealId,                    	");//14
			insQry.append(" 			eventDate,                 	");//15
			insQry.append(" 			transactionAmount,          ");//16
			
			if("S".equals(siFlag))
			{
				insQry.append(" 			variable_s_i,           ");//17
				insQry.append(" 			available_s_i,          ");//18
				insQry.append(" 			deductedFlag_s_i,       ");//19
				insQry.append(" 			transactionAmount_s,    ");//20
				insQry.append(" 			weightedBaseRate_s_i,   ");//21
				insQry.append(" 			credencerate_s,         ");//22
				insQry.append(" 			canredeem_s_i,          ");//23
				insQry.append(" 			lotamount_s,            ");//24
				insQry.append(" 			fundingthreshhold_s,    ");//25
				insQry.append(" 			nooplimit_s,            ");//26
			}
			else
			{
				insQry.append(" 			variable_i_r,           ");//15
				insQry.append(" 			available_i_r,          ");//21
				insQry.append(" 			deductedFlag_i_r,       ");//22
				insQry.append(" 			transactionAmount_i,    ");//19
				insQry.append(" 			weightedBaseRate_i_r,   ");//20
				insQry.append(" 			credencerate_i,         ");//18
				insQry.append(" 			canredeem_i_r,          ");//23
				insQry.append(" 			lotamount_i,            ");//16
				insQry.append(" 			fundingthreshhold_i,    ");//14
				insQry.append(" 			nooplimit_i,            ");//17
			}
			
			insQry.append(" 			remarks,                  	");//27
			insQry.append(" 			createdBy,                  ");//28
			insQry.append(" 			createdDate,                ");//29
			insQry.append(" 			createdUlId,	           	");//30
			insQry.append(" 			referenceType	           	");//31
			
			insQry.append(" 			) VALUES (         			");
			
			insQry.append(" 			'1',	      				");//0 lotStmtId
			insQry.append(" 			?,		             		");//1 groupId
			insQry.append(" 			?,		             		");//2 agencyId
			insQry.append(" 			?,		             		");//3 branchId
			insQry.append(" 			?,		             		");//4 sendCountryCode
			insQry.append(" 			?,		             		");//5 sendCurrencyCode
			
			if("Y".equals(interimFlag))
			{
				insQry.append(" 			?,		             	");//6 interimCountryCode
				insQry.append(" 			?,		             	");//7 interimCurrencyCode
			}
			
			insQry.append(" 			?,		             		");//8 recvCountryCode
			insQry.append(" 			?,		             		");//9 recvCurrencyCode
			insQry.append(" 			?,		             		");//10 dealConfigId
			insQry.append(" 			?,		             		");//11 eventType
			insQry.append(" 			?,		             		");//12 claimFlag
			insQry.append(" 			?,		             		");//13 referenceId
			insQry.append(" 			?,		             		");//14 dealId
			insQry.append(" " + currentdatetime + ",		");//15 eventDate
			insQry.append(" 			?,		             		");//16 transactionAmount
			
			insQry.append(" 			?,		             		");//17 variable
			insQry.append(" 			?,		             		");//18 available
			insQry.append(" 			?,		             		");//19 deductedFlag
			insQry.append(" 			?,		             		");//20 transactionAmount
			insQry.append(" 			?,		             		");//21 weightedBaseRate
			insQry.append(" 			?,		             		");//22 credencerate
			insQry.append(" 			?,		             		");//23 canredeem
			insQry.append(" 			?,		             		");//24 lotamount
			insQry.append(" 			?,		             		");//25 fundingthreshhold
			insQry.append(" 			?,		             		");//26 nooplimit
			
			insQry.append(" 			?,		             		");//27 remarks
			insQry.append(" 			?,		             		");//28 createdBy
			insQry.append(" " + currentdatetime + ",		");//29 createdDate
			insQry.append(" 			?,		             		");//30 createdUlId
			insQry.append(" 			?		             		");//31 referenceType
			
			insQry.append(" 			)		             		");
			
			
			params.add(lotFundfData.get(0));//groupId
			paramTypes.add(0);
			params.add(lotFundfData.get(1));//agencyId
			paramTypes.add(0);
			params.add("");//branchId
			paramTypes.add(0);
			
			//Use send and recv country from corridor
			params.add(lotFundfData.get(20));//sendCountryCode
			paramTypes.add(0);
			params.add(lotFundfData.get(21));//sendCurrencyCode
			paramTypes.add(0);
			
			if("Y".equals(interimFlag))
			{
				params.add(lotFundfData.get(22));//interimCountryCode
				paramTypes.add(0);
				params.add(lotFundfData.get(23));//interimCurrencyCode
				paramTypes.add(0);
			}
			params.add(lotFundfData.get(24));//recvCountryCode
			paramTypes.add(0);
			params.add(lotFundfData.get(25));//recvCurrencyCode
			paramTypes.add(0);
			
			params.add(temp[0] == null ? "" : temp[0]);//dealConfigId //need to get it via query
			paramTypes.add(0);
			params.add(lotFundfData.get(26));//eventType
			paramTypes.add(0);
			params.add("C");//claimFlag
			paramTypes.add(0);
			params.add(lotFundfData.get(2));//referenceId lotFundId
			paramTypes.add(0);
			params.add(lotFundfData.get(3));//dealId
			paramTypes.add(0);
			params.add(lotFundfData.get(15));//transactionAmount
			paramTypes.add(0);
			
			/*conditional params starts*/
			
			params.add(lotFundfData.get(15));//variable
			paramTypes.add(0);
			params.add(lotFundfData.get(15));//available
			paramTypes.add(0);
			params.add("Y");//deductedFlag
			paramTypes.add(0);
			params.add(lotFundfData.get(15));//transactionAmount
			paramTypes.add(0);
			params.add(lotFundfData.get(17));//weightedBaseRate
			paramTypes.add(0);
			params.add(lotFundfData.get(16));//credencerate
			paramTypes.add(0);
			params.add("Y");//canredeem
			paramTypes.add(0);
			
			if("S".equals(siFlag))
			{
				params.add(temp[1] == null ? "" : temp[1]);//lotamount //need to get it via query
				paramTypes.add(0);
				params.add(temp[2] == null ? "" : temp[2]);//fundingthreshhold //need to get it via query
				paramTypes.add(0);
				params.add(temp[3] == null ? "" : temp[3]);//nooplimit //need to get it via query
				paramTypes.add(0);
			}
			else if("I".equals(siFlag))
			{
				params.add(temp[4] == null ? "" : temp[4]);//lotamount //need to get it via query
				paramTypes.add(0);
				params.add(temp[5] == null ? "" : temp[5]);//fundingthreshhold //need to get it via query
				paramTypes.add(0);
				params.add(temp[6] == null ? "" : temp[6]);//nooplimit //need to get it via query
				paramTypes.add(0);
			}
			
			/*conditional params starts*/
			
			params.add("Cover Fund Added");//remarks
			paramTypes.add(0);
			params.add(lotFundfData.get(8));//createdBy
			paramTypes.add(0);
			params.add(lotFundfData.get(9));//createdUlId
			paramTypes.add(0);
			params.add(lotFundfData.get(14));//referenceType
			paramTypes.add(0);
			
			Logger.log("add lotPosition :"+insQry.toString()+":\nparam :"+params+":\nparamTypes :"+paramTypes+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
			insResult = repository.executeQuery(insQry, params, paramTypes, lotFundfData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertLotPostionEntry", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, lotFundfData.get(0));
			insResult = -1;
		}
		finally 
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		
		Logger.log("lotPosition insResult :"+insResult+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
		
		return insResult;
	}
	
	public ArrayList getDealConfigData(ArrayList lotFundfData)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result	 			= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		String groupId = (String)lotFundfData.get(0);
		
		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		    query.append(" SELECT						");
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		    query.append(" SELECT						");
		else
		    query.append(" SELECT TOP 1					");

		query.append("		a.dealConfigId,					");//0
		query.append("		a.lotAmount_S,					");//1
		query.append("		a.fundingThreshhold_S,			");//2
		query.append("		a.noopLimit_S,					");//3
		query.append("		a.lotAmount_I,					");//4
		query.append("		a.fundingThreshhold_I,			");//5
		query.append("		a.noopLimit_I					");//6
		query.append(" FROM									");
		query.append("		DealConfigMaster a	 			");
		query.append(" WHERE			 					");
		query.append("		a.groupId  				= ?		");
		query.append(" AND a.agencyId	 			= ?		");
		query.append(" AND a.sendCountryCode	 	= ?		");
		query.append(" AND a.sendCurrencyCode		= ?		");
		query.append(" AND a.interimCountryCode		= ?		");
		query.append(" AND a.interimCurrencyCode	= ?		");
		query.append(" AND a.recvCountryCode	 	= ?		");
		query.append(" AND a.recvCurrencyCode		= ?		");
		query.append(" AND a.isActive				= 'Y'	");
		query.append(" AND a.recordStatus			= 'A'	");
		query.append(" ORDER BY a.createdDate DESC 			");

		if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
		    query.append("  FETCH FIRST 1 rows only   	");
		else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		    query.append("  LIMIT 1						");
		
		params.add((String)lotFundfData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)lotFundfData.get(1));//agencyId
		paramTypes.add(0);
		params.add((String)lotFundfData.get(20));//sendCountryCode
		paramTypes.add(0);
		params.add((String)lotFundfData.get(21));//sendCurrencyCode
		paramTypes.add(0);
		params.add((String)lotFundfData.get(22));//interimCountryCode
		paramTypes.add(0);
		params.add((String)lotFundfData.get(23));//interimCurrencyCode
		paramTypes.add(0);
		params.add((String)lotFundfData.get(24));//recvCountryCode
		paramTypes.add(0);
		params.add((String)lotFundfData.get(25));//recvCurrencyCode
		paramTypes.add(0);

		try
		{
			Logger.log("getDealConfigData query :"+query + "\n params :" +params, "DealBooking.java", "DealBooking", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,(String)lotFundfData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDealConfigData", "DealBooking.java", "DealBooking", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}
		
		return result;
	}
	
	public int addStatementEntry(ArrayList<String> lotFundfData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insResult		            = -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(lotFundfData.get(0));
		
		try
		{
			String siFlag = (String)lotFundfData.get(6);
			String interimFlag = (String)lotFundfData.get(7);
			
			insQry.append(" 	INSERT INTO groupAgentStatement (   ");
			insQry.append(" 			groupId,                	");//0
			insQry.append(" 			agencyId,                	");//1
			insQry.append(" 			eventDate,               	");//2
			insQry.append(" 			corrSendCountryCode,        ");//3
			insQry.append(" 			corrRecvCountryCode,        ");//4
			insQry.append(" 			eventType,           		");//5
			insQry.append(" 			referenceId,          		");//6
			insQry.append(" 			sendCountryCode,           	");//7
			insQry.append(" 			sendCurrencyCode,           ");//8
			insQry.append(" 			interimCountryCode,         ");//9
			insQry.append(" 			interimCurrencyCode,        ");//10
			insQry.append(" 			recvCountryCode,            ");//11
			insQry.append(" 			recvCurrencyCode,           ");//12
			insQry.append(" 			amount,           			");//13
			
			if("S".equals(siFlag))
			{
				insQry.append(" 			amount_s,           	");//14
				insQry.append(" 			deductedFlag_S,         ");//15
				insQry.append(" 			openBalance_S,          ");//16
				insQry.append(" 			closingBalance_S,       ");//17
				insQry.append(" 			canRedeem_S,           	");//18
			}
			else
			{
				insQry.append(" 			amount_i,           	");//14
				insQry.append(" 			deductedFlag_I,         ");//15
				insQry.append(" 			openBalance_I,          ");//16
				insQry.append(" 			closingBalance_I,       ");//17
				insQry.append(" 			canRedeem_I,           	");//18
			}
			
			insQry.append(" 			claimFlag,           		");//19
			insQry.append(" 			deductedFlag,           	");//20
			insQry.append(" 			canRedeem,           		");//21
			insQry.append(" 			particulars,           		");//22
			insQry.append(" 			remarks,           			");//23
			insQry.append(" 			createdBy,          		");//24
			insQry.append(" 			createdDate,          		");//25
			insQry.append(" 			createdUlId,           		");//26
			insQry.append(" 			eventDate_tz           		");//27
			
			insQry.append(" 			) VALUES (         			");
			
			insQry.append(" 			?,	      					");//0 groupId
			insQry.append(" 			?,		             		");//1 agencyId
			insQry.append(" " + currentdatetime + ",		");//2 eventDate
			insQry.append(" 			?,		             		");//3 corrSendCountryCode
			insQry.append(" 			?,		             		");//4 corrRecvCountryCode
			insQry.append(" 			?,		             		");//5 eventType
			insQry.append(" 			?,		             		");//6 referenceId
			insQry.append(" 			?,		             		");//7 sendCountryCode
			insQry.append(" 			?,		             		");//8 sendCurrencyCode
			insQry.append(" 			?,		             		");//9 interimCountryCode
			insQry.append(" 			?,		             		");//10 interimCurrencyCode
			insQry.append(" 			?,		             		");//11 recvCountryCode
			insQry.append(" 			?,		             		");//12 recvCurrencyCode
			insQry.append(" 			?,		             		");//13 amount
			insQry.append(" 			?,		             		");//14 amount_s/amount_I
			insQry.append(" 			?,							");//15 deductedFlag_S/deductedFlag_I
			insQry.append(" 			?,		             		");//16 openBalance_S/openBalance_I
			insQry.append(" 			?,		             		");//17 closingBalance_S/closingBalance_I
			insQry.append(" 			?,		             		");//18 canRedeem_S/canRedeem_I
			insQry.append(" 			?,		             		");//19 claimFlag
			insQry.append(" 			?,		             		");//20 deductedFlag
			insQry.append(" 			?,		             		");//21 canRedeem
			insQry.append(" 			?,		             		");//22 particulars
			insQry.append(" 			?,		             		");//23 remarks
			insQry.append(" 			?,		             		");//24 createdBy
			insQry.append(" " + currentdatetime + ",		");//25 createdDate
			insQry.append(" 			?,		             		");//26 createdUlId
			
			if("SQL".equals(SQLRepository.getDatabaseType(lotFundfData.get(0)))) {
				insQry.append(" GETDATE() AT TIME ZONE 'India Standard Time'  AT TIME ZONE ? , 	");//27 eventDate_tz
			} else {
				insQry.append(" " + currentdatetime + " , ");
			}
			
			insQry.append(" 			)		             		");
			
			
			params.add(lotFundfData.get(0));//groupId
			paramTypes.add(0);
			params.add(lotFundfData.get(1));//agencyId
			paramTypes.add(0);
			params.add(lotFundfData.get(20));//corrSendCountryCode
			paramTypes.add(0);
			params.add(lotFundfData.get(24));//corrRecvCountryCode
			paramTypes.add(0);
			params.add("CF");//eventType
			paramTypes.add(0);
			params.add(lotFundfData.get(2));//referenceId
			paramTypes.add(0);
			params.add(lotFundfData.get(20));//sendCountryCode
			paramTypes.add(0);
			params.add(lotFundfData.get(21));//sendCurrencyCode
			paramTypes.add(0);
			params.add(lotFundfData.get(22));//interimCountryCode
			paramTypes.add(0);
			params.add(lotFundfData.get(23));//interimCurrencyCode
			paramTypes.add(0);
			params.add(lotFundfData.get(24));//recvCountryCode
			paramTypes.add(0);
			params.add(lotFundfData.get(25));//recvCurrencyCode
			paramTypes.add(0);
			params.add(lotFundfData.get(15));//amount
			paramTypes.add(0);
			params.add(lotFundfData.get(15));//amount_s/amount_I
			paramTypes.add(0);
			params.add("Y");//deductedFlag_S/deductedFlag_I
			paramTypes.add(0);
			params.add("0");//openBalance_S/openBalance_I
			paramTypes.add(0);
			params.add(lotFundfData.get(15));//closingBalance_S/closingBalance_I
			paramTypes.add(0);
			params.add("Y");//canRedeem_S/canRedeem_I
			paramTypes.add(0);
			params.add("C");//claimFlag
			paramTypes.add(0);
			params.add("Y");//deductedFlag
			paramTypes.add(0);
			params.add("Y");//canRedeem
			paramTypes.add(0);
			
			params.add("Cover Fund");//particulars
			paramTypes.add(0);
			params.add(lotFundfData.get(18));//remarks
			paramTypes.add(0);
			params.add(lotFundfData.get(8));//createdBy
			paramTypes.add(0);
			params.add(lotFundfData.get(9));//createdUlId
			paramTypes.add(0);
			
			if("SQL".equals(SQLRepository.getDatabaseType(lotFundfData.get(0)))) {
				String timeZone_tz = "India Standard Time";
				if(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ) != null && !"".equals(CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ)))
					timeZone_tz = CurrentThreadRequest.get().get(RequestAttributeTypes.TIMEZONE_TZ);
				
				params.add(timeZone_tz);//eventDate_tz
				paramTypes.add(0);
			}
			
			Logger.log("query addStatementEntry :"+insQry.toString()+":\nparam :"+params+":\nparamTypes :"+paramTypes+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
			insResult = repository.executeQuery(insQry, params, paramTypes, lotFundfData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in addStatementEntry", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, lotFundfData.get(0));
			insResult = -1;
		}
		finally 
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		
		Logger.log("Result of addStatementEntry :"+insResult+":", "DealBooking.java", "DealBooking", null, Logger.INFO, lotFundfData.get(0));
		
		return insResult;
	}
	
	public boolean refundTransaction(ArrayList rgtnData)
	{
		boolean flag = false;
		String noopDay = "";
		
		if(null != rgtnData && rgtnData.size() > 0)
		{
			ArrayList resultData = new ArrayList();
			try
			{
				String remarks = "Transaction Refund";
				
				ArrayList<String> bookingData = new ArrayList<String>();
				
				bookingData.add((String)rgtnData.get(0));//groupId
				bookingData.add((String)rgtnData.get(7));//agencyId
				bookingData.add((String)rgtnData.get(8));//p_branchId
				bookingData.add((String)rgtnData.get(9));//p_agentId
				
				bookingData.add((String)rgtnData.get(10));//p_sendCntCode
				bookingData.add((String)rgtnData.get(11));//p_sendCurCode
				bookingData.add((String)rgtnData.get(12));//p_recvCntCode
				bookingData.add((String)rgtnData.get(13));//p_recvCurCode
				
				bookingData.add((String)rgtnData.get(14));//p_intCntCode
				bookingData.add((String)rgtnData.get(15));//p_intCurCode
				
				bookingData.add((String)rgtnData.get(26));//p_txnType
				bookingData.add((String)rgtnData.get(4));//p_uniqueRefno
				bookingData.add("");//p_credDealId
				bookingData.add("C");//p_claimType
				bookingData.add((String)rgtnData.get(6));//p_remarks
				bookingData.add((String)rgtnData.get(25));//p_updatedBy
				bookingData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));//p_updBy_Ulid
				bookingData.add((String)rgtnData.get(16));//p_sendAmount
				
				bookingData.add((String)rgtnData.get(17));//p_credenceRate_S
				bookingData.add((String)rgtnData.get(19));//p_credenceRate_I
				
				bookingData.add("");//p_sendInterimCreditFlag
				bookingData.add((String)rgtnData.get(27));//p_noopDay
				bookingData.add((String)rgtnData.get(18));//p_intAmount
				bookingData.add("");//p_sendInterimCreditFlag
				bookingData.add("");//stmtId pass value in case of reverse entry
				
				Logger.log("Before calling proc data :"+bookingData, "DealBooking.java", "DealBooking", null, Logger.INFO, (String)rgtnData.get(0));
				resultData = repository.checkAndUpdateBalance(bookingData, (String)rgtnData.get(0));
			}
			catch(Throwable t)
			{
				Logger.log("ERROR while processing refund for :"+rgtnData+": for rgtn :"+(String)rgtnData.get(4)+":", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, (String)rgtnData.get(0));
			}
			
			Logger.log("Result of procedure :"+resultData+":", "DealBooking.java", "DealBooking", null, Logger.INFO, (String)rgtnData.get(0));
			if(null != resultData && resultData.size() > 0)
			{
				try
				{
					String status = (String)resultData.get(0);
					if("S".equals(status))
						flag = true;
					
					//might require to write query to check groupAgentStatement for deduct flag in case of mulitple hit at same time
				}
				catch(Throwable t)
				{
					Logger.log("Error while checking procedure return value", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, (String)rgtnData.get(0));
					flag = false;
				}
			}
		}
		else
		{
			Logger.log("Rgtn data not found :"+rgtnData+": for rgtn :"+(String)rgtnData.get(4)+":", "DealBooking.java", "DealBooking", null, Logger.INFO, (String)rgtnData.get(0));
		}
		
		return flag;
	}
	
	public ArrayList getInterimCountryCurrency(String groupId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result			 	= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT							");
		query.append("		countryCode,				");
		query.append("		currencyCode,				");
		query.append("		sendCountryCode,			");
		query.append("		sendCurrencyCode,			");
		query.append("		recvCountryCode,			");
		query.append("		recvCurrencyCode			");
		query.append(" FROM								");
		query.append("		GroupInterimCountryCurrency	");
		query.append(" WHERE			 				");
		query.append("		groupId = ? 				");
		query.append(" AND	isActive = 'Y' 				");
		
		params.add(groupId);
		paramTypes.add(0);	

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);

			//Logger.log(" getInterimCountryCurrency query :"+query + "\n params :" +params+ "\n result :" +result.size(), "DealBooking.java", "DealBooking", null, Logger.DEBUG);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getInterimCountryCurrency", "DealBooking.java", "DealBooking", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int addDealConfigMaster(ArrayList insData)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer insQry		        	= new StringBuffer();
		int insertResult		            = -1;

		try
		{
			int result = checkDealConfigExists(insData);
			
			if(result != -9)
			{
				try
				{
					insQry.append(" INSERT INTO DealConfigMaster	 (		");
					insQry.append("		groupId     ,						");//0
					insQry.append("		sendCountryCode ,					");//1   
					insQry.append("		sendCurrencyCode ,					");//2 
					insQry.append("		interimCountryCode ,				");//3   
					insQry.append("		interimCurrencyCode ,				");//4 		
					insQry.append("		recvCountryCode ,					");//5   
					insQry.append("		recvCurrencyCode  ,					");//6
					insQry.append("		noopDay  ,							");//7   
					insQry.append("		timeZone  ,							");   
					insQry.append("		fundingThreshhold_S  ,				");//8   
					insQry.append("		fundingThreshhold_I  ,				");//9  
					insQry.append("		lotAmount_S  ,						");//10  
					insQry.append("		lotAmount_I  ,						");//11  
					insQry.append("		noopLimit_S  ,						");//12  
					insQry.append("		noopLimit_I  ,						");//13  
					insQry.append("		dealBookingStartTime_S  ,			");//14  
					insQry.append("		dealBookingEndTime_S  ,				");//15  
					insQry.append("		dealBookingStartTime_I  ,			");//16  
					insQry.append("		dealBookingEndTime_I  ,				");//17  
					insQry.append("		noopThreshhold_S  ,					");//18  
					insQry.append("		noopThreshhold_I  ,					");//19  
					insQry.append("		isActive  ,							");//20  
					insQry.append("		AGENCYID  ,							");//21  
					insQry.append("		lastThreshHoldMailSent  ,			");//22  
					insQry.append("		lastFullConsumptionMailSent  ,		");//23  
					insQry.append("		createdDate  ,						");  
					insQry.append("		createdBy  ,						");//24  
					insQry.append("		createdUlId							");//24
					insQry.append("		) VALUES (							");
					insQry.append("		? , 								");
					insQry.append("		? , 								"); 
					insQry.append("		? , 								");
					insQry.append("		? , 								"); 
					insQry.append("		? , 								");	
					insQry.append("		? , 								"); 
					insQry.append("		? , 								");
					insQry.append("		? , 								"); 
					insQry.append("		GETDATE() , 						");
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								"); 
					insQry.append("		? , 								");   
					insQry.append("		GETDATE() 	,						");
					insQry.append("		? , 								");
					insQry.append("		? )									");
				

					params.add((String)insData.get(0));
					paramTypes.add(0);
					params.add((String)insData.get(1));
					paramTypes.add(0);
					params.add((String)insData.get(2));
					paramTypes.add(0);
					params.add((String)insData.get(3));
					paramTypes.add(0);
					params.add((String)insData.get(4));
					paramTypes.add(0);
					params.add((String)insData.get(5));
					paramTypes.add(0);
					params.add((String)insData.get(6));
					paramTypes.add(0);
					params.add((String)insData.get(7));
					paramTypes.add(0);
					params.add((String)insData.get(8));
					paramTypes.add(0);
					params.add((String)insData.get(9));
					paramTypes.add(0);
					params.add((String)insData.get(10));
					paramTypes.add(0);
					params.add((String)insData.get(11));
					paramTypes.add(0);
					params.add((String)insData.get(12));
					paramTypes.add(0);
					params.add((String)insData.get(13));
					paramTypes.add(0);
					params.add((String)insData.get(14));
					paramTypes.add(0);
					params.add((String)insData.get(15));
					paramTypes.add(0);
					params.add((String)insData.get(16));
					paramTypes.add(0);
					params.add((String)insData.get(17));
					paramTypes.add(0);
					params.add((String)insData.get(18));
					paramTypes.add(0);
					params.add((String)insData.get(19));
					paramTypes.add(0);
					params.add((String)insData.get(20));
					paramTypes.add(0);
					params.add((String)insData.get(21));
					paramTypes.add(0);
					params.add((String)insData.get(22));
					paramTypes.add(0);
					params.add((String)insData.get(23));
					paramTypes.add(0);
					params.add((String)insData.get(24));
					paramTypes.add(0);
					params.add((String)insData.get(24));
					paramTypes.add(0);
					
					insertResult = repository.executeQuery(insQry, params, paramTypes, (String)insData.get(0));
					
					Logger.log(" addDealConfigMaster insQry : " + insQry + "\n params : " + params + "\n insertResult : " + insertResult, "DealBooking.java", "DealBooking", null, Logger.INFO, (String)insData.get(0));
				}
				catch (Throwable t) 
				{
					Logger.log("Error in addDealConfigMaster inner ", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, (String)insData.get(0));
					insertResult = -1;
				}
			}
			else
			{
				insertResult = result;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in addDealConfigMaster outer ", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, (String)insData.get(0));
			insertResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			insQry     = null;
		}
		return insertResult;
	}
	
	public int checkDealConfigExists(ArrayList insData)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData  = new ArrayList();
		int result                      = 1;
		
		query.append(" SELECT							");
		query.append("		dealConfigId				");
		query.append(" FROM								");
		query.append("		DealConfigMaster			");
		query.append(" WHERE			 				");
		query.append("		groupId = ? 				");
		query.append(" AND	sendCountryCode = ? 		");
		query.append(" AND	sendCurrencyCode = ? 		");
		query.append(" AND	recvCountryCode = ? 		");
		query.append(" AND	recvCurrencyCode = ? 		");
		query.append(" AND	noopDay = ? 				");
		query.append(" AND	isActive = 'Y' 				");
		query.append(" AND	recordStatus = 'A' 			");
		query.append(" ORDER BY createdDate DESC 		");

		params.add((String)insData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)insData.get(1));//sendCountryCode
		paramTypes.add(0);
		params.add((String)insData.get(2));//sendCurrencyCode
		paramTypes.add(0);
		params.add((String)insData.get(5));//recvCountryCode
		paramTypes.add(0);
		params.add((String)insData.get(6));//recvCurrencyCode
		paramTypes.add(0);
		params.add((String)insData.get(7));//noopDay
		paramTypes.add(0);
		
		try
		{
			Logger.log("checkDealConfigExists : "+query.toString()+"\nparams :"+params, "DealBooking.java", "DealBooking", null, Logger.INFO, (String)insData.get(0));
			recordData = repository.getRepositoryItems(query, params, paramTypes, (String)insData.get(0));	
			if(recordData != null && recordData.size() > 0)
			{	
				result = -9;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDealConfigExists", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, (String)insData.get(0));
			recordData = null;
		}
		finally
		{
			params          = null;
			paramTypes      = null;
			recordData      = null;
			query = null;
		}	

		return result;
	}

	public ArrayList getDealConfigDetails(ArrayList dealConfigData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selectQry			= new StringBuffer();
		ArrayList result				= new ArrayList();

		try
		{
			selectQry.append(" SELECT 			 				");
			selectQry.append("		sendCountryCode,			");//0
			selectQry.append("		sendCurrencyCode,			");//1
			selectQry.append("		interimCountryCode,			");//2
			selectQry.append("		interimCurrencyCode,		");//3
			selectQry.append("		recvCountryCode,			");//4
			selectQry.append("		recvCurrencyCode,			");//5
			selectQry.append("		noopDay, 					");//6
			selectQry.append("		fundingThreshhold_S,   		");//7
			selectQry.append("		fundingThreshhold_I, 		");//8
			selectQry.append("		lotAmount_S,  				");//9
			selectQry.append("		lotAmount_I, 				");//10
			selectQry.append("		noopLimit_S, 				");//11
			selectQry.append("		noopLimit_I, 				");//12
			selectQry.append("		dealBookingStartTime_S, 	");//13
			selectQry.append("		dealBookingEndTime_S, 		");//14
			selectQry.append("		dealBookingStartTime_I, 	");//15
			selectQry.append("		dealBookingEndTime_I, 		");//16
			selectQry.append("		noopThreshhold_S, 			");//17
			selectQry.append("		noopThreshhold_I, 			");//18
			selectQry.append("		lastThreshHoldMailSent, 	");//19
			selectQry.append("		lastFullConsumptionMailSent,");//20
			selectQry.append("		isActive 	,				");//21
			selectQry.append("		dealConfigId ,				");//22
			selectQry.append("		agencyId	 				");//22
			selectQry.append(" FROM DealConfigMaster			");
			selectQry.append(" WHERE  groupId = ? 				");
			selectQry.append(" AND 	  agencyId =	?			");
			selectQry.append(" AND 	  sendCountryCode = ?  		");
			selectQry.append(" AND 	  sendCurrencyCode = ?		");
			selectQry.append(" AND 	  recvCountryCode = ?  		");
			selectQry.append(" AND 	  recvCurrencyCode = ?		");
			selectQry.append(" AND 	  noopDay = ?				");
			selectQry.append(" AND    recordStatus = 'A'		");
			selectQry.append(" ORDER BY createdDate DESC 		");
			
			params.add((String)dealConfigData.get(0));
			paramTypes.add(0);
			params.add((String)dealConfigData.get(1));
			paramTypes.add(0);
			
			params.add((String)dealConfigData.get(2));
			paramTypes.add(0);
			params.add((String)dealConfigData.get(3));
			paramTypes.add(0);
					
			params.add((String)dealConfigData.get(4));
			paramTypes.add(0);
			params.add((String)dealConfigData.get(5));
			paramTypes.add(0);
			
			params.add((String)dealConfigData.get(6));
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(selectQry, params, paramTypes,(String)dealConfigData.get(0));

			Logger.log("getDealConfigDetails selectQry :" + selectQry + "\n params : " + params + "\n result : " + result.size(), "DealBooking.java", "DealBooking", null, Logger.DEBUG);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDealConfigDetails", "DealBooking.java", "DealBooking", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public int modifyDealConfigMaster(ArrayList configData)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry				= new StringBuffer();
		int updateResult 				= -1;

		try
		{
			updQry.append(" UPDATE DealConfigMaster SET 				");
			updQry.append("		fundingThreshhold_S			= ?,		");//0
			updQry.append("		fundingThreshhold_I			= ?,		");//1
			updQry.append("		lotAmount_S					= ?,		");//2
			updQry.append("		lotAmount_I					= ?,		");//3
			updQry.append("		noopLimit_S					= ?,		");//4
			updQry.append("		noopLimit_I					= ?,		");//5
			updQry.append("		dealBookingStartTime_S		= ?,		");//6
			updQry.append("		dealBookingEndTime_S		= ?,		");//7
			updQry.append("		dealBookingStartTime_I		= ?,		");//8
			updQry.append("		dealBookingEndTime_I		= ?,		");//9
			updQry.append("		noopThreshhold_S			= ?,		");//10
			updQry.append("		noopThreshhold_I			= ?,		");//11
			updQry.append("		isActive					= ?,		");//12
			updQry.append("		updatedBy					= ?,		");//13
			updQry.append("		updatedUlId					= ?,		");//14
			updQry.append("		updatedDate					= GETDATE()	");
			updQry.append("	WHERE										");
			updQry.append("		groupId						= ?			");//0
			updQry.append("	AND	dealConfigId				= ?			");//26
			updQry.append("	AND	agencyid					= ?			");//26
			updQry.append("	AND	sendCountryCode				= ?			");//26
			updQry.append("	AND	sendCurrencyCode			= ?			");//26
			updQry.append("	AND	recvCountryCode				= ?			");//26
			updQry.append("	AND	recvCurrencyCode			= ?			");//26
			updQry.append("	AND	noopDay						= ?			");//26
			updQry.append("	AND recordStatus 				= 'A'		");//26
			

			params.add((String)configData.get(8));//fundingThreshhold_S
			paramTypes.add(0);
			params.add((String)configData.get(9));//fundingThreshhold_I
			paramTypes.add(0);
			params.add((String)configData.get(10));//lotAmount_S
			paramTypes.add(0);
			params.add((String)configData.get(11));//lotAmount_I
			paramTypes.add(0);
			params.add((String)configData.get(12));//noopLimit_S
			paramTypes.add(0);
			params.add((String)configData.get(13));//noopLimit_I
			paramTypes.add(0);
			params.add((String)configData.get(14));//dealBookingStartTime_S
			paramTypes.add(0);
			params.add((String)configData.get(15));//dealBookingEndTime_S
			paramTypes.add(0);
			params.add((String)configData.get(16));//dealBookingStartTime_I
			paramTypes.add(0);
			params.add((String)configData.get(17));//dealBookingEndTime_I
			paramTypes.add(0);
			params.add((String)configData.get(18));//noopThreshhold_S
			paramTypes.add(0);
			params.add((String)configData.get(19));//noopThreshhold_I
			paramTypes.add(0);
			params.add((String)configData.get(20));//isActive
			paramTypes.add(0);
			params.add((String)configData.get(22));//updatedBy
			paramTypes.add(0);
			params.add((String)configData.get(23));//updatedUlId
			paramTypes.add(0);
			params.add((String)configData.get(0));//groupId
			paramTypes.add(0);
			params.add((String)configData.get(24));//dealConfigId
			paramTypes.add(0);
			params.add((String)configData.get(21));//agencyid
			paramTypes.add(0);
			params.add((String)configData.get(1));//sendCountryCode
			paramTypes.add(0);
			params.add((String)configData.get(2));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)configData.get(5));//recvCountryCode
			paramTypes.add(0);
			params.add((String)configData.get(6));//recvCurrencyCode
			paramTypes.add(0);
			params.add((String)configData.get(7));//noopDay
			paramTypes.add(0);
			
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)configData.get(0));	

			Logger.log("modifyDealConfigMaster updQry : " + updQry + "\n params :" +params + "\n updateResult : " + updateResult, "DealBooking.java", "DealBooking", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in modifyDealConfigMaster", "DealBooking.java", "DealBooking", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			params      = null;
			paramTypes  = null;	
			updQry      = null;
		}
		return updateResult;
	}
	
	public ArrayList getDealLotData(String groupId,String noopDay,String agencyId)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result	 			= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT															");
		query.append("		a.agencyId,													");//0
		query.append("		b.dealConfigId,												");//1
		query.append("		CASE 														");
		query.append("		WHEN (((ISNULL(available_S_I,0)) < b.fundingThreshhold_S) 	");
		query.append("		  AND ((ISNULL(available_S_I,0)) < 0))						");
		query.append("		THEN (b.lotAmount_S + ((ISNULL(available_S_I,0)) * -1))		");
		query.append("		WHEN (((ISNULL(available_S_I,0)) < b.fundingThreshhold_S)	");
		query.append("		   AND ((ISNULL(available_S_I,0)) > 0))						");
		query.append("		THEN b.lotAmount_S											");
		query.append("		ELSE	'0'													");
		query.append("		END nextLotAmt_s,											");//3
		query.append("		CASE														");
		query.append("		WHEN (((ISNULL(available_I_R,0)) < b.fundingThreshhold_I) 	");
		query.append("		 AND ((ISNULL(available_I_R,0)) < 0))						");
		query.append("		THEN (b.lotAmount_I + ((ISNULL(available_I_R,0)) * -1))		");
		query.append("		WHEN (((ISNULL(available_I_R,0)) < b.fundingThreshhold_I) 	");
		query.append("		 AND ((ISNULL(available_I_R,0)) > 0))						");
		query.append("		THEN b.lotAmount_I											");
		query.append("		ELSE	'0'													");//4
		query.append("		END nextLotAmt_i			");
		query.append(" FROM								");
		query.append("		lotPosition a,	 			");
		query.append("		DealConfigMaster b	 		");
		query.append(" WHERE			 				");
		query.append("		a.groupId = b.groupId		");
		query.append(" and a.agencyId = b.agencyId		");
		query.append(" and b.noopDay  = ?				");
		query.append(" and a.agencyId = ?				");
		query.append(" and b.recordStatus = 'A'			");
		query.append(" ORDER BY b.createdDate DESC 		");
		
		params.add(noopDay);//groupId
		paramTypes.add(0);
		params.add(agencyId);//agencyId
		
		try
		{
			Logger.log("getDealLotData query :"+query + "\n params :" +params, "DealBooking.java", "DealBooking", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDealLotData", "DealBooking.java", "DealBooking", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}
		
		return result;
	}
	
	public ArrayList getNoopLimit(String groupId, String noopDay, String agencyId, String amount, String interimSendAmount)
	{
		StringBuffer query 				= new StringBuffer();
		ArrayList result	 			= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		
		
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
		{
			query.append(" SELECT													");
			query.append("		CASE 												");
			query.append("			 WHEN (a.available_S_I - ?) >= b.noopLimit_S	");	//a.variable_S_I 
			query.append("		THEN 'N' ELSE 'Y' END  AS \"NoopExceed_S\",			");//0
			query.append("		CASE 												");
			query.append("		WHEN (a.available_I_R - ?) >= b.noopLimit_I			");
			query.append("		  THEN 'N' ELSE 'Y' END AS \"NoopExceed_I\"			");//1
			query.append(" FROM														");
			query.append("		lotPosition a,	 									");
			query.append("		DealConfigMaster b	 								");
			query.append(" WHERE			 										");
			query.append("		a.groupId = b.groupId								");
			query.append(" and a.agencyId = b.agencyId								");
			query.append(" and a.groupId  = ?										");
			query.append(" and b.noopDay  = ?										");
			query.append(" and a.agencyId = ?										");
			query.append(" and b.recordStatus = 'A'									");
			query.append(" ORDER BY b.createdDate DESC 								");
		}
		else
		{
			query.append(" SELECT													");
			query.append("		CASE 												");
			query.append("			 WHEN (a.available_S_I - ?) >= b.noopLimit_S		");	//a.variable_S_I 
			query.append("		THEN 'N' ELSE 'Y' END 'NoopExceed_S',				");//0
			query.append("		CASE 												");
			query.append("		WHEN (a.available_I_R - ?) >= b.noopLimit_I			");
			query.append("		  THEN 'N' ELSE 'Y' END 'NoopExceed_I'				");//1
			query.append(" FROM														");
			query.append("		lotPosition a,	 									");
			query.append("		DealConfigMaster b	 								");
			query.append(" WHERE			 										");
			query.append("		a.groupId = b.groupId								");
			query.append(" and a.agencyId = b.agencyId								");
			query.append(" and a.groupId  = ?										");
			query.append(" and b.noopDay  = ?										");
			query.append(" and a.agencyId = ?										");
			query.append(" and b.recordStatus = 'A'									");
			query.append(" ORDER BY b.createdDate DESC 								");
		}
		
		if(null == interimSendAmount || "".equals(interimSendAmount))
			interimSendAmount = "0";
		
		params.add(amount);
		paramTypes.add(0);
		params.add(interimSendAmount);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);
		params.add(noopDay);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("getNoopLimit query : params :" +params, "DealBooking.java", "DealBooking", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getNoopLimit", "DealBooking.java", "DealBooking", t, Logger.CRITICAL);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query = null;
		}
		
		return result;
	}

	public ArrayList getActiveCredenceWebTicket(String groupId, String interval)
	{
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		try
		{
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append(" SELECT						");
			else
				query.append(" SELECT TOP 1					");
			//query.append(" SELECT	TOP 1						");
			query.append("		a.genTickId,					");//0
			query.append("		a.ticketId,						");//1
			query.append("		a.groupId,						");
			query.append("		a.userId,						");
			query.append("		a.apiRequest,					");
			query.append("		a.apiResponse,					");
			query.append("		a.ticketId,						");
			query.append("		a.message,						");
			query.append("		a.apiStatus,					");
			query.append("		a.isActive						");
			query.append(" FROM									");
			query.append(" TxnGenerateTicketAPIReqResDtls a 	");
			query.append(" WHERE a.groupId = ?				 	");
			query.append(" 	AND a.apiStatus = 'S' 				");
			query.append(" 	AND a.ticketId IS NOT NULL			");
			
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
				query.append(" AND a.createdDate > SYSDATE - (? / 86400) ");
			}
			else if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {			    
			    query.append(" AND a.createdDate > NOW() - (? * INTERVAL '1 second') ");
			}
			else {
				query.append(" 	AND a.createdDate > DATEADD(second, ?, GETDATE()) 	");
			}
			
			query.append("	  ORDER BY a.createdDate DESC		");
			
			if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("  FETCH FIRST 1 rows only   	");
			else if("POSTGRE".equals(SQLRepository.getDatabaseType(groupId)))
				query.append("  LIMIT 1   	");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(interval);
			paramTypes.add(1);
			
			Logger.log("getActiveCredenceWebTicket query :"+query +"\n params :"+params+":", "DealBooking.java", "DealBooking", null, Logger.INFO);
			
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveCredenceWebTicket", "DealBooking.java", "DealBooking", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}
	
	public ArrayList getGroupCorridorDtl(String groupId) 
	{
		ArrayList result 				= new ArrayList();;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQuery 			= new StringBuffer();
		
		selQuery.append("SELECT 								");
		selQuery.append("	a.groupId,							");//0
		selQuery.append("	a.sendCountryCode,					");//1
		selQuery.append("	a.sendCurrencyCode,					");//2
		selQuery.append("	a.recvCountryCode,					");//3
		selQuery.append("	a.recvCurrencyCode,					");//4
		selQuery.append("	CASE WHEN b.intCountryCode != '' THEN 'Y' ELSE 'N' END interimFlag,");//5
		selQuery.append("	b.intCountryCode,					 ");//6
		selQuery.append("	b.intCurrencyCode, 					");//7
		selQuery.append("	CASE WHEN b.intCountryCode != ''	");
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId))) {
			selQuery.append("	THEN (b.sendCountryCode || '-' || b.sendCurrencyCode || '-' || b.intCountryCode || '-' || b.intCurrencyCode|| '-S' || ");
			selQuery.append("	'~' || b.intCountryCode || '-' || b.intCurrencyCode || '-' || b.recvCountryCode || '-' || b.recvCurrencyCode || '-I')");
		} else {
			selQuery.append("	THEN (b.sendCountryCode+'-'+b.sendCurrencyCode+'-'+b.intCountryCode+'-'+b.intCurrencyCode+'-S'+");
			selQuery.append("	'~'+b.intCountryCode+'-'+b.intCurrencyCode+'-'+b.recvCountryCode+'-'+b.recvCurrencyCode+'-I')");
		}		
		selQuery.append(" 	ELSE '' end dealFor					");//8
		selQuery.append("	FROM GrpCntCurRecvCntCur a			");
		selQuery.append("	LEFT JOIN GrpCntCurRCntCurICntCur b ON a.groupId = b.groupId");
		selQuery.append("	AND a.sendCountryCode = b.sendCountryCode	");
		selQuery.append("	AND a.sendCurrencyCode = b.sendCurrencyCode	");
		selQuery.append("	AND a.recvCountryCode = b.recvCountryCode	");
		selQuery.append("	AND a.recvCurrencyCode = b.recvCurrencyCode	");
		selQuery.append("	AND b.isActive ='Y'					");
		selQuery.append("	WHERE								");
		selQuery.append("		a.groupId 	= ? 				");
		selQuery.append(" 	AND a.isActive	= 'Y'				");

		params.add(groupId);
		paramTypes.add(0);
		
		try 
		{
			result = repository.getRepositoryItems(selQuery, params, paramTypes,groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getGroupCorridorDtl", "DealBooking.java", "DealBooking", t, Logger.CRITICAL);
		}
		
		return result;
	}
	
	public ArrayList getGroupCorridorDtl(ArrayList formData)
	{
		ArrayList result 				= new ArrayList();;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQuery 			= new StringBuffer();
		
		selQuery.append("SELECT 								");
		selQuery.append("	a.groupId,							");//0
		selQuery.append("	a.sendCountryCode,					");//1
		selQuery.append("	a.sendCurrencyCode,					");//2
		selQuery.append("	a.recvCountryCode,					");//3
		selQuery.append("	a.recvCurrencyCode,					");//4
		selQuery.append("	CASE WHEN b.intCountryCode != '' THEN 'Y' ELSE 'N' END interimFlag,");//5
		selQuery.append("	b.intCountryCode,					 ");//6
		selQuery.append("	b.intCurrencyCode, 					");//7
		selQuery.append("	CASE WHEN b.intCountryCode != ''	");
		
		if("ORACLE".equals(SQLRepository.getDatabaseType((String)formData.get(0)))) {		
			selQuery.append("	THEN (b.sendCountryCode || '-' || b.sendCurrencyCode || '-' || b.intCountryCode || '-' || b.intCurrencyCode || '-S' || ");
			selQuery.append("	'~' || b.intCountryCode || '-' || b.intCurrencyCode || '-' || b.recvCountryCode || '-' || b.recvCurrencyCode || '-I')");
		} else {
			selQuery.append("	THEN (b.sendCountryCode+'-'+b.sendCurrencyCode+'-'+b.intCountryCode+'-'+b.intCurrencyCode+'-S'+");
			selQuery.append("	'~'+b.intCountryCode+'-'+b.intCurrencyCode+'-'+b.recvCountryCode+'-'+b.recvCurrencyCode+'-I')");
		}
		
		selQuery.append(" 	ELSE '' end dealFor					");//8
		selQuery.append("	FROM GrpCntCurRecvCntCur a			");
		selQuery.append("	LEFT JOIN GrpCntCurRCntCurICntCur b ON a.groupId = b.groupId");
		selQuery.append("	AND a.sendCountryCode = b.sendCountryCode	");
		selQuery.append("	AND a.sendCurrencyCode = b.sendCurrencyCode	");
		selQuery.append("	AND a.recvCountryCode = b.recvCountryCode	");
		selQuery.append("	AND a.recvCurrencyCode = b.recvCurrencyCode	");
		selQuery.append("	AND b.isActive ='Y'					");
		selQuery.append("	WHERE								");
		selQuery.append("		a.groupId 	= ? 				");
		selQuery.append(" 	AND a.isActive	= 'Y'				");
		selQuery.append("	AND a.sendCountryCode = ?			");
		selQuery.append("	AND a.sendCurrencyCode = ?			");
		selQuery.append("	AND a.recvCountryCode = ?			");
		selQuery.append("	AND a.recvCurrencyCode = ?			");

		params.add((String)formData.get(0));
		paramTypes.add(0);
		params.add((String)formData.get(1));
		paramTypes.add(0);
		params.add((String)formData.get(2));
		paramTypes.add(0);
		params.add((String)formData.get(3));
		paramTypes.add(0);
		params.add((String)formData.get(4));
		paramTypes.add(0);
		
		try 
		{
			result = repository.getRepositoryItems(selQuery, params, paramTypes, (String)formData.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getGroupCorridorDtl", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, (String)formData.get(0));
		}
		
		return result;
	}

	public ArrayList getTenorType(ArrayList rateData)
	{
		ArrayList result 				= new ArrayList();;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQuery 			= new StringBuffer();
		
		selQuery.append(" SELECT 							");
		selQuery.append("	a.groupId,						");//0
		selQuery.append("	a.rateCode,						");//1
		selQuery.append("	a.credenceRateCode,				");//2
		selQuery.append("	a.transactionTypeCode			");//3
		selQuery.append(" FROM CurrencyRateCode a			");
		selQuery.append(" WHERE								");
		selQuery.append("		CAST(GETDATE() AS TIME) BETWEEN CAST(a.startTime AS TIME) AND CAST(a.endtime AS TIME) ");
		selQuery.append("	AND a.recvCurrencyCode = ?		");
		selQuery.append("	AND a.sendCurrencyCode = ?		");
		selQuery.append("	AND a.groupId = ?				");
		selQuery.append(" 	AND a.isActive	= 'Y'			");
		selQuery.append(" 	AND a.recordStatus	= 'A'		");
		selQuery.append(" 	ORDER BY a.startTime			");

		params.add((String)rateData.get(2));
		paramTypes.add(0);
		params.add((String)rateData.get(1));
		paramTypes.add(0);
		params.add((String)rateData.get(0));
		paramTypes.add(0);
		
		try 
		{
			result = repository.getRepositoryItems(selQuery, params, paramTypes, (String)rateData.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getGroupCorridorDtl", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, (String)rateData.get(0));
		}
		
		return result;
	}
	
	public ArrayList getWeightBasedRate(ArrayList agencyData)
	{
		ArrayList result 				= new ArrayList();;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQuery 			= new StringBuffer();
		
		try 
		{
			selQuery.append(" SELECT 						");
			selQuery.append("	a.weightedBaseRate_S_I,		");//0
			selQuery.append("	a.weightedBaseRate_I_R		");//1
			selQuery.append(" FROM lotPosition a			");
			selQuery.append(" WHERE							");
			selQuery.append("	 a.groupId = ?				");
			selQuery.append(" AND a.agencyId = ?			");
			
			params.add((String)agencyData.get(0));
			paramTypes.add(0);
			params.add((String)agencyData.get(1));
			paramTypes.add(0);
			
			result = repository.getRepositoryItems(selQuery, params, paramTypes, (String)agencyData.get(0));
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getWeightBasedRate", "DealBooking.java", "DealBooking", t, Logger.CRITICAL, (String)agencyData.get(0));
		}
		
		return result;
	}
	
	public ArrayList getGroupCorridorRateDtl(String groupId) 
	{
		ArrayList result 				= new ArrayList();;
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer selQuery 			= new StringBuffer();
		
		selQuery.append("SELECT 								");
		selQuery.append("	a.groupId,							");//0
		selQuery.append("	a.sendCountryCode,					");//1
		selQuery.append("	a.sendCurrencyCode,					");//2
		selQuery.append("	a.recvCountryCode,					");//3
		selQuery.append("	a.recvCurrencyCode,					");//4
		selQuery.append("	CASE WHEN b.intCountryCode != '' THEN 'Y' ELSE 'N' END interimFlag,");//5
		selQuery.append("	b.intCountryCode,					 ");//6
		selQuery.append("	b.intCurrencyCode, 					");//7
		selQuery.append("	CASE WHEN b.intCountryCode != ''	");
		if("ORACLE".equals(SQLRepository.getDatabaseType(groupId)) || "POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			selQuery.append("	THEN (b.sendCountryCode || '-' || b.sendCurrencyCode || '-' || b.intCountryCode || '-' || b.intCurrencyCode || '-S'|| ");
			selQuery.append("	'~' || b.intCountryCode || '-' || b.intCurrencyCode || '-' || b.recvCountryCode || '-' || b.recvCurrencyCode || '-I')");
		} else {
			selQuery.append("	THEN (b.sendCountryCode+'-'+b.sendCurrencyCode+'-'+b.intCountryCode+'-'+b.intCurrencyCode+'-S'+");
			selQuery.append("	'~'+b.intCountryCode+'-'+b.intCurrencyCode+'-'+b.recvCountryCode+'-'+b.recvCurrencyCode+'-I')");
		}
		selQuery.append(" 	ELSE '' end dealFor	,				");//8
		selQuery.append(" 	c.conversionRate_S,					");//9
		selQuery.append(" 	c.conversionRate_I					");//10
		selQuery.append("	FROM GrpCntCurRecvCntCur a			");
		
		if ("POSTGRE".equals(SQLRepository.getDatabaseType(groupId))) {
			selQuery.append("	LEFT JOIN (SELECT groupId,conversionRate_S,conversionRate_I from CredenceRateTracker where groupId = ? order by createdDate desc LIMIT 1) c on a.groupId = c.groupId	");
		} else {
		    selQuery.append("	LEFT JOIN (SELECT TOP 1 groupId,conversionRate_S,conversionRate_I from CredenceRateTracker where groupId = ? order by createdDate desc) c on a.groupId = c.groupId	");
		}

		selQuery.append("	LEFT JOIN GrpCntCurRCntCurICntCur b ON a.groupId = b.groupId");
		selQuery.append("	AND a.sendCountryCode = b.sendCountryCode	");
		selQuery.append("	AND a.sendCurrencyCode = b.sendCurrencyCode	");
		selQuery.append("	AND a.recvCountryCode = b.recvCountryCode	");
		selQuery.append("	AND a.recvCurrencyCode = b.recvCurrencyCode	");
		selQuery.append("	AND b.isActive ='Y'					");
		selQuery.append("	WHERE								");
		selQuery.append("		a.groupId 	= ? 				");
		selQuery.append(" 	AND a.isActive	= 'Y'				");

		params.add(groupId);
		paramTypes.add(0);
		params.add(groupId);
		paramTypes.add(0);

		try 
		{
			result = repository.getRepositoryItems(selQuery, params, paramTypes,groupId);
		}
		catch (Throwable t) 
		{
			Logger.log("Error in getGroupCorridorRateDtl", "DealBooking.java", "DealBooking", t, Logger.CRITICAL);
		}
		
		return result;
	}	
}
