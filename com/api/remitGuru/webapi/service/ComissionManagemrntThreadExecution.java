package com.api.remitGuru.webapi.service;

import java.util.ArrayList;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.dao.SQLRepository;
import com.api.remitGuru.web.controller.RGUserController;
import com.api.remitGuru.webapi.entity.CommissionDetailsRequestDTO;
import com.api.remitGuru.webapi.entity.CommissionDetailsResponseDTO;
import com.api.remitGuru.webapi.entity.ExchangeRateRequestDTO;

public class ComissionManagemrntThreadExecution {
	
	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String logName = "ComissionManagemrntThreadExecution", logFileName = "ComissionManagemrntThreadExecution.java";

	public String checkForCommissionDefination(ArrayList commissionReqData, ExchangeRateRequestDTO exRateAPIReqDto)
	{
		String msgForNoDefFound = "";
		String groupId = "", agencyId = "",sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", processingPartner = "", sendRoleId = "", receiveModeCode = "", sendRoleType = "", sendRoleName ="", transactionDestAmount = "", transactionSendAmount = "";
		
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
		transactionSendAmount	= (String)commissionReqData.get(9);
		transactionDestAmount	= (String)commissionReqData.get(10);
		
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
		commissionInputData.add(transactionSendAmount);
		commissionInputData.add(transactionDestAmount);
		
		// For Specific AGENCYID and CountryCurrency
		ArrayList getAgentCommissionDefinationTableDataResult = new ArrayList();
		
		try
		{
			getAgentCommissionDefinationTableDataResult = getAgentCommissionDefinationTableDataForDefCheck(commissionInputData, "Both");
			Logger.log("\n 74 While Transaction booking process Send Section getAgentCommissionDefinationTableDataForDefCheck :  " + getAgentCommissionDefinationTableDataResult.size() +" \n COmmision Request Body:-" +commissionInputData.toString() , logFileName, logName, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("While Transaction booking process Error in getAgentCommissionDefinationTableDataForDefCheck ", logFileName, logName, t, Logger.CRITICAL);
		}
				
		if(getAgentCommissionDefinationTableDataResult != null && getAgentCommissionDefinationTableDataResult.size() > 0)
		{
			exRateAPIReqDto.setSendAgentCommDefFlag("Y");
			String getIsAnyWherePayoutRes = "";
			getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
			Logger.log("83 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
			if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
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
					getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"Both");
					Logger.log("\n 100 getRecvAgentCommissionDefinationTableDataResult :  " + getRecvAgentCommissionDefinationTableDataResult.size(), logFileName, logName, null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getRecvAgentCommissionDefinationTableDataResult ", logFileName, logName, t, Logger.CRITICAL);
				}
					
				if(getRecvAgentCommissionDefinationTableDataResult != null && getRecvAgentCommissionDefinationTableDataResult.size() > 0)
				{
					msgForNoDefFound = "DEFINATION_FOUND";
					exRateAPIReqDto.setSendAgentCommDefFlag("Y");
					return msgForNoDefFound;
				}
				else
				{
					// For Specific AGENCYID and All CountryCurrency
					ArrayList getRecvAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

					try
					{
						getRecvAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"SpecificAgency");
						Logger.log("\n 121 getRecvAgentCommissionDefinationForSpecificAgencyRes :  " + getRecvAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);
					}
					catch(Throwable t)
					{
						Logger.log("Error in getRecvAgentCommissionDefinationForSpecificAgencyRes ", logFileName, logName, t, Logger.CRITICAL);
					}
							
					if(getRecvAgentCommissionDefinationForSpecificAgencyRes != null && getRecvAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
					{
						msgForNoDefFound = "DEFINATION_FOUND";
						exRateAPIReqDto.setSendAgentCommDefFlag("Y");
						return msgForNoDefFound;
					}
					else
					{
						// For All AGENCYID and Specific CountryCurrency
						ArrayList getRecvAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

						try
						{
							getRecvAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"SpecificCountryCurrency");
							Logger.log("\n 142 getRecvAgentCommissionDefinationForSpecificCntCurrRes :  " + getRecvAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);
						}
						catch(Throwable t)
						{
							Logger.log("Error in getRecvAgentCommissionDefinationForSpecificCntCurrRes ", logFileName, logName, t, Logger.CRITICAL);
						}
									
						if(getRecvAgentCommissionDefinationForSpecificCntCurrRes != null && getRecvAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
						{
							msgForNoDefFound = "DEFINATION_FOUND";
							exRateAPIReqDto.setSendAgentCommDefFlag("Y");
							return msgForNoDefFound;
						}
						else
						{
							// For All AGENCYID and All CountryCurrency
							ArrayList getRecvAgentCommissionDefinationForAllRes = new ArrayList();

							try
							{
								getRecvAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"All");
								Logger.log("\n 163 getRecvAgentCommissionDefinationForAllRes :  " + getRecvAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getRecvAgentCommissionDefinationForAllRes ", logFileName, logName, t, Logger.CRITICAL);
							}
										
							if(getRecvAgentCommissionDefinationForAllRes != null && getRecvAgentCommissionDefinationForAllRes.size() > 0)
							{
								msgForNoDefFound = "DEFINATION_FOUND";
								exRateAPIReqDto.setSendAgentCommDefFlag("Y");
								return msgForNoDefFound;
							}
							else
							{
								msgForNoDefFound = "NO_DEFINATION_FOUND";
								Logger.log("172 While Transaction booking process No Defination found Recv :  ", logFileName, logName, null, Logger.INFO);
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
				getAgentCommissionDefinationForSpecificAgencyRes = getAgentCommissionDefinationTableDataForDefCheck(commissionInputData, "SpecificAgency");
				Logger.log("\n 197 While Transaction booking process  getAgentCommissionDefinationTableDataForDefCheck :  " + getAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("While Transaction booking process Error in getAgentCommissionDefinationTableDataForDefCheck ", logFileName, logName, t, Logger.CRITICAL);
			}
			
			if(getAgentCommissionDefinationForSpecificAgencyRes != null && getAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
			{
				exRateAPIReqDto.setSendAgentCommDefFlag("Y");
				String getIsAnyWherePayoutRes = "";
				getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
				Logger.log("201 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
				if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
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
						getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"Both");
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
							getRecvAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"SpecificAgency");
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
								getRecvAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"SpecificCountryCurrency");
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
									getRecvAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"All");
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
					getAgentCommissionDefinationForSpecificCntCurrRes = getAgentCommissionDefinationTableDataForDefCheck(commissionInputData, "SpecificCountryCurrency");
					Logger.log("\n 316 While Transaction booking process getAgentCommissionDefinationForSpecificCntCurrRes :  " + getAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("While Transaction booking process Error in getAgentCommissionDefinationForSpecificCntCurrRes ", logFileName, logName, t, Logger.CRITICAL);
				}
					
				if(getAgentCommissionDefinationForSpecificCntCurrRes != null && getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
				{
					exRateAPIReqDto.setSendAgentCommDefFlag("Y");
					String getIsAnyWherePayoutRes = "";
					getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
					Logger.log("319 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
					if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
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
							getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"Both");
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
								getRecvAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"SpecificAgency");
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
									getRecvAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"SpecificCountryCurrency");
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
										getRecvAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"All");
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
						getAgentCommissionDefinationForAllRes = getAgentCommissionDefinationTableDataForDefCheck(commissionInputData, "All");
						Logger.log("\n 435 While Transaction booking process getAgentCommissionDefinationForAllRes :  " + getAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
					}
					catch(Throwable t)
					{
						Logger.log("While Transaction booking process Error in getAgentCommissionDefinationForAllRes ", logFileName, logName, t, Logger.CRITICAL);
					}
							
					if(getAgentCommissionDefinationForAllRes != null && getAgentCommissionDefinationForAllRes.size() > 0)
					{
						exRateAPIReqDto.setSendAgentCommDefFlag("Y");
						String getIsAnyWherePayoutRes = "";
						getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
						Logger.log("437 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
						if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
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
								getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"Both");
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
									getRecvAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"SpecificAgency");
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
										getRecvAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"SpecificCountryCurrency");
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
											getRecvAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableDataForDefCheck(commissionInputData,"All");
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
	
	public String checkAmountAndCountDef(ArrayList commissionReqData, ExchangeRateRequestDTO exRateAPIReqDto)
	{
		String msgForNoDefFound = "";
		String groupId = "", agencyId = "",sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", processingPartner = "", sendRoleId = "", receiveModeCode = "", sendRoleType = "", sendRoleName ="", transactionDestAmount = "", transactionSendAmount = "";
		String commissionStructure = "", commissionPeriod = "";
		String checkAmountAndCountDefRes = "";
		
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
		transactionSendAmount	= (String)commissionReqData.get(9);
		transactionDestAmount	= (String)commissionReqData.get(10);
		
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
		commissionInputData.add(transactionSendAmount);
		commissionInputData.add(transactionDestAmount);
		
		// For Specific AGENCYID and CountryCurrency
		ArrayList getAgentCommissionDefinationTableDataResult = new ArrayList();
		
		try
		{
			getAgentCommissionDefinationTableDataResult = getAgentCommissionDefinationAmountCountTableData(commissionInputData, "Both");
			Logger.log("584 While Transaction booking process Send Section getAgentCommissionDefinationTableDataForDefCheck :  " + getAgentCommissionDefinationTableDataResult.size() +"\n CommisionInputData Request Body:- "  + commissionInputData.toString(),   logFileName, logName, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("While Transaction booking process Error in getAgentCommissionDefinationTableDataForDefCheck ", logFileName, logName, t, Logger.CRITICAL);
		}
		
		if(getAgentCommissionDefinationTableDataResult != null && getAgentCommissionDefinationTableDataResult.size() > 0)
		{
			
			for(int j=0;j<getAgentCommissionDefinationTableDataResult.size();j++)
			{
				String [] temp			= (String [])getAgentCommissionDefinationTableDataResult.get(j);
				commissionStructure			= (temp[0]  == null) ? ""  :temp[0];
				commissionPeriod			= (temp[1]  == null) ? ""  :temp[1];
			
				Logger.log("584 For Specific AGENCYID and CountryCurrency commissionStructure :  " + commissionStructure, logFileName, logName, null, Logger.INFO);
				
				if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
				{
					String respMsgForWeeklyTxnAmt = checkTransactionAmountWeeklyDef(commissionInputData,"Both", exRateAPIReqDto.getSendAgentCommDefFlag());
					checkAmountAndCountDefRes = respMsgForWeeklyTxnAmt;
				}
				if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
				{
					String respMsgForMonthlyTxnAmt = checkTransactionAmountMonthlyDef(commissionInputData,"Both", exRateAPIReqDto.getSendAgentCommDefFlag());
					checkAmountAndCountDefRes =  respMsgForMonthlyTxnAmt;
				}
				if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
				{
					String respMsgForWeeklyCountTxn = checkCountOfTransactionWeeklyDef(commissionInputData,"Both", exRateAPIReqDto.getSendAgentCommDefFlag());
					checkAmountAndCountDefRes =  respMsgForWeeklyCountTxn;
				}
				if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
				{
					String respMsgForMonthlyCountTxn = checkCountOfTransactionMonthlyDef(commissionInputData,"Both", exRateAPIReqDto.getSendAgentCommDefFlag());
					checkAmountAndCountDefRes = respMsgForMonthlyCountTxn;
				}
			}
		}
		else
		{
			// For Specific AGENCYID and All CountryCurrency
			ArrayList getAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();
		
			try
			{
				getAgentCommissionDefinationForSpecificAgencyRes = getAgentCommissionDefinationAmountCountTableData(commissionInputData, "SpecificAgency");
				Logger.log("getAgentCommissionDefinationForSpecificAgencyRes :  " + getAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);
				
				if(getAgentCommissionDefinationForSpecificAgencyRes != null && getAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
				{
					
					for(int k=0;k<getAgentCommissionDefinationForSpecificAgencyRes.size();k++)
					{
						String [] temp8			= (String [])getAgentCommissionDefinationForSpecificAgencyRes.get(k);
						commissionStructure			= (temp8[0]  == null) ? ""  :temp8[0];
						commissionPeriod			= (temp8[1]  == null) ? ""  :temp8[1];
						Logger.log("640 For Specific AGENCYID and All CountryCurrency commissionStructure :  " + commissionStructure + "\n commissionPeriod : " + commissionPeriod, logFileName, logName, null, Logger.INFO);
						if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
						{
							String respMsgForWeeklyTxnAmt = checkTransactionAmountWeeklyDef(commissionInputData,"SpecificAgency", exRateAPIReqDto.getSendAgentCommDefFlag());
							checkAmountAndCountDefRes = respMsgForWeeklyTxnAmt;
						}
						if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
						{
							String respMsgForMonthlyTxnAmt = checkTransactionAmountMonthlyDef(commissionInputData,"SpecificAgency", exRateAPIReqDto.getSendAgentCommDefFlag());
							checkAmountAndCountDefRes = respMsgForMonthlyTxnAmt;
						}
						if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
						{
							String respMsgForWeeklyCountTxn = checkCountOfTransactionWeeklyDef(commissionInputData,"SpecificAgency", exRateAPIReqDto.getSendAgentCommDefFlag());
							checkAmountAndCountDefRes = respMsgForWeeklyCountTxn;
						}
						if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
						{
							String respMsgForMonthlyCountTxn = checkCountOfTransactionMonthlyDef(commissionInputData,"SpecificAgency", exRateAPIReqDto.getSendAgentCommDefFlag());
							checkAmountAndCountDefRes = respMsgForMonthlyCountTxn;
						}
					}
				}
				else
				{
					// For All AGENCYID and Specific CountryCurrency
					ArrayList getAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();
				
					try
					{
						getAgentCommissionDefinationForSpecificCntCurrRes = getAgentCommissionDefinationAmountCountTableData(commissionInputData, "SpecificCountryCurrency");
						Logger.log("getAgentCommissionDefinationForSpecificCntCurrRes :  " + getAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);
						
						if(getAgentCommissionDefinationForSpecificCntCurrRes != null && getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
						{
							
							for(int l=0;l<getAgentCommissionDefinationForSpecificCntCurrRes.size();l++)
							{
								String [] temp2			= (String [])getAgentCommissionDefinationForSpecificCntCurrRes.get(l);
								commissionStructure			= (temp2[0]  == null) ? ""  :temp2[0];
								commissionPeriod			= (temp2[1]  == null) ? ""  :temp2[1];
								
								Logger.log("681 For All AGENCYID and Specific CountryCurrency commissionStructure :  " + commissionStructure + "\n commissionPeriod : " + commissionPeriod, logFileName, logName, null, Logger.INFO);
								if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
								{
									String respMsgForWeeklyTxnAmt = checkTransactionAmountWeeklyDef(commissionInputData, "SpecificCountryCurrency", exRateAPIReqDto.getSendAgentCommDefFlag());
									checkAmountAndCountDefRes = respMsgForWeeklyTxnAmt;
								}
								if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
								{
									String respMsgForMonthlyTxnAmt = checkTransactionAmountMonthlyDef(commissionInputData, "SpecificCountryCurrency", exRateAPIReqDto.getSendAgentCommDefFlag());
									checkAmountAndCountDefRes = respMsgForMonthlyTxnAmt;
								}
								if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
								{
									String respMsgForWeeklyCountTxn = checkCountOfTransactionWeeklyDef(commissionInputData, "SpecificCountryCurrency", exRateAPIReqDto.getSendAgentCommDefFlag());
									checkAmountAndCountDefRes = respMsgForWeeklyCountTxn;
								}
								if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
								{
									String respMsgForMonthlyCountTxn = checkCountOfTransactionMonthlyDef(commissionInputData, "SpecificCountryCurrency", exRateAPIReqDto.getSendAgentCommDefFlag());
									checkAmountAndCountDefRes = respMsgForMonthlyCountTxn;
								}
							}
						}
						else
						{
							// For All AGENCYID and All CountryCurrency
							ArrayList getAgentCommissionDefinationForAllRes = new ArrayList();
				
							try
							{
								getAgentCommissionDefinationForAllRes = getAgentCommissionDefinationAmountCountTableData(commissionInputData, "All");
								Logger.log("\n 747 getAgentCommissionDefinationForAllRes :  " + getAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
								
								if(getAgentCommissionDefinationForAllRes != null && getAgentCommissionDefinationForAllRes.size() > 0)
								{
									exRateAPIReqDto.setSendAgentCommDefFlag("Yes");
									for(int m=0;m<getAgentCommissionDefinationForAllRes.size();m++)
									{
										String [] temp3			= (String [])getAgentCommissionDefinationForAllRes.get(m);
										commissionStructure			= (temp3[0]  == null) ? ""  :temp3[0];
										commissionPeriod			= (temp3[1]  == null) ? ""  :temp3[1];
										
										Logger.log("681 For All AGENCYID and All CountryCurrency commissionStructure :  " + commissionStructure + "\n commissionPeriod : " + commissionPeriod, logFileName, logName, null, Logger.INFO);
										
										if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
										{
											String respMsgForWeeklyTxnAmt = checkTransactionAmountWeeklyDef(commissionInputData, "All", exRateAPIReqDto.getSendAgentCommDefFlag());
											checkAmountAndCountDefRes = respMsgForWeeklyTxnAmt;
										}
										if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
										{
											String respMsgForMonthlyTxnAmt = checkTransactionAmountMonthlyDef(commissionInputData, "All", exRateAPIReqDto.getSendAgentCommDefFlag());
											checkAmountAndCountDefRes = respMsgForMonthlyTxnAmt;
										}
										if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
										{
											String respMsgForWeeklyCountTxn = checkCountOfTransactionWeeklyDef(commissionInputData, "All", exRateAPIReqDto.getSendAgentCommDefFlag());
											checkAmountAndCountDefRes = respMsgForWeeklyCountTxn;
										}
										if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
										{
											String respMsgForMonthlyCountTxn = checkCountOfTransactionMonthlyDef(commissionInputData, "All", exRateAPIReqDto.getSendAgentCommDefFlag());
											checkAmountAndCountDefRes = respMsgForMonthlyCountTxn;
										}
									}
								}
								else
								{
									Logger.log("No Defination found :  ", logFileName, logName, null, Logger.INFO);
									checkAmountAndCountDefRes = "NO_DEFINATION_FOUND";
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
		
		Logger.log( "\n 792 checkAmountAndCountDefRes : " + checkAmountAndCountDefRes + "\n exRateAPIReqDto.getSendAgentCommDefFlag(): " + exRateAPIReqDto.getSendAgentCommDefFlag(), logFileName, logName, null, Logger.INFO);
		
		if("DEFINATION_FOUND".equalsIgnoreCase(checkAmountAndCountDefRes) || "Y".equalsIgnoreCase(exRateAPIReqDto.getSendAgentCommDefFlag()))
		{
			checkAmountAndCountDefRes = checkAmountAndCountDefForRecv(commissionReqData,exRateAPIReqDto.getSendAgentCommDefFlag());
			 return checkAmountAndCountDefRes;
		}
		else
		{
			return checkAmountAndCountDefRes;
		}
	}
	
	public String checkAmountAndCountDefForRecv(ArrayList commissionReqData, String sendAgentCommDefFlag)
	{
		String msgForNoDefFound = "";
		String groupId = "", agencyId = "",sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", processingPartner = "", sendRoleId = "", receiveModeCode = "", sendRoleType = "", sendRoleName ="", transactionDestAmount = "", transactionSendAmount = "";
		String commissionStructure = "", commissionPeriod = "";
		String checkAmountAndCountDefRes = "";
		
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
		transactionSendAmount	= (String)commissionReqData.get(9);
		transactionDestAmount	= (String)commissionReqData.get(10);
		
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
		commissionInputData.add(transactionSendAmount);
		commissionInputData.add(transactionDestAmount);
		
		String getIsAnyWherePayoutRes = "";
		getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
		Logger.log("868 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
		if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
		{
			checkAmountAndCountDefRes = "DEFINATION_FOUND";
		}
		else
		{
			// For Specific AGENCYID and CountryCurrency
			ArrayList getRecvAgentCommissionDefinationTableDataResult = new ArrayList();

			try
			{
				getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationAmountCountTableData(commissionInputData,"Both");
				Logger.log("864 getRecvAgentCommissionDefinationTableDataResult :  " + getRecvAgentCommissionDefinationTableDataResult.size(), logFileName, logName, null, Logger.INFO);
				
				if(getRecvAgentCommissionDefinationTableDataResult != null && getRecvAgentCommissionDefinationTableDataResult.size() > 0)
				{
					for(int n=0;n<getRecvAgentCommissionDefinationTableDataResult.size();n++)
					{
						String [] temp4			= (String [])getRecvAgentCommissionDefinationTableDataResult.get(n);
						commissionStructure			= (temp4[0]  == null) ? ""  :temp4[0];
						commissionPeriod			= (temp4[1]  == null) ? ""  :temp4[1];
						
						if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
						{
							String respMsgForWeeklyTxnAmt = checkTransactionAmountWeeklyDef(commissionInputData, "Both", sendAgentCommDefFlag);
							checkAmountAndCountDefRes = respMsgForWeeklyTxnAmt;
						}
						if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
						{
							String respMsgForMonthlyTxnAmt = checkTransactionAmountMonthlyDef(commissionInputData, "Both", sendAgentCommDefFlag);
							checkAmountAndCountDefRes = respMsgForMonthlyTxnAmt;
						}
						if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
						{
							String respMsgForWeeklyCountTxn = checkCountOfTransactionWeeklyDef(commissionInputData, "Both", sendAgentCommDefFlag);
							checkAmountAndCountDefRes = respMsgForWeeklyCountTxn;
						}
						if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
						{
							String respMsgForMonthlyCountTxn = checkCountOfTransactionMonthlyDef(commissionInputData, "Both", sendAgentCommDefFlag);
							checkAmountAndCountDefRes = respMsgForMonthlyCountTxn;
						}
					}
				}
				else
				{
					// For Specific AGENCYID and All CountryCurrency
					ArrayList getAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

					try
					{
						getAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationAmountCountTableData(commissionInputData,"SpecificAgency");
						Logger.log("914 getAgentCommissionDefinationForSpecificAgencyRes :  " + getAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);
						
						if(getAgentCommissionDefinationForSpecificAgencyRes != null && getAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
						{
							for(int p=0;p<getAgentCommissionDefinationForSpecificAgencyRes.size();p++)
							{
								String [] temp5			= (String [])getAgentCommissionDefinationForSpecificAgencyRes.get(p);
								commissionStructure			= (temp5[0]  == null) ? ""  :temp5[0];
								commissionPeriod			= (temp5[1]  == null) ? ""  :temp5[1];
								
								if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
								{
									String respMsgForWeeklyTxnAmt = checkTransactionAmountWeeklyDef(commissionInputData, "SpecificAgency", sendAgentCommDefFlag);
									checkAmountAndCountDefRes = respMsgForWeeklyTxnAmt;
								}
								if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
								{
									String respMsgForMonthlyTxnAmt = checkTransactionAmountMonthlyDef(commissionInputData, "SpecificAgency", sendAgentCommDefFlag);
									checkAmountAndCountDefRes = respMsgForMonthlyTxnAmt;
								}
								if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
								{
									String respMsgForWeeklyCountTxn = checkCountOfTransactionWeeklyDef(commissionInputData, "SpecificAgency", sendAgentCommDefFlag);
									checkAmountAndCountDefRes = respMsgForWeeklyCountTxn;
								}
								if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
								{
									String respMsgForMonthlyCountTxn = checkCountOfTransactionMonthlyDef(commissionInputData, "SpecificAgency", sendAgentCommDefFlag);
									checkAmountAndCountDefRes = respMsgForMonthlyCountTxn;
								}
							}
						}
						else
						{
							// For All AGENCYID and Specific CountryCurrency
							ArrayList getAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

							try
							{
								getAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationAmountCountTableData(commissionInputData,"SpecificCountryCurrency");
								Logger.log("964 getAgentCommissionDefinationForSpecificCntCurrRes :  " + getAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);
								
								if(getAgentCommissionDefinationForSpecificCntCurrRes != null && getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
								{
									for(int r=0;r<getAgentCommissionDefinationForSpecificCntCurrRes.size();r++)
									{
										String [] temp6			= (String [])getAgentCommissionDefinationForSpecificCntCurrRes.get(r);
										commissionStructure			= (temp6[0]  == null) ? ""  :temp6[0];
										commissionPeriod			= (temp6[1]  == null) ? ""  :temp6[1];
										
										if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
										{
											String respMsgForWeeklyTxnAmt = checkTransactionAmountWeeklyDef(commissionInputData, "SpecificCountryCurrency", sendAgentCommDefFlag);
											checkAmountAndCountDefRes = respMsgForWeeklyTxnAmt;
										}
										if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
										{
											String respMsgForMonthlyTxnAmt = checkTransactionAmountMonthlyDef(commissionInputData, "SpecificCountryCurrency", sendAgentCommDefFlag);
											checkAmountAndCountDefRes = respMsgForMonthlyTxnAmt;
										}
										if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
										{
											String respMsgForWeeklyCountTxn = checkCountOfTransactionWeeklyDef(commissionInputData, "SpecificCountryCurrency", sendAgentCommDefFlag);
											checkAmountAndCountDefRes = respMsgForWeeklyCountTxn;
										}
										if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
										{
											String respMsgForMonthlyCountTxn = checkCountOfTransactionMonthlyDef(commissionInputData, "SpecificCountryCurrency", sendAgentCommDefFlag);
											checkAmountAndCountDefRes = respMsgForMonthlyCountTxn;
										}
									}
								}
								else
								{
									// For All AGENCYID and All CountryCurrency
									ArrayList getAgentCommissionDefinationForAllRes = new ArrayList();

									try
									{
										getAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationAmountCountTableData(commissionInputData,"All");
										Logger.log("1012 getAgentCommissionDefinationForAllRes :  " + getAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName, logName, t, Logger.CRITICAL);
									}
									
									Logger.log("1019 getAgentCommissionDefinationForAllRes :  ", logFileName, logName, null, Logger.INFO);
									if(getAgentCommissionDefinationForAllRes != null && getAgentCommissionDefinationForAllRes.size() > 0)
									{
										for(int a=0;a<getAgentCommissionDefinationForAllRes.size();a++)
										{
											String [] temp7			= (String [])getAgentCommissionDefinationForAllRes.get(a);
											commissionStructure			= (temp7[0]  == null) ? ""  :temp7[0];
											commissionPeriod			= (temp7[1]  == null) ? ""  :temp7[1];
											
											if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
											{
												String respMsgForWeeklyTxnAmt = checkTransactionAmountWeeklyDef(commissionInputData, "All", sendAgentCommDefFlag);
												checkAmountAndCountDefRes = respMsgForWeeklyTxnAmt;
											}
											if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
											{
												String respMsgForMonthlyTxnAmt = checkTransactionAmountMonthlyDef(commissionInputData, "All", sendAgentCommDefFlag);
												checkAmountAndCountDefRes = respMsgForMonthlyTxnAmt;
											}
											if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
											{
												String respMsgForWeeklyCountTxn = checkCountOfTransactionWeeklyDef(commissionInputData, "All", sendAgentCommDefFlag);
												checkAmountAndCountDefRes = respMsgForWeeklyCountTxn;
											}
											if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
											{
												String respMsgForMonthlyCountTxn = checkCountOfTransactionMonthlyDef(commissionInputData, "All", sendAgentCommDefFlag);
												checkAmountAndCountDefRes = respMsgForMonthlyCountTxn;
											}
										}
									}
									else
									{
										Logger.log("1242 No Defination found Recv :  ", logFileName, logName, null, Logger.INFO);
										checkAmountAndCountDefRes = "NO_DEFINATION_FOUND";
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
		return checkAmountAndCountDefRes;
	}
	
	public String checkAmountAndCountDefForRecvMoney(ArrayList commissionReqData)
	{
		String msgForNoDefFound = "";
		String groupId = "", agencyId = "",sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", processingPartner = "", sendRoleId = "", receiveModeCode = "", sendRoleType = "", sendRoleName ="", transactionDestAmount = "", transactionSendAmount = "";
		String commissionStructure = "", commissionPeriod = "";
		String checkAmountAndCountDefRes = "";
		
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
		transactionSendAmount	= (String)commissionReqData.get(9);
		transactionDestAmount	= (String)commissionReqData.get(10);
		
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
		commissionInputData.add(transactionSendAmount);
		commissionInputData.add(transactionDestAmount);
		
		String getIsAnyWherePayoutRes = "";
		getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
		Logger.log("868 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
		if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
		{
			checkAmountAndCountDefRes = "DEFINATION_FOUND";
		}
		else
		{
			// For Specific AGENCYID and CountryCurrency
			ArrayList getRecvAgentCommissionDefinationTableDataResult = new ArrayList();

			try
			{
				getRecvAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationAmountCountTableData(commissionInputData,"Both");
				Logger.log("864 getRecvAgentCommissionDefinationTableDataResult :  " + getRecvAgentCommissionDefinationTableDataResult.size(), logFileName, logName, null, Logger.INFO);
				
				if(getRecvAgentCommissionDefinationTableDataResult != null && getRecvAgentCommissionDefinationTableDataResult.size() > 0)
				{
					for(int n=0;n<getRecvAgentCommissionDefinationTableDataResult.size();n++)
					{
						String [] temp4			= (String [])getRecvAgentCommissionDefinationTableDataResult.get(n);
						commissionStructure			= (temp4[0]  == null) ? ""  :temp4[0];
						commissionPeriod			= (temp4[1]  == null) ? ""  :temp4[1];
						
						if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
						{
							String respMsgForWeeklyTxnAmt = checkTransactionAmountWeeklyDefRecvMoney(commissionInputData, "Both");
							checkAmountAndCountDefRes = respMsgForWeeklyTxnAmt;
						}
						if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
						{
							String respMsgForMonthlyTxnAmt = checkTransactionAmountMonthlyDefRecvMoney(commissionInputData, "Both");
							checkAmountAndCountDefRes = respMsgForMonthlyTxnAmt;
						}
						if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
						{
							String respMsgForWeeklyCountTxn = checkCountOfTransactionWeeklyDefRecvMoney(commissionInputData, "Both");
							checkAmountAndCountDefRes = respMsgForWeeklyCountTxn;
						}
						if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
						{
							String respMsgForMonthlyCountTxn = checkCountOfTransactionMonthlyDefRecvMoney(commissionInputData, "Both");
							checkAmountAndCountDefRes = respMsgForMonthlyCountTxn;
						}
					}
				}
				else
				{
					// For Specific AGENCYID and All CountryCurrency
					ArrayList getAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

					try
					{
						getAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationAmountCountTableData(commissionInputData,"SpecificAgency");
						Logger.log("914 getAgentCommissionDefinationForSpecificAgencyRes :  " + getAgentCommissionDefinationForSpecificAgencyRes.size(), logFileName, logName, null, Logger.INFO);
						
						if(getAgentCommissionDefinationForSpecificAgencyRes != null && getAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
						{
							for(int p=0;p<getAgentCommissionDefinationForSpecificAgencyRes.size();p++)
							{
								String [] temp5			= (String [])getAgentCommissionDefinationForSpecificAgencyRes.get(p);
								commissionStructure			= (temp5[0]  == null) ? ""  :temp5[0];
								commissionPeriod			= (temp5[1]  == null) ? ""  :temp5[1];
								
								if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
								{
									String respMsgForWeeklyTxnAmt = checkTransactionAmountWeeklyDefRecvMoney(commissionInputData, "SpecificAgency");
									checkAmountAndCountDefRes = respMsgForWeeklyTxnAmt;
								}
								if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
								{
									String respMsgForMonthlyTxnAmt = checkTransactionAmountMonthlyDefRecvMoney(commissionInputData, "SpecificAgency");
									checkAmountAndCountDefRes = respMsgForMonthlyTxnAmt;
								}
								if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
								{
									String respMsgForWeeklyCountTxn = checkCountOfTransactionWeeklyDefRecvMoney(commissionInputData, "SpecificAgency");
									checkAmountAndCountDefRes = respMsgForWeeklyCountTxn;
								}
								if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
								{
									String respMsgForMonthlyCountTxn = checkCountOfTransactionMonthlyDefRecvMoney(commissionInputData, "SpecificAgency");
									checkAmountAndCountDefRes = respMsgForMonthlyCountTxn;
								}
							}
						}
						else
						{
							// For All AGENCYID and Specific CountryCurrency
							ArrayList getAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

							try
							{
								getAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationAmountCountTableData(commissionInputData,"SpecificCountryCurrency");
								Logger.log("964 getAgentCommissionDefinationForSpecificCntCurrRes :  " + getAgentCommissionDefinationForSpecificCntCurrRes.size(), logFileName, logName, null, Logger.INFO);
								
								if(getAgentCommissionDefinationForSpecificCntCurrRes != null && getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
								{
									for(int r=0;r<getAgentCommissionDefinationForSpecificCntCurrRes.size();r++)
									{
										String [] temp6			= (String [])getAgentCommissionDefinationForSpecificCntCurrRes.get(r);
										commissionStructure			= (temp6[0]  == null) ? ""  :temp6[0];
										commissionPeriod			= (temp6[1]  == null) ? ""  :temp6[1];
										
										if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
										{
											String respMsgForWeeklyTxnAmt = checkTransactionAmountWeeklyDefRecvMoney(commissionInputData, "SpecificCountryCurrency");
											checkAmountAndCountDefRes = respMsgForWeeklyTxnAmt;
										}
										if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
										{
											String respMsgForMonthlyTxnAmt = checkTransactionAmountMonthlyDefRecvMoney(commissionInputData, "SpecificCountryCurrency");
											checkAmountAndCountDefRes = respMsgForMonthlyTxnAmt;
										}
										if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
										{
											String respMsgForWeeklyCountTxn = checkCountOfTransactionWeeklyDefRecvMoney(commissionInputData, "SpecificCountryCurrency");
											checkAmountAndCountDefRes = respMsgForWeeklyCountTxn;
										}
										if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
										{
											String respMsgForMonthlyCountTxn = checkCountOfTransactionMonthlyDefRecvMoney(commissionInputData, "SpecificCountryCurrency");
											checkAmountAndCountDefRes = respMsgForMonthlyCountTxn;
										}
									}
								}
								else
								{
									// For All AGENCYID and All CountryCurrency
									ArrayList getAgentCommissionDefinationForAllRes = new ArrayList();

									try
									{
										getAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationAmountCountTableData(commissionInputData,"All");
										Logger.log("1012 getAgentCommissionDefinationForAllRes :  " + getAgentCommissionDefinationForAllRes.size(), logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in getAgentCommissionDefinationForAllRes ", logFileName, logName, t, Logger.CRITICAL);
									}
									
									Logger.log("1019 getAgentCommissionDefinationForAllRes :  ", logFileName, logName, null, Logger.INFO);
									if(getAgentCommissionDefinationForAllRes != null && getAgentCommissionDefinationForAllRes.size() > 0)
									{
										for(int a=0;a<getAgentCommissionDefinationForAllRes.size();a++)
										{
											String [] temp7			= (String [])getAgentCommissionDefinationForAllRes.get(a);
											commissionStructure			= (temp7[0]  == null) ? ""  :temp7[0];
											commissionPeriod			= (temp7[1]  == null) ? ""  :temp7[1];
											
											if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
											{
												String respMsgForWeeklyTxnAmt = checkTransactionAmountWeeklyDefRecvMoney(commissionInputData, "All");
												checkAmountAndCountDefRes = respMsgForWeeklyTxnAmt;
											}
											if("TRANSACTION_AMOUNT".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
											{
												String respMsgForMonthlyTxnAmt = checkTransactionAmountMonthlyDefRecvMoney(commissionInputData, "All");
												checkAmountAndCountDefRes = respMsgForMonthlyTxnAmt;
											}
											if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "W".equalsIgnoreCase(commissionPeriod))
											{
												String respMsgForWeeklyCountTxn = checkCountOfTransactionWeeklyDefRecvMoney(commissionInputData, "All");
												checkAmountAndCountDefRes = respMsgForWeeklyCountTxn;
											}
											if("COUNT_OF_TRANSACTION".equalsIgnoreCase(commissionStructure) && "M".equalsIgnoreCase(commissionPeriod))
											{
												String respMsgForMonthlyCountTxn = checkCountOfTransactionMonthlyDefRecvMoney(commissionInputData, "All");
												checkAmountAndCountDefRes = respMsgForMonthlyCountTxn;
											}
										}
									}
									else
									{
										Logger.log("1242 No Defination found Recv :  ", logFileName, logName, null, Logger.INFO);
										checkAmountAndCountDefRes = "NO_DEFINATION_FOUND";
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
		return checkAmountAndCountDefRes;
	}
	
	public String AllModesOfCommissionCalculation(CommissionDetailsRequestDTO commissionDetailsRequestDTO) throws Throwable {
		
		String respMsg = "", respMsgForWeeklyTxnAmt = "", respMsgForMonthlyTxnAmt = "", respMsgForWeeklyCountTxn = "", respMsgForMonthlyCountTxn = "";
		String agencyId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", bookingDate = "", receiveModeCode = "", processingPartner = "", enteredAmount = "", recvAmount = "", sendRoleId = "", groupTxnFee = "", custTxnFee = "", totalspread = "", feeFlatPercFlag = "", amountToChargedOn = "0";
		String commissionCalculationResponse = "fail";
		ArrayList getRgtnData = new ArrayList();
		ArrayList getTxnCommData = new ArrayList();
	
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
				
				String commissionStructure = "", commissionPeriod = "",feeTax="",feeTaxPercentage="";
			
				agencyId				= (temp1[0]  == null) ? ""  :temp1[0];
				sendCountryCode			= (temp1[1]  == null) ? ""  :temp1[1];
				sendCurrencyCode		= (temp1[2]  == null) ? ""  :temp1[2];
				recvCountryCode			= (temp1[3]  == null) ? ""  :temp1[3];
				recvCurrencyCode		= (temp1[4]  == null) ? ""  :temp1[4];
				processingPartner		= (temp1[5]  == null) ? ""  :temp1[5];
				sendRoleId				= (temp1[6]  == null) ? ""  :temp1[6];
				receiveModeCode			= (temp1[7]  == null) ? ""  :temp1[7];
				feeTax					= (temp1[8]  == null) ? ""  :temp1[8];
				feeTaxPercentage		= (temp1[9]  == null) ? ""  :temp1[9];
				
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
													Logger.log("1000 No Defination found :  ", logFileName, logName, null, Logger.INFO);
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
					
					try
					{
						getTxnCommData = new ArrayList();
						getTxnCommData = getCommissionDtls(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn());
						Logger.log("getTxnCommData :  " + getTxnCommData.size(), logFileName, logName, null, Logger.INFO);
						
						
						 if(getTxnCommData.size() > 0){
							 
								String calSendShareAmnt="",calSendShareAmntInShareCurncy="",sendSareCurrencyCode="",sendTreasuryRate="";
								for(int z=0;z<getTxnCommData.size();z++)
								{
									String [] temp8			= (String [])getTxnCommData.get(z);
									calSendShareAmnt						= (temp8[0]  == null) ? ""  :temp8[0];
									calSendShareAmntInShareCurncy			= (temp8[1]  == null) ? ""  :temp8[1];
									sendSareCurrencyCode					= (temp8[2]  == null) ? ""  :temp8[2];
									sendTreasuryRate						= (temp8[3]  == null) ? ""  :temp8[3];
								
								}
							 int resultTax = updateTxnTaxCommData(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType(),calSendShareAmnt,calSendShareAmntInShareCurncy,feeTax,feeTaxPercentage,sendCurrencyCode,sendSareCurrencyCode,sendTreasuryRate,"","");
							 
						 }
					}
					catch(Throwable t)
					{
						Logger.log("Error in send getTxnCommData ", logFileName, logName, t, Logger.CRITICAL);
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
												Logger.log("1242 No Defination found Recv :  ", logFileName, logName, null, Logger.INFO);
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
					
					try
					{
						getTxnCommData = new ArrayList();
						getTxnCommData = getCommissionDtls(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn());
						Logger.log("getTxnCommData recv :  " + getTxnCommData.size(), logFileName, logName, null, Logger.INFO);
						
						
						 if(getTxnCommData.size() > 0){
							 
								String calSendShareAmnt="",calSendShareAmntInShareCurncy="",sendSareCurrencyCode="",sendTreasuryRate="",calRecvShareAmnt="",recvTreasuryRate="",fxRateRecvAgent="",fxRateRecvAgentRecvAmount="",recvfeeTax="",recvAmountTaxInRecvCurrency="",recvAmountTaxInRecvInUSD="";
								for(int z=0;z<getTxnCommData.size();z++)
								{
									String [] temp8			= (String [])getTxnCommData.get(z);
									calSendShareAmnt						= (temp8[0]  == null) ? "0"  :temp8[0];
									calSendShareAmntInShareCurncy			= (temp8[1]  == null) ? "0"  :temp8[1];
									sendSareCurrencyCode					= (temp8[2]  == null) ? ""  :temp8[2];
									sendTreasuryRate						= (temp8[3]  == null) ? "0"  :temp8[3];
									calRecvShareAmnt						= (temp8[4]  == null) ? "0"  :temp8[4];
									recvTreasuryRate						= (temp8[5]  == null) ? "0"  :temp8[5];
									fxRateRecvAgent   						= (temp8[6]  == null) ? "0"  :temp8[6];
									fxRateRecvAgentRecvAmount   			= (temp8[7]  == null) ? "0"  :temp8[7];
									recvfeeTax   							= (temp8[8]  == null) ? "0"  :temp8[8];
									recvAmountTaxInRecvCurrency 			= (temp8[9]  == null) ? "0"  :temp8[9];
									recvAmountTaxInRecvInUSD  				= (temp8[10]  == null) ? "0"  :temp8[10];
								Logger.log("calRecvShareAmnt recv :  " + calRecvShareAmnt + "\nfxRateRecvAgent:"+fxRateRecvAgent+"\nfxRateRecvAgentRecvAmount:"+fxRateRecvAgentRecvAmount+"\nrecvfeeTax:"+recvfeeTax+"\nrecvAmountTaxInRecvCurrency:"+recvAmountTaxInRecvCurrency+"\nrecvAmountTaxInRecvInUSD:"+recvAmountTaxInRecvInUSD, logFileName, logName, null, Logger.INFO);
								}
								
							 int resultTax = updateTxnTaxCommData(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),commissionDetailsRequestDTO.getRemitType(),calRecvShareAmnt,calSendShareAmntInShareCurncy,feeTax,feeTaxPercentage,recvCurrencyCode,sendSareCurrencyCode,recvTreasuryRate,recvAmountTaxInRecvCurrency,recvAmountTaxInRecvInUSD);
							 
						 }
					}
					catch(Throwable t)
					{
						Logger.log("Error in recv getTxnCommData ", logFileName, logName, t, Logger.CRITICAL);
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
			
			ArrayList stsResult = new ArrayList();
			stsResult = getTxnStatus(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn(),"");
			
			if(stsResult != null && stsResult.size() > 0)
			{
				Logger.log("exist check:"+stsResult.size()+":rgtn:"+commissionDetailsRequestDTO.getRgtn(), logFileName , logName, null, Logger.INFO);
			}
			else {
				com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon autoDisbFileTransmissionDaemon2 = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();
				autoDisbFileTransmissionDaemon2.sendTransactionApi(commissionDetailsRequestDTO.getGroupId(),commissionDetailsRequestDTO.getRgtn());
				Logger.log("exist check else rgtn:"+commissionDetailsRequestDTO.getRgtn(), logFileName , logName, null, Logger.INFO);
			}
			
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
		
		if("Per_Txn_done".equalsIgnoreCase(respMsg))
		{
			commissionCalculationResponse = "Per_Txn_done";
		}
		else if("Weekly_Txn_Amt_Done".equalsIgnoreCase(respMsgForWeeklyTxnAmt))
		{
			commissionCalculationResponse = "Weekly_Txn_Amt_Done";
		}
		else if("Monthly_Txn_Amt_Done".equalsIgnoreCase(respMsgForMonthlyTxnAmt))
		{
			commissionCalculationResponse = "Monthly_Txn_Amt_Done";
		}
		else if("Weekly_Count_Of_Txn_Done".equalsIgnoreCase(respMsgForWeeklyCountTxn))
		{
			commissionCalculationResponse = "Weekly_Count_Of_Txn_Done";
		}
		else if("Monthly_Count_Of_Txn_Done".equalsIgnoreCase(respMsgForMonthlyCountTxn))
		{
			commissionCalculationResponse = "Monthly_Count_Of_Txn_Done";
		}
		
		return commissionCalculationResponse;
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
			selectQry.append("		a.receiveModeCode,													");//7
			selectQry.append("		a.feeTax,															");//8
			selectQry.append("		a.feeTaxPercentage													");//9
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
	
	public ArrayList getCommissionDtls(String groupId,String rgtn)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  		
			selectQry.append(" SELECT TOP 1																		");
			selectQry.append("		a.calSendShareAmnt,															");//0
			selectQry.append("		a.calSendShareAmntInShareCurncy	,											");//1
			selectQry.append("		a.sendSareCurrencyCode,														");//2
			selectQry.append("		( select t.usd_recvcurr_transfer_rate from TreasuraryRateMaster t where t.recvCurrencyCode = (  select top 1 b.sendCurrencyCode from transactions b where b.sendGroupId= c.sendGroupId and b.rgtn= c.rgtn ) )	as 	sendTreasuryRate, ");//3
			selectQry.append("		a.calRecvShareAmnt,														");//4
			selectQry.append("		( select t.usd_recvcurr_transfer_rate from TreasuraryRateMaster t where t.recvCurrencyCode = ( select top 1 b.recvCurrencyCode from transactions b where b.sendGroupId= c.sendGroupId and b.rgtn= c.rgtn ) )	as 	recvTreasuryRate, ");//5
			selectQry.append(" 		(case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) as fxRateRecvAgent,			");//6
			selectQry.append(" 		(case when  (case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) > 0 then ( a.calRecvShareAmnt * (case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) ) else '0' end) as fxRateRecvAgentRecvAmount, 			");//7
			selectQry.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCurrencyCode=c.recvCurrencyCode and recordStatus='A' and (case when  (case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) > 0 then ( a.calRecvShareAmnt * (case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) ) else '0' end) between rangeFrom and rangeTo and groupId=c.sendGroupId and roleId=c.sendRoleId and recordStatus='A' and isActive='Y' ) as recvfeeTax , 			");//8
			selectQry.append(" 		(select top 1 ( case when feeTaxFlatPercFlag='P' then ( feeTax * (case when  (case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) > 0 then ( a.calRecvShareAmnt * (case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) ) else '0' end)  ) else feeTax end ) from GroupFeeTaxBreakUp where sendCurrencyCode=c.recvCurrencyCode and recordStatus='A' and (case when  (case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) > 0 then ( a.calRecvShareAmnt * (case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) ) else '0' end) between rangeFrom and rangeTo and groupId=c.sendGroupId and roleId=c.sendRoleId and recordStatus='A' and isActive='Y' ) as recvAmountTaxInRecvCurrency , 			");//9
			selectQry.append(" 		( (select top 1 ( case when feeTaxFlatPercFlag='P' then ( feeTax * (case when  (case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) > 0 then ( a.calRecvShareAmnt * (case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) ) else '0' end)  ) else feeTax end ) from GroupFeeTaxBreakUp where sendCurrencyCode=c.recvCurrencyCode and recordStatus='A' and (case when  (case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) > 0 then ( a.calRecvShareAmnt * (case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and currencycode=c.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when d.payoutProcessingPartner is not null then d.payoutProcessingPartner else c.PROCESSINGPARTNER end) and sellingCurrencyCode=c.recvCurrencyCode ) end ) ) else '0' end) between rangeFrom and rangeTo and groupId=c.sendGroupId and roleId=c.sendRoleId and recordStatus='A' and isActive='Y' ) * ( select t.usd_recvcurr_transfer_rate from TreasuraryRateMaster t where t.recvCurrencyCode = ( select top 1 b.recvCurrencyCode from transactions b where b.sendGroupId= c.sendGroupId and b.rgtn= c.rgtn ) ) ) as	recvAmountTaxInRecvInUSD  			");//10
			
			selectQry.append(" FROM																				");
			selectQry.append(" 	 	GroupTxnComissionDtls a,														");
			selectQry.append(" 	 	transactions c,														");
			selectQry.append(" 	 	TransactionStatusDetails d											");
			
			selectQry.append(" WHERE  																			");
			selectQry.append("		a.groupId = c.sendGroupId																	");
			selectQry.append("	AND	a.groupId = ?																");
			selectQry.append("	AND	a.rgtn = c.rgtn																	");
			selectQry.append("	AND	a.rgtn = d.rgtn																	");
			selectQry.append("	AND	a.rgtn = ?																	");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getCommissionDtls selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getCommissionDtls inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCommissionDtls outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	
	public ArrayList calculateSendTaxComm(String calSendShareAmnt,String calSendShareAmntInShareCurncy,String feeTax,String feeTaxPercentage,String sendCurrencyCode,String sendSareCurrencyCode,String sendTreasuryRate){
		
		ArrayList<String> resultComm = new ArrayList<String>();
		String taxOnSendShareCommShareCurr="0", taxOnSendShareCommUSD="0";
		
		Logger.log(" calSendShareAmnt : " + calSendShareAmnt+"\n calSendShareAmntInShareCurncy:"+calSendShareAmntInShareCurncy+"\n feeTax:"+feeTax+"\n feeTaxPercentage:"+feeTaxPercentage+"\n sendCurrencyCode:"+sendCurrencyCode+"\n sendSareCurrencyCode:"+sendSareCurrencyCode+"\n sendTreasuryRate:"+sendTreasuryRate, logFileName, logName, null, Logger.INFO);
		
		try{
			//if( sendSareCurrencyCode.equalsIgnoreCase("USD") ) {
			if( sendCurrencyCode.equalsIgnoreCase("USD") ) {
				
				if ( !"".equalsIgnoreCase(feeTaxPercentage) && Double.parseDouble(feeTaxPercentage) > 0 ){
					
					taxOnSendShareCommUSD = ""+( (Double.parseDouble(feeTaxPercentage) * Double.parseDouble(calSendShareAmnt) ) / 100 );
					taxOnSendShareCommShareCurr = ""+( (Double.parseDouble(feeTaxPercentage) * Double.parseDouble(calSendShareAmntInShareCurncy) ) / 100 );
				}
				else{
					taxOnSendShareCommUSD = ""+feeTax ;
					taxOnSendShareCommShareCurr = ""+feeTax;
				
				}
			}
			else {
				
				if ( !"".equalsIgnoreCase(feeTaxPercentage) && Double.parseDouble(feeTaxPercentage) > 0 ){
					
					//taxOnSendShareCommUSD = ""+( (Double.parseDouble(feeTaxPercentage) * Double.parseDouble(calSendShareAmnt) ) / 100 );
					//taxOnSendShareCommShareCurr = ""+( (Double.parseDouble(feeTaxPercentage) * Double.parseDouble(calSendShareAmntInShareCurncy) ) / 100 );
					
					double currencyConversionValue = 0.0;
					currencyConversionValue = ( Double.parseDouble(calSendShareAmnt)/Double.parseDouble(sendTreasuryRate) );
					
					taxOnSendShareCommShareCurr = ""+( (Double.parseDouble(feeTaxPercentage) * currencyConversionValue )  / 100 );
					taxOnSendShareCommUSD = ""+( Double.parseDouble(taxOnSendShareCommShareCurr) * Double.parseDouble(sendTreasuryRate) );
					
				}
				else{
					taxOnSendShareCommUSD = ""+( Double.parseDouble(feeTax) * Double.parseDouble(sendTreasuryRate) );
					taxOnSendShareCommShareCurr = ""+feeTax;
				
				}
			}
			
			/*
			else if( sendSareCurrencyCode.equalsIgnoreCase(sendCurrencyCode) ){
				
				if ( !"".equalsIgnoreCase(feeTaxPercentage) && Double.parseDouble(feeTaxPercentage) > 0 ){
					
					taxOnSendShareCommUSD = ""+( ( (Double.parseDouble(feeTaxPercentage) * Double.parseDouble(calSendShareAmnt) ) / 100 ) *  Double.parseDouble(sendTreasuryRate) );
					taxOnSendShareCommShareCurr = ""+( (Double.parseDouble(feeTaxPercentage) * Double.parseDouble(calSendShareAmntInShareCurncy) ) / 100 );
				}
				else{
					taxOnSendShareCommUSD = ""+( Double.parseDouble(feeTax) * Double.parseDouble(sendTreasuryRate) ) ;
					taxOnSendShareCommShareCurr = ""+feeTax;
				
				}
			}
			else{
				taxOnSendShareCommUSD="0";
				taxOnSendShareCommShareCurr="0";
			} */
		}
		catch (Throwable t) {
				Logger.log("Error in calculateSendTaxComm inner ", logFileName, logName, t, Logger.CRITICAL);
		}		
			
			resultComm.add(taxOnSendShareCommUSD);
			resultComm.add(taxOnSendShareCommShareCurr);
			
		return resultComm;
	}
	
	public int updateTxnTaxCommData(String groupId, String rgtn, String remitType,String calSendShareAmnt,String calSendShareAmntInShareCurncy,String feeTax,String feeTaxPercentage,String sendCurrencyCode,String sendSareCurrencyCode,String sendTreasuryRate,String recvAmountTaxInRecvCurrency,String recvAmountTaxInRecvInUSD) {
		
		ArrayList<String> resultSendTaxComm = new ArrayList<String>();
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updResult = -1;
		
		try {
			
			resultSendTaxComm = calculateSendTaxComm( calSendShareAmnt, calSendShareAmntInShareCurncy, feeTax, feeTaxPercentage,sendCurrencyCode,sendSareCurrencyCode,sendTreasuryRate) ;
		
			Logger.log("resultSendTaxComm: "+resultSendTaxComm+"\nremitType:"+remitType, logFileName, logName, null, Logger.INFO);
		
			updQry.append(" UPDATE	GroupTxnComissionDtls  SET					");
			
			if ("SEND".equalsIgnoreCase(remitType)) {
				
				updQry.append("		taxOnSendShareCommShareCurr 		= ?,		");
				updQry.append("		taxOnSendShareCommUSD 				= ?			");
				

				params.add(resultSendTaxComm.get(1));
				paramTypes.add(0);
				params.add(resultSendTaxComm.get(0));
				paramTypes.add(0);
				
			} else if ("RECV".equalsIgnoreCase(remitType)) {
				
				updQry.append("		taxOnRecvShareCommShareCurr 		= ?,		");
				updQry.append("		taxOnRecvShareCommUSD 				= ?			");
				

				params.add(recvAmountTaxInRecvCurrency);
				paramTypes.add(0);
				params.add(recvAmountTaxInRecvInUSD);
				paramTypes.add(0);
				
			}
			
			updQry.append(" WHERE												");
			updQry.append("		groupId				= ?							");
			updQry.append("	AND	RGTN				= ?							");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			try {
				Logger.log(" updateTxnTaxCommData updQry : " + updQry + "\n params : " + params, logFileName, logName, null, Logger.INFO);
				updResult = repository.executeQuery(updQry, params, paramTypes, groupId);

				Logger.log(" updResult : " + updResult, logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateTxnTaxCommData inner ", logFileName, logName, t, Logger.CRITICAL);
				updResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateTxnTaxCommData outer", logFileName, logName, t, Logger.CRITICAL);
			updResult = -1;
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}
		return updResult;
	}
	
	public ArrayList getAgentCommissionDefinationTableData(ArrayList commissionInputData, String definationRule)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		String agencyTypeIdForSlab = getCheckAgencyTypeId((String)commissionInputData.get(0),(String)commissionInputData.get(2));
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
			if("4".equals(agencyTypeIdForSlab))
			{
				selectQry.append("	AND	AGENCYTYPEID = '4'													");	
			}
			else
			{
				selectQry.append("	AND agencyTypeID IN ('2','3','5','6')									");
			}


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
		
		String agencyTypeIdForSlab = getCheckAgencyTypeId((String)commissionInputData.get(0),(String)commissionInputData.get(8));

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
			if("4".equals(agencyTypeIdForSlab))
			{
				selectQry.append("	AND	AGENCYTYPEID = '4'							");	
			}
			else
			{
				selectQry.append("	AND agencyTypeID IN ('2','3','5','6')									");
			}
			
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
	
	public ArrayList getAgentCommissionDefinationAmountCountTableData(ArrayList commissionInputData, String definationRule)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		String agencyTypeIdForSlab = getCheckAgencyTypeId((String)commissionInputData.get(0),(String)commissionInputData.get(2));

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
			selectQry.append(" AND commissionStructure IN ('TRANSACTION_AMOUNT','COUNT_OF_TRANSACTION')			");
			selectQry.append(" AND receiveModeCode = ?														");
			selectQry.append(" AND agencyId = ?																");
			selectQry.append(" AND recvCountryCode = ?														");
			selectQry.append(" AND recvCurrencyCode = ?														");
			selectQry.append(" AND sendCountryCode = ?														");
			selectQry.append(" AND sendCurrencyCode = ?														");
			selectQry.append(" AND roleid = ?																");
			if("4".equals(agencyTypeIdForSlab))
			{
				selectQry.append("	AND	AGENCYTYPEID = '4'													");	
			}
			else
			{
				selectQry.append("	AND agencyTypeID IN ('2','3','5','6')									");
			}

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
	
	public ArrayList getRecvAgentCommissionDefinationAmountCountTableData(ArrayList commissionInputData, String definationRule)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		String agencyTypeIdForSlab = getCheckAgencyTypeId((String)commissionInputData.get(0),(String)commissionInputData.get(8));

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
			selectQry.append(" AND commissionStructure IN ('TRANSACTION_AMOUNT','COUNT_OF_TRANSACTION')			");
			selectQry.append(" AND receiveModeCode = ?								");
			selectQry.append(" AND agencyId = ?										");
			selectQry.append(" AND sendCountryCode = ?								");
			selectQry.append(" AND sendCurrencyCode = ?								");
			selectQry.append(" AND recvCountryCode = ?								");
			selectQry.append(" AND recvCurrencyCode = ?								");
			selectQry.append(" AND roleid = ?										");
			if("4".equals(agencyTypeIdForSlab))
			{
				selectQry.append("	AND	AGENCYTYPEID = '4'							");	
			}
			else
			{
				selectQry.append("	AND agencyTypeID IN ('2','3','5','6')									");
			}
			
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
				Logger.log(" getRecvAgentCommissionDefinationTableData selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() + "\n definationRule : " + definationRule , logFileName, logName, null, Logger.INFO);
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
	
	public ArrayList getAgentCommissionDefinationTableDataForDefCheck(ArrayList commissionInputData, String definationRule)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		String agencyTypeIdForSlab = getCheckAgencyTypeId((String)commissionInputData.get(0),(String)commissionInputData.get(2));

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
			selectQry.append(" AND commissionStructure = 'PER_TRANSACTION'									");
			selectQry.append(" AND receiveModeCode = ?														");
			selectQry.append(" AND agencyId = ?																");
			selectQry.append(" AND recvCountryCode = ?														");
			selectQry.append(" AND recvCurrencyCode = ?														");
			selectQry.append(" AND sendCountryCode = ?														");
			selectQry.append(" AND sendCurrencyCode = ?														");
			selectQry.append(" AND roleid = ?																");
			selectQry.append(" AND ? BETWEEN rangeFrom AND rangeTo											");
			if("4".equals(agencyTypeIdForSlab))
			{
				selectQry.append("	AND	AGENCYTYPEID = '4'													");	
			}
			else
			{
				selectQry.append("	AND agencyTypeID IN ('2','3','5','6')									");
			}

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
			params.add((String)commissionInputData.get(9));
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)commissionInputData.get(0));
				Logger.log(" getAgentCommissionDefinationTableDataForDefCheck selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getAgentCommissionDefinationTableDataForDefCheck inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgentCommissionDefinationTableDataForDefCheck outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getRecvAgentCommissionDefinationTableDataForDefCheck(ArrayList commissionInputData, String definationRule)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		String agencyTypeIdForSlab = getCheckAgencyTypeId((String)commissionInputData.get(0),(String)commissionInputData.get(8));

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
			selectQry.append(" AND commissionStructure = 'PER_TRANSACTION'			");
			selectQry.append(" AND receiveModeCode = ?								");
			selectQry.append(" AND agencyId = ?										");
			selectQry.append(" AND sendCountryCode = ?								");
			selectQry.append(" AND sendCurrencyCode = ?								");
			selectQry.append(" AND recvCountryCode = ?								");
			selectQry.append(" AND recvCurrencyCode = ?								");
			selectQry.append(" AND roleid = ?										");
			selectQry.append(" AND ? BETWEEN rangeFrom AND rangeTo					");
			if("4".equals(agencyTypeIdForSlab))
			{
				selectQry.append("	AND	AGENCYTYPEID = '4'							");	
			}
			else
			{
				selectQry.append("	AND agencyTypeID IN ('2','3','5','6')									");
			}
			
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
			params.add((String)commissionInputData.get(10));
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)commissionInputData.get(0));
				Logger.log(" getRecvAgentCommissionDefinationTableDataForDefCheck selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getRecvAgentCommissionDefinationTableDataForDefCheck inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvAgentCommissionDefinationTableDataForDefCheck outer", logFileName, logName, t, Logger.CRITICAL);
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
	
	public String getCheckAgencyTypeId(String groupId,String agencyId)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                	= new ArrayList();
		String agencyTypeIdRes	= "";

		try
		{  
			selectQry.append(" SELECT TOP 1																	");
			selectQry.append("		AGENCYTYPEID															");//0
			selectQry.append(" FROM																			");
			selectQry.append(" 	 	AGENCYMASTER															");
			selectQry.append(" WHERE  																		");
			selectQry.append("		groupid = ?																");
			selectQry.append(" AND ISACTIVE='Y'																");
			selectQry.append(" AND agencyId = ?																");

			params.add(groupId);
			paramTypes.add(0);
			params.add(agencyId);
			paramTypes.add(0);
			
			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getCheckAgencyTypeId selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
				
				if(result != null && result.size() > 0)
				{
					for(int i=0;i<result.size();i++)
					{
						String [] temp21	= (String [])result.get(i);
						agencyTypeIdRes = temp21[0] == null ? "N" : temp21[0];
					}
				}
			}
			catch (Throwable t)
			{
				Logger.log("Error in getCheckAgencyTypeId inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCheckAgencyTypeId outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return agencyTypeIdRes.toUpperCase();
	}
	
	public String checkTransactionAmountWeeklyDefRecvMoney(ArrayList commissionInputData,String definationRule)
	{
		ArrayList getTotalSumAgencyWiseResult = new ArrayList();
		String totalAgencyAmountForWeek = "0.00";

		String getIsAnyWherePayoutRes = "";
		getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
		Logger.log("2782 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
		if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
		{
			return "DEFINATION_FOUND";
		}
		else
		{
			ArrayList getRecvTotalSumAgencyWiseResult = new ArrayList();
			
			try
			{
				getRecvTotalSumAgencyWiseResult = getTotalSumAgencyWise(commissionInputData,"RECV");
				Logger.log("getRecvTotalSumAgencyWiseResult :  " + getRecvTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
				
				if(getRecvTotalSumAgencyWiseResult != null && getRecvTotalSumAgencyWiseResult.size() > 0)
				{
					for(int k=0;k<getRecvTotalSumAgencyWiseResult.size();k++)
					{
						String [] temp2	= (String [])getRecvTotalSumAgencyWiseResult.get(0);
						totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
						totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) + Double.parseDouble((String)commissionInputData.get(10))));
						Logger.log("Recv Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRecvTotalSumAgencyWiseResult ", logFileName, logName, t, Logger.CRITICAL);
			}
			
			ArrayList getRecvResult = new ArrayList();
			ArrayList configReqData1 = new ArrayList();
			
			configReqData1.add((String)commissionInputData.get(0));
			configReqData1.add("RECV");
			configReqData1.add((String)commissionInputData.get(5)); 
			configReqData1.add((String)commissionInputData.get(6));
			configReqData1.add((String)commissionInputData.get(3));
			configReqData1.add((String)commissionInputData.get(4));
			configReqData1.add((String)commissionInputData.get(8));
			configReqData1.add((String)commissionInputData.get(1));
			configReqData1.add(totalAgencyAmountForWeek);
			
			try
			{
				getRecvResult = getTxnCommissionConfigForRecv(configReqData1,definationRule,"W","TRANSACTION_AMOUNT");
				Logger.log("getRecvResult :  " + getRecvResult.size(), logFileName, logName, null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
			}
		
			if(getRecvResult != null && getRecvResult.size() > 0)
			{
				return "DEFINATION_FOUND";
			}
			else
			{
				return "NO_DEFINATION_FOUND";
			}
		}
	}
	
	public String checkTransactionAmountMonthlyDefRecvMoney(ArrayList commissionInputData,String definationRule)
	{
		ArrayList getTotalSumAgencyWiseResult = new ArrayList();
		String totalAgencyAmountForWeek = "0.00";

		String getIsAnyWherePayoutRes = "";
		getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
		Logger.log("2782 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
		if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
		{
			return "DEFINATION_FOUND";
		}
		else
		{
			ArrayList getRecvTotalSumAgencyWiseResult = new ArrayList();
			
			try
			{
				getRecvTotalSumAgencyWiseResult = getTotalSumAgencyWiseTxnAmountMonthly(commissionInputData,"RECV");
				Logger.log("getRecvTotalSumAgencyWiseResult :  " + getRecvTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
				
				if(getRecvTotalSumAgencyWiseResult != null && getRecvTotalSumAgencyWiseResult.size() > 0)
				{
					for(int k=0;k<getRecvTotalSumAgencyWiseResult.size();k++)
					{
						String [] temp2	= (String [])getRecvTotalSumAgencyWiseResult.get(0);
						totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
						totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) + Double.parseDouble((String)commissionInputData.get(10))));
						Logger.log("Recv Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRecvTotalSumAgencyWiseResult ", logFileName, logName, t, Logger.CRITICAL);
			}
			
			ArrayList getRecvResult = new ArrayList();
			ArrayList configReqData1 = new ArrayList();
			
			configReqData1.add((String)commissionInputData.get(0));
			configReqData1.add("RECV");
			configReqData1.add((String)commissionInputData.get(5));
			configReqData1.add((String)commissionInputData.get(6));
			configReqData1.add((String)commissionInputData.get(3));
			configReqData1.add((String)commissionInputData.get(4));
			configReqData1.add((String)commissionInputData.get(8));
			configReqData1.add((String)commissionInputData.get(1));
			configReqData1.add(totalAgencyAmountForWeek);
			
			try
			{
				getRecvResult = getTxnCommissionConfigForRecv(configReqData1,definationRule,"M","TRANSACTION_AMOUNT");
				Logger.log("getRecvResult :  " + getRecvResult.size(), logFileName, logName, null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
			}
		
			if(getRecvResult != null && getRecvResult.size() > 0)
			{
				return "DEFINATION_FOUND";
			}
			else
			{
				return "NO_DEFINATION_FOUND";
			}
		}
	}
	
	public String checkCountOfTransactionWeeklyDefRecvMoney(ArrayList commissionInputData,String definationRule)
	{
		ArrayList getTotalSumAgencyWiseResult = new ArrayList();
		String totalAgencyAmountForWeek = "0";

		String getIsAnyWherePayoutRes = "";
		getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
		Logger.log("2905 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
		if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
		{
			return "DEFINATION_FOUND";
		}
		else
		{
			ArrayList getRecvTotalSumAgencyWiseResult = new ArrayList();
			
			try
			{
				getRecvTotalSumAgencyWiseResult = getTotalSumAgencyWiseCountWeekly(commissionInputData,"RECV");
				Logger.log("getRecvTotalSumAgencyWiseResult :  " + getRecvTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
				
				if(getRecvTotalSumAgencyWiseResult != null && getRecvTotalSumAgencyWiseResult.size() > 0)
				{
					for(int k=0;k<getRecvTotalSumAgencyWiseResult.size();k++)
					{
						String [] temp2	= (String [])getRecvTotalSumAgencyWiseResult.get(0);
						totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
						totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) +  Double.parseDouble("1")));
						Logger.log("Recv Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRecvTotalSumAgencyWiseResult ", logFileName, logName, t, Logger.CRITICAL);
			}
			
			ArrayList getRecvResult = new ArrayList();
			ArrayList configReqData1 = new ArrayList();
			
			configReqData1.add((String)commissionInputData.get(0));
			configReqData1.add("RECV");
			configReqData1.add((String)commissionInputData.get(5));
			configReqData1.add((String)commissionInputData.get(6));
			configReqData1.add((String)commissionInputData.get(3));
			configReqData1.add((String)commissionInputData.get(4));
			configReqData1.add((String)commissionInputData.get(8));
			configReqData1.add((String)commissionInputData.get(1));
			configReqData1.add(totalAgencyAmountForWeek);
			
			try
			{
				getRecvResult = getTxnCommissionConfigForRecv(configReqData1,definationRule,"W","COUNT_OF_TRANSACTION");
				Logger.log("getRecvResult :  " + getRecvResult.size(), logFileName, logName, null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
			}
		
			if(getRecvResult != null && getRecvResult.size() > 0)
			{
				return "DEFINATION_FOUND";
			}
			else
			{
				return "NO_DEFINATION_FOUND";
			}
		}
	}
	
	public String checkCountOfTransactionMonthlyDefRecvMoney(ArrayList commissionInputData,String definationRule)
	{
		ArrayList getTotalSumAgencyWiseResult = new ArrayList();
		String totalAgencyAmountForWeek = "0.00";
		
		String getIsAnyWherePayoutRes = "";
		getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
		Logger.log("3028 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
		if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
		{
			return "DEFINATION_FOUND";
		}
		else
		{
			ArrayList getRecvTotalSumAgencyWiseResult = new ArrayList();
			
			try
			{
				getRecvTotalSumAgencyWiseResult = getTotalSumAgencyWiseCountMonthly(commissionInputData,"RECV");
				Logger.log("getRecvTotalSumAgencyWiseResult :  " + getRecvTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
				
				if(getRecvTotalSumAgencyWiseResult != null && getRecvTotalSumAgencyWiseResult.size() > 0)
				{
					for(int k=0;k<getRecvTotalSumAgencyWiseResult.size();k++)
					{
						String [] temp2	= (String [])getRecvTotalSumAgencyWiseResult.get(0);
						totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
						totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) + Double.parseDouble("1")));
						Logger.log("Recv Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
					}
				}
			}
			catch(Throwable t)
			{
				Logger.log("Error in getRecvTotalSumAgencyWiseResult ", logFileName, logName, t, Logger.CRITICAL);
			}
			
			ArrayList getRecvResult = new ArrayList();
			ArrayList configReqData1 = new ArrayList();
			
			configReqData1.add((String)commissionInputData.get(0));
			configReqData1.add("RECV");
			configReqData1.add((String)commissionInputData.get(5));
			configReqData1.add((String)commissionInputData.get(6));
			configReqData1.add((String)commissionInputData.get(3));
			configReqData1.add((String)commissionInputData.get(4));
			configReqData1.add((String)commissionInputData.get(8));
			configReqData1.add((String)commissionInputData.get(1));
			configReqData1.add(totalAgencyAmountForWeek);
			
			try
			{
				getRecvResult = getTxnCommissionConfigForRecv(configReqData1,definationRule,"M","COUNT_OF_TRANSACTION");
				Logger.log("getRecvResult :  " + getRecvResult.size(), logFileName, logName, null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTxnCommissionConfigForRecv ", logFileName, logName, t, Logger.CRITICAL);
			}
		
			if(getRecvResult != null && getRecvResult.size() > 0)
			{
				return "DEFINATION_FOUND";
			}
			else
			{
				return "NO_DEFINATION_FOUND";
			}
		}
	}
	
	public String checkTransactionAmountWeeklyDef(ArrayList commissionInputData,String definationRule, String sendAgentCommDefFlag)
	{
		ArrayList getTotalSumAgencyWiseResult = new ArrayList();
		String totalAgencyAmountForWeek = "0.00";
		
		try
		{
			getTotalSumAgencyWiseResult = getTotalSumAgencyWise(commissionInputData,"SEND");
			Logger.log("Send Section getTotalSumAgencyWiseResult :  " + getTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
			
			if(getTotalSumAgencyWiseResult != null && getTotalSumAgencyWiseResult.size() > 0)
			{
				for(int j=0;j<getTotalSumAgencyWiseResult.size();j++)
				{
					String [] temp2	= (String [])getTotalSumAgencyWiseResult.get(0);
					totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
					totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) + Double.parseDouble((String)commissionInputData.get(9))));
					
					Logger.log("Send Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in totalAgencyAmountForWeek ", logFileName, logName, t, Logger.CRITICAL);
		}
		
		ArrayList getSendResult = new ArrayList();
		ArrayList configReqData = new ArrayList();
		
		configReqData.add((String)commissionInputData.get(0));
		configReqData.add("SEND");
		configReqData.add((String)commissionInputData.get(5));
		configReqData.add((String)commissionInputData.get(6));
		configReqData.add((String)commissionInputData.get(3));
		configReqData.add((String)commissionInputData.get(4));
		configReqData.add((String)commissionInputData.get(2));
		configReqData.add((String)commissionInputData.get(1));
		configReqData.add(totalAgencyAmountForWeek);
	
		try
		{
			getSendResult = getTxnCommissionConfig(configReqData,definationRule,"W","TRANSACTION_AMOUNT");
			Logger.log("\n Send Section getSendResult :  " + getSendResult.size() + "\n totalAgencyAmountForWeek : " + totalAgencyAmountForWeek , logFileName, logName, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSendResult ", logFileName, logName, t, Logger.CRITICAL);
		}
		
		if((getSendResult != null && getSendResult.size() > 0) || "Y".equalsIgnoreCase(sendAgentCommDefFlag))
		{
			String getIsAnyWherePayoutRes = "";
			getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
			Logger.log("2782 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
			if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
			{
				return "DEFINATION_FOUND";
			}
			else
			{
				ArrayList getRecvTotalSumAgencyWiseResult = new ArrayList();
				
				try
				{
					getRecvTotalSumAgencyWiseResult = getTotalSumAgencyWise(commissionInputData,"RECV");
					Logger.log("getRecvTotalSumAgencyWiseResult :  " + getRecvTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
					
					if(getRecvTotalSumAgencyWiseResult != null && getRecvTotalSumAgencyWiseResult.size() > 0)
					{
						for(int k=0;k<getRecvTotalSumAgencyWiseResult.size();k++)
						{
							String [] temp2	= (String [])getRecvTotalSumAgencyWiseResult.get(0);
							totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
							totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) + Double.parseDouble((String)commissionInputData.get(10))));
							Logger.log("Recv Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in getRecvTotalSumAgencyWiseResult ", logFileName, logName, t, Logger.CRITICAL);
				}
				
				ArrayList getRecvResult = new ArrayList();
				ArrayList configReqData1 = new ArrayList();
				
				configReqData1.add((String)commissionInputData.get(0));
				configReqData1.add("RECV");
				configReqData1.add((String)commissionInputData.get(5)); 
				configReqData1.add((String)commissionInputData.get(6));
				configReqData1.add((String)commissionInputData.get(3));
				configReqData1.add((String)commissionInputData.get(4));
				configReqData1.add((String)commissionInputData.get(8));
				configReqData1.add((String)commissionInputData.get(1));
				configReqData1.add(totalAgencyAmountForWeek);
				
				try
				{
					getRecvResult = getTxnCommissionConfigForRecv(configReqData1,definationRule,"W","TRANSACTION_AMOUNT");
					Logger.log("getRecvResult :  " + getRecvResult.size(), logFileName, logName, null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
				}
			
				if(getRecvResult != null && getRecvResult.size() > 0)
				{
					return "DEFINATION_FOUND";
				}
				else
				{
					return "NO_DEFINATION_FOUND";
				}
			}
		}
		else
		{
			return "NO_DEFINATION_FOUND";
		}
	}
	
	public String checkTransactionAmountMonthlyDef(ArrayList commissionInputData,String definationRule, String sendAgentCommDefFlag)
	{
		ArrayList getTotalSumAgencyWiseResult = new ArrayList();
		String totalAgencyAmountForWeek = "0.00";
		
		try
		{
			getTotalSumAgencyWiseResult = getTotalSumAgencyWiseTxnAmountMonthly(commissionInputData,"SEND");
			Logger.log("\n 3360 Send Section getTotalSumAgencyWiseResult :  " + getTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
			
			if(getTotalSumAgencyWiseResult != null && getTotalSumAgencyWiseResult.size() > 0)
			{
				for(int j=0;j<getTotalSumAgencyWiseResult.size();j++)
				{
					String [] temp2	= (String [])getTotalSumAgencyWiseResult.get(0);
					totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
					Logger.log("\n 3368 Send Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
					totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) + Double.parseDouble((String)commissionInputData.get(9))));
					
					Logger.log("\n 3371 Send Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in totalAgencyAmountForWeek ", logFileName, logName, t, Logger.CRITICAL);
		}
		
		ArrayList getSendResult = new ArrayList();
		ArrayList configReqData = new ArrayList();
		
		configReqData.add((String)commissionInputData.get(0));
		configReqData.add("SEND");
		configReqData.add((String)commissionInputData.get(5));
		configReqData.add((String)commissionInputData.get(6));
		configReqData.add((String)commissionInputData.get(3));
		configReqData.add((String)commissionInputData.get(4));
		configReqData.add((String)commissionInputData.get(2));
		configReqData.add((String)commissionInputData.get(1));
		configReqData.add(totalAgencyAmountForWeek);
	
		try
		{
			getSendResult = getTxnCommissionConfig(configReqData,definationRule,"M","TRANSACTION_AMOUNT");
			Logger.log("\n 3396 Send Section getSendResult :  " + getSendResult.size() + "\n totalAgencyAmountForWeek : " + totalAgencyAmountForWeek , logFileName, logName, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSendResult ", logFileName, logName, t, Logger.CRITICAL);
		}

		if((getSendResult != null && getSendResult.size() > 0) || "Y".equalsIgnoreCase(sendAgentCommDefFlag))
		{
			String getIsAnyWherePayoutRes = "";
			getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
			Logger.log("\n 3407 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
			if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
			{
				return "DEFINATION_FOUND";
			}
			else
			{
				ArrayList getRecvTotalSumAgencyWiseResult = new ArrayList();
				
				try
				{
					getRecvTotalSumAgencyWiseResult = getTotalSumAgencyWiseTxnAmountMonthly(commissionInputData,"RECV");
					Logger.log("\n 3419 getRecvTotalSumAgencyWiseResult :  " + getRecvTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
					
					if(getRecvTotalSumAgencyWiseResult != null && getRecvTotalSumAgencyWiseResult.size() > 0)
					{
						for(int k=0;k<getRecvTotalSumAgencyWiseResult.size();k++)
						{
							String [] temp2	= (String [])getRecvTotalSumAgencyWiseResult.get(0);
							totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
							totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) + Double.parseDouble((String)commissionInputData.get(10))));
							Logger.log("\n 3428 Recv Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in getRecvTotalSumAgencyWiseResult ", logFileName, logName, t, Logger.CRITICAL);
				}
				
				ArrayList getRecvResult = new ArrayList();
				ArrayList configReqData1 = new ArrayList();
				
				configReqData1.add((String)commissionInputData.get(0));
				configReqData1.add("RECV");
				configReqData1.add((String)commissionInputData.get(5));
				configReqData1.add((String)commissionInputData.get(6));
				configReqData1.add((String)commissionInputData.get(3));
				configReqData1.add((String)commissionInputData.get(4));
				configReqData1.add((String)commissionInputData.get(8));
				configReqData1.add((String)commissionInputData.get(1));
				configReqData1.add(totalAgencyAmountForWeek);
				
				try
				{
					getRecvResult = getTxnCommissionConfigForRecv(configReqData1,definationRule,"M","TRANSACTION_AMOUNT");
					Logger.log("\n 3453 getRecvResult :  " + getRecvResult.size(), logFileName, logName, null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
				}
			
				if(getRecvResult != null && getRecvResult.size() > 0)
				{
					return "DEFINATION_FOUND";
				}
				else
				{
					return "NO_DEFINATION_FOUND";
				}
			}
		}
		else
		{
			return "NO_DEFINATION_FOUND";
		}
	}
	
	public String checkCountOfTransactionWeeklyDef(ArrayList commissionInputData,String definationRule, String sendAgentCommDefFlag)
	{
		ArrayList getTotalSumAgencyWiseResult = new ArrayList();
		String totalAgencyAmountForWeek = "0";
		
		try
		{
			getTotalSumAgencyWiseResult = getTotalSumAgencyWiseCountWeekly(commissionInputData,"SEND");
			Logger.log("Send Section getTotalSumAgencyWiseResult :  " + getTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
			
			if(getTotalSumAgencyWiseResult != null && getTotalSumAgencyWiseResult.size() > 0)
			{
				for(int j=0;j<getTotalSumAgencyWiseResult.size();j++)
				{
					String [] temp2	= (String [])getTotalSumAgencyWiseResult.get(0);
					totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
					totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) + Double.parseDouble("1")));
					
					Logger.log("Send Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in totalAgencyAmountForWeek ", logFileName, logName, t, Logger.CRITICAL);
		}
		
		ArrayList getSendResult = new ArrayList();
		ArrayList configReqData = new ArrayList();
		
		configReqData.add((String)commissionInputData.get(0));
		configReqData.add("SEND");
		configReqData.add((String)commissionInputData.get(5));
		configReqData.add((String)commissionInputData.get(6));
		configReqData.add((String)commissionInputData.get(3));
		configReqData.add((String)commissionInputData.get(4));
		configReqData.add((String)commissionInputData.get(2));
		configReqData.add((String)commissionInputData.get(1));
		configReqData.add(totalAgencyAmountForWeek);
	
		try
		{
			getSendResult = getTxnCommissionConfig(configReqData,definationRule,"W","COUNT_OF_TRANSACTION");
			Logger.log("\n 3519 Send Section getSendResult :  " + getSendResult.size() + "\n totalAgencyAmountForWeek : " + totalAgencyAmountForWeek , logFileName, logName, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getSendResult ", logFileName, logName, t, Logger.CRITICAL);
		}

		if((getSendResult != null && getSendResult.size() > 0) || "Y".equalsIgnoreCase(sendAgentCommDefFlag))
		{
			String getIsAnyWherePayoutRes = "";
			getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
			Logger.log("\n 3530 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
			if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
			{
				return "DEFINATION_FOUND";
			}
			else
			{
				ArrayList getRecvTotalSumAgencyWiseResult = new ArrayList();
				
				try
				{
					getRecvTotalSumAgencyWiseResult = getTotalSumAgencyWiseCountWeekly(commissionInputData,"RECV");
					Logger.log("getRecvTotalSumAgencyWiseResult :  " + getRecvTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
					
					if(getRecvTotalSumAgencyWiseResult != null && getRecvTotalSumAgencyWiseResult.size() > 0)
					{
						for(int k=0;k<getRecvTotalSumAgencyWiseResult.size();k++)
						{
							String [] temp2	= (String [])getRecvTotalSumAgencyWiseResult.get(0);
							totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
							totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) +  Double.parseDouble("1")));
							Logger.log("Recv Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in getRecvTotalSumAgencyWiseResult ", logFileName, logName, t, Logger.CRITICAL);
				}
				
				ArrayList getRecvResult = new ArrayList();
				ArrayList configReqData1 = new ArrayList();
				
				configReqData1.add((String)commissionInputData.get(0));
				configReqData1.add("RECV");
				configReqData1.add((String)commissionInputData.get(5));
				configReqData1.add((String)commissionInputData.get(6));
				configReqData1.add((String)commissionInputData.get(3));
				configReqData1.add((String)commissionInputData.get(4));
				configReqData1.add((String)commissionInputData.get(8));
				configReqData1.add((String)commissionInputData.get(1));
				configReqData1.add(totalAgencyAmountForWeek);
				
				try
				{
					getRecvResult = getTxnCommissionConfigForRecv(configReqData1,definationRule,"W","COUNT_OF_TRANSACTION");
					Logger.log("getRecvResult :  " + getRecvResult.size(), logFileName, logName, null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
				}
			
				if(getRecvResult != null && getRecvResult.size() > 0)
				{
					return "DEFINATION_FOUND";
				}
				else
				{
					return "NO_DEFINATION_FOUND";
				}
			}
		}
		else
		{
			return "NO_DEFINATION_FOUND";
		}
	}
	
	public String checkCountOfTransactionMonthlyDef(ArrayList commissionInputData,String definationRule, String sendAgentCommDefFlag)
	{
		ArrayList getTotalSumAgencyWiseResult = new ArrayList();
		String totalAgencyAmountForWeek = "0.00";
		
		try
		{
			getTotalSumAgencyWiseResult = getTotalSumAgencyWiseCountMonthly(commissionInputData,"SEND");
			Logger.log("Send Section checkCountOfTransactionMonthlyDef :  " + getTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
			
			if(getTotalSumAgencyWiseResult != null && getTotalSumAgencyWiseResult.size() > 0)
			{
				for(int j=0;j<getTotalSumAgencyWiseResult.size();j++)
				{
					String [] temp2	= (String [])getTotalSumAgencyWiseResult.get(0);
					totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
					totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) + Double.parseDouble("1")));
					
					Logger.log("Send Section checkCountOfTransactionMonthlyDef :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkCountOfTransactionMonthlyDef ", logFileName, logName, t, Logger.CRITICAL);
		}
		
		ArrayList getSendResult = new ArrayList();
		ArrayList configReqData = new ArrayList();
		
		configReqData.add((String)commissionInputData.get(0));
		configReqData.add("SEND");
		configReqData.add((String)commissionInputData.get(5));
		configReqData.add((String)commissionInputData.get(6));
		configReqData.add((String)commissionInputData.get(3));
		configReqData.add((String)commissionInputData.get(4));
		configReqData.add((String)commissionInputData.get(2));
		configReqData.add((String)commissionInputData.get(1));
		configReqData.add(totalAgencyAmountForWeek);
	
		try
		{
			getSendResult = getTxnCommissionConfig(configReqData,definationRule,"M","COUNT_OF_TRANSACTION");
			Logger.log("\n 3642 Send Section checkCountOfTransactionMonthlyDef getTxnCommissionConfig call :  " + getSendResult.size() + "\n totalAgencyAmountForWeek : " + totalAgencyAmountForWeek , logFileName, logName, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnCommissionConfig ", logFileName, logName, t, Logger.CRITICAL);
		}

		if((getSendResult != null && getSendResult.size() > 0) || "Y".equalsIgnoreCase(sendAgentCommDefFlag))
		{
			String getIsAnyWherePayoutRes = "";
			getIsAnyWherePayoutRes = getCheckIsAnyWherePayoutAgency(commissionInputData);
			Logger.log("\n 3653 getIsAnyWherePayoutRes :  " + getIsAnyWherePayoutRes, logFileName, logName, null, Logger.INFO);
			if(getIsAnyWherePayoutRes.toUpperCase().contains("ANYWHERE PAYOUT"))
			{
				return "DEFINATION_FOUND";
			}
			else
			{
				ArrayList getRecvTotalSumAgencyWiseResult = new ArrayList();
				
				try
				{
					getRecvTotalSumAgencyWiseResult = getTotalSumAgencyWiseCountMonthly(commissionInputData,"RECV");
					Logger.log("getRecvTotalSumAgencyWiseResult :  " + getRecvTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
					
					if(getRecvTotalSumAgencyWiseResult != null && getRecvTotalSumAgencyWiseResult.size() > 0)
					{
						for(int k=0;k<getRecvTotalSumAgencyWiseResult.size();k++)
						{
							String [] temp2	= (String [])getRecvTotalSumAgencyWiseResult.get(0);
							totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
							totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) + Double.parseDouble("1")));
							Logger.log("Recv Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
						}
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in getRecvTotalSumAgencyWiseResult ", logFileName, logName, t, Logger.CRITICAL);
				}
				
				ArrayList getRecvResult = new ArrayList();
				ArrayList configReqData1 = new ArrayList();
				
				configReqData1.add((String)commissionInputData.get(0));
				configReqData1.add("RECV");
				configReqData1.add((String)commissionInputData.get(5));
				configReqData1.add((String)commissionInputData.get(6));
				configReqData1.add((String)commissionInputData.get(3));
				configReqData1.add((String)commissionInputData.get(4));
				configReqData1.add((String)commissionInputData.get(8));
				configReqData1.add((String)commissionInputData.get(1));
				configReqData1.add(totalAgencyAmountForWeek);
				
				try
				{
					getRecvResult = getTxnCommissionConfigForRecv(configReqData1,definationRule,"M","COUNT_OF_TRANSACTION");
					Logger.log("getRecvResult :  " + getRecvResult.size(), logFileName, logName, null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getTxnCommissionConfigForRecv ", logFileName, logName, t, Logger.CRITICAL);
				}
			
				if(getRecvResult != null && getRecvResult.size() > 0)
				{
					return "DEFINATION_FOUND";
				}
				else
				{
					return "NO_DEFINATION_FOUND";
				}
			}
		}
		else
		{
			return "NO_DEFINATION_FOUND";
		}
	}
	
	public ArrayList getTotalSumAgencyWise(ArrayList commissionInputData,String remitType)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  
			selectQry.append(" SELECT									");
			if("SEND".equalsIgnoreCase(remitType))
			{
				selectQry.append("		SUM(enteredAmount)			");
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				selectQry.append("		SUM(recvAmount)				");
			}
			selectQry.append(" FROM										");
			selectQry.append(" 	 	transactions						");
			selectQry.append(" WHERE  									");
			selectQry.append("		sendGroupId = ?						");
			if("SEND".equalsIgnoreCase(remitType))
			{
				selectQry.append("	AND	agencyId = ?					");
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				selectQry.append("	AND	PROCESSINGPARTNER = ?			");
			}
			
			selectQry.append("	AND	receiveModeCode = ?						");
			selectQry.append("	AND	bookingDate >=  CONVERT(varchar,DATEADD(wk, FLOOR(DATEDIFF(day,0,current_timestamp)/7.0), 0),23)+ ' 00:00:01:000'						");
			selectQry.append("	AND	bookingDate < GETDATE()						");
			
			params.add((String)commissionInputData.get(0));
			paramTypes.add(0);
			if("SEND".equalsIgnoreCase(remitType))
			{
				params.add((String)commissionInputData.get(2));
				paramTypes.add(0);
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				params.add((String)commissionInputData.get(8));
				paramTypes.add(0);
			}
			params.add((String)commissionInputData.get(1));
			paramTypes.add(0);
			

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)commissionInputData.get(0));
				Logger.log(" getTotalSumAgencyWise selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTotalSumAgencyWise inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTotalSumAgencyWise outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getTotalSumAgencyWiseTxnAmountMonthly(ArrayList commissionInputData,String remitType)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  
			selectQry.append(" SELECT									");
			if("SEND".equalsIgnoreCase(remitType))
			{
				selectQry.append("		SUM(enteredAmount)			");
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				selectQry.append("		SUM(recvAmount)				");
			}
			selectQry.append(" FROM										");
			selectQry.append(" 	 	transactions						");
			selectQry.append(" WHERE  									");
			selectQry.append("		sendGroupId = ?						");
			if("SEND".equalsIgnoreCase(remitType))
			{
				selectQry.append("	AND	agencyId = ?					");
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				selectQry.append("	AND	PROCESSINGPARTNER = ?			");
			}
			
			selectQry.append("	AND	receiveModeCode = ?						");
			selectQry.append("	AND	bookingDate >=  CONVERT(varchar,DATEADD(mm, DATEDIFF(m,0,GETDATE()),0),23)+ ' 00:00:01:000'						");
			selectQry.append("	AND	bookingDate < GETDATE()						");
			
			params.add((String)commissionInputData.get(0));
			paramTypes.add(0);
			if("SEND".equalsIgnoreCase(remitType))
			{
				params.add((String)commissionInputData.get(2));
				paramTypes.add(0);
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				params.add((String)commissionInputData.get(8));
				paramTypes.add(0);
			}
			params.add((String)commissionInputData.get(1));
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)commissionInputData.get(0));
				Logger.log(" getTotalSumAgencyWise selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTotalSumAgencyWise inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTotalSumAgencyWise outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getTotalSumAgencyWiseCountWeekly(ArrayList commissionInputData,String remitType)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  
			selectQry.append(" SELECT									");
			if("SEND".equalsIgnoreCase(remitType))
			{
				selectQry.append("		COUNT(enteredAmount)			");
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				selectQry.append("		COUNT(recvAmount)				");
			}
			selectQry.append(" FROM										");
			selectQry.append(" 	 	transactions						");
			selectQry.append(" WHERE  									");
			selectQry.append("		sendGroupId = ?						");
			if("SEND".equalsIgnoreCase(remitType))
			{
				selectQry.append("	AND	agencyId = ?					");
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				selectQry.append("	AND	PROCESSINGPARTNER = ?			");
			}
			
			selectQry.append("	AND	receiveModeCode = ?						");
			selectQry.append("	AND	bookingDate >=  CONVERT(varchar,DATEADD(wk, FLOOR(DATEDIFF(day,0,current_timestamp)/7.0), 0),23)+ ' 00:00:01:000'						");
			selectQry.append("	AND	bookingDate < GETDATE()						");
			
			params.add((String)commissionInputData.get(0));
			paramTypes.add(0);
			if("SEND".equalsIgnoreCase(remitType))
			{
				params.add((String)commissionInputData.get(2));
				paramTypes.add(0);
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				params.add((String)commissionInputData.get(8));
				paramTypes.add(0);
			}
			params.add((String)commissionInputData.get(1));
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)commissionInputData.get(0));
				Logger.log(" getTotalSumAgencyWise selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTotalSumAgencyWise inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTotalSumAgencyWise outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	
	public ArrayList getTotalSumAgencyWiseCountMonthly(ArrayList commissionInputData,String remitType)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  
			selectQry.append(" SELECT									");
			if("SEND".equalsIgnoreCase(remitType))
			{
				selectQry.append("		COUNT(enteredAmount)			");
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				selectQry.append("		COUNT(recvAmount)				");
			}
			selectQry.append(" FROM										");
			selectQry.append(" 	 	transactions						");
			selectQry.append(" WHERE  									");
			selectQry.append("		sendGroupId = ?						");
			if("SEND".equalsIgnoreCase(remitType))
			{
				selectQry.append("	AND	agencyId = ?					");
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				selectQry.append("	AND	PROCESSINGPARTNER = ?			");
			}
			
			selectQry.append("	AND	receiveModeCode = ?						");
			selectQry.append("	AND	bookingDate >=  CONVERT(varchar,DATEADD(mm, DATEDIFF(m,0,GETDATE()),0),23) + ' 00:00:01:000'						");
			selectQry.append("	AND	bookingDate < GETDATE()						");
			
			params.add((String)commissionInputData.get(0));
			paramTypes.add(0);
			if("SEND".equalsIgnoreCase(remitType))
			{
				params.add((String)commissionInputData.get(2));
				paramTypes.add(0);
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				params.add((String)commissionInputData.get(8));
				paramTypes.add(0);
			}
			params.add((String)commissionInputData.get(1));
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)commissionInputData.get(0));
				Logger.log(" getTotalSumAgencyWise selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTotalSumAgencyWise inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTotalSumAgencyWise outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getTxnCommissionConfig(ArrayList configReqData,String definationRule,String commissionPeriod, String commissionStructure)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		String agencyTypeIdForSlab = getCheckAgencyTypeId((String)configReqData.get(0),(String)configReqData.get(6));

		try
		{	  
			selectQry.append(" SELECT												");
			selectQry.append(" 		commissionStructure,							");//7
			selectQry.append(" 		commissionOn,									");//8
			selectQry.append(" 		rangeFrom,										");//9
			selectQry.append(" 		rangeTo,										");//10
			selectQry.append(" 		remitType,										");//11
			selectQry.append(" 		effectiveDate,									");//12
			selectQry.append(" 		share,											");//13
			selectQry.append(" 		shareType,										");//14
			selectQry.append(" 		parentAgencyShare,								");//15
			selectQry.append(" 		shareCurrencyCode								");//15
			selectQry.append("	FROM												");
			selectQry.append("		AgentCommissionShareRuleDtls					");
			selectQry.append("	WHERE												");
			selectQry.append("		groupId = ?										");
			selectQry.append("	AND	remitType = ?									");	
			selectQry.append("	AND	sendCountryCode = ?								");	
			selectQry.append("	AND	sendCurrencyCode = ?							");	
			selectQry.append("	AND	recvCountryCode = ?								");	
			selectQry.append("	AND	recvCurrencyCode = ?							");	
			selectQry.append("	AND	agencyId = ?									");	
			selectQry.append("	AND	receiveModeCode = ?								");	
			selectQry.append("	AND	isActive = 'Y'									");	
			selectQry.append("	AND ? BETWEEN rangeFrom AND rangeTo					");
			selectQry.append("	AND	commissionPeriod = ?							");	
			selectQry.append("	AND	commissionStructure = ?							");	
			selectQry.append(" AND effectiveDate <= convert(date,GETDATE(),126)		");
			if("4".equals(agencyTypeIdForSlab))
			{
				selectQry.append("	AND	AGENCYTYPEID = '4'							");	
			}
			else
			{
				selectQry.append("	AND agencyTypeID IN ('2','3','5','6')									");
			}
			

			params.add((String)configReqData.get(0));
			paramTypes.add(0); 
			params.add((String)configReqData.get(1));
			paramTypes.add(0);
			params.add((String)configReqData.get(2));
			paramTypes.add(0); 
			params.add((String)configReqData.get(3));
			paramTypes.add(0); 
			if("Both".equalsIgnoreCase(definationRule))
			{
				params.add((String)configReqData.get(4));
				paramTypes.add(0);
				params.add((String)configReqData.get(5));
				paramTypes.add(0);
				params.add((String)configReqData.get(6));
				paramTypes.add(0);
			}
			else if("SpecificAgency".equalsIgnoreCase(definationRule))
			{
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add((String)configReqData.get(6));
				paramTypes.add(0);
			}
			else if("SpecificCountryCurrency".equalsIgnoreCase(definationRule))
			{
				params.add((String)configReqData.get(4));
				paramTypes.add(0);
				params.add((String)configReqData.get(5));
				paramTypes.add(0);
				params.add("0");
				paramTypes.add(0);
			}
			else if("All".equalsIgnoreCase(definationRule))
			{
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("0");
				paramTypes.add(0);
			}
			params.add((String)configReqData.get(7));
			paramTypes.add(0);
			params.add((String)configReqData.get(8));
			paramTypes.add(0);
			params.add(commissionPeriod);
			paramTypes.add(0);
			params.add(commissionStructure);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)configReqData.get(0));
				Logger.log("\n getTxnCommissionConfig \n selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTxnCommissionConfig inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnCommissionConfig outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}

	public ArrayList getTxnCommissionConfigForRecv(ArrayList configReqData,String definationRule,String commissionPeriod, String commissionStructure)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();
		
		String agencyTypeIdForSlab = getCheckAgencyTypeId((String)configReqData.get(0),(String)configReqData.get(6));
		
		try
		{	  
			selectQry.append(" SELECT												");
			selectQry.append(" 		commissionStructure,							");//7
			selectQry.append(" 		commissionOn,									");//8
			selectQry.append(" 		rangeFrom,										");//9
			selectQry.append(" 		rangeTo,										");//10
			selectQry.append(" 		remitType,										");//11
			selectQry.append(" 		effectiveDate,									");//12
			selectQry.append(" 		share,											");//13
			selectQry.append(" 		shareType,										");//14
			selectQry.append(" 		parentAgencyShare,								");//15
			selectQry.append(" 		shareCurrencyCode								");//15
			selectQry.append("	FROM												");
			selectQry.append("		AgentCommissionShareRuleDtls					");
			selectQry.append("	WHERE												");
			selectQry.append("		groupId = ?										");
			selectQry.append("	AND	remitType = ?									");	
			selectQry.append("	AND	recvCountryCode = ?								");	
			selectQry.append("	AND	recvCurrencyCode = ?							");
			selectQry.append("	AND	sendCountryCode = ?								");	
			selectQry.append("	AND	sendCurrencyCode = ?							");			
			selectQry.append("	AND	agencyId = ?									");	
			selectQry.append("	AND	receiveModeCode = ?								");	
			selectQry.append("	AND	isActive = 'Y'									");	
			selectQry.append("	AND ? BETWEEN rangeFrom AND rangeTo					");
			selectQry.append("	AND	commissionPeriod = ?							");	
			selectQry.append("	AND	commissionStructure = ?							");	
			selectQry.append(" AND effectiveDate <= convert(date,GETDATE(),126)		");
			if("4".equals(agencyTypeIdForSlab))
			{
				selectQry.append("	AND	AGENCYTYPEID = '4'							");	
			}
			else
			{
				selectQry.append("	AND agencyTypeID IN ('2','3','5','6')									");
			}
			

			params.add((String)configReqData.get(0));
			paramTypes.add(0); 
			params.add((String)configReqData.get(1));
			paramTypes.add(0);
			params.add((String)configReqData.get(4));
			paramTypes.add(0); 
			params.add((String)configReqData.get(5));
			paramTypes.add(0); 
			if("Both".equalsIgnoreCase(definationRule))
			{
				params.add((String)configReqData.get(2));
				paramTypes.add(0);
				params.add((String)configReqData.get(3));
				paramTypes.add(0);
				params.add((String)configReqData.get(6));
				paramTypes.add(0);
			}
			else if("SpecificAgency".equalsIgnoreCase(definationRule))
			{
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add((String)configReqData.get(6));
				paramTypes.add(0);
			}
			else if("SpecificCountryCurrency".equalsIgnoreCase(definationRule))
			{
				params.add((String)configReqData.get(2));
				paramTypes.add(0);
				params.add((String)configReqData.get(3));
				paramTypes.add(0);
				params.add("0");
				paramTypes.add(0);
			}
			else if("All".equalsIgnoreCase(definationRule))
			{
				params.add("");
				paramTypes.add(0);
				params.add("");
				paramTypes.add(0);
				params.add("0");
				paramTypes.add(0);
			}
			params.add((String)configReqData.get(7));
			paramTypes.add(0);
			params.add((String)configReqData.get(8));
			paramTypes.add(0);
			params.add(commissionPeriod);
			paramTypes.add(0);
			params.add(commissionStructure);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, (String)configReqData.get(0));
				Logger.log("\n getTxnCommissionConfigForRecv \n selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getTxnCommissionConfigForRecv inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnCommissionConfigForRecv outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getTxnStatus(String groupId, String rgtn,String operation)
	{
		ArrayList result   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();

		query.append(" select top 1						");// 										
		query.append(" 		status,                     ");//
		query.append(" 		responsecode                ");//
		query.append(" from                             ");//
		query.append(" 		PBCReqRespDtls              ");//
		
		if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");
			
		query.append(" where                            ");//
		query.append(" 	groupId = ?                     ");//
		query.append(" and rgtn= ?                      ");//
		//query.append(" and responsecode='0'             ");//
		//query.append(" and operation = ?                ");//
		//query.append(" and status in('F','P')           ");//
		//query.append(" order by createdDate desc          ");//
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		//params.add(operation);
		//paramTypes.add(0);

		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("exist in getTxnStatus:"+result.size(), logFileName, logName, null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnStatus:", logFileName,logName, t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return result;
	}
	
}
