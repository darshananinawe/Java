package com.demo;


import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.lang3.StringUtils;

import com.api.remitGuru.component.util.RGUtil;

public class Demo {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		//System.out.println(retunMaskedValue("darshana@yopmial.com"));
		//System.out.println(retunMaskedValue("122"));
		try {
		SimpleDateFormat sdf5 = new SimpleDateFormat("yyyy-MM-dd");
		Date d2;
		
			d2 = sdf5.parse("2025-06-06 08:53:35.26");
			
			sdf5.applyPattern("yyMMdd");	
			String dueDate = sdf5.format(d2);
			
		//	System.out.println("dueDate :" +dueDate);
		} catch (ParseException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		
		
		 String dob = "23/05/1986" ;
		 DateFormat sdf  = new SimpleDateFormat("dd/MM/yyyy");
		 DateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
		 try {
			 Date date2 = sdf.parse(dob);
			
			  dob = sdf1.format(date2);
			// System.out.println("sdate :" +dob);(
			
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		 
		 String s = "" ;
		 int i = 1;
		 int j = 1;
		 int k = Integer.parseInt(""+s == null || s.equals("") ? "0" : s);
		 
		 //System.out.println("k :"+k);
		 
		 com.api.remitGuru.component.util.Base64Coder base64  = new com.api.remitGuru.component.util.Base64Coder();
		 
		String urlResponse = base64.decodeString("aHR0cHM6Ly9heGlzLnJlbWl0LmluL3JlbWl0bW9uZXkvdHJhbnNmZXIvc2VjdXJlL2dldFlvZGxlZVJlc1N0YXR1cy5qc3A/c3RhdHVzPTMxMDIzMDIwOjQxMDQwMzE2OjA6MDpWRVJJRklDQVRJT05fU1VDQ0VTUzpEYWdCYW5rOi0xOi0xOjE5NjU4OTY4Oi0xOi0xJkpTT05jYWxsQmFja1N0YXR1cz17Iml0ZW1JZCI6MzEwMjMwMjAsImJhbmtOYW1lIjoiRGFnQmFuayIsIml0ZW1BY2NvdW50SWQiOjQxMDQwMzE2LCJyZWFzb24iOiIwIiwic3RhdHVzIjoiVkVSSUZJQ0FUSU9OX1NVQ0NFU1MiLCJjb2RlIjoiMCIsInByb3ZpZGVyQWNjb3VudElkIjoxOTY1ODk2OH0=");
			
		//System.out.println("urlResponse: "+urlResponse);
		String myName = "ewrtyu sdfgg" ; 
		String firstName = "" , lastName = "" ;
		
		if(!"".equals(myName) && null != myName)
		{
			
			if(myName.contains(" "))
			{
				
				firstName =  myName.split(" ")[0];
				lastName  =  myName.split(" ")[1];
			}
		}
		//System.out.println("firstName : " +firstName+"lastName : "+lastName);
		
		String a = "darshana ninawe";
		
		//System.out.println(a.toUpperCase());
		
		ArrayList arr = new ArrayList();
		boolean isXSSCheckFlag = false;
		
		arr.add("sys");
		//arr.add("onblur");
		arr.add("kill");
		
		String[] ab = {"ab","cd","ef","on",};
		
		String channel= "ab";
		
		if((channel.indexOf(channel)) > -1)
			//System.out.println("yes ");
		//System.out.println(ab.length);
		if(ab != null && ab.length > 0)
		{
			for (int l = 0; l < ab.length; l++) 
			{
				//System.out.println(l+":"+ab[l]);
				
				if(l == ab.length-1)
					channel += ab[l];
				else
					channel += ab[l]+",";
			}
		}
		
		//System.out.println("channel : "+channel);
		
		LocalDateTime now = LocalDateTime.now(); 
		DateTimeFormatter format = DateTimeFormatter.ofPattern("YYYYMMddHHMMSS");//YYYYMMDDHHMMSS//  YYYYMMddHHMMSS
		String formattedTimeStamp = now.format(format); 
		
		//System.out.println(formattedTimeStamp);
		
		String value= "darsh$" ,displayName = "darsh$",txtboxName ="zip" ;
		if (!value.trim().equals(""))
		{
			//System.out.println("value :"+value);
			Map<String, String> map = new HashMap<String, String>();
			value = value.trim();
			String validStr = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ-0123456789";
			int strLen = value.length();		
			char charArray[] = value.toCharArray();
	
			for(int o=0;o<strLen;o++) {
				//System.out.println("strLen :"+strLen);
				if((validStr.indexOf(charArray[i]))== -1) {
					//System.out.println("validStr :"+validStr);
					map.put("context", displayName);
					map.put("char", "" + charArray[i]);
					//addErrorMessage(txtboxName, "constraint.SpecialCharacter.violated", map, value);
					//map = null;
				//	return false;
					
					//System.out.println("map :"+map);
				}
			}
			
			validStr = null;	
			map = null;
		}
		//System.out.println("map :"+value);
		
		String sendAmount = "450.12";
		
		//System.out.println("sendAmount : "+sendAmount.replace(".", ""));
		
		String rpId = "RPT20";
		
		//System.out.println(rpId.substring(3));
		
		SimpleDateFormat sdf1df		= null;
		String fileCreationDate="", inputTime="", outputTime="";
		sdf1df = new SimpleDateFormat("yyMMdd");//for date of file creation
		
		String date= "";

		 Date date2 = null;
		try {
			//date2 = sdf1df.parse(date);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		//Calendar calendar = Calendar.getInstance();
		
		//fileCreationDate = sdf1df.format(date2);
		//System.out.println("fileCreationDate :"+fileCreationDate);
		
		SimpleDateFormat sd = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat sd1 = new SimpleDateFormat("dd-MM-YYYY");
		Date dob1 = null ;
		
		String sdob = "1996-02-22";
		String mydob = "";
		
		if(null != sdob && !"".equals(sdob))
		{
			try {
				dob1 = sd.parse(sdob);
				 mydob = sd1.format(dob1);
			} catch (ParseException e) {
				e.printStackTrace();
				//Logger.log("Error while calling paseing dob", "API_Integrations.java", "iCoreDedupe_Integrations", e, Logger.CRITICAL, groupId);
			}
		}
		String mydate =sd1.format(new Date());
		//System.out.println("date :"+RGUtil.getFomattedDate("dd-MMM-yyyy", new Date()));
		//System.out.println("dob1 :"+dob1);
		//System.out.println("mydob :"+mydob);
		
		String accStatus = "A",accType = "N";
		//Format: 9:10 PM GMT, 02 Dec, 2021)E, MMM dd, yyyy HH:mm:ss z
		//System.out.println(""+RGUtil.getStringFomattedDate("yyyy-MM-dd hh:mm a","2021-08-04 21:05:24.890"));
		//System.out.println("date 2 GMT : "+RGUtil.getStringFomattedDate("HH:mm a 'GMT' dd MMM, yyyy","2021-11-15 13:01:15"));
		String startDate = "2022-02-08 10:27:28.030",lastSeenDate ="2022-02-08 11:47:00.010";
		//System.out.println("day diff : "+ Demo.calculateTimeDifference(startDate,lastSeenDate,  "yyyy-MM-dd hh:mm:ss.sss","IUK"));
		String shortName = "";
		String firstName1= "darshana",lastName1= "ninaweabryiur";
		
		String format1 = "dd-MMM-yyyy";
		
		SimpleDateFormat f = new SimpleDateFormat(format1);
		
		Date date1=null;
		
		try 
		{
			 date1= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse("2022-02-07 16:57:06.233");
		} 
		catch (ParseException e)
		{
			// TODO Auto-generated catch block
			//Logger.log("Error parsing date  " , "RGUtil.java","RGUtil", null, Logger.DEBUG);
		}
		
		String formattedDate = "";
		if(null == date1)
			formattedDate =  f.format(new Date());
		else
			formattedDate = f.format(date1);
		
		//System.out.println("formattedDate :"+formattedDate);
		
		
		int days = 0;
		String sExpiryDate = "2021-12-02";
		
		//System.out.println("1 :"+sExpiryDate);
		
		SimpleDateFormat sdformat = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat sdformat1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		
		Date expirtyDate = null ;
		
		if(null != sExpiryDate && !"".equals(sExpiryDate))
		{
			try 
			{
				expirtyDate = sdformat.parse(sExpiryDate);
				sExpiryDate = sdformat1.format(expirtyDate);
			} 
			catch (ParseException e) 
			{
				//Logger.log("Error while calling parsing dob", "API_Integrations.java", "iCoreCIF_Integrations", e, Logger.CRITICAL, groupId);
			}
		}
		
		
		//System.out.println("2 :"+sExpiryDate);
		try
		{
			days = getDateDiffInDays(sExpiryDate,new java.util.Date(),"IUK");
		}
		catch(Exception t)
		{
			t.printStackTrace();
		}
		String senderFirstName = "Dars";
		//System.out.println("senderfirstname :"+senderFirstName.length()+""+senderFirstName.substring(0,4));
		
		SimpleDateFormat sdFormat1 = new SimpleDateFormat("yyyy-MM-dd hh:mm a");
		SimpleDateFormat sdFormat2 = new SimpleDateFormat("dd/MM/yyyy,hh:mm");
		Date dateExp = null ;
		String expDate = "2022-03-10 08:45 PM";
		//System.out.println("expDate 1:"+expDate);
		if(null != expDate && !"".equals(expDate))
		{
			try 
			{
				dateExp = sdFormat1.parse(expDate);
				expDate = sdFormat2.format(dateExp);
			} 
			catch (ParseException e) 
			{
				e.printStackTrace();
				//Logger.log("Error while calling parsing dob", "API_Integrations.java", "iCoreCIF_Integrations", e, Logger.CRITICAL, groupId);
			}
		}
		
		ArrayList transactionDetails  = new ArrayList();
		String tp [] = {"a","b","c","d"};
		String tp1 [] = {"1","2","3","4"};
		transactionDetails.add(tp);
		transactionDetails.add(tp1);
		for (int x = 0; x < transactionDetails.size(); x++) {
			
			if(x != 0)
			{
			String [] temp	= (String [])transactionDetails.get(x);
			String [] temp2	= (String [])transactionDetails.get(x-1);
			
			//System.out.println("temp :"+temp[3]+"temp2 :"+temp2[3]);
			}
			//if((!((String)(transactionDetails.get(x)[4])) != ((String)(transactionDetails.get(x-1)[4]))) &&
					//(!((String)transactionDetails.get(x)[2] != (String)transactionDetails.get(x-1)[2])))
			{
				
			}
		}
		
			
		//System.out.println("expDate 2:"+expDate);
		//System.out.println("mydate :"+getStringFomattedDate("dd/MM/yyyy,hh:mm","2022-03-10 08:45 PM"));
		
		DecimalFormat df = new DecimalFormat("0.00");
		String convamt = df.format(Double.parseDouble("800.00"));
		String amt ="800.00";
		
		String jtnam = "RAM PAI & VEENA";
		String matchedName = "RAM PAI & VEENA";
		
		
		//if(((jtnam.toUpperCase()).indexOf(matchedName) > -1))
			//System.out.println("inside if");
		
		//System.out.println("curMatchPercent ="+NameMatch.getMaxPercentMatch((firstName + " " + lastName), (idFirstName + " " + idLastName).trim().replaceAll("//+", " ")));
		
		String userId = "7234567942";
		Long i1 = Long.valueOf("7234567942");
		
		//System.out.println(i1);
		
		DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -10);
        
       // System.out.println(cal.getTime());
        Date todate1 = cal.getTime();    
        String fromdate = dateFormat.format(todate1);
        
       // System.out.println("fromdate :"+fromdate);
        
        ArrayList<ArrayList<String[]>> treasuryData =new ArrayList<ArrayList<String[]>>();
        ArrayList iftFERData = new ArrayList();
        ArrayList neftFERData = new ArrayList();
        ArrayList impsFERData = new ArrayList();
        ArrayList iftFERNISTData = new ArrayList();
        ArrayList neftFERNISTData = new ArrayList();
        ArrayList impsFERNISTData = new ArrayList();
        String[] arr2 = {"a","b","c","d"};
        
        iftFERData.add(arr2);
        
		treasuryData.add(iftFERData);
		treasuryData.add(neftFERData);
		treasuryData.add(impsFERData);
		treasuryData.add(iftFERNISTData);
		treasuryData.add(neftFERNISTData);
		treasuryData.add(impsFERNISTData);
		
		ArrayList transactionDetails1  = new ArrayList();
		
		transactionDetails1 = (ArrayList<String[]>)treasuryData.get(0);
		
		//System.out.println(treasuryData.size());
		//System.out.println(transactionDetails1.size());
		
	
		
		java.text.DateFormat dateFormat10 = new java.text.SimpleDateFormat("dd-MM-yyyy hh:mm");
		java.util.Date date10 = new java.util.Date();
		String todaysDate = dateFormat10.format(date10);
		
		//System.out.println("todaysDate"+todaysDate);
		
		//System.out.println(getStringFomattedDate("dd-MM-yyyy", "2099-12-31 00:00:00.000","yyyy-MM-dd hh:mm:ss"));
		String kegg = "";
		String Res = todaysDate +"~"+kegg+"~"+kegg+"~"+kegg+"~";
		//System.out.println("Res :"+Res);
		//System.out.println("Res :"+Res.split("~",-1)[3]);
		
		
		System.out.println(getEncryptedPassword("Password@1","4324140387"));
		
		String baseRate ="1998.99"; int exchnageRateDecimals = 0;
		
		//System.out.println("baserate :"+formatRate("" +baseRate, exchnageRateDecimals, "IUK"));
		
		if(baseRate.substring(baseRate.indexOf('.')+1,baseRate.length()).length() > exchnageRateDecimals)
		{
			baseRate = baseRate.substring(0,baseRate.indexOf('.')+(exchnageRateDecimals+1));
		}
		
		
		
		//System.out.println("baserate 2 :"+baseRate);
		
		String amount = "14"; int totalFee = 4; double conversionRate = 12.9855;
		//System.out.println(Math.round((Double.parseDouble(amount) - totalFee) * Double.parseDouble("" +conversionRate))); 
		//System.out.println((Double.parseDouble(amount) - totalFee) * Double.parseDouble("" +conversionRate)); 
		String designation = "1",business = "2",profession = "3",industry = "6",pep = "3";
		String nextAction = "";
		// for canda to validate these fields
		if("".equals(designation))
		{
			System.out.println("in designation"+designation);
			nextAction = "Icore_Edit_Profile";
		}
		if("".equals(business))
		{
			System.out.println("in business"+business);
			nextAction = "Icore_Edit_Profile";
		}
		if("".equals(profession))
		{
			System.out.println("in profession"+profession);
			nextAction = "Icore_Edit_Profile";
		}
		if("".equals(industry))
		{
			//System.out.println("in industry"+industry);
			nextAction = "Icore_Edit_Profile";
		}
		if("".equals(pep))
		{
			//System.out.println(pep);
			nextAction = "Icore_Edit_Profile";
		}
		
		//System.out.println("nextAction :"+nextAction);
		
		BigDecimal transactionAmount =  new BigDecimal("10.90");
		BigDecimal totalFee1 =  new BigDecimal("1.0");
		BigDecimal finalSendAmt = new BigDecimal("0.0");
		BigDecimal netRecvAmount = new BigDecimal("0.0");
		
		
		BigDecimal actualRate  =  new BigDecimal("66.43");
		
		
		finalSendAmt = transactionAmount.subtract(totalFee1);
		
		netRecvAmount = finalSendAmt.multiply(actualRate);
		
		
		//System.out.println("netRecvAmount :"+netRecvAmount);
		
		String query1 = "CURRENT_Timestamp";
		
		String query = query1.toUpperCase().replaceAll("GETDATE", "dbo.GETDATE2").replaceAll("CURRENT_TIMESTAMP", "dbo.GETDATE2");
		
		//System.out.println("query :"+query);
		
		ArrayList resData1   = new ArrayList();
		resData1.add(query1);
		
		//resData1 = null;
		
		if(resData1 == null || resData1.size() >= 0)
		{
			System.out.println("resData1 :"+resData1.size());
		}
		else
		{
			System.out.println("resData1 2 :"+resData1.size());
		}
		
		Boolean txnFlag = true;
				
		//0.00	800.00	3	0
		double txnSumAmt = Double.parseDouble("10");
		double kycLimitAmt = Double.parseDouble("800.00");
		
		//txnSumAmt = txnSumAmt + Double.parseDouble("80.00");
		
		int noOfTxnCount = Integer.parseInt("3");
		int kycNoOfTxnCount = Integer.parseInt("3");
		
		//noOfTxnCount = noOfTxnCount + 1;
		
		//System.out.println("txnSumAmt :"+txnSumAmt+": noOfTxnCount :"+noOfTxnCount);
		
		if(txnSumAmt >= kycLimitAmt) 
		{
			txnFlag = false;
		}
		else if(noOfTxnCount >= kycNoOfTxnCount)
		{
			txnFlag = false;
		}
		
		//System.out.println("txnFlag :"+txnFlag);
		
		String kycStatus = "";
		if(txnFlag)
			kycStatus = "LIMITED_AMOUNT";
		else 
			kycStatus = "";
		
		//System.out.println("kycStatus :"+kycStatus);
		double conversionRate1				= 98.05;
		double netConversionRate			= 0.0;
		double totalSpread					= 0.051;
		
		BigDecimal netConversionRate_bd =  new BigDecimal("0");
		BigDecimal conversionRate_bd =  new BigDecimal("" + conversionRate1);
		BigDecimal totalSpread_bd =  new BigDecimal(""+ totalSpread);
		
		
		netConversionRate_bd	= conversionRate_bd.multiply(( new BigDecimal("1")).subtract( totalSpread_bd));
		
		//System.out.println("netConversionRate_bd :"+netConversionRate_bd);
		
		netConversionRate = Double.parseDouble("" +  netConversionRate_bd);
		
		//System.out.println("netConversionRate :"+netConversionRate);
		int daysDiff = calculateTimeDifference2("2023-05-03 05:20:00.000","2023-05-03 14:38:44.073",  "yyyy-MM-dd HH:mm:ss.SSS","ICA");
		
		String timeZoneFrom = "India Standard Time";
		String timeZone_tz = "US Eastern Standard Time";
		String payDate = "2023-04-27 23:52:21.550";
		
		System.out.println("days :"+RGUtil.getStringFomattedDate("yyyy-MM-dd hh:mm a", "2023-04-27 23:52:21.550","yyyy-MM-dd hh:mm:sss"));
		String mobileNo = "-";
		String mobileCountryCode = "",mobileNumber = "";
		if(mobileNo.indexOf("-") > -1)
		{
			System.out.println("lenght :"+mobileNo.length());
			if(mobileNo.length() > 1)
			{
			mobileCountryCode = mobileNo.split("-")[0];
			mobileNo = mobileNo.split("-")[1];
			}
		}
		
		int daysDiff1 = calculateTimeDifference("2023-03-17 10:04:33.610","2023-03-15 09:04:33.610",  "yyyy-MM-dd HH:mm:ss.SSS","IUK");
		
		System.out.println("daysDiff1 :"+daysDiff1);
		
		String beneName = "ULRICH DE", beneFirstName ="", beneLastName ="";
		
		if(beneName.indexOf(" ") > -1)
		{
			String temp1[] = beneName.split(" ",-1);
			System.out.println(temp1.length);
			
			if(temp1.length == 2)
			{
				beneFirstName = temp1[0];
				beneLastName  = temp1[1];
			}
			
			System.out.println("1 :"+beneFirstName+":"+beneLastName);
			
			if(temp1.length >= 3)
			{
				beneFirstName = temp1[0];
				beneLastName  = temp1[1] +" "+temp1[2];
			}
			
			//System.out.println("2 :"+beneFirstName+":"+beneLastName);
			String bookingDatetz = "20204-02-13 01:57:06.597";
			String bookingDatetz1 = "20204-02-13 23:57:00.0";
			//System.out.println(RGUtil.getStringFomattedDate("dd/MM/yyyy, HH:mm '" + "GMT" + "'", bookingDatetz,"yyyy-MM-dd HH:mm:sss"));
			//System.out.println(RGUtil.getStringFomattedDate("dd/MM/yyyy, HH:mm '" + "GMT" + "'", bookingDatetz1,"yyyy-MM-dd HH:mm:sss"));
			
			//amountPayable = (transactionAmount.subtract(benefit)).setScale(3, 1);
			
			String freezeCode= "C",freezeReasonCode = "WTR",freezeReasonCode2 = "",freezeReasonCode3 = "",freezeReasonCode4 = "",freezeReasonCode5 = "";
			
			if("C".equals(freezeCode) && (("WTR".equals(freezeReasonCode) || "WTR".equals(freezeReasonCode2) || "WTR".equals(freezeReasonCode3) || "WTR".equals(freezeReasonCode4) || "WTR".equals(freezeReasonCode5))))
			 { 
				//System.out.println("inside bloack");
			 }
		}
		String amt1 = "1000.87",amt2 = "1000.90" ;
		
		//int nonOpsHrslim  = Integer.parseInt(amt1 == null ? "0" : amt1);
		BigDecimal payAmount =  new BigDecimal(amt1);
		
		BigDecimal nonOpsHrslim1 =  new BigDecimal(amt2);
		
		//System.out.println("nonOpsHrslim :"+nonOpsHrslim);
		//System.out.println("nonOpsHrslim1 :"+nonOpsHrslim1+"\n result :"+nonOpsHrslim1.compareTo(payAmount));
		
		if(nonOpsHrslim1.compareTo(payAmount) > 0)
		{
			System.out.println("ok :");
		}
		
		DecimalFormat dformat = new DecimalFormat("0.00####");
		
		//System.out.println("KK:"+dformat.format(Double.parseDouble("0.01")));
		
		String activityFormTitle = "Fund Identification checker";
		
		//System.out.println("activityFormTitle :"+activityFormTitle.replaceAll("Checker", "").replaceAll("checker", ""));
		
		BigDecimal limitamount = new BigDecimal("1000.99");
		BigDecimal limitused = new BigDecimal("790.10");
		BigDecimal rate = limitused.divide(limitamount,2,0).multiply(new BigDecimal("100"));
	
		System.out.println("rate:"+rate);
		
		if(rate.doubleValue() >= 80)
		{
			System.out.println("in 80");
		}
		else
			System.out.println("else");
		
		String marketCommunication = "~~";
		
		String email ="N" ,sms = "N",call ="N" ,socialMedia = "N";
		
		if(marketCommunication.indexOf("EMAIL") > -1)
				email = "Y";
		
		if(marketCommunication.indexOf("SMS") > -1)
				sms = "Y";
		
		if(marketCommunication.indexOf("SOCIAL_MEDIA") > -1) 
				socialMedia = "Y";
		
		if(marketCommunication.indexOf("CALL") > -1 )
				call = "Y";
		
		String tmp = "174.099631";
		String finalRate = getRoundedNumber(tmp);
	
		//System.out.println("finalRate :"+finalRate);
		
		String fname = "", lastname = "mayur";
		//System.out.println(fname+" "+lastname);
		String KYCCompletionDateGMT = "2024-03-20 16:27:31 +05:30";
		
		//System.out.println("ConvTime :"+KYCCompletionDateGMT.replace(" +05:30", ""));
		String strgroupId = "IUS";

		String srNo = "1";
		srNo = RGUtil.padSpaceZero(srNo, 6, "0");
		
		//System.out.println("srNo :"+srNo);
		
		String currentDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
		
		String geoNo = "";
		if("IUK".equals(strgroupId))
			geoNo = "1";
		else if("ICA".equals(strgroupId))
			geoNo = "2";
		else if("IUS".equals(strgroupId))
			geoNo = "3";
		 
		String sDate =  getStringFomattedDate("yyyyMMdd", currentDateTime);
		//String neftUTR = "ICICN7"+sDate+"1"+geoNo+""+srNo;//22 Character
		
		
		String julianDate = String.format("%03d", java.time.LocalDate.now().getDayOfYear());
		String neftUTR = "IN7"+sDate.substring(2, 4)+julianDate+geoNo+"0"+srNo;
		//System.out.println("sDate :"+sDate+" sDate.substring(2, 4) :"+sDate.substring(2, 4)+" julianDate :"+julianDate);
		//System.out.println("neftUTR :"+neftUTR);
		
		String msgTemp = "{S|"+neftUTR+"|271120241700|PBAPI000000}";
		String[] msgArr = msgTemp.split("\\|");
		String uniqueRefNo = msgArr[1];
		String sgeoNo  = uniqueRefNo.substring(8,9);
		String groupId = "";
		
		if("2".equals(sgeoNo))
			groupId = "ICA";
		else if("1".equals(sgeoNo))
			groupId = "IUK";
		
		//System.out.println("groupId :"+groupId+"sgeoNo :"+sgeoNo);
		String timzeZone = "EDT";
		//System.out.println("my time :"+(new Date().getTimezoneOffset()));
		if(timzeZone.equals("EDT"))
		{
			//call method1
		}
		
		groupId = "ICA";
		
		if(!"IUK".equals(groupId) && !"ICA".equals(groupId))
		{
			//System.out.println("in if block");
		}
		else {}
			//System.out.println("in else block");
		
		String UniqueRefNo = "RPT111";
		String RptRefNo = "";
		
		if ((null == UniqueRefNo || "".equals(UniqueRefNo)) &&
			    (null == RptRefNo || "".equals(RptRefNo))) 
		{
			//System.out.println("Either UniqueRefNo or RptRefNo must be provided.");
		}
		
		int noOfTxn = 0;
		String recurringPaymentRefNo = "1234";

		int[] returnResult = new int[noOfTxn+1];
		for(int x=0; x < noOfTxn; x++)
		{
			returnResult[x] = 234;
		}	
		
		//returnResult[1] = Integer.parseInt(recurringPaymentRefNo);
		
		//System.out.println("returnResult :"+returnResult.length);
		
		/*Calendar calT1 = Calendar.getInstance(); //Calendar
		
		// Set time of calendar to booking date 
		calT1.set(Calendar.HOUR_OF_DAY, Integer.parseInt("" + bookingTime.split(":")[0]));
		calT1.set(Calendar.MINUTE, Integer.parseInt("" + bookingTime.split(":")[1]));
		calT1.set(Calendar.SECOND, 00);
		calT1.set(Calendar.MILLISECOND, 000);*/
		
		try
		{
			String dateTimeWithZone  = "2025-04-15 06:34:05.433 EDT"; 
			String[] parts = dateTimeWithZone.split(" ");
			
			String dbDateTimePart = parts[0] + " " + parts[1]; 
			String zoneTime = parts[2];    
			
			SimpleDateFormat dateFormat1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			Date bookedDate  = dateFormat1.parse(dbDateTimePart);
			
			System.out.println("dbDateTimePart:"+dbDateTimePart);

			
			Calendar calendar = Calendar.getInstance();
		    calendar.setTime(bookedDate);
		    int hours = calendar.get(Calendar.HOUR_OF_DAY);
		    int minutes = calendar.get(Calendar.MINUTE);
		    int seconds = calendar.get(Calendar.SECOND);
			
			
			
			System.out.println("dbDateTimePart :"+dbDateTimePart+" hour :"+hours+" minutes :"+minutes+" zoneTime :"+zoneTime);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		String strLoginId = "geetdespandekjkk@yopmail.com";
		String cif = "961234567";
		String p = "(^[^@]{%d}|(?!^)\\\\G)[^@]";
		
		String ccc = maskPattern(strLoginId);
		
		System.out.println("ccc :"+ccc);
		
	//	String abLoginid = strLoginId.replaceAll();
		int pos = strLoginId.indexOf('@');
		int chars = Math.min(pos-1, 3);
        String pattstr = "(^[^@]{%d}|(?!^)\\G)[^@]";
        //ccc = strLoginId.replaceAll(pattstr, "*");
        BigDecimal dueAmountzero =  new BigDecimal("0");
        BigDecimal dueAmountgreat =  new BigDecimal("20.00");
        BigDecimal dueAmountless =  new BigDecimal("-1");
		//System.out.println("(dueAmountzero.compareTo(BigDecimal.ZERO) :"+(dueAmountzero.compareTo(BigDecimal.ZERO)));
		//System.out.println("(dueAmountgreat.compareTo(BigDecimal.ZERO) 1 :"+(dueAmountgreat.compareTo(BigDecimal.ZERO)));
		//System.out.println("(dueAmountless.compareTo(BigDecimal.ZERO) 1 :"+(dueAmountless.compareTo(BigDecimal.ZERO)));
	
		if(dueAmountzero.compareTo(BigDecimal.ZERO) == 1)
		{
			//System.out.println("inside dueAmountzero");
		}
		
		ArrayList userData = new ArrayList();
		String swiftFileRefNo = "";
		userData.add("------------------------------------");
		userData.add("Identifier :- I");
		userData.add("Message Type  :- 102");
		userData.add("Sender :- ICICUS3NM2I");
		userData.add("Receiver :- IRVTUS3NEDI");
		userData.add("Send"+"\\"+"Receive Date :- 05 Sep 2024");
		userData.add("Send"+"\"+Receive Time :- 12:11:10");
		userData.add("M_Fircosoft_Status :- Instance Type and Transmission --------------");
		userData.add("       Notification (History) of Original sent to SWIFT (ACK)");
		userData.add("      Priority/Delivery        : Normal");
		userData.add("       Message Input Reference  : 0240 240905ICICUS3NAM2I6033714819");
		userData.add("      --------------------------- Message Header -------------------------");
		userData.add("       Swift Input  : FIN 102 Mult Customer Credit Transfer");
		userData.add("       Sender   : ICICUS3NM2I");
		userData.add("                  ICICI BANK LIMITED");
		userData.add("                  NEW YORK,NY US");
		userData.add("       Receiver : IRVTUS3NEDI");
		userData.add("                  THE BANK OF NEW YORK MELLON");
		userData.add("                  ISITC");
		userData.add("                  NEW YORK,NY US");
		userData.add("      --------------------------- Message Text ---------------------------");
		userData.add("            "+swiftFileRefNo+"\\");
		System.out.println("userData :"+userData);
		
		
		ArrayList<String> isCancellationAllowed = new ArrayList<String>();
		
		isCancellationAllowed.add("4746");
		isCancellationAllowed.add("4747");
		isCancellationAllowed.add("4748");
		
		int cancellableCount = 0 ,notCancellableCount = 0 , totalTxns = 0 ;
		
		if(isCancellationAllowed != null && isCancellationAllowed.size() > 0 && !isCancellationAllowed.isEmpty())
	    {
	    	rpId = "";
	    	
	    	for (int k1 = 0; k1 < isCancellationAllowed.size()
	    			; k1++) 
	    	{
	    		
	    		String row =  isCancellationAllowed.get(k1);
	    		String status = "Not Cancellable";
	    		
	    		if("Cancellable".equalsIgnoreCase(status)) 
	    		{	
					rpId = rpId+""+(String) row+",";
					
	                cancellableCount++;
	            }
	    		else if("Not Cancellable".equalsIgnoreCase(status)) 
	            {
	                notCancellableCount++;
	            }
	    		
	    		
	    	}
	    	if(rpId.indexOf(",") > -1)
	    		rpId= rpId.substring(0, rpId.length() - 1);
	    }
		String sendFirstName = "", sendLastName = "ninawe";
		
		String sname = sendFirstName+" "+sendLastName;
		System.out.println("sname : "+sname);
		List<String> lines = new ArrayList<>();
		String line = "\"############################ header ############################\",\r\n"
				+ "		\"header.registration			=	Sign up\",\r\n"
				+ "		\"header.mandatory			=	Fields in <span class=\\\"legendtext\\\">*</span> are mandatory\",\r\n"
				+ "		\"header.allMandatory			=	All fields are mandatory\",\r\n"
				+ "		\"header.personalDetails			=	Personal Details\",\r\n"
				+ "		\"header.contactDetails			=	Contact Details\",\r\n"
				+ "		\"header.addressDetails			=	Address Details\",\r\n"
				+ "		\"header.loginDetails			=	Login Details\",\r\n"
				+ "		\"header.addBankAccount_US		=	Add Bank Account &#45; ACH\",\r\n"
				+ "		\"header.addBankAccount_CA		=	Add Bank Account &#45; PAD\",\r\n"
				+ "		\"header.addReceiver			=	Add Receiver&#39;s Information\",\r\n"
				+ "		\"header.modifyReceiver			=	Modify Receiver&#39;s Information\",\r\n"
				+ "		\"header.deliveryOption			=	Delivery Options\",\r\n"
				+ "		\"header.banksDetails			=	Banks Details	\",\r\n"
				+ "		\"header.moneyTransfer			=	Money Transfer\",\r\n"
				+ "		\"header.addressBook			=	Address Book	\",\r\n"
				+ "		\"header.recurringPayments		=	Schedule a Remittance \",";
        if (line.trim().startsWith("#"))
        {
            System.out.println("inside #");
        }
        // Replace '=' with ':'
        //line = line.replaceFirst("=", ":");
        //lines.add(line);
        
        if (line.contains("=")) {
			String[] parts = line.split("=", 2); // split only on first "="
			String key = parts[0].trim();
			String value1 = parts.length > 1 ? parts[1].trim() : "";
			line = "\"" + key + "\":\"" + value1 + "\""; // quotes here

		}
		lines.add(line);
		
		System.out.println("lines :"+lines);
		System.out.println("line :"+line);
	}
	
	public static String maskPattern(String email) {
	    final int at = email.indexOf("@");

	    if (at <= 4) {
	        // If the prefix is too short (≤ 4), just mask everything except the first char
	        return email.charAt(0) + "***" + email.substring(at);
	    }

	    String prefix = email.substring(0, at);
	    String suffix = email.substring(at);

	    String firstTwo = prefix.substring(0, 2);
	    String lastTwo = prefix.substring(prefix.length() - 2);

	    String masked = new String(new char[prefix.length() - 4]).replace("\0", "*");

	    return firstTwo + masked + lastTwo + suffix;
	}
	
	public static String getRoundedNumber(String number)
	{
	    String result ="";
		try
	    {
			if(null != number && !"".equals(number))
			{
				BigDecimal convrate1 =  new BigDecimal(number == null ? "" : number).setScale(2,1);
				
				result = ""+convrate1;
			}
		}
	    catch(Exception e)
		{
			//Logger.log("Error while changing format:" +result, "transactionReport.jsp", "transactionReport",e, Logger.CRITICAL);
		}
		//Logger.log("result of getRoundedNumber():" +result, "transactionReport.jsp", "transactionReport", null, Logger.INFO);
		
		return result;
	}
	
	public static String getStringFomattedDate(String format,String date)
	{
		SimpleDateFormat f = new SimpleDateFormat(format);
		
		Date date1=null;
		
		try 
		{
			 date1= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(date);
		} 
		catch (ParseException e)
		{
			// TODO Auto-generated catch block
			//Logger.log("Error parsing date  " , "RGUtil.java","RGUtil", null, Logger.DEBUG);
		}
		
		String formattedDate = "";
		if(null == date1)
			formattedDate =  f.format(new Date());
		else
			formattedDate = f.format(date1);
		
		return formattedDate;
	}
	
	public static int getDateDiffInDays(String lastdate,java.util.Date nowDate,String groupId)
	{
		java.text.SimpleDateFormat format = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		java.util.Date d1 = null;
		long diffDays =-1;
		
		if(!"".equals(lastdate))
		{
			try 
			{
				d1 = format.parse(lastdate);
			   
			} catch (Throwable t) 
			{
				//Logger.log("Error in getDateDiffInDays: " , "RGUser.java", "RGUser", t, Logger.CRITICAL, groupId);
			}
			
			long diff = nowDate.getTime() - d1.getTime();
			diffDays = (diff / (1000*60*60*24)) % 365;   
	
		}
		else
		{
			//Logger.log("getDateDiffInDays :lastdate cannot be blank: " , "RGUser.java", "RGUser", null, Logger.INFO, groupId);
		}
		
		return  (int)diffDays;
	}
	
	public static int calculateTimeDifference(String startDate, String endDate, String format,String groupId)
	{
		
		//Logger.log("In calculateTimeDifference  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format, "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);

		//System.out.println("In calculateTimeDifference  for : startDate : ");
		int result = -1;
		
		if(!"".equals(startDate) && !"".equals(endDate))
		{
	    	try
	    	{
	    		SimpleDateFormat sdf = new SimpleDateFormat( format);
	        	Date date1 = sdf.parse(startDate);
	        	Date date2 = sdf.parse(endDate);
				
				String diff =""+((date2.getTime() - date1.getTime())/(1000));
				result = Integer.parseInt(diff);
	
	    	}
	    	catch(Exception ex)
	    	{
	    		System.out.println("Error in calculateTimeDifference  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format);
	    		//Logger.log("Error in calculateTimeDifference  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format, "RGUtil.java", "RGUtil", ex, Logger.CRITICAL, groupId);
	    	}
		}
		else
		{
			System.out.println("start or endDate is blank");
			//Logger.log("start or endDate is blank", "RGUtil.java", "RGUtil", null, Logger.INFO, groupId);
		}
		
		return result;
	}
	
	public static String retunMaskedValue(String plainValue)
	{
		String maskVal = "";
		try
		{
			int len = 0;
			if(null != plainValue && !"".equals(plainValue))
			{
				if(plainValue.length() > 6)
					len = 4;
				else if(plainValue.length() > 5)
					len = 3;
				else if(plainValue.length() >= 4)
					len = 2;
				else if(plainValue.length() >= 3)
					len = 1;
				else if(plainValue.length() >= 2)
					len = 0;
			}
			final String overlay = StringUtils.repeat("*", len - 0);
			maskVal = StringUtils.overlay(plainValue, overlay, 0, len);
			
		}
		catch(Throwable t)
		{
			//System.out.println("exception"+t);
		}
		return maskVal;
	}
	
	public static String getStringFomattedDate(String toFormat,String date,String fromFormat)
	{
		SimpleDateFormat f = new SimpleDateFormat(toFormat);
		
		Date date1=null;
		
		try 
		{
			 date1= new SimpleDateFormat(fromFormat).parse(date);
		} 
		catch (ParseException e)
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		String formattedDate = "";
		if(null == date1)
			formattedDate =  f.format(new Date());
		else
			formattedDate = f.format(date1);
		
		return formattedDate;
	}
	
	public static String getEncryptedPassword(String password, String keyString) 
	{
		String encryptedpass = null;
		//keyString =  generateKey(keyString);

		try {
			SecretKeySpec key = new SecretKeySpec((keyString).getBytes("UTF-8"), "HmacSHA512");
			Mac mac = Mac.getInstance("HmacSHA512");
			mac.init(key);

			byte[] bytes = mac.doFinal(password.getBytes("ASCII"));

			StringBuffer hash = new StringBuffer();
			for (int i = 0; i < bytes.length; i++) {
				String hex = Integer.toHexString(0xFF & bytes[i]);
				if (hex.length() == 1) {
					hash.append('0');
				}
				hash.append(hex);
			}
			encryptedpass = hash.toString();
		} catch (UnsupportedEncodingException e) {
		} catch (InvalidKeyException e) {
		} catch (NoSuchAlgorithmException e) {
		}

		return encryptedpass;
	}
	
	public static String formatRate(String rate, int exchnageRateDecimals, String groupId)
	{
		if(rate.substring(rate.indexOf('.')+1,rate.length()).length() > exchnageRateDecimals)
		{
			rate = rate.substring(0,rate.indexOf('.')+(exchnageRateDecimals+1));
		}
		
		return rate;
	}
	

	private static String replaceUniCode(String value) {
		
		value = value.replaceAll("amp;", "&").replaceAll("&excl;", "!").replaceAll("&num;", "#").replaceAll("&dollar;", "$").replaceAll("&commat; ", "@").
				replaceAll("&percnt;", "%").replaceAll("&ast;", "*").replaceAll("&ast;", "*").replaceAll("&lpar;", "(").replaceAll("&rpar;", ")").replaceAll
				("&minus;", "-").replaceAll("&plus;", "+").replaceAll("&nbsp", " ").replaceAll("&colon;", ":").replaceAll("&semi;", ";").replaceAll("&sol;", "/")
				.replaceAll("&sol;", "'\'");
		
		return value;
	}
	
	
	public static int calculateTimeDifference2(String startDate, String endDate, String format,String groupId)
	{
		int result = -1;
		
		if(!"".equals(startDate) && !"".equals(endDate))
		{
	    	try
	    	{
	    		SimpleDateFormat sdf = new SimpleDateFormat( format);
	        	Date date1 = sdf.parse(startDate);
	        	Date date2 = sdf.parse(endDate);
				
				String diff =""+((date2.getTime() - date1.getTime())/(1000));
				result = Integer.parseInt(diff);
	
	    	}
	    	catch(Exception ex)
	    	{
	    		ex.printStackTrace();
	    		//Logger.log("Error in calculateTimeDifference  for : startDate : " + startDate + " endDate : " + endDate  + "  format : " + format, "RGUtil.java", "RGUtil", ex, Logger.CRITICAL, groupId);
	    	}
		}
		else
		{
			System.out.println("in else ");
		}
		
		return result;
	}

}
