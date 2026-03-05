package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.web.controller.BankController;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.web.controller.ReceiverController;
import com.api.remitGuru.webapi.entity.ReceiverRequestDTO;

public class ReceiverDaemon {
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	StringBuffer logger = new StringBuffer("");
	
	RGUtil rgUtil = new RGUtil();
	
	public ArrayList getPendingReceiverList(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query				= new StringBuffer();
		ArrayList result				= new ArrayList();		

		query.append(" SELECT							");					
		query.append("		userId	,					");
		query.append("		groupId	,					");
		query.append("		nickName					");
		query.append(" FROM								");
		query.append("		Receiver 					");  
		query.append(" WHERE							");			
		query.append("		groupId	= ?					");	
		query.append("	AND	otpStatus = 'S'				");
		query.append("	AND	status = 'U'				");
		//query.append("	AND registrationDate  BETWEEN GETDATE() - 30 AND GETDATE() ");
		query.append("	ORDER BY registrationDate  DESC		");
																
		params.add(groupId);										
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getPendingReceiverList", "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			query      = null;
			params     = null;
			paramTypes = null;
		}

		return result;
	}
	
	public String verifyAddedReceiver(String groupId)
	{
		
		String recvRes  = "", userId  = "", nickName  = "";
		
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "RECV_VERIFICATION");
		}
		catch(Exception e)
		{
			Logger.log("checkDaemonStatus >> Exception in checking Daemon Status groupId : "+groupId, "ReceiverDaemon.java", "ReceiverDaemon", e, Logger.CRITICAL, groupId);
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
		
		Logger.log("ReceiverDaemon Daemon() >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive, "ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, groupId);
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y"))
		{
		
			ArrayList recvList  = new ArrayList();
	
			try
			{
			   recvList = getPendingReceiverList(groupId);	
			}
			catch (Throwable t)
			{
				Logger.log("Error in calling getPendingReceiverList Daemon at Daemon : " , "ReceiverDaemon.jsp", "ReceiverDaemon", t, Logger.CRITICAL,groupId);
			}
	
			Logger.log("ReceiverDaemon recvList : " + recvList.size(), "ReceiverDaemon.jsp", "ReceiverDaemon", null, Logger.INFO,groupId);
			
			if(recvList != null && recvList.size() > 0)
			{
				for(int i=0; i<recvList.size(); i++)
				{
					String [] temp	= (String [])recvList.get(i);
					//String [] temp	= (String [])recvList.get(0);
					
					userId   = temp[0] == null ?"" : temp[0];
					nickName = temp[2] == null ?"" : temp[2];
	
					Logger.log("groupId :  "+groupId + " userId : " + userId +" nickName : " +  nickName, "ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO,groupId);
					
					try
					{
					   recvRes = verifyReceiver(groupId,userId,nickName);
					   
					   Logger.log("recvRes :" + recvRes, "ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, groupId);
					}
					catch (Throwable t)
					{
						Logger.log("Error in calling verifyReceiver : ", "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL,groupId);
					}		
				}
			}
			else
			{
				Logger.log("bene list empty for RECV_VERIFICATION", "ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, groupId);
			}	
		}
		else
		{
			Logger.log("Check ReceiverDaemon Daemon Status :" + daemonStatus+": Payment Daemon Active :" + daemonIsActive, "ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, groupId);
		}
		
		return recvRes;
	}
	
	private String verifyReceiver(String groupId, String userId, String nickName) 
	{
		ReceiverController receiverCntrl = new ReceiverController();
		BankController bankCntrl 	= new BankController();
		GroupController grpCntrl 	= new GroupController();
		RGUserController usrCntrl = new RGUserController();
		
		String status = "U", cdciStatus = "P", impsStatus = "P", fiStatus = "P", fercoStatus = "P", ageStatus = "P", keywordStatus = "P";
		String cdciRemarks = "", impsReparks = "", fiRemarks = "", fercoRemarks = "", ageRemarks = "", trn ="", prevStatus = "U";
		double nameMatchPercent = 0.0;
		
		Integrations integrations = new Integrations();
		
		ArrayList<String> userData = new ArrayList<String>();
		userData.add(groupId);
		userData.add(userId);
		userData.add(""); //loginid
		userData.add(nickName);
		userData.add(""); // search
		
		ArrayList result = new ArrayList<>();;
		try
		{
			result   = receiverCntrl.getReceiverDetails(userData);
		}
		catch(Throwable t)
		{	
			Logger.log( "4003 Error in getReceiverDetails()  ", "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL, groupId);
		}

		if(result != null && result.size() > 0)
		{	
			String mobileCountryCode = "", mobile = "" ,schemeCode = "", matchedKeyword = "", nameMismatchStatus = "",WTRStatus ="";
			
			String [] temp	= (String [])result.get(0);
		
			ReceiverRequestDTO recvAPIReqDto = new ReceiverRequestDTO();
		
			recvAPIReqDto.setGroupId(temp[0] == null ? "" : temp[0]);
			recvAPIReqDto.setUserId(temp[1] == null ? "" : temp[1]);
			recvAPIReqDto.setNickName(temp[3] == null ? "" : temp[3]);
			recvAPIReqDto.setIsSameBank(temp[42] == null ? "" : temp[42]);
			recvAPIReqDto.setAccountNo(temp[23] == null ? "" : temp[23]);
			recvAPIReqDto.setBranchCode(temp[25] == null ? "" : temp[25]);
			recvAPIReqDto.setFirstName(temp[6] == null ? "" : temp[6]);
			recvAPIReqDto.setLastName(temp[8] == null ? "" : temp[8]);
			recvAPIReqDto.setMiddleName(temp[7] == null ? "" : temp[7]);
			recvAPIReqDto.setRelationship(temp[34] == null ? "" : temp[34]);
			recvAPIReqDto.setReceiverType(temp[38] == null ? "" : temp[38]);
			recvAPIReqDto.setAccountType(temp[24] == null ? "" : temp[24]);
			recvAPIReqDto.setDob(temp[10] == null ? "" : temp[10]);
			recvAPIReqDto.setGender(temp[9] == null ? "" : temp[9]);
			recvAPIReqDto.setRecvCountry(temp[46] == null ? "" : temp[46]);
			recvAPIReqDto.setAddress1(temp[11] == null ? "" : temp[11]);
			recvAPIReqDto.setState(temp[13] == null ? "" : temp[13]);
			recvAPIReqDto.setCity(temp[14] == null ? "" : temp[14]);
			recvAPIReqDto.setMobileNo(temp[19] == null ? "" : temp[19]);
			recvAPIReqDto.setAddress2(temp[43] == null ? "" : temp[43]);
			recvAPIReqDto.setZipcode(temp[15] == null ? "" : temp[15]);
			
			schemeCode = temp[41] == null ? "" : temp[41];
			////integrationFlag~status~firstName~lastName
		
			ArrayList kycResult = new ArrayList<>();
			try
			{
				kycResult   = receiverCntrl.getReceiverKYCDetails(groupId, userId, nickName);
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getReceiverKYCPendingList()  ", "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL,groupId);
			}
			
			if(kycResult != null && kycResult.size() > 0)
			{	
				String [] temp1	= (String [])kycResult.get(0);
				
				String sNamePercent = "0.0";
				
				if(!"".equals(temp1[14]) && null != temp1[14])
					sNamePercent = temp1[14] == null ? "" : temp1[14];
				
				cdciStatus	= temp1[4] == null ? "" : temp1[4];
				impsStatus	= temp1[5] == null ? "" : temp1[5];
				fiStatus	= temp1[6] == null ? "" : temp1[6];
				fercoStatus = temp1[7] == null ? "" : temp1[7];
				ageStatus	= temp1[8] == null ? "" : temp1[8];
				keywordStatus= temp1[13] == null ? "" : temp1[13];
				nameMatchPercent=  Double.parseDouble(""+sNamePercent);
				matchedKeyword	= temp1[15] == null ? "" : temp1[15];
				nameMismatchStatus	= temp1[16] == null ? "" : temp1[16];
				WTRStatus	= temp1[17] == null ? "" : temp1[17];
			}
			
			Logger.log("before userId : " + userId + " nickName : " + nickName + "  cdciStatus :"+ cdciStatus+ " impsStatus :"+impsStatus+ " fiStatus :"+fiStatus+ " fercoStatus :"+fercoStatus+ " ageStatus :"+ageStatus + " keywordStatus : " + keywordStatus+ " nameMatchPercent : " + nameMatchPercent + " matchedKeyword : " + matchedKeyword + " nameMismatchStatus : " + nameMismatchStatus+ " WTRStatus : " + WTRStatus, "API_Receiver.java", "ReceiverDaemon", null, Logger.INFO, recvAPIReqDto.getGroupId());
			
			/*	remitAPIRespDTO.setCdciStatus(cdciStatus);
			remitAPIRespDTO.setImpsStatus(impsStatus);
			remitAPIRespDTO.setFiStatus(fiStatus);
			remitAPIRespDTO.setFercoStatus(fercoStatus);
			remitAPIRespDTO.setAgeStatus(ageStatus);
			
			Logger.log(" recvAPIReqDto.getIsSameBank() : "+ recvAPIReqDto.getIsSameBank(), "API_Receiver.java", "ReceiverDaemon", null, Logger.INFO, recvAPIReqDto.getGroupId());
			
			String response1 = "",accType = "";
			HashMap<String, String> map = new HashMap<String, String>();
			
			if(("Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()) && cdciStatus.equals("P")) || ("N".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()) && impsStatus.equals("P")))
			{
				if("Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()))
				{
					map = integrations.CDCIIntegration2(recvAPIReqDto,"ADD_RECV");
					cdciStatus = "S";
				}
				else
				{
					if("C".equals(recvAPIReqDto.getAccountType()) || "S".equals(recvAPIReqDto.getAccountType()))
					{
						String isIMPSFlag = "N";
						ArrayList resultIMPS = new ArrayList();
						try
						{
							resultIMPS  = bankCntrl.getBankDetailsforIFSC(recvAPIReqDto.getGroupId(), recvAPIReqDto.getBranchCode(),"", "");
						}
						catch(Throwable t)
						{	
							Logger.log( "4003 Error in getBankDetailsforIFSC()  ", "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL,recvAPIReqDto.getGroupId());
						}
							
						if(resultIMPS != null && resultIMPS.size() > 0)
						{
							String [] temp1	= (String [])resultIMPS.get(0);
							isIMPSFlag = (temp1[8] == null ? "" : temp1[8]);
							
							if("Y".equals(isIMPSFlag)) 
							{
								map = integrations.IMPSIntegration2(recvAPIReqDto);
								impsStatus = "S";
							}
							else
							{
								impsStatus = "NA";					
							}
						}
						else
						{
							impsStatus = "NA";					
						}
					}
					else
					{
						impsStatus = "NA";					
					}	
				}
				
				Logger.log("IMPS or CDCI response map :"+ map,"ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, recvAPIReqDto.getGroupId());
		
				String resfirstName = "",resLastName = "",integrationFlag = "",actCode = "",accStatus = "";
				
				if(null != map && map.size() > 0)
				{
					integrationFlag = map.get("intgCallFlag") == null ? "" : map.get("intgCallFlag") ;
					response1 =  map.get("status") == null ? "" : map.get("status");
					actCode = map.get("actCode") == null ? "" : map.get("actCode");
					
					if("Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()))
					{
						schemeCode = map.get("schemeCode") == null ? "" : map.get("schemeCode");
						accType = map.get("accType") == null ? "" : map.get("accType");
						accStatus = map.get("accStatus") == null ? "" : map.get("accStatus");
					}
						
					resfirstName = map.get("beneFirstName") == null ? "" : map.get("beneFirstName");
					resLastName = map.get("beneLastName") == null ? "" : map.get("beneLastName");
				}
				
				Logger.log("after split IMPS or CDCI response :"+ response1 + " integrationFlag :" +integrationFlag +" resfirstName : " + resfirstName + " resLastName :" + resLastName ,"ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, recvAPIReqDto.getGroupId());
				
				if("Y".equals(integrationFlag))
				{
					Logger.log("actual integration Response " ,"ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, recvAPIReqDto.getGroupId());
		
					// cdci act code check
					if(!"".equals(actCode) && "114".equals(actCode) && "Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()))
					{
						/*remitAPIRespDTO.setErrorCode("4055");
						remitAPIRespDTO.setErrorMessage("Invalid account number");
						remitAPIRespDTO.setStatus("F");
						return remitAPIRespDTO;*/
						
						/*cdciStatus = "R";
						cdciRemarks = actCode + " - Invalid account number";
					}
					
					// IMPS actCode check
					if(!"".equals(actCode) && "N".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()))
					{
						if("0M1".equals(actCode))
						{
							/*remitAPIRespDTO.setErrorCode("4055");
							remitAPIRespDTO.setErrorMessage("Invalid account number");
							remitAPIRespDTO.setStatus("F");
							return remitAPIRespDTO;*/
							
							/*impsStatus = "R";
							impsStatus = actCode + " - Invalid account number";
						}
						
						if("0M2".equals(actCode) || "9".equals(actCode) || "10".equals(actCode) || "16".equals(actCode)  || "18".equals(actCode) || "19".equals(actCode)  || "52".equals(actCode) )
						{
							remitAPIRespDTO.setErrorCode("4055");
							remitAPIRespDTO.setErrorMessage("Receiver Verification Failed");
							remitAPIRespDTO.setStatus("F");
							
							return remitAPIRespDTO;
							
							impsStatus = "R";
							impsStatus = actCode + " - Receiver Verification Failed";
						}
					}
					
					//cdci account check
					if(!"".equals(accStatus) && "Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()))
					{
						if((!"A".equals(accStatus) && !"D".equals(accStatus)))
						{
							remitAPIRespDTO.setErrorCode("4055");
							remitAPIRespDTO.setErrorMessage("Inactive Account Details");
							remitAPIRespDTO.setStatus("F");
							
							return remitAPIRespDTO;
							
							cdciStatus = "R";
							cdciRemarks = accStatus + " - Inactive Account Details";
						}
						else if(("A".equals(accStatus) || "D".equals(accStatus)) && "".equals(accType))
						{
							cdciStatus = "R";
							cdciRemarks = accStatus + " - Inactive Account Details";
						}
					}
					
					if(("").equals(response1) || response1 == null)
					{
						status = "U";
						if("Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()))
							cdciStatus = "P";
						else
						{
							if(impsStatus.equals("NA"))
								impsStatus = "NA";	
							else
								impsStatus = "P";
						}
					}
					else if("S".equals(response1))
					{
						String firstName = "~"+recvAPIReqDto.getFirstName()+"~",lastName = "~"+recvAPIReqDto.getLastName()+"~";
						boolean nameMatchFlag = true;
						
						if("Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()))
						{
							if(!(((map.get("customerName").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 && (map.get("customerName").toUpperCase()).indexOf(lastName.toUpperCase()) > -1)||
									((map.get("accountName").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 && (map.get("accountName").toUpperCase()).indexOf(lastName.toUpperCase()) > -1)||
									((map.get("jHName1").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 && (map.get("jHName1").toUpperCase()).indexOf(lastName.toUpperCase()) > -1)||
									((map.get("jHName2").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 && (map.get("jHName2").toUpperCase()).indexOf(lastName.toUpperCase()) > -1)||
									((map.get("jHName3").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 && (map.get("jHName3").toUpperCase()).indexOf(lastName.toUpperCase()) > -1)||
									((map.get("jHName4").toUpperCase()).indexOf(firstName.toUpperCase()) > -1 && (map.get("jHName4").toUpperCase()).indexOf(lastName.toUpperCase()) > -1)))
							{
								nameMatchFlag = false;
								nameMatchPercent = 100;
							}
						}
						else
						{
							if(!(resfirstName.equalsIgnoreCase(recvAPIReqDto.getFirstName()) || resfirstName.equalsIgnoreCase(recvAPIReqDto.getLastName())) || !(resLastName.equalsIgnoreCase(recvAPIReqDto.getFirstName()) || resLastName.equalsIgnoreCase(recvAPIReqDto.getLastName())))
							{
								nameMatchFlag = false;
								nameMatchPercent = 100;
							}
						}
						
						if(!nameMatchFlag)
						{						
							double matchPercentage = 0.0;
							try 
							{
								matchPercentage = grpCntrl.getNameMatchPercentage(groupId);
							}
							catch(Throwable t)
							{	
								Logger.log( "4003 Error in getNameMatchPercentage()  ", "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL,recvAPIReqDto.getGroupId());
							}
	
							double matchPercent = 0.0;
	
							if(matchPercentage <= 100)
							{
								matchPercent = NameMatch.getMaxPercentMatch((resfirstName + " " + resLastName), (recvAPIReqDto.getFirstName() + " " + recvAPIReqDto.getLastName()));
							
								if(matchPercent < matchPercentage)
							 	{
									remitAPIRespDTO.setErrorCode("4107");
									remitAPIRespDTO.setErrorMessage("Name Mismatch");
									remitAPIRespDTO.setStatus("F");
									
									return remitAPIRespDTO;
									
									if("Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()))
									{
										cdciStatus = "R";
										cdciRemarks = "Name Mismatch";
										nameMatchPercent = matchPercent;
									}
									else
									{	
										impsStatus = "R";
										impsReparks = "Name Mismatch";
										nameMatchPercent = matchPercent;
									}
							 	}
							}
							else
							{
								remitAPIRespDTO.setErrorCode("4107");
								remitAPIRespDTO.setErrorMessage("Name Mismatch");
								remitAPIRespDTO.setStatus("F");
								
								return remitAPIRespDTO;
							
								if("Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()))
								{
									cdciStatus = "R";
									cdciRemarks = "Name Mismatch";
								}
								else
								{	
									impsStatus = "R";
									impsReparks = "Name Mismatch";
								}
							}
						}
						
					}
					else if("F".equals(response1))
					{
						status = "R";
						if("Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()))
							cdciStatus = "R";
						else
							impsStatus = "R";
					}
					else
					{
						status = "R";
						if("Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()))
							cdciStatus = "R";
						else
							impsStatus = "R";
					}
					
					Logger.log("IMPS or CDCI response :"+ response1 +" status : " + status ,"ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, recvAPIReqDto.getGroupId());
					
					if("R".equals(status))
					{
						remitAPIRespDTO.setErrorCode("4055");
						remitAPIRespDTO.setErrorMessage("Receiver Verification Failed");
						remitAPIRespDTO.setStatus("F");
						
						return remitAPIRespDTO;
					}
				}
				else
				{
					status = "U";
					if("Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()))
						cdciStatus = "P";
					else
					{
						if(impsStatus.equals("NA"))
							impsStatus = "NA";	
						else
							impsStatus = "P";
					}
					
					
					cdciStatus = "NA";
					impsStatus = "NA";
				}	
			}*/
			//IMPS OR CDCI Integration end
			// code commented by darshana, in RECV Daemon no need to reverify bene for imps and cdci
			
			// FI code commented by darshana, FI bene verifcation removed also not needed in RECV Dameon
			/*String response2 = "" ,integrationFlagFI = "",resfirstNameFI = "",resLastNameFI = "",custId = "",resDOB = "";
			
			fiStatus = "NA";
			HashMap<String, String> fiMap = new HashMap<String, String>();
			
			if("Y".equalsIgnoreCase(recvAPIReqDto.getIsSameBank()) && cdciStatus.equals("S") && fiStatus.equals("P"))
			{						
				//FIBENE Integration start
				IntegrationsController intgCntrl = new IntegrationsController();
				
				int count = 0;
				
				try
				{
					count = intgCntrl.getFIBENEUserCount(recvAPIReqDto.getGroupId(), recvAPIReqDto.getUserId(),recvAPIReqDto.getNickName());
				} 
				catch (Throwable t) 
				{
					Logger.log("Error in getFIBENEUserCount", "API_USER.java","USER", t, Logger.CRITICAL, recvAPIReqDto.getGroupId());
				}
				
				if(count < 3)
				{	
					String integrationFlag = "", matchedName = "",  actCode = "";
					
					String firstName = "~"+recvAPIReqDto.getFirstName()+"~",lastName = "~"+recvAPIReqDto.getLastName()+"~";
	
					fiMap = integrations.FIBENEIntegration(recvAPIReqDto);
					fiStatus = "S";
					Logger.log("FIBENEIntegration response :"+ fiMap,"ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, recvAPIReqDto.getGroupId());
					
					ArrayList<String> usrData = new ArrayList<String>();
					ArrayList<String[]> recvResult = new ArrayList<String[]>();
					
					usrData.add(recvAPIReqDto.getGroupId());
					usrData.add(recvAPIReqDto.getUserId());
					usrData.add(recvAPIReqDto.getNickName()); //loginid
					
					try
					{
						recvResult  = intgCntrl.getCDCIMatchedName(usrData);
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in getCDCIMatchedName()  ", "ReceiverDaemon.java","ReceiverDaemon", t, Logger.CRITICAL,recvAPIReqDto.getGroupId());
					}
	
					if(recvResult != null && recvResult.size() > 0)
					{	
						String [] temp1	= (String [])recvResult.get(0);
						
						matchedName = temp1[0]== null ? "" : temp1[0];
					}
					
					Logger.log( "matchedName:"+matchedName, "ReceiverDaemon.java","ReceiverDaemon", null, Logger.INFO,recvAPIReqDto.getGroupId());
					
	
					if(null != fiMap && fiMap.size() > 0)
					{
						integrationFlag = fiMap.get("intgCallFlag") == null ? "" : fiMap.get("intgCallFlag") ;
						response2	 	= fiMap.get("status") == null ? "" : fiMap.get("status");
						String JT_Name	 	= fiMap.get("JT_Name") == null ? "" : fiMap.get("JT_Name");
						String JT_Name1	 	= fiMap.get("JT_Name1") == null ? "" : fiMap.get("JT_Name1");
						String JT_Name2	 	= fiMap.get("JT_Name2") == null ? "" : fiMap.get("JT_Name2");
						String JT_Name3	 	= fiMap.get("JT_Name3") == null ? "" : fiMap.get("JT_Name3");
						actCode	 			= fiMap.get("actCode") == null ? "" : fiMap.get("actCode");
						
						if((((StringEscapeUtils.unescapeHtml3(JT_Name)).toUpperCase()).indexOf(matchedName.toUpperCase()) > -1))
						{
							Logger.log( "inside JT_Name:", "ReceiverDaemon.java","ReceiverDaemon", null, Logger.INFO,recvAPIReqDto.getGroupId());
							resDOB = fiMap.get("JT_DOB");
						}
						else if((((StringEscapeUtils.unescapeHtml3(JT_Name1)).toUpperCase()).indexOf(matchedName.toUpperCase()) > -1))
						{
							Logger.log( "inside JT_Name1:", "ReceiverDaemon.java","ReceiverDaemon", null, Logger.INFO,recvAPIReqDto.getGroupId());
							resDOB = fiMap.get("JT_DOB1");
						}
						else if((((StringEscapeUtils.unescapeHtml3(JT_Name2)).toUpperCase()).indexOf(matchedName.toUpperCase()) > -1))
						{
							Logger.log( "inside JT_Name2:", "ReceiverDaemon.java","ReceiverDaemon", null, Logger.INFO,recvAPIReqDto.getGroupId());
							resDOB = fiMap.get("JT_DOB2");
						}
						else if((((StringEscapeUtils.unescapeHtml3(JT_Name3)).toUpperCase()).indexOf(matchedName.toUpperCase()) > -1))
						{
							Logger.log( "inside JT_Name3:", "ReceiverDaemon.java","ReceiverDaemon", null, Logger.INFO,recvAPIReqDto.getGroupId());
							resDOB = fiMap.get("JT_DOB3");
						}
						
						Logger.log( "iresDOB :"+resDOB, "ReceiverDaemon.java","ReceiverDaemon", null, Logger.INFO,recvAPIReqDto.getGroupId());
						
						if(!"".equals(resDOB))
						{
					    	DateFormat sdf  = new SimpleDateFormat("dd-MM-yyyy");
							DateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
				
							try 
							{
								Date date2 = sdf.parse(resDOB);
								resDOB = sdf1.format(date2);
							}
							catch(Throwable t)
							{
								Logger.log(" Error while calling parsing  dtobirth : " + t, "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL,recvAPIReqDto.getGroupId());
							}
						}
					}
					
					if("000".equals(actCode) && "".equals(resDOB))
					{
						fiStatus = "S";
					}
					else if(!"".equals(resDOB))
					{
						fiStatus = "S";
					}
					else
					{
						fiStatus = "P";
					}
					
					Logger.log("after split FIBENEIntegration response :"+ response2  + " integrationFlag :" +integrationFlagFI +" resfirstNameFI : " + resfirstNameFI + " resLastNameFI :" + resLastNameFI + " custID :" + custId + " resDOB :" + resDOB,"ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, recvAPIReqDto.getGroupId());
				}
				else
				{
					fiStatus = "S";
				}
				//FIBENE Integration end						
			}*/
			
			//Fercosoft integartion removed temperory on bank's ask will add later if bank confirmed
			
			/*if(("H".equals(fercoStatus) || "U".equals(fercoStatus)) && !"ICA".equals(recvAPIReqDto.getGroupId()))
			{
				String responseFerco = "" , fercoFirstName = "" , fercoMiddleName = "", fercoLastName = "" ,integrationFlagFerco = "", fercoIntestatus  = "";
				
				String actCode = "";
				ArrayList<String> reqData = new ArrayList<String>();
				reqData.add(recvAPIReqDto.getGroupId());
				reqData.add(recvAPIReqDto.getUserId());
				reqData.add(recvAPIReqDto.getFirstName());
				reqData.add(recvAPIReqDto.getMiddleName());
				reqData.add(recvAPIReqDto.getLastName());
				reqData.add(recvAPIReqDto.getDob());
				reqData.add(recvAPIReqDto.getGender());
				reqData.add(recvAPIReqDto.getRecvCountry());
				reqData.add(recvAPIReqDto.getAddress1());
				reqData.add(recvAPIReqDto.getState());
				reqData.add(recvAPIReqDto.getCity());
				reqData.add(recvAPIReqDto.getRecvCountry());
				reqData.add(recvAPIReqDto.getMobileNo());
				reqData.add(recvAPIReqDto.getAddress2());
				reqData.add("");
				reqData.add("");
				reqData.add("");
				reqData.add(recvAPIReqDto.getZipcode());
				reqData.add(recvAPIReqDto.getNickName());
				
				responseFerco = integrations.FircosoftTrustIntegration(reqData, "RECV", "ADD_BENE");
				fercoStatus = "S";
				
				Logger.log("FercosoftIntegration response :"+ responseFerco,"ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, recvAPIReqDto.getGroupId());
				
				if(responseFerco.indexOf("~") > -1)
				{
					String ferco[] = responseFerco.split("~", -1);
					
					integrationFlagFerco =  ferco[0] == null ? "" : ferco[0];
					fercoIntestatus		 =  ferco[1] == null ? "" : ferco[1];
					actCode  	    	 =  ferco[2] == null ? "" : ferco[2];
					trn  	    		 =  ferco[3] == null ? "" : ferco[3];
				}
				
				if("Y".equals(integrationFlagFerco))
				{			
					if(actCode.equals("000") || actCode.equals("002") || actCode.equals("007") || actCode.equals("008") || actCode.equals("010")) 
					{
						fercoStatus = "Y";
					}
					else if(actCode.equals("005") || actCode.equals("001") || actCode.equals("012") || actCode.equals("013") || actCode.equals("014")) 
					{
						fercoStatus = "H";
					}
					else if(actCode.equals("003") || actCode.equals("009") || actCode.equals("011") || actCode.equals("100") || actCode.equals("101")) 
					{
						fercoStatus = "R";
						fercoRemarks = actCode + " - Receiver Verification Failed";
						//remitAPIRespDTO.setErrorCode("4055");
						remitAPIRespDTO.setErrorMessage("Receiver Verification Failed");
						remitAPIRespDTO.setStatus("F");
						
						return remitAPIRespDTO;
					}
					else
					{
						fercoStatus = "U";
					}
				}
				else
				{
					fercoStatus = "NA";
				}
			}*/
			
			// code commented by darshana no need to check keyword agin in daemon
			/*if(keywordStatus.equals("P"))
			{
				SiteValidations siteValidation = new SiteValidations();	
				
				ArrayList keywordsResult = new ArrayList();
				
				try
				{
					keywordsResult = siteValidation.validateCorpKeyWordMatch(recvAPIReqDto.getFirstName(),recvAPIReqDto.getLastName());
				}
				catch(Throwable t)
				{
					Logger.log("API_Receiver : \n result "+keywordsResult.size(), "API_Receiver.java", "API_Receiver", t, Logger.CRITICAL,recvAPIReqDto.getGroupId());
				}
				
				//if((false == siteValidation.validateCorpKeyWord("firstName","firstName",recvAPIReqDto.getFirstName())) || (false == siteValidation.validateCorpKeyWord("lastName","lastName",recvAPIReqDto.getLastName())))
				if((null != keywordsResult && keywordsResult.size() > 0))
				{	
					matchedKeyword = "";
					
					for (int i = 0; i < keywordsResult.size(); i++) 
					{
						String temp1[] = ((String[])keywordsResult.get(i));
						
						String keywordMatch = temp1[0] == null ? "": temp1[0];
						
						matchedKeyword = matchedKeyword + keywordMatch +"~";
					}
					
					//status = "U";//P
					keywordStatus = "F";
				}
				else
				{
					//status = "V";
					keywordStatus = "S";
				}
			}*/

			if("ICA".equals(recvAPIReqDto.getGroupId()))
			{
				ageStatus = "NA";
			}
			
			if("IUK".equals(recvAPIReqDto.getGroupId()))
			{
				nameMismatchStatus = "NA";
			}
			
			if((cdciStatus.equals("S") || cdciStatus.equals("NA")) && (fiStatus.equals("S") || fiStatus.equals("NA")) &&  (fercoStatus.equals("Y") || fercoStatus.equals("NA")) && (keywordStatus.equals("S") || keywordStatus.equals("NA")) && (nameMismatchStatus.equals("S") || nameMismatchStatus.equals("NA")) && (ageStatus.equals("S") || ageStatus.equals("NA")) && (WTRStatus.equals("S") || WTRStatus.equals("NA")))
			{
				status = "V";
			}
			
			if((impsStatus.equals("S") || impsStatus.equals("NA")) && (fercoStatus.equals("Y") || fercoStatus.equals("NA")) && (keywordStatus.equals("S") || keywordStatus.equals("NA")) && (nameMismatchStatus.equals("S") || nameMismatchStatus.equals("NA")) && (ageStatus.equals("S") || ageStatus.equals("NA")) && (WTRStatus.equals("S") || WTRStatus.equals("NA")))
			{
				status = "V";
			}
			
			if(cdciStatus.equals("R") || impsStatus.equals("R") || fercoStatus.equals("R") || keywordStatus.equals("R") || fiStatus.equals("R")  || ageStatus.equals("R") || nameMismatchStatus.equals("R") || WTRStatus.equals("R"))
			{
				status = "R";
			}
			
			//sender name match with bene name
			/*String senderFirstName = "",senderLastname = "";
			
			//get userDetails
			ArrayList sender = new ArrayList<>();
			
			try
			{
				sender = usrCntrl.getUserDetailsFromUserId(recvAPIReqDto.getGroupId(), recvAPIReqDto.getUserId());
			}
			catch(Throwable t)
			{	
				Logger.log( "4003 Error in getUserDetailsFromUserId()  ", "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL,recvAPIReqDto.getGroupId());
			}	
			
			if(sender != null && sender.size() > 0)
			{
				RGUtil.decryptRowData(sender, 8, 10);
				
				String[] senderData = (String[])sender.get(0);
				
				senderFirstName = senderData[8] == null ? "" : senderData[8];
				senderLastname = senderData[10] == null ? "" : senderData[10];
			}
			// sender account name match for relationship
			if(!(senderFirstName.equalsIgnoreCase(recvAPIReqDto.getFirstName()) || senderFirstName.equalsIgnoreCase(recvAPIReqDto.getLastName())) || !(senderLastname.equalsIgnoreCase(recvAPIReqDto.getFirstName()) || senderLastname.equalsIgnoreCase(recvAPIReqDto.getLastName())))
			{						
				double matchPercentage = 0.0;
				
				try 
				{
					matchPercentage = grpCntrl.getNameMatchPercentage(recvAPIReqDto.getGroupId());
				} 
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in getNameMatchPercentage()  ", "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL,groupId);
				}
				
				double matchPercent = 0.0;

				if(matchPercentage <= 100)
				{
					matchPercent = NameMatch.getMaxPercentMatch((senderFirstName + " " + senderFirstName), (recvAPIReqDto.getFirstName() + " " + recvAPIReqDto.getLastName()));
					
					if(matchPercent < matchPercentage)
				 	{
						recvAPIReqDto.setRelationship(recvAPIReqDto.getRelationship());
				 	}
					else 
					{
						recvAPIReqDto.setRelationship("SELF");
						recvAPIReqDto.setReceiverType("SELF");
					}
				}
				else
				{
					recvAPIReqDto.setRelationship(recvAPIReqDto.getRelationship());
				}
			}
			else
			{
				recvAPIReqDto.setRelationship("SELF");
				recvAPIReqDto.setReceiverType("SELF");
			}
			
			//sender name match with bene name end
			
			if(null != accType && !"".equals(accType))
			{
				recvAPIReqDto.setAccountType(accType);
			}
			
			*/
			// commented by darshana no need to match bene name again and update this is audit issue
			
			Logger.log("prevStatus :"+prevStatus +": status :"+status+" for userid :"+userId+" and nickname :"+nickName, "ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, groupId);
			
			// update receiver status
			
			if(!status.equals(prevStatus))
			{
				int updateresult = -1;
				
				ArrayList recvData = new ArrayList();
				
				recvData.add(groupId);
				recvData.add(userId);
				recvData.add(nickName);
				recvData.add(status);
				recvData.add(recvAPIReqDto.getAccountType());
				recvData.add(recvAPIReqDto.getRelationship());
				recvData.add(recvAPIReqDto.getReceiverType());
				recvData.add(schemeCode);
				recvData.add(recvAPIReqDto.getDob());
				
				try 
				{
					updateresult  =	receiverCntrl.modifyReceiverDetails(recvData);
				} 
				catch (Throwable t) 
				{
					Logger.log("Error in modifyReceiverDetails ", "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL, groupId);
				}
				
				Logger.log("update verification status updateresult :"+updateresult+" for userid :"+userId+" and nickname :"+nickName, "ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, groupId);
				
				//update Receiver KYC details
				ArrayList<String> recvKycData = new ArrayList<>();
				int updateResult = -1;
				try
				{
					recvKycData.add(groupId);
					recvKycData.add(userId);
					recvKycData.add(nickName);
					recvKycData.add("3");
					recvKycData.add(cdciStatus);//4
					recvKycData.add(impsStatus);//5
					recvKycData.add(fiStatus);//6
					recvKycData.add(fercoStatus);//7
					recvKycData.add(ageStatus);	//8
					recvKycData.add(cdciRemarks);//9
					recvKycData.add(impsReparks);//10
					recvKycData.add(fiRemarks);//11
					recvKycData.add(fercoRemarks);//12
					recvKycData.add(trn);//13
					recvKycData.add(ageRemarks);//14
					recvKycData.add(keywordStatus);//15
					recvKycData.add("");//16
					recvKycData.add(""+nameMatchPercent);//17
					recvKycData.add(matchedKeyword);//18
					recvKycData.add("");//19
					recvKycData.add("");//20
					recvKycData.add("");//21
					recvKycData.add("");//22
					recvKycData.add("");//23
					recvKycData.add("");//24
					recvKycData.add("");//25
					recvKycData.add("");//26
					
					updateResult  = receiverCntrl.updateReceiverKYC(recvKycData);
				}
				catch(Throwable t)
				{	
					Logger.log( "4003 Error in updateReceiverKYC()  ", "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL, groupId);
				}
	
				Logger.log("updateResult :"+updateResult+" for userid :"+userId+" and nickname :"+nickName, "ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, groupId);
			}
			else
			{
				Logger.log("prevStatus and current status are same for userid :"+userId+" and nickname :"+nickName, "ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO, groupId);
			}
			/*remitAPIRespDTO.setCdciStatus(cdciStatus);
			remitAPIRespDTO.setImpsStatus(impsStatus);
			remitAPIRespDTO.setFiStatus(fiStatus);
			remitAPIRespDTO.setFercoStatus(fercoStatus);
			remitAPIRespDTO.setAgeStatus(ageStatus);
			
			remitAPIRespDTO.setStatus("S");
			remitAPIRespDTO.setMessage("Receiver Verified Successfully");*/
		}
		
		return "true";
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "FircosoftContinuityWrite.java", "FircosoftContinuityWrite", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL, groupId);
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
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "ReceiverDaemon.java", "ReceiverDaemon", null, Logger.INFO,((String)grpArr[i]));
					
					ReceiverDaemon recvDaemon = new ReceiverDaemon();
					
					recvDaemon.verifyAddedReceiver((String)grpArr[i]);
				}
			}
				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "ReceiverDaemon.java", "ReceiverDaemon", t, Logger.CRITICAL);
		}
	}
}
