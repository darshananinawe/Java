package com.api.remitGuru.component.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import com.api.remitGuru.web.controller.DealBookingController;
import com.api.remitGuru.web.controller.SQLRepositoryController;

public class DealBookingUtil 
{
	
	SQLRepositoryController repository;
	
	public DealBookingUtil() {
		repository = new SQLRepositoryController();
	}
	
	private String groupId;
	private String agencyId;
	private String branchId;
	private String agentId;
	private String updatedBy;
	private String updatedByUlid;
	
	private String sendCountryCode;
	private String sendCurrencyCode;
	private String interimCountryCode;
	private String interimCurrencyCode;
	private String recvCountryCode;
	private String recvCurrencyCode;
	
	private String txnType;
	private String claimType;
	private String remarks;
	
	private String sendAmount;
	private String intAmount;
	private String credenceRate_S;
	private String credenceRate_I;
	private String sendInterimCreditFlag;
	private String interimFlag;
	private String noopDay;
	
	private String uniqueRefNo;
	private String credDealId;
	private String trans_noDealId;
	
	public boolean bookDeal()
	{
		boolean flag = false;
		String procStatus = "", procError = "", nextLotAmt_s = "", nextLotAmt_i = "";
		boolean nextLot_S_Flag = false, nextLot_I_Flag = false;
		ArrayList<String> procResultData = new ArrayList<String>();
		ArrayList<String> bookingData = new ArrayList<String>();
		try
		{
			bookingData.add(groupId);//groupId
			bookingData.add(agencyId);//agencyId
			bookingData.add(branchId);//p_branchId
			bookingData.add(agentId);//p_agentId
			
			bookingData.add(sendCountryCode);//p_sendCntCode
			bookingData.add(sendCurrencyCode);//p_sendCurCode
			bookingData.add(recvCountryCode);//p_recvCntCode
			bookingData.add(recvCurrencyCode);//p_recvCurCode
			bookingData.add(interimCountryCode);//p_intCntCode
			bookingData.add(interimCurrencyCode);//p_intCurCode
			
			bookingData.add(txnType);//p_txnType
			bookingData.add(uniqueRefNo);//p_uniqueRefno
			bookingData.add(credDealId);//p_credDealId
			bookingData.add(claimType);//p_claimType
			bookingData.add(remarks);//p_remarks
			bookingData.add(updatedBy);//p_updatedBy
			bookingData.add(updatedByUlid);//p_updBy_Ulid
			bookingData.add(sendAmount);//p_sendAmount
			
			bookingData.add(credenceRate_S);//p_credenceRate_S
			bookingData.add(credenceRate_I);//p_credenceRate_I
			
			bookingData.add(sendInterimCreditFlag);//p_sendInterimCreditFlag
			bookingData.add(noopDay);//p_noopDay
			bookingData.add(intAmount);//intAmount
			bookingData.add("");//p_sendInterimCreditFlag
			bookingData.add("");//stmtId pass value in case of reverse entry
			
			Logger.log("Before deal booking procedure call :"+bookingData+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
			procResultData = repository.checkAndUpdateBalance(bookingData, groupId);
			
			if(null != procResultData && procResultData.size() >0)
			{
				procStatus = procResultData.get(0);
				procError = procResultData.get(1);
				
				nextLotAmt_s = procResultData.get(6) == null ? "0" : procResultData.get(6);
				nextLotAmt_i = procResultData.get(11) == null ? "0" : procResultData.get(11);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateLotPosition", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, groupId);
			flag = false;
		}
		
		Logger.log("Result of deal booking procedure :"+procResultData+": for bookingData :"+bookingData+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
		
		
		if("S".equals(procStatus))
		{
			flag = true;
			
			/*
			//check next lotAmt value 
			//--> if lotAmt value > 0 then book deal else return success
			float nextLotAmt_SVal = -1, nextLotAmt_IVal = -1;
			try
			{
				nextLotAmt_SVal = Float.parseFloat(nextLotAmt_s);
				nextLotAmt_IVal = Float.parseFloat(nextLotAmt_i);
			}
			catch(Throwable t)
			{
				Logger.log("Error while converting Next lot Amount val", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, groupId);
			}
			
			if(nextLotAmt_SVal > 0)
			{
				try
				{
					nextLot_S_Flag = bookCredenceDeal(nextLotAmt_s, "S");
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling bookCredenceDeal sending corridor", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				nextLot_S_Flag = true;
			}
			
			if(nextLotAmt_IVal > 0)
			{
				try
				{
					nextLot_I_Flag = bookCredenceDeal(nextLotAmt_i, "I");
				}
				catch(Throwable t)
				{
					Logger.log("Error while calling bookCredenceDeal for interim corridor", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				nextLot_I_Flag = true;
			}
			
			Logger.log("Deal booking status for Sending-Interim nextLotAmt_SVal :"+nextLotAmt_SVal+": and nextLot_S_Flag :"+nextLot_S_Flag+":\n for Interim-Receiving nextLotAmt_IVal :"+nextLotAmt_IVal+": nextLot_I_Flag :"+nextLot_I_Flag+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
			*/
		}
		else
		{
			flag = false;
		}
		
		return flag;
	}
	
	public boolean bookCredenceDeal(String lotAmountVal, String sendIterimCreditFlag)
	{
		boolean flag = false;
		
		boolean dealBookFlag = false;
		
		try
		{
			dealBookFlag = checkDealBookAllowed(groupId, agencyId, sendIterimCreditFlag, noopDay);
		}
		catch(Throwable t)
		{
			Logger.log("Error while converting Next lot Amount val", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, groupId);
		}
		
		Logger.log("dealBookFlag :"+dealBookFlag+": for sendIterimCreditFlag :"+sendIterimCreditFlag+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
		
		if(dealBookFlag)
		{
			String respMsg = "", apiStatus = "";
			HashMap<String,String> respFields = new HashMap<String,String>();
			
			try
			{
				ArrayList dealData = new ArrayList();
				dealData.add(groupId);
				dealData.add(agencyId);
				dealData.add(branchId);
				dealData.add(agentId);
				dealData.add(sendCountryCode);
				dealData.add(sendCurrencyCode);
				dealData.add(recvCountryCode);
				dealData.add(recvCurrencyCode);
				dealData.add(interimCountryCode);
				dealData.add(interimCurrencyCode);
				dealData.add(updatedBy);
				dealData.add(updatedByUlid);
				dealData.add(lotAmountVal); //lotAmount to book
				dealData.add(sendIterimCreditFlag); //sending interim flag
				dealData.add(interimFlag); //interim flag
				
				Integrations intgUtil = new Integrations();
				
				respMsg = intgUtil.credenceDealBookIntegration(dealData, groupId, respFields);
			}
			catch(Throwable t)
			{
				Logger.log("Error while calling credenceDealBookIntegration", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("CredenceDealBookIntegration for sendIterimCreditFlag :"+sendIterimCreditFlag+": respMsg :"+respMsg+": respFields :"+respFields+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
			
			if("S".equals(respMsg))
			{
				String credenceRate = "", strWeightedBaseRate = "", strRefNo = "", strBankName = "", strAccNumber = "", strCorridor = "";
				
				credenceRate 			= respFields.get("rate");
				strWeightedBaseRate		= respFields.get("rate");
				strRefNo				= respFields.get("token_no");
				credDealId 				= respFields.get("request_id");
				trans_noDealId 			= respFields.get("trans_no");
				strCorridor = sendCountryCode+"-"+sendCurrencyCode+"-"+recvCountryCode+"-"+recvCurrencyCode+"-"+"Y-"+interimCountryCode+"-"+interimCurrencyCode;
				
				int insertLotData = -1, insStatementRes = -1;
				
				ArrayList credDealData = new ArrayList();
				credDealData.add(groupId);//0
				credDealData.add(credDealId.trim());//1
				
				if("Y".equals(interimFlag))
				{
					if("S".equals(sendIterimCreditFlag)) 
					{
						credDealData.add(sendCountryCode.trim());//2             	
						credDealData.add(sendCurrencyCode.trim());//3              	
						credDealData.add(interimCountryCode.trim());//4                 	
						credDealData.add(interimCurrencyCode.trim());//5
					}
					else if("I".equals(sendIterimCreditFlag))
					{
						credDealData.add(interimCountryCode.trim());//2             	
						credDealData.add(interimCurrencyCode.trim());//3              	
						credDealData.add(recvCountryCode.trim());//4                 	
						credDealData.add(recvCurrencyCode.trim());//5
					}
				}
				else
				{
					credDealData.add(sendCountryCode.trim());//2             	
					credDealData.add(sendCurrencyCode.trim());//3              	
					credDealData.add(recvCountryCode.trim());//4                 	
					credDealData.add(recvCurrencyCode.trim());//5
				}
				
				credDealData.add("A");//6     	 strReferenceType
				credDealData.add(lotAmountVal);//7       
				credDealData.add(credenceRate);//8                     
				credDealData.add(strWeightedBaseRate);//9                   
				credDealData.add(remarks);//10
				credDealData.add(updatedBy);//11
				credDealData.add(agencyId);//12
				credDealData.add(strRefNo);//13
				credDealData.add(strBankName);//14
				credDealData.add(strAccNumber);//15
				credDealData.add(sendIterimCreditFlag);//16
				credDealData.add(strCorridor);//17
				credDealData.add("U");//18 recordStatus
				credDealData.add("CF");//19 eventType
				credDealData.add(trans_noDealId);//19 trans_noDealId
				
				DealBookingController dealBookingController = new DealBookingController();
				insertLotData = dealBookingController.addLotFunding(credDealData);
				
				Logger.log("In sendIterimCreditFlag :"+sendIterimCreditFlag+": block addLotFunding insertLotData :"+insertLotData+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
				
				if(insertLotData > 0)
				{
					ArrayList recvLotFundData = new ArrayList();
					ArrayList<String> lotFundData = new ArrayList<String>();
					lotFundData.add(groupId);		//0
					lotFundData.add(agencyId);			//1
					lotFundData.add(""+insertLotData);		//2 strLotFundId
					lotFundData.add(respFields.get("request_id"));		//3
					lotFundData.add("U");		//4recordStatus
					lotFundData.add("A");				//5
					lotFundData.add(sendIterimCreditFlag);	//6
					lotFundData.add("Y");		//7 interimFlag
					lotFundData.add(agentId);		//8
					lotFundData.add(updatedByUlid);		//9
					
					if("Y".equals(interimFlag))
					{
						if("S".equals(sendIterimCreditFlag)) 
						{
							lotFundData.add(sendCountryCode.trim());//10             	
							lotFundData.add(sendCurrencyCode.trim());//11              	
							lotFundData.add(interimCountryCode.trim());//12                 	
							lotFundData.add(interimCurrencyCode.trim());//13
						}
						else if("I".equals(sendIterimCreditFlag))
						{
							lotFundData.add(interimCountryCode.trim());//10           	
							lotFundData.add(interimCurrencyCode.trim());//11              	
							lotFundData.add(recvCountryCode.trim());//12            	
							lotFundData.add(recvCurrencyCode.trim());//13
						}
					}
					else
					{
						lotFundData.add(sendCountryCode.trim());//10            	
						lotFundData.add(sendCurrencyCode.trim());//11              	
						lotFundData.add(recvCountryCode.trim());//12               	
						lotFundData.add(recvCurrencyCode.trim());//13
					}
					
					lotFundData.add("A");	//14
					lotFundData.add(lotAmountVal);		//15
					lotFundData.add(credenceRate);		//16
					lotFundData.add(strWeightedBaseRate);	//17
					lotFundData.add("Auto Deal Booked");			//18
					
					lotFundData.add(strCorridor);		//19
					lotFundData.add(sendCountryCode);		//20
					lotFundData.add(sendCurrencyCode);		//21
					lotFundData.add(interimCountryCode);		//22
					lotFundData.add(interimCurrencyCode);		//23
					lotFundData.add(recvCountryCode);		//24
					lotFundData.add(recvCurrencyCode);		//25
					lotFundData.add("CF");		//26
					
					recvLotFundData.add(lotFundData);
					
					Logger.log("In sendIterimCreditFlag :"+sendIterimCreditFlag+": block processAgentLotFunding recvLotFundData :"+recvLotFundData+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
					LinkedHashMap<String,String> lotStatusMap = new LinkedHashMap<String,String>();
					lotStatusMap = dealBookingController.processAgentLotFunding(recvLotFundData);
					Logger.log("In sendIterimCreditFlag :"+sendIterimCreditFlag+": block processAgentLotFunding lotStatusMap :"+lotStatusMap+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
					
					//put log for failed with critical
				}//to-do YB else
				else
				{
					Logger.log("INSERT IN LOTFUNDING FAILED for sendIterimCreditFlag :"+sendIterimCreditFlag+": block addLotFunding insertLotData :"+insertLotData+": credDealBookData :"+respMsg+": respFields :"+respFields+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				Logger.log("credenceDealBookIntegration FAILED for sendIterimCreditFlag :"+sendIterimCreditFlag+": respMsg :"+respMsg+": respFields :"+respFields+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
			}
		}
		else
		{
			Logger.log("Deal Booking for sendIterimCreditFlag :"+sendIterimCreditFlag+": not allowed at :"+new java.util.Date()+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
		}
		
		return flag;
	}
		
	public boolean checkDealBookAllowed(String groupId, String agencyId, String sendIterimCreditFlag, String noopDay)
	{
		boolean flag = false;
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		try
		{
			query.append(" SELECT							");
			query.append("		agencyId,					");//0
			query.append("		noopDay,	        		");//1
			query.append("		dealBookingStartTime_S,		");//2
			query.append("		dealBookingEndTime_S,		");//3
			query.append("		dealBookingStartTime_I,		");//4
			query.append("		dealBookingEndTime_I,		");//5

			query.append("		CASE						");
			query.append("			WHEN  CAST(dealBookingStartTime_S as time) <= CAST(dealBookingEndTime_S as time)		");
			query.append("			then  					");
			query.append("				CASE WHEN convert(varchar,GETDATE(),120) between Convert(varchar,Convert(varchar,GETDATE(),23)+' '+Cast(CAST(dealBookingStartTime_S as time) as varchar) ,120) and Convert(varchar,Convert(varchar,GETDATE(),23)+' '+Cast(CAST(dealBookingEndTime_S as time) as varchar) ,120) then 'Y' else 'N' end		");

			query.append("			WHEN  CAST(dealBookingStartTime_S as time) > CAST(dealBookingEndTime_S as time) AND  CAST(GETDATE() as time) <= cast('12:00' as time)		");
			query.append("			then  					");
			query.append("				CASE WHEN convert(varchar,GETDATE(),120) between Convert(varchar,Convert(varchar,GETDATE()-1,23)+' '+Cast(CAST(dealBookingStartTime_S as time) as varchar) ,120) and Convert(varchar,Convert(varchar,GETDATE(),23)+' '+Cast(CAST(dealBookingEndTime_S as time) as varchar) ,120) then 'Y' else 'N' end		");

			query.append("			WHEN  CAST(dealBookingStartTime_S as time) > CAST(dealBookingEndTime_S as time)	AND  CAST(GETDATE() as time) > cast('12:00' as time)	");
			query.append("			then  					");
			query.append("				CASE WHEN convert(varchar,GETDATE(),120) between Convert(varchar,Convert(varchar,GETDATE(),23)+' '+Cast(CAST(dealBookingStartTime_S as time) as varchar) ,120) and Convert(varchar,Convert(varchar,GETDATE()+1,23)+' '+Cast(CAST(dealBookingEndTime_S as time) as varchar) ,120) then 'Y' else 'N' end	");
			query.append("		END sendFlag,				");//6


			query.append("		CASE						");
			query.append("			WHEN  CAST(dealBookingStartTime_I as time) <= CAST(dealBookingEndTime_I as time) 		");
			query.append("			then  					");
			query.append("				CASE WHEN convert(varchar,GETDATE(),120) between Convert(varchar,Convert(varchar,GETDATE(),23)+' '+Cast(CAST(dealBookingStartTime_I as time) as varchar) ,120) and Convert(varchar,Convert(varchar,GETDATE(),23)+' '+Cast(CAST(dealBookingEndTime_I as time) as varchar) ,120) then 'Y' else 'N' end		");

			query.append("			WHEN  CAST(dealBookingStartTime_I as time) > CAST(dealBookingEndTime_I as time) AND  CAST(GETDATE() as time) <= cast('12:00' as time)  		");
			query.append("			then  					");
			query.append("				CASE WHEN convert(varchar,GETDATE(),120) between Convert(varchar,Convert(varchar,GETDATE()-1,23)+' '+Cast(CAST(dealBookingStartTime_I as time) as varchar) ,120) and Convert(varchar,Convert(varchar,GETDATE(),23)+' '+Cast(CAST(dealBookingEndTime_I as time) as varchar) ,120) then 'Y' else 'N' end		");

			query.append("			WHEN  CAST(dealBookingStartTime_I as time) > CAST(dealBookingEndTime_I as time) AND  CAST(GETDATE() as time) > cast('12:00' as time)  		");
			query.append("			then  					");
			query.append("				CASE WHEN convert(varchar,GETDATE(),120) between Convert(varchar,Convert(varchar,GETDATE(),23)+' '+Cast(CAST(dealBookingStartTime_I as time) as varchar) ,120) and Convert(varchar,Convert(varchar,GETDATE()+1,23)+' '+Cast(CAST(dealBookingEndTime_I as time) as varchar) ,120) then 'Y' else 'N' end		");
			query.append("		END interimFlag				");//7

			query.append(" FROM									");
			query.append("		DealConfigMaster		 	    ");
			query.append(" WHERE								");
			query.append("		groupId = ?		   				");
			query.append(" AND	agencyId = ?		   			");
			query.append(" AND	noopDay = ?		   				");
			query.append(" AND  recordStatus = 'A'		   		");
			query.append(" ORDER BY createdDate DESC 			");
		
			params.add(groupId);
			paramTypes.add(0);
			params.add(agencyId);
			paramTypes.add(0);
			params.add(noopDay);
			paramTypes.add(0);

			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserDetailsFromMobileNoOrEMailId()", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}		
		
		if(result != null && result.size() >0 )
		{
			String[] dealFlagDetails = (String[])result.get(0);
			String sendFlag = "", interimFlag = "";
			
			sendFlag 	= dealFlagDetails[6] == null ? "" : dealFlagDetails[6];
			interimFlag = dealFlagDetails[7] == null ? "" : dealFlagDetails[7];
			
			Logger.log("Inside checkDealBookAllowed for sendIterimCreditFlag :"+sendIterimCreditFlag+": sendFlag :"+sendFlag+": interimFlag :"+interimFlag+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
			
			if("S".equals(sendIterimCreditFlag)) {
				if("Y".equals(sendFlag))
					flag = true;
			} else if("I".equals(sendIterimCreditFlag)) {
				if("Y".equals(interimFlag))
					flag = true;
			}
		}
		
		return flag;
	}
	
	public void checkAndBookDeal(ArrayList dealData, String groupId) 
	{
		boolean flag = false;
		try
		{
			String agencyId = "", branchId = "", agentId = "", noopDay = "";
			agencyId = EnvProperties.getPropertyValue("AGENCYID_"+groupId) == null ? "" : EnvProperties.getPropertyValue("AGENCYID_"+groupId);
			branchId = EnvProperties.getPropertyValue("BRANCHID_"+groupId) == null ? "" : EnvProperties.getPropertyValue("BRANCHID_"+groupId);
			agentId  = EnvProperties.getPropertyValue("AGENTID_"+groupId) == null ? "" : EnvProperties.getPropertyValue("AGENTID_"+groupId);
			
			if(!"".equals(agencyId))
			{
				//need to copy logic from dealBookingTest.jsp admin folder
				com.api.remitGuru.component.util.RGUtil rg = new com.api.remitGuru.component.util.RGUtil();
				noopDay = rg.getCurrentDayType((String)dealData.get(2), (String)dealData.get(4), groupId);
				
				String dealBookingFlag_S = "", dealBookingFlag_I = "", dealBookingFlag = "";
				dealBookingFlag_S = (String)dealData.get(7);
				dealBookingFlag_I = (String)dealData.get(8);
				dealBookingFlag = (String)dealData.get(9);
				
				ArrayList resultData = new ArrayList();
				try
				{
					ArrayList formData = new ArrayList();
					formData.add(groupId);
					formData.add(agencyId);
					formData.add(noopDay);
					
					resultData = getThressholdAndNextLotAmt(formData);
				}
				catch(Throwable t)
				{
					Logger.log("Error in checkAndBookDeal", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, groupId);
				}
				
				if(null != resultData && resultData.size()>0)
				{
					for(int i=0; i<resultData.size(); i++)
					{
						String temp[] = (String[])resultData.get(i);
						String sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", interimCountryCode = "", interimCurrencyCode = "";
						String threshold_limit_exceed_S_I = "", noopThreshold_limit_exceed_S = "", p_next_lotAmt_S_I = "";
						String threshold_limit_exceed_I_R = "", noopThreshold_limit_exceed_I = "", next_lotAmt_I_R = "";
						boolean dealBookSFlag = false, dealBookIFlag = false;
						
						sendCountryCode = temp[6] == null ? "" : temp[6];
						sendCurrencyCode = temp[7] == null ? "" : temp[7];
						recvCountryCode = temp[8] == null ? "" : temp[8];
						recvCurrencyCode = temp[9] == null ? "" : temp[9];
						interimCountryCode = temp[10] == null ? "" : temp[10];
						interimCurrencyCode = temp[11] == null ? "" : temp[11];
						
						threshold_limit_exceed_S_I = temp[0] == null ? "" : temp[0];
						noopThreshold_limit_exceed_S = temp[1] == null ? "" : temp[1];
						p_next_lotAmt_S_I = temp[2] == null ? "" : temp[2];
						
						threshold_limit_exceed_I_R = temp[3] == null ? "" : temp[3];
						noopThreshold_limit_exceed_I = temp[4] == null ? "" : temp[4];
						next_lotAmt_I_R = temp[5] == null ? "" : temp[5];
						
						float nextLotAmt_SVal = -1, nextLotAmt_IVal = -1;
						try
						{
							nextLotAmt_SVal = Float.parseFloat(p_next_lotAmt_S_I);
							nextLotAmt_IVal = Float.parseFloat(next_lotAmt_I_R);
						}
						catch(Throwable t)
						{
							Logger.log("Error while converting Next lot Amount val", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, groupId);
						}
						
						Logger.log("Sending Deal book data threshold_limit_exceed_S_I :"+threshold_limit_exceed_S_I+": noopThreshold_limit_exceed_S :"+noopThreshold_limit_exceed_S+
								": p_next_lotAmt_S_I :"+p_next_lotAmt_S_I+": nextLotAmt_SVal :"+nextLotAmt_SVal+
								": dealBookingFlag_S :"+dealBookingFlag_S+": dealBookingFlag_I :"+dealBookingFlag_I+": dealBookingFlag :"+dealBookingFlag+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
						
						this.groupId = groupId;
						this.agencyId = agencyId;
						this.branchId = branchId;
						this.agentId = agentId;
						this.sendCountryCode = sendCountryCode;
						this.sendCurrencyCode = sendCurrencyCode;
						this.recvCountryCode = recvCountryCode;
						this.recvCurrencyCode = recvCurrencyCode;
						this.interimCountryCode = interimCountryCode;
						this.interimCurrencyCode = interimCurrencyCode;
						this.updatedBy = "-7";
						this.updatedByUlid = "-33";
						this.interimFlag = "Y"; ///need to set it via query
						this.noopDay = noopDay;
						
						if("Y".equals(threshold_limit_exceed_S_I) && nextLotAmt_SVal > 0)
						{						
							try
							{
								if("Y".equals(interimFlag) && "Y".equals(dealBookingFlag_S))
									dealBookSFlag = bookCredenceDeal(p_next_lotAmt_S_I, "S");
								if("N".equals(interimFlag) && "Y".equals(dealBookingFlag))
									dealBookSFlag = bookCredenceDeal(p_next_lotAmt_S_I, "S");
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling bookCredenceDeal sending corridor", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, groupId);
							}
						}
						
						Logger.log("Interim Deal book data threshold_limit_exceed_I_R :"+threshold_limit_exceed_I_R+": noopThreshold_limit_exceed_I :"+noopThreshold_limit_exceed_I+
								": next_lotAmt_I_R :"+next_lotAmt_I_R+": nextLotAmt_IVal :"+nextLotAmt_IVal, "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
						if("Y".equals(threshold_limit_exceed_I_R) && nextLotAmt_IVal > 0)
						{
							try
							{
								if("Y".equals(dealBookingFlag_I))
									dealBookIFlag = bookCredenceDeal(next_lotAmt_I_R, "I");
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling bookCredenceDeal interim corridor", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, groupId);
							}
						}
						
						Logger.log("Sending Deal book flag :"+dealBookSFlag+": Interim deal booking flag :"+dealBookIFlag+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, groupId);
					}
				}
				else
				{
					Logger.log("No lotFunding set for groupId :"+groupId+": agencyId :"+agencyId+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				//Logger.log("AgencyId not found for groupId :"+groupId+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.CRITICAL, groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkAndBookDeal", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, groupId);
		}
	}
	
	public String RFXCancelDeal(ArrayList dealData) 
	{
		String groupId	= (String)dealData.get(0) == null ? "" : (String)dealData.get(0);
		String userId	= (String)dealData.get(1) == null ? "" : (String)dealData.get(1);
		String rgtn		= (String)dealData.get(2) == null ? "" : (String)dealData.get(2);
		String dealId	= (String)dealData.get(3) == null ? "" : (String)dealData.get(3);
		String loginId	= (String)dealData.get(4) == null ? "" : (String)dealData.get(4);
		String msg = "";
				
		RationalFX rationalFX = new RationalFX();
		String rationalFXResponse = "", requestType = "CANCEL_DEAL", api_key = "", url = "";

		url		= EnvProperties.getPropertyValue("RFX_URL_XR") == null ? "" : EnvProperties.getPropertyValue("RFX_URL_XR")+"api/2.0/deal/"+dealId+"/cancel";
		api_key = EnvProperties.getPropertyValue("RFX_API_KEY_XR") == null ? "" : EnvProperties.getPropertyValue("RFX_API_KEY_XR");

		try
		{
			rationalFXResponse = rationalFX.getRXMRFXCancelDeal(api_key, url, groupId);
		}
		catch(Exception e)
		{
			Logger.log("Error in getRXMRFXCancelDeal : ", "DealBookingUtil.java", "DealBookingUtil", e, Logger.CRITICAL);
		}

		Logger.log("\n rgtn : " + rgtn + "\n\n CANCEL DEAL dealId : " + dealId + "\n\n CANCEL DEAL RationalFXResponse : " + rationalFXResponse, "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO);

		if(rationalFXResponse != null && !rationalFXResponse.equals(""))
		{
			String success = "false", message = "", responseID = "", resStatus = "", errorCode = "", error = "";

			com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();

			if(rationalFXResponse.contains("success"))
			{
				try 
				{
					ArrayList ReqData = new ArrayList();
					ReqData.add(rationalFXResponse);
					Map responseHm = trjsonp.readJSONRequestData(ReqData);	

					success		= (String)responseHm.get("success");
					message		= (String)responseHm.get("message");
					resStatus	= (String)responseHm.get("status");
					errorCode	= (String)responseHm.get("errorCode");
					error		= (String)responseHm.get("error");

					if(resStatus.contains("200"))
					{
						resStatus = "CANCEL DEAL Success";
					}
					else if(resStatus.contains("403"))
					{
						resStatus = "CANCEL DEAL Fail";
						
						Logger.log("\n rgtn : " + rgtn + "  CANCEL DEAL API FAIL 403 ", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO);
					}
					else
					{
						Logger.log("\n rgtn : " + rgtn + "  CANCEL DEAL API FAIL 400 ","DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO);
					}
					
					msg = msg + rgtn + "~" + resStatus + "|";
				}	
				catch(Exception e)
				{
					Logger.log("\n rgtn : " + rgtn + "\n Error in parsing RationalFX Response :: ", "DealBookingUtil.java", "DealBookingUtil", e, Logger.CRITICAL);
				}
			}
			else if(rationalFXResponse.contains("Error:2002") || rationalFXResponse.contains("Error:2001"))
			{
				try
				{
					if(rationalFXResponse.contains("Error:2002"))
						msg = msg + "Error While Calling RationalFXResponse CANCEL DEAL REST Service|";
					if(rationalFXResponse.contains("Error:2001"))
						msg = msg + "Error While Reading Command Line Arguments|";
				}
				catch(Exception e)
				{
					Logger.log("\n rgtn : " + rgtn + "Error In Responce : ", "DealBookingUtil.java", "DealBookingUtil", e, Logger.CRITICAL);
				}
			}
			else
			{
				try
				{
					msg = msg + rationalFXResponse + "|";
				}
				catch(Exception e)
				{
					Logger.log("\n rgtn : " + rgtn + " Error In Responce : ", "DealBookingUtil.java", "DealBookingUtil", e, Logger.CRITICAL);
				}
			}

			ArrayList RFXList = new ArrayList();

			RFXList.add(groupId);				//0
			RFXList.add(userId);				//1
			RFXList.add(loginId);				//2
			RFXList.add(requestType);			//3
			RFXList.add(dealId);				//4
			RFXList.add(rationalFXResponse);	//5
			RFXList.add(success);				//6
			RFXList.add(message);				//7
			RFXList.add(responseID);			//8
			RFXList.add(resStatus);				//9
			RFXList.add(errorCode);				//10
			RFXList.add(error);					//11
			RFXList.add(rgtn);					//12

			int RFXListInsertId	= -1;

			try
			{
				RFXListInsertId = insertRationalFXData(RFXList);
			}
			catch(Throwable t)
			{
				Logger.log(" rgtn : " + rgtn + "   Error in calling CANCEL DEAL insertRationalFXData : ", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL);
			}

			if(RFXListInsertId != -1 )
			{
				Logger.log("\n rgtn : " + rgtn + "  CANCEL DEAL Record inserted Successfully ","DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO);
			}
			else
			{
				Logger.log("\n rgtn : " + rgtn + "  Fail to insert CANCEL DEAL Record ", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO);
			}
		}
		else
		{
			Logger.log("\n INSIDE ELSE rgtn : " + rgtn + "\n\n CANCEL DEAL dealId : " + dealId + "\n\n CANCEL DEAL RationalFXResponse : " + rationalFXResponse, "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO);
		}
		
		return msg;
	}
	
	public int insertRationalFXData(ArrayList RFXList)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry				= new StringBuffer();
		int insertResult				= -1;

		try
		{
			insQry.append(" INSERT INTO TxnRationalFxDtls(	");
			insQry.append("		groupId,	");
			insQry.append("		userId,		");
			insQry.append("		loginId,	");
			insQry.append("		requestType,");
			insQry.append("		request,	");
			insQry.append("		response,	");
			insQry.append("		success,	");
			insQry.append("		message,	");
			insQry.append("		responseID,	");
			insQry.append("		status,		");
			insQry.append("		errorCode,	");
			insQry.append("		error,		");
			insQry.append("		rgtn,		");
			insQry.append("		createdBy,	");
			insQry.append("		createdDate ) VALUES (	");
			insQry.append("		? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , ? , '-7' ,GETDATE()) ");

			params.add((String)RFXList.get(0));
			paramTypes.add(0);
			params.add((String)RFXList.get(1));
			paramTypes.add(0);
			params.add((String)RFXList.get(2));
			paramTypes.add(0);
			params.add((String)RFXList.get(3));
			paramTypes.add(0);
			params.add((String)RFXList.get(4));
			paramTypes.add(0);
			params.add((String)RFXList.get(5));
			paramTypes.add(0);
			params.add((String)RFXList.get(6));
			paramTypes.add(0);
			params.add((String)RFXList.get(7));
			paramTypes.add(0);
			params.add((String)RFXList.get(8));
			paramTypes.add(0);
			params.add((String)RFXList.get(9));
			paramTypes.add(0);
			params.add((String)RFXList.get(10));
			paramTypes.add(0);
			params.add((String)RFXList.get(11));
			paramTypes.add(0);
			params.add((String)RFXList.get(12));
			paramTypes.add(0);
			
			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)RFXList.get(0));
				Logger.log("\n insertRationalFXData Request Type : " +((String)RFXList.get(3)) + "\n params : " + params + "\n insertResult : " + insertResult , "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO);
			}
			catch(Throwable t) 
			{
				Logger.log("Error in insertRationalFXData", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertRationalFXData", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL);
			insertResult = -1;
		}
		finally
		{
			params		= null;
			paramTypes	= null;
			insQry		= null;
		}

		return insertResult;
	}
	
	public ArrayList getThressholdAndNextLotAmt(ArrayList formData)
	{
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();

		query.append(" SELECT 														 ");
		query.append(" CASE WHEN ((ISNULL(available_S_I,0)) < b.fundingThreshhold_S) ");
		query.append("	THEN 'Y' 													 ");
		query.append("		ELSE 													 ");
		query.append(" 'N' 															 ");
		query.append("	END threshold_limit_exceed_S_I,								 ");//0
		query.append("	CASE WHEN ((ISNULL(available_S_I,0)) < b.noopThreshhold_S) 	 ");
		query.append("	THEN 'Y'  													 ");
		query.append("		ELSE 													 ");
		query.append(" 'N' 															 ");
		query.append("	END noopThreshold_limit_exceed_S, 							 ");//1
		query.append("	CASE  														 ");
		query.append(" WHEN (((ISNULL(available_S_I,0)) < b.fundingThreshhold_S) AND ((ISNULL(available_S_I,0)) < 0)) ");
		query.append(" THEN ROUND((b.lotAmount_S + ((ISNULL(available_S_I,0)) * -1)),2)    ");
		query.append(" WHEN (((ISNULL(available_S_I,0)) < b.fundingThreshhold_S) AND ((ISNULL(available_S_I,0)) > 0)) ");
		query.append(" THEN ROUND(b.lotAmount_S,2) 											 ");
		query.append("		ELSE													 ");
		query.append("		ROUND('0',2) 													 ");
		query.append("		END p_next_lotAmt_S_I, 									 ");//2
		query.append(" CASE WHEN ((ISNULL(available_I_R,0)) < b.fundingThreshhold_I) ");
		query.append("			THEN 'Y' 											 ");
		query.append("		ELSE 													 ");
		query.append("			'N' 												 ");
		query.append("		END threshold_limit_exceed_I_R, 						 ");//3
		query.append("	CASE WHEN ((ISNULL(available_I_R,0)) < b.noopThreshhold_I) 	 ");
		query.append("			THEN 'Y' 											 ");
		query.append("		ELSE 													 ");
		query.append("			'N' 												 ");
		query.append("		END noopThreshold_limit_exceed_I, 						 ");//4
		query.append("	CASE  														 ");
		query.append("	WHEN (((ISNULL(available_I_R,0)) < b.fundingThreshhold_I) AND ((ISNULL(available_I_R,0)) < 0)) ");
		query.append("	 THEN ROUND((b.lotAmount_I + ((ISNULL(available_I_R,0)) * -1)),2) 	 ");
		query.append("	WHEN (((ISNULL(available_I_R,0)) < b.fundingThreshhold_I) AND ((ISNULL(available_I_R,0)) > 0)) ");
		query.append("	 THEN ROUND(b.lotAmount_I,2) 										 ");
		query.append("		ELSE 													 ");
		query.append("			ROUND('0',2) 												 ");
		query.append("		END next_lotAmt_I_R, 									 ");//5
		
		query.append("		a.sendCountryCode,										 ");//6
		query.append("		a.sendCurrencyCode,										 ");//7
		query.append("		a.recvCountryCode,										 ");//8
		query.append("		a.recvCurrencyCode,										 ");//9
		query.append("		a.interimCountryCode,									 ");//10
		query.append("		a.interimCurrencyCode,									 ");//11
		
		query.append("		a.available_S_I,									 	");//12
		query.append("		b.fundingThreshhold_S,									");//13
		query.append("		b.lotAmount_S,									 		");//14
		query.append("		b.noopThreshhold_S									 	");//15
		
		query.append("  FROM lotPosition a, DealConfigMaster b 						 ");
		query.append(" WHERE 	    												 ");
		query.append(" 		a.groupId	 		= ? 								 ");
		query.append("	AND a.agencyId 			= ? 								 ");
		query.append("	and b.noopDay 			= ? 							 	 ");
		/*query.append("	AND a.sendCountryCode	= ? 								 ");
		query.append("	AND a.sendCurrencyCode 	= ? 								 ");
		query.append("	AND a.recvCountryCode 	= ? 								 ");
		query.append("	AND a.recvCurrencyCode 	= ?								     ");*/
		query.append("	AND a.groupId 			= b.groupId  		 				 ");
		query.append("	AND a.agencyId 			= b.agencyId  		 				 ");
		query.append("	and a.sendCountryCode	= b.sendCountryCode					 ");
		query.append("	and a.sendCurrencyCode 	= b.sendCurrencyCode 			 	 ");
		query.append("	and a.recvCountryCode	= b.recvCountryCode  				 ");
		query.append("	and a.recvCurrencyCode  = b.recvCurrencyCode 				 ");
		query.append("	and b.isActive 			= 'Y' 							 	 ");
		query.append("	and b.recordStatus 		= 'A' 							 	 ");
		query.append(" ORDER BY b.createdDate DESC 									 ");
		
		
		params.add((String)formData.get(0));//groupId
		paramTypes.add(0);
		params.add((String)formData.get(1));//agencyId
		paramTypes.add(0);
		params.add((String)formData.get(2)); //noopDay
		paramTypes.add(0);
		/*params.add((String)formData.get(3));//sendCountryCode
		paramTypes.add(0);
		params.add((String)formData.get(4)); //sendCurrencyCode
		paramTypes.add(0);
		params.add((String)formData.get(5)); //recvCountryCode
		paramTypes.add(0);
		params.add((String)formData.get(6)); //recvCurrencyCode
		paramTypes.add(0);*/
		
		
		try
		{
			Logger.log("getThressholdAndNextLotAmt query :"+query+": params :"+params+":", "DealBookingUtil.java", "DealBookingUtil", null, Logger.INFO, (String)formData.get(0));
			result = repository.getRepositoryItems(query, params, paramTypes,(String)formData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getThressholdAndNextLotAmt", "DealBookingUtil.java", "DealBookingUtil", t, Logger.CRITICAL, (String)formData.get(0));
		}
		finally
		{
			query = null;
			params = null;
			paramTypes = null;
		}
		return result;
	}
	
	public String getGroupId() {
		return groupId;
	}
	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}
	public String getAgencyId() {
		return agencyId;
	}
	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}
	public String getBranchId() {
		return branchId;
	}
	public void setBranchId(String branchId) {
		this.branchId = branchId;
	}
	public String getAgentId() {
		return agentId;
	}
	public void setAgentId(String agentId) {
		this.agentId = agentId;
	}
	public String getUpdatedBy() {
		return updatedBy;
	}
	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}
	public String getUpdatedByUlid() {
		return updatedByUlid;
	}
	public void setUpdatedByUlid(String updatedByUlid) {
		this.updatedByUlid = updatedByUlid;
	}
	public String getSendCountryCode() {
		return sendCountryCode;
	}
	public void setSendCountryCode(String sendCountryCode) {
		this.sendCountryCode = sendCountryCode;
	}
	public String getSendCurrencyCode() {
		return sendCurrencyCode;
	}
	public void setSendCurrencyCode(String sendCurrencyCode) {
		this.sendCurrencyCode = sendCurrencyCode;
	}
	public String getInterimCountryCode() {
		return interimCountryCode;
	}
	public void setInterimCountryCode(String interimCountryCode) {
		this.interimCountryCode = interimCountryCode;
	}
	public String getInterimCurrencyCode() {
		return interimCurrencyCode;
	}
	public void setInterimCurrencyCode(String interimCurrencyCode) {
		this.interimCurrencyCode = interimCurrencyCode;
	}
	public String getRecvCountryCode() {
		return recvCountryCode;
	}
	public void setRecvCountryCode(String recvCountryCode) {
		this.recvCountryCode = recvCountryCode;
	}
	public String getRecvCurrencyCode() {
		return recvCurrencyCode;
	}
	public void setRecvCurrencyCode(String recvCurrencyCode) {
		this.recvCurrencyCode = recvCurrencyCode;
	}
	public String getTxnType() {
		return txnType;
	}
	public void setTxnType(String txnType) {
		this.txnType = txnType;
	}
	public String getClaimType() {
		return claimType;
	}
	public void setClaimType(String claimType) {
		this.claimType = claimType;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public String getSendAmount() {
		return sendAmount;
	}
	public void setSendAmount(String sendAmount) {
		this.sendAmount = sendAmount;
	}
	public String getCredenceRate_S() {
		return credenceRate_S;
	}
	public void setCredenceRate_S(String credenceRate_S) {
		this.credenceRate_S = credenceRate_S;
	}
	public String getCredenceRate_I() {
		return credenceRate_I;
	}
	public void setCredenceRate_I(String credenceRate_I) {
		this.credenceRate_I = credenceRate_I;
	}
	public String getSendInterimCreditFlag() {
		return sendInterimCreditFlag;
	}
	public void setSendInterimCreditFlag(String sendInterimCreditFlag) {
		this.sendInterimCreditFlag = sendInterimCreditFlag;
	}
	public String getNoopDay() {
		return noopDay;
	}
	public void setNoopDay(String noopDay) {
		this.noopDay = noopDay;
	}
	public String getUniqueRefNo() {
		return uniqueRefNo;
	}
	public void setUniqueRefNo(String uniqueRefNo) {
		this.uniqueRefNo = uniqueRefNo;
	}
	public String getCredDealId() {
		return credDealId;
	}
	public void setCredDealId(String credDealId) {
		this.credDealId = credDealId;
	}
	
	public String getIntAmount() {
		return intAmount;
	}

	public void setIntAmount(String intAmount) {
		this.intAmount = intAmount;
	}
	
	public String getInterimFlag() {
		return interimFlag;
	}

	public void setInterimFlag(String interimFlag) {
		this.interimFlag = interimFlag;
	}

	@Override
	public String toString() {
		return "DealBookingUtil [repository=" + repository + ", groupId=" + groupId + ", agencyId=" + agencyId
				+ ", branchId=" + branchId + ", agentId=" + agentId + ", updatedBy=" + updatedBy + ", updatedByUlid="
				+ updatedByUlid + ", sendCountryCode=" + sendCountryCode + ", sendCurrencyCode=" + sendCurrencyCode
				+ ", interimCountryCode=" + interimCountryCode + ", interimCurrencyCode=" + interimCurrencyCode
				+ ", recvCountryCode=" + recvCountryCode + ", recvCurrencyCode=" + recvCurrencyCode + ", txnType="
				+ txnType + ", claimType=" + claimType + ", remarks=" + remarks + ", sendAmount=" + sendAmount
				+ ", intAmount=" + intAmount + ", credenceRate_S=" + credenceRate_S + ", credenceRate_I="
				+ credenceRate_I + ", sendInterimCreditFlag=" + sendInterimCreditFlag + ", interimFlag=" + interimFlag
				+ ", noopDay=" + noopDay + ", uniqueRefNo=" + uniqueRefNo + ", credDealId=" + credDealId + "]";
	}

}
