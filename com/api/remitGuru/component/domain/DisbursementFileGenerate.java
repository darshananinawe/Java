/*
 * @(#)DisbursementFileGenerate.java	5/3/2012
 *
 * Copyright 2012 Avenues. All Rights Reserved.
 * 
 * This software is the proprietary information of Avenues.
 * Use is subject to license terms.
 * 
 */

package com.api.remitGuru.component.domain;

import java.io.Serializable;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;
import com.api.remitGuru.component.util.dao.SQLRepository;

public class DisbursementFileGenerate implements Serializable{

	/**
	 * This represents a referance of DataAccessLayer class.
	 */

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	/**
	 *	Default no parameter constructor
	 */

	public DisbursementFileGenerate(){

		repository = new SQLRepository();
	}
	
	/**********************************************************************************

	*  Method Description:	This method is responsible for retrieving Transaction Data  
							(Debit) in the Indus IND Bank Format for Indus IND Bank

	*  Method List: getTransactionDebitExcelFileData()

	*  List of JSPs associated with this class: ***none***

	*  Created Date:5/3/2012

	*  Version: 

	*  Author: 

	***********************************************************************************/

	public ArrayList getTransactionDebitExcelFileData(ArrayList disbursementData)
	{
		ArrayList fileData = new ArrayList();
		ArrayList userData = null;
		
		DateFormat df = new SimpleDateFormat("dd-MM-yyyy");
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		String processingDate = df.format(new java.util.Date());

		Map<String, String> purposeMap = new HashMap<String, String>();
		purposeMap.put("Savings in NRE Account", "Credit to NRE Account");
		purposeMap.put("Education (Tuition, Boarding etc.)", "Educational Expenses");
		purposeMap.put("Family Maintenance", "Family Maintenance / Savings");
		purposeMap.put("Loan Repayment", "Repayment of Loans");
		purposeMap.put("Savings Own Account", "Family Maintenance / Savings");
		purposeMap.put("Medical Expenses", "Medical Expenses for NRIs");
		purposeMap.put("Gifts", "Gift Remittance");
		purposeMap.put("Employee Compensation", "Employee Compensation");
		purposeMap.put("Insurance Premium", "Payment of Insurance Premia/Mututal Fund Investments");
		purposeMap.put("Real Estate Purchase", "Real Estate Purchase");
		purposeMap.put("For goods/services", "Utility Payments");
		purposeMap.put("Towards Hotel Accommodation", "Hotel expenses by nationals of FATF Compliant Countries for their stay");
		purposeMap.put("Travel Expenses", "Pymt to travel agents towards domestic air/rail charges");
		
		purposeMap.put("Investment in Shares/Debentures", "Investment in Shares/Debentures");
		purposeMap.put("Purchase of residential flat", "Purchase of residential flat");
		purposeMap.put("Tax Payments", "Tax Payments");
		purposeMap.put("EMI Payments", "EMI Payments");
		purposeMap.put("Interest on Loans", "Interest on Loans");
		purposeMap.put("Utility Payments", "Utility Payments");
		
		String rgtn = "", amount = "", rgtnCount = "0", totalFX = "", idProof = "", gross = "", bookingDate = "", totalEduCess = "", serviceTaxAmt = "", statusCode = "",coverRate="",fee="";  
    
		try
		{
			for (int i = 0;i < disbursementData.size(); i++)
			{
				String [] temp = (String [])disbursementData.get(i);
				rgtn		= temp[0];
				amount		= temp[35] == null ? "0" : temp[35];
				rgtnCount	= (temp[61] == null ? "0" : temp[61]);
				statusCode	= (temp[48] == null ? "" : temp[48]);
				/*new fields added for forex*/
				coverRate	= (temp[66] == null ? "0" : temp[66]);
				
				try
				{
					bookingDate	= df.format(sdf.parse((temp[7]!=null ? temp[7]:"")));
					
					if(amount.substring(amount.indexOf('.')+1,amount.length()).length() > 2){

						amount = amount.substring(0,amount.indexOf('.'));
					}
					
					DecimalFormat df1 = new DecimalFormat("0.00");
					DecimalFormat df2 = new DecimalFormat("0");
					amount = df1.format(Double.parseDouble(""+amount));

					userData = new ArrayList();
					
					userData.add((temp[1]!=null ? temp[1]:"")); //0	sendCountryCode
					userData.add(processingDate);		// 1 Transaction Date
					userData.add(rgtn);					// 2 Exchange House Reference Number

					if(temp[36] != null && temp[36].equals("INDUSIND BANK LTD"))
						userData.add("IBL");							// 3 Payment Method 
					else
						userData.add("NEFT");							// 3 Payment Method

					userData.add((temp[2]!=null ? temp[2]:""));	// 4 sendCurrencyCode
					userData.add(((temp[3]!=null && !temp[3].equalsIgnoreCase("null")) ? temp[3]:"0"));	//5 sendAmount
					userData.add((temp[34]!=null ? temp[34]:"INR"));						//6 Payout Currency
					
					if (!statusCode.equals("152"))
					{
					
						userData.add(((temp[49]!=null && !temp[49].equalsIgnoreCase("null")) ? df1.format(Double.parseDouble(""+temp[49])) :"0"));//7 Client Rate

						gross = (temp[3]!=null && temp[49]!=null) ? df2.format(Math.round(Double.parseDouble(""+temp[3])* Double.parseDouble(""+temp[49]))) : "0";
						userData.add(gross);						//8 GROSS

						serviceTaxAmt = (temp[61]!=null && !temp[61].equalsIgnoreCase("null")) ? df2.format(Math.round(Double.parseDouble(""+temp[61]))):"0";
						userData.add(serviceTaxAmt);	//9 serviceTaxAmt

						totalEduCess = (temp[62]!=null && temp[65]!=null) ? df2.format(Math.round(Double.parseDouble(""+temp[62]) + Double.parseDouble(""+temp[65]))) : "0";
						userData.add(totalEduCess);	//10 eduCessTaxAmt + highEduCessTaxAmt

						totalFX = (temp[62]!=null && temp[65]!=null) ? df2.format(Double.parseDouble(""+serviceTaxAmt) + Double.parseDouble(""+totalEduCess)) : "0";
						userData.add(totalFX);	//11 Total FX

						userData.add(((temp[35]!=null && !temp[35].equalsIgnoreCase("null")) ? df2.format(Double.parseDouble(""+temp[35])) :"0"));// 12 Net amount
					}
					else
					{
						userData.add(""); //7 Client Rate
						userData.add(""); //8 GROSS
						userData.add(""); //9 serviceTaxAmt
						userData.add(""); //10 eduCessTaxAmt + highEduCessTaxAmt
						userData.add(""); //11 Total FX
						userData.add(""); //12 Net amount
					}
					
					userData.add((temp[67] == null ? "" : temp[67]));	// 13 Fast Forex No   

					userData.add((temp[36]!=null ? temp[36]:""));  // 14 Bene Bank
					userData.add((temp[55]!=null ? temp[55]:""));  // 15 Bank Branch Name
					userData.add(purposeMap.get(temp[39]) == null ? temp[39] : purposeMap.get(temp[39]));  // 16 Purpose of Transaction
					userData.add((temp[37]!=null ? temp[37]:""));  // 17 Beneficiary Account
					userData.add((temp[38]!=null ? temp[38]:""));  // 18 IFSC 
					userData.add((temp[30]!=null ? temp[30]:"")+" "+(temp[32]!=null ? temp[32]:""));  // 19 Bene Name
					userData.add((temp[40]!=null ? temp[40]:""));  // 20 Beneficiary Address
					userData.add((temp[42]!=null ? temp[42]:""));  // 21 City/Town
					userData.add((temp[43]!=null ? temp[43]:""));  // 22 Postal Code
					userData.add((temp[44]!=null ? temp[44]:""));  // 23 Bene phone
					userData.add((temp[8]!=null ? temp[8]:"")+" "+(temp[9]!=null ? temp[9]:""));  // 24 Remitter Name
					userData.add((temp[63]!=null ? temp[63]:""));  // 25 Remitter Account No
					userData.add((temp[14]!=null ? temp[14]:"")+" "+ (temp[15]!=null ? temp[15]:"")+" "+ (temp[16]!=null ? temp[16]:"")+" "+ (temp[17]!=null ? temp[17]:""));  // 26 Sender Address
					userData.add((temp[18]!=null ? temp[18]:""));  // 27 Town/City
					userData.add((temp[20]!=null ? temp[20]:""));  // 28 State
					userData.add((temp[21]!=null ? temp[21]:""));  // 29 Postal Code
					
					
					if (temp[52]!=null && !temp[52].equals(""))
						idProof = "PP No.: " + temp[52];
					else if (temp[53]!=null && !temp[53].equals(""))
						idProof = "DL No.: " + temp[53];
					else if (temp[54]!=null && !temp[54].equals(""))
						idProof = "NIN No.: " + temp[54];
					else if (temp[71]!=null && !temp[71].equals("") )//added for SIN FOR CA
						idProof = "SIN No.: " + temp[71];
					else  if (temp[73]!=null && !temp[73].equals("") )
						idProof = temp[72] + " : "+temp[73];
					else
						 idProof =  "";
					
					userData.add(idProof);  // 30 National Insurance Number / ID Proof
					userData.add((temp[13]!=null ? temp[13]:""));  // 31 Remitter Phone
					userData.add(bookingDate);  // 32 booking date
					//userData.add(((temp[24]!=null && !temp[24].equalsIgnoreCase("null")) ? df1.format(Double.parseDouble(""+temp[24])) : "0"));  // 33 conversionRate IBR
					userData.add(coverRate.equals("") ? "" : (df1.format(Double.parseDouble(coverRate))));// 33 conversionRate IBR
					userData.add((temp[48]!=null ? temp[48]:""));  // 34 status Code
					
					fee = (temp[68]!=null && temp[69]!=null) ? df2.format(Double.parseDouble(""+temp[68]) + Double.parseDouble(""+temp[69])) : "0";
					userData.add(fee);//35 fee(used in case of CA only)
					userData.add(temp[74]); //36 txn ref no
					
					fileData.add(userData);

				}
				catch (Throwable t)
				{
					Logger.log("Error in getTransactionDebitExcelFileData inner try rgtn:"+rgtn, "DisbursementFileGenerate.java", "DisbursementFileGenerate", t, Logger.CRITICAL, (String)disbursementData.get(4));
					fileData = null;
					break;
				}
			}	
		
		}
		catch (Throwable t)
		{
			Logger.log("Error in getTransactionDebitExcelFileData main try", "DisbursementFileGenerate.java", "DisbursementFileGenerate", t, Logger.CRITICAL, (String)disbursementData.get(4));
			fileData = null;
		}

		userData = null;
		processingDate = null;

		return fileData;		
	}
	
	public ArrayList getTransactionDebitExcelFileDataKKBK(ArrayList disbursementData)
	{

		ArrayList fileData = new ArrayList();
		ArrayList userData = null;

		ArrayList holidayListIN = new ArrayList();

		RGUtil rgUtil = new RGUtil();
		RGUser rgUser = new RGUser();
		
		try
		{
			holidayListIN = rgUser.getHolidays("IN", (String)disbursementData.get(0));
		}
		catch(Throwable t)
		{
			Logger.log("Error in getHolidays", "DisbursementFileGenerate.java", "DisbursementFileGenerate", t, Logger.CRITICAL, (String)disbursementData.get(0));
		}

		DateFormat df = new SimpleDateFormat("dd-MM-yyyy");

		String rgtn = "", sendCurr = "", custAmt = "", nostroAmt = "", bookingDate = "", nostroDate = "",sendCountry = "";
		
		Map<String, String> purposeMap = new HashMap<String, String>();
		purposeMap.put("Family Maintenance", "FAMILY_MAINTENANCE");
		purposeMap.put("Savings Own Account", "TRANSFER_FROM_SELF");
		purposeMap.put("Insurance Premium", "PAYMENTS_FOR_PREMIUM");
		purposeMap.put("Loan Repayment", "EMI_PAYMENTS_FOR_REPAYMENT_OF_LOANS");
		purposeMap.put("Education (Tuition, Boarding etc.)", "TUITION_FEE");
		purposeMap.put("Real Estate Purchase", "PAYMENTS_FOR_PURCHASE_OF_RESIDENTIAL_PROPERTY");
		purposeMap.put("Savings in NRE Account", "TRANSFER_FROM_SELF");
		purposeMap.put("Medical Expenses", "PAYMENT_FOR_MEDICAL_TREATMENT_OF_DEPENDENTS");
		purposeMap.put("Towards Hotel Accommodation", "PAYMENT_TOWARDS_HOTEL_ACCOMODATION");
		purposeMap.put("Travel Expenses", "PAYMENTS_FOR_TRAVEL");		

		try
		{
			for (int i = 0; i < disbursementData.size(); i++)
			{
				String [] temp = (String [])disbursementData.get(i);
				rgtn		= temp[3];
				sendCurr	= temp[5] == null ? "" : temp[5];
				custAmt		= temp[6] == null ? "0" : temp[6];
				nostroAmt	= temp[7] == null ? "0" : temp[7];
				bookingDate = temp[8] == null ? "" : temp[8];
				nostroDate  = temp[9] == null ? "" : temp[9];
				sendCountry	= temp[4] == null ? "" : temp[4];

				try
				{
					if(custAmt.substring(custAmt.indexOf('.')+1, custAmt.length()).length() > 2)
						custAmt = custAmt.substring(0, custAmt.indexOf('.'));

					if(nostroAmt.substring(nostroAmt.indexOf('.')+1, nostroAmt.length()).length() > 2)
						nostroAmt = nostroAmt.substring(0, nostroAmt.indexOf('.'));

					DecimalFormat df1 = new DecimalFormat("0.00");
					DecimalFormat df4 = new DecimalFormat("0.0000");
					DecimalFormat df2 = new DecimalFormat("0");
					custAmt = df1.format(Double.parseDouble(""+custAmt));
					nostroAmt = df1.format(Double.parseDouble(""+nostroAmt));

					if(!nostroDate.equals(""))
					{
						String tempNostroDate = nostroDate.split("-")[2] + "-" + nostroDate.split("-")[1] + "-" + nostroDate.split("-")[0];
						tempNostroDate = rgUtil.calculateProcessingDate(tempNostroDate, -1, false, false, holidayListIN,(String)disbursementData.get(0));
						nostroDate = tempNostroDate.split("-")[2] + "-" + tempNostroDate.split("-")[1] + "-" + tempNostroDate.split("-")[0];
					}

					userData = new ArrayList();

					userData.add(rgtn);				//0	RGTN
					userData.add(bookingDate);		//1 Booking Date
					userData.add(nostroDate);		//2 Nostro Date
					userData.add(sendCurr);			//3 Send Currency
					userData.add(nostroAmt);		//4 Nostro Amount
					userData.add(custAmt);			//5 Customer Amount

					userData.add((temp[11] != null ? temp[11] : "")+" "+(temp[12] != null ? temp[12] : ""));			//6 Remitter Name
					userData.add((temp[21] != null ? temp[21] : "")+" "+(temp[23] != null ? temp[23] : ""));			//7 Beneficiary Name
					
					if(temp[34] != null && temp[34].equals("KOTAK MAHINDRA BANK") || temp[34].equals("ING VYSYA BANK LTD"))
						userData.add("IFT");							//8 Payment Mode 
					else
						userData.add("NEFT");							//8 Payment Mode

					userData.add(purposeMap.get(temp[29]) == null ? (temp[29].replaceAll("\\s+", "_")).toUpperCase() : purposeMap.get(temp[29]));   //9 Purpose
					userData.add((temp[45] != null ? df4.format(Double.parseDouble(""+temp[45])) : "0"));   //10 IBR Rate
					userData.add((temp[32] != null ? df1.format(Double.parseDouble(""+temp[32])) : "0"));   //11 Customer Rate
					userData.add((temp[31] != null ? temp[31] : ""));   //12 Status Code
					userData.add((temp[50] != null ? temp[50] : ""));   //13 Txn Ref No
					userData.add((temp[46] != null ? temp[46] : ""));   //14 Ticket Number
                    userData.add(sendCountry);

					fileData.add(userData);
				}
				catch (Throwable t)
				{
					Logger.log("Error in getTransactionDebitExcelFileDataKKBK inner try rgtn:"+rgtn, "DisbursementFileGenerate.java", "DisbursementFileGenerate", t, Logger.CRITICAL, (String)disbursementData.get(0));
					fileData = null;
					break;
				}
			}
		}
		catch (Throwable t)
		{
			Logger.log("Error in getTransactionDebitExcelFileDataKKBK main try", "DisbursementFileGenerate.java", "DisbursementFileGenerate", t, Logger.CRITICAL, (String)disbursementData.get(0));
			fileData = null;
		}

		userData = null;

		return fileData;
	}

	public ArrayList getDisbursementExcelFileData(ArrayList txnData)
	{
		//ArrayList<Object> params		= new ArrayList<Object>();
		//ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();	
		String groupId = (String)txnData.get(1);
		query.append("	SELECT							    ");
		query.append("		c.rgtn,						    ");//0 
		query.append("		c.sendCountryCode,				    ");//1 
		query.append("		c.sendCurrencyCode,				    ");//2 
		query.append("		c.sendAmount,					    ");//3 
		query.append("		c.sendGroupId,					    ");//4 
		query.append("		c.sendUserId,					    ");//5 
		query.append("		c.sendLoginId,					    ");//6 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(varchar, c.bookingDate, 101)",groupId) + ",		    ");//7 
		query.append("		d.firstName,					    ");//8 
		query.append("		d.lastName,					    ");//9 
		query.append("		d.emailId,					    ");//10
		query.append("		d.telNo,					    ");//11
		query.append("		d.fax,						    ");//12
		query.append("		d.mobile,					    ");//13
		query.append("		REPLACE(REPLACE(d.address1, CHAR(13),' '), CHAR(10),' '),	 ");//14
		query.append("		REPLACE(REPLACE(d.address2, CHAR(13),' '), CHAR(10),' '),	 ");//15
		query.append("		REPLACE(REPLACE(d.address3, CHAR(13),' '), CHAR(10),' '),	 ");//16
		query.append("		d.street,					    ");//17
		query.append("		d.city,						    ");//18
		query.append("		d.countryCode,					    ");//19
		query.append("		d.state,					    	");//20
		query.append("		d.zip,						    	");//21
		query.append("		c.groupTxnFee,					    ");//22
		query.append("		c.custTxnFee,					    ");//23
		query.append("		c.conversionRate,				    ");//24
		query.append("		c.groupTxnSpread,				    ");//25
		query.append("		c.rgTxnSpread,					    ");//26
		query.append("		c.merchTxnSpread,				    ");//27
		query.append("		c.totalspread,					    ");//28
		query.append("		c.receiveModeCode,				    ");//29
		query.append("		c.recvFirstName,				    ");//30
		query.append("		c.recvMiddleName,				    ");//31
		query.append("		c.recvLastName,					    ");//32
		query.append("		c.recvCountryCode,				    ");//33
		query.append("		c.recvCurrencyCode,				    ");//34
		query.append("		f.payAmount,					    ");//35
		query.append("		c.recvBankName,					    ");//36
		query.append("		c.recvAccNumber,				    ");//37
		query.append("		c.recvMicr,					    	");//38
		query.append("		c.fircPurpose,					    ");//39
		query.append("		REPLACE(REPLACE(c.recvAddress, CHAR(13),' '), CHAR(10),' '),	");//40
		query.append("		c.recvState,					    ");//41
		query.append("		c.recvCity,					    	");//42
		query.append("		c.recvPinCode,					    ");//43
		query.append("		c.recvMobileNo,					    ");//44
		query.append("		c.recvEmailId,					    ");//45
		query.append("		g.country,					    	");//46
		query.append("		" + rgUtil.convertDateFormat("CONVERT(varchar, f.payDate, 101)",groupId) + ",   ");//47
		query.append("		f.statusCode,					    ");//48
		query.append("		f.conversionRateApplied,			 ");//49
		query.append("		h.receiveModeDesc,				    ");//50
		query.append("		" + rgUtil.convertDateFormat("CONVERT(varchar, c.bookingDate, 100)",groupId) + ", ");//51
		query.append("		d.passportNo,					    ");//52
		query.append("		d.drivingLicenseNo,				    ");//53
		query.append("		d.nin,						    	");//54
		query.append("		c.recvBankBranch,				    ");//55
		query.append("		c.recvBankCity,					    ");//56
		query.append("		c.recvBankState,				    ");//57
		query.append("		c.recvAccHolderName,				");//58
		query.append("		c.recvIsSameBank,				    ");//59
		query.append("		c.recvNearestLogisticCity,			");//60
		query.append("		f.serviceTaxAmt,				    ");//61
		query.append("		f.eduCessTaxAmt,				    ");//62
		query.append("		CASE						    	");
		query.append("			WHEN c.sendModeCode='WIRE' THEN j.bankBranch");
		query.append("			WHEN c.sendModeCode='IBTR' THEN j.accountNo ");
		query.append("			WHEN c.sendModeCode='CIP' THEN j.accountNo  ");
		query.append("		END 'Bank Branch/Account No',			    	"); //63
		query.append("		CASE						    				");
		query.append("			WHEN c.sendModeCode='WIRE' THEN j.bankName  ");
		query.append("			WHEN c.sendModeCode='IBTR' THEN j.bankName  ");
		query.append("			WHEN c.sendModeCode='CIP' THEN j.bankName   ");
		query.append("		END 'Bank Name',					    		"); //64
		query.append("		f.highEduCessTaxAmt,			    			");//65
		query.append("		t.coverRate,									");//66
		query.append("		t.ticketNo,										");//67
		query.append("		c.groupTxnFee,									");//68
		query.append("		c.custTxnFee,									");//69
		query.append("		c.sendModeCode,									");//70
		query.append("		d.sin,											");//71
		query.append("      d.uniqueIdentifierType,							");//72
		query.append("   	d.uniqueIdentifierValue,						");//73
		query.append("   	c.txnRefNo										"); //74 
		query.append("	FROM							    				");
		query.append("		Transactions c					    			");
		query.append("		LEFT JOIN TxnCipDtls j ON c.rgtn = j.rgtn	    ");
		//query.append("		LEFT JOIN TxnIbtrDtls k ON c.rgtn = k.rgtn	    ");
		//query.append("		LEFT JOIN TxnWireDtls l ON c.rgtn = l.rgtn	    ");
		query.append("		LEFT JOIN TransactionDealRate t ON c.rgtn = t.rgtn,	    ");
		query.append("		Sender d,					    				");
		query.append("		TransactionStatusDetails f,			    		");
		query.append("		Country g,					    				");
		query.append("		ReceiveMode h					    			");
		query.append("	WHERE							    				");
		query.append("								    					");
		query.append("		    c.sendUserId	= d.userId		    		");
		//query.append("		AND c.sendLoginId	= d.loginId		    		");
		query.append("		AND c.sendGroupId	= d.groupId		    		");
		query.append("		AND c.rgtn		= f.rgtn		    			");
		query.append("		AND c.recvCountry	= g.countryCode		    	");
		query.append("		AND c.receiveModeCode	= h.receiveModeCode	    ");
		query.append("		AND f.recordStatus	= 'A'			    		");
		query.append("		AND c.rgtn IN ("+ (String)txnData.get(0) +")   ");

		//params.add((String)txnData.get(txnData.size()-1)); //rgtn
		//paramTypes.add(0);

		try
		{
			//Logger.log("getDisbursementExcelFileData query : "+query + " \n params : " +params , "CreateDisbursementFile.java", "CreateDisbursementFile", null, Logger.INFO);
			//result = repository.getRepositoryItems(query, params, paramTypes);
			result = repository.getRepositoryItems(query, (String)txnData.get(1));

		}
		catch(Throwable t)
		{
			result = null;
			Logger.log("Error in getDisbursementExcelFileData()", "DisbursementFileGenerate.java", "DisbursementFileGenerate", t, Logger.CRITICAL, (String)txnData.get(1));
		}
		finally
		{
			//params 		= null;
			//paramTypes 	= null;		
			query 		= null;
		}
		
		return result;
	}
	
	
	public ArrayList getDisbursementExcelFileDataPull(ArrayList txnData, ArrayList userData)
	{
		
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result				= new ArrayList();	
		String groupId =  (String)txnData.get(1);
		query.append("	SELECT							    ");
		query.append("		c.rgtn,						    ");//0 
		query.append("		c.sendCountryCode,				    ");//1 
		query.append("		c.sendCurrencyCode,				    ");//2 
		query.append("		c.sendAmount,					    ");//3 
		query.append("		c.sendGroupId,					    ");//4 
		query.append("		c.sendUserId,					    ");//5 
		query.append("		c.sendLoginId,					    ");//6 
		query.append("		" + rgUtil.convertDateFormat("CONVERT(varchar, c.bookingDate, 101)",groupId) + ",		    ");//7 
		query.append("		d.firstName,					    ");//8 
		query.append("		d.lastName,					    ");//9 
		query.append("		d.emailId,					    ");//10
		query.append("		d.telNo,					    ");//11
		query.append("		d.fax,						    ");//12
		query.append("		d.mobile,					    ");//13
		query.append("		REPLACE(REPLACE(d.address1, CHAR(13),' '), CHAR(10),' '),	 ");//14
		query.append("		REPLACE(REPLACE(d.address2, CHAR(13),' '), CHAR(10),' '),	 ");//15
		query.append("		REPLACE(REPLACE(d.address3, CHAR(13),' '), CHAR(10),' '),	 ");//16
		query.append("		d.street,					    ");//17
		query.append("		d.city,						    ");//18
		query.append("		d.countryCode,					    ");//19
		query.append("		d.state,					    	");//20
		query.append("		d.zip,						    	");//21
		query.append("		c.groupTxnFee,					    ");//22
		query.append("		c.custTxnFee,					    ");//23
		query.append("		c.conversionRate,				    ");//24
		query.append("		c.groupTxnSpread,				    ");//25
		query.append("		c.rgTxnSpread,					    ");//26
		query.append("		c.merchTxnSpread,				    ");//27
		query.append("		c.totalspread,					    ");//28
		query.append("		c.receiveModeCode,				    ");//29
		query.append("		c.recvFirstName,				    ");//30
		query.append("		c.recvMiddleName,				    ");//31
		query.append("		c.recvLastName,					    ");//32
		query.append("		c.recvCountryCode,				    ");//33
		query.append("		c.recvCurrencyCode,				    ");//34
		query.append("		f.payAmount,					    ");//35
		query.append("		c.recvBankName,					    ");//36
		query.append("		c.recvAccNumber,				    ");//37
		query.append("		c.recvMicr,					    	");//38
		query.append("		c.fircPurpose,					    ");//39
		query.append("		REPLACE(REPLACE(c.recvAddress, CHAR(13),' '), CHAR(10),' '),	");//40
		query.append("		c.recvState,					    ");//41
		query.append("		c.recvCity,					    	");//42
		query.append("		c.recvPinCode,					    ");//43
		query.append("		c.recvMobileNo,					    ");//44
		query.append("		c.recvEmailId,					    ");//45
		query.append("		g.country,					    	");//46
		query.append("		" + rgUtil.convertDateFormat("CONVERT(varchar, f.payDate, 101)",groupId) + ",   ");//47
		query.append("		f.statusCode,					    ");//48
		query.append("		f.conversionRateApplied,			 ");//49
		query.append("		h.receiveModeDesc,				    ");//50
		query.append("		" + rgUtil.convertDateFormat("CONVERT(varchar, c.bookingDate, 100)",groupId) + ", ");//51
		query.append("		d.passportNo,					    ");//52
		query.append("		d.drivingLicenseNo,				    ");//53
		query.append("		d.nin,						    	");//54
		query.append("		c.recvBankBranch,				    ");//55
		query.append("		c.recvBankCity,					    ");//56
		query.append("		c.recvBankState,				    ");//57
		query.append("		c.recvAccHolderName,				");//58
		query.append("		c.recvIsSameBank,				    ");//59
		query.append("		c.recvNearestLogisticCity,			");//60
		query.append("		f.serviceTaxAmt,				    ");//61
		query.append("		f.eduCessTaxAmt,				    ");//62
		query.append("		j.accountNo,						");
		query.append("		j.bankName,						    ");
		query.append("		f.highEduCessTaxAmt,			    			");//65
		query.append("		t.coverRate,									");//66
		query.append("		t.ticketNo,										");//67
		query.append("		c.groupTxnFee,									");//68
		query.append("		c.custTxnFee,									");//69
		query.append("		c.sendModeCode,									");//70
		query.append("		d.sin,											");//71
		query.append("      d.uniqueIdentifierType,							");//72
		query.append("   	d.uniqueIdentifierValue,						");//73
		query.append("   	c.txnRefNo										");//74 
		query.append("	FROM							    				");
		query.append("		Transactions c					    			");
		query.append("		LEFT JOIN TransactionDealRate t ON c.rgtn = t.rgtn,	    ");
		query.append("		TxnAchDtls j,				    				");
		query.append("		Sender d,					    				");
		query.append("		TransactionStatusDetails f,			    		");
		query.append("		Country g,					    				");
		query.append("		ReceiveMode h					    			");
		query.append("	WHERE							    				");
		query.append("		    c.sendUserId	= d.userId		    		");
		//query.append("		AND c.sendLoginId	= d.loginId		    		");
		query.append("		AND c.sendGroupId	= d.groupId		    		");
		query.append("		AND c.rgtn			= j.rgtn		    		");
		query.append("		AND c.rgtn		= f.rgtn		    			");
		query.append("		AND c.recvCountry	= g.countryCode		    	");
		query.append("		AND c.receiveModeCode	= h.receiveModeCode	    ");
		query.append("		AND f.recordStatus	= 'A'			    		");
		query.append("		AND c.rgtn IN ("+ (String)txnData.get(0) +")	");
		query.append("		AND c.sendModeCode	= ?				    		");

		params.add((String)userData.get(3)); //send mode
		paramTypes.add(0);

		try
		{
			//Logger.log("getDisbursementExcelFileData query : "+query + " \n params : " +params , "CreateDisbursementFile.java", "CreateDisbursementFile", null, Logger.INFO);
			//result = repository.getRepositoryItems(query, params, paramTypes);
			result = repository.getRepositoryItems(query, params, paramTypes, (String)txnData.get(1));

		}
		catch(Throwable t)
		{
			result = null;
			Logger.log("Error in getDisbursementExcelFileDataPull()", "DisbursementFileGenerate.java", "DisbursementFileGenerate", t, Logger.CRITICAL, (String)txnData.get(1));
		}
		finally
		{
			//params 		= null;
			//paramTypes 	= null;		
			query 		= null;
		}
		
		return result;
	}
	
	public ArrayList getDisbursementExcelFileDataKKBK(ArrayList fileGenerateInfo)
	{
		StringBuffer query = new StringBuffer();
		ArrayList result = new ArrayList();	
		String groupId = (String)fileGenerateInfo.get(1);
		query.append(" SELECT								 ");
		query.append("		a.sendGroupId,					 ");	//0
		query.append("		a.sendLoginId,					 ");
		query.append("		a.sendUserId,					 ");
		query.append("		a.rgtn,							 ");
		query.append("		a.sendCountryCode,				 ");
		query.append("		a.sendCurrencyCode,				 ");	//5
		query.append("		a.sendAmount,					 ");
		query.append("		f.amount,						 ");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(varchar, a.bookingDate, 105)",groupId) + " bookingDate,");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(varchar, f.authorizedDate, 105)",groupId) + " authorizedDate,   ");
		query.append("		" + rgUtil.convertDateFormat("CONVERT(varchar, c.payDate, 105)",groupId) + " payDate,	 ");	//10
		query.append("		b.firstName,					 ");
		query.append("		b.lastName,						 ");
		query.append("		a.groupTxnFee,					 ");
		query.append("		a.custTxnFee,					 ");
		query.append("		a.conversionRate,				 ");	//15
		query.append("		a.groupTxnSpread,				 ");
		query.append("		a.rgTxnSpread,					 ");
		query.append("		a.merchTxnSpread,				 ");
		query.append("		a.totalspread,					 ");
		query.append("		a.receiveModeCode,				 ");	//20
		query.append("		a.recvFirstName,				 ");
		query.append("		a.recvMiddleName,				 ");
		query.append("		a.recvLastName,					 ");
		query.append("		a.recvCountryCode,				 ");
		query.append("		a.recvCurrencyCode,				 ");	//25
		query.append("		c.payAmount,					 ");
		query.append("		a.recvAccNumber,				 ");
		query.append("		a.recvMicr,						 ");
		query.append("		a.fircPurpose,					 ");
		query.append("		d.country,						 ");	//30
		query.append("		c.statusCode,					 ");
		query.append("		c.conversionRateApplied,		 ");
		query.append("		e.receiveModeDesc,				 ");
		query.append("		a.recvBankName,					 ");
		query.append("		a.recvBankBranch,				 ");	//35
		query.append("		a.recvBankCity,					 ");
		query.append("		a.recvBankState,				 ");
		query.append("		a.recvAccHolderName,			 ");
		query.append("		a.recvNearestLogisticCity,		 ");
		query.append("		c.serviceTaxAmt,				 ");	//40
		query.append("		c.eduCessTaxAmt,				 ");
		query.append("		CASE							 ");
		query.append("			WHEN a.sendModeCode='WIRE' THEN g.bankBranch ");
		query.append("			WHEN a.sendModeCode='IBTR' THEN g.accountNo  ");
		query.append("			WHEN a.sendModeCode='CIP' THEN g.accountNo   ");
		query.append("		END 'Bank Branch/Account No',	 ");
		query.append("		CASE							 ");
		query.append("			WHEN a.sendModeCode='WIRE' THEN g.bankName ");
		query.append("			WHEN a.sendModeCode='IBTR' THEN g.bankName ");
		query.append("			WHEN a.sendModeCode='CIP' THEN g.bankName  ");
		query.append("		END 'Bank Name',				 ");
		query.append("		c.highEduCessTaxAmt,			 ");
		query.append("		j.coverRate,					 ");	//45
		query.append("		j.ticketNo,						 ");
		query.append("		a.groupTxnFee,					 ");
		query.append("		a.custTxnFee,					 ");
		query.append("		a.sendModeCode,					 ");
		query.append("		a.txnRefNo						 ");	//50
		query.append(" FROM									 ");
		query.append("		Transactions a LEFT JOIN TxnCipDtls g ON a.rgtn = g.rgtn	 ");
		//query.append("		LEFT JOIN TxnIbtrDtls h ON a.rgtn = h.rgtn	 ");
		//query.append("		LEFT JOIN TxnWireDtls i ON a.rgtn = i.rgtn	 ");
		query.append("		LEFT JOIN TransactionDealRate j ON a.rgtn = j.rgtn ");
		query.append("		LEFT JOIN TxnAmtCollectionStatusDetails f ON a.rgtn = f.rgtn, ");
		query.append("		Sender b,						 ");
		query.append("		TransactionStatusDetails c,		 ");
		query.append("		Country d,						 ");
		query.append("		ReceiveMode e					 ");
		query.append(" WHERE								 ");
		query.append("		a.sendUserId = b.userId			 ");
		//query.append(" AND	a.sendLoginId = b.loginId		 ");
		query.append(" AND	a.sendGroupId = b.groupId		 ");
		query.append(" AND	a.rgtn = c.rgtn					 ");
		query.append(" AND	a.recvCountry = d.countryCode	 ");
		query.append(" AND	a.receiveModeCode = e.receiveModeCode		 ");
//		query.append(" AND	a.rgtn = f.rgtn					 ");
		query.append(" AND	c.recordStatus = 'A'			 ");
		query.append(" AND	a.rgtn IN ("+ (String)fileGenerateInfo.get(0) +")	 ");

		try
		{
			result = repository.getRepositoryItems(query, (String)fileGenerateInfo.get(1));
		}
		catch(Throwable t)
		{
			result = null;
			Logger.log("Error in getDisbursementExcelFileDataKKBK", "DisbursementFileGenerate.java", "DisbursementFileGenerate", t, Logger.CRITICAL, (String)fileGenerateInfo.get(1));
		}
		finally
		{
			query 		= null;
		}

		return result;
	}
	
	public ArrayList calculateServiceTax(String groupId, String sendCountryCode, String sendCurrencyCode, String recvCountryCode, String recvCurrencyCode, String amountINR)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 			= new StringBuffer();
		ArrayList result		= new ArrayList();	
		ArrayList<String []> serviceTaxInfo = new ArrayList<String []>();
		
		query.append(" SELECT								");  
		query.append("		roleId,							"); //0   
		query.append("		rangeFrom,						");       
		query.append("		rangeTo,						");       
		query.append("		compoundType,					");       
		query.append("		defaultServTaxFlat,				");       
		query.append("		servTax,						"); //5   
		query.append("		servTaxFlatPercFlag,			");       
		query.append("		eduCessTax,						");       
		query.append("		eduCessFlatPercFlag,			");       
		query.append("		highEduCessTax,					");       
		query.append("		highEduCessFlatPercFlag,		"); //10  
		query.append("		maxServTaxAllowed,				"); //11  
		query.append("		maxServTaxAllowedApplicable		");       
		query.append(" FROM 								"); 
		query.append(" 		GroupServiceTaxBreakUp			"); 
		query.append(" WHERE 							"); 
		query.append("		groupId				= ?		"); 
		query.append(" AND	recordStatus		= 'A'	");
		query.append(" AND	sendCountryCode		= ?		");
		query.append(" AND	sendCurrencyCode	= ?		");
		query.append(" AND	recvCountryCode		= ?		");
		query.append(" AND	recvCurrencyCode	= ?		");
		query.append(" AND	isActive			= 'Y'	");
		query.append(" AND  "+amountINR+" between rangeFrom and rangeTo	  ");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(sendCountryCode);
		paramTypes.add(0);
		params.add(sendCurrencyCode);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		//params.add(amountINR);
		//paramTypes.add(0);

		try
		{			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);

			if(result != null && result.size() > 0)
			{
				String servTax = "", eduCess = "", higherEduCess = "", totalEduCess = "", computedServTax = "", defaultFlatServTax = "", payAmtMinusLowerLimit = "", maxServTaxAllowed = "", lowerLimt = "" ;
				double servTaxD = 0.0d, eduCessD = 0.0d, higherEduCessD = 0.0d, computedServTaxD = 0.0d, defaultFlatServTaxD = 0.0d, payAmtMinusLowerLimitD = 0.0d, maxServTaxAllowedD = 0.0d, lowerLimtD = 0.0d;
				double servTaxAmtD = 0.0d, eduCessAmtD = 0.0d, higherEduCessAmtD = 0.0d, payAmountBeforeTaxD = 0.0d, payAmountD = 0.0d;
				String destPayAmtStr = "", servTaxFlatPercFlag = "", eduCessFlatPercFlag = "", highEduCessFlatPercFlag = "", maxServTaxAllowedApplicable = "", compoundType = "",servTaxAmt = "0", eduCessTaxAmt = "0", highEduCessTaxAmt = "0";
				
				payAmountBeforeTaxD		= Double.parseDouble("" + amountINR);

				String[] serviceTaxArr = (String[]) result.get(0);

				lowerLimt				= serviceTaxArr[1] == null ? "" :	serviceTaxArr[1];
				compoundType			= serviceTaxArr[3] == null ? "" :	serviceTaxArr[3];
				defaultFlatServTax		= serviceTaxArr[4] == null ? "" :	serviceTaxArr[4];
				servTax					= serviceTaxArr[5] == null ? "" :	serviceTaxArr[5];
				servTaxFlatPercFlag		= serviceTaxArr[6] == null ? "" :	serviceTaxArr[6];
				eduCess					= serviceTaxArr[7] == null ? "" :	serviceTaxArr[7];
				eduCessFlatPercFlag		= serviceTaxArr[8] == null ? "" :	serviceTaxArr[8];
				higherEduCess			= serviceTaxArr[9] == null ? "" :	serviceTaxArr[9];
				highEduCessFlatPercFlag	= serviceTaxArr[10] == null ? "" :	serviceTaxArr[10];
				maxServTaxAllowed		= serviceTaxArr[11] == null ? "" :	serviceTaxArr[11];
				maxServTaxAllowedApplicable = serviceTaxArr[12] == null ? "" : serviceTaxArr[12];

				//Logger.log("inside result fro rgtn : " + rgtn + "\nlowerLimt : "+lowerLimt + "\ncompoundType : "+compoundType + "\ndefaultFlatServTax : "+defaultFlatServTax + "\nservTax : "+servTax + "\nservTaxFlatPercFlag : "+servTaxFlatPercFlag + "\neduCess : "+eduCess + "\neduCessFlatPercFlag : "+eduCessFlatPercFlag + "\nhigherEduCess : "+higherEduCess + "\nhighEduCessFlatPercFlag : "+highEduCessFlatPercFlag + "\nmaxServTaxAllowed : "+maxServTaxAllowed + "\nmaxServTaxAllowedApplicable : "+maxServTaxAllowedApplicable, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);

				defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
				servTaxD			= Double.parseDouble(servTax);
				eduCessD			= Double.parseDouble(eduCess);
				higherEduCessD		= Double.parseDouble(higherEduCess);
				defaultFlatServTaxD	= Double.parseDouble(defaultFlatServTax);
				lowerLimtD			= Double.parseDouble(lowerLimt);

				if(maxServTaxAllowedApplicable.equals("Y"))
					maxServTaxAllowedD = Double.parseDouble(maxServTaxAllowed);

				if(servTaxFlatPercFlag.equals("P") && compoundType.equals("OR"))
				{
					payAmtMinusLowerLimitD	= payAmountBeforeTaxD;
					computedServTaxD		= servTaxD * payAmtMinusLowerLimitD;
					servTaxAmtD				= defaultFlatServTaxD > computedServTaxD ? defaultFlatServTaxD : computedServTaxD;
				}
				else if(servTaxFlatPercFlag.equals("P") && compoundType.equals("AND"))
				{
					payAmtMinusLowerLimitD	= payAmountBeforeTaxD - (lowerLimtD - 1);
					computedServTaxD		= servTaxD * payAmtMinusLowerLimitD;
					servTaxAmtD				= defaultFlatServTaxD + computedServTaxD;
				}
				else if(servTaxFlatPercFlag.equals("F") && compoundType.equals("OR"))
				{
					//payAmtMinusLowerLimitD  = payAmountBeforeTaxD;
					computedServTaxD  = servTaxD;
					servTaxAmtD		  = defaultFlatServTaxD > computedServTaxD ? defaultFlatServTaxD : computedServTaxD;
				}
				else if(servTaxFlatPercFlag.equals("F") && compoundType.equals("AND"))
				{
					//payAmtMinusLowerLimitD  = payAmountBeforeTaxD - (lowerLimtD - 1);
					computedServTaxD  = servTaxD;
					servTaxAmtD		  = defaultFlatServTaxD + computedServTaxD;
				}

				DecimalFormat df = new DecimalFormat("0.00");

				if(maxServTaxAllowedApplicable.equals("Y"))
					servTaxAmtD = servTaxAmtD > maxServTaxAllowedD ? maxServTaxAllowedD : servTaxAmtD;

				servTaxAmt	= df.format(servTaxAmtD);
				servTaxAmtD	= Double.parseDouble(servTaxAmt);

				if(eduCessFlatPercFlag.equals("P"))
					eduCessAmtD = eduCessD * servTaxAmtD;
				else if(eduCessFlatPercFlag.equals("F"))
					eduCessAmtD = eduCessD;

				eduCessTaxAmt = df.format(eduCessAmtD);
				eduCessAmtD = Double.parseDouble(eduCessTaxAmt);

				if(highEduCessFlatPercFlag.equals("P"))
					higherEduCessAmtD = higherEduCessD * servTaxAmtD;
				else if(highEduCessFlatPercFlag.equals("F"))
					higherEduCessAmtD = higherEduCessD;

				highEduCessTaxAmt = df.format(higherEduCessAmtD);
				higherEduCessAmtD = Double.parseDouble(highEduCessTaxAmt);
				
				totalEduCess = "" + Math.round(eduCessAmtD + higherEduCessAmtD);
			/*	
				payAmountD = payAmountBeforeTaxD - (Double.parseDouble("" + Math.round(servTaxAmtD)) + Double.parseDouble("" + totalEduCess));
				payAmountBeforeTaxD = Math.round(payAmountD);
			*/	
				//Logger.log("TransactionReconciliation Maker inside calculateReceivingAmount  groupId : " + groupId + " higherEduCessAmtD : " + higherEduCessAmtD + " eduCessAmtD : " + eduCessAmtD +  " totalEduCess : " + totalEduCess + " servTaxAmtD : " + servTaxAmtD + "  amountINR : " + amountINR, "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO);
				
				String[] finalData = {String.valueOf(servTaxAmtD), totalEduCess};

				serviceTaxInfo.add(finalData);
			}
			else
			{
				Logger.log("result not defined for rgtn : ", "TransactionReconciliation.java", "TransactionReconciliation", null, Logger.INFO,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getGroupServiceTaxBreakUpDetails", "GroupServiceTaxBreakUp.java", "GroupServiceTaxBreakUp", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			params     	= null;
			paramTypes 	= null;
			query 		= null;
			result 		= null;
		}		
		return serviceTaxInfo;
	}

}
