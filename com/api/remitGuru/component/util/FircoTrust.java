package com.api.remitGuru.component.util;

import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.GroupCustomerRiskLimitController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;

public class FircoTrust {
	
	SQLRepository repository = new SQLRepository();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();

	public String sendToFircoTrust(String groupId,String trn,String preFircoStatus)
	{
		ArrayList userData = new ArrayList();
		
		String  userId = "", reqForType = "", nickName = "", eventName = "", actCode = "", status = "Fail";
		
		GroupCustomerRiskLimitController grpCustRiskLimitCtrl = new GroupCustomerRiskLimitController();
		ReceiverController receiverCntrl = new ReceiverController();
		RGUserController   userCntrl 	 = new RGUserController();
		
		try
		{
			Logger.log("trn :"+ trn, "FircoTrust.java","FircoTrust", null, Logger.INFO, groupId);
				
			try
			{
				userData  = grpCustRiskLimitCtrl.getFircoTrustUserId(groupId,trn);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getFircoTrustUserId()  ", "FircoTrust.java","FircoTrust", t, Logger.CRITICAL, groupId);
			}

			if(userData != null && userData.size() > 0)
			{	
				String [] temp1	= (String [])userData.get(0);	
				
				userId 		= temp1[0] == null ? "" : temp1[0];
				reqForType  = temp1[1] == null ? "" : temp1[1];
				nickName    = temp1[2] == null ? "" : temp1[2];
				eventName   = temp1[3] == null ? "" : temp1[3];
			}
				
			Logger.log("inside fircoData : userId :"+ userId+" reqForType :"+reqForType+" nickName :"+nickName, "FircoTrust.java","FircoTrust", null, Logger.INFO, groupId);
				
			Integrations integrations = new Integrations();
			
			String responseFerco = "" , fircoStatus = "" ,integrationFlag = "", resStatus = "";// actCode = "";
			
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
					Logger.log( "4003 Error in getReceiverDetails()  ", "FircoTrust.java","FircoTrust", t, Logger.CRITICAL,groupId);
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
				
				Logger.log(" reqForType :" +reqForType +"userid   : "+userId +" nickName :"+nickName, "FircoTrust.java","FircoTrust", null, Logger.INFO, groupId);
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
					Logger.log( "4003 Error in getSenderDetails()  ", "FircoTrust.java","FircoTrust", t, Logger.CRITICAL,groupId);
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
					reqData.add(temp2[48]== null ? "" :temp2[48]);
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
				
				Logger.log(" reqForType :" +reqForType +"userid   : "+userId, "FircoTrust.java","FircoTrust", null, Logger.INFO, groupId);
			}
				
			Logger.log("reqData :"+ reqData + " reqForType :" +reqForType, "FircoTrust.java","FircoTrust", null, Logger.INFO, groupId);
			
			boolean fircoFlag = true;
			
			if("RECV".equals(reqForType) && "ICA".equals(groupId))
				fircoFlag = false;
			
			Logger.log("fircoFlag  :"+ fircoFlag, "FircoDeamon.java","FircoDeamon", null, Logger.INFO, groupId);
			
			if(reqData != null && reqData.size() > 0 && fircoFlag)
			{
				fircoStatus = "U";
			
				Logger.log("1 trn  :"+ trn + " preFircoStatus :" +preFircoStatus , "FircoTrust.java","FircoTrust", null, Logger.INFO, groupId);
				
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
				
				Logger.log("FercosoftIntegration response :"+ responseFerco, "FircoTrust.java","FircoTrust", null, Logger.INFO, groupId);
				
				if(responseFerco.indexOf("~") > -1)
				{
					String ferco[] = responseFerco.split("~", -1);
					
					integrationFlag =  ferco[0] == null ? "" : ferco[0];
					resStatus		=  ferco[1] == null ? "" : ferco[1];
					actCode  	    =  ferco[2] == null ? "" : ferco[2];
					
					if("U".equals(preFircoStatus))
					{
						trn  	    =  ferco[3] == null ? "" : ferco[3];
					}
				}
				
				Logger.log("2 trn  :"+ trn, "FircoTrust.java","FircoTrust", null, Logger.INFO, groupId);
				
				Logger.log("integrationFlag :"+ integrationFlag+" resStatus :"+ resStatus+" actCode :"+ actCode, "FircoTrust.java","FircoTrust", null, Logger.INFO, groupId);
				
				if("Y".equals(integrationFlag))
				{			
					if(actCode.equals("001") || actCode.equals("000"))
					{
						fircoStatus = "U";
					}
					
					/*if(actCode.equals("000") || actCode.equals("002") || actCode.equals("007") || actCode.equals("008") || actCode.equals("010")) 
					{
						fircoStatus = "Y";
					}
					else if(actCode.equals("005") || actCode.equals("001") || actCode.equals("012") || actCode.equals("013") || actCode.equals("014")) 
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
				
				Logger.log("FircosoftTrustDeamonIntegration response :"+ fircoStatus, "FircoTrust.java","FircoTrust", null, Logger.INFO, groupId);
			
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
						Logger.log("Error in calling updateFircoResponse()","FircoTrust.java","FircoTrust", t, Logger.CRITICAL,groupId);
					}
					
					if(updateKYCResult != -1)
						status = "Success";
					
					Logger.log("SEND grpCustRiskLimitCtrl updateKYCResult: "+updateKYCResult, "FircoTrust.java","FircoTrust", null, Logger.INFO,groupId);
					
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
						Logger.log( "4003 Error in updateReceiverKYC()  ", "FircoTrust.java","FircoTrust", t, Logger.CRITICAL,groupId);
					}
					
					if(updateKYCResult != -1)
						status = "Success";
					
					Logger.log("RECV updateKYCResult: "+updateKYCResult, "FircoTrust.java","FircoTrust", null, Logger.INFO,groupId);
				}
					
				Logger.log("userId  : "+userId+ " reqForType  : "+reqForType+ " nickName  : "+nickName, "FircoTrust.java","FircoTrust", null, Logger.INFO, groupId);
			}		
			
		}
		catch(Exception e)
		{
			Logger.log( "4003 Error in firco daemon()  ", "FircoTrust.java","FircoTrust", e, Logger.CRITICAL, groupId);
		}
		
		Logger.log("final response : "+actCode + "~" + status, "FircoTrust.java","FircoTrust", null, Logger.INFO,groupId);
		
		return  actCode + "~" + status;
	}	
	
}
