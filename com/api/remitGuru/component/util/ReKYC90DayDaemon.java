package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCustomerRiskLimitController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.webapi.service.User;

public class ReKYC90DayDaemon {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public void callDaemon(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "REKYC_90DAY");
		}
		catch(Exception e)
		{
			Logger.log("REKYC_90DAY >> Exception in checking Daemon Status groupId : "+groupId, "ReKYC90DayDaemon.java", "ReKYC90DayDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("REKYC_90DAY Daemon >> Status " + daemonStatus + "Daemon Active " + daemonIsActive, "ReKYC90DayDaemon.java", "ReKYC90DayDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList userData = new ArrayList();
			
			try
			{
				userData  = getKYCPendingList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getKYCPendingList()  ", "ReKYC90DayDaemon.java","ReKYC90DayDaemon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log("getKYCPendingList userData size : "+userData.size() +" for groupid :"+ groupId, "ReKYC90DayDaemon.java","ReKYC90DayDaemon", null, Logger.INFO, groupId);
			
			if(userData != null && userData.size() > 0)
			{	
				GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
				
				try
				{
					for(int i=0; i<userData.size(); i++)
					{
						String [] temp2	= (String [])userData.get(i);
						
						String userId 	 = temp2[0] == null ? "" : temp2[0];
						
						int count = 0;
						
						try
						{
							count = getExperianUserCount(groupId, userId);
						} 
						catch (Throwable t) 
						{
							Logger.log("Error in getExperianUserCount", "ReKYC90DayDaemon.java","ReKYC90DayDaemon", t, Logger.CRITICAL, groupId);
						}
						
						if(count == 1)
						{
							RGUserController usrCntrl = new RGUserController();
							ArrayList<String[]> result = new ArrayList<String[]>();
							try
							{
								result  = usrCntrl.getSenderDetails(groupId, "", userId);
							}
							catch(Throwable t)
							{	
								Logger.log( "4003 Error in getSenderDetails()  ", "ReKYC90DayDaemon.java","ReKYC90DayDaemon", t, Logger.CRITICAL, groupId);
							}
							
							String address1 = "";
							
							if(result != null && result.size() > 0)
							{	
								String [] temp	= (String [])result.get(0);	
								
								address1 = (temp[8] == null ? "" : temp[8]);
								ArrayList<String> response1 = new ArrayList<String>();
								
								Integrations integrations = new Integrations();
								String reqType = "90_DAY_SCHEDULAR";
										
								response1 = integrations.ExperianIntegration2(groupId,userId,result,reqType);
							
								String experianReferencNo = "", authenticationDecision = "", authenticationIndex = "", hrpCount = "", pepSanctionCount = "", description = "", code ="", pepStatus = "";
								String nextAction	= "";
								String experianStatus= "";
								String msg			= "";
								String verificationStatus = "PENDING";
								boolean callFerco = false; 
								
								if(response1 != null && response1.size() > 0)
								{
									experianReferencNo = (String)response1.get(1);
									authenticationDecision = (String)response1.get(2);
									hrpCount = (String)response1.get(3);
									pepSanctionCount = (String)response1.get(4);
									authenticationIndex = (String)response1.get(5);
									description = (String)response1.get(6);
									code = (String)response1.get(7);
									
									Logger.log( "response1 : " + response1  + " experianReferencNo : " + experianReferencNo + " authenticationDecision : " + authenticationDecision + " hrpCount : " + hrpCount + " pepSanctionCount : " + pepSanctionCount + " authenticationIndex : " + authenticationIndex + " description : " + description + " Code : " + code, "ReKYC90DayDaemon.java","ReKYC90DayDaemon",null , Logger.INFO, groupId);
	
									if(authenticationDecision.equalsIgnoreCase("Authenticated") && Integer.parseInt("" + authenticationIndex) >= 40 && Integer.parseInt("" +hrpCount) == 0 && Integer.parseInt("" +pepSanctionCount) > 0)
									{
										experianStatus = "PEP";
										nextAction = "NSTP";
										pepStatus = "U";
										msg = "Experian Validation Success but PEP Found";
										verificationStatus = "PEP";
										callFerco = false;
									}
									else if(authenticationDecision.equalsIgnoreCase("Authenticated") && Integer.parseInt("" + authenticationIndex) >= 40 && Integer.parseInt("" +hrpCount) == 0)
									{
										experianStatus = "Authenticated";
										nextAction = "KYC completed";
										msg = "Experian Validation Success";
										verificationStatus = "PENDING";
										callFerco = true;
										
										EventHandler eh = new EventHandler();
										eh.setGroupId(groupId);
										eh.setUserId(userId);
										eh.setEventName("JUMIO_KYC_SUCCESS_SMS");					
										eh.raiseEvent();		
							
										eh.setEventName("JUMIO_KYC_SUCCESS_MAIL");
										eh.raiseEvent();
									}
									else if(authenticationDecision.equalsIgnoreCase("Authenticated") && Integer.parseInt("" + authenticationIndex) >= 40 && Integer.parseInt("" +hrpCount) > 0)
									{
										experianStatus = "Refer";
										nextAction = "Jumio";
										msg = "Experian Verification Partially Success";
										verificationStatus = "PENDING";
										callFerco = false;
									}
									else if(authenticationDecision.equalsIgnoreCase("Refer") && Integer.parseInt("" +hrpCount) > 0)
									{
										experianStatus = "Refer";
										nextAction = "Jumio";
										msg = "Experian Verification Partially Success";
										verificationStatus = "PENDING";
										callFerco = false;
									}
									else if (authenticationDecision.equalsIgnoreCase("Not Authenticated") && Integer.parseInt("" +hrpCount) > 0)
									{
										experianStatus = "Fail";
										nextAction = "Jumio";
										msg = "Experian Verification Fail";
										verificationStatus = "PENDING";
										callFerco = false;
									}
									else
									{
										experianStatus = "Fail";
										nextAction = "Jumio";
										msg = "Experian Verification Fail";
										verificationStatus = "PENDING";
										callFerco = false;
									}
									
								}
								else
								{
									experianStatus = "Fail";
									nextAction = "Jumio";
									msg = "Experian Verification Fail";
									verificationStatus = "PENDING";
									callFerco = false;
								}
					
								//Update ExperianStatus in Sender KYC Details		
								int updateResult = -1;
								ArrayList<String> experianDataList = new ArrayList<String>();		
								
								experianDataList.add(groupId);//0 strGroupId	
								experianDataList.add(userId);
								experianDataList.add(experianStatus);
								experianDataList.add(nextAction);	
								experianDataList.add(msg);
								experianDataList.add(experianReferencNo);
								experianDataList.add(authenticationDecision);
								experianDataList.add(hrpCount);
								experianDataList.add(pepSanctionCount);
								experianDataList.add(pepStatus);
								experianDataList.add(authenticationIndex);
								
								try
								{
									updateResult = grpCustRiskLimitCtrl.updateExperianResponse(experianDataList);
								}
								catch(Throwable t)
								{
									Logger.log("Error in calling updateExperianResponse()", "ReKYC90DayDaemon.java","ReKYC90DayDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("updateResult: "+updateResult+"verificationStatus: "+verificationStatus+ " ferco call :"+callFerco, "ReKYC90DayDaemon.java","ReKYC90DayDaemon", null, Logger.INFO, groupId);
	
								if("Fail".equals(experianStatus))
								{
									EventHandler eh = new EventHandler();
									eh.setGroupId(groupId);
									eh.setUserId(userId);
									eh.setEventName("KYC_PENDING_SMS");					
									eh.raiseEvent();		
						
									eh.setEventName("KYC_PENDING_MAIL");
									eh.raiseEvent();
								}
								
								// call fircotrustIntegration
								
								if(callFerco)
								{	
									User user = new User();
									
									String fercoStatus = "";
									try
									{
										fercoStatus = user.callFircoTrustIntegration(groupId,userId);
									}
									catch(Throwable t)
									{
										Logger.log("Error in calling updateExperianResponse()", "ReKYC90DayDaemon.java","ReKYC90DayDaemon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("fercoStatus: "+fercoStatus, "ReKYC90DayDaemon.java","ReKYC90DayDaemon", null, Logger.INFO, groupId);
	
									/*
									 * if("N".equals(fercoStatus) || "U".equals(fercoStatus) ||
									 * "H".equals(fercoStatus)) { verificationStatus = "PENDING"; } else
									 * if("R".equals(fercoStatus)) { verificationStatus = "FAIL"; } else
									 * if("Y".equals(fercoStatus)) { verificationStatus = "SUCCESS"; }
									 */
									
								}
								
								int verifyUpdateResult= -1;
								
								ArrayList verifyDate = new ArrayList<>();
								
								verifyDate.add(groupId);
								verifyDate.add(userId);
								verifyDate.add(verificationStatus);
								verifyDate.add("");
								verifyDate.add("");
								
								try
								{
									verifyUpdateResult = grpCustRiskLimitCtrl.updateVerificationStatus(verifyDate);
								}
								catch(Throwable t)
								{
									Logger.log("Error in calling updateVerificationStatus()", "ReKYC90DayDaemon.java","ReKYC90DayDaemon", t, Logger.CRITICAL,groupId);
								}
								
								Logger.log("verifyUpdateResult: "+verifyUpdateResult+"experianStatus :"+experianStatus+": nextAction :"+nextAction+": msg :"+msg+": updateResult :"+updateResult, "ReKYC90DayDaemon.java","ReKYC90DayDaemon", null, Logger.INFO, groupId);
								
							}
							else
							{
								Logger.log("User data not found", "ReKYC90DayDaemon.java","ReKYC90DayDaemon", null, Logger.INFO, groupId);
							}
						}
					}
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getPendingTXNList()  ", "ReKYC90DayDaemon.java","ReKYC90DayDaemon", t, Logger.CRITICAL, groupId);
				}
			}
			
			Logger.log("End Of Deamon  : "+userData.size(), "ReKYC90DayDaemon.java","ReKYC90DayDaemon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check ReKYC90DayDaemon Daemon Status :" + daemonStatus+": Active :" + daemonIsActive, "ReKYC90DayDaemon.java","ReKYC90DayDaemon", null, Logger.INFO, groupId);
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
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "ReKYC90DayDaemon.java","ReKYC90DayDaemon", t, Logger.CRITICAL, groupId);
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "ReKYC90DayDaemon.java","ReKYC90DayDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					ReKYC90DayDaemon daemon1 = new ReKYC90DayDaemon();
					
					daemon1.callDaemon((String)grpArr[i]);
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "ReKYC90DayDaemon.java","ReKYC90DayDaemon", t, Logger.CRITICAL);
		}
	}
	
	public ArrayList getKYCPendingList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();
								
		query.append(" SELECT							");					
		query.append("		a.userId					");//0
		query.append(" FROM								");  
		query.append("		Sender a, 					");  
		query.append("		SenderKYCDetails b 			");  
		query.append(" WHERE							");		
		query.append("	 	b.experianStatus ='Fail'	");
		query.append("	AND a.userId = b.userId			");
		query.append("	AND a.groupId = b.groupId		");
		query.append("	AND b.verificationStatus = 'PENDING' ");
		query.append("	AND (b.isDocUploaded not in ('Y') OR b.isDocUploaded is null) ");
		query.append("	AND	datediff(day,b.experianUpdatedDate,GETDATE()) = 90  ");
		query.append("	AND	datediff(day,b.experianUpdatedDate,GETDATE()) <> 180");
		///query.append("	AND	datediff(day,b.experianUpdatedDate,GETDATE()) = 15  ");
		//query.append("	AND	datediff(day,b.experianUpdatedDate,GETDATE()) <> 16 ");
		query.append("	AND a.groupId = ?				");
		
		params.add(groupId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getKYCPendingList", "ReKYC90DayDaemon.java","ReKYC90DayDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public int getExperianUserCount(String groupId, String userId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();
		int count 	= 0;
		
		query.append(" SELECT				 	 	");
		query.append("		count(expId)			");
		query.append("	FROM				  		");	
		query.append("		ExperianReqResDtls		");
		query.append("	WHERE				  		");
		query.append("		groupId = ?		  		");
		query.append("	AND	userId = ?		  		");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(userId);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query,params, paramTypes, groupId);
			
			if(result != null && result.size()>0)
			{
				String[] userData = (String[]) result.get(0);
				count =  Integer.parseInt(userData[0]);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getExperianUserCount", "ReKYC90DayDaemon.java", "ReKYC90DayDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query = null;
		}
		
		return count;
	}

}
