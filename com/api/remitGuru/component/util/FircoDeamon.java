package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCustomerRiskLimitController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;

public class FircoDeamon {
	
	SQLRepository repository = new RGUtil().getRepositoryObject();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getFircoPendingList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		
		
		/*query.append(" SELECT							");					
		query.append("		fercoReferenceId,			");
		query.append("		fercoStatus					");
		query.append(" FROM								");  
		query.append("		ReceiverKYCDetails 			");  
		query.append(" WHERE							");	
		query.append("		(fercoStatus = 'H' or fercoStatus = 'U')");
		query.append("	AND groupId = ?					");		
		query.append("		 UNION ALL					");					
		query.append(" SELECT							");					
		query.append("		fircoTrustReferenceId,		");
		query.append("		fircoTrustStatus			");
		query.append(" FROM								");  
		query.append("		SenderKYCDetails 			");  
		query.append(" WHERE							");	
		query.append("		(fircoTrustStatus = 'H' or fircoTrustStatus = 'U')");
		query.append("	AND groupId = ?					");*/
		
		/*query.append(" SELECT							");					
		query.append("		a.fercoReferenceId,			");//0
		query.append("		a.fercoStatus,				");//1
		query.append("		f.userId,					");//2		
		query.append("		f.reqForType,				");//3		
		query.append("		f.nickName,					");//4	
		query.append("		f.eventName					");//5	
		query.append(" FROM								");  
		query.append("		ReceiverKYCDetails a, 		");  
		query.append("		FircoSoftReqRespDtls f 		");  
		query.append(" WHERE							");		
		query.append("	 	a.fercoReferenceId = f.trn	");
		query.append("	AND a.groupId    = f.groupId	");
		query.append("	AND a.userId	 = f.UserId		");
		query.append("	AND a.nickName  = f.nickName	");
		query.append("	AND f.reqForType = 'RECV'		");
		query.append("	AND f.updatedDate < DateADD(mi, -7, CURRENT_TIMESTAMP)	");
		query.append("	AND	a.fercoStatus in ('H','U') 	");
		query.append("	AND a.groupId = ?				");		
		query.append("		 UNION ALL					");					
		query.append(" SELECT							");					
		query.append("		b.fircoTrustReferenceId,	");
		query.append("		b.fircoTrustStatus,			");
		query.append("		f1.userId,					");			
		query.append("		f1.reqForType,				");			
		query.append("		f1.nickName,				");			
		query.append("		f1.eventName				");	
		query.append(" FROM								");  
		query.append("		SenderKYCDetails b,			");  
		query.append("		FircoSoftReqRespDtls f1		");  
		query.append(" WHERE							");		
		query.append("	 	b.fircoTrustReferenceId = f1.trn");
		query.append("	AND b.groupId = f1.groupId		");
		query.append("	AND b.userId  = f1.UserId		");
		query.append("	AND f1.reqForType = 'SEND'		");
		query.append("	AND f1.updatedDate < DateADD(mi, -7, CURRENT_TIMESTAMP)		");
		query.append("	AND	b.fircoTrustStatus in ('H','U') 	");
		query.append("	AND b.groupId = ?				");*/
		
		query.append(" SELECT							");					
		query.append("		b.fircoTrustReferenceId,	");
		query.append("		b.fircoTrustStatus,			");
		query.append("		f1.userId,					");			
		query.append("		f1.reqForType,				");			
		query.append("		f1.nickName,				");			
		query.append("		f1.eventName				");	
		query.append(" FROM								");  
		query.append("		SenderKYCDetails b,			");  
		query.append("		FircoSoftReqRespDtls f1		");  
		query.append(" WHERE							");		
		query.append("	 	b.fircoTrustReferenceId = f1.trn");
		query.append("	AND b.groupId = f1.groupId		");
		query.append("	AND b.userId  = f1.UserId		");
		query.append("	AND f1.reqForType = 'SEND'		");
		query.append("	AND f1.updatedDate < DateADD(mi, -7, CURRENT_TIMESTAMP)		");
		query.append("	AND	b.fircoTrustStatus in ('H','U') 	");
		query.append("	AND b.groupId = ?				");
													 			
		//params.add(groupId);										
		//paramTypes.add(0);
		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			Logger.log("getFircoPendingList query : "+query + "\n params : "+params, "FircoDeamon.java","FircoDeamon", null, Logger.INFO,groupId);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getFircoPendingList", "FircoDeamon.java","FircoDeamon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public void callFircoIntegration(String groupId)
	{
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "FIRCOSOFT_VERIFICATION");
		}
		catch(Exception e)
		{
			Logger.log("FircoDeamon() >> Exception in checking Daemon Status groupId : "+groupId, "FircoDeamon.java", "FircoDeamon", e, Logger.CRITICAL, groupId);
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

		Logger.log("FircoDeamon Daemon() >> Status " + daemonStatus + " FIRCOSOFT_VERIFICATION " + daemonIsActive, "FircoDeamon.java", "FircoDeamon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList fircoData = new ArrayList();
			//ArrayList userData = new ArrayList();
			
			GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
			ReceiverController receiverCntrl = new ReceiverController();
			RGUserController   userCntrl 	 = new RGUserController();
			
			try
			{
				fircoData  = getFircoPendingList(groupId);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getFircoPendingList()  ", "FircoDeamon.java","FircoDeamon", t, Logger.CRITICAL, groupId);
			}
			
			Logger.log( " getFircoPendingList fircoData size : "+fircoData.size() +" for groupid :"+ groupId, "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
			
			String trn = "" ,userId = "",reqForType = "",nickName = "", preFircoStatus = "", eventName = "";
			
			if(fircoData != null && fircoData.size() > 0)
			{	
				try
				{
					for(int i=0; i<fircoData.size(); i++)
					{
						String [] temp	= (String [])fircoData.get(i);
						
						trn 		= temp[0] == null ? "" : temp[0];
						preFircoStatus 	= temp[1] == null ? "" : temp[1];
						
						userId 		= temp[2] == null ? "" : temp[2];
						reqForType  = temp[3] == null ? "" : temp[3];
						nickName    = temp[4] == null ? "" : temp[4];
						eventName   = temp[5] == null ? "" : temp[5]; 
						
						/*try
						{
							userData  = grpCustRiskLimitCtrl.getFircoTrustUserIdForDaemon(groupId,trn);
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getFircoTrustUserIdDaemon()  ", "FircoDeamon.java","FircoDeamon", t, Logger.CRITICAL, groupId);
						}
		
						if(userData != null && userData.size() > 0)
						{	
							String [] temp1	= (String [])userData.get(0);	
							
							userId 		= temp1[0] == null ? "" : temp1[0];
							reqForType  = temp1[1] == null ? "" : temp1[1];
							nickName    = temp1[2] == null ? "" : temp1[2];
							eventName   = temp1[3] == null ? "" : temp1[3];
						}*/
						
						Logger.log("inside fircoData : trn : "+ trn + " userId :"+ userId+" reqForType :"+reqForType+" nickName :"+nickName, "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
						
						Integrations integrations = new Integrations();
						
						String responseFerco = "" , fircoStatus = "" ,integrationFlag = "", resStatus = "", actCode = "";
						
						ArrayList<String> reqData = new ArrayList<String>();
						
						if("RECV".equals(reqForType))
						{
							ArrayList		  result   = new ArrayList<>();
							ArrayList<String> recvData = new ArrayList<String>();
							
							recvData.add(groupId);
							recvData.add(userId);
							recvData.add(""); //loginid
							recvData.add(nickName);
							recvData.add(""); // search
		
							try
							{
								result   = receiverCntrl.getReceiverDetails(recvData);
							}
							catch(Throwable t)
							{	
								Logger.log( "4003 Error in getReceiverDetails()  ", "FircoDeamon.java","FircoDeamon", t, Logger.CRITICAL,groupId);
							}
		
							if(result != null && result.size() > 0)
							{	
								String [] temp2	= (String [])result.get(0);
								
								reqData = new ArrayList<String>();
								
								reqData.add(groupId);
								reqData.add(userId);
								reqData.add(temp2[6] == null ? "" :temp2[6]);
								reqData.add(temp2[7] == null ? "" :temp2[7]);
								reqData.add(temp2[8] == null ? "" :temp2[8]);
								reqData.add(temp2[10] == null ? "" :temp2[10]);
								reqData.add(temp2[9] == null ? "" :temp2[9]);
								reqData.add(temp2[12] == null ? "" :temp2[12]);
								reqData.add(temp2[11] == null ? "" :temp2[11]);
								reqData.add(temp2[13] == null ? "" :temp2[13]);
								reqData.add(temp2[14] == null ? "" :temp2[14]);
								reqData.add(temp2[12] == null ? "" :temp2[12]);
								reqData.add(temp2[19] == null ? "" :temp2[19]);
								reqData.add(temp2[43] == null ? "" :temp2[43]);
								reqData.add("");
								reqData.add("");
								reqData.add("");
								reqData.add(temp2[15] == null ? "" :temp2[15]);
								reqData.add(nickName);
								reqData.add("");
							}
							
							Logger.log(" reqForType :" +reqForType +"userid   : "+userId +" nickName :"+nickName, "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
						}
						else if("SEND".equals(reqForType))
						{
							ArrayList	result   = new ArrayList<>();
		
							try
							{
								result   = userCntrl.getSenderDetails(groupId,"",userId);
							}
							catch(Throwable t)
							{	
								Logger.log( "4003 Error in getSenderDetails()  ", "FircoDeamon.java","FircoDeamon", t, Logger.CRITICAL,groupId);
							}
							
							if(result != null && result.size() > 0)
							{	
								String [] temp2	= (String [])result.get(0);
								
								reqData = new ArrayList<String>();
								
								reqData.add(groupId);
								reqData.add(userId);
								reqData.add(temp2[0] == null ? "" :temp2[0]);
								reqData.add(temp2[1] == null ? "" :temp2[1]);
								reqData.add(temp2[2] == null ? "" :temp2[2]);
								reqData.add(temp2[4] == null ? "" :temp2[4]);
								reqData.add(temp2[3] == null ? "" :temp2[3]);
								reqData.add(temp2[76]== null ? "" :temp2[76]);
								reqData.add(temp2[8] == null ? "" :temp2[8]);
								reqData.add(temp2[10]== null ? "" :temp2[10]);
								reqData.add(temp2[9] == null ? "" :temp2[9]);
								reqData.add(temp2[12]== null ? "" :temp2[12]);
								reqData.add(temp2[7] == null ? "" :temp2[7]);
								reqData.add(temp2[20]== null ? "" :temp2[20]);
								reqData.add(temp2[21]== null ? "" :temp2[21]);
								reqData.add(temp2[68]== null ? "" :temp2[68]);
								reqData.add(temp2[19]== null ? "" :temp2[19]);
								reqData.add(temp2[11]== null ? "" :temp2[11]);
								reqData.add("");
								reqData.add(temp2[81]== null ? "" :temp2[81]);
							}
							
							Logger.log(" reqForType :" +reqForType +" userid   : "+userId, "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
						}
						
						Logger.log("reqData :"+ reqData + " reqForType :" +reqForType, "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
						
						boolean fircoFlag = true;
						
						if("RECV".equals(reqForType) && "ICA".equals(groupId))
							fircoFlag = false;
						
						Logger.log("fircoFlag  :"+ fircoFlag, "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
						
						if(reqData != null && reqData.size() > 0 && fircoFlag)
						{
								fircoStatus = "U";
							
								Logger.log("1 trn  :"+ trn + " preFircoStatus :" +preFircoStatus , "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
								
								/*if("H".equals(preFircoStatus))
								{
									responseFerco = integrations.FircosoftTrustDeamonIntegration(reqData, trn);
								}
								else if("U".equals(preFircoStatus))
								{
									responseFerco = integrations.FircosoftTrustIntegration(reqData, reqForType, eventName);
								}*/
								
								try
								{
									responseFerco = integrations.FircosoftTrustDeamonIntegration(reqData, trn);
								}
								catch (Exception e) 
								{
									Logger.log("Error in calling FircosoftTrustIntegration ","FircoDeamon.java","FircoDeamon", e, Logger.CRITICAL,groupId);
								}
								
								Logger.log("FircosoftTrustIntegration response :"+ responseFerco, "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
								
								if(responseFerco.indexOf("~") > -1)
								{
									String ferco[] = responseFerco.split("~", -1);
									
									integrationFlag =  ferco[0] == null ? "" : ferco[0];
									resStatus		=  ferco[1] == null ? "" : ferco[1];
									actCode  	    =  ferco[2] == null ? "" : ferco[2];
									
									/*if("U".equals(preFircoStatus))
									{
										trn  	    =  ferco[3] == null ? "" : ferco[3];
									}*/
								}
								
								Logger.log("2 trn  :"+ trn, "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
								
								Logger.log("integrationFlag :"+ integrationFlag+" resStatus :"+ resStatus+" actCode :"+ actCode, "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
								
								if("Y".equals(integrationFlag))
								{	
									if(actCode.equals("001") || actCode.equals("000"))
									{
										fircoStatus = "U";
									}
									
									/*if(actCode.equals("001") || actCode.equals("000")  || actCode.equals("002") || actCode.equals("007") || actCode.equals("008") || actCode.equals("010")) //|| actCode.equals("001")  added 
									{
										fircoStatus = "U";
									}
									else if(actCode.equals("005") || actCode.equals("012") || actCode.equals("013") || actCode.equals("014")) //|| actCode.equals("001")  remove
									{
										fircoStatus = "H";
									}
									else if(actCode.equals("003") || actCode.equals("009") || actCode.equals("011") || actCode.equals("100") || actCode.equals("101")) 
									{
										fircoStatus = "R";
									}
									else
									{
										fircoStatus = "U";
									}*/
								}
								else
								{
									fircoStatus = "N";
								}
								
								Logger.log("FircosoftTrustDeamonIntegration response :"+ fircoStatus, "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
							
								int updateKYCResult = -1;
								
								if("SEND".equals(reqForType))
								{
									ArrayList<String> kycData = new ArrayList<>();	
								
									kycData.add(groupId);	
									kycData.add(userId);
									kycData.add(fircoStatus);
									kycData.add(trn);
									kycData.add(CurrentThreadRequest.get().get(RequestAttributeTypes.ULID));
									
									try
									{
										updateKYCResult = grpCustRiskLimitCtrl.updateFircoResponse(kycData);
									}
									catch(Throwable t)
									{
										Logger.log("Error in calling updateFircoResponse()","FircoDeamon.java","FircoDeamon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("SEND grpCustRiskLimitCtrl updateKYCResult: "+updateKYCResult, "FircoDeamon.java","FircoDeamon", null, Logger.INFO,groupId);
									
								}
								else if("RECV".equals(reqForType))
								{
									try
									{
										ArrayList<String> kycData = new ArrayList<>();
										
										kycData.add(groupId);
										kycData.add(userId);
										kycData.add(nickName);
										kycData.add("3");
										kycData.add("");
										kycData.add("");
										kycData.add("");
										kycData.add(fircoStatus);
										kycData.add("");
										kycData.add("");//9
										kycData.add("");//10
										kycData.add("");//11
										kycData.add("");//12
										kycData.add(trn);//13
										kycData.add("");//14
										kycData.add("");//15
										kycData.add("");//16
										kycData.add("");//17
										kycData.add("");//18
										kycData.add("");//19
										kycData.add("");//20
										kycData.add("");//21
										kycData.add("");//22
										kycData.add("");//23
										kycData.add("");//24
										kycData.add("");//25
										kycData.add("");//26
										
										updateKYCResult  = receiverCntrl.updateReceiverKYC(kycData);
									}
									catch(Throwable t)
									{	
										Logger.log( "4003 Error in updateReceiverKYC()  ", "FircoDeamon.java","FircoDeamon", t, Logger.CRITICAL,groupId);
									}
									
									Logger.log("RECV updateKYCResult: "+updateKYCResult, "FircoDeamon.java","FircoDeamon", null, Logger.INFO,groupId);
								}
								
							Logger.log("userId  : "+userId+ " reqForType  : "+reqForType+ " nickName  : "+nickName, "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
						}
						
					}
					Logger.log("for loop end of size fircoData.size()  : "+fircoData.size(), "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
				}
				catch(Exception e)
				{
					Logger.log( "4003 Error in firco daemon()  ", "FircoDeamon.java","FircoDeamon", e, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				Logger.log("No data found  : "+fircoData.size(), "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
			}
			Logger.log("End Of Deamon  : "+fircoData.size(), "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
		}
		else
		{
			Logger.log("Check FircoDeamon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "FircoDeamon.java", "FircoDeamon", null, Logger.INFO, groupId);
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
			Logger.log("Error in checkDaemonStatus", "FircoDeamon.java", "FircoDeamon", t, Logger.CRITICAL, groupId);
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "FircoDeamon.java","FircoDeamon", null, Logger.INFO,((String)grpArr[i]));
					
					FircoDeamon fircDaemon = new FircoDeamon();
					
					fircDaemon.callFircoIntegration((String)grpArr[i]);
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "FircoDeamon.java","FircoDeamon", t, Logger.CRITICAL);
		}
	}
}
