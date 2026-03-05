package com.api.remitGuru.component.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.oneRemit.daemon.DealBookedTransactionProcessDaemon;
import com.api.oneRemit.webapi.entity.RateRequestDTO;
import com.api.oneRemit.webapi.service.GroupExchangeRateUtil;
import com.api.remitGuru.component.domain.RPTransactions;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.DealBookingController;
import com.api.remitGuru.web.controller.EODController;
import com.api.remitGuru.web.controller.GroupController;
import com.api.remitGuru.web.controller.RGUserController;

public class Daemon5Jobs {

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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	/********To send rate alert notification started****/
	
	public void sendRateAlertNotification(String groupId)
	{
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
		String datetime = bartDateFormat.format(currdt);
		try
		{
			Logger.log("Daemon started at :" + datetime+": for groupId : "+groupId, "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, groupId);
			
			ArrayList daemonResult = new ArrayList();
			String daemonStatus = "0", daemonIsActive = "N";

			try
			{
				daemonResult = checkDaemonStatus(groupId, "MY_EXCHANGE_RATE_DAEMON");
			}
			catch(Exception e)
			{
				Logger.log("executePostIftForNeftDaemon() >> Exception in checking Daemon Status groupId : "+groupId, "Daemon5Jobs.java", "Daemon5Jobs", e, Logger.CRITICAL, groupId);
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

			Logger.log("MY_EXCHANGE_RATE_DAEMON Daemon() >> Status " + daemonStatus + " MY_EXCHANGE_RATE_DAEMON Daemon Active " + daemonIsActive, "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, groupId);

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
								getExchangeRateValues = rgUserCntrl.getRepositoryItemsFromFile("MERA_MAIL_QRY",params,paramTypes, groupId);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getRepositoryItemsFromFile", "Daemon5Jobs.jsp", "Daemon5Jobs", t, Logger.CRITICAL, groupId);
							}
							
							if(getExchangeRateValues != null && getExchangeRateValues.size() > 0)
							{
								DecimalFormat df = new DecimalFormat("0.00");
								for (int k=1; k<getExchangeRateValues.size(); k++)
								{
									String[] exTemp = (String[]) getExchangeRateValues.get(k);
									String conversionRate	= exTemp[17];
									String exchangeRate	= exTemp[11];
									String totalSpread	= exTemp[18];
									String sendModeCode	= exTemp[8] == null ? "" : exTemp[8];
									String userAmount 	= "1000";
									
									if("IFR".equals(groupId))
										userAmount = exTemp[28] == null ? "1000" : exTemp[28];
									
									boolean mailSendFlag = false;
									
									if("IUK".equals(groupId))
									{
										conversionRate = setMinConversionRate(exTemp, 2);
									}
	
									Logger.log("started conversionRate :" + conversionRate, "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, groupId);
								
									//Conversion rate after applying the total spread
									
									//conversionRate = String.valueOf(Double.parseDouble(conversionRate) - (Double.parseDouble(conversionRate) * Double.parseDouble(totalSpread)));
									
									Logger.log("exTemp[9] :" + exTemp[9] +": exTemp[8] :" + exTemp[8] +": exTemp[19] :" + exTemp[19]  +": spread exTemp[18] :" + exTemp[18] +": exTemp[27] :"+exTemp[27]+":", "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, groupId);
									
									DecimalFormat dfExRate = new DecimalFormat("#.00###");
									
									if(exTemp[27].equalsIgnoreCase("N"))
									{
										Logger.log("inside if 1", "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, groupId);
										
										if(exTemp[19].equalsIgnoreCase("F"))
										{
											Logger.log("inside if 2", "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, groupId);
											
											conversionRate	= dfExRate.format(Double.parseDouble("" + conversionRate) - Double.parseDouble("" +totalSpread));
										}
										else 
										{
											Logger.log("inside if 3", "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, groupId);
											
											conversionRate = String.valueOf(Double.parseDouble(""+conversionRate) - (Double.parseDouble(""+conversionRate) * Double.parseDouble(""+totalSpread)));
										}
									}
									else
									{
										Logger.log("inside else 1", "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, groupId);
										
										
										if(exTemp[19].equalsIgnoreCase("F"))
										{
											Logger.log("inside else 2", "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, groupId);
											
											
											conversionRate	= dfExRate.format(Double.parseDouble("" + conversionRate) + Double.parseDouble("" +totalSpread));
										}
										else 
										{
											Logger.log("inside else 3", "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, groupId);
											
											
											conversionRate = String.valueOf(Double.parseDouble(""+conversionRate) + (Double.parseDouble(""+conversionRate) * Double.parseDouble(""+totalSpread)));
										}
									}
					
									if(conversionRate.substring(conversionRate.indexOf('.')+1,conversionRate.length()).length() > 2)
									{
										conversionRate = conversionRate.substring(0,conversionRate.indexOf('.')+3);
									}
									
									Logger.log("substring conversionRate conversionRate :"+conversionRate+": exTemp[16] :"+exTemp[16], "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, groupId);
									
									
									RateRequestDTO rateObj = new RateRequestDTO();
									GroupExchangeRateUtil grpExUtil =  new GroupExchangeRateUtil();
									rateObj = grpExUtil.computeExRate(groupId);

									ArrayList<Map<String, String>> obj = rateObj.getDetails();
									Map<String, String> conversionrate = null;
									conversionrate = obj.get(0);
									
									String finalRate = conversionrate.get("exchangerate");
									
									if("IFR".equalsIgnoreCase(groupId) || "C2R".equalsIgnoreCase(groupId))
										finalRate = conversionRate;
									
									Logger.log("finalRate :"+finalRate, "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, groupId);
									
									if(Double.parseDouble(exchangeRate) <= Double.parseDouble(finalRate) && exTemp[16].equals("G"))
									{
										mailSendFlag = true;
									}
									else if(Double.parseDouble(exchangeRate) >= Double.parseDouble(finalRate) && exTemp[16].equals("L"))
									{
										mailSendFlag = true;
									}
									Logger.log("Loginid : " + exTemp[1] +  "\nmailSendFlag : "+mailSendFlag +"\nDouble.parseDouble(exchangeRate) : "+Double.parseDouble(exchangeRate)+"\nDouble.parseDouble(conversionRate) : "+Double.parseDouble(conversionRate), "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, groupId);
	
									if(mailSendFlag)
									{	
										ArrayList userData = new ArrayList();
										try
										{ 
											userData = rgUserCntrl.getUserDetails(exTemp[0],exTemp[1]);
										}
										catch(Throwable t)
										{
											Logger.log("Error in getUserDetails", "Daemon5Jobs.jsp", "Daemon5Jobs", t, Logger.CRITICAL);
										}
	
										int userResult=-1;
	
										try
										{
											userResult = updateUserExchangeRate("N", exTemp[0], exTemp[1], exTemp[2], finalRate);//groupCurrRateCntrl
										}
										catch(Throwable t)
										{
											Logger.log("ERROR IN updateUserExchangeRate", "Daemon5Jobs.jsp", "Daemon5Jobs", t, Logger.CRITICAL, groupId);
										}
										
										Logger.log("userResult :"+userResult, "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO);
										
										String name ="";
										if(userData != null && userData.size() > 0)
										{
											String[] temp1 = (String[]) userData.get(0);
											name = temp1[8];
										}
										
										EventHandler eh = new EventHandler();
										eh.setGroupId(exTemp[0]);
										eh.setLoginId(exTemp[1]);
										eh.setUserId(exTemp[1]);
										Logger.log("Loginid : " + exTemp[1] + "\n exTemp[0] : " + exTemp[0] + "\n name : " + name + "\n exchangeRate : " + exchangeRate, "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, groupId);
										
										/*eh.setMailBody("Dear "+name+", \n\nAs per your request, we are glad to inform you that the rate has now touched your desired level of "+
												exTemp[7]+" "+df.format(Double.parseDouble(""+exchangeRate))+" \nSo you can send money now by clicking "+
												//httpsecure+"home?mktId=remit-rate&pageId=3&mid="+user_info.getUserId()+
												"\n\nRegards,\nICICI Team");*/
										
										String sendAmount = "";
										
										if(!"".equals(exchangeRate))
										{
											sendAmount = ""+(Double.parseDouble(""+(Double.parseDouble(conversionRate) * Double.parseDouble(userAmount))));
										}
										
										EncryptionDecryption2 encDec = EncryptionDecryption2.getEncryptionDecryption();
										
										eh.setMailBody(exTemp[7]+" "+ df.format(Double.parseDouble(""+exchangeRate)));
										eh.setMailBody2(sendAmount);
										eh.setRpId(df.format(Double.parseDouble(""+conversionRate)));
										eh.setStrId(encDec.encryptE((exTemp[1] == null ? "" : exTemp[1])+"~"+(exTemp[2] == null ? "" : exTemp[2])));
										
										if("IFR".equals(groupId))
										{
											if("CIP".equals(sendModeCode))
											{
												eh.setEventName("MERA_MAIL");
												eh.raiseEvent();
												
												eh.setEventName("MERA_SMS");
												eh.raiseEvent();
												mailCount++;
											}
											
											if("ACH".equals(sendModeCode))
											{
												eh.setEventName("MERA_ACH_MAIL");
												eh.raiseEvent();
												
												eh.setEventName("MERA_ACH_SMS");
												eh.raiseEvent();
												mailCount++;
											}
										}
										else
										{
											eh.setEventName("MERA_MAIL");
											eh.raiseEvent();
											
											eh.setEventName("MERA_SMS");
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
					Logger.log("ERROR in sendRateAlertNotification", "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, groupId);
				}
			}
			else
			{
				Logger.log("Check MY_EXCHANGE_RATE_DAEMON Daemon Status ....................:: " + daemonStatus+" Payment Daemon Active ....................:: " + daemonIsActive, "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, groupId);
			}
			
			Logger.log("Daemon for groupId :"+groupId+": stopped at :" + datetime+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("ERROR in sendRateAlertNotification", "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, groupId);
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
		query.append("		a.programCode,			 		");
		query.append("		a.sendAmount			 		");
		
		query.append(" FROM							 		");
		query.append("	UserExchangeRate a,GroupMaster b	");
		query.append(" WHERE					     		");
		query.append("		a.groupId = ?		        	");
		query.append(" AND	a.isActive = 'Y'		      	");
		query.append(" AND	a.groupId = b.groupId       	");
		query.append(" AND	b.isActive ='Y'         		");
		query.append(" AND	a.expiryDate >= CONVERT(VARCHAR, GETDATE(), 102)	");
		
		if("IFR".equals(groupId))
			query.append(" AND	a.exchangeRate != 0.00     ");
		
		query.append(" ORDER BY a.groupId ASC         		");

		params.add(groupId);
		paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCountryDetails", "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL,groupId);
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
			Logger.log("Error in updateUserExchangeRate", "GroupCurrencyRateController.java", "GroupCurrencyRateController", t, Logger.CRITICAL);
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
	
	public int updateTransactionStatusTo107(String groupId, String coolingTime)
	{ 
		ArrayList<Object> params					= new ArrayList<Object>();
		ArrayList<Integer> paramTypes				= new ArrayList<Integer>();
		StringBuffer updQry		                    = new StringBuffer();	
		int updateResult 				= -1;
		String currentdatetime = SQLRepository.getCurrentDatetime(groupId);
		
		try
		{		
			updQry.append(" UPDATE transactionStatusDetails SET		");
			updQry.append("		statusCode				= '107',	");
			updQry.append("		updatedBy				=  '-7',	");
			updQry.append("		updatedDate				= " + currentdatetime + "		");
			updQry.append("	WHERE rgtn IN (								");
			updQry.append("	select a.rgtn from transactions a, TransactionStatusDetails b 							");	
			updQry.append("	WHERE 							");
			updQry.append("	 a.rgtn = b.rgtn				");	
			updQry.append("	and b.statusCode = '101'		");	
			updQry.append("	and a.branchId = '0'			");	
			updQry.append("	and a.sendModeCode = 'ACH'		");	
			updQry.append("	and a.programCode <> 'FERSB'	");	//cooling period not required for Same Bank txn
			updQry.append("	and a.sendGroupId = ?			");	
			updQry.append("	and DATEADD(minute, -"+coolingTime+", GETDATE()) > a.bookingDate)	");	
			
			params.add(groupId);
			paramTypes.add(0);
		
			updateResult = repository.executeQuery(updQry, params, paramTypes,groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTransactionStatusTo107", "GroupCurrencyRateController.java", "GroupCurrencyRateController", t, Logger.CRITICAL);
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
	
	public int updateCredenceConvRate(ArrayList formData, String credRate)
	{      
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer updQry 			= new StringBuffer();
		int updateResult    			= -1;

		try
		{
			updQry.append(" UPDATE  GroupCurrencyRate SET				");
			updQry.append("		conversionRate			= ? ,			"); //conversionRate
			updQry.append("		interimSendconvRate		= ? ,			"); //interimSendconvRate
			updQry.append("		interimRecvconvRate		= ? ,			"); //interimRecvconvRate
			updQry.append("		updatedBy				= ? ,			"); //updatedBy
			updQry.append("		updatedUlId				= '-33',		"); //updatedUlId
			updQry.append("		updatedDate				= GETDATE()		");
			updQry.append("	WHERE 										");
			updQry.append("		sendCountryCode		= ?					"); //sendCountryCode
			updQry.append("	AND	sendCurrencyCode	= ?					"); //sendCurrencyCode
			updQry.append("	AND	recvCountryCode		= ?					"); //recvCountryCode
			updQry.append("	AND	recvCurrencyCode	= ?					"); //recvCurrencyCode
			//updQry.append("	AND	conversionRate		<> ?				"); //conversionRate
			updQry.append("	AND	groupId				= ?					"); //groupId
			//updQry.append("	AND	recordstatus = 'A'						");
			
			updQry.append("	AND	programCode	 <> 'NLIFER'				"); //groupId
			
			params.add(credRate);//conversionRate
			paramTypes.add(0);
			params.add((String)formData.get(7));//interimSendconvRate
			paramTypes.add(0);
			params.add((String)formData.get(8));//interimRecvconvRate
			paramTypes.add(0);
			params.add((String)formData.get(1));//updatedBy
			paramTypes.add(0);
			//params.add((String)formData.get(3));//updatedUlId
			//paramTypes.add(0);
			params.add((String)formData.get(2));//sendCountryCode
			paramTypes.add(0);
			params.add((String)formData.get(3));//sendCurrencyCode
			paramTypes.add(0);
			params.add((String)formData.get(4));//recvCountryCode
			paramTypes.add(0);
			params.add((String)formData.get(5));//recvCurrencyCode
			paramTypes.add(0);
			//params.add(credRate);//conversionRate
			//paramTypes.add(0);
			params.add((String)formData.get(0));//groupId
			paramTypes.add(0);
			
			Logger.log("updateCredenceConvRate :"+updQry.toString()+": params :"+params+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, (String)formData.get(0));
			updateResult = repository.executeQuery(updQry, params, paramTypes, (String)formData.get(0));			
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateCredenceConvRate", "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, (String)formData.get(0));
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
	
	/********To send rate alert notification started****/
	
	public void processDaemon()
	{
		String daemon = "1";
		
		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();
	
		String datetime = bartDateFormat.format(currdt);
		
		Daemon5Jobs daemon5 = new Daemon5Jobs();
		
		daemon5.logger.append("\nSummary --> Start time : " + datetime);
		
		String activeGroupIds = EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST") == null ? "" : EnvProperties.getPropertyValue("ACTIVE_GROUP_LIST");
		
		try
		{
			if(!activeGroupIds.equals(""))
			{
				String [] grpArr = activeGroupIds.split(",");
				for(int i=1 ; i < grpArr.length; i++)
				{
					Logger.log("Daemon started at : " + datetime+" for groupId : "+((String)grpArr[i]), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, ((String)grpArr[i]));
					String grpId = ((String)grpArr[i]);
					try
					{
						daemon = "1";
						sendRateAlertNotification(grpId);
						
						daemon = "2";
						
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting EODDaemon Daemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
					}
					
					int exchnageRateDecimals = 2, destAmtDecimals = 0, sendAmtRoundingOption = 0, sendAmtDecimals = 0,roundingOption = 0, txnCoolingTime = 0, exRateRoundingOption = 0;
					String liveRateFlag_M = "N", dealBookingFlag_M = "N"; 
					try
					{
						ArrayList groupServiceData = new ArrayList();
						GroupController grpCntrl 	= new GroupController();
						groupServiceData = grpCntrl.getGroupServiceList(grpId);
						
						if(groupServiceData != null && groupServiceData.size() > 0)
						{
							String[] temp = (String[])groupServiceData.get(0);
							
							exchnageRateDecimals = Integer.parseInt(temp[26] == null ? "2" : temp[26]);
							
							if("IUK".equals(grpId))
								exchnageRateDecimals = 4;
							
							destAmtDecimals		 = Integer.parseInt(temp[27] == null ? "0" : temp[27]);
							sendAmtRoundingOption= Integer.parseInt(temp[28] == null ? "0" : temp[28]);
							sendAmtDecimals		 = Integer.parseInt(temp[29] == null ? "0" : temp[29]);
							roundingOption  	 = Integer.parseInt(temp[8] == null ? "0" : temp[8]);
							liveRateFlag_M		 = temp[17] == null ? "N" : temp[17];
							dealBookingFlag_M	 = (temp[20] == null ? "N" : temp[20]);
							txnCoolingTime 		 =  Integer.parseInt(temp[31] == null ? "30" : temp[31]);
							exRateRoundingOption= Integer.parseInt(temp[38] == null ? "0" : temp[38]);
						}
					}
					catch(Throwable t)
					{	
						Logger.log("4003 Error in getGroupServiceList()  ", "Daemon5Jobs.java","Daemon5Jobs", t, Logger.CRITICAL, grpId);
					}
					
					Logger.log("decimal configuration exchnageRateDecimals : " + exchnageRateDecimals + " roundingOption : " + roundingOption + " liveRateFlag_M : " + liveRateFlag_M +  "  dealBookingFlag_M : " + dealBookingFlag_M, "Daemon5Jobs.java","Daemon5Jobs", null, Logger.DEBUG, grpId);
					
					ArrayList groupServiceCorData = new ArrayList();
					try
					{
						GroupController grpDmn 	= new GroupController();
						groupServiceCorData = grpDmn.getGroupServiceCorridorList(grpId);
					}
					catch(Throwable t)
					{	
						Logger.log("4003 Error in getGroupServiceCorridorList()", "Daemon5Jobs.java","Daemon5Jobs", t, Logger.CRITICAL, grpId);
					}
									
					// update transaction from 101 to 107 for canada
					if("ICA".equals(grpId) || "IUS".equals(grpId))
					{
						if(txnCoolingTime > 0)
						{
							int statusupdateResult  = -1;
							try
							{
								statusupdateResult = updateTransactionStatusTo107(grpId, ""+txnCoolingTime);
								
								Logger.log("updateTransactionStatusTo107 resp for grpId :"+((String)grpArr[i])+": statusupdateResult :"+statusupdateResult, "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, (String)grpArr[i]);
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateTransactionStatusTo107 for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
						}
						
						if("IUS".equals(grpId))
						{
							try
							{
								SendToPreFircoDaemon sendToPreFircoDaemon = new SendToPreFircoDaemon();
								sendToPreFircoDaemon.callProcessTransaction(grpId);
								
							}
							catch(Throwable t)
							{
								Logger.log("Error while calling updateTransactionStatusTo107 for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
							}
						}
					}
					
					ArrayList groupServiceData = new ArrayList<>();
					GroupController grpCntrl 	= new GroupController();
					try
					{
						groupServiceData = grpCntrl.getGroupServiceList(grpId);
					}
					catch(Throwable t)
					{	
						Logger.log( "4003 Error in getGroupServiceList()  ", "API_Receiver.java","Transactions", t, Logger.CRITICAL,grpId);
					}

					String dealBookingFlag = "N";
							
					if(groupServiceData != null && groupServiceData.size() > 0)
					{
						String[] temp = (String[])groupServiceData.get(0);

						dealBookingFlag		 = (temp[20] == null ? "N" : temp[20]);
					}
					
					if(dealBookingFlag.equals("Y"))
					{	
						try
						{
							String sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", interimFlag = "", interimCntCode = "", interimCurCode = "";
							ArrayList corridorDtls = new ArrayList();
							DealBookingController dbook = new DealBookingController();
							
							Logger.log("DealBookingController getGroupCorridorDtl grpId :"+grpId+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO);
							
							corridorDtls = dbook.getGroupCorridorDtl(grpId);
							
							if(null != corridorDtls && corridorDtls.size() >0)
							{
								for(int cd=0; cd<corridorDtls.size(); cd++)
								{
									String cdTemp[] = (String [])corridorDtls.get(cd);
									sendCountryCode = cdTemp[1] == null ? "" : cdTemp[1];
									sendCurrencyCode = cdTemp[2] == null ? "" : cdTemp[2];
									recvCountryCode = cdTemp[3] == null ? "" : cdTemp[3];
									recvCurrencyCode = cdTemp[4] == null ? "" : cdTemp[4];
									interimFlag = cdTemp[5] == null ? "" : cdTemp[5];
									interimCntCode = cdTemp[6] == null ? "" : cdTemp[6];
									interimCurCode = cdTemp[7] == null ? "" : cdTemp[7];
									
									Logger.log("Started rate and deal for group :"+grpId+": corridor sendCountryCode-recvCountryCode :"+sendCountryCode+"-"+recvCountryCode+": interimFlag :"+interimFlag+": interim corridor :"+interimCntCode+"-"+interimCurCode+": liveRateFlag_M :"+liveRateFlag_M+": dealBookingFlag_M :"+dealBookingFlag_M+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
									
									String liveRateFlag_S = "", liveRateFlag_I = "", liveRateFlag = "";
									String  dealBookingFlag_S = "", dealBookingFlag_I = "";
									dealBookingFlag = "";
									if(null != groupServiceCorData && groupServiceCorData.size() > 0)
									{
										for(int gcr=0; gcr < groupServiceCorData.size(); gcr++)
										{
											String []tmpGcr = (String [])groupServiceCorData.get(gcr);
											
											Logger.log("tmpGcr[0] :"+tmpGcr[0] +": tmpGcr[1] :"+tmpGcr[1] +  " sendCurrencyCode : " + sendCurrencyCode + " interimCurCode : "+ interimCurCode + " recvCurrencyCode : " + recvCurrencyCode, "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
											
											if(sendCurrencyCode.equals(tmpGcr[0]) && interimCurCode.equals(tmpGcr[1]))
											{
												liveRateFlag_S = tmpGcr[2];
												dealBookingFlag_S = tmpGcr[3];
											}
											if(interimCurCode.equals(tmpGcr[0]) && recvCurrencyCode.equals(tmpGcr[1]))
											{
												liveRateFlag_I = tmpGcr[2];
												dealBookingFlag_I = tmpGcr[3];
											}
											if(sendCurrencyCode.equals(tmpGcr[0]) && recvCurrencyCode.equals(tmpGcr[1]))
											{
												liveRateFlag = tmpGcr[2];
												dealBookingFlag = tmpGcr[3];
											}
										}
									}
									
									Logger.log("LiveRateFlag Value Check for grpId :"+grpId+": liveRateFlag_M :"+liveRateFlag_M+": liveRateFlag_S :"+liveRateFlag_S+": liveRateFlag_I :"+liveRateFlag_I+": liveRateFlag :"+liveRateFlag+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
									Logger.log("DealBookFlag Value Check for grpId :"+grpId+": dealBookingFlag_M :"+dealBookingFlag_M+": dealBookingFlag_S :"+dealBookingFlag_S+": dealBookingFlag_I :"+dealBookingFlag_I+": dealBookingFlag :"+dealBookingFlag+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
									
									if("Y".equals(liveRateFlag_M))
									{
										if("Y".equals(interimFlag)) 
										{
											String credRate_S = "", credRate_I = "";
											int insertCRTResult = -1;
											
											//send-interim rate block starts
											if("Y".equals(liveRateFlag_S)) 
											{
												try
												{
													String apiResp = "";
													HashMap<String,String> respFields = new HashMap<String,String>();
													
													ArrayList dealData = new ArrayList();
													dealData.add(grpId);
													dealData.add("-7");
													dealData.add(sendCountryCode);//sendCountryCode
													dealData.add(sendCurrencyCode);//sendCurrencyCode
													dealData.add(interimCntCode);//		recvCountryCode(interimCntCode)
													dealData.add(interimCurCode);//		recvCurrencyCode(interimCurCode)
													dealData.add("1");//sendAmount
													
													Integrations intgUtil = new Integrations();
													apiResp = intgUtil.credenceGetRateIntegration(dealData, grpId, respFields);
													
													credRate_S = respFields.get("rate") == null ? "" : respFields.get("rate");
													
													if(credRate_S.substring(credRate_S.indexOf('.')+1,credRate_S.length()).length() > exchnageRateDecimals)
													{
														credRate_S = credRate_S.substring(0,credRate_S.indexOf('.')+(exchnageRateDecimals+1));
													}
													
													Logger.log("Interim Send-interim Credence resp for grpId :"+grpId+": credRate_S :"+credRate_S+": respFields :" + respFields+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
												}
												catch(Throwable t)
												{
													Logger.log("Error while calling credenceGetRateIntegration in case of send-interim for groupId :"+grpId+" at Daemon :" + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, grpId);
												}
											}
											else if("N".equals(liveRateFlag_S))
											{
												//query to get weightBased rate
												if("Y".equals(dealBookingFlag_S))
												{
													try
													{
														/*ArrayList lotPostionData = new ArrayList();
														DealBooking dbookDmn 	= new DealBooking();
														
														ArrayList agencyData = new ArrayList();
														agencyData.add(grpId);
														agencyData.add(EnvProperties.getPropertyValue("AGENCYID_"+grpId));
														
														lotPostionData = dbookDmn.getWeightBasedRate(agencyData);
														
														if(lotPostionData != null && lotPostionData.size() > 0)
														{
															String[] tempAgn = (String[])lotPostionData.get(0);
															credRate_S = tempAgn[0] == null ? "" : tempAgn[0];
															if(credRate_S.substring(credRate_S.indexOf('.')+1,credRate_S.length()).length() > exchnageRateDecimals)
															{
																credRate_S = credRate_S.substring(0,credRate_S.indexOf('.')+(exchnageRateDecimals+1));
															}
														}*/
														
														ArrayList credRateData = new ArrayList();
														com.api.remitGuru.component.domain.Integrations intgDmn = new com.api.remitGuru.component.domain.Integrations();
														
														ArrayList crtData = new ArrayList();
														crtData.add(grpId);
														crtData.add(sendCountryCode);
														crtData.add(sendCurrencyCode);
														crtData.add(recvCountryCode);
														crtData.add(recvCurrencyCode);
														crtData.add("R");
														
														credRateData = intgDmn.getCredenceLiveRateData(crtData);
														if(null != credRateData && credRateData.size() >0)
														{
															String[] tmpCrt = (String[])credRateData.get(0);
															credRate_S = tmpCrt[1] == null ? "" : tmpCrt[1];
															if(credRate_S.substring(credRate_S.indexOf('.')+1,credRate_S.length()).length() > exchnageRateDecimals)
															{
																credRate_S = credRate_S.substring(0,credRate_S.indexOf('.')+(exchnageRateDecimals+1));
															}
														}
													}
													catch(Throwable t)
													{
														//credRate_S = "";
														Logger.log("Error while calling getWeightBasedRate() for grpId :"+grpId+":", "Daemon5Jobs.java","Daemon5Jobs", t, Logger.CRITICAL, grpId);
													}
												}
											}
											else
											{
												Logger.log("Received unexpected flag liveRate_S :"+liveRateFlag_S+": for grpId :"+grpId+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.CRITICAL, grpId);
											}
											
											if("Y".equals(liveRateFlag_I))
											{
												try
												{
													String apiResp = "";
													HashMap<String,String> respFields = new HashMap<String,String>();
													
													ArrayList dealData = new ArrayList();
													dealData.add(grpId);
													dealData.add("-7");
													dealData.add(interimCntCode);		//sendCountryCode(interimCntCode)
													dealData.add(interimCurCode);		//sendCurrencyCode(interimCurCode)
													dealData.add(recvCountryCode);		//recvCountryCode
													dealData.add(recvCurrencyCode);		//recvCurrencyCode
													dealData.add("1");//sendAmount
													
													Integrations intgUtil = new Integrations();
													apiResp = intgUtil.credenceGetRateIntegration(dealData, grpId, respFields);
													
													credRate_I = respFields.get("rate") == null ? "" : respFields.get("rate");
													
													if(credRate_I.substring(credRate_I.indexOf('.')+1,credRate_I.length()).length() > exchnageRateDecimals)
													{
														credRate_I = credRate_I.substring(0,credRate_I.indexOf('.')+(exchnageRateDecimals+1));
													}
													
													Logger.log("Interim Interim-Recv Credence resp for grpId :"+grpId+": credRate_I :"+credRate_I+": respFields :" + respFields+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
												}
												catch(Throwable t)
												{
													Logger.log("Error while calling credenceGetRateIntegration in case of interim-recv for groupId :"+grpId+" at Daemon :" + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, grpId);
												}
											}
											else if("N".equals(liveRateFlag_I))
											{
												//query to get weightBased rate
												if("Y".equals(dealBookingFlag_I))
												{
													try
													{
														/*ArrayList lotPostionData = new ArrayList();
														DealBooking dbookDmn 	= new DealBooking();
														
														ArrayList agencyData = new ArrayList();
														agencyData.add(grpId);
														agencyData.add(EnvProperties.getPropertyValue("AGENCYID_"+grpId));
														
														lotPostionData = dbookDmn.getWeightBasedRate(agencyData);
														
														if(lotPostionData != null && lotPostionData.size() > 0)
														{
															String[] tempAgn = (String[])lotPostionData.get(0);
															credRate_I = tempAgn[1] == null ? "" : tempAgn[1];
															if(credRate_I.substring(credRate_I.indexOf('.')+1,credRate_I.length()).length() > exchnageRateDecimals)
															{
																credRate_I = credRate_I.substring(0,credRate_I.indexOf('.')+(exchnageRateDecimals+1));
															}
														}*/
														
														ArrayList credRateData = new ArrayList();
														com.api.remitGuru.component.domain.Integrations intgDmn = new com.api.remitGuru.component.domain.Integrations();
														
														ArrayList crtData = new ArrayList();
														crtData.add(grpId);
														crtData.add(sendCountryCode);
														crtData.add(sendCurrencyCode);
														crtData.add(recvCountryCode);
														crtData.add(recvCurrencyCode);
														crtData.add("R");
														
														credRateData = intgDmn.getCredenceLiveRateData(crtData);
														if(null != credRateData && credRateData.size() >0)
														{
															String[] tmpCrt = (String[])credRateData.get(0);
															credRate_I = tmpCrt[2] == null ? "" : tmpCrt[2];
															if(credRate_I.substring(credRate_I.indexOf('.')+1,credRate_I.length()).length() > exchnageRateDecimals)
															{
																credRate_I = credRate_I.substring(0,credRate_I.indexOf('.')+(exchnageRateDecimals+1));
															}
														}
													}
													catch(Throwable t)
													{
														//credRate_I = "";
														Logger.log("Error while calling getWeightBasedRate() for grpId :"+grpId+":", "Daemon5Jobs.java","Daemon5Jobs", t, Logger.CRITICAL, grpId);
													}
												}
											}
											else
											{
												Logger.log("Received unexpected flag liveRateFlag_I :"+liveRateFlag_I+": for grpId :"+grpId+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.CRITICAL, grpId);
											}
											
											Logger.log("Credence Rate Value Check for grpId :"+grpId+": credRate_S :"+credRate_S+": credRate_I :"+credRate_I+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
											
											if("".equals(credRate_S) && "".equals(credRate_I)) {
												//Both api failed hence rate not updated
												Logger.log("Both api called failed for rate ofr grpId :"+grpId+": credRate_S :"+credRate_S+": credRate_I :"+credRate_I+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.CRITICAL, grpId);
											} 
											else 
											{
												try
												{
													boolean errFlag = false;
													if("".equals(credRate_S) && ("Y".equals(liveRateFlag_S) || "N".equals(dealBookingFlag_S))) {
														//DB call to get previous rate
														try
														{
															ArrayList credRateData = new ArrayList();
															com.api.remitGuru.component.domain.Integrations intgDmn = new com.api.remitGuru.component.domain.Integrations();
															
															ArrayList crtData = new ArrayList();
															crtData.add(grpId);
															crtData.add(sendCountryCode);
															crtData.add(sendCurrencyCode);
															crtData.add(recvCountryCode);
															crtData.add(recvCurrencyCode);
															crtData.add("R");
															
															credRateData = intgDmn.getCredenceRateData(crtData);
															if(null != credRateData && credRateData.size() >0)
															{
																String[] tmpCrt = (String[])credRateData.get(0);
																credRate_S = tmpCrt[1] == null ? "" : tmpCrt[1];
															}
															
															if(null == credRate_S || "".equals(credRate_S)) {
																errFlag = true;
															}
														}
														catch(Throwable t)
														{
															errFlag = true;
															Logger.log("Error while calling credenceGetRateIntegration in case of send-interim from archive table for groupId :"+grpId+" at Daemon :" + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, grpId);
														}
													}
													else if("".equals(credRate_I) && ("Y".equals(liveRateFlag_I) || "N".equals(dealBookingFlag_I))) 
													{
														try
														{
															ArrayList credRateData = new ArrayList();
															com.api.remitGuru.component.domain.Integrations intgDmn = new com.api.remitGuru.component.domain.Integrations();
															
															ArrayList crtData = new ArrayList();
															crtData.add(grpId);
															crtData.add(sendCountryCode);
															crtData.add(sendCurrencyCode);
															crtData.add(recvCountryCode);
															crtData.add(recvCurrencyCode);
															crtData.add("R");
															
															credRateData = intgDmn.getCredenceRateData(crtData);
															if(null != credRateData && credRateData.size() >0)
															{
																String[] tmpCrt = (String[])credRateData.get(0);
																credRate_I = tmpCrt[2] == null ? "" : tmpCrt[2];
															}
															
															if(null == credRate_I || "".equals(credRate_I)) {
																errFlag = true;
															}
														}
														catch(Throwable t)
														{
															errFlag = true;
															Logger.log("Error while calling credenceGetRateIntegration in case of send-interim from archive table for groupId :"+grpId+" at Daemon :" + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, grpId);
														}
													}
													
													Logger.log("Interim Credence resp for grpId :"+grpId+": errFlag :"+errFlag+": credRate_S :" + credRate_S+": credRate_I :"+credRate_I+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
													
													String finalRate = "";
													int credRateUpdResult = -1;
													if(!errFlag)
													{
														//check weighted rate 
														ArrayList lotPostionData = new ArrayList();
														DealBookingController dbookDmn 	= new DealBookingController();
														String credRate_wr_S = "", credRate_wr_I = "";
	
														ArrayList agencyData = new ArrayList();
														agencyData.add(grpId);
														agencyData.add(EnvProperties.getPropertyValue("AGENCYID_"+grpId));
														
														lotPostionData = dbookDmn.getWeightBasedRate(agencyData);
														
														if(lotPostionData != null && lotPostionData.size() > 0)
														{
															String[] tempAgn = (String[])lotPostionData.get(0);
															credRate_wr_S = tempAgn[0] == null ? "" : tempAgn[0];
															if(credRate_wr_S.substring(credRate_wr_S.indexOf('.')+1,credRate_wr_S.length()).length() > exchnageRateDecimals)
															{
																credRate_wr_S = credRate_wr_S.substring(0,credRate_wr_S.indexOf('.')+(exchnageRateDecimals+1));
															}
															credRate_wr_I = tempAgn[1] == null ? "" : tempAgn[1];
															if(credRate_wr_I.substring(credRate_wr_I.indexOf('.')+1,credRate_wr_I.length()).length() > exchnageRateDecimals)
															{
																credRate_wr_I = credRate_wr_I.substring(0,credRate_wr_I.indexOf('.')+(exchnageRateDecimals+1));
															}
														}
														
														String temp_rate [] =  new String[4];
														
														temp_rate[0] = credRate_S;
														temp_rate[1] = credRate_I;
														temp_rate[2] = credRate_wr_S;
														temp_rate[3] = credRate_wr_I;
	
														String baseRateBD = setMinConversionDealRate(temp_rate, exchnageRateDecimals);
														
														/*if(baseRateBD.substring(baseRateBD.indexOf('.')+1,baseRateBD.length()).length() > exchnageRateDecimals)
														{
															baseRateBD = baseRateBD.substring(0,baseRateBD.indexOf('.')+(exchnageRateDecimals+1));
														}*/
														
														Logger.log("baseRateBD " + baseRateBD +  "  exchnageRateDecimals : " + exchnageRateDecimals +  " exRateRoundingOption : " + exRateRoundingOption, "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
	
														
														BigDecimal showbaseRateBD = new BigDecimal(""+baseRateBD).setScale(exchnageRateDecimals, exRateRoundingOption);
														baseRateBD = "" +showbaseRateBD;
	
														Logger.log("baseRateBD " + baseRateBD +  "  credRate_S : " + credRate_S + " credRate_I : " + credRate_I + " credRate_wr_S : " + credRate_wr_S + " credRate_wr_I : " + credRate_wr_I + " exchnageRateDecimals : " + exchnageRateDecimals, "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
	
														//check weighted rate 
														
														BigDecimal rateS =  new BigDecimal(credRate_S);
														BigDecimal rateI =  new BigDecimal(credRate_I);
														finalRate = (rateS.multiply(rateI)).toString();
														
														if(finalRate.substring(finalRate.indexOf('.')+1,finalRate.length()).length() > exchnageRateDecimals)
														{
															finalRate = finalRate.substring(0,finalRate.indexOf('.')+(exchnageRateDecimals+1));
														}
														
														if(!"".equals(finalRate))
														{
															ArrayList dealData = new ArrayList();
															dealData.add(grpId);
															dealData.add("-7");
															dealData.add(sendCountryCode);//sendCountryCode
															dealData.add(sendCurrencyCode);//sendCurrencyCode
															dealData.add(recvCountryCode);//recvCountryCode
															dealData.add(recvCurrencyCode);//recvCurrencyCode
															dealData.add("1");//sendAmount
															dealData.add(credRate_S);//recvCurrencyCode
															dealData.add(credRate_I);//recvCurrencyCode
															
															credRateUpdResult = updateCredenceConvRate(dealData, baseRateBD); //finalRate);
															
															ArrayList crtData = new ArrayList();
															crtData.add(grpId);
															crtData.add(sendCountryCode);
															crtData.add(sendCurrencyCode);
															crtData.add(recvCountryCode);
															crtData.add(recvCurrencyCode);
															crtData.add(interimCntCode);
															crtData.add(interimCurCode);
															crtData.add(finalRate);
															crtData.add(credRate_S);
															crtData.add(credRate_I);
															crtData.add("R");
															crtData.add(liveRateFlag_S);
															crtData.add(liveRateFlag_I);
															
															com.api.remitGuru.component.domain.Integrations intgDmn = new com.api.remitGuru.component.domain.Integrations();
															insertCRTResult = intgDmn.insertCredenceRateTrackerData(crtData);
														}
													}
													else
													{
														Logger.log("Some error occured while getting previous rate from DB for grpId :"+grpId+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.CRITICAL, grpId);
													}
													Logger.log("Interim Credence resp for grpId :"+grpId+": finalRate :"+finalRate+": credRate_S :" + credRate_S+": credRate_I :"+credRate_I+": credRateUpdResult :"+credRateUpdResult+": insertCRTResult :"+insertCRTResult+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
												}
												catch(Throwable t)
												{
													Logger.log("Error while calling calculating rate in case of interimFlag Y for groupId :"+grpId+" at Daemon :" + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, grpId);
												}
											}
										}
										else
										{
											String apiResp = "";
											int insertCRTResult = -1;
											HashMap<String,String> respFields = new HashMap<String,String>();
											try
											{
												String credRate = "";
												ArrayList dealData = new ArrayList();
												dealData.add(grpId);
												dealData.add("-7");
												dealData.add(sendCountryCode);//sendCountryCode
												dealData.add(sendCurrencyCode);//sendCurrencyCode
												dealData.add(recvCountryCode);//recvCountryCode
												dealData.add(recvCurrencyCode);//recvCurrencyCode
												dealData.add("1");//sendAmount
												
												if("Y".equals(liveRateFlag))
												{
													Integrations intgUtil = new Integrations();
													apiResp = intgUtil.credenceGetRateIntegration(dealData, grpId, respFields);
													
													credRate = respFields.get("rate") == null ? "" : respFields.get("rate");
													
													if(credRate.substring(credRate.indexOf('.')+1,credRate.length()).length() > exchnageRateDecimals)
													{
														credRate = credRate.substring(0,credRate.indexOf('.')+(exchnageRateDecimals+1));
													}
												}
												else if("N".equals(liveRateFlag))
												{
													if("Y".equals(dealBookingFlag))
													{
														try
														{
															ArrayList lotPostionData = new ArrayList();
															DealBookingController dbookDmn 	= new DealBookingController();
															
															ArrayList agencyData = new ArrayList();
															agencyData.add(grpId);
															agencyData.add(EnvProperties.getPropertyValue("AGENCYID_"+grpId));
															
															lotPostionData = dbookDmn.getWeightBasedRate(agencyData);
															
															if(lotPostionData != null && lotPostionData.size() > 0)
															{
																String[] tempAgn = (String[])lotPostionData.get(0);
																credRate = tempAgn[0] == null ? "" : tempAgn[0];
																if(credRate.substring(credRate.indexOf('.')+1,credRate.length()).length() > exchnageRateDecimals)
																{
																	credRate = credRate.substring(0,credRate.indexOf('.')+(exchnageRateDecimals+1));
																}
															}
														}
														catch(Throwable t)
														{
															//credRate_I = "";
															Logger.log("Error while calling getWeightBasedRate() nonInterim for grpId :"+grpId+":", "Daemon5Jobs.java","Daemon5Jobs", t, Logger.CRITICAL, grpId);
														}
													}
													else
													{
														Logger.log("Rate not updated as dealBookingFlag :"+dealBookingFlag+": grpId :"+grpId+":", "Daemon5Jobs.java","Daemon5Jobs", null, Logger.INFO, grpId);
													}
												}
												else
												{
													Logger.log("Received unexpected flag liveRateFlag :"+liveRateFlag+": for grpId :"+grpId+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
												}
												
												int credRateUpdResult = -1;
												if(!"".equals(credRate))
												{
													dealData.add("0.00");//recvCurrencyCode
													dealData.add("0.00");//recvCurrencyCode
													credRateUpdResult = updateCredenceConvRate(dealData, credRate);
													
													ArrayList crtData = new ArrayList();
													crtData.add(grpId);
													crtData.add(sendCountryCode);
													crtData.add(sendCurrencyCode);
													crtData.add(recvCountryCode);
													crtData.add(recvCurrencyCode);
													crtData.add(interimCntCode);
													crtData.add(interimCurCode);
													crtData.add(credRate);
													crtData.add("0.00");
													crtData.add("0.00");
													crtData.add("R");
													crtData.add(liveRateFlag_S);
													crtData.add(liveRateFlag_I);
													
													com.api.remitGuru.component.domain.Integrations intgDmn = new com.api.remitGuru.component.domain.Integrations();
													insertCRTResult = intgDmn.insertCredenceRateTrackerData(crtData);
												}
												
												Logger.log("NonInterim Credence resp for grpId :"+((String)grpArr[i])+": credRate :"+credRate+": respFields :" + respFields+": credRateUpdResult :"+credRateUpdResult+": insertCRTResult :"+insertCRTResult+":", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
											}
											catch(Throwable t)
											{
												Logger.log("NonInterim Error while calling credenceGetRateIntegration for groupId :"+grpId+" at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, grpId);
											}
										}
									}
									
									if("Y".equals(dealBookingFlag_M))
									{
										try
										{
											ArrayList dealData = new ArrayList();
											dealData.add(grpId);
											dealData.add("-7");
											dealData.add(sendCountryCode);//sendCountryCode
											dealData.add(sendCurrencyCode);//sendCurrencyCode
											dealData.add(recvCountryCode);//recvCountryCode
											dealData.add(recvCurrencyCode);//recvCurrencyCode
											dealData.add("1");//sendAmount param not used
											dealData.add(dealBookingFlag_S);//for send-interim
											dealData.add(dealBookingFlag_I);//for interim-recv
											dealData.add(dealBookingFlag);//for send-recv
											
											DealBookingUtil dbookUtil = new DealBookingUtil();
											dbookUtil.checkAndBookDeal(dealData , grpId);
										}
										catch(Throwable t)
										{
											Logger.log("Error while calling checkAndBookDeal for groupId :"+grpId+" at Daemon :" + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, grpId);
										}
									}
								}
							}
							else
							{
								Logger.log("No Corridor found for groupId :"+grpId+" at Daemon :" + daemon, "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
							}
						}
						catch(Exception e)
						{
							Logger.log("Error while calling credenceGetRateIntegration for groupId :"+grpId+" at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", e, Logger.CRITICAL, grpId);
						}
					}	
					
					if("IUK".equals(grpId))
					{
						try
						{
							daemon = "13";
							
							Logger.log("TransactionONEHOURREMINDERDaemon call start for groupId : "+grpId, "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO,grpId);
							
							TransactionONEHOURREMINDERDaemon mailerDaemon = new TransactionONEHOURREMINDERDaemon();
							
							mailerDaemon.callTxnMailer(grpId);
							   
							Logger.log("daemon call ended for groupId : "+grpId,"Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting daemon TransactionONEHOURREMINDERDaemon  for groupId :"+grpId+" at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL,grpId);
						}
					}
					
					/*try
					{
						daemon = "7";
						TxnInquiryDaemon txnInquiryDaemon =  new TxnInquiryDaemon();
						txnInquiryDaemon.checkTxnDisbDataExists(((String)grpArr[i]));
					}
					catch(Throwable t)
					{
						Logger.log("Error in starting txnInquiryDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
					}*/
					
					
					if ("ALN".equals(((String) grpArr[i]))) 
					{
						try 
						{
							daemon = "21";
							Logger.log("DisbusementProcessingDaemon call start for groupId : " + ((String) grpArr[i]), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, ((String) grpArr[i]));

							AlfaNowDisbursementProcessingDaemon disbusementProcessingDaemon = new AlfaNowDisbursementProcessingDaemon();
							disbusementProcessingDaemon.startDisbursementProcessingDaemon(((String) grpArr[i]));

							Logger.log("daemon call ended for groupId : " + ((String) grpArr[i]), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, ((String) grpArr[i]));

						} 
						catch (Throwable t) 
						{
							Logger.log("Error in starting daemon  for groupId :" + ((String) grpArr[i]) + " at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, (String) grpArr[i]);
						}
					}
					
					if("ICA".equals(((String)grpArr[i])) || "IUS".equals(((String)grpArr[i])))
					{
						try 
						{
							daemon = "22";
							
							RPTransactions rpt = new RPTransactions();
							rpt.checkRPTransactionsForRateBlock((String)grpArr[i]);
							
							Logger.log("checkRPTransactionsForRateBlock daemon call ended for groupId : "+((String)grpArr[i]), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting checkRPTransactionsForRateBlock daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					if ("ALN".equals(((String) grpArr[i]))) 
					{
						try
						{
							daemon = "23";
							
							Logger.log("EODDaemon deadTansactionBox_minutesDuration call start for groupId : "+((String)grpArr[i]), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, ((String)grpArr[i]));
							
							EODController eodDaemon = new EODController();
							eodDaemon.deadTansactionBox_minutesDuration((String)grpArr[i]);
							   
							Logger.log("deadTansactionBox_minutesDuration daemon call ended for groupId : "+((String)grpArr[i]), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, ((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting deadTansactionBox_minutesDuration daemon  for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}

						AlfaNowPartnerDisbProcessingDaemon disbusementProcessingDaemon = new AlfaNowPartnerDisbProcessingDaemon();
						
						try 
						{
							daemon = "24";
							Logger.log("AlfaNowPartnerDisbProcessingDaemon call start for groupId : " + ((String) grpArr[i]), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, ((String) grpArr[i]));
							disbusementProcessingDaemon.startPartnerDisbursementProcessing(((String) grpArr[i]));

							Logger.log("daemon call ended for groupId : " + ((String) grpArr[i]), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, ((String) grpArr[i]));

						} 
						catch (Throwable t) 
						{
							Logger.log("Error in starting daemon  for groupId :" + ((String) grpArr[i]) + " at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, (String) grpArr[i]);
						}
						
						try 
						{
							daemon = "25";
							Logger.log("AlfaNowPartnerDisbProcessingDaemon call start for groupId : " + ((String) grpArr[i]), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, ((String) grpArr[i]));

							disbusementProcessingDaemon.startDisbursementStatusEnquiry(((String) grpArr[i]));

							Logger.log("daemon call ended for groupId : " + ((String) grpArr[i]), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, ((String) grpArr[i]));

						} 
						catch (Throwable t) 
						{
							Logger.log("Error in starting daemon  for groupId :" + ((String) grpArr[i]) + " at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, (String) grpArr[i]);
						}
						GroupDownloadFileDaemon grpDownloadFileDaemon = new GroupDownloadFileDaemon();
						try 
						{
							daemon = "26";
							Logger.log("AlfaNowPartnerDisbProcessingDaemon call start for groupId exportViewDownload(): " + ((String) grpArr[i]), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, ((String) grpArr[i]));

							
					        grpDownloadFileDaemon.exportViewDownload(((String) grpArr[i]));


							Logger.log("daemon call ended for groupId : " + ((String) grpArr[i]), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, ((String) grpArr[i]));

						} 
						catch (Throwable t) 
						{
							Logger.log("Error in starting daemon  for groupId :" + ((String) grpArr[i]) + " at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL, (String) grpArr[i]);
						}
					}
					
					if("IUS".equals(((String) grpArr[i]))) 
					{
						try
						{
							daemon = "9";
							DealBookedTransactionProcessDaemon pft = new DealBookedTransactionProcessDaemon();
							pft.callProcessTransaction(((String)grpArr[i]));
						}
						catch(Throwable t)
						{
							Logger.log("Error in starting DealBookedTransactionProcessDaemon for groupId :"+((String)grpArr[i])+" at Daemon : " + daemon, "Daemon15Jobs.java", "Daemon15Jobs", t, Logger.CRITICAL, (String)grpArr[i]);
						}
					}
					
					daemon5.logger.append("\n\n\nEnd Time : " + datetime);
					
					
					Logger.log("GroupID : "+((String)grpArr[i])+"\n "+daemon5.logger.toString(), "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
					
					Logger.log("Daemon for groupId : "+((String)grpArr[i])+" stop at : " + datetime, "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO, grpId);
				}
			}
			else
			{
				Logger.log("No active groupId found", "Daemon5Jobs.java", "Daemon5Jobs", null, Logger.INFO);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in calling for loop Daemon at Daemon : " + daemon, "Daemon5Jobs.java", "Daemon5Jobs", t, Logger.CRITICAL);
		}
	}
	
	public String setMinConversionRate(String temp[], int getDecimalValue)
	{
		getDecimalValue = 4;
		//conversionRate
		String liveRateS = "", liveRateI = "", dealRateS = "", dealRateI = "";
		String baseRateS = "", baseRateI = "", baseRate = "";
		
		liveRateS = temp[25];
		liveRateI = temp[26];
		dealRateS = temp[20];
		dealRateI = temp[21];
		
		Logger.log("inside setMinConversionRate liveRateS :"+liveRateS+": liveRateI :"+liveRateI+": dealRateS :"+dealRateS+": dealRateI :"+dealRateI+":", "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, temp[0]);
		
		if(null == liveRateS || "".equals(liveRateS))
			liveRateS = dealRateS;
		
		if(null == liveRateI || "".equals(liveRateI))
			liveRateI = dealRateI;
		
		if(null != dealRateS && !"".equals(dealRateS))
		{
			BigDecimal s1 = new BigDecimal(liveRateS);
			BigDecimal s2 = new BigDecimal(dealRateS);
			if(s1.compareTo(s2) > 0)
				baseRateS = dealRateS;
			else
				baseRateS = liveRateS;
		}
		else
		{
			baseRateS = liveRateS;
		}
		
		if(null != dealRateI && !"".equals(dealRateI))
		{
			BigDecimal r1 = new BigDecimal(liveRateI);
			BigDecimal r2 = new BigDecimal(dealRateI);
			if(r1.compareTo(r2) > 0)
				baseRateI = dealRateI;
			else
				baseRateI = liveRateI;
		}
		else
		{
			baseRateI = liveRateI;
		}
		
		if(baseRateS.substring(baseRateS.indexOf('.')+1,baseRateS.length()).length() > getDecimalValue){

			baseRateS = baseRateS.substring(0,baseRateS.indexOf('.')+(getDecimalValue+1));
		}
		
		if(baseRateI.substring(baseRateI.indexOf('.')+1,baseRateI.length()).length() > getDecimalValue){

			baseRateI = baseRateI.substring(0,baseRateI.indexOf('.')+(getDecimalValue+1));
		}
		
		BigDecimal sr = new BigDecimal(baseRateS);
		BigDecimal rr = new BigDecimal(baseRateI);
		BigDecimal baseRateBD = sr.multiply(rr);
		
		Logger.log(" setMinConversionRate baseRateBD.toString() :"+baseRateBD.toString(), "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, temp[0]);
		
		
		return baseRateBD.toString();
	}
	
	public String setMinConversionDealRate(String temp[], int getDecimalValue)
	{
		getDecimalValue = 4;
		//conversionRate
		String liveRateS = "", liveRateI = "", dealRateS = "", dealRateI = "";
		String baseRateS = "", baseRateI = "", baseRate = "";
		
		liveRateS = temp[0];
		liveRateI = temp[1];
		dealRateS = temp[2];
		dealRateI = temp[3];
		
		Logger.log("inside setMinConversionRate getDecimalValue : " + getDecimalValue + " liveRateS :"+liveRateS+": liveRateI :"+liveRateI+": dealRateS :"+dealRateS+": dealRateI :"+dealRateI+":", "Daemon5Jobs.jsp", "Daemon5Jobs", null, Logger.INFO, temp[0]);
		
		if(null == liveRateS || "".equals(liveRateS))
			liveRateS = dealRateS;
		
		if(null == liveRateI || "".equals(liveRateI))
			liveRateI = dealRateI;
			
		if(null != dealRateS && !"".equals(dealRateS))
		{
			BigDecimal s1 = new BigDecimal("" + liveRateS);
			BigDecimal s2 = new BigDecimal("" +dealRateS);
			if(s1.compareTo(s2) > 0)
				baseRateS = dealRateS;
			else
				baseRateS = liveRateS;
		}
		else
		{
			baseRateS = liveRateS;
		}
		
		if(null != dealRateI && !"".equals(dealRateI))
		{
			BigDecimal r1 = new BigDecimal(liveRateI);
			BigDecimal r2 = new BigDecimal(dealRateI);
			if(r1.compareTo(r2) > 0)
				baseRateI = dealRateI;
			else
				baseRateI = liveRateI;
		}
		else
		{
			baseRateI = liveRateI;
		}
		
		if(baseRateS.substring(baseRateS.indexOf('.')+1,baseRateS.length()).length() > getDecimalValue){

			baseRateS = baseRateS.substring(0,baseRateS.indexOf('.')+(getDecimalValue+1));
		}
		
		if(baseRateI.substring(baseRateI.indexOf('.')+1,baseRateI.length()).length() > getDecimalValue){

			baseRateI = baseRateI.substring(0,baseRateI.indexOf('.')+(getDecimalValue+1));
		}
		
		BigDecimal sr = new BigDecimal("" +baseRateS);
		BigDecimal rr = new BigDecimal("" +baseRateI);
		BigDecimal baseRateBD = sr.multiply(rr);
		
		return baseRateBD.toString();
	}
}
