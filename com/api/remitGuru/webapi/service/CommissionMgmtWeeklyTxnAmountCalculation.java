package com.api.remitGuru.webapi.service;

import java.util.ArrayList;
import com.api.remitGuru.component.util.Logger;


public class CommissionMgmtWeeklyTxnAmountCalculation {

	com.api.remitGuru.web.controller.SQLRepositoryController repository = new com.api.remitGuru.web.controller.SQLRepositoryController();
	String logName = "CommissionMgmtWeeklyTxnAmountCalculation", logFileName = "CommissionMgmtWeeklyTxnAmountCalculation.java";

	public String callCommissionWeeklyTxnAmount(String groupId,String rgtn,String remitType) {	
		
		String rangeFrom = "", rangeTo = "", effectiveDate = "", sendAmount = "";
		String commissionStructure = "", commissionOn = "", share = "", shareType = "", shareCurrencyCode = "", parentAgencyShare = "", calShareAmt = "0", calSuperShareAmt = "0", usdShareCurrencyRate = "", usdCurrencyRate = "", totalAmount = "0", usdAgentShareCurrencyRate = "";
		double fxGainCharges = 0.0;

		String calSendShareAmnt = "0", calSendShareAmntInShareCurncy = "0",calParentAgntSendShareAmnt="0",calSndParntAgtShrAmtInShareCur="0";
		String calRecvShareAmnt = "0", calRecvShareAmntInShareCurncy = "0",calRecvParentAgntShareAmnt="0",calRecParntAgtShrAmtInShareCur="0";
		String calGroupShareAmnt = "0", calGroupShareAmntInShareCurncy = "0";

		String agencyId = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", bookingDate = "", receiveModeCode = "", processingPartner = "", enteredAmount = "", recvAmount = "", sendRoleId = "", groupTxnFee = "", custTxnFee = "", totalspread = "", feeFlatPercFlag = "", amountToChargedOn = "0";
		String totalAgencyAmountForWeek = "0";
		int counter = 4;
		String noDefFoundSend = "false", noDefFoundRecv = "false";

		ArrayList commissionTypeData = new ArrayList();
		commissionTypeData.add("SERVICECHARGE");
		commissionTypeData.add("ADDITIONALSERVICECHARGE");
		commissionTypeData.add("FXGAIN");
		commissionTypeData.add("PRINCIPALAMOUNT");

		ArrayList getCurrentDateRgtnListResult = new ArrayList();

		try
		{
			getCurrentDateRgtnListResult = getCurrentDateRgtnList(groupId,rgtn);
			Logger.log("getCurrentDateRgtnList :  " + getCurrentDateRgtnListResult.size(), logFileName, logName, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getCurrentDateRgtnList ", logFileName, logName, t, Logger.CRITICAL);
		}

		if(getCurrentDateRgtnListResult != null && getCurrentDateRgtnListResult.size() > 0 && "SEND".equalsIgnoreCase(remitType))
		{
			for(int i=0;i<getCurrentDateRgtnListResult.size();i++)
			{

				String [] temp1	= (String [])getCurrentDateRgtnListResult.get(i);
				agencyId				= (temp1[0]  == null) ? ""  :temp1[0];
				sendCountryCode			= (temp1[1]  == null) ? ""  :temp1[1];
				sendCurrencyCode		= (temp1[2]  == null) ? ""  :temp1[2];
				recvCountryCode			= (temp1[3]  == null) ? ""  :temp1[3];
				recvCurrencyCode		= (temp1[4]  == null) ? ""  :temp1[4];
				bookingDate				= (temp1[5]  == null) ? ""  :temp1[5];
				receiveModeCode			= (temp1[6]  == null) ? ""  :temp1[6];
				processingPartner		= (temp1[7]  == null) ? ""  :temp1[7];
				enteredAmount			= (temp1[8]  == null) ? ""  :temp1[8];
				recvAmount				= (temp1[9]  == null) ? ""  :temp1[9];
				sendRoleId				= (temp1[10] == null) ? ""  :temp1[10];
				groupTxnFee				= (temp1[11] == null) ? ""  :temp1[11];
				custTxnFee				= (temp1[12] == null) ? ""  :temp1[12];
				totalspread				= (temp1[13] == null) ? ""  :temp1[13];
				feeFlatPercFlag			= (temp1[14] == null) ? ""  :temp1[14];
				rgtn					= (temp1[15] == null) ? ""  :temp1[15];
				
				Logger.log("Send Section \n agencyId :  " + agencyId + "\n sendCountryCode : " + sendCountryCode + "\n sendCurrencyCode : " + sendCurrencyCode + "\n recvCountryCode : " + recvCountryCode + "\n recvCurrencyCode : " + recvCurrencyCode + "\n bookingDate : " + bookingDate + "\n receiveModeCode : " + receiveModeCode + "\n processingPartner : " + processingPartner + "\n enteredAmount : " + enteredAmount + "\n recvAmount : " + recvAmount + "\n sendRoleId : " + sendRoleId + "\n groupTxnFee : " + groupTxnFee + "\n custTxnFee : " + custTxnFee + "\n totalspread : " + totalspread + "\n feeFlatPercFlag : " + feeFlatPercFlag + "\n rgtn : " + rgtn, logFileName, logName, null, Logger.INFO);
				
				ArrayList getRgtnResult = new ArrayList();
				try
				{
					getRgtnResult = getRgtnChecked(groupId,rgtn,"SEND");
					Logger.log("getRgtnResult :  " + getRgtnResult.size(), logFileName, logName, null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getRgtnResult ", logFileName, logName, t, Logger.CRITICAL);
				}
				
				if(getRgtnResult != null && getRgtnResult.size() > 0)
				{
					Logger.log("Rgtn is already calculated :  " + rgtn, logFileName, logName, null, Logger.INFO);
				}
				else
				{
					ArrayList getTotalSumAgencyWiseResult = new ArrayList();
					
					try
					{
						getTotalSumAgencyWiseResult = getTotalSumAgencyWise(groupId,"SEND",agencyId,bookingDate,receiveModeCode);
						Logger.log("Send Section getTotalSumAgencyWiseResult :  " + getTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
						
						if(getTotalSumAgencyWiseResult != null && getTotalSumAgencyWiseResult.size() > 0)
						{
							for(int j=0;j<getTotalSumAgencyWiseResult.size();j++)
							{
								String [] temp2	= (String [])getTotalSumAgencyWiseResult.get(0);
								totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
								totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) + Double.parseDouble(enteredAmount)));
								
								Logger.log("Send Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
							}
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in totalAgencyAmountForWeek ", logFileName, logName, t, Logger.CRITICAL);
					}
				
					if("P".equalsIgnoreCase(feeFlatPercFlag))
					{
						groupTxnFee = String.valueOf((Double.parseDouble(enteredAmount) * Double.parseDouble(groupTxnFee))/100);
						custTxnFee = String.valueOf((Double.parseDouble(enteredAmount) * Double.parseDouble(custTxnFee))/100);
						Logger.log("Send Section : \n Charges in Percentage  calculation :  " + groupTxnFee + "\n custTxnFee : " + custTxnFee, logFileName, logName, null, Logger.INFO);
					}

					for(int z=0;z<counter;z++)
					{
						try{
						if("SERVICECHARGE".equalsIgnoreCase((String)commissionTypeData.get(z)))
						{
							amountToChargedOn = groupTxnFee;
						}
						else if("ADDITIONALSERVICECHARGE".equalsIgnoreCase((String)commissionTypeData.get(z)))
						{
							amountToChargedOn = custTxnFee;
						} else if ("PRINCIPALAMOUNT".equalsIgnoreCase((String) commissionTypeData.get(z))) {
							amountToChargedOn =  enteredAmount;
						}
						
						ArrayList getSendResult = new ArrayList();
						ArrayList getSendCurrencyResult = new ArrayList();
						ArrayList getSendShareCurrencyResult = new ArrayList();
						ArrayList configReqData = new ArrayList();
						
						configReqData.add(groupId);
						configReqData.add("SEND");
						configReqData.add(sendCountryCode);
						configReqData.add(sendCurrencyCode);
						configReqData.add(recvCountryCode);
						configReqData.add(recvCurrencyCode);
						configReqData.add(agencyId);
						configReqData.add(receiveModeCode);
						configReqData.add(totalAgencyAmountForWeek);
						configReqData.add(bookingDate);
					
						try
						{
							getSendResult = getTxnCommissionConfig(configReqData,(String)commissionTypeData.get(z),"Both");
							Logger.log("\n Send Section getSendResult :  " + getSendResult.size() + "\n totalAmount : " + totalAmount , logFileName, logName, null, Logger.INFO);
						}
						catch(Throwable t)
						{
							Logger.log("Error in getSendResult ", logFileName, logName, t, Logger.CRITICAL);
						}
				
						if(getSendResult != null && getSendResult.size() > 0)
						{
							for(int j=0;j<getSendResult.size();j++)
							{
								ArrayList getCurrencyResult = new ArrayList();
								ArrayList getShareCurrencyResult = new ArrayList();
							
								String [] temp4		= (String [])getSendResult.get(j);
								
								commissionStructure	= (temp4[0]  == null) ? ""  :temp4[0];
								commissionOn		= (temp4[1]  == null) ? ""  :temp4[1];		
								rangeFrom			= (temp4[2]  == null) ? ""  :temp4[2];			
								rangeTo				= (temp4[3]  == null) ? ""  :temp4[3];	
								effectiveDate		= (temp4[5]  == null) ? ""  :temp4[5];		
								share				= (temp4[6]  == null) ? ""  :temp4[6];			
								shareType			= (temp4[7]  == null) ? ""  :temp4[7];			
								parentAgencyShare	= (temp4[8]  == null) ? ""  :temp4[8];	
								shareCurrencyCode	= (temp4[9]  == null) ? ""  :temp4[9];	

								Logger.log("Send Section commissionStructure :  " + commissionStructure + "\n commissionOn : " + commissionOn + "\n rangeFrom : " + rangeFrom + "\n rangeTo : " + rangeTo + "\n remitType : " + remitType + "\n effectiveDate : " + effectiveDate + "\n share : " + share + "\n shareType : " + shareType + "\n parentAgencyShare : " + parentAgencyShare + "\n shareCurrencyCode : " + shareCurrencyCode, logFileName, logName, null, Logger.INFO);
						
								try
								{
									getCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV"); 
									Logger.log("Send Section getCurrencyResult :  " + getCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
								}
								catch(Throwable t)
								{
									Logger.log("Error in getCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
								}

								try
								{
									if("".equalsIgnoreCase(shareCurrencyCode))
									{
										shareCurrencyCode = sendCurrencyCode;
									}
									getShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode, "RECV");
									Logger.log("Send Section getShareCurrencyResult :  " + getCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
								}
								catch(Throwable t)
								{
									Logger.log("Error in getShareCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
								}
							
								if(getShareCurrencyResult != null && getShareCurrencyResult.size() > 0)
								{
									String [] temp2	= (String [])getShareCurrencyResult.get(0);
									usdShareCurrencyRate = (temp2[0] == null) ? ""  :temp2[0]; 
								}		

								try
								{
									if(getCurrencyResult != null && getCurrencyResult.size() > 0)
									{
										String [] temp3	= (String [])getCurrencyResult.get(0);
										usdCurrencyRate = (temp3[0] == null) ? ""  :temp3[0];
										
										Logger.log("Sennd ServiceCharge Currency Rate :  \n Share Currency Rate : " + usdShareCurrencyRate + "\n Send Currency Rate : " + usdCurrencyRate, logFileName, logName, null, Logger.INFO);
										
										if("FXGAIN".equalsIgnoreCase((String)commissionTypeData.get(z)))
										{
											double sendAmountInUsd = Double.parseDouble(enteredAmount) * Double.parseDouble(usdCurrencyRate);
											String wtdAvgRate = "";
											
											ArrayList getWtdAvgRateResult = new ArrayList();
											try
											{
												getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,recvCurrencyCode); 
												Logger.log("getWtdAvgRateResult :  " + getWtdAvgRateResult.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t, Logger.CRITICAL);
											}
											
											if(getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0)
											{
												String [] temp21	= (String [])getWtdAvgRateResult.get(0);
												wtdAvgRate = (temp21[0] == null) ? ""  :temp21[0];
											}
											
											double alfaNowPayingInUsd = Double.parseDouble(recvAmount) / Double.parseDouble(wtdAvgRate);
											fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
											amountToChargedOn = String.valueOf(fxGainCharges);
											
											Logger.log("Send Section : sendAmountInUsd Charges :  " + sendAmountInUsd + "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd + "\n wtdAvgRate : " + wtdAvgRate + "\n Total FxGain : " + fxGainCharges + "\n amountToChargedOn : " + amountToChargedOn, logFileName, logName, null, Logger.INFO);
											
											//Calculated Service Chrg in Equ USD
											calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
											
											calSuperShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
										}else if("PRINCIPALAMOUNT".equalsIgnoreCase((String)commissionTypeData.get(z))) {
											calShareAmt = String.valueOf((Double.parseDouble(share) / 100 ) * (Double.parseDouble(amountToChargedOn)) );
											
											calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate))); 
										}
										else
										{
											//Calculated Service Chrg in Equ USD
											calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
											
											calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
										}
										
										Logger.log("Service Charge Amount : ServiceCharge Amount :  " + amountToChargedOn + "\n Service charge in USD : " + calShareAmt + "\n calSuperShareAmt : " + calSuperShareAmt + "\n recvCurrencyCode ; " + recvCurrencyCode, logFileName, logName, null, Logger.INFO);

														
										if("SEND".equalsIgnoreCase(remitType))
										{
											if("F".equalsIgnoreCase(shareType))
											{
												
												calSendShareAmnt = String.valueOf(Double.parseDouble(share) * Double.parseDouble(usdShareCurrencyRate));
												
												if(!"FXGAIN".equalsIgnoreCase(commissionOn))
												{
													calSendShareAmntInShareCurncy = String.valueOf((Double.parseDouble(share)));
													
													calSndParntAgtShrAmtInShareCur = String.valueOf(Double.parseDouble(parentAgencyShare));
												}
												
												calParentAgntSendShareAmnt = String.valueOf(Double.parseDouble(parentAgencyShare)*Double.parseDouble(usdShareCurrencyRate));
												
												Logger.log("Send ServiceCharge Flat Calculation : \n calSendShareAmnt : " + calSendShareAmnt + "\n calSendShareAmntInShareCurncy : " + calSendShareAmntInShareCurncy + "\n calParentAgntSendShareAmnt : " + calParentAgntSendShareAmnt + "\n calSndParntAgtShrAmtInShareCur : " + calSndParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare , logFileName, logName, null, Logger.INFO);

											}
											else if("P".equalsIgnoreCase(shareType))
											{	
												calSendShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(share))/100);
												
												if(!"FXGAIN".equalsIgnoreCase(commissionOn))
												{
													calSendShareAmntInShareCurncy =  String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(share))/100);
													
													calSndParntAgtShrAmtInShareCur = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(parentAgencyShare))/100);
												}
												
												calParentAgntSendShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(parentAgencyShare))/100);										
												
												Logger.log("Send ServiceCharge Percentage Calculation : \n calSendShareAmnt : " + calSendShareAmnt + "\n calSendShareAmntInShareCurncy : " + calSendShareAmntInShareCurncy + "\n calParentAgntSendShareAmnt : " + calParentAgntSendShareAmnt + "\n calSndParntAgtShrAmtInShareCur : " + calSndParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare, logFileName, logName, null, Logger.INFO);
											}
													
											calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)); 
											calGroupShareAmntInShareCurncy = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calSendShareAmntInShareCurncy));
													
											Logger.log("Alfanow Send Commission for ServiceCharge : \n calGroupShareAmnt : " + calGroupShareAmnt + "\n calShareAmt : " + calShareAmt + "\n  calSendShareAmnt :  " + calSendShareAmnt + "\n  calParentAgntSendShareAmnt :  " + calParentAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
										}
									}
								}
								catch(Throwable t)
								{
									Logger.log("Error in getShareCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
								}
								
								if("SERVICECHARGE".equalsIgnoreCase(commissionOn))
								{
									ArrayList groupTxnList = new ArrayList();
									ArrayList cehckBookedTxnForSend = new ArrayList();
									
									groupTxnList.add(groupId);								//0
									groupTxnList.add(rgtn);									//1
									groupTxnList.add(commissionStructure);					//2
									groupTxnList.add(commissionOn);							//3
									groupTxnList.add(share);								//4
									groupTxnList.add(shareType);							//5
									groupTxnList.add(shareCurrencyCode);					//6
									groupTxnList.add(parentAgencyShare);					//7
									groupTxnList.add(calShareAmt);							//8
									groupTxnList.add(calSuperShareAmt);						//9
									groupTxnList.add(calSendShareAmnt);						//10
									groupTxnList.add(calSendShareAmntInShareCurncy);		//11
									groupTxnList.add(calParentAgntSendShareAmnt);			//12
									groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
									groupTxnList.add(calRecvShareAmnt);						//14
									groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
									groupTxnList.add(calRecvParentAgntShareAmnt);			//16
									groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
									groupTxnList.add(remitType);							//18
									groupTxnList.add(calGroupShareAmnt);					//19
									groupTxnList.add("0");									//20
									groupTxnList.add("0");									//21
									groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
								
									try
									{
										cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
										Logger.log("cehckBookedTxnForSend Method Size :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in cehckBookedTxnForSend ", logFileName, logName, t, Logger.CRITICAL);
									}
								
									if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
									{
										String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",calParentSendAgntShareAmnt = "0",calParentSendAgntSendShareAmnt = "0";
										String [] temp9	= (String [])cehckBookedTxnForSend.get(0);
										alfaNowServiceChrgCommission		= (temp9[0] == null) ? ""  :temp9[0];
										alfaNowAddServiceChrgCommission		= (temp9[1] == null) ? ""  :temp9[1];
										alfaNowFxGainCommission				= (temp9[2] == null) ? ""  :temp9[1];
										alfaNowCommissionInShare			= (temp9[3] == null) ? ""  :temp9[3];
										commissionOnSendData				= (temp9[4] == null) ? ""  :temp9[4];
										calServiceChrgSendAmnt				= (temp9[5] == null) ? ""  :temp9[5];
										calServiceChrgSendShareAmnt			= (temp9[6] == null) ? ""  :temp9[6];
										commissionOnRecvData				= (temp9[7] == null) ? ""  :temp9[7];
										calParentSendAgntShareAmnt			= (temp9[10] == null) ? ""  :temp9[10];
										calParentSendAgntSendShareAmnt		= (temp9[12] == null) ? ""  :temp9[12];
										
										Logger.log("Send ServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

										calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
											
										calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
										
										calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
										
										calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
												
										if("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission))
										{
											alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
										}
										else
										{
											alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowServiceChrgCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
										}
												
										alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
												
										Logger.log("Send ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

										int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowServiceChrgCommission,alfaNowCommissionInShare,"SEND","SERVICECHARGE");
									}
									else
									{
										try
										{
											int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
											Logger.log("Send Section serviceCharge insertGroupTxnComissionDtlsData :  " + result, logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in Send Section serviceCharge insertGroupTxnComissionDtlsData ", logFileName, logName, t, Logger.CRITICAL);
										}
									}
								}
								else if("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn))
								{
									ArrayList groupTxnList = new ArrayList();
									ArrayList cehckBookedTxnForSend = new ArrayList();
									
									groupTxnList.add(groupId);								//0
									groupTxnList.add(rgtn);									//1
									groupTxnList.add(commissionStructure);					//2
									groupTxnList.add(commissionOn);							//3
									groupTxnList.add(share);								//4
									groupTxnList.add(shareType);							//5
									groupTxnList.add(shareCurrencyCode);					//6
									groupTxnList.add(parentAgencyShare);					//7
									groupTxnList.add(calShareAmt);							//8
									groupTxnList.add(calSuperShareAmt);						//9
									groupTxnList.add(calSendShareAmnt);						//10
									groupTxnList.add(calSendShareAmntInShareCurncy);		//11
									groupTxnList.add(calParentAgntSendShareAmnt);			//12
									groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
									groupTxnList.add(calRecvShareAmnt);						//14
									groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
									groupTxnList.add(calRecvParentAgntShareAmnt);			//16
									groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
									groupTxnList.add(remitType);							//18
									groupTxnList.add("0");									//19
									groupTxnList.add(calGroupShareAmnt);					//20
									groupTxnList.add("0");									//21
									groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
										
									try
									{
										cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
										Logger.log("Send Section AdditionalServiceCharge cehckBookedTxnForSend size :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in Send Section AdditionalServiceCharge cehckBookedTxnForSend ", logFileName, logName, t, Logger.CRITICAL);
									}
								
									if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
									{
										String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0";
										
										String [] temp7	= (String [])cehckBookedTxnForSend.get(0);
										alfaNowServiceChrgCommission		= (temp7[0]  == null) ? ""   : temp7[0];
										alfaNowAddServiceChrgCommission		= (temp7[1]  == null) ? ""   : temp7[1];
										alfaNowFxGainCommission				= (temp7[2]  == null) ? ""   : temp7[2];
										alfaNowCommissionInShare			= (temp7[3]  == null) ? ""   : temp7[3];
										commissionOnSendData				= (temp7[4]  == null) ? ""   : temp7[4];
										calServiceChrgSendAmnt				= (temp7[5]  == null) ? ""   : temp7[5];
										calServiceChrgSendShareAmnt			= (temp7[6]  == null) ? ""   : temp7[6];
										commissionOnRecvData				= (temp7[7]  == null) ? ""   : temp7[7];
										calParentSendAgntShareAmnt			= (temp7[10] == null) ? ""  : temp7[10];
										calParentSendAgntSendShareAmnt		= (temp7[12] == null) ? ""  : temp7[12];
										
										Logger.log("Send Section AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
										
										calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
										
										calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
										
										calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
										
										calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
										
										if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
										{
											alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
										}
										else
										{
											alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
										}
								
										alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
								
										Logger.log("Send AdditionalServiceCharge existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  " + alfaNowAddServiceChrgCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
										
										int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"SEND","ADDTIONALSERVICECHARGE");
									}
									else
									{
										try
										{
											int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
											Logger.log("Send Section AdditionalServiceCharge insertGroupTxnComissionDtlsData result :  " + result, logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in Send Section AdditionalServiceCharge insertGroupTxnComissionDtlsData result ", logFileName, logName, t, Logger.CRITICAL);
										}
									}
								}
								else if("FXGAIN".equalsIgnoreCase(commissionOn))
								{
									ArrayList groupTxnList = new ArrayList();
									ArrayList cehckBookedTxnForSend = new ArrayList();
									
									groupTxnList.add(groupId);								//0
									groupTxnList.add(rgtn);									//1
									groupTxnList.add(commissionStructure);					//2
									groupTxnList.add(commissionOn);							//3
									groupTxnList.add(share);								//4
									groupTxnList.add(shareType);							//5
									groupTxnList.add(shareCurrencyCode);					//6
									groupTxnList.add(parentAgencyShare);					//7
									groupTxnList.add(calShareAmt);							//8
									groupTxnList.add(calSuperShareAmt);						//9
									groupTxnList.add(calSendShareAmnt);						//10
									groupTxnList.add(calSendShareAmntInShareCurncy);		//11
									groupTxnList.add(calParentAgntSendShareAmnt);			//12
									groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
									groupTxnList.add(calRecvShareAmnt);						//14
									groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
									groupTxnList.add(calRecvParentAgntShareAmnt);			//16
									groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
									groupTxnList.add(remitType);							//18
									groupTxnList.add("0");									//19
									groupTxnList.add("0");									//20
									groupTxnList.add(calGroupShareAmnt);					//21
									groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
								
									try
									{
										cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
										Logger.log("Send Section cehckBookedTxnForSend size :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in send section cehckBookedTxnForSend ", logFileName, logName, t, Logger.CRITICAL);
									}
								
									if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
									{
										String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0";
										
										String [] temp8	= (String [])cehckBookedTxnForSend.get(0);
										alfaNowServiceChrgCommission		= (temp8[0] == null) ? ""  :temp8[0];
										alfaNowAddServiceChrgCommission		= (temp8[1] == null) ? ""  :temp8[1];
										alfaNowFxGainCommission				= (temp8[2] == null) ? ""  :temp8[2];
										alfaNowCommissionInShare			= (temp8[3] == null) ? ""  :temp8[3];
										commissionOnSendData				= (temp8[4] == null) ? ""  :temp8[4];
										calServiceChrgSendAmnt				= (temp8[5] == null) ? ""  :temp8[5];
										calServiceChrgSendShareAmnt			= (temp8[6] == null) ? ""  :temp8[6];
										commissionOnRecvData				= (temp8[7] == null) ? ""  :temp8[7];
										calParentSendAgntShareAmnt			= (temp8[10] == null) ? ""  :temp8[10];
										calParentSendAgntSendShareAmnt		= (temp8[12] == null) ? ""  :temp8[12];
										
										Logger.log("Send FxGain existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
										
										calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
										
										calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
										
										calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
										
										calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
										
										if("0.00000".equalsIgnoreCase(alfaNowFxGainCommission))
										{
											alfaNowFxGainCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
										}
										else
										{
											alfaNowFxGainCommission = String.valueOf((Double.parseDouble(alfaNowFxGainCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
										}
										
										alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
										
										Logger.log("Send FxGain existing RGTN after calculation data \n alfaNowFxGainCommission :  " + alfaNowFxGainCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
										
										int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowFxGainCommission,alfaNowCommissionInShare,"SEND","FXGAIN");
									}
									else
									{
										try
										{
											int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
											Logger.log("Send Section insertGroupTxnComissionDtlsData result :  " + result, logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in Send Section insertGroupTxnComissionDtlsData result ", logFileName, logName, t, Logger.CRITICAL);
										}
									}
								}
								else if("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn))
								{
									ArrayList groupTxnList = new ArrayList();
									ArrayList cehckBookedTxnForSend = new ArrayList();
									
									groupTxnList.add(groupId);								//0
									groupTxnList.add(rgtn);									//1
									groupTxnList.add(commissionStructure);					//2
									groupTxnList.add(commissionOn);							//3
									groupTxnList.add(share);								//4
									groupTxnList.add(shareType);							//5
									groupTxnList.add(shareCurrencyCode);					//6
									groupTxnList.add(parentAgencyShare);					//7
									groupTxnList.add(calShareAmt);							//8
									groupTxnList.add(calSuperShareAmt);						//9
									groupTxnList.add(calSendShareAmnt);						//10
									groupTxnList.add(calSendShareAmntInShareCurncy);		//11
									groupTxnList.add(calParentAgntSendShareAmnt);			//12
									groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
									groupTxnList.add(calRecvShareAmnt);						//14
									groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
									groupTxnList.add(calRecvParentAgntShareAmnt);			//16
									groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
									groupTxnList.add(remitType);							//18
									groupTxnList.add("0");									//19
									groupTxnList.add(calGroupShareAmnt);					//20
									groupTxnList.add("0");									//21
									groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
										
									try
									{
										cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
										Logger.log("Send Section PRINCIPALAMOUNT SEND-Both cehckBookedTxnForSend size :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in Send Section PRINCIPALAMOUNT SEND-Both cehckBookedTxnForSend ", logFileName, logName, t, Logger.CRITICAL);
									}
								
									if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
									{
										String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0";
										
										String [] temp7	= (String [])cehckBookedTxnForSend.get(0);
										alfaNowServiceChrgCommission		= (temp7[0]  == null) ? ""   : temp7[0];
										alfaNowAddServiceChrgCommission		= (temp7[1]  == null) ? ""   : temp7[1];
										alfaNowFxGainCommission				= (temp7[2]  == null) ? ""   : temp7[2];
										alfaNowCommissionInShare			= (temp7[3]  == null) ? ""   : temp7[3];
										commissionOnSendData				= (temp7[4]  == null) ? ""   : temp7[4];
										calServiceChrgSendAmnt				= (temp7[5]  == null) ? ""   : temp7[5];
										calServiceChrgSendShareAmnt			= (temp7[6]  == null) ? ""   : temp7[6];
										commissionOnRecvData				= (temp7[7]  == null) ? ""   : temp7[7];
										calParentSendAgntShareAmnt			= (temp7[10] == null) ? ""  : temp7[10];
										calParentSendAgntSendShareAmnt		= (temp7[12] == null) ? ""  : temp7[12];
										
										Logger.log("Send Section PRINCIPALAMOUNT SEND-Both existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
										
										calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
										
										calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
										
										calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
										
										calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
										
										if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
										{
											alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
										}
										else
										{
											alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
										}
								
										alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
								
										Logger.log("Send PRINCIPALAMOUNT SEND-Both existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  " + alfaNowAddServiceChrgCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
										
										int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"SEND","PRINCIPALAMOUNT");
									}
									else
									{
										try
										{
											int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
											Logger.log("Send Section PRINCIPALAMOUNT SEND-Both insertGroupTxnComissionDtlsData result :  " + result, logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in Send Section PRINCIPALAMOUNT SEND-Both insertGroupTxnComissionDtlsData result ", logFileName, logName, t, Logger.CRITICAL);
										}
									}
								}
							}
						}
						else
						{
							// For Specific AGENCYID and All CountryCurrency
							ArrayList getSendAgencySpecificResult = new ArrayList();
							try
							{
								getSendAgencySpecificResult = getTxnCommissionConfig(configReqData,(String)commissionTypeData.get(z),"SpecificAgency");
								Logger.log("\n Send Section getSendAgencySpecificResult :  " + getSendResult.size() + "\n totalAmount : " + totalAmount , logFileName, logName, null, Logger.INFO);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getSendAgencySpecificResult ", logFileName, logName, t, Logger.CRITICAL);
							}
					
							if(getSendAgencySpecificResult != null && getSendAgencySpecificResult.size() > 0)
							{
								for(int l=0;l<getSendAgencySpecificResult.size();l++)
								{
									ArrayList getCurrencyResult = new ArrayList();
									ArrayList getShareCurrencyResult = new ArrayList();
								
									String [] temp4		= (String [])getSendAgencySpecificResult.get(l);
									
									commissionStructure	= (temp4[0]  == null) ? ""  :temp4[0];
									commissionOn		= (temp4[1]  == null) ? ""  :temp4[1];		
									rangeFrom			= (temp4[2]  == null) ? ""  :temp4[2];			
									rangeTo				= (temp4[3]  == null) ? ""  :temp4[3];	
									effectiveDate		= (temp4[5]  == null) ? ""  :temp4[5];		
									share				= (temp4[6]  == null) ? ""  :temp4[6];			
									shareType			= (temp4[7]  == null) ? ""  :temp4[7];			
									parentAgencyShare	= (temp4[8]  == null) ? ""  :temp4[8];	
									shareCurrencyCode	= (temp4[9]  == null) ? ""  :temp4[9];	

									Logger.log("Send Section commissionStructure :  " + commissionStructure + "\n commissionOn : " + commissionOn + "\n rangeFrom : " + rangeFrom + "\n rangeTo : " + rangeTo + "\n remitType : " + remitType + "\n effectiveDate : " + effectiveDate + "\n share : " + share + "\n shareType : " + shareType + "\n parentAgencyShare : " + parentAgencyShare + "\n shareCurrencyCode : " + shareCurrencyCode, logFileName, logName, null, Logger.INFO);


									try
									{
										getCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV"); 
										Logger.log("Send Section getCurrencyResult size :  " + getCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in getCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
									}

									try
									{
										if("".equalsIgnoreCase(shareCurrencyCode))
										{
											shareCurrencyCode = sendCurrencyCode;
										}
										getShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode, "RECV");
										Logger.log("getShareCurrencyResult :  " + getCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}
								
									if(getShareCurrencyResult != null && getShareCurrencyResult.size() > 0)
									{
										String [] temp2	= (String [])getShareCurrencyResult.get(0);
										usdShareCurrencyRate = (temp2[0] == null) ? ""  :temp2[0]; 
									}	

									try
									{
										if(getCurrencyResult != null && getCurrencyResult.size() > 0)
										{
											String [] temp3	= (String [])getCurrencyResult.get(0);
											usdCurrencyRate = (temp3[0] == null) ? ""  :temp3[0];
											
											Logger.log("Sennd ServiceCharge Currency Rate :  \n Share Currency Rate : " + usdShareCurrencyRate + "\n Send Currency Rate : " + usdCurrencyRate, logFileName, logName, null, Logger.INFO);
											
											if("FXGAIN".equalsIgnoreCase((String)commissionTypeData.get(z)))
											{
												double sendAmountInUsd = Double.parseDouble(enteredAmount) * Double.parseDouble(usdCurrencyRate);
												String wtdAvgRate = "";
												
												ArrayList getWtdAvgRateResult = new ArrayList();
												try
												{
													getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,recvCurrencyCode); 
													Logger.log("Send Section getWtdAvgRateResult :  " + getWtdAvgRateResult.size(), logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t, Logger.CRITICAL);
												}
												
												if(getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0)
												{
													String [] temp21	= (String [])getWtdAvgRateResult.get(0);
													wtdAvgRate = (temp21[0] == null) ? ""  :temp21[0];
												}
												
												double alfaNowPayingInUsd = Double.parseDouble(recvAmount) / Double.parseDouble(wtdAvgRate);
												fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
												amountToChargedOn = String.valueOf(fxGainCharges);
												
												Logger.log("Send Section : sendAmountInUsd Charges :  " + sendAmountInUsd + "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd + "\n wtdAvgRate : " + wtdAvgRate + "\n fxGainCharges : " + fxGainCharges, logFileName, logName, null, Logger.INFO);
												
												//Calculated Service Chrg in Equ USD
												calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
												
												calSuperShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
											}else
											{
												//Calculated Service Chrg in Equ USD
												calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
												
												calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
											}
											
											Logger.log("Service Charge Amount : ServiceCharge Amount :  " + amountToChargedOn + "\n Service charge in USD : " + calShareAmt + "\n calSuperShareAmt : " + calSuperShareAmt + "\n recvCurrencyCode ; " + recvCurrencyCode, logFileName, logName, null, Logger.INFO);

															
											if("SEND".equalsIgnoreCase(remitType))
											{
												if("F".equalsIgnoreCase(shareType))
												{
													calSendShareAmnt = String.valueOf(Double.parseDouble(share) * Double.parseDouble(usdShareCurrencyRate));
													if(!"FXGAIN".equalsIgnoreCase(commissionOn))
													{
														calSendShareAmntInShareCurncy = String.valueOf((Double.parseDouble(share)));
														
														calSndParntAgtShrAmtInShareCur = String.valueOf(Double.parseDouble(parentAgencyShare));
													}
													
													calParentAgntSendShareAmnt = String.valueOf(Double.parseDouble(parentAgencyShare)*Double.parseDouble(usdShareCurrencyRate));

													Logger.log("Send ServiceCharge Flat Calculation : \n calSendShareAmnt : " + calSendShareAmnt + "\n calSendShareAmntInShareCurncy : " + calSendShareAmntInShareCurncy + "\n calParentAgntSendShareAmnt : " + calParentAgntSendShareAmnt + "\n calSndParntAgtShrAmtInShareCur : " + calSndParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare , logFileName, logName, null, Logger.INFO);

												}
												else if("P".equalsIgnoreCase(shareType))
												{	
													calSendShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(share))/100);
													if(!"FXGAIN".equalsIgnoreCase(commissionOn))
													{
														calSendShareAmntInShareCurncy =  String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(share))/100);
													
														calSndParntAgtShrAmtInShareCur = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(parentAgencyShare))/100);
													}
													
													calParentAgntSendShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(parentAgencyShare))/100);

													Logger.log("Send ServiceCharge Percentage Calculation : \n calSendShareAmnt : " + calSendShareAmnt + "\n calSendShareAmntInShareCurncy : " + calSendShareAmntInShareCurncy + "\n calParentAgntSendShareAmnt : " + calParentAgntSendShareAmnt + "\n calSndParntAgtShrAmtInShareCur : " + calSndParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare, logFileName, logName, null, Logger.INFO);
												}
												
												calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)); 
												calGroupShareAmntInShareCurncy = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calSendShareAmntInShareCurncy));
												
												Logger.log("Alfanow Send Commission for ServiceCharge : \n calGroupShareAmnt : " + calGroupShareAmnt + "\n calShareAmt : " + calShareAmt + "\n  calSendShareAmnt :  " + calSendShareAmnt + "\n  calParentAgntSendShareAmnt :  " + calParentAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
											}
										}
									}
									catch(Throwable t)
									{
										Logger.log("Error in getShareCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
									}
									
									if("SERVICECHARGE".equalsIgnoreCase(commissionOn))
									{
										ArrayList groupTxnList = new ArrayList();
										ArrayList cehckBookedTxnForSend = new ArrayList();
										
										groupTxnList.add(groupId);								//0
										groupTxnList.add(rgtn);									//1
										groupTxnList.add(commissionStructure);					//2
										groupTxnList.add(commissionOn);							//3
										groupTxnList.add(share);								//4
										groupTxnList.add(shareType);							//5
										groupTxnList.add(shareCurrencyCode);					//6
										groupTxnList.add(parentAgencyShare);					//7
										groupTxnList.add(calShareAmt);							//8
										groupTxnList.add(calSuperShareAmt);						//9
										groupTxnList.add(calSendShareAmnt);						//10
										groupTxnList.add(calSendShareAmntInShareCurncy);		//11
										groupTxnList.add(calParentAgntSendShareAmnt);			//12
										groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
										groupTxnList.add(calRecvShareAmnt);						//14
										groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
										groupTxnList.add(calRecvParentAgntShareAmnt);			//16
										groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
										groupTxnList.add(remitType);							//18
										groupTxnList.add(calGroupShareAmnt);					//19
										groupTxnList.add("0");									//20
										groupTxnList.add("0");									//21
										groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
									
										try
										{
											cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
											Logger.log("cehckBookedTxnForSend Method Size :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in cehckBookedTxnForSend ", logFileName, logName, t, Logger.CRITICAL);
										}
									
										if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
										{
											String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",calParentSendAgntShareAmnt = "0",calParentSendAgntSendShareAmnt = "0";
											
											String [] temp9	= (String [])cehckBookedTxnForSend.get(0);
											alfaNowServiceChrgCommission		= (temp9[0] == null) ? ""  :temp9[0];
											alfaNowAddServiceChrgCommission		= (temp9[1] == null) ? ""  :temp9[1];
											alfaNowFxGainCommission				= (temp9[2] == null) ? ""  :temp9[1];
											alfaNowCommissionInShare			= (temp9[3] == null) ? ""  :temp9[3];
											commissionOnSendData				= (temp9[4] == null) ? ""  :temp9[4];
											calServiceChrgSendAmnt				= (temp9[5] == null) ? ""  :temp9[5];
											calServiceChrgSendShareAmnt			= (temp9[6] == null) ? ""  :temp9[6];
											commissionOnRecvData				= (temp9[7] == null) ? ""  :temp9[7];
											calParentSendAgntShareAmnt			= (temp9[10] == null) ? ""  :temp9[10];
											calParentSendAgntSendShareAmnt		= (temp9[12] == null) ? ""  :temp9[12];
											
											Logger.log("Send ServiceChargeexisting RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

											calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
												
											calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
											
											calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
											
											calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
											
											if("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission))
											{
												alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
											}
											else
											{
												alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowServiceChrgCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
											}
											
											alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
											
											Logger.log("Send ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

											int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowServiceChrgCommission,alfaNowCommissionInShare,"SEND","SERVICECHARGE");
										}
										else
										{
											try
											{
												int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
												Logger.log("Send Section insertGroupTxnComissionDtlsData result : " + result, logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in Send Section insertGroupTxnComissionDtlsData result ", logFileName, logName, t, Logger.CRITICAL);
											}
										}
									}
									else if("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn))
									{
										ArrayList groupTxnList = new ArrayList();
										ArrayList cehckBookedTxnForSend = new ArrayList();
										
										groupTxnList.add(groupId);								//0
										groupTxnList.add(rgtn);									//1
										groupTxnList.add(commissionStructure);					//2
										groupTxnList.add(commissionOn);							//3
										groupTxnList.add(share);								//4
										groupTxnList.add(shareType);							//5
										groupTxnList.add(shareCurrencyCode);					//6
										groupTxnList.add(parentAgencyShare);					//7
										groupTxnList.add(calShareAmt);							//8
										groupTxnList.add(calSuperShareAmt);						//9
										groupTxnList.add(calSendShareAmnt);						//10
										groupTxnList.add(calSendShareAmntInShareCurncy);		//11
										groupTxnList.add(calParentAgntSendShareAmnt);			//12
										groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
										groupTxnList.add(calRecvShareAmnt);						//14
										groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
										groupTxnList.add(calRecvParentAgntShareAmnt);			//16
										groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
										groupTxnList.add(remitType);							//18
										groupTxnList.add("0");									//19
										groupTxnList.add(calGroupShareAmnt);					//20
										groupTxnList.add("0");									//21
										groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
									
										try
										{
											cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
											Logger.log("cehckBookedTxnForSend :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in cehckBookedTxnForSend ", logFileName, logName, t, Logger.CRITICAL);
										}
									
										if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
										{
											String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0";
											String [] temp7	= (String [])cehckBookedTxnForSend.get(0);
											alfaNowServiceChrgCommission		= (temp7[0] == null) ? ""  :temp7[0];
											alfaNowAddServiceChrgCommission		= (temp7[1] == null) ? ""  :temp7[1];
											alfaNowFxGainCommission				= (temp7[2] == null) ? ""  :temp7[2];
											alfaNowCommissionInShare			= (temp7[3] == null) ? ""  :temp7[3];
											commissionOnSendData				= (temp7[4] == null) ? ""  :temp7[4];
											calServiceChrgSendAmnt				= (temp7[5] == null) ? ""  :temp7[5];
											calServiceChrgSendShareAmnt			= (temp7[6] == null) ? ""  :temp7[6];
											commissionOnRecvData				= (temp7[7] == null) ? ""  :temp7[7];
											calParentSendAgntShareAmnt			= (temp7[10] == null) ? ""  :temp7[10];
											calParentSendAgntSendShareAmnt		= (temp7[12] == null) ? ""  :temp7[12];
											
											Logger.log("Send AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

											calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
											
											calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
											
											calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
											
											calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
											
											if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
											{
												alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
											}
											else
											{
												alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
											}
											
											alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
											
											Logger.log("Send AdditionalServiceCharge existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  " + alfaNowAddServiceChrgCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt, logFileName, logName, null, Logger.INFO);
											
											int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"SEND","ADDTIONALSERVICECHARGE");
										}
										else
										{
											try
											{
												int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
												Logger.log("insertGroupTxnComissionDtlsData method calling :  " + result, logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in insertGroupTxnComissionDtlsData ", logFileName, logName, t, Logger.CRITICAL);
											}
										}
									}
									else if("FXGAIN".equalsIgnoreCase(commissionOn))
									{
										ArrayList groupTxnList = new ArrayList();
										ArrayList cehckBookedTxnForSend = new ArrayList();
										
										groupTxnList.add(groupId);								//0
										groupTxnList.add(rgtn);									//1
										groupTxnList.add(commissionStructure);					//2
										groupTxnList.add(commissionOn);							//3
										groupTxnList.add(share);								//4
										groupTxnList.add(shareType);							//5
										groupTxnList.add(shareCurrencyCode);					//6
										groupTxnList.add(parentAgencyShare);					//7
										groupTxnList.add(calShareAmt);							//8
										groupTxnList.add(calSuperShareAmt);						//9
										groupTxnList.add(calSendShareAmnt);						//10
										groupTxnList.add(calSendShareAmntInShareCurncy);		//11
										groupTxnList.add(calParentAgntSendShareAmnt);			//12
										groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
										groupTxnList.add(calRecvShareAmnt);						//14
										groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
										groupTxnList.add(calRecvParentAgntShareAmnt);			//16
										groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
										groupTxnList.add(remitType);							//18
										groupTxnList.add("0");									//19
										groupTxnList.add("0");									//20
										groupTxnList.add(calGroupShareAmnt);					//21
										groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
									
										try
										{
											cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
											Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
										}
									
										if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
										{
											String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0";
											String [] temp8	= (String [])cehckBookedTxnForSend.get(0);
											alfaNowServiceChrgCommission		= (temp8[0] == null) ? ""  :temp8[0];
											alfaNowAddServiceChrgCommission		= (temp8[1] == null) ? ""  :temp8[1];
											alfaNowFxGainCommission				= (temp8[2] == null) ? ""  :temp8[2];
											alfaNowCommissionInShare			= (temp8[3] == null) ? ""  :temp8[3];
											commissionOnSendData				= (temp8[4] == null) ? ""  :temp8[4];
											calServiceChrgSendAmnt				= (temp8[5] == null) ? ""  :temp8[5];
											calServiceChrgSendShareAmnt			= (temp8[6] == null) ? ""  :temp8[6];
											commissionOnRecvData				= (temp8[7] == null) ? ""  :temp8[7];
											calParentSendAgntShareAmnt			= (temp8[10] == null) ? ""  :temp8[10];
											calParentSendAgntSendShareAmnt		= (temp8[12] == null) ? ""  :temp8[12];
											
											Logger.log("Send FxGain existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

											calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
											
											calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
											
											calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
											
											calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
											
											if("0.00000".equalsIgnoreCase(alfaNowFxGainCommission))
											{
												alfaNowFxGainCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
											}
											else
											{
												alfaNowFxGainCommission = String.valueOf((Double.parseDouble(alfaNowFxGainCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
											}
											
											alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
											
											Logger.log("Send FxGain existing RGTN after calculation data \n alfaNowFxGainCommission :  " + alfaNowFxGainCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt, logFileName, logName, null, Logger.INFO);
											
											int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowFxGainCommission,alfaNowCommissionInShare,"SEND","FXGAIN");
										}
										else
										{
											try
											{
												int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
												Logger.log("Send Section insertGroupTxnComissionDtlsData :  " + result, logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in Send Section insertGroupTxnComissionDtlsData ", logFileName, logName, t, Logger.CRITICAL);
											}
										}
									}
									else if("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn))
									{
										ArrayList groupTxnList = new ArrayList();
										ArrayList cehckBookedTxnForSend = new ArrayList();
										
										groupTxnList.add(groupId);								//0
										groupTxnList.add(rgtn);									//1
										groupTxnList.add(commissionStructure);					//2
										groupTxnList.add(commissionOn);							//3
										groupTxnList.add(share);								//4
										groupTxnList.add(shareType);							//5
										groupTxnList.add(shareCurrencyCode);					//6
										groupTxnList.add(parentAgencyShare);					//7
										groupTxnList.add(calShareAmt);							//8
										groupTxnList.add(calSuperShareAmt);						//9
										groupTxnList.add(calSendShareAmnt);						//10
										groupTxnList.add(calSendShareAmntInShareCurncy);		//11
										groupTxnList.add(calParentAgntSendShareAmnt);			//12
										groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
										groupTxnList.add(calRecvShareAmnt);						//14
										groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
										groupTxnList.add(calRecvParentAgntShareAmnt);			//16
										groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
										groupTxnList.add(remitType);							//18
										groupTxnList.add("0");									//19
										groupTxnList.add(calGroupShareAmnt);					//20
										groupTxnList.add("0");									//21
										groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
									
										try
										{
											cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
											Logger.log("SEND-SpecificAgency cehckBookedTxnForSend :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in cehckBookedTxnForSend ", logFileName, logName, t, Logger.CRITICAL);
										}
									
										if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
										{
											String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0";
											String [] temp7	= (String [])cehckBookedTxnForSend.get(0);
											alfaNowServiceChrgCommission		= (temp7[0] == null) ? ""  :temp7[0];
											alfaNowAddServiceChrgCommission		= (temp7[1] == null) ? ""  :temp7[1];
											alfaNowFxGainCommission				= (temp7[2] == null) ? ""  :temp7[2];
											alfaNowCommissionInShare			= (temp7[3] == null) ? ""  :temp7[3];
											commissionOnSendData				= (temp7[4] == null) ? ""  :temp7[4];
											calServiceChrgSendAmnt				= (temp7[5] == null) ? ""  :temp7[5];
											calServiceChrgSendShareAmnt			= (temp7[6] == null) ? ""  :temp7[6];
											commissionOnRecvData				= (temp7[7] == null) ? ""  :temp7[7];
											calParentSendAgntShareAmnt			= (temp7[10] == null) ? ""  :temp7[10];
											calParentSendAgntSendShareAmnt		= (temp7[12] == null) ? ""  :temp7[12];
											
											Logger.log("Send PRINCIPALAMOUNT SEND-SpecificAgency existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

											calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
											
											calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
											
											calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
											
											calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
											
											if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
											{
												alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
											}
											else
											{
												alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
											}
											
											alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
											
											Logger.log("Send PRINCIPALAMOUNT SEND-SpecificAgency existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  " + alfaNowAddServiceChrgCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt, logFileName, logName, null, Logger.INFO);
											
											int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"SEND","PRINCIPALAMOUNT");
										}
										else
										{
											try
											{
												int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
												Logger.log(" SEND-SpecificAgency insertGroupTxnComissionDtlsData method calling :  " + result, logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in SEND-SpecificAgency insertGroupTxnComissionDtlsData ", logFileName, logName, t, Logger.CRITICAL);
											}
										}
									}
								}
							}
							else
							{
								// For All AGENCYID and Specific CountryCurrency
								ArrayList getSendCountryCurrencySpecificResult = new ArrayList();
								try
								{
									getSendCountryCurrencySpecificResult = getTxnCommissionConfig(configReqData,(String)commissionTypeData.get(z),"SpecificCountryCurrency");
									Logger.log("\n Send Section getSendCountryCurrencySpecificResult :  " + getSendCountryCurrencySpecificResult.size() + "\n totalAmount : " + totalAmount , logFileName, logName, null, Logger.INFO);
								}
								catch(Throwable t)
								{
									Logger.log("Error in Send Section getSendCountryCurrencySpecificResult ", logFileName, logName, t, Logger.CRITICAL);
								}
						
								if(getSendCountryCurrencySpecificResult != null && getSendCountryCurrencySpecificResult.size() > 0)
								{
									for(int m=0;m<getSendCountryCurrencySpecificResult.size();m++)
									{
										ArrayList getCurrencyResult = new ArrayList();
										ArrayList getShareCurrencyResult = new ArrayList();
									
										String [] temp4		= (String [])getSendCountryCurrencySpecificResult.get(m);
										
										commissionStructure	= (temp4[0]  == null) ? ""  :temp4[0];
										commissionOn		= (temp4[1]  == null) ? ""  :temp4[1];		
										rangeFrom			= (temp4[2]  == null) ? ""  :temp4[2];			
										rangeTo				= (temp4[3]  == null) ? ""  :temp4[3];	
										effectiveDate		= (temp4[5]  == null) ? ""  :temp4[5];		
										share				= (temp4[6]  == null) ? ""  :temp4[6];			
										shareType			= (temp4[7]  == null) ? ""  :temp4[7];			
										parentAgencyShare	= (temp4[8]  == null) ? ""  :temp4[8];	
										shareCurrencyCode	= (temp4[9]  == null) ? ""  :temp4[9];	

										Logger.log("Send Section commissionStructure :  " + commissionStructure + "\n commissionOn : " + commissionOn + "\n rangeFrom : " + rangeFrom + "\n rangeTo : " + rangeTo + "\n remitType : " + remitType + "\n effectiveDate : " + effectiveDate + "\n share : " + share + "\n shareType : " + shareType + "\n parentAgencyShare : " + parentAgencyShare + "\n shareCurrencyCode : " + shareCurrencyCode, logFileName, logName, null, Logger.INFO);

										try
										{
											getCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV"); 
											Logger.log("Send Section getCurrencyResult size :  " + getCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in send section getCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
										}

										try
										{
											if("".equalsIgnoreCase(shareCurrencyCode))
											{
												shareCurrencyCode = sendCurrencyCode;
											}
											getShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode, "RECV");
											Logger.log("Send Section getShareCurrencyResult :  " + getCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in Send Section getShareCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
										}
									
										if(getShareCurrencyResult != null && getShareCurrencyResult.size() > 0)
										{
											String [] temp2	= (String [])getShareCurrencyResult.get(0);
											usdShareCurrencyRate = (temp2[0] == null) ? ""  :temp2[0]; 
										}		

										try
										{
											if(getCurrencyResult != null && getCurrencyResult.size() > 0)
											{
												String [] temp3	= (String [])getCurrencyResult.get(0);
												usdCurrencyRate = (temp3[0] == null) ? ""  :temp3[0];
												
												Logger.log("Sennd ServiceCharge Currency Rate :  \n Share Currency Rate : " + usdShareCurrencyRate + "\n Send Currency Rate : " + usdCurrencyRate, logFileName, logName, null, Logger.INFO);
												
												if("FXGAIN".equalsIgnoreCase((String)commissionTypeData.get(z)))
												{
													double sendAmountInUsd = Double.parseDouble(enteredAmount) * Double.parseDouble(usdCurrencyRate);
													String wtdAvgRate = "";
													
													ArrayList getWtdAvgRateResult = new ArrayList();
													try
													{
														getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,recvCurrencyCode); 
														Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(), logFileName, logName, null, Logger.INFO);
													}
													catch(Throwable t)
													{
														Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t, Logger.CRITICAL);
													}
													
													if(getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0)
													{
														String [] temp21	= (String [])getWtdAvgRateResult.get(0);
														wtdAvgRate = (temp21[0] == null) ? ""  :temp21[0];
													}
													
													double alfaNowPayingInUsd = Double.parseDouble(recvAmount) / Double.parseDouble(wtdAvgRate);
													fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
													amountToChargedOn = String.valueOf(fxGainCharges);
													
													Logger.log("Send Section : sendAmountInUsd Charges :  " + sendAmountInUsd + "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd + "\n wtdAvgRate : " + wtdAvgRate + "\n fxGainCharges : " + fxGainCharges, logFileName, logName, null, Logger.INFO);
													
													//Calculated Service Chrg in Equ USD
													calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
													
													calSuperShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
												}
												else
												{
													//Calculated Service Chrg in Equ USD
													calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
													
													calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
												}
												
												Logger.log("Service Charge Amount : ServiceCharge Amount :  " + amountToChargedOn + "\n Service charge in USD : " + calShareAmt + "\n calSuperShareAmt : " + calSuperShareAmt + "\n recvCurrencyCode ; " + recvCurrencyCode, logFileName, logName, null, Logger.INFO);

																
												if("SEND".equalsIgnoreCase(remitType))
												{
													if("F".equalsIgnoreCase(shareType))
													{
														calSendShareAmnt = String.valueOf(Double.parseDouble(share) * Double.parseDouble(usdShareCurrencyRate));
														if(!"FXGAIN".equalsIgnoreCase(commissionOn))
														{
															calSendShareAmntInShareCurncy = String.valueOf((Double.parseDouble(share)));
															
															calSndParntAgtShrAmtInShareCur = String.valueOf(Double.parseDouble(parentAgencyShare));
														}
														
														calParentAgntSendShareAmnt = String.valueOf(Double.parseDouble(parentAgencyShare)*Double.parseDouble(usdShareCurrencyRate));
														
														Logger.log("Send ServiceCharge Flat Calculation : \n calSendShareAmnt : " + calSendShareAmnt + "\n calSendShareAmntInShareCurncy : " + calSendShareAmntInShareCurncy + "\n calParentAgntSendShareAmnt : " + calParentAgntSendShareAmnt + "\n calSndParntAgtShrAmtInShareCur : " + calSndParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare , logFileName, logName, null, Logger.INFO);

													}
													else if("P".equalsIgnoreCase(shareType))
													{	
														calSendShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(share))/100);
														if(!"FXGAIN".equalsIgnoreCase(commissionOn))
														{
															calSendShareAmntInShareCurncy =  String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(share))/100);
													
															calSndParntAgtShrAmtInShareCur = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(parentAgencyShare))/100);
														}
														
														calParentAgntSendShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(parentAgencyShare))/100);

														Logger.log("Send ServiceCharge Percentage Calculation : \n calSendShareAmnt : " + calSendShareAmnt + "\n calSendShareAmntInShareCurncy : " + calSendShareAmntInShareCurncy + "\n calParentAgntSendShareAmnt : " + calParentAgntSendShareAmnt + "\n calSndParntAgtShrAmtInShareCur : " + calSndParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare, logFileName, logName, null, Logger.INFO);
													}
													
													calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)); 
													calGroupShareAmntInShareCurncy = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calSendShareAmntInShareCurncy));
													
													Logger.log("Alfanow Send Commission for ServiceCharge : \n calGroupShareAmnt : " + calGroupShareAmnt + "\n calShareAmt : " + calShareAmt + "\n  calSendShareAmnt :  " + calSendShareAmnt + "\n  calParentAgntSendShareAmnt :  " + calParentAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
												}
											}
										}
										catch(Throwable t)
										{
											Logger.log("Error in getShareCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
										}
										
										if("SERVICECHARGE".equalsIgnoreCase(commissionOn))
										{
											ArrayList groupTxnList = new ArrayList();
											ArrayList cehckBookedTxnForSend = new ArrayList();
											
											groupTxnList.add(groupId);								//0
											groupTxnList.add(rgtn);									//1
											groupTxnList.add(commissionStructure);					//2
											groupTxnList.add(commissionOn);							//3
											groupTxnList.add(share);								//4
											groupTxnList.add(shareType);							//5
											groupTxnList.add(shareCurrencyCode);					//6
											groupTxnList.add(parentAgencyShare);					//7
											groupTxnList.add(calShareAmt);							//8
											groupTxnList.add(calSuperShareAmt);						//9
											groupTxnList.add(calSendShareAmnt);						//10
											groupTxnList.add(calSendShareAmntInShareCurncy);		//11
											groupTxnList.add(calParentAgntSendShareAmnt);			//12
											groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
											groupTxnList.add(calRecvShareAmnt);						//14
											groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
											groupTxnList.add(calRecvParentAgntShareAmnt);			//16
											groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
											groupTxnList.add(remitType);							//18
											groupTxnList.add(calGroupShareAmnt);					//19
											groupTxnList.add("0");									//20
											groupTxnList.add("0");									//21
											groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
										
											try
											{
												cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
												Logger.log("Send Section cehckBookedTxnForSend Method Size :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in Send Section cehckBookedTxnForSend ", logFileName, logName, t, Logger.CRITICAL);
											}
										
											if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
											{
												String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",calParentSendAgntShareAmnt = "0",calParentSendAgntSendShareAmnt = "0";
												String [] temp9	= (String [])cehckBookedTxnForSend.get(0);
												alfaNowServiceChrgCommission		= (temp9[0] == null) ? ""  :temp9[0];
												alfaNowAddServiceChrgCommission		= (temp9[1] == null) ? ""  :temp9[1];
												alfaNowFxGainCommission				= (temp9[2] == null) ? ""  :temp9[1];
												alfaNowCommissionInShare			= (temp9[3] == null) ? ""  :temp9[3];
												commissionOnSendData				= (temp9[4] == null) ? ""  :temp9[4];
												calServiceChrgSendAmnt				= (temp9[5] == null) ? ""  :temp9[5];
												calServiceChrgSendShareAmnt			= (temp9[6] == null) ? ""  :temp9[6];
												commissionOnRecvData				= (temp9[7] == null) ? ""  :temp9[7];
												calParentSendAgntShareAmnt			= (temp9[10] == null) ? ""  :temp9[10];
												calParentSendAgntSendShareAmnt		= (temp9[12] == null) ? ""  :temp9[12];
												
												Logger.log("Send ServiceChargeexisting RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO); 

												calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
													
												calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
												
												calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
												
												calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
												
												if("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission))
												{
													alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
												}
												else
												{
													alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowServiceChrgCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
												}
												
												alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
												
												Logger.log("Send ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

												int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowServiceChrgCommission,alfaNowCommissionInShare,"SEND","SERVICECHARGE");
											}
											else
											{
												try
												{
													int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
													Logger.log("Send Section insertGroupTxnComissionDtlsData :  " + result, logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in Send Section insertGroupTxnComissionDtlsData ", logFileName, logName, t, Logger.CRITICAL);
												}
											}
										}
										else if("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn))
										{
											ArrayList groupTxnList = new ArrayList();
											ArrayList cehckBookedTxnForSend = new ArrayList();
											
											groupTxnList.add(groupId);								//0
											groupTxnList.add(rgtn);									//1
											groupTxnList.add(commissionStructure);					//2
											groupTxnList.add(commissionOn);							//3
											groupTxnList.add(share);								//4
											groupTxnList.add(shareType);							//5
											groupTxnList.add(shareCurrencyCode);					//6
											groupTxnList.add(parentAgencyShare);					//7
											groupTxnList.add(calShareAmt);							//8
											groupTxnList.add(calSuperShareAmt);						//9
											groupTxnList.add(calSendShareAmnt);						//10
											groupTxnList.add(calSendShareAmntInShareCurncy);		//11
											groupTxnList.add(calParentAgntSendShareAmnt);			//12
											groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
											groupTxnList.add(calRecvShareAmnt);						//14
											groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
											groupTxnList.add(calRecvParentAgntShareAmnt);			//16
											groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
											groupTxnList.add(remitType);							//18
											groupTxnList.add("0");									//19
											groupTxnList.add(calGroupShareAmnt);					//20
											groupTxnList.add("0");									//21
											groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
										
											try
											{
												cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
												Logger.log("Send Section cehckBookedTxnForSend :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in Send Section cehckBookedTxnForSend ", logFileName, logName, t, Logger.CRITICAL);
											}
										
											if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
											{
												String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0";
												String [] temp7	= (String [])cehckBookedTxnForSend.get(0);
												alfaNowServiceChrgCommission		= (temp7[0] == null) ? ""  :temp7[0];
												alfaNowAddServiceChrgCommission		= (temp7[1] == null) ? ""  :temp7[1];
												alfaNowFxGainCommission				= (temp7[2] == null) ? ""  :temp7[2];
												alfaNowCommissionInShare			= (temp7[3] == null) ? ""  :temp7[3];
												commissionOnSendData				= (temp7[4] == null) ? ""  :temp7[4];
												calServiceChrgSendAmnt				= (temp7[5] == null) ? ""  :temp7[5];
												calServiceChrgSendShareAmnt			= (temp7[6] == null) ? ""  :temp7[6];
												commissionOnRecvData				= (temp7[7] == null) ? ""  :temp7[7];
												calParentSendAgntShareAmnt			= (temp7[10] == null) ? ""  :temp7[10];
												calParentSendAgntSendShareAmnt		= (temp7[12] == null) ? ""  :temp7[12];
												
												Logger.log("Send AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

												calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
												
												calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
												
												calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
												
												calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
												
												if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
												{
													alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
												}
												else
												{
													alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
												}
												
												alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
												
												Logger.log("Send AdditionalServiceCharge existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  " + alfaNowAddServiceChrgCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
												
												int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"SEND","ADDTIONALSERVICECHARGE");
											}
											else
											{
												try
												{
													int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
													Logger.log("Send section insertGroupTxnComissionDtlsData result :  " + result, logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in Send section insertGroupTxnComissionDtlsData result ", logFileName, logName, t, Logger.CRITICAL);
												}
											}
										}
										else if("FXGAIN".equalsIgnoreCase(commissionOn))
										{
											ArrayList groupTxnList = new ArrayList();
											ArrayList cehckBookedTxnForSend = new ArrayList();
											
											groupTxnList.add(groupId);								//0
											groupTxnList.add(rgtn);									//1
											groupTxnList.add(commissionStructure);					//2
											groupTxnList.add(commissionOn);							//3
											groupTxnList.add(share);								//4
											groupTxnList.add(shareType);							//5
											groupTxnList.add(shareCurrencyCode);					//6
											groupTxnList.add(parentAgencyShare);					//7
											groupTxnList.add(calShareAmt);							//8
											groupTxnList.add(calSuperShareAmt);						//9
											groupTxnList.add(calSendShareAmnt);						//10
											groupTxnList.add(calSendShareAmntInShareCurncy);		//11
											groupTxnList.add(calParentAgntSendShareAmnt);			//12
											groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
											groupTxnList.add(calRecvShareAmnt);						//14
											groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
											groupTxnList.add(calRecvParentAgntShareAmnt);			//16
											groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
											groupTxnList.add(remitType);							//18
											groupTxnList.add("0");									//19
											groupTxnList.add("0");									//20
											groupTxnList.add(calGroupShareAmnt);					//21
											groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
										
											try
											{
												cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
												Logger.log("Send section cehckBookedTxnForSend size :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in Send section cehckBookedTxnForSend ", logFileName, logName, t, Logger.CRITICAL);
											}
										
											if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
											{
												String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0";
												String [] temp8	= (String [])cehckBookedTxnForSend.get(0);
												alfaNowServiceChrgCommission		= (temp8[0] == null) ? ""  :temp8[0];
												alfaNowAddServiceChrgCommission		= (temp8[1] == null) ? ""  :temp8[1];
												alfaNowFxGainCommission				= (temp8[2] == null) ? ""  :temp8[2];
												alfaNowCommissionInShare			= (temp8[3] == null) ? ""  :temp8[3];
												commissionOnSendData				= (temp8[4] == null) ? ""  :temp8[4];
												calServiceChrgSendAmnt				= (temp8[5] == null) ? ""  :temp8[5];
												calServiceChrgSendShareAmnt			= (temp8[6] == null) ? ""  :temp8[6];
												commissionOnRecvData				= (temp8[7] == null) ? ""  :temp8[7];
												calParentSendAgntShareAmnt			= (temp8[10] == null) ? ""  :temp8[10];
												calParentSendAgntSendShareAmnt		= (temp8[12] == null) ? ""  :temp8[12];
												
												Logger.log("Send FxGain existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

												calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
												
												calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
												
												calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
												
												calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
												
												if("0.00000".equalsIgnoreCase(alfaNowFxGainCommission))
												{
													alfaNowFxGainCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
												}
												else
												{
													alfaNowFxGainCommission = String.valueOf((Double.parseDouble(alfaNowFxGainCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
												}
												
												alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
												
												Logger.log("Send FxGain existing RGTN after calculation data \n alfaNowFxGainCommission :  " + alfaNowFxGainCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
												
												int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowFxGainCommission,alfaNowCommissionInShare,"SEND","FXGAIN");
											}
											else
											{
												try
												{
													int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
													Logger.log("getShareCurrencyResult :  " + result, logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
												}
											}
										}
										else if("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn))
										{
											ArrayList groupTxnList = new ArrayList();
											ArrayList cehckBookedTxnForSend = new ArrayList();
											
											groupTxnList.add(groupId);								//0
											groupTxnList.add(rgtn);									//1
											groupTxnList.add(commissionStructure);					//2
											groupTxnList.add(commissionOn);							//3
											groupTxnList.add(share);								//4
											groupTxnList.add(shareType);							//5
											groupTxnList.add(shareCurrencyCode);					//6
											groupTxnList.add(parentAgencyShare);					//7
											groupTxnList.add(calShareAmt);							//8
											groupTxnList.add(calSuperShareAmt);						//9
											groupTxnList.add(calSendShareAmnt);						//10
											groupTxnList.add(calSendShareAmntInShareCurncy);		//11
											groupTxnList.add(calParentAgntSendShareAmnt);			//12
											groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
											groupTxnList.add(calRecvShareAmnt);						//14
											groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
											groupTxnList.add(calRecvParentAgntShareAmnt);			//16
											groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
											groupTxnList.add(remitType);							//18
											groupTxnList.add("0");									//19
											groupTxnList.add(calGroupShareAmnt);					//20
											groupTxnList.add("0");									//21
											groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
										
											try
											{
												cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
												Logger.log("Send Section PRINCIPALAMOUNT SEND-SpecificCountryCurrency cehckBookedTxnForSend :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in Send Section PRINCIPALAMOUNT SEND-SpecificCountryCurrency cehckBookedTxnForSend ", logFileName, logName, t, Logger.CRITICAL);
											}
										
											if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
											{
												String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0";
												String [] temp7	= (String [])cehckBookedTxnForSend.get(0);
												alfaNowServiceChrgCommission		= (temp7[0] == null) ? ""  :temp7[0];
												alfaNowAddServiceChrgCommission		= (temp7[1] == null) ? ""  :temp7[1];
												alfaNowFxGainCommission				= (temp7[2] == null) ? ""  :temp7[2];
												alfaNowCommissionInShare			= (temp7[3] == null) ? ""  :temp7[3];
												commissionOnSendData				= (temp7[4] == null) ? ""  :temp7[4];
												calServiceChrgSendAmnt				= (temp7[5] == null) ? ""  :temp7[5];
												calServiceChrgSendShareAmnt			= (temp7[6] == null) ? ""  :temp7[6];
												commissionOnRecvData				= (temp7[7] == null) ? ""  :temp7[7];
												calParentSendAgntShareAmnt			= (temp7[10] == null) ? ""  :temp7[10];
												calParentSendAgntSendShareAmnt		= (temp7[12] == null) ? ""  :temp7[12];
												
												Logger.log("Send PRINCIPALAMOUNT SEND-SpecificCountryCurrency existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

												calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
												
												calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
												
												calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
												
												calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
												
												if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
												{
													alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
												}
												else
												{
													alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
												}
												
												alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
												
												Logger.log("Send PRINCIPALAMOUNT SEND-SpecificCountryCurrency existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  " + alfaNowAddServiceChrgCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
												
												int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"SEND","PRINCIPALAMOUNT");
											}
											else
											{
												try
												{
													int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
													Logger.log("Send section PRINCIPALAMOUNT SEND-SpecificCountryCurrency insertGroupTxnComissionDtlsData result :  " + result, logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in Send section PRINCIPALAMOUNT SEND-SpecificCountryCurrency insertGroupTxnComissionDtlsData result ", logFileName, logName, t, Logger.CRITICAL);
												}
											}
										}
									}
								}
								else
								{
									// For All AGENCYID and All CountryCurrency
									ArrayList getSendAllResult = new ArrayList();
									try
									{
										getSendAllResult = getTxnCommissionConfig(configReqData,(String)commissionTypeData.get(z),"All");
										Logger.log("\n 650 getSendAllResult :  " + getSendAllResult.size() + "\n totalAmount : " + totalAmount , logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}
							
									if(getSendAllResult != null && getSendAllResult.size() > 0)
									{
										for(int n=0;n<getSendAllResult.size();n++)
										{
											ArrayList getCurrencyResult = new ArrayList();
											ArrayList getShareCurrencyResult = new ArrayList();
										
											String [] temp4		= (String [])getSendAllResult.get(n);
											
											commissionStructure	= (temp4[0]  == null) ? ""  :temp4[0];
											commissionOn		= (temp4[1]  == null) ? ""  :temp4[1];		
											rangeFrom			= (temp4[2]  == null) ? ""  :temp4[2];			
											rangeTo				= (temp4[3]  == null) ? ""  :temp4[3];	
											effectiveDate		= (temp4[5]  == null) ? ""  :temp4[5];		
											share				= (temp4[6]  == null) ? ""  :temp4[6];			
											shareType			= (temp4[7]  == null) ? ""  :temp4[7];			
											parentAgencyShare	= (temp4[8]  == null) ? ""  :temp4[8];	
											shareCurrencyCode	= (temp4[9]  == null) ? ""  :temp4[9];	

											Logger.log("Send section commissionStructure :  " + commissionStructure + "\n commissionOn : " + commissionOn + "\n rangeFrom : " + rangeFrom + "\n rangeTo : " + rangeTo + "\n remitType : " + remitType + "\n effectiveDate : " + effectiveDate + "\n share : " + share + "\n shareType : " + shareType + "\n parentAgencyShare : " + parentAgencyShare + "\n shareCurrencyCode : " + shareCurrencyCode, logFileName, logName, null, Logger.INFO);

											try
											{
												getCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV"); 
												Logger.log("Send section getCurrencyResult :  " + getCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in Send section getCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
											}

											try
											{
												if("".equalsIgnoreCase(shareCurrencyCode))
												{
													shareCurrencyCode = sendCurrencyCode;
												}
												getShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode, "RECV");
												Logger.log("Send section getShareCurrencyResult :  " + getShareCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in Send section getShareCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
											}
										
											if(getShareCurrencyResult != null && getShareCurrencyResult.size() > 0)
											{
												String [] temp2	= (String [])getShareCurrencyResult.get(0);
												usdShareCurrencyRate = (temp2[0] == null) ? ""  :temp2[0]; 
											}		

											try
											{
												if(getCurrencyResult != null && getCurrencyResult.size() > 0)
												{
													String [] temp3	= (String [])getCurrencyResult.get(0);
													usdCurrencyRate = (temp3[0] == null) ? ""  :temp3[0];
													
													Logger.log("Sennd ServiceCharge Currency Rate :  \n Share Currency Rate : " + usdShareCurrencyRate + "\n Send Currency Rate : " + usdCurrencyRate, logFileName, logName, null, Logger.INFO);
													
													if("FXGAIN".equalsIgnoreCase((String)commissionTypeData.get(z)))
													{
														double sendAmountInUsd = Double.parseDouble(enteredAmount) * Double.parseDouble(usdCurrencyRate);
														String wtdAvgRate = "";
														
														ArrayList getWtdAvgRateResult = new ArrayList();
														try
														{
															getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,recvCurrencyCode); 
															Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(), logFileName, logName, null, Logger.INFO);
														}
														catch(Throwable t)
														{
															Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t, Logger.CRITICAL);
														}
														
														if(getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0)
														{
															String [] temp21	= (String [])getWtdAvgRateResult.get(0);
															wtdAvgRate = (temp21[0] == null) ? ""  :temp21[0];
														}
														
														double alfaNowPayingInUsd = Double.parseDouble(recvAmount) / Double.parseDouble(wtdAvgRate);
														fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
														amountToChargedOn = String.valueOf(fxGainCharges);
														
														Logger.log("Send Section : sendAmountInUsd Charges :  " + sendAmountInUsd + "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd + "\n wtdAvgRate : " + wtdAvgRate + "\n fxGainCharges : " + fxGainCharges, logFileName, logName, null, Logger.INFO);
														
														//Calculated Service Chrg in Equ USD
														calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
														
														calSuperShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
													}
													else
													{
														//Calculated Service Chrg in Equ USD
														calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
														
														calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
													}
													
													Logger.log("Service Charge Amount : ServiceCharge Amount :  " + amountToChargedOn + "\n Service charge in USD : " + calShareAmt + "\n calSuperShareAmt : " + calSuperShareAmt + "\n recvCurrencyCode ; " + recvCurrencyCode, logFileName, logName, null, Logger.INFO);

																	
													if("SEND".equalsIgnoreCase(remitType))
													{
														if("F".equalsIgnoreCase(shareType))
														{
															calSendShareAmnt = String.valueOf(Double.parseDouble(share) * Double.parseDouble(usdShareCurrencyRate));
															
															if(!"FXGAIN".equalsIgnoreCase(commissionOn))
															{
																calSendShareAmntInShareCurncy = String.valueOf((Double.parseDouble(share)));
																
																calSndParntAgtShrAmtInShareCur = String.valueOf(Double.parseDouble(parentAgencyShare));
															}
															
															calParentAgntSendShareAmnt = String.valueOf(Double.parseDouble(parentAgencyShare)*Double.parseDouble(usdShareCurrencyRate));

															Logger.log("Send ServiceCharge Flat Calculation : \n calSendShareAmnt : " + calSendShareAmnt + "\n calSendShareAmntInShareCurncy : " + calSendShareAmntInShareCurncy + "\n calParentAgntSendShareAmnt : " + calParentAgntSendShareAmnt + "\n calSndParntAgtShrAmtInShareCur : " + calSndParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare , logFileName, logName, null, Logger.INFO);

														}
														else if("P".equalsIgnoreCase(shareType))
														{	
															calSendShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(share))/100);
															if(!"FXGAIN".equalsIgnoreCase(commissionOn))
															{
																calSendShareAmntInShareCurncy =  String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(share))/100);
													
																calSndParntAgtShrAmtInShareCur = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(parentAgencyShare))/100);
															}
															
															calParentAgntSendShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(parentAgencyShare))/100);
															
															
															Logger.log("Send ServiceCharge Percentage Calculation : \n calSendShareAmnt : " + calSendShareAmnt + "\n calSendShareAmntInShareCurncy : " + calSendShareAmntInShareCurncy + "\n calParentAgntSendShareAmnt : " + calParentAgntSendShareAmnt + "\n calSndParntAgtShrAmtInShareCur : " + calSndParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare, logFileName, logName, null, Logger.INFO);
														}
														
														calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)); 
														calGroupShareAmntInShareCurncy = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calSendShareAmntInShareCurncy));
														
														Logger.log("Alfanow Send Commission for ServiceCharge : \n calGroupShareAmnt : " + calGroupShareAmnt + "\n calShareAmt : " + calShareAmt + "\n  calSendShareAmnt :  " + calSendShareAmnt + "\n  calParentAgntSendShareAmnt :  " + calParentAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
													}
												}
											}
											catch(Throwable t)
											{
												Logger.log("Error in getShareCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
											}
											
											if("SERVICECHARGE".equalsIgnoreCase(commissionOn))
											{
												ArrayList groupTxnList = new ArrayList();
												ArrayList cehckBookedTxnForSend = new ArrayList();
												
												groupTxnList.add(groupId);								//0
												groupTxnList.add(rgtn);									//1
												groupTxnList.add(commissionStructure);					//2
												groupTxnList.add(commissionOn);							//3
												groupTxnList.add(share);								//4
												groupTxnList.add(shareType);							//5
												groupTxnList.add(shareCurrencyCode);					//6
												groupTxnList.add(parentAgencyShare);					//7
												groupTxnList.add(calShareAmt);							//8
												groupTxnList.add(calSuperShareAmt);						//9
												groupTxnList.add(calSendShareAmnt);						//10
												groupTxnList.add(calSendShareAmntInShareCurncy);		//11
												groupTxnList.add(calParentAgntSendShareAmnt);			//12
												groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
												groupTxnList.add(calRecvShareAmnt);						//14
												groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
												groupTxnList.add(calRecvParentAgntShareAmnt);			//16
												groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
												groupTxnList.add(remitType);							//18
												groupTxnList.add(calGroupShareAmnt);					//19
												groupTxnList.add("0");									//20
												groupTxnList.add("0");									//21
												groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
											
												try
												{
													cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
													Logger.log("checkTxnExisting Method Size :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in checkTxnExisting ", logFileName, logName, t, Logger.CRITICAL);
												}
											
												if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
												{
													String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0",calParentSendAgntShareAmnt = "0",calParentSendAgntSendShareAmnt = "0";
													String [] temp9	= (String [])cehckBookedTxnForSend.get(0);
													alfaNowServiceChrgCommission		= (temp9[0] == null) ? ""  :temp9[0];
													alfaNowAddServiceChrgCommission		= (temp9[1] == null) ? ""  :temp9[1];
													alfaNowFxGainCommission				= (temp9[2] == null) ? ""  :temp9[1];
													alfaNowCommissionInShare			= (temp9[3] == null) ? ""  :temp9[3];
													commissionOnSendData				= (temp9[4] == null) ? ""  :temp9[4];
													calServiceChrgSendAmnt				= (temp9[5] == null) ? ""  :temp9[5];
													calServiceChrgSendShareAmnt			= (temp9[6] == null) ? ""  :temp9[6];
													commissionOnRecvData				= (temp9[7] == null) ? ""  :temp9[7];
													calParentSendAgntShareAmnt			= (temp9[10] == null) ? ""  :temp9[10];
													calParentSendAgntSendShareAmnt		= (temp9[12] == null) ? ""  :temp9[12];
													
													Logger.log("Send ServiceChargeexisting RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
													
													calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
														
													calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
													
													calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
													
													calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
													
													if("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission))
													{
														alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
													}
													else
													{
														alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowServiceChrgCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
													}
													
													alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
													
													Logger.log("Send ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

													int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowServiceChrgCommission,alfaNowCommissionInShare,"SEND","SERVICECHARGE");
												}
												else
												{
													try
													{
														int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
														Logger.log("getShareCurrencyResult :  " + result, logFileName, logName, null, Logger.INFO);
													}
													catch(Throwable t)
													{
														Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
													}
												}
											}
											else if("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn))
											{
												ArrayList groupTxnList = new ArrayList();
												ArrayList cehckBookedTxnForSend = new ArrayList();
												
												groupTxnList.add(groupId);								//0
												groupTxnList.add(rgtn);									//1
												groupTxnList.add(commissionStructure);					//2
												groupTxnList.add(commissionOn);							//3
												groupTxnList.add(share);								//4
												groupTxnList.add(shareType);							//5
												groupTxnList.add(shareCurrencyCode);					//6
												groupTxnList.add(parentAgencyShare);					//7
												groupTxnList.add(calShareAmt);							//8
												groupTxnList.add(calSuperShareAmt);						//9
												groupTxnList.add(calSendShareAmnt);						//10
												groupTxnList.add(calSendShareAmntInShareCurncy);		//11
												groupTxnList.add(calParentAgntSendShareAmnt);			//12
												groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
												groupTxnList.add(calRecvShareAmnt);						//14
												groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
												groupTxnList.add(calRecvParentAgntShareAmnt);			//16
												groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
												groupTxnList.add(remitType);							//18
												groupTxnList.add("0");									//19
												groupTxnList.add(calGroupShareAmnt);					//20
												groupTxnList.add("0");									//21
												groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
											
												try
												{
													cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
													Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
												}
											
												if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
												{
													String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0";
													String [] temp7	= (String [])cehckBookedTxnForSend.get(0);
													alfaNowServiceChrgCommission		= (temp7[0] == null) ? ""  :temp7[0];
													alfaNowAddServiceChrgCommission		= (temp7[1] == null) ? ""  :temp7[1];
													alfaNowFxGainCommission				= (temp7[2] == null) ? ""  :temp7[2];
													alfaNowCommissionInShare			= (temp7[3] == null) ? ""  :temp7[3];
													commissionOnSendData				= (temp7[4] == null) ? ""  :temp7[4];
													calServiceChrgSendAmnt				= (temp7[5] == null) ? ""  :temp7[5];
													calServiceChrgSendShareAmnt			= (temp7[6] == null) ? ""  :temp7[6];
													commissionOnRecvData				= (temp7[7] == null) ? ""  :temp7[7];
													calParentSendAgntShareAmnt			= (temp7[10] == null) ? ""  :temp7[10];
													calParentSendAgntSendShareAmnt		= (temp7[12] == null) ? ""  :temp7[12];
													
													Logger.log("Send AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt, logFileName, logName, null, Logger.INFO);
												
													calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
													
													calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
													
													calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
													
													calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
													
													if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
													{
														alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
													}
													else
													{
														alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
													}
													
													alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
													
													Logger.log("Send AdditionalServiceCharge existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  " + alfaNowAddServiceChrgCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt, logFileName, logName, null, Logger.INFO);
													
													int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"SEND","ADDTIONALSERVICECHARGE");
												}
												else
												{
													try
													{
														int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
														Logger.log("getShareCurrencyResult :  " + result, logFileName, logName, null, Logger.INFO);
													}
													catch(Throwable t)
													{
														Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
													}
												}
											}
											else if("FXGAIN".equalsIgnoreCase(commissionOn))
											{
												ArrayList groupTxnList = new ArrayList();
												ArrayList cehckBookedTxnForSend = new ArrayList();
												
												groupTxnList.add(groupId);								//0
												groupTxnList.add(rgtn);									//1
												groupTxnList.add(commissionStructure);					//2
												groupTxnList.add(commissionOn);							//3
												groupTxnList.add(share);								//4
												groupTxnList.add(shareType);							//5
												groupTxnList.add(shareCurrencyCode);					//6
												groupTxnList.add(parentAgencyShare);					//7
												groupTxnList.add(calShareAmt);							//8
												groupTxnList.add(calSuperShareAmt);						//9
												groupTxnList.add(calSendShareAmnt);						//10
												groupTxnList.add(calSendShareAmntInShareCurncy);		//11
												groupTxnList.add(calParentAgntSendShareAmnt);			//12
												groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
												groupTxnList.add(calRecvShareAmnt);						//14
												groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
												groupTxnList.add(calRecvParentAgntShareAmnt);			//16
												groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
												groupTxnList.add(remitType);							//18
												groupTxnList.add("0");									//19
												groupTxnList.add("0");									//20
												groupTxnList.add(calGroupShareAmnt);					//21
												groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
											
												try
												{
													cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
													Logger.log("getShareCurrencyResult :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
												}
											
												if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
												{
													String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0";
													String [] temp8	= (String [])cehckBookedTxnForSend.get(0);
													alfaNowServiceChrgCommission		= (temp8[0] == null) ? ""  :temp8[0];
													alfaNowAddServiceChrgCommission		= (temp8[1] == null) ? ""  :temp8[1];
													alfaNowFxGainCommission				= (temp8[2] == null) ? ""  :temp8[2];
													alfaNowCommissionInShare			= (temp8[3] == null) ? ""  :temp8[3];
													commissionOnSendData				= (temp8[4] == null) ? ""  :temp8[4];
													calServiceChrgSendAmnt				= (temp8[5] == null) ? ""  :temp8[5];
													calServiceChrgSendShareAmnt			= (temp8[6] == null) ? ""  :temp8[6];
													commissionOnRecvData				= (temp8[7] == null) ? ""  :temp8[7];
													calParentSendAgntShareAmnt			= (temp8[10] == null) ? ""  :temp8[10];
													calParentSendAgntSendShareAmnt		= (temp8[12] == null) ? ""  :temp8[12];
													
													Logger.log("Send FxGain existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

													calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
													
													calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
													
													calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
													
													calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
													
													if("0.00000".equalsIgnoreCase(alfaNowFxGainCommission))
													{
														alfaNowFxGainCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
													}
													else
													{
														alfaNowFxGainCommission = String.valueOf((Double.parseDouble(alfaNowFxGainCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
													}
													
													alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
													
													Logger.log("Send FxGain existing RGTN after calculation data \n alfaNowFxGainCommission :  " + alfaNowFxGainCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt + "\n calParentSendAgntSendShareAmnt : " + calParentSendAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
													
													int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowFxGainCommission,alfaNowCommissionInShare,"SEND","FXGAIN");
												}
												else
												{
													try
													{
														int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
														Logger.log("insertGroupTxnComissionDtlsData :  " + result, logFileName, logName, null, Logger.INFO);
													}
													catch(Throwable t)
													{
														Logger.log("Error in insertGroupTxnComissionDtlsData ", logFileName, logName, t, Logger.CRITICAL);
													}
												}
											}
											else if("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn))
											{
												ArrayList groupTxnList = new ArrayList();
												ArrayList cehckBookedTxnForSend = new ArrayList();
												
												groupTxnList.add(groupId);								//0
												groupTxnList.add(rgtn);									//1
												groupTxnList.add(commissionStructure);					//2
												groupTxnList.add(commissionOn);							//3
												groupTxnList.add(share);								//4
												groupTxnList.add(shareType);							//5
												groupTxnList.add(shareCurrencyCode);					//6
												groupTxnList.add(parentAgencyShare);					//7
												groupTxnList.add(calShareAmt);							//8
												groupTxnList.add(calSuperShareAmt);						//9
												groupTxnList.add(calSendShareAmnt);						//10
												groupTxnList.add(calSendShareAmntInShareCurncy);		//11
												groupTxnList.add(calParentAgntSendShareAmnt);			//12
												groupTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
												groupTxnList.add(calRecvShareAmnt);						//14
												groupTxnList.add(calRecvShareAmntInShareCurncy);		//15
												groupTxnList.add(calRecvParentAgntShareAmnt);			//16
												groupTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
												groupTxnList.add(remitType);							//18
												groupTxnList.add("0");									//19
												groupTxnList.add(calGroupShareAmnt);					//20
												groupTxnList.add("0");									//21
												groupTxnList.add(calGroupShareAmntInShareCurncy);		//22
											
												try
												{
													cehckBookedTxnForSend = checkTxnExisting(groupId,rgtn,commissionStructure);
													Logger.log(" PRINCIPALAMOUNT SEND-ALL getShareCurrencyResult :  " + cehckBookedTxnForSend.size(), logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
												}
											
												if(cehckBookedTxnForSend != null && cehckBookedTxnForSend.size() > 0)
												{
													String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0", commissionOnSendData = "",commissionOnRecvData = "", calServiceChrgSendAmnt = "0", calServiceChrgSendShareAmnt = "0", calParentSendAgntShareAmnt = "0", calParentSendAgntSendShareAmnt = "0";
													String [] temp7	= (String [])cehckBookedTxnForSend.get(0);
													alfaNowServiceChrgCommission		= (temp7[0] == null) ? ""  :temp7[0];
													alfaNowAddServiceChrgCommission		= (temp7[1] == null) ? ""  :temp7[1];
													alfaNowFxGainCommission				= (temp7[2] == null) ? ""  :temp7[2];
													alfaNowCommissionInShare			= (temp7[3] == null) ? ""  :temp7[3];
													commissionOnSendData				= (temp7[4] == null) ? ""  :temp7[4];
													calServiceChrgSendAmnt				= (temp7[5] == null) ? ""  :temp7[5];
													calServiceChrgSendShareAmnt			= (temp7[6] == null) ? ""  :temp7[6];
													commissionOnRecvData				= (temp7[7] == null) ? ""  :temp7[7];
													calParentSendAgntShareAmnt			= (temp7[10] == null) ? ""  :temp7[10];
													calParentSendAgntSendShareAmnt		= (temp7[12] == null) ? ""  :temp7[12];
													
													Logger.log("Send PRINCIPALAMOUNT SEND-ALL existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt, logFileName, logName, null, Logger.INFO);
												
													calServiceChrgSendAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendAmnt) + Double.parseDouble(calSendShareAmnt)));
													
													calParentSendAgntShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntShareAmnt) + Double.parseDouble(calParentAgntSendShareAmnt)));
													
													calServiceChrgSendShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgSendShareAmnt) + Double.parseDouble(calSendShareAmntInShareCurncy)));
													
													calParentSendAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentSendAgntSendShareAmnt) + Double.parseDouble(calSndParntAgtShrAmtInShareCur)));
													
													if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
													{
														alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
													}
													else
													{
														alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calSendShareAmnt) - Double.parseDouble(calParentAgntSendShareAmnt)));
													}
													
													alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) + Double.parseDouble(calSendShareAmntInShareCurncy)));
													
													Logger.log("Send PRINCIPALAMOUNT SEND-ALL existing RGTN after calculation data \n alfaNowAddServiceChrgCommission :  " + alfaNowAddServiceChrgCommission + "\n calServiceChrgSendAmnt : " + calServiceChrgSendAmnt  + "\n calServiceChrgSendShareAmnt : " + calServiceChrgSendShareAmnt + "\n calParentSendAgntShareAmnt : " + calParentSendAgntShareAmnt, logFileName, logName, null, Logger.INFO);
													
													int updateTxnDtls = updateTxnData(groupTxnList,calServiceChrgSendAmnt,calServiceChrgSendShareAmnt,calParentSendAgntShareAmnt,calParentSendAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"SEND","PRINCIPALAMOUNT");
												}
												else
												{
													try
													{
														int result = insertGroupTxnComissionDtlsData(groupTxnList,"SEND");
														Logger.log(" PRINCIPALAMOUNT SEND-ALL getShareCurrencyResult :  " + result, logFileName, logName, null, Logger.INFO);
													}
													catch(Throwable t)
													{
														Logger.log("Error in getPurpose PRINCIPALAMOUNT SEND-ALL ", logFileName, logName, t, Logger.CRITICAL);
													}
												}
											}
										}
									}
									else
									{
										noDefFoundSend = "true";
										Logger.log("\n No Defination found for send " , logFileName, logName, null, Logger.INFO);
									}
								}
							}
						}
						}
						finally
						{
							calSendShareAmnt = "0";
							calSendShareAmntInShareCurncy = "0";
							calParentAgntSendShareAmnt="0";
							calSndParntAgtShrAmtInShareCur="0";
						}
						
					}
				}
				try
				{
					if(!"true".equalsIgnoreCase(noDefFoundSend))
					{
						int updateTransactionStatus = updateTxnFlagData(groupId, rgtn, "SEND", "C");
						Logger.log("updateTxnFlagData Send:  " + updateTransactionStatus, logFileName, logName, null, Logger.INFO);
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in updateTxnFlagData Send", logFileName, logName, t, Logger.CRITICAL);
				}
			}
		}

		//Recv Section
		ArrayList getRecvCurrentDateRgtnListResult = new ArrayList();

		try
		{
			getRecvCurrentDateRgtnListResult = getCurrentDateRgtnList(groupId,rgtn);
			Logger.log("getRecvCurrentDateRgtnListResult :  " + getRecvCurrentDateRgtnListResult.size(), logFileName, logName, null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvCurrentDateRgtnListResult ", logFileName, logName, t, Logger.CRITICAL);
		}

		if(getRecvCurrentDateRgtnListResult != null && getRecvCurrentDateRgtnListResult.size() > 0 && "RECV".equalsIgnoreCase(remitType))
		{
			for(int i=0;i<getRecvCurrentDateRgtnListResult.size();i++)
			{
				String [] temp1	= (String [])getRecvCurrentDateRgtnListResult.get(i);
				agencyId				= (temp1[0]  == null) ? ""  :temp1[0];
				sendCountryCode			= (temp1[1]  == null) ? ""  :temp1[1];
				sendCurrencyCode		= (temp1[2]  == null) ? ""  :temp1[2];
				recvCountryCode			= (temp1[3]  == null) ? ""  :temp1[3];
				recvCurrencyCode		= (temp1[4]  == null) ? ""  :temp1[4];
				bookingDate				= (temp1[5]  == null) ? ""  :temp1[5];
				receiveModeCode			= (temp1[6]  == null) ? ""  :temp1[6];
				processingPartner		= (temp1[7]  == null) ? ""  :temp1[7];
				enteredAmount			= (temp1[8]  == null) ? ""  :temp1[8];
				recvAmount				= (temp1[9]  == null) ? ""  :temp1[9];
				sendRoleId				= (temp1[10] == null) ? ""  :temp1[10];
				groupTxnFee				= (temp1[11] == null) ? ""  :temp1[11];
				custTxnFee				= (temp1[12] == null) ? ""  :temp1[12];
				totalspread				= (temp1[13] == null) ? ""  :temp1[13];
				feeFlatPercFlag			= (temp1[14] == null) ? ""  :temp1[14];
				rgtn					= (temp1[15] == null) ? ""  :temp1[15];
				
				Logger.log("Recv Section \n agencyId :  " + agencyId + "\n sendCountryCode : " + sendCountryCode + "\n sendCurrencyCode : " + sendCurrencyCode + "\n recvCountryCode : " + recvCountryCode + "\n recvCurrencyCode : " + recvCurrencyCode + "\n bookingDate : " + bookingDate + "\n receiveModeCode : " + receiveModeCode + "\n processingPartner : " + processingPartner + "\n enteredAmount : " + enteredAmount + "\n recvAmount : " + recvAmount + "\n sendRoleId : " + sendRoleId + "\n groupTxnFee : " + groupTxnFee + "\n custTxnFee : " + custTxnFee + "\n totalspread : " + totalspread + "\n feeFlatPercFlag : " + feeFlatPercFlag + "\n rgtn : " + rgtn, logFileName, logName, null, Logger.INFO);
				
				ArrayList getRgtnResult = new ArrayList();
				try
				{
					getRgtnResult = getRgtnChecked(groupId,rgtn,"RECV");  
					Logger.log("getRgtnResult :  " + getRgtnResult.size(), logFileName, logName, null, Logger.INFO);
				}
				catch(Throwable t)
				{
					Logger.log("Error in getRgtnResult ", logFileName, logName, t, Logger.CRITICAL);
				}
			
				if(getRgtnResult != null && getRgtnResult.size() > 0)
				{
					Logger.log("Rgtn is already calculated :  " + rgtn, logFileName, logName, null, Logger.INFO);
				}
				else
				{
					ArrayList getRecvTotalSumAgencyWiseResult = new ArrayList();
					
					try
					{
						getRecvTotalSumAgencyWiseResult = getTotalSumAgencyWise(groupId,"RECV",processingPartner,bookingDate,receiveModeCode);
						Logger.log("getRecvTotalSumAgencyWiseResult :  " + getRecvTotalSumAgencyWiseResult.size(), logFileName, logName, null, Logger.INFO);
						
						if(getRecvTotalSumAgencyWiseResult != null && getRecvTotalSumAgencyWiseResult.size() > 0)
						{
							for(int k=0;k<getRecvTotalSumAgencyWiseResult.size();k++)
							{
								String [] temp2	= (String [])getRecvTotalSumAgencyWiseResult.get(0);
								totalAgencyAmountForWeek = (temp2[0]  == null) ? "0"  :temp2[0];
								totalAgencyAmountForWeek = String.valueOf((Double.parseDouble(totalAgencyAmountForWeek) + Double.parseDouble(recvAmount)));
								Logger.log("Recv Section totalAgencyAmountForWeek :  " + totalAgencyAmountForWeek, logFileName, logName, null, Logger.INFO);
							}
						}
					}
					catch(Throwable t)
					{
						Logger.log("Error in getRecvTotalSumAgencyWiseResult ", logFileName, logName, t, Logger.CRITICAL);
					}

					if("P".equalsIgnoreCase(feeFlatPercFlag))
					{
						groupTxnFee = String.valueOf((Double.parseDouble(enteredAmount) * Double.parseDouble(groupTxnFee))/100);
						custTxnFee = String.valueOf((Double.parseDouble(enteredAmount) * Double.parseDouble(custTxnFee))/100);
						Logger.log("Recv Section : \n Charges in Percentage  calculation :  " + groupTxnFee + "\n custTxnFee : " + custTxnFee, logFileName, logName, null, Logger.INFO);
					}
				
					for(int y=0;y<counter;y++)
					{
						try{
						if("SERVICECHARGE".equalsIgnoreCase((String)commissionTypeData.get(y)))
						{
							amountToChargedOn = groupTxnFee;
						}
						else if("ADDITIONALSERVICECHARGE".equalsIgnoreCase((String)commissionTypeData.get(y)))
						{
							amountToChargedOn = custTxnFee;
						} else if ("PRINCIPALAMOUNT".equalsIgnoreCase((String) commissionTypeData.get(y))) {
							amountToChargedOn =  recvAmount;
						}
						
						ArrayList getRecvResult = new ArrayList();
						ArrayList getRecvCurrencyResult = new ArrayList();
						ArrayList getRecvShareCurrencyResult = new ArrayList();
						ArrayList configReqData = new ArrayList();
						
						configReqData.add(groupId);
						configReqData.add("RECV");
						configReqData.add(sendCountryCode);
						configReqData.add(sendCurrencyCode);
						configReqData.add(recvCountryCode);
						configReqData.add(recvCurrencyCode);
						configReqData.add(processingPartner);
						configReqData.add(receiveModeCode);
						configReqData.add(totalAgencyAmountForWeek);
						configReqData.add(bookingDate);
					
						// For Specific AGENCYID and Specific CountryCurrency			
						try
						{
							getRecvResult = getTxnCommissionConfigForRecv(configReqData,(String)commissionTypeData.get(y),"Both");
							Logger.log("getRecvResult :  " + getRecvResult.size(), logFileName, logName, null, Logger.INFO);
						}
						catch(Throwable t)
						{
							Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
						}
					
						if(getRecvResult != null && getRecvResult.size() > 0)
						{
							for(int l=0;l<getRecvResult.size();l++)
							{
								String [] temp6		= (String [])getRecvResult.get(l);
								
								commissionStructure	= (temp6[0]  == null) ? ""  :temp6[0];
								commissionOn		= (temp6[1]  == null) ? ""  :temp6[1];		
								rangeFrom			= (temp6[2]  == null) ? ""  :temp6[2];			
								rangeTo				= (temp6[3]  == null) ? ""  :temp6[3];	
								effectiveDate		= (temp6[5]  == null) ? ""  :temp6[5];		
								share				= (temp6[6]  == null) ? ""  :temp6[6];			
								shareType			= (temp6[7]  == null) ? ""  :temp6[7];			
								parentAgencyShare	= (temp6[8]  == null) ? ""  :temp6[8];	
								shareCurrencyCode	= (temp6[9]  == null) ? ""  :temp6[9];
							
								Logger.log("Recv Section commissionStructure :  " + commissionStructure + "\n commissionOn : " + commissionOn + "\n rangeFrom : " + rangeFrom + "\n rangeTo : " + rangeTo + "\n remitType : " + remitType + "\n effectiveDate : " + effectiveDate + "\n share : " + share + "\n shareType : " + shareType + "\n parentAgencyShare : " + parentAgencyShare + "\n shareCurrencyCode : " + shareCurrencyCode, logFileName, logName, null, Logger.INFO);
											
								try
								{
									getRecvCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV");
									Logger.log("getRecvCurrencyResult :  " + getRecvCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
								}
								catch(Throwable t)
								{
									Logger.log("Error in Recv Section getRecvCurrencyResult ", logFileName, logName, t, Logger.CRITICAL);
								}
							
								try
								{
									if("".equalsIgnoreCase(shareCurrencyCode))
									{
										shareCurrencyCode = sendCurrencyCode;
									}
									getRecvShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode, "RECV");
									Logger.log("getRecvShareCurrencyResult :  " + getRecvShareCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
								}
								catch(Throwable t)
								{
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}
										
								if(getRecvShareCurrencyResult != null && getRecvShareCurrencyResult.size() > 0)
								{
									String [] temp2	= (String [])getRecvShareCurrencyResult.get(0);
									usdShareCurrencyRate = (temp2[0] == null) ? ""  :temp2[0];
								}
								
								try
								{
									if(getRecvCurrencyResult != null && getRecvCurrencyResult.size() > 0)
									{
										String [] temp3	= (String [])getRecvCurrencyResult.get(0);
										usdCurrencyRate = (temp3[0] == null) ? ""  :temp3[0];
											
										Logger.log("Receive ServiceCharge Currency Rate :  \n Share Currency Rate : " + usdShareCurrencyRate + "\n Send Currency Rate : " + usdCurrencyRate, logFileName, logName, null, Logger.INFO);
										
										if("FXGAIN".equalsIgnoreCase((String)commissionTypeData.get(y)))
										{
											double sendAmountInUsd = Double.parseDouble(enteredAmount) * Double.parseDouble(usdCurrencyRate);
											String wtdAvgRate = "";
											
											ArrayList getWtdAvgRateResult = new ArrayList();
											try
											{
												getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,recvCurrencyCode); 
												Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t, Logger.CRITICAL);
											}
											
											if(getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0)
											{
												String [] temp21	= (String [])getWtdAvgRateResult.get(0);
												wtdAvgRate = (temp21[0] == null) ? ""  :temp21[0];
											}
											
											double alfaNowPayingInUsd = Double.parseDouble(recvAmount) / Double.parseDouble(wtdAvgRate);
											fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
											amountToChargedOn = String.valueOf(fxGainCharges);
											
											Logger.log("Send Section : sendAmountInUsd Charges :  " + sendAmountInUsd + "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd + "\n wtdAvgRate : " + wtdAvgRate + "\n fxGainCharges : " + fxGainCharges, logFileName, logName, null, Logger.INFO);
											
											//Calculated Service Chrg in Equ USD
											calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
											
											calSuperShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
										}
										else
										{
											//Calculated Service Chrg in Equ USD
											calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
											
											calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
										}
											
										Logger.log("Receive ServiceCharge Amount : ServiceCharge Amount :  " + amountToChargedOn + "\n ServiceCharge charge in USD : " + calShareAmt + "\n calSuperShareAmt : " + calSuperShareAmt + "\n recvCurrencyCode ; " + recvCurrencyCode, logFileName, logName, null, Logger.INFO);
																					
										if("RECV".equalsIgnoreCase(remitType))
										{
											if("F".equalsIgnoreCase(shareType))
											{
												if("USD".equalsIgnoreCase(shareCurrencyCode))
												{
													calRecvShareAmnt = String.valueOf(Double.parseDouble(share));
														
													calRecvParentAgntShareAmnt = String.valueOf(Double.parseDouble(parentAgencyShare));
												}
												else
												{
													ArrayList getShareCurrAvgRateResult = new ArrayList();
													try
													{
														getShareCurrAvgRateResult = getWtdAvgRate(groupId, processingPartner,recvCurrencyCode); 
														Logger.log("getWtdAvgRate :  " + getShareCurrAvgRateResult.size(), logFileName, logName, null, Logger.INFO);
													}
													catch(Throwable t)
													{
														Logger.log("Error in getShareCurrAvgRateResult ", logFileName, logName, t, Logger.CRITICAL);
													}
													
													if(getShareCurrAvgRateResult != null && getShareCurrAvgRateResult.size() > 0)
													{
														String [] temp23	= (String [])getShareCurrAvgRateResult.get(0);
														usdAgentShareCurrencyRate = (temp23[0] == null) ? ""  :temp23[0];
													}
													
													calRecvShareAmnt = String.valueOf(Double.parseDouble(share) / Double.parseDouble(usdAgentShareCurrencyRate));
														
													calRecvParentAgntShareAmnt = String.valueOf(Double.parseDouble(parentAgencyShare) / Double.parseDouble(usdAgentShareCurrencyRate));
												}
												
												if(!"FXGAIN".equalsIgnoreCase(commissionOn))
												{
													calRecvShareAmntInShareCurncy = String.valueOf((Double.parseDouble(share)));
													
													calRecParntAgtShrAmtInShareCur = String.valueOf(Double.parseDouble(parentAgencyShare));
												}
						
						
												Logger.log("Receive ServiceCharge Flat Calculation : \n calRecvShareAmnt : " + calRecvShareAmnt + "\n calRecvShareAmntInShareCurncy : " + calRecvShareAmntInShareCurncy + "\n calRecvParentAgntShareAmnt : " + calRecvParentAgntShareAmnt + "\n calRecParntAgtShrAmtInShareCur : " + calRecParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare , logFileName, logName, null, Logger.INFO);
											} 
											else if("P".equalsIgnoreCase(shareType))
											{
												calRecvShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(share))/100);
												if(!"FXGAIN".equalsIgnoreCase(commissionOn))
												{
													calRecvShareAmntInShareCurncy =  String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(share))/100);
													
													calRecParntAgtShrAmtInShareCur = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(parentAgencyShare))/100);
												}
											
												calRecvParentAgntShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(parentAgencyShare))/100);
					
												Logger.log("Receive ServiceCharge Percentage Calculation : \n calRecvShareAmnt : " + calRecvShareAmnt + "\n calRecvShareAmntInShareCurncy : " + calRecvShareAmntInShareCurncy + "\n calRecvParentAgntShareAmnt : " + calRecvParentAgntShareAmnt + "\n calRecParntAgtShrAmtInShareCur : " + calRecParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare, logFileName, logName, null, Logger.INFO);
											}
											calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt));
											
											calGroupShareAmntInShareCurncy = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calRecvShareAmntInShareCurncy));
											
											Logger.log("Alfanow Receive Commission for ServiceCharge : \n calGroupShareAmnt : " + calGroupShareAmnt + "\n calShareAmt : " + calShareAmt + "\n  calRecvShareAmnt :  " + calRecvShareAmnt + "\n  calRecvParentAgntShareAmnt :  " + calRecvParentAgntShareAmnt, logFileName, logName, null, Logger.INFO);
										}
											
										if("SERVICECHARGE".equalsIgnoreCase(commissionOn))
										{
											ArrayList groupRecvTxnList = new ArrayList();
											ArrayList cehckBookedTxn = new ArrayList();
										
											groupRecvTxnList.add(groupId);								//0
											groupRecvTxnList.add(rgtn);									//1
											groupRecvTxnList.add(commissionStructure);					//2
											groupRecvTxnList.add(commissionOn);							//3
											groupRecvTxnList.add(share);								//4
											groupRecvTxnList.add(shareType);							//5
											groupRecvTxnList.add(shareCurrencyCode);					//6
											groupRecvTxnList.add(parentAgencyShare);					//7
											groupRecvTxnList.add(calShareAmt);							//8
											groupRecvTxnList.add(calSuperShareAmt);						//9
											groupRecvTxnList.add(calSendShareAmnt);						//10
											groupRecvTxnList.add(calSendShareAmntInShareCurncy);		//11
											groupRecvTxnList.add(calParentAgntSendShareAmnt);			//12
											groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
											groupRecvTxnList.add(calRecvShareAmnt);						//14
											groupRecvTxnList.add(calRecvShareAmntInShareCurncy);		//15
											groupRecvTxnList.add(calRecvParentAgntShareAmnt);			//16
											groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
											groupRecvTxnList.add(remitType);							//18
											groupRecvTxnList.add(calGroupShareAmnt);					//19
											groupRecvTxnList.add("0");									//20
											groupRecvTxnList.add("0");									//21
											groupRecvTxnList.add(calGroupShareAmntInShareCurncy);		//22
											
											try
											{
												cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
												Logger.log("cehckBookedTxn :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in cehckBookedTxn ", logFileName, logName, t, Logger.CRITICAL);
											}
													
											if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
											{
												String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0",calParentRecvAgntShareAmnt = "0",calParentRecvAgntSendShareAmnt = "0";
												
												String [] temp4	= (String [])cehckBookedTxn.get(0);
												alfaNowServiceChrgCommission		= (temp4[0] == null) ? ""  :temp4[0];
												alfaNowAddServiceChrgCommission		= (temp4[1] == null) ? ""  :temp4[1];
												alfaNowFxGainCommission				= (temp4[2] == null) ? ""  :temp4[2];
												alfaNowCommissionInShare			= (temp4[3] == null) ? ""  :temp4[3];
												commissionOnSendData				= (temp4[4] == null) ? ""  :temp4[4];
												commissionOnRecvData				= (temp4[7] == null) ? ""  :temp4[7];
												calServiceChrgRecvAmnt				= (temp4[8] == null) ? ""  :temp4[8];
												calServiceChrgRecvShareAmnt			= (temp4[9] == null) ? ""  :temp4[9];
												calParentRecvAgntShareAmnt			= (temp4[11] == null) ? ""  :temp4[11];
												calParentRecvAgntSendShareAmnt		= (temp4[13] == null) ? ""  :temp4[13];
						
												Logger.log("Receive ServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calParentRecvAgntSendShareAmnt : " + calParentRecvAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
													
												calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));
													
												calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));
													
												calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy)));
												
												calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));
													
												if("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission))
												{
													alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
												}
												else
												{
													alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowServiceChrgCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
												}
													
												alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) - Double.parseDouble(calRecvShareAmntInShareCurncy)));
												
												Logger.log("Receive ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n calParentRecvAgntSendShareAmnt : " + calParentRecvAgntSendShareAmnt, logFileName, logName, null, Logger.INFO); 
													
												int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowServiceChrgCommission,alfaNowCommissionInShare,"RECV","SERVICECHARGE");
											}
											else
											{
												int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
											}
										}
										else if("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn))
										{
											ArrayList groupRecvTxnList = new ArrayList();
											ArrayList cehckBookedTxn = new ArrayList();
										
											groupRecvTxnList.add(groupId);								//0
											groupRecvTxnList.add(rgtn);									//1
											groupRecvTxnList.add(commissionStructure);					//2
											groupRecvTxnList.add(commissionOn);							//3
											groupRecvTxnList.add(share);								//4
											groupRecvTxnList.add(shareType);							//5
											groupRecvTxnList.add(shareCurrencyCode);					//6
											groupRecvTxnList.add(parentAgencyShare);					//7
											groupRecvTxnList.add(calShareAmt);							//8
											groupRecvTxnList.add(calSuperShareAmt);						//9
											groupRecvTxnList.add(calSendShareAmnt);						//10
											groupRecvTxnList.add(calSendShareAmntInShareCurncy);		//11
											groupRecvTxnList.add(calParentAgntSendShareAmnt);			//12
											groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
											groupRecvTxnList.add(calRecvShareAmnt);						//14
											groupRecvTxnList.add(calRecvShareAmntInShareCurncy);		//15
											groupRecvTxnList.add(calRecvParentAgntShareAmnt);			//16
											groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
											groupRecvTxnList.add(remitType);							//18
											groupRecvTxnList.add("0");									//19
											groupRecvTxnList.add(calGroupShareAmnt);					//20
											groupRecvTxnList.add("0");									//21
											groupRecvTxnList.add(calGroupShareAmntInShareCurncy);		//20
											
											try
											{
												cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
												Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
											}
												
											if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
											{
												String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0";
												
												String [] temp4	= (String [])cehckBookedTxn.get(0);
												alfaNowServiceChrgCommission		= (temp4[0] == null) ? ""  :temp4[0];
												alfaNowAddServiceChrgCommission		= (temp4[1] == null) ? ""  :temp4[1];
												alfaNowFxGainCommission				= (temp4[2] == null) ? ""  :temp4[2];
												alfaNowCommissionInShare			= (temp4[3] == null) ? ""  :temp4[3];
												commissionOnSendData				= (temp4[4] == null) ? ""  :temp4[4];
												commissionOnRecvData				= (temp4[7] == null) ? ""  :temp4[7];
												calServiceChrgRecvAmnt				= (temp4[8] == null) ? ""  :temp4[8];
												calServiceChrgRecvShareAmnt			= (temp4[9] == null) ? ""  :temp4[9];
												calParentRecvAgntShareAmnt			= (temp4[11] == null) ? ""  :temp4[11];
												calParentRecvAgntSendShareAmnt		= (temp4[13] == null) ? ""  :temp4[13];
												
												Logger.log("Receive AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calParentRecvAgntSendShareAmnt : " + calParentRecvAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
													
												calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));
													
												calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));
													
												calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy)));
												
												calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));
											
												if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
												{
													alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
												}
												else
												{
													alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
												}
												
												alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) - Double.parseDouble(calRecvShareAmntInShareCurncy)));
												
												Logger.log("Receive AdditionalServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n calParentRecvAgntSendShareAmnt : " + calParentRecvAgntSendShareAmnt, logFileName, logName, null, Logger.INFO); 
											
												int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"RECV","ADDTIONALSERVICECHARGE");
											}
											else
											{
												int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
											}
										}
										else if("FXGAIN".equalsIgnoreCase(commissionOn))
										{
											ArrayList groupRecvTxnList = new ArrayList();
											ArrayList cehckBookedTxn = new ArrayList();

											groupRecvTxnList.add(groupId);                                //0
											groupRecvTxnList.add(rgtn);                                    //1
											groupRecvTxnList.add(commissionStructure);                    //2
											groupRecvTxnList.add(commissionOn);                            //3
											groupRecvTxnList.add(share);                                //4
											groupRecvTxnList.add(shareType);                            //5
											groupRecvTxnList.add(shareCurrencyCode);                    //6
											groupRecvTxnList.add(parentAgencyShare);                    //7
											groupRecvTxnList.add(calShareAmt);                            //8
											groupRecvTxnList.add(calSuperShareAmt);                        //9
											groupRecvTxnList.add(calSendShareAmnt);                        //10
											groupRecvTxnList.add(calSendShareAmntInShareCurncy);        //11
											groupRecvTxnList.add(calParentAgntSendShareAmnt);            //12
											groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);        //13
											groupRecvTxnList.add(calRecvShareAmnt);                        //14
											groupRecvTxnList.add(calRecvShareAmntInShareCurncy);        //15
											groupRecvTxnList.add(calRecvParentAgntShareAmnt);            //16
											groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);        //17
											groupRecvTxnList.add(remitType);                            //18
											groupRecvTxnList.add("0");                                    //19
											groupRecvTxnList.add("0");                                    //20
											groupRecvTxnList.add(calGroupShareAmnt);                    //21
											groupRecvTxnList.add(calGroupShareAmntInShareCurncy);        //20

											try
											{
												cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
												Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
											}

											if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
											{
												String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0";
												String [] temp4    = (String [])cehckBookedTxn.get(0);
												alfaNowServiceChrgCommission        = (temp4[0] == null) ? ""  :temp4[0];
												alfaNowAddServiceChrgCommission        = (temp4[1] == null) ? ""  :temp4[1];
												alfaNowFxGainCommission                = (temp4[2] == null) ? ""  :temp4[2];
												alfaNowCommissionInShare            = (temp4[3] == null) ? ""  :temp4[3];
												commissionOnSendData                = (temp4[4] == null) ? ""  :temp4[4];
												commissionOnRecvData                = (temp4[7] == null) ? ""  :temp4[7];
												calServiceChrgRecvAmnt                = (temp4[8] == null) ? ""  :temp4[8];
												calServiceChrgRecvShareAmnt            = (temp4[9] == null) ? ""  :temp4[9];
												calParentRecvAgntShareAmnt            = (temp4[11] == null) ? ""  :temp4[11];
												calParentRecvAgntSendShareAmnt        = (temp4[13] == null) ? ""  :temp4[13];

												Logger.log("Receive FxGain existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calParentRecvAgntSendShareAmnt : " + calParentRecvAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);

												calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));

												calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));

												calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy))); 

												calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

												if("0.00000".equalsIgnoreCase(alfaNowFxGainCommission))
												{
													alfaNowFxGainCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
												}
												else
												{
													alfaNowFxGainCommission = String.valueOf((Double.parseDouble(alfaNowFxGainCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
												}

												Logger.log("Receive FxGain existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n calParentRecvAgntSendShareAmnt : " + calParentRecvAgntSendShareAmnt, logFileName, logName, null, Logger.INFO); 
												
												int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowFxGainCommission,alfaNowCommissionInShare,"RECV","FXGAIN");
											}
											else
											{
												int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
											}
										}else if("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn))
										{
											ArrayList groupRecvTxnList = new ArrayList();
											ArrayList cehckBookedTxn = new ArrayList();
										
											groupRecvTxnList.add(groupId);								//0
											groupRecvTxnList.add(rgtn);									//1
											groupRecvTxnList.add(commissionStructure);					//2
											groupRecvTxnList.add(commissionOn);							//3
											groupRecvTxnList.add(share);								//4
											groupRecvTxnList.add(shareType);							//5
											groupRecvTxnList.add(shareCurrencyCode);					//6
											groupRecvTxnList.add(parentAgencyShare);					//7
											groupRecvTxnList.add(calShareAmt);							//8
											groupRecvTxnList.add(calSuperShareAmt);						//9
											groupRecvTxnList.add(calSendShareAmnt);						//10
											groupRecvTxnList.add(calSendShareAmntInShareCurncy);		//11
											groupRecvTxnList.add(calParentAgntSendShareAmnt);			//12
											groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
											groupRecvTxnList.add(calRecvShareAmnt);						//14
											groupRecvTxnList.add(calRecvShareAmntInShareCurncy);		//15
											groupRecvTxnList.add(calRecvParentAgntShareAmnt);			//16
											groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
											groupRecvTxnList.add(remitType);							//18
											groupRecvTxnList.add("0");									//19
											groupRecvTxnList.add(calGroupShareAmnt);					//20
											groupRecvTxnList.add("0");									//21
											groupRecvTxnList.add(calGroupShareAmntInShareCurncy);		//20
											
											try
											{
												cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
												Logger.log(" PRINCIPALAMOUNT RECV-Both getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in getPurpose PRINCIPALAMOUNT RECV-Both ", logFileName, logName, t, Logger.CRITICAL);
											}
												
											if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
											{
												String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0";
												
												String [] temp4	= (String [])cehckBookedTxn.get(0);
												alfaNowServiceChrgCommission		= (temp4[0] == null) ? ""  :temp4[0];
												alfaNowAddServiceChrgCommission		= (temp4[1] == null) ? ""  :temp4[1];
												alfaNowFxGainCommission				= (temp4[2] == null) ? ""  :temp4[2];
												alfaNowCommissionInShare			= (temp4[3] == null) ? ""  :temp4[3];
												commissionOnSendData				= (temp4[4] == null) ? ""  :temp4[4];
												commissionOnRecvData				= (temp4[7] == null) ? ""  :temp4[7];
												calServiceChrgRecvAmnt				= (temp4[8] == null) ? ""  :temp4[8];
												calServiceChrgRecvShareAmnt			= (temp4[9] == null) ? ""  :temp4[9];
												calParentRecvAgntShareAmnt			= (temp4[11] == null) ? ""  :temp4[11];
												calParentRecvAgntSendShareAmnt		= (temp4[13] == null) ? ""  :temp4[13];
												
												Logger.log("Receive PRINCIPALAMOUNT RECV-Both existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calParentRecvAgntSendShareAmnt : " + calParentRecvAgntSendShareAmnt, logFileName, logName, null, Logger.INFO);
													
												calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));
													
												calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));
													
												calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy)));
												
												calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));
											
												if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
												{
													alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
												}
												else
												{
													alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
												}
												
												alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) - Double.parseDouble(calRecvShareAmntInShareCurncy)));
												
												Logger.log("Receive PRINCIPALAMOUNT RECV-Both existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n calParentRecvAgntSendShareAmnt : " + calParentRecvAgntSendShareAmnt, logFileName, logName, null, Logger.INFO); 
											
												int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"RECV","PRINCIPALAMOUNT");
											}
											else
											{
												int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
											}
										}
									}
								}
								catch(Throwable t)
								{
									Logger.log("Error in getPurpose PRINCIPALAMOUNT RECV-Both ", logFileName, logName, t, Logger.CRITICAL);
								}
							}
						}
						else
						{
							// For Specific AGENCYID and All CountryCurrency
							ArrayList getRecvAgencySpecificResult = new ArrayList();
							try
							{
								getRecvAgencySpecificResult = getTxnCommissionConfigForRecv(configReqData,(String)commissionTypeData.get(y),"SpecificAgency");
								Logger.log("\n 650 getRecvAgencySpecificResult :  " + getRecvAgencySpecificResult.size() + "\n totalAmount : " + totalAmount , logFileName, logName, null, Logger.INFO);
							}
							catch(Throwable t)
							{
								Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
							}
							
							if(getRecvAgencySpecificResult != null && getRecvAgencySpecificResult.size() > 0)
							{
								for(int l=0;l<getRecvAgencySpecificResult.size();l++)
								{
									String [] temp6		= (String [])getRecvAgencySpecificResult.get(l);
									
									commissionStructure	= (temp6[0]  == null) ? ""  :temp6[0];
									commissionOn		= (temp6[1]  == null) ? ""  :temp6[1];		
									rangeFrom			= (temp6[2]  == null) ? ""  :temp6[2];			
									rangeTo				= (temp6[3]  == null) ? ""  :temp6[3];	
									effectiveDate		= (temp6[5]  == null) ? ""  :temp6[5];		
									share				= (temp6[6]  == null) ? ""  :temp6[6];			
									shareType			= (temp6[7]  == null) ? ""  :temp6[7];			
									parentAgencyShare	= (temp6[8]  == null) ? ""  :temp6[8];	
									shareCurrencyCode	= (temp6[9]  == null) ? ""  :temp6[9];
									
									Logger.log("Recv Section commissionStructure :  " + commissionStructure + "\n commissionOn : " + commissionOn + "\n rangeFrom : " + rangeFrom + "\n rangeTo : " + rangeTo + "\n remitType : " + remitType + "\n effectiveDate : " + effectiveDate + "\n share : " + share + "\n shareType : " + shareType + "\n parentAgencyShare : " + parentAgencyShare + "\n shareCurrencyCode : " + shareCurrencyCode, logFileName, logName, null, Logger.INFO);
										
									try
									{
										getRecvCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV");
										Logger.log("getRecvShareCurrencyResult :  " + getRecvCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}
										
									try
									{
										if("".equalsIgnoreCase(shareCurrencyCode))
										{
											shareCurrencyCode = sendCurrencyCode;
										}
										getRecvShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode, "RECV");
										Logger.log("getRecvShareCurrencyResult :  " + getRecvShareCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}
											
									if(getRecvShareCurrencyResult != null && getRecvShareCurrencyResult.size() > 0)
									{
										String [] temp2	= (String [])getRecvShareCurrencyResult.get(0);
										usdShareCurrencyRate = (temp2[0] == null) ? ""  :temp2[0];
									}
										
									try
									{
										if(getRecvCurrencyResult != null && getRecvCurrencyResult.size() > 0)
										{
											String [] temp3	= (String [])getRecvCurrencyResult.get(0);
											usdCurrencyRate = (temp3[0] == null) ? ""  :temp3[0];
											
											Logger.log("Receive ServiceCharge Currency Rate :  \n Share Currency Rate : " + usdShareCurrencyRate + "\n Send Currency Rate : " + usdCurrencyRate, logFileName, logName, null, Logger.INFO);
											
											if("FXGAIN".equalsIgnoreCase((String)commissionTypeData.get(y)))
											{
												double sendAmountInUsd = Double.parseDouble(enteredAmount) * Double.parseDouble(usdCurrencyRate);
												String wtdAvgRate = "";
												
												ArrayList getWtdAvgRateResult = new ArrayList();
												try
												{
													getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,recvCurrencyCode); 
													Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(), logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t, Logger.CRITICAL);
												}
												
												if(getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0)
												{
													String [] temp21	= (String [])getWtdAvgRateResult.get(0);
													wtdAvgRate = (temp21[0] == null) ? ""  :temp21[0];
												}
												
												double alfaNowPayingInUsd = Double.parseDouble(recvAmount) / Double.parseDouble(wtdAvgRate);
												fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
												amountToChargedOn = String.valueOf(fxGainCharges);
												
												Logger.log("Send Section : sendAmountInUsd Charges :  " + sendAmountInUsd + "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd, logFileName, logName, null, Logger.INFO);
												Logger.log("Send Section : FxGain Charges :  " + fxGainCharges + "\n amountToChargedOn : " + amountToChargedOn, logFileName, logName, null, Logger.INFO);
												
												//Calculated Service Chrg in Equ USD
												calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
												
												calSuperShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
											}
											else
											{
												//Calculated Service Chrg in Equ USD
												calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
												
												calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
											}
												
											Logger.log("Receive ServiceCharge Amount : ServiceCharge Amount :  " + amountToChargedOn + "\n ServiceCharge charge in USD : " + calShareAmt + "\n calSuperShareAmt : " + calSuperShareAmt + "\n recvCurrencyCode ; " + recvCurrencyCode, logFileName, logName, null, Logger.INFO);
																					
											if("RECV".equalsIgnoreCase(remitType))
											{
												if("F".equalsIgnoreCase(shareType))
												{
													if("USD".equalsIgnoreCase(shareCurrencyCode))
													{
														calRecvShareAmnt = String.valueOf(Double.parseDouble(share));
															
														calRecvParentAgntShareAmnt = String.valueOf(Double.parseDouble(parentAgencyShare));
													}
													else
													{
														ArrayList getShareCurrAvgRateResult = new ArrayList();
														try
														{
															getShareCurrAvgRateResult = getWtdAvgRate(groupId, processingPartner,recvCurrencyCode); 
															Logger.log("getWtdAvgRate :  " + getShareCurrAvgRateResult.size(), logFileName, logName, null, Logger.INFO);
														}
														catch(Throwable t)
														{
															Logger.log("Error in getShareCurrAvgRateResult ", logFileName, logName, t, Logger.CRITICAL);
														}
														
														if(getShareCurrAvgRateResult != null && getShareCurrAvgRateResult.size() > 0)
														{
															String [] temp23	= (String [])getShareCurrAvgRateResult.get(0);
															usdAgentShareCurrencyRate = (temp23[0] == null) ? ""  :temp23[0];
														}
														
														calRecvShareAmnt = String.valueOf(Double.parseDouble(share) / Double.parseDouble(usdAgentShareCurrencyRate));
															
														calRecvParentAgntShareAmnt = String.valueOf(Double.parseDouble(parentAgencyShare) / Double.parseDouble(usdAgentShareCurrencyRate));
													}
													
													if(!"FXGAIN".equalsIgnoreCase(commissionOn))
													{
														calRecvShareAmntInShareCurncy = String.valueOf((Double.parseDouble(share)));
														
														calRecParntAgtShrAmtInShareCur = String.valueOf(Double.parseDouble(parentAgencyShare));
													}

													Logger.log("Receive ServiceCharge Flat Calculation : \n calRecvShareAmnt : " + calRecvShareAmnt + "\n calRecvShareAmntInShareCurncy : " + calRecvShareAmntInShareCurncy + "\n calRecvParentAgntShareAmnt : " + calRecvParentAgntShareAmnt + "\n calRecParntAgtShrAmtInShareCur : " + calRecParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare , logFileName, logName, null, Logger.INFO);
												} 
												else if("P".equalsIgnoreCase(shareType))
												{
													calRecvShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(share))/100);
													if(!"FXGAIN".equalsIgnoreCase(commissionOn))
													{
														calRecvShareAmntInShareCurncy =  String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(share))/100);
													
														calRecParntAgtShrAmtInShareCur = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(parentAgencyShare))/100);
													}
												
													calRecvParentAgntShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(parentAgencyShare))/100);
											
							
													Logger.log("Receive ServiceCharge Percentage Calculation : \n calRecvShareAmnt : " + calRecvShareAmnt + "\n calRecvShareAmntInShareCurncy : " + calRecvShareAmntInShareCurncy + "\n calRecvParentAgntShareAmnt : " + calRecvParentAgntShareAmnt + "\n calRecParntAgtShrAmtInShareCur : " + calRecParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare, logFileName, logName, null, Logger.INFO);
												}
												calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt));
												
												calGroupShareAmntInShareCurncy = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calRecvShareAmntInShareCurncy));
												
												Logger.log("Alfanow Receive Commission for ServiceCharge : \n calGroupShareAmnt : " + calGroupShareAmnt + "\n calShareAmt : " + calShareAmt + "\n  calRecvShareAmnt :  " + calRecvShareAmnt + "\n  calRecvParentAgntShareAmnt :  " + calRecvParentAgntShareAmnt, logFileName, logName, null, Logger.INFO);
											}
												
											if("SERVICECHARGE".equalsIgnoreCase(commissionOn))
											{
												ArrayList groupRecvTxnList = new ArrayList();
												ArrayList cehckBookedTxn = new ArrayList();
											
												groupRecvTxnList.add(groupId);								//0
												groupRecvTxnList.add(rgtn);									//1
												groupRecvTxnList.add(commissionStructure);					//2
												groupRecvTxnList.add(commissionOn);							//3
												groupRecvTxnList.add(share);								//4
												groupRecvTxnList.add(shareType);							//5
												groupRecvTxnList.add(shareCurrencyCode);					//6
												groupRecvTxnList.add(parentAgencyShare);					//7
												groupRecvTxnList.add(calShareAmt);							//8
												groupRecvTxnList.add(calSuperShareAmt);						//9
												groupRecvTxnList.add(calSendShareAmnt);						//10
												groupRecvTxnList.add(calSendShareAmntInShareCurncy);		//11
												groupRecvTxnList.add(calParentAgntSendShareAmnt);			//12
												groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
												groupRecvTxnList.add(calRecvShareAmnt);						//14
												groupRecvTxnList.add(calRecvShareAmntInShareCurncy);		//15
												groupRecvTxnList.add(calRecvParentAgntShareAmnt);			//16
												groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
												groupRecvTxnList.add(remitType);							//18
												groupRecvTxnList.add(calGroupShareAmnt);					//19
												groupRecvTxnList.add("0");									//20
												groupRecvTxnList.add("0");									//21
												groupRecvTxnList.add(calGroupShareAmntInShareCurncy);		//22
													
												try
												{
													cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
													Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
												}
													
												if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
												{
													String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0",calParentRecvAgntShareAmnt = "0",calParentRecvAgntSendShareAmnt = "0";
													String [] temp4	= (String [])cehckBookedTxn.get(0);
													alfaNowServiceChrgCommission		= (temp4[0] == null) ? ""  :temp4[0];
													alfaNowAddServiceChrgCommission		= (temp4[1] == null) ? ""  :temp4[1];
													alfaNowFxGainCommission				= (temp4[2] == null) ? ""  :temp4[2];
													alfaNowCommissionInShare			= (temp4[3] == null) ? ""  :temp4[3];
													commissionOnSendData				= (temp4[4] == null) ? ""  :temp4[4];
													commissionOnRecvData				= (temp4[7] == null) ? ""  :temp4[7];
													calServiceChrgRecvAmnt				= (temp4[8] == null) ? ""  :temp4[8];
													calServiceChrgRecvShareAmnt			= (temp4[9] == null) ? ""  :temp4[9];
													calParentRecvAgntShareAmnt			= (temp4[11] == null) ? ""  :temp4[11];
													calParentRecvAgntSendShareAmnt		= (temp4[13] == null) ? ""  :temp4[13];
									
													Logger.log("Receive ServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt, logFileName, logName, null, Logger.INFO);
															
													calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));
														
													calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));
														
													calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy)));
													
													calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));
														
													if("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission))
													{
														alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
													}
													else
													{
														alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowServiceChrgCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
													}
															
													alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) - Double.parseDouble(calRecvShareAmntInShareCurncy)));
														
													Logger.log("Receive ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt, logFileName, logName, null, Logger.INFO); 
															
													int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowServiceChrgCommission,alfaNowCommissionInShare,"RECV","SERVICECHARGE");
												}
												else
												{
													int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
												}
											}
											else if("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn))
											{
												ArrayList groupRecvTxnList = new ArrayList();
												ArrayList cehckBookedTxn = new ArrayList();
											
												groupRecvTxnList.add(groupId);								//0
												groupRecvTxnList.add(rgtn);									//1
												groupRecvTxnList.add(commissionStructure);					//2
												groupRecvTxnList.add(commissionOn);							//3
												groupRecvTxnList.add(share);								//4
												groupRecvTxnList.add(shareType);							//5
												groupRecvTxnList.add(shareCurrencyCode);					//6
												groupRecvTxnList.add(parentAgencyShare);					//7
												groupRecvTxnList.add(calShareAmt);							//8
												groupRecvTxnList.add(calSuperShareAmt);						//9
												groupRecvTxnList.add(calSendShareAmnt);						//10
												groupRecvTxnList.add(calSendShareAmntInShareCurncy);		//11
												groupRecvTxnList.add(calParentAgntSendShareAmnt);			//12
												groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
												groupRecvTxnList.add(calRecvShareAmnt);						//14
												groupRecvTxnList.add(calRecvShareAmntInShareCurncy);		//15
												groupRecvTxnList.add(calRecvParentAgntShareAmnt);			//16
												groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
												groupRecvTxnList.add(remitType);							//18
												groupRecvTxnList.add("0");									//19
												groupRecvTxnList.add(calGroupShareAmnt);					//20
												groupRecvTxnList.add("0");									//21
												groupRecvTxnList.add(calGroupShareAmntInShareCurncy);		//20
													
												try
												{
													cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
													Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
												}
													
												if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
												{
													String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0";
													String [] temp4	= (String [])cehckBookedTxn.get(0);
													alfaNowServiceChrgCommission		= (temp4[0] == null) ? ""  :temp4[0];
													alfaNowAddServiceChrgCommission		= (temp4[1] == null) ? ""  :temp4[1];
													alfaNowFxGainCommission				= (temp4[2] == null) ? ""  :temp4[2];
													alfaNowCommissionInShare			= (temp4[3] == null) ? ""  :temp4[3];
													commissionOnSendData				= (temp4[4] == null) ? ""  :temp4[4];
													commissionOnRecvData				= (temp4[7] == null) ? ""  :temp4[7];
													calServiceChrgRecvAmnt				= (temp4[8] == null) ? ""  :temp4[8];
													calServiceChrgRecvShareAmnt			= (temp4[9] == null) ? ""  :temp4[9];
													calParentRecvAgntShareAmnt			= (temp4[11] == null) ? ""  :temp4[11];
													calParentRecvAgntSendShareAmnt		= (temp4[13] == null) ? ""  :temp4[13];
													
													Logger.log("Receive AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt, logFileName, logName, null, Logger.INFO);
														
													calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));
													
													calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));
														
													calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy)));
													
													calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));
													
													if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
													{
														alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
													}
													else
													{
														alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
													}
													
													alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) - Double.parseDouble(calRecvShareAmntInShareCurncy)));
													
													Logger.log("Receive AdditionalServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt, logFileName, logName, null, Logger.INFO); 
														
													int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"RECV","ADDTIONALSERVICECHARGE");
												}
												else
												{
													int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
												}
											}
											else if("FXGAIN".equalsIgnoreCase(commissionOn))
											{
												ArrayList groupRecvTxnList = new ArrayList();
												ArrayList cehckBookedTxn = new ArrayList();

												groupRecvTxnList.add(groupId);                                //0
												groupRecvTxnList.add(rgtn);                                    //1
												groupRecvTxnList.add(commissionStructure);                    //2
												groupRecvTxnList.add(commissionOn);                            //3
												groupRecvTxnList.add(share);                                //4
												groupRecvTxnList.add(shareType);                            //5
												groupRecvTxnList.add(shareCurrencyCode);                    //6
												groupRecvTxnList.add(parentAgencyShare);                    //7
												groupRecvTxnList.add(calShareAmt);                            //8
												groupRecvTxnList.add(calSuperShareAmt);                        //9
												groupRecvTxnList.add(calSendShareAmnt);                        //10
												groupRecvTxnList.add(calSendShareAmntInShareCurncy);        //11
												groupRecvTxnList.add(calParentAgntSendShareAmnt);            //12
												groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);        //13
												groupRecvTxnList.add(calRecvShareAmnt);                        //14
												groupRecvTxnList.add(calRecvShareAmntInShareCurncy);        //15
												groupRecvTxnList.add(calRecvParentAgntShareAmnt);            //16
												groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);        //17
												groupRecvTxnList.add(remitType);                            //18
												groupRecvTxnList.add("0");                                    //19
												groupRecvTxnList.add("0");                                    //20
												groupRecvTxnList.add(calGroupShareAmnt);                    //21
												groupRecvTxnList.add(calGroupShareAmntInShareCurncy);        //20

												try
												{
													cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
													Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
												}

												if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
												{
													String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0";
													String [] temp4    = (String [])cehckBookedTxn.get(0);
													alfaNowServiceChrgCommission        = (temp4[0] == null) ? ""  :temp4[0];
													alfaNowAddServiceChrgCommission        = (temp4[1] == null) ? ""  :temp4[1];
													alfaNowFxGainCommission                = (temp4[2] == null) ? ""  :temp4[2];
													alfaNowCommissionInShare            = (temp4[3] == null) ? ""  :temp4[3];
													commissionOnSendData                = (temp4[4] == null) ? ""  :temp4[4];
													commissionOnRecvData                = (temp4[7] == null) ? ""  :temp4[7];
													calServiceChrgRecvAmnt                = (temp4[8] == null) ? ""  :temp4[8];
													calServiceChrgRecvShareAmnt            = (temp4[9] == null) ? ""  :temp4[9];
													calParentRecvAgntShareAmnt            = (temp4[11] == null) ? ""  :temp4[11];
													calParentRecvAgntSendShareAmnt        = (temp4[13] == null) ? ""  :temp4[13];

													Logger.log("Receive FxGain existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt, logFileName, logName, null, Logger.INFO);

													calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));

													calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));

													calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy))); 

													calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

													if("0.00000".equalsIgnoreCase(alfaNowFxGainCommission))
													{
														alfaNowFxGainCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
													}
													else
													{
														alfaNowFxGainCommission = String.valueOf((Double.parseDouble(alfaNowFxGainCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
													}

													Logger.log("Receive FxGain existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt, logFileName, logName, null, Logger.INFO); 
													
													int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowFxGainCommission,alfaNowCommissionInShare,"RECV","FXGAIN");
												}
												else
												{
													int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
												}
											}
											else if("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn))
											{
												ArrayList groupRecvTxnList = new ArrayList();
												ArrayList cehckBookedTxn = new ArrayList();
											
												groupRecvTxnList.add(groupId);								//0
												groupRecvTxnList.add(rgtn);									//1
												groupRecvTxnList.add(commissionStructure);					//2
												groupRecvTxnList.add(commissionOn);							//3
												groupRecvTxnList.add(share);								//4
												groupRecvTxnList.add(shareType);							//5
												groupRecvTxnList.add(shareCurrencyCode);					//6
												groupRecvTxnList.add(parentAgencyShare);					//7
												groupRecvTxnList.add(calShareAmt);							//8
												groupRecvTxnList.add(calSuperShareAmt);						//9
												groupRecvTxnList.add(calSendShareAmnt);						//10
												groupRecvTxnList.add(calSendShareAmntInShareCurncy);		//11
												groupRecvTxnList.add(calParentAgntSendShareAmnt);			//12
												groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
												groupRecvTxnList.add(calRecvShareAmnt);						//14
												groupRecvTxnList.add(calRecvShareAmntInShareCurncy);		//15
												groupRecvTxnList.add(calRecvParentAgntShareAmnt);			//16
												groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
												groupRecvTxnList.add(remitType);							//18
												groupRecvTxnList.add("0");									//19
												groupRecvTxnList.add(calGroupShareAmnt);					//20
												groupRecvTxnList.add("0");									//21
												groupRecvTxnList.add(calGroupShareAmntInShareCurncy);		//20
													
												try
												{
													cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
													Logger.log("PRINCIPALAMOUNT RECV-SpecificAgency getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
												}
												catch(Throwable t)
												{
													Logger.log("Error in getPurpose PRINCIPALAMOUNT RECV-SpecificAgency ", logFileName, logName, t, Logger.CRITICAL);
												}
													
												if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
												{
													String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0";
													String [] temp4	= (String [])cehckBookedTxn.get(0);
													alfaNowServiceChrgCommission		= (temp4[0] == null) ? ""  :temp4[0];
													alfaNowAddServiceChrgCommission		= (temp4[1] == null) ? ""  :temp4[1];
													alfaNowFxGainCommission				= (temp4[2] == null) ? ""  :temp4[2];
													alfaNowCommissionInShare			= (temp4[3] == null) ? ""  :temp4[3];
													commissionOnSendData				= (temp4[4] == null) ? ""  :temp4[4];
													commissionOnRecvData				= (temp4[7] == null) ? ""  :temp4[7];
													calServiceChrgRecvAmnt				= (temp4[8] == null) ? ""  :temp4[8];
													calServiceChrgRecvShareAmnt			= (temp4[9] == null) ? ""  :temp4[9];
													calParentRecvAgntShareAmnt			= (temp4[11] == null) ? ""  :temp4[11];
													calParentRecvAgntSendShareAmnt		= (temp4[13] == null) ? ""  :temp4[13];
													
													Logger.log("Receive PRINCIPALAMOUNT RECV-SpecificAgency existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt, logFileName, logName, null, Logger.INFO);
														
													calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));
													
													calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));
														
													calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy)));
													
													calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));
													
													if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
													{
														alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
													}
													else
													{
														alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
													}
													
													alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) - Double.parseDouble(calRecvShareAmntInShareCurncy)));
													
													Logger.log("Receive PRINCIPALAMOUNT RECV-SpecificAgency existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt, logFileName, logName, null, Logger.INFO); 
														
													int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"RECV","PRINCIPALAMOUNT");
												}
												else
												{
													int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
												}
											}
										}
									}
									catch(Throwable t)
									{
										Logger.log("Error in getPurpose PRINCIPALAMOUNT RECV-SpecificAgency ", logFileName, logName, t, Logger.CRITICAL);
									}
								}
							}
							else
							{
								// For All AGENCYID and Specific CountryCurrency
								ArrayList getRecvCountryCurrencySpecificResult = new ArrayList();
								try
								{
									getRecvCountryCurrencySpecificResult = getTxnCommissionConfigForRecv(configReqData,(String)commissionTypeData.get(y),"SpecificCountryCurrency");
									Logger.log("\n 650 getRecvCountryCurrencySpecificResult :  " + getRecvCountryCurrencySpecificResult.size() + "\n totalAmount : " + totalAmount , logFileName, logName, null, Logger.INFO);
								}
								catch(Throwable t)
								{
									Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
								}
							
								if(getRecvCountryCurrencySpecificResult != null && getRecvCountryCurrencySpecificResult.size() > 0)
								{
									for(int l=0;l<getRecvCountryCurrencySpecificResult.size();l++)
									{
										String [] temp6		= (String [])getRecvCountryCurrencySpecificResult.get(l);
										
										commissionStructure	= (temp6[0]  == null) ? ""  :temp6[0];
										commissionOn		= (temp6[1]  == null) ? ""  :temp6[1];		
										rangeFrom			= (temp6[2]  == null) ? ""  :temp6[2];			
										rangeTo				= (temp6[3]  == null) ? ""  :temp6[3];	
										effectiveDate		= (temp6[5]  == null) ? ""  :temp6[5];		
										share				= (temp6[6]  == null) ? ""  :temp6[6];			
										shareType			= (temp6[7]  == null) ? ""  :temp6[7];			
										parentAgencyShare	= (temp6[8]  == null) ? ""  :temp6[8];	
										shareCurrencyCode	= (temp6[9]  == null) ? ""  :temp6[9];
										
										Logger.log("Recv Section commissionStructure :  " + commissionStructure + "\n commissionOn : " + commissionOn + "\n rangeFrom : " + rangeFrom + "\n rangeTo : " + rangeTo + "\n remitType : " + remitType + "\n effectiveDate : " + effectiveDate + "\n share : " + share + "\n shareType : " + shareType + "\n parentAgencyShare : " + parentAgencyShare + "\n shareCurrencyCode : " + shareCurrencyCode, logFileName, logName, null, Logger.INFO);
									
										try
										{
											getRecvCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV");
											Logger.log("getRecvShareCurrencyResult :  " + getRecvCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
										}
									
										try
										{
											if("".equalsIgnoreCase(shareCurrencyCode))
											{
												shareCurrencyCode = sendCurrencyCode;
											}
											getRecvShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode, "RECV");
											Logger.log("getRecvShareCurrencyResult :  " + getRecvShareCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
										}
										catch(Throwable t)
										{
											Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
										}
												
										if(getRecvShareCurrencyResult != null && getRecvShareCurrencyResult.size() > 0)
										{
											String [] temp2	= (String [])getRecvShareCurrencyResult.get(0);
											usdShareCurrencyRate = (temp2[0] == null) ? ""  :temp2[0];
										}
											
										try
										{
											if(getRecvCurrencyResult != null && getRecvCurrencyResult.size() > 0)
											{
												String [] temp3	= (String [])getRecvCurrencyResult.get(0);
												usdCurrencyRate = (temp3[0] == null) ? ""  :temp3[0];
												
												Logger.log("Receive ServiceCharge Currency Rate :  \n Share Currency Rate : " + usdShareCurrencyRate + "\n Send Currency Rate : " + usdCurrencyRate, logFileName, logName, null, Logger.INFO);
												
												if("FXGAIN".equalsIgnoreCase((String)commissionTypeData.get(y)))
												{
													double sendAmountInUsd = Double.parseDouble(enteredAmount) * Double.parseDouble(usdCurrencyRate);
													String wtdAvgRate = "";
													
													ArrayList getWtdAvgRateResult = new ArrayList();
													try
													{
														getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,recvCurrencyCode); 
														Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(), logFileName, logName, null, Logger.INFO);
													}
													catch(Throwable t)
													{
														Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t, Logger.CRITICAL);
													}
													
													if(getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0)
													{
														String [] temp21	= (String [])getWtdAvgRateResult.get(0);
														wtdAvgRate = (temp21[0] == null) ? ""  :temp21[0];
													}
													
													double alfaNowPayingInUsd = Double.parseDouble(recvAmount) / Double.parseDouble(wtdAvgRate);
													fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
													amountToChargedOn = String.valueOf(fxGainCharges);
													
													Logger.log("Send Section : sendAmountInUsd Charges :  " + sendAmountInUsd + "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd, logFileName, logName, null, Logger.INFO);
													Logger.log("Send Section : FxGain Charges :  " + fxGainCharges + "\n amountToChargedOn : " + amountToChargedOn, logFileName, logName, null, Logger.INFO);
													
													//Calculated Service Chrg in Equ USD
													calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
													
													calSuperShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
												}
												else
												{
													//Calculated Service Chrg in Equ USD
													calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
													
													calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
												}
													
												Logger.log("Receive ServiceCharge Amount : ServiceCharge Amount :  " + amountToChargedOn + "\n ServiceCharge charge in USD : " + calShareAmt + "\n calSuperShareAmt : " + calSuperShareAmt + "\n recvCurrencyCode ; " + recvCurrencyCode, logFileName, logName, null, Logger.INFO);
																							
												if("RECV".equalsIgnoreCase(remitType))
												{
													if("F".equalsIgnoreCase(shareType))
													{
														if("USD".equalsIgnoreCase(shareCurrencyCode))
														{
															calRecvShareAmnt = String.valueOf(Double.parseDouble(share));
																
															calRecvParentAgntShareAmnt = String.valueOf(Double.parseDouble(parentAgencyShare));
														}
														else
														{
															ArrayList getShareCurrAvgRateResult = new ArrayList();
															try
															{
																getShareCurrAvgRateResult = getWtdAvgRate(groupId, processingPartner,recvCurrencyCode); 
																Logger.log("getWtdAvgRate :  " + getShareCurrAvgRateResult.size(), logFileName, logName, null, Logger.INFO);
															}
															catch(Throwable t)
															{
																Logger.log("Error in getShareCurrAvgRateResult ", logFileName, logName, t, Logger.CRITICAL);
															}
															
															if(getShareCurrAvgRateResult != null && getShareCurrAvgRateResult.size() > 0)
															{
																String [] temp23	= (String [])getShareCurrAvgRateResult.get(0);
																usdAgentShareCurrencyRate = (temp23[0] == null) ? ""  :temp23[0];
															}
															
															calRecvShareAmnt = String.valueOf(Double.parseDouble(share) / Double.parseDouble(usdAgentShareCurrencyRate));
																
															calRecvParentAgntShareAmnt = String.valueOf(Double.parseDouble(parentAgencyShare) / Double.parseDouble(usdAgentShareCurrencyRate));
														}
														
														if(!"FXGAIN".equalsIgnoreCase(commissionOn))
														{
															calRecvShareAmntInShareCurncy = String.valueOf((Double.parseDouble(share)));
															
															calRecParntAgtShrAmtInShareCur = String.valueOf(Double.parseDouble(parentAgencyShare));
														}
			
														Logger.log("Receive ServiceCharge Flat Calculation : \n calRecvShareAmnt : " + calRecvShareAmnt + "\n calRecvShareAmntInShareCurncy : " + calRecvShareAmntInShareCurncy + "\n calRecvParentAgntShareAmnt : " + calRecvParentAgntShareAmnt + "\n calRecParntAgtShrAmtInShareCur : " + calRecParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare , logFileName, logName, null, Logger.INFO);
													} 
													else if("P".equalsIgnoreCase(shareType))
													{
														calRecvShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(share))/100);
														if(!"FXGAIN".equalsIgnoreCase(commissionOn))
														{
															calRecvShareAmntInShareCurncy =  String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(share))/100);
													
															calRecParntAgtShrAmtInShareCur = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(parentAgencyShare))/100);
														}
													
														calRecvParentAgntShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(parentAgencyShare))/100);

														Logger.log("Receive ServiceCharge Percentage Calculation : \n calRecvShareAmnt : " + calRecvShareAmnt + "\n calRecvShareAmntInShareCurncy : " + calRecvShareAmntInShareCurncy + "\n calRecvParentAgntShareAmnt : " + calRecvParentAgntShareAmnt + "\n calRecParntAgtShrAmtInShareCur : " + calRecParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare, logFileName, logName, null, Logger.INFO);
													}
													calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt));
													
													calGroupShareAmntInShareCurncy = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calRecvShareAmntInShareCurncy));
												
													Logger.log("Alfanow Receive Commission for ServiceCharge : \n calGroupShareAmnt : " + calGroupShareAmnt + "\n calShareAmt : " + calShareAmt + "\n  calRecvShareAmnt :  " + calRecvShareAmnt + "\n  calRecvParentAgntShareAmnt :  " + calRecvParentAgntShareAmnt, logFileName, logName, null, Logger.INFO);
												}
													
												if("SERVICECHARGE".equalsIgnoreCase(commissionOn))
												{
													ArrayList groupRecvTxnList = new ArrayList();
													ArrayList cehckBookedTxn = new ArrayList();
												
													groupRecvTxnList.add(groupId);								//0
													groupRecvTxnList.add(rgtn);									//1
													groupRecvTxnList.add(commissionStructure);					//2
													groupRecvTxnList.add(commissionOn);							//3
													groupRecvTxnList.add(share);								//4
													groupRecvTxnList.add(shareType);							//5
													groupRecvTxnList.add(shareCurrencyCode);					//6
													groupRecvTxnList.add(parentAgencyShare);					//7
													groupRecvTxnList.add(calShareAmt);							//8
													groupRecvTxnList.add(calSuperShareAmt);						//9
													groupRecvTxnList.add(calSendShareAmnt);						//10
													groupRecvTxnList.add(calSendShareAmntInShareCurncy);		//11
													groupRecvTxnList.add(calParentAgntSendShareAmnt);			//12
													groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
													groupRecvTxnList.add(calRecvShareAmnt);						//14
													groupRecvTxnList.add(calRecvShareAmntInShareCurncy);		//15
													groupRecvTxnList.add(calRecvParentAgntShareAmnt);			//16
													groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
													groupRecvTxnList.add(remitType);							//18
													groupRecvTxnList.add(calGroupShareAmnt);					//19
													groupRecvTxnList.add("0");									//20
													groupRecvTxnList.add("0");									//21
													groupRecvTxnList.add(calGroupShareAmntInShareCurncy);		//22
													
													try
													{
														cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
														Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
													}
													catch(Throwable t)
													{
														Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
													}
														
													if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
													{
														String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0",calParentRecvAgntShareAmnt = "0",calParentRecvAgntSendShareAmnt = "0";
														String [] temp4	= (String [])cehckBookedTxn.get(0);
														alfaNowServiceChrgCommission		= (temp4[0] == null) ? ""  :temp4[0];
														alfaNowAddServiceChrgCommission		= (temp4[1] == null) ? ""  :temp4[1];
														alfaNowFxGainCommission				= (temp4[2] == null) ? ""  :temp4[2];
														alfaNowCommissionInShare			= (temp4[3] == null) ? ""  :temp4[3];
														commissionOnSendData				= (temp4[4] == null) ? ""  :temp4[4];
														commissionOnRecvData				= (temp4[7] == null) ? ""  :temp4[7];
														calServiceChrgRecvAmnt				= (temp4[8] == null) ? ""  :temp4[8];
														calServiceChrgRecvShareAmnt			= (temp4[9] == null) ? ""  :temp4[9];
														calParentRecvAgntShareAmnt			= (temp4[11] == null) ? ""  :temp4[11];
														calParentRecvAgntSendShareAmnt		= (temp4[13] == null) ? ""  :temp4[13];
								
														Logger.log("Receive ServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt, logFileName, logName, null, Logger.INFO);
														
														calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));
															
														calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));
															
														calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy)));
														
														calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));
															
														if("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission))
														{
															alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
														}
														else
														{
															alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowServiceChrgCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
														}
																
														alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) - Double.parseDouble(calRecvShareAmntInShareCurncy)));
														
														Logger.log("Receive ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt, logFileName, logName, null, Logger.INFO); 
														
														int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowServiceChrgCommission,alfaNowCommissionInShare,"RECV","SERVICECHARGE");
													}
													else
													{
														int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
													}
												}
												else if("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn))
												{
													ArrayList groupRecvTxnList = new ArrayList();
													ArrayList cehckBookedTxn = new ArrayList();
												
													groupRecvTxnList.add(groupId);								//0
													groupRecvTxnList.add(rgtn);									//1
													groupRecvTxnList.add(commissionStructure);					//2
													groupRecvTxnList.add(commissionOn);							//3
													groupRecvTxnList.add(share);								//4
													groupRecvTxnList.add(shareType);							//5
													groupRecvTxnList.add(shareCurrencyCode);					//6
													groupRecvTxnList.add(parentAgencyShare);					//7
													groupRecvTxnList.add(calShareAmt);							//8
													groupRecvTxnList.add(calSuperShareAmt);						//9
													groupRecvTxnList.add(calSendShareAmnt);						//10
													groupRecvTxnList.add(calSendShareAmntInShareCurncy);		//11
													groupRecvTxnList.add(calParentAgntSendShareAmnt);			//12
													groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
													groupRecvTxnList.add(calRecvShareAmnt);						//14
													groupRecvTxnList.add(calRecvShareAmntInShareCurncy);		//15
													groupRecvTxnList.add(calRecvParentAgntShareAmnt);			//16
													groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
													groupRecvTxnList.add(remitType);							//18
													groupRecvTxnList.add("0");									//19
													groupRecvTxnList.add(calGroupShareAmnt);					//20
													groupRecvTxnList.add("0");									//21
													groupRecvTxnList.add(calGroupShareAmntInShareCurncy);		//20
												
													try
													{
														cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
														Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
													}
													catch(Throwable t)
													{
														Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
													}
														
													if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
													{
														String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0";
														String [] temp4	= (String [])cehckBookedTxn.get(0);
														alfaNowServiceChrgCommission		= (temp4[0] == null) ? ""  :temp4[0];
														alfaNowAddServiceChrgCommission		= (temp4[1] == null) ? ""  :temp4[1];
														alfaNowFxGainCommission				= (temp4[2] == null) ? ""  :temp4[2];
														alfaNowCommissionInShare			= (temp4[3] == null) ? ""  :temp4[3];
														commissionOnSendData				= (temp4[4] == null) ? ""  :temp4[4];
														commissionOnRecvData				= (temp4[7] == null) ? ""  :temp4[7];
														calServiceChrgRecvAmnt				= (temp4[8] == null) ? ""  :temp4[8];
														calServiceChrgRecvShareAmnt			= (temp4[9] == null) ? ""  :temp4[9];
														calParentRecvAgntShareAmnt			= (temp4[11] == null) ? ""  :temp4[11];
														calParentRecvAgntSendShareAmnt		= (temp4[13] == null) ? ""  :temp4[13];
															
														Logger.log("Receive AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt, logFileName, logName, null, Logger.INFO);
															
														calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));
															
														calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));
															
														calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy)));
														
														calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));
														
														if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
														{
															alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
														}
														else
														{
															alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
														}
														
														alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) - Double.parseDouble(calRecvShareAmntInShareCurncy)));
														
														Logger.log("Receive AdditionalServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt, logFileName, logName, null, Logger.INFO); 
															
														int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"RECV","ADDTIONALSERVICECHARGE");
													}
													else
													{
														int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
													}
												}
												else if("FXGAIN".equalsIgnoreCase(commissionOn))
												{
													ArrayList groupRecvTxnList = new ArrayList();
													ArrayList cehckBookedTxn = new ArrayList();

													groupRecvTxnList.add(groupId);                                //0
													groupRecvTxnList.add(rgtn);                                    //1
													groupRecvTxnList.add(commissionStructure);                    //2
													groupRecvTxnList.add(commissionOn);                            //3
													groupRecvTxnList.add(share);                                //4
													groupRecvTxnList.add(shareType);                            //5
													groupRecvTxnList.add(shareCurrencyCode);                    //6
													groupRecvTxnList.add(parentAgencyShare);                    //7
													groupRecvTxnList.add(calShareAmt);                            //8
													groupRecvTxnList.add(calSuperShareAmt);                        //9
													groupRecvTxnList.add(calSendShareAmnt);                        //10
													groupRecvTxnList.add(calSendShareAmntInShareCurncy);        //11
													groupRecvTxnList.add(calParentAgntSendShareAmnt);            //12
													groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);        //13
													groupRecvTxnList.add(calRecvShareAmnt);                        //14
													groupRecvTxnList.add(calRecvShareAmntInShareCurncy);        //15
													groupRecvTxnList.add(calRecvParentAgntShareAmnt);            //16
													groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);        //17
													groupRecvTxnList.add(remitType);                            //18
													groupRecvTxnList.add("0");                                    //19
													groupRecvTxnList.add("0");                                    //20
													groupRecvTxnList.add(calGroupShareAmnt);                    //21
													groupRecvTxnList.add(calGroupShareAmntInShareCurncy);        //20

													try
													{
														cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
														Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
													}
													catch(Throwable t)
													{
														Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
													}

													if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
													{
														String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0";
														String [] temp4    = (String [])cehckBookedTxn.get(0);
														alfaNowServiceChrgCommission        = (temp4[0] == null) ? ""  :temp4[0];
														alfaNowAddServiceChrgCommission        = (temp4[1] == null) ? ""  :temp4[1];
														alfaNowFxGainCommission                = (temp4[2] == null) ? ""  :temp4[2];
														alfaNowCommissionInShare            = (temp4[3] == null) ? ""  :temp4[3];
														commissionOnSendData                = (temp4[4] == null) ? ""  :temp4[4];
														commissionOnRecvData                = (temp4[7] == null) ? ""  :temp4[7];
														calServiceChrgRecvAmnt                = (temp4[8] == null) ? ""  :temp4[8];
														calServiceChrgRecvShareAmnt            = (temp4[9] == null) ? ""  :temp4[9];
														calParentRecvAgntShareAmnt            = (temp4[11] == null) ? ""  :temp4[11];
														calParentRecvAgntSendShareAmnt        = (temp4[13] == null) ? ""  :temp4[13];

														Logger.log("Receive FxGain existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt, logFileName, logName, null, Logger.INFO);

														calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));

														calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));

														calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy))); 

														calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

														if("0.00000".equalsIgnoreCase(alfaNowFxGainCommission))
														{
															alfaNowFxGainCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
														}
														else
														{
															alfaNowFxGainCommission = String.valueOf((Double.parseDouble(alfaNowFxGainCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
														}

														Logger.log("Receive FxGain existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt, logFileName, logName, null, Logger.INFO); 
														
														int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowFxGainCommission,alfaNowCommissionInShare,"RECV","FXGAIN");
													}
													else
													{
														int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
													}
												}else if("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn))
												{
													ArrayList groupRecvTxnList = new ArrayList();
													ArrayList cehckBookedTxn = new ArrayList();
												
													groupRecvTxnList.add(groupId);								//0
													groupRecvTxnList.add(rgtn);									//1
													groupRecvTxnList.add(commissionStructure);					//2
													groupRecvTxnList.add(commissionOn);							//3
													groupRecvTxnList.add(share);								//4
													groupRecvTxnList.add(shareType);							//5
													groupRecvTxnList.add(shareCurrencyCode);					//6
													groupRecvTxnList.add(parentAgencyShare);					//7
													groupRecvTxnList.add(calShareAmt);							//8
													groupRecvTxnList.add(calSuperShareAmt);						//9
													groupRecvTxnList.add(calSendShareAmnt);						//10
													groupRecvTxnList.add(calSendShareAmntInShareCurncy);		//11
													groupRecvTxnList.add(calParentAgntSendShareAmnt);			//12
													groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
													groupRecvTxnList.add(calRecvShareAmnt);						//14
													groupRecvTxnList.add(calRecvShareAmntInShareCurncy);		//15
													groupRecvTxnList.add(calRecvParentAgntShareAmnt);			//16
													groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
													groupRecvTxnList.add(remitType);							//18
													groupRecvTxnList.add("0");									//19
													groupRecvTxnList.add(calGroupShareAmnt);					//20
													groupRecvTxnList.add("0");									//21
													groupRecvTxnList.add(calGroupShareAmntInShareCurncy);		//20
												
													try
													{
														cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
														Logger.log("PRINCIPALAMOUNT RECV-SpecificCountryCurrency getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
													}
													catch(Throwable t)
													{
														Logger.log("Error in getPurpose PRINCIPALAMOUNT RECV-SpecificCountryCurrency ", logFileName, logName, t, Logger.CRITICAL);
													}
														
													if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
													{
														String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0";
														String [] temp4	= (String [])cehckBookedTxn.get(0);
														alfaNowServiceChrgCommission		= (temp4[0] == null) ? ""  :temp4[0];
														alfaNowAddServiceChrgCommission		= (temp4[1] == null) ? ""  :temp4[1];
														alfaNowFxGainCommission				= (temp4[2] == null) ? ""  :temp4[2];
														alfaNowCommissionInShare			= (temp4[3] == null) ? ""  :temp4[3];
														commissionOnSendData				= (temp4[4] == null) ? ""  :temp4[4];
														commissionOnRecvData				= (temp4[7] == null) ? ""  :temp4[7];
														calServiceChrgRecvAmnt				= (temp4[8] == null) ? ""  :temp4[8];
														calServiceChrgRecvShareAmnt			= (temp4[9] == null) ? ""  :temp4[9];
														calParentRecvAgntShareAmnt			= (temp4[11] == null) ? ""  :temp4[11];
														calParentRecvAgntSendShareAmnt		= (temp4[13] == null) ? ""  :temp4[13];
															
														Logger.log("Receive PRINCIPALAMOUNT RECV-SpecificCountryCurrency existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt, logFileName, logName, null, Logger.INFO);
															
														calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));
															
														calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));
															
														calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy)));
														
														calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));
														
														if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
														{
															alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
														}
														else
														{
															alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
														}
														
														alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) - Double.parseDouble(calRecvShareAmntInShareCurncy)));
														
														Logger.log("Receive PRINCIPALAMOUNT RECV-SpecificCountryCurrency existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt, logFileName, logName, null, Logger.INFO); 
															
														int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"RECV","PRINCIPALAMOUNT");
													}
													else
													{
														int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
													}
												}
											}
										}
										catch(Throwable t)
										{
											Logger.log("Error in getPurpose PRINCIPALAMOUNT RECV-SpecificCountryCurrency ", logFileName, logName, t, Logger.CRITICAL);
										}
									}
								}
								else
								{
									// For All AGENCYID and All CountryCurrency
									ArrayList getRecvAllResult = new ArrayList();
									try
									{
										getRecvAllResult = getTxnCommissionConfigForRecv(configReqData,(String)commissionTypeData.get(y),"All");
										Logger.log("\n 650 getRecvAllResult :  " + getRecvAllResult.size() + "\n totalAmount : " + totalAmount , logFileName, logName, null, Logger.INFO);
									}
									catch(Throwable t)
									{
										Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
									}
									
									if(getRecvAllResult != null && getRecvAllResult.size() > 0)
									{
										for(int l=0;l<getRecvAllResult.size();l++)
										{
											String [] temp6		= (String [])getRecvAllResult.get(l);
											
											commissionStructure	= (temp6[0]  == null) ? ""  :temp6[0];
											commissionOn		= (temp6[1]  == null) ? ""  :temp6[1];		
											rangeFrom			= (temp6[2]  == null) ? ""  :temp6[2];			
											rangeTo				= (temp6[3]  == null) ? ""  :temp6[3];	
											effectiveDate		= (temp6[5]  == null) ? ""  :temp6[5];		
											share				= (temp6[6]  == null) ? ""  :temp6[6];			
											shareType			= (temp6[7]  == null) ? ""  :temp6[7];			
											parentAgencyShare	= (temp6[8]  == null) ? ""  :temp6[8];	
											shareCurrencyCode	= (temp6[9]  == null) ? ""  :temp6[9];
											
											Logger.log("Recv Section commissionStructure :  " + commissionStructure + "\n commissionOn : " + commissionOn + "\n rangeFrom : " + rangeFrom + "\n rangeTo : " + rangeTo + "\n remitType : " + remitType + "\n effectiveDate : " + effectiveDate + "\n share : " + share + "\n shareType : " + shareType + "\n parentAgencyShare : " + parentAgencyShare + "\n shareCurrencyCode : " + shareCurrencyCode, logFileName, logName, null, Logger.INFO);
									
											try
											{
												getRecvCurrencyResult = getShareCurrencyRate(groupId, sendCurrencyCode, "RECV");
												Logger.log("getRecvShareCurrencyResult :  " + getRecvCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
											}
											
											try
											{
												if("".equalsIgnoreCase(shareCurrencyCode))
												{
													shareCurrencyCode = sendCurrencyCode;
												}
												getRecvShareCurrencyResult = getShareCurrencyRate(groupId, shareCurrencyCode, "RECV");
												Logger.log("getRecvShareCurrencyResult :  " + getRecvShareCurrencyResult.size(), logFileName, logName, null, Logger.INFO);
											}
											catch(Throwable t)
											{
												Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
											}
													
											if(getRecvShareCurrencyResult != null && getRecvShareCurrencyResult.size() > 0)
											{
												String [] temp2	= (String [])getRecvShareCurrencyResult.get(0);
												usdShareCurrencyRate = (temp2[0] == null) ? ""  :temp2[0];
											}
											
											try
											{
												if(getRecvCurrencyResult != null && getRecvCurrencyResult.size() > 0)
												{
													String [] temp3	= (String [])getRecvCurrencyResult.get(0);
													usdCurrencyRate = (temp3[0] == null) ? ""  :temp3[0];
													
													Logger.log("Receive ServiceCharge Currency Rate :  \n Share Currency Rate : " + usdShareCurrencyRate + "\n Send Currency Rate : " + usdCurrencyRate, logFileName, logName, null, Logger.INFO);
													
													if("FXGAIN".equalsIgnoreCase((String)commissionTypeData.get(y)))
													{
														double sendAmountInUsd = Double.parseDouble(enteredAmount) * Double.parseDouble(usdCurrencyRate);
														String wtdAvgRate = "";
														
														ArrayList getWtdAvgRateResult = new ArrayList();
														try
														{
															getWtdAvgRateResult = getWtdAvgRate(groupId, processingPartner,recvCurrencyCode); 
															Logger.log("getWtdAvgRate :  " + getWtdAvgRateResult.size(), logFileName, logName, null, Logger.INFO);
														}
														catch(Throwable t)
														{
															Logger.log("Error in getWtdAvgRateResult ", logFileName, logName, t, Logger.CRITICAL);
														}
														
														if(getWtdAvgRateResult != null && getWtdAvgRateResult.size() > 0)
														{
															String [] temp21	= (String [])getWtdAvgRateResult.get(0);
															wtdAvgRate = (temp21[0] == null) ? ""  :temp21[0];
														}
														
														double alfaNowPayingInUsd = Double.parseDouble(recvAmount) / Double.parseDouble(wtdAvgRate);
														fxGainCharges = sendAmountInUsd - alfaNowPayingInUsd;
														amountToChargedOn = String.valueOf(fxGainCharges);
														
														Logger.log("Send Section : sendAmountInUsd Charges :  " + sendAmountInUsd + "\n alfaNowPayingInUsd : " + alfaNowPayingInUsd, logFileName, logName, null, Logger.INFO);
														Logger.log("Send Section : FxGain Charges :  " + fxGainCharges + "\n amountToChargedOn : " + amountToChargedOn, logFileName, logName, null, Logger.INFO);
														
														//Calculated Service Chrg in Equ USD
														calShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
														
														calSuperShareAmt = String.valueOf(Double.parseDouble(amountToChargedOn));
													}
													else
													{
														//Calculated Service Chrg in Equ USD
														calShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
														
														calSuperShareAmt = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(usdCurrencyRate)));
													}
														
													Logger.log("Receive ServiceCharge Amount : ServiceCharge Amount :  " + amountToChargedOn + "\n ServiceCharge charge in USD : " + calShareAmt + "\n calSuperShareAmt : " + calSuperShareAmt + "\n recvCurrencyCode ; " + recvCurrencyCode, logFileName, logName, null, Logger.INFO);
																								
													if("RECV".equalsIgnoreCase(remitType))
													{
														if("F".equalsIgnoreCase(shareType))
														{
															if("USD".equalsIgnoreCase(shareCurrencyCode))
															{
																calRecvShareAmnt = String.valueOf(Double.parseDouble(share));
																	
																calRecvParentAgntShareAmnt = String.valueOf(Double.parseDouble(parentAgencyShare));
															}
															else
															{
																ArrayList getShareCurrAvgRateResult = new ArrayList();
																try
																{
																	getShareCurrAvgRateResult = getWtdAvgRate(groupId, processingPartner,recvCurrencyCode); 
																	Logger.log("getWtdAvgRate :  " + getShareCurrAvgRateResult.size(), logFileName, logName, null, Logger.INFO);
																}
																catch(Throwable t)
																{
																	Logger.log("Error in getShareCurrAvgRateResult ", logFileName, logName, t, Logger.CRITICAL);
																}
																
																if(getShareCurrAvgRateResult != null && getShareCurrAvgRateResult.size() > 0)
																{
																	String [] temp23	= (String [])getShareCurrAvgRateResult.get(0);
																	usdAgentShareCurrencyRate = (temp23[0] == null) ? ""  :temp23[0];
																}
																
																calRecvShareAmnt = String.valueOf(Double.parseDouble(share) / Double.parseDouble(usdAgentShareCurrencyRate));
																	
																calRecvParentAgntShareAmnt = String.valueOf(Double.parseDouble(parentAgencyShare) / Double.parseDouble(usdAgentShareCurrencyRate));
															}
															
															if(!"FXGAIN".equalsIgnoreCase(commissionOn))
															{
																calRecvShareAmntInShareCurncy = String.valueOf((Double.parseDouble(share)));
																
																calRecParntAgtShrAmtInShareCur = String.valueOf(Double.parseDouble(parentAgencyShare));
															}
														
															Logger.log("Receive ServiceCharge Flat Calculation : \n calRecvShareAmnt : " + calRecvShareAmnt + "\n calRecvShareAmntInShareCurncy : " + calRecvShareAmntInShareCurncy + "\n calRecvParentAgntShareAmnt : " + calRecvParentAgntShareAmnt + "\n calRecParntAgtShrAmtInShareCur : " + calRecParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare , logFileName, logName, null, Logger.INFO);
														} 
														else if("P".equalsIgnoreCase(shareType))
														{
															calRecvShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(share))/100);
															if(!"FXGAIN".equalsIgnoreCase(commissionOn))
															{
																calRecvShareAmntInShareCurncy =  String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(share))/100);
																
																calRecParntAgtShrAmtInShareCur = String.valueOf((Double.parseDouble(amountToChargedOn) * Double.parseDouble(parentAgencyShare))/100);
															}
														
															calRecvParentAgntShareAmnt = String.valueOf((Double.parseDouble(calShareAmt) * Double.parseDouble(parentAgencyShare))/100);
							
															Logger.log("Receive ServiceCharge Percentage Calculation : \n calRecvShareAmnt : " + calRecvShareAmnt + "\n calRecvShareAmntInShareCurncy : " + calRecvShareAmntInShareCurncy + "\n calRecvParentAgntShareAmnt : " + calRecvParentAgntShareAmnt + "\n calRecParntAgtShrAmtInShareCur : " + calRecParntAgtShrAmtInShareCur + "\n share value : " + share  + "\n parent agency share value : " + parentAgencyShare, logFileName, logName, null, Logger.INFO);
														}
														calGroupShareAmnt = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt));
														
														calGroupShareAmntInShareCurncy = String.valueOf(Double.parseDouble(calShareAmt) - Double.parseDouble(calRecvShareAmntInShareCurncy));
													
														Logger.log("Alfanow Receive Commission for ServiceCharge : \n calGroupShareAmnt : " + calGroupShareAmnt + "\n calShareAmt : " + calShareAmt + "\n  calRecvShareAmnt :  " + calRecvShareAmnt + "\n  calRecvParentAgntShareAmnt :  " + calRecvParentAgntShareAmnt, logFileName, logName, null, Logger.INFO);
													}
														
													if("SERVICECHARGE".equalsIgnoreCase(commissionOn))
													{
														ArrayList groupRecvTxnList = new ArrayList();
														ArrayList cehckBookedTxn = new ArrayList();
													
														groupRecvTxnList.add(groupId);								//0
														groupRecvTxnList.add(rgtn);									//1
														groupRecvTxnList.add(commissionStructure);					//2
														groupRecvTxnList.add(commissionOn);							//3
														groupRecvTxnList.add(share);								//4
														groupRecvTxnList.add(shareType);							//5
														groupRecvTxnList.add(shareCurrencyCode);					//6
														groupRecvTxnList.add(parentAgencyShare);					//7
														groupRecvTxnList.add(calShareAmt);							//8
														groupRecvTxnList.add(calSuperShareAmt);						//9
														groupRecvTxnList.add(calSendShareAmnt);						//10
														groupRecvTxnList.add(calSendShareAmntInShareCurncy);		//11
														groupRecvTxnList.add(calParentAgntSendShareAmnt);			//12
														groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
														groupRecvTxnList.add(calRecvShareAmnt);						//14
														groupRecvTxnList.add(calRecvShareAmntInShareCurncy);		//15
														groupRecvTxnList.add(calRecvParentAgntShareAmnt);			//16
														groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
														groupRecvTxnList.add(remitType);							//18
														groupRecvTxnList.add(calGroupShareAmnt);					//19
														groupRecvTxnList.add("0");									//20
														groupRecvTxnList.add("0");									//21
														groupRecvTxnList.add(calGroupShareAmntInShareCurncy);		//22
													
														try
														{
															cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
															Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
														}
														catch(Throwable t)
														{
															Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
														}
														
														if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
														{
															String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0",calParentRecvAgntShareAmnt = "0",calParentRecvAgntSendShareAmnt = "0";
															String [] temp4	= (String [])cehckBookedTxn.get(0);
															alfaNowServiceChrgCommission		= (temp4[0] == null) ? ""  :temp4[0];
															alfaNowAddServiceChrgCommission		= (temp4[1] == null) ? ""  :temp4[1];
															alfaNowFxGainCommission				= (temp4[2] == null) ? ""  :temp4[2];
															alfaNowCommissionInShare			= (temp4[3] == null) ? ""  :temp4[3];
															commissionOnSendData				= (temp4[4] == null) ? ""  :temp4[4];
															commissionOnRecvData				= (temp4[7] == null) ? ""  :temp4[7];
															calServiceChrgRecvAmnt				= (temp4[8] == null) ? ""  :temp4[8];
															calServiceChrgRecvShareAmnt			= (temp4[9] == null) ? ""  :temp4[9];
															calParentRecvAgntShareAmnt			= (temp4[11] == null) ? ""  :temp4[11];
															calParentRecvAgntSendShareAmnt		= (temp4[13] == null) ? ""  :temp4[13];
										
															Logger.log("Receive ServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt, logFileName, logName, null, Logger.INFO);
																
															calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));
																
															calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));
																
															calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy)));
															
															calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));
																
															if("0.00000".equalsIgnoreCase(alfaNowServiceChrgCommission))
															{
																alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
															}
															else
															{
																alfaNowServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowServiceChrgCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
															}
																
															alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) - Double.parseDouble(calRecvShareAmntInShareCurncy)));
															
															Logger.log("Receive ServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt, logFileName, logName, null, Logger.INFO); 
																	
															int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowServiceChrgCommission,alfaNowCommissionInShare,"RECV","SERVICECHARGE");
														}
														else
														{
															int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
														}
													}
													else if("ADDITIONALSERVICECHARGE".equalsIgnoreCase(commissionOn))
													{
														ArrayList groupRecvTxnList = new ArrayList();
														ArrayList cehckBookedTxn = new ArrayList();
													
														groupRecvTxnList.add(groupId);								//0
														groupRecvTxnList.add(rgtn);									//1
														groupRecvTxnList.add(commissionStructure);					//2
														groupRecvTxnList.add(commissionOn);							//3
														groupRecvTxnList.add(share);								//4
														groupRecvTxnList.add(shareType);							//5
														groupRecvTxnList.add(shareCurrencyCode);					//6
														groupRecvTxnList.add(parentAgencyShare);					//7
														groupRecvTxnList.add(calShareAmt);							//8
														groupRecvTxnList.add(calSuperShareAmt);						//9
														groupRecvTxnList.add(calSendShareAmnt);						//10
														groupRecvTxnList.add(calSendShareAmntInShareCurncy);		//11
														groupRecvTxnList.add(calParentAgntSendShareAmnt);			//12
														groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
														groupRecvTxnList.add(calRecvShareAmnt);						//14
														groupRecvTxnList.add(calRecvShareAmntInShareCurncy);		//15
														groupRecvTxnList.add(calRecvParentAgntShareAmnt);			//16
														groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
														groupRecvTxnList.add(remitType);							//18
														groupRecvTxnList.add("0");									//19
														groupRecvTxnList.add(calGroupShareAmnt);					//20
														groupRecvTxnList.add("0");									//21
														groupRecvTxnList.add(calGroupShareAmntInShareCurncy);		//20
													
														try
														{
															cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
															Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
														}
														catch(Throwable t)
														{
															Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
														}
															
														if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
														{
															String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0";
															String [] temp4	= (String [])cehckBookedTxn.get(0);
															alfaNowServiceChrgCommission		= (temp4[0] == null) ? ""  :temp4[0];
															alfaNowAddServiceChrgCommission		= (temp4[1] == null) ? ""  :temp4[1];
															alfaNowFxGainCommission				= (temp4[2] == null) ? ""  :temp4[2];
															alfaNowCommissionInShare			= (temp4[3] == null) ? ""  :temp4[3];
															commissionOnSendData				= (temp4[4] == null) ? ""  :temp4[4];
															commissionOnRecvData				= (temp4[7] == null) ? ""  :temp4[7];
															calServiceChrgRecvAmnt				= (temp4[8] == null) ? ""  :temp4[8];
															calServiceChrgRecvShareAmnt			= (temp4[9] == null) ? ""  :temp4[9];
															calParentRecvAgntShareAmnt			= (temp4[11] == null) ? ""  :temp4[11];
															calParentRecvAgntSendShareAmnt		= (temp4[13] == null) ? ""  :temp4[13];
															
															Logger.log("Receive AdditionalServiceCharge existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt, logFileName, logName, null, Logger.INFO);
																
															calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));
																
															calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));
																
															calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy)));
															
															calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));
														
															if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
															{
																alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
															}
															else
															{
																alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
															}
															
															alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) - Double.parseDouble(calRecvShareAmntInShareCurncy)));
															
															Logger.log("Receive AdditionalServiceCharge existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt, logFileName, logName, null, Logger.INFO); 
																
															int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"RECV","ADDTIONALSERVICECHARGE");
														}
														else
														{
															int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
														}
													}
													else if("FXGAIN".equalsIgnoreCase(commissionOn))
													{
														ArrayList groupRecvTxnList = new ArrayList();
														ArrayList cehckBookedTxn = new ArrayList();

														groupRecvTxnList.add(groupId);                                //0
														groupRecvTxnList.add(rgtn);                                    //1
														groupRecvTxnList.add(commissionStructure);                    //2
														groupRecvTxnList.add(commissionOn);                            //3
														groupRecvTxnList.add(share);                                //4
														groupRecvTxnList.add(shareType);                            //5
														groupRecvTxnList.add(shareCurrencyCode);                    //6
														groupRecvTxnList.add(parentAgencyShare);                    //7
														groupRecvTxnList.add(calShareAmt);                            //8
														groupRecvTxnList.add(calSuperShareAmt);                        //9
														groupRecvTxnList.add(calSendShareAmnt);                        //10
														groupRecvTxnList.add(calSendShareAmntInShareCurncy);        //11
														groupRecvTxnList.add(calParentAgntSendShareAmnt);            //12
														groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);        //13
														groupRecvTxnList.add(calRecvShareAmnt);                        //14
														groupRecvTxnList.add(calRecvShareAmntInShareCurncy);        //15
														groupRecvTxnList.add(calRecvParentAgntShareAmnt);            //16
														groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);        //17
														groupRecvTxnList.add(remitType);                            //18
														groupRecvTxnList.add("0");                                    //19
														groupRecvTxnList.add("0");                                    //20
														groupRecvTxnList.add(calGroupShareAmnt);                    //21
														groupRecvTxnList.add(calGroupShareAmntInShareCurncy);        //20

														try
														{
															cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
															Logger.log("getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
														}
														catch(Throwable t)
														{
															Logger.log("Error in getPurpose ", logFileName, logName, t, Logger.CRITICAL);
														}

														if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
														{
															String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0";
															String [] temp4    = (String [])cehckBookedTxn.get(0);
															alfaNowServiceChrgCommission        = (temp4[0] == null) ? ""  :temp4[0];
															alfaNowAddServiceChrgCommission        = (temp4[1] == null) ? ""  :temp4[1];
															alfaNowFxGainCommission                = (temp4[2] == null) ? ""  :temp4[2];
															alfaNowCommissionInShare            = (temp4[3] == null) ? ""  :temp4[3];
															commissionOnSendData                = (temp4[4] == null) ? ""  :temp4[4];
															commissionOnRecvData                = (temp4[7] == null) ? ""  :temp4[7];
															calServiceChrgRecvAmnt                = (temp4[8] == null) ? ""  :temp4[8];
															calServiceChrgRecvShareAmnt            = (temp4[9] == null) ? ""  :temp4[9];
															calParentRecvAgntShareAmnt            = (temp4[11] == null) ? ""  :temp4[11];
															calParentRecvAgntSendShareAmnt        = (temp4[13] == null) ? ""  :temp4[13];

															Logger.log("Receive FxGain existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt, logFileName, logName, null, Logger.INFO);

															calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));

															calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));

															calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy))); 

															calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));

															if("0.00000".equalsIgnoreCase(alfaNowFxGainCommission))
															{
																alfaNowFxGainCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
															}
															else
															{
																alfaNowFxGainCommission = String.valueOf((Double.parseDouble(alfaNowFxGainCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
															}

															Logger.log("Receive FxGain existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt, logFileName, logName, null, Logger.INFO); 
															
															int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowFxGainCommission,alfaNowCommissionInShare,"RECV","FXGAIN");
														}
														else
														{
															int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
														}
													}else if("PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn))
													{
														ArrayList groupRecvTxnList = new ArrayList();
														ArrayList cehckBookedTxn = new ArrayList();
													
														groupRecvTxnList.add(groupId);								//0
														groupRecvTxnList.add(rgtn);									//1
														groupRecvTxnList.add(commissionStructure);					//2
														groupRecvTxnList.add(commissionOn);							//3
														groupRecvTxnList.add(share);								//4
														groupRecvTxnList.add(shareType);							//5
														groupRecvTxnList.add(shareCurrencyCode);					//6
														groupRecvTxnList.add(parentAgencyShare);					//7
														groupRecvTxnList.add(calShareAmt);							//8
														groupRecvTxnList.add(calSuperShareAmt);						//9
														groupRecvTxnList.add(calSendShareAmnt);						//10
														groupRecvTxnList.add(calSendShareAmntInShareCurncy);		//11
														groupRecvTxnList.add(calParentAgntSendShareAmnt);			//12
														groupRecvTxnList.add(calSndParntAgtShrAmtInShareCur);		//13
														groupRecvTxnList.add(calRecvShareAmnt);						//14
														groupRecvTxnList.add(calRecvShareAmntInShareCurncy);		//15
														groupRecvTxnList.add(calRecvParentAgntShareAmnt);			//16
														groupRecvTxnList.add(calRecParntAgtShrAmtInShareCur);		//17
														groupRecvTxnList.add(remitType);							//18
														groupRecvTxnList.add("0");									//19
														groupRecvTxnList.add(calGroupShareAmnt);					//20
														groupRecvTxnList.add("0");									//21
														groupRecvTxnList.add(calGroupShareAmntInShareCurncy);		//20
													
														try
														{
															cehckBookedTxn = checkTxnExisting(groupId,rgtn,commissionStructure);
															Logger.log("PRINCIPALAMOUNT RECV-ALL getShareCurrencyResult :  " + cehckBookedTxn.size(), logFileName, logName, null, Logger.INFO);
														}
														catch(Throwable t)
														{
															Logger.log("Error in getPurpose PRINCIPALAMOUNT RECV-ALL ", logFileName, logName, t, Logger.CRITICAL);
														}
															
														if(cehckBookedTxn != null && cehckBookedTxn.size() > 0)
														{
															String alfaNowServiceChrgCommission = "0",alfaNowAddServiceChrgCommission = "0",alfaNowFxGainCommission = "0",alfaNowCommissionInShare = "0",commissionOnSendData = "",commissionOnRecvData = "",calServiceChrgRecvShareAmnt="0",calServiceChrgRecvAmnt = "0", calParentRecvAgntShareAmnt = "0", calParentRecvAgntSendShareAmnt = "0";
															String [] temp4	= (String [])cehckBookedTxn.get(0);
															alfaNowServiceChrgCommission		= (temp4[0] == null) ? ""  :temp4[0];
															alfaNowAddServiceChrgCommission		= (temp4[1] == null) ? ""  :temp4[1];
															alfaNowFxGainCommission				= (temp4[2] == null) ? ""  :temp4[2];
															alfaNowCommissionInShare			= (temp4[3] == null) ? ""  :temp4[3];
															commissionOnSendData				= (temp4[4] == null) ? ""  :temp4[4];
															commissionOnRecvData				= (temp4[7] == null) ? ""  :temp4[7];
															calServiceChrgRecvAmnt				= (temp4[8] == null) ? ""  :temp4[8];
															calServiceChrgRecvShareAmnt			= (temp4[9] == null) ? ""  :temp4[9];
															calParentRecvAgntShareAmnt			= (temp4[11] == null) ? ""  :temp4[11];
															calParentRecvAgntSendShareAmnt		= (temp4[13] == null) ? ""  :temp4[13];
															
															Logger.log("Receive PRINCIPALAMOUNT RECV-ALL existing RGTN data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n alfaNowAddServiceChrgCommission : " + alfaNowAddServiceChrgCommission  + "\n alfaNowFxGainCommission : " + alfaNowFxGainCommission  + "\n alfaNowCommissionInShare : " + alfaNowCommissionInShare  + "\n commissionOnSendData : " + commissionOnSendData  + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt + "\n commissionOnRecvData : " + commissionOnRecvData + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt, logFileName, logName, null, Logger.INFO);
																
															calServiceChrgRecvAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvAmnt) + Double.parseDouble(calRecvShareAmnt)));
																
															calParentRecvAgntShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntShareAmnt) + Double.parseDouble(calRecvParentAgntShareAmnt)));
																
															calServiceChrgRecvShareAmnt = String.valueOf((Double.parseDouble(calServiceChrgRecvShareAmnt) + Double.parseDouble(calRecvShareAmntInShareCurncy)));
															
															calParentRecvAgntSendShareAmnt = String.valueOf((Double.parseDouble(calParentRecvAgntSendShareAmnt) + Double.parseDouble(calRecParntAgtShrAmtInShareCur)));
														
															if("0.00000".equalsIgnoreCase(alfaNowAddServiceChrgCommission))
															{
																alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(calGroupShareAmnt)));
															}
															else
															{
																alfaNowAddServiceChrgCommission = String.valueOf((Double.parseDouble(alfaNowAddServiceChrgCommission) - Double.parseDouble(calRecvShareAmnt) - Double.parseDouble(calRecvParentAgntShareAmnt)));
															}
															
															alfaNowCommissionInShare = String.valueOf((Double.parseDouble(alfaNowCommissionInShare) - Double.parseDouble(calRecvShareAmntInShareCurncy)));
															
															Logger.log("Receive PRINCIPALAMOUNT RECV-ALL existing RGTN after calculation data \n alfaNowServiceChrgCommission :  " + alfaNowServiceChrgCommission + "\n calServiceChrgRecvAmnt : " + calServiceChrgRecvAmnt  + "\n calParentRecvAgntShareAmnt : " + calParentRecvAgntShareAmnt + "\n calServiceChrgRecvShareAmnt : " + calServiceChrgRecvShareAmnt, logFileName, logName, null, Logger.INFO); 
																
															int updateTxnDtls = updateTxnData(groupRecvTxnList,calServiceChrgRecvAmnt,calServiceChrgRecvShareAmnt,calParentRecvAgntShareAmnt,calParentRecvAgntSendShareAmnt,alfaNowAddServiceChrgCommission,alfaNowCommissionInShare,"RECV","PRINCIPALAMOUNT");
														}
														else
														{
															int insertTxnDtls = insertGroupTxnComissionDtlsData(groupRecvTxnList,"RECV");
														}
													}
												}
											}
											catch(Throwable t)
											{
												Logger.log("Error in getPurpose PRINCIPALAMOUNT RECV-ALL ", logFileName, logName, t, Logger.CRITICAL);
											}
										}
									}
									else
									{
										noDefFoundRecv = "true";
										Logger.log("\n No Defination found for Recv" , logFileName, logName, null, Logger.INFO);
									}
								}
							}
						}
						}
						finally
						{
							calRecvShareAmnt = "0";
							calRecvShareAmntInShareCurncy = "0";
							calRecvParentAgntShareAmnt="0";
							calRecParntAgtShrAmtInShareCur="0";
						}
						
						try {
							if (y == 3) {
								int updateRcvCommCal = updateTxnRecvCommissionCalculatedFlag(groupId, rgtn, "RECV", "Y");
								Logger.log("updateTxnRecvCommissionCalculatedFlag updateRcvCommCal :  " + updateRcvCommCal, logFileName, logName, null, Logger.INFO);
							}
						} catch (Throwable t) {
							Logger.log("Error in updateTxnRecvCommissionCalculatedFlag ", logFileName, logName, t, Logger.CRITICAL);
						}
					}
					
				}
				try
				{
					if(!"true".equalsIgnoreCase(noDefFoundRecv))
					{
						int updateTransactionStatus = updateTxnFlagData(groupId, rgtn, "RECV", "C");
						Logger.log("updateTxnFlagData Recv :  " + updateTransactionStatus, logFileName, logName, null, Logger.INFO);
					}
				}
				catch(Throwable t)
				{
					Logger.log("Error in updateTxnFlagData Recv", logFileName, logName, t, Logger.CRITICAL);
				}
			}
		}
		
		return "Weekly_Txn_Amt_Done";
	}
	
	public ArrayList getCurrentDateRgtnList(String groupId,String rgtn)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  		
			selectQry.append(" SELECT																	");
			selectQry.append("		a.agencyId,															");//0
			selectQry.append("		a.sendCountryCode,													");//1
			selectQry.append("		a.sendCurrencyCode,													");//2
			selectQry.append("		a.recvCountryCode,													");//3
			selectQry.append("		a.recvCurrencyCode,													");//4
			selectQry.append("		a.bookingDate,														");//5
			selectQry.append("		a.receiveModeCode,													");//6
			selectQry.append("		isNULL(b.PAYOUTPROCESSINGPARTNER,a.PROCESSINGPARTNER),				");//7
			selectQry.append("		a.convSendAmount,													");//8
			selectQry.append("		a.recvAmount,														");//9
			selectQry.append("		a.sendRoleId,														");//10
			selectQry.append("		a.groupTxnFee,														");//11
			selectQry.append("		a.custTxnFee,														");//12
			selectQry.append("		a.totalspread,														");//13
			selectQry.append("		a.feeFlatPercFlag,													");//14
			selectQry.append("		a.rgtn																");//15
			selectQry.append(" FROM																		");
			selectQry.append(" 	 	transactions a,														");
			selectQry.append(" 	 	TransactionStatusDetails b											");
			selectQry.append(" WHERE  																	");
			selectQry.append("		a.sendGroupId = ?													");
			selectQry.append("	AND	a.rgtn = ?															");
			selectQry.append("	AND	a.bookingdate >= convert(varchar, getdate(), 23)+ ' 00:00:01:000'	");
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

	public ArrayList getTotalSumAgencyWise(String groupId,String remitType, String agencyId, String bookingDate,String receiveModeCode)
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
			selectQry.append("	AND	bookingDate < ?						");
			
			params.add(groupId);
			paramTypes.add(0);
			params.add(agencyId);
			paramTypes.add(0);
			params.add(receiveModeCode);
			paramTypes.add(0);
			params.add(bookingDate);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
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

	public ArrayList getTxnCommissionConfig(ArrayList configReqData,String commissionType,String definationRule)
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
			selectQry.append("	AND	commissionPeriod = 'W'							");	
			selectQry.append("	AND	commissionStructure = 'TRANSACTION_AMOUNT'		");	
			selectQry.append("	AND ? BETWEEN rangeFrom AND rangeTo					");
			selectQry.append(" AND commissionOn = ?								");
			selectQry.append(" AND effectiveDate <= convert(date,?,126)								");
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
			params.add(commissionType);
			paramTypes.add(0);
			params.add((String)configReqData.get(9));
			paramTypes.add(0); 
			/* params.add((String)configReqData.get(6));
			paramTypes.add(0); */
			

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

	public ArrayList getTxnCommissionConfigForRecv(ArrayList configReqData,String commissionType,String definationRule)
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
			selectQry.append("	AND	commissionPeriod = 'W'							");	
			selectQry.append("	AND	commissionStructure = 'TRANSACTION_AMOUNT'		");	
			selectQry.append("	AND ? BETWEEN rangeFrom AND rangeTo					");
			selectQry.append(" AND commissionOn = ?								");
			selectQry.append(" AND effectiveDate <= convert(date,?,126)								");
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
			params.add(commissionType);
			paramTypes.add(0);
			params.add((String)configReqData.get(9));
			paramTypes.add(0); 
			/* params.add((String)configReqData.get(6));
			paramTypes.add(0); */
			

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

	public ArrayList checkTxnExisting(String groupId, String rgtn,String commissionStructure)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{	  
			selectQry.append(" SELECT									");
			selectQry.append("		calServiceChrgGroupShareAmnt,		");//0
			selectQry.append("		calAddServiceChrgGroupShareAmnt,	");//1
			selectQry.append("		calFxGainGroupShareAmnt,			");//2
			selectQry.append("		calGroupShareAmntInShareCurncy,		");//3
			selectQry.append("		sendCommissionon,					");//4
			selectQry.append("		calSendShareAmnt,					");//5
			selectQry.append("		calSendShareAmntInShareCurncy,		");//6
			selectQry.append("		recvCommissionOn,					");//7
			selectQry.append("		calRecvShareAmnt,					");//8
			selectQry.append("		calRecvShareAmntInShareCurncy,		");//9
			selectQry.append("		calParentAgntSendShareAmnt,			");//10
			selectQry.append("		calRecvParentAgntShareAmnt,			");//11
			selectQry.append("		calSndParntAgtShrAmtInShareCur,		");//12
			selectQry.append("		calRecParntAgtShrAmtInShareCur		");//13
			selectQry.append(" FROM										");
			selectQry.append(" 	 	GroupTxnComissionDtls				");
			selectQry.append(" WHERE  									");
			selectQry.append("		groupId = ?							");
			selectQry.append("	AND RGTN = ?							");

			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" checkTxnExisting selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in checkTxnExisting inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkTxnExisting outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}

	public ArrayList getShareCurrencyRate(String groupId, String currencyCode, String currencyType)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{	  
			selectQry.append(" SELECT									");
			selectQry.append("		usd_recvcurr_transfer_rate			");
			selectQry.append(" FROM										");
			selectQry.append(" 	 	TreasuraryRateMaster				");
			selectQry.append(" WHERE  									");
			selectQry.append("		recvCurrencyCode = ?				");

			params.add(currencyCode);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getShareCurrencyRate selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getShareCurrencyRate inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getShareCurrencyRate outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}

	public int insertGroupTxnComissionDtlsData(ArrayList groupTxnList,String remitType)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer insQry		        = new StringBuffer();
		int insertResult		        = -1;

		try
		{
			insQry.append(" Insert INTO GroupTxnComissionDtls			");
			insQry.append(" (groupId,									");
			insQry.append(" RGTN,										");
			if("SEND".equalsIgnoreCase(remitType))
			{
				insQry.append(" isSendCommissionCal,					");
				insQry.append(" sendCommissionStructure,				");
				insQry.append(" sendCommissionOn,						");
				insQry.append(" sendShare,								");
				insQry.append(" sendShareType,							");
				insQry.append(" sendSareCurrencyCode,					");
				if("FxGain".equalsIgnoreCase((String)groupTxnList.get(3)))
				{
					insQry.append(" calFxGainSendShareAmnt,					");
				}
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				insQry.append(" isRecvCommissionCal,					");
				insQry.append(" recvCommissionStructure,				");
				insQry.append(" recvCommissionOn,						");
				insQry.append(" recvShare,								");
				insQry.append(" recvShareType,							");
				insQry.append(" recvSareCurrencyCode,					");
				if("FxGain".equalsIgnoreCase((String)groupTxnList.get(3)))
				{
					insQry.append(" calFxGainRecvShareAmnt,					");
				}
			}
			insQry.append(" parentAgencyShare,							");
			insQry.append(" calSendShareAmnt,							");
			insQry.append(" calSendShareAmntInShareCurncy,				");
			insQry.append(" calParentAgntSendShareAmnt,					");
			insQry.append(" calSndParntAgtShrAmtInShareCur,				");
			insQry.append(" calRecvShareAmnt,							");
			insQry.append(" calRecvShareAmntInShareCurncy,				");
			insQry.append(" calRecvParentAgntShareAmnt,					");
			insQry.append(" calRecParntAgtShrAmtInShareCur,				");
			insQry.append(" calServiceChrgGroupShareAmnt,				");
			insQry.append(" calAddServiceChrgGroupShareAmnt,			");
			insQry.append(" calFxGainGroupShareAmnt,					");
			insQry.append(" calGroupShareAmntInShareCurncy,				");
			insQry.append(" createdBy,									");
			insQry.append(" createdDate)								");
			insQry.append(" Values										");
			insQry.append(" (?,?,?,?,?,?,?,?,							");
			if("FxGain".equalsIgnoreCase((String)groupTxnList.get(3)))
			{
				insQry.append(" ?,						");
			}
			insQry.append(" ?,?,?,?,?,?,?,								");
			insQry.append(" ?,?,?,?,									");
			insQry.append(" ?,?,?,GETDATE())							");

			params.add((String)groupTxnList.get(0));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(1));
			paramTypes.add(0);
			params.add("W");
			paramTypes.add(0);
			params.add((String)groupTxnList.get(2));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(3));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(4));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(5));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(6));
			paramTypes.add(0);
			if("FxGain".equalsIgnoreCase((String)groupTxnList.get(3)) && "SEND".equalsIgnoreCase(remitType))
			{
				params.add((String)groupTxnList.get(10));
				paramTypes.add(0);
			}
			else if("FxGain".equalsIgnoreCase((String)groupTxnList.get(3)) && "RECV".equalsIgnoreCase(remitType))
			{
				params.add((String)groupTxnList.get(14));
				paramTypes.add(0);
			}
			params.add((String)groupTxnList.get(7));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(10));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(11));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(12));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(13));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(14));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(15));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(16));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(17));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(19));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(20));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(21));
			paramTypes.add(0);
			params.add((String)groupTxnList.get(22));
			paramTypes.add(0);
			params.add("SYSTEM");
			paramTypes.add(0);

			try
			{
				insertResult = repository.executeQuery(insQry, params, paramTypes, (String)groupTxnList.get(0));

				Logger.log("insertGroupTxnComissionDtlsData \n insQry : " + insQry + " \n params : " + params + "\n insertResult : " + insertResult,  logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in insertGroupTxnComissionDtlsData Inner : ",  logFileName, logName, t, Logger.CRITICAL);
				insertResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in insertGroupTxnComissionDtlsData : ",  logFileName, logName, t, Logger.CRITICAL);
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

	public int updateTxnData(ArrayList groupRecvTxnList,String dataCalAmt,String dataCalShareAmt,String dataCalParentAmt,String dataCalParentShareAmt, String alfaNowCommission,String alfaNowCommissionInShare,String remitType,String commissionOn)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer updQry		        	= new StringBuffer();
		int updResult		            	= -1;

		try
		{	
			if("SEND".equalsIgnoreCase(remitType))
			{
				updQry.append(" UPDATE	GroupTxnComissionDtls  SET				");
				updQry.append("		calSendShareAmnt				= ?,		");
				updQry.append("		calSendShareAmntInShareCurncy	= ?,		");
				updQry.append("		calParentAgntSendShareAmnt		= ?,		");
				updQry.append("		calSndParntAgtShrAmtInShareCur	= ?,		");
				if("SERVICECHARGE".equalsIgnoreCase(commissionOn))
				{
					updQry.append("		calServiceChrgGroupShareAmnt	= ?,	");
				}
				else if("ADDTIONALSERVICECHARGE".equalsIgnoreCase(commissionOn))
				{
					updQry.append("		calAddServiceChrgGroupShareAmnt	= ?,	");
				}
				else if("FXGAIN".equalsIgnoreCase(commissionOn))
				{
					updQry.append("		calFxGainGroupShareAmnt	= ?,	");
					updQry.append(" 	calFxGainSendShareAmnt = ?,			");
				}
				updQry.append("		calGroupShareAmntInShareCurncy	= ?,		");
				updQry.append("		sendCommissionOn				= ?,		");
				updQry.append("		sendShare						= ?,		");
				updQry.append("		sendShareType					= ?,		");
				if(!"FXGAIN".equalsIgnoreCase(commissionOn))
				{
					updQry.append("		sendSareCurrencyCode			= ?,		");
				}
				updQry.append("		sendCommissionStructure			= ?			");
				updQry.append(" WHERE											");
				updQry.append("		groupId				= ?						");
				updQry.append("	AND	RGTN				= ?						");
		
				if(!"".equalsIgnoreCase(dataCalAmt) && !"0".equalsIgnoreCase(dataCalAmt))
				{
					params.add(dataCalAmt);
					paramTypes.add(0);
				}
				else
				{
					params.add((String)groupRecvTxnList.get(10));
					paramTypes.add(0);
				}
				if(!"".equalsIgnoreCase(dataCalShareAmt) && !"0".equalsIgnoreCase(dataCalShareAmt))
				{
					params.add(dataCalShareAmt);
					paramTypes.add(0);
				}
				else
				{
					params.add((String)groupRecvTxnList.get(11));
					paramTypes.add(0);
				}
				
				if(!"".equalsIgnoreCase(dataCalParentAmt) && !"0".equalsIgnoreCase(dataCalParentAmt))
				{
					params.add(dataCalParentAmt);
					paramTypes.add(0);
				}
				else
				{
					params.add((String)groupRecvTxnList.get(12));
					paramTypes.add(0);
				}
				
				if(!"".equalsIgnoreCase(dataCalParentShareAmt) && !"0".equalsIgnoreCase(dataCalParentShareAmt))
				{
					params.add(dataCalParentShareAmt);
					paramTypes.add(0);
				}
				else
				{
					params.add((String)groupRecvTxnList.get(13));
					paramTypes.add(0);
				}

				if (!"PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn)) {
					params.add("" + String.format("%.6f", (Double.parseDouble(alfaNowCommission))));
					paramTypes.add(0);
					if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
						params.add((String) groupRecvTxnList.get(10));
						paramTypes.add(0);
					}
				}
				
				params.add("" + String.format("%.6f",(Double.parseDouble(alfaNowCommissionInShare))));
				paramTypes.add(0);
				params.add((String)groupRecvTxnList.get(3));
				paramTypes.add(0);
				params.add((String)groupRecvTxnList.get(4));
				paramTypes.add(0);
				params.add((String)groupRecvTxnList.get(5));
				paramTypes.add(0);
				if(!"FXGAIN".equalsIgnoreCase(commissionOn))
				{
					params.add((String)groupRecvTxnList.get(6));
					paramTypes.add(0);
				}
				params.add((String)groupRecvTxnList.get(2));
				paramTypes.add(0);
				params.add((String)groupRecvTxnList.get(0));
				paramTypes.add(0);
				params.add((String)groupRecvTxnList.get(1));
				paramTypes.add(0);
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				updQry.append(" UPDATE	GroupTxnComissionDtls  SET				");
				updQry.append("		calRecvShareAmnt				= ?,		");
				updQry.append("		calRecvShareAmntInShareCurncy	= ?,		");
				updQry.append("		calRecvParentAgntShareAmnt		= ?,		");
				updQry.append("		calRecParntAgtShrAmtInShareCur	= ?,		");
				if("SERVICECHARGE".equalsIgnoreCase(commissionOn))
				{
					updQry.append("		calServiceChrgGroupShareAmnt	= ?,	");
				}
				else if("ADDTIONALSERVICECHARGE".equalsIgnoreCase(commissionOn))
				{
					updQry.append("		calAddServiceChrgGroupShareAmnt	= ?,	");
				}
				else if("FXGAIN".equalsIgnoreCase(commissionOn))
				{
					updQry.append("		calFxGainGroupShareAmnt	= ?,	");
					updQry.append("		calFxGainRecvShareAmnt = ?,		");
				}
				updQry.append("		calGroupShareAmntInShareCurncy	= ?,		");
				updQry.append("		recvCommissionOn				= ?,		");
				updQry.append("		recvShare						= ?,		");
				updQry.append("		recvShareType					= ?,		");
				if(!"FXGAIN".equalsIgnoreCase(commissionOn))
				{
					updQry.append("		recvSareCurrencyCode			= ?,		");
				}
				updQry.append("		recvCommissionStructure			= ?			");
				updQry.append(" WHERE											");
				updQry.append("		groupId				= ?						");
				updQry.append("	AND	RGTN				= ?						");
		
				
				if(!"".equalsIgnoreCase(dataCalAmt) && !"0".equalsIgnoreCase(dataCalAmt))
				{
					params.add(dataCalAmt);
					paramTypes.add(0);
				}
				else
				{
					params.add((String)groupRecvTxnList.get(14));
					paramTypes.add(0);
				}
				if(!"".equalsIgnoreCase(dataCalShareAmt) && !"0".equalsIgnoreCase(dataCalShareAmt))
				{
					params.add(dataCalShareAmt);
					paramTypes.add(0);
				}
				else
				{
					params.add((String)groupRecvTxnList.get(15));
					paramTypes.add(0);
				}
				
				if(!"".equalsIgnoreCase(dataCalParentAmt) && !"0".equalsIgnoreCase(dataCalParentAmt))
				{
					params.add(dataCalParentAmt);
					paramTypes.add(0);
				}
				else
				{
					params.add((String)groupRecvTxnList.get(16));
					paramTypes.add(0);
				}
				
				if(!"".equalsIgnoreCase(dataCalParentShareAmt) && !"0".equalsIgnoreCase(dataCalParentShareAmt))
				{
					params.add(dataCalParentShareAmt);
					paramTypes.add(0);
				}
				else
				{
					params.add((String)groupRecvTxnList.get(17));
					paramTypes.add(0);
				}

				if (!"PRINCIPALAMOUNT".equalsIgnoreCase(commissionOn)) {
					params.add("" + String.format("%.6f", (Double.parseDouble(alfaNowCommission))));
					paramTypes.add(0);
					if ("FXGAIN".equalsIgnoreCase(commissionOn)) {
						params.add((String) groupRecvTxnList.get(14));
						paramTypes.add(0);
					}
				}

				params.add("" + String.format("%.6f",(Double.parseDouble(alfaNowCommissionInShare))));
				paramTypes.add(0);
				params.add((String)groupRecvTxnList.get(3));
				paramTypes.add(0);
				params.add((String)groupRecvTxnList.get(4));
				paramTypes.add(0);
				params.add((String)groupRecvTxnList.get(5));
				paramTypes.add(0);
				if(!"FXGAIN".equalsIgnoreCase(commissionOn))
				{
					params.add((String)groupRecvTxnList.get(6));
					paramTypes.add(0);
				}
				params.add((String)groupRecvTxnList.get(2));
				paramTypes.add(0);
				params.add((String)groupRecvTxnList.get(0));
				paramTypes.add(0);
				params.add((String)groupRecvTxnList.get(1));
				paramTypes.add(0);
			}

			try
			{
				updResult = repository.executeQuery(updQry, params, paramTypes, (String)groupRecvTxnList.get(0));
				
				Logger.log(" updateTxnData updQry : " + updQry + "\n params : " + params + "\n updResult : " + updResult, logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnData inner ", logFileName, logName, t, Logger.CRITICAL);
				updResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnData outer", logFileName, logName, t, Logger.CRITICAL);
			updResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}
		return updResult;
	}

	public ArrayList getRgtnChecked(String groupId,String rgtn,String remitType)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  
			selectQry.append(" SELECT									");
			selectQry.append("		RGTN								");
			selectQry.append(" FROM										");
			selectQry.append(" 	 	GroupTxnComissionDtls				");
			selectQry.append(" WHERE  									");
			selectQry.append("		groupId = ?							");
			selectQry.append("	AND	RGTN = ?							");
			if("SEND".equalsIgnoreCase(remitType))
			{
				selectQry.append("	AND	isSendCommissionCal = 'C'		");
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				selectQry.append("	AND	isRecvCommissionCal = 'C'		");
				selectQry.append("	AND	isRecvCommissionCalculated = 'N'		");
			}
			

			params.add(groupId);
			paramTypes.add(0);
			params.add(rgtn);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getRgtnChecked selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getRgtnChecked inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRgtnChecked outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}

	public int updateTxnFlagData(String groupId, String rgtn, String remitType, String flag)
	{
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer updQry		        	= new StringBuffer();
		int updResult		            	= -1;

		try
		{	
			if("SEND".equalsIgnoreCase(remitType))
			{
				updQry.append(" UPDATE	GroupTxnComissionDtls  SET				");
				updQry.append("		isSendCommissionCal				= ?			");
				updQry.append(" WHERE											");
				updQry.append("		groupId				= ?						");
				updQry.append("	AND	RGTN				= ?						");
		
			
				params.add(flag);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				params.add(rgtn);
				paramTypes.add(0);
			}
			else if("RECV".equalsIgnoreCase(remitType))
			{
				updQry.append(" UPDATE	GroupTxnComissionDtls  SET				");
				updQry.append("		isRecvCommissionCal				= ?			");
				updQry.append(" WHERE											");
				updQry.append("		groupId				= ?						");
				updQry.append("	AND	RGTN				= ?						");
		
			
				params.add(flag);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				params.add(rgtn);
				paramTypes.add(0);
			}

			try
			{
				updResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				
				Logger.log(" updateTxnFlagData updQry : " + updQry + "\n params : " + params + "\n updResult : " + updResult, logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnFlagData inner ", logFileName, logName, t, Logger.CRITICAL);
				updResult = -1;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in updateTxnFlagData outer", logFileName, logName, t, Logger.CRITICAL);
			updResult = -1;
		}
		finally
		{
			params     = null;
			paramTypes = null;
			updQry     = null;
		}
		return updResult;
	}
	
		public int updateTxnRecvCommissionCalculatedFlag(String groupId, String rgtn, String remitType, String flag) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updResult = -1;

		try {
			if ("SEND".equalsIgnoreCase(remitType)) {
				updQry.append(" UPDATE	GroupTxnComissionDtls  SET				");
				updQry.append("		isRecvCommissionCalculated				= ?	");
				updQry.append(" WHERE											");
				updQry.append("		groupId				= ?						");
				updQry.append("	AND	RGTN				= ?						");

				params.add(flag);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				params.add(rgtn);
				paramTypes.add(0);
			} else if ("RECV".equalsIgnoreCase(remitType)) {
				updQry.append(" UPDATE	GroupTxnComissionDtls  SET				");
				updQry.append("		isRecvCommissionCalculated	 = ?			");
				updQry.append(" WHERE											");
				updQry.append("		groupId				= ?						");
				updQry.append("	AND	RGTN				= ?						");

				params.add(flag);
				paramTypes.add(0);
				params.add(groupId);
				paramTypes.add(0);
				params.add(rgtn);
				paramTypes.add(0);
			}

			try {
				updResult = repository.executeQuery(updQry, params, paramTypes, groupId);

				Logger.log(" updateTxnRecvCommissionCalculatedFlag updQry : " + updQry + "\n params : " + params + "\n updResult : "
						+ updResult, logFileName, logName, null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateTxnRecvCommissionCalculatedFlag inner ", logFileName, logName, t, Logger.CRITICAL);
				updResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateTxnRecvCommissionCalculatedFlag outer", logFileName, logName, t, Logger.CRITICAL);
			updResult = -1;
		} finally {
			params = null;
			paramTypes = null;
			updQry = null;
		}
		return updResult;
	}

	public ArrayList getWtdAvgRate(String groupId,String processingPartner,String recvCurrencyCode)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  
			selectQry.append(" SELECT isnull(CASE															");
			selectQry.append(" WHEN FUNDING_TYPE = 'DEAL_AGENT' THEN CAST(									");
			selectQry.append("     (SELECT top 1 weightedAvgRate_RecvCur FROM								");
			selectQry.append("         GroupBankDealBalance WHERE agencyId=am.AGENCYID and sellingCurrencyCode=?) AS varchar)			");
			selectQry.append(" WHEN FUNDING_TYPE = 'RATE_AGENT' THEN CAST(									");
			selectQry.append("     (SELECT top 1 currencyRate FROM 											");
			selectQry.append("         GroupInterimRate WHERE processingpartner = am.AGENCYID and currencyCode=? ) AS varchar)	");
			selectQry.append(" ELSE 'No Rate Found' END, ' ') AS Rate FROM									");
			selectQry.append(" AGENCYMASTER am WHERE groupid=? AND AGENCYID =?								");
			
			params.add(recvCurrencyCode);
			paramTypes.add(0);
			params.add(recvCurrencyCode);
			paramTypes.add(0);
			params.add(groupId);
			paramTypes.add(0);
			params.add(processingPartner);
			paramTypes.add(0);

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getWtdAvgRate selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , logFileName, logName, null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getWtdAvgRate inner", logFileName, logName, t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getWtdAvgRate outer", logFileName, logName, t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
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
}
