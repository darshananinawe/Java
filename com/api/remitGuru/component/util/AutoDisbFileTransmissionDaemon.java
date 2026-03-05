package com.api.remitGuru.component.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.util.function.Predicate;
import org.json.JSONObject;
import java.util.Date;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.EventHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.math.BigDecimal;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSession;
import java.security.Security;
import java.net.URL;
import java.net.URLConnection;
import java.security.*;
import java.security.cert.*;
import java.security.SecureRandom;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.api.remitGuru.component.util.dao.SQLRepository;




public class AutoDisbFileTransmissionDaemon {

	SQLRepository repository;
	
	RGUtil rgUtil = new RGUtil();
	
	public AutoDisbFileTransmissionDaemon() {
		repository = new SQLRepository();
	}

	public ArrayList getAgentCommissionDefinationTableData(String groupId, ArrayList transactionsData, String commissionType, String definationRule)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  
			String transactionDate = Optional.ofNullable((String) transactionsData.get(11)).orElse("");
			
			selectQry.append(" SELECT 												");
			selectQry.append("		commissionStructure,							");//0
			selectQry.append("		commissionOn,									");//1
			selectQry.append("		share,											");//2
			selectQry.append("		shareType,										");//3
			selectQry.append("		shareCurrencyCode,								");//4
			selectQry.append("		parentAgencyShare,								");//5
			selectQry.append("		remitType										");//6
			selectQry.append(" FROM													");
			selectQry.append(" 	 	AgentCommissionShareRuleDtls					");
			selectQry.append(" WHERE  												");
			selectQry.append("		groupid = ?										");
			selectQry.append(" AND commissionStructure = 'PER_TRANSACTION'			");
			selectQry.append(" AND ISACTIVE='Y'										");
			selectQry.append(" AND remitType = 'SEND'								");
			selectQry.append(" AND receiveModeCode = ?								");
			selectQry.append(" AND agencyId = ?										");
			selectQry.append(" AND recvCountryCode = ?								");
			selectQry.append(" AND recvCurrencyCode = ?								");
			selectQry.append(" AND sendCountryCode = ?								");
			selectQry.append(" AND sendCurrencyCode = ?								");
			selectQry.append(" AND roleid = ?										");
			
			if(!"".equalsIgnoreCase(transactionDate)) {
				selectQry.append(" AND CONVERT(date,?, 126) >= CONVERT(date,effectiveDate, 126)					");
			}
			selectQry.append(" AND ? BETWEEN rangeFrom AND rangeTo				");
			selectQry.append(" AND commissionOn = ?								");
			//selectQry.append(" AND AGENCYTYPEID = (Select AGENCYTYPEID from AGENCYMASTER where agencyId=?)		");

			params.add(groupId);
			paramTypes.add(0);
			params.add((String)transactionsData.get(0));
			paramTypes.add(0);
			if("Both".equalsIgnoreCase(definationRule))
			{
				params.add((String)transactionsData.get(1));
				paramTypes.add(0);
				params.add((String)transactionsData.get(5));
				paramTypes.add(0);
				params.add((String)transactionsData.get(6));
				paramTypes.add(0);
			}
			else if("SpecificAgency".equalsIgnoreCase(definationRule))
			{
				params.add((String)transactionsData.get(1));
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
				params.add((String)transactionsData.get(5));
				paramTypes.add(0);
				params.add((String)transactionsData.get(6));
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
			
			params.add((String)transactionsData.get(3));
			paramTypes.add(0);
			params.add((String)transactionsData.get(4));
			paramTypes.add(0);
			params.add((String)transactionsData.get(7));
			paramTypes.add(0);
			
			if(!"".equalsIgnoreCase(transactionDate)) {
				params.add((String)transactionsData.get(11)); paramTypes.add(0);
			}
			
			params.add((String)transactionsData.get(12));
			paramTypes.add(0);
			params.add(commissionType);
			paramTypes.add(0);
			/* params.add((String)transactionsData.get(1));
			paramTypes.add(0); */

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getAgentCommissionDefinationTableData selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getAgentCommissionDefinationTableData inner", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgentCommissionDefinationTableData outer", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getRecvAgentCommissionDefinationTableData(String groupId, ArrayList transactionsData, String commissionType, String definationRule)
	{
		ArrayList<Object> params        = new ArrayList<Object>();
		ArrayList<Integer> paramTypes   = new ArrayList<Integer>();
		StringBuffer selectQry          = new StringBuffer();
		ArrayList result                = new ArrayList();

		try
		{  
			selectQry.append(" SELECT TOP 1											");
			selectQry.append("		commissionStructure,							");//0
			selectQry.append("		commissionOn,									");//1
			selectQry.append("		share,											");//2
			selectQry.append("		shareType,										");//3
			selectQry.append("		shareCurrencyCode,								");//4
			selectQry.append("		parentAgencyShare,								");//5
			selectQry.append("		remitType										");//6
			selectQry.append(" FROM													");
			selectQry.append(" 	 	AgentCommissionShareRuleDtls					");
			selectQry.append(" WHERE  												");
			selectQry.append("		groupid = ?										");
			selectQry.append(" AND commissionStructure = 'PER_TRANSACTION'			");
			selectQry.append(" AND ISACTIVE='Y'										");
			selectQry.append(" AND remitType = 'RECV'								");
			selectQry.append(" AND receiveModeCode = ?								");
			selectQry.append(" AND agencyId = ?										");
			selectQry.append(" AND sendCountryCode = ?								");
			selectQry.append(" AND sendCurrencyCode = ?								");
			selectQry.append(" AND recvCountryCode = ?								");
			selectQry.append(" AND recvCurrencyCode = ?								");
			selectQry.append(" AND roleid = ?										");
			selectQry.append(" AND CONVERT(date,?, 126) >= CONVERT(date,effectiveDate, 126)					");
			selectQry.append(" AND ? BETWEEN rangeFrom AND rangeTo				");
			selectQry.append(" AND commissionOn = ?								");
			//selectQry.append(" AND AGENCYTYPEID = (Select AGENCYTYPEID from AGENCYMASTER where agencyId=?)		");

			params.add(groupId);
			paramTypes.add(0);
			params.add((String)transactionsData.get(0));
			paramTypes.add(0);
			if("Both".equalsIgnoreCase(definationRule))
			{
				params.add((String)transactionsData.get(2));
				paramTypes.add(0);
				params.add((String)transactionsData.get(3));
				paramTypes.add(0);
				params.add((String)transactionsData.get(4));
				paramTypes.add(0);
			}
			else if("SpecificAgency".equalsIgnoreCase(definationRule))
			{
				params.add((String)transactionsData.get(2));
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
				params.add((String)transactionsData.get(3));
				paramTypes.add(0);
				params.add((String)transactionsData.get(4));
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
			
			params.add((String)transactionsData.get(5));
			paramTypes.add(0);
			params.add((String)transactionsData.get(6));
			paramTypes.add(0);
			params.add((String)transactionsData.get(7)); //date
			paramTypes.add(0);
			params.add((String)transactionsData.get(11));
			paramTypes.add(0);
			params.add((String)transactionsData.get(13));
			paramTypes.add(0);
			params.add(commissionType);
			paramTypes.add(0);
			/* params.add((String)transactionsData.get(2));
			paramTypes.add(0); */

			try
			{
				result = repository.getRepositoryItems(selectQry, params, paramTypes, groupId);
				Logger.log(" getRecvAgentCommissionDefinationTableData selectQry : " + selectQry + "\n params : " + params + "\n result : " + result.size() , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
			}
			catch (Throwable t)
			{
				Logger.log("Error in getRecvAgentCommissionDefinationTableData inner", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getRecvAgentCommissionDefinationTableData outer", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
		}
		finally
		{
			params 		= null;
			paramTypes 	= null;
			selectQry 	= null;
		}
		return result;
	}
	
	public ArrayList getRecvAgentCommData(String groupId,String temp1[])
	{
		ArrayList commissionResult = new ArrayList();
		ArrayList transactionsData = new ArrayList();
		ArrayList commissionTypeData = new ArrayList();
		commissionTypeData.add("SERVICECHARGE");
		commissionTypeData.add("ADDITIONALSERVICECHARGE");
		commissionTypeData.add("FXGAIN");
		
		String commissionStructure = "", commissionOn = "", share = "0", shareType = "", shareCurrencyCode = "", parentAgencyShare = "0", remitType = "";
		
		String receiveModeCode = "", agencyId = "", processingPartner = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", enteredAmount = "", recvAmount = "", bookingDate = "", sendRoleId = "", groupTxnFee = "", custTxnFee = "", totalspread = "", feeFlatPercFlag = "", amountToChargedOn = "0";
		
		double commissonSubAgentSERVICECHARGE=0.0,commissonParentAgentSERVICECHARGE=0.0,commissonSubAgentAdditionalSERVICECHARGE=0.0,commissonParentAgentAdditionalSERVICECHARGE=0.0;
		
		receiveModeCode			= (temp1[19]  == null) ? ""  :temp1[19];
		agencyId				= (temp1[65]  == null) ? ""  :temp1[65];
		processingPartner		= (temp1[44]  == null) ? ""  :temp1[44];
		sendCountryCode			= (temp1[7]  == null) ? ""  :temp1[7];
		sendCurrencyCode 		= (temp1[8]  == null) ? ""  :temp1[8];
		recvCountryCode			= (temp1[15]  == null) ? ""  :temp1[15];
		recvCurrencyCode		= (temp1[16]  == null) ? ""  :temp1[16];
		enteredAmount			= (temp1[42]  == null) ? ""  :temp1[42];
		recvAmount				= (temp1[17]  == null) ? ""  :temp1[17];
		bookingDate				= (temp1[10]  == null) ? ""  :temp1[10];
		sendRoleId				= (temp1[100] == null) ? ""  :temp1[100];
		groupTxnFee				= (temp1[56] == null) ? "0"  :temp1[56];
		custTxnFee				= (temp1[57] == null) ? ""  :temp1[57];
		totalspread				= (temp1[54] == null) ? ""  :temp1[54];
		feeFlatPercFlag			= (temp1[99] == null) ? ""  :temp1[99];
		
		Logger.log("Send Section : \n receiveModeCode : " + receiveModeCode + "\n agencyId : " + agencyId + "\n processingPartner : " + processingPartner + "\n sendCountryCode : " + sendCountryCode + "\n sendCurrencyCode : " + sendCurrencyCode + "\n recvCountryCode : " + recvCountryCode + "\n recvCurrencyCode : " + recvCurrencyCode + "\n enteredAmount : " + enteredAmount + "\n recvAmount : " + recvAmount + "\n bookingDate : " + bookingDate + "\n sendRoleId : " + sendRoleId + "\n groupTxnFee : " + groupTxnFee + "\n custTxnFee : " + custTxnFee + "\n totalspread : " + totalspread + "\n feeFlatPercFlag : " + feeFlatPercFlag, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
		
		transactionsData.add(receiveModeCode);
		transactionsData.add(agencyId);
		transactionsData.add(processingPartner);
		transactionsData.add(sendCountryCode);
		transactionsData.add(sendCurrencyCode);
		transactionsData.add(recvCountryCode);
		transactionsData.add(recvCurrencyCode);
		transactionsData.add(sendRoleId);
		transactionsData.add(groupTxnFee);
		transactionsData.add(custTxnFee);
		transactionsData.add(totalspread);
		transactionsData.add(bookingDate);
		transactionsData.add(enteredAmount);
		transactionsData.add(recvAmount);
		transactionsData.add(feeFlatPercFlag);
		
		try
		{
			
		for(int i=0;i<commissionTypeData.size();i++)
		{
			if("P".equalsIgnoreCase(feeFlatPercFlag))
			{
				Logger.log("recv Section : \n Charges in Percentage  calculation :  " + groupTxnFee + "\n custTxnFee : " + custTxnFee, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				groupTxnFee = String.valueOf((Double.parseDouble(enteredAmount) * Double.parseDouble(groupTxnFee))/100);
				custTxnFee = String.valueOf((Double.parseDouble(enteredAmount) * Double.parseDouble(custTxnFee))/100);
				Logger.log("recv  Section : \n Charges in Percentage  calculation :  " + groupTxnFee + "\n custTxnFee : " + custTxnFee, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
			}
			
			// For All AGENCYID and All CountryCurrency
			ArrayList getAgentCommissionDefinationForAllRes = new ArrayList();
			try
			{
				getAgentCommissionDefinationForAllRes = getRecvAgentCommissionDefinationTableData(groupId, transactionsData, (String)commissionTypeData.get(i),"All");
				Logger.log("getAgentCommissionDefinationForAllRes :  " + getAgentCommissionDefinationForAllRes.size(), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getAgentCommissionDefinationForAllRes ", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
			}
			
			if(getAgentCommissionDefinationForAllRes != null && getAgentCommissionDefinationForAllRes.size() > 0)
			{
				for(int a=0;a<getAgentCommissionDefinationForAllRes.size();a++)
				{
					commissionStructure = ""; commissionOn = ""; share = ""; shareType = ""; shareCurrencyCode = ""; parentAgencyShare = ""; remitType = "";					
					String [] temp13			= (String [])getAgentCommissionDefinationForAllRes.get(a);
					commissionStructure			= (temp13[0]  == null) ? ""  :temp13[0];
					commissionOn				= (temp13[1]  == null) ? ""  :temp13[1];
					share						= (temp13[2]  == null) ? "0"  :temp13[2];
					shareType					= (temp13[3]  == null) ? ""  :temp13[3];
					shareCurrencyCode 			= (temp13[4]  == null) ? ""  :temp13[4];
					parentAgencyShare			= (temp13[5]  == null) ? "0"  :temp13[5];
					remitType					= (temp13[6]  == null) ? ""  :temp13[6];
				}
			}
				
			// For All AGENCYID and Specific CountryCurrency
			ArrayList getAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

			try
			{
				getAgentCommissionDefinationForSpecificCntCurrRes = getRecvAgentCommissionDefinationTableData(groupId, transactionsData, (String)commissionTypeData.get(i),"SpecificCountryCurrency");
				Logger.log("getAgentCommissionDefinationForSpecificCntCurrRes :  " + getAgentCommissionDefinationForSpecificCntCurrRes.size(), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
			}

			if(getAgentCommissionDefinationForSpecificCntCurrRes != null && getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
			{
				for(int l=0;l<getAgentCommissionDefinationForSpecificCntCurrRes.size();l++)
				{
					commissionStructure = ""; commissionOn = ""; share = ""; shareType = ""; shareCurrencyCode = ""; parentAgencyShare = ""; remitType = "";
					
					String [] temp12			= (String [])getAgentCommissionDefinationForSpecificCntCurrRes.get(l);
					commissionStructure			= (temp12[0]  == null) ? ""  :temp12[0];
					commissionOn				= (temp12[1]  == null) ? ""  :temp12[1];
					share						= (temp12[2]  == null) ? "0"  :temp12[2];
					shareType					= (temp12[3]  == null) ? ""  :temp12[3];
					shareCurrencyCode 			= (temp12[4]  == null) ? ""  :temp12[4];
					parentAgencyShare			= (temp12[5]  == null) ? "0"  :temp12[5];
					remitType					= (temp12[6]  == null) ? ""  :temp12[6];
				}
			}

			// For Specific AGENCYID and All CountryCurrency
			ArrayList getAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

			try
			{
			getAgentCommissionDefinationForSpecificAgencyRes = getRecvAgentCommissionDefinationTableData(groupId, transactionsData, (String)commissionTypeData.get(i),"SpecificAgency");
			Logger.log("getAgentCommissionDefinationForSpecificAgencyRes :  " + getAgentCommissionDefinationForSpecificAgencyRes.size(), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
			}
			catch(Throwable t)
			{
			Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
			}

			if(getAgentCommissionDefinationForSpecificAgencyRes != null && getAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
			{
				for(int k=0;k<getAgentCommissionDefinationForSpecificAgencyRes.size();k++)
				{
					commissionStructure = ""; commissionOn = ""; share = ""; shareType = ""; shareCurrencyCode = ""; parentAgencyShare = ""; remitType = "";
					String [] temp11			= (String [])getAgentCommissionDefinationForSpecificAgencyRes.get(k);
					commissionStructure			= (temp11[0]  == null) ? ""  :temp11[0];
					commissionOn				= (temp11[1]  == null) ? ""  :temp11[1];
					share						= (temp11[2]  == null) ? "0"  :temp11[2];
					shareType					= (temp11[3]  == null) ? ""  :temp11[3];
					shareCurrencyCode 			= (temp11[4]  == null) ? ""  :temp11[4];
					parentAgencyShare			= (temp11[5]  == null) ? "0"  :temp11[5];
					remitType					= (temp11[6]  == null) ? ""  :temp11[6];
				}
			}


			// For Specific AGENCYID and CountryCurrency
			ArrayList getAgentCommissionDefinationTableDataResult = new ArrayList();

			try
			{
			getAgentCommissionDefinationTableDataResult = getRecvAgentCommissionDefinationTableData(groupId, transactionsData, (String)commissionTypeData.get(i),"Both");
			Logger.log("getAgentCommissionDefinationTableDataResult :  " + getAgentCommissionDefinationTableDataResult.size(), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
			}
			catch(Throwable t)
			{
			Logger.log("Error in getAgentCommissionDefinationTableDataResult ", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
			}

			if(getAgentCommissionDefinationTableDataResult != null && getAgentCommissionDefinationTableDataResult.size() > 0)
			{
				for(int j=0;j<getAgentCommissionDefinationTableDataResult.size();j++)
				{
					commissionStructure = ""; commissionOn = ""; share = ""; shareType = ""; shareCurrencyCode = ""; parentAgencyShare = ""; remitType = "";
					String [] temp10			= (String [])getAgentCommissionDefinationTableDataResult.get(j);
					commissionStructure			= (temp10[0]  == null) ? ""  :temp10[0];
					commissionOn				= (temp10[1]  == null) ? ""  :temp10[1];
					share						= (temp10[2]  == null) ? "0"  :temp10[2];
					shareType					= (temp10[3]  == null) ? ""  :temp10[3];
					shareCurrencyCode 			= (temp10[4]  == null) ? ""  :temp10[4];
					parentAgencyShare			= (temp10[5]  == null) ? "0"  :temp10[5];
					remitType					= (temp10[6]  == null) ? ""  :temp10[6];
				}
			}
			
			if("SERVICECHARGE".equalsIgnoreCase((String)commissionTypeData.get(i)))
			{
				amountToChargedOn = groupTxnFee;
				
				if("F".equalsIgnoreCase(shareType)){
					commissonSubAgentSERVICECHARGE=Double.parseDouble(share);
					commissonParentAgentSERVICECHARGE = Double.parseDouble(parentAgencyShare);
				}
				else{
					commissonSubAgentSERVICECHARGE=  (Double.parseDouble(amountToChargedOn) * Double.parseDouble( share))/100;
					commissonParentAgentSERVICECHARGE = (Double.parseDouble(amountToChargedOn) * Double.parseDouble(parentAgencyShare))/100;;
				}
			}
			else if("ADDITIONALSERVICECHARGE".equalsIgnoreCase((String)commissionTypeData.get(i)))
			{
				amountToChargedOn = custTxnFee;
				
				if("F".equalsIgnoreCase(shareType)){
					commissonSubAgentAdditionalSERVICECHARGE=Double.parseDouble(share);
					commissonParentAgentAdditionalSERVICECHARGE = Double.parseDouble(parentAgencyShare);
				}
				else{
					commissonSubAgentAdditionalSERVICECHARGE=  (Double.parseDouble(amountToChargedOn) * Double.parseDouble(share))/100;
					commissonParentAgentAdditionalSERVICECHARGE = (Double.parseDouble(amountToChargedOn) * Double.parseDouble(parentAgencyShare))/100;;
				}
			}
			
			
		}	//for
		
		}
		catch(Throwable t)
		{
			Logger.log("\n 505 Error in getAgentCommissionDefinationForAllRes ", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
		}
		
		commissionResult.add(""+commissonSubAgentSERVICECHARGE);
		commissionResult.add(""+commissonSubAgentAdditionalSERVICECHARGE);
		commissionResult.add(""+commissonParentAgentSERVICECHARGE);
		commissionResult.add(""+commissonParentAgentAdditionalSERVICECHARGE);
		return commissionResult;
	}
	
	public ArrayList getSendAgentCommData(String groupId,String temp1[])
	{
		ArrayList commissionResult = new ArrayList();
		ArrayList transactionsData = new ArrayList();
		ArrayList commissionTypeData = new ArrayList();
		commissionTypeData.add("SERVICECHARGE");
		commissionTypeData.add("ADDITIONALSERVICECHARGE");
		commissionTypeData.add("FXGAIN");
		
		String commissionStructure = "", commissionOn = "", share = "0", shareType = "", shareCurrencyCode = "", parentAgencyShare = "0", remitType = "";
		
		String receiveModeCode = "", agencyId = "", processingPartner = "", sendCountryCode = "", sendCurrencyCode = "", recvCountryCode = "", recvCurrencyCode = "", enteredAmount = "", recvAmount = "", bookingDate = "", sendRoleId = "", groupTxnFee = "", custTxnFee = "", totalspread = "", feeFlatPercFlag = "", amountToChargedOn = "0";
		
		receiveModeCode			= (temp1[19]  == null) ? ""  :temp1[19];
		agencyId				= (temp1[65]  == null) ? ""  :temp1[65];
		processingPartner		= (temp1[44]  == null) ? ""  :temp1[44];
		sendCountryCode			= (temp1[7]  == null) ? ""  :temp1[7];
		sendCurrencyCode 		= (temp1[8]  == null) ? ""  :temp1[8];
		recvCountryCode			= (temp1[15]  == null) ? ""  :temp1[15];
		recvCurrencyCode		= (temp1[16]  == null) ? ""  :temp1[16];
		enteredAmount			= (temp1[42]  == null) ? ""  :temp1[42];
		recvAmount				= (temp1[17]  == null) ? ""  :temp1[17];
		bookingDate				= (temp1[10]  == null) ? ""  :temp1[10];
		sendRoleId				= (temp1[100] == null) ? ""  :temp1[100];
		groupTxnFee				= (temp1[56] == null) ? ""  :temp1[56];
		custTxnFee				= (temp1[57] == null) ? ""  :temp1[57];
		totalspread				= (temp1[54] == null) ? ""  :temp1[54];
		feeFlatPercFlag			= (temp1[99] == null) ? ""  :temp1[99];
		
		Logger.log("Send Section : \n receiveModeCode : " + receiveModeCode + "\n agencyId : " + agencyId + "\n processingPartner : " + processingPartner + "\n sendCountryCode : " + sendCountryCode + "\n sendCurrencyCode : " + sendCurrencyCode + "\n recvCountryCode : " + recvCountryCode + "\n recvCurrencyCode : " + recvCurrencyCode + "\n enteredAmount : " + enteredAmount + "\n recvAmount : " + recvAmount + "\n bookingDate : " + bookingDate + "\n sendRoleId : " + sendRoleId + "\n groupTxnFee : " + groupTxnFee + "\n custTxnFee : " + custTxnFee + "\n totalspread : " + totalspread + "\n feeFlatPercFlag : " + feeFlatPercFlag, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
		
		transactionsData.add(receiveModeCode);
		transactionsData.add(agencyId);
		transactionsData.add(processingPartner);
		transactionsData.add(sendCountryCode);
		transactionsData.add(sendCurrencyCode);
		transactionsData.add(recvCountryCode);
		transactionsData.add(recvCurrencyCode);
		transactionsData.add(sendRoleId);
		transactionsData.add(groupTxnFee);
		transactionsData.add(custTxnFee);
		transactionsData.add(totalspread);
		transactionsData.add(bookingDate);
		transactionsData.add(enteredAmount);
		transactionsData.add(recvAmount);
		transactionsData.add(feeFlatPercFlag);
		
		for(int i=0;i<commissionTypeData.size();i++)
		{
			if("P".equalsIgnoreCase(feeFlatPercFlag))
			{
				Logger.log("Send Section : \n Charges in Percentage  calculation :  " + groupTxnFee + "\n custTxnFee : " + custTxnFee, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				groupTxnFee = String.valueOf((Double.parseDouble(enteredAmount) * Double.parseDouble(groupTxnFee))/100);
				custTxnFee = String.valueOf((Double.parseDouble(enteredAmount) * Double.parseDouble(custTxnFee))/100);
				Logger.log("after Send Section : \n Charges in Percentage  calculation :  " + groupTxnFee + "\n custTxnFee : " + custTxnFee, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
			}
			
			// For All AGENCYID and All CountryCurrency
			ArrayList getAgentCommissionDefinationForAllRes = new ArrayList();
			try
			{
				getAgentCommissionDefinationForAllRes = getAgentCommissionDefinationTableData(groupId, transactionsData, (String)commissionTypeData.get(i),"All");
				Logger.log("getAgentCommissionDefinationForAllRes :  " + getAgentCommissionDefinationForAllRes.size(), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getAgentCommissionDefinationForAllRes ", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
			}
			
			if(getAgentCommissionDefinationForAllRes != null && getAgentCommissionDefinationForAllRes.size() > 0)
			{
				for(int a=0;a<getAgentCommissionDefinationForAllRes.size();a++)
				{	
					commissionStructure = ""; commissionOn = ""; share = ""; shareType = ""; shareCurrencyCode = ""; parentAgencyShare = ""; remitType = "";
					String [] temp13			= (String [])getAgentCommissionDefinationForAllRes.get(a);
					commissionStructure			= (temp13[0]  == null) ? ""  :temp13[0];
					commissionOn				= (temp13[1]  == null) ? ""  :temp13[1];
					share						= (temp13[2]  == null) ? "0"  :temp13[2];
					shareType					= (temp13[3]  == null) ? ""  :temp13[3];
					shareCurrencyCode 			= (temp13[4]  == null) ? ""  :temp13[4];
					parentAgencyShare			= (temp13[5]  == null) ? "0"  :temp13[5];
					remitType					= (temp13[6]  == null) ? ""  :temp13[6];
				}
			}
				
			// For All AGENCYID and Specific CountryCurrency
			ArrayList getAgentCommissionDefinationForSpecificCntCurrRes = new ArrayList();

			try
			{
				getAgentCommissionDefinationForSpecificCntCurrRes = getAgentCommissionDefinationTableData(groupId, transactionsData, (String)commissionTypeData.get(i),"SpecificCountryCurrency");
				Logger.log("getAgentCommissionDefinationForSpecificCntCurrRes :  " + getAgentCommissionDefinationForSpecificCntCurrRes.size(), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
			}
			catch(Throwable t)
			{
				Logger.log("Error in getAgentCommissionDefinationForSpecificCntCurrRes ", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
			}

			if(getAgentCommissionDefinationForSpecificCntCurrRes != null && getAgentCommissionDefinationForSpecificCntCurrRes.size() > 0)
			{
				for(int l=0;l<getAgentCommissionDefinationForSpecificCntCurrRes.size();l++)
				{
					commissionStructure = ""; commissionOn = ""; share = ""; shareType = ""; shareCurrencyCode = ""; parentAgencyShare = ""; remitType = "";
					String [] temp12			= (String [])getAgentCommissionDefinationForSpecificCntCurrRes.get(l);
					commissionStructure			= (temp12[0]  == null) ? ""  :temp12[0];
					commissionOn				= (temp12[1]  == null) ? ""  :temp12[1];
					share						= (temp12[2]  == null) ? "0"  :temp12[2];
					shareType					= (temp12[3]  == null) ? ""  :temp12[3];
					shareCurrencyCode 			= (temp12[4]  == null) ? ""  :temp12[4];
					parentAgencyShare			= (temp12[5]  == null) ? "0"  :temp12[5];
					remitType					= (temp12[6]  == null) ? ""  :temp12[6];
				}
			}

			// For Specific AGENCYID and All CountryCurrency
			ArrayList getAgentCommissionDefinationForSpecificAgencyRes = new ArrayList();

			try
			{
			getAgentCommissionDefinationForSpecificAgencyRes = getAgentCommissionDefinationTableData(groupId, transactionsData, (String)commissionTypeData.get(i),"SpecificAgency");
			Logger.log("getAgentCommissionDefinationForSpecificAgencyRes :  " + getAgentCommissionDefinationForSpecificAgencyRes.size(), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
			}
			catch(Throwable t)
			{
			Logger.log("Error in getAgentCommissionDefinationForSpecificAgencyRes ", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
			}

			if(getAgentCommissionDefinationForSpecificAgencyRes != null && getAgentCommissionDefinationForSpecificAgencyRes.size() > 0)
			{
				for(int k=0;k<getAgentCommissionDefinationForSpecificAgencyRes.size();k++)
				{
					commissionStructure = ""; commissionOn = ""; share = ""; shareType = ""; shareCurrencyCode = ""; parentAgencyShare = ""; remitType = "";
					String [] temp11			= (String [])getAgentCommissionDefinationForSpecificAgencyRes.get(k);
					commissionStructure			= (temp11[0]  == null) ? ""  :temp11[0];
					commissionOn				= (temp11[1]  == null) ? ""  :temp11[1];
					share						= (temp11[2]  == null) ? "0"  :temp11[2];
					shareType					= (temp11[3]  == null) ? ""  :temp11[3];
					shareCurrencyCode 			= (temp11[4]  == null) ? ""  :temp11[4];
					parentAgencyShare			= (temp11[5]  == null) ? "0"  :temp11[5];
					remitType					= (temp11[6]  == null) ? ""  :temp11[6];
				}
			}


			// For Specific AGENCYID and CountryCurrency
			ArrayList getAgentCommissionDefinationTableDataResult = new ArrayList();

			try
			{
			getAgentCommissionDefinationTableDataResult = getAgentCommissionDefinationTableData(groupId, transactionsData, (String)commissionTypeData.get(i),"Both");
			Logger.log("getAgentCommissionDefinationTableDataResult :  " + getAgentCommissionDefinationTableDataResult.size(), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
			}
			catch(Throwable t)
			{
			Logger.log("Error in getAgentCommissionDefinationTableDataResult ", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
			}

			if(getAgentCommissionDefinationTableDataResult != null && getAgentCommissionDefinationTableDataResult.size() > 0)
			{
				for(int j=0;j<getAgentCommissionDefinationTableDataResult.size();j++)
				{
					commissionStructure = ""; commissionOn = ""; share = ""; shareType = ""; shareCurrencyCode = ""; parentAgencyShare = ""; remitType = "";
					String [] temp10			= (String [])getAgentCommissionDefinationTableDataResult.get(j);
					commissionStructure			= (temp10[0]  == null) ? ""  :temp10[0];
					commissionOn				= (temp10[1]  == null) ? ""  :temp10[1];
					share						= (temp10[2]  == null) ? "0"  :temp10[2];
					shareType					= (temp10[3]  == null) ? ""  :temp10[3];
					shareCurrencyCode 			= (temp10[4]  == null) ? ""  :temp10[4];
					parentAgencyShare			= (temp10[5]  == null) ? "0"  :temp10[5];
					remitType					= (temp10[6]  == null) ? ""  :temp10[6];
				}
			}
			
			double commissonSubAgentSERVICECHARGE=0.0,commissonParentAgentSERVICECHARGE=0.0,commissonSubAgentAdditionalSERVICECHARGE=0.0,commissonParentAgentAdditionalSERVICECHARGE=0.0;
			if("SERVICECHARGE".equalsIgnoreCase((String)commissionTypeData.get(i)))
			{
				amountToChargedOn = groupTxnFee;
				
				if("F".equalsIgnoreCase(shareType)){
					commissonSubAgentSERVICECHARGE=Double.parseDouble(share);
					commissonParentAgentSERVICECHARGE = Double.parseDouble(parentAgencyShare);
				}
				else{
					commissonSubAgentSERVICECHARGE=  (Double.parseDouble(amountToChargedOn) * Double.parseDouble( share))/100;
					commissonParentAgentSERVICECHARGE = (Double.parseDouble(amountToChargedOn) * Double.parseDouble(parentAgencyShare))/100;;
				}
			}
			else if("ADDITIONALSERVICECHARGE".equalsIgnoreCase((String)commissionTypeData.get(i)))
			{
				amountToChargedOn = custTxnFee;
				
				if("F".equalsIgnoreCase(shareType)){
					commissonSubAgentAdditionalSERVICECHARGE=Double.parseDouble(share);
					commissonParentAgentAdditionalSERVICECHARGE = Double.parseDouble(parentAgencyShare);
				}
				else{
					commissonSubAgentAdditionalSERVICECHARGE=  (Double.parseDouble(amountToChargedOn) * Double.parseDouble(share))/100;
					commissonParentAgentAdditionalSERVICECHARGE = (Double.parseDouble(amountToChargedOn) * Double.parseDouble(parentAgencyShare))/100;;
				}
			}
			
			commissionResult.add(""+commissonSubAgentSERVICECHARGE);
			commissionResult.add(""+commissonSubAgentAdditionalSERVICECHARGE);
			commissionResult.add(""+commissonParentAgentSERVICECHARGE);
			commissionResult.add(""+commissonParentAgentAdditionalSERVICECHARGE);
		}		
		return commissionResult;
	}
	
	public ArrayList getSingleTxnRebateDetailsLst(String groupId,String rgtn, BigDecimal  t_sendAmount)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData            = new ArrayList();
		StringBuffer selQry		        = new StringBuffer();

		try
		{
			selQry.append(" SELECT 												");	
			selQry.append(" 	rebateType ,									");	//0
			selQry.append(" 	rebateAmount ,									");	//1
			selQry.append(" 	sendShareValue ,								");	//2
			selQry.append(" 	sendShareType ,									");	//3
			selQry.append(" 	sendShareCurrency ,								");	//4
			selQry.append(" 	sendAgencyAccount ,								");	//5
			selQry.append(" 	recvAgencyAccount, 								");	//6
			selQry.append(" 	(select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencyCode = am.settlementCurrency ) ");	//7
			selQry.append(" FROM												");
			selQry.append(" 	 GroupAgencyRebateConfiguration garc			");
			selQry.append(" 	, AgencyMaster am 								");
			selQry.append(" 	, Transactions t 								");
			selQry.append(" 	, Sender sm 									");
			selQry.append(" 	, TransactionStatusDetails tsd					");
			selQry.append(" WHERE	 											");
			selQry.append(" 	garc.groupId = t.sendGroupId AND garc.sendCountryCode = t.sendCountryCode 	");
			selQry.append(" 	AND garc.sendCurrencyCode = t.sendCurrencyCode  							");
			selQry.append(" 	AND garc.recvCountryCode = t.recvCountryCode  								");
			selQry.append(" 	AND garc.recvCurrencyCode = t.recvCurrencyCode								");
			selQry.append(" 	AND garc.sendAgencyId = t.agencyId											");
			selQry.append(" 	AND am.agencyId = t.agencyId 												");
			selQry.append(" 	AND am.groupId = t.sendGroupId 												");
			selQry.append(" 	AND t.rgtn = tsd.rgtn  														");	
			//selQry.append(" 	AND garc.recvAgencyId = t.PROCESSINGPARTNER 								");
			selQry.append(" 	AND garc.recvAgencyId = tsd.payoutProcessingPartner 						");
			selQry.append(" 	AND t.receiverType = garc.recvCustomerType 									");
			selQry.append(" 	AND t.sendgroupid = sm.groupid 												");
			selQry.append(" 	AND t.sendUserId = sm.userId 												");
			selQry.append(" 	AND garc.sendCustomerType = sm.customerType 								");
			selQry.append(" 	AND garc.isActive = 'Y'  													");
			selQry.append(" 	AND t.bookingDate >= garc.createdDate  										");
			selQry.append(" 	AND t.rgtn = ?  															");//agnSettlementCurr		
			selQry.append(" 	AND garc.groupId = ?														");
			selQry.append(" 	AND (? BETWEEN rangeFrom AND rangeTo)										");
			
			params.add(rgtn);
			paramTypes.add(0);
			
			params.add(groupId);
			paramTypes.add(0);
			
			// params.add(""+recvAmount);
			params.add(""+t_sendAmount);
			paramTypes.add(0);
						
			try
			{
				recordData = repository.getRepositoryItems(selQry, params, paramTypes, groupId);	
				Logger.log("\n\n 103 getSingleTxnDetailsLst : "+selQry.toString() + "\n params : " + params + "\n recordData : " + recordData.size(), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);			
			}
			catch(Throwable t)
			{
				Logger.log("Error in getTxnDetailsLst", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL,groupId);
				recordData = null;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getTxnDetailsLst", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL,groupId);
		}
		finally
		{
			selQry      = null;
			params      = null;
			paramTypes  = null;
		}

		return recordData;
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
			//Logger.log("checkDaemonStatus : "+query+"\nparams :"+params, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO, groupId);
			daemonResult = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkDaemonStatus", "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return daemonResult;
	}
	
	public boolean checkRecvAgentExistInDealBalance(String groupId, String agencyId)
	{
		ArrayList result   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();
		boolean rateAgentBalanceflag = false;

		query.append("  select 												");
		query.append("  	a.agencyId,                                     ");//0
		query.append("  	a.prefundBalance,                               ");//1
		query.append("  	a.USDBalance,                                   ");//2
		query.append("  	a.recvBalance,                                  ");//3
		query.append("  	b.FUNDING_TYPE                                  ");//4
		query.append("  from GroupBankDealBalance a,                        ");
		query.append("  	AGENCYMASTER b                                  ");
		query.append("  where                                               ");
		query.append("  	 a.groupId=b.GROUPID                            ");
		query.append("  	 and a.groupId= ?	                            ");
		query.append("  	 and a.agencyId= ?	                            ");
		query.append("  	 and a.agencyId=b.AGENCYID                      ");
		query.append("  	 and b.ISACTIVE='Y'                             ");
		query.append("  	 and b.remitType in('BOTH','RECV-RECEIVER')     ");

		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);

		try
		{
			
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("exist result : "+result.size()+"\nparams :"+params, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO, groupId);
			if(result != null && result.size() > 0)
			{
					rateAgentBalanceflag = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in checkRecvAgentExistInDealBalance", "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return rateAgentBalanceflag;
	}
	
   public ArrayList getDisbFileMakerRecords(String groupId,String statusCode)
   {
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 				= new StringBuffer();
		ArrayList result 				= new ArrayList();		
	   
		query.append(" SELECT									");
		query.append(" 		a.rgtn,								");//0
		query.append(" 		a.sendGroupId,						"); 
		query.append(" 		a.sendUserId,						"); 
		query.append(" 		a.sendLoginId,						"); 
		query.append("		d.firstName,						");
		query.append("		d.middleName,						");//5
		query.append("		d.lastName, 						");
		query.append(" 		a.sendCountryCode,					"); 
		query.append(" 		a.sendCurrencyCode,					"); 
		query.append(" 		a.sendAmount, 						");
		query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");//10
		query.append(" 		a.recvNickName,						"); 
		query.append(" 		a.recvFirstName,					");
		query.append(" 		a.recvMiddleName,					");
		query.append(" 		a.recvLastName, 					");
		query.append(" 		a.recvCountryCode,					");  //15
		query.append(" 		a.recvCurrencyCode,					"); 
		query.append(" 		a.recvAmount,						"); 
		query.append(" 		b.payAmount,						");//18
		query.append(" 		a.receiveModeCode,					"); 
		query.append(" 		a.recvAccHolderName,				");//20
		query.append(" 		a.recvAccNumber,					");
		query.append(" 		a.recvAccType,						");
		query.append(" 		a.recvMicr,							");
		query.append(" 		a.recvBankName,						");
		query.append(" 		a.recvBankBranch,					");//25
		query.append(" 		a.recvBankCity,						");
		query.append(" 		a.recvBankState,					");
		query.append(" 		a.recvIsSameBank,					");
		query.append(" 		a.recvNearestLogisticCity,			");
		query.append(" 		b.statusCode, 						");//30
		query.append(" 		e.description,	 					");
		query.append(" 		b.recordStatus,	 					");		
		query.append(" 		b.amtArrived,	 					");		
		query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //34
		query.append(" 		a.txnRefNo,							"); //35
		query.append(" 		a.programCode,						"); //36
		query.append(" 		a.purposeDesc,						"); //37
		query.append(" 		a.fircPurpose,						"); //38
		query.append(" 		payModeTypeAmount1+payModeTypeAmount2+payModeTypeAmount3+payModeTypeAmount4+payModeTypeAmount5+payModeTypeFee1+payModeTypeFee2+payModeTypeFee3+payModeTypeFee4+payModeTypeFee5 totalAmt	"); //39
		query.append(" 		, b.authorizedDate 	,				");//40
		query.append(" 		DATEDIFF(DAY,GETDATE(), a.expDeliveryDate) as datediff ,");//41
		query.append(" 		a.enteredAmount ,       ");//42
		query.append(" 		(select loginId from usermaster where a.agentId=userId),        ");//43
		query.append(" 		a.PROCESSINGPARTNER			        ");//44
		
		query.append(" FROM 									");
		
		query.append(" 		Transactions a, 					");
		query.append(" 		TransactionStatusDetails b, 		");
		query.append(" 		Sender d,							");
		query.append(" 		Status e							");
		
		query.append(" WHERE 									");
		query.append(" 		a.rgtn = b.rgtn 					");
		query.append(" AND	a.sendGroupId = d.groupId			");
	
		query.append(" AND	a.sendUserId = d.userId				");
		query.append(" AND	a.sendLoginId  = d.loginId			");
		query.append(" AND	b.statusCode = e.statusCode			");
		query.append(" AND	b.recordStatus  = 'A'				");
		query.append(" AND	a.sendGroupId	= ?					"); 
		query.append(" AND a.PROCESSINGPARTNER is not null		");
		query.append(" AND	b.statusCode  =	?					");
	  	query.append(" AND	a.sendRoleId IN						");
		query.append("		(SELECT roleId FROM role_mst		");
		query.append("		WHERE roleType in ('SEND','CORP') )			");  
		query.append(" ORDER BY a.bookingDate asc, a.rgtn, b.recordStatus");
	   
		params.add(groupId);
		paramTypes.add(0);
		params.add(statusCode);
		paramTypes.add(0);

		try
		{
			Logger.log("getDisbFileMakerRecords"+query + " \n params : " +params , "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbFileMakerRecords", "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
		}
		finally
		{
			params      = null;
			paramTypes  = null;
			query 		= null;
		}
   	
		RGUtil.decryptRowData(result, 4,5,6, 12, 13, 14, 20, 21);
   
		return result;
   }
	
	public int updateTxnStatus(ArrayList txnData,String statusCode,String groupId)
	{  
			StringBuffer updQry		        			 = new StringBuffer();
			ArrayList<Object> params					 = null;
			ArrayList txnDataIn							 = new ArrayList();
			ArrayList<Integer> paramTypes				 = null;
			int insertResult		                     = -1;

			try
			{		for(int i=0; i < txnData.size();i++)
					{
						txnDataIn = (ArrayList)txnData.get(i);
					
						updQry		= new StringBuffer();			
						
						updQry.append(" UPDATE  TransactionStatusDetails SET	");
						updQry.append("		statusCode			= ? ,		");
						
						if("202".equals(statusCode))
							updQry.append("		substatusCode			= '' ,		");
						
						updQry.append("		updatedBy			= ? ,		");
						updQry.append("		updatedDate			= GETDATE(),payDate = getdate()	");	
						updQry.append("	WHERE 								");
						updQry.append("		rgtn				= ?			");
						updQry.append("	AND	recordStatus		= 'A'		");
			
						params		= new ArrayList<Object>();
						paramTypes	= new ArrayList<Integer>();
				
						params.add(statusCode);
						paramTypes.add(0);
						//params.add((String)txnDataIn.get(0));
						params.add("-7");
						paramTypes.add(0);
						params.add((String)txnDataIn.get(8));
						paramTypes.add(0);
						
						insertResult = repository.executeQuery(updQry, params, paramTypes, groupId);
						Logger.log("insertResult2 "+insertResult ,"AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
					}
			}
			catch (Throwable t) 
			{
				Logger.log("Error in updateTxnStatus"+t, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL, groupId);
				insertResult = -1;
			}
			
		return insertResult;	
	}

	


public int getDisbProcessingQuery(String groupId,String sendUserId,String rgtn,String processingPtatus,String disbPartner,String createdBy)
{
	ArrayList<Object> params		= new ArrayList<Object>();
	ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
	StringBuffer insQry 				= new StringBuffer();
	int result   				= -1;
	
	insQry.append(" INSERT INTO DISBPARTNERPROCESSINGQUEUE (			");
	insQry.append("	groupId,				");//0
	insQry.append("	sendUserId	,			");//1
	insQry.append("	rgtn,					");//2
	insQry.append("	processingPtatus ,		");//3
	insQry.append("	disbPartner ,			");//4
	insQry.append("	createdBy,				");//5
	insQry.append("	createdDate		 		");//6
	insQry.append(" )   VALUES (            ");                    
	insQry.append("		? ,	   			 	");	  
	insQry.append("		? ,	   			 	");				
	insQry.append("		? ,	   			 	");              
	insQry.append("		? ,	   			 	");              
	insQry.append("		? ,	   			 	");              
	insQry.append("		? ,	   			 	");              
	insQry.append("		GETDATE() )	   		"); 
					
	params.add(groupId);//groupId
	paramTypes.add(0);
	params.add(sendUserId); //sendUserId
	paramTypes.add(0);
	params.add(rgtn);//rgtn
	paramTypes.add(0);
	params.add(processingPtatus);//processingPtatus
	paramTypes.add(0);
	params.add(disbPartner);//disbPartner
	paramTypes.add(0);
	params.add(createdBy);//createdBy
	paramTypes.add(0);
	try 
	{
		result = repository.executeQuery(insQry, params, paramTypes, groupId);
		Logger.log("create getDisbProcessingQuery insQry "+insQry+"\n"+params, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
	}
	catch (Throwable t) 
	{
		Logger.log("Error while creating getDisbProcessingQuery", "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
			
	}
	finally
	{
		params     	= null;
		paramTypes 	= null;
		insQry 		= null;
	}	

	return result;
}
	
	public String getAgentFundType(String groupId,String agencyId)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		String agentFundType="";
		
		query.append(" SELECT										");//
		query.append(" 		a.FUNDING_TYPE							");//2
		query.append("   FROM 									    ");
		query.append(" 		 AgencyMaster a 						");
		query.append(" WHERE  										");
		query.append(" 		a.groupId = ? 					 		");
		query.append(" 	AND	a.recordStatus = 'A' 					");
		query.append(" 	AND	a.ISACTIVE = 'Y' 						");
		query.append(" 	AND	a.agencyId = ?		  					");
	//	query.append(" 	AND a.rateFetchingType in ('API','MANUAL')	");
	//	query.append(" 	and a.remitType in('BOTH','RECV-RECEIVER')	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		
		try
		{
			Logger.log("params : " + params, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("result Data : " + result.size(), "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
			
			if(result != null && result.size() > 0)
			{
				for(int l=0;l<result.size();l++){
				
					String[] temp2 = (String[])result.get(l);
					
					agentFundType  		= (temp2[0] == null ? "" : temp2[0]);
				}
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getAgentFundType"+agentFundType, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return agentFundType;
	}
	
	public boolean getDisbProcScheduleConfigFlag(String groupId,String agencyId,String recvCountryCode,String recvCurrencyCode,String receiveModeCode)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query              = new StringBuffer();
		ArrayList result                = new ArrayList();	
		boolean flag	=	false;
		
		query.append(" SELECT										");//
		query.append(" 		a.transmissionType						");//1
		query.append("   FROM 									    ");
		query.append(" 		 GrpBankDisbProcScheduleConfig a, 		");
		query.append(" 		 AGENCYMASTER b 						");
		query.append(" WHERE  										");
		query.append(" 		a.groupId = ? 					 			");
		query.append(" 	AND	a.bankCode=cast(b.AGENCYID as varchar)		");
		query.append(" 	and b.ISACTIVE='Y' 								");
		query.append(" 	and a.ISACTIVE='Y'		  						");
		query.append(" 	and a.bankCode= ?		  						");
		query.append(" 	and a.recvCountryCode= ?		  				");
		query.append(" 	and a.recvCurrencyCode = ?		  				");
		query.append(" 	AND a.receiveModeCode=?			  				");
		//query.append(" 	AND a.transmissionType in ('IMMEDIATE_PROCESSING','SCHEDULED')	");
		//query.append(" AND (a.transmissionType ='IMMEDIATE_PROCESSING' or ( a.transmissionType ='SCHEDULED' and  FORMAT (getdate(), 'hh:mm') = txnStartTime))	");
		query.append(" AND (a.transmissionType ='IMMEDIATE_PROCESSING'  or ( a.transmissionType = 'SCHEDULED' and  CAST(GETDATE() as time) BETWEEN CAST(txnStartTime as time) AND CAST(txnEndTime as time))) 	");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(agencyId);
		paramTypes.add(0);
		params.add(recvCountryCode);
		paramTypes.add(0);
		params.add(recvCurrencyCode);
		paramTypes.add(0);
		params.add(receiveModeCode);
		paramTypes.add(0);
		
		try
		{
			Logger.log("params : " + params, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
			result = repository.getRepositoryItems(query, params, paramTypes,groupId);
			Logger.log("result Data : " + result.size(), "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
			
			if(result != null && result.size() > 0)
			{
				flag = true;
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in getDisbProcScheduleConfigFlag:"+flag, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			params     = null;
			paramTypes = null;
			query      = null;
		}

		return flag;
	}
	
	public boolean getProcessedAllowd(String agentFundType,double recvAmountTotal,double dealAmt)
	{
		boolean isProcessAllowed = true;
			if(agentFundType.equalsIgnoreCase("DEAL_AGENT"))
			{
				 if(recvAmountTotal <= dealAmt)
				 {
					 isProcessAllowed = true;
				 } 
				 else
				 {
					isProcessAllowed = false; //Commented the logic - yasshashsree
				 }
			}
			else if(agentFundType.equalsIgnoreCase("RATE_AGENT"))
			{
				isProcessAllowed = true;
			}
			else{
				isProcessAllowed = false;
			}
			
		return	isProcessAllowed;
	}
							

	public void autoDisbTranmissionDaemon(String groupId)
	{
		
		ArrayList daemonResult = new ArrayList();
		String daemonStatus = "0", daemonIsActive = "N";
		
		try
		{
			daemonResult = checkDaemonStatus(groupId, "AUTO_DISB_TRANSMISSION_DAEMON_OLD");
		}
		catch(Exception e)
		{
			Logger.log("autoDisbFileDaemon() >> Exception in checking Daemon Status groupId : "+groupId,  "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", e, Logger.CRITICAL, groupId);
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

		Logger.log("autoDisbFileDaemon >> Status " + daemonStatus + " Disb Daemon Active " + daemonIsActive,  "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO, groupId);
		//daemonStatus="1";daemonIsActive="Y";
		
		if(daemonStatus.equals("1") && daemonIsActive.equals("Y")) 
		{
			ArrayList txnData = new ArrayList();
			String prevStatusCode = "152";
			try
			{
				txnData  = getDisbFileMakerRecords(groupId,prevStatusCode);
			}
			catch(Throwable t)
			{
				Logger.log("ERROR: Could Not Get Records By getTransactionStatusDetailsLists  : ", "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
			}
			
			if(txnData != null &&  txnData.size() > 0)
			{
				
				Logger.log("txnData size :"+txnData.size(), "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO,groupId);	
				
				for(int x = 0; x < txnData.size(); x++) //FOR LOOP INTERATION STARTED
				{	
					String [] temp		= (String [])txnData.get(x);
					
					String dateDiff="",recCount = "",dateFrom = "", dateTo= "", bankName="", sendCountry = "", sendCurrency = "", recvCountry = "", recvCurrency = "",recvDelvMode="",procPartner="",processingPartner="", recvModeCode = "", rgtn = "", recordStatus = "", status = "", amount = "", sendUserId= "", sendLoginId = "", rec = "", formId = "", msg = "",rgtnAcceptList="",currentAmountDetails="",agentFundType="",recvamount="";
					boolean isTransactionAllowed=true;

					rgtn			= temp[0] == null ? "" : temp[0];
					sendUserId		= temp[2] == null ? "" : temp[2];
					sendLoginId		= temp[3] == null ? "" : temp[3];
					sendCountry		= temp[7] == null ? "" : temp[7];
					sendCurrency	= temp[8] == null ? "" : temp[8];
					recvCountry		= temp[15] == null ? "" : temp[15];
					recvCurrency	= temp[16] == null ? "" : temp[16];
					recvModeCode	= temp[19] == null ? "" : temp[19];
					prevStatusCode	= prevStatusCode;
					status			= "152";
					recordStatus	= temp[32] == null ? "" : temp[32];
					amount			= temp[18] == null ? "" : temp[18];
					recvamount		= temp[17] == null ? "" : temp[17];
					procPartner		= temp[44] == null ? "" : temp[44];
					
					Logger.log("procPartner : " + procPartner, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
							
					try{
							agentFundType = getAgentFundType(groupId,procPartner);
							Logger.log("agFundType: " + agentFundType, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO,groupId);
					
					}
					catch(Throwable t)
					{
						Logger.log("Error in dealAgent_RateAgentBalanceExistFlag:"+agentFundType, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL, groupId);
					}
			
					if(groupId.equals("ALN") && !"".equals(procPartner)  && !"".equals(agentFundType) )
					{
							
							String  rateGivAgentRate= "",recvUsdAmount=""; 
							ArrayList dealAmt1 = new ArrayList();
							double dealAmt = 0;
							double dAmt = 0;
							
							ArrayList dlAmt = new ArrayList();
							String calculatedDealAmt="", dealId="",weightedAvgRate_RecvCur="0";
							double dlAmnt=0;
							
							
							double recvAmountTotal = 0;
							ArrayList txnDataIn = new ArrayList();
							ArrayList txnDataOut = new ArrayList();
							
							txnDataIn.add("-7");//0
							txnDataIn.add(groupId);//1
							txnDataIn.add(sendCountry);//2
							txnDataIn.add(sendCurrency);//3
							txnDataIn.add(recvCountry);//4
							txnDataIn.add(recvCurrency);//5
							txnDataIn.add(recvModeCode);//6
							txnDataIn.add(prevStatusCode);//7
							txnDataIn.add(rgtn);	//8	
							txnDataIn.add(recordStatus);//9		
							txnDataIn.add(status);//10	
							txnDataIn.add(amount);//11
							txnDataIn.add(sendUserId);//12	
							txnDataIn.add(sendLoginId);//13

							dAmt = Double.parseDouble(amount);
							double currentAmount =0;

							Logger.log("step1 : recvAmountTotal :"+recvAmountTotal+" :: amount :"+amount+" dAmt: " + dAmt+" dlAmnt :"+dlAmnt, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
							
							recvAmountTotal = recvAmountTotal + dAmt;
							
							txnDataIn.add(""+recvAmountTotal);//14
							txnDataIn.add(dealId);//15
							
							if(status.equals("202"))
								rgtnAcceptList += rgtn + ","; 		
							
								txnDataIn.add("Y"); //16
							
							txnDataIn.add("ALL");//17
							txnDataIn.add(recvUsdAmount);//18
							
							txnDataIn.add(rateGivAgentRate);//19
						
							txnDataOut.add(txnDataIn);
							Logger.log("txnDataIn: " + txnDataIn.size(), "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
							
							boolean scheduleFlag=false;
							try{
								//scheduleFlag = getDisbProcScheduleConfigFlag( groupId, procPartner, recvCountry, recvCurrency, recvModeCode);	
							}catch(Throwable t){
								Logger.log(" getDisbProcScheduleConfigFlag  : "+t, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
							}
							
							Logger.log(" scheduleFlag "+scheduleFlag, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
														

							if( scheduleFlag  )	
							{
								Logger.log(" getDisbProcessingQuery  ", "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
							
								int resultDisbProc = -1;
								
								try{
										resultDisbProc = getDisbProcessingQuery("ALN",sendUserId,rgtn,"P",procPartner,"-99"); 
										Logger.log(" resultDisbProc scheduleFlag : "+resultDisbProc, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
										
										if( resultDisbProc != -1 ) /// to update status 202
											resultDisbProc = updateTxnStatus(txnDataOut,"202",groupId); 
										
										Logger.log(" resultDisbProc  : "+resultDisbProc, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
										
										if(resultDisbProc>0)
										{
											sendTransactionApi( groupId, rgtn);
										}
										
										/*** SMS START **/
										/*com.api.remitGuru.component.util.EventHandler eh = new com.api.remitGuru.component.util.EventHandler();

										eh.setGroupId("ALN");
										eh.setUserId((String)txnDataIn.get(12));
										eh.setLoginId((String)txnDataIn.get(13));
										eh.setRgtn(rgtn);	//RGTN
										eh.setEventName("ALN_TXN_203_SMS");
										eh.raiseEvent();
										*/
										/**** SMS End **/
								}
								catch(Throwable t){
									Logger.log(" getDisbProcessingQuery err  : "+t, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
								}
							}
							
							// to revert txn to 402 if fail
							//delete from  DisbursementFileGenerationDtls where rgtn=?
							//update TransactionStatusDetails set statuscode='402' where rgtn=?
							//delete from DISBPARTNERPROCESSINGQUEUE where groupId='ALN' and disbProcId='134';
					}
					else{
						Logger.log("  procPartner not valid  : "+procPartner, "AutoDisbFileTransmissionDaemon.jsp", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
					}
					
				}//FOR LOOP INTERATION ENDED
			}
		}
	}
	
	public String executePbcAPI(String reqUrl,String requestBody)
	{
		HostnameVerifier allHostsValid = new HostnameVerifier() {
			@Override
			public boolean verify(String hostname, SSLSession session) {
				return true;
			}
		};
		HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);

		
		HttpURLConnection connection = null;
		BufferedReader rd = null;
		OutputStreamWriter  out1 = null;
		String walletResponse = "";
		try
		{
			connection = getHTTPConnection(reqUrl);
			connection.setRequestMethod("POST");
			connection.setRequestProperty("Content-Type", "application/json");			
			// connection.setRequestProperty("X-IBM-Client-Secret", "L5sS8oN4hY0tE8aM7fN3vG5rN0mG4nF2oY2cM5pI8pA6qA0dU7");
			// connection.setRequestProperty("X-IBM-Client-Id","c2e2e72e-51e6-4fc1-9267-50681703917c");
			connection.setRequestProperty("Accept", "application/json");
			connection.setConnectTimeout(50000);			
			connection.setReadTimeout(120000);
			connection.setDoOutput(true);
			connection.setDoInput(true);
			connection.setUseCaches(false);							
			
			out1 = new OutputStreamWriter(connection.getOutputStream());
			out1.write(requestBody);
			out1.flush();	
			out1.close();
			
			String line = "";
			InputStream is = null;


			Logger.log("\n 50 connection.getResponseCode() = "+ connection.getResponseCode(), "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);

			if (connection.getResponseCode() >= 400)
			{
				is = connection.getErrorStream();
			}
			else
			{
				is = connection.getInputStream();
			}

			rd = new BufferedReader(new InputStreamReader(is));
			
			while ((line = rd.readLine()) != null) 
			{
				walletResponse = walletResponse + line;
			}
			
			Logger.log("\n 60 walletResponse:"+walletResponse, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
		}
		catch(MalformedURLException t)
		{
			
			Logger.log("MalformedURLException:"+t, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
		}
		catch(Throwable t)
		{
			Logger.log("Error:2002 Exception While reading response"+t, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
		}
		finally
		{
				try
				{
					if(rd != null)
					{
						rd.close();
					}
					if(out1 != null)
					{
						out1.close();
					}
					if(connection != null)
					{
						connection.disconnect();
					}
				}
			catch(Throwable t)
			{
				Logger.log("Error while executing request"+t, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
			}
		}
		return walletResponse;
	}

	HttpURLConnection getHTTPConnection(String astargetURL) throws IOException
	{
		HttpURLConnection connection = null;
		URL url = new URL(astargetURL);		
		return connection = (HttpURLConnection)url.openConnection();
	}


	public int insertReqData(ArrayList data) {
		
		//Logger.log("In insertReqData \n data :: " + data, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
		
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		String groupId = (String) data.get(0);
		String recvNickname = "", agencyid ="", agentownerid ="";
		
		Logger.log("\n 1570 before query formation rgtn : " + (String) data.get(2), "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);		

	try {
			insQry.append(" INSERT INTO PBCReqRespDtls (	");
			insQry.append("			groupId,				");	//0
			insQry.append("			userId,					");	//1
			insQry.append("			RGTN,					");	//2
			insQry.append("			RRN,					");	//3
			insQry.append("			EVENT,					");	//4
			insQry.append("			recvNickName,			");	//5
			insQry.append("			AGENCYID,				");	//6
			insQry.append("			operation,				");	//7
			insQry.append("			apiRequest,				");	//8
			insQry.append("			createdBy,				");	//9
			insQry.append("			createdDate,			");	//10
			insQry.append("			createdUlId,			");	//11
			insQry.append("			status					");	//12
			if(data.size() > 9) {
				insQry.append("			,otherDetails2			");	//13
			}
			
			insQry.append("			)	VALUES	(			");
			insQry.append("		      ?						");	//0 groupId
			insQry.append("		      ,?					");	//1 userId
			insQry.append("		      ,?					");	//2 RGTN
			insQry.append("		      ,?					");	//3 RRN
			insQry.append("		      ,?					");	//4 EVENT
			insQry.append("		      ,?					");	//5 recvNickName
			insQry.append("		      ,?					");	//6 AGENCYID
			insQry.append("		      ,?					");	//7 operation
			insQry.append("		      ,?					");	//8 apiRequest
			insQry.append("		      ,?					");	//9 createdBy
			insQry.append("		      ,GETDATE()			");	//10 createdDate
			insQry.append("		      ,?					");	//11 createdUlId
			insQry.append("		      ,'P'					");	
			if(data.size() > 9) {
				insQry.append("		      ,?					");	//13 otherDetails2
			}
			insQry.append("		      )						");	

			params.add(data.get(0)); // groupId
			paramTypes.add(0);
			params.add(data.get(1)); // userId
			paramTypes.add(0);
			params.add(data.get(2)); // RGTN
			paramTypes.add(0);
			params.add(data.get(3)); // RRN
			paramTypes.add(0);
			params.add(data.get(4)); // EVENT
			paramTypes.add(0);
			params.add(data.get(5)); // recvNickName
			paramTypes.add(0);
			params.add(data.get(6)); // AGENCYID
			paramTypes.add(0);
			params.add(data.get(7)); // operation
			paramTypes.add(0);
			params.add(data.get(8)); // apiRequest
			paramTypes.add(0);		
			params.add(data.get(1)); // userId
			paramTypes.add(0);		
			params.add(data.get(1)); // userId
			paramTypes.add(0);
			if(data.size() > 9) {
				params.add(data.get(9)); // otherDetails2
				paramTypes.add(0);
			}
			
			try {
				
				Logger.log("\n\n 304 insertReqData \n insQry :: " + insQry +"\n params :: "+ params, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
				// if ("ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
					// insertResult = repository.retrieveIdentityOracle(insQry, params, paramTypes, groupId, new String[] { "ID" });
				// else
					insertResult = repository.retrieveIdentity(insQry, params, paramTypes, groupId);
				
				Logger.log("\n\n 186  insertResult :: "+insertResult, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertReqData inner catch", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertReqData outer catch", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}

	public int updateReqData(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);
				
		try {
			updQry.append(" UPDATE	PBCReqRespDtls SET				");
			updQry.append("			status				= ? 		");// 3
			updQry.append("			,apiResponse		= ? 		");// 4
			updQry.append("			,responsecode		= ? 		");// 5
			updQry.append("			,updatedBy			= ? 		");// 6
			updQry.append("			,updatedDate		= GETDATE()	");// 7
			updQry.append("			,updatedUlId		= ? 		");// 8
			updQry.append(" WHERE	groupId				= ? 		");// 0
			
			if("1".equals((String) data.get(8)))
			{
				updQry.append(" 	AND	rgtn				= ? 	    		");// 1
				updQry.append(" 	AND operation			= ? 	    		");// 2
			}
			else
			{
				updQry.append(" 	AND	userId				= ? 	    ");// 1
				updQry.append(" 	AND	id					= ? 	    ");// 2
			}
			
			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(data.get(3));// status
			paramTypes.add(0);
			params.add(data.get(4));// apiResponse
			paramTypes.add(0);
			params.add(data.get(5));// apiResponse
			paramTypes.add(0);				
			params.add(data.get(1));// userId
			paramTypes.add(0);		
			params.add(data.get(1));// userId
			paramTypes.add(0);
			params.add(data.get(0));// groupId
			paramTypes.add(0);
			
			if("1".equals((String) data.get(8)))
			{
				params.add(""+data.get(6));// rgtn
				paramTypes.add(0);
				params.add(""+data.get(7));// operation
				paramTypes.add(0);
			}
			else
			{
				params.add(data.get(1));// userId
				paramTypes.add(0);
				params.add(data.get(2));// table id
				paramTypes.add(0);
			}
				

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				Logger.log("\n\n 236 updQry :: " + updQry +"\n params :: "+ params +"\n groupId :: "+ groupId +"\n updateResult :: "+ updateResult, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateReqData", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateReqData", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}
	
	public int updateReqDataForFailCase(ArrayList data) {
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int updateResult = -1;
		String groupId = (String) data.get(0);
				
		try {
			updQry.append(" UPDATE	PBCReqRespDtls SET				");
			updQry.append("			apiRequest			= ? 		");// 8
			updQry.append("			,updatedBy			= ? 		");// 6
			updQry.append("			,updatedDate		= GETDATE()	");// 7
			updQry.append("			,updatedUlId		= ? 		");// 8
			updQry.append("			,otherDetails5 =  CAST(ISNULL(CAST(otherDetails5 AS int), 0) + 1 AS nvarchar)  ");  // 9 
			updQry.append(" WHERE	groupId				= ? 		");// 0
			updQry.append(" 	AND	rgtn				= ? 	    ");// 1
			updQry.append(" 	AND	operation			= ? 	    ");// 7

			params = new ArrayList<>();
			paramTypes = new ArrayList<>();

			params.add(data.get(8));// apiRequest
			paramTypes.add(0);
				
			params.add(data.get(1));// userId
			paramTypes.add(0);		
			params.add(data.get(1));// userId
			paramTypes.add(0);
			params.add(data.get(0));// groupId
			paramTypes.add(0);
			params.add(data.get(2));// rgtn
			paramTypes.add(0);
			params.add(data.get(7));// operation
			paramTypes.add(0);

			try {
				updateResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				Logger.log("\n\n 236 updateReqDataForFailCase :: " + updQry +"\n params :: "+ params +"\n groupId :: "+ groupId +"\n updateResult :: "+ updateResult, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
			} catch (Throwable t) {
				Logger.log("Error in updateReqDataForFailCase", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
				updateResult = -1;
			}
		} catch (Throwable t) {
			Logger.log("Error in updateReqDataForFailCase", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
			updateResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updateResult;
	}
	
	public String getTxnStatus(String groupId, String rgtn,String operation)
	{
		ArrayList result   			= new ArrayList();
		ArrayList<Object> params			= new ArrayList<Object>();
		ArrayList<Integer> paramTypes		= new ArrayList<Integer>();
		StringBuffer query 					= new StringBuffer();
		String resultStatus="-1";
		
		query.append(" select 					");// 										
		query.append(" 		status,                        ");//
		query.append(" 		responsecode                   ");//
		query.append(" from                             ");//
		query.append(" 		PBCReqRespDtls              ");//
		
		if(!"ORACLE".equals(SQLRepository.getDatabaseType(groupId)))
			query.append("		WITH(NOLOCK)	");
			
		query.append(" where                            ");//
		query.append(" 	groupId = ?                     ");//
		query.append(" and rgtn= ?                      ");//
		//query.append(" and responsecode='0'             ");//
		query.append(" and operation = ?                ");//
		//query.append(" and status in('F','P')           ");//
		//query.append(" order by createdDate desc        ");//
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		params.add(operation);
		paramTypes.add(0);

		try
		{
			Logger.log("in getTxnStatus query:"+query+":params:"+params, "AutoDisbFileTransmissionDaemon.java", "AutoDisbFileTransmissionDaemon", null, Logger.INFO, groupId);
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
			Logger.log("in getTxnStatus:"+result.size(), "AutoDisbFileTransmissionDaemon.java", "AutoDisbFileTransmissionDaemon", null, Logger.INFO, groupId);
			
			for(int n=0;n<result.size();n++)
			{
				String [] temp4			= (String [])result.get(n);
				resultStatus				= (temp4[0]  == null) ? ""  :temp4[0];
			}
			
		}
		catch(Throwable t)
		{
			resultStatus="-9";
			Logger.log("Error in getTxnStatus:", "AutoDisbFileTransmissionDaemon.java", "AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL, groupId);
		}
		finally
		{
			query 		= null;
			params      = null;
			paramTypes  = null;
		}

		return resultStatus;
	}
		
	// @SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public String postPBCData(HashMap<String, Object> pbcRequestMap, ArrayList data, String operation) {

		// String url = "http://smartaccapi.pbcss.com/CommonRQ/"+operation;
		String 	url = EnvProperties.getValue("PBC_ACCOUNTING_URL", "ALN");
				url = url + operation;
		// pbcaccountingurl in envirment proprties in ALNremit
		String gotResponse = "";
		String rgtnL = (String) data.get(2);
		Logger.log("\n\n 1862 rgtnL :" + rgtnL, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
		String pbcRequestMapToJson="";
		try {
			
			// pbcRequestMap.put("AccessKey", EnvProperties.getValue("PBC_ACCOUNTING_ACCESS_Key", "ALN"));
			// pbcRequestMap.put("SecurityKey", EnvProperties.getValue("PBC_ACCOUNTING_SECURITY_Key", "ALN"));
			
			ObjectMapper mapper = new ObjectMapper();
			pbcRequestMapToJson = mapper.writeValueAsString(pbcRequestMap);
			//Logger.log("\n\n 216 pbcRequestMapToJson:"+ pbcRequestMapToJson , "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO); 
		
		} catch (Throwable t) {
			Logger.log("\n 1862 Error while calling ObjectMapper", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
		}
		
		Logger.log("\n\n 1877 rgtnL :" + rgtnL, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
		Predicate<String> checkEquals = q -> (q.equals("SendTransaction") || q.equals("ReceiveTransaction") || q.equals("CancelTransaction"));
		ArrayList stsResult = new ArrayList();
		int insertResult = -1;
		try {
					ArrayList<String> reqRespData = new ArrayList<>();
					reqRespData.add((String) data.get(0));	// groupId-0
					reqRespData.add((String) data.get(1));	// userId-1
					reqRespData.add((String) data.get(2));	// RGTN-2
					reqRespData.add((String) data.get(3));	// RRN-3
					reqRespData.add((String) data.get(4));	// EVENT-4
					reqRespData.add((String) data.get(5));	// recvNickName-5
					reqRespData.add((String) data.get(6));	// AGENCYID-6				
					reqRespData.add(operation);				// operation-7
					reqRespData.add(pbcRequestMapToJson);	// apiRequest-8
					
					boolean resStatus=false;
					String resultStatus="";
					if(checkEquals.test(operation)) {
						
						resultStatus = getTxnStatus((String) data.get(0),(String) data.get(2),operation);
						Logger.log("\n 1889 getTxnStatus res:"+resultStatus, "AutoDisbFileTransmissionDaemon.java", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
						
						if(resultStatus.equalsIgnoreCase("F") || resultStatus.equalsIgnoreCase("P"))
						{
							insertResult = updateReqDataForFailCase(reqRespData);
							Logger.log("\n 1894 getTxnStatus insertResult:"+insertResult, "AutoDisbFileTransmissionDaemon.java", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
						}
						else if(resultStatus.equalsIgnoreCase("-1") )
						{
							insertResult = insertReqData(reqRespData);
							Logger.log("\n 1899 getTxnStatus insertResult :" + insertResult, "AutoDisbFileTransmissionDaemon.java", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
						}
						else
						{
								
						}
					}
					else{
							insertResult = insertReqData(reqRespData);
							Logger.log("\n 1908 getTxnStatus insertResult :" + insertResult, "AutoDisbFileTransmissionDaemon.java", "AutoDisbFileTransmissionDaemon", null, Logger.INFO);
					}
					
			
		} catch (Throwable t) {
			Logger.log("Error while calling insertReqData", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
		}

		Logger.log("\n\n 1909 insertResult : " + insertResult + " rgtnL :" + rgtnL, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
		
		if (insertResult > 0) {
			try {
				
					gotResponse = executePbcAPI(url,pbcRequestMapToJson);
					
				} catch (Throwable t) {
					Logger.log("\n 1917 Error while parsing response:"+gotResponse, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
				}
			Logger.log("\n\n 1935 gotResponse :"+gotResponse, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
		}
		
			int Status = 0, StatusCode = 0;
			String StringStatus = "F";
			String responseValueOfTxnRefNo = "",responseValueOfRemarks2 = "",responseValueOfRemarks3 = "";
			try {
				if (gotResponse == null || gotResponse.trim().isEmpty()) {
			        Logger.log("\n 1942 Error: API Response is null or empty!", "AutoDisbFileTransmissionDaemon.java", "AutoDisbFileTransmissionDaemon", null, Logger.CRITICAL);
			         
			    }
				if (!gotResponse.trim().startsWith("{")) {
			        Logger.log("\n 1947 Error: API Response is not a valid JSON Object!", "AutoDisbFileTransmissionDaemon.java", "AutoDisbFileTransmissionDaemon", null, Logger.CRITICAL);
			        
			    }
					JSONObject getJsonRequest=new JSONObject(gotResponse);
			
					Status = (Integer)getJsonRequest.get("Status");
					StatusCode = (Integer)getJsonRequest.get("StatusCode");
					
					/*	AC-1441 nned to consider TxnRefNo Remarks2 or Remarks3
					 * if(Status > 0 ) { StringStatus = "S"; }
					 */
					Logger.log("\n\n 1958 checkEquals.test(operation) : " + checkEquals.test(operation) + " Status: " + Status, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
					
					if(!checkEquals.test(operation) && (Status > 0)) {
						StringStatus = "S";
						Logger.log("\n\n 1962 " , "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
						
					}else {
					Logger.log("\n\n 1935 Status : " + Status +" StatusCode : " + StatusCode, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
				
				    if (getJsonRequest.has("Transactions")) {
				        JSONObject transactions = getJsonRequest.getJSONObject("Transactions");
 
				        responseValueOfTxnRefNo = transactions.optString("TxnRefNo", ""); 
				        responseValueOfRemarks2 = transactions.optString("Remarks2", ""); 
				        responseValueOfRemarks3 = transactions.optString("Remarks3", ""); 

				        Logger.log("\n 1944 TxnRefNo: " + responseValueOfTxnRefNo + ", Remarks2: " + responseValueOfRemarks2 + ", Remarks3: " + responseValueOfRemarks3  , "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
				    }
				    
				    Logger.log("\n 1953 rgtn : " +  rgtnL + " operation: "+ operation + " TxnRefNo len: " + responseValueOfTxnRefNo.length() + " Remarks2: " + responseValueOfRemarks2.length() + " Remarks3: " + responseValueOfRemarks3.length()   , "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
				    
				    if (("SendTransaction".equalsIgnoreCase(operation) || "CancelTransaction".equalsIgnoreCase(operation))) {
				    	//if (responseValueOfTxnRefNo.length() < 13 || responseValueOfRemarks2.length() < 13) {
				        if (responseValueOfTxnRefNo.length() >= 13 || responseValueOfRemarks2.length() >= 13) {
				            StringStatus = "S";
				        } else {
				            StringStatus = "F";
				        }
				    } 
				    // Check for Receive Transactions
				    else if ("ReceiveTransaction".equalsIgnoreCase(operation)) {
				        //if (responseValueOfTxnRefNo.length() < 13 || responseValueOfRemarks3.length() < 13) {
				        if (responseValueOfTxnRefNo.length() >= 13 || responseValueOfRemarks3.length() >= 13) {
				            StringStatus = "S";
				        } else {
				            StringStatus = "F";
				        }
				    }
					
					}
				    
				} catch (Throwable t) {
					Logger.log("\n Error while parsing response out", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
				}
				
			Logger.log("\n 1956 StringStatus : "+ StringStatus  , "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
		int updateResult = -1;
		try {
				ArrayList<String> respData = new ArrayList<>();
				respData.add((String) data.get(0));	// groupId-0
				respData.add((String) data.get(1));	// userId-1
				respData.add(""+insertResult);		// tableId-2
				respData.add(StringStatus);			// status-3
				respData.add(gotResponse);			// apiResponse-4
				respData.add(""+StatusCode);		// responsecode-5
				respData.add((String) data.get(2));	//6
				respData.add(operation);			//7
				
				if(checkEquals.test(operation))
					respData.add("1");			//8
				else
					respData.add("0");			//8
					
				if (insertResult > 0) {
					
					if(checkEquals.test(operation)) {
						updateResult = updateReqData(respData);
					}
					else{
						updateResult = updateReqData(respData);	
					}
				}
				
		} catch (Throwable t) {
			Logger.log("Error while calling insertReqData", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
		}		
				
				
		return gotResponse;
	}

	// @SuppressWarnings({ "rawtypes", "unchecked", "unused" })
	public String postPBCDataWithoutReqMap(String pbcRequestStr, ArrayList data, String operation) {

		// String url = "http://smartaccapi.pbcss.com/CommonRQ/"+operation;
		String 	url = EnvProperties.getValue("PBC_ACCOUNTING_URL", "ALN");
				url = url + operation;
		// pbcaccountingurl in envirment proprties in ALNremit
		String gotResponse = "";
		
		String pbcRequestMapToJson = pbcRequestStr;
		/*try {
			
			// pbcRequestMap.put("AccessKey", EnvProperties.getValue("PBC_ACCOUNTING_ACCESS_Key", "ALN"));
			// pbcRequestMap.put("SecurityKey", EnvProperties.getValue("PBC_ACCOUNTING_SECURITY_Key", "ALN"));
			
			ObjectMapper mapper = new ObjectMapper();
			pbcRequestMapToJson = mapper.writeValueAsString(pbcRequestMap);
			Logger.log("\n\n 216 pbcRequestMapToJson:"+ pbcRequestMapToJson , "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO); 
		
		} catch (Throwable t) {
			Logger.log("Error while calling ObjectMapper", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
		}*/

		int insertResult = -1;
		try {
					ArrayList<String> reqRespData = new ArrayList<>();
					reqRespData.add((String) data.get(0));	// groupId-0
					reqRespData.add((String) data.get(1));	// userId-1
					reqRespData.add((String) data.get(2));	// RGTN-2
					reqRespData.add((String) data.get(3));	// RRN-3
					reqRespData.add((String) data.get(4));	// EVENT-4
					reqRespData.add((String) data.get(5));	// recvNickName-5
					reqRespData.add((String) data.get(6));	// AGENCYID-6				
					reqRespData.add(operation);				// operation-7
					reqRespData.add(pbcRequestMapToJson);	// apiRequest-8
					
					// if(data.size() > 8)
						// recvNickname = (String) data.get(8);
					
			insertResult = insertReqData(reqRespData);
		} catch (Throwable t) {
			Logger.log("postPBCDataWithoutReqMap() Error while calling insertReqData", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
		}

		// Logger.log("\n\n 293 insertResult : " + insertResult, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
		
		if (insertResult > 0) {
			try {
				
					gotResponse = executePbcAPI(url,pbcRequestMapToJson);
					
				} catch (Throwable t) {
					Logger.log("postPBCDataWithoutReqMap() Error while parsing response", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
				}
			Logger.log("postPBCDataWithoutReqMap 299 gotResponse :"+gotResponse, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
		}
		
			int Status = 0, StatusCode = 0;
			String StringStatus = "F";
			try {
					JSONObject getJsonRequest=new JSONObject(gotResponse);
			
					Status = (Integer)getJsonRequest.get("Status");
					StatusCode = (Integer)getJsonRequest.get("StatusCode");
					
					if(Status > 0 )
					{
						StringStatus = "S";
					}
			
					Logger.log("postPBCDataWithoutReqMap 346 Status : " + Status +" StatusCode : " + StatusCode, "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", null, Logger.INFO);
				
				} catch (Throwable t) {
					Logger.log("postPBCDataWithoutReqMap() Error while parsing response", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
				}
				
		int updateResult = -1;
		try {
				ArrayList<String> respData = new ArrayList<>();
				respData.add((String) data.get(0));	// groupId-0
				respData.add((String) data.get(1));	// userId-1
				respData.add(""+insertResult);		// tableId-2
				respData.add(StringStatus);			// status-3
				respData.add(gotResponse);			// apiResponse-4
				respData.add(""+StatusCode);		// responsecode-5
				respData.add("");			//6
				respData.add("");			//7
				respData.add("0");			//8
					
				updateResult = updateReqData(respData);
			
		} catch (Throwable t) {
			Logger.log("postPBCDataWithoutReqMap() Error while calling insertReqData", "AutoDisbFileTransmissionDaemon.java","AutoDisbFileTransmissionDaemon", t, Logger.CRITICAL);
		}		
				
				
		return gotResponse;
	}
	
	public HashMap<String,Object> getReceiveTxnData(String groupId,String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		String mandates					= "";
		DecimalFormat df = new DecimalFormat("0.###");
		HashMap<String,Object> txnMap = new HashMap<String,Object>();

		Logger.log("\n 2067 Receive START for rgtn  :" + rgtn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
		
		if ("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
			
			query.append(" WITH fx_rates AS (																											");		
			query.append("     SELECT                                                                                                                   ");
			query.append("         a.rgtn,                                                                                                              ");
			query.append("         CASE                                                                                                                 ");
			query.append("             WHEN (SELECT TOP 1 FUNDING_TYPE                                                                                  ");
			query.append("                   FROM agencymaster                                                                                          ");
			query.append("                   WHERE CAST(agencyid AS VARCHAR) = COALESCE(b.payoutProcessingPartner, a.PROCESSINGPARTNER)) = 'RATE_AGENT' ");
			query.append("             THEN (SELECT TOP 1 currencyRate                                                                                  ");
			query.append("                   FROM GroupInterimRate                                                                                      ");
			query.append("                   WHERE processingPartner = COALESCE(b.payoutProcessingPartner, a.PROCESSINGPARTNER)                         ");
			query.append("                     AND currencycode = a.recvCurrencyCode AND countryCode = a.recvCountryCode AND receiveModeCode = a.receiveModeCode ) ");
			query.append("             ELSE (SELECT weightedAvgRate_RecvCur                                                                             ");
			query.append("                   FROM groupbankdealbalance                                                                                  ");
			query.append("                   WHERE CAST(agencyid AS VARCHAR) = COALESCE(b.payoutProcessingPartner, a.PROCESSINGPARTNER)                 ");
			query.append("                     AND sellingCurrencyCode = a.recvCurrencyCode)                                                            ");
			query.append("         END AS fxRateRecvAgent,                                                                                              ");
			query.append("                                                                                                                              ");
			query.append("         (SELECT usd_recvcurr_transfer_rate                                                                                   ");
			query.append("          FROM TreasuraryRateMaster                                                                                           ");
			query.append("          WHERE recvCurrencycode IN                                                                                           ");
			query.append("              (SELECT TOP 1 liccurrency  FROM LicenseServiceProviderMaster l, agencymaster m                                  ");
			query.append("               WHERE l.LisServPrdId = m.lisServPrdId  AND m.agencyId = a.agencyId)) AS SPBC_usd_Rate                          ");
			query.append("                                                                                                                              ");
			query.append("     FROM Transactions a                                                                                                      ");
			query.append("     JOIN TransactionStatusDetails b ON a.rgtn = b.rgtn                                                                       ");
			query.append(" )                                                                                                                            ");

			query.append(" SELECT									");
			query.append(" 		a.rgtn,								");//0
			query.append(" 		a.sendGroupId,						"); 
			query.append(" 		a.sendUserId,						"); 
			query.append(" 		a.sendLoginId,						"); 
			query.append("		d.firstName,						");
			query.append("		d.middleName,						");//5
			query.append("		d.lastName, 						");//6
			query.append(" 		a.sendCountryCode,					");//7 
			query.append(" 		a.sendCurrencyCode,					");//8 
			query.append(" 		a.sendAmount, 						");
			query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");//10
			query.append(" 		a.recvNickName,						"); 
			query.append(" 		a.recvFirstName,					");
			query.append(" 		a.recvMiddleName,					");
			query.append(" 		a.recvLastName, 					");
			query.append(" 		a.recvCountryCode,					");  //15
			query.append(" 		a.recvCurrencyCode,					"); 
			query.append(" 		a.recvAmount,						"); //17
			query.append(" 		b.payAmount,						");//18
			query.append(" 		a.receiveModeCode,					"); //19
			query.append(" 		a.recvAccHolderName,				");//20
			query.append(" 		a.recvAccNumber,					");
			query.append(" 		a.recvAccType,						");
			query.append(" 		a.recvMicr,							");
			query.append(" 		a.recvBankName,						");
			query.append(" 		a.recvBankBranch,					");//25
			query.append(" 		a.recvBankCity,						");
			query.append(" 		a.recvBankState,					");
			query.append(" 		a.recvIsSameBank,					");
			query.append(" 		a.recvNearestLogisticCity,			");
			query.append(" 		b.statusCode, 						");//30
			query.append(" 		e.description,	 					");
			query.append(" 		b.recordStatus,	 					");		
			query.append(" 		b.amtArrived,	 					");		
			query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //34
			query.append(" 		a.txnRefNo,							"); //35
			query.append(" 		a.programCode,						"); //36
			query.append(" 		a.purposeDesc,						"); //37
			query.append(" 		a.fircPurpose,						"); //38
			query.append(" 		payModeTypeAmount1+payModeTypeAmount2+payModeTypeAmount3+payModeTypeAmount4+payModeTypeAmount5+payModeTypeFee1+payModeTypeFee2+payModeTypeFee3+payModeTypeFee4+payModeTypeFee5 totalAmt	"); //39
			query.append(" 		, b.authorizedDate 	,				");//40
			query.append(" 		DATEDIFF(DAY,GETDATE(), a.expDeliveryDate) as datediff ,");//41
			query.append(" 		a.enteredAmount ,       ");//42
			query.append(" 		(select loginId from usermaster where a.agentId=userId),        ");//43			
			//query.append(" 		a.PROCESSINGPARTNER,			        ");//44
			query.append(" 		(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end),			        ");//44
			query.append(" 		(SELECT lisServPrdId FROM AGENCYMASTER where agencyid=a.agencyId),			        ");//45
			//query.append(" 		(select top 1 providerCode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId ),			        ");//45
			query.append(" 		CONVERT(VARCHAR, a.bookingDate, 101) as TransactionDate,								");//46
			query.append(" 		d.mobile,																				");//47
			query.append(" 		(select settlementCurrency from agencymaster where agencyid=a.agencyId),			");//48
			query.append(" 		(select sendsarecurrencycode from GroupTxnComissionDtls where  rgtn=a.rgtn),										");//49
			query.append(" 		(select top 1 liccurrency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId ),		");//50
			query.append(" 		(select top 1 currency from LicenseServiceProviderMaster l , agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId ),			");//51
			query.append(" 		a.interimConversionRate,			");//52 // fx cost wtd avg rate
			query.append(" 		a.LIMITCONVERSIONRATE,				");//53 
			query.append(" 		a.totalspread,						");//54 
			query.append(" 		a.spreadflatPercFlag,				");//55 
			query.append(" 		a.groupTxnFee,						");//56
			query.append(" 		a.custTxnFee,						");//57 
			query.append(" 		a.recvMicr,							");//58 
			//query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 liccurrency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId )),							");//59 SPBC (USD Rate)
			query.append(" 		fx.SPBC_usd_Rate ,							");//59 SPBC (USD Rate)
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId )),							");//60 SPLC (USD Rate)
			query.append(" 		a.feeTax,							");//61 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select settlementCurrency from agencymaster where agencyid=a.agencyId) ),							");// 62 SAPSC_usd_rate 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select sendsarecurrencycode from GroupTxnComissionDtls where  rgtn=a.rgtn) ),							");// 63 SACSC_usd_rate 
			query.append(" 		a.agentId,							");// 64 agentId 
			//query.append(" 		(SELECT UNIQUEIDENTIFIERVALUE FROM AGENCYMASTER where agencyid=a.agencyId),							");// 65 agencyId 
			query.append(" 		a.agencyId,							");// 65 agencyId 
			query.append(" 		a.branchId,							");// 66 branchId 
			query.append(" 		(select top 1 calSendShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn),							");// 67 calSendShareAmnt 
			//query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCountryCode =(select l.countrycode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId) and (select top 1 calSendShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn) between rangeFrom and rangeTo and groupId=a.sendGroupId ) as VATRate, 		");// 68 calSendShareAmnt 
			//query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCurrencyCode =(select l.currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId) and ( (a.groupTxnFee+a.custTxnFee) * (select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId )) ) between rangeFrom and rangeTo and groupId=a.sendGroupId and roleId=a.sendRoleId and recordStatus='A' and isActive='Y' ) as VATRate, 		");// 68 calSendShareAmnt 
			query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCountryCode =(select l.countrycode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId) and groupId=a.sendGroupId and roleId=a.sendRoleId and recordStatus='A' and isActive='Y' ) as sendVATRate, 		");// 68 
			query.append(" 		a.txnSpread2 as AgentMargin, 		");// 69
			query.append(" 		a.backendChargesOn, 			 		");// 70
			query.append(" 		a.backendChargesCalculated,			 	");// 71
			query.append(" 		a.conversionRate,		 			 	");// 72 Customer Rate
			query.append(" 		(select y.agencytypename from agencymaster z,agencyType y where z.AGENCYTYPEID=y.agencytypeid and z.agencyid=a.agencyId) as agencyType,		 			 	");// 73
			query.append(" 		(select parentAgencyShare from GroupTxnComissionDtls where RGTN=a.rgtn) as SDSupAgComShrSPBC,																	");// 74
			query.append(" 		(SELECT lisServPrdId FROM AGENCYMASTER where cast(agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end)),			        ");//75
			//query.append(" 		(select top 1 providerCode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(agencyid as varchar)=a.PROCESSINGPARTNER) ,			        ");//75
			query.append(" 		(select (case when recvShareType='P' then 'USD' else recvSareCurrencyCode end) from GroupTxnComissionDtls where  rgtn=a.rgtn),							        ");//76
			//query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (a.recvCurrencyCode) ),							");// 77 RAPSC_usd_rate 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select settlementCurrency from agencymaster where cast(agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) ) ),							");//  77 RAPSC_usd_rate 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select recvsarecurrencycode from GroupTxnComissionDtls where  rgtn=a.rgtn) ),							");// 78 RACSC_usd_rate 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 liccurrency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) )),							");//79 RSPBC (USD Rate)
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) )),							");//80 RSPLC (USD Rate)
			query.append(" 		(select top 1 liccurrency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) ),		");//81
			query.append(" 		(select top 1 currency from LicenseServiceProviderMaster l , agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) ),			");//82
			//query.append(" 		(case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=a.PROCESSINGPARTNER )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=a.PROCESSINGPARTNER and currencycode=a.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=a.PROCESSINGPARTNER and sellingCurrencyCode=a.recvCurrencyCode ) end ) as fxRateRecvAgent,			");//83
			//query.append(" 		(case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) and currencycode=a.recvCurrencyCode AND countryCode = a.recvCountryCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) and sellingCurrencyCode=a.recvCurrencyCode ) end ) as fxRateRecvAgent,			");//83
			query.append(" 		fx.fxRateRecvAgent as fxRateRecvAgent,			");//83
			query.append(" 		a.groupTxnSpread,			");//84
			query.append(" 		a.rgTxnSpread,			");//85
			query.append(" 		(select top 1 calRecvShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn),							");// 86 calRecvShareAmnt 
			//query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCountryCode =(select l.countrycode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) ) and (select top 1 calRecvShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn) between rangeFrom and rangeTo and groupId=a.sendGroupId ) as recvVATRate, 		");// 87 calRecvShareAmnt
			//query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCurrencyCode =(select l.currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) ) and ((a.groupTxnFee+a.custTxnFee) * (select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) )) ) between rangeFrom and rangeTo and groupId=a.sendGroupId ) as recvVATRate, 		");// 87 
			query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCountryCode =(select l.countrycode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) ) and groupId=a.sendGroupId and roleId=a.sendRoleId and recordStatus='A' and isActive='Y' ) as recvVATRate, 		");// 87 			
			query.append(" 		(select calculatedRebateAmnt from GroupTxnRebateDtls where rgtn= a.rgtn) as grossRebate, 		");// 88 calculatedRebateAmnt
			query.append(" 		(select calculatedSendShareValue from GroupTxnRebateDtls where rgtn= a.rgtn) as calculatedSendShareValue, 		");// 89 calculatedSendShareValue
			query.append(" 		(select top 1 calRecvParentAgntShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn),							");// 90 calRecvParentAgntShareAmnt 
			query.append(" 		(select settlementCurrency from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end)) and j.agencytypename='Super Agent'),							");// 91 superAgentSettlementCurrency 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 settlementCurrency from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end)) and j.agencytypename='Super Agent') ),							");//92 superAgentSettlementCurrencyRate (USD Rate)
			query.append(" 		( select calculatedRebateAmnt from GroupTxnRebateDtls where RGTN=a.rgtn ) as GrossRebateInUSD,		");// 93
			query.append(" 		a.branchId,		");// 94
			//query.append(" 		'0',				");// 94
			query.append(" 		a.txnSpread1 as alfaNowMargin,			");// 95
			query.append(" 		(select top 1 calRecvShareAmntInShareCurncy from GroupTxnComissionDtls where RGTN=a.rgtn),							");// 96 calRecvShareAmntInShareCurncy 
			query.append(" 		(select top 1 calRecParntAgtShrAmtInShareCur from GroupTxnComissionDtls where RGTN=a.rgtn),							");// 97 calRecParntAgtShrAmtInShareCur
			query.append(" 		(select top 1 calFxGainRecvShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn),							");// 98 calFxGainRecvShareAmnt
			query.append(" 		a.feeFlatPercFlag,							");// 99 calFxGainRecvShareAmnt
			query.append(" 		a.sendRoleId,								");// 100
			query.append("		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCountryCode=(select top 1 l.countryCode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=a.agencyId ) and recordStatus='A' and a.enteredAmount between rangeFrom and rangeTo and groupId=a.sendGroupId and roleId=a.sendRoleId and recordStatus='A' and isActive='Y' ) as sendAgentServiceProvCountryTax, 		");// 101 sendAgentServiceProvCountryTax
			query.append("		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCountryCode=(select top 1 l.countryCode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end) ) and recordStatus='A' and a.recvAmount between rangeFrom and rangeTo and groupId=a.sendGroupId and roleId=a.sendRoleId and recordStatus='A' and isActive='Y') as recvAgentServiceProvCountryTax, 		");// 102 recvAgentServiceProvCountryTax 			
			query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCurrencyCode=a.sendCurrencyCode and recordStatus='A' and a.enteredAmount between rangeFrom and rangeTo and groupId=a.sendGroupId and roleId=a.sendRoleId and recordStatus='A' and isActive='Y' ) as sendAgentCountryTax, 		");// 103 sendAgentCountryTax 			
			query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCurrencyCode=a.recvCurrencyCode and recordStatus='A' and a.recvAmount between rangeFrom and rangeTo and groupId=a.sendGroupId and roleId=a.sendRoleId and recordStatus='A' and isActive='Y' ) as recvAgentCountryTax, 		");// 104 recvAgentCountryTax 
			query.append(" 		(select h.agencyId from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and h.agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end)) and j.agencytypename='Super Agent'          ),			");	//105	
			query.append(" 		(select h.settlementCurrency from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and h.agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end)) and j.agencytypename='Super Agent'          ),			");	//106				
			query.append(" 		(select h.agencyId from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and h.agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=(case when b.payoutProcessingPartner is not null then b.payoutProcessingPartner else a.PROCESSINGPARTNER end)) and j.agencytypename='Super Agent'          ),			");	//107				
			query.append(" 		(select top 1 concat(branchName,'-',(select top 1 state from state where statecode=a.stateCode)) from BRANCHMASTER a where branchid=b.PAYOUTPROCESSINGBRANCH),			");	//108
			query.append(" 		(select top 1 apirequest from PBCReqRespDtls p where p.rgtn=a.rgtn and p.operation='SendTransaction' order by createddate desc),			");	//109 add_20				
			//query.append(" 		(select top 1 apirequest from PBCReqRespDtls p where p.rgtn=a.rgtn and p.status='S' and p.operation='SendTransaction' order by createddate desc),			");	//109 add_20
			query.append(" 		a.groupTxnFee * ( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode=a.sendCurrencyCode ),							");//servicChargeInUsd 110 change_26 			
			query.append(" 		a.custtxnfee	* ( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode=a.sendCurrencyCode ),							");//addServicChargeInUsd 111 change_26 
			query.append(" 		(select top 1 calParentAgntSendShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn),							");//112 change_02	
			query.append(" 		( 1000 * ( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode=a.recvCurrencyCode ) ) as recv_currency_Tre_rate, ");//113 change_02	
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode=a.recvCurrencyCode )	as recv_curr_usd_rate,						");// 114 recv_curr_usd_rate 			
			query.append(" 		( select top 1 weightedAvgRate1_RecvCur from groupbankdealbalance where sellingCurrencyCode=a.recvCurrencyCode ) as weightedAvgRate1_RecvCurG,	");// 115 weightedAvgRate1_RecvCur 			
			query.append(" 		(select recvShareType from GroupTxnComissionDtls where  rgtn=a.rgtn) as recvShareTypeComm,						");// 116 recvShareTypeComm 			
			query.append(" 		(select BackChrgUSD from transactionsaltdetails where rgtn=a.rgtn) as sendTxnBackChgUSd,						");// 117 sendTxnBackChgUSd 			
			//query.append(" 		(case when (a.payModeType1='CHEQUE' or a.payModeType2='CHEQUE' or a.payModeType3='CHEQUE' or a.payModeType4='CHEQUE' or a.payModeType5='CHEQUE') then (select top 1 FORMAT(tac.authorizedDate,'MM/dd/yyyy') from TxnAmtCollectionStatusDetails tac  where tac.rgtn=a.rgtn ) else (select top 1 FORMAT(tcd.createdDate,'MM/dd/yyyy')  from TxnCashDetails tcd where tcd.referenceId=a.rgtn) end ) as AuthDate ");// 118
			query.append(" 		(case when (a.payModeType1='CHEQUE' or a.payModeType2='CHEQUE' or a.payModeType3='CHEQUE' or a.payModeType4='CHEQUE' or a.payModeType5='CHEQUE') then (select top 1 FORMAT(tac.authorizedDate,'MM/dd/yyyy') from TxnAmtCollectionStatusDetails tac  where tac.rgtn=a.rgtn ) else (select top 1 FORMAT(tac.authorizedDate,'MM/dd/yyyy') from TxnAmtCollectionStatusDetails tac  where tac.rgtn=a.rgtn ) end ) as AuthDate, ");// 118
			query.append(" 		(select recvSareCurrencyCode from GroupTxnComissionDtls where  rgtn=a.rgtn) as recvSareCurrencyCodeSup						");// 119 recvShareTypeComm
			query.append(" 		,convSendamount						");// 120 convSendamount
			query.append(" 		,(CASE WHEN a.receiverType = 'INDIVIDUAL' THEN 'C' ELSE 'B' END	) ");// 121 t.receiverType
			query.append(" 		,CONVERT(VARCHAR, b.updatedDate, 101) as PayoutDate								");//122			

			query.append(" 		,backendcharges.charges  											");// 123 
			query.append(" 		,backendcharges.flatPercFlag 										");// 124 
			query.append(" 		,backendcharges.priority_number 									");// 125 
			
			query.append(" 		, rebateCal.rebateType 												");// 126
			query.append(" 		, rebateCal.rebateAmount 											");// 127
			query.append(" 		, rebateCal.sendShareValue 											");// 128
			query.append(" 		, rebateCal.sendShareType 											");// 129
			query.append(" 		, rebateCal.sendShareCurrency 										");// 130
			query.append(" 		, rebateCal.sendAgencyAccount 										");// 131
			query.append(" 		, rebateCal.recvAgencyAccount 										");// 132
			query.append(" 		, rebateCal.usd_recvcurr_transfer_rate_Rebate 						");// 133
			
		
			query.append(" FROM 									");
			
			/*
			 * query.append(" 		Transactions a, 					");
			 * query.append(" 		TransactionStatusDetails b, 		");
			 * query.append(" 		Sender d,							");
			 * query.append(" 		Status e							");
			 * 
			 * query.append(" WHERE 									");
			 * query.append(" 		a.rgtn = b.rgtn 					");
			 * query.append(" AND	a.sendGroupId = d.groupId			");
			 * 
			 * query.append(" AND	a.sendUserId = d.userId				");
			 * query.append(" AND	a.sendLoginId  = d.loginId			");
			 * query.append(" AND	b.statusCode = e.statusCode			");
			 * query.append(" AND	b.recordStatus  = 'A'				");
			 * query.append(" AND	a.sendGroupId	= ?					");
			 * query.append(" AND a.PROCESSINGPARTNER is not null		");
			 * query.append(" AND	a.rgtn  =	?					");
			 * query.append(" AND	a.sendRoleId IN						");
			 * query.append("		(SELECT roleId FROM role_mst		");
			 * query.append("		WHERE roleType in ('SEND','CORP') )			");
			 * query.append(" ORDER BY a.bookingDate asc, a.rgtn, b.recordStatus");
			 */	
			query.append(" 		Transactions a	 									");
			query.append(" 		JOIN TransactionStatusDetails b  ON a.rgtn = b.rgtn	");
			query.append(" 		JOIN Sender d											");
			query.append(" 			ON a.sendGroupId = d.groupId  AND a.sendUserId = d.userId AND a.sendLoginId = d.loginId											");
			query.append(" 		JOIN Status e 											");
			query.append(" 			ON b.statusCode = e.statusCode						");
			
			query.append(" 		JOIN fx_rates fx ON a.rgtn = fx.rgtn					"); // Join with precomputed FX values
			
			query.append("		OUTER APPLY (																													");				
			query.append("		SELECT TOP 1 charges, flatpercflag,                                                                                             ");
			query.append("			CASE WHEN sendcountrycode = a.sendCountryCode AND sendcurrencycode = a.sendCurrencyCode THEN 1                              ");
			query.append("				WHEN (sendcountrycode IS NULL OR sendcountrycode = '')  OR (sendcurrencycode IS NULL OR sendcurrencycode = '') THEN 2   ");
			query.append("				ELSE 3 END AS priority_number                                                                                           ");
			query.append("		FROM groupuserbackendcharges                                                                                                    ");
			query.append("		WHERE groupid = a.sendGroupId                                                                                                   ");
			query.append("		AND recvcountrycode = a.recvCountryCode AND recvcurrencycode = a.recvCurrencyCode AND recvmode = a.receiveModeCode              ");
			query.append("		AND processingpartner = COALESCE(b.payoutProcessingPartner, a.PROCESSINGPARTNER)                                                ");
			query.append("		AND isactive = 'Y' AND recordstatus = 'A' AND a.recvAmount BETWEEN rangefrom AND rangeto                                        ");
			
			String backEndChargesApply1 = EnvProperties.getPropertyValue("ALN_BACKENDCHARGESAPPLY") == null ? "FALSE" : EnvProperties.getPropertyValue("ALN_BACKENDCHARGESAPPLY");
			if("TRUE".equalsIgnoreCase(backEndChargesApply1))
			{
				query.append("	  AND recvrole = (CASE WHEN a.receiverType = 'INDIVIDUAL' THEN 'C' ELSE 'B' END	)	");
			}
			query.append("		ORDER BY priority_number ASC                                                                                                    ");
			query.append("	) backendcharges                                                                                                                    ");
			
			query.append(" OUTER APPLY (																		");
			query.append("     SELECT TOP 1				                                                        ");
			query.append(" 	rebateType ,																		");	//0
			query.append(" 	rebateAmount ,																		");	//1
			query.append(" 	sendShareValue ,																	");	//2
			query.append(" 	sendShareType ,																		");	//3
			query.append(" 	sendShareCurrency ,																	");	//4
			query.append(" 	sendAgencyAccount ,																	");	//5
			query.append(" 	recvAgencyAccount, 																	");	//6
			query.append(" 	(select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencyCode = am.settlementCurrency ) as 'usd_recvcurr_transfer_rate_Rebate' ");	//7
			query.append("     FROM GroupAgencyRebateConfiguration garc                                         ");
			query.append("     JOIN AgencyMaster am ON am.agencyId = a.agencyId AND am.groupId = a.sendGroupId  ");
			query.append("     JOIN Transactions t ON garc.groupId = t.sendGroupId                              ");
			query.append("                        AND garc.sendCountryCode = t.sendCountryCode                  ");
			query.append("                        AND garc.sendCurrencyCode = t.sendCurrencyCode                ");
			query.append("                        AND garc.recvCountryCode = t.recvCountryCode                  ");
			query.append("                        AND garc.recvCurrencyCode = t.recvCurrencyCode                ");
			query.append("                        AND garc.sendAgencyId = t.agencyId                            ");
			query.append("                        AND garc.recvAgencyId = b.payoutProcessingPartner             ");
			query.append("                        AND t.receiverType = garc.recvCustomerType                    ");
			query.append("     JOIN Sender sm ON t.sendgroupid = sm.groupid                                     ");
			query.append("                    AND t.sendUserId = sm.userId                                      ");
			query.append("                    AND garc.sendCustomerType = sm.customerType                       ");
			query.append("     WHERE garc.isActive = 'Y'                                                        ");
			query.append("       AND t.bookingDate >= garc.createdDate                                          ");
			query.append("       AND t.rgtn = a.rgtn                                                            ");
			query.append("       AND garc.groupId = a.sendGroupId                                               ");
			query.append("       AND (                                                                          ");
			query.append("           (a.recvAmount / fx.fxRateRecvAgent) / fx.SPBC_usd_Rate                     ");
			query.append("       ) BETWEEN rangeFrom AND rangeTo                                                ");
			query.append(" ) rebateCal                                                                          ");
			
			query.append(" WHERE 													");
			query.append(" 		a.rgtn = b.rgtn 									");
			query.append(" AND	a.sendGroupId = d.groupId							");
						 
			query.append(" AND	b.recordStatus  = 'A'								");
			query.append(" AND	a.sendGroupId	= ?									"); 
			query.append(" AND a.PROCESSINGPARTNER IS NOT NULL						");
		  	query.append(" AND a.sendRoleId IN (SELECT roleId FROM role_mst WHERE roleType IN ('SEND', 'CORP'))	");  
			query.append(" AND	a.rgtn  =	?										");
			query.append(" ORDER BY a.bookingDate asc, a.txnRefNo, b.recordStatus	");	
		   

		   
			
			
		} else  { // for oracle
			//qry.append("select listagg(mandateCode, ',') within group (order by orderPriority) as mandateType from GroupCountryMandate WHERE groupId = ? AND isActive = 'Y'");
		}

		
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("\n 2244 query  :"+query + " params: " +params , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
			//Logger.log("\n 2245 params: " +params , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
			//recordData = repository.getRepositoryItems(query, params, paramTypes, groupId);
						
			if(rgtn != null && !"".equalsIgnoreCase(rgtn))
			{
				recordData = 	retriveSavedPBCDataList(groupId, rgtn, "ReceiveTransaction");
				Logger.log("\n 2388  rgtn: " + rgtn + "\n recordData.size(): " + recordData.size()  , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
			}			
			
			if(recordData == null || recordData.isEmpty())
			{
				Logger.log("\n 2393 query  :"+query, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				Logger.log("\n 2394 query params: " + params, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
			
				recordData = repository.getRepositoryItems(query, params, paramTypes, groupId);
				Logger.log("\n 2397  params: " + params + "\n recordData.size(): " + recordData.size() , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				savePBCDataList(recordData, groupId, rgtn, "ReceiveTransaction");
				Logger.log("\n 2400  params: " + params + "\n recordData.size(): " + recordData.size()  , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
			}

			if(recordData != null && recordData.size() > 0)
			{
				RGUtil.decryptRowData(recordData, 4,5,6, 12, 13, 14, 20, 21);
				
				String [] temp = (String[])recordData.get(0);
				
				txnMap = new HashMap<String,Object>();
				
				Logger.log("\n 2264 RecvAccounting API For Txnrefno :"+temp[35], "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				String recvShareTypeComm =(temp[116]==null?"":temp[116]);				
				BigDecimal sendTxnBackChgUSd = parseBigDecimal(temp[117]==null?"0":temp[117]); 
				BigDecimal SPBC_usd_Rate = parseBigDecimal(temp[59]==null?"0":temp[59]);				
				BigDecimal fxRateRecvAgent	= parseBigDecimal(temp[83]==null?"0":temp[83]);
				BigDecimal FCAmount = parseBigDecimal(temp[17]==null?"":temp[17]);
				txnMap.put("FCAmount",""+df.format(FCAmount));

				String authorizedDateN= (temp[118]==null?"":temp[118]);//change_11
				
				Logger.log("\n 2264 temp[114]  :"+temp[114] + " SPBC_usd_Rate: " +SPBC_usd_Rate + " FCAmount: " + FCAmount + " fxRateRecvAgent: " + fxRateRecvAgent, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				BigDecimal RcvAmountBC=BigDecimal.ZERO;
				//if(SPBC_usd_Rate>0 && fxRateRecvAgent>0)
				//	RcvAmountBC = FCAmount/fxRateRecvAgent * SPBC_usd_Rate ;
				//if(SPBC_usd_Rate>0 && FCAmount>0)//change02
				//	RcvAmountBC = ((FCAmount * Double.parseDouble(temp[114]==null?"0":temp[114])) / SPBC_usd_Rate);
				//txnMap.put("RcvAmountBC",""+df.format(RcvAmountBC));
				
				try {
					if(SPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0 && FCAmount.compareTo(BigDecimal.ZERO) > 0 && fxRateRecvAgent.compareTo(BigDecimal.ZERO) > 0)	//change03 AC-1261
						RcvAmountBC = FCAmount.divide(fxRateRecvAgent, 10, BigDecimal.ROUND_HALF_UP).divide(SPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP);
					//	txnMap.put("RcvAmountBC",""+df.format(RcvAmountBC));
					//	txnMap.put("RcvAmountBC", String.format("%.3f", RcvAmountBC));  // 1242 - As said by Govinda
					//	txnMap.put("RcvAmountBC", new BigDecimal("" +RcvAmountBC).setScale(3, BigDecimal.ROUND_FLOOR));  // 1242 - As said by Govinda
					//	txnMap.put("RcvAmountBC", RcvAmountBC.setScale(3, BigDecimal.ROUND_FLOOR)); // AC - 1246
						txnMap.put("RcvAmountBC", ""+df.format(RcvAmountBC));
						Logger.log("\n 2272 RcvAmountBC  :" + RcvAmountBC, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
					} catch (Throwable t) {
						Logger.log("\n 2275 RcvAmountBC ", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL, groupId);
					}
				
				
				BigDecimal RcvAgPrincUSD=BigDecimal.ZERO;
				RcvAgPrincUSD = RcvAmountBC;
				txnMap.put("RcvAgPrincUSD",""+df.format(RcvAgPrincUSD));
				
				String rebateType ="", rebateAmount = "0", sendShareValue = "0" , sendShareType  = "", sendShareCurrency = "", sendAgencyAccount = "", recvAgencyAccount = "", SendShareValueInSettCurr = "", usdRateInSettCurr = "";
				
				HashMap<String, String> sendApiTxnReq = new HashMap<>();
				String sendTxnReq =  temp[109]==null?"":temp[109] ;   // add_20
				
				if ( !"".equals(sendTxnReq) ) {
					try {
						ArrayList<String> responseData = new ArrayList<>();
						responseData.add(sendTxnReq);
						sendApiTxnReq = new  com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser().readJSONRequestData(responseData);
						Logger.log("\n 2297 length :" + sendApiTxnReq.size(), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO, groupId);
					} catch (Throwable t) {
						Logger.log("\n 2299 Error while parsing sendTxnReq", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL, groupId);
					}
				}
				
				BigDecimal NetSrvChrgUSD = parseBigDecimal(sendApiTxnReq.get("NetSrvChrgUSD")); 

				//NetSrvChrgUSD = TCAmtUSD - calSendShareAmnt - SDSupAgComShrSPBC ;
				txnMap.put("NetSrvChrgUSD",""+df.format(NetSrvChrgUSD));
				Logger.log("\n 2307 NetSrvChrgUSD :" + df.format(NetSrvChrgUSD), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO, groupId);
				
				ArrayList<String[]> resultBackEndCharg = new ArrayList<String[]>();
				ArrayList selBKCDtlsData = new ArrayList();
				BigDecimal chargesBackEndDSlab =BigDecimal.ZERO;
				String flatPercFlag = "";
				try{
					
					chargesBackEndDSlab = parseBigDecimal(temp[123]==null?"0":temp[123]);
					flatPercFlag = temp[123]==null?"":temp[124];
					
					/*
					 * String backEndChargesApply =
					 * EnvProperties.getPropertyValue("ALN_BACKENDCHARGESAPPLY") == null ? "FALSE" :
					 * EnvProperties.getPropertyValue("ALN_BACKENDCHARGESAPPLY");
					 * 
					 * selBKCDtlsData.add(groupId); //0
					 * selBKCDtlsData.add((temp[7]==null?"":temp[7])); //1
					 * selBKCDtlsData.add((temp[8]==null?"":temp[8])); //2
					 * selBKCDtlsData.add((temp[15]==null?"":temp[15])); //3
					 * selBKCDtlsData.add((temp[16]==null?"":temp[16])); //4
					 * selBKCDtlsData.add((temp[19]==null?"":temp[19])); //5 Delivery Mode
					 * selBKCDtlsData.add((temp[44]==null?"":temp[44])); //6
					 * selBKCDtlsData.add((temp[17]==null?"":temp[17])); //7
					 * selBKCDtlsData.add((temp[121]==null?"":temp[121])); //8 t.receiverType C\B
					 * selBKCDtlsData.add(backEndChargesApply); //9
					 * 
					 * com.api.remitGuru.web.controller.GroupServiceChargeController
					 * grpSerChargeCntrl = new
					 * com.api.remitGuru.web.controller.GroupServiceChargeController();
					 * 
					 * try{ Logger.log("\n 2326 selBKCDtlsData : " + selBKCDtlsData,
					 * "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
					 * 
					 * resultBackEndCharg = grpSerChargeCntrl.getBackendChargesDtls(selBKCDtlsData);
					 * Logger.log("\n 2327 txn.chargesBackEndDSlab.size() : " +
					 * resultBackEndCharg.size() , "AutoDisbFileTransmissionDaemon.java",
					 * "recvTxnApi", null, Logger.INFO);
					 * 
					 * if(resultBackEndCharg != null && !resultBackEndCharg.isEmpty()) { for(int
					 * i=0;i<resultBackEndCharg.size();i++) { String [] tempNew = (String
					 * [])resultBackEndCharg.get(i);
					 * 
					 * if (tempNew.length >= 2) { chargesBackEndDSlab = parseBigDecimal(tempNew[0]);
					 * flatPercFlag = (tempNew[1]==null?"":tempNew[1]);
					 * Logger.log("\n 17598 txn.chargesBackEndDSlab : " + chargesBackEndDSlab +
					 * "\n txn.flatPercFlag : "+ flatPercFlag,
					 * "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
					 * }else { Logger.log("\n 17599 txn.chargesBackEndDSlab : " +
					 * chargesBackEndDSlab + "\n txn.flatPercFlag : "+ flatPercFlag,
					 * "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
					 * continue; } }
					 * 
					 * } } catch(Throwable t){ Logger.log("\n 2347Error inside getting bachend",
					 * "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t,
					 * Logger.CRITICAL,groupId); }
					 */
					
					BigDecimal receiveAmountUSD =BigDecimal.ZERO;
					BigDecimal t_recvAmount = parseBigDecimal(temp[17]); 
					
					//receiveAmountUSD = 	(t_recvAmount * Double.parseDouble(temp[77]==null?"0":temp[77]) );								
					receiveAmountUSD = 	RcvAgPrincUSD;								
				
					/*
					 * ArrayList singleTxnRbtList = new ArrayList();
					 * 
					 * //if(NetSrvChrgUSD.compareTo(BigDecimal.ZERO) > 0 ) singleTxnRbtList =
					 * getSingleTxnRebateDetailsLst(groupId,rgtn,receiveAmountUSD);
					 * 
					 * Logger.log("\n 2362 singleTxnRbtList.size():" + singleTxnRbtList.size() +
					 * " NetSrvChrgUSD: " + NetSrvChrgUSD, "AutoDisbFileTransmissionDaemon.java",
					 * "recvTxnApi", null, Logger.INFO,groupId); if (singleTxnRbtList != null &&
					 * singleTxnRbtList.size() > 0) {
					 * Logger.log("\n\n 2365 size- "+singleTxnRbtList.size()+" t_rgtn: "+rgtn +
					 * " receiveAmountUSD : "+ receiveAmountUSD ,
					 * "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
					 * 
					 * for(int y = 0; y < singleTxnRbtList.size(); y++) { try { rebateType = "" ;
					 * rebateAmount = ""; sendShareValue = "" ; sendShareType = "";
					 * sendShareCurrency = "" ; sendAgencyAccount = ""; recvAgencyAccount = "" ;
					 * usdRateInSettCurr = "";
					 * 
					 * String [] Ytemp = (String [])singleTxnRbtList.get(y); rebateType = Ytemp[0]
					 * == null ? "" : Ytemp[0]; rebateAmount = Ytemp[1] == null ? "0" : Ytemp[1];
					 * sendShareValue = Ytemp[2] == null ? "0" : Ytemp[2]; sendShareType = Ytemp[3]
					 * == null ? "" : Ytemp[3]; sendShareCurrency = Ytemp[4] == null ? "" :
					 * Ytemp[4]; sendAgencyAccount = Ytemp[5] == null ? "" : Ytemp[5];
					 * recvAgencyAccount = Ytemp[6] == null ? "" : Ytemp[6]; usdRateInSettCurr =
					 * Ytemp[7] == null ? "" : Ytemp[7]; } catch (Throwable t) {
					 * Logger.log("\n\n 2385 Error in singleTxnRbtList inner",
					 * "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL); }
					 * 
					 * Logger.log("\n 2388 rebateType:"+rebateType+"\nrebateAmount:"+rebateAmount,
					 * "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO); }
					 * 
					 * }
					 */
										
					rebateType 			= temp[126]==null?"":temp[126];
					rebateAmount 		= temp[127]==null?"0":temp[127];
					sendShareValue 		= temp[128]==null?"0":temp[128];						
					sendShareType		= temp[129]==null?"":temp[129];					
					sendShareCurrency 	= temp[130]==null?"":temp[130];				
					sendAgencyAccount 	= temp[131]==null?"":temp[131];					
					recvAgencyAccount 	= temp[132]==null?"":temp[132];
					usdRateInSettCurr  	= temp[133]==null?"":temp[133];

				}
				catch(Throwable t){
					Logger.log("\n 2394 Error in getting bachend charg", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL,groupId);
				}				
				
				/********* send agent *************************/ 
				BigDecimal SPLC_usd_rate = parseBigDecimal(temp[60]==null?"0":temp[60]);
				BigDecimal SAPSC_usd_rate = parseBigDecimal(temp[62]==null?"0":temp[62]);
				BigDecimal SACSC_usd_rate = parseBigDecimal(temp[63]==null?"0":temp[63]);
				
				/********* send  agent *************************/
				
				/********* receive agent *************************/
				
				BigDecimal RAPSC_usd_rate = parseBigDecimal(temp[77]==null?"0":temp[77]);
				BigDecimal RACSC_usd_rate = parseBigDecimal(temp[78]==null?"0":temp[78]);
				BigDecimal RSPBC_usd_Rate = parseBigDecimal(temp[79]==null?"0":temp[79]);
				BigDecimal RSPLC_usd_rate = parseBigDecimal(temp[80]==null?"0":temp[80]);
				
				/********* receive agent *************************/
				
				BigDecimal calRecvShareAmntInShareCurncy	= parseBigDecimal(temp[96]==null?"0":temp[96]); //sub agent service charge/additional commission
				BigDecimal calRecParntAgtShrAmtInShareCur	= parseBigDecimal(temp[97]==null?"0":temp[97]); //Parent agent service charge/additionalS commission
				BigDecimal calFxGainRecvShareAmnt	= parseBigDecimal(temp[98]==null?"0":temp[98]); //calFxGainRecvShareAmnt
				
				BigDecimal  safetyMargin		= parseBigDecimal(temp[84]==null?"0":temp[84]); //groupTxnSpread
				BigDecimal  volatilityMargin    = parseBigDecimal(temp[85]==null?"0":temp[85]); //rgTxnSpread 
				BigDecimal  alfaNowMargin	    = parseBigDecimal(temp[95]==null?"0":temp[95]); //txnSpread1
				BigDecimal  calRecvShareAmnt    = parseBigDecimal(temp[86]==null?"0":temp[86]);
				BigDecimal  recvVATRate 		= parseBigDecimal(temp[87]==null?"0":temp[87]);
				BigDecimal  grossRebate 		= parseBigDecimal(temp[88]==null?"0":temp[88]);
				BigDecimal  calculatedSendShareValue = parseBigDecimal(temp[89]==null?"0":temp[89]);
				BigDecimal  calRecvParentAgntShareAmnt = parseBigDecimal(temp[90]==null?"0":temp[90]);
				String superAgentSettlementCurrency = (temp[91]==null?"":temp[91]);
				BigDecimal  superAgentSettlementCurrencyRate	= parseBigDecimal(temp[92]==null?"0":temp[92]);
				BigDecimal  VATRate			= parseBigDecimal(temp[68]==null?"0":temp[68]);
				BigDecimal  AgentMargin		= parseBigDecimal(temp[69]==null?"0":temp[69]);
				BigDecimal  CustomerRate		= parseBigDecimal(temp[72]==null?"0":temp[72]);
				String agencyType		= temp[73]==null?"":temp[73];
				BigDecimal  SDSupAgComShrSPBC=    parseBigDecimal(temp[74]==null?"0":temp[74]);
				BigDecimal  USDeqvSendCurrency =  parseBigDecimal(temp[53]==null?"0":temp[53]);
				BigDecimal  fxCostWtdAvgRate =    parseBigDecimal(temp[52]==null?"0":temp[52]);
				String RACSCurr =  temp[76]==null?"0":temp[76];  //Receive Agent Commission Settlemtn Currency
				
				// AC-1150 as per logic. If RVSupAgentID > 0 then ( RVSupAgComSetCur AND RACSCurr = USD )
				
				String temp105 =  (temp[105] == null || temp[105] == "")  ? "0" : temp[105]; 
				
				txnMap.put("RVSupAgentID", "" + temp105);
				
				String RVSupAgComSetCur = "";
				String temp119 =  (temp[119] == null || temp[119] == "")  ? "0" : temp[119];
				
				if("P".equalsIgnoreCase(recvShareTypeComm))
					RVSupAgComSetCur = "USD";
				else
					RVSupAgComSetCur = "" + temp119;
				
				if((Integer.parseInt(temp105)) > 0) {
					RVSupAgComSetCur = "USD";
					RACSCurr = "USD";
				}
				
				txnMap.put("RVSupAgComSetCur","" + RVSupAgComSetCur);		
				Logger.log("\n 2356 AC-1150 logic:: \n  RVSupAgentID :" + temp105 + " RVSupAgComSetCur: " + RVSupAgComSetCur + " RACSCurr: " + RACSCurr + " recvShareTypeComm: " + recvShareTypeComm + " temp119: " + temp119 + " RSPBC_usd_Rate : " + RSPBC_usd_Rate , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				String SendAgSetlCurr =  temp[48]==null?"":temp[48] ;  //Send Agent's Settlment Currency
				String payOutBranch =  temp[108]==null?"":temp[108] ;   // javaadd
				BigDecimal servicChargeInUsd= parseBigDecimal(temp[110]==null?"0":temp[110]); //change_02
				BigDecimal addServicChargeInUsd= parseBigDecimal(temp[111]==null?"0":temp[111]);
				BigDecimal calParentAgntSendShareAmnt= parseBigDecimal(temp[112]==null?"0":temp[112]);
				BigDecimal recv_currency_Tre_rate= parseBigDecimal(temp[113]==null?"0":temp[113]);
				
				 
				BigDecimal SendChargeAgStl = parseBigDecimal(temp[56]).add(parseBigDecimal(temp[57]));
						
				BigDecimal serviceChargeVal = parseBigDecimal(temp[56]).add(parseBigDecimal(temp[57]));

				BigDecimal calSendShareAmnt = parseBigDecimal(temp[67]==null?"0":temp[67]); 
				BigDecimal TCAmtUSD = serviceChargeVal.multiply(USDeqvSendCurrency);
				
				txnMap.put("CompCodeSP",temp[45]==null?"0":temp[45]);
				txnMap.put("CompCodeSP2",temp[75]==null?"0":temp[75]);
				txnMap.put("AgentID",temp[44]==null?"":temp[44]);
				//txnMap.put("BranchCode",temp[94]==null?"":temp[94]);
				txnMap.put("BranchCode","0");
				txnMap.put("SubAgentID",0);
				txnMap.put("AccessKey","0");
				txnMap.put("SecurityKey","0");
				txnMap.put("ServiceCode",202);
				txnMap.put("UserCode",100);
				txnMap.put("PayOutRefno",temp[35]==null?"":temp[35]);
				//txnMap.put("TxnDate",temp[46]==null?"":temp[46]);
				txnMap.put("TxnDate",temp[122]==null?"":temp[122]);
				txnMap.put("PaymentRefNo",(temp[35]==null?"":temp[35])+"R");
				txnMap.put("OrgCountry",temp[7]==null?"":temp[7]);
				txnMap.put("DestCountry",temp[15]==null?"":temp[15]);
				txnMap.put("DestCurr",temp[16]==null?"":temp[16]);
				String SPLC = temp[51]==null?"":temp[51];
				txnMap.put("SSPLCCur",SPLC);
				
				Logger.log("\n 2492 temp[19]  :"+(temp[19]==null?"":temp[19]), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				/*
				if("CP".equalsIgnoreCase(temp[19]==null?"":temp[19]))
					txnMap.put("DeliveryType","1");
				else if("DC".equalsIgnoreCase(temp[19]==null?"":temp[19]))
					txnMap.put("DeliveryType","2");
				else if("WL".equalsIgnoreCase(temp[19]==null?"":temp[19]))
					txnMap.put("DeliveryType","7");
				else if("DTD".equalsIgnoreCase(temp[19]==null?"":temp[19]))
					txnMap.put("DeliveryType","8");
				else
					txnMap.put("DeliveryType","0");
				*/
				String temp19 = (temp[19] == null ? "" : temp[19]);
				if(!"".equalsIgnoreCase(temp19)){
					temp19 = EnvProperties.getPropertyValue("AccountingAPIDeliveryType_" + temp19) == null ? "" : EnvProperties.getPropertyValue("AccountingAPIDeliveryType_" + temp19);
					Logger.log("\n 2508 temp19: " + temp19, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				}	
				
				String DDeliveryType = ((temp19 == null || temp19 == "") ? "0" :temp19);
				txnMap.put("DeliveryType", DDeliveryType);
				Logger.log("\n 2512 temp[19]  :"+(temp[19]==null?"":temp[19]) + " DDeliveryType: " + DDeliveryType, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				txnMap.put("SendAgentCode",temp[65]==null?"0":temp[65]);
				//txnMap.put("SndBranchCode",temp[94]==null?"0":temp[94]);
				txnMap.put("SndBranchCode","0");
				txnMap.put("SndSubAgentID","0");
				txnMap.put("PayoutCurr",temp[16]==null?"":temp[16]);
				txnMap.put("RAPSCurr",temp[16]==null?"":temp[16]);
				txnMap.put("SendAgSetlCurr",SendAgSetlCurr);
				txnMap.put("RACSCurr",RACSCurr);
				
				String RPBC = temp[81]==null?"":temp[81]; //Receive Agent's SPBC
				String RPLC = temp[82]==null?"":temp[82]; //Receive Agent's SPLC
				
				txnMap.put("RSP2LCurr",RPLC);
				txnMap.put("RSP2BCurr",RPBC);
				
				String SPBC = temp[50]==null?"":temp[50];
				txnMap.put("SSPBCurr",SPBC);
				Logger.log("\n 2530  SPBC:"+SPBC, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				BigDecimal  BCAmount=BigDecimal.ZERO ,USDeqvCustomerRate= BigDecimal.ZERO; 

				if("F".equalsIgnoreCase(temp[55]))
					USDeqvCustomerRate = fxCostWtdAvgRate.subtract(parseBigDecimal(temp[54]));
				else
					USDeqvCustomerRate =  fxCostWtdAvgRate.subtract(fxCostWtdAvgRate.multiply(parseBigDecimal(temp[54])));

				
				BCAmount =   FCAmount.divide(USDeqvCustomerRate, 10, BigDecimal.ROUND_HALF_UP);
				
				txnMap.put("BCAmount",""+df.format(BCAmount)); 
				Logger.log("\n 2533 BCAmount:"+BCAmount, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				Logger.log("\n 2535 fxRateRecvAgentREcV:"+fxRateRecvAgent+"\nFCAmount:"+FCAmount+"\n SPBC_usd_Rate:"+SPBC_usd_Rate+"\nCustomerRate:"+CustomerRate+"\nfxCostWtdAvgRate:"+fxCostWtdAvgRate+"\ntxnrefno:"+(temp[35]==null?"":temp[35])+"\nUSDeqvCustomerRate:"+USDeqvCustomerRate, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO); 
				
				BigDecimal BAmtSPBC = BigDecimal.ZERO;
				//change AC-1490 
					//if (SPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0) {
					//    BAmtSPBC = FCAmount.divide(fxCostWtdAvgRate, 10, BigDecimal.ROUND_HALF_UP).multiply(SPBC_usd_Rate);
					//}					
				//change AC-1490 
				
				double d_SafetyFxGain = 0.0, d_VolatilityFxGain = 0.0, d_AgentFxGain = 0.0, d_ALNFxGain = 0.0, d_GrossFxGain = 0.0, d_sendAmountUSD = 0.0;
				
				try
				{
					
					String LIMITCONVERSIONRATE 	= temp[53] == null ? "" : temp[53];	//t.LIMITCONVERSIONRATE
					String convSendamount 		= temp[120] == null ? "" : temp[120];	//convSendAmount 
					// String IBR_Rate 			= temp[202] == null ? "" : temp[202];	//t.interimConversionRate		
					String IBR_Rate 			= ""+fxCostWtdAvgRate;					//t.interimConversionRate	 52	
					String sendCurrencyCode_Flag = temp[8] == null ? "" : temp[8];
					
					// if("USD".equals(temp[6] == null ? "" : temp[6])){
					if("USD".equals(sendCurrencyCode_Flag)){
						d_sendAmountUSD = ( Double.parseDouble("" + convSendamount));
					}else{
						d_sendAmountUSD = (Double.parseDouble("" + LIMITCONVERSIONRATE) * Double.parseDouble("" + convSendamount));
					}
					String Safety_Margin		= temp[84] == null ? "" : temp[84];	//t.groupTxnSpread
					d_SafetyFxGain = ( (Double.parseDouble("" + d_sendAmountUSD) * Double.parseDouble("" + Safety_Margin)) / Double.parseDouble("" + IBR_Rate) );
					
					String Volatility_Margin	= temp[85] == null ? "" : temp[85];	//t.rgTxnSpread
					d_VolatilityFxGain = ( (Double.parseDouble("" + d_sendAmountUSD) * Double.parseDouble("" + Volatility_Margin)) / Double.parseDouble("" + IBR_Rate) );
					
					String ALN_Margin			= temp[95] == null ? "" : temp[95];	//t.txnSpread1
					d_ALNFxGain = ( (Double.parseDouble("" + d_sendAmountUSD) * Double.parseDouble("" + ALN_Margin)) / Double.parseDouble("" + IBR_Rate) );
					
					String Agent_Margin			= temp[69] == null ? "" : temp[69];	//t.txnSpread2
					d_AgentFxGain = ( (Double.parseDouble("" + d_sendAmountUSD) * Double.parseDouble("" + Agent_Margin)) / Double.parseDouble("" + IBR_Rate) );
					
					d_GrossFxGain = d_SafetyFxGain + d_VolatilityFxGain + d_ALNFxGain + d_AgentFxGain;
					Logger.log("\n 2586 d_GrossFxGain :"+ d_GrossFxGain, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				}
				catch(Throwable t)
				{	
					Logger.log("\n 2577 Error while calling LIMITCONVERSIONRATE", "transaction360ReportALN_v1.jsp", "recvTxnApi", t, Logger.CRITICAL);
				}
				
				Logger.log("\n 2580 d_GrossFxGain  :"+ d_GrossFxGain   , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				
					//BigDecimal FXIssMSafMBC= BigDecimal.ZERO;
					BigDecimal d_GrossFxGain_BD = BigDecimal.valueOf(d_GrossFxGain);
					
					//if (USDeqvCustomerRate.compareTo(BigDecimal.ZERO) > 0 && fxCostWtdAvgRate.compareTo(BigDecimal.ZERO) > 0) 
					//	FXIssMSafMBC = (FCAmount.divide(USDeqvCustomerRate, 10, BigDecimal.ROUND_HALF_UP)).subtract(FCAmount.divide(fxCostWtdAvgRate, 10, BigDecimal.ROUND_HALF_UP));   //(FCAmount / Customer rate) - (FCAmount / Cost rate)
					
					//if (SPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0) 
					//	FXIssMSafMBC = FXIssMSafMBC.multiply(SPBC_usd_Rate);
									
					//if (SPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0) 
					//	BAmtSPBC =  (BCAmount.subtract(FXIssMSafMBC)).divide(SPBC_usd_Rate, 10, BigDecimal.ROUND_HALF_UP); 
					
					//(FCAmount / over all Weighted Average Cost rate / SPBC rate)
					
					//if (SPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0) 	//change03
						//BAmtSPBC =  (BCAmount.subtract(d_GrossFxGain_BD)).divide(SPBC_usd_Rate, 10, BigDecimal.ROUND_HALF_UP); 
					
				Logger.log("\n 2633 sendApiTxnReq.getBAmtSPBC :"+ sendApiTxnReq.get("BAmtSPBC") , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
						
				BAmtSPBC = parseBigDecimal(sendApiTxnReq.get("BAmtSPBC")); 	//change04
				txnMap.put("BAmtSPBC",""+df.format(BAmtSPBC));
				Logger.log("\n 2637 BAmtSPBC:"+BAmtSPBC + " df.formatBAmtSPBC:" + df.format(BAmtSPBC) + "\n FCAmount: "+ FCAmount + " USDeqvCustomerRate: "+ USDeqvCustomerRate + " fxCostWtdAvgRate: "+ fxCostWtdAvgRate + " BCAmount: "+ BCAmount + " SPBC_usd_Rate : "+ SPBC_usd_Rate , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				BigDecimal FXGainLossBC= BigDecimal.ZERO;
				if(SPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0) 
					FXGainLossBC = BAmtSPBC.subtract(RcvAmountBC).multiply(SPBC_usd_Rate);
				
				txnMap.put("FXGainLossBC",""+df.format(FXGainLossBC));
				Logger.log("\n 2547 FXGainLossBC:"+FXGainLossBC, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				///////////////////////////////// fxMarginBc /////////////////////
				BigDecimal sendAmtEquBasedOnFxCostWtdAvgRate= FCAmount.divide(fxCostWtdAvgRate,10, BigDecimal.ROUND_HALF_UP); 
				
				Logger.log("\n 2551 sendAmtEquBasedOnFxCostWtdAvgRate:"+sendAmtEquBasedOnFxCostWtdAvgRate, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				BigDecimal sendAmtEquBasedOnCustomerRate=BigDecimal.ZERO;
				sendAmtEquBasedOnCustomerRate = FCAmount.divide(CustomerRate,10, BigDecimal.ROUND_HALF_UP);
				sendAmtEquBasedOnCustomerRate = FCAmount.divide(USDeqvCustomerRate,10, BigDecimal.ROUND_HALF_UP);
				
				Logger.log("\n 2629 sendAmtEquBasedOnCustomerRate:"+sendAmtEquBasedOnCustomerRate, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				BigDecimal diffAmtBetweenFxCostRateAndCustRate = BigDecimal.ZERO;
					diffAmtBetweenFxCostRateAndCustRate = sendAmtEquBasedOnCustomerRate.subtract(sendAmtEquBasedOnFxCostWtdAvgRate);
					
				Logger.log("\n 2634 diffAmtBetweenFxCostRateAndCustRate:"+diffAmtBetweenFxCostRateAndCustRate, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				BigDecimal totalspread = parseBigDecimal(temp[54]==null?"0":temp[54]);
				BigDecimal marginSendCurr = BigDecimal.ZERO;
				
				if(totalspread.compareTo(BigDecimal.ZERO) > 0)
					marginSendCurr = diffAmtBetweenFxCostRateAndCustRate.divide(totalspread,10, BigDecimal.ROUND_HALF_UP);
					
				Logger.log("\n 2642 marginSendCurr:"+marginSendCurr+"\ntotalspread:"+totalspread, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				BigDecimal alfaNowMarginBC=BigDecimal.ZERO;
				alfaNowMarginBC = alfaNowMargin.multiply(marginSendCurr);

				BigDecimal safetyMarginBC=BigDecimal.ZERO;
				safetyMarginBC = safetyMargin.multiply(marginSendCurr);

				BigDecimal volatilityMarginBC=BigDecimal.ZERO;
				volatilityMarginBC = volatilityMargin.multiply(marginSendCurr);

				BigDecimal agentMarginBC=BigDecimal.ZERO;
				agentMarginBC = AgentMargin.multiply(marginSendCurr);

				BigDecimal totalMarginBC=BigDecimal.ZERO;
				totalMarginBC = totalspread.multiply(marginSendCurr);

				Logger.log("\n 2659 alfaNowMargin:"+alfaNowMargin+"\nsafetyMargin:"+safetyMargin+"\nvolatilityMargin:"+volatilityMargin+"\nagentMargin:"+AgentMargin+"\ntotalspread:"+totalspread, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				//////////////////////////////below new margin logic not used using above old logic//////////////////////////////////////////////////// 
				
				BigDecimal ALNFxGain = BigDecimal.ZERO;
				if (USDeqvCustomerRate.compareTo(BigDecimal.ZERO) > 0 && fxCostWtdAvgRate.compareTo(BigDecimal.ZERO) > 0) {
				    ALNFxGain = FCAmount.divide(USDeqvCustomerRate, 10, BigDecimal.ROUND_HALF_UP)
				                        .subtract(FCAmount.divide(fxCostWtdAvgRate, 10, BigDecimal.ROUND_HALF_UP));
				}

				Logger.log("\n 2677 ALNFxGain:"+ALNFxGain, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				BigDecimal	totalMarginNew = BigDecimal.ZERO;
				if(totalspread.compareTo(BigDecimal.ZERO) > 0)
					totalMarginNew = ALNFxGain.divide(totalspread,10, BigDecimal.ROUND_HALF_UP);
				
				BigDecimal alfaNowMarginAfterConv =BigDecimal.ZERO;
				alfaNowMarginAfterConv = alfaNowMargin.multiply(totalMarginNew);
				
				BigDecimal safetyMarginAfterConv=BigDecimal.ZERO;
				safetyMarginAfterConv = safetyMargin.multiply(totalMarginNew);
				
				BigDecimal volatilityMarginAfterConv=BigDecimal.ZERO;
				volatilityMarginAfterConv = volatilityMargin.multiply(totalMarginNew);
				
				BigDecimal agentMarginAfterConv=BigDecimal.ZERO;
				agentMarginAfterConv = AgentMargin.multiply(totalMarginNew);
				
				Logger.log("\n 2683 ALNFxGain:"+ALNFxGain+"\ntotalMarginNew:"+totalMarginNew+"\nalfaNowMarginAfterConv:"+alfaNowMarginAfterConv+"\nsafetyMarginAfterConv:"+safetyMarginAfterConv+"\nvolatilityMarginAfterConv:"+volatilityMarginAfterConv+"\nagentMarginAfterConv:"+agentMarginAfterConv+"\n(alfaNowMargin+safetyMargin+volatilityMargin ):"+alfaNowMargin+safetyMargin.add(volatilityMargin ), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				

				//////////////////////////////////////////////////////////
				
				
				BigDecimal FXMarginBC = BigDecimal.ZERO;

				FXMarginBC =( alfaNowMarginBC.add(safetyMarginBC).add(volatilityMarginBC)).multiply(SPBC_usd_Rate);

					
					//FXMarginBC = (FCAmount/(USDeqvCustomerRate + AgentMargin)) - (FCAmount/ fxCostWtdAvgRate);//( FCamount/(USD eqv Customer Rate + Agent Margin) ) - FCamount/FX Cost Rate (Wtd Avg)
			
				txnMap.put("FXMarginBC",""+df.format(FXMarginBC));
				
				Logger.log("\n 2698 FXMarginBC:"+FXMarginBC+"\nalfaNowMargin:"+alfaNowMargin, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				////////////////////////////////////////////////////////////////
				
				BigDecimal IssuanceMarginBC=BigDecimal.ZERO;
				//IssuanceMarginBC = FXMarginBC - safetyMarginBC; //old
				IssuanceMarginBC = alfaNowMarginBC.multiply(SPBC_usd_Rate); ///new 29_11_2023
				
				//if(FXMarginBC>0)
					//IssuanceMarginBC =  ( FXMarginBC /  (alfaNowMargin+safetyMargin+volatilityMargin )) * alfaNowMargin  ; //new 
				
				txnMap.put("IssuanceMarginBC",""+df.format(IssuanceMarginBC));
				
				Logger.log("\n 2711 IssuanceMarginBC:"+IssuanceMarginBC+"\n((alfaNowMargin+safetyMargin+volatilityMargin ) * alfaNowMargin ) :"+( (alfaNowMargin.add(safetyMargin).add(volatilityMargin) ).multiply(alfaNowMargin) ) , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
				
				BigDecimal SaftyMarginBC=BigDecimal.ZERO;
				//SaftyMarginBC =FXMarginBC - IssuanceMarginBC ;
				SaftyMarginBC = safetyMarginBC.add(volatilityMarginBC).multiply(SPBC_usd_Rate) ;
				txnMap.put("SaftyMarginBC",""+df.format(SaftyMarginBC));
				
				BigDecimal PayoutSP2BCAmount=BigDecimal.ZERO;
				PayoutSP2BCAmount = RcvAmountBC.multiply(SPBC_usd_Rate);
				txnMap.put("PayoutSP2BCAmount",""+df.format(PayoutSP2BCAmount));
				
				txnMap.put("SendCompanyCd",temp[45]==null?"0":temp[45]);
				txnMap.put("ReceiveCompanyCd",temp[75]==null?"0":temp[75]);
				
				//double sendAgentServiceProvCountryTax= Double.parseDouble(temp[101]==null?"0":temp[101]);
				//double recvAgentServiceProvCountryTax= Double.parseDouble(temp[102]==null?"0":temp[102]); // temprary check
				BigDecimal sendAgentServiceProvCountryTax= parseBigDecimal(temp[68]==null?"0":temp[68]);
				BigDecimal recvAgentServiceProvCountryTax= parseBigDecimal(temp[87]==null?"0":temp[87]);
				Logger.log("\n 2729 send sendAgentServiceProvCountryTax:"+sendAgentServiceProvCountryTax+":recvAgentServiceProvCountryTax:"+recvAgentServiceProvCountryTax, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				ArrayList resultCommission = new ArrayList();
				BigDecimal sendCommissonSubAgentSERVICECHARGE=BigDecimal.ZERO,sendCommissonSubAgentAdditionalSERVICECHARGE=BigDecimal.ZERO,sendCommissonParentAgentSERVICECHARGE=BigDecimal.ZERO,sendCommissonParentAgentAdditionalSERVICECHARGE=BigDecimal.ZERO;
				BigDecimal recvCommissonSubAgentSERVICECHARGE=BigDecimal.ZERO,recvCommissonSubAgentAdditionalSERVICECHARGE=BigDecimal.ZERO,recvCommissonParentAgentSERVICECHARGE=BigDecimal.ZERO,recvCommissonParentAgentAdditionalSERVICECHARGE=BigDecimal.ZERO;
				BigDecimal sendCommissionOnServicChargeReceiveSubAgent=BigDecimal.ZERO; 
				BigDecimal sendCommissionOnAdditionalServicChargeReceiveSubAgent=BigDecimal.ZERO;
				BigDecimal sendCommissionOnServicChargeReceiveParentAgent=BigDecimal.ZERO;
				BigDecimal sendCommissionOnAdditionalServicChargeReceiveParentAgent=BigDecimal.ZERO;
				
				try{
					resultCommission = getSendAgentCommData( groupId, temp);
					Logger.log("\n 2741 send resultCommission:"+resultCommission.size() , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
					
					sendCommissonSubAgentSERVICECHARGE 				= safeParseBigDecimal(resultCommission, 0);
					sendCommissonSubAgentAdditionalSERVICECHARGE	= safeParseBigDecimal(resultCommission, 1);
					sendCommissonParentAgentSERVICECHARGE 			= safeParseBigDecimal(resultCommission, 2);
					sendCommissonParentAgentAdditionalSERVICECHARGE = safeParseBigDecimal(resultCommission, 3); 
					
					Logger.log("\n 2748 sendCommissonSubAgentSERVICECHARGE:"+sendCommissonSubAgentSERVICECHARGE+"\nsendCommissonSubAgentAdditionalSERVICECHARGE:"+sendCommissonSubAgentAdditionalSERVICECHARGE+"\nsendCommissonParentAgentSERVICECHARGE:"+sendCommissonParentAgentSERVICECHARGE+"\nsendCommissonParentAgentAdditionalSERVICECHARGE:"+sendCommissonParentAgentAdditionalSERVICECHARGE, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
					
									
					//////////////////////////// send subAgent And ParentAgent start /// ////////////////////////////////
					
					if ((sendCommissonSubAgentSERVICECHARGE.compareTo(BigDecimal.ZERO) > 0) && (USDeqvSendCurrency.compareTo(BigDecimal.ZERO) > 0))
						sendCommissionOnServicChargeReceiveSubAgent = sendCommissonSubAgentSERVICECHARGE.multiply(USDeqvSendCurrency) ;
					
					if ((sendCommissonSubAgentAdditionalSERVICECHARGE.compareTo(BigDecimal.ZERO) > 0) && (USDeqvSendCurrency.compareTo(BigDecimal.ZERO) > 0))
						sendCommissionOnAdditionalServicChargeReceiveSubAgent = sendCommissonSubAgentAdditionalSERVICECHARGE.multiply(USDeqvSendCurrency) ;

					if ((sendCommissonParentAgentSERVICECHARGE.compareTo(BigDecimal.ZERO) > 0) )
						sendCommissionOnServicChargeReceiveParentAgent = sendCommissonParentAgentSERVICECHARGE.multiply(BigDecimal.ONE) ;
					
					if ((sendCommissonParentAgentAdditionalSERVICECHARGE.compareTo(BigDecimal.ZERO) > 0) )
						sendCommissionOnAdditionalServicChargeReceiveParentAgent = sendCommissonParentAgentAdditionalSERVICECHARGE.multiply(BigDecimal.ONE) ;

					////////////////////////// send subAgent And ParentAgent  end /// ////////////////////////////////
				}
				catch(Throwable t)
				{
					Logger.log("\n 2766 Error in getSendAgentCommData", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL,groupId);
					
				}
				
				resultCommission = new ArrayList();
				BigDecimal recvCommissionOnServicChargeReceiveSubAgent=BigDecimal.ZERO;			
				BigDecimal recvCommissionOnAdditionalServicChargeReceiveSubAgent=BigDecimal.ZERO;
				BigDecimal recvCommissionOnServicChargeReceiveParentAgent=BigDecimal.ZERO;
				BigDecimal recvCommissionOnAdditionalServicChargeReceiveParentAgent=BigDecimal.ZERO;
				
				try{
					resultCommission = getRecvAgentCommData( groupId, temp);
					Logger.log("\n 2778 resultCommission:"+resultCommission.size() , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
					
					recvCommissonSubAgentSERVICECHARGE 				= safeParseBigDecimal(resultCommission, 0); 
					recvCommissonSubAgentAdditionalSERVICECHARGE	= safeParseBigDecimal(resultCommission, 1);
					recvCommissonParentAgentSERVICECHARGE 			= safeParseBigDecimal(resultCommission, 2);
					recvCommissonParentAgentAdditionalSERVICECHARGE = safeParseBigDecimal(resultCommission, 3);
					
					Logger.log("\n 2785 recvCommissonSubAgentSERVICECHARGE:"+recvCommissonSubAgentSERVICECHARGE+"\nrecvCommissonSubAgentAdditionalSERVICECHARGE:"+recvCommissonSubAgentAdditionalSERVICECHARGE+"\nrecvCommissonParentAgentSERVICECHARGE:"+recvCommissonParentAgentSERVICECHARGE+"\nrecvCommissonParentAgentAdditionalSERVICECHARGE:"+recvCommissonParentAgentAdditionalSERVICECHARGE, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
					
					//////////////////////////// recv subAgent And ParentAgent start /// ////////////////////////////////
				
					 if ((fxRateRecvAgent.compareTo(BigDecimal.ZERO) > 0) &&   (recvCommissonSubAgentSERVICECHARGE.compareTo(BigDecimal.ZERO) > 0))
						recvCommissionOnServicChargeReceiveSubAgent = recvCommissonSubAgentSERVICECHARGE.divide(fxRateRecvAgent,10, BigDecimal.ROUND_HALF_UP) ;
					
					if((fxRateRecvAgent.compareTo(BigDecimal.ZERO) > 0)  &&   (recvCommissonSubAgentAdditionalSERVICECHARGE.compareTo(BigDecimal.ZERO) > 0)) 
						recvCommissionOnAdditionalServicChargeReceiveSubAgent = recvCommissonSubAgentAdditionalSERVICECHARGE.divide(fxRateRecvAgent,10, BigDecimal.ROUND_HALF_UP) ;
					
					if((fxRateRecvAgent.compareTo(BigDecimal.ZERO) > 0)   &&   (recvCommissonParentAgentSERVICECHARGE.compareTo(BigDecimal.ZERO) > 0)) 
						recvCommissionOnServicChargeReceiveParentAgent = recvCommissonParentAgentSERVICECHARGE.divide(fxRateRecvAgent,10, BigDecimal.ROUND_HALF_UP) ;
					
					if((fxRateRecvAgent.compareTo(BigDecimal.ZERO) > 0)   &&   (recvCommissonParentAgentAdditionalSERVICECHARGE.compareTo(BigDecimal.ZERO) > 0)) 
						recvCommissionOnAdditionalServicChargeReceiveParentAgent = recvCommissonParentAgentAdditionalSERVICECHARGE.divide(fxRateRecvAgent,10, BigDecimal.ROUND_HALF_UP) ;
					
					Logger.log("\n 2797 recvCommissonSubAgentSERVICECHARGE:"+recvCommissonSubAgentSERVICECHARGE+"\n recvCommissionOnServicChargeReceiveSubAgent:"+recvCommissionOnServicChargeReceiveSubAgent, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
					Logger.log("\n 2798 recvCommissonSubAgentAdditionalSERVICECHARGE:"+recvCommissonSubAgentAdditionalSERVICECHARGE+"\n recvCommissionOnAdditionalServicChargeReceiveSubAgent:"+recvCommissionOnAdditionalServicChargeReceiveSubAgent, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				

					////////////////////////// recv subAgent And ParentAgent  end /// ////////////////////////////////
				}
				catch(Throwable t)
				{
					Logger.log("\n 2805 Error in getRecvAgentCommData", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL,groupId);
				}
				
				//E85+E86 
				BigDecimal recvAgentE85_E86CommTotalAmount = BigDecimal.ZERO;
				 recvAgentE85_E86CommTotalAmount = (recvCommissionOnServicChargeReceiveSubAgent.add(recvCommissionOnAdditionalServicChargeReceiveSubAgent));
				 
				 //C85+C86 
				 BigDecimal recvAgentC85_C86CommTotalServiceAddServiceAmount = BigDecimal.ZERO;
				 recvAgentC85_C86CommTotalServiceAddServiceAmount = recvCommissonSubAgentSERVICECHARGE.add(recvCommissonSubAgentAdditionalSERVICECHARGE);
				Logger.log("\n 2816 test recvAgentE85_E86CommTotalAmount:"+recvAgentE85_E86CommTotalAmount, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				BigDecimal CommExpAmount=BigDecimal.ZERO;
				//CommExpAmount = calRecvShareAmnt * RSPLC_usd_rate;
				//CommExpAmount = Double.parseDouble(""+df.format(recvAgentE85_E86CommTotalAmount)) * SPLC_usd_rate;
				if(RSPLC_usd_rate.compareTo(BigDecimal.ZERO) > 0)
					CommExpAmount = calRecvShareAmnt.divide(RSPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP);
				Logger.log("\n 2822 test calRecvShareAmnt:"+calRecvShareAmnt, "AutoDisbFileTransmissionDaemon.java", "sdkRec", null, Logger.INFO,groupId);
				txnMap.put("CommExpAmount",""+df.format(CommExpAmount));
				
				BigDecimal RcvAgCommUSD=BigDecimal.ZERO;
				//RcvAgCommUSD = calRecvShareAmnt;
				RcvAgCommUSD = calRecvShareAmnt;
				txnMap.put("RcvAgCommUSD",""+df.format(RcvAgCommUSD));
				
				BigDecimal CommExpAmountAgStl=BigDecimal.ZERO;
				
				// if("P".equalsIgnoreCase(recvShareTypeComm)) //change as per document and mail SUB: Ph-II | CR-AC-1150 | Receive Accounting API Changes | AlfaNow
				if("USD".equalsIgnoreCase(RACSCurr))
					CommExpAmountAgStl = RcvAgCommUSD;
				else
					CommExpAmountAgStl = calRecvShareAmntInShareCurncy;
				
				txnMap.put("CommExpAmountAgStl",""+df.format(CommExpAmountAgStl));
				
				Logger.log("\n 2739 CommExpAmountAgStl :  " + CommExpAmountAgStl + " RACSCurr : " + RACSCurr + " recvShareTypeComm : " + recvShareTypeComm + " RcvAgCommUSD : " + RcvAgCommUSD + " calRecvShareAmntInShareCurncy : " + calRecvShareAmntInShareCurncy , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal CommExpBC=BigDecimal.ZERO;
				if( RSPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0)
				CommExpBC = calRecvShareAmnt.divide(RSPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP);
				//CommExpBC = recvAgentE85_E86CommTotalAmount * SPBC_usd_Rate;
				txnMap.put("CommExpBC",""+df.format(CommExpBC));
				
				BigDecimal CommExpAmtVAT=BigDecimal.ZERO;
				//CommExpAmtVAT = calRecvShareAmnt * recvVATRate * RSPLC_usd_rate;
				CommExpAmtVAT = CommExpAmount.multiply(recvAgentServiceProvCountryTax);
				txnMap.put("CommExpAmtVAT",""+df.format(CommExpAmtVAT));
				
				Logger.log("\n 2853 recvAgentServiceProvCountryTax:"+recvAgentServiceProvCountryTax+"\n CommExpAmount:"+CommExpAmount, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal CommExpBCVAT=BigDecimal.ZERO;
				//CommExpBCVAT = calRecvShareAmnt * recvVATRate ;
				CommExpBCVAT = CommExpBC.multiply(recvAgentServiceProvCountryTax) ;
				txnMap.put("CommExpBCVAT",""+df.format(CommExpBCVAT));
				
				BigDecimal CommExpAmtVATAgStl=BigDecimal.ZERO;
				//CommExpAmtVATAgStl = calRecvShareAmnt * recvVATRate * RACSC_usd_rate ;
				CommExpAmtVATAgStl = CommExpAmountAgStl.multiply(recvAgentServiceProvCountryTax) ;
				txnMap.put("CommExpAmtVATAgStl",""+df.format(CommExpAmtVATAgStl));
				
				//txnMap.put("CommIncAmountLC","0");
				//txnMap.put("CommIncBC","0");
				//txnMap.put("CommIncAmtLCVAT","0");
				//txnMap.put("CommIncBCVAT","0");
				
				//txnMap.put("RcvAgVCommSPLC","0");
				//txnMap.put("RcvAgVCommSPBC","0");
				//txnMap.put("RcvAgComVATSPLC","0");
				//txnMap.put("RcvAgComVATSPBC","0");
				
				BigDecimal RcvAgComShUSD=BigDecimal.ZERO;
				RcvAgComShUSD = RcvAgCommUSD  ;
				txnMap.put("RcvAgComShUSD",""+df.format(RcvAgComShUSD));
				Logger.log("\n 2878 df.format(RcvAgComShUSD):"+ df.format(RcvAgComShUSD), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				
				BigDecimal RcvAgComShSP2BC=BigDecimal.ZERO;
				//RcvAgComShSP2BC = calRecvShareAmnt * RSPLC_usd_rate ;
				if(RSPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0)
					RcvAgComShSP2BC = RcvAgComShUSD.divide(RSPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP) ;  // doubt case in flat or percent
				txnMap.put("RcvAgComShSP2BC",""+df.format(RcvAgComShSP2BC));
				
				BigDecimal RcvAgComShRACSC=BigDecimal.ZERO;
				RcvAgComShRACSC = calRecvShareAmntInShareCurncy  ;
				txnMap.put("RcvAgComShRACSC",""+df.format(RcvAgComShRACSC));
				
			
				//txnMap.put("RcvAgVCommSP2LC","0");
				//txnMap.put("RcvAgVCommSP2BC","0");
				//txnMap.put("RcvAgComVATSP2LC","0");
				//txnMap.put("RcvAgComVATSP2BC","0");
				
				BigDecimal totServiceCharge= parseBigDecimal(temp[56]==null?"0":temp[56]).add(parseBigDecimal(temp[57]==null?"0":temp[57]));
						
				//txnMap.put("TCAmtUSD",""+df.format(totServiceCharge));
				//txnMap.put("OutVATNoCommSPBC","0");
				//txnMap.put("OutVATNoCommUSD","0");
				//txnMap.put("OutVATAppComSPBC","0");
				txnMap.put("OutVATAppComSPLC","0");
				//txnMap.put("OutVATComSPBC","0");
				//txnMap.put("OutVATComSPLC","0");
				//txnMap.put("CommShRcvSPUSD","0");
				//txnMap.put("CommShRcvSPBC","0");
				//txnMap.put("CommShSendSP2BC","0");
				//txnMap.put("VATableComShSP2LC","0");
				//txnMap.put("VATableComShSP2BC","0");
				//txnMap.put("VATOnComShSP2LC","0");
				//txnMap.put("VATOnComShSP2BC","0");
				
				Logger.log("\n 2914 temp[70]: " + temp[70] , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				BigDecimal BackendChargeFC=BigDecimal.ZERO;
				BigDecimal BackendChargeInUSD=BigDecimal.ZERO;
				if("RECV".equalsIgnoreCase(temp[70]==null?"0":temp[70]))
				{
					recvVATRate = recvVATRate;
					//BackendChargeFC = Double.parseDouble(temp[71]==null?"0":temp[71]) ;
					BackendChargeFC = chargesBackEndDSlab ;
					if(fxRateRecvAgent.compareTo(BigDecimal.ZERO) > 0){
					if("F".equals(flatPercFlag))
						BackendChargeInUSD = chargesBackEndDSlab.divide(fxRateRecvAgent,10, BigDecimal.ROUND_HALF_UP) ;
					else
						BackendChargeInUSD = chargesBackEndDSlab.divide(fxRateRecvAgent,10, BigDecimal.ROUND_HALF_UP) ;
					}
					Logger.log("\n 2928 BackendChargeInUSD: " + BackendChargeInUSD , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				}
				else{
					recvVATRate = VATRate;
					//BackendChargeFC = Double.parseDouble(temp[71]==null?"0":temp[71]) * Double.parseDouble(temp[72]==null?"0":temp[72]) ;
					BackendChargeFC = chargesBackEndDSlab ;
					if(USDeqvCustomerRate.compareTo(BigDecimal.ZERO) > 0) {
					if("F".equals(flatPercFlag))
						BackendChargeInUSD = chargesBackEndDSlab.divide(USDeqvCustomerRate,10, BigDecimal.ROUND_HALF_UP) ;
					else
						BackendChargeInUSD = chargesBackEndDSlab.divide(USDeqvCustomerRate,10, BigDecimal.ROUND_HALF_UP) ;		
					}
					Logger.log("\n 2940 BackendChargeInUSD: " + BackendChargeInUSD , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				}
			
				BackendChargeFC = parseBigDecimal(sendApiTxnReq.get("BackendChargeFC")==null?"0":sendApiTxnReq.get("BackendChargeFC"));
				
				txnMap.put("BackendChargeFC",""+df.format(BackendChargeFC)); 
				
				BigDecimal BackendChargeBC=BigDecimal.ZERO;
				//BackendChargeBC = BackendChargeFC / USDeqvCustomerRate ;
				
				//if(BackendChargeInUSD > 0)
					//BackendChargeBC = BackendChargeInUSD * SPBC_usd_Rate ;
				BackendChargeBC = parseBigDecimal(sendApiTxnReq.get("BackendChargeBC")==null?"0":sendApiTxnReq.get("BackendChargeBC"));
				
				txnMap.put("BackendChargeBC",""+df.format(BackendChargeBC)); 
				
				BigDecimal BackChrgSPLC=BigDecimal.ZERO;
				
				if(SPLC_usd_rate.compareTo(BigDecimal.ZERO) > 0 && BackendChargeInUSD.compareTo(BigDecimal.ZERO) > 0 )
					BackChrgSPLC  = BackendChargeInUSD.divide(SPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP); 
					//BackChrgSPLC  = BackendChargeBC/RSPLC_usd_rate; 
				
				txnMap.put("BackChrgSPLC",""+df.format(BackChrgSPLC));
				
				Logger.log("\n 2964 df.format(BackChrgSPLC): " + df.format(BackChrgSPLC) , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal BackChrgUSD=BigDecimal.ZERO;
				//if( BackendChargeInUSD > 0 )
					//BackChrgUSD = BackendChargeInUSD ;
				
				BackChrgUSD = sendTxnBackChgUSd;
				txnMap.put("BackChrgUSD",""+df.format(BackChrgUSD)); 
				
				BigDecimal BackChrgVATRSPLC=BigDecimal.ZERO;
				if(RSPLC_usd_rate.compareTo(BigDecimal.ZERO) > 0 )
					BackChrgVATRSPLC  = ( BackChrgUSD.multiply(recvAgentServiceProvCountryTax) ).divide(RSPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP); 	
					//BackChrgVATRSPLC  =  BackChrgUSD / ( recvAgentServiceProvCountryTax  * RSPLC_usd_rate ); 
					//BackChrgVATRSPLC  = BackChrgSPLC*recvVATRate / SPLC_usd_rate ; 
				
				txnMap.put("BackChrgVATRSPLC",""+df.format(BackChrgVATRSPLC)); //11_03_2024
				
				BigDecimal RcvSPBackChrgShUSD=BigDecimal.ZERO;
				if( BackendChargeBC.compareTo(BigDecimal.ZERO) > 0 )
					RcvSPBackChrgShUSD = BackendChargeBC;
				//txnMap.put("RcvSPBackChrgShUSD",""+df.format(BackendChargeBC));
				
				BigDecimal RcvSPBackChrgShSPBC=BigDecimal.ZERO;
				if( BackendChargeInUSD.compareTo(BigDecimal.ZERO) > 0 )
					RcvSPBackChrgShSPBC = BackendChargeInUSD.multiply(RSPBC_usd_Rate) ;
				txnMap.put("RcvSPBackChrgShSPBC",""+df.format(RcvSPBackChrgShSPBC)); 
				
				BigDecimal RcvSPBackChrgShBPC=BigDecimal.ZERO;
				//RcvSPBackChrgShBPC = (BackendChargeFC * USDeqvSendCurrency) * USDeqvCustomerRate ;
				if( BackendChargeFC.compareTo(BigDecimal.ZERO) > 0)
					RcvSPBackChrgShBPC = BackendChargeFC ;
				txnMap.put("RcvSPBackChrgShBPC",""+df.format(RcvSPBackChrgShBPC));
				
				BigDecimal BackChrgSP2BC=BigDecimal.ZERO;
				//BackChrgSP2BC = BackendChargeFC * RSPBC_usd_Rate ;
				if( RSPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0 )
					BackChrgSP2BC = BackChrgUSD.divide(RSPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP)  ; //BackChrgUSD / Receive SPBC rate
					//BackChrgSP2BC = RcvSPBackChrgShSPBC ;
				txnMap.put("BackChrgSP2BC",""+df.format(BackChrgSP2BC));
				
				//txnMap.put("RcvSPBackChrgSP2LC","0");
				
				Logger.log("\n 3006 df.format(BacBackChrgSP2BCkChrgSPLC): " + df.format(BackChrgSP2BC) , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal SndSPBackChrgShSPBC=BigDecimal.ZERO;
				if( BackendChargeFC.compareTo(BigDecimal.ZERO) > 0 )
					SndSPBackChrgShSPBC = (BackendChargeFC.multiply(USDeqvSendCurrency)).multiply(RSPBC_usd_Rate) ;
				//txnMap.put("SndSPBackChrgShSPBC",""+df.format(SndSPBackChrgShSPBC));
				
				
				//txnMap.put("BackChrgIncRcvBPC","0");
				//txnMap.put("BackChrgIncRcvSPBC","0");
				//txnMap.put("VATableBkChrgSPBC","0");
				//txnMap.put("BkChrgVATSPLC","0");
				//txnMap.put("BkChrgVATSPBC","0");
				
				BigDecimal BkChrgSndSPShBPC=BigDecimal.ZERO;
				BkChrgSndSPShBPC = RcvSPBackChrgShBPC;
				//txnMap.put("BkChrgSndSPShBPC",""+df.format(BkChrgSndSPShBPC));
				Logger.log("\n 3214 df.format(BkChrgSndSPShBPC): " + df.format(BkChrgSndSPShBPC) , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
								
				//txnMap.put("BkChrgSndSPShSP2BC","0");
				//txnMap.put("BkChrgSndSPShUSD","0");
				//txnMap.put("BkChrgRcvSPShSPBC","0");
				
				BigDecimal RebateBPC=BigDecimal.ZERO;
				//RebateBPC = grossRebate * fxRateRecvAgent;
				//RebateBPC = Double.parseDouble(rebateAmount) * fxCostWtdAvgRate;
				if(Double.parseDouble(rebateAmount)>0)
					RebateBPC = parseBigDecimal(rebateAmount).divide( (parseBigDecimal(temp[114]==null?"0":temp[114])) ,10, BigDecimal.ROUND_HALF_UP);
				txnMap.put("RebateBPC",""+df.format(RebateBPC));
				Logger.log("\n 3226 df.format(RebateBPC): " + df.format(RebateBPC) , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);				
				
				BigDecimal RebateSPBC=BigDecimal.ZERO;
				//RebateSPBC = grossRebate * RSPBC_usd_Rate;
				if(Double.parseDouble(rebateAmount)>0)
					RebateSPBC =parseBigDecimal(rebateAmount).divide(RSPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP);
				txnMap.put("RebateSPBC",""+df.format(RebateSPBC));
				Logger.log("\n 3233 df.format(RebateSPBC): " + df.format(RebateSPBC) , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal RebateUSD=BigDecimal.ZERO;
				//if(RSPBC_usd_Rate>0 && recvVATRate>0)
					RebateUSD = parseBigDecimal(rebateAmount);
					//RebateUSD =  grossRebate / (RSPBC_usd_Rate+recvVATRate);
				txnMap.put("RebateUSD",""+df.format(RebateUSD));
				
				Logger.log("\n 3047 df.format(RebateUSD): " + df.format(RebateUSD) , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal VATableRebateSPLC=BigDecimal.ZERO;
				if( RSPLC_usd_rate.compareTo(BigDecimal.ZERO) > 0 )
				VATableRebateSPLC=(parseBigDecimal(rebateAmount).divide((BigDecimal.ONE.add(recvAgentServiceProvCountryTax)) ,10, BigDecimal.ROUND_HALF_UP).divide(RSPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP));
				txnMap.put("VATableRebateSPLC",""+df.format(VATableRebateSPLC)); //pass blank   /// till this
				
				BigDecimal VATableRebateUSD=BigDecimal.ZERO; //=+C27/(1+E36%)
				if(Double.parseDouble(rebateAmount)>0)
					VATableRebateUSD = parseBigDecimal(rebateAmount).multiply(BigDecimal.ONE).divide(BigDecimal.ONE.add(recvAgentServiceProvCountryTax),10, BigDecimal.ROUND_HALF_UP) ;
				txnMap.put("VATableRebateUSD",""+df.format(VATableRebateUSD)); // change_26
				Logger.log("rebateAmount 19:"+rebateAmount, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);

				BigDecimal VATableRebateSPBC=BigDecimal.ZERO;
				//VATableRebateSPBC=(RebateUSD/(1+recvVATRate)) * RSPBC_usd_Rate;
				//VATableRebateSPBC=(Double.parseDouble(rebateAmount)/(1+recvAgentServiceProvCountryTax)) * RSPBC_usd_Rate;
				if(RSPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0)
					VATableRebateSPBC= VATableRebateUSD.divide(RSPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP);
				txnMap.put("VATableRebateSPBC",""+df.format(VATableRebateSPBC));
				
				BigDecimal RebateOutVATSPBC=BigDecimal.ZERO;
				//if(RSPBC_usd_Rate>0 && recvVATRate>0)
					RebateOutVATSPBC= VATableRebateSPBC.multiply(sendAgentServiceProvCountryTax) ;
					//RebateOutVATSPBC= VATableRebateSPBC * recvAgentServiceProvCountryTax ;
				txnMap.put("RebateOutVATSPBC",""+df.format(RebateOutVATSPBC));
				
				Logger.log("\n 3073 df.format(RebateOutVATSPBC): " + df.format(RebateOutVATSPBC) , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				//txnMap.put("RebateSPShUSD","0");
				//txnMap.put("RebateRcvSPShSP2BC","0");
				//txnMap.put("VatableRbtSndSPShSPLC","0");
				
				//txnMap.put("VatableRbtSndSPShSPBC","0");
				//txnMap.put("RbtVATSndSPShSPLC","0");
				//txnMap.put("RbtVATSndSPShSPBC","0");
				
				BigDecimal SATotRebateUSD=BigDecimal.ZERO;
				SATotRebateUSD = ( parseBigDecimal(sendShareValue) );
				txnMap.put("SATotRebateUSD",""+df.format(SATotRebateUSD));
				
				Logger.log("\n 3087 SATotRebateUSD 11:"+SATotRebateUSD+":SPBC_usd_Rate:"+SPBC_usd_Rate, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal SARebateExpSPLC=BigDecimal.ZERO;
				if(SPLC_usd_rate.compareTo(BigDecimal.ZERO) > 0)
					SARebateExpSPLC = ( ( (SATotRebateUSD.multiply(BigDecimal.ONE)).divide(BigDecimal.ONE.add((sendAgentServiceProvCountryTax)),10, BigDecimal.ROUND_HALF_UP ) ).divide(SPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP)) ; 
					//SARebateExpSPLC = (calculatedSendShareValue * 1) / (1 + VATRate) * (SPLC_usd_rate) ; 
				txnMap.put("SARebateExpSPLC",""+df.format(SARebateExpSPLC));
				
				BigDecimal SATotRebateSPBC=BigDecimal.ZERO;
				//SATotRebateSPBC = (Double.parseDouble(sendShareValue) ) * (SPBC_usd_Rate) ; 
				if(SPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0)
					SATotRebateSPBC = SATotRebateUSD.divide(SPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP) ; 
				txnMap.put("SATotRebateSPBC",""+df.format(SATotRebateSPBC));
				
				BigDecimal SARebateExpSPBC=BigDecimal.ZERO;
				if(SATotRebateSPBC.compareTo(BigDecimal.ZERO) > 0)
					SARebateExpSPBC = ( (SATotRebateSPBC.multiply(BigDecimal.ONE)).divide(BigDecimal.ONE.add(sendAgentServiceProvCountryTax),10, BigDecimal.ROUND_HALF_UP ) )  ;
				txnMap.put("SARebateExpSPBC",""+df.format(SARebateExpSPBC));
				
				BigDecimal RebateInVATSPLC=BigDecimal.ZERO;
				//if(RSPBC_usd_Rate>0)
					RebateInVATSPLC =  SARebateExpSPLC.multiply(sendAgentServiceProvCountryTax) ; 
				txnMap.put("RebateInVATSPLC",""+df.format(RebateInVATSPLC));
				
				BigDecimal RebateInVATSPBC=BigDecimal.ZERO;
				//if(RSPBC_usd_Rate>0)
					RebateInVATSPBC = (SARebateExpSPBC).multiply(sendAgentServiceProvCountryTax) ; 
				txnMap.put("RebateInVATSPBC",""+df.format(RebateInVATSPBC));
				
				BigDecimal SATotRebateSAPSC=BigDecimal.ZERO;
				if(SAPSC_usd_rate.compareTo(BigDecimal.ZERO) > 0)
					SATotRebateSAPSC = (SATotRebateUSD ).divide(SAPSC_usd_rate,10, BigDecimal.ROUND_HALF_UP) ; 
					//SATotRebateSAPSC = (Double.parseDouble(sendShareValue) )  / (USDeqvSendCurrency) ; 
				txnMap.put("SATotRebateSAPSC",""+df.format(SATotRebateSAPSC));
				
				Logger.log("\n 3122 df.format(SATotRebateSAPSC):"+df.format(SATotRebateSAPSC), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				
				String middleName= temp[5]==null?"":temp[5];
				
				if(!"".equals(middleName))
					txnMap.put("RemName",(temp[4]==null?"":temp[4])+" "+(middleName)+" "+(temp[6]==null?"":temp[6]));
				else
					txnMap.put("RemName",(temp[4]==null?"":temp[4])+" "+(temp[6]==null?"":temp[6]));
				
				String recvMiddleName= temp[13]==null?"":temp[13];
						
				if(!"".equals(recvMiddleName))
					txnMap.put("BeneName",(temp[12]==null?"":temp[12])+" "+(recvMiddleName)+" "+(temp[14]==null?"":temp[14]));
				else
					txnMap.put("BeneName",(temp[12]==null?"":temp[12])+" "+(temp[14]==null?"":temp[14]));
				
				SimpleDateFormat formatter1= new SimpleDateFormat("MM/dd/yyyy");
				Date date1 = new Date(System.currentTimeMillis());
				String remarkDate = formatter1.format(date1);
		
				BigDecimal remarks4 = FCAmount.divide(fxCostWtdAvgRate,10, BigDecimal.ROUND_HALF_UP);
				BigDecimal remarks5 =FCAmount.divide(USDeqvCustomerRate,10, BigDecimal.ROUND_HALF_UP).subtract(FCAmount.divide(fxCostWtdAvgRate,10, BigDecimal.ROUND_HALF_UP));
				BigDecimal remarks6 = BigDecimal.ZERO;
				
				//if(totalspread>0)
					//remarks6 = ( remarks5 * AgentMargin ) / (totalspread);
					remarks6 = recv_currency_Tre_rate;
				
					BigDecimal remarks7 =BigDecimal.ZERO; //=N82-C63/C41
				
				//if(fxRateRecvAgent > 0)
					//remarks7 = ( remarks4 - FCAmount )/fxRateRecvAgent ; //=N82-C63/C41
					remarks7 = parseBigDecimal(temp[71]==null?"0":temp[71]) ; 
				
				txnMap.put("Remarks1",temp[35]==null?"":temp[35]);
				txnMap.put("Remarks2",payOutBranch);
				//txnMap.put("Remarks3",""+remarkDate);
				txnMap.put("Remarks3",""+authorizedDateN);
				//txnMap.put("Remarks4",""+remarks4); // new change, check dataType if issue occur
				txnMap.put("Remarks4","0"); // new change, check dataType if issue occur
				//txnMap.put("Remarks5",""+remarks5);
				txnMap.put("Remarks5","0");
				txnMap.put("Remarks6",""+df.format(remarks6));
				//txnMap.put("Remarks7","102");
				//txnMap.put("Remarks7","102");
				txnMap.put("Remarks7",""+df.format(remarks7));
				
				Logger.log("\n 3170 df.format(remarks7):"+df.format(remarks7), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				/*if(BackendChargeInUSD > 0)
					txnMap.put("Remarks8",""+df.format(BackendChargeInUSD)); 
				else
					txnMap.put("Remarks8","0.0"); 
				*/
				txnMap.put("Remarks8",""+df.format(SPBC_usd_Rate.multiply(BigDecimal.valueOf(1000)))); 
				/*
				txnMap.put("RVSupAgentID",""+(temp[105]==null?"0":temp[105]));
				
				if("P".equalsIgnoreCase(recvShareTypeComm))
					txnMap.put("RVSupAgComSetCur","USD");
				else
					txnMap.put("RVSupAgComSetCur",""+(temp[119]==null?"":temp[119]));
				*/
				BigDecimal servicChargeOfTxn=parseBigDecimal(temp[56]==null?"0":temp[56]);
				BigDecimal addServicChargeOfTxn= parseBigDecimal(temp[57]==null?"0":temp[57]);
				
				BigDecimal RVSupAgComExpUSD = BigDecimal.ZERO;
				RVSupAgComExpUSD = calRecvParentAgntShareAmnt;
				txnMap.put("RVSupAgComExpUSD",""+df.format(RVSupAgComExpUSD));
				
				BigDecimal RVSupAgComExpSPBC=BigDecimal.ZERO;
				//RVSupAgComExpSPBC  = calRecvParentAgntShareAmnt * SPBC_usd_Rate ; //=+E81*F4
				//RVSupAgComExpSPBC  = recvCommissionOnServicChargeReceiveParentAgent * RSPBC_usd_Rate ; //=+E81*F4
				RVSupAgComExpSPBC  = RVSupAgComExpUSD.multiply(RSPBC_usd_Rate) ; //=+E81*F4
				txnMap.put("RVSupAgComExpSPBC",""+df.format(RVSupAgComExpSPBC));
				
				BigDecimal RVSupAgComExpSPLC=BigDecimal.ZERO;
				if(RSPLC_usd_rate.compareTo(BigDecimal.ZERO) > 0)
					RVSupAgComExpSPLC  = RVSupAgComExpUSD.divide(RSPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP) ;
					//RVSupAgComExpSPLC  = recvCommissionOnServicChargeReceiveParentAgent / RSPLC_usd_rate ;
				txnMap.put("RVSupAgComExpSPLC",""+df.format(RVSupAgComExpSPLC));
				
				BigDecimal RVSupAgComExpRSACSC=BigDecimal.ZERO;
				//RVSupAgComExpRSACSC  = calRecvParentAgntShareAmnt * superAgentSettlementCurrencyRate ;
				
				if("USD".equalsIgnoreCase(RVSupAgComSetCur)){		//change under AC-1150 [Mail: Ph-II | CR-AC-1150 | Receive Accounting API Changes ]
					RVSupAgComExpRSACSC  = RVSupAgComExpUSD  ;
				}else{
					if("P".equalsIgnoreCase(recvShareTypeComm))
						RVSupAgComExpRSACSC  = RVSupAgComExpUSD  ;
					else
						RVSupAgComExpRSACSC  = calRecParntAgtShrAmtInShareCur  ;
				}
				
				txnMap.put("RVSupAgComExpRSACSC",""+df.format(RVSupAgComExpRSACSC));
				
				Logger.log("\n 3219 df.format(RVSupAgComExpRSACSC):"+df.format(RVSupAgComExpRSACSC), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal RVSupAgComExpVATSPBC=BigDecimal.ZERO;
				
				//RVSupAgComExpVATSPBC  = RVSupAgComExpSPBC * recvVATRate * RSPBC_usd_Rate ;
				RVSupAgComExpVATSPBC  = RVSupAgComExpSPBC.multiply(recvAgentServiceProvCountryTax)  ;
				txnMap.put("RVSupAgComExpVATSPBC",""+df.format(RVSupAgComExpVATSPBC));
				
				BigDecimal RVSupAgComExpVATSPLC=BigDecimal.ZERO;
				if(RSPLC_usd_rate.compareTo(BigDecimal.ZERO) > 0)
				RVSupAgComExpVATSPLC  = ( RVSupAgComExpUSD.multiply(recvAgentServiceProvCountryTax)  ).divide(RSPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP) ;
				txnMap.put("RVSupAgComExpVATSPLC",""+df.format(RVSupAgComExpVATSPLC));
				
				BigDecimal RVSupAgComExpVATRSACSC=BigDecimal.ZERO;
				RVSupAgComExpVATRSACSC  = RVSupAgComExpRSACSC.multiply(recvAgentServiceProvCountryTax);
				txnMap.put("RVSupAgComExpVATRSACSC",""+df.format(RVSupAgComExpVATRSACSC));
				
				BigDecimal RebateSP2BC=BigDecimal.ZERO;
				//RebateSP2BC  = Double.parseDouble(rebateAmount) * RSPBC_usd_Rate;//Gross Rebate in USD * RV SPBC rate
				RebateSP2BC  = RebateSPBC;//Gross Rebate in USD * RV SPBC rate
				txnMap.put("RebateSP2BC",""+df.format(RebateSP2BC));
				
				BigDecimal RebateShrUSD=BigDecimal.ZERO;
				//RebateShrUSD  = (grossRebate + calculatedSendShareValue)/ 2 ; 
				//RebateShrUSD  = ( Double.parseDouble(rebateAmount) + Double.parseDouble(sendShareValue) ) / 2  ; 
				RebateShrUSD  = ( parseBigDecimal(rebateAmount).add(parseBigDecimal(sendShareValue)) ).multiply(BigDecimal.valueOf(0.5))  ; 
				txnMap.put("RebateShrUSD",""+df.format(RebateShrUSD));
				
				BigDecimal RebateShrSP2BC=BigDecimal.ZERO;
				if(RSPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0)
					RebateShrSP2BC  = ( RebateShrUSD ).divide(RSPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP ); 
					//RebateShrSP2BC  = ( Double.parseDouble(rebateAmount) + Double.parseDouble(sendShareValue) ) / 2 * RSPBC_usd_Rate ; 
					//RebateShrSP2BC  = (grossRebate + calculatedSendShareValue)/ 2 * RSPBC_usd_Rate; //(Gross Rebate in USD + Share of Rebate to Send Agent) / 2 * RV SPBC rate
				txnMap.put("RebateShrSP2BC",""+df.format(RebateShrSP2BC));
				
				BigDecimal RebateShrSPBC=BigDecimal.ZERO;
				//RebateShrSPBC  = ( Double.parseDouble(rebateAmount) + Double.parseDouble(sendShareValue) ) / 2 * SPBC_usd_Rate ;  ; 
				if(SPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0)
				RebateShrSPBC  = RebateShrUSD.divide(SPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP) ;  
				txnMap.put("RebateShrSPBC",""+df.format(RebateShrSPBC));
				
				BigDecimal RebateSndSPShSPBC=BigDecimal.ZERO;
				//if(SPBC_usd_Rate>0)
					//RebateSndSPShSPBC=(RebateUSD + calculatedSendShareValue ) / 2 * SPBC_usd_Rate ;
				//RebateSndSPShSPBC = ( Double.parseDouble(rebateAmount) + Double.parseDouble(sendShareValue) ) / 2 * RSPBC_usd_Rate ; 
				if(SPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0)
					RebateSndSPShSPBC = (  RebateShrUSD ).divide(SPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP) ; 
				txnMap.put("RebateSndSPShSPBC",""+df.format(RebateSndSPShSPBC));
				
				BigDecimal RebateIncUSD=BigDecimal.ZERO;
				if(RebateShrUSD.compareTo(BigDecimal.ZERO) > 0)
					RebateIncUSD = RebateShrUSD.multiply(BigDecimal.ONE).divide(BigDecimal.ONE.add(sendAgentServiceProvCountryTax),10, BigDecimal.ROUND_HALF_UP);//RebateShrUSD * 1 /(1 +SendSPcountrytaxrate) 
				
					//RebateIncUSD=( RebateShrUSD /(1+recvAgentServiceProvCountryTax) ) ; 
				txnMap.put("RebateIncUSD",""+df.format(RebateIncUSD));
				
				Logger.log("\n 3275 df.format(RebateIncUSD):"+df.format(RebateIncUSD), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal RebateIncSPBC=BigDecimal.ZERO;
				if(SPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0)
					RebateIncSPBC= RebateIncUSD.divide(SPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP) ; 
					//RebateIncSPBC= RebateIncUSD * RSPBC_usd_Rate ; 
				txnMap.put("RebateIncSPBC",""+df.format(RebateIncSPBC));
				
				BigDecimal RebateIncVATSPBC=BigDecimal.ZERO;
				if(SPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0)
					RebateIncVATSPBC = (RebateShrUSD.subtract(RebateIncUSD)).divide(SPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP) ;
					
				txnMap.put("RebateIncVATSPBC",""+df.format(RebateIncVATSPBC));
				
				BigDecimal RebateIncVATSPLC=BigDecimal.ZERO;
				if( SPLC_usd_rate.compareTo(BigDecimal.ZERO) > 0)
					RebateIncVATSPLC =  RebateShrUSD.subtract(RebateIncUSD ).divide(SPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP)  ;
					//RebateIncVATSPLC = ( RebateIncUSD * recvAgentServiceProvCountryTax ) / RSPLC_usd_rate  ;
					//RebateIncVATSPLC = (( grossRebate + calculatedSendShareValue )/2 * VATRate)/(1 + VATRate)*SPLC_usd_rate ;
				txnMap.put("RebateIncVATSPLC",""+df.format(RebateIncVATSPLC));
				
				
				Logger.log("\n 3297 servicChargeOfTxn:"+servicChargeOfTxn+"\nUSDeqvSendCurrency:"+USDeqvSendCurrency+"\nsendCommissionOnServicChargeReceiveSubAgent:"+sendCommissionOnServicChargeReceiveSubAgent+"\nsendCommissionOnServicChargeReceiveParentAgent:"+sendCommissionOnServicChargeReceiveParentAgent+"\n sendCommissionOnAdditionalServicChargeReceiveSubAgent:"+sendCommissionOnAdditionalServicChargeReceiveSubAgent+"\nsendCommissionOnAdditionalServicChargeReceiveParentAgent:"+sendCommissionOnAdditionalServicChargeReceiveParentAgent+"\n RcvAgComShUSD:"+RcvAgComShUSD+"\n RVSupAgComExpUSD:"+RVSupAgComExpUSD+"\n SPBC_usd_Rate:"+SPBC_usd_Rate+"\n sendAgentServiceProvCountryTax:"+sendAgentServiceProvCountryTax, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal RcvAgIncShrUSD=BigDecimal.ZERO;
				//RcvAgIncShrUSD =  ( ( ( servicChargeOfTxn * USDeqvSendCurrency )- sendCommissionOnServicChargeReceiveSubAgent -sendCommissionOnServicChargeReceiveParentAgent - sendCommissionOnAdditionalServicChargeReceiveSubAgent-sendCommissionOnAdditionalServicChargeReceiveParentAgent )+ RcvAgComShUSD + RVSupAgComExpUSD )/2 ; 
				
				//RcvAgIncShrUSD = (TCAmtUSD - calSendShareAmnt + RcvAgCommUSD)/2; //change_02
 				//RcvAgIncShrUSD = ((servicChargeInUsd+addServicChargeInUsd) - calSendShareAmnt - calParentAgntSendShareAmnt  + calRecvShareAmnt + calRecvParentAgntShareAmnt )/2;
 				RcvAgIncShrUSD = servicChargeInUsd.add(addServicChargeInUsd)
 				        .subtract(calSendShareAmnt)
 				        .subtract(calParentAgntSendShareAmnt)
 				        .add(calRecvShareAmnt)
 				        .add(calRecvParentAgntShareAmnt)
 				        .divide(BigDecimal.valueOf(2),10, BigDecimal.ROUND_HALF_UP);

 				txnMap.put("RcvAgIncShrUSD",""+df.format(RcvAgIncShrUSD));
				Logger.log("\n 3312 servicChargeOfTxn 1:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal RcvAgIncShrSPBC=BigDecimal.ZERO; ///// ye =((E56-E77-E73-E78-E74)+N50+N95)/2*F3
				
				//RcvAgIncShrSPBC = ( ( ( servicChargeOfTxn * USDeqvSendCurrency )- sendCommissionOnServicChargeReceiveSubAgent -sendCommissionOnServicChargeReceiveParentAgent - sendCommissionOnAdditionalServicChargeReceiveSubAgent-sendCommissionOnAdditionalServicChargeReceiveParentAgent )+ RcvAgComShUSD + RVSupAgComExpUSD )/2 * SPBC_usd_Rate;
					//RcvAgIncShrSPBC = ( ( ( servicChargeOfTxn * USDeqvSendCurrency )- sendCommissionOnServicChargeReceiveSubAgent -sendCommissionOnServicChargeReceiveParentAgent - sendCommissionOnAdditionalServicChargeReceiveSubAgent-sendCommissionOnAdditionalServicChargeReceiveParentAgent )+ RcvAgComShUSD + RVSupAgComExpUSD )/2 * SPBC_usd_Rate;
					RcvAgIncShrSPBC = servicChargeOfTxn.multiply(USDeqvSendCurrency)
					        .subtract(sendCommissionOnServicChargeReceiveSubAgent)
					        .subtract(sendCommissionOnServicChargeReceiveParentAgent)
					        .subtract(sendCommissionOnAdditionalServicChargeReceiveSubAgent)
					        .subtract(sendCommissionOnAdditionalServicChargeReceiveParentAgent)
					        .add(RcvAgComShUSD)
					        .add(RVSupAgComExpUSD)
					        .divide(BigDecimal.valueOf(2),10, BigDecimal.ROUND_HALF_UP)
					        .multiply(SPBC_usd_Rate);

					if(SPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0 )
					RcvAgIncShrSPBC = RcvAgIncShrUSD.multiply(SPBC_usd_Rate);	
					
				txnMap.put("RcvAgIncShrSPBC",""+df.format(RcvAgIncShrSPBC));
				
				BigDecimal RcvAgIncShrVATSPBC=BigDecimal.ZERO;
				//RcvAgIncShrVATSPBC = (RcvAgIncShrUSD * VATRate + SPBC_usd_Rate ) ; //RcvAgIncShrUSD * VAT rate * SPBC rate
				RcvAgIncShrVATSPBC = RcvAgIncShrSPBC.multiply(sendAgentServiceProvCountryTax) ; 
				txnMap.put("RcvAgIncShrVATSPBC",""+df.format(RcvAgIncShrVATSPBC));
				
				Logger.log("\n 3338 servicChargeOfTxn 2:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal RcvAgIncShrVATSPLC=BigDecimal.ZERO;
				
				if(SPLC_usd_rate.compareTo(BigDecimal.ZERO) > 0)
					RcvAgIncShrVATSPLC =  RcvAgIncShrUSD.multiply(sendAgentServiceProvCountryTax ).divide(SPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP); 
				txnMap.put("RcvAgIncShrVATSPLC",""+df.format(RcvAgIncShrVATSPLC));
				
				Logger.log("\n 3346 servicChargeOfTxn 3:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal RcvAgIncShrSP2BC=BigDecimal.ZERO;
				RcvAgIncShrSP2BC = RcvAgIncShrUSD.multiply(RSPBC_usd_Rate)  ; 
				txnMap.put("RcvAgIncShrSP2BC",""+df.format(RcvAgIncShrSP2BC));
				Logger.log("\n 3351 servicChargeOfTxn 4:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal RcvAgIncShrVATSP2BC=BigDecimal.ZERO;
				//RcvAgIncShrVATSP2BC = (BkChrgSndSPShBPC + CommExpBC + RVSupAgComExpUSD ) / 2 * RSPBC_usd_Rate;
				//txnMap.put("RcvAgIncShrVATSP2BC",""+df.format(RcvAgIncShrVATSP2BC));
				
				BigDecimal NetSrvChrgNoVSP2BC=BigDecimal.ZERO; //=((C27+F27)/2)/(1+E36%)*F4 //
				//if(recvVATRate>0)
					//NetSrvChrgNoVSP2BC = ( ( ( Double.parseDouble(rebateAmount) + Double.parseDouble(sendShareValue) )  / 2 )/(1+sendAgentServiceProvCountryTax) ) * RSPBC_usd_Rate ; 
				if(RSPBC_usd_Rate.compareTo(BigDecimal.ZERO) > 0)
					 NetSrvChrgNoVSP2BC = RcvAgIncShrUSD.divide(
					        BigDecimal.ONE.add(recvAgentServiceProvCountryTax),10, BigDecimal.ROUND_HALF_UP)
					        .multiply(RSPBC_usd_Rate);

				txnMap.put("NetSrvChrgNoVSP2BC",""+df.format(NetSrvChrgNoVSP2BC));
				Logger.log("\n 3366 servicChargeOfTxn 5:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal NetSrvChrgNoVSP2LC=BigDecimal.ZERO; //=((C27+F27)/2)/(1+E36%)/D4
				if( RSPLC_usd_rate.compareTo(BigDecimal.ZERO) > 0 )
					NetSrvChrgNoVSP2LC = RcvAgIncShrUSD.divide(
					        BigDecimal.ONE.add(recvAgentServiceProvCountryTax),10, BigDecimal.ROUND_HALF_UP)
					        .divide(RSPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP);

					//NetSrvChrgNoVSP2LC =  ( ( ( Double.parseDouble(rebateAmount) + Double.parseDouble(sendShareValue) )  / 2 )/(1+sendAgentServiceProvCountryTax) ) / RSPLC_usd_rate ;
				
				txnMap.put("NetSrvChrgNoVSP2LC",""+df.format(NetSrvChrgNoVSP2LC));
				
				Logger.log("\n 3378 servicChargeOfTxn 6:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal NetSrvChrgVATSP2BC=BigDecimal.ZERO;
				//if( RSPBC_usd_Rate>0 && recvVATRate>0 )
					//NetSrvChrgVATSP2BC = NetSrvChrgNoVSP2BC * recvAgentServiceProvCountryTax;
				NetSrvChrgVATSP2BC = RcvAgIncShrUSD.divide(
				        BigDecimal.ONE.add(recvAgentServiceProvCountryTax),10, BigDecimal.ROUND_HALF_UP)
				        .multiply(recvAgentServiceProvCountryTax)
				        .multiply(RSPBC_usd_Rate);

				txnMap.put("NetSrvChrgVATSP2BC",""+df.format(NetSrvChrgVATSP2BC));
				
				Logger.log("\n 3390 servicChargeOfTxn 7:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);

				BigDecimal NetSrvChrgVATSP2LC=BigDecimal.ZERO;
				
					//NetSrvChrgVATSP2LC =NetSrvChrgNoVSP2LC * recvAgentServiceProvCountryTax ;
				if(RSPLC_usd_rate .compareTo(BigDecimal.ZERO) > 0)	
					 NetSrvChrgVATSP2LC = RcvAgIncShrUSD.divide(
					        BigDecimal.ONE.add(recvAgentServiceProvCountryTax),10, BigDecimal.ROUND_HALF_UP)
					        .multiply(recvAgentServiceProvCountryTax)
					        .divide(RSPLC_usd_rate, 10, BigDecimal.ROUND_HALF_UP);

				txnMap.put("NetSrvChrgVATSP2LC",""+df.format(NetSrvChrgVATSP2LC));
				Logger.log("\n 3402 servicChargeOfTxn 8:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal RCMRebateVATSPBC=BigDecimal.ZERO;
				if(SPBC_usd_Rate .compareTo(BigDecimal.ZERO) > 0 )
				RCMRebateVATSPBC =  SATotRebateUSD.multiply(sendAgentServiceProvCountryTax ).divide(SPBC_usd_Rate,10, BigDecimal.ROUND_HALF_UP);
				//RCMRebateVATSPBC = (SATotRebateSPBC * recvAgentServiceProvCountryTax );
				txnMap.put("RCMRebateVATSPBC",""+df.format(RCMRebateVATSPBC));
				
				Logger.log("\n 3410 servicChargeOfTxn 9:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				BigDecimal RCMRebateVATSPLC=BigDecimal.ZERO;
				if( SPLC_usd_rate .compareTo(BigDecimal.ZERO) > 0  )
					RCMRebateVATSPLC =  SATotRebateUSD.multiply(sendAgentServiceProvCountryTax ).divide(SPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP) ;
					//RCMRebateVATSPLC =  (SARebateExpSPLC * recvAgentServiceProvCountryTax ) ;
				txnMap.put("RCMRebateVATSPLC",""+df.format(RCMRebateVATSPLC));
				
				Logger.log("\n 3417 servicChargeOfTxn 10:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				//////////////////////////////////////////////////////////////////////////////////
				
				BigDecimal SendChargeBC=BigDecimal.ZERO, d_SendChargeBC=BigDecimal.ZERO;
						
				SendChargeBC = SendChargeAgStl.multiply(SPBC_usd_Rate);	//newExcel Service Charge in USD *  SPBC rate
				
				BigDecimal AgentChargeBC=BigDecimal.ZERO, d_AgentChargeBC = BigDecimal.ZERO;
				 AgentChargeBC= parseBigDecimal(temp[67]==null?"0":temp[67]);
				 AgentChargeBC = AgentChargeBC.multiply(SPBC_usd_Rate);
				 
				 Logger.log("\n 3429 servicChargeOfTxn 12:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				 BigDecimal NetSrvChrgSPBC=BigDecimal.ZERO; //=(E56-E77-E73-E78-E74)*F3
				//NetSrvChrgSPBC = NetSrvChrgUSD * SPBC_usd_Rate; // from send txn api
				NetSrvChrgSPBC = parseBigDecimal(sendApiTxnReq.get("NetSrvChrgSPBC")==null?"0":sendApiTxnReq.get("NetSrvChrgSPBC"));
				txnMap.put("NetSrvChrgSPBC",""+df.format(NetSrvChrgSPBC));
				
				Logger.log("\n 3436 servicChargeOfTxn 13:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				BigDecimal VATBackendChrgBC=BigDecimal.ZERO;
				//if(BackendChargeInUSD > 0)
					//VATBackendChrgBC = (BackendChargeInUSD * sendAgentServiceProvCountryTax) ;
				VATBackendChrgBC = BackendChargeBC.multiply(recvAgentServiceProvCountryTax);
				txnMap.put("VATBackendChrgBC",""+df.format(VATBackendChrgBC)); 
				
				Logger.log("\n 3443 servicChargeOfTxn 14:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal NetSrvChrgNoVSPBC=BigDecimal.ZERO;
				//NetSrvChrgNoVSPBC =  ( NetSrvChrgUSD /(1+VATRate) ) * SPBC_usd_Rate ; // from send Txn API
				NetSrvChrgNoVSPBC = parseBigDecimal(sendApiTxnReq.get("NetSrvChrgNoVSPBC")==null?"0":sendApiTxnReq.get("NetSrvChrgNoVSPBC"));
				txnMap.put("NetSrvChrgNoVSPBC",""+df.format(NetSrvChrgNoVSPBC));
				
				Logger.log("\n 3450 servicChargeOfTxn 15:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				BigDecimal NetSrvChrgSPLC=BigDecimal.ZERO; //=(E56-E77-E73-E78-E74)/D3
				//if(SPLC_usd_rate>0)
					//NetSrvChrgSPLC = NetSrvChrgUSD / SPLC_usd_rate ;
					
				NetSrvChrgSPLC = parseBigDecimal(sendApiTxnReq.get("NetSrvChrgSPLC")==null?"0":sendApiTxnReq.get("NetSrvChrgSPLC"));	
				txnMap.put("NetSrvChrgSPLC",""+df.format(NetSrvChrgSPLC));
				Logger.log("\n 3457 servicChargeOfTxn 16:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				BigDecimal FXAmountBPC=BigDecimal.ZERO;
				txnMap.put("FXAmountBPC",""+df.format(FXAmountBPC));
				
				BigDecimal VATBackendChrgLC=BigDecimal.ZERO, d_VATBackendChrgLC = BigDecimal.ZERO, d_BackendChrg = BigDecimal.ZERO, d_SPLC = BigDecimal.ZERO;			
				if(BackChrgUSD.compareTo(BigDecimal.ZERO) > 0)
					VATBackendChrgLC =  BackChrgUSD .multiply( recvAgentServiceProvCountryTax).divide(RSPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP );  //11_03_2024
					//VATBackendChrgLC =  BackChrgUSD / ( recvAgentServiceProvCountryTax  * RSPLC_usd_rate );  ;
					//VATBackendChrgLC = (BackendChargeInUSD * sendAgentServiceProvCountryTax) ;
				txnMap.put("VATBackendChrgLC",""+df.format(VATBackendChrgLC)); 
				
				Logger.log("\n 3468 servicChargeOfTxn 17:"+servicChargeOfTxn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				BigDecimal NetSrvChrgNoVSPLC=BigDecimal.ZERO;
				//NetSrvChrgNoVSPLC= ( NetSrvChrgUSD /(1+VATRate) ) / SPLC_usd_rate ;
				NetSrvChrgNoVSPLC = parseBigDecimal(sendApiTxnReq.get("NetSrvChrgNoVSPLC")==null?"0":sendApiTxnReq.get("NetSrvChrgNoVSPLC"));
				txnMap.put("NetSrvChrgNoVSPLC",""+df.format(NetSrvChrgNoVSPLC));
				
				Logger.log("\n 3474 recvAgentServiceProvCountryTax 18:"+recvAgentServiceProvCountryTax, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				
				BigDecimal RebateOutVATSPLC=BigDecimal.ZERO;
				if(RSPLC_usd_rate.compareTo(BigDecimal.ZERO) > 0 )
					RebateOutVATSPLC=  parseBigDecimal(rebateAmount).subtract(VATableRebateUSD ).divide(RSPLC_usd_rate,10, BigDecimal.ROUND_HALF_UP);
				txnMap.put("RebateOutVATSPLC",""+df.format(RebateOutVATSPLC));
				
				Logger.log("\n 3481  df.format(RebateOutVATSPLC):"+df.format(RebateOutVATSPLC), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
			
				Logger.log("\n 3483  dEnd of recvAPI" , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
			}
		}
		catch(Throwable t)
		{
			Logger.log("\n 3488 Error in select", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
			recordData = null;
		}
		
		Logger.log("\n\n\n 3499 Final return of the receive map txnMap : " + txnMap , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
		return txnMap;
	}

	public int savePBCDataList(ArrayList<String> refundTxnInfo, String groupId, String rgtn, String operation) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer updQry = new StringBuffer();
		int updResult = -1;

		/*
		 * updQry.append(" update PBCReqRespDtls		");
		 * updQry.append("	set 						");
		 * updQry.append("		otherDetails2 = ? 		"); // 0
		 * updQry.append("	WHERE	rgtn = ? 			"); // 1
		 * updQry.append("	and operation = ?			"); // 2
		 */
		ObjectMapper objectMapper = new ObjectMapper();
		String jsonArray = "";

		try {
			jsonArray = objectMapper.writeValueAsString(refundTxnInfo);
		} catch (JsonProcessingException e) {
			jsonArray = "[]";
		}
		/*
		 * // params.add("'" + jsonArray.toString() + "'"); 
		 * params.add(jsonArray);
		 * paramTypes.add(0); 
		 * params.add(rgtn); 
		 * paramTypes.add(0);
		 * params.add(operation); 
		 * paramTypes.add(0);
		 */		
		try {
			//updResult = repository.executeQuery(updQry, params, paramTypes, groupId);
			//Logger.log("\n 3733 modifyTxnStatus \nquery : " + updQry + "\n params : " + params + "\n result : " + updResult, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO, groupId);
		
			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData.add(groupId);	// groupId-0
			reqRespData.add("-99");		// userId-1
			reqRespData.add(rgtn);		// RGTN-2
			reqRespData.add("");		// RRN-3
			reqRespData.add("");		// EVENT-4
			reqRespData.add("");		// recvNickName-5
			reqRespData.add("");		// AGENCYID-6				
			reqRespData.add(operation);	// operation-7
			reqRespData.add("");		// apiRequest-8
			reqRespData.add(jsonArray);	// otherDetails2-9
			
			updResult = insertReqData(reqRespData);
		
		} catch (Throwable t) {
			Logger.log("Error in modifyTxnStatus", "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", t, Logger.CRITICAL, groupId);
			updResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}

		return updResult;
	}

	public ArrayList retriveSavedPBCDataList(String groupId, String rgtn, String operation) {
		ArrayList<Object> params = new ArrayList<Object>();
		ArrayList<Integer> paramTypes = new ArrayList<Integer>();
		StringBuffer selQry = new StringBuffer();
		ArrayList<String[]> queryResult = new ArrayList<String[]>();

		selQry.append("	SELECT otherDetails2														");
		selQry.append("	 FROM                                     									");
		selQry.append("	 PBCReqRespDtls                                     						");
		selQry.append("	WHERE	rgtn = ? 		"); // 0
		selQry.append("	and operation = ? 		"); // 1

		params.add(rgtn);
		paramTypes.add(0);

		params.add(operation);
		paramTypes.add(0);

		try {
			queryResult = repository.getRepositoryItems(selQry, params, paramTypes, groupId);
			Logger.log("\n 3766 PBCReqRespDtls selQry: " + selQry + "\n queryResult : " + queryResult.size(), "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);

			// if (queryResult != null && !queryResult.isEmpty() &&
			// queryResult.get(0).length > 0) {
			// String jsonArray = queryResult.get(0)[0]; // Extract first column value
			// ObjectMapper objectMapper = new ObjectMapper();
			// return objectMapper.readValue(jsonArray, new
			// TypeReference<ArrayList<String[]>>() {});
			// } else {
			// return new ArrayList<>(); // Return empty list if no data is found
			// }

			if (queryResult != null && !queryResult.isEmpty() && queryResult.get(0).length > 0) {
				String jsonArray = queryResult.get(0)[0]; // Extract first column value

				if (jsonArray == null || jsonArray.trim().isEmpty()) {
					Logger.log("\n 3782 Retrieved JSON is null or empty", "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.CRITICAL);
					return new ArrayList<>(); // Return an empty list instead of null JSON
				}

				ObjectMapper objectMapper = new ObjectMapper();
				return objectMapper.readValue(jsonArray, new TypeReference<ArrayList<String[]>>() {});
			}

		} catch (Throwable t) {
			Logger.log("\n 3792 Exception in PBCReqRespDtls inner ", "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", t, Logger.CRITICAL);
			return new ArrayList<>();
		} finally {
			params = null;
			paramTypes = null;
			selQry = null;
		}
		return new ArrayList<>();
	}

	
	private BigDecimal safeParseBigDecimal(List<Object> list, int index) {
	    try {
	        if (list.size() > index && list.get(index) != null && !list.get(index).toString().trim().isEmpty()) {
	            return new BigDecimal(list.get(index).toString().trim());
	        }
	    } catch (NumberFormatException e) {
	        Logger.log("\n 3480 Warning: Invalid number format at index " + index, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", e, Logger.WARNING, "ALN");
	    }
	    return BigDecimal.ZERO; // Default to 0 if invalid
	}
	
    private BigDecimal parseBigDecimal(String value) {
        return (value == null || value.trim().isEmpty()) ? BigDecimal.ZERO : new BigDecimal(value.trim());
    }
	
	public String receiveTransactionApi(String groupId,String rgtn) {
		LinkedHashMap<String,Object> sendTxnMap = new LinkedHashMap<String,Object>();
		HashMap<String,Object> txnDataMap = new HashMap<String,Object>();
		String gotResponse = "";
		
		try {
			Logger.log("\n\n 3523 In receiveTransactionApi rgtn: "+ rgtn, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
			
			txnDataMap  = getReceiveTxnData( groupId,rgtn );
			
			Logger.log("\n\n 3527 In receiveTransactionApi txnDataMap: "+ txnDataMap, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
		} 
		catch(Throwable t)
		{
			Logger.log("\n 3531 Error in getTxnData", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL, groupId);
		}
		
		try
		{
			try
			{
			Logger.log("\n\n 3536 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);

	
		sendTxnMap.put("CompCodeSP",((txnDataMap.get("CompCodeSP") != null && !txnDataMap.get("CompCodeSP").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("CompCodeSP").toString().trim()) : 0));
		//sendTxnMap.put("CompCodeSP",""+txnDataMap.get("CompCodeSP"));
		sendTxnMap.put("CompCodeSP2",((txnDataMap.get("CompCodeSP2") != null && !txnDataMap.get("CompCodeSP2").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("CompCodeSP2").toString().trim()) : 0));
		//sendTxnMap.put("CompCodeSP2",""+txnDataMap.get("CompCodeSP2"));
		sendTxnMap.put("AgentID",((txnDataMap.get("AgentID") != null && !txnDataMap.get("AgentID").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("AgentID").toString().trim()) : 0));
		//sendTxnMap.put("AgentID",""+txnDataMap.get("AgentID"));
		sendTxnMap.put("BranchCode",((txnDataMap.get("BranchCode") != null && !txnDataMap.get("BranchCode").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("BranchCode").toString().trim()) : 0));
		sendTxnMap.put("SubAgentID",((txnDataMap.get("SubAgentID") != null && !txnDataMap.get("SubAgentID").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("SubAgentID").toString().trim()) : 0));
		Logger.log("\n 3547 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
		
		sendTxnMap.put("AccessKey",txnDataMap.get("AccessKey"));
		sendTxnMap.put("SecurityKey",txnDataMap.get("SecurityKey"));
		sendTxnMap.put("ServiceCode",((txnDataMap.get("ServiceCode") != null && !txnDataMap.get("ServiceCode").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("ServiceCode").toString().trim()) : 0));
		sendTxnMap.put("UserCode",((txnDataMap.get("UserCode") != null && !txnDataMap.get("UserCode").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("UserCode").toString().trim()) : 0));
		sendTxnMap.put("PayOutRefno",txnDataMap.get("PayOutRefno"));
		sendTxnMap.put("TxnDate",txnDataMap.get("TxnDate"));
		sendTxnMap.put("PaymentRefNo",txnDataMap.get("PaymentRefNo"));
		sendTxnMap.put("OrgCountry",txnDataMap.get("OrgCountry"));
		sendTxnMap.put("DestCountry",txnDataMap.get("DestCountry"));
		Logger.log("\n 3557 In receiveTransactionApi. \n txnDataMap.get(SndBranchCode) :"+ txnDataMap.get("SndBranchCode") + " txnDataMap.get(SndSubAgentID) " + txnDataMap.get("SndSubAgentID")  , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
		
		sendTxnMap.put("DestCurr",txnDataMap.get("DestCurr"));
		sendTxnMap.put("SSPLCCur",txnDataMap.get("SSPLCCur"));
		//sendTxnMap.put("DeliveryType",new Integer(""+txnDataMap.get("DeliveryType")));
		sendTxnMap.put("DeliveryType",txnDataMap.get("DeliveryType"));
		//sendTxnMap.put("SendAgentCode",new Integer(""+txnDataMap.get("SendAgentCode")));
		sendTxnMap.put("SendAgentCode",""+txnDataMap.get("SendAgentCode"));
		sendTxnMap.put("SndBranchCode",((txnDataMap.get("SndBranchCode") != null && !txnDataMap.get("SndBranchCode").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("SndBranchCode").toString().trim()) : 0));
		sendTxnMap.put("SndSubAgentID",((txnDataMap.get("SndSubAgentID") != null && !txnDataMap.get("SndSubAgentID").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("SndSubAgentID").toString().trim()) : 0));
		sendTxnMap.put("PayoutCurr",txnDataMap.get("PayoutCurr"));
		Logger.log("\n 3567 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
		
		sendTxnMap.put("RAPSCurr",txnDataMap.get("RAPSCurr"));
		sendTxnMap.put("SendAgSetlCurr",txnDataMap.get("SendAgSetlCurr"));
		sendTxnMap.put("RACSCurr",txnDataMap.get("RACSCurr"));
		sendTxnMap.put("RSP2LCurr",txnDataMap.get("RSP2LCurr"));
		sendTxnMap.put("RSP2BCurr",txnDataMap.get("RSP2BCurr"));
		sendTxnMap.put("SSPBCurr",txnDataMap.get("SSPBCurr"));
	  //sendTxnMap.put("FCAmount",((txnDataMap.get("FCAmount") != null && !txnDataMap.get("FCAmount").toString().trim().isEmpty()) ? txnDataMap.get("FCAmount").toString().trim() : 0.0));
		sendTxnMap.put("FCAmount",(txnDataMap.get("FCAmount") != null && !txnDataMap.get("FCAmount").toString().trim().isEmpty()) ? new BigDecimal(txnDataMap.get("FCAmount").toString().trim()) : BigDecimal.ZERO);
		//sendTxnMap.put("BCAmount",new Double(""+txnDataMap.get("BCAmount")));
		Logger.log("\n 3963 In receiveTransactionApi. Before RcvAmountBC ", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
		//	sendTxnMap.put("RcvAmountBC",((txnDataMap.get("RcvAmountBC") != null && !txnDataMap.get("RcvAmountBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvAmountBC").toString().trim()) : 0.0));			
		/*
		 * String rcvAmtStr = (txnDataMap.get("RcvAmountBC") != null &&
		 * !txnDataMap.get("RcvAmountBC").toString().trim().isEmpty()) ?
		 * txnDataMap.get("RcvAmountBC").toString().trim() : "0.000";
		 * sendTxnMap.put("RcvAmountBC", rcvAmtStr);
		 */	
		sendTxnMap.put("RcvAmountBC",(txnDataMap.get("RcvAmountBC") != null && !txnDataMap.get("RcvAmountBC").toString().trim().isEmpty()) 
				? new BigDecimal(txnDataMap.get("RcvAmountBC").toString().trim())
			        : BigDecimal.ZERO
			);		
		Logger.log("\n 3965 In receiveTransactionApi. After RcvAmountBC "+sendTxnMap.get("RcvAmountBC"), "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
		Logger.log("\n 3577 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
 
		sendTxnMap.put("BAmtSPBC",((txnDataMap.get("BAmtSPBC") != null && !txnDataMap.get("BAmtSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("BAmtSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("FXGainLossBC",((txnDataMap.get("FXGainLossBC") != null && !txnDataMap.get("FXGainLossBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("FXGainLossBC").toString().trim()) : 0.0));
		sendTxnMap.put("FXMarginBC",((txnDataMap.get("FXMarginBC") != null && !txnDataMap.get("FXMarginBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("FXMarginBC").toString().trim()) : 0.0));
		sendTxnMap.put("IssuanceMarginBC",((txnDataMap.get("IssuanceMarginBC") != null && !txnDataMap.get("IssuanceMarginBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("IssuanceMarginBC").toString().trim()) : 0.0));
		sendTxnMap.put("SaftyMarginBC",((txnDataMap.get("SaftyMarginBC") != null && !txnDataMap.get("SaftyMarginBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("SaftyMarginBC").toString().trim()) : 0.0));
		sendTxnMap.put("PayoutSP2BCAmount",((txnDataMap.get("PayoutSP2BCAmount") != null && !txnDataMap.get("PayoutSP2BCAmount").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("PayoutSP2BCAmount").toString().trim()) : 0.0));
		sendTxnMap.put("RcvAgPrincUSD",((txnDataMap.get("RcvAgPrincUSD") != null && !txnDataMap.get("RcvAgPrincUSD").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvAgPrincUSD").toString().trim()) : 0.0));
		sendTxnMap.put("SendCompanyCd",((txnDataMap.get("SendCompanyCd") != null && !txnDataMap.get("SendCompanyCd").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("SendCompanyCd").toString().trim()) : 0));
		Logger.log("\n 3586 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
				
		//sendTxnMap.put("SendCompanyCd",""+txnDataMap.get("SendCompanyCd"));
		sendTxnMap.put("ReceiveCompanyCd",((txnDataMap.get("ReceiveCompanyCd") != null && !txnDataMap.get("ReceiveCompanyCd").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("ReceiveCompanyCd").toString().trim()) : 0));
		//sendTxnMap.put("ReceiveCompanyCd",""+txnDataMap.get("ReceiveCompanyCd"));
		sendTxnMap.put("CommExpAmount",((txnDataMap.get("CommExpAmount") != null && !txnDataMap.get("CommExpAmount").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("CommExpAmount").toString().trim()) : 0.0));
		sendTxnMap.put("CommExpAmountAgStl",((txnDataMap.get("CommExpAmountAgStl") != null && !txnDataMap.get("CommExpAmountAgStl").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("CommExpAmountAgStl").toString().trim()) : 0.0));
		sendTxnMap.put("CommExpBC",((txnDataMap.get("CommExpBC") != null && !txnDataMap.get("CommExpBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("CommExpBC").toString().trim()) : 0.0));
		sendTxnMap.put("CommExpAmtVAT",((txnDataMap.get("CommExpAmtVAT") != null && !txnDataMap.get("CommExpAmtVAT").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("CommExpAmtVAT").toString().trim()) : 0.0));
		sendTxnMap.put("CommExpBCVAT",((txnDataMap.get("CommExpBCVAT") != null && !txnDataMap.get("CommExpBCVAT").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("CommExpBCVAT").toString().trim()) : 0.0));
		sendTxnMap.put("CommExpAmtVATAgStl",((txnDataMap.get("CommExpAmtVATAgStl") != null && !txnDataMap.get("CommExpAmtVATAgStl").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("CommExpAmtVATAgStl").toString().trim()) : 0.0));
		Logger.log("\n 3596 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
		
		//sendTxnMap.put("CommIncAmountLC",new Double(""+txnDataMap.get("CommIncAmountLC")));
		//sendTxnMap.put("CommIncBC",new Double(""+txnDataMap.get("CommIncBC")));
		//sendTxnMap.put("CommIncAmtLCVAT",new Double(""+txnDataMap.get("CommIncAmtLCVAT")));
		//sendTxnMap.put("CommIncBCVAT",new Double(""+txnDataMap.get("CommIncBCVAT")));
		sendTxnMap.put("RcvAgCommUSD",((txnDataMap.get("RcvAgCommUSD") != null && !txnDataMap.get("RcvAgCommUSD").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvAgCommUSD").toString().trim()) : 0.0));
		//sendTxnMap.put("RcvAgVCommSPLC",new Double(""+txnDataMap.get("RcvAgVCommSPLC")));
		//sendTxnMap.put("RcvAgVCommSPBC",new Double(""+txnDataMap.get("RcvAgVCommSPBC")));
		//sendTxnMap.put("RcvAgComVATSPLC",new Double(""+txnDataMap.get("RcvAgComVATSPLC")));
		//sendTxnMap.put("RcvAgComVATSPBC",new Double(""+txnDataMap.get("RcvAgComVATSPBC")));
		sendTxnMap.put("RcvAgComShSP2BC",((txnDataMap.get("RcvAgComShSP2BC") != null && !txnDataMap.get("RcvAgComShSP2BC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvAgComShSP2BC").toString().trim()) : 0.0));
		sendTxnMap.put("RcvAgComShRACSC",((txnDataMap.get("RcvAgComShRACSC") != null && !txnDataMap.get("RcvAgComShRACSC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvAgComShRACSC").toString().trim()) : 0.0));
		sendTxnMap.put("RcvAgComShUSD",((txnDataMap.get("RcvAgComShUSD") != null && !txnDataMap.get("RcvAgComShUSD").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvAgComShUSD").toString().trim()) : 0.0));
		Logger.log("\n 3609 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);

		//sendTxnMap.put("RcvAgVCommSP2LC",new Double(""+txnDataMap.get("RcvAgVCommSP2LC")));
		//sendTxnMap.put("RcvAgVCommSP2BC",new Double(""+txnDataMap.get("RcvAgVCommSP2BC")));
		//sendTxnMap.put("RcvAgComVATSP2LC",new Double(""+txnDataMap.get("RcvAgComVATSP2LC")));
		//sendTxnMap.put("RcvAgComVATSP2BC",new Double(""+txnDataMap.get("RcvAgComVATSP2BC")));
		//sendTxnMap.put("TCAmtUSD",new Double(""+txnDataMap.get("TCAmtUSD")));
		//sendTxnMap.put("OutVATNoCommSPBC",new Double(""+txnDataMap.get("OutVATNoCommSPBC")));
		//sendTxnMap.put("OutVATNoCommUSD",new Double(""+txnDataMap.get("OutVATNoCommUSD")));
		//sendTxnMap.put("OutVATAppComSPBC",new Double(""+txnDataMap.get("OutVATAppComSPBC")));
		sendTxnMap.put("OutVATAppComSPLC",((txnDataMap.get("OutVATAppComSPLC") != null && !txnDataMap.get("OutVATAppComSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("OutVATAppComSPLC").toString().trim()) : 0.0));
		//sendTxnMap.put("OutVATComSPBC",new Double(""+txnDataMap.get("OutVATComSPBC")));
		//sendTxnMap.put("OutVATComSPLC",new Double(""+txnDataMap.get("OutVATComSPLC")));
		//sendTxnMap.put("CommShRcvSPUSD",new Double(""+txnDataMap.get("CommShRcvSPUSD")));
		//sendTxnMap.put("CommShRcvSPBC",new Double(""+txnDataMap.get("CommShRcvSPBC")));
		//sendTxnMap.put("CommShSendSP2BC",new Double(""+txnDataMap.get("CommShSendSP2BC")));
		//sendTxnMap.put("VATableComShSP2LC",new Double(""+txnDataMap.get("VATableComShSP2LC")));
		//sendTxnMap.put("VATableComShSP2BC",new Double(""+txnDataMap.get("VATableComShSP2BC")));
		//sendTxnMap.put("VATOnComShSP2LC",new Double(""+txnDataMap.get("VATOnComShSP2LC")));
		//sendTxnMap.put("VATOnComShSP2BC",new Double(""+txnDataMap.get("VATOnComShSP2BC")));
		sendTxnMap.put("BackendChargeFC",((txnDataMap.get("BackendChargeFC") != null && !txnDataMap.get("BackendChargeFC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("BackendChargeFC").toString().trim()) : 0.0));
		sendTxnMap.put("BackendChargeBC",((txnDataMap.get("BackendChargeBC") != null && !txnDataMap.get("BackendChargeBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("BackendChargeBC").toString().trim()) : 0.0));
		sendTxnMap.put("BackChrgSPLC",((txnDataMap.get("BackChrgSPLC") != null && !txnDataMap.get("BackChrgSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("BackChrgSPLC").toString().trim()) : 0.0));
		sendTxnMap.put("BackChrgVATRSPLC",((txnDataMap.get("BackChrgVATRSPLC") != null && !txnDataMap.get("BackChrgVATRSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("BackChrgVATRSPLC").toString().trim()) : 0.0));
		sendTxnMap.put("BackChrgUSD",((txnDataMap.get("BackChrgUSD") != null && !txnDataMap.get("BackChrgUSD").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("BackChrgUSD").toString().trim()) : 0.0));
		Logger.log("\n 3633 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);

		//sendTxnMap.put("RcvSPBackChrgShUSD",new Double(""+txnDataMap.get("RcvSPBackChrgShUSD")));
		sendTxnMap.put("RcvSPBackChrgShSPBC", ((txnDataMap.get("RcvSPBackChrgShSPBC") != null && !txnDataMap.get("RcvSPBackChrgShSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvSPBackChrgShSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RcvSPBackChrgShBPC",((txnDataMap.get("RcvSPBackChrgShBPC") != null && !txnDataMap.get("RcvSPBackChrgShBPC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvSPBackChrgShBPC").toString().trim()) : 0.0));
		sendTxnMap.put("BackChrgSP2BC",((txnDataMap.get("BackChrgSP2BC") != null && !txnDataMap.get("BackChrgSP2BC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("BackChrgSP2BC").toString().trim()) : 0.0));
				
		//sendTxnMap.put("RcvSPBackChrgSP2LC",new Double(""+txnDataMap.get("RcvSPBackChrgSP2LC")));
		//sendTxnMap.put("SndSPBackChrgShSPBC",new Double(""+txnDataMap.get("SndSPBackChrgShSPBC")));
		//sendTxnMap.put("BackChrgIncRcvBPC",new Double(""+txnDataMap.get("BackChrgIncRcvBPC")));
		//sendTxnMap.put("BackChrgIncRcvSPBC",new Double(""+txnDataMap.get("BackChrgIncRcvSPBC")));
		//sendTxnMap.put("VATableBkChrgSPBC",new Double(""+txnDataMap.get("VATableBkChrgSPBC")));
		//sendTxnMap.put("BkChrgVATSPLC",new Double(""+txnDataMap.get("BkChrgVATSPLC")));
		//sendTxnMap.put("BkChrgVATSPBC",new Double(""+txnDataMap.get("BkChrgVATSPBC")));
		//sendTxnMap.put("BkChrgSndSPShBPC",new Double(""+txnDataMap.get("BkChrgSndSPShBPC")));
		//sendTxnMap.put("BkChrgSndSPShSP2BC",new Double(""+txnDataMap.get("BkChrgSndSPShSP2BC")));
		//sendTxnMap.put("BkChrgSndSPShUSD",new Double(""+txnDataMap.get("BkChrgSndSPShUSD")));
		//sendTxnMap.put("BkChrgRcvSPShSPBC",new Double(""+txnDataMap.get("BkChrgRcvSPShSPBC")));
		sendTxnMap.put("RebateBPC",((txnDataMap.get("RebateBPC") != null && !txnDataMap.get("RebateBPC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateBPC").toString().trim()) : 0.0));
		sendTxnMap.put("RebateSPBC",((txnDataMap.get("RebateSPBC") != null && !txnDataMap.get("RebateSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RebateUSD",((txnDataMap.get("RebateUSD") != null && !txnDataMap.get("RebateUSD").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateUSD").toString().trim()) : 0.0));
		Logger.log("\n 3652 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);

		sendTxnMap.put("VATableRebateSPLC",((txnDataMap.get("VATableRebateSPLC") != null && !txnDataMap.get("VATableRebateSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("VATableRebateSPLC").toString().trim()) : 0.0));
		sendTxnMap.put("VATableRebateSPBC",((txnDataMap.get("VATableRebateSPBC") != null && !txnDataMap.get("VATableRebateSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("VATableRebateSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RebateOutVATSPBC",((txnDataMap.get("RebateOutVATSPBC") != null && !txnDataMap.get("RebateOutVATSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateOutVATSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RebateOutVATSPLC",((txnDataMap.get("RebateOutVATSPLC") != null && !txnDataMap.get("RebateOutVATSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateOutVATSPLC").toString().trim()) : 0.0));
		//sendTxnMap.put("RebateSPShUSD",new Double(""+txnDataMap.get("RebateSPShUSD")));
		//sendTxnMap.put("RebateRcvSPShSP2BC",new Double(""+txnDataMap.get("RebateRcvSPShSP2BC")));
		//sendTxnMap.put("VatableRbtSndSPShSPLC",new Double(""+txnDataMap.get("VatableRbtSndSPShSPLC")));
		sendTxnMap.put("RebateSndSPShSPBC",((txnDataMap.get("RebateSndSPShSPBC") != null && !txnDataMap.get("RebateSndSPShSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateSndSPShSPBC").toString().trim()) : 0.0));
		Logger.log("\n 3661 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);

		//sendTxnMap.put("VatableRbtSndSPShSPBC",new Double(""+txnDataMap.get("VatableRbtSndSPShSPBC")));
		//sendTxnMap.put("RbtVATSndSPShSPLC",new Double(""+txnDataMap.get("RbtVATSndSPShSPLC")));
		//sendTxnMap.put("RbtVATSndSPShSPBC",new Double(""+txnDataMap.get("RbtVATSndSPShSPBC")));
		sendTxnMap.put("SARebateExpSPLC",((txnDataMap.get("SARebateExpSPLC") != null && !txnDataMap.get("SARebateExpSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("SARebateExpSPLC").toString().trim()) : 0.0));
		sendTxnMap.put("SARebateExpSPBC",((txnDataMap.get("SARebateExpSPBC") != null && !txnDataMap.get("SARebateExpSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("SARebateExpSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RebateInVATSPLC",((txnDataMap.get("RebateInVATSPLC") != null && !txnDataMap.get("RebateInVATSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateInVATSPLC").toString().trim()) : 0.0));
		sendTxnMap.put("RebateInVATSPBC",((txnDataMap.get("RebateInVATSPBC") != null && !txnDataMap.get("RebateInVATSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateInVATSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("SATotRebateSAPSC",((txnDataMap.get("SATotRebateSAPSC") != null && !txnDataMap.get("SATotRebateSAPSC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("SATotRebateSAPSC").toString().trim()) : 0.0));
		sendTxnMap.put("SATotRebateSPBC",((txnDataMap.get("SATotRebateSPBC") != null && !txnDataMap.get("SATotRebateSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("SATotRebateSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RemName",txnDataMap.get("RemName"));
		sendTxnMap.put("BeneName",txnDataMap.get("BeneName"));
		sendTxnMap.put("Remarks1",txnDataMap.get("Remarks1"));
		sendTxnMap.put("Remarks2",txnDataMap.get("Remarks2"));
		sendTxnMap.put("Remarks3",txnDataMap.get("Remarks3"));
		Logger.log("\n 3676 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);

		sendTxnMap.put("Remarks4",((txnDataMap.get("Remarks4") != null && !txnDataMap.get("Remarks4").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("Remarks4").toString().trim()) : 0));
		sendTxnMap.put("Remarks5",((txnDataMap.get("Remarks5") != null && !txnDataMap.get("Remarks5").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("Remarks5").toString().trim()) : 0));
		sendTxnMap.put("Remarks6",((txnDataMap.get("Remarks6") != null && !txnDataMap.get("Remarks6").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("Remarks6").toString().trim()) : 0.0));
		sendTxnMap.put("Remarks7",((txnDataMap.get("Remarks7") != null && !txnDataMap.get("Remarks7").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("Remarks7").toString().trim()) : 0.0));
		sendTxnMap.put("Remarks8",((txnDataMap.get("Remarks8") != null && !txnDataMap.get("Remarks8").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("Remarks8").toString().trim()) : 0.0));
		sendTxnMap.put("RVSupAgentID",((txnDataMap.get("RVSupAgentID") != null && !txnDataMap.get("RVSupAgentID").toString().trim().isEmpty()) ? Integer.parseInt(txnDataMap.get("RVSupAgentID").toString().trim()) : 0));
		sendTxnMap.put("RVSupAgComSetCur",txnDataMap.get("RVSupAgComSetCur"));
		sendTxnMap.put("RVSupAgComExpSPBC",((txnDataMap.get("RVSupAgComExpSPBC") != null && !txnDataMap.get("RVSupAgComExpSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RVSupAgComExpSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RVSupAgComExpSPLC",((txnDataMap.get("RVSupAgComExpSPLC") != null && !txnDataMap.get("RVSupAgComExpSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RVSupAgComExpSPLC").toString().trim()) : 0.0));
		sendTxnMap.put("RVSupAgComExpRSACSC",((txnDataMap.get("RVSupAgComExpRSACSC") != null && !txnDataMap.get("RVSupAgComExpRSACSC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RVSupAgComExpRSACSC").toString().trim()) : 0.0));
		sendTxnMap.put("RVSupAgComExpVATSPBC",((txnDataMap.get("RVSupAgComExpVATSPBC") != null && !txnDataMap.get("RVSupAgComExpVATSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RVSupAgComExpVATSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RVSupAgComExpVATSPLC",((txnDataMap.get("RVSupAgComExpVATSPLC") != null && !txnDataMap.get("RVSupAgComExpVATSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RVSupAgComExpVATSPLC").toString().trim()) : 0.0));
		sendTxnMap.put("RVSupAgComExpVATRSACSC",((txnDataMap.get("RVSupAgComExpVATRSACSC") != null && !txnDataMap.get("RVSupAgComExpVATRSACSC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RVSupAgComExpVATRSACSC").toString().trim()) : 0.0));
		sendTxnMap.put("RVSupAgComExpUSD",((txnDataMap.get("RVSupAgComExpUSD") != null && !txnDataMap.get("RVSupAgComExpUSD").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RVSupAgComExpUSD").toString().trim()) : 0.0));
		Logger.log("\n 3691 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);

		sendTxnMap.put("RebateSP2BC",((txnDataMap.get("RebateSP2BC") != null && !txnDataMap.get("RebateSP2BC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateSP2BC").toString().trim()) : 0.0));
		sendTxnMap.put("RebateShrSP2BC",((txnDataMap.get("RebateShrSP2BC") != null && !txnDataMap.get("RebateShrSP2BC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateShrSP2BC").toString().trim()) : 0.0));
		sendTxnMap.put("RebateShrUSD",((txnDataMap.get("RebateShrUSD") != null && !txnDataMap.get("RebateShrUSD").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateShrUSD").toString().trim()) : 0.0));
		sendTxnMap.put("RebateShrSPBC",((txnDataMap.get("RebateShrSPBC") != null && !txnDataMap.get("RebateShrSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateShrSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RebateIncSPBC",((txnDataMap.get("RebateIncSPBC") != null && !txnDataMap.get("RebateIncSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateIncSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RebateIncUSD",((txnDataMap.get("RebateIncUSD") != null && !txnDataMap.get("RebateIncUSD").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateIncUSD").toString().trim()) : 0.0));
		sendTxnMap.put("RebateIncVATSPBC",((txnDataMap.get("RebateIncVATSPBC") != null && !txnDataMap.get("RebateIncVATSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateIncVATSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RebateIncVATSPLC",((txnDataMap.get("RebateIncVATSPLC") != null && !txnDataMap.get("RebateIncVATSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RebateIncVATSPLC").toString().trim()) : 0.0));
		Logger.log("\n 3700 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);

		sendTxnMap.put("RcvAgIncShrSPBC",((txnDataMap.get("RcvAgIncShrSPBC") != null && !txnDataMap.get("RcvAgIncShrSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvAgIncShrSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RcvAgIncShrUSD",((txnDataMap.get("RcvAgIncShrUSD") != null && !txnDataMap.get("RcvAgIncShrUSD").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvAgIncShrUSD").toString().trim()) : 0.0));
		sendTxnMap.put("RcvAgIncShrVATSPBC",((txnDataMap.get("RcvAgIncShrVATSPBC") != null && !txnDataMap.get("RcvAgIncShrVATSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvAgIncShrVATSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RcvAgIncShrVATSPLC",((txnDataMap.get("RcvAgIncShrVATSPLC") != null && !txnDataMap.get("RcvAgIncShrVATSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvAgIncShrVATSPLC").toString().trim()) : 0.0));
		sendTxnMap.put("RcvAgIncShrSP2BC",((txnDataMap.get("RcvAgIncShrSP2BC") != null && !txnDataMap.get("RcvAgIncShrSP2BC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RcvAgIncShrSP2BC").toString().trim()) : 0.0));
		//sendTxnMap.put("RcvAgIncShrVATSP2BC",new Double(""+txnDataMap.get("RcvAgIncShrVATSP2BC")));
		sendTxnMap.put("NetSrvChrgNoVSP2BC",((txnDataMap.get("NetSrvChrgNoVSP2BC") != null && !txnDataMap.get("NetSrvChrgNoVSP2BC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("NetSrvChrgNoVSP2BC").toString().trim()) : 0.0));
		Logger.log("\n 3708 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);

		sendTxnMap.put("NetSrvChrgNoVSP2LC",((txnDataMap.get("NetSrvChrgNoVSP2LC") != null && !txnDataMap.get("NetSrvChrgNoVSP2LC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("NetSrvChrgNoVSP2LC").toString().trim()) : 0.0));
		sendTxnMap.put("NetSrvChrgVATSP2BC",((txnDataMap.get("NetSrvChrgVATSP2BC") != null && !txnDataMap.get("NetSrvChrgVATSP2BC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("NetSrvChrgVATSP2BC").toString().trim()) : 0.0));
		sendTxnMap.put("NetSrvChrgVATSP2LC",((txnDataMap.get("NetSrvChrgVATSP2LC") != null && !txnDataMap.get("NetSrvChrgVATSP2LC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("NetSrvChrgVATSP2LC").toString().trim()) : 0.0));
		sendTxnMap.put("RCMRebateVATSPBC",((txnDataMap.get("RCMRebateVATSPBC") != null && !txnDataMap.get("RCMRebateVATSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RCMRebateVATSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("RCMRebateVATSPLC",((txnDataMap.get("RCMRebateVATSPLC") != null && !txnDataMap.get("RCMRebateVATSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("RCMRebateVATSPLC").toString().trim()) : 0.0));
		sendTxnMap.put("SATotRebateUSD",((txnDataMap.get("SATotRebateUSD") != null && !txnDataMap.get("SATotRebateUSD").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("SATotRebateUSD").toString().trim()) : 0.0));
		sendTxnMap.put("NetSrvChrgSPBC",((txnDataMap.get("NetSrvChrgSPBC") != null && !txnDataMap.get("NetSrvChrgSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("NetSrvChrgSPBC").toString().trim()) : 0.0));	
		sendTxnMap.put("VATBackendChrgBC",((txnDataMap.get("VATBackendChrgBC") != null && !txnDataMap.get("VATBackendChrgBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("VATBackendChrgBC").toString().trim()) : 0.0)); 
		sendTxnMap.put("NetSrvChrgNoVSPBC",((txnDataMap.get("NetSrvChrgNoVSPBC") != null && !txnDataMap.get("NetSrvChrgNoVSPBC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("NetSrvChrgNoVSPBC").toString().trim()) : 0.0));
		sendTxnMap.put("NetSrvChrgSPLC",((txnDataMap.get("NetSrvChrgSPLC") != null && !txnDataMap.get("NetSrvChrgSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("NetSrvChrgSPLC").toString().trim()) : 0.0));
		Logger.log("\n 3719 In receiveTransactionApi." , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);

		sendTxnMap.put("FXAmountBPC",((txnDataMap.get("FXAmountBPC") != null && !txnDataMap.get("FXAmountBPC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("FXAmountBPC").toString().trim()) : 0.0));
		sendTxnMap.put("VATBackendChrgLC",((txnDataMap.get("VATBackendChrgLC") != null && !txnDataMap.get("VATBackendChrgLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("VATBackendChrgLC").toString().trim()) : 0.0)); 	//New sendXL Backend Charge in USD * 5% / SPLC
		sendTxnMap.put("NetSrvChrgNoVSPLC",((txnDataMap.get("NetSrvChrgNoVSPLC") != null && !txnDataMap.get("NetSrvChrgNoVSPLC").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("NetSrvChrgNoVSPLC").toString().trim()) : 0.0));
		sendTxnMap.put("NetSrvChrgUSD",((txnDataMap.get("NetSrvChrgUSD") != null && !txnDataMap.get("NetSrvChrgUSD").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("NetSrvChrgUSD").toString().trim()) : 0.0));
		sendTxnMap.put("VATableRebateUSD",((txnDataMap.get("VATableRebateUSD") != null && !txnDataMap.get("VATableRebateUSD").toString().trim().isEmpty()) ? Double.parseDouble(txnDataMap.get("VATableRebateUSD").toString().trim()) : 0.0));
		
		}
		catch(Throwable t)
		{
			Logger.log("\n 4045 Error while parsing.", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
		}
		Logger.log("\n\n 3726 In receiveTransactionApi " , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
		
			SimpleDateFormat formatter= new SimpleDateFormat("dd-MM-yyyy");
			Date date = new Date(System.currentTimeMillis());
			String currDate = formatter.format(date);

			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData = new ArrayList<>();
			reqRespData.add("ALN");					// groupId-0
			reqRespData.add("-99");					// userId-1
			reqRespData.add(rgtn);					// RGTN-2
			reqRespData.add("");					// RRN-3
			reqRespData.add("");					// EVENT-4
			reqRespData.add("");					// recvNickName-5
			reqRespData.add("");					// AGENCYID-6
			
			
			String operation = "ReceiveTransaction";
			
			Logger.log("\n\n 3745 In receiveTransactionApi \n reqRespData: "+ reqRespData + " operation: " + operation , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
			
			gotResponse = postPBCData(sendTxnMap,reqRespData,operation);		
			Logger.log("\n\n 3748 receiveTransactionApi \n operation: "+ operation +" gotResponse:"+ gotResponse + "\n map : "+ sendTxnMap , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO);
		}
		catch(Throwable t)
		{
			Logger.log("\n 3782 Error while parsing receiveTransactionApi.", "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", t, Logger.CRITICAL);
		}
		
		Logger.log("\n 3755 Final out receiveTransactionApi gotResponse :" + gotResponse , "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null , Logger.INFO, groupId);
		return gotResponse;
	}
	
	
	/////////////////////////////////// send txn api start //////////////////////////////
	
	
	public HashMap<String,Object> getSendTransactionTxnData(String groupId,String rgtn)
	{
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		String mandates					= "";
		DecimalFormat df = new DecimalFormat("0.###");
		DecimalFormat dfm = new DecimalFormat("0.####");
		HashMap<String,Object> txnMap = new HashMap<String,Object>();

		if ("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
			
			query.append(" SELECT									");
			query.append(" 		a.rgtn,								");//0
			query.append(" 		a.sendGroupId,						"); 
			query.append(" 		a.sendUserId,						"); 
			query.append(" 		a.sendLoginId,						"); 
			query.append("		d.firstName,						");
			query.append("		d.middleName,						");//5
			query.append("		d.lastName, 						");
			query.append(" 		a.sendCountryCode,					"); 
			query.append(" 		a.sendCurrencyCode,					"); 
			query.append(" 		a.sendAmount, 						");
			query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");//10
			query.append(" 		a.recvNickName,						"); 
			query.append(" 		a.recvFirstName,					");
			query.append(" 		a.recvMiddleName,					");
			query.append(" 		a.recvLastName, 					");
			query.append(" 		a.recvCountryCode,					");  //15
			query.append(" 		a.recvCurrencyCode,					"); 
			query.append(" 		a.recvAmount,						"); 
			query.append(" 		b.payAmount,						");//18
			query.append(" 		a.receiveModeCode,					"); 
			query.append(" 		a.recvAccHolderName,				");//20
			query.append(" 		a.recvAccNumber,					");
			query.append(" 		a.recvAccType,						");
			query.append(" 		a.recvMicr,							");
			query.append(" 		a.recvBankName,						");
			query.append(" 		a.recvBankBranch,					");//25
			query.append(" 		a.recvBankCity,						");
			query.append(" 		a.recvBankState,					");
			query.append(" 		a.recvIsSameBank,					");
			query.append(" 		a.recvNearestLogisticCity,			");
			query.append(" 		b.statusCode, 						");//30
			query.append(" 		e.description,	 					");
			query.append(" 		b.recordStatus,	 					");		
			query.append(" 		b.amtArrived,	 					");		
			query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //34
			query.append(" 		a.txnRefNo,							"); //35
			query.append(" 		a.programCode,						"); //36
			query.append(" 		a.purposeDesc,						"); //37
			query.append(" 		a.fircPurpose,						"); //38
			query.append(" 		payModeTypeAmount1+payModeTypeAmount2+payModeTypeAmount3+payModeTypeAmount4+payModeTypeAmount5+payModeTypeFee1+payModeTypeFee2+payModeTypeFee3+payModeTypeFee4+payModeTypeFee5 totalAmt	"); //39
			query.append(" 		, b.authorizedDate 	,				");//40
			query.append(" 		DATEDIFF(DAY,GETDATE(), a.expDeliveryDate) as datediff ,");//41
			query.append(" 		a.enteredAmount ,       ");//42
			query.append(" 		(select loginId from usermaster where a.agentId=userId),        ");//43
			query.append(" 		a.PROCESSINGPARTNER,			        ");//44
			query.append(" 		(SELECT lisServPrdId FROM AGENCYMASTER where agencyid=a.agencyId),			        ");//45
			query.append(" 		CONVERT(VARCHAR, a.bookingDate, 101) as TransactionDate,								");//46
			query.append(" 		d.mobile,																				");//47
			query.append(" 		(select settlementCurrency from agencymaster where agencyid=a.agencyId),			");//48
			query.append(" 		(select sendSareCurrencyCode from GroupTxnComissionDtls where  rgtn=a.rgtn),										");//49
			query.append(" 		(select top 1 liccurrency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId ),		");//50
			query.append(" 		(select top 1 currency from LicenseServiceProviderMaster l , agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId ),			");//51
			query.append(" 		a.interimConversionRate,			");//52 // fx cost wtd avg rate
			query.append(" 		a.LIMITCONVERSIONRATE,				");//53 
			query.append(" 		a.totalspread,						");//54 
			query.append(" 		a.spreadflatPercFlag,				");//55 
			query.append(" 		a.groupTxnFee,						");//56
			query.append(" 		a.custTxnFee,						");//57 
			query.append(" 		a.recvMicr,							");//58 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 liccurrency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId )), ");//59 SPBC (USD Rate)
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId )),							");//60 SPLC (USD Rate)
			query.append(" 		a.feeTax,							");//61 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select settlementCurrency from agencymaster where agencyid=a.agencyId) ),							");// 62 SAPSC_usd_rate 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select sendSareCurrencyCode from GroupTxnComissionDtls where  rgtn=a.rgtn) ),							");// 63 SACSC_usd_rate 
			query.append(" 		a.agentId,							");// 64 agentId 
			query.append(" 		a.agencyId,							");// 65 agencyId 
			query.append(" 		a.branchId,							");// 66 branchId 
			query.append(" 		(select top 1 calSendShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn),							");// 67 calSendShareAmnt 
			//query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCountryCode =(select l.countrycode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId) and (select top 1 calSendShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn) between rangeFrom and rangeTo and groupId=a.sendGroupId and roleId=a.sendRoleId and recordStatus='A' and isActive='Y' ) as VATRate, 		");// 68 calSendShareAmnt 
			//query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCurrencyCode =(select l.currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId) and ( (a.groupTxnFee+a.custTxnFee) * (select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId )) ) between rangeFrom and rangeTo and groupId=a.sendGroupId and roleId=a.sendRoleId and recordStatus='A' and isActive='Y' ) as VATRate, 		");// 68 calSendShareAmnt  
			query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCountryCode =(select l.countrycode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId) and groupId=a.sendGroupId and roleId=a.sendRoleId and recordStatus='A' and isActive='Y' ) as VATRate, 		");// 68 
			query.append(" 		a.txnSpread2 as AgentMargin, 		");// 69
			query.append(" 		a.backendChargesOn, 			 		");// 70
			query.append(" 		a.backendChargesCalculated,			 	");// 71
			query.append(" 		a.conversionRate,		 			 	");// 72 Customer Rate
			query.append(" 		(select y.agencytypename from agencymaster z,agencyType y where z.AGENCYTYPEID=y.agencytypeid and z.agencyid=a.agencyId) as agencyType,		 			 	");// 73
			query.append(" 		(select parentAgencyShare from GroupTxnComissionDtls where RGTN=a.rgtn) as SDSupAgComShrSPBC,																	");// 74
			query.append(" 		(SELECT lisServPrdId FROM AGENCYMASTER where cast(agencyid as varchar)=a.PROCESSINGPARTNER),			        ");//75
			//query.append(" 		(select top 1 providerCode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(agencyid as varchar)=a.PROCESSINGPARTNER) ,			        ");//75
			query.append(" 		(select recvSareCurrencyCode from GroupTxnComissionDtls where  rgtn=a.rgtn),							        ");//76
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (a.recvCurrencyCode) ),							");// 77 RAPSC_usd_rate 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select recvsarecurrencycode from GroupTxnComissionDtls where  rgtn=a.rgtn) ),							");// 78 RACSC_usd_rate 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=a.PROCESSINGPARTNER )),							");//79 RSPBC (USD Rate)
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 liccurrency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=a.PROCESSINGPARTNER )),							");//80 RSPLC (USD Rate)
			query.append(" 		(select top 1 currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=a.PROCESSINGPARTNER ),		");//81
			query.append(" 		(select top 1 liccurrency from LicenseServiceProviderMaster l , agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=a.PROCESSINGPARTNER ),			");//82
			query.append(" 		(case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=a.PROCESSINGPARTNER )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=a.PROCESSINGPARTNER and currencycode=a.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=a.PROCESSINGPARTNER and sellingCurrencyCode=a.recvCurrencyCode ) end ) as fxRateRecvAgent,			");//83
			query.append(" 		a.groupTxnSpread,			");//84
			query.append(" 		a.rgTxnSpread,			");//85
			query.append(" 		(select top 1 calRecvShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn),							");// 86 calRecvShareAmnt 
			query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCountryCode =(select l.countrycode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=a.PROCESSINGPARTNER ) and (select top 1 calRecvShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn) between rangeFrom and rangeTo and groupId=a.sendGroupId and roleId=a.sendRoleId and recordStatus='A' and isActive='Y') as recvVATRate, 		");// 87 calRecvShareAmnt
			query.append(" 		(select calculatedRebateAmnt from GroupTxnRebateDtls where rgtn= a.rgtn) as grossRebate, 		");// 88 calculatedRebateAmnt
			query.append(" 		(select calculatedSendShareValue from GroupTxnRebateDtls where rgtn= a.rgtn) as calculatedSendShareValue, 		");// 89 calculatedSendShareValue
			query.append(" 		(select top 1 calRecvParentAgntShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn),							");// 90 calRecvParentAgntShareAmnt 
			//query.append(" 		(select settlementCurrency from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=a.PROCESSINGPARTNER) and j.agencytypename='Super Agent'),							");// 91 superAgentSettlementCurrency 
			query.append(" 		(select settlementCurrency from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=a.agencyId) and j.agencytypename='Super Agent'),							");// 91 superAgentSettlementCurrency 
			//query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 settlementCurrency from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=a.PROCESSINGPARTNER) and j.agencytypename='Super Agent') ),							");//92 superAgentSettlementCurrencyRate (USD Rate)
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 settlementCurrency from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=a.agencyId) and j.agencytypename='Super Agent') ),							");//92 superAgentSettlementCurrencyRate (USD Rate)
			query.append(" 		( select calculatedRebateAmnt from GroupTxnRebateDtls where RGTN=a.rgtn ) as GrossRebateInUSD,		");// 93
			query.append(" 		a.branchId,		");// 94
			//query.append(" 		'0',				");// 94
			query.append(" 		a.txnSpread1 as alfaNowMargin,			");// 95
			//query.append(" 		(select agencyId from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=a.PROCESSINGPARTNER) and j.agencytypename='Super Agent'),							");// 96 superAgentSettlementCurrency 
			query.append(" 		(select agencyId from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=a.agencyId) and j.agencytypename='Super Agent'),							");// 96 superAgentSettlementCurrency 
			query.append(" 		(select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode=a.sendCurrencyCode) as sendAgentCurrUsdEqu,							");// 97 sendAgentCurrUsdEqu 
			query.append(" 		 a.feeTaxPercentage	,						");// 98 counrytax 
			query.append(" 		(SELECT agencyId FROM AGENCYMASTER where cast(agencyid as varchar)=a.PROCESSINGPARTNER),			        ");//99
			query.append(" 		convSendamount,			        ");//100 //addJ
			query.append(" 		( select transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 liccurrency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId )), ");//101 usd_transfer_rate
			query.append(" 		( a.feeTax * ( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode=a.sendCurrencyCode)) as TCVATUSD, ");//102 change_02
			query.append(" 		(select top 1 calSndParntAgtShrAmtInShareCur from GroupTxnComissionDtls where RGTN=a.rgtn),							");//103 change_02
			query.append(" 		(select top 1 calParentAgntSendShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn),							");//104 change_02
			query.append(" 		( 1000 * ( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode=a.recvCurrencyCode ) ) as recv_currency_Tre_rate, ");//105 change_02
			query.append(" 		(case when (a.payModeType1='CHEQUE' or a.payModeType2='CHEQUE' or a.payModeType3='CHEQUE' or a.payModeType4='CHEQUE' or a.payModeType5='CHEQUE') then (select top 1 FORMAT(tac.authorizedDate,'MM/dd/yyyy') from TxnAmtCollectionStatusDetails tac  where tac.rgtn=a.rgtn ) else (select top 1 FORMAT(tcd.createdDate,'MM/dd/yyyy')  from TxnCashDetails tcd where tcd.referenceId=a.rgtn) end ) as AuthDate ");//106 change_11
			query.append(" 		,a.feeFlatPercFlag as 'feeFlatPercFlag'					");// 107
			query.append(" 		,a.groupTxnFee as 'groupTxnFee'							");// 108
			query.append(" 		,a.convSendAmount as 'convSendAmount'					");// 109
			query.append(" 		,a.feeTax as feeTax										");// 110
	//		query.append(" 		,(b.payAmount / a.NETRATEAPPLIED) as newConvSendAmnt	");// 111  JIRA 1917 Robin / Adnan
			query.append(" 		,((ISNULL(b.payAmount, 0) + ISNULL(a.backendChargesCalculated, 0)) / NULLIF(a.NETRATEAPPLIED, 0))  AS 'newConvSendAmnt'	");// 111
			
			query.append(" FROM 									");
			
			query.append(" 		Transactions a, 					"); 
			query.append(" 		TransactionStatusDetails b, 		");
			query.append(" 		Sender d,							");
			query.append(" 		Status e							");
			
			query.append(" WHERE 									");
			query.append(" 		a.rgtn = b.rgtn 					");
			query.append(" AND	a.sendGroupId = d.groupId			");
		
			query.append(" AND	a.sendUserId = d.userId				");
			query.append(" AND	a.sendLoginId  = d.loginId			");
			query.append(" AND	b.statusCode = e.statusCode			");
			query.append(" AND	b.recordStatus  = 'A'				");
			query.append(" AND	a.sendGroupId	= ?					"); 
			query.append(" AND a.PROCESSINGPARTNER is not null		");
			query.append(" AND	a.rgtn  =	?					");
		  	query.append(" AND	a.sendRoleId IN						");
			query.append("		(SELECT roleId FROM role_mst		");
			query.append("		WHERE roleType in ('SEND','CORP') )			");  
			query.append(" ORDER BY a.bookingDate asc, a.rgtn, b.recordStatus");
			
		} else  { // for oracle
			//qry.append("select listagg(mandateCode, ',') within group (order by orderPriority) as mandateType from GroupCountryMandate WHERE groupId = ? AND isActive = 'Y'");
		}

		
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			//Logger.log("\n 3697 query  :"+query , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
			//Logger.log("\n 3698  params: " + params, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
			
			//recordData = repository.getRepositoryItems(query, params, paramTypes, groupId);

			if(rgtn != null && !"".equalsIgnoreCase(rgtn))
			{
				recordData = 	retriveSavedPBCDataList(groupId, rgtn, "SendTransaction");
				Logger.log("\n 212  rgtn: " + rgtn + "\n recordData.size(): " + recordData.size()  , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
			}			
			
			if(recordData == null || recordData.isEmpty())
			{
				Logger.log("\n 4242 query  :"+query, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				Logger.log("\n 4243 query params: " + params, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
			
				recordData = repository.getRepositoryItems(query, params, paramTypes, groupId);
				Logger.log("\n 4246  params: " + params + "\n recordData.size(): " + recordData.size() , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				
				int saveResultFlag = savePBCDataList(recordData, groupId, rgtn, "SendTransaction");
				Logger.log("\n 4249  rgtn: " + rgtn + " saveResultFlag :" + saveResultFlag , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
			}
			
			if(recordData != null && recordData.size() > 0)
			{
				RGUtil.decryptRowData(recordData, 4,5,6, 12, 13, 14, 20, 21,47);
					
				String [] temp = (String[])recordData.get(0);
				Logger.log("\n\n 3803 \n temp[0] :"+ temp[0]+ "\n temp :"+ temp, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				
				txnMap = new HashMap<String,Object>();
				
				double SPBC_usd_Rate = Double.parseDouble(temp[59]==null?"0":temp[59]);
				double SPLC_usd_rate = Double.parseDouble(temp[60]==null?"0":temp[60]);
				double SAPSC_usd_rate = Double.parseDouble(temp[62]==null?"0":temp[62]);
				double SACSC_usd_rate = Double.parseDouble(temp[63]==null?"0":temp[63]);
				
				double grossRebate 		= Double.parseDouble(temp[88]==null?"0":temp[88]);
				double calculatedSendShareValue = Double.parseDouble(temp[89]==null?"0":temp[89]);
				
				double VATRate		= Double.parseDouble(temp[68]==null?"0":temp[68]);
				double AgentMargin		= Double.parseDouble(temp[69]==null?"0":temp[69]);
				double CustomerRate		= Double.parseDouble(temp[72]==null?"0":temp[72]);
				String agencyType		= temp[73]==null?"":temp[73];
				double SDSupAgComShrSPBC= Double.parseDouble(temp[74]==null?"0":temp[74]);
				double USDeqvSendCurrency =  Double.parseDouble(temp[53]==null?"0":temp[53]);
				double USDeqvSendCurrency2 =  Double.parseDouble(temp[53]==null?"0":temp[53]);
				double fxCostWtdAvgRate =  Double.parseDouble(temp[52]==null?"0":temp[52]);
				
				double fxRateRecvAgent	= Double.parseDouble(temp[83]==null?"0":temp[83]);
				double safetyMargin		= Double.parseDouble(temp[84]==null?"0":temp[84]);
				double volatilityMargin = Double.parseDouble(temp[85]==null?"0":temp[85]);
				double alfaNowMargin	= Double.parseDouble(temp[95]==null?"0":temp[95]);
				double sendAgentCurrUsdEqu	= Double.parseDouble(temp[97]==null?"0":temp[97]);
				//double convSendamount	= Double.parseDouble(temp[100]==null?"0":temp[100]);
				
				double convSendamount	= Double.parseDouble(temp[111]==null?"0":temp[111]);	//Changed by Yashashree on 26th Nov 25
				
				double usd_transfer_rate= Double.parseDouble(temp[101]==null?"0":temp[101]);
				double calSndParntAgtShrAmtInShareCur= Double.parseDouble(temp[103]==null?"0":temp[103]);//change_02
				double calParentAgntSendShareAmnt= Double.parseDouble(temp[104]==null?"0":temp[104]);//change_02
				double recv_currency_Tre_rate= Double.parseDouble(temp[105]==null?"0":temp[105]);//change_02
				String authorizedDateN= (temp[106]==null?"":temp[106]);//change_11
				String sendCurrencyCode_Flag= (temp[8]==null?"":temp[8]);//change_11
				txnMap.put("Remarks3",authorizedDateN);
				
				double SPCompanyBCLCRate=0.0;
				SPCompanyBCLCRate = SPBC_usd_Rate * SPLC_usd_rate;
				
				txnMap.put("OrgCountry",temp[7]==null?"":temp[7]);
				txnMap.put("agencyType",agencyType);
				txnMap.put("SPBC_usd_Rate",temp[59]==null?"0":temp[59]);
				txnMap.put("SPLC_usd_rate",temp[60]==null?"0":temp[60]);
				
				txnMap.put("CompCodeSP",temp[45]==null?"":temp[45]);
				txnMap.put("TxnDate",temp[46]==null?"":temp[46]);
				
				Logger.log("\n 3744 temp[19]  :"+(temp[19]==null?"":temp[19]), "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				/*
				if("CP".equalsIgnoreCase(temp[19]==null?"":temp[19]))
					txnMap.put("DeliveryType","1");
				else if("DC".equalsIgnoreCase(temp[19]==null?"":temp[19]))
					txnMap.put("DeliveryType","2");
				else if("WL".equalsIgnoreCase(temp[19]==null?"":temp[19]))
					txnMap.put("DeliveryType","7");
				else if("DTD".equalsIgnoreCase(temp[19]==null?"":temp[19]))
					txnMap.put("DeliveryType","8");
				else
					txnMap.put("DeliveryType","0");
				*/
				String temp19 = (temp[19] == null ? "" : temp[19]);
				if(!"".equalsIgnoreCase(temp19)){
					temp19 = EnvProperties.getPropertyValue("AccountingAPIDeliveryType_" + temp19) == null ? "" : EnvProperties.getPropertyValue("AccountingAPIDeliveryType_" + temp19);
					Logger.log("\n 3808 temp19: " + temp19, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
				}	
				String DDeliveryType = ((temp19 == null || temp19 == "") ? "0" :temp19);
				txnMap.put("DeliveryType", DDeliveryType);
				Logger.log("\n 3812 temp[19]  :"+(temp[19]==null?"":temp[19]) + " DDeliveryType: " + DDeliveryType, "AutoDisbFileTransmissionDaemon.java", "recvTxnApi", null, Logger.INFO,groupId);
								
				String middleName= temp[5]==null?"":temp[5];
				
				if(!"".equals(middleName))
					txnMap.put("RemName",(temp[4]==null?"":temp[4])+" "+(middleName)+" "+(temp[6]==null?"":temp[6]));
				else
					txnMap.put("RemName",(temp[4]==null?"":temp[4])+" "+(temp[6]==null?"":temp[6]));
				
				String recvMiddleName= temp[13]==null?"":temp[13];
						
				if(!"".equals(recvMiddleName))
					txnMap.put("BeneName",(temp[12]==null?"":temp[12])+" "+(recvMiddleName)+" "+(temp[14]==null?"":temp[14]));
				else
					txnMap.put("BeneName",(temp[12]==null?"":temp[12])+" "+(temp[14]==null?"":temp[14]));
				
				//txnMap.put("FCAmount",temp[9]==null?"":temp[9]);
				double FCAmount = Double.parseDouble(temp[17]==null?"":temp[17]);
				txnMap.put("FCAmount",""+df.format(FCAmount));
				
				String recvAgentName= temp[99]==null?"":temp[99];
				txnMap.put("PickupCenter",recvAgentName);  /// check data type
				
				txnMap.put("RemMob",temp[47]==null?"":temp[47]);
				txnMap.put("BankName",temp[24]==null?"":temp[24]);
				txnMap.put("BranchName",temp[25]==null?"":temp[25]);
				txnMap.put("SAPSC",temp[48]==null?"":temp[48]);
				
				Logger.log("\n 3791 temp[96] :"+temp[96] + " temp[48]: " + temp[48] + " temp[49]: " + temp[49]  + " temp[0]: " + temp[0], "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				String SACSCBySDSupAgentID ="USD";
				String temp96 = (temp[96] == null || temp[96].isEmpty()) ? "0" : temp[96];
				String temp49 = (temp[49] == null || temp[49].isEmpty()) ? "" : temp[49];
				String temp48 = (temp[48] == null || temp[48].isEmpty()) ? "" : temp[48];
				if((Integer.parseInt(temp96)) > 0) {
					SACSCBySDSupAgentID = "USD";
				} else if( temp49.equalsIgnoreCase(temp48)) {
					SACSCBySDSupAgentID = temp48;
				}
				
				Logger.log("\n 3799 SACSCBySDSupAgentID :" + SACSCBySDSupAgentID + " temp96: " + temp96  + " temp49: " + temp49 + " temp48: " + temp48 + " RGTN temp[0]: " + temp[0], "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				
				txnMap.put("SACSC",SACSCBySDSupAgentID);
				txnMap.put("SDSupAgentID",temp[96]==null?"0":temp[96]);
				
				String SPBC = temp[50]==null?"":temp[50];
				txnMap.put("SPBC",SPBC);
				
				String SPLC = temp[51]==null?"":temp[51];
				txnMap.put("SPLC",SPLC);
				
				txnMap.put("SPCompanyBCLCRate",df.format(SPCompanyBCLCRate));
				
				//change AC-1490 same implemented down
				//BigDecimal  BAmtSPBC = parseBigDecimal(temp[17]==null?"0":temp[17]).divide(parseBigDecimal(""+fxCostWtdAvgRate),10, BigDecimal.ROUND_HALF_UP);
				//BAmtSPBC = BAmtSPBC.multiply(parseBigDecimal(""+SPBC_usd_Rate));
				//txnMap.put("BAmtSPBC",""+df.format(BAmtSPBC));
				
				Logger.log("\n BAmtSPBC  :" +"\n SPBC_usd_Rate:"+SPBC_usd_Rate+"\ntemp[35]"+(temp[35]==null?"":temp[35]), "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				
				double BCAmount=0.0,USDeqvCustomerRate=0.0;
				
				if("F".equalsIgnoreCase(temp[55]))
					USDeqvCustomerRate = ( fxCostWtdAvgRate - Double.parseDouble(temp[54]==null?"0":temp[54]) );
				else
					USDeqvCustomerRate = ( fxCostWtdAvgRate - ( fxCostWtdAvgRate * Double.parseDouble(temp[54]==null?"0":temp[54]) ) );
				
				Logger.log("\n4507 fxCostWtdAvgRate  :"+fxCostWtdAvgRate+"\n totalSPread:"+(temp[54]==null?"0":temp[54])+"\nUSDeqvCustomerRate:"+USDeqvCustomerRate + " sendCurrencyCode_Flag :"+ sendCurrencyCode_Flag, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				
				//BCAmount =  Double.parseDouble(temp[17]==null?"0":temp[17])/USDeqvCustomerRate;
				if("USD".equals(sendCurrencyCode_Flag)){
					BCAmount =  ( convSendamount );	//change AC-1618
				}else {
					BCAmount =  ( convSendamount*USDeqvSendCurrency  );	//change AC-1470
					
				}
				BCAmount = BCAmount * SPBC_usd_Rate;
				txnMap.put("BCAmount",""+df.format(BCAmount)); 
				
				double AgStlAmount=0.0;
					//AgStlAmount = (( FCAmount/USDeqvCustomerRate)/USDeqvSendCurrency  ) * sendAgentCurrUsdEqu ; //FCAmount /USD eqv Customer Rate/USD eqv Send Currency
					//AgStlAmount = (( FCAmount/USDeqvCustomerRate)/USDeqvSendCurrency  ) * SAPSC_usd_rate ; //FCAmount /USD eqv Customer Rate/USD eqv Send Currency
					if(USDeqvSendCurrency > 0 && SAPSC_usd_rate > 0)
						AgStlAmount = ( convSendamount*USDeqvSendCurrency  ) / SAPSC_usd_rate ; //( convSendamount/USDeqSendCurrency )*sendAgentSettlement Currency
					
					String SAPC_settlementCurrency = temp[48]==null?"":temp[48];  
					
					if(SAPC_settlementCurrency.equalsIgnoreCase(temp[8]==null?"":temp[8]))
						txnMap.put("AgStlAmount",  ""+df.format( Double.parseDouble(temp[42]==null?"0":temp[42])) );
					else
						txnMap.put("AgStlAmount",  ""+df.format(AgStlAmount) ); /// may be arror
					
					Logger.log("\n 492txnData size :"+(temp[17])+"\n USDeqvCustomerRate:"+USDeqvCustomerRate+"\n fxCostWtdAvgRate:"+fxCostWtdAvgRate + " AgStlAmount: " + AgStlAmount+"\nSAPSC_usd_rate:"+SAPSC_usd_rate, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
					
					double d_SafetyFxGain = 0.0, d_VolatilityFxGain = 0.0, d_AgentFxGain = 0.0, d_ALNFxGain = 0.0, d_GrossFxGain = 0.0, d_sendAmountUSD = 0.0;
					
					try
					{
						String LIMITCONVERSIONRATE 	= temp[53] == null ? "" : temp[53];	//t.LIMITCONVERSIONRATE
						// String convSendAmount 		= temp[191] == null ? "" : temp[191];	//convSendAmount 
						// String IBR_Rate 			= temp[202] == null ? "" : temp[202];	//t.interimConversionRate		
						String IBR_Rate 			= ""+fxCostWtdAvgRate;	//t.interimConversionRate	 52	
			
						// if("USD".equals(temp[6] == null ? "" : temp[6])){
						if("USD".equals(sendCurrencyCode_Flag)){
							d_sendAmountUSD = ( Double.parseDouble("" + convSendamount));
						}else{
							d_sendAmountUSD = (Double.parseDouble("" + LIMITCONVERSIONRATE) * Double.parseDouble("" + convSendamount));
						}
						String Safety_Margin		= temp[84] == null ? "" : temp[84];	//t.groupTxnSpread
						d_SafetyFxGain = ( (Double.parseDouble("" + d_sendAmountUSD) * Double.parseDouble("" + Safety_Margin)) / Double.parseDouble("" + IBR_Rate) );
						
						String Volatility_Margin	= temp[85] == null ? "" : temp[85];	//t.rgTxnSpread
						d_VolatilityFxGain = ( (Double.parseDouble("" + d_sendAmountUSD) * Double.parseDouble("" + Volatility_Margin)) / Double.parseDouble("" + IBR_Rate) );
						
						String ALN_Margin			= temp[95] == null ? "" : temp[95];	//t.txnSpread1
						d_ALNFxGain = ( (Double.parseDouble("" + d_sendAmountUSD) * Double.parseDouble("" + ALN_Margin)) / Double.parseDouble("" + IBR_Rate) );
						
						String Agent_Margin			= temp[69] == null ? "" : temp[69];	//t.txnSpread2
						d_AgentFxGain = ( (Double.parseDouble("" + d_sendAmountUSD) * Double.parseDouble("" + Agent_Margin)) / Double.parseDouble("" + IBR_Rate) );
						
						d_GrossFxGain = d_SafetyFxGain + d_VolatilityFxGain + d_ALNFxGain + d_AgentFxGain;
					}
					catch(Throwable t)
					{	
						Logger.log("\n 4007 Error while calling LIMITCONVERSIONRATE", "transaction360ReportALN_v1.jsp", "sendTxnApi", t, Logger.CRITICAL);
					}
					
					Logger.log("\n 4010 d_GrossFxGain  :"+ d_GrossFxGain   , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
					
					
				double FXIssMSafMBC=0.0;	
					//FXIssMSafMBC =   ( FCAmount / USDeqvCustomerRate ) - ( FCAmount / fxCostWtdAvgRate );   //(FCAmount / Customer rate) - (FCAmount / Cost rate)
				
				//FXIssMSafMBC = FXIssMSafMBC * SPBC_usd_Rate;
				FXIssMSafMBC = d_GrossFxGain / SPBC_usd_Rate;
				txnMap.put("FXIssMSafMBC",""+df.format(FXIssMSafMBC));
				
				//change AC-1490  
				//double BAmtSPBC =  (BCAmount - FXIssMSafMBC)/SPBC_usd_Rate; //change02
				//double BAmtSPBC =  (BCAmount - d_GrossFxGain)/SPBC_usd_Rate; //change03
				
				Logger.log("\n 4191 temp[17] : "+ temp[17]+ "  fxCostWtdAvgRate  :"+fxCostWtdAvgRate+" SPBC_usd_Rate:"+SPBC_usd_Rate, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				
				//change AC-1490 same implemented down //change04
				//BigDecimal  BAmtSPBC = parseBigDecimal(temp[17]==null?"0":temp[17]).divide(parseBigDecimal(""+fxCostWtdAvgRate),10, BigDecimal.ROUND_HALF_UP);
				//BAmtSPBC = BAmtSPBC.divide(parseBigDecimal(""+SPBC_usd_Rate)); 
				
				//change AC-1618 New Formula to avoid dependency on the wrong conversion rate applied on transaction BAmtSPBC= BCAmount– FXIssMSafMBC
				
				BigDecimal BAmtSPBC = parseBigDecimal(""+BCAmount).subtract(parseBigDecimal(""+FXIssMSafMBC));
				txnMap.put("BAmtSPBC",""+df.format(BAmtSPBC));
				Logger.log("\n 4197 BAmtSPBC : "+ BAmtSPBC + " : "+ df.format(BAmtSPBC)+ " = BCAmount  :"+BCAmount+"\n FXIssMSafMBC :"+ FXIssMSafMBC +"\n SPBC_usd_Rate:"+SPBC_usd_Rate, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				
				
				double serviceChargeVal= (Double.parseDouble(temp[56]==null?"0":temp[56]) + Double.parseDouble(temp[57]==null?"0":temp[57]));
				
				if((SACSCBySDSupAgentID).equalsIgnoreCase("USD")) {
					USDeqvSendCurrency = 1.00;	//change AC-1296 because in case of send currency is USD then t.LIMITCONVERSIONRATE::USDeqvSendCurrency should be 1 only niyas is also aggre
				}
				
				String feeFlatPercFlag = temp[107] == null ? "" : temp[107];
				double SendChargeAgStl=0.0;
				//if(USDeqvSendCurrency>0 && SAPSC_usd_rate > 0 && (temp[49]==null?"":temp[49]).equalsIgnoreCase("USD")) BugFix AC-1239
					if((SACSCBySDSupAgentID).equalsIgnoreCase("USD")) {
						if(USDeqvSendCurrency > 0 && SAPSC_usd_rate > 0) {
							SendChargeAgStl =( (Double.parseDouble(temp[56]==null?"0":temp[56]) + Double.parseDouble(temp[57]==null?"0":temp[57])) * USDeqvSendCurrency ) / SAPSC_usd_rate; 
						}
					}else {					
					if(feeFlatPercFlag.equalsIgnoreCase("P")) {
						SendChargeAgStl =  (Double.parseDouble(temp[109] == null ? "" :temp[109]) * Double.parseDouble(temp[108] == null ? "" :temp[108]) ) / 100;	//(convSendAmount * groupTxnFee)/100
					}else if(feeFlatPercFlag.equalsIgnoreCase("F")) {
						SendChargeAgStl =  Double.parseDouble(temp[108] == null ? "" :temp[108]);	//groupTxnFee
					}
				}
				txnMap.put("SendChargeAgStl",""+df.format(SendChargeAgStl));
				
				double TCAmtUSD = 0.0;
				 //TCAmtUSD = serviceChargeVal * USDeqvSendCurrency;
				 TCAmtUSD = serviceChargeVal * USDeqvSendCurrency2;	//AC-1371 niyas has suggested that USDeqvSendCurrency2 should be consider for TCAmtUSD, because it is commission. and not earlier change USDeqvSendCurrency (AC-1296) is only for  SendChargeAgStl
				txnMap.put("TCAmtUSD",""+df.format(TCAmtUSD));
				
				// AC - 1901
				String serviceChargesAdd1 = "0";
		                                    
		        if(feeFlatPercFlag.equalsIgnoreCase ("P"))
				{ 
					serviceChargesAdd1 = String.valueOf((Double.parseDouble(temp[109]) * Double.parseDouble(temp[56])) / 100);					
				}
				if(feeFlatPercFlag.equalsIgnoreCase ("F"))
				{ 
					serviceChargesAdd1 = temp[56];					
				}
				serviceChargesAdd1 = String.format("%.4f",(Double.parseDouble(serviceChargesAdd1)));				
				
				double SendChargeLC=0.0;
				if(SPLC_usd_rate>0) {
						//SendChargeLC = TCAmtUSD / SPLC_usd_rate;  //Service Charge in USD / Service Provider LC rate (Fetch from Treasury API)
						//SendChargeLC = SendChargeBC / SPLC_usd_rate;  //Service Charge in USD / Service Provider LC rate (Fetch from Treasury API)
					
					SendChargeLC = Double.parseDouble(serviceChargesAdd1) * sendAgentCurrUsdEqu / SPLC_usd_rate;
					
				}
				txnMap.put("SendChargeLC",""+df.format(SendChargeLC));
				
				double SendChargeBC=0.0, d_SendChargeBC=0.0;
						// SendChargeBC = SendChargeAgStl * USDeqvSendCurrency;
						//SendChargeBC = TCAmtUSD * SPBC_usd_Rate;	//newExcel Service Charge in USD *  SPBC rate
						SendChargeBC =  Double.parseDouble(serviceChargesAdd1) * sendAgentCurrUsdEqu / SPBC_usd_Rate;
						
				Logger.log("\n 4654 ConvSendAmount " + temp[109] + " | sendAgentCurrUsdEqu: " + sendAgentCurrUsdEqu
				+ " | SPBC_usd_Rate: " + SPBC_usd_Rate + " | SPLC_usd_rate: " + SPLC_usd_rate
				+ " | serviceChargesAdd1: " + serviceChargesAdd1,"AutoDisbFileTransmissionDaemon.java",
				"sendTxnApi",null,Logger.INFO,groupId);
							
				txnMap.put("SendChargeBC",""+df.format(SendChargeBC));
				
				double feeTaxSend =  Double.parseDouble(temp[98]==null?"0":temp[98]);
				double sendAgentCountryTax =  (Double.parseDouble(temp[98]==null?"0":temp[98]))/100;
				
				Logger.log("\n feeTaxSend :"+feeTaxSend, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				
				feeTaxSend = VATRate;
				
				Logger.log("\n VATRate :"+VATRate, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				
				double ChargeVATAgStl=0.0;
						//ChargeVATAgStl = ( SendChargeAgStl * feeTaxSend)/100 ; 
						ChargeVATAgStl = ( SendChargeAgStl * feeTaxSend) ; 
						//ChargeVATAgStl = Double.parseDouble(temp[61]==null?"0":temp[61]) * SAPSC_usd_rate ; 
						
				txnMap.put("ChargeVATAgStl",""+df.format(ChargeVATAgStl));
				
				double ChargeVATBC=0.0, d_ChargeVATBC = 0.0;
						// ChargeVATBC = ChargeVATAgStl * USDeqvSendCurrency;
						//ChargeVATBC = ChargeVATAgStl * USDeqvSendCurrency * SPBC_usd_Rate;
						//ChargeVATBC = (SendChargeBC * feeTaxSend) / 100;
						ChargeVATBC = (SendChargeBC * feeTaxSend); // 0.045
						
				txnMap.put("ChargeVATBC",""+df.format(ChargeVATBC));
				
				double ChargeVATLC=0.0;
				
				//if(SPLC_usd_rate>0)
					//	ChargeVATLC = ChargeVATBC / SPLC_usd_rate;  //ChargeVATBC / Get USD rate for the SPLC
						//ChargeVATLC = (SendChargeLC * feeTaxSend)/100 ;  //ChargeVATBC / Get USD rate for the SPLC
						ChargeVATLC = (SendChargeLC * feeTaxSend) ;  //ChargeVATBC / Get USD rate for the SPLC
				txnMap.put("ChargeVATLC",""+df.format(ChargeVATLC));
				
				 double calSendShareAmnt = Double.parseDouble(temp[67]==null?"0":temp[67]);
				 double SACShareAmtUSD=0.0;
				 //SACShareAmtUSD= serviceChargeVal * USDeqvSendCurrency;
				 SACShareAmtUSD= calSendShareAmnt;
				txnMap.put("SACShareAmtUSD",""+df.format(SACShareAmtUSD)); /// javaadd
				Logger.log("\n 4038 SACShareAmtUSD:"+SACShareAmtUSD, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				double AgentChargeLC=0.0;
				
				// AgentChargeLC=Double.parseDouble(temp[67]==null?"0":temp[67])/SPLC_usd_rate ;
				if(SPLC_usd_rate>0)
					 AgentChargeLC=calSendShareAmnt / SPLC_usd_rate ; 
				txnMap.put("AgentChargeLC",""+df.format(AgentChargeLC)); 
				
				double AgentChargeAgStl=0.0;
				Logger.log("\n 3933 SACSCBySDSupAgentID :" + SACSCBySDSupAgentID + " SACSC_usd_rate: " + SACSC_usd_rate + " calSendShareAmnt: " + calSendShareAmnt + " temp[67]: " + temp[67] + " temp[0]: " + temp[0] , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				String temp67 = (temp[67] == null || temp[67].isEmpty()) ? "0" : temp[67];
				if("USD".equalsIgnoreCase(SACSCBySDSupAgentID)) {
					AgentChargeAgStl = Double.parseDouble(temp67);
				}else if(SACSC_usd_rate>0){
					AgentChargeAgStl = calSendShareAmnt / SACSC_usd_rate;
				}	
				Logger.log("\n 3940 AgentChargeAgStl :" + AgentChargeAgStl + " temp[0]: " + temp[0] , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
								
				txnMap.put("AgentChargeAgStl",""+df.format(AgentChargeAgStl));
				Logger.log("\n 4057 AgentChargeAgStl:"+AgentChargeAgStl, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				double AgentChargeBC=0.0, d_AgentChargeBC = 0.0;
				 //AgentChargeBC= Double.parseDouble(temp[67]==null?"0":temp[67]);
				 AgentChargeBC = SACShareAmtUSD * SPBC_usd_Rate;
				 
				txnMap.put("AgentChargeBC",""+df.format(AgentChargeBC)); 
				Logger.log("\n 4063 AgentChargeBC:"+AgentChargeBC, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				double AgChargeVATLC=0.0;
				
				//if(SPLC_usd_rate>0)
				//AgChargeVATLC =  (Double.parseDouble(temp[67]==null?"0":temp[67]) * VATRate) / SPLC_usd_rate; //Need to Recheck
				AgChargeVATLC =  ( AgentChargeLC * feeTaxSend ) ; //Need to Recheck
			
				txnMap.put("AgChargeVATLC",""+df.format(AgChargeVATLC)); 
				Logger.log("\n 4071 AgChargeVATLC:"+AgChargeVATLC, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				double AgChargeVATAgStl=0.0;
					//AgChargeVATAgStl =  (Double.parseDouble(temp[67]==null?"0":temp[67]) * VATRate) / USDeqvSendCurrency; //Need to Recheck
					//AgChargeVATAgStl =  (AgentChargeAgStl * feeTaxSend)/100; //Need to Recheck
					AgChargeVATAgStl =  (AgentChargeAgStl * feeTaxSend); //Need to Recheck
				txnMap.put("AgChargeVATAgStl",""+df.format(AgChargeVATAgStl)); 
				Logger.log("\n 4077 AgChargeVATAgStl:"+AgChargeVATAgStl, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				double AgChargeVATBC=0.0;
				//AgChargeVATBC =  (Double.parseDouble(temp[67]==null?"0":temp[67]) * VATRate); 
				AgChargeVATBC = (AgentChargeBC * feeTaxSend ) ;
				
				txnMap.put("AgChargeVATBC",""+df.format(AgChargeVATBC)); 
				Logger.log("\n 4083 AgChargeVATBC:"+AgChargeVATBC, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				
				/*double FXAmountBC=0.0;		//need to check
				FXAmountBC  = (Double.parseDouble(temp[17]==null?"":temp[17])/ USDeqvCustomerRate ) - ( Double.parseDouble(temp[17]==null?"":temp[17])/ USDeqvCustomerRate + AgentMargin );
				txnMap.put("FXAmountBC",""+df.format(FXAmountBC));   */
				
				///////////////////////////////// fxMarginBc /////////////////////
				double sendAmtEquBasedOnFxCostWtdAvgRate=0.0;
				sendAmtEquBasedOnFxCostWtdAvgRate = FCAmount/fxCostWtdAvgRate;
				
				Logger.log("sendAmtEquBasedOnFxCostWtdAvgRate:"+sendAmtEquBasedOnFxCostWtdAvgRate, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				double sendAmtEquBasedOnCustomerRate=0.0;
				//sendAmtEquBasedOnCustomerRate = FCAmount/CustomerRate;
				sendAmtEquBasedOnCustomerRate = FCAmount/USDeqvCustomerRate;
				
				Logger.log("sendAmtEquBasedOnCustomerRate:"+sendAmtEquBasedOnCustomerRate, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				double diffAmtBetweenFxCostRateAndCustRate = 0.0;
					diffAmtBetweenFxCostRateAndCustRate = sendAmtEquBasedOnCustomerRate - sendAmtEquBasedOnFxCostWtdAvgRate;
					
				Logger.log("diffAmtBetweenFxCostRateAndCustRate:"+diffAmtBetweenFxCostRateAndCustRate, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				double totalspread = Double.parseDouble(temp[54]==null?"0":temp[54]);
				double marginSendCurr = 0.0;
				marginSendCurr = diffAmtBetweenFxCostRateAndCustRate / totalspread;
					
				Logger.log("marginSendCurr:"+marginSendCurr+"\ntotalspread:"+totalspread, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				double alfaNowMarginBC=0.0;
				alfaNowMarginBC = alfaNowMargin * marginSendCurr;

				double safetyMarginBC=0.0;
				safetyMarginBC = safetyMargin * marginSendCurr;

				double volatilityMarginBC=0.0;
				volatilityMarginBC = volatilityMargin * marginSendCurr;

				double agentMarginBC=0.0;
				agentMarginBC = AgentMargin * marginSendCurr;

				double totalMarginBC=0.0;
				totalMarginBC = totalspread * marginSendCurr;
				txnMap.put("totalMarginBC",""+df.format(totalMarginBC));
				
				Logger.log("alfaNowMarginBC:"+alfaNowMarginBC+"\nsafetyMarginBC:"+safetyMarginBC+"\nvolatilityMarginBC:"+volatilityMarginBC+"\nagentMarginBC:"+agentMarginBC+"\ntotalMarginBC:"+totalMarginBC, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				double ALNFxGain=0.0;
				ALNFxGain = (FCAmount/USDeqvCustomerRate) - (FCAmount/fxCostWtdAvgRate);
				
				double totalMarginNew=0.0;	
				if(totalspread > 0 )
					totalMarginNew = ALNFxGain/totalspread;
				
				Logger.log("ALNFxGain:"+ALNFxGain+"\ntotalMarginNew:"+totalMarginNew+"\ntotalspread:"+totalspread+"\naalfaNowMargin:"+alfaNowMargin+"\nsafetyMargin:"+safetyMargin+"\nvolatilityMargin:"+volatilityMargin+"\nAgentMargin:"+AgentMargin, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				double alfaNowMarginAfterConv =0.0;
				alfaNowMarginAfterConv = alfaNowMargin * totalMarginNew;
				txnMap.put("alfaNowMarginAfterConv",""+df.format(alfaNowMarginAfterConv));
				
				double safetyMarginAfterConv=0.0;
				safetyMarginAfterConv = safetyMargin * totalMarginNew;
				txnMap.put("safetyMarginAfterConv",""+df.format(safetyMarginAfterConv));
				
				double volatilityMarginAfterConv=0.0;
				volatilityMarginAfterConv = volatilityMargin * totalMarginNew;
				txnMap.put("volatilityMarginAfterConv",""+df.format(volatilityMarginAfterConv));
				
				double agentMarginAfterConv=0.0;
				agentMarginAfterConv = AgentMargin * totalMarginNew;
				txnMap.put("agentMarginAfterConv",""+df.format(agentMarginAfterConv));

				double FXAmountBC=0.0;
					//FXAmountBC = alfaNowMarginBC + safetyMarginBC + volatilityMarginBC ;
				if(totalMarginNew > 0)	
					FXAmountBC = ( (FCAmount/USDeqvCustomerRate)-(FCAmount/fxCostWtdAvgRate) )/(alfaNowMarginAfterConv+safetyMarginAfterConv+volatilityMarginAfterConv+agentMarginAfterConv) * agentMarginAfterConv * SPBC_usd_Rate ;//FXAmountBC = ( (FCAmount/USD eqv Customer Rate)-(FCAmount/FX Cost Rate Wtd Avg) ) / (totalSpread) *  Agent Margin *  SPBC_usd_Rate;
			
				txnMap.put("FXAmountBC",""+df.format(FXAmountBC));
				
				Logger.log("alfaNowMarginAfterConv:"+alfaNowMarginAfterConv+"\nsafetyMarginAfterConv:"+safetyMarginAfterConv+"\nvolatilityMarginAfterConv:"+volatilityMarginAfterConv+"\nagentMarginAfterConv:"+agentMarginAfterConv, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				Logger.log("alfaNowMarginBC:"+alfaNowMarginBC+"\nsafetyMarginBC:"+safetyMarginBC+"\nvolatilityMarginBC:"+volatilityMarginBC+"\nagentMarginBC:"+agentMarginBC+"\ntotalMarginBC:"+totalMarginBC, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				////////////////////////////////////////////////////////////////
				
				
				double FXAmountAgStl=0.0;
				//if(SAPSC_usd_rate>0)
					//FXAmountAgStl = FXAmountBC/ SAPSC_usd_rate ;
				if(totalMarginNew > 0 && SAPSC_usd_rate > 0)
					FXAmountAgStl = ( ( ( (FCAmount/USDeqvCustomerRate)-(FCAmount/fxCostWtdAvgRate) )/(alfaNowMarginAfterConv+safetyMarginAfterConv+volatilityMarginAfterConv+agentMarginAfterConv) ) * agentMarginAfterConv )/ SAPSC_usd_rate; ; // ADDJAVA
				txnMap.put("FXAmountAgStl",""+df.format(FXAmountAgStl)); 
				
				Logger.log("USDeqvCustomerRate:"+USDeqvCustomerRate+"\nfxCostWtdAvgRate:"+fxCostWtdAvgRate+"\nSPBC_usd_Rate:"+SPBC_usd_Rate+"\nSAPSC_usd_rate:"+SAPSC_usd_rate+"\nsafetyMargin:"+safetyMargin+"\nvolatilityMargin:"+volatilityMargin+"\nAgentMargin:"+AgentMargin, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				double BackendChargeFC=0.0;			//need to check with govinda
				if("RECV".equalsIgnoreCase(temp[70]==null?"0":temp[70]))
				{
					//BackendChargeFC = Double.parseDouble(temp[71]==null?"0":temp[71]) ;
				}
				else{
					BackendChargeFC = Double.parseDouble(temp[71]==null?"0":temp[71]) * Double.parseDouble(temp[72]==null?"0":temp[72]) ;
				}
			
				txnMap.put("BackendChargeFC",""+df.format(BackendChargeFC)); 
				
				double f27=0.0;
				 f27 =  (BackendChargeFC/USDeqvCustomerRate);
				 
				 double TCVATUSD = 0.0;
				
				Logger.log("f27:"+f27+"\n(temp[102]) :"+(temp[102]==null?"0":temp[102]) +"\ntemp[61] :"+(temp[61]==null?"0":temp[61]) , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
				 TCVATUSD = Double.parseDouble(temp[102]==null?"0":temp[102]) ; //change_26 //change_02
				txnMap.put("TCVATUSD",""+df.format(TCVATUSD)); 
				
				double BackendChargeBC=0.0, d_BackendChargeBC = 0.0;
				// BackendChargeBC = BackendChargeFC / USDeqvCustomerRate ;
				BackendChargeBC = f27 * SPBC_usd_Rate ;		//Backend Charge in USD *SPBC
				
				txnMap.put("BackendChargeBC",""+df.format(BackendChargeBC)); 
				txnMap.put("BackChrgUSD",""+df.format(f27)); 
				
				Logger.log("\n 4086 BackendChrgAgStl  temp[70] :"+temp[70] + " f27: " + f27 + " SAPSC_usd_rate: " + SAPSC_usd_rate + " temp[71]: " + temp[71] + " temp[49]: " + temp[49] + " SACSCBySDSupAgentID: " + SACSCBySDSupAgentID + " temp[0]: " + temp[0], "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				double BackendChrgAgStl=0.0;
				if((temp[70]==null?"":temp[70]).equalsIgnoreCase("SEND")) {
					if((SACSCBySDSupAgentID).equalsIgnoreCase("USD")) {
						//BackendChrgAgStl  = BackendChargeBC/USDeqvSendCurrency ; //BackendChargeBC/USD eqv Send Currency71
						BackendChrgAgStl  = f27;					
					}else {
						String temp71 = (temp[71] == null || temp[71].isEmpty()) ? "0" : temp[71];
						BackendChrgAgStl  = Double.parseDouble(temp71);
					}
				}
				Logger.log("\n 4097 BackendChrgAgStl :" + BackendChrgAgStl + " temp[0]: " + temp[0] , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);				
				
				txnMap.put("BackendChrgAgStl",""+df.format(BackendChrgAgStl)); 
				
				double BackChrgSPLC=0.0;
				
				//if(SPLC_usd_rate>0)
					//BackChrgSPLC  = BackendChargeBC/SPLC_usd_rate; 
					BackChrgSPLC  = f27 / SPLC_usd_rate; 
				txnMap.put("BackChrgSPLC",""+df.format(BackChrgSPLC)); 
				
				double VATBackendChrgBC=0.0;
				//VATBackendChrgBC = (BackendChargeBC * 5) / 100;
				VATBackendChrgBC = ( BackendChargeBC * feeTaxSend); // change_26
				txnMap.put("VATBackendChrgBC",""+df.format(VATBackendChrgBC)); 
				
				double VATBackendChrgAgStl=0.0;
				// VATBackendChrgAgStl  = VATBackendChrgBC/USDeqvSendCurrency ; //VATBackendChrgBC/USD eqv Send Currency
				
				//VATBackendChrgAgStl = BackendChrgAgStl * VATRate;				//New file BackendChrgAgStl*VAT rate
				VATBackendChrgAgStl =( BackendChrgAgStl * feeTaxSend); //change_26				
				txnMap.put("VATBackendChrgAgStl",""+df.format(VATBackendChrgAgStl)); 
				
				double VATBackendChrgLC=0.0, d_VATBackendChrgLC = 0.0, d_BackendChrg = 0.0, d_SPLC = 0.0;				
				d_BackendChrg = Double.parseDouble(temp[71] == null ? "0" : temp[71]);
				d_SPLC = SPLC_usd_rate;
				d_BackendChrg = (d_BackendChrg * 5) / 100;
				//if(d_SPLC > 0){
					VATBackendChrgLC = ( BackChrgSPLC * feeTaxSend);//change_26
				//}
				txnMap.put("VATBackendChrgLC",""+df.format(VATBackendChrgLC)); 	//New sendXL Backend Charge in USD * 5% / SPLC
				
				double CustomerLoyaltyBC=0.0;
				txnMap.put("CustomerLoyaltyBC",""+df.format(CustomerLoyaltyBC)); 
				
				double CustomerCRPBC=0.0;
				txnMap.put("CustomerCRPBC",""+df.format(CustomerCRPBC)); 
				
				double CustomerLoyaltyAgStl=0.0;
				txnMap.put("CustomerLoyaltyAgStl",""+df.format(CustomerLoyaltyAgStl)); 
				
				double CustomerCRPAgStl=0.0;
				txnMap.put("CustomerCRPAgStl",""+df.format(CustomerCRPAgStl));
				
				double CustTOTDiscSPLC=0.0;
				txnMap.put("CustTOTDiscSPLC",""+df.format(CustTOTDiscSPLC));
				
				txnMap.put("BRBCode",temp[58]==null?"":temp[58]);
				
				//int AgentID = Integer.parseInt(temp[64]==null?"0":temp[64]);
				//txnMap.put("AgentID",temp[64]==null?"0":temp[64]);
				txnMap.put("AgentID",temp[65]==null?"0":temp[65]);
				txnMap.put("AgencyId",temp[65]==null?"":temp[65]);
				//txnMap.put("BranchCode",temp[66]==null?"":temp[66]);
				txnMap.put("BranchCode","0");
				txnMap.put("PaymentRefNo",(temp[35]==null?"":temp[35])+"S");
				txnMap.put("DestCountry",temp[15]==null?"":temp[15]);
				txnMap.put("DestCurr",temp[16]==null?"":temp[16]);
				txnMap.put("RcvAgntCode",temp[44]==null?"0":temp[44]);
				
				txnMap.put("Remarks8",""+df.format((SPBC_usd_Rate * 1000)));//change_02
				txnMap.put("Remarks7",""+df.format(recv_currency_Tre_rate));//change_02
				
				//SDSupAgComShrSPBC = SDSupAgComShrSPBC * SPBC_usd_Rate;
				SDSupAgComShrSPBC = calParentAgntSendShareAmnt * SPBC_usd_Rate;//change_02
				txnMap.put("SDSupAgComShrSPBC",""+df.format(SDSupAgComShrSPBC)); //SDSuperChargeBC * SPBC rate
				
				double SDSupAgComShrSPLC=0.0;
				
				if(SPLC_usd_rate>0)
					SDSupAgComShrSPLC = SDSupAgComShrSPBC / SPLC_usd_rate ;
				txnMap.put("SDSupAgComShrSPLC",""+df.format(SDSupAgComShrSPLC));	//SDSuperChargeBC/ SPLC Rate from Treasury
				
				double SDSupAgComShrSSACSC=0.0;
				//SDSupAgComShrSSACSC = SDSupAgComShrSPBC / USDeqvSendCurrency ;
				//SDSupAgComShrSSACSC = calSndParntAgtShrAmtInShareCur ;//change_02
				//SDSupAgComShrSSACSC = calParentAgntSendShareAmnt ;//change_03
				String temp104 = (temp[104] == null || temp[104].isEmpty()) ? "0" : temp[104];
				SDSupAgComShrSSACSC = Double.parseDouble(temp104) ;//change_03
				Logger.log("\n 4180 SDSupAgComShrSSACSC :" + SDSupAgComShrSSACSC + " temp[104]: " + temp[104] + " temp[0]: " + temp[0] , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO,groupId);
				
				txnMap.put("SDSupAgComShrSSACSC",""+df.format(SDSupAgComShrSSACSC));
				
				double SDSupAgComShrVATSPBC=0.0;
				SDSupAgComShrVATSPBC = SDSupAgComShrSPBC * VATRate;
				txnMap.put("SDSupAgComShrVATSPBC",""+df.format(SDSupAgComShrVATSPBC));
				
				double SDSupAgComShrVATSPLC=0.0;
				//if(SPLC_usd_rate>0)
					//SDSupAgComShrVATSPLC = SDSupAgComShrVATSPBC / SPLC_usd_rate;
					
					//SDSupAgComShrVATSPLC = SDSupAgComShrVATSPLC * VATRate;
					SDSupAgComShrVATSPLC = SDSupAgComShrSPLC * feeTaxSend;
				txnMap.put("SDSupAgComShrVATSPLC",""+df.format(SDSupAgComShrVATSPLC));
				
				double SDSupAgComShrVATSSACSC=0.0;
				//SDSupAgComShrVATSSACSC = SDSupAgComShrVATSPBC / USDeqvSendCurrency;
				
				SDSupAgComShrVATSSACSC = SDSupAgComShrSSACSC * VATRate;
				txnMap.put("SDSupAgComShrVATSSACSC",""+df.format(SDSupAgComShrVATSSACSC));
				
				double SDSuperChargeBC=0.0;
				//SDSuperChargeBC= SDSupAgComShrSPBC;
				SDSuperChargeBC= calParentAgntSendShareAmnt;//change_02
				txnMap.put("SDSuperChargeBC",""+df.format(SDSuperChargeBC));
				
				double NetSrvChrgUSD=0.0;
				NetSrvChrgUSD = TCAmtUSD - SACShareAmtUSD - SDSuperChargeBC ;
				txnMap.put("NetSrvChrgUSD",""+df.format(NetSrvChrgUSD));
				
				double SSCVATAgStl=0.0;
				//SSCVATAgStl = ((serviceChargeVal * VATRate) ) * SAPSC_usd_rate;
				//SSCVATAgStl = TCVATUSD  / SAPSC_usd_rate;
				//SSCVATAgStl = Double.parseDouble( temp[61]==null?"0":temp[61] )  * SAPSC_usd_rate;
				if( (temp[49]==null?"":temp[49]).equalsIgnoreCase("USD"))
				{
					if(SAPC_settlementCurrency.equalsIgnoreCase(temp[8]==null?"":temp[8]))
						SSCVATAgStl = Double.parseDouble( temp[61]==null?"0":temp[61] ) ; // 07_03_2024
					else
						SSCVATAgStl = TCVATUSD / SAPSC_usd_rate;
				
				}else {
						SSCVATAgStl =   Double.parseDouble( temp[110] == null ? "0" : temp[110]);					
				}
				
				txnMap.put("SSCVATAgStl",""+df.format(SSCVATAgStl)); //change_02
				
				double SSCVATBC=0.0;
				//SSCVATBC = ((serviceChargeVal * VATRate) / 100) * SPBC_usd_Rate  ;
				SSCVATBC = TCVATUSD * SPBC_usd_Rate  ;
				txnMap.put("SSCVATBC",""+df.format(SSCVATBC));//change_02
				
				double NetSrvChrgSPBC=0.0;
				
				NetSrvChrgSPBC = NetSrvChrgUSD * SPBC_usd_Rate;
				txnMap.put("NetSrvChrgSPBC",""+df.format(NetSrvChrgSPBC));
				
				double NetSrvChrgSPLC=0.0;
					NetSrvChrgSPLC = NetSrvChrgUSD / SPLC_usd_rate;
				txnMap.put("NetSrvChrgSPLC",""+df.format(NetSrvChrgSPLC));
				
				double FXAmountBPC=0.0;
				txnMap.put("FXAmountBPC",""+df.format(FXAmountBPC));
				
				double NetSrvChrgNoVSPBC=0.0;
				NetSrvChrgNoVSPBC= ( NetSrvChrgUSD /(1+VATRate) ) * SPBC_usd_Rate ; //NetSrvChrgUSD / (1+VAT rate) * SPBC rate
				txnMap.put("NetSrvChrgNoVSPBC",""+df.format(NetSrvChrgNoVSPBC));
				
				double NetSrvChrgNoVSPLC=0.0;
				
				//if(SPLC_usd_rate>0)
					//NetSrvChrgNoVSPLC= NetSrvChrgNoVSPBC / (1+VATRate) ;
				
					NetSrvChrgNoVSPLC=( NetSrvChrgUSD /(1+VATRate) ) / SPLC_usd_rate ;
					//NetSrvChrgNoVSPLC=( NetSrvChrgUSD /(1+VATRate) ) * SPLC_usd_rate ;
				txnMap.put("NetSrvChrgNoVSPLC",""+df.format(NetSrvChrgNoVSPLC));
				
				double NetSrvChrgVATSPBC=0.0;
				NetSrvChrgVATSPBC= NetSrvChrgNoVSPBC * VATRate ;
				txnMap.put("NetSrvChrgVATSPBC",""+df.format(NetSrvChrgVATSPBC));
				
				double NetSrvChrgVATSPLC=0.0;
				
				if(VATRate>0)
					NetSrvChrgVATSPLC= NetSrvChrgNoVSPLC * VATRate ;
					//NetSrvChrgVATSPLC= NetSrvChrgNoVSPLC / VATRate ;
					
				txnMap.put("NetSrvChrgVATSPLC",""+df.format(NetSrvChrgVATSPLC));
				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in select", "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
			recordData = null;
		}
		
		return txnMap;
	}
	
	public String sendTransactionApi(String groupId,String rgtn) {
		LinkedHashMap<String,Object> sendTxnMap = new LinkedHashMap<String,Object>();
		HashMap<String,Object> txnDataMap = new HashMap<String,Object>();
		String gotResponse = "";
		
		try {
			Logger.log("\n\n 4941 sendTransactionApi \n rgtn: "+ rgtn , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
			
			txnDataMap  = getSendTransactionTxnData( groupId,rgtn );
			Logger.log("\n\n 4944 sendTransactionApi \n rgtn: "+ rgtn+ "\n txnDataMap : "+ txnDataMap , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
			
			
			int resultIns =-1;
			
			try{
				if(checkExistRgtn( groupId, rgtn)){} 	//check transactionAltDetails
				else{
					resultIns = insertReqData( groupId, rgtn);
				}					
			}
			catch(Throwable t)
			{
				Logger.log("Error in checkExistRgtn", "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", t, Logger.CRITICAL, groupId);
			}
		} 
		catch(Throwable t)
		{
			Logger.log("Error in getTxnData", "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", t, Logger.CRITICAL, groupId);
		}
		
		try
		{
		
			try
			{
				Logger.log("\n\n 4970 sendTransactionApi  rgtn: "+ rgtn  , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
				
		sendTxnMap.put("CompCodeSP",new Integer(""+txnDataMap.get("CompCodeSP"))); //SELECT lisServPrdId FROM AGENCYMASTER where agencyid='240';
		sendTxnMap.put("AgentID",new Integer(""+txnDataMap.get("AgentID")));
		sendTxnMap.put("BranchCode",new Integer(""+txnDataMap.get("BranchCode")));
		sendTxnMap.put("SubAgentID",0);//Sub Agent ID
		sendTxnMap.put("AccessKey","0");
		sendTxnMap.put("SecurityKey","0");
		sendTxnMap.put("ServiceCode",201);
		sendTxnMap.put("UserCode",100);
		sendTxnMap.put("PaymentRefNo",txnDataMap.get("PaymentRefNo"));
		sendTxnMap.put("OrgCountry",txnDataMap.get("OrgCountry"));
		//sendTxnMap.put("AgTxnRefNo",txnDataMap.get("PaymentRefNo"));
		sendTxnMap.put("AgTxnRefNo","");
		sendTxnMap.put("TxnDate",txnDataMap.get("TxnDate"));
		sendTxnMap.put("DestCountry",txnDataMap.get("DestCountry"));
		sendTxnMap.put("DestCurr",txnDataMap.get("DestCurr"));
		sendTxnMap.put("DeliveryType",txnDataMap.get("DeliveryType"));
		sendTxnMap.put("PayoutType",1);
		sendTxnMap.put("RcvAgntCode",new Integer(""+txnDataMap.get("RcvAgntCode")));
		sendTxnMap.put("RcvSubAgntCode",0);
		sendTxnMap.put("RemName",txnDataMap.get("RemName"));
		sendTxnMap.put("BeneName",txnDataMap.get("BeneName"));
		sendTxnMap.put("SAPSC",txnDataMap.get("SAPSC"));
		sendTxnMap.put("SACSC",txnDataMap.get("SACSC"));
		sendTxnMap.put("SPBC",txnDataMap.get("SPBC"));
		sendTxnMap.put("SPLC",txnDataMap.get("SPLC"));
		sendTxnMap.put("SPCompanyBCLCRate",new Double(""+txnDataMap.get("SPCompanyBCLCRate")));	
		Logger.log("\n\n 4998 sendTransactionApi  rgtn: "+ rgtn  , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
	//	sendTxnMap.put("FCAmount",txnDataMap.get("FCAmount"));
		sendTxnMap.put("FCAmount", new BigDecimal(txnDataMap.get("FCAmount").toString()));

		try
		{
			Logger.log("5112 FCAmount  : "+ new Double(""+txnDataMap.get("FCAmount")), "AutoDisbFileTransmissionDaemon.java", "sendTxnApi_log", null, Logger.INFO, groupId);
			Logger.log("FCAmount 2 :"+txnDataMap.get("FCAmount"), "AutoDisbFileTransmissionDaemon.java", "sendTxnApi_log", null, Logger.INFO, groupId);
		}
		catch (Exception e)
		{
			Logger.log("Error in displaying amount in log  : for  rgtn: "+ rgtn, "AutoDisbFileTransmissionDaemon.java", "sendTxnApi_log", e, Logger.INFO, groupId);
		}
		
		sendTxnMap.put("BAmtSPBC",new Double(""+txnDataMap.get("BAmtSPBC")));
		sendTxnMap.put("BCAmount",new Double(""+txnDataMap.get("BCAmount")));
		sendTxnMap.put("AgStlAmount",new Double(""+txnDataMap.get("AgStlAmount")));
		sendTxnMap.put("FXIssMSafMBC",new Double(""+txnDataMap.get("FXIssMSafMBC")));
		sendTxnMap.put("SendChargeAgStl",new Double(""+txnDataMap.get("SendChargeAgStl")));
		sendTxnMap.put("SendChargeBC",new Double(""+txnDataMap.get("SendChargeBC")));
		sendTxnMap.put("SendChargeLC",new Double(""+txnDataMap.get("SendChargeLC")));
		sendTxnMap.put("TCAmtUSD",new Double(""+txnDataMap.get("TCAmtUSD")));
		sendTxnMap.put("ChargeVATAgStl",new Double(""+txnDataMap.get("ChargeVATAgStl")));
		sendTxnMap.put("ChargeVATBC",new Double(""+txnDataMap.get("ChargeVATBC")));
		sendTxnMap.put("ChargeVATLC",new Double(""+txnDataMap.get("ChargeVATLC")));
		sendTxnMap.put("TCVATUSD",new Double(""+txnDataMap.get("TCVATUSD")));
		sendTxnMap.put("AgentChargeLC",new Double(""+txnDataMap.get("AgentChargeLC")));
		sendTxnMap.put("AgentChargeAgStl",new Double(""+txnDataMap.get("AgentChargeAgStl")));
		sendTxnMap.put("AgentChargeBC",new Double(""+txnDataMap.get("AgentChargeBC")));
		sendTxnMap.put("SACShareAmtUSD",new Double(""+txnDataMap.get("SACShareAmtUSD")));
		sendTxnMap.put("AgChargeVATLC",new Double(""+txnDataMap.get("AgChargeVATLC")));
		sendTxnMap.put("AgChargeVATAgStl",new Double(""+txnDataMap.get("AgChargeVATAgStl")));
		sendTxnMap.put("AgChargeVATBC",new Double(""+txnDataMap.get("AgChargeVATBC")));
		sendTxnMap.put("FXAmountAgStl",new Double(""+txnDataMap.get("FXAmountAgStl")));
		sendTxnMap.put("FXAmountBC",new Double(""+txnDataMap.get("FXAmountBC")));
		sendTxnMap.put("BackendChargeFC",new Double(""+txnDataMap.get("BackendChargeFC")));
		sendTxnMap.put("BackendChargeBC",new Double(""+txnDataMap.get("BackendChargeBC")));
		sendTxnMap.put("BackendChrgAgStl",new Double(""+txnDataMap.get("BackendChrgAgStl")));
		sendTxnMap.put("BackChrgSPLC",new Double(""+txnDataMap.get("BackChrgSPLC")));
		sendTxnMap.put("VATBackendChrgAgStl",new Double(""+txnDataMap.get("VATBackendChrgAgStl")));
		sendTxnMap.put("VATBackendChrgBC",new Double(""+txnDataMap.get("VATBackendChrgBC")));
		sendTxnMap.put("VATBackendChrgLC",new Double(""+txnDataMap.get("VATBackendChrgLC")));
		sendTxnMap.put("CustomerLoyaltyBC",new Double(""+txnDataMap.get("CustomerLoyaltyBC")));
		sendTxnMap.put("CustomerCRPBC",new Double(""+txnDataMap.get("CustomerCRPBC")));
		sendTxnMap.put("CustomerLoyaltyAgStl",new Double(""+txnDataMap.get("CustomerLoyaltyAgStl")));
		sendTxnMap.put("CustomerCRPAgStl",new Double(""+txnDataMap.get("CustomerCRPAgStl")));
		sendTxnMap.put("CustTOTDiscSPLC",new Double(""+txnDataMap.get("CustTOTDiscSPLC")));		
		sendTxnMap.put("RemMob",txnDataMap.get("RemMob"));
		sendTxnMap.put("BankName",txnDataMap.get("BankName"));
		sendTxnMap.put("BranchName",txnDataMap.get("BranchName"));
		sendTxnMap.put("BRBCode",txnDataMap.get("BRBCode"));
		sendTxnMap.put("PickupCenter",txnDataMap.get("PickupCenter"));
		// sendTxnMap.put("Remarks1",txnDataMap.get("RcvAgntCode"));
		sendTxnMap.put("Remarks1",txnDataMap.get("PaymentRefNo")+" & Send");
		// sendTxnMap.put("Remarks2",txnDataMap.get("RcvAgntCode"));
		sendTxnMap.put("Remarks2",txnDataMap.get("PaymentRefNo"));
		Logger.log("\n\n 5042 sendTransactionApi  rgtn: "+ rgtn  , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
		
		SimpleDateFormat formatter1= new SimpleDateFormat("MM/dd/yyyy");
		Date date1 = new Date(System.currentTimeMillis());
		String remarkDate = formatter1.format(date1);
			
		//sendTxnMap.put("Remarks3",""+remarkDate);
		sendTxnMap.put("Remarks3",""+txnDataMap.get("Remarks3"));
		sendTxnMap.put("Remarks4",0);
		sendTxnMap.put("Remarks5",0);
		sendTxnMap.put("Remarks6",0);
		sendTxnMap.put("Remarks7",""+txnDataMap.get("Remarks7"));// change_02
		sendTxnMap.put("Remarks8",""+txnDataMap.get("Remarks8"));//change_02
		
		//if("Sub Agent".equals(""+txnDataMap.get("agencyType"))){
			
		sendTxnMap.put("SDSupAgentID",new Integer(""+txnDataMap.get("SDSupAgentID"))); 
		sendTxnMap.put("SDSupAgComSetCur","USD");
		sendTxnMap.put("SDSupAgComShrSPBC",new Double(""+txnDataMap.get("SDSupAgComShrSPBC")));
		sendTxnMap.put("SDSupAgComShrSPLC",new Double(""+txnDataMap.get("SDSupAgComShrSPLC")));
		sendTxnMap.put("SDSupAgComShrSSACSC",new Double(""+txnDataMap.get("SDSupAgComShrSSACSC")));
		sendTxnMap.put("SDSupAgComShrVATSPBC",new Double(""+txnDataMap.get("SDSupAgComShrVATSPBC")));
		sendTxnMap.put("SDSupAgComShrVATSPLC",new Double(""+txnDataMap.get("SDSupAgComShrVATSPLC")));
		sendTxnMap.put("SDSupAgComShrVATSSACSC",new Double(""+txnDataMap.get("SDSupAgComShrVATSSACSC")));
		sendTxnMap.put("NetSrvChrgSPBC",new Double(""+txnDataMap.get("NetSrvChrgSPBC")));
		sendTxnMap.put("NetSrvChrgSPLC",new Double(""+txnDataMap.get("NetSrvChrgSPLC")));
		sendTxnMap.put("FXAmountBPC",new Double(""+txnDataMap.get("FXAmountBPC")));
		sendTxnMap.put("SDSuperChargeBC",new Double(""+txnDataMap.get("SDSuperChargeBC")));
		sendTxnMap.put("NetSrvChrgNoVSPBC",new Double(""+txnDataMap.get("NetSrvChrgNoVSPBC")));
		sendTxnMap.put("NetSrvChrgNoVSPLC",new Double(""+txnDataMap.get("NetSrvChrgNoVSPLC")));
		sendTxnMap.put("NetSrvChrgVATSPBC",new Double(""+txnDataMap.get("NetSrvChrgVATSPBC")));
		sendTxnMap.put("NetSrvChrgVATSPLC",new Double(""+txnDataMap.get("NetSrvChrgVATSPLC")));
		sendTxnMap.put("NetSrvChrgUSD",new Double(""+txnDataMap.get("NetSrvChrgUSD")));
		sendTxnMap.put("SSCVATAgStl",new Double(""+txnDataMap.get("SSCVATAgStl")));
		sendTxnMap.put("SSCVATBC",new Double(""+txnDataMap.get("SSCVATBC")));
		Logger.log("\n\n 5077 sendTransactionApi  rgtn: "+ rgtn  , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
		
		} catch (Throwable t) {
			Logger.log("\n 5071 Error while sendTxnMap ", "AutoDisbFileTransmissionDaemon.java", "sendTxnApiParse", t, Logger.CRITICAL, groupId);
		}
		
			SimpleDateFormat formatter= new SimpleDateFormat("dd-MM-yyyy");
			Date date = new Date(System.currentTimeMillis());
			String currDate = formatter.format(date);
			
			ArrayList<String> reqRespData = new ArrayList<>();
			reqRespData = new ArrayList<>();
			reqRespData.add(groupId);					// groupId-0
			reqRespData.add("-99");					// userId-1
			reqRespData.add(rgtn);					// RGTN-2
			reqRespData.add("");					// RRN-3
			reqRespData.add("");					// EVENT-4
			reqRespData.add("");					// recvNickName-5
			reqRespData.add("");					// AGENCYID-6
			
			
			String operation = "SendTransaction";
			
			gotResponse = postPBCData(sendTxnMap,reqRespData,operation);		
			Logger.log("\n\n 201 \n operation: "+ operation +" gotResponse:"+ gotResponse + "\n map : "+ sendTxnMap , "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", null, Logger.INFO);
			
			HashMap<String, String> parsedResponse = new HashMap<>();

			if (null != gotResponse && !"".equals(gotResponse)) {
				try {
					ArrayList<String> responseData = new ArrayList<>();
					responseData.add(gotResponse);
					parsedResponse = new  com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser().readJSONRequestData(responseData);
					
					//if( "101".equalsIgnoreCase(parsedResponse.get("StatusCode")) || "121".equalsIgnoreCase(parsedResponse.get("StatusCode")) )
					//{
						int resParse = updateReqData(groupId,rgtn,txnDataMap);
						Logger.log("resParse : " + resParse, "AutoDisbFileTransmissionDaemon.java", "sendTxnApiParse", null, Logger.INFO, groupId);
					//}

				} catch (Throwable t) {
					Logger.log("Error while parsing response", "AutoDisbFileTransmissionDaemon.java", "sendTxnApiParse", t, Logger.CRITICAL, groupId);
				}
			}

			Logger.log("parsedResponse : " + parsedResponse + " length :" + parsedResponse.size()+"\nsendTxnMap.size:"+sendTxnMap.size(), "AutoDisbFileTransmissionDaemon.java", "sendTxnApiParse", null, Logger.INFO, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("\n 4754 Error while parsing :", "AutoDisbFileTransmissionDaemon.java", "sendTxnApi", t, Logger.CRITICAL);
		}
		
		return gotResponse;
	}
	
	public int insertReqData(String groupId,String rgtn) {
		
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		
		//Logger.log("before query formation", "AutoDisbFileTransmissionDaemon.java","sendTxnsApi", null, Logger.INFO);		

		try {
			insQry.append(" INSERT INTO TransactionsAltDetails (	");
			insQry.append("			groupId,				");	//0
			insQry.append("			RGTN,					");	//1
			insQry.append("			createdBy,				");	//2
			insQry.append("			createdDate				");	//3
			insQry.append("			)	VALUES	(			");
			insQry.append("		      ?						");	//0groupId
			insQry.append("		      ,?					");	//1RGTN
			insQry.append("		      ,?					");	//2createdBy
			insQry.append("		      ,GETDATE()			");	//3 createdDate
			insQry.append("		      )						");	

			params.add(groupId); // groupId
			paramTypes.add(0);
			params.add(rgtn); // RGTN
			paramTypes.add(0);
			params.add("SYSTEM"); 
			paramTypes.add(0);		
			
			try {
				
				insertResult = repository.executeQuery(insQry, params, paramTypes, groupId);
				
				Logger.log("\n\n 186 insertReqData \n insQry :: " + insQry +"\n params :: "+ params +"\n groupId :: "+ groupId +"\n insertResult :: "+insertResult, "AutoDisbFileTransmissionDaemon.java","sendTxnsApi", null, Logger.INFO);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertReqData inner catch", "AutoDisbFileTransmissionDaemon.java","sendTxnsApi", t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertReqData outer catch", "AutoDisbFileTransmissionDaemon.java","sendTxnsApi", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}
	
	public String insertReqTransactionData(String groupId, String recvNickName, String sendUserId, String rgtn, String procPartner, String cashPickupPin, String recvAgencyBookingDtRate, String getSenderRiskLimit, String receiverRiskLimit, String senderRiskLimitReason, String receiverRiskLimitReason) {
		
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer insQry = new StringBuffer();
		int insertResult = -1;
		long newstr = 000;
		String randomStr="";
		
		try {
			
			String partnerDisbNo= EnvProperties.getPropertyValue("UNIQUE_PART_DISB_REQ_NO") == null ? "" : EnvProperties.getPropertyValue("UNIQUE_PART_DISB_REQ_NO");
			String partnerDisbId= EnvProperties.getPropertyValue("UNIQUE_PART_DISB_REQ_ID") == null ? "" : EnvProperties.getPropertyValue("UNIQUE_PART_DISB_REQ_ID");
			
			if("ALN".equals(groupId) && (cashPickupPin == null || "".equals(cashPickupPin) || "null".equals(cashPickupPin)) && procPartner.equals(partnerDisbId)) {
				SecureRandom random = new SecureRandom();
		       //long newstr = 1000000000L + random.nextLong(); 
			   //long newstr = 1000000000L + (random.nextLong() % 9000000000L);
				 newstr = 1000000000L + Math.abs(random.nextLong() % 9000000000L);	
				 cashPickupPin = partnerDisbNo.concat(Long.toString(newstr));
		        Logger.log("4906  newstr: " + newstr +"\n partnerDisbNo: "+ partnerDisbNo+"\n cashPickupPin: "+cashPickupPin+"\n partnerDisbId: "+partnerDisbId, 
		        		"AutoDisbFileTransmissionDaemon.java","sendTxnsApi", null, Logger.INFO,groupId);
			}
			
			
			insQry.append(" INSERT INTO TransactionsAltDetails (	");
			insQry.append("			groupId,				");	//0
			insQry.append("			RGTN,					");	//1
			insQry.append("			DisplayFirstName,		");	//2
			insQry.append("			DisplayMiddleName,		");	//3
			insQry.append("			DisplayLastName,		");	//4
			insQry.append("			DisplayLoginID,			");	//5
			insQry.append("			DisplayEmailID,			");	//6
			insQry.append("			createdBy,				");	//7
			insQry.append("			createdDate,			");	//8
			insQry.append("			recvNationality,		");	//9
			insQry.append("			recvBankId,				");	//10
			insQry.append("			recvBankBranchId,				");	//11
			insQry.append("			recvField2				");	//12
			
			
			if("ALN".equals(groupId) && !"".equals(cashPickupPin)) {
				insQry.append("			, partReqRefNo			"); // 13
			}
			
			insQry.append("			, recvAgencyBookingDtRate			");	// 14
			insQry.append("			, sendRiskLimitBlockedFor			");	// 15
			insQry.append("			, recvRiskLimitBlockedFor			");	// 16
			insQry.append("			, senderRiskLimitReason				");	// 17
			insQry.append("			, receiverRiskLimitReason			");	// 18
			insQry.append("			, panNo								");	// 19
			
			//
			insQry.append("			)						");
			insQry.append("			Select groupId, ? , DisplayFirstName, DisplayMiddleName, DisplayLastName, DisplayLoginId, DisplayEmailId, ?, GETDATE(), field1, bankId, bankBranchId,field2 ");	//0,1,2,3,4,5,6,7,8,9
			
			
			if("ALN".equals(groupId) && !"".equals(cashPickupPin)) {
				insQry.append("			,?						");
			}
			insQry.append(" , ? "); // recvAgencyBookingDtRate
			
			insQry.append("	,?	"); //sendRiskLimitBlockedFor 
			insQry.append("	,?	"); //recvRiskLimitBlockedFor
			insQry.append("	,?	"); //senderRiskLimitReason 
			insQry.append("	,?	"); //receiverRiskLimitReason 
			insQry.append("	, panNo	"); // panNo 

			insQry.append("			from Receiver where groupId = ? and nickName = ? and userid = ?    ");
			
			

			params.add(rgtn); // RGTN
			paramTypes.add(0);
			params.add("SYSTEM"); 
			paramTypes.add(0);			
			
			if("ALN".equals(groupId) && !"".equals(cashPickupPin)) {
				params.add(cashPickupPin); // cashPickupPin
				paramTypes.add(0);
			}
			
			params.add(recvAgencyBookingDtRate); // recvAgencyBookingDtRate
			paramTypes.add(0);
			params.add(getSenderRiskLimit); // sendRiskLimitBlockedFor			
			paramTypes.add(0);
			params.add(receiverRiskLimit); // recvRiskLimitBlockedFor			
			paramTypes.add(0);
			params.add(senderRiskLimitReason); // senderRiskLimitReason			
			paramTypes.add(0);
			params.add(receiverRiskLimitReason); // receiverRiskLimitReason			
			paramTypes.add(0);
			params.add(groupId); // groupId
			paramTypes.add(0);
			params.add(recvNickName); // groupId
			paramTypes.add(0);
			params.add(sendUserId); // groupId
			paramTypes.add(0);
			
			
			try {
				
				insertResult = repository.executeQuery(insQry, params, paramTypes, groupId);
				Logger.log("1020 insertReqTransactionData insertReqData \n insQry :: " + insQry +"\n params :: "+ params +"\n groupId :: "+ groupId +"\n insertResult :: "+insertResult, "AutoDisbFileTransmissionDaemon.java","sendTxnsApi", null, Logger.INFO);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in insertReqTransactionData inner catch", "AutoDisbFileTransmissionDaemon.java","sendTxnsApi", t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in insertReqTransactionData outer catch", "AutoDisbFileTransmissionDaemon.java","sendTxnsApi", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			insQry = null;
			params = null;
			paramTypes = null;
		}
		return cashPickupPin;
	}

		public boolean checkExistRgtn(String groupId,String rgtn) 
		{
			ArrayList<Object> params		= new ArrayList<Object>();
			ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
			StringBuffer selQry				= new StringBuffer();
			ArrayList agencyDtls			= new ArrayList();
			boolean flag=false;
			
			try
			{	
				selQry.append("	select  							");
				selQry.append("		a.rgtn                			");
				selQry.append("	from TransactionsAltDetails a         ");
				selQry.append("	where a.groupId= ?                     		");
				selQry.append("	and a.rgtn=	?	                   		");
				
				params.add(groupId); // sendGroupId
				paramTypes.add(0);
				params.add(rgtn); // rgtn
				paramTypes.add(0);

				try 
				{
					Logger.log(" checkExistRgtn : " + selQry + "\n params : " + params, "AutoDisbFileTransmissionDaemon.java", "sendTxnsApi", null, Logger.INFO);
					
					agencyDtls = repository.getRepositoryItems(selQry, params, paramTypes,groupId);	
					Logger.log(" agencyDtls : " + agencyDtls.size(), "AutoDisbFileTransmissionDaemon.java", "sendTxnsApi", null, Logger.INFO);
					
					if( agencyDtls.size() > 0 )
						flag = true;
					
				}
				catch (Throwable t) 
				{
					Logger.log("Exception in checkExistRgtn inner ", "AutoDisbFileTransmissionDaemon.java", "sendTxnsApi", t, Logger.CRITICAL);
				}
			}
			catch(Throwable t)
			{
				Logger.log("Exception in checkExistRgtn outer ", "AutoDisbFileTransmissionDaemon.java", "sendTxnsApi", t, Logger.CRITICAL);
			}
			finally
			{
				params 		= null;
				paramTypes 	= null;
				selQry 		= null;
			}
			return flag;
		}
		
	public int updateReqData(String groupId,String rgtn,HashMap<String,Object> txnDataMap) {
		
		ArrayList<Object> params = new ArrayList<>();
		ArrayList<Integer> paramTypes = new ArrayList<>();
		StringBuffer updQry = new StringBuffer();
		int insertResult = -1;
		
		//Logger.log("before query formation", "AutoDisbFileTransmissionDaemon.java","sendTxnsApi", null, Logger.INFO);		

		try {
				updQry.append(" UPDATE	TransactionsAltDetails  SET 			");
				updQry.append("		alfaNowMarginBC			= ?,	            ");
				updQry.append("		safetyMarginBC			= ?,	            ");
				updQry.append("		volatilityMarginBC		= ?,		        ");
				updQry.append("		agentMarginBC			= ?,	            ");
				updQry.append("		totalMarginBC			= ?,	            ");
				updQry.append("		updatedBy				= ?,		        ");
				updQry.append("		updatedDate			= GETDATE(),			");
				updQry.append("		BackChrgUSD			= ?						");
				updQry.append("     WHERE  groupId = ?                         	");
				updQry.append("     and  rgtn = ?                         		");

				params.add((""+txnDataMap.get("alfaNowMarginAfterConv"))); 
				paramTypes.add(0); 
				
				params.add((""+txnDataMap.get("safetyMarginAfterConv")));  
				paramTypes.add(0);
				
				params.add((""+txnDataMap.get("volatilityMarginAfterConv"))); 
				paramTypes.add(0);
				
				params.add((""+txnDataMap.get("agentMarginAfterConv"))); 
				paramTypes.add(0);
				
				params.add((""+txnDataMap.get("totalMarginBC"))); 
				paramTypes.add(0);
				
				params.add("SYSTEM"); 
				paramTypes.add(0);	
				
				params.add((""+txnDataMap.get("BackChrgUSD"))); 
				paramTypes.add(0);
				
				params.add(groupId); // groupId
				paramTypes.add(0);
				params.add(rgtn); // RGTN
				paramTypes.add(0);
							
			try {
				
				insertResult = repository.executeQuery(updQry, params, paramTypes, groupId);
				
				Logger.log("\n\n 186 updateReqData \n updQry :: " + updQry +"\n params :: "+ params +"\n insertResult :: "+insertResult, "AutoDisbFileTransmissionDaemon.java","sendTxnsApi", null, Logger.INFO);
			} catch (Throwable t) {
				insertResult = -1;
				Logger.log("Error in updateReqData inner catch", "AutoDisbFileTransmissionDaemon.java","sendTxnsApi", t, Logger.CRITICAL, groupId);
			}
		} catch (Throwable t) {
			Logger.log("Error in updateReqData outer catch", "AutoDisbFileTransmissionDaemon.java","sendTxnsApi", t, Logger.CRITICAL, groupId);
			insertResult = -1;
		} finally {
			updQry = null;
			params = null;
			paramTypes = null;
		}
		return insertResult;
	}
	
	/////////////////////////////////// send txn api end //////////////////////////////
	
	public static void main(String[] args) {
		AutoDisbFileTransmissionDaemon daemon = new AutoDisbFileTransmissionDaemon();
		daemon.autoDisbTranmissionDaemon("ALN");
	}

	public void processDaemon() {
		String daemon = "0";

		SimpleDateFormat bartDateFormat = new SimpleDateFormat("EEEE-MMMM-dd-yyyy HH:mm:ss");
		java.util.Date currdt = new java.util.Date();

		String datetime = bartDateFormat.format(currdt);
	}
	
	public LinkedHashMap<String,String> callCancelTxnApi(ArrayList rejRefData, String groupId,String rgtn)
	{
		String Status= "",StatusCode="";
		LinkedHashMap<String,String> respMapNew = new LinkedHashMap<String,String>();
		if(groupId.equalsIgnoreCase("ALN"))
		{
			// Logger.log("\n\n ************* AccountingApiIntegrationPBC Start **************** \n\n" , "AutoDisbFileTransmissionDaemon.java", "AccountingApiIntegrationPBC", null, Logger.INFO);
			try
			{
				SimpleDateFormat formatter= new SimpleDateFormat("MM/dd/yyyy");
				Date date = new Date(System.currentTimeMillis());
				String currDate = formatter.format(date);
				
				ArrayList agencyData = new ArrayList();
				String serviceProviderID = "", AGENCYID = "", CancelTypeSR = "", ComCancelYN = "", AGENCYTYPEID = "", BranchSubAgentID = "";
				try
				{
					agencyData  = getAgencyDataList(groupId, ""+rgtn);
					
					if(agencyData.size() > 0)
					{
						for(int y = 0; y < agencyData.size(); y++)
						{
							String [] temp			= (String [])agencyData.get(y);
							serviceProviderID		= temp[0] == null ? "" : temp[0];
							AGENCYID				= temp[1] == null ? "" : temp[1];
							CancelTypeSR			= temp[3] == null ? "" : temp[3];
							ComCancelYN				= temp[4] == null ? "" : temp[4];
							AGENCYTYPEID			= temp[5] == null ? "" : temp[5];
							BranchSubAgentID		= temp[6] == null ? "" : temp[6];
						}
					}
				}
				catch(Throwable t)
				{	
					Logger.log("Error in getAgencyDataList", "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", t, Logger.WARNING);
				}	
						HashMap<String,Object> txnDataMap = new HashMap<String,Object>();
						HashMap<String, String> sendApiTxnReq = new HashMap<String, String>();
				try {
						txnDataMap  = getTxnData( groupId,rgtn );
						
						if("203".equalsIgnoreCase((String)txnDataMap.get("txnstatusHis")))
							CancelTypeSR = "R";
						else
							CancelTypeSR = "S";
						
						String sendTxnReq = ((String)txnDataMap.get("sendTxnApiReq"));
						
						if ( !"".equals(sendTxnReq) ) {
						try {
							ArrayList<String> responseData = new ArrayList<>();
							responseData.add(sendTxnReq);
							sendApiTxnReq = new  com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser().readJSONRequestData(responseData);
							Logger.log(" length :" + sendApiTxnReq.size(), "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", null, Logger.INFO, groupId);
						} catch (Throwable t) {
							Logger.log("Error while parsing sendTxnReq", "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", t, Logger.CRITICAL, groupId);
						}
						}
					} 
					catch(Throwable t)
					{
						Logger.log("Error in getTxnData", "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", t, Logger.CRITICAL, groupId);
					}			
				
				String gotResponse = "",rrn="";
				rrn = ""+rejRefData.get(26);
				
				ArrayList<String> reqRespData = new ArrayList<>();
				reqRespData = new ArrayList<>();
				reqRespData.add(groupId);					// groupId-0
				reqRespData.add(""+rejRefData.get(25));	// userId-1
				reqRespData.add(""+rgtn);				// RGTN-2
				reqRespData.add(rrn);				// RRN-3
				reqRespData.add("");					// EVENT-4
				reqRespData.add("");					// recvNickName-5
				reqRespData.add(""+AGENCYID);					// AGENCYID-6
				
				String operation = "CancelTransaction";
				LinkedHashMap<String, Object> pbcRequestMap = new LinkedHashMap<>();
				try {

					Integer compCodeSP = 0, intAGENCYID = 0, intAGENCYTYPEID = 0, intBranchSubAgentID = 0;
					Double doubleFCAmount = 0.0, doubleNetSrvChrgSPLC = 0.0, doubleNetSrvChrgSPBC = 0.0, doubleNetSrvChrgNoVSPBC = 0.0, doubleNetSrvChrgUSD = 0.0, doubleNetSrvChrgNoVSPLC = 0.0;
					try {

						serviceProviderID = (serviceProviderID == null || serviceProviderID.toString().trim().isEmpty()) ? "0" : serviceProviderID.toString().trim();
						compCodeSP = Integer.parseInt(serviceProviderID);
						
						AGENCYID = (AGENCYID == null || AGENCYID.toString().trim().isEmpty()) ? "0" : AGENCYID.toString().trim();
						intAGENCYID = Integer.parseInt(AGENCYID);
						
						AGENCYTYPEID = (AGENCYTYPEID == null || AGENCYTYPEID.toString().trim().isEmpty()) ? "0" : AGENCYTYPEID.toString().trim();
						intAGENCYTYPEID = Integer.parseInt(AGENCYTYPEID);
						
						BranchSubAgentID = (BranchSubAgentID == null || BranchSubAgentID.toString().trim().isEmpty()) ? "0" : BranchSubAgentID.toString().trim();
						intBranchSubAgentID = Integer.parseInt(BranchSubAgentID);
						
						String FCAmountStr = (rejRefData.get(22) == null || rejRefData.get(22).toString().trim().isEmpty()) ? "0" : rejRefData.get(22).toString().trim();
						doubleFCAmount = Double.parseDouble(FCAmountStr);
						
						String NetSrvChrgSPLCStr = (sendApiTxnReq.get("NetSrvChrgSPLC") == null || sendApiTxnReq.get("NetSrvChrgSPLC").toString().trim().isEmpty()) ? "0" : sendApiTxnReq.get("NetSrvChrgSPLC").toString().trim();
						doubleNetSrvChrgSPLC = Double.parseDouble(NetSrvChrgSPLCStr);
						
						
						String NetSrvChrgSPBCStr = (sendApiTxnReq.get("NetSrvChrgSPBC") == null || sendApiTxnReq.get("NetSrvChrgSPBC").toString().trim().isEmpty()) ? "0" : sendApiTxnReq.get("NetSrvChrgSPBC").toString().trim();
						doubleNetSrvChrgSPBC = Double.parseDouble(NetSrvChrgSPBCStr); 
						
						String NetSrvChrgNoVSPBCStr = (sendApiTxnReq.get("NetSrvChrgNoVSPBC") == null || sendApiTxnReq.get("NetSrvChrgNoVSPBC").toString().trim().isEmpty()) ? "0" : sendApiTxnReq.get("NetSrvChrgNoVSPBC").toString().trim();
						doubleNetSrvChrgNoVSPBC = Double.parseDouble(NetSrvChrgNoVSPBCStr); 
						
						String NetSrvChrgUSDStr = (sendApiTxnReq.get("NetSrvChrgUSD") == null || sendApiTxnReq.get("NetSrvChrgUSD").toString().trim().isEmpty()) ? "0" : sendApiTxnReq.get("NetSrvChrgUSD").toString().trim();
						doubleNetSrvChrgUSD = Double.parseDouble(NetSrvChrgUSDStr); 
						
						String NetSrvChrgNoVSPLCStr = (sendApiTxnReq.get("NetSrvChrgNoVSPLC") == null || sendApiTxnReq.get("NetSrvChrgNoVSPLC").toString().trim().isEmpty()) ? "0" : sendApiTxnReq.get("NetSrvChrgNoVSPLC").toString().trim();
						doubleNetSrvChrgNoVSPLC = Double.parseDouble(NetSrvChrgNoVSPLCStr);

					} catch (Throwable t) {
						Logger.log("\n Error in CancelTransaction", "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", t, Logger.CRITICAL, groupId);
					}
				
				//pbcRequestMap.put("CompCodeSP", new Integer(""+serviceProviderID));
				//pbcRequestMap.put("AgentID", new Integer(""+AGENCYID));
				//pbcRequestMap.put("AgentType", new Integer(""+AGENCYTYPEID));
				//pbcRequestMap.put("BranchSubAgentID", new Integer(""+BranchSubAgentID));
					
				pbcRequestMap.put("CompCodeSP", compCodeSP);						// ID of the service provider mapped for the respective sending agent 
				pbcRequestMap.put("AgentID", intAGENCYID);							// AGENCYID
				pbcRequestMap.put("AgentType", intAGENCYTYPEID); 					// M	0 - Main agent 1 – Branch 2-Super Agent 3-Direct Agent 4-Sub Agent 5-Network Agent
				pbcRequestMap.put("BranchSubAgentID", intBranchSubAgentID);			// M	Unique ID of Branch/SubAgent(Pass 0 if NA) Branch Name
				pbcRequestMap.put("BranchCode", 0);									// Dummy NoDesc
				pbcRequestMap.put("SubAgentID", 0);									// Dummy NoDesc
				pbcRequestMap.put("ServiceCode", 203);            					// Dummy <PCB To Provide>
				pbcRequestMap.put("UserCode", 100);               					// Dummy <PCB To Provide>
				pbcRequestMap.put("PaymentRefNo", ""+rejRefData.get(8)+"C");    	// rrn IFR Transaction Reference Number
				pbcRequestMap.put("CancelRefNo", ""+rejRefData.get(8));   			// rrn IFR Transaction Reference Number
				pbcRequestMap.put("CancelType", ""+CancelTypeSR);					// S = Unpaid Cancellation (303 & 308, 204)	R=Paid Cancellation ()
				pbcRequestMap.put("ComCancelYN", ""+ComCancelYN);					// Y = With Charges	N = Without Charges
				pbcRequestMap.put("ComExpCancelYN", ""+ComCancelYN);				// Y = With Charges	N = Without Charges
				pbcRequestMap.put("FXShareCancelYN", "Y");          				// ‘Y’ By Default
				pbcRequestMap.put("BackChrgCancelYN", "Y");         				// ‘Y’ By Default
				pbcRequestMap.put("RcvBackChrgCancelYN", "Y");      				// ‘Y’ By Default
				pbcRequestMap.put("RebateCancelYN", "Y");           				// Reverse Entry for Rebate in case of paid cancellation by Default – To be discussed with PBC
				pbcRequestMap.put("RebateSndShCancelYN", "Y");      				// Reverse Entry for Rebate in case of paid cancellation by Default – To be discussed with PBC
				pbcRequestMap.put("TxnDate", ""+currDate);         					// currDate
				//pbcRequestMap.put("FCAmount", new Double(""+rejRefData.get(22)));			// Receive Amount
				pbcRequestMap.put("FCAmount", doubleFCAmount);						// Receive Amount
				//pbcRequestMap.put("FCAmount", 100);								// Receive Amount
				//pbcRequestMap.put("Remarks1", ""+rejRefData.get(13));				// To be discussed with PBC
				pbcRequestMap.put("Remarks1", doubleNetSrvChrgSPLC);				// To be discussed with PBC
				pbcRequestMap.put("Remarks2", "");          						// Optional
				pbcRequestMap.put("Remarks3", ""+currDate);        					// Optional
				pbcRequestMap.put("Remarks4", 0);               					// Optional
				pbcRequestMap.put("Remarks5", 0);               					// Optional
				//pbcRequestMap.put("Remarks6", txnDataMap.get("sendbranchName"));	// Optional //pass branch name
				pbcRequestMap.put("Remarks6", 0);           						// Optional //pass branch name
				pbcRequestMap.put("Remarks7", 0);         							// Optional
				
				/*
				 * pbcRequestMap.put("NetSrvChrgSPBC",new Double(""+sendApiTxnReq.get("NetSrvChrgSPBC")));
				 * pbcRequestMap.put("NetSrvChrgNoVSPBC",new Double(""+sendApiTxnReq.get("NetSrvChrgNoVSPBC")));
				 * pbcRequestMap.put("NetSrvChrgUSD",new Double(""+sendApiTxnReq.get("NetSrvChrgUSD")));
				 * pbcRequestMap.put("NetSrvChrgNoVSPLC",new Double(""+sendApiTxnReq.get("NetSrvChrgNoVSPLC")));
				 */
				
				pbcRequestMap.put("NetSrvChrgSPBC", doubleNetSrvChrgSPBC);
				pbcRequestMap.put("NetSrvChrgNoVSPBC", doubleNetSrvChrgNoVSPBC);
				pbcRequestMap.put("NetSrvChrgUSD", doubleNetSrvChrgUSD);
				pbcRequestMap.put("NetSrvChrgNoVSPLC", doubleNetSrvChrgNoVSPLC);
			} catch (Throwable t) {
				Logger.log("\n 5533 Error while parsing inside :"+StatusCode, "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", t, Logger.CRITICAL);
			}
				
				com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon adisb = new com.api.remitGuru.component.util.AutoDisbFileTransmissionDaemon();
				gotResponse = adisb.postPBCData(pbcRequestMap,reqRespData,operation);			
				Logger.log("\n\n 450 \n operation: "+ operation +" gotResponse:"+ gotResponse + "\n map : "+ pbcRequestMap , "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", null, Logger.INFO);
				
				try {
					 respMapNew = com.api.remitGuru.component.util.RGUtil.getPBCAlfaAccountingParseResponse(gotResponse,operation);
					 Logger.log("\n\n 450 \n respMapNew: "+ respMapNew  , "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", null, Logger.INFO);
					
					//JSONObject getJsonRequest=new JSONObject(gotResponse);
					//Status = ""+getJsonRequest.get("Status");
					//StatusCode =""+getJsonRequest.get("StatusCode"); //121 or 101 for success
					
				} catch (Throwable t) {
					Logger.log("\n 5129 Error while parsing inside :"+StatusCode, "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", t, Logger.CRITICAL);
				}
			}
			catch(Throwable t)
			{
				Logger.log("\n 5134 Error while parsing :"+respMapNew, "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", t, Logger.CRITICAL);
			}
			// Logger.log("\n\n ************* AccountingApiIntegrationPBC End **************** \n\n" , "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", null, Logger.INFO);
		}
		return respMapNew;
	}
	
	public ArrayList getAgencyDataList(String groupId,String rgtn)
	{
		ArrayList result   				= new ArrayList();
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		StringBuffer query 	= new StringBuffer();

		query.append(" SELECT																		");
		query.append("		a.lisServPrdId															");	//0
		query.append("		,a.AGENCYID																");	//1
		query.append("		,rtd.refundSource														");	//2
		query.append("		, case when rtd.refundSource = 'UNPAID_CANCEL' then 'S' else 'R' end	");	//3
		//query.append("		, case when rtd.refundSource = 'UNPAID_CANCEL' then 'Y' else 'N' end	");	//4
		query.append("		, case when rtd.refundChrgType = 'REFUND_WITH_CHARGES' then 'Y' else 'N' end	");	//4
		query.append("		, a.AGENCYTYPEID														");	//5
		query.append("		, case when a.AGENCYTYPEID = '4' then a.AGENCYID else '0' end			");	//6
		query.append(" FROM																			");
		query.append("		transactions t															");
		query.append("		LEFT JOIN RefundTransactionDetails rtd  ON t.rgtn = rtd.rgtn			");
		query.append("		, AGENCYMASTER a														");
		query.append(" WHERE																		");
		query.append(" 	a.groupId = ?																");
		query.append(" 	AND t.rgtn= ?																");
		query.append(" 	AND t.agencyId = a.AGENCYID													");
		
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);
		
		try
		{
			result = repository.getRepositoryItems(query, params, paramTypes, groupId);
		}
		catch(Throwable t)
		{
			Logger.log("Error in getActiveAgencyList", "AutoDisbFileTransmissionDaemon.java", "addCoverFund", t, Logger.CRITICAL);
		}
		finally
		{
			query = null;
			params          = null;
			paramTypes      = null;
		}
		return result;
	}	

	public HashMap<String,Object> getTxnData(String groupId,String rgtn)
	{	
		ArrayList<Object> params		= new ArrayList<Object>();
		ArrayList<Integer> paramTypes	= new ArrayList<Integer>();
		ArrayList recordData			= new ArrayList();
		StringBuffer query 				= new StringBuffer();
		String mandates					= "";
		DecimalFormat df = new DecimalFormat("0.###");
		HashMap<String,Object> txnMap = new HashMap<String,Object>();

		if ("SQL".equals(SQLRepository.getDatabaseType(groupId))) {
			
			query.append(" SELECT									");
			query.append(" 		a.rgtn,								");//0
			query.append(" 		a.sendGroupId,						"); 
			query.append(" 		a.sendUserId,						"); 
			query.append(" 		a.sendLoginId,						"); 
			query.append("		d.firstName,						");
			query.append("		d.middleName,						");//5
			query.append("		d.lastName, 						");
			query.append(" 		a.sendCountryCode,					"); 
			query.append(" 		a.sendCurrencyCode,					"); 
			query.append(" 		a.sendAmount, 						");
			query.append(" 		CONVERT(VARCHAR, a.bookingDate, 106) + '@' + CONVERT(VARCHAR(5), a.bookingDate, 114), ");//10
			query.append(" 		a.recvNickName,						"); 
			query.append(" 		a.recvFirstName,					");
			query.append(" 		a.recvMiddleName,					");
			query.append(" 		a.recvLastName, 					");
			query.append(" 		a.recvCountryCode,					");  //15
			query.append(" 		a.recvCurrencyCode,					"); 
			query.append(" 		a.recvAmount,						"); 
			query.append(" 		b.payAmount,						");//18
			query.append(" 		a.receiveModeCode,					"); 
			query.append(" 		a.recvAccHolderName,				");//20
			query.append(" 		a.recvAccNumber,					");
			query.append(" 		a.recvAccType,						");
			query.append(" 		a.recvMicr,							");
			query.append(" 		a.recvBankName,						");
			query.append(" 		a.recvBankBranch,					");//25
			query.append(" 		a.recvBankCity,						");
			query.append(" 		a.recvBankState,					");
			query.append(" 		a.recvIsSameBank,					");
			query.append(" 		a.recvNearestLogisticCity,			");
			query.append(" 		b.statusCode, 						");//30
			query.append(" 		e.description,	 					");
			query.append(" 		b.recordStatus,	 					");		
			query.append(" 		b.amtArrived,	 					");		
			query.append(" 		CONVERT(VARCHAR, b.amtArrivedDate, 106) + '@' + CONVERT(VARCHAR(5), b.amtArrivedDate, 114), "); //34
			query.append(" 		a.txnRefNo,							"); //35
			query.append(" 		a.programCode,						"); //36
			query.append(" 		a.purposeDesc,						"); //37
			query.append(" 		a.fircPurpose,						"); //38
			query.append(" 		payModeTypeAmount1+payModeTypeAmount2+payModeTypeAmount3+payModeTypeAmount4+payModeTypeAmount5+payModeTypeFee1+payModeTypeFee2+payModeTypeFee3+payModeTypeFee4+payModeTypeFee5 totalAmt	"); //39
			query.append(" 		, b.authorizedDate 	,				");//40
			query.append(" 		DATEDIFF(DAY,GETDATE(), a.expDeliveryDate) as datediff ,");//41
			query.append(" 		a.enteredAmount ,       ");//42
			query.append(" 		(select loginId from usermaster where a.agentId=userId),        ");//43
			query.append(" 		a.PROCESSINGPARTNER,			        ");//44
			query.append(" 		(SELECT lisServPrdId FROM AGENCYMASTER where agencyid=a.agencyId),			        ");//45
			query.append(" 		CONVERT(VARCHAR, a.bookingDate, 101) as TransactionDate,								");//46
			query.append(" 		d.mobile,																				");//47
			query.append(" 		(select settlementCurrency from agencymaster where agencyid=a.agencyId),			");//48
			query.append(" 		(select sendSareCurrencyCode from GroupTxnComissionDtls where  rgtn=a.rgtn),										");//49
			query.append(" 		(select top 1 currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId ),		");//50
			query.append(" 		(select top 1 liccurrency from LicenseServiceProviderMaster l , agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId ),			");//51
			query.append(" 		a.interimConversionRate,			");//52 // fx cost wtd avg rate
			query.append(" 		a.LIMITCONVERSIONRATE,				");//53 
			query.append(" 		a.totalspread,						");//54 
			query.append(" 		a.spreadflatPercFlag,				");//55 
			query.append(" 		a.groupTxnFee,						");//56
			query.append(" 		a.custTxnFee,						");//57 
			query.append(" 		a.recvMicr,							");//58 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId )),							");//59 SPBC (USD Rate)
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 liccurrency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId )),							");//60 SPLC (USD Rate)
			query.append(" 		a.feeTax,							");//61 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select settlementCurrency from agencymaster where agencyid=a.agencyId) ),							");// 62 SAPSC_usd_rate 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select sendSareCurrencyCode from GroupTxnComissionDtls where  rgtn=a.rgtn) ),							");// 63 SACSC_usd_rate 
			query.append(" 		a.agentId,							");// 64 agentId 
			query.append(" 		a.agencyId,							");// 65 agencyId 
			query.append(" 		a.branchId,							");// 66 branchId 
			query.append(" 		(select top 1 calSendShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn),							");// 67 calSendShareAmnt 
			query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCountryCode =(select l.countrycode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and m.agencyId=a.agencyId) and (select top 1 calSendShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn) between rangeFrom and rangeTo and groupId=a.sendGroupId ) as VATRate, 		");// 68 calSendShareAmnt 
			query.append(" 		a.txnSpread2 as AgentMargin, 		");// 69
			query.append(" 		a.backendChargesOn, 			 		");// 70
			query.append(" 		a.backendChargesCalculated,			 	");// 71
			query.append(" 		a.conversionRate,		 			 	");// 72 Customer Rate
			query.append(" 		(select y.agencytypename from agencymaster z,agencyType y where z.AGENCYTYPEID=y.agencytypeid and z.agencyid=a.agencyId) as agencyType,		 			 	");// 73
			query.append(" 		(select parentAgencyShare from GroupTxnComissionDtls where RGTN=a.rgtn) as SDSupAgComShrSPBC,																	");// 74
			query.append(" 		(SELECT lisServPrdId FROM AGENCYMASTER where cast(agencyid as varchar)=a.PROCESSINGPARTNER),			        ");//75
			//query.append(" 		(select top 1 providerCode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(agencyid as varchar)=a.PROCESSINGPARTNER) ,			        ");//75
			query.append(" 		(select recvSareCurrencyCode from GroupTxnComissionDtls where  rgtn=a.rgtn),							        ");//76
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (a.recvCurrencyCode) ),							");// 77 RAPSC_usd_rate 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select recvsarecurrencycode from GroupTxnComissionDtls where  rgtn=a.rgtn) ),							");// 78 RACSC_usd_rate 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 liccurrency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=a.PROCESSINGPARTNER )),							");//79 RSPBC (USD Rate)
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 currency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=a.PROCESSINGPARTNER )),							");//80 RSPLC (USD Rate)
			query.append(" 		(select top 1 liccurrency from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=a.PROCESSINGPARTNER ),		");//81
			query.append(" 		(select top 1 currency from LicenseServiceProviderMaster l , agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=a.PROCESSINGPARTNER ),			");//82
			query.append(" 		(case when (select top 1 FUNDING_TYPE from agencymaster where cast(agencyid as varchar)=a.PROCESSINGPARTNER )='RATE_AGENT' then (select top 1 currencyRate from GroupInterimRate where processingPartner=a.PROCESSINGPARTNER and currencycode=a.recvCurrencyCode) else ( select weightedAvgRate_RecvCur from groupbankdealbalance where cast(agencyid as varchar)=a.PROCESSINGPARTNER and sellingCurrencyCode=a.recvCurrencyCode ) end ) as fxRateRecvAgent,			");//83
			query.append(" 		a.groupTxnSpread,			");//84
			query.append(" 		a.rgTxnSpread,			");//85
			query.append(" 		(select top 1 calRecvShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn),							");// 86 calRecvShareAmnt 
			query.append(" 		(select top 1 feeTax from GroupFeeTaxBreakUp where sendCountryCode =(select l.countrycode from LicenseServiceProviderMaster l, agencymaster m where l.LisServPrdId=m.lisServPrdId and cast(m.agencyid as varchar)=a.PROCESSINGPARTNER ) and (select top 1 calRecvShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn) between rangeFrom and rangeTo and groupId=a.sendGroupId ) as recvVATRate, 		");// 87 calRecvShareAmnt
			query.append(" 		(select calculatedRebateAmnt from GroupTxnRebateDtls where rgtn= a.rgtn) as grossRebate, 		");// 88 calculatedRebateAmnt
			query.append(" 		(select calculatedSendShareValue from GroupTxnRebateDtls where rgtn= a.rgtn) as calculatedSendShareValue, 		");// 89 calculatedSendShareValue
			query.append(" 		(select top 1 calRecvParentAgntShareAmnt from GroupTxnComissionDtls where RGTN=a.rgtn),							");// 90 calRecvParentAgntShareAmnt 
			query.append(" 		(select settlementCurrency from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=a.PROCESSINGPARTNER) and j.agencytypename='Super Agent'),							");// 91 superAgentSettlementCurrency 
			query.append(" 		( select usd_recvcurr_transfer_rate from TreasuraryRateMaster where recvCurrencycode  in (select top 1 settlementCurrency from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=a.PROCESSINGPARTNER) and j.agencytypename='Super Agent') ),							");//92 superAgentSettlementCurrencyRate (USD Rate)
			query.append(" 		( select calculatedRebateAmnt from GroupTxnRebateDtls where RGTN=a.rgtn ) as GrossRebateInUSD,		");// 93
			query.append(" 		a.branchId,		");// 94
			//query.append(" 		'0',				");// 94
			query.append(" 		a.txnSpread1 as alfaNowMargin,			");// 95
			query.append(" 		(select agencyId from agencymaster h,agencytype j where j.agencytypeid=h.AGENCYTYPEID and agencyid=(select PARENTAGENCYID from agencymaster where cast(agencyid as varchar)=a.PROCESSINGPARTNER) and j.agencytypename='Super Agent'),							");// 96 superAgentSettlementCurrency 
			query.append(" 		(select branchName from branchMaster where branchId=a.branchId ),						");// 97  
			query.append(" 		( select top 1 statusCode  from TransactionStatusDetailsHistory where statusCode='203' and rgtn=a.rgtn ) as txnStatus, ");// 98  
			//query.append(" 		(select top 1 apirequest from PBCReqRespDtls p where p.rgtn=a.rgtn and p.status='S' and p.operation='SendTransaction' order by createddate desc)			");	//99
			query.append(" 		(select top 1 apirequest from PBCReqRespDtls p where p.rgtn=a.rgtn and p.operation='SendTransaction' order by createddate desc)			");	//99
			query.append(" FROM 									");
			
			query.append(" 		Transactions a, 					");
			query.append(" 		TransactionStatusDetails b, 		");
			query.append(" 		Sender d,							");
			query.append(" 		Status e							");
			
			query.append(" WHERE 									");
			query.append(" 		a.rgtn = b.rgtn 					");
			query.append(" AND	a.sendGroupId = d.groupId			");
		
			query.append(" AND	a.sendUserId = d.userId				");
			query.append(" AND	a.sendLoginId  = d.loginId			");
			query.append(" AND	b.statusCode = e.statusCode			");
			query.append(" AND	b.recordStatus  = 'A'				");
			query.append(" AND	a.sendGroupId	= ?					"); 
			query.append(" AND a.PROCESSINGPARTNER is not null		");
			query.append(" AND	a.rgtn  =	?					");
			query.append(" AND	a.sendRoleId IN						");
			query.append("		(SELECT roleId FROM role_mst		");
			query.append("		WHERE roleType in ('SEND','CORP') )			");  
			query.append(" ORDER BY a.bookingDate asc, a.rgtn, b.recordStatus");
		   
			
			
		} else  { // for oracle
			//qry.append("select listagg(mandateCode, ',') within group (order by orderPriority) as mandateType from GroupCountryMandate WHERE groupId = ? AND isActive = 'Y'");
		}

		
		params.add(groupId);
		paramTypes.add(0);
		params.add(rgtn);
		paramTypes.add(0);

		try
		{
			recordData = repository.getRepositoryItems(query, params, paramTypes, groupId);

			if(recordData != null && recordData.size() > 0)
			{
				RGUtil.decryptRowData(recordData, 4,5,6, 12, 13, 14, 20, 21,47);
				
				String [] temp = (String[])recordData.get(0);
				
				txnMap = new HashMap<String,Object>();
				
				double SPBC_usd_Rate = Double.parseDouble(temp[59]==null?"0":temp[59]);
				double SPLC_usd_rate = Double.parseDouble(temp[60]==null?"0":temp[60]);
				double SAPSC_usd_rate = Double.parseDouble(temp[62]==null?"0":temp[62]);
				double SACSC_usd_rate = Double.parseDouble(temp[63]==null?"0":temp[63]);
				
				double grossRebate 		= Double.parseDouble(temp[88]==null?"0":temp[88]);
				double calculatedSendShareValue = Double.parseDouble(temp[89]==null?"0":temp[89]);
				
				double VATRate		= Double.parseDouble(temp[68]==null?"0":temp[68]);
				double AgentMargin		= Double.parseDouble(temp[69]==null?"0":temp[69]);
				double CustomerRate		= Double.parseDouble(temp[72]==null?"0":temp[72]);
				String agencyType		= temp[73]==null?"":temp[73];
				double SDSupAgComShrSPBC= Double.parseDouble(temp[74]==null?"0":temp[74]);
				double USDeqvSendCurrency =  Double.parseDouble(temp[53]==null?"0":temp[53]);
				double fxCostWtdAvgRate =  Double.parseDouble(temp[52]==null?"0":temp[52]);
				
				double fxRateRecvAgent	= Double.parseDouble(temp[83]==null?"0":temp[83]);
				double safetyMargin		= Double.parseDouble(temp[84]==null?"0":temp[84]);
				double volatilityMargin = Double.parseDouble(temp[85]==null?"0":temp[85]);
				double alfaNowMargin	= Double.parseDouble(temp[95]==null?"0":temp[95]);
				
				double SPCompanyBCLCRate=0.0;
				SPCompanyBCLCRate = SPBC_usd_Rate * SPLC_usd_rate;
				
				
				
				//txnMap.put("FCAmount",temp[9]==null?"":temp[9]);
				double FCAmount = Double.parseDouble(temp[17]==null?"":temp[17]);
				txnMap.put("FCAmount",""+df.format(FCAmount));
				txnMap.put("sendTxnApiReq",""+(temp[99]==null?"0":temp[99]));
				
				txnMap.put("RemMob",temp[47]==null?"":temp[47]);
				txnMap.put("BankName",temp[24]==null?"":temp[24]);
				txnMap.put("BranchName",temp[25]==null?"":temp[25]);
				txnMap.put("SAPSC",temp[48]==null?"":temp[48]);
				txnMap.put("SACSC",temp[49]==null?"":temp[49]);
				txnMap.put("SDSupAgentID",temp[96]==null?"0":temp[96]);
				txnMap.put("sendbranchName",temp[97]==null?"":temp[97]);
				txnMap.put("txnstatusHis",temp[98]==null?"":temp[98]);
				String SPBC = temp[50]==null?"":temp[50];
				txnMap.put("SPBC",SPBC);
				
				String SPLC = temp[51]==null?"":temp[51];
				txnMap.put("SPLC",SPLC);
				
				txnMap.put("SPCompanyBCLCRate",df.format(SPCompanyBCLCRate));
				
				double BAmtSPBC = Double.parseDouble(temp[17]==null?"0":temp[17])/fxCostWtdAvgRate;
				BAmtSPBC = BAmtSPBC * SPBC_usd_Rate;
				txnMap.put("BAmtSPBC",""+df.format(BAmtSPBC));
				
				double BCAmount=0.0,USDeqvCustomerRate=0.0;
				
				if("F".equalsIgnoreCase(temp[55]))
					USDeqvCustomerRate = ( fxCostWtdAvgRate - Double.parseDouble(temp[54]==null?"0":temp[54]) );
				else
					USDeqvCustomerRate = ( fxCostWtdAvgRate - ( fxCostWtdAvgRate * Double.parseDouble(temp[54]==null?"0":temp[54]) ) );
				
				BCAmount =  Double.parseDouble(temp[17]==null?"0":temp[17])/USDeqvCustomerRate;
				BCAmount = BCAmount * SPBC_usd_Rate;
				txnMap.put("BCAmount",""+df.format(BCAmount)); 
				
				double AgStlAmount=0.0;
					AgStlAmount = ( Double.parseDouble(temp[17]==null?"0":temp[17])/USDeqvCustomerRate)/USDeqvSendCurrency ; //FCAmount /USD eqv Customer Rate/USD eqv Send Currency
					String SAPC_settlementCurrency = temp[48]==null?"":temp[48];
					
					// txnMap.put("AgStlAmount", SAPC_settlementCurrency +" "+AgStlAmount);
					txnMap.put("AgStlAmount", AgStlAmount);
					
					Logger.log("\n 492txnData size :"+(temp[17])+"\n USDeqvCustomerRate:"+USDeqvCustomerRate+"\n fxCostWtdAvgRate:"+fxCostWtdAvgRate + " AgStlAmount: " + AgStlAmount, "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", null, Logger.INFO,groupId);
					
				double FXIssMSafMBC=0.0;	
					FXIssMSafMBC =   ( Double.parseDouble(temp[17]==null?"0":temp[17]) / USDeqvCustomerRate ) - ( Double.parseDouble(temp[17]==null?"0":temp[17]) / fxCostWtdAvgRate );   //(FCAmount / Customer rate) - (FCAmount / Cost rate)
				
				FXIssMSafMBC = FXIssMSafMBC * SPBC_usd_Rate;
				txnMap.put("FXIssMSafMBC",""+df.format(FXIssMSafMBC));
				
				double SendChargeAgStl=0.0;
						SendChargeAgStl = Double.parseDouble(temp[56]==null?"0":temp[56]) + Double.parseDouble(temp[57]==null?"0":temp[57]);
						
				txnMap.put("SendChargeAgStl",""+df.format(SendChargeAgStl));
				
				double SendChargeBC=0.0, d_SendChargeBC=0.0;
						// SendChargeBC = SendChargeAgStl * USDeqvSendCurrency;
						SendChargeBC = SendChargeAgStl * SPBC_usd_Rate;	//newExcel Service Charge in USD *  SPBC rate
						
				txnMap.put("SendChargeBC",""+df.format(SendChargeBC));
				
				double SendChargeLC=0.0;
				if(SPLC_usd_rate>0)
						SendChargeLC = SendChargeBC / SPLC_usd_rate;  //Service Charge in USD / Service Provider LC rate (Fetch from Treasury API)
				
				txnMap.put("SendChargeLC",""+df.format(SendChargeLC));
				
				txnMap.put("TCAmtUSD",""+df.format(SendChargeBC));
				
				double ChargeVATAgStl=0.0;
				if(SAPSC_usd_rate>0)
						ChargeVATAgStl = Double.parseDouble(temp[61]==null?"0":temp[61]) * SAPSC_usd_rate ; 
						
				txnMap.put("ChargeVATAgStl",""+df.format(ChargeVATAgStl));
				
				double ChargeVATBC=0.0, d_ChargeVATBC = 0.0;
						// ChargeVATBC = ChargeVATAgStl * USDeqvSendCurrency;
						ChargeVATBC = ChargeVATAgStl * USDeqvSendCurrency * SPBC_usd_Rate;
						
				txnMap.put("ChargeVATBC",""+df.format(ChargeVATBC));
				
				double ChargeVATLC=0.0;
				
				if(SPLC_usd_rate>0)
						ChargeVATLC = ChargeVATBC / SPLC_usd_rate;  //ChargeVATBC / Get USD rate for the SPLC
				txnMap.put("ChargeVATLC",""+df.format(ChargeVATLC));
				
				double TCVATUSD = 0.0;
				 TCVATUSD = ChargeVATBC;
				txnMap.put("TCVATUSD",""+df.format(TCVATUSD)); 
				
				double AgentChargeLC=0.0;
				
				if(SPLC_usd_rate>0)
					 AgentChargeLC=Double.parseDouble(temp[67]==null?"0":temp[67])/SPLC_usd_rate ; //SACShareAmtUSD / Service Provider LC rate from Treasury API
				txnMap.put("AgentChargeLC",""+df.format(AgentChargeLC)); 
				
				double AgentChargeAgStl=0.0;
				if(SAPSC_usd_rate>0)
					AgentChargeAgStl = Double.parseDouble(temp[67]==null?"0":temp[67])/SAPSC_usd_rate;
				txnMap.put("AgentChargeAgStl",""+df.format(AgentChargeAgStl)); //Send Agent Share of Service charge in USD / send Agent Principal Settlement Ccy Rate
				
				double AgentChargeBC=0.0, d_AgentChargeBC = 0.0;
				 AgentChargeBC= Double.parseDouble(temp[67]==null?"0":temp[67]);
				 AgentChargeBC = AgentChargeBC * SPBC_usd_Rate;
				 
				txnMap.put("AgentChargeBC",""+df.format(AgentChargeBC)); 
				
				double SACShareAmtUSD=0.0;
				 SACShareAmtUSD= Double.parseDouble(temp[67]==null?"0":temp[67]);
				txnMap.put("SACShareAmtUSD",""+df.format(SACShareAmtUSD));
				
				double AgChargeVATLC=0.0;
				
				if(SPLC_usd_rate>0)
				AgChargeVATLC =  (Double.parseDouble(temp[67]==null?"0":temp[67]) * VATRate) / SPLC_usd_rate; //Need to Recheck
			
				txnMap.put("AgChargeVATLC",""+df.format(AgChargeVATLC)); 
				
				double AgChargeVATAgStl=0.0;
					AgChargeVATAgStl =  (Double.parseDouble(temp[67]==null?"0":temp[67]) * VATRate) / USDeqvSendCurrency; //Need to Recheck
				txnMap.put("AgChargeVATAgStl",""+df.format(AgChargeVATAgStl)); 
				
				double AgChargeVATBC=0.0;
				AgChargeVATBC =  (Double.parseDouble(temp[67]==null?"0":temp[67]) * VATRate); 
				AgChargeVATBC = AgChargeVATBC * SPBC_usd_Rate;
				
				txnMap.put("AgChargeVATBC",""+df.format(AgChargeVATBC)); 
				
				///////////////////////////////// fxMarginBc /////////////////////
				double sendAmtEquBasedOnFxCostWtdAvgRate=0.0;
				sendAmtEquBasedOnFxCostWtdAvgRate = FCAmount/fxCostWtdAvgRate;
				
				Logger.log("sendAmtEquBasedOnFxCostWtdAvgRate:"+sendAmtEquBasedOnFxCostWtdAvgRate, "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", null, Logger.INFO);
				
				double sendAmtEquBasedOnCustomerRate=0.0;
				//sendAmtEquBasedOnCustomerRate = FCAmount/CustomerRate;
				sendAmtEquBasedOnCustomerRate = FCAmount/USDeqvCustomerRate;
				
				Logger.log("sendAmtEquBasedOnCustomerRate:"+sendAmtEquBasedOnCustomerRate, "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", null, Logger.INFO);
				
				double diffAmtBetweenFxCostRateAndCustRate = 0.0;
					diffAmtBetweenFxCostRateAndCustRate = sendAmtEquBasedOnCustomerRate - sendAmtEquBasedOnFxCostWtdAvgRate;
					
				Logger.log("diffAmtBetweenFxCostRateAndCustRate:"+diffAmtBetweenFxCostRateAndCustRate, "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", null, Logger.INFO);
				
				double totalspread = Double.parseDouble(temp[54]==null?"0":temp[54]);
				double marginSendCurr = 0.0;
				marginSendCurr = diffAmtBetweenFxCostRateAndCustRate / totalspread;
					
				Logger.log("marginSendCurr:"+marginSendCurr+"\ntotalspread:"+totalspread, "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", null, Logger.INFO);
				
				double alfaNowMarginBC=0.0;
				alfaNowMarginBC = alfaNowMargin * marginSendCurr;

				double safetyMarginBC=0.0;
				safetyMarginBC = safetyMargin * marginSendCurr;

				double volatilityMarginBC=0.0;
				volatilityMarginBC = volatilityMargin * marginSendCurr;

				double agentMarginBC=0.0;
				agentMarginBC = AgentMargin * marginSendCurr;

				double totalMarginBC=0.0;
				totalMarginBC = totalspread * marginSendCurr;

				Logger.log("alfaNowMarginBC:"+alfaNowMarginBC+"\nsafetyMarginBC:"+safetyMarginBC+"\nvolatilityMarginBC:"+volatilityMarginBC+"\nagentMarginBC:"+agentMarginBC+"\ntotalMarginBC:"+totalMarginBC, "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", null, Logger.INFO);
				
				double FXAmountBC=0.0;
					FXAmountBC = alfaNowMarginBC + safetyMarginBC + volatilityMarginBC ;
			
				txnMap.put("FXAmountBC",""+df.format(FXAmountBC));
				
				////////////////////////////////////////////////////////////////
				
				double FXAmountAgStl=0.0;
				if(SAPSC_usd_rate>0)
					FXAmountAgStl = FXAmountBC/ SAPSC_usd_rate ;
				txnMap.put("FXAmountAgStl",""+df.format(FXAmountAgStl)); 
				
				double BackendChargeFC=0.0;			//need to check with govinda
				if("RECV".equalsIgnoreCase(temp[70]==null?"0":temp[70]))
				{
					BackendChargeFC = Double.parseDouble(temp[71]==null?"0":temp[71]) ;
				}
				else{
					BackendChargeFC = Double.parseDouble(temp[71]==null?"0":temp[71]) * Double.parseDouble(temp[72]==null?"0":temp[72]) ;
				}
			
				txnMap.put("BackendChargeFC",""+df.format(BackendChargeFC)); 
				
				double BackendChargeBC=0.0, d_BackendChargeBC = 0.0;
				// BackendChargeBC = BackendChargeFC / USDeqvCustomerRate ;
				BackendChargeBC = BackendChargeFC * SPBC_usd_Rate ;		//Backend Charge in USD *SPBC
				
				txnMap.put("BackendChargeBC",""+df.format(BackendChargeBC)); 
				
				double BackendChrgAgStl=0.0;
				BackendChrgAgStl  = BackendChargeBC/USDeqvSendCurrency ; //BackendChargeBC/USD eqv Send Currency
				txnMap.put("BackendChrgAgStl",""+df.format(BackendChrgAgStl)); 
				
				double BackChrgSPLC=0.0;
				
				if(SPLC_usd_rate>0)
					BackChrgSPLC  = BackendChargeBC/SPLC_usd_rate; 
				txnMap.put("BackChrgSPLC",""+df.format(BackChrgSPLC)); 
				
				double VATBackendChrgBC=0.0;
				VATBackendChrgBC = (BackendChargeBC * 5) / 100;
				txnMap.put("VATBackendChrgBC",""+df.format(VATBackendChrgBC)); 
				
				double VATBackendChrgAgStl=0.0;
				// VATBackendChrgAgStl  = VATBackendChrgBC/USDeqvSendCurrency ; //VATBackendChrgBC/USD eqv Send Currency
				
				VATBackendChrgAgStl = BackendChrgAgStl * VATRate;				//New file BackendChrgAgStl*VAT rate
				txnMap.put("VATBackendChrgAgStl",""+df.format(VATBackendChrgAgStl)); 
				
				double VATBackendChrgLC=0.0, d_VATBackendChrgLC = 0.0, d_BackendChrg = 0.0, d_SPLC = 0.0;				
				d_BackendChrg = Double.parseDouble(temp[71] == null ? "0" : temp[71]);
				d_SPLC = SPLC_usd_rate;
				d_BackendChrg = (d_BackendChrg * 5) / 100;
				if(d_SPLC > 0){
				VATBackendChrgLC = d_BackendChrg / d_SPLC;
				}
				txnMap.put("VATBackendChrgLC",""+df.format(VATBackendChrgLC)); 	//New sendXL Backend Charge in USD * 5% / SPLC
				
				double CustomerLoyaltyBC=0.0;
				txnMap.put("CustomerLoyaltyBC",""+df.format(CustomerLoyaltyBC)); 
				
				double CustomerCRPBC=0.0;
				txnMap.put("CustomerCRPBC",""+df.format(CustomerCRPBC)); 
				
				double CustomerLoyaltyAgStl=0.0;
				txnMap.put("CustomerLoyaltyAgStl",""+df.format(CustomerLoyaltyAgStl)); 
				
				double CustomerCRPAgStl=0.0;
				txnMap.put("CustomerCRPAgStl",""+df.format(CustomerCRPAgStl));
				
				double CustTOTDiscSPLC=0.0;
				txnMap.put("CustTOTDiscSPLC",""+df.format(CustTOTDiscSPLC));
				
				txnMap.put("BRBCode",temp[58]==null?"":temp[58]);
				
				//int AgentID = Integer.parseInt(temp[64]==null?"0":temp[64]);
				//txnMap.put("AgentID",temp[64]==null?"0":temp[64]);
				txnMap.put("AgentID",temp[65]==null?"0":temp[65]);
				txnMap.put("AgencyId",temp[65]==null?"":temp[65]);
				//txnMap.put("BranchCode",temp[66]==null?"":temp[66]);
				txnMap.put("BranchCode","101");
				txnMap.put("PaymentRefNo",temp[35]==null?"":temp[35]);
				txnMap.put("DestCountry",temp[15]==null?"":temp[15]);
				txnMap.put("DestCurr",temp[16]==null?"":temp[16]);
				txnMap.put("RcvAgntCode",temp[44]==null?"":temp[44]);
				
				SDSupAgComShrSPBC = SDSupAgComShrSPBC * SPBC_usd_Rate;
				txnMap.put("SDSupAgComShrSPBC",""+df.format(SDSupAgComShrSPBC)); //SDSuperChargeBC * SPBC rate
				
				double SDSupAgComShrSPLC=0.0;
				
				if(SPLC_usd_rate>0)
					SDSupAgComShrSPLC = SDSupAgComShrSPBC / SPLC_usd_rate ;
				txnMap.put("SDSupAgComShrSPLC",""+df.format(SDSupAgComShrSPLC));	//SDSuperChargeBC/ SPLC Rate from Treasury
				
				double SDSupAgComShrSSACSC=0.0;
				SDSupAgComShrSSACSC = SDSupAgComShrSPBC / USDeqvSendCurrency ;
				txnMap.put("SDSupAgComShrSSACSC",""+df.format(SDSupAgComShrSSACSC));
				
				double SDSupAgComShrVATSPBC=0.0;
				SDSupAgComShrVATSPBC = SDSupAgComShrSPBC * VATRate;
				txnMap.put("SDSupAgComShrVATSPBC",""+df.format(SDSupAgComShrVATSPBC));
				
				double SDSupAgComShrVATSPLC=0.0;
				if(SPLC_usd_rate>0)
					SDSupAgComShrVATSPLC = SDSupAgComShrVATSPBC / SPLC_usd_rate;
					
					SDSupAgComShrVATSPLC = SDSupAgComShrVATSPLC * VATRate;
				txnMap.put("SDSupAgComShrVATSPLC",""+df.format(SDSupAgComShrVATSPLC));
				
				double SDSupAgComShrVATSSACSC=0.0;
				SDSupAgComShrVATSSACSC = SDSupAgComShrVATSPBC / USDeqvSendCurrency;
				
				SDSupAgComShrVATSSACSC = SDSupAgComShrVATSSACSC * VATRate;
				txnMap.put("SDSupAgComShrVATSSACSC",""+df.format(SDSupAgComShrVATSSACSC));
				
				double NetSrvChrgSPBC=0.0;
				//(Total Service Charge - Send Agent Share of Service charge - Send Super Agent Share of Service charge) in SP CCY
				NetSrvChrgSPBC = SendChargeBC -  AgentChargeBC -SDSupAgComShrSPBC;
				
				NetSrvChrgSPBC = NetSrvChrgSPBC * SPBC_usd_Rate;
				txnMap.put("NetSrvChrgSPBC",""+df.format(NetSrvChrgSPBC));
				
				double NetSrvChrgSPLC=0.0;
				if(SPLC_usd_rate>0)
					NetSrvChrgSPLC = NetSrvChrgSPBC/SPLC_usd_rate;
				txnMap.put("NetSrvChrgSPLC",""+df.format(NetSrvChrgSPLC));
				
				double FXAmountBPC=0.0;
				txnMap.put("FXAmountBPC",""+df.format(FXAmountBPC));
				
				double SDSuperChargeBC=0.0;
				SDSuperChargeBC= SDSupAgComShrSPBC;
				txnMap.put("SDSuperChargeBC",""+df.format(SDSuperChargeBC));
				
				double NetSrvChrgNoVSPBC=0.0;
				NetSrvChrgNoVSPBC= NetSrvChrgSPBC /(1+VATRate);
				
				NetSrvChrgNoVSPBC = NetSrvChrgNoVSPBC * SPBC_usd_Rate;
				txnMap.put("NetSrvChrgNoVSPBC",""+df.format(NetSrvChrgNoVSPBC));
				
				double NetSrvChrgNoVSPLC=0.0;
				
				if(SPLC_usd_rate > 0 && SPLC_usd_rate > 0 ){
					NetSrvChrgNoVSPLC= NetSrvChrgNoVSPBC / (1+VATRate) ;
					NetSrvChrgNoVSPLC= NetSrvChrgNoVSPLC / SPLC_usd_rate ;
				}
				txnMap.put("NetSrvChrgNoVSPLC",""+df.format(NetSrvChrgNoVSPLC));
				
				double NetSrvChrgVATSPBC=0.0;
				NetSrvChrgVATSPBC= NetSrvChrgNoVSPBC * VATRate ;
				txnMap.put("NetSrvChrgVATSPBC",""+df.format(NetSrvChrgVATSPBC));
				
				double NetSrvChrgVATSPLC=0.0;
				
				if(SPLC_usd_rate>0)
					NetSrvChrgVATSPLC= NetSrvChrgVATSPBC * SPLC_usd_rate ;
					
					NetSrvChrgVATSPLC= NetSrvChrgVATSPLC * VATRate ;
					
				txnMap.put("NetSrvChrgVATSPLC",""+df.format(NetSrvChrgVATSPLC));
				
				double NetSrvChrgUSD=0.0;
				NetSrvChrgUSD = NetSrvChrgSPBC ;
				txnMap.put("NetSrvChrgUSD",""+df.format(NetSrvChrgUSD));
				
			}
		}
		catch(Throwable t)
		{
			Logger.log("Error in select", "AutoDisbFileTransmissionDaemon.java", "refundTransactionAction", t, Logger.CRITICAL, groupId);
			recordData = null;
		}
		finally
		{
			paramTypes = null;
			params     = null;
			paramTypes = null;
			recordData = null;
		}
		
		return txnMap;
	}	

}
