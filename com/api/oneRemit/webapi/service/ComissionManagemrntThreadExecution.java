package com.api.oneRemit.webapi.service;

import java.util.ArrayList;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.webapi.entity.CommissionDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.CommissionDetailsResponseDTO;
import com.api.remitGuru.webapi.service.CommissionMgmtMonthlyCountTxnCalculation;
import com.api.remitGuru.webapi.service.CommissionMgmtMonthlyTxnAmountCalculation;
import com.api.remitGuru.webapi.service.CommissionMgmtPerTxnCalculation;
import com.api.remitGuru.webapi.service.CommissionMgmtWeeklyCountTxnCalculation;
import com.api.remitGuru.webapi.service.CommissionMgmtWeeklyTxnAmountCalculation;

public class ComissionManagemrntThreadExecution {
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String logName = "ComissionManagemrntThreadExecution", logFileName = "ComissionManagemrntThreadExecution.java";

	public String checkForCommissionDefination (ArrayList commissionReqData)
	{
		String msgForNoDefFound = "";
		String groupId = "", agencyId = "",sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", processingPartner = "", sendRoleId = "", receiveModeCode = "", sendRoleType = "", sendRoleName ="";
		
		//To fetch User Role Details
		ArrayList getRoleId = new ArrayList<>();		
		try
		{
			RGUserController usrCntrlForCommission = new RGUserController();
			getRoleId = usrCntrlForCommission.getUserRoleDetails((String)commissionReqData.get(7), (String)commissionReqData.get(8));
		}
		catch(Throwable t)
		{
			Logger.log( "4003 Error in getUserRoleDetails()  ", logFileName, logName, t, Logger.CRITICAL,(String)commissionReqData.get(7));
		}
		if(getRoleId!=null && getRoleId.size()>0)
		{
			String [] temp	= (String [])getRoleId.get(0);
			
			sendRoleId 		= temp[0]==null?"":temp[0];
			sendRoleType	= temp[1]==null?"":temp[1];
			sendRoleName	= temp[2]==null?"":temp[2];
			
			Logger.log( "sendRoleId : " + sendRoleId + "\n sendRoleType : " + sendRoleType + "\n sendRoleName : " + sendRoleName, logFileName, logName, null, Logger.INFO);
		}
		
		agencyId				= (String)commissionReqData.get(0);
		sendCountryCode			= (String)commissionReqData.get(1);
		sendCurrencyCode		= (String)commissionReqData.get(2);
		recvCountryCode			= (String)commissionReqData.get(3);
		recvCurrencyCode		= (String)commissionReqData.get(4);
		processingPartner		= (String)commissionReqData.get(5);
		receiveModeCode			= (String)commissionReqData.get(6);
		groupId					= (String)commissionReqData.get(7);
		
		ArrayList commissionInputData = new ArrayList();
		commissionInputData.add(groupId);
		commissionInputData.add(receiveModeCode);
		commissionInputData.add(agencyId);
		commissionInputData.add(recvCountryCode);
		commissionInputData.add(recvCurrencyCode);
		commissionInputData.add(sendCountryCode);
		commissionInputData.add(sendCurrencyCode);
		commissionInputData.add(sendRoleId);
		commissionInputData.add(processingPartner);
		
		// For Specific AGENCYID and CountryCurrency
		ArrayList getAgentCommissionDefinationTableDataResult = new ArrayList();
		
		try
		{
			getAgentCommissionDefinationTableDataResult = getAgentCommissionDefinationTableData(commissionInputData, "Both");
			Logger.log("While Transaction booking process Send Section getAgentCommissionDefinationTableDataResult :  " + getAgentCommissionDefinationTableDataResult.size(), logFileName, logName, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("While Transaction booking process Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t, Logger.CRITICAL);
		}
				
		if(getAgentCommissionDefinationTableDataResult != null && getAgentCommissionDefinationTableDataResult.size() > 0)
		{
			String getIsAnyWherePayoutRes = "";
			getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
			
			if(getIsAnyWherePayoutRes.contains("ANYWHERE PAYOUT"))
			{
				msgForNoDefFound = "DEFINATION_FOUND";
				return msgForNoDefFound;
			}
			else
			{
				// For Specific AGENCYID and CountryCurrency
				ArrayList getRecvAgentCommissionDefinationTableDataResult = new ArrayList();

				try
				{
					getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableData(commissionInputData,"Both");
					Logger.log("getAgentCommissionDefinationTableDataResult :  " + getRecvAgentCommissionDefinationTableDataResult.size(), logFileName, logName, null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t, Logger.CRITICAL);
				}
					
				if(getRecvAgentCommissionDefinationTableDataResult != null && getRecvAgentCommissionDefinationTableDataResult.size() > 0)
				{
					msgForNoDefFound = "DEFINATION_FOUND";
					return msgForNoDefFound;
				}
				else
				{
					// For Specific AGENCYID and All CountryCurrency
					ArrayList getRecvAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

					try
					{
						getRecvAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"SpecificAgency");
						Logger.log("getAgentCommissionDefinationForSpecificAgencyRes :  " + getRecvAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);
					}
					catch(Throwable t)
					{
						Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName, logName, t, Logger.CRITICAL);
					}
							
					if(getRecvAgentCommissionDefinationForSpecificAgencyRes != null && getRecvAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
					{
						msgForNoDefFound = "DEFINATION_FOUND";
						return msgForNoDefFound;
					}
					else
					{
						// For All AGENCYID and Specific CountryCurrency
						ArrayList getRecvAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

						try
						{
							getRecvAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"SpecificCountryCurrency");
							Logger.log("getAgentCommissionDefinationForSpecificCntCurrRes :  " + getRecvAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);
						}
						catch(Throwable t)
						{
							Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName, logName, t, Logger.CRITICAL);
						}
									
						if(getRecvAgentCommissionDefinationForSpecificCntCurrRes != null && getRecvAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
						{
							msgForNoDefFound = "DEFINATION_FOUND";
							return msgForNoDefFound;
						}
						else
						{
							// For All AGENCYID and All CountryCurrency
							ArrayList getRecvAgentCommissionDefinationForAllRes = new ArrayList();

							try
							{
								getRecvAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"All");
								Logger.log("getAgentCommissionDefinationForAllRes :  " + getRecvAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName, logName, t, Logger.CRITICAL);
							}
										
							if(getRecvAgentCommissionDefinationForAllRes != null && getRecvAgentCommissionDefinationForAllRes.size() > 0)
							{
								msgForNoDefFound = "DEFINATION_FOUND";
								return msgForNoDefFound;
							}
							else
							{
								msgForNoDefFound = "NO_DEFINATION_FOUND";
								Logger.log("While Transaction booking process No Defination found Recv :  ", logFileName, logName, null, Logger.INFO);
								return msgForNoDefFound;
								
							}	
						}	
								
					}
				}
			}
		}
		else
		{
			// For Specific AGENCYID and All CountryCurrency
			ArrayList getAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();
	
			try
			{
				getAgentCommissionDefinationForSpecificAgencyRes = getAgentCommissionDefinationTableData(commissionInputData, "SpecificAgency");
				Logger.log("While Transaction booking process  getAgentCommissionDefinationForSpecificAgencyRes :  " + getAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("While Transaction booking process Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName, logName, t, Logger.CRITICAL);
			}
			
			if(getAgentCommissionDefinationForSpecificAgencyRes != null && getAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
			{
				String getIsAnyWherePayoutRes = "";
				getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
				
				if(getIsAnyWherePayoutRes.contains("ANYWHERE PAYOUT"))
				{
					msgForNoDefFound = "DEFINATION_FOUND";
					return msgForNoDefFound;
				}
				else
				{
					// For Specific AGENCYID and CountryCurrency
					ArrayList getRecvAgentCommissionDefinationTableDataResult = new ArrayList();

					try
					{
						getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableData(commissionInputData,"Both");
						Logger.log("getAgentCommissionDefinationTableDataResult :  " + getRecvAgentCommissionDefinationTableDataResult.size(), logFileName, logName, null, Logger.INFO);
					}
					catch(Throwable t)
					{
						Logger.log("Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t, Logger.CRITICAL);
					}
						
					if(getRecvAgentCommissionDefinationTableDataResult != null && getRecvAgentCommissionDefinationTableDataResult.size() > 0)
					{
						msgForNoDefFound = "DEFINATION_FOUND";
						return msgForNoDefFound;
					}
					else
					{
						// For Specific AGENCYID and All CountryCurrency
						ArrayList getRecvAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

						try
						{
							getRecvAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"SpecificAgency");
							Logger.log("getAgentCommissionDefinationForSpecificAgencyRes :  " + getRecvAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);
						}
						catch(Throwable t)
						{
							Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName, logName, t, Logger.CRITICAL);
						}
								
						if(getRecvAgentCommissionDefinationForSpecificAgencyRes != null && getRecvAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
						{
							msgForNoDefFound = "DEFINATION_FOUND";
							return msgForNoDefFound;
						}
						else
						{
							// For All AGENCYID and Specific CountryCurrency
							ArrayList getRecvAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

							try
							{
								getRecvAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"SpecificCountryCurrency");
								Logger.log("getAgentCommissionDefinationForSpecificCntCurrRes :  " + getRecvAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName, logName, t, Logger.CRITICAL);
							}
										
							if(getRecvAgentCommissionDefinationForSpecificCntCurrRes != null && getRecvAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
							{
								msgForNoDefFound = "DEFINATION_FOUND";
								return msgForNoDefFound;
							}
							else
							{
								// For All AGENCYID and All CountryCurrency
								ArrayList getRecvAgentCommissionDefinationForAllRes = new ArrayList();

								try
								{
									getRecvAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"All");
									Logger.log("getAgentCommissionDefinationForAllRes :  " + getRecvAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
								}
								catch(Throwable t)
								{
									Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName, logName, t, Logger.CRITICAL);
								}
											
								if(getRecvAgentCommissionDefinationForAllRes != null && getRecvAgentCommissionDefinationForAllRes.size() > 0)
								{
									msgForNoDefFound = "DEFINATION_FOUND";
									return msgForNoDefFound;
								}
								else
								{
									msgForNoDefFound = "NO_DEFINATION_FOUND";
									Logger.log("While Transaction booking process No Defination found Recv :  ", logFileName, logName, null, Logger.INFO);
									return msgForNoDefFound;
									
								}	
							}	
									
						}
					}
				}
			}
			else
			{
				// For All AGENCYID and Specific CountryCurrency
				ArrayList getAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();
			
				try
				{
					getAgentCommissionDefinationForSpecificCntCurrRes = getAgentCommissionDefinationTableData(commissionInputData, "SpecificCountryCurrency");
					Logger.log("While Transaction booking process getAgentCommissionDefinationForSpecificCntCurrRes :  " + getAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("While Transaction booking process Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName, logName, t, Logger.CRITICAL);
				}
					
				if(getAgentCommissionDefinationForSpecificCntCurrRes != null && getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
				{
					String getIsAnyWherePayoutRes = "";
					getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
					
					if(getIsAnyWherePayoutRes.contains("ANYWHERE PAYOUT"))
					{
						msgForNoDefFound = "DEFINATION_FOUND";
						return msgForNoDefFound;
					}
					else
					{
						// For Specific AGENCYID and CountryCurrency
						ArrayList getRecvAgentCommissionDefinationTableDataResult = new ArrayList();

						try
						{
							getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableData(commissionInputData,"Both");
							Logger.log("getAgentCommissionDefinationTableDataResult :  " + getRecvAgentCommissionDefinationTableDataResult.size(), logFileName, logName, null, Logger.INFO);
						}
						catch(Throwable t)
						{
							Logger.log("Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t, Logger.CRITICAL);
						}
							
						if(getRecvAgentCommissionDefinationTableDataResult != null && getRecvAgentCommissionDefinationTableDataResult.size() > 0)
						{
							msgForNoDefFound = "DEFINATION_FOUND";
							return msgForNoDefFound;
						}
						else
						{
							// For Specific AGENCYID and All CountryCurrency
							ArrayList getRecvAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

							try
							{
								getRecvAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"SpecificAgency");
								Logger.log("getAgentCommissionDefinationForSpecificAgencyRes :  " + getRecvAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName, logName, t, Logger.CRITICAL);
							}
									
							if(getRecvAgentCommissionDefinationForSpecificAgencyRes != null && getRecvAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
							{
								msgForNoDefFound = "DEFINATION_FOUND";
								return msgForNoDefFound;
							}
							else
							{
								// For All AGENCYID and Specific CountryCurrency
								ArrayList getRecvAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

								try
								{
									getRecvAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"SpecificCountryCurrency");
									Logger.log("getAgentCommissionDefinationForSpecificCntCurrRes :  " + getRecvAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);
								}
								catch(Throwable t)
								{
									Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName, logName, t, Logger.CRITICAL);
								}
											
								if(getRecvAgentCommissionDefinationForSpecificCntCurrRes != null && getRecvAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
								{
									msgForNoDefFound = "DEFINATION_FOUND";
									return msgForNoDefFound;
								}
								else
								{
									// For All AGENCYID and All CountryCurrency
									ArrayList getRecvAgentCommissionDefinationForAllRes = new ArrayList();

									try
									{
										getRecvAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"All");
										Logger.log("getAgentCommissionDefinationForAllRes :  " + getRecvAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName, logName, t, Logger.CRITICAL);
									}
												
									if(getRecvAgentCommissionDefinationForAllRes != null && getRecvAgentCommissionDefinationForAllRes.size() > 0)
									{
										msgForNoDefFound = "DEFINATION_FOUND";
										return msgForNoDefFound;
									}
									else
									{
										msgForNoDefFound = "NO_DEFINATION_FOUND";
										Logger.log("While Transaction booking process No Defination found Recv :  ", logFileName, logName, null, Logger.INFO);
										return msgForNoDefFound;
										
									}	
								}	
										
							}
						}
					}
				}
				else
				{
					// For All AGENCYID and All CountryCurrency
					ArrayList getAgentCommissionDefinationForAllRes = new ArrayList();
			
					try
					{
						getAgentCommissionDefinationForAllRes = getAgentCommissionDefinationTableData(commissionInputData, "All");
						Logger.log("While Transaction booking process getAgentCommissionDefinationForAllRes :  " + getAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
					}
					catch(Throwable t)
					{
						Logger.log("While Transaction booking process Error in getAgentCommissionDefinationForAllRes ", logFileName, logName, t, Logger.CRITICAL);
					}
							
					if(getAgentCommissionDefinationForAllRes != null && getAgentCommissionDefinationForAllRes.size() > 0)
					{
						String getIsAnyWherePayoutRes = "";
						getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
						
						if(getIsAnyWherePayoutRes.contains("ANYWHERE PAYOUT"))
						{
							msgForNoDefFound = "DEFINATION_FOUND";
							return msgForNoDefFound;
						}
						else
						{
							// For Specific AGENCYID and CountryCurrency
							ArrayList getRecvAgentCommissionDefinationTableDataResult = new ArrayList();

							try
							{
								getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableData(commissionInputData,"Both");
								Logger.log("getAgentCommissionDefinationTableDataResult :  " + getRecvAgentCommissionDefinationTableDataResult.size(), logFileName, logName, null, Logger.INFO);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t, Logger.CRITICAL);
							}
								
							if(getRecvAgentCommissionDefinationTableDataResult != null && getRecvAgentCommissionDefinationTableDataResult.size() > 0)
							{
								msgForNoDefFound = "DEFINATION_FOUND";
								return msgForNoDefFound;
							}
							else
							{
								// For Specific AGENCYID and All CountryCurrency
								ArrayList getRecvAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

								try
								{
									getRecvAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"SpecificAgency");
									Logger.log("getAgentCommissionDefinationForSpecificAgencyRes :  " + getRecvAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);
								}
								catch(Throwable t)
								{
									Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName, logName, t, Logger.CRITICAL);
								}
										
								if(getRecvAgentCommissionDefinationForSpecificAgencyRes != null && getRecvAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
								{
									msgForNoDefFound = "DEFINATION_FOUND";
									return msgForNoDefFound;
								}
								else
								{
									// For All AGENCYID and Specific CountryCurrency
									ArrayList getRecvAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

									try
									{
										getRecvAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"SpecificCountryCurrency");
										Logger.log("getAgentCommissionDefinationForSpecificCntCurrRes :  " + getRecvAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName, logName, t, Logger.CRITICAL);
									}
												
									if(getRecvAgentCommissionDefinationForSpecificCntCurrRes != null && getRecvAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
									{
										msgForNoDefFound = "DEFINATION_FOUND";
										return msgForNoDefFound;
									}
									else
									{
										// For All AGENCYID and All CountryCurrency
										ArrayList getRecvAgentCommissionDefinationForAllRes = new ArrayList();

										try
										{
											getRecvAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"All");
											Logger.log("getAgentCommissionDefinationForAllRes :  " + getRecvAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName, logName, t, Logger.CRITICAL);
										}
													
										if(getRecvAgentCommissionDefinationForAllRes != null && getRecvAgentCommissionDefinationForAllRes.size() > 0)
										{
											msgForNoDefFound = "DEFINATION_FOUND";
											return msgForNoDefFound;
										}
										else
										{
											msgForNoDefFound = "NO_DEFINATION_FOUND";
											Logger.log("While Transaction booking process No Defination found Recv :  ", logFileName, logName, null, Logger.INFO);
											return msgForNoDefFound;
											
										}	
									}	
											
								}
							}
						}
					}
					else
					{
						msgForNoDefFound = "NO_DEFINATION_FOUND";
						Logger.log("While Transaction booking process No Defination found :  ", logFileName, logName, null, Logger.INFO);
						return msgForNoDefFound;
					}
				}
			}
		}
	}
	
	public CommissionDetailsResponseDTO AllModesOfCommissionCalculation(CommissionDetailsRequestDTO commissionDetailsRequestDTO) throws Throwable {
		
		String respMsg = "", respMsgForWeeklyTxnAmt = "", respMsgForMonthlyTxnAmt = "", respMsgForWeeklyCountTxn = "", respMsgForMonthlyCountTxn = "";
		String agencyId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", bookingDate = "", receiveModeCode = "", processingPartner = "", enteredAmount = "", recvAmount = "", sendRoleId = "", groupTxnFee = "", custTxnFee = "", totalspread = "", feeFlatPercFlag = "", amountToChargedOn = "0";
		ArrayList getRgtnData = new ArrayList();
	
		try
		{
			getRgtnData = getCurrentDateRgtnList(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn());
			Logger.log("getRgtnData :  " + getRgtnData.size(), logFileName, logName, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtnData ", logFileName, logName, t, Logger.CRITICAL);
		}
		
		if(getRgtnData != null && getRgtnData.size() > 0)
		{
			for(int i=0;i<getRgtnData.size();i++)
			{
				String [] temp1	= (String [])getRgtnData.get(i);
				
				String commissionStructure = "", commissionPeriod = "";
				
				agencyId				= (temp1[0]  == null) ? ""  :temp1[0];
				sendCountryCode			= (temp1[1]  == null) ? ""  :temp1[1];
				sendCurrencyCode		= (temp1[2]  == null) ? ""  :temp1[2];
				recvCountryCode			= (temp1[3]  == null) ? ""  :temp1[3];
				recvCurrencyCode		= (temp1[4]  == null) ? ""  :temp1[4];
				processingPartner		= (temp1[5]  == null) ? ""  :temp1[5];
				sendRoleId				= (temp1[6]  == null) ? ""  :temp1[6];
				receiveModeCode			= (temp1[7]  == null) ? ""  :temp1[7];
				
				ArrayList commissionInputData = new ArrayList();
				commissionInputData.add(commissionDetailsRequestDTO.getGroupId());
				commissionInputData.add(receiveModeCode);
				commissionInputData.add(agencyId);
				commissionInputData.add(recvCountryCode);
				commissionInputData.add(recvCurrencyCode);
				commissionInputData.add(sendCountryCode);
				commissionInputData.add(sendCurrencyCode);
				commissionInputData.add(sendRoleId);
				commissionInputData.add(processingPartner);
				
				if("SEND".equalsIgnoreCase(commissionDetailsRequestDTO.getRemitType()))
				{
					// For Specific AGENCYID and CountryCurrency
					ArrayList getAgentCommissionDefinationTableDataResult = new ArrayList();
					
					try
					{
						getAgentCommissionDefinationTableDataResult = getAgentCommissionDefinationTableData(commissionInputData, "Both");
						Logger.log("Send Section getAgentCommissionDefinationTableDataResult :  " + getAgentCommissionDefinationTableDataResult.size(), logFileName, logName, null, Logger.INFO);
						
						if(getAgentCommissionDefinationTableDataResult != null && getAgentCommissionDefinationTableDataResult.size() > 0)
						{
							for(int j=0;j<getAgentCommissionDefinationTableDataResult.size();j++)
							{
								String [] temp			= (String [])getAgentCommissionDefinationTableDataResult.get(j);
								commissionStructure			= (temp[0]  == null) ? ""  :temp[0];
								commissionPeriod			= (temp[1]  == null) ? ""  :temp[1];
								
								if("PER_TRANSACTION".equalsIgnoreCase(commissionStructure))
								{
									CommissionMgmtPerTxnCalculation commissionMgmtPerTxnCalculation = new CommissionMgmtPerTxnCalculation();
									respMsg = commissionMgmtPerTxnCalculation.callCommissionPerTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
								}
								if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
								{
									CommissionMgmtWeeklyTxnAmountCalculation commissionMgmtWeeklyTxnAmountCalculation = new CommissionMgmtWeeklyTxnAmountCalculation();
									respMsgForWeeklyTxnAmt = commissionMgmtWeeklyTxnAmountCalculation.callCommissionWeeklyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
								}
								if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
								{
									CommissionMgmtMonthlyTxnAmountCalculation commissionMgmtMonthlyTxnAmountCalculation = new CommissionMgmtMonthlyTxnAmountCalculation();
									respMsgForMonthlyTxnAmt = commissionMgmtMonthlyTxnAmountCalculation.callCommissionMonthlyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
								}
								if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
								{
									CommissionMgmtWeeklyCountTxnCalculation commissionMgmtWeeklyCountTxnCalculation = new CommissionMgmtWeeklyCountTxnCalculation();
									respMsgForWeeklyCountTxn = commissionMgmtWeeklyCountTxnCalculation.callCommissionWeeklyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
								}
								if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
								{
									CommissionMgmtMonthlyCountTxnCalculation commissionMgmtMonthlyCountTxnCalculation = new CommissionMgmtMonthlyCountTxnCalculation();
									respMsgForMonthlyCountTxn = commissionMgmtMonthlyCountTxnCalculation.callCommissionMonthlyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
								}
							}
						}
						else
						{
							// For Specific AGENCYID and All CountryCurrency
							ArrayList getAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();
						
							try
							{
								getAgentCommissionDefinationForSpecificAgencyRes = getAgentCommissionDefinationTableData(commissionInputData, "SpecificAgency");
								Logger.log("getAgentCommissionDefinationForSpecificAgencyRes :  " + getAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);
								
								if(getAgentCommissionDefinationForSpecificAgencyRes != null && getAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
								{
									for(int k=0;k<getAgentCommissionDefinationForSpecificAgencyRes.size();k++)
									{
										String [] temp8			= (String [])getAgentCommissionDefinationForSpecificAgencyRes.get(k);
										commissionStructure			= (temp8[0]  == null) ? ""  :temp8[0];
										commissionPeriod			= (temp8[1]  == null) ? ""  :temp8[1];
										
										if("PER_TRANSACTION".equalsIgnoreCase(commissionStructure))
										{
											CommissionMgmtPerTxnCalculation commissionMgmtPerTxnCalculation = new CommissionMgmtPerTxnCalculation();
											respMsg = commissionMgmtPerTxnCalculation.callCommissionPerTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
										}
										if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
										{
											CommissionMgmtWeeklyTxnAmountCalculation commissionMgmtWeeklyTxnAmountCalculation = new CommissionMgmtWeeklyTxnAmountCalculation();
											respMsgForWeeklyTxnAmt = commissionMgmtWeeklyTxnAmountCalculation.callCommissionWeeklyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
										}
										if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
										{
											CommissionMgmtMonthlyTxnAmountCalculation commissionMgmtMonthlyTxnAmountCalculation = new CommissionMgmtMonthlyTxnAmountCalculation();
											respMsgForMonthlyTxnAmt = commissionMgmtMonthlyTxnAmountCalculation.callCommissionMonthlyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
										}
										if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
										{
											CommissionMgmtWeeklyCountTxnCalculation commissionMgmtWeeklyCountTxnCalculation = new CommissionMgmtWeeklyCountTxnCalculation();
											respMsgForWeeklyCountTxn = commissionMgmtWeeklyCountTxnCalculation.callCommissionWeeklyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
										}
										if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
										{
											CommissionMgmtMonthlyCountTxnCalculation commissionMgmtMonthlyCountTxnCalculation = new CommissionMgmtMonthlyCountTxnCalculation();
											respMsgForMonthlyCountTxn = commissionMgmtMonthlyCountTxnCalculation.callCommissionMonthlyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
										}
									}
								}
								else
								{
									// For All AGENCYID and Specific CountryCurrency
									ArrayList getAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();
								
									try
									{
										getAgentCommissionDefinationForSpecificCntCurrRes = getAgentCommissionDefinationTableData(commissionInputData, "SpecificCountryCurrency");
										Logger.log("getAgentCommissionDefinationForSpecificCntCurrRes :  " + getAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);
										
										if(getAgentCommissionDefinationForSpecificCntCurrRes != null && getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
										{
											for(int l=0;l<getAgentCommissionDefinationForSpecificCntCurrRes.size();l++)
											{
												String [] temp2			= (String [])getAgentCommissionDefinationForSpecificCntCurrRes.get(l);
												commissionStructure			= (temp2[0]  == null) ? ""  :temp2[0];
												commissionPeriod			= (temp2[1]  == null) ? ""  :temp2[1];
												
												if("PER_TRANSACTION".equalsIgnoreCase(commissionStructure))
												{
													CommissionMgmtPerTxnCalculation commissionMgmtPerTxnCalculation = new CommissionMgmtPerTxnCalculation();
													respMsg = commissionMgmtPerTxnCalculation.callCommissionPerTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
												}
												if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
												{
													CommissionMgmtWeeklyTxnAmountCalculation commissionMgmtWeeklyTxnAmountCalculation = new CommissionMgmtWeeklyTxnAmountCalculation();
													respMsgForWeeklyTxnAmt = commissionMgmtWeeklyTxnAmountCalculation.callCommissionWeeklyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
												}
												if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
												{
													CommissionMgmtMonthlyTxnAmountCalculation commissionMgmtMonthlyTxnAmountCalculation = new CommissionMgmtMonthlyTxnAmountCalculation();
													respMsgForMonthlyTxnAmt = commissionMgmtMonthlyTxnAmountCalculation.callCommissionMonthlyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
												}
												if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
												{
													CommissionMgmtWeeklyCountTxnCalculation commissionMgmtWeeklyCountTxnCalculation = new CommissionMgmtWeeklyCountTxnCalculation();
													respMsgForWeeklyCountTxn = commissionMgmtWeeklyCountTxnCalculation.callCommissionWeeklyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
												}
												if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
												{
													CommissionMgmtMonthlyCountTxnCalculation commissionMgmtMonthlyCountTxnCalculation = new CommissionMgmtMonthlyCountTxnCalculation();
													respMsgForMonthlyCountTxn = commissionMgmtMonthlyCountTxnCalculation.callCommissionMonthlyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
												}
											}
										}
										else
										{
											// For All AGENCYID and All CountryCurrency
											ArrayList getAgentCommissionDefinationForAllRes = new ArrayList();
								
											try
											{
												getAgentCommissionDefinationForAllRes = getAgentCommissionDefinationTableData(commissionInputData, "All");
												Logger.log("getAgentCommissionDefinationForAllRes :  " + getAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
												
												if(getAgentCommissionDefinationForAllRes != null && getAgentCommissionDefinationForAllRes.size() > 0)
												{
													for(int m=0;m<getAgentCommissionDefinationForAllRes.size();m++)
													{
														String [] temp3			= (String [])getAgentCommissionDefinationForAllRes.get(m);
														commissionStructure			= (temp3[0]  == null) ? ""  :temp3[0];
														commissionPeriod			= (temp3[1]  == null) ? ""  :temp3[1];
														if("PER_TRANSACTION".equalsIgnoreCase(commissionStructure))
														{
															CommissionMgmtPerTxnCalculation commissionMgmtPerTxnCalculation = new CommissionMgmtPerTxnCalculation();
															respMsg = commissionMgmtPerTxnCalculation.callCommissionPerTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
														}
														if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
														{
															CommissionMgmtWeeklyTxnAmountCalculation commissionMgmtWeeklyTxnAmountCalculation = new CommissionMgmtWeeklyTxnAmountCalculation();
															respMsgForWeeklyTxnAmt = commissionMgmtWeeklyTxnAmountCalculation.callCommissionWeeklyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
														}
														if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
														{
															CommissionMgmtMonthlyTxnAmountCalculation commissionMgmtMonthlyTxnAmountCalculation = new CommissionMgmtMonthlyTxnAmountCalculation();
															respMsgForMonthlyTxnAmt = commissionMgmtMonthlyTxnAmountCalculation.callCommissionMonthlyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
														}
														if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
														{
															CommissionMgmtWeeklyCountTxnCalculation commissionMgmtWeeklyCountTxnCalculation = new CommissionMgmtWeeklyCountTxnCalculation();
															respMsgForWeeklyCountTxn = commissionMgmtWeeklyCountTxnCalculation.callCommissionWeeklyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
														}
														if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
														{
															CommissionMgmtMonthlyCountTxnCalculation commissionMgmtMonthlyCountTxnCalculation = new CommissionMgmtMonthlyCountTxnCalculation();
															respMsgForMonthlyCountTxn = commissionMgmtMonthlyCountTxnCalculation.callCommissionMonthlyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
														}
													}
												}
												else
												{
													Logger.log("No Defination found :  ", logFileName, logName, null, Logger.INFO);
												}
											}
											catch(Throwable t)
											{
												Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName, logName, t, Logger.CRITICAL);
											}
										}
									}
									catch(Throwable t)
									{
										Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName, logName, t, Logger.CRITICAL);
									}
								}
							}
							catch(Throwable t)
							{
								Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName, logName, t, Logger.CRITICAL);
							}
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t, Logger.CRITICAL);
					}
				}
				else if("RECV".equalsIgnoreCase(commissionDetailsRequestDTO.getRemitType()))
				{
					// For Specific AGENCYID and CountryCurrency
					ArrayList getAgentCommissionDefinationTableDataResult = new ArrayList();

					try
					{
						getAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableData(commissionInputData,"Both");
						Logger.log("getAgentCommissionDefinationTableDataResult :  " + getAgentCommissionDefinationTableDataResult.size(), logFileName, logName, null, Logger.INFO);
						
						if(getAgentCommissionDefinationTableDataResult != null && getAgentCommissionDefinationTableDataResult.size() > 0)
						{
							for(int n=0;n<getAgentCommissionDefinationTableDataResult.size();n++)
							{
								String [] temp4			= (String [])getAgentCommissionDefinationTableDataResult.get(n);
								commissionStructure			= (temp4[0]  == null) ? ""  :temp4[0];
								commissionPeriod			= (temp4[1]  == null) ? ""  :temp4[1];
								
								if("PER_TRANSACTION".equalsIgnoreCase(commissionStructure))
								{
									CommissionMgmtPerTxnCalculation commissionMgmtPerTxnCalculation = new CommissionMgmtPerTxnCalculation();
									respMsg = commissionMgmtPerTxnCalculation.callCommissionPerTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
								}
								if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
								{
									CommissionMgmtWeeklyTxnAmountCalculation commissionMgmtWeeklyTxnAmountCalculation = new CommissionMgmtWeeklyTxnAmountCalculation();
									respMsgForWeeklyTxnAmt = commissionMgmtWeeklyTxnAmountCalculation.callCommissionWeeklyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
								}
								if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
								{
									CommissionMgmtMonthlyTxnAmountCalculation commissionMgmtMonthlyTxnAmountCalculation = new CommissionMgmtMonthlyTxnAmountCalculation();
									respMsgForMonthlyTxnAmt = commissionMgmtMonthlyTxnAmountCalculation.callCommissionMonthlyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
								}
								if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
								{
									CommissionMgmtWeeklyCountTxnCalculation commissionMgmtWeeklyCountTxnCalculation = new CommissionMgmtWeeklyCountTxnCalculation();
									respMsgForWeeklyCountTxn = commissionMgmtWeeklyCountTxnCalculation.callCommissionWeeklyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
								}
								if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
								{
									CommissionMgmtMonthlyCountTxnCalculation commissionMgmtMonthlyCountTxnCalculation = new CommissionMgmtMonthlyCountTxnCalculation();
									respMsgForMonthlyCountTxn = commissionMgmtMonthlyCountTxnCalculation.callCommissionMonthlyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
								}
							}
							
						}
						else
						{
							// For Specific AGENCYID and All CountryCurrency
							ArrayList getAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

							try
							{
								getAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"SpecificAgency");
								Logger.log("getAgentCommissionDefinationForSpecificAgencyRes :  " + getAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);
								
								if(getAgentCommissionDefinationForSpecificAgencyRes != null && getAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
								{
									for(int p=0;p<getAgentCommissionDefinationForSpecificAgencyRes.size();p++)
									{
										String [] temp5			= (String [])getAgentCommissionDefinationForSpecificAgencyRes.get(p);
										commissionStructure			= (temp5[0]  == null) ? ""  :temp5[0];
										commissionPeriod			= (temp5[1]  == null) ? ""  :temp5[1];
										
										if("PER_TRANSACTION".equalsIgnoreCase(commissionStructure))
										{
											CommissionMgmtPerTxnCalculation commissionMgmtPerTxnCalculation = new CommissionMgmtPerTxnCalculation();
											respMsg = commissionMgmtPerTxnCalculation.callCommissionPerTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
										}
										if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
										{
											CommissionMgmtWeeklyTxnAmountCalculation commissionMgmtWeeklyTxnAmountCalculation = new CommissionMgmtWeeklyTxnAmountCalculation();
											respMsgForWeeklyTxnAmt = commissionMgmtWeeklyTxnAmountCalculation.callCommissionWeeklyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
										}
										if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
										{
											CommissionMgmtMonthlyTxnAmountCalculation commissionMgmtMonthlyTxnAmountCalculation = new CommissionMgmtMonthlyTxnAmountCalculation();
											respMsgForMonthlyTxnAmt = commissionMgmtMonthlyTxnAmountCalculation.callCommissionMonthlyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
										}
										if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
										{
											CommissionMgmtWeeklyCountTxnCalculation commissionMgmtWeeklyCountTxnCalculation = new CommissionMgmtWeeklyCountTxnCalculation();
											respMsgForWeeklyCountTxn = commissionMgmtWeeklyCountTxnCalculation.callCommissionWeeklyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
										}
										if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
										{
											CommissionMgmtMonthlyCountTxnCalculation commissionMgmtMonthlyCountTxnCalculation = new CommissionMgmtMonthlyCountTxnCalculation();
											respMsgForMonthlyCountTxn = commissionMgmtMonthlyCountTxnCalculation.callCommissionMonthlyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
										}
									}
								}
								else
								{
									// For All AGENCYID and Specific CountryCurrency
									ArrayList getAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

									try
									{
										getAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"SpecificCountryCurrency");
										Logger.log("getAgentCommissionDefinationForSpecificCntCurrRes :  " + getAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);
										
										if(getAgentCommissionDefinationForSpecificCntCurrRes != null && getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
										{
											for(int r=0;r<getAgentCommissionDefinationForSpecificCntCurrRes.size();r++)
											{
												String [] temp6			= (String [])getAgentCommissionDefinationForSpecificCntCurrRes.get(r);
												commissionStructure			= (temp6[0]  == null) ? ""  :temp6[0];
												commissionPeriod			= (temp6[1]  == null) ? ""  :temp6[1];
												
												if("PER_TRANSACTION".equalsIgnoreCase(commissionStructure))
												{
													CommissionMgmtPerTxnCalculation commissionMgmtPerTxnCalculation = new CommissionMgmtPerTxnCalculation();
													respMsg = commissionMgmtPerTxnCalculation.callCommissionPerTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
												}
												if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
												{
													CommissionMgmtWeeklyTxnAmountCalculation commissionMgmtWeeklyTxnAmountCalculation = new CommissionMgmtWeeklyTxnAmountCalculation();
													respMsgForWeeklyTxnAmt = commissionMgmtWeeklyTxnAmountCalculation.callCommissionWeeklyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
												}
												if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
												{
													CommissionMgmtMonthlyTxnAmountCalculation commissionMgmtMonthlyTxnAmountCalculation = new CommissionMgmtMonthlyTxnAmountCalculation();
													respMsgForMonthlyTxnAmt = commissionMgmtMonthlyTxnAmountCalculation.callCommissionMonthlyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
												}
												if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
												{
													CommissionMgmtWeeklyCountTxnCalculation commissionMgmtWeeklyCountTxnCalculation = new CommissionMgmtWeeklyCountTxnCalculation();
													respMsgForWeeklyCountTxn = commissionMgmtWeeklyCountTxnCalculation.callCommissionWeeklyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
												}
												if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
												{
													CommissionMgmtMonthlyCountTxnCalculation commissionMgmtMonthlyCountTxnCalculation = new CommissionMgmtMonthlyCountTxnCalculation();
													respMsgForMonthlyCountTxn = commissionMgmtMonthlyCountTxnCalculation.callCommissionMonthlyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
												}
											}
										}
										else
										{
											// For All AGENCYID and All CountryCurrency
											ArrayList getAgentCommissionDefinationForAllRes = new ArrayList();

											try
											{
												getAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableData(commissionInputData,"All");
												Logger.log("getAgentCommissionDefinationForAllRes :  " + getAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName, logName, t, Logger.CRITICAL);
											}
											
											if(getAgentCommissionDefinationForAllRes != null && getAgentCommissionDefinationForAllRes.size() > 0)
											{
												for(int a=0;a<getAgentCommissionDefinationForAllRes.size();a++)
												{
													String [] temp7			= (String [])getAgentCommissionDefinationForAllRes.get(a);
													commissionStructure			= (temp7[0]  == null) ? ""  :temp7[0];
													commissionPeriod			= (temp7[1]  == null) ? ""  :temp7[1];
													
													if("PER_TRANSACTION".equalsIgnoreCase(commissionStructure))
													{
														CommissionMgmtPerTxnCalculation commissionMgmtPerTxnCalculation = new CommissionMgmtPerTxnCalculation();
														respMsg = commissionMgmtPerTxnCalculation.callCommissionPerTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
													}
													if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
													{
														CommissionMgmtWeeklyTxnAmountCalculation commissionMgmtWeeklyTxnAmountCalculation = new CommissionMgmtWeeklyTxnAmountCalculation();
														respMsgForWeeklyTxnAmt = commissionMgmtWeeklyTxnAmountCalculation.callCommissionWeeklyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
													}
													if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
													{
														CommissionMgmtMonthlyTxnAmountCalculation commissionMgmtMonthlyTxnAmountCalculation = new CommissionMgmtMonthlyTxnAmountCalculation();
														respMsgForMonthlyTxnAmt = commissionMgmtMonthlyTxnAmountCalculation.callCommissionMonthlyTxnAmount(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
													}
													if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
													{
														CommissionMgmtWeeklyCountTxnCalculation commissionMgmtWeeklyCountTxnCalculation = new CommissionMgmtWeeklyCountTxnCalculation();
														respMsgForWeeklyCountTxn = commissionMgmtWeeklyCountTxnCalculation.callCommissionWeeklyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
													}
													if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
													{
														CommissionMgmtMonthlyCountTxnCalculation commissionMgmtMonthlyCountTxnCalculation = new CommissionMgmtMonthlyCountTxnCalculation();
														respMsgForMonthlyCountTxn = commissionMgmtMonthlyCountTxnCalculation.callCommissionMonthlyCountTxn(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType());
													}
												}
											}
											else
											{
												Logger.log("No Defination found Recv :  ", logFileName, logName, null, Logger.INFO);
											}	
										}	
									}
									catch(Throwable t)
									{
										Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName, logName, t, Logger.CRITICAL);
									}
								}
							}
							catch(Throwable t)
							{
								Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", logFileName, logName, t, Logger.CRITICAL);
							}
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in getAgentCommissionDefinationTableDataResult ", logFileName, logName, t, Logger.CRITICAL);
					}
				}
				else
				{
					Logger.log("No Records found :  ", logFileName, logName, null, Logger.INFO);
				}
			}
		}
		
		try
		{
			com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon2 = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();
			autoDisbFileTransmissionDaemon2.sendTransactionApi(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn());
		}
		catch(Throwable t)
		{
			Logger.log("Error while calling sendTxnApi:"+t, logFileName, logName, t, Logger.CRITICAL);
		}
			

		CommissionDetailsResponseDTO commissionDetailsResponseDTO = new CommissionDetailsResponseDTO();
		
		commissionDetailsResponseDTO.setRequestId(commissionDetailsRequestDTO.getRequestId());
		commissionDetailsResponseDTO.setResponseType(commissionDetailsRequestDTO.getRequestType());
		commissionDetailsResponseDTO.setGroupId(commissionDetailsRequestDTO.getGroupId());
		commissionDetailsResponseDTO.setResponseId(commissionDetailsRequestDTO.getRemitRequestId());
		commissionDetailsResponseDTO.setRgtn(commissionDetailsRequestDTO.getRgtn());
		commissionDetailsResponseDTO.setRemitType(commissionDetailsRequestDTO.getRemitType());
		commissionDetailsResponseDTO.setSuccessMsgForPerTxn(respMsg);
		commissionDetailsResponseDTO.setSuccessMsgForWeelyTxnAmt(respMsgForWeeklyTxnAmt);
		commissionDetailsResponseDTO.setSuccessMsgForMonthlyTxnAmt(respMsgForMonthlyTxnAmt);
		commissionDetailsResponseDTO.setSuccessMsgForWeeklyCountTxn(respMsgForWeeklyCountTxn);
		commissionDetailsResponseDTO.setSuccessMsgForMonthlyCountTxn(respMsgForMonthlyCountTxn);
		
		return commissionDetailsResponseDTO;
	}
	
	public ArrayList getCurrentDateRgtnList(String groupId,String rgtn)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  		
			selectQry.append(" SELECT TOP 1																");
			selectQry.append("		a.agencyId,															");//0
			selectQry.append("		a.sendCountryCode,													");//1
			selectQry.append("		a.sendCurrencyCode,													");//2
			selectQry.append("		a.recvCountryCode,													");//3
			selectQry.append("		a.recvCurrencyCode,													");//4
			selectQry.append("		isNULL(b.PAYOUTPROCESSINGPARTNER,a.PROCESSINGPARTNER),				");//5
			selectQry.append("		a.sendRoleId,														");//6
			selectQry.append("		a.receiveModeCode													");//7
			selectQry.append(" FROM																		");
			selectQry.append(" 	 	transactions a,														");
			selectQry.append(" 	 	TransactionStatusDetails b											");
			selectQry.append(" WHERE  																	");
			selectQry.append("		a.sendGroupId = ?													");
			selectQry.append("	AND	a.rgtn = ?															");
			selectQry.append("	AND	a.rgtn = b.rgtn														");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getCurrentDateRgtnList selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getCurrentDateRgtnList inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCurrentDateRgtnList outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getAgentCommissionDefinationTableData(ArrayList commissionInputData, String definationRule)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  
			selectQry.append(" SELECT TOP 1																	");
			selectQry.append("		commissionStructure,													");//0
			selectQry.append("		commissionPeriod														");//1
			selectQry.append(" FROM																			");
			selectQry.append(" 	 	AgentCommissionShareRuleDtls											");
			selectQry.append(" WHERE  																		");
			selectQry.append("		groupid = ?																");
			selectQry.append(" AND ISACTIVE='Y'																");
			selectQry.append(" AND remitType = 'SEND'														");
			selectQry.append(" AND receiveModeCode = ?														");
			selectQry.append(" AND agencyId = ?																");
			selectQry.append(" AND recvCountryCode = ?														");
			selectQry.append(" AND recvCurrencyCode = ?														");
			selectQry.append(" AND sendCountryCode = ?														");
			selectQry.append(" AND sendCurrencyCode = ?														");
			selectQry.append(" AND roleid = ?																");

			params.add((String)commissionInputData.get(0));
			paramTypes.add(0);
			params.add((String)commissionInputData.get(1));
			paramTypes.add(0);
			if("Both".equalsIgnoreCase(definationRule))
			{
				params.add((String)commissionInputData.get(2));
				paramTypes.add(0);
				params.add((String)commissionInputData.get(3));
				paramTypes.add(0);
				params.add((String)commissionInputData.get(4));
				paramTypes.add(0);
			}
			else if("SpecificAgency".equalsIgnoreCase(definationRule))
			{
				params.add((String)commissionInputData.get(2));
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
			}
			else if("SpecificCountryCurrency".equalsIgnoreCase(definationRule))
			{
				params.add("0");
				paramTypes.add(0);
				params.add((String)commissionInputData.get(3));
				paramTypes.add(0);
				params.add((String)commissionInputData.get(4));
				paramTypes.add(0);
			}
			else if("All".equalsIgnoreCase(definationRule))
			{
				params.add("0");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
			}
			
			params.add((String)commissionInputData.get(5));
			paramTypes.add(0);
			params.add((String)commissionInputData.get(6));
			paramTypes.add(0);
			params.add((String)commissionInputData.get(7));
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)commissionInputData.get(0));
				Logger.log(" getAgentCommissionDefinationTableData selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getAgentCommissionDefinationTableData inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgentCommissionDefinationTableData outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getRecvAgentCommissionDefinationTableData(ArrayList commissionInputData, String definationRule)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  
			selectQry.append(" SELECT TOP 1											");
			selectQry.append("		commissionStructure,							");//0
			selectQry.append("		commissionPeriod								");//1
			selectQry.append(" FROM													");
			selectQry.append(" 	 	AgentCommissionShareRuleDtls					");
			selectQry.append(" WHERE  												");
			selectQry.append("		groupid = ?										");
			selectQry.append(" AND ISACTIVE='Y'										");
			selectQry.append(" AND remitType = 'RECV'								");
			selectQry.append(" AND receiveModeCode = ?								");
			selectQry.append(" AND agencyId = ?										");
			selectQry.append(" AND sendCountryCode = ?								");
			selectQry.append(" AND sendCurrencyCode = ?								");
			selectQry.append(" AND recvCountryCode = ?								");
			selectQry.append(" AND recvCurrencyCode = ?								");
			selectQry.append(" AND roleid = ?										");
			
			params.add((String)commissionInputData.get(0));
			paramTypes.add(0);
			params.add((String)commissionInputData.get(1));
			paramTypes.add(0);
			if("Both".equalsIgnoreCase(definationRule))
			{
				params.add((String)commissionInputData.get(8));
				paramTypes.add(0);
				params.add((String)commissionInputData.get(5));
				paramTypes.add(0);
				params.add((String)commissionInputData.get(6));
				paramTypes.add(0);
			}
			else if("SpecificAgency".equalsIgnoreCase(definationRule))
			{
				params.add((String)commissionInputData.get(8));
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
			}
			else if("SpecificCountryCurrency".equalsIgnoreCase(definationRule))
			{
				params.add("0");
				paramTypes.add(0);
				params.add((String)commissionInputData.get(5));
				paramTypes.add(0);
				params.add((String)commissionInputData.get(6));
				paramTypes.add(0);
			}
			else if("All".equalsIgnoreCase(definationRule))
			{
				params.add("0");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
			}
			
			params.add((String)commissionInputData.get(3));
			paramTypes.add(0);
			params.add((String)commissionInputData.get(4));
			paramTypes.add(0);
			params.add((String)commissionInputData.get(7));
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)commissionInputData.get(0));
				Logger.log(" getRecvAgentCommissionDefinationTableData selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getRecvAgentCommissionDefinationTableData inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvAgentCommissionDefinationTableData outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public String getCheckIsAnyWherePayoutAgency(ArrayList commissionInputData)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                	= new ArrayList();
		String agencyNameForAnywereCheck	= "N";

		try
		{  
			selectQry.append(" SELECT TOP 1																	");
			selectQry.append("		AGENCYNAME																");//0
			selectQry.append(" FROM																			");
			selectQry.append(" 	 	AGENCYMASTER															");
			selectQry.append(" WHERE  																		");
			selectQry.append("		groupid = ?																");
			selectQry.append(" AND ISACTIVE='Y'																");
			selectQry.append(" AND agencyId = ?																");

			params.add((String)commissionInputData.get(0));
			paramTypes.add(0);
			params.add((String)commissionInputData.get(8));
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)commissionInputData.get(0));
				Logger.log(" getCheckIsAnyWherePayoutAgency selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
				
				if(result != null && result.size() > 0)
				{
					for(int i=0;i<result.size();i++)
					{
						String [] temp21	= (String [])result.get(i);
						agencyNameForAnywereCheck = temp21[0] == null ? "N" : temp21[0];
					}
				}
			}
			catch (Throwable t)
			{
				Logger.log("Error in getCheckIsAnyWherePayoutAgency inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCheckIsAnyWherePayoutAgency outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return agencyNameForAnywereCheck.toUpperCase();
	}
}
