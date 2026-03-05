package com.api.remitGuru.component.util;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;

import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RGUserController;

public class DailyRateAlertDaemon {
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	StringBuffer logger = new StringBuffer("");
	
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public void proccessEOD() 
	{		
		String daemon = "0";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "DailyRateAlertDaemon.java","DailyRateAlertDaemon", null, Logger.INFO,((String)grpArr[i]));
				
					DailyRateAlertDaemon dailyRateAlertDaemon = new DailyRateAlertDaemon();
					
					if("IFR".equals((String)grpArr[i]) || "SCB".equals((String)grpArr[i]) || "RXM".equals((String)grpArr[i]))
						dailyRateAlertDaemon.callDailyRateAlert((String)grpArr[i]);
				}
			}				
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "DailyRateAlertDaemon.java","DailyRateAlertDaemon", t, Logger.CRITICAL);
		}
	}

	private void callDailyRateAlert(String groupId) 
	{
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
		String datetime = bartDateFormat.format(currdt);
		
		try
		{
			Logger.log("Daemon started at :" + datetime+": for groupId : "+groupId, "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", null, Logger.INFO, groupId);
			
			ArrayList daemonResult = new ArrayList();
			String daemonStatus = "0", daemonIsActive = "N";

			try
			{
				daemonResult = checkDaemonStatus(groupId, "MY_DAILY_EXCHANGE_RATE_DAEMON");
			}
			catch(Exception e)
			{
				Logger.log("checkDaemonStatus() >> Exception in checking Daemon Status groupId : "+groupId, "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", e, Logger.CRITICAL, groupId);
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

			Logger.log("MY_DAILY_EXCHANGE_RATE_DAEMON Daemon() >> Status " + daemonStatus + " MY_DAILY_EXCHANGE_RATE_DAEMON Daemon Active " + daemonIsActive, "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", null, Logger.INFO, groupId);

			if(daemonStatus.equals("1") && daemonIsActive.equals("Y"))
			{
				try
				{
					ArrayList userDistinctComboData = new ArrayList();
					
					userDistinctComboData = getUserExchangeRateData(groupId);
					
					if(null != userDistinctComboData && userDistinctComboData.size() >0)
					{
						RGUserController rgUserCntrl = new RGUserController();
						int mailCount = 0;
						
						for(int j=0; j<userDistinctComboData.size(); j++)
						{
							String temp[] = (String[]) userDistinctComboData.get(j);
							ArrayList<Object> params		= new ArrayList<Object>();
							ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
							ArrayList getExchangeRateValues = new ArrayList();
	
							params.add(temp[0] == null ? "" : temp[0]);//groupId
							paramTypes.add(0);
							params.add(EnvProperties.getPropertyValue("AGENCYID_"+temp[0]));//agencyId
							paramTypes.add(0);
							params.add(temp[1] == null ? "" : temp[1]);//sendCountryCode
							paramTypes.add(0);
							params.add(temp[2] == null ? "" : temp[2]);//sendCurrencyCode
							paramTypes.add(0);
							params.add(temp[3] == null ? "" : temp[3]);//recvCountryCode
							paramTypes.add(0);
							params.add(temp[4] == null ? "" : temp[4]);//recvCurrencyCode
							paramTypes.add(0);
							
							params.add(temp[0] == null ? "" : temp[0]);//groupId
							paramTypes.add(0);
							params.add(temp[1] == null ? "" : temp[1]);//sendCountryCode
							paramTypes.add(0);
							params.add(temp[2] == null ? "" : temp[2]);//sendCurrencyCode
							paramTypes.add(0);
							params.add(temp[3] == null ? "" : temp[3]);//recvCountryCode
							paramTypes.add(0);
							params.add(temp[4] == null ? "" : temp[4]);//recvCurrencyCode
							paramTypes.add(0);
							params.add(temp[5] == null ? "" : temp[5]);//sendModeCode
							paramTypes.add(0);
							params.add(temp[6] == null ? "" : temp[6]);//programCode hardcode need to get from param
							paramTypes.add(0);
	
							params.add(temp[0] == null ? "" : temp[0]);//groupId
							paramTypes.add(0);
							params.add(temp[1] == null ? "" : temp[1]);//sendCountryCode
							paramTypes.add(0);
							params.add(temp[2] == null ? "" : temp[2]);//sendCurrencyCode
							paramTypes.add(0);
							params.add(temp[3] == null ? "" : temp[3]);//recvCountryCode
							paramTypes.add(0);
							params.add(temp[4] == null ? "" : temp[4]);//recvCurrencyCode
							paramTypes.add(0);
							params.add(temp[5] == null ? "" : temp[5]);//sendModeCode
							paramTypes.add(0);
							params.add(temp[6] == null ? "" : temp[6]);//programCode
							paramTypes.add(0);
	
							try
							{
								getExchangeRateValues = rgUserCntrl.getRepositoryItemsFromFile("DERA_MAIL_QRY",params,paramTypes, groupId);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getRepositoryItemsFromFile", "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", t, Logger.CRITICAL, groupId);
							}
							
							if(getExchangeRateValues != null && getExchangeRateValues.size() > 0)
							{
								DecimalFormat df = new DecimalFormat("0.00");
								for (int k=1; k<getExchangeRateValues.size(); k++)
								{
									String[] exTemp = (String[]) getExchangeRateValues.get(k);
									String conversionRate	= exTemp[17] == null ? "" : exTemp[17];
									String sendModeCode		= exTemp[8] == null ? "" : exTemp[8];
									String userAmount 		= exTemp[28] == null ? "1000" : exTemp[28];
									
									boolean mailSendFlag 	= false;
									
									if(!"".equals(conversionRate))
										mailSendFlag = true;
									
									Logger.log("Loginid : " + exTemp[1] +  "\nmailSendFlag : "+mailSendFlag +"\nDouble.parseDouble(conversionRate) : "+Double.parseDouble(conversionRate), "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", null, Logger.INFO, groupId);
	
									if(mailSendFlag)
									{	
										ArrayList userData = new ArrayList();
										try
										{ 
											userData = rgUserCntrl.getUserDetails(exTemp[0],exTemp[1]);
										}
										catch(Throwable t)
										{
											Logger.log("Error in getUserDetails", "DailyRateAlertDaemon.jsp", "DailyRateAlertDaemon", t, Logger.CRITICAL);
										}
	
										int userResult=-1;
	
										try
										{
											userResult = updateUserExchangeRate("Y", exTemp[0], exTemp[1], exTemp[2], conversionRate);//groupCurrRateCntrl
										}
										catch(Throwable t)
										{
											Logger.log("ERROR IN updateUserExchangeRate", "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", t, Logger.CRITICAL, groupId);
										}
										
										Logger.log("userResult :"+userResult, "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", null, Logger.INFO);
										
										String name ="";
										if(userData != null && userData.size() > 0)
										{
											String[] temp1 = (String[]) userData.get(0);
											name = temp1[8];
										}
										
										String sendAmount = "";
										if(!"".equals(conversionRate))
										{
											sendAmount = ""+(Double.parseDouble(""+(Double.parseDouble(conversionRate) * Double.parseDouble(userAmount))));
										}
										
										EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
										
										EventHandler eh = new EventHandler();
										eh.setGroupId(exTemp[0]);
										eh.setLoginId(exTemp[1]);
										eh.setUserId(exTemp[1]);
										Logger.log("Loginid : " + exTemp[1] + "\n exTemp[0] : " + exTemp[0] + "\n name : " + name + "\n exchangeRate : " + conversionRate, "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", null, Logger.INFO, groupId);
																				
										eh.setMailBody(exTemp[7]+" "+ df.format(Double.parseDouble(""+conversionRate)));
										eh.setMailBody2(sendAmount);
										eh.setStrId(encDec.encryptE((exTemp[1] == null ? "" : exTemp[1])+"~"+(exTemp[2] == null ? "" : exTemp[2])));
										
										if("CIP".equals(sendModeCode))
										{
											eh.setEventName("DERA_MAIL");
											eh.raiseEvent();
											
											eh.setEventName("DERA_SMS");
											eh.raiseEvent();
											mailCount++;
										}
										
										if("ACH".equals(sendModeCode))
										{
											eh.setEventName("DERA_ACH_MAIL");
											eh.raiseEvent();
											
											eh.setEventName("DERA_ACH_SMS");
											eh.raiseEvent();
											mailCount++;
										}
									}
								}
							}
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("ERROR in sendRateAlertNotification", "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", t, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				Logger.log("Check MY_DAILY_EXCHANGE_RATE_DAEMON Daemon Status ....................:: " + daemonStatus+" Payment Daemon Active ....................:: " + daemonIsActive, "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", null, Logger.INFO, groupId);
			}
			
			Logger.log("Daemon for groupId :"+groupId+": stopped at :" + datetime+":", "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("ERROR in sendRateAlertNotification", "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", t, Logger.CRITICAL, groupId);
		}
	}

	public ArrayList getUserExchangeRateData(String groupId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();		

		query.append(" SELECT   DISTINCT                    ");
		query.append("		a.groupId,			 			");
		query.append("		a.sendCountryCode,			 	");
		query.append("		a.sendCurrencyCode,			 	");
		query.append("		a.recvCountryCode,			 	");
		query.append("		a.recvCurrencyCode,			 	");
		query.append("		a.sendModeCode,			 		");
		query.append("		a.programCode,		 			");
		query.append("		a.sendAmount			 		");
		
		query.append(" FROM							 		");
		query.append("	UserExchangeRate a,GroupMaster b	");
		query.append(" WHERE					     		");
		query.append("		a.groupId = ?		        	");
		query.append(" AND	a.isActive = 'Y'		      	");
		query.append(" AND	a.groupId = b.groupId       	");
		query.append(" AND	b.isActive ='Y'         		");
		query.append(" AND	a.expiryDate >= CONVERT(VARCHAR, GETDATE(), 102)	");
		query.append(" AND	a.exchangeRate = 0.00			");
		query.append(" AND	CONVERT(VARCHAR, GETDATE(),108) BETWEEN '11:00:00' AND '12:00:00'	"); //trigger time @11 for every specific country
		query.append(" AND	(a.updatedDate IS NULL OR (a.updatedDate IS NOT NULL AND CONVERT(date, a.updatedDate, 102) != CONVERT(date, GETDATE(), 102)))	"); //to avoid repeat data
			
		query.append(" ORDER BY a.groupId ASC         		");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getUserExchangeRateData", "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return result;
	}
	
	public int updateUserExchangeRate(String isActive,String groupId,String loginId,String userExRateId, String conversionRate)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 				= -1;
		
		try
		{		
			updQry.append(" UPDATE UserExchangeRate SET		");
			updQry.append("		isActive	= ?,			");
			updQry.append("		conversionRate	= ?,		");
			updQry.append("		updatedBy	= -7,			");
			updQry.append("		updatedUlId	= -33,			");
			updQry.append("		updatedDate		= GETDATE()	");
			updQry.append("	WHERE 							");
			updQry.append("		groupId			= ?			");	
			updQry.append("	AND	loginId			= ?			");	
			updQry.append("	AND	userExRateId	= ?			");	
			updQry.append("	AND	isActive		= 'Y'		");	
			
			params.add(isActive);
			paramTypes.add(0);
			params.add(conversionRate);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(loginId);
			paramTypes.add(0);
			params.add(userExRateId);
			paramTypes.add(0);

			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateUserExchangeRate", "DailyRateAlertDaemon.java", "DailyRateAlertDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		}
		finally
		{
			updQry	   = null;
			params     = null;
			paramTypes = null;
		}		
		return updateResult;
	}
}
